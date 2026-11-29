package enchantmentcontrol.handler;

import enchantmentcontrol.config.ECConfig;
import enchantmentcontrol.util.ReEnchantUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

/** Client only: shows how often an item has been enchanted in the enchanting table */
public class EnchantCountTooltipHandler {
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!ECConfig.ENCH_COUNT_TOOLTIP_ENABLED.get()) return;
        if (!(ECConfig.ENCH_COUNT_TOOLTIP_ON_SHIFT.get() ? Screen.hasShiftDown() : event.getFlags().isAdvanced())) return;

        Player player = event.getEntity();
        if (player == null) return;
        if (!ECConfig.ENCH_COUNT_TOOLTIP_EVERYWHERE.get() && !(player.containerMenu instanceof EnchantmentMenu)) return;

        ItemStack stack = event.getItemStack();
        if (!stack.getItem().isEnchantable(stack)) return;

        int count = ReEnchantUtil.getEnchantCount(stack);
        int max = ECConfig.RE_ENCHANT_MAX_TIMES.get();
        Component line = (count >= max ? Component.translatable("tooltip.enchantmentcontrol.enchant_count.full") : Component.translatable("tooltip.enchantmentcontrol.enchant_count", count, max)).withStyle(ChatFormatting.DARK_GRAY);
        event.getToolTip().add(AnvilUseTooltipHandler.getLineAfterEnchantments(stack, event.getToolTip()), line);
    }
}
