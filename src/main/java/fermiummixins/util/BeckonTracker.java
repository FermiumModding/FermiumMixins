package fermiummixins.util;

import net.minecraft.block.BlockBush;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Keeps track of the loaded SRParasites beckons/dispatchers of each world, as infested blocks constantly search for them
 */
public abstract class BeckonTracker {
	
	//Both worlds and entities are only held weakly, so nothing needs to be cleaned up when a world is unloaded
	private static final Map<World, Set<Entity>> LOADED = new WeakHashMap<>();
	
	private static int range = -1;
	private static int rangeY = -1;
	
	public static void onAdded(Entity entity) {
		if(entity.world.isRemote) return;
		LOADED.computeIfAbsent(entity.world, w -> Collections.newSetFromMap(new WeakHashMap<>())).add(entity);
	}
	
	public static void onRemoved(Entity entity) {
		if(entity.world.isRemote) return;
		Set<Entity> entities = LOADED.get(entity.world);
		if(entities != null) entities.remove(entity);
	}
	
	/**
	 * Same result as World.getEntitiesWithinAABB, without having to go through every chunk section in the area
	 */
	public static List<Entity> getWithin(World world, AxisAlignedBB area) {
		Set<Entity> entities = LOADED.get(world);
		if(entities == null || entities.isEmpty()) return new ArrayList<>();
		List<Entity> found = new ArrayList<>();
		for(Entity entity : entities) {
			if(entity.addedToChunk && entity.getEntityBoundingBox().intersects(area)) found.add(entity);
		}
		return found;
	}
	
	/**
	 * Without a beckon in range, all an infested block can do is spawn a new one on top of itself, which requires air or a plant above it
	 */
	public static boolean canInfestationDoAnything(World world, BlockPos pos) {
		IBlockState above = world.getBlockState(pos.up());
		if(above.getMaterial() == Material.AIR || above.getBlock() instanceof BlockBush) return true;
		Set<Entity> entities = LOADED.get(world);
		if(entities == null || entities.isEmpty()) return false;
		loadRange();
		return !getWithin(world, new AxisAlignedBB(pos).grow(range, rangeY, range)).isEmpty();
	}
	
	private static void loadRange() {
		if(range >= 0) return;
		int xz = 0;
		int y = 0;
		try {
			Class<?> config = Class.forName("com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs");
			for(String stage : new String[]{"venkrol", "venkrolsii", "venkrolsiii"}) {
				xz = Math.max(xz, ReflectionHelper.findField(config, stage + "Range").getInt(null));
				y = Math.max(y, ReflectionHelper.findField(config, stage + "RangeY").getInt(null));
			}
		}
		catch(Exception ex) {
			//Largest values the config allows
			xz = 100;
			y = 100;
		}
		rangeY = y + 1;
		range = xz + 1;
	}
}
