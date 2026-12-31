package fermiummixins.wrapper;

import net.minecraft.nbt.NBTTagCompound;

public abstract class RecurrentComplexWrapper {
	
	public interface ICompressedStructure {
		
		void fermiummixins$compress();
		
		/**
		 * @return the world data of the structure, decompressed into a new compound if it is compressed
		 */
		NBTTagCompound fermiummixins$getWorldData();
	}
	
	public interface IReusableWorldData {
		
		/**
		 * Remembers the current tile entities and entities, as using them may modify them
		 */
		void fermiummixins$rememberEntities();
		
		/**
		 * Replaces the tile entities and entities with new copies of the remembered ones
		 */
		void fermiummixins$restoreEntities();
	}
}