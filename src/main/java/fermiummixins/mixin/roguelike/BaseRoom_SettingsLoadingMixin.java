package fermiummixins.mixin.roguelike;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiummixins.wrapper.RoguelikeDungeonsWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/**
 * Reads and parses every dungeon settings file for every spawner of a room that has its own spawner settings
 * Uses the already loaded settings instead
 */
@Pseudo
@Mixin(targets = "greymerk.roguelike.dungeon.base.BaseRoom", remap = false)
public abstract class BaseRoom_SettingsLoadingMixin {
	
	@Coerce
	@WrapOperation(
			method = "getSpawnerSettings",
			at = @At(value = "INVOKE", target = "Lgreymerk/roguelike/dungeon/settings/SettingsResolver;getInstance(Lcom/github/fnar/forge/ModLoader;)Lgreymerk/roguelike/dungeon/settings/SettingsResolver;"),
			remap = false
	)
	private Object fermiummixins_roguelikeBaseRoom_getSpawnerSettings(@Coerce Object modLoader, Operation<Object> original) {
		RoguelikeDungeonsWrapper.useLoadedSettings = true;
		try {
			return original.call(modLoader);
		}
		finally {
			RoguelikeDungeonsWrapper.useLoadedSettings = false;
		}
	}
}
