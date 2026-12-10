package com.superhero.superserummod.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public final class ModKeyMappings {
  public static final String CATEGORY = "key.categories.superserummod";

  // Z / V / B: unused by vanilla (X and C are the creative hotbar keys)
  public static final KeyMapping[] SLOTS = {
    slot(0, GLFW.GLFW_KEY_Z),
    slot(1, GLFW.GLFW_KEY_V),
    slot(2, GLFW.GLFW_KEY_B),
  };

  private ModKeyMappings() {}

  private static KeyMapping slot(int index, int key) {
    return new KeyMapping(
      "key.superserummod.ability_" + (index + 1),
      KeyConflictContext.IN_GAME,
      InputConstants.Type.KEYSYM,
      key,
      CATEGORY
    );
  }

  public static void register(RegisterKeyMappingsEvent event) {
    for (KeyMapping mapping : SLOTS) {
      event.register(mapping);
    }
  }
}
