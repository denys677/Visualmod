package com.visuals.mod;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private int page = 0;
    private static final String[] PAGES = {"Візуали", "Небо / Туман", "FPS"};

    public ConfigScreen(Screen parent) {
        super(Text.literal("Visuals Menu"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = width / 2, w = 200, y = 40;
        int tw = 90;
        for (int i = 0; i < PAGES.length; i++) {
            final int idx = i;
            addDrawableChild(ButtonWidget.builder(Text.literal((page == i ? "> " : "") + PAGES[i]), b -> { page = idx; clearAndInit(); })
                    .dimensions(cx - (tw * 3 + 8) / 2 + i * (tw + 4), 8, tw, 20).build());
        }
        if (page == 0) {
            toggle(cx - w / 2, y, w, "Крит при стрибку", () -> Cfg.I.critJump, v -> Cfg.I.critJump = v); y += 24;
            slider(cx - w / 2, y, w, "Кількість крит-частинок", Cfg.I.critAmount, 1, 40, v -> Cfg.I.critAmount = v); y += 24;
            toggle(cx - w / 2, y, w, "Fullbright (яскравість)", () -> Cfg.I.fullbright, v -> Cfg.I.fullbright = v);
        } else if (page == 1) {
            toggle(cx - w / 2, y, w, "Свій колір неба", () -> Cfg.I.customSky, v -> Cfg.I.customSky = v); y += 24;
            slider(cx - w / 2, y, w, "Небо R", Cfg.I.skyR, 0, 255, v -> Cfg.I.skyR = v); y += 22;
            slider(cx - w / 2, y, w, "Небо G", Cfg.I.skyG, 0, 255, v -> Cfg.I.skyG = v); y += 22;
            slider(cx - w / 2, y, w, "Небо B", Cfg.I.skyB, 0, 255, v -> Cfg.I.skyB = v); y += 28;
            toggle(cx - w / 2, y, w, "Свій колір туману", () -> Cfg.I.customFog, v -> Cfg.I.customFog = v); y += 24;
            slider(cx - w / 2, y, w, "Туман R", Cfg.I.fogR, 0, 255, v -> Cfg.I.fogR = v); y += 22;
            slider(cx - w / 2, y, w, "Туман G", Cfg.I.fogG, 0, 255, v -> Cfg.I.fogG = v); y += 22;
            slider(cx - w / 2, y, w, "Туман B", Cfg.I.fogB, 0, 255, v -> Cfg.I.fogB = v);
        } else {
            toggle(cx - w / 2, y, w, "FPS-буст", () -> Cfg.I.fpsBoost, v -> { Cfg.I.fpsBoost = v; VisualsMod.applyVideo(); }); y += 24;
            toggle(cx - w / 2, y, w, "Без хмар", () -> Cfg.I.noClouds, v -> { Cfg.I.noClouds = v; VisualsMod.applyVideo(); });
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
                .dimensions(cx - 50, height - 28, 100, 20).build());
    }

    private void toggle(int x, int y, int w, String label, Supplier<Boolean> get, Consumer<Boolean> set) {
        addDrawableChild(ButtonWidget.builder(txt(label, get.get()), b -> {
            set.accept(!get.get());
            b.setMessage(txt(label, get.get()));
            Cfg.save();
        }).dimensions(x, y, w, 20).build());
    }

    private static Text txt(String label, boolean on) {
        return Text.literal(label + ": " + (on ? "§aВКЛ" : "§cВИМК"));
    }

    private void slider(int x, int y, int w, String label, int val, int min, int max, Consumer<Integer> set) {
        addDrawableChild(new SliderWidget(x, y, w, 20, Text.empty(), (val - min) / (double) (max - min)) {
            { updateMessage(); }
            @Override protected void updateMessage() {
                setMessage(Text.literal(label + ": " + (int) Math.round(min + value * (max - min))));
            }
            @Override protected void applyValue() {
                set.accept((int) Math.round(min + value * (max - min)));
                Cfg.save();
            }
        });
    }

    @Override
    public void close() {
        Cfg.save();
        client.setScreen(parent);
    }
}
