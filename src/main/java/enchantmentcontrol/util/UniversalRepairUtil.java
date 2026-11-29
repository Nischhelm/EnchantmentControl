package enchantmentcontrol.util;

import enchantmentcontrol.EnchantmentControl;
import enchantmentcontrol.config.ECConfig;
import enchantmentcontrol.config.provider.ItemTypeConfigProvider;
import enchantmentcontrol.util.matchers.ItemTypeContext;
import enchantmentcontrol.util.matchers.ItemTypeMatcher;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Config parsing and checks for the universal repair item, see AnvilMenuMixin_UniversalRepair */
public class UniversalRepairUtil {
    private record State(Item repairItem, Set<Item> blacklistedItems, List<ItemTypeMatcher> blacklistedTypes) {}

    private static volatile State state = null;

    public static void reload() {
        state = null;
    }

    // lazy, as item types are only available once loading is complete
    private static State getState() {
        State current = state;
        if (current != null) return current;

        String name = ECConfig.UNIVERSAL_REPAIR_ITEM.get().trim();
        ResourceLocation id = ResourceLocation.tryParse(name);
        Item repairItem = id != null && ForgeRegistries.ITEMS.containsKey(id) ? ForgeRegistries.ITEMS.getValue(id) : null;
        if (repairItem == null) EnchantmentControl.LOGGER.warn("Could not find universal repair item {}", name);

        Set<Item> items = new HashSet<>();
        List<ItemTypeMatcher> types = new ArrayList<>();
        for (String entry : ECConfig.UNIVERSAL_REPAIR_BLACKLIST.get()) {
            entry = entry.trim();
            if (entry.isEmpty()) continue;
            if (entry.contains(":")) {
                ResourceLocation itemId = ResourceLocation.tryParse(entry);
                if (itemId == null || !ForgeRegistries.ITEMS.containsKey(itemId)) EnchantmentControl.LOGGER.warn("Could not find item {} in universal repair blacklist", entry);
                else items.add(ForgeRegistries.ITEMS.getValue(itemId));
            } else {
                ItemTypeMatcher matcher = ItemTypeConfigProvider.getMatcher(entry);
                if (matcher == null) EnchantmentControl.LOGGER.warn("Could not find item type {} in universal repair blacklist", entry);
                else types.add(matcher);
            }
        }
        current = new State(repairItem, items, types);
        state = current;
        return current;
    }

    /** @return true if the right stack is the universal repair item and can repair the left stack */
    public static boolean canRepair(ItemStack toRepair, ItemStack repairStack) {
        State current = getState();
        if (current.repairItem == null || !repairStack.is(current.repairItem)) return false;
        if (!toRepair.isRepairable()) return false;
        return !isBlacklisted(current, toRepair);
    }

    /** Durability repaired per universal repair item */
    public static int getRepairAmount(int maxDamage) {
        return Math.max(1, Mth.ceil(maxDamage * ECConfig.UNIVERSAL_REPAIR_AMOUNT.get()));
    }

    private static boolean isBlacklisted(State current, ItemStack stack) {
        if (current.blacklistedItems.contains(stack.getItem())) return true;
        if (current.blacklistedTypes.isEmpty()) return false;
        ItemTypeContext context = new ItemTypeContext(null, stack);
        for (ItemTypeMatcher matcher : current.blacklistedTypes)
            if (matcher.matches(context)) return true;
        return false;
    }
}
