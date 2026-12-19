package io.github.forgestove.create_schematic_fix.foundation.events;
import io.github.forgestove.create_schematic_fix.CSF;
import io.github.forgestove.create_schematic_fix.foundation.util.Mods;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
@EventBusSubscriber(modid = CSF.ID)
public class SchematicFixRegistrar {
	@SubscribeEvent
	private static void onCommonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> Mods.create.executeIfInstalled(() -> {
			FactoryPanelWriteFix.register();
			FrogportWriteFix.register();
			BeltWriteFix.register();
			FluidTankWriteFix.register();
			ItemVaultWriteFix.register();
			PackagerWriteFix.register();
			ChainConveyorRequireFix.register();
			PoweredShaftRequireFix.register();
		}));
	}
}
