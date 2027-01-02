package fermiummixins.mixin.vanilla;

import com.mojang.authlib.GameProfile;
import fermiummixins.wrapper.IInventorySyncPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fix by fonnymunkey
 * The client applies clicks before the server handles them, and the server doesn't send slots that changed from an accepted click
 * If the server sends a slot while a click is still on its way, the older contents overwrite the result of the click on the client
 * The client then shows an empty or wrong slot until something else makes the server send the inventory again
 * Send the inventory once more after the player stops clicking if that could have happened
 */
@Mixin(EntityPlayerMP.class)
public abstract class EntityPlayerMP_InventorySyncMixin extends EntityPlayer implements IInventorySyncPlayer {
	
	@Shadow @Final public MinecraftServer server;
	@Shadow public int ping;
	@Shadow public abstract void sendContainerToPlayer(Container containerIn);
	
	@Unique
	private int fermiummixins$lastSlotSend = -1000;
	@Unique
	private int fermiummixins$lastSlotClick = -1000;
	@Unique
	private boolean fermiummixins$needsSync = false;
	@Unique
	private boolean fermiummixins$handlingClickPacket = false;
	
	public EntityPlayerMP_InventorySyncMixin(World worldIn, GameProfile gameProfileIn) {
		super(worldIn, gameProfileIn);
	}
	
	@Inject(
			method = {"sendSlotContents", "updateHeldItem"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/network/NetHandlerPlayServer;sendPacket(Lnet/minecraft/network/Packet;)V")
	)
	private void fermiummixins_vanillaEntityPlayerMP_sendSlot(CallbackInfo ci) {
		this.fermiummixins$lastSlotSend = this.server.getTickCounter();
	}
	
	@Inject(
			method = "sendAllContents",
			at = @At("HEAD")
	)
	private void fermiummixins_vanillaEntityPlayerMP_sendAllContents(Container containerToSend, NonNullList<ItemStack> itemsList, CallbackInfo ci) {
		this.fermiummixins$lastSlotSend = this.server.getTickCounter();
		if(containerToSend == this.openContainer) this.fermiummixins$needsSync = false;
	}
	
	@Inject(
			method = "onUpdate",
			at = @At("TAIL")
	)
	private void fermiummixins_vanillaEntityPlayerMP_onUpdate(CallbackInfo ci) {
		if(this.fermiummixins$needsSync && this.server.getTickCounter() - this.fermiummixins$lastSlotClick > this.fermiummixins$getCrossingTicks()) {
			this.fermiummixins$needsSync = false;
			this.sendContainerToPlayer(this.openContainer);
		}
	}
	
	@Override
	public void fermiummixins$onSlotClick(boolean compared) {
		int tick = this.server.getTickCounter();
		this.fermiummixins$lastSlotClick = tick;
		if(!compared || tick - this.fermiummixins$lastSlotSend <= this.fermiummixins$getCrossingTicks()) this.fermiummixins$needsSync = true;
	}
	
	@Override
	public boolean fermiummixins$isHandlingClickPacket() {
		return this.fermiummixins$handlingClickPacket;
	}
	
	@Override
	public void fermiummixins$setHandlingClickPacket(boolean handling) {
		this.fermiummixins$handlingClickPacket = handling;
	}
	
	/**
	 * How long after sending a slot the server can still receive clicks made before the client got it
	 * Ping is a slowly updated average, so allow some extra
	 */
	@Unique
	private int fermiummixins$getCrossingTicks() {
		return Math.min(40, 4 + Math.max(0, this.ping) / 40);
	}
}
