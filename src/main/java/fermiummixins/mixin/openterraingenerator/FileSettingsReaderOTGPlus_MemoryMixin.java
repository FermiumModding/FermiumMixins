package fermiummixins.mixin.openterraingenerator;

import com.pg85.otg.configuration.io.FileSettingsReaderOTGPlus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(FileSettingsReaderOTGPlus.class)
public abstract class FileSettingsReaderOTGPlus_MemoryMixin {
	
	@Shadow(remap = false) @Final
	private List<?> configFunctions;
	
	@Inject(
			method = "flushCache",
			at = @At("RETURN"),
			remap = false
	)
	private void fermiummixins_openTerrainGeneratorFileSettingsReaderOTGPlus_flushCache(CallbackInfo ci) {
		if(this.configFunctions instanceof ArrayList) ((ArrayList<?>)this.configFunctions).trimToSize();
	}
}
