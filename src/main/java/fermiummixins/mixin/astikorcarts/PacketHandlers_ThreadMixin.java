package fermiummixins.mixin.astikorcarts;

import de.mennomax.astikorcarts.packets.CPacketOpenCartGui;
import de.mennomax.astikorcarts.packets.CPacketToggleSlow;
import fermiummixins.util.PacketUtil;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {CPacketOpenCartGui.OpenCartGuiPacketHandler.class, CPacketToggleSlow.ToggleSlowHandler.class}, remap = false)
public abstract class PacketHandlers_ThreadMixin {
	
	/**
	 * Targets the bridge method called by Forge, as it has the same descriptor in every handler
	 */
	@SuppressWarnings({"unchecked", "rawtypes"})
	@Inject(
			method = "onMessage(Lnet/minecraftforge/fml/common/network/simpleimpl/IMessage;Lnet/minecraftforge/fml/common/network/simpleimpl/MessageContext;)Lnet/minecraftforge/fml/common/network/simpleimpl/IMessage;",
			at = @At("HEAD"),
			cancellable = true,
			remap = false
	)
	private void fermiummixins_astikorCartsPacketHandlers_onMessage(IMessage message, MessageContext ctx, CallbackInfoReturnable<IMessage> cir) {
		if(PacketUtil.deferToServerThread(ctx, () -> ((IMessageHandler)this).onMessage(message, ctx))) cir.setReturnValue(null);
	}
}
