package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.github.alexthe666.alexsmobs.block.AMBlockRegistry;
import com.github.alexthe666.alexsmobs.client.model.*;
import com.github.alexthe666.alexsmobs.entity.*;
import com.github.alexthe666.alexsmobs.item.AMItemRegistry;
import com.github.alexthe666.alexsmobs.item.ItemStinkRay;
import com.github.alexthe666.alexsmobs.item.ItemTabIcon;
import com.github.alexthe666.alexsmobs.item.ItemVineLasso;
import com.github.alexthe666.citadel.client.model.basic.BasicEntityModel;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 26.4 replacement for the old BEWLR: a {@link SpecialModelRenderer} driven by a custom
 * {@code alexsmobs:am_itemstack_model} item model so the display context (hand/gui/ground)
 * is available alongside the stack.
 */
public class AMItemstackRenderer implements SpecialModelRenderer<AMItemstackRenderer.Args> {

    public record Args(ItemStack stack, ItemDisplayContext context, Level level, int seed) {
    }

    public static int ticksExisted = 0;
    private static final ModelShieldOfTheDeep SHIELD_OF_THE_DEEP_MODEL = new ModelShieldOfTheDeep();
    private static final Identifier SHIELD_OF_THE_DEEP_TEXTURE = Identifier
            .parse("alexsmobs:textures/armor/shield_of_the_deep.png");
    private static final ModelMysteriousWorm MYSTERIOUS_WORM_MODEL = new ModelMysteriousWorm();
    private static final Identifier MYSTERIOUS_WORM_TEXTURE = Identifier
            .parse("alexsmobs:textures/item/mysterious_worm_model.png");
    private static final ModelEndPirateAnchor ANCHOR_MODEL = new ModelEndPirateAnchor();
    private static final Identifier ANCHOR_TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/end_pirate/anchor.png");
    private static final ModelEndPirateAnchorWinch WINCH_MODEL = new ModelEndPirateAnchorWinch();
    private static final Identifier WINCH_TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/end_pirate/anchor_winch.png");
    private static final ModelEndPirateShipWheel SHIP_WHEEL_MODEL = new ModelEndPirateShipWheel();
    private static final Identifier SHIP_WHEEL_TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/end_pirate/ship_wheel.png");
    private static final Identifier TRANSMUTATION_TABLE_TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/farseer/transmutation_table.png");
    private static final Identifier TRANSMUTATION_TABLE_GLOW_TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/farseer/transmutation_table_glow.png");
    private static final Identifier TRANSMUTATION_TABLE_OVERLAY = Identifier
            .parse("alexsmobs:textures/entity/farseer/transmutation_table_overlay.png");
    private static final ModelTransmutationTable TRANSMUTATION_TABLE_MODEL = new ModelTransmutationTable(0F);
    private static final ModelTransmutationTable TRANSMUTATION_TABLE_OVERLAY_MODEL = new ModelTransmutationTable(0.01F);
    private static List<ItemStack> DIMENSIONAL_CARVER_SHARDS;

    private final Map<String, Entity> renderedEntites = new HashMap<>();
    private final List<EntityType<?>> blockedRenderEntities = new ArrayList<>();

    public AMItemstackRenderer() {
    }

    public static void incrementTick() {
        ticksExisted++;
    }

    private static float getScaleFor(EntityType<?> type, List<Pair<EntityType, Float>> mobIcons) {
        for (Pair<EntityType, Float> pair : mobIcons) {
            if (pair.getFirst() == type) {
                return pair.getSecond();
            }
        }
        return 1.0F;
    }

    private static List<ItemStack> getDimensionalCarverShards() {
        if (DIMENSIONAL_CARVER_SHARDS == null || DIMENSIONAL_CARVER_SHARDS.isEmpty()) {
            DIMENSIONAL_CARVER_SHARDS = Util.make(Lists.newArrayList(), (list) -> {
                list.add(new ItemStack(
                        BuiltInRegistries.ITEM.getValue(Identifier.parse("alexsmobs:dimensional_carver_shard_0"))));
                list.add(new ItemStack(
                        BuiltInRegistries.ITEM.getValue(Identifier.parse("alexsmobs:dimensional_carver_shard_1"))));
                list.add(new ItemStack(
                        BuiltInRegistries.ITEM.getValue(Identifier.parse("alexsmobs:dimensional_carver_shard_2"))));
                list.add(new ItemStack(
                        BuiltInRegistries.ITEM.getValue(Identifier.parse("alexsmobs:dimensional_carver_shard_3"))));
                list.add(new ItemStack(
                        BuiltInRegistries.ITEM.getValue(Identifier.parse("alexsmobs:dimensional_carver_shard_4"))));
                list.add(new ItemStack(
                        BuiltInRegistries.ITEM.getValue(Identifier.parse("alexsmobs:dimensional_carver_shard_5"))));
                list.add(new ItemStack(
                        BuiltInRegistries.ITEM.getValue(Identifier.parse("alexsmobs:dimensional_carver_shard_6"))));
                list.add(new ItemStack(
                        BuiltInRegistries.ITEM.getValue(Identifier.parse("alexsmobs:dimensional_carver_shard_7"))));
                list.add(new ItemStack(
                        BuiltInRegistries.ITEM.getValue(Identifier.parse("alexsmobs:dimensional_carver_shard_8"))));
                list.add(new ItemStack(
                        BuiltInRegistries.ITEM.getValue(Identifier.parse("alexsmobs:dimensional_carver_shard_9"))));
                list.add(new ItemStack(
                        BuiltInRegistries.ITEM.getValue(Identifier.parse("alexsmobs:dimensional_carver_shard_10"))));
            });
        }
        return DIMENSIONAL_CARVER_SHARDS;
    }

    @Override
    public Args extractArgument(ItemStack stack) {
        return new Args(stack, ItemDisplayContext.NONE, Minecraft.getInstance().level, 0);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        for (float x : new float[]{-1.0F, 2.0F}) {
            for (float y : new float[]{-1.0F, 2.0F}) {
                for (float z : new float[]{-1.0F, 2.0F}) {
                    output.accept(new Vector3f(x, y, z));
                }
            }
        }
    }

    private static void submitModel(SubmitNodeCollector collector, PoseStack poseStack, RenderType renderType,
            BasicEntityModel<?> model, int light, int overlay) {
        collector.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
            PoseStack stack = new PoseStack();
            stack.mulPose(pose.pose());
            model.renderToBufferCustom(stack, buffer, light, overlay, -1);
        });
    }

    private static void renderSubItem(SubmitNodeCollector collector, PoseStack poseStack, ItemStack stack,
            ItemDisplayContext context, int light, int overlay, Level level, int seed) {
        ItemStackRenderState state = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, stack, context, level, null, seed);
        state.submit(poseStack, collector, light, overlay, 0);
    }

    public static void drawEntityOnScreen(SubmitNodeCollector collector, PoseStack matrixstack, int posX, int posY, float scale, boolean follow,
            double xRot, double yRot, double zRot, float mouseX, float mouseY, Entity entity) {
        float f = (float) Math.atan(-mouseX / 40.0F);
        float f1 = (float) Math.atan(mouseY / 40.0F);
        matrixstack.scale(scale, scale, scale);
        entity.setOnGround(false);
        float partialTicks = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Quaternionf quaternion = Axis.ZP.rotationDegrees(180.0F);
        Quaternionf quaternion1 = Axis.XP.rotationDegrees(20.0F);
        float partialTicksForRender = Minecraft.getInstance().isPaused() || entity instanceof EntityMimicOctopus ? 0
                : partialTicks;
        int tick;
        if (Minecraft.getInstance().player == null || Minecraft.getInstance().isPaused()) {
            tick = ticksExisted;
        } else {
            tick = Minecraft.getInstance().player.tickCount;
        }
        if (follow) {
            float yaw = f * 45.0F;
            entity.setYRot(yaw);
            entity.tickCount = tick;
            if (entity instanceof LivingEntity) {
                ((LivingEntity) entity).yBodyRot = yaw;
                ((LivingEntity) entity).yBodyRotO = yaw;
                ((LivingEntity) entity).yHeadRot = yaw;
                ((LivingEntity) entity).yHeadRotO = yaw;
            }

            quaternion1 = Axis.XP.rotationDegrees(f1 * 20.0F);
            quaternion.mul(quaternion1);
        }

        matrixstack.rotate(quaternion);
        matrixstack.rotate(Axis.XP.rotationDegrees((float) (-xRot)));
        matrixstack.rotate(Axis.YP.rotationDegrees((float) yRot));
        matrixstack.rotate(Axis.ZP.rotationDegrees((float) zRot));
        EntityRenderDispatcher entityrenderdispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        quaternion1.conjugate();
        EntityRenderState renderState = entityrenderdispatcher.extractEntity(entity, partialTicksForRender);
        renderState.shadowRadius = 0.0F;
        renderState.shadowPieces.clear();
        CameraRenderState camera = new CameraRenderState();
        camera.orientation = new Quaternionf(quaternion1);
        entityrenderdispatcher.submit(renderState, camera, 0.0D, 0.0D, 0.0D, matrixstack, collector);
        entity.setYRot(0.0F);
        entity.setXRot(0.0F);
        if (entity instanceof LivingEntity) {
            ((LivingEntity) entity).yBodyRot = 0.0F;
            ((LivingEntity) entity).yHeadRotO = 0.0F;
            ((LivingEntity) entity).yHeadRot = 0.0F;
        }
    }

    private static boolean isHandContext(ItemDisplayContext context) {
        return context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                || context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
    }

    @Override
    public void submit(Args arg, PoseStack poseStack, SubmitNodeCollector collector, int lightCoords,
            int overlayCoords, boolean hasFoil, int outlineColor) {
        if (arg == null || arg.stack() == null || arg.stack().isEmpty()) {
            return;
        }
        ItemStack itemStackIn = arg.stack();
        ItemDisplayContext transformType = arg.context();
        Level level = arg.level();
        int tick;
        if (Minecraft.getInstance().player == null || Minecraft.getInstance().isPaused()) {
            tick = ticksExisted;
        } else {
            tick = Minecraft.getInstance().player.tickCount;
        }
        if (itemStackIn.getItem() == AMItemRegistry.SHIELD_OF_THE_DEEP.get()) {
            poseStack.pushPose();
            poseStack.translate(0.4F, -0.75F, 0.5F);
            poseStack.rotate(Axis.YP.rotationDegrees(-180));
            RenderType shieldType = hasFoil
                    ? RenderTypes.armorCutoutNoCullGlint(SHIELD_OF_THE_DEEP_TEXTURE)
                    : RenderTypes.armorCutoutNoCull(SHIELD_OF_THE_DEEP_TEXTURE);
            submitModel(collector, poseStack, shieldType, SHIELD_OF_THE_DEEP_MODEL, lightCoords, overlayCoords);
            poseStack.popPose();
        }
        if (itemStackIn.getItem() == AMItemRegistry.MYSTERIOUS_WORM.get()) {
            poseStack.pushPose();
            poseStack.translate(0, -2F, 0);
            poseStack.rotate(Axis.YP.rotationDegrees(-180));
            MYSTERIOUS_WORM_MODEL.animateStack(itemStackIn);
            submitModel(collector, poseStack, RenderTypes.entityCutout(MYSTERIOUS_WORM_TEXTURE), MYSTERIOUS_WORM_MODEL, lightCoords, overlayCoords);
            poseStack.popPose();
        }
        if (itemStackIn.getItem() == AMItemRegistry.FALCONRY_GLOVE.get()) {
            poseStack.translate(0.5F, 0.5f, 0.5f);
            if (isHandContext(transformType)) {
                renderSubItem(collector, poseStack, new ItemStack(AMItemRegistry.FALCONRY_GLOVE_HAND.get()), transformType, lightCoords,
                        overlayCoords, level, arg.seed());
            } else {
                renderSubItem(collector, poseStack, new ItemStack(AMItemRegistry.FALCONRY_GLOVE_INVENTORY.get()), transformType,
                        transformType == ItemDisplayContext.GROUND ? lightCoords : 240, overlayCoords, level, arg.seed());
            }
        }
        if (itemStackIn.getItem() == AMItemRegistry.VINE_LASSO.get()) {
            poseStack.translate(0.5F, 0.5f, 0.5f);
            if (isHandContext(transformType)) {
                if (ItemVineLasso.isItemInUse(itemStackIn)) {
                    if (transformType.firstPerson()) {
                        poseStack.translate(
                                transformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? -0.3F : 0.3F, 0.0f, -0.5f);
                    }
                    poseStack.rotate(Axis.YP
                            .rotation(tick + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false)));
                }
                renderSubItem(collector, poseStack, new ItemStack(AMItemRegistry.VINE_LASSO_HAND.get()), transformType, lightCoords,
                        overlayCoords, level, arg.seed());
            } else {
                renderSubItem(collector, poseStack, new ItemStack(AMItemRegistry.VINE_LASSO_INVENTORY.get()), transformType,
                        transformType == ItemDisplayContext.GROUND ? lightCoords : 240, overlayCoords, level, arg.seed());
            }
        }
        if (itemStackIn.getItem() == AMItemRegistry.SKELEWAG_SWORD.get()) {
            poseStack.translate(0.5F, 0.5f, 0.5f);
            ItemStack spriteItem = new ItemStack(AMItemRegistry.SKELEWAG_SWORD_INVENTORY.get());
            ItemStack handItem = new ItemStack(AMItemRegistry.SKELEWAG_SWORD_HAND.get());
            spriteItem.applyComponents(itemStackIn.getComponents());
            handItem.applyComponents(itemStackIn.getComponents());
            if (isHandContext(transformType)) {
                renderSubItem(collector, poseStack, handItem, transformType, lightCoords,
                        overlayCoords, level, arg.seed());
            } else {
                renderSubItem(collector, poseStack, spriteItem, transformType,
                        transformType == ItemDisplayContext.GROUND ? lightCoords : 240, overlayCoords, level, arg.seed());
            }
        }
        if (itemStackIn.getItem() == AMBlockRegistry.TRANSMUTATION_TABLE.get().asItem()) {
            poseStack.pushPose();
            poseStack.translate(0.5F, 1.6F, 0.5F);
            poseStack.rotate(Axis.XP.rotationDegrees(-180));
            TRANSMUTATION_TABLE_MODEL.resetToDefaultPose();
            submitModel(collector, poseStack, RenderTypes.entityCutout(TRANSMUTATION_TABLE_TEXTURE), TRANSMUTATION_TABLE_MODEL, lightCoords, overlayCoords);
            submitModel(collector, poseStack, RenderTypes.entityTranslucentEmissive(TRANSMUTATION_TABLE_GLOW_TEXTURE),
                    TRANSMUTATION_TABLE_MODEL, lightCoords, overlayCoords);
            TRANSMUTATION_TABLE_OVERLAY_MODEL.resetToDefaultPose();
            submitModel(collector, poseStack, RenderTypes.eyes(TRANSMUTATION_TABLE_OVERLAY), TRANSMUTATION_TABLE_OVERLAY_MODEL, lightCoords, overlayCoords);
            poseStack.popPose();
        }
        if (itemStackIn.getItem() == AMItemRegistry.SHATTERED_DIMENSIONAL_CARVER.get()) {
            poseStack.translate(0.5F, 0.5f, 0.5f);
            float f = tick + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
            List<ItemStack> shards = getDimensionalCarverShards();
            poseStack.pushPose();
            if (transformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND) {
                poseStack.translate(-0.2F, 0, 0);
                poseStack.scale(1.3F, 1.3F, 1.3F);
                poseStack.rotate(Axis.YP.rotationDegrees(180));
                poseStack.rotate(Axis.XP.rotationDegrees(60));
            }
            for (int i = 0; i < shards.size(); i++) {
                poseStack.pushPose();
                ItemStack shard = shards.get(i);
                poseStack.translate((float) Math.sin(f * 0.15F + i * 1F) * 0.035F,
                        -(float) Math.cos(f * 0.15F + i * 1F) * 0.035F,
                        (float) Math.cos(f * 0.15F + i * 0.5F + Math.PI / 2F) * 0.025F);
                renderSubItem(collector, poseStack, shard, transformType,
                        transformType == ItemDisplayContext.GROUND ? lightCoords : 240, overlayCoords, level, arg.seed());
                poseStack.popPose();
            }
            poseStack.popPose();
        }
        if (itemStackIn.getItem() == AMItemRegistry.STINK_RAY.get()) {
            poseStack.translate(0.5F, 0.5f, 0.5f);
            ItemStack hand = new ItemStack(ItemStinkRay.isUsable(itemStackIn) ? AMItemRegistry.STINK_RAY_HAND.get()
                    : AMItemRegistry.STINK_RAY_EMPTY_HAND.get());
            ItemStack inventory = new ItemStack(
                    ItemStinkRay.isUsable(itemStackIn) ? AMItemRegistry.STINK_RAY_INVENTORY.get()
                            : AMItemRegistry.STINK_RAY_EMPTY_INVENTORY.get());
            if (isHandContext(transformType)) {
                renderSubItem(collector, poseStack, hand, transformType, lightCoords,
                        overlayCoords, level, arg.seed());
            } else {
                renderSubItem(collector, poseStack, inventory, transformType,
                        transformType == ItemDisplayContext.GROUND ? lightCoords : 240, overlayCoords, level, arg.seed());
            }
        }
        // End Pirate item rendering
        if (itemStackIn.getItem() == AMBlockRegistry.END_PIRATE_ANCHOR.get().asItem()) {
            poseStack.pushPose();
            poseStack.translate(1F, 0F, 0);
            poseStack.rotate(Axis.XP.rotationDegrees(-180));
            poseStack.scale(0.75F, 0.75F, 0.75F);
            ANCHOR_MODEL.animateStack(itemStackIn);
            submitModel(collector, poseStack, RenderTypes.entityCutout(ANCHOR_TEXTURE), ANCHOR_MODEL, lightCoords, overlayCoords);
            poseStack.popPose();
        }
        if (itemStackIn.getItem() == AMBlockRegistry.END_PIRATE_ANCHOR_WINCH.get().asItem()) {
            poseStack.pushPose();
            poseStack.translate(1, -1F, 0);
            poseStack.rotate(Axis.YP.rotationDegrees(-180));
            WINCH_MODEL.animateStack(itemStackIn);
            submitModel(collector, poseStack, RenderTypes.entityCutout(WINCH_TEXTURE), WINCH_MODEL, lightCoords, overlayCoords);
            poseStack.popPose();
        }
        if (itemStackIn.getItem() == AMBlockRegistry.END_PIRATE_SHIP_WHEEL.get().asItem()) {
            poseStack.pushPose();
            poseStack.rotate(Axis.XP.rotationDegrees(-90));
            poseStack.scale(0.8F, 0.8F, 0.8F);
            SHIP_WHEEL_MODEL.resetToDefaultPose();
            submitModel(collector, poseStack, RenderTypes.entityCutout(SHIP_WHEEL_TEXTURE), SHIP_WHEEL_MODEL, lightCoords, overlayCoords);
            poseStack.popPose();
        }
        if (itemStackIn.getItem() == AMItemRegistry.TAB_ICON.get()) {
            Entity fakeEntity = null;
            List<Pair<EntityType, Float>> mobIcons = AMMobIcons.getMobIcons();
            int entityIndex = (tick / 40) % (mobIcons.size());
            float scale = 1.0F;
            int flags = 0;
            if (level != null) {
                if (ItemTabIcon.hasCustomEntityDisplay(itemStackIn)) {
                    CompoundTag tag = itemStackIn.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
                    flags = tag.getIntOr("DisplayMobFlags", 0);
                    String index = ItemTabIcon.getCustomDisplayEntityString(itemStackIn);
                    EntityType<?> local = ItemTabIcon.getEntityType(tag);
                    scale = getScaleFor(local, mobIcons);
                    if (tag.getFloatOr("DisplayMobScale", 0F) > 0) {
                        scale = tag.getFloatOr("DisplayMobScale", 0F);
                    }
                    if (this.renderedEntites.get(index) == null && !blockedRenderEntities.contains(local)) {
                        try {
                            Entity entity = local.create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
                            if (entity instanceof EntityBlobfish) {
                                ((EntityBlobfish) entity).setDepressurized(true);
                            }
                            this.renderedEntites.put(local.getDescriptionId(), entity);
                            fakeEntity = entity;
                        } catch (Exception e) {
                            blockedRenderEntities.add(local);
                            AlexsMobs.LOGGER.error("Could not render item for entity: " + local);
                        }
                    } else {
                        fakeEntity = this.renderedEntites.get(local.getDescriptionId());
                    }
                } else {
                    EntityType<?> type = mobIcons.get(entityIndex).getFirst();
                    scale = mobIcons.get(entityIndex).getSecond();
                    if (type != null) {
                        if (this.renderedEntites.get(type.getDescriptionId()) == null
                                && !blockedRenderEntities.contains(type)) {
                            try {
                                Entity entity = type.create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
                                if (entity instanceof EntityBlobfish) {
                                    ((EntityBlobfish) entity).setDepressurized(true);
                                }
                                this.renderedEntites.put(type.getDescriptionId(), entity);
                                fakeEntity = entity;
                            } catch (Exception e) {
                                blockedRenderEntities.add(type);
                                AlexsMobs.LOGGER.error("Could not render item for entity: " + type);
                            }
                        } else {
                            fakeEntity = this.renderedEntites.get(type.getDescriptionId());
                        }
                    }
                }
            }

            if (fakeEntity instanceof EntityCockroach) {
                if (flags == 99) {
                    poseStack.translate(0, 0.25F, 0);
                    poseStack.rotate(Axis.XP.rotationDegrees(-80));
                    ((EntityCockroach) fakeEntity).setMaracas(true);
                } else {
                    ((EntityCockroach) fakeEntity).setMaracas(false);
                }
            }
            if (fakeEntity instanceof EntityElephant) {
                if (flags == 99) {
                    ((EntityElephant) fakeEntity).setTusked(true);
                    ((EntityElephant) fakeEntity).setColor(null);
                } else if (flags == 98) {
                    ((EntityElephant) fakeEntity).setTusked(false);
                    ((EntityElephant) fakeEntity).setColor(DyeColor.BROWN);
                } else {
                    ((EntityElephant) fakeEntity).setTusked(false);
                    ((EntityElephant) fakeEntity).setColor(null);
                }
            }
            if (fakeEntity instanceof EntityBaldEagle) {
                if (flags == 98) {
                    ((EntityBaldEagle) fakeEntity).setCap(true);
                } else {
                    ((EntityBaldEagle) fakeEntity).setCap(false);
                }
            }
            if (fakeEntity instanceof EntityVoidWorm) {
                poseStack.translate(0, 0.5F, 0);
            }
            if (fakeEntity instanceof EntityMimicOctopus) {
                poseStack.translate(0, 0.5F, 0);
            }
            if (fakeEntity instanceof EntityLaviathan) {
                RenderLaviathan.renderWithoutShaking = true;
                poseStack.translate(0, 0.3F, 0);
            }
            if (fakeEntity instanceof EntityCosmaw) {
                poseStack.translate(0, 0.2F, 0);
            }
            if (fakeEntity instanceof EntityGiantSquid) {
                poseStack.translate(0, 0.5F, 0.3F);
            }
            if (fakeEntity instanceof EntityUnderminer) {
                RenderUnderminer.renderWithPickaxe = true;
            }
            if (fakeEntity instanceof EntityMurmur) {
                RenderMurmurBody.renderWithHead = true;
                poseStack.translate(0, -0.2F, 0);
            }
            if (fakeEntity != null) {
                // 26.4 exposes no raw mouse position outside GuiGraphicsExtractor; the tab icon
                // entity no longer follows the cursor in GUI contexts.
                double mouseX = 0;
                double mouseY = 0;
                poseStack.translate(0.5F, 0F, 0);
                poseStack.rotate(Axis.XP.rotationDegrees(180F));
                poseStack.rotate(Axis.YP.rotationDegrees(180F));
                if (transformType != ItemDisplayContext.GUI) {
                    mouseX = 0;
                    mouseY = 0;
                }
                try {
                    drawEntityOnScreen(collector, poseStack, 0, 0, scale, true, 0, -45, 0, (float) mouseX, (float) mouseY,
                            fakeEntity);
                } catch (Exception e) {

                }
            }
            if (fakeEntity instanceof EntityLaviathan) {
                RenderLaviathan.renderWithoutShaking = false;
            }
            if (fakeEntity instanceof EntityUnderminer) {
                RenderUnderminer.renderWithPickaxe = false;
            }
            if (fakeEntity instanceof EntityMurmur) {
                RenderMurmurBody.renderWithHead = false;
            }
        }
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<AMItemstackRenderer.Args> {
        public static final MapCodec<AMItemstackRenderer.Unbaked> MAP_CODEC = MapCodec.unit(AMItemstackRenderer.Unbaked::new);

        @Override
        public MapCodec<AMItemstackRenderer.Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public AMItemstackRenderer bake(SpecialModelRenderer.BakingContext context) {
            return new AMItemstackRenderer();
        }
    }
}
