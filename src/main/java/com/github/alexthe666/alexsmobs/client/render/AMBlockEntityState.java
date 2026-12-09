package com.github.alexthe666.alexsmobs.client.render;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Render state bridge for legacy block entity renderers.
 */
public class AMBlockEntityState extends BlockEntityRenderState {
    public BlockEntity entity;
    public float partialTick;
}
