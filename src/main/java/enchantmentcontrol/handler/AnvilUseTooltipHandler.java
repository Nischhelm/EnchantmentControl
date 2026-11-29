package enchantmentcontrol.handler;

import enchantmentcontrol.config.ECConfig;
import enchantmentcontrol.util.AnvilCostUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/** Client only: shows how often an item has been used in the anvil */
public class AnvilUseTooltipHandler {
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!ECConfig.TOOLTIP_ENABLED.get()) return;
        if (!(ECConfig.TOOLTIP_ON_SHIFT.get() ? Screen.hasShiftDown() : event.getFlags().isAdvanced())) return;

        Player player = event.getEntity();
        if (player == null) return;
        if (!ECConfig.TOOLTIP_EVERYWHERE.get() && !(player.containerMenu instanceof AnvilMenu)) return;

        ItemStack stack = event.getItemStack();
        int repairCost = stack.getBaseRepairCost();
        if (repairCost <= 0) return;
        int uses = AnvilCostUtil.hasAnvilCount(stack) ? AnvilCostUtil.getAnvilCount(stack) : AnvilCostUtil.vanillaAnvilCount(repairCost);

        Component line = Component.translatable(uses == 1 ? "tooltip.enchantmentcontrol.anvil_uses.singular" : "tooltip.enchantmentcontrol.anvil_uses", uses, repairCost).withStyle(ChatFormatting.DARK_GRAY);
        event.getToolTip().add(getLineAfterEnchantments(stack, event.getToolTip()), line);
    }

    private static int getLineAfterEnchantments(ItemStack stack, List<Component> tooltip) {
        ListTag enchantments = stack.is(Items.ENCHANTED_BOOK) ? EnchantedBookItem.getEnchantments(stack) : stack.getEnchantmentTags();
        if (enchantments.isEmpty()) return Math.min(1, tooltip.size());
        CompoundTag last = enchantments.getCompound(enchantments.size() - 1);
        Enchantment ench = ForgeRegistries.ENCHANTMENTS.getValue(EnchantmentHelper.getEnchantmentId(last));
        int index = ench == null ? -1 : tooltip.indexOf(ench.getFullname(EnchantmentHelper.getEnchantmentLevel(last)));
        return index < 0 ? Math.min(1, tooltip.size()) : index + 1;
    }
}
