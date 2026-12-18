package net.mcreator.shaders;

import net.mcreator.shaders.init.ShadersModMobEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import com.mojang.blaze3d.shaders.Uniform;

import java.util.List;
import java.util.Map;

public final class ShaderController {
    private static final ResourceLocation COMPOSITE_SHADER =
        new ResourceLocation(ShadersMod.MODID, "shaders/post/combinados.json");

    private static ResourceLocation activeShader;
    private static MobEffect activeEffect;

    private static final int ABSORPTION_ANIMATION_TICKS = 160;
    private static final int RUGIDO_FADE_TICKS = 12;
    private static final int REALIDADES_INTRO_TICKS = 24;
    private static final int REALIDADES_OUTRO_TICKS = 40;
    private static final int SANGRE_FADE_IN_TICKS = 20;
    private static final int SANGRE_FADE_OUT_TICKS = 40;
    private static final int STARWARS_FADE_OUT_TICKS = 20;
    private static final int DORMIR_OUTRO_TICKS = 40;

    private static boolean wasAbsorcionActive;
    private static boolean wasViajeActive;
    private static boolean viajeOutroActive;
    private static boolean wasStarwarsViajeActive;
    private static boolean wasSangreActive;
    private static boolean sangreOutroActive;
    private static boolean wasDormirActive;

    private static long absorptionStartGameTime;
    private static long realidadesStartGameTime;
    private static long realidadesOutroStartGameTime;
    private static long starwarsViajeStartGameTime;
    private static long sangreStartGameTime;
    private static long sangreOutroStartGameTime;
    private static long dormirStartGameTime;
    private static int absorptionTotalTicks = 1;
    private static int realidadesTotalTicks = 1;
    private static int realidadesLastDuration;
    private static int realidadesOutroDuration = 1;
    private static float realidadesLastFade;
    private static float realidadesOutroStartFade;
    private static int starwarsViajeTotalTicks = 1;
    private static int sangreTotalTicks = 1;

    private static boolean hasPreviousCamera;
    private static float previousCameraYaw;
    private static float previousCameraPitch;
    private static Vec3 previousCameraPosition;
    private static float motionBlurX;
    private static float motionBlurY;
    private static float motionBlurZoom;

    // The command-triggered earthquake is client-side visual state, not a MobEffect.
    private static int commandTerremotoTicksRemaining;
    private static boolean commandTerremotoActive;

    // These effects use Minecraft's original Super Secret Settings post-processors.
    // Effects created for ShaderMod use the compositing chain below so they can stack.
    private static final List<Map.Entry<MobEffect, ResourceLocation>> VANILLA_SHADERS = List.of(
        Map.entry(ShadersModMobEffects.NOTCH.get(), vanilla("notch")),
        Map.entry(ShadersModMobEffects.FXAA.get(), vanilla("fxaa")),
        Map.entry(ShadersModMobEffects.ART.get(), vanilla("art")),
        Map.entry(ShadersModMobEffects.BUMPY.get(), vanilla("bumpy")),
        Map.entry(ShadersModMobEffects.BLOBS2.get(), vanilla("blobs2")),
        Map.entry(ShadersModMobEffects.PENCIL.get(), vanilla("pencil")),
        Map.entry(ShadersModMobEffects.COLOR_CONVOLVE.get(), vanilla("color_convolve")),
        Map.entry(ShadersModMobEffects.DECONVERGE.get(), vanilla("deconverge")),
        Map.entry(ShadersModMobEffects.FLIP.get(), vanilla("flip")),
        Map.entry(ShadersModMobEffects.ENDER_MAN_VISION.get(), vanilla("invert")),
        Map.entry(ShadersModMobEffects.NTSC.get(), vanilla("ntsc")),
        Map.entry(ShadersModMobEffects.OUTLINE.get(), vanilla("outline")),
        Map.entry(ShadersModMobEffects.PHOSPHOR.get(), vanilla("phosphor")),
        Map.entry(ShadersModMobEffects.SOBEL.get(), vanilla("sobel")),
        Map.entry(ShadersModMobEffects.BITS.get(), vanilla("bits")),
        Map.entry(ShadersModMobEffects.DESATURATE.get(), vanilla("desaturate")),
        Map.entry(ShadersModMobEffects.GREEN.get(), vanilla("green")),
        Map.entry(ShadersModMobEffects.BLUR.get(), vanilla("blur")),
        Map.entry(ShadersModMobEffects.WOBBLE.get(), vanilla("wobble")),
        Map.entry(ShadersModMobEffects.BLOBS.get(), vanilla("blobs")),
        Map.entry(ShadersModMobEffects.ANTIALIAS.get(), vanilla("antialias")),
        Map.entry(ShadersModMobEffects.CREEPER_VISION.get(), vanilla("creeper")),
        Map.entry(ShadersModMobEffects.SPIDER_VISION.get(), vanilla("spider")),
        Map.entry(ShadersModMobEffects.SCAN_PINCUSHION.get(), vanilla("scan_pincushion"))
    );

    // The new cinematic filters and the ShaderMod-created effects all share one shader.
    private static final List<MobEffect> COMPOSITE_EFFECTS = List.of(
        ShadersModMobEffects.ABSORCION.get(),
        ShadersModMobEffects.GREEN_GLOW.get(),
        ShadersModMobEffects.RED_GLOW.get(),
        ShadersModMobEffects.RED_FILTER.get(),
        ShadersModMobEffects.RUGIDO.get(),
        ShadersModMobEffects.GLITCH.get(),
        ShadersModMobEffects.TERREMOTO.get(),
        ShadersModMobEffects.TERREMOTO_PRUEBA.get(),
        ShadersModMobEffects.VIAJE_REALIDADES.get(),
        ShadersModMobEffects.CINE.get(),
        ShadersModMobEffects.VHS.get(),
        ShadersModMobEffects.SANGRE.get(),
        ShadersModMobEffects.DORMIR.get(),
        ShadersModMobEffects.COMIC.get(),
        ShadersModMobEffects.STARWARS_VIAJE.get(),
        ShadersModMobEffects.ELECTRIFICADO.get(),
        ShadersModMobEffects.MOTION_BLUR.get()
    );

    private ShaderController() {}

    public static void triggerTerremoto(int durationTicks) {
        commandTerremotoTicksRemaining = Math.max(
            commandTerremotoTicksRemaining,
            Math.max(1, Math.min(1200, durationTicks))
        );
    }

    private static ResourceLocation vanilla(String path) {
        return new ResourceLocation("minecraft", "shaders/post/" + path + ".json");
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            resetTracking();
            shutdown(mc);
            return;
        }

        commandTerremotoActive = commandTerremotoTicksRemaining > 0;
        if (commandTerremotoTicksRemaining > 0) {
            commandTerremotoTicksRemaining--;
        }

        updateEffectTiming(mc);

        boolean menteActive = mc.player.hasEffect(ShadersModMobEffects.MENTE.get());
        MobEffect compositeEffect = firstActiveCompositeEffect(mc);
        int activeVanillaCount = countActiveVanillaEffects(mc);
        // Wobble is normally a vanilla post-chain. When Rugido is also active,
        // force both through the shared compositor so neither effect replaces the other.
        boolean wobbleAndRugido = mc.player.hasEffect(ShadersModMobEffects.WOBBLE.get())
            && mc.player.hasEffect(ShadersModMobEffects.RUGIDO.get());
        boolean compositeActive = compositeEffect != null || sangreOutroActive || viajeOutroActive
            || commandTerremotoActive || wobbleAndRugido || activeVanillaCount > 1
            || (menteActive && activeVanillaCount > 0);

        MobEffect requested = null;
        ResourceLocation shader = null;

        if (compositeActive) {
            requested = compositeEffect != null ? compositeEffect
                : (commandTerremotoActive ? ShadersModMobEffects.TERREMOTO.get()
                    : (viajeOutroActive ? ShadersModMobEffects.VIAJE_REALIDADES.get()
                        : (sangreOutroActive ? ShadersModMobEffects.SANGRE.get()
                            : firstActiveVanillaEffect(mc))));
            if (requested == null) requested = ShadersModMobEffects.DORMIR.get();
            shader = COMPOSITE_SHADER;
        } else if (menteActive) {
            // Mente itself darkens the level before entities render, so it needs no post-chain.
            shutdown(mc);
            return;
        } else {
            for (Map.Entry<MobEffect, ResourceLocation> entry : VANILLA_SHADERS) {
                if (mc.player.hasEffect(entry.getKey())) {
                    requested = entry.getKey();
                    shader = entry.getValue();
                    break;
                }
            }
        }

        if (requested == null || shader == null) {
            shutdown(mc);
            return;
        }

        // Adding or removing a composite effect only changes uniforms. Do not reload the
        // post-chain while one of its other effects is still active.
        // Minecraft can discard its post-chain when the pause screen closes or the renderer reloads.
        // Do not trust activeShader alone; verify that the actual chain still exists.
        boolean shaderMissing = mc.gameRenderer.currentEffect() == null;
        if (activeShader == null || !shader.equals(activeShader) || shaderMissing) {
            shutdown(mc);
            try {
                mc.gameRenderer.loadEffect(shader);
                activeShader = shader;
                activeEffect = requested;
            } catch (RuntimeException ex) {
                activeShader = null;
                activeEffect = null;
                System.err.println("[ShaderMod] Failed to load shader " + shader + ": " + ex);
                return;
            }
        } else {
            activeEffect = requested;
        }

        if (COMPOSITE_SHADER.equals(activeShader)) {
            updateCompositeFrame(false);
        }
    }

    private static void updateEffectTiming(Minecraft mc) {
        long gameTime = mc.level.getGameTime();

        MobEffectInstance absorption = mc.player.getEffect(ShadersModMobEffects.ABSORCION.get());
        boolean absorptionActive = absorption != null;
        if (absorptionActive && !wasAbsorcionActive) {
            absorptionStartGameTime = gameTime;
            absorptionTotalTicks = Math.max(1, absorption.getDuration());
        }
        wasAbsorcionActive = absorptionActive;

        MobEffectInstance viaje = mc.player.getEffect(ShadersModMobEffects.VIAJE_REALIDADES.get());
        boolean viajeActive = viaje != null;
        if (viajeActive && !wasViajeActive) {
            realidadesStartGameTime = gameTime;
            realidadesTotalTicks = Math.max(1, viaje.getDuration());
            realidadesLastDuration = viaje.getDuration();
            realidadesLastFade = 0.0F;
            realidadesOutroStartFade = 0.0F;
            viajeOutroActive = false;
        } else if (viajeActive) {
            realidadesLastDuration = viaje.getDuration();
        } else if (wasViajeActive) {
            // Preserve the last rendered opacity when the effect is removed, including
            // its final natural tick, so the compositor never drops the transition abruptly.
            if (realidadesLastDuration > 0 && realidadesLastFade > 0.001F) {
                realidadesOutroDuration = Math.max(1,
                    Math.min(realidadesOutroDurationTicks(), realidadesLastDuration));
                realidadesOutroStartGameTime = gameTime;
                realidadesOutroStartFade = realidadesLastFade;
                viajeOutroActive = true;
            }
            realidadesLastDuration = 0;
        }
        if (viajeOutroActive
                && gameTime - realidadesOutroStartGameTime >= realidadesOutroDuration) {
            viajeOutroActive = false;
            realidadesOutroStartFade = 0.0F;
            realidadesLastFade = 0.0F;
        }
        wasViajeActive = viajeActive;

        MobEffectInstance starwarsViaje = mc.player.getEffect(ShadersModMobEffects.STARWARS_VIAJE.get());
        boolean starwarsViajeActive = starwarsViaje != null;
        if (starwarsViajeActive && !wasStarwarsViajeActive) {
            starwarsViajeStartGameTime = gameTime;
            starwarsViajeTotalTicks = Math.max(1, starwarsViaje.getDuration());
        }
        wasStarwarsViajeActive = starwarsViajeActive;

        MobEffectInstance sangre = mc.player.getEffect(ShadersModMobEffects.SANGRE.get());
        boolean sangreActive = sangre != null;
        if (sangreActive && !wasSangreActive) {
            sangreStartGameTime = gameTime;
            sangreTotalTicks = Math.max(1, sangre.getDuration());
            sangreOutroActive = false;
        } else if (!sangreActive && wasSangreActive) {
            sangreOutroActive = true;
            sangreOutroStartGameTime = gameTime;
        }
        if (sangreOutroActive && gameTime - sangreOutroStartGameTime >= SANGRE_FADE_OUT_TICKS) {
            sangreOutroActive = false;
        }
        wasSangreActive = sangreActive;

        MobEffectInstance dormir = mc.player.getEffect(ShadersModMobEffects.DORMIR.get());
        boolean dormirActive = dormir != null;
        if (dormirActive && !wasDormirActive) {
            dormirStartGameTime = gameTime;
        }
        wasDormirActive = dormirActive;
    }

    private static MobEffect firstActiveCompositeEffect(Minecraft mc) {
        for (MobEffect effect : COMPOSITE_EFFECTS) {
            if (mc.player.hasEffect(effect)) {
                return effect;
            }
        }
        return null;
    }

    private static int countActiveVanillaEffects(Minecraft mc) {
        int count = 0;
        for (Map.Entry<MobEffect, ResourceLocation> entry : VANILLA_SHADERS) {
            if (mc.player.hasEffect(entry.getKey())) {
                count++;
            }
        }
        return count;
    }

    private static MobEffect firstActiveVanillaEffect(Minecraft mc) {
        for (Map.Entry<MobEffect, ResourceLocation> entry : VANILLA_SHADERS) {
            if (mc.player.hasEffect(entry.getKey())) {
                return entry.getKey();
            }
        }
        return null;
    }

    public static void updateCompositeFrame() {
        updateCompositeFrame(true);
    }

    private static void updateCompositeFrame(boolean updateCameraMotion) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !COMPOSITE_SHADER.equals(activeShader)) return;
        PostChain chain = mc.gameRenderer.currentEffect();
        if (chain == null) return;

        double gameTicks = mc.level.getGameTime() + mc.getFrameTime();
        float shaderTime = (float) (gameTicks / 20.0);

        updateMotionBlur(mc, mc.player.hasEffect(ShadersModMobEffects.MOTION_BLUR.get()), updateCameraMotion);

        MobEffectInstance absorption = mc.player.getEffect(ShadersModMobEffects.ABSORCION.get());
        int absorptionAnimationTicks = Math.max(1, Math.min(ABSORPTION_ANIMATION_TICKS, absorptionTotalTicks));
        float absorptionProgress = absorption == null ? 0.0F
            : clamp((float) ((gameTicks - absorptionStartGameTime) / absorptionAnimationTicks));

        MobEffectInstance rugido = mc.player.getEffect(ShadersModMobEffects.RUGIDO.get());
        float rugidoProgress = rugido == null ? 0.0F
            : clamp(rugido.getDuration() / (float) RUGIDO_FADE_TICKS);

        MobEffectInstance terremoto = mc.player.getEffect(ShadersModMobEffects.TERREMOTO.get());
        float terremotoStrength = terremoto == null ? 1.0F
            : Math.max(1.0F, Math.min(10.0F, terremoto.getAmplifier() + 1.0F));

        MobEffectInstance terremotoPrueba = mc.player.getEffect(ShadersModMobEffects.TERREMOTO_PRUEBA.get());
        float terremotoPruebaStrength = terremotoPrueba == null ? 1.0F
            : Math.max(1.0F, Math.min(10.0F, terremotoPrueba.getAmplifier() + 1.0F));

        MobEffectInstance viaje = mc.player.getEffect(ShadersModMobEffects.VIAJE_REALIDADES.get());
        float viajeProgress = viaje == null ? (viajeOutroActive ? 1.0F : 0.0F)
            : clamp((float) ((gameTicks - realidadesStartGameTime) / realidadesIntroDurationTicks()));
        float viajeFade;
        if (viaje != null) {
            float viajeFadeOut = clamp(viaje.getDuration() / (float) realidadesOutroDurationTicks());
            viajeFade = Math.min(viajeProgress, viajeFadeOut);
            realidadesLastFade = viajeFade;
        } else if (viajeOutroActive) {
            float outroProgress = clamp((float) (gameTicks - realidadesOutroStartGameTime)
                / Math.max(1, realidadesOutroDuration));
            viajeFade = realidadesOutroStartFade * (1.0F - outroProgress);
            realidadesLastFade = viajeFade;
        } else {
            viajeFade = 0.0F;
            realidadesLastFade = 0.0F;
        }

        MobEffectInstance starwarsViaje = mc.player.getEffect(ShadersModMobEffects.STARWARS_VIAJE.get());
        // The first level keeps the normal pace; every higher level speeds up the transition and trails.
        float starwarsSpeed = starwarsViaje == null ? 1.0F
            : Math.min(4.0F, 1.0F + starwarsViaje.getAmplifier() * 0.5F);
        float starwarsViajeProgress = starwarsViaje == null ? 0.0F
            : clamp((float) ((gameTicks - starwarsViajeStartGameTime) * starwarsSpeed
                / Math.max(1, starwarsViajeTotalTicks)));
        // Fade out during the final second of the potion, based on real remaining duration.
        float starwarsFade = starwarsViaje == null ? 0.0F
            : clamp(starwarsViaje.getDuration() / (float) STARWARS_FADE_OUT_TICKS);

        MobEffectInstance sangre = mc.player.getEffect(ShadersModMobEffects.SANGRE.get());
        float sangreElapsed = (float) (gameTicks - sangreStartGameTime);
        float sangreProgress = sangre != null
            ? clamp(sangreElapsed / sangreTotalTicks)
            : (sangreOutroActive ? 1.0F : 0.0F);
        float sangreFadeIn = clamp(sangreElapsed / SANGRE_FADE_IN_TICKS);
        float sangreFadeOut = sangre != null ? 1.0F
            : (sangreOutroActive
                ? 1.0F - clamp((float) (gameTicks - sangreOutroStartGameTime) / SANGRE_FADE_OUT_TICKS)
                : 0.0F);
        float sangreFade = sangreFadeIn * sangreFadeOut;

        MobEffectInstance dormir = mc.player.getEffect(ShadersModMobEffects.DORMIR.get());
        float dormirProgress = dormir == null ? 8.0F
            : Math.min(8.0F, (float) ((gameTicks - dormirStartGameTime) / 20.0));
        // Start reopening during the final two seconds, before the status effect expires.
        float dormirOutro = dormir != null && dormir.getDuration() <= DORMIR_OUTRO_TICKS
            ? clamp(1.0F - dormir.getDuration() / (float) DORMIR_OUTRO_TICKS)
            : 0.0F;

        for (PostPass pass : chain.passes) {
            set(pass, "Mode", 18.0F);
            set(pass, "ShaderTime", shaderTime);
            set(pass, "UseAbsorcion", has(mc, ShadersModMobEffects.ABSORCION.get()));
            set(pass, "UseGreenGlow", has(mc, ShadersModMobEffects.GREEN_GLOW.get()));
            set(pass, "UseRedGlow", has(mc, ShadersModMobEffects.RED_GLOW.get()));
            set(pass, "UseRedFilter", has(mc, ShadersModMobEffects.RED_FILTER.get()));
            set(pass, "UseRugido", has(mc, ShadersModMobEffects.RUGIDO.get()));
            set(pass, "UseGlitch", has(mc, ShadersModMobEffects.GLITCH.get()));
            set(pass, "UseTerremoto",
                has(mc, ShadersModMobEffects.TERREMOTO.get()) > 0.5F || commandTerremotoActive ? 1.0F : 0.0F);
            set(pass, "UseTerremotoPrueba", has(mc, ShadersModMobEffects.TERREMOTO_PRUEBA.get()));
            set(pass, "UseViaje", viaje != null || viajeOutroActive ? 1.0F : 0.0F);
            set(pass, "UseCine", has(mc, ShadersModMobEffects.CINE.get()));
            set(pass, "UseVHS", has(mc, ShadersModMobEffects.VHS.get()));
            set(pass, "UseSangre", sangre != null || sangreOutroActive ? 1.0F : 0.0F);
            set(pass, "UseDormir", dormir != null ? 1.0F : 0.0F);
            set(pass, "UseComic", has(mc, ShadersModMobEffects.COMIC.get()));
            set(pass, "UseStarwarsViaje", has(mc, ShadersModMobEffects.STARWARS_VIAJE.get()));
            set(pass, "UseElectrificado", has(mc, ShadersModMobEffects.ELECTRIFICADO.get()));
            set(pass, "UseMotionBlur", has(mc, ShadersModMobEffects.MOTION_BLUR.get()));
            set(pass, "MotionBlurX", motionBlurX);
            set(pass, "MotionBlurY", motionBlurY);
            set(pass, "MotionBlurZoom", motionBlurZoom);

            set(pass, "UseNotch", has(mc, ShadersModMobEffects.NOTCH.get()));
            set(pass, "UseFxaa", has(mc, ShadersModMobEffects.FXAA.get()));
            set(pass, "UseArt", has(mc, ShadersModMobEffects.ART.get()));
            set(pass, "UseBumpy", has(mc, ShadersModMobEffects.BUMPY.get()));
            set(pass, "UseBlobs2", has(mc, ShadersModMobEffects.BLOBS2.get()));
            set(pass, "UsePencil", has(mc, ShadersModMobEffects.PENCIL.get()));
            set(pass, "UseColorConvolve", has(mc, ShadersModMobEffects.COLOR_CONVOLVE.get()));
            set(pass, "UseDeconverge", has(mc, ShadersModMobEffects.DECONVERGE.get()));
            set(pass, "UseFlip", has(mc, ShadersModMobEffects.FLIP.get()));
            set(pass, "UseEndermanVision", has(mc, ShadersModMobEffects.ENDER_MAN_VISION.get()));
            set(pass, "UseNtsc", has(mc, ShadersModMobEffects.NTSC.get()));
            set(pass, "UseOutline", has(mc, ShadersModMobEffects.OUTLINE.get()));
            set(pass, "UsePhosphor", has(mc, ShadersModMobEffects.PHOSPHOR.get()));
            set(pass, "UseSobel", has(mc, ShadersModMobEffects.SOBEL.get()));
            set(pass, "UseBits", has(mc, ShadersModMobEffects.BITS.get()));
            set(pass, "UseDesaturate", has(mc, ShadersModMobEffects.DESATURATE.get()));
            set(pass, "UseGreen", has(mc, ShadersModMobEffects.GREEN.get()));
            set(pass, "UseBlur", has(mc, ShadersModMobEffects.BLUR.get()));
            set(pass, "UseWobble", has(mc, ShadersModMobEffects.WOBBLE.get()));
            set(pass, "UseBlobs", has(mc, ShadersModMobEffects.BLOBS.get()));
            set(pass, "UseAntialias", has(mc, ShadersModMobEffects.ANTIALIAS.get()));
            set(pass, "UseCreeperVision", has(mc, ShadersModMobEffects.CREEPER_VISION.get()));
            set(pass, "UseSpiderVision", has(mc, ShadersModMobEffects.SPIDER_VISION.get()));
            set(pass, "UseScanPincushion", has(mc, ShadersModMobEffects.SCAN_PINCUSHION.get()));

            set(pass, "AbsorcionProgress", absorptionProgress);
            set(pass, "RugidoProgress", rugidoProgress);
            set(pass, "TerremotoStrength", terremotoStrength);
            set(pass, "TerremotoPruebaStrength", terremotoPruebaStrength);
            set(pass, "ViajeProgress", viajeProgress);
            set(pass, "ViajeFade", viajeFade);
            set(pass, "StarwarsProgress", starwarsViajeProgress);
            set(pass, "StarwarsSpeed", starwarsSpeed);
            set(pass, "StarwarsFade", starwarsFade);
            set(pass, "SangreProgress", sangreProgress);
            set(pass, "SangreFade", sangreFade);
            set(pass, "DormirProgress", dormirProgress);
            set(pass, "DormirOutro", dormirOutro);
        }
    }

    private static void updateMotionBlur(Minecraft mc, boolean effectActive, boolean updateCamera) {
        if (!updateCamera) return;

        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 currentPosition = camera.getPosition();
        float currentYaw = camera.getYRot();
        float currentPitch = camera.getXRot();

        if (hasPreviousCamera) {
            if (effectActive && previousCameraPosition != null) {
                float yawDelta = Mth.wrapDegrees(currentYaw - previousCameraYaw);
                float pitchDelta = currentPitch - previousCameraPitch;
                Vec3 movement = currentPosition.subtract(previousCameraPosition);
                float yawRadians = (float) Math.toRadians(currentYaw);

                // Project camera translation onto screen-right and screen-forward.
                float sideMovement = (float) (
                    movement.x * Math.cos(yawRadians) + movement.z * Math.sin(yawRadians)
                );
                float forwardMovement = (float) (
                    -movement.x * Math.sin(yawRadians) + movement.z * Math.cos(yawRadians)
                );

                float targetX = -yawDelta * 0.0018F - sideMovement * 0.018F;
                float targetY = -pitchDelta * 0.0018F + (float) movement.y * 0.018F;
                float targetZoom = -forwardMovement * 0.014F;

                // Smooth the camera velocity so the blur trails briefly after movement stops.
                motionBlurX = clampSigned(motionBlurX * 0.72F + targetX * 0.28F, 0.035F);
                motionBlurY = clampSigned(motionBlurY * 0.72F + targetY * 0.28F, 0.035F);
                motionBlurZoom = clampSigned(motionBlurZoom * 0.72F + targetZoom * 0.28F, 0.035F);
            } else {
                motionBlurX *= 0.72F;
                motionBlurY *= 0.72F;
                motionBlurZoom *= 0.72F;
            }
        } else {
            hasPreviousCamera = true;
            motionBlurX = 0.0F;
            motionBlurY = 0.0F;
            motionBlurZoom = 0.0F;
        }

        previousCameraYaw = currentYaw;
        previousCameraPitch = currentPitch;
        previousCameraPosition = currentPosition;
    }

    private static float clampSigned(float value, float limit) {
        return Math.max(-limit, Math.min(limit, value));
    }

    private static void resetMotionBlurTracking() {
        hasPreviousCamera = false;
        previousCameraPosition = null;
        motionBlurX = 0.0F;
        motionBlurY = 0.0F;
        motionBlurZoom = 0.0F;
    }

    private static float has(Minecraft mc, MobEffect effect) {
        return mc.player.hasEffect(effect) ? 1.0F : 0.0F;
    }

    private static float clamp(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    private static int realidadesIntroDurationTicks() {
        return Math.max(1, Math.min(REALIDADES_INTRO_TICKS, realidadesTotalTicks / 2));
    }

    private static int realidadesOutroDurationTicks() {
        return Math.max(1, Math.min(REALIDADES_OUTRO_TICKS, realidadesTotalTicks / 2));
    }

    private static void set(PostPass pass, String name, float value) {
        Uniform uniform = pass.getEffect().getUniform(name);
        if (uniform != null) {
            uniform.set(value);
        }
    }

    private static void resetTracking() {
        commandTerremotoTicksRemaining = 0;
        commandTerremotoActive = false;
        wasAbsorcionActive = false;
        wasViajeActive = false;
        viajeOutroActive = false;
        wasStarwarsViajeActive = false;
        wasSangreActive = false;
        sangreOutroActive = false;
        wasDormirActive = false;
        absorptionTotalTicks = 1;
        realidadesTotalTicks = 1;
        realidadesLastDuration = 0;
        realidadesOutroDuration = 1;
        realidadesLastFade = 0.0F;
        realidadesOutroStartFade = 0.0F;
        realidadesStartGameTime = 0L;
        realidadesOutroStartGameTime = 0L;
        starwarsViajeTotalTicks = 1;
        sangreTotalTicks = 1;
        resetMotionBlurTracking();
    }

    private static void shutdown(Minecraft mc) {
        resetMotionBlurTracking();
        if (activeShader != null || activeEffect != null) {
            mc.gameRenderer.shutdownEffect();
            activeShader = null;
            activeEffect = null;
        }
    }
}
