package enchantmentcontrol.config.provider;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import enchantmentcontrol.config.EarlyConfig;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Rarity weights from the config, read directly from the file since Enchantment.Rarity is initialised before Forge loads the config.
 * Must not reference Minecraft or Forge config classes.
 */
public final class RarityProvider {
    public static final List<String> PATH = List.of("advanced", "rarities");
    private static final List<String> VANILLA = List.of("COMMON", "UNCOMMON", "RARE", "VERY_RARE");
    private static Map<String, Integer> weights;

    private RarityProvider() {}

    private static synchronized Map<String, Integer> weights() {
        if (weights == null) {
            weights = new LinkedHashMap<>();
            if (EarlyConfig.get(PATH) instanceof UnmodifiableConfig table)
                for (UnmodifiableConfig.Entry entry : table.entrySet())
                    if (entry.getValue() instanceof Number weight) weights.put(entry.getKey().trim(), weight.intValue());
        }
        return weights;
    }

    /** Configured weight for the rarity, null if it keeps its own */
    public static Integer getWeight(String rarity) {
        return weights().get(rarity);
    }

    /** Configured rarities that don't exist in vanilla */
    public static List<String> getCustomRarities() {
        return weights().keySet().stream().filter(name -> !VANILLA.contains(name)).toList();
    }
}
