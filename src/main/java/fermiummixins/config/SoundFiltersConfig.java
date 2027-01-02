package fermiummixins.config;

import fermiumbooter.annotations.MixinConfig;
import fermiummixins.FermiumMixins;
import fermiummixins.util.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = FermiumMixins.MODID)
public class SoundFiltersConfig {
	
	@Config.Comment("Fixes a memory leak where finished sounds stay in memory and keep being checked for walls every tick until the game is closed")
	@Config.Name("Finished Sounds Memory Leak Fix (SoundFilters)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.soundfilters.finishedsounds.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.SoundFilters_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean finishedSoundsLeakFix = false;
}
