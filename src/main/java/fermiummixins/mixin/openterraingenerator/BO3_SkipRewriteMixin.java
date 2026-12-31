package fermiummixins.mixin.openterraingenerator;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.pg85.otg.configuration.customobjects.CustomObjectConfigFile;
import com.pg85.otg.configuration.world.WorldConfig;
import com.pg85.otg.customobjects.bo3.BO3;
import fermiummixins.wrapper.OpenTerrainGeneratorWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BO3.class)
public abstract class BO3_SkipRewriteMixin {
	
	@WrapOperation(
			method = "onEnable",
			at = @At(value = "INVOKE", target = "Lcom/pg85/otg/configuration/io/FileSettingsWriterOTGPlus;writeToFile(Lcom/pg85/otg/configuration/customobjects/CustomObjectConfigFile;Lcom/pg85/otg/configuration/world/WorldConfig$ConfigMode;)V"),
			remap = false
	)
	private void fermiummixins_openTerrainGeneratorBO3_onEnable_skipRewrite(CustomObjectConfigFile config, WorldConfig.ConfigMode configMode, Operation<Void> original) {
		if(!OpenTerrainGeneratorWrapper.skipRewrite(config)) original.call(config, configMode);
	}
}
