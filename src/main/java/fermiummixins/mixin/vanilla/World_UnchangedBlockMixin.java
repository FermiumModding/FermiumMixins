package fermiummixins.mixin.vanilla;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class World_UnchangedBlockMixin {
	
	@Shadow(remap = false)
	public boolean captureBlockSnapshots;
	
	/**
	 * Setting a block to the state it already has does nothing, but only after checking its light values first
	 * While capturing snapshots the original has to run, as it already added a snapshot that it needs to remove again
	 */
	@Inject(
			method = "setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/block/state/IBlockState;getLightValue(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;)I", ordinal = 0, remap = false),
			cancellable = true
	)
	private void fermiummixins_vanillaWorld_setBlockState(BlockPos pos, IBlockState newState, int flags, CallbackInfoReturnable<Boolean> cir, @Local(ordinal = 1) IBlockState oldState) {
		if(oldState == newState && !this.captureBlockSnapshots) cir.setReturnValue(false);
	}
}
