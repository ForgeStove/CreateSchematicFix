package io.github.forgestove.create_schematic_fix.foundation.util;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.StackRequirement;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
public class FluidStackRequirement extends StackRequirement {
	public final FluidStack fluid;
	public FluidStackRequirement(FluidStack fluid) {
		super(createIcon(fluid), ItemUseType.CONSUME);
		this.fluid = fluid;
	}
	private static ItemStack createIcon(FluidStack fluid) {
		Item bucket = fluid.getFluid().getBucket();
		return new ItemStack(bucket);
	}
}
