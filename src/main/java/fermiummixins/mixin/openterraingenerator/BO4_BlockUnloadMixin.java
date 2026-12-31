package fermiummixins.mixin.openterraingenerator;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.pg85.otg.customobjects.bo4.BO4;
import com.pg85.otg.customobjects.bo4.BO4Config;
import fermiummixins.wrapper.OpenTerrainGeneratorWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BO4.class)
public abstract class BO4_BlockUnloadMixin {
	
	@Shadow(remap = false)
	private BO4Config config;
	
	@Inject(
			method = "onEnable",
			at = @At("HEAD"),
			remap = false
	)
	private void fermiummixins_openTerrainGeneratorBO4_onEnable_head(CallbackInfoReturnable<Boolean> cir, @Share("fromFile") LocalBooleanRef fromFile) {
		fromFile.set(this.config == null);
	}
	
	@Inject(
			method = "onEnable",
			at = @At("RETURN"),
			remap = false
	)
	private void fermiummixins_openTerrainGeneratorBO4_onEnable_return(CallbackInfoReturnable<Boolean> cir, @Share("fromFile") LocalBooleanRef fromFile) {
		//Only structures that were read from their file can be reloaded from it
		if(fromFile.get() && cir.getReturnValue() && this.config != null) {
			((OpenTerrainGeneratorWrapper.IStructureBlocks)this.config).fermiummixins$allowUnloading();
		}
	}
}
