#!/usr/bin/env python3
"""Recover the scroll offset of the LongList scene from recorded frames.

  scroll-offset.py DIR [--device-width 1080] [--list-top 117] [--row 168]

Rows are 56vp (168px at 3x) with red = index × 3. For each frame the first row boundary below the
list top on a probe column is found; offset = index × row − (boundary − list top). Prints
`time_ms offset_px` (device pixels) per frame.
"""
import argparse, pathlib, subprocess
p = argparse.ArgumentParser()
p.add_argument("dir"); p.add_argument("--device-width", type=int, default=1080)
p.add_argument("--list-top", type=int, default=117); p.add_argument("--row", type=int, default=168)
a = p.parse_args()
d = pathlib.Path(a.dir)
times = [float(t) for t in (d / "times.txt").read_text().split()]
for i, t in enumerate(times):
    f = d / f"frame-{i:03d}.png"
    if not f.exists(): break
    w, h = map(int, subprocess.run(["magick", "identify", "-format", "%w %h", str(f)], capture_output=True, text=True).stdout.split())
    k = w / a.device_width
    x = int(1000 * k)
    raw = subprocess.run(["magick", str(f), "-crop", f"1x{h}+{x}+0", "+repage", "-depth", "8", "rgb:-"], capture_output=True).stdout
    reds = [raw[3 * y] for y in range(h)]
    top = int(a.list_top * k) + 2
    off = None
    for y in range(top, h - 2):
        if abs(reds[y] - reds[y - 1]) >= 2 and abs(reds[y + 1] - reds[y]) <= 1:
            idx = round(reds[y + 1] / 3)
            boundary = y / k
            off = idx * a.row - (boundary - a.list_top)
            break
    print(f"{t:.0f} {off if off is None else round(off)}")
