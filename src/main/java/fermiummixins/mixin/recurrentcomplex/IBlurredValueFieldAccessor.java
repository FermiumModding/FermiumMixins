package fermiummixins.mixin.recurrentcomplex;

import ivorius.ivtoolkit.random.BlurredValueField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(BlurredValueField.class)
public interface IBlurredValueFieldAccessor {
	
	@Accessor(value = "values", remap = false)
	List<BlurredValueField.Value> fermiummixins$getValues();
	
	@Accessor(value = "chunks", remap = false)
	BlurredValueField[] fermiummixins$getChunks();
	
	@Accessor(value = "neighborP1", remap = false)
	int[] fermiummixins$getNeighborStart();
	
	@Accessor(value = "neighborP2", remap = false)
	int[] fermiummixins$getNeighborEnd();
}
