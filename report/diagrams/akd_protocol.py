"""
akd_protocol.py
Generates the Authenticated Key Distribution protocol sequence diagram.
Output: ../figures/akd_protocol.pdf
"""

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import matplotlib.patches as mpatches

OUT = "../figures/akd_protocol.pdf"

DARK_BLUE  = "#003580"
MID_BLUE   = "#1a6fb5"
LIGHT_BLUE = "#d6e8fb"
ORANGE     = "#e07b00"
GREEN      = "#155724"
GRAY       = "#aaaaaa"
WHITE      = "#ffffff"

fig, ax = plt.subplots(figsize=(12, 10))
ax.set_xlim(0, 12)
ax.set_ylim(0, 10)
ax.axis("off")

# ── Lifeline positions ──────────────────────────────────────────────────────────
ATM_X    = 2.5
SERVER_X = 9.5
TOP_Y    = 9.4
BOT_Y    = 0.4

# Headers
for x, lbl, fc in [(ATM_X, "ATM Client", LIGHT_BLUE),
                   (SERVER_X, "Bank Server", "#d4edda")]:
    rect = mpatches.FancyBboxPatch((x - 1.0, TOP_Y - 0.55), 2.0, 0.55,
                                   boxstyle="round,pad=0.05",
                                   facecolor=fc, edgecolor=DARK_BLUE, linewidth=1.5)
    ax.add_patch(rect)
    ax.text(x, TOP_Y - 0.28, lbl, ha="center", va="center",
            fontsize=11, fontweight="bold", color=DARK_BLUE)

# Lifelines
for x in [ATM_X, SERVER_X]:
    ax.plot([x, x], [BOT_Y, TOP_Y - 0.55], color=GRAY,
            linewidth=1.2, linestyle="dashed", zorder=1)

# ── Message steps ───────────────────────────────────────────────────────────────
steps = [
    # (y, direction, label_above, label_below, color)
    (8.2, "right",
     "Step 1: Client Hello",
     r"$\{$ username, $N_C$ $\}$ (plaintext)",
     MID_BLUE),
    (6.7, "left",
     "Step 2: Server Challenge",
     r"$E(K_{\mathrm{shared}},\; N_S \;\|\; N_C)$",
     ORANGE),
    (5.2, "right",
     "Step 3: Client Response",
     r"$E(K_{\mathrm{shared}},\; N_S \;\|\; N_C \;\|\; \mathrm{pwdHash})$",
     MID_BLUE),
    (3.7, "left",
     "Step 4: Master Secret Delivery",
     r"$E(K_{\mathrm{shared}},\; N_C \;\|\; \mathrm{MasterSecret})$",
     GREEN),
]

for (y, direction, above, below, color) in steps:
    if direction == "right":
        x1, x2 = ATM_X, SERVER_X
    else:
        x1, x2 = SERVER_X, ATM_X
    ax.annotate("", xy=(x2, y), xytext=(x1, y),
                arrowprops=dict(arrowstyle="-|>", color=color, lw=2.0), zorder=3)
    mx = (x1 + x2) / 2
    ax.text(mx, y + 0.22, above, ha="center", va="bottom",
            fontsize=9, fontweight="bold", color=color)
    ax.text(mx, y - 0.25, below, ha="center", va="top",
            fontsize=9, color="#333333",
            bbox=dict(boxstyle="round,pad=0.2", facecolor="white",
                      edgecolor=color, linewidth=0.8, alpha=0.9))

# ── Notes on the side ──────────────────────────────────────────────────────────
notes = [
    (8.2, ATM_X - 1.15, "Generate $N_C$", "left"),
    (8.2, SERVER_X + 1.1, "Lookup account", "right"),
    (6.7, SERVER_X + 1.1, "Generate $N_S$", "right"),
    (5.2, ATM_X - 1.15, "Verify $N_C$ echo\n→ Server auth ✓", "left"),
    (3.7, SERVER_X + 1.1, "Verify $N_S$, $N_C$\nCheck pwdHash\n→ Client auth ✓\nGenerate MS", "right"),
    (3.7, ATM_X - 1.15, "Verify $N_C$ echo\nExtract MS", "left"),
]

for (y, x, note, align) in notes:
    ha = "right" if align == "left" else "left"
    ax.text(x, y, note, ha=ha, va="center", fontsize=7.5,
            color="#555555", style="italic",
            bbox=dict(boxstyle="round,pad=0.15", facecolor="#fffbe6",
                      edgecolor="#cccc00", linewidth=0.6, alpha=0.85))

# ── Session result box ──────────────────────────────────────────────────────────
result_y = 1.6
ax.text(6.0, result_y + 0.5,
        r"Both parties now share:   "
        r"$K_{\mathrm{enc}} = \mathrm{KDF}(MS,\,\mathtt{enc})$,   "
        r"$K_{\mathrm{mac}} = \mathrm{KDF}(MS,\,\mathtt{mac})$",
        ha="center", va="center", fontsize=9, color=GREEN,
        bbox=dict(boxstyle="round,pad=0.35", facecolor="#d4edda",
                  edgecolor=GREEN, linewidth=1.2))

ax.set_title("Authenticated Key Distribution Protocol",
             fontsize=13, fontweight="bold", color=DARK_BLUE, pad=10)

fig.tight_layout()
fig.savefig(OUT, dpi=200, bbox_inches="tight")
print(f"Saved {OUT}")
