"""
generate_all.py
Master runner — generates all diagram PDFs into ../figures/
Run from the diagrams/ directory:
    python generate_all.py
"""

import importlib
import sys
import os

SCRIPTS = [
    "arch_diagram",
    "akd_protocol",
    "kdf_diagram",
    "transaction_protocol",
]

os.chdir(os.path.dirname(os.path.abspath(__file__)))
os.makedirs("../figures", exist_ok=True)

errors = []
for name in SCRIPTS:
    print(f"\n-- Generating {name} --")
    try:
        mod = importlib.import_module(name)
    except Exception as exc:
        print(f"  ERROR: {exc}", file=sys.stderr)
        errors.append(name)

if errors:
    print(f"\nFailed: {errors}", file=sys.stderr)
    sys.exit(1)
else:
    print("\nAll diagrams generated successfully.")
