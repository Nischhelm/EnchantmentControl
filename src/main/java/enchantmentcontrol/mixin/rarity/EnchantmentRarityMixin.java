package enchantmentcontrol.mixin.rarity;

import enchantmentcontrol.config.provider.RarityProvider;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Adds the custom rarities from the config as enum values and applies configured weights */
@Mixin(Enchantment.Rarity.class)
public abstract class EnchantmentRarityMixin {
    @SuppressWarnings("target") @Shadow(remap = false) @Final @Mutable private static Enchantment.Rarity[] $VALUES;
    @Shadow @Final @Mutable private int weight;

    @Invoker("<init>")
    private static Enchantment.Rarity ec$create(String name, int ordinal, int weight) {
        throw new AssertionError("EnchantmentControl couldn't find the constructor of Enchantment.Rarity");
    }

    // merged into the end of the enum's static initialiser, after the vanilla values exist
    static {
        List<Enchantment.Rarity> values = new ArrayList<>(Arrays.asList($VALUES));
        for (String name : RarityProvider.getCustomRarities())
            values.add(ec$create(name, values.size(), 0));
        $VALUES = values.toArray(new Enchantment.Rarity[0]);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void ec$init_applyConfiguredWeight(String name, int ordinal, int weight, CallbackInfo ci) {
        Integer configured = RarityProvider.getWeight(name);
        if (configured != null) this.weight = configured;
    }
}
