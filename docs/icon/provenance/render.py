#!/usr/bin/env python3
"""Brainage Combat Protocol - icon candidates (owner pick 27 Oct 2026: swords, not arrows).

Native 32x32 composition on the two vanilla sword textures, enlarged 16x with NEAREST to the
shipped 512x512 master and 4x to the 128x128 in-jar copy (the owner icon rule of 2026-10-02:
square, a power of two, 512 or 1024 px).

Same construction rules as the house pixel icons in
BrainageMinigames/docs/icon/provenance/pixel2/render.py: only integer NEAREST scaling, alpha
compositing, exact 90/180 degree transposes and vanilla 16x16 sprites.

    python3 render.py

Writes pixel/{a,b}.png (512 px masters), pixel/{a,b}-128.png (in-jar copies),
pixel/{a,b}-preview.png (4x) and pixel/manifest.json.

a  "one each way" - the owner's approved two-row arrangement with the arrows replaced by
                    swords: diamond pointing up-right above, iron pointing down-left below.
b  "crossed"     - the same two swords crossing at the centre as an emblem.
"""
from pathlib import Path
import hashlib
import json
import sys

sys.path.insert(0, str(Path(__file__).resolve().parent))
from iconkit import canvas, load, over, rot90ccw, expand, scale, write_png  # noqa: E402

ROOT = Path(__file__).resolve().parent
OUT = ROOT / "pixel"          # the house scripts write their PNGs to a subdirectory
OUT.mkdir(exist_ok=True)
SRC = ROOT / "sources"
SHIP = 512
JAR = 128
PREVIEW = 4
entries = []


def tex(name):
    return load(SRC / (name + ".png"))


def rot180(img):
    return rot90ccw(rot90ccw(img))


def dim(img, factor):
    """Brightness multiplier with integer maths only, so the palette stays exact."""
    out = img.copy()
    px = out.px
    for i in range(0, len(px), 4):
        if px[i + 3]:
            px[i] = px[i] * factor // 255
            px[i + 1] = px[i + 1] * factor // 255
            px[i + 2] = px[i + 2] * factor // 255
    return out


def emit(slug, im, notes, source):
    assert im.w == im.h == 32, (im.w, im.h)
    big = expand(im, SHIP)
    write_png(OUT / (slug + ".png"), big)
    write_png(OUT / (slug + "-preview.png"), scale(big, PREVIEW))
    write_png(OUT / (slug + "-128.png"), expand(im, JAR))
    entries.append(dict(
        slug=slug,
        label=notes,
        native="32x32",
        shipped="%dx%d" % (big.w, big.h),
        in_jar="%dx%d" % (JAR, JAR),
        enlargement="%dx NEAREST" % (SHIP // im.w),
        sha256=hashlib.sha256((OUT / (slug + ".png")).read_bytes()).hexdigest(),
        bytes=(OUT / (slug + ".png")).stat().st_size,
        in_jar_sha256=hashlib.sha256((OUT / (slug + "-128.png")).read_bytes()).hexdigest(),
        in_jar_bytes=(OUT / (slug + "-128.png")).stat().st_size,
        source=source,
        notes=notes,
    ))


# ---------------------------------------------------------------- a: one each way
# The approved two-row arrangement, arrows replaced by swords: the diamond sword at its
# native 16x16 in the upper band pointing up-right, the iron sword transposed exactly 180
# degrees in the lower band pointing down-left, each centred at x 8..23.
im = canvas(32)
over(im, tex("diamond_sword"), (8, 1))
over(im, rot180(tex("iron_sword")), (8, 15))
emit("a", im,
     "Two swords, one each way, at their native 16x16: the vanilla diamond sword at (8,1) "
     "pointing up-right, the vanilla iron sword transposed exactly 180 degrees at (8,15) "
     "pointing down-left. Both are centred on x 8..23 with 8 clear columns either side, and "
     "their tips almost meet in the middle: the client half and the server half of one "
     "versioned payload, which is what the library carries.",
     "Vanilla Java 26.2 client jar: item/diamond_sword.png, item/iron_sword.png")

# ---------------------------------------------------------------- b: crossed
# The same two swords crossing at the canvas centre: each is centred on (16,16), the diamond
# untransposed and the iron transposed exactly 90 degrees counter-clockwise, so the two blades
# form an X. The lower sword is held at 78% brightness so the crossing reads as two objects.
im = canvas(32)
over(im, dim(rot90ccw(tex("iron_sword")), 200), (8, 8))
over(im, tex("diamond_sword"), (8, 8))
emit("b", im,
     "The same two vanilla swords crossing at the canvas centre: both centred on (16,16), the "
     "diamond sword untransposed and the iron sword transposed exactly 90 degrees "
     "counter-clockwise, the iron held at 78% brightness (integer 200/255) so the crossing "
     "reads as two objects rather than one. The pair sits at native 16x16 with an 8 px margin "
     "on every side, so the emblem is compact rather than filling the canvas edge to edge.",
     "Vanilla Java 26.2 client jar: item/diamond_sword.png, item/iron_sword.png")

(OUT / "manifest.json").write_text(json.dumps({"entries": entries}, indent=2) + "\n")
print(json.dumps(entries, indent=2))
