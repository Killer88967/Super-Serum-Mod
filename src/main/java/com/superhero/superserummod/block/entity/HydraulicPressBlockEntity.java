package com.superhero.superserummod.block.entity;

import com.superhero.superserummod.block.HydraulicPressBlock;
import com.superhero.superserummod.menu.HydraulicPressMenu;
import com.superhero.superserummod.recipe.PressingRecipe;
import com.superhero.superserummod.registry.ModBlockEntities;
import com.superhero.superserummod.registry.ModRecipes;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

public class HydraulicPressBlockEntity
  extends BlockEntity
  implements MenuProvider
{
  public static final int INPUT_SLOT = 0;
  public static final int FUEL_SLOT = 1;
  public static final int OUTPUT_SLOT = 2;

  private final ItemStackHandler items = new ItemStackHandler(3) {
    @Override
    protected void onContentsChanged(int slot) {
      setChanged();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
      return switch (slot) {
        case FUEL_SLOT -> stack.getBurnTime(RecipeType.SMELTING) > 0;
        case OUTPUT_SLOT -> false;
        default -> true;
      };
    }
  };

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

  private int litTime;
  private int litDuration;
  private int progress;
  private int prevProgress; // client only, for smooth interpolation
  private int maxProgress = 200;

  private final ContainerData data = new ContainerData() {
    @Override
    public int get(int index) {
      return switch (index) {
        case 0 -> litTime;
        case 1 -> litDuration;
        case 2 -> progress;
        case 3 -> maxProgress;
        default -> 0;
      };
    }

    @Override
    public void set(int index, int value) {
      switch (index) {
        case 0 -> litTime = value;
        case 1 -> litDuration = value;
        case 2 -> progress = value;
        case 3 -> maxProgress = value;
      }
    }

    @Override
    public int getCount() {
      return 4;
    }
  };

  public HydraulicPressBlockEntity(BlockPos pos, BlockState state) {
    super(ModBlockEntities.HYDRAULIC_PRESS.get(), pos, state);
  }

  public static void tick(
    Level level,
    BlockPos pos,
    BlockState state,
    HydraulicPressBlockEntity press
  ) {
    boolean changed = false;

    if (press.isLit()) {
      press.litTime--;
    }

    Optional<RecipeHolder<PressingRecipe>> recipe = press.findRecipe(level);
    boolean canPress =
      recipe.isPresent() && press.canOutput(recipe.get().value().result());

    if (!press.isLit() && canPress) {
      ItemStack fuel = press.items.getStackInSlot(FUEL_SLOT);
      int burnTime = fuel.getBurnTime(RecipeType.SMELTING);
      if (burnTime > 0) {
        press.litTime = burnTime;
        press.litDuration = burnTime;
        ItemStack remainder = fuel.getCraftingRemainingItem(); // lava bucket -> bucket
        press.items.extractItem(FUEL_SLOT, 1, false);
        if (
          press.items.getStackInSlot(FUEL_SLOT).isEmpty() &&
          !remainder.isEmpty()
        ) {
          press.items.setStackInSlot(FUEL_SLOT, remainder);
        }
        changed = true;
      }
    }

    if (press.isLit() && canPress) {
      PressingRecipe current = recipe.get().value();
      press.maxProgress = current.pressTime();
      if (++press.progress >= press.maxProgress) {
        press.craft(current);
        press.progress = 0;
      }
      changed = true;
    } else if (press.progress > 0) {
      press.progress = Math.max(0, press.progress - 2); // cools off like a furnace
      changed = true;
    }

    boolean pressingNow = press.isLit() && canPress;
    BlockState newState = state
      .setValue(HydraulicPressBlock.LIT, press.isLit())
      .setValue(HydraulicPressBlock.PRESSING, pressingNow);
    if (newState != state) {
      level.setBlock(pos, newState, Block.UPDATE_ALL);
      state = newState;
      changed = true;
    }

    if (changed) {
      setChanged(level, pos, state);
    }
  }

  public static void clientTick(
    Level level,
    BlockPos pos,
    BlockState state,
    HydraulicPressBlockEntity press
  ) {
    press.prevProgress = press.progress;
    if (state.getValue(HydraulicPressBlock.PRESSING)) {
      if (++press.progress >= press.maxProgress) {
        press.progress = 0;
        press.prevProgress = 0;
      }
    } else if (press.progress > 0) {
      press.progress = Math.max(0, press.progress - 4);
    }
  }

  /** 0 = head fully up, 1 = head fully down */
  public float getPressAmount(float partialTick) {
    if (maxProgress <= 0) {
      return 0f;
    }
    float t = Mth.lerp(partialTick, prevProgress, progress) / maxProgress;
    if (t < 0.8f) {
      float down = t / 0.8f;
      return down * down; // speeds up as it goes down
    }
    return 1f - (t - 0.8f) / 0.2f; // lifts back up
  }

  private Optional<RecipeHolder<PressingRecipe>> findRecipe(Level level) {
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
      );
  }

  private boolean canOutput(ItemStack result) {
    ItemStack output = items.getStackInSlot(OUTPUT_SLOT);
    if (output.isEmpty()) {
      return true;
    }
    return (
      ItemStack.isSameItemSameComponents(output, result) &&
      output.getCount() + result.getCount() <= output.getMaxStackSize()
    );
  }

  private void craft(PressingRecipe recipe) {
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

  public boolean isLit() {
    return litTime > 0;
  }

  public ItemStackHandler getItems() {
    return items;
  }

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

  public void dropContents() {
    SimpleContainer container = new SimpleContainer(items.getSlots());
    for (int i = 0; i < items.getSlots(); i++) {
      container.setItem(i, items.getStackInSlot(i));
    }
    Containers.dropContents(level, worldPosition, container);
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

  @Override
  public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
    CompoundTag tag = super.getUpdateTag(registries);
    tag.putInt("progress", progress);
    tag.putInt("max_progress", maxProgress);
    return tag;
  }

  @Override
  public Packet<ClientGamePacketListener> getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  @Override
  protected void saveAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.saveAdditional(tag, registries);
    tag.put("inventory", items.serializeNBT(registries));
    tag.putInt("lit_time", litTime);
    tag.putInt("lit_duration", litDuration);
    tag.putInt("progress", progress);
    tag.putInt("max_progress", maxProgress);
  }

  @Override
  protected void loadAdditional(
    CompoundTag tag,
    HolderLookup.Provider registries
  ) {
    super.loadAdditional(tag, registries);
    if (tag.contains("inventory")) {
      items.deserializeNBT(registries, tag.getCompound("inventory"));
    }
    litTime = tag.getInt("lit_time");
    litDuration = tag.getInt("lit_duration");
    progress = tag.getInt("progress");
    maxProgress = tag.getInt("max_progress");
  }
}
