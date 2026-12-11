package com.superhero.superserummod.menu;

import com.superhero.superserummod.block.entity.AbstractFuelMachineBlockEntity;
import com.superhero.superserummod.block.entity.CentrifugeBlockEntity;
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

public class CentrifugeMenu extends AbstractContainerMenu {
  private static final int MACHINE_SLOTS = 5;
  private static final int INV_START = MACHINE_SLOTS;
  private static final int INV_END = INV_START + 36;

  private final ContainerLevelAccess access;
  private final ContainerData data;

  // client side, opened from the packet
  public CentrifugeMenu(
    int id,
    Inventory inventory,
    RegistryFriendlyByteBuf buf
  ) {
    this(
      id,
      inventory,
      (CentrifugeBlockEntity) inventory.player
        .level()
        .getBlockEntity(buf.readBlockPos()),
      new SimpleContainerData(4)
    );
  }

  // server side
  public CentrifugeMenu(
    int id,
    Inventory inventory,
    CentrifugeBlockEntity centrifuge,
    ContainerData data
  ) {
    super(ModMenuTypes.CENTRIFUGE.get(), id);
    this.access = ContainerLevelAccess.create(
      centrifuge.getLevel(),
      centrifuge.getBlockPos()
    );
    this.data = data;
    checkContainerDataCount(data, 4);

    ItemStackHandler items = centrifuge.getItems();
    addSlot(
      new SlotItemHandler(items, CentrifugeBlockEntity.BASE_SLOT, 38, 17)
    );
    addSlot(
      new SlotItemHandler(items, CentrifugeBlockEntity.CONTAINER_SLOT, 56, 17)
    );
    addSlot(
      new SlotItemHandler(items, CentrifugeBlockEntity.MODIFIER_SLOT, 74, 17)
    );
    addSlot(
      new SlotItemHandler(items, CentrifugeBlockEntity.FUEL_SLOT, 56, 53)
    );
    addSlot(
      new SlotItemHandler(items, CentrifugeBlockEntity.OUTPUT_SLOT, 134, 35)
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
    } else if (stack.is(ModItems.REFINED_SUPERIUM.get())) {
      if (!moveTo(stack, CentrifugeBlockEntity.BASE_SLOT)) {
        return ItemStack.EMPTY;
      }
    } else if (stack.is(ModItems.GLASS_VIAL.get())) {
      if (!moveTo(stack, CentrifugeBlockEntity.CONTAINER_SLOT)) {
        return ItemStack.EMPTY;
      }
    } else if (AbstractFuelMachineBlockEntity.isFuel(stack)) {
      if (!moveTo(stack, CentrifugeBlockEntity.FUEL_SLOT)) {
        return ItemStack.EMPTY;
      }
    } else if (!moveTo(stack, CentrifugeBlockEntity.MODIFIER_SLOT)) {
      return ItemStack.EMPTY; // anything else counts as a modifier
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
    return stillValid(access, player, ModBlocks.CENTRIFUGE.get());
  }
}
