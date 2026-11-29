package enchantmentcontrol.mixin.etable;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import enchantmentcontrol.util.ReEnchantUtil;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin_ReEnchant {
    @Shadow @Final private Container enchantSlots;

    @WrapOperation(method = "slotsChanged", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEnchantable()Z"))
    private boolean ec$slotsChanged_allowReEnchanting(ItemStack stack, Operation<Boolean> original) {
        return original.call(stack) || ReEnchantUtil.canReEnchant(stack);
    }

    /** Removes rolls that conflict with the existing enchantments, and turns rolls of existing enchantments into their combined lvl if combining is enabled */
    @ModifyReturnValue(method = "getEnchantmentList", at = @At("RETURN"))
    private List<EnchantmentInstance> ec$getEnchantmentList_filterForExisting(List<EnchantmentInstance> rolled, @Local(argsOnly = true) ItemStack stack) {
        return ReEnchantUtil.filterRolls(rolled, stack);
    }

    @Inject(method = "clickMenuButton", at = @At("HEAD"))
    private void ec$clickMenuButton_saveEnchantments(Player player, int id, CallbackInfoReturnable<Boolean> cir, @Share("enchantsBefore") LocalRef<ListTag> enchantsBefore) {
        enchantsBefore.set(this.enchantSlots.getItem(0).getEnchantmentTags().copy());
    }

    /** Enchanting happens on the server inside clickMenuButton, so a changed item afterwards means it got enchanted */
    @Inject(method = "clickMenuButton", at = @At("RETURN"))
    private void ec$clickMenuButton_afterEnchanting(Player player, int id, CallbackInfoReturnable<Boolean> cir, @Share("enchantsBefore") LocalRef<ListTag> enchantsBefore) {
        ItemStack stack = this.enchantSlots.getItem(0);
        if (!cir.getReturnValueZ() || enchantsBefore.get() == null || stack.getEnchantmentTags().equals(enchantsBefore.get())) return;
        ReEnchantUtil.mergeDuplicates(stack);
        ReEnchantUtil.incrementEnchantCount(player.getRandom(), stack);
    }
}
