package fermiummixins.config;

import fermiumbooter.annotations.MixinConfig;
import fermiummixins.FermiumMixins;
import fermiummixins.util.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = FermiumMixins.MODID)
public class OpenTerrainGeneratorConfig {
	
	@Config.Comment("Forces OpenTerrainGenerator to use Vanilla player spawn handling instead of its modified method")
	@Config.Name("Force Vanilla Spawning (OpenTerrainGenerator)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.openterraingenerator.respawn.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.OpenTerrainGenerator_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean forceVanillaSpawning = false;
	
	@Config.Comment("Disables OpenTerrainGenerator's pregenerator which wastes performance as it runs when not active")
	@Config.Name("Force Disable Pregenerator (OpenTerrainGenerator)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.openterraingenerator.pregen.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.OpenTerrainGenerator_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean forceDisablePregenerator = false;
	
	@Config.Comment("Only checks the isle biomes that can spawn between the surrounding biomes instead of all of them, improves chunk generation speed with the same results" + "\n" +
			"Requires OpenTerrainGenerator v9.10 or newer")
	@Config.Name("Biome Layer Performance (OpenTerrainGenerator)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.openterraingenerator.biomelayerperformance.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.OpenTerrainGenerator_MODID,
			targetVersionRange = "[v9.10,)",
			desired = true,
			reason = "Requires OpenTerrainGenerator v9.10 or newer"
	)
	public boolean biomeLayerPerformance = false;
	
	@Config.Comment("Reuses chunk, material and rotation lookups while spawning trees and other BO3 objects" + "\n" +
			"Improves chunk generation speed with the same results" + "\n" +
			"Requires OpenTerrainGenerator v9.10 or newer")
	@Config.Name("Tree Generation Performance (OpenTerrainGenerator)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.openterraingenerator.treeperformance.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.OpenTerrainGenerator_MODID,
			targetVersionRange = "[v9.10,)",
			desired = true,
			reason = "Requires OpenTerrainGenerator v9.10 or newer"
	)
	public boolean treeGenerationPerformance = false;
	
	@Config.Comment("Checks the light level of BO3 objects using the height map when possible, and otherwise only after their other checks passed" + "\n" +
			"Avoids processing light updates multiple times while generating a chunk, improves chunk generation speed with the same results" + "\n" +
			"Requires OpenTerrainGenerator v9.10 or newer")
	@Config.Name("Light Check Performance (OpenTerrainGenerator)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.openterraingenerator.lightcheckperformance.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.OpenTerrainGenerator_MODID,
			targetVersionRange = "[v9.10,)",
			desired = true,
			reason = "Requires OpenTerrainGenerator v9.10 or newer"
	)
	public boolean lightCheckPerformance = false;
	
	@Config.Comment("Checks if an object fits inside the area being generated before comparing its blocks to the world" + "\n" +
			"Improves chunk generation speed with the same results, mostly for presets that try to spawn many large objects")
	@Config.Name("Object Size Check Performance (OpenTerrainGenerator)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.openterraingenerator.objectsizecheck.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.OpenTerrainGenerator_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean objectSizeCheckPerformance = false;
	
	@Config.Comment("Only checks the block below a plant when the block itself is air, improves chunk generation speed with the same results")
	@Config.Name("Plant Generation Performance (OpenTerrainGenerator)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.openterraingenerator.plantperformance.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.OpenTerrainGenerator_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean plantGenerationPerformance = false;
	
	@Config.Comment("Stops structure and object files from being written back to disk every time they are loaded, reduces lag spikes during chunk generation" + "\n" +
			"Files using an older format will no longer be updated, except for BO4 files still using the bo3 extension" + "\n" +
			"Requires OpenTerrainGenerator v9.10 or newer")
	@Config.Name("Skip Rewriting Structure Files (OpenTerrainGenerator)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.openterraingenerator.skipstructurerewrite.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.OpenTerrainGenerator_MODID,
			targetVersionRange = "[v9.10,)",
			desired = true,
			reason = "Requires OpenTerrainGenerator v9.10 or newer"
	)
	public boolean skipRewritingStructureFiles = false;
	
	@Config.Comment("Shares identical biome block replacement entries between y levels to save on a significant amount of memory" + "\n" +
			"Only affects newer versions of OpenTerrainGenerator such as 9.10, does nothing on older versions such as 9.5")
	@Config.Name("Share Replaced Block Entries (OpenTerrainGenerator)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.openterraingenerator.replacedblocksmemory.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.OpenTerrainGenerator_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean shareReplacedBlockEntries = false;
	
	@Config.Comment("Releases the unused capacity of custom object settings readers after they are flushed to save on memory")
	@Config.Name("Trim Flushed Settings Readers (OpenTerrainGenerator)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.openterraingenerator.settingsreadermemory.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.OpenTerrainGenerator_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean trimFlushedSettingsReaders = false;
	
	@Config.Comment("Unloads the blocks of BO4 structures that have not been used recently, and reloads them from their file when needed again" + "\n" +
			"By default every structure stays loaded until the game closes, which can use a significant amount of memory on large presets" + "\n" +
			"Only affects newer versions of OpenTerrainGenerator such as 9.10, does nothing on older versions such as 9.5")
	@Config.Name("Unload Unused Structure Blocks (OpenTerrainGenerator)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.openterraingenerator.structureblockunload.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.OpenTerrainGenerator_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean unloadUnusedStructureBlocks = false;
	
	@Config.Comment("Approximate memory in megabytes that structure blocks can use before the least recently used are unloaded" + "\n" +
			"Lower values save more memory but reload structures from their files more often during world-gen" + "\n" +
			"Requires \"Unload Unused Structure Blocks (OpenTerrainGenerator)\" enabled")
	@Config.Name("Structure Blocks Size Limit")
	@Config.RangeInt(min = 1, max = 4096)
	public int structureBlocksSizeLimit = 256;
	
	@Config.Comment("Seconds that structure blocks can go unused before being unloaded, even if below the size limit" + "\n" +
			"Requires \"Unload Unused Structure Blocks (OpenTerrainGenerator)\" enabled")
	@Config.Name("Structure Blocks Idle Time")
	@Config.RangeInt(min = 1, max = 86400)
	public int structureBlocksIdleTime = 300;
	
	@Config.Comment("Fixes BO4 structures keeping all of their planning data in memory after they have finished being planned")
	@Config.Name("Structure Planning Memory Leak Fix (OpenTerrainGenerator)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.openterraingenerator.structureplanleak.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.OpenTerrainGenerator_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean structurePlanningLeakFix = false;
}