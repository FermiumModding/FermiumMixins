package fermiummixins.config;

import fermiumbooter.annotations.MixinConfig;
import fermiummixins.FermiumMixins;
import fermiummixins.util.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = FermiumMixins.MODID)
public class RoguelikeDungeonsConfig {
	
	@Config.Comment("Loads the dungeon settings files once when starting a world instead of multiple times for every dungeon, reduces lag spikes during chunk generation" + "\n" +
			"Changes to the files while in a world require using the settings reload command of Roguelike Dungeons")
	@Config.Name("Dungeon Settings Loading Performance (RoguelikeDungeons)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.roguelike.settingsloading.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.RoguelikeDungeons_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean dungeonSettingsLoadingPerformance = false;
	
	@Config.Comment("Checks if a block is allowed to be replaced by a dungeon with less work, improves dungeon generation speed with the same results")
	@Config.Name("Dungeon Block Check Performance (RoguelikeDungeons)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.roguelike.blockcheck.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.RoguelikeDungeons_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean dungeonBlockCheckPerformance = false;
}
