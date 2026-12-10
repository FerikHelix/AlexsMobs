package com.github.alexthe666.alexsmobs;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.Registry;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.gui.screens.MenuScreens;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.Holder;
import net.neoforged.neoforge.registries.DeferredHolder;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.block.AMBlockRegistry;
import com.github.alexthe666.alexsmobs.client.ClientLayerRegistry;
import com.github.alexthe666.alexsmobs.client.event.ClientEvents;
import com.github.alexthe666.alexsmobs.client.gui.GUIAnimalDictionary;
import com.github.alexthe666.alexsmobs.client.gui.GUITransmutationTable;
import com.github.alexthe666.alexsmobs.client.particle.*;
import com.github.alexthe666.alexsmobs.client.render.*;
import com.github.alexthe666.alexsmobs.client.render.item.CustomArmorRenderProperties;
import com.github.alexthe666.alexsmobs.client.render.tile.RenderCapsid;
import com.github.alexthe666.alexsmobs.client.render.tile.RenderEndPirateAnchor;
import com.github.alexthe666.alexsmobs.client.render.tile.RenderEndPirateAnchorWinch;
import com.github.alexthe666.alexsmobs.client.render.tile.RenderEndPirateDoor;
import com.github.alexthe666.alexsmobs.client.render.tile.RenderEndPirateFlag;
import com.github.alexthe666.alexsmobs.client.render.tile.RenderEndPirateShipWheel;
import com.github.alexthe666.alexsmobs.client.render.tile.RenderTransmutationTable;
import com.github.alexthe666.alexsmobs.client.render.tile.RenderVoidWormBeak;
import com.github.alexthe666.alexsmobs.client.sound.SoundBearMusicBox;
import com.github.alexthe666.alexsmobs.client.sound.SoundLaCucaracha;
import com.github.alexthe666.alexsmobs.client.sound.SoundWormBoss;
import com.github.alexthe666.alexsmobs.entity.*;
import com.github.alexthe666.alexsmobs.entity.util.RainbowUtil;
import com.github.alexthe666.alexsmobs.inventory.AMMenuRegistry;
import com.github.alexthe666.alexsmobs.item.*;
import com.github.alexthe666.alexsmobs.tileentity.AMTileEntityRegistry;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

@OnlyIn(Dist.CLIENT)
public class ClientProxy extends CommonProxy {

    public static final Int2ObjectMap<SoundBearMusicBox> BEAR_MUSIC_BOX_SOUND_MAP = new Int2ObjectOpenHashMap<>();
    public static final Int2ObjectMap<SoundLaCucaracha> COCKROACH_SOUND_MAP = new Int2ObjectOpenHashMap<>();
    public static final Int2ObjectMap<SoundWormBoss> WORMBOSS_SOUND_MAP = new Int2ObjectOpenHashMap<>();
    public static final List<UUID> currentUnrenderedEntities = new ArrayList<>();
    public static int voidPortalCreationTime = 0;
    public CameraType prevPOV = CameraType.FIRST_PERSON;
    public boolean initializedRainbowBuffers = false;
    private int pupfishChunkX = 0;
    private int pupfishChunkZ = 0;
    private int singingBlueJayId = -1;
    private final ItemStack[] transmuteStacks = new ItemStack[3];

    // NeoForge 26.4.0.4-beta removed DeferredClientRegister. Plain
    // DeferredRegister against the vanilla client registry keys is the
    // replacement: entries register during the RegisterEvent phase, while
    // ClientRegistryManager has the client registries temporarily unfrozen.
    public static final DeferredRegister<EntityRendererProvider<?>> ENTITY_RENDERERS =
            DeferredRegister.create(ClientRegistries.ENTITY_RENDERER, AlexsMobs.MODID);
    public static final DeferredRegister<BlockEntityRendererProvider<?, ?>> BLOCK_ENTITY_RENDERERS =
            DeferredRegister.create(ClientRegistries.BLOCK_ENTITY_RENDERER, AlexsMobs.MODID);
    public static final DeferredRegister<MenuScreens.ScreenConstructor<?, ?>> MENU_SCREENS =
            DeferredRegister.create(ClientRegistries.MENU_SCREEN, AlexsMobs.MODID);
    public static final DeferredRegister<ParticleProvider<?>> PARTICLE_PROVIDERS =
            DeferredRegister.create(ClientRegistries.PARTICLE_PROVIDER, AlexsMobs.MODID);
    public static final DeferredRegister<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> SPECIAL_MODEL_RENDERERS =
            DeferredRegister.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, AlexsMobs.MODID);
    public static final DeferredRegister<MapCodec<? extends ItemModel.Unbaked>> ITEM_MODELS =
            DeferredRegister.create(ClientRegistries.ITEM_MODEL_TYPE, AlexsMobs.MODID);

    public void init() {
        IEventBus bus = net.neoforged.fml.ModLoadingContext.get().getActiveContainer().getEventBus();
        this.registerClientRenderers();
        this.registerParticleProviders();
        MENU_SCREENS.register(AMMenuRegistry.TRANSMUTATION_TABLE.key().identifier().getPath(),
                () -> (MenuScreens.ScreenConstructor<com.github.alexthe666.alexsmobs.inventory.MenuTransmutationTable, GUITransmutationTable>) GUITransmutationTable::new);
        SPECIAL_MODEL_RENDERERS.register("am_itemstack", () -> AMItemstackRenderer.Unbaked.MAP_CODEC);
        ITEM_MODELS.register("am_itemstack_model", () -> com.github.alexthe666.alexsmobs.client.render.item.AMItemModel.Unbaked.MAP_CODEC);
        ENTITY_RENDERERS.register(bus);
        BLOCK_ENTITY_RENDERERS.register(bus);
        MENU_SCREENS.register(bus);
        PARTICLE_PROVIDERS.register(bus);
        SPECIAL_MODEL_RENDERERS.register(bus);
        ITEM_MODELS.register(bus);
        bus.addListener(ClientLayerRegistry::onAddLayers);
        bus.addListener(ClientProxy::registerClientExtensions);
    }

    private static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        CustomArmorRenderProperties armorProperties = new CustomArmorRenderProperties();
        event.registerItem(armorProperties,
                AMItemRegistry.TARANTULA_HAWK_ELYTRA,
                AMItemRegistry.ROADDRUNNER_BOOTS,
                AMItemRegistry.MOOSE_HEADGEAR,
                AMItemRegistry.FRONTIER_CAP,
                AMItemRegistry.FEDORA,
                AMItemRegistry.SPIKED_TURTLE_SHELL,
                AMItemRegistry.SOMBRERO,
                AMItemRegistry.FROSTSTALKER_HELMET,
                AMItemRegistry.ROCKY_CHESTPLATE,
                AMItemRegistry.FLYING_FISH_BOOTS,
                AMItemRegistry.NOVELTY_HAT,
                AMItemRegistry.UNSETTLING_KIMONO);
    }

    private void registerParticleProviders() {
        spriteParticle(AMParticleRegistry.GUSTER_SAND_SPIN, ParticleGusterSandSpin.Factory::new);
        spriteParticle(AMParticleRegistry.GUSTER_SAND_SHOT, ParticleGusterSandShot.Factory::new);
        spriteParticle(AMParticleRegistry.GUSTER_SAND_SPIN_RED, ParticleGusterSandSpin.FactoryRed::new);
        spriteParticle(AMParticleRegistry.GUSTER_SAND_SHOT_RED, ParticleGusterSandShot.FactoryRed::new);
        spriteParticle(AMParticleRegistry.GUSTER_SAND_SPIN_SOUL, ParticleGusterSandSpin.FactorySoul::new);
        spriteParticle(AMParticleRegistry.GUSTER_SAND_SHOT_SOUL, ParticleGusterSandShot.FactorySoul::new);
        spriteParticle(AMParticleRegistry.HEMOLYMPH, ParticleHemolymph.Factory::new);
        spriteParticle(AMParticleRegistry.PLATYPUS_SENSE, ParticlePlatypus.Factory::new);
        spriteParticle(AMParticleRegistry.WHALE_SPLASH, ParticleWhaleSplash.Factory::new);
        spriteParticle(AMParticleRegistry.DNA, ParticleDna.Factory::new);
        spriteParticle(AMParticleRegistry.SHOCKED, ParticleSimpleHeart.Factory::new);
        spriteParticle(AMParticleRegistry.WORM_PORTAL, ParticleWormPortal.Factory::new);
        spriteParticle(AMParticleRegistry.INVERT_DIG, ParticleInvertDig.Factory::new);
        spriteParticle(AMParticleRegistry.TEETH_GLINT, ParticleTeethGlint.Factory::new);
        spriteParticle(AMParticleRegistry.SMELLY, ParticleSmelly.Factory::new);
        spriteParticle(AMParticleRegistry.BUNFUNGUS_TRANSFORMATION, ParticleBunfungusTransformation.Factory::new);
        spriteParticle(AMParticleRegistry.FUNGUS_BUBBLE, ParticleFungusBubble.Factory::new);
        spriteParticle(AMParticleRegistry.SUNBIRD_FEATHER, ParticleSunbirdFeather.Factory::new);
        spriteParticle(AMParticleRegistry.BIRD_SONG, ParticleBirdSong.Factory::new);
        spriteParticle(AMParticleRegistry.BEAR_FREDDY, ParticleBearFreddy.Factory::new);
        spriteParticle(AMParticleRegistry.STATIC_SPARK, ParticleStaticSpark.Factory::new);
        spriteParticle(AMParticleRegistry.SKULK_BOOM, ParticleSkulkBoom.Factory::new);
    }

    private static <T extends ParticleOptions> void spriteParticle(
            DeferredHolder<ParticleType<?>, ? extends ParticleType<T>> holder,
            ParticleResources.SpriteParticleRegistration<T> registration) {
        PARTICLE_PROVIDERS.register(holder.key().identifier().getPath(),
                () -> ParticleResources.instantiateSpriteParticleRegistration(holder.value(), registration));
    }

    public void clientInit() {
        NeoForge.EVENT_BUS.register(new ClientEvents());
        initializedRainbowBuffers = true;
    }

    private void registerClientRenderers() {
        registerRenderer(AMEntityRegistry.GRIZZLY_BEAR, RenderGrizzlyBear::new);
        registerRenderer(AMEntityRegistry.ROADRUNNER, RenderRoadrunner::new);
        registerRenderer(AMEntityRegistry.BONE_SERPENT, RenderBoneSerpent::new);
        registerRenderer(AMEntityRegistry.BONE_SERPENT_PART, RenderBoneSerpentPart::new);
        registerRenderer(AMEntityRegistry.GAZELLE, RenderGazelle::new);
        registerRenderer(AMEntityRegistry.CROCODILE, RenderCrocodile::new);
        registerRenderer(AMEntityRegistry.FLY, RenderFly::new);
        registerRenderer(AMEntityRegistry.HUMMINGBIRD, RenderHummingbird::new);
        registerRenderer(AMEntityRegistry.ORCA, RenderOrca::new);
        registerRenderer(AMEntityRegistry.SUNBIRD, RenderSunbird::new);
        registerRenderer(AMEntityRegistry.GORILLA, RenderGorilla::new);
        registerRenderer(AMEntityRegistry.CRIMSON_MOSQUITO, RenderCrimsonMosquito::new);
        registerRenderer(AMEntityRegistry.MOSQUITO_SPIT, RenderMosquitoSpit::new);
        registerRenderer(AMEntityRegistry.RATTLESNAKE, RenderRattlesnake::new);
        registerRenderer(AMEntityRegistry.ENDERGRADE, RenderEndergrade::new);
        registerRenderer(AMEntityRegistry.HAMMERHEAD_SHARK, RenderHammerheadShark::new);
        registerRenderer(AMEntityRegistry.SHARK_TOOTH_ARROW, RenderSharkToothArrow::new);
        registerRenderer(AMEntityRegistry.LOBSTER, RenderLobster::new);
        registerRenderer(AMEntityRegistry.KOMODO_DRAGON, RenderKomodoDragon::new);
        registerRenderer(AMEntityRegistry.CAPUCHIN_MONKEY, RenderCapuchinMonkey::new);
        registerRenderer(AMEntityRegistry.TOSSED_ITEM, RenderTossedItem::new);
        registerRenderer(AMEntityRegistry.CENTIPEDE_HEAD, RenderCentipedeHead::new);
        registerRenderer(AMEntityRegistry.CENTIPEDE_BODY, RenderCentipedeBody::new);
        registerRenderer(AMEntityRegistry.CENTIPEDE_TAIL, RenderCentipedeTail::new);
        registerRenderer(AMEntityRegistry.WARPED_TOAD, RenderWarpedToad::new);
        registerRenderer(AMEntityRegistry.MOOSE, RenderMoose::new);
        registerRenderer(AMEntityRegistry.MIMICUBE, RenderMimicube::new);
        registerRenderer(AMEntityRegistry.RACCOON, RenderRaccoon::new);
        registerRenderer(AMEntityRegistry.BLOBFISH, RenderBlobfish::new);
        registerRenderer(AMEntityRegistry.SEAL, RenderSeal::new);
        registerRenderer(AMEntityRegistry.COCKROACH, RenderCockroach::new);
        registerRenderer(AMEntityRegistry.COCKROACH_EGG, render -> new ThrownItemRenderer<>(render, 0.75F, true));
        registerRenderer(AMEntityRegistry.SHOEBILL, RenderShoebill::new);
        registerRenderer(AMEntityRegistry.ELEPHANT, RenderElephant::new);
        registerRenderer(AMEntityRegistry.SOUL_VULTURE, RenderSoulVulture::new);
        registerRenderer(AMEntityRegistry.SNOW_LEOPARD, RenderSnowLeopard::new);
        registerRenderer(AMEntityRegistry.SPECTRE, RenderSpectre::new);
        registerRenderer(AMEntityRegistry.CROW, RenderCrow::new);
        registerRenderer(AMEntityRegistry.ALLIGATOR_SNAPPING_TURTLE, RenderAlligatorSnappingTurtle::new);
        registerRenderer(AMEntityRegistry.MUNGUS, RenderMungus::new);
        registerRenderer(AMEntityRegistry.MANTIS_SHRIMP, RenderMantisShrimp::new);
        registerRenderer(AMEntityRegistry.GUSTER, RenderGuster::new);
        registerRenderer(AMEntityRegistry.SAND_SHOT, RenderSandShot::new);
        registerRenderer(AMEntityRegistry.GUST, RenderGust::new);
        registerRenderer(AMEntityRegistry.WARPED_MOSCO, RenderWarpedMosco::new);
        registerRenderer(AMEntityRegistry.HEMOLYMPH, RenderHemolymph::new);
        registerRenderer(AMEntityRegistry.STRADDLER, RenderStraddler::new);
        registerRenderer(AMEntityRegistry.STRADPOLE, RenderStradpole::new);
        registerRenderer(AMEntityRegistry.STRADDLEBOARD, RenderStraddleboard::new);
        registerRenderer(AMEntityRegistry.EMU, RenderEmu::new);
        registerRenderer(AMEntityRegistry.EMU_EGG, render -> new ThrownItemRenderer<>(render, 0.75F, true));
        registerRenderer(AMEntityRegistry.PLATYPUS, RenderPlatypus::new);
        registerRenderer(AMEntityRegistry.DROPBEAR, RenderDropBear::new);
        registerRenderer(AMEntityRegistry.TASMANIAN_DEVIL, RenderTasmanianDevil::new);
        registerRenderer(AMEntityRegistry.KANGAROO, RenderKangaroo::new);
        registerRenderer(AMEntityRegistry.CACHALOT_WHALE, RenderCachalotWhale::new);
        registerRenderer(AMEntityRegistry.CACHALOT_ECHO, RenderCachalotEcho::new);
        registerRenderer(AMEntityRegistry.LEAFCUTTER_ANT, RenderLeafcutterAnt::new);
        registerRenderer(AMEntityRegistry.ENDERIOPHAGE, RenderEnderiophage::new);
        registerRenderer(AMEntityRegistry.ENDERIOPHAGE_ROCKET,
                render -> new ThrownItemRenderer<>(render, 0.75F, true));
        registerRenderer(AMEntityRegistry.BALD_EAGLE, RenderBaldEagle::new);
        registerRenderer(AMEntityRegistry.TIGER, RenderTiger::new);
        registerRenderer(AMEntityRegistry.TARANTULA_HAWK, RenderTarantulaHawk::new);
        registerRenderer(AMEntityRegistry.VOID_WORM, RenderVoidWormHead::new);
        registerRenderer(AMEntityRegistry.VOID_WORM_PART, RenderVoidWormBody::new);
        registerRenderer(AMEntityRegistry.VOID_WORM_SHOT, RenderVoidWormShot::new);
        registerRenderer(AMEntityRegistry.VOID_PORTAL, RenderVoidPortal::new);
        registerRenderer(AMEntityRegistry.FRILLED_SHARK, RenderFrilledShark::new);
        registerRenderer(AMEntityRegistry.MIMIC_OCTOPUS, RenderMimicOctopus::new);
        registerRenderer(AMEntityRegistry.SEAGULL, RenderSeagull::new);
        registerRenderer(AMEntityRegistry.FROSTSTALKER, RenderFroststalker::new);
        registerRenderer(AMEntityRegistry.ICE_SHARD, RenderIceShard::new);
        registerRenderer(AMEntityRegistry.TUSKLIN, RenderTusklin::new);
        registerRenderer(AMEntityRegistry.LAVIATHAN, RenderLaviathan::new);
        registerRenderer(AMEntityRegistry.COSMAW, RenderCosmaw::new);
        registerRenderer(AMEntityRegistry.TOUCAN, RenderToucan::new);
        registerRenderer(AMEntityRegistry.MANED_WOLF, RenderManedWolf::new);
        registerRenderer(AMEntityRegistry.ANACONDA, RenderAnaconda::new);
        registerRenderer(AMEntityRegistry.ANACONDA_PART, RenderAnacondaPart::new);
        registerRenderer(AMEntityRegistry.VINE_LASSO, RenderVineLasso::new);
        registerRenderer(AMEntityRegistry.ANTEATER, RenderAnteater::new);
        registerRenderer(AMEntityRegistry.ROCKY_ROLLER, RenderRockyRoller::new);
        registerRenderer(AMEntityRegistry.FLUTTER, RenderFlutter::new);
        registerRenderer(AMEntityRegistry.POLLEN_BALL, RenderPollenBall::new);
        registerRenderer(AMEntityRegistry.GELADA_MONKEY, RenderGeladaMonkey::new);
        registerRenderer(AMEntityRegistry.JERBOA, RenderJerboa::new);
        registerRenderer(AMEntityRegistry.TERRAPIN, RenderTerrapin::new);
        registerRenderer(AMEntityRegistry.COMB_JELLY, RenderCombJelly::new);
        registerRenderer(AMEntityRegistry.COSMIC_COD, RenderCosmicCod::new);
        registerRenderer(AMEntityRegistry.BUNFUNGUS, RenderBunfungus::new);
        registerRenderer(AMEntityRegistry.BISON, RenderBison::new);
        registerRenderer(AMEntityRegistry.GIANT_SQUID, RenderGiantSquid::new);
        registerRenderer(AMEntityRegistry.SQUID_GRAPPLE, RenderSquidGrapple::new);
        registerRenderer(AMEntityRegistry.SEA_BEAR, RenderSeaBear::new);
        registerRenderer(AMEntityRegistry.DEVILS_HOLE_PUPFISH, RenderDevilsHolePupfish::new);
        registerRenderer(AMEntityRegistry.CATFISH, RenderCatfish::new);
        registerRenderer(AMEntityRegistry.FLYING_FISH, RenderFlyingFish::new);
        registerRenderer(AMEntityRegistry.SKELEWAG, RenderSkelewag::new);
        registerRenderer(AMEntityRegistry.RAIN_FROG, RenderRainFrog::new);
        registerRenderer(AMEntityRegistry.POTOO, RenderPotoo::new);
        registerRenderer(AMEntityRegistry.MUDSKIPPER, RenderMudskipper::new);
        registerRenderer(AMEntityRegistry.MUD_BALL, RenderMudBall::new);
        registerRenderer(AMEntityRegistry.RHINOCEROS, RenderRhinoceros::new);
        registerRenderer(AMEntityRegistry.SUGAR_GLIDER, RenderSugarGlider::new);
        registerRenderer(AMEntityRegistry.FARSEER, RenderFarseer::new);
        registerRenderer(AMEntityRegistry.SKREECHER, RenderSkreecher::new);
        registerRenderer(AMEntityRegistry.UNDERMINER, RenderUnderminer::new);
        registerRenderer(AMEntityRegistry.MURMUR, RenderMurmurBody::new);
        registerRenderer(AMEntityRegistry.MURMUR_HEAD, RenderMurmurHead::new);
        registerRenderer(AMEntityRegistry.TENDON_SEGMENT, RenderTendonSegment::new);
        registerRenderer(AMEntityRegistry.SKUNK, RenderSkunk::new);
        registerRenderer(AMEntityRegistry.FART, RenderFart::new);
        registerRenderer(AMEntityRegistry.BANANA_SLUG, RenderBananaSlug::new);
        registerRenderer(AMEntityRegistry.BLUE_JAY, RenderBlueJay::new);
        registerRenderer(AMEntityRegistry.CAIMAN, RenderCaiman::new);
        registerRenderer(AMEntityRegistry.TRIOPS, RenderTriops::new);
        BlockregisterRenderer(AMTileEntityRegistry.CAPSID, RenderCapsid::new);
        BlockregisterRenderer(AMTileEntityRegistry.VOID_WORM_BEAK, RenderVoidWormBeak::new);
        BlockregisterRenderer(AMTileEntityRegistry.TRANSMUTATION_TABLE, RenderTransmutationTable::new);
        BlockregisterRenderer(AMTileEntityRegistry.END_PIRATE_DOOR, RenderEndPirateDoor::new);
        BlockregisterRenderer(AMTileEntityRegistry.END_PIRATE_ANCHOR, RenderEndPirateAnchor::new);
        BlockregisterRenderer(AMTileEntityRegistry.END_PIRATE_ANCHOR_WINCH, RenderEndPirateAnchorWinch::new);
        BlockregisterRenderer(AMTileEntityRegistry.END_PIRATE_SHIP_WHEEL, RenderEndPirateShipWheel::new);
        BlockregisterRenderer(AMTileEntityRegistry.END_PIRATE_FLAG, RenderEndPirateFlag::new);
    }

    private static void onBakingCompleted(final ModelEvent.ModifyBakingResult e) {
    }

    public void openBookGUI(ItemStack itemStackIn) {
        Minecraft.getInstance().gui.setScreen(new GUIAnimalDictionary(itemStackIn));
    }

    public void openBookGUI(ItemStack itemStackIn, String page) {
        Minecraft.getInstance().gui.setScreen(new GUIAnimalDictionary(itemStackIn, page));
    }

    public Player getClientSidePlayer() {
        return Minecraft.getInstance().player;
    }

    @OnlyIn(Dist.CLIENT)
    public Object getArmorModel(int armorId, LivingEntity entity) {
        switch (armorId) {
            /*
             * case 0:
             * return ROADRUNNER_BOOTS_MODEL;
             * case 1:
             * return MOOSE_HEADGEAR_MODEL;
             * case 2:
             * return FRONTIER_CAP_MODEL.withAnimations(entity);
             * case 3:
             * return SOMBRERO_MODEL;
             * case 4:
             * return SPIKED_TURTLE_SHELL_MODEL;
             * case 5:
             * return FEDORA_MODEL;
             * case 6:
             * return ELYTRA_MODEL.withAnimations(entity);
             *
             */
            default:
                return null;
        }
    }

    @OnlyIn(Dist.CLIENT)
    public void onEntityStatus(Entity entity, byte updateKind) {
        if (updateKind == 67) {
            if (entity instanceof EntityCockroach && entity.isAlive()) {
                SoundLaCucaracha sound;
                if (COCKROACH_SOUND_MAP.get(entity.getId()) == null) {
                    sound = new SoundLaCucaracha((EntityCockroach) entity);
                    COCKROACH_SOUND_MAP.put(entity.getId(), sound);
                } else {
                    sound = COCKROACH_SOUND_MAP.get(entity.getId());
                }
                if (!Minecraft.getInstance().getSoundManager().isActive(sound) && sound.canPlaySound()
                        && sound.isOnlyCockroach()) {
                    Minecraft.getInstance().getSoundManager().play(sound);
                }
            } else if (entity instanceof EntityVoidWorm && entity.isAlive()) {
                final float f2 = Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.MUSIC);
                if (f2 <= 0) {
                    WORMBOSS_SOUND_MAP.clear();
                } else {
                    SoundWormBoss sound;
                    if (WORMBOSS_SOUND_MAP.get(entity.getId()) == null) {
                        sound = new SoundWormBoss((EntityVoidWorm) entity);
                        WORMBOSS_SOUND_MAP.put(entity.getId(), sound);
                    } else {
                        sound = WORMBOSS_SOUND_MAP.get(entity.getId());
                    }
                    if (!Minecraft.getInstance().getSoundManager().isActive(sound) && sound.isNearest()) {
                        Minecraft.getInstance().getSoundManager().play(sound);
                    }
                }
            } else if (entity instanceof EntityGrizzlyBear && entity.isAlive()) {
                SoundBearMusicBox sound;
                if (BEAR_MUSIC_BOX_SOUND_MAP.get(entity.getId()) == null) {
                    sound = new SoundBearMusicBox((EntityGrizzlyBear) entity);
                    BEAR_MUSIC_BOX_SOUND_MAP.put(entity.getId(), sound);
                } else {
                    sound = BEAR_MUSIC_BOX_SOUND_MAP.get(entity.getId());
                }
                if (!Minecraft.getInstance().getSoundManager().isActive(sound) && sound.canPlaySound()
                        && sound.isOnlyMusicBox()) {
                    Minecraft.getInstance().getSoundManager().play(sound);
                }
            } else if (entity instanceof EntityBlueJay && entity.isAlive()) {
                singingBlueJayId = entity.getId();
            }
        }
        if (entity instanceof EntityBlueJay && entity.isAlive() && updateKind == 68) {
            singingBlueJayId = -1;
        }
    }

    public void updateBiomeVisuals(int x, int z) {
        // 26.4 LevelRenderer has no setBlocksDirty; biome visual refresh is tracked as debt.
    }

    public static void setupParticles() {
        AlexsMobs.LOGGER.debug("Registered particle factories");
    }

    public void setRenderViewEntity(Entity entity) {
        prevPOV = Minecraft.getInstance().options.getCameraType();
        Minecraft.getInstance().setCameraEntity(entity);
        Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK);
    }

    public void resetRenderViewEntity() {
        Minecraft.getInstance().setCameraEntity(Minecraft.getInstance().player);
    }

    public int getPreviousPOV() {
        return prevPOV.ordinal();
    }

    public boolean isFarFromCamera(double x, double y, double z) {
        Minecraft lvt_1_1_ = Minecraft.getInstance();
        return lvt_1_1_.gameRenderer.mainCamera().position().distanceToSqr(x, y, z) >= 256.0D;
    }

    public void resetVoidPortalCreation(Player player) {

    }

    // Empty method - kept for potential future use
    @OnlyIn(Dist.CLIENT)
    public void onRegisterEntityRenders(EntityRenderersEvent.RegisterLayerDefinitions event) {
    }

    @Override
    public Object getArmorRenderProperties() {
        return new CustomArmorRenderProperties();
    }

    public void spawnSpecialParticle(int type) {
        if (type == 0) {
            Minecraft.getInstance().level.addParticle(AMParticleRegistry.BEAR_FREDDY.get(),
                    Minecraft.getInstance().player.getX(), Minecraft.getInstance().player.getY(),
                    Minecraft.getInstance().player.getZ(), 0, 0, 0);
        }
    }

    public void processVisualFlag(Entity entity, int flag) {
        if (entity == Minecraft.getInstance().player && flag == 87) {
            ClientEvents.renderStaticScreenFor = 60;
        }
    }

    public void setPupfishChunkForItem(int chunkX, int chunkZ) {
        this.pupfishChunkX = chunkX;
        this.pupfishChunkZ = chunkZ;
    }

    public void setDisplayTransmuteResult(int slot, ItemStack stack) {
        transmuteStacks[Math.clamp(slot, 0, 2)] = stack;
    }

    public ItemStack getDisplayTransmuteResult(int slot) {
        ItemStack stack = transmuteStacks[Math.clamp(slot, 0, 2)];
        return stack == null ? ItemStack.EMPTY : stack;
    }

    public int getSingingBlueJayId() {
        return singingBlueJayId;
    }


    // Holder-based: init() runs during mod construction, before registries
    // bind, so .get() here would throw "unbound value". The holder key is
    // known before binding; the supplier defers provider creation to the
    // RegisterEvent phase.
    private static void registerRenderer(DeferredHolder<?, ?> holder,
            net.minecraft.client.renderer.entity.EntityRendererProvider provider) {
        ENTITY_RENDERERS.register(holder.key().identifier().getPath(), () -> provider);
    }

    private static void BlockregisterRenderer(DeferredHolder<?, ?> holder,
            net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider provider) {
        BLOCK_ENTITY_RENDERERS.register(holder.key().identifier().getPath(), () -> provider);
    }
}
