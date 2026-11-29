package enchantmentcontrol.mixin.etable;

import com.llamalad7.mixinextras.sugar.Local;
import enchantmentcontrol.util.ReEnchantUtil;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin_ReEnchant {
    /** Combined items keep the higher enchant count */
    @Inject(method = "createResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;setRepairCost(I)V"))
    private void ec$createResult_keepEnchantCount(CallbackInfo ci, @Local(name = "itemstack1") ItemStack output, @Local(name = "itemstack2") ItemStack right) {
        ReEnchantUtil.setEnchantCount(output, Math.max(ReEnchantUtil.getEnchantCount(output), ReEnchantUtil.getEnchantCount(right)));
    }
}
