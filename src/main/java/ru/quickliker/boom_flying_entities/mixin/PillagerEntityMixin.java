package ru.quickliker.boom_flying_entities.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.PillagerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(PillagerEntity.class)
public abstract class PillagerEntityMixin {

    @ModifyArg(
            method = "shoot",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/projectile/ProjectileEntity;setVelocity(DDDFF)V"
            ),
            index = 0
    )
    private double boomFlyingEntities$missX(double x) {
        return x + (Math.random() - 0.5) * 8.0;
    }

    @ModifyArg(
            method = "shoot",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/projectile/ProjectileEntity;setVelocity(DDDFF)V"
            ),
            index = 1
    )
    private double boomFlyingEntities$missY(double y) {
        return y + (Math.random() - 0.5) * 6.0;
    }

    @ModifyArg(
            method = "shoot",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/projectile/ProjectileEntity;setVelocity(DDDFF)V"
            ),
            index = 2
    )
    private double boomFlyingEntities$missZ(double z) {
        return z + (Math.random() - 0.5) * 8.0;
    }
}