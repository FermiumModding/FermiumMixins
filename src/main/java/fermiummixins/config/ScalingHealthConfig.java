package fermiummixins.config;

import fermiumbooter.annotations.MixinConfig;
import fermiummixins.FermiumMixins;
import fermiummixins.util.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = FermiumMixins.MODID)
public class ScalingHealthConfig {
	
	@Config.Comment("Fixes the Packet Delay config being ignored when sending the data of other players, which sends it every 5 ticks instead of every 5 times the configured delay")
	@Config.Name("Player Data Packet Delay Fix (ScalingHealth)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.scalinghealth.packetdelay.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.ScalingHealth_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean packetDelayFix = false;
}
