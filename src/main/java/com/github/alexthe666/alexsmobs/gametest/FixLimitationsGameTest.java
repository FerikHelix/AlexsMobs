package com.github.alexthe666.alexsmobs.gametest;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.block.AMBlockRegistry;
import com.github.alexthe666.alexsmobs.config.AMConfig;
import com.github.alexthe666.alexsmobs.entity.EntityMungus;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Runtime guards for the behaviours restored by the fix-known-limitations change:
 * wandering-trader spawn-weight gates, dispenser projectile firing, and Mungus
 * type-2 biome transformation + revert persistence (server side).
 */
public class FixLimitationsGameTest extends GameTestInstance {
    private static final MapCodec<FixLimitationsGameTest> CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(TestData.CODEC.forGetter((FixLimitationsGameTest test) -> test.info()))
                    .apply(i, FixLimitationsGameTest::new));

    private static final int MAX_TICKS = 1200;
    private static final int TRADERS_PER_SAMPLE = 250;

    public FixLimitationsGameTest(TestData<Holder<TestEnvironmentDefinition<?>>> info) {
        super(info);
    }

    public static void registerTests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(
                Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "fix_limitations_env"));
        var data = new TestData<>(environment, Identifier.withDefaultNamespace("empty"), MAX_TICKS, 0, true);
        event.registerTest(
                Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "fix_limitations"),
                new FixLimitationsGameTest(data));
    }

    private final List<String> failures = new ArrayList<>();

    @Override
    public void run(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        buildPlatform(helper);
        try {
            checkTradeWeightGates(helper);
        } catch (Throwable t) {
            failures.add("trade gates exception: " + t);
        }
        checkProjectiles(helper, level);
        checkMungusTransformAndRevert(helper, level);
    }

    private void finish(GameTestHelper helper) {
        if (!failures.isEmpty()) {
            helper.fail("FixLimitations failures:\n" + String.join("\n", failures));
            return;
        }
        helper.succeed();
    }

    // ---- wandering trader spawn-weight gates ----

    private void checkTradeWeightGates(GameTestHelper helper) {
        boolean oldMaster = AMConfig.wanderingTraderOffers;
        int oldCockroach = AMConfig.cockroachSpawnWeight;
        int oldBlobfish = AMConfig.blobfishSpawnWeight;
        int oldCrocodile = AMConfig.crocodileSpawnWeight;
        try {
            AMConfig.wanderingTraderOffers = true;
            AMConfig.cockroachSpawnWeight = 4;
            AMConfig.blobfishSpawnWeight = 30;
            AMConfig.crocodileSpawnWeight = 20;
            Set<Item> defaultSeen = sampleWanderingItems(helper, TRADERS_PER_SAMPLE);
            Item[] gatedItems = {AMItemRegistry.COCKROACH_OOTHECA.get(), AMItemRegistry.BLOBFISH_BUCKET.get(), AMBlockRegistry.CROCODILE_EGG.get().asItem()};
            for (Item gated : gatedItems) {
                if (!defaultSeen.contains(gated)) {
                    failures.add("default wander sample never offered " + BuiltInRegistries.ITEM.getKey(gated)
                            + " in " + TRADERS_PER_SAMPLE + " traders (gate check would be vacuous)");
                }
            }

            AMConfig.cockroachSpawnWeight = 0;
            AMConfig.blobfishSpawnWeight = 0;
            AMConfig.crocodileSpawnWeight = 0;
            Set<Item> gatedSeen = sampleWanderingItems(helper, TRADERS_PER_SAMPLE);
            for (Item gated : gatedItems) {
                if (gatedSeen.contains(gated)) {
                    failures.add("spawn-weight 0 still offered " + BuiltInRegistries.ITEM.getKey(gated));
                }
            }
            boolean ungatedSeen = gatedSeen.contains(AMItemRegistry.ANIMAL_DICTIONARY.get())
                    || gatedSeen.contains(AMItemRegistry.BEAR_FUR.get())
                    || gatedSeen.contains(AMItemRegistry.CROCODILE_SCUTE.get())
                    || gatedSeen.contains(AMItemRegistry.BLOOD_SAC.get());
            if (!ungatedSeen) {
                failures.add("no ungated alexsmobs offers in gated sample (pool broken?)");
            }
            AlexsMobs.LOGGER.info("[AM-GAMETEST] trade gates: default={} gated-ok, ungatedSeen={}", defaultSeen.size(), ungatedSeen);
        } finally {
            AMConfig.wanderingTraderOffers = oldMaster;
            AMConfig.cockroachSpawnWeight = oldCockroach;
            AMConfig.blobfishSpawnWeight = oldBlobfish;
            AMConfig.crocodileSpawnWeight = oldCrocodile;
        }
    }

    private Set<Item> sampleWanderingItems(GameTestHelper helper, int traders) {
        Set<Item> seen = new HashSet<>();
        for (int i = 0; i < traders; i++) {
            var entity = helper.spawn(EntityTypes.WANDERING_TRADER, new BlockPos(2 + (i % 8), 1, 10 + (i / 8) % 4));
            if (entity instanceof WanderingTrader trader) {
                trader.getOffers().forEach(offer -> seen.add(offer.getResult().getItem()));
                trader.discard();
            }
        }
        return seen;
    }

    // ---- dispenser projectiles ----

    private void checkProjectiles(GameTestHelper helper, ServerLevel level) {
        record Case(Item item, EntityType<?> projectileType, String label) {
        }
        List<Case> cases = List.of(
                new Case(AMItemRegistry.ANCIENT_DART.get(), com.github.alexthe666.alexsmobs.entity.AMEntityRegistry.TOSSED_ITEM.get(), "ancient_dart"),
                new Case(AMItemRegistry.SHARK_TOOTH_ARROW.get(), com.github.alexthe666.alexsmobs.entity.AMEntityRegistry.SHARK_TOOTH_ARROW.get(), "shark_tooth_arrow"),
                new Case(AMItemRegistry.COCKROACH_OOTHECA.get(), com.github.alexthe666.alexsmobs.entity.AMEntityRegistry.COCKROACH_EGG.get(), "cockroach_ootheca"),
                new Case(AMItemRegistry.EMU_EGG.get(), com.github.alexthe666.alexsmobs.entity.AMEntityRegistry.EMU_EGG.get(), "emu_egg"),
                new Case(AMItemRegistry.ENDERIOPHAGE_ROCKET.get(), com.github.alexthe666.alexsmobs.entity.AMEntityRegistry.ENDERIOPHAGE_ROCKET.get(), "enderiophage_rocket"));
        List<BlockPos> dispensers = new ArrayList<>();
        for (int i = 0; i < cases.size(); i++) {
            // one dispenser per row: a shared row would put the next
            // dispenser's redstone power block in the previous one's firing lane
            BlockPos pos = new BlockPos(2 + i * 5, 1, 2 + i * 4);
            dispensers.add(pos);
            helper.setBlock(pos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
            DispenserBlockEntity be = helper.getBlockEntity(pos, DispenserBlockEntity.class);
            be.setItem(0, new ItemStack(cases.get(i).item()));
        }
        // power all dispensers from behind (west side)
        for (BlockPos pos : dispensers) {
            helper.setBlock(pos.west(), Blocks.REDSTONE_BLOCK);
        }
        // dispenser schedules its dispense tick 4 ticks after being powered;
        // check 2 ticks after firing, while every projectile is still in flight
        helper.runAfterDelay(6, () -> {
            for (int i = 0; i < cases.size(); i++) {
                Case c = cases.get(i);
                BlockPos area = new BlockPos(4 + i * 5, 1, 2 + i * 4);
                try {
                    helper.assertEntityPresent(c.projectileType(), area, 6.0D);
                } catch (GameTestAssertException e) {
                    failures.add(c.label() + ": projectile entity not present shortly after dispensing");
                }
                DispenserBlockEntity be = helper.getBlockEntity(dispensers.get(i), DispenserBlockEntity.class);
                if (!be.getItem(0).isEmpty()) {
                    failures.add(c.label() + ": dispenser did not consume the item");
                }
            }
            AlexsMobs.LOGGER.info("[AM-GAMETEST] projectile dispenser checks done");
        });
    }

    // ---- Mungus biome transformation + revert ----

    private void checkMungusTransformAndRevert(GameTestHelper helper, ServerLevel level) {
        BlockPos target = new BlockPos(20, 1, 20);
        BlockPos absTarget = helper.absolutePos(target);
        ResourceKey<Biome> before = biomeKeyAt(level, absTarget);

        var mungusEntity = helper.spawn(com.github.alexthe666.alexsmobs.entity.AMEntityRegistry.MUNGUS.get(), target);
        if (!(mungusEntity instanceof EntityMungus mungus)) {
            failures.add("mungus spawn type wrong");
            helper.runAfterDelay(1, () -> finish(helper));
            return;
        }
        mungus.setBaby(false);
        mungus.setMushroomCount(5);
        // let the test chunk finish generating to full status before transforming,
        // otherwise biome fill on generation overwrites the transformed section
        helper.runAfterDelay(40, () -> {
            mungus.hurtServer(level, level.damageSources().generic(), 1000.0F);
            // Drive the death ticks directly: the 1x1x1 test structure only
            // guarantees a small ticking area, and this chunk may sit outside
            // it, which would stall tickDeath (and the explosion) forever.
            for (int i = 0; i < 30 && !mungus.isRemoved(); i++) {
                mungus.baseTick();
            }
        });

        helper.runAfterDelay(90, () -> {
            try {
                ResourceKey<Biome> after = biomeKeyAt(level, absTarget);
                if (after != Biomes.MUSHROOM_FIELDS) {
                    failures.add("mungus transform did not set mushroom_fields biome (got " + after + ")");
                }
            } catch (Throwable t) {
                failures.add("mungus transform check exception: " + t);
            }
            // revert: fresh mungus fed a poisonous potato by a mock player
            var mungus2Entity = helper.spawn(com.github.alexthe666.alexsmobs.entity.AMEntityRegistry.MUNGUS.get(), target);
            if (!(mungus2Entity instanceof EntityMungus mungus2)) {
                failures.add("second mungus spawn type wrong");
                finish(helper);
                return;
            }
            mungus2.setBaby(false);
            Player mockPlayer = helper.makeMockPlayer(GameType.SURVIVAL);
            mockPlayer.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.POISONOUS_POTATO));
            mungus2.mobInteract(mockPlayer, InteractionHand.MAIN_HAND);
            if (!mungus2.isReverting()) {
                failures.add("poisonous potato did not set mungus reverting state");
                finish(helper);
                return;
            }
            // same ticking-area caveat as the death path: drive the swell ticks
            for (int i = 0; i < 40 && mungus2.isReverting(); i++) {
                mungus2.baseTick();
            }
            helper.runAfterDelay(40, () -> {
                try {
                    ResourceKey<Biome> reverted = biomeKeyAt(level, absTarget);
                    if (reverted == Biomes.MUSHROOM_FIELDS) {
                        failures.add("mungus revert did not restore generator biome (still mushroom_fields)");
                    } else if (reverted != before) {
                        failures.add("mungus revert biome " + reverted + " != original generator biome " + before);
                    }
                    AlexsMobs.LOGGER.info("[AM-GAMETEST] mungus transform+revert done (before={} after={})", before, reverted);
                } catch (Throwable t) {
                    failures.add("mungus revert check exception: " + t);
                }
                finish(helper);
            });
        });
    }

    private ResourceKey<Biome> biomeKeyAt(ServerLevel level, BlockPos pos) {
        return level.getBiome(pos).unwrapKey().orElse(null);
    }

    private void buildPlatform(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (int x = -2; x <= 34; x++) {
            for (int z = -2; z <= 26; z++) {
                level.setBlock(helper.absolutePos(new BlockPos(x, 0, z)), Blocks.STONE.defaultBlockState(), 3, 512);
            }
        }
    }

    @Override
    public MapCodec<? extends GameTestInstance> codec() {
        return CODEC;
    }

    @Override
    protected MutableComponent typeDescription() {
        return Component.literal("Alex's Mobs fix-limitations behaviours");
    }
}
