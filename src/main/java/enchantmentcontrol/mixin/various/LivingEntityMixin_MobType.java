package enchantmentcontrol.mixin.various;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import enchantmentcontrol.config.provider.MobTypeConfigProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin_MobType {
    /** Only reached by entities that don't override getMobType, those are UNDEFINED in vanilla */
    @ModifyReturnValue(method = "getMobType", at = @At("RETURN"))
    private MobType ec$getMobType_configured(MobType original) {
        return MobTypeConfigProvider.getMobType((LivingEntity) (Object) this, original);
    }
}
