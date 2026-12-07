package com.superhero.superserummod.block;

import com.mojang.serialization.MapCodec;
import com.superhero.superserummod.block.entity.AbstractFuelMachineBlockEntity;
import com.superhero.superserummod.block.entity.HydraulicPressBlockEntity;
import com.superhero.superserummod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class HydraulicPressBlock extends AbstractMachineBlock {
  public static final MapCodec<HydraulicPressBlock> CODEC = simpleCodec(
    HydraulicPressBlock::new
  );

  public HydraulicPressBlock(Properties properties) {
    super(properties);
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new HydraulicPressBlockEntity(pos, state);
  }

  @Override
  protected BlockEntityType<
    ? extends AbstractFuelMachineBlockEntity<?>
  > getBlockEntityType() {
    return ModBlockEntities.HYDRAULIC_PRESS.get();
  }
}
