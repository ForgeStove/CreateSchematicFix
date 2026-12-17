package io.github.forgestove.create_schematic_fix.foundation.mixin.create;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.equipment.clipboard.ClipboardContent;
import com.simibubi.create.content.equipment.clipboard.ClipboardEntry;
import com.simibubi.create.content.schematics.cannon.MaterialChecklist;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.util.FluidStackRequirement;
import io.github.forgestove.create_schematic_fix.foundation.util.MaterialChecklistFluidAccess;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WrittenBookContent;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
@Mixin(MaterialChecklist.class)
public abstract class MaterialChecklistFluidFixMixin implements MaterialChecklistFluidAccess {
	@Unique private final List<FluidStack> csf$requiredFluids = new ArrayList<>();
	@Override
	public List<FluidStack> csf$getRequiredFluids() {
		return csf$requiredFluids;
	}
	@Override
	public void csf$clearRequiredFluids() {
		csf$requiredFluids.clear();
	}
	@Inject(method = "require", at = @At("TAIL"))
	private void addFluidRequirement(ItemRequirement requirement, CallbackInfo ci) {
		if (!CSF.serverConfig.create.schematicBeDataFix || !CSF.serverConfig.create.schematicFluidPrint) return;
		if (requirement.isEmpty() || requirement.isInvalid()) return;
		for (var stackRequirement : requirement.getRequiredItems()) {
			if (!(stackRequirement instanceof FluidStackRequirement fluidRequirement)) continue;
			var fluid = fluidRequirement.fluid;
			var merged = false;
			for (var existing : csf$requiredFluids) {
				if (!FluidStack.isSameFluidSameComponents(existing, fluid)) continue;
				existing.setAmount(existing.getAmount() + fluid.getAmount());
				merged = true;
				break;
			}
			if (!merged) csf$requiredFluids.add(fluid.copy());
		}
	}
	@ModifyReturnValue(method = "createWrittenBook", at = @At("RETURN"))
	private ItemStack appendFluidBook(ItemStack result) {
		if (csf$requiredFluids.isEmpty()) return result;
		var content = result.get(DataComponents.WRITTEN_BOOK_CONTENT);
		if (content == null) return result;
		List<Filterable<Component>> pages = new ArrayList<>(content.pages());
		MutableComponent page = Component.empty();
		var count = 0;
		for (var fluid : csf$requiredFluids) {
			if (count >= MaterialChecklist.MAX_ENTRIES_PER_PAGE) {
				pages.add(Filterable.passThrough(page));
				page = Component.empty();
				count = 0;
			}
			page.append(fluidEntry(fluid, true));
			count++;
		}
		if (count > 0) pages.add(Filterable.passThrough(page));
		result.set(
			DataComponents.WRITTEN_BOOK_CONTENT,
			new WrittenBookContent(content.title(), content.author(), content.generation(), pages, content.resolved())
		);
		return result;
	}
	@ModifyReturnValue(method = "createWrittenClipboard", at = @At("RETURN"))
	private ItemStack appendFluidClipboard(ItemStack result) {
		if (csf$requiredFluids.isEmpty()) return result;
		var content = result.get(AllDataComponents.CLIPBOARD_CONTENT);
		if (content == null) return result;
		List<List<ClipboardEntry>> pages = new ArrayList<>();
		for (var stored : content.pages()) pages.add(new ArrayList<>(stored));
		if (pages.isEmpty()) pages.add(new ArrayList<>());
		var currentPage = pages.getLast();
		var count = currentPage.size();
		for (var fluid : csf$requiredFluids) {
			if (count >= MaterialChecklist.MAX_ENTRIES_PER_CLIPBOARD_PAGE) {
				currentPage = new ArrayList<>();
				pages.add(currentPage);
				count = 0;
			}
			currentPage.add(new ClipboardEntry(false, fluidEntry(fluid, false)));
			count++;
		}
		result.set(AllDataComponents.CLIPBOARD_CONTENT, content.setPages(pages));
		return result;
	}
	@Unique
	private static MutableComponent fluidEntry(FluidStack fluid, boolean forBook) {
		var text = Component.empty();
		text.append(fluid.getHoverName().copy().withStyle(ChatFormatting.BLUE));
		text.append(Component.literal("\n x" + fluid.getAmount() + " mB" + (forBook ? "\n" : "")).withStyle(ChatFormatting.GRAY));
		return text;
	}
}
