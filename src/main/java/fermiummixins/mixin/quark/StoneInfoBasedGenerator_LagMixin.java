package fermiummixins.mixin.quark;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import vazkii.quark.world.feature.RevampStoneGen;
import vazkii.quark.world.world.StoneInfoBasedGenerator;

@Mixin(StoneInfoBasedGenerator.class)
public abstract class StoneInfoBasedGenerator_LagMixin {

	/**
	 * Check the cheap distance before the block state lookup
	 */
	@WrapOperation(
			method = "lambda$generateChunkPart$0",
			at = @At(value = "INVOKE", target = "Lvazkii/quark/world/world/StoneInfoBasedGenerator;canPlaceBlock(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Z"),
			remap = false
	)
	private boolean fermiummixins_quarkStoneInfoBasedGenerator_generateChunkPart_distanceFirst(StoneInfoBasedGenerator instance, World world, BlockPos pos, Operation<Boolean> original, @Local(argsOnly = true, ordinal = 0) BlockPos src, @Local(argsOnly = true) RevampStoneGen.StoneInfo info) {
		return pos.distanceSq(src) < (double)(info.clusterSize * info.clusterSize) && original.call(instance, world, pos);
	}

	/**
	 * forEachChunkBlock passes a mutable pos (MultiChunkFeatureGenerator_LagMixin)
	 */
	@ModifyArg(
			method = "lambda$generateChunkPart$0",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z", remap = true),
			index = 0,
			remap = false
	)
	private BlockPos fermiummixins_quarkStoneInfoBasedGenerator_generateChunkPart_immutable(BlockPos pos) {
		return pos.toImmutable();
	}
}
