package io.github.forgestove.create_schematic_fix;
import io.github.forgestove.flexconfig.api.ConfigType;
import io.github.forgestove.flexconfig.api.annotation.Category;
import io.github.forgestove.flexconfig.api.annotation.Config;
@Config(value = CSF.ID, type = ConfigType.CLIENT)
public class CSFClientConfig {
	@Category public Extra extra = new Extra();
	public static class Extra {
		public boolean fluidRender = true;
	}
}
