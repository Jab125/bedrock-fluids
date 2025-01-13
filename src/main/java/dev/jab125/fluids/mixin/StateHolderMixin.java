package dev.jab125.fluids.mixin;

import dev.jab125.fluids.BedrockFluids;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StateHolder.class)
public abstract class StateHolderMixin {
	@Shadow public abstract <T extends Comparable<T>, V extends T, S> S setValue(Property<T> property, V comparable);

	@Shadow public abstract <T extends Comparable<T>> T getValue(Property<T> property);

	// setValue
	@Inject(method = "setValue", at = @At("HEAD"), cancellable = true)
	private <T extends Comparable<T>, V extends T, S> void $setValue(Property<T> property, V comparable, CallbackInfoReturnable<S> cir) {
		if (property == BlockStateProperties.WATERLOGGED) {
			//cir.cancel();
			if (Boolean.TRUE.equals(comparable)) {
				cir.setReturnValue(setValue(BedrockFluids.LEVEL, 1));
			} else {
				cir.setReturnValue(setValue(BedrockFluids.LEVEL, 0));
			}
		}
	//	BucketItem
		//FenceBlock
	}

	@Inject(method = "getValue", at = @At("HEAD"), cancellable = true)
	private <T extends Comparable<T>, V extends T, S> void $getValue(Property<T> property, CallbackInfoReturnable<T> cir) {
		if (property == BlockStateProperties.WATERLOGGED) {
			//cir.cancel();
			cir.setReturnValue((T) Boolean.valueOf(getValue(BedrockFluids.LEVEL) > 0));
//			if (Boolean.TRUE.equals(comparable)) {
//				cir.setReturnValue(setValue(BedrockFluids.LEVEL, 8));
//			} else {
//				cir.setReturnValue(setValue(BedrockFluids.LEVEL, 0));
//			}
		}
	}
}
