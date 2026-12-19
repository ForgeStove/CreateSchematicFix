package io.github.forgestove.create_schematic_fix.foundation.mixin.fluid;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.StackRequirement;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.util.FluidStackRequirement;
import io.github.forgestove.create_schematic_fix.foundation.util.PowderSnowBucketRequirement;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
@Mixin(SchematicannonBlockEntity.class)
public abstract class SchematicannonFluidFixMixin {
	@Unique private final List<IFluidHandler> csf$attachedFluidHandlers = new ArrayList<>();
	@Inject(method = "findInventories", at = @At("TAIL"))
	private void findFluidHandlers(CallbackInfo ci) {
		var self = (SchematicannonBlockEntity) (Object) this;
		csf$attachedFluidHandlers.clear();
		var level = self.getLevel();
		if (level == null || level.isClientSide) return;
		var worldPosition = self.getBlockPos();
		var seen = Collections.newSetFromMap(new IdentityHashMap<>());
		for (Direction facing : Iterate.directions) {
			if (!level.isLoaded(worldPosition.relative(facing))) continue;
			BlockEntity blockEntity = level.getBlockEntity(worldPosition.relative(facing));
			if (blockEntity == null) continue;
			var capability = level.getCapability(FluidHandler.BLOCK, blockEntity.getBlockPos(), facing.getOpposite());
			if (capability != null && seen.add(capability)) csf$attachedFluidHandlers.add(capability);
		}
	}
	@Inject(method = "grabItemsFromAttachedInventories", at = @At("HEAD"), cancellable = true)
	private void grabFluidFromAttachedHandlers(StackRequirement required, boolean simulate, CallbackInfoReturnable<Boolean> cir) {
		if (required instanceof PowderSnowBucketRequirement) {
			cir.setReturnValue(csf$grabPowderSnowBucket(simulate));
			return;
		}
		if (!(required instanceof FluidStackRequirement fluid)) return;
		if (!CSF.serverConfig.extra.fluidBlockPrint && !CSF.serverConfig.extra.fluidContainerPrint) {
			cir.setReturnValue(false);
			return;
		}
		cir.setReturnValue(csf$grabFluid(fluid.fluid, simulate));
	}
	@Unique
	private boolean csf$grabPowderSnowBucket(boolean simulate) {
		var self = (SchematicannonBlockEntity) (Object) this;
		if (self.hasCreativeCrate) return true;
		self.attachedInventories.removeIf(Objects::isNull);
		for (IItemHandler inventory : self.attachedInventories)
			for (var slot = 0; slot < inventory.getSlots(); slot++) {
				var stack = inventory.getStackInSlot(slot);
				if (!stack.is(Items.POWDER_SNOW_BUCKET)) continue;
				if (!simulate) {
					if (inventory.extractItem(slot, 1, false).isEmpty()) return false;
					var remainder = inventory.insertItem(slot, new ItemStack(Items.BUCKET), false);
					if (!remainder.isEmpty()) remainder = ItemHandlerHelper.insertItem(inventory, remainder, false);
					if (!remainder.isEmpty() && self.getLevel() != null) Block.popResource(self.getLevel(), self.getBlockPos(), remainder);
				}
				return true;
			}
		return false;
	}
	@Unique
	private boolean csf$grabFluid(FluidStack required, boolean simulate) {
		var self = (SchematicannonBlockEntity) (Object) this;
		if (self.hasCreativeCrate) return true;
		csf$attachedFluidHandlers.removeIf(Objects::isNull);
		self.attachedInventories.removeIf(Objects::isNull);
		if (csf$countAvailableFluid(required) < required.getAmount()) return false;
		if (simulate) return true;
		csf$drainFluid(self, required);
		return true;
	}
	@Unique
	private int csf$countAvailableFluid(FluidStack required) {
		var found = 0;
		for (var handler : csf$attachedFluidHandlers) {
			if (found >= required.getAmount()) break;
			var drained = handler.drain(required.copyWithAmount(required.getAmount() - found), FluidAction.SIMULATE);
			if (drained.isEmpty() || !FluidStack.isSameFluidSameComponents(drained, required)) continue;
			found += drained.getAmount();
		}
		if (found < required.getAmount()) found += csf$countFluidItems(required, required.getAmount() - found);
		return found;
	}
	@Unique
	private void csf$drainFluid(SchematicannonBlockEntity self, FluidStack required) {
		int needed = required.getAmount();
		for (var handler : csf$attachedFluidHandlers) {
			if (needed <= 0) break;
			var drained = handler.drain(required.copyWithAmount(needed), FluidAction.EXECUTE);
			if (drained.isEmpty() || !FluidStack.isSameFluidSameComponents(drained, required)) continue;
			needed -= drained.getAmount();
		}
		if (needed > 0) csf$drainFluidItems(self, required, needed);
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
	private void csf$drainFluidItems(SchematicannonBlockEntity self, FluidStack required, int needed) {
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
					needed -= drained.getAmount();
				}
	}
}
