package fermiummixins.mixin.qualitytools;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.tmtravlr.qualitytools.network.PacketHandlerServer;
import fermiummixins.util.PacketUtil;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PacketHandlerServer.class, remap = false)
public abstract class PacketHandlerServer_ThreadMixin {
	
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
	private void fermiummixins_qualityToolsPacketHandlerServer_onMessage_thread(IMessage message, MessageContext ctx, CallbackInfoReturnable<IMessage> cir) {
		if(PacketUtil.deferToServerThread(ctx, () -> ((IMessageHandler)this).onMessage(message, ctx))) cir.setReturnValue(null);
	}
	
	/**
	 * Position and dimension are given by the client, only allow stations the player can reach
	 */
	@WrapOperation(
			method = "onMessage(Lcom/tmtravlr/qualitytools/network/CToSMessage;Lnet/minecraftforge/fml/common/network/simpleimpl/MessageContext;)Lnet/minecraftforge/fml/common/network/simpleimpl/IMessage;",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getTileEntity(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/tileentity/TileEntity;", remap = true),
			remap = false
	)
	private TileEntity fermiummixins_qualityToolsPacketHandlerServer_onMessage_reach(World world, BlockPos pos, Operation<TileEntity> original, @Local(argsOnly = true) MessageContext ctx) {
		EntityPlayerMP player = ctx.getServerHandler().player;
		if(player.world != world || player.getDistanceSqToCenter(pos) > 64.0D) return null;
		return original.call(world, pos);
	}
}
