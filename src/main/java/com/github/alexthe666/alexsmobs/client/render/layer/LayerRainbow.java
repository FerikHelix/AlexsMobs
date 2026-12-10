package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.render.AMRenderState;
import com.github.alexthe666.alexsmobs.client.render.AMRenderTypes;
import com.github.alexthe666.alexsmobs.client.render.AMRenderUtil;
import com.github.alexthe666.alexsmobs.entity.util.RainbowUtil;
import com.github.alexthe666.alexsmobs.item.ItemRainbowJelly;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class LayerRainbow<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {

    public LayerRainbow(RenderLayerParent<S, M> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state,
            float yRot, float xRot) {
        // 26.4 vanilla render states do not carry the live entity; only AMRenderState does.
        // Rainbow tinting on vanilla-mob/player renderers is therefore skipped for now.
        if (!(state instanceof AMRenderState amState)) {
            return;
        }
        Entity entity = amState.entity;
        if (!(entity instanceof LivingEntity livingEntity)) {
            return;
        }
        int i = RainbowUtil.getRainbowType(livingEntity);
        if (i > 0) {
            ItemRainbowJelly.RainbowType rainbowType = ItemRainbowJelly.RainbowType.values()[Math.clamp(i - 1, 0,
                    ItemRainbowJelly.RainbowType.values().length - 1)];
            poseStack.pushPose();
            submitNodeCollector.order(1).submitModel(this.getParentModel(), state, poseStack,
                    getRenderType(rainbowType), lightCoords,
                    AMRenderUtil.getOverlayCoords(livingEntity, 0), state.outlineColor);
            poseStack.popPose();
        }
    }

    private RenderType getRenderType(ItemRainbowJelly.RainbowType rainbowType) {
        return switch (rainbowType) {
            case TRANS -> AMRenderTypes.TRANS_GLINT;
            case NONBI -> AMRenderTypes.NONBI_GLINT;
            case BI -> AMRenderTypes.BI_GLINT;
            case ACE -> AMRenderTypes.ACE_GLINT;
            case WEEZER -> AMRenderTypes.WEEZER_GLINT;
            case BRAZIL -> AMRenderTypes.BRAZIL_GLINT;
            default -> AMRenderTypes.RAINBOW_GLINT;
        };
    }
}
