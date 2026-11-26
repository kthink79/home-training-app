#!/usr/bin/env python3
"""모션 가이드 포즈 미리보기 렌더러.

앱 단위 테스트(MotionPreviewTest)가 내보낸 poses.json 을 읽어
Skeleton.kt 와 같은 수식으로 스틱 피겨를 그려 PNG 로 저장한다.
"""
import json
import math
import sys
from pathlib import Path

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

TORSO = 0.22
NECK = 0.095
THIGH = 0.155
SHIN = 0.155
UPPER = 0.125
FORE = 0.125
HEAD_R = 0.048
FIELDS = ["hipX", "hipY", "lean", "thighL", "shinL", "thighR", "shinR",
          "armL", "foreL", "armR", "foreR", "lift"]


def ease(t):
    x = max(0.0, min(1.0, t))
    return x * x * (3 - 2 * x)


def blend(a, b, t):
    e = ease(t)
    return {k: a[k] + (b[k] - a[k]) * e for k in FIELDS}


def step(deg, length):
    rad = math.radians(deg)
    return math.sin(rad) * length, math.cos(rad) * length


def add(p, d):
    return p[0] + d[0], p[1] + d[1]


def figure(p):
    hip = (p["hipX"], p["hipY"] + p["lift"])
    lean = math.radians(p["lean"])
    shoulder = (hip[0] + math.sin(lean) * TORSO, hip[1] - math.cos(lean) * TORSO)
    head = (shoulder[0] + math.sin(lean) * NECK, shoulder[1] - math.cos(lean) * NECK)
    kneeL = add(hip, step(p["thighL"], THIGH))
    footL = add(kneeL, step(p["shinL"], SHIN))
    kneeR = add(hip, step(p["thighR"], THIGH))
    footR = add(kneeR, step(p["shinR"], SHIN))
    elbowL = add(shoulder, step(p["armL"], UPPER))
    handL = add(elbowL, step(p["foreL"], FORE))
    elbowR = add(shoulder, step(p["armR"], UPPER))
    handR = add(elbowR, step(p["foreR"], FORE))
    return dict(hip=hip, shoulder=shoulder, head=head,
                kneeL=kneeL, footL=footL, kneeR=kneeR, footR=footR,
                elbowL=elbowL, handL=handL, elbowR=elbowR, handR=handR)


def ground_level(script):
    lowest = 0.0
    for t in (0.0, 0.25, 0.5, 0.75, 1.0):
        f = figure(blend(script["from"], script["to"], t))
        lowest = max(lowest, f["footL"][1], f["footR"][1],
                     f["handL"][1], f["handR"][1], f["hip"][1])
    return min(max(lowest + 0.012, 0.6), 0.98)


def draw(ax, script, phase):
    ax.set_xlim(0, 1)
    ax.set_ylim(1, 0)
    ax.set_aspect("equal")
    ax.axis("off")
    ax.axhline(ground_level(script), color="#2B3B42", lw=1.2)

    p = blend(script["from"], script["to"], phase)
    f = figure(p)
    accent = "#2ED3A6"
    dim = "#1c8f74"

    def line(a, b, color, lw=4, z=2):
        ax.plot([a[0], b[0]], [a[1], b[1]], color=color, lw=lw,
                solid_capstyle="round", zorder=z)

    line(f["hip"], f["kneeL"], dim, z=1)
    line(f["kneeL"], f["footL"], dim, z=1)
    line(f["shoulder"], f["elbowL"], dim, z=1)
    line(f["elbowL"], f["handL"], dim, z=1)
    line(f["hip"], f["shoulder"], accent, 5, z=3)
    line(f["hip"], f["kneeR"], accent, 4, z=4)
    line(f["kneeR"], f["footR"], accent, 4, z=4)
    line(f["shoulder"], f["elbowR"], accent, 4, z=4)
    line(f["elbowR"], f["handR"], accent, 4, z=4)

    ax.add_patch(plt.Circle(f["head"], HEAD_R, color=accent, zorder=5))
    ax.add_patch(plt.Circle((f["head"][0] + HEAD_R * 0.45, f["head"][1] - HEAD_R * 0.12),
                            HEAD_R * 0.34, color="#0B1013", zorder=6))
    ax.set_title(f'{script["name"]} {phase:.1f}', fontsize=9, color="#F3F8F7", pad=2)
    ax.set_facecolor("#141D22")


def main():
    src = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("app/build/motion-preview/poses.json")
    out_dir = src.parent
    scripts = json.loads(src.read_text())
    chunk = 7
    for i in range(0, len(scripts), chunk):
        part = scripts[i:i + chunk]
        fig, axes = plt.subplots(len(part), 3, figsize=(6, 2 * len(part)), dpi=130)
        fig.patch.set_facecolor("#141D22")
        for row, script in enumerate(part):
            for col, phase in enumerate([0.0, 0.5, 1.0]):
                ax = axes[row][col]
                draw(ax, script, phase)
                if col == 1:
                    ax.text(0.5, 1.06, script["note"], transform=ax.transAxes,
                            ha="center", fontsize=6.5, color="#94A6A9")
        plt.tight_layout()
        out = out_dir / f"motion-sheet-{i // chunk + 1}.png"
        fig.savefig(out, facecolor=fig.get_facecolor())
        plt.close(fig)
        print("wrote", out)


if __name__ == "__main__":
    main()
