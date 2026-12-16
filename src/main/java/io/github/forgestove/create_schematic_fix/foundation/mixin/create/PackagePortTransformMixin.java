package io.github.forgestove.create_schematic_fix.foundation.mixin.create;
import com.simibubi.create.api.contraption.transformable.TransformableBlockEntity;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.logistics.packagePort.PackagePortBlockEntity;
import com.simibubi.create.content.logistics.packagePort.PackagePortTarget;
import com.simibubi.create.content.logistics.packagePort.PackagePortTarget.ChainConveyorFrogportTarget;
import io.github.forgestove.create_schematic_fix.CSF;
import net.createmod.catnip.levelWrappers.SchematicLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
@Mixin(PackagePortBlockEntity.class)
public abstract class PackagePortTransformMixin implements TransformableBlockEntity {
	@Shadow public PackagePortTarget target;
	@Override
	public void transform(BlockEntity blockEntity, StructureTransform transform) {
		if (!CSF.serverConfig.create.schematicCoordinateFix) return;
		if (!(blockEntity.getLevel() instanceof SchematicLevel)) return;
		if (target == null) return;
		target.relativePos = transform.applyWithoutOffset(target.relativePos);
		if (target instanceof ChainConveyorFrogportTarget chainTarget && chainTarget.connection != null)
			chainTarget.connection = transform.applyWithoutOffset(chainTarget.connection);
	}
}
