package com.superhero.superserummod.block;

import com.mojang.serialization.MapCodec;
import com.superhero.superserummod.block.entity.HydraulicPressBlockEntity;
import com.superhero.superserummod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

public class HydraulicPressBlock extends BaseEntityBlock {

  public static final MapCodec<HydraulicPressBlock> CODEC = simpleCodec(
    HydraulicPressBlock::new
  );
  public static final DirectionProperty FACING =
    BlockStateProperties.HORIZONTAL_FACING;
  public static final BooleanProperty LIT = BlockStateProperties.LIT;
  public static final BooleanProperty PRESSING = BooleanProperty.create(
    "pressing"
  );

  public HydraulicPressBlock(Properties properties) {
    super(properties);
    registerDefaultState(
      stateDefinition
        .any()
        .setValue(FACING, Direction.NORTH)
        .setValue(LIT, false)
        .setValue(PRESSING, false)
    );
  }

  @Override
  protected MapCodec<? extends BaseEntityBlock> codec() {
    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(
    StateDefinition.Builder<Block, BlockState> builder
  ) {
    builder.add(FACING, LIT, PRESSING);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return defaultBlockState().setValue(
      FACING,
      context.getHorizontalDirection().getOpposite()
    );
  }

  @Override
  protected RenderShape getRenderShape(BlockState state) {
    return RenderShape.MODEL; // BaseEntityBlock defaults to INVISIBLE
  }

  @Override
  public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
    return new HydraulicPressBlockEntity(pos, state);
  }

  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
    Level level,
    BlockState state,
    BlockEntityType<T> type
  ) {
    return level.isClientSide
      ? createTickerHelper(
          type,
          ModBlockEntities.HYDRAULIC_PRESS.get(),
          HydraulicPressBlockEntity::clientTick
        )
      : createTickerHelper(
          type,
          ModBlockEntities.HYDRAULIC_PRESS.get(),
          HydraulicPressBlockEntity::tick
        );
  }

  @Override
  protected InteractionResult useWithoutItem(
    BlockState state,
    Level level,
    BlockPos pos,
    Player player,
    BlockHitResult hit
  ) {
    if (
      !level.isClientSide &&
      level.getBlockEntity(pos) instanceof HydraulicPressBlockEntity press
    ) {
      player.openMenu(press, pos);
    }
    return InteractionResult.sidedSuccess(level.isClientSide);
  }

  @Override
  protected void onRemove(
    BlockState state,
    Level level,
    BlockPos pos,
    BlockState newState,
    boolean movedByPiston
  ) {
    if (
      !state.is(newState.getBlock()) &&
      level.getBlockEntity(pos) instanceof HydraulicPressBlockEntity press
    ) {
      press.dropContents();
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }
}
