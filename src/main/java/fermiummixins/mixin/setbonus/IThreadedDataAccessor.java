package fermiummixins.mixin.setbonus;

import mezz.jei.ingredients.ThreadedJEITooltipReloader;
import mezz.jei.suffixtree.GeneralizedSuffixTree;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ThreadedJEITooltipReloader.ThreadedData.class)
public interface IThreadedDataAccessor {
	
	@Accessor(value = "tree", remap = false)
	GeneralizedSuffixTree getTree();
}
