package fermiummixins.mixin.vanilla;

import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathNavigate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PathNavigate.class)
public interface IPathNavigateAccessor {
	
	@Accessor("entity")
	EntityLiving fermiummixins$getEntity();
}
