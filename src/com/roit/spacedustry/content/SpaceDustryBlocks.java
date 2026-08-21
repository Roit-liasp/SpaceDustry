/*
 * Copyright (c) 2026 roit
 * SPDX-License-Identifier: BSD-3-Clause
 */

package com.roit.spacedustry.content;

import arc.graphics.Color;
import com.roit.spacedustry.world.blocks.production.AssemblyMachine;
import com.roit.spacedustry.world.blocks.production.MultiHeatProducer;
import com.roit.spacedustry.world.blocks.production.MultiRecipeCrafter;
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
    public static Block oxyhydrogenMixer;
    public static Block oxyhydrogenHeater;
    public static Block bgsaArcPrintFabricator;
    public static Block assemblyMachine;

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

        oxyhydrogenMixer = new GenericCrafter("oxyhydrogen-mixer") {{
            requirements(Category.crafting, ItemStack.with(
                Items.beryllium, 60,
                Items.silicon, 40
            ));

            size = 3;
            craftTime = 20f;
            hasLiquids = true;
            hasPower = true;

            consumePower(0.2f);

            consumeLiquid(SpaceDustryItems.oxygen, 3f / 60f);
            consumeLiquid(Liquids.hydrogen, 6f / 60f);

            outputLiquid = new LiquidStack(SpaceDustryItems.oxyhydrogen, 9f / 60f);

            drawer = new DrawMulti(
                new DrawRegion("-bottom"),
                new DrawBlurSpin("-rotator", 18f) {{
                    blurThresh = 0.6f;
                }},
                new DrawDefault()
            );

            ambientSound = Sounds.loopMachine;
            ambientSoundVolume = 0.5f;
        }};
        
        oxyhydrogenHeater = new MultiHeatProducer("oxyhydrogen-heater") {{
            requirements(Category.crafting, ItemStack.with(
                Items.beryllium, 100,
                Items.silicon, 80,
                Items.tungsten, 50
            ));

            size = 3;
            health = 500;
            hasPower = true;
            hasLiquids = true;

            consumePower(0.2f);
 
            drawer = new DrawMulti(
                new DrawRegion("-bottom"),
                new DrawBlurSpin("-rotator", 30f) {{
                    blurThresh = 0.6f;
                }},
                new DrawDefault(),
                new DrawHeatOutput(),
                new DrawGlowRegion() {{
                    color = Color.valueOf("ff8e42");
                    alpha = 0.8f;
                    glowIntensity = 0.8f;
                    glowScale = 6f;
                }}
            );

            recipes.add(
                new MultiHeatProducer.HeatRecipe(SpaceDustryItems.oxyhydrogen, 9f, 3.5f),
                new MultiHeatProducer.HeatRecipe(Liquids.hydrogen, 6f, 1.0f)
            );

            ambientSound = Sounds.loopThruster;
            ambientSoundVolume = 0.2f;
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

        assemblyMachine = new AssemblyMachine("assembly-machine-1") {{
            requirements(Category.crafting, ItemStack.with(
                Items.tungsten, 30,
                SpaceDustryItems.bgsaProcessor, 10,
                Items.beryllium, 40,
                Items.graphite, 20,
                Items.silicon, 20
            ));

            size = 3;
            health = 650;
            itemCapacity = 30;
            liquidCapacity = 0f;
            hasPower = true;
            hasItems = true;

            consumePower(2.0f);

            recipes.add(new MultiRecipeCrafter.Recipe(
                ItemStack.with(Items.beryllium, 4, Items.silicon, 2, Items.graphite, 4),
                null,
                ItemStack.with(SpaceDustryItems.bgsaProcessor, 1),
                null,
                115f
            ));

            // The second recipe, for example.
            // recipes.add(new MultiRecipeCrafter.Recipe(
            //     ItemStack.with(Items.thorium, 4, Items.sand, 10),
            //     null,
            //     ItemStack.with(Items.phaseFabric, 1),
            //     null,
            //     160f
            // ));

            ambientSound = Sounds.loopMachine;
            ambientSoundVolume = 0.25f;
        }};

    }
}
