package fermiummixins.config;

import fermiumbooter.annotations.MixinConfig;
import fermiummixins.FermiumMixins;
import fermiummixins.util.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = FermiumMixins.MODID)
public class RusticConfig {
	
	@Config.Comment("Skips rendering the faces of iron lattices that are always hidden behind another part of the lattice or the block it is connected to, and caches the result" + "\n" +
			"Improves fps around structures with large amounts of lattices, such as brutal towers")
	@Config.Name("Lattice Hidden Faces Performance (Rustic)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.rustic.latticefaces.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.Rustic_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean latticeHiddenFacesPerformance = false;
}
