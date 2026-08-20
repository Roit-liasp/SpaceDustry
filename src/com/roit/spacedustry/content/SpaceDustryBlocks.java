/*
 * Copyright (c) 2026 roit
 * SPDX-License-Identifier: BSD-3-Clause
 */

package com.roit.spacedustry.content;

import arc.graphics.Color;
import mindustry.content.Items;
import mindustry.content.Liquids;
import mindustry.gen.Sounds;
import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.type.LiquidStack;
import mindustry.world.Block;
import mindustry.world.blocks.production.GenericCrafter;
import mindustry.world.draw.*;
import mindustry.world.meta.BlockGroup;

public class SpaceDustryBlocks {
    public static Block oxygenElectrolyzer;
    public static Block bgsaArcPrintFabricator;

    public static void load() {
        oxygenElectrolyzer = new GenericCrafter("oxygen-electrolyzer") {{
            requirements(Category.crafting, ItemStack.with(
                Items.silicon, 50,
                Items.graphite, 40,
                Items.beryllium, 130,
                Items.tungsten, 80
            ));

            size = 3;
            researchCostMultiplier = 1.2f;
            craftTime = 10f;
            rotate = true;
            invertFlip = true;
            group = BlockGroup.liquids;
            itemCapacity = 0;
            liquidCapacity = 50f;

            consumeLiquid(Liquids.water, 10f / 60f);
            consumePower(1f);

            drawer = new DrawMulti(
                new DrawRegion("-bottom"),
                new DrawLiquidTile(Liquids.water, 2f),
                new DrawBubbles(Color.valueOf("7693e3")) {{
                    sides = 10;
                    recurrence = 3f;
                    spread = 6f;
                    radius = 1.5f;
                    amount = 20;
                }},
                new DrawRegion(),
                new DrawLiquidOutputs(),
                new DrawGlowRegion() {{
                    alpha = 0.7f;
                    color = Color.valueOf("c4bdf3");
                    glowIntensity = 0.3f;
                    glowScale = 6f;
                }}
            );

            ambientSound = Sounds.loopElectricHum;
            ambientSoundVolume = 0.08f;

            regionRotated1 = 3;
            outputLiquids = LiquidStack.with(
                SpaceDustryItems.oxygen, 4f / 60f, 
                Liquids.hydrogen, 6f / 60f
            );
            liquidOutputDirections = new int[]{1, 3};
        }};
        
        bgsaArcPrintFabricator = new GenericCrafter("bgsa-arc-print-fabricator") {{
            requirements(Category.crafting, ItemStack.with(
                Items.beryllium, 20,
                Items.silicon, 10,
                Items.graphite, 20
            ));

            size = 3;
            craftTime = 120f;
            hasPower = true;
            hasItems = true;

            consumePower(0.5f); 

            consumeItems(ItemStack.with(
                Items.beryllium, 4,
                Items.silicon, 2,
                Items.graphite, 4
            ));

            outputItem = new ItemStack(SpaceDustryItems.bgsaProcessor, 1);

            drawer = new DrawMulti(
                new DrawDefault(),
                new DrawGlowRegion() {{
                    color = Color.valueOf("93bbfb");
                    alpha = 0.6f;
                    glowIntensity = 0.5f;
                    glowScale = 5f;
                }}
            );

            ambientSound = Sounds.loopElectricHum;
            ambientSoundVolume = 0.14f;
        }};
    }
}
