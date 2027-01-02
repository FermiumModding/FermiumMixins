package fermiummixins.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiummixins.wrapper.IInventorySyncPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetHandlerPlayServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(NetHandlerPlayServer.class)
public abstract class NetHandlerPlayServer_InventorySyncMixin {
	
	@WrapOperation(
			method = "processClickWindow",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/inventory/Container;slotClick(IILnet/minecraft/inventory/ClickType;Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;")
	)
	private ItemStack fermiummixins_vanillaNetHandlerPlayServer_processClickWindow(Container instance, int slotId, int dragType, ClickType clickType, EntityPlayer player, Operation<ItemStack> original) {
		IInventorySyncPlayer syncPlayer = (IInventorySyncPlayer)player;
		syncPlayer.fermiummixins$onSlotClick(true);
		syncPlayer.fermiummixins$setHandlingClickPacket(true);
		try {
			return original.call(instance, slotId, dragType, clickType, player);
		}
		finally {
			syncPlayer.fermiummixins$setHandlingClickPacket(false);
		}
	}
}
