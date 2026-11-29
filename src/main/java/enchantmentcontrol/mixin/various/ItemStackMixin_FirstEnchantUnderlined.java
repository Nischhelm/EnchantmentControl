package enchantmentcontrol.mixin.various;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin_FirstEnchantUnderlined {
    /** Used for item and enchanted book tooltips */
    @WrapMethod(method = "appendEnchantmentNames")
    private static void ec$appendEnchantmentNames_underlineFirst(List<Component> tooltip, ListTag enchantments, Operation<Void> original) {
        int start = tooltip.size();
        original.call(tooltip, enchantments);
        if (tooltip.size() - start > 1) tooltip.set(start, tooltip.get(start).copy().withStyle(ChatFormatting.UNDERLINE));
    }
}
