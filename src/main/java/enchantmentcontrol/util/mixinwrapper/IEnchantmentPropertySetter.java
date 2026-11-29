package enchantmentcontrol.util.mixinwrapper;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public interface IEnchantmentPropertySetter {
    void ec$setSlots(EquipmentSlot... slots);
    void ec$setRarity(Enchantment.Rarity rarity);
    void ec$setCategory(EnchantmentCategory category);
}
