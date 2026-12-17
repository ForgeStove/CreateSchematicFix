package io.github.forgestove.create_schematic_fix.foundation.mixin.create;
import com.simibubi.create.content.fluids.tank.BoilerData;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.util.SchematicPlacementContext;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(FluidTankBlockEntity.class)
public abstract class FluidTankSchematicFixMixin {
	@Shadow public BoilerData boiler;
	@Unique private boolean csf$printedTank;
	@Unique private int csf$heatRefreshTicks;
	@Inject(method = "read(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;Z)V", at = @At("TAIL"))
	private void markPrintedTank(CompoundTag compound, Provider registries, boolean clientPacket, CallbackInfo ci) {
		csf$printedTank = CSF.serverConfig.create.schematicBeDataFix && compound.contains("Uninitialized");
	}
	@Inject(method = "updateConnectivity", at = @At("HEAD"), cancellable = true)
	private void skipConnectivityWhilePlacing(CallbackInfo ci) {
		if (SchematicPlacementContext.isPlacing()) ci.cancel();
	}
	@Inject(method = "tick", at = @At("TAIL"))
	private void refreshBoilerHeat(CallbackInfo ci) {
		if (!csf$printedTank) return;
		var self = (FluidTankBlockEntity) (Object) this;
		var level = self.getLevel();
		if (level == null || level.isClientSide || !self.isController()) return;
		if (csf$heatRefreshTicks++ % 20 != 0) return;
		boiler.needsHeatLevelUpdate = true;
	}
}
