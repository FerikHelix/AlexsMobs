package com.github.alexthe666.alexsmobs.client.render;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.client.model.ModelTarantulaHawk;
import com.github.alexthe666.alexsmobs.client.model.ModelTarantulaHawkBaby;
import com.github.alexthe666.alexsmobs.entity.EntityTarantulaHawk;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

import javax.annotation.Nullable;

public class RenderTarantulaHawk extends AMMobRenderer<EntityTarantulaHawk, AdvancedEntityModel<AMRenderState>> {
    private static final Identifier TEXTURE = Identifier.parse("alexsmobs:textures/entity/tarantula_hawk.png");
    private static final Identifier TEXTURE_ANGRY = Identifier.parse("alexsmobs:textures/entity/tarantula_hawk_angry.png");
    private static final Identifier TEXTURE_NETHER = Identifier.parse("alexsmobs:textures/entity/tarantula_hawk_nether.png");
    private static final Identifier TEXTURE_NETHER_ANGRY = Identifier.parse("alexsmobs:textures/entity/tarantula_hawk_nether_angry.png");
    private static final Identifier TEXTURE_BABY = Identifier.parse("alexsmobs:textures/entity/tarantula_hawk_baby.png");
    private static final ModelTarantulaHawk MODEL = new ModelTarantulaHawk();
    private static final ModelTarantulaHawkBaby MODEL_BABY = new ModelTarantulaHawkBaby();
    public RenderTarantulaHawk(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, MODEL, 0.5F);
    }

    protected void scale(EntityTarantulaHawk entitylivingbaseIn, PoseStack matrixStackIn, float partialTickTime) {
        if(entitylivingbaseIn.isBaby()){
            this.model = MODEL_BABY;
        }else{
            this.model = MODEL;
            matrixStackIn.scale(0.9F, 0.9F, 0.9F);
            float f = entitylivingbaseIn.prevDragProgress + (entitylivingbaseIn.dragProgress - entitylivingbaseIn.prevDragProgress) * partialTickTime;
            matrixStackIn.rotate(Axis.YP.rotationDegrees(f * 180 * 0.2F));
        }
    }

    protected boolean isShaking(EntityTarantulaHawk hawk) {
        return hawk.isScared();
    }

    @Nullable
    @Override
    protected RenderType getRenderType(EntityTarantulaHawk hawk, boolean b0, boolean b1, boolean b2) {
        Identifier resourcelocation = this.getTextureLocation(hawk);
        if (b1) {
            return RenderTypes.entityTranslucentCull(resourcelocation);
        } else if (b0) {
            return RenderTypes.entityTranslucent(resourcelocation);
        } else {
            return b2 ? RenderTypes.outline(resourcelocation) : null;
        }
    }

    public Identifier getTextureLocation(EntityTarantulaHawk entity) {
        return entity.isBaby() ? TEXTURE_BABY : entity.isNether() ? entity.isAngry() ? TEXTURE_NETHER_ANGRY : TEXTURE_NETHER : entity.isAngry() ? TEXTURE_ANGRY : TEXTURE;
    }
}
