package fermiummixins.mixin.recurrentcomplex;

import fermiummixins.wrapper.IvToolkitWrapper;
import ivorius.ivtoolkit.random.BlurrablePivot;
import ivorius.ivtoolkit.random.BlurredValueField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Structures spreading into the terrain request the value of the same position again from each of its sides, keep the results instead of recalculating them
 * Nearby positions are also affected by the same values, so those are only collected again after leaving the area that uses them
 */
@Mixin(BlurredValueField.class)
public abstract class BlurredValueField_PerformanceMixin {
	
	@Unique
	private static final int fermiummixins$MAX_CACHE_SIZE = 1 << 17;
	
	@Shadow(remap = false)
	private int[] size;
	
	@Shadow(remap = false)
	protected abstract void addRelevantValues(int[] position, List<BlurrablePivot> relevant);
	
	@Shadow(remap = false)
	public static double getValue(Collection<BlurrablePivot> values, int[] position) {
		throw new AssertionError();
	}
	
	@Unique
	private long[] fermiummixins$cacheKeys;
	@Unique
	private double[] fermiummixins$cacheValues;
	@Unique
	private IvToolkitWrapper.BlurArea fermiummixins$area;
	
	/**
	 * @author fonnymunkey
	 * @reason reuse results of positions that were already calculated
	 */
	@Overwrite(remap = false)
	public double getValue(int... position) {
		if(position.length != 3 || this.size.length != 3) return this.fermiummixins$calculateValue(position);
		
		int x = position[0] + 0x80000;
		int y = position[1] + 0x80000;
		int z = position[2] + 0x80000;
		//Positions have to fit in the key
		if((x | y | z) >>> 20 != 0) return this.fermiummixins$calculateValue(position);
		//One is added so that an empty entry never matches
		long key = ((long)x << 40 | (long)y << 20 | (long)z) + 1L;
		
		if(this.fermiummixins$cacheKeys == null) {
			//Structures also spread outside of their own bounds
			long volume = 4L;
			for(int length : this.size) volume = Math.min(fermiummixins$MAX_CACHE_SIZE, volume * Math.max(1, length));
			int cacheSize = Math.max(64, Integer.highestOneBit((int)volume));
			this.fermiummixins$cacheKeys = new long[cacheSize];
			this.fermiummixins$cacheValues = new double[cacheSize];
		}
		
		int index = (int)((key * 0x9E3779B97F4A7C15L) >>> 40) & (this.fermiummixins$cacheKeys.length - 1);
		if(this.fermiummixins$cacheKeys[index] == key) return this.fermiummixins$cacheValues[index];
		
		IvToolkitWrapper.BlurArea area = this.fermiummixins$area;
		if(area == null || !area.contains(position)) {
			area = new IvToolkitWrapper.BlurArea();
			fermiummixins$collectValues((BlurredValueField)(Object)this, position, area);
			this.fermiummixins$area = area;
		}
		
		double value = area.getValue(position);
		this.fermiummixins$cacheKeys[index] = key;
		this.fermiummixins$cacheValues[index] = value;
		return value;
	}
	
	@Unique
	private double fermiummixins$calculateValue(int[] position) {
		List<BlurrablePivot> relevant = new ArrayList<>();
		this.addRelevantValues(position, relevant);
		return getValue(relevant, position);
	}
	
	@Unique
	private static void fermiummixins$collectValues(BlurredValueField field, int[] position, IvToolkitWrapper.BlurArea area) {
		BlurredValueField[] chunks = ((IBlurredValueFieldAccessor)field).fermiummixins$getChunks();
		if(chunks == null) {
			for(BlurredValueField.Value value : ((IBlurredValueFieldAccessor)field).fermiummixins$getValues()) {
				area.add(value.pos(), value.value(), value.weight());
			}
			return;
		}
		for(BlurredValueField chunk : chunks) {
			IBlurredValueFieldAccessor accessor = (IBlurredValueFieldAccessor)chunk;
			if(area.limit(position, accessor.fermiummixins$getNeighborStart(), accessor.fermiummixins$getNeighborEnd())) {
				fermiummixins$collectValues(chunk, position, area);
			}
			else area.add(chunk.pos(), chunk.value(), chunk.weight());
		}
	}
	
	@Inject(
			method = "addValue(Livorius/ivtoolkit/random/BlurredValueField$Value;)Z",
			at = @At("RETURN"),
			remap = false
	)
	private void fermiummixins_ivToolkitBlurredValueField_addValue(CallbackInfoReturnable<Boolean> cir) {
		this.fermiummixins$cacheKeys = null;
		this.fermiummixins$area = null;
	}
	
	@Inject(
			method = "readFromNBT",
			at = @At("RETURN"),
			remap = false
	)
	private void fermiummixins_ivToolkitBlurredValueField_readFromNBT(CallbackInfo ci) {
		this.fermiummixins$cacheKeys = null;
		this.fermiummixins$area = null;
	}
}
