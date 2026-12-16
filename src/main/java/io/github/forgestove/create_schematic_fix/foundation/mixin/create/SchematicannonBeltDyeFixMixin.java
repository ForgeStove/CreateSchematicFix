package io.github.forgestove.create_schematic_fix.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity.CasingType;
import com.simibubi.create.content.kinetics.belt.BeltPart;
import com.simibubi.create.content.kinetics.belt.BeltSlope;
import com.simibubi.create.content.schematics.cannon.LaunchedItem.ForBelt;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.util.ForBeltDataExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(SchematicannonBlockEntity.class)
public abstract class SchematicannonBeltDyeFixMixin {
	@Unique private BeltBlockEntity csf$template;
	@WrapOperation(
		method = "launchBlockOrBelt", at = @At(
		value = "INVOKE",
		target = "Lcom/simibubi/create/content/schematics/cannon/SchematicannonBlockEntity;launchBelt(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I[Lcom/simibubi/create/content/kinetics/belt/BeltBlockEntity$CasingType;)V"
	)
	)
	private static void captureBeltData(
		SchematicannonBlockEntity self,
		BlockPos target,
		BlockState state,
		int length,
		CasingType[] casings,
		Operation<Void> original
	) {
		original.call(self, target, state, length, casings);
		if (!CSF.serverConfig.create.schematicBeDataFix) return;
		var template = ((SchematicannonBeltDyeFixMixin) (Object) self).csf$template;
		if (template == null) return;
		var level = template.getLevel();
		if (level == null) return;
		if (self.flyingBlocks.isEmpty()) return;
		var launched = self.flyingBlocks.getLast();
		if (!(launched instanceof ForBelt forBelt)) return;
		var colors = new DyeColor[length];
		var covered = new boolean[length];
		var currentPos = target;
		var forward = state.getValue(BeltBlock.PART) != BeltPart.END;
		for (var i = 0; i < length && currentPos != null; i++) {
			var currentState = level.getBlockState(currentPos);
			if (!(currentState.getBlock() instanceof BeltBlock)) break;
			if (!(level.getBlockEntity(currentPos) instanceof BeltBlockEntity segment)) break;
			colors[i] = segment.color.orElse(null);
			covered[i] = currentState.getValue(BeltBlock.CASING)
				&& currentState.getValue(BeltBlock.SLOPE) == BeltSlope.HORIZONTAL
				&& BeltBlock.isBlockCoveringBelt(level, currentPos.above());
			currentPos = BeltBlock.nextSegmentPosition(currentState, currentPos, forward);
		}
		((ForBeltDataExtension) forBelt).csf$setData(colors, covered);
	}
	@Inject(method = "launchBlockOrBelt", at = @At("HEAD"))
	private void rememberTemplate(BlockPos target, ItemStack icon, BlockState blockState, BlockEntity blockEntity, CallbackInfo ci) {
		csf$template = blockEntity instanceof BeltBlockEntity belt ? belt : null;
	}
}
