package dev.jab125.fluids.util;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class FluidHelper {
	public static boolean hasDifferentLightProperties(FluidState blockState, FluidState blockState2) {
		return blockState != blockState2; // TODO this only works for water and lava
//		return blockState2 == blockState
//				? false
//				: blockState2.getLightBlock() != blockState.getLightBlock()
//				  || blockState2.getLightEmission() != blockState.getLightEmission()
//				  || blockState2.useShapeForLightOcclusion()
//				  || blockState.useShapeForLightOcclusion();
	}
}
