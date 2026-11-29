package enchantmentcontrol.bloodanvil;

import enchantmentcontrol.config.ECConfig;
import enchantmentcontrol.util.AnvilCostUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Moves the enchantments of the left item onto the right item, the left item is consumed */
public class BloodAnvilMenu extends ItemCombinerMenu {
    private final DataSlot cost = DataSlot.standalone();

    public BloodAnvilMenu(int id, Inventory inventory) {
        this(id, inventory, ContainerLevelAccess.NULL);
    }

    public BloodAnvilMenu(int id, Inventory inventory, ContainerLevelAccess access) {
        super(BloodAnvil.MENU.get(), id, inventory, access);
        this.addDataSlot(this.cost);
    }

    public int getCost() {
        return this.cost.get();
    }

    @Override
    protected ItemCombinerMenuSlotDefinition createInputSlotDefinitions() {
        return ItemCombinerMenuSlotDefinition.create()
                .withSlot(0, 27, 47, stack -> true)
                .withSlot(1, 76, 47, stack -> true)
                .withResultSlot(2, 134, 47)
                .build();
    }

    @Override
    protected boolean isValidBlock(BlockState state) {
        return state.is(BloodAnvil.BLOCK.get());
    }

    @Override
    protected boolean mayPickup(Player player, boolean hasItem) {
        return (player.getAbilities().instabuild || player.experienceLevel >= this.cost.get()) && this.cost.get() > 0 && hasItem;
    }

    @Override
    protected void onTake(Player player, ItemStack stack) {
        if (!player.getAbilities().instabuild) player.giveExperienceLevels(-this.cost.get());
        this.inputSlots.setItem(0, ItemStack.EMPTY);
        this.inputSlots.setItem(1, ItemStack.EMPTY);
        this.cost.set(0);

        // the blood anvil breaks on every use
        this.access.execute((level, pos) -> {
            if (!player.getAbilities().instabuild && level.getBlockState(pos).is(BloodAnvil.BLOCK.get())) {
                level.removeBlock(pos, false);
                level.levelEvent(1029, pos, 0);
            } else {
                level.levelEvent(1030, pos, 0);
            }
        });
    }

    /** Runs on client and server, so different configs can desync */
    @Override
    public void createResult() {
        this.cost.set(0);
        this.resultSlots.setItem(0, ItemStack.EMPTY);

        ItemStack left = this.inputSlots.getItem(0);
        ItemStack right = this.inputSlots.getItem(1);
        if (left.isEmpty() || right.isEmpty()) return;

        boolean isBook = right.is(Items.BOOK) || right.is(Items.ENCHANTED_BOOK);
        if (isBook && !ECConfig.BLOOD_ANVIL_ALLOW_BOOKS.get()) return;

        ResourceLocation rightId = ForgeRegistries.ITEMS.getKey(right.getItem());
        boolean listed = rightId != null && ECConfig.BLOOD_ANVIL_BLACKLIST.get().contains(rightId.toString());
        if (listed != ECConfig.BLOOD_ANVIL_AS_WHITELIST.get()) return;

        Map<Enchantment, Integer> enchsLeft = EnchantmentHelper.getEnchantments(left);
        if (enchsLeft.isEmpty()) return;

        Map<Enchantment, Integer> enchsRight = EnchantmentHelper.getEnchantments(right);
        if (!enchsRight.isEmpty() && !ECConfig.BLOOD_ANVIL_ALLOW_ENCHANTED.get()) return;
        Map<Enchantment, Integer> enchsOut = new LinkedHashMap<>(enchsRight);

        boolean changed = false;
        int totalCost = 0;

        // reversed, so of mutually exclusive enchantments on the original item the topmost one gets moved
        List<Map.Entry<Enchantment, Integer>> entries = new ArrayList<>(enchsLeft.entrySet());
        Collections.reverse(entries);

        for (Map.Entry<Enchantment, Integer> entry : entries) {
            Enchantment ench = entry.getKey();
            int lvl = entry.getValue();

            // books can hold any enchantment
            if (!isBook && !ECConfig.BLOOD_ANVIL_ALLOW_UNAPPLICABLE.get() && !ench.canEnchant(right)) continue;
            if (!ECConfig.BLOOD_ANVIL_ALLOW_EXCLUSIVE_TARGET.get() && !areAllCompatible(ench, enchsRight.keySet())) continue;
            if (!ECConfig.BLOOD_ANVIL_ALLOW_EXCLUSIVE_ORIGINAL.get() && !areAllCompatible(ench, enchsLeft.keySet())) {
                // one of the mutually exclusive ones is allowed to move
                enchsLeft.remove(ench);
                continue;
            }

            if (!ECConfig.BLOOD_ANVIL_ALLOW_ILLEGAL_LEVELS.get()) lvl = Mth.clamp(lvl, ench.getMinLevel(), ench.getMaxLevel());
            // keeps the bigger one if it's already on the target
            if (enchsOut.containsKey(ench)) lvl = Math.max(lvl, enchsOut.get(ench));

            totalCost += lvl * AnvilCostUtil.getRarityMultiplier(ench.getRarity(), isBook);
            enchsOut.put(ench, lvl);
            changed = true;
        }
        if (!changed) return;

        ItemStack out = right.is(Items.BOOK) ? new ItemStack(Items.ENCHANTED_BOOK) : right.copy();
        if (right.is(Items.BOOK) && right.getTag() != null) out.setTag(right.getTag().copy());
        EnchantmentHelper.setEnchantments(enchsOut, out);

        if (ECConfig.BLOOD_ANVIL_MOVE_PENALTY.get()) {
            out.setRepairCost(AnvilCostUtil.combineCosts(left.getBaseRepairCost(), right.getBaseRepairCost()));
            AnvilCostUtil.setAnvilCount(out, AnvilCostUtil.combineCounts(AnvilCostUtil.getAnvilCount(left), AnvilCostUtil.getAnvilCount(right)));
        }

        this.resultSlots.setItem(0, out);
        this.cost.set(ECConfig.BLOOD_ANVIL_DYNAMIC_COST.get() ? totalCost : ECConfig.BLOOD_ANVIL_COST.get());
        this.broadcastChanges();
    }

    private static boolean areAllCompatible(Enchantment ench, Collection<Enchantment> others) {
        for (Enchantment other : others)
            if (other != ench && !ench.isCompatibleWith(other)) return false;
        return true;
    }
}
