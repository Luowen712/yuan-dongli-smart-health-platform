# -*- coding: utf-8 -*-
import os, sys, json, re, zipfile
sys.stdout.reconfigure(encoding="utf-8")
ROOT = r"E:\yunxi\🔥屎盆子镶金边ppt合集60套"
OUT = r"C:\Users\l\Desktop\元动力智能健康平台\_work\scan_corpus.json"
os.makedirs(os.path.dirname(OUT), exist_ok=True)

def collect():
    rows = []
    for dp, dn, fns in os.walk(ROOT):
        for fn in fns:
            if fn.lower().endswith((".pptx", ".ppt")) and not fn.startswith("~$"):
                rows.append(os.path.join(dp, fn))
    return sorted(rows)

def analyze(path):
    info = {"path": path, "ok": False}
    try:
        z = zipfile.ZipFile(path)
    except Exception as e:
        info["err"] = repr(e)[:200]
        return info
    names = z.namelist()
    slides = sorted([n for n in names if re.match(r"ppt/slides/slide\d+\.xml$", n)],
                    key=lambda s: int(re.findall(r"\d+", s)[-1]))
    info["slides"] = len(slides)
    try:
        pres = z.read("ppt/presentation.xml").decode("utf-8", "ignore")
        m = re.search(r'sldSz cx="(\d+)" cy="(\d+)"', pres)
        if m:
            cx, cy = int(m.group(1)), int(m.group(2))
            info["canvas_px"] = [round(cx/9525), round(cy/9525)]
    except Exception:
        pass
    per = []
    for s in slides:
        xml = z.read(s).decode("utf-8", "ignore")
        d = {"n": int(re.findall(r"\d+", s)[-1])}
        tr = re.search(r'<p:transition.*?</p:transition>', xml, re.S)
        if tr:
            t = tr.group(0)
            d["tr_kind"] = re.findall(r'<(p:\w+|p14:\w+|p159:\w+)', t)[:4]
            mm = re.search(r'p14:dur="(\d+)"', t)
            d["tr_dur_ms"] = int(mm.group(1)) if mm else None
            d["morph"] = ("p159:morph" in t)
        else:
            d["tr_kind"] = []
            d["tr_dur_ms"] = None
            d["morph"] = False
        d["timing"] = ("<p:timing>" in xml)
        d["anim_count"] = len(re.findall(r"<p:anim", xml))
        d["anim_effect"] = len(re.findall(r"<p:animEffect", xml))
        d["anim_motion"] = len(re.findall(r"<p:animMotion", xml))
        d["anim_rot"] = len(re.findall(r"<p:animRot", xml))
        d["anim_scale"] = len(re.findall(r"<p:animScale", xml))
        d["pics"] = len(re.findall(r"<p:pic[ >]", xml))
        d["sp"] = len(re.findall(r"<p:sp[ >]", xml))
        d["grpSp"] = len(re.findall(r"<p:grpSp[ >]", xml))
        d["custGeom"] = len(re.findall(r'<a:custGeom', xml))
        d["prst"] = re.findall(r'<a:prstGeom prst="(\w+)"', xml)
        d["txBody"] = len(re.findall(r"<p:txBody", xml))
        d["names"] = re.findall(r'<p:cNvPr id="\d+" name="([^"]*)"', xml)[:400]
        txts = re.findall(r"<a:t>(.*?)</a:t>", xml, re.S)
        d["text_len"] = sum(len(t) for t in txts)
        d["text_head"] = (" | ".join(txts))[:220]
        per.append(d)
    info["per"] = per
    info["morph_pages"] = sum(1 for p in per if p["morph"])
    info["anim_pages"] = sum(1 for p in per if p["anim_count"])
    info["total_anim"] = sum(p["anim_count"] for p in per)
    info["total_pics"] = sum(p["pics"] for p in per)
    info["total_custGeom"] = sum(p["custGeom"] for p in per)
    info["total_text"] = sum(p["text_len"] for p in per)
    info["media"] = len([n for n in names if n.startswith("ppt/media/")])
    info["ok"] = True
    return info

rows = collect()
out = [analyze(p) for p in rows]
with open(OUT, "w", encoding="utf-8") as f:
    json.dump(out, f, ensure_ascii=False, indent=1)
print("wrote", OUT, len(out))
print("\n%-50s %3s %-10s %5s %5s %5s %5s %5s %5s" % ("deck", "pg", "canvas", "mrph", "anim", "pics", "cust", "media", "txt"))
for i in out:
    key = os.path.basename(i["path"])[:48]
    if not i["ok"]:
        print("%-50s ERR %s" % (key, i.get("err"))); continue
    print("%-50s %3d %-10s %5d %5d %5d %5d %5d %5d" % (
        key, i["slides"], "x".join(map(str, i.get("canvas_px", ["?"]))),
        i["morph_pages"], i["total_anim"], i["total_pics"], i["total_custGeom"], i["media"], i["total_text"]))
