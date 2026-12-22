package com.fan.tetomod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class BreadShot extends ThrowableItemProjectile {
    public BreadShot(EntityType<? extends BreadShot> type, Level level) {
        super(type, level);
    }

    public BreadShot(LivingEntity owner, Level level) {
        super(TetoMod.BREAD_SHOT.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return TetoMod.MINI.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (hit.getEntity() != getOwner()) hit.getEntity().hurt(damageSources().thrown(this, getOwner()), 4.0F);
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide) {
            playSound(TetoMod.BONK.get(), 0.8F, 1.5F);
            discard();
        }
    }
}
