"""
kdf_diagram.py
Generates the Key Derivation Function diagram.
Output: ../figures/kdf_diagram.pdf
"""

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import matplotlib.patches as mpatches

OUT = "../figures/kdf_diagram.pdf"

DARK_BLUE  = "#003580"
MID_BLUE   = "#1a6fb5"
LIGHT_BLUE = "#d6e8fb"
ORANGE     = "#e07b00"
GREEN      = "#155724"
LIGHT_GREEN= "#d4edda"
GOLD       = "#fff3cd"
GOLD_EDGE  = "#e07b00"
GRAY       = "#888888"

fig, ax = plt.subplots(figsize=(9, 7))
ax.set_xlim(0, 9)
ax.set_ylim(0, 7)
ax.axis("off")


def rbox(ax, x, y, w, h, label, sublabel="", fc=LIGHT_BLUE, ec=DARK_BLUE,
         fontsize=10):
    rect = mpatches.FancyBboxPatch((x, y), w, h,
                                   boxstyle="round,pad=0.1",
                                   facecolor=fc, edgecolor=ec, linewidth=1.6,
                                   zorder=2)
    ax.add_patch(rect)
    yc = y + h / 2 + (0.12 if sublabel else 0)
    ax.text(x + w / 2, yc, label, ha="center", va="center",
            fontsize=fontsize, fontweight="bold", color=DARK_BLUE, zorder=3)
    if sublabel:
        ax.text(x + w / 2, y + h / 2 - 0.18, sublabel,
                ha="center", va="center",
                fontsize=fontsize - 1.5, color="#555555", zorder=3, style="italic")


def arr(ax, x1, y1, x2, y2, lbl="", color=DARK_BLUE, lw=1.6):
    ax.annotate("", xy=(x2, y2), xytext=(x1, y1),
                arrowprops=dict(arrowstyle="-|>", color=color, lw=lw), zorder=4)
    if lbl:
        mx, my = (x1 + x2) / 2, (y1 + y2) / 2
        ax.text(mx + 0.12, my, lbl, ha="left", va="center",
                fontsize=8.5, color=color)


# Master Secret box
rbox(ax, 3.0, 5.5, 3.0, 1.0, "Master Secret  (MS)",
     sublabel="128-bit random, per session",
     fc=GOLD, ec=GOLD_EDGE, fontsize=10)

# SHA-256 KDF box
rbox(ax, 3.3, 3.8, 2.4, 1.0, "SHA-256 KDF",
     sublabel="domain-separated labels",
     fc="#e8eaf6", ec=MID_BLUE, fontsize=10)

# Arrow MS → KDF
arr(ax, 4.5, 5.5, 4.5, 4.8, color=GOLD_EDGE, lw=2.0)

# enc label arrow
rbox(ax, 1.1, 1.8, 2.5, 1.2, "$K_{\\mathrm{enc}}$",
     sublabel='SHA-256(MS || "enc")\nFirst 128 bits → AES-128-CBC',
     fc=LIGHT_BLUE, ec=DARK_BLUE, fontsize=10)

# mac label arrow
rbox(ax, 5.4, 1.8, 2.5, 1.2, "$K_{\\mathrm{mac}}$",
     sublabel='SHA-256(MS || "mac")\nFull 256 bits → HMAC-SHA-256',
     fc=LIGHT_GREEN, ec=GREEN, fontsize=10)

# KDF → Kenc
arr(ax, 3.8, 3.8, 2.35, 3.0, color=DARK_BLUE, lw=1.8)
# KDF → Kmac
arr(ax, 5.2, 3.8, 6.65, 3.0, color=GREEN, lw=1.8)

# Usage boxes
rbox(ax, 0.5, 0.3, 3.5, 1.0, "Encrypt / Decrypt",
     sublabel="AES-128-CBC per transaction",
     fc="#e8f4fd", ec=MID_BLUE, fontsize=9)

rbox(ax, 5.0, 0.3, 3.5, 1.0, "Authenticate",
     sublabel="HMAC-SHA-256 per message",
     fc="#f0fff4", ec=GREEN, fontsize=9)

arr(ax, 2.35, 1.8, 2.25, 1.3, color=DARK_BLUE)
arr(ax, 6.65, 1.8, 6.75, 1.3, color=GREEN)

# Concat indicators
ax.text(3.3, 3.45, r'$MS \;\|\;$ "enc"', ha="right", va="center",
        fontsize=8, color=DARK_BLUE, style="italic")
ax.text(5.7, 3.45, r'"mac" $\|\; MS$', ha="left", va="center",
        fontsize=8, color=GREEN, style="italic")

ax.set_title("Key Derivation from Master Secret",
             fontsize=13, fontweight="bold", color=DARK_BLUE, pad=12)

fig.tight_layout()
fig.savefig(OUT, dpi=200, bbox_inches="tight")
print(f"Saved {OUT}")
