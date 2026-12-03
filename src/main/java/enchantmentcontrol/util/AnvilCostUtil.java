package enchantmentcontrol.util;

import enchantmentcontrol.config.ConfigHandler;
import enchantmentcontrol.config.folders.AdvancedConfig;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.util.math.MathHelper;

public class AnvilCostUtil {
    private static final String key = "AnvilCount";

    public static boolean hasAnvilCount(ItemStack stack) {
        return stack.hasTagCompound() && stack.getTagCompound().hasKey(key, 3);
    }

    public static int getAnvilCount(ItemStack stack) {
        return hasAnvilCount(stack) ? stack.getTagCompound().getInteger(key) : 0;
    }

    public static void setAnvilCount(ItemStack stack, int count) {
        if(count == 0 && getAnvilCount(stack) == 0) return;
        stack.setTagInfo(key, new NBTTagInt(count));
    }

    public static int guessAnvilCount(int anvilCost) {
        if(anvilCost == 0) return 0;
        switch(ConfigHandler.anvil.costs.useCost.scalingType) {
            case CONST:
                return 0;
            case LINEAR:
                return (int) (((float) anvilCost) / ConfigHandler.anvil.costs.useCost.scalingFactor);
            case QUADRATIC:
                return (int)Math.sqrt(anvilCost/ConfigHandler.anvil.costs.useCost.scalingFactor);
            case EXPONENTIAL: default:
                return (int)(Math.log(anvilCost + 1.) / Math.log(ConfigHandler.anvil.costs.useCost.scalingFactor));
        }
    }

    public static int combineCounts(int useCountLeft, int useCountRight) {
        switch(ConfigHandler.anvil.costs.useCost.combinationType) {
            case MIN: //prob doesn't make sense to use but whatever
                return Math.min(useCountLeft, useCountRight);
            case SUM:
                return useCountLeft + useCountRight;
            case AVERAGE:
                return (useCountLeft + useCountRight) / 2;
            case MAX: default:
                return Math.max(useCountLeft, useCountRight);
        }
    }

    public static int combineCosts(int repairCostLeft, int repairCostRight) {
        switch(ConfigHandler.anvil.costs.useCost.combinationType) {
            case MIN: //prob doesn't make sense to use but whatever
                return Math.min(repairCostLeft, repairCostRight);
            case SUM:
                return repairCostLeft + repairCostRight;
            case AVERAGE:
                return (repairCostLeft + repairCostRight) / 2;
            case MAX: default:
                return Math.max(repairCostLeft, repairCostRight);
        }
    }

    public static int getRarityMultiplier(Enchantment.Rarity rarity, boolean isBook) {
        AdvancedConfig.RarityAnvilCost cost = ConfigHandler.advanced.rarityAnvilCosts.get(rarity.name());
        if (cost != null)
            return isBook && cost.halveOnBooks ? Math.max(1, cost.levelMultiplier / 2) : cost.levelMultiplier;
        switch (rarity) {
            case COMMON:
                return 1;
            case UNCOMMON:
                return isBook ? 1 : 2;
            case RARE:
                return isBook ? 2 : 4;
            case VERY_RARE: default:
                return isBook ? 4 : 8;
        }
    }

    public static int getNextRepairCost(int repairCost, int useCount, float multi){
        switch(ConfigHandler.anvil.costs.useCost.scalingType) {
            case CONST: // a
                return (int) multi;
            case LINEAR: // a * useCount
                return (int) (multi * useCount);
            case QUADRATIC: // a * useCount^2
                return (int) (multi * useCount * useCount);
            case EXPONENTIAL: default: // (a ^ useCount) - 1
                return MathHelper.ceil(repairCost * multi) + 1;
        }
    }

    /**
     * @param levelCost the levels incurred by the current anvil action (vanilla local "i")
     * @param freeLevels the part of levelCost that should not be paid (free renames/repairs)
     * @return true if the anvil action only consists of free renames/repairs. Then the prior anvil use cost ("RepairCost") isn't paid either
     */
    public static boolean isFreeOutput(int levelCost, int freeLevels) {
        return freeLevels > 0 && levelCost - freeLevels <= 0;
    }
}
