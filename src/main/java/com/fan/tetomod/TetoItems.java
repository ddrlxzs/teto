package com.fan.tetomod;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class TetoItems {
    public static class Bonker extends SwordItem {
        public Bonker(Properties p) { super(Tiers.IRON, 3, -2.4F, p); }
        @Override
        public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable(getDescriptionId() + ".tip").withStyle(ChatFormatting.GRAY));
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            target.playSound(TetoMod.BONK.get(), 1.0F, 0.9F + attacker.getRandom().nextFloat() * 0.2F);
            target.knockback(0.8, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
            return super.hurtEnemy(stack, target, attacker);
        }
    }

    public static class Drill extends PickaxeItem {
        public Drill(Properties p) { super(Tiers.DIAMOND, 1, -2.8F, p); }
        @Override
        public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable(getDescriptionId() + ".tip").withStyle(ChatFormatting.GRAY));
        }

        @Override
        public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
            if (!level.isClientSide) level.playSound(null, pos, TetoMod.DRILL.get(), SoundSource.PLAYERS, 0.6F, 1.0F);
            return super.mineBlock(stack, level, state, pos, miner);
        }
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            Vec3 look = player.getLookAngle();
            player.push(look.x * 1.4, look.y * 0.6 + 0.2, look.z * 1.4);
            player.getCooldowns().addCooldown(this, 60);
            player.playSound(TetoMod.DASH.get(), 1.0F, 1.0F);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }

    public static class AprilCard extends Item {
        public AprilCard(Properties p) { super(p); }
        @Override
        public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable(getDescriptionId() + ".tip").withStyle(ChatFormatting.GRAY));
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide) {
                boolean lucky = level.random.nextBoolean();
                MobEffect effect = lucky ? MobEffects.MOVEMENT_SPEED : MobEffects.LEVITATION;
                player.addEffect(new MobEffectInstance(effect, lucky ? 600 : 60));
                level.playSound(null, player.blockPosition(), lucky ? TetoMod.FANFARE.get() : TetoMod.FOOLED.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                player.getCooldowns().addCooldown(this, 200);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }

    public static class SqueakBlock extends Block {
        public SqueakBlock(Properties p) { super(p); }
        @Override
        public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (!level.isClientSide) level.playSound(null, pos, TetoMod.SQUEAK.get(), SoundSource.BLOCKS, 1.0F, 0.8F + level.random.nextFloat() * 0.5F);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }

    public static class Tip extends Item {
        public Tip(Properties p) { super(p); }
        @Override
        public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable(getDescriptionId() + ".tip").withStyle(ChatFormatting.GRAY));
        }
    }

    public static class Toss extends Tip {
        public Toss(Properties p) { super(p); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            level.playSound(null, player.blockPosition(), TetoMod.THROW.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
            if (!level.isClientSide) {
                BreadShot shot = new BreadShot(player, level);
                shot.setItem(stack);
                shot.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
                level.addFreshEntity(shot);
            }
            player.getCooldowns().addCooldown(this, 8);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }
}
