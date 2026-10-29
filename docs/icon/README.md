# Brainage Combat Protocol icon

## What this is

`docs/icon/icon.png` - the master: 512x512 PNG, 8-bit RGBA, non-interlaced,
3,084 bytes, sha256 `b84bf2bdf1d0df12a746379e83a7ef2f22c63a08039e4574906be2e417a2a143`.

`docs/icon/icon-128.png` - the in-jar copy: 128x128 PNG, 8-bit RGBA, non-interlaced,
624 bytes, sha256 `b0a8c51b93e25de3158b2c76e6d43844f6b72dd4f74f7b3cfce5ac5df8907fd6`. It is what the mod ships, byte for byte, at:

- `src/main/resources/assets/brainage_combat_protocol/icon.png` in this repository; Skyport
  Minigames carries this repository as its `protocol/` git subtree, so the same file ships at
  `protocol/src/main/resources/assets/brainage_combat_protocol/icon.png` there

and the same file is declared in the mod metadata:

- `src/main/resources/fabric.mod.json` (Skyport Minigames: `protocol/src/main/resources/fabric.mod.json`)

The master follows the owner icon rule of 2026-10-02 (square, a power of two, 512 or 1024 px)
and the in-jar copy follows the house rule of shipping a 128 px icon: this is the size a mod
list draws, and here it is the same picture as the master at an exact integer scale, so no
new pixel values appear at either size.

## How it was made

**Generated pixel art derived from real vanilla client sword textures** - no renderer, no ML, no antialiasing. `provenance/render.py` (python3, standard library only) composes it with integer/nearest-neighbour operations only:

1. the vanilla `diamond_sword` at its native 16x16 at (8,1), pointing up-right;
2. the vanilla `iron_sword` transposed exactly 180 degrees at (8,15), pointing down-left, so the two blades are the owner's approved two-row arrangement with swords in place of arrows;
3. the 32x32 result enlarged **16x with NEAREST** to the master and **4x** to the in-jar copy.

## Source

| texture | origin | sha256 | used by this icon |
|---|---|---|---|
| `diamond_sword.png` | Java **26.2** client jar, `assets/minecraft/textures/item/diamond_sword.png` | `5634a8cb79a70beb306210de9ec492fc2d4dc8f739372683e9882ef06bf63008` | yes |
| `iron_sword.png` | Java **26.2** client jar, `assets/minecraft/textures/item/iron_sword.png` | `455f2c306a9ddc1da19b04603ae0047211e2f4e4817b105573fcdc29b3c6945f` | yes |

Both members are byte-identical to the 26.2 client jar; `source-provenance.json` records each jar member and hash. Re-extract with

```
unzip -p minecraft-merged.jar assets/minecraft/textures/item/diamond_sword.png > diamond_sword.png
unzip -p minecraft-merged.jar assets/minecraft/textures/item/iron_sword.png    > iron_sword.png
```

## Provenance files

| file | what it is |
|---|---|
| `provenance/render.py` | the author script that generates this icon (and this mod's other candidates) |
| `provenance/pngio.py` | the PNG reader/writer it uses, 8-bit RGBA, non-interlaced, standard library only |
| `provenance/iconkit.py` | alpha compositing, exact 90/180 degree transposes, NEAREST scaling, area-average reduction, raster primitives |
| `provenance/badge.py` | the shared 32x32 "serverbound" badge (where this mod uses one) |
| `provenance/pixel/*.png` | its output: every candidate, every 4x preview, every 128 px copy, and `manifest.json` |
| `provenance/sources/` | the textures and assets it reads, with `source-provenance.json` |
## How to regenerate

From `docs/icon/provenance` (python3.13, standard library only, no third-party packages):

```
python3 render.py
```

It rewrites everything in `pixel/`; compare `pixel/a.png` with the master's sha256 above
and `pixel/a-128.png` with the in-jar copy's.

The house pixel icons run the same operations through Pillow 12.3.0. This script uses the
standard library instead because Pillow's wheel cannot load on the machine it was authored on
(`libz.so.1` is not on the loader path of the NixOS system python); the arithmetic is the same
- integer NEAREST, source-over alpha, exact 90 degree transposes - so the output is
reproducible anywhere with a plain `python3`.

## Notes

- The owner's approved two-row arrangement, with the arrows replaced by one sword each way: the client half and the server half of one versioned payload.
- 8 clear columns either side keep the two 16x16 swords apart from the canvas edge.
