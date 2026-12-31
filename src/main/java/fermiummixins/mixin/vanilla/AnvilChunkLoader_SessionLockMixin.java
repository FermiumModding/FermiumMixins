package fermiummixins.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.World;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilChunkLoader.class)
public abstract class AnvilChunkLoader_SessionLockMixin {
	
	@Unique
	private static final long fermiummixins$CHECK_INTERVAL = 5_000_000_000L;
	
	@Unique
	private boolean fermiummixins$sessionChecked = false;
	
	@Unique
	private long fermiummixins$lastSessionCheck = 0L;
	
	/**
	 * Reads session.lock from the disk, which does not need to happen for every single chunk
	 */
	@WrapOperation(
			method = "saveChunk",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;checkSessionLock()V")
	)
	private void fermiummixins_vanillaAnvilChunkLoader_saveChunk_sessionLock(World world, Operation<Void> original) {
		long now = System.nanoTime();
		if(this.fermiummixins$sessionChecked && now - this.fermiummixins$lastSessionCheck < fermiummixins$CHECK_INTERVAL) return;
		//Throws if the lock was lost, in which case the next chunk has to check again
		this.fermiummixins$sessionChecked = false;
		original.call(world);
		this.fermiummixins$sessionChecked = true;
		this.fermiummixins$lastSessionCheck = now;
	}
}
