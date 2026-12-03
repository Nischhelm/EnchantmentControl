package enchantmentcontrol.util.matchers.itemtypes;

import enchantmentcontrol.config.provider.ItemTypeConfigProvider;
import enchantmentcontrol.util.matchers.context.ItemTypeContext;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class EnumEnchantmentTypeMatcher extends ItemTypeMatcher {
    private final EnumEnchantmentType type;

    public EnumEnchantmentTypeMatcher(String name, EnumEnchantmentType type, Item item) {
        super(name, null, item == null ? null : new ItemStack(item));
        this.type = type;
    }

    @Override
    public boolean matches(ItemTypeContext context) {
        Enchantment ench = context.getEnchantment();
        Item item = context.getItem();

        // This tries to catch all items that pretend to be normal MC items without inheriting from them
        // which then try to get the correct enchantments by overriding item.canApplyAtEnchantingTable(enchantment) using
        // enchantment.type == myPretended_vanillaEnumEnchantment_type

        // The main issue why we cant use the normal system is that vanilla only allows one type per enchant
        if (ItemTypeConfigProvider.shouldYieldToModdedBehavior(item)) {
            // client and server thread can both get here in singleplayer
            synchronized (ench) {
                EnumEnchantmentType tmpType = ench.type;
                ench.type = this.type;
                try {
                    return item.canApplyAtEnchantingTable(context.getStack(), ench);
                } finally {
                    ench.type = tmpType;
                }
            }
        } else return type.canEnchantItem(item);
    }
}
