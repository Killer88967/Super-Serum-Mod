package com.superhero.superserummod.menu;

import com.superhero.superserummod.block.entity.AbstractFuelMachineBlockEntity;
import com.superhero.superserummod.block.entity.MixerBlockEntity;
import com.superhero.superserummod.registry.ModBlocks;
import com.superhero.superserummod.registry.ModMenuTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class MixerMenu extends AbstractContainerMenu {
  private static final int MACHINE_SLOTS = 7;
  private static final int INV_START = MACHINE_SLOTS;
  private static final int INV_END = INV_START + 36;

  private final ContainerLevelAccess access;
  private final ContainerData data;

  // client side, opened from the packet
  public MixerMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
    this(
      id,
      inventory,
      (MixerBlockEntity) inventory.player
        .level()
        .getBlockEntity(buf.readBlockPos()),
      new SimpleContainerData(6)
    );
  }

  // server side
  public MixerMenu(
    int id,
    Inventory inventory,
    MixerBlockEntity mixer,
    ContainerData data
  ) {
    super(ModMenuTypes.MIXER.get(), id);
    this.access = ContainerLevelAccess.create(
      mixer.getLevel(),
      mixer.getBlockPos()
    );
    this.data = data;
    checkContainerDataCount(data, 6);

    // added in slot-index order so menu index == handler index for slots 0-6
    ItemStackHandler items = mixer.getItems();
    addSlot(new SlotItemHandler(items, 0, 50, 17));
    addSlot(new SlotItemHandler(items, 1, 68, 17));
    addSlot(new SlotItemHandler(items, 2, 86, 17));
    addSlot(new SlotItemHandler(items, MixerBlockEntity.FUEL_SLOT, 68, 53));
    addSlot(new SlotItemHandler(items, MixerBlockEntity.WATER_SLOT, 28, 53));
    addSlot(
      new SlotItemHandler(items, MixerBlockEntity.BUCKET_IN_SLOT, 154, 17)
    );
    addSlot(
      new SlotItemHandler(items, MixerBlockEntity.BUCKET_OUT_SLOT, 154, 53)
    );

    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 9; col++) {
        addSlot(
          new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18)
        );
      }
    }
    for (int col = 0; col < 9; col++) {
      addSlot(new Slot(inventory, col, 8 + col * 18, 142));
    }

    addDataSlots(data);
  }

  public boolean isLit() {
    return data.get(0) > 0;
  }

  public int getBurnScaled(int pixels) {
    int duration = data.get(1);
    return duration == 0 ? 0 : (data.get(0) * pixels) / duration;
  }

  public int getProgressScaled(int pixels) {
    int max = data.get(3);
    return max == 0 ? 0 : (data.get(2) * pixels) / max;
  }

  public int getWater() {
    return data.get(4);
  }

  public int getSolution() {
    return data.get(5);
  }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    Slot slot = slots.get(index);
    if (!slot.hasItem()) {
      return ItemStack.EMPTY;
    }

    ItemStack stack = slot.getItem();
    ItemStack original = stack.copy();

    if (index < MACHINE_SLOTS) {
      if (!moveItemStackTo(stack, INV_START, INV_END, true)) {
        return ItemStack.EMPTY;
      }
    } else if (stack.is(Items.WATER_BUCKET)) {
      if (!moveTo(stack, MixerBlockEntity.WATER_SLOT)) {
        return ItemStack.EMPTY;
      }
    } else if (stack.is(Items.BUCKET)) {
      if (!moveTo(stack, MixerBlockEntity.BUCKET_IN_SLOT)) {
        return ItemStack.EMPTY;
      }
    } else if (AbstractFuelMachineBlockEntity.isFuel(stack)) {
      if (
        !moveTo(stack, MixerBlockEntity.FUEL_SLOT) &&
        !moveItemStackTo(stack, 0, MixerBlockEntity.INGREDIENT_SLOTS, false)
      ) {
        return ItemStack.EMPTY;
      }
    } else if (
      !moveItemStackTo(stack, 0, MixerBlockEntity.INGREDIENT_SLOTS, false)
    ) {
      return ItemStack.EMPTY;
    }

    if (stack.isEmpty()) {
      slot.setByPlayer(ItemStack.EMPTY);
    } else {
      slot.setChanged();
    }

    if (stack.getCount() == original.getCount()) {
      return ItemStack.EMPTY;
    }

    slot.onTake(player, stack);
    return original;
  }

  private boolean moveTo(ItemStack stack, int machineSlot) {
    return moveItemStackTo(stack, machineSlot, machineSlot + 1, false);
  }

  @Override
  public boolean stillValid(Player player) {
    return stillValid(access, player, ModBlocks.MIXER.get());
  }
}
