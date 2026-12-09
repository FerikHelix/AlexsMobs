package com.github.alexthe666.alexsmobs.client.model;

import com.github.alexthe666.alexsmobs.client.render.AMRenderState;

import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.github.alexthe666.citadel.client.model.AdvancedModelBox;
import com.github.alexthe666.citadel.client.model.basic.BasicModelPart;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.Entity;

public class ModelSquidGrapple extends AdvancedEntityModel<AMRenderState> {
	private final AdvancedModelBox root;
	private final AdvancedModelBox tentacle;

	public ModelSquidGrapple() {
		texWidth = 128;
		texHeight = 128;

		root = new AdvancedModelBox(this, "root");
		root.setRotationPoint(0.0F, 24.0F, 0.0F);
		tentacle = new AdvancedModelBox(this, "tentacle");
		tentacle.setRotationPoint(0.0F, -1.7F, 0.0F);
		root.addChild(tentacle);
		setRotationAngle(tentacle, -1.5708F, 0.0F, 0.0F);
		tentacle.setTextureOffset(54, 60).addBox(-3.0F, -7.0F, -1.3F, 6.0F, 14.0F, 3.0F, 0.0F, false);
		this.updateDefaultPose();
	}

	@Override
	public Iterable<BasicModelPart> parts() {
		return ImmutableList.of(root);
	}

	@Override
	public void setupAnim(AMRenderState state) {
        Entity entity = (Entity) state.entity;
        float limbSwing = state.walkAnimationPos;
        float limbSwingAmount = state.walkAnimationSpeed;
        float ageInTicks = state.ageInTicks;
        float netHeadYaw = state.yRot;
        float headPitch = state.xRot;
		this.resetToDefaultPose();
	}
	@Override
	public Iterable<AdvancedModelBox> getAllParts() {
		return ImmutableList.of(root, tentacle);
	}


	public void setRotationAngle(AdvancedModelBox modelRenderer, float x, float y, float z) {
		modelRenderer.rotateAngleX = x;
		modelRenderer.rotateAngleY = y;
		modelRenderer.rotateAngleZ = z;
	}
}