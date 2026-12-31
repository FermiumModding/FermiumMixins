package fermiummixins.mixin.setbonus;

import com.llamalad7.mixinextras.sugar.Local;
import mezz.jei.ingredients.ThreadedJEITooltipReloader;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThreadedJEITooltipReloader.class)
public abstract class ThreadedJEITooltipReloader_TrimMixin {
	
	/**
	 * JEI trims its own search trees after building them, but SetBonus does not trim the tree it replaces JEI's with
	 * Trim on the reload thread before the tree is handed over to the client thread
	 */
	@Inject(
			method = "lambda$static$0",
			at = @At(value = "FIELD", target = "Lmezz/jei/ingredients/ThreadedJEITooltipReloader;PROCESSED_DATA:Lmezz/jei/ingredients/ThreadedJEITooltipReloader$ThreadedData;", opcode = Opcodes.PUTSTATIC),
			remap = false
	)
	private static void fermiummixins_setBonusThreadedJEITooltipReloader_run(CallbackInfo ci, @Local ThreadedJEITooltipReloader.ThreadedData workingData) {
		((IThreadedDataAccessor)workingData).getTree().trimToSize();
	}
}
