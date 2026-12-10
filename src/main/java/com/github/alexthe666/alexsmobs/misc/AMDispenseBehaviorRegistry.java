package com.github.alexthe666.alexsmobs.misc;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AMDispenseBehaviorRegistry {

    public static final DeferredRegister<MapCodec<? extends DispenseBehavior>> DEF_REG = DeferredRegister.create(Registries.DISPENSE_BEHAVIOR_TYPE, AlexsMobs.MODID);

    public static final DeferredHolder<MapCodec<? extends DispenseBehavior>, MapCodec<AMProjectileDispenseBehavior>> SHOOT_ENTITY = DEF_REG.register("shoot_entity", () -> AMProjectileDispenseBehavior.MAP_CODEC);
}
