package fermiummixins.config;

import fermiumbooter.annotations.MixinConfig;
import fermiummixins.FermiumMixins;
import fermiummixins.util.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = FermiumMixins.MODID)
public class UndeadRisingConfig {
	
	@Config.Comment("Handles mount special attack packets on the server thread instead of the network thread, which could cause random crashes" + "\n" +
			"Also only allows using the special attack of the mount the player is riding")
	@Config.Name("Packet Thread Safety Fix (UndeadRising)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.undeadrising.packetthread.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.UndeadRising_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean packetThreadFix = false;
}
