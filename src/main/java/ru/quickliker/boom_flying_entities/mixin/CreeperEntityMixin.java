package ru.quickliker.boom_flying_entities.mixin;

import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.sound.SoundCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.quickliker.boom_flying_entities.sound.ModSounds;

@Mixin(CreeperEntity.class)
public abstract class CreeperEntityMixin {

    @Inject(
            method = "explode",
            at = @At("HEAD"),
            cancellable = true
    )
    private void boomFlyingEntities$replaceExplosion(CallbackInfo ci) {
        CreeperEntity creeper = (CreeperEntity) (Object) this;

        /*
         * Звук запускаем на серверной стороне.
         * Сервер сам отправит его находящимся рядом клиентам.
         */
        if (!creeper.getWorld().isClient) {
            creeper.getWorld().playSound(
                    null,
                    creeper.getX(),
                    creeper.getY(),
                    creeper.getZ(),
                    ModSounds.CREEPER_CUSTOM,
                    SoundCategory.HOSTILE,
                    1.0F,
                    1.0F
            );

            // Удаляем крипера без взрыва.
            creeper.discard();
        }

        // Отменяем ванильный CreeperEntity.explode().
        ci.cancel();
    }
}