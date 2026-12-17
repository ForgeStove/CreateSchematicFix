package io.github.forgestove.create_schematic_fix.foundation.events;
import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.schematic.nbt.SafeNbtWriterRegistry;
import com.simibubi.create.api.schematic.requirement.SchematicRequirementRegistries;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltSlope;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

import java.util.ArrayList;
@EventBusSubscriber(modid = CSF.ID)
public final class SchematicBlockEntityFix {
	public static final String RELATIVE_POSITIONS_KEY = "RelativePositions";
	@SubscribeEvent
	private static void onCommonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			SafeNbtWriterRegistry.REGISTRY.register(
				AllBlockEntityTypes.FACTORY_PANEL.get(),
				(be, tag, registries) -> writeData(be, tag, registries, CSF.serverConfig.fix.factoryPanelFix)
			);
			SafeNbtWriterRegistry.REGISTRY.register(
				AllBlockEntityTypes.PACKAGE_FROGPORT.get(),
				(be, tag, registries) -> writeData(be, tag, registries, CSF.serverConfig.fix.frogportFix)
			);
			SafeNbtWriterRegistry.REGISTRY.register(AllBlockEntityTypes.BELT.get(), SchematicBlockEntityFix::writeBeltData);
			SafeNbtWriterRegistry.REGISTRY.register(AllBlockEntityTypes.FLUID_TANK.get(), SchematicBlockEntityFix::writeFluidTankData);
			SafeNbtWriterRegistry.REGISTRY.register(AllBlockEntityTypes.ITEM_VAULT.get(), SchematicBlockEntityFix::writeVaultData);
			SchematicRequirementRegistries.BLOCKS.register(
				AllBlocks.POWERED_SHAFT.get(),
				(state, be) -> CSF.serverConfig.fix.poweredShaftFix
					? new ItemRequirement(ItemUseType.CONSUME, AllBlocks.SHAFT.asStack())
					: ItemRequirement.INVALID
			);
		});
	}
	private static void writeData(BlockEntity be, CompoundTag tag, Provider registries, boolean enabled) {
		if (!enabled) {
			if (be instanceof SmartBlockEntity smart) smart.writeSafe(tag, registries);
			return;
		}
		CompoundTag data = be.saveWithoutMetadata(registries);
		data.remove("Inventory");
		for (var key : new ArrayList<>(data.getAllKeys())) {
			CompoundTag panelTag = data.getCompound(key);
			if (panelTag.isEmpty()) continue;
			panelTag.remove("Craft");
			panelTag.remove("Promises");
			data.put(key, panelTag);
		}
		tag.merge(data);
	}
	private static void writeBeltData(BlockEntity be, CompoundTag tag, Provider registries) {
		if (!(be instanceof BeltBlockEntity belt)) return;
		if (!CSF.serverConfig.fix.beltFix) {
			belt.writeSafe(tag, registries);
			return;
		}
		CompoundTag data = belt.saveWithoutMetadata(registries);
		data.remove("Inventory");
		var level = belt.getLevel();
		if (level != null) {
			var state = belt.getBlockState();
			var covered = state.getValue(BeltBlock.CASING)
				&& state.getValue(BeltBlock.SLOPE) == BeltSlope.HORIZONTAL
				&& BeltBlock.isBlockCoveringBelt(level, belt.getBlockPos().above());
			data.putBoolean("Covered", covered);
		}
		tag.merge(data);
	}
	private static void writeFluidTankData(BlockEntity be, CompoundTag tag, Provider registries) {
		if (!(be instanceof FluidTankBlockEntity tank)) return;
		tank.writeSafe(tag, registries);
		if (!CSF.serverConfig.fix.fluidTankFix) return;
		tag.putBoolean("Uninitialized", true);
		tag.putInt("Size", 1);
		tag.putInt("Height", 1);
		if (!tag.contains("Window")) tag.putBoolean("Window", true);
	}
	private static void writeVaultData(BlockEntity be, CompoundTag tag, Provider registries) {
		if (!(be instanceof ItemVaultBlockEntity vault)) return;
		if (!CSF.serverConfig.fix.itemVaultFix) {
			vault.writeSafe(tag, registries);
			return;
		}
		if (vault.isController()) {
			tag.putInt("Size", vault.getWidth());
			tag.putInt("Length", vault.getHeight());
			return;
		}
		if (vault.getBlockPos().equals(vault.getLastKnownPos())) tag.put("Controller", NbtUtils.writeBlockPos(vault.getController()));
		else {
			tag.putBoolean("Uninitialized", true);
			tag.putInt("Size", 1);
			tag.putInt("Length", 1);
		}
	}
	public static void makeGaugePositionsRelative(CompoundTag templateTag) {
		ListTag palette = templateTag.getList("palette", Tag.TAG_COMPOUND);
		ListTag blocks = templateTag.getList("blocks", Tag.TAG_COMPOUND);
		String gaugeId = AllBlocks.FACTORY_GAUGE.getId().toString();
		for (var i = 0; i < blocks.size(); i++) {
			CompoundTag blockTag = blocks.getCompound(i);
			int stateIndex = blockTag.getInt("state");
			if (stateIndex < 0 || stateIndex >= palette.size()) continue;
			if (!palette.getCompound(stateIndex).getString("Name").equals(gaugeId)) continue;
			if (!blockTag.contains("nbt", Tag.TAG_COMPOUND)) continue;
			ListTag posList = blockTag.getList("pos", Tag.TAG_INT);
			if (posList.size() < 3) continue;
			var origin = new BlockPos(posList.getInt(0), posList.getInt(1), posList.getInt(2));
			CompoundTag beTag = blockTag.getCompound("nbt");
			var changed = false;
			for (var key : new ArrayList<>(beTag.getAllKeys())) {
				CompoundTag panelTag = beTag.getCompound(key);
				if (panelTag.isEmpty()) continue;
				if (panelTag.contains("Targeting", Tag.TAG_LIST)) changed |= shiftPosList(panelTag, "Targeting", origin, false);
				if (panelTag.contains("TargetedBy", Tag.TAG_LIST)) changed |= shiftPosList(panelTag, "TargetedBy", origin, true);
				if (panelTag.contains("TargetedByLinks", Tag.TAG_LIST)) changed |= shiftPosList(panelTag, "TargetedByLinks", origin, true);
			}
			if (changed) beTag.putBoolean(RELATIVE_POSITIONS_KEY, true);
		}
	}
	private static boolean shiftPosList(CompoundTag panelTag, String listKey, BlockPos origin, boolean nestedPosition) {
		ListTag list = panelTag.getList(listKey, Tag.TAG_COMPOUND);
		if (list.isEmpty()) return false;
		for (var i = 0; i < list.size(); i++) {
			CompoundTag entry = list.getCompound(i);
			if (nestedPosition) {
				CompoundTag positionTag = entry.getCompound("position");
				if (shiftPos(positionTag, origin)) entry.put("position", positionTag);
			} else shiftPos(entry, origin);
			list.set(i, entry);
		}
		panelTag.put(listKey, list);
		return true;
	}
	private static boolean shiftPos(CompoundTag parent, BlockPos origin) {
		if (!parent.contains("pos", Tag.TAG_COMPOUND)) return false;
		CompoundTag posTag = parent.getCompound("pos");
		var pos = new BlockPos(posTag.getInt("x"), posTag.getInt("y"), posTag.getInt("z"));
		parent.put("pos", NbtUtils.writeBlockPos(pos.subtract(origin)));
		return true;
	}
}
