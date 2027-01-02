package fermiummixins.config;

import fermiumbooter.annotations.MixinConfig;
import fermiummixins.FermiumMixins;
import fermiummixins.util.ModLoadedUtil;
import net.minecraftforge.common.config.Config;

@MixinConfig(name = FermiumMixins.MODID)
public class InventoryTweaksConfig {
	
	@Config.Comment("Ignores keys already held when opening an inventory for the click shortcuts until they are released" + "\n" +
			"Fixes items being moved into the crafting grid when opening the inventory while walking and attacking")
	@Config.Name("Held Movement Keys Shortcut Fix (InventoryTweaks)")
	@Config.RequiresMcRestart
	@MixinConfig.MixinToggle(lateMixin = "mixins.fermiummixins.late.inventorytweaks.heldkeys.json", defaultValue = false)
	@MixinConfig.CompatHandling(
			modid = ModLoadedUtil.InventoryTweaks_MODID,
			desired = true,
			reason = "Requires mod to properly function"
	)
	public boolean heldKeysShortcutFix = false;
}
