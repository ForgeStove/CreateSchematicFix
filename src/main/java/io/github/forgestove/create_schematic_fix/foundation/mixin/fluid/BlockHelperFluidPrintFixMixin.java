package io.github.forgestove.create_schematic_fix.foundation.mixin.fluid;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.simibubi.create.foundation.utility.BlockHelper;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.util.FluidRequirementHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(BlockHelper.class)
public abstract class BlockHelperFluidPrintFixMixin {
	@WrapMethod(method = "prepareBlockEntityData")
	@Nullable
	private static CompoundTag addPrintedFluids(
		Level level,
		BlockState blockState,
		BlockEntity blockEntity,
		Operation<CompoundTag> original
	) {
		var data = original.call(level, blockState, blockEntity);
		if (!CSF.serverConfig.extra.fluidContainerPrint) return data;
		var fluids = FluidRequirementHelper.getContainerFluids(blockState, blockEntity);
		if (fluids.isEmpty()) return data;
		if (data == null) data = new CompoundTag();
		var list = new ListTag();
		var registries = level.registryAccess();
		for (var fluid : fluids) {
			var tag = fluid.saveOptional(registries);
			if (tag instanceof CompoundTag compound && !compound.isEmpty()) list.add(compound);
		}
		if (!list.isEmpty()) data.put(FluidRequirementHelper.PRINTED_FLUIDS_KEY, list);
		return data;
	}
	@WrapMethod(method = "setZeroAge")
	private static BlockState keepCauldronState(BlockState state, Operation<BlockState> original) {
		if (CSF.serverConfig.extra.fluidContainerPrint && state.is(BlockTags.CAULDRONS)) return state;
		return original.call(state);
	}
	@WrapMethod(method = "placeSchematicBlock")
	private static void restorePrintedFluids(
		Level world,
		BlockState state,
		BlockPos target,
		ItemStack stack,
		@Nullable CompoundTag data,
		Operation<Void> original
	) {
		var cauldronState = CSF.serverConfig.extra.fluidContainerPrint && state.is(BlockTags.CAULDRONS) && !state.is(Blocks.CAULDRON) ? state : null;
		original.call(world, state, target, stack, data);
		if (!CSF.serverConfig.extra.fluidContainerPrint) return;
		if (cauldronState != null && world.getBlockState(target).is(Blocks.CAULDRON))
			world.setBlock(target, cauldronState, Block.UPDATE_ALL);
		if (data == null || !data.contains(FluidRequirementHelper.PRINTED_FLUIDS_KEY, Tag.TAG_LIST)) return;
		var list = data.getList(FluidRequirementHelper.PRINTED_FLUIDS_KEY, Tag.TAG_COMPOUND);
		if (list.isEmpty()) return;
		var blockEntity = world.getBlockEntity(target);
		if (blockEntity == null) return;
		var handler = FluidRequirementHelper.getFluidHandler(world, blockEntity);
		if (handler == null) return;
		var registries = world.registryAccess();
		for (var i = 0; i < list.size(); i++) {
			var fluid = FluidStack.parseOptional(registries, list.getCompound(i));
			if (!fluid.isEmpty()) handler.fill(fluid, FluidAction.EXECUTE);
		}
	}
}
