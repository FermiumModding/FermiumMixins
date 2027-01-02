package fermiummixins.mixin.undeadrising;

import fermiummixins.util.PacketUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.Fishmod.mod_LavaCow.message.PacketMountSpecial", remap = false)
public abstract class PacketMountSpecial_ThreadMixin {
	
	@Shadow(remap = false) public int Id;
	@Shadow(remap = false) private double posX;
	@Shadow(remap = false) private double posY;
	@Shadow(remap = false) private double posZ;
	
	/**
	 * Targets the bridge method called by Forge, as the message class is not available to compile against
	 * Entity and position are given by the client, only allow the mount the player is riding
	 */
	@SuppressWarnings({"unchecked", "rawtypes"})
	@Inject(
			method = "onMessage(Lnet/minecraftforge/fml/common/network/simpleimpl/IMessage;Lnet/minecraftforge/fml/common/network/simpleimpl/MessageContext;)Lnet/minecraftforge/fml/common/network/simpleimpl/IMessage;",
			at = @At("HEAD"),
			cancellable = true,
			remap = false
	)
	private void fermiummixins_undeadRisingPacketMountSpecial_onMessage(IMessage message, MessageContext ctx, CallbackInfoReturnable<IMessage> cir) {
		if(PacketUtil.deferToServerThread(ctx, () -> ((IMessageHandler)this).onMessage(message, ctx))) {
			cir.setReturnValue(null);
			return;
		}
		PacketMountSpecial_ThreadMixin packet = (PacketMountSpecial_ThreadMixin)(Object)message;
		EntityPlayerMP player = ctx.getServerHandler().player;
		Entity mount = player.getRidingEntity();
		if(!(mount instanceof EntityLivingBase)
				|| mount.getEntityId() != packet.Id
				|| !(mount.getDistanceSq(packet.posX, packet.posY, packet.posZ) <= 1024.0D)) {
			cir.setReturnValue(null);
		}
	}
}
