# DinoHatch

[![Minecraft Version](https://img.shields.io/badge/Minecraft-1.21.1%20%7C%2026.1.2-62B47A?logo=minecraft&logoColor=white)](https://www.minecraft.net/)
[![Mod Loaders](https://img.shields.io/badge/Loaders-Fabric%20%7C%20Forge%20%7C%20NeoForge-orange)](#installation)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![CurseForge Downloads](https://img.shields.io/curseforge/dt/%5BCURSEFORGE_SLUG%5D?logo=curseforge&label=CurseForge%20Downloads)](https://www.curseforge.com/minecraft/mc-mods/)
[![Discord](https://img.shields.io/badge/Discord-Join%20the%20community-5865F2?logo=discord&logoColor=white)](<https://discord.gg/[DISCORD_INVITE]>)

DinoHatch brings prehistoric creatures and a legendary wyvern to Minecraft. Dig up fossils, awaken dormant eggs in an incubator, then hatch, befriend, and ride creatures across land, sea, and sky.

## Features

- Discover fossil-bearing stone, fossils, and dormant eggs.
- Use an Egg Incubator to awaken dormant eggs before hatching them.
- Raise five creatures: Tyrannosaurus, Velociraptor, Plesiosaur, Quetzalcoatlus, and the Ignis Wyvern.
- Tame and ride adult creatures, with species-specific abilities and growth.
- Explore the mod in English or Vietnamese.

## Showcase

<!-- Replace these placeholders with screenshots or GIFs and commit the media files. -->

| In-game showcase | Creature showcase |
| --- | --- |
| `Add a screenshot or GIF here` | `Add a screenshot or GIF here` |

<!-- Example: ![DinoHatch showcase](docs/images/showcase.gif) -->

## Installation

Available project versions and loader builds:

| Minecraft version | Loader builds |
| --- | --- |
| 1.21.1 | Fabric, Forge, NeoForge (built from the root project) |
| 26.1.2 | Fabric, NeoForge (version-specific project and JARs) |

No 26.1, 26.1.1, or 26.2 build is currently included. Choose the Minecraft version and matching DinoHatch JAR for your loader. For Minecraft **1.21.1**, install these dependencies:

| Loader | Required dependencies |
| --- | --- |
| Fabric | Fabric Loader 0.17.2, Fabric API 0.116.18+1.21.1, and GeckoLib 4.8.4 |
| Forge | Minecraft Forge 52.1.2 and GeckoLib 4.8.4 |
| NeoForge | NeoForge 21.1.267 and GeckoLib 4.8.4 |

Download the DinoHatch JAR built for your loader and place it, along with its dependencies, in your Minecraft `mods` folder. Do not mix JARs made for different loaders.

## Getting started

1. Explore and mine fossil-bearing stone to discover fossils and dormant eggs.
2. Place an Egg Incubator, open it, then put a Dormant Dragon Egg and fuel in their slots. The incubator accepts coal, charcoal, blaze powder, or an Amber Shard.
3. When incubation is complete, take the Hatching Egg from the output slot and use it on the ground to place it.
4. Wait for the egg to hatch. The hatchling bonds with the player who placed the egg and grows over time.
5. Feed your creature food that matches its diet to restore hunger and health and help it grow. When it reaches adulthood, equip a Prehistoric Saddle, then right-click it with an empty hand to ride.
6. Shift-right-click your tamed creature to open its menu.

## Controls

While mounted, press **R** to use your creature's skill or **X** to descend where supported. Change key bindings in Minecraft's **Controls** menu.

## Build from source

Requirements: Java 21. Clone the repository and run the Gradle wrapper from the project root:

```bash
./gradlew build
```

On Windows, use:

```powershell
.\gradlew.bat build
```

The loader-specific JARs are generated under each module's `build/libs/` directory (`fabric`, `forge`, and `neoforge`).

## Community

CurseForge: replace `[CURSEFORGE_SLUG]` in the downloads badge with your CurseForge project ID and link this section to the project page.

Discord: replace `[DISCORD_INVITE]` in the badge link with your server's invite code.

## License

DinoHatch is licensed under the MIT License. See [LICENSE](LICENSE).
