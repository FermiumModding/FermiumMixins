package fermiummixins.wrapper;

import java.util.Arrays;

public abstract class IvToolkitWrapper {
	
	/**
	 * The values that affect each position within an area, all positions inside of the area use the same values in the same order
	 */
	public static class BlurArea {
		
		private final int[] min = {Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
		private final int[] max = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE};
		private int count = 0;
		private double[] x = new double[64];
		private double[] y = new double[64];
		private double[] z = new double[64];
		private double[] values = new double[64];
		private double[] weights = new double[64];
		
		public boolean contains(int[] position) {
			return position[0] >= this.min[0] && position[0] < this.max[0]
					&& position[1] >= this.min[1] && position[1] < this.max[1]
					&& position[2] >= this.min[2] && position[2] < this.max[2];
		}
		
		/**
		 * Returns if the position is within the bounds, and limits this area to positions with the same result
		 */
		public boolean limit(int[] position, int[] from, int[] to) {
			for(int i = 0; i < 3; i++) {
				if(position[i] < from[i]) {
					this.max[i] = Math.min(this.max[i], from[i]);
					return false;
				}
				if(position[i] >= to[i]) {
					this.min[i] = Math.max(this.min[i], to[i]);
					return false;
				}
			}
			for(int i = 0; i < 3; i++) {
				this.min[i] = Math.max(this.min[i], from[i]);
				this.max[i] = Math.min(this.max[i], to[i]);
			}
			return true;
		}
		
		public void add(int[] position, double value, double weight) {
			if(this.count == this.values.length) {
				int length = this.count * 2;
				this.x = Arrays.copyOf(this.x, length);
				this.y = Arrays.copyOf(this.y, length);
				this.z = Arrays.copyOf(this.z, length);
				this.values = Arrays.copyOf(this.values, length);
				this.weights = Arrays.copyOf(this.weights, length);
			}
			this.x[this.count] = position[0];
			this.y[this.count] = position[1];
			this.z[this.count] = position[2];
			this.values[this.count] = value;
			this.weights[this.count] = weight;
			this.count++;
		}
		
		/**
		 * Has to use the same order of operations as BlurredValueField.getValue for the result to be exactly the same
		 */
		public double getValue(int[] position) {
			int count = this.count;
			double[] shares = new double[count];
			calculateShares(shares, count, position[0], position[1], position[2], this.x, this.y, this.z, this.weights);
			
			double total = 0.0D;
			for(int i = 0; i < count; i++) total += shares[i];
			
			//Only happens if the position is exactly on a value, which is then used by itself
			if(!(total < Double.POSITIVE_INFINITY)) {
				for(int i = 0; i < count; i++) {
					if(this.x[i] == position[0] && this.y[i] == position[1] && this.z[i] == position[2]) return this.values[i];
				}
			}
			
			total = 1.0D / total;
			double result = 0.0D;
			for(int i = 0; i < count; i++) result += this.values[i] * shares[i] * total;
			return result;
		}
		
		/**
		 * Kept separate and free of branches so that it can be vectorized
		 */
		private static void calculateShares(double[] shares, int count, double positionX, double positionY, double positionZ, double[] x, double[] y, double[] z, double[] weights) {
			for(int i = 0; i < count; i++) {
				double differenceX = positionX - x[i];
				double differenceY = positionY - y[i];
				double differenceZ = positionZ - z[i];
				double distance = differenceX * differenceX + differenceY * differenceY + differenceZ * differenceZ;
				distance *= distance;
				distance *= distance;
				shares[i] = 1.0D / distance * weights[i];
			}
		}
	}
}
