package fermiummixins.mixin.doomlikedungeons;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import jaredbgreat.dldungeons.builder.Builder;
import jaredbgreat.dldungeons.planner.Dungeon;
import jaredbgreat.dldungeons.planner.mapping.MapMatrix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Builder.class)
public abstract class Builder_ThemeErrorMixin {

	/**
	 * Dungeons in areas where they are blacklisted/have no theme have no map
	 */
	@WrapWithCondition(
			method = "buildDungeonChunk",
			at = @At(value = "INVOKE", target = "Ljaredbgreat/dldungeons/planner/mapping/MapMatrix;buildInChunk(Ljaredbgreat/dldungeons/planner/Dungeon;II)V"),
			remap = false
	)
	private static boolean fermiummixins_doomlikeDungeonsBuilder_buildDungeonChunk_noMap(MapMatrix instance, Dungeon dungeon, int cx, int cz) {
		return instance != null;
	}
}
