from kat import *
import os,json
os.makedirs('res',exist_ok=True);GG={}
def kes(ad):
    a=alfa(oku(f'kat/kb_{ad}K.png'),oku(f'kat/kw_{ad}K.png'));ys,xs=np.where(a>.02);return a,(xs.min(),ys.min(),xs.max()+1,ys.max()+1)
def kucult(x,w,h): # x HxW ya da HxWxC, 0..1
    if x.ndim==2: return np.asarray(Image.fromarray(x.astype('f4'),'F').resize((w,h),Image.LANCZOS))
    return np.dstack([kucult(x[...,i],w,h) for i in range(x.shape[2])])
def yaz(f,x,q,**k): Image.fromarray((np.clip(x,0,1)*255+.5).astype('u1'),k.pop('m',None)).save('res/'+f+'.webp',quality=q,method=6,**k);return os.path.getsize('res/'+f+'.webp')
T=0
def paket(ad,ek,w,q,mat,rim,isim):
    global T
    G=3 if rim else 1.4;GG[isim]=G
    K,W=[L(oku(f'kat/kb_{ad}{x}.png')) for x in 'KW'];kat=[S(np.clip((W-K).mean(-1)*G,0,1))]
    if rim:
        a,b=[L(oku(f'kat/kb_{ad}{x}.png')) for x in('RK','RW')];kat+=[S(a.mean(-1)),S(np.clip((b-a).mean(-1)*G,0,1))]
    k=S(K);H0,W0=k.shape[:2];box=(0,0,W0,H0)
    if mat: al,box=kes(ad)
    x0,y0,x1,y1=box;h=round(w*(y1-y0)/(x1-x0));c=lambda z:kucult(z[y0:y1,x0:x1],w,h)
    k2=c(k)
    if mat:
        a2=np.clip(c(al),0,1);a2[a2<.004]=0;rgb=np.where(a2[...,None]>0,k2/np.maximum(a2,.02)[...,None],0)
        s=yaz(isim,np.dstack([rgb,a2]),q,m='RGBA',alpha_quality=90)
    else: s=yaz(isim,k2,q)
    s2=yaz(isim+'_k',np.vstack([c(z) for z in kat]),q);T+=s+s2
    print(isim,(w,h),s,s2,'Pmax',round(float((W-K).max()*G),2),'kes',[int(v) for v in box],(W0,H0))
    return box,(W0,H0)
def plaka(P,box,wh): return [round(float((p[i]*wh[i]-box[i])/(box[i+2]-box[i])),4) for p in P for i in(0,1)]
PL=json.load(open('plaka.json'))
R=[('on','',640,84,1,0,'yolda_araba_on'),('yan','',640,84,1,0,'yolda_araba_yan'),('arka','',480,84,1,0,'yolda_araba_arka'),('hero','',1000,90,1,1,'yolda_araba_hero'),('ust','',170,86,1,0,'yolda_araba_ust'),('profil','',900,80,1,0,'yolda_araba_profil'),('c1','',1440,86,0,1,'yolda_film_yakin'),('c3','',1440,86,0,1,'yolda_film_on')]
for r in R:
    b=paket(*r)
    if PL.get(r[0]): print('   ',plaka(PL[r[0]],*b))
c=lambda x,w,h:kucult(x,w,h)
s=yaz('yolda_film_yan',c(oku('kat/kb_c2K.png'),1440,666),80);s2=yaz('yolda_film_yan_k',c(oku('kat/kb_c2RK.png').mean(-1),1440,666),80);T+=s+s2;print('c2',s,s2)
for n,a,b in(('yakin_gunduz','c1_1','c1_0'),('yakin_far','c1_2','c1_1'),('on_far','c3_1','c3_0')):
    s=yaz('yolda_film_'+n,c(np.clip(oku(f'kat/{a}.png')-oku(f'kat/{b}.png'),0,1),960,444),80);T+=s;print(n,s)
print('toplam',T)
