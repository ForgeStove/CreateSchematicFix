package io.github.forgestove.create_schematic_fix.foundation.mixin.create;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.StackRequirement;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.util.FluidStackRequirement;
import io.github.forgestove.create_schematic_fix.foundation.util.MaterialChecklistFluidAccess;
import io.github.forgestove.create_schematic_fix.foundation.util.SchematicannonFluidExtension;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
@Mixin(SchematicannonBlockEntity.class)
public abstract class SchematicannonFluidFixMixin implements SchematicannonFluidExtension {
	@Unique private final List<IFluidHandler> csf$attachedFluidHandlers = new ArrayList<>();
	@Unique private FluidStack csf$missingFluid = FluidStack.EMPTY;
	@Override
	public FluidStack csf$getMissingFluid() {
		return csf$missingFluid;
	}
	@Inject(method = "findInventories", at = @At("TAIL"))
	private void findFluidHandlers(CallbackInfo ci) {
		var self = (SchematicannonBlockEntity) (Object) this;
		csf$attachedFluidHandlers.clear();
		var level = self.getLevel();
		if (level == null) return;
		var worldPosition = self.getBlockPos();
		for (Direction facing : Iterate.directions) {
			if (!level.isLoaded(worldPosition.relative(facing))) continue;
			BlockEntity blockEntity = level.getBlockEntity(worldPosition.relative(facing));
			if (blockEntity == null) continue;
			var capability = level.getCapability(FluidHandler.BLOCK, blockEntity.getBlockPos(), facing.getOpposite());
			if (capability != null) csf$attachedFluidHandlers.add(capability);
		}
	}
	@Inject(method = "write(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;Z)V", at = @At("TAIL"))
	private void writeMissingFluid(CompoundTag compound, Provider registries, boolean clientPacket, CallbackInfo ci) {
		if (!csf$missingFluid.isEmpty()) compound.put("MissingFluid", csf$missingFluid.saveOptional(registries));
	}
	@Inject(method = "read(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;Z)V", at = @At("TAIL"))
	private void readMissingFluid(CompoundTag compound, Provider registries, boolean clientPacket, CallbackInfo ci) {
		csf$missingFluid = compound.contains("MissingFluid")
			? FluidStack.parseOptional(registries, compound.getCompound("MissingFluid"))
			: FluidStack.EMPTY;
	}
	@Inject(method = "updateChecklist", at = @At("HEAD"))
	private void clearChecklistFluids(CallbackInfo ci) {
		var self = (SchematicannonBlockEntity) (Object) this;
		if (self.checklist instanceof MaterialChecklistFluidAccess access) access.csf$clearRequiredFluids();
	}
	@Inject(method = "grabItemsFromAttachedInventories", at = @At("HEAD"), cancellable = true)
	private void grabFluidFromAttachedHandlers(StackRequirement required, boolean simulate, CallbackInfoReturnable<Boolean> cir) {
		if (!CSF.serverConfig.create.schematicBeDataFix || !CSF.serverConfig.create.schematicFluidPrint) return;
		if (!(required instanceof FluidStackRequirement fluid)) return;
		var self = (SchematicannonBlockEntity) (Object) this;
		var success = csf$grabFluid(fluid.fluid, simulate);
		if (simulate) {
			if (success) csf$missingFluid = FluidStack.EMPTY;
			else if (!self.skipMissing) csf$missingFluid = fluid.fluid.copy();
		} else if (success) csf$missingFluid = FluidStack.EMPTY;
		cir.setReturnValue(success);
	}
	@Unique
	private boolean csf$grabFluid(FluidStack required, boolean simulate) {
		var self = (SchematicannonBlockEntity) (Object) this;
		if (self.hasCreativeCrate) return true;
		csf$attachedFluidHandlers.removeIf(Objects::isNull);
		self.attachedInventories.removeIf(Objects::isNull);
		int needed = required.getAmount();
		var found = 0;
		for (var handler : csf$attachedFluidHandlers) {
			var drained = handler.drain(required.copyWithAmount(needed - found), FluidAction.SIMULATE);
			if (!FluidStack.isSameFluidSameComponents(drained, required)) continue;
			found += drained.getAmount();
			if (found >= needed) break;
		}
		if (found < needed) found += csf$countFluidItems(required, needed - found);
		if (found < needed) return false;
		if (simulate) return true;
		needed = required.getAmount();
		for (var handler : csf$attachedFluidHandlers) {
			var drained = handler.drain(required.copyWithAmount(needed), FluidAction.EXECUTE);
			if (!FluidStack.isSameFluidSameComponents(drained, required)) continue;
			needed -= drained.getAmount();
			if (needed <= 0) break;
		}
		if (needed > 0) needed -= csf$drainFluidItems(self, required, needed);
		return needed <= 0;
	}
	@Unique
	private int csf$countFluidItems(FluidStack required, int needed) {
		var self = (SchematicannonBlockEntity) (Object) this;
		var found = 0;
		for (IItemHandler inventory : self.attachedInventories)
			for (var slot = 0; slot < inventory.getSlots() && found < needed; slot++) {
				ItemStack stack = inventory.getStackInSlot(slot);
				if (stack.isEmpty()) continue;
				var single = stack.copyWithCount(1);
				var handler = single.getCapability(FluidHandler.ITEM);
				if (handler == null) continue;
				var drained = handler.drain(required.copyWithAmount(needed - found), FluidAction.SIMULATE);
				if (!FluidStack.isSameFluidSameComponents(drained, required)) continue;
				found = (int) Math.min(needed, found + (long) drained.getAmount() * stack.getCount());
			}
		return found;
	}
	@Unique
	private int csf$drainFluidItems(SchematicannonBlockEntity self, FluidStack required, int needed) {
		var drainedTotal = 0;
		for (IItemHandler inventory : self.attachedInventories)
			for (var slot = 0; slot < inventory.getSlots() && needed > 0; slot++)
				while (needed > 0) {
					ItemStack stack = inventory.getStackInSlot(slot);
					if (stack.isEmpty()) break;
					var single = stack.copyWithCount(1);
					var handler = single.getCapability(FluidHandler.ITEM);
					if (handler == null) break;
					var simulated = handler.drain(required.copyWithAmount(needed), FluidAction.SIMULATE);
					if (!FluidStack.isSameFluidSameComponents(simulated, required) || simulated.getAmount() <= 0) break;
					var drained = handler.drain(required.copyWithAmount(needed), FluidAction.EXECUTE);
					if (!FluidStack.isSameFluidSameComponents(drained, required) || drained.getAmount() <= 0) break;
					if (inventory.extractItem(slot, 1, false).isEmpty()) break;
					var container = handler.getContainer();
					if (!container.isEmpty()) {
						var remainder = inventory.insertItem(slot, container.copy(), false);
						if (!remainder.isEmpty()) remainder = ItemHandlerHelper.insertItem(inventory, remainder, false);
						if (!remainder.isEmpty() && self.getLevel() != null)
							Block.popResource(self.getLevel(), self.getBlockPos(), remainder);
					}
					drainedTotal += drained.getAmount();
					needed -= drained.getAmount();
				}
		return drainedTotal;
	}
}
