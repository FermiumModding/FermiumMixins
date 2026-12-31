package fermiummixins.mixin.openterraingenerator;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.pg85.otg.forge.generator.OTGChunkGenerator;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(OTGChunkGenerator.class)
public abstract class OTGChunkGenerator_PerformanceMixin {
	
	/**
	 * Large objects often overlap, and setting a block to the state it already has does nothing after first checking its light values
	 */
	@WrapOperation(
			method = "setBlock(IIILcom/pg85/otg/common/LocalMaterialData;Lcom/pg85/otg/util/bo3/NamedBinaryTag;)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z", remap = true),
			remap = false
	)
	private boolean fermiummixins_openTerrainGeneratorOTGChunkGenerator_setBlock(World world, BlockPos pos, IBlockState state, int flags, Operation<Boolean> original) {
		if(world.getBlockState(pos) == state) return false;
		return original.call(world, pos, state, flags);
	}
}
