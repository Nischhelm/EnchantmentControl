package enchantmentcontrol.mixin.etable;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin_AlwaysReroll {
    @Shadow @Final private Container enchantSlots;
    @Shadow @Final private DataSlot enchantmentSeed;
    @Unique private Player ec$player;

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V", at = @At("TAIL"))
    private void ec$init_storePlayer(int id, Inventory inventory, ContainerLevelAccess access, CallbackInfo ci) {
        this.ec$player = inventory.player;
    }

    /** New enchantments get rolled every time the table contents change */
    @Inject(method = "slotsChanged", at = @At("HEAD"))
    private void ec$slotsChanged_reroll(Container container, CallbackInfo ci) {
        if (container != this.enchantSlots || this.ec$player.level().isClientSide || container.getItem(0).isEmpty()) return;
        int seed = this.ec$player.getRandom().nextInt();
        ((PlayerAccessor) this.ec$player).ec$setEnchantmentSeed(seed);
        this.enchantmentSeed.set(seed);
    }
}
