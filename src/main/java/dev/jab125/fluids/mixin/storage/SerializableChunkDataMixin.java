package dev.jab125.fluids.mixin.storage;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.serialization.Codec;
import dev.jab125.fluids.extension.LevelChunkSectionExtension;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SerializableChunkData.class)
public abstract class SerializableChunkDataMixin {

	@Shadow
	private static void logErrors(ChunkPos chunkPos, int i, String string) {}

	@Unique
	private static final Codec<PalettedContainer<FluidState>> FLUID_STATE_CODEC = PalettedContainer.codecRW(
			Fluid.FLUID_STATE_REGISTRY, FluidState.CODEC, PalettedContainer.Strategy.SECTION_STATES, Fluids.EMPTY.defaultFluidState()
	);

	@WrapOperation(method = "write", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/CompoundTag;put(Ljava/lang/String;Lnet/minecraft/nbt/Tag;)Lnet/minecraft/nbt/Tag;"))
	private Tag fsdlkjflsd(CompoundTag instance, String string, Tag tag, Operation<Tag> original, @Local LevelChunkSection levelChunkSection) {
		if (!string.equals("block_states")) return original.call(instance, string, tag);

		Tag toReturnLater = original.call(instance, string, tag);
		instance.put("fluid_states", FLUID_STATE_CODEC.encodeStart(NbtOps.INSTANCE, ((LevelChunkSectionExtension) levelChunkSection).bedrock_fluids$getFluidStates()).getOrThrow());
		return toReturnLater;
	}

	@WrapOperation(method = "parse", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/CompoundTag;contains(Ljava/lang/String;I)Z"))
	private static boolean read(CompoundTag instance, String ps, int i, Operation<Boolean> original, @Local ChunkPos pos, @Local(index = 30) int n, @Share("s")LocalRef<PalettedContainer<FluidState>> s) {
		if (!ps.equals("block_states")) return original.call(instance, ps, i);
		Boolean toReturnLater = original.call(instance, ps, i);
		PalettedContainer<FluidState> palettedContainer;
		if (instance.contains("fluid_states", 10)) {
			palettedContainer = FLUID_STATE_CODEC.parse(NbtOps.INSTANCE, instance.getCompound("fluid_states"))
					.promotePartial(string -> logErrors(pos, n, string))
					.getOrThrow(SerializableChunkData.ChunkReadException::new);
		} else {
			palettedContainer = new PalettedContainer<>(Fluid.FLUID_STATE_REGISTRY, Fluids.EMPTY.defaultFluidState(), PalettedContainer.Strategy.SECTION_STATES);
		}
		s.set(palettedContainer);
		return toReturnLater;
	}

	@WrapOperation(method = "parse", at = @At(value = "NEW", target = "(Lnet/minecraft/world/level/chunk/PalettedContainer;Lnet/minecraft/world/level/chunk/PalettedContainerRO;)Lnet/minecraft/world/level/chunk/LevelChunkSection;"))
	private static LevelChunkSection ajklsdjaskl(PalettedContainer value, PalettedContainerRO value2, Operation<LevelChunkSection> original, @Share("s")LocalRef<PalettedContainer<FluidState>> s) {
		LevelChunkSection call = original.call(value, value2);
		((LevelChunkSectionExtension)call).bedrock_fluids$setFluidStates(s.get());
		return call;
	}
}
