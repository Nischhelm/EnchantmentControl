package enchantmentcontrol.config.folders;

import enchantmentcontrol.Tags;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;

import java.util.LinkedHashMap;
import java.util.Map;

@MixinConfig(name = Tags.MODID)
public class FirstSetupConfig {
    @Config.Comment("Options to remap enchantment ids (name or numerical). Warning: See Warnings in \"Enchantment Id Remaps\" and \"Enchantment Numeric Id Remaps\"")
    @Config.Name("Registry Remapping")
    @Order(0)
    public RegistryRemapConfig registryRemap = new RegistryRemapConfig();

    @Config.Comment({
            "!Disables itself after a one time use!",
            "",
            "If enabled, during startup this mod will infer info about all registered enchantments and print them out in /config/enchantmentcontrol/inferred-inactive/.",
            "The created json files can be used as blueprints from which to work off of.",
            "To do so, copy everything to /config/enchantmentcontrol/enchantments/, then delete every file + line in file that should stay default/untouched.",
            "DEBUG: These can also be used to check if the changes you apply to the enchantments are actually applied, which would reflect in the inferred files (except \"types\")",
            "WARNING: All files in /inferred-inactive/ will be overwritten every time you start the game with this option enabled"
    })
    @Config.Name("Print Inferred Enchantment Infos")
    @Config.RequiresMcRestart
    @Order(1)
    public boolean printInferred = true;

    @Config.Comment({
            "Advanced",
            "",
            "When inferring cfg jsons from existing enchants, enabling this will also infer info that is usually not interesting or otherwise problematic to modify.",
            "This will additionally give info for",
            " - type - the rigid base type (EnumEnchantmentType) to check if the enchant can go on an item. Modifying this in tandem with the config lists isn't advised",
            " - slots - rarely used system in what slot an enchant has to be in to be used",
            " - minLvl - basically always 1",
            " - doublePrice - to modify librarian price doubling independent of treasure property",
            " - hideOnItem / hideOnBook - to hide the enchantment in the tooltip of items / enchanted books (it still works)",
            " - enchantability - to modify at which lvl which enchant is available on enchanting table and connected systems",
            " - isAllowedOnBooks - a vanilla property, only used specifically when enchanting books with lvls, where those disallowed will never be rolled",
            "Every option that is not existing in a json will keep the enchantment unmodified there, so reduction is advised."
    })
    @Config.Name("Print Inferred Expanded")
    @Order(2)
    public boolean printInferredExpanded = false;

    @Config.Comment({
            "!Disables itself after a one time use!",
            "",
            "If enabled, during startup this mod will check all present incompatibilities between enchantments and print them out into the \"Incompatible Enchantment Groups\" config.",
            "Config will look correct after restart.",
            "This is done because this mod fully overwrites enchantment incompatibility, so this step should be re-done every time a new mod with enchantments is added to a modpack, to keep its inherent incompats.",
            "",
            "WARNING: this will overwrite your current \"Incompatible Groups\" setup on restart!"
    })
    @Config.Name("Print Default Incompatibilities")
    @Config.RequiresMcRestart
    @Order(3)
    public boolean printIncompats = true;

    @Config.Comment({
            "!Disables itself after a one time use!",
            "",
            "If enabled, during startup this mod will check what items every enchant allows using their type and print the result out into the two \"Item Types\" configs.",
            "Config will look correct after restart.",
            "This mod overrides the default type system, so removing an enchant from the \"Item Types\" lists will actually disallow it, except if there is allowed custom overriding code interfering.",
            "Note: this system tries to be intelligent and helpful and infers a bit more info than it needs to (example: anvil section could be empty as that's all fully custom behavior, so removing these entries wont do anything).",
            "It is not able to find and translate every single modded behavior, and might even mistranslate rare modded application rules.",
            "So if you want full control (\"Allow Modded Enchantment Behaviors ..\" = false) you will have to figure out those rules and translate them to custom item types yourself.",
            "This step should be re-done every time a new mod with enchantments is added to a modpack, to keep its inherent types.",
            "",
            "WARNING: enabling this will overwrite your current \"Item Types\" setup on restart!"
    })
    @Config.Name("Print Default Item Types")
    @Config.RequiresMcRestart
    @Order(4)
    public boolean printTypes = true;

    @Config.Comment({
            "If enabled, imports the per-enchantment settings of Enchantments Control (enchcontrol) from /config/enchcontrol/enchantments.json during startup.",
            "Only settings that actually differ from the unmodified enchantment are imported, into /config/enchantmentcontrol/enchantments/modid/enchid.json.",
            "Enchantments that already have a json there are skipped.",
            "Imported: rarity, treasure, curse, allowed_on_books, min_lvl, max_lvl, double_price, type, equipment_slots, and min/max_ench_eval if custom_evaluations is true.",
            "Incompatibilities get added to \"Incompatible Groups\" (merged into the inferred ones if \"Print Default Incompatibilities\" runs in the same startup).",
            "Disabled enchantments (enabled=false) get added to \"Registered Enchantment Blacklist\", so they're fully unregistered from the next startup on.",
            "Descriptions get added to descriptions.txt for enchantments that don't have one there yet.",
            "Item lists get translated into \"Custom Item Types\" + \"Anvil.Item Types\" (merged into the inferred ones if \"Print Default Item Types\" runs in the same startup).",
            "Afterwards the original is backed up as enchantments.json.imported (numbered if that exists) and replaced with an empty list [], so it's only imported once",
            "and Enchantments Control (if still installed) doesn't apply it on top of this mod's jsons. Its config.json stays untouched.",
            "To re-import, restore the backup and delete the affected jsons in /enchantments/."
    })
    @Config.Name("Import Enchantments Control Config")
    @Config.RequiresMcRestart
    @Order(5)
    public boolean importEnchantmentsControl = true;

    @Config.Comment({
            "Property jsons for enchantments found in /config/enchantmentcontrol/enchantments/... that are unknown in game will be created and filled with the given properties.",
            "Unset rarity defaults to COMMON, type to ALL and slots to all slots. Everything else uses the vanilla Enchantment defaults.",
            "Translation key for the name is enchantment.modid.enchid, which can be set via names.txt or a resource pack."
    })
    @Config.Name("Should create unknown Enchantments")
    @Config.RequiresMcRestart
    @Order(6)
    public boolean shouldCreateEnchantments = false;

    @MixinConfig(name = Tags.MODID)
    public static class RegistryRemapConfig {
        @Config.Comment("Enable if you want to remap enchantment ids (numerical or name). Warning: See Warnings in \"Enchantment Id Remaps\" and \"Enchantment Numeric Id Remaps\"")
        @Config.Name("(MixinToggle) Enable Registry Remapping")
        @Config.RequiresMcRestart
        @MixinConfig.MixinToggle(mixinJson = "mixins.enchantmentcontrol.vanilla.registryremap.json", defaultValue = false)
        @Order(0)
        public boolean enableRegistryRemap = false;

        @Config.Comment({
                "If you really dont like one mods enchantment id (modid:enchid), you can add it here with a second entry of what you want to call it instead (modid:enchid). ",
                "WARNING: this will cause permanent id remapping issues for old worlds! Only do this for new worlds or before you release a modpack, if you really need to!",
                "Pattern: S:\"modid:oldenchid\"=modid:newenchid",
                "Requires Mixin Toggle \"Enable Registry Remapping\""
        })
        @Config.Name("Enchantment Id Remaps")
        @Config.RequiresMcRestart
        @Order(1)
        public Map<String, String> idRemaps = new LinkedHashMap<>();

        @Config.Comment({
                "Assign custom numeric ids to enchantments.",
                "This can be useful for custom villager trades or enchanted loot in structures, where the enchantments are stored as numerical ids.",
                "WARNING: Changing enchantment ids will cause id remapping issues for exactly such content. Use this cautiously.",
                "Pattern: I:\"modid:enchid\"=id",
                "Requires Mixin Toggle \"Enable Registry Remapping\""
        })
        @Config.Name("Enchantment Numeric Id Remaps")
        @Config.RequiresMcRestart
        @Order(2)
        public Map<String, Integer> customNumericIds = new LinkedHashMap<>();
    }
}
