package io.github.forgestove.create_schematic_fix.foundation.events.fix;
import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.api.schematic.nbt.SafeNbtWriterRegistry;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
public class FactoryPanelFix {
	public static void register() {
		SafeNbtWriterRegistry.REGISTRY.register(AllBlockEntityTypes.FACTORY_PANEL.get(), FactoryPanelFix::writeSafe);
	}
	private static void writeSafe(BlockEntity be, CompoundTag tag, Provider registries) {
		if (!CSF.serverConfig.fix.factoryPanelFix) {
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
}
