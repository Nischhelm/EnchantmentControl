package enchantmentcontrol.core;

import enchantmentcontrol.config.EarlyConfig;
import enchantmentcontrol.config.MixinToggle;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class EnchantmentControlMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LogManager.getLogger("EnchantmentControl");

    /** Mixin class name -> whether its toggle is enabled. Mixins without a toggle always apply */
    private final Map<String, Boolean> toggles = new HashMap<>();

    @Override
    public void onLoad(String mixinPackage) {
        for (MixinToggle toggle : MixinToggle.values()) {
            boolean enabled = toggle.isEnabled();
            String incompatible = toggle.getPresentIncompatibleMod();
            if (incompatible != null) LOGGER.info("Disabled {} because {} is installed", String.join(".", toggle.path), incompatible);
            for (String mixin : toggle.mixins) this.toggles.put(mixinPackage + "." + mixin, enabled);
        }

        if (!MixinToggle.ENCHANTMENT_INJECTION.isEnabled()) return;
        List<?> disabled = EarlyConfig.getList(MixinToggle.DISABLED_CLASSES_PATH);
        List<String> targets = EnchantmentSubclassScanner.scan().stream().filter(name -> !disabled.contains(name)).toList();
        MixinTargetPatcher.install(mixinPackage + ".EnchantmentSubclassMixin", targets);
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return this.toggles.getOrDefault(mixinClassName, true);
    }

    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
    @Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
