package enchantmentcontrol.mixin.etable;

import enchantmentcontrol.config.ECConfig;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin_MaxLevel {
    /** Max counted bookshelves, the max level is twice that */
    @ModifyConstant(method = "getEnchantmentCost", constant = @Constant(intValue = 15))
    private static int ec$getEnchantmentCost_modifyMaxLevel(int constant) {
        return ECConfig.ETABLE_MAX_LVL.get() / 2;
    }
}
