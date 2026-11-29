package enchantmentcontrol.util.matchers;

import enchantmentcontrol.config.provider.ItemTypeConfigProvider;
import enchantmentcontrol.util.mixinwrapper.IEnchantmentPropertySetter;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

import javax.annotation.Nullable;

/** Matches the items of an EnchantmentCategory */
public class EnchantmentCategoryMatcher extends ItemTypeMatcher {
    private final EnchantmentCategory category;

    public EnchantmentCategoryMatcher(String name, EnchantmentCategory category, @Nullable Item fakeItem) {
        super(name, null, fakeItem == null ? null : new ItemStack(fakeItem));
        this.category = category;
    }

    @Override
    public boolean matches(ItemTypeContext context) {
        Item item = context.getItem();
        if (context.getEnchantment() == null || !ItemTypeConfigProvider.shouldYieldToModdedBehavior(item)) return category.canEnchant(item);

        // Items can pretend to be of a category without extending its classes, by overriding canApplyAtEnchantingTable and checking enchantment.category.
        // Vanilla only allows one category per enchantment, so the enchantment temporarily gets this category to ask the item
        Enchantment ench = context.getEnchantment();
        synchronized (ench) {
            EnchantmentCategory original = ench.category;
            ((IEnchantmentPropertySetter) ench).ec$setCategory(this.category);
            try {
                return item.canApplyAtEnchantingTable(context.getStack(), ench);
            } finally {
                ((IEnchantmentPropertySetter) ench).ec$setCategory(original);
            }
        }
    }

    @Override
    public boolean isInverted() {
        return false;
    }
}
