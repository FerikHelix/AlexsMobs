package com.github.alexthe666.alexsmobs.client.render;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;

/**
 * Render state bridge carrying the live entity so legacy 1.20.1 style renderers and models can keep
 * using entity getters while the 26.4 pipeline works with extracted render states.
 */
public class AMRenderState extends LivingEntityRenderState {
    public Entity entity;
}
