package fermiummixins.mixin.openterraingenerator;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.pg85.otg.configuration.biome.settings.ReplacedBlocksMatrix;
import fermiummixins.FermiumMixins;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import org.apache.logging.log4j.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mixin(ReplacedBlocksMatrix.class)
public abstract class ReplacedBlocksMatrix_MemoryMixin {
	
	@ModifyArg(
			method = "computeMaps",
			at = @At(value = "INVOKE", target = "Ljava/util/Arrays;fill([Ljava/lang/Object;Ljava/lang/Object;)V"),
			index = 0,
			remap = false
	)
	private Object[] fermiummixins_openTerrainGeneratorReplacedBlocksMatrix_computeMaps_capture(Object[] targetsAtHeights, @Share("targets") LocalRef<Object[]> targets) {
		targets.set(targetsAtHeights);
		return targetsAtHeights;
	}
	
	@Inject(
			method = "computeMaps",
			at = @At("RETURN"),
			remap = false
	)
	private void fermiummixins_openTerrainGeneratorReplacedBlocksMatrix_computeMaps_share(CallbackInfo ci, @Share("targets") LocalRef<Object[]> targets) {
		Object[] targetsAtHeights = targets.get();
		if(targetsAtHeights == null || fermiummixins$reflectionFailed) return;
		
		try {
			List<Object> uniqueEntries = new ArrayList<>();
			for(int y = 0; y < targetsAtHeights.length; y++) {
				Object entry = targetsAtHeights[y];
				if(entry == null) continue;
				if(fermiummixins$targetsWithoutBlockData == null) fermiummixins$reflectFields(entry.getClass());
				
				Map<?, ?> withoutBlockData = (Map<?, ?>)fermiummixins$targetsWithoutBlockData.get(entry);
				Map<?, ?> withBlockData = (Map<?, ?>)fermiummixins$targetsWithBlockData.get(entry);
				
				Object shared = null;
				for(Object unique : uniqueEntries) {
					if(fermiummixins$isSame(withoutBlockData, (Map<?, ?>)fermiummixins$targetsWithoutBlockData.get(unique))
							&& fermiummixins$isSame(withBlockData, (Map<?, ?>)fermiummixins$targetsWithBlockData.get(unique))) {
						shared = unique;
						break;
					}
				}
				
				if(shared != null) {
					targetsAtHeights[y] = shared;
				}
				else {
					fermiummixins$trim(withoutBlockData);
					fermiummixins$trim(withBlockData);
					uniqueEntries.add(entry);
				}
			}
		}
		catch(ReflectiveOperationException ex) {
			fermiummixins$reflectionFailed = true;
			FermiumMixins.LOGGER.log(Level.WARN, "FermiumMixins failed to reflect OTG ReplaceBlockEntry, replaced block entries will not be shared", ex);
		}
	}
	
	@Unique
	private static volatile boolean fermiummixins$reflectionFailed = false;
	
	@Unique
	private static volatile Field fermiummixins$targetsWithoutBlockData = null;
	
	@Unique
	private static volatile Field fermiummixins$targetsWithBlockData = null;
	
	@Unique
	private static void fermiummixins$reflectFields(Class<?> entryClass) throws ReflectiveOperationException {
		Field withBlockData = entryClass.getDeclaredField("targetsWithBlockData");
		withBlockData.setAccessible(true);
		Field withoutBlockData = entryClass.getDeclaredField("targetsWithoutBlockData");
		withoutBlockData.setAccessible(true);
		//Set the null checked field last
		fermiummixins$targetsWithBlockData = withBlockData;
		fermiummixins$targetsWithoutBlockData = withoutBlockData;
	}
	
	@Unique
	private static boolean fermiummixins$isSame(Map<?, ?> first, Map<?, ?> second) {
		if(first.size() != second.size()) return false;
		for(Map.Entry<?, ?> entry : first.entrySet()) {
			//Values are never null
			if(second.get(entry.getKey()) != entry.getValue()) return false;
		}
		return true;
	}
	
	@Unique
	private static void fermiummixins$trim(Map<?, ?> map) {
		if(map instanceof Reference2ReferenceOpenHashMap) ((Reference2ReferenceOpenHashMap<?, ?>)map).trim();
	}
}
