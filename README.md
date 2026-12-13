# Critter Trail

[简体中文](README.zh-CN.md)

By **FIOIU8**

Critter Trail adds five pets to Minecraft survival: crabs, deer, hamsters, chameleons, and sandband snakes. Each has original pixel art, a custom model and animations, and its own food and toy. Pets do not need regular feeding to survive. No additional mods are required.

![In-game group photo: a crab, deer, hamster, chameleon, and sandband snake along a forest trail](docs/pets-in-game.png)

## Installation and multiplayer

Download the mod for your Minecraft Java Edition and NeoForge version from [GitHub Releases](https://github.com/FIOIU8/Critter-Trail/releases). Put the downloaded `.jar` in your instance's `mods` folder and start Minecraft with NeoForge. Check the release notes for supported game and loader versions.

The server and every player need the **same mod build**, including when you play over LAN. Back up an existing world before installing. To find the new pets, try exploring newly generated areas in their habitats.

## Habitats and pet items

| Pet | Wild habitat | Treat | Breeding meal | Toy |
| --- | --- | --- | --- | --- |
| Crab | Beach, snowy beach, stony shore | Kelp Bite | Shellfish Platter | Tide Ball |
| Deer | Forest, birch forest, old growth birch forest, flower forest, meadow | Apple Slice | Orchard Mash | Willow Ring |
| Hamster | Plains, sunflower plains, meadow | Seed Cluster | Grain Porridge | Chew Block |
| Chameleon | Jungle, sparse jungle, bamboo jungle, mangrove swamp | Berry Lure | Honeyfruit Bowl | Vine Knot |
| Sandband snake | Savanna, savanna plateau, badlands, wooded badlands, desert, sparse jungle | Egg Morsel | Hunter's Platter | Rattle Rope |

All five spawn eggs are in the Critter Trail Creative tab. The pet items use shapeless recipes, which appear in the recipe book once you obtain the key ingredient.

| Result | Ingredients |
| --- | --- |
| Kelp Bite ×4 | Dried Kelp + Wheat Seeds |
| Shellfish Platter | Bowl + Kelp + Raw Cod |
| Tide Ball | Slimeball + Prismarine Shard + String |
| Apple Slice ×4 | Apple |
| Orchard Mash | Bowl + Apple + Sweet Berries + Wheat |
| Willow Ring | 2 Sticks + String + Vines |
| Seed Cluster ×4 | Wheat Seeds + Pumpkin Seeds |
| Grain Porridge | Bowl + Wheat + Beetroot + Wheat Seeds |
| Chew Block | Stick + Wheat Seeds + Oak Planks |
| Berry Lure ×4 | Sweet Berries + Melon Seeds + Sugar |
| Honeyfruit Bowl | Bowl + Honeycomb + Melon Slice |
| Vine Knot | Vines + Bamboo + String |
| Egg Morsel ×4 | Egg + Wheat Seeds |
| Hunter's Platter | Bowl + Raw Rabbit + Egg |
| Rattle Rope | Copper Ingot + String + Bamboo |

## Animal drops and crab shell armor

### Animal drops

| Animal | Drops on death | Uses |
| --- | --- | --- |
| Crab | 1 raw crab meat (60%) or 1–2 crab shells (40%), never both | Raw crab meat restores 2 hunger points. Cook it in a furnace, smoker, or campfire to make cooked crab meat, which restores 5. Use crab shells to craft and repair crab shell armor. |
| Hamster | 1–2 foraged seeds | Craft 1 foraged seed into 2 seed clusters. |
| Sandband snake | 1–2 sandband scales | Use 1 scale instead of the copper ingot in the rattle rope recipe. You still need string and bamboo. |
| Deer and chameleons | No items or experience | These animals are protected in the mod. |

### Crab shell armor

Arrange crab shells in a crafting table using the standard armor patterns.

| Piece | Crab shells required | Armor points |
| --- | ---: | ---: |
| Helmet | 5 | 2 |
| Chestplate | 8 | 5 |
| Leggings | 7 | 4 |
| Boots | 4 | 1 |
| **Full set** | **24** | **12** |

Repair any piece at an anvil using crab shells.

![Full crab shell armor beside an anvil, with a crab shell and raw and cooked crab meat in item frames](docs/crab-armor-in-game.png)

## Chameleon camouflage

Wild and tamed chameleons gradually blend into the block beneath them. They turn green on grass, yellow on sand, and gray on stone, and can match colored wool. Grass and foliage colors vary by biome; in water, a chameleon takes on the local water color. Ask one to stay, then swap the block beneath it to see the transition.

![Three chameleons matching red wool, grass, and blue wool](docs/chameleon-in-game.png)

## Sandband snakes and venom

The sandband snake is a fictional species, not a depiction of any real snake. It has dark bands over a sandy back.

![Close-up of a sandband snake on red sand](docs/snake-in-game.png)

- **Wild snakes:** Adult wild snakes hiss when players get too close, then bite at close range. Back away when you hear a hiss. Sneak or hold an Egg Morsel to approach safely. Tamed snakes do not attack players on their own, and wild snakes do not bite in Peaceful difficulty.
- **Collecting and brewing:** Sneak and use a glass bottle on an adult snake you own to get Bottled Snake Venom. Each snake takes two minutes to replenish its venom, even if you log out and back in. Brew it with an Awkward Potion to make a Potion of Snake Venom. Redstone extends the duration; gunpowder and dragon's breath work as they do with vanilla potions.
- **Venom effects:** Bites and potions cause Poison and Neurovenom. Neurovenom limits movement, jumping, and attacking, drains air, and occasionally causes brief screen distortion and a faint rustle only the affected player hears. It does not cause suffocation on land by itself, but be careful in water. Milk clears these effects. Lower Distortion Effects in Minecraft's accessibility settings to reduce the visual effect.

## Caring for pets

1. Feed a wild animal three matching treats to tame it. If another player feeds it, trust starts over for that player.
2. Use an empty hand on your pet to switch between following and staying. Sneak while using an empty hand to check its bond, health, and current command without changing the command.
3. Treats heal **3 health** and grant **5 bond XP**, with a 45-second cooldown. Toys grant **8 bond XP** and use one durability, with a 60-second cooldown. Cooldowns advance in game time, not while the server is stopped.
4. The five bond levels unlock at 0, 15, 40, 75, and 120 XP. Each level gained adds **one heart** to maximum health.
5. To breed, set two adult pets you own of the same species to follow, and give each its breeding meal. Both must have at least a level 2 bond. The offspring shares their owner and starts at level 1.

Pets can still take damage. They do not follow you across dimensions or return from unloaded chunks on demand, so leave them somewhere safe before long trips.

## License

- **Code, tooling, configuration, and written documentation:** [Apache License 2.0](LICENSE). See [NOTICE](NOTICE). The NeoForge template keeps its [MIT license](TEMPLATE_LICENSE.txt).
- **Original artwork:** The separate [Critter Trail Asset License](LICENSE-ASSETS) allows you to reuse, modify, and redistribute the artwork noncommercially, including in your own mods, resource packs, and modpacks. Include the license, credit FIOIU8, link to the original project, and state whether you modified the artwork.
- **No paid or commercial use of the artwork.** Voluntary donations are allowed only if donors receive no extra content, features, early access, or other benefits. The artwork restrictions do not apply when you reuse only the Apache-licensed code.
- Minecraft assets, sounds, and illustrative screenshots are not licensed for reuse by this project. Critter Trail is not an official Minecraft product and is not endorsed by Mojang or Microsoft.

To build or contribute, see the [developer guide](docs/DEVELOPMENT.md).
