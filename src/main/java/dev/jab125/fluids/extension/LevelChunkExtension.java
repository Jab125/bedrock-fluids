package dev.jab125.fluids.extension;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FluidState;

public interface LevelChunkExtension {
	FluidState bedrock_fluids$setFluidState(BlockPos pos, FluidState fluidState);
}
