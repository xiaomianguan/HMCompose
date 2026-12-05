#!/usr/bin/env python3
"""Record HarmonyOS emulator frames around an input, for frame-by-frame animation comparison.

Requires the emulator to run with `-streamOutput` (frames are read from /dev/shm/emu-shm-frame-<port>).

  hm-record.py OUT_DIR (--tap X Y | --swipe X1 Y1 X2 Y2 MS | --shell CMD) [--crop WxH+X+Y] [--frames 45] [--fps 60] [--lead 5]

Writes OUT_DIR/frame-NNN.png (optionally cropped) and OUT_DIR/times.txt (ms relative to the input command).
"""
import argparse
import mmap
import os
import pathlib
import struct
import subprocess
import time

p = argparse.ArgumentParser()
p.add_argument("out")
p.add_argument("--tap", nargs=2, type=int)
p.add_argument("--swipe", nargs=5, type=int, metavar=("X1", "Y1", "X2", "Y2", "MS"))
p.add_argument("--shell", help="device shell command used as the input (e.g. an aa start)")
p.add_argument("--crop")
p.add_argument("--frames", type=int, default=45)
p.add_argument("--fps", type=int, default=60)
p.add_argument("--lead", type=int, default=5, help="frames captured before the input")
p.add_argument("--port", type=int, default=15555)
p.add_argument("--device-width", type=int, default=1080, help="crop coordinates are in device pixels of this width")
a = p.parse_args()

hdc = os.environ.get("HDC", str(pathlib.Path.home() / ".cache/hmcompose-tools/sdk-26.0.1/command-line-tools/sdk/default/openharmony/toolchains/hdc"))
header = struct.Struct("<IIQQIIIII")
out = pathlib.Path(a.out)
out.mkdir(parents=True, exist_ok=True)

with open(f"/dev/shm/emu-shm-frame-{a.port}", "rb") as fp, mmap.mmap(fp.fileno(), 0, access=mmap.ACCESS_READ) as seg:
    def frame():
        before = seg[:header.size]
        magic, ready, index, ts, w, h, fmt, enc, length = header.unpack(before)
        if (magic, ready, fmt, enc) != (0x52464D48, 1, 0, 0) or not 0 < length == w * h * 4 <= len(seg) - header.size:
            return None
        data = seg[header.size:header.size + length]
        return (index, w, h, data) if seg[:header.size] == before else None

    frames, times, trigger, t0, last = [], [], None, None, None
    start = time.monotonic()
    for step in range(a.frames):
        if step == a.lead:
            t0 = time.monotonic()
            if a.shell:
                cmd = [a.shell]
            else:
                cmd = ["uitest", "uiInput"] + (["click", *map(str, a.tap)] if a.tap else ["swipe", *map(str, a.swipe)])
            trigger = subprocess.Popen([hdc, "-t", f"127.0.0.1:{a.port}", "shell", *cmd], stdout=subprocess.DEVNULL)
        last = frame() or last
        frames.append(last)
        times.append(time.monotonic())
        time.sleep(max(0, start + (step + 1) / a.fps - time.monotonic()))
    if trigger:
        trigger.wait(timeout=5)

for i, (f, t) in enumerate(zip(frames, times)):
    _, w, h, data = f
    vf = []
    if a.crop:
        k = w / a.device_width
        cw, rest = a.crop.split("x"); ch, cx, cy = rest.split("+")
        vf = ["-vf", "crop=" + ":".join(str(round(int(v) * k)) for v in (cw, ch, cx, cy))]
    subprocess.run(["ffmpeg", "-v", "error", "-f", "rawvideo", "-pixel_format", "rgba", "-video_size", f"{w}x{h}",
                    "-i", "-", *vf, "-frames:v", "1", "-y", str(out / f"frame-{i:03d}.png")], input=data, check=True)
(out / "times.txt").write_text("\n".join(f"{(t - t0) * 1000:.0f}" for t in times) + "\n")
print(out)
