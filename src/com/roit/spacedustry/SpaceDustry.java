/*
 * Copyright (c) 2026 roit
 * SPDX-License-Identifier: BSD-3-Clause
 */

package com.roit.spacedustry;

import arc.Core;
import arc.Events;
import arc.util.Log;
import com.roit.spacedustry.content.SpaceDustryBlocks;
import com.roit.spacedustry.content.SpaceDustryItems;
import com.roit.spacedustry.content.SpaceDustryTechTree;
import com.roit.spacedustry.ui.SpaceDustryCalcDialog;
import com.roit.spacedustry.SpaceDustrySettings;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.content.UnitTypes;
import mindustry.game.EventType;
import mindustry.game.EventType.ClientLoadEvent;
import mindustry.game.EventType.Trigger;
import mindustry.mod.Mod;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.ui.Styles;
import mindustry.world.Block;
import mindustry.world.blocks.units.UnitFactory;
import mindustry.world.blocks.units.UnitFactory.UnitPlan;

public class SpaceDustry extends Mod {

    public SpaceDustry() {
        Log.info("Loading SpaceDustry...");
    }

    @Override
    public void loadContent() {
        SpaceDustryItems.load();
        SpaceDustryBlocks.load();
        SpaceDustryTechTree.load();

        addProcessorToPlan(Blocks.tankFabricator, UnitTypes.stell, 4);
        addProcessorToPlan(Blocks.mechFabricator, UnitTypes.merui, 4);
        addProcessorToPlan(Blocks.shipFabricator, UnitTypes.elude, 4);

        Log.info("Plans patched before Block.init()");
    }

    @Override
    public void init() {
        forceEnableItem(Blocks.tankFabricator);
        forceEnableItem(Blocks.mechFabricator);
        forceEnableItem(Blocks.shipFabricator);

        SpaceDustrySettings.init();

        Events.on(ClientLoadEvent.class, e -> {
            SpaceDustrySettings.applyGlobalHeatPatches();
        });


        Log.info("bgsaProcessor id: @", SpaceDustryItems.bgsaProcessor.id);
        if (Blocks.mechFabricator instanceof UnitFactory uf) {
            Log.info("mechFabricator itemFilter length: @", uf.itemFilter != null ? uf.itemFilter.length : -1);
            Log.info("itemFilter[@] = @", SpaceDustryItems.bgsaProcessor.id, uf.itemFilter != null && SpaceDustryItems.bgsaProcessor.id < uf.itemFilter.length ? uf.itemFilter[SpaceDustryItems.bgsaProcessor.id] : "OUT OF BOUNDS");

            for (UnitPlan p : uf.plans) {
                Log.info("  plan unit=@ reqs=@", p.unit.name, p.requirements.length);
            }
        }

        Events.on(ClientLoadEvent.class, e -> {
            SpaceDustryCalcDialog dialog = new SpaceDustryCalcDialog();
 
            Vars.ui.hudGroup.fill(t -> {
                t.bottom().left().margin(10f);
                t.button("[cyan]\uE88B", Styles.cleart, () -> dialog.show())
                    .size(48f, 48f)
                    .tooltip(Core.bundle.get("sd.ui.hud.tooltip", "SpaceDustry"));
            });
        });
    }

    private void addProcessorToPlan(Block factoryBlock, mindustry.type.UnitType unit, int amount) {
        if (factoryBlock instanceof UnitFactory factory) {
            for (UnitPlan plan : factory.plans) {
                if (plan.unit == unit) {
                    ItemStack[] oldReqs = plan.requirements;
                    ItemStack[] newReqs = new ItemStack[oldReqs.length + 1];
                    System.arraycopy(oldReqs, 0, newReqs, 0, oldReqs.length);
                    newReqs[oldReqs.length] = new ItemStack(SpaceDustryItems.bgsaProcessor, amount);

                    plan.requirements = newReqs;
                }
            }
        }
    }

    private void forceEnableItem(Block factoryBlock) {
        if (!(factoryBlock instanceof UnitFactory factory)) return;
        Item item = SpaceDustryItems.bgsaProcessor;
        if (item == null) return;

        int id = item.id;

        if (factory.itemFilter == null) {
            factory.itemFilter = new boolean[id + 1];
        } else if (id >= factory.itemFilter.length) {
            boolean[] newFilter = new boolean[id + 1];
            System.arraycopy(factory.itemFilter, 0, newFilter, 0, factory.itemFilter.length);
            factory.itemFilter = newFilter;
        }

        factory.itemFilter[id] = true;
        Log.info("itemFilter[@] set for item id @", factoryBlock.name, id);
    }
}
