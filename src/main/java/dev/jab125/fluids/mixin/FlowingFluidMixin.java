package dev.jab125.fluids.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(FlowingFluid.class)
public abstract class FlowingFluidMixin {
	@Shadow protected abstract boolean isSourceBlockOfThisType(FluidState fluidState);

	@Shadow
	private static boolean canHoldAnyFluid(BlockState blockState) {
		return false;
	}

	@Overwrite
	private static boolean canPassThroughWall(Direction direction, BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, BlockPos blockPos2, BlockState blockState2) {
		return true || blockState.isAir() || blockState2.canBeReplaced() || blockState2.getBlock() instanceof SimpleWaterloggedBlock;
	}

	/**
	 * @author
	 * @reason
	 */
	@Overwrite
	private boolean canMaybePassThrough(
			BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, Direction direction, BlockPos blockPos2, BlockState blockState2, FluidState fluidState
	) {
		return !this.isSourceBlockOfThisType(fluidState)
			   && canHoldAnyFluid(blockState2)
			   && true;/*canPassThroughWall(direction, blockGetter, blockPos, blockState, blockPos2, blockState2);*/
	}
}
