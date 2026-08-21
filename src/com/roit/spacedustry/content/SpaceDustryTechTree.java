/*
 * Copyright (c) 2026 roit
 * SPDX-License-Identifier: BSD-3-Clause
 */

package com.roit.spacedustry.content;

import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.content.TechTree.TechNode;
import mindustry.type.ItemStack;

public class SpaceDustryTechTree {

    public static void load() {
        TechNode furnaceNode = Blocks.siliconArcFurnace.techNode;
        if (furnaceNode != null) {
            new TechNode(
                furnaceNode, 
                SpaceDustryBlocks.bgsaArcPrintFabricator, 
                SpaceDustryBlocks.bgsaArcPrintFabricator.researchRequirements()
            );
        }

        TechNode siliconNode = Items.silicon.techNode;
        if (siliconNode != null) {
            new TechNode(
                siliconNode, 
                SpaceDustryItems.bgsaProcessor, 
                ItemStack.empty
            );
        }
    }
}
