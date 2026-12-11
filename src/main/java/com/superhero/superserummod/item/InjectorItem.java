package com.superhero.superserummod.item;

import com.superhero.superserummod.power.SerumEffects;
import com.superhero.superserummod.registry.ModDataComponents;
import com.superhero.superserummod.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Main hand: injector. Offhand: serum. Hold right-click to inject. */
public class InjectorItem extends Item {
  public static final int USE_TICKS = 30; // 1.5 seconds

  public InjectorItem(Properties properties) {
    super(properties);
  }

  public static boolean isSerum(ItemStack stack) {
    return (
      stack.is(ModItems.NEUTRALIZER_SERUM.get()) ||
      stack.has(ModDataComponents.SERUM.get())
    );
  }

  @Override
  public InteractionResultHolder<ItemStack> use(
    Level level,
    Player player,
    InteractionHand hand
  ) {
    ItemStack injector = player.getItemInHand(hand);
    if (
      hand != InteractionHand.MAIN_HAND || !isSerum(player.getOffhandItem())
    ) {
      if (!level.isClientSide) {
        player.displayClientMessage(
          Component.translatable("message.superserummod.injector.no_serum"),
          true
        );
      }
      return InteractionResultHolder.fail(injector);
    }
    player.startUsingItem(hand);
    return InteractionResultHolder.consume(injector);
  }

  @Override
  public int getUseDuration(ItemStack stack, LivingEntity entity) {
    return USE_TICKS;
  }

  @Override
  public UseAnim getUseAnimation(ItemStack stack) {
    return UseAnim.BOW;
  }

  @Override
  public ItemStack finishUsingItem(
    ItemStack stack,
    Level level,
    LivingEntity entity
  ) {
    if (entity instanceof ServerPlayer player) {
      ItemStack serum = player.getOffhandItem();
      if (isSerum(serum)) {
        SerumEffects.Result result = SerumEffects.inject(player, serum);
        if (result.consumed()) {
          level.playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            SoundEvents.BEE_STING,
            SoundSource.PLAYERS,
            1f,
            1.2f
          );
          if (!player.getAbilities().instabuild) {
            serum.shrink(1);
            ItemStack vial = new ItemStack(ModItems.GLASS_VIAL.get());
            if (!player.getInventory().add(vial)) {
              player.drop(vial, false);
            }
          }
          player.getCooldowns().addCooldown(this, 20);
        }
      }
    }
    return stack;
  }
}
