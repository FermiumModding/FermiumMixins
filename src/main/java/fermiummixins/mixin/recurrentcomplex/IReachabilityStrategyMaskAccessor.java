package fermiummixins.mixin.recurrentcomplex;

import fermiummixins.wrapper.RecurrentComplexWrapper;
import ivorius.ivtoolkit.maze.components.MazePassage;
import ivorius.ivtoolkit.maze.components.MazeRoom;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import java.util.Set;

@Pseudo
@Mixin(targets = "ivorius.reccomplex.world.gen.feature.structure.generic.maze.rules.ReachabilityStrategy$Ability$Mask", remap = false)
public interface IReachabilityStrategyMaskAccessor extends RecurrentComplexWrapper.IMazeAbilityMask {
	
	@Override
	@Accessor(value = "rooms", remap = false)
	Set<MazeRoom> fermiummixins$getRooms();
	
	@Override
	@Mutable
	@Accessor(value = "rooms", remap = false)
	void fermiummixins$setRooms(Set<MazeRoom> rooms);
	
	@Override
	@Accessor(value = "exits", remap = false)
	Map<MazePassage, Object> fermiummixins$getExits();
}