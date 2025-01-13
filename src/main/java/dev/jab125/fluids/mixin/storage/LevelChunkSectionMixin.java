package dev.jab125.fluids.mixin.storage;

import dev.jab125.fluids.extension.LevelChunkSectionExtension;
import net.minecraft.core.Registry;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunkSection.class)
public abstract class LevelChunkSectionMixin implements LevelChunkSectionExtension {
	@Unique
	private PalettedContainer<FluidState> states;

	@Inject(method = "<init>(Lnet/minecraft/core/Registry;)V", at = @At("TAIL"))
	private void inhe(Registry<Biome> registry, CallbackInfo ci) {
		initStates();
	}
	@Unique
	private void initStates() {
		states = new PalettedContainer<>(Fluid.FLUID_STATE_REGISTRY, Fluids.EMPTY.defaultFluidState(), PalettedContainer.Strategy.SECTION_STATES);
	}

	// TODO that weird bl field
	@Override
	public FluidState bedrock_fluids$setFluidState(int x, int y, int z, FluidState fluidState) {
		return states.getAndSet(x, y, z, fluidState);
	}

	@Inject(method = "getFluidState", at = @At("HEAD"), cancellable = true)
	private void injectgetFluidStates(int i, int j, int k, CallbackInfoReturnable<FluidState> cir) {
		cir.setReturnValue(states.get(i, j, k));
	}

	@Override
	public PalettedContainer<FluidState> bedrock_fluids$getFluidStates() {
		return states;
	}

	@Override
	public void bedrock_fluids$setFluidStates(PalettedContainer<FluidState> fluidStatePalettedContainer) {
		this.states = fluidStatePalettedContainer;
	}

	@Inject(method = "copy", at = @At("RETURN"))
	private void copy(CallbackInfoReturnable<LevelChunkSection> cir) {
		((LevelChunkSectionExtension) cir.getReturnValue()).bedrock_fluids$setFluidStates(states);
	}

}
