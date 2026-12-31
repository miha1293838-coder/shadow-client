package com.shadow;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.Path;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("shadowclient.json");

    private static long lastSave = 0L;

    public static void load() {
        try {
            File f = CONFIG_PATH.toFile();
            if (!f.exists()) return;
            JsonObject obj = GSON.fromJson(new FileReader(f), JsonObject.class);
            if (obj == null) return;

            // VisualsBundle2
            var vb = MainClient.visualsBundle2;
            if (vb != null && obj.has("visualsBundle2")) {
                JsonObject v = obj.getAsJsonObject("visualsBundle2");
                vb.pulseESP = getBool(v, "pulseESP", vb.pulseESP);
                vb.targetESP = getBool(v, "targetESP", vb.targetESP);
                vb.chinaHat = getBool(v, "chinaHat", vb.chinaHat);
                vb.pulseHalo = getBool(v, "pulseHalo", vb.pulseHalo);
                vb.jumpCircles = getBool(v, "jumpCircles", vb.jumpCircles);
                vb.healthBar = getBool(v, "healthBar", vb.healthBar);
                vb.targetRing = getBool(v, "targetRing", vb.targetRing);
                vb.outlineESP = getBool(v, "outlineESP", vb.outlineESP);
                vb.mobESP = getBool(v, "mobESP", vb.mobESP);
                vb.mobChinaHat = getBool(v, "mobChinaHat", vb.mobChinaHat);
                vb.rainbow = getBool(v, "rainbow", vb.rainbow);
                vb.heldGlow = getBool(v, "heldGlow", vb.heldGlow);
                vb.trail = getBool(v, "trail", vb.trail);
                vb.pulseSpeed = getFloat(v, "pulseSpeed", vb.pulseSpeed);
                vb.maxDistance = getFloat(v, "maxDistance", vb.maxDistance);
            }

            // CombatBundle
            var cb = MainClient.combatBundle;
            if (cb != null && obj.has("combatBundle")) {
                JsonObject c = obj.getAsJsonObject("combatBundle");
                cb.autoClicker = getBool(c, "autoClicker", cb.autoClicker);
                cb.criticals = getBool(c, "criticals", cb.criticals);
                cb.velocity = getBool(c, "velocity", cb.velocity);
                cb.autoTotem = getBool(c, "autoTotem", cb.autoTotem);
                cb.autoHeal = getBool(c, "autoHeal", cb.autoHeal);
                cb.autoTool = getBool(c, "autoTool", cb.autoTool);
                cb.autoRespawn = getBool(c, "autoRespawn", cb.autoRespawn);
                cb.healThreshold = getFloat(c, "healThreshold", cb.healThreshold);
                cb.healDelayTicks = getInt(c, "healDelayTicks", cb.healDelayTicks);
                cb.totemDelayTicks = getInt(c, "totemDelayTicks", cb.totemDelayTicks);
                cb.clickDelayTicks = getInt(c, "clickDelayTicks", cb.clickDelayTicks);
            }

            // LegitAura
            var la = MainClient.legitAura;
            if (la != null && obj.has("legitAura")) {
                JsonObject l = obj.getAsJsonObject("legitAura");
                la.RANGE = getFloat(l, "RANGE", la.RANGE);
                la.MIN_DELAY = getInt(l, "MIN_DELAY", la.MIN_DELAY);
                la.MAX_DELAY = getInt(l, "MAX_DELAY", la.MAX_DELAY);
            }

            // Tracers
            var tr = MainClient.tracers;
            if (tr != null && obj.has("tracers")) {
                JsonObject t = obj.getAsJsonObject("tracers");
                tr.mobTracers = getBool(t, "mobTracers", tr.mobTracers);
                tr.rainbow = getBool(t, "rainbow", tr.rainbow);
                tr.maxDistance = getFloat(t, "maxDistance", tr.maxDistance);
            }

            // HandShader
            if (obj.has("handShader")) {
                JsonObject h = obj.getAsJsonObject("handShader");
                HandShader.mode = getInt(h, "mode", HandShader.mode);
                HandShader.intensity = getFloat(h, "intensity", HandShader.intensity);
            }

            // Hue
            MainClient.hue = getFloat(obj, "hue", MainClient.hue);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            JsonObject obj = new JsonObject();

            var vb = MainClient.visualsBundle2;
            if (vb != null) {
                JsonObject v = new JsonObject();
                v.addProperty("pulseESP", vb.pulseESP);
                v.addProperty("targetESP", vb.targetESP);
                v.addProperty("chinaHat", vb.chinaHat);
                v.addProperty("pulseHalo", vb.pulseHalo);
                v.addProperty("jumpCircles", vb.jumpCircles);
                v.addProperty("healthBar", vb.healthBar);
                v.addProperty("targetRing", vb.targetRing);
                v.addProperty("outlineESP", vb.outlineESP);
                v.addProperty("mobESP", vb.mobESP);
                v.addProperty("mobChinaHat", vb.mobChinaHat);
                v.addProperty("rainbow", vb.rainbow);
                v.addProperty("heldGlow", vb.heldGlow);
                v.addProperty("trail", vb.trail);
                v.addProperty("pulseSpeed", vb.pulseSpeed);
                v.addProperty("maxDistance", vb.maxDistance);
                obj.add("visualsBundle2", v);
            }

            var cb = MainClient.combatBundle;
            if (cb != null) {
                JsonObject c = new JsonObject();
                c.addProperty("autoClicker", cb.autoClicker);
                c.addProperty("criticals", cb.criticals);
                c.addProperty("velocity", cb.velocity);
                c.addProperty("autoTotem", cb.autoTotem);
                c.addProperty("autoHeal", cb.autoHeal);
                c.addProperty("autoTool", cb.autoTool);
                c.addProperty("autoRespawn", cb.autoRespawn);
                c.addProperty("healThreshold", cb.healThreshold);
                c.addProperty("healDelayTicks", cb.healDelayTicks);
                c.addProperty("totemDelayTicks", cb.totemDelayTicks);
                c.addProperty("clickDelayTicks", cb.clickDelayTicks);
                obj.add("combatBundle", c);
            }

            var la = MainClient.legitAura;
            if (la != null) {
                JsonObject l = new JsonObject();
                l.addProperty("RANGE", la.RANGE);
                l.addProperty("MIN_DELAY", la.MIN_DELAY);
                l.addProperty("MAX_DELAY", la.MAX_DELAY);
                obj.add("legitAura", l);
            }

            var tr = MainClient.tracers;
            if (tr != null) {
                JsonObject t = new JsonObject();
                t.addProperty("mobTracers", tr.mobTracers);
                t.addProperty("rainbow", tr.rainbow);
                t.addProperty("maxDistance", tr.maxDistance);
                obj.add("tracers", t);
            }

            JsonObject h = new JsonObject();
            h.addProperty("mode", HandShader.mode);
            h.addProperty("intensity", HandShader.intensity);
            obj.add("handShader", h);

            obj.addProperty("hue", MainClient.hue);

            File f = CONFIG_PATH.toFile();
            f.getParentFile().mkdirs();
            try (FileWriter w = new FileWriter(f)) {
                GSON.toJson(obj, w);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void saveThrottled() {
        long now = System.currentTimeMillis();
        if (now - lastSave < 2000) return;
        lastSave = now;
        save();
    }

    private static boolean getBool(JsonObject o, String k, boolean def) {
        return o.has(k) ? o.get(k).getAsBoolean() : def;
    }
    private static int getInt(JsonObject o, String k, int def) {
        return o.has(k) ? o.get(k).getAsInt() : def;
    }
    private static float getFloat(JsonObject o, String k, float def) {
        return o.has(k) ? o.get(k).getAsFloat() : def;
    }
}
