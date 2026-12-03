package enchantmentcontrol.mixin.vanilla.blacklists;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import enchantmentcontrol.config.ConfigHandler;
import enchantmentcontrol.config.provider.BlacklistConfigProvider;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.functions.EnchantRandomly;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Mixin(EnchantRandomly.class)
public abstract class EnchantRandomlyMixin {
    @ModifyExpressionValue(
            method = "apply",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/storage/loot/functions/EnchantRandomly;enchantments:Ljava/util/List;", opcode = Opcodes.GETFIELD)
    )
    private List<Enchantment> ec_filterPredefined(List<Enchantment> enchantments) {
        //This is for predefined enchantments in the loot function. If all of them are blacklisted, any enchantment can be chosen like with an empty list
        return enchantments.stream()
                .filter(EnchantRandomlyMixin::ec_isAllowed)
                .collect(Collectors.toList());
    }

    @Inject(
            method = "apply",
            at = @At(value = "INVOKE", target = "Ljava/util/List;isEmpty()Z", ordinal = 1)
    )
    private void soManyEnchantments_vanillaEnchantRandomly_apply(ItemStack stack, Random rand, LootContext context, CallbackInfoReturnable<ItemStack> cir, @Local List<Enchantment> enchantments) {
        //This is for the full list from the forge registry
        enchantments.removeIf(e -> !ec_isAllowed(e));
    }

    @Unique
    private static boolean ec_isAllowed(Enchantment enchantment) {
        return BlacklistConfigProvider.getRandomEnchantsBlacklist().contains(enchantment) == ConfigHandler.blacklists.blacklistedRandomEnchantsIsWhitelist;
    }
}
