package com.superhero.superserummod.screen;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.menu.HydraulicPressMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class HydraulicPressScreen
  extends AbstractContainerScreen<HydraulicPressMenu>
{
  private static final ResourceLocation TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      SuperSerumMod.MODID,
      "textures/gui/hydraulic_press.png"
    );

  public HydraulicPressScreen(
    HydraulicPressMenu menu,
    Inventory inventory,
    Component title
  ) {
    super(menu, inventory, title);
  }

  @Override
  protected void init() {
    super.init();
    titleLabelX = (imageWidth - font.width(title)) / 2;
  }

  @Override
  protected void renderBg(
    GuiGraphics graphics,
    float partialTick,
    int mouseX,
    int mouseY
  ) {
    int x = leftPos;
    int y = topPos;
    graphics.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight);

    if (menu.isLit()) {
      int flame = menu.getBurnScaled(13);
      graphics.blit(
        TEXTURE,
        x + 56,
        y + 36 + 12 - flame,
        176,
        12 - flame,
        14,
        flame + 1
      );
    }

    int arrow = menu.getProgressScaled(24);
    graphics.blit(TEXTURE, x + 79, y + 34, 176, 14, arrow + 1, 16);
  }

  @Override
  public void render(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float partialTick
  ) {
    super.render(graphics, mouseX, mouseY, partialTick);
    renderTooltip(graphics, mouseX, mouseY);
  }
}
