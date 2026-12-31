package fermiummixins.mixin.quark;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.quark.world.world.underground.UndergroundBiome;

/**
 * Checked for every block of an underground biome, originally gets each neighboring block from the world up to four times
 * Gets each neighboring block once, and skips the other checks for stone as it is never air or replaceable
 */
@Mixin(UndergroundBiome.class)
public abstract class UndergroundBiome_BlockCheckMixin {
	
	@Inject(
			method = "isFloor",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/BlockPos;up()Lnet/minecraft/util/math/BlockPos;", remap = true),
			cancellable = true,
			remap = false
	)
	private void fermiummixins_quarkUndergroundBiome_isFloor(World world, BlockPos pos, IBlockState state, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(fermiummixins$isAirOrReplaceable(world, pos.up()));
	}
	
	@Inject(
			method = "isCeiling",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/BlockPos;down()Lnet/minecraft/util/math/BlockPos;", remap = true),
			cancellable = true,
			remap = false
	)
	private void fermiummixins_quarkUndergroundBiome_isCeiling(World world, BlockPos pos, IBlockState state, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(fermiummixins$isAirOrReplaceable(world, pos.down()));
	}
	
	@Inject(
			method = "getBorderSide",
			at = @At("HEAD"),
			cancellable = true,
			remap = false
	)
	private void fermiummixins_quarkUndergroundBiome_getBorderSide(World world, BlockPos pos, CallbackInfoReturnable<EnumFacing> cir) {
		IBlockState state = world.getBlockState(pos);
		for(EnumFacing facing : EnumFacing.HORIZONTALS) {
			BlockPos offsetPos = pos.offset(facing);
			IBlockState offsetState = world.getBlockState(offsetPos);
			Block block = offsetState.getBlock();
			if(block == Blocks.STONE) continue;
			if((state != offsetState && block.isAir(offsetState, world, offsetPos)) || block.isReplaceable(world, offsetPos)) {
				cir.setReturnValue(facing);
				return;
			}
		}
		cir.setReturnValue(null);
	}
	
	@Unique
	private static boolean fermiummixins$isAirOrReplaceable(World world, BlockPos pos) {
		IBlockState state = world.getBlockState(pos);
		Block block = state.getBlock();
		if(block == Blocks.STONE) return false;
		return block.isAir(state, world, pos) || block.isReplaceable(world, pos);
	}
}
