package fermiummixins.mixin.setbonus.fantasticlib;

import com.fantasticsource.mctools.items.AdvancedItemFilter;
import fermiummixins.util.ItemResultCache;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.LinkedHashMap;

@Mixin(AdvancedItemFilter.class)
public abstract class AdvancedItemFilter_CacheMixin {
	
	@Unique
	private final ItemResultCache fermiummixins$itemResults = new ItemResultCache();
	
	@Redirect(
			method = "matches",
			at = @At(value = "INVOKE", target = "Ljava/util/LinkedHashMap;get(Ljava/lang/Object;)Ljava/lang/Object;"),
			remap = false
	)
	private Object fermiummixins_fantasticLibAdvancedItemFilter_matches_get(LinkedHashMap<Item, Boolean> instance, Object item) {
		return this.fermiummixins$itemResults.get((Item)item);
	}
	
	@Redirect(
			method = "matches",
			at = @At(value = "INVOKE", target = "Ljava/util/LinkedHashMap;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"),
			remap = false
	)
	private Object fermiummixins_fantasticLibAdvancedItemFilter_matches_put(LinkedHashMap<Item, Boolean> instance, Object item, Object result) {
		this.fermiummixins$itemResults.put((Item)item, (Boolean)result);
		return null;
	}
	
	@Redirect(
			method = "resetAllCaches",
			at = @At(value = "INVOKE", target = "Ljava/util/LinkedHashMap;clear()V"),
			remap = false
	)
	private void fermiummixins_fantasticLibAdvancedItemFilter_resetAllCaches(LinkedHashMap<Item, Boolean> instance) {
		this.fermiummixins$itemResults.clear();
	}
}
