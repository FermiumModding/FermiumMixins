package fermiummixins.util;

import net.minecraft.item.Item;

import javax.annotation.Nullable;
import java.util.BitSet;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Compact Item to boolean cache, using two bits per item instead of a map entry
 * Synchronized as filters can be queried from the client, server, and tooltip reload threads
 */
public class ItemResultCache {
	
	//Registry ids can be remapped when changing worlds, so use a separate index shared between all caches
	private static final Map<Item, Integer> ITEM_INDEXES = new ConcurrentHashMap<>();
	private static final AtomicInteger NEXT_INDEX = new AtomicInteger();
	
	private final BitSet known = new BitSet();
	private final BitSet results = new BitSet();
	
	private static int getIndex(Item item) {
		Integer index = ITEM_INDEXES.get(item);
		if(index == null) index = ITEM_INDEXES.computeIfAbsent(item, k -> NEXT_INDEX.getAndIncrement());
		return index;
	}
	
	@Nullable
	public Boolean get(Item item) {
		int index = getIndex(item);
		synchronized(this) {
			return this.known.get(index) ? (Boolean)this.results.get(index) : null;
		}
	}
	
	public void put(Item item, boolean result) {
		int index = getIndex(item);
		synchronized(this) {
			this.known.set(index);
			this.results.set(index, result);
		}
	}
	
	public synchronized void clear() {
		this.known.clear();
		this.results.clear();
	}
}
