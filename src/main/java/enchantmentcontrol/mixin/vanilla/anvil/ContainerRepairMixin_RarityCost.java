package enchantmentcontrol.mixin.vanilla.anvil;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import enchantmentcontrol.util.AnvilCostUtil;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.inventory.ContainerRepair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ContainerRepair.class)
public abstract class ContainerRepairMixin_RarityCost {
    /** The anvil cost switch only knows the vanilla rarities and would make custom ones free */
    @Definition(id = "k3", local = @Local(type = int.class, name = "k3"))
    @Definition(id = "j2", local = @Local(type = int.class, name = "j2"))
    @Expression("k3 * j2")
    @ModifyExpressionValue(method = "updateRepairOutput", at = @At("MIXINEXTRAS:EXPRESSION"))
    private int ec_rarityCost(int original, @Local(name = "j2") int lvl, @Local(name = "enchantment1") Enchantment enchantment, @Local(name = "flag") boolean isBook) {
        return AnvilCostUtil.getRarityMultiplier(enchantment.getRarity(), isBook) * lvl;
    }
}
