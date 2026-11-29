package enchantmentcontrol.core;

import enchantmentcontrol.config.ECConfig;
import enchantmentcontrol.config.EarlyConfig;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class EnchantmentControlMixinPlugin implements IMixinConfigPlugin {
    private String subclassMixin;
    private boolean injectionEnabled;

    @Override
    public void onLoad(String mixinPackage) {
        this.subclassMixin = mixinPackage + ".EnchantmentSubclassMixin";
        this.injectionEnabled = EarlyConfig.getBoolean(ECConfig.ENABLE_INJECTION_PATH, true);
        if (!this.injectionEnabled) return;

        List<?> disabled = EarlyConfig.getList(ECConfig.DISABLED_CLASSES_PATH);
        List<String> targets = EnchantmentSubclassScanner.scan().stream().filter(name -> !disabled.contains(name)).toList();
        MixinTargetPatcher.install(this.subclassMixin, targets);
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return this.injectionEnabled || !mixinClassName.equals(this.subclassMixin);
    }

    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
    @Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
