package ru.quickliker.boom_flying_entities.client.mixin;

import net.minecraft.client.render.entity.model.HorseEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(HorseEntityModel.class)
public abstract class HorseEntityModelMixin {

    @ModifyConstant(
            method = "animateModel",
            constant = @Constant(floatValue = 2.1816616F)
    )
    private float boomFlyingEntities$increaseEatingGrassHeadPitch(float original) {
        return 3.6F;
    }
}