package fermiummixins.mixin.levelup2;

import fermiummixins.wrapper.LevelUp2Wrapper;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBrewingStand;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "levelup2.skills.crafting.BrewingEfficiencyBonus", remap = false)
public abstract class BrewingEfficiencyBonus_PerformanceMixin {
	
	@Inject(
			method = "registerStandCapability",
			at = @At("RETURN"),
			remap = false
	)
	private void fermiummixins_levelUp2BrewingEfficiencyBonus_registerStandCapability(AttachCapabilitiesEvent<TileEntity> evt, CallbackInfo ci) {
		if(evt.getObject() instanceof TileEntityBrewingStand) LevelUp2Wrapper.addMachine(evt.getObject());
	}
}
