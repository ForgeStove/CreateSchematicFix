package io.github.forgestove.create_schematic_fix.foundation.util;
import com.simibubi.create.infrastructure.config.AllConfigs;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
public class ChainConveyorUtil {
	public static List<BlockPos> validConnections(Set<BlockPos> raw) {
		var result = new ArrayList<BlockPos>(raw.size());
		for (var offset : raw) {
			if (offset.equals(BlockPos.ZERO)) continue;
			if (offset.closerThan(BlockPos.ZERO, AllConfigs.server().kinetics.maxChainConveyorLength.get() + 1)) result.add(offset);
		}
		return result;
	}
}
