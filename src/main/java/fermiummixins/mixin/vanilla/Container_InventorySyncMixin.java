package fermiummixins.mixin.vanilla;

import fermiummixins.wrapper.IInventorySyncPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Container.class)
public abstract class Container_InventorySyncMixin {
	
	/**
	 * Mods such as InventoryTweaks send clicks with their own packets, which never check if the client got the same result
	 */
	@Inject(
			method = "slotClick",
			at = @At("HEAD")
	)
	private void fermiummixins_vanillaContainer_slotClick(int slotId, int dragType, ClickType clickTypeIn, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
		if(player instanceof IInventorySyncPlayer && !((IInventorySyncPlayer)player).fermiummixins$isHandlingClickPacket()) {
			((IInventorySyncPlayer)player).fermiummixins$onSlotClick(false);
		}
	}
}
