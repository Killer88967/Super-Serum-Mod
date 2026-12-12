package com.superhero.superserummod.power;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** The powers a player owns, their ability slots, and which are switched on. Saved on the player. */
public final class PlayerPowers {
  public static final int SLOT_COUNT = 3;
  public static final int MAX_SPEED_LEVEL = 10;

  // only owned + slots are saved, active powers switch off on relog
  public static final Codec<PlayerPowers> CODEC = RecordCodecBuilder.create(
    inst ->
      inst
        .group(
          Power.CODEC.listOf()
            .fieldOf("owned")
            .forGetter(p -> p.owned),
          Codec.STRING.listOf()
            .fieldOf("slots")
            .forGetter(PlayerPowers::slotNames),
          Codec.intRange(1, MAX_SPEED_LEVEL)
            .optionalFieldOf("speed_level", 1)
            .forGetter(p -> p.speedLevel)
        )
        .apply(inst, PlayerPowers::new)
  );

  private final List<Power> owned = new ArrayList<>();
  private final Power[] slots = new Power[SLOT_COUNT];
  private final Set<Power> active = EnumSet.noneOf(Power.class);
  private final Map<Power, Integer> chargeStart = new EnumMap<>(Power.class); // not saved
  private int speedLevel = 1; // saved
  private final Set<SpeedAbility> speedAbilities = EnumSet.noneOf(
    SpeedAbility.class
  ); // not saved

  public PlayerPowers() {}

  private PlayerPowers(
    List<Power> owned,
    List<String> slotNames,
    int speedLevel
  ) {
    this.owned.addAll(owned);
    for (int i = 0; i < SLOT_COUNT && i < slotNames.size(); i++) {
      Power power = Power.byName(slotNames.get(i));
      slots[i] = power != null && this.owned.contains(power) ? power : null;
    }
    this.speedLevel = speedLevel;
  }

  // ---- owning ----

  public boolean has(Power power) {
    return owned.contains(power);
  }

  /** @return false if they already had it */
  public boolean grant(Power power) {
    if (has(power)) {
      return false;
    }
    owned.add(power);
    for (int i = 0; i < SLOT_COUNT; i++) {
      if (slots[i] == null) {
        slots[i] = power;
        break;
      }
    }
    return true;
  }

  /** @return false if they didn't have it */
  public boolean revoke(Power power) {
    if (!owned.remove(power)) {
      return false;
    }
    for (int i = 0; i < SLOT_COUNT; i++) {
      if (slots[i] == power) {
        slots[i] = null;
      }
    }
    active.remove(power);
    if (power == Power.SUPER_SPEED) {
      speedAbilities.clear();
    }
    return true;
  }

  public void clear() {
    owned.clear();
    active.clear();
    for (int i = 0; i < SLOT_COUNT; i++) {
      slots[i] = null;
    }
  }

  public List<Power> owned() {
    return Collections.unmodifiableList(owned);
  }

  // ---- slots ----

  public Optional<Power> slot(int index) {
    return index >= 0 && index < SLOT_COUNT
      ? Optional.ofNullable(slots[index])
      : Optional.empty();
  }

  /** Puts an owned power in a slot (moving it if it was in another one). Pass null to empty the slot. */
  public void setSlot(int index, Power power) {
    if (index < 0 || index >= SLOT_COUNT || (power != null && !has(power))) {
      return;
    }
    for (int i = 0; i < SLOT_COUNT; i++) {
      if (slots[i] == power) {
        slots[i] = null;
      }
    }
    slots[index] = power;
  }

  public List<Optional<Power>> slots() {
    List<Optional<Power>> list = new ArrayList<>(SLOT_COUNT);
    for (Power power : slots) {
      list.add(Optional.ofNullable(power));
    }
    return list;
  }

  private List<String> slotNames() {
    List<String> names = new ArrayList<>(SLOT_COUNT);
    for (Power power : slots) {
      names.add(power == null ? "" : power.getSerializedName());
    }
    return names;
  }

  // ---- active ----

  public boolean isActive(Power power) {
    return active.contains(power);
  }

  public void setActive(Power power, boolean on) {
    if (on && has(power)) {
      active.add(power);
    } else {
      active.remove(power);
    }
  }

  public void clearActive() {
    active.clear();
    speedAbilities.clear();
  }

  public Set<Power> active() {
    return Collections.unmodifiableSet(active);
  }

  public void startCharge(Power power, int tick) {
    chargeStart.put(power, tick);
  }

  public int chargeStart(Power power) {
    return chargeStart.getOrDefault(power, 0);
  }

  // ---- super speed ----

  public int speedLevel() {
    return speedLevel;
  }

  public void setSpeedLevel(int level) {
    speedLevel = Math.max(1, Math.min(level, MAX_SPEED_LEVEL));
  }

  public boolean isSpeedAbilityActive(SpeedAbility ability) {
    return speedAbilities.contains(ability);
  }

  public void setSpeedAbilityActive(SpeedAbility ability, boolean on) {
    if (on) {
      speedAbilities.add(ability);
    } else {
      speedAbilities.remove(ability);
    }
  }

  public Set<SpeedAbility> speedAbilities() {
    return Collections.unmodifiableSet(speedAbilities);
  }

  // ---- client sync ----

  public void applySync(
    List<Power> owned,
    List<Optional<Power>> slots,
    List<Power> active,
    int speedLevel,
    List<SpeedAbility> speedAbilities
  ) {
    this.owned.clear();
    this.owned.addAll(owned);
    for (int i = 0; i < SLOT_COUNT; i++) {
      this.slots[i] = i < slots.size() ? slots.get(i).orElse(null) : null;
    }
    this.active.clear();
    this.active.addAll(active);
    this.speedLevel = speedLevel;
    this.speedAbilities.clear();
    this.speedAbilities.addAll(speedAbilities);
  }
}
