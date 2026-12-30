import sys,numpy as np;from PIL import Image
ad,w,q=sys.argv[1],int(sys.argv[2]),int(sys.argv[3])
b=np.asarray(Image.open(f'kb_{ad}.png').convert('RGB'),'f4')/255;c=np.asarray(Image.open(f'kw_{ad}.png').convert('RGB'),'f4')/255
a=np.clip(1-(c-b).mean(-1),0,1);a[a<.012]=0
rgb=np.where(a[...,None]>0,np.clip(b/np.maximum(a,.02)[...,None],0,1),0)
im=Image.fromarray((np.dstack([rgb,a])*255+.5).astype('u1'),'RGBA');ys,xs=np.where(a>.02);KES=(xs.min(),ys.min(),xs.max()+1,ys.max()+1)
if len(sys.argv)>4:
    b2=np.asarray(Image.open(f'kb_{sys.argv[4]}.png').convert('RGB'),'f4')/255;c2=np.asarray(Image.open(f'kw_{sys.argv[4]}.png').convert('RGB'),'f4')/255;ys,xs=np.where(1-(c2-b2).mean(-1)>.02);KES=(xs.min(),ys.min(),xs.max()+1,ys.max()+1)
print('kes',[float(v) for v in KES],im.size)
im=im.crop(KES)
p=np.asarray(im,'f4');pre=Image.fromarray(np.dstack([p[...,:3]*p[...,3:]/255,p[...,3:]]).astype('u1'),'RGBA').resize((w,round(w*im.size[1]/im.size[0])),Image.LANCZOS)
p=np.asarray(pre,'f4');al=np.maximum(p[...,3:],1);im=Image.fromarray(np.dstack([np.clip(p[...,:3]*255/al,0,255),p[...,3:]]).astype('u1'),'RGBA')
im.save(f'kart_{ad}.webp',quality=q,alpha_quality=90,method=6);import os;print(ad,im.size,os.path.getsize(f'kart_{ad}.webp'))
