package io.github.forgestove.create_schematic_fix.foundation.mixin.fix.arm;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.schematics.SchematicPrinter;
import com.simibubi.create.content.schematics.SchematicPrinter.PrintStage;
import io.github.forgestove.create_schematic_fix.CSF;
import net.createmod.catnip.levelWrappers.SchematicLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Comparator;
import java.util.List;
@Mixin(SchematicPrinter.class)
public abstract class SchematicPrinterArmFixMixin {
	@Shadow private SchematicLevel blockReader;
	@Shadow private BlockPos schematicAnchor;
	@Shadow private PrintStage printStage;
	@Shadow private List<BlockPos> deferredBlocks;
	@Inject(method = "tryAdvanceCurrentPos", at = @At("RETURN"))
	private void sortDeferredOnFinish(CallbackInfoReturnable<Boolean> cir) {
		if (!CSF.serverConfig.fix.mechanicalArmFix) return;
		if (printStage == PrintStage.DEFERRED_BLOCKS) csf$sortArmsLast();
	}
	@Inject(method = "fromTag", at = @At("TAIL"))
	private void sortDeferredOnRestore(CompoundTag compound, boolean clientPacket, CallbackInfo ci) {
		if (!CSF.serverConfig.fix.mechanicalArmFix) return;
		if (printStage == PrintStage.DEFERRED_BLOCKS) csf$sortArmsLast();
	}
	@Unique
	private void csf$sortArmsLast() {
		if (deferredBlocks.size() < 2 || blockReader == null || schematicAnchor == null) return;
		deferredBlocks.sort(Comparator.comparing(pos -> AllBlocks.MECHANICAL_ARM.has(blockReader.getBlockState(schematicAnchor.offset(pos)))));
	}
}
