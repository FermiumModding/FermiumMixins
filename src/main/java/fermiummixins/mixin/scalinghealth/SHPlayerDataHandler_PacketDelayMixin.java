package fermiummixins.mixin.scalinghealth;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.silentchaos512.scalinghealth.config.Config;
import net.silentchaos512.scalinghealth.utils.SHPlayerDataHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = SHPlayerDataHandler.EventHandler.class, remap = false)
public abstract class SHPlayerDataHandler_PacketDelayMixin {
	
	/**
	 * Original check is "time % 5 * delay == 0", which runs every 5 ticks no matter the delay, instead of "time % (5 * delay) == 0"
	 * Return a time that gives the original check the intended result
	 */
	@ModifyExpressionValue(
			method = "onPlayerTick",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getTotalWorldTime()J", remap = true),
			remap = false
	)
	private long fermiummixins_scalingHealthSHPlayerDataHandler_onPlayerTick(long original) {
		return original % (5L * (long)Config.PACKET_DELAY) == 0L ? 0L : 1L;
	}
}
