package com.superhero.superserummod.block.entity;

import com.superhero.superserummod.component.SerumContents;
import com.superhero.superserummod.menu.CentrifugeMenu;
import com.superhero.superserummod.recipe.CentrifugingInput;
import com.superhero.superserummod.recipe.CentrifugingRecipe;
import com.superhero.superserummod.registry.ModBlockEntities;
import com.superhero.superserummod.registry.ModDataComponents;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

public class CentrifugeBlockEntity
  extends AbstractFuelMachineBlockEntity<CentrifugingRecipe>
{
  public static final int BASE_SLOT = 0; // Refined Superium
  public static final int CONTAINER_SLOT = 1; // Glass Vial
  public static final int MODIFIER_SLOT = 2; // decides the serum
  public static final int FUEL_SLOT = 3;
  public static final int OUTPUT_SLOT = 4;

  private final IItemHandler inputHandler = new RangedWrapper(
    items,
    BASE_SLOT,
    MODIFIER_SLOT + 1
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

  public CentrifugeBlockEntity(BlockPos pos, BlockState state) {
    super(ModBlockEntities.CENTRIFUGE.get(), pos, state, 5, FUEL_SLOT);
  }

  @Override
  protected boolean isItemValidForSlot(int slot, ItemStack stack) {
    return slot != OUTPUT_SLOT && super.isItemValidForSlot(slot, stack);
  }

  @Override
  protected Optional<CentrifugingRecipe> findRecipe(Level level) {
    ItemStack base = items.getStackInSlot(BASE_SLOT);
    ItemStack container = items.getStackInSlot(CONTAINER_SLOT);
    ItemStack modifier = items.getStackInSlot(MODIFIER_SLOT);
    if (base.isEmpty() || container.isEmpty() || modifier.isEmpty()) {
      return Optional.empty();
    }
    return level
      .getRecipeManager()
      .getRecipeFor(
        ModRecipes.CENTRIFUGING_TYPE.get(),
        new CentrifugingInput(base, container, modifier),
        level
      )
      .map(RecipeHolder::value);
  }

  @Override
  protected boolean canOutput(CentrifugingRecipe recipe) {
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
  protected int getWorkTime(CentrifugingRecipe recipe) {
    return recipe.spinTime();
  }

  @Override
  protected void craft(CentrifugingRecipe recipe) {
    ItemStack result = recipe.result().copy();

    // hidden botch roll - the serum looks normal until it's injected
    SerumContents contents = result.get(ModDataComponents.SERUM.get());
    if (
      contents != null &&
      level != null &&
      level.random.nextFloat() < recipe.botchChance()
    ) {
      result.set(
        ModDataComponents.SERUM.get(),
        new SerumContents(contents.power(), true)
      );
    }

    consume(BASE_SLOT);
    consume(CONTAINER_SLOT);
    consume(MODIFIER_SLOT);

    ItemStack output = items.getStackInSlot(OUTPUT_SLOT);
    items.setStackInSlot(
      OUTPUT_SLOT,
      output.isEmpty()
        ? result
        : output.copyWithCount(output.getCount() + result.getCount())
    );
  }

  /** Uses one item, leaving its container behind (milk bucket -> bucket) */
  private void consume(int slot) {
    ItemStack remainder = items.getStackInSlot(slot).getCraftingRemainingItem();
    items.extractItem(slot, 1, false);
    if (items.getStackInSlot(slot).isEmpty() && !remainder.isEmpty()) {
      items.setStackInSlot(slot, remainder);
    }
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
    return Component.translatable("block.superserummod.centrifuge");
  }

  @Override
  public AbstractContainerMenu createMenu(
    int id,
    Inventory inventory,
    Player player
  ) {
    return new CentrifugeMenu(id, inventory, this, data);
  }
}
