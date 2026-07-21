package ru.quickliker.boom_flying_entities.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class VillagerExplosionMixin {

    @Unique
    private static final int BOOM_FLYING_ENTITIES$FUSE_TIME = 30;

    @Unique
    private static final float BOOM_FLYING_ENTITIES$EXPLOSION_POWER = 3.0F;

    @Unique
    private boolean boomFlyingEntities$villagerIgnited;

    @Unique
    private int boomFlyingEntities$villagerFuseTicks;

    @Inject(
            method = "damage",
            at = @At("RETURN")
    )
    private void boomFlyingEntities$igniteVillager(
            DamageSource source,
            float amount,
            CallbackInfoReturnable<Boolean> cir
    ) {
        LivingEntity livingEntity = (LivingEntity) (Object) this;

        if (!(livingEntity instanceof VillagerEntity villager)) {
            return;
        }

        // Запускаем фитиль только после реально полученного урона.
        if (!cir.getReturnValue()) {
            return;
        }

        if (!villager.isAlive() || this.boomFlyingEntities$villagerIgnited) {
            return;
        }

        this.boomFlyingEntities$villagerIgnited = true;
        this.boomFlyingEntities$villagerFuseTicks = 0;

        if (!villager.getWorld().isClient) {
            villager.playSound(
                    SoundEvents.ENTITY_CREEPER_PRIMED,
                    1.0F,
                    1.0F
            );
        }
    }

    @Inject(
            method = "tick",
            at = @At("TAIL")
    )
    private void boomFlyingEntities$tickVillagerFuse(CallbackInfo ci) {
        LivingEntity livingEntity = (LivingEntity) (Object) this;

        if (!(livingEntity instanceof VillagerEntity villager)) {
            return;
        }

        if (!this.boomFlyingEntities$villagerIgnited || !villager.isAlive()) {
            return;
        }

        /*
         * Останавливаем жителя:
         * прекращаем построенный путь, убираем цель
         * и обнуляем горизонтальное движение.
         */
        villager.getNavigation().stop();
        villager.setTarget(null);
        villager.setForwardSpeed(0.0F);
        villager.setSidewaysSpeed(0.0F);

        Vec3d velocity = villager.getVelocity();

        /*
         * Y сохраняем, чтобы житель продолжал нормально падать
         * и не зависал в воздухе.
         */
        villager.setVelocity(0.0, velocity.y, 0.0);

        this.boomFlyingEntities$villagerFuseTicks++;

        double scale = getScale();

        EntityAttributeInstance scaleAttribute =
                villager.getAttributeInstance(EntityAttributes.GENERIC_SCALE);

        if (scaleAttribute != null) {
            scaleAttribute.setBaseValue(scale);
        }

        if (this.boomFlyingEntities$villagerFuseTicks
                < BOOM_FLYING_ENTITIES$FUSE_TIME) {
            return;
        }

        if (!villager.getWorld().isClient) {
            villager.getWorld().createExplosion(
                    villager,
                    villager.getX(),
                    villager.getY(),
                    villager.getZ(),
                    BOOM_FLYING_ENTITIES$EXPLOSION_POWER,
                    World.ExplosionSourceType.MOB
            );

            villager.discard();
        }
    }

    private double getScale() {
        float progress = MathHelper.clamp(
            (float) this.boomFlyingEntities$villagerFuseTicks
                    / BOOM_FLYING_ENTITIES$FUSE_TIME,
            0.0F,
            1.0F
        );

        /*
         * Плавное ускорение раздувания.
         * В начале размер меняется медленно,
         * ближе к взрыву — быстрее.
         */
        float smoothProgress = progress * progress * (3.0F - 2.0F * progress);

        /*
         * Пульсация постепенно усиливается,
         * как у крипера перед взрывом.
         */
        double pulse = Math.sin(
            this.boomFlyingEntities$villagerFuseTicks * 1.2
        ) * 0.035 * progress;

        double scale = 1.0 + smoothProgress * 0.65 + pulse;
        return scale;
    }
}