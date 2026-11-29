package enchantmentcontrol.mixin.anvil;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.LinkedHashMap;
import java.util.Map;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin_NoPriceIncrease {
    @ModifyExpressionValue(method = "createResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getEnchantments(Lnet/minecraft/world/item/ItemStack;)Ljava/util/Map;", ordinal = 0))
    private Map<Enchantment, Integer> ec$createResult_saveOriginalEnchants(Map<Enchantment, Integer> original, @Share("originalEnchants") LocalRef<Map<Enchantment, Integer>> originalEnchants) {
        // copy, the original map gets modified later
        originalEnchants.set(new LinkedHashMap<>(original));
        return original;
    }

    @WrapWithCondition(method = "createResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;setRepairCost(I)V"))
    private boolean ec$createResult_noIncreaseIfEnchantsUnchanged(
            ItemStack output, int cost,
            @Local(name = "map") Map<Enchantment, Integer> enchants,
            @Share("originalEnchants") LocalRef<Map<Enchantment, Integer>> originalEnchants
    ) {
        return !enchants.equals(originalEnchants.get());
    }
}
