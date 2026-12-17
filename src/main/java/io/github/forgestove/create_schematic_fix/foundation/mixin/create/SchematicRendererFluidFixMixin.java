package io.github.forgestove.create_schematic_fix.foundation.mixin.create;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.schematics.client.SchematicRenderer;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.util.PoseAppliedVertexConsumer;
import net.createmod.catnip.levelWrappers.SchematicLevel;
import net.createmod.catnip.render.SuperRenderTypeBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(SchematicRenderer.class)
public abstract class SchematicRendererFluidFixMixin {
	@Unique private final PoseAppliedVertexConsumer csf$fluidConsumer = new PoseAppliedVertexConsumer();
	@Final
	@Shadow
	protected SchematicLevel schematic;
	@Final
	@Shadow
	private BlockPos anchor;
	@Inject(method = "render", at = @At("TAIL"))
	private void renderSchematicFluids(PoseStack ms, SuperRenderTypeBuffer buffers, CallbackInfo ci) {
		if (!CSF.serverConfig.create.schematicBeDataFix || !CSF.serverConfig.create.schematicFluidPrint) return;
		var level = schematic;
		var bounds = level.getBounds();
		var dispatcher = Minecraft.getInstance().getBlockRenderer();
		var pose = ms.last().pose();
		var normal = ms.last().normal();
		for (BlockPos localPos : BlockPos.betweenClosed(
			bounds.minX(),
			bounds.minY(),
			bounds.minZ(),
			bounds.maxX(),
			bounds.maxY(),
			bounds.maxZ()
		)) {
			BlockPos worldPos = localPos.offset(anchor);
			BlockState state = level.getBlockState(worldPos);
			FluidState fluid = state.getFluidState();
			if (fluid.isEmpty()) continue;
			var layer = ItemBlockRenderTypes.getRenderLayer(fluid);
			csf$fluidConsumer.prepare(
				buffers.getBuffer(layer),
				pose,
				normal,
				localPos.getX() - (worldPos.getX() & 15),
				localPos.getY() - (worldPos.getY() & 15),
				localPos.getZ() - (worldPos.getZ() & 15)
			);
			dispatcher.renderLiquid(worldPos, level, csf$fluidConsumer, state, fluid);
		}
	}
}
