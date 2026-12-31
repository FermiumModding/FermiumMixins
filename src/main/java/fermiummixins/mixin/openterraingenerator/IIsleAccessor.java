package fermiummixins.mixin.openterraingenerator;

import com.pg85.otg.generator.biome.layers.LayerRNG;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "com.pg85.otg.generator.biome.layers.LayerBiomeInBiome$Isle")
public interface IIsleAccessor {
	
	@Accessor(value = "biomeId", remap = false)
	short fermiummixins$getBiomeId();
	
	@Accessor(value = "chance", remap = false)
	int fermiummixins$getChance();
	
	@Accessor(value = "canSpawnIn", remap = false)
	boolean[] fermiummixins$getCanSpawnIn();
	
	@Accessor(value = "inOcean", remap = false)
	boolean fermiummixins$getInOcean();
	
	@Accessor(value = "rng", remap = false)
	LayerRNG fermiummixins$getRng();
}
