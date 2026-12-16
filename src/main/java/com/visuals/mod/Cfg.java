package com.visuals.mod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public class Cfg {
    public boolean critJump = true;
    public int critAmount = 12;
    public boolean customSky = false;
    public int skyR = 120, skyG = 170, skyB = 255;
    public boolean customFog = false;
    public int fogR = 200, fogG = 200, fogB = 220;
    public boolean fullbright = false;
    public boolean fpsBoost = false;
    public boolean noClouds = false;

    public static Cfg I = new Cfg();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("visualsmod.json"); }

    public static void load() {
        try {
            if (Files.exists(file())) I = GSON.fromJson(Files.readString(file()), Cfg.class);
        } catch (Exception e) { I = new Cfg(); }
        if (I == null) I = new Cfg();
    }
    public static void save() {
        try { Files.writeString(file(), GSON.toJson(I)); } catch (Exception ignored) {}
    }
    }
