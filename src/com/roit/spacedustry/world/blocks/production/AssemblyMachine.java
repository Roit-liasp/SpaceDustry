/*
 * Copyright (c) 2026 roit
 * SPDX-License-Identifier: BSD-3-Clause
 */

package com.roit.spacedustry.world.blocks.production;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.TextureRegion;
import arc.math.Angles;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.entities.Effect;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;

public class AssemblyMachine extends MultiRecipeCrafter {

    public TextureRegion bottomRegion;
    public TextureRegion rotatorRegion;
    public TextureRegion blurRegion;

    public static final Effect steamRise = new Effect(90f, e -> {
        Draw.color(Color.white, Color.lightGray, e.fin());
        Draw.alpha(0.22f * e.fout());
        
        Angles.randLenVectors(e.id, 1, 2f + e.fin() * 4f, (x, y) -> {
            Fill.circle(e.x + x, e.y + y + (e.fin() * 16f), 2f + e.fin() * 3.5f);
        });
    });

    public AssemblyMachine(String name) {
        super(name);
    }

    @Override
    public void load() {
        super.load();
        bottomRegion = Core.atlas.find(name + "-bottom");
        rotatorRegion = Core.atlas.find(name + "-rotator");
        blurRegion = Core.atlas.find(name + "-rotator-blur");
    }

    public class AssemblyMachineBuild extends MultiRecipeCrafterBuild {
        public float spinSpeed = 0f;
        public float totalRotation = 0f;

        @Override
        public void updateTile() {
            super.updateTile();

            boolean hasPower = efficiency > 0f;
            float targetSpeed = hasPower ? 35f : 0f;

            spinSpeed = Mathf.approachDelta(spinSpeed, targetSpeed, (35f / 120f) * (hasPower ? efficiency : 1f));
            totalRotation += spinSpeed * Time.delta;

            if (spinSpeed > 2f && Mathf.chanceDelta(0.08 * (spinSpeed / 35f))) {
                steamRise.at(x, y);
            }
        }

        @Override
        public void draw() {
            if (bottomRegion.found()) {
                Draw.rect(bottomRegion, x, y);
            }
            
            float blurAlpha = Mathf.clamp((spinSpeed - 10f) / 20f);
            
            if (rotatorRegion.found()) {
                Draw.alpha(1f - blurAlpha);
                Draw.rect(rotatorRegion, x, y, totalRotation);
            }
            
            if (blurRegion.found() && blurAlpha > 0f) {
                Draw.alpha(blurAlpha);
                Draw.rect(blurRegion, x, y, totalRotation);
            }

            Draw.color();
            Draw.rect(region, x, y);
        }
    }
}
