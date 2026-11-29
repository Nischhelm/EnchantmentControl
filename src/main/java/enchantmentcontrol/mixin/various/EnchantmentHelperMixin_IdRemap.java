package enchantmentcontrol.mixin.various;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import enchantmentcontrol.config.provider.IdRemapProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin_IdRemap {
    /** Every read of an enchantment from item nbt goes through here */
    @ModifyReturnValue(method = "getEnchantmentId(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/resources/ResourceLocation;", at = @At("RETURN"))
    private static ResourceLocation ec$getEnchantmentId_remap(ResourceLocation id) {
        return IdRemapProvider.remap(id);
    }
}
