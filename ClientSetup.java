package com.fan.tetomod;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TetoMod.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    private static final ResourceLocation CUSTOM = new ResourceLocation(TetoMod.ID, "textures/entity/teto.png");
    private static final ResourceLocation FALLBACK = new ResourceLocation("minecraft", "textures/entity/player/wide/alex.png");

    private static final ResourceLocation BAKER = new ResourceLocation(TetoMod.ID, "textures/entity/baker.png");

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(TetoMod.TETO.get(), Renderer::new);
        e.registerEntityRenderer(TetoMod.BAKER.get(), Renderer::new);
        e.registerEntityRenderer(TetoMod.BREAD_SHOT.get(), ThrownItemRenderer::new);
    }

    static class DanceModel extends PlayerModel<TetoEntity> {
        DanceModel(ModelPart root) {
            super(root, false);
        }

        @Override
        public void setupAnim(TetoEntity entity, float swing, float amount, float age, float yaw, float pitch) {
            riding = entity.isInSittingPose();
            super.setupAnim(entity, swing, amount, age, yaw, pitch);
            head.zRot = 0.0F;
            if (entity.isDancing()) {
                float t = age * 0.45F;
                rightArm.xRot = -2.6F + Mth.sin(t) * 0.5F;
                leftArm.xRot = -2.6F - Mth.sin(t) * 0.5F;
                rightArm.zRot = Mth.cos(t) * 0.3F;
                leftArm.zRot = Mth.cos(t) * 0.3F;
                head.zRot = Mth.sin(t) * 0.2F;
                rightSleeve.copyFrom(rightArm);
                leftSleeve.copyFrom(leftArm);
            }
            hat.copyFrom(head);
        }
    }

    static class Renderer extends HumanoidMobRenderer<TetoEntity, PlayerModel<TetoEntity>> {
        Renderer(EntityRendererProvider.Context ctx) {
            super(ctx, new DanceModel(ctx.bakeLayer(ModelLayers.PLAYER)), 0.5F);
        }

        @Override
        public void render(TetoEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            pose.pushPose();
            if (entity.isInSittingPose()) pose.translate(0.0, -0.55, 0.0);
            super.render(entity, yaw, partial, pose, buffers, light);
            pose.popPose();
        }

        @Override
        public ResourceLocation getTextureLocation(TetoEntity entity) {
            if (entity.getType() == TetoMod.BAKER.get()) return BAKER;
            return Minecraft.getInstance().getResourceManager().getResource(CUSTOM).isPresent() ? CUSTOM : FALLBACK;
        }
    }
}
