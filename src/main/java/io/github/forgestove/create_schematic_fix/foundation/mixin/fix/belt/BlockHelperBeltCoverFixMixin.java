package io.github.forgestove.create_schematic_fix.foundation.mixin.fix.belt;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.foundation.utility.BlockHelper;
import io.github.forgestove.create_schematic_fix.CSF;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(BlockHelper.class)
public abstract class BlockHelperBeltCoverFixMixin {
	@WrapOperation(
		method = "placeSchematicBlock", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"
	)
	)
	private static boolean updateBeltCoverage(Level world, BlockPos pos, BlockState state, int flags, Operation<Boolean> original) {
		var placed = original.call(world, pos, state, flags);
		if (!placed || !CSF.serverConfig.fix.beltFix) return placed;
		var placedState = world.getBlockState(pos);
		if (placedState.getBlock() instanceof BeltBlock belt) belt.updateCoverProperty(world, pos, placedState);
		var belowPos = pos.below();
		var below = world.getBlockState(belowPos);
		if (below.getBlock() instanceof BeltBlock belt) belt.updateCoverProperty(world, belowPos, below);
		return true;
	}
}
