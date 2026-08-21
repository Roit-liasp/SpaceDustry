/*
 * Copyright (c) 2026 roit
 * SPDX-License-Identifier: BSD-3-Clause
 */

// Yeah, this code is complete horseshit, i'm too lazy to refactor it right now.

package com.roit.spacedustry;

import arc.Core;
import arc.scene.ui.TextButton;
import arc.struct.ObjectMap;
import mindustry.Vars;
import mindustry.content.Liquids;
import mindustry.gen.Building;
import mindustry.gen.Icon;
import mindustry.graphics.Pal;
import mindustry.type.Liquid;
import mindustry.ui.Bar;
import mindustry.world.Block;
import mindustry.world.blocks.heat.HeatConductor;
import mindustry.world.blocks.heat.HeatProducer;
import mindustry.world.meta.Stat;

import java.lang.reflect.Field;

public class SpaceDustrySettings {

    public static final String KEY_TEMP_UNIT = "spacedustry-temp-unit";
    public static final String KEY_LIQUID_UNIT = "spacedustry-liquid-unit";
    private static final ObjectMap<Class<?>, Field> heatFieldCache = new ObjectMap<>();

    public static void init() {
        Vars.ui.settings.addCategory(Core.bundle.get("sd.setting.title", "SpaceDustry"), Icon.settings, t -> {
            t.table(table -> {
                table.add(Core.bundle.get("setting.spacedustry-temp-unit.name", "Temperature Unit")).left().expandX();

                String[] values = {"celsius", "fahrenheit", "vanilla"};
                Runnable[] updateText = new Runnable[1];

                TextButton button = table.button("", () -> {
                    String current = Core.settings.getString(KEY_TEMP_UNIT, "celsius");
                    int index = 0;
                    for (int i = 0; i < values.length; i++) {
                        if (values[i].equals(current)) {
                            index = i;
                            break;
                        }
                    }
                    String next = values[(index + 1) % values.length];
                    Core.settings.put(KEY_TEMP_UNIT, next);
                    if (updateText[0] != null) updateText[0].run();
                }).width(220f).get();

                updateText[0] = () -> {
                    String current = Core.settings.getString(KEY_TEMP_UNIT, "celsius");
                    String labelKey = "sd.setting.unit." + current;
                    button.setText(Core.bundle.get(labelKey, current));
                };

                updateText[0].run();
            }).growX().pad(6f);
            t.row();

            t.table(table -> {
                table.add(Core.bundle.get("setting.spacedustry-liquid-unit.name", "Liquid Unit")).left().expandX();

                String[] values = {"liters", "cubic_meters", "gallons", "vanilla"};
                Runnable[] updateText = new Runnable[1];

                TextButton button = table.button("", () -> {
                    String current = Core.settings.getString(KEY_LIQUID_UNIT, "liters");
                    int index = 0;
                    for (int i = 0; i < values.length; i++) {
                        if (values[i].equals(current)) {
                            index = i;
                            break;
                        }
                    }
                    String next = values[(index + 1) % values.length];
                    Core.settings.put(KEY_LIQUID_UNIT, next);
                    if (updateText[0] != null) updateText[0].run();
                }).width(220f).get();

                updateText[0] = () -> {
                    String current = Core.settings.getString(KEY_LIQUID_UNIT, "liters");
                    String labelKey = "sd.setting.liquid." + current;
                    button.setText(Core.bundle.get(labelKey, current));
                };

                updateText[0].run();
            }).growX().pad(6f);
            t.row();
        });

        applyGlobalHeatPatches();
        applyGlobalLiquidPatches();
    }

    public static String formatHeat(float heat) {
        String mode = Core.settings.getString(KEY_TEMP_UNIT, "celsius");

        switch (mode) {
            case "celsius": {
                long c = Math.round(heat * 800f);
                return c + " " + Core.bundle.get("sd.unit.celsius", "°C");
            }
            case "fahrenheit": {
                long f = Math.round(heat * 1440f + 32f);
                return f + " " + Core.bundle.get("sd.unit.fahrenheit", "°F");
            }
            default: {
                String val = (heat == (long) heat) 
                    ? String.valueOf((long) heat) 
                    : String.format("%.1f", heat);
                return val + " " + Core.bundle.get("sd.unit.vanilla", "u.");
            }
        }
    }

    public static String formatLiquid(float amount) {
        String mode = Core.settings.getString(KEY_LIQUID_UNIT, "liters");

        switch (mode) {
            case "liters": {
                float liters = amount * 10f;
                return String.format("%.1f", liters) + " " + Core.bundle.get("sd.unit.liters", "l");
            }
            case "cubic_meters": {
                float m3 = amount * 0.01f;
                return String.format("%.2f", m3) + " " + Core.bundle.get("sd.unit.m3", "m³");
            }
            case "gallons": {
                float gal = amount * 2.64172f;
                return String.format("%.1f", gal) + " " + Core.bundle.get("sd.unit.gallons", "gal");
            }
            default: {
                String val = (amount == (long) amount)
                    ? String.valueOf((long) amount)
                    : String.format("%.1f", amount);
                return val + " " + Core.bundle.get("sd.unit.vanilla", "u.");
            }
        }
    }

    public static String formatLiquidRate(float amountPerSec) {
        String mode = Core.settings.getString(KEY_LIQUID_UNIT, "liters");
        String perSec = "/s";

        switch (mode) {
            case "liters": {
                float liters = amountPerSec * 10f;
                return String.format("%.1f", liters) + " " + Core.bundle.get("sd.unit.liters", "l") + perSec;
            }
            case "cubic_meters": {
                float m3 = amountPerSec * 0.01f;
                return String.format("%.2f", m3) + " " + Core.bundle.get("sd.unit.m3", "m³") + perSec;
            }
            case "gallons": {
                float gal = amountPerSec * 2.64172f;
                return String.format("%.1f", gal) + " " + Core.bundle.get("sd.unit.gallons", "gal") + perSec;
            }
            default: {
                String val = (amountPerSec == (long) amountPerSec)
                    ? String.valueOf((long) amountPerSec)
                    : String.format("%.1f", amountPerSec);
                return val + " " + Core.bundle.get("sd.unit.vanilla", "u.") + perSec;
            }
        }
    }

    public static void applyGlobalLiquidPatches() {
        Stat statCapacity = findStat("liquidCapacity", "capacity");

        for (Block block : Vars.content.blocks()) {
            if (block.hasLiquids && block.liquidCapacity > 0) {
                block.addBar("liquid", (Building build) -> {
                    if (build.liquids == null) return null;

                    Liquid current = build.liquids.current();
                    float amount = build.liquids.currentAmount();
                    float cap = block.liquidCapacity;

                    return new Bar(
                        () -> current == null
                            ? Core.bundle.get("stat.liquidcapacity", "Liquid Capacity") + ": 0 / " + formatLiquid(cap)
                            : current.localizedName + ": " + formatLiquid(amount) + " / " + formatLiquid(cap),
                        () -> current == null ? Pal.darkMetal : current.color,
                        () -> cap > 0 ? amount / cap : 0f
                    );
                });

                if (statCapacity != null) {
                    block.stats.remove(statCapacity);
                    final float cap = block.liquidCapacity;
                    block.stats.add(statCapacity, table -> table.add(formatLiquid(cap)));
                }
            }
        }
    }

    public static void applyGlobalHeatPatches() {
        Stat statOutput = findStat("output", "outputHeat", "heatOutput", "production");
        Stat statInput = findStat("input", "inputHeat", "heatRequirement", "requirements");
        Stat statCapacity = findStat("heatCapacity", "maxHeat", "capacity");

        for (Block block : Vars.content.blocks()) {

            String className = block.getClass().getSimpleName().toLowerCase();
            boolean isHeatBlock = block instanceof HeatProducer || block instanceof HeatConductor || className.contains("heat") || block.name.contains("heat");

            if (isHeatBlock) {
                block.addBar("heat", (Building build) -> {
                    float maxHeat = 10f;
                    float refMax = getBlockFloat(block, "heatOutput", "maxHeat", "visualMaxHeat", "heatCapacity", "heatRequirement");
                    if (refMax > 0) maxHeat = refMax;

                    final float fMax = maxHeat;

                    return new Bar(
                        () -> Core.bundle.get("sd.bar.heat", "Heat") + ": " + formatHeat(getHeatValue(build)),
                        () -> Pal.lightOrange,
                        () -> fMax > 0 ? Math.min(getHeatValue(build) / fMax, 1f) : 0f
                    );
                });
            }

            float heatOutput = getBlockFloat(block, "heatOutput", "outputHeat");
            if (heatOutput > 0) {
                if (statOutput != null) block.stats.remove(statOutput);
                Stat altOutput = findStat("heatOutput", "outputHeat");
                if (altOutput != null) block.stats.remove(altOutput);

                Stat target = statOutput != null ? statOutput : altOutput;
                if (target != null) {
                    final float val = heatOutput;
                    block.stats.add(target, table -> table.add(formatHeat(val)));
                }
            }

            float heatReq = getBlockFloat(block, "heatRequirement", "inputHeat", "heatInput");
            if (heatReq > 0) {
                if (statInput != null) block.stats.remove(statInput);
                Stat altInput = findStat("heatRequirement", "inputHeat");
                if (altInput != null) block.stats.remove(altInput);

                Stat target = statInput != null ? statInput : altInput;
                if (target != null) {
                    final float val = heatReq;
                    block.stats.add(target, table -> table.add(formatHeat(val)));
                }
            }

            float heatCap = getBlockFloat(block, "heatCapacity", "maxHeat", "visualMaxHeat");
            if (heatCap > 0 && !(block instanceof HeatProducer)) {
                if (statCapacity != null) block.stats.remove(statCapacity);
                Stat altCap = findStat("heatCapacity", "maxHeat");
                if (altCap != null) block.stats.remove(altCap);

                Stat target = statCapacity != null ? statCapacity : altCap;
                if (target != null) {
                    final float val = heatCap;
                    block.stats.add(target, table -> table.add(formatHeat(val)));
                }
            }
        }
    }

    private static Stat findStat(String... names) {
        for (String name : names) {
            try {
                Field f = Stat.class.getField(name);
                return (Stat) f.get(null);
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static float getHeatValue(Building build) {
        Class<?> cls = build.getClass();
        if (!heatFieldCache.containsKey(cls)) {
            try {
                Field f = cls.getField("heat");
                heatFieldCache.put(cls, f);
            } catch (Throwable e) {
                try {
                    Field f = cls.getDeclaredField("heat");
                    f.setAccessible(true);
                    heatFieldCache.put(cls, f);
                } catch (Throwable e2) {
                    heatFieldCache.put(cls, null);
                }
            }
        }
        Field f = heatFieldCache.get(cls);
        if (f != null) {
            try {
                return f.getFloat(build);
            } catch (Throwable ignored) {}
        }
        return 0f;
    }

    private static float getBlockFloat(Block block, String... fieldNames) {
        for (String name : fieldNames) {
            Class<?> current = block.getClass();
            while (current != null && current != Object.class) {
                try {
                    Field f = current.getDeclaredField(name);
                    f.setAccessible(true);
                    return f.getFloat(block);
                } catch (Throwable ignored) {}
                current = current.getSuperclass();
            }
        }
        return 0f;
    }
}
