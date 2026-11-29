package enchantmentcontrol.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import enchantmentcontrol.core.EnchantmentTargetsPlaceholder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EnchantmentTargetsPlaceholder.class)
public abstract class EnchantmentSubclassMixin extends Enchantment {
    protected EnchantmentSubclassMixin(Rarity rarity, EnchantmentCategory category, EquipmentSlot[] slots) {
        super(rarity, category, slots);
    }

    // Targets get swapped at runtime, so the refmap can't be used: dev name + SRG name
    @WrapMethod(method = {"getMaxLevel()I", "m_6586_()I"}, remap = false)
    private int ec$getMaxLevel(Operation<Integer> original) {
        return original.call() + 100;
    }
}
