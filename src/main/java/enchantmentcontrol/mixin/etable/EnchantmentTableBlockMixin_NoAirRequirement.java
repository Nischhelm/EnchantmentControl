package enchantmentcontrol.mixin.etable;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnchantmentTableBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentTableBlock.class)
public abstract class EnchantmentTableBlockMixin_NoAirRequirement {
    /** Bookshelves count regardless of the block between them and the table */
    @ModifyReturnValue(method = "isValidBookShelf", at = @At("RETURN"))
    private static boolean ec$isValidBookShelf_noAirRequirement(boolean original, @Local(argsOnly = true) Level level, @Local(argsOnly = true, ordinal = 0) BlockPos tablePos, @Local(argsOnly = true, ordinal = 1) BlockPos offset) {
        if (original) return true;
        BlockPos shelfPos = tablePos.offset(offset);
        return level.getBlockState(shelfPos).getEnchantPowerBonus(level, shelfPos) != 0;
    }
}
