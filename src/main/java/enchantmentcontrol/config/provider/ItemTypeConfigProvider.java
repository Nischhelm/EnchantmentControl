package enchantmentcontrol.config.provider;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import enchantmentcontrol.EnchantmentControl;
import enchantmentcontrol.config.ECConfig;
import enchantmentcontrol.util.matchers.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

public class ItemTypeConfigProvider {
    private record State(Map<String, ItemTypeMatcher> matchers,
                         Map<Enchantment, List<ItemTypeMatcher>> general,
                         Map<Enchantment, List<ItemTypeMatcher>> anvil,
                         Set<Item> blacklistedItems,
                         Set<Enchantment> blacklistedEnchantments,
                         Set<Enchantment> blacklistedEnchantmentsAnvil) {}

    private static volatile State state = new State(Map.of(), Map.of(), Map.of(), Set.of(), Set.of(), Set.of());

    // ---------------- INIT ----------------

    public static void reload() {
        Map<String, ItemTypeMatcher> matchers = DefaultItemTypes.create();

        UnmodifiableConfig customTypes = ECConfig.ITEM_TYPES_CUSTOM.get();
        for (UnmodifiableConfig.Entry entry : customTypes.entrySet()) {
            if (!(entry.getValue() instanceof UnmodifiableConfig custom)) continue;
            String name = entry.getKey().trim();
            Object typeName = custom.get("type");
            Object values = custom.get("values");
            if (!(values instanceof Collection<?> valueList) || valueList.isEmpty()) continue;
            EnumMatcherType type;
            try {
                type = typeName == null ? EnumMatcherType.EXACT : EnumMatcherType.valueOf(typeName.toString().trim());
            } catch (IllegalArgumentException e) {
                EnchantmentControl.LOGGER.warn("Unknown matcher type {} for custom item type {}", typeName, name);
                continue;
            }
            List<String> strings = valueList.stream().map(o -> o.toString().trim()).toList();
            matchers.put(name, new ItemTypeMatcher(name, Matchers.create(type, strings)));
        }

        state = new State(matchers,
                readTypes(ECConfig.readStringListTable(ECConfig.ITEM_TYPES_GENERAL.get()), matchers),
                readTypes(ECConfig.readStringListTable(ECConfig.ITEM_TYPES_ANVIL.get()), matchers),
                readItems(ECConfig.ITEM_BLACKLIST.get()),
                readEnchantments(ECConfig.ENCH_BLACKLIST_GENERAL.get()),
                readEnchantments(ECConfig.ENCH_BLACKLIST_ANVIL.get()));
    }

    private static Map<Enchantment, List<ItemTypeMatcher>> readTypes(Map<String, List<String>> config, Map<String, ItemTypeMatcher> matchers) {
        Map<Enchantment, List<ItemTypeMatcher>> out = new IdentityHashMap<>();
        for (Map.Entry<String, List<String>> entry : config.entrySet()) {
            String typeName = entry.getKey().trim();
            boolean inverted = typeName.startsWith("!");
            if (inverted) typeName = typeName.substring(1);
            typeName = DefaultItemTypes.RENAMES.getOrDefault(typeName, typeName);

            ItemTypeMatcher matcher = matchers.get(typeName);
            if (matcher == null) {
                EnchantmentControl.LOGGER.warn("Could not find item type {}", typeName);
                continue;
            }
            if (inverted) matcher = new ItemTypeMatcher("!" + typeName, Matchers.inverted(matcher));

            for (String id : entry.getValue()) {
                if (id.isEmpty()) continue;
                Enchantment ench = getEnchantment(id);
                if (ench == null) {
                    EnchantmentControl.LOGGER.warn("Could not find enchantment {} listed for item type {}", id, typeName);
                    continue;
                }
                out.computeIfAbsent(ench, k -> new ArrayList<>()).add(matcher);
            }
        }
        return out;
    }

    private static Set<Item> readItems(List<? extends String> ids) {
        Set<Item> out = new HashSet<>();
        for (String id : ids) {
            ResourceLocation rl = ResourceLocation.tryParse(id.trim());
            if (rl != null && ForgeRegistries.ITEMS.containsKey(rl)) out.add(ForgeRegistries.ITEMS.getValue(rl));
        }
        return out;
    }

    private static Set<Enchantment> readEnchantments(List<? extends String> ids) {
        Set<Enchantment> out = new HashSet<>();
        for (String id : ids) {
            Enchantment ench = getEnchantment(id.trim());
            if (ench != null) out.add(ench);
        }
        return out;
    }

    private static Enchantment getEnchantment(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        return rl != null && ForgeRegistries.ENCHANTMENTS.containsKey(rl) ? ForgeRegistries.ENCHANTMENTS.getValue(rl) : null;
    }

    /** Item type by name as defined in the config, null if there is none */
    public static ItemTypeMatcher getMatcher(String name) {
        return state.matchers.get(DefaultItemTypes.RENAMES.getOrDefault(name, name));
    }

    /** Names of the item types listed for the enchantment, inverted ones with "!" */
    public static List<String> getTypeNames(Enchantment ench, boolean forAnvil) {
        List<ItemTypeMatcher> matchers = (forAnvil ? state.anvil : state.general).get(ench);
        return matchers == null ? List.of() : matchers.stream().map(ItemTypeMatcher::getName).toList();
    }

    // ---------------- RUNTIME ----------------

    /** Whether the enchantment's own applicability rules decide (where it has some) */
    public static boolean shouldYieldToModdedBehavior(Enchantment ench, boolean forAnvil) {
        boolean allowed = forAnvil ? ECConfig.ANVIL_ALLOW_MODDED.get() : ECConfig.GENERAL_ALLOW_MODDED.get();
        boolean blacklisted = (forAnvil ? state.blacklistedEnchantmentsAnvil : state.blacklistedEnchantments).contains(ench);
        return allowed != blacklisted;
    }

    /** Whether the item's own applicability rules are asked by category item types */
    public static boolean shouldYieldToModdedBehavior(Item item) {
        return ECConfig.ALLOW_MODDED_ITEMS.get() != state.blacklistedItems.contains(item);
    }

    /** Only checks the allowing types, inverted ones are handled by isDenied */
    public static boolean canItemApply(Enchantment ench, ItemStack stack, boolean forAnvil) {
        return anyMatches(ench, stack, forAnvil ? state.anvil : state.general, false);
    }

    /**
     * Inverted types are hard denies, they apply even if modded behavior is allowed for this enchantment.
     * General inverted types also apply to the anvil, but matching anvil types re-allow there.
     */
    public static boolean isDenied(Enchantment ench, ItemStack stack, boolean forAnvil) {
        boolean anvilEnabled = forAnvil && ECConfig.ANVIL_ENABLED.get();
        if (anvilEnabled && anyMatches(ench, stack, state.anvil, true)) return true;
        if (!ECConfig.GENERAL_ENABLED.get() || !anyMatches(ench, stack, state.general, true)) return false;
        return !anvilEnabled || !canItemApply(ench, stack, true);
    }

    private static boolean anyMatches(Enchantment ench, ItemStack stack, Map<Enchantment, List<ItemTypeMatcher>> types, boolean inverted) {
        List<ItemTypeMatcher> matchers = types.get(ench);
        if (matchers == null) return false;
        ItemTypeContext ctx = new ItemTypeContext(ench, stack);
        for (ItemTypeMatcher matcher : matchers) {
            if (matcher.isInverted() != inverted) continue;
            // inverted matchers don't match the items their inner matcher matches, those are the denied ones
            if (matcher.matches(ctx) != inverted) return true;
        }
        return false;
    }

    // ---------------- FIRST SETUP ----------------

    /** Infers the item types of all enchantments from their current behavior and writes them into the config */
    public static void printDefaultItemTypes() {
        Map<String, ItemTypeMatcher> matchers = DefaultItemTypes.create();
        Map<String, Set<Enchantment>> byName = new LinkedHashMap<>();
        Map<String, Set<Enchantment>> byNameAnvil = new LinkedHashMap<>();
        Map<Enchantment, Set<String>> byEnch = new IdentityHashMap<>();
        Map<Enchantment, Set<String>> byEnchAnvil = new IdentityHashMap<>();
        matchers.keySet().forEach(name -> byName.put(name, new LinkedHashSet<>()));

        for (Enchantment ench : ForgeRegistries.ENCHANTMENTS) {
            String name = DefaultItemTypes.nameOf(ench.category);
            if (!matchers.containsKey(name)) continue;
            byName.get(name).add(ench);
            byEnch.computeIfAbsent(ench, k -> new HashSet<>()).add(name);
        }

        // enchantments can allow more than their category, so typical items of each type are offered to them
        for (ItemTypeMatcher matcher : matchers.values()) {
            ItemStack fakeStack = matcher.getFakeStack();
            if (fakeStack == null) continue;
            Set<Enchantment> matching = byName.get(matcher.getName());
            for (Enchantment ench : ForgeRegistries.ENCHANTMENTS) {
                if (matching.contains(ench)) continue;
                if (ench.canApplyAtEnchantingTable(fakeStack)) {
                    matching.add(ench);
                    byEnch.computeIfAbsent(ench, k -> new HashSet<>()).add(matcher.getName());
                } else if (ench.canEnchant(fakeStack)) {
                    byNameAnvil.computeIfAbsent(matcher.getName(), k -> new LinkedHashSet<>()).add(ench);
                    byEnchAnvil.computeIfAbsent(ench, k -> new HashSet<>()).add(matcher.getName());
                }
            }
        }

        simplify(byName, byEnch);
        simplify(byNameAnvil, byEnchAnvil);

        ECConfig.ITEM_TYPES_GENERAL.set(ECConfig.writeStringListTable(toIds(byName)));
        ECConfig.ITEM_TYPES_ANVIL.set(ECConfig.writeStringListTable(toIds(byNameAnvil)));
    }

    /**
     * Lists all enchantments and items that override the applicability checks in the blacklists and turns those into whitelists,
     * so nothing uses its own rules unless added back. For full control over item types
     */
    public static void printBlacklists() {
        String canEnchantName = ObfuscationReflectionHelper.findMethod(Enchantment.class, "m_6081_", ItemStack.class).getName();
        List<String> enchantments = new ArrayList<>();
        List<String> enchantmentsAnvil = new ArrayList<>();
        for (Enchantment ench : ForgeRegistries.ENCHANTMENTS) {
            String id = String.valueOf(ForgeRegistries.ENCHANTMENTS.getKey(ench));
            if (isOverridden(ench.getClass(), Enchantment.class, "canApplyAtEnchantingTable", ItemStack.class)) enchantments.add(id);
            if (isOverridden(ench.getClass(), Enchantment.class, canEnchantName, ItemStack.class)) enchantmentsAnvil.add(id);
        }
        List<String> items = new ArrayList<>();
        for (Item item : ForgeRegistries.ITEMS)
            if (isOverridden(item.getClass(), Item.class, "canApplyAtEnchantingTable", ItemStack.class, Enchantment.class)) items.add(String.valueOf(ForgeRegistries.ITEMS.getKey(item)));

        Collections.sort(enchantments);
        Collections.sort(enchantmentsAnvil);
        Collections.sort(items);
        ECConfig.ENCH_BLACKLIST_GENERAL.set(enchantments);
        ECConfig.GENERAL_ALLOW_MODDED.set(false);
        ECConfig.ENCH_BLACKLIST_ANVIL.set(enchantmentsAnvil);
        ECConfig.ANVIL_ALLOW_MODDED.set(false);
        ECConfig.ITEM_BLACKLIST.set(items);
        ECConfig.ALLOW_MODDED_ITEMS.set(false);
    }

    /** Whether the class (or a superclass below baseClass) declares the method itself */
    private static boolean isOverridden(Class<?> clazz, Class<?> baseClass, String name, Class<?>... params) {
        for (Class<?> c = clazz; c != null && c != baseClass; c = c.getSuperclass()) {
            try {
                c.getDeclaredMethod(name, params);
                return true;
            } catch (NoSuchMethodException ignored) {}
        }
        return false;
    }

    private static Map<String, List<String>> toIds(Map<String, Set<Enchantment>> byName) {
        Map<String, List<String>> out = new LinkedHashMap<>();
        byName.forEach((name, enchs) -> {
            List<String> ids = new ArrayList<>();
            for (Enchantment ench : enchs) ids.add(String.valueOf(ForgeRegistries.ENCHANTMENTS.getKey(ench)));
            Collections.sort(ids);
            out.put(name, ids);
        });
        return out;
    }

    private static void simplify(Map<String, Set<Enchantment>> byName, Map<Enchantment, Set<String>> byEnch) {
        for (Map.Entry<Enchantment, Set<String>> entry : byEnch.entrySet()) {
            Enchantment ench = entry.getKey();
            Set<String> types = entry.getValue();
            // all armor pieces -> ARMOR
            if (types.containsAll(List.of("ARMOR_HEAD", "ARMOR_CHEST", "ARMOR_LEGS", "ARMOR_FEET"))) {
                for (String piece : List.of("ARMOR_HEAD", "ARMOR_CHEST", "ARMOR_LEGS", "ARMOR_FEET")) byName.get(piece).remove(ench);
                byName.computeIfAbsent("ARMOR", k -> new LinkedHashSet<>()).add(ench);
            }
            // TOOL covers all digging tools
            if (types.contains("TOOL"))
                for (String tool : List.of("AXE", "PICKAXE", "SHOVEL", "HOE")) byName.getOrDefault(tool, new HashSet<>()).remove(ench);
            // pickaxe and shovel -> TOOL
            else if (types.contains("PICKAXE") && types.contains("SHOVEL")) {
                byName.get("PICKAXE").remove(ench);
                byName.get("SHOVEL").remove(ench);
                byName.computeIfAbsent("TOOL", k -> new LinkedHashSet<>()).add(ench);
            }
            // catch-all types make the others redundant
            for (String catchAll : List.of("ANY", "VANISHABLE", "BREAKABLE", "WEARABLE")) {
                if (!types.contains(catchAll)) continue;
                byName.forEach((name, enchs) -> {
                    if (!name.equals(catchAll)) enchs.remove(ench);
                });
                break;
            }
        }
    }
}
