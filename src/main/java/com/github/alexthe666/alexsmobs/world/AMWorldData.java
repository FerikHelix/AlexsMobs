package com.github.alexthe666.alexsmobs.world;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.config.AMConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

public class AMWorldData extends SavedData {

    public static final Codec<AMWorldData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.optionalFieldOf("beached_cachalot_spawn_delay", 0).forGetter(data -> data.beachedCachalotSpawnDelay),
            Codec.INT.optionalFieldOf("beached_cachalot_spawn_chance", 0).forGetter(data -> data.beachedCachalotSpawnChance),
            UUIDUtil.CODEC.optionalFieldOf("beached_cachalot_id").forGetter(data -> Optional.ofNullable(data.beachedCachalotID)),
            ChunkPos.CODEC.optionalFieldOf("pupfish_chunk").forGetter(data -> Optional.ofNullable(data.pupfishChunk)),
            Codec.BOOL.optionalFieldOf("no_pupfish_chunk", false).forGetter(data -> data.noPupfishChunk)
    ).apply(i, AMWorldData::new));

    public static final SavedDataType<AMWorldData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(AlexsMobs.MODID, "world_data"), AMWorldData::new, CODEC);

    private ServerLevel level;
    private int tickCounter;
    private int beachedCachalotSpawnDelay;
    private int beachedCachalotSpawnChance;
    private UUID beachedCachalotID;
    private ChunkPos pupfishChunk;
    private int pupfishChunkTime = 0;
    private int pupfishSeedAddition = 0;
    private long startPupfishSearchTimestamp = -1;
    private boolean noPupfishChunk;
    private static final Map<Level, AMWorldData> dataMap = new HashMap<>();

    public AMWorldData() {
        super();
    }

    private AMWorldData(int beachedCachalotSpawnDelay, int beachedCachalotSpawnChance, Optional<UUID> beachedCachalotID, Optional<ChunkPos> pupfishChunk, boolean noPupfishChunk) {
        this.beachedCachalotSpawnDelay = beachedCachalotSpawnDelay;
        this.beachedCachalotSpawnChance = beachedCachalotSpawnChance;
        this.beachedCachalotID = beachedCachalotID.orElse(null);
        this.pupfishChunk = pupfishChunk.orElse(null);
        this.noPupfishChunk = noPupfishChunk;
    }

    public static AMWorldData get(Level world) {
        if (world instanceof ServerLevel) {
            ServerLevel overworld = world.getServer().getLevel(Level.OVERWORLD);
            AMWorldData fromMap = dataMap.get(overworld);
            if(fromMap == null){
                SavedDataStorage storage = overworld.getDataStorage();
                AMWorldData data = storage.computeIfAbsent(TYPE);
                if (data != null) {
                    data.level =  overworld;
                    data.setDirty();
                }
                dataMap.put(world, data);
                return data;
            }
            return fromMap;
        }
        return null;
    }

    public int getBeachedCachalotSpawnDelay() {
        return this.beachedCachalotSpawnDelay;
    }

    public void setBeachedCachalotSpawnDelay(int delay) {
        this.beachedCachalotSpawnDelay = delay;
    }

    public int getBeachedCachalotSpawnChance() {
        return this.beachedCachalotSpawnChance;
    }

    public void setBeachedCachalotSpawnChance(int chance) {
        this.beachedCachalotSpawnChance = chance;
    }

    public void setBeachedCachalotID(UUID id) {
        this.beachedCachalotID = id;
    }

    public void debug() {
    }

    public void tick() {
        ++this.tickCounter;
    }

    @Nullable
    public ChunkPos getPupfishChunk() {
        return pupfishChunk;
    }



    public boolean isInPupfishChunk(BlockPos pos) {
        if(pupfishChunk != null){
            return pos.getX() >= pupfishChunk.getMinBlockX() && pos.getX() <= pupfishChunk.getMaxBlockX() && pos.getZ() >= pupfishChunk.getMinBlockZ() && pos.getZ() <= pupfishChunk.getMaxBlockZ();
        }
        return false;
    }

    public void tickPupfish() {
        if(AMConfig.restrictPupfishSpawns && !noPupfishChunk){
            if(pupfishChunk == null && startPupfishSearchTimestamp == -1){
                startPupfishSearchTimestamp = System.currentTimeMillis();
            }
            if (pupfishChunk == null && pupfishChunkTime % 10 == 0) {
                long seconds = (System.currentTimeMillis() - startPupfishSearchTimestamp) / 1000L;
                if(seconds / 60 > 5) {
                    AlexsMobs.LOGGER.info("Giving up search for pupfish chunk after " + (seconds / 60) + " minutes. no pupfish will spawn in this world :( ");
                    noPupfishChunk = true;
                }else{
                    searchForPupfishChunk();
                }
            }
            pupfishChunkTime++;
        }
    }

    private void searchForPupfishChunk() {
        if (level != null && level.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator chunkGenerator) {
            Random random = new Random(level.getSeed() + pupfishSeedAddition);
            int randomXCoord = random.nextInt(AMConfig.pupfishChunkSpawnDistance * 2) - AMConfig.pupfishChunkSpawnDistance;
            int randomZCoord = random.nextInt(AMConfig.pupfishChunkSpawnDistance * 2) - AMConfig.pupfishChunkSpawnDistance;
            ChunkPos checkPos = new ChunkPos(randomXCoord >> 4, randomZCoord >> 4);
            BlockPos center = new BlockPos(checkPos.getMiddleBlockX(), chunkGenerator.getSeaLevel(), checkPos.getMiddleBlockZ());
            int maxWater = getWaterHeight(chunkGenerator, level.getChunkSource().randomState(), center.getX(), center.getZ(), level);
            if(maxWater > 31 && maxWater < 63){
                pupfishChunk = checkPos;
                AlexsMobs.LOGGER.info("Found Pupfish chunk at " + pupfishChunk.getMaxBlockX() + " ~ " + pupfishChunk.getMinBlockZ() + " after " + pupfishSeedAddition + " tries");
            }
        }
        pupfishSeedAddition++;
    }

    public int getWaterHeight(NoiseBasedChunkGenerator generator, RandomState rand, int x, int z, LevelHeightAccessor level) {
        // 26.4 removed iterateNoiseColumn; getBaseColumn exposes the same raw column.
        // Topmost non-air block (SOLID is represented by null entries in NoiseColumn).
        NoiseColumn column = generator.getBaseColumn(x, z, level, rand);
        for (int i = column.topIndexY(); i >= 0; i--) {
            BlockState state = column.getBlockForIndex(i);
            if (state == null || !state.isAir()) {
                return column.blockY(i);
            }
        }
        return level.getMinY();
    }
}
