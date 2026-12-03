package enchantmentcontrol.mixin.vanilla.anvil;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(ContainerRepair.class)
public abstract class ContainerRepairMixin_NoExpensive {
    @Shadow @Final private EntityPlayer player;

    /** Vanilla forbids enchanting stacked left items by making them too expensive, which doesn't work without the cap */
    @ModifyExpressionValue(
            method = "updateRepairOutput",
            at = @At(value = "CONSTANT", args = "intValue=40", ordinal = 0)
    )
    private int ec_updateRepairOutput_markStackedInput(int original, @Share("stackedInput") LocalBooleanRef stackedInput) {
        stackedInput.set(true);
        return original;
    }

    @ModifyExpressionValue(
            method = "updateRepairOutput",
            at = @At(value = "CONSTANT", args = "intValue=40"),
            slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/item/Item;isBookEnchantable(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)Z", remap = false))
    )
    private int ec_updateRepairOutput_removeCap(int original) {
        return Integer.MAX_VALUE;
    }

    @WrapOperation(
            method = "updateRepairOutput",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/inventory/IInventory;setInventorySlotContents(ILnet/minecraft/item/ItemStack;)V"),
            slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/enchantment/EnchantmentHelper;setEnchantments(Ljava/util/Map;Lnet/minecraft/item/ItemStack;)V"))
    )
    private void ec_updateRepairOutput_removeStackedOutput(IInventory outputSlot, int index, ItemStack stack, Operation<Void> original, @Share("stackedInput") LocalBooleanRef stackedInput) {
        original.call(outputSlot, index, stackedInput.get() && !this.player.capabilities.isCreativeMode ? ItemStack.EMPTY : stack);
    }
}
