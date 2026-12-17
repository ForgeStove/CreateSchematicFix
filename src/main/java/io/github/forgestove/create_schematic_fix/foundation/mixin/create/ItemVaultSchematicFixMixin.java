package io.github.forgestove.create_schematic_fix.foundation.mixin.create;
import com.simibubi.create.api.contraption.transformable.TransformableBlockEntity;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.util.SchematicPlacementContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ItemVaultBlockEntity.class)
public abstract class ItemVaultSchematicFixMixin implements TransformableBlockEntity {
	@Shadow protected BlockPos controller;
	@Shadow protected BlockPos lastKnownPos;
	@Override
	public void transform(BlockEntity be, StructureTransform transform) {
		if (!CSF.serverConfig.create.schematicBeDataFix || lastKnownPos == null) return;
		var base = ((ItemVaultBlockEntity) (Object) this).getBlockPos();
		if (controller != null) controller = base.offset(transform.applyWithoutOffset(controller.subtract(lastKnownPos)));
		lastKnownPos = base;
	}
	@Inject(method = "updateConnectivity", at = @At("HEAD"), cancellable = true)
	private void skipConnectivityWhilePlacing(CallbackInfo ci) {
		if (SchematicPlacementContext.isPlacing()) ci.cancel();
	}
}
