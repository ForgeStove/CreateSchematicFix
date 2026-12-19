package io.github.forgestove.create_schematic_fix.foundation.events;
import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.api.schematic.nbt.SafeNbtWriterRegistry;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
public class FluidTankWriteFix {
	public static void register() {
		SafeNbtWriterRegistry.REGISTRY.register(AllBlockEntityTypes.FLUID_TANK.get(), FluidTankWriteFix::writeSafe);
	}
	private static void writeSafe(BlockEntity be, CompoundTag tag, Provider registries) {
		if (!(be instanceof FluidTankBlockEntity tank)) return;
		tank.writeSafe(tag, registries);
		if (!CSF.serverConfig.fix.fluidTankFix) return;
		tag.putBoolean("Uninitialized", true);
		tag.putInt("Size", 1);
		tag.putInt("Height", 1);
		if (!tag.contains("Window")) tag.putBoolean("Window", true);
	}
}
