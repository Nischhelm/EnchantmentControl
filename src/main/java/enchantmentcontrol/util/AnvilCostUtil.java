package enchantmentcontrol.util;

import enchantmentcontrol.config.ECConfig;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public class AnvilCostUtil {
    private static final String ANVIL_COUNT = "AnvilCount";

    public enum ScalingType { EXPONENTIAL, QUADRATIC, LINEAR, CONST }
    public enum ComboType { MIN, MAX, SUM, AVERAGE }

    public static boolean hasAnvilCount(ItemStack stack) {
        return stack.getTag() != null && stack.getTag().contains(ANVIL_COUNT, 3);
    }

    public static int getAnvilCount(ItemStack stack) {
        return hasAnvilCount(stack) ? stack.getTag().getInt(ANVIL_COUNT) : 0;
    }

    public static void setAnvilCount(ItemStack stack, int count) {
        if (count == 0 && getAnvilCount(stack) == 0) return;
        stack.getOrCreateTag().putInt(ANVIL_COUNT, count);
    }

    /** Anvil uses of items whose count isn't stored, assuming the vanilla relation penalty = 2^uses - 1 */
    public static int vanillaAnvilCount(int repairCost) {
        return repairCost <= 0 ? 0 : Mth.floor(Math.log(repairCost + 1) / Math.log(2));
    }

    public static int combineCounts(int useCountLeft, int useCountRight) {
        return combine(useCountLeft, useCountRight);
    }

    public static int combineCosts(int repairCostLeft, int repairCostRight) {
        return combine(repairCostLeft, repairCostRight);
    }

    private static int combine(int left, int right) {
        return switch (ECConfig.COMBINATION_TYPE.get()) {
            case MIN -> Math.min(left, right);
            case SUM -> left + right;
            case AVERAGE -> (left + right) / 2;
            case MAX -> Math.max(left, right);
        };
    }

    public static int getRarityMultiplier(Enchantment.Rarity rarity, boolean isBook) {
        // custom rarities cost like VERY_RARE
        return switch (rarity) {
            case COMMON -> 1;
            case UNCOMMON -> isBook ? 1 : 2;
            case RARE -> isBook ? 2 : 4;
            default -> isBook ? 4 : 8;
        };
    }

    public static int getNextRepairCost(int repairCost, int useCount) {
        double factor = ECConfig.SCALING_FACTOR.get();
        return switch (ECConfig.SCALING_TYPE.get()) {
            case CONST -> (int) factor;
            case LINEAR -> (int) (factor * useCount);
            case QUADRATIC -> (int) (factor * useCount * useCount);
            case EXPONENTIAL -> Mth.ceil(repairCost * factor) + 1;
        };
    }

    /**
     * @param levelCost the levels incurred by the current anvil action (vanilla local "i")
     * @param freeLevels the part of levelCost that should not be paid (free renames/repairs)
     * @return true if the anvil action only consists of free renames/repairs. Then the prior work penalty ("RepairCost") isn't paid either
     */
    public static boolean isFreeOutput(int levelCost, int freeLevels) {
        return freeLevels > 0 && levelCost - freeLevels <= 0;
    }
}
