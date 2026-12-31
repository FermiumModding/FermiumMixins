package fermiummixins.mixin.recurrentcomplex;

import fermiummixins.wrapper.RecurrentComplexWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.zip.ZipInputStream;

@Pseudo
@Mixin(targets = "ivorius.reccomplex.world.gen.feature.structure.generic.StructureSaveHandler", remap = false)
public abstract class StructureSaveHandler_CompressMixin {
	
	//Only structures loaded from files, others are temporary or being edited
	@Inject(
			method = "fromZip",
			at = @At("RETURN"),
			remap = false
	)
	private void fermiummixins_recurrentComplexStructureSaveHandler_fromZip(ZipInputStream zipInputStream, CallbackInfoReturnable<Object> cir) {
		if(cir.getReturnValue() instanceof RecurrentComplexWrapper.ICompressedStructure) {
			((RecurrentComplexWrapper.ICompressedStructure)cir.getReturnValue()).fermiummixins$compress();
		}
	}
}