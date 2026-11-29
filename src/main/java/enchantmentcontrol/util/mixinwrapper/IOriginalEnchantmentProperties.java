package enchantmentcontrol.util.mixinwrapper;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/** The properties an enchantment was constructed with, before any overrides */
public interface IOriginalEnchantmentProperties {
    Enchantment.Rarity ec$getOriginalRarity();
    EnchantmentCategory ec$getOriginalCategory();
    EquipmentSlot[] ec$getOriginalSlots();
}
