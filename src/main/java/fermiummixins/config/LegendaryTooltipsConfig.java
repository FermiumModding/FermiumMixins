package fermiummixins.config;

import fermiumbooter.annotations.MixinConfig;
import fermiummixins.FermiumMixins;
import fermiummixins.util.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = FermiumMixins.MODID)
public class LegendaryTooltipsConfig {
	
	@Config.Comment("Fixes a memory leak where every item stack that was ever hovered stays in memory until the game is closed")
	@Config.Name("Tooltip Frame Cache Memory Leak Fix (LegendaryTooltips)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.legendarytooltips.framecache.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.LegendaryTooltips_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean tooltipFrameCacheLeakFix = false;
}
