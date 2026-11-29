package enchantmentcontrol.util.matchers;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.ForgeRegistries;

public class ItemTypeContext {
    private final Enchantment enchantment;
    private final ItemStack stack;
    private ResourceLocation location;

    public ItemTypeContext(Enchantment enchantment, ItemStack stack) {
        this.enchantment = enchantment;
        this.stack = stack;
    }

    public Enchantment getEnchantment() {
        return enchantment;
    }

    public ItemStack getStack() {
        return stack;
    }

    public Item getItem() {
        return stack.getItem();
    }

    public ResourceLocation getLocation() {
        if (location == null) location = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return location;
    }
}
