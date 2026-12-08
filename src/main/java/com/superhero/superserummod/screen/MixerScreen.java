package com.superhero.superserummod.screen;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.block.entity.MixerBlockEntity;
import com.superhero.superserummod.menu.MixerMenu;
import com.superhero.superserummod.registry.ModFluids;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

public class MixerScreen extends AbstractContainerScreen<MixerMenu> {
  private static final ResourceLocation TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      SuperSerumMod.MODID,
      "textures/gui/mixer.png"
    );

  // gauge positions inside the GUI
  private static final int GAUGE_W = 16;
  private static final int GAUGE_H = 52;
  private static final int WATER_X = 8;
  private static final int SOLUTION_X = 134;
  private static final int GAUGE_Y = 17;

  private static final FluidStack WATER = new FluidStack(Fluids.WATER, 1);
  private FluidStack solution; // created lazily, the fluid isn't registered when this class loads

  public MixerScreen(MixerMenu menu, Inventory inventory, Component title) {
    super(menu, inventory, title);
  }

  @Override
  protected void init() {
    super.init();
    titleLabelX = (imageWidth - font.width(title)) / 2;
    solution = new FluidStack(ModFluids.SUPERIUM_SOLUTION.get(), 1);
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

    // fluids, then the gauge markings drawn on top
    renderFluid(graphics, WATER, menu.getWater(), x + WATER_X, y + GAUGE_Y);
    renderFluid(
      graphics,
      solution,
      menu.getSolution(),
      x + SOLUTION_X,
      y + GAUGE_Y
    );
    graphics.blit(TEXTURE, x + WATER_X, y + GAUGE_Y, 176, 31, GAUGE_W, GAUGE_H);
    graphics.blit(
      TEXTURE,
      x + SOLUTION_X,
      y + GAUGE_Y,
      176,
      31,
      GAUGE_W,
      GAUGE_H
    );

    if (menu.isLit()) {
      int flame = menu.getBurnScaled(13);
      graphics.blit(
        TEXTURE,
        x + 69,
        y + 36 + 12 - flame,
        176,
        12 - flame,
        14,
        flame + 1
      );
    }

    int arrow = menu.getProgressScaled(24);
    graphics.blit(TEXTURE, x + 106, y + 35, 176, 14, arrow + 1, 16);
  }

  /**
   * Draws a fluid filling a gauge from the bottom up, tiled in 16px chunks
   */
  private void renderFluid(
    GuiGraphics graphics,
    FluidStack fluid,
    int amount,
    int x,
    int y
  ) {
    if (amount <= 0) {
      return;
    }
    IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(
      fluid.getFluid()
    );
    TextureAtlasSprite sprite = minecraft
      .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
      .apply(ext.getStillTexture(fluid));
    int color = ext.getTintColor(fluid);
    float r = ((color >> 16) & 0xFF) / 255f;
    float g = ((color >> 8) & 0xFF) / 255f;
    float b = (color & 0xFF) / 255f;

    int filled = Math.min(
      GAUGE_H,
      (amount * GAUGE_H) / MixerBlockEntity.TANK_CAPACITY
    );
    int drawn = 0;
    while (drawn < filled) {
      int segment = Math.min(16, filled - drawn);
      graphics.blit(
        x,
        y + GAUGE_H - drawn - segment,
        0,
        GAUGE_W,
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

  @Override
  public void render(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float partialTick
  ) {
    super.render(graphics, mouseX, mouseY, partialTick);
    renderTooltip(graphics, mouseX, mouseY);

    if (isHovering(WATER_X, GAUGE_Y, GAUGE_W, GAUGE_H, mouseX, mouseY)) {
      graphics.renderTooltip(
        font,
        Component.translatable(
          "gui.superserummod.mixer.water",
          menu.getWater(),
          MixerBlockEntity.TANK_CAPACITY
        ),
        mouseX,
        mouseY
      );
    } else if (
      isHovering(SOLUTION_X, GAUGE_Y, GAUGE_W, GAUGE_H, mouseX, mouseY)
    ) {
      graphics.renderTooltip(
        font,
        Component.translatable(
          "gui.superserummod.mixer.solution",
          menu.getSolution(),
          MixerBlockEntity.TANK_CAPACITY
        ),
        mouseX,
        mouseY
      );
    }
  }
}
