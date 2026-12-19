package io.github.forgestove.create_schematic_fix.foundation.util;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.content.schematics.requirement.ItemRequirement.ItemUseType;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.CauldronFluidContent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
public final class FluidRequirementHelper {
	public static final String PRINTED_FLUIDS_KEY = "PrintedFluids";
	@Nullable
	private static Fluid getPowderSnowFluid() {
		var fluid = Mods.fluidlogistics.getFluid("powder_snow");
		return Mods.fluidlogistics.contains(fluid) ? fluid : null;
	}
	private static ItemRequirement powderSnowRequirement() {
		var fluid = getPowderSnowFluid();
		return fluid != null
			? new ItemRequirement(new FluidStackRequirement(new FluidStack(fluid, 1000)))
			: new ItemRequirement(new PowderSnowBucketRequirement());
	}
	public static boolean isPrintable(FluidStack fluid) {
		if (fluid.isEmpty()) return false;
		return fluid.getFluid().getBucket() != Items.AIR;
	}
	@Nullable
	public static FluidStack getCauldronFluid(BlockState state) {
		var content = CauldronFluidContent.getForBlock(state.getBlock());
		if (content == null || content.fluid == Fluids.EMPTY || content.currentLevel(state) <= 0) return null;
		var fluid = new FluidStack(content.fluid, 1000);
		return isPrintable(fluid) ? fluid : null;
	}
	public static List<FluidStack> getRequiredFluids(BlockState state, @Nullable BlockEntity be) {
		var result = new ArrayList<FluidStack>();
		if (CSF.serverConfig.extra.fluidContainerPrint)
			for (var fluid : getContainerFluids(state, be)) addFluid(result, fluid);
		if (CSF.serverConfig.extra.fluidBlockPrint && getCauldronFluid(state) == null) {
			var fluidState = state.getFluidState();
			if (!fluidState.isEmpty() && fluidState.isSource()) addFluid(result, new FluidStack(fluidState.getType(), 1000));
		}
		return result;
	}
	public static List<FluidStack> getContainerFluids(BlockState state, @Nullable BlockEntity be) {
		var result = new ArrayList<FluidStack>();
		if (!CSF.serverConfig.extra.fluidContainerPrint) return result;
		var cauldronFluid = getCauldronFluid(state);
		if (cauldronFluid != null) {
			result.add(cauldronFluid);
			return result;
		}
		if (be != null) collectContainerFluids(be, result);
		return result;
	}
	private static void collectContainerFluids(BlockEntity be, List<FluidStack> result) {
		var handler = getFluidHandler(be.getLevel(), be);
		if (handler == null) return;
		for (var tank = 0; tank < handler.getTanks(); tank++) {
			var fluid = handler.getFluidInTank(tank);
			if (isPrintable(fluid)) addFluid(result, fluid.copy());
		}
	}
	private static void addFluid(List<FluidStack> result, FluidStack fluid) {
		if (!isPrintable(fluid)) return;
		for (var existing : result) {
			if (!FluidStack.isSameFluidSameComponents(existing, fluid)) continue;
			existing.setAmount(existing.getAmount() + fluid.getAmount());
			return;
		}
		result.add(fluid.copy());
	}
	@Nullable
	public static IFluidHandler getFluidHandler(@Nullable Level level, BlockEntity be) {
		if (be instanceof IFluidHandler handler) return handler;
		if (level == null) return null;
		var pos = be.getBlockPos();
		var handler = level.getCapability(FluidHandler.BLOCK, pos, null);
		if (handler != null) return handler;
		for (var side : Direction.values()) {
			handler = level.getCapability(FluidHandler.BLOCK, pos, side);
			if (handler != null) return handler;
		}
		return null;
	}
	public static ItemRequirement addFluidRequirement(BlockState state, @Nullable BlockEntity be, ItemRequirement original) {
		var powderSnowFix = CSF.serverConfig.fix.powderSnowFix;
		if (state.is(Blocks.POWDER_SNOW)) return powderSnowFix ? powderSnowRequirement() : original;
		var containerPrint = CSF.serverConfig.extra.fluidContainerPrint;
		if (!CSF.serverConfig.extra.fluidBlockPrint && !containerPrint) return original;
		var fluids = getRequiredFluids(state, be);
		var powderSnow = containerPrint && state.is(Blocks.POWDER_SNOW_CAULDRON);
		if (fluids.isEmpty() && !powderSnow) return original;
		if (original == ItemRequirement.INVALID && state.is(BlockTags.CAULDRONS) && !state.is(Blocks.CAULDRON))
			original = new ItemRequirement(ItemUseType.CONSUME, new ItemStack(Items.CAULDRON));
		for (var fluid : fluids) {
			var fluidRequirement = new ItemRequirement(new FluidStackRequirement(fluid));
			if (original == ItemRequirement.INVALID || original.isEmpty()) original = fluidRequirement;
			else original = original.union(fluidRequirement);
		}
		if (powderSnow) {
			var snowRequirement = powderSnowRequirement();
			if (original == ItemRequirement.INVALID || original.isEmpty()) return snowRequirement;
			return original.union(snowRequirement);
		}
		return original;
	}
}
