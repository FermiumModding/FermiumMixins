package fermiummixins.mixin.roguelike;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Checked for every block placed by a dungeon, originally gets the block in the world and creates the block state to compare it to for every irreplaceable block
 * Gets the block in the world once, and compares it directly to the same blocks as in blocksToNotReplace
 */
@Pseudo
@Mixin(targets = "com.github.fnar.minecraft.WorldEditor1_12", remap = false)
public abstract class WorldEditor_BlockCheckMixin {
	
	@Shadow(remap = false)
	@Final
	private World world;
	
	@Inject(
			method = "isIrreplaceableBlock",
			at = @At("HEAD"),
			cancellable = true,
			remap = false
	)
	private void fermiummixins_roguelikeWorldEditor_isIrreplaceableBlock(@Coerce Object coord, CallbackInfoReturnable<Boolean> cir) {
		ICoordAccessor pos = (ICoordAccessor)coord;
		Block block = this.world.getBlockState(new BlockPos(pos.fermiummixins$getX(), pos.fermiummixins$getY(), pos.fermiummixins$getZ())).getBlock();
		cir.setReturnValue(block == Blocks.BED ||
				block == Blocks.BEDROCK ||
				block == Blocks.CHEST ||
				block == Blocks.END_PORTAL ||
				block == Blocks.END_PORTAL_FRAME ||
				block == Blocks.MOB_SPAWNER ||
				block == Blocks.TRAPPED_CHEST);
	}
}
