package fermiummixins.mixin.biomesoplenty;

import biomesoplenty.common.util.block.BlockQuery;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Matches if the position either has enough light or is able to see the sky
 * Reading the light level forces all light updates queued by the chunk generation to be processed first, while seeing the sky only needs the height map
 */
@Mixin(BlockQuery.BlockPosQueryLightAboveAtLeast.class)
public abstract class BlockQueryLightAbove_PerformanceMixin {
	
	@WrapOperation(
			method = "matches",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getLight(Lnet/minecraft/util/math/BlockPos;)I", remap = true),
			remap = false
	)
	private int fermiummixins_biomesOPlentyBlockPosQueryLightAboveAtLeast_matches(World world, BlockPos pos, Operation<Integer> original) {
		//Always matches when able to see the sky, no matter the light level
		if(world.canSeeSky(pos)) return 15;
		return original.call(world, pos);
	}
}
