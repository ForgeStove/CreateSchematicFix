package io.github.forgestove.create_schematic_fix.foundation.mixin.fix.chainconveyor;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.events.fix.ChainConveyorFix;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.Set;
@Mixin(ChainConveyorBlockEntity.class)
public abstract class ChainConveyorSchematicFixMixin {
	@Shadow public Set<BlockPos> connections;
	@Inject(
		method = "read(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;Z)V", at = @At(
		value = "INVOKE", target = "Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorBlockEntity;updateBoxWorldPositions()V"
	)
	)
	private void dropPendingConnections(CompoundTag compound, Provider registries, boolean clientPacket, CallbackInfo ci) {
		if (!CSF.serverConfig.fix.chainConveyorFix) return;
		var self = (ChainConveyorBlockEntity) (Object) this;
		var level = self.getLevel();
		if (level == null || level.isClientSide) return;
		var pos = self.getBlockPos();
		var valid = ChainConveyorFix.validConnections(connections);
		valid.removeIf(connection -> {
			var target = pos.offset(connection);
			return level.isLoaded(target) && !(level.getBlockEntity(target) instanceof ChainConveyorBlockEntity);
		});
		connections = new HashSet<>(valid);
	}
	@Inject(
		method = "read(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;Z)V", at = @At("TAIL")
	)
	private void restoreReciprocalConnections(CompoundTag compound, Provider registries, boolean clientPacket, CallbackInfo ci) {
		if (!CSF.serverConfig.fix.chainConveyorFix) return;
		var self = (ChainConveyorBlockEntity) (Object) this;
		var level = self.getLevel();
		if (level == null || level.isClientSide) return;
		var pos = self.getBlockPos();
		var restored = false;
		for (var connection : connections) {
			var target = pos.offset(connection);
			if (!(level.getBlockEntity(target) instanceof ChainConveyorBlockEntity other)) continue;
			if (other == self) continue;
			if (other.connections.contains(connection.multiply(-1))) continue;
			other.addConnectionTo(pos);
			restored = true;
		}
		if (restored) self.notifyUpdate();
	}
}
