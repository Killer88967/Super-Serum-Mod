package com.superhero.superserummod.registry;

import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.block.CentrifugeBlock;
import com.superhero.superserummod.block.CrystallizerBlock;
import com.superhero.superserummod.block.HydraulicPressBlock;
import com.superhero.superserummod.block.MixerBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
  public static final DeferredRegister.Blocks BLOCKS =
    DeferredRegister.createBlocks(SuperSerumMod.MODID);

  public static final DeferredBlock<DropExperienceBlock> SUPERIUM_ORE =
    BLOCKS.register("superium_ore", () ->
      new DropExperienceBlock(
        UniformInt.of(3, 7),
        BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_ORE)
      )
    );

  public static final DeferredBlock<
    DropExperienceBlock
  > DEEPSLATE_SUPERIUM_ORE = BLOCKS.register("deepslate_superium_ore", () ->
    new DropExperienceBlock(
      UniformInt.of(3, 7),
      BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_DIAMOND_ORE)
    )
  );

  public static final DeferredBlock<HydraulicPressBlock> HYDRAULIC_PRESS =
    BLOCKS.register("hydraulic_press", () ->
      new HydraulicPressBlock(
        BlockBehaviour.Properties.of()
          .mapColor(MapColor.METAL)
          .strength(3.5f)
          .requiresCorrectToolForDrops()
          .sound(SoundType.METAL)
          .lightLevel(state -> state.getValue(HydraulicPressBlock.LIT) ? 13 : 0)
          .noOcclusion()
      )
    );

  public static final DeferredBlock<MixerBlock> MIXER = BLOCKS.register(
    "mixer",
    () ->
      new MixerBlock(
        BlockBehaviour.Properties.of()
          .mapColor(MapColor.METAL)
          .strength(3.5f)
          .requiresCorrectToolForDrops()
          .sound(SoundType.METAL)
          .noOcclusion()
          .lightLevel(state -> state.getValue(MixerBlock.LIT) ? 13 : 0)
      )
  );

  public static final DeferredBlock<CrystallizerBlock> CRYSTALLIZER =
    BLOCKS.register("crystallizer", () ->
      new CrystallizerBlock(
        BlockBehaviour.Properties.of()
          .mapColor(MapColor.METAL)
          .strength(3.5f)
          .requiresCorrectToolForDrops()
          .sound(SoundType.METAL)
          .noOcclusion()
          .lightLevel(state -> state.getValue(CrystallizerBlock.LIT) ? 13 : 0)
      )
    );

  public static final DeferredBlock<CentrifugeBlock> CENTRIFUGE =
    BLOCKS.register("centrifuge", () ->
      new CentrifugeBlock(
        BlockBehaviour.Properties.of()
          .mapColor(MapColor.METAL)
          .strength(3.5f)
          .requiresCorrectToolForDrops()
          .sound(SoundType.METAL)
          .noOcclusion()
          .lightLevel(state -> state.getValue(CentrifugeBlock.LIT) ? 13 : 0)
      )
    );

  public static final DeferredBlock<LiquidBlock> SUPERIUM_SOLUTION =
    BLOCKS.register("superium_solution", () ->
      new LiquidBlock(
        ModFluids.SUPERIUM_SOLUTION.get(),
        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
          .mapColor(MapColor.COLOR_PURPLE)
          .lightLevel(state -> 8)
      )
    );

  private ModBlocks() {}

  public static void register(IEventBus bus) {
    BLOCKS.register(bus);
  }
}
