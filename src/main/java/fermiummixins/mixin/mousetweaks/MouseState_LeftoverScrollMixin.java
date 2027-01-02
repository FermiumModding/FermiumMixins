package fermiummixins.mixin.mousetweaks;

import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fix by fonnymunkey
 * MouseTweaks clears its own scroll amount when a GUI is opened, but reads scrolling from Mouse.getDWheel
 * LWJGL 2 resets that when the mouse is grabbed or released, but the LWJGL 3 replacement used by Thallium does not
 * It then keeps adding up while not in a GUI, such as when scrolling through the hotbar, as nothing else reads it
 * The leftover scrolling then moves items out of the slot under the cursor as soon as the GUI is opened
 */
@Pseudo
@Mixin(targets = {"yalter.mousetweaks.forge.ForgeMouseState", "yalter.mousetweaks.SimpleMouseState"}, remap = false)
public abstract class MouseState_LeftoverScrollMixin {
	
	@Inject(
			method = "clear",
			at = @At("TAIL"),
			remap = false
	)
	private void fermiummixins_mouseTweaksMouseState_clear(CallbackInfo ci) {
		//Reading the amount resets it
		Mouse.getDWheel();
	}
}
