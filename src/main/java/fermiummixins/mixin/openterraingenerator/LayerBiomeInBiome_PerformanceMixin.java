package fermiummixins.mixin.openterraingenerator;

import com.pg85.otg.common.LocalWorld;
import com.pg85.otg.generator.biome.ArraysCache;
import com.pg85.otg.generator.biome.layers.Layer;
import com.pg85.otg.generator.biome.layers.LayerBiomeInBiome;
import com.pg85.otg.generator.biome.layers.LayerRNG;
import fermiummixins.wrapper.OpenTerrainGeneratorWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;

@Mixin(LayerBiomeInBiome.class)
public abstract class LayerBiomeInBiome_PerformanceMixin extends Layer {
	
	@Shadow(remap = false)
	private List<?> isles;
	
	@Unique
	private OpenTerrainGeneratorWrapper.IsleLookup fermiummixins$isleLookup;
	
	protected LayerBiomeInBiome_PerformanceMixin(long seed, LocalWorld world) {
		super(seed, world);
	}
	
	/**
	 * @author fonnymunkey
	 * @reason every isle biome is checked and seeds its random for every cell even though almost none of them can spawn there,
	 * instead find the isles able to spawn between the surrounding biomes using bitmasks and only handle those, in the same order
	 */
	@Overwrite(remap = false)
	public int[] getInts(LocalWorld world, ArraysCache cache, int x, int z, int xSize, int zSize) {
		OpenTerrainGeneratorWrapper.IsleLookup lookup = this.fermiummixins$isleLookup;
		if(lookup == null || lookup.count != this.isles.size()) {
			lookup = this.fermiummixins$createIsleLookup();
			this.fermiummixins$isleLookup = lookup;
		}
		int words = lookup.words;
		long[] hosts = lookup.hosts;
		long[] oceans = lookup.oceans;
		
		int xSize0 = xSize + 2;
		int[] childInts = this.child.getInts(world, cache, x - 1, z - 1, xSize0, zSize + 2);
		int[] thisInts = cache.getArray(xSize * zSize);
		
		for(int zi = 0; zi < zSize; zi++) {
			for(int xi = 0; xi < xSize; xi++) {
				int selection = childInts[xi + 1 + (zi + 1) * xSize0];
				int nw = childInts[xi + zi * xSize0];
				int ne = childInts[xi + 2 + zi * xSize0];
				int sw = childInts[xi + (zi + 2) * xSize0];
				int se = childInts[xi + 2 + (zi + 2) * xSize0];
				
				boolean ocean = ((selection | nw | ne | sw | se) & LandBit) == 0;
				int nwHosts = this.getBiomeFromLayer(nw) * words;
				int neHosts = this.getBiomeFromLayer(ne) * words;
				int swHosts = this.getBiomeFromLayer(sw) * words;
				int seHosts = this.getBiomeFromLayer(se) * words;
				
				for(int word = 0; word < words; word++) {
					long landIsles = hosts[nwHosts + word] & hosts[neHosts + word] & hosts[swHosts + word] & hosts[seHosts + word];
					long oceanIsles = ocean ? oceans[word] : 0L;
					
					for(long remaining = landIsles | oceanIsles; remaining != 0L; remaining &= remaining - 1L) {
						long bit = remaining & -remaining;
						int isle = (word << 6) + Long.numberOfTrailingZeros(remaining);
						LayerRNG rng = lookup.rngs[isle];
						boolean seeded = false;
						
						//An earlier isle spawning in this cell turns it into land
						if((oceanIsles & bit) != 0L && (selection & LandBit) == 0) {
							rng.initChunkSeed(xi + x, zi + z);
							seeded = true;
							if(rng.nextChunkInt(lookup.chances[isle]) == 0) {
								selection = selection & (IceBit | RiverBits) | LandBit | lookup.biomeIds[isle] | IslandBit | BiomeBitsAreSetBit;
								continue;
							}
						}
						//An earlier isle spawning in this cell also changes which isles can spawn on it
						if((landIsles & bit) != 0L && (hosts[this.getBiomeFromLayer(selection) * words + word] & bit) != 0L) {
							//The second roll in the same cell has to continue from the first
							if(!seeded) rng.initChunkSeed(xi + x, zi + z);
							if(rng.nextChunkInt(lookup.chances[isle]) == 0) {
								selection = selection & (LandBit | IceBit | RiverBits) | lookup.biomeIds[isle] | IslandBit | BiomeBitsAreSetBit;
							}
						}
					}
				}
				
				thisInts[xi + zi * xSize] = selection;
			}
		}
		
		return thisInts;
	}
	
	@Unique
	private OpenTerrainGeneratorWrapper.IsleLookup fermiummixins$createIsleLookup() {
		OpenTerrainGeneratorWrapper.IsleLookup lookup = new OpenTerrainGeneratorWrapper.IsleLookup(this.isles.size(), BiomeBits + 1);
		for(int i = 0; i < lookup.count; i++) {
			IIsleAccessor isle = (IIsleAccessor)this.isles.get(i);
			lookup.biomeIds[i] = isle.fermiummixins$getBiomeId();
			lookup.chances[i] = isle.fermiummixins$getChance();
			lookup.rngs[i] = isle.fermiummixins$getRng();
			
			int word = i >> 6;
			long bit = 1L << i;
			if(isle.fermiummixins$getInOcean()) lookup.oceans[word] |= bit;
			boolean[] canSpawnIn = isle.fermiummixins$getCanSpawnIn();
			for(int biome = 0; biome < canSpawnIn.length && biome <= BiomeBits; biome++) {
				if(canSpawnIn[biome]) lookup.hosts[biome * lookup.words + word] |= bit;
			}
		}
		return lookup;
	}
}
