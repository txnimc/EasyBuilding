# Easy Building

Hold to place blocks accurately and reach around edges to bridge, Bedrock style. Client-side only: works on any
server, vanilla included.

- **Accurate placement.** Hold the use key and sweep the crosshair: a block goes down every time it reaches a new
  spot, however fast you move, instead of one every 4 ticks wherever the crosshair happens to be. Doors, chests and
  other blocks you can use still work as usual (sneak to place against them). Also for tools (strip, path, till),
  flint and steel, buckets, armor stands, item frames and spawn eggs, each with its own switch.
- **Reach-around.** Look down past the edge of the block you stand on and place a block in front of it, with nothing
  under the crosshair. Hold the use key and walk to bridge. Works upward past the edge of a ceiling right above your
  head too. Slabs keep to the half of the slab you build from. A small mark under the crosshair shows when it applies.
- Toggle keys for both (Controls, Gameplay; unbound to start with), settings in `config/easy_building-client.toml`.
- Optional fast breaking (off): no pause between breaking one block and the next.

Needs [TxniLib](https://modrinth.com/mod/txnilib) (and Fabric API on Fabric). With Reacharound or Quark installed,
reach-around is left to them; with another Accurate Block Placement installed, accurate placement is.

Accurate placement is adapted from [Accurate Block Placement: Reborn](https://github.com/KadTheHunter/AccurateBlockPlacement-Reborn)
(MIT, see `THIRD_PARTY_NOTICES.md`).

Built from one source tree for Fabric, NeoForge and Forge across Minecraft versions with
[Stonecutter](https://stonecutter.kikugie.dev/). See
`dev/playtest/README.md` for the automated playtests.

| Minecraft | Loaders |
|---|---|
| 26.4.1 | Fabric, NeoForge |
| 26.1.2 | Fabric, NeoForge |
| 1.21.1 | Fabric, NeoForge |
| 1.20.1 | Fabric, Forge |

## Building

Needs JDK 25 for Gradle (other JDKs are downloaded as needed).

```
./gradlew dist          # all jars into dist/
./gradlew :26.4.1-fabric:runClient
```
