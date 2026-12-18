package com.example.recruitsnofloat.mixin;

import com.example.recruitsnofloat.DivingGearCheck;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.talhanation.recruits.entities.AbstractRecruitEntity", remap = false)
public abstract class RecruitWaterBehaviorMixin extends TamableAnimal {

    @Unique
    private int recruitsnofloat$stepCooldown = 0;

    @Unique
    private BlockPos recruitsnofloat$lastAnchor = null;

    @Unique
    private int recruitsnofloat$stuckTicks = 0;

    protected RecruitWaterBehaviorMixin(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void onTickTail(CallbackInfo ci) {
        Mob self = (Mob) (Object) this;
        if (self.level().isClientSide) return;

        if (!DivingGearCheck.hasDivingBoots(self)) {
            recruitsnofloat$stepCooldown = 0;
            recruitsnofloat$lastAnchor = null;
            recruitsnofloat$stuckTicks = 0;
            return;
        }

        self.setPathfindingMalus(PathType.WATER, 0.0F);
        self.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);

        if (!self.isInWater()) {
            recruitsnofloat$stuckTicks = 0;
            return;
        }

        PathNavigation nav = self.getNavigation();
        BlockPos targetPos = nav.getTargetPos();
        if (targetPos == null) {
            recruitsnofloat$stuckTicks = 0;
            return;
        }

        Vec3 targetCenter = Vec3.atBottomCenterOf(targetPos);
        double distSq = self.distanceToSqr(targetCenter);

        // 1) เข้าใกล้จุดหมายระยะสั้นแล้ว -> เบรกแรงเฉื่อยและหยุด เพื่อตัดวงกลมสัมผัสเป้าหมาย
        if (distSq <= 1.2 * 1.2) {
            Vec3 vel = self.getDeltaMovement();
            self.setDeltaMovement(vel.x * 0.2, vel.y, vel.z * 0.2);
            if (nav.isInProgress()) {
                nav.stop();
            }
            recruitsnofloat$stepCooldown = 0;
            recruitsnofloat$lastAnchor = null;
            recruitsnofloat$stuckTicks = 0;
            return;
        }

        // 2) เบรกแรงเฉื่อยแนวราบเบาๆ ตอนกำลังเดินใต้น้ำ เพื่อไม่ให้ไถลเลยโหนด
        if (nav.isInProgress() && distSq <= 2.5 * 2.5) {
            Vec3 vel = self.getDeltaMovement();
            self.setDeltaMovement(vel.x * 0.85, vel.y, vel.z * 0.85);
        }

        // 3) ระยะไกล (> 28 บล็อก) แบบมี cooldown และเช็กการติดขัด เพื่อแบ่งซอยก้าวทีละ ~24 บล็อก
        double dist = Math.sqrt(distSq);
        if (recruitsnofloat$stepCooldown > 0) {
            recruitsnofloat$stepCooldown--;
        }

        if (recruitsnofloat$lastAnchor != null && self.blockPosition().distSqr(recruitsnofloat$lastAnchor) < 1.5 * 1.5) {
            recruitsnofloat$stuckTicks++;
        } else {
            recruitsnofloat$lastAnchor = self.blockPosition();
            recruitsnofloat$stuckTicks = 0;
        }

        if (dist > 28.0 && (nav.isDone() || recruitsnofloat$stuckTicks >= 35) && recruitsnofloat$stepCooldown == 0) {
            Vec3 dir = targetCenter.subtract(self.position()).normalize();
            double stepDist = Math.min(24.0, dist - 2.0);
            BlockPos nextPos = BlockPos.containing(
                self.getX() + dir.x * stepDist,
                targetPos.getY(),
                self.getZ() + dir.z * stepDist
            );
            nav.moveTo(nextPos.getX() + 0.5, nextPos.getY(), nextPos.getZ() + 0.5, 1.0);
            recruitsnofloat$stepCooldown = 40;
            recruitsnofloat$stuckTicks = 0;
        }
    }

    @Override
    public boolean isPushedByFluid() {
        if (DivingGearCheck.hasDivingBoots(this)) {
            return false;
        }
        return super.isPushedByFluid();
    }
}
