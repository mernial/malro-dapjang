import sys, math, collections
KEYS = "ㅂㅈㄷㄱㅅㅛㅕㅑㅐㅔㅁㄴㅇㄹㅎㅗㅓㅏㅣㅋㅌㅊㅍㅠㅜㅡ"
B = "_"
ALPHA = KEYS + B
IDX = {c:i for i,c in enumerate(ALPHA)}
CHO = "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ"
JUNG = ["ㅏ","ㅐ","ㅑ","ㅐ","ㅓ","ㅔ","ㅕ","ㅔ","ㅗ","ㅗㅏ","ㅗㅐ","ㅗㅣ","ㅛ","ㅜ","ㅜㅓ","ㅜㅔ","ㅜㅣ","ㅠ","ㅡ","ㅡㅣ","ㅣ"]
JONG = ["","ㄱ","ㄱ","ㄱㅅ","ㄴ","ㄴㅈ","ㄴㅎ","ㄷ","ㄹ","ㄹㄱ","ㄹㅁ","ㄹㅂ","ㄹㅅ","ㄹㅌ","ㄹㅍ","ㄹㅎ","ㅁ","ㅂ","ㅂㅅ","ㅅ","ㅅ","ㅇ","ㅈ","ㅊ","ㅋ","ㅌ","ㅍ","ㅎ"]
BASE = {"ㄲ":"ㄱ","ㄸ":"ㄷ","ㅃ":"ㅂ","ㅆ":"ㅅ","ㅉ":"ㅈ","ㅒ":"ㅐ","ㅖ":"ㅔ"}
def strokes(text):
    out=[]
    for ch in text:
        o=ord(ch)
        if 0xAC00<=o<=0xD7A3:
            s=o-0xAC00; c=CHO[s//588]; out.append(BASE.get(c,c)); out.extend(JUNG[(s%588)//28]); out.extend(JONG[s%28])
        elif ch in IDX and ch!=B: out.append(ch)
        elif ch in BASE: out.append(BASE[ch])
        else:
            if not out or out[-1]!=B: out.append(B)
    return out
N=len(ALPHA)
tri=collections.Counter(); bi=collections.Counter(); uni=collections.Counter()
for line in open(sys.argv[1],encoding='utf-8'):
    parts=line.rstrip('\n').split('\t')
    if len(parts)<2: continue
    s=[B,B]+strokes(parts[1])+[B]
    for i in range(2,len(s)):
        a,b,c=s[i-2],s[i-1],s[i]
        if a==B and b==B and c==B: continue
        tri[(a,b,c)]+=1; bi[(b,c)]+=1; uni[c]+=1
tu=sum(uni.values())
bctx=collections.Counter(); tctx=collections.Counter()
for (b,c),n in bi.items(): bctx[b]+=n
for (a,b,c),n in tri.items(): tctx[(a,b)]+=n
out=bytearray(N*N*N)
for a in ALPHA:
  for b in ALPHA:
    for c in ALPHA:
      pu=(uni[c]+1)/(tu+N)
      pb=(bi[(b,c)]+pu*5)/(bctx[b]+5)
      pt=(tri[(a,b,c)]+pb*5)/(tctx[(a,b)]+5)
      q=min(255,int(round(-math.log10(pt)/0.025)))
      out[(IDX[a]*N+IDX[b])*N+IDX[c]]=q
open(sys.argv[2],'wb').write(bytes(out))
print("strokes",tu,"bytes",len(out))
# sanity: after 안녀 -> ㅇ vs ㄹ
def lp(a,b,c): return -out[(IDX[a]*N+IDX[b])*N+IDX[c]]*0.025
for ctx,cands in [(("ㄴ","ㅕ"),"ㅇㄹㅎ"),(("ㅅ","ㅏ"),"ㄹㅎㅇ"),(("ㄱ","ㅗ"),"ㅁㄴ"),(("_","ㄱ"),"ㅏㅓㅗ")]:
    print(ctx,[(c,round(lp(ctx[0],ctx[1],c),2)) for c in cands])
