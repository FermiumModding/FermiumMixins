package fermiummixins.mixin.vanilla;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathWorldListener;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(PathWorldListener.class)
public abstract class PathWorldListener_ReplacedNavigatorMixin {
	
	@Shadow @Final private List<PathNavigate> navigations;
	
	/**
	 * Vanilla only removes the current navigator, which is not the one that was added if it has been replaced since
	 */
	@Inject(
			method = "onEntityRemoved",
			at = @At("TAIL")
	)
	private void fermiummixins_vanillaPathWorldListener_onEntityRemoved(Entity entityIn, CallbackInfo ci) {
		if(entityIn instanceof EntityLiving) {
			this.navigations.removeIf(navigator -> navigator != null && ((IPathNavigateAccessor)navigator).fermiummixins$getEntity() == entityIn);
		}
	}
}
