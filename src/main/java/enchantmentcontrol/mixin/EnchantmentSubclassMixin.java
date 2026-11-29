package enchantmentcontrol.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import enchantmentcontrol.core.EnchantmentHooks;
import enchantmentcontrol.core.EnchantmentTargetsPlaceholder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Applied to every subclass of Enchantment, see MixinTargetPatcher.
 * Targets get swapped at runtime, so the refmap can't be used: each selector names the dev and the SRG name.
 * Most subclasses only override some of the methods, so none of the injectors are required.
 */
@Mixin(EnchantmentTargetsPlaceholder.class)
public abstract class EnchantmentSubclassMixin extends Enchantment {
    protected EnchantmentSubclassMixin(Rarity rarity, EnchantmentCategory category, EquipmentSlot[] slots) {
        super(rarity, category, slots);
    }

    @WrapMethod(method = {"getMinLevel()I", "m_44702_()I"}, remap = false, require = 0)
    private int ec$getMinLevel(Operation<Integer> original) {
        return EnchantmentHooks.getMinLevel(this, original);
    }

    @WrapMethod(method = {"getMaxLevel()I", "m_6586_()I"}, remap = false, require = 0)
    private int ec$getMaxLevel(Operation<Integer> original) {
        return EnchantmentHooks.getMaxLevel(this, original);
    }

    @WrapMethod(method = {"getMinCost(I)I", "m_6183_(I)I"}, remap = false, require = 0)
    private int ec$getMinCost(int lvl, Operation<Integer> original) {
        return EnchantmentHooks.getMinCost(this, lvl, original);
    }

    @WrapMethod(method = {"getMaxCost(I)I", "m_6175_(I)I"}, remap = false, require = 0)
    private int ec$getMaxCost(int lvl, Operation<Integer> original) {
        return EnchantmentHooks.getMaxCost(this, lvl, original);
    }

    @WrapMethod(method = {"getFullname(I)Lnet/minecraft/network/chat/Component;", "m_44700_(I)Lnet/minecraft/network/chat/Component;"}, remap = false, require = 0)
    private Component ec$getFullname(int lvl, Operation<Component> original) {
        return EnchantmentHooks.getFullname(this, lvl, original);
    }

    @WrapMethod(method = {"isTreasureOnly()Z", "m_6591_()Z"}, remap = false, require = 0)
    private boolean ec$isTreasureOnly(Operation<Boolean> original) {
        return EnchantmentHooks.isTreasureOnly(this, original);
    }

    @WrapMethod(method = {"isCurse()Z", "m_6589_()Z"}, remap = false, require = 0)
    private boolean ec$isCurse(Operation<Boolean> original) {
        return EnchantmentHooks.isCurse(this, original);
    }

    @WrapMethod(method = {"isTradeable()Z", "m_6594_()Z"}, remap = false, require = 0)
    private boolean ec$isTradeable(Operation<Boolean> original) {
        return EnchantmentHooks.isTradeable(this, original);
    }

    @WrapMethod(method = {"isDiscoverable()Z", "m_6592_()Z"}, remap = false, require = 0)
    private boolean ec$isDiscoverable(Operation<Boolean> original) {
        return EnchantmentHooks.isDiscoverable(this, original);
    }

    @WrapMethod(method = {"canEnchant(Lnet/minecraft/world/item/ItemStack;)Z", "m_6081_(Lnet/minecraft/world/item/ItemStack;)Z"}, remap = false, require = 0)
    private boolean ec$canEnchant(ItemStack stack, Operation<Boolean> original) {
        return EnchantmentHooks.canEnchant(this, stack, original);
    }

    @WrapMethod(method = "canApplyAtEnchantingTable(Lnet/minecraft/world/item/ItemStack;)Z", remap = false, require = 0)
    private boolean ec$canApplyAtEnchantingTable(ItemStack stack, Operation<Boolean> original) {
        return EnchantmentHooks.canApplyAtEnchantingTable(this, stack, original);
    }

    @WrapMethod(method = "isAllowedOnBooks()Z", remap = false, require = 0)
    private boolean ec$isAllowedOnBooks(Operation<Boolean> original) {
        return EnchantmentHooks.isAllowedOnBooks(this, original);
    }
}
