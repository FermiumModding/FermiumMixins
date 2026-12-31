package fermiummixins.config;

import fermiumbooter.annotations.MixinConfig;
import fermiummixins.FermiumMixins;
import fermiummixins.util.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = FermiumMixins.MODID)
public class CarryOnConfig {
	
	@Config.Comment("Stops CarryOn from being able to pickup chests that have not had their loot generated")
	@Config.Name("Ungenerated Chest Patch (CarryOn)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.carryon.chest.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.CarryOn_MODID,
			targetVersionRange = "(,1.12.8)",
			desired = true,
			reason = "Requires CarryOn before 1.12.8 (1.12.8+ is a rewrite without the targeted classes)"
	)
	public boolean ungeneratedChestPatch = false;
	
	@Config.Comment("Fixes passengers and riders being killed when an entity is picked up")
	@Config.Name("Passenger Rider Death Fix (CarryOn)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.carryon.position.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.CarryOn_MODID,
			targetVersionRange = "(,1.12.8)",
			desired = true,
			reason = "Requires CarryOn before 1.12.8 (1.12.8+ already fixes this)"
	)
	public boolean positionFix = false;
	
	@Config.Comment("Prevents picking up saddled pigs to prevent dupes")
	@Config.Name("Saddled Pig Fix (CarryOn)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.carryon.pig.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.CarryOn_MODID,
			targetVersionRange = "(,1.12.8)",
			desired = true,
			reason = "Requires CarryOn before 1.12.8 (1.12.8+ is a rewrite without the targeted classes)"
	)
	public boolean saddledPigFix = false;
	
	@Config.Comment("Prevents picking up pack animals such as mules when they have inventories to prevent dupes")
	@Config.Name("Pack Animal Inventory Fix (CarryOn)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.carryon.chesthorse.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.CarryOn_MODID,
			targetVersionRange = "(,1.12.8)",
			desired = true,
			reason = "Requires CarryOn before 1.12.8 (1.12.8+ is a rewrite without the targeted classes)"
	)
	public boolean packAnimalInventoryFix = false;
}