"""
transaction_protocol.py
Generates the secure transaction protocol sequence diagram (deposit / withdraw / balance).
Output: ../figures/transaction_protocol.pdf
"""

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import matplotlib.patches as mpatches

OUT = "../figures/transaction_protocol.pdf"

DARK_BLUE  = "#003580"
MID_BLUE   = "#1a6fb5"
LIGHT_BLUE = "#d6e8fb"
GREEN      = "#155724"
LIGHT_GREEN= "#d4edda"
ORANGE     = "#e07b00"
GRAY       = "#aaaaaa"
PURPLE     = "#6a1b9a"
LIGHT_PURP = "#f3e5f5"

fig, ax = plt.subplots(figsize=(13, 10))
ax.set_xlim(0, 13)
ax.set_ylim(0, 10)
ax.axis("off")

ATM_X    = 2.2
SERVER_X = 10.8
TOP_Y    = 9.5
BOT_Y    = 0.4

# Lifeline headers
for x, lbl, fc in [(ATM_X,    "ATM Client",  LIGHT_BLUE),
                   (SERVER_X, "Bank Server", LIGHT_GREEN)]:
    rect = mpatches.FancyBboxPatch((x - 1.0, TOP_Y - 0.6), 2.0, 0.6,
                                   boxstyle="round,pad=0.05",
                                   facecolor=fc, edgecolor=DARK_BLUE, linewidth=1.5)
    ax.add_patch(rect)
    ax.text(x, TOP_Y - 0.3, lbl, ha="center", va="center",
            fontsize=11, fontweight="bold", color=DARK_BLUE)

# Lifelines
for x in [ATM_X, SERVER_X]:
    ax.plot([x, x], [BOT_Y, TOP_Y - 0.6],
            color=GRAY, linewidth=1.2, linestyle="dashed", zorder=1)

# ── Pre-condition note ─────────────────────────────────────────────────────────
ax.text(6.5, 8.85,
        r"Pre-condition: both parties hold $K_{\mathrm{enc}}$ and $K_{\mathrm{mac}}$ "
        r"derived from Master Secret",
        ha="center", va="center", fontsize=8.5, color=PURPLE,
        bbox=dict(boxstyle="round,pad=0.3", facecolor=LIGHT_PURP,
                  edgecolor=PURPLE, linewidth=0.8))

# ── Message steps ──────────────────────────────────────────────────────────────
def msg_arrow(ax, y, direction, step_label, above, below_parts,
              color=MID_BLUE):
    if direction == "right":
        x1, x2 = ATM_X, SERVER_X
    else:
        x1, x2 = SERVER_X, ATM_X
    ax.annotate("", xy=(x2, y), xytext=(x1, y),
                arrowprops=dict(arrowstyle="-|>", color=color, lw=2.0), zorder=3)
    mx = (x1 + x2) / 2
    ax.text(mx, y + 0.22, f"{step_label}  {above}",
            ha="center", va="bottom",
            fontsize=8.5, fontweight="bold", color=color)
    for i, part in enumerate(below_parts):
        ax.text(mx, y - 0.22 - i * 0.28, part,
                ha="center", va="top", fontsize=8,
                color="#333333",
                bbox=dict(boxstyle="round,pad=0.15", facecolor="white",
                          edgecolor=color, linewidth=0.6, alpha=0.9)
                if i == 0 else {})


# Request
msg_arrow(ax, 7.8, "right",
          "REQUEST →",
          "(deposit / withdraw / balance)",
          [r"$IV \;\|\; C \;\|\; T$",
           r"$C = \mathrm{AES\text{-}CBC}(K_{\mathrm{enc}},\,IV,\;\mathrm{ACTION}\,|\,\mathrm{AMOUNT}\,|\,\mathrm{SEQNO})$",
           r"$T = \mathrm{HMAC\text{-}SHA256}(K_{\mathrm{mac}},\,IV\,\|\,C)$"],
          color=MID_BLUE)

# Server processing note
ax.text(SERVER_X + 0.1, 6.9,
        "1. Verify $T$\n2. Decrypt $C$\n3. Check SEQNO\n4. Execute action\n5. Build response",
        ha="left", va="top", fontsize=7.5, color=GREEN,
        bbox=dict(boxstyle="round,pad=0.2", facecolor=LIGHT_GREEN,
                  edgecolor=GREEN, linewidth=0.8))

# Response
msg_arrow(ax, 5.8, "left",
          "← RESPONSE",
          "",
          [r"$IV' \;\|\; C' \;\|\; T'$",
           r"$C' = \mathrm{AES\text{-}CBC}(K_{\mathrm{enc}},\,IV',\;\mathrm{OK}\,|\,\mathrm{BALANCE}\,|\,\mathrm{SEQNO+1})$",
           r"$T' = \mathrm{HMAC\text{-}SHA256}(K_{\mathrm{mac}},\,IV'\,\|\,C')$"],
          color=GREEN)

# ATM verification note
ax.text(ATM_X - 0.1, 5.0,
        "1. Verify $T'$\n2. Decrypt $C'$\n3. Check SEQNO+1\n4. Display result",
        ha="right", va="top", fontsize=7.5, color=MID_BLUE,
        bbox=dict(boxstyle="round,pad=0.2", facecolor=LIGHT_BLUE,
                  edgecolor=MID_BLUE, linewidth=0.8))

# ── Message format box ─────────────────────────────────────────────────────────
fbox_y = 2.3
ax.add_patch(mpatches.FancyBboxPatch((1.5, fbox_y), 10.0, 1.9,
                                     boxstyle="round,pad=0.1",
                                     facecolor="#fffde7", edgecolor=ORANGE,
                                     linewidth=1.2, zorder=2))
ax.text(6.5, fbox_y + 1.65, "Wire Message Format",
        ha="center", va="center",
        fontsize=9, fontweight="bold", color=ORANGE)

segments = [
    (2.0,  2.8, "IV\n(16 B random)",    LIGHT_BLUE,  DARK_BLUE),
    (4.1,  3.5, r"$C$ = AES-CBC ciphertext",   "#e8eaf6",   MID_BLUE),
    (7.8,  1.8, r"$T$ = HMAC-SHA-256 tag  (32 B)", "#f0fff4", GREEN),
]
x_cur = 2.1
widths = [1.8, 3.5, 2.5]
for (lbl, w, fc, ec) in [
    ("IV  (16 B)", 1.8, LIGHT_BLUE, DARK_BLUE),
    (r"$C$  — AES-CBC ciphertext  (variable)", 4.2, "#e8eaf6", MID_BLUE),
    (r"$T$  — HMAC tag  (32 B)", 2.8, LIGHT_GREEN, GREEN),
]:
    ax.add_patch(mpatches.FancyBboxPatch((x_cur, fbox_y + 0.15), w - 0.1, 1.1,
                                         boxstyle="round,pad=0.05",
                                         facecolor=fc, edgecolor=ec,
                                         linewidth=1.0, zorder=3))
    ax.text(x_cur + (w - 0.1) / 2, fbox_y + 0.7, lbl,
            ha="center", va="center", fontsize=8, color=DARK_BLUE, zorder=4)
    x_cur += w

# ── Audit log note ─────────────────────────────────────────────────────────────
ax.text(6.5, 1.2,
        r"Server appends encrypted audit entry:  "
        r"$\mathrm{AES}(K_{\mathrm{audit}},\;\mathtt{CustomerID\,|\,Action\,|\,Timestamp})$",
        ha="center", va="center", fontsize=8, color=PURPLE,
        bbox=dict(boxstyle="round,pad=0.25", facecolor=LIGHT_PURP,
                  edgecolor=PURPLE, linewidth=0.8))

ax.set_title("Secure Transaction Protocol  (Deposit / Withdrawal / Balance Inquiry)",
             fontsize=12, fontweight="bold", color=DARK_BLUE, pad=10)

fig.tight_layout()
fig.savefig(OUT, dpi=200, bbox_inches="tight")
print(f"Saved {OUT}")
