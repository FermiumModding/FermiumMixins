package fermiummixins.mixin.soundfilters;

import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulscode.sound.Source;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Fix by fonnymunkey
 * Finished sounds stay in the occlusion map for two reasons:
 * Streamed sounds removed after they finished playing are never cleaned up, so they keep their position and look active
 * The map's key ordering allows a tolerance and is not consistent, so some entries can no longer be found to be removed
 */
@Pseudo
@Mixin(targets = "com.tmtravlr.soundfilters.SoundTickHandler", remap = false)
public abstract class SoundTickHandler_FinishedSoundsMixin {
	
	@Shadow(remap = false)
	public static ConcurrentSkipListMap<Object, Object> sourceOcclusionMap;
	
	@Unique
	private static final Field fermiummixins$removedField = fermiummixins$findRemovedField();
	
	@Inject(
			method = "tick",
			at = @At("TAIL"),
			remap = false
	)
	private void fermiummixins_soundFiltersSoundTickHandler_tick(TickEvent.ClientTickEvent event, CallbackInfo ci) {
		if(event.phase != TickEvent.Phase.END || sourceOcclusionMap.isEmpty()) return;
		
		boolean unreachable = false;
		for(Map.Entry<Object, Object> entry : sourceOcclusionMap.entrySet()) {
			if(fermiummixins$isFinished(entry.getValue()) && !sourceOcclusionMap.remove(entry.getKey(), entry.getValue())) {
				unreachable = true;
			}
		}
		if(!unreachable) return;
		
		//Entries that can't be found by their own key can only be dropped by rebuilding the map
		Map<Object, Object> playing = new HashMap<>();
		for(Map.Entry<Object, Object> entry : sourceOcclusionMap.entrySet()) {
			if(!fermiummixins$isFinished(entry.getValue())) playing.put(entry.getKey(), entry.getValue());
		}
		sourceOcclusionMap.clear();
		sourceOcclusionMap.putAll(playing);
	}
	
	@Unique
	private static boolean fermiummixins$isFinished(Object info) {
		Source source = ((IDoubleWithTimeoutAccessor)info).fermiummixins$getSource();
		if(source == null || source.position == null) return true;
		if(fermiummixins$removedField == null) return false;
		try {
			return fermiummixins$removedField.getBoolean(source);
		}
		catch(IllegalAccessException ex) {
			return false;
		}
	}
	
	/**
	 * Field is added to the sound library by Forge while the game loads
	 */
	@Unique
	private static Field fermiummixins$findRemovedField() {
		try {
			return Source.class.getField("removed");
		}
		catch(NoSuchFieldException ex) {
			return null;
		}
	}
}
