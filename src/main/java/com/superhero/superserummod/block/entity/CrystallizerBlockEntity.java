package com.superhero.superserummod.block.entity;

import com.superhero.superserummod.menu.CrystallizerMenu;
import com.superhero.superserummod.recipe.CrystallizingInput;
import com.superhero.superserummod.recipe.CrystallizingRecipe;
import com.superhero.superserummod.registry.ModBlockEntities;
import com.superhero.superserummod.registry.ModFluids;
import com.superhero.superserummod.registry.ModItems;
import com.superhero.superserummod.registry.ModRecipes;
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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

public class CrystallizerBlockEntity
  extends AbstractFuelMachineBlockEntity<CrystallizingRecipe>
{
  public static final int BUCKET_SLOT = 0;
  public static final int FUEL_SLOT = 1;
  public static final int OUTPUT_SLOT = 2;
  public static final int TANK_CAPACITY = 4000;

  private final FluidTank solutionTank = new FluidTank(TANK_CAPACITY, stack ->
    stack.is(ModFluids.SUPERIUM_SOLUTION.get())
  ) {
    @Override
    protected void onContentsChanged() {
      setChanged();
    }
  };

  private final IItemHandler bucketHandler = new RangedWrapper(
    items,
    BUCKET_SLOT,
    BUCKET_SLOT + 1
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

  public CrystallizerBlockEntity(BlockPos pos, BlockState state) {
    super(ModBlockEntities.CRYSTALLIZER.get(), pos, state, 3, FUEL_SLOT);
  }

  @Override
  protected boolean isItemValidForSlot(int slot, ItemStack stack) {
    return switch (slot) {
      case BUCKET_SLOT -> stack.is(ModItems.SUPERIUM_SOLUTION_BUCKET.get());
      case OUTPUT_SLOT -> false;
      default -> super.isItemValidForSlot(slot, stack);
    };
  }

  @Override
  protected void tickServer(Level level, BlockPos pos, BlockState state) {
    handleBucket();
    super.tickServer(level, pos, state);
  }

  private void handleBucket() {
    if (
      items
        .getStackInSlot(BUCKET_SLOT)
        .is(ModItems.SUPERIUM_SOLUTION_BUCKET.get()) &&
      solutionTank.getSpace() >= FluidType.BUCKET_VOLUME
    ) {
      solutionTank.fill(
        new FluidStack(
          ModFluids.SUPERIUM_SOLUTION.get(),
          FluidType.BUCKET_VOLUME
        ),
        IFluidHandler.FluidAction.EXECUTE
      );
      items.setStackInSlot(BUCKET_SLOT, new ItemStack(Items.BUCKET));
    }
  }

  @Override
  protected Optional<CrystallizingRecipe> findRecipe(Level level) {
    if (solutionTank.isEmpty()) {
      return Optional.empty();
    }
    return level
      .getRecipeManager()
      .getRecipeFor(
        ModRecipes.CRYSTALLIZING_TYPE.get(),
        new CrystallizingInput(solutionTank.getFluid()),
        level
      )
      .map(RecipeHolder::value);
  }

  @Override
  protected boolean canOutput(CrystallizingRecipe recipe) {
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
  protected int getWorkTime(CrystallizingRecipe recipe) {
    return recipe.crystallizeTime();
  }

  @Override
  protected void craft(CrystallizingRecipe recipe) {
    solutionTank.drain(
      recipe.fluid().amount(),
      IFluidHandler.FluidAction.EXECUTE
    );
    ItemStack result = recipe.result();
    ItemStack output = items.getStackInSlot(OUTPUT_SLOT);
    items.setStackInSlot(
      OUTPUT_SLOT,
      output.isEmpty()
        ? result.copy()
        : output.copyWithCount(output.getCount() + result.getCount())
    );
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
      case UP -> bucketHandler;
      case DOWN -> outputHandler;
      default -> fuelHandler;
    };
  }

  // GUI sync: 0-3 from the base class, 4 = solution amount
  @Override
  protected int getDataCount() {
    return 5;
  }

  @Override
  protected int getDataValue(int index) {
    return index == 4
      ? solutionTank.getFluidAmount()
      : super.getDataValue(index);
  }

  @Override
  public Component getDisplayName() {
    return Component.translatable("block.superserummod.crystallizer");
  }

  @Override
  public AbstractContainerMenu createMenu(
    int id,
    Inventory inventory,
    Player player
  ) {
    return new CrystallizerMenu(id, inventory, this, data);
  }

  @Override
  protected void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.put("solution", solutionTank.writeToNBT(registries, new CompoundTag()));
  }

  @Override
  protected void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    if (tag.contains("solution")) {
      solutionTank.readFromNBT(registries, tag.getCompound("solution"));
    }
  }
}
