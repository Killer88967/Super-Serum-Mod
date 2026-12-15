package com.superhero.superserummod.item;

import com.klikli_dev.modonomicon.book.Book;
import com.klikli_dev.modonomicon.client.gui.BookGuiManager;
import com.klikli_dev.modonomicon.client.gui.book.BookAddress;
import com.klikli_dev.modonomicon.data.BookDataManager;
import com.klikli_dev.modonomicon.item.ModonomiconItem;
import com.superhero.superserummod.SuperSerumMod;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class CodexItem extends ModonomiconItem {
  public static final ResourceLocation BOOK_ID =
    ResourceLocation.fromNamespaceAndPath(
      SuperSerumMod.MODID,
      "superium_codex"
    );

  public CodexItem(Properties properties) {
    super(properties);
  }

  @Override
  public Book getBookFor(ItemStack stack) {
    return BookDataManager.get().getBook(BOOK_ID);
  }

  @Override
  public InteractionResultHolder<ItemStack> use(
    Level level,
    Player player,
    InteractionHand hand
  ) {
    ItemStack stack = player.getItemInHand(hand);
    if (level.isClientSide) {
      Book book = getBookFor(stack);
      if (book != null) {
        BookGuiManager.get().openBook(BookAddress.defaultFor(book));
      }
    }
    return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
  }

  @Override
  public void appendHoverText(
    ItemStack stack,
    TooltipContext context,
    List<Component> tooltip,
    TooltipFlag flag
  ) {
    Book book = getBookFor(stack);
    if (book != null && !book.getTooltip().isBlank()) {
      tooltip.add(
        Component.translatable(book.getTooltip()).withStyle(ChatFormatting.GRAY)
      );
    }
  }
}
