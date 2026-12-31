package fermiummixins.util;

import fermiummixins.wrapper.RecurrentComplexWrapper;

import javax.annotation.Nullable;

/**
 * Holds the world data of RecurrentComplex structures only for as long as they are being generated
 */
public abstract class StructureDataReuse {
	
	private static final ThreadLocal<Generation> CURRENT = new ThreadLocal<>();
	
	public static void start(Object generator) {
		CURRENT.set(new Generation(generator, CURRENT.get()));
	}
	
	public static void stop(Object generator) {
		//Structures can generate other structures, any above this one failed to stop because of an exception
		for(Generation generation = CURRENT.get(); generation != null; generation = generation.previous) {
			if(generation.generator == generator) {
				if(generation.previous == null) CURRENT.remove();
				else CURRENT.set(generation.previous);
				return;
			}
		}
	}
	
	/**
	 * Generation never lasts longer than a tick, anything left was not stopped because of an exception
	 */
	public static void clear() {
		if(CURRENT.get() != null) CURRENT.remove();
	}
	
	@Nullable
	public static Object get(Object structure) {
		Generation generation = CURRENT.get();
		if(generation == null || generation.structure != structure) return null;
		((RecurrentComplexWrapper.IReusableWorldData)generation.worldData).fermiummixins$restoreEntities();
		return generation.worldData;
	}
	
	public static void put(Object structure, Object worldData) {
		Generation generation = CURRENT.get();
		//The structure being generated is always the first to need its data
		if(generation == null || generation.structure != null) return;
		((RecurrentComplexWrapper.IReusableWorldData)worldData).fermiummixins$rememberEntities();
		generation.structure = structure;
		generation.worldData = worldData;
	}
	
	private static class Generation {
		
		private final Object generator;
		private final Generation previous;
		private Object structure = null;
		private Object worldData = null;
		
		private Generation(Object generator, Generation previous) {
			this.generator = generator;
			this.previous = previous;
		}
	}
}