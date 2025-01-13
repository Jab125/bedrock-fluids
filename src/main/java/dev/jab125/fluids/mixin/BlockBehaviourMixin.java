package dev.jab125.fluids.mixin;

import dev.jab125.fluids.BedrockFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(BlockBehaviour.BlockStateBase.class)
public class BlockBehaviourMixin {
	@Unique
	private final List<FluidState> stateCache = new ArrayList<>();

	@Redirect(method = "initCache", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getFluidState(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/material/FluidState;"))
	FluidState initCa(Block instance, BlockState blockState) {
		FlowingFluid flowingFluid = Fluids.WATER;
		this.stateCache.add(flowingFluid.getSource(false));
		for (int i = 1; i < 8; i++) {
			this.stateCache.add(flowingFluid.getFlowing(8 - i, false));
		}

		this.stateCache.add(flowingFluid.getFlowing(8, true));
		return getFluidState(instance, blockState);
	}

	@Unique
	private FluidState getFluidState(Block instance, BlockState blockState) {
		if (instance instanceof KelpPlantBlock || instance instanceof SeagrassBlock/* || instance instanceof CoralPlantBlock || instance instanceof CoralFanBlock || instance instanceof CoralWallFanBlock*/) {
			return ((BlockBehaviourAccessor) instance).callGetFluidState(blockState);
		}
		if (blockState.hasProperty(BedrockFluids.LEVEL)) {
			int i = blockState.getValue(BedrockFluids.LEVEL);
			if (i == 0) return Fluids.EMPTY.defaultFluidState();
			return stateCache.get(Math.min(i - 1, 8));
		} else if (instance instanceof LiquidBlock block) {
			return ((BlockBehaviourAccessor) block).callGetFluidState(blockState);
		}
		return Fluids.EMPTY.defaultFluidState();
	}

	@Inject(method = "updateShape", at = @At("HEAD"))
	void ticka(LevelReader levelReader, ScheduledTickAccess scheduledTickAccess, BlockPos blockPos, Direction direction, BlockPos blockPos2, BlockState blockState, RandomSource randomSource, CallbackInfoReturnable<BlockState> cir) {
		if (!blockState.getFluidState().isEmpty() && (blockState.getFluidState().is(Fluids.WATER) || blockState.getFluidState().is(Fluids.FLOWING_WATER))) {
			System.err.println("AAAAAAAAAA");
			scheduledTickAccess.scheduleTick(blockPos, blockState.getFluidState().getType(), blockState.getFluidState().getType().getTickDelay(levelReader));
		} else {
			if (blockState.isAir() || blockState.getBlock().equals(Blocks.STONE) || blockState.getBlock().equals(Blocks.COBBLESTONE));
			else {
				System.out.println("We are not a fluid! " + blockState.getBlock().getDescriptionId() + " got " + blockState.getFluidState());
			}
		}
	}
}
