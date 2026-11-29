package enchantmentcontrol.config.enchantmentinfojsons;

import com.google.gson.*;
import enchantmentcontrol.util.EnchantmentInfo;
import enchantmentcontrol.util.MaxEnchantabilityMode;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class EnchantmentInfoDeserialiser implements JsonDeserializer<EnchantmentInfo>, JsonSerializer<EnchantmentInfo> {
    @Override
    public EnchantmentInfo deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        if (!json.isJsonObject()) return null;
        JsonObject o = json.getAsJsonObject();

        String id = getAsString(o, "id");
        if (id == null) return null;
        EnchantmentInfo info = new EnchantmentInfo(id);

        String rarity = getAsString(o, "rarity");
        if (rarity != null) info.rarity = Enchantment.Rarity.valueOf(rarity);
        info.category = getAsString(o, "category");

        info.isTreasure = getAsBoolean(o, "isTreasure");
        info.isCurse = getAsBoolean(o, "isCurse");
        info.isAllowedOnBooks = getAsBoolean(o, "isAllowedOnBooks");
        info.isTradeable = getAsBoolean(o, "isTradeable");
        info.isDiscoverable = getAsBoolean(o, "isDiscoverable");

        info.minLvl = getAsInt(o, "minLvl");
        info.maxLvl = getAsInt(o, "maxLvl");

        if (o.has("enchantability") && o.get("enchantability").isJsonObject()) {
            JsonObject e = o.getAsJsonObject("enchantability");
            Integer minEnch = getAsInt(e, "minEnch");
            Integer lvlSpan = getAsInt(e, "lvlSpan");
            Integer range = getAsInt(e, "range");
            String mode = getAsString(e, "maxEnchMode");
            if (minEnch != null && range != null)
                info.ench = new EnchantmentInfo.EnchantabilityCalc(minEnch, lvlSpan == null ? 0 : lvlSpan, range, mode == null ? null : MaxEnchantabilityMode.valueOf(mode));
        }

        if (o.has("slots") && o.get("slots").isJsonArray()) {
            List<EquipmentSlot> slots = new ArrayList<>();
            for (JsonElement slot : o.getAsJsonArray("slots")) slots.add(EquipmentSlot.valueOf(slot.getAsString()));
            info.slots = slots;
        }

        String color = getAsString(o, "displayColor");
        if (color != null) {
            info.displayColor = ChatFormatting.getByName(color);
            if (info.displayColor == null) throw new JsonParseException("Unknown displayColor " + color);
        }

        return info;
    }

    @Override
    public JsonElement serialize(EnchantmentInfo info, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject o = new JsonObject();
        o.addProperty("id", info.id);

        if (info.rarity != null) o.addProperty("rarity", info.rarity.name());
        if (info.category != null) o.addProperty("category", info.category);

        if (info.isTreasure != null) o.addProperty("isTreasure", info.isTreasure);
        if (info.isCurse != null) o.addProperty("isCurse", info.isCurse);
        if (info.isAllowedOnBooks != null) o.addProperty("isAllowedOnBooks", info.isAllowedOnBooks);
        if (info.isTradeable != null) o.addProperty("isTradeable", info.isTradeable);
        if (info.isDiscoverable != null) o.addProperty("isDiscoverable", info.isDiscoverable);

        if (info.minLvl != null) o.addProperty("minLvl", info.minLvl);
        if (info.maxLvl != null) o.addProperty("maxLvl", info.maxLvl);

        if (info.ench != null) {
            JsonObject e = new JsonObject();
            e.addProperty("minEnch", info.ench.minEnch);
            e.addProperty("lvlSpan", info.ench.lvlSpan);
            e.addProperty("range", info.ench.range);
            e.addProperty("maxEnchMode", info.ench.mode.name());
            o.add("enchantability", e);
        }

        if (info.slots != null) {
            JsonArray slots = new JsonArray();
            for (EquipmentSlot slot : info.slots) slots.add(slot.name());
            o.add("slots", slots);
        }

        if (info.displayColor != null) o.addProperty("displayColor", info.displayColor.name());

        return o;
    }

    private static String getAsString(JsonObject o, String key) {
        return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsString() : null;
    }

    private static Boolean getAsBoolean(JsonObject o, String key) {
        return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsBoolean() : null;
    }

    private static Integer getAsInt(JsonObject o, String key) {
        return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsInt() : null;
    }
}
