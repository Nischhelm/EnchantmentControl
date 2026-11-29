package enchantmentcontrol.util.matchers;

import enchantmentcontrol.EnchantmentControl;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public final class Matchers {
    private Matchers() {}

    public static final IMatcher ANY = ctx -> true;
    public static final IMatcher NONE = ctx -> false;

    public static IMatcher create(EnumMatcherType type, Collection<String> values) {
        return switch (type) {
            case EXACT -> {
                Set<String> ids = Set.copyOf(values);
                yield ctx -> ctx.getLocation() != null && ids.contains(ctx.getLocation().toString());
            }
            case MODID -> {
                Set<String> modIds = Set.copyOf(values);
                yield ctx -> ctx.getLocation() != null && modIds.contains(ctx.getLocation().getNamespace());
            }
            case REGEX -> {
                List<Pattern> patterns = values.stream().map(Pattern::compile).toList();
                yield ctx -> ctx.getLocation() != null && patterns.stream().anyMatch(p -> p.matcher(ctx.getLocation().toString()).matches());
            }
            case CLASS -> {
                Set<Class<?>> classes = new HashSet<>();
                for (String name : values) {
                    try {
                        classes.add(Class.forName(name, false, Matchers.class.getClassLoader()));
                    } catch (ClassNotFoundException e) {
                        EnchantmentControl.LOGGER.warn("Could not find class {} for item type matcher", name);
                    }
                }
                yield ofClasses(classes);
            }
            case TAG -> {
                List<TagKey<Item>> tags = values.stream()
                        .map(v -> ResourceLocation.tryParse(v.startsWith("#") ? v.substring(1) : v))
                        .filter(rl -> rl != null)
                        .map(ItemTags::create)
                        .toList();
                yield ctx -> tags.stream().anyMatch(ctx.getStack()::is);
            }
        };
    }

    public static IMatcher ofClasses(Collection<Class<?>> classes) {
        List<Class<?>> list = List.copyOf(classes);
        return ctx -> list.stream().anyMatch(c -> c.isInstance(ctx.getItem()));
    }

    public static IMatcher inverted(IMatcher inner) {
        return new Inverted(inner);
    }

    public record Inverted(IMatcher inner) implements IMatcher {
        @Override
        public boolean matches(ItemTypeContext context) {
            return !inner.matches(context);
        }
    }
}
