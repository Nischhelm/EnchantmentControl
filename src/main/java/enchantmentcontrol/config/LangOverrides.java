package enchantmentcontrol.config;

import enchantmentcontrol.EnchantmentControl;
import enchantmentcontrol.config.enchantmentinfojsons.EnchantmentInfoConfigReader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Enchantment names and descriptions from config/enchantmentcontrol/names.txt and descriptions.txt, used on top of the lang files on the client.
 * Lines look like modid:enchid=text
 */
public class LangOverrides {
    private static volatile Map<String, String> overrides = Map.of();

    public static Path namesFile() {
        return EnchantmentInfoConfigReader.baseDir().resolve("names.txt");
    }

    public static Path descriptionsFile() {
        return EnchantmentInfoConfigReader.baseDir().resolve("descriptions.txt");
    }

    public static void reload() {
        Map<String, String> map = new HashMap<>();
        read(namesFile(), "", map);
        read(descriptionsFile(), ".desc", map);
        overrides = map;
    }

    private static void read(Path file, String keySuffix, Map<String, String> out) {
        if (!Files.exists(file)) return;
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String[] split = line.split("=", 2);
                if (split.length < 2 || split[1].trim().isEmpty()) continue;
                ResourceLocation id = ResourceLocation.tryParse(split[0].trim());
                if (id == null) continue;
                out.put("enchantment." + id.getNamespace() + "." + id.getPath() + keySuffix, split[1].trim());
            }
        } catch (IOException e) {
            EnchantmentControl.LOGGER.warn("Could not read {}", file, e);
        }
    }

    /** Text for the lang key, null if it isn't overridden */
    public static String get(String key) {
        return overrides.get(key);
    }

    /** Creates both files with an empty line per enchantment, if they don't exist yet */
    public static void writeTemplates() {
        List<String> lines = new ArrayList<>();
        for (Enchantment ench : ForgeRegistries.ENCHANTMENTS) lines.add(ForgeRegistries.ENCHANTMENTS.getKey(ench) + "=");
        for (Path file : List.of(namesFile(), descriptionsFile())) {
            if (Files.exists(file)) continue;
            try {
                Files.createDirectories(file.getParent());
                Files.write(file, lines, StandardCharsets.UTF_8);
            } catch (IOException e) {
                EnchantmentControl.LOGGER.warn("Could not write {}", file, e);
            }
        }
    }
}
