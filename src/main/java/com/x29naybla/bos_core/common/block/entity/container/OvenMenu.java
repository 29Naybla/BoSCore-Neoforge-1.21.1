package com.x29naybla.bos_core.common.block.entity.container;

import com.x29naybla.bos_core.common.block.entity.OvenBlockEntity;
import com.x29naybla.bos_core.common.recipe.AbstractBakingRecipe;
import com.x29naybla.bos_core.common.recipe.BakingServerPlaceRecipe;
import com.x29naybla.bos_core.common.registry.BoSBlocks;
import com.x29naybla.bos_core.common.registry.BoSMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class OvenMenu extends RecipeBookMenu<RecipeWrapper, AbstractBakingRecipe> {
    private static final int GRID_SLOTS = 9;
    private static final int RESULT_SLOT = 9;
    private static final int FUEL_SLOT = 10;
    private static final int INVENTORY_START = 11;
    private static final int INVENTORY_END = INVENTORY_START + 36;

    public final OvenBlockEntity blockEntity;
    private final ContainerData data;
    protected final Level level;
    public final ItemStackHandler inventory;
    private final ContainerLevelAccess canInteractWithCallable;

    public OvenMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv, getBlockEntity(inv, extraData), new SimpleContainerData(4));
    }

    public OvenMenu(int containerId, Inventory inv, BlockEntity blockEntity, ContainerData data) {
        super(BoSMenuTypes.OVEN_MENU.get(), containerId);
        this.blockEntity = ((OvenBlockEntity) blockEntity);
        this.data = data;
        this.level = inv.player.level();
        this.inventory = ((OvenBlockEntity) blockEntity).inventory;
        assert blockEntity.getLevel() != null;
        this.canInteractWithCallable = ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos());

        int index = 0;
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                this.addSlot(new SlotItemHandler(this.blockEntity.inventory, index++, 30 + y * 18, 17 + x * 18));
            }
        }

        this.addSlot(new BoSResultSlot(inv.player, (OvenBlockEntity) blockEntity, this.blockEntity.inventory, 10, 124,17));
        this.addSlot(new BoSFuelSlot(this.blockEntity.inventory, 9, 124,56));

        addPlayerInventory(inv);
        addPlayerHotbar(inv);

        addDataSlots(data);
    }

    private static OvenBlockEntity getBlockEntity(final Inventory playerInventory, final FriendlyByteBuf data) {
        Objects.requireNonNull(playerInventory, "playerInventory cannot be null");
        Objects.requireNonNull(data, "data cannot be null");
        final BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(data.readBlockPos());
        if (blockEntity instanceof OvenBlockEntity ovenBlockEntity) {
            return ovenBlockEntity;
        }
        throw new IllegalStateException("Block entity is not correct! " + blockEntity);
    }

    public boolean isLit() {
        return data.get(0) > 0;
    }

    public boolean isFueled() {
        return blockEntity.getBlockState().getValue(BlockStateProperties.LIT);
    }

    public int getBurnProgress() {
        int progress = this.data.get(0);
        int maxProgress = this.data.get(1);
        int arrowPixelSize = 24;

        return maxProgress != 0 && progress != 0 ? progress * arrowPixelSize / maxProgress : 0;
    }

    public float getLitTime() {
        int litTime = this.data.get(2);
        int fuel = this.data.get(3);
        if (fuel == 0) {
            fuel = 200;
        }

        return Mth.ceil(Mth.clamp((float) litTime / fuel, 0.0F, 1.0F) * 13.0F) + 2;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot sourceSlot = slots.get(index);
        if (!sourceSlot.hasItem()) return ItemStack.EMPTY;

        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();


        if(index >= INVENTORY_START) {
            //this is player inv
            boolean isFuel = AbstractFurnaceBlockEntity.isFuel(sourceStack);

            if (isFuel && !moveItemStackTo(sourceStack, FUEL_SLOT, FUEL_SLOT + 1, false)) {
                if(!moveItemStackTo(sourceStack, 0, GRID_SLOTS, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if(!moveItemStackTo(sourceStack, 0, GRID_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index == RESULT_SLOT) {
            //this is BE output slot
            if(!moveItemStackTo(sourceStack, INVENTORY_START, INVENTORY_END, true)) {
                return ItemStack.EMPTY;
            }
            copyOfSourceStack.onCraftedBy(player.level(), player, copyOfSourceStack.getCount());
        } else {
            //this is BE inv
            if(!moveItemStackTo(sourceStack, INVENTORY_START, INVENTORY_END, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (sourceStack.getCount() == 0) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        sourceSlot.onTake(player, sourceStack);
        return copyOfSourceStack;

    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return stillValid(canInteractWithCallable, player, BoSBlocks.OVEN.get());
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; i++) {
            for (int l = 0; l < 9; l++) {
                this.addSlot(new Slot(playerInventory, l+ i * 9 + 9, 8 + l * 18, 84 + i * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i< 9; i++) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void handlePlacement(boolean placeAll, RecipeHolder<?> recipe, @NotNull ServerPlayer player) {
        if (recipe.value() instanceof AbstractBakingRecipe) {
            new BakingServerPlaceRecipe(this).recipeClicked(player, (RecipeHolder<AbstractBakingRecipe>) recipe, placeAll);
        }
    }

    @Override
    public void fillCraftSlotsStackedContents(@NotNull StackedContents itemHelper) {
        for (int i = 0; i < GRID_SLOTS; i++) {
            itemHelper.accountSimpleStack(inventory.getStackInSlot(i));
        }
    }

    @Override
    public void clearCraftingContent() {
        for (int i = 0; i < GRID_SLOTS; i++) {
            this.inventory.setStackInSlot(i, ItemStack.EMPTY);
        }
    }

    @Override
    public boolean recipeMatches(RecipeHolder<AbstractBakingRecipe> recipe) {
        return recipe.value().matches(new RecipeWrapper(inventory), level);
    }

    @Override
    public int getResultSlotIndex() {
        return RESULT_SLOT;
    }

    @Override
    public int getGridWidth() {
        return 3;
    }

    @Override
    public int getGridHeight() {
        return 3;
    }

    @Override
    public int getSize() {
        return FUEL_SLOT + 1;
    }

    @Override
    public @NotNull RecipeBookType getRecipeBookType() {
        return RecipeBookType.valueOf("BOS_CORE_BAKING");
    }

    @Override
    public boolean shouldMoveToInventory(int slotIndex) {
        return slotIndex < GRID_SLOTS;
    }
}
