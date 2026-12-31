# Testlerin arabası: kutulardan ve silindirlerden, kendi çizimimiz; adları gerçek modellerdeki gibi. Önü -z (atölye çevirsin).
import json,math,struct,sys
P=[]
def kutu(x0,x1,y0,y1,z0,z1,ust=0):
    v=[];n=[];ix=[]
    c=lambda x,y,z:(x,y,z*(1-ust) if y==y1 else z)
    F=[((0,0,1),[(x0,y0,z1),(x1,y0,z1),(x1,y1,z1),(x0,y1,z1)]),((0,0,-1),[(x1,y0,z0),(x0,y0,z0),(x0,y1,z0),(x1,y1,z0)]),((1,0,0),[(x1,y0,z1),(x1,y0,z0),(x1,y1,z0),(x1,y1,z1)]),((-1,0,0),[(x0,y0,z0),(x0,y0,z1),(x0,y1,z1),(x0,y1,z0)]),((0,1,0),[(x0,y1,z1),(x1,y1,z1),(x1,y1,z0),(x0,y1,z0)]),((0,-1,0),[(x0,y0,z0),(x1,y0,z0),(x1,y0,z1),(x0,y0,z1)])]
    for m,q in F:
        b=len(v);v+=[c(*p) for p in q];n+=[m]*4;ix+=[b,b+1,b+2,b,b+2,b+3]
    return v,n,ix
def teker(cx,cz,r=.33,g=.22,N=24):
    v=[];n=[];ix=[]
    for s in(-1,1):
        o=len(v);v.append((cx+s*g/2,r,cz));n.append((s,0,0))
        for i in range(N):a=2*math.pi*i/N;v.append((cx+s*g/2,r+r*math.sin(a),cz+r*math.cos(a)));n.append((s,0,0))
        for i in range(N):a,b=o+1+i,o+1+(i+1)%N;ix+=[o,b,a] if s>0 else [o,a,b]
    o=len(v)
    for i in range(N):
        a=2*math.pi*i/N
        for s in(-1,1):v.append((cx+s*g/2,r+r*math.sin(a),cz+r*math.cos(a)));n.append((0,math.sin(a),math.cos(a)))
    for i in range(N):a,b=o+2*i,o+2*((i+1)%N);ix+=[a,a+1,b+1,a,b+1,b]
    return v,n,ix
M=[('car_paint',[.55,.03,.05,1],.3,.35,None),('glass',[.05,.07,.1,.6],0,.05,None),('tire_rubber',[.03,.03,.03,1],0,.8,None),('headlight',[.9,.95,1,1],.2,.1,[1,1,1]),('taillight',[.6,.02,.02,1],0,.2,[.8,.05,.03])]
N=[('govde',0,kutu(-.88,.88,.25,.82,-2.2,2.2)),('kabin',1,kutu(-.76,.76,.82,1.42,-1.0,1.5,.3)),('tavan',0,kutu(-.60,.60,1.42,1.46,-.72,1.07))]
N+=[(f'wheel_{a}',2,teker(x,z)) for a,x,z in(('FL',-.80,-1.35),('FR',.80,-1.35),('RL',-.80,1.35),('RR',.80,1.35))]
N+=[('far_sol',3,kutu(-.80,-.48,.55,.70,-2.23,-2.18)),('far_sag',3,kutu(.48,.80,.55,.70,-2.23,-2.18)),('stop_sol',4,kutu(-.82,-.45,.60,.74,2.18,2.23)),('stop_sag',4,kutu(.45,.82,.60,.74,2.18,2.23))]
b=b'';V=[];A=[];me=[];no=[]
def ekle(d,t):
    global b;b+=b'\0'*(-len(b)%4);V.append({'buffer':0,'byteOffset':len(b),'byteLength':len(d),'target':t});b+=d;return len(V)-1
for ad,m,(v,n,ix) in N:
    p=ekle(b''.join(struct.pack('<3f',*x) for x in v),34962);q=ekle(b''.join(struct.pack('<3f',*x) for x in n),34962);i=ekle(struct.pack(f'<{len(ix)}H',*ix),34963);k=len(A)
    A+=[{'bufferView':p,'componentType':5126,'count':len(v),'type':'VEC3','min':[min(x[e] for x in v) for e in range(3)],'max':[max(x[e] for x in v) for e in range(3)]},{'bufferView':q,'componentType':5126,'count':len(n),'type':'VEC3'},{'bufferView':i,'componentType':5123,'count':len(ix),'type':'SCALAR'}]
    me.append({'name':ad,'primitives':[{'attributes':{'POSITION':k,'NORMAL':k+1},'indices':k+2,'material':m}]});no.append({'name':ad,'mesh':len(me)-1})
J={'asset':{'version':'2.0','generator':'Yolda test'},'scene':0,'scenes':[{'nodes':list(range(len(no)))}],'nodes':no,'meshes':me,'accessors':A,'bufferViews':V,'buffers':[{'byteLength':len(b)}],'materials':[{'name':a,'pbrMetallicRoughness':{'baseColorFactor':c,'metallicFactor':mt,'roughnessFactor':r},**({'emissiveFactor':e} if e else {}),**({'alphaMode':'BLEND'} if c[3]<1 else {})} for a,c,mt,r,e in M]}
j=json.dumps(J,separators=(',',':')).encode();j+=b' '*(-len(j)%4);b+=b'\0'*(-len(b)%4)
open(sys.argv[1],'wb').write(struct.pack('<4sII',b'glTF',2,28+len(j)+len(b))+struct.pack('<II',len(j),0x4E4F534A)+j+struct.pack('<II',len(b),0x004E4942)+b)
