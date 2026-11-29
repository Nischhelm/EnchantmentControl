package enchantmentcontrol.mixin.etable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentScreen.class)
public abstract class EnchantmentScreenMixin_PreviewClue extends AbstractContainerScreen<EnchantmentMenu> {
    protected EnchantmentScreenMixin_PreviewClue(EnchantmentMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    /** Draws the clue instead of the random galactic text. The button row is derived from the text's y position */
    @WrapOperation(method = "renderBg", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawWordWrap(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/FormattedText;IIII)V"))
    private void ec$renderBg_previewClue(GuiGraphics graphics, Font font, FormattedText text, int x, int y, int width, int color, Operation<Void> original) {
        int row = (y - this.topPos - 16) / 19;
        if (row >= 0 && row < 3) {
            Enchantment clue = Enchantment.byId(this.menu.enchantClue[row]);
            if (clue != null) text = clue.getFullname(this.menu.levelClue[row]);
        }
        original.call(graphics, font, text, x, y, width, color);
    }
}
