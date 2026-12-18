package io.github.forgestove.create_schematic_fix.foundation.mixin.fluid;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.schematics.SchematicPrinter;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import io.github.forgestove.create_schematic_fix.foundation.util.FluidRequirementHelper;
import net.createmod.catnip.levelWrappers.SchematicLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(SchematicPrinter.class)
public abstract class SchematicPrinterFluidFixMixin {
	@Shadow private SchematicLevel blockReader;
	@WrapOperation(
		method = "markAllBlockRequirements", at = @At(
		value = "INVOKE",
		target = "Lcom/simibubi/create/content/schematics/requirement/ItemRequirement;of(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BlockEntity;)Lcom/simibubi/create/content/schematics/requirement/ItemRequirement;"
		)
	)
	private static ItemRequirement addFluidChecklist(BlockState state, BlockEntity be, Operation<ItemRequirement> original) {
		return FluidRequirementHelper.addFluidRequirement(state, be, original.call(state, be));
	}
	@ModifyReturnValue(method = "getCurrentRequirement", at = @At("RETURN"))
	private ItemRequirement addFluidRequirement(ItemRequirement original) {
		BlockPos target = ((SchematicPrinter) (Object) this).getCurrentTarget();
		if (target == null) return original;
		return FluidRequirementHelper.addFluidRequirement(blockReader.getBlockState(target), blockReader.getBlockEntity(target), original);
	}
}
