package enchantmentcontrol.mixin.anvil;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin_NoXPCost {
    @Shadow @Final private Player player;

    /** Only shows the cost line if the output is actually blocked by being too expensive, anything else is free */
    @ModifyExpressionValue(method = "renderLabels", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/AnvilMenu;getCost()I"))
    private int ec$renderLabels_hideCost(int cost) {
        boolean tooExpensive = cost >= 40 && !this.player.getAbilities().instabuild && !((AnvilScreen) (Object) this).getMenu().getSlot(2).hasItem();
        return tooExpensive ? cost : 0;
    }
}
