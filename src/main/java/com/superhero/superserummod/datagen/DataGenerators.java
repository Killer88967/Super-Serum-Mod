package com.superhero.superserummod.datagen;

import com.klikli_dev.modonomicon.api.datagen.AddToModonomiconLanguageProvider;
import com.klikli_dev.modonomicon.api.datagen.LanguageProviderCache;
import com.klikli_dev.modonomicon.api.datagen.NeoBookProvider;
import com.superhero.superserummod.SuperSerumMod;
import com.superhero.superserummod.datagen.codex.SuperiumCodexBook;
import com.superhero.superserummod.worldgen.ModWorldGenProvider;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = SuperSerumMod.MODID)
public final class DataGenerators {
  private DataGenerators() {}

  @SubscribeEvent
  public static void gatherData(GatherDataEvent event) {
    DataGenerator generator = event.getGenerator();
    PackOutput output = generator.getPackOutput();
    ExistingFileHelper efh = event.getExistingFileHelper();
    CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();
    LanguageProviderCache codexLang = new LanguageProviderCache("en_us");

    generator.addProvider(
      event.includeClient(),
      new ModBlockStateProvider(output, efh)
    );
    generator.addProvider(
      event.includeClient(),
      new ModItemModelProvider(output, efh)
    );

    generator.addProvider(
      event.includeServer(),
      new LootTableProvider(
        output,
        Set.of(),
        List.of(
          new LootTableProvider.SubProviderEntry(
            ModBlockLootProvider::new,
            LootContextParamSets.BLOCK
          )
        ),
        lookup
      )
    );
    generator.addProvider(
      event.includeServer(),
      new ModBlockTagsProvider(output, lookup, efh)
    );
    generator.addProvider(
      event.includeServer(),
      new ModRecipeProvider(output, lookup)
    );
    generator.addProvider(
      event.includeServer(),
      new ModWorldGenProvider(output, lookup)
    );

    generator.addProvider(
      event.includeServer(),
      NeoBookProvider.of(event, new SuperiumCodexBook(codexLang))
    );
    generator.addProvider(
      event.includeClient(),
      new AddToModonomiconLanguageProvider(
        output,
        "superserummod_codex",
        "en_us",
        codexLang
      )
    );
  }
}
