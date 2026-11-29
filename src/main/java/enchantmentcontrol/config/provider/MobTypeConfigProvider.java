package enchantmentcontrol.config.provider;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import enchantmentcontrol.EnchantmentControl;
import enchantmentcontrol.config.ECConfig;
import enchantmentcontrol.util.matchers.EnumMatcherType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/** Additional mobs for the vanilla mob types (UNDEAD for Smite, ARTHROPOD for Bane of Arthropods, ...) */
public class MobTypeConfigProvider {
    private static final Map<String, MobType> TYPES = Map.of(
            "UNDEAD", MobType.UNDEAD,
            "ARTHROPOD", MobType.ARTHROPOD,
            "ILLAGER", MobType.ILLAGER,
            "WATER", MobType.WATER
    );

    private record Rule(MobType type, Predicate<LivingEntity> matcher) {}

    private static volatile List<Rule> rules = List.of();
    private static volatile Map<EntityType<?>, MobType> cache = new IdentityHashMap<>();

    public static void reload() {
        List<Rule> newRules = new ArrayList<>();
        for (UnmodifiableConfig.Entry entry : ECConfig.MOB_TYPES.get().entrySet()) {
            MobType type = TYPES.get(entry.getKey().trim());
            if (type == null) {
                EnchantmentControl.LOGGER.warn("Unknown mob type {}, available are {}", entry.getKey(), TYPES.keySet());
                continue;
            }
            if (!(entry.getValue() instanceof UnmodifiableConfig rule) || !(rule.get("values") instanceof Collection<?> values)) continue;
            EnumMatcherType matcherType;
            try {
                matcherType = rule.get("type") == null ? EnumMatcherType.EXACT : EnumMatcherType.valueOf(rule.get("type").toString().trim());
            } catch (IllegalArgumentException e) {
                EnchantmentControl.LOGGER.warn("Unknown matcher type {} for mob type {}", rule.get("type"), entry.getKey());
                continue;
            }
            newRules.add(new Rule(type, createMatcher(matcherType, values.stream().map(o -> o.toString().trim()).toList())));
        }
        rules = newRules;
        cache = new IdentityHashMap<>();
    }

    private static Predicate<LivingEntity> createMatcher(EnumMatcherType type, List<String> values) {
        return switch (type) {
            case EXACT -> entity -> values.contains(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType())));
            case MODID -> entity -> {
                ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
                return id != null && values.contains(id.getNamespace());
            };
            case REGEX -> {
                List<Pattern> patterns = values.stream().map(Pattern::compile).toList();
                yield entity -> patterns.stream().anyMatch(p -> p.matcher(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()))).matches());
            }
            case CLASS -> {
                List<Class<?>> classes = new ArrayList<>();
                for (String name : values) {
                    try {
                        classes.add(Class.forName(name, false, MobTypeConfigProvider.class.getClassLoader()));
                    } catch (ClassNotFoundException e) {
                        EnchantmentControl.LOGGER.warn("Could not find class {} for mob type matcher", name);
                    }
                }
                yield entity -> classes.stream().anyMatch(c -> c.isInstance(entity));
            }
            case TAG -> {
                List<TagKey<EntityType<?>>> tags = values.stream()
                        .map(v -> ResourceLocation.tryParse(v.startsWith("#") ? v.substring(1) : v))
                        .filter(Objects::nonNull)
                        .map(rl -> TagKey.create(Registries.ENTITY_TYPE, rl))
                        .toList();
                yield entity -> tags.stream().anyMatch(entity.getType()::is);
            }
        };
    }

    /** Mob type for entities that don't have one themselves */
    public static MobType getMobType(LivingEntity entity, MobType original) {
        if (original != MobType.UNDEFINED || rules.isEmpty()) return original;
        Map<EntityType<?>, MobType> current = cache;
        MobType cached = current.get(entity.getType());
        if (cached != null) return cached;

        MobType type = MobType.UNDEFINED;
        for (Rule rule : rules) {
            if (rule.matcher.test(entity)) {
                type = rule.type;
                break;
            }
        }
        synchronized (MobTypeConfigProvider.class) {
            if (cache == current) {
                Map<EntityType<?>, MobType> updated = new IdentityHashMap<>(current);
                updated.put(entity.getType(), type);
                cache = updated;
            }
        }
        return type;
    }
}
