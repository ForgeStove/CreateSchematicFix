package io.github.forgestove.create_schematic_fix.foundation.events;
import com.simibubi.create.api.schematic.nbt.SafeNbtWriterRegistry;
import com.simibubi.create.content.logistics.packager.PackagerBlock;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
public class PackagerWriteFix {
	public static void register() {
		SafeNbtWriterRegistry.REGISTRY.registerProvider(type -> {
			for (var block : type.getValidBlocks())
				if (block instanceof PackagerBlock) return PackagerWriteFix::writeSafe;
			return null;
		});
	}
	private static void writeSafe(BlockEntity be, CompoundTag tag, Provider registries) {
		if (!(be instanceof PackagerBlockEntity packager)) return;
		packager.writeSafe(tag, registries);
		if (!CSF.serverConfig.fix.packagerFix) return;
		tag.putBoolean("Active", packager.redstonePowered);
	}
}
