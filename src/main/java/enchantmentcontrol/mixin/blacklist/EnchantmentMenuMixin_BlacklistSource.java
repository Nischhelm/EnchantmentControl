package enchantmentcontrol.mixin.blacklist;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import enchantmentcontrol.config.provider.BlacklistConfigProvider;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin_BlacklistSource {
    @WrapMethod(method = "getEnchantmentList")
    private List<EnchantmentInstance> ec$getEnchantmentList_markSource(ItemStack stack, int slot, int cost, Operation<List<EnchantmentInstance>> original) {
        return BlacklistConfigProvider.withSource(BlacklistConfigProvider.Source.ENCHANTING_TABLE, () -> original.call(stack, slot, cost));
    }
}
