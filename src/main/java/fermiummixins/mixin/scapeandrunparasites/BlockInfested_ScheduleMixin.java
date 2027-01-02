package fermiummixins.mixin.scapeandrunparasites;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import fermiummixins.util.BeckonTracker;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = {
		"com.dhanantry.scapeandrunparasites.block.BlockInfestedRubble",
		"com.dhanantry.scapeandrunparasites.block.BlockInfestedStain",
		"com.dhanantry.scapeandrunparasites.block.BlockInfestedTrunk"
}, remap = false)
public abstract class BlockInfested_ScheduleMixin {
	
	@WrapWithCondition(
			method = "func_180645_a",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;func_175654_a(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;II)V"),
			remap = false
	)
	private boolean fermiummixins_srparasitesBlockInfested_randomTick(World world, BlockPos pos, Block block, int delay, int priority) {
		IBlockState state = world.getBlockState(pos);
		//Stage 4 and above revert the infestation instead, which does not need a beckon
		return block.getMetaFromState(state) >= 4 || BeckonTracker.canInfestationDoAnything(world, pos);
	}
}
