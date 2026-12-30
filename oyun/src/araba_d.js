import * as T from 'three';
import {mergeGeometries} from 'three/addons/utils/BufferGeometryUtils.js';
// E210 sedan ölçüleri: 4,63 × 1,78 × 1,435 m, dingil 2,70 m. Ön +z.
export const WZ=[1.375,-1.325], WR=.325;
const Z=[-2.315,-2.29,-2.2,-2.0,-1.72,-1.35,-1.0,-.6,-.15,.25,.6,.95,1.3,1.7,2.0,2.17,2.28,2.315];
const tab={
 top:[.93,.985,1.035,1.05,1.075,1.215,1.345,1.42,1.435,1.40,1.235,1.02,.955,.89,.82,.755,.69,.64],
 belt:[.90,.95,.985,.995,1.0,.985,.97,.955,.94,.93,.925,.925,.905,.855,.79,.725,.665,.62],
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
 const caps=[];for(const e of [0,zs.length-1]){const p=[],n=[],ix=[],o=e*full,s=e?1:-1;p.push(0,.62,zs[e]+s*.012);n.push(0,0,s);
  for(let i=0;i<full;i++){p.push(pos[(o+i)*3],pos[(o+i)*3+1],zs[e]);n.push(0,.05,s)}
  for(let i=1;i<full;i++)e?ix.push(0,i+1,i):ix.push(0,i,i+1);e?ix.push(0,1,full):ix.push(0,full,1);
  const c=new T.BufferGeometry();c.setAttribute('position',new T.Float32BufferAttribute(p,3));c.setAttribute('normal',new T.Float32BufferAttribute(n,3));c.setIndex(ix);caps.push(c)}
 return mergeGeometries([g,...caps])}
const cv=(w,h)=>{const c=document.createElement('canvas');c.width=w;c.height=h;return c.getContext('2d')};
const tex=(c,srgb)=>{const t=new T.CanvasTexture(c.canvas);t.anisotropy=8;t.colorSpace=srgb?T.SRGBColorSpace:T.NoColorSpace;t.generateMipmaps=true;t.minFilter=T.LinearMipmapLinearFilter;return t};
function poly(c,p,fill,stroke,w){c.beginPath();p.forEach((q,i)=>i?c.lineTo(q[0],q[1]):c.moveTo(q[0],q[1]));c.closePath();if(fill){c.fillStyle=fill;c.fill()}if(stroke){c.strokeStyle=stroke;c.lineWidth=w;c.stroke()}}
function curve(c,p,close){c.beginPath();const n=p.length;c.moveTo((p[0][0]+p[n-1][0])/2,(p[0][1]+p[n-1][1])/2);for(let i=0;i<n;i++){const a=p[i],b=p[(i+1)%n];c.quadraticCurveTo(a[0],a[1],(a[0]+b[0])/2,(a[1]+b[1])/2)}c.closePath()}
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
 poly(c,q([[.95,.245],[-.95,.245],[-.95,.17],[.95,.17]]),TR);
 // far ve stop yana dolanır
 poly(c,q([[2.4,.735],[2.12,.765],[1.80,.80],[1.90,.745],[2.10,.70],[2.4,.665]]),'#0b0f14');e.strokeStyle='#dfeaff';e.lineWidth=7;e.beginPath();e.moveTo(X(1.86),Y(.782));e.lineTo(X(2.4),Y(.722));e.stroke();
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
 plate(c,.725,'34 YLD 210');c.fillStyle='#d7dde3';c.font='italic 700 26px Arial';c.textAlign='left';c.fillText('COROLLA',RX(-.545),RY(.775));c.textAlign='right';c.fillText('HYBRID',RX(.545),RY(.775));
 poly(c,[[RX(-.80),RY(.40)],[RX(.80),RY(.40)],[RX(.68),RY(.20)],[RX(-.68),RY(.20)]],TR);line(c,[[-.62,.335],[.62,.335]],'#8a949d',5,0);both(c,[[.50,.30],[.64,.31],[.62,.25],[.51,.25]],'#c8d0d6');both(c,[[.52,.295],[.625,.30],[.608,.26],[.53,.26]],'#05070a');
 both(c,[[.70,.47],[.86,.50],[.86,.465],[.71,.44]],'#6d0a0e');line(e,[[.72,.457],[.85,.483]],'#5a0508',6);line(c,[[.95,.62],[.80,.60],[.62,.53],[0,.525]],'rgba(0,0,0,.35)',3);
 e.fillStyle=brake?'#ff3030':'#2a0406';e.fillRect(RX(-.13),RY(1.315),RX(.26)-RX(0),6);
 return [tex(c,1),tex(e,1)]}
function front(){const c=cv(RW,RH),e=cv(RW,RH);e.fillStyle='#000';e.fillRect(0,0,RW,RH);
 both(c,[[.24,.70],[.60,.735],[.95,.80],[.95,.70],[.72,.655],[.40,.655]],'#0a0e13');line(e,[[.34,.688],[.66,.715],[.95,.765]],'#e9f1ff',10);for(const k of [1,-1])for(const x of [.56,.70]){const g=e.createRadialGradient(RX(x*k),RY(.69),2,RX(x*k),RY(.69),24);g.addColorStop(0,'#fff');g.addColorStop(1,'rgba(180,210,255,0)');e.fillStyle=g;e.fillRect(RX(x*k)-30,RY(.69)-30,60,60)}
 line(c,[[0,.665],[.26,.672]],'#cfd6dc',9);
 const g=[[-.46,.60],[.46,.60],[.66,.30],[.58,.235],[-.58,.235],[-.66,.30]].map(p=>[RX(p[0]),RY(p[1])]);poly(c,g,'#080a0d','#2b3036',6);c.save();poly(c,g);c.clip();c.strokeStyle='#2a3036';c.lineWidth=3;for(let y=.24;y<.62;y+=.034){c.beginPath();c.moveTo(0,RY(y));c.lineTo(RW,RY(y));c.stroke()}c.restore();plate(c,.40,'34 YLD 210');
 both(c,[[.70,.50],[.86,.56],[.86,.30],[.74,.28]],TR);line(e,[[.76,.46],[.84,.50]],'#c8d8f0',6);
 return [tex(c,1),tex(e,1)]}
// üst: ön cam, tavan, arka cam. x=(x+.95)/1.9, y=(2.4-z)/4.8
function top(){const W=512,H=1300,c=cv(W,H),X=x=>(x+.95)/1.9*W,Y=z=>(2.4-z)/4.8*H,p=a=>[...a.map(q=>[X(q[0]),Y(q[1])]),...a.slice().reverse().map(q=>[X(-q[0]),Y(q[1])])];
 poly(c,p([[.735,.985],[.60,.60],[.525,.24]]),TR);poly(c,p([[.70,.945],[.575,.60],[.50,.265]]),GL);poly(c,p([[.52,-.90],[.565,-1.2],[.65,-1.70]]),TR);poly(c,p([[.49,-.925],[.535,-1.2],[.615,-1.67]]),GL);
 c.strokeStyle='rgba(0,0,0,.5)';c.lineWidth=2.5;for(const k of [1,-1]){c.beginPath();c.moveTo(X(.52*k),Y(1.0));c.lineTo(X(.60*k),Y(1.5));c.lineTo(X(.50*k),Y(2.12));c.stroke();c.beginPath();c.moveTo(X(.60*k),Y(-1.76));c.lineTo(X(.58*k),Y(-2.24));c.stroke();c.beginPath();c.moveTo(X(.50*k),Y(.2));c.lineTo(X(.505*k),Y(-.9));c.strokeStyle='#0b0d10';c.lineWidth=5;c.stroke();c.strokeStyle='rgba(0,0,0,.5)';c.lineWidth=2.5}
 c.fillStyle='#0c0f13';c.beginPath();c.ellipse(X(0),Y(-.80),7,18,0,0,7);c.fill();return tex(c,1)}
let G=null;
function parts(){if(G)return G;const [sm,se]=side(),[rm,re]=rear(false),[,rb]=rear(true),[fm,fe]=front();G={body:loft(),sm,se,rm,re,rb,fm,fe,tm:top()};
 const rc=cv(256,256);rc.fillStyle='#0b0c0e';rc.fillRect(0,0,256,256);rc.translate(128,128);rc.fillStyle='#17191d';rc.beginPath();rc.arc(0,0,98,0,7);rc.fill();rc.strokeStyle='#d3dae0';rc.lineWidth=7;rc.beginPath();rc.arc(0,0,95,0,7);rc.stroke();
 for(let i=0;i<5;i++){rc.save();rc.rotate(i*Math.PI*2/5);for(const k of [-1,1]){rc.beginPath();rc.moveTo(k*4,-14);rc.lineTo(k*20,-92);rc.lineTo(k*36,-88);rc.lineTo(k*13,-10);rc.closePath();const g=rc.createLinearGradient(0,-90,0,0);g.addColorStop(0,'#e9eef2');g.addColorStop(1,'#8b949c');rc.fillStyle=g;rc.fill()}rc.restore()}
 rc.fillStyle='#aab3ba';rc.beginPath();rc.arc(0,0,17,0,7);rc.fill();rc.fillStyle='#15181c';rc.beginPath();rc.arc(0,0,11,0,7);rc.fill();G.rim=tex(rc,1);
 G.tire=new T.CylinderGeometry(WR,WR,.215,36,1,true).rotateZ(Math.PI/2);G.disc=new T.CircleGeometry(WR,36);
 const sh=cv(128,256),sg=sh.createRadialGradient(64,64,4,64,64,62);sg.addColorStop(0,'rgba(0,0,0,.92)');sg.addColorStop(.55,'rgba(0,0,0,.7)');sg.addColorStop(1,'rgba(0,0,0,0)');sh.scale(1,2);sh.fillStyle=sg;sh.fillRect(0,0,128,128);G.shadow=tex(sh,1);
 return G}
export function paint(color,o={}){const g=parts();
 const m=new T.MeshPhysicalMaterial({color,metalness:.55,roughness:.36,clearcoat:1,clearcoatRoughness:.05,envMapIntensity:o.env??1,side:T.DoubleSide});
 const u=m.userData.u={sm:{value:g.sm},se:{value:g.se},rm:{value:g.rm},re:{value:g.re},rb:{value:g.rb},fm:{value:g.fm},fe:{value:g.fe},tm:{value:g.tm},brake:{value:0},lamp:{value:o.lamp??1}};
 m.onBeforeCompile=s=>{Object.assign(s.uniforms,u);
  s.vertexShader=s.vertexShader.replace('#include <common>','#include <common>\nvarying vec3 vP;varying vec3 vO;').replace('#include <begin_vertex>','#include <begin_vertex>\nvP=position;vO=normal;');
  s.fragmentShader=s.fragmentShader.replace('#include <common>','#include <common>\nvarying vec3 vP;varying vec3 vO;uniform sampler2D sm,se,rm,re,rb,fm,fe,tm;uniform float brake,lamp;vec4 art;vec3 glow;vec3 totalEmissiveRadianceX;')
  .replace('#include <map_fragment>',`
   float wz=min(length(vec2(vP.z-1.375,vP.y-.325)),length(vec2(vP.z+1.325,vP.y-.325)));
   if(wz<.375&&abs(vP.x)>.5&&vP.y<.80)discard;
   vec3 n=normalize(vO);vec2 us=vec2((vP.z+2.4)/4.8,vP.y/1.5),ur=vec2((vP.x+.95)/1.9,(vP.y-.1)/1.4),ut=vec2((vP.x+.95)/1.9,1.-(2.4-vP.z)/4.8);
   vec4 aS=texture2D(sm,us),aT=texture2D(tm,ut);vec3 gS=texture2D(se,us).rgb;
   bool bk=vP.z<0.;vec4 aE=bk?texture2D(rm,ur):texture2D(fm,ur);vec3 gE=bk?mix(texture2D(re,ur).rgb,texture2D(rb,ur).rgb,brake):texture2D(fe,ur).rgb;
   float kE=smoothstep(.45,.6,abs(n.z))*step(n.y,.62)*step(1.98,abs(vP.z)),kS=smoothstep(.42,.56,abs(n.x));
   art=mix(aT,aS,kS);glow=mix(vec3(0.),gS,kS);art=mix(art,aE,kE);glow=mix(glow,gE,kE);
   if(!gl_FrontFacing){art=vec4(.012,.012,.014,1.);glow=vec3(0.);}
   if(wz<.400&&abs(vP.x)>.6&&vP.y<.80)art=vec4(.01,.01,.012,1.);
   totalEmissiveRadianceX=vec3(kE,art.a,abs(n.z));`)
  .replace('#include <roughnessmap_fragment>','float roughnessFactor=mix(roughness,.10,art.a);').replace('#include <metalnessmap_fragment>','float metalnessFactor=mix(metalness,.0,art.a);')
  .replace('#include <emissivemap_fragment>','totalEmissiveRadiance=totalEmissiveRadianceX;diffuseColor.rgb*=0.;glow*=0.;totalEmissiveRadiance+=glow*glow*lamp*(vP.z<0.?3.2:5.);')};
 return m}
export function car(color,o={}){const g=parts(),c=new T.Group(),m=paint(color,o),body=new T.Mesh(g.body,m);body.castShadow=true;const tilt=new T.Group();tilt.add(body);c.add(tilt);c.userData={mat:m,tilt,wheels:[],u:m.userData.u};
 const dark=new T.MeshStandardMaterial({color:0x07080a,roughness:.9}),well=new T.Mesh(new T.BoxGeometry(1.5,.5,3.9),dark);well.position.y=.48;tilt.add(well);
 const mir=new T.SphereGeometry(.11,16,12);mir.scale(1.05,.68,.75);for(const k of [1,-1]){const q=new T.Mesh(mir,new T.MeshPhysicalMaterial({color,metalness:.5,roughness:.3,clearcoat:1}));q.position.set(.985*k,.985,.70);tilt.add(q);const a=new T.Mesh(new T.BoxGeometry(.16,.03,.07),dark);a.position.set(.88*k,.955,.72);tilt.add(a)}
 const tm=new T.MeshStandardMaterial({color:0x111214,roughness:.85}),rm=new T.MeshStandardMaterial({map:g.rim,metalness:.6,roughness:.35});
 for(const z of WZ)for(const k of [1,-1]){const w=new T.Group(),s=new T.Group();s.add(new T.Mesh(g.tire,tm));const d=new T.Mesh(g.disc,rm);d.rotation.y=k*Math.PI/2;d.position.x=.1*k;s.add(d);const r=new T.Mesh(new T.TorusGeometry(WR-.03,.032,10,36).rotateY(Math.PI/2),tm);r.position.x=.092*k;s.add(r);w.add(s);w.position.set(.775*k,WR,z);c.add(w);c.userData.wheels.push({w,s,f:z>0})}
 const s=new T.Mesh(new T.PlaneGeometry(2.7,5.9),new T.MeshBasicMaterial({map:g.shadow,transparent:true,depthWrite:false,opacity:o.shadow??.8}));s.rotation.x=-Math.PI/2;s.position.y=.014;s.renderOrder=2;c.add(s);
 return c}
