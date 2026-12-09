package fermiummixins.mixin.quark;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vazkii.quark.world.world.MultiChunkFeatureGenerator;

@Mixin(MultiChunkFeatureGenerator.class)
public abstract class MultiChunkFeatureGenerator_LagMixin {

	/**
	 * Reuse one mutable pos for all blocks of the chunk instead of allocating a new one per block
	 */
	@WrapOperation(
			method = "forEachChunkBlock",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/BlockPos;add(III)Lnet/minecraft/util/math/BlockPos;", ordinal = 1, remap = true),
			remap = false
	)
	private BlockPos fermiummixins_quarkMultiChunkFeatureGenerator_forEachChunkBlock_mutable(BlockPos first, int x, int y, int z, Operation<BlockPos> original, @Share("mutable") LocalRef<BlockPos.MutableBlockPos> mutable) {
		BlockPos.MutableBlockPos pos = mutable.get();
		if(pos == null) {
			pos = new BlockPos.MutableBlockPos();
			mutable.set(pos);
		}
		return pos.setPos(first.getX() + x, first.getY() + y, first.getZ() + z);
	}
}
