package net.mcreator.shaders.init;

import net.mcreator.shaders.ShadersMod;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.function.Consumer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ShadersModMobEffects {
    public static final DeferredRegister<MobEffect> REGISTRY =
        DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ShadersMod.MODID);

    public static final RegistryObject<MobEffect> FXAA = register("fxaa", ShaderEffect::new);
    public static final RegistryObject<MobEffect> ART = register("art", ShaderEffect::new);
    public static final RegistryObject<MobEffect> BUMPY = register("bumpy", ShaderEffect::new);
    public static final RegistryObject<MobEffect> BLOBS2 = register("blobs2", ShaderEffect::new);
    public static final RegistryObject<MobEffect> COLOR_CONVOLVE = register("color_convolve", ShaderEffect::new);
    public static final RegistryObject<MobEffect> DECONVERGE = register("deconverge", ShaderEffect::new);
    public static final RegistryObject<MobEffect> NTSC = register("ntsc", ShaderEffect::new);
    public static final RegistryObject<MobEffect> OUTLINE = register("outline", ShaderEffect::new);
    public static final RegistryObject<MobEffect> PHOSPHOR = register("phosphor", ShaderEffect::new);
    public static final RegistryObject<MobEffect> BITS = register("bits", ShaderEffect::new);
    public static final RegistryObject<MobEffect> GREEN = register("green", ShaderEffect::new);
    public static final RegistryObject<MobEffect> BLOBS = register("blobs", ShaderEffect::new);
    public static final RegistryObject<MobEffect> ANTIALIAS = register("antialias", ShaderEffect::new);

    public static final RegistryObject<MobEffect> FLIP = register("flip", FlipMobEffect::new);
    public static final RegistryObject<MobEffect> PENCIL = register("pencil", PencilMobEffect::new);
    public static final RegistryObject<MobEffect> ENDER_MAN_VISION = register("enderman_vision", EndermanVisionMobEffect::new);
    public static final RegistryObject<MobEffect> SOBEL = register("sobel", SobelMobEffect::new);
    public static final RegistryObject<MobEffect> DESATURATE = register("desaturate", DesaturateMobEffect::new);
    public static final RegistryObject<MobEffect> BLUR = register("blur", BlurMobEffect::new);
    public static final RegistryObject<MobEffect> WOBBLE = register("wobble", WobbleMobEffect::new);
    public static final RegistryObject<MobEffect> CREEPER_VISION = register("creeper_vision", CreeperVisionMobEffect::new);
    public static final RegistryObject<MobEffect> SPIDER_VISION = register("spider_vision", SpiderVisionMobEffect::new);
    public static final RegistryObject<MobEffect> SCAN_PINCUSHION = register("scan_pincushion", ScanPincushionMobEffect::new);
    public static final RegistryObject<MobEffect> NOTCH = register("notch", NotchMobEffect::new);
    public static final RegistryObject<MobEffect> NADA = register("nada", NadaMobEffect::new);
    public static final RegistryObject<MobEffect> ABSORCION = register("absorcion", AbsorcionMobEffect::new);
    public static final RegistryObject<MobEffect> GREEN_GLOW = register("green_glow", GreenGlowMobEffect::new);
    public static final RegistryObject<MobEffect> RED_GLOW = register("red_glow", RedGlowMobEffect::new);
    public static final RegistryObject<MobEffect> RED_FILTER = register("red_filter", RedFilterMobEffect::new);
    public static final RegistryObject<MobEffect> RUGIDO = register("rugido", RugidoMobEffect::new);
    public static final RegistryObject<MobEffect> GLITCH = register("glitch", GlitchMobEffect::new);
    public static final RegistryObject<MobEffect> TERREMOTO = register("terremoto", TerremotoMobEffect::new);
    public static final RegistryObject<MobEffect> TERREMOTO_PRUEBA = register("terremoto_prueba", TerremotoPruebaMobEffect::new);
    public static final RegistryObject<MobEffect> VIAJE_REALIDADES = register("viaje_realidades", ViajeRealidadesMobEffect::new);
    public static final RegistryObject<MobEffect> MENTE = register("mente", MenteMobEffect::new);
    public static final RegistryObject<MobEffect> CINE = register("cine", CineMobEffect::new);
    public static final RegistryObject<MobEffect> VHS = register("vhs", VhsMobEffect::new);
    public static final RegistryObject<MobEffect> SANGRE = register("sangre", SangreMobEffect::new);
    public static final RegistryObject<MobEffect> DORMIR = register("dormir", DormirMobEffect::new);
    public static final RegistryObject<MobEffect> COMIC = register("comic", ComicMobEffect::new);
    public static final RegistryObject<MobEffect> STARWARS_VIAJE = register("starwars_viaje", StarwarsViajeMobEffect::new);
    public static final RegistryObject<MobEffect> ELECTRIFICADO = register("electrificado", ElectrificadoMobEffect::new);
    public static final RegistryObject<MobEffect> MOTION_BLUR = register("motion_blur", ShaderEffect::new);

    private static RegistryObject<MobEffect> register(String name, java.util.function.Supplier<MobEffect> supplier) {
        return REGISTRY.register(name, supplier);
    }

    private static class ShaderEffect extends MobEffect {
        private static final ResourceLocation ICON =
            new ResourceLocation(ShadersMod.MODID, "textures/mob_effect/logo.png");

        protected ShaderEffect() {
            super(MobEffectCategory.NEUTRAL, 0xFFFFFF);
        }

        @Override
        public void initializeClient(Consumer<IClientMobEffectExtensions> consumer) {
            consumer.accept(new IClientMobEffectExtensions() {
                @Override
                public boolean renderInventoryIcon(MobEffectInstance instance,
                                                   EffectRenderingInventoryScreen<?> screen,
                                                   GuiGraphics guiGraphics,
                                                   int x, int y, int blitOffset) {
                    // Inventory effect rows are taller than the icon, so center it vertically.
                    guiGraphics.blit(ICON, x, y + 7, 18, 18, 0, 0, 36, 36, 36, 36);
                    return true;
                }

                @Override
                public boolean renderGuiIcon(MobEffectInstance instance,
                                             Gui gui,
                                             GuiGraphics guiGraphics,
                                             int x, int y, float z, float alpha) {
                    guiGraphics.setColor(1.0F, 1.0F, 1.0F, alpha);
                    guiGraphics.blit(ICON, x, y, 18, 18, 0, 0, 36, 36, 36, 36);
                    guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                    return true;
                }
            });
        }
    }

    public static final class FlipMobEffect extends ShaderEffect {}
    public static final class PencilMobEffect extends ShaderEffect {}
    public static final class EndermanVisionMobEffect extends ShaderEffect {}
    public static final class SobelMobEffect extends ShaderEffect {}
    public static final class DesaturateMobEffect extends ShaderEffect {}
    public static final class BlurMobEffect extends ShaderEffect {}
    public static final class WobbleMobEffect extends ShaderEffect {}
    public static final class CreeperVisionMobEffect extends ShaderEffect {}
    public static final class SpiderVisionMobEffect extends ShaderEffect {}
    public static final class ScanPincushionMobEffect extends ShaderEffect {}
    public static final class NotchMobEffect extends ShaderEffect {}
    public static final class NadaMobEffect extends ShaderEffect {}
    public static final class AbsorcionMobEffect extends ShaderEffect {}
    public static final class GreenGlowMobEffect extends ShaderEffect {}
    public static final class RedGlowMobEffect extends ShaderEffect {}
    public static final class RedFilterMobEffect extends ShaderEffect {}
    public static final class RugidoMobEffect extends ShaderEffect {}
    public static final class GlitchMobEffect extends ShaderEffect {}
    public static final class TerremotoMobEffect extends ShaderEffect {}
    public static final class TerremotoPruebaMobEffect extends ShaderEffect {}
    public static final class ViajeRealidadesMobEffect extends ShaderEffect {}
    public static final class MenteMobEffect extends ShaderEffect {}
    public static final class CineMobEffect extends ShaderEffect {}
    public static final class VhsMobEffect extends ShaderEffect {}
    public static final class SangreMobEffect extends ShaderEffect {}
    public static final class DormirMobEffect extends ShaderEffect {}
    public static final class ComicMobEffect extends ShaderEffect {}
    public static final class StarwarsViajeMobEffect extends ShaderEffect {}
    public static final class ElectrificadoMobEffect extends ShaderEffect {}
}
