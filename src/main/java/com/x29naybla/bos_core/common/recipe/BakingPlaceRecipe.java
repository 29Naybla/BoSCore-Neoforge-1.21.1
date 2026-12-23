package com.x29naybla.bos_core.common.recipe;

import net.minecraft.recipebook.PlaceRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;

public interface BakingPlaceRecipe<T> extends PlaceRecipe<T> {
    @Override
    default void placeRecipe(int width, int height, int outputSlot, @NotNull RecipeHolder<?> recipe, @NotNull Iterator<T> ingredients, int maxAmount) {
        if (!(recipe.value() instanceof BakingShapedRecipe shapedRecipe)) {
            PlaceRecipe.super.placeRecipe(width, height, outputSlot, recipe, ingredients, maxAmount);
            return;
        }

        int xOffset = (width - shapedRecipe.getWidth()) / 2;
        int yOffset = (height - shapedRecipe.getHeight()) / 2;

        for (int y = yOffset; y < yOffset + shapedRecipe.getHeight(); y++) {
            for (int x = xOffset; x < xOffset + shapedRecipe.getWidth(); x++) {
                if (!ingredients.hasNext()) return;
                this.addItemToSlot(ingredients.next(), x + y * width, maxAmount, x, y);
            }
        }
    }
}
