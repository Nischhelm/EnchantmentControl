package enchantmentcontrol.core;

import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.fml.loading.moddiscovery.ModFileInfo;
import net.minecraftforge.forgespi.language.ModFileScanData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.spongepowered.asm.mixin.Mixin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Finds all subclasses of Enchantment in the loaded mod files (including Minecraft itself) using FML's scan data, without loading them.
 */
public final class EnchantmentSubclassScanner {
    private static final Logger LOGGER = LogManager.getLogger("EnchantmentControl");
    private static final String ENCHANTMENT = "net/minecraft/world/item/enchantment/Enchantment";
    private static final String PLACEHOLDER = "enchantmentcontrol/core/EnchantmentTargetsPlaceholder";
    private static final String MIXIN_DESC = Type.getDescriptor(Mixin.class);

    private EnchantmentSubclassScanner() {}

    public static List<String> scan() {
        long start = System.currentTimeMillis();
        Map<String, String> superClasses = new HashMap<>();
        Map<String, ModFileInfo> owners = new HashMap<>();
        // getScanResult blocks until FML's background scan of that file is done
        for (ModFileInfo modFile : LoadingModList.get().getModFiles()) {
            for (ModFileScanData.ClassData data : modFile.getFile().getScanResult().getClasses()) {
                String name = data.clazz().getInternalName();
                superClasses.put(name, data.parent() == null ? null : data.parent().getInternalName());
                owners.put(name, modFile);
            }
        }

        Map<String, Boolean> isSubclass = new HashMap<>();
        List<String> targets = new ArrayList<>();
        for (String name : superClasses.keySet()) {
            if (name.equals(PLACEHOLDER)) continue;
            if (!extendsEnchantment(name, superClasses, isSubclass)) continue;
            if (isMixin(owners.get(name).getFile().findResource(name + ".class"))) continue;
            targets.add(name.replace('/', '.'));
        }

        LOGGER.info("Found {} Enchantment subclasses in {} classes in {} ms", targets.size(), superClasses.size(), System.currentTimeMillis() - start);
        return targets;
    }

    private static boolean extendsEnchantment(String name, Map<String, String> superClasses, Map<String, Boolean> cache) {
        Boolean cached = cache.get(name);
        if (cached != null) return cached;
        String superName = superClasses.get(name);
        boolean result = superName != null && (superName.equals(ENCHANTMENT) || extendsEnchantment(superName, superClasses, cache));
        cache.put(name, result);
        return result;
    }

    private static boolean isMixin(Path classFile) {
        boolean[] found = {false};
        try {
            new ClassReader(Files.readAllBytes(classFile)).accept(new ClassVisitor(Opcodes.ASM9) {
                @Override
                public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) {
                    if (MIXIN_DESC.equals(descriptor)) found[0] = true;
                    return null;
                }
            }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        } catch (IOException e) {
            return true;
        }
        return found[0];
    }
}
