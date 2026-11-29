package enchantmentcontrol.compat.jei;

import enchantmentcontrol.EnchantmentControl;
import enchantmentcontrol.config.ECConfig;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/** Adds info about each enchantment to its enchanted books in JEI */
@JeiPlugin
public class EnchantmentInfoJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(EnchantmentControl.MODID, "enchantment_info");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (!ECConfig.JEI_ENABLED.get()) return;
        Language language = Language.getInstance();
        for (Enchantment ench : ForgeRegistries.ENCHANTMENTS) {
            for (int lvl = ench.getMinLevel(); lvl <= ench.getMaxLevel(); lvl++) {
                List<Component> info = EnchantmentInfoLines.create(ench, lvl, language::has);
                if (info.isEmpty()) continue;
                ItemStack book = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(ench, lvl));
                registration.addIngredientInfo(book, VanillaTypes.ITEM_STACK, info.toArray(new Component[0]));
            }
        }
    }
}
