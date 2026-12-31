package fermiummixins.mixin.recurrentcomplex;

import fermiummixins.wrapper.RecurrentComplexWrapper;
import ivorius.ivtoolkit.maze.components.MazePassage;
import ivorius.ivtoolkit.maze.components.MazeRoom;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

@Pseudo
@Mixin(targets = "ivorius.reccomplex.world.gen.feature.structure.generic.maze.rules.ReachabilityStrategy$Ability", remap = false)
public abstract class ReachabilityStrategyAbility_PerformanceMixin implements RecurrentComplexWrapper.IMazeAbility {
	
	@Shadow(remap = false) @Final
	protected MazePassage start;
	
	@Shadow(remap = false) @Final
	protected MazePassage destination;
	
	@Shadow(remap = false)
	protected List<?> masks;
	
	@Override
	public void fermiummixins$shareMasks(Map<Object, Object> sharedMasks, Map<Set<MazeRoom>, Set<MazeRoom>> sharedRooms) {
		Set<Object> existing = Collections.newSetFromMap(new IdentityHashMap<>());
		List<Object> kept = new ArrayList<>();
		for(int i = this.masks.size() - 1; i >= 0; i--) {
			Object mask = this.masks.get(i);
			Object shared = sharedMasks.putIfAbsent(mask, mask);
			if(shared == null) {
				shared = mask;
				RecurrentComplexWrapper.IMazeAbilityMask accessor = (RecurrentComplexWrapper.IMazeAbilityMask)mask;
				Set<MazeRoom> rooms = accessor.fermiummixins$getRooms();
				Set<MazeRoom> existingRooms = sharedRooms.putIfAbsent(rooms, rooms);
				if(existingRooms != null) accessor.fermiummixins$setRooms(existingRooms);
			}
			if(existing.add(shared)) kept.add(shared);
		}
		Collections.reverse(kept);
		this.masks = kept;
	}
	
	@Override
	public MazePassage fermiummixins$getStart() {
		return this.start;
	}
	
	@Override
	public MazePassage fermiummixins$getDestination() {
		return this.destination;
	}
	
	@Override
	public <C> boolean fermiummixins$canConnect(MazeRoom reference, Set<MazeRoom> rooms, @Nullable Predicate<MazeRoom> confiner, BiPredicate<C, MazePassage> connector, Map<Object, Boolean> results) {
		for(int i = 0; i < this.masks.size(); i++) {
			Object mask = this.masks.get(i);
			Boolean result = results.get(mask);
			if(result == null) {
				RecurrentComplexWrapper.IMazeAbilityMask accessor = (RecurrentComplexWrapper.IMazeAbilityMask)mask;
				Set<MazeRoom> maskRooms = accessor.fermiummixins$getRooms();
				Boolean roomsFit = results.get(maskRooms);
				if(roomsFit == null) {
					roomsFit = fermiummixins$roomsFit(maskRooms, reference, rooms, confiner);
					results.put(maskRooms, roomsFit);
				}
				result = roomsFit && fermiummixins$exitsFit(accessor, reference, connector);
				results.put(mask, result);
			}
			if(result) return true;
		}
		return false;
	}
	
	@Unique
	private static boolean fermiummixins$roomsFit(Set<MazeRoom> maskRooms, MazeRoom reference, Set<MazeRoom> rooms, @Nullable Predicate<MazeRoom> confiner) {
		//More rooms are never able to fit inside of less rooms
		if(confiner == null && maskRooms.size() > rooms.size()) return false;
		
		for(MazeRoom maskRoom : maskRooms) {
			MazeRoom room = maskRoom.add(reference);
			if(confiner == null ? !rooms.contains(room) : (!confiner.test(room) || rooms.contains(room))) return false;
		}
		return true;
	}
	
	@Unique
	@SuppressWarnings("unchecked")
	private static <C> boolean fermiummixins$exitsFit(RecurrentComplexWrapper.IMazeAbilityMask mask, MazeRoom reference, BiPredicate<C, MazePassage> connector) {
		for(Map.Entry<MazePassage, Object> exit : mask.fermiummixins$getExits().entrySet()) {
			if(!connector.test((C)exit.getValue(), exit.getKey().add(reference))) return false;
		}
		return true;
	}
}