package enchantmentcontrol.mixin.anvil;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import enchantmentcontrol.util.UniversalRepairUtil;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin_UniversalRepair {
    @WrapOperation(method = "createResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;isValidRepairItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean ec$createResult_universalRepairItem(
            Item item, ItemStack toRepair, ItemStack repairStack,
            Operation<Boolean> original,
            @Share("universalRepair") LocalBooleanRef isUniversalRepair
    ) {
        // normal repair material, keeps vanilla amounts
        if (original.call(item, toRepair, repairStack)) return true;
        isUniversalRepair.set(UniversalRepairUtil.canRepair(toRepair, repairStack));
        return isUniversalRepair.get();
    }

    @Definition(id = "getMaxDamage", method = "Lnet/minecraft/world/item/ItemStack;getMaxDamage()I")
    @Expression("?.getMaxDamage() / 4")
    @ModifyExpressionValue(method = "createResult", at = @At("MIXINEXTRAS:EXPRESSION"))
    private int ec$createResult_universalRepairAmount(int original, @Local(name = "itemstack1") ItemStack output, @Share("universalRepair") LocalBooleanRef isUniversalRepair) {
        return isUniversalRepair.get() ? UniversalRepairUtil.getRepairAmount(output.getMaxDamage()) : original;
    }
}
