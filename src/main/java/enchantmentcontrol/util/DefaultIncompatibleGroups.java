package enchantmentcontrol.util;

import java.util.*;

/** Names for the incompatibility groups vanilla has on its own */
public class DefaultIncompatibleGroups {
    private static final Map<String, List<String>> NAMES = new LinkedHashMap<>();
    static {
        NAMES.put("Vanilla Protection Enchants", List.of("minecraft:blast_protection", "minecraft:fire_protection", "minecraft:projectile_protection", "minecraft:protection"));
        NAMES.put("Vanilla Damage Enchants", List.of("minecraft:bane_of_arthropods", "minecraft:sharpness", "minecraft:smite"));
        NAMES.put("Infinity vs Mending", List.of("minecraft:infinity", "minecraft:mending"));
        NAMES.put("Fortune vs Silk Touch", List.of("minecraft:fortune", "minecraft:silk_touch"));
        NAMES.put("Depth Strider vs Frost Walker", List.of("minecraft:depth_strider", "minecraft:frost_walker"));
        NAMES.put("Riptide vs Loyalty", List.of("minecraft:loyalty", "minecraft:riptide"));
        NAMES.put("Riptide vs Channeling", List.of("minecraft:channeling", "minecraft:riptide"));
        NAMES.put("Multishot vs Piercing", List.of("minecraft:multishot", "minecraft:piercing"));
        NAMES.put("Vanilla Garble #1", List.of("minecraft:looting", "minecraft:silk_touch"));
        NAMES.put("Vanilla Garble #2", List.of("minecraft:luck_of_the_sea", "minecraft:silk_touch"));
    }

    public static String getName(List<String> group) {
        for (Map.Entry<String, List<String>> e : NAMES.entrySet())
            if (e.getValue().size() == group.size() && group.containsAll(e.getValue())) return e.getKey();
        return null;
    }
}
