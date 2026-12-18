package io.github.forgestove.create_schematic_fix.foundation.events.fix;
import com.simibubi.create.AllBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
public class FactoryGaugeFix {
	public static final String RELATIVE_POSITIONS_KEY = "RelativePositions";
	public static void makeGaugePositionsRelative(CompoundTag templateTag) {
		ListTag palette = templateTag.getList("palette", Tag.TAG_COMPOUND);
		ListTag blocks = templateTag.getList("blocks", Tag.TAG_COMPOUND);
		String gaugeId = AllBlocks.FACTORY_GAUGE.getId().toString();
		for (var i = 0; i < blocks.size(); i++) {
			CompoundTag blockTag = blocks.getCompound(i);
			int stateIndex = blockTag.getInt("state");
			if (stateIndex < 0 || stateIndex >= palette.size()) continue;
			if (!palette.getCompound(stateIndex).getString("Name").equals(gaugeId)) continue;
			if (!blockTag.contains("nbt", Tag.TAG_COMPOUND)) continue;
			ListTag posList = blockTag.getList("pos", Tag.TAG_INT);
			if (posList.size() < 3) continue;
			var origin = new BlockPos(posList.getInt(0), posList.getInt(1), posList.getInt(2));
			CompoundTag beTag = blockTag.getCompound("nbt");
			var changed = false;
			for (var key : new ArrayList<>(beTag.getAllKeys())) {
				CompoundTag panelTag = beTag.getCompound(key);
				if (panelTag.isEmpty()) continue;
				if (panelTag.contains("Targeting", Tag.TAG_LIST)) changed |= shiftPosList(panelTag, "Targeting", origin, false);
				if (panelTag.contains("TargetedBy", Tag.TAG_LIST)) changed |= shiftPosList(panelTag, "TargetedBy", origin, true);
				if (panelTag.contains("TargetedByLinks", Tag.TAG_LIST)) changed |= shiftPosList(panelTag, "TargetedByLinks", origin, true);
			}
			if (changed) beTag.putBoolean(RELATIVE_POSITIONS_KEY, true);
		}
	}
	private static boolean shiftPosList(CompoundTag panelTag, String listKey, BlockPos origin, boolean nestedPosition) {
		ListTag list = panelTag.getList(listKey, Tag.TAG_COMPOUND);
		if (list.isEmpty()) return false;
		for (var i = 0; i < list.size(); i++) {
			CompoundTag entry = list.getCompound(i);
			if (nestedPosition) {
				CompoundTag positionTag = entry.getCompound("position");
				if (shiftPos(positionTag, origin)) entry.put("position", positionTag);
			} else shiftPos(entry, origin);
			list.set(i, entry);
		}
		panelTag.put(listKey, list);
		return true;
	}
	private static boolean shiftPos(CompoundTag parent, BlockPos origin) {
		if (!parent.contains("pos", Tag.TAG_COMPOUND)) return false;
		CompoundTag posTag = parent.getCompound("pos");
		var pos = new BlockPos(posTag.getInt("x"), posTag.getInt("y"), posTag.getInt("z"));
		parent.put("pos", NbtUtils.writeBlockPos(pos.subtract(origin)));
		return true;
	}
}
