package fermiummixins.mixin.recurrentcomplex;

import fermiummixins.util.StructureDataReuse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "ivorius.reccomplex.world.gen.feature.StructureGenerator", remap = false)
public abstract class StructureGenerator_ReuseMixin {
	
	@Inject(
			method = "generate",
			at = @At("HEAD"),
			remap = false
	)
	private void fermiummixins_recurrentComplexStructureGenerator_generate_head(CallbackInfoReturnable<Object> cir) {
		StructureDataReuse.start(this);
	}
	
	@Inject(
			method = "generate",
			at = @At("RETURN"),
			remap = false
	)
	private void fermiummixins_recurrentComplexStructureGenerator_generate_return(CallbackInfoReturnable<Object> cir) {
		StructureDataReuse.stop(this);
	}
}