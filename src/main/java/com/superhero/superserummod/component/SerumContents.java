package com.superhero.superserummod.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.superhero.superserummod.power.Power;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** What's inside a Superium Serum. "botched" is hidden from players until they inject it. */
public record SerumContents(Power power, boolean botched) {
  public static final Codec<SerumContents> CODEC = RecordCodecBuilder.create(
    inst ->
      inst
        .group(
          Power.CODEC.fieldOf("power").forGetter(SerumContents::power),
          Codec.BOOL.optionalFieldOf("botched", false).forGetter(
            SerumContents::botched
          )
        )
        .apply(inst, SerumContents::new)
  );

  public static final StreamCodec<FriendlyByteBuf, SerumContents> STREAM_CODEC =
    StreamCodec.composite(
      Power.STREAM_CODEC,
      SerumContents::power,
      ByteBufCodecs.BOOL,
      SerumContents::botched,
      SerumContents::new
    );
}
