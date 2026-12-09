package com.github.alexthe666.alexsmobs.client.render;

import com.github.alexthe666.alexsmobs.AlexsMobs;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/**
 * Render type accessors for Alex's Mobs.
 * <p>
 * Minecraft 26.4 replaced the {@code RenderStateShard}/{@code RenderType.CompositeState} API with the
 * pipeline based {@link RenderTypes} API. The custom shader states used by the 1.20.1 port cannot be
 * reproduced verbatim, so the helpers below delegate to the closest stock entity render types. The
 * rainbow/static jelly overlays lose their animated texture matrix but keep their own textures.
 */
public final class AMRenderTypes {

    public static final Identifier STATIC_TEXTURE = Identifier.parse("alexsmobs:textures/static.png");

    private static final Identifier RAINBOW_GLINT_TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_rainbow.png");
    private static final Identifier TRANS_GLINT_TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_trans.png");
    private static final Identifier NONBI_GLINT_TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_nonbi.png");
    private static final Identifier BI_GLINT_TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_bi.png");
    private static final Identifier ACE_GLINT_TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_ace.png");
    private static final Identifier BRAZIL_GLINT_TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_brazil.png");
    private static final Identifier WEEZER_GLINT_TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/rainbow_jelly_overlays/glint_weezer.png");
    private static final Identifier SUNBIRD_SHINE_TEXTURE = Identifier
            .parse("alexsmobs:textures/entity/sunbird_shine.png");
    private static final Identifier SKULK_BOOM_TEXTURE = Identifier
            .parse("alexsmobs:textures/particle/skulk_boom.png");

    public static final RenderType COMBJELLY_RAINBOW_GLINT = RenderTypes.entityTranslucentEmissive(RAINBOW_GLINT_TEXTURE);
    public static final RenderType RAINBOW_GLINT = RenderTypes.entityTranslucentEmissive(RAINBOW_GLINT_TEXTURE);
    public static final RenderType TRANS_GLINT = RenderTypes.entityTranslucentEmissive(TRANS_GLINT_TEXTURE);
    public static final RenderType NONBI_GLINT = RenderTypes.entityTranslucentEmissive(NONBI_GLINT_TEXTURE);
    public static final RenderType BI_GLINT = RenderTypes.entityTranslucentEmissive(BI_GLINT_TEXTURE);
    public static final RenderType ACE_GLINT = RenderTypes.entityTranslucentEmissive(ACE_GLINT_TEXTURE);
    public static final RenderType BRAZIL_GLINT = RenderTypes.entityTranslucentEmissive(BRAZIL_GLINT_TEXTURE);
    public static final RenderType WEEZER_GLINT = RenderTypes.entityTranslucentEmissive(WEEZER_GLINT_TEXTURE);
    public static final RenderType STATIC_PORTAL = RenderTypes.entityTranslucentEmissive(STATIC_TEXTURE);
    public static final RenderType STATIC_PARTICLE = RenderTypes.entityTranslucentEmissive(STATIC_TEXTURE);
    public static final RenderType STATIC_ENTITY = RenderTypes.entityTranslucentEmissive(STATIC_TEXTURE);
    public static final RenderType VOID_WORM_PORTAL_OVERLAY = RenderTypes.endPortal();

    private static boolean encounteredMultiConsumerError = false;

    private AMRenderTypes() {
    }

    public static RenderType entityCutoutNoCull(Identifier texture) {
        return RenderTypes.entityCutout(texture, true);
    }

    public static RenderType entityTranslucent(Identifier texture) {
        return RenderTypes.entityTranslucent(texture, true);
    }

    public static RenderType getTransparentMimicube(Identifier texture) {
        return RenderTypes.entityTranslucent(texture, true);
    }

    public static RenderType getEyesFlickering(Identifier texture, float lightLevel) {
        return RenderTypes.eyes(texture);
    }

    public static RenderType getFullBright(Identifier texture) {
        return RenderTypes.entityTranslucentEmissive(texture);
    }

    public static RenderType getFreddy(Identifier texture) {
        return RenderTypes.entityTranslucentCull(texture);
    }

    public static RenderType getFrilledSharkTeeth(Identifier texture) {
        return RenderTypes.entityTranslucentCull(texture);
    }

    public static RenderType getEyesNoCull(Identifier texture) {
        return RenderTypes.eyes(texture);
    }

    public static RenderType getSpectreBones(Identifier texture) {
        return RenderTypes.eyes(texture);
    }

    public static RenderType getGhost(Identifier texture) {
        return RenderTypes.eyes(texture);
    }

    public static RenderType getEyesAlphaEnabled(Identifier texture) {
        return RenderTypes.eyes(texture);
    }

    public static RenderType getEyesNoFog(Identifier texture) {
        return RenderTypes.eyes(texture);
    }

    public static RenderType getSunbirdShine() {
        return RenderTypes.entityTranslucentEmissive(SUNBIRD_SHINE_TEXTURE);
    }

    public static RenderType getSkulkBoom() {
        return RenderTypes.energySwirl(SKULK_BOOM_TEXTURE, 0.0F, 0.0F);
    }

    public static RenderType getUnderminer(Identifier texture) {
        return RenderTypes.energySwirl(texture, 0.0F, 0.0F);
    }

    public static RenderType getGhostPickaxe(Identifier texture) {
        return RenderTypes.entityTranslucentCull(texture);
    }

    public static RenderType getGhostCrumbling(Identifier texture) {
        return RenderTypes.crumbling(texture);
    }

    public static RenderType getFarseerBeam() {
        return RenderTypes.energySwirl(STATIC_TEXTURE, 0.0F, 0.0F);
    }

    /**
     * 26.4 removed {@code VertexMultiConsumer}. Render layers that previously merged two buffers now
     * receive the overlay buffer only; the base model pass still draws the primary texture.
     */
    public static VertexConsumer createMergedVertexConsumer(VertexConsumer consumer1, VertexConsumer consumer2) {
        if (!encounteredMultiConsumerError) {
            AlexsMobs.LOGGER.warn(
                    "Merged vertex consumers are not available on 26.4; using the overlay buffer only. This warning will only display once.");
            encounteredMultiConsumerError = true;
        }
        return consumer2;
    }
}
