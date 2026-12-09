package com.superhero.superserummod.screen;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.block.entity.CrystallizerBlockEntity;
import com.superhero.superserummod.menu.CrystallizerMenu;
import com.superhero.superserummod.registry.ModFluids;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.fluids.FluidStack;

public class CrystallizerScreen
  extends AbstractContainerScreen<CrystallizerMenu>
{
  private static final ResourceLocation TEXTURE =
    ResourceLocation.fromNamespaceAndPath(
      SuperSerumMod.MODID,
      "textures/gui/crystallizer.png"
    );

  private static final int GAUGE_X = 8;
  private static final int GAUGE_Y = 17;

  private FluidStack solution; // created in init(), the fluid isn't registered when this class loads

  public CrystallizerScreen(
    CrystallizerMenu menu,
    Inventory inventory,
    Component title
  ) {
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

    FluidGauge.render(
      graphics,
      solution,
      menu.getSolution(),
      CrystallizerBlockEntity.TANK_CAPACITY,
      x + GAUGE_X,
      y + GAUGE_Y
    );
    graphics.blit(
      TEXTURE,
      x + GAUGE_X,
      y + GAUGE_Y,
      176,
      31,
      FluidGauge.WIDTH,
      FluidGauge.HEIGHT
    );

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

    if (
      isHovering(
        GAUGE_X,
        GAUGE_Y,
        FluidGauge.WIDTH,
        FluidGauge.HEIGHT,
        mouseX,
        mouseY
      )
    ) {
      graphics.renderTooltip(
        font,
        Component.translatable(
          "gui.superserummod.crystallizer.solution",
          menu.getSolution(),
          CrystallizerBlockEntity.TANK_CAPACITY
        ),
        mouseX,
        mouseY
      );
    }
  }
}
