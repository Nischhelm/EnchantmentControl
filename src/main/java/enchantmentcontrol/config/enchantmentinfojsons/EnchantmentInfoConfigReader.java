package enchantmentcontrol.config.enchantmentinfojsons;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import enchantmentcontrol.EnchantmentControl;
import enchantmentcontrol.util.EnchantmentInfo;
import enchantmentcontrol.util.mixinwrapper.IEnchantmentPropertySetter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public class EnchantmentInfoConfigReader {
    public static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(EnchantmentInfo.class, new EnchantmentInfoDeserialiser())
            .setPrettyPrinting()
            .create();

    public static Path baseDir() {
        return FMLPaths.CONFIGDIR.get().resolve(EnchantmentControl.MODID);
    }

    public static Path enchantmentsDir() {
        return baseDir().resolve("enchantments");
    }

    /** Reads config/enchantmentcontrol/enchantments/modid/enchid.json */
    public static void read() {
        Path dir = enchantmentsDir();
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            EnchantmentControl.LOGGER.warn("Could not create {}", dir, e);
            return;
        }

        List<Path> files;
        try (Stream<Path> paths = Files.walk(dir)) {
            files = paths.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".json")).sorted().toList();
        } catch (IOException e) {
            EnchantmentControl.LOGGER.warn("Reading enchantment jsons failed", e);
            return;
        }

        for (Path file : files) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                EnchantmentInfo info = GSON.fromJson(reader, EnchantmentInfo.class);
                if (info == null) EnchantmentControl.LOGGER.warn("Skipping invalid enchantment json: {}", file);
                else EnchantmentInfo.register(info);
            } catch (Exception e) {
                EnchantmentControl.LOGGER.warn("Failed reading enchantment json: {}", file, e);
            }
        }
    }

    /** Rarity, slots and category are final fields, so they get set once all enchantments are registered */
    public static void applyManualOverrides() {
        for (EnchantmentInfo info : EnchantmentInfo.getAll()) {
            if (info.rarity == null && info.slots == null && info.category == null) continue;
            Enchantment ench = ForgeRegistries.ENCHANTMENTS.getValue(new ResourceLocation(info.id));
            if (ench == null) continue;
            IEnchantmentPropertySetter setter = (IEnchantmentPropertySetter) ench;
            if (info.rarity != null) setter.ec$setRarity(info.rarity);
            if (info.slots != null) setter.ec$setSlots(info.slots.toArray(new EquipmentSlot[0]));
            if (info.category != null) {
                EnchantmentCategory category = info.getCategory();
                if (category == null) EnchantmentControl.LOGGER.warn("Unknown category {} in json for {}", info.category, info.id);
                else setter.ec$setCategory(category);
            }
        }
    }
}
