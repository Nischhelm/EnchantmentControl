package enchantmentcontrol.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import enchantmentcontrol.util.mixinwrapper.IEnchantmentPropertySetter;
import enchantmentcontrol.util.mixinwrapper.IOriginalEnchantmentProperties;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Enchantment.class)
public abstract class BaseEnchantmentMixin implements IEnchantmentPropertySetter, IOriginalEnchantmentProperties {
    @Shadow @Final @Mutable private EquipmentSlot[] slots;
    @Shadow @Final @Mutable private Enchantment.Rarity rarity;
    @Shadow @Final @Mutable public EnchantmentCategory category;

    @Unique private Enchantment.Rarity ec$originalRarity;
    @Unique private EnchantmentCategory ec$originalCategory;
    @Unique private EquipmentSlot[] ec$originalSlots;

    @Inject(method = "<init>", at = @At("TAIL"), require = 1)
    private void ec$storeOriginals(Enchantment.Rarity rarity, EnchantmentCategory category, EquipmentSlot[] slots, CallbackInfo ci) {
        // all three are final, so subclasses can't change them after this
        this.ec$originalRarity = this.rarity;
        this.ec$originalCategory = this.category;
        this.ec$originalSlots = this.slots;
    }

    @WrapMethod(method = "getMaxLevel", require = 1)
    private int ec$getMaxLevel(Operation<Integer> original) {
        return original.call() + 100;
    }

    @Override
    public void ec$setSlots(EquipmentSlot... slots) {
        this.slots = slots;
    }

    @Override
    public void ec$setRarity(Enchantment.Rarity rarity) {
        this.rarity = rarity;
    }

    @Override
    public void ec$setCategory(EnchantmentCategory category) {
        this.category = category;
    }

    @Override
    public Enchantment.Rarity ec$getOriginalRarity() {
        return this.ec$originalRarity;
    }

    @Override
    public EnchantmentCategory ec$getOriginalCategory() {
        return this.ec$originalCategory;
    }

    @Override
    public EquipmentSlot[] ec$getOriginalSlots() {
        return this.ec$originalSlots;
    }
}
