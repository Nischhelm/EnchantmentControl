package enchantmentcontrol;

import com.mojang.logging.LogUtils;
import enchantmentcontrol.prototype.TestEnchantment;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

@Mod(EnchantmentControl.MODID)
public class EnchantmentControl {
    public static final String MODID = "enchantmentcontrol";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister<Enchantment> ENCHANTMENTS = DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, MODID);
    static {
        ENCHANTMENTS.register("test", TestEnchantment::new);
    }

    public EnchantmentControl() {
        ENCHANTMENTS.register(FMLJavaModLoadingContext.get().getModEventBus());
        MinecraftForge.EVENT_BUS.addListener(this::onServerStarted);
    }

    private void onServerStarted(ServerStartedEvent event) {
        Enchantment test = ForgeRegistries.ENCHANTMENTS.getValue(new net.minecraft.resources.ResourceLocation(MODID, "test"));
        ((enchantmentcontrol.util.mixinwrapper.IEnchantmentPropertySetter) test).ec$setRarity(Enchantment.Rarity.VERY_RARE);
        for (Enchantment ench : ForgeRegistries.ENCHANTMENTS) {
            enchantmentcontrol.util.mixinwrapper.IOriginalEnchantmentProperties orig = (enchantmentcontrol.util.mixinwrapper.IOriginalEnchantmentProperties) ench;
            LOGGER.info("[ECTEST] {} ({}) maxLvl={} rarity={} (orig {}) category={} (orig {})", ForgeRegistries.ENCHANTMENTS.getKey(ench), ench.getClass().getName(), ench.getMaxLevel(),
                    ench.getRarity(), orig.ec$getOriginalRarity(), ench.category, orig.ec$getOriginalCategory());
        }
        if (Boolean.getBoolean("enchantmentcontrol.prototypeHalt"))
            Runtime.getRuntime().halt(0);
    }
}
