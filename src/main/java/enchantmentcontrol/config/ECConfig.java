package enchantmentcontrol.config;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.List;

public class ECConfig {
    public static final String FILE_NAME = "enchantmentcontrol-common.toml";

    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue PRINT_INFERRED;
    public static final ForgeConfigSpec.BooleanValue PRINT_INFERRED_EXPANDED;
    public static final List<String> CREATE_ENCHANTMENTS_PATH = List.of("firstSetup", "shouldCreateEnchantments");

    public static final List<String> ENABLE_INJECTION_PATH = List.of("debug", "enableEnchantmentInjection");
    public static final List<String> DISABLED_CLASSES_PATH = List.of("debug", "disabledClasses");
    public static final ForgeConfigSpec.BooleanValue PRINT_LOADED;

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
        b.comment(
                "Property jsons for enchantments found in /config/enchantmentcontrol/enchantments/... that are unknown in game will be created and filled with the given properties.",
                "Unset rarity defaults to COMMON, category to BREAKABLE and slots to all slots. Everything else uses the vanilla Enchantment defaults.",
                "Translation key for the name is enchantment.modid.enchid, which can be set via a resource pack.",
                "Clients joining a server need the same jsons, otherwise they can't connect."
        ).worldRestart().define("shouldCreateEnchantments", false);
        b.pop();

        b.comment("Debug Options").push("debug");
        b.comment(
                "Disable this to stop this mod from hooking into the code of all enchantment classes (vanilla and modded) that override the default behavior.",
                "This is mainly meant for testing if this mod is responsible for a crash. Most features won't work properly without it."
        ).worldRestart().define("enableEnchantmentInjection", true);
        b.comment(
                "Enchantment classes that should not be modified at all by this mod.",
                "Use this if there are crashes when this mod tries to automatically modify some mods enchantments.",
                "Class names look like net.minecraft.world.item.enchantment.DamageEnchantment"
        ).worldRestart().defineListAllowEmpty(List.of("disabledClasses"), ArrayList::new, o -> o instanceof String);
        PRINT_LOADED = b.comment("If enabled, writes all currently loaded enchantment infos to /config/enchantmentcontrol/loaded/ during startup. Can be used to check if a given json is actually loaded (and loaded correctly).")
                .define("printLoaded", false);
        b.pop();

        SPEC = b.build();
    }

    public static void onReload() {
    }
}
