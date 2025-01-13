package dev.jab125.fluids.mixin.storage;

import dev.jab125.fluids.extension.LevelChunkExtension;
import dev.jab125.fluids.extension.LevelChunkSectionExtension;
import dev.jab125.fluids.util.FluidHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.lighting.LightEngine;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin extends ChunkAccess implements LevelChunkExtension {
	@Shadow @Final
	Level level;

	public LevelChunkMixin(ChunkPos chunkPos, UpgradeData upgradeData, LevelHeightAccessor levelHeightAccessor, Registry<Biome> registry, long l, @Nullable LevelChunkSection[] levelChunkSections, @Nullable BlendingData blendingData) {
		super(chunkPos, upgradeData, levelHeightAccessor, registry, l, levelChunkSections, blendingData);
	}

	@Override
	public FluidState bedrock_fluids$setFluidState(BlockPos blockPos, FluidState fluidState) {
		int y = blockPos.getY();
		LevelChunkSection levelChunkSection = this.getSection(this.getSectionIndex(y));
		boolean sectionHasOnlyAir = levelChunkSection.hasOnlyAir();
		if (sectionHasOnlyAir && fluidState.isEmpty()) {
			return null;
		} else {
			int qx = blockPos.getX() & 15;
			int qy = y & 15;
			int qz = blockPos.getZ() & 15;
			FluidState fluidState2 = ((LevelChunkSectionExtension) levelChunkSection).bedrock_fluids$setFluidState(qx, qy, qz, fluidState);
			if (fluidState2 == fluidState) {
				return null;
			} else {
				BlockState blockState = levelChunkSection.getBlockState(qx, qy, qz);
				this.heightmaps.get(Heightmap.Types.MOTION_BLOCKING).update(qx, y, qz, blockState);
				this.heightmaps.get(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES).update(qx, y, qz, blockState);
				this.heightmaps.get(Heightmap.Types.OCEAN_FLOOR).update(qx, y, qz, blockState);
				this.heightmaps.get(Heightmap.Types.WORLD_SURFACE).update(qx, y, qz, blockState);
				boolean hasOnlyAirNow = levelChunkSection.hasOnlyAir();
				if (sectionHasOnlyAir != hasOnlyAirNow) {
					this.level.getChunkSource().getLightEngine().updateSectionStatus(blockPos, hasOnlyAirNow);
					this.level.getChunkSource().onSectionEmptinessChanged(this.chunkPos.x, SectionPos.blockToSectionCoord(y), this.chunkPos.z, hasOnlyAirNow);
				}

				if (FluidHelper.hasDifferentLightProperties(fluidState2, fluidState)) {
					ProfilerFiller profilerFiller = Profiler.get();
					profilerFiller.push("updateSkyLightSources");
					this.skyLightSources.update(this, qx, y, qz);
					profilerFiller.popPush("queueCheckLight");
					this.level.getChunkSource().getLightEngine().checkBlock(blockPos);
					profilerFiller.pop();
				}

				this.markUnsaved();
				return fluidState2;
			}
		}
	}

}
