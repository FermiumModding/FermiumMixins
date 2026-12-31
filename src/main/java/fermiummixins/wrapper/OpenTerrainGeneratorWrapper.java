package fermiummixins.wrapper;

import com.pg85.otg.common.LocalMaterialData;
import com.pg85.otg.generator.biome.layers.LayerRNG;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.chunk.Chunk;

public abstract class OpenTerrainGeneratorWrapper {
	
	public interface IStructureBlocks {
		
		void fermiummixins$allowUnloading();
		
		void fermiummixins$unloadBlocks();
	}
	
	/**
	 * The isles of a biome layer, with a bit per isle for each biome they can spawn in
	 */
	public static class IsleLookup {
		
		public final int count;
		public final int words;
		public final long[] hosts;
		public final long[] oceans;
		public final int[] biomeIds;
		public final int[] chances;
		public final LayerRNG[] rngs;
		
		public IsleLookup(int count, int biomes) {
			this.count = count;
			this.words = (count + 63) >> 6;
			this.hosts = new long[biomes * this.words];
			this.oceans = new long[this.words];
			this.biomeIds = new int[count];
			this.chances = new int[count];
			this.rngs = new LayerRNG[count];
		}
	}
	
	/**
	 * What was last looked up while checking the blocks of one object, only valid for that check
	 */
	public static class SourceBlockLookup {
		
		public final Chunk[] chunks = new Chunk[4];
		public IBlockState state;
		public LocalMaterialData material;
		public LocalMaterialData checkedMaterial;
		public boolean isSourceBlock;
	}
}
