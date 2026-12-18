package io.github.forgestove.create_schematic_fix.foundation.mixin.fix.belt;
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
	@Unique private DyeColor csf$color;
	@Override
	public void csf$setColor(DyeColor color) {
		csf$color = color;
	}
	@Inject(method = "serializeNBT", at = @At("TAIL"))
	private void writeBeltData(Provider registries, CallbackInfoReturnable<CompoundTag> cir) {
		if (csf$color != null) cir.getReturnValue().putInt("Dye", csf$color.getId());
	}
	@Inject(method = "readNBT", at = @At("TAIL"))
	private void readBeltData(CompoundTag nbt, Provider registries, HolderGetter<Block> holderGetter, CallbackInfo ci) {
		if (nbt.contains("Dye")) csf$color = DyeColor.byId(nbt.getInt("Dye"));
	}
	@Inject(method = "place", at = @At("TAIL"))
	private void applyBeltData(Level world, CallbackInfo ci) {
		if (!CSF.serverConfig.fix.beltFix) return;
		var self = (ForBelt) (Object) this;
		var state = self.state;
		var offset = BeltBlock.nextSegmentPosition(state, BlockPos.ZERO, state.getValue(BeltBlock.PART) == BeltPart.START);
		if (offset == null) return;
		for (var segment = 0; segment < self.length; segment++) {
			var pos = self.target.offset(offset.getX() * segment, offset.getY() * segment, offset.getZ() * segment);
			if (!(world.getBlockEntity(pos) instanceof BeltBlockEntity belt)) continue;
			if (csf$color != null) {
				belt.color = Optional.of(csf$color);
				belt.setChanged();
				belt.sendData();
			}
			var segmentState = world.getBlockState(pos);
			if (segmentState.getBlock() instanceof BeltBlock beltBlock) beltBlock.updateCoverProperty(world, pos, segmentState);
		}
	}
}
