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
import enchantmentcontrol.util.mixinwrapper.IFreeRepairMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin_FreeRepair implements IFreeRepairMenu {
    @Unique private boolean ec$freeRepairOutput = false;

    @Inject(method = "createResult", at = @At("HEAD"))
    private void ec$createResult_resetFreeRepairOutput(CallbackInfo ci) {
        this.ec$freeRepairOutput = false;
    }

    @Override
    public boolean ec$isFreeRepairOutput() {
        return this.ec$freeRepairOutput;
    }

    /** Repair with material: i only contains the 1 lvl per material used at this point */
    @Inject(method = "createResult", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD, target = "Lnet/minecraft/world/inventory/AnvilMenu;repairItemCountCost:I", ordinal = 1))
    private void ec$createResult_markMaterialRepairFree(
            CallbackInfo ci,
            @Local(name = "i") int levelCost,
            @Share(value = "freeRepairXP", namespace = EnchantmentControl.MODID) LocalIntRef freeRepair
    ) {
        freeRepair.set(levelCost);
    }

    /** Repair with second item: i only contains the 2 lvls for the repair (or 0 if no repair happened) at this point */
    @Inject(method = "createResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;getEnchantments(Lnet/minecraft/world/item/ItemStack;)Ljava/util/Map;", ordinal = 1))
    private void ec$createResult_markItemRepairFree(
            CallbackInfo ci,
            @Local(name = "i") int levelCost,
            @Share(value = "freeRepairXP", namespace = EnchantmentControl.MODID) LocalIntRef freeRepair
    ) {
        freeRepair.set(levelCost);
    }

    /**
     * Removes the repair cost.
     * If FreeRename is applied too, it does the same for its part. Both set 0 if everything is free, so applying both is fine.
     */
    @WrapOperation(
            method = "createResult",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/DataSlot;set(I)V", ordinal = 0),
            slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/Util;isBlank(Ljava/lang/String;)Z"))
    )
    private void ec$createResult_removeRepairCost(
            DataSlot cost, int totalCost,
            Operation<Void> original,
            @Local(name = "i") int levelCost,
            @Local(name = "k") int renameCost,
            @Share(value = "freeRepairXP", namespace = EnchantmentControl.MODID) LocalIntRef freeRepair
    ) {
        int freeRename = (Object) this instanceof IFreeRenameMenu ? renameCost : 0;
        this.ec$freeRepairOutput = AnvilCostUtil.isFreeOutput(levelCost, freeRepair.get() + freeRename);
        original.call(cost, this.ec$freeRepairOutput ? 0 : totalCost - freeRepair.get());
    }

    /** Vanilla requires a cost above 0 to take the output, which would block free repairs */
    @ModifyReturnValue(method = "mayPickup", at = @At("RETURN"))
    private boolean ec$mayPickup_allowFreeRepair(boolean original, @Local(argsOnly = true) boolean hasItem) {
        return original || (this.ec$freeRepairOutput && hasItem);
    }
}
