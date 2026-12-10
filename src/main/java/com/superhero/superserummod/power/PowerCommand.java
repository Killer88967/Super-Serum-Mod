package com.superhero.superserummod.power;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.superhero.superserummod.network.ModNetworking;
import com.superhero.superserummod.registry.ModAttachments;
import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** /superserum power add|remove|list|clear - for testing until serums exist */
public final class PowerCommand {
  private static final SuggestionProvider<CommandSourceStack> POWERS = (
    ctx,
    builder
  ) ->
    SharedSuggestionProvider.suggest(
      Arrays.stream(Power.values()).map(Power::getSerializedName),
      builder
    );

  private PowerCommand() {}

  public static void register(
    CommandDispatcher<CommandSourceStack> dispatcher
  ) {
    dispatcher.register(
      Commands.literal("superserum")
        .requires(source -> source.hasPermission(2))
        .then(
          Commands.literal("power")
            .then(
              Commands.literal("add").then(
                Commands.argument("targets", EntityArgument.players()).then(
                  Commands.argument("power", StringArgumentType.word())
                    .suggests(POWERS)
                    .executes(ctx -> change(ctx, true))
                )
              )
            )
            .then(
              Commands.literal("remove").then(
                Commands.argument("targets", EntityArgument.players()).then(
                  Commands.argument("power", StringArgumentType.word())
                    .suggests(POWERS)
                    .executes(ctx -> change(ctx, false))
                )
              )
            )
            .then(
              Commands.literal("list").then(
                Commands.argument("targets", EntityArgument.players()).executes(
                  PowerCommand::list
                )
              )
            )
            .then(
              Commands.literal("clear").then(
                Commands.argument("targets", EntityArgument.players()).executes(
                  PowerCommand::clear
                )
              )
            )
        )
    );
  }

  private static int change(CommandContext<CommandSourceStack> ctx, boolean add)
    throws CommandSyntaxException {
    Power power = Power.byName(StringArgumentType.getString(ctx, "power"));
    if (power == null) {
      ctx
        .getSource()
        .sendFailure(
          Component.literal(
            "Unknown power: " + StringArgumentType.getString(ctx, "power")
          )
        );
      return 0;
    }
    Collection<ServerPlayer> targets = EntityArgument.getPlayers(
      ctx,
      "targets"
    );
    int changed = 0;
    for (ServerPlayer player : targets) {
      PlayerPowers powers = player.getData(ModAttachments.POWERS);
      if (!add) {
        PowerActivation.setActive(player, power, false);
      }
      if (add ? powers.grant(power) : powers.revoke(power)) {
        ModNetworking.syncPowers(player);
        changed++;
      }
    }
    int count = changed;
    ctx
      .getSource()
      .sendSuccess(
        () ->
          Component.literal(
            (add ? "Gave " : "Removed ") +
              power.getSerializedName() +
              (add ? " to " : " from ") +
              count +
              " player(s)"
          ),
        true
      );
    return count;
  }

  private static int list(CommandContext<CommandSourceStack> ctx)
    throws CommandSyntaxException {
    for (ServerPlayer player : EntityArgument.getPlayers(ctx, "targets")) {
      PlayerPowers powers = player.getData(ModAttachments.POWERS);
      String owned = powers
        .owned()
        .stream()
        .map(Power::getSerializedName)
        .collect(Collectors.joining(", "));
      String slots = powers
        .slots()
        .stream()
        .map(slot -> slot.map(Power::getSerializedName).orElse("-"))
        .collect(Collectors.joining(" | "));
      ctx
        .getSource()
        .sendSuccess(
          () ->
            Component.literal(
              player.getScoreboardName() +
                " owns [" +
                owned +
                "], slots [" +
                slots +
                "]"
            ),
          false
        );
    }
    return 1;
  }

  private static int clear(CommandContext<CommandSourceStack> ctx)
    throws CommandSyntaxException {
    Collection<ServerPlayer> targets = EntityArgument.getPlayers(
      ctx,
      "targets"
    );
    for (ServerPlayer player : targets) {
      PowerActivation.deactivateAll(player);
      player.getData(ModAttachments.POWERS).clear();
      ModNetworking.syncPowers(player);
    }
    ctx
      .getSource()
      .sendSuccess(
        () ->
          Component.literal(
            "Cleared powers from " + targets.size() + " player(s)"
          ),
        true
      );
    return targets.size();
  }
}
