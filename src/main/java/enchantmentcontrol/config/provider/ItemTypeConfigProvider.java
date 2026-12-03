package enchantmentcontrol.config.provider;

import enchantmentcontrol.EnchantmentControl;
import enchantmentcontrol.Tags;
import enchantmentcontrol.compat.CompatUtil;
import enchantmentcontrol.compat.enchcontrol.EnchantmentsControlImporter;
import enchantmentcontrol.compat.somanyenchantments.NewSMECompat;
import enchantmentcontrol.compat.somanyenchantments.OldSMECompat;
import enchantmentcontrol.config.ConfigHandler;
import enchantmentcontrol.config.folders.ItemTypeConfig;
import enchantmentcontrol.util.matchers.IMatcher;
import enchantmentcontrol.util.matchers.MatcherCreator;
import enchantmentcontrol.util.matchers.context.ItemTypeContext;
import enchantmentcontrol.util.matchers.itemtypes.DefaultItemTypes;
import enchantmentcontrol.util.matchers.itemtypes.EnumEnchantmentTypeMatcher;
import enchantmentcontrol.util.matchers.itemtypes.ItemTypeMatcher;
import enchantmentcontrol.util.matchers.matcher.ExactStringMatcher;
import enchantmentcontrol.util.matchers.matcher.InvertedMatcher;
import enchantmentcontrol.util.matchers.matcher.RegexMatcher;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

import java.util.*;

public class ItemTypeConfigProvider {
    private static final HashMap<String, ItemTypeMatcher> registeredMatchers = new LinkedHashMap<>();
    public static ItemTypeMatcher getMatcher(String name){
        return registeredMatchers.get(name);
    }

    public static void onResetConfig(){
        registeredMatchers.clear();
        itemTypes.clear();
        itemTypesAnvil.clear();
        blacklistedItems.clear();
        blacklistedEnchantments.clear();
        blacklistedEnchantmentsAnvil.clear();
        initRegisteredItemTypesFromConfig();
        initItemTypeConfig();
    }

    public static void registerCustomTypeMatcher(ItemTypeMatcher matcher){
        registeredMatchers.put(matcher.getName(), matcher);
    }

    // ---------------- INIT ----------------

    private static final Map<String, String> typeRenames = new HashMap<>();
    static {
        typeRenames.put("ALL", "ANY");
        typeRenames.put("WEAPON", "SWORD");
        typeRenames.put("DIGGER", "TOOL");
    }

    public static void initRegisteredItemTypesFromConfig(){
        // Register various default item types, mostly from vanilla EnumEnchantmentType
        for (DefaultItemTypes.Type type : DefaultItemTypes.Type.values()) {
            ItemTypeMatcher matcher = DefaultItemTypes.get(type);
            registeredMatchers.put(matcher.getName(), matcher);
        }

        // Register from further EnumEnchantmentType if mods added some
        for (EnumEnchantmentType registeredEnum : EnumEnchantmentType.values()){
            String enumName = registeredEnum.name();
            enumName = typeRenames.getOrDefault(enumName, enumName); // some vanilla names suck

            if (OldSMECompat.oldSMETypes.contains(enumName)) continue; //filter out additional enum types by old (pre 1.x) somanyenchantments
            if (registeredMatchers.containsKey(enumName)) continue; //filter out already registered ones (the renamed ones and potentially other modded ones)

            EnumEnchantmentTypeMatcher oldMatcher = new EnumEnchantmentTypeMatcher(enumName, registeredEnum, null);
            registeredMatchers.put(enumName, oldMatcher);
        }

        // Create custom types and add them to the list
        for (Map.Entry<String, ItemTypeConfig.CustomItemType> entry : ConfigHandler.itemTypes.customTypes.entrySet()) {
            if(entry.getValue().values.isEmpty()) continue;

            String name = entry.getKey().trim();
            ItemTypeMatcher matcher = new ItemTypeMatcher(name, MatcherCreator.ITEM_TYPE.createMatcher(entry.getValue().values, entry.getValue().type));

            registeredMatchers.put(name, matcher);
        }
    }

    public static void initItemTypeConfig() {
        initItemTypes(ConfigHandler.itemTypes.general.itemTypes, itemTypes);
        initItemTypes(ConfigHandler.itemTypes.anvil.itemTypes, itemTypesAnvil);

        initItemBlacklist(ConfigHandler.itemTypes.blacklist, blacklistedItems);
        initBlacklist(ConfigHandler.itemTypes.general.blacklist, blacklistedEnchantments);
        initBlacklist(ConfigHandler.itemTypes.anvil.blacklist, blacklistedEnchantmentsAnvil);
    }

    public static final Map<Enchantment, Set<ItemTypeMatcher>> itemTypes = new HashMap<>();
    public static final Map<Enchantment, Set<ItemTypeMatcher>> itemTypesAnvil = new HashMap<>();
    private static void initItemTypes(Map<String, ArrayList<String>> config, Map<Enchantment, Set<ItemTypeMatcher>> mapOut){
        for(Map.Entry<String, ArrayList<String>> entry : config.entrySet()){
            String typeName = entry.getKey().trim();
            boolean inverted = typeName.startsWith("!");
            if(inverted) typeName = typeName.substring(1);
            typeName = typeRenames.getOrDefault(typeName, typeName); // user config might have an old type name, treat internally as if it was renamed

            ItemTypeMatcher matcher = registeredMatchers.get(typeName);
            if(matcher == null){
                Tags.LOGGER.warn("Could not find given item type while reading enchants per item type {}", typeName);
                continue;
            }
            if(inverted) {
                // Wrap the matcher in InvertedMatcher
                matcher = new ItemTypeMatcher("!"+typeName, MatcherCreator.ITEM_TYPE.createInvertedMatcher(matcher));
            }

            for(String enchName : entry.getValue()){
                enchName = enchName.trim();
                if(enchName.isEmpty()) continue;
                Enchantment ench = Enchantment.getEnchantmentByLocation(enchName);
                if(ench == null){
                    Tags.LOGGER.warn("Could not find enchantment {} while reading enchants per item type {}", enchName, typeName);
                    continue;
                }
                mapOut.computeIfAbsent(ench, k -> new HashSet<>()).add(matcher);
            }
        }
    }

    private static final Set<Item> blacklistedItems = new HashSet<>();
    private static final Set<Enchantment> blacklistedEnchantments = new HashSet<>();
    private static final Set<Enchantment> blacklistedEnchantmentsAnvil = new HashSet<>();
    private static void initBlacklist(List<String> cfg, Set<Enchantment> set) {
        cfg.stream()
                .map(String::trim)
                .map(Enchantment::getEnchantmentByLocation)
                .filter(Objects::nonNull)
                .forEach(set::add);
    }
    private static void initItemBlacklist(List<String> cfg, Set<Item> set) {
        cfg.stream()
                .map(String::trim)
                .map(Item::getByNameOrId)
                .filter(Objects::nonNull)
                .forEach(set::add);
    }

    // ---------------- RUNTIME ----------------

    public static boolean shouldYieldToModdedBehavior(Enchantment enchantment, boolean forAnvil){
        //config allows modded behavior in general
        boolean isGenerallyAllowed = forAnvil ? ConfigHandler.itemTypes.anvil.allowCustomEnchantments : ConfigHandler.itemTypes.general.allowCustomEnchantments;
        //or allows for this specific enchantment
        boolean enchantIsBlacklisted = (forAnvil ? blacklistedEnchantmentsAnvil : blacklistedEnchantments).contains(enchantment);

        //blacklisted usually false so
        // allowed + not blacklisted -> only runs original code (true)
        // not allowed + not blacklisted -> skips original code (false)
        return isGenerallyAllowed != enchantIsBlacklisted; //even if this returns true we might still run canItemApply in Enchantment.canApply/At
    }

    public static boolean shouldYieldToModdedBehavior(Item item){
        // allowed + not blacklisted -> only runs original code (true)
        // not allowed + not blacklisted -> skips original code (false)
        return ConfigHandler.itemTypes.allowCustomItems != blacklistedItems.contains(item);
    }

    //Only checks the allowing types, inverted ones are handled separately by isDenied
    public static boolean canItemApply(Enchantment enchantment, ItemStack stack, boolean forAnvil){
        return anyMatches(enchantment, stack, forAnvil ? itemTypesAnvil : itemTypes, false);
    }

    //Inverted types are hard denies, they apply even if modded behavior is allowed for this enchantment
    //General inverted types also apply to the anvil, as anvil types are additional to general types
    //On the anvil, the more specific anvil section wins: anvil types can re-allow what general inverted types deny
    public static boolean isDenied(Enchantment enchantment, ItemStack stack, boolean forAnvil){
        boolean anvilEnabled = forAnvil && ConfigHandler.itemTypes.anvil.enable;
        if(anvilEnabled && anyMatches(enchantment, stack, itemTypesAnvil, true)) return true;
        if(!ConfigHandler.itemTypes.general.enable || !anyMatches(enchantment, stack, itemTypes, true)) return false;
        return !anvilEnabled || !canItemApply(enchantment, stack, true);
    }

    private static boolean anyMatches(Enchantment enchantment, ItemStack stack, Map<Enchantment, Set<ItemTypeMatcher>> types, boolean inverted){
        //Each enchantment has a set of matchers which items can try to match against
        Set<ItemTypeMatcher> matchers = types.get(enchantment);
        if(matchers == null) return false;

        Item item = stack.getItem();

        // Compute itemName lazily
        String itemName = null;

        for(ItemTypeMatcher matcher : matchers) {
            if((matcher.getMatcher() instanceof InvertedMatcher) != inverted) continue;

            // Lazy compute itemName only if needed
            if(itemName == null && needsItemName(matcher.getMatcher())) {
                ResourceLocation loc = item.getRegistryName();
                itemName = (loc != null) ? loc.toString() : "";
            }

            //inverted matchers don't match items that their inner matcher matches, so those are the denied ones
            if(matcher.matches(new ItemTypeContext(enchantment, stack, item, itemName)) != inverted) return true;
        }
        return false;
    }

    private static boolean needsItemName(IMatcher<ItemTypeContext> matcher) {
        // Check if matcher is one that uses itemName
        return matcher instanceof ExactStringMatcher ||
               matcher instanceof RegexMatcher ||
               (matcher instanceof InvertedMatcher && needsItemName(((InvertedMatcher<ItemTypeContext>) matcher).getInner()));
    }

    // ---------------- FIRST SETUP ----------------

    //This is just inference to try to match the original state during first setup
    public static void printDefaultItemTypes() {
        if(ConfigHandler.advanced.printItemTypeBlacklists)
            printDefaultBlacklist();

        if(CompatUtil.versionInRange(CompatUtil.somanyenchantments, "[1.0.0,)"))
            NewSMECompat.addNewSMECustomTypes(); //as early as possible so others can override these. its mainly for having something available for the names

        Map<String, Set<Enchantment>> byName = new LinkedHashMap<>();
        Map<String, Set<Enchantment>> byNameAnvil = new LinkedHashMap<>();
        Map<Enchantment, Set<String>> byEnchantment = new HashMap<>(); //byEnchantment view of the map only exists to make the simplification easier
        Map<Enchantment, Set<String>> byEnchantmentAnvil = new HashMap<>();

        registeredMatchers.keySet().forEach(k -> byName.put(k, new LinkedHashSet<>())); //each matcher name gets at least an empty line MATCHER =
        //but anvil config doesn't get init with all types so it stays shorter

        //Note down each enchantment's original type(s)
        for (Enchantment ench : Enchantment.REGISTRY) {
            if (ench.type == null) continue;
            String enumName = typeRenames.getOrDefault(ench.type.name(), ench.type.name());

            List<ItemTypeMatcher> matchers;
            if(registeredMatchers.containsKey(enumName)) // this should work for all enums except the filtered ones from old SME
                matchers = Collections.singletonList(registeredMatchers.get(enumName));
            else if(OldSMECompat.oldSMETypes.contains(ench.type.name()))
                matchers = OldSMECompat.getMatchersForEnumType(ench.type);
            else // This should never happen
                matchers = Collections.emptyList();

            matchers.forEach(matcher -> {
                if(matcher.getName().equals("NONE")) return; // If other mods use NONE enum
                byName.computeIfAbsent(matcher.getName(), k -> new HashSet<>()).add(ench);
                byEnchantment.computeIfAbsent(ench, k -> new HashSet<>()).add(matcher.getName());
            });
        }

        //Try to be smart, at least a little bit
        // Inferring applicability by offering a fakeStack to customItem.canApply-AtEnchantingTable(fakeStack)
        for (Map.Entry<String, ItemTypeMatcher> entry : registeredMatchers.entrySet()) {
            ItemStack fakeStack = entry.getValue().getFakeStack();
            if (fakeStack == null) continue; //the following only infers types using fake stacks

            Set<Enchantment> matchingEnchants = byName.get(entry.getKey());

            for (Enchantment ench : Enchantment.REGISTRY) {
                if (matchingEnchants.contains(ench)) continue; //already included by the original type check
                if (ench.canApplyAtEnchantingTable(fakeStack)) {
                    matchingEnchants.add(ench);
                    byEnchantment.computeIfAbsent(ench, k -> new HashSet<>()).add(entry.getKey());
                } else if (ench.canApply(fakeStack)) {
                    byNameAnvil.computeIfAbsent(entry.getKey(), k -> new LinkedHashSet<>()).add(ench);
                    byEnchantmentAnvil.computeIfAbsent(ench, k -> new HashSet<>()).add(entry.getKey());
                }
            }
        }
        if(CompatUtil.versionInRange(CompatUtil.somanyenchantments, "[1.0.0,)"))
            NewSMECompat.addNewSMETypes(byName, byEnchantment, byNameAnvil, byEnchantmentAnvil);

        simplify(byName, byEnchantment);
        simplify(byNameAnvil, byEnchantmentAnvil);

        //Write that down
        ConfigHandler.itemTypes.general.itemTypes = mapToConfigMap(byName);
        ConfigHandler.itemTypes.anvil.itemTypes = mapToConfigMap(byNameAnvil);
        EnchantmentsControlImporter.mergeAnvilTypes(ConfigHandler.itemTypes.anvil.itemTypes); //imported item lists, if any

        //Reset print toggle
        ConfigHandler.dev.printTypes = false;

        EnchantmentControl.configNeedsSaving = true;
    }

    private static Map<String, ArrayList<String>> mapToConfigMap(Map<String, Set<Enchantment>> byName){
        Map<String, ArrayList<String>> out = new LinkedHashMap<>();
        byName.forEach((matcherName, enchs) -> {
            ArrayList<String> list = new ArrayList<>();
            enchs.stream()
                    .map(Enchantment::getRegistryName)
                    .filter(Objects::nonNull)
                    .map(ResourceLocation::toString)
                    .forEach(list::add);
            Collections.sort(list);
            out.put(matcherName, list);
        });
        return out;
    }

    private static void simplify(Map<String, Set<Enchantment>> byName, Map<Enchantment, Set<String>> byEnch) {
        for(Map.Entry<Enchantment, Set<String>> entry : byEnch.entrySet()){
            //All ARMOR types -> only ARMOR
            if(entry.getValue().contains("ARMOR_HEAD") && entry.getValue().contains("ARMOR_CHEST") && entry.getValue().contains("ARMOR_LEGS") &&  entry.getValue().contains("ARMOR_FEET")){
                byName.get("ARMOR_HEAD").remove(entry.getKey());
                byName.get("ARMOR_CHEST").remove(entry.getKey());
                byName.get("ARMOR_LEGS").remove(entry.getKey());
                byName.get("ARMOR_FEET").remove(entry.getKey());
                byName.computeIfAbsent("ARMOR", k -> new HashSet<>()).add(entry.getKey());
            }
            //Both PICKAXE and SHOVEL -> only TOOL
            boolean isTool = entry.getValue().contains("TOOL");
            if(entry.getValue().contains("PICKAXE") && entry.getValue().contains("SHOVEL")){
                byName.computeIfAbsent("TOOL", k -> new HashSet<>()).add(entry.getKey());
                isTool = true;
            }
            //TOOL covers AXE, PICKAXE and SHOVEL
            if(isTool)
                for(String tool : Arrays.asList("AXE", "PICKAXE", "SHOVEL"))
                    if(byName.containsKey(tool)) byName.get(tool).remove(entry.getKey());
            //DIGGER is TOOL
//            if(entry.getValue().contains("DIGGER")){
//                byName.get("DIGGER").remove(entry.getKey());
//                byName.computeIfAbsent("TOOL", k -> new HashSet<>()).add(entry.getKey());
//            }
//            //WEAPON is SWORD
//            if(entry.getValue().contains("WEAPON")) {
//                byName.get("WEAPON").remove(entry.getKey());
//                byName.computeIfAbsent("SWORD", k -> new HashSet<>()).add(entry.getKey());
//            }
            //Both BATTLEAXE and WEAPON -> only WEAPON
            if(entry.getValue().contains("BATTLEAXE") && entry.getValue().contains("WEAPON")){
                byName.get("BATTLEAXE").remove(entry.getKey());
            }
            //Only use ANY as catchall
            if(entry.getValue().contains("ANY")) removeFromAllExcept(byName, entry.getKey(), "ANY");
            else if(entry.getValue().contains("ANY_TYPE") || entry.getValue().contains("ALL") || entry.getValue().contains("ALL_TYPES") || entry.getValue().contains("ALL_ITEMS")){
                //ALL is vanilla, ALL_TYPES and ALL_ITEMS is new SME
                removeFromAllExcept(byName, entry.getKey(), "ANY");
                byName.computeIfAbsent("ANY", k -> new HashSet<>()).add(entry.getKey());
            }
            //Vanilla:
            else if(entry.getValue().contains("BREAKABLE")) removeFromAllExcept(byName, entry.getKey(), "BREAKABLE");
            else if(entry.getValue().contains("WEARABLE")) removeFromAllExcept(byName, entry.getKey(), "WEARABLE");
        }

        //Remove enums that shouldn't be used for inference at all
//        byName.remove("WEAPON");
//        byName.remove("DIGGER");
        byName.remove("ANY_TYPE");
//        byName.remove("ALL");
        byName.remove("ALL_TYPES");
        byName.remove("ALL_ITEMS");
    }

    private static void removeFromAllExcept(Map<String, Set<Enchantment>> validMatchers, Enchantment enchantment, String matcherName){
        validMatchers.forEach((k,v) -> {
            if(k.equals(matcherName)) return;
            v.remove(enchantment);
        });
    }

    private static void printDefaultBlacklist() {
        List<String> itemBlacklist = new ArrayList<>();
        List<String> blacklist = new ArrayList<>();
        List<String> blacklistAnvil = new ArrayList<>();

        // runtime name of canApply, srg in prod
        String canApplyName = ObfuscationReflectionHelper.findMethod(Enchantment.class, "func_92089_a", boolean.class, ItemStack.class).getName();

        for(Enchantment enchantment : Enchantment.REGISTRY){
            ResourceLocation loc = enchantment.getRegistryName();
            if(loc == null) continue;

            if(isOverridden(enchantment.getClass(), Enchantment.class, "canApplyAtEnchantingTable", ItemStack.class)) blacklist.add(loc.toString());
            if(isOverridden(enchantment.getClass(), Enchantment.class, canApplyName, ItemStack.class)) blacklistAnvil.add(loc.toString());
        }

        for(Item item : Item.REGISTRY){
            ResourceLocation loc = item.getRegistryName();
            if(loc == null) continue;

            if(isOverridden(item.getClass(), Item.class, "canApplyAtEnchantingTable", ItemStack.class, Enchantment.class)) itemBlacklist.add(loc.toString());
        }

        ConfigHandler.itemTypes.general.blacklist = blacklist;
        ConfigHandler.itemTypes.general.allowCustomEnchantments = false;

        ConfigHandler.itemTypes.anvil.blacklist = blacklistAnvil;
        ConfigHandler.itemTypes.anvil.allowCustomEnchantments = false;

        ConfigHandler.itemTypes.blacklist = itemBlacklist;
        ConfigHandler.itemTypes.allowCustomItems = false;
    }

    private static boolean isOverridden(Class<?> clazz, Class<?> baseClass, String methodName, Class<?>... params) {
        try {
            return clazz.getMethod(methodName, params).getDeclaringClass() != baseClass;
        } catch (Exception e) {
            return false;
        }
    }
}

