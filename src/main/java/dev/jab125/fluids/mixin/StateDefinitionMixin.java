package dev.jab125.fluids.mixin;

import dev.jab125.fluids.BedrockFluids;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StateDefinition.Builder.class)
public class StateDefinitionMixin {
	@Inject(method = "add", at = @At("HEAD"))
	<O, S extends StateHolder<O, S>> void add(Property<?>[] propertys, CallbackInfoReturnable<StateDefinition.Builder<O, S>> cir) {
		if (propertys != null) {
			int i = 0;
			for (Property<?> property : propertys) {
				if (property == BlockStateProperties.WATERLOGGED) {
					propertys[i] = BedrockFluids.LEVEL;
				}
				i++;
			}
		}
	}
}
