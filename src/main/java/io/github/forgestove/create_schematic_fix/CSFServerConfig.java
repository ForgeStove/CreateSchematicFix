package io.github.forgestove.create_schematic_fix;
import io.github.forgestove.flexconfig.api.ConfigType;
import io.github.forgestove.flexconfig.api.annotation.Category;
import io.github.forgestove.flexconfig.api.annotation.Config;
@Config(value = CSF.ID, type = ConfigType.SERVER)
public class CSFServerConfig {
	@Category public Create create = new Create();
	public static class Create {
		public boolean schematicBeDataFix = true;
		public boolean schematicCoordinateFix = true;
		public boolean schematicFluidPrint = true;
	}
}
