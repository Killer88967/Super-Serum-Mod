package com.superhero.superserummod.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Machine block item that shows the GeckoLib model in inventories and hands */
public class MachineBlockItem extends BlockItem implements GeoItem {
  private final AnimatableInstanceCache cache =
    GeckoLibUtil.createInstanceCache(this);

  public MachineBlockItem(Block block, Properties properties) {
    super(block, properties);
  }

  @Override
  public void registerControllers(
    AnimatableManager.ControllerRegistrar controllers
  ) {
    // the item icon doesn't animate
  }

  @Override
  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return cache;
  }
}
