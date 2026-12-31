package fermiummixins.mixin.recurrentcomplex;

import fermiummixins.util.StructureDataReuse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "ivorius.reccomplex.world.gen.feature.structure.generic.GenericStructure", remap = false)
public abstract class GenericStructure_ReuseMixin {
	
	@Inject(
			method = "constructWorldData",
			at = @At("HEAD"),
			cancellable = true,
			remap = false
	)
	private void fermiummixins_recurrentComplexGenericStructure_constructWorldData_head(CallbackInfoReturnable<Object> cir) {
		Object worldData = StructureDataReuse.get(this);
		if(worldData != null) cir.setReturnValue(worldData);
	}
	
	@Inject(
			method = "constructWorldData",
			at = @At("TAIL"),
			remap = false
	)
	private void fermiummixins_recurrentComplexGenericStructure_constructWorldData_tail(CallbackInfoReturnable<Object> cir) {
		StructureDataReuse.put(this, cir.getReturnValue());
	}
}