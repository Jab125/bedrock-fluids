package dev.jab125.fluids.mixin.storage;

import dev.jab125.fluids.extension.LevelChunkExtension;
import dev.jab125.fluids.extension.LevelExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Level.class)
public abstract class LevelMixin implements LevelExtension, LevelAccessor, AutoCloseable {
	@Shadow @Final public boolean isClientSide;

	@Shadow public abstract boolean isDebug();

	@Shadow public abstract LevelChunk getChunkAt(BlockPos blockPos);

	@Shadow public abstract FluidState getFluidState(BlockPos blockPos);

	public void onFluidStateChange(BlockPos blockPos, FluidState blockState, FluidState blockState2) {

	}

	public void setFluidsDirty(BlockPos blockPos, FluidState fluidState, FluidState fluidState2) {

	}

	public void fluidUpdated(BlockPos blockPos, FluidState fluidState, FluidState fluidState2, int i) {

	}

	private void fluidUpdated(BlockPos blockPos, Fluid type) {

	}

	@Override
	public boolean bedrock_fluids$setFluid(BlockPos blockPos, FluidState fluidState, int i) {
		return this.bedrock_fluids$setFluid(blockPos, fluidState, i, 512);
	}

	@Override
	public boolean bedrock_fluids$setFluid(BlockPos blockPos, FluidState fluidState, int i, int j) {
		if (this.isOutsideBuildHeight(blockPos)) {
			return false;
		} else if (!this.isClientSide && this.isDebug()) {
			return false;
		} else {
			LevelChunk levelChunk = this.getChunkAt(blockPos);
			Fluid block = fluidState.getType();
			FluidState fluidState2 = ((LevelChunkExtension) levelChunk).bedrock_fluids$setFluidState(blockPos, fluidState/*, (i & 64) != 0*//*TODO*/);
			if (fluidState2 == null) {
				return false;
			} else {
				FluidState fluidState3 = this.getFluidState(blockPos);
				if (fluidState3 == fluidState) {
					if (fluidState2 != fluidState3) {
						this.setFluidsDirty(blockPos, fluidState2, fluidState3);
					}

					if ((i & 2) != 0
						&& (!this.isClientSide || (i & 4) == 0)
						&& (this.isClientSide || levelChunk.getFullStatus() != null && levelChunk.getFullStatus().isOrAfter(FullChunkStatus.BLOCK_TICKING))) {
						this.fluidUpdated(blockPos, fluidState2, fluidState, i);
					}

					if ((i & 1) != 0) {
						this.fluidUpdated(blockPos, fluidState2.getType());
						//if (!this.isClientSide && blockState.hasAnalogOutputSignal()) {
						//	this.updateNeighbourForOutputSignal(blockPos, block);
						//}
					}

					if ((i & 16) == 0 && j > 0) {
						int k = i & -34;
						//fluidState2.updateIndirectNeighbourShapes(this, blockPos, k, j - 1);
						//blockState.updateNeighbourShapes(this, blockPos, k, j - 1);
						//blockState.updateIndirectNeighbourShapes(this, blockPos, k, j - 1);
					}

					this.onFluidStateChange(blockPos, fluidState2, fluidState3);
				}

				return true;
			}
		}
	}
}
