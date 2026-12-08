package fr.factionbedrock.dontfollowthemap.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.factionbedrock.dontfollowthemap.DontFollowTheMap;
import fr.factionbedrock.dontfollowthemap.entity.HerobrineEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Herobrine and his apparitions: the default (wide) Steve skin from the game itself, with glowing white eyes on top.
 * The eyes texture is the only image of the mod involved: four white pixels where Steve's eyes are.
 */
public class HerobrineRenderer extends HumanoidMobRenderer<Mob, HerobrineRenderer.HerobrineModel>
{
    private static final ResourceLocation STEVE = new ResourceLocation("textures/entity/player/wide/steve.png");
    private static final RenderType EYES = RenderType.eyes(DontFollowTheMap.id("textures/entity/herobrine_eyes.png"));

    public HerobrineRenderer(EntityRendererProvider.Context context)
    {
        //the player geometry (with its outer layer), animated like any humanoid
        super(context, new HerobrineModel(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
        this.addLayer(new EyesLayer<>(this) {@Override public RenderType renderType() {return EYES;}});
    }

    @Override public ResourceLocation getTextureLocation(Mob entity) {return STEVE;}

    /** Crouching (behind a wall in a tunnel): a little lower, like a sneaking player, so that his feet stay on the ground. */
    @Override public Vec3 getRenderOffset(Mob entity, float partialTicks)
    {
        Vec3 offset = super.getRenderOffset(entity, partialTicks);
        return entity.isCrouching() ? offset.add(0.0D, entity.getScale() * -2.0F / 16.0D, 0.0D) : offset;
    }

    @Override protected float getFlipDegrees(Mob entity) {return 0.0F;}

    @Override protected @Nullable RenderType getRenderType(Mob entity, boolean isBodyVisible, boolean forceTransparent, boolean appearGlowing)
    {
        return entity.deathTime > 0 && isBodyVisible ? RenderType.entityTranslucent(STEVE) : super.getRenderType(entity, isBodyVisible, forceTransparent, appearGlowing);
    }

    /** The player model, which 1.20.1's renderers hand the entity itself: it crouches like a player, keeps its legs still while he floats, and fades out while he dies. */
    public static class HerobrineModel extends PlayerModel<Mob>
    {
        /** 1 while he lives, down to 0 as he fades away. */
        private float alpha = 1.0F;

        public HerobrineModel(ModelPart root) {super(root, false);}

        @Override public void prepareMobModel(Mob entity, float limbSwing, float limbSwingAmount, float partialTicks)
        {
            super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            this.crouching = entity.isCrouching();
            this.alpha = entity.deathTime > 0 ? 1.0F - Mth.clamp((entity.deathTime + partialTicks) / HerobrineEntity.DEATH_DURATION, 0.0F, 1.0F) : 1.0F;
        }

        //floating (see Pursuit): his legs stay still
        @Override public void setupAnim(Mob entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch)
        {
            super.setupAnim(entity, limbSwing, entity.deathTime <= 0 && entity.isNoGravity() ? 0.0F : limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        }

        //no red flash while he fades away
        @Override public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha)
        {
            super.renderToBuffer(poseStack, buffer, light, this.alpha < 1.0F ? OverlayTexture.NO_OVERLAY : overlay, red, green, blue, alpha * this.alpha);
        }
    }
}
