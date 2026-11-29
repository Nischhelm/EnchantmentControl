package enchantmentcontrol.util.matchers;

import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class ItemTypeMatcher implements IMatcher {
    private final String name;
    private final IMatcher matcher;
    @Nullable private final ItemStack fakeStack;

    public ItemTypeMatcher(String name, IMatcher matcher) {
        this(name, matcher, null);
    }

    /** fakeStack is a typical item of this type, used to infer which enchantments go on it */
    public ItemTypeMatcher(String name, IMatcher matcher, @Nullable ItemStack fakeStack) {
        this.name = name;
        this.matcher = matcher;
        this.fakeStack = fakeStack;
    }

    @Override
    public boolean matches(ItemTypeContext context) {
        return matcher.matches(context);
    }

    public boolean isInverted() {
        return matcher instanceof Matchers.Inverted;
    }

    @Nullable
    public ItemStack getFakeStack() {
        return fakeStack;
    }

    public String getName() {
        return name;
    }
}
