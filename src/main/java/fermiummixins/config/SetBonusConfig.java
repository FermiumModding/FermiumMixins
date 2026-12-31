package fermiummixins.config;

import fermiumbooter.annotations.MixinConfig;
import fermiummixins.FermiumMixins;
import fermiummixins.util.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = FermiumMixins.MODID)
public class SetBonusConfig {
	
	@Config.Comment("Trims the JEI tooltip search tree rebuilt by SetBonus's Dynamic Tooltip Searching to save on a significant amount of memory")
	@Config.Name("Trim JEI Tooltip Search Tree (SetBonus)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.setbonus.jeitooltiptree.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.SetBonus_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean trimJEITooltipSearchTree = false;
	
	@Config.Comment("Replaces the item result cache used by SetBonus equipment filters with a compact version to save on memory")
	@Config.Name("Compact Item Filter Cache (SetBonus/FantasticLib)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.setbonus.itemfiltercache.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.FantasticLib_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean compactItemFilterCache = false;
}
