/*
 * Copyright (c) 2026 roit
 * SPDX-License-Identifier: BSD-3-Clause
 */

package com.roit.spacedustry.world.blocks.production;

import arc.Core;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.scene.ui.Tooltip;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.gen.Building;
import mindustry.gen.Icon;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.type.Liquid;
import mindustry.type.LiquidStack;
import mindustry.ui.Bar;
import mindustry.ui.Styles;
import mindustry.world.Block;
import mindustry.world.meta.BlockGroup;

public class MultiRecipeCrafter extends Block {

    public Seq<Recipe> recipes = new Seq<>();
    public int selectionColumns = 4;

    public MultiRecipeCrafter(String name) {
        super(name);

        update = true;
        solid = true;
        configurable = true;
        saveConfig = true;
        hasItems = true;
        hasLiquids = true;
        hasPower = true;
        selectionRows = 4;

        config(Integer.class, (MultiRecipeCrafterBuild tile, Integer value) -> {
            tile.currentRecipe = (value >= 0 && value < recipes.size) ? value : -1;
            tile.progress = 0f;
        });

        configClear((MultiRecipeCrafterBuild tile) -> {
            tile.currentRecipe = -1;
            tile.progress = 0f;
        });
    }

    @Override
    public void setBars() {
        super.setBars();

        addBar("progress", (MultiRecipeCrafterBuild entity) -> new Bar(
            () -> Core.bundle.get("bar.progress", "Progress"),
            () -> Pal.ammo,
            () -> entity.progress
        ));
    }

    public static class Recipe {
        public ItemStack[] inputItems = ItemStack.empty;
        public LiquidStack[] inputLiquids = LiquidStack.empty;
        public ItemStack[] outputItems = ItemStack.empty;
        public LiquidStack[] outputLiquids = LiquidStack.empty;
        public float craftTime = 60f;

        public Recipe() {}

        public Recipe(ItemStack[] inputItems, LiquidStack[] inputLiquids, ItemStack[] outputItems, LiquidStack[] outputLiquids, float craftTime) {
            this.inputItems = inputItems != null ? inputItems : ItemStack.empty;
            this.inputLiquids = inputLiquids != null ? inputLiquids : LiquidStack.empty;
            this.outputItems = outputItems != null ? outputItems : ItemStack.empty;
            this.outputLiquids = outputLiquids != null ? outputLiquids : LiquidStack.empty;
            this.craftTime = craftTime;
        }
    }

    public class MultiRecipeCrafterBuild extends Building {
        public float totalProgress = 0f;
        public int currentRecipe = -1;
        public float progress = 0f;
        public float warmup = 0f;

        @Override
        public void buildConfiguration(Table table) {
            Table selection = new Table();
            selection.margin(6f);

            int count = 0;
            for (int i = 0; i < recipes.size; i++) {
                final int index = i;
                Recipe recipe = recipes.get(i);

                selection.button(b -> {
                    TextureRegion icon = getRecipeIcon(recipe);
                    if (icon != null) {
                        b.image(icon).size(32f);
                    } else {
                        b.image(Icon.settings.getRegion()).size(32f);
                    }
                }, Styles.clearTogglei, () -> {
                    configure(currentRecipe == index ? -1 : index);
                    deselect();
                }).size(50f).checked(currentRecipe == index).get().addListener(new Tooltip(t -> buildRecipeTooltip(t, recipe)));

                if (++count % selectionColumns == 0) {
                    selection.row();
                }
            }

            table.add(selection);
        }

        protected TextureRegion getRecipeIcon(Recipe recipe) {
            if (recipe.outputItems != null && recipe.outputItems.length > 0 && recipe.outputItems[0].item != null) {
                return recipe.outputItems[0].item.uiIcon;
            }
            if (recipe.outputLiquids != null && recipe.outputLiquids.length > 0 && recipe.outputLiquids[0].liquid != null) {
                return recipe.outputLiquids[0].liquid.uiIcon;
            }
            if (recipe.inputItems != null && recipe.inputItems.length > 0 && recipe.inputItems[0].item != null) {
                return recipe.inputItems[0].item.uiIcon;
            }
            return Icon.settings.getRegion();
        }

        protected void buildRecipeTooltip(Table t, Recipe recipe) {
            t.background(Styles.black6);
            t.margin(8f);

            Table inTable = new Table();
            if (recipe.inputItems != null) {
                for (ItemStack stack : recipe.inputItems) {
                    inTable.image(stack.item.uiIcon).size(18f);
                    inTable.add(String.valueOf(stack.amount)).padLeft(2f).padRight(6f);
                }
            }
            if (recipe.inputLiquids != null) {
                for (LiquidStack stack : recipe.inputLiquids) {
                    inTable.image(stack.liquid.uiIcon).size(18f);
                    inTable.add(Mathf.round(stack.amount * 60f) + "/s").padLeft(2f).padRight(6f);
                }
            }
            t.add(inTable).left().row();

            t.add("[gray]->[]").padTop(2f).padBottom(2f).row();

            Table outTable = new Table();
            if (recipe.outputItems != null) {
                for (ItemStack stack : recipe.outputItems) {
                    outTable.image(stack.item.uiIcon).size(18f);
                    outTable.add(String.valueOf(stack.amount)).padLeft(2f).padRight(6f);
                }
            }
            if (recipe.outputLiquids != null) {
                for (LiquidStack stack : recipe.outputLiquids) {
                    outTable.image(stack.liquid.uiIcon).size(18f);
                    outTable.add(Mathf.round(stack.amount * 60f) + "/s").padLeft(2f).padRight(6f);
                }
            }
            t.add(outTable).left().row();
        }

        @Override
        public boolean acceptItem(Building source, Item item) {
            if (currentRecipe < 0 || currentRecipe >= recipes.size) return false;
            Recipe r = recipes.get(currentRecipe);
            if (r.inputItems == null) return false;

            for (ItemStack stack : r.inputItems) {
                if (stack.item == item) {
                    return items.get(item) < itemCapacity;
                }
            }
            return false;
        }

        @Override
        public boolean acceptLiquid(Building source, Liquid liquid) {
            if (currentRecipe < 0 || currentRecipe >= recipes.size) return false;
            Recipe r = recipes.get(currentRecipe);
            if (r.inputLiquids == null) return false;

            for (LiquidStack stack : r.inputLiquids) {
                if (stack.liquid == liquid) {
                    return liquids.get(liquid) < liquidCapacity;
                }
            }
            return false;
        }

        @Override
        public void updateTile() {
            if (currentRecipe < 0 || currentRecipe >= recipes.size) {
                warmup = Mathf.approachDelta(warmup, 0f, 0.05f);
                return;
            }

            Recipe recipe = recipes.get(currentRecipe);

            boolean canOutput = true;
            if (recipe.outputItems != null) {
                for (ItemStack stack : recipe.outputItems) {
                    if (items.get(stack.item) + stack.amount > itemCapacity) {
                        canOutput = false;
                        break;
                    }
                }
            }
            if (recipe.outputLiquids != null && canOutput) {
                for (LiquidStack stack : recipe.outputLiquids) {
                    if (liquids.get(stack.liquid) + stack.amount > liquidCapacity) {
                        canOutput = false;
                        break;
                    }
                }
            }

            boolean hasInputs = true;
            if (recipe.inputItems != null) {
                for (ItemStack stack : recipe.inputItems) {
                    if (items.get(stack.item) < stack.amount) {
                        hasInputs = false;
                        break;
                    }
                }
            }
            if (recipe.inputLiquids != null && hasInputs) {
                for (LiquidStack stack : recipe.inputLiquids) {
                    if (liquids.get(stack.liquid) < stack.amount * delta()) {
                        hasInputs = false;
                        break;
                    }
                }
            }

            boolean working = canOutput && hasInputs && enabled && efficiency > 0;

            if (working) {
                if (recipe.inputLiquids != null) {
                    for (LiquidStack stack : recipe.inputLiquids) {
                        liquids.remove(stack.liquid, stack.amount * delta());
                    }
                }

                warmup = Mathf.approachDelta(warmup, efficiency, 0.05f);
                progress += getProgressIncrease(recipe.craftTime);
                totalProgress += delta();

                if (progress >= 1f) {
                    craft(recipe);
                    progress %= 1f;
                }
            } else {
                warmup = Mathf.approachDelta(warmup, 0f, 0.05f);
            }

            if (recipe.outputItems != null) {
                for (ItemStack stack : recipe.outputItems) {
                    dump(stack.item);
                }
            }
            if (recipe.outputLiquids != null) {
                for (LiquidStack stack : recipe.outputLiquids) {
                    dumpLiquid(stack.liquid);
                }
            }
        }

        public void craft(Recipe recipe) {
            if (recipe.inputItems != null) {
                for (ItemStack stack : recipe.inputItems) {
                    items.remove(stack.item, stack.amount);
                }
            }

            if (recipe.outputItems != null) {
                for (ItemStack stack : recipe.outputItems) {
                    items.add(stack.item, stack.amount);
                }
            }
            if (recipe.outputLiquids != null) {
                for (LiquidStack stack : recipe.outputLiquids) {
                    liquids.add(stack.liquid, stack.amount);
                }
            }

            consume();
        }

        @Override
        public Object config() {
            return currentRecipe;
        }

        @Override
        public byte version() {
            return 1;
        }

        @Override
        public void write(Writes write) {
            super.write(write);
            write.i(currentRecipe);
            write.f(progress);
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            currentRecipe = read.i();
            progress = read.f();
        }
    }
}
