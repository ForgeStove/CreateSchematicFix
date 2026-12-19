package io.github.forgestove.create_schematic_fix.foundation.events;
import com.simibubi.create.api.schematic.nbt.SafeNbtWriterRegistry;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportBlock;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Set;
public class FrogportWriteFix {
	public static void register() {
		SafeNbtWriterRegistry.REGISTRY.registerProvider(type -> {
			for (var block : type.getValidBlocks())
				if (block instanceof FrogportBlock) return FrogportWriteFix::writeSafe;
			return null;
		});
	}
	private static void writeSafe(BlockEntity be, CompoundTag tag, Provider registries) {
		if (!CSF.serverConfig.fix.frogportFix) {
			if (be instanceof SmartBlockEntity smart) smart.writeSafe(tag, registries);
			return;
		}
		CompoundTag data = be.saveWithoutMetadata(registries);
		data.getAllKeys().retainAll(Set.of("Target", "AddressFilter", "AcceptsPackages", "PlacedYaw", "Goggles"));
		tag.merge(data);
	}
}
