package io.github.forgestove.create_schematic_fix.foundation.util;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;
public interface MaterialChecklistFluidAccess {
	List<FluidStack> csf$getRequiredFluids();
	void csf$clearRequiredFluids();
}
