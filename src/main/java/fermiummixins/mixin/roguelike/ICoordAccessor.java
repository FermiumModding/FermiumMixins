package fermiummixins.mixin.roguelike;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "greymerk.roguelike.worldgen.Coord", remap = false)
public interface ICoordAccessor {
	
	@Accessor(value = "x", remap = false)
	int fermiummixins$getX();
	
	@Accessor(value = "y", remap = false)
	int fermiummixins$getY();
	
	@Accessor(value = "z", remap = false)
	int fermiummixins$getZ();
}
