package fermiummixins.wrapper;

import ivorius.ivtoolkit.maze.components.MazePassage;
import ivorius.ivtoolkit.maze.components.MazeRoom;
import net.minecraft.nbt.NBTTagCompound;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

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
	
	public interface IMazeAbility {
		
		/**
		 * Uses the same instance for identical masks and rooms, so that results can be remembered for them
		 * Only keeps the last of each identical mask, the others would always be removed as the last is able to replace them
		 */
		void fermiummixins$shareMasks(Map<Object, Object> sharedMasks, Map<Set<MazeRoom>, Set<MazeRoom>> sharedRooms);
		
		MazePassage fermiummixins$getStart();
		
		MazePassage fermiummixins$getDestination();
		
		/**
		 * @param results remembered results of masks and rooms, only valid for the same reference, rooms, confiner, and connector
		 * @param confiner if null, the ability has to stay inside of the rooms, otherwise it has to stay outside of the rooms and inside of the confiner
		 */
		<C> boolean fermiummixins$canConnect(MazeRoom reference, Set<MazeRoom> rooms, @Nullable Predicate<MazeRoom> confiner, BiPredicate<C, MazePassage> connector, Map<Object, Boolean> results);
	}
	
	public interface IMazeAbilityMask {
		
		Set<MazeRoom> fermiummixins$getRooms();
		
		void fermiummixins$setRooms(Set<MazeRoom> rooms);
		
		Map<MazePassage, Object> fermiummixins$getExits();
	}
}