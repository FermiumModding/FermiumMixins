package fermiummixins.util;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public abstract class PacketUtil {
	
	/**
	 * Forge calls message handlers on the network thread, where touching the world or a player is not safe
	 * @return true if the task was queued to run on the server thread, false if already on the server thread and the caller should just continue
	 */
	public static boolean deferToServerThread(MessageContext ctx, Runnable task) {
		EntityPlayerMP player = ctx.getServerHandler().player;
		MinecraftServer server = player.getServer();
		if(server == null || server.isCallingFromMinecraftThread()) return false;
		server.addScheduledTask(() -> {
			//Player can leave before the task runs, don't modify a player that is already saved
			if(!ctx.getServerHandler().player.hasDisconnected()) task.run();
		});
		return true;
	}
}
