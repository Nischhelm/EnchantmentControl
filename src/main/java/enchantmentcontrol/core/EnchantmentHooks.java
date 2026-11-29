package enchantmentcontrol.core;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import enchantmentcontrol.EnchantmentControl;
import enchantmentcontrol.config.ECConfig;
import enchantmentcontrol.config.provider.IncompatibleConfigProvider;
import enchantmentcontrol.util.EnchantmentInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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
        return info != null && info.isTradeable != null ? info.isTradeable : original.call();
    }

    public static boolean isDiscoverable(Enchantment ench, Operation<Boolean> original) {
        EnchantmentInfo info = EnchantmentInfo.get(ench);
        return info != null && info.isDiscoverable != null ? info.isDiscoverable : original.call();
    }

    public static boolean isAllowedOnBooks(Enchantment ench, Operation<Boolean> original) {
        EnchantmentInfo info = EnchantmentInfo.get(ench);
        return info != null && info.isAllowedOnBooks != null ? info.isAllowedOnBooks : original.call();
    }

    // -------- APPLICABILITY --------

    public static boolean isCompatibleWith(Enchantment ench, Enchantment other, Operation<Boolean> original) {
        if (!EnchantmentControl.loadingComplete || !ECConfig.INCOMPAT_ENABLED.get()) return original.call(other);
        return ench != other && IncompatibleConfigProvider.areCompatible(ench, other);
    }
}
