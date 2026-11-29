package enchantmentcontrol.bloodanvil;

import enchantmentcontrol.EnchantmentControl;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

/** A block similar to the anvil which moves enchantments from one item to another */
public class BloodAnvil {
    public static final List<String> ENABLED_PATH = List.of("anvil", "bloodAnvil", "enabled");

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, EnchantmentControl.MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, EnchantmentControl.MODID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, EnchantmentControl.MODID);

    public static final RegistryObject<Block> BLOCK = BLOCKS.register("blood_anvil", () -> new BloodAnvilBlock(BlockBehaviour.Properties.copy(Blocks.ANVIL)));
    public static final RegistryObject<Item> ITEM = ITEMS.register("blood_anvil", () -> new BlockItem(BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<MenuType<BloodAnvilMenu>> MENU = MENUS.register("blood_anvil", () -> IForgeMenuType.create((id, inventory, buf) -> new BloodAnvilMenu(id, inventory)));

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        MENUS.register(modBus);
        modBus.addListener(BloodAnvil::onBuildCreativeTab);
        if (FMLEnvironment.dist == Dist.CLIENT) modBus.addListener(BloodAnvilScreen::onClientSetup);
    }

    private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) event.accept(ITEM);
    }
}
