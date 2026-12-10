package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.render.AMRenderLayer;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.client.model.ModelBison;
import com.github.alexthe666.alexsmobs.client.model.ModelBisonBaby;
import com.github.alexthe666.alexsmobs.entity.EntityBison;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.Identifier;

public class RenderBison extends AMMobRenderer<EntityBison, AdvancedEntityModel<AMRenderState>> {
    private static final Identifier TEXTURE_BABY = Identifier.parse("alexsmobs:textures/entity/bison_baby.png");
    private static final Identifier TEXTURE_BABY_SNOWY = Identifier.parse("alexsmobs:textures/entity/bison_baby_snowy.png");
    private static final Identifier TEXTURE_SNOWY = Identifier.parse("alexsmobs:textures/entity/bison_snowy.png");
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/bison.png");
    private static final Identifier TEXTURE_SHEARED = Identifier.parse("alexsmobs:textures/entity/bison_sheared.png");
    private final ModelBison modelBison = new ModelBison();
    private final ModelBisonBaby modelBaby = new ModelBisonBaby();

    public RenderBison(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelBison(), 0.8F);
        this.addLayer(new LayerSnow());
    }

    @Override
    protected void scale(AMRenderState state, PoseStack matrixStackIn) {
        EntityBison bison = (EntityBison) state.entity;
        if(bison.isBaby()){
            model = modelBaby;
        }else{
            model = modelBison;
        }
    }

    public Identifier getTextureLocation(EntityBison entity) {
        return entity.isBaby() ? TEXTURE_BABY : entity.isSheared() ? TEXTURE_SHEARED : TEXTURE;
    }

    class LayerSnow extends AMRenderLayer<EntityBison, AdvancedEntityModel<AMRenderState>> {

        public LayerSnow() {
            super(RenderBison.this);
        }

        public void render(PoseStack matrixStackIn, AMBufferSource bufferIn, int packedLightIn, EntityBison entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entitylivingbaseIn.isSnowy()) {
                VertexConsumer ivertexbuilder = bufferIn.getBuffer(RenderTypes.entityCutout(entitylivingbaseIn.isBaby() ? TEXTURE_BABY_SNOWY : TEXTURE_SNOWY));
                this.getParentModel().renderToBufferCustom(matrixStackIn, ivertexbuilder, packedLightIn, AMRenderUtil.getOverlayCoords(entitylivingbaseIn, 0.0F), -1);
            }
        }
    }
}
