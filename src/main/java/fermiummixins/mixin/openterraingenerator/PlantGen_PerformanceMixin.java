package fermiummixins.mixin.openterraingenerator;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.pg85.otg.common.LocalMaterialData;
import com.pg85.otg.common.LocalWorld;
import com.pg85.otg.generator.resource.PlantGen;
import com.pg85.otg.util.ChunkCoordinate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlantGen.class)
public abstract class PlantGen_PerformanceMixin {
	
	/**
	 * The block below is only used if the block itself is air
	 */
	@WrapOperation(
			method = "spawn",
			at = @At(value = "INVOKE", target = "Lcom/pg85/otg/common/LocalWorld;getMaterial(IIILcom/pg85/otg/util/ChunkCoordinate;)Lcom/pg85/otg/common/LocalMaterialData;", ordinal = 1),
			remap = false
	)
	private LocalMaterialData fermiummixins_openTerrainGeneratorPlantGen_spawn_airFirst(LocalWorld world, int x, int y, int z, ChunkCoordinate chunkBeingPopulated, Operation<LocalMaterialData> original, @Local(ordinal = 0) LocalMaterialData worldMaterial) {
		if(worldMaterial == null || !worldMaterial.isAir()) return null;
		return original.call(world, x, y, z, chunkBeingPopulated);
	}
}
