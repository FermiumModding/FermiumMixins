package fermiummixins.mixin.openterraingenerator;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.pg85.otg.OTG;
import com.pg85.otg.common.LocalWorld;
import com.pg85.otg.customobjects.CustomObject;
import com.pg85.otg.customobjects.bo3.BO3;
import com.pg85.otg.customobjects.bo3.checks.BO3Check;
import com.pg85.otg.customobjects.bo3.checks.LightCheck;
import com.pg85.otg.forge.world.ForgeWorld;
import com.pg85.otg.util.ChunkCoordinate;
import fermiummixins.wrapper.OpenTerrainGeneratorWrapper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Reading the light level forces all light updates queued by the chunk generation to be processed first
 * Blocks open to the sky always have the maximum light level, so those are checked using only the height map
 * Any others are checked after the source blocks, as most objects are already unable to spawn because of those
 * None of the checks change the world or use the random, so the order does not affect the result
 */
@Mixin(BO3.class)
public abstract class BO3_LightCheckMixin {
	
	@WrapOperation(
			method = "trySpawnAt",
			at = @At(value = "INVOKE", target = "Lcom/pg85/otg/customobjects/bo3/checks/BO3Check;preventsSpawn(Lcom/pg85/otg/common/LocalWorld;IIILcom/pg85/otg/util/ChunkCoordinate;)Z"),
			remap = false
	)
	private boolean fermiummixins_openTerrainGeneratorBO3_trySpawnAt_delayLightCheck(BO3Check check, LocalWorld localWorld, int x, int y, int z, ChunkCoordinate chunkBeingPopulated, Operation<Boolean> original, @Share("lightCheck") LocalRef<OpenTerrainGeneratorWrapper.DelayedLightCheck> lightCheckRef) {
		//Outside the height and the area being populated the light level is not read from the world
		if(!(check instanceof LightCheck) || !(localWorld instanceof ForgeWorld) || chunkBeingPopulated == null || y < 0 || y > 255 || !OTG.IsInAreaBeingPopulated(x, z, chunkBeingPopulated)) {
			return original.call(check, localWorld, x, y, z, chunkBeingPopulated);
		}
		
		World world = ((ForgeWorld)localWorld).world;
		if(world.provider.hasSkyLight() && y >= world.getChunk(x >> 4, z >> 4).getHeightValue(x & 15, z & 15)) {
			ILightCheckAccessor lightCheck = (ILightCheckAccessor)check;
			return 15 < lightCheck.fermiummixins$getMinLightLevel() || 15 > lightCheck.fermiummixins$getMaxLightLevel();
		}
		
		lightCheckRef.set(new OpenTerrainGeneratorWrapper.DelayedLightCheck(check, x, y, z, lightCheckRef.get()));
		return false;
	}
	
	@WrapOperation(
			method = "trySpawnAt",
			at = @At(value = "INVOKE", target = "Lcom/pg85/otg/OTG;fireCanCustomObjectSpawnEvent(Lcom/pg85/otg/customobjects/CustomObject;Lcom/pg85/otg/common/LocalWorld;III)Z"),
			remap = false
	)
	private boolean fermiummixins_openTerrainGeneratorBO3_trySpawnAt_lightCheck(CustomObject object, LocalWorld localWorld, int x, int y, int z, Operation<Boolean> original, @Local(argsOnly = true) ChunkCoordinate chunkBeingPopulated, @Share("lightCheck") LocalRef<OpenTerrainGeneratorWrapper.DelayedLightCheck> lightCheckRef) {
		for(OpenTerrainGeneratorWrapper.DelayedLightCheck delayed = lightCheckRef.get(); delayed != null; delayed = delayed.next) {
			if(delayed.check.preventsSpawn(localWorld, delayed.x, delayed.y, delayed.z, chunkBeingPopulated)) return false;
		}
		return original.call(object, localWorld, x, y, z);
	}
}
