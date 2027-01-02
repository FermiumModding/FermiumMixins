package fermiummixins.mixin.scapeandrunparasites;

import fermiummixins.util.BeckonTracker;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

/**
 * Higher priority so that it also applies to the overwrite from the Infestation Performance Overhaul of SRPMixins
 */
@Pseudo
@Mixin(targets = "com.dhanantry.scapeandrunparasites.util.ParasiteEventWorld", remap = false, priority = 1500)
public abstract class ParasiteEventWorld_BeckonSearchMixin {
	
	@Redirect(
			method = "canInfestBlock",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;func_72872_a(Ljava/lang/Class;Lnet/minecraft/util/math/AxisAlignedBB;)Ljava/util/List;"),
			remap = false
	)
	private static List<Entity> fermiummixins_srparasitesParasiteEventWorld_canInfestBlock(World world, Class<?> clazz, AxisAlignedBB area) {
		return BeckonTracker.getWithin(world, area);
	}
}
