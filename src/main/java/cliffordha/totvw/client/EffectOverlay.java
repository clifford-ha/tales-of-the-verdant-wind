package cliffordha.totvw.client;

import cliffordha.totvw.attachment.AttachmentUtil;
import cliffordha.totvw.attachment.ColorFade;
import cliffordha.totvw.config.VWConfig;
import cliffordha.totvw.registry.VWBlocks;
import cliffordha.totvw.registry.VWColors;
import cliffordha.totvw.registry.VWEffects;
import cliffordha.totvw.attachment.entity.PlayerAttachment;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;

import static cliffordha.totvw.TOTVW.registerID;

public final class EffectOverlay {
    private static final Identifier WAKING_FOG_OVERLAY = registerID("waking_fog_overlay");
    private static final Identifier VERIXIUM_FLUID_OVERLAY = registerID("verixium_fluid_overlay");
    private static final Identifier BLOODLUST_OVERLAY = registerID("bloodlust_overlay");
    private static final Identifier PARALYZE_OVERLAY = registerID("paralyze_overlay");
    private static final Identifier TOP_LAYER_OVERLAY = registerID("top_layer_overlay");

    private static final float BLOODLUST_PULSE_SPEED_MS = (float) (Math.PI * 2.0 / 2000.0);

    public static void register() {
        HudElementRegistry.addFirst(TOP_LAYER_OVERLAY, EffectOverlay::topLayerOverlay);
        HudElementRegistry.attachElementAfter(TOP_LAYER_OVERLAY, BLOODLUST_OVERLAY, EffectOverlay::bloodlustOverlay);
        HudElementRegistry.attachElementAfter(BLOODLUST_OVERLAY, PARALYZE_OVERLAY, EffectOverlay::paralyzeOverlay);
        HudElementRegistry.attachElementAfter(PARALYZE_OVERLAY, WAKING_FOG_OVERLAY, EffectOverlay::wakingFogOverlay);
        HudElementRegistry.attachElementAfter(WAKING_FOG_OVERLAY, VERIXIUM_FLUID_OVERLAY, EffectOverlay::verixiumFluidOverlay);
    }

    private static void topLayerOverlay(GuiGraphicsExtractor graphics) {
        if (player() == null || overlaysDisabled()) return;

        ColorFade fade = player().getAttachedOrElse(PlayerAttachment.COLOR_FADE, ColorFade.NONE);
        if (fade != ColorFade.NONE) {
            graphics.fill(
                    0, 0,
                    getWidth(), getHeight(),
                    ARGB.color(fade.opacity(), fade.color())
            );

            fade = player().getAttachedOrElse(PlayerAttachment.COLOR_FADE, ColorFade.NONE);
            if (fade != ColorFade.NONE) {
                player().setAttached(PlayerAttachment.COLOR_FADE, fade.type() == ColorFade.FADE.OUT ? fade.decrementOpacity() : fade.incrementOpacity());
            }
            if (fade.type() == ColorFade.FADE.IN) {
                if (fade.opacity() >= 1.0f) {
                    player().setAttached(PlayerAttachment.COLOR_FADE, ColorFade.FADE_OUT);
                }
            } else if (fade.type() == ColorFade.FADE.OUT) {
                if (fade.opacity() <= 0.0f) {
                    AttachmentUtil.removeIf(player(), PlayerAttachment.COLOR_FADE);
                }
            }
        }
    }

    private static void wakingFogOverlay(GuiGraphicsExtractor graphics) {
        if (level() == null || player() == null) return;
        float strength = player().getAttachedOrElse(PlayerAttachment.WAKING_FOG_STRENGTH, 0.0f);
        if (strength > 0) {
            graphics.fill(
                    0, 0,
                    getWidth(), getHeight(),
                    ARGB.color(strength, 0xF2F8F7)
            );
        }
    }

    private static void verixiumFluidOverlay(GuiGraphicsExtractor graphics) {
        if (level() == null || player() == null) return;

        BlockPos pos = Minecraft.getInstance().gameRenderer.mainCamera().blockPosition();
        if (level().getBlockState(pos).is(VWBlocks.VERIXIUM_FLUID)) {
            graphics.fill(0, 0, getWidth(), getHeight(), ARGB.color(0.4f, VWColors.VERDANT_WIND));
        }
    }

    private static int getWidth() {return Minecraft.getInstance().getWindow().getGuiScaledWidth();}
    private static int getHeight() {return Minecraft.getInstance().getWindow().getGuiScaledHeight();}

    private static void paralyzeOverlay(GuiGraphicsExtractor graphics) {
        if (overlaysDisabled()) return;
        if (player() == null) return;
        if (notSurvival()) return;

        if (player().hasEffect(VWEffects.PARALYZE)) {
            graphics.fill(0, 0, getWidth(), getHeight(), ARGB.color(0.75f, 0x000000));
        }
    }

    private static void bloodlustOverlay(GuiGraphicsExtractor graphics) {
        if (!allowBloodlustOverlay()) return;
        if (player() == null) return;
        if (notSurvival()) return;

        if (player().hasEffect(VWEffects.BLOODLUST)) {
            var playerHealth = player().getHealth();
            float alpha = getAlpha(playerHealth);
            int a = (int) (alpha * 255) & 0xFF;

            graphics.fill(0, 0, getWidth(), getHeight(), ARGB.color(a, VWColors.BLOODLUST));
        }
    }

    private static float getAlpha(float playerHealth) {
        var playerMaxHealth = player().getMaxHealth();

        float max;
        if (playerHealth <= playerMaxHealth * 0.2) {
            max = 0.55f;
        } else if (playerHealth <= playerMaxHealth * 0.35) {
            max = 0.40f;
        } else if (playerHealth <= playerMaxHealth * 0.5) {
            max = 0.25f;
        } else if (playerHealth <= playerMaxHealth * 0.75) {
            max = 0.15f;
        } else {
            max = 0.2f;
        }

        float sine = Mth.sin(Util.getMillis() * BLOODLUST_PULSE_SPEED_MS);
        float t = sine * 0.5f + 0.5f;
        return Mth.lerp(t, 0, max);
    }
    private static boolean overlaysDisabled() {
        return !VWConfig.get().CLIENT_ALLOW_EFFECT_OVERLAYS;
    }
    private static boolean allowBloodlustOverlay() {
        if (overlaysDisabled()) return false;
        return VWConfig.get().CLIENT_BLOODLUST_EFFECT_OVERLAY;
    }
    private static Player player() {
        return Minecraft.getInstance().player;
    }
    private static ClientLevel level() {
        try {
            return Minecraft.getInstance().level;
        } catch (Exception e) {
            return null;
        }
    }
    private static boolean notSurvival() {
        return player().isCreative() || player().isSpectator();
    }
}