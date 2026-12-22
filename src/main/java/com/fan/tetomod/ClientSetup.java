package com.fan.tetomod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TetoMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    private static final ResourceLocation CUSTOM = new ResourceLocation(TetoMod.ID, "textures/entity/teto.png");
    private static final ResourceLocation FALLBACK = new ResourceLocation("minecraft", "textures/entity/player/wide/alex.png");

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(TetoMod.TETO.get(), Renderer::new);
    }

    static class Renderer extends HumanoidMobRenderer<TetoEntity, PlayerModel<TetoEntity>> {
        Renderer(EntityRendererProvider.Context ctx) {
            super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        }

        @Override
        public ResourceLocation getTextureLocation(TetoEntity entity) {
            return Minecraft.getInstance().getResourceManager().getResource(CUSTOM).isPresent() ? CUSTOM : FALLBACK;
        }
    }
}
