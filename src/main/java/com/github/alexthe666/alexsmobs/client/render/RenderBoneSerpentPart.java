package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.client.model.ModelBoneSerpentBody;
import com.github.alexthe666.alexsmobs.client.model.ModelBoneSerpentTail;
import com.github.alexthe666.alexsmobs.entity.EntityBoneSerpentPart;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.Identifier;

public class RenderBoneSerpentPart extends AMLivingEntityRenderer<EntityBoneSerpentPart, AdvancedEntityModel<AMRenderState>> {
    private static final Identifier TEXTURE_BODY = Identifier.parse("alexsmobs:textures/entity/bone_serpent_mid.png");
    private static final Identifier TEXTURE_TAIL = Identifier.parse("alexsmobs:textures/entity/bone_serpent_tail.png");
    private final ModelBoneSerpentBody bodyModel = new ModelBoneSerpentBody();
    private final ModelBoneSerpentTail tailModel = new ModelBoneSerpentTail();

    public RenderBoneSerpentPart(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new ModelBoneSerpentBody(), 0.3F);
    }

    @Override
    protected boolean shouldShowName(EntityBoneSerpentPart entity, double distanceToCameraSq) {
        return super.shouldShowName(entity, distanceToCameraSq) && (entity.shouldShowName() || entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity);
    }

    @Override
    protected void scale(AMRenderState state, PoseStack matrixStackIn) {
        EntityBoneSerpentPart part = (EntityBoneSerpentPart) state.entity;
        this.model = part.isTail() ? tailModel : bodyModel;
    }


    public Identifier getTextureLocation(EntityBoneSerpentPart entity) {
        return entity.isTail() ? TEXTURE_TAIL : TEXTURE_BODY;
    }
}
