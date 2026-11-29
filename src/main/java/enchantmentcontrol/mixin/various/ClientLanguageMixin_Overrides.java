package enchantmentcontrol.mixin.various;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import enchantmentcontrol.config.LangOverrides;
import net.minecraft.client.resources.language.ClientLanguage;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ClientLanguage.class)
public abstract class ClientLanguageMixin_Overrides {
    @WrapMethod(method = "getOrDefault")
    private String ec$getOrDefault_overrides(String key, String fallback, Operation<String> original) {
        String override = LangOverrides.get(key);
        return override != null ? override : original.call(key, fallback);
    }

    @WrapMethod(method = "has")
    private boolean ec$has_overrides(String key, Operation<Boolean> original) {
        return LangOverrides.get(key) != null || original.call(key);
    }
}
