package dev.jab125.fluids.mixin.behaviour;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.jab125.fluids.extension.LevelExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(FlowingFluid.class)
public class FlowingFluidMixin {

	/////// this uses the level's actual fluid state instead of the weak blockstate one
	@WrapOperation(method = "getNewLiquid", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
	BlockState ga(ServerLevel instance, BlockPos pos, Operation<BlockState> original, @Share("pos") LocalRef<BlockPos> posi) {
		posi.set(pos);
		return original.call(instance, pos);
	}

	@WrapOperation(method = "getNewLiquid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
	FluidState ag(BlockState instance, Operation<FluidState> original, @Local(argsOnly = true) ServerLevel level, @Share("pos") LocalRef<BlockPos> posi) {
		return level.getFluidState(posi.get());
	}

	@WrapOperation(method = "spread", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
	BlockState gb(ServerLevel instance, BlockPos pos, Operation<BlockState> original, @Share("pos") LocalRef<BlockPos> posi) {
		posi.set(pos);
		return original.call(instance, pos);
	}

	@WrapOperation(method = "spread", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
	FluidState bg(BlockState instance, Operation<FluidState> original, @Local(argsOnly = true) ServerLevel level, @Share("pos") LocalRef<BlockPos> posi) {
		return level.getFluidState(posi.get());
	}

	@WrapOperation(method = "getNewLiquid", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
	BlockState gc(ServerLevel instance, BlockPos pos, Operation<BlockState> original, @Share("pos") LocalRef<BlockPos> posi) {
		posi.set(pos);
		return original.call(instance, pos);
	}

	@WrapOperation(method = "getNewLiquid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
	FluidState cg(BlockState instance, Operation<FluidState> original, @Local(argsOnly = true) ServerLevel level, @Share("pos") LocalRef<BlockPos> posi) {
		return level.getFluidState(posi.get());
	}

	@WrapOperation(method = "getSlopeDistance", at = @At(value = "INVOKE", target = "net/minecraft/world/level/material/FlowingFluid$SpreadContext.getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
	BlockState gd(@Coerce Object instance, BlockPos pos, Operation<BlockState> original, @Share("pos") LocalRef<BlockPos> posi) {
		posi.set(pos);
		return original.call(instance, pos);
	}

	@WrapOperation(method = "getSlopeDistance", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
	FluidState dg(BlockState instance, Operation<FluidState> original, @Local(argsOnly = true) LevelReader reader, @Share("pos") LocalRef<BlockPos> posi) {
		return reader.getFluidState(posi.get());
	}

	@WrapOperation(method = "isWaterHole", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
	FluidState de(BlockState instance, Operation<FluidState> original, @Local(argsOnly = true) BlockGetter reader, @Local(argsOnly = true, ordinal = 1) BlockPos pos) {
		return reader.getFluidState(pos);
	}
	//////


	@ModifyConstant(method = "spreadTo", constant = @Constant(ordinal = 0, classValue = LiquidBlockContainer.class))
	private boolean yeet(Object reference, Class<LiquidBlockContainer> clazz, LevelAccessor levelAccessor, BlockPos blockPos, BlockState blockState, Direction direction, FluidState fluidState) {
		return !blockState.isAir();
	}


	@Redirect(
			method = "tick",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z")
	)
	private boolean redirectTickSetBlock(
			ServerLevel level, BlockPos pos, BlockState blockState, int i, @Local(argsOnly = true) BlockPos blockPos2, @Local(argsOnly = true) FluidState state
	) {
		BlockState prevBlock = level.getBlockState(blockPos2);

		if (!isWaterloggable(prevBlock)) {
			((LevelExtension) level).bedrock_fluids$setFluid(pos, Fluids.EMPTY.defaultFluidState(), i);
			return level.setBlock(pos, blockState, i);
		}

		((LevelExtension) level).bedrock_fluids$setFluid(pos, state, i);
		return false;
	}

	private boolean isWaterloggable(BlockState state) {
		return state.canBeReplaced() || !state.isSolid();
	}
}
