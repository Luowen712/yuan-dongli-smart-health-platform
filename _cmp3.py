# -*- coding: utf-8 -*-
import json, re, collections, statistics
j = json.load(open("_cmp2.json", encoding="utf-8"))
out = []
SCREEN = ["登录页","注册页","报告页","确认页","首页","门店","时段","康复师","工作台","监测","预约页","评估","经营页","康复师中心","疼痛记录","关节活动度","康复打卡","在线咨询","康复商城","健康社区","康复进展","个人中心","商城","订单"]
for tag in ("A","B"):
    b = j[tag]["bodies"]
    text = "\n".join(b)
    # paragraphs opening with screen-name + verb
    scr = sum(1 for x in b if any(x.startswith(k) for k in SCREEN))
    # semicolon chains: sentences with >=2 semicolons
    sents = [x for x in re.split(r"(?<=[。！？])", text) if x.strip()]
    semi2 = sum(1 for x in sents if x.count("；") >= 2)
    # consecutive spatial markers in one paragraph (>=3) 
    SP = ["顶部","往下","下面","底部","末尾","最上方","再往下","后面是","接下来是","最前面","上方","下方"]
    seg3 = sum(1 for x in b if sum(x.count(k) for k in SP) >= 3)
    # 4-gram repetition across text
    g = collections.Counter()
    for n in range(len(text)-4):
        w = text[n:n+4]
        if re.fullmatch(r"[\u4e00-\u9fa5]{4}", w): g[w]+=1
    rep = [(k,v) for k,v in g.most_common(12)]
    out.append(tag + " screen-opener=%d/%d semi>=2=%d seg3=%d" % (scr, len(b), semi2, seg3))
    out.append("   top4gram: " + ", ".join("%s(%d)"%(k,v) for k,v in rep[:8]))
open("_cmp3.txt","w",encoding="utf-8").write("\n".join(out))
