import * as T from 'three';
import {mergeGeometries} from 'three/addons/utils/BufferGeometryUtils.js';
// E210 sedan ölçüleri: 4,63 × 1,78 × 1,435 m, dingil 2,70 m. Ön +z.
export const WZ=[1.375,-1.325], WR=.325;
const Z=[-2.315,-2.29,-2.2,-2.0,-1.72,-1.35,-1.0,-.6,-.15,.25,.6,.95,1.3,1.7,2.0,2.17,2.28,2.315];
const tab={
 top:[.975,1.012,1.04,1.05,1.075,1.215,1.345,1.42,1.435,1.40,1.235,1.02,.962,.905,.862,.825,.785,.755],
 belt:[.94,.972,.99,.995,1.0,.985,.97,.955,.94,.93,.925,.925,.905,.862,.815,.778,.742,.712],
 wm:[.62,.74,.835,.872,.888,.892,.886,.884,.884,.884,.886,.890,.892,.88,.835,.76,.66,.55],
 wb:[.55,.66,.76,.81,.838,.85,.848,.845,.842,.84,.838,.83,.81,.775,.72,.64,.55,.46],
 wr:[.46,.57,.67,.70,.68,.60,.565,.555,.55,.55,.565,.62,.66,.64,.58,.50,.42,.36],
 y0:[.36,.30,.25,.215,.19,.18,.175,.175,.175,.175,.175,.175,.18,.18,.17,.175,.20,.25]};
function mono(xs,ys){ // akıcı ama taşmayan eğri
 const n=xs.length,d=[],m=[];for(let i=0;i<n-1;i++)d.push((ys[i+1]-ys[i])/(xs[i+1]-xs[i]));
 m[0]=d[0];m[n-1]=d[n-2];for(let i=1;i<n-1;i++)m[i]=d[i-1]*d[i]<=0?0:2*d[i-1]*d[i]/(d[i-1]+d[i]);
 return x=>{let i=0;while(i<n-2&&x>xs[i+1])i++;const h=xs[i+1]-xs[i],t=(x-xs[i])/h,a=t*t,b=a*t;
  return (2*b-3*a+1)*ys[i]+(b-2*a+t)*h*m[i]+(3*a-2*b)*ys[i+1]+(b-a)*h*m[i+1]}}
const F={};for(const k in tab)F[k]=mono(Z,tab[k]);
function section(z){const t=F.top(z),b=F.belt(z),y0=F.y0(z),wm=F.wm(z),wb=F.wb(z),wr=F.wr(z),cab=Math.max(0,Math.min(1,(t-b)/.4));
 const P=[[wm*.93,y0],[wm*.975,y0+.07],[wm*.985,y0+.20],[wm,y0+(b-y0)*.52],[wm*.992,y0+(b-y0)*.74],[wb*1.012,b-.02],[wb,b],
  [T.MathUtils.lerp(wb,wr,.5)+.012*cab,T.MathUtils.lerp(b,t-.05*cab-.012,.52)],[wr,t-.05*cab-.012],[wr*.86,t-.018*cab-.006],[wr*.5,t-.004],[0,t]];
 return P}
function loft(){
 const zs=[];for(let i=0;i<=120;i++){const u=i/120*2-1;zs.push(2.315*Math.sign(u)*(1-Math.pow(1-Math.abs(u),1.25)))}
 const pos=[],idx=[],K=12,S=3,ring=(K-1)*S+1,full=ring*2-1;
 for(const z of zs){const P=section(z).map(p=>new T.Vector2(p[0],p[1])),h=[];
  for(let k=0;k<K-1;k++)for(let s=0;s<S;s++){const t=s/S,a=P[Math.max(0,k-1)],b=P[k],c=P[k+1],d=P[Math.min(K-1,k+2)];
   const q=(p0,p1,p2,p3)=>.5*(2*p1+(p2-p0)*t+(2*p0-5*p1+4*p2-p3)*t*t+(3*p1-p0-3*p2+p3)*t*t*t);
   const hard=(k==5||k==6||k==4);h.push(hard?[b.x+(c.x-b.x)*t,b.y+(c.y-b.y)*t]:[q(a.x,b.x,c.x,d.x),q(a.y,b.y,c.y,d.y)])}
  h.push([0,P[K-1].y]);
  for(let i=0;i<ring;i++)pos.push(h[i][0],h[i][1],z);
  for(let i=ring-2;i>=0;i--)pos.push(-h[i][0],h[i][1],z)}
 for(let a=0;a<zs.length-1;a++)for(let i=0;i<full-1;i++){const p=a*full+i,q=p+full;idx.push(p,p+1,q,q,p+1,q+1)}
 const g=new T.BufferGeometry();g.setAttribute('position',new T.Float32BufferAttribute(pos,3));g.setIndex(idx);g.computeVertexNormals();

 const caps=[],J=12;for(const e of [0,zs.length-1]){const p=[],ix=[],o=e*full,s=e?1:-1,yc=.60;
  for(let j=0;j<=J;j++){const k=1-j/J;for(let i=0;i<full;i++){const x=pos[(o+i)*3],y=pos[(o+i)*3+1];p.push(x*k,yc+(y-yc)*k,zs[e]+s*(e?.050:.028)*(1-k*k*k))}}
  for(let j=0;j<J;j++)for(let i=0;i<full;i++){const a=j*full+i,b=j*full+(i+1)%full,c=a+full,d=b+full;e?ix.push(a,b,c,b,d,c):ix.push(a,c,b,b,c,d)}
  const c=new T.BufferGeometry();c.setAttribute('position',new T.Float32BufferAttribute(p,3));c.setIndex(ix);caps.push(c)}
 for(const q of [g,...caps]){const a=q.attributes.position;for(let i=0;i<a.count;i++){const x=Math.abs(a.getX(i)),z=a.getZ(i),y=a.getY(i);let d=0;
   if(z>1.55)d=-T.MathUtils.smoothstep(z,1.55,2.30)*(.30*Math.pow(x/.88,2.3)+.05*T.MathUtils.smoothstep(y,.55,.80));if(z<-1.85)d=T.MathUtils.smoothstep(-z,1.85,2.30)*(.17*Math.pow(x/.86,3.)+.05*T.MathUtils.smoothstep(.62,.30,y));a.setZ(i,z+d)}q.computeVertexNormals()}
 return mergeGeometries([g,...caps])}
const cv=(w,h)=>{const c=document.createElement('canvas');c.width=w;c.height=h;return c.getContext('2d')};
const tex=(c,srgb)=>{const t=new T.CanvasTexture(c.canvas);t.anisotropy=8;t.colorSpace=srgb?T.SRGBColorSpace:T.NoColorSpace;t.generateMipmaps=true;t.minFilter=T.LinearMipmapLinearFilter;return t};
function poly(c,p,fill,stroke,w){c.beginPath();p.forEach((q,i)=>i?c.lineTo(q[0],q[1]):c.moveTo(q[0],q[1]));c.closePath();if(fill){c.fillStyle=fill;c.fill()}if(stroke){c.strokeStyle=stroke;c.lineWidth=w;c.stroke()}}
function curve(c,p,close){c.beginPath();const n=p.length;c.moveTo((p[0][0]+p[n-1][0])/2,(p[0][1]+p[n-1][1])/2);for(let i=0;i<n;i++){const a=p[i],b=p[(i+1)%n];c.quadraticCurveTo(a[0],a[1],(a[0]+b[0])/2,(a[1]+b[1])/2)}c.closePath()}
export let PLAKA='34 YLD 210';
/** Oyuncunun plakası; arabalar kurulmadan önce verilir. */
let BEN='34 YLD 210';export function plaka(t){if(t)BEN=t}
const GL='#070a0e',TR='#101215';
// yan: x=(z+2.4)/4.8, y=1-(y/1.5)
function side(){const W=2048,H=640,c=cv(W,H),e=cv(W,H),X=z=>(z+2.4)/4.8*W,Y=y=>(1-y/1.5)*H,q=a=>a.map(p=>[X(p[0]),Y(p[1])]);
 e.fillStyle='#000';e.fillRect(0,0,W,H);
 const up=[];for(let z=.86;z>=-1.52;z-=.06)up.push([z,F.top(z)-.062-.0*z]);
 const dn=[[-1.60,1.035],[-1.35,.995],[-.6,.965],[.2,.945],[.92,.935]];
 poly(c,q([...up,...dn]),TR);
 const g=c.createLinearGradient(0,Y(1.4),0,Y(.95));g.addColorStop(0,'#04060a');g.addColorStop(1,'#10151b');
 const w=(a,b)=>{const u=[];for(let z=a;z>=b-1e-6;z-=.03)u.push([z,F.top(z)-.095]);return u};
 poly(c,q([...w(.70,-.235),[-.235,.985],[.2,.972],[.79,.965]]),g);poly(c,q([...w(-.30,-1.08),[-1.12,1.0],[-.30,.988]]),g);poly(c,q([...w(-1.13,-1.36),[-1.44,1.045],[-1.17,1.012]]),g);
 c.strokeStyle='#c9d2da';c.lineWidth=4.5;c.beginPath();dn.slice().reverse().forEach((p,i)=>i?c.lineTo(X(p[0]),Y(p[1]-.012)):c.moveTo(X(p[0]),Y(p[1]-.012)));c.stroke();
 c.strokeStyle='rgba(0,0,0,.72)';c.lineWidth=3;const L=a=>{c.beginPath();a.forEach((p,i)=>i?c.lineTo(X(p[0]),Y(p[1])):c.moveTo(X(p[0]),Y(p[1])));c.stroke()};
 L([[.93,.93],[.93,.60],[.90,.30],[.86,.26]]);L([[-.26,.95],[-.27,.60],[-.26,.27]]);L([[-1.22,.99],[-1.12,.80],[-.98,.66],[-.93,.40],[-.96,.27]]);L([[.86,.265],[-.96,.265]]);L([[1.32,.90],[1.85,.80],[2.06,.72]]);L([[-1.75,.99],[-1.83,.76],[-1.86,.55]]);
 c.fillStyle='rgba(0,0,0,.55)';for(const z of [-.16,-1.02]){c.beginPath();c.ellipse(X(z),Y(.815),X(.09)-X(0),9,0,0,7);c.fill()}c.fillStyle='#dfe5ea';for(const z of [-.16,-1.02]){c.beginPath();c.roundRect(X(z-.085),Y(.835),X(.17)-X(0),9,5);c.fill()}
 {const g2=c.createLinearGradient(0,Y(.70),0,Y(.30));g2.addColorStop(0,'rgba(0,0,0,0)');g2.addColorStop(.35,'rgba(0,0,0,.16)');g2.addColorStop(1,'rgba(0,0,0,0)');poly(c,q([[.86,.62],[-.9,.72],[-.9,.32],[.86,.32]]),g2)}
 poly(c,q([[.95,.245],[-.95,.245],[-.95,.17],[.95,.17]]),TR);
 // far ve stop yana dolanır
 poly(c,q([[2.4,.822],[1.98,.828],[1.60,.856],[1.78,.812],[2.05,.792],[2.4,.782]]),'#06080b');e.strokeStyle='#e9f1ff';e.lineWidth=7;e.lineCap='round';e.beginPath();e.moveTo(X(1.72),Y(.832));e.lineTo(X(2.4),Y(.798));e.stroke();
 poly(c,q([[-2.4,.945],[-2.05,.94],[-1.83,.905],[-1.98,.845],[-2.4,.80]]),'#3a0508');e.strokeStyle='#ff1d22';e.lineWidth=10;e.beginPath();e.moveTo(X(-1.90),Y(.905));e.lineTo(X(-2.4),Y(.912));e.stroke();e.lineWidth=6;e.beginPath();e.moveTo(X(-2.02),Y(.86));e.lineTo(X(-2.4),Y(.835));e.stroke();
 return [tex(c,1),tex(e,1)]}
// ön / arka: x=(x+.95)/1.9, y=1-(y-.1)/1.4
const RW=1024,RH=755,RX=x=>(x+.95)/1.9*RW,RY=y=>(1-(y-.1)/1.4)*RH;
const both=(c,p,f,s,w)=>{for(const k of [1,-1])poly(c,p.map(a=>[RX(a[0]*k),RY(a[1])]),f,s,w)};
const line=(c,p,col,w,m=1)=>{for(const k of m?[1,-1]:[1]){c.beginPath();p.forEach((a,i)=>i?c.lineTo(RX(a[0]*k),RY(a[1])):c.moveTo(RX(a[0]*k),RY(a[1])));c.strokeStyle=col;c.lineWidth=w;c.lineCap='round';c.lineJoin='round';c.stroke()}};
function plate(c,y,txt){const w=.26;c.fillStyle='#0a0c0f';c.beginPath();c.roundRect(RX(-w-.012),RY(y+.068),RX(2*w+.024)-RX(0),RY(0)-RY(.136),6);c.fill();c.fillStyle='#f4f6f8';c.beginPath();c.roundRect(RX(-w),RY(y+.056),RX(2*w)-RX(0),RY(0)-RY(.112),5);c.fill();c.fillStyle='#1746b8';c.fillRect(RX(-w),RY(y+.056),20,RY(0)-RY(.112));c.fillStyle='#11151a';c.font='700 48px Arial';c.textAlign='center';c.textBaseline='middle';c.fillText(txt,RX(.018),RY(y)+3)}
function rear(brake){const c=cv(RW,RH),e=cv(RW,RH);e.fillStyle='#000';e.fillRect(0,0,RW,RH);
 line(c,[[.60,1.0],[.585,.80],[.56,.62],[.52,.575],[0,.565]],'rgba(0,0,0,.7)',4);
 both(c,[[.30,.905],[.95,.955],[.95,.80],[.64,.80],[.42,.845],[.30,.862]],'#2a0305');both(c,[[.0,.905],[.30,.905],[.30,.868],[0,.866]],'#c4ccd4');
 line(e,[[.335,.886],[.62,.908],[.95,.93]],brake?'#ff3a3a':'#ff1418',brake?17:11);line(e,[[.93,.83],[.66,.826],[.52,.853]],brake?'#ff3a3a':'#e01014',brake?13:7);line(e,[[.62,.90],[.66,.826]],'#c00c10',7);
 if(brake){for(const k of [1,-1]){e.fillStyle='rgba(255,40,40,.55)';e.beginPath();e.ellipse(RX(.74*k),RY(.87),70,20,0,0,7);e.fill()}}
 plate(c,.725,PLAKA);c.fillStyle='#59636c';c.font='italic 700 26px Arial';c.textAlign='left';c.fillText('COROLLA',RX(-.545),RY(.775));c.textAlign='right';c.fillText('HYBRID',RX(.545),RY(.775));
 poly(c,[[RX(-.80),RY(.40)],[RX(.80),RY(.40)],[RX(.68),RY(.20)],[RX(-.68),RY(.20)]],TR);line(c,[[-.62,.335],[.62,.335]],'#8a949d',5,0);both(c,[[.50,.30],[.64,.31],[.62,.25],[.51,.25]],'#c8d0d6');both(c,[[.52,.295],[.625,.30],[.608,.26],[.53,.26]],'#05070a');
 both(c,[[.70,.47],[.86,.50],[.86,.465],[.71,.44]],'#6d0a0e');line(e,[[.72,.457],[.85,.483]],'#5a0508',6);line(c,[[.95,.62],[.80,.60],[.62,.53],[0,.525]],'rgba(0,0,0,.35)',3);
 e.fillStyle=brake?'#ff3030':'#2a0406';e.fillRect(RX(-.13),RY(1.315),RX(.26)-RX(0),6);
 return [tex(c,1),tex(e,1)]}
function front(){const c=cv(RW,RH),e=cv(RW,RH);e.fillStyle='#000';e.fillRect(0,0,RW,RH);
 // farlar: içe doğru incelen şerit
 both(c,[[.20,.700],[.46,.716],[.70,.750],[.97,.815],[.97,.735],[.80,.665],[.60,.640],[.36,.655],[.20,.672]],'#06080b');
 both(c,[[.44,.700],[.70,.730],[.93,.775],[.93,.735],[.78,.678],[.60,.655],[.46,.668]],'#1b222a');
 for(const k of [1,-1])for(const x of [.53,.655,.775]){const y=.683+(x-.53)*.09,g=c.createRadialGradient(RX(x*k),RY(y),1,RX(x*k),RY(y),19);g.addColorStop(0,'#eef4fb');g.addColorStop(.45,'#8fa0b0');g.addColorStop(1,'#12171d');c.fillStyle=g;c.beginPath();c.ellipse(RX(x*k),RY(y),20,15,0,0,7);c.fill();const q=e.createRadialGradient(RX(x*k),RY(y),1,RX(x*k),RY(y),17);q.addColorStop(0,'#ffffff');q.addColorStop(.5,'#8ea6c8');q.addColorStop(1,'#000');e.fillStyle=q;e.beginPath();e.arc(RX(x*k),RY(y),17,0,7);e.fill()}
 line(e,[[.40,.704],[.70,.739],[.95,.795]],'#e9f1ff',8);line(e,[[.90,.782],[.86,.705],[.76,.668]],'#c6d6ef',5);
 both(c,[[0,.697],[.21,.699],[.21,.673],[0,.668]],'#07090c');line(c,[[0,.703],[.22,.705],[.46,.722]],'#dfe5ea',5);line(c,[[0,.664],[.20,.667]],'#9aa4ad',3);
 {const x=RX(0),y=RY(.684);c.fillStyle='#d9dfe5';c.beginPath();c.ellipse(x,y,34,22,0,0,7);c.fill();c.fillStyle='#12161b';c.beginPath();c.ellipse(x,y,29,17.5,0,0,7);c.fill();c.fillStyle='#dfe5ea';c.font='800 24px Arial';c.textAlign='center';c.textBaseline='middle';c.fillText('Y',x,y+1)}
 // alt ızgara
 const g=[[-.50,.585],[.50,.585],[.60,.52],[.735,.315],[.66,.245],[-.66,.245],[-.735,.315],[-.60,.52]].map(p=>[RX(p[0]),RY(p[1])]);poly(c,g,'#040507','#c3cbd2',5);c.save();poly(c,g);c.clip();
 for(let i=0,y=.262;y<.59;y+=.033,i++){const u=c.createLinearGradient(0,RY(y+.013),0,RY(y-.006));u.addColorStop(0,'#59626b');u.addColorStop(.35,'#23282e');u.addColorStop(1,'#07090b');c.fillStyle=u;c.fillRect(0,RY(y+.013),RW,RY(0)-RY(.017))}c.restore();
 both(c,[[.755,.55],[.90,.60],[.93,.47],[.90,.34],[.80,.30]],'#0a0c0f');both(c,[[.80,.40],[.88,.42],[.88,.36],[.81,.35]],'#c9d2da');for(const k of [1,-1]){const q=e.createRadialGradient(RX(.845*k),RY(.385),1,RX(.845*k),RY(.385),16);q.addColorStop(0,'#cfe0ff');q.addColorStop(1,'#000');e.fillStyle=q;e.fillRect(RX(.845*k)-16,RY(.385)-16,32,32)}line(c,[[.755,.55],[.80,.30]],'#aab3bb',4);
 poly(c,[[RX(-.93),RY(.235)],[RX(.93),RY(.235)],[RX(.90),RY(.10)],[RX(-.90),RY(.10)]],'#0c0e11');line(c,[[-.70,.205],[.70,.205]],'#8b959e',5,0);
 plate(c,.425,PLAKA);line(c,[[.74,.62],[.60,.60],[.52,.61],[0,.615]],'rgba(0,0,0,.35)',3);
 return [tex(c,1),tex(e,1)]}
/** Yükseklik haritaları: gövde kıvrımları ve panel çizgileri ışıkta belirir. */
function kabart(){const W=1024,H=320,c=cv(W,H),X=z=>(z+2.4)/4.8*W,Y=y=>(1-y/1.5)*H;c.fillStyle='#808080';c.fillRect(0,0,W,H);c.filter='blur(3px)';
 const yol=(a,col,w)=>{c.strokeStyle=col;c.lineWidth=w;c.lineCap='round';c.beginPath();a.forEach((p,i)=>i?c.lineTo(X(p[0]),Y(p[1])):c.moveTo(X(p[0]),Y(p[1])));c.stroke()};
 const alan=(a,k0,k1,y0,y1)=>{const g=c.createLinearGradient(0,Y(y0),0,Y(y1));g.addColorStop(0,k0);g.addColorStop(1,k1);c.fillStyle=g;c.beginPath();a.forEach((p,i)=>i?c.lineTo(X(p[0]),Y(p[1])):c.moveTo(X(p[0]),Y(p[1])));c.closePath();c.fill()};
 alan([[2.0,.80],[.9,.855],[-.2,.870],[-1.4,.90],[-2.2,.90],[-2.2,.60],[-1.2,.66],[.9,.62],[2.0,.66]],'rgba(210,210,210,1)','rgba(128,128,128,1)',.90,.66);
 alan([[.98,.30],[-.95,.30],[-.95,.52],[-.2,.47],[.98,.40]],'rgba(120,120,120,1)','rgba(215,215,215,1)',.50,.31);
 c.filter='blur(1.4px)';for(const a of [[[.93,.92],[.93,.60],[.90,.30],[.86,.26]],[[-.26,.95],[-.27,.60],[-.26,.27]],[[-1.22,.99],[-1.12,.80],[-.98,.66],[-.93,.40],[-.96,.27]],[[1.32,.90],[1.85,.80],[2.06,.72]],[[-1.75,.99],[-1.83,.76],[-1.86,.55]]])yol(a,'#3c3c3c',3);
 for(const z of [1.375,-1.325]){c.strokeStyle='#e0e0e0';c.lineWidth=9;c.beginPath();c.ellipse(X(z),Y(.325),X(.405)-X(0),Y(0)-Y(.405),0,0,7);c.stroke()}
 const d=cv(512,378),e=cv(512,378),x=v=>(v+.95)/1.9*512,y=v=>(1-(v-.1)/1.4)*378,L=(q,a,col,w)=>{for(const k of [1,-1]){q.strokeStyle=col;q.lineWidth=w;q.beginPath();a.forEach((p,i)=>i?q.lineTo(x(p[0]*k),y(p[1])):q.moveTo(x(p[0]*k),y(p[1])));q.stroke()}};
 for(const q of [d,e]){q.fillStyle='#808080';q.fillRect(0,0,512,378);q.lineCap='round'}
 d.filter='blur(4px)';d.fillStyle='#4a4a4a';d.fillRect(x(-.34),y(.80),x(.34)-x(-.34),y(.655)-y(.80));L(d,[[.95,.53],[.70,.545],[0,.55]],'#e2e2e2',12);L(d,[[.95,.96],[0,.985]],'#e8e8e8',10);d.filter='blur(1.5px)';L(d,[[.60,1.0],[.585,.80],[.56,.62],[.52,.575],[0,.565]],'#3c3c3c',3);
 e.filter='blur(3px)';L(e,[[.50,.585],[.60,.52],[.735,.315],[.66,.245],[0,.245]],'#efefef',9);L(e,[[0,.63],[.50,.63],[.74,.62],[.93,.64]],'#e8e8e8',9);L(e,[[.755,.55],[.80,.30]],'#efefef',7);
 return [egim(c,W,H,4.8,1.5),egim(d,512,378,1.9,1.4),egim(e,512,378,1.9,1.4)]}
/** Gri yükseklikten yatay ve dikey eğim; kenarlarda sıfır, basamaksız. */
function egim(c,W,H,mw,mh){const im=c.getImageData(0,0,W,H).data;let a=new Float32Array(W*H),b=new Float32Array(W*H);for(let i=0;i<a.length;i++)a[i]=im[i*4]/255;
 for(let t=0;t<3;t++){for(let y=0;y<H;y++)for(let x=0;x<W;x++){const i=y*W+x;b[i]=(a[i-(x>0)]+a[i]*2+a[i+(x<W-1)])/4}for(let y=0;y<H;y++)for(let x=0;x<W;x++){const i=y*W+x;a[i]=(b[i-(y>0?W:0)]+b[i]*2+b[i+(y<H-1?W:0)])/4}}
 const o=new Uint8Array(W*H*4);for(let y=0;y<H;y++)for(let x=0;x<W;x++){const i=y*W+x,j=((H-1-y)*W+x)*4,gx=(a[i+(x<W-1)]-a[i-(x>0)])/2*W/mw,gy=(a[i-(y>0?W:0)]-a[i+(y<H-1?W:0)])/2*H/mh,q=v=>Math.max(0,Math.min(255,127.5+v*8.5));o[j]=q(gx);o[j+1]=q(gy);o[j+3]=255}
 const t=new T.DataTexture(o,W,H,T.RGBAFormat);t.magFilter=T.LinearFilter;t.minFilter=T.LinearMipmapLinearFilter;t.generateMipmaps=true;t.anisotropy=8;t.needsUpdate=true;return t}
// üst: ön cam, tavan, arka cam. x=(x+.95)/1.9, y=(2.4-z)/4.8
function top(){const W=512,H=1300,c=cv(W,H),X=x=>(x+.95)/1.9*W,Y=z=>(2.4-z)/4.8*H,p=a=>[...a.map(q=>[X(q[0]),Y(q[1])]),...a.slice().reverse().map(q=>[X(-q[0]),Y(q[1])])];
 poly(c,p([[.735,.985],[.60,.60],[.525,.24]]),TR);poly(c,p([[.70,.945],[.575,.60],[.50,.265]]),GL);poly(c,p([[.52,-.90],[.565,-1.2],[.65,-1.70]]),TR);poly(c,p([[.49,-.925],[.535,-1.2],[.615,-1.67]]),GL);
 c.strokeStyle='rgba(0,0,0,.5)';c.lineWidth=2.5;for(const k of [1,-1]){c.beginPath();c.moveTo(X(.52*k),Y(1.0));c.lineTo(X(.60*k),Y(1.5));c.lineTo(X(.50*k),Y(2.12));c.stroke();c.beginPath();c.moveTo(X(.60*k),Y(-1.76));c.lineTo(X(.58*k),Y(-2.24));c.stroke();c.beginPath();c.moveTo(X(.50*k),Y(.2));c.lineTo(X(.505*k),Y(-.9));c.strokeStyle='#0b0d10';c.lineWidth=5;c.stroke();c.strokeStyle='rgba(0,0,0,.5)';c.lineWidth=2.5}
 c.fillStyle='#0c0f13';c.beginPath();c.ellipse(X(0),Y(-.80),7,18,0,0,7);c.fill();return tex(c,1)}
const GS={};let ORT=null;
function parts(ben){PLAKA=ben?BEN:'34 TR 2210';if(GS[PLAKA])return GS[PLAKA];let G;const [sm,se]=side(),[rm,re]=rear(false),[,rb]=rear(true),[fm,fe]=front();const [bs,br,bf]=kabart();G={bs,br,bf,body:ORT?ORT.body:loft(),sm,se,rm,re,rb,fm,fe,tm:top()};
 const rc=cv(256,256);rc.fillStyle='#0b0c0e';rc.fillRect(0,0,256,256);rc.translate(128,128);rc.fillStyle='#17191d';rc.beginPath();rc.arc(0,0,98,0,7);rc.fill();rc.strokeStyle='#d3dae0';rc.lineWidth=7;rc.beginPath();rc.arc(0,0,95,0,7);rc.stroke();
 for(let i=0;i<5;i++){rc.save();rc.rotate(i*Math.PI*2/5);for(const k of [-1,1]){rc.beginPath();rc.moveTo(k*4,-14);rc.lineTo(k*20,-92);rc.lineTo(k*36,-88);rc.lineTo(k*13,-10);rc.closePath();const g=rc.createLinearGradient(0,-90,0,0);g.addColorStop(0,'#e9eef2');g.addColorStop(1,'#8b949c');rc.fillStyle=g;rc.fill()}rc.restore()}
 rc.fillStyle='#aab3ba';rc.beginPath();rc.arc(0,0,17,0,7);rc.fill();rc.fillStyle='#15181c';rc.beginPath();rc.arc(0,0,11,0,7);rc.fill();G.rim=tex(rc,1);
 G.tire=new T.CylinderGeometry(WR,WR,.215,36,1,true).rotateZ(Math.PI/2);G.disc=new T.CircleGeometry(WR,36);
 const sh=cv(128,256),sg=sh.createRadialGradient(64,64,4,64,64,62);sg.addColorStop(0,'rgba(0,0,0,.92)');sg.addColorStop(.55,'rgba(0,0,0,.7)');sg.addColorStop(1,'rgba(0,0,0,0)');sh.scale(1,2);sh.fillStyle=sg;sh.fillRect(0,0,128,128);G.shadow=tex(sh,1);
 ORT||=G;return GS[PLAKA]=G}
function jant(){const l=[],b=new T.CylinderGeometry(WR-.045,WR-.045,.19,40,1,true).rotateZ(Math.PI/2);l.push(b.toNonIndexed());
 for(let i=0;i<5;i++)for(const k of [-1,1]){const a=new T.BoxGeometry(.028,.225,.026,1,3,1),p=a.attributes.position;for(let j=0;j<p.count;j++){const y=p.getY(j)+.1125,t=y/.225;p.setY(j,y+.045);p.setX(j,p.getX(j)*1+.030-.034*(t-.35)*(t-.35)*2.2);p.setZ(j,p.getZ(j)*(1.15-.25*t)+k*(.013+.040*t))}a.rotateX(i*Math.PI*2/5);l.push(a.toNonIndexed())}
 l.push(new T.CylinderGeometry(.052,.060,.05,20).rotateZ(Math.PI/2).translate(.018,0,0).toNonIndexed(),new T.TorusGeometry(WR-.052,.013,8,44).rotateY(Math.PI/2).translate(.088,0,0).toNonIndexed());
 for(const q of l)q.computeVertexNormals();return mergeGeometries(l)}
export function paint(color,o={}){const g=parts(o.ben);
 const m=new T.MeshPhysicalMaterial({color,metalness:new T.Color(color).getHSL({}).l>.7?.08:.35,roughness:.34,clearcoat:1,clearcoatRoughness:.03,envMapIntensity:o.env??1.15,side:T.DoubleSide});
 const u=m.userData.u={sm:{value:g.sm},se:{value:g.se},rm:{value:g.rm},re:{value:g.re},rb:{value:g.rb},fm:{value:g.fm},fe:{value:g.fe},tm:{value:g.tm},bs:{value:g.bs},br:{value:g.br},bf:{value:g.bf},brake:{value:0},lamp:{value:o.lamp??1}};
 m.onBeforeCompile=s=>{Object.assign(s.uniforms,u);
  s.vertexShader=s.vertexShader.replace('#include <common>','#include <common>\nvarying vec3 vP;varying vec3 vO;varying vec3 eX,eY,eZ;').replace('#include <begin_vertex>','#include <begin_vertex>\nvP=position;vO=normal;eX=normalMatrix*vec3(1.,0.,0.);eY=normalMatrix*vec3(0.,1.,0.);eZ=normalMatrix*vec3(0.,0.,1.);');
  s.fragmentShader=s.fragmentShader.replace('#include <common>','#include <common>\nvarying vec3 vP;varying vec3 vO;uniform sampler2D sm,se,rm,re,rb,fm,fe,tm,bs,br,bf;varying vec3 eX,eY,eZ;vec3 yk;uniform float brake,lamp;vec4 art;vec3 glow;')
  .replace('#include <map_fragment>',`
   float wz=min(length(vec2(vP.z-1.375,vP.y-.325)),length(vec2(vP.z+1.325,vP.y-.325)));
   if(wz<.375&&abs(vP.x)>.5&&vP.y<.80)discard;
   vec3 n=normalize(vO);vec2 us=vec2((vP.z+2.4)/4.8,vP.y/1.5),ur=vec2((vP.x+.95)/1.9,(vP.y-.1)/1.4),ut=vec2((vP.x+.95)/1.9,1.-(2.4-vP.z)/4.8);
   vec4 aS=texture2D(sm,us),aT=texture2D(tm,ut);vec3 gS=texture2D(se,us).rgb;
   bool bk=vP.z<0.;if(bk)ur.x=1.-ur.x;vec4 aE=bk?texture2D(rm,ur):texture2D(fm,ur);vec3 gE=bk?mix(texture2D(re,ur).rgb,texture2D(rb,ur).rgb,brake):texture2D(fe,ur).rgb;
   float kE=smoothstep(.45,.6,abs(n.z))*step(n.y,.62)*step(1.72,abs(vP.z)),kS=smoothstep(.42,.56,abs(n.x));
   {vec2 q=(texture2D(bs,us).rg-.5)*30.*kS*(1.-kE),w2=((bk?texture2D(br,ur).rg:texture2D(bf,ur).rg)-.5)*30.*kE;yk=eZ*q.x+eY*(q.y+w2.y)+eX*w2.x*(bk?-1.:1.);}art=mix(aT,aS,kS);glow=mix(vec3(0.),gS,kS);art=mix(art,aE,kE);glow=mix(glow,gE,kE);
   if(!gl_FrontFacing){art=vec4(.012,.012,.014,1.);glow=vec3(0.);}
   if(wz<.400&&abs(vP.x)>.6&&vP.y<.80)art=vec4(.01,.01,.012,1.);
   diffuseColor.rgb=mix(diffuseColor.rgb,art.rgb/max(art.a,.001),art.a);`)
  .replace('#include <roughnessmap_fragment>','float roughnessFactor=mix(roughness,.10,art.a);').replace('#include <metalnessmap_fragment>','float metalnessFactor=mix(metalness,.0,art.a);')
  .replace('#include <normal_fragment_maps>',`#include <normal_fragment_maps>
if(gl_FrontFacing)normal=normalize(normal-yk*.014);
nonPerturbedNormal=normal;`).replace('#include <lights_physical_fragment>','#include <lights_physical_fragment>\nmaterial.clearcoat*=mix(1.,.30,art.a);').replace('#include <emissivemap_fragment>','totalEmissiveRadiance+=glow*glow*lamp*(vP.z<0.?3.2:5.);')};
 return m}
export function car(color,o={}){const g=parts(o.ben),c=new T.Group(),m=paint(color,o),body=new T.Mesh(g.body,m);body.castShadow=true;const tilt=new T.Group();tilt.add(body);c.add(tilt);c.userData={mat:m,tilt,wheels:[],u:m.userData.u};
 const dark=new T.MeshStandardMaterial({color:0x07080a,roughness:.9}),well=new T.Mesh(new T.BoxGeometry(1.44,.46,3.3),dark);well.position.y=.48;tilt.add(well);
 const mir=new T.SphereGeometry(.11,16,12);mir.scale(1.05,.68,.75);for(const k of [1,-1]){const q=new T.Mesh(mir,new T.MeshPhysicalMaterial({color,metalness:.5,roughness:.3,clearcoat:1}));q.position.set(.985*k,.985,.70);tilt.add(q);const a=new T.Mesh(new T.BoxGeometry(.16,.03,.07),dark);a.position.set(.88*k,.955,.72);tilt.add(a)}
 const tm=new T.MeshStandardMaterial({color:0x111214,roughness:.85}),jm=new T.MeshStandardMaterial({color:0xd5dbe0,metalness:.45,roughness:.32,side:T.DoubleSide,envMapIntensity:1.3}),fm=new T.MeshStandardMaterial({color:0x6c7278,metalness:.8,roughness:.45});
 for(const z of WZ)for(const k of [1,-1]){const w=new T.Group(),s=new T.Group();s.add(new T.Mesh(g.tire,tm));const d=new T.Mesh(g.jt||=jant(),jm);d.position.x=.02*k;if(k<0)d.rotation.y=Math.PI;s.add(d);const f1=new T.Mesh(g.fr||=new T.CylinderGeometry(.165,.165,.02,32).rotateZ(Math.PI/2),fm);f1.position.x=-.02*k;s.add(f1);const ic=new T.Mesh(g.ic||=new T.CircleGeometry(WR-.04,32),dark);ic.rotation.y=k*Math.PI/2;ic.position.x=-.05*k;s.add(ic);const r=new T.Mesh(new T.TorusGeometry(WR-.03,.032,10,36).rotateY(Math.PI/2),tm);r.position.x=.092*k;s.add(r);w.add(s);w.position.set(.775*k,WR,z);c.add(w);c.userData.wheels.push({w,s,f:z>0})}
 const s=new T.Mesh(new T.PlaneGeometry(2.7,5.9),new T.MeshBasicMaterial({map:g.shadow,transparent:true,depthWrite:false,opacity:o.shadow??.8}));s.rotation.x=-Math.PI/2;s.position.y=.014;s.renderOrder=2;c.add(s);
 return c}
