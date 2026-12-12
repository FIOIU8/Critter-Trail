# Critter Trail development

## Local build and tests

Use JDK 21 and the checked-in Gradle wrapper. From the repository root on Windows:

```powershell
.\gradlew.bat build
.\gradlew.bat runGameTestServer
.\gradlew.bat runClient
```

On Linux and macOS, use `./gradlew` instead. The mod JAR is written to `build/libs/`. Development instances live under `run/`, separate from installed Minecraft instances. The release JAR does not include the GameTest mod or its fixture.

## Porting to another Minecraft version

The default build targets Minecraft 1.21.1. The 1.21.2 and 1.21.3 ports are experimental preview targets. They use NeoForge 21.2.1-beta and 21.3.100, respectively:

```powershell
.\gradlew.bat '-Pmc_target=1.21.2' build runGameTestServer
.\gradlew.bat '-Pmc_target=1.21.2' runClient
.\gradlew.bat '-Pmc_target=1.21.3' build runGameTestServer
```

Each port writes its own JAR to `build/mc<version>/libs/` and its run data to `run/mc<version>/`. The base build still writes to `build/libs/` and `run/`. Shared gameplay, tests, animation poses, and textures stay in `src/main` and `src/gameTest`; version-specific adapters and recipe formats live in `src/compat`. Run `node tools/data.mjs` to regenerate the recipes for both resource formats from the same definitions. The 1.21.3 build reuses the 1.21.2 renderer and recipe format with a separate spawn egg adapter. The **Minecraft compatibility** workflow builds and runs server tests for all three targets on pushes to `main` and pull requests. It does not create releases.

Before adding a target to the release workflow, run its GameTests and check a client with a separate test world. Pay particular attention to the deer muzzle in motion, chameleons of different colors in the same view, and the bottled venom icon and inventory interaction. Verify client-to-server play before advertising multiplayer compatibility. Keep the baseline tests passing as you port.

## Adding a pet

- Add the species to `PetSpecies` with a stable ID, hitbox, stats, and IDs for its treat, meal, and toy. `PetRegistry` handles registration; `TrailPet` handles taming, synchronization, persistence, and breeding.
- Edit `tools/art-data.mjs` for the model parts, palette, and item art, then run `node tools/art.mjs`. Integrate the model and animations in the client code.
- Update habitats and recipes in `tools/data.mjs`, run `node tools/data.mjs`, and add names to the language files in `assets/crittertrail/lang/`.
- Do not rename or reuse published entity or item IDs. Changing IDs can break existing saves.

The generators do not require npm packages. Generated sources and resources are committed, so regular Gradle builds do not require Node.js.

## Draft releases

Set `mod_version` in `gradle.properties`, commit, and push the branch. Push an annotated `vX.Y.Z` tag matching that version. An ordinary branch push does not create a release draft. Use `0.x.y` for previews, starting with `v0.0.1`. Optionally add `docs/releases/X.Y.Z.md` for player-facing release notes; otherwise GitHub generates the notes.

The **Draft release** workflow runs the same build and GameTest matrix as **Minecraft compatibility** and attaches one JAR per target after all builds and tests pass. A `0.x.y` tag creates an unpublished draft marked as a pre-release and not as the latest stable release. Check the notes, download names, and pre-release setting before choosing **Publish release**.

The workflow does not replace existing drafts or releases. If it created a draft but did not finish uploading assets, use the matching `mod-jar-<minecraft-version>` artifacts from that Actions run to attach the missing JARs manually. Leave existing version tags on their original commits.
