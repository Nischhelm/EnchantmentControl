package enchantmentcontrol;

import com.mojang.logging.LogUtils;
import enchantmentcontrol.bloodanvil.BloodAnvil;
import enchantmentcontrol.config.ECConfig;
import enchantmentcontrol.config.EarlyConfig;
import enchantmentcontrol.config.enchantmentinfojsons.EnchantmentInfoConfigReader;
import enchantmentcontrol.config.provider.BlacklistConfigProvider;
import enchantmentcontrol.config.provider.IncompatibleConfigProvider;
import enchantmentcontrol.config.LangOverrides;
import enchantmentcontrol.config.provider.IdRemapProvider;
import enchantmentcontrol.config.provider.ItemTypeConfigProvider;
import enchantmentcontrol.config.provider.MobTypeConfigProvider;
import enchantmentcontrol.config.enchantmentinfojsons.EnchantmentInfoInferrerWriter;
import enchantmentcontrol.config.enchantmentinfojsons.EnchantmentInfoWriter;
import enchantmentcontrol.enchantment.JsonEnchantment;
import enchantmentcontrol.util.EnchantmentInfo;
import enchantmentcontrol.handler.AnvilUseTooltipHandler;
import enchantmentcontrol.handler.EnchantCountTooltipHandler;
import enchantmentcontrol.handler.InfinityHandler;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;

@Mod(EnchantmentControl.MODID)
public class EnchantmentControl {
    public static final String MODID = "enchantmentcontrol";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static volatile boolean loadingComplete = false;

    public EnchantmentControl() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ECConfig.SPEC, ECConfig.FILE_NAME);

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(EventPriority.LOWEST, this::onRegister);
        modBus.addListener(this::onLoadComplete);
        modBus.addListener(this::onConfigReload);

        // registries need to match between client and server, so this can't be changed without a restart
        if (EarlyConfig.getBoolean(BloodAnvil.ENABLED_PATH, true)) BloodAnvil.register(modBus);

        MinecraftForge.EVENT_BUS.addListener(InfinityHandler::onArrowNock);

        if (FMLEnvironment.dist == Dist.CLIENT)
        {
            MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, AnvilUseTooltipHandler::onItemTooltip);
            MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, EnchantCountTooltipHandler::onItemTooltip);
            // names and descriptions get read again on every resource reload (F3+T)
            modBus.addListener((RegisterClientReloadListenersEvent event) -> event.registerReloadListener((ResourceManagerReloadListener) manager -> LangOverrides.reload()));
        }

        EnchantmentInfoConfigReader.read();
    }

    // lowest so all other mods already registered their enchantments
    private void onRegister(RegisterEvent event) {
        // common config is only loaded after registration
        if (!EarlyConfig.getBoolean(ECConfig.CREATE_ENCHANTMENTS_PATH, false)) return;
        event.register(Registries.ENCHANTMENT, helper -> {
            for (EnchantmentInfo info : EnchantmentInfo.getAll()) {
                ResourceLocation id = new ResourceLocation(info.id);
                if (ForgeRegistries.ENCHANTMENTS.containsKey(id)) continue;
                LOGGER.info("Registering custom enchantment {}", info.id);
                helper.register(id, new JsonEnchantment(info));
            }
        });
    }

    private void onLoadComplete(FMLLoadCompleteEvent event) {
        event.enqueueWork(() -> {
            EnchantmentInfoConfigReader.applyManualOverrides();
            EnchantmentInfo.linkEnchantments();

            if (ECConfig.PRINT_INFERRED.get()) {
                EnchantmentInfoInferrerWriter.printInferred();
                ECConfig.PRINT_INFERRED.set(false);
            }
            if (ECConfig.PRINT_LOADED.get()) EnchantmentInfoWriter.printLoaded();

            if (ECConfig.PRINT_INCOMPATS.get()) {
                IncompatibleConfigProvider.printDefaultIncompatibilities();
                ECConfig.PRINT_INCOMPATS.set(false);
            }
            IncompatibleConfigProvider.reload();

            if (ECConfig.PRINT_TYPES.get()) {
                ItemTypeConfigProvider.printDefaultItemTypes();
                if (ECConfig.PRINT_TYPE_BLACKLISTS.get()) ItemTypeConfigProvider.printBlacklists();
                ECConfig.PRINT_TYPES.set(false);
            }
            ItemTypeConfigProvider.reload();
            BlacklistConfigProvider.reload();
            MobTypeConfigProvider.reload();
            IdRemapProvider.reload();
            if (FMLEnvironment.dist == Dist.CLIENT) LangOverrides.writeTemplates();

            ECConfig.SPEC.save();
            loadingComplete = true;
        });
    }

    private void onConfigReload(ModConfigEvent.Reloading event) {
        if (!event.getConfig().getModId().equals(MODID) || !loadingComplete) return;
        ECConfig.onReload();
    }
}
