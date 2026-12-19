package io.github.forgestove.create_schematic_fix.foundation.mixin.fix.coordinate;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.schematics.SchematicExport;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.events.FactoryPanelCoordinateFix;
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
	private static CompoundTag makeConnectionPositionsRelative(
		StructureTemplate template,
		CompoundTag tag,
		Operation<CompoundTag> original
	) {
		CompoundTag result = original.call(template, tag);
		if (CSF.serverConfig.fix.coordinateFix) FactoryPanelCoordinateFix.makeConnectionPositionsRelative(result);
		return result;
	}
}
