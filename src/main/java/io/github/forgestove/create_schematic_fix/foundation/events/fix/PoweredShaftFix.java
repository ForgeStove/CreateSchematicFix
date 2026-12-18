package io.github.forgestove.create_schematic_fix.foundation.events.fix;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.schematic.requirement.SchematicRequirementRegistries;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
public class PoweredShaftFix {
	public static void register() {
		SchematicRequirementRegistries.BLOCKS.registerProvider(block -> block == AllBlocks.POWERED_SHAFT.get()
			&& CSF.serverConfig.fix.poweredShaftFix ? PoweredShaftFix::getRequiredItems : null);
	}
	private static ItemRequirement getRequiredItems(BlockState state, @Nullable BlockEntity be) {
		return new ItemRequirement(ItemUseType.CONSUME, AllBlocks.SHAFT.asStack());
	}
}
