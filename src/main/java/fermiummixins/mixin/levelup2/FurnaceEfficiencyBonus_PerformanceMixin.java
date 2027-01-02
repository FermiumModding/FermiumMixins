package fermiummixins.mixin.levelup2;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.llamalad7.mixinextras.sugar.Local;
import fermiummixins.wrapper.LevelUp2Wrapper;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Searches every loaded tile entity every tick for furnaces and brewing stands
 * Remembers them when they get the capability instead
 */
@Pseudo
@Mixin(targets = "levelup2.skills.crafting.FurnaceEfficiencyBonus", remap = false)
public abstract class FurnaceEfficiencyBonus_PerformanceMixin {
	
	@Inject(
			method = "registerFurnaceCapability",
			at = @At("RETURN"),
			remap = false
	)
	private void fermiummixins_levelUp2FurnaceEfficiencyBonus_registerFurnaceCapability(AttachCapabilitiesEvent<TileEntity> evt, CallbackInfo ci) {
		if(evt.getObject() instanceof TileEntityFurnace) LevelUp2Wrapper.addMachine(evt.getObject());
	}
	
	@ModifyReceiver(
			method = "doFurnaceTicks",
			at = @At(value = "INVOKE", target = "Ljava/util/List;stream()Ljava/util/stream/Stream;"),
			remap = false
	)
	private List<TileEntity> fermiummixins_levelUp2FurnaceEfficiencyBonus_doFurnaceTicks(List<TileEntity> tiles, @Local(argsOnly = true) TickEvent.WorldTickEvent evt) {
		return LevelUp2Wrapper.getLoadedMachines(evt.world);
	}
}
