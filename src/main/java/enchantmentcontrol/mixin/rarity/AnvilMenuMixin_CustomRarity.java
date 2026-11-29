package enchantmentcontrol.mixin.rarity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin_CustomRarity {
    /** The anvil cost switch only knows the vanilla rarities and would make custom ones free, they cost like VERY_RARE instead */
    @ModifyExpressionValue(method = "createResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/Enchantment;getRarity()Lnet/minecraft/world/item/enchantment/Enchantment$Rarity;"))
    private Enchantment.Rarity ec$createResult_customRarityCost(Enchantment.Rarity rarity) {
        return rarity.ordinal() > Enchantment.Rarity.VERY_RARE.ordinal() ? Enchantment.Rarity.VERY_RARE : rarity;
    }
}
