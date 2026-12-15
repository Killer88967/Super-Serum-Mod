package com.superhero.superserummod.block.entity;

import com.superhero.superserummod.block.AbstractMachineBlock;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Base for machines that burn furnace fuel to process a recipe.
 * Subclasses provide the recipe lookup, output check, work time, crafting and hopper sides.
 */
public abstract class AbstractFuelMachineBlockEntity<R>
  extends BlockEntity
  implements MenuProvider, GeoBlockEntity
{
  protected final int fuelSlot;
  protected final ItemStackHandler items;

  protected int litTime;
  protected int litDuration;
  protected int progress;
  protected int prevProgress; // client only, for smooth animation
  protected int maxProgress = 200;
  private static final RawAnimation WORKING_ANIM =
    RawAnimation.begin().thenLoop("working");
  private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop(
    "idle"
  );
  private final AnimatableInstanceCache geoCache =
    GeckoLibUtil.createInstanceCache(this);

  protected final ContainerData data = new ContainerData() {
    @Override
    public int get(int index) {
      return getDataValue(index);
    }

    @Override
    public void set(int index, int value) {
      setDataValue(index, value);
    }

    @Override
    public int getCount() {
      return getDataCount();
    }
  };

  protected AbstractFuelMachineBlockEntity(
    BlockEntityType<?> type,
    BlockPos pos,
    BlockState state,
    int slots,
    int fuelSlot
  ) {
    super(type, pos, state);
    this.fuelSlot = fuelSlot;
    this.items = new ItemStackHandler(slots) {
      @Override
      protected void onContentsChanged(int slot) {
        setChanged();
      }

      @Override
      public boolean isItemValid(int slot, ItemStack stack) {
        return isItemValidForSlot(slot, stack);
      }
    };
  }

  // ---- what each machine implements ----

  protected abstract Optional<R> findRecipe(Level level);

  protected abstract boolean canOutput(R recipe);

  protected abstract int getWorkTime(R recipe);

  protected abstract void craft(R recipe);

  public abstract IItemHandler getItemHandler(Direction side);

  protected boolean isItemValidForSlot(int slot, ItemStack stack) {
    return slot != fuelSlot || isFuel(stack);
  }

  public static boolean isFuel(ItemStack stack) {
    return stack.getBurnTime(RecipeType.SMELTING) > 0;
  }

  // ---- ticking ----

  public static void serverTick(
    Level level,
    BlockPos pos,
    BlockState state,
    AbstractFuelMachineBlockEntity<?> machine
  ) {
    machine.tickServer(level, pos, state);
  }

  public static void clientTick(
    Level level,
    BlockPos pos,
    BlockState state,
    AbstractFuelMachineBlockEntity<?> machine
  ) {
    machine.tickClient(state);
  }

  protected void tickServer(Level level, BlockPos pos, BlockState state) {
    boolean changed = false;

    if (isLit()) {
      litTime--;
    }

    Optional<R> recipe = findRecipe(level).filter(this::canOutput);

    if (!isLit() && recipe.isPresent()) {
      changed |= consumeFuel();
    }

    boolean working = isLit() && recipe.isPresent();
    if (working) {
      maxProgress = getWorkTime(recipe.get());
      if (++progress >= maxProgress) {
        craft(recipe.get());
        progress = 0;
      }
      changed = true;
    } else if (progress > 0) {
      progress = Math.max(0, progress - 2); // cools off like a furnace
      changed = true;
    }

    BlockState newState = state
      .setValue(AbstractMachineBlock.LIT, isLit())
      .setValue(AbstractMachineBlock.WORKING, working);
    if (newState != state) {
      level.setBlock(pos, newState, Block.UPDATE_ALL);
      state = newState;
      changed = true;
    }

    if (changed) {
      setChanged(level, pos, state);
    }
  }

  protected void tickClient(BlockState state) {
    prevProgress = progress;
    if (state.getValue(AbstractMachineBlock.WORKING)) {
      if (++progress >= maxProgress) {
        progress = 0;
        prevProgress = 0;
      }
    } else if (progress > 0) {
      progress = Math.max(0, progress - 4);
    }
  }

  private boolean consumeFuel() {
    ItemStack fuel = items.getStackInSlot(fuelSlot);
    int burnTime = fuel.getBurnTime(RecipeType.SMELTING);
    if (burnTime <= 0) {
      return false;
    }
    litTime = burnTime;
    litDuration = burnTime;
    ItemStack remainder = fuel.getCraftingRemainingItem(); // lava bucket -> bucket
    items.extractItem(fuelSlot, 1, false);
    if (items.getStackInSlot(fuelSlot).isEmpty() && !remainder.isEmpty()) {
      items.setStackInSlot(fuelSlot, remainder);
    }
    return true;
  }

  // ---- helpers ----

  public boolean isLit() {
    return litTime > 0;
  }

  /** 0..1 progress through the current item, smoothed for rendering */
  public float getWorkProgress(float partialTick) {
    return maxProgress <= 0
      ? 0f
      : Mth.lerp(partialTick, prevProgress, progress) / maxProgress;
  }

  public ItemStackHandler getItems() {
    return items;
  }

  public void dropContents() {
    SimpleContainer container = new SimpleContainer(items.getSlots());
    for (int i = 0; i < items.getSlots(); i++) {
      container.setItem(i, items.getStackInSlot(i));
    }
    Containers.dropContents(level, worldPosition, container);
  }

  // ---- GUI sync (override and call super to add more values) ----

  protected int getDataCount() {
    return 4;
  }

  protected int getDataValue(int index) {
    return switch (index) {
      case 0 -> litTime;
      case 1 -> litDuration;
      case 2 -> progress;
      case 3 -> maxProgress;
      default -> 0;
    };
  }

  protected void setDataValue(int index, int value) {
    switch (index) {
      case 0 -> litTime = value;
      case 1 -> litDuration = value;
      case 2 -> progress = value;
      case 3 -> maxProgress = value;
    }
  }

  // ---- client sync + saving ----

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

  @Override
  public void registerControllers(
    AnimatableManager.ControllerRegistrar controllers
  ) {
    // 5 tick blend between working and idle
    controllers.add(
      new AnimationController<>(this, "machine", 5, state ->
        state.setAndContinue(
          getBlockState().getValue(AbstractMachineBlock.WORKING)
            ? WORKING_ANIM
            : IDLE_ANIM
        )
      )
    );
  }

  @Override
  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return geoCache;
  }
}
