package dev.jab125.fluids.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FluidState.class)
public class FluidStateMixin {
	@Inject(method = "tick", at = @At("HEAD"))
	void ticka(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState, CallbackInfo ci) {
		System.out.println("TICKINGQ!");
		//FlowingFluid
	}
}
