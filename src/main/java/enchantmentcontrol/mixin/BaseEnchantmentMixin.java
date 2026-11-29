package enchantmentcontrol.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import enchantmentcontrol.core.EnchantmentHooks;
import enchantmentcontrol.util.mixinwrapper.IEnchantmentPropertySetter;
import enchantmentcontrol.util.mixinwrapper.IOriginalEnchantmentProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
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

    @WrapMethod(method = "getMinLevel", require = 1)
    private int ec$getMinLevel(Operation<Integer> original) {
        return EnchantmentHooks.getMinLevel((Enchantment) (Object) this, original);
    }

    @WrapMethod(method = "getMaxLevel", require = 1)
    private int ec$getMaxLevel(Operation<Integer> original) {
        return EnchantmentHooks.getMaxLevel((Enchantment) (Object) this, original);
    }

    @WrapMethod(method = "getMinCost", require = 1)
    private int ec$getMinCost(int lvl, Operation<Integer> original) {
        return EnchantmentHooks.getMinCost((Enchantment) (Object) this, lvl, original);
    }

    @WrapMethod(method = "getMaxCost", require = 1)
    private int ec$getMaxCost(int lvl, Operation<Integer> original) {
        return EnchantmentHooks.getMaxCost((Enchantment) (Object) this, lvl, original);
    }

    @WrapMethod(method = "getFullname", require = 1)
    private Component ec$getFullname(int lvl, Operation<Component> original) {
        return EnchantmentHooks.getFullname((Enchantment) (Object) this, lvl, original);
    }

    @WrapMethod(method = "isTreasureOnly", require = 1)
    private boolean ec$isTreasureOnly(Operation<Boolean> original) {
        return EnchantmentHooks.isTreasureOnly((Enchantment) (Object) this, original);
    }

    @WrapMethod(method = "isCurse", require = 1)
    private boolean ec$isCurse(Operation<Boolean> original) {
        return EnchantmentHooks.isCurse((Enchantment) (Object) this, original);
    }

    @WrapMethod(method = "isTradeable", require = 1)
    private boolean ec$isTradeable(Operation<Boolean> original) {
        return EnchantmentHooks.isTradeable((Enchantment) (Object) this, original);
    }

    @WrapMethod(method = "isDiscoverable", require = 1)
    private boolean ec$isDiscoverable(Operation<Boolean> original) {
        return EnchantmentHooks.isDiscoverable((Enchantment) (Object) this, original);
    }

    @WrapMethod(method = "isAllowedOnBooks", remap = false, require = 1)
    private boolean ec$isAllowedOnBooks(Operation<Boolean> original) {
        return EnchantmentHooks.isAllowedOnBooks((Enchantment) (Object) this, original);
    }

    @WrapMethod(method = "isCompatibleWith", require = 1)
    private boolean ec$isCompatibleWith(Enchantment other, Operation<Boolean> original) {
        return EnchantmentHooks.isCompatibleWith((Enchantment) (Object) this, other, original);
    }

    @WrapMethod(method = "canEnchant", require = 1)
    private boolean ec$canEnchant(ItemStack stack, Operation<Boolean> original) {
        return EnchantmentHooks.canEnchantBase((Enchantment) (Object) this, stack, original);
    }

    @WrapMethod(method = "canApplyAtEnchantingTable", remap = false, require = 1)
    private boolean ec$canApplyAtEnchantingTable(ItemStack stack, Operation<Boolean> original) {
        return EnchantmentHooks.canApplyAtEnchantingTableBase((Enchantment) (Object) this, stack, original);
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
