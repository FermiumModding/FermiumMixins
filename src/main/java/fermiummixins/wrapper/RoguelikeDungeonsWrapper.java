package fermiummixins.wrapper;

import fermiummixins.FermiumMixins;

import javax.annotation.Nullable;
import java.util.List;

public abstract class RoguelikeDungeonsWrapper {
	
	/**
	 * The settings parsed from the files, in the order they were loaded in, null if they are not loaded or failed to load
	 */
	@Nullable
	public static List<Object> loadedSettings = null;
	
	/**
	 * Only true while a generating dungeon or its rooms get their settings, commands always load the files again
	 */
	public static boolean useLoadedSettings = false;
	
	/**
	 * Loads the settings before the world starts generating, any later load of the files also replaces them
	 */
	public static void loadSettings() {
		loadedSettings = null;
		try {
			Class.forName("greymerk.roguelike.config.RogueConfig").getMethod("reload", boolean.class).invoke(null, false);
			Class<?> modLoader = Class.forName("com.github.fnar.forge.ModLoader");
			Object modLoaderInstance = Class.forName("com.github.fnar.forge.ModLoader1_12").newInstance();
			Class.forName("greymerk.roguelike.dungeon.settings.SettingsResolver").getMethod("getInstance", modLoader).invoke(null, modLoaderInstance);
		}
		catch(Exception ex) {
			FermiumMixins.LOGGER.error("Failed to load Roguelike Dungeons settings, will try again when a dungeon generates", ex);
		}
	}
}
