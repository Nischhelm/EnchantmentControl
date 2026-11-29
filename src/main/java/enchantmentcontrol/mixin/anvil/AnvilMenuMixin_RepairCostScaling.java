package enchantmentcontrol.mixin.anvil;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import enchantmentcontrol.util.AnvilCostUtil;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin_RepairCostScaling {
    @WrapOperation(method = "createResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;setRepairCost(I)V"))
    private void ec$createResult_changeRepairCostScaling(
            ItemStack output, int cost,
            Operation<Void> original,
            @Local(name = "itemstack2") ItemStack right,
            @Local(name = "k") int renameCost,
            @Local(name = "i") int levelCost
    ) {
        int repairCostLeft = output.getBaseRepairCost();
        int repairCostRight = right.getBaseRepairCost();
        int useCountLeft = AnvilCostUtil.getAnvilCount(output);
        int useCountRight = AnvilCostUtil.getAnvilCount(right);

        // items that were used in the anvil before their count was stored
        if (useCountLeft == 0 && repairCostLeft > 0) useCountLeft = AnvilCostUtil.vanillaAnvilCount(repairCostLeft);
        if (useCountRight == 0 && repairCostRight > 0) useCountRight = AnvilCostUtil.vanillaAnvilCount(repairCostRight);

        int repairCost = AnvilCostUtil.combineCosts(repairCostLeft, repairCostRight);
        int useCount = AnvilCostUtil.combineCounts(useCountLeft, useCountRight);

        // like vanilla, pure renames don't increase the penalty
        if (!(renameCost == levelCost && renameCost != 0)) {
            useCount++;
            repairCost = AnvilCostUtil.getNextRepairCost(repairCost, useCount);
        }
        AnvilCostUtil.setAnvilCount(output, useCount);
        original.call(output, repairCost);
    }
}
