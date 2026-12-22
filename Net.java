package com.fan.tetomod;

import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class Net {
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(TetoMod.ID, "main"), () -> "1", "1"::equals, "1"::equals);

    public record Action(int entityId, int action) {
        static void encode(Action m, FriendlyByteBuf buf) {
            buf.writeVarInt(m.entityId);
            buf.writeVarInt(m.action);
        }

        static Action decode(FriendlyByteBuf buf) {
            return new Action(buf.readVarInt(), buf.readVarInt());
        }

        static void handle(Action m, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player == null) return;
                Entity e = player.level().getEntity(m.entityId);
                if (!(e instanceof TetoEntity pet) || !pet.isOwnedBy(player) || player.distanceToSqr(pet) > 100) return;

                if (m.action == 0) {
                    pet.setOrderedToSit(!pet.isOrderedToSit());
                    pet.getNavigation().stop();
                } else if (m.action == 1) {
                    pet.setOrderedToSit(false);
                    pet.teleportTo(player.getX(), player.getY(), player.getZ());
                } else if (m.action == 2) {
                    player.serverLevel().playSound(null, pet.blockPosition(), TetoMod.FANFARE.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
                    player.serverLevel().sendParticles(ParticleTypes.NOTE, pet.getX(), pet.getY() + 2.2, pet.getZ(), 10, 0.5, 0.3, 0.5, 1.0);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    static void register() {
        CHANNEL.registerMessage(0, Action.class, Action::encode, Action::decode, Action::handle);
    }
}
