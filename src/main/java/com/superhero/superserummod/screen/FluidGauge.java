package com.superhero.superserummod.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/** Draws a fluid filling a 16x52 gauge from the bottom up, tiled in 16px chunks */
public final class FluidGauge {
  public static final int WIDTH = 16;
  public static final int HEIGHT = 52;

  private FluidGauge() {}

  public static void render(
    GuiGraphics graphics,
    FluidStack fluid,
    int amount,
    int capacity,
    int x,
    int y
  ) {
    if (amount <= 0 || capacity <= 0) {
      return;
    }
    IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(
      fluid.getFluid()
    );
    TextureAtlasSprite sprite = Minecraft.getInstance()
      .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
      .apply(ext.getStillTexture(fluid));
    int color = ext.getTintColor(fluid);
    float r = ((color >> 16) & 0xFF) / 255f;
    float g = ((color >> 8) & 0xFF) / 255f;
    float b = (color & 0xFF) / 255f;

    int filled = Math.min(HEIGHT, (amount * HEIGHT) / capacity);
    int drawn = 0;
    while (drawn < filled) {
      int segment = Math.min(16, filled - drawn);
      graphics.blit(
        x,
        y + HEIGHT - drawn - segment,
        0,
        WIDTH,
        segment,
        sprite,
        r,
        g,
        b,
        1f
      );
      drawn += segment;
    }
  }
}
