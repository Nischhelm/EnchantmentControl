package enchantmentcontrol.mixin.blacklist;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import enchantmentcontrol.config.provider.BlacklistConfigProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(EnchantRandomlyFunction.class)
public abstract class EnchantRandomlyFunctionMixin_Blacklist {
    @WrapMethod(method = "run")
    private ItemStack ec$run_markSource(ItemStack stack, LootContext context, Operation<ItemStack> original) {
        return BlacklistConfigProvider.withSource(BlacklistConfigProvider.Source.RANDOM, () -> original.call(stack, context));
    }

    /** Predefined enchantments of the loot function. If all of them are blacklisted, any enchantment can be chosen like with an empty list */
    @ModifyExpressionValue(method = "run", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/storage/loot/functions/EnchantRandomlyFunction;enchantments:Ljava/util/List;", opcode = Opcodes.GETFIELD))
    private List<Enchantment> ec$run_filterPredefined(List<Enchantment> enchantments) {
        return enchantments.stream().filter(BlacklistConfigProvider::isAllowedRandomly).toList();
    }
}
