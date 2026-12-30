package dev.boxloom.fabric.mixin;

import dev.boxloom.fabric.BoxloomMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.TargetBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TargetBlock.class)
public abstract class TargetBlockMixin {
    // Vanilla calculates each hit's strength even during an existing power pulse.
    @Inject(method = "updateRedstoneOutput", at = @At("RETURN"))
    private static void boxloom$onTargetHit(LevelAccessor level, BlockState state, BlockHitResult hit,
                                           Entity entity, CallbackInfoReturnable<Integer> cir) {
        if (level instanceof ServerLevel serverLevel && entity instanceof Projectile projectile) {
            BoxloomMod.publishBlockTargetHit(serverLevel, state, hit, projectile, cir.getReturnValueI());
        }
    }
}
