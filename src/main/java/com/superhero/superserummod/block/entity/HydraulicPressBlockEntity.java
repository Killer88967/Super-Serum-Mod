package com.superhero.superserummod.block.entity;

import com.superhero.superserummod.menu.HydraulicPressMenu;
import com.superhero.superserummod.recipe.PressingRecipe;
import com.superhero.superserummod.registry.ModBlockEntities;
import com.superhero.superserummod.registry.ModRecipes;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

public class HydraulicPressBlockEntity
  extends AbstractFuelMachineBlockEntity<PressingRecipe>
{
  public static final int INPUT_SLOT = 0;
  public static final int FUEL_SLOT = 1;
  public static final int OUTPUT_SLOT = 2;

  // per-side views for hoppers/pipes, same layout as a furnace
  private final IItemHandler inputHandler = new RangedWrapper(
    items,
    INPUT_SLOT,
    INPUT_SLOT + 1
  );
  private final IItemHandler fuelHandler = new RangedWrapper(
    items,
    FUEL_SLOT,
    FUEL_SLOT + 1
  );
  private final IItemHandler outputHandler = new RangedWrapper(
    items,
    OUTPUT_SLOT,
    OUTPUT_SLOT + 1
  );

  public HydraulicPressBlockEntity(BlockPos pos, BlockState state) {
    super(ModBlockEntities.HYDRAULIC_PRESS.get(), pos, state, 3, FUEL_SLOT);
  }

  @Override
  protected boolean isItemValidForSlot(int slot, ItemStack stack) {
    return slot != OUTPUT_SLOT && super.isItemValidForSlot(slot, stack);
  }

  @Override
  protected Optional<PressingRecipe> findRecipe(Level level) {
    ItemStack input = items.getStackInSlot(INPUT_SLOT);
    if (input.isEmpty()) {
      return Optional.empty();
    }
    return level
      .getRecipeManager()
      .getRecipeFor(
        ModRecipes.PRESSING_TYPE.get(),
        new SingleRecipeInput(input),
        level
      )
      .map(RecipeHolder::value);
  }

  @Override
  protected boolean canOutput(PressingRecipe recipe) {
    ItemStack result = recipe.result();
    ItemStack output = items.getStackInSlot(OUTPUT_SLOT);
    if (output.isEmpty()) {
      return true;
    }
    return (
      ItemStack.isSameItemSameComponents(output, result) &&
      output.getCount() + result.getCount() <= output.getMaxStackSize()
    );
  }

  @Override
  protected int getWorkTime(PressingRecipe recipe) {
    return recipe.pressTime();
  }

  @Override
  protected void craft(PressingRecipe recipe) {
    ItemStack result = recipe.result();
    ItemStack output = items.getStackInSlot(OUTPUT_SLOT);
    items.extractItem(INPUT_SLOT, 1, false);
    items.setStackInSlot(
      OUTPUT_SLOT,
      output.isEmpty()
        ? result.copy()
        : output.copyWithCount(output.getCount() + result.getCount())
    );
  }

  /** 0 = head fully up, 1 = head fully down */
  public float getPressAmount(float partialTick) {
    float t = getWorkProgress(partialTick);
    if (t < 0.8f) {
      float down = t / 0.8f;
      return down * down; // speeds up as it goes down
    }
    return 1f - (t - 0.8f) / 0.2f; // lifts back up
  }

  @Override
  public IItemHandler getItemHandler(Direction side) {
    if (side == null) {
      return items;
    }
    return switch (side) {
      case UP -> inputHandler;
      case DOWN -> outputHandler;
      default -> fuelHandler;
    };
  }

  @Override
  public Component getDisplayName() {
    return Component.translatable("block.superserummod.hydraulic_press");
  }

  @Override
  public AbstractContainerMenu createMenu(
    int id,
    Inventory inventory,
    Player player
  ) {
    return new HydraulicPressMenu(id, inventory, this, data);
  }
}
