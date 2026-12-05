#!/usr/bin/env python3
"""Align a Compose frame sequence to a native one and report per-frame differences.

  align-frames.py NATIVE_DIR COMPOSE_DIR [--size 96] [--period MS]

Both dirs contain frame-NNN.png + times.txt (from tools/hm-record.py and `--record`). Frames are
downsampled to SIZE×SIZE grayscale; for each candidate phase offset the mean absolute difference
between each Compose frame and the native frame nearest in time is computed. Prints the best offset
and the per-frame error at that offset (0–255 scale).
"""
import pathlib, subprocess, sys

args = sys.argv[1:]
size = 96
period = None
if "--period" in args:
    i = args.index("--period"); period = float(args[i + 1]); del args[i:i + 2]
if "--size" in args:
    i = args.index("--size"); size = int(args[i + 1]); del args[i:i + 2]
native, compose = map(pathlib.Path, args)

def load(d):
    times = [float(t) for t in (d / "times.txt").read_text().split()]
    frames = []
    for i in range(len(times)):
        f = d / f"frame-{i:03d}.png"
        if not f.exists(): break
        frames.append(subprocess.run(["magick", str(f), "-resize", f"{size}x{size}!", "-colorspace", "gray", "-depth", "8", "gray:-"],
                                     capture_output=True, check=True).stdout)
    return times[:len(frames)], frames

nt, nf = load(native)
ct, cf = load(compose)
def diff(a, b): return sum(abs(x - y) for x, y in zip(a, b)) / len(a)
cache = {}
def nearest(t):
    return min(range(len(nt)), key=lambda i: abs(nt[i] - t))
best = None
if period:
    # Periodic animations: wrap Compose time into the native window and test every phase.
    offsets = range(0, int(period), 8)
    target = lambda t, off: nt[0] + ((t + off - nt[0]) % period)
    usable = [j for j, t in enumerate(ct) if t < period]
else:
    offsets = range(int(nt[0]), int(nt[-1] - ct[-1]) + 1, 8)
    target = lambda t, off: t + off
    usable = list(range(len(ct)))
for off in offsets:
    errs = []
    for j in usable:
        k = (j, nearest(target(ct[j], off)))
        if k not in cache: cache[k] = diff(cf[j], nf[k[1]])
        errs.append(cache[k])
    m = sum(errs) / len(errs)
    if best is None or m < best[0]: best = (m, off, errs)
m, off, errs = best
print(f"best offset {off}ms  mean error {m:.2f}  max {max(errs):.2f}")
print(" ".join(f"{e:.1f}" for e in errs))
