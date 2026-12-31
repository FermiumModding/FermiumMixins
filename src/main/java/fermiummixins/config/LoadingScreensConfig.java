package fermiummixins.config;

import fermiumbooter.annotations.MixinConfig;
import fermiummixins.FermiumMixins;
import fermiummixins.util.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = FermiumMixins.MODID)
public class LoadingScreensConfig {
	
	@Config.Comment("Makes LoadingScreens only read the size of its images during startup, instead of fully decoding every image just to get its size" + "\n" +
			"Reduces game load time when using many or large loading screen images")
	@Config.Name("Faster Image Loading (LoadingScreens)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.loadingscreens.fasterimageloading.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.LoadingScreens_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean fasterImageLoading = false;
}
