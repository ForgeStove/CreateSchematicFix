package io.github.forgestove.create_schematic_fix;
import io.github.forgestove.flexconfig.api.registration.ConfigHandler;
import net.neoforged.fml.common.Mod;
@Mod(CSF.ID)
public class CSF {
	public static final String ID = "create_schematic_fix";
	public static final CSFClientConfig clientConfig = ConfigHandler.builder(CSFClientConfig.class).build().getConfig();
	public static final CSFServerConfig serverConfig = ConfigHandler.builder(CSFServerConfig.class).build().getConfig();
}
