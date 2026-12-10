package com.github.alexthe666.alexsmobs.client.event;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.ClientProxy;
import com.github.alexthe666.alexsmobs.client.model.ModelRockyChestplateRolling;
import com.github.alexthe666.alexsmobs.client.render.AMRenderState;
import com.github.alexthe666.alexsmobs.client.render.AMSubmitBufferSource;
import com.github.alexthe666.alexsmobs.client.render.RenderVineLasso;
import com.github.alexthe666.alexsmobs.config.AMConfig;
import com.github.alexthe666.alexsmobs.effect.AMEffectRegistry;
import com.github.alexthe666.alexsmobs.effect.EffectPowerDown;
import com.github.alexthe666.alexsmobs.entity.EntityBaldEagle;
import com.github.alexthe666.alexsmobs.entity.EntityBlueJay;
import com.github.alexthe666.alexsmobs.entity.IFalconry;
import com.github.alexthe666.alexsmobs.entity.util.Maths;
import com.github.alexthe666.alexsmobs.entity.util.RockyChestplateUtil;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.github.alexthe666.alexsmobs.item.ItemDimensionalCarver;
import com.github.alexthe666.alexsmobs.message.MessageUpdateEagleControls;
import com.github.alexthe666.alexsmobs.misc.AMTagRegistry;
import com.github.alexthe666.citadel.client.event.EventGetOutlineColor;
import com.github.alexthe666.citadel.client.event.EventGetStarBrightness;
import com.github.alexthe666.citadel.client.event.EventPosePlayerHand;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.minecraft.client.DeltaTracker;

@OnlyIn(Dist.CLIENT)
public class ClientEvents {

    private static final Identifier ROCKY_CHESTPLATE_TEXTURE = Identifier.fromNamespaceAndPath("alexsmobs",
            "textures/armor/rocky_chestplate.png");
    private static final ModelRockyChestplateRolling ROCKY_CHESTPLATE_MODEL = new ModelRockyChestplateRolling();

    public long lastStaticTick = -1;
    public static int renderStaticScreenFor = 0;

    @SubscribeEvent
    public void onOutlineEntityColor(EventGetOutlineColor event) {
        if (event.getEntityIn() instanceof Enemy && AlexsMobs.PROXY.getSingingBlueJayId() != -1) {
            Entity entity = event.getEntityIn().level().getEntity(AlexsMobs.PROXY.getSingingBlueJayId());
            if (entity instanceof EntityBlueJay jay && jay.isAlive() && jay.isMakingMonstersBlue()) {
                event.setColor(0X4B95FE);
            }
        }
        if (event.getEntityIn() instanceof ItemEntity
                && ((ItemEntity) event.getEntityIn()).getItem().is(AMTagRegistry.VOID_WORM_DROPS)) {
            int fromColor = 0;
            int toColor = 0X21E5FF;
            float startR = (float) (fromColor >> 16 & 255) / 255.0F;
            float startG = (float) (fromColor >> 8 & 255) / 255.0F;
            float startB = (float) (fromColor & 255) / 255.0F;
            float endR = (float) (toColor >> 16 & 255) / 255.0F;
            float endG = (float) (toColor >> 8 & 255) / 255.0F;
            float endB = (float) (toColor & 255) / 255.0F;
            float f = (float) (Math.cos(0.4F * (event.getEntityIn().tickCount
                    + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false))) + 1.0F) * 0.5F;
            float r = (endR - startR) * f + startR;
            float g = (endG - startG) * f + startG;
            float b = (endB - startB) * f + startB;
            int j = ((((int) (r * 255)) & 0xFF) << 16) |
                    ((((int) (g * 255)) & 0xFF) << 8) |
                    ((((int) (b * 255)) & 0xFF) << 0);
            event.setColor(j);
        }
    }

    @SubscribeEvent
    public void onGetStarBrightness(EventGetStarBrightness event) {
        if (Minecraft.getInstance().player.hasEffect(AMEffectRegistry.POWER_DOWN)) {
            MobEffectInstance instance = Minecraft.getInstance().player.getEffect(AMEffectRegistry.POWER_DOWN);
            if (instance != null && instance.getEffect().value() instanceof EffectPowerDown powerDown) {
                int duration = instance.getDuration();
                float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
                // Preserved for parity with the original timing calculation.
                Math.min(powerDown.getActiveTime(), duration);
                event.setBrightness(0);
            }
        }
    }

    @SubscribeEvent
    public void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (Minecraft.getInstance().player.hasEffect(AMEffectRegistry.POWER_DOWN)) {
            event.setBlue(0);
            event.setRed(0);
            event.setGreen(0);
        }
    }

    @SubscribeEvent
    public void onFogDensity(ViewportEvent.RenderFog event) {
        FogType fogType = event.getType();
        if (Minecraft.getInstance().player.hasEffect(AMEffectRegistry.LAVA_VISION) && fogType == FogType.LAVA) {
            event.setNearPlaneDistance(-8.0F);
            event.setFarPlaneDistance(50.0F);
        }
        if (Minecraft.getInstance().player.hasEffect(AMEffectRegistry.POWER_DOWN) && fogType == FogType.NONE) {
            MobEffectInstance instance = Minecraft.getInstance().player.getEffect(AMEffectRegistry.POWER_DOWN);
            if (instance != null && instance.getEffect().value() instanceof EffectPowerDown powerDown) {
                float initEnd = event.getFarPlaneDistance();
                int duration = instance.getDuration();
                float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
                float f = Math.min(20, (Math.min(powerDown.getActiveTime() + partialTicks, duration + partialTicks)))
                        * 0.05F;
                event.setNearPlaneDistance(-8.0F);
                float f1 = 8.0F + (1 - f) * Math.max(0, initEnd - 8.0F);
                event.setFarPlaneDistance(f1);
            }
        }
    }

    @SubscribeEvent
    public void onPreRenderEntity(RenderLivingEvent.Pre<?, ?, ?> event) {
        LivingEntityRenderState state = event.getRenderState();
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && RockyChestplateUtil.isRockyRolling(player)) {
            event.setCanceled(true);
            PoseStack poseStack = event.getPoseStack();
            poseStack.pushPose();
            AMRenderState amState = new AMRenderState();
            amState.entity = player;
            amState.walkAnimationPos = state.walkAnimationPos;
            amState.walkAnimationSpeed = state.walkAnimationSpeed;
            amState.ageInTicks = state.ageInTicks;
            amState.yRot = state.yRot;
            amState.xRot = state.xRot;
            AMSubmitBufferSource buffer = new AMSubmitBufferSource(event.getSubmitNodeCollector());
            poseStack.translate(0.0D, state.boundingBoxHeight - state.boundingBoxHeight * 0.5F, 0.0D);
            poseStack.rotate(Axis.YN.rotationDegrees(180F + state.bodyRot));
            poseStack.rotate(Axis.ZP.rotationDegrees(180.0F));
            ROCKY_CHESTPLATE_MODEL.setupAnim(amState);
            ROCKY_CHESTPLATE_MODEL.renderToBufferCustom(poseStack,
                    buffer.getBuffer(RenderTypes.armorCutoutNoCull(ROCKY_CHESTPLATE_TEXTURE)), state.lightCoords,
                    OverlayTexture.NO_OVERLAY, -1);
            buffer.flush();
            poseStack.popPose();
        }
    }

    @SubscribeEvent
    public void onPostRenderEntity(RenderLivingEvent.Post<?, ?, ?> event) {
    }

    @SubscribeEvent
    public void onPoseHand(EventPosePlayerHand event) {
        LivingEntity player = (LivingEntity) event.getEntityIn();
        float f = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean leftHand = false;
        boolean usingLasso = player.isUsingItem() && player.getUseItem().is(AMItemRegistry.VINE_LASSO.get());
        if (player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == AMItemRegistry.VINE_LASSO.get()) {
            leftHand = player.getMainArm() == HumanoidArm.LEFT;
        } else if (player.getItemInHand(InteractionHand.OFF_HAND).getItem() == AMItemRegistry.VINE_LASSO.get()) {
            leftHand = player.getMainArm() != HumanoidArm.LEFT;
        }
        if (leftHand && event.isLeftHand() && usingLasso) {
            event.getModel().leftArm.xRot = Maths.rad(-120F) + Mth.sin(player.tickCount + f) * 0.5F;
            event.getModel().leftArm.yRot = Maths.rad(-20F) + Mth.cos(player.tickCount + f) * 0.5F;
        }
        if (!leftHand && !event.isLeftHand() && usingLasso) {
            event.getModel().rightArm.xRot = Maths.rad(-120F) + Mth.sin(player.tickCount + f) * 0.5F;
            event.getModel().rightArm.yRot = Maths.rad(20F) - Mth.cos(player.tickCount + f) * 0.5F;
        }
    }

    @SubscribeEvent
    public void onRenderHand(RenderHandEvent event) {
        if (Minecraft.getInstance().getCameraEntity() instanceof IFalconry) {
            event.setCanceled(true);
        }
        if (Minecraft.getInstance().player.getUseItem().getItem() instanceof ItemDimensionalCarver
                && event.getItemStack().getItem() instanceof ItemDimensionalCarver) {
            PoseStack matrixStackIn = event.getPoseStack();
            matrixStackIn.pushPose();
            InteractionHand hand = Minecraft.getInstance().player.getCurrentSwing() != null
                    ? Minecraft.getInstance().player.getCurrentSwing().hand()
                    : InteractionHand.MAIN_HAND;
            float f = Minecraft.getInstance().player.getSwingAnimation(event.getPartialTick());
            float f5 = -0.4F * Mth.sin(Mth.sqrt(f) * Mth.PI);
            float f6 = 0.2F * Mth.sin(Mth.sqrt(f) * Mth.TWO_PI);
            float f10 = -0.2F * Mth.sin(f * Mth.PI);
            HumanoidArm handside = hand == InteractionHand.MAIN_HAND ? Minecraft.getInstance().player.getMainArm()
                    : Minecraft.getInstance().player.getMainArm().getOpposite();
            boolean flag3 = handside == HumanoidArm.RIGHT;
            int l = flag3 ? 1 : -1;
            matrixStackIn.translate((float) l * f5, f6, f10);
            matrixStackIn.popPose();
        }
    }

    @SubscribeEvent
    public void onRenderNameplate(RenderNameTagEvent.CanRender event) {
        if (Minecraft.getInstance().getCameraEntity() instanceof EntityBaldEagle
                && event.getEntity() == Minecraft.getInstance().player) {
            if (Minecraft.getInstance().hasSingleplayerServer()) {
                event.setCanRender(net.minecraft.util.TriState.FALSE);
            }
        }
    }

    @SubscribeEvent
    public void onRenderWorldLastEvent(RenderLevelStageEvent.AfterSky event) {
        if (Minecraft.getInstance().getCameraEntity() instanceof EntityBaldEagle) {
            EntityBaldEagle eagle = (EntityBaldEagle) Minecraft.getInstance().getCameraEntity();
            LocalPlayer playerEntity = Minecraft.getInstance().player;

            if (eagle.shouldHoodedReturn() || eagle.isRemoved()) {
                Minecraft.getInstance().setCameraEntity(playerEntity);
                Minecraft.getInstance().options
                        .setCameraType(CameraType.values()[AlexsMobs.PROXY.getPreviousPOV()]);
            } else {
                float rotX = Mth.wrapDegrees(playerEntity.getYRot() + playerEntity.yHeadRot);
                float rotY = playerEntity.getXRot();
                Entity over = null;
                if (Minecraft.getInstance().hitResult instanceof EntityHitResult) {
                    over = ((EntityHitResult) Minecraft.getInstance().hitResult).getEntity();
                } else {
                    Minecraft.getInstance().hitResult = null;
                }
                boolean loadChunks = playerEntity.level().getGameTime() % 10 == 0;
                eagle.directFromPlayer(rotX, rotY, false, over);
                AlexsMobs.sendMSGToServer(
                        new MessageUpdateEagleControls(eagle.getId(), rotX, rotY, loadChunks,
                                over == null ? -1 : over.getId()));
            }
        }
    }

    @SubscribeEvent
    public void clientTick(ClientTickEvent.Pre event) {
        com.github.alexthe666.alexsmobs.client.render.AMItemstackRenderer.incrementTick();
    }

    @SubscribeEvent
    public void onCameraSetup(ViewportEvent.ComputeCameraAngles event) {
        if (Minecraft.getInstance().player.getEffect(AMEffectRegistry.EARTHQUAKE) != null
                && !Minecraft.getInstance().isPaused()) {
            int duration = Minecraft.getInstance().player.getEffect(AMEffectRegistry.EARTHQUAKE).getDuration();
            float f = (Math.min(10, duration)
                    + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false)) * 0.1F;
            float intensity = (float) (f * Minecraft.getInstance().options.screenEffectScale().get());
            RandomSource rng = Minecraft.getInstance().player.getRandom();
            event.setYaw(event.getYaw() + (rng.nextFloat() - 0.5F) * 2.0F * intensity);
            event.setPitch(event.getPitch() + (rng.nextFloat() - 0.5F) * 4.0F * intensity);
            event.setRoll(event.getRoll() + (rng.nextFloat() - 0.5F) * 8.0F * intensity);
        }
    }

    @SubscribeEvent
    public void onPostGameOverlay(RenderGuiLayerEvent.Post event) {
        if (renderStaticScreenFor > 0) {
            if (Minecraft.getInstance().player.isAlive()
                    && lastStaticTick != Minecraft.getInstance().level.getGameTime()) {
                renderStaticScreenFor--;
            }
            if (event.getName().equals(VanillaGuiLayers.CAMERA_OVERLAYS)) {
                float screenWidth = (float) Minecraft.getInstance().getWindow().getGuiScaledWidth();
                float screenHeight = (float) Minecraft.getInstance().getWindow().getGuiScaledHeight();
                float ageInTicks = Minecraft.getInstance().level.getGameTime()
                        + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
                float staticIndexX = (float) Math.sin(ageInTicks * 0.2F) * 2;
                float staticIndexY = (float) Math.cos(ageInTicks * 0.2F + 3F) * 2;
                float minU = Math.clamp(10 * staticIndexX * 0.125F, 0.0F, 1.0F);
                float maxU = Math.clamp(10 * (0.5F + staticIndexX * 0.125F), 0.0F, 1.0F);
                float minV = Math.clamp(10 * staticIndexY * 0.125F, 0.0F, 1.0F);
                float maxV = Math.clamp(10 * (0.125F + staticIndexY * 0.125F), 0.0F, 1.0F);
                event.getGuiGraphics().blit(com.github.alexthe666.alexsmobs.client.render.AMRenderTypes.STATIC_TEXTURE,
                        0, 0, (int) screenWidth, (int) screenHeight, minU, maxU, minV, maxV);
                lastStaticTick = Minecraft.getInstance().level.getGameTime();
            }
        }
    }
}
