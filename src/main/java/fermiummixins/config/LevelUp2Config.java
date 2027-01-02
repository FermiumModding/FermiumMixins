package fermiummixins.config;

import fermiumbooter.annotations.MixinConfig;
import fermiummixins.FermiumMixins;
import fermiummixins.util.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = FermiumMixins.MODID)
public class LevelUp2Config {
	
	@Config.Comment("Remembers loaded furnaces and brewing stands for the furnace and brewing skills instead of searching every loaded tile entity every tick, improves performance with many tile entities loaded")
	@Config.Name("Furnace Check Performance (LevelUp2)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.levelup2.furnacecheck.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.LevelUp2_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean furnaceCheckPerformance = false;
}
