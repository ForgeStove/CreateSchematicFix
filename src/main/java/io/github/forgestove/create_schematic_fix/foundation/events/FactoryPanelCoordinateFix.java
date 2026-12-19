package io.github.forgestove.create_schematic_fix.foundation.events;
import com.mojang.serialization.Codec;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnection;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelPosition;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;

import java.util.List;
import java.util.function.UnaryOperator;
public class FactoryPanelCoordinateFix {
	public static final String RELATIVE_POSITIONS_KEY = "RelativePositions";
	private static final Codec<List<FactoryPanelPosition>> POSITION_LIST_CODEC = Codec.list(FactoryPanelPosition.CODEC);
	private static final Codec<List<FactoryPanelConnection>> CONNECTION_LIST_CODEC = Codec.list(FactoryPanelConnection.CODEC);
	public static void makeConnectionPositionsRelative(CompoundTag templateTag) {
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
			for (var key : beTag.getAllKeys()) {
				if (!(beTag.get(key) instanceof CompoundTag panelTag)) continue;
				changed |= shiftList(panelTag, "Targeting", POSITION_LIST_CODEC, pos -> shiftPosition(pos, origin));
				changed |= shiftList(panelTag, "TargetedBy", CONNECTION_LIST_CODEC, conn -> shiftConnection(conn, origin));
				changed |= shiftList(panelTag, "TargetedByLinks", CONNECTION_LIST_CODEC, conn -> shiftConnection(conn, origin));
			}
			if (changed) beTag.putBoolean(RELATIVE_POSITIONS_KEY, true);
		}
	}
	private static <T> boolean shiftList(CompoundTag panelTag, String key, Codec<List<T>> codec, UnaryOperator<T> shift) {
		if (!panelTag.contains(key, Tag.TAG_LIST)) return false;
		var values = codec.parse(NbtOps.INSTANCE, panelTag.get(key)).result().orElse(null);
		if (values == null || values.isEmpty()) return false;
		var encoded = codec.encodeStart(NbtOps.INSTANCE, values.stream().map(shift).toList()).result().orElse(null);
		if (encoded == null) return false;
		panelTag.put(key, encoded);
		return true;
	}
	private static FactoryPanelPosition shiftPosition(FactoryPanelPosition pos, BlockPos origin) {
		return new FactoryPanelPosition(pos.pos().subtract(origin), pos.slot());
	}
	private static FactoryPanelConnection shiftConnection(FactoryPanelConnection conn, BlockPos origin) {
		return new FactoryPanelConnection(shiftPosition(conn.from, origin), conn.amount, conn.arrowBendMode);
	}
}
