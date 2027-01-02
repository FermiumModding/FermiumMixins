package fermiummixins.util;

import org.lwjgl.input.Keyboard;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Keeps track of keys that were already held when a GUI was opened, until they are released
 */
public abstract class HeldKeyTracker {
	
	private static final Set<Integer> heldKeys = new HashSet<>();
	private static Set<Integer> trackedKeys = Collections.emptySet();
	
	public static void setTrackedKeys(Set<Integer> keys) {
		trackedKeys = keys;
	}
	
	public static void onGuiOpened() {
		heldKeys.clear();
		for(int key : trackedKeys) {
			if(key > 0 && Keyboard.isKeyDown(key)) heldKeys.add(key);
		}
	}
	
	public static void onGuiTick() {
		if(!heldKeys.isEmpty()) heldKeys.removeIf(key -> !Keyboard.isKeyDown(key));
	}
	
	public static boolean isHeldSinceOpened(int key) {
		return heldKeys.contains(key);
	}
}
