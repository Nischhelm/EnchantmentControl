package enchantmentcontrol.mixin.anvil;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin_ZeroCostIfUnchanged {
    /** Rarity multiplier of the added enchantment, read where it's multiplied with the resulting lvl */
    @ModifyVariable(method = "createResult", at = @At(value = "LOAD", ordinal = 1), name = "k3")
    private int ec$createResult_zeroCostIfUnchanged(int rarityMulti, @Local(name = "i2") int leftLvl, @Local(name = "j2") int combinedLvl) {
        return combinedLvl <= leftLvl ? 0 : rarityMulti;
    }
}
