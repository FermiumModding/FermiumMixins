package fermiummixins.config;

import fermiumbooter.annotations.MixinConfig;
import fermiummixins.FermiumMixins;
import fermiummixins.util.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = FermiumMixins.MODID)
public class ScapeAndRunParasitesConfig {
	
	@Config.Comment("Infested blocks look up nearby beckons from a list instead of searching every chunk around them, and covered infested blocks no longer queue block updates while no beckon is in range" + "\n" +
			"Improves server performance and world saving in areas with large amounts of infested blocks, such as abyssal rift biomes" + "\n" +
			"Compatible with the Infestation Performance Overhaul option from SRPMixins")
	@Config.Name("Infested Block Update Performance (ScapeAndRunParasites)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.scapeandrunparasites.infestedblocks.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.ScapeAndRunParasites_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean infestedBlockUpdatePerformance = false;
}
