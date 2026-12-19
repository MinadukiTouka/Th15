#!/usr/bin/env python3
"""Turn the extracted TH15 ICO into Android density-specific launcher PNGs.

The original th15.exe resource only contains one 32x32 frame. We preserve the
whole official image (no redrawing) and use high-quality Lanczos upscaling for
the Android mipmaps. Requires Pillow at development time only.
"""
from __future__ import annotations

import argparse
from pathlib import Path

from PIL import Image


DENSITIES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("ico", type=Path)
    ap.add_argument("--res", type=Path, required=True)
    args = ap.parse_args()
    with Image.open(args.ico) as source:
        # The supplied resource has a single 32x32 frame. Refuse silent art
        # changes if a future source ICO has a different layout.
        frame = source.convert("RGBA")
        if frame.size != (32, 32):
            raise SystemExit(f"expected the verified 32x32 frame, got {frame.size}")
        for density, size in DENSITIES.items():
            out = args.res / f"mipmap-{density}" / "ic_launcher.png"
            out.parent.mkdir(parents=True, exist_ok=True)
            frame.resize((size, size), Image.Resampling.LANCZOS).save(out, optimize=True)
            print(f"{out}: {size}x{size}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
