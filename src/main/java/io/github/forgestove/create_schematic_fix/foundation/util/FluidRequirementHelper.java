package io.github.forgestove.create_schematic_fix.foundation.util;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
public final class FluidRequirementHelper {
	private FluidRequirementHelper() {}
	public static FluidStack getRequiredFluid(BlockState state) {
		if (state.getBlock() instanceof LiquidBlock) {
			var fluidState = state.getFluidState();
			if (!fluidState.isSource()) return null;
			return new FluidStack(fluidState.getType(), 1000);
		}
		if (state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED))
			return new FluidStack(Fluids.WATER, 1000);
		return null;
	}
	public static ItemRequirement addFluidRequirement(BlockState state, ItemRequirement original) {
		if (!CSF.serverConfig.create.schematicBeDataFix || !CSF.serverConfig.create.schematicFluidPrint) return original;
		var fluid = getRequiredFluid(state);
		if (fluid == null) return original;
		ItemRequirement fluidRequirement = new ItemRequirement(new FluidStackRequirement(fluid));
		if (original == ItemRequirement.INVALID) return fluidRequirement;
		if (original.isEmpty()) return fluidRequirement;
		return original.union(fluidRequirement);
	}
}
