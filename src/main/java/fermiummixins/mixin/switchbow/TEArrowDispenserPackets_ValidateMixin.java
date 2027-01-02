package fermiummixins.mixin.switchbow;

import de.Whitedraco.switchbow.proxy.packets.TEArrowDispenserCountPacket;
import de.Whitedraco.switchbow.proxy.packets.TEArrowDispenserRangePacket;
import de.Whitedraco.switchbow.proxy.packets.TEArrowDispenserShootAnglePacket;
import de.Whitedraco.switchbow.tileentity.TileEntityArrowDispenser;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {TEArrowDispenserCountPacket.class, TEArrowDispenserRangePacket.class, TEArrowDispenserShootAnglePacket.class}, remap = false)
public abstract class TEArrowDispenserPackets_ValidateMixin {
	
	@Shadow(remap = false) int x;
	@Shadow(remap = false) int y;
	@Shadow(remap = false) int z;
	
	/**
	 * Position is given by the client, only allow dispensers the player can reach so it can't load chunks or edit others
	 */
	@Inject(
			method = "execute",
			at = @At("HEAD"),
			cancellable = true,
			remap = false
	)
	private void fermiummixins_switchbowTEArrowDispenserPackets_execute(MessageContext ctx, CallbackInfo ci) {
		EntityPlayerMP player = ctx.getServerHandler().player;
		if(player.getDistanceSq(this.x + 0.5D, this.y + 0.5D, this.z + 0.5D) > 64.0D
				|| !(player.world.getTileEntity(new BlockPos(this.x, this.y, this.z)) instanceof TileEntityArrowDispenser)) {
			ci.cancel();
		}
	}
}
