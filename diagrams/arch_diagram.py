"""
arch_diagram.py
Generates the high-level system architecture diagram.
Output: ../figures/arch_diagram.pdf
"""

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import matplotlib.patches as mpatches
from matplotlib.patches import FancyBboxPatch, FancyArrowPatch

OUT = "../figures/arch_diagram.pdf"

DARK_BLUE   = "#003580"
MID_BLUE    = "#1a6fb5"
LIGHT_BLUE  = "#d6e8fb"
LIGHT_GREEN = "#d4edda"
LIGHT_GRAY  = "#f5f5f5"
ORANGE      = "#e07b00"
RED         = "#c0392b"
WHITE       = "#ffffff"

fig, ax = plt.subplots(figsize=(14, 9))
ax.set_xlim(0, 14)
ax.set_ylim(0, 9)
ax.axis("off")


def box(ax, x, y, w, h, label, sublabel="", fc=LIGHT_BLUE, ec=DARK_BLUE,
        fontsize=10, labelsize=9):
    rect = FancyBboxPatch((x, y), w, h,
                          boxstyle="round,pad=0.08",
                          facecolor=fc, edgecolor=ec, linewidth=1.5, zorder=2)
    ax.add_patch(rect)
    yc = y + h / 2 + (0.15 if sublabel else 0)
    ax.text(x + w / 2, yc, label, ha="center", va="center",
            fontsize=fontsize, fontweight="bold", color=DARK_BLUE, zorder=3)
    if sublabel:
        ax.text(x + w / 2, y + h / 2 - 0.22, sublabel, ha="center", va="center",
                fontsize=labelsize - 1, color="#333333", zorder=3, style="italic")


def arrow(ax, x1, y1, x2, y2, label="", color=DARK_BLUE, lw=1.5, style="->"):
    ax.annotate("", xy=(x2, y2), xytext=(x1, y1),
                arrowprops=dict(arrowstyle=style, color=color, lw=lw), zorder=4)
    if label:
        mx, my = (x1 + x2) / 2, (y1 + y2) / 2
        ax.text(mx, my + 0.15, label, ha="center", va="bottom",
                fontsize=8, color=color, zorder=5)


def dbl_arrow(ax, x1, y1, x2, y2, label="", color=DARK_BLUE, lw=1.5):
    ax.annotate("", xy=(x2, y2), xytext=(x1, y1),
                arrowprops=dict(arrowstyle="<->", color=color, lw=lw), zorder=4)
    if label:
        mx, my = (x1 + x2) / 2, (y1 + y2) / 2
        ax.text(mx, my + 0.15, label, ha="center", va="bottom",
                fontsize=8, color=color, zorder=5)


# ── ATM Clients ────────────────────────────────────────────────────────────────
atm_x = [0.4, 0.4, 0.4]
atm_y = [6.8, 4.6, 2.4]
atm_labels = ["ATM Client 1", "ATM Client 2", "ATM Client 3"]

for (x, y, lbl) in zip(atm_x, atm_y, atm_labels):
    box(ax, x, y, 2.6, 1.6, lbl,
        sublabel="Swing GUI\nProtocol Handler",
        fc=LIGHT_BLUE, ec=DARK_BLUE, fontsize=9)

# bracket around ATMs
bx = FancyBboxPatch((0.2, 2.1), 3.1, 6.6,
                    boxstyle="round,pad=0.1",
                    facecolor="none", edgecolor=MID_BLUE,
                    linewidth=1.0, linestyle="dashed", zorder=1)
ax.add_patch(bx)
ax.text(1.75, 8.85, "ATM Machines (up to 3)", ha="center", va="center",
        fontsize=9, color=MID_BLUE)

# ── Bank Server ─────────────────────────────────────────────────────────────────
box(ax, 5.0, 5.5, 3.8, 2.8, "BankServer",
    sublabel="ServerSocket + Thread pool",
    fc="#e8f4e8", ec="#1e7e1e", fontsize=10)

box(ax, 5.0, 3.2, 3.8, 1.8, "ClientHandler",
    sublabel="Per-session thread\nAuth + Transactions",
    fc=LIGHT_BLUE, ec=DARK_BLUE, fontsize=9)

box(ax, 5.0, 1.0, 3.8, 1.8, "CryptoUtils",
    sublabel="AES-CBC · HMAC · KDF · Nonce",
    fc="#fff3cd", ec=ORANGE, fontsize=9)

# ── Support Modules ─────────────────────────────────────────────────────────────
box(ax, 9.8, 6.5, 3.5, 1.4, "AccountManager",
    sublabel="accounts.txt (thread-safe)",
    fc=LIGHT_GREEN, ec="#155724", fontsize=9)

box(ax, 9.8, 4.5, 3.5, 1.4, "AuditLogger",
    sublabel="audit.log.enc (AES encrypted)",
    fc=LIGHT_GREEN, ec="#155724", fontsize=9)

box(ax, 9.8, 2.5, 3.5, 1.4, "ServerGUI",
    sublabel="Swing log panel",
    fc=LIGHT_BLUE, ec=DARK_BLUE, fontsize=9)

# ── Arrows: ATMs → Server ───────────────────────────────────────────────────────
for y_atm in [7.6, 5.4, 3.2]:
    dbl_arrow(ax, 3.0, y_atm, 5.0, 6.4,
              label="TCP / AES+HMAC" if y_atm == 7.6 else "",
              color=DARK_BLUE, lw=1.4)

# ── Arrows: Server internals ────────────────────────────────────────────────────
arrow(ax, 6.9, 5.5, 6.9, 5.0,  color=DARK_BLUE, lw=1.4)
arrow(ax, 6.9, 3.2, 6.9, 2.8,  color=DARK_BLUE, lw=1.4)

# ── Arrows: ClientHandler → support ────────────────────────────────────────────
dbl_arrow(ax, 8.8, 4.0, 9.8, 7.2, color="#155724", lw=1.2)
dbl_arrow(ax, 8.8, 3.7, 9.8, 5.2, color="#155724", lw=1.2)
arrow(ax, 8.8, 3.5, 9.8, 3.2, color=DARK_BLUE, lw=1.2)

# ── Legend ──────────────────────────────────────────────────────────────────────
legend_patches = [
    mpatches.Patch(facecolor=LIGHT_BLUE, edgecolor=DARK_BLUE, label="Core protocol"),
    mpatches.Patch(facecolor="#e8f4e8",  edgecolor="#1e7e1e",  label="Server entry"),
    mpatches.Patch(facecolor=LIGHT_GREEN, edgecolor="#155724", label="Data / IO"),
    mpatches.Patch(facecolor="#fff3cd",  edgecolor=ORANGE,     label="Crypto helpers"),
]
ax.legend(handles=legend_patches, loc="lower right", fontsize=8, framealpha=0.9)

ax.set_title("Secure Banking System — Architecture Overview",
             fontsize=13, fontweight="bold", color=DARK_BLUE, pad=10)

fig.tight_layout()
fig.savefig(OUT, dpi=200, bbox_inches="tight")
print(f"Saved {OUT}")
