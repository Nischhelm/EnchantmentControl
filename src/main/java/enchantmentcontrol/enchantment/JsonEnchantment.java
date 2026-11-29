package enchantmentcontrol.enchantment;

import enchantmentcontrol.util.EnchantmentInfo;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/** Enchantment created from a json for an id that no mod registers. All its properties come from the json */
public class JsonEnchantment extends Enchantment {
    public JsonEnchantment(EnchantmentInfo info) {
        super(info.rarity != null ? info.rarity : Rarity.COMMON,
                info.getCategory() != null ? info.getCategory() : EnchantmentCategory.BREAKABLE,
                info.slots != null ? info.slots.toArray(new EquipmentSlot[0]) : EquipmentSlot.values());
    }
}
