package fermiummixins.mixin.legendarytooltips;

import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Fix by fonnymunkey
 * Cache is keyed by individual ItemStack objects and never drops any, keeping every stack that was ever hovered in memory
 */
@Pseudo
@Mixin(targets = "com.anthonyhilyard.legendarytooltips.LegendaryTooltipsConfig", remap = false)
public abstract class LegendaryTooltipsConfig_FrameCacheMixin {
	
	@Shadow(remap = false) @Final @Mutable
	private transient Map<ItemStack, Integer> frameLevelCache;
	
	@Inject(
			method = "<init>",
			at = @At("RETURN"),
			remap = false
	)
	private void fermiummixins_legendaryTooltipsLegendaryTooltipsConfig_init(File file, CallbackInfo ci) {
		this.frameLevelCache = new WeakHashMap<>(this.frameLevelCache);
	}
}
