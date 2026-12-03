package enchantmentcontrol.devtest;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;

/**
 * Dev-only mod (source set "devtest", never in the jar) testing item type applicability.
 * Only active with ./gradlew runServer -PdevTest, which compares against src/devtest/itemtypes_expected.txt and exits with code 1 on differences.
 * ./gradlew runServer -PupdateExpected rewrites that file instead.
 */
@Mod(modid = ItemTypesTestMod.MODID, name = "EnchantmentControl Dev Tests", version = "1", dependencies = "required-after:enchantmentcontrol")
public class ItemTypesTestMod {
    public static final String MODID = "ectest";
    public static final boolean ACTIVE = Boolean.getBoolean("ectest.run");

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        if (ACTIVE) ItemTypesTest.run();
    }
}
