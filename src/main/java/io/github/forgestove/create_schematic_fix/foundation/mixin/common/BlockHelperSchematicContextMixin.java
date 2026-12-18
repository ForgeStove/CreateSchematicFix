package io.github.forgestove.create_schematic_fix.foundation.mixin.common;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.foundation.utility.BlockHelper;
import io.github.forgestove.create_schematic_fix.foundation.util.SchematicPlacementContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(BlockHelper.class)
public abstract class BlockHelperSchematicContextMixin {
	@WrapOperation(
		method = "placeSchematicBlock", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"
	)
	)
	private static boolean trackSchematicPlacement(Level world, BlockPos pos, BlockState state, int flags, Operation<Boolean> original) {
		SchematicPlacementContext.enter();
		try {
			return original.call(world, pos, state, flags);
		} finally {
			SchematicPlacementContext.exit();
		}
	}
}
