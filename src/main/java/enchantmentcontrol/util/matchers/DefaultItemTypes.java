package enchantmentcontrol.util.matchers;

import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DefaultItemTypes {
    private DefaultItemTypes() {}

    /** Vanilla category names that get a nicer name as item type */
    public static final Map<String, String> RENAMES = Map.of(
            "WEAPON", "SWORD",
            "DIGGER", "TOOL"
    );

    public static String nameOf(EnchantmentCategory category) {
        return RENAMES.getOrDefault(category.name(), category.name());
    }

    public static Map<String, ItemTypeMatcher> create() {
        Map<String, ItemTypeMatcher> out = new LinkedHashMap<>();
        category(out, EnchantmentCategory.ARMOR, null);
        category(out, EnchantmentCategory.ARMOR_HEAD, Items.IRON_HELMET);
        category(out, EnchantmentCategory.ARMOR_CHEST, Items.IRON_CHESTPLATE);
        category(out, EnchantmentCategory.ARMOR_LEGS, Items.IRON_LEGGINGS);
        category(out, EnchantmentCategory.ARMOR_FEET, Items.IRON_BOOTS);
        category(out, EnchantmentCategory.WEARABLE, null);
        category(out, EnchantmentCategory.WEAPON, Items.IRON_SWORD);
        category(out, EnchantmentCategory.DIGGER, null);
        category(out, EnchantmentCategory.FISHING_ROD, Items.FISHING_ROD);
        category(out, EnchantmentCategory.TRIDENT, Items.TRIDENT);
        category(out, EnchantmentCategory.BOW, Items.BOW);
        category(out, EnchantmentCategory.CROSSBOW, Items.CROSSBOW);
        category(out, EnchantmentCategory.BREAKABLE, null);
        category(out, EnchantmentCategory.VANISHABLE, null);

        out.put("ANY", new ItemTypeMatcher("ANY", Matchers.ANY));
        out.put("NONE", new ItemTypeMatcher("NONE", Matchers.NONE));

        clazz(out, "AXE", AxeItem.class, Items.IRON_AXE);
        clazz(out, "PICKAXE", PickaxeItem.class, Items.IRON_PICKAXE);
        clazz(out, "SHOVEL", ShovelItem.class, Items.IRON_SHOVEL);
        clazz(out, "HOE", HoeItem.class, Items.IRON_HOE);
        clazz(out, "SHIELD", ShieldItem.class, Items.SHIELD);
        clazz(out, "SHEARS", ShearsItem.class, Items.SHEARS);

        // categories added by mods
        for (EnchantmentCategory category : EnchantmentCategory.values())
            out.computeIfAbsent(nameOf(category), name -> new EnchantmentCategoryMatcher(name, category, null));
        return out;
    }

    private static void category(Map<String, ItemTypeMatcher> out, EnchantmentCategory category, Item fakeItem) {
        out.put(nameOf(category), new EnchantmentCategoryMatcher(nameOf(category), category, fakeItem));
    }

    private static void clazz(Map<String, ItemTypeMatcher> out, String name, Class<? extends Item> clazz, Item fakeItem) {
        out.put(name, new ItemTypeMatcher(name, Matchers.ofClasses(List.of(clazz)), new ItemStack(fakeItem)));
    }
}
