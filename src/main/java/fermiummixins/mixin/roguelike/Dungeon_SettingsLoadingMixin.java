package fermiummixins.mixin.roguelike;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiummixins.wrapper.RoguelikeDungeonsWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/**
 * Reads and parses every dungeon settings file twice for every dungeon, and does not use the result of the first time
 * Skips the first, and uses the already loaded settings for the second
 */
@Pseudo
@Mixin(targets = "greymerk.roguelike.dungeon.Dungeon", remap = false)
public abstract class Dungeon_SettingsLoadingMixin {
	
	@Coerce
	@WrapOperation(
			method = "<init>",
			at = @At(value = "INVOKE", target = "Lgreymerk/roguelike/dungeon/settings/SettingsResolver;getInstance(Lcom/github/fnar/forge/ModLoader;)Lgreymerk/roguelike/dungeon/settings/SettingsResolver;"),
			remap = false
	)
	private Object fermiummixins_roguelikeDungeon_init_settings(@Coerce Object modLoader, Operation<Object> original) {
		return null;
	}
	
	@Coerce
	@WrapOperation(
			method = "getDungeonSettingsMaybe",
			at = @At(value = "INVOKE", target = "Lgreymerk/roguelike/dungeon/settings/SettingsResolver;getInstance(Lcom/github/fnar/forge/ModLoader;)Lgreymerk/roguelike/dungeon/settings/SettingsResolver;"),
			remap = false
	)
	private Object fermiummixins_roguelikeDungeon_getDungeonSettingsMaybe(@Coerce Object modLoader, Operation<Object> original) {
		RoguelikeDungeonsWrapper.useLoadedSettings = true;
		try {
			return original.call(modLoader);
		}
		finally {
			RoguelikeDungeonsWrapper.useLoadedSettings = false;
		}
	}
}
