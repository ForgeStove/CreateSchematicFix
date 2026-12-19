package io.github.forgestove.create_schematic_fix.foundation.events;
import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.api.schematic.nbt.SafeNbtWriterRegistry;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.entity.BlockEntity;
public class ItemVaultWriteFix {
	public static void register() {
		SafeNbtWriterRegistry.REGISTRY.register(AllBlockEntityTypes.ITEM_VAULT.get(), ItemVaultWriteFix::writeSafe);
	}
	private static void writeSafe(BlockEntity be, CompoundTag tag, Provider registries) {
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
}
