package enchantmentcontrol.mixin.various;

import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import enchantmentcontrol.EnchantmentControl;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Mixin(EnchantRandomlyFunction.Serializer.class)
public abstract class EnchantRandomlyFunctionMixin_SkipUnknown {
    /** Unknown enchantments (for example of mods that aren't installed) get skipped instead of failing the whole loot table */
    @WrapOperation(method = "deserialize(Lcom/google/gson/JsonObject;Lcom/google/gson/JsonDeserializationContext;[Lnet/minecraft/world/level/storage/loot/predicates/LootItemCondition;)Lnet/minecraft/world/level/storage/loot/functions/EnchantRandomlyFunction;",
            at = @At(value = "INVOKE", target = "Ljava/util/Optional;orElseThrow(Ljava/util/function/Supplier;)Ljava/lang/Object;", remap = false))
    private Object ec$deserialize_skipUnknown(Optional<?> enchantment, Supplier<? extends RuntimeException> exception, Operation<Object> original, JsonObject json) {
        if (enchantment.isPresent()) return enchantment.get();
        EnchantmentControl.LOGGER.debug("Skipped unknown enchantment in a loot table: {}", exception.get().getMessage());
        return null;
    }

    @WrapOperation(method = "deserialize(Lcom/google/gson/JsonObject;Lcom/google/gson/JsonDeserializationContext;[Lnet/minecraft/world/level/storage/loot/predicates/LootItemCondition;)Lnet/minecraft/world/level/storage/loot/functions/EnchantRandomlyFunction;",
            at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", remap = false))
    private boolean ec$deserialize_dontAddUnknown(List<Object> list, Object enchantment, Operation<Boolean> original) {
        return enchantment != null && original.call(list, enchantment);
    }
}
