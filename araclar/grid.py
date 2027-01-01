# python3 -I araclar/grid.py cikti.png SUTUN EN BOY resim... : ekran görüntülerini tek sayfada toplar (Pillow ister)
import sys,os
from PIL import Image,ImageDraw
out,cols,w,h=sys.argv[1],int(sys.argv[2]),int(sys.argv[3]),int(sys.argv[4]);fs=sys.argv[5:]
S=Image.new('RGB',(cols*(w+6),((len(fs)+cols-1)//cols)*(h+20)),'#333');d=ImageDraw.Draw(S)
for i,f in enumerate(fs):
    im=Image.open(f).convert('RGB');im.thumbnail((w,h));x,y=i%cols*(w+6),i//cols*(h+20);S.paste(im,(x,y));d.text((x,y+h+3),os.path.basename(f)[7:60],fill='white')
S.save(out)
