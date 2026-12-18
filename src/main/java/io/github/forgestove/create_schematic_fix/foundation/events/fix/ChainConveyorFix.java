package io.github.forgestove.create_schematic_fix.foundation.events.fix;
import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.api.schematic.requirement.SchematicRequirementRegistries;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import com.simibubi.create.infrastructure.config.AllConfigs;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
public class ChainConveyorFix {
	public static void register() {
		SchematicRequirementRegistries.BLOCK_ENTITIES.registerProvider(type -> type == AllBlockEntityTypes.CHAIN_CONVEYOR.get()
			? ChainConveyorFix::getRequiredItems
			: null);
	}
	public static List<BlockPos> validConnections(Set<BlockPos> raw) {
		var result = new ArrayList<BlockPos>(raw.size());
		for (var offset : raw) {
			if (offset.equals(BlockPos.ZERO)) continue;
			if (offset.closerThan(BlockPos.ZERO, AllConfigs.server().kinetics.maxChainConveyorLength.get() + 1)) result.add(offset);
		}
		return result;
	}
	private static ItemRequirement getRequiredItems(BlockEntity be, BlockState state) {
		if (!CSF.serverConfig.fix.chainConveyorFix || !(be instanceof ChainConveyorBlockEntity conveyor)) return ItemRequirement.NONE;
		var totalCost = 0;
		for (var pos : validConnections(conveyor.connections)) totalCost += ChainConveyorBlockEntity.getChainCost(pos);
		if (totalCost <= 0) return ItemRequirement.NONE;
		return new ItemRequirement(ItemUseType.CONSUME, new ItemStack(Items.CHAIN, Mth.ceil(totalCost / 2.0)));
	}
}
