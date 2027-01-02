package fermiummixins.mixin.vanilla;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

@Mixin(WorldClient.class)
public abstract class WorldClient_SpawnQueueMixin {
	
	@Shadow @Final private Set<Entity> entitySpawnQueue;
	
	/**
	 * Entities get queued to respawn when their chunk unloads, but are never dequeued if they are then removed for good
	 */
	@Inject(
			method = "removeEntity",
			at = @At("TAIL")
	)
	private void fermiummixins_vanillaWorldClient_removeEntity(Entity entityIn, CallbackInfo ci) {
		this.entitySpawnQueue.remove(entityIn);
	}
}
