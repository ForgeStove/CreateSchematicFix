package io.github.forgestove.create_schematic_fix.foundation.events;
import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.api.schematic.requirement.SchematicRequirementRegistries;
import com.simibubi.create.content.kinetics.chainConveyor.ChainConveyorBlockEntity;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.util.ChainConveyorUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
public class ChainConveyorRequireFix {
	public static void register() {
		SchematicRequirementRegistries.BLOCK_ENTITIES.registerProvider(type -> type == AllBlockEntityTypes.CHAIN_CONVEYOR.get()
			? ChainConveyorRequireFix::getRequiredItems
			: null);
	}
	private static ItemRequirement getRequiredItems(BlockEntity be, BlockState state) {
		if (!CSF.serverConfig.fix.chainConveyorFix || !(be instanceof ChainConveyorBlockEntity conveyor)) return ItemRequirement.NONE;
		var totalCost = 0;
		for (var pos : ChainConveyorUtil.validConnections(conveyor.connections))
			totalCost += ChainConveyorBlockEntity.getChainCost(pos);
		if (totalCost <= 0) return ItemRequirement.NONE;
		return new ItemRequirement(ItemUseType.CONSUME, new ItemStack(Items.CHAIN, Mth.ceil(totalCost / 2.0)));
	}
}
