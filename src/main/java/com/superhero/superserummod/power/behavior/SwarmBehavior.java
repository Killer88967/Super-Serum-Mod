package com.superhero.superserummod.power.behavior;

import com.superhero.superserummod.power.PowerBehavior;
import com.superhero.superserummod.power.SwarmForm;
import net.minecraft.server.level.ServerPlayer;

/** Swarm form: the voxel body is client side; scattering lives in SwarmForm */
public class SwarmBehavior implements PowerBehavior {
  @Override
  public void onDeactivate(ServerPlayer player) {
    if (SwarmForm.isScattered(player)) {
      SwarmForm.tryReform(player); // waits for room if needed
    }
  }
}
