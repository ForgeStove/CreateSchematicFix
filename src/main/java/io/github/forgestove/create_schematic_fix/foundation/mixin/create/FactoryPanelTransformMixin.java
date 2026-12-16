package io.github.forgestove.create_schematic_fix.foundation.mixin.create;
import com.simibubi.create.api.contraption.transformable.TransformableBlockEntity;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnection;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.events.SchematicBlockEntityFix;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.ref.WeakReference;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
@Mixin(FactoryPanelBlockEntity.class)
public abstract class FactoryPanelTransformMixin implements TransformableBlockEntity {
	@Shadow public EnumMap<PanelSlot, FactoryPanelBehaviour> panels;
	@Unique private boolean csf$relativePositions;
	@Inject(method = "read", at = @At("HEAD"))
	private void readRelativeMarker(CompoundTag tag, Provider registries, boolean clientPacket, CallbackInfo ci) {
		csf$relativePositions = tag.getBoolean(SchematicBlockEntityFix.RELATIVE_POSITIONS_KEY);
	}
	@Override
	public void transform(BlockEntity blockEntity, StructureTransform transform) {
		if (!CSF.serverConfig.create.schematicCoordinateFix || !csf$relativePositions) return;
		BlockPos origin = blockEntity.getBlockPos();
		for (FactoryPanelBehaviour behaviour : panels.values()) {
			if (!behaviour.active) continue;
			var targeting = new HashSet<FactoryPanelPosition>();
			for (FactoryPanelPosition pos : behaviour.targeting)
				targeting.add(new FactoryPanelPosition(transform.applyWithoutOffset(pos.pos()).offset(origin), pos.slot()));
			behaviour.targeting = targeting;
			var targetedBy = new HashMap<FactoryPanelPosition, FactoryPanelConnection>();
			behaviour.targetedBy.forEach((key, conn) -> {
				conn.from = new FactoryPanelPosition(transform.applyWithoutOffset(conn.from.pos()).offset(origin), conn.from.slot());
				conn.path.clear();
				conn.cachedSource = new WeakReference<>(null);
				targetedBy.put(new FactoryPanelPosition(transform.applyWithoutOffset(key.pos()).offset(origin), key.slot()), conn);
			});
			behaviour.targetedBy = targetedBy;
			var targetedByLinks = new HashMap<BlockPos, FactoryPanelConnection>();
			behaviour.targetedByLinks.forEach((key, conn) -> {
				conn.from = new FactoryPanelPosition(transform.applyWithoutOffset(conn.from.pos()).offset(origin), conn.from.slot());
				conn.path.clear();
				conn.cachedSource = new WeakReference<>(null);
				targetedByLinks.put(transform.applyWithoutOffset(key).offset(origin), conn);
			});
			behaviour.targetedByLinks = targetedByLinks;
		}
	}
}
