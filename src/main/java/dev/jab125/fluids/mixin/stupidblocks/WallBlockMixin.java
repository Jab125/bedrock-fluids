package dev.jab125.fluids.mixin.stupidblocks;

import com.google.common.collect.ImmutableMap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.jab125.fluids.BedrockFluids;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(WallBlock.class)
public class WallBlockMixin {
	@Shadow @Final public static BooleanProperty WATERLOGGED;

	@Unique
	private boolean alreay = false;
	@WrapOperation(method = "makeShapes", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableMap$Builder;put(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;"))
	<K, V> ImmutableMap.Builder<K, V> alfdsgkjhl(ImmutableMap.Builder<K, V> instance, K key, V value, Operation<ImmutableMap.Builder<K, V>> original) {
		if (alreay) {alreay=false;return instance;}
		alreay = true;
		if (key instanceof BlockState blockState) {
			////noinspection MixinExtrasOperationParameters
			for (Integer possibleValue : BedrockFluids.LEVEL.getPossibleValues()) {
				instance.put((K)blockState.setValue(BedrockFluids.LEVEL, possibleValue), value);
			}
			return instance;
		}
		//noinspection MixinExtrasOperationParameters
		return original.call(instance, key, value);
	}
}
