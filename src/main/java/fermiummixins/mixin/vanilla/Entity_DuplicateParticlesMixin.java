package fermiummixins.mixin.vanilla;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public abstract class Entity_DuplicateParticlesMixin {
	
	/**
	 * Both methods also run on the client for every entity it knows of, which spawns the same particles by itself
	 */
	@WrapWithCondition(
			method = {"doWaterSplashEffect", "createRunningParticles"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnParticle(Lnet/minecraft/util/EnumParticleTypes;DDDDDD[I)V")
	)
	private boolean fermiummixins_vanillaEntity_clientParticles(World world, EnumParticleTypes type, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, int[] parameters) {
		return world.isRemote;
	}
}
