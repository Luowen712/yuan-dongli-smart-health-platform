# -*- coding: utf-8 -*-
import json, re
j = json.load(open("_cmp2.json", encoding="utf-8"))
def facts(b):
    t = "\n".join(b)
    nums = set(re.findall(r"[0-9]+(?:\.[0-9]+)?(?:dp|cm|km|%|秒|毫秒|度|分|份|项|单|天|个|行|款|条|页|张|次|岁|元|￥)?", t))
    quotes = set(re.findall(r"[“「]([^”」]{2,20})[”」]", t))
    lat = set(re.findall(r"[A-Za-z_][A-Za-z0-9_.]{2,}", t))
    return nums, quotes, lat
a, b = facts(j["A"]["bodies"]), facts(j["B"]["bodies"])
out = []
for name, i in (("nums",0),("quotes",1),("latin",2)):
    onlyA = sorted(a[i]-b[i]); onlyB = sorted(b[i]-a[i])
    out.append("== %s: onlyA=%s" % (name, onlyA[:20]))
    out.append("   onlyB=%s" % (onlyB[:20],))
open("_cmp4.txt","w",encoding="utf-8").write("\n".join(out))
