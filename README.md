# Super Serum Mod

A NeoForge mod for Minecraft 1.21.1 about mining a rare ore and refining it into super serums.

## Progression

1. **Superium Ore**: rare, found deep underground (most common around Y -64) in stone and deepslate. Needs an iron pickaxe. Drops **Raw Superium** (works with Fortune).
2. **Hydraulic Press**: burns furnace fuel to crush 1 Raw Superium into 2 **Superium Powder**.
   - Hoppers: top feeds input, sides feed fuel, bottom pulls output.
3. **Mixer**: combines Superium Powder, water and other ingredients into **Refined Superium**.
4. **Centrifuge**: combines Refined Superium and another item to make a Super Serum.
5. **Serums** _(WIP)_

## Gameplay test

[![Gameplay test video](docs/images/previews/gameplay-test-preview.jpg)](docs/videos/demos/gameplay-test.mp4)

Click the picture to watch the test (2:14): mining Superium Ore, the Hydraulic Press and the Mixer in game.

## Recipes

<table>
  <tr>
    <td align="center" valign="top" width="50%">
      <h3 align="center">Hydraulic Press</h3>
      <img src="docs/images/recipes/hydraulic_press.png" alt="Hydraulic Press">
      <p align="center">Crafting recipe for the Hydraulic Press.</p>
    </td>
    <td align="center" valign="top" width="50%">
      <h3 align="center">Mixer</h3>
      <img src="docs/images/recipes/mixer.png" alt="Mixer">
      <p align="center">Crafting recipe for the Mixer.</p>
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="50%">
      <h3 align="center">Crystallizer</h3>
      <img src="docs/images/recipes/crystallizer.png" alt="Crystallizer">
      <p align="center">Crafting recipe for the Crystallizer.</p>
    </td>
    <td align="center" valign="top" width="50%">
      <h3 align="center">Centrifuge</h3>
      <img src="docs/images/recipes/centrifuge.png" alt="Centrifuge">
      <p align="center">Crafting recipe for the Centrifuge.</p>
    </td>
  </tr>
</table>

## Building

Requires Java 21.

```bash
./gradlew build
```

The mod jar ends up in `build/libs/`.

### Development commands

| Command                       | What it does                                                                                                   |
| ----------------------------- | -------------------------------------------------------------------------------------------------------------- |
| `./gradlew runData`           | Regenerates models, loot tables, tags, recipes and worldgen into `src/generated/resources` (commit the output) |
| `./gradlew runGameTestServer` | Runs the GameTests on a headless server                                                                        |
| `./gradlew runClient`         | Launches the game with the mod                                                                                 |

### Test builds

Every push runs the build and GameTests on GitHub Actions. To grab a jar without building it yourself, open the latest run in the **Actions** tab and download it from **Artifacts**.

## Credits

<img src="https://wsrv.nl/?url=github.com/Killer88967.png&w=40&h=40&fit=cover&mask=circle" width="20" height="20" alt=""> <a href="https://github.com/Killer88967"><b>Killer88967</b></a>: code<br>
<img src="https://wsrv.nl/?url=github.com/donik2973-crypto.png&w=40&h=40&fit=cover&mask=circle" width="20" height="20" alt=""> <a href="https://github.com/donik2973-crypto"><b>Donik</b></a>: textures and models<br>
<img src="https://wsrv.nl/?url=github.com/claude.png&w=40&h=40&fit=cover&mask=circle" width="20" height="20" alt=""> <a href="https://github.com/claude"><b>Claude</b></a>: operated by Donik

## License

[Apache License 2.0](LICENSE)
