package fermiummixins.config;

import fermiumbooter.annotations.MixinConfig;
import fermiummixins.FermiumMixins;
import fermiummixins.util.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = FermiumMixins.MODID)
public class RecurrentComplexConfig {
	
	@Config.Comment("Keeps the blocks of large loaded structures compressed in memory, and only decompresses them while they are being used" + "\n" +
			"Saves a significant amount of memory with large structures, but makes loading them for generation slightly slower" + "\n" +
			"Recommended to be used with \"Reuse Structure Data During Generation (RecurrentComplex)\"" + "\n" +
			"Not recommended to be used with \"recurrent_complex_template_cache\" from Worldgen Mixins, as it keeps uncompressed copies in memory")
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
	
	@Config.Comment("Reuses results while blending structures into the terrain instead of calculating them again for each side of a block" + "\n" +
			"Reduces lag spikes when generating structures, with the same results")
	@Config.Name("Structure Blur Performance (RecurrentComplex)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.recurrentcomplex.blurperformance.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.RecurrentComplex_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean structureBlurPerformance = false;
	
	@Config.Comment("Checks which rooms of a maze can be connected with less work and temporary objects" + "\n" +
			"Reduces lag spikes when generating mazes, with the same results")
	@Config.Name("Maze Generation Performance (RecurrentComplex)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.recurrentcomplex.mazeperformance.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.RecurrentComplex_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean mazeGenerationPerformance = false;
	
	@Config.Comment("Stops generating a maze in the background once it reached \"mazeTimeout\" of Recurrent Complex, which otherwise only stops waiting for it" + "\n" +
			"Those keep using a thread for up to several minutes and can fill up hundreds of megabytes of memory, even though their result is never used")
	@Config.Name("Stop Timed Out Mazes (RecurrentComplex)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.recurrentcomplex.mazetimeout.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.RecurrentComplex_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean stopTimedOutMazes = false;
	
	@Config.Comment("Checks the transformers of a structure for each of its blocks with less temporary objects" + "\n" +
			"Improves structure generation speed with the same results")
	@Config.Name("Structure Transformer Performance (RecurrentComplex)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.recurrentcomplex.transformerperformance.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.RecurrentComplex_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean structureTransformerPerformance = false;
}