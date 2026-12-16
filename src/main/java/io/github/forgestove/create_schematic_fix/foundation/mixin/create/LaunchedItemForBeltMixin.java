package io.github.forgestove.create_schematic_fix.foundation.mixin.create;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltPart;
import com.simibubi.create.content.schematics.cannon.LaunchedItem.ForBelt;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.util.ForBeltDataExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;
@Mixin(ForBelt.class)
public abstract class LaunchedItemForBeltMixin implements ForBeltDataExtension {
	@Unique private DyeColor[] csf$colors;
	@Unique private boolean[] csf$covered;
	@Override
	public void csf$setData(DyeColor[] colors, boolean[] covered) {
		csf$colors = colors;
		csf$covered = covered;
	}
	@Inject(method = "serializeNBT", at = @At("TAIL"))
	private void writeBeltData(Provider registries, CallbackInfoReturnable<CompoundTag> cir) {
		var tag = cir.getReturnValue();
		if (csf$colors != null) {
			var ids = new int[csf$colors.length];
			for (var i = 0; i < ids.length; i++) ids[i] = csf$colors[i] == null ? -1 : csf$colors[i].getId();
			tag.putIntArray("Colors", ids);
		}
		if (csf$covered != null) {
			var bytes = new byte[csf$covered.length];
			for (var i = 0; i < bytes.length; i++) bytes[i] = (byte) (csf$covered[i] ? 1 : 0);
			tag.putByteArray("Covered", bytes);
		}
	}
	@Inject(method = "readNBT", at = @At("TAIL"))
	private void readBeltData(CompoundTag nbt, Provider registries, HolderGetter<Block> holderGetter, CallbackInfo ci) {
		if (nbt.contains("Colors")) {
			var ids = nbt.getIntArray("Colors");
			csf$colors = new DyeColor[ids.length];
			for (var i = 0; i < ids.length; i++) csf$colors[i] = ids[i] < 0 ? null : DyeColor.byId(ids[i]);
		}
		if (nbt.contains("Covered")) {
			var bytes = nbt.getByteArray("Covered");
			csf$covered = new boolean[bytes.length];
			for (var i = 0; i < bytes.length; i++) csf$covered[i] = bytes[i] != 0;
		}
	}
	@Inject(method = "place", at = @At("TAIL"))
	private void applyBeltData(Level world, CallbackInfo ci) {
		if (!CSF.serverConfig.create.schematicBeDataFix || csf$colors == null && csf$covered == null) return;
		var self = (ForBelt) (Object) this;
		var state = self.state;
		var offset = BeltBlock.nextSegmentPosition(state, BlockPos.ZERO, state.getValue(BeltBlock.PART) == BeltPart.START);
		if (offset == null) return;
		for (var segment = 0; segment < self.length; segment++) {
			var pos = self.target.offset(offset.getX() * segment, offset.getY() * segment, offset.getZ() * segment);
			if (!(world.getBlockEntity(pos) instanceof BeltBlockEntity belt)) continue;
			if (csf$colors != null && segment < csf$colors.length && csf$colors[segment] != null) {
				belt.color = Optional.of(csf$colors[segment]);
				belt.setChanged();
				belt.sendData();
			}
			if (csf$covered != null && segment < csf$covered.length) belt.setCovered(csf$covered[segment]);
		}
	}
}
