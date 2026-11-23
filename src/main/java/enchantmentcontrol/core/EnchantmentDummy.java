package enchantmentcontrol.core;

import enchantmentcontrol.util.EnchantmentInfo;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;

//Only used for replacing unregistered vanilla enchantments
//and creating custom enchantments
public class EnchantmentDummy extends Enchantment {
    public static final Enchantment dummy = new EnchantmentDummy(Rarity.COMMON, EnumEnchantmentType.ALL, new EntityEquipmentSlot[0]).setRegistryName("enchantmentcontrol:dummy");
    protected EnchantmentDummy(Rarity rarityIn, EnumEnchantmentType typeIn, EntityEquipmentSlot[] slots) {
        super(rarityIn, typeIn, slots);
    }

    public EnchantmentDummy(EnchantmentInfo info) {
        this(
                info.rarity != null ? info.rarity : Rarity.COMMON,
                info.type != null ? info.type : EnumEnchantmentType.ALL,
                info.slots != null ? info.slots.toArray(new EntityEquipmentSlot[0]) : EntityEquipmentSlot.values()
        );
        this.setName(info.modId + "." + info.enchId);
        this.setRegistryName(info.id);
    }
}
