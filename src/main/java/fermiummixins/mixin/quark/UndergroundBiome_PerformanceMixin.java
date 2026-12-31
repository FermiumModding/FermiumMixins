package fermiummixins.mixin.quark;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import vazkii.quark.world.world.underground.UndergroundBiome;

/**
 * Finding a wall already finds its border side, so reuse it instead of searching for it again
 */
@Mixin(UndergroundBiome.class)
public abstract class UndergroundBiome_PerformanceMixin {
	
	@Unique
	private BlockPos fermiummixins$borderPos = null;
	
	@Unique
	private EnumFacing fermiummixins$borderSide = null;
	
	@WrapOperation(
			method = "isBorder",
			at = @At(value = "INVOKE", target = "Lvazkii/quark/world/world/underground/UndergroundBiome;getBorderSide(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/EnumFacing;"),
			remap = false
	)
	private EnumFacing fermiummixins_quarkUndergroundBiome_isBorder_store(UndergroundBiome instance, World world, BlockPos pos, Operation<EnumFacing> original) {
		EnumFacing side = original.call(instance, world, pos);
		this.fermiummixins$borderPos = pos;
		this.fermiummixins$borderSide = side;
		return side;
	}
	
	@WrapOperation(
			method = "fill",
			at = @At(value = "INVOKE", target = "Lvazkii/quark/world/world/underground/UndergroundBiome;getBorderSide(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/EnumFacing;"),
			remap = false
	)
	private EnumFacing fermiummixins_quarkUndergroundBiome_fill_reuse(UndergroundBiome instance, World world, BlockPos pos, Operation<EnumFacing> original) {
		//Compared by identity, only the wall check directly before this can have stored the same pos
		boolean stored = this.fermiummixins$borderPos == pos;
		EnumFacing side = this.fermiummixins$borderSide;
		this.fermiummixins$borderPos = null;
		this.fermiummixins$borderSide = null;
		return stored ? side : original.call(instance, world, pos);
	}
}
