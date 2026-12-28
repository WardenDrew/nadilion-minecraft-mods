package com.nadilion.lib.registry;

import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/** Saved identifiers that Minecraft reads outside Fabric's registry alias lookups. */
public final class LegacyIds {
    static final String HASKELLFAM = "haskellfam";
    private static final List<String> NAMESPACES = FabricLoader.getInstance().getAllMods().stream()
            .map(mod -> mod.getMetadata().getId())
            .filter(id -> id.startsWith("ndln_"))
            .toList();

    private LegacyIds() {
    }

    /** Resolve a saved recipe or advancement only when exactly one installed mod owns the path. */
    public static Identifier resolve(Identifier id, Predicate<Identifier> exists) {
        if (!HASKELLFAM.equals(id.getNamespace()) || exists.test(id)) {
            return id;
        }
        Identifier match = null;
        for (String namespace : NAMESPACES) {
            Identifier target = Identifier.fromNamespaceAndPath(namespace, id.getPath());
            if (exists.test(target)) {
                if (match != null) {
                    return id;
                }
                match = target;
            }
        }
        return match == null ? id : match;
    }

    public static String translation(String key) {
        if (!key.contains("." + HASKELLFAM + ".")) {
            return key;
        }
        String[] parts = key.split("\\.", 4);
        if (parts.length < 3 || !HASKELLFAM.equals(parts[1])) {
            return key;
        }
        Registry<?> registry = switch (parts[0]) {
            case "item" -> BuiltInRegistries.ITEM;
            case "block" -> BuiltInRegistries.BLOCK;
            case "entity" -> BuiltInRegistries.ENTITY_TYPE;
            default -> null;
        };
        Identifier old = Identifier.tryParse(HASKELLFAM + ":" + parts[2]);
        if (registry == null || old == null) {
            return key;
        }
        return registry.get(old)
                .map(holder -> holder.key().identifier().toLanguageKey(parts[0]))
                .map(prefix -> parts.length == 4 ? prefix + "." + parts[3] : prefix)
                .orElse(key);
    }
}
