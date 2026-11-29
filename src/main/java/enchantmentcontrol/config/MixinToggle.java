package enchantmentcontrol.config;

import java.util.List;
import java.util.function.Predicate;

/**
 * Config options that decide whether mixin classes get applied. Read from the config file before Forge loads it, so changes need a restart.
 * Mixin class names are relative to the mixin package. Must not reference Minecraft or Forge config classes, as it's used by the mixin plugin.
 */
public enum MixinToggle {
    ENCHANTMENT_INJECTION(List.of("debug", "enableEnchantmentInjection"), true, "EnchantmentSubclassMixin");

    public static final List<String> DISABLED_CLASSES_PATH = List.of("debug", "disabledClasses");

    public final List<String> path;
    public final Object defaultValue;
    private final Predicate<Object> enabledWhen;
    public final List<String> mixins;

    MixinToggle(List<String> path, boolean defaultValue, String... mixins) {
        this(path, defaultValue, Boolean.TRUE::equals, mixins);
    }

    MixinToggle(List<String> path, Object defaultValue, Predicate<Object> enabledWhen, String... mixins) {
        this.path = path;
        this.defaultValue = defaultValue;
        this.enabledWhen = enabledWhen;
        this.mixins = List.of(mixins);
    }

    public String key() {
        return path.get(path.size() - 1);
    }

    public boolean isEnabled() {
        Object value = EarlyConfig.get(path);
        return enabledWhen.test(value != null && value.getClass() == defaultValue.getClass() ? value : defaultValue);
    }
}
