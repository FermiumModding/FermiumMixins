package fermiummixins.config;

import fermiumbooter.annotations.MixinConfig;
import fermiummixins.FermiumMixins;
import fermiummixins.util.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = FermiumMixins.MODID)
public class RecurrentComplexConfig {
	
	@Config.Comment("Keeps the blocks of large loaded structures compressed in memory, and only decompresses them while they are being used" + "\n" +
			"Saves a significant amount of memory with large structures, but makes loading them for generation slightly slower" + "\n" +
			"Recommended to be used with \"Reuse Structure Data During Generation (RecurrentComplex)\"")
	@Config.Name("Compress Loaded Structures (RecurrentComplex)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.recurrentcomplex.compressstructures.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.RecurrentComplex_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean compressLoadedStructures = false;
	
	@Config.Comment("Reuses the data of a structure for each step of generating it, instead of rebuilding all of its blocks for every step" + "\n" +
			"Reduces lag when generating large structures")
	@Config.Name("Reuse Structure Data During Generation (RecurrentComplex)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.recurrentcomplex.reusestructuredata.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.RecurrentComplex_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean reuseStructureData = false;
}