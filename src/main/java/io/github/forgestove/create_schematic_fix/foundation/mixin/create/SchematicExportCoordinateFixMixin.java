package io.github.forgestove.create_schematic_fix.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.schematics.SchematicExport;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.events.SchematicBlockEntityFix;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(SchematicExport.class)
public abstract class SchematicExportCoordinateFixMixin {
	@WrapOperation(
		method = "saveSchematic", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;save(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;"
	)
	)
	private static CompoundTag makeGaugePositionsRelative(StructureTemplate template, CompoundTag tag, Operation<CompoundTag> original) {
		CompoundTag result = original.call(template, tag);
		if (CSF.serverConfig.create.schematicCoordinateFix) SchematicBlockEntityFix.makeGaugePositionsRelative(result);
		return result;
	}
}
