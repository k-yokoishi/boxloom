package dev.boxloom.fabric.mixin;

import dev.boxloom.fabric.BoxloomMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Projectile.class)
public abstract class ProjectileMixin {
    // Capture the accepted block collision before its effects can destroy or replace the block.
    @Inject(method = "onHit", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/projectile/Projectile;onHitBlock(Lnet/minecraft/world/phys/BlockHitResult;)V"))
    private void boxloom$onProjectileHitBlock(HitResult hit, CallbackInfo ci) {
        var projectile = (Projectile) (Object) this;
        if (projectile.level() instanceof ServerLevel level && hit instanceof BlockHitResult blockHit
            && !blockHit.isWorldBorderHit()) {
            var state = level.getBlockState(blockHit.getBlockPos());
            if (!state.isAir()) {
                BoxloomMod.publishBlockProjectileHit(level, state, blockHit, projectile);
            }
        }
    }
}
