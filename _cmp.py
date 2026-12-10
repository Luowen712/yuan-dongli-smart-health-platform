# -*- coding: utf-8 -*-
import docx, json, hashlib
base = "E:\\微信\\xwechat_files\\wxid_g1jgoou7kdvj22_6a30\\temp\\RWTemp\\2026-10\\ba1859ce953ecfde1cecb904e33b4656\\"
files = ["项目中期检查报告_技术部分_1.3-1.4(1).docx", "项目中期检查报告_技术部分_1.3-1.4.docx"]
res = {}
for f in files:
    d = docx.Document(base + f)
    paras = [(p.style.name, p.text) for p in d.paragraphs]
    res[f] = {"paras": len(paras), "shapes": len(d.inline_shapes), "text": paras}
open("_cmp.json","w",encoding="utf-8").write(json.dumps(res, ensure_ascii=False, indent=1))
# quick diff
a = res[files[0]]["text"]; b = res[files[1]]["text"]
same = a == b
out = ["identical_text=%s" % same, "paras A=%d B=%d" % (len(a), len(b)), "shapes A=%d B=%d" % (res[files[0]]["shapes"], res[files[1]]["shapes"])]
if not same:
    import difflib
    al = [t for _,t in a]; bl = [t for _,t in b]
    for line in list(difflib.unified_diff(al, bl, lineterm="", n=1))[:120]:
        out.append(line[:200])
open("_cmp.txt","w",encoding="utf-8").write("\n".join(out))
