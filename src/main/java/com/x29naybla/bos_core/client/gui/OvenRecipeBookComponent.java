package com.x29naybla.bos_core.client.gui;

import com.x29naybla.bos_core.BoSCore;
import com.x29naybla.bos_core.common.recipe.BakingPlaceRecipe;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import javax.annotation.Nonnull;
import java.util.List;

public class OvenRecipeBookComponent extends RecipeBookComponent implements BakingPlaceRecipe<Ingredient> {
    protected static final WidgetSprites RECIPE_BOOK_BUTTONS = new WidgetSprites(
            ResourceLocation.fromNamespaceAndPath(BoSCore.MODID, "recipe_book/oven_enabled"),
            ResourceLocation.fromNamespaceAndPath(BoSCore.MODID, "recipe_book/oven_disabled"),
            ResourceLocation.fromNamespaceAndPath(BoSCore.MODID, "recipe_book/oven_enabled_highlighted"),
            ResourceLocation.fromNamespaceAndPath(BoSCore.MODID, "recipe_book/oven_disabled_highlighted"));

    @Override
    protected void initFilterButtonTextures() {
        this.filterButton.initTextureValues(RECIPE_BOOK_BUTTONS);
    }

    @Override
    @Nonnull
    protected Component getRecipeFilterName() {
        return Component.translatable("recipe_book.bakeable");
    }

    @Override
    public void setupGhostRecipe(RecipeHolder<?> recipe, List<Slot> slots) {
        ItemStack result = recipe.value().getResultItem(this.minecraft.level.registryAccess());
        Slot resultSlot = slots.get(this.menu.getResultSlotIndex());
        this.ghostRecipe.setRecipe(recipe);
        this.ghostRecipe.addIngredient(Ingredient.of(result), resultSlot.x, resultSlot.y);
        this.placeRecipe(this.menu.getGridWidth(), this.menu.getGridHeight(), this.menu.getResultSlotIndex(), recipe, recipe.value().getIngredients().iterator(), 0);
    }
}
