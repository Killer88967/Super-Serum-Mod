package com.superhero.superserummod.block;

import com.superhero.superserummod.block.entity.AbstractFuelMachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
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

public abstract class AbstractMachineBlock extends BaseEntityBlock {
  public static final DirectionProperty FACING =
    BlockStateProperties.HORIZONTAL_FACING;
  public static final BooleanProperty LIT = BlockStateProperties.LIT;
  public static final BooleanProperty WORKING = BooleanProperty.create(
    "working"
  );

  protected AbstractMachineBlock(Properties properties) {
    super(properties);
    registerDefaultState(
      stateDefinition
        .any()
        .setValue(FACING, Direction.NORTH)
        .setValue(LIT, false)
        .setValue(WORKING, false)
    );
  }

  protected abstract BlockEntityType<
    ? extends AbstractFuelMachineBlockEntity<?>
  > getBlockEntityType();

  @Override
  protected void createBlockStateDefinition(
    StateDefinition.Builder<Block, BlockState> builder
  ) {
    builder.add(FACING, LIT, WORKING);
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
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
    Level level,
    BlockState state,
    BlockEntityType<T> type
  ) {
    BlockEntityTicker<AbstractFuelMachineBlockEntity<?>> ticker =
      level.isClientSide
        ? AbstractFuelMachineBlockEntity::clientTick
        : AbstractFuelMachineBlockEntity::serverTick;
    return createTickerHelper(type, getBlockEntityType(), ticker);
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
      level.getBlockEntity(pos) instanceof MenuProvider provider
    ) {
      player.openMenu(provider, pos);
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
      level.getBlockEntity(pos) instanceof
        AbstractFuelMachineBlockEntity<?> machine
    ) {
      machine.dropContents();
    }
    super.onRemove(state, level, pos, newState, movedByPiston);
  }
}
