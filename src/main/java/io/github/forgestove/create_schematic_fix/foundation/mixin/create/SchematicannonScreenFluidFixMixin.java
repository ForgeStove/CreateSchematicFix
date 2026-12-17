package io.github.forgestove.create_schematic_fix.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import com.simibubi.create.content.schematics.cannon.SchematicannonMenu;
import com.simibubi.create.content.schematics.cannon.SchematicannonScreen;
import com.simibubi.create.foundation.gui.menu.AbstractSimiContainerScreen;
import io.github.forgestove.create_schematic_fix.foundation.util.SchematicannonFluidExtension;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.createmod.catnip.gui.element.GuiGameElement.GuiRenderBuilder;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Optional;
@Mixin(SchematicannonScreen.class)
public abstract class SchematicannonScreenFluidFixMixin extends AbstractSimiContainerScreen<SchematicannonMenu> {
	protected SchematicannonScreenFluidFixMixin(SchematicannonMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}
	@Unique
	private static FluidStack csf$getMissingFluid(SchematicannonBlockEntity be) {
		if (be.missingItem != null && !be.missingItem.isEmpty()) return null;
		if (!(be instanceof SchematicannonFluidExtension extension)) return null;
		var fluid = extension.csf$getMissingFluid();
		return fluid == null || fluid.isEmpty() ? null : fluid;
	}
	@WrapOperation(
		method = "renderBg", at = @At(
		value = "INVOKE",
		target = "Lnet/createmod/catnip/gui/element/GuiGameElement;of(Lnet/minecraft/world/item/ItemStack;)Lnet/createmod/catnip/gui/element/GuiGameElement$GuiRenderBuilder;",
		ordinal = 1
	)
	)
	private GuiRenderBuilder renderMissingFluidIcon(ItemStack stack, Operation<GuiRenderBuilder> original) {
		var fluid = csf$getMissingFluid(menu.contentHolder);
		if (fluid != null) return GuiGameElement.of(fluid.getFluid());
		return original.call(stack);
	}
	@WrapOperation(
		method = "renderForeground", at = @At(
		value = "INVOKE",
		target = "Lnet/minecraft/client/gui/GuiGraphics;renderTooltip(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V"
	)
	)
	private void renderMissingFluidTooltip(
		GuiGraphics graphics,
		Font font,
		ItemStack stack,
		int mouseX,
		int mouseY,
		Operation<Void> original
	) {
		var fluid = csf$getMissingFluid(menu.contentHolder);
		if (fluid == null) {
			original.call(graphics, font, stack, mouseX, mouseY);
			return;
		}
		Component line = fluid.getHoverName().copy().append(" " + fluid.getAmount() + " mB");
		graphics.renderTooltip(font, List.of(line), Optional.empty(), mouseX, mouseY);
	}
	@Inject(method = "renderBg", at = @At("TAIL"))
	private void renderMissingFluidIconFallback(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY, CallbackInfo ci) {
		var be = menu.contentHolder;
		if (be.missingItem != null) return;
		var fluid = csf$getMissingFluid(be);
		if (fluid == null) return;
		GuiGameElement.of(fluid.getFluid()).<GuiRenderBuilder>at(leftPos + 128, topPos + 49, 100).scale(1).render(graphics);
	}
	@Inject(method = "renderForeground", at = @At("TAIL"))
	private void renderMissingFluidTooltipFallback(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		var be = menu.contentHolder;
		if (be.missingItem != null) return;
		if (mouseX < leftPos + 128 || mouseX > leftPos + 144 || mouseY < topPos + 49 || mouseY > topPos + 65) return;
		var fluid = csf$getMissingFluid(be);
		if (fluid == null) return;
		Component line = fluid.getHoverName().copy().append(" " + fluid.getAmount() + " mB");
		graphics.renderTooltip(font, List.of(line), Optional.empty(), mouseX, mouseY);
	}
}
