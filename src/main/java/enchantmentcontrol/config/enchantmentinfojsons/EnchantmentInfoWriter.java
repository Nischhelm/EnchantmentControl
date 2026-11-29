package enchantmentcontrol.config.enchantmentinfojsons;

import enchantmentcontrol.EnchantmentControl;
import enchantmentcontrol.util.EnchantmentInfo;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Comparator;
import java.util.stream.Stream;

public class EnchantmentInfoWriter {
    public static void printLoaded() {
        writeAll(EnchantmentInfo.getAll(), EnchantmentInfoConfigReader.baseDir().resolve("loaded"));
    }

    /** Writes one file per enchantment into dir/modid/enchid.json, replacing everything that was in dir */
    public static void writeAll(Collection<EnchantmentInfo> infos, Path dir) {
        try {
            clearDirectory(dir);
            Files.createDirectories(dir);
        } catch (IOException e) {
            EnchantmentControl.LOGGER.warn("Could not prepare {}", dir, e);
            return;
        }

        for (EnchantmentInfo info : infos) {
            Path file = dir.resolve(info.modId).resolve(info.enchId + ".json");
            try {
                Files.createDirectories(file.getParent());
                try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                    EnchantmentInfoConfigReader.GSON.toJson(info, EnchantmentInfo.class, writer);
                }
            } catch (IOException e) {
                EnchantmentControl.LOGGER.warn("Writing enchantment info for {} failed", info.id, e);
            }
        }
    }

    private static void clearDirectory(Path dir) throws IOException {
        if (!Files.isDirectory(dir)) return;
        try (Stream<Path> paths = Files.walk(dir)) {
            for (Path p : paths.sorted(Comparator.reverseOrder()).toList())
                if (!p.equals(dir)) Files.delete(p);
        }
    }
}
