package io.github.forgestove.create_schematic_fix;
import io.github.forgestove.flexconfig.api.ConfigType;
import io.github.forgestove.flexconfig.api.annotation.Category;
import io.github.forgestove.flexconfig.api.annotation.Config;
@Config(value = CSF.ID, type = ConfigType.SERVER)
public class CSFServerConfig {
	@Category public Fix fix = new Fix();
	@Category public Extra extra = new Extra();
	public static class Fix {
		public boolean coordinateFix = true;
		public boolean factoryPanelFix = true;
		public boolean frogportFix = true;
		public boolean mechanicalArmFix = true;
		public boolean chainConveyorFix = true;
		public boolean poweredShaftFix = true;
		public boolean fluidTankFix = true;
		public boolean itemVaultFix = true;
		public boolean beltFix = true;
	}
	public static class Extra {
		public boolean fluidPrint = true;
	}
}
