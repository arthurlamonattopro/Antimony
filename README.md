<img src="src/main/resources/icon.png" width="128">

# Antimony

Antimony is a free and open-source, client-side rendering performance mod for **Minecraft 1.12.2 (Forge)**. This port is a fresh, focused implementation for the legacy 1.12.2 rendering pipeline rather than a direct port of the modern Sodium/Embeddium codebase.

Despite sharing a name and lineage with Sodium/Embeddium, Antimony is **not supported by CaffeineMC**. Do not report issues encountered with it to their bug tracker or Discord - please open an issue on our [Issues page](https://github.com/arthurlamonattopro/Antimony/issues).

## Requirements

* Minecraft 1.12.2 with Forge (14.23.5.2847 or newer)
* [MixinBooter](https://github.com/CleanroomMC/MixinBooter) 12.8 or newer (required for the client mixins)

## Features

* **Fast chunk cache** - snapshots the 18x18x18 block/light neighbourhood used for chunk meshing into flat arrays, then releases the snapshot once the chunk is rebuilt
* **Fast chunk meshing** - allocation-light chunk rebuild path with a primitive visibility graph, pooled cursor, cached render layers and no per-block iterator boxing
* **Configurable chunk builder threads** - override Minecraft's automatic worker thread count in `config/antimony.cfg`
* **Chunk-section particle and entity culling** - skips entities and particles that fall outside the chunk sections visible through terrain occlusion, with conservative bypasses for players, glowing entities, ridden entities and oversized bounds
* **Optional leaves culling** - culls leaf-to-leaf faces when Fancy leaves are enabled (off by default)

Every optimization can be toggled from `config/antimony.cfg`, from the Sodium-style options screen, or in-game with the client command:

```
/antimony status
/antimony config
/antimony toggle <fastChunkCache|fastChunkMeshing|entityCulling|particleCulling|leavesCulling>
/antimony threads <0-32>
/antimony reload
```

The options screen has General, Quality, Performance and Advanced tabs, search, tooltips, and Apply/Undo/Done buttons. Open it from **Options > Video Settings**, from the **Config** button for Antimony in Forge's mod list, or with `/antimony config`. Vanilla video options remain available from the **Vanilla Video...** button in Antimony's screen.

A chunk builder thread value of `0` keeps Minecraft's automatic calculation. Thread count changes take effect after reloading the world.

## Building

Java 17 or newer is required to run Gradle and Jabel (sources are compiled to Java 8 bytecode for 1.12.2; the RetroFuturaGradle build also uses a Java 8 toolchain, which Gradle can provision if needed).

```
./gradlew build
```

The ready-to-install, reobfuscated mod jar is written to `build/libs/antimony-<version>.jar`. The `-dev` jar is the un-reobfuscated development artifact and should not be installed in a normal Forge client.

## Credits

* JellySquid & the CaffeineMC team, for Sodium
* embeddedt and contributors, for Embeddium/Antimony
* Asek3, for early Forge rendering work that informed the ecosystem

## License

Antimony is licensed under the Lesser GNU General Public License version 3.
