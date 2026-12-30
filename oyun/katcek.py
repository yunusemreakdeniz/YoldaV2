# python katcek.py ad sayfa W H DPR "ortak" "isik(K,W)" "kenar(R)" [mat]
import subprocess,sys
ad,sayfa,W,H,D,o,ik,kn=sys.argv[1:9];mat=len(sys.argv)>9;boya='boya' if sayfa=='vitrin' else 'gri'
import os;DG=os.environ.get('DG','.4')
L=[]
for m,n in ((('000000','kb'),('ffffff','kw')) if mat else (('','kb'),)):
    M=('&mat='+m if sayfa=='vitrin' else '&garaj=1&zemin='+m) if m else ''
    for k,b,x in (('K','000000',ik),('W','ffffff',ik),('RK','000000',kn),('RW','ffffff',kn)):
        if x: L.append(f'src/{"vitrin" if sayfa=="vitrin" else "cek"}.html?{o}&plk=1&dogru={DG}&{x}&{boya}={b}{M}=>kat/{n}_{ad}{k}.png')
r=subprocess.run(['node','--no-warnings','cek.mjs',W,H,D,*L],capture_output=True,text=True,encoding='utf-8').stdout
print(ad,[l for l in r.split('\n') if 'PLAKA' in l][:1],r.count('tamam'),'/',len(L),[l for l in r.split('\n') if 'HATA' in l or 'SURE' in l][:2])
