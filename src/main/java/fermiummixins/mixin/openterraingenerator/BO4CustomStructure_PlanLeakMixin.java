package fermiummixins.mixin.openterraingenerator;

import com.pg85.otg.customobjects.structures.bo4.BO4CustomStructure;
import fermiummixins.FermiumMixins;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;

@Mixin(value = BO4CustomStructure.class, remap = false)
public abstract class BO4CustomStructure_PlanLeakMixin {
	
	//Type of the field is package private, so it can not be shadowed
	@Unique
	private static Field fermiummixins$currentBranchField;
	@Unique
	private static boolean fermiummixins$currentBranchFieldFailed;
	
	/**
	 * OTG clears the rest of its planning data here, but this field still references the full branch tree through its parents
	 * Only used while planning, and is always set again before being read
	 */
	@Inject(
			method = "calculateBranches",
			at = @At("RETURN")
	)
	private void fermiummixins_otgBO4CustomStructure_calculateBranches(CallbackInfo ci) {
		if(fermiummixins$currentBranchFieldFailed) return;
		try {
			if(fermiummixins$currentBranchField == null) {
				Field field = BO4CustomStructure.class.getDeclaredField("currentSpawningRequiredChildrenForOptionalBranch");
				field.setAccessible(true);
				fermiummixins$currentBranchField = field;
			}
			fermiummixins$currentBranchField.set(this, null);
		}
		catch(Exception ex) {
			fermiummixins$currentBranchFieldFailed = true;
			FermiumMixins.LOGGER.error("FermiumMixins failed to clear OTG structure planning data", ex);
		}
	}
}
