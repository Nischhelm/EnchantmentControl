package enchantmentcontrol.config;

import net.minecraftforge.fml.loading.LoadingModList;

import java.util.List;
import java.util.function.Predicate;

/**
 * Config options that decide whether mixin classes get applied. Read from the config file before Forge loads it, so changes need a restart.
 * Mixin class names are relative to the mixin package. Must not reference Minecraft or Forge config classes, as it's used by the mixin plugin.
 */
public enum MixinToggle {
    ENCHANTMENT_INJECTION(List.of("debug", "enableEnchantmentInjection"), true, "EnchantmentSubclassMixin"),

    NEVER_TOO_EXPENSIVE(List.of("anvil", "costs", "neverTooExpensive"), true, Boolean.TRUE::equals, List.of("easyanvils"), "anvil.AnvilMenuMixin_NoExpensive", "anvil.AnvilScreenMixin_NoExpensive"),
    NO_COST_IF_UNCHANGED(List.of("anvil", "costs", "noCostIfUnchanged"), false, Boolean.TRUE::equals, List.of("easyanvils"), "anvil.AnvilMenuMixin_ZeroCostIfUnchanged"),
    FREE_RENAMES(List.of("anvil", "costs", "freeRenames"), false, Boolean.TRUE::equals, List.of("easyanvils"), "anvil.AnvilMenuMixin_FreeRename"),
    FREE_REPAIRS(List.of("anvil", "costs", "freeRepairs"), false, Boolean.TRUE::equals, List.of("easyanvils"), "anvil.AnvilMenuMixin_FreeRepair"),
    NO_XP_COSTS(List.of("anvil", "costs", "noXPCosts"), false, Boolean.TRUE::equals, List.of("easyanvils"), "anvil.AnvilMenuMixin_NoXPCost", "anvil.AnvilScreenMixin_NoXPCost"),
    CHANGE_SCALING(List.of("anvil", "costs", "priorWorkPenalty", "changeScaling"), false, Boolean.TRUE::equals, List.of("easyanvils"), "anvil.AnvilMenuMixin_RepairCostScaling"),
    FREE_BOOK_COMBINATION(List.of("anvil", "costs", "priorWorkPenalty", "freeBookCombination"), false, Boolean.TRUE::equals, List.of("easyanvils"), "anvil.AnvilMenuMixin_FreeBookCombo"),
    NO_INCREASE_ON_REPAIRS(List.of("anvil", "costs", "priorWorkPenalty", "noIncreaseOnRepairs"), false, Boolean.TRUE::equals, List.of("easyanvils"), "anvil.AnvilMenuMixin_NoPriceIncrease"),
    UNIVERSAL_REPAIR(List.of("anvil", "universalRepair", "enabled"), false, Boolean.TRUE::equals, List.of("easyanvils"), "anvil.AnvilMenuMixin_UniversalRepair"),
    // vanilla behavior is ANVIL, every other value needs the mixins
    CREATIVE_SKIPS_ITEM_CHECK(List.of("itemTypes", "creativeSkipsItemCheck"), "NONE", value -> !"ANVIL".equals(value),
            "anvil.AnvilMenuMixin_CreativeItemCheck", "anvil.EnchantCommandMixin_CreativeItemCheck"),

    // set to -1 to disable
    ETABLE_MAX_LVL(List.of("enchantingTable", "maxLvl"), 30, value -> (Integer) value >= 0, List.of("apotheosis"), "etable.EnchantmentHelperMixin_MaxLevel"),
    NO_AIR_REQUIREMENT(List.of("enchantingTable", "noAirRequirement"), false, Boolean.TRUE::equals, List.of("apotheosis"), "etable.EnchantmentTableBlockMixin_NoAirRequirement"),
    ALWAYS_REROLL(List.of("enchantingTable", "alwaysReroll"), false, Boolean.TRUE::equals, List.of("apotheosis"), "etable.EnchantmentMenuMixin_AlwaysReroll"),
    PREVIEW_CLUE(List.of("enchantingTable", "previewClue"), false, "etable.EnchantmentScreenMixin_PreviewClue"),
    FIRST_ENCHANT_UNDERLINED(List.of("various", "firstEnchantUnderlined"), true, "various.ItemStackMixin_FirstEnchantUnderlined"),
    FIX_LEVEL_DISPLAY(List.of("various", "fixLevelDisplay"), true, "various.EnchantmentMixin_LevelDisplay"),
    FIX_LOOT_TABLE_CRASH(List.of("various", "skipUnknownLootEnchantments"), true, "various.EnchantRandomlyFunctionMixin_SkipUnknown"),

    RE_ENCHANT(List.of("enchantingTable", "reEnchant", "allowReEnchant"), true, Boolean.TRUE::equals, List.of("apotheosis"), "etable.EnchantmentMenuMixin_ReEnchant", "etable.AnvilMenuMixin_ReEnchant");

    public static final List<String> DISABLED_CLASSES_PATH = List.of("debug", "disabledClasses");

    public final List<String> path;
    public final Object defaultValue;
    private final Predicate<Object> enabledWhen;
    /** Mod ids that make the toggle always disabled when present */
    private final List<String> incompatibleMods;
    public final List<String> mixins;

    MixinToggle(List<String> path, boolean defaultValue, String... mixins) {
        this(path, defaultValue, Boolean.TRUE::equals, mixins);
    }

    MixinToggle(List<String> path, Object defaultValue, Predicate<Object> enabledWhen, String... mixins) {
        this(path, defaultValue, enabledWhen, List.of(), mixins);
    }

    MixinToggle(List<String> path, Object defaultValue, Predicate<Object> enabledWhen, List<String> incompatibleMods, String... mixins) {
        this.path = path;
        this.defaultValue = defaultValue;
        this.enabledWhen = enabledWhen;
        this.incompatibleMods = incompatibleMods;
        this.mixins = List.of(mixins);
    }

    public String key() {
        return path.get(path.size() - 1);
    }

    /** The first installed mod that disables this toggle, null if there is none */
    public String getPresentIncompatibleMod() {
        for (String modId : incompatibleMods)
            if (LoadingModList.get().getModFileById(modId) != null) return modId;
        return null;
    }

    public boolean isEnabled() {
        if (getPresentIncompatibleMod() != null) return false;
        Object value = EarlyConfig.get(path);
        return enabledWhen.test(value != null && value.getClass() == defaultValue.getClass() ? value : defaultValue);
    }
}
