package fermiummixins.wrapper;

import com.google.common.collect.MapMaker;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public abstract class LevelUp2Wrapper {
	
	//Weak, as tile entities are also created without ever being loaded into a world, compared by identity and safe to add to from any thread
	private static final Set<TileEntity> MACHINES = Collections.newSetFromMap(new MapMaker().weakKeys().makeMap());
	
	public static void addMachine(TileEntity tile) {
		MACHINES.add(tile);
	}
	
	public static List<TileEntity> getLoadedMachines(World world) {
		List<TileEntity> loaded = new ArrayList<>();
		for(TileEntity tile : MACHINES) {
			if(tile.getWorld() == world && !tile.isInvalid() && world.isBlockLoaded(tile.getPos()) && world.getTileEntity(tile.getPos()) == tile) loaded.add(tile);
		}
		return loaded;
	}
}
