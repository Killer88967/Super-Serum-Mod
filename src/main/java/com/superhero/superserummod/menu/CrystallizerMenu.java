package com.superhero.superserummod.menu;

import com.superhero.superserummod.block.entity.AbstractFuelMachineBlockEntity;
import com.superhero.superserummod.block.entity.CrystallizerBlockEntity;
import com.superhero.superserummod.registry.ModBlocks;
import com.superhero.superserummod.registry.ModItems;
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
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

public class CrystallizerMenu extends AbstractContainerMenu {
  private static final int MACHINE_SLOTS = 3;
  private static final int INV_START = MACHINE_SLOTS;
  private static final int INV_END = INV_START + 36;

  private final ContainerLevelAccess access;
  private final ContainerData data;

  // client side, opened from the packet
  public CrystallizerMenu(
    int id,
    Inventory inventory,
    RegistryFriendlyByteBuf buf
  ) {
    this(
      id,
      inventory,
      (CrystallizerBlockEntity) inventory.player
        .level()
        .getBlockEntity(buf.readBlockPos()),
      new SimpleContainerData(5)
    );
  }

  // server side
  public CrystallizerMenu(
    int id,
    Inventory inventory,
    CrystallizerBlockEntity crystallizer,
    ContainerData data
  ) {
    super(ModMenuTypes.CRYSTALLIZER.get(), id);
    this.access = ContainerLevelAccess.create(
      crystallizer.getLevel(),
      crystallizer.getBlockPos()
    );
    this.data = data;
    checkContainerDataCount(data, 5);

    ItemStackHandler items = crystallizer.getItems();
    addSlot(
      new SlotItemHandler(items, CrystallizerBlockEntity.BUCKET_SLOT, 28, 53)
    );
    addSlot(
      new SlotItemHandler(items, CrystallizerBlockEntity.FUEL_SLOT, 56, 53)
    );
    addSlot(
      new SlotItemHandler(items, CrystallizerBlockEntity.OUTPUT_SLOT, 116, 35)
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

  public int getSolution() {
    return data.get(4);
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
    } else if (stack.is(ModItems.SUPERIUM_SOLUTION_BUCKET.get())) {
      if (
        !moveItemStackTo(
          stack,
          CrystallizerBlockEntity.BUCKET_SLOT,
          CrystallizerBlockEntity.BUCKET_SLOT + 1,
          false
        )
      ) {
        return ItemStack.EMPTY;
      }
    } else if (AbstractFuelMachineBlockEntity.isFuel(stack)) {
      if (
        !moveItemStackTo(
          stack,
          CrystallizerBlockEntity.FUEL_SLOT,
          CrystallizerBlockEntity.FUEL_SLOT + 1,
          false
        )
      ) {
        return ItemStack.EMPTY;
      }
    } else {
      return ItemStack.EMPTY; // nothing else goes in this machine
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

  @Override
  public boolean stillValid(Player player) {
    return stillValid(access, player, ModBlocks.CRYSTALLIZER.get());
  }
}
