package enchantmentcontrol.config.enchantmentinfojsons;

import enchantmentcontrol.EnchantmentControl;
import enchantmentcontrol.config.ECConfig;
import enchantmentcontrol.mixin.EnchantmentAccessor;
import enchantmentcontrol.util.EnchantmentInfo;
import enchantmentcontrol.util.MaxEnchantabilityMode;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Builds EnchantmentInfos by inspecting the registered enchantments and writes them to file as an approximate starting point.
 */
public class EnchantmentInfoInferrerWriter {
    public static void printInferred() {
        List<EnchantmentInfo> infos = new ArrayList<>();
        for (Enchantment ench : ForgeRegistries.ENCHANTMENTS) {
            EnchantmentInfo info = infer(ench);
            if (info != null) infos.add(info);
        }
        EnchantmentInfoWriter.writeAll(infos, EnchantmentInfoConfigReader.baseDir().resolve("inferred-inactive"));

        // one empty folder per mod in /enchantments/
        for (String modId : infos.stream().map(info -> info.modId).distinct().toList()) {
            try {
                Files.createDirectories(EnchantmentInfoConfigReader.enchantmentsDir().resolve(modId));
            } catch (IOException e) {
                EnchantmentControl.LOGGER.warn("Could not create enchantment folder for {}", modId, e);
            }
        }
    }

    public static @Nullable EnchantmentInfo infer(Enchantment ench) {
        ResourceLocation key = ForgeRegistries.ENCHANTMENTS.getKey(ench);
        if (key == null) return null;

        EnchantmentInfo info = new EnchantmentInfo(key.toString());
        info.rarity = ench.getRarity();
        info.maxLvl = ench.getMaxLevel();
        info.isCurse = ench.isCurse();
        info.isTreasure = ench.isTreasureOnly();

        if (ECConfig.PRINT_INFERRED_EXPANDED.get()) {
            info.minLvl = ench.getMinLevel();
            info.isAllowedOnBooks = ench.isAllowedOnBooks();
            info.isTradeable = ench.isTradeable();
            info.isDiscoverable = ench.isDiscoverable();
            info.ench = probeEnchantability(ench, key);
            info.slots = Arrays.asList(((EnchantmentAccessor) ench).ec$getSlots());
            info.category = ench.category.name();
        }

        // only unusual colors, not the default gray or red for curses
        ChatFormatting color = probeDisplayColor(ench, key);
        if (color != ChatFormatting.GRAY && !(ench.isCurse() && color == ChatFormatting.RED)) info.displayColor = color;

        return info;
    }

    private static @Nullable ChatFormatting probeDisplayColor(Enchantment ench, ResourceLocation key) {
        try {
            TextColor color = ench.getFullname(1).getStyle().getColor();
            return color == null ? null : ChatFormatting.getByName(color.serialize());
        } catch (Throwable t) {
            EnchantmentControl.LOGGER.warn("Failed to probe display color for {}", key);
            return null;
        }
    }

    private static @Nullable EnchantmentInfo.EnchantabilityCalc probeEnchantability(Enchantment ench, ResourceLocation key) {
        try {
            int[] min = new int[3];
            int[] max = new int[3];
            for (int i = 0; i <= 2; i++) {
                min[i] = ench.getMinCost(i);
                max[i] = ench.getMaxCost(i);
            }

            int minEnch = min[1];
            int lvlSpan = min[2] - min[1];
            if (min[1] - min[0] != lvlSpan) {
                EnchantmentControl.LOGGER.warn("Enchantability for {} has inconsistent lvlSpan behavior that can't be copied to a json, won't infer", key);
                return null;
            }

            int range = 0;
            MaxEnchantabilityMode mode = null;

            if (max[2] == max[1] && max[1] == max[0]) {
                if (ench.getMaxLevel() != ench.getMinLevel()) {
                    mode = MaxEnchantabilityMode.CONST;
                    range = max[0];
                } else {
                    // single lvl enchants might not have a range defined, NORMAL behaves best if someone raises the max lvl
                    mode = MaxEnchantabilityMode.NORMAL;
                    range = max[1] - min[1];
                }
            } else if (max[2] - max[1] == max[1] - max[0]) {
                int d0 = max[0] - min[0], d1 = max[1] - min[1], d2 = max[2] - min[2];
                int dd0 = max[0] - 1, dd1 = max[1] - 11, dd2 = max[2] - 21;
                if (d0 == d1 && d1 == d2) {
                    mode = MaxEnchantabilityMode.NORMAL;
                    range = d0;
                } else if (dd0 == dd1 && dd1 == dd2) {
                    mode = MaxEnchantabilityMode.SUPER;
                    range = dd0;
                }
            }

            if (mode == null) {
                EnchantmentControl.LOGGER.warn("Enchantability for {} has inconsistent maxEnch behavior that can't be copied to a json, won't infer", key);
                return null;
            }
            return new EnchantmentInfo.EnchantabilityCalc(minEnch, lvlSpan, range, mode);
        } catch (Throwable t) {
            return null;
        }
    }
}
