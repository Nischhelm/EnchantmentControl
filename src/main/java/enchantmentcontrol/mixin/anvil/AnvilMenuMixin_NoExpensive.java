package enchantmentcontrol.mixin.anvil;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin_NoExpensive extends ItemCombinerMenu {
    protected AnvilMenuMixin_NoExpensive(MenuType<?> type, int id, Inventory inventory, ContainerLevelAccess access) {
        super(type, id, inventory, access);
    }

    /** Vanilla forbids enchanting stacked left items by making them too expensive, which doesn't work without the cap */
    @ModifyExpressionValue(method = "createResult", at = @At(value = "CONSTANT", args = "intValue=40", ordinal = 0))
    private int ec$createResult_markStackedInput(int original, @Share("stackedInput") LocalBooleanRef stackedInput) {
        stackedInput.set(true);
        return original;
    }

    @ModifyExpressionValue(method = "createResult", at = {
            @At(value = "CONSTANT", args = "intValue=40", ordinal = 1),
            @At(value = "CONSTANT", args = "intValue=40", ordinal = 2)
    })
    private int ec$createResult_removeCap(int original) {
        return Integer.MAX_VALUE;
    }

    @WrapOperation(
            method = "createResult",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/ResultContainer;setItem(ILnet/minecraft/world/item/ItemStack;)V"),
            slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;setEnchantments(Ljava/util/Map;Lnet/minecraft/world/item/ItemStack;)V"))
    )
    private void ec$createResult_removeStackedOutput(ResultContainer instance, int slot, ItemStack stack, Operation<Void> original, @Share("stackedInput") LocalBooleanRef stackedInput) {
        original.call(instance, slot, stackedInput.get() && !this.player.getAbilities().instabuild ? ItemStack.EMPTY : stack);
    }
}
