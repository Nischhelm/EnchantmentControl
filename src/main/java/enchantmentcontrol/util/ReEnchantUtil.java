package enchantmentcontrol.util;

import enchantmentcontrol.config.ECConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Enchanting already enchanted items in the enchanting table */
public class ReEnchantUtil {
    private static final String ENCHANT_COUNT = "EC_EnchantCount";

    public static int getEnchantCount(ItemStack stack) {
        return stack.getTag() != null && stack.getTag().contains(ENCHANT_COUNT, 3) ? stack.getTag().getInt(ENCHANT_COUNT) : 0;
    }

    public static void setEnchantCount(ItemStack stack, int count) {
        if (count == 0 && getEnchantCount(stack) == 0) return;
        stack.getOrCreateTag().putInt(ENCHANT_COUNT, count);
    }

    public static void incrementEnchantCount(RandomSource random, ItemStack stack) {
        if (random.nextFloat() >= ECConfig.RE_ENCHANT_SKIP_CHANCE.get()) setEnchantCount(stack, getEnchantCount(stack) + 1);
    }

    /** Whether an already enchanted item can be enchanted again */
    public static boolean canReEnchant(ItemStack stack) {
        if (!stack.isEnchanted() || !stack.getItem().isEnchantable(stack)) return false;
        if (getEnchantCount(stack) >= ECConfig.RE_ENCHANT_MAX_TIMES.get()) return false;
        return ECConfig.RE_ENCHANT_ALLOW_ANVILED.get() || (stack.getBaseRepairCost() <= 0 && !AnvilCostUtil.hasAnvilCount(stack));
    }

    /**
     * Removes rolled enchantments that are incompatible with the existing ones or that the stack already has.
     * If combining is enabled, rolls of existing enchantments are kept at the lvl they have after combining instead, if that's higher than the existing lvl.
     */
    public static List<EnchantmentInstance> filterRolls(List<EnchantmentInstance> rolled, ItemStack stack) {
        if (!stack.isEnchanted()) return rolled;
        Map<Enchantment, Integer> existing = EnchantmentHelper.getEnchantments(stack);
        List<EnchantmentInstance> out = new ArrayList<>();
        for (EnchantmentInstance roll : rolled) {
            Integer existingLvl = existing.get(roll.enchantment);
            if (existingLvl != null) {
                if (!ECConfig.RE_ENCHANT_COMBINE.get()) continue;
                // anvil logic, capped at max lvl
                int combined = Math.min(Math.max(existingLvl, roll.level) + (existingLvl == roll.level ? 1 : 0), roll.enchantment.getMaxLevel());
                if (combined > existingLvl) out.add(new EnchantmentInstance(roll.enchantment, combined));
            } else if (ECConfig.RE_ENCHANT_ALLOW_INCOMPATIBLE.get() || existing.keySet().stream().allMatch(e -> e.isCompatibleWith(roll.enchantment))) {
                out.add(roll);
            }
        }
        return out;
    }

    /** Combined enchantments get added as second entry, this keeps the first one with the highest lvl */
    public static void mergeDuplicates(ItemStack stack) {
        ListTag enchantments = stack.getEnchantmentTags();
        for (int i = 0; i < enchantments.size(); i++) {
            CompoundTag first = enchantments.getCompound(i);
            ResourceLocation id = EnchantmentHelper.getEnchantmentId(first);
            for (int j = enchantments.size() - 1; j > i; j--) {
                CompoundTag other = enchantments.getCompound(j);
                if (!Objects.equals(id, EnchantmentHelper.getEnchantmentId(other))) continue;
                int lvl = Math.max(EnchantmentHelper.getEnchantmentLevel(first), EnchantmentHelper.getEnchantmentLevel(other));
                EnchantmentHelper.setEnchantmentLevel(first, lvl);
                enchantments.remove(j);
            }
        }
    }
}
