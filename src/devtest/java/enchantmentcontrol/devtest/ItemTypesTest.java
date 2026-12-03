package enchantmentcontrol.devtest;

import enchantmentcontrol.config.ConfigHandler;
import enchantmentcontrol.config.folders.ItemTypeConfig;
import enchantmentcontrol.config.provider.ItemTypeConfigProvider;
import enchantmentcontrol.util.matchers.EnumMatcherType;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.FMLCommonHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Prints canApply (anvil) and canApplyAtEnchantingTable for every test enchantment x item in a range of item type configs,
 * and compares that table to the expected one.
 */
public class ItemTypesTest {
    private static final String[] ENCHANTMENTS = {
            "minecraft:knockback", "minecraft:sharpness", "minecraft:efficiency", "minecraft:unbreaking",
            "ectest:table_only_diamond_sword", "ectest:table_pickaxe_or_super", "ectest:table_calls_canapply_pickaxe", "ectest:canapply_calls_table_or_stick"
    };
    private static final String[] CUSTOM = Arrays.copyOfRange(ENCHANTMENTS, 4, ENCHANTMENTS.length);

    private static final Map<String, Consumer<ItemTypeConfig>> SCENARIOS = new LinkedHashMap<>();
    static {
        // Every scenario starts from: all sections enabled, all modded behaviors allowed, no blacklists, General: SWORD = all test enchantments, Anvil: nothing
        scenario("baseline", c -> {});
        scenario("item types section disabled", c -> c.enable = false);
        scenario("general section disabled", c -> c.general.enable = false);
        scenario("anvil section disabled", c -> c.anvil.enable = false);
        scenario("general: SWORD + TOOL", c -> c.general.itemTypes.put("TOOL", all()));
        scenario("general: ANY", c -> { c.general.itemTypes.clear(); c.general.itemTypes.put("ANY", all()); });
        scenario("general: nothing", c -> c.general.itemTypes.clear());
        scenario("general: per enchantment", c -> {
            c.general.itemTypes.clear();
            c.general.itemTypes.put("SWORD", list("minecraft:knockback", "minecraft:sharpness"));
            c.general.itemTypes.put("TOOL", list("minecraft:efficiency"));
            c.general.itemTypes.put("BREAKABLE", list("minecraft:unbreaking"));
            c.general.itemTypes.put("ANY", list(CUSTOM));
        });
        scenario("anvil: TOOL", c -> c.anvil.itemTypes.put("TOOL", all()));
        scenario("general: SWORD + !TOOL", c -> c.general.itemTypes.put("!TOOL", all()));
        scenario("general: SWORD + !TOOL, anvil: TOOL", c -> { c.general.itemTypes.put("!TOOL", all()); c.anvil.itemTypes.put("TOOL", all()); });
        scenario("general: ANY, anvil: !SWORD", c -> { c.general.itemTypes.clear(); c.general.itemTypes.put("ANY", all()); c.anvil.itemTypes.put("!SWORD", all()); });
        scenario("general: modded enchantment behaviors off", c -> c.general.allowCustomEnchantments = false);
        scenario("anvil: modded enchantment behaviors off", c -> c.anvil.allowCustomEnchantments = false);
        scenario("both: modded enchantment behaviors off", c -> { c.general.allowCustomEnchantments = false; c.anvil.allowCustomEnchantments = false; });
        scenario("general: modded behavior blacklist", c -> c.general.blacklist.addAll(list("ectest:table_only_diamond_sword", "ectest:table_pickaxe_or_super", "ectest:table_calls_canapply_pickaxe")));
        scenario("general: modded behaviors off + whitelist", c -> { c.general.allowCustomEnchantments = false; c.general.blacklist.add("ectest:table_only_diamond_sword"); });
        scenario("anvil: modded behavior blacklist", c -> c.anvil.blacklist.addAll(list("minecraft:sharpness", "ectest:table_calls_canapply_pickaxe", "ectest:canapply_calls_table_or_stick")));
        scenario("anvil: modded behaviors off + whitelist", c -> { c.anvil.allowCustomEnchantments = false; c.anvil.blacklist.add("minecraft:sharpness"); });
        scenario("anvil: modded behaviors off, general: SWORD + TOOL", c -> { c.anvil.allowCustomEnchantments = false; c.general.itemTypes.put("TOOL", all()); });
        scenario("modded item behaviors off", c -> c.allowCustomItems = false);
        scenario("modded item behavior blacklist", c -> c.blacklist.add("ectest:fake_sword"));
        scenario("custom EXACT type in general", c -> { customType(c, "STICKS", EnumMatcherType.EXACT, "minecraft:stick"); c.general.itemTypes.put("STICKS", all()); });
        scenario("custom MODID type in general", c -> { customType(c, "ECTEST", EnumMatcherType.MODID, "ectest"); c.general.itemTypes.clear(); c.general.itemTypes.put("ECTEST", all()); });
        scenario("custom CLASS type in anvil", c -> { customType(c, "ITEMTOOL", EnumMatcherType.CLASS, "net.minecraft.item.ItemTool"); c.anvil.itemTypes.put("ITEMTOOL", all()); });
        scenario("custom REGEX type in general", c -> { customType(c, "DIAMOND", EnumMatcherType.REGEX, "minecraft:diamond_.*"); c.general.itemTypes.clear(); c.general.itemTypes.put("DIAMOND", all()); });
        scenario("general: ANY + inverted custom type", c -> { customType(c, "STICKS", EnumMatcherType.EXACT, "minecraft:stick"); c.general.itemTypes.clear(); c.general.itemTypes.put("ANY", all()); c.general.itemTypes.put("!STICKS", all()); });
        scenario("general: ANY, anvil: inverted custom type", c -> { customType(c, "STICKS", EnumMatcherType.EXACT, "minecraft:stick"); c.general.itemTypes.clear(); c.general.itemTypes.put("ANY", all()); c.anvil.itemTypes.put("!STICKS", all()); });
        scenario("general: !STICKS, anvil: STICKS", c -> { customType(c, "STICKS", EnumMatcherType.EXACT, "minecraft:stick"); c.general.itemTypes.put("!STICKS", all()); c.anvil.itemTypes.put("STICKS", all()); });
    }

    public static void run() {
        List<ItemStack> items = Arrays.asList(new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_AXE), new ItemStack(Items.DIAMOND_PICKAXE),
                new ItemStack(Items.SHEARS), new ItemStack(Items.STICK), new ItemStack(TestContent.fakeSword));
        List<Enchantment> enchantments = new ArrayList<>();
        for (String id : ENCHANTMENTS) enchantments.add(Objects.requireNonNull(Enchantment.REGISTRY.getObject(new ResourceLocation(id)), id));

        ItemTypeConfig config = ConfigHandler.itemTypes;
        boolean printTypes = ConfigHandler.dev.printTypes;
        ConfigHandler.dev.printTypes = false;

        StringBuilder sb = new StringBuilder();
        sb.append("Cells: anvil (canApply) / enchanting table (canApplyAtEnchantingTable). Y = applicable, - = not, LOOP = StackOverflowError\n");
        sb.append("Enchantment classes:\n");
        for (Enchantment ench : enchantments) sb.append("  ").append(ench.getRegistryName()).append(" = ").append(ench.getClass().getName()).append("\n");

        for (Map.Entry<String, Consumer<ItemTypeConfig>> scenario : SCENARIOS.entrySet()) {
            resetConfig(config);
            scenario.getValue().accept(config);
            ItemTypeConfigProvider.onResetConfig();

            sb.append("\n").append(scenario.getKey()).append("\n");
            sb.append(String.format("  %-38s", ""));
            for (ItemStack stack : items) sb.append(String.format("%-17s", stack.getItem().getRegistryName().getPath()));
            sb.append("\n");
            for (Enchantment ench : enchantments) {
                sb.append(String.format("  %-38s", ench.getRegistryName()));
                for (ItemStack stack : items)
                    sb.append(String.format("%-17s", eval(() -> ench.canApply(stack)) + "/" + eval(() -> ench.canApplyAtEnchantingTable(stack))));
                sb.append("\n");
            }
        }

        ConfigHandler.dev.printTypes = printTypes;
        finish(sb.toString());
    }

    private static void finish(String actual) {
        Path expectedPath = Paths.get(System.getProperty("ectest.expected"));
        int exitCode = 0;
        try {
            if (Boolean.getBoolean("ectest.update")) {
                Files.write(expectedPath, actual.getBytes(StandardCharsets.UTF_8));
                System.out.println("[ECTEST] Wrote expected results to " + expectedPath);
            } else {
                String expected = Files.exists(expectedPath) ? new String(Files.readAllBytes(expectedPath), StandardCharsets.UTF_8).replace("\r\n", "\n") : "";
                if (expected.equals(actual)) {
                    System.out.println("[ECTEST] Item types: all results as expected");
                } else {
                    Path actualPath = Paths.get("ectest_itemtypes_actual.txt").toAbsolutePath();
                    Files.write(actualPath, actual.getBytes(StandardCharsets.UTF_8));
                    System.out.println("[ECTEST] Item types: results differ from expected, full results in " + actualPath + "\n" + diff(expected, actual));
                    exitCode = 1;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            exitCode = 2;
        }
        FMLCommonHandler.instance().exitJava(exitCode, false);
    }

    /** Lists differing lines together with the scenario they belong to */
    private static String diff(String expected, String actual) {
        String[] exp = expected.split("\n", -1), act = actual.split("\n", -1);
        StringBuilder sb = new StringBuilder();
        String scenario = "";
        for (int i = 0; i < Math.max(exp.length, act.length); i++) {
            String e = i < exp.length ? exp[i] : "", a = i < act.length ? act[i] : "";
            if (!a.startsWith(" ") && !a.isEmpty()) scenario = a;
            if (e.equals(a)) continue;
            sb.append("[").append(scenario).append("]\n  expected: ").append(e).append("\n  actual:   ").append(a).append("\n");
        }
        return sb.toString();
    }

    private static void resetConfig(ItemTypeConfig c) {
        c.enable = true;
        c.customTypes = new LinkedHashMap<>();
        c.allowCustomItems = true;
        c.blacklist = new ArrayList<>();
        c.general.enable = true;
        c.general.allowCustomEnchantments = true;
        c.general.blacklist = new ArrayList<>();
        c.general.itemTypes = new LinkedHashMap<>();
        c.general.itemTypes.put("SWORD", all());
        c.anvil.enable = true;
        c.anvil.allowCustomEnchantments = true;
        c.anvil.blacklist = new ArrayList<>();
        c.anvil.itemTypes = new LinkedHashMap<>();
    }

    private static void scenario(String name, Consumer<ItemTypeConfig> setup) {
        SCENARIOS.put(name, setup);
    }

    private static void customType(ItemTypeConfig c, String name, EnumMatcherType type, String... values) {
        ItemTypeConfig.CustomItemType customType = new ItemTypeConfig.CustomItemType();
        customType.type = type;
        customType.values.addAll(Arrays.asList(values));
        c.customTypes.put(name, customType);
    }

    private static ArrayList<String> all() {
        return list(ENCHANTMENTS);
    }

    private static ArrayList<String> list(String... values) {
        return new ArrayList<>(Arrays.asList(values));
    }

    private static String eval(Supplier<Boolean> check) {
        try {
            return check.get() ? "Y" : "-";
        } catch (StackOverflowError e) {
            return "LOOP";
        }
    }
}
