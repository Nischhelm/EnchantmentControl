package enchantmentcontrol.core;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import enchantmentcontrol.EnchantmentControl;
import enchantmentcontrol.config.ECConfig;
import enchantmentcontrol.config.provider.BlacklistConfigProvider;
import enchantmentcontrol.config.provider.IncompatibleConfigProvider;
import enchantmentcontrol.config.provider.ItemTypeConfigProvider;
import enchantmentcontrol.util.EnchantmentInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

/** Shared hook bodies of BaseEnchantmentMixin and EnchantmentSubclassMixin */
public class EnchantmentHooks {

    // -------- BASIC PROPERTIES --------

    public static int getMinLevel(Enchantment ench, Operation<Integer> original) {
        EnchantmentInfo info = EnchantmentInfo.get(ench);
        return info != null && info.minLvl != null ? info.minLvl : original.call();
    }

    public static int getMaxLevel(Enchantment ench, Operation<Integer> original) {
        EnchantmentInfo info = EnchantmentInfo.get(ench);
        return info != null && info.maxLvl != null ? info.maxLvl : original.call();
    }

    public static int getMinCost(Enchantment ench, int lvl, Operation<Integer> original) {
        EnchantmentInfo info = EnchantmentInfo.get(ench);
        return info != null && info.ench != null ? info.ench.getMinEnch(lvl) : original.call(lvl);
    }

    public static int getMaxCost(Enchantment ench, int lvl, Operation<Integer> original) {
        EnchantmentInfo info = EnchantmentInfo.get(ench);
        return info != null && info.ench != null ? info.ench.getMaxEnch(lvl) : original.call(lvl);
    }

    public static Component getFullname(Enchantment ench, int lvl, Operation<Component> original) {
        Component name = original.call(lvl);
        EnchantmentInfo info = EnchantmentInfo.get(ench);
        if (info == null || info.displayColor == null) return name;
        MutableComponent colored = name.copy();
        return colored.withStyle(colored.getStyle().withColor(info.displayColor));
    }

    public static boolean isTreasureOnly(Enchantment ench, Operation<Boolean> original) {
        EnchantmentInfo info = EnchantmentInfo.get(ench);
        return info != null && info.isTreasure != null ? info.isTreasure : original.call();
    }

    public static boolean isCurse(Enchantment ench, Operation<Boolean> original) {
        EnchantmentInfo info = EnchantmentInfo.get(ench);
        return info != null && info.isCurse != null ? info.isCurse : original.call();
    }

    public static boolean isTradeable(Enchantment ench, Operation<Boolean> original) {
        EnchantmentInfo info = EnchantmentInfo.get(ench);
        boolean tradeable = info != null && info.isTradeable != null ? info.isTradeable : original.call();
        return tradeable && BlacklistConfigProvider.isTradeable(ench);
    }

    public static boolean isDiscoverable(Enchantment ench, Operation<Boolean> original) {
        EnchantmentInfo info = EnchantmentInfo.get(ench);
        boolean discoverable = info != null && info.isDiscoverable != null ? info.isDiscoverable : original.call();
        return discoverable && BlacklistConfigProvider.isDiscoverable(ench);
    }

    public static boolean isAllowedOnBooks(Enchantment ench, Operation<Boolean> original) {
        EnchantmentInfo info = EnchantmentInfo.get(ench);
        if (BlacklistConfigProvider.isDisabled(ench)) return false;
        return info != null && info.isAllowedOnBooks != null ? info.isAllowedOnBooks : original.call();
    }

    // -------- APPLICABILITY --------

    public static boolean isCompatibleWith(Enchantment ench, Enchantment other, Operation<Boolean> original) {
        if (!EnchantmentControl.loadingComplete || !ECConfig.INCOMPAT_ENABLED.get()) return original.call(other);
        return ench != other && IncompatibleConfigProvider.areCompatible(ench, other);
    }

    private static boolean itemTypesActive() {
        return EnchantmentControl.loadingComplete && ECConfig.ITEM_TYPES_ENABLED.get();
    }

    /** canEnchant: anvil and /enchant command */
    public static boolean canEnchant(Enchantment ench, ItemStack stack, Operation<Boolean> original) {
        if (BlacklistConfigProvider.isDisabled(ench)) return false;
        if (!itemTypesActive()) return original.call(stack);
        if (ItemTypeConfigProvider.isDenied(ench, stack, true)) return false;
        if (ItemTypeConfigProvider.shouldYieldToModdedBehavior(ench, true) || !ECConfig.ANVIL_ENABLED.get()) return original.call(stack);
        // skips the enchantment's own anvil rules, so also not running canEnchantBase
        return ItemTypeConfigProvider.canItemApply(ench, stack, true) || ench.canApplyAtEnchantingTable(stack);
    }

    /** Base Enchantment class has no own rules to yield to, its default is the enchanting table check */
    public static boolean canEnchantBase(Enchantment ench, ItemStack stack, Operation<Boolean> original) {
        if (BlacklistConfigProvider.isDisabled(ench)) return false;
        if (!itemTypesActive()) return original.call(stack);
        if (ItemTypeConfigProvider.isDenied(ench, stack, true)) return false;
        if (!ECConfig.ANVIL_ENABLED.get()) return original.call(stack);
        return ItemTypeConfigProvider.canItemApply(ench, stack, true) || original.call(stack);
    }

    /** canApplyAtEnchantingTable: everything that isn't the anvil */
    public static boolean canApplyAtEnchantingTable(Enchantment ench, ItemStack stack, Operation<Boolean> original) {
        if (BlacklistConfigProvider.isDisabled(ench)) return false;
        if (!itemTypesActive()) return original.call(stack);
        if (ItemTypeConfigProvider.isDenied(ench, stack, false)) return false;
        if (ItemTypeConfigProvider.shouldYieldToModdedBehavior(ench, false) || !ECConfig.GENERAL_ENABLED.get()) return original.call(stack);
        return ItemTypeConfigProvider.canItemApply(ench, stack, false);
    }

    /** Base Enchantment class: never yields to modded behavior */
    public static boolean canApplyAtEnchantingTableBase(Enchantment ench, ItemStack stack, Operation<Boolean> original) {
        if (BlacklistConfigProvider.isDisabled(ench)) return false;
        if (!itemTypesActive() || !ECConfig.GENERAL_ENABLED.get()) return original.call(stack);
        return !ItemTypeConfigProvider.isDenied(ench, stack, false) && ItemTypeConfigProvider.canItemApply(ench, stack, false);
    }
}
