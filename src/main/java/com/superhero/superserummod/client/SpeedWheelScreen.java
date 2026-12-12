package com.superhero.superserummod.client;

import com.superhero.superserummod.power.PlayerPowers;
import com.superhero.superserummod.power.SpeedAbility;
import com.superhero.superserummod.registry.ModAttachments;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Radial menu: point at an ability and release the key (or click) */
public class SpeedWheelScreen extends Screen {
  private static final int RADIUS = 70;
  private static final int DEAD_ZONE = 20; // pointing at the middle picks nothing
  private static final int BOX_W = 80;
  private static final int BOX_H = 20;
  private static final int GOLD = 0xFFFFCC33;

  private int hovered = -1;

  public SpeedWheelScreen() {
    super(Component.translatable("screen.superserummod.speed_wheel"));
  }

  @Override
  public boolean isPauseScreen() {
    return false;
  }

  @Override
  public void render(
    GuiGraphics graphics,
    int mouseX,
    int mouseY,
    float partialTick
  ) {
    if (minecraft == null || minecraft.player == null) {
      return;
    }
    PlayerPowers powers = minecraft.player.getData(ModAttachments.POWERS);
    int cx = width / 2;
    int cy = height / 2;
    hovered = slotAt(mouseX - cx, mouseY - cy);

    for (int i = 0; i < SpeedAbility.WHEEL_SLOTS; i++) {
      double angle =
        -Math.PI / 2 + i * ((Math.PI * 2) / SpeedAbility.WHEEL_SLOTS); // first slot at the top
      int x = cx + (int) (Math.cos(angle) * RADIUS) - BOX_W / 2;
      int y = cy + (int) (Math.sin(angle) * RADIUS) - BOX_H / 2;

      SpeedAbility ability = SpeedAbility.inSlot(i);
      boolean hover = ability != null && i == hovered;
      graphics.fill(
        x,
        y,
        x + BOX_W,
        y + BOX_H,
        hover ? 0xC0806010 : 0xA0000000
      );
      if (ability != null && powers.isSpeedAbilityActive(ability)) {
        graphics.renderOutline(x, y, BOX_W, BOX_H, GOLD); // switched on
      }

      Component label =
        ability == null ? Component.literal("-") : ability.displayName();
      int color =
        ability == null ? 0xFF555555 : hover ? 0xFFFFFFFF : ability.color();
      graphics.drawCenteredString(
        font,
        label,
        x + BOX_W / 2,
        y + (BOX_H - 8) / 2,
        color
      );
    }

    graphics.drawCenteredString(
      font,
      Component.translatable(
        "hud.superserummod.speed_level",
        powers.speedLevel(),
        PlayerPowers.MAX_SPEED_LEVEL
      ),
      cx,
      cy - 4,
      GOLD
    );
  }

  /** Which slot the mouse points at, or -1 in the dead zone */
  private static int slotAt(int dx, int dy) {
    if (dx * dx + dy * dy < DEAD_ZONE * DEAD_ZONE) {
      return -1;
    }
    double step = (Math.PI * 2) / SpeedAbility.WHEEL_SLOTS;
    double angle = Math.atan2(dy, dx) + Math.PI / 2; // 0 = straight up
    if (angle < 0) {
      angle += Math.PI * 2;
    }
    return (int) Math.round(angle / step) % SpeedAbility.WHEEL_SLOTS;
  }

  @Override
  public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
    if (ModKeyMappings.SPEED_WHEEL.matches(keyCode, scanCode)) {
      select();
      return true;
    }
    return super.keyReleased(keyCode, scanCode, modifiers);
  }

  @Override
  public boolean mouseClicked(double mouseX, double mouseY, int button) {
    if (button == 0) {
      select();
      return true;
    }
    return super.mouseClicked(mouseX, mouseY, button);
  }

  private void select() {
    SpeedAbility ability = SpeedAbility.inSlot(hovered);
    if (ability != null) {
      SpeedWheel.use(ability);
    }
    onClose();
  }
}
