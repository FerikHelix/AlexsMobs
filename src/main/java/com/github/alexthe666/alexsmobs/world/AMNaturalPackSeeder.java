package com.github.alexthe666.alexsmobs.world;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.config.AMConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.level.ChunkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// First-load natural pack seeding (fix-natural-spawn-density design D4).
// Vanilla chunk generation only seeds CREATURE packs, at a ~0.1
// probability per chunk (NaturalSpawner.spawnMobsForChunkGeneration), so
// freshly generated areas start nearly empty. On a chunk's first load we
// spend a small config budget on pack attempts drawn from the chunk's
// effective biome spawn settings, for every category, using the same
// placement and spawn-rule gates as vanilla generation. Disk-loaded
// chunks (isNewChunk == false) are never re-seeded.
@EventBusSubscriber(modid = AlexsMobs.MODID)
public class AMNaturalPackSeeder {

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (!event.isNewChunk() || !AMConfig.naturalPackSeedingEnabled || AMConfig.naturalPackSeedBudget <= 0) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level) || !level.getGameRules().get(GameRules.SPAWN_MOBS)) {
            return;
        }
        LevelChunk chunk = event.getChunk();
        ChunkPos chunkPos = chunk.getPos();
        RandomSource random = level.getRandom();
        int centerX = chunkPos.getMinBlockX() + 8;
        int centerZ = chunkPos.getMinBlockZ() + 8;
        BlockPos center = new BlockPos(centerX,
                level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, centerX, centerZ), centerZ);
        MobSpawnSettings settings = level.environmentAttributes()
                .getValue(EnvironmentAttributes.NATURAL_MOB_SPAWNS, center);
        List<MobCategory> categories = new ArrayList<>();
        for (MobCategory category : settings.definedCategories()) {
            if (!settings.getMobsToSpawn(category).isEmpty()) {
                categories.add(category);
            }
        }
        if (categories.isEmpty()) {
            return;
        }
        // Shuffle (Fisher-Yates with the level random) so a small budget
        // does not starve any category; attempts then rotate through it.
        for (int i = categories.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            MobCategory tmp = categories.get(i);
            categories.set(i, categories.get(j));
            categories.set(j, tmp);
        }
        for (int attempt = 0; attempt < AMConfig.naturalPackSeedBudget; attempt++) {
            MobCategory category = categories.get(attempt % categories.size());
            if (isCategoryAtChunkCap(level, category, chunkPos)) {
                continue;
            }
            Optional<MobSpawnSettings.SpawnerData> picked = settings.getMobsToSpawn(category).getRandom(random);
            if (picked.isEmpty()) {
                continue;
            }
            seedPack(level, chunkPos, random, picked.get());
        }
    }

    private static boolean isCategoryAtChunkCap(ServerLevel level, MobCategory category, ChunkPos chunkPos) {
        int max = category.getMaxInstancesPerChunk();
        if (max <= 0) {
            return false;
        }
        AABB box = new AABB(chunkPos.getMinBlockX(), level.getMinY(), chunkPos.getMinBlockZ(),
                chunkPos.getMaxBlockX() + 1, level.getMaxY(), chunkPos.getMaxBlockZ() + 1);
        long count = level.getEntitiesOfClass(Mob.class, box).stream()
                .filter(mob -> mob.getType().getCategory() == category)
                .count();
        return count >= max;
    }

    // Mirrors the pack loop in NaturalSpawner.spawnMobsForChunkGeneration,
    // with jitter clamped into the chunk instead of vanilla's re-roll walk.
    private static void seedPack(ServerLevel level, ChunkPos chunkPos, RandomSource random,
                                 MobSpawnSettings.SpawnerData spawnerData) {
        int xo = chunkPos.getMinBlockX();
        int zo = chunkPos.getMinBlockZ();
        int count = spawnerData.count().sample(random);
        SpawnGroupData groupSpawnData = null;
        int x = xo + random.nextInt(16);
        int z = zo + random.nextInt(16);
        for (int i = 0; i < count; i++) {
            boolean success = false;
            for (int attempts = 0; !success && attempts < 4; attempts++) {
                BlockPos pos = getTopNonCollidingPos(level, spawnerData.type(), x, z);
                if (spawnerData.type().canSummon() && SpawnPlacements.isSpawnPositionOk(spawnerData.type(), level, pos)) {
                    float width = spawnerData.type().getWidth();
                    double fx = Math.clamp(x, (double) xo + width, xo + 16.0 - width);
                    double fz = Math.clamp(z, (double) zo + width, zo + 16.0 - width);
                    if (level.noCollision(spawnerData.type().getSpawnAABB(fx, pos.getY(), fz))
                            && SpawnPlacements.checkSpawnRules(spawnerData.type(), level,
                                    EntitySpawnReason.CHUNK_GENERATION,
                                    BlockPos.containing(fx, pos.getY(), fz), random)) {
                        Entity entity;
                        try {
                            entity = spawnerData.type().create(level, EntitySpawnReason.NATURAL);
                        } catch (Exception e) {
                            AlexsMobs.LOGGER.warn("Failed to create mob", e);
                            entity = null;
                        }
                        if (entity instanceof Mob mob
                                && EventHooks.checkSpawnPosition(mob, level, EntitySpawnReason.CHUNK_GENERATION)) {
                            entity.snapTo(fx, pos.getY(), fz, random.nextFloat() * 360.0F, 0.0F);
                            groupSpawnData = mob.finalizeSpawn(level,
                                    level.getCurrentDifficultyAt(mob.blockPosition()),
                                    EntitySpawnReason.CHUNK_GENERATION, groupSpawnData);
                            level.addFreshEntityWithPassengers(mob);
                            success = true;
                        }
                    }
                }
                if (!success) {
                    x = Math.clamp(x + random.nextInt(5) - random.nextInt(5), xo, xo + 15);
                    z = Math.clamp(z + random.nextInt(5) - random.nextInt(5), zo, zo + 15);
                }
            }
        }
    }

    // Replica of NaturalSpawner's private helper: topmost non-colliding
    // spawn position for the type's heightmap/placement type.
    private static BlockPos getTopNonCollidingPos(LevelReader level, net.minecraft.world.entity.EntityType<?> type, int x, int z) {
        int levelHeight = level.getHeight(SpawnPlacements.getHeightmapType(type), x, z);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, levelHeight, z);
        if (level.dimensionType().hasCeiling()) {
            do {
                pos.move(Direction.DOWN);
            } while (!level.getBlockState(pos).isAir());
            do {
                pos.move(Direction.DOWN);
            } while (level.getBlockState(pos).isAir() && pos.getY() > level.getMinY());
        }
        return SpawnPlacements.getPlacementType(type).adjustSpawnPosition(level, pos.immutable());
    }
}
