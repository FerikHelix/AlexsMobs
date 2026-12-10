package com.github.alexthe666.alexsmobs.client.render.layer;

import com.github.alexthe666.alexsmobs.client.render.AMRenderLayer;
import com.github.alexthe666.alexsmobs.client.render.AMRenderState;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;

import com.github.alexthe666.alexsmobs.client.model.ModelUnderminerDwarf;
import com.github.alexthe666.alexsmobs.client.render.RenderUnderminer;
import com.github.alexthe666.alexsmobs.entity.EntityUnderminer;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import com.github.alexthe666.alexsmobs.client.render.AMBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class LayerUnderminerItem extends AMRenderLayer<EntityUnderminer, AdvancedEntityModel<AMRenderState>> {

    public LayerUnderminerItem(RenderUnderminer render) {
        super(render);
    }

    public void render(PoseStack matrixStackIn, AMBufferSource bufferIn, int packedLightIn, EntityUnderminer entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if(!entitylivingbaseIn.isFullyHidden()){
            ItemStack itemstack = entitylivingbaseIn.getItemBySlot(EquipmentSlot.MAINHAND);
            if(RenderUnderminer.renderWithPickaxe){
                itemstack = new ItemStack(AMItemRegistry.GHOSTLY_PICKAXE.get());
            }
            matrixStackIn.pushPose();
            matrixStackIn.pushPose();
            float f = entitylivingbaseIn.getMainArm() == HumanoidArm.LEFT ? 0.1F : -0.1F;
            float f1 = entitylivingbaseIn.isDwarf() ? 0.5F : 0.45F;
            if(entitylivingbaseIn.isDwarf()){
                matrixStackIn.translate(0F,  1F, 0F);
                f *= 0.3F;
            }else{
                matrixStackIn.translate(0F,  0.2F, 0);
            }
            translateToHand(entitylivingbaseIn.getMainArm(), matrixStackIn);
            matrixStackIn.translate(f,  f1,  -0.15F);

            matrixStackIn.rotate(Axis.XP.rotationDegrees(-90));
            matrixStackIn.rotate(Axis.YP.rotationDegrees(180));
            net.minecraft.client.renderer.item.ItemStackRenderState renderer = new net.minecraft.client.renderer.item.ItemStackRenderState();
            Minecraft.getInstance().getItemModelResolver().updateForLiving(renderer, itemstack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, entitylivingbaseIn);
                renderer.submit(matrixStackIn, this.submitNodeCollector, packedLightIn, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0);
            matrixStackIn.popPose();
            matrixStackIn.popPose();
        }
    }

    protected void translateToHand(HumanoidArm arm, PoseStack matrixStack) {
        if(getParentModel() instanceof ModelUnderminerDwarf){
            ((ModelUnderminerDwarf)getParentModel()).translateToHand(arm, matrixStack);
        }else if(getParentModel() instanceof ArmedModel){
            ((ArmedModel) getParentModel()).translateToHand(this.renderState, arm, matrixStack);
        }
    }
}
