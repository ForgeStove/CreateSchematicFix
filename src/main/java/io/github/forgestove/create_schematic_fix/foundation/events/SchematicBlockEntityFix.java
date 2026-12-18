package io.github.forgestove.create_schematic_fix.foundation.events;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.events.fix.BeltFix;
import io.github.forgestove.create_schematic_fix.foundation.events.fix.ChainConveyorFix;
import io.github.forgestove.create_schematic_fix.foundation.events.fix.FactoryPanelFix;
import io.github.forgestove.create_schematic_fix.foundation.events.fix.FluidTankFix;
import io.github.forgestove.create_schematic_fix.foundation.events.fix.FrogportFix;
import io.github.forgestove.create_schematic_fix.foundation.events.fix.ItemVaultFix;
import io.github.forgestove.create_schematic_fix.foundation.events.fix.PackagerFix;
import io.github.forgestove.create_schematic_fix.foundation.events.fix.PoweredShaftFix;
import io.github.forgestove.create_schematic_fix.foundation.util.Mods;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
@EventBusSubscriber(modid = CSF.ID)
public class SchematicBlockEntityFix {
	@SubscribeEvent
	private static void onCommonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> Mods.create.executeIfInstalled(() -> {
			FactoryPanelFix.register();
			FrogportFix.register();
			BeltFix.register();
			FluidTankFix.register();
			ItemVaultFix.register();
			PackagerFix.register();
			ChainConveyorFix.register();
			PoweredShaftFix.register();
		}));
	}
}
