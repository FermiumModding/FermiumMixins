package fermiummixins.mixin.recurrentcomplex;

import com.google.common.collect.Sets;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fermiummixins.wrapper.RecurrentComplexWrapper;
import ivorius.ivtoolkit.maze.components.MazeComponent;
import ivorius.ivtoolkit.maze.components.MazePassage;
import ivorius.ivtoolkit.maze.components.MazeRoom;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Checking which rooms of a maze can be connected happens on the server thread, before the maze timeout even starts
 */
@Pseudo
@Mixin(targets = "ivorius.reccomplex.world.gen.feature.structure.generic.maze.rules.ReachabilityStrategy", remap = false)
public abstract class ReachabilityStrategy_PerformanceMixin {
	
	@Shadow(remap = false)
	protected static <C> Set<MazePassage> traverse(Collection<MazeComponent<C>> mazes, Collection<MazePassage> traversed, Collection<MazePassage> connections, @Nullable Consumer<MazePassage> visitor) {
		throw new AssertionError();
	}
	
	@Shadow(remap = false)
	protected static Set<MazeRoom> compileRoute(Set<MazePassage> passages) {
		throw new AssertionError();
	}
	
	@WrapOperation(
			method = "compileAbilities",
			at = @At(value = "INVOKE", target = "Ljava/util/Collection;forEach(Ljava/util/function/Consumer;)V"),
			remap = false
	)
	private static void fermiummixins_recurrentComplexReachabilityStrategy_compileAbilities(Collection<?> abilities, Consumer<?> action, Operation<Void> original) {
		Map<Object, Object> sharedMasks = new HashMap<>();
		Map<Set<MazeRoom>, Set<MazeRoom>> sharedRooms = new HashMap<>();
		for(Object ability : abilities) {
			((RecurrentComplexWrapper.IMazeAbility)ability).fermiummixins$shareMasks(sharedMasks, sharedRooms);
		}
		original.call(abilities, action);
	}
	
	/**
	 * @author fonnymunkey
	 * @reason same search without streams, with the cheapest checks first, and only checking each mask once for each position
	 */
	@Overwrite(remap = false)
	private static <C> Set<MazeRoom> approximateCanReach(Set<MazeRoom> rooms, Collection<?> abilities, Collection<MazeComponent<C>> mazes, Set<MazePassage> left, Set<MazePassage> right, Collection<MazePassage> pTraversed, @Nullable Predicate<MazeRoom> confiner, BiPredicate<C, MazePassage> connector) {
		if(left.isEmpty() || right.isEmpty()) return null;
		for(MazePassage passage : left) {
			if(right.contains(passage)) return null;
		}
		
		Set<MazePassage> visited = Sets.newHashSet(left);
		Map<MazeRoom, Map<Object, Boolean>> results = new HashMap<>();
		//Without a confiner only the existence of a route matters, and components often have variants with the same route
		if(confiner == null && fermiummixins$canReachDirectly(rooms, abilities, left, right, connector, results)) return compileRoute(visited);
		
		Set<MazePassage> traversed = Sets.newHashSet(pTraversed);
		TreeSet<MazePassage> dirty = new TreeSet<>((o1, o2) -> {
			int compare = Double.compare(fermiummixins$minDistanceSQ(o1, right), fermiummixins$minDistanceSQ(o2, right));
			if(compare == 0) compare = fermiummixins$compare(o1.getSource(), o2.getSource());
			if(compare == 0) compare = fermiummixins$compare(o1.getDest(), o2.getDest());
			return compare;
		});
		dirty.addAll(left);
		
		MazePassage current;
		while((current = dirty.pollFirst()) != null) {
			MazeRoom source = current.getSource();
			MazeRoom direction = current.getDest().sub(source);
			Map<Object, Boolean> sourceResults = results.computeIfAbsent(source, k -> new IdentityHashMap<>());
			
			for(Object object : abilities) {
				RecurrentComplexWrapper.IMazeAbility ability = (RecurrentComplexWrapper.IMazeAbility)object;
				if(!ability.fermiummixins$getStart().getDest().equals(direction)) continue;
				MazePassage dest = ability.fermiummixins$getDestination().add(source);
				if(visited.contains(dest)) continue;
				if(!ability.fermiummixins$canConnect(source, rooms, confiner, connector, sourceResults)) continue;
				
				if(right.contains(dest)) return compileRoute(visited);
				if(fermiummixins$isPlaceable(dest, rooms, confiner) && visited.add(dest)) dirty.add(dest);
				
				if(mazes.isEmpty()) continue;
				for(MazePassage passage : traverse(mazes, traversed, Collections.singleton(dest), null)) {
					if(right.contains(passage)) return compileRoute(visited);
					if(fermiummixins$isPlaceable(passage, rooms, confiner) && visited.add(passage)) dirty.add(passage);
				}
			}
		}
		return null;
	}
	
	@Unique
	private static <C> boolean fermiummixins$canReachDirectly(Set<MazeRoom> rooms, Collection<?> abilities, Set<MazePassage> left, Set<MazePassage> right, BiPredicate<C, MazePassage> connector, Map<MazeRoom, Map<Object, Boolean>> results) {
		for(MazePassage passage : left) {
			MazeRoom source = passage.getSource();
			MazeRoom direction = passage.getDest().sub(source);
			Map<Object, Boolean> sourceResults = results.computeIfAbsent(source, k -> new IdentityHashMap<>());
			for(Object object : abilities) {
				RecurrentComplexWrapper.IMazeAbility ability = (RecurrentComplexWrapper.IMazeAbility)object;
				if(ability.fermiummixins$getStart().getDest().equals(direction) &&
						right.contains(ability.fermiummixins$getDestination().add(source)) &&
						ability.fermiummixins$canConnect(source, rooms, null, connector, sourceResults)) return true;
			}
		}
		return false;
	}
	
	@Unique
	private static boolean fermiummixins$isPlaceable(MazePassage passage, Set<MazeRoom> rooms, @Nullable Predicate<MazeRoom> confiner) {
		MazeRoom room = passage.getSource();
		return confiner == null ? rooms.contains(room) : confiner.test(room) && !rooms.contains(room);
	}
	
	@Unique
	private static double fermiummixins$minDistanceSQ(MazePassage passage, Set<MazePassage> targets) {
		double min = Double.POSITIVE_INFINITY;
		for(MazePassage target : targets) {
			min = Math.min(min, target.getDest().distanceSQ(passage.getSource()));
		}
		return min;
	}
	
	@Unique
	private static int fermiummixins$compare(MazeRoom left, MazeRoom right) {
		for(int i = 0; i < left.getDimensions(); i++) {
			int compare = Integer.compare(left.getCoordinate(i), right.getCoordinate(i));
			if(compare != 0) return compare;
		}
		return 0;
	}
}