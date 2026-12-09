package com.github.alexthe666.alexsmobs;

import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.github.alexthe666.alexsmobs.block.AMBlockRegistry;
import com.github.alexthe666.alexsmobs.client.ClientLayerRegistry;
import com.github.alexthe666.alexsmobs.client.event.ClientEvents;
import com.github.alexthe666.alexsmobs.client.gui.GUIAnimalDictionary;
import com.github.alexthe666.alexsmobs.client.gui.GUITransmutationTable;
import com.github.alexthe666.alexsmobs.client.particle.*;
import com.github.alexthe666.alexsmobs.client.render.*;
import com.github.alexthe666.alexsmobs.client.render.item.AMItemRenderProperties;
import com.github.alexthe666.alexsmobs.client.render.item.CustomArmorRenderProperties;
import com.github.alexthe666.alexsmobs.client.render.item.GhostlyPickaxeBakedModel;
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
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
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
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderBuffersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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

    @OnlyIn(Dist.CLIENT)
    public static void onItemColors(RegisterColorHandlersEvent.Item event) {

        AlexsMobs.LOGGER.info("loaded in item colorizer");
        if (AMItemRegistry.STRADDLEBOARD.isBound()) {
            event.register((stack, colorIn) -> colorIn < 1 ? -1 : ((ItemStraddleboard) stack.getItem()).getColor(stack),
                    AMItemRegistry.STRADDLEBOARD.get());
        } else {
            AlexsMobs.LOGGER.warn("Could not add straddleboard item to colorizer...");
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static void onBlockColors(RegisterColorHandlersEvent.Block event) {
        AlexsMobs.LOGGER.info("loaded in block colorizer");
        event.register((state, tintGetter, pos, tint) -> {
            return tintGetter != null && pos != null ? RainbowUtil.calculateGlassColor(pos) : -1;
        }, AMBlockRegistry.RAINBOW_GLASS.get());
    }

    @OnlyIn(Dist.CLIENT)
    public static void onRegisterMenuScreens(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) {
        event.register(AMMenuRegistry.TRANSMUTATION_TABLE.get(), GUITransmutationTable::new);
    }

    public void init() {
        IEventBus bus = net.neoforged.fml.ModLoadingContext.get().getActiveContainer().getEventBus();
        bus.addListener(ClientProxy::onBakingCompleted);
        bus.addListener(ClientProxy::onItemColors);
        bus.addListener(ClientProxy::onBlockColors);
        bus.addListener(ClientLayerRegistry::onAddLayers);
        bus.addListener(ClientProxy::setupParticles);
        bus.addListener(ClientProxy::onRegisterMenuScreens);
        bus.addListener(ClientProxy::onRegisterRenderBuffers);
    }

    public void clientInit() {
        NeoForge.EVENT_BUS.register(new ClientEvents());
        // Set lava to translucent render layer for lava vision effect
        ItemBlockRenderTypes.setRenderLayer(Fluids.LAVA, RenderTypes.translucentMovingBlock());
        ItemBlockRenderTypes.setRenderLayer(Fluids.LAVA, RenderTypes.translucentMovingBlock());
        initializedRainbowBuffers = true;
        ItemRenderer itemRendererIn = Minecraft.getInstance().getItemRenderer();
        registerRenderer(AMEntityRegistry.GRIZZLY_BEAR.get(), RenderGrizzlyBear::new);
        registerRenderer(AMEntityRegistry.ROADRUNNER.get(), RenderRoadrunner::new);
        registerRenderer(AMEntityRegistry.BONE_SERPENT.get(), RenderBoneSerpent::new);
        registerRenderer(AMEntityRegistry.BONE_SERPENT_PART.get(), RenderBoneSerpentPart::new);
        registerRenderer(AMEntityRegistry.GAZELLE.get(), RenderGazelle::new);
        registerRenderer(AMEntityRegistry.CROCODILE.get(), RenderCrocodile::new);
        registerRenderer(AMEntityRegistry.FLY.get(), RenderFly::new);
        registerRenderer(AMEntityRegistry.HUMMINGBIRD.get(), RenderHummingbird::new);
        registerRenderer(AMEntityRegistry.ORCA.get(), RenderOrca::new);
        registerRenderer(AMEntityRegistry.SUNBIRD.get(), RenderSunbird::new);
        registerRenderer(AMEntityRegistry.GORILLA.get(), RenderGorilla::new);
        registerRenderer(AMEntityRegistry.CRIMSON_MOSQUITO.get(), RenderCrimsonMosquito::new);
        registerRenderer(AMEntityRegistry.MOSQUITO_SPIT.get(), RenderMosquitoSpit::new);
        registerRenderer(AMEntityRegistry.RATTLESNAKE.get(), RenderRattlesnake::new);
        registerRenderer(AMEntityRegistry.ENDERGRADE.get(), RenderEndergrade::new);
        registerRenderer(AMEntityRegistry.HAMMERHEAD_SHARK.get(), RenderHammerheadShark::new);
        registerRenderer(AMEntityRegistry.SHARK_TOOTH_ARROW.get(), RenderSharkToothArrow::new);
        registerRenderer(AMEntityRegistry.LOBSTER.get(), RenderLobster::new);
        registerRenderer(AMEntityRegistry.KOMODO_DRAGON.get(), RenderKomodoDragon::new);
        registerRenderer(AMEntityRegistry.CAPUCHIN_MONKEY.get(), RenderCapuchinMonkey::new);
        registerRenderer(AMEntityRegistry.TOSSED_ITEM.get(), RenderTossedItem::new);
        registerRenderer(AMEntityRegistry.CENTIPEDE_HEAD.get(), RenderCentipedeHead::new);
        registerRenderer(AMEntityRegistry.CENTIPEDE_BODY.get(), RenderCentipedeBody::new);
        registerRenderer(AMEntityRegistry.CENTIPEDE_TAIL.get(), RenderCentipedeTail::new);
        registerRenderer(AMEntityRegistry.WARPED_TOAD.get(), RenderWarpedToad::new);
        registerRenderer(AMEntityRegistry.MOOSE.get(), RenderMoose::new);
        registerRenderer(AMEntityRegistry.MIMICUBE.get(), RenderMimicube::new);
        registerRenderer(AMEntityRegistry.RACCOON.get(), RenderRaccoon::new);
        registerRenderer(AMEntityRegistry.BLOBFISH.get(), RenderBlobfish::new);
        registerRenderer(AMEntityRegistry.SEAL.get(), RenderSeal::new);
        registerRenderer(AMEntityRegistry.COCKROACH.get(), RenderCockroach::new);
        registerRenderer(AMEntityRegistry.COCKROACH_EGG.get(), (render) -> {
            return new ThrownItemRenderer<>(render, 0.75F, true);
        });
        registerRenderer(AMEntityRegistry.SHOEBILL.get(), RenderShoebill::new);
        registerRenderer(AMEntityRegistry.ELEPHANT.get(), RenderElephant::new);
        registerRenderer(AMEntityRegistry.SOUL_VULTURE.get(), RenderSoulVulture::new);
        registerRenderer(AMEntityRegistry.SNOW_LEOPARD.get(), RenderSnowLeopard::new);
        registerRenderer(AMEntityRegistry.SPECTRE.get(), RenderSpectre::new);
        registerRenderer(AMEntityRegistry.CROW.get(), RenderCrow::new);
        registerRenderer(AMEntityRegistry.ALLIGATOR_SNAPPING_TURTLE.get(), RenderAlligatorSnappingTurtle::new);
        registerRenderer(AMEntityRegistry.MUNGUS.get(), RenderMungus::new);
        registerRenderer(AMEntityRegistry.MANTIS_SHRIMP.get(), RenderMantisShrimp::new);
        registerRenderer(AMEntityRegistry.GUSTER.get(), RenderGuster::new);
        registerRenderer(AMEntityRegistry.SAND_SHOT.get(), RenderSandShot::new);
        registerRenderer(AMEntityRegistry.GUST.get(), RenderGust::new);
        registerRenderer(AMEntityRegistry.WARPED_MOSCO.get(), RenderWarpedMosco::new);
        registerRenderer(AMEntityRegistry.HEMOLYMPH.get(), RenderHemolymph::new);
        registerRenderer(AMEntityRegistry.STRADDLER.get(), RenderStraddler::new);
        registerRenderer(AMEntityRegistry.STRADPOLE.get(), RenderStradpole::new);
        registerRenderer(AMEntityRegistry.STRADDLEBOARD.get(), RenderStraddleboard::new);
        registerRenderer(AMEntityRegistry.EMU.get(), RenderEmu::new);
        registerRenderer(AMEntityRegistry.EMU_EGG.get(), (render) -> {
            return new ThrownItemRenderer<>(render, 0.75F, true);
        });
        registerRenderer(AMEntityRegistry.PLATYPUS.get(), RenderPlatypus::new);
        registerRenderer(AMEntityRegistry.DROPBEAR.get(), RenderDropBear::new);
        registerRenderer(AMEntityRegistry.TASMANIAN_DEVIL.get(), RenderTasmanianDevil::new);
        registerRenderer(AMEntityRegistry.KANGAROO.get(), RenderKangaroo::new);
        registerRenderer(AMEntityRegistry.CACHALOT_WHALE.get(), RenderCachalotWhale::new);
        registerRenderer(AMEntityRegistry.CACHALOT_ECHO.get(), RenderCachalotEcho::new);
        registerRenderer(AMEntityRegistry.LEAFCUTTER_ANT.get(), RenderLeafcutterAnt::new);
        registerRenderer(AMEntityRegistry.ENDERIOPHAGE.get(), RenderEnderiophage::new);
        registerRenderer(AMEntityRegistry.ENDERIOPHAGE_ROCKET.get(), (render) -> {
            return new ThrownItemRenderer<>(render, 0.75F, true);
        });
        registerRenderer(AMEntityRegistry.BALD_EAGLE.get(), RenderBaldEagle::new);
        registerRenderer(AMEntityRegistry.TIGER.get(), RenderTiger::new);
        registerRenderer(AMEntityRegistry.TARANTULA_HAWK.get(), RenderTarantulaHawk::new);
        registerRenderer(AMEntityRegistry.VOID_WORM.get(), RenderVoidWormHead::new);
        registerRenderer(AMEntityRegistry.VOID_WORM_PART.get(), RenderVoidWormBody::new);
        registerRenderer(AMEntityRegistry.VOID_WORM_SHOT.get(), RenderVoidWormShot::new);
        registerRenderer(AMEntityRegistry.VOID_PORTAL.get(), RenderVoidPortal::new);
        registerRenderer(AMEntityRegistry.FRILLED_SHARK.get(), RenderFrilledShark::new);
        registerRenderer(AMEntityRegistry.MIMIC_OCTOPUS.get(), RenderMimicOctopus::new);
        registerRenderer(AMEntityRegistry.SEAGULL.get(), RenderSeagull::new);
        registerRenderer(AMEntityRegistry.FROSTSTALKER.get(), RenderFroststalker::new);
        registerRenderer(AMEntityRegistry.ICE_SHARD.get(), RenderIceShard::new);
        registerRenderer(AMEntityRegistry.TUSKLIN.get(), RenderTusklin::new);
        registerRenderer(AMEntityRegistry.LAVIATHAN.get(), RenderLaviathan::new);
        registerRenderer(AMEntityRegistry.COSMAW.get(), RenderCosmaw::new);
        registerRenderer(AMEntityRegistry.TOUCAN.get(), RenderToucan::new);
        registerRenderer(AMEntityRegistry.MANED_WOLF.get(), RenderManedWolf::new);
        registerRenderer(AMEntityRegistry.ANACONDA.get(), RenderAnaconda::new);
        registerRenderer(AMEntityRegistry.ANACONDA_PART.get(), RenderAnacondaPart::new);
        registerRenderer(AMEntityRegistry.VINE_LASSO.get(), RenderVineLasso::new);
        registerRenderer(AMEntityRegistry.ANTEATER.get(), RenderAnteater::new);
        registerRenderer(AMEntityRegistry.ROCKY_ROLLER.get(), RenderRockyRoller::new);
        registerRenderer(AMEntityRegistry.FLUTTER.get(), RenderFlutter::new);
        registerRenderer(AMEntityRegistry.POLLEN_BALL.get(), RenderPollenBall::new);
        registerRenderer(AMEntityRegistry.GELADA_MONKEY.get(), RenderGeladaMonkey::new);
        registerRenderer(AMEntityRegistry.JERBOA.get(), RenderJerboa::new);
        registerRenderer(AMEntityRegistry.TERRAPIN.get(), RenderTerrapin::new);
        registerRenderer(AMEntityRegistry.COMB_JELLY.get(), RenderCombJelly::new);
        registerRenderer(AMEntityRegistry.COSMIC_COD.get(), RenderCosmicCod::new);
        registerRenderer(AMEntityRegistry.BUNFUNGUS.get(), RenderBunfungus::new);
        registerRenderer(AMEntityRegistry.BISON.get(), RenderBison::new);
        registerRenderer(AMEntityRegistry.GIANT_SQUID.get(), RenderGiantSquid::new);
        registerRenderer(AMEntityRegistry.SQUID_GRAPPLE.get(), RenderSquidGrapple::new);
        registerRenderer(AMEntityRegistry.SEA_BEAR.get(), RenderSeaBear::new);
        registerRenderer(AMEntityRegistry.DEVILS_HOLE_PUPFISH.get(), RenderDevilsHolePupfish::new);
        registerRenderer(AMEntityRegistry.CATFISH.get(), RenderCatfish::new);
        registerRenderer(AMEntityRegistry.FLYING_FISH.get(), RenderFlyingFish::new);
        registerRenderer(AMEntityRegistry.SKELEWAG.get(), RenderSkelewag::new);
        registerRenderer(AMEntityRegistry.RAIN_FROG.get(), RenderRainFrog::new);
        registerRenderer(AMEntityRegistry.POTOO.get(), RenderPotoo::new);
        registerRenderer(AMEntityRegistry.MUDSKIPPER.get(), RenderMudskipper::new);
        registerRenderer(AMEntityRegistry.MUD_BALL.get(), RenderMudBall::new);
        registerRenderer(AMEntityRegistry.RHINOCEROS.get(), RenderRhinoceros::new);
        registerRenderer(AMEntityRegistry.SUGAR_GLIDER.get(), RenderSugarGlider::new);
        registerRenderer(AMEntityRegistry.FARSEER.get(), RenderFarseer::new);
        registerRenderer(AMEntityRegistry.SKREECHER.get(), RenderSkreecher::new);
        registerRenderer(AMEntityRegistry.UNDERMINER.get(), RenderUnderminer::new);
        registerRenderer(AMEntityRegistry.MURMUR.get(), RenderMurmurBody::new);
        registerRenderer(AMEntityRegistry.MURMUR_HEAD.get(), RenderMurmurHead::new);
        registerRenderer(AMEntityRegistry.TENDON_SEGMENT.get(), RenderTendonSegment::new);
        registerRenderer(AMEntityRegistry.SKUNK.get(), RenderSkunk::new);
        registerRenderer(AMEntityRegistry.FART.get(), RenderFart::new);
        registerRenderer(AMEntityRegistry.BANANA_SLUG.get(), RenderBananaSlug::new);
        registerRenderer(AMEntityRegistry.BLUE_JAY.get(), RenderBlueJay::new);
        registerRenderer(AMEntityRegistry.CAIMAN.get(), RenderCaiman::new);
        registerRenderer(AMEntityRegistry.TRIOPS.get(), RenderTriops::new);
        try {
            ItemProperties.register(AMItemRegistry.BLOOD_SPRAYER.get(), Identifier.withDefaultNamespace("empty"),
                    (stack, p_239428_1_, p_239428_2_, j) -> {
                        return !ItemBloodSprayer.isUsable(stack)
                                || p_239428_2_ instanceof Player && ((Player) p_239428_2_).getCooldowns()
                                .isOnCooldown(AMItemRegistry.BLOOD_SPRAYER.get()) ? 1.0F : 0.0F;
                    });
            ItemProperties.register(AMItemRegistry.HEMOLYMPH_BLASTER.get(),
                    Identifier.withDefaultNamespace("empty"), (stack, p_239428_1_, p_239428_2_, j) -> {
                        return !ItemHemolymphBlaster.isUsable(stack)
                                || p_239428_2_ instanceof Player && ((Player) p_239428_2_).getCooldowns()
                                .isOnCooldown(AMItemRegistry.HEMOLYMPH_BLASTER.get()) ? 1.0F : 0.0F;
                    });
            ItemProperties.register(AMItemRegistry.TARANTULA_HAWK_ELYTRA.get(),
                    Identifier.withDefaultNamespace("broken"), (stack, p_239428_1_, p_239428_2_, j) -> {
                        return ItemTarantulaHawkElytra.isUsable(stack) ? 0.0F : 1.0F;
                    });
            ItemProperties.register(AMItemRegistry.SHIELD_OF_THE_DEEP.get(),
                    Identifier.withDefaultNamespace("blocking"), (stack, p_239421_1_, p_239421_2_, j) -> {
                        return p_239421_2_ != null && p_239421_2_.isUsingItem() && p_239421_2_.getUseItem() == stack
                                ? 1.0F
                                : 0.0F;
                    });
            ItemProperties.register(AMItemRegistry.SOMBRERO.get(), Identifier.withDefaultNamespace("silly"),
                    (stack, p_239421_1_, p_239421_2_, j) -> {
                        return AlexsMobs.isAprilFools() ? 1.0F : 0.0F;
                    });
            ItemProperties.register(AMItemRegistry.TENDON_WHIP.get(), Identifier.withDefaultNamespace("active"),
                    (stack, p_239421_1_, holder, j) -> {
                        return ItemTendonWhip.isActive(stack, holder) ? 1.0F : 0.0F;
                    });
            ItemProperties.register(AMItemRegistry.PUPFISH_LOCATOR.get(),
                    Identifier.withDefaultNamespace("in_chunk"), (stack, world, entity, j) -> {
                        int x = pupfishChunkX * 16;
                        int z = pupfishChunkZ * 16;
                        if (entity != null && entity.getX() >= x && entity.getX() <= x + 16 && entity.getZ() >= z
                                && entity.getZ() <= z + 16) {
                            return 1.0F;
                        }
                        return 0.0F;
                    });
            ItemProperties.register(AMItemRegistry.SKELEWAG_SWORD.get(),
                    Identifier.withDefaultNamespace("blocking"), (stack, p_239421_1_, p_239421_2_, j) -> {
                        return p_239421_2_ != null && p_239421_2_.isUsingItem() && p_239421_2_.getUseItem() == stack
                                ? 1.0F
                                : 0.0F;
                    });
        } catch (Exception e) {
            AlexsMobs.LOGGER.warn("Could not load item models for weapons");
        }
        BlockregisterRenderer(AMTileEntityRegistry.CAPSID.get(), RenderCapsid::new);
        BlockregisterRenderer(AMTileEntityRegistry.VOID_WORM_BEAK.get(), RenderVoidWormBeak::new);
        BlockregisterRenderer(AMTileEntityRegistry.TRANSMUTATION_TABLE.get(), RenderTransmutationTable::new);
        // End Pirate TileEntity renderers
        BlockregisterRenderer(AMTileEntityRegistry.END_PIRATE_DOOR.get(), RenderEndPirateDoor::new);
        BlockregisterRenderer(AMTileEntityRegistry.END_PIRATE_ANCHOR.get(), RenderEndPirateAnchor::new);
        BlockregisterRenderer(AMTileEntityRegistry.END_PIRATE_ANCHOR_WINCH.get(), RenderEndPirateAnchorWinch::new);
        BlockregisterRenderer(AMTileEntityRegistry.END_PIRATE_SHIP_WHEEL.get(), RenderEndPirateShipWheel::new);
        BlockregisterRenderer(AMTileEntityRegistry.END_PIRATE_FLAG.get(), RenderEndPirateFlag::new);
        // MenuScreens.register handled via RegisterMenuScreensEvent
    }

    private static void onRegisterRenderBuffers(final RegisterRenderBuffersEvent event) {
        // Register custom render buffers for special visual effects
        event.registerRenderBuffer(AMRenderTypes.COMBJELLY_RAINBOW_GLINT);
        event.registerRenderBuffer(AMRenderTypes.VOID_WORM_PORTAL_OVERLAY);
        event.registerRenderBuffer(AMRenderTypes.STATIC_PORTAL);
        event.registerRenderBuffer(AMRenderTypes.STATIC_PARTICLE);
        event.registerRenderBuffer(AMRenderTypes.STATIC_ENTITY);
    }

    private static void onBakingCompleted(final ModelEvent.ModifyBakingResult e) {
        String ghostlyPickaxe = "alexsmobs:ghostly_pickaxe";
        List<net.minecraft.client.resources.model.ModelIdentifier> toProcess = new java.util.ArrayList<>();
        for (net.minecraft.client.resources.model.ModelIdentifier id : e.getModels().keySet()) {
            if (id.id().toString().contains(ghostlyPickaxe)) {
                toProcess.add(id);
            }
        }
        for (net.minecraft.client.resources.model.ModelIdentifier id : toProcess) {
            e.getModels().put(id, new GhostlyPickaxeBakedModel(e.getModels().get(id)));
        }
    }

    public void openBookGUI(ItemStack itemStackIn) {
        Minecraft.getInstance().setScreen(new GUIAnimalDictionary(itemStackIn));
    }

    public void openBookGUI(ItemStack itemStackIn, String page) {
        Minecraft.getInstance().setScreen(new GUIAnimalDictionary(itemStackIn, page));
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
        Minecraft.getInstance().levelRenderer.setBlocksDirty(x - 32, 0, x - 32, z + 32, 255, z + 32);
    }

    public static void setupParticles(RegisterParticleProvidersEvent registry) {
        AlexsMobs.LOGGER.debug("Registered particle factories");
        registry.registerSpriteSet(AMParticleRegistry.GUSTER_SAND_SPIN.get(), ParticleGusterSandSpin.Factory::new);
        registry.registerSpriteSet(AMParticleRegistry.GUSTER_SAND_SHOT.get(), ParticleGusterSandShot.Factory::new);
        registry.registerSpriteSet(AMParticleRegistry.GUSTER_SAND_SPIN_RED.get(),
                ParticleGusterSandSpin.FactoryRed::new);
        registry.registerSpriteSet(AMParticleRegistry.GUSTER_SAND_SHOT_RED.get(),
                ParticleGusterSandShot.FactoryRed::new);
        registry.registerSpriteSet(AMParticleRegistry.GUSTER_SAND_SPIN_SOUL.get(),
                ParticleGusterSandSpin.FactorySoul::new);
        registry.registerSpriteSet(AMParticleRegistry.GUSTER_SAND_SHOT_SOUL.get(),
                ParticleGusterSandShot.FactorySoul::new);
        registry.registerSpriteSet(AMParticleRegistry.HEMOLYMPH.get(), ParticleHemolymph.Factory::new);
        registry.registerSpriteSet(AMParticleRegistry.PLATYPUS_SENSE.get(), ParticlePlatypus.Factory::new);
        registry.registerSpriteSet(AMParticleRegistry.WHALE_SPLASH.get(), ParticleWhaleSplash.Factory::new);
        registry.registerSpriteSet(AMParticleRegistry.DNA.get(), ParticleDna.Factory::new);
        registry.registerSpriteSet(AMParticleRegistry.SHOCKED.get(), ParticleSimpleHeart.Factory::new);
        registry.registerSpriteSet(AMParticleRegistry.WORM_PORTAL.get(), ParticleWormPortal.Factory::new);
        registry.registerSpriteSet(AMParticleRegistry.INVERT_DIG.get(), ParticleInvertDig.Factory::new);
        registry.registerSpriteSet(AMParticleRegistry.TEETH_GLINT.get(), ParticleTeethGlint.Factory::new);
        registry.registerSpriteSet(AMParticleRegistry.SMELLY.get(), ParticleSmelly.Factory::new);
        registry.registerSpriteSet(AMParticleRegistry.BUNFUNGUS_TRANSFORMATION.get(),
                ParticleBunfungusTransformation.Factory::new);
        registry.registerSpriteSet(AMParticleRegistry.FUNGUS_BUBBLE.get(), ParticleFungusBubble.Factory::new);
        registry.registerSpecial(AMParticleRegistry.BEAR_FREDDY.get(), new ParticleBearFreddy.Factory());
        registry.registerSpriteSet(AMParticleRegistry.SUNBIRD_FEATHER.get(), ParticleSunbirdFeather.Factory::new);
        registry.registerSpecial(AMParticleRegistry.STATIC_SPARK.get(), new ParticleStaticSpark.Factory());
        registry.registerSpecial(AMParticleRegistry.SKULK_BOOM.get(), new ParticleSkulkBoom.Factory());
        registry.registerSpriteSet(AMParticleRegistry.BIRD_SONG.get(), ParticleBirdSong.Factory::new);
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
        return lvt_1_1_.gameRenderer.getMainCamera().getPosition().distanceToSqr(x, y, z) >= 256.0D;
    }

    public void resetVoidPortalCreation(Player player) {

    }

    // Empty method - kept for potential future use
    @OnlyIn(Dist.CLIENT)
    public void onRegisterEntityRenders(EntityRenderersEvent.RegisterLayerDefinitions event) {
    }

    @Override
    public Object getISTERProperties() {
        return new AMItemRenderProperties();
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


    private static void registerRenderer(net.minecraft.world.entity.EntityType<?> type, net.minecraft.client.renderer.entity.EntityRendererProvider provider) {
        net.minecraft.core.Registry.register(
            net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER,
            net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type),
            provider
        );
    }
}
