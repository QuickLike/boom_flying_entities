package ru.quickliker.boom_flying_entities.mixin;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.VexEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VexEntity.class)
public abstract class VexEntityMixin extends HostileEntity {

    protected VexEntityMixin(
            EntityType<? extends HostileEntity> entityType,
            World world
    ) {
        super(entityType, world);
    }

    @Shadow
    public abstract MobEntity getOwner();

    @Inject(method = "tick", at = @At("TAIL"))
    private void boomFlyingEntities$attackOwner(CallbackInfo ci) {
        MobEntity owner = this.getOwner();

        if (owner != null && owner.isAlive()) {
            this.setTarget(owner);
        }
    }
}