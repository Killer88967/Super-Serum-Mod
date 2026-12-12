package com.superhero.superserummod.client;

import com.superhero.superserummod.power.SlowMotion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/** Cool blue tint over the world (under the HUD) while in slow motion */
public final class SlowMotionEffects {
  private static final int TINT = 0x40203060;

  private SlowMotionEffects() {}

  public static void onRenderGui(RenderGuiEvent.Pre event) {
    Player player = Minecraft.getInstance().player;
    if (player != null && SlowMotion.isActive(player)) {
      GuiGraphics graphics = event.getGuiGraphics();
      graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), TINT);
    }
  }
}
