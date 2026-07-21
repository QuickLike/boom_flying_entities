package ru.quickliker.boom_flying_entities.mixin;

import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.passive.DonkeyEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EnderDragonEntity.class)
public abstract class EnderDragonEntityMixin {

    @ModifyConstant(
            method = "createEnderDragonAttributes",
            constant = @Constant(doubleValue = 200.0)
    )
    private static double changeDragonMaxHealth(double original) {
        return 1.0;
    }
}
