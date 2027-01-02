package fermiummixins.mixin.lycanitesmobs;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.lycanitesmobs.core.entity.navigate.CreatureNodeProcessor;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.NodeProcessor;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Large creatures check every block their body would touch for every step, reading the same blocks many times per search
 * Neither the blocks nor the creature can change during a search, so the results only need to be calculated once
 */
@Mixin(CreatureNodeProcessor.class)
public abstract class CreatureNodeProcessor_PathCacheMixin extends NodeProcessor {
	
	//Type of a single block, null while not searching
	@Unique
	private Long2ObjectOpenHashMap<PathNodeType> fermiummixins$blockTypes = null;
	
	//Type of all blocks the creature would touch when standing at the position, null while not searching
	@Unique
	private Long2ObjectOpenHashMap<PathNodeType> fermiummixins$creatureTypes = null;
	
	@Inject(
			method = "init",
			at = @At("RETURN")
	)
	private void fermiummixins_lycanitesMobsCreatureNodeProcessor_init(IBlockAccess source, EntityLiving mob, CallbackInfo ci) {
		this.fermiummixins$blockTypes = new Long2ObjectOpenHashMap<>();
		this.fermiummixins$creatureTypes = new Long2ObjectOpenHashMap<>();
	}
	
	@Inject(
			method = "postProcess",
			at = @At("HEAD")
	)
	private void fermiummixins_lycanitesMobsCreatureNodeProcessor_postProcess(CallbackInfo ci) {
		this.fermiummixins$blockTypes = null;
		this.fermiummixins$creatureTypes = null;
	}
	
	@WrapMethod(
			method = "getPathNodeType(Lnet/minecraft/world/IBlockAccess;III)Lnet/minecraft/pathfinding/PathNodeType;"
	)
	private PathNodeType fermiummixins_lycanitesMobsCreatureNodeProcessor_getPathNodeType_block(IBlockAccess world, int x, int y, int z, Operation<PathNodeType> original) {
		Long2ObjectOpenHashMap<PathNodeType> cache = this.fermiummixins$blockTypes;
		if(cache == null || world != this.blockaccess || y < 0 || y > 255) return original.call(world, x, y, z);
		long key = fermiummixins$key(x, y, z);
		PathNodeType type = cache.get(key);
		if(type == null) {
			type = original.call(world, x, y, z);
			cache.put(key, type);
		}
		return type;
	}
	
	@WrapMethod(
			method = "getPathNodeType(Lnet/minecraft/entity/EntityLiving;III)Lnet/minecraft/pathfinding/PathNodeType;",
			remap = false
	)
	private PathNodeType fermiummixins_lycanitesMobsCreatureNodeProcessor_getPathNodeType_creature(EntityLiving mob, int x, int y, int z, Operation<PathNodeType> original) {
		Long2ObjectOpenHashMap<PathNodeType> cache = this.fermiummixins$creatureTypes;
		if(cache == null || mob != this.entity || y < 0 || y > 255) return original.call(mob, x, y, z);
		long key = fermiummixins$key(x, y, z);
		PathNodeType type = cache.get(key);
		if(type == null) {
			type = original.call(mob, x, y, z);
			cache.put(key, type);
		}
		return type;
	}
	
	@Unique
	private static long fermiummixins$key(int x, int y, int z) {
		return ((long)x & 0x3FFFFFFL) << 38 | ((long)z & 0x3FFFFFFL) << 12 | (long)y;
	}
}
