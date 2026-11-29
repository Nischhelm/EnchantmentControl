package enchantmentcontrol.config;

import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import enchantmentcontrol.config.provider.BlacklistConfigProvider;
import enchantmentcontrol.config.provider.IncompatibleConfigProvider;
import enchantmentcontrol.config.provider.IdRemapProvider;
import enchantmentcontrol.config.provider.ItemTypeConfigProvider;
import enchantmentcontrol.config.provider.MobTypeConfigProvider;
import enchantmentcontrol.util.AnvilCostUtil;
import enchantmentcontrol.util.UniversalRepairUtil;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ECConfig {
    public static final String FILE_NAME = "enchantmentcontrol-common.toml";

    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue PRINT_INFERRED;
    public static final ForgeConfigSpec.BooleanValue PRINT_INFERRED_EXPANDED;
    public static final ForgeConfigSpec.BooleanValue PRINT_INCOMPATS;
    public static final ForgeConfigSpec.BooleanValue PRINT_TYPES;
    public static final ForgeConfigSpec.BooleanValue PRINT_TYPE_BLACKLISTS;
    public static final List<String> CREATE_ENCHANTMENTS_PATH = List.of("firstSetup", "shouldCreateEnchantments");

    public static final ForgeConfigSpec.BooleanValue INCOMPAT_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<UnmodifiableConfig> INCOMPAT_GROUPS;

    public static final ForgeConfigSpec.BooleanValue ITEM_TYPES_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<UnmodifiableConfig> ITEM_TYPES_CUSTOM;
    public static final ForgeConfigSpec.BooleanValue ALLOW_MODDED_ITEMS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ITEM_BLACKLIST;
    public static final ForgeConfigSpec.BooleanValue GENERAL_ENABLED;
    public static final ForgeConfigSpec.BooleanValue GENERAL_ALLOW_MODDED;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ENCH_BLACKLIST_GENERAL;
    public static final ForgeConfigSpec.ConfigValue<UnmodifiableConfig> ITEM_TYPES_GENERAL;
    public static final ForgeConfigSpec.BooleanValue ANVIL_ENABLED;
    public static final ForgeConfigSpec.BooleanValue ANVIL_ALLOW_MODDED;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ENCH_BLACKLIST_ANVIL;
    public static final ForgeConfigSpec.ConfigValue<UnmodifiableConfig> ITEM_TYPES_ANVIL;

    public static final ForgeConfigSpec.BooleanValue PRINT_LOADED;

    public static final ForgeConfigSpec.EnumValue<CreativeOption> CREATIVE_SKIPS_ITEM_CHECK;
    public static final ForgeConfigSpec.ConfigValue<String> UNIVERSAL_REPAIR_ITEM;
    public static final ForgeConfigSpec.DoubleValue UNIVERSAL_REPAIR_AMOUNT;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> UNIVERSAL_REPAIR_BLACKLIST;

    public enum CreativeOption {
        BOTH(true, true), ANVIL(true, false), CMD(false, true), NONE(false, false);

        public final boolean anvil;
        public final boolean command;

        CreativeOption(boolean anvil, boolean command) {
            this.anvil = anvil;
            this.command = command;
        }
    }

    public static final ForgeConfigSpec.IntValue BLOOD_ANVIL_COST;
    public static final ForgeConfigSpec.BooleanValue BLOOD_ANVIL_DYNAMIC_COST;
    public static final ForgeConfigSpec.BooleanValue BLOOD_ANVIL_MOVE_PENALTY;
    public static final ForgeConfigSpec.BooleanValue BLOOD_ANVIL_ALLOW_BOOKS;
    public static final ForgeConfigSpec.BooleanValue BLOOD_ANVIL_ALLOW_ENCHANTED;
    public static final ForgeConfigSpec.BooleanValue BLOOD_ANVIL_ALLOW_ILLEGAL_LEVELS;
    public static final ForgeConfigSpec.BooleanValue BLOOD_ANVIL_ALLOW_EXCLUSIVE_ORIGINAL;
    public static final ForgeConfigSpec.BooleanValue BLOOD_ANVIL_ALLOW_EXCLUSIVE_TARGET;
    public static final ForgeConfigSpec.BooleanValue BLOOD_ANVIL_ALLOW_UNAPPLICABLE;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLOOD_ANVIL_BLACKLIST;
    public static final ForgeConfigSpec.BooleanValue BLOOD_ANVIL_AS_WHITELIST;

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLACKLIST_LIBRARIAN;
    public static final ForgeConfigSpec.BooleanValue LIBRARIAN_IS_WHITELIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLACKLIST_LEVELS;
    public static final ForgeConfigSpec.BooleanValue LEVELS_IS_WHITELIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLACKLIST_TABLE;
    public static final ForgeConfigSpec.BooleanValue TABLE_IS_WHITELIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BLACKLIST_RANDOM;
    public static final ForgeConfigSpec.BooleanValue RANDOM_IS_WHITELIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> DISABLED_ENCHANTMENTS;

    public static final ForgeConfigSpec.BooleanValue INFINITY_NO_ARROW;
    public static final ForgeConfigSpec.ConfigValue<UnmodifiableConfig> MOB_TYPES;
    public static final ForgeConfigSpec.ConfigValue<UnmodifiableConfig> ID_REMAPS;

    public static final ForgeConfigSpec.BooleanValue JEI_ENABLED;
    public static final ForgeConfigSpec.BooleanValue JEI_RARITY;
    public static final ForgeConfigSpec.BooleanValue JEI_INCOMPATIBLE;
    public static final ForgeConfigSpec.BooleanValue JEI_ITEM_TYPES;
    public static final ForgeConfigSpec.BooleanValue JEI_SLOTS;
    public static final ForgeConfigSpec.BooleanValue JEI_PRICE;
    public static final ForgeConfigSpec.BooleanValue JEI_ENCHANTABILITY;
    public static final ForgeConfigSpec.BooleanValue JEI_DESCRIPTION;
    public static final ForgeConfigSpec.BooleanValue JEI_ID;

    public static final ForgeConfigSpec.IntValue ETABLE_MAX_LVL;
    public static final ForgeConfigSpec.DoubleValue RE_ENCHANT_SKIP_CHANCE;
    public static final ForgeConfigSpec.IntValue RE_ENCHANT_MAX_TIMES;
    public static final ForgeConfigSpec.BooleanValue RE_ENCHANT_ALLOW_INCOMPATIBLE;
    public static final ForgeConfigSpec.BooleanValue RE_ENCHANT_COMBINE;
    public static final ForgeConfigSpec.BooleanValue RE_ENCHANT_ALLOW_ANVILED;
    public static final ForgeConfigSpec.BooleanValue ENCH_COUNT_TOOLTIP_ENABLED;
    public static final ForgeConfigSpec.BooleanValue ENCH_COUNT_TOOLTIP_EVERYWHERE;
    public static final ForgeConfigSpec.BooleanValue ENCH_COUNT_TOOLTIP_ON_SHIFT;

    public static final ForgeConfigSpec.EnumValue<AnvilCostUtil.ScalingType> SCALING_TYPE;
    public static final ForgeConfigSpec.DoubleValue SCALING_FACTOR;
    public static final ForgeConfigSpec.EnumValue<AnvilCostUtil.ComboType> COMBINATION_TYPE;
    public static final ForgeConfigSpec.BooleanValue TOOLTIP_ENABLED;
    public static final ForgeConfigSpec.BooleanValue TOOLTIP_EVERYWHERE;
    public static final ForgeConfigSpec.BooleanValue TOOLTIP_ON_SHIFT;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("If you're a modpack dev just starting to set up this mod, you probably want to start here.").push("firstSetup");
        PRINT_INFERRED = b.comment(
                "!Disables itself after a one time use!",
                "",
                "If enabled, during startup this mod will infer info about all registered enchantments and print them out in /config/enchantmentcontrol/inferred-inactive/.",
                "The created json files can be used as blueprints from which to work off of.",
                "To do so, copy everything to /config/enchantmentcontrol/enchantments/, then delete every file + line in file that should stay default/untouched.",
                "DEBUG: These can also be used to check if the changes you apply to the enchantments are actually applied, which would reflect in the inferred files",
                "WARNING: All files in /inferred-inactive/ will be overwritten every time you start the game with this option enabled"
        ).define("printInferred", true);
        PRINT_INFERRED_EXPANDED = b.comment(
                "When inferring jsons from existing enchants, enabling this will also infer info that is usually not interesting or otherwise problematic to modify:",
                " - category - the rigid base type (EnchantmentCategory) to check if the enchant can go on an item. Modifying this in tandem with the item type configs isn't advised",
                " - slots - rarely used system in what slot an enchant has to be in to be used",
                " - minLvl - basically always 1",
                " - enchantability - to modify at which lvl which enchant is available on enchanting table and connected systems",
                " - isAllowedOnBooks - only used when enchanting books on the enchanting table, where those disallowed will never be rolled",
                " - isTradeable - whether librarians can offer it",
                " - isDiscoverable - whether it can be rolled on the enchanting table and in random loot",
                "Every option that is not existing in a json will keep the enchantment unmodified there, so reduction is advised."
        ).define("printInferredExpanded", false);
        PRINT_INCOMPATS = b.comment(
                "!Disables itself after a one time use!",
                "",
                "If enabled, during startup this mod will check all present incompatibilities between enchantments and print them out into incompatible.groups.",
                "This is done because this mod fully overwrites enchantment incompatibility, so this step should be re-done every time a new mod with enchantments is added to a modpack, to keep its inherent incompats.",
                "",
                "WARNING: this will overwrite your current incompatible.groups setup!"
        ).define("printIncompats", true);
        PRINT_TYPES = b.comment(
                "!Disables itself after a one time use!",
                "",
                "If enabled, during startup this mod will check what items every enchant allows and print the result out into itemTypes.general.types and itemTypes.anvil.types.",
                "This mod overrides the default item type system, so removing an enchant from the item types will actually disallow it, except if there is allowed modded behavior interfering.",
                "Note: this system tries to be helpful and infers a bit more info than it needs to (the anvil section could be empty as that's all modded behavior, so removing these entries won't do anything).",
                "It is not able to find and translate every single modded behavior, and might even mistranslate rare modded application rules.",
                "So if you want full control (allowModdedEnchantmentBehaviors = false) you will have to figure out those rules and translate them to custom item types yourself.",
                "This step should be re-done every time a new mod with enchantments is added to a modpack, to keep its inherent types.",
                "",
                "WARNING: this will overwrite your current itemTypes.general.types and itemTypes.anvil.types!"
        ).define("printTypes", true);
        PRINT_TYPE_BLACKLISTS = b.comment(
                "If enabled, printTypes also lists all enchantments and items that have their own rules for which items they go on in the moddedEnchantmentBlacklist / moddedItemBlacklist options,",
                "and turns those into whitelists by disabling the allowModded...Behaviors options. Nothing uses its own rules then, until added back to the lists.",
                "This makes it easier to see which enchantments and items need to be accounted for, if you want full control over item types"
        ).define("printItemTypeBlacklists", false);
        b.comment(
                "Property jsons for enchantments found in /config/enchantmentcontrol/enchantments/... that are unknown in game will be created and filled with the given properties.",
                "Unset rarity defaults to COMMON, category to BREAKABLE and slots to all slots. Everything else uses the vanilla Enchantment defaults.",
                "Translation key for the name is enchantment.modid.enchid, which can be set via a resource pack.",
                "Clients joining a server need the same jsons, otherwise they can't connect."
        ).worldRestart().define("shouldCreateEnchantments", false);
        b.pop();

        b.comment("Which enchantment is incompatible with what other enchantment?").push("incompatible");
        INCOMPAT_ENABLED = b.comment("Global Toggle to disable the entire incompatible groups override").define("enabled", true);
        INCOMPAT_GROUPS = b.comment(
                "Each entry is a group of mutually exclusive enchantments, like Smite, Sharpness and Bane of Arthropods",
                "Pattern: \"group name\" = [\"modid:enchid\", ...]",
                "Can be auto filled using firstSetup.printIncompats",
                "Warning: this mod takes full control of enchantments incompatibilities with each other",
                "  so run the first setup every time you add mods that have enchants, then compare with what you set up to stay up to date"
        ).define(List.of("groups"), ECConfig::newTable, o -> o instanceof UnmodifiableConfig);
        b.pop();

        b.comment("What enchantment goes on which item?").push("itemTypes");
        ITEM_TYPES_ENABLED = b.comment("Global Toggle to disable the entire item types category").define("enabled", true);
        ALLOW_MODDED_ITEMS = b.comment(
                "Some modded items only pretend to be a specific item type without actually being one, by overriding which enchantments they accept.",
                "Enabling this toggle will make the category item types (SWORD, ARMOR, BOW, ...) match those too.",
                "Disabling will instead only look at the actual checks of each EnchantmentCategory (like SWORD = has to be a SwordItem) to match.",
                "It is closer to an unmodified experience if you keep this enabled. Disable it if you want full control over what enchants go on which items using custom types.",
                "Custom item types, ANY and the class based types (AXE, PICKAXE, ...) never ask the item."
        ).define("allowModdedItemBehaviors", true);
        ITEM_BLACKLIST = b.comment(
                "Items listed here will run against what is set in allowModdedItemBehaviors:",
                " - If modded behaviors are generally allowed, items listed here will not have their modded behavior allowed",
                " - If modded behaviors are generally disallowed, items listed here will have their modded behavior be allowed anyway"
        ).defineListAllowEmpty(List.of("moddedItemBlacklist"), ArrayList::new, o -> o instanceof String);
        ITEM_TYPES_CUSTOM = b.comment(
                "Enchantments are allowed on items using item types. Define custom item types here.",
                "Pattern: [itemTypes.customTypes.MY_TYPE] with type = \"TAG\" and values = [\"forge:tools/knives\", ...]",
                "Available types:",
                "  EXACT: matches item ids exactly",
                "  MODID: matches all items of the given modids",
                "  REGEX: matches item ids against regexes",
                "  CLASS: matches items that have one of the given classes in their java inheritance hierarchy, like net.minecraft.world.item.SwordItem",
                "  TAG: matches items with one of the given item tags"
        ).define(List.of("customTypes"), ECConfig::newTable, o -> o instanceof UnmodifiableConfig);
        CREATIVE_SKIPS_ITEM_CHECK = toggle(b, MixinToggle.CREATIVE_SKIPS_ITEM_CHECK, CreativeOption.NONE,
                "Whether creative mode ignores the item check (any enchantment on any item) in the ANVIL, the /enchant command (CMD), BOTH or NONE",
                "Vanilla: ANVIL",
                "The anvil part does nothing with Easy Anvils");

        b.comment(
                "Whenever enchantments are checked against items to possibly apply the enchantment, the rules in here are checked, to a modifiably varying degree.",
                "Order of checks:",
                " Enchanting table (and everything else that isn't the anvil):",
                "  1. inverted (!) types in general.types -> disallowed",
                "  2. enchantment overrides the check itself and is allowed modded behavior -> its own rules decide",
                "  3. otherwise general.types decide",
                " Anvil (and /enchant command):",
                "  1. inverted (!) types in anvil.types -> disallowed",
                "  2. inverted (!) types in general.types -> disallowed, unless a type in anvil.types matches",
                "  3. enchantment overrides the check itself and is allowed modded behavior -> its own rules decide",
                "  4. otherwise anvil.types or the enchanting table check decide"
        ).push("general");
        GENERAL_ENABLED = b.comment("Global Toggle to disable the entire general item types category").define("enabled", true);
        GENERAL_ALLOW_MODDED = b.comment(
                "Some enchantments come with their own item applicability rules (vanilla example: Sharpness is allowed on axes in the anvil).",
                "For such enchantments, enabling this toggle will let these rules decide instead of general.types.",
                " This only matters for enchantments that actually override canApplyAtEnchantingTable, all others always use general.types.",
                " The enchantment's own rules can allow and disallow items, regardless of what the types say.",
                " If those rules fall back to the default check, general.types are used in its place.",
                "Disabling will instead only use general.types to match.",
                "Note: inverted types (!TYPE) still apply, they will disallow matching items even if the custom behavior would allow them"
        ).define("allowModdedEnchantmentBehaviors", true);
        ENCH_BLACKLIST_GENERAL = b.comment(
                "Enchantments listed here will run against what is set in allowModdedEnchantmentBehaviors:",
                " - If modded behaviors are generally allowed, enchants listed here will not have their modded behavior allowed",
                " - If modded behaviors are generally disallowed, enchants listed here will have their modded behavior be allowed anyway"
        ).defineListAllowEmpty(List.of("moddedEnchantmentBlacklist"), ArrayList::new, o -> o instanceof String);
        ITEM_TYPES_GENERAL = b.comment(
                "Item type name and a list of enchantments that can generally go on items with this type",
                " Pattern: \"TYPE\" = [\"modid:enchid\", ...]",
                " You can also invert item type matches by adding a \"!\" in front of the type name, like \"!SWORD\"",
                " This will disallow any item that matches the given type from using the given enchantments, both here and in the anvil, regardless of any custom behavior",
                " (in the anvil, matching anvil.types can re-allow it)"
        ).define(List.of("types"), ECConfig::newTable, o -> o instanceof UnmodifiableConfig);
        b.pop();

        b.comment(
                "This is checked when an enchantment is applied to an item using the anvil or the /enchant command (java internal: canEnchant)",
                "The behavior in here is added on top of the general behavior, if enchantments don't change that up (and they are allowed to)"
        ).push("anvil");
        ANVIL_ENABLED = b.comment("Global Toggle to disable the entire anvil-specific item types category").define("enabled", true);
        ANVIL_ALLOW_MODDED = b.comment(
                "Same as general.allowModdedEnchantmentBehaviors but specifically for the anvil and /enchant command.",
                "Overriding this check is pretty common for mods, so allowing this is a good idea.",
                " Even vanilla does it, to allow Sharpness, Smite & Bane of Arthropods on axes, Efficiency on shears and Thorns on all armor pieces",
                "Disable this only if you want total control, then only anvil.types are used, on top of whatever behavior happens in general"
        ).define("allowModdedEnchantmentBehaviors", true);
        ENCH_BLACKLIST_ANVIL = b.comment(
                "Enchantments listed here will run against what is set in allowModdedEnchantmentBehaviors:",
                " - If modded behaviors are generally allowed, enchants listed here will not have their modded behavior allowed",
                " - If modded behaviors are generally disallowed, enchants listed here will have their modded behavior be allowed anyway"
        ).defineListAllowEmpty(List.of("moddedEnchantmentBlacklist"), ArrayList::new, o -> o instanceof String);
        ITEM_TYPES_ANVIL = b.comment(
                "Item type name and a list of enchantments that can go on items with this type when using the anvil (and the /enchant command), additionally to general.types",
                " Any type name from general.types and customTypes can be used here too, including inverted (!) ones.",
                " Inverted types disallow matching items in the anvil regardless of any custom behavior",
                " Matching types here can re-allow items in the anvil that are disallowed by inverted types in general.types"
        ).define(List.of("types"), ECConfig::newTable, o -> o instanceof UnmodifiableConfig);
        b.pop();
        b.pop();

        b.comment(
                "Blacklists for enchantments from various sources (or entirely)",
                "Single enchantments can also be made untradeable / undiscoverable via \"isTradeable\" and \"isDiscoverable\" in their jsons"
        ).push("blacklists");
        BLACKLIST_LIBRARIAN = b.comment("Librarians will not offer enchanted books with enchantments in this list").defineListAllowEmpty(List.of("librarian"), ArrayList::new, o -> o instanceof String);
        LIBRARIAN_IS_WHITELIST = b.comment("Treats the librarian list as whitelist").define("librarianIsWhitelist", false);
        BLACKLIST_LEVELS = b.comment(
                "Enchanting with levels outside of the enchanting table will not roll enchantments in this list.",
                "This includes loot with enchant_with_levels (fishing, chests), enchanted gear of mobs and enchanted items sold by villagers"
        ).defineListAllowEmpty(List.of("levels"), ArrayList::new, o -> o instanceof String);
        LEVELS_IS_WHITELIST = b.comment("Treats the levels list as whitelist").define("levelsIsWhitelist", false);
        BLACKLIST_TABLE = b.comment(
                "The enchanting table will not roll enchantments in this list",
                "Doesn't work with Apotheosis, its enchanting table uses the levels list instead"
        ).defineListAllowEmpty(List.of("enchantingTable"), ArrayList::new, o -> o instanceof String);
        TABLE_IS_WHITELIST = b.comment("Treats the enchanting table list as whitelist").define("enchantingTableIsWhitelist", false);
        BLACKLIST_RANDOM = b.comment("Fully random enchantments (loot with enchant_randomly, like most chest books) will not use enchantments in this list").defineListAllowEmpty(List.of("random"), ArrayList::new, o -> o instanceof String);
        RANDOM_IS_WHITELIST = b.comment("Treats the random list as whitelist").define("randomIsWhitelist", false);
        DISABLED_ENCHANTMENTS = b.comment(
                "Enchantments in this list are disabled: they never get rolled or offered anywhere and can't be applied in the anvil, enchanting table or with /enchant.",
                "They still exist, so items that already have them keep them."
        ).defineListAllowEmpty(List.of("disabled"), ArrayList::new, o -> o instanceof String);
        b.pop();

        b.comment(
                "Options for anvil mechanics",
                "Easy Anvils replaces the anvil logic, so all mixin toggles in costs and universalRepair are disabled with it. It has its own options for most of them."
        ).push("anvil");
        b.comment("Options for the XP costs of anvil actions, including the prior work penalty (\"RepairCost\") of items").push("costs");
        toggle(b, MixinToggle.NEVER_TOO_EXPENSIVE, "Removes the \"Too Expensive!\" limit of anvils");
        toggle(b, MixinToggle.NO_COST_IF_UNCHANGED, "If enabled, adding enchants with lower level or with already max lvl (anything leaving the resulting lvl the same as the one on the left item) will cost 0 XP in the anvil.");
        toggle(b, MixinToggle.FREE_RENAMES,
                "If enabled, renaming an item in the anvil will not cost any XP.",
                "If nothing else costs XP in that anvil action, the prior work penalty (\"RepairCost\") of the items isn't paid either, making plain renames completely free.");
        toggle(b, MixinToggle.FREE_REPAIRS,
                "If enabled, repairing an item in the anvil will not cost any XP.",
                "This removes the 1 lvl per repair material used, as well as the 2 lvls for repairing with a second item of the same type.",
                "If nothing else costs XP in that anvil action, the prior work penalty (\"RepairCost\") of the items isn't paid either, making plain repairs completely free.");
        toggle(b, MixinToggle.NO_XP_COSTS,
                "If enabled, using the anvil will never require or cost any XP. The XP cost isn't displayed anymore either.",
                "Note: the prior work penalty (\"RepairCost\") of items still increases as usual and items can still become \"Too Expensive!\" if enabled. You can disable these separately.");

        b.comment("Options for the prior work penalty (\"RepairCost\"), the additional XP cost items accumulate every time they are used in the anvil").push("priorWorkPenalty");
        toggle(b, MixinToggle.CHANGE_SCALING, "Main toggle for scalingType, scalingFactor and combinationType to be applied");
        SCALING_TYPE = b.comment(
                "How the prior work penalty scales with increased uses of the anvil",
                "Available Types:",
                "  EXPONENTIAL (a^n) - 1: Default system, possibly with modified scaling factor. Every use multiplies the current cost by the given factor (-1)",
                "  QUADRATIC (a x n²): Less steep increase on more uses. With a factor of 1 it's similar to exponential but doesn't go as crazy for higher uses",
                "  LINEAR (a x n): Slow increase. Every use adds the given factor to the current cost.",
                "  CONST (a): No increase. Items that have been used in the anvil previously will have a fixed additional cost of the given factor. Items never used in the anvil before will have no additional cost.",
                "In all of those, a is the scalingFactor defined here and n is the current use count",
                "Personal suggestion to use QUADRATIC with factor 1. Extremely close to default for anvil uses of 0-5, noticeably less crazy increase for higher uses",
                "Default: 0, 1, 3, 7, 15, 31, 63, 127, 255, 512, 1023",
                "Suggested quadratic: 0, 1, 4, 9, 16, 25, 36, 49, 64, 81, 100",
                "Requires changeScaling"
        ).defineEnum("scalingType", AnvilCostUtil.ScalingType.EXPONENTIAL);
        SCALING_FACTOR = b.comment(
                "Scaling factor \"a\" used in combination with the scalingType defined here.",
                "Default is EXPONENTIAL with a factor of 2",
                "Requires changeScaling"
        ).defineInRange("scalingFactor", 2.0, Float.MIN_VALUE, Float.MAX_VALUE);
        COMBINATION_TYPE = b.comment(
                "How the prior work penalty of two items that are combined in the anvil get combined for the resulting item",
                "  MAX: The default system. The resulting item will use the bigger penalty of the two ingredient items (+1 use)",
                "  SUM: Will add up the two items penalties (+1 use)",
                "  AVERAGE: Will average the two items penalties (+1 use)",
                "  MIN: Will take the smaller penalty of the two ingredient items (+1 use). Probably not a great idea to use this one but who knows.",
                "Note: This also applies to the anvil use COUNT used to calculate the penalty",
                "Requires changeScaling"
        ).defineEnum("combinationType", AnvilCostUtil.ComboType.MAX);
        toggle(b, MixinToggle.FREE_BOOK_COMBINATION, "If enabled, combining two enchanted books that each have the same single enchantment at the same lvl (Prot 3 + Prot 3 = Prot 4) doesn't add a prior work penalty");
        toggle(b, MixinToggle.NO_INCREASE_ON_REPAIRS, "If enabled, using the anvil on an item without modifying its enchantments (repair with item or material, renames) will not increase its prior work penalty");

        b.comment("Options for the tooltip showing how often an item has been used in the anvil").push("tooltip");
        TOOLTIP_ENABLED = b.comment("When in the anvil gui, adds a tooltip to items with a prior work penalty to indicate how often they have been used at the anvil already. Only in advanced mode = F3+H").define("enabled", true);
        TOOLTIP_EVERYWHERE = b.comment("When enabled, the anvil use tooltip will be shown everywhere, not just in the anvil GUI").define("showEverywhere", false);
        TOOLTIP_ON_SHIFT = b.comment("When enabled, the anvil use tooltip will be shown when pressing Shift instead of requiring advanced mode (F3+H)").define("onShiftKey", false);
        b.pop();
        b.pop();
        b.pop();

        b.comment("Options for an item that can repair any repairable item in the anvil").push("universalRepair");
        toggle(b, MixinToggle.UNIVERSAL_REPAIR, "If enabled, the given item can be used in the right anvil slot to repair any repairable item, similar to repair materials");
        UNIVERSAL_REPAIR_ITEM = b.comment("Registry name of the universal repair item, like minecraft:nether_star").define("itemName", "minecraft:nether_star");
        UNIVERSAL_REPAIR_AMOUNT = b.comment(
                "How much of the max durability each universal repair item repairs. Default 0.5 = 50%",
                "Like with repair materials, multiple items in the stack can be used at once, each costing 1 lvl (if repairing isn't set to be free)"
        ).defineInRange("repairAmount", 0.5, 0.001, 1.0);
        UNIVERSAL_REPAIR_BLACKLIST = b.comment(
                "Items that can't be repaired with the universal repair item.",
                "Entries with a colon are item ids (modid:itemname), entries without a colon are item type names as defined in itemTypes (for example SWORD or ARMOR)"
        ).defineListAllowEmpty(List.of("itemBlacklist"), ArrayList::new, o -> o instanceof String);
        b.pop();

        b.comment("Options for the Blood Anvil, a block similar to the anvil which moves the enchantments of the left item onto the right item").push("bloodAnvil");
        b.comment(
                "Enables the Blood Anvil.",
                "Clients joining a server need the same setting, otherwise they can't connect. Changes need a restart."
        ).worldRestart().define("enabled", true);
        BLOOD_ANVIL_COST = b.comment("How many XP levels using the Blood Anvil costs, flat").defineInRange("cost", 100, 0, Integer.MAX_VALUE);
        BLOOD_ANVIL_DYNAMIC_COST = b.comment("If enabled, the cost depends on the moved enchantments instead: their lvl times a rarity multiplier, like in the anvil").define("costIsDynamic", false);
        BLOOD_ANVIL_MOVE_PENALTY = b.comment("If enabled, the prior work penalties of both items get combined too, the same way the anvil does according to anvil.costs.priorWorkPenalty.combinationType, but without increasing it").define("movePriorWorkPenalty", true);
        BLOOD_ANVIL_ALLOW_BOOKS = b.comment("Allows to move enchantments onto a book or enchanted book").define("allowBooks", false);
        BLOOD_ANVIL_ALLOW_ENCHANTED = b.comment(
                "Allows to move enchantments onto an already enchanted item.",
                "If a moved enchantment is already on the item, the one with the bigger level is kept, ignoring combination rules like 4+4=5"
        ).define("allowEnchanted", true);
        BLOOD_ANVIL_ALLOW_ILLEGAL_LEVELS = b.comment(
                "If disabled, levels of moved enchantments get clamped to their allowed range",
                "Note: enchantments already on the target item keep their level, even if it's outside of the allowed range"
        ).define("allowIllegalLevels", false);
        BLOOD_ANVIL_ALLOW_EXCLUSIVE_ORIGINAL = b.comment(
                "If disabled, only one of mutually exclusive enchantments on the original item gets moved.",
                "Enabling this allows to move existing illegal enchantment combinations."
        ).define("allowMutuallyExclusiveOriginal", false);
        BLOOD_ANVIL_ALLOW_EXCLUSIVE_TARGET = b.comment(
                "If disabled, enchantments that are mutually exclusive with ones already on the target item don't get moved.",
                "Only matters if allowEnchanted is enabled. Enabling this allows to create illegal enchantment combinations."
        ).define("allowMutuallyExclusiveTarget", false);
        BLOOD_ANVIL_ALLOW_UNAPPLICABLE = b.comment(
                "If enabled, moved enchantments don't need to be able to go on the target item.",
                "Note: this allows all kinds of unintended item and enchantment combinations of which most will not do anything. Handle with care"
        ).define("allowUnapplicable", false);
        BLOOD_ANVIL_BLACKLIST = b.comment("Items that can't receive enchantments from the Blood Anvil").defineListAllowEmpty(List.of("targetBlacklist"), ArrayList::new, o -> o instanceof String);
        BLOOD_ANVIL_AS_WHITELIST = b.comment("Treats targetBlacklist as whitelist").define("targetBlacklistIsWhitelist", false);
        b.pop();
        b.pop();

        b.comment("Options for enchanting table mechanics").push("enchantingTable");
        ETABLE_MAX_LVL = b.comment(withRestartNote(new String[]{
                "Max level the enchanting table can roll. Only works in steps of 2.",
                "Set to -1 to not change the table at all",
                "Disabled with Apotheosis"
        })).worldRestart().defineInRange("maxLvl", 30, -1, Integer.MAX_VALUE);
        toggle(b, MixinToggle.NO_AIR_REQUIREMENT,
                "Removes the requirement of the blocks between the enchanting table and bookshelves needing to be air (or similar) for the bookshelves to count.",
                "Disabled with Apotheosis");
        toggle(b, MixinToggle.ALWAYS_REROLL,
                "Restores the behavior of older Minecraft versions of rolling new enchantments whenever the contents of the enchanting table change.",
                "Disabled with Apotheosis");
        toggle(b, MixinToggle.PREVIEW_CLUE, "Shows the enchantment clue directly in the enchanting table GUI instead of needing to hover over it.");

        b.comment("Options for enchanting already enchanted items in the enchanting table").push("reEnchant");
        toggle(b, MixinToggle.RE_ENCHANT,
                "Allows to enchant already enchanted items in the enchanting table. This adds to the existing enchantments.",
                "Disabled with Apotheosis");
        RE_ENCHANT_SKIP_CHANCE = b.comment(
                "Chance to not count an enchanting of an item, which allows to enchant it again more often than maxTimes",
                "Requires allowReEnchant"
        ).defineInRange("skipCountChance", 0.2, 0.0, 1.0);
        RE_ENCHANT_MAX_TIMES = b.comment(
                "How often items can be enchanted in the enchanting table before they can't be enchanted again.",
                "Items enchanted through other means (loot etc) start at 0, just like unenchanted crafted items",
                "Set to 0 to not allow re-enchanting at all, set to 1 to allow re-enchanting enchanted loot once",
                "Requires allowReEnchant"
        ).defineInRange("maxTimes", 1, 0, Integer.MAX_VALUE);
        RE_ENCHANT_ALLOW_INCOMPATIBLE = b.comment(
                "If enabled, enchantments incompatible with the existing ones can still be added when enchanting again",
                "Requires allowReEnchant"
        ).define("allowIncompatible", false);
        RE_ENCHANT_COMBINE = b.comment(
                "If enabled, rolled enchantments the item already has get combined with the existing lvl when enchanting again.",
                "Works like the anvil (same lvls: +1, otherwise the higher one), capped at the enchantment's max lvl.",
                "Requires allowReEnchant"
        ).define("combineExisting", false);
        RE_ENCHANT_ALLOW_ANVILED = b.comment(
                "If enabled, items that have already been used in the anvil can be enchanted again too",
                "Requires allowReEnchant"
        ).define("allowAlreadyAnviled", false);

        b.comment("Options for the tooltip showing how often an item has been enchanted in the enchanting table").push("tooltip");
        ENCH_COUNT_TOOLTIP_ENABLED = b.comment("When in the enchanting table GUI, adds a tooltip to enchantable items to show how often they have been enchanted already. Only in advanced mode = F3+H").define("enabled", true);
        ENCH_COUNT_TOOLTIP_EVERYWHERE = b.comment("When enabled, the tooltip will be shown everywhere, not just in the enchanting table GUI").define("showEverywhere", false);
        ENCH_COUNT_TOOLTIP_ON_SHIFT = b.comment("When enabled, the tooltip will be shown when pressing Shift instead of requiring advanced mode (F3+H)").define("onShiftKey", false);
        b.pop();
        b.pop();
        b.pop();

        b.comment("Various options that don't fit anywhere else").push("various");
        toggle(b, MixinToggle.FIRST_ENCHANT_UNDERLINED, "In tooltips of items with more than one enchantment, the first one is underlined");
        toggle(b, MixinToggle.FIX_LEVEL_DISPLAY,
                "Displays enchantment levels without a lang entry (vanilla only has 1-10) as numbers, instead of \"enchantment.level.11\".",
                "Levels with a lang entry keep using it, so resource packs can still change them");
        toggle(b, MixinToggle.FIX_LOOT_TABLE_CRASH,
                "Loot tables with enchant_randomly functions listing unknown enchantments (for example of mods that aren't installed) skip those enchantments instead of failing to load entirely.",
                "If all listed enchantments are unknown, any enchantment can be chosen like with an empty list");
        INFINITY_NO_ARROW = b.comment(
                "Allows to draw bows enchanted with Infinity without having any arrows in the inventory.",
                "Vanilla Infinity already shoots without consuming arrows, but still requires one to be in the inventory to start drawing the bow.",
                "Note: only affects vanilla bows and modded bows that fire Forge's ArrowNockEvent"
        ).define("infinityNeedsNoArrow", true);
        b.pop();

        b.comment("Advanced options").push("advanced");
        b.comment(withRestartNote(new String[]{
                "Override vanilla rarity weights (COMMON = 10, UNCOMMON = 5, RARE = 2, VERY_RARE = 1)",
                "or define your own rarities with their own weights here, which can then be used in the enchantment jsons.",
                "Custom rarities cost like VERY_RARE in the anvil.",
                "Pattern: RARITY_NAME = weight",
                "Example:",
                "  COMMON = 20",
                "  LEGENDARY = 1"
        })).worldRestart().define(List.of("rarities"), ECConfig::newTable, o -> o instanceof UnmodifiableConfig);
        MOB_TYPES = b.comment(
                "Mob types decide which mobs get extra damage from Smite (UNDEAD), Bane of Arthropods (ARTHROPOD) and Impaling (WATER).",
                "UNDEAD also affects potions like healing and harming. Add mobs that don't have a mob type of their own to one of them here.",
                "Available mob types: UNDEAD, ARTHROPOD, ILLAGER, WATER",
                "Pattern: [advanced.mobTypes.UNDEAD] with type = \"MODID\" and values = [\"somemod\", ...]",
                "Available types:",
                "  EXACT: matches entity ids exactly",
                "  MODID: matches all entities of the given modids",
                "  REGEX: matches entity ids against regexes",
                "  CLASS: matches entities that have one of the given classes in their java inheritance hierarchy",
                "  TAG: matches entities with one of the given entity type tags"
        ).define(List.of("mobTypes"), ECConfig::newTable, o -> o instanceof UnmodifiableConfig);
        ID_REMAPS = b.comment(
                "Enchantments on items with the old id get read as the enchantment with the new id, for example after replacing a mod.",
                "Once such an item is changed (for example in the anvil), it gets saved with the new id.",
                "Pattern: \"oldmod:enchid\" = \"newmod:enchid\""
        ).define(List.of("idRemaps"), ECConfig::newTable, o -> o instanceof UnmodifiableConfig);
        b.pop();

        b.comment("Mod compatibility").push("compat");
        b.comment("Info about enchantments shown on enchanted books in Just Enough Items. Changes apply when JEI reloads (rejoining the world)").push("jei");
        JEI_ENABLED = b.comment("Global toggle for the enchantment info JEI plugin").define("enabled", true);
        JEI_RARITY = b.comment("Shows rarity, treasure and curse status").define("rarity", true);
        JEI_INCOMPATIBLE = b.comment("Shows incompatible enchantments").define("incompatible", true);
        JEI_ITEM_TYPES = b.comment("Shows the item types the enchantment can go on").define("itemTypes", true);
        JEI_SLOTS = b.comment("Shows in which equipment slots the enchantment works").define("slots", false);
        JEI_PRICE = b.comment("Shows the XP cost of applying it in the anvil (from a book / from an item) and the emerald price range at librarians").define("price", false);
        JEI_ENCHANTABILITY = b.comment("Shows the enchantability range in which the enchantment lvl can be rolled").define("enchantability", true);
        JEI_DESCRIPTION = b.comment("Shows the enchantment description, if there is a lang entry enchantment.modid.enchid.desc (for example from Enchantment Descriptions)").define("description", true);
        JEI_ID = b.comment("Shows the enchantment id (modid:enchid)").define("id", true);
        b.pop();
        b.pop();

        b.comment("Debug Options").push("debug");
        toggle(b, MixinToggle.ENCHANTMENT_INJECTION,
                "Disable this to stop this mod from hooking into the code of all enchantment classes (vanilla and modded) that override the default behavior.",
                "This is mainly meant for testing if this mod is responsible for a crash. Most features won't work properly without it.");
        b.comment(
                "Enchantment classes that should not be modified at all by this mod.",
                "Use this if there are crashes when this mod tries to automatically modify some mods enchantments.",
                "Class names look like net.minecraft.world.item.enchantment.DamageEnchantment"
        ).worldRestart().defineListAllowEmpty(List.of("disabledClasses"), ArrayList::new, o -> o instanceof String);
        PRINT_LOADED = b.comment("If enabled, writes all currently loaded enchantment infos to /config/enchantmentcontrol/loaded/ during startup. Can be used to check if a given json is actually loaded (and loaded correctly).")
                .define("printLoaded", false);
        b.pop();

        SPEC = b.build();

        for (MixinToggle toggle : MixinToggle.values())
            if (!SPEC.getValues().contains(toggle.path))
                throw new IllegalStateException("Mixin toggle " + toggle + " is not defined at " + toggle.path);
    }

    /** Defines a mixin toggle at the current position of the builder, which has to match the toggle's path */
    private static ForgeConfigSpec.BooleanValue toggle(ForgeConfigSpec.Builder b, MixinToggle toggle, String... comment) {
        return b.comment(withRestartNote(comment)).worldRestart().define(toggle.key(), (boolean) toggle.defaultValue);
    }

    private static <E extends Enum<E>> ForgeConfigSpec.EnumValue<E> toggle(ForgeConfigSpec.Builder b, MixinToggle toggle, E defaultValue, String... comment) {
        return b.comment(withRestartNote(comment)).worldRestart().defineEnum(toggle.key(), defaultValue);
    }

    private static String[] withRestartNote(String[] comment) {
        String[] out = java.util.Arrays.copyOf(comment, comment.length + 1);
        out[comment.length] = "(Mixin toggle, changes need a restart)";
        return out;
    }

    public static void onReload() {
        IncompatibleConfigProvider.reload();
        ItemTypeConfigProvider.reload();
        BlacklistConfigProvider.reload();
        UniversalRepairUtil.reload();
        MobTypeConfigProvider.reload();
        IdRemapProvider.reload();
    }

    /** Reads a config table of name -> string */
    public static Map<String, String> readStringTable(UnmodifiableConfig table) {
        Map<String, String> out = new LinkedHashMap<>();
        for (UnmodifiableConfig.Entry entry : table.entrySet())
            if (entry.getValue() != null) out.put(entry.getKey(), entry.getValue().toString());
        return out;
    }

    public static Config newTable() {
        return TomlFormat.newConfig(LinkedHashMap::new);
    }

    /** Reads a config table of name -> list of strings */
    public static Map<String, List<String>> readStringListTable(UnmodifiableConfig table) {
        Map<String, List<String>> out = new LinkedHashMap<>();
        for (UnmodifiableConfig.Entry entry : table.entrySet()) {
            if (!(entry.getValue() instanceof Collection<?> values)) continue;
            List<String> list = new ArrayList<>();
            for (Object value : values) if (value != null) list.add(value.toString().trim());
            out.put(entry.getKey(), list);
        }
        return out;
    }

    public static Config writeStringListTable(Map<String, ? extends Collection<String>> map) {
        Config table = newTable();
        map.forEach((name, values) -> table.set(List.of(name), new ArrayList<>(values)));
        return table;
    }
}
