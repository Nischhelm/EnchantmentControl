package enchantmentcontrol.mixin.anvil;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import enchantmentcontrol.EnchantmentControl;
import enchantmentcontrol.util.AnvilCostUtil;
import enchantmentcontrol.util.mixinwrapper.IFreeRenameMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin_FreeRename implements IFreeRenameMenu {
    @Unique private boolean ec$freeRenameOutput = false;

    @Inject(method = "createResult", at = @At("HEAD"))
    private void ec$createResult_resetFreeRenameOutput(CallbackInfo ci) {
        this.ec$freeRenameOutput = false;
    }

    @Override
    public boolean ec$isFreeRenameOutput() {
        return this.ec$freeRenameOutput;
    }

    /**
     * Removes the rename cost (vanilla local "k").
     * If FreeRepair is applied too, it does the same for its part. Both set 0 if everything is free, so applying both is fine.
     */
    @WrapOperation(
            method = "createResult",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/DataSlot;set(I)V", ordinal = 0),
            slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/Util;isBlank(Ljava/lang/String;)Z"))
    )
    private void ec$createResult_removeRenameCost(
            DataSlot cost, int totalCost,
            Operation<Void> original,
            @Local(name = "i") int levelCost,
            @Local(name = "k") int renameCost,
            @Share(value = "freeRepairXP", namespace = EnchantmentControl.MODID) LocalIntRef freeRepair // stays 0 if FreeRepair isn't applied
    ) {
        this.ec$freeRenameOutput = AnvilCostUtil.isFreeOutput(levelCost, renameCost + freeRepair.get());
        original.call(cost, this.ec$freeRenameOutput ? 0 : totalCost - renameCost);
    }

    /** Vanilla requires a cost above 0 to take the output, which would block free renames */
    @ModifyReturnValue(method = "mayPickup", at = @At("RETURN"))
    private boolean ec$mayPickup_allowFreeRename(boolean original, @Local(argsOnly = true) boolean hasItem) {
        return original || (this.ec$freeRenameOutput && hasItem);
    }
}
