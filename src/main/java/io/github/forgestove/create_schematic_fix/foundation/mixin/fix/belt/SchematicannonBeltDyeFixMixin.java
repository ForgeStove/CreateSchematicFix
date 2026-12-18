package io.github.forgestove.create_schematic_fix.foundation.mixin.fix.belt;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity.CasingType;
import com.simibubi.create.content.schematics.cannon.LaunchedItem.ForBelt;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.util.ForBeltDataExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(SchematicannonBlockEntity.class)
public abstract class SchematicannonBeltDyeFixMixin {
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
		Operation<Void> original,
		BlockPos outerTarget,
		ItemStack icon,
		BlockState outerState,
		BlockEntity template
	) {
		original.call(self, target, state, length, casings);
		if (!CSF.serverConfig.fix.beltFix) return;
		if (!(template instanceof BeltBlockEntity source)) return;
		if (self.flyingBlocks.isEmpty()) return;
		var launched = self.flyingBlocks.getLast();
		if (!(launched instanceof ForBelt forBelt)) return;
		((ForBeltDataExtension) forBelt).csf$setColor(source.color.orElse(null));
	}
}
