package fermiummixins.mixin.openterraingenerator;

import com.pg85.otg.common.LocalWorld;
import com.pg85.otg.customobjects.bo3.BO3;
import com.pg85.otg.customobjects.bo3.BO3Config;
import com.pg85.otg.customobjects.bo3.bo3function.BO3BlockFunction;
import com.pg85.otg.customobjects.structures.CustomStructure;
import com.pg85.otg.util.ChunkCoordinate;
import com.pg85.otg.util.bo3.Rotation;
import fermiummixins.wrapper.OpenTerrainGeneratorWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

/**
 * An object is never able to spawn if any of its blocks are outside the height limit or the 2x2 chunk area being populated
 * This is only found once reaching one of those blocks, after already comparing every block before it to the world
 * Large objects rarely fit inside the area, so check using the size of the object before anything else
 * Nothing is placed and the random is not used before the original check fails, so the result is the same
 */
@Mixin(BO3.class)
public abstract class BO3_SizeCheckMixin {
	
	@Shadow(remap = false)
	public abstract BO3Config getSettings();
	
	@Unique
	private OpenTerrainGeneratorWrapper.ObjectBounds[] fermiummixins$bounds;
	
	@Inject(
			method = "trySpawnAt",
			at = @At("HEAD"),
			cancellable = true,
			remap = false
	)
	private void fermiummixins_openTerrainGeneratorBO3_trySpawnAt(CustomStructure structure, LocalWorld world, Random random, Rotation rotation, int x, int y, int z, int minY, int maxY, int baseY, ChunkCoordinate chunkBeingPopulated, boolean replaceBlocks, CallbackInfoReturnable<Boolean> cir) {
		if(!this.fermiummixins$getBounds(rotation).fits(x, y, z, chunkBeingPopulated)) cir.setReturnValue(false);
	}
	
	@Unique
	private OpenTerrainGeneratorWrapper.ObjectBounds fermiummixins$getBounds(Rotation rotation) {
		if(this.fermiummixins$bounds == null) this.fermiummixins$bounds = new OpenTerrainGeneratorWrapper.ObjectBounds[4];
		
		BO3BlockFunction[] blocks = this.getSettings().getBlocks();
		OpenTerrainGeneratorWrapper.ObjectBounds bounds = this.fermiummixins$bounds[rotation.getRotationId()];
		//The blocks of an object can be replaced
		if(bounds == null || bounds.blocks != blocks) {
			bounds = new OpenTerrainGeneratorWrapper.ObjectBounds(blocks, this.getSettings().blocks(rotation));
			this.fermiummixins$bounds[rotation.getRotationId()] = bounds;
		}
		return bounds;
	}
}
