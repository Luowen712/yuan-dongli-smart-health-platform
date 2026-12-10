
import os, json, math
from PIL import Image, ImageDraw, ImageFont

FR = r"C:\Users\l\Desktop\元动力智能健康平台\deck-workspace\yuanpower-motion_20261022\_study\frames"
SH = r"C:\Users\l\Desktop\元动力智能健康平台\deck-workspace\yuanpower-motion_20261022\_study\sheets"
os.makedirs(SH, exist_ok=True)

def font(sz):
    for p in [r"C:\Windows\Fonts\msyh.ttc", r"C:\Windows\Fonts\msyhbd.ttc", r"C:\Windows\Fonts\simhei.ttf"]:
        if os.path.exists(p):
            try: return ImageFont.truetype(p, sz)
            except: pass
    return ImageFont.load_default()

TW, TH = 320, 180
COLS = 4
PAD = 8
LABEL_H = 26

decks = sorted([d for d in os.listdir(FR) if os.path.isdir(os.path.join(FR, d))])
summary = []
for d in decks:
    pngs = sorted([f for f in os.listdir(os.path.join(FR, d)) if f.endswith(".png")])
    if not pngs: continue
    rows = math.ceil(len(pngs)/COLS)
    W = COLS*TW + (COLS+1)*PAD
    H = LABEL_H + rows*TH + (rows+1)*PAD
    sheet = Image.new("RGB", (W,H), (18,20,26))
    dr = ImageDraw.Draw(sheet)
    dr.text((PAD, 5), f"{d}  ({len(pngs)}p)", font=font(16), fill=(230,235,245))
    for i,p in enumerate(pngs):
        r,c = divmod(i, COLS)
        x = PAD + c*(TW+PAD); y = LABEL_H + PAD + r*(TH+PAD)
        try:
            im = Image.open(os.path.join(FR,d,p)).convert("RGB").resize((TW,TH), Image.LANCZOS)
            sheet.paste(im,(x,y))
        except Exception as e:
            dr.rectangle([x,y,x+TW,y+TH], fill=(60,20,20))
            dr.text((x+6,y+6), "ERR", font=font(14), fill=(255,120,120))
        dr.text((x+4, y+TH-18), p.replace(".png",""), font=font(12), fill=(255,230,120))
    out = os.path.join(SH, d.replace(".pptx","") + ".png")
    sheet.save(out)
    summary.append((d, len(pngs), sheet.size))

# group composites of 3 decks
GROUP=3
groups=[]
for i in range(0, len(summary), GROUP):
    chunk = summary[i:i+GROUP]
    ims = [Image.open(os.path.join(SH, s[0].replace(".pptx","")+".png")) for s in chunk]
    W = max(im.width for im in ims)
    H = sum(im.height+6 for im in ims)
    comp = Image.new("RGB",(W,H),(8,8,12))
    y=0
    for im in ims:
        comp.paste(im,(0,y)); y += im.height+6
    co = os.path.join(SH, "_comp_%02d.png" % (i//GROUP+1))
    comp.save(co)
    groups.append(co)

print(json.dumps({"decks": len(summary), "comps": len(groups), "list": [os.path.basename(g) for g in groups], "detail": summary}, ensure_ascii=False)[:4000])
