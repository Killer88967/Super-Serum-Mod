package com.superhero.superserummod.block.entity;

import com.superhero.superserummod.menu.MixerMenu;
import com.superhero.superserummod.recipe.MixingInput;
import com.superhero.superserummod.recipe.MixingRecipe;
import com.superhero.superserummod.registry.ModBlockEntities;
import com.superhero.superserummod.registry.ModFluids;
import com.superhero.superserummod.registry.ModItems;
import com.superhero.superserummod.registry.ModRecipes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

public class MixerBlockEntity
  extends AbstractFuelMachineBlockEntity<MixingRecipe>
{
  public static final int INGREDIENT_SLOTS = 3; // slots 0, 1, 2
  public static final int FUEL_SLOT = 3;
  public static final int WATER_SLOT = 4;
  public static final int BUCKET_IN_SLOT = 5;
  public static final int BUCKET_OUT_SLOT = 6;
  public static final int TANK_CAPACITY = 4000;

  private final FluidTank waterTank = new FluidTank(TANK_CAPACITY, stack ->
    stack.is(Fluids.WATER)
  ) {
    @Override
    protected void onContentsChanged() {
      setChanged();
    }
  };

  private final FluidTank solutionTank = new FluidTank(TANK_CAPACITY, stack ->
    stack.is(ModFluids.SUPERIUM_SOLUTION.get())
  ) {
    @Override
    protected void onContentsChanged() {
      setChanged();
    }
  };

  private final IItemHandler ingredientHandler = new RangedWrapper(
    items,
    0,
    INGREDIENT_SLOTS
  );
  private final IItemHandler fuelHandler = new RangedWrapper(
    items,
    FUEL_SLOT,
    FUEL_SLOT + 1
  );
  private final IItemHandler outputHandler = new RangedWrapper(
    items,
    BUCKET_OUT_SLOT,
    BUCKET_OUT_SLOT + 1
  );

  public MixerBlockEntity(BlockPos pos, BlockState state) {
    super(ModBlockEntities.MIXER.get(), pos, state, 7, FUEL_SLOT);
  }

  @Override
  protected boolean isItemValidForSlot(int slot, ItemStack stack) {
    return switch (slot) {
      case WATER_SLOT -> stack.is(Items.WATER_BUCKET);
      case BUCKET_IN_SLOT -> stack.is(Items.BUCKET);
      case BUCKET_OUT_SLOT -> false;
      default -> super.isItemValidForSlot(slot, stack);
    };
  }

  @Override
  protected void tickServer(Level level, BlockPos pos, BlockState state) {
    handleWaterBucket();
    handleSolutionBucket();
    super.tickServer(level, pos, state);
  }

  private void handleWaterBucket() {
    if (
      items.getStackInSlot(WATER_SLOT).is(Items.WATER_BUCKET) &&
      waterTank.getSpace() >= FluidType.BUCKET_VOLUME
    ) {
      waterTank.fill(
        new FluidStack(Fluids.WATER, FluidType.BUCKET_VOLUME),
        IFluidHandler.FluidAction.EXECUTE
      );
      items.setStackInSlot(WATER_SLOT, new ItemStack(Items.BUCKET));
    }
  }

  private void handleSolutionBucket() {
    if (
      items.getStackInSlot(BUCKET_IN_SLOT).is(Items.BUCKET) &&
      items.getStackInSlot(BUCKET_OUT_SLOT).isEmpty() &&
      solutionTank.getFluidAmount() >= FluidType.BUCKET_VOLUME
    ) {
      solutionTank.drain(
        FluidType.BUCKET_VOLUME,
        IFluidHandler.FluidAction.EXECUTE
      );
      items.extractItem(BUCKET_IN_SLOT, 1, false);
      items.setStackInSlot(
        BUCKET_OUT_SLOT,
        new ItemStack(ModItems.SUPERIUM_SOLUTION_BUCKET.get())
      );
    }
  }

  private List<ItemStack> ingredientStacks() {
    List<ItemStack> stacks = new ArrayList<>(INGREDIENT_SLOTS);
    for (int i = 0; i < INGREDIENT_SLOTS; i++) {
      stacks.add(items.getStackInSlot(i));
    }
    return stacks;
  }

  @Override
  protected Optional<MixingRecipe> findRecipe(Level level) {
    List<ItemStack> stacks = ingredientStacks();
    if (stacks.stream().allMatch(ItemStack::isEmpty)) {
      return Optional.empty();
    }
    return level
      .getRecipeManager()
      .getRecipeFor(
        ModRecipes.MIXING_TYPE.get(),
        new MixingInput(stacks, waterTank.getFluid()),
        level
      )
      .map(RecipeHolder::value);
  }

  @Override
  protected boolean canOutput(MixingRecipe recipe) {
    return (
      solutionTank.fill(recipe.result(), IFluidHandler.FluidAction.SIMULATE) ==
      recipe.result().getAmount()
    );
  }

  @Override
  protected int getWorkTime(MixingRecipe recipe) {
    return recipe.mixTime();
  }

  @Override
  protected void craft(MixingRecipe recipe) {
    int[] slots = recipe.findSlots(ingredientStacks());
    if (slots == null) {
      return;
    }
    for (int i = 0; i < slots.length; i++) {
      items.extractItem(slots[i], recipe.ingredients().get(i).count(), false);
    }
    waterTank.drain(recipe.fluid().amount(), IFluidHandler.FluidAction.EXECUTE);
    solutionTank.fill(
      recipe.result().copy(),
      IFluidHandler.FluidAction.EXECUTE
    );
  }

  public FluidTank getWaterTank() {
    return waterTank;
  }

  public FluidTank getSolutionTank() {
    return solutionTank;
  }

  @Override
  public IItemHandler getItemHandler(Direction side) {
    if (side == null) {
      return items;
    }
    return switch (side) {
      case UP -> ingredientHandler;
      case DOWN -> outputHandler;
      default -> fuelHandler;
    };
  }

  // GUI sync: 0-3 from the base class, 4 = water amount, 5 = solution amount
  @Override
  protected int getDataCount() {
    return 6;
  }

  @Override
  protected int getDataValue(int index) {
    return switch (index) {
      case 4 -> waterTank.getFluidAmount();
      case 5 -> solutionTank.getFluidAmount();
      default -> super.getDataValue(index);
    };
  }

  @Override
  public Component getDisplayName() {
    return Component.translatable("block.superserummod.mixer");
  }

  @Override
  public AbstractContainerMenu createMenu(
    int id,
    Inventory inventory,
    Player player
  ) {
    return new MixerMenu(id, inventory, this, data);
  }

  @Override
  protected void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.put("water", waterTank.writeToNBT(registries, new CompoundTag()));
    tag.put("solution", solutionTank.writeToNBT(registries, new CompoundTag()));
  }

  @Override
  protected void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    if (tag.contains("water")) {
      waterTank.readFromNBT(registries, tag.getCompound("water"));
    }
    if (tag.contains("solution")) {
      solutionTank.readFromNBT(registries, tag.getCompound("solution"));
    }
  }
}
