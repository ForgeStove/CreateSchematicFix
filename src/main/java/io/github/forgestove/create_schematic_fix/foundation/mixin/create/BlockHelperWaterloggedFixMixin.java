package io.github.forgestove.create_schematic_fix.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.foundation.utility.BlockHelper;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(BlockHelper.class)
public abstract class BlockHelperWaterloggedFixMixin {
	@WrapOperation(
		method = "placeSchematicBlock", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/state/BlockState;setValue(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;",
		ordinal = 1
	)
	)
	private static <T extends Comparable<T>> Object keepWaterlogged(
		BlockState state,
		Property<T> property,
		T value,
		Operation<Object> original
	) {
		if (CSF.serverConfig.extra.fluidPrint && property == BlockStateProperties.WATERLOGGED) return state;
		return original.call(state, property, value);
	}
}
