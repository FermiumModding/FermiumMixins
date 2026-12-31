package fermiummixins.mixin.openterraingenerator;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.pg85.otg.common.LocalMaterialData;
import com.pg85.otg.common.LocalWorld;
import com.pg85.otg.customobjects.bo3.BO3;
import com.pg85.otg.customobjects.bo3.BO3Config;
import com.pg85.otg.forge.materials.ForgeMaterialData;
import com.pg85.otg.forge.world.ForgeWorld;
import com.pg85.otg.util.ChunkCoordinate;
import com.pg85.otg.util.materials.MaterialSet;
import fermiummixins.wrapper.OpenTerrainGeneratorWrapper;
import net.minecraft.block.state.IBlockState;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Every block of a tree is compared to the world before it can spawn, looking up the chunk and material again for each one
 * No blocks are placed until all of them are checked, so the lookups can be reused during the check
 * Large objects also skip reading blocks from sections of a chunk that only contain source blocks
 * These have to be redirects, so that wrapping the same calls from another mod keeps applying around them
 */
@Mixin(BO3.class)
public abstract class BO3_PerformanceMixin {
	
	@Unique
	private static final int fermiummixins$LARGE_BLOCK_COUNT = 2048;
	
	@Shadow(remap = false)
	public abstract BO3Config getSettings();
	
	@Redirect(
			method = "trySpawnAt",
			at = @At(value = "INVOKE", target = "Lcom/pg85/otg/common/LocalWorld;getMaterial(IIILcom/pg85/otg/util/ChunkCoordinate;)Lcom/pg85/otg/common/LocalMaterialData;"),
			remap = false
	)
	private LocalMaterialData fermiummixins_openTerrainGeneratorBO3_trySpawnAt_getMaterial(LocalWorld world, int x, int y, int z, ChunkCoordinate chunkBeingPopulated, @Share("lookup") LocalRef<OpenTerrainGeneratorWrapper.SourceBlockLookup> lookupRef) {
		if(chunkBeingPopulated == null || !(world instanceof ForgeWorld)) return world.getMaterial(x, y, z, chunkBeingPopulated);
		
		//The height and the 2x2 chunk area are already checked before this is called
		int chunkX = x >> 4;
		int chunkZ = z >> 4;
		int offsetX = chunkX - chunkBeingPopulated.getChunkX();
		int offsetZ = chunkZ - chunkBeingPopulated.getChunkZ();
		if(y < 0 || y > 255 || (offsetX & ~1) != 0 || (offsetZ & ~1) != 0) return world.getMaterial(x, y, z, chunkBeingPopulated);
		
		OpenTerrainGeneratorWrapper.SourceBlockLookup lookup = lookupRef.get();
		if(lookup == null) {
			lookup = new OpenTerrainGeneratorWrapper.SourceBlockLookup();
			lookupRef.set(lookup);
		}
		
		int index = offsetX | offsetZ << 1;
		Chunk chunk = lookup.chunks[index];
		if(chunk == null) {
			chunk = ((ForgeWorld)world).world.getChunk(chunkX, chunkZ);
			lookup.chunks[index] = chunk;
		}
		
		if(lookup.sectionSourceBlocks != null) {
			LocalMaterialData sectionMaterial = lookup.getSectionMaterial(chunk, index, y >> 4);
			if(sectionMaterial != null) return sectionMaterial;
		}
		
		IBlockState state = chunk.getBlockState(x & 15, y, z & 15);
		if(state != lookup.state) {
			lookup.material = ForgeMaterialData.ofMinecraftBlockState(state);
			lookup.state = state;
		}
		return lookup.material;
	}
	
	@Redirect(
			method = "trySpawnAt",
			at = @At(value = "INVOKE", target = "Lcom/pg85/otg/util/materials/MaterialSet;contains(Lcom/pg85/otg/common/LocalMaterialData;)Z"),
			remap = false
	)
	private boolean fermiummixins_openTerrainGeneratorBO3_trySpawnAt_contains(MaterialSet sourceBlocks, LocalMaterialData material, @Share("lookup") LocalRef<OpenTerrainGeneratorWrapper.SourceBlockLookup> lookupRef) {
		OpenTerrainGeneratorWrapper.SourceBlockLookup lookup = lookupRef.get();
		if(lookup == null || material == null) return sourceBlocks.contains(material);
		
		if(material != lookup.checkedMaterial) {
			lookup.isSourceBlock = sourceBlocks.contains(material);
			//The source blocks are only available here, so sections are used after the first block
			if(lookup.checkedMaterial == null && this.getSettings().blockCount() >= fermiummixins$LARGE_BLOCK_COUNT) lookup.sectionSourceBlocks = sourceBlocks;
			lookup.checkedMaterial = material;
		}
		return lookup.isSourceBlock;
	}
}
