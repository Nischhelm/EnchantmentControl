package enchantmentcontrol.config.provider;

import enchantmentcontrol.EnchantmentControl;
import enchantmentcontrol.config.ECConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Per-source enchantment blacklists, applied through Enchantment.isTradeable/isDiscoverable */
public class BlacklistConfigProvider {
    /** What is currently rolling enchantments, set by the blacklist mixins */
    public enum Source { LEVELS, ENCHANTING_TABLE, RANDOM }

    private static final ThreadLocal<Source> SOURCE = ThreadLocal.withInitial(() -> Source.LEVELS);

    private record State(Set<Enchantment> librarian, Set<Enchantment> levels, Set<Enchantment> table, Set<Enchantment> random, Set<Enchantment> disabled) {}

    private static volatile State state = new State(Set.of(), Set.of(), Set.of(), Set.of(), Set.of());

    public static void reload() {
        state = new State(read(ECConfig.BLACKLIST_LIBRARIAN), read(ECConfig.BLACKLIST_LEVELS), read(ECConfig.BLACKLIST_TABLE), read(ECConfig.BLACKLIST_RANDOM), read(ECConfig.DISABLED_ENCHANTMENTS));
    }

    private static Set<Enchantment> read(ForgeConfigSpec.ConfigValue<List<? extends String>> config) {
        Set<Enchantment> out = new HashSet<>();
        for (String id : config.get()) {
            ResourceLocation rl = ResourceLocation.tryParse(id.trim());
            if (rl != null && ForgeRegistries.ENCHANTMENTS.containsKey(rl)) out.add(ForgeRegistries.ENCHANTMENTS.getValue(rl));
            else EnchantmentControl.LOGGER.warn("Invalid enchantment {} in blacklist", id);
        }
        return out;
    }

    /** Runs the action with the given source as the current one */
    public static <T> T withSource(Source source, java.util.function.Supplier<T> action) {
        Source previous = SOURCE.get();
        SOURCE.set(source);
        try {
            return action.get();
        } finally {
            SOURCE.set(previous);
        }
    }

    public static boolean isDisabled(Enchantment ench) {
        return state.disabled.contains(ench);
    }

    public static boolean isTradeable(Enchantment ench) {
        State current = state;
        return !current.disabled.contains(ench) && allowed(current.librarian, ench, ECConfig.LIBRARIAN_IS_WHITELIST.get());
    }

    public static boolean isDiscoverable(Enchantment ench) {
        State current = state;
        if (current.disabled.contains(ench)) return false;
        return switch (SOURCE.get()) {
            case ENCHANTING_TABLE -> allowed(current.table, ench, ECConfig.TABLE_IS_WHITELIST.get());
            case RANDOM -> isAllowedRandomly(ench);
            case LEVELS -> allowed(current.levels, ench, ECConfig.LEVELS_IS_WHITELIST.get());
        };
    }

    /** For fully random enchantments (enchant_randomly), also for its predefined lists */
    public static boolean isAllowedRandomly(Enchantment ench) {
        State current = state;
        return !current.disabled.contains(ench) && allowed(current.random, ench, ECConfig.RANDOM_IS_WHITELIST.get());
    }

    private static boolean allowed(Set<Enchantment> list, Enchantment ench, boolean isWhitelist) {
        return list.contains(ench) == isWhitelist;
    }
}
