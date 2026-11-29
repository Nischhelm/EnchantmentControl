package enchantmentcontrol.bloodanvil;

import enchantmentcontrol.EnchantmentControl;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class BloodAnvilScreen extends ItemCombinerScreen<BloodAnvilMenu> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(EnchantmentControl.MODID, "textures/gui/container/blood_anvil.png");

    public BloodAnvilScreen(BloodAnvilMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, TEXTURE);
        this.titleLabelX = 60;
    }

    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(BloodAnvil.MENU.get(), BloodAnvilScreen::new));
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        int cost = this.menu.getCost();
        if (cost <= 0 || !this.menu.getSlot(2).hasItem()) return;

        int color = this.menu.getSlot(2).mayPickup(this.minecraft.player) ? 8453920 : 16736352;
        Component text = Component.translatable("container.enchantmentcontrol.blood_anvil.cost", cost);
        int x = this.imageWidth - 8 - this.font.width(text) - 2;
        graphics.fill(x - 2, 67, this.imageWidth - 8, 79, 1325400064);
        graphics.drawString(this.font, text, x, 69, color);
    }

    @Override
    protected void renderErrorIcon(GuiGraphics graphics, int x, int y) {
        if ((this.menu.getSlot(0).hasItem() || this.menu.getSlot(1).hasItem()) && !this.menu.getSlot(this.menu.getResultSlot()).hasItem())
            graphics.blit(TEXTURE, x + 99, y + 45, this.imageWidth, 0, 28, 21);
    }
}
