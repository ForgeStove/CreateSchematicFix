package io.github.forgestove.create_schematic_fix.foundation.events;
import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.api.schematic.nbt.SafeNbtWriterRegistry;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
public class BeltWriteFix {
	public static void register() {
		SafeNbtWriterRegistry.REGISTRY.register(AllBlockEntityTypes.BELT.get(), BeltWriteFix::writeSafe);
	}
	private static void writeSafe(BlockEntity be, CompoundTag tag, Provider registries) {
		if (!(be instanceof BeltBlockEntity belt)) return;
		if (!CSF.serverConfig.fix.beltFix) {
			belt.writeSafe(tag, registries);
			return;
		}
		CompoundTag data = belt.saveWithoutMetadata(registries);
		data.remove("Inventory");
		tag.merge(data);
	}
}
