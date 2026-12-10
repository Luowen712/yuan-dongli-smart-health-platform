# -*- coding: utf-8 -*-
import os, sys, io
sys.stdout.reconfigure(encoding="utf-8")
ROOT = r"E:\yunxi\🔥屎盆子镶金边ppt合集60套"
rows = []
for dirpath, dirnames, filenames in os.walk(ROOT):
    for fn in filenames:
        if fn.lower().endswith((".pptx", ".ppt")) and not fn.startswith("~$"):
            rows.append(os.path.join(dirpath, fn))
print("TOTAL", len(rows))
for p in sorted(rows):
    print(p)
