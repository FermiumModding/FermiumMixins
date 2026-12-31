package fermiummixins.mixin.openterraingenerator;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.pg85.otg.generator.biome.layers.LayerBiomeInBiome;
import com.pg85.otg.generator.biome.layers.LayerRNG;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Every isle biome seeds its random for every cell, but the random is only used if the isle can actually spawn there
 * The seed only depends on the cell, so delaying it until the first use gives the same results
 */
@Mixin(LayerBiomeInBiome.class)
public abstract class LayerBiomeInBiome_PerformanceMixin {
	
	@Redirect(
			method = "getInts",
			at = @At(value = "INVOKE", target = "Lcom/pg85/otg/generator/biome/layers/LayerRNG;initChunkSeed(II)V"),
			remap = false
	)
	private void fermiummixins_openTerrainGeneratorLayerBiomeInBiome_getInts_delaySeed(LayerRNG rng, int x, int z, @Share("seedX") LocalIntRef seedX, @Share("seedZ") LocalIntRef seedZ, @Share("seeded") LocalBooleanRef seeded) {
		seedX.set(x);
		seedZ.set(z);
		seeded.set(false);
	}
	
	@Redirect(
			method = "getInts",
			at = @At(value = "INVOKE", target = "Lcom/pg85/otg/generator/biome/layers/LayerRNG;nextChunkInt(I)I"),
			remap = false
	)
	private int fermiummixins_openTerrainGeneratorLayerBiomeInBiome_getInts_seed(LayerRNG rng, int bound, @Share("seedX") LocalIntRef seedX, @Share("seedZ") LocalIntRef seedZ, @Share("seeded") LocalBooleanRef seeded) {
		//Ocean isles can roll twice for the same cell, the second roll has to continue from the first
		if(!seeded.get()) {
			rng.initChunkSeed(seedX.get(), seedZ.get());
			seeded.set(true);
		}
		return rng.nextChunkInt(bound);
	}
}
