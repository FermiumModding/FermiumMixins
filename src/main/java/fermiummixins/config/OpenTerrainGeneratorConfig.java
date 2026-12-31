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
	
	@Config.Comment("Adds additional checks to help prevent OpenTerrainGenerator's SaveToDisk crashing during pregeneration")
	@Config.Name("Save To Disk Crash Improvement (OpenTerrainGenerator)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.openterraingenerator.savetodiskcrash.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.OpenTerrainGenerator_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean saveToDiskCrashImprovement = false;
	
	@Config.Comment("Seconds that populate should wait to try to lock (Do not modify this if you do not know what you are doing)" + "\n" +
			"Requires \"Save To Disk Crash Improvement (OpenTerrainGenerator)\" enabled")
	@Config.Name("Populate Lock Time")
	public int populateLockTime = 10;
	
	@Config.Comment("Seconds that saveToDisk should wait to try to lock (Do not modify this if you do not know what you are doing)" + "\n" +
			"Requires \"Save To Disk Crash Improvement (OpenTerrainGenerator)\" enabled")
	@Config.Name("SaveToDisk Lock Time")
	public int saveToDiskLockTime = 10;
	
	@Config.Comment("Adds additional checks to help prevent OpenTerrainGenerator crashing during world-gen")
	@Config.Name("World Gen Crash Improvement (OpenTerrainGenerator)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.openterraingenerator.worldgencrash.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.OpenTerrainGenerator_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean worldGenCrashImprovement = false;
	
	@Config.Comment("Improves world load speed on large maps such as pregenerated servers")
	@Config.Name("CustomStructureCache Improve Load Speed (OpenTerrainGenerator)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.openterraingenerator.cacheloadspeed.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.OpenTerrainGenerator_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean improveLoadSpeed = false;
	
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
}