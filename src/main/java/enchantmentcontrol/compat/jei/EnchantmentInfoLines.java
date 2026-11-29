package enchantmentcontrol.compat.jei;

import enchantmentcontrol.config.ECConfig;
import enchantmentcontrol.config.provider.ItemTypeConfigProvider;
import enchantmentcontrol.mixin.EnchantmentAccessor;
import enchantmentcontrol.util.AnvilCostUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/** The info lines the JEI plugin shows for an enchantment at a level, without JEI classes */
public class EnchantmentInfoLines {
    private static final List<String> BODY = List.of("HEAD", "CHEST", "LEGS", "FEET");
    private static final List<String> HANDS = List.of("MAINHAND", "OFFHAND");

    /** @param hasTranslation whether a lang key exists, used for the optional description */
    public static List<Component> create(Enchantment ench, int lvl, Predicate<String> hasTranslation) {
        List<Component> lines = new ArrayList<>();
        ResourceLocation id = ForgeRegistries.ENCHANTMENTS.getKey(ench);

        if (ECConfig.JEI_RARITY.get()) {
            // enchantment rarities are ordered like item rarities
            ChatFormatting color = Rarity.values()[Math.min(ench.getRarity().ordinal(), Rarity.values().length - 1)].color;
            MutableComponent line = Component.literal(ench.getRarity().name()).withStyle(color);
            if (ench.isTreasureOnly()) line.append(" ").append(Component.translatable("jei.enchantmentcontrol.treasure").withStyle(ChatFormatting.DARK_PURPLE));
            if (ench.isCurse()) line.append(" ").append(Component.translatable("jei.enchantmentcontrol.curse").withStyle(ChatFormatting.RED));
            lines.add(line);
            lines.add(CommonComponents.EMPTY);
        }

        if (ECConfig.JEI_INCOMPATIBLE.get()) {
            List<Component> incompatible = new ArrayList<>();
            for (Enchantment other : ForgeRegistries.ENCHANTMENTS)
                if (other != ench && !ench.isCompatibleWith(other)) incompatible.add(Component.translatable(other.getDescriptionId()));
            if (!incompatible.isEmpty()) lines.add(Component.translatable("jei.enchantmentcontrol.incompatible", join(incompatible)));
        }

        if (ECConfig.JEI_ITEM_TYPES.get()) {
            List<String> general = ItemTypeConfigProvider.getTypeNames(ench, false);
            List<String> anvil = ItemTypeConfigProvider.getTypeNames(ench, true);
            if (!general.isEmpty()) lines.add(Component.translatable("jei.enchantmentcontrol.item_types", gray(String.join(", ", general))));
            if (!anvil.isEmpty()) lines.add(Component.translatable("jei.enchantmentcontrol.item_types.anvil", gray(String.join(", ", anvil))));
        }

        if (ECConfig.JEI_SLOTS.get()) {
            Set<String> slots = new LinkedHashSet<>(Arrays.stream(((EnchantmentAccessor) ench).ec$getSlots()).map(EquipmentSlot::name).toList());
            if (slots.containsAll(BODY)) {
                BODY.forEach(slots::remove);
                slots.add("BODY");
            }
            if (slots.containsAll(HANDS)) {
                HANDS.forEach(slots::remove);
                slots.add("HANDS");
            }
            if (!slots.isEmpty()) lines.add(Component.translatable("jei.enchantmentcontrol.slots", gray(String.join(", ", slots))));
        }

        lines.add(CommonComponents.EMPTY);

        if (ECConfig.JEI_PRICE.get()) {
            int xpBook = lvl * AnvilCostUtil.getRarityMultiplier(ench.getRarity(), true);
            int xpItem = lvl * AnvilCostUtil.getRarityMultiplier(ench.getRarity(), false);
            // librarian price: 2 + random(5 + 10 * lvl) + 3 * lvl, doubled for treasure
            int minEmeralds = 2 + 3 * lvl;
            int maxEmeralds = 6 + 13 * lvl;
            if (ench.isTreasureOnly()) {
                minEmeralds *= 2;
                maxEmeralds *= 2;
            }
            String xp = xpBook == xpItem ? String.valueOf(xpBook) : xpBook + "/" + xpItem;
            lines.add(Component.translatable("jei.enchantmentcontrol.price", gray(xp),
                    Component.literal(String.valueOf(Mth.clamp(minEmeralds, 1, 64))).withStyle(ChatFormatting.DARK_GREEN),
                    Component.literal(String.valueOf(Mth.clamp(maxEmeralds, 1, 64))).withStyle(ChatFormatting.DARK_GREEN)));
        }

        if (ECConfig.JEI_ENCHANTABILITY.get()) {
            int min = ench.getMinCost(lvl);
            int maxActual = ench.getMaxCost(lvl);
            // above the min cost of the next lvl, the next lvl is rolled instead
            int max = lvl >= ench.getMaxLevel() ? maxActual : Math.min(maxActual, ench.getMinCost(lvl + 1) - 1);
            if (max < min) lines.add(Component.translatable("jei.enchantmentcontrol.enchantability.broken").withStyle(ChatFormatting.RED));
            else if (max != maxActual) lines.add(Component.translatable("jei.enchantmentcontrol.enchantability", gray(min + " - " + max), Component.literal(String.valueOf(maxActual))));
            else lines.add(Component.translatable("jei.enchantmentcontrol.enchantability.normal", gray(min + " - " + max)));
        }

        if (ECConfig.JEI_ID.get() && id != null) lines.add(gray(id.toString()));

        if (ECConfig.JEI_DESCRIPTION.get() && id != null) {
            String key = "enchantment." + id.getNamespace() + "." + id.getPath() + ".desc";
            if (hasTranslation.test(key)) {
                lines.add(CommonComponents.EMPTY);
                lines.add(Component.translatable(key).withStyle(ChatFormatting.DARK_GRAY));
            }
        }

        if (lines.stream().allMatch(line -> line.getString().isEmpty())) return List.of();
        lines.add(0, ench.getFullname(lvl));
        return lines;
    }

    private static MutableComponent gray(String text) {
        return Component.literal(text).withStyle(ChatFormatting.DARK_GRAY);
    }

    private static MutableComponent join(List<Component> parts) {
        MutableComponent out = Component.empty().withStyle(ChatFormatting.DARK_GRAY);
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) out.append(", ");
            out.append(parts.get(i));
        }
        return out;
    }
}
