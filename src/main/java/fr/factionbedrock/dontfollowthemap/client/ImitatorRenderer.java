package fr.factionbedrock.dontfollowthemap.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.factionbedrock.dontfollowthemap.entity.ImitatorEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Draws the imitator exactly like a player: wide or slim arms from the skin, outer skin layers, cape, held item, name tag (only the name
 * of the player it passes for, shown as players' are). 1.20.1's player renderer takes nothing but players: this one does the same for the imitator.
 */
public class ImitatorRenderer extends HumanoidMobRenderer<ImitatorEntity, PlayerModel<ImitatorEntity>>
{
    private final PlayerModel<ImitatorEntity> wide, slim;
    /** The skin of the imitator being drawn. */
    private Skin skin = new Skin(DefaultPlayerSkin.getDefaultSkin(), false, null);

    public ImitatorRenderer(EntityRendererProvider.Context context)
    {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        this.wide = this.model;
        this.slim = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        this.addLayer(new CapeLayer());
    }

    @Override public void render(ImitatorEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light)
    {
        this.skin = skinOf(entity);
        this.model = this.skin.slim() ? this.slim : this.wide;
        this.model.leftArmPose = armPose(entity, HumanoidArm.LEFT);
        this.model.rightArmPose = armPose(entity, HumanoidArm.RIGHT);
        super.render(entity, yaw, partialTicks, poseStack, buffers, light);
    }

    private static HumanoidModel.ArmPose armPose(ImitatorEntity entity, HumanoidArm arm)
    {
        InteractionHand hand = entity.getMainArm() == arm ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        return entity.getItemInHand(hand).isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
    }

    /** The skin of the player it passes for while they are connected, else the default skin their UUID gives. */
    private static Skin skinOf(ImitatorEntity entity)
    {
        UUID owner = entity.getSkinOwner();
        if (owner == null) {return new Skin(DefaultPlayerSkin.getDefaultSkin(), false, null);}
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        PlayerInfo info = connection == null ? null : connection.getPlayerInfo(owner);
        return info != null ? new Skin(info.getSkinLocation(), "slim".equals(info.getModelName()), info.getCapeLocation())
                : new Skin(DefaultPlayerSkin.getDefaultSkin(owner), "slim".equals(DefaultPlayerSkin.getSkinModelName(owner)), null);
    }

    //players are drawn a little smaller than they are
    @Override protected void scale(ImitatorEntity entity, PoseStack poseStack, float partialTicks) {poseStack.scale(0.9375F, 0.9375F, 0.9375F);}

    @Override public ResourceLocation getTextureLocation(ImitatorEntity entity) {return this.skin.texture();}

    /** What 1.20.1 tells of a player's skin: its texture, whether its arms are slim, and their cape. */
    private record Skin(ResourceLocation texture, boolean slim, @Nullable ResourceLocation cape) {}

    /** The cape of the player it passes for, hanging as on a player standing still. */
    private class CapeLayer extends RenderLayer<ImitatorEntity, PlayerModel<ImitatorEntity>>
    {
        private CapeLayer() {super(ImitatorRenderer.this);}

        @Override public void render(PoseStack poseStack, MultiBufferSource buffers, int light, ImitatorEntity entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch)
        {
            ResourceLocation cape = ImitatorRenderer.this.skin.cape();
            if (cape == null || entity.isInvisible()) {return;}
            poseStack.pushPose();
            poseStack.translate(0.0F, 0.0F, 0.125F);
            poseStack.mulPose(Axis.XP.rotationDegrees(6.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            this.getParentModel().renderCloak(poseStack, buffers.getBuffer(RenderType.entitySolid(cape)), light, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
        }
    }
}
