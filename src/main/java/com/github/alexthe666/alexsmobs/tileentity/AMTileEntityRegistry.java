package com.github.alexthe666.alexsmobs.tileentity;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.block.AMBlockRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AMTileEntityRegistry {

    public static final DeferredRegister<BlockEntityType<?>> DEF_REG = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AlexsMobs.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityLeafcutterAnthill>> LEAFCUTTER_ANTHILL = DEF_REG.register("leafcutter_anthill_te", () -> new BlockEntityType<>(TileEntityLeafcutterAnthill::new, AMBlockRegistry.LEAFCUTTER_ANTHILL.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityCapsid>> CAPSID = DEF_REG.register("capsid_te", () -> new BlockEntityType<>(TileEntityCapsid::new, AMBlockRegistry.CAPSID.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityVoidWormBeak>> VOID_WORM_BEAK = DEF_REG.register("void_worm_beak_te", () -> new BlockEntityType<>(TileEntityVoidWormBeak::new, AMBlockRegistry.VOID_WORM_BEAK.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityTerrapinEgg>> TERRAPIN_EGG = DEF_REG.register("terrapin_egg_te", () -> new BlockEntityType<>(TileEntityTerrapinEgg::new, AMBlockRegistry.TERRAPIN_EGG.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityTransmutationTable>> TRANSMUTATION_TABLE = DEF_REG.register("transmutation_table", () -> new BlockEntityType<>(TileEntityTransmutationTable::new, AMBlockRegistry.TRANSMUTATION_TABLE.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntitySculkBoomer>> SCULK_BOOMER = DEF_REG.register("sculk_boomer", () -> new BlockEntityType<>(TileEntitySculkBoomer::new, AMBlockRegistry.SCULK_BOOMER.get()));
    
    // End Pirate TileEntities
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityEndPirateDoor>> END_PIRATE_DOOR = DEF_REG.register("end_pirate_door_te", () -> new BlockEntityType<>(TileEntityEndPirateDoor::new, AMBlockRegistry.END_PIRATE_DOOR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityEndPirateAnchor>> END_PIRATE_ANCHOR = DEF_REG.register("end_pirate_anchor_te", () -> new BlockEntityType<>(TileEntityEndPirateAnchor::new, AMBlockRegistry.END_PIRATE_ANCHOR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityEndPirateAnchorWinch>> END_PIRATE_ANCHOR_WINCH = DEF_REG.register("end_pirate_anchor_winch_te", () -> new BlockEntityType<>(TileEntityEndPirateAnchorWinch::new, AMBlockRegistry.END_PIRATE_ANCHOR_WINCH.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityEndPirateShipWheel>> END_PIRATE_SHIP_WHEEL = DEF_REG.register("end_pirate_ship_wheel_te", () -> new BlockEntityType<>(TileEntityEndPirateShipWheel::new, AMBlockRegistry.END_PIRATE_SHIP_WHEEL.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityEndPirateFlag>> END_PIRATE_FLAG = DEF_REG.register("end_pirate_flag_te", () -> new BlockEntityType<>(TileEntityEndPirateFlag::new, AMBlockRegistry.END_PIRATE_FLAG.get()));

}
