package com.roit.spacedustry.world.blocks.production;

import arc.Core;
import arc.math.Mathf;
import arc.struct.Seq;
import com.roit.spacedustry.SpaceDustrySettings;
import mindustry.gen.Building;
import mindustry.graphics.Pal;
import mindustry.type.Liquid;
import mindustry.ui.Bar;
import mindustry.world.blocks.heat.HeatProducer;

public class MultiHeatProducer extends HeatProducer {

    public Seq<HeatRecipe> recipes = new Seq<>();

    public MultiHeatProducer(String name) {
        super(name);
        hasLiquids = true;
        liquidCapacity = 30f;
        heatOutput = 0f;
    }

    @Override
    public void setBars() {
        super.setBars();

        addBar("heat", (MultiHeatProducerBuild entity) -> new Bar(
            () -> Core.bundle.get("sd.bar.heat", "Heat") + ": " + SpaceDustrySettings.formatHeat(entity.heat),
            () -> Pal.lightOrange,
            () -> entity.targetHeat > 0 ? entity.heat / entity.targetHeat : 0f
        ));
    }

    public static class HeatRecipe {
        public Liquid liquid;
        public float amountPerSecond;
        public float heatOutput;

        public HeatRecipe(Liquid liquid, float amountPerSecond, float heatOutput) {
            this.liquid = liquid;
            this.amountPerSecond = amountPerSecond;
            this.heatOutput = heatOutput;
        }
    }

    public class MultiHeatProducerBuild extends HeatProducerBuild {
        public float targetHeat = 0f;

        @Override
        public boolean acceptLiquid(Building source, Liquid liquid) {
            return liquids.get(liquid) < liquidCapacity 
                && recipes.contains(r -> r.liquid == liquid);
        }

        @Override
        public void updateTile() {
            HeatRecipe activeRecipe = null;

            for (HeatRecipe recipe : recipes) {
                if (liquids.get(recipe.liquid) > 0.001f) {
                    activeRecipe = recipe;
                    break;
                }
            }

            boolean working = false;

            if (activeRecipe != null && enabled && efficiency > 0) {
                float consumeAmount = activeRecipe.amountPerSecond / 60f * delta();
                if (liquids.get(activeRecipe.liquid) >= consumeAmount) {
                    liquids.remove(activeRecipe.liquid, consumeAmount);
                    targetHeat = activeRecipe.heatOutput * efficiency;
                    working = true;
                }
            }

            if (working) {
                warmup = Mathf.approachDelta(warmup, efficiency, warmupRate);
                heat = Mathf.approachDelta(heat, targetHeat, warmupRate * targetHeat);
                totalProgress += warmup * delta();
            } else {
                targetHeat = 0f;
                warmup = Mathf.approachDelta(warmup, 0f, warmupRate);
                heat = Mathf.approachDelta(heat, 0f, warmupRate * 2f);
            }
        }

        @Override
        public boolean shouldAmbientSound() {
            return warmup > 0.001f;
        }
    }
}
