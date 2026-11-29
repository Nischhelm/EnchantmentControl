package enchantmentcontrol.mixin.anvil;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import enchantmentcontrol.config.ECConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.commands.EnchantCommand;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantCommand.class)
public abstract class EnchantCommandMixin_CreativeItemCheck {
    @ModifyExpressionValue(method = "enchant", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/Enchantment;canEnchant(Lnet/minecraft/world/item/ItemStack;)Z"))
    private static boolean ec$enchant_creativeSkipsItemCheck(boolean canEnchant, @Local(argsOnly = true) CommandSourceStack source) {
        if (canEnchant || !ECConfig.CREATIVE_SKIPS_ITEM_CHECK.get().command) return canEnchant;
        return source.getEntity() instanceof Player player && player.getAbilities().instabuild;
    }
}
