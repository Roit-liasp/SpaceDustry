/*
 * Copyright (c) 2026 roit
 * SPDX-License-Identifier: BSD-3-Clause
 */

package com.roit.spacedustry.content;

import arc.graphics.Color;
import mindustry.type.Item;
import mindustry.type.Liquid;

public class SpaceDustryItems {
    public static Liquid oxygen;
    public static Liquid oxyhydrogen;
    public static Item bgsaProcessor;

    public static void load() {
        oxygen = new Liquid("oxygen", Color.valueOf("93bbfb")) {{
            gas = true;
            alwaysUnlocked = true;
            heatCapacity = 0.1f;
            explosiveness = 0.6f;
            flammability = 0.8f;
        }};

        oxyhydrogen = new Liquid("oxyhydrogen", Color.valueOf("93acd4")) {{
            gas = true;
            heatCapacity = 0.05f;
            explosiveness = 1.8f;
            flammability = 2.0f;
        }};

        bgsaProcessor = new Item("bgsa-processor", Color.valueOf("48a270")) {{
            hardness = 2;
            cost = 1.2f;
            healthScaling = 0.5f;
        }};
    }
}
