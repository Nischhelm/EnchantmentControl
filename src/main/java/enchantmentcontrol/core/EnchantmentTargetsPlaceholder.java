package enchantmentcontrol.core;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/**
 * Compile-time target of EnchantmentSubclassMixin. At runtime its targets are replaced by all Enchantment subclasses, see MixinTargetPatcher.
 */
public abstract class EnchantmentTargetsPlaceholder extends Enchantment {
    protected EnchantmentTargetsPlaceholder(Rarity rarity, EnchantmentCategory category, EquipmentSlot[] slots) {
        super(rarity, category, slots);
    }
}
