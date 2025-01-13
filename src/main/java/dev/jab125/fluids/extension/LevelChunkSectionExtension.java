package dev.jab125.fluids.extension;

import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.material.FluidState;

public interface LevelChunkSectionExtension {
	FluidState bedrock_fluids$setFluidState(int x, int y, int z, FluidState fluidState);
	PalettedContainer<FluidState> bedrock_fluids$getFluidStates();

	void bedrock_fluids$setFluidStates(PalettedContainer<FluidState> fluidStatePalettedContainer);
}
