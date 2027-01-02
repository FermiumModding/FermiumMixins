package fermiummixins.mixin.inventorytweaks;

import fermiummixins.util.HeldKeyTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Pseudo
@Mixin(targets = "invtweaks.InvTweaksHandlerShortcuts", remap = false)
public abstract class InvTweaksHandlerShortcuts_HeldKeysMixin {
	
	@Shadow(remap = false)
	private Map<Integer, Boolean> pressedKeys;
	
	@Inject(
			method = "loadShortcuts",
			at = @At("RETURN"),
			remap = false
	)
	private void fermiummixins_inventoryTweaksInvTweaksHandlerShortcuts_loadShortcuts(CallbackInfo ci) {
		HeldKeyTracker.setTrackedKeys(this.pressedKeys.keySet());
	}
	
	@Inject(
			method = "updatePressedKeys",
			at = @At("RETURN"),
			remap = false
	)
	private void fermiummixins_inventoryTweaksInvTweaksHandlerShortcuts_updatePressedKeys(CallbackInfo ci) {
		for(Map.Entry<Integer, Boolean> entry : this.pressedKeys.entrySet()) {
			if(entry.getValue() && HeldKeyTracker.isHeldSinceOpened(entry.getKey())) entry.setValue(false);
		}
	}
}
