import sys
sys.path.insert(0, r"C:\Users\l\.dsh\skills\ppt-master\scripts")
from svg_to_pptx.drawingml.utils import parse_font_family
stacks = ["方正大标宋_GBK", "Didot, 方正大标宋_GBK", "方正大标宋_GBK, DIN Next LT Pro",
          "HarmonyOS Sans SC", "DIN Next LT Pro, HarmonyOS Sans SC", "HarmonyOS Sans SC, DIN Next LT Pro",
          "DINPro-Black", "DINPro-Black, HarmonyOS Sans SC", "Noto Serif SC", "Noto Sans SC"]
for st in stacks:
    print(repr(st), "->", parse_font_family(st, "zh-CN"))
