package io.github.forgestove.create_schematic_fix.foundation.events;
import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.api.schematic.nbt.SafeNbtWriterRegistry;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
public class FactoryPanelWriteFix {
	public static void register() {
		SafeNbtWriterRegistry.REGISTRY.register(AllBlockEntityTypes.FACTORY_PANEL.get(), FactoryPanelWriteFix::writeSafe);
	}
	private static void writeSafe(BlockEntity be, CompoundTag tag, Provider registries) {
		if (!CSF.serverConfig.fix.factoryPanelFix) {
			if (be instanceof SmartBlockEntity smart) smart.writeSafe(tag, registries);
			return;
		}
		CompoundTag data = be.saveWithoutMetadata(registries);
		for (var key : data.getAllKeys()) {
			if (!(data.get(key) instanceof CompoundTag panelTag)) continue;
			panelTag.remove("Craft");
			panelTag.remove("Promises");
		}
		tag.merge(data);
	}
}
