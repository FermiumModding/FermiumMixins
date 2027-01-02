package fermiummixins.mixin.inventorytweaks;

import fermiummixins.util.HeldKeyTracker;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fix by fonnymunkey
 * InventoryTweaks uses the movement keys as click shortcuts, walk forwards moves the clicked item to the section above
 * The cursor starts on top of an item, so attacking while walking and opening the inventory moves that item into the crafting grid
 */
@Pseudo
@Mixin(targets = "invtweaks.InvTweaks", remap = false)
public abstract class InvTweaks_HeldKeysMixin {
	
	@Shadow(remap = false)
	private boolean wasInGUI;
	
	@Inject(
			method = "onTickInGUI",
			at = @At("HEAD"),
			remap = false
	)
	private void fermiummixins_inventoryTweaksInvTweaks_onTickInGUI(GuiScreen guiScreen, CallbackInfo ci) {
		if(!this.wasInGUI) HeldKeyTracker.onGuiOpened();
		else HeldKeyTracker.onGuiTick();
	}
}
