package enchantmentcontrol.config.provider;

import enchantmentcontrol.EnchantmentControl;
import enchantmentcontrol.config.ECConfig;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Old enchantment ids on items that get read as other enchantments */
public class IdRemapProvider {
    private static volatile Map<ResourceLocation, ResourceLocation> remaps = Map.of();

    public static void reload() {
        Map<ResourceLocation, ResourceLocation> map = new HashMap<>();
        ECConfig.readStringTable(ECConfig.ID_REMAPS.get()).forEach((from, to) -> {
            ResourceLocation fromId = ResourceLocation.tryParse(from.trim());
            ResourceLocation toId = ResourceLocation.tryParse(to.trim());
            if (fromId == null || toId == null) EnchantmentControl.LOGGER.warn("Invalid enchantment id remap {} = {}", from, to);
            else map.put(fromId, toId);
        });
        remaps = map;
    }

    public static ResourceLocation remap(ResourceLocation id) {
        if (id == null) return null;
        return remaps.getOrDefault(id, id);
    }
}
