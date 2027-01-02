package fermiummixins.mixin.lycanitesmobs;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.entity.goals.actions.AttackMeleeGoal;
import fermiummixins.handlers.ConfigHandler;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Creatures that can not reach their target repeat the full path search every few ticks, which is the most expensive kind of search
 * Lycanites has a delay for failed searches, but its default is 0, it has no limit, and it also counts reached targets as failed
 */
@Mixin(AttackMeleeGoal.class)
public abstract class AttackMeleeGoal_PathBackOffMixin {
	
	@Unique
	private static final int FERMIUMMIXINS$DELAY_PER_FAIL = 10;
	
	@Shadow(remap = false) private BaseCreatureEntity host;
	@Shadow(remap = false) private EntityLivingBase attackTarget;
	@Shadow(remap = false) private Path pathToTarget;
	@Shadow(remap = false) private double attackRange;
	@Shadow(remap = false) private int failedPathFindingPenalty;
	
	@Unique
	private EntityLivingBase fermiummixins$lastTarget = null;
	
	//Never delay searching for a new target
	@Inject(
			method = {"shouldExecute", "shouldContinueExecuting"},
			at = @At("HEAD")
	)
	private void fermiummixins_lycanitesMobsAttackMeleeGoal_targetChanged(CallbackInfoReturnable<Boolean> cir) {
		EntityLivingBase target = this.host.getAttackTarget();
		if(target != this.fermiummixins$lastTarget) {
			this.fermiummixins$lastTarget = target;
			this.failedPathFindingPenalty = 0;
		}
	}
	
	//Searches done to start the goal did not count as failed, only called every third tick
	@ModifyConstant(
			method = "shouldExecute",
			constant = @Constant(intValue = 4)
	)
	private int fermiummixins_lycanitesMobsAttackMeleeGoal_shouldExecute(int constant) {
		if(this.pathToTarget != null && this.fermiummixins$reachesTarget(this.pathToTarget.getFinalPathPoint())) this.failedPathFindingPenalty = 0;
		else this.failedPathFindingPenalty += this.fermiummixins$getDelayIncrease();
		return constant + this.failedPathFindingPenalty / 3;
	}
	
	//Starting the goal would instantly repeat the failed search
	@WrapWithCondition(
			method = "startExecuting",
			at = @At(value = "FIELD", target = "Lcom/lycanitesmobs/core/entity/goals/actions/AttackMeleeGoal;repathTime:I", remap = false)
	)
	private boolean fermiummixins_lycanitesMobsAttackMeleeGoal_startExecuting(AttackMeleeGoal instance, int value) {
		return this.failedPathFindingPenalty <= 0;
	}
	
	//Compared the corner of the block to the target, and ignored the reach of the creature and the height it flies at
	@WrapOperation(
			method = "updateTask",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;getDistanceSq(DDD)D")
	)
	private double fermiummixins_lycanitesMobsAttackMeleeGoal_updateTask(EntityLivingBase target, double x, double y, double z, Operation<Double> original) {
		if(this.fermiummixins$reachesTarget(x, y, z)) return 0.0D;
		return Math.max(1.0D, original.call(target, x, y, z));
	}
	
	@ModifyReturnValue(
			method = "getFailedPathFindingPenalty",
			at = @At("RETURN"),
			remap = false
	)
	private int fermiummixins_lycanitesMobsAttackMeleeGoal_getFailedPathFindingPenalty(int original) {
		return original > 0 ? original : this.fermiummixins$getDelayIncrease();
	}
	
	@Unique
	private int fermiummixins$getDelayIncrease() {
		return Math.max(0, Math.min(FERMIUMMIXINS$DELAY_PER_FAIL, ConfigHandler.LYCANITESMOBS_CONFIG.failedPathMaxDelay - this.failedPathFindingPenalty));
	}
	
	@Unique
	private boolean fermiummixins$reachesTarget(PathPoint end) {
		return end != null && this.fermiummixins$reachesTarget(end.x, end.y, end.z);
	}
	
	@Unique
	private boolean fermiummixins$reachesTarget(double x, double y, double z) {
		double distX = x + 0.5D - this.attackTarget.posX;
		double distY = y - this.attackTarget.getEntityBoundingBox().minY;
		double distZ = z + 0.5D - this.attackTarget.posZ;
		if(this.host.isCurrentlyFlying()) distY -= this.host.getFlightOffset();
		return distX * distX + distY * distY + distZ * distZ <= Math.max(2.0D, this.host.getMeleeAttackRange(this.attackTarget, this.attackRange));
	}
}
