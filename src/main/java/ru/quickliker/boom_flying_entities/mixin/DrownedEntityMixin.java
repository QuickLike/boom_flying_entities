package ru.quickliker.boom_flying_entities.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.DrownedEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DrownedEntity.class)
public abstract class DrownedEntityMixin {

    private static final double RIPTIDE_STRENGTH = 6.0;

    @Inject(method = "shootAt", at = @At("TAIL"))
    private void boomFlyingEntities$riptideAfterTridentThrow(
            LivingEntity target,
            float pullProgress,
            CallbackInfo ci
    ) {
        DrownedEntity drowned = (DrownedEntity) (Object) this;

        // На всякий случай проверяем, что утопленник действительно держит трезубец.
        if (!drowned.getMainHandStack().isOf(Items.TRIDENT)) {
            return;
        }

        // Направление от утопленника к цели.
        Vec3d direction = target.getEyePos()
                .subtract(drowned.getPos())
                .normalize();

        // Небольшая дополнительная вертикальная составляющая,
        // чтобы утопленник заметно взлетал.
        Vec3d launchVelocity = direction
                .multiply(RIPTIDE_STRENGTH)
                .add(0.0, 0.45, 0.0);

        drowned.setVelocity(launchVelocity);
        drowned.velocityModified = true;
        drowned.fallDistance = 0.0F;
    }
}