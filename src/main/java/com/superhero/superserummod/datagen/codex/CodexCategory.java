package com.superhero.superserummod.datagen.codex;

import com.klikli_dev.modonomicon.api.datagen.CategoryProvider;
import com.klikli_dev.modonomicon.api.datagen.ModonomiconProviderBase;
import com.klikli_dev.modonomicon.api.datagen.book.BookIconModel;
import java.util.function.Consumer;
import net.minecraft.world.level.ItemLike;

public class CodexCategory extends CategoryProvider {
  private final String id;
  private final String name;
  private final ItemLike icon;
  private final String[] map;
  private final Consumer<CodexCategory> entries;

  public CodexCategory(
    ModonomiconProviderBase parent,
    String id,
    String name,
    ItemLike icon,
    String[] map,
    Consumer<CodexCategory> entries
  ) {
    super(parent);
    this.id = id;
    this.name = name;
    this.icon = icon;
    this.map = map;
    this.entries = entries;
  }

  public CodexEntry entry(
    String id,
    String name,
    String description,
    ItemLike icon
  ) {
    return new CodexEntry(this, id, name, description, icon);
  }

  @Override
  protected String[] generateEntryMap() {
    return map;
  }

  @Override
  protected void generateEntries() {
    entries.accept(this);
  }

  @Override
  protected String categoryName() {
    return name;
  }

  @Override
  protected BookIconModel categoryIcon() {
    return BookIconModel.create(icon);
  }

  @Override
  public String categoryId() {
    return id;
  }
}
