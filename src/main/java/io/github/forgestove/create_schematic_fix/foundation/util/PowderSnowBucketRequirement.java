package io.github.forgestove.create_schematic_fix.foundation.util;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.StackRequirement;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
public class PowderSnowBucketRequirement extends StackRequirement {
	public PowderSnowBucketRequirement() {
		super(new ItemStack(Items.POWDER_SNOW_BUCKET), ItemUseType.CONSUME);
	}
}
