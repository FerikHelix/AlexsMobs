package com.github.alexthe666.alexsmobs.gametest;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.entity.*;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.entity.PartEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Summon-and-tick guard for the attribute-supplier completeness contract:
 * every LivingEntity type must expose the attributes its goals read, or
 * vanilla ticking throws "Can't find attribute ...". The source-level twin
 * of this test is scripts/attribute_audit.py; this runtime version exercises
 * the real goal selectors. Melee/tempt trigger sets below mirror the audit
 * rules (audit remains the authoritative gate for trigger detection).
 */
public class AttributeCompletenessTest extends GameTestInstance {
    private static final MapCodec<AttributeCompletenessTest> CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(TestData.CODEC.forGetter((AttributeCompletenessTest test) -> test.info()))
                    .apply(i, AttributeCompletenessTest::new));

    private static final int MAX_TICKS = 400;
    private static final int TICK_SMOKE_TICKS = 40;
    private static final int COLUMNS = 12;
    private static final int SPACING = 3;

    /** Types whose goals/code read ATTACK_DAMAGE (audit rule: attack). */
    private static final Set<Class<?>> MELEE_ATTACKERS = Set.of(
            EntityAlligatorSnappingTurtle.class, EntityAnteater.class, EntityBaldEagle.class,
            EntityBison.class, EntityBoneSerpent.class, EntityBunfungus.class,
            EntityCachalotWhale.class, EntityCaiman.class, EntityCapuchinMonkey.class,
            EntityCentipedeHead.class, EntityCosmaw.class, EntityCrocodile.class,
            EntityDropBear.class, EntityElephant.class, EntityEmu.class,
            EntityFrilledShark.class, EntityFroststalker.class, EntityGeladaMonkey.class,
            EntityGorilla.class, EntityGrizzlyBear.class, EntityHammerheadShark.class,
            EntityKangaroo.class, EntityKomodoDragon.class, EntityLeafcutterAnt.class,
            EntityLobster.class, EntityMantisShrimp.class, EntityMimicube.class,
            EntityMoose.class, EntityOrca.class, EntityRaccoon.class,
            EntityRattlesnake.class, EntityRhinoceros.class, EntityRoadrunner.class,
            EntitySeal.class, EntityShoebill.class, EntitySkelewag.class,
            EntitySnowLeopard.class, EntitySoulVulture.class, EntityTarantulaHawk.class,
            EntityTasmanianDevil.class, EntityTusklin.class, EntityUnderminer.class,
            EntityWarpedMosco.class, EntityWarpedToad.class);

    /** WaterAnimal tempt-goal users (no Animal basis to inherit TEMPT_RANGE from). */
    private static final Set<Class<?>> WATER_TEMPT_USERS = Set.of(EntityCatfish.class);

    /** Vanilla FlyingMoveControl users (audit rule: flying). */
    private static final Set<Class<?>> FLYING_CONTROL_USERS = Set.of(EntityFly.class);

    public AttributeCompletenessTest(TestData<Holder<TestEnvironmentDefinition<?>>> info) {
        super(info);
    }

    public static void registerTests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(
                Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "attribute_test_env"));
        var data = new TestData<>(environment, Identifier.withDefaultNamespace("empty"), MAX_TICKS, 0, true);
        event.registerTest(
                Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "attribute_completeness"),
                new AttributeCompletenessTest(data));
    }

    @Override
    public void run(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<Candidate> types;
        try {
            types = applicableTypes();
        } catch (ReflectiveOperationException e) {
            helper.fail("Failed to enumerate entity types: " + e);
            return;
        }
        if (types.isEmpty()) {
            helper.fail("No applicable entity types found (enumeration bug)");
            return;
        }
        AlexsMobs.LOGGER.info("[AM-GAMETEST] checking attributes for {} entity types", types.size());
        buildPlatform(helper, types.size());

        List<String> failures = new ArrayList<>();
        int slot = 0;
        for (Candidate candidate : types) {
            EntityType<?> type = candidate.type();
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
            var relativePos = new net.minecraft.core.BlockPos(
                    (slot % COLUMNS) * SPACING, 1, (slot / COLUMNS) * SPACING);
            slot++;
            Entity entity;
            try {
                entity = helper.spawn(type, relativePos);
            } catch (Throwable t) {
                failures.add(id + ": failed to spawn (" + t + ")");
                continue;
            }
            if (!(entity instanceof LivingEntity living)) {
                failures.add(id + ": spawned non-living entity (filter bug)");
                continue;
            }
            for (Holder<Attribute> required : requiredAttributes(candidate.entityClass())) {
                if (!living.getAttributes().hasAttribute(required)) {
                    failures.add(id + ": missing attribute " + required.getRegisteredName());
                }
            }

        }

        AlexsMobs.LOGGER.info("[AM-GAMETEST] attribute checks done, failures=" + failures.size());
        if (!failures.isEmpty()) {
            helper.fail("Attribute completeness failures (" + failures.size() + "):\n" + String.join("\n", failures));
            return;
        }
        // Real goal selectors tick entity AI; a missing attribute throws here.
        helper.runAfterDelay(TICK_SMOKE_TICKS, helper::succeed);
    }

    private record Candidate(EntityType<?> type, Class<?> entityClass) {
    }

    /**
     * Entity types declared in AMEntityRegistry whose concrete class is a
     * non-part LivingEntity. The concrete class comes from each holder
     * field's generic type (DeferredHolder&lt;EntityType&lt;?&gt;, EntityType&lt;X&gt;&gt;);
     * EntityType.getBaseClass() always returns Entity.class and cannot be
     * used for filtering.
     */
    private static List<Candidate> applicableTypes() throws ReflectiveOperationException {
        List<Candidate> types = new ArrayList<>();
        for (Field field : AMEntityRegistry.class.getFields()) {
            if (!DeferredHolder.class.isAssignableFrom(field.getType())
                    || !(field.getGenericType() instanceof ParameterizedType holderType)
                    || holderType.getActualTypeArguments().length != 2
                    || !(holderType.getActualTypeArguments()[1] instanceof ParameterizedType entityType)
                    || entityType.getActualTypeArguments().length != 1
                    || !(entityType.getActualTypeArguments()[0] instanceof Class<?> entityClass)) {
                continue;
            }
            if (!LivingEntity.class.isAssignableFrom(entityClass)
                    || PartEntity.class.isAssignableFrom(entityClass)) {
                continue;
            }
            Object value = field.get(null);
            if (value instanceof DeferredHolder<?, ?> holder) {
                types.add(new Candidate((EntityType<?>) holder.get(), entityClass));
            }
        }
        types.sort(Comparator.comparing(c -> BuiltInRegistries.ENTITY_TYPE.getKey(c.type()).toString()));
        return types;
    }

    private static List<Holder<Attribute>> requiredAttributes(Class<?> entityClass) {
        List<Holder<Attribute>> required = new ArrayList<>();
        required.add(Attributes.MAX_HEALTH);
        required.add(Attributes.MOVEMENT_SPEED);
        if (Animal.class.isAssignableFrom(entityClass) || WATER_TEMPT_USERS.contains(entityClass)) {
            required.add(Attributes.TEMPT_RANGE);
        }
        if (MELEE_ATTACKERS.contains(entityClass)) {
            required.add(Attributes.ATTACK_DAMAGE);
        }
        if (FLYING_CONTROL_USERS.contains(entityClass)) {
            required.add(Attributes.FLYING_SPEED);
        }
        return required;
    }

    private static void buildPlatform(GameTestHelper helper, int typeCount) {
        ServerLevel level = helper.getLevel();
        int rows = (typeCount + COLUMNS - 1) / COLUMNS;
        for (int x = -1; x <= COLUMNS * SPACING; x++) {
            for (int z = -1; z <= rows * SPACING; z++) {
                level.setBlock(
                        helper.absolutePos(new net.minecraft.core.BlockPos(x, 0, z)),
                        Blocks.STONE.defaultBlockState(), 3, 512);
            }
        }
    }

    @Override
    public MapCodec<? extends GameTestInstance> codec() {
        return CODEC;
    }

    @Override
    protected MutableComponent typeDescription() {
        return Component.literal("Alex's Mobs attribute completeness");
    }
}
