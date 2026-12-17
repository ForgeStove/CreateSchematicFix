package io.github.forgestove.create_schematic_fix.foundation.util;
public final class SchematicPlacementContext {
	private static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);
	public static void enter() {
		DEPTH.set(DEPTH.get() + 1);
	}
	public static void exit() {
		var depth = DEPTH.get() - 1;
		if (depth <= 0) DEPTH.remove();
		else DEPTH.set(depth);
	}
	public static boolean isPlacing() {
		return DEPTH.get() > 0;
	}
}
