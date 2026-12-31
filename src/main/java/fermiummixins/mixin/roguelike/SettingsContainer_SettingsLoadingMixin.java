package fermiummixins.mixin.roguelike;

import fermiummixins.wrapper.RoguelikeDungeonsWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * Remembers the settings loaded from the files, and adds those instead of reading the files again when generating a dungeon
 * The builtin settings are still created every time, as those pick a random theme
 */
@Pseudo
@Mixin(targets = "greymerk.roguelike.dungeon.settings.SettingsContainer", remap = false)
public abstract class SettingsContainer_SettingsLoadingMixin {
	
	@Shadow(remap = false)
	public abstract void put(List<Object> dungeonSettings);
	
	@Unique
	private List<Object> fermiummixins$loadingSettings = null;
	
	@Inject(
			method = "loadFiles",
			at = @At("HEAD"),
			cancellable = true,
			remap = false
	)
	private void fermiummixins_roguelikeSettingsContainer_loadFiles_head(CallbackInfoReturnable<Object> cir) {
		if(RoguelikeDungeonsWrapper.useLoadedSettings && RoguelikeDungeonsWrapper.loadedSettings != null) {
			this.put(RoguelikeDungeonsWrapper.loadedSettings);
			cir.setReturnValue(this);
			return;
		}
		//Stays null if loading fails, so that the next dungeon tries again
		RoguelikeDungeonsWrapper.loadedSettings = null;
		this.fermiummixins$loadingSettings = new ArrayList<>();
	}
	
	@Inject(
			method = "put(Lgreymerk/roguelike/dungeon/settings/DungeonSettings;)V",
			at = @At("HEAD"),
			remap = false
	)
	private void fermiummixins_roguelikeSettingsContainer_put(@Coerce Object dungeonSettings, CallbackInfo ci) {
		if(this.fermiummixins$loadingSettings != null) this.fermiummixins$loadingSettings.add(dungeonSettings);
	}
	
	@Inject(
			method = "loadFiles",
			at = @At("RETURN"),
			remap = false
	)
	private void fermiummixins_roguelikeSettingsContainer_loadFiles_return(CallbackInfoReturnable<Object> cir) {
		if(this.fermiummixins$loadingSettings == null) return;
		RoguelikeDungeonsWrapper.loadedSettings = this.fermiummixins$loadingSettings;
		this.fermiummixins$loadingSettings = null;
	}
}
