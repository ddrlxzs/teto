package com.fan.tetomod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

public class TetoEntity extends TamableAnimal {
    private BlockPos jukebox;
    private boolean dancing;

    public TetoEntity(EntityType<? extends TetoEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 30.0)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.ATTACK_DAMAGE, 4.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.1, 8.0F, 2.0F, false));
        goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
    }

    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        playSound(TetoMod.BONK.get(), 1.0F, 1.2F);
        return super.doHurtTarget(target);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean bread = stack.is(TetoMod.BAGUETTE.get()) || stack.is(TetoMod.GOLDEN.get());

        if (hand == InteractionHand.MAIN_HAND && player.isShiftKeyDown() && isTame() && isOwnedBy(player)) {
            if (level().isClientSide) {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> TetoScreen.open(this));
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        if (bread && (!isTame() || getHealth() < getMaxHealth())) {
            if (!level().isClientSide) {
                float amount = stack.is(TetoMod.GOLDEN.get()) ? 30.0F : 8.0F;
                if (!player.getAbilities().instabuild) stack.shrink(1);
                if (!isTame()) tame(player);
                heal(amount);
                playSound(TetoMod.HAPPY.get(), 1.0F, 1.0F);
                ((ServerLevel) level()).sendParticles(ParticleTypes.HEART, getX(), getY() + 2, getZ(), 7, 0.4, 0.3, 0.4, 0);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        if (isTame() && isOwnedBy(player) && hand == InteractionHand.MAIN_HAND) {
            if (!level().isClientSide) {
                setOrderedToSit(!isOrderedToSit());
                getNavigation().stop();
                setTarget(null);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override protected SoundEvent getAmbientSound() { return TetoMod.AMBIENT.get(); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return TetoMod.HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return TetoMod.HURT.get(); }
    @Override public int getAmbientSoundInterval() { return 240; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) { return null; }

    public boolean isDancing() { return dancing; }

    @Override
    public boolean isFood(ItemStack stack) { return false; }

    @Override
    public void setRecordPlayingNearby(BlockPos pos, boolean playing) {
        jukebox = pos;
        dancing = playing;
    }

    @Override
    public void aiStep() {
        if (dancing && (jukebox == null || !jukebox.closerToCenterThan(position(), 3.46)
                || !level().getBlockState(jukebox).is(Blocks.JUKEBOX))) {
            dancing = false;
        }
        super.aiStep();

        if (level().isClientSide) {
            if (dancing && tickCount % 8 == 0) {
                level().addParticle(ParticleTypes.NOTE, getX(), getY() + 2.2, getZ(), random.nextInt(25) / 24.0, 0, 0);
            }
        } else if (tickCount % 100 == 0 && isTame()) {
            LivingEntity owner = getOwner();
            if (owner != null && distanceToSqr(owner) < 64 && owner.getHealth() < owner.getMaxHealth() * 0.5F) {
                owner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100));
                playSound(TetoMod.HAPPY.get(), 1.0F, 1.2F);
            }
        }
    }
}
