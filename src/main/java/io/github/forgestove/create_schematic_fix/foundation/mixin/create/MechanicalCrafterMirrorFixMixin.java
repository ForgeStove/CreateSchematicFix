package io.github.forgestove.create_schematic_fix.foundation.mixin.create;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlock;
import io.github.forgestove.create_schematic_fix.CSF;
import net.createmod.catnip.math.Pointing;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
@Mixin(MechanicalCrafterBlock.class)
public abstract class MechanicalCrafterMirrorFixMixin extends HorizontalKineticBlock {
	protected MechanicalCrafterMirrorFixMixin(Properties properties) {
		super(properties);
	}
	@Override
	public @NotNull BlockState mirror(BlockState state, Mirror mirror) {
		state = super.mirror(state, mirror);
		if (mirror == Mirror.NONE || !CSF.serverConfig.create.schematicCoordinateFix) return state;
		var pointing = state.getValue(MechanicalCrafterBlock.POINTING);
		if (pointing == Pointing.LEFT) return state.setValue(MechanicalCrafterBlock.POINTING, Pointing.RIGHT);
		if (pointing == Pointing.RIGHT) return state.setValue(MechanicalCrafterBlock.POINTING, Pointing.LEFT);
		return state;
	}
}
