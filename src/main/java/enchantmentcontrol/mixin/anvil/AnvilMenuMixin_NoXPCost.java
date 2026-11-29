package enchantmentcontrol.mixin.anvil;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Taking the anvil output neither requires nor costs any XP */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin_NoXPCost {
    // Too expensive outputs are already removed in createResult, so any present output can be taken
    @ModifyReturnValue(method = "mayPickup", at = @At("RETURN"))
    private boolean ec$mayPickup_noXPRequired(boolean original, @Local(argsOnly = true) boolean hasItem) {
        return hasItem;
    }

    @WrapWithCondition(method = "onTake", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;giveExperienceLevels(I)V"))
    private boolean ec$onTake_noXPCost(Player player, int levels) {
        return false;
    }
}
