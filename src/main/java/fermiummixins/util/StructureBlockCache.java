package fermiummixins.util;

import fermiummixins.handlers.ConfigHandler;
import fermiummixins.wrapper.OpenTerrainGeneratorWrapper;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tracks which OpenTerrainGenerator structures have their blocks loaded, and unloads the least recently used ones
 * Structures reload their own blocks when they are next needed
 */
public abstract class StructureBlockCache {
	
	//Access ordered, the least recently used structure is always first
	private static final Map<OpenTerrainGeneratorWrapper.IStructureBlocks, Entry> LOADED = new LinkedHashMap<>(16, 0.75F, true);
	private static long totalBytes = 0L;
	
	/**
	 * Marks the structure as just used, and unloads other structures if over the size limit
	 */
	public static synchronized void onUsed(OpenTerrainGeneratorWrapper.IStructureBlocks structure, int bytes) {
		Entry entry = LOADED.get(structure);
		if(entry == null) {
			entry = new Entry();
			LOADED.put(structure, entry);
		}
		totalBytes += bytes - entry.bytes;
		entry.bytes = bytes;
		entry.lastUsed = System.nanoTime();
		
		long limit = ConfigHandler.OPENTERRAINGENERATOR_CONFIG.structureBlocksSizeLimit * 1024L * 1024L;
		if(totalBytes <= limit) return;
		Iterator<Map.Entry<OpenTerrainGeneratorWrapper.IStructureBlocks, Entry>> iterator = LOADED.entrySet().iterator();
		//Always keep the structure that was just used
		while(totalBytes > limit && LOADED.size() > 1) {
			Map.Entry<OpenTerrainGeneratorWrapper.IStructureBlocks, Entry> eldest = iterator.next();
			totalBytes -= eldest.getValue().bytes;
			eldest.getKey().fermiummixins$unloadBlocks();
			iterator.remove();
		}
	}
	
	/**
	 * Unloads structures that have not been used within the idle time
	 */
	public static synchronized void unloadIdle() {
		long idleNanos = ConfigHandler.OPENTERRAINGENERATOR_CONFIG.structureBlocksIdleTime * 1000000000L;
		long now = System.nanoTime();
		Iterator<Map.Entry<OpenTerrainGeneratorWrapper.IStructureBlocks, Entry>> iterator = LOADED.entrySet().iterator();
		while(iterator.hasNext()) {
			Map.Entry<OpenTerrainGeneratorWrapper.IStructureBlocks, Entry> eldest = iterator.next();
			if(now - eldest.getValue().lastUsed <= idleNanos) return;
			totalBytes -= eldest.getValue().bytes;
			eldest.getKey().fermiummixins$unloadBlocks();
			iterator.remove();
		}
	}
	
	public static synchronized void unloadAll() {
		for(OpenTerrainGeneratorWrapper.IStructureBlocks structure : LOADED.keySet()) {
			structure.fermiummixins$unloadBlocks();
		}
		LOADED.clear();
		totalBytes = 0L;
	}
	
	private static class Entry {
		
		private int bytes = 0;
		private long lastUsed = 0L;
	}
}
