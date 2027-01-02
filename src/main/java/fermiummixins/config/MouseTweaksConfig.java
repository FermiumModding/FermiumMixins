package fermiummixins.config;

import fermiumbooter.annotations.MixinConfig;
import fermiummixins.FermiumMixins;
import fermiummixins.util.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = FermiumMixins.MODID)
public class MouseTweaksConfig {
	
	@Config.Comment("Fixes scrolling done outside of an inventory, such as through the hotbar, being used to move items when an inventory is opened" + "\n" +
			"Causes single items from a stack to be moved into the crafting grid when opening the inventory, only happens when using Thallium")
	@Config.Name("Leftover Scrolling Moving Items Fix (MouseTweaks)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.mousetweaks.leftoverscroll.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.MouseTweaks_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean leftoverScrollFix = false;
}
