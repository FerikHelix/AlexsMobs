package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.render.AMRenderLayer;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.client.model.ModelSeal;
import com.github.alexthe666.alexsmobs.client.render.layer.LayerSealItem;
import com.github.alexthe666.alexsmobs.entity.EntitySeal;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.Font;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class RenderSeal extends AMMobRenderer<EntitySeal, ModelSeal> {
    private static final Identifier TEXTURE_BROWN_0 = Identifier.parse("alexsmobs:textures/entity/seal/seal_brown_0.png");
    private static final Identifier TEXTURE_BROWN_1 = Identifier.parse("alexsmobs:textures/entity/seal/seal_brown_1.png");
    private static final Identifier TEXTURE_ARCTIC_0 = Identifier.parse("alexsmobs:textures/entity/seal/seal_arctic_0.png");
    private static final Identifier TEXTURE_ARCTIC_1 = Identifier.parse("alexsmobs:textures/entity/seal/seal_arctic_1.png");
    private static final Identifier TEXTURE_ARCTIC_BABY = Identifier.parse("alexsmobs:textures/entity/seal/seal_arctic_baby.png");
    private static final Identifier TEXTURE_TEARS = Identifier.parse("alexsmobs:textures/entity/seal/seal_crying.png");
    private static final Identifier TEXTURE_TONGUE = Identifier.parse("alexsmobs:textures/entity/seal/seal_tongue.png");

    public RenderSeal(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelSeal(), 0.45F);
        this.addLayer(new LayerSealItem(this));
        this.addLayer(new SealTearsLayer(this));
    }

    public Identifier getTextureLocation(EntitySeal entity) {
        if(entity.isArctic()){
            return entity.isBaby() ? TEXTURE_ARCTIC_BABY : entity.getVariant() == 1 ? TEXTURE_ARCTIC_1 : TEXTURE_ARCTIC_0;
        }
        return entity.getVariant() == 1 ? TEXTURE_BROWN_1 : TEXTURE_BROWN_0;
    }

    @Override
    protected boolean shouldShowName(EntitySeal seal, double distanceToCameraSq) {
        return super.shouldShowName(seal, distanceToCameraSq) || seal.isTearsEasterEgg();
    }

    @Override
    protected void submitNameDisplay(AMRenderState state, PoseStack poseStack,
            net.minecraft.client.renderer.SubmitNodeCollector collector,
            net.minecraft.client.renderer.state.level.CameraRenderState camera) {
        // the tears easter egg name is drawn multi-line in render() below
        if (state.entity instanceof EntitySeal seal && seal.isTearsEasterEgg()) {
            return;
        }
        super.submitNameDisplay(state, poseStack, collector, camera);
    }

    @Override
    public void render(EntitySeal seal, float entityYaw, float partialTicks, PoseStack poseStack,
            AMBufferSource bufferSrc, int packedLight) {
        if(!seal.isTearsEasterEgg()){
            return;
        }
        double d0 = this.entityRenderDispatcher.distanceToSqr(seal);
        if (d0 >= 4096) { // 64 blocks squared
            return;
        }
        float f = seal.getBbHeight() + 0.5F;
        String fullText = seal.getDisplayName().getString();
        if (fullText.length() > 512) {
            fullText = fullText.substring(0, 512);
        }
        String[] split = fullText.split(" ");
        StringBuilder recombined = new StringBuilder();
        List<String> strings = new ArrayList<>();
        for(int wordIndex = 0; wordIndex < split.length; wordIndex++){
            recombined.append(split[wordIndex]).append(" ");
            if(recombined.length() > 15 || wordIndex == split.length - 1){
                strings.add(recombined.toString());
                recombined = new StringBuilder();
            }
        }
        int i = 10 - 10 * strings.size();

        poseStack.pushPose();
        poseStack.translate(0.0D, (double)f, 0.0D);
        poseStack.rotate(this.entityRenderDispatcher.camera.rotation());
        poseStack.scale(-0.025F, -0.025F, 0.025F);
        int j = 0XFFFFFFFF;
        Font font = this.getFont();
        String widest = "";
        for(String print : strings) {
            if(font.width(widest) < font.width(print)){
                widest = print;
            }
        }
        float widestCenter = (float)(-font.width(widest) / 2);
        for(String print : strings){
            float f2 = (float)(-font.width(print) / 2);
            this.submitNodeCollector.submitTextBackground(poseStack, widestCenter - 1.0F, (float)i - 1.0F,
                    widestCenter + font.width(widest) + 1.0F, (float)i + 9.0F, j, Font.DisplayMode.NORMAL, 240);
            this.submitNodeCollector.submitText(poseStack, f2, (float)i,
                    net.minecraft.util.FormattedCharSequence.forward(print, net.minecraft.network.chat.Style.EMPTY),
                    true, Font.DisplayMode.NORMAL, 240, j, 0, 0);
            i += 10;
        }

        poseStack.popPose();
    }

    static class SealTearsLayer extends AMRenderLayer<EntitySeal, ModelSeal> {

        public SealTearsLayer(RenderSeal p_i50928_1_) {
            super(p_i50928_1_);
        }

        public void render(PoseStack matrixStackIn, AMBufferSource bufferIn, int packedLightIn, EntitySeal entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            if(entitylivingbaseIn.isTearsEasterEgg()){
                VertexConsumer lead = bufferIn.getBuffer(AMRenderTypes.entityCutoutNoCull(TEXTURE_TEARS));
                this.getParentModel().renderToBufferCustom(matrixStackIn, lead, packedLightIn, LivingEntityRenderer.getOverlayCoords(this.renderState, 0), -1);
            }
        }
    }
}
