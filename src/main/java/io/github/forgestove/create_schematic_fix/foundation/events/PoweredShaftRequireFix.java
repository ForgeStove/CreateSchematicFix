package io.github.forgestove.create_schematic_fix.foundation.events;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.schematic.requirement.SchematicRequirementRegistries;
import com.simibubi.create.content.kinetics.steamEngine.PoweredShaftBlock;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
public class PoweredShaftRequireFix {
	public static void register() {
		SchematicRequirementRegistries.BLOCKS.registerProvider(block -> block instanceof PoweredShaftBlock
			&& CSF.serverConfig.fix.poweredShaftFix ? PoweredShaftRequireFix::getRequiredItems : null);
	}
	private static ItemRequirement getRequiredItems(BlockState state, @Nullable BlockEntity be) {
		return new ItemRequirement(ItemUseType.CONSUME, AllBlocks.SHAFT.asStack());
	}
}
