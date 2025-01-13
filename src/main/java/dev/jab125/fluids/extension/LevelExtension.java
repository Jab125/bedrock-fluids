package dev.jab125.fluids.extension;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FluidState;

public interface LevelExtension {
	boolean bedrock_fluids$setFluid(BlockPos blockPos, FluidState fluidState, int i);

	boolean bedrock_fluids$setFluid(BlockPos blockPos, FluidState fluidState, int i, int j);
}
