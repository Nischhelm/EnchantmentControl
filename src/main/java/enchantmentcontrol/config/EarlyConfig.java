package enchantmentcontrol.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

/**
 * Reads config values directly from the file, for the few options needed before Forge loads the config (mixins, registration).
 * Missing file or value means the default.
 */
public final class EarlyConfig {
    private static CommentedFileConfig config;
    private static boolean loaded = false;

    private EarlyConfig() {}

    private static synchronized CommentedFileConfig get() {
        if (!loaded) {
            loaded = true;
            Path path = FMLPaths.CONFIGDIR.get().resolve(ECConfig.FILE_NAME);
            if (Files.exists(path)) {
                try {
                    config = CommentedFileConfig.builder(path).sync().build();
                    config.load();
                } catch (Exception e) {
                    config = null;
                }
            }
        }
        return config;
    }

    public static boolean getBoolean(List<String> path, boolean defaultValue) {
        CommentedFileConfig cfg = get();
        Object value = cfg == null ? null : cfg.get(path);
        return value instanceof Boolean ? (Boolean) value : defaultValue;
    }

    public static List<?> getList(List<String> path) {
        CommentedFileConfig cfg = get();
        Object value = cfg == null ? null : cfg.get(path);
        return value instanceof List ? (List<?>) value : Collections.emptyList();
    }
}
