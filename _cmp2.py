# -*- coding: utf-8 -*-
import docx, re, json, statistics, collections
base = "E:\\微信\\xwechat_files\\wxid_g1jgoou7kdvj22_6a30\\temp\\RWTemp\\2026-10\\ba1859ce953ecfde1cecb904e33b4656\\"
files = [("A","项目中期检查报告_技术部分_1.3-1.4(1).docx"), ("B","项目中期检查报告_技术部分_1.3-1.4.docx")]
MARK = ["综上所述","值得注意的是","由此可见","总之","首先","其次","此外","旨在","赋能","闭环","生态","沉淀","复盘","打造","助力","全方位","显著","无缝","智能化","深度融合","有机结合","不断","进一步","落地","场景化","痛点","打通","一方面","另一方面","总而言之","总体而言","不难发现","显而易见","毋庸置疑","至关重要","极大","充分","有效地","从而","进而","使得"]
SPATIAL = ["顶部","往下","下面","底部","末尾","最上方","再往下","后面是","接下来是","最前面","上面","下方","中间"]
OPEN = ["先","再","然后","接着","最后"]
res = {}
for tag, f in files:
    d0 = docx.Document(base+f)
    paras = [(p.style.name, p.text.strip()) for p in d0.paragraphs]
    # body: Normal paragraphs that are not captions and length>30, within 1.3-1.4
    bodies = []
    started = False
    for st,t in paras:
        if t.startswith("1.3"): started = True; continue
        if t.startswith("2 下一步"): started = False
        if not started: continue
        if st.startswith("Heading"): continue
        if re.match(r"^图\s*\d+", t): continue
        if len(t) < 40: continue
        bodies.append(t)
    text = "\n".join(bodies)
    # sentences
    sents = [x.strip() for x in re.split(r"(?<=[。！？])", text) if x.strip()]
    L = [len(x) for x in sents]
    hits = {m: text.count(m) for m in MARK if text.count(m)}
    sp = []
    for b in bodies:
        n = sum(b.count(k) for k in SPATIAL)
        if n >= 2: sp.append((n, b[:16]))
    openers = [b[:8] for b in bodies]
    dup = [k for k,v in collections.Counter(openers).items() if v >= 3]
    # noun-initial heuristic: starts with a short noun-ish phrase then verb -> hard; skip
    chain = sum(text.count(k) for k in OPEN)
    colon = text.count("：")
    semis = text.count("；")
    de = text.count("的")
    res[tag] = dict(paras=len(bodies), chars=len(re.sub(r"\s","",text)),
        sents=len(sents), mean=round(statistics.mean(L),1), sd=round(statistics.pstdev(L),1),
        cv=round(statistics.pstdev(L)/statistics.mean(L),3), mx=max(L),
        over100=sum(1 for x in L if x>=100), over80=sum(1 for x in L if x>=80),
        markers=hits, spatial=len(sp), spatial_detail=sp, dup_open=dup,
        seq=chain, colon=colon, semi=semis, de_per_100=round(de/len(re.sub(r"\s","",text))*100,2),
        para_len=[min(len(b) for b in bodies), max(len(b) for b in bodies)])
    res[tag]["bodies"] = bodies
open("_cmp2.json","w",encoding="utf-8").write(json.dumps(res, ensure_ascii=False, indent=1))
summ = []
for tag in ("A","B"):
    r = dict(res[tag]); r.pop("bodies")
    summ.append(tag + ": " + json.dumps(r, ensure_ascii=False))
open("_cmp2.txt","w",encoding="utf-8").write("\n".join(summ))
