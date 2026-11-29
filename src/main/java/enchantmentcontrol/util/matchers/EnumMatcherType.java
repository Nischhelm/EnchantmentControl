package enchantmentcontrol.util.matchers;

public enum EnumMatcherType {
    EXACT, // item id is one of the values
    MODID, // item modid is one of the values
    CLASS, // any of the classes is in the inheritance chain of the item
    REGEX, // any of the regexes matches the item id
    TAG    // item has any of the item tags
}
