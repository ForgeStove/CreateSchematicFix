package io.github.forgestove.create_schematic_fix;
import com.simibubi.create.api.schematic.requirement.SchematicRequirementRegistries;
import io.github.forgestove.flexconfig.api.ConfigType;
import io.github.forgestove.flexconfig.api.annotation.Category;
import io.github.forgestove.flexconfig.api.annotation.Config;
import io.github.forgestove.flexconfig.api.annotation.OnChange;
import io.github.forgestove.flexconfig.api.registration.ConfigChangeHandler;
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
		@OnChange(BlocksChangeHandler.class) public boolean poweredShaftFix = true;
		public boolean fluidTankFix = true;
		public boolean itemVaultFix = true;
		public boolean beltFix = true;
		public boolean packagerFix = true;
		public boolean powderSnowFix = true;
	}
	public static class Extra {
		public boolean fluidBlockPrint = true;
		public boolean fluidContainerPrint = true;
	}
	public static class BlocksChangeHandler implements ConfigChangeHandler {
		@Override
		public void onChange(Object oldValue, Object newValue) {
			SchematicRequirementRegistries.BLOCKS.invalidate();
		}
	}
}
