package fermiummixins.wrapper;

import com.pg85.otg.common.LocalMaterialData;
import com.pg85.otg.configuration.customobjects.CustomObjectConfigFile;
import com.pg85.otg.customobjects.bo3.checks.BO3Check;
import com.pg85.otg.customobjects.bo4.BO4Config;
import com.pg85.otg.generator.biome.layers.LayerRNG;
import com.pg85.otg.forge.materials.ForgeMaterialData;
import com.pg85.otg.util.materials.MaterialSet;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.chunk.BlockStateContainer;
import net.minecraft.world.chunk.BlockStatePaletteRegistry;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IBlockStatePalette;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

public abstract class OpenTerrainGeneratorWrapper {
	
	public interface IStructureBlocks {
		
		void fermiummixins$allowUnloading();
		
		void fermiummixins$unloadBlocks();
	}
	
	/**
	 * Returns false if the file of the object still has to be written
	 */
	public static boolean skipRewrite(CustomObjectConfigFile config) {
		//Writing also renames BO4 objects that still use the old file extension
		if(config instanceof BO4Config && config.getFile().getName().toLowerCase().trim().endsWith(".bo3")) return false;
		//The loaded lines of the file are normally only released after writing
		config.reader.flushCache();
		return true;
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
		//Only set once the object is known to be large enough to check whole sections
		public MaterialSet sectionSourceBlocks;
		public long checkedSections;
		public final LocalMaterialData[] sectionMaterials = new LocalMaterialData[64];
		
		/**
		 * Returns a source block from the section if everything in it is a source block, or null if each block has to be checked
		 */
		public LocalMaterialData getSectionMaterial(Chunk chunk, int chunkIndex, int section) {
			int index = section << 2 | chunkIndex;
			if((this.checkedSections & 1L << index) == 0L) {
				this.checkedSections |= 1L << index;
				this.sectionMaterials[index] = findSectionMaterial(chunk.getBlockStorageArray()[section], this.sectionSourceBlocks);
			}
			return this.sectionMaterials[index];
		}
		
		private static LocalMaterialData findSectionMaterial(ExtendedBlockStorage storage, MaterialSet sourceBlocks) {
			if(storage == null) return null;
			IBlockStatePalette palette = getPalette(storage.getData());
			//Larger sections use the ids of all existing blocks instead of their own
			if(palette == null || palette instanceof BlockStatePaletteRegistry) return null;
			
			LocalMaterialData material = null;
			for(int i = 0; i < 256; i++) {
				IBlockState state = palette.getBlockState(i);
				if(state == null) break;
				material = ForgeMaterialData.ofMinecraftBlockState(state);
				if(!sourceBlocks.contains(material)) return null;
			}
			return material;
		}
	}
	
	//Vanilla classes are already loaded before late mixins are able to apply an accessor
	private static final MethodHandle PALETTE_GETTER = findPaletteGetter();
	
	private static MethodHandle findPaletteGetter() {
		try {
			return MethodHandles.lookup().unreflectGetter(ReflectionHelper.findField(BlockStateContainer.class, "palette", "field_186022_c"));
		}
		catch(Exception ex) {
			return null;
		}
	}
	
	private static IBlockStatePalette getPalette(BlockStateContainer container) {
		if(PALETTE_GETTER == null) return null;
		try {
			return (IBlockStatePalette)PALETTE_GETTER.invokeExact(container);
		}
		catch(Throwable ex) {
			return null;
		}
	}
	
	/**
	 * A light check of an object that still has to be done, linked to the previous one
	 */
	public static class DelayedLightCheck {
		
		public final BO3Check check;
		public final int x;
		public final int y;
		public final int z;
		public final DelayedLightCheck next;
		
		public DelayedLightCheck(BO3Check check, int x, int y, int z, DelayedLightCheck next) {
			this.check = check;
			this.x = x;
			this.y = y;
			this.z = z;
			this.next = next;
		}
	}
}
