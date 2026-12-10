# -*- coding: utf-8 -*-
import json, os, shutil
from docx import Document
from docx.shared import Cm, Pt
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml.ns import qn
from PIL import Image

ROOT = r"C:\Users\l\Desktop\元动力智能健康平台"
TPL  = r"C:\Users\l\Desktop\项目中期检查报告_技术部分.docx"
OUT  = r"C:\Users\l\Desktop\项目中期检查报告_技术部分_1.3-1.4.docx"
SHOT = os.path.join(ROOT, "docx_shots")

shutil.copyfile(TPL, OUT)
doc = Document(OUT)
paras = doc.paragraphs
start = next(i for i,p in enumerate(paras) if p.text.strip().startswith("1.3 初步"))
end   = next(i for i,p in enumerate(paras) if p.text.strip().startswith("2 下一步"))
anchor = paras[end]._p
for p in paras[start:end]:
    p._p.getparent().remove(p._p)

def cn_font(run, name, size, bold):
    run.font.name = name; run.font.size = Pt(size); run.font.bold = bold
    rPr = run._element.get_or_add_rPr()
    rf = rPr.find(qn("w:rFonts"))
    if rf is None:
        rf = rPr.makeelement(qn("w:rFonts"), {}); rPr.append(rf)
    for a in ("w:eastAsia","w:ascii","w:hAnsi","w:cs"):
        rf.set(qn(a), name)

def add_para(text=None, kind="body"):
    p = doc.add_paragraph(); anchor.addprevious(p._p)
    if kind == "h2":
        p.style = doc.styles["Heading 2"]
        p.paragraph_format.first_line_indent = Pt(24)
        p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        r = p.add_run(text); cn_font(r, "黑体", 12, True)
        return p
    if kind == "fig":
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.first_line_indent = Pt(0)
        p.paragraph_format.space_before = Pt(6); p.paragraph_format.space_after = Pt(3)
        return p
    if kind == "cap":
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.first_line_indent = Pt(0)
        p.paragraph_format.space_after = Pt(10)
        r = p.add_run(text); cn_font(r, "宋体", 12, False)
        return p
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT if kind == "sub" else WD_ALIGN_PARAGRAPH.JUSTIFY
    p.paragraph_format.first_line_indent = Pt(24)
    if kind == "sub":
        p.paragraph_format.keep_with_next = True
    r = p.add_run(text); cn_font(r, "宋体", 12, False)
    return p

def add_fig(imgs, cap):
    p = add_para(kind="fig")
    # 同组图片等高于目标高度，总宽不超过正文宽 15.9cm
    target_h = {1: 10.5, 2: 11.0, 3: 8.8}[len(imgs)]
    sizes = []
    for n in imgs:
        with Image.open(os.path.join(SHOT, "image%d.png" % n)) as im:
            w, h = im.size
        sizes.append((n, w, h))
    widths = [target_h * w / h for n, w, h in sizes]
    total = sum(widths) + 0.25 * (len(imgs) - 1)
    if total > 15.4:
        k = (15.4 - 0.25*(len(imgs)-1)) / sum(widths)
        widths = [x * k for x in widths]
    for k, (n, w, h) in enumerate(sizes):
        if k:
            sp = p.add_run(" "); cn_font(sp, "宋体", 12, False)
        p.add_run().add_picture(os.path.join(SHOT, "image%d.png" % n), width=Cm(widths[k]))
    add_para(cap, kind="cap")

items = json.load(open(os.path.join(ROOT, "_content.json"), encoding="utf-8"))
for it in items:
    t = it["type"]
    if t == "fig":
        add_fig(it["imgs"], it["cap"])
    else:
        add_para(it["text"], kind=t)
doc.save(OUT)

d2 = Document(OUT)
print("inline shapes:", len(d2.inline_shapes))
for s in list(d2.inline_shapes)[:6]:
    print("  size cm: %.2f x %.2f" % (s.width.cm, s.height.cm))
print("paras:", len(d2.paragraphs))