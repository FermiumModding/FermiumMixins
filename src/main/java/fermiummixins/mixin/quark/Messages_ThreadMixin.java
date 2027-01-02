package fermiummixins.mixin.quark;

import fermiummixins.util.PacketUtil;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.arl.network.NetworkMessage;
import vazkii.arl.network.TileEntityMessage;
import vazkii.quark.base.network.message.MessageChangeHotbar;
import vazkii.quark.base.network.message.MessageDeleteItem;
import vazkii.quark.base.network.message.MessageFavoriteItem;
import vazkii.quark.base.network.message.MessageRequestPassengerChest;
import vazkii.quark.base.network.message.MessageSetLockProfile;
import vazkii.quark.base.network.message.MessageSortInventory;
import vazkii.quark.base.network.message.MessageUpdateAfk;

@Mixin(value = {
		MessageChangeHotbar.class,
		MessageDeleteItem.class,
		MessageFavoriteItem.class,
		MessageRequestPassengerChest.class,
		MessageSetLockProfile.class,
		MessageSortInventory.class,
		MessageUpdateAfk.class,
		TileEntityMessage.class
}, remap = false)
public abstract class Messages_ThreadMixin {
	
	@Inject(
			method = "handleMessage",
			at = @At("HEAD"),
			cancellable = true,
			remap = false
	)
	private void fermiummixins_quarkMessages_handleMessage(MessageContext context, CallbackInfoReturnable<IMessage> cir) {
		if(PacketUtil.deferToServerThread(context, () -> ((NetworkMessage<?>)(Object)this).handleMessage(context))) cir.setReturnValue(null);
	}
}
