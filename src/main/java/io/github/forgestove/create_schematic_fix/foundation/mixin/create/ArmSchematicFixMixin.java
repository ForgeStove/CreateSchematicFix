package io.github.forgestove.create_schematic_fix.foundation.mixin.create;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes.BlazeBurnerPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint.Mode;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
@Mixin(ArmBlockEntity.class)
public abstract class ArmSchematicFixMixin extends KineticBlockEntity {
	@Shadow boolean updateInteractionPoints;
	@Shadow ListTag interactionPointTag;
	@Shadow List<ArmInteractionPoint> inputs;
	@Shadow List<ArmInteractionPoint> outputs;
	@Unique private ListTag csf$pendingPoints = new ListTag();
	protected ArmSchematicFixMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}
	@Shadow
	protected abstract boolean isAreaActuallyLoaded(BlockPos center, int range);
	@Inject(method = "initInteractionPoints", at = @At("HEAD"), cancellable = true)
	private void initSchematicPoints(CallbackInfo ci) {
		if (!CSF.serverConfig.create.schematicBeDataFix) return;
		if (!updateInteractionPoints || interactionPointTag == null) return;
		if (!wasMoved) return;
		var self = (ArmBlockEntity) (Object) this;
		var level = self.getLevel();
		if (level == null || level.isClientSide) return;
		if (!isAreaActuallyLoaded(self.getBlockPos(), ArmBlockEntity.getRange() + 1)) return;
		inputs.clear();
		outputs.clear();
		csf$pendingPoints = new ListTag();
		var hasBlazeBurner = false;
		for (var raw : interactionPointTag) {
			if (!(raw instanceof CompoundTag tag)) continue;
			var point = ArmInteractionPoint.deserialize(tag, level, self.getBlockPos());
			if (point == null) {
				csf$pendingPoints.add(tag.copy());
				continue;
			}
			if (point.getMode() == Mode.DEPOSIT) outputs.add(point);
			else inputs.add(point);
			hasBlazeBurner |= point instanceof BlazeBurnerPoint;
		}
		if (hasBlazeBurner) award(AllAdvancements.ARM_BLAZE_BURNER);
		if (outputs.size() >= 10) award(AllAdvancements.ARM_MANY_TARGETS);
		updateInteractionPoints = false;
		sendData();
		setChanged();
		ci.cancel();
	}
	@Inject(method = "tick", at = @At("TAIL"))
	private void retryPendingPoints(CallbackInfo ci) {
		if (!CSF.serverConfig.create.schematicBeDataFix || csf$pendingPoints.isEmpty()) return;
		var self = (ArmBlockEntity) (Object) this;
		var level = self.getLevel();
		if (level == null || level.isClientSide) return;
		var changed = false;
		for (var i = csf$pendingPoints.size() - 1; i >= 0; i--) {
			if (!(csf$pendingPoints.get(i) instanceof CompoundTag tag)) continue;
			var point = ArmInteractionPoint.deserialize(tag, level, self.getBlockPos());
			if (point == null) continue;
			if (point.getMode() == Mode.DEPOSIT) outputs.add(point);
			else inputs.add(point);
			csf$pendingPoints.remove(i);
			changed = true;
		}
		if (!changed) return;
		sendData();
		setChanged();
	}
}
