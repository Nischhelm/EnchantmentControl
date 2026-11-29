package enchantmentcontrol.handler;

import enchantmentcontrol.config.ECConfig;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.event.entity.player.ArrowNockEvent;

public class InfinityHandler {
    /** Vanilla Infinity already shoots without arrows, but needs one in the inventory to start drawing the bow */
    public static void onArrowNock(ArrowNockEvent event) {
        if (event.hasAmmo() || !ECConfig.INFINITY_NO_ARROW.get()) return;
        if (event.getBow().getEnchantmentLevel(Enchantments.INFINITY_ARROWS) <= 0) return;
        event.getEntity().startUsingItem(event.getHand());
        event.setAction(InteractionResultHolder.consume(event.getBow()));
    }
}
