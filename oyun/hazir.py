import cv2,numpy as np,os,glob,math
O='varlik/';os.makedirs(O,exist_ok=True)
def bleed(im): # kenar rengi dışarı taşar: saçakta koyu/beyaz çizgi olmaz
    a=im[...,3:4].astype(np.float32)/255;c=im[...,:3].astype(np.float32);acc=c*a;w=a.copy();out=np.where(a>.02,c,0);done=(a>.02).astype(np.float32)
    for k in (3,7,15,31,63):
        b=cv2.blur(acc,(k,k));bw=cv2.blur(w,(k,k))[...,None];f=b/np.maximum(bw,1e-6);m=(done<.5)&(bw>1e-4);out=np.where(m,f,out);done=np.where(m,1,done)
    return np.dstack([out.clip(0,255).astype(np.uint8),im[...,3]])
from PIL import Image
def web(im,n,q,aq=70):
    if im.shape[2]==4:
        p=Image.fromarray(cv2.cvtColor(im,cv2.COLOR_BGRA2RGBA));p.save(O+n,quality=q,alpha_quality=aq,method=6,exact=True)
    else:Image.fromarray(cv2.cvtColor(im,cv2.COLOR_BGR2RGB)).save(O+n,quality=q,method=6)
    print(n,im.shape,os.path.getsize(O+n)//1024,'KB')
for n in('camb','fidan','fidk','ada','jak','ot','otk'):
    im=cv2.imread('ham/%s.png'%n,-1);web(bleed(im),n+'.webp',62)
D='indir/doku/'
for n,o,s,q in(('asphalt_02','asf',512,60),('forrest_ground_01','orm',512,55),('withered_grass','kuru',512,50),('leafy_grass','yes',512,50),('rock_face_03','kaya',512,55),('snow_02','karz',512,55)):
    im=cv2.resize(cv2.imread(D+n+'_d.jpg'),(s,s),interpolation=cv2.INTER_AREA);web(im,o+'.webp',q)
for n,o in(('asphalt_02','asfn'),('snow_02','karn')):
    im=cv2.resize(cv2.imread(D+n+'_n.jpg'),(512,512),interpolation=cv2.INTER_AREA);web(im,o+'.webp',60)
for n,o in(('kloofendal_48d_partly_cloudy_puresky','g_gunduz'),('belfast_sunset_puresky','g_aksam'),('kloppenheim_06_puresky','g_aksam2'),('overcast_soil_puresky','g_bulut')):
    im=cv2.imread(D+n+'.jpg');h=im.shape[0];im=im[:int(h*.52)];im=cv2.resize(im,(2560,int(2560/im.shape[1]*im.shape[0])),interpolation=cv2.INTER_AREA);web(im,o+'.webp',66)
    H=cv2.imread(D+n+'.hdr',-1)[...,::-1];l=H.sum(2);y,x=np.unravel_index(l.argmax(),l.shape);top=H[:256];w=np.sin((np.arange(256)+.5)/512*math.pi)[:,None,None]
    print('  güneş u=%.3f yükseklik=%.1f  ort=%s  ufuk=%s tepe=%.0f'%(x/1024,90-y/512*180,(np.minimum(top,8)*w).sum((0,1))/w.sum()/1024,np.median(H[244:252],axis=(0,1)),l.max()/3))
