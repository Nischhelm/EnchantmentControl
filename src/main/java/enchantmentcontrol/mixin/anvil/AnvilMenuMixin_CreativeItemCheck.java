package enchantmentcontrol.mixin.anvil;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import enchantmentcontrol.config.ECConfig;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin_CreativeItemCheck {
    /** Creative mode allowing any enchantment on any item */
    @ModifyExpressionValue(method = "createResult", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Abilities;instabuild:Z", ordinal = 0))
    private boolean ec$createResult_creativeSkipsItemCheck(boolean creative) {
        return creative && ECConfig.CREATIVE_SKIPS_ITEM_CHECK.get().anvil;
    }
}
