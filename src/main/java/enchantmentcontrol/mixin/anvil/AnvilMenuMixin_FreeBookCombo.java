package enchantmentcontrol.mixin.anvil;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin_FreeBookCombo {
    /** Combining two books without penalty that each have the same single enchantment at the same lvl doesn't add a penalty */
    @WrapWithCondition(method = "createResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;setRepairCost(I)V"))
    private boolean ec$createResult_freeBookCombination(
            ItemStack output, int cost,
            @Local(name = "itemstack") ItemStack left,
            @Local(name = "itemstack2") ItemStack right,
            @Local(name = "flag") boolean rightIsBook
    ) {
        if (!rightIsBook || !left.is(Items.ENCHANTED_BOOK)) return true;
        if (left.getBaseRepairCost() > 0 || right.getBaseRepairCost() > 0) return true;

        Map<Enchantment, Integer> enchsLeft = EnchantmentHelper.getEnchantments(left);
        Map<Enchantment, Integer> enchsRight = EnchantmentHelper.getEnchantments(right);
        if (enchsLeft.size() != 1 || enchsRight.size() != 1) return true;
        return !enchsLeft.equals(enchsRight);
    }
}
