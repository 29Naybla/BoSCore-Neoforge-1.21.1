package com.x29naybla.bos_core.common.recipe;

import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;

public class BakingServerPlaceRecipe extends ServerPlaceRecipe<RecipeWrapper, AbstractBakingRecipe> implements BakingPlaceRecipe<Integer> {
    public BakingServerPlaceRecipe(RecipeBookMenu<RecipeWrapper, AbstractBakingRecipe> menu) {
        super(menu);
    }
}
