package dev.jab125.fluids.mixin;

import dev.jab125.fluids.BedrockFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SpongeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SimpleWaterloggedBlock.class)
public interface SimpleWaterloggedBlockMixin {
	@Inject(method = "canPlaceLiquid", at = @At("HEAD"), cancellable = true)
	private void canPlace(Player player, BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, Fluid fluid, CallbackInfoReturnable<Boolean> cir) {
		//cir.setReturnValue(true);
		cir.setReturnValue(fluid == Fluids.WATER); // we aren't doing lava logging
	}

	@Inject(method = "placeLiquid", at = @At("HEAD"), cancellable = true)
	private void placeLiquid(LevelAccessor levelAccessor, BlockPos blockPos, BlockState blockState, FluidState fluidState, CallbackInfoReturnable<Boolean> cir) {
		if (!(blockState.getValue(BedrockFluids.LEVEL) == 1) && fluidState.getType() == Fluids.WATER) {
			if (!levelAccessor.isClientSide()) {
				levelAccessor.setBlock(blockPos, blockState.setValue(BedrockFluids.LEVEL, fluidState.isEmpty() ? 0 : fluidState.isSource() ? 1 :  fluidState.getAmount() + 2), 3);
				levelAccessor.scheduleTick(blockPos, fluidState.getType(), fluidState.getType().getTickDelay(levelAccessor));
			}

			//SpongeBlock
			cir.setReturnValue(true);
		} else {
			cir.setReturnValue(false);
		}
	}

	/**
	 * @author
	 * @reason
	 */
	@Overwrite
	default ItemStack pickupBlock(@Nullable Player player, LevelAccessor levelAccessor, BlockPos blockPos, BlockState blockState) {
		if (blockState.getValue(BedrockFluids.LEVEL) == 1) {
			levelAccessor.setBlock(blockPos, blockState.setValue(BedrockFluids.LEVEL, 0), 3);
			if (!blockState.canSurvive(levelAccessor, blockPos)) {
				levelAccessor.destroyBlock(blockPos, true);
			}

			return new ItemStack(Items.WATER_BUCKET);
		} else {
			return ItemStack.EMPTY;
		}
	}
}
