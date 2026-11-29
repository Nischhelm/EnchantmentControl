package enchantmentcontrol.mixin.various;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Enchantment.class)
public abstract class EnchantmentMixin_LevelDisplay {
    /** Levels without a lang entry (vanilla has 1-10) show as plain number. Ordinal 0 is the enchantment name */
    @WrapOperation(method = "getFullname", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;", ordinal = 1))
    private MutableComponent ec$getFullname_levelFallback(String key, Operation<MutableComponent> original, @Local(argsOnly = true) int level) {
        return Component.translatableWithFallback(key, String.valueOf(level));
    }
}
