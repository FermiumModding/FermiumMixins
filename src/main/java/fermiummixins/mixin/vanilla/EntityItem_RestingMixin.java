package fermiummixins.mixin.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Items check for collisions and blocks to be pushed out of every tick, even when laying still on the ground
 * Similar to newer versions, only do so every fourth tick while nothing is moving the item
 * Moving an item that is already on the ground only stops it from falling, so do the same when skipping it
 */
@Mixin(EntityItem.class)
public abstract class EntityItem_RestingMixin extends Entity {
	
	@Unique
	private static final double fermiummixins$MIN_SPEED = 1.0E-5D;
	
	public EntityItem_RestingMixin(World world) {
		super(world);
	}
	
	@WrapOperation(
			method = "onUpdate",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityItem;pushOutOfBlocks(DDD)Z")
	)
	private boolean fermiummixins_vanillaEntityItem_onUpdate_pushOutOfBlocks(EntityItem instance, double x, double y, double z, Operation<Boolean> original, @Share("resting") LocalBooleanRef restingRef) {
		if(this.fermiummixins$isResting()) {
			restingRef.set(true);
			return false;
		}
		return original.call(instance, x, y, z);
	}
	
	@WrapOperation(
			method = "onUpdate",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityItem;move(Lnet/minecraft/entity/MoverType;DDD)V")
	)
	private void fermiummixins_vanillaEntityItem_onUpdate_move(EntityItem instance, MoverType type, double x, double y, double z, Operation<Void> original, @Share("resting") LocalBooleanRef restingRef) {
		//Being pushed out of blocks is only checked on the server
		if(restingRef.get() || (this.world.isRemote && this.fermiummixins$isResting())) {
			this.motionY = 0.0D;
			return;
		}
		original.call(instance, type, x, y, z);
	}
	
	@Unique
	private boolean fermiummixins$isResting() {
		return (this.ticksExisted + this.getEntityId()) % 4 != 0
				&& this.onGround
				&& !this.noClip
				&& this.motionY < 0.0D
				&& Math.abs(this.motionX) < fermiummixins$MIN_SPEED
				&& Math.abs(this.motionZ) < fermiummixins$MIN_SPEED;
	}
}
