package fermiummixins.mixin.bettermineshafts;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.yungnickyoung.minecraft.bettermineshafts.world.MapGenBetterMineshaft;
import fermiummixins.handlers.ConfigHandler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.MapGenMineshaft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MapGenBetterMineshaft.class, priority = 1001) // 1001 to be valid after worldgen_mixins overwrite
public abstract class MapGenBetterMineshaft_BiomeBlacklistMixin extends MapGenMineshaft {
	
	@ModifyReturnValue(
			method = "canSpawnStructureAtCoords",
			at = @At("RETURN")
	)
	private boolean fermiummixins_betterMineshaftsMapGenBetterMineshaft_canSpawnStructureAtCoords_blacklist(boolean canSpawn, int chunkX, int chunkZ) {
		return canSpawn && !ConfigHandler.BETTERMINESHAFTS_CONFIG.isMineshaftsBlacklistedFromBiome(this.world.getBiomeProvider().getBiome(new BlockPos((chunkX << 4) + 8, 64, (chunkZ << 4) + 8)));
	}
}
