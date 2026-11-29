package enchantmentcontrol.util;

import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Overridden properties of one enchantment. A null property is left as the enchantment defines it.
 */
public class EnchantmentInfo {
    // -------- STATIC LOOKUP --------

    private static final Map<String, EnchantmentInfo> byId = new LinkedHashMap<>();
    private static volatile Map<Enchantment, EnchantmentInfo> byEnchantment = null;

    public static @Nullable EnchantmentInfo get(String id) {
        return byId.get(id);
    }

    public static @Nullable EnchantmentInfo get(Enchantment ench) {
        Map<Enchantment, EnchantmentInfo> linked = byEnchantment;
        if (linked != null) return linked.get(ench);
        ResourceLocation key = ForgeRegistries.ENCHANTMENTS.getKey(ench);
        return key == null ? null : byId.get(key.toString());
    }

    public static Collection<EnchantmentInfo> getAll() {
        return byId.values();
    }

    public static void register(EnchantmentInfo info) {
        byId.put(info.id, info);
    }

    /** Builds the fast enchantment object lookup. Needs all enchantments to be registered */
    public static void linkEnchantments() {
        Map<Enchantment, EnchantmentInfo> linked = new IdentityHashMap<>();
        for (Enchantment ench : ForgeRegistries.ENCHANTMENTS) {
            ResourceLocation key = ForgeRegistries.ENCHANTMENTS.getKey(ench);
            EnchantmentInfo info = key == null ? null : byId.get(key.toString());
            if (info != null) linked.put(ench, info);
        }
        byEnchantment = linked;
    }

    // -------- PROPERTIES --------

    public final String id;
    public final String modId;
    public final String enchId;

    public Enchantment.Rarity rarity;
    public String category;
    public List<EquipmentSlot> slots;

    public Boolean isTreasure;
    public Boolean isCurse;
    public Boolean isAllowedOnBooks;
    public Boolean isTradeable;
    public Boolean isDiscoverable;

    public Integer minLvl;
    public Integer maxLvl;
    public EnchantabilityCalc ench;

    public ChatFormatting displayColor;

    public EnchantmentInfo(@Nonnull String id) {
        this.id = id;
        int split = id.indexOf(':');
        this.modId = split < 0 ? "minecraft" : id.substring(0, split).trim();
        this.enchId = id.substring(split + 1).trim();
    }

    public static class EnchantabilityCalc {
        public final int minEnch;
        public final int lvlSpan;
        public final int range;
        public final MaxEnchantabilityMode mode;

        public EnchantabilityCalc(int minEnch, int lvlSpan, int range, @Nullable MaxEnchantabilityMode mode) {
            this.minEnch = minEnch;
            this.lvlSpan = lvlSpan;
            this.range = range;
            this.mode = mode == null ? MaxEnchantabilityMode.NORMAL : mode;
        }

        public int getMinEnch(int lvl) {
            return minEnch + lvlSpan * (lvl - 1);
        }

        public int getMaxEnch(int lvl) {
            return mode.getMaxEnch(lvl, getMinEnch(lvl), range);
        }
    }

    /** The category this info sets, null if none is set or it doesn't exist */
    public @Nullable EnchantmentCategory getCategory() {
        if (category == null) return null;
        for (EnchantmentCategory cat : EnchantmentCategory.values())
            if (cat.name().equals(category)) return cat;
        return null;
    }
}
