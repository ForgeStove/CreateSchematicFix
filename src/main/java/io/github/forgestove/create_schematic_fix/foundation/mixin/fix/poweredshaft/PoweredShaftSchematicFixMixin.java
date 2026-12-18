package io.github.forgestove.create_schematic_fix.foundation.mixin.fix.poweredshaft;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.steamEngine.PoweredShaftBlock;
import com.simibubi.create.foundation.utility.BlockHelper;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(BlockHelper.class)
public abstract class PoweredShaftSchematicFixMixin {
	@Inject(method = "placeSchematicBlock", at = @At("HEAD"), cancellable = true)
	private static void replacePoweredShaft(
		Level world,
		BlockState state,
		BlockPos target,
		ItemStack stack,
		CompoundTag data,
		CallbackInfo ci
	) {
		if (!CSF.serverConfig.fix.poweredShaftFix) return;
		if (!(state.getBlock() instanceof PoweredShaftBlock)) return;
		var shaft = AllBlocks.SHAFT.getDefaultState()
			.setValue(BlockStateProperties.AXIS, state.getValue(BlockStateProperties.AXIS))
			.setValue(BlockStateProperties.WATERLOGGED, state.getValue(BlockStateProperties.WATERLOGGED));
		BlockHelper.placeSchematicBlock(world, shaft, target, stack, data);
		if (PoweredShaftBlock.stillValid(shaft, world, target))
			world.setBlock(target, PoweredShaftBlock.getEquivalent(shaft), Block.UPDATE_ALL);
		ci.cancel();
	}
}
