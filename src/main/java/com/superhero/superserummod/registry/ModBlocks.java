package com.superhero.superserummod.registry;

import com.superhero.superserummod.SuperSerumMod;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
  public static final DeferredRegister.Blocks BLOCKS =
    DeferredRegister.createBlocks(SuperSerumMod.MODID);

  @SuppressWarnings("null")
  public static final DeferredBlock<DropExperienceBlock> SUPERIUM_ORE =
    BLOCKS.register("superium_ore", () ->
      new DropExperienceBlock(
        UniformInt.of(3, 7),
        BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_ORE)
      )
    );

  @SuppressWarnings("null")
  public static final DeferredBlock<
    DropExperienceBlock
  > DEEPSLATE_SUPERIUM_ORE = BLOCKS.register("deepslate_superium_ore", () ->
    new DropExperienceBlock(
      UniformInt.of(3, 7),
      BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_DIAMOND_ORE)
    )
  );

  private ModBlocks() {}

  @SuppressWarnings("null")
  public static void register(IEventBus bus) {
    BLOCKS.register(bus);
  }
}
