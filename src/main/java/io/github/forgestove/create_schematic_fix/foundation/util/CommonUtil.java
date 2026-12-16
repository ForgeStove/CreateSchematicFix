package io.github.forgestove.create_schematic_fix.foundation.util;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
public class CommonUtil {
	public static @NotNull ResourceLocation getRes(String namespace, String path) {
		return ResourceLocation.fromNamespaceAndPath(namespace, path);
	}
}
