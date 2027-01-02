package fermiummixins.mixin.rustic;

import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReferenceArray;

/**
 * Fix by fonnymunkey
 * Lattices are a center cube with a bar for each connection, and always render all 6 faces of every part
 * The faces between a bar and the center, and the end of a bar against the connected block, are never visible
 */
@Pseudo
@Mixin(targets = "rustic.client.models.LatticeModel$BakedLatticeModel", remap = false)
public abstract class BakedLatticeModel_HiddenFacesMixin {
	
	@Shadow(remap = false) private IBakedModel base;
	@Shadow(remap = false) private IBakedModel[] bars;
	@Shadow(remap = false) private IBakedModel leaves;
	@Shadow(remap = false) private IBakedModel[] leaf_bars;
	
	//Connections as the first 6 bits, leaves as the 7th, times 6 sides and no side
	//Models are created again when resources are reloaded, so this does not need to be cleared
	@Unique
	private final AtomicReferenceArray<List<BakedQuad>> fermiummixins$cache = new AtomicReferenceArray<>(128 * 7);
	@Unique
	private volatile IUnlistedProperty<?>[] fermiummixins$connections = null;
	@Unique
	private volatile IProperty<?> fermiummixins$leavesProperty = null;
	
	//getQuads, can be called from multiple chunk render threads
	@Inject(
			method = "func_188616_a",
			at = @At("HEAD"),
			cancellable = true,
			remap = false
	)
	private void fermiummixins_rusticBakedLatticeModel_getQuads(IBlockState state, EnumFacing side, long rand, CallbackInfoReturnable<List<BakedQuad>> cir) {
		if(!(state instanceof IExtendedBlockState)) return;
		IExtendedBlockState extended = (IExtendedBlockState)state;
		IUnlistedProperty<?>[] connections = this.fermiummixins$connections;
		IProperty<?> leavesProperty = this.fermiummixins$leavesProperty;
		if(connections == null || leavesProperty == null) {
			connections = new IUnlistedProperty<?>[6];
			for(IUnlistedProperty<?> property : extended.getUnlistedNames()) {
				EnumFacing facing = EnumFacing.byName(property.getName());
				if(facing != null) connections[facing.getIndex()] = property;
			}
			for(IProperty<?> property : state.getPropertyKeys()) {
				if(property.getName().equals("leaves")) leavesProperty = property;
			}
			for(IUnlistedProperty<?> property : connections) {
				if(property == null) return;
			}
			if(leavesProperty == null) return;
			this.fermiummixins$connections = connections;
			this.fermiummixins$leavesProperty = leavesProperty;
		}
		
		int key = Boolean.TRUE.equals(state.getValue(leavesProperty)) ? 64 : 0;
		for(int i = 0; i < 6; i++) {
			Object connected = extended.getValue(connections[i]);
			//Connections are not set when not rendered in a world
			if(connected == null) return;
			if((Boolean)connected) key |= 1 << i;
		}
		
		int index = key * 7 + (side == null ? 6 : side.getIndex());
		List<BakedQuad> quads = this.fermiummixins$cache.get(index);
		if(quads == null) {
			quads = this.fermiummixins$createQuads(state, side, rand, key);
			this.fermiummixins$cache.set(index, quads);
		}
		cir.setReturnValue(quads);
	}
	
	@Unique
	private List<BakedQuad> fermiummixins$createQuads(IBlockState state, EnumFacing side, long rand, int key) {
		boolean foliage = (key & 64) != 0;
		List<BakedQuad> quads = new ArrayList<>();
		for(BakedQuad quad : this.base.getQuads(state, side, rand)) {
			if(!fermiummixins$isCoveredByBar(state, side, rand, key, quad)) quads.add(quad);
		}
		if(foliage) quads.addAll(this.leaves.getQuads(state, side, rand));
		for(int i = 0; i < 6; i++) {
			if((key & (1 << i)) == 0) continue;
			EnumFacing facing = EnumFacing.byIndex(i);
			for(BakedQuad quad : this.bars[i].getQuads(state, side, rand)) {
				if(fermiummixins$isBarEnd(quad, facing)) continue;
				if(fermiummixins$isCoveredByBase(state, side, rand, quad)) continue;
				quads.add(quad);
			}
			//The leaves texture has holes, so its faces can be seen through each other
			if(foliage) quads.addAll(this.leaf_bars[i].getQuads(state, side, rand));
		}
		return quads;
	}
	
	@Unique
	private boolean fermiummixins$isCoveredByBar(IBlockState state, EnumFacing side, long rand, int key, BakedQuad quad) {
		for(int i = 0; i < 6; i++) {
			if((key & (1 << i)) == 0) continue;
			for(BakedQuad other : this.bars[i].getQuads(state, side, rand)) {
				if(fermiummixins$isSameArea(quad, other)) return true;
			}
		}
		return false;
	}
	
	@Unique
	private boolean fermiummixins$isCoveredByBase(IBlockState state, EnumFacing side, long rand, BakedQuad quad) {
		for(BakedQuad other : this.base.getQuads(state, side, rand)) {
			if(fermiummixins$isSameArea(quad, other)) return true;
		}
		return false;
	}
	
	/**
	 * The end of a bar lying exactly on the edge of the block it is connected to
	 */
	@Unique
	private static boolean fermiummixins$isBarEnd(BakedQuad quad, EnumFacing facing) {
		float[] bounds = fermiummixins$getBounds(quad);
		int axis = facing.getAxis().ordinal();
		float edge = facing.getAxisDirection() == EnumFacing.AxisDirection.POSITIVE ? 1.0F : 0.0F;
		return Math.abs(bounds[axis] - edge) < 0.0001F && Math.abs(bounds[axis + 3] - edge) < 0.0001F;
	}
	
	/**
	 * Compares the actual positions, so parts changed by a resource pack to no longer line up keep their faces
	 */
	@Unique
	private static boolean fermiummixins$isSameArea(BakedQuad first, BakedQuad second) {
		float[] firstBounds = fermiummixins$getBounds(first);
		float[] secondBounds = fermiummixins$getBounds(second);
		for(int i = 0; i < 6; i++) {
			if(Math.abs(firstBounds[i] - secondBounds[i]) > 0.0001F) return false;
		}
		return true;
	}
	
	@Unique
	private static float[] fermiummixins$getBounds(BakedQuad quad) {
		int[] data = quad.getVertexData();
		int size = data.length / 4;
		float[] bounds = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
		for(int vertex = 0; vertex < 4; vertex++) {
			for(int axis = 0; axis < 3; axis++) {
				float position = Float.intBitsToFloat(data[vertex * size + axis]);
				bounds[axis] = Math.min(bounds[axis], position);
				bounds[axis + 3] = Math.max(bounds[axis + 3], position);
			}
		}
		return bounds;
	}
}
