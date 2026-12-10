# -*- coding: utf-8 -*-
import os, sys, json, re, zipfile
sys.stdout.reconfigure(encoding="utf-8")
ROOT = r"E:\yunxi\🔥屎盆子镶金边ppt合集60套"
OUT = r"C:\Users\l\Desktop\元动力智能健康平台\_work\motion_digest.json"
os.makedirs(os.path.dirname(OUT), exist_ok=True)

def collect():
    rows=[]
    for dp,dn,fns in os.walk(ROOT):
        for fn in fns:
            if fn.lower().endswith(".pptx") and not fn.startswith("~$"):
                rows.append(os.path.join(dp,fn))
    return sorted(rows)

def xfrm_map(xml):
    out={}
    for m in re.finditer(r'<p:(sp|pic|grpSp)\b.*?</p:\1>', xml, re.S):
        blk=m.group(0)
        nm=re.search(r'<p:cNvPr id="\d+" name="([^"]*)"', blk)
        off=re.search(r'<a:off x="(-?\d+)" y="(-?\d+)"', blk)
        ext=re.search(r'<a:ext cx="(\d+)" cy="(\d+)"', blk)
        rot=re.search(r'\brot="(-?\d+)"', blk)
        if not (nm and off and ext): continue
        name=nm.group(1)
        out[name]={"x":int(off.group(1)),"y":int(off.group(2)),"cx":int(ext.group(1)),"cy":int(ext.group(2)),
                   "rot":int(rot.group(1)) if rot else 0, "k":m.group(1)}
    return out

def anim_detail(xml):
    """list of effects with target shape id and effect name"""
    eff=[]
    for m in re.finditer(r'<p:(animEffect|animMotion|animRot|animScale|anim|set)\b([^>]*)>', xml):
        tag=m.group(1); attrs=m.group(2)
        d={"t":tag}
        for k in ("transition","filter","dur","path","from","to","by"):
            mm=re.search(k+r'="([^"]*)"',attrs)
            if mm: d[k]=mm.group(1)[:60]
        eff.append(d)
    # target binding: <p:spTgt spid="N"/> preceding each effect
    pairs=re.findall(r'<p:spTgt spid="(\d+)"', xml)
    return {"effects":eff[:80], "targets":pairs[:80],
            "presetID":sorted(set(re.findall(r'presetID="(\d+)"',xml))),
            "presetSubtype":sorted(set(re.findall(r'presetSubtype="(\d+)"',xml))),
            "presetClass":sorted(set(re.findall(r'presetClass="(\w+)"',xml))),
            "durs":sorted(set(re.findall(r'\bdur="(\d+)"',xml))),
            "grpIds":re.findall(r'<p:cTn id="(\d+)"[^>]*nodeType="withEffect"',xml)[:5]}

rows=collect()
data=[]
for p in rows:
    try: z=zipfile.ZipFile(p)
    except Exception as e:
        data.append({"file":os.path.basename(p),"err":repr(e)[:120]}); continue
    names=z.namelist()
    slides=sorted([n for n in names if re.match(r"ppt/slides/slide\d+\.xml$",n)],
                  key=lambda s:int(re.findall(r"\d+",s)[-1]))
    deck={"file":os.path.basename(p),"dir":os.path.basename(os.path.dirname(p)),"pages":[]}
    tr_m=re.search(r'sldSz cx="(\d+)" cy="(\d+)"', z.read("ppt/presentation.xml").decode("utf-8","ignore"))
    deck["canvas"]=[round(int(tr_m.group(1))/9525), round(int(tr_m.group(2))/9525)] if tr_m else None
    prev=None
    for s in slides:
        xml=z.read(s).decode("utf-8","ignore")
        n=int(re.findall(r"\d+",s)[-1])
        tr=re.search(r'<p:transition(.*?)</p:transition>',xml,re.S)
        pg={"n":n}
        if tr:
            t=tr.group(0)
            pg["tr"]={"kind":re.findall(r'<(p:\w+|p14:\w+|p159:\w+)',t)[:3],
                      "dur":(int(re.search(r'p14:dur="(\d+)"',t).group(1)) if re.search(r'p14:dur="(\d+)"',t) else None),
                      "advTm":(int(re.search(r'advTm="(\d+)"',t).group(1)) if re.search(r'advTm="(\d+)"',t) else None),
                      "morph":("p159:morph" in t)}
        else: pg["tr"]=None
        pg["anim"]=anim_detail(xml) if "<p:timing>" in xml else None
        xm=xfrm_map(xml)
        pg["objs"]={k:v for k,v in xm.items()}
        if prev:
            deltas={}
            for k,v in xm.items():
                if k in prev:
                    o=prev[k]
                    d={}
                    for key in ("x","y","cx","cy","rot"):
                        if v[key]!=o[key]: d[key]=v[key]-o[key]
                    if d: deltas[k]=d
            pg["delta"]=deltas
        prev=xm
        deck["pages"].append(pg)
    data.append(deck)

with open(OUT,"w",encoding="utf-8") as f: json.dump(data,f,ensure_ascii=False)
print("MOTION_DIGEST",OUT,len(data))
for d in data:
    if "err" in d: print("ERR",d["file"],d["err"]); continue
    nm=sum(1 for p in d["pages"] if p["tr"] and p["tr"]["morph"])
    na=sum(1 for p in d["pages"] if p["anim"])
    print("%-58s pg=%-3d morph=%-3d anim=%-3d" % (d["file"][:58], len(d["pages"]), nm, na))
