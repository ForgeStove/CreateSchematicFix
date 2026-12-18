package io.github.forgestove.create_schematic_fix.foundation.util;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
public final class FluidRequirementHelper {
	public static FluidStack getRequiredFluid(BlockState state) {
		var fluidState = state.getFluidState();
		if (fluidState.isEmpty() || !fluidState.isSource()) return null;
		if (fluidState.getType().getBucket() == Items.AIR) return null;
		return new FluidStack(fluidState.getType(), 1000);
	}
	public static ItemRequirement addFluidRequirement(BlockState state, ItemRequirement original) {
		if (!CSF.serverConfig.extra.fluidPrint) return original;
		var fluid = getRequiredFluid(state);
		if (fluid == null) return original;
		var fluidRequirement = new ItemRequirement(new FluidStackRequirement(fluid));
		if (original == ItemRequirement.INVALID) return fluidRequirement;
		if (original.isEmpty()) return fluidRequirement;
		return original.union(fluidRequirement);
	}
}
