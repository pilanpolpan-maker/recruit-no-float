package com.example.recruitsnofloat.mixin;

import com.example.recruitsnofloat.DivingGearCheck;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.PathType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.talhanation.recruits.entities.ai.navigation.RecruitsPathNodeEvaluator", remap = false)
public class RecruitsPathNodeEvaluatorMixin {

    @Inject(
        method = "getPathTypeOfMob(Lnet/minecraft/world/level/pathfinder/PathfindingContext;IIILnet/minecraft/world/entity/Mob;)Lnet/minecraft/world/level/pathfinder/PathType;",
        at = @At("RETURN"),
        cancellable = true,
        require = 0
    )
    private void onGetPathTypeOfMob(
        net.minecraft.world.level.pathfinder.PathfindingContext context,
        int x,
        int y,
        int z,
        Mob mob,
        CallbackInfoReturnable<PathType> cir
    ) {
        if (mob != null && DivingGearCheck.hasDivingBoots(mob)) {
            PathType type = cir.getReturnValue();
            if (type == PathType.WATER || type == PathType.WATER_BORDER) {
                cir.setReturnValue(PathType.WALKABLE);
            }
        }
    }
}
