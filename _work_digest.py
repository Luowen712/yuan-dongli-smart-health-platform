# -*- coding: utf-8 -*-
import os, sys, json, re, zipfile
sys.stdout.reconfigure(encoding="utf-8")
ROOT = r"E:\yunxi\🔥屎盆子镶金边ppt合集60套"
OUT = r"C:\Users\l\Desktop\元动力智能健康平台\_work\digest_corpus.json"
os.makedirs(os.path.dirname(OUT), exist_ok=True)
NS = {"a":"http://schemas.openxmlformats.org/drawingml/2006/main",
      "p":"http://schemas.openxmlformats.org/presentationml/2006/main",
      "p14":"http://schemas.microsoft.com/office/powerpoint/2010/main",
      "p159":"http://schemas.microsoft.com/office/powerpoint/2015/09/main"}

def collect():
    rows=[]
    for dp,dn,fns in os.walk(ROOT):
        for fn in fns:
            if fn.lower().endswith(".pptx") and not fn.startswith("~$"):
                rows.append(os.path.join(dp,fn))
    return sorted(rows)

def xfrm_blocks(xml):
    # capture sp/pic/grpSp with name + xfrm
    out=[]
    for m in re.finditer(r'<p:(sp|pic|grpSp|graphicFrame)\b.*?</p:\1>', xml, re.S):
        blk=m.group(0)
        nm=re.search(r'<p:cNvPr id="\d+" name="([^"]*)"', blk)
        off=re.search(r'<a:off x="(-?\d+)" y="(-?\d+)"', blk)
        ext=re.search(r'<a:ext cx="(\d+)" cy="(\d+)"', blk)
        rot=re.search(r'rot="(-?\d+)"', blk)
        kind=m.group(1)
        d={"k":kind,"name":(nm.group(1) if nm else "")[:40]}
        if off and ext:
            d["x"]=int(off.group(1)); d["y"]=int(off.group(2))
            d["cx"]=int(ext.group(1)); d["cy"]=int(ext.group(2))
        if rot: d["rot"]=int(rot.group(1))
        geom=re.search(r'<a:(prstGeom prst="(\w+)"|custGeom)', blk)
        if geom: d["g"]= geom.group(2) if geom.group(2) else "cust"
        if "<a:t>" in blk:
            d["t"]=" ".join(re.findall(r"<a:t>(.*?)</a:t>", blk, re.S))[:70]
        out.append(d)
    return out

def timing_detail(xml):
    # effect names + durations
    eff = re.findall(r'<p:animEffect[^>]*transition="([^"]*)"', xml)
    filt = re.findall(r'<p:animEffect[^>]*filter="([^"]*)"', xml)
    paths = re.findall(r'<p:animMotion[^>]*path="([^"]{0,80})"', xml)
    durs = re.findall(r'<p:(?:animEffect|animMotion|animRot|animScale|anim)\b[^>]*dur="(\d+)"', xml)
    presetids = re.findall(r'presetID="(\d+)"', xml)
    presetcls = re.findall(r'presetClass="(\w+)"', xml)
    node = re.findall(r'<p:cTn [^>]*nodeType="(\w+)"', xml)
    return {"animEffect":eff[:20],"filters":filt[:20],"paths":paths[:12],
            "durs":durs[:30],"presetID":sorted(set(presetids)),
            "presetClass":sorted(set(presetcls)),"nodeTypes":sorted(set(node))}

def analyze(path):
    info={"path":path,"file":os.path.basename(path),"dir":os.path.basename(os.path.dirname(path))}
    try: z=zipfile.ZipFile(path)
    except Exception as e: info["err"]=repr(e)[:200]; return info
    names=z.namelist()
    slides=sorted([n for n in names if re.match(r"ppt/slides/slide\d+\.xml$",n)],
                  key=lambda s:int(re.findall(r"\d+",s)[-1]))
    try:
        pres=z.read("ppt/presentation.xml").decode("utf-8","ignore")
        m=re.search(r'sldSz cx="(\d+)" cy="(\d+)"',pres)
        if m: info["canvas"]=[round(int(m.group(1))/9525),round(int(m.group(2))/9525)]
    except Exception: pass
    info["slide_count"]=len(slides)
    pages=[]
    for s in slides:
        xml=z.read(s).decode("utf-8","ignore")
        pg={"n":int(re.findall(r"\d+",s)[-1])}
        tr=re.search(r'<p:transition.*?</p:transition>',xml,re.S)
        pg["transition"]= (tr.group(0)[:300] if tr else None)
        pg["timing"]= timing_detail(xml) if "<p:timing>" in xml else None
        pg["objects"]= xfrm_blocks(xml)
        pages.append(pg)
    info["pages"]=pages
    # deck-level: objects whose name repeats across >=3 pages => morph candidates
    from collections import Counter
    c=Counter()
    for p in pages:
        for o in p["objects"]: c[o["name"]]+=1
    info["recurring"]=[{"name":k,"pages":v} for k,v in c.most_common(25) if v>=3]
    # theme fonts
    try:
        th=[n for n in names if n.startswith("ppt/theme/theme")]
        if th:
            t=z.read(sorted(th)[0]).decode("utf-8","ignore")
            mj=re.search(r'<a:majorFont><a:latin typeface="([^"]*)"',t)
            ea=re.search(r'<a:majorFont>.*?<a:ea typeface="([^"]*)"',t,re.S)
            mi=re.search(r'<a:minorFont><a:latin typeface="([^"]*)"',t)
            info["theme"]={"major":mj.group(1) if mj else "", "ea":ea.group(1) if ea else "", "minor":mi.group(1) if mi else ""}
    except Exception: pass
    info["media"]=[n.split("/")[-1] for n in names if n.startswith("ppt/media/")][:60]
    return info

rows=collect()
data=[analyze(p) for p in rows]
with open(OUT,"w",encoding="utf-8") as f: json.dump(data,f,ensure_ascii=False)
print("DIGEST", OUT, "decks:",len(data))
for d in data:
    trs=set()
    for p in d.get("pages",[]):
        t=p.get("transition")
        if t: trs.add(re.sub(r'p14:dur="\d+"','',re.sub(r'<[^>]*p:bg[^>]*/>','',t))[:90])
    print("\n### %s | %s | pages=%d canvas=%s" % (d["file"][:56], d.get("theme"), d.get("slide_count",0), d.get("canvas")))
    print("   recurring:", ", ".join("%s x%d"%(r["name"],r["pages"]) for r in d.get("recurring",[])[:8]))
    print("   transitions:", list(trs)[:4])
