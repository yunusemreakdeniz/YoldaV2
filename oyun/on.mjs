// Ön tampon: modeldeki Amerikan önü yerine Türkiye'deki sedanın önü. Yüzey, eski tamponun biçiminden çıkarılır (yalnız kendi çizimimiz).
const A=.008,NX=110,Y0=.196,NY=62,sm=(a,b,v)=>{v=Math.min(1,Math.max(0,(v-a)/(b-a)));return v*v*(3-2*v)},lin=(p,v)=>{for(let i=1;i<p.length;i++)if(v<=p[i][0]){const a=p[i-1],b=p[i],k=(v-a[0])/(b[0]-a[0]);return a[1]+(b[1]-a[1])*Math.max(0,k)}return p.at(-1)[1]};
const UST=[[0,.622],[.10,.622],[.25,.626],[.36,.634],[.44,.641],[.50,.637],[.66,.617],[.75,.604],[.80,.607],[.90,.63]];// derinin üst kenarı: bandın ve farın altı
export function onYap(P){
 // 1) eski tamponun önden yüksekliği
 const z=new Float64Array(NX*NY).fill(-9),boya=P.filter(p=>p.ad==='Carro_Pintura'),I=(i,j)=>j*NX+i;
 for(const p of boya)for(const yon of [1,-1])for(let t=0;t<p.ix.length;t+=3){const v=[0,1,2].map(e=>{const j=p.ix[t+e]*3;return[p.pos[j]*yon/A,(p.pos[j+1]-Y0)/A,p.pos[j+2]]});if(v[0][2]<1.4)continue;const D=(v[1][0]-v[0][0])*(v[2][1]-v[0][1])-(v[2][0]-v[0][0])*(v[1][1]-v[0][1]);if(Math.abs(D)<1e-9)continue;
  for(let j=Math.max(0,Math.ceil(Math.min(v[0][1],v[1][1],v[2][1])));j<=Math.min(NY-1,Math.max(v[0][1],v[1][1],v[2][1]));j++)for(let i=Math.max(0,Math.ceil(Math.min(v[0][0],v[1][0],v[2][0])));i<=Math.min(NX-1,Math.max(v[0][0],v[1][0],v[2][0]));i++){const a=((v[1][0]-i)*(v[2][1]-j)-(v[2][0]-i)*(v[1][1]-j))/D,b=((v[2][0]-i)*(v[0][1]-j)-(v[0][0]-i)*(v[2][1]-j))/D,c=1-a-b;if(a<-1e-6||b<-1e-6||c<-1e-6)continue;z[I(i,j)]=Math.max(z[I(i,j)],a*v[0][2]+b*v[1][2]+c*v[2][2])}}
 const ESKI=[[.2,.66],[.27,.665],[.33,.65],[.5,.52],[.585,.45]],gec=new Uint8Array(NX*NY);
 for(let j=0;j<NY;j++)for(let i=0;i<NX;i++){const x=i*A,y=Y0+j*A;let ok=z[I(i,j)]>1.5;if(y>.226&&y<.60&&x<lin(ESKI,y)+.03)ok=0;if(x<.13&&y>.53)ok=0;if(x>.66&&x<.86&&y<.40)ok=0;if(x>.62&&x<.82&&y>.555)ok=0;if(y>lin(UST,x)-.004)ok=0;if(x>.855)ok=z[I(i,j)]>1.5&&(x>.872||y>.38);gec[I(i,j)]=ok?1:0}
 const y0=j=>Y0+j*A,wg=new Float64Array(NX*NY),hed=z.slice();{const jA=Math.round((.222-Y0)/A);for(let i=0;i<NX;i++){const x=i*A,yu=x<.15?.65:.606,jB=Math.round((yu-Y0)/A);let a=z[I(i,jA)],b=x<.15?z[I(20,Math.round((.606-Y0)/A))]+.006*(1-(x/.16)**2):z[I(i,Math.round((.606-Y0)/A))];for(let j=0;j<NY;j++){const k=I(i,j);if(gec[k])wg[k]=x>.80?1:.12;else if(j>=jA&&j<=jB&&x<.60&&a>1.5&&b>1.5){const t=(j-jA)/(jB-jA);hed[k]=a+(b-a)*t+.022*4*t*(1-t);wg[k]=.0006}else if(x>.60&&y0(j)<.41){const c=z[I(i,Math.round((.43-Y0)/A))];if(c>1.5){hed[k]=c+.004;wg[k]=.004}}}}}
 // 2) ince plaka dolgusu (LᵀL + ağırlık), eşlenik gradyan; x=0 bakışık
 const coz=(w,h,ny)=>{const n=NX*ny,L=(u,o)=>{for(let j=0;j<ny;j++)for(let i=0;i<NX;i++){const k=I(i,j);let s=0;if(i===0)s+=2*(u[k+1]-u[k]);else if(i<NX-1)s+=u[k-1]+u[k+1]-2*u[k];if(j>0&&j<ny-1)s+=u[k-NX]+u[k+NX]-2*u[k];o[k]=s}return o},LT=(u,o)=>{o.fill(0);for(let j=0;j<ny;j++)for(let i=0;i<NX;i++){const k=I(i,j),q=u[k];if(i===0){o[k+1]+=2*q;o[k]-=2*q}else if(i<NX-1){o[k-1]+=q;o[k+1]+=q;o[k]-=2*q}if(j>0&&j<ny-1){o[k-NX]+=q;o[k+NX]+=q;o[k]-=2*q}}return o};
 const t1=new Float64Array(n),ap=(u,o)=>{L(u,t1);LT(t1,o);for(let k=0;k<n;k++)o[k]+=w[k]*u[k]+1e-9*u[k];return o};const u=new Float64Array(n),r=new Float64Array(n),q=new Float64Array(n);for(let k=0;k<n;k++){u[k]=w[k]?h[k]:2.0}ap(u,q);for(let k=0;k<n;k++)r[k]=w[k]*h[k]-q[k];const p=r.slice();let rr=r.reduce((a,b)=>a+b*b,0);for(let it=0;it<9000&&rr>1e-13;it++){ap(p,q);let pq=0;for(let k=0;k<n;k++)pq+=p[k]*q[k];const al=rr/pq;let r2=0;for(let k=0;k<n;k++){u[k]+=al*p[k];r[k]-=al*q[k];r2+=r[k]*r[k]}const be=r2/rr;rr=r2;for(let k=0;k<n;k++)p[k]=r[k]+be*p[k]}
 return u},u=coz(wg,hed,NY),n=NX*NY;
 let sap=0;for(let k=0;k<n;k++)if(gec[k])sap=Math.max(sap,Math.abs(u[k]-z[k]));console.log('on dolgu sapma',sap.toFixed(4));
 const cr=(a,b,c,d,t)=>b+.5*t*(c-a+t*(2*a-5*b+4*c-d+t*(3*(b-c)+d-a)));const ara=(u,y0f,ny)=>{const at=(i,j)=>u[I(Math.min(NX-1,Math.abs(i)),Math.min(ny-1,Math.max(0,j)))],g=(x,y)=>{x=Math.abs(x)/A;y=(y-y0f)/A;const i=Math.floor(x),j=Math.floor(y),f=x-i,g=y-j,s=[];for(let e=-1;e<3;e++)s.push(cr(at(i-1,j+e),at(i,j+e),at(i+1,j+e),at(i+2,j+e),f));return cr(...s,g)};return g};const H=ara(u,Y0,NY);
 // yay uzunluğu: yanlarda kalan biçimler önden değil, yüzeyde ölçülür
 const yeni={},par=g=>yeni[g]||={pos:[],nor:[],ix:[]};
 const yum=(p,k=2,kapali=1)=>{for(;k--;){const o=[];if(!kapali)o.push(p[0]);for(let i=0;i<p.length-(kapali?0:1);i++){const a=p[i],b=p[(i+1)%p.length];o.push(a.map((v,e)=>v*.75+b[e]*.25),a.map((v,e)=>v*.25+b[e]*.75))}if(!kapali)o.push(p.at(-1));p=o}return p};
 const cok=p=>(x,y)=>{let d=1e9,ic=0;for(let i=0,j=p.length-1;i<p.length;j=i++){const a=p[j],b=p[i],ex=b[0]-a[0],ey=b[1]-a[1],w=Math.min(1,Math.max(0,((x-a[0])*ex+(y-a[1])*ey)/(ex*ex+ey*ey)));d=Math.min(d,Math.hypot(x-a[0]-ex*w,y-a[1]-ey*w));if((a[1]>y)!==(b[1]>y)&&x<(b[0]-a[0])*(y-a[1])/(b[1]-a[1])+a[0])ic^=1}return ic?d:-d};
 const arac=(H,yr)=>{
 const yay=[0];for(let i=1;i<=NX;i++)yay.push(yay[i-1]+Math.hypot(A,H(i*A,yr)-H((i-1)*A,yr)));const s=x=>{x=Math.abs(x)/A;const i=Math.min(NX-1,Math.floor(x));return yay[i]+(yay[i+1]-yay[i])*(x-i)};
 const cizgi=p=>{p=yum(p,3,0).map(v=>[s(v[0]),v[1],v[2]]);return (x,y)=>{const X=s(x);let e=-1e9;for(let i=1;i<p.length;i++){const a=p[i-1],b=p[i],ex=b[0]-a[0],ey=b[1]-a[1],w=Math.min(1,Math.max(0,((X-a[0])*ex+(y-a[1])*ey)/(ex*ex+ey*ey)));e=Math.max(e,(a[2]+(b[2]-a[2])*w)/2-Math.hypot(X-a[0]-ex*w,y-a[1]-ey*w))}return e}};
 const kon=(x,y,o)=>{const e=.002,hx=(H(x+e,y)-H(x-e,y))/2/e,hy=(H(x,y+e)-H(x,y-e))/2/e,l=Math.hypot(hx,hy,1),d=o(x,y);return[x-hx/l*d,y-hy/l*d,H(x,y)+d/l]};
 const nor=(x,y,o)=>{const e=.0025,a=kon(x+e,y,o),b=kon(x-e,y,o),c=kon(x,y+e,o),d=kon(x,y-e,o),p=[a[0]-b[0],a[1]-b[1],a[2]-b[2]],q=[c[0]-d[0],c[1]-d[1],c[2]-d[2]],m=[p[1]*q[2]-p[2]*q[1],p[2]*q[0]-p[0]*q[2],p[0]*q[1]-p[1]*q[0]],l=Math.hypot(...m)||1;return m.map(v=>v/l)};
 const kes=(g,x0,x1,y0,y1,adim,f,o)=>{const q=par(g),kx=Math.max(1,Math.round((x1-x0)/adim)),ky=Math.max(1,Math.round((y1-y0)/adim)),D=[],ek=new Map(),P2=(i,j)=>[x0+(x1-x0)*i/kx,y0+(y1-y0)*j/ky];for(let j=0;j<=ky;j++)for(let i=0;i<=kx;i++)D.push(f(...P2(i,j)));
  const vt=(x,y)=>{const k=Math.round(x*2e5)+','+Math.round(y*2e5);let v=ek.get(k);if(v==null){v=q.pos.length/3;ek.set(k,v);q.pos.push(...kon(x,y,o));q.nor.push(...nor(x,y,o))}return v};
  const uc=(a,b,c)=>{const v=[a,b,c].map(([i,j])=>[...P2(i,j),D[j*(kx+1)+i]]),out=[];for(let e=0;e<3;e++){const m=v[e],w=v[(e+1)%3];if(m[2]>0)out.push(m);if((m[2]>0)!==(w[2]>0)){const t=m[2]/(m[2]-w[2]);out.push([m[0]+(w[0]-m[0])*t,m[1]+(w[1]-m[1])*t])}}for(let e=2;e<out.length;e++){const t=[out[0],out[e-1],out[e]].map(v=>vt(v[0],v[1]));if(t[0]!==t[1]&&t[1]!==t[2]&&t[0]!==t[2])q.ix.push(...t)}};
  for(let j=0;j<ky;j++)for(let i=0;i<kx;i++)if((i+j)&1){uc([i,j],[i+1,j],[i+1,j+1]);uc([i,j],[i+1,j+1],[i,j+1])}else{uc([i,j],[i+1,j],[i,j+1]);uc([i+1,j],[i+1,j+1],[i,j+1])}};
 const sx=v=>{let a=0,b=NX*A;for(let i=0;i<26;i++){const m=(a+b)/2;s(m)<v?a=m:b=m}return(a+b)/2};
 const sup=(g,yol,N,M,ust,dip,yuz)=>{const p=yum(yol,3,0).map(v=>[s(v[0]),v[1],v[2]]),u=[0];for(let i=1;i<p.length;i++)u.push(u[i-1]+Math.hypot(p[i][0]-p[i-1][0],p[i][1]-p[i-1][1]));const al=t=>{let i=1;while(i<p.length-1&&u[i]<t)i++;const k=Math.min(1,Math.max(0,(t-u[i-1])/(u[i]-u[i-1]||1)));return p[i].map((v,e)=>p[i-1][e]+(v-p[i-1][e])*k)};
  for(const yon of [1,-1]){const q=par(g),v0=q.pos.length/3,S=[];for(let i=0;i<=N;i++){const t=u.at(-1)*i/N,c=al(t),a=al(Math.max(0,t-.012)),b=al(Math.min(u.at(-1),t+.012)),l=Math.hypot(b[0]-a[0],b[1]-a[1]),nx=-(b[1]-a[1])/l,ny=(b[0]-a[0])/l;for(let j=0;j<=M;j++){const e=-1+2*j/M,h=dip+(ust-dip)*Math.sqrt(Math.max(0,1-Math.abs(e)**3)),w=c[2]/2*e,x=sx(c[0]+nx*w),y=c[1]+ny*w;S.push(kon(x,y,()=>yuz(x,y)+h))}}
   const Nn=S.map(()=>[0,0,0]),ix=[];for(let i=0;i<N;i++)for(let j=0;j<M;j++){const o=i*(M+1)+j;for(const t of [[o,o+1,o+M+2],[o,o+M+2,o+M+1]]){const [a,b,c]=t.map(k=>S[k]),e=b.map((v,k)=>v-a[k]),f=c.map((v,k)=>v-a[k]);let m=[e[1]*f[2]-e[2]*f[1],e[2]*f[0]-e[0]*f[2],e[0]*f[1]-e[1]*f[0]];const ters=m[2]<0;if(ters)m=m.map(v=>-v);for(const k of t)m.forEach((v,z)=>Nn[k][z]+=v);if((yon<0)!==ters)t.reverse();ix.push(...t.map(k=>k+v0))}}
   S.forEach((v,k)=>{const l=Math.hypot(...Nn[k])||1;q.pos.push(v[0]*yon,v[1],v[2]);q.nor.push(Nn[k][0]/l*yon,Nn[k][1]/l,Nn[k][2]/l)});q.ix.push(...ix)}};
 // yuvarlak parça: kutupsal ağ, kenarı pürüzsüz
 const disk=(g,k,mx,my,r0,r1,N,M,o)=>{const q=par(g),v0=q.pos.length/3,c=s(mx),nk=(R,t)=>kon(sx(c+R*Math.cos(t)),my+R*Math.sin(t),()=>o(R));for(let j=0;j<=M;j++)for(let i=0;i<=N;i++){const R=r0+(r1-r0)*j/M,t=i/N*2*Math.PI,e=r1*.02,p=nk(R,t),a=nk(R+e,t),b=nk(Math.max(1e-5,R-e),t),d=nk(Math.max(R,1e-4),t+.02),f=nk(Math.max(R,1e-4),t-.02),u=a.map((v,z)=>v-b[z]),w=d.map((v,z)=>v-f[z]);let m=[u[1]*w[2]-u[2]*w[1],u[2]*w[0]-u[0]*w[2],u[0]*w[1]-u[1]*w[0]];const l=Math.hypot(...m);m=l>1e-12?m.map(v=>v/l):[0,0,1];if(m[2]<0)m=m.map(v=>-v);q.pos.push(p[0]*k,p[1],p[2]);q.nor.push(m[0]*k,m[1],m[2]);if(j<M&&i<N){const z=v0+j*(N+1)+i,T=[[z,z+N+1,z+N+2],[z,z+N+2,z+1]];for(const t3 of T)q.ix.push(...(k>0?t3:t3.reverse()))}}};
 return{s,sx,cizgi,kon,nor,kes,sup,disk}};
 const {s,cizgi,kon,kes,sup,disk}=arac(H,.42);
 // 3) biçimler
 const ikiz=a=>[...a,...a.slice().reverse().map(v=>[-v[0],v[1]])],izP=ikiz([[.10,.538],[.36,.550],[.415,.548],[.45,.525],[.52,.44],[.60,.355],[.625,.315],[.612,.275],[.57,.250],[.45,.244],[.2,.238]]),IZ=cok(yum(izP,2));
 const CERp=[[.55,.548,.006],[.66,.560,.022],[.765,.566,.034],[.795,.545,.040],[.800,.46,.034],[.792,.36,.040],[.785,.285,.052],[.755,.246,.040],[.68,.243,.022],[.60,.238,.006]],KRp=[[.55,.555,.006],[.66,.571,.013],[.772,.581,.018],[.808,.553,.021],[.812,.46,.021],[.805,.36,.021],[.798,.275,.021],[.765,.229,.019],[.69,.227,.014],[.61,.229,.006]],KR=cizgi(KRp);
 const sisM=[.768,.300],SIS=(x,y)=>Math.hypot(s(x)-s(sisM[0]),y-sisM[1]);
 const CUK=cok(ikiz([[.075,.640],[.105,.640],[.20,.642],[.44,.662],[.44,.648],[.30,.631],[.17,.621],[.135,.612],[.108,.580],[.082,.557],[.03,.5535]]).slice()),LOGO=(x,y)=>Math.hypot(x/.083,(y-.622)/.0585);
 const KCp=[[.045,.5575,.004],[.078,.566,.007],[.100,.588,.0085],[.124,.625,.0085],[.150,.645,.008],[.26,.6585,.008],[.40,.683,.0075],[.505,.7055,.004]];
 // 4) yüzeyden parça kesme: ızgara üçgenleri biçimin sınırında tam çizgiden kırpılır
 // süpürme: yol boyunca bombeli şerit; uçlarda incelir, kenarları deriye gömülür
 // köşe çerçevesinin içi 14 mm içeride; ızgara ağzı hafif dışa kıvrık
 const icP=cok([[.45,.552],[.55,.553],[.66,.566],[.772,.574],[.803,.55],[.807,.46],[.80,.36],[.793,.275],[.762,.236],[.69,.232],[.60,.232],[.45,.232]].map(v=>[s(v[0]),v[1]]));
 const gom=(x,y)=>{const X=Math.abs(x);return X<.45?0:-.011*sm(-.002,.012,icP(s(x),y))*(1-sm(.02,.13,-KR(X,y)))},kenar=(x,y)=>Math.min(sm(.0,.012,lin(UST,Math.abs(x))-y),sm(.0,.014,y-.204));
 const deri=(x,y)=>-.003+kenar(x,y)*(.0042+(1-sm(.80,.838,Math.abs(x)))*(.0028+gom(x,y)-.004*(1-sm(0,.045,-IZ(x,y)))));
 kes('boya',-.60,.60,.204,.652,.0085,(x,y)=>Math.min(-IZ(x,y),lin(UST,Math.abs(x))-y,.006-CUK(x,y)),deri);
 const yn=y=>.850+.0135*(1-sm(.36,.42,y));kes('boya',-.8745,-.60,.204,.63,.0045,(x,y)=>Math.min(-IZ(x,y),lin(UST,-x)-y,yn(y)+x),deri);kes('boya',.60,.8745,.204,.63,.0045,(x,y)=>Math.min(-IZ(x,y),lin(UST,x)-y,yn(y)-x),deri);
 const kab=(f,t,e=.004)=>(x,y)=>deri(x,y)-.002+(t+.002)*sm(0,e,f(x,y));
 for(const k of [1,-1]){const a=k>0?.53:-.862,b=k>0?.862:-.53;
  const ds=deri(sisM[0],sisM[1]);disk('piyano',k,...sisM,.024,.045,28,6,R=>ds-.004+.015*sm(0,.008,.045-R)-.013*(1-sm(.026,.034,R)));disk('far',k,...sisM,0,.027,24,4,R=>ds+.001+.004*(1-(R/.027)**2))}
 const dy=(x,y)=>H(x,y)*0+deri(x,y);sup('piyano',CERp,70,6,.006,-.003,dy);sup('gumus',KRp,80,6,.011,-.002,dy);
 // logo çukuru ve farları birleştiren ince çıta
 kes('piyano',-.45,.45,.55,.665,.0035,(x,y)=>Math.min(CUK(x,y),(LOGO(x,y)-1)*.06),(x,y)=>-.004+.0105*sm(0,.007,CUK(x,y)));
 const FAR={};
 // 4b) FAR: eski camın yüzeyi yeniden kurulur, içi baştan çizilir (LED mercekler, gümüş ayraçlar, gündüz ışığı)
 {const FY=.560,FN=36,fz=new Float64Array(NX*FN).fill(-9),fb=new Float64Array(NX*FN).fill(-9);
  for(const p of P){const cm=p.ad==='Carro_Vidros',by=p.ad==='Carro_Pintura';if(!cm&&!by)continue;for(const yon of [1,-1])for(let t=0;t<p.ix.length;t+=3){const v=[0,1,2].map(e=>{const j=p.ix[t+e]*3;return[p.pos[j]*yon/A,(p.pos[j+1]-FY)/A,p.pos[j+2]]});if(v[0][2]<1.4)continue;const D=(v[1][0]-v[0][0])*(v[2][1]-v[0][1])-(v[2][0]-v[0][0])*(v[1][1]-v[0][1]);if(Math.abs(D)<1e-9)continue;const Q=cm?fz:fb;
   for(let j=Math.max(0,Math.ceil(Math.min(v[0][1],v[1][1],v[2][1])));j<=Math.min(FN-1,Math.max(v[0][1],v[1][1],v[2][1]));j++)for(let i=Math.max(0,Math.ceil(Math.min(v[0][0],v[1][0],v[2][0])));i<=Math.min(NX-1,Math.max(v[0][0],v[1][0],v[2][0]));i++){const a=((v[1][0]-i)*(v[2][1]-j)-(v[2][0]-i)*(v[1][1]-j))/D,b=((v[2][0]-i)*(v[0][1]-j)-(v[0][0]-i)*(v[2][1]-j))/D,c=1-a-b;if(a<-1e-6||b<-1e-6||c<-1e-6)continue;Q[j*NX+i]=Math.max(Q[j*NX+i],a*v[0][2]+b*v[1][2]+c*v[2][2])}}}
  const w=new Float64Array(NX*FN),h=new Float64Array(NX*FN);for(let k=0;k<w.length;k++){const x=k%NX*A,y=FY+Math.floor(k/NX)*A;if(fz[k]>1.5&&x>.28&&x<.79){h[k]=fz[k];w[k]=.05}else if(fb[k]>1.4&&(x<.28||y>.70||x>.80)){h[k]=fb[k]-.004;w[k]=.004}else if(y<.66&&y>=Y0){h[k]=H(x,y);w[k]=.02}}
  const F=ara(coz(w,h,FN),FY,FN),a=arac(F,.69);
  const UC=[[.392,.6375],[.47,.6365],[.56,.627],[.66,.616],[.72,.6085],[.752,.612],[.772,.640],[.783,.700],[.785,.750],[.778,.800],[.762,.8015],[.70,.769],[.60,.735],[.52,.7135],[.488,.703]],LAM=cok(yum(UC,2).map(v=>[a.s(v[0]),v[1]])),lam=(x,y)=>LAM(a.s(x),y);
  // ağzın tamamı (lamba + farlara uzanan siyah bant): arka karanlık
  const AG=cok([[.255,.60],[.255,.69],[.30,.695],[.40,.706],[.50,.722],[.60,.744],[.70,.778],[.760,.810],[.783,.806],[.800,.76],[.800,.70],[.790,.632],[.752,.596],[.50,.620]].map(v=>[a.s(v[0]),v[1]]));
  // gümüş ayraçlar: altta yatay, dışa doğru kırılıp yükselen üç kol
  const AY=[[[.410,.6435,.006],[.475,.643,.010],[.520,.6395,.011],[.548,.652,.011],[.572,.690,.010],[.590,.722,.005]],[[.540,.6335,.006],[.600,.629,.010],[.640,.6255,.0115],[.664,.642,.0115],[.684,.690,.0105],[.704,.748,.005]],[[.655,.6195,.006],[.700,.6155,.010],[.738,.6165,.012],[.758,.645,.012],[.770,.700,.011],[.7735,.765,.005]]];
  const DR=[[[.412,.6400,.0035],[.475,.6385,.0055],[.524,.6345,.006],[.553,.650,.0055],[.576,.690,.004]],[[.548,.6285,.0035],[.602,.6240,.0055],[.644,.6205,.006],[.669,.640,.0055],[.688,.688,.004]],[[.662,.6145,.0035],[.702,.6105,.0055],[.742,.6115,.006],[.7635,.643,.0055],[.7745,.700,.0045],[.777,.755,.003]]];
  const ME=[[.4705,.671,.0165,0],[.5215,.6785,.0165,0],[.6145,.679,.0255,1],[.7165,.692,.0355,2]];
  for(const k of [1,-1]){const x0=k>0?.25:-.83,x1=k>0?.83:-.25,B=[x0,x1,.60,.815];
   a.kes('piyano',...B,.010,(x,y)=>AG(a.s(x),y),(x,y)=>-.010-1.3*Math.max(0,Math.abs(x)-.779)-.022*sm(0,.05,AG(a.s(x),y))-.012*sm(0,.03,lam(x,y)));
   a.kes('farcam',...B,.010,(x,y)=>lam(x,y)+.002,()=>.0015);
   for(const [mx,my,mr,t] of ME){a.disk('gumus',k,mx,my,mr*.95,mr*1.22,30,4,R=>-.026+.011*Math.sqrt(Math.max(0,1-((R/mr-1.085)/.136)**2)));a.disk('mercek',k,mx,my,0,mr,30,7,R=>-.030+mr*.62*Math.sqrt(Math.max(0,1-(R/mr)**2*.97)));a.disk('far',k,mx,my,0,mr*(t?.36:.42),20,3,R=>-.0285+mr*.64*Math.sqrt(Math.max(0,1-(R/mr)**2)))}
  }
  for(const v of AY)a.sup('gumus',v,34,5,.012,0,()=>-.026);for(const v of DR)a.sup('drl',v,34,4,.007,0,()=>-.0135);
  a.sup('sinyal',[[.592,.7175,.004],[.625,.7285,.0085],[.662,.7415,.0085],[.694,.7535,.004]],14,4,.004,0,()=>-.022);
  a.sup('gumus',KCp,70,5,.012,-.001,()=>0);FAR.F=F;FAR.lam=lam;
 }
 // 5) ızgara: arka pano, üstte düz siyah pervaz, yatay dilimler, ağız duvarı
 kes('siyah',-.64,.64,.23,.56,.02,(x,y)=>IZ(x,y)+.004,()=>-.060);
 kes('piyano',-.64,.64,.23,.56,.007,(x,y)=>Math.min(IZ(x,y)+.001,Math.max(.012-IZ(x,y),y-.508-.03*(x*x)/.17)),(x,y)=>-.010-.006*sm(.004,.012,IZ(x,y)));
 {const q=par('izgara'),gen=y=>{let a=0,b=.7;for(let i=0;i<24;i++){const m=(a+b)/2;IZ(m,y)>.004?a=m:b=m}return a};for(let i=0;i<9;i++){const yy=.2625+i*.0285,w=gen(yy),N=22;for(const [a,b,c] of [[[-.004,-.040],[.0045,-.013],[0,.8,.6]],[[.0045,-.013],[-.0045,-.013],[0,0,1]],[[-.0045,-.013],[-.009,-.040],[0,-.95,.3]]]){const v0=q.pos.length/3;for(let k=0;k<=N;k++){const x=-w+2*w*k/N;for(const r of [a,b]){const y=yy+r[0]+.012*(1-(x/w)**2)*0;const pp=kon(x,y,()=>r[1]);q.pos.push(...pp);const e=.003,hx=(H(x+e,y)-H(x-e,y))/2/e,l=Math.hypot(-hx*c[2],c[1],c[2]);q.nor.push(-hx*c[2]/l,c[1]/l,c[2]/l)}if(k<N){const o=v0+k*2;q.ix.push(o,o+1,o+3,o,o+3,o+2)}}}}}
 {const q=par('piyano'),p=yum(izP,2);const v0=q.pos.length/3;let N=p.length;for(let i=0;i<=N;i++){const a=p[i%N],b=p[(i+1)%N],c=p[(i-1+N)%N],tx=b[0]-c[0],ty=b[1]-c[1],l=Math.hypot(tx,ty);for(const o of [.0,-.062]){q.pos.push(...kon(a[0],a[1],()=>o));q.nor.push(-ty/l*Math.sign(1),tx/l,.15)}if(i<N){const o=v0+i*2;q.ix.push(o,o+1,o+3,o,o+3,o+2)}}
  // duvarın yüzü içe baksın
  const ax=q.nor[v0*3]*q.pos[v0*3]+q.nor[v0*3+1]*(q.pos[v0*3+1]-.4);if(ax>0)for(let i=v0;i<q.pos.length/3;i++){q.nor[i*3]*=-1;q.nor[i*3+1]*=-1}}
 // 6) eski parçalar: tümüyle yeni derinin arkasında kalanlar çıkarılır
 const tasan=(q,t)=>{let n=0;for(let e=0;e<3;e++){const j=q.ix[t+e]*3;if(FAR.lam(Math.abs(q.pos[j]),q.pos[j+1])<-.012)n++}if(n&&process.env.BAK)console.log('tasan',[0,1,2].map(e=>[0,1,2].map(k=>q.pos[q.ix[t+e]*3+k].toFixed(3)).join()).join(' '));return n>0};let at0=0;const icinde=(x,y,alt=.214)=>{x=Math.abs(x);return x<(y<.37?.860:.838)&&y>alt&&(y<lin(UST,x)-.008||x>.455&&x<.648&&y<.6525)};
 for(const q of P){const sil=q.mesh==='Object_56';if(q.mesh==='Object_51')continue;const y=[];for(let t=0;t<q.ix.length;t+=3){{let cx=0,cy=0,cz=0;for(let e=0;e<3;e++){const j=q.ix[t+e]*3;cx+=Math.abs(q.pos[j])/3;cy+=q.pos[j+1]/3;cz+=q.pos[j+2]/3}const by=q.ad==='Carro_Pintura';if(cz>1.5&&(by&&(cx<.128&&cy>.562&&cy<.662||cx>.80&&cx<.862&&cy>.214&&cy<.365&&cz>1.865)||!by&&cy>.555&&cy<.83&&cx>.262&&cx<.81&&cz>FAR.F(cx,cy)-.22||by&&cy>.6&&cy<.82&&cx>.38&&cx<.79&&FAR.lam(cx,cy)>.003&&cz>FAR.F(cx,cy)-.06&&!tasan(q,t)||(!by||cx<.80&&cy>.216&&cz>H(cx,cy)-.03)&&cx>.56&&cx<.82&&cy>.2&&cy<.32&&cz>H(cx,Math.max(cy,.21))-.09)){at0++;continue}}let hep=1,orta=0,lg=q.ad==='Carro_Pintura'?1:0;for(let e=0;e<3;e++){const j=q.ix[t+e]*3,X=q.pos[j],Y=q.pos[j+1],Z=q.pos[j+2];if(!(Z>1.62&&icinde(X,Y,q.ad==='Carro_Pintura'?.214:.198)&&Z>H(X,Math.max(Y,.21))-(q.ad==='Carro_Pintura'||sil?.3:.17)+(LOGO(X,Y)<1.15&&q.ad!=='Carro_Pintura'?9:0)))hep=0;if(!(Z>2.2&&Math.abs(X)<.125&&Y>.54&&Y<.664))lg=0;if(Z>1.5&&Y<.4&&Math.abs(X)>.74)orta++}
   if(lg||hep&&!(/Vidros|Refletor|Preto_1|Laranja/.test(q.ad)&&q.pos[q.ix[t]*3+1]>.60)||q.ad==='Carro_Metal_Lanterna_Traseira'&&orta===3){at0++;continue}y.push(q.ix[t],q.ix[t+1],q.ix[t+2])}q.ix=Uint32Array.from(y)}
 if(process.env.BAK)for(const q of P){let n=0,m=-9;for(let t=0;t<q.ix.length;t+=3){let cx=0,cy=0,cz=0;for(let e=0;e<3;e++){const j=q.ix[t+e]*3;cx+=Math.abs(q.pos[j])/3;cy+=q.pos[j+1]/3;cz+=q.pos[j+2]/3}if(cx>.56&&cx<.74&&cy>.215&&cy<.26&&cz>H(cx,cy)-.03){n++;m=Math.max(m,cz-H(cx,cy))}}if(n)console.log('BAK',q.mesh,q.ad,n,m.toFixed(3))}
 for(const g in yeni){console.log('on',g,yeni[g].ix.length/3)}console.log('cikan',at0,'plaka z',H(0,.42).toFixed(3),H(.26,.42).toFixed(3));
 return yeni;
}
