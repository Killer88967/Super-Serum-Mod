package com.superhero.superserummod.item;

import com.superhero.superserummod.component.SerumContents;
import com.superhero.superserummod.power.Power;
import com.superhero.superserummod.registry.ModDataComponents;
import com.superhero.superserummod.registry.ModItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class SerumItem extends Item {
  public SerumItem(Properties properties) {
    super(properties);
  }

  public static ItemStack create(Power power) {
    return create(power, false);
  }

  public static ItemStack create(Power power, boolean botched) {
    ItemStack stack = new ItemStack(ModItems.SUPERIUM_SERUM.get());
    stack.set(ModDataComponents.SERUM.get(), new SerumContents(power, botched));
    return stack;
  }

  @Override
  public Component getName(ItemStack stack) {
    SerumContents contents = stack.get(ModDataComponents.SERUM.get());
    return contents == null
      ? super.getName(stack)
      : Component.translatable(
          "item.superserummod.superium_serum.with_power",
          contents.power().displayName()
        );
  }

  @Override
  public void appendHoverText(
    ItemStack stack,
    TooltipContext context,
    List<Component> tooltip,
    TooltipFlag flag
  ) {
    tooltip.add(
      Component.translatable("tooltip.superserummod.serum").withStyle(
        ChatFormatting.GRAY
      )
    );
  }
}
