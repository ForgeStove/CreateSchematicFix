package io.github.forgestove.create_schematic_fix.foundation.mixin.create;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import com.simibubi.create.infrastructure.config.AllConfigs;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
@Mixin(ChainConveyorBlockEntity.class)
public abstract class ChainConveyorSchematicFixMixin {
	@Shadow public Set<BlockPos> connections;
	@Unique
	private static List<BlockPos> csf$validConnections(Set<BlockPos> raw) {
		var result = new ArrayList<BlockPos>(raw.size());
		for (var offset : raw) {
			if (offset.equals(BlockPos.ZERO)) continue;
			if (offset.closerThan(BlockPos.ZERO, AllConfigs.server().kinetics.maxChainConveyorLength.get() + 1)) result.add(offset);
		}
		return result;
	}
	@Inject(method = "getRequiredItems", at = @At("HEAD"), cancellable = true)
	private void requireChainsForConnections(BlockState state, CallbackInfoReturnable<ItemRequirement> cir) {
		if (!CSF.serverConfig.create.schematicBeDataFix) return;
		var totalCost = 0;
		for (var pos : csf$validConnections(connections)) totalCost += ChainConveyorBlockEntity.getChainCost(pos);
		if (totalCost <= 0) return;
		cir.setReturnValue(new ItemRequirement(ItemUseType.CONSUME, new ItemStack(Items.CHAIN, Mth.ceil(totalCost / 2.0))));
	}
	@Inject(
		method = "read(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;Z)V", at = @At(
		value = "INVOKE", target = "Lcom/simibubi/create/content/kinetics/chainConveyor/ChainConveyorBlockEntity;updateBoxWorldPositions()V"
	)
	)
	private void dropPendingConnections(CompoundTag compound, Provider registries, boolean clientPacket, CallbackInfo ci) {
		if (!CSF.serverConfig.create.schematicBeDataFix) return;
		var self = (ChainConveyorBlockEntity) (Object) this;
		var level = self.getLevel();
		if (level == null || level.isClientSide) return;
		var pos = self.getBlockPos();
		var valid = csf$validConnections(connections);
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
		if (!CSF.serverConfig.create.schematicBeDataFix) return;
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
