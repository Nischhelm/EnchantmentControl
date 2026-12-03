package enchantmentcontrol.devtest;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Enchantment and item patterns that vanilla doesn't have. Vanilla patterns are covered by vanilla enchantments:
 * knockback (no overrides), sharpness/efficiency/unbreaking (canApply = X || super.canApply)
 */
@Mod.EventBusSubscriber(modid = ItemTypesTestMod.MODID)
public class TestContent {
    private static final EntityEquipmentSlot[] MAINHAND = {EntityEquipmentSlot.MAINHAND};

    private abstract static class TestEnchantment extends Enchantment {
        TestEnchantment(String name) {
            super(Rarity.COMMON, EnumEnchantmentType.WEAPON, MAINHAND);
            setRegistryName(ItemTypesTestMod.MODID, name);
            setName(name);
        }
    }

    /** Own table rules without super (SME style) */
    public static class TableOnlyDiamondSword extends TestEnchantment {
        TableOnlyDiamondSword() { super("table_only_diamond_sword"); }
        @Override public boolean canApplyAtEnchantingTable(ItemStack stack) { return stack.getItem() == Items.DIAMOND_SWORD; }
    }

    /** Table rules extending super */
    public static class TablePickaxeOrSuper extends TestEnchantment {
        TablePickaxeOrSuper() { super("table_pickaxe_or_super"); }
        @Override public boolean canApplyAtEnchantingTable(ItemStack stack) { return stack.getItem() instanceof ItemPickaxe || super.canApplyAtEnchantingTable(stack); }
    }

    /** Table check calls the anvil check, which has its own rules (Varied Commodities) */
    public static class TableCallsCanApply extends TestEnchantment {
        TableCallsCanApply() { super("table_calls_canapply_pickaxe"); }
        @Override public boolean canApplyAtEnchantingTable(ItemStack stack) { return this.canApply(stack); }
        @Override public boolean canApply(ItemStack stack) { return stack.getItem() instanceof ItemPickaxe; }
    }

    /** Anvil check calls the table check plus extra rules */
    public static class CanApplyCallsTable extends TestEnchantment {
        CanApplyCallsTable() { super("canapply_calls_table_or_stick"); }
        @Override public boolean canApply(ItemStack stack) { return this.canApplyAtEnchantingTable(stack) || stack.getItem() == Items.STICK; }
    }

    /** Modded item pretending to be a sword without extending ItemSword */
    public static class FakeSword extends Item {
        FakeSword() {
            setRegistryName(ItemTypesTestMod.MODID, "fake_sword");
            setMaxDamage(100);
            setMaxStackSize(1);
        }
        @Override public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
            return enchantment.type == EnumEnchantmentType.WEAPON || super.canApplyAtEnchantingTable(stack, enchantment);
        }
    }

    public static Item fakeSword;

    @SubscribeEvent
    public static void registerEnchantments(RegistryEvent.Register<Enchantment> event) {
        if (!ItemTypesTestMod.ACTIVE) return;
        event.getRegistry().registerAll(new TableOnlyDiamondSword(), new TablePickaxeOrSuper(), new TableCallsCanApply(), new CanApplyCallsTable());
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        if (!ItemTypesTestMod.ACTIVE) return;
        event.getRegistry().register(fakeSword = new FakeSword());
    }
}
