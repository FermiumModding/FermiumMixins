package fermiummixins.mixin.scapeandrunparasites;

import fermiummixins.util.BeckonTracker;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect", remap = false)
public abstract class EntityPStationaryArchitect_TrackMixin extends Entity {
	
	public EntityPStationaryArchitect_TrackMixin(World worldIn) {
		super(worldIn);
	}
	
	@Override
	public void onAddedToWorld() {
		super.onAddedToWorld();
		BeckonTracker.onAdded(this);
	}
	
	@Override
	public void onRemovedFromWorld() {
		super.onRemovedFromWorld();
		BeckonTracker.onRemoved(this);
	}
}
