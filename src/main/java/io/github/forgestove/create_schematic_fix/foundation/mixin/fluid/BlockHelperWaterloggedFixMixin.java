package io.github.forgestove.create_schematic_fix.foundation.mixin.fluid;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.foundation.utility.BlockHelper;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(BlockHelper.class)
public abstract class BlockHelperWaterloggedFixMixin {
	@WrapOperation(
		method = "placeSchematicBlock", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/block/state/BlockState;setValue(Lnet/minecraft/world/level/block/state/properties/Property;Ljava/lang/Comparable;)Ljava/lang/Object;"
	)
	)
	private static <T extends Comparable<T>> Object keepFluidLogged(
		BlockState state,
		Property<T> property,
		T value,
		Operation<Object> original
	) {
		var result = original.call(state, property, value);
		if (!CSF.serverConfig.extra.fluidBlockPrint) return result;
		if (!(result instanceof BlockState cleared)) return result;
		if (state.getFluidState().isEmpty() || !cleared.getFluidState().isEmpty()) return result;
		return state;
	}
}
