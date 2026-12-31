package fermiummixins.mixin.openterraingenerator;

import com.pg85.otg.customobjects.bo3.checks.LightCheck;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LightCheck.class)
public interface ILightCheckAccessor {
	
	@Accessor(value = "minLightLevel", remap = false)
	int fermiummixins$getMinLightLevel();
	
	@Accessor(value = "maxLightLevel", remap = false)
	int fermiummixins$getMaxLightLevel();
}
