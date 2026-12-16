package com.visuals.mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import org.lwjgl.glfw.GLFW;

public class VisualsMod implements ClientModInitializer {
    private static KeyBinding openKey;
    private boolean wasOnGround = true;

    @Override
    public void onInitializeClient() {
        Cfg.load();
        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visualsmod.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient mc) {
        while (openKey.wasPressed()) mc.setScreen(new ConfigScreen(null));

        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) return;

        boolean onGround = p.isOnGround();
        if (Cfg.I.critJump && wasOnGround && !onGround && p.getVelocity().y > 0) {
            for (int i = 0; i < Cfg.I.critAmount; i++) {
                double dx = (Math.random() - 0.5) * 0.8;
                double dz = (Math.random() - 0.5) * 0.8;
                mc.particleManager.addParticle(ParticleTypes.CRIT,
                        p.getX() + dx, p.getY() + 0.2 + Math.random() * 1.5, p.getZ() + dz,
                        dx * 0.5, 0.2, dz * 0.5);
            }
        }
        wasOnGround = onGround;

        if (Cfg.I.fullbright) {
            StatusEffectInstance cur = p.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (cur == null || cur.getDuration() < 300) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false));
            }
        }
    }

    public static void applyVideo() {
        MinecraftClient mc = MinecraftClient.getInstance();
        GameOptions o = mc.options;
        if (Cfg.I.fpsBoost) {
            o.getParticles().setValue(ParticlesMode.MINIMAL);
            o.getEntityDistanceScaling().setValue(0.5);
            o.getBiomeBlendRadius().setValue(0);
            o.getViewDistance().setValue(Math.min(o.getViewDistance().getValue(), 8));
            o.getSimulationDistance().setValue(Math.min(o.getSimulationDistance().getValue(), 6));
            o.getEntityShadows().setValue(false);
            o.getAo().setValue(false);
        }
        o.getCloudRenderMode().setValue(Cfg.I.noClouds ? CloudRenderMode.OFF : CloudRenderMode.FAST);
        o.write();
    }
}
