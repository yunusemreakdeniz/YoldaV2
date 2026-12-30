var tf=Object.defineProperty;var nf=(a,e)=>{for(var t in e)tf(a,t,{get:e[t],enumerable:!0})};var Ld=2;var af=0,br=1,wt=2;var xr=2;var Id=5,Sn=100,rf=101,sf=102;var of=200,Ko=201,lf=202,cf=203,oc=204,lc=205,hf=206,uf=207,df=208,pf=209,ff=210,mf=211,gf=212,vf=213,bf=214,xf=0,yf=1,_f=2,Mf=3,Sf=4,Tf=5,wf=6,Ef=7;var Dd=4;var Ud=300,ir=301,nr=302,cc=303,hc=304,$o=306,En=1e3,es=1001,uc=1002,ji=1003,Af=1004;var Ds=1005;var Wi=1006,Tl=1007;var Ja=1008;var qn=1009,zd=1010,Nd=1011,ts=1012,Ph=1013,ua=1014,an=1015,Sa=1016,Lh=1017,Ih=1018,ar=1020,Fd=35902,Od=1021,Jo=1022,rn=1023,Bd=1024,Gd=1025,is=1026,rr=1027,Dh=1028,Uh=1029,Vd=1030,zh=1031;var Nh=1033,vo=33776,bo=33777,xo=33778,yo=33779,dc=35840,pc=35841,fc=35842,mc=35843,gc=36196,vc=37492,bc=37496,xc=37808,yc=37809,_c=37810,Mc=37811,Sc=37812,Tc=37813,wc=37814,Ec=37815,Ac=37816,Rc=37817,Cc=37818,kc=37819,Pc=37820,Lc=37821,_o=36492,Ic=36494,Dc=36495,qd=36283,Uc=36284,zc=36285,Nc=36286;var Mo=2300,Fc=2301,wl=2302,vu=2400,bu=2401,xu=2402;var Hd=3201;var $a="",Bt="srgb",yr="srgb-linear",Zo="linear",Tt="srgb";var La=7680;var Rf=512,Cf=513,kf=514,Pf=515,Lf=516,If=517,Df=518,Uf=519,Oc=35044;var yu="300 es",sr=2e3,So=2001,Hn=class{addEventListener(e,t){this._listeners===void 0&&(this._listeners={});let i=this._listeners;i[e]===void 0&&(i[e]=[]),i[e].indexOf(t)===-1&&i[e].push(t)}hasEventListener(e,t){if(this._listeners===void 0)return!1;let i=this._listeners;return i[e]!==void 0&&i[e].indexOf(t)!==-1}removeEventListener(e,t){if(this._listeners===void 0)return;let i=this._listeners[e];if(i!==void 0){let n=i.indexOf(t);n!==-1&&i.splice(n,1)}}dispatchEvent(e){if(this._listeners===void 0)return;let t=this._listeners[e.type];if(t!==void 0){e.target=this;let i=t.slice(0);for(let n=0,r=i.length;n<r;n++)i[n].call(this,e);e.target=null}}},li=["00","01","02","03","04","05","06","07","08","09","0a","0b","0c","0d","0e","0f","10","11","12","13","14","15","16","17","18","19","1a","1b","1c","1d","1e","1f","20","21","22","23","24","25","26","27","28","29","2a","2b","2c","2d","2e","2f","30","31","32","33","34","35","36","37","38","39","3a","3b","3c","3d","3e","3f","40","41","42","43","44","45","46","47","48","49","4a","4b","4c","4d","4e","4f","50","51","52","53","54","55","56","57","58","59","5a","5b","5c","5d","5e","5f","60","61","62","63","64","65","66","67","68","69","6a","6b","6c","6d","6e","6f","70","71","72","73","74","75","76","77","78","79","7a","7b","7c","7d","7e","7f","80","81","82","83","84","85","86","87","88","89","8a","8b","8c","8d","8e","8f","90","91","92","93","94","95","96","97","98","99","9a","9b","9c","9d","9e","9f","a0","a1","a2","a3","a4","a5","a6","a7","a8","a9","aa","ab","ac","ad","ae","af","b0","b1","b2","b3","b4","b5","b6","b7","b8","b9","ba","bb","bc","bd","be","bf","c0","c1","c2","c3","c4","c5","c6","c7","c8","c9","ca","cb","cc","cd","ce","cf","d0","d1","d2","d3","d4","d5","d6","d7","d8","d9","da","db","dc","dd","de","df","e0","e1","e2","e3","e4","e5","e6","e7","e8","e9","ea","eb","ec","ed","ee","ef","f0","f1","f2","f3","f4","f5","f6","f7","f8","f9","fa","fb","fc","fd","fe","ff"],_u=1234567,Qa=Math.PI/180,or=180/Math.PI;function sn(){let a=4294967295*Math.random()|0,e=4294967295*Math.random()|0,t=4294967295*Math.random()|0,i=4294967295*Math.random()|0;return(li[255&a]+li[a>>8&255]+li[a>>16&255]+li[a>>24&255]+"-"+li[255&e]+li[e>>8&255]+"-"+li[e>>16&15|64]+li[e>>24&255]+"-"+li[63&t|128]+li[t>>8&255]+"-"+li[t>>16&255]+li[t>>24&255]+li[255&i]+li[i>>8&255]+li[i>>16&255]+li[i>>24&255]).toLowerCase()}function Jt(a,e,t){return Math.max(e,Math.min(t,a))}function Bc(a,e){return(a%e+e)%e}function $r(a,e,t){return(1-t)*a+t*e}function Hi(a,e){switch(e.constructor){case Float32Array:return a;case Uint32Array:return a/4294967295;case Uint16Array:return a/65535;case Uint8Array:return a/255;case Int32Array:return Math.max(a/2147483647,-1);case Int16Array:return Math.max(a/32767,-1);case Int8Array:return Math.max(a/127,-1);default:throw new Error("Invalid component type.")}}function _t(a,e){switch(e.constructor){case Float32Array:return a;case Uint32Array:return Math.round(4294967295*a);case Uint16Array:return Math.round(65535*a);case Uint8Array:return Math.round(255*a);case Int32Array:return Math.round(2147483647*a);case Int16Array:return Math.round(32767*a);case Int8Array:return Math.round(127*a);default:throw new Error("Invalid component type.")}}var Mi={DEG2RAD:Qa,RAD2DEG:or,generateUUID:sn,clamp:Jt,euclideanModulo:Bc,mapLinear:function(a,e,t,i,n){return i+(a-e)*(n-i)/(t-e)},inverseLerp:function(a,e,t){return a!==e?(t-a)/(e-a):0},lerp:$r,damp:function(a,e,t,i){return $r(a,e,1-Math.exp(-t*i))},pingpong:function(a,e=1){return e-Math.abs(Bc(a,2*e)-e)},smoothstep:function(a,e,t){return a<=e?0:a>=t?1:(a=(a-e)/(t-e))*a*(3-2*a)},smootherstep:function(a,e,t){return a<=e?0:a>=t?1:(a=(a-e)/(t-e))*a*a*(a*(6*a-15)+10)},randInt:function(a,e){return a+Math.floor(Math.random()*(e-a+1))},randFloat:function(a,e){return a+Math.random()*(e-a)},randFloatSpread:function(a){return a*(.5-Math.random())},seededRandom:function(a){a!==void 0&&(_u=a);let e=_u+=1831565813;return e=Math.imul(e^e>>>15,1|e),e^=e+Math.imul(e^e>>>7,61|e),((e^e>>>14)>>>0)/4294967296},degToRad:function(a){return a*Qa},radToDeg:function(a){return a*or},isPowerOfTwo:function(a){return!(a&a-1)&&a!==0},ceilPowerOfTwo:function(a){return Math.pow(2,Math.ceil(Math.log(a)/Math.LN2))},floorPowerOfTwo:function(a){return Math.pow(2,Math.floor(Math.log(a)/Math.LN2))},setQuaternionFromProperEuler:function(a,e,t,i,n){let r=Math.cos,s=Math.sin,o=r(t/2),l=s(t/2),c=r((e+i)/2),h=s((e+i)/2),u=r((e-i)/2),d=s((e-i)/2),p=r((i-e)/2),m=s((i-e)/2);switch(n){case"XYX":a.set(o*h,l*u,l*d,o*c);break;case"YZY":a.set(l*d,o*h,l*u,o*c);break;case"ZXZ":a.set(l*u,l*d,o*h,o*c);break;case"XZX":a.set(o*h,l*m,l*p,o*c);break;case"YXY":a.set(l*p,o*h,l*m,o*c);break;case"ZYZ":a.set(l*m,l*p,o*h,o*c);break;default:console.warn("THREE.MathUtils: .setQuaternionFromProperEuler() encountered an unknown order: "+n)}},normalize:_t,denormalize:Hi},fe=class a{constructor(e=0,t=0){a.prototype.isVector2=!0,this.x=e,this.y=t}get width(){return this.x}set width(e){this.x=e}get height(){return this.y}set height(e){this.y=e}set(e,t){return this.x=e,this.y=t,this}setScalar(e){return this.x=e,this.y=e,this}setX(e){return this.x=e,this}setY(e){return this.y=e,this}setComponent(e,t){switch(e){case 0:this.x=t;break;case 1:this.y=t;break;default:throw new Error("index is out of range: "+e)}return this}getComponent(e){switch(e){case 0:return this.x;case 1:return this.y;default:throw new Error("index is out of range: "+e)}}clone(){return new this.constructor(this.x,this.y)}copy(e){return this.x=e.x,this.y=e.y,this}add(e){return this.x+=e.x,this.y+=e.y,this}addScalar(e){return this.x+=e,this.y+=e,this}addVectors(e,t){return this.x=e.x+t.x,this.y=e.y+t.y,this}addScaledVector(e,t){return this.x+=e.x*t,this.y+=e.y*t,this}sub(e){return this.x-=e.x,this.y-=e.y,this}subScalar(e){return this.x-=e,this.y-=e,this}subVectors(e,t){return this.x=e.x-t.x,this.y=e.y-t.y,this}multiply(e){return this.x*=e.x,this.y*=e.y,this}multiplyScalar(e){return this.x*=e,this.y*=e,this}divide(e){return this.x/=e.x,this.y/=e.y,this}divideScalar(e){return this.multiplyScalar(1/e)}applyMatrix3(e){let t=this.x,i=this.y,n=e.elements;return this.x=n[0]*t+n[3]*i+n[6],this.y=n[1]*t+n[4]*i+n[7],this}min(e){return this.x=Math.min(this.x,e.x),this.y=Math.min(this.y,e.y),this}max(e){return this.x=Math.max(this.x,e.x),this.y=Math.max(this.y,e.y),this}clamp(e,t){return this.x=Math.max(e.x,Math.min(t.x,this.x)),this.y=Math.max(e.y,Math.min(t.y,this.y)),this}clampScalar(e,t){return this.x=Math.max(e,Math.min(t,this.x)),this.y=Math.max(e,Math.min(t,this.y)),this}clampLength(e,t){let i=this.length();return this.divideScalar(i||1).multiplyScalar(Math.max(e,Math.min(t,i)))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this}negate(){return this.x=-this.x,this.y=-this.y,this}dot(e){return this.x*e.x+this.y*e.y}cross(e){return this.x*e.y-this.y*e.x}lengthSq(){return this.x*this.x+this.y*this.y}length(){return Math.sqrt(this.x*this.x+this.y*this.y)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)}normalize(){return this.divideScalar(this.length()||1)}angle(){return Math.atan2(-this.y,-this.x)+Math.PI}angleTo(e){let t=Math.sqrt(this.lengthSq()*e.lengthSq());if(t===0)return Math.PI/2;let i=this.dot(e)/t;return Math.acos(Jt(i,-1,1))}distanceTo(e){return Math.sqrt(this.distanceToSquared(e))}distanceToSquared(e){let t=this.x-e.x,i=this.y-e.y;return t*t+i*i}manhattanDistanceTo(e){return Math.abs(this.x-e.x)+Math.abs(this.y-e.y)}setLength(e){return this.normalize().multiplyScalar(e)}lerp(e,t){return this.x+=(e.x-this.x)*t,this.y+=(e.y-this.y)*t,this}lerpVectors(e,t,i){return this.x=e.x+(t.x-e.x)*i,this.y=e.y+(t.y-e.y)*i,this}equals(e){return e.x===this.x&&e.y===this.y}fromArray(e,t=0){return this.x=e[t],this.y=e[t+1],this}toArray(e=[],t=0){return e[t]=this.x,e[t+1]=this.y,e}fromBufferAttribute(e,t){return this.x=e.getX(t),this.y=e.getY(t),this}rotateAround(e,t){let i=Math.cos(t),n=Math.sin(t),r=this.x-e.x,s=this.y-e.y;return this.x=r*i-s*n+e.x,this.y=r*n+s*i+e.y,this}random(){return this.x=Math.random(),this.y=Math.random(),this}*[Symbol.iterator](){yield this.x,yield this.y}},it=class a{constructor(e,t,i,n,r,s,o,l,c){a.prototype.isMatrix3=!0,this.elements=[1,0,0,0,1,0,0,0,1],e!==void 0&&this.set(e,t,i,n,r,s,o,l,c)}set(e,t,i,n,r,s,o,l,c){let h=this.elements;return h[0]=e,h[1]=n,h[2]=o,h[3]=t,h[4]=r,h[5]=l,h[6]=i,h[7]=s,h[8]=c,this}identity(){return this.set(1,0,0,0,1,0,0,0,1),this}copy(e){let t=this.elements,i=e.elements;return t[0]=i[0],t[1]=i[1],t[2]=i[2],t[3]=i[3],t[4]=i[4],t[5]=i[5],t[6]=i[6],t[7]=i[7],t[8]=i[8],this}extractBasis(e,t,i){return e.setFromMatrix3Column(this,0),t.setFromMatrix3Column(this,1),i.setFromMatrix3Column(this,2),this}setFromMatrix4(e){let t=e.elements;return this.set(t[0],t[4],t[8],t[1],t[5],t[9],t[2],t[6],t[10]),this}multiply(e){return this.multiplyMatrices(this,e)}premultiply(e){return this.multiplyMatrices(e,this)}multiplyMatrices(e,t){let i=e.elements,n=t.elements,r=this.elements,s=i[0],o=i[3],l=i[6],c=i[1],h=i[4],u=i[7],d=i[2],p=i[5],m=i[8],x=n[0],f=n[3],v=n[6],g=n[1],b=n[4],y=n[7],E=n[2],_=n[5],k=n[8];return r[0]=s*x+o*g+l*E,r[3]=s*f+o*b+l*_,r[6]=s*v+o*y+l*k,r[1]=c*x+h*g+u*E,r[4]=c*f+h*b+u*_,r[7]=c*v+h*y+u*k,r[2]=d*x+p*g+m*E,r[5]=d*f+p*b+m*_,r[8]=d*v+p*y+m*k,this}multiplyScalar(e){let t=this.elements;return t[0]*=e,t[3]*=e,t[6]*=e,t[1]*=e,t[4]*=e,t[7]*=e,t[2]*=e,t[5]*=e,t[8]*=e,this}determinant(){let e=this.elements,t=e[0],i=e[1],n=e[2],r=e[3],s=e[4],o=e[5],l=e[6],c=e[7],h=e[8];return t*s*h-t*o*c-i*r*h+i*o*l+n*r*c-n*s*l}invert(){let e=this.elements,t=e[0],i=e[1],n=e[2],r=e[3],s=e[4],o=e[5],l=e[6],c=e[7],h=e[8],u=h*s-o*c,d=o*l-h*r,p=c*r-s*l,m=t*u+i*d+n*p;if(m===0)return this.set(0,0,0,0,0,0,0,0,0);let x=1/m;return e[0]=u*x,e[1]=(n*c-h*i)*x,e[2]=(o*i-n*s)*x,e[3]=d*x,e[4]=(h*t-n*l)*x,e[5]=(n*r-o*t)*x,e[6]=p*x,e[7]=(i*l-c*t)*x,e[8]=(s*t-i*r)*x,this}transpose(){let e,t=this.elements;return e=t[1],t[1]=t[3],t[3]=e,e=t[2],t[2]=t[6],t[6]=e,e=t[5],t[5]=t[7],t[7]=e,this}getNormalMatrix(e){return this.setFromMatrix4(e).invert().transpose()}transposeIntoArray(e){let t=this.elements;return e[0]=t[0],e[1]=t[3],e[2]=t[6],e[3]=t[1],e[4]=t[4],e[5]=t[7],e[6]=t[2],e[7]=t[5],e[8]=t[8],this}setUvTransform(e,t,i,n,r,s,o){let l=Math.cos(r),c=Math.sin(r);return this.set(i*l,i*c,-i*(l*s+c*o)+s+e,-n*c,n*l,-n*(-c*s+l*o)+o+t,0,0,1),this}scale(e,t){return this.premultiply(El.makeScale(e,t)),this}rotate(e){return this.premultiply(El.makeRotation(-e)),this}translate(e,t){return this.premultiply(El.makeTranslation(e,t)),this}makeTranslation(e,t){return e.isVector2?this.set(1,0,e.x,0,1,e.y,0,0,1):this.set(1,0,e,0,1,t,0,0,1),this}makeRotation(e){let t=Math.cos(e),i=Math.sin(e);return this.set(t,-i,0,i,t,0,0,0,1),this}makeScale(e,t){return this.set(e,0,0,0,t,0,0,0,1),this}equals(e){let t=this.elements,i=e.elements;for(let n=0;n<9;n++)if(t[n]!==i[n])return!1;return!0}fromArray(e,t=0){for(let i=0;i<9;i++)this.elements[i]=e[i+t];return this}toArray(e=[],t=0){let i=this.elements;return e[t]=i[0],e[t+1]=i[1],e[t+2]=i[2],e[t+3]=i[3],e[t+4]=i[4],e[t+5]=i[5],e[t+6]=i[6],e[t+7]=i[7],e[t+8]=i[8],e}clone(){return new this.constructor().fromArray(this.elements)}},El=new it;function Wd(a){for(let e=a.length-1;e>=0;--e)if(a[e]>=65535)return!0;return!1}function ns(a){return document.createElementNS("http://www.w3.org/1999/xhtml",a)}function zf(){let a=ns("canvas");return a.style.display="block",a}var Mu={};function Kr(a){a in Mu||(Mu[a]=!0,console.warn(a))}var vt={enabled:!0,workingColorSpace:yr,spaces:{},convert:function(a,e,t){return this.enabled!==!1&&e!==t&&e&&t&&(this.spaces[e].transfer===Tt&&(a.r=wn(a.r),a.g=wn(a.g),a.b=wn(a.b)),this.spaces[e].primaries!==this.spaces[t].primaries&&(a.applyMatrix3(this.spaces[e].toXYZ),a.applyMatrix3(this.spaces[t].fromXYZ)),this.spaces[t].transfer===Tt&&(a.r=er(a.r),a.g=er(a.g),a.b=er(a.b))),a},fromWorkingColorSpace:function(a,e){return this.convert(a,this.workingColorSpace,e)},toWorkingColorSpace:function(a,e){return this.convert(a,e,this.workingColorSpace)},getPrimaries:function(a){return this.spaces[a].primaries},getTransfer:function(a){return a===$a?Zo:this.spaces[a].transfer},getLuminanceCoefficients:function(a,e=this.workingColorSpace){return a.fromArray(this.spaces[e].luminanceCoefficients)},define:function(a){Object.assign(this.spaces,a)},_getMatrix:function(a,e,t){return a.copy(this.spaces[e].toXYZ).multiply(this.spaces[t].fromXYZ)},_getDrawingBufferColorSpace:function(a){return this.spaces[a].outputColorSpaceConfig.drawingBufferColorSpace},_getUnpackColorSpace:function(a=this.workingColorSpace){return this.spaces[a].workingColorSpaceConfig.unpackColorSpace}};function wn(a){return a<.04045?.0773993808*a:Math.pow(.9478672986*a+.0521327014,2.4)}function er(a){return a<.0031308?12.92*a:1.055*Math.pow(a,.41666)-.055}var Su=[.64,.33,.3,.6,.15,.06],Tu=[.2126,.7152,.0722],wu=[.3127,.329],Eu=new it().set(.4123908,.3575843,.1804808,.212639,.7151687,.0721923,.0193308,.1191948,.9505322),Au=new it().set(3.2409699,-1.5373832,-.4986108,-.9692436,1.8759675,.0415551,.0556301,-.203977,1.0569715),Ia;vt.define({[yr]:{primaries:Su,whitePoint:wu,transfer:Zo,toXYZ:Eu,fromXYZ:Au,luminanceCoefficients:Tu,workingColorSpaceConfig:{unpackColorSpace:Bt},outputColorSpaceConfig:{drawingBufferColorSpace:Bt}},[Bt]:{primaries:Su,whitePoint:wu,transfer:Tt,toXYZ:Eu,fromXYZ:Au,luminanceCoefficients:Tu,outputColorSpaceConfig:{drawingBufferColorSpace:Bt}}});var Gc=class{static getDataURL(e){if(/^data:/i.test(e.src)||typeof HTMLCanvasElement>"u")return e.src;let t;if(e instanceof HTMLCanvasElement)t=e;else{Ia===void 0&&(Ia=ns("canvas")),Ia.width=e.width,Ia.height=e.height;let i=Ia.getContext("2d");e instanceof ImageData?i.putImageData(e,0,0):i.drawImage(e,0,0,e.width,e.height),t=Ia}return t.width>2048||t.height>2048?(console.warn("THREE.ImageUtils.getDataURL: Image converted to jpg for performance reasons",e),t.toDataURL("image/jpeg",.6)):t.toDataURL("image/png")}static sRGBToLinear(e){if(typeof HTMLImageElement<"u"&&e instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&e instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&e instanceof ImageBitmap){let t=ns("canvas");t.width=e.width,t.height=e.height;let i=t.getContext("2d");i.drawImage(e,0,0,e.width,e.height);let n=i.getImageData(0,0,e.width,e.height),r=n.data;for(let s=0;s<r.length;s++)r[s]=255*wn(r[s]/255);return i.putImageData(n,0,0),t}if(e.data){let t=e.data.slice(0);for(let i=0;i<t.length;i++)t instanceof Uint8Array||t instanceof Uint8ClampedArray?t[i]=Math.floor(255*wn(t[i]/255)):t[i]=wn(t[i]);return{data:t,width:e.width,height:e.height}}return console.warn("THREE.ImageUtils.sRGBToLinear(): Unsupported image type. No color space conversion applied."),e}},Nf=0,To=class{constructor(e=null){this.isSource=!0,Object.defineProperty(this,"id",{value:Nf++}),this.uuid=sn(),this.data=e,this.dataReady=!0,this.version=0}set needsUpdate(e){e===!0&&this.version++}toJSON(e){let t=e===void 0||typeof e=="string";if(!t&&e.images[this.uuid]!==void 0)return e.images[this.uuid];let i={uuid:this.uuid,url:""},n=this.data;if(n!==null){let r;if(Array.isArray(n)){r=[];for(let s=0,o=n.length;s<o;s++)n[s].isDataTexture?r.push(Al(n[s].image)):r.push(Al(n[s]))}else r=Al(n);i.url=r}return t||(e.images[this.uuid]=i),i}};function Al(a){return typeof HTMLImageElement<"u"&&a instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&a instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&a instanceof ImageBitmap?Gc.getDataURL(a):a.data?{data:Array.from(a.data),width:a.width,height:a.height,type:a.data.constructor.name}:(console.warn("THREE.Texture: Unable to serialize Texture."),{})}var Ff=0,gi=class a extends Hn{constructor(e=a.DEFAULT_IMAGE,t=a.DEFAULT_MAPPING,i=1001,n=1001,r=1006,s=1008,o=1023,l=1009,c=a.DEFAULT_ANISOTROPY,h=""){super(),this.isTexture=!0,Object.defineProperty(this,"id",{value:Ff++}),this.uuid=sn(),this.name="",this.source=new To(e),this.mipmaps=[],this.mapping=t,this.channel=0,this.wrapS=i,this.wrapT=n,this.magFilter=r,this.minFilter=s,this.anisotropy=c,this.format=o,this.internalFormat=null,this.type=l,this.offset=new fe(0,0),this.repeat=new fe(1,1),this.center=new fe(0,0),this.rotation=0,this.matrixAutoUpdate=!0,this.matrix=new it,this.generateMipmaps=!0,this.premultiplyAlpha=!1,this.flipY=!0,this.unpackAlignment=4,this.colorSpace=h,this.userData={},this.version=0,this.onUpdate=null,this.isRenderTargetTexture=!1,this.pmremVersion=0}get image(){return this.source.data}set image(e=null){this.source.data=e}updateMatrix(){this.matrix.setUvTransform(this.offset.x,this.offset.y,this.repeat.x,this.repeat.y,this.rotation,this.center.x,this.center.y)}clone(){return new this.constructor().copy(this)}copy(e){return this.name=e.name,this.source=e.source,this.mipmaps=e.mipmaps.slice(0),this.mapping=e.mapping,this.channel=e.channel,this.wrapS=e.wrapS,this.wrapT=e.wrapT,this.magFilter=e.magFilter,this.minFilter=e.minFilter,this.anisotropy=e.anisotropy,this.format=e.format,this.internalFormat=e.internalFormat,this.type=e.type,this.offset.copy(e.offset),this.repeat.copy(e.repeat),this.center.copy(e.center),this.rotation=e.rotation,this.matrixAutoUpdate=e.matrixAutoUpdate,this.matrix.copy(e.matrix),this.generateMipmaps=e.generateMipmaps,this.premultiplyAlpha=e.premultiplyAlpha,this.flipY=e.flipY,this.unpackAlignment=e.unpackAlignment,this.colorSpace=e.colorSpace,this.userData=JSON.parse(JSON.stringify(e.userData)),this.needsUpdate=!0,this}toJSON(e){let t=e===void 0||typeof e=="string";if(!t&&e.textures[this.uuid]!==void 0)return e.textures[this.uuid];let i={metadata:{version:4.6,type:"Texture",generator:"Texture.toJSON"},uuid:this.uuid,name:this.name,image:this.source.toJSON(e).uuid,mapping:this.mapping,channel:this.channel,repeat:[this.repeat.x,this.repeat.y],offset:[this.offset.x,this.offset.y],center:[this.center.x,this.center.y],rotation:this.rotation,wrap:[this.wrapS,this.wrapT],format:this.format,internalFormat:this.internalFormat,type:this.type,colorSpace:this.colorSpace,minFilter:this.minFilter,magFilter:this.magFilter,anisotropy:this.anisotropy,flipY:this.flipY,generateMipmaps:this.generateMipmaps,premultiplyAlpha:this.premultiplyAlpha,unpackAlignment:this.unpackAlignment};return Object.keys(this.userData).length>0&&(i.userData=this.userData),t||(e.textures[this.uuid]=i),i}dispose(){this.dispatchEvent({type:"dispose"})}transformUv(e){if(this.mapping!==Ud)return e;if(e.applyMatrix3(this.matrix),e.x<0||e.x>1)switch(this.wrapS){case En:e.x=e.x-Math.floor(e.x);break;case es:e.x=e.x<0?0:1;break;case uc:Math.abs(Math.floor(e.x)%2)===1?e.x=Math.ceil(e.x)-e.x:e.x=e.x-Math.floor(e.x)}if(e.y<0||e.y>1)switch(this.wrapT){case En:e.y=e.y-Math.floor(e.y);break;case es:e.y=e.y<0?0:1;break;case uc:Math.abs(Math.floor(e.y)%2)===1?e.y=Math.ceil(e.y)-e.y:e.y=e.y-Math.floor(e.y)}return this.flipY&&(e.y=1-e.y),e}set needsUpdate(e){e===!0&&(this.version++,this.source.needsUpdate=!0)}set needsPMREMUpdate(e){e===!0&&this.pmremVersion++}};gi.DEFAULT_IMAGE=null,gi.DEFAULT_MAPPING=Ud,gi.DEFAULT_ANISOTROPY=1;var yt=class a{constructor(e=0,t=0,i=0,n=1){a.prototype.isVector4=!0,this.x=e,this.y=t,this.z=i,this.w=n}get width(){return this.z}set width(e){this.z=e}get height(){return this.w}set height(e){this.w=e}set(e,t,i,n){return this.x=e,this.y=t,this.z=i,this.w=n,this}setScalar(e){return this.x=e,this.y=e,this.z=e,this.w=e,this}setX(e){return this.x=e,this}setY(e){return this.y=e,this}setZ(e){return this.z=e,this}setW(e){return this.w=e,this}setComponent(e,t){switch(e){case 0:this.x=t;break;case 1:this.y=t;break;case 2:this.z=t;break;case 3:this.w=t;break;default:throw new Error("index is out of range: "+e)}return this}getComponent(e){switch(e){case 0:return this.x;case 1:return this.y;case 2:return this.z;case 3:return this.w;default:throw new Error("index is out of range: "+e)}}clone(){return new this.constructor(this.x,this.y,this.z,this.w)}copy(e){return this.x=e.x,this.y=e.y,this.z=e.z,this.w=e.w!==void 0?e.w:1,this}add(e){return this.x+=e.x,this.y+=e.y,this.z+=e.z,this.w+=e.w,this}addScalar(e){return this.x+=e,this.y+=e,this.z+=e,this.w+=e,this}addVectors(e,t){return this.x=e.x+t.x,this.y=e.y+t.y,this.z=e.z+t.z,this.w=e.w+t.w,this}addScaledVector(e,t){return this.x+=e.x*t,this.y+=e.y*t,this.z+=e.z*t,this.w+=e.w*t,this}sub(e){return this.x-=e.x,this.y-=e.y,this.z-=e.z,this.w-=e.w,this}subScalar(e){return this.x-=e,this.y-=e,this.z-=e,this.w-=e,this}subVectors(e,t){return this.x=e.x-t.x,this.y=e.y-t.y,this.z=e.z-t.z,this.w=e.w-t.w,this}multiply(e){return this.x*=e.x,this.y*=e.y,this.z*=e.z,this.w*=e.w,this}multiplyScalar(e){return this.x*=e,this.y*=e,this.z*=e,this.w*=e,this}applyMatrix4(e){let t=this.x,i=this.y,n=this.z,r=this.w,s=e.elements;return this.x=s[0]*t+s[4]*i+s[8]*n+s[12]*r,this.y=s[1]*t+s[5]*i+s[9]*n+s[13]*r,this.z=s[2]*t+s[6]*i+s[10]*n+s[14]*r,this.w=s[3]*t+s[7]*i+s[11]*n+s[15]*r,this}divide(e){return this.x/=e.x,this.y/=e.y,this.z/=e.z,this.w/=e.w,this}divideScalar(e){return this.multiplyScalar(1/e)}setAxisAngleFromQuaternion(e){this.w=2*Math.acos(e.w);let t=Math.sqrt(1-e.w*e.w);return t<1e-4?(this.x=1,this.y=0,this.z=0):(this.x=e.x/t,this.y=e.y/t,this.z=e.z/t),this}setAxisAngleFromRotationMatrix(e){let t,i,n,r,l=e.elements,c=l[0],h=l[4],u=l[8],d=l[1],p=l[5],m=l[9],x=l[2],f=l[6],v=l[10];if(Math.abs(h-d)<.01&&Math.abs(u-x)<.01&&Math.abs(m-f)<.01){if(Math.abs(h+d)<.1&&Math.abs(u+x)<.1&&Math.abs(m+f)<.1&&Math.abs(c+p+v-3)<.1)return this.set(1,0,0,0),this;t=Math.PI;let b=(c+1)/2,y=(p+1)/2,E=(v+1)/2,_=(h+d)/4,k=(u+x)/4,D=(m+f)/4;return b>y&&b>E?b<.01?(i=0,n=.707106781,r=.707106781):(i=Math.sqrt(b),n=_/i,r=k/i):y>E?y<.01?(i=.707106781,n=0,r=.707106781):(n=Math.sqrt(y),i=_/n,r=D/n):E<.01?(i=.707106781,n=.707106781,r=0):(r=Math.sqrt(E),i=k/r,n=D/r),this.set(i,n,r,t),this}let g=Math.sqrt((f-m)*(f-m)+(u-x)*(u-x)+(d-h)*(d-h));return Math.abs(g)<.001&&(g=1),this.x=(f-m)/g,this.y=(u-x)/g,this.z=(d-h)/g,this.w=Math.acos((c+p+v-1)/2),this}setFromMatrixPosition(e){let t=e.elements;return this.x=t[12],this.y=t[13],this.z=t[14],this.w=t[15],this}min(e){return this.x=Math.min(this.x,e.x),this.y=Math.min(this.y,e.y),this.z=Math.min(this.z,e.z),this.w=Math.min(this.w,e.w),this}max(e){return this.x=Math.max(this.x,e.x),this.y=Math.max(this.y,e.y),this.z=Math.max(this.z,e.z),this.w=Math.max(this.w,e.w),this}clamp(e,t){return this.x=Math.max(e.x,Math.min(t.x,this.x)),this.y=Math.max(e.y,Math.min(t.y,this.y)),this.z=Math.max(e.z,Math.min(t.z,this.z)),this.w=Math.max(e.w,Math.min(t.w,this.w)),this}clampScalar(e,t){return this.x=Math.max(e,Math.min(t,this.x)),this.y=Math.max(e,Math.min(t,this.y)),this.z=Math.max(e,Math.min(t,this.z)),this.w=Math.max(e,Math.min(t,this.w)),this}clampLength(e,t){let i=this.length();return this.divideScalar(i||1).multiplyScalar(Math.max(e,Math.min(t,i)))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this.z=Math.floor(this.z),this.w=Math.floor(this.w),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this.z=Math.ceil(this.z),this.w=Math.ceil(this.w),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this.z=Math.round(this.z),this.w=Math.round(this.w),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this.z=Math.trunc(this.z),this.w=Math.trunc(this.w),this}negate(){return this.x=-this.x,this.y=-this.y,this.z=-this.z,this.w=-this.w,this}dot(e){return this.x*e.x+this.y*e.y+this.z*e.z+this.w*e.w}lengthSq(){return this.x*this.x+this.y*this.y+this.z*this.z+this.w*this.w}length(){return Math.sqrt(this.x*this.x+this.y*this.y+this.z*this.z+this.w*this.w)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)+Math.abs(this.z)+Math.abs(this.w)}normalize(){return this.divideScalar(this.length()||1)}setLength(e){return this.normalize().multiplyScalar(e)}lerp(e,t){return this.x+=(e.x-this.x)*t,this.y+=(e.y-this.y)*t,this.z+=(e.z-this.z)*t,this.w+=(e.w-this.w)*t,this}lerpVectors(e,t,i){return this.x=e.x+(t.x-e.x)*i,this.y=e.y+(t.y-e.y)*i,this.z=e.z+(t.z-e.z)*i,this.w=e.w+(t.w-e.w)*i,this}equals(e){return e.x===this.x&&e.y===this.y&&e.z===this.z&&e.w===this.w}fromArray(e,t=0){return this.x=e[t],this.y=e[t+1],this.z=e[t+2],this.w=e[t+3],this}toArray(e=[],t=0){return e[t]=this.x,e[t+1]=this.y,e[t+2]=this.z,e[t+3]=this.w,e}fromBufferAttribute(e,t){return this.x=e.getX(t),this.y=e.getY(t),this.z=e.getZ(t),this.w=e.getW(t),this}random(){return this.x=Math.random(),this.y=Math.random(),this.z=Math.random(),this.w=Math.random(),this}*[Symbol.iterator](){yield this.x,yield this.y,yield this.z,yield this.w}},Vc=class extends Hn{constructor(e=1,t=1,i={}){super(),this.isRenderTarget=!0,this.width=e,this.height=t,this.depth=1,this.scissor=new yt(0,0,e,t),this.scissorTest=!1,this.viewport=new yt(0,0,e,t);let n={width:e,height:t,depth:1};i=Object.assign({generateMipmaps:!1,internalFormat:null,minFilter:Wi,depthBuffer:!0,stencilBuffer:!1,resolveDepthBuffer:!0,resolveStencilBuffer:!0,depthTexture:null,samples:0,count:1},i);let r=new gi(n,i.mapping,i.wrapS,i.wrapT,i.magFilter,i.minFilter,i.format,i.type,i.anisotropy,i.colorSpace);r.flipY=!1,r.generateMipmaps=i.generateMipmaps,r.internalFormat=i.internalFormat,this.textures=[];let s=i.count;for(let o=0;o<s;o++)this.textures[o]=r.clone(),this.textures[o].isRenderTargetTexture=!0;this.depthBuffer=i.depthBuffer,this.stencilBuffer=i.stencilBuffer,this.resolveDepthBuffer=i.resolveDepthBuffer,this.resolveStencilBuffer=i.resolveStencilBuffer,this.depthTexture=i.depthTexture,this.samples=i.samples}get texture(){return this.textures[0]}set texture(e){this.textures[0]=e}setSize(e,t,i=1){if(this.width!==e||this.height!==t||this.depth!==i){this.width=e,this.height=t,this.depth=i;for(let n=0,r=this.textures.length;n<r;n++)this.textures[n].image.width=e,this.textures[n].image.height=t,this.textures[n].image.depth=i;this.dispose()}this.viewport.set(0,0,e,t),this.scissor.set(0,0,e,t)}clone(){return new this.constructor().copy(this)}copy(e){this.width=e.width,this.height=e.height,this.depth=e.depth,this.scissor.copy(e.scissor),this.scissorTest=e.scissorTest,this.viewport.copy(e.viewport),this.textures.length=0;for(let i=0,n=e.textures.length;i<n;i++)this.textures[i]=e.textures[i].clone(),this.textures[i].isRenderTargetTexture=!0;let t=Object.assign({},e.texture.image);return this.texture.source=new To(t),this.depthBuffer=e.depthBuffer,this.stencilBuffer=e.stencilBuffer,this.resolveDepthBuffer=e.resolveDepthBuffer,this.resolveStencilBuffer=e.resolveStencilBuffer,e.depthTexture!==null&&(this.depthTexture=e.depthTexture.clone()),this.samples=e.samples,this}dispose(){this.dispatchEvent({type:"dispose"})}},Yi=class extends Vc{constructor(e=1,t=1,i={}){super(e,t,i),this.isWebGLRenderTarget=!0}},wo=class extends gi{constructor(e=null,t=1,i=1,n=1){super(null),this.isDataArrayTexture=!0,this.image={data:e,width:t,height:i,depth:n},this.magFilter=ji,this.minFilter=ji,this.wrapR=es,this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1,this.layerUpdates=new Set}addLayerUpdate(e){this.layerUpdates.add(e)}clearLayerUpdates(){this.layerUpdates.clear()}};var qc=class extends gi{constructor(e=null,t=1,i=1,n=1){super(null),this.isData3DTexture=!0,this.image={data:e,width:t,height:i,depth:n},this.magFilter=ji,this.minFilter=ji,this.wrapR=es,this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1}};var Ri=class{constructor(e=0,t=0,i=0,n=1){this.isQuaternion=!0,this._x=e,this._y=t,this._z=i,this._w=n}static slerpFlat(e,t,i,n,r,s,o){let l=i[n+0],c=i[n+1],h=i[n+2],u=i[n+3],d=r[s+0],p=r[s+1],m=r[s+2],x=r[s+3];if(o===0)return e[t+0]=l,e[t+1]=c,e[t+2]=h,void(e[t+3]=u);if(o===1)return e[t+0]=d,e[t+1]=p,e[t+2]=m,void(e[t+3]=x);if(u!==x||l!==d||c!==p||h!==m){let f=1-o,v=l*d+c*p+h*m+u*x,g=v>=0?1:-1,b=1-v*v;if(b>Number.EPSILON){let E=Math.sqrt(b),_=Math.atan2(E,v*g);f=Math.sin(f*_)/E,o=Math.sin(o*_)/E}let y=o*g;if(l=l*f+d*y,c=c*f+p*y,h=h*f+m*y,u=u*f+x*y,f===1-o){let E=1/Math.sqrt(l*l+c*c+h*h+u*u);l*=E,c*=E,h*=E,u*=E}}e[t]=l,e[t+1]=c,e[t+2]=h,e[t+3]=u}static multiplyQuaternionsFlat(e,t,i,n,r,s){let o=i[n],l=i[n+1],c=i[n+2],h=i[n+3],u=r[s],d=r[s+1],p=r[s+2],m=r[s+3];return e[t]=o*m+h*u+l*p-c*d,e[t+1]=l*m+h*d+c*u-o*p,e[t+2]=c*m+h*p+o*d-l*u,e[t+3]=h*m-o*u-l*d-c*p,e}get x(){return this._x}set x(e){this._x=e,this._onChangeCallback()}get y(){return this._y}set y(e){this._y=e,this._onChangeCallback()}get z(){return this._z}set z(e){this._z=e,this._onChangeCallback()}get w(){return this._w}set w(e){this._w=e,this._onChangeCallback()}set(e,t,i,n){return this._x=e,this._y=t,this._z=i,this._w=n,this._onChangeCallback(),this}clone(){return new this.constructor(this._x,this._y,this._z,this._w)}copy(e){return this._x=e.x,this._y=e.y,this._z=e.z,this._w=e.w,this._onChangeCallback(),this}setFromEuler(e,t=!0){let i=e._x,n=e._y,r=e._z,s=e._order,o=Math.cos,l=Math.sin,c=o(i/2),h=o(n/2),u=o(r/2),d=l(i/2),p=l(n/2),m=l(r/2);switch(s){case"XYZ":this._x=d*h*u+c*p*m,this._y=c*p*u-d*h*m,this._z=c*h*m+d*p*u,this._w=c*h*u-d*p*m;break;case"YXZ":this._x=d*h*u+c*p*m,this._y=c*p*u-d*h*m,this._z=c*h*m-d*p*u,this._w=c*h*u+d*p*m;break;case"ZXY":this._x=d*h*u-c*p*m,this._y=c*p*u+d*h*m,this._z=c*h*m+d*p*u,this._w=c*h*u-d*p*m;break;case"ZYX":this._x=d*h*u-c*p*m,this._y=c*p*u+d*h*m,this._z=c*h*m-d*p*u,this._w=c*h*u+d*p*m;break;case"YZX":this._x=d*h*u+c*p*m,this._y=c*p*u+d*h*m,this._z=c*h*m-d*p*u,this._w=c*h*u-d*p*m;break;case"XZY":this._x=d*h*u-c*p*m,this._y=c*p*u-d*h*m,this._z=c*h*m+d*p*u,this._w=c*h*u+d*p*m;break;default:console.warn("THREE.Quaternion: .setFromEuler() encountered an unknown order: "+s)}return t===!0&&this._onChangeCallback(),this}setFromAxisAngle(e,t){let i=t/2,n=Math.sin(i);return this._x=e.x*n,this._y=e.y*n,this._z=e.z*n,this._w=Math.cos(i),this._onChangeCallback(),this}setFromRotationMatrix(e){let t=e.elements,i=t[0],n=t[4],r=t[8],s=t[1],o=t[5],l=t[9],c=t[2],h=t[6],u=t[10],d=i+o+u;if(d>0){let p=.5/Math.sqrt(d+1);this._w=.25/p,this._x=(h-l)*p,this._y=(r-c)*p,this._z=(s-n)*p}else if(i>o&&i>u){let p=2*Math.sqrt(1+i-o-u);this._w=(h-l)/p,this._x=.25*p,this._y=(n+s)/p,this._z=(r+c)/p}else if(o>u){let p=2*Math.sqrt(1+o-i-u);this._w=(r-c)/p,this._x=(n+s)/p,this._y=.25*p,this._z=(l+h)/p}else{let p=2*Math.sqrt(1+u-i-o);this._w=(s-n)/p,this._x=(r+c)/p,this._y=(l+h)/p,this._z=.25*p}return this._onChangeCallback(),this}setFromUnitVectors(e,t){let i=e.dot(t)+1;return i<Number.EPSILON?(i=0,Math.abs(e.x)>Math.abs(e.z)?(this._x=-e.y,this._y=e.x,this._z=0,this._w=i):(this._x=0,this._y=-e.z,this._z=e.y,this._w=i)):(this._x=e.y*t.z-e.z*t.y,this._y=e.z*t.x-e.x*t.z,this._z=e.x*t.y-e.y*t.x,this._w=i),this.normalize()}angleTo(e){return 2*Math.acos(Math.abs(Jt(this.dot(e),-1,1)))}rotateTowards(e,t){let i=this.angleTo(e);if(i===0)return this;let n=Math.min(1,t/i);return this.slerp(e,n),this}identity(){return this.set(0,0,0,1)}invert(){return this.conjugate()}conjugate(){return this._x*=-1,this._y*=-1,this._z*=-1,this._onChangeCallback(),this}dot(e){return this._x*e._x+this._y*e._y+this._z*e._z+this._w*e._w}lengthSq(){return this._x*this._x+this._y*this._y+this._z*this._z+this._w*this._w}length(){return Math.sqrt(this._x*this._x+this._y*this._y+this._z*this._z+this._w*this._w)}normalize(){let e=this.length();return e===0?(this._x=0,this._y=0,this._z=0,this._w=1):(e=1/e,this._x=this._x*e,this._y=this._y*e,this._z=this._z*e,this._w=this._w*e),this._onChangeCallback(),this}multiply(e){return this.multiplyQuaternions(this,e)}premultiply(e){return this.multiplyQuaternions(e,this)}multiplyQuaternions(e,t){let i=e._x,n=e._y,r=e._z,s=e._w,o=t._x,l=t._y,c=t._z,h=t._w;return this._x=i*h+s*o+n*c-r*l,this._y=n*h+s*l+r*o-i*c,this._z=r*h+s*c+i*l-n*o,this._w=s*h-i*o-n*l-r*c,this._onChangeCallback(),this}slerp(e,t){if(t===0)return this;if(t===1)return this.copy(e);let i=this._x,n=this._y,r=this._z,s=this._w,o=s*e._w+i*e._x+n*e._y+r*e._z;if(o<0?(this._w=-e._w,this._x=-e._x,this._y=-e._y,this._z=-e._z,o=-o):this.copy(e),o>=1)return this._w=s,this._x=i,this._y=n,this._z=r,this;let l=1-o*o;if(l<=Number.EPSILON){let p=1-t;return this._w=p*s+t*this._w,this._x=p*i+t*this._x,this._y=p*n+t*this._y,this._z=p*r+t*this._z,this.normalize(),this}let c=Math.sqrt(l),h=Math.atan2(c,o),u=Math.sin((1-t)*h)/c,d=Math.sin(t*h)/c;return this._w=s*u+this._w*d,this._x=i*u+this._x*d,this._y=n*u+this._y*d,this._z=r*u+this._z*d,this._onChangeCallback(),this}slerpQuaternions(e,t,i){return this.copy(e).slerp(t,i)}random(){let e=2*Math.PI*Math.random(),t=2*Math.PI*Math.random(),i=Math.random(),n=Math.sqrt(1-i),r=Math.sqrt(i);return this.set(n*Math.sin(e),n*Math.cos(e),r*Math.sin(t),r*Math.cos(t))}equals(e){return e._x===this._x&&e._y===this._y&&e._z===this._z&&e._w===this._w}fromArray(e,t=0){return this._x=e[t],this._y=e[t+1],this._z=e[t+2],this._w=e[t+3],this._onChangeCallback(),this}toArray(e=[],t=0){return e[t]=this._x,e[t+1]=this._y,e[t+2]=this._z,e[t+3]=this._w,e}fromBufferAttribute(e,t){return this._x=e.getX(t),this._y=e.getY(t),this._z=e.getZ(t),this._w=e.getW(t),this._onChangeCallback(),this}toJSON(){return this.toArray()}_onChange(e){return this._onChangeCallback=e,this}_onChangeCallback(){}*[Symbol.iterator](){yield this._x,yield this._y,yield this._z,yield this._w}},R=class a{constructor(e=0,t=0,i=0){a.prototype.isVector3=!0,this.x=e,this.y=t,this.z=i}set(e,t,i){return i===void 0&&(i=this.z),this.x=e,this.y=t,this.z=i,this}setScalar(e){return this.x=e,this.y=e,this.z=e,this}setX(e){return this.x=e,this}setY(e){return this.y=e,this}setZ(e){return this.z=e,this}setComponent(e,t){switch(e){case 0:this.x=t;break;case 1:this.y=t;break;case 2:this.z=t;break;default:throw new Error("index is out of range: "+e)}return this}getComponent(e){switch(e){case 0:return this.x;case 1:return this.y;case 2:return this.z;default:throw new Error("index is out of range: "+e)}}clone(){return new this.constructor(this.x,this.y,this.z)}copy(e){return this.x=e.x,this.y=e.y,this.z=e.z,this}add(e){return this.x+=e.x,this.y+=e.y,this.z+=e.z,this}addScalar(e){return this.x+=e,this.y+=e,this.z+=e,this}addVectors(e,t){return this.x=e.x+t.x,this.y=e.y+t.y,this.z=e.z+t.z,this}addScaledVector(e,t){return this.x+=e.x*t,this.y+=e.y*t,this.z+=e.z*t,this}sub(e){return this.x-=e.x,this.y-=e.y,this.z-=e.z,this}subScalar(e){return this.x-=e,this.y-=e,this.z-=e,this}subVectors(e,t){return this.x=e.x-t.x,this.y=e.y-t.y,this.z=e.z-t.z,this}multiply(e){return this.x*=e.x,this.y*=e.y,this.z*=e.z,this}multiplyScalar(e){return this.x*=e,this.y*=e,this.z*=e,this}multiplyVectors(e,t){return this.x=e.x*t.x,this.y=e.y*t.y,this.z=e.z*t.z,this}applyEuler(e){return this.applyQuaternion(Ru.setFromEuler(e))}applyAxisAngle(e,t){return this.applyQuaternion(Ru.setFromAxisAngle(e,t))}applyMatrix3(e){let t=this.x,i=this.y,n=this.z,r=e.elements;return this.x=r[0]*t+r[3]*i+r[6]*n,this.y=r[1]*t+r[4]*i+r[7]*n,this.z=r[2]*t+r[5]*i+r[8]*n,this}applyNormalMatrix(e){return this.applyMatrix3(e).normalize()}applyMatrix4(e){let t=this.x,i=this.y,n=this.z,r=e.elements,s=1/(r[3]*t+r[7]*i+r[11]*n+r[15]);return this.x=(r[0]*t+r[4]*i+r[8]*n+r[12])*s,this.y=(r[1]*t+r[5]*i+r[9]*n+r[13])*s,this.z=(r[2]*t+r[6]*i+r[10]*n+r[14])*s,this}applyQuaternion(e){let t=this.x,i=this.y,n=this.z,r=e.x,s=e.y,o=e.z,l=e.w,c=2*(s*n-o*i),h=2*(o*t-r*n),u=2*(r*i-s*t);return this.x=t+l*c+s*u-o*h,this.y=i+l*h+o*c-r*u,this.z=n+l*u+r*h-s*c,this}project(e){return this.applyMatrix4(e.matrixWorldInverse).applyMatrix4(e.projectionMatrix)}unproject(e){return this.applyMatrix4(e.projectionMatrixInverse).applyMatrix4(e.matrixWorld)}transformDirection(e){let t=this.x,i=this.y,n=this.z,r=e.elements;return this.x=r[0]*t+r[4]*i+r[8]*n,this.y=r[1]*t+r[5]*i+r[9]*n,this.z=r[2]*t+r[6]*i+r[10]*n,this.normalize()}divide(e){return this.x/=e.x,this.y/=e.y,this.z/=e.z,this}divideScalar(e){return this.multiplyScalar(1/e)}min(e){return this.x=Math.min(this.x,e.x),this.y=Math.min(this.y,e.y),this.z=Math.min(this.z,e.z),this}max(e){return this.x=Math.max(this.x,e.x),this.y=Math.max(this.y,e.y),this.z=Math.max(this.z,e.z),this}clamp(e,t){return this.x=Math.max(e.x,Math.min(t.x,this.x)),this.y=Math.max(e.y,Math.min(t.y,this.y)),this.z=Math.max(e.z,Math.min(t.z,this.z)),this}clampScalar(e,t){return this.x=Math.max(e,Math.min(t,this.x)),this.y=Math.max(e,Math.min(t,this.y)),this.z=Math.max(e,Math.min(t,this.z)),this}clampLength(e,t){let i=this.length();return this.divideScalar(i||1).multiplyScalar(Math.max(e,Math.min(t,i)))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this.z=Math.floor(this.z),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this.z=Math.ceil(this.z),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this.z=Math.round(this.z),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this.z=Math.trunc(this.z),this}negate(){return this.x=-this.x,this.y=-this.y,this.z=-this.z,this}dot(e){return this.x*e.x+this.y*e.y+this.z*e.z}lengthSq(){return this.x*this.x+this.y*this.y+this.z*this.z}length(){return Math.sqrt(this.x*this.x+this.y*this.y+this.z*this.z)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)+Math.abs(this.z)}normalize(){return this.divideScalar(this.length()||1)}setLength(e){return this.normalize().multiplyScalar(e)}lerp(e,t){return this.x+=(e.x-this.x)*t,this.y+=(e.y-this.y)*t,this.z+=(e.z-this.z)*t,this}lerpVectors(e,t,i){return this.x=e.x+(t.x-e.x)*i,this.y=e.y+(t.y-e.y)*i,this.z=e.z+(t.z-e.z)*i,this}cross(e){return this.crossVectors(this,e)}crossVectors(e,t){let i=e.x,n=e.y,r=e.z,s=t.x,o=t.y,l=t.z;return this.x=n*l-r*o,this.y=r*s-i*l,this.z=i*o-n*s,this}projectOnVector(e){let t=e.lengthSq();if(t===0)return this.set(0,0,0);let i=e.dot(this)/t;return this.copy(e).multiplyScalar(i)}projectOnPlane(e){return Rl.copy(this).projectOnVector(e),this.sub(Rl)}reflect(e){return this.sub(Rl.copy(e).multiplyScalar(2*this.dot(e)))}angleTo(e){let t=Math.sqrt(this.lengthSq()*e.lengthSq());if(t===0)return Math.PI/2;let i=this.dot(e)/t;return Math.acos(Jt(i,-1,1))}distanceTo(e){return Math.sqrt(this.distanceToSquared(e))}distanceToSquared(e){let t=this.x-e.x,i=this.y-e.y,n=this.z-e.z;return t*t+i*i+n*n}manhattanDistanceTo(e){return Math.abs(this.x-e.x)+Math.abs(this.y-e.y)+Math.abs(this.z-e.z)}setFromSpherical(e){return this.setFromSphericalCoords(e.radius,e.phi,e.theta)}setFromSphericalCoords(e,t,i){let n=Math.sin(t)*e;return this.x=n*Math.sin(i),this.y=Math.cos(t)*e,this.z=n*Math.cos(i),this}setFromCylindrical(e){return this.setFromCylindricalCoords(e.radius,e.theta,e.y)}setFromCylindricalCoords(e,t,i){return this.x=e*Math.sin(t),this.y=i,this.z=e*Math.cos(t),this}setFromMatrixPosition(e){let t=e.elements;return this.x=t[12],this.y=t[13],this.z=t[14],this}setFromMatrixScale(e){let t=this.setFromMatrixColumn(e,0).length(),i=this.setFromMatrixColumn(e,1).length(),n=this.setFromMatrixColumn(e,2).length();return this.x=t,this.y=i,this.z=n,this}setFromMatrixColumn(e,t){return this.fromArray(e.elements,4*t)}setFromMatrix3Column(e,t){return this.fromArray(e.elements,3*t)}setFromEuler(e){return this.x=e._x,this.y=e._y,this.z=e._z,this}setFromColor(e){return this.x=e.r,this.y=e.g,this.z=e.b,this}equals(e){return e.x===this.x&&e.y===this.y&&e.z===this.z}fromArray(e,t=0){return this.x=e[t],this.y=e[t+1],this.z=e[t+2],this}toArray(e=[],t=0){return e[t]=this.x,e[t+1]=this.y,e[t+2]=this.z,e}fromBufferAttribute(e,t){return this.x=e.getX(t),this.y=e.getY(t),this.z=e.getZ(t),this}random(){return this.x=Math.random(),this.y=Math.random(),this.z=Math.random(),this}randomDirection(){let e=Math.random()*Math.PI*2,t=2*Math.random()-1,i=Math.sqrt(1-t*t);return this.x=i*Math.cos(e),this.y=t,this.z=i*Math.sin(e),this}*[Symbol.iterator](){yield this.x,yield this.y,yield this.z}},Rl=new R,Ru=new Ri,Ki=class{constructor(e=new R(1/0,1/0,1/0),t=new R(-1/0,-1/0,-1/0)){this.isBox3=!0,this.min=e,this.max=t}set(e,t){return this.min.copy(e),this.max.copy(t),this}setFromArray(e){this.makeEmpty();for(let t=0,i=e.length;t<i;t+=3)this.expandByPoint(Gi.fromArray(e,t));return this}setFromBufferAttribute(e){this.makeEmpty();for(let t=0,i=e.count;t<i;t++)this.expandByPoint(Gi.fromBufferAttribute(e,t));return this}setFromPoints(e){this.makeEmpty();for(let t=0,i=e.length;t<i;t++)this.expandByPoint(e[t]);return this}setFromCenterAndSize(e,t){let i=Gi.copy(t).multiplyScalar(.5);return this.min.copy(e).sub(i),this.max.copy(e).add(i),this}setFromObject(e,t=!1){return this.makeEmpty(),this.expandByObject(e,t)}clone(){return new this.constructor().copy(this)}copy(e){return this.min.copy(e.min),this.max.copy(e.max),this}makeEmpty(){return this.min.x=this.min.y=this.min.z=1/0,this.max.x=this.max.y=this.max.z=-1/0,this}isEmpty(){return this.max.x<this.min.x||this.max.y<this.min.y||this.max.z<this.min.z}getCenter(e){return this.isEmpty()?e.set(0,0,0):e.addVectors(this.min,this.max).multiplyScalar(.5)}getSize(e){return this.isEmpty()?e.set(0,0,0):e.subVectors(this.max,this.min)}expandByPoint(e){return this.min.min(e),this.max.max(e),this}expandByVector(e){return this.min.sub(e),this.max.add(e),this}expandByScalar(e){return this.min.addScalar(-e),this.max.addScalar(e),this}expandByObject(e,t=!1){e.updateWorldMatrix(!1,!1);let i=e.geometry;if(i!==void 0){let r=i.getAttribute("position");if(t===!0&&r!==void 0&&e.isInstancedMesh!==!0)for(let s=0,o=r.count;s<o;s++)e.isMesh===!0?e.getVertexPosition(s,Gi):Gi.fromBufferAttribute(r,s),Gi.applyMatrix4(e.matrixWorld),this.expandByPoint(Gi);else e.boundingBox!==void 0?(e.boundingBox===null&&e.computeBoundingBox(),Us.copy(e.boundingBox)):(i.boundingBox===null&&i.computeBoundingBox(),Us.copy(i.boundingBox)),Us.applyMatrix4(e.matrixWorld),this.union(Us)}let n=e.children;for(let r=0,s=n.length;r<s;r++)this.expandByObject(n[r],t);return this}containsPoint(e){return e.x>=this.min.x&&e.x<=this.max.x&&e.y>=this.min.y&&e.y<=this.max.y&&e.z>=this.min.z&&e.z<=this.max.z}containsBox(e){return this.min.x<=e.min.x&&e.max.x<=this.max.x&&this.min.y<=e.min.y&&e.max.y<=this.max.y&&this.min.z<=e.min.z&&e.max.z<=this.max.z}getParameter(e,t){return t.set((e.x-this.min.x)/(this.max.x-this.min.x),(e.y-this.min.y)/(this.max.y-this.min.y),(e.z-this.min.z)/(this.max.z-this.min.z))}intersectsBox(e){return e.max.x>=this.min.x&&e.min.x<=this.max.x&&e.max.y>=this.min.y&&e.min.y<=this.max.y&&e.max.z>=this.min.z&&e.min.z<=this.max.z}intersectsSphere(e){return this.clampPoint(e.center,Gi),Gi.distanceToSquared(e.center)<=e.radius*e.radius}intersectsPlane(e){let t,i;return e.normal.x>0?(t=e.normal.x*this.min.x,i=e.normal.x*this.max.x):(t=e.normal.x*this.max.x,i=e.normal.x*this.min.x),e.normal.y>0?(t+=e.normal.y*this.min.y,i+=e.normal.y*this.max.y):(t+=e.normal.y*this.max.y,i+=e.normal.y*this.min.y),e.normal.z>0?(t+=e.normal.z*this.min.z,i+=e.normal.z*this.max.z):(t+=e.normal.z*this.max.z,i+=e.normal.z*this.min.z),t<=-e.constant&&i>=-e.constant}intersectsTriangle(e){if(this.isEmpty())return!1;this.getCenter(zr),zs.subVectors(this.max,zr),Da.subVectors(e.a,zr),Ua.subVectors(e.b,zr),za.subVectors(e.c,zr),zn.subVectors(Ua,Da),Nn.subVectors(za,Ua),ia.subVectors(Da,za);let t=[0,-zn.z,zn.y,0,-Nn.z,Nn.y,0,-ia.z,ia.y,zn.z,0,-zn.x,Nn.z,0,-Nn.x,ia.z,0,-ia.x,-zn.y,zn.x,0,-Nn.y,Nn.x,0,-ia.y,ia.x,0];return!!Cl(t,Da,Ua,za,zs)&&(t=[1,0,0,0,1,0,0,0,1],!!Cl(t,Da,Ua,za,zs)&&(Ns.crossVectors(zn,Nn),t=[Ns.x,Ns.y,Ns.z],Cl(t,Da,Ua,za,zs)))}clampPoint(e,t){return t.copy(e).clamp(this.min,this.max)}distanceToPoint(e){return this.clampPoint(e,Gi).distanceTo(e)}getBoundingSphere(e){return this.isEmpty()?e.makeEmpty():(this.getCenter(e.center),e.radius=.5*this.getSize(Gi).length()),e}intersect(e){return this.min.max(e.min),this.max.min(e.max),this.isEmpty()&&this.makeEmpty(),this}union(e){return this.min.min(e.min),this.max.max(e.max),this}applyMatrix4(e){return this.isEmpty()||(vn[0].set(this.min.x,this.min.y,this.min.z).applyMatrix4(e),vn[1].set(this.min.x,this.min.y,this.max.z).applyMatrix4(e),vn[2].set(this.min.x,this.max.y,this.min.z).applyMatrix4(e),vn[3].set(this.min.x,this.max.y,this.max.z).applyMatrix4(e),vn[4].set(this.max.x,this.min.y,this.min.z).applyMatrix4(e),vn[5].set(this.max.x,this.min.y,this.max.z).applyMatrix4(e),vn[6].set(this.max.x,this.max.y,this.min.z).applyMatrix4(e),vn[7].set(this.max.x,this.max.y,this.max.z).applyMatrix4(e),this.setFromPoints(vn)),this}translate(e){return this.min.add(e),this.max.add(e),this}equals(e){return e.min.equals(this.min)&&e.max.equals(this.max)}},vn=[new R,new R,new R,new R,new R,new R,new R,new R],Gi=new R,Us=new Ki,Da=new R,Ua=new R,za=new R,zn=new R,Nn=new R,ia=new R,zr=new R,zs=new R,Ns=new R,na=new R;function Cl(a,e,t,i,n){for(let r=0,s=a.length-3;r<=s;r+=3){na.fromArray(a,r);let o=n.x*Math.abs(na.x)+n.y*Math.abs(na.y)+n.z*Math.abs(na.z),l=e.dot(na),c=t.dot(na),h=i.dot(na);if(Math.max(-Math.max(l,c,h),Math.min(l,c,h))>o)return!1}return!0}var Of=new Ki,Nr=new R,kl=new R,Ci=class{constructor(e=new R,t=-1){this.isSphere=!0,this.center=e,this.radius=t}set(e,t){return this.center.copy(e),this.radius=t,this}setFromPoints(e,t){let i=this.center;t!==void 0?i.copy(t):Of.setFromPoints(e).getCenter(i);let n=0;for(let r=0,s=e.length;r<s;r++)n=Math.max(n,i.distanceToSquared(e[r]));return this.radius=Math.sqrt(n),this}copy(e){return this.center.copy(e.center),this.radius=e.radius,this}isEmpty(){return this.radius<0}makeEmpty(){return this.center.set(0,0,0),this.radius=-1,this}containsPoint(e){return e.distanceToSquared(this.center)<=this.radius*this.radius}distanceToPoint(e){return e.distanceTo(this.center)-this.radius}intersectsSphere(e){let t=this.radius+e.radius;return e.center.distanceToSquared(this.center)<=t*t}intersectsBox(e){return e.intersectsSphere(this)}intersectsPlane(e){return Math.abs(e.distanceToPoint(this.center))<=this.radius}clampPoint(e,t){let i=this.center.distanceToSquared(e);return t.copy(e),i>this.radius*this.radius&&(t.sub(this.center).normalize(),t.multiplyScalar(this.radius).add(this.center)),t}getBoundingBox(e){return this.isEmpty()?(e.makeEmpty(),e):(e.set(this.center,this.center),e.expandByScalar(this.radius),e)}applyMatrix4(e){return this.center.applyMatrix4(e),this.radius=this.radius*e.getMaxScaleOnAxis(),this}translate(e){return this.center.add(e),this}expandByPoint(e){if(this.isEmpty())return this.center.copy(e),this.radius=0,this;Nr.subVectors(e,this.center);let t=Nr.lengthSq();if(t>this.radius*this.radius){let i=Math.sqrt(t),n=.5*(i-this.radius);this.center.addScaledVector(Nr,n/i),this.radius+=n}return this}union(e){return e.isEmpty()?this:this.isEmpty()?(this.copy(e),this):(this.center.equals(e.center)===!0?this.radius=Math.max(this.radius,e.radius):(kl.subVectors(e.center,this.center).setLength(e.radius),this.expandByPoint(Nr.copy(e.center).add(kl)),this.expandByPoint(Nr.copy(e.center).sub(kl))),this)}equals(e){return e.center.equals(this.center)&&e.radius===this.radius}clone(){return new this.constructor().copy(this)}},bn=new R,Pl=new R,Fs=new R,Fn=new R,Ll=new R,Os=new R,Il=new R,lr=class{constructor(e=new R,t=new R(0,0,-1)){this.origin=e,this.direction=t}set(e,t){return this.origin.copy(e),this.direction.copy(t),this}copy(e){return this.origin.copy(e.origin),this.direction.copy(e.direction),this}at(e,t){return t.copy(this.origin).addScaledVector(this.direction,e)}lookAt(e){return this.direction.copy(e).sub(this.origin).normalize(),this}recast(e){return this.origin.copy(this.at(e,bn)),this}closestPointToPoint(e,t){t.subVectors(e,this.origin);let i=t.dot(this.direction);return i<0?t.copy(this.origin):t.copy(this.origin).addScaledVector(this.direction,i)}distanceToPoint(e){return Math.sqrt(this.distanceSqToPoint(e))}distanceSqToPoint(e){let t=bn.subVectors(e,this.origin).dot(this.direction);return t<0?this.origin.distanceToSquared(e):(bn.copy(this.origin).addScaledVector(this.direction,t),bn.distanceToSquared(e))}distanceSqToSegment(e,t,i,n){Pl.copy(e).add(t).multiplyScalar(.5),Fs.copy(t).sub(e).normalize(),Fn.copy(this.origin).sub(Pl);let r=.5*e.distanceTo(t),s=-this.direction.dot(Fs),o=Fn.dot(this.direction),l=-Fn.dot(Fs),c=Fn.lengthSq(),h=Math.abs(1-s*s),u,d,p,m;if(h>0)if(u=s*l-o,d=s*o-l,m=r*h,u>=0)if(d>=-m)if(d<=m){let x=1/h;u*=x,d*=x,p=u*(u+s*d+2*o)+d*(s*u+d+2*l)+c}else d=r,u=Math.max(0,-(s*d+o)),p=-u*u+d*(d+2*l)+c;else d=-r,u=Math.max(0,-(s*d+o)),p=-u*u+d*(d+2*l)+c;else d<=-m?(u=Math.max(0,-(-s*r+o)),d=u>0?-r:Math.min(Math.max(-r,-l),r),p=-u*u+d*(d+2*l)+c):d<=m?(u=0,d=Math.min(Math.max(-r,-l),r),p=d*(d+2*l)+c):(u=Math.max(0,-(s*r+o)),d=u>0?r:Math.min(Math.max(-r,-l),r),p=-u*u+d*(d+2*l)+c);else d=s>0?-r:r,u=Math.max(0,-(s*d+o)),p=-u*u+d*(d+2*l)+c;return i&&i.copy(this.origin).addScaledVector(this.direction,u),n&&n.copy(Pl).addScaledVector(Fs,d),p}intersectSphere(e,t){bn.subVectors(e.center,this.origin);let i=bn.dot(this.direction),n=bn.dot(bn)-i*i,r=e.radius*e.radius;if(n>r)return null;let s=Math.sqrt(r-n),o=i-s,l=i+s;return l<0?null:o<0?this.at(l,t):this.at(o,t)}intersectsSphere(e){return this.distanceSqToPoint(e.center)<=e.radius*e.radius}distanceToPlane(e){let t=e.normal.dot(this.direction);if(t===0)return e.distanceToPoint(this.origin)===0?0:null;let i=-(this.origin.dot(e.normal)+e.constant)/t;return i>=0?i:null}intersectPlane(e,t){let i=this.distanceToPlane(e);return i===null?null:this.at(i,t)}intersectsPlane(e){let t=e.distanceToPoint(this.origin);return t===0?!0:e.normal.dot(this.direction)*t<0}intersectBox(e,t){let i,n,r,s,o,l,c=1/this.direction.x,h=1/this.direction.y,u=1/this.direction.z,d=this.origin;return c>=0?(i=(e.min.x-d.x)*c,n=(e.max.x-d.x)*c):(i=(e.max.x-d.x)*c,n=(e.min.x-d.x)*c),h>=0?(r=(e.min.y-d.y)*h,s=(e.max.y-d.y)*h):(r=(e.max.y-d.y)*h,s=(e.min.y-d.y)*h),i>s||r>n?null:((r>i||isNaN(i))&&(i=r),(s<n||isNaN(n))&&(n=s),u>=0?(o=(e.min.z-d.z)*u,l=(e.max.z-d.z)*u):(o=(e.max.z-d.z)*u,l=(e.min.z-d.z)*u),i>l||o>n?null:((o>i||i!=i)&&(i=o),(l<n||n!=n)&&(n=l),n<0?null:this.at(i>=0?i:n,t)))}intersectsBox(e){return this.intersectBox(e,bn)!==null}intersectTriangle(e,t,i,n,r){Ll.subVectors(t,e),Os.subVectors(i,e),Il.crossVectors(Ll,Os);let s,o=this.direction.dot(Il);if(o>0){if(n)return null;s=1}else{if(!(o<0))return null;s=-1,o=-o}Fn.subVectors(this.origin,e);let l=s*this.direction.dot(Os.crossVectors(Fn,Os));if(l<0)return null;let c=s*this.direction.dot(Ll.cross(Fn));if(c<0||l+c>o)return null;let h=-s*Fn.dot(Il);return h<0?null:this.at(h/o,r)}applyMatrix4(e){return this.origin.applyMatrix4(e),this.direction.transformDirection(e),this}equals(e){return e.origin.equals(this.origin)&&e.direction.equals(this.direction)}clone(){return new this.constructor().copy(this)}},et=class a{constructor(e,t,i,n,r,s,o,l,c,h,u,d,p,m,x,f){a.prototype.isMatrix4=!0,this.elements=[1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1],e!==void 0&&this.set(e,t,i,n,r,s,o,l,c,h,u,d,p,m,x,f)}set(e,t,i,n,r,s,o,l,c,h,u,d,p,m,x,f){let v=this.elements;return v[0]=e,v[4]=t,v[8]=i,v[12]=n,v[1]=r,v[5]=s,v[9]=o,v[13]=l,v[2]=c,v[6]=h,v[10]=u,v[14]=d,v[3]=p,v[7]=m,v[11]=x,v[15]=f,this}identity(){return this.set(1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1),this}clone(){return new a().fromArray(this.elements)}copy(e){let t=this.elements,i=e.elements;return t[0]=i[0],t[1]=i[1],t[2]=i[2],t[3]=i[3],t[4]=i[4],t[5]=i[5],t[6]=i[6],t[7]=i[7],t[8]=i[8],t[9]=i[9],t[10]=i[10],t[11]=i[11],t[12]=i[12],t[13]=i[13],t[14]=i[14],t[15]=i[15],this}copyPosition(e){let t=this.elements,i=e.elements;return t[12]=i[12],t[13]=i[13],t[14]=i[14],this}setFromMatrix3(e){let t=e.elements;return this.set(t[0],t[3],t[6],0,t[1],t[4],t[7],0,t[2],t[5],t[8],0,0,0,0,1),this}extractBasis(e,t,i){return e.setFromMatrixColumn(this,0),t.setFromMatrixColumn(this,1),i.setFromMatrixColumn(this,2),this}makeBasis(e,t,i){return this.set(e.x,t.x,i.x,0,e.y,t.y,i.y,0,e.z,t.z,i.z,0,0,0,0,1),this}extractRotation(e){let t=this.elements,i=e.elements,n=1/Na.setFromMatrixColumn(e,0).length(),r=1/Na.setFromMatrixColumn(e,1).length(),s=1/Na.setFromMatrixColumn(e,2).length();return t[0]=i[0]*n,t[1]=i[1]*n,t[2]=i[2]*n,t[3]=0,t[4]=i[4]*r,t[5]=i[5]*r,t[6]=i[6]*r,t[7]=0,t[8]=i[8]*s,t[9]=i[9]*s,t[10]=i[10]*s,t[11]=0,t[12]=0,t[13]=0,t[14]=0,t[15]=1,this}makeRotationFromEuler(e){let t=this.elements,i=e.x,n=e.y,r=e.z,s=Math.cos(i),o=Math.sin(i),l=Math.cos(n),c=Math.sin(n),h=Math.cos(r),u=Math.sin(r);if(e.order==="XYZ"){let d=s*h,p=s*u,m=o*h,x=o*u;t[0]=l*h,t[4]=-l*u,t[8]=c,t[1]=p+m*c,t[5]=d-x*c,t[9]=-o*l,t[2]=x-d*c,t[6]=m+p*c,t[10]=s*l}else if(e.order==="YXZ"){let d=l*h,p=l*u,m=c*h,x=c*u;t[0]=d+x*o,t[4]=m*o-p,t[8]=s*c,t[1]=s*u,t[5]=s*h,t[9]=-o,t[2]=p*o-m,t[6]=x+d*o,t[10]=s*l}else if(e.order==="ZXY"){let d=l*h,p=l*u,m=c*h,x=c*u;t[0]=d-x*o,t[4]=-s*u,t[8]=m+p*o,t[1]=p+m*o,t[5]=s*h,t[9]=x-d*o,t[2]=-s*c,t[6]=o,t[10]=s*l}else if(e.order==="ZYX"){let d=s*h,p=s*u,m=o*h,x=o*u;t[0]=l*h,t[4]=m*c-p,t[8]=d*c+x,t[1]=l*u,t[5]=x*c+d,t[9]=p*c-m,t[2]=-c,t[6]=o*l,t[10]=s*l}else if(e.order==="YZX"){let d=s*l,p=s*c,m=o*l,x=o*c;t[0]=l*h,t[4]=x-d*u,t[8]=m*u+p,t[1]=u,t[5]=s*h,t[9]=-o*h,t[2]=-c*h,t[6]=p*u+m,t[10]=d-x*u}else if(e.order==="XZY"){let d=s*l,p=s*c,m=o*l,x=o*c;t[0]=l*h,t[4]=-u,t[8]=c*h,t[1]=d*u+x,t[5]=s*h,t[9]=p*u-m,t[2]=m*u-p,t[6]=o*h,t[10]=x*u+d}return t[3]=0,t[7]=0,t[11]=0,t[12]=0,t[13]=0,t[14]=0,t[15]=1,this}makeRotationFromQuaternion(e){return this.compose(Bf,e,Gf)}lookAt(e,t,i){let n=this.elements;return Ei.subVectors(e,t),Ei.lengthSq()===0&&(Ei.z=1),Ei.normalize(),On.crossVectors(i,Ei),On.lengthSq()===0&&(Math.abs(i.z)===1?Ei.x+=1e-4:Ei.z+=1e-4,Ei.normalize(),On.crossVectors(i,Ei)),On.normalize(),Bs.crossVectors(Ei,On),n[0]=On.x,n[4]=Bs.x,n[8]=Ei.x,n[1]=On.y,n[5]=Bs.y,n[9]=Ei.y,n[2]=On.z,n[6]=Bs.z,n[10]=Ei.z,this}multiply(e){return this.multiplyMatrices(this,e)}premultiply(e){return this.multiplyMatrices(e,this)}multiplyMatrices(e,t){let i=e.elements,n=t.elements,r=this.elements,s=i[0],o=i[4],l=i[8],c=i[12],h=i[1],u=i[5],d=i[9],p=i[13],m=i[2],x=i[6],f=i[10],v=i[14],g=i[3],b=i[7],y=i[11],E=i[15],_=n[0],k=n[4],D=n[8],z=n[12],O=n[1],B=n[5],G=n[9],$=n[13],H=n[2],W=n[6],j=n[10],re=n[14],ne=n[3],ge=n[7],Ae=n[11],ae=n[15];return r[0]=s*_+o*O+l*H+c*ne,r[4]=s*k+o*B+l*W+c*ge,r[8]=s*D+o*G+l*j+c*Ae,r[12]=s*z+o*$+l*re+c*ae,r[1]=h*_+u*O+d*H+p*ne,r[5]=h*k+u*B+d*W+p*ge,r[9]=h*D+u*G+d*j+p*Ae,r[13]=h*z+u*$+d*re+p*ae,r[2]=m*_+x*O+f*H+v*ne,r[6]=m*k+x*B+f*W+v*ge,r[10]=m*D+x*G+f*j+v*Ae,r[14]=m*z+x*$+f*re+v*ae,r[3]=g*_+b*O+y*H+E*ne,r[7]=g*k+b*B+y*W+E*ge,r[11]=g*D+b*G+y*j+E*Ae,r[15]=g*z+b*$+y*re+E*ae,this}multiplyScalar(e){let t=this.elements;return t[0]*=e,t[4]*=e,t[8]*=e,t[12]*=e,t[1]*=e,t[5]*=e,t[9]*=e,t[13]*=e,t[2]*=e,t[6]*=e,t[10]*=e,t[14]*=e,t[3]*=e,t[7]*=e,t[11]*=e,t[15]*=e,this}determinant(){let e=this.elements,t=e[0],i=e[4],n=e[8],r=e[12],s=e[1],o=e[5],l=e[9],c=e[13],h=e[2],u=e[6],d=e[10],p=e[14];return e[3]*(+r*l*u-n*c*u-r*o*d+i*c*d+n*o*p-i*l*p)+e[7]*(+t*l*p-t*c*d+r*s*d-n*s*p+n*c*h-r*l*h)+e[11]*(+t*c*u-t*o*p-r*s*u+i*s*p+r*o*h-i*c*h)+e[15]*(-n*o*h-t*l*u+t*o*d+n*s*u-i*s*d+i*l*h)}transpose(){let e=this.elements,t;return t=e[1],e[1]=e[4],e[4]=t,t=e[2],e[2]=e[8],e[8]=t,t=e[6],e[6]=e[9],e[9]=t,t=e[3],e[3]=e[12],e[12]=t,t=e[7],e[7]=e[13],e[13]=t,t=e[11],e[11]=e[14],e[14]=t,this}setPosition(e,t,i){let n=this.elements;return e.isVector3?(n[12]=e.x,n[13]=e.y,n[14]=e.z):(n[12]=e,n[13]=t,n[14]=i),this}invert(){let e=this.elements,t=e[0],i=e[1],n=e[2],r=e[3],s=e[4],o=e[5],l=e[6],c=e[7],h=e[8],u=e[9],d=e[10],p=e[11],m=e[12],x=e[13],f=e[14],v=e[15],g=u*f*c-x*d*c+x*l*p-o*f*p-u*l*v+o*d*v,b=m*d*c-h*f*c-m*l*p+s*f*p+h*l*v-s*d*v,y=h*x*c-m*u*c+m*o*p-s*x*p-h*o*v+s*u*v,E=m*u*l-h*x*l-m*o*d+s*x*d+h*o*f-s*u*f,_=t*g+i*b+n*y+r*E;if(_===0)return this.set(0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0);let k=1/_;return e[0]=g*k,e[1]=(x*d*r-u*f*r-x*n*p+i*f*p+u*n*v-i*d*v)*k,e[2]=(o*f*r-x*l*r+x*n*c-i*f*c-o*n*v+i*l*v)*k,e[3]=(u*l*r-o*d*r-u*n*c+i*d*c+o*n*p-i*l*p)*k,e[4]=b*k,e[5]=(h*f*r-m*d*r+m*n*p-t*f*p-h*n*v+t*d*v)*k,e[6]=(m*l*r-s*f*r-m*n*c+t*f*c+s*n*v-t*l*v)*k,e[7]=(s*d*r-h*l*r+h*n*c-t*d*c-s*n*p+t*l*p)*k,e[8]=y*k,e[9]=(m*u*r-h*x*r-m*i*p+t*x*p+h*i*v-t*u*v)*k,e[10]=(s*x*r-m*o*r+m*i*c-t*x*c-s*i*v+t*o*v)*k,e[11]=(h*o*r-s*u*r-h*i*c+t*u*c+s*i*p-t*o*p)*k,e[12]=E*k,e[13]=(h*x*n-m*u*n+m*i*d-t*x*d-h*i*f+t*u*f)*k,e[14]=(m*o*n-s*x*n-m*i*l+t*x*l+s*i*f-t*o*f)*k,e[15]=(s*u*n-h*o*n+h*i*l-t*u*l-s*i*d+t*o*d)*k,this}scale(e){let t=this.elements,i=e.x,n=e.y,r=e.z;return t[0]*=i,t[4]*=n,t[8]*=r,t[1]*=i,t[5]*=n,t[9]*=r,t[2]*=i,t[6]*=n,t[10]*=r,t[3]*=i,t[7]*=n,t[11]*=r,this}getMaxScaleOnAxis(){let e=this.elements,t=e[0]*e[0]+e[1]*e[1]+e[2]*e[2],i=e[4]*e[4]+e[5]*e[5]+e[6]*e[6],n=e[8]*e[8]+e[9]*e[9]+e[10]*e[10];return Math.sqrt(Math.max(t,i,n))}makeTranslation(e,t,i){return e.isVector3?this.set(1,0,0,e.x,0,1,0,e.y,0,0,1,e.z,0,0,0,1):this.set(1,0,0,e,0,1,0,t,0,0,1,i,0,0,0,1),this}makeRotationX(e){let t=Math.cos(e),i=Math.sin(e);return this.set(1,0,0,0,0,t,-i,0,0,i,t,0,0,0,0,1),this}makeRotationY(e){let t=Math.cos(e),i=Math.sin(e);return this.set(t,0,i,0,0,1,0,0,-i,0,t,0,0,0,0,1),this}makeRotationZ(e){let t=Math.cos(e),i=Math.sin(e);return this.set(t,-i,0,0,i,t,0,0,0,0,1,0,0,0,0,1),this}makeRotationAxis(e,t){let i=Math.cos(t),n=Math.sin(t),r=1-i,s=e.x,o=e.y,l=e.z,c=r*s,h=r*o;return this.set(c*s+i,c*o-n*l,c*l+n*o,0,c*o+n*l,h*o+i,h*l-n*s,0,c*l-n*o,h*l+n*s,r*l*l+i,0,0,0,0,1),this}makeScale(e,t,i){return this.set(e,0,0,0,0,t,0,0,0,0,i,0,0,0,0,1),this}makeShear(e,t,i,n,r,s){return this.set(1,i,r,0,e,1,s,0,t,n,1,0,0,0,0,1),this}compose(e,t,i){let n=this.elements,r=t._x,s=t._y,o=t._z,l=t._w,c=r+r,h=s+s,u=o+o,d=r*c,p=r*h,m=r*u,x=s*h,f=s*u,v=o*u,g=l*c,b=l*h,y=l*u,E=i.x,_=i.y,k=i.z;return n[0]=(1-(x+v))*E,n[1]=(p+y)*E,n[2]=(m-b)*E,n[3]=0,n[4]=(p-y)*_,n[5]=(1-(d+v))*_,n[6]=(f+g)*_,n[7]=0,n[8]=(m+b)*k,n[9]=(f-g)*k,n[10]=(1-(d+x))*k,n[11]=0,n[12]=e.x,n[13]=e.y,n[14]=e.z,n[15]=1,this}decompose(e,t,i){let n=this.elements,r=Na.set(n[0],n[1],n[2]).length(),s=Na.set(n[4],n[5],n[6]).length(),o=Na.set(n[8],n[9],n[10]).length();this.determinant()<0&&(r=-r),e.x=n[12],e.y=n[13],e.z=n[14],Vi.copy(this);let l=1/r,c=1/s,h=1/o;return Vi.elements[0]*=l,Vi.elements[1]*=l,Vi.elements[2]*=l,Vi.elements[4]*=c,Vi.elements[5]*=c,Vi.elements[6]*=c,Vi.elements[8]*=h,Vi.elements[9]*=h,Vi.elements[10]*=h,t.setFromRotationMatrix(Vi),i.x=r,i.y=s,i.z=o,this}makePerspective(e,t,i,n,r,s,o=2e3){let l=this.elements,c=2*r/(t-e),h=2*r/(i-n),u=(t+e)/(t-e),d=(i+n)/(i-n),p,m;if(o===sr)p=-(s+r)/(s-r),m=-2*s*r/(s-r);else{if(o!==So)throw new Error("THREE.Matrix4.makePerspective(): Invalid coordinate system: "+o);p=-s/(s-r),m=-s*r/(s-r)}return l[0]=c,l[4]=0,l[8]=u,l[12]=0,l[1]=0,l[5]=h,l[9]=d,l[13]=0,l[2]=0,l[6]=0,l[10]=p,l[14]=m,l[3]=0,l[7]=0,l[11]=-1,l[15]=0,this}makeOrthographic(e,t,i,n,r,s,o=2e3){let l=this.elements,c=1/(t-e),h=1/(i-n),u=1/(s-r),d=(t+e)*c,p=(i+n)*h,m,x;if(o===sr)m=(s+r)*u,x=-2*u;else{if(o!==So)throw new Error("THREE.Matrix4.makeOrthographic(): Invalid coordinate system: "+o);m=r*u,x=-1*u}return l[0]=2*c,l[4]=0,l[8]=0,l[12]=-d,l[1]=0,l[5]=2*h,l[9]=0,l[13]=-p,l[2]=0,l[6]=0,l[10]=x,l[14]=-m,l[3]=0,l[7]=0,l[11]=0,l[15]=1,this}equals(e){let t=this.elements,i=e.elements;for(let n=0;n<16;n++)if(t[n]!==i[n])return!1;return!0}fromArray(e,t=0){for(let i=0;i<16;i++)this.elements[i]=e[i+t];return this}toArray(e=[],t=0){let i=this.elements;return e[t]=i[0],e[t+1]=i[1],e[t+2]=i[2],e[t+3]=i[3],e[t+4]=i[4],e[t+5]=i[5],e[t+6]=i[6],e[t+7]=i[7],e[t+8]=i[8],e[t+9]=i[9],e[t+10]=i[10],e[t+11]=i[11],e[t+12]=i[12],e[t+13]=i[13],e[t+14]=i[14],e[t+15]=i[15],e}},Na=new R,Vi=new et,Bf=new R(0,0,0),Gf=new R(1,1,1),On=new R,Bs=new R,Ei=new R,Cu=new et,ku=new Ri,ki=class a{constructor(e=0,t=0,i=0,n=a.DEFAULT_ORDER){this.isEuler=!0,this._x=e,this._y=t,this._z=i,this._order=n}get x(){return this._x}set x(e){this._x=e,this._onChangeCallback()}get y(){return this._y}set y(e){this._y=e,this._onChangeCallback()}get z(){return this._z}set z(e){this._z=e,this._onChangeCallback()}get order(){return this._order}set order(e){this._order=e,this._onChangeCallback()}set(e,t,i,n=this._order){return this._x=e,this._y=t,this._z=i,this._order=n,this._onChangeCallback(),this}clone(){return new this.constructor(this._x,this._y,this._z,this._order)}copy(e){return this._x=e._x,this._y=e._y,this._z=e._z,this._order=e._order,this._onChangeCallback(),this}setFromRotationMatrix(e,t=this._order,i=!0){let n=e.elements,r=n[0],s=n[4],o=n[8],l=n[1],c=n[5],h=n[9],u=n[2],d=n[6],p=n[10];switch(t){case"XYZ":this._y=Math.asin(Jt(o,-1,1)),Math.abs(o)<.9999999?(this._x=Math.atan2(-h,p),this._z=Math.atan2(-s,r)):(this._x=Math.atan2(d,c),this._z=0);break;case"YXZ":this._x=Math.asin(-Jt(h,-1,1)),Math.abs(h)<.9999999?(this._y=Math.atan2(o,p),this._z=Math.atan2(l,c)):(this._y=Math.atan2(-u,r),this._z=0);break;case"ZXY":this._x=Math.asin(Jt(d,-1,1)),Math.abs(d)<.9999999?(this._y=Math.atan2(-u,p),this._z=Math.atan2(-s,c)):(this._y=0,this._z=Math.atan2(l,r));break;case"ZYX":this._y=Math.asin(-Jt(u,-1,1)),Math.abs(u)<.9999999?(this._x=Math.atan2(d,p),this._z=Math.atan2(l,r)):(this._x=0,this._z=Math.atan2(-s,c));break;case"YZX":this._z=Math.asin(Jt(l,-1,1)),Math.abs(l)<.9999999?(this._x=Math.atan2(-h,c),this._y=Math.atan2(-u,r)):(this._x=0,this._y=Math.atan2(o,p));break;case"XZY":this._z=Math.asin(-Jt(s,-1,1)),Math.abs(s)<.9999999?(this._x=Math.atan2(d,c),this._y=Math.atan2(o,r)):(this._x=Math.atan2(-h,p),this._y=0);break;default:console.warn("THREE.Euler: .setFromRotationMatrix() encountered an unknown order: "+t)}return this._order=t,i===!0&&this._onChangeCallback(),this}setFromQuaternion(e,t,i){return Cu.makeRotationFromQuaternion(e),this.setFromRotationMatrix(Cu,t,i)}setFromVector3(e,t=this._order){return this.set(e.x,e.y,e.z,t)}reorder(e){return ku.setFromEuler(this),this.setFromQuaternion(ku,e)}equals(e){return e._x===this._x&&e._y===this._y&&e._z===this._z&&e._order===this._order}fromArray(e){return this._x=e[0],this._y=e[1],this._z=e[2],e[3]!==void 0&&(this._order=e[3]),this._onChangeCallback(),this}toArray(e=[],t=0){return e[t]=this._x,e[t+1]=this._y,e[t+2]=this._z,e[t+3]=this._order,e}_onChange(e){return this._onChangeCallback=e,this}_onChangeCallback(){}*[Symbol.iterator](){yield this._x,yield this._y,yield this._z,yield this._order}};ki.DEFAULT_ORDER="XYZ";var Eo=class{constructor(){this.mask=1}set(e){this.mask=1<<e>>>0}enable(e){this.mask|=1<<e}enableAll(){this.mask=-1}toggle(e){this.mask^=1<<e}disable(e){this.mask&=~(1<<e)}disableAll(){this.mask=0}test(e){return!!(this.mask&e.mask)}isEnabled(e){return!!(this.mask&1<<e)}},Vf=0,Pu=new R,Fa=new Ri,xn=new et,Gs=new R,Fr=new R,qf=new R,Hf=new Ri,Lu=new R(1,0,0),Iu=new R(0,1,0),Du=new R(0,0,1),Uu={type:"added"},Wf={type:"removed"},Oa={type:"childadded",child:null},Dl={type:"childremoved",child:null},Xt=class a extends Hn{constructor(){super(),this.isObject3D=!0,Object.defineProperty(this,"id",{value:Vf++}),this.uuid=sn(),this.name="",this.type="Object3D",this.parent=null,this.children=[],this.up=a.DEFAULT_UP.clone();let e=new R,t=new ki,i=new Ri,n=new R(1,1,1);t._onChange((function(){i.setFromEuler(t,!1)})),i._onChange((function(){t.setFromQuaternion(i,void 0,!1)})),Object.defineProperties(this,{position:{configurable:!0,enumerable:!0,value:e},rotation:{configurable:!0,enumerable:!0,value:t},quaternion:{configurable:!0,enumerable:!0,value:i},scale:{configurable:!0,enumerable:!0,value:n},modelViewMatrix:{value:new et},normalMatrix:{value:new it}}),this.matrix=new et,this.matrixWorld=new et,this.matrixAutoUpdate=a.DEFAULT_MATRIX_AUTO_UPDATE,this.matrixWorldAutoUpdate=a.DEFAULT_MATRIX_WORLD_AUTO_UPDATE,this.matrixWorldNeedsUpdate=!1,this.layers=new Eo,this.visible=!0,this.castShadow=!1,this.receiveShadow=!1,this.frustumCulled=!0,this.renderOrder=0,this.animations=[],this.userData={}}onBeforeShadow(){}onAfterShadow(){}onBeforeRender(){}onAfterRender(){}applyMatrix4(e){this.matrixAutoUpdate&&this.updateMatrix(),this.matrix.premultiply(e),this.matrix.decompose(this.position,this.quaternion,this.scale)}applyQuaternion(e){return this.quaternion.premultiply(e),this}setRotationFromAxisAngle(e,t){this.quaternion.setFromAxisAngle(e,t)}setRotationFromEuler(e){this.quaternion.setFromEuler(e,!0)}setRotationFromMatrix(e){this.quaternion.setFromRotationMatrix(e)}setRotationFromQuaternion(e){this.quaternion.copy(e)}rotateOnAxis(e,t){return Fa.setFromAxisAngle(e,t),this.quaternion.multiply(Fa),this}rotateOnWorldAxis(e,t){return Fa.setFromAxisAngle(e,t),this.quaternion.premultiply(Fa),this}rotateX(e){return this.rotateOnAxis(Lu,e)}rotateY(e){return this.rotateOnAxis(Iu,e)}rotateZ(e){return this.rotateOnAxis(Du,e)}translateOnAxis(e,t){return Pu.copy(e).applyQuaternion(this.quaternion),this.position.add(Pu.multiplyScalar(t)),this}translateX(e){return this.translateOnAxis(Lu,e)}translateY(e){return this.translateOnAxis(Iu,e)}translateZ(e){return this.translateOnAxis(Du,e)}localToWorld(e){return this.updateWorldMatrix(!0,!1),e.applyMatrix4(this.matrixWorld)}worldToLocal(e){return this.updateWorldMatrix(!0,!1),e.applyMatrix4(xn.copy(this.matrixWorld).invert())}lookAt(e,t,i){e.isVector3?Gs.copy(e):Gs.set(e,t,i);let n=this.parent;this.updateWorldMatrix(!0,!1),Fr.setFromMatrixPosition(this.matrixWorld),this.isCamera||this.isLight?xn.lookAt(Fr,Gs,this.up):xn.lookAt(Gs,Fr,this.up),this.quaternion.setFromRotationMatrix(xn),n&&(xn.extractRotation(n.matrixWorld),Fa.setFromRotationMatrix(xn),this.quaternion.premultiply(Fa.invert()))}add(e){if(arguments.length>1){for(let t=0;t<arguments.length;t++)this.add(arguments[t]);return this}return e===this?(console.error("THREE.Object3D.add: object can't be added as a child of itself.",e),this):(e&&e.isObject3D?(e.removeFromParent(),e.parent=this,this.children.push(e),e.dispatchEvent(Uu),Oa.child=e,this.dispatchEvent(Oa),Oa.child=null):console.error("THREE.Object3D.add: object not an instance of THREE.Object3D.",e),this)}remove(e){if(arguments.length>1){for(let i=0;i<arguments.length;i++)this.remove(arguments[i]);return this}let t=this.children.indexOf(e);return t!==-1&&(e.parent=null,this.children.splice(t,1),e.dispatchEvent(Wf),Dl.child=e,this.dispatchEvent(Dl),Dl.child=null),this}removeFromParent(){let e=this.parent;return e!==null&&e.remove(this),this}clear(){return this.remove(...this.children)}attach(e){return this.updateWorldMatrix(!0,!1),xn.copy(this.matrixWorld).invert(),e.parent!==null&&(e.parent.updateWorldMatrix(!0,!1),xn.multiply(e.parent.matrixWorld)),e.applyMatrix4(xn),e.removeFromParent(),e.parent=this,this.children.push(e),e.updateWorldMatrix(!1,!0),e.dispatchEvent(Uu),Oa.child=e,this.dispatchEvent(Oa),Oa.child=null,this}getObjectById(e){return this.getObjectByProperty("id",e)}getObjectByName(e){return this.getObjectByProperty("name",e)}getObjectByProperty(e,t){if(this[e]===t)return this;for(let i=0,n=this.children.length;i<n;i++){let r=this.children[i].getObjectByProperty(e,t);if(r!==void 0)return r}}getObjectsByProperty(e,t,i=[]){this[e]===t&&i.push(this);let n=this.children;for(let r=0,s=n.length;r<s;r++)n[r].getObjectsByProperty(e,t,i);return i}getWorldPosition(e){return this.updateWorldMatrix(!0,!1),e.setFromMatrixPosition(this.matrixWorld)}getWorldQuaternion(e){return this.updateWorldMatrix(!0,!1),this.matrixWorld.decompose(Fr,e,qf),e}getWorldScale(e){return this.updateWorldMatrix(!0,!1),this.matrixWorld.decompose(Fr,Hf,e),e}getWorldDirection(e){this.updateWorldMatrix(!0,!1);let t=this.matrixWorld.elements;return e.set(t[8],t[9],t[10]).normalize()}raycast(){}traverse(e){e(this);let t=this.children;for(let i=0,n=t.length;i<n;i++)t[i].traverse(e)}traverseVisible(e){if(this.visible===!1)return;e(this);let t=this.children;for(let i=0,n=t.length;i<n;i++)t[i].traverseVisible(e)}traverseAncestors(e){let t=this.parent;t!==null&&(e(t),t.traverseAncestors(e))}updateMatrix(){this.matrix.compose(this.position,this.quaternion,this.scale),this.matrixWorldNeedsUpdate=!0}updateMatrixWorld(e){this.matrixAutoUpdate&&this.updateMatrix(),(this.matrixWorldNeedsUpdate||e)&&(this.matrixWorldAutoUpdate===!0&&(this.parent===null?this.matrixWorld.copy(this.matrix):this.matrixWorld.multiplyMatrices(this.parent.matrixWorld,this.matrix)),this.matrixWorldNeedsUpdate=!1,e=!0);let t=this.children;for(let i=0,n=t.length;i<n;i++)t[i].updateMatrixWorld(e)}updateWorldMatrix(e,t){let i=this.parent;if(e===!0&&i!==null&&i.updateWorldMatrix(!0,!1),this.matrixAutoUpdate&&this.updateMatrix(),this.matrixWorldAutoUpdate===!0&&(this.parent===null?this.matrixWorld.copy(this.matrix):this.matrixWorld.multiplyMatrices(this.parent.matrixWorld,this.matrix)),t===!0){let n=this.children;for(let r=0,s=n.length;r<s;r++)n[r].updateWorldMatrix(!1,!0)}}toJSON(e){let t=e===void 0||typeof e=="string",i={};t&&(e={geometries:{},materials:{},textures:{},images:{},shapes:{},skeletons:{},animations:{},nodes:{}},i.metadata={version:4.6,type:"Object",generator:"Object3D.toJSON"});let n={};function r(o,l){return o[l.uuid]===void 0&&(o[l.uuid]=l.toJSON(e)),l.uuid}if(n.uuid=this.uuid,n.type=this.type,this.name!==""&&(n.name=this.name),this.castShadow===!0&&(n.castShadow=!0),this.receiveShadow===!0&&(n.receiveShadow=!0),this.visible===!1&&(n.visible=!1),this.frustumCulled===!1&&(n.frustumCulled=!1),this.renderOrder!==0&&(n.renderOrder=this.renderOrder),Object.keys(this.userData).length>0&&(n.userData=this.userData),n.layers=this.layers.mask,n.matrix=this.matrix.toArray(),n.up=this.up.toArray(),this.matrixAutoUpdate===!1&&(n.matrixAutoUpdate=!1),this.isInstancedMesh&&(n.type="InstancedMesh",n.count=this.count,n.instanceMatrix=this.instanceMatrix.toJSON(),this.instanceColor!==null&&(n.instanceColor=this.instanceColor.toJSON())),this.isBatchedMesh&&(n.type="BatchedMesh",n.perObjectFrustumCulled=this.perObjectFrustumCulled,n.sortObjects=this.sortObjects,n.drawRanges=this._drawRanges,n.reservedRanges=this._reservedRanges,n.visibility=this._visibility,n.active=this._active,n.bounds=this._bounds.map((o=>({boxInitialized:o.boxInitialized,boxMin:o.box.min.toArray(),boxMax:o.box.max.toArray(),sphereInitialized:o.sphereInitialized,sphereRadius:o.sphere.radius,sphereCenter:o.sphere.center.toArray()}))),n.maxInstanceCount=this._maxInstanceCount,n.maxVertexCount=this._maxVertexCount,n.maxIndexCount=this._maxIndexCount,n.geometryInitialized=this._geometryInitialized,n.geometryCount=this._geometryCount,n.matricesTexture=this._matricesTexture.toJSON(e),this._colorsTexture!==null&&(n.colorsTexture=this._colorsTexture.toJSON(e)),this.boundingSphere!==null&&(n.boundingSphere={center:n.boundingSphere.center.toArray(),radius:n.boundingSphere.radius}),this.boundingBox!==null&&(n.boundingBox={min:n.boundingBox.min.toArray(),max:n.boundingBox.max.toArray()})),this.isScene)this.background&&(this.background.isColor?n.background=this.background.toJSON():this.background.isTexture&&(n.background=this.background.toJSON(e).uuid)),this.environment&&this.environment.isTexture&&this.environment.isRenderTargetTexture!==!0&&(n.environment=this.environment.toJSON(e).uuid);else if(this.isMesh||this.isLine||this.isPoints){n.geometry=r(e.geometries,this.geometry);let o=this.geometry.parameters;if(o!==void 0&&o.shapes!==void 0){let l=o.shapes;if(Array.isArray(l))for(let c=0,h=l.length;c<h;c++){let u=l[c];r(e.shapes,u)}else r(e.shapes,l)}}if(this.isSkinnedMesh&&(n.bindMode=this.bindMode,n.bindMatrix=this.bindMatrix.toArray(),this.skeleton!==void 0&&(r(e.skeletons,this.skeleton),n.skeleton=this.skeleton.uuid)),this.material!==void 0)if(Array.isArray(this.material)){let o=[];for(let l=0,c=this.material.length;l<c;l++)o.push(r(e.materials,this.material[l]));n.material=o}else n.material=r(e.materials,this.material);if(this.children.length>0){n.children=[];for(let o=0;o<this.children.length;o++)n.children.push(this.children[o].toJSON(e).object)}if(this.animations.length>0){n.animations=[];for(let o=0;o<this.animations.length;o++){let l=this.animations[o];n.animations.push(r(e.animations,l))}}if(t){let o=s(e.geometries),l=s(e.materials),c=s(e.textures),h=s(e.images),u=s(e.shapes),d=s(e.skeletons),p=s(e.animations),m=s(e.nodes);o.length>0&&(i.geometries=o),l.length>0&&(i.materials=l),c.length>0&&(i.textures=c),h.length>0&&(i.images=h),u.length>0&&(i.shapes=u),d.length>0&&(i.skeletons=d),p.length>0&&(i.animations=p),m.length>0&&(i.nodes=m)}return i.object=n,i;function s(o){let l=[];for(let c in o){let h=o[c];delete h.metadata,l.push(h)}return l}}clone(e){return new this.constructor().copy(this,e)}copy(e,t=!0){if(this.name=e.name,this.up.copy(e.up),this.position.copy(e.position),this.rotation.order=e.rotation.order,this.quaternion.copy(e.quaternion),this.scale.copy(e.scale),this.matrix.copy(e.matrix),this.matrixWorld.copy(e.matrixWorld),this.matrixAutoUpdate=e.matrixAutoUpdate,this.matrixWorldAutoUpdate=e.matrixWorldAutoUpdate,this.matrixWorldNeedsUpdate=e.matrixWorldNeedsUpdate,this.layers.mask=e.layers.mask,this.visible=e.visible,this.castShadow=e.castShadow,this.receiveShadow=e.receiveShadow,this.frustumCulled=e.frustumCulled,this.renderOrder=e.renderOrder,this.animations=e.animations.slice(),this.userData=JSON.parse(JSON.stringify(e.userData)),t===!0)for(let i=0;i<e.children.length;i++){let n=e.children[i];this.add(n.clone())}return this}};Xt.DEFAULT_UP=new R(0,1,0),Xt.DEFAULT_MATRIX_AUTO_UPDATE=!0,Xt.DEFAULT_MATRIX_WORLD_AUTO_UPDATE=!0;var qi=new R,yn=new R,Ul=new R,_n=new R,Ba=new R,Ga=new R,zu=new R,zl=new R,Nl=new R,Fl=new R,Ol=new yt,Bl=new yt,Gl=new yt,Tn=class a{constructor(e=new R,t=new R,i=new R){this.a=e,this.b=t,this.c=i}static getNormal(e,t,i,n){n.subVectors(i,t),qi.subVectors(e,t),n.cross(qi);let r=n.lengthSq();return r>0?n.multiplyScalar(1/Math.sqrt(r)):n.set(0,0,0)}static getBarycoord(e,t,i,n,r){qi.subVectors(n,t),yn.subVectors(i,t),Ul.subVectors(e,t);let s=qi.dot(qi),o=qi.dot(yn),l=qi.dot(Ul),c=yn.dot(yn),h=yn.dot(Ul),u=s*c-o*o;if(u===0)return r.set(0,0,0),null;let d=1/u,p=(c*l-o*h)*d,m=(s*h-o*l)*d;return r.set(1-p-m,m,p)}static containsPoint(e,t,i,n){return this.getBarycoord(e,t,i,n,_n)!==null&&_n.x>=0&&_n.y>=0&&_n.x+_n.y<=1}static getInterpolation(e,t,i,n,r,s,o,l){return this.getBarycoord(e,t,i,n,_n)===null?(l.x=0,l.y=0,"z"in l&&(l.z=0),"w"in l&&(l.w=0),null):(l.setScalar(0),l.addScaledVector(r,_n.x),l.addScaledVector(s,_n.y),l.addScaledVector(o,_n.z),l)}static getInterpolatedAttribute(e,t,i,n,r,s){return Ol.setScalar(0),Bl.setScalar(0),Gl.setScalar(0),Ol.fromBufferAttribute(e,t),Bl.fromBufferAttribute(e,i),Gl.fromBufferAttribute(e,n),s.setScalar(0),s.addScaledVector(Ol,r.x),s.addScaledVector(Bl,r.y),s.addScaledVector(Gl,r.z),s}static isFrontFacing(e,t,i,n){return qi.subVectors(i,t),yn.subVectors(e,t),qi.cross(yn).dot(n)<0}set(e,t,i){return this.a.copy(e),this.b.copy(t),this.c.copy(i),this}setFromPointsAndIndices(e,t,i,n){return this.a.copy(e[t]),this.b.copy(e[i]),this.c.copy(e[n]),this}setFromAttributeAndIndices(e,t,i,n){return this.a.fromBufferAttribute(e,t),this.b.fromBufferAttribute(e,i),this.c.fromBufferAttribute(e,n),this}clone(){return new this.constructor().copy(this)}copy(e){return this.a.copy(e.a),this.b.copy(e.b),this.c.copy(e.c),this}getArea(){return qi.subVectors(this.c,this.b),yn.subVectors(this.a,this.b),.5*qi.cross(yn).length()}getMidpoint(e){return e.addVectors(this.a,this.b).add(this.c).multiplyScalar(1/3)}getNormal(e){return a.getNormal(this.a,this.b,this.c,e)}getPlane(e){return e.setFromCoplanarPoints(this.a,this.b,this.c)}getBarycoord(e,t){return a.getBarycoord(e,this.a,this.b,this.c,t)}getInterpolation(e,t,i,n,r){return a.getInterpolation(e,this.a,this.b,this.c,t,i,n,r)}containsPoint(e){return a.containsPoint(e,this.a,this.b,this.c)}isFrontFacing(e){return a.isFrontFacing(this.a,this.b,this.c,e)}intersectsBox(e){return e.intersectsTriangle(this)}closestPointToPoint(e,t){let i=this.a,n=this.b,r=this.c,s,o;Ba.subVectors(n,i),Ga.subVectors(r,i),zl.subVectors(e,i);let l=Ba.dot(zl),c=Ga.dot(zl);if(l<=0&&c<=0)return t.copy(i);Nl.subVectors(e,n);let h=Ba.dot(Nl),u=Ga.dot(Nl);if(h>=0&&u<=h)return t.copy(n);let d=l*u-h*c;if(d<=0&&l>=0&&h<=0)return s=l/(l-h),t.copy(i).addScaledVector(Ba,s);Fl.subVectors(e,r);let p=Ba.dot(Fl),m=Ga.dot(Fl);if(m>=0&&p<=m)return t.copy(r);let x=p*c-l*m;if(x<=0&&c>=0&&m<=0)return o=c/(c-m),t.copy(i).addScaledVector(Ga,o);let f=h*m-p*u;if(f<=0&&u-h>=0&&p-m>=0)return zu.subVectors(r,n),o=(u-h)/(u-h+(p-m)),t.copy(n).addScaledVector(zu,o);let v=1/(f+x+d);return s=x*v,o=d*v,t.copy(i).addScaledVector(Ba,s).addScaledVector(Ga,o)}equals(e){return e.a.equals(this.a)&&e.b.equals(this.b)&&e.c.equals(this.c)}},jd={aliceblue:15792383,antiquewhite:16444375,aqua:65535,aquamarine:8388564,azure:15794175,beige:16119260,bisque:16770244,black:0,blanchedalmond:16772045,blue:255,blueviolet:9055202,brown:10824234,burlywood:14596231,cadetblue:6266528,chartreuse:8388352,chocolate:13789470,coral:16744272,cornflowerblue:6591981,cornsilk:16775388,crimson:14423100,cyan:65535,darkblue:139,darkcyan:35723,darkgoldenrod:12092939,darkgray:11119017,darkgreen:25600,darkgrey:11119017,darkkhaki:12433259,darkmagenta:9109643,darkolivegreen:5597999,darkorange:16747520,darkorchid:10040012,darkred:9109504,darksalmon:15308410,darkseagreen:9419919,darkslateblue:4734347,darkslategray:3100495,darkslategrey:3100495,darkturquoise:52945,darkviolet:9699539,deeppink:16716947,deepskyblue:49151,dimgray:6908265,dimgrey:6908265,dodgerblue:2003199,firebrick:11674146,floralwhite:16775920,forestgreen:2263842,fuchsia:16711935,gainsboro:14474460,ghostwhite:16316671,gold:16766720,goldenrod:14329120,gray:8421504,green:32768,greenyellow:11403055,grey:8421504,honeydew:15794160,hotpink:16738740,indianred:13458524,indigo:4915330,ivory:16777200,khaki:15787660,lavender:15132410,lavenderblush:16773365,lawngreen:8190976,lemonchiffon:16775885,lightblue:11393254,lightcoral:15761536,lightcyan:14745599,lightgoldenrodyellow:16448210,lightgray:13882323,lightgreen:9498256,lightgrey:13882323,lightpink:16758465,lightsalmon:16752762,lightseagreen:2142890,lightskyblue:8900346,lightslategray:7833753,lightslategrey:7833753,lightsteelblue:11584734,lightyellow:16777184,lime:65280,limegreen:3329330,linen:16445670,magenta:16711935,maroon:8388608,mediumaquamarine:6737322,mediumblue:205,mediumorchid:12211667,mediumpurple:9662683,mediumseagreen:3978097,mediumslateblue:8087790,mediumspringgreen:64154,mediumturquoise:4772300,mediumvioletred:13047173,midnightblue:1644912,mintcream:16121850,mistyrose:16770273,moccasin:16770229,navajowhite:16768685,navy:128,oldlace:16643558,olive:8421376,olivedrab:7048739,orange:16753920,orangered:16729344,orchid:14315734,palegoldenrod:15657130,palegreen:10025880,paleturquoise:11529966,palevioletred:14381203,papayawhip:16773077,peachpuff:16767673,peru:13468991,pink:16761035,plum:14524637,powderblue:11591910,purple:8388736,rebeccapurple:6697881,red:16711680,rosybrown:12357519,royalblue:4286945,saddlebrown:9127187,salmon:16416882,sandybrown:16032864,seagreen:3050327,seashell:16774638,sienna:10506797,silver:12632256,skyblue:8900331,slateblue:6970061,slategray:7372944,slategrey:7372944,snow:16775930,springgreen:65407,steelblue:4620980,tan:13808780,teal:32896,thistle:14204888,tomato:16737095,turquoise:4251856,violet:15631086,wheat:16113331,white:16777215,whitesmoke:16119285,yellow:16776960,yellowgreen:10145074},Bn={h:0,s:0,l:0},Vs={h:0,s:0,l:0};function Vl(a,e,t){return t<0&&(t+=1),t>1&&(t-=1),t<1/6?a+6*(e-a)*t:t<.5?e:t<2/3?a+6*(e-a)*(2/3-t):a}var ue=class{constructor(e,t,i){return this.isColor=!0,this.r=1,this.g=1,this.b=1,this.set(e,t,i)}set(e,t,i){if(t===void 0&&i===void 0){let n=e;n&&n.isColor?this.copy(n):typeof n=="number"?this.setHex(n):typeof n=="string"&&this.setStyle(n)}else this.setRGB(e,t,i);return this}setScalar(e){return this.r=e,this.g=e,this.b=e,this}setHex(e,t=Bt){return e=Math.floor(e),this.r=(e>>16&255)/255,this.g=(e>>8&255)/255,this.b=(255&e)/255,vt.toWorkingColorSpace(this,t),this}setRGB(e,t,i,n=vt.workingColorSpace){return this.r=e,this.g=t,this.b=i,vt.toWorkingColorSpace(this,n),this}setHSL(e,t,i,n=vt.workingColorSpace){if(e=Bc(e,1),t=Jt(t,0,1),i=Jt(i,0,1),t===0)this.r=this.g=this.b=i;else{let r=i<=.5?i*(1+t):i+t-i*t,s=2*i-r;this.r=Vl(s,r,e+1/3),this.g=Vl(s,r,e),this.b=Vl(s,r,e-1/3)}return vt.toWorkingColorSpace(this,n),this}setStyle(e,t=Bt){function i(r){r!==void 0&&parseFloat(r)<1&&console.warn("THREE.Color: Alpha component of "+e+" will be ignored.")}let n;if(n=/^(\w+)\(([^\)]*)\)/.exec(e)){let r,s=n[1],o=n[2];switch(s){case"rgb":case"rgba":if(r=/^\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(o))return i(r[4]),this.setRGB(Math.min(255,parseInt(r[1],10))/255,Math.min(255,parseInt(r[2],10))/255,Math.min(255,parseInt(r[3],10))/255,t);if(r=/^\s*(\d+)\%\s*,\s*(\d+)\%\s*,\s*(\d+)\%\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(o))return i(r[4]),this.setRGB(Math.min(100,parseInt(r[1],10))/100,Math.min(100,parseInt(r[2],10))/100,Math.min(100,parseInt(r[3],10))/100,t);break;case"hsl":case"hsla":if(r=/^\s*(\d*\.?\d+)\s*,\s*(\d*\.?\d+)\%\s*,\s*(\d*\.?\d+)\%\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(o))return i(r[4]),this.setHSL(parseFloat(r[1])/360,parseFloat(r[2])/100,parseFloat(r[3])/100,t);break;default:console.warn("THREE.Color: Unknown color model "+e)}}else if(n=/^\#([A-Fa-f\d]+)$/.exec(e)){let r=n[1],s=r.length;if(s===3)return this.setRGB(parseInt(r.charAt(0),16)/15,parseInt(r.charAt(1),16)/15,parseInt(r.charAt(2),16)/15,t);if(s===6)return this.setHex(parseInt(r,16),t);console.warn("THREE.Color: Invalid hex color "+e)}else if(e&&e.length>0)return this.setColorName(e,t);return this}setColorName(e,t=Bt){let i=jd[e.toLowerCase()];return i!==void 0?this.setHex(i,t):console.warn("THREE.Color: Unknown color "+e),this}clone(){return new this.constructor(this.r,this.g,this.b)}copy(e){return this.r=e.r,this.g=e.g,this.b=e.b,this}copySRGBToLinear(e){return this.r=wn(e.r),this.g=wn(e.g),this.b=wn(e.b),this}copyLinearToSRGB(e){return this.r=er(e.r),this.g=er(e.g),this.b=er(e.b),this}convertSRGBToLinear(){return this.copySRGBToLinear(this),this}convertLinearToSRGB(){return this.copyLinearToSRGB(this),this}getHex(e=Bt){return vt.fromWorkingColorSpace(ci.copy(this),e),65536*Math.round(Jt(255*ci.r,0,255))+256*Math.round(Jt(255*ci.g,0,255))+Math.round(Jt(255*ci.b,0,255))}getHexString(e=Bt){return("000000"+this.getHex(e).toString(16)).slice(-6)}getHSL(e,t=vt.workingColorSpace){vt.fromWorkingColorSpace(ci.copy(this),t);let i=ci.r,n=ci.g,r=ci.b,s=Math.max(i,n,r),o=Math.min(i,n,r),l,c,h=(o+s)/2;if(o===s)l=0,c=0;else{let u=s-o;switch(c=h<=.5?u/(s+o):u/(2-s-o),s){case i:l=(n-r)/u+(n<r?6:0);break;case n:l=(r-i)/u+2;break;case r:l=(i-n)/u+4}l/=6}return e.h=l,e.s=c,e.l=h,e}getRGB(e,t=vt.workingColorSpace){return vt.fromWorkingColorSpace(ci.copy(this),t),e.r=ci.r,e.g=ci.g,e.b=ci.b,e}getStyle(e=Bt){vt.fromWorkingColorSpace(ci.copy(this),e);let t=ci.r,i=ci.g,n=ci.b;return e!==Bt?`color(${e} ${t.toFixed(3)} ${i.toFixed(3)} ${n.toFixed(3)})`:`rgb(${Math.round(255*t)},${Math.round(255*i)},${Math.round(255*n)})`}offsetHSL(e,t,i){return this.getHSL(Bn),this.setHSL(Bn.h+e,Bn.s+t,Bn.l+i)}add(e){return this.r+=e.r,this.g+=e.g,this.b+=e.b,this}addColors(e,t){return this.r=e.r+t.r,this.g=e.g+t.g,this.b=e.b+t.b,this}addScalar(e){return this.r+=e,this.g+=e,this.b+=e,this}sub(e){return this.r=Math.max(0,this.r-e.r),this.g=Math.max(0,this.g-e.g),this.b=Math.max(0,this.b-e.b),this}multiply(e){return this.r*=e.r,this.g*=e.g,this.b*=e.b,this}multiplyScalar(e){return this.r*=e,this.g*=e,this.b*=e,this}lerp(e,t){return this.r+=(e.r-this.r)*t,this.g+=(e.g-this.g)*t,this.b+=(e.b-this.b)*t,this}lerpColors(e,t,i){return this.r=e.r+(t.r-e.r)*i,this.g=e.g+(t.g-e.g)*i,this.b=e.b+(t.b-e.b)*i,this}lerpHSL(e,t){this.getHSL(Bn),e.getHSL(Vs);let i=$r(Bn.h,Vs.h,t),n=$r(Bn.s,Vs.s,t),r=$r(Bn.l,Vs.l,t);return this.setHSL(i,n,r),this}setFromVector3(e){return this.r=e.x,this.g=e.y,this.b=e.z,this}applyMatrix3(e){let t=this.r,i=this.g,n=this.b,r=e.elements;return this.r=r[0]*t+r[3]*i+r[6]*n,this.g=r[1]*t+r[4]*i+r[7]*n,this.b=r[2]*t+r[5]*i+r[8]*n,this}equals(e){return e.r===this.r&&e.g===this.g&&e.b===this.b}fromArray(e,t=0){return this.r=e[t],this.g=e[t+1],this.b=e[t+2],this}toArray(e=[],t=0){return e[t]=this.r,e[t+1]=this.g,e[t+2]=this.b,e}fromBufferAttribute(e,t){return this.r=e.getX(t),this.g=e.getY(t),this.b=e.getZ(t),this}toJSON(){return this.getHex()}*[Symbol.iterator](){yield this.r,yield this.g,yield this.b}},ci=new ue;ue.NAMES=jd;var jf=0,$i=class extends Hn{static get type(){return"Material"}get type(){return this.constructor.type}set type(e){}constructor(){super(),this.isMaterial=!0,Object.defineProperty(this,"id",{value:jf++}),this.uuid=sn(),this.name="",this.blending=1,this.side=0,this.vertexColors=!1,this.opacity=1,this.transparent=!1,this.alphaHash=!1,this.blendSrc=oc,this.blendDst=lc,this.blendEquation=Sn,this.blendSrcAlpha=null,this.blendDstAlpha=null,this.blendEquationAlpha=null,this.blendColor=new ue(0,0,0),this.blendAlpha=0,this.depthFunc=3,this.depthTest=!0,this.depthWrite=!0,this.stencilWriteMask=255,this.stencilFunc=519,this.stencilRef=0,this.stencilFuncMask=255,this.stencilFail=La,this.stencilZFail=La,this.stencilZPass=La,this.stencilWrite=!1,this.clippingPlanes=null,this.clipIntersection=!1,this.clipShadows=!1,this.shadowSide=null,this.colorWrite=!0,this.precision=null,this.polygonOffset=!1,this.polygonOffsetFactor=0,this.polygonOffsetUnits=0,this.dithering=!1,this.alphaToCoverage=!1,this.premultipliedAlpha=!1,this.forceSinglePass=!1,this.visible=!0,this.toneMapped=!0,this.userData={},this.version=0,this._alphaTest=0}get alphaTest(){return this._alphaTest}set alphaTest(e){this._alphaTest>0!=e>0&&this.version++,this._alphaTest=e}onBeforeRender(){}onBeforeCompile(){}customProgramCacheKey(){return this.onBeforeCompile.toString()}setValues(e){if(e!==void 0)for(let t in e){let i=e[t];if(i===void 0){console.warn(`THREE.Material: parameter '${t}' has value of undefined.`);continue}let n=this[t];n!==void 0?n&&n.isColor?n.set(i):n&&n.isVector3&&i&&i.isVector3?n.copy(i):this[t]=i:console.warn(`THREE.Material: '${t}' is not a property of THREE.${this.type}.`)}}toJSON(e){let t=e===void 0||typeof e=="string";t&&(e={textures:{},images:{}});let i={metadata:{version:4.6,type:"Material",generator:"Material.toJSON"}};function n(r){let s=[];for(let o in r){let l=r[o];delete l.metadata,s.push(l)}return s}if(i.uuid=this.uuid,i.type=this.type,this.name!==""&&(i.name=this.name),this.color&&this.color.isColor&&(i.color=this.color.getHex()),this.roughness!==void 0&&(i.roughness=this.roughness),this.metalness!==void 0&&(i.metalness=this.metalness),this.sheen!==void 0&&(i.sheen=this.sheen),this.sheenColor&&this.sheenColor.isColor&&(i.sheenColor=this.sheenColor.getHex()),this.sheenRoughness!==void 0&&(i.sheenRoughness=this.sheenRoughness),this.emissive&&this.emissive.isColor&&(i.emissive=this.emissive.getHex()),this.emissiveIntensity!==void 0&&this.emissiveIntensity!==1&&(i.emissiveIntensity=this.emissiveIntensity),this.specular&&this.specular.isColor&&(i.specular=this.specular.getHex()),this.specularIntensity!==void 0&&(i.specularIntensity=this.specularIntensity),this.specularColor&&this.specularColor.isColor&&(i.specularColor=this.specularColor.getHex()),this.shininess!==void 0&&(i.shininess=this.shininess),this.clearcoat!==void 0&&(i.clearcoat=this.clearcoat),this.clearcoatRoughness!==void 0&&(i.clearcoatRoughness=this.clearcoatRoughness),this.clearcoatMap&&this.clearcoatMap.isTexture&&(i.clearcoatMap=this.clearcoatMap.toJSON(e).uuid),this.clearcoatRoughnessMap&&this.clearcoatRoughnessMap.isTexture&&(i.clearcoatRoughnessMap=this.clearcoatRoughnessMap.toJSON(e).uuid),this.clearcoatNormalMap&&this.clearcoatNormalMap.isTexture&&(i.clearcoatNormalMap=this.clearcoatNormalMap.toJSON(e).uuid,i.clearcoatNormalScale=this.clearcoatNormalScale.toArray()),this.dispersion!==void 0&&(i.dispersion=this.dispersion),this.iridescence!==void 0&&(i.iridescence=this.iridescence),this.iridescenceIOR!==void 0&&(i.iridescenceIOR=this.iridescenceIOR),this.iridescenceThicknessRange!==void 0&&(i.iridescenceThicknessRange=this.iridescenceThicknessRange),this.iridescenceMap&&this.iridescenceMap.isTexture&&(i.iridescenceMap=this.iridescenceMap.toJSON(e).uuid),this.iridescenceThicknessMap&&this.iridescenceThicknessMap.isTexture&&(i.iridescenceThicknessMap=this.iridescenceThicknessMap.toJSON(e).uuid),this.anisotropy!==void 0&&(i.anisotropy=this.anisotropy),this.anisotropyRotation!==void 0&&(i.anisotropyRotation=this.anisotropyRotation),this.anisotropyMap&&this.anisotropyMap.isTexture&&(i.anisotropyMap=this.anisotropyMap.toJSON(e).uuid),this.map&&this.map.isTexture&&(i.map=this.map.toJSON(e).uuid),this.matcap&&this.matcap.isTexture&&(i.matcap=this.matcap.toJSON(e).uuid),this.alphaMap&&this.alphaMap.isTexture&&(i.alphaMap=this.alphaMap.toJSON(e).uuid),this.lightMap&&this.lightMap.isTexture&&(i.lightMap=this.lightMap.toJSON(e).uuid,i.lightMapIntensity=this.lightMapIntensity),this.aoMap&&this.aoMap.isTexture&&(i.aoMap=this.aoMap.toJSON(e).uuid,i.aoMapIntensity=this.aoMapIntensity),this.bumpMap&&this.bumpMap.isTexture&&(i.bumpMap=this.bumpMap.toJSON(e).uuid,i.bumpScale=this.bumpScale),this.normalMap&&this.normalMap.isTexture&&(i.normalMap=this.normalMap.toJSON(e).uuid,i.normalMapType=this.normalMapType,i.normalScale=this.normalScale.toArray()),this.displacementMap&&this.displacementMap.isTexture&&(i.displacementMap=this.displacementMap.toJSON(e).uuid,i.displacementScale=this.displacementScale,i.displacementBias=this.displacementBias),this.roughnessMap&&this.roughnessMap.isTexture&&(i.roughnessMap=this.roughnessMap.toJSON(e).uuid),this.metalnessMap&&this.metalnessMap.isTexture&&(i.metalnessMap=this.metalnessMap.toJSON(e).uuid),this.emissiveMap&&this.emissiveMap.isTexture&&(i.emissiveMap=this.emissiveMap.toJSON(e).uuid),this.specularMap&&this.specularMap.isTexture&&(i.specularMap=this.specularMap.toJSON(e).uuid),this.specularIntensityMap&&this.specularIntensityMap.isTexture&&(i.specularIntensityMap=this.specularIntensityMap.toJSON(e).uuid),this.specularColorMap&&this.specularColorMap.isTexture&&(i.specularColorMap=this.specularColorMap.toJSON(e).uuid),this.envMap&&this.envMap.isTexture&&(i.envMap=this.envMap.toJSON(e).uuid,this.combine!==void 0&&(i.combine=this.combine)),this.envMapRotation!==void 0&&(i.envMapRotation=this.envMapRotation.toArray()),this.envMapIntensity!==void 0&&(i.envMapIntensity=this.envMapIntensity),this.reflectivity!==void 0&&(i.reflectivity=this.reflectivity),this.refractionRatio!==void 0&&(i.refractionRatio=this.refractionRatio),this.gradientMap&&this.gradientMap.isTexture&&(i.gradientMap=this.gradientMap.toJSON(e).uuid),this.transmission!==void 0&&(i.transmission=this.transmission),this.transmissionMap&&this.transmissionMap.isTexture&&(i.transmissionMap=this.transmissionMap.toJSON(e).uuid),this.thickness!==void 0&&(i.thickness=this.thickness),this.thicknessMap&&this.thicknessMap.isTexture&&(i.thicknessMap=this.thicknessMap.toJSON(e).uuid),this.attenuationDistance!==void 0&&this.attenuationDistance!==1/0&&(i.attenuationDistance=this.attenuationDistance),this.attenuationColor!==void 0&&(i.attenuationColor=this.attenuationColor.getHex()),this.size!==void 0&&(i.size=this.size),this.shadowSide!==null&&(i.shadowSide=this.shadowSide),this.sizeAttenuation!==void 0&&(i.sizeAttenuation=this.sizeAttenuation),this.blending!==1&&(i.blending=this.blending),this.side!==0&&(i.side=this.side),this.vertexColors===!0&&(i.vertexColors=!0),this.opacity<1&&(i.opacity=this.opacity),this.transparent===!0&&(i.transparent=!0),this.blendSrc!==oc&&(i.blendSrc=this.blendSrc),this.blendDst!==lc&&(i.blendDst=this.blendDst),this.blendEquation!==Sn&&(i.blendEquation=this.blendEquation),this.blendSrcAlpha!==null&&(i.blendSrcAlpha=this.blendSrcAlpha),this.blendDstAlpha!==null&&(i.blendDstAlpha=this.blendDstAlpha),this.blendEquationAlpha!==null&&(i.blendEquationAlpha=this.blendEquationAlpha),this.blendColor&&this.blendColor.isColor&&(i.blendColor=this.blendColor.getHex()),this.blendAlpha!==0&&(i.blendAlpha=this.blendAlpha),this.depthFunc!==3&&(i.depthFunc=this.depthFunc),this.depthTest===!1&&(i.depthTest=this.depthTest),this.depthWrite===!1&&(i.depthWrite=this.depthWrite),this.colorWrite===!1&&(i.colorWrite=this.colorWrite),this.stencilWriteMask!==255&&(i.stencilWriteMask=this.stencilWriteMask),this.stencilFunc!==519&&(i.stencilFunc=this.stencilFunc),this.stencilRef!==0&&(i.stencilRef=this.stencilRef),this.stencilFuncMask!==255&&(i.stencilFuncMask=this.stencilFuncMask),this.stencilFail!==La&&(i.stencilFail=this.stencilFail),this.stencilZFail!==La&&(i.stencilZFail=this.stencilZFail),this.stencilZPass!==La&&(i.stencilZPass=this.stencilZPass),this.stencilWrite===!0&&(i.stencilWrite=this.stencilWrite),this.rotation!==void 0&&this.rotation!==0&&(i.rotation=this.rotation),this.polygonOffset===!0&&(i.polygonOffset=!0),this.polygonOffsetFactor!==0&&(i.polygonOffsetFactor=this.polygonOffsetFactor),this.polygonOffsetUnits!==0&&(i.polygonOffsetUnits=this.polygonOffsetUnits),this.linewidth!==void 0&&this.linewidth!==1&&(i.linewidth=this.linewidth),this.dashSize!==void 0&&(i.dashSize=this.dashSize),this.gapSize!==void 0&&(i.gapSize=this.gapSize),this.scale!==void 0&&(i.scale=this.scale),this.dithering===!0&&(i.dithering=!0),this.alphaTest>0&&(i.alphaTest=this.alphaTest),this.alphaHash===!0&&(i.alphaHash=!0),this.alphaToCoverage===!0&&(i.alphaToCoverage=!0),this.premultipliedAlpha===!0&&(i.premultipliedAlpha=!0),this.forceSinglePass===!0&&(i.forceSinglePass=!0),this.wireframe===!0&&(i.wireframe=!0),this.wireframeLinewidth>1&&(i.wireframeLinewidth=this.wireframeLinewidth),this.wireframeLinecap!=="round"&&(i.wireframeLinecap=this.wireframeLinecap),this.wireframeLinejoin!=="round"&&(i.wireframeLinejoin=this.wireframeLinejoin),this.flatShading===!0&&(i.flatShading=!0),this.visible===!1&&(i.visible=!1),this.toneMapped===!1&&(i.toneMapped=!1),this.fog===!1&&(i.fog=!1),Object.keys(this.userData).length>0&&(i.userData=this.userData),t){let r=n(e.textures),s=n(e.images);r.length>0&&(i.textures=r),s.length>0&&(i.images=s)}return i}clone(){return new this.constructor().copy(this)}copy(e){this.name=e.name,this.blending=e.blending,this.side=e.side,this.vertexColors=e.vertexColors,this.opacity=e.opacity,this.transparent=e.transparent,this.blendSrc=e.blendSrc,this.blendDst=e.blendDst,this.blendEquation=e.blendEquation,this.blendSrcAlpha=e.blendSrcAlpha,this.blendDstAlpha=e.blendDstAlpha,this.blendEquationAlpha=e.blendEquationAlpha,this.blendColor.copy(e.blendColor),this.blendAlpha=e.blendAlpha,this.depthFunc=e.depthFunc,this.depthTest=e.depthTest,this.depthWrite=e.depthWrite,this.stencilWriteMask=e.stencilWriteMask,this.stencilFunc=e.stencilFunc,this.stencilRef=e.stencilRef,this.stencilFuncMask=e.stencilFuncMask,this.stencilFail=e.stencilFail,this.stencilZFail=e.stencilZFail,this.stencilZPass=e.stencilZPass,this.stencilWrite=e.stencilWrite;let t=e.clippingPlanes,i=null;if(t!==null){let n=t.length;i=new Array(n);for(let r=0;r!==n;++r)i[r]=t[r].clone()}return this.clippingPlanes=i,this.clipIntersection=e.clipIntersection,this.clipShadows=e.clipShadows,this.shadowSide=e.shadowSide,this.colorWrite=e.colorWrite,this.precision=e.precision,this.polygonOffset=e.polygonOffset,this.polygonOffsetFactor=e.polygonOffsetFactor,this.polygonOffsetUnits=e.polygonOffsetUnits,this.dithering=e.dithering,this.alphaTest=e.alphaTest,this.alphaHash=e.alphaHash,this.alphaToCoverage=e.alphaToCoverage,this.premultipliedAlpha=e.premultipliedAlpha,this.forceSinglePass=e.forceSinglePass,this.visible=e.visible,this.toneMapped=e.toneMapped,this.userData=JSON.parse(JSON.stringify(e.userData)),this}dispose(){this.dispatchEvent({type:"dispose"})}set needsUpdate(e){e===!0&&this.version++}onBuild(){console.warn("Material: onBuild() has been removed.")}},gt=class extends $i{static get type(){return"MeshBasicMaterial"}constructor(e){super(),this.isMeshBasicMaterial=!0,this.color=new ue(16777215),this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.specularMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new ki,this.combine=0,this.reflectivity=1,this.refractionRatio=.98,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.lightMap=e.lightMap,this.lightMapIntensity=e.lightMapIntensity,this.aoMap=e.aoMap,this.aoMapIntensity=e.aoMapIntensity,this.specularMap=e.specularMap,this.alphaMap=e.alphaMap,this.envMap=e.envMap,this.envMapRotation.copy(e.envMapRotation),this.combine=e.combine,this.reflectivity=e.reflectivity,this.refractionRatio=e.refractionRatio,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.wireframeLinecap=e.wireframeLinecap,this.wireframeLinejoin=e.wireframeLinejoin,this.fog=e.fog,this}},L0=Xf();function Xf(){let a=new ArrayBuffer(4),e=new Float32Array(a),t=new Uint32Array(a),i=new Uint32Array(512),n=new Uint32Array(512);for(let l=0;l<256;++l){let c=l-127;c<-27?(i[l]=0,i[256|l]=32768,n[l]=24,n[256|l]=24):c<-14?(i[l]=1024>>-c-14,i[256|l]=1024>>-c-14|32768,n[l]=-c-1,n[256|l]=-c-1):c<=15?(i[l]=c+15<<10,i[256|l]=c+15<<10|32768,n[l]=13,n[256|l]=13):c<128?(i[l]=31744,i[256|l]=64512,n[l]=24,n[256|l]=24):(i[l]=31744,i[256|l]=64512,n[l]=13,n[256|l]=13)}let r=new Uint32Array(2048),s=new Uint32Array(64),o=new Uint32Array(64);for(let l=1;l<1024;++l){let c=l<<13,h=0;for(;!(8388608&c);)c<<=1,h-=8388608;c&=-8388609,h+=947912704,r[l]=c|h}for(let l=1024;l<2048;++l)r[l]=939524096+(l-1024<<13);for(let l=1;l<31;++l)s[l]=l<<23;s[31]=1199570944,s[32]=2147483648;for(let l=33;l<63;++l)s[l]=2147483648+(l-32<<23);s[63]=3347054592;for(let l=1;l<64;++l)l!==32&&(o[l]=1024);return{floatView:e,uint32View:t,baseTable:i,shiftTable:n,mantissaTable:r,exponentTable:s,offsetTable:o}}var jt=new R,qs=new fe,Et=class{constructor(e,t,i=!1){if(Array.isArray(e))throw new TypeError("THREE.BufferAttribute: array should be a Typed Array.");this.isBufferAttribute=!0,this.name="",this.array=e,this.itemSize=t,this.count=e!==void 0?e.length/t:0,this.normalized=i,this.usage=Oc,this.updateRanges=[],this.gpuType=an,this.version=0}onUploadCallback(){}set needsUpdate(e){e===!0&&this.version++}setUsage(e){return this.usage=e,this}addUpdateRange(e,t){this.updateRanges.push({start:e,count:t})}clearUpdateRanges(){this.updateRanges.length=0}copy(e){return this.name=e.name,this.array=new e.array.constructor(e.array),this.itemSize=e.itemSize,this.count=e.count,this.normalized=e.normalized,this.usage=e.usage,this.gpuType=e.gpuType,this}copyAt(e,t,i){e*=this.itemSize,i*=t.itemSize;for(let n=0,r=this.itemSize;n<r;n++)this.array[e+n]=t.array[i+n];return this}copyArray(e){return this.array.set(e),this}applyMatrix3(e){if(this.itemSize===2)for(let t=0,i=this.count;t<i;t++)qs.fromBufferAttribute(this,t),qs.applyMatrix3(e),this.setXY(t,qs.x,qs.y);else if(this.itemSize===3)for(let t=0,i=this.count;t<i;t++)jt.fromBufferAttribute(this,t),jt.applyMatrix3(e),this.setXYZ(t,jt.x,jt.y,jt.z);return this}applyMatrix4(e){for(let t=0,i=this.count;t<i;t++)jt.fromBufferAttribute(this,t),jt.applyMatrix4(e),this.setXYZ(t,jt.x,jt.y,jt.z);return this}applyNormalMatrix(e){for(let t=0,i=this.count;t<i;t++)jt.fromBufferAttribute(this,t),jt.applyNormalMatrix(e),this.setXYZ(t,jt.x,jt.y,jt.z);return this}transformDirection(e){for(let t=0,i=this.count;t<i;t++)jt.fromBufferAttribute(this,t),jt.transformDirection(e),this.setXYZ(t,jt.x,jt.y,jt.z);return this}set(e,t=0){return this.array.set(e,t),this}getComponent(e,t){let i=this.array[e*this.itemSize+t];return this.normalized&&(i=Hi(i,this.array)),i}setComponent(e,t,i){return this.normalized&&(i=_t(i,this.array)),this.array[e*this.itemSize+t]=i,this}getX(e){let t=this.array[e*this.itemSize];return this.normalized&&(t=Hi(t,this.array)),t}setX(e,t){return this.normalized&&(t=_t(t,this.array)),this.array[e*this.itemSize]=t,this}getY(e){let t=this.array[e*this.itemSize+1];return this.normalized&&(t=Hi(t,this.array)),t}setY(e,t){return this.normalized&&(t=_t(t,this.array)),this.array[e*this.itemSize+1]=t,this}getZ(e){let t=this.array[e*this.itemSize+2];return this.normalized&&(t=Hi(t,this.array)),t}setZ(e,t){return this.normalized&&(t=_t(t,this.array)),this.array[e*this.itemSize+2]=t,this}getW(e){let t=this.array[e*this.itemSize+3];return this.normalized&&(t=Hi(t,this.array)),t}setW(e,t){return this.normalized&&(t=_t(t,this.array)),this.array[e*this.itemSize+3]=t,this}setXY(e,t,i){return e*=this.itemSize,this.normalized&&(t=_t(t,this.array),i=_t(i,this.array)),this.array[e+0]=t,this.array[e+1]=i,this}setXYZ(e,t,i,n){return e*=this.itemSize,this.normalized&&(t=_t(t,this.array),i=_t(i,this.array),n=_t(n,this.array)),this.array[e+0]=t,this.array[e+1]=i,this.array[e+2]=n,this}setXYZW(e,t,i,n,r){return e*=this.itemSize,this.normalized&&(t=_t(t,this.array),i=_t(i,this.array),n=_t(n,this.array),r=_t(r,this.array)),this.array[e+0]=t,this.array[e+1]=i,this.array[e+2]=n,this.array[e+3]=r,this}onUpload(e){return this.onUploadCallback=e,this}clone(){return new this.constructor(this.array,this.itemSize).copy(this)}toJSON(){let e={itemSize:this.itemSize,type:this.array.constructor.name,array:Array.from(this.array),normalized:this.normalized};return this.name!==""&&(e.name=this.name),this.usage!==Oc&&(e.usage=this.usage),e}};var Ao=class extends Et{constructor(e,t,i){super(new Uint16Array(e),t,i)}};var Ro=class extends Et{constructor(e,t,i){super(new Uint32Array(e),t,i)}};var Le=class extends Et{constructor(e,t,i){super(new Float32Array(e),t,i)}},Yf=0,Ii=new et,ql=new Xt,Va=new R,Ai=new Ki,Or=new Ki,ni=new R,rt=class a extends Hn{constructor(){super(),this.isBufferGeometry=!0,Object.defineProperty(this,"id",{value:Yf++}),this.uuid=sn(),this.name="",this.type="BufferGeometry",this.index=null,this.indirect=null,this.attributes={},this.morphAttributes={},this.morphTargetsRelative=!1,this.groups=[],this.boundingBox=null,this.boundingSphere=null,this.drawRange={start:0,count:1/0},this.userData={}}getIndex(){return this.index}setIndex(e){return Array.isArray(e)?this.index=new(Wd(e)?Ro:Ao)(e,1):this.index=e,this}setIndirect(e){return this.indirect=e,this}getIndirect(){return this.indirect}getAttribute(e){return this.attributes[e]}setAttribute(e,t){return this.attributes[e]=t,this}deleteAttribute(e){return delete this.attributes[e],this}hasAttribute(e){return this.attributes[e]!==void 0}addGroup(e,t,i=0){this.groups.push({start:e,count:t,materialIndex:i})}clearGroups(){this.groups=[]}setDrawRange(e,t){this.drawRange.start=e,this.drawRange.count=t}applyMatrix4(e){let t=this.attributes.position;t!==void 0&&(t.applyMatrix4(e),t.needsUpdate=!0);let i=this.attributes.normal;if(i!==void 0){let r=new it().getNormalMatrix(e);i.applyNormalMatrix(r),i.needsUpdate=!0}let n=this.attributes.tangent;return n!==void 0&&(n.transformDirection(e),n.needsUpdate=!0),this.boundingBox!==null&&this.computeBoundingBox(),this.boundingSphere!==null&&this.computeBoundingSphere(),this}applyQuaternion(e){return Ii.makeRotationFromQuaternion(e),this.applyMatrix4(Ii),this}rotateX(e){return Ii.makeRotationX(e),this.applyMatrix4(Ii),this}rotateY(e){return Ii.makeRotationY(e),this.applyMatrix4(Ii),this}rotateZ(e){return Ii.makeRotationZ(e),this.applyMatrix4(Ii),this}translate(e,t,i){return Ii.makeTranslation(e,t,i),this.applyMatrix4(Ii),this}scale(e,t,i){return Ii.makeScale(e,t,i),this.applyMatrix4(Ii),this}lookAt(e){return ql.lookAt(e),ql.updateMatrix(),this.applyMatrix4(ql.matrix),this}center(){return this.computeBoundingBox(),this.boundingBox.getCenter(Va).negate(),this.translate(Va.x,Va.y,Va.z),this}setFromPoints(e){let t=this.getAttribute("position");if(t===void 0){let i=[];for(let n=0,r=e.length;n<r;n++){let s=e[n];i.push(s.x,s.y,s.z||0)}this.setAttribute("position",new Le(i,3))}else{for(let i=0,n=t.count;i<n;i++){let r=e[i];t.setXYZ(i,r.x,r.y,r.z||0)}e.length>t.count&&console.warn("THREE.BufferGeometry: Buffer size too small for points data. Use .dispose() and create a new geometry."),t.needsUpdate=!0}return this}computeBoundingBox(){this.boundingBox===null&&(this.boundingBox=new Ki);let e=this.attributes.position,t=this.morphAttributes.position;if(e&&e.isGLBufferAttribute)return console.error("THREE.BufferGeometry.computeBoundingBox(): GLBufferAttribute requires a manual bounding box.",this),void this.boundingBox.set(new R(-1/0,-1/0,-1/0),new R(1/0,1/0,1/0));if(e!==void 0){if(this.boundingBox.setFromBufferAttribute(e),t)for(let i=0,n=t.length;i<n;i++){let r=t[i];Ai.setFromBufferAttribute(r),this.morphTargetsRelative?(ni.addVectors(this.boundingBox.min,Ai.min),this.boundingBox.expandByPoint(ni),ni.addVectors(this.boundingBox.max,Ai.max),this.boundingBox.expandByPoint(ni)):(this.boundingBox.expandByPoint(Ai.min),this.boundingBox.expandByPoint(Ai.max))}}else this.boundingBox.makeEmpty();(isNaN(this.boundingBox.min.x)||isNaN(this.boundingBox.min.y)||isNaN(this.boundingBox.min.z))&&console.error('THREE.BufferGeometry.computeBoundingBox(): Computed min/max have NaN values. The "position" attribute is likely to have NaN values.',this)}computeBoundingSphere(){this.boundingSphere===null&&(this.boundingSphere=new Ci);let e=this.attributes.position,t=this.morphAttributes.position;if(e&&e.isGLBufferAttribute)return console.error("THREE.BufferGeometry.computeBoundingSphere(): GLBufferAttribute requires a manual bounding sphere.",this),void this.boundingSphere.set(new R,1/0);if(e){let i=this.boundingSphere.center;if(Ai.setFromBufferAttribute(e),t)for(let r=0,s=t.length;r<s;r++){let o=t[r];Or.setFromBufferAttribute(o),this.morphTargetsRelative?(ni.addVectors(Ai.min,Or.min),Ai.expandByPoint(ni),ni.addVectors(Ai.max,Or.max),Ai.expandByPoint(ni)):(Ai.expandByPoint(Or.min),Ai.expandByPoint(Or.max))}Ai.getCenter(i);let n=0;for(let r=0,s=e.count;r<s;r++)ni.fromBufferAttribute(e,r),n=Math.max(n,i.distanceToSquared(ni));if(t)for(let r=0,s=t.length;r<s;r++){let o=t[r],l=this.morphTargetsRelative;for(let c=0,h=o.count;c<h;c++)ni.fromBufferAttribute(o,c),l&&(Va.fromBufferAttribute(e,c),ni.add(Va)),n=Math.max(n,i.distanceToSquared(ni))}this.boundingSphere.radius=Math.sqrt(n),isNaN(this.boundingSphere.radius)&&console.error('THREE.BufferGeometry.computeBoundingSphere(): Computed radius is NaN. The "position" attribute is likely to have NaN values.',this)}}computeTangents(){let e=this.index,t=this.attributes;if(e===null||t.position===void 0||t.normal===void 0||t.uv===void 0)return void console.error("THREE.BufferGeometry: .computeTangents() failed. Missing required attributes (index, position, normal or uv)");let i=t.position,n=t.normal,r=t.uv;this.hasAttribute("tangent")===!1&&this.setAttribute("tangent",new Et(new Float32Array(4*i.count),4));let s=this.getAttribute("tangent"),o=[],l=[];for(let D=0;D<i.count;D++)o[D]=new R,l[D]=new R;let c=new R,h=new R,u=new R,d=new fe,p=new fe,m=new fe,x=new R,f=new R;function v(D,z,O){c.fromBufferAttribute(i,D),h.fromBufferAttribute(i,z),u.fromBufferAttribute(i,O),d.fromBufferAttribute(r,D),p.fromBufferAttribute(r,z),m.fromBufferAttribute(r,O),h.sub(c),u.sub(c),p.sub(d),m.sub(d);let B=1/(p.x*m.y-m.x*p.y);isFinite(B)&&(x.copy(h).multiplyScalar(m.y).addScaledVector(u,-p.y).multiplyScalar(B),f.copy(u).multiplyScalar(p.x).addScaledVector(h,-m.x).multiplyScalar(B),o[D].add(x),o[z].add(x),o[O].add(x),l[D].add(f),l[z].add(f),l[O].add(f))}let g=this.groups;g.length===0&&(g=[{start:0,count:e.count}]);for(let D=0,z=g.length;D<z;++D){let O=g[D],B=O.start;for(let G=B,$=B+O.count;G<$;G+=3)v(e.getX(G+0),e.getX(G+1),e.getX(G+2))}let b=new R,y=new R,E=new R,_=new R;function k(D){E.fromBufferAttribute(n,D),_.copy(E);let z=o[D];b.copy(z),b.sub(E.multiplyScalar(E.dot(z))).normalize(),y.crossVectors(_,z);let O=y.dot(l[D])<0?-1:1;s.setXYZW(D,b.x,b.y,b.z,O)}for(let D=0,z=g.length;D<z;++D){let O=g[D],B=O.start;for(let G=B,$=B+O.count;G<$;G+=3)k(e.getX(G+0)),k(e.getX(G+1)),k(e.getX(G+2))}}computeVertexNormals(){let e=this.index,t=this.getAttribute("position");if(t!==void 0){let i=this.getAttribute("normal");if(i===void 0)i=new Et(new Float32Array(3*t.count),3),this.setAttribute("normal",i);else for(let d=0,p=i.count;d<p;d++)i.setXYZ(d,0,0,0);let n=new R,r=new R,s=new R,o=new R,l=new R,c=new R,h=new R,u=new R;if(e)for(let d=0,p=e.count;d<p;d+=3){let m=e.getX(d+0),x=e.getX(d+1),f=e.getX(d+2);n.fromBufferAttribute(t,m),r.fromBufferAttribute(t,x),s.fromBufferAttribute(t,f),h.subVectors(s,r),u.subVectors(n,r),h.cross(u),o.fromBufferAttribute(i,m),l.fromBufferAttribute(i,x),c.fromBufferAttribute(i,f),o.add(h),l.add(h),c.add(h),i.setXYZ(m,o.x,o.y,o.z),i.setXYZ(x,l.x,l.y,l.z),i.setXYZ(f,c.x,c.y,c.z)}else for(let d=0,p=t.count;d<p;d+=3)n.fromBufferAttribute(t,d+0),r.fromBufferAttribute(t,d+1),s.fromBufferAttribute(t,d+2),h.subVectors(s,r),u.subVectors(n,r),h.cross(u),i.setXYZ(d+0,h.x,h.y,h.z),i.setXYZ(d+1,h.x,h.y,h.z),i.setXYZ(d+2,h.x,h.y,h.z);this.normalizeNormals(),i.needsUpdate=!0}}normalizeNormals(){let e=this.attributes.normal;for(let t=0,i=e.count;t<i;t++)ni.fromBufferAttribute(e,t),ni.normalize(),e.setXYZ(t,ni.x,ni.y,ni.z)}toNonIndexed(){function e(o,l){let c=o.array,h=o.itemSize,u=o.normalized,d=new c.constructor(l.length*h),p=0,m=0;for(let x=0,f=l.length;x<f;x++){p=o.isInterleavedBufferAttribute?l[x]*o.data.stride+o.offset:l[x]*h;for(let v=0;v<h;v++)d[m++]=c[p++]}return new Et(d,h,u)}if(this.index===null)return console.warn("THREE.BufferGeometry.toNonIndexed(): BufferGeometry is already non-indexed."),this;let t=new a,i=this.index.array,n=this.attributes;for(let o in n){let l=e(n[o],i);t.setAttribute(o,l)}let r=this.morphAttributes;for(let o in r){let l=[],c=r[o];for(let h=0,u=c.length;h<u;h++){let d=e(c[h],i);l.push(d)}t.morphAttributes[o]=l}t.morphTargetsRelative=this.morphTargetsRelative;let s=this.groups;for(let o=0,l=s.length;o<l;o++){let c=s[o];t.addGroup(c.start,c.count,c.materialIndex)}return t}toJSON(){let e={metadata:{version:4.6,type:"BufferGeometry",generator:"BufferGeometry.toJSON"}};if(e.uuid=this.uuid,e.type=this.type,this.name!==""&&(e.name=this.name),Object.keys(this.userData).length>0&&(e.userData=this.userData),this.parameters!==void 0){let l=this.parameters;for(let c in l)l[c]!==void 0&&(e[c]=l[c]);return e}e.data={attributes:{}};let t=this.index;t!==null&&(e.data.index={type:t.array.constructor.name,array:Array.prototype.slice.call(t.array)});let i=this.attributes;for(let l in i){let c=i[l];e.data.attributes[l]=c.toJSON(e.data)}let n={},r=!1;for(let l in this.morphAttributes){let c=this.morphAttributes[l],h=[];for(let u=0,d=c.length;u<d;u++){let p=c[u];h.push(p.toJSON(e.data))}h.length>0&&(n[l]=h,r=!0)}r&&(e.data.morphAttributes=n,e.data.morphTargetsRelative=this.morphTargetsRelative);let s=this.groups;s.length>0&&(e.data.groups=JSON.parse(JSON.stringify(s)));let o=this.boundingSphere;return o!==null&&(e.data.boundingSphere={center:o.center.toArray(),radius:o.radius}),e}clone(){return new this.constructor().copy(this)}copy(e){this.index=null,this.attributes={},this.morphAttributes={},this.groups=[],this.boundingBox=null,this.boundingSphere=null;let t={};this.name=e.name;let i=e.index;i!==null&&this.setIndex(i.clone(t));let n=e.attributes;for(let c in n){let h=n[c];this.setAttribute(c,h.clone(t))}let r=e.morphAttributes;for(let c in r){let h=[],u=r[c];for(let d=0,p=u.length;d<p;d++)h.push(u[d].clone(t));this.morphAttributes[c]=h}this.morphTargetsRelative=e.morphTargetsRelative;let s=e.groups;for(let c=0,h=s.length;c<h;c++){let u=s[c];this.addGroup(u.start,u.count,u.materialIndex)}let o=e.boundingBox;o!==null&&(this.boundingBox=o.clone());let l=e.boundingSphere;return l!==null&&(this.boundingSphere=l.clone()),this.drawRange.start=e.drawRange.start,this.drawRange.count=e.drawRange.count,this.userData=e.userData,this}dispose(){this.dispatchEvent({type:"dispose"})}},Nu=new et,aa=new lr,Hs=new Ci,Fu=new R,Ws=new R,js=new R,Xs=new R,Hl=new R,Ys=new R,Ou=new R,Ks=new R,ze=class extends Xt{constructor(e=new rt,t=new gt){super(),this.isMesh=!0,this.type="Mesh",this.geometry=e,this.material=t,this.updateMorphTargets()}copy(e,t){return super.copy(e,t),e.morphTargetInfluences!==void 0&&(this.morphTargetInfluences=e.morphTargetInfluences.slice()),e.morphTargetDictionary!==void 0&&(this.morphTargetDictionary=Object.assign({},e.morphTargetDictionary)),this.material=Array.isArray(e.material)?e.material.slice():e.material,this.geometry=e.geometry,this}updateMorphTargets(){let e=this.geometry.morphAttributes,t=Object.keys(e);if(t.length>0){let i=e[t[0]];if(i!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let n=0,r=i.length;n<r;n++){let s=i[n].name||String(n);this.morphTargetInfluences.push(0),this.morphTargetDictionary[s]=n}}}}getVertexPosition(e,t){let i=this.geometry,n=i.attributes.position,r=i.morphAttributes.position,s=i.morphTargetsRelative;t.fromBufferAttribute(n,e);let o=this.morphTargetInfluences;if(r&&o){Ys.set(0,0,0);for(let l=0,c=r.length;l<c;l++){let h=o[l],u=r[l];h!==0&&(Hl.fromBufferAttribute(u,e),s?Ys.addScaledVector(Hl,h):Ys.addScaledVector(Hl.sub(t),h))}t.add(Ys)}return t}raycast(e,t){let i=this.geometry,n=this.material,r=this.matrixWorld;if(n!==void 0){if(i.boundingSphere===null&&i.computeBoundingSphere(),Hs.copy(i.boundingSphere),Hs.applyMatrix4(r),aa.copy(e.ray).recast(e.near),Hs.containsPoint(aa.origin)===!1&&(aa.intersectSphere(Hs,Fu)===null||aa.origin.distanceToSquared(Fu)>(e.far-e.near)**2))return;Nu.copy(r).invert(),aa.copy(e.ray).applyMatrix4(Nu),i.boundingBox!==null&&aa.intersectsBox(i.boundingBox)===!1||this._computeIntersections(e,t,aa)}}_computeIntersections(e,t,i){let n,r=this.geometry,s=this.material,o=r.index,l=r.attributes.position,c=r.attributes.uv,h=r.attributes.uv1,u=r.attributes.normal,d=r.groups,p=r.drawRange;if(o!==null)if(Array.isArray(s))for(let m=0,x=d.length;m<x;m++){let f=d[m],v=s[f.materialIndex];for(let g=Math.max(f.start,p.start),b=Math.min(o.count,Math.min(f.start+f.count,p.start+p.count));g<b;g+=3)n=$s(this,v,e,i,c,h,u,o.getX(g),o.getX(g+1),o.getX(g+2)),n&&(n.faceIndex=Math.floor(g/3),n.face.materialIndex=f.materialIndex,t.push(n))}else for(let m=Math.max(0,p.start),x=Math.min(o.count,p.start+p.count);m<x;m+=3)n=$s(this,s,e,i,c,h,u,o.getX(m),o.getX(m+1),o.getX(m+2)),n&&(n.faceIndex=Math.floor(m/3),t.push(n));else if(l!==void 0)if(Array.isArray(s))for(let m=0,x=d.length;m<x;m++){let f=d[m],v=s[f.materialIndex];for(let g=Math.max(f.start,p.start),b=Math.min(l.count,Math.min(f.start+f.count,p.start+p.count));g<b;g+=3)n=$s(this,v,e,i,c,h,u,g,g+1,g+2),n&&(n.faceIndex=Math.floor(g/3),n.face.materialIndex=f.materialIndex,t.push(n))}else for(let m=Math.max(0,p.start),x=Math.min(l.count,p.start+p.count);m<x;m+=3)n=$s(this,s,e,i,c,h,u,m,m+1,m+2),n&&(n.faceIndex=Math.floor(m/3),t.push(n))}};function $s(a,e,t,i,n,r,s,o,l,c){a.getVertexPosition(o,Ws),a.getVertexPosition(l,js),a.getVertexPosition(c,Xs);let h=(function(u,d,p,m,x,f,v,g){let b;if(b=d.side===1?m.intersectTriangle(v,f,x,!0,g):m.intersectTriangle(x,f,v,d.side===0,g),b===null)return null;Ks.copy(g),Ks.applyMatrix4(u.matrixWorld);let y=p.ray.origin.distanceTo(Ks);return y<p.near||y>p.far?null:{distance:y,point:Ks.clone(),object:u}})(a,e,t,i,Ws,js,Xs,Ou);if(h){let u=new R;Tn.getBarycoord(Ou,Ws,js,Xs,u),n&&(h.uv=Tn.getInterpolatedAttribute(n,o,l,c,u,new fe)),r&&(h.uv1=Tn.getInterpolatedAttribute(r,o,l,c,u,new fe)),s&&(h.normal=Tn.getInterpolatedAttribute(s,o,l,c,u,new R),h.normal.dot(i.direction)>0&&h.normal.multiplyScalar(-1));let d={a:o,b:l,c,normal:new R,materialIndex:0};Tn.getNormal(Ws,js,Xs,d.normal),h.face=d,h.barycoord=u}return h}var ut=class a extends rt{constructor(e=1,t=1,i=1,n=1,r=1,s=1){super(),this.type="BoxGeometry",this.parameters={width:e,height:t,depth:i,widthSegments:n,heightSegments:r,depthSegments:s};let o=this;n=Math.floor(n),r=Math.floor(r),s=Math.floor(s);let l=[],c=[],h=[],u=[],d=0,p=0;function m(x,f,v,g,b,y,E,_,k,D,z){let O=y/k,B=E/D,G=y/2,$=E/2,H=_/2,W=k+1,j=D+1,re=0,ne=0,ge=new R;for(let Ae=0;Ae<j;Ae++){let ae=Ae*B-$;for(let X=0;X<W;X++){let xe=X*O-G;ge[x]=xe*g,ge[f]=ae*b,ge[v]=H,c.push(ge.x,ge.y,ge.z),ge[x]=0,ge[f]=0,ge[v]=_>0?1:-1,h.push(ge.x,ge.y,ge.z),u.push(X/k),u.push(1-Ae/D),re+=1}}for(let Ae=0;Ae<D;Ae++)for(let ae=0;ae<k;ae++){let X=d+ae+W*Ae,xe=d+ae+W*(Ae+1),ie=d+(ae+1)+W*(Ae+1),de=d+(ae+1)+W*Ae;l.push(X,xe,de),l.push(xe,ie,de),ne+=6}o.addGroup(p,ne,z),p+=ne,d+=re}m("z","y","x",-1,-1,i,t,e,s,r,0),m("z","y","x",1,-1,i,t,-e,s,r,1),m("x","z","y",1,1,e,i,t,n,s,2),m("x","z","y",1,-1,e,i,-t,n,s,3),m("x","y","z",1,-1,e,t,i,n,r,4),m("x","y","z",-1,-1,e,t,-i,n,r,5),this.setIndex(l),this.setAttribute("position",new Le(c,3)),this.setAttribute("normal",new Le(h,3)),this.setAttribute("uv",new Le(u,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.width,e.height,e.depth,e.widthSegments,e.heightSegments,e.depthSegments)}};function cr(a){let e={};for(let t in a){e[t]={};for(let i in a[t]){let n=a[t][i];n&&(n.isColor||n.isMatrix3||n.isMatrix4||n.isVector2||n.isVector3||n.isVector4||n.isTexture||n.isQuaternion)?n.isRenderTargetTexture?(console.warn("UniformsUtils: Textures of render targets cannot be cloned via cloneUniforms() or mergeUniforms()."),e[t][i]=null):e[t][i]=n.clone():Array.isArray(n)?e[t][i]=n.slice():e[t][i]=n}}return e}function mi(a){let e={};for(let t=0;t<a.length;t++){let i=cr(a[t]);for(let n in i)e[n]=i[n]}return e}function Xd(a){let e=a.getRenderTarget();return e===null?a.outputColorSpace:e.isXRRenderTarget===!0?e.texture.colorSpace:vt.workingColorSpace}var Kf={clone:cr,merge:mi},Zt=class extends $i{static get type(){return"ShaderMaterial"}constructor(e){super(),this.isShaderMaterial=!0,this.defines={},this.uniforms={},this.uniformsGroups=[],this.vertexShader=`void main() {
	gl_Position = projectionMatrix * modelViewMatrix * vec4( position, 1.0 );
}`,this.fragmentShader=`void main() {
	gl_FragColor = vec4( 1.0, 0.0, 0.0, 1.0 );
}`,this.linewidth=1,this.wireframe=!1,this.wireframeLinewidth=1,this.fog=!1,this.lights=!1,this.clipping=!1,this.forceSinglePass=!0,this.extensions={clipCullDistance:!1,multiDraw:!1},this.defaultAttributeValues={color:[1,1,1],uv:[0,0],uv1:[0,0]},this.index0AttributeName=void 0,this.uniformsNeedUpdate=!1,this.glslVersion=null,e!==void 0&&this.setValues(e)}copy(e){return super.copy(e),this.fragmentShader=e.fragmentShader,this.vertexShader=e.vertexShader,this.uniforms=cr(e.uniforms),this.uniformsGroups=(function(t){let i=[];for(let n=0;n<t.length;n++)i.push(t[n].clone());return i})(e.uniformsGroups),this.defines=Object.assign({},e.defines),this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.fog=e.fog,this.lights=e.lights,this.clipping=e.clipping,this.extensions=Object.assign({},e.extensions),this.glslVersion=e.glslVersion,this}toJSON(e){let t=super.toJSON(e);t.glslVersion=this.glslVersion,t.uniforms={};for(let n in this.uniforms){let r=this.uniforms[n].value;r&&r.isTexture?t.uniforms[n]={type:"t",value:r.toJSON(e).uuid}:r&&r.isColor?t.uniforms[n]={type:"c",value:r.getHex()}:r&&r.isVector2?t.uniforms[n]={type:"v2",value:r.toArray()}:r&&r.isVector3?t.uniforms[n]={type:"v3",value:r.toArray()}:r&&r.isVector4?t.uniforms[n]={type:"v4",value:r.toArray()}:r&&r.isMatrix3?t.uniforms[n]={type:"m3",value:r.toArray()}:r&&r.isMatrix4?t.uniforms[n]={type:"m4",value:r.toArray()}:t.uniforms[n]={value:r}}Object.keys(this.defines).length>0&&(t.defines=this.defines),t.vertexShader=this.vertexShader,t.fragmentShader=this.fragmentShader,t.lights=this.lights,t.clipping=this.clipping;let i={};for(let n in this.extensions)this.extensions[n]===!0&&(i[n]=!0);return Object.keys(i).length>0&&(t.extensions=i),t}},as=class extends Xt{constructor(){super(),this.isCamera=!0,this.type="Camera",this.matrixWorldInverse=new et,this.projectionMatrix=new et,this.projectionMatrixInverse=new et,this.coordinateSystem=sr}copy(e,t){return super.copy(e,t),this.matrixWorldInverse.copy(e.matrixWorldInverse),this.projectionMatrix.copy(e.projectionMatrix),this.projectionMatrixInverse.copy(e.projectionMatrixInverse),this.coordinateSystem=e.coordinateSystem,this}getWorldDirection(e){return super.getWorldDirection(e).negate()}updateMatrixWorld(e){super.updateMatrixWorld(e),this.matrixWorldInverse.copy(this.matrixWorld).invert()}updateWorldMatrix(e,t){super.updateWorldMatrix(e,t),this.matrixWorldInverse.copy(this.matrixWorld).invert()}clone(){return new this.constructor().copy(this)}},Gn=new R,Bu=new fe,Gu=new fe,si=class extends as{constructor(e=50,t=1,i=.1,n=2e3){super(),this.isPerspectiveCamera=!0,this.type="PerspectiveCamera",this.fov=e,this.zoom=1,this.near=i,this.far=n,this.focus=10,this.aspect=t,this.view=null,this.filmGauge=35,this.filmOffset=0,this.updateProjectionMatrix()}copy(e,t){return super.copy(e,t),this.fov=e.fov,this.zoom=e.zoom,this.near=e.near,this.far=e.far,this.focus=e.focus,this.aspect=e.aspect,this.view=e.view===null?null:Object.assign({},e.view),this.filmGauge=e.filmGauge,this.filmOffset=e.filmOffset,this}setFocalLength(e){let t=.5*this.getFilmHeight()/e;this.fov=2*or*Math.atan(t),this.updateProjectionMatrix()}getFocalLength(){let e=Math.tan(.5*Qa*this.fov);return .5*this.getFilmHeight()/e}getEffectiveFOV(){return 2*or*Math.atan(Math.tan(.5*Qa*this.fov)/this.zoom)}getFilmWidth(){return this.filmGauge*Math.min(this.aspect,1)}getFilmHeight(){return this.filmGauge/Math.max(this.aspect,1)}getViewBounds(e,t,i){Gn.set(-1,-1,.5).applyMatrix4(this.projectionMatrixInverse),t.set(Gn.x,Gn.y).multiplyScalar(-e/Gn.z),Gn.set(1,1,.5).applyMatrix4(this.projectionMatrixInverse),i.set(Gn.x,Gn.y).multiplyScalar(-e/Gn.z)}getViewSize(e,t){return this.getViewBounds(e,Bu,Gu),t.subVectors(Gu,Bu)}setViewOffset(e,t,i,n,r,s){this.aspect=e/t,this.view===null&&(this.view={enabled:!0,fullWidth:1,fullHeight:1,offsetX:0,offsetY:0,width:1,height:1}),this.view.enabled=!0,this.view.fullWidth=e,this.view.fullHeight=t,this.view.offsetX=i,this.view.offsetY=n,this.view.width=r,this.view.height=s,this.updateProjectionMatrix()}clearViewOffset(){this.view!==null&&(this.view.enabled=!1),this.updateProjectionMatrix()}updateProjectionMatrix(){let e=this.near,t=e*Math.tan(.5*Qa*this.fov)/this.zoom,i=2*t,n=this.aspect*i,r=-.5*n,s=this.view;if(this.view!==null&&this.view.enabled){let l=s.fullWidth,c=s.fullHeight;r+=s.offsetX*n/l,t-=s.offsetY*i/c,n*=s.width/l,i*=s.height/c}let o=this.filmOffset;o!==0&&(r+=e*o/this.getFilmWidth()),this.projectionMatrix.makePerspective(r,r+n,t,t-i,e,this.far,this.coordinateSystem),this.projectionMatrixInverse.copy(this.projectionMatrix).invert()}toJSON(e){let t=super.toJSON(e);return t.object.fov=this.fov,t.object.zoom=this.zoom,t.object.near=this.near,t.object.far=this.far,t.object.focus=this.focus,t.object.aspect=this.aspect,this.view!==null&&(t.object.view=Object.assign({},this.view)),t.object.filmGauge=this.filmGauge,t.object.filmOffset=this.filmOffset,t}},qa=-90,Hc=class extends Xt{constructor(e,t,i){super(),this.type="CubeCamera",this.renderTarget=i,this.coordinateSystem=null,this.activeMipmapLevel=0;let n=new si(qa,1,e,t);n.layers=this.layers,this.add(n);let r=new si(qa,1,e,t);r.layers=this.layers,this.add(r);let s=new si(qa,1,e,t);s.layers=this.layers,this.add(s);let o=new si(qa,1,e,t);o.layers=this.layers,this.add(o);let l=new si(qa,1,e,t);l.layers=this.layers,this.add(l);let c=new si(qa,1,e,t);c.layers=this.layers,this.add(c)}updateCoordinateSystem(){let e=this.coordinateSystem,t=this.children.concat(),[i,n,r,s,o,l]=t;for(let c of t)this.remove(c);if(e===sr)i.up.set(0,1,0),i.lookAt(1,0,0),n.up.set(0,1,0),n.lookAt(-1,0,0),r.up.set(0,0,-1),r.lookAt(0,1,0),s.up.set(0,0,1),s.lookAt(0,-1,0),o.up.set(0,1,0),o.lookAt(0,0,1),l.up.set(0,1,0),l.lookAt(0,0,-1);else{if(e!==So)throw new Error("THREE.CubeCamera.updateCoordinateSystem(): Invalid coordinate system: "+e);i.up.set(0,-1,0),i.lookAt(-1,0,0),n.up.set(0,-1,0),n.lookAt(1,0,0),r.up.set(0,0,1),r.lookAt(0,1,0),s.up.set(0,0,-1),s.lookAt(0,-1,0),o.up.set(0,-1,0),o.lookAt(0,0,1),l.up.set(0,-1,0),l.lookAt(0,0,-1)}for(let c of t)this.add(c),c.updateMatrixWorld()}update(e,t){this.parent===null&&this.updateMatrixWorld();let{renderTarget:i,activeMipmapLevel:n}=this;this.coordinateSystem!==e.coordinateSystem&&(this.coordinateSystem=e.coordinateSystem,this.updateCoordinateSystem());let[r,s,o,l,c,h]=this.children,u=e.getRenderTarget(),d=e.getActiveCubeFace(),p=e.getActiveMipmapLevel(),m=e.xr.enabled;e.xr.enabled=!1;let x=i.texture.generateMipmaps;i.texture.generateMipmaps=!1,e.setRenderTarget(i,0,n),e.render(t,r),e.setRenderTarget(i,1,n),e.render(t,s),e.setRenderTarget(i,2,n),e.render(t,o),e.setRenderTarget(i,3,n),e.render(t,l),e.setRenderTarget(i,4,n),e.render(t,c),i.texture.generateMipmaps=x,e.setRenderTarget(i,5,n),e.render(t,h),e.setRenderTarget(u,d,p),e.xr.enabled=m,i.texture.needsPMREMUpdate=!0}},Co=class extends gi{constructor(e,t,i,n,r,s,o,l,c,h){super(e=e!==void 0?e:[],t=t!==void 0?t:ir,i,n,r,s,o,l,c,h),this.isCubeTexture=!0,this.flipY=!1}get images(){return this.image}set images(e){this.image=e}},Wc=class extends Yi{constructor(e=1,t={}){super(e,e,t),this.isWebGLCubeRenderTarget=!0;let i={width:e,height:e,depth:1},n=[i,i,i,i,i,i];this.texture=new Co(n,t.mapping,t.wrapS,t.wrapT,t.magFilter,t.minFilter,t.format,t.type,t.anisotropy,t.colorSpace),this.texture.isRenderTargetTexture=!0,this.texture.generateMipmaps=t.generateMipmaps!==void 0&&t.generateMipmaps,this.texture.minFilter=t.minFilter!==void 0?t.minFilter:Wi}fromEquirectangularTexture(e,t){this.texture.type=t.type,this.texture.colorSpace=t.colorSpace,this.texture.generateMipmaps=t.generateMipmaps,this.texture.minFilter=t.minFilter,this.texture.magFilter=t.magFilter;let i={uniforms:{tEquirect:{value:null}},vertexShader:`

				varying vec3 vWorldDirection;

				vec3 transformDirection( in vec3 dir, in mat4 matrix ) {

					return normalize( ( matrix * vec4( dir, 0.0 ) ).xyz );

				}

				void main() {

					vWorldDirection = transformDirection( position, modelMatrix );

					#include <begin_vertex>
					#include <project_vertex>

				}
			`,fragmentShader:`

				uniform sampler2D tEquirect;

				varying vec3 vWorldDirection;

				#include <common>

				void main() {

					vec3 direction = normalize( vWorldDirection );

					vec2 sampleUV = equirectUv( direction );

					gl_FragColor = texture2D( tEquirect, sampleUV );

				}
			`},n=new ut(5,5,5),r=new Zt({name:"CubemapFromEquirect",uniforms:cr(i.uniforms),vertexShader:i.vertexShader,fragmentShader:i.fragmentShader,side:1,blending:0});r.uniforms.tEquirect.value=t;let s=new ze(n,r),o=t.minFilter;return t.minFilter===Ja&&(t.minFilter=Wi),new Hc(1,10,this).update(e,s),t.minFilter=o,s.geometry.dispose(),s.material.dispose(),this}clear(e,t,i,n){let r=e.getRenderTarget();for(let s=0;s<6;s++)e.setRenderTarget(this,s),e.clear(t,i,n);e.setRenderTarget(r)}},Wl=new R,$f=new R,Jf=new it,Mn=class{constructor(e=new R(1,0,0),t=0){this.isPlane=!0,this.normal=e,this.constant=t}set(e,t){return this.normal.copy(e),this.constant=t,this}setComponents(e,t,i,n){return this.normal.set(e,t,i),this.constant=n,this}setFromNormalAndCoplanarPoint(e,t){return this.normal.copy(e),this.constant=-t.dot(this.normal),this}setFromCoplanarPoints(e,t,i){let n=Wl.subVectors(i,t).cross($f.subVectors(e,t)).normalize();return this.setFromNormalAndCoplanarPoint(n,e),this}copy(e){return this.normal.copy(e.normal),this.constant=e.constant,this}normalize(){let e=1/this.normal.length();return this.normal.multiplyScalar(e),this.constant*=e,this}negate(){return this.constant*=-1,this.normal.negate(),this}distanceToPoint(e){return this.normal.dot(e)+this.constant}distanceToSphere(e){return this.distanceToPoint(e.center)-e.radius}projectPoint(e,t){return t.copy(e).addScaledVector(this.normal,-this.distanceToPoint(e))}intersectLine(e,t){let i=e.delta(Wl),n=this.normal.dot(i);if(n===0)return this.distanceToPoint(e.start)===0?t.copy(e.start):null;let r=-(e.start.dot(this.normal)+this.constant)/n;return r<0||r>1?null:t.copy(e.start).addScaledVector(i,r)}intersectsLine(e){let t=this.distanceToPoint(e.start),i=this.distanceToPoint(e.end);return t<0&&i>0||i<0&&t>0}intersectsBox(e){return e.intersectsPlane(this)}intersectsSphere(e){return e.intersectsPlane(this)}coplanarPoint(e){return e.copy(this.normal).multiplyScalar(-this.constant)}applyMatrix4(e,t){let i=t||Jf.getNormalMatrix(e),n=this.coplanarPoint(Wl).applyMatrix4(e),r=this.normal.applyMatrix3(i).normalize();return this.constant=-n.dot(r),this}translate(e){return this.constant-=e.dot(this.normal),this}equals(e){return e.normal.equals(this.normal)&&e.constant===this.constant}clone(){return new this.constructor().copy(this)}},ra=new Ci,Js=new R,hr=class{constructor(e=new Mn,t=new Mn,i=new Mn,n=new Mn,r=new Mn,s=new Mn){this.planes=[e,t,i,n,r,s]}set(e,t,i,n,r,s){let o=this.planes;return o[0].copy(e),o[1].copy(t),o[2].copy(i),o[3].copy(n),o[4].copy(r),o[5].copy(s),this}copy(e){let t=this.planes;for(let i=0;i<6;i++)t[i].copy(e.planes[i]);return this}setFromProjectionMatrix(e,t=2e3){let i=this.planes,n=e.elements,r=n[0],s=n[1],o=n[2],l=n[3],c=n[4],h=n[5],u=n[6],d=n[7],p=n[8],m=n[9],x=n[10],f=n[11],v=n[12],g=n[13],b=n[14],y=n[15];if(i[0].setComponents(l-r,d-c,f-p,y-v).normalize(),i[1].setComponents(l+r,d+c,f+p,y+v).normalize(),i[2].setComponents(l+s,d+h,f+m,y+g).normalize(),i[3].setComponents(l-s,d-h,f-m,y-g).normalize(),i[4].setComponents(l-o,d-u,f-x,y-b).normalize(),t===sr)i[5].setComponents(l+o,d+u,f+x,y+b).normalize();else{if(t!==So)throw new Error("THREE.Frustum.setFromProjectionMatrix(): Invalid coordinate system: "+t);i[5].setComponents(o,u,x,b).normalize()}return this}intersectsObject(e){if(e.boundingSphere!==void 0)e.boundingSphere===null&&e.computeBoundingSphere(),ra.copy(e.boundingSphere).applyMatrix4(e.matrixWorld);else{let t=e.geometry;t.boundingSphere===null&&t.computeBoundingSphere(),ra.copy(t.boundingSphere).applyMatrix4(e.matrixWorld)}return this.intersectsSphere(ra)}intersectsSprite(e){return ra.center.set(0,0,0),ra.radius=.7071067811865476,ra.applyMatrix4(e.matrixWorld),this.intersectsSphere(ra)}intersectsSphere(e){let t=this.planes,i=e.center,n=-e.radius;for(let r=0;r<6;r++)if(t[r].distanceToPoint(i)<n)return!1;return!0}intersectsBox(e){let t=this.planes;for(let i=0;i<6;i++){let n=t[i];if(Js.x=n.normal.x>0?e.max.x:e.min.x,Js.y=n.normal.y>0?e.max.y:e.min.y,Js.z=n.normal.z>0?e.max.z:e.min.z,n.distanceToPoint(Js)<0)return!1}return!0}containsPoint(e){let t=this.planes;for(let i=0;i<6;i++)if(t[i].distanceToPoint(e)<0)return!1;return!0}clone(){return new this.constructor().copy(this)}};function Yd(){let a=null,e=!1,t=null,i=null;function n(r,s){t(r,s),i=a.requestAnimationFrame(n)}return{start:function(){e!==!0&&t!==null&&(i=a.requestAnimationFrame(n),e=!0)},stop:function(){a.cancelAnimationFrame(i),e=!1},setAnimationLoop:function(r){t=r},setContext:function(r){a=r}}}function Zf(a){let e=new WeakMap;return{get:function(t){return t.isInterleavedBufferAttribute&&(t=t.data),e.get(t)},remove:function(t){t.isInterleavedBufferAttribute&&(t=t.data);let i=e.get(t);i&&(a.deleteBuffer(i.buffer),e.delete(t))},update:function(t,i){if(t.isInterleavedBufferAttribute&&(t=t.data),t.isGLBufferAttribute){let r=e.get(t);return void((!r||r.version<t.version)&&e.set(t,{buffer:t.buffer,type:t.type,bytesPerElement:t.elementSize,version:t.version}))}let n=e.get(t);if(n===void 0)e.set(t,(function(r,s){let o=r.array,l=r.usage,c=o.byteLength,h=a.createBuffer(),u;if(a.bindBuffer(s,h),a.bufferData(s,o,l),r.onUploadCallback(),o instanceof Float32Array)u=a.FLOAT;else if(o instanceof Uint16Array)u=r.isFloat16BufferAttribute?a.HALF_FLOAT:a.UNSIGNED_SHORT;else if(o instanceof Int16Array)u=a.SHORT;else if(o instanceof Uint32Array)u=a.UNSIGNED_INT;else if(o instanceof Int32Array)u=a.INT;else if(o instanceof Int8Array)u=a.BYTE;else if(o instanceof Uint8Array)u=a.UNSIGNED_BYTE;else{if(!(o instanceof Uint8ClampedArray))throw new Error("THREE.WebGLAttributes: Unsupported buffer data format: "+o);u=a.UNSIGNED_BYTE}return{buffer:h,type:u,bytesPerElement:o.BYTES_PER_ELEMENT,version:r.version,size:c}})(t,i));else if(n.version<t.version){if(n.size!==t.array.byteLength)throw new Error("THREE.WebGLAttributes: The size of the buffer attribute's array buffer does not match the original size. Resizing buffer attributes is not supported.");(function(r,s,o){let l=s.array,c=s.updateRanges;if(a.bindBuffer(o,r),c.length===0)a.bufferSubData(o,0,l);else{c.sort(((u,d)=>u.start-d.start));let h=0;for(let u=1;u<c.length;u++){let d=c[h],p=c[u];p.start<=d.start+d.count+1?d.count=Math.max(d.count,p.start+p.count-d.start):(++h,c[h]=p)}c.length=h+1;for(let u=0,d=c.length;u<d;u++){let p=c[u];a.bufferSubData(o,p.start*l.BYTES_PER_ELEMENT,l,p.start,p.count)}s.clearUpdateRanges()}s.onUploadCallback()})(n.buffer,t,i),n.version=t.version}}}}var Mt=class a extends rt{constructor(e=1,t=1,i=1,n=1){super(),this.type="PlaneGeometry",this.parameters={width:e,height:t,widthSegments:i,heightSegments:n};let r=e/2,s=t/2,o=Math.floor(i),l=Math.floor(n),c=o+1,h=l+1,u=e/o,d=t/l,p=[],m=[],x=[],f=[];for(let v=0;v<h;v++){let g=v*d-s;for(let b=0;b<c;b++){let y=b*u-r;m.push(y,-g,0),x.push(0,0,1),f.push(b/o),f.push(1-v/l)}}for(let v=0;v<l;v++)for(let g=0;g<o;g++){let b=g+c*v,y=g+c*(v+1),E=g+1+c*(v+1),_=g+1+c*v;p.push(b,y,_),p.push(y,E,_)}this.setIndex(p),this.setAttribute("position",new Le(m,3)),this.setAttribute("normal",new Le(x,3)),this.setAttribute("uv",new Le(f,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.width,e.height,e.widthSegments,e.heightSegments)}},Qe={alphahash_fragment:`#ifdef USE_ALPHAHASH
	if ( diffuseColor.a < getAlphaHashThreshold( vPosition ) ) discard;
#endif`,alphahash_pars_fragment:`#ifdef USE_ALPHAHASH
	const float ALPHA_HASH_SCALE = 0.05;
	float hash2D( vec2 value ) {
		return fract( 1.0e4 * sin( 17.0 * value.x + 0.1 * value.y ) * ( 0.1 + abs( sin( 13.0 * value.y + value.x ) ) ) );
	}
	float hash3D( vec3 value ) {
		return hash2D( vec2( hash2D( value.xy ), value.z ) );
	}
	float getAlphaHashThreshold( vec3 position ) {
		float maxDeriv = max(
			length( dFdx( position.xyz ) ),
			length( dFdy( position.xyz ) )
		);
		float pixScale = 1.0 / ( ALPHA_HASH_SCALE * maxDeriv );
		vec2 pixScales = vec2(
			exp2( floor( log2( pixScale ) ) ),
			exp2( ceil( log2( pixScale ) ) )
		);
		vec2 alpha = vec2(
			hash3D( floor( pixScales.x * position.xyz ) ),
			hash3D( floor( pixScales.y * position.xyz ) )
		);
		float lerpFactor = fract( log2( pixScale ) );
		float x = ( 1.0 - lerpFactor ) * alpha.x + lerpFactor * alpha.y;
		float a = min( lerpFactor, 1.0 - lerpFactor );
		vec3 cases = vec3(
			x * x / ( 2.0 * a * ( 1.0 - a ) ),
			( x - 0.5 * a ) / ( 1.0 - a ),
			1.0 - ( ( 1.0 - x ) * ( 1.0 - x ) / ( 2.0 * a * ( 1.0 - a ) ) )
		);
		float threshold = ( x < ( 1.0 - a ) )
			? ( ( x < a ) ? cases.x : cases.y )
			: cases.z;
		return clamp( threshold , 1.0e-6, 1.0 );
	}
#endif`,alphamap_fragment:`#ifdef USE_ALPHAMAP
	diffuseColor.a *= texture2D( alphaMap, vAlphaMapUv ).g;
#endif`,alphamap_pars_fragment:`#ifdef USE_ALPHAMAP
	uniform sampler2D alphaMap;
#endif`,alphatest_fragment:`#ifdef USE_ALPHATEST
	#ifdef ALPHA_TO_COVERAGE
	diffuseColor.a = smoothstep( alphaTest, alphaTest + fwidth( diffuseColor.a ), diffuseColor.a );
	if ( diffuseColor.a == 0.0 ) discard;
	#else
	if ( diffuseColor.a < alphaTest ) discard;
	#endif
#endif`,alphatest_pars_fragment:`#ifdef USE_ALPHATEST
	uniform float alphaTest;
#endif`,aomap_fragment:`#ifdef USE_AOMAP
	float ambientOcclusion = ( texture2D( aoMap, vAoMapUv ).r - 1.0 ) * aoMapIntensity + 1.0;
	reflectedLight.indirectDiffuse *= ambientOcclusion;
	#if defined( USE_CLEARCOAT ) 
		clearcoatSpecularIndirect *= ambientOcclusion;
	#endif
	#if defined( USE_SHEEN ) 
		sheenSpecularIndirect *= ambientOcclusion;
	#endif
	#if defined( USE_ENVMAP ) && defined( STANDARD )
		float dotNV = saturate( dot( geometryNormal, geometryViewDir ) );
		reflectedLight.indirectSpecular *= computeSpecularOcclusion( dotNV, ambientOcclusion, material.roughness );
	#endif
#endif`,aomap_pars_fragment:`#ifdef USE_AOMAP
	uniform sampler2D aoMap;
	uniform float aoMapIntensity;
#endif`,batching_pars_vertex:`#ifdef USE_BATCHING
	#if ! defined( GL_ANGLE_multi_draw )
	#define gl_DrawID _gl_DrawID
	uniform int _gl_DrawID;
	#endif
	uniform highp sampler2D batchingTexture;
	uniform highp usampler2D batchingIdTexture;
	mat4 getBatchingMatrix( const in float i ) {
		int size = textureSize( batchingTexture, 0 ).x;
		int j = int( i ) * 4;
		int x = j % size;
		int y = j / size;
		vec4 v1 = texelFetch( batchingTexture, ivec2( x, y ), 0 );
		vec4 v2 = texelFetch( batchingTexture, ivec2( x + 1, y ), 0 );
		vec4 v3 = texelFetch( batchingTexture, ivec2( x + 2, y ), 0 );
		vec4 v4 = texelFetch( batchingTexture, ivec2( x + 3, y ), 0 );
		return mat4( v1, v2, v3, v4 );
	}
	float getIndirectIndex( const in int i ) {
		int size = textureSize( batchingIdTexture, 0 ).x;
		int x = i % size;
		int y = i / size;
		return float( texelFetch( batchingIdTexture, ivec2( x, y ), 0 ).r );
	}
#endif
#ifdef USE_BATCHING_COLOR
	uniform sampler2D batchingColorTexture;
	vec3 getBatchingColor( const in float i ) {
		int size = textureSize( batchingColorTexture, 0 ).x;
		int j = int( i );
		int x = j % size;
		int y = j / size;
		return texelFetch( batchingColorTexture, ivec2( x, y ), 0 ).rgb;
	}
#endif`,batching_vertex:`#ifdef USE_BATCHING
	mat4 batchingMatrix = getBatchingMatrix( getIndirectIndex( gl_DrawID ) );
#endif`,begin_vertex:`vec3 transformed = vec3( position );
#ifdef USE_ALPHAHASH
	vPosition = vec3( position );
#endif`,beginnormal_vertex:`vec3 objectNormal = vec3( normal );
#ifdef USE_TANGENT
	vec3 objectTangent = vec3( tangent.xyz );
#endif`,bsdfs:`float G_BlinnPhong_Implicit( ) {
	return 0.25;
}
float D_BlinnPhong( const in float shininess, const in float dotNH ) {
	return RECIPROCAL_PI * ( shininess * 0.5 + 1.0 ) * pow( dotNH, shininess );
}
vec3 BRDF_BlinnPhong( const in vec3 lightDir, const in vec3 viewDir, const in vec3 normal, const in vec3 specularColor, const in float shininess ) {
	vec3 halfDir = normalize( lightDir + viewDir );
	float dotNH = saturate( dot( normal, halfDir ) );
	float dotVH = saturate( dot( viewDir, halfDir ) );
	vec3 F = F_Schlick( specularColor, 1.0, dotVH );
	float G = G_BlinnPhong_Implicit( );
	float D = D_BlinnPhong( shininess, dotNH );
	return F * ( G * D );
} // validated`,iridescence_fragment:`#ifdef USE_IRIDESCENCE
	const mat3 XYZ_TO_REC709 = mat3(
		 3.2404542, -0.9692660,  0.0556434,
		-1.5371385,  1.8760108, -0.2040259,
		-0.4985314,  0.0415560,  1.0572252
	);
	vec3 Fresnel0ToIor( vec3 fresnel0 ) {
		vec3 sqrtF0 = sqrt( fresnel0 );
		return ( vec3( 1.0 ) + sqrtF0 ) / ( vec3( 1.0 ) - sqrtF0 );
	}
	vec3 IorToFresnel0( vec3 transmittedIor, float incidentIor ) {
		return pow2( ( transmittedIor - vec3( incidentIor ) ) / ( transmittedIor + vec3( incidentIor ) ) );
	}
	float IorToFresnel0( float transmittedIor, float incidentIor ) {
		return pow2( ( transmittedIor - incidentIor ) / ( transmittedIor + incidentIor ));
	}
	vec3 evalSensitivity( float OPD, vec3 shift ) {
		float phase = 2.0 * PI * OPD * 1.0e-9;
		vec3 val = vec3( 5.4856e-13, 4.4201e-13, 5.2481e-13 );
		vec3 pos = vec3( 1.6810e+06, 1.7953e+06, 2.2084e+06 );
		vec3 var = vec3( 4.3278e+09, 9.3046e+09, 6.6121e+09 );
		vec3 xyz = val * sqrt( 2.0 * PI * var ) * cos( pos * phase + shift ) * exp( - pow2( phase ) * var );
		xyz.x += 9.7470e-14 * sqrt( 2.0 * PI * 4.5282e+09 ) * cos( 2.2399e+06 * phase + shift[ 0 ] ) * exp( - 4.5282e+09 * pow2( phase ) );
		xyz /= 1.0685e-7;
		vec3 rgb = XYZ_TO_REC709 * xyz;
		return rgb;
	}
	vec3 evalIridescence( float outsideIOR, float eta2, float cosTheta1, float thinFilmThickness, vec3 baseF0 ) {
		vec3 I;
		float iridescenceIOR = mix( outsideIOR, eta2, smoothstep( 0.0, 0.03, thinFilmThickness ) );
		float sinTheta2Sq = pow2( outsideIOR / iridescenceIOR ) * ( 1.0 - pow2( cosTheta1 ) );
		float cosTheta2Sq = 1.0 - sinTheta2Sq;
		if ( cosTheta2Sq < 0.0 ) {
			return vec3( 1.0 );
		}
		float cosTheta2 = sqrt( cosTheta2Sq );
		float R0 = IorToFresnel0( iridescenceIOR, outsideIOR );
		float R12 = F_Schlick( R0, 1.0, cosTheta1 );
		float T121 = 1.0 - R12;
		float phi12 = 0.0;
		if ( iridescenceIOR < outsideIOR ) phi12 = PI;
		float phi21 = PI - phi12;
		vec3 baseIOR = Fresnel0ToIor( clamp( baseF0, 0.0, 0.9999 ) );		vec3 R1 = IorToFresnel0( baseIOR, iridescenceIOR );
		vec3 R23 = F_Schlick( R1, 1.0, cosTheta2 );
		vec3 phi23 = vec3( 0.0 );
		if ( baseIOR[ 0 ] < iridescenceIOR ) phi23[ 0 ] = PI;
		if ( baseIOR[ 1 ] < iridescenceIOR ) phi23[ 1 ] = PI;
		if ( baseIOR[ 2 ] < iridescenceIOR ) phi23[ 2 ] = PI;
		float OPD = 2.0 * iridescenceIOR * thinFilmThickness * cosTheta2;
		vec3 phi = vec3( phi21 ) + phi23;
		vec3 R123 = clamp( R12 * R23, 1e-5, 0.9999 );
		vec3 r123 = sqrt( R123 );
		vec3 Rs = pow2( T121 ) * R23 / ( vec3( 1.0 ) - R123 );
		vec3 C0 = R12 + Rs;
		I = C0;
		vec3 Cm = Rs - T121;
		for ( int m = 1; m <= 2; ++ m ) {
			Cm *= r123;
			vec3 Sm = 2.0 * evalSensitivity( float( m ) * OPD, float( m ) * phi );
			I += Cm * Sm;
		}
		return max( I, vec3( 0.0 ) );
	}
#endif`,bumpmap_pars_fragment:`#ifdef USE_BUMPMAP
	uniform sampler2D bumpMap;
	uniform float bumpScale;
	vec2 dHdxy_fwd() {
		vec2 dSTdx = dFdx( vBumpMapUv );
		vec2 dSTdy = dFdy( vBumpMapUv );
		float Hll = bumpScale * texture2D( bumpMap, vBumpMapUv ).x;
		float dBx = bumpScale * texture2D( bumpMap, vBumpMapUv + dSTdx ).x - Hll;
		float dBy = bumpScale * texture2D( bumpMap, vBumpMapUv + dSTdy ).x - Hll;
		return vec2( dBx, dBy );
	}
	vec3 perturbNormalArb( vec3 surf_pos, vec3 surf_norm, vec2 dHdxy, float faceDirection ) {
		vec3 vSigmaX = normalize( dFdx( surf_pos.xyz ) );
		vec3 vSigmaY = normalize( dFdy( surf_pos.xyz ) );
		vec3 vN = surf_norm;
		vec3 R1 = cross( vSigmaY, vN );
		vec3 R2 = cross( vN, vSigmaX );
		float fDet = dot( vSigmaX, R1 ) * faceDirection;
		vec3 vGrad = sign( fDet ) * ( dHdxy.x * R1 + dHdxy.y * R2 );
		return normalize( abs( fDet ) * surf_norm - vGrad );
	}
#endif`,clipping_planes_fragment:`#if NUM_CLIPPING_PLANES > 0
	vec4 plane;
	#ifdef ALPHA_TO_COVERAGE
		float distanceToPlane, distanceGradient;
		float clipOpacity = 1.0;
		#pragma unroll_loop_start
		for ( int i = 0; i < UNION_CLIPPING_PLANES; i ++ ) {
			plane = clippingPlanes[ i ];
			distanceToPlane = - dot( vClipPosition, plane.xyz ) + plane.w;
			distanceGradient = fwidth( distanceToPlane ) / 2.0;
			clipOpacity *= smoothstep( - distanceGradient, distanceGradient, distanceToPlane );
			if ( clipOpacity == 0.0 ) discard;
		}
		#pragma unroll_loop_end
		#if UNION_CLIPPING_PLANES < NUM_CLIPPING_PLANES
			float unionClipOpacity = 1.0;
			#pragma unroll_loop_start
			for ( int i = UNION_CLIPPING_PLANES; i < NUM_CLIPPING_PLANES; i ++ ) {
				plane = clippingPlanes[ i ];
				distanceToPlane = - dot( vClipPosition, plane.xyz ) + plane.w;
				distanceGradient = fwidth( distanceToPlane ) / 2.0;
				unionClipOpacity *= 1.0 - smoothstep( - distanceGradient, distanceGradient, distanceToPlane );
			}
			#pragma unroll_loop_end
			clipOpacity *= 1.0 - unionClipOpacity;
		#endif
		diffuseColor.a *= clipOpacity;
		if ( diffuseColor.a == 0.0 ) discard;
	#else
		#pragma unroll_loop_start
		for ( int i = 0; i < UNION_CLIPPING_PLANES; i ++ ) {
			plane = clippingPlanes[ i ];
			if ( dot( vClipPosition, plane.xyz ) > plane.w ) discard;
		}
		#pragma unroll_loop_end
		#if UNION_CLIPPING_PLANES < NUM_CLIPPING_PLANES
			bool clipped = true;
			#pragma unroll_loop_start
			for ( int i = UNION_CLIPPING_PLANES; i < NUM_CLIPPING_PLANES; i ++ ) {
				plane = clippingPlanes[ i ];
				clipped = ( dot( vClipPosition, plane.xyz ) > plane.w ) && clipped;
			}
			#pragma unroll_loop_end
			if ( clipped ) discard;
		#endif
	#endif
#endif`,clipping_planes_pars_fragment:`#if NUM_CLIPPING_PLANES > 0
	varying vec3 vClipPosition;
	uniform vec4 clippingPlanes[ NUM_CLIPPING_PLANES ];
#endif`,clipping_planes_pars_vertex:`#if NUM_CLIPPING_PLANES > 0
	varying vec3 vClipPosition;
#endif`,clipping_planes_vertex:`#if NUM_CLIPPING_PLANES > 0
	vClipPosition = - mvPosition.xyz;
#endif`,color_fragment:`#if defined( USE_COLOR_ALPHA )
	diffuseColor *= vColor;
#elif defined( USE_COLOR )
	diffuseColor.rgb *= vColor;
#endif`,color_pars_fragment:`#if defined( USE_COLOR_ALPHA )
	varying vec4 vColor;
#elif defined( USE_COLOR )
	varying vec3 vColor;
#endif`,color_pars_vertex:`#if defined( USE_COLOR_ALPHA )
	varying vec4 vColor;
#elif defined( USE_COLOR ) || defined( USE_INSTANCING_COLOR ) || defined( USE_BATCHING_COLOR )
	varying vec3 vColor;
#endif`,color_vertex:`#if defined( USE_COLOR_ALPHA )
	vColor = vec4( 1.0 );
#elif defined( USE_COLOR ) || defined( USE_INSTANCING_COLOR ) || defined( USE_BATCHING_COLOR )
	vColor = vec3( 1.0 );
#endif
#ifdef USE_COLOR
	vColor *= color;
#endif
#ifdef USE_INSTANCING_COLOR
	vColor.xyz *= instanceColor.xyz;
#endif
#ifdef USE_BATCHING_COLOR
	vec3 batchingColor = getBatchingColor( getIndirectIndex( gl_DrawID ) );
	vColor.xyz *= batchingColor.xyz;
#endif`,common:`#define PI 3.141592653589793
#define PI2 6.283185307179586
#define PI_HALF 1.5707963267948966
#define RECIPROCAL_PI 0.3183098861837907
#define RECIPROCAL_PI2 0.15915494309189535
#define EPSILON 1e-6
#ifndef saturate
#define saturate( a ) clamp( a, 0.0, 1.0 )
#endif
#define whiteComplement( a ) ( 1.0 - saturate( a ) )
float pow2( const in float x ) { return x*x; }
vec3 pow2( const in vec3 x ) { return x*x; }
float pow3( const in float x ) { return x*x*x; }
float pow4( const in float x ) { float x2 = x*x; return x2*x2; }
float max3( const in vec3 v ) { return max( max( v.x, v.y ), v.z ); }
float average( const in vec3 v ) { return dot( v, vec3( 0.3333333 ) ); }
highp float rand( const in vec2 uv ) {
	const highp float a = 12.9898, b = 78.233, c = 43758.5453;
	highp float dt = dot( uv.xy, vec2( a,b ) ), sn = mod( dt, PI );
	return fract( sin( sn ) * c );
}
#ifdef HIGH_PRECISION
	float precisionSafeLength( vec3 v ) { return length( v ); }
#else
	float precisionSafeLength( vec3 v ) {
		float maxComponent = max3( abs( v ) );
		return length( v / maxComponent ) * maxComponent;
	}
#endif
struct IncidentLight {
	vec3 color;
	vec3 direction;
	bool visible;
};
struct ReflectedLight {
	vec3 directDiffuse;
	vec3 directSpecular;
	vec3 indirectDiffuse;
	vec3 indirectSpecular;
};
#ifdef USE_ALPHAHASH
	varying vec3 vPosition;
#endif
vec3 transformDirection( in vec3 dir, in mat4 matrix ) {
	return normalize( ( matrix * vec4( dir, 0.0 ) ).xyz );
}
vec3 inverseTransformDirection( in vec3 dir, in mat4 matrix ) {
	return normalize( ( vec4( dir, 0.0 ) * matrix ).xyz );
}
mat3 transposeMat3( const in mat3 m ) {
	mat3 tmp;
	tmp[ 0 ] = vec3( m[ 0 ].x, m[ 1 ].x, m[ 2 ].x );
	tmp[ 1 ] = vec3( m[ 0 ].y, m[ 1 ].y, m[ 2 ].y );
	tmp[ 2 ] = vec3( m[ 0 ].z, m[ 1 ].z, m[ 2 ].z );
	return tmp;
}
bool isPerspectiveMatrix( mat4 m ) {
	return m[ 2 ][ 3 ] == - 1.0;
}
vec2 equirectUv( in vec3 dir ) {
	float u = atan( dir.z, dir.x ) * RECIPROCAL_PI2 + 0.5;
	float v = asin( clamp( dir.y, - 1.0, 1.0 ) ) * RECIPROCAL_PI + 0.5;
	return vec2( u, v );
}
vec3 BRDF_Lambert( const in vec3 diffuseColor ) {
	return RECIPROCAL_PI * diffuseColor;
}
vec3 F_Schlick( const in vec3 f0, const in float f90, const in float dotVH ) {
	float fresnel = exp2( ( - 5.55473 * dotVH - 6.98316 ) * dotVH );
	return f0 * ( 1.0 - fresnel ) + ( f90 * fresnel );
}
float F_Schlick( const in float f0, const in float f90, const in float dotVH ) {
	float fresnel = exp2( ( - 5.55473 * dotVH - 6.98316 ) * dotVH );
	return f0 * ( 1.0 - fresnel ) + ( f90 * fresnel );
} // validated`,cube_uv_reflection_fragment:`#ifdef ENVMAP_TYPE_CUBE_UV
	#define cubeUV_minMipLevel 4.0
	#define cubeUV_minTileSize 16.0
	float getFace( vec3 direction ) {
		vec3 absDirection = abs( direction );
		float face = - 1.0;
		if ( absDirection.x > absDirection.z ) {
			if ( absDirection.x > absDirection.y )
				face = direction.x > 0.0 ? 0.0 : 3.0;
			else
				face = direction.y > 0.0 ? 1.0 : 4.0;
		} else {
			if ( absDirection.z > absDirection.y )
				face = direction.z > 0.0 ? 2.0 : 5.0;
			else
				face = direction.y > 0.0 ? 1.0 : 4.0;
		}
		return face;
	}
	vec2 getUV( vec3 direction, float face ) {
		vec2 uv;
		if ( face == 0.0 ) {
			uv = vec2( direction.z, direction.y ) / abs( direction.x );
		} else if ( face == 1.0 ) {
			uv = vec2( - direction.x, - direction.z ) / abs( direction.y );
		} else if ( face == 2.0 ) {
			uv = vec2( - direction.x, direction.y ) / abs( direction.z );
		} else if ( face == 3.0 ) {
			uv = vec2( - direction.z, direction.y ) / abs( direction.x );
		} else if ( face == 4.0 ) {
			uv = vec2( - direction.x, direction.z ) / abs( direction.y );
		} else {
			uv = vec2( direction.x, direction.y ) / abs( direction.z );
		}
		return 0.5 * ( uv + 1.0 );
	}
	vec3 bilinearCubeUV( sampler2D envMap, vec3 direction, float mipInt ) {
		float face = getFace( direction );
		float filterInt = max( cubeUV_minMipLevel - mipInt, 0.0 );
		mipInt = max( mipInt, cubeUV_minMipLevel );
		float faceSize = exp2( mipInt );
		highp vec2 uv = getUV( direction, face ) * ( faceSize - 2.0 ) + 1.0;
		if ( face > 2.0 ) {
			uv.y += faceSize;
			face -= 3.0;
		}
		uv.x += face * faceSize;
		uv.x += filterInt * 3.0 * cubeUV_minTileSize;
		uv.y += 4.0 * ( exp2( CUBEUV_MAX_MIP ) - faceSize );
		uv.x *= CUBEUV_TEXEL_WIDTH;
		uv.y *= CUBEUV_TEXEL_HEIGHT;
		#ifdef texture2DGradEXT
			return texture2DGradEXT( envMap, uv, vec2( 0.0 ), vec2( 0.0 ) ).rgb;
		#else
			return texture2D( envMap, uv ).rgb;
		#endif
	}
	#define cubeUV_r0 1.0
	#define cubeUV_m0 - 2.0
	#define cubeUV_r1 0.8
	#define cubeUV_m1 - 1.0
	#define cubeUV_r4 0.4
	#define cubeUV_m4 2.0
	#define cubeUV_r5 0.305
	#define cubeUV_m5 3.0
	#define cubeUV_r6 0.21
	#define cubeUV_m6 4.0
	float roughnessToMip( float roughness ) {
		float mip = 0.0;
		if ( roughness >= cubeUV_r1 ) {
			mip = ( cubeUV_r0 - roughness ) * ( cubeUV_m1 - cubeUV_m0 ) / ( cubeUV_r0 - cubeUV_r1 ) + cubeUV_m0;
		} else if ( roughness >= cubeUV_r4 ) {
			mip = ( cubeUV_r1 - roughness ) * ( cubeUV_m4 - cubeUV_m1 ) / ( cubeUV_r1 - cubeUV_r4 ) + cubeUV_m1;
		} else if ( roughness >= cubeUV_r5 ) {
			mip = ( cubeUV_r4 - roughness ) * ( cubeUV_m5 - cubeUV_m4 ) / ( cubeUV_r4 - cubeUV_r5 ) + cubeUV_m4;
		} else if ( roughness >= cubeUV_r6 ) {
			mip = ( cubeUV_r5 - roughness ) * ( cubeUV_m6 - cubeUV_m5 ) / ( cubeUV_r5 - cubeUV_r6 ) + cubeUV_m5;
		} else {
			mip = - 2.0 * log2( 1.16 * roughness );		}
		return mip;
	}
	vec4 textureCubeUV( sampler2D envMap, vec3 sampleDir, float roughness ) {
		float mip = clamp( roughnessToMip( roughness ), cubeUV_m0, CUBEUV_MAX_MIP );
		float mipF = fract( mip );
		float mipInt = floor( mip );
		vec3 color0 = bilinearCubeUV( envMap, sampleDir, mipInt );
		if ( mipF == 0.0 ) {
			return vec4( color0, 1.0 );
		} else {
			vec3 color1 = bilinearCubeUV( envMap, sampleDir, mipInt + 1.0 );
			return vec4( mix( color0, color1, mipF ), 1.0 );
		}
	}
#endif`,defaultnormal_vertex:`vec3 transformedNormal = objectNormal;
#ifdef USE_TANGENT
	vec3 transformedTangent = objectTangent;
#endif
#ifdef USE_BATCHING
	mat3 bm = mat3( batchingMatrix );
	transformedNormal /= vec3( dot( bm[ 0 ], bm[ 0 ] ), dot( bm[ 1 ], bm[ 1 ] ), dot( bm[ 2 ], bm[ 2 ] ) );
	transformedNormal = bm * transformedNormal;
	#ifdef USE_TANGENT
		transformedTangent = bm * transformedTangent;
	#endif
#endif
#ifdef USE_INSTANCING
	mat3 im = mat3( instanceMatrix );
	transformedNormal /= vec3( dot( im[ 0 ], im[ 0 ] ), dot( im[ 1 ], im[ 1 ] ), dot( im[ 2 ], im[ 2 ] ) );
	transformedNormal = im * transformedNormal;
	#ifdef USE_TANGENT
		transformedTangent = im * transformedTangent;
	#endif
#endif
transformedNormal = normalMatrix * transformedNormal;
#ifdef FLIP_SIDED
	transformedNormal = - transformedNormal;
#endif
#ifdef USE_TANGENT
	transformedTangent = ( modelViewMatrix * vec4( transformedTangent, 0.0 ) ).xyz;
	#ifdef FLIP_SIDED
		transformedTangent = - transformedTangent;
	#endif
#endif`,displacementmap_pars_vertex:`#ifdef USE_DISPLACEMENTMAP
	uniform sampler2D displacementMap;
	uniform float displacementScale;
	uniform float displacementBias;
#endif`,displacementmap_vertex:`#ifdef USE_DISPLACEMENTMAP
	transformed += normalize( objectNormal ) * ( texture2D( displacementMap, vDisplacementMapUv ).x * displacementScale + displacementBias );
#endif`,emissivemap_fragment:`#ifdef USE_EMISSIVEMAP
	vec4 emissiveColor = texture2D( emissiveMap, vEmissiveMapUv );
	#ifdef DECODE_VIDEO_TEXTURE_EMISSIVE
		emissiveColor = sRGBTransferEOTF( emissiveColor );
	#endif
	totalEmissiveRadiance *= emissiveColor.rgb;
#endif`,emissivemap_pars_fragment:`#ifdef USE_EMISSIVEMAP
	uniform sampler2D emissiveMap;
#endif`,colorspace_fragment:"gl_FragColor = linearToOutputTexel( gl_FragColor );",colorspace_pars_fragment:`vec4 LinearTransferOETF( in vec4 value ) {
	return value;
}
vec4 sRGBTransferEOTF( in vec4 value ) {
	return vec4( mix( pow( value.rgb * 0.9478672986 + vec3( 0.0521327014 ), vec3( 2.4 ) ), value.rgb * 0.0773993808, vec3( lessThanEqual( value.rgb, vec3( 0.04045 ) ) ) ), value.a );
}
vec4 sRGBTransferOETF( in vec4 value ) {
	return vec4( mix( pow( value.rgb, vec3( 0.41666 ) ) * 1.055 - vec3( 0.055 ), value.rgb * 12.92, vec3( lessThanEqual( value.rgb, vec3( 0.0031308 ) ) ) ), value.a );
}`,envmap_fragment:`#ifdef USE_ENVMAP
	#ifdef ENV_WORLDPOS
		vec3 cameraToFrag;
		if ( isOrthographic ) {
			cameraToFrag = normalize( vec3( - viewMatrix[ 0 ][ 2 ], - viewMatrix[ 1 ][ 2 ], - viewMatrix[ 2 ][ 2 ] ) );
		} else {
			cameraToFrag = normalize( vWorldPosition - cameraPosition );
		}
		vec3 worldNormal = inverseTransformDirection( normal, viewMatrix );
		#ifdef ENVMAP_MODE_REFLECTION
			vec3 reflectVec = reflect( cameraToFrag, worldNormal );
		#else
			vec3 reflectVec = refract( cameraToFrag, worldNormal, refractionRatio );
		#endif
	#else
		vec3 reflectVec = vReflect;
	#endif
	#ifdef ENVMAP_TYPE_CUBE
		vec4 envColor = textureCube( envMap, envMapRotation * vec3( flipEnvMap * reflectVec.x, reflectVec.yz ) );
	#else
		vec4 envColor = vec4( 0.0 );
	#endif
	#ifdef ENVMAP_BLENDING_MULTIPLY
		outgoingLight = mix( outgoingLight, outgoingLight * envColor.xyz, specularStrength * reflectivity );
	#elif defined( ENVMAP_BLENDING_MIX )
		outgoingLight = mix( outgoingLight, envColor.xyz, specularStrength * reflectivity );
	#elif defined( ENVMAP_BLENDING_ADD )
		outgoingLight += envColor.xyz * specularStrength * reflectivity;
	#endif
#endif`,envmap_common_pars_fragment:`#ifdef USE_ENVMAP
	uniform float envMapIntensity;
	uniform float flipEnvMap;
	uniform mat3 envMapRotation;
	#ifdef ENVMAP_TYPE_CUBE
		uniform samplerCube envMap;
	#else
		uniform sampler2D envMap;
	#endif
	
#endif`,envmap_pars_fragment:`#ifdef USE_ENVMAP
	uniform float reflectivity;
	#if defined( USE_BUMPMAP ) || defined( USE_NORMALMAP ) || defined( PHONG ) || defined( LAMBERT )
		#define ENV_WORLDPOS
	#endif
	#ifdef ENV_WORLDPOS
		varying vec3 vWorldPosition;
		uniform float refractionRatio;
	#else
		varying vec3 vReflect;
	#endif
#endif`,envmap_pars_vertex:`#ifdef USE_ENVMAP
	#if defined( USE_BUMPMAP ) || defined( USE_NORMALMAP ) || defined( PHONG ) || defined( LAMBERT )
		#define ENV_WORLDPOS
	#endif
	#ifdef ENV_WORLDPOS
		
		varying vec3 vWorldPosition;
	#else
		varying vec3 vReflect;
		uniform float refractionRatio;
	#endif
#endif`,envmap_physical_pars_fragment:`#ifdef USE_ENVMAP
	vec3 getIBLIrradiance( const in vec3 normal ) {
		#ifdef ENVMAP_TYPE_CUBE_UV
			vec3 worldNormal = inverseTransformDirection( normal, viewMatrix );
			vec4 envMapColor = textureCubeUV( envMap, envMapRotation * worldNormal, 1.0 );
			return PI * envMapColor.rgb * envMapIntensity;
		#else
			return vec3( 0.0 );
		#endif
	}
	vec3 getIBLRadiance( const in vec3 viewDir, const in vec3 normal, const in float roughness ) {
		#ifdef ENVMAP_TYPE_CUBE_UV
			vec3 reflectVec = reflect( - viewDir, normal );
			reflectVec = normalize( mix( reflectVec, normal, roughness * roughness) );
			reflectVec = inverseTransformDirection( reflectVec, viewMatrix );
			vec4 envMapColor = textureCubeUV( envMap, envMapRotation * reflectVec, roughness );
			return envMapColor.rgb * envMapIntensity;
		#else
			return vec3( 0.0 );
		#endif
	}
	#ifdef USE_ANISOTROPY
		vec3 getIBLAnisotropyRadiance( const in vec3 viewDir, const in vec3 normal, const in float roughness, const in vec3 bitangent, const in float anisotropy ) {
			#ifdef ENVMAP_TYPE_CUBE_UV
				vec3 bentNormal = cross( bitangent, viewDir );
				bentNormal = normalize( cross( bentNormal, bitangent ) );
				bentNormal = normalize( mix( bentNormal, normal, pow2( pow2( 1.0 - anisotropy * ( 1.0 - roughness ) ) ) ) );
				return getIBLRadiance( viewDir, bentNormal, roughness );
			#else
				return vec3( 0.0 );
			#endif
		}
	#endif
#endif`,envmap_vertex:`#ifdef USE_ENVMAP
	#ifdef ENV_WORLDPOS
		vWorldPosition = worldPosition.xyz;
	#else
		vec3 cameraToVertex;
		if ( isOrthographic ) {
			cameraToVertex = normalize( vec3( - viewMatrix[ 0 ][ 2 ], - viewMatrix[ 1 ][ 2 ], - viewMatrix[ 2 ][ 2 ] ) );
		} else {
			cameraToVertex = normalize( worldPosition.xyz - cameraPosition );
		}
		vec3 worldNormal = inverseTransformDirection( transformedNormal, viewMatrix );
		#ifdef ENVMAP_MODE_REFLECTION
			vReflect = reflect( cameraToVertex, worldNormal );
		#else
			vReflect = refract( cameraToVertex, worldNormal, refractionRatio );
		#endif
	#endif
#endif`,fog_vertex:`#ifdef USE_FOG
	vFogDepth = - mvPosition.z;
#endif`,fog_pars_vertex:`#ifdef USE_FOG
	varying float vFogDepth;
#endif`,fog_fragment:`#ifdef USE_FOG
	#ifdef FOG_EXP2
		float fogFactor = 1.0 - exp( - fogDensity * fogDensity * vFogDepth * vFogDepth );
	#else
		float fogFactor = smoothstep( fogNear, fogFar, vFogDepth );
	#endif
	gl_FragColor.rgb = mix( gl_FragColor.rgb, fogColor, fogFactor );
#endif`,fog_pars_fragment:`#ifdef USE_FOG
	uniform vec3 fogColor;
	varying float vFogDepth;
	#ifdef FOG_EXP2
		uniform float fogDensity;
	#else
		uniform float fogNear;
		uniform float fogFar;
	#endif
#endif`,gradientmap_pars_fragment:`#ifdef USE_GRADIENTMAP
	uniform sampler2D gradientMap;
#endif
vec3 getGradientIrradiance( vec3 normal, vec3 lightDirection ) {
	float dotNL = dot( normal, lightDirection );
	vec2 coord = vec2( dotNL * 0.5 + 0.5, 0.0 );
	#ifdef USE_GRADIENTMAP
		return vec3( texture2D( gradientMap, coord ).r );
	#else
		vec2 fw = fwidth( coord ) * 0.5;
		return mix( vec3( 0.7 ), vec3( 1.0 ), smoothstep( 0.7 - fw.x, 0.7 + fw.x, coord.x ) );
	#endif
}`,lightmap_pars_fragment:`#ifdef USE_LIGHTMAP
	uniform sampler2D lightMap;
	uniform float lightMapIntensity;
#endif`,lights_lambert_fragment:`LambertMaterial material;
material.diffuseColor = diffuseColor.rgb;
material.specularStrength = specularStrength;`,lights_lambert_pars_fragment:`varying vec3 vViewPosition;
struct LambertMaterial {
	vec3 diffuseColor;
	float specularStrength;
};
void RE_Direct_Lambert( const in IncidentLight directLight, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in LambertMaterial material, inout ReflectedLight reflectedLight ) {
	float dotNL = saturate( dot( geometryNormal, directLight.direction ) );
	vec3 irradiance = dotNL * directLight.color;
	reflectedLight.directDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
void RE_IndirectDiffuse_Lambert( const in vec3 irradiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in LambertMaterial material, inout ReflectedLight reflectedLight ) {
	reflectedLight.indirectDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
#define RE_Direct				RE_Direct_Lambert
#define RE_IndirectDiffuse		RE_IndirectDiffuse_Lambert`,lights_pars_begin:`uniform bool receiveShadow;
uniform vec3 ambientLightColor;
#if defined( USE_LIGHT_PROBES )
	uniform vec3 lightProbe[ 9 ];
#endif
vec3 shGetIrradianceAt( in vec3 normal, in vec3 shCoefficients[ 9 ] ) {
	float x = normal.x, y = normal.y, z = normal.z;
	vec3 result = shCoefficients[ 0 ] * 0.886227;
	result += shCoefficients[ 1 ] * 2.0 * 0.511664 * y;
	result += shCoefficients[ 2 ] * 2.0 * 0.511664 * z;
	result += shCoefficients[ 3 ] * 2.0 * 0.511664 * x;
	result += shCoefficients[ 4 ] * 2.0 * 0.429043 * x * y;
	result += shCoefficients[ 5 ] * 2.0 * 0.429043 * y * z;
	result += shCoefficients[ 6 ] * ( 0.743125 * z * z - 0.247708 );
	result += shCoefficients[ 7 ] * 2.0 * 0.429043 * x * z;
	result += shCoefficients[ 8 ] * 0.429043 * ( x * x - y * y );
	return result;
}
vec3 getLightProbeIrradiance( const in vec3 lightProbe[ 9 ], const in vec3 normal ) {
	vec3 worldNormal = inverseTransformDirection( normal, viewMatrix );
	vec3 irradiance = shGetIrradianceAt( worldNormal, lightProbe );
	return irradiance;
}
vec3 getAmbientLightIrradiance( const in vec3 ambientLightColor ) {
	vec3 irradiance = ambientLightColor;
	return irradiance;
}
float getDistanceAttenuation( const in float lightDistance, const in float cutoffDistance, const in float decayExponent ) {
	float distanceFalloff = 1.0 / max( pow( lightDistance, decayExponent ), 0.01 );
	if ( cutoffDistance > 0.0 ) {
		distanceFalloff *= pow2( saturate( 1.0 - pow4( lightDistance / cutoffDistance ) ) );
	}
	return distanceFalloff;
}
float getSpotAttenuation( const in float coneCosine, const in float penumbraCosine, const in float angleCosine ) {
	return smoothstep( coneCosine, penumbraCosine, angleCosine );
}
#if NUM_DIR_LIGHTS > 0
	struct DirectionalLight {
		vec3 direction;
		vec3 color;
	};
	uniform DirectionalLight directionalLights[ NUM_DIR_LIGHTS ];
	void getDirectionalLightInfo( const in DirectionalLight directionalLight, out IncidentLight light ) {
		light.color = directionalLight.color;
		light.direction = directionalLight.direction;
		light.visible = true;
	}
#endif
#if NUM_POINT_LIGHTS > 0
	struct PointLight {
		vec3 position;
		vec3 color;
		float distance;
		float decay;
	};
	uniform PointLight pointLights[ NUM_POINT_LIGHTS ];
	void getPointLightInfo( const in PointLight pointLight, const in vec3 geometryPosition, out IncidentLight light ) {
		vec3 lVector = pointLight.position - geometryPosition;
		light.direction = normalize( lVector );
		float lightDistance = length( lVector );
		light.color = pointLight.color;
		light.color *= getDistanceAttenuation( lightDistance, pointLight.distance, pointLight.decay );
		light.visible = ( light.color != vec3( 0.0 ) );
	}
#endif
#if NUM_SPOT_LIGHTS > 0
	struct SpotLight {
		vec3 position;
		vec3 direction;
		vec3 color;
		float distance;
		float decay;
		float coneCos;
		float penumbraCos;
	};
	uniform SpotLight spotLights[ NUM_SPOT_LIGHTS ];
	void getSpotLightInfo( const in SpotLight spotLight, const in vec3 geometryPosition, out IncidentLight light ) {
		vec3 lVector = spotLight.position - geometryPosition;
		light.direction = normalize( lVector );
		float angleCos = dot( light.direction, spotLight.direction );
		float spotAttenuation = getSpotAttenuation( spotLight.coneCos, spotLight.penumbraCos, angleCos );
		if ( spotAttenuation > 0.0 ) {
			float lightDistance = length( lVector );
			light.color = spotLight.color * spotAttenuation;
			light.color *= getDistanceAttenuation( lightDistance, spotLight.distance, spotLight.decay );
			light.visible = ( light.color != vec3( 0.0 ) );
		} else {
			light.color = vec3( 0.0 );
			light.visible = false;
		}
	}
#endif
#if NUM_RECT_AREA_LIGHTS > 0
	struct RectAreaLight {
		vec3 color;
		vec3 position;
		vec3 halfWidth;
		vec3 halfHeight;
	};
	uniform sampler2D ltc_1;	uniform sampler2D ltc_2;
	uniform RectAreaLight rectAreaLights[ NUM_RECT_AREA_LIGHTS ];
#endif
#if NUM_HEMI_LIGHTS > 0
	struct HemisphereLight {
		vec3 direction;
		vec3 skyColor;
		vec3 groundColor;
	};
	uniform HemisphereLight hemisphereLights[ NUM_HEMI_LIGHTS ];
	vec3 getHemisphereLightIrradiance( const in HemisphereLight hemiLight, const in vec3 normal ) {
		float dotNL = dot( normal, hemiLight.direction );
		float hemiDiffuseWeight = 0.5 * dotNL + 0.5;
		vec3 irradiance = mix( hemiLight.groundColor, hemiLight.skyColor, hemiDiffuseWeight );
		return irradiance;
	}
#endif`,lights_toon_fragment:`ToonMaterial material;
material.diffuseColor = diffuseColor.rgb;`,lights_toon_pars_fragment:`varying vec3 vViewPosition;
struct ToonMaterial {
	vec3 diffuseColor;
};
void RE_Direct_Toon( const in IncidentLight directLight, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in ToonMaterial material, inout ReflectedLight reflectedLight ) {
	vec3 irradiance = getGradientIrradiance( geometryNormal, directLight.direction ) * directLight.color;
	reflectedLight.directDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
void RE_IndirectDiffuse_Toon( const in vec3 irradiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in ToonMaterial material, inout ReflectedLight reflectedLight ) {
	reflectedLight.indirectDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
#define RE_Direct				RE_Direct_Toon
#define RE_IndirectDiffuse		RE_IndirectDiffuse_Toon`,lights_phong_fragment:`BlinnPhongMaterial material;
material.diffuseColor = diffuseColor.rgb;
material.specularColor = specular;
material.specularShininess = shininess;
material.specularStrength = specularStrength;`,lights_phong_pars_fragment:`varying vec3 vViewPosition;
struct BlinnPhongMaterial {
	vec3 diffuseColor;
	vec3 specularColor;
	float specularShininess;
	float specularStrength;
};
void RE_Direct_BlinnPhong( const in IncidentLight directLight, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in BlinnPhongMaterial material, inout ReflectedLight reflectedLight ) {
	float dotNL = saturate( dot( geometryNormal, directLight.direction ) );
	vec3 irradiance = dotNL * directLight.color;
	reflectedLight.directDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
	reflectedLight.directSpecular += irradiance * BRDF_BlinnPhong( directLight.direction, geometryViewDir, geometryNormal, material.specularColor, material.specularShininess ) * material.specularStrength;
}
void RE_IndirectDiffuse_BlinnPhong( const in vec3 irradiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in BlinnPhongMaterial material, inout ReflectedLight reflectedLight ) {
	reflectedLight.indirectDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
#define RE_Direct				RE_Direct_BlinnPhong
#define RE_IndirectDiffuse		RE_IndirectDiffuse_BlinnPhong`,lights_physical_fragment:`PhysicalMaterial material;
material.diffuseColor = diffuseColor.rgb * ( 1.0 - metalnessFactor );
vec3 dxy = max( abs( dFdx( nonPerturbedNormal ) ), abs( dFdy( nonPerturbedNormal ) ) );
float geometryRoughness = max( max( dxy.x, dxy.y ), dxy.z );
material.roughness = max( roughnessFactor, 0.0525 );material.roughness += geometryRoughness;
material.roughness = min( material.roughness, 1.0 );
#ifdef IOR
	material.ior = ior;
	#ifdef USE_SPECULAR
		float specularIntensityFactor = specularIntensity;
		vec3 specularColorFactor = specularColor;
		#ifdef USE_SPECULAR_COLORMAP
			specularColorFactor *= texture2D( specularColorMap, vSpecularColorMapUv ).rgb;
		#endif
		#ifdef USE_SPECULAR_INTENSITYMAP
			specularIntensityFactor *= texture2D( specularIntensityMap, vSpecularIntensityMapUv ).a;
		#endif
		material.specularF90 = mix( specularIntensityFactor, 1.0, metalnessFactor );
	#else
		float specularIntensityFactor = 1.0;
		vec3 specularColorFactor = vec3( 1.0 );
		material.specularF90 = 1.0;
	#endif
	material.specularColor = mix( min( pow2( ( material.ior - 1.0 ) / ( material.ior + 1.0 ) ) * specularColorFactor, vec3( 1.0 ) ) * specularIntensityFactor, diffuseColor.rgb, metalnessFactor );
#else
	material.specularColor = mix( vec3( 0.04 ), diffuseColor.rgb, metalnessFactor );
	material.specularF90 = 1.0;
#endif
#ifdef USE_CLEARCOAT
	material.clearcoat = clearcoat;
	material.clearcoatRoughness = clearcoatRoughness;
	material.clearcoatF0 = vec3( 0.04 );
	material.clearcoatF90 = 1.0;
	#ifdef USE_CLEARCOATMAP
		material.clearcoat *= texture2D( clearcoatMap, vClearcoatMapUv ).x;
	#endif
	#ifdef USE_CLEARCOAT_ROUGHNESSMAP
		material.clearcoatRoughness *= texture2D( clearcoatRoughnessMap, vClearcoatRoughnessMapUv ).y;
	#endif
	material.clearcoat = saturate( material.clearcoat );	material.clearcoatRoughness = max( material.clearcoatRoughness, 0.0525 );
	material.clearcoatRoughness += geometryRoughness;
	material.clearcoatRoughness = min( material.clearcoatRoughness, 1.0 );
#endif
#ifdef USE_DISPERSION
	material.dispersion = dispersion;
#endif
#ifdef USE_IRIDESCENCE
	material.iridescence = iridescence;
	material.iridescenceIOR = iridescenceIOR;
	#ifdef USE_IRIDESCENCEMAP
		material.iridescence *= texture2D( iridescenceMap, vIridescenceMapUv ).r;
	#endif
	#ifdef USE_IRIDESCENCE_THICKNESSMAP
		material.iridescenceThickness = (iridescenceThicknessMaximum - iridescenceThicknessMinimum) * texture2D( iridescenceThicknessMap, vIridescenceThicknessMapUv ).g + iridescenceThicknessMinimum;
	#else
		material.iridescenceThickness = iridescenceThicknessMaximum;
	#endif
#endif
#ifdef USE_SHEEN
	material.sheenColor = sheenColor;
	#ifdef USE_SHEEN_COLORMAP
		material.sheenColor *= texture2D( sheenColorMap, vSheenColorMapUv ).rgb;
	#endif
	material.sheenRoughness = clamp( sheenRoughness, 0.07, 1.0 );
	#ifdef USE_SHEEN_ROUGHNESSMAP
		material.sheenRoughness *= texture2D( sheenRoughnessMap, vSheenRoughnessMapUv ).a;
	#endif
#endif
#ifdef USE_ANISOTROPY
	#ifdef USE_ANISOTROPYMAP
		mat2 anisotropyMat = mat2( anisotropyVector.x, anisotropyVector.y, - anisotropyVector.y, anisotropyVector.x );
		vec3 anisotropyPolar = texture2D( anisotropyMap, vAnisotropyMapUv ).rgb;
		vec2 anisotropyV = anisotropyMat * normalize( 2.0 * anisotropyPolar.rg - vec2( 1.0 ) ) * anisotropyPolar.b;
	#else
		vec2 anisotropyV = anisotropyVector;
	#endif
	material.anisotropy = length( anisotropyV );
	if( material.anisotropy == 0.0 ) {
		anisotropyV = vec2( 1.0, 0.0 );
	} else {
		anisotropyV /= material.anisotropy;
		material.anisotropy = saturate( material.anisotropy );
	}
	material.alphaT = mix( pow2( material.roughness ), 1.0, pow2( material.anisotropy ) );
	material.anisotropyT = tbn[ 0 ] * anisotropyV.x + tbn[ 1 ] * anisotropyV.y;
	material.anisotropyB = tbn[ 1 ] * anisotropyV.x - tbn[ 0 ] * anisotropyV.y;
#endif`,lights_physical_pars_fragment:`struct PhysicalMaterial {
	vec3 diffuseColor;
	float roughness;
	vec3 specularColor;
	float specularF90;
	float dispersion;
	#ifdef USE_CLEARCOAT
		float clearcoat;
		float clearcoatRoughness;
		vec3 clearcoatF0;
		float clearcoatF90;
	#endif
	#ifdef USE_IRIDESCENCE
		float iridescence;
		float iridescenceIOR;
		float iridescenceThickness;
		vec3 iridescenceFresnel;
		vec3 iridescenceF0;
	#endif
	#ifdef USE_SHEEN
		vec3 sheenColor;
		float sheenRoughness;
	#endif
	#ifdef IOR
		float ior;
	#endif
	#ifdef USE_TRANSMISSION
		float transmission;
		float transmissionAlpha;
		float thickness;
		float attenuationDistance;
		vec3 attenuationColor;
	#endif
	#ifdef USE_ANISOTROPY
		float anisotropy;
		float alphaT;
		vec3 anisotropyT;
		vec3 anisotropyB;
	#endif
};
vec3 clearcoatSpecularDirect = vec3( 0.0 );
vec3 clearcoatSpecularIndirect = vec3( 0.0 );
vec3 sheenSpecularDirect = vec3( 0.0 );
vec3 sheenSpecularIndirect = vec3(0.0 );
vec3 Schlick_to_F0( const in vec3 f, const in float f90, const in float dotVH ) {
    float x = clamp( 1.0 - dotVH, 0.0, 1.0 );
    float x2 = x * x;
    float x5 = clamp( x * x2 * x2, 0.0, 0.9999 );
    return ( f - vec3( f90 ) * x5 ) / ( 1.0 - x5 );
}
float V_GGX_SmithCorrelated( const in float alpha, const in float dotNL, const in float dotNV ) {
	float a2 = pow2( alpha );
	float gv = dotNL * sqrt( a2 + ( 1.0 - a2 ) * pow2( dotNV ) );
	float gl = dotNV * sqrt( a2 + ( 1.0 - a2 ) * pow2( dotNL ) );
	return 0.5 / max( gv + gl, EPSILON );
}
float D_GGX( const in float alpha, const in float dotNH ) {
	float a2 = pow2( alpha );
	float denom = pow2( dotNH ) * ( a2 - 1.0 ) + 1.0;
	return RECIPROCAL_PI * a2 / pow2( denom );
}
#ifdef USE_ANISOTROPY
	float V_GGX_SmithCorrelated_Anisotropic( const in float alphaT, const in float alphaB, const in float dotTV, const in float dotBV, const in float dotTL, const in float dotBL, const in float dotNV, const in float dotNL ) {
		float gv = dotNL * length( vec3( alphaT * dotTV, alphaB * dotBV, dotNV ) );
		float gl = dotNV * length( vec3( alphaT * dotTL, alphaB * dotBL, dotNL ) );
		float v = 0.5 / ( gv + gl );
		return saturate(v);
	}
	float D_GGX_Anisotropic( const in float alphaT, const in float alphaB, const in float dotNH, const in float dotTH, const in float dotBH ) {
		float a2 = alphaT * alphaB;
		highp vec3 v = vec3( alphaB * dotTH, alphaT * dotBH, a2 * dotNH );
		highp float v2 = dot( v, v );
		float w2 = a2 / v2;
		return RECIPROCAL_PI * a2 * pow2 ( w2 );
	}
#endif
#ifdef USE_CLEARCOAT
	vec3 BRDF_GGX_Clearcoat( const in vec3 lightDir, const in vec3 viewDir, const in vec3 normal, const in PhysicalMaterial material) {
		vec3 f0 = material.clearcoatF0;
		float f90 = material.clearcoatF90;
		float roughness = material.clearcoatRoughness;
		float alpha = pow2( roughness );
		vec3 halfDir = normalize( lightDir + viewDir );
		float dotNL = saturate( dot( normal, lightDir ) );
		float dotNV = saturate( dot( normal, viewDir ) );
		float dotNH = saturate( dot( normal, halfDir ) );
		float dotVH = saturate( dot( viewDir, halfDir ) );
		vec3 F = F_Schlick( f0, f90, dotVH );
		float V = V_GGX_SmithCorrelated( alpha, dotNL, dotNV );
		float D = D_GGX( alpha, dotNH );
		return F * ( V * D );
	}
#endif
vec3 BRDF_GGX( const in vec3 lightDir, const in vec3 viewDir, const in vec3 normal, const in PhysicalMaterial material ) {
	vec3 f0 = material.specularColor;
	float f90 = material.specularF90;
	float roughness = material.roughness;
	float alpha = pow2( roughness );
	vec3 halfDir = normalize( lightDir + viewDir );
	float dotNL = saturate( dot( normal, lightDir ) );
	float dotNV = saturate( dot( normal, viewDir ) );
	float dotNH = saturate( dot( normal, halfDir ) );
	float dotVH = saturate( dot( viewDir, halfDir ) );
	vec3 F = F_Schlick( f0, f90, dotVH );
	#ifdef USE_IRIDESCENCE
		F = mix( F, material.iridescenceFresnel, material.iridescence );
	#endif
	#ifdef USE_ANISOTROPY
		float dotTL = dot( material.anisotropyT, lightDir );
		float dotTV = dot( material.anisotropyT, viewDir );
		float dotTH = dot( material.anisotropyT, halfDir );
		float dotBL = dot( material.anisotropyB, lightDir );
		float dotBV = dot( material.anisotropyB, viewDir );
		float dotBH = dot( material.anisotropyB, halfDir );
		float V = V_GGX_SmithCorrelated_Anisotropic( material.alphaT, alpha, dotTV, dotBV, dotTL, dotBL, dotNV, dotNL );
		float D = D_GGX_Anisotropic( material.alphaT, alpha, dotNH, dotTH, dotBH );
	#else
		float V = V_GGX_SmithCorrelated( alpha, dotNL, dotNV );
		float D = D_GGX( alpha, dotNH );
	#endif
	return F * ( V * D );
}
vec2 LTC_Uv( const in vec3 N, const in vec3 V, const in float roughness ) {
	const float LUT_SIZE = 64.0;
	const float LUT_SCALE = ( LUT_SIZE - 1.0 ) / LUT_SIZE;
	const float LUT_BIAS = 0.5 / LUT_SIZE;
	float dotNV = saturate( dot( N, V ) );
	vec2 uv = vec2( roughness, sqrt( 1.0 - dotNV ) );
	uv = uv * LUT_SCALE + LUT_BIAS;
	return uv;
}
float LTC_ClippedSphereFormFactor( const in vec3 f ) {
	float l = length( f );
	return max( ( l * l + f.z ) / ( l + 1.0 ), 0.0 );
}
vec3 LTC_EdgeVectorFormFactor( const in vec3 v1, const in vec3 v2 ) {
	float x = dot( v1, v2 );
	float y = abs( x );
	float a = 0.8543985 + ( 0.4965155 + 0.0145206 * y ) * y;
	float b = 3.4175940 + ( 4.1616724 + y ) * y;
	float v = a / b;
	float theta_sintheta = ( x > 0.0 ) ? v : 0.5 * inversesqrt( max( 1.0 - x * x, 1e-7 ) ) - v;
	return cross( v1, v2 ) * theta_sintheta;
}
vec3 LTC_Evaluate( const in vec3 N, const in vec3 V, const in vec3 P, const in mat3 mInv, const in vec3 rectCoords[ 4 ] ) {
	vec3 v1 = rectCoords[ 1 ] - rectCoords[ 0 ];
	vec3 v2 = rectCoords[ 3 ] - rectCoords[ 0 ];
	vec3 lightNormal = cross( v1, v2 );
	if( dot( lightNormal, P - rectCoords[ 0 ] ) < 0.0 ) return vec3( 0.0 );
	vec3 T1, T2;
	T1 = normalize( V - N * dot( V, N ) );
	T2 = - cross( N, T1 );
	mat3 mat = mInv * transposeMat3( mat3( T1, T2, N ) );
	vec3 coords[ 4 ];
	coords[ 0 ] = mat * ( rectCoords[ 0 ] - P );
	coords[ 1 ] = mat * ( rectCoords[ 1 ] - P );
	coords[ 2 ] = mat * ( rectCoords[ 2 ] - P );
	coords[ 3 ] = mat * ( rectCoords[ 3 ] - P );
	coords[ 0 ] = normalize( coords[ 0 ] );
	coords[ 1 ] = normalize( coords[ 1 ] );
	coords[ 2 ] = normalize( coords[ 2 ] );
	coords[ 3 ] = normalize( coords[ 3 ] );
	vec3 vectorFormFactor = vec3( 0.0 );
	vectorFormFactor += LTC_EdgeVectorFormFactor( coords[ 0 ], coords[ 1 ] );
	vectorFormFactor += LTC_EdgeVectorFormFactor( coords[ 1 ], coords[ 2 ] );
	vectorFormFactor += LTC_EdgeVectorFormFactor( coords[ 2 ], coords[ 3 ] );
	vectorFormFactor += LTC_EdgeVectorFormFactor( coords[ 3 ], coords[ 0 ] );
	float result = LTC_ClippedSphereFormFactor( vectorFormFactor );
	return vec3( result );
}
#if defined( USE_SHEEN )
float D_Charlie( float roughness, float dotNH ) {
	float alpha = pow2( roughness );
	float invAlpha = 1.0 / alpha;
	float cos2h = dotNH * dotNH;
	float sin2h = max( 1.0 - cos2h, 0.0078125 );
	return ( 2.0 + invAlpha ) * pow( sin2h, invAlpha * 0.5 ) / ( 2.0 * PI );
}
float V_Neubelt( float dotNV, float dotNL ) {
	return saturate( 1.0 / ( 4.0 * ( dotNL + dotNV - dotNL * dotNV ) ) );
}
vec3 BRDF_Sheen( const in vec3 lightDir, const in vec3 viewDir, const in vec3 normal, vec3 sheenColor, const in float sheenRoughness ) {
	vec3 halfDir = normalize( lightDir + viewDir );
	float dotNL = saturate( dot( normal, lightDir ) );
	float dotNV = saturate( dot( normal, viewDir ) );
	float dotNH = saturate( dot( normal, halfDir ) );
	float D = D_Charlie( sheenRoughness, dotNH );
	float V = V_Neubelt( dotNV, dotNL );
	return sheenColor * ( D * V );
}
#endif
float IBLSheenBRDF( const in vec3 normal, const in vec3 viewDir, const in float roughness ) {
	float dotNV = saturate( dot( normal, viewDir ) );
	float r2 = roughness * roughness;
	float a = roughness < 0.25 ? -339.2 * r2 + 161.4 * roughness - 25.9 : -8.48 * r2 + 14.3 * roughness - 9.95;
	float b = roughness < 0.25 ? 44.0 * r2 - 23.7 * roughness + 3.26 : 1.97 * r2 - 3.27 * roughness + 0.72;
	float DG = exp( a * dotNV + b ) + ( roughness < 0.25 ? 0.0 : 0.1 * ( roughness - 0.25 ) );
	return saturate( DG * RECIPROCAL_PI );
}
vec2 DFGApprox( const in vec3 normal, const in vec3 viewDir, const in float roughness ) {
	float dotNV = saturate( dot( normal, viewDir ) );
	const vec4 c0 = vec4( - 1, - 0.0275, - 0.572, 0.022 );
	const vec4 c1 = vec4( 1, 0.0425, 1.04, - 0.04 );
	vec4 r = roughness * c0 + c1;
	float a004 = min( r.x * r.x, exp2( - 9.28 * dotNV ) ) * r.x + r.y;
	vec2 fab = vec2( - 1.04, 1.04 ) * a004 + r.zw;
	return fab;
}
vec3 EnvironmentBRDF( const in vec3 normal, const in vec3 viewDir, const in vec3 specularColor, const in float specularF90, const in float roughness ) {
	vec2 fab = DFGApprox( normal, viewDir, roughness );
	return specularColor * fab.x + specularF90 * fab.y;
}
#ifdef USE_IRIDESCENCE
void computeMultiscatteringIridescence( const in vec3 normal, const in vec3 viewDir, const in vec3 specularColor, const in float specularF90, const in float iridescence, const in vec3 iridescenceF0, const in float roughness, inout vec3 singleScatter, inout vec3 multiScatter ) {
#else
void computeMultiscattering( const in vec3 normal, const in vec3 viewDir, const in vec3 specularColor, const in float specularF90, const in float roughness, inout vec3 singleScatter, inout vec3 multiScatter ) {
#endif
	vec2 fab = DFGApprox( normal, viewDir, roughness );
	#ifdef USE_IRIDESCENCE
		vec3 Fr = mix( specularColor, iridescenceF0, iridescence );
	#else
		vec3 Fr = specularColor;
	#endif
	vec3 FssEss = Fr * fab.x + specularF90 * fab.y;
	float Ess = fab.x + fab.y;
	float Ems = 1.0 - Ess;
	vec3 Favg = Fr + ( 1.0 - Fr ) * 0.047619;	vec3 Fms = FssEss * Favg / ( 1.0 - Ems * Favg );
	singleScatter += FssEss;
	multiScatter += Fms * Ems;
}
#if NUM_RECT_AREA_LIGHTS > 0
	void RE_Direct_RectArea_Physical( const in RectAreaLight rectAreaLight, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in PhysicalMaterial material, inout ReflectedLight reflectedLight ) {
		vec3 normal = geometryNormal;
		vec3 viewDir = geometryViewDir;
		vec3 position = geometryPosition;
		vec3 lightPos = rectAreaLight.position;
		vec3 halfWidth = rectAreaLight.halfWidth;
		vec3 halfHeight = rectAreaLight.halfHeight;
		vec3 lightColor = rectAreaLight.color;
		float roughness = material.roughness;
		vec3 rectCoords[ 4 ];
		rectCoords[ 0 ] = lightPos + halfWidth - halfHeight;		rectCoords[ 1 ] = lightPos - halfWidth - halfHeight;
		rectCoords[ 2 ] = lightPos - halfWidth + halfHeight;
		rectCoords[ 3 ] = lightPos + halfWidth + halfHeight;
		vec2 uv = LTC_Uv( normal, viewDir, roughness );
		vec4 t1 = texture2D( ltc_1, uv );
		vec4 t2 = texture2D( ltc_2, uv );
		mat3 mInv = mat3(
			vec3( t1.x, 0, t1.y ),
			vec3(    0, 1,    0 ),
			vec3( t1.z, 0, t1.w )
		);
		vec3 fresnel = ( material.specularColor * t2.x + ( vec3( 1.0 ) - material.specularColor ) * t2.y );
		reflectedLight.directSpecular += lightColor * fresnel * LTC_Evaluate( normal, viewDir, position, mInv, rectCoords );
		reflectedLight.directDiffuse += lightColor * material.diffuseColor * LTC_Evaluate( normal, viewDir, position, mat3( 1.0 ), rectCoords );
	}
#endif
void RE_Direct_Physical( const in IncidentLight directLight, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in PhysicalMaterial material, inout ReflectedLight reflectedLight ) {
	float dotNL = saturate( dot( geometryNormal, directLight.direction ) );
	vec3 irradiance = dotNL * directLight.color;
	#ifdef USE_CLEARCOAT
		float dotNLcc = saturate( dot( geometryClearcoatNormal, directLight.direction ) );
		vec3 ccIrradiance = dotNLcc * directLight.color;
		clearcoatSpecularDirect += ccIrradiance * BRDF_GGX_Clearcoat( directLight.direction, geometryViewDir, geometryClearcoatNormal, material );
	#endif
	#ifdef USE_SHEEN
		sheenSpecularDirect += irradiance * BRDF_Sheen( directLight.direction, geometryViewDir, geometryNormal, material.sheenColor, material.sheenRoughness );
	#endif
	reflectedLight.directSpecular += irradiance * BRDF_GGX( directLight.direction, geometryViewDir, geometryNormal, material );
	reflectedLight.directDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
void RE_IndirectDiffuse_Physical( const in vec3 irradiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in PhysicalMaterial material, inout ReflectedLight reflectedLight ) {
	reflectedLight.indirectDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
void RE_IndirectSpecular_Physical( const in vec3 radiance, const in vec3 irradiance, const in vec3 clearcoatRadiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in PhysicalMaterial material, inout ReflectedLight reflectedLight) {
	#ifdef USE_CLEARCOAT
		clearcoatSpecularIndirect += clearcoatRadiance * EnvironmentBRDF( geometryClearcoatNormal, geometryViewDir, material.clearcoatF0, material.clearcoatF90, material.clearcoatRoughness );
	#endif
	#ifdef USE_SHEEN
		sheenSpecularIndirect += irradiance * material.sheenColor * IBLSheenBRDF( geometryNormal, geometryViewDir, material.sheenRoughness );
	#endif
	vec3 singleScattering = vec3( 0.0 );
	vec3 multiScattering = vec3( 0.0 );
	vec3 cosineWeightedIrradiance = irradiance * RECIPROCAL_PI;
	#ifdef USE_IRIDESCENCE
		computeMultiscatteringIridescence( geometryNormal, geometryViewDir, material.specularColor, material.specularF90, material.iridescence, material.iridescenceFresnel, material.roughness, singleScattering, multiScattering );
	#else
		computeMultiscattering( geometryNormal, geometryViewDir, material.specularColor, material.specularF90, material.roughness, singleScattering, multiScattering );
	#endif
	vec3 totalScattering = singleScattering + multiScattering;
	vec3 diffuse = material.diffuseColor * ( 1.0 - max( max( totalScattering.r, totalScattering.g ), totalScattering.b ) );
	reflectedLight.indirectSpecular += radiance * singleScattering;
	reflectedLight.indirectSpecular += multiScattering * cosineWeightedIrradiance;
	reflectedLight.indirectDiffuse += diffuse * cosineWeightedIrradiance;
}
#define RE_Direct				RE_Direct_Physical
#define RE_Direct_RectArea		RE_Direct_RectArea_Physical
#define RE_IndirectDiffuse		RE_IndirectDiffuse_Physical
#define RE_IndirectSpecular		RE_IndirectSpecular_Physical
float computeSpecularOcclusion( const in float dotNV, const in float ambientOcclusion, const in float roughness ) {
	return saturate( pow( dotNV + ambientOcclusion, exp2( - 16.0 * roughness - 1.0 ) ) - 1.0 + ambientOcclusion );
}`,lights_fragment_begin:`
vec3 geometryPosition = - vViewPosition;
vec3 geometryNormal = normal;
vec3 geometryViewDir = ( isOrthographic ) ? vec3( 0, 0, 1 ) : normalize( vViewPosition );
vec3 geometryClearcoatNormal = vec3( 0.0 );
#ifdef USE_CLEARCOAT
	geometryClearcoatNormal = clearcoatNormal;
#endif
#ifdef USE_IRIDESCENCE
	float dotNVi = saturate( dot( normal, geometryViewDir ) );
	if ( material.iridescenceThickness == 0.0 ) {
		material.iridescence = 0.0;
	} else {
		material.iridescence = saturate( material.iridescence );
	}
	if ( material.iridescence > 0.0 ) {
		material.iridescenceFresnel = evalIridescence( 1.0, material.iridescenceIOR, dotNVi, material.iridescenceThickness, material.specularColor );
		material.iridescenceF0 = Schlick_to_F0( material.iridescenceFresnel, 1.0, dotNVi );
	}
#endif
IncidentLight directLight;
#if ( NUM_POINT_LIGHTS > 0 ) && defined( RE_Direct )
	PointLight pointLight;
	#if defined( USE_SHADOWMAP ) && NUM_POINT_LIGHT_SHADOWS > 0
	PointLightShadow pointLightShadow;
	#endif
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_POINT_LIGHTS; i ++ ) {
		pointLight = pointLights[ i ];
		getPointLightInfo( pointLight, geometryPosition, directLight );
		#if defined( USE_SHADOWMAP ) && ( UNROLLED_LOOP_INDEX < NUM_POINT_LIGHT_SHADOWS )
		pointLightShadow = pointLightShadows[ i ];
		directLight.color *= ( directLight.visible && receiveShadow ) ? getPointShadow( pointShadowMap[ i ], pointLightShadow.shadowMapSize, pointLightShadow.shadowIntensity, pointLightShadow.shadowBias, pointLightShadow.shadowRadius, vPointShadowCoord[ i ], pointLightShadow.shadowCameraNear, pointLightShadow.shadowCameraFar ) : 1.0;
		#endif
		RE_Direct( directLight, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
	}
	#pragma unroll_loop_end
#endif
#if ( NUM_SPOT_LIGHTS > 0 ) && defined( RE_Direct )
	SpotLight spotLight;
	vec4 spotColor;
	vec3 spotLightCoord;
	bool inSpotLightMap;
	#if defined( USE_SHADOWMAP ) && NUM_SPOT_LIGHT_SHADOWS > 0
	SpotLightShadow spotLightShadow;
	#endif
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_SPOT_LIGHTS; i ++ ) {
		spotLight = spotLights[ i ];
		getSpotLightInfo( spotLight, geometryPosition, directLight );
		#if ( UNROLLED_LOOP_INDEX < NUM_SPOT_LIGHT_SHADOWS_WITH_MAPS )
		#define SPOT_LIGHT_MAP_INDEX UNROLLED_LOOP_INDEX
		#elif ( UNROLLED_LOOP_INDEX < NUM_SPOT_LIGHT_SHADOWS )
		#define SPOT_LIGHT_MAP_INDEX NUM_SPOT_LIGHT_MAPS
		#else
		#define SPOT_LIGHT_MAP_INDEX ( UNROLLED_LOOP_INDEX - NUM_SPOT_LIGHT_SHADOWS + NUM_SPOT_LIGHT_SHADOWS_WITH_MAPS )
		#endif
		#if ( SPOT_LIGHT_MAP_INDEX < NUM_SPOT_LIGHT_MAPS )
			spotLightCoord = vSpotLightCoord[ i ].xyz / vSpotLightCoord[ i ].w;
			inSpotLightMap = all( lessThan( abs( spotLightCoord * 2. - 1. ), vec3( 1.0 ) ) );
			spotColor = texture2D( spotLightMap[ SPOT_LIGHT_MAP_INDEX ], spotLightCoord.xy );
			directLight.color = inSpotLightMap ? directLight.color * spotColor.rgb : directLight.color;
		#endif
		#undef SPOT_LIGHT_MAP_INDEX
		#if defined( USE_SHADOWMAP ) && ( UNROLLED_LOOP_INDEX < NUM_SPOT_LIGHT_SHADOWS )
		spotLightShadow = spotLightShadows[ i ];
		directLight.color *= ( directLight.visible && receiveShadow ) ? getShadow( spotShadowMap[ i ], spotLightShadow.shadowMapSize, spotLightShadow.shadowIntensity, spotLightShadow.shadowBias, spotLightShadow.shadowRadius, vSpotLightCoord[ i ] ) : 1.0;
		#endif
		RE_Direct( directLight, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
	}
	#pragma unroll_loop_end
#endif
#if ( NUM_DIR_LIGHTS > 0 ) && defined( RE_Direct )
	DirectionalLight directionalLight;
	#if defined( USE_SHADOWMAP ) && NUM_DIR_LIGHT_SHADOWS > 0
	DirectionalLightShadow directionalLightShadow;
	#endif
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_DIR_LIGHTS; i ++ ) {
		directionalLight = directionalLights[ i ];
		getDirectionalLightInfo( directionalLight, directLight );
		#if defined( USE_SHADOWMAP ) && ( UNROLLED_LOOP_INDEX < NUM_DIR_LIGHT_SHADOWS )
		directionalLightShadow = directionalLightShadows[ i ];
		directLight.color *= ( directLight.visible && receiveShadow ) ? getShadow( directionalShadowMap[ i ], directionalLightShadow.shadowMapSize, directionalLightShadow.shadowIntensity, directionalLightShadow.shadowBias, directionalLightShadow.shadowRadius, vDirectionalShadowCoord[ i ] ) : 1.0;
		#endif
		RE_Direct( directLight, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
	}
	#pragma unroll_loop_end
#endif
#if ( NUM_RECT_AREA_LIGHTS > 0 ) && defined( RE_Direct_RectArea )
	RectAreaLight rectAreaLight;
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_RECT_AREA_LIGHTS; i ++ ) {
		rectAreaLight = rectAreaLights[ i ];
		RE_Direct_RectArea( rectAreaLight, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
	}
	#pragma unroll_loop_end
#endif
#if defined( RE_IndirectDiffuse )
	vec3 iblIrradiance = vec3( 0.0 );
	vec3 irradiance = getAmbientLightIrradiance( ambientLightColor );
	#if defined( USE_LIGHT_PROBES )
		irradiance += getLightProbeIrradiance( lightProbe, geometryNormal );
	#endif
	#if ( NUM_HEMI_LIGHTS > 0 )
		#pragma unroll_loop_start
		for ( int i = 0; i < NUM_HEMI_LIGHTS; i ++ ) {
			irradiance += getHemisphereLightIrradiance( hemisphereLights[ i ], geometryNormal );
		}
		#pragma unroll_loop_end
	#endif
#endif
#if defined( RE_IndirectSpecular )
	vec3 radiance = vec3( 0.0 );
	vec3 clearcoatRadiance = vec3( 0.0 );
#endif`,lights_fragment_maps:`#if defined( RE_IndirectDiffuse )
	#ifdef USE_LIGHTMAP
		vec4 lightMapTexel = texture2D( lightMap, vLightMapUv );
		vec3 lightMapIrradiance = lightMapTexel.rgb * lightMapIntensity;
		irradiance += lightMapIrradiance;
	#endif
	#if defined( USE_ENVMAP ) && defined( STANDARD ) && defined( ENVMAP_TYPE_CUBE_UV )
		iblIrradiance += getIBLIrradiance( geometryNormal );
	#endif
#endif
#if defined( USE_ENVMAP ) && defined( RE_IndirectSpecular )
	#ifdef USE_ANISOTROPY
		radiance += getIBLAnisotropyRadiance( geometryViewDir, geometryNormal, material.roughness, material.anisotropyB, material.anisotropy );
	#else
		radiance += getIBLRadiance( geometryViewDir, geometryNormal, material.roughness );
	#endif
	#ifdef USE_CLEARCOAT
		clearcoatRadiance += getIBLRadiance( geometryViewDir, geometryClearcoatNormal, material.clearcoatRoughness );
	#endif
#endif`,lights_fragment_end:`#if defined( RE_IndirectDiffuse )
	RE_IndirectDiffuse( irradiance, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
#endif
#if defined( RE_IndirectSpecular )
	RE_IndirectSpecular( radiance, iblIrradiance, clearcoatRadiance, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
#endif`,logdepthbuf_fragment:`#if defined( USE_LOGDEPTHBUF )
	gl_FragDepth = vIsPerspective == 0.0 ? gl_FragCoord.z : log2( vFragDepth ) * logDepthBufFC * 0.5;
#endif`,logdepthbuf_pars_fragment:`#if defined( USE_LOGDEPTHBUF )
	uniform float logDepthBufFC;
	varying float vFragDepth;
	varying float vIsPerspective;
#endif`,logdepthbuf_pars_vertex:`#ifdef USE_LOGDEPTHBUF
	varying float vFragDepth;
	varying float vIsPerspective;
#endif`,logdepthbuf_vertex:`#ifdef USE_LOGDEPTHBUF
	vFragDepth = 1.0 + gl_Position.w;
	vIsPerspective = float( isPerspectiveMatrix( projectionMatrix ) );
#endif`,map_fragment:`#ifdef USE_MAP
	vec4 sampledDiffuseColor = texture2D( map, vMapUv );
	#ifdef DECODE_VIDEO_TEXTURE
		sampledDiffuseColor = sRGBTransferEOTF( sampledDiffuseColor );
	#endif
	diffuseColor *= sampledDiffuseColor;
#endif`,map_pars_fragment:`#ifdef USE_MAP
	uniform sampler2D map;
#endif`,map_particle_fragment:`#if defined( USE_MAP ) || defined( USE_ALPHAMAP )
	#if defined( USE_POINTS_UV )
		vec2 uv = vUv;
	#else
		vec2 uv = ( uvTransform * vec3( gl_PointCoord.x, 1.0 - gl_PointCoord.y, 1 ) ).xy;
	#endif
#endif
#ifdef USE_MAP
	diffuseColor *= texture2D( map, uv );
#endif
#ifdef USE_ALPHAMAP
	diffuseColor.a *= texture2D( alphaMap, uv ).g;
#endif`,map_particle_pars_fragment:`#if defined( USE_POINTS_UV )
	varying vec2 vUv;
#else
	#if defined( USE_MAP ) || defined( USE_ALPHAMAP )
		uniform mat3 uvTransform;
	#endif
#endif
#ifdef USE_MAP
	uniform sampler2D map;
#endif
#ifdef USE_ALPHAMAP
	uniform sampler2D alphaMap;
#endif`,metalnessmap_fragment:`float metalnessFactor = metalness;
#ifdef USE_METALNESSMAP
	vec4 texelMetalness = texture2D( metalnessMap, vMetalnessMapUv );
	metalnessFactor *= texelMetalness.b;
#endif`,metalnessmap_pars_fragment:`#ifdef USE_METALNESSMAP
	uniform sampler2D metalnessMap;
#endif`,morphinstance_vertex:`#ifdef USE_INSTANCING_MORPH
	float morphTargetInfluences[ MORPHTARGETS_COUNT ];
	float morphTargetBaseInfluence = texelFetch( morphTexture, ivec2( 0, gl_InstanceID ), 0 ).r;
	for ( int i = 0; i < MORPHTARGETS_COUNT; i ++ ) {
		morphTargetInfluences[i] =  texelFetch( morphTexture, ivec2( i + 1, gl_InstanceID ), 0 ).r;
	}
#endif`,morphcolor_vertex:`#if defined( USE_MORPHCOLORS )
	vColor *= morphTargetBaseInfluence;
	for ( int i = 0; i < MORPHTARGETS_COUNT; i ++ ) {
		#if defined( USE_COLOR_ALPHA )
			if ( morphTargetInfluences[ i ] != 0.0 ) vColor += getMorph( gl_VertexID, i, 2 ) * morphTargetInfluences[ i ];
		#elif defined( USE_COLOR )
			if ( morphTargetInfluences[ i ] != 0.0 ) vColor += getMorph( gl_VertexID, i, 2 ).rgb * morphTargetInfluences[ i ];
		#endif
	}
#endif`,morphnormal_vertex:`#ifdef USE_MORPHNORMALS
	objectNormal *= morphTargetBaseInfluence;
	for ( int i = 0; i < MORPHTARGETS_COUNT; i ++ ) {
		if ( morphTargetInfluences[ i ] != 0.0 ) objectNormal += getMorph( gl_VertexID, i, 1 ).xyz * morphTargetInfluences[ i ];
	}
#endif`,morphtarget_pars_vertex:`#ifdef USE_MORPHTARGETS
	#ifndef USE_INSTANCING_MORPH
		uniform float morphTargetBaseInfluence;
		uniform float morphTargetInfluences[ MORPHTARGETS_COUNT ];
	#endif
	uniform sampler2DArray morphTargetsTexture;
	uniform ivec2 morphTargetsTextureSize;
	vec4 getMorph( const in int vertexIndex, const in int morphTargetIndex, const in int offset ) {
		int texelIndex = vertexIndex * MORPHTARGETS_TEXTURE_STRIDE + offset;
		int y = texelIndex / morphTargetsTextureSize.x;
		int x = texelIndex - y * morphTargetsTextureSize.x;
		ivec3 morphUV = ivec3( x, y, morphTargetIndex );
		return texelFetch( morphTargetsTexture, morphUV, 0 );
	}
#endif`,morphtarget_vertex:`#ifdef USE_MORPHTARGETS
	transformed *= morphTargetBaseInfluence;
	for ( int i = 0; i < MORPHTARGETS_COUNT; i ++ ) {
		if ( morphTargetInfluences[ i ] != 0.0 ) transformed += getMorph( gl_VertexID, i, 0 ).xyz * morphTargetInfluences[ i ];
	}
#endif`,normal_fragment_begin:`float faceDirection = gl_FrontFacing ? 1.0 : - 1.0;
#ifdef FLAT_SHADED
	vec3 fdx = dFdx( vViewPosition );
	vec3 fdy = dFdy( vViewPosition );
	vec3 normal = normalize( cross( fdx, fdy ) );
#else
	vec3 normal = normalize( vNormal );
	#ifdef DOUBLE_SIDED
		normal *= faceDirection;
	#endif
#endif
#if defined( USE_NORMALMAP_TANGENTSPACE ) || defined( USE_CLEARCOAT_NORMALMAP ) || defined( USE_ANISOTROPY )
	#ifdef USE_TANGENT
		mat3 tbn = mat3( normalize( vTangent ), normalize( vBitangent ), normal );
	#else
		mat3 tbn = getTangentFrame( - vViewPosition, normal,
		#if defined( USE_NORMALMAP )
			vNormalMapUv
		#elif defined( USE_CLEARCOAT_NORMALMAP )
			vClearcoatNormalMapUv
		#else
			vUv
		#endif
		);
	#endif
	#if defined( DOUBLE_SIDED ) && ! defined( FLAT_SHADED )
		tbn[0] *= faceDirection;
		tbn[1] *= faceDirection;
	#endif
#endif
#ifdef USE_CLEARCOAT_NORMALMAP
	#ifdef USE_TANGENT
		mat3 tbn2 = mat3( normalize( vTangent ), normalize( vBitangent ), normal );
	#else
		mat3 tbn2 = getTangentFrame( - vViewPosition, normal, vClearcoatNormalMapUv );
	#endif
	#if defined( DOUBLE_SIDED ) && ! defined( FLAT_SHADED )
		tbn2[0] *= faceDirection;
		tbn2[1] *= faceDirection;
	#endif
#endif
vec3 nonPerturbedNormal = normal;`,normal_fragment_maps:`#ifdef USE_NORMALMAP_OBJECTSPACE
	normal = texture2D( normalMap, vNormalMapUv ).xyz * 2.0 - 1.0;
	#ifdef FLIP_SIDED
		normal = - normal;
	#endif
	#ifdef DOUBLE_SIDED
		normal = normal * faceDirection;
	#endif
	normal = normalize( normalMatrix * normal );
#elif defined( USE_NORMALMAP_TANGENTSPACE )
	vec3 mapN = texture2D( normalMap, vNormalMapUv ).xyz * 2.0 - 1.0;
	mapN.xy *= normalScale;
	normal = normalize( tbn * mapN );
#elif defined( USE_BUMPMAP )
	normal = perturbNormalArb( - vViewPosition, normal, dHdxy_fwd(), faceDirection );
#endif`,normal_pars_fragment:`#ifndef FLAT_SHADED
	varying vec3 vNormal;
	#ifdef USE_TANGENT
		varying vec3 vTangent;
		varying vec3 vBitangent;
	#endif
#endif`,normal_pars_vertex:`#ifndef FLAT_SHADED
	varying vec3 vNormal;
	#ifdef USE_TANGENT
		varying vec3 vTangent;
		varying vec3 vBitangent;
	#endif
#endif`,normal_vertex:`#ifndef FLAT_SHADED
	vNormal = normalize( transformedNormal );
	#ifdef USE_TANGENT
		vTangent = normalize( transformedTangent );
		vBitangent = normalize( cross( vNormal, vTangent ) * tangent.w );
	#endif
#endif`,normalmap_pars_fragment:`#ifdef USE_NORMALMAP
	uniform sampler2D normalMap;
	uniform vec2 normalScale;
#endif
#ifdef USE_NORMALMAP_OBJECTSPACE
	uniform mat3 normalMatrix;
#endif
#if ! defined ( USE_TANGENT ) && ( defined ( USE_NORMALMAP_TANGENTSPACE ) || defined ( USE_CLEARCOAT_NORMALMAP ) || defined( USE_ANISOTROPY ) )
	mat3 getTangentFrame( vec3 eye_pos, vec3 surf_norm, vec2 uv ) {
		vec3 q0 = dFdx( eye_pos.xyz );
		vec3 q1 = dFdy( eye_pos.xyz );
		vec2 st0 = dFdx( uv.st );
		vec2 st1 = dFdy( uv.st );
		vec3 N = surf_norm;
		vec3 q1perp = cross( q1, N );
		vec3 q0perp = cross( N, q0 );
		vec3 T = q1perp * st0.x + q0perp * st1.x;
		vec3 B = q1perp * st0.y + q0perp * st1.y;
		float det = max( dot( T, T ), dot( B, B ) );
		float scale = ( det == 0.0 ) ? 0.0 : inversesqrt( det );
		return mat3( T * scale, B * scale, N );
	}
#endif`,clearcoat_normal_fragment_begin:`#ifdef USE_CLEARCOAT
	vec3 clearcoatNormal = nonPerturbedNormal;
#endif`,clearcoat_normal_fragment_maps:`#ifdef USE_CLEARCOAT_NORMALMAP
	vec3 clearcoatMapN = texture2D( clearcoatNormalMap, vClearcoatNormalMapUv ).xyz * 2.0 - 1.0;
	clearcoatMapN.xy *= clearcoatNormalScale;
	clearcoatNormal = normalize( tbn2 * clearcoatMapN );
#endif`,clearcoat_pars_fragment:`#ifdef USE_CLEARCOATMAP
	uniform sampler2D clearcoatMap;
#endif
#ifdef USE_CLEARCOAT_NORMALMAP
	uniform sampler2D clearcoatNormalMap;
	uniform vec2 clearcoatNormalScale;
#endif
#ifdef USE_CLEARCOAT_ROUGHNESSMAP
	uniform sampler2D clearcoatRoughnessMap;
#endif`,iridescence_pars_fragment:`#ifdef USE_IRIDESCENCEMAP
	uniform sampler2D iridescenceMap;
#endif
#ifdef USE_IRIDESCENCE_THICKNESSMAP
	uniform sampler2D iridescenceThicknessMap;
#endif`,opaque_fragment:`#ifdef OPAQUE
diffuseColor.a = 1.0;
#endif
#ifdef USE_TRANSMISSION
diffuseColor.a *= material.transmissionAlpha;
#endif
gl_FragColor = vec4( outgoingLight, diffuseColor.a );`,packing:`vec3 packNormalToRGB( const in vec3 normal ) {
	return normalize( normal ) * 0.5 + 0.5;
}
vec3 unpackRGBToNormal( const in vec3 rgb ) {
	return 2.0 * rgb.xyz - 1.0;
}
const float PackUpscale = 256. / 255.;const float UnpackDownscale = 255. / 256.;const float ShiftRight8 = 1. / 256.;
const float Inv255 = 1. / 255.;
const vec4 PackFactors = vec4( 1.0, 256.0, 256.0 * 256.0, 256.0 * 256.0 * 256.0 );
const vec2 UnpackFactors2 = vec2( UnpackDownscale, 1.0 / PackFactors.g );
const vec3 UnpackFactors3 = vec3( UnpackDownscale / PackFactors.rg, 1.0 / PackFactors.b );
const vec4 UnpackFactors4 = vec4( UnpackDownscale / PackFactors.rgb, 1.0 / PackFactors.a );
vec4 packDepthToRGBA( const in float v ) {
	if( v <= 0.0 )
		return vec4( 0., 0., 0., 0. );
	if( v >= 1.0 )
		return vec4( 1., 1., 1., 1. );
	float vuf;
	float af = modf( v * PackFactors.a, vuf );
	float bf = modf( vuf * ShiftRight8, vuf );
	float gf = modf( vuf * ShiftRight8, vuf );
	return vec4( vuf * Inv255, gf * PackUpscale, bf * PackUpscale, af );
}
vec3 packDepthToRGB( const in float v ) {
	if( v <= 0.0 )
		return vec3( 0., 0., 0. );
	if( v >= 1.0 )
		return vec3( 1., 1., 1. );
	float vuf;
	float bf = modf( v * PackFactors.b, vuf );
	float gf = modf( vuf * ShiftRight8, vuf );
	return vec3( vuf * Inv255, gf * PackUpscale, bf );
}
vec2 packDepthToRG( const in float v ) {
	if( v <= 0.0 )
		return vec2( 0., 0. );
	if( v >= 1.0 )
		return vec2( 1., 1. );
	float vuf;
	float gf = modf( v * 256., vuf );
	return vec2( vuf * Inv255, gf );
}
float unpackRGBAToDepth( const in vec4 v ) {
	return dot( v, UnpackFactors4 );
}
float unpackRGBToDepth( const in vec3 v ) {
	return dot( v, UnpackFactors3 );
}
float unpackRGToDepth( const in vec2 v ) {
	return v.r * UnpackFactors2.r + v.g * UnpackFactors2.g;
}
vec4 pack2HalfToRGBA( const in vec2 v ) {
	vec4 r = vec4( v.x, fract( v.x * 255.0 ), v.y, fract( v.y * 255.0 ) );
	return vec4( r.x - r.y / 255.0, r.y, r.z - r.w / 255.0, r.w );
}
vec2 unpackRGBATo2Half( const in vec4 v ) {
	return vec2( v.x + ( v.y / 255.0 ), v.z + ( v.w / 255.0 ) );
}
float viewZToOrthographicDepth( const in float viewZ, const in float near, const in float far ) {
	return ( viewZ + near ) / ( near - far );
}
float orthographicDepthToViewZ( const in float depth, const in float near, const in float far ) {
	return depth * ( near - far ) - near;
}
float viewZToPerspectiveDepth( const in float viewZ, const in float near, const in float far ) {
	return ( ( near + viewZ ) * far ) / ( ( far - near ) * viewZ );
}
float perspectiveDepthToViewZ( const in float depth, const in float near, const in float far ) {
	return ( near * far ) / ( ( far - near ) * depth - far );
}`,premultiplied_alpha_fragment:`#ifdef PREMULTIPLIED_ALPHA
	gl_FragColor.rgb *= gl_FragColor.a;
#endif`,project_vertex:`vec4 mvPosition = vec4( transformed, 1.0 );
#ifdef USE_BATCHING
	mvPosition = batchingMatrix * mvPosition;
#endif
#ifdef USE_INSTANCING
	mvPosition = instanceMatrix * mvPosition;
#endif
mvPosition = modelViewMatrix * mvPosition;
gl_Position = projectionMatrix * mvPosition;`,dithering_fragment:`#ifdef DITHERING
	gl_FragColor.rgb = dithering( gl_FragColor.rgb );
#endif`,dithering_pars_fragment:`#ifdef DITHERING
	vec3 dithering( vec3 color ) {
		float grid_position = rand( gl_FragCoord.xy );
		vec3 dither_shift_RGB = vec3( 0.25 / 255.0, -0.25 / 255.0, 0.25 / 255.0 );
		dither_shift_RGB = mix( 2.0 * dither_shift_RGB, -2.0 * dither_shift_RGB, grid_position );
		return color + dither_shift_RGB;
	}
#endif`,roughnessmap_fragment:`float roughnessFactor = roughness;
#ifdef USE_ROUGHNESSMAP
	vec4 texelRoughness = texture2D( roughnessMap, vRoughnessMapUv );
	roughnessFactor *= texelRoughness.g;
#endif`,roughnessmap_pars_fragment:`#ifdef USE_ROUGHNESSMAP
	uniform sampler2D roughnessMap;
#endif`,shadowmap_pars_fragment:`#if NUM_SPOT_LIGHT_COORDS > 0
	varying vec4 vSpotLightCoord[ NUM_SPOT_LIGHT_COORDS ];
#endif
#if NUM_SPOT_LIGHT_MAPS > 0
	uniform sampler2D spotLightMap[ NUM_SPOT_LIGHT_MAPS ];
#endif
#ifdef USE_SHADOWMAP
	#if NUM_DIR_LIGHT_SHADOWS > 0
		uniform sampler2D directionalShadowMap[ NUM_DIR_LIGHT_SHADOWS ];
		varying vec4 vDirectionalShadowCoord[ NUM_DIR_LIGHT_SHADOWS ];
		struct DirectionalLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
		};
		uniform DirectionalLightShadow directionalLightShadows[ NUM_DIR_LIGHT_SHADOWS ];
	#endif
	#if NUM_SPOT_LIGHT_SHADOWS > 0
		uniform sampler2D spotShadowMap[ NUM_SPOT_LIGHT_SHADOWS ];
		struct SpotLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
		};
		uniform SpotLightShadow spotLightShadows[ NUM_SPOT_LIGHT_SHADOWS ];
	#endif
	#if NUM_POINT_LIGHT_SHADOWS > 0
		uniform sampler2D pointShadowMap[ NUM_POINT_LIGHT_SHADOWS ];
		varying vec4 vPointShadowCoord[ NUM_POINT_LIGHT_SHADOWS ];
		struct PointLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
			float shadowCameraNear;
			float shadowCameraFar;
		};
		uniform PointLightShadow pointLightShadows[ NUM_POINT_LIGHT_SHADOWS ];
	#endif
	float texture2DCompare( sampler2D depths, vec2 uv, float compare ) {
		return step( compare, unpackRGBAToDepth( texture2D( depths, uv ) ) );
	}
	vec2 texture2DDistribution( sampler2D shadow, vec2 uv ) {
		return unpackRGBATo2Half( texture2D( shadow, uv ) );
	}
	float VSMShadow (sampler2D shadow, vec2 uv, float compare ){
		float occlusion = 1.0;
		vec2 distribution = texture2DDistribution( shadow, uv );
		float hard_shadow = step( compare , distribution.x );
		if (hard_shadow != 1.0 ) {
			float distance = compare - distribution.x ;
			float variance = max( 0.00000, distribution.y * distribution.y );
			float softness_probability = variance / (variance + distance * distance );			softness_probability = clamp( ( softness_probability - 0.3 ) / ( 0.95 - 0.3 ), 0.0, 1.0 );			occlusion = clamp( max( hard_shadow, softness_probability ), 0.0, 1.0 );
		}
		return occlusion;
	}
	float getShadow( sampler2D shadowMap, vec2 shadowMapSize, float shadowIntensity, float shadowBias, float shadowRadius, vec4 shadowCoord ) {
		float shadow = 1.0;
		shadowCoord.xyz /= shadowCoord.w;
		shadowCoord.z += shadowBias;
		bool inFrustum = shadowCoord.x >= 0.0 && shadowCoord.x <= 1.0 && shadowCoord.y >= 0.0 && shadowCoord.y <= 1.0;
		bool frustumTest = inFrustum && shadowCoord.z <= 1.0;
		if ( frustumTest ) {
		#if defined( SHADOWMAP_TYPE_PCF )
			vec2 texelSize = vec2( 1.0 ) / shadowMapSize;
			float dx0 = - texelSize.x * shadowRadius;
			float dy0 = - texelSize.y * shadowRadius;
			float dx1 = + texelSize.x * shadowRadius;
			float dy1 = + texelSize.y * shadowRadius;
			float dx2 = dx0 / 2.0;
			float dy2 = dy0 / 2.0;
			float dx3 = dx1 / 2.0;
			float dy3 = dy1 / 2.0;
			shadow = (
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx0, dy0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( 0.0, dy0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx1, dy0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx2, dy2 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( 0.0, dy2 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx3, dy2 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx0, 0.0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx2, 0.0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy, shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx3, 0.0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx1, 0.0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx2, dy3 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( 0.0, dy3 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx3, dy3 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx0, dy1 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( 0.0, dy1 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx1, dy1 ), shadowCoord.z )
			) * ( 1.0 / 17.0 );
		#elif defined( SHADOWMAP_TYPE_PCF_SOFT )
			vec2 texelSize = vec2( 1.0 ) / shadowMapSize;
			float dx = texelSize.x;
			float dy = texelSize.y;
			vec2 uv = shadowCoord.xy;
			vec2 f = fract( uv * shadowMapSize + 0.5 );
			uv -= f * texelSize;
			shadow = (
				texture2DCompare( shadowMap, uv, shadowCoord.z ) +
				texture2DCompare( shadowMap, uv + vec2( dx, 0.0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, uv + vec2( 0.0, dy ), shadowCoord.z ) +
				texture2DCompare( shadowMap, uv + texelSize, shadowCoord.z ) +
				mix( texture2DCompare( shadowMap, uv + vec2( -dx, 0.0 ), shadowCoord.z ),
					 texture2DCompare( shadowMap, uv + vec2( 2.0 * dx, 0.0 ), shadowCoord.z ),
					 f.x ) +
				mix( texture2DCompare( shadowMap, uv + vec2( -dx, dy ), shadowCoord.z ),
					 texture2DCompare( shadowMap, uv + vec2( 2.0 * dx, dy ), shadowCoord.z ),
					 f.x ) +
				mix( texture2DCompare( shadowMap, uv + vec2( 0.0, -dy ), shadowCoord.z ),
					 texture2DCompare( shadowMap, uv + vec2( 0.0, 2.0 * dy ), shadowCoord.z ),
					 f.y ) +
				mix( texture2DCompare( shadowMap, uv + vec2( dx, -dy ), shadowCoord.z ),
					 texture2DCompare( shadowMap, uv + vec2( dx, 2.0 * dy ), shadowCoord.z ),
					 f.y ) +
				mix( mix( texture2DCompare( shadowMap, uv + vec2( -dx, -dy ), shadowCoord.z ),
						  texture2DCompare( shadowMap, uv + vec2( 2.0 * dx, -dy ), shadowCoord.z ),
						  f.x ),
					 mix( texture2DCompare( shadowMap, uv + vec2( -dx, 2.0 * dy ), shadowCoord.z ),
						  texture2DCompare( shadowMap, uv + vec2( 2.0 * dx, 2.0 * dy ), shadowCoord.z ),
						  f.x ),
					 f.y )
			) * ( 1.0 / 9.0 );
		#elif defined( SHADOWMAP_TYPE_VSM )
			shadow = VSMShadow( shadowMap, shadowCoord.xy, shadowCoord.z );
		#else
			shadow = texture2DCompare( shadowMap, shadowCoord.xy, shadowCoord.z );
		#endif
		}
		return mix( 1.0, shadow, shadowIntensity );
	}
	vec2 cubeToUV( vec3 v, float texelSizeY ) {
		vec3 absV = abs( v );
		float scaleToCube = 1.0 / max( absV.x, max( absV.y, absV.z ) );
		absV *= scaleToCube;
		v *= scaleToCube * ( 1.0 - 2.0 * texelSizeY );
		vec2 planar = v.xy;
		float almostATexel = 1.5 * texelSizeY;
		float almostOne = 1.0 - almostATexel;
		if ( absV.z >= almostOne ) {
			if ( v.z > 0.0 )
				planar.x = 4.0 - v.x;
		} else if ( absV.x >= almostOne ) {
			float signX = sign( v.x );
			planar.x = v.z * signX + 2.0 * signX;
		} else if ( absV.y >= almostOne ) {
			float signY = sign( v.y );
			planar.x = v.x + 2.0 * signY + 2.0;
			planar.y = v.z * signY - 2.0;
		}
		return vec2( 0.125, 0.25 ) * planar + vec2( 0.375, 0.75 );
	}
	float getPointShadow( sampler2D shadowMap, vec2 shadowMapSize, float shadowIntensity, float shadowBias, float shadowRadius, vec4 shadowCoord, float shadowCameraNear, float shadowCameraFar ) {
		float shadow = 1.0;
		vec3 lightToPosition = shadowCoord.xyz;
		
		float lightToPositionLength = length( lightToPosition );
		if ( lightToPositionLength - shadowCameraFar <= 0.0 && lightToPositionLength - shadowCameraNear >= 0.0 ) {
			float dp = ( lightToPositionLength - shadowCameraNear ) / ( shadowCameraFar - shadowCameraNear );			dp += shadowBias;
			vec3 bd3D = normalize( lightToPosition );
			vec2 texelSize = vec2( 1.0 ) / ( shadowMapSize * vec2( 4.0, 2.0 ) );
			#if defined( SHADOWMAP_TYPE_PCF ) || defined( SHADOWMAP_TYPE_PCF_SOFT ) || defined( SHADOWMAP_TYPE_VSM )
				vec2 offset = vec2( - 1, 1 ) * shadowRadius * texelSize.y;
				shadow = (
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.xyy, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.yyy, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.xyx, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.yyx, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.xxy, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.yxy, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.xxx, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.yxx, texelSize.y ), dp )
				) * ( 1.0 / 9.0 );
			#else
				shadow = texture2DCompare( shadowMap, cubeToUV( bd3D, texelSize.y ), dp );
			#endif
		}
		return mix( 1.0, shadow, shadowIntensity );
	}
#endif`,shadowmap_pars_vertex:`#if NUM_SPOT_LIGHT_COORDS > 0
	uniform mat4 spotLightMatrix[ NUM_SPOT_LIGHT_COORDS ];
	varying vec4 vSpotLightCoord[ NUM_SPOT_LIGHT_COORDS ];
#endif
#ifdef USE_SHADOWMAP
	#if NUM_DIR_LIGHT_SHADOWS > 0
		uniform mat4 directionalShadowMatrix[ NUM_DIR_LIGHT_SHADOWS ];
		varying vec4 vDirectionalShadowCoord[ NUM_DIR_LIGHT_SHADOWS ];
		struct DirectionalLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
		};
		uniform DirectionalLightShadow directionalLightShadows[ NUM_DIR_LIGHT_SHADOWS ];
	#endif
	#if NUM_SPOT_LIGHT_SHADOWS > 0
		struct SpotLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
		};
		uniform SpotLightShadow spotLightShadows[ NUM_SPOT_LIGHT_SHADOWS ];
	#endif
	#if NUM_POINT_LIGHT_SHADOWS > 0
		uniform mat4 pointShadowMatrix[ NUM_POINT_LIGHT_SHADOWS ];
		varying vec4 vPointShadowCoord[ NUM_POINT_LIGHT_SHADOWS ];
		struct PointLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
			float shadowCameraNear;
			float shadowCameraFar;
		};
		uniform PointLightShadow pointLightShadows[ NUM_POINT_LIGHT_SHADOWS ];
	#endif
#endif`,shadowmap_vertex:`#if ( defined( USE_SHADOWMAP ) && ( NUM_DIR_LIGHT_SHADOWS > 0 || NUM_POINT_LIGHT_SHADOWS > 0 ) ) || ( NUM_SPOT_LIGHT_COORDS > 0 )
	vec3 shadowWorldNormal = inverseTransformDirection( transformedNormal, viewMatrix );
	vec4 shadowWorldPosition;
#endif
#if defined( USE_SHADOWMAP )
	#if NUM_DIR_LIGHT_SHADOWS > 0
		#pragma unroll_loop_start
		for ( int i = 0; i < NUM_DIR_LIGHT_SHADOWS; i ++ ) {
			shadowWorldPosition = worldPosition + vec4( shadowWorldNormal * directionalLightShadows[ i ].shadowNormalBias, 0 );
			vDirectionalShadowCoord[ i ] = directionalShadowMatrix[ i ] * shadowWorldPosition;
		}
		#pragma unroll_loop_end
	#endif
	#if NUM_POINT_LIGHT_SHADOWS > 0
		#pragma unroll_loop_start
		for ( int i = 0; i < NUM_POINT_LIGHT_SHADOWS; i ++ ) {
			shadowWorldPosition = worldPosition + vec4( shadowWorldNormal * pointLightShadows[ i ].shadowNormalBias, 0 );
			vPointShadowCoord[ i ] = pointShadowMatrix[ i ] * shadowWorldPosition;
		}
		#pragma unroll_loop_end
	#endif
#endif
#if NUM_SPOT_LIGHT_COORDS > 0
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_SPOT_LIGHT_COORDS; i ++ ) {
		shadowWorldPosition = worldPosition;
		#if ( defined( USE_SHADOWMAP ) && UNROLLED_LOOP_INDEX < NUM_SPOT_LIGHT_SHADOWS )
			shadowWorldPosition.xyz += shadowWorldNormal * spotLightShadows[ i ].shadowNormalBias;
		#endif
		vSpotLightCoord[ i ] = spotLightMatrix[ i ] * shadowWorldPosition;
	}
	#pragma unroll_loop_end
#endif`,shadowmask_pars_fragment:`float getShadowMask() {
	float shadow = 1.0;
	#ifdef USE_SHADOWMAP
	#if NUM_DIR_LIGHT_SHADOWS > 0
	DirectionalLightShadow directionalLight;
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_DIR_LIGHT_SHADOWS; i ++ ) {
		directionalLight = directionalLightShadows[ i ];
		shadow *= receiveShadow ? getShadow( directionalShadowMap[ i ], directionalLight.shadowMapSize, directionalLight.shadowIntensity, directionalLight.shadowBias, directionalLight.shadowRadius, vDirectionalShadowCoord[ i ] ) : 1.0;
	}
	#pragma unroll_loop_end
	#endif
	#if NUM_SPOT_LIGHT_SHADOWS > 0
	SpotLightShadow spotLight;
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_SPOT_LIGHT_SHADOWS; i ++ ) {
		spotLight = spotLightShadows[ i ];
		shadow *= receiveShadow ? getShadow( spotShadowMap[ i ], spotLight.shadowMapSize, spotLight.shadowIntensity, spotLight.shadowBias, spotLight.shadowRadius, vSpotLightCoord[ i ] ) : 1.0;
	}
	#pragma unroll_loop_end
	#endif
	#if NUM_POINT_LIGHT_SHADOWS > 0
	PointLightShadow pointLight;
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_POINT_LIGHT_SHADOWS; i ++ ) {
		pointLight = pointLightShadows[ i ];
		shadow *= receiveShadow ? getPointShadow( pointShadowMap[ i ], pointLight.shadowMapSize, pointLight.shadowIntensity, pointLight.shadowBias, pointLight.shadowRadius, vPointShadowCoord[ i ], pointLight.shadowCameraNear, pointLight.shadowCameraFar ) : 1.0;
	}
	#pragma unroll_loop_end
	#endif
	#endif
	return shadow;
}`,skinbase_vertex:`#ifdef USE_SKINNING
	mat4 boneMatX = getBoneMatrix( skinIndex.x );
	mat4 boneMatY = getBoneMatrix( skinIndex.y );
	mat4 boneMatZ = getBoneMatrix( skinIndex.z );
	mat4 boneMatW = getBoneMatrix( skinIndex.w );
#endif`,skinning_pars_vertex:`#ifdef USE_SKINNING
	uniform mat4 bindMatrix;
	uniform mat4 bindMatrixInverse;
	uniform highp sampler2D boneTexture;
	mat4 getBoneMatrix( const in float i ) {
		int size = textureSize( boneTexture, 0 ).x;
		int j = int( i ) * 4;
		int x = j % size;
		int y = j / size;
		vec4 v1 = texelFetch( boneTexture, ivec2( x, y ), 0 );
		vec4 v2 = texelFetch( boneTexture, ivec2( x + 1, y ), 0 );
		vec4 v3 = texelFetch( boneTexture, ivec2( x + 2, y ), 0 );
		vec4 v4 = texelFetch( boneTexture, ivec2( x + 3, y ), 0 );
		return mat4( v1, v2, v3, v4 );
	}
#endif`,skinning_vertex:`#ifdef USE_SKINNING
	vec4 skinVertex = bindMatrix * vec4( transformed, 1.0 );
	vec4 skinned = vec4( 0.0 );
	skinned += boneMatX * skinVertex * skinWeight.x;
	skinned += boneMatY * skinVertex * skinWeight.y;
	skinned += boneMatZ * skinVertex * skinWeight.z;
	skinned += boneMatW * skinVertex * skinWeight.w;
	transformed = ( bindMatrixInverse * skinned ).xyz;
#endif`,skinnormal_vertex:`#ifdef USE_SKINNING
	mat4 skinMatrix = mat4( 0.0 );
	skinMatrix += skinWeight.x * boneMatX;
	skinMatrix += skinWeight.y * boneMatY;
	skinMatrix += skinWeight.z * boneMatZ;
	skinMatrix += skinWeight.w * boneMatW;
	skinMatrix = bindMatrixInverse * skinMatrix * bindMatrix;
	objectNormal = vec4( skinMatrix * vec4( objectNormal, 0.0 ) ).xyz;
	#ifdef USE_TANGENT
		objectTangent = vec4( skinMatrix * vec4( objectTangent, 0.0 ) ).xyz;
	#endif
#endif`,specularmap_fragment:`float specularStrength;
#ifdef USE_SPECULARMAP
	vec4 texelSpecular = texture2D( specularMap, vSpecularMapUv );
	specularStrength = texelSpecular.r;
#else
	specularStrength = 1.0;
#endif`,specularmap_pars_fragment:`#ifdef USE_SPECULARMAP
	uniform sampler2D specularMap;
#endif`,tonemapping_fragment:`#if defined( TONE_MAPPING )
	gl_FragColor.rgb = toneMapping( gl_FragColor.rgb );
#endif`,tonemapping_pars_fragment:`#ifndef saturate
#define saturate( a ) clamp( a, 0.0, 1.0 )
#endif
uniform float toneMappingExposure;
vec3 LinearToneMapping( vec3 color ) {
	return saturate( toneMappingExposure * color );
}
vec3 ReinhardToneMapping( vec3 color ) {
	color *= toneMappingExposure;
	return saturate( color / ( vec3( 1.0 ) + color ) );
}
vec3 CineonToneMapping( vec3 color ) {
	color *= toneMappingExposure;
	color = max( vec3( 0.0 ), color - 0.004 );
	return pow( ( color * ( 6.2 * color + 0.5 ) ) / ( color * ( 6.2 * color + 1.7 ) + 0.06 ), vec3( 2.2 ) );
}
vec3 RRTAndODTFit( vec3 v ) {
	vec3 a = v * ( v + 0.0245786 ) - 0.000090537;
	vec3 b = v * ( 0.983729 * v + 0.4329510 ) + 0.238081;
	return a / b;
}
vec3 ACESFilmicToneMapping( vec3 color ) {
	const mat3 ACESInputMat = mat3(
		vec3( 0.59719, 0.07600, 0.02840 ),		vec3( 0.35458, 0.90834, 0.13383 ),
		vec3( 0.04823, 0.01566, 0.83777 )
	);
	const mat3 ACESOutputMat = mat3(
		vec3(  1.60475, -0.10208, -0.00327 ),		vec3( -0.53108,  1.10813, -0.07276 ),
		vec3( -0.07367, -0.00605,  1.07602 )
	);
	color *= toneMappingExposure / 0.6;
	color = ACESInputMat * color;
	color = RRTAndODTFit( color );
	color = ACESOutputMat * color;
	return saturate( color );
}
const mat3 LINEAR_REC2020_TO_LINEAR_SRGB = mat3(
	vec3( 1.6605, - 0.1246, - 0.0182 ),
	vec3( - 0.5876, 1.1329, - 0.1006 ),
	vec3( - 0.0728, - 0.0083, 1.1187 )
);
const mat3 LINEAR_SRGB_TO_LINEAR_REC2020 = mat3(
	vec3( 0.6274, 0.0691, 0.0164 ),
	vec3( 0.3293, 0.9195, 0.0880 ),
	vec3( 0.0433, 0.0113, 0.8956 )
);
vec3 agxDefaultContrastApprox( vec3 x ) {
	vec3 x2 = x * x;
	vec3 x4 = x2 * x2;
	return + 15.5 * x4 * x2
		- 40.14 * x4 * x
		+ 31.96 * x4
		- 6.868 * x2 * x
		+ 0.4298 * x2
		+ 0.1191 * x
		- 0.00232;
}
vec3 AgXToneMapping( vec3 color ) {
	const mat3 AgXInsetMatrix = mat3(
		vec3( 0.856627153315983, 0.137318972929847, 0.11189821299995 ),
		vec3( 0.0951212405381588, 0.761241990602591, 0.0767994186031903 ),
		vec3( 0.0482516061458583, 0.101439036467562, 0.811302368396859 )
	);
	const mat3 AgXOutsetMatrix = mat3(
		vec3( 1.1271005818144368, - 0.1413297634984383, - 0.14132976349843826 ),
		vec3( - 0.11060664309660323, 1.157823702216272, - 0.11060664309660294 ),
		vec3( - 0.016493938717834573, - 0.016493938717834257, 1.2519364065950405 )
	);
	const float AgxMinEv = - 12.47393;	const float AgxMaxEv = 4.026069;
	color *= toneMappingExposure;
	color = LINEAR_SRGB_TO_LINEAR_REC2020 * color;
	color = AgXInsetMatrix * color;
	color = max( color, 1e-10 );	color = log2( color );
	color = ( color - AgxMinEv ) / ( AgxMaxEv - AgxMinEv );
	color = clamp( color, 0.0, 1.0 );
	color = agxDefaultContrastApprox( color );
	color = AgXOutsetMatrix * color;
	color = pow( max( vec3( 0.0 ), color ), vec3( 2.2 ) );
	color = LINEAR_REC2020_TO_LINEAR_SRGB * color;
	color = clamp( color, 0.0, 1.0 );
	return color;
}
vec3 NeutralToneMapping( vec3 color ) {
	const float StartCompression = 0.8 - 0.04;
	const float Desaturation = 0.15;
	color *= toneMappingExposure;
	float x = min( color.r, min( color.g, color.b ) );
	float offset = x < 0.08 ? x - 6.25 * x * x : 0.04;
	color -= offset;
	float peak = max( color.r, max( color.g, color.b ) );
	if ( peak < StartCompression ) return color;
	float d = 1. - StartCompression;
	float newPeak = 1. - d * d / ( peak + d - StartCompression );
	color *= newPeak / peak;
	float g = 1. - 1. / ( Desaturation * ( peak - newPeak ) + 1. );
	return mix( color, vec3( newPeak ), g );
}
vec3 CustomToneMapping( vec3 color ) { return color; }`,transmission_fragment:`#ifdef USE_TRANSMISSION
	material.transmission = transmission;
	material.transmissionAlpha = 1.0;
	material.thickness = thickness;
	material.attenuationDistance = attenuationDistance;
	material.attenuationColor = attenuationColor;
	#ifdef USE_TRANSMISSIONMAP
		material.transmission *= texture2D( transmissionMap, vTransmissionMapUv ).r;
	#endif
	#ifdef USE_THICKNESSMAP
		material.thickness *= texture2D( thicknessMap, vThicknessMapUv ).g;
	#endif
	vec3 pos = vWorldPosition;
	vec3 v = normalize( cameraPosition - pos );
	vec3 n = inverseTransformDirection( normal, viewMatrix );
	vec4 transmitted = getIBLVolumeRefraction(
		n, v, material.roughness, material.diffuseColor, material.specularColor, material.specularF90,
		pos, modelMatrix, viewMatrix, projectionMatrix, material.dispersion, material.ior, material.thickness,
		material.attenuationColor, material.attenuationDistance );
	material.transmissionAlpha = mix( material.transmissionAlpha, transmitted.a, material.transmission );
	totalDiffuse = mix( totalDiffuse, transmitted.rgb, material.transmission );
#endif`,transmission_pars_fragment:`#ifdef USE_TRANSMISSION
	uniform float transmission;
	uniform float thickness;
	uniform float attenuationDistance;
	uniform vec3 attenuationColor;
	#ifdef USE_TRANSMISSIONMAP
		uniform sampler2D transmissionMap;
	#endif
	#ifdef USE_THICKNESSMAP
		uniform sampler2D thicknessMap;
	#endif
	uniform vec2 transmissionSamplerSize;
	uniform sampler2D transmissionSamplerMap;
	uniform mat4 modelMatrix;
	uniform mat4 projectionMatrix;
	varying vec3 vWorldPosition;
	float w0( float a ) {
		return ( 1.0 / 6.0 ) * ( a * ( a * ( - a + 3.0 ) - 3.0 ) + 1.0 );
	}
	float w1( float a ) {
		return ( 1.0 / 6.0 ) * ( a *  a * ( 3.0 * a - 6.0 ) + 4.0 );
	}
	float w2( float a ){
		return ( 1.0 / 6.0 ) * ( a * ( a * ( - 3.0 * a + 3.0 ) + 3.0 ) + 1.0 );
	}
	float w3( float a ) {
		return ( 1.0 / 6.0 ) * ( a * a * a );
	}
	float g0( float a ) {
		return w0( a ) + w1( a );
	}
	float g1( float a ) {
		return w2( a ) + w3( a );
	}
	float h0( float a ) {
		return - 1.0 + w1( a ) / ( w0( a ) + w1( a ) );
	}
	float h1( float a ) {
		return 1.0 + w3( a ) / ( w2( a ) + w3( a ) );
	}
	vec4 bicubic( sampler2D tex, vec2 uv, vec4 texelSize, float lod ) {
		uv = uv * texelSize.zw + 0.5;
		vec2 iuv = floor( uv );
		vec2 fuv = fract( uv );
		float g0x = g0( fuv.x );
		float g1x = g1( fuv.x );
		float h0x = h0( fuv.x );
		float h1x = h1( fuv.x );
		float h0y = h0( fuv.y );
		float h1y = h1( fuv.y );
		vec2 p0 = ( vec2( iuv.x + h0x, iuv.y + h0y ) - 0.5 ) * texelSize.xy;
		vec2 p1 = ( vec2( iuv.x + h1x, iuv.y + h0y ) - 0.5 ) * texelSize.xy;
		vec2 p2 = ( vec2( iuv.x + h0x, iuv.y + h1y ) - 0.5 ) * texelSize.xy;
		vec2 p3 = ( vec2( iuv.x + h1x, iuv.y + h1y ) - 0.5 ) * texelSize.xy;
		return g0( fuv.y ) * ( g0x * textureLod( tex, p0, lod ) + g1x * textureLod( tex, p1, lod ) ) +
			g1( fuv.y ) * ( g0x * textureLod( tex, p2, lod ) + g1x * textureLod( tex, p3, lod ) );
	}
	vec4 textureBicubic( sampler2D sampler, vec2 uv, float lod ) {
		vec2 fLodSize = vec2( textureSize( sampler, int( lod ) ) );
		vec2 cLodSize = vec2( textureSize( sampler, int( lod + 1.0 ) ) );
		vec2 fLodSizeInv = 1.0 / fLodSize;
		vec2 cLodSizeInv = 1.0 / cLodSize;
		vec4 fSample = bicubic( sampler, uv, vec4( fLodSizeInv, fLodSize ), floor( lod ) );
		vec4 cSample = bicubic( sampler, uv, vec4( cLodSizeInv, cLodSize ), ceil( lod ) );
		return mix( fSample, cSample, fract( lod ) );
	}
	vec3 getVolumeTransmissionRay( const in vec3 n, const in vec3 v, const in float thickness, const in float ior, const in mat4 modelMatrix ) {
		vec3 refractionVector = refract( - v, normalize( n ), 1.0 / ior );
		vec3 modelScale;
		modelScale.x = length( vec3( modelMatrix[ 0 ].xyz ) );
		modelScale.y = length( vec3( modelMatrix[ 1 ].xyz ) );
		modelScale.z = length( vec3( modelMatrix[ 2 ].xyz ) );
		return normalize( refractionVector ) * thickness * modelScale;
	}
	float applyIorToRoughness( const in float roughness, const in float ior ) {
		return roughness * clamp( ior * 2.0 - 2.0, 0.0, 1.0 );
	}
	vec4 getTransmissionSample( const in vec2 fragCoord, const in float roughness, const in float ior ) {
		float lod = log2( transmissionSamplerSize.x ) * applyIorToRoughness( roughness, ior );
		return textureBicubic( transmissionSamplerMap, fragCoord.xy, lod );
	}
	vec3 volumeAttenuation( const in float transmissionDistance, const in vec3 attenuationColor, const in float attenuationDistance ) {
		if ( isinf( attenuationDistance ) ) {
			return vec3( 1.0 );
		} else {
			vec3 attenuationCoefficient = -log( attenuationColor ) / attenuationDistance;
			vec3 transmittance = exp( - attenuationCoefficient * transmissionDistance );			return transmittance;
		}
	}
	vec4 getIBLVolumeRefraction( const in vec3 n, const in vec3 v, const in float roughness, const in vec3 diffuseColor,
		const in vec3 specularColor, const in float specularF90, const in vec3 position, const in mat4 modelMatrix,
		const in mat4 viewMatrix, const in mat4 projMatrix, const in float dispersion, const in float ior, const in float thickness,
		const in vec3 attenuationColor, const in float attenuationDistance ) {
		vec4 transmittedLight;
		vec3 transmittance;
		#ifdef USE_DISPERSION
			float halfSpread = ( ior - 1.0 ) * 0.025 * dispersion;
			vec3 iors = vec3( ior - halfSpread, ior, ior + halfSpread );
			for ( int i = 0; i < 3; i ++ ) {
				vec3 transmissionRay = getVolumeTransmissionRay( n, v, thickness, iors[ i ], modelMatrix );
				vec3 refractedRayExit = position + transmissionRay;
		
				vec4 ndcPos = projMatrix * viewMatrix * vec4( refractedRayExit, 1.0 );
				vec2 refractionCoords = ndcPos.xy / ndcPos.w;
				refractionCoords += 1.0;
				refractionCoords /= 2.0;
		
				vec4 transmissionSample = getTransmissionSample( refractionCoords, roughness, iors[ i ] );
				transmittedLight[ i ] = transmissionSample[ i ];
				transmittedLight.a += transmissionSample.a;
				transmittance[ i ] = diffuseColor[ i ] * volumeAttenuation( length( transmissionRay ), attenuationColor, attenuationDistance )[ i ];
			}
			transmittedLight.a /= 3.0;
		
		#else
		
			vec3 transmissionRay = getVolumeTransmissionRay( n, v, thickness, ior, modelMatrix );
			vec3 refractedRayExit = position + transmissionRay;
			vec4 ndcPos = projMatrix * viewMatrix * vec4( refractedRayExit, 1.0 );
			vec2 refractionCoords = ndcPos.xy / ndcPos.w;
			refractionCoords += 1.0;
			refractionCoords /= 2.0;
			transmittedLight = getTransmissionSample( refractionCoords, roughness, ior );
			transmittance = diffuseColor * volumeAttenuation( length( transmissionRay ), attenuationColor, attenuationDistance );
		
		#endif
		vec3 attenuatedColor = transmittance * transmittedLight.rgb;
		vec3 F = EnvironmentBRDF( n, v, specularColor, specularF90, roughness );
		float transmittanceFactor = ( transmittance.r + transmittance.g + transmittance.b ) / 3.0;
		return vec4( ( 1.0 - F ) * attenuatedColor, 1.0 - ( 1.0 - transmittedLight.a ) * transmittanceFactor );
	}
#endif`,uv_pars_fragment:`#if defined( USE_UV ) || defined( USE_ANISOTROPY )
	varying vec2 vUv;
#endif
#ifdef USE_MAP
	varying vec2 vMapUv;
#endif
#ifdef USE_ALPHAMAP
	varying vec2 vAlphaMapUv;
#endif
#ifdef USE_LIGHTMAP
	varying vec2 vLightMapUv;
#endif
#ifdef USE_AOMAP
	varying vec2 vAoMapUv;
#endif
#ifdef USE_BUMPMAP
	varying vec2 vBumpMapUv;
#endif
#ifdef USE_NORMALMAP
	varying vec2 vNormalMapUv;
#endif
#ifdef USE_EMISSIVEMAP
	varying vec2 vEmissiveMapUv;
#endif
#ifdef USE_METALNESSMAP
	varying vec2 vMetalnessMapUv;
#endif
#ifdef USE_ROUGHNESSMAP
	varying vec2 vRoughnessMapUv;
#endif
#ifdef USE_ANISOTROPYMAP
	varying vec2 vAnisotropyMapUv;
#endif
#ifdef USE_CLEARCOATMAP
	varying vec2 vClearcoatMapUv;
#endif
#ifdef USE_CLEARCOAT_NORMALMAP
	varying vec2 vClearcoatNormalMapUv;
#endif
#ifdef USE_CLEARCOAT_ROUGHNESSMAP
	varying vec2 vClearcoatRoughnessMapUv;
#endif
#ifdef USE_IRIDESCENCEMAP
	varying vec2 vIridescenceMapUv;
#endif
#ifdef USE_IRIDESCENCE_THICKNESSMAP
	varying vec2 vIridescenceThicknessMapUv;
#endif
#ifdef USE_SHEEN_COLORMAP
	varying vec2 vSheenColorMapUv;
#endif
#ifdef USE_SHEEN_ROUGHNESSMAP
	varying vec2 vSheenRoughnessMapUv;
#endif
#ifdef USE_SPECULARMAP
	varying vec2 vSpecularMapUv;
#endif
#ifdef USE_SPECULAR_COLORMAP
	varying vec2 vSpecularColorMapUv;
#endif
#ifdef USE_SPECULAR_INTENSITYMAP
	varying vec2 vSpecularIntensityMapUv;
#endif
#ifdef USE_TRANSMISSIONMAP
	uniform mat3 transmissionMapTransform;
	varying vec2 vTransmissionMapUv;
#endif
#ifdef USE_THICKNESSMAP
	uniform mat3 thicknessMapTransform;
	varying vec2 vThicknessMapUv;
#endif`,uv_pars_vertex:`#if defined( USE_UV ) || defined( USE_ANISOTROPY )
	varying vec2 vUv;
#endif
#ifdef USE_MAP
	uniform mat3 mapTransform;
	varying vec2 vMapUv;
#endif
#ifdef USE_ALPHAMAP
	uniform mat3 alphaMapTransform;
	varying vec2 vAlphaMapUv;
#endif
#ifdef USE_LIGHTMAP
	uniform mat3 lightMapTransform;
	varying vec2 vLightMapUv;
#endif
#ifdef USE_AOMAP
	uniform mat3 aoMapTransform;
	varying vec2 vAoMapUv;
#endif
#ifdef USE_BUMPMAP
	uniform mat3 bumpMapTransform;
	varying vec2 vBumpMapUv;
#endif
#ifdef USE_NORMALMAP
	uniform mat3 normalMapTransform;
	varying vec2 vNormalMapUv;
#endif
#ifdef USE_DISPLACEMENTMAP
	uniform mat3 displacementMapTransform;
	varying vec2 vDisplacementMapUv;
#endif
#ifdef USE_EMISSIVEMAP
	uniform mat3 emissiveMapTransform;
	varying vec2 vEmissiveMapUv;
#endif
#ifdef USE_METALNESSMAP
	uniform mat3 metalnessMapTransform;
	varying vec2 vMetalnessMapUv;
#endif
#ifdef USE_ROUGHNESSMAP
	uniform mat3 roughnessMapTransform;
	varying vec2 vRoughnessMapUv;
#endif
#ifdef USE_ANISOTROPYMAP
	uniform mat3 anisotropyMapTransform;
	varying vec2 vAnisotropyMapUv;
#endif
#ifdef USE_CLEARCOATMAP
	uniform mat3 clearcoatMapTransform;
	varying vec2 vClearcoatMapUv;
#endif
#ifdef USE_CLEARCOAT_NORMALMAP
	uniform mat3 clearcoatNormalMapTransform;
	varying vec2 vClearcoatNormalMapUv;
#endif
#ifdef USE_CLEARCOAT_ROUGHNESSMAP
	uniform mat3 clearcoatRoughnessMapTransform;
	varying vec2 vClearcoatRoughnessMapUv;
#endif
#ifdef USE_SHEEN_COLORMAP
	uniform mat3 sheenColorMapTransform;
	varying vec2 vSheenColorMapUv;
#endif
#ifdef USE_SHEEN_ROUGHNESSMAP
	uniform mat3 sheenRoughnessMapTransform;
	varying vec2 vSheenRoughnessMapUv;
#endif
#ifdef USE_IRIDESCENCEMAP
	uniform mat3 iridescenceMapTransform;
	varying vec2 vIridescenceMapUv;
#endif
#ifdef USE_IRIDESCENCE_THICKNESSMAP
	uniform mat3 iridescenceThicknessMapTransform;
	varying vec2 vIridescenceThicknessMapUv;
#endif
#ifdef USE_SPECULARMAP
	uniform mat3 specularMapTransform;
	varying vec2 vSpecularMapUv;
#endif
#ifdef USE_SPECULAR_COLORMAP
	uniform mat3 specularColorMapTransform;
	varying vec2 vSpecularColorMapUv;
#endif
#ifdef USE_SPECULAR_INTENSITYMAP
	uniform mat3 specularIntensityMapTransform;
	varying vec2 vSpecularIntensityMapUv;
#endif
#ifdef USE_TRANSMISSIONMAP
	uniform mat3 transmissionMapTransform;
	varying vec2 vTransmissionMapUv;
#endif
#ifdef USE_THICKNESSMAP
	uniform mat3 thicknessMapTransform;
	varying vec2 vThicknessMapUv;
#endif`,uv_vertex:`#if defined( USE_UV ) || defined( USE_ANISOTROPY )
	vUv = vec3( uv, 1 ).xy;
#endif
#ifdef USE_MAP
	vMapUv = ( mapTransform * vec3( MAP_UV, 1 ) ).xy;
#endif
#ifdef USE_ALPHAMAP
	vAlphaMapUv = ( alphaMapTransform * vec3( ALPHAMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_LIGHTMAP
	vLightMapUv = ( lightMapTransform * vec3( LIGHTMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_AOMAP
	vAoMapUv = ( aoMapTransform * vec3( AOMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_BUMPMAP
	vBumpMapUv = ( bumpMapTransform * vec3( BUMPMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_NORMALMAP
	vNormalMapUv = ( normalMapTransform * vec3( NORMALMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_DISPLACEMENTMAP
	vDisplacementMapUv = ( displacementMapTransform * vec3( DISPLACEMENTMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_EMISSIVEMAP
	vEmissiveMapUv = ( emissiveMapTransform * vec3( EMISSIVEMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_METALNESSMAP
	vMetalnessMapUv = ( metalnessMapTransform * vec3( METALNESSMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_ROUGHNESSMAP
	vRoughnessMapUv = ( roughnessMapTransform * vec3( ROUGHNESSMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_ANISOTROPYMAP
	vAnisotropyMapUv = ( anisotropyMapTransform * vec3( ANISOTROPYMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_CLEARCOATMAP
	vClearcoatMapUv = ( clearcoatMapTransform * vec3( CLEARCOATMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_CLEARCOAT_NORMALMAP
	vClearcoatNormalMapUv = ( clearcoatNormalMapTransform * vec3( CLEARCOAT_NORMALMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_CLEARCOAT_ROUGHNESSMAP
	vClearcoatRoughnessMapUv = ( clearcoatRoughnessMapTransform * vec3( CLEARCOAT_ROUGHNESSMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_IRIDESCENCEMAP
	vIridescenceMapUv = ( iridescenceMapTransform * vec3( IRIDESCENCEMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_IRIDESCENCE_THICKNESSMAP
	vIridescenceThicknessMapUv = ( iridescenceThicknessMapTransform * vec3( IRIDESCENCE_THICKNESSMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_SHEEN_COLORMAP
	vSheenColorMapUv = ( sheenColorMapTransform * vec3( SHEEN_COLORMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_SHEEN_ROUGHNESSMAP
	vSheenRoughnessMapUv = ( sheenRoughnessMapTransform * vec3( SHEEN_ROUGHNESSMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_SPECULARMAP
	vSpecularMapUv = ( specularMapTransform * vec3( SPECULARMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_SPECULAR_COLORMAP
	vSpecularColorMapUv = ( specularColorMapTransform * vec3( SPECULAR_COLORMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_SPECULAR_INTENSITYMAP
	vSpecularIntensityMapUv = ( specularIntensityMapTransform * vec3( SPECULAR_INTENSITYMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_TRANSMISSIONMAP
	vTransmissionMapUv = ( transmissionMapTransform * vec3( TRANSMISSIONMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_THICKNESSMAP
	vThicknessMapUv = ( thicknessMapTransform * vec3( THICKNESSMAP_UV, 1 ) ).xy;
#endif`,worldpos_vertex:`#if defined( USE_ENVMAP ) || defined( DISTANCE ) || defined ( USE_SHADOWMAP ) || defined ( USE_TRANSMISSION ) || NUM_SPOT_LIGHT_COORDS > 0
	vec4 worldPosition = vec4( transformed, 1.0 );
	#ifdef USE_BATCHING
		worldPosition = batchingMatrix * worldPosition;
	#endif
	#ifdef USE_INSTANCING
		worldPosition = instanceMatrix * worldPosition;
	#endif
	worldPosition = modelMatrix * worldPosition;
#endif`,background_vert:`varying vec2 vUv;
uniform mat3 uvTransform;
void main() {
	vUv = ( uvTransform * vec3( uv, 1 ) ).xy;
	gl_Position = vec4( position.xy, 1.0, 1.0 );
}`,background_frag:`uniform sampler2D t2D;
uniform float backgroundIntensity;
varying vec2 vUv;
void main() {
	vec4 texColor = texture2D( t2D, vUv );
	#ifdef DECODE_VIDEO_TEXTURE
		texColor = vec4( mix( pow( texColor.rgb * 0.9478672986 + vec3( 0.0521327014 ), vec3( 2.4 ) ), texColor.rgb * 0.0773993808, vec3( lessThanEqual( texColor.rgb, vec3( 0.04045 ) ) ) ), texColor.w );
	#endif
	texColor.rgb *= backgroundIntensity;
	gl_FragColor = texColor;
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
}`,backgroundCube_vert:`varying vec3 vWorldDirection;
#include <common>
void main() {
	vWorldDirection = transformDirection( position, modelMatrix );
	#include <begin_vertex>
	#include <project_vertex>
	gl_Position.z = gl_Position.w;
}`,backgroundCube_frag:`#ifdef ENVMAP_TYPE_CUBE
	uniform samplerCube envMap;
#elif defined( ENVMAP_TYPE_CUBE_UV )
	uniform sampler2D envMap;
#endif
uniform float flipEnvMap;
uniform float backgroundBlurriness;
uniform float backgroundIntensity;
uniform mat3 backgroundRotation;
varying vec3 vWorldDirection;
#include <cube_uv_reflection_fragment>
void main() {
	#ifdef ENVMAP_TYPE_CUBE
		vec4 texColor = textureCube( envMap, backgroundRotation * vec3( flipEnvMap * vWorldDirection.x, vWorldDirection.yz ) );
	#elif defined( ENVMAP_TYPE_CUBE_UV )
		vec4 texColor = textureCubeUV( envMap, backgroundRotation * vWorldDirection, backgroundBlurriness );
	#else
		vec4 texColor = vec4( 0.0, 0.0, 0.0, 1.0 );
	#endif
	texColor.rgb *= backgroundIntensity;
	gl_FragColor = texColor;
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
}`,cube_vert:`varying vec3 vWorldDirection;
#include <common>
void main() {
	vWorldDirection = transformDirection( position, modelMatrix );
	#include <begin_vertex>
	#include <project_vertex>
	gl_Position.z = gl_Position.w;
}`,cube_frag:`uniform samplerCube tCube;
uniform float tFlip;
uniform float opacity;
varying vec3 vWorldDirection;
void main() {
	vec4 texColor = textureCube( tCube, vec3( tFlip * vWorldDirection.x, vWorldDirection.yz ) );
	gl_FragColor = texColor;
	gl_FragColor.a *= opacity;
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
}`,depth_vert:`#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
varying vec2 vHighPrecisionZW;
void main() {
	#include <uv_vertex>
	#include <batching_vertex>
	#include <skinbase_vertex>
	#include <morphinstance_vertex>
	#ifdef USE_DISPLACEMENTMAP
		#include <beginnormal_vertex>
		#include <morphnormal_vertex>
		#include <skinnormal_vertex>
	#endif
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	vHighPrecisionZW = gl_Position.zw;
}`,depth_frag:`#if DEPTH_PACKING == 3200
	uniform float opacity;
#endif
#include <common>
#include <packing>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
varying vec2 vHighPrecisionZW;
void main() {
	vec4 diffuseColor = vec4( 1.0 );
	#include <clipping_planes_fragment>
	#if DEPTH_PACKING == 3200
		diffuseColor.a = opacity;
	#endif
	#include <map_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <logdepthbuf_fragment>
	float fragCoordZ = 0.5 * vHighPrecisionZW[0] / vHighPrecisionZW[1] + 0.5;
	#if DEPTH_PACKING == 3200
		gl_FragColor = vec4( vec3( 1.0 - fragCoordZ ), opacity );
	#elif DEPTH_PACKING == 3201
		gl_FragColor = packDepthToRGBA( fragCoordZ );
	#elif DEPTH_PACKING == 3202
		gl_FragColor = vec4( packDepthToRGB( fragCoordZ ), 1.0 );
	#elif DEPTH_PACKING == 3203
		gl_FragColor = vec4( packDepthToRG( fragCoordZ ), 0.0, 1.0 );
	#endif
}`,distanceRGBA_vert:`#define DISTANCE
varying vec3 vWorldPosition;
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <batching_vertex>
	#include <skinbase_vertex>
	#include <morphinstance_vertex>
	#ifdef USE_DISPLACEMENTMAP
		#include <beginnormal_vertex>
		#include <morphnormal_vertex>
		#include <skinnormal_vertex>
	#endif
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <worldpos_vertex>
	#include <clipping_planes_vertex>
	vWorldPosition = worldPosition.xyz;
}`,distanceRGBA_frag:`#define DISTANCE
uniform vec3 referencePosition;
uniform float nearDistance;
uniform float farDistance;
varying vec3 vWorldPosition;
#include <common>
#include <packing>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <clipping_planes_pars_fragment>
void main () {
	vec4 diffuseColor = vec4( 1.0 );
	#include <clipping_planes_fragment>
	#include <map_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	float dist = length( vWorldPosition - referencePosition );
	dist = ( dist - nearDistance ) / ( farDistance - nearDistance );
	dist = saturate( dist );
	gl_FragColor = packDepthToRGBA( dist );
}`,equirect_vert:`varying vec3 vWorldDirection;
#include <common>
void main() {
	vWorldDirection = transformDirection( position, modelMatrix );
	#include <begin_vertex>
	#include <project_vertex>
}`,equirect_frag:`uniform sampler2D tEquirect;
varying vec3 vWorldDirection;
#include <common>
void main() {
	vec3 direction = normalize( vWorldDirection );
	vec2 sampleUV = equirectUv( direction );
	gl_FragColor = texture2D( tEquirect, sampleUV );
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
}`,linedashed_vert:`uniform float scale;
attribute float lineDistance;
varying float vLineDistance;
#include <common>
#include <uv_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <morphtarget_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	vLineDistance = scale * lineDistance;
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	#include <fog_vertex>
}`,linedashed_frag:`uniform vec3 diffuse;
uniform float opacity;
uniform float dashSize;
uniform float totalSize;
varying float vLineDistance;
#include <common>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <fog_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	if ( mod( vLineDistance, totalSize ) > dashSize ) {
		discard;
	}
	vec3 outgoingLight = vec3( 0.0 );
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	outgoingLight = diffuseColor.rgb;
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
}`,meshbasic_vert:`#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <envmap_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#if defined ( USE_ENVMAP ) || defined ( USE_SKINNING )
		#include <beginnormal_vertex>
		#include <morphnormal_vertex>
		#include <skinbase_vertex>
		#include <skinnormal_vertex>
		#include <defaultnormal_vertex>
	#endif
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	#include <worldpos_vertex>
	#include <envmap_vertex>
	#include <fog_vertex>
}`,meshbasic_frag:`uniform vec3 diffuse;
uniform float opacity;
#ifndef FLAT_SHADED
	varying vec3 vNormal;
#endif
#include <common>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <aomap_pars_fragment>
#include <lightmap_pars_fragment>
#include <envmap_common_pars_fragment>
#include <envmap_pars_fragment>
#include <fog_pars_fragment>
#include <specularmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <specularmap_fragment>
	ReflectedLight reflectedLight = ReflectedLight( vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ) );
	#ifdef USE_LIGHTMAP
		vec4 lightMapTexel = texture2D( lightMap, vLightMapUv );
		reflectedLight.indirectDiffuse += lightMapTexel.rgb * lightMapIntensity * RECIPROCAL_PI;
	#else
		reflectedLight.indirectDiffuse += vec3( 1.0 );
	#endif
	#include <aomap_fragment>
	reflectedLight.indirectDiffuse *= diffuseColor.rgb;
	vec3 outgoingLight = reflectedLight.indirectDiffuse;
	#include <envmap_fragment>
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,meshlambert_vert:`#define LAMBERT
varying vec3 vViewPosition;
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <envmap_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <shadowmap_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	vViewPosition = - mvPosition.xyz;
	#include <worldpos_vertex>
	#include <envmap_vertex>
	#include <shadowmap_vertex>
	#include <fog_vertex>
}`,meshlambert_frag:`#define LAMBERT
uniform vec3 diffuse;
uniform vec3 emissive;
uniform float opacity;
#include <common>
#include <packing>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <aomap_pars_fragment>
#include <lightmap_pars_fragment>
#include <emissivemap_pars_fragment>
#include <envmap_common_pars_fragment>
#include <envmap_pars_fragment>
#include <fog_pars_fragment>
#include <bsdfs>
#include <lights_pars_begin>
#include <normal_pars_fragment>
#include <lights_lambert_pars_fragment>
#include <shadowmap_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <specularmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	ReflectedLight reflectedLight = ReflectedLight( vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ) );
	vec3 totalEmissiveRadiance = emissive;
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <specularmap_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	#include <emissivemap_fragment>
	#include <lights_lambert_fragment>
	#include <lights_fragment_begin>
	#include <lights_fragment_maps>
	#include <lights_fragment_end>
	#include <aomap_fragment>
	vec3 outgoingLight = reflectedLight.directDiffuse + reflectedLight.indirectDiffuse + totalEmissiveRadiance;
	#include <envmap_fragment>
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,meshmatcap_vert:`#define MATCAP
varying vec3 vViewPosition;
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <color_pars_vertex>
#include <displacementmap_pars_vertex>
#include <fog_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	#include <fog_vertex>
	vViewPosition = - mvPosition.xyz;
}`,meshmatcap_frag:`#define MATCAP
uniform vec3 diffuse;
uniform float opacity;
uniform sampler2D matcap;
varying vec3 vViewPosition;
#include <common>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <fog_pars_fragment>
#include <normal_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	vec3 viewDir = normalize( vViewPosition );
	vec3 x = normalize( vec3( viewDir.z, 0.0, - viewDir.x ) );
	vec3 y = cross( viewDir, x );
	vec2 uv = vec2( dot( x, normal ), dot( y, normal ) ) * 0.495 + 0.5;
	#ifdef USE_MATCAP
		vec4 matcapColor = texture2D( matcap, uv );
	#else
		vec4 matcapColor = vec4( vec3( mix( 0.2, 0.8, uv.y ) ), 1.0 );
	#endif
	vec3 outgoingLight = diffuseColor.rgb * matcapColor.rgb;
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,meshnormal_vert:`#define NORMAL
#if defined( FLAT_SHADED ) || defined( USE_BUMPMAP ) || defined( USE_NORMALMAP_TANGENTSPACE )
	varying vec3 vViewPosition;
#endif
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphinstance_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
#if defined( FLAT_SHADED ) || defined( USE_BUMPMAP ) || defined( USE_NORMALMAP_TANGENTSPACE )
	vViewPosition = - mvPosition.xyz;
#endif
}`,meshnormal_frag:`#define NORMAL
uniform float opacity;
#if defined( FLAT_SHADED ) || defined( USE_BUMPMAP ) || defined( USE_NORMALMAP_TANGENTSPACE )
	varying vec3 vViewPosition;
#endif
#include <packing>
#include <uv_pars_fragment>
#include <normal_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( 0.0, 0.0, 0.0, opacity );
	#include <clipping_planes_fragment>
	#include <logdepthbuf_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	gl_FragColor = vec4( packNormalToRGB( normal ), diffuseColor.a );
	#ifdef OPAQUE
		gl_FragColor.a = 1.0;
	#endif
}`,meshphong_vert:`#define PHONG
varying vec3 vViewPosition;
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <envmap_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <shadowmap_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphinstance_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	vViewPosition = - mvPosition.xyz;
	#include <worldpos_vertex>
	#include <envmap_vertex>
	#include <shadowmap_vertex>
	#include <fog_vertex>
}`,meshphong_frag:`#define PHONG
uniform vec3 diffuse;
uniform vec3 emissive;
uniform vec3 specular;
uniform float shininess;
uniform float opacity;
#include <common>
#include <packing>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <aomap_pars_fragment>
#include <lightmap_pars_fragment>
#include <emissivemap_pars_fragment>
#include <envmap_common_pars_fragment>
#include <envmap_pars_fragment>
#include <fog_pars_fragment>
#include <bsdfs>
#include <lights_pars_begin>
#include <normal_pars_fragment>
#include <lights_phong_pars_fragment>
#include <shadowmap_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <specularmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	ReflectedLight reflectedLight = ReflectedLight( vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ) );
	vec3 totalEmissiveRadiance = emissive;
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <specularmap_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	#include <emissivemap_fragment>
	#include <lights_phong_fragment>
	#include <lights_fragment_begin>
	#include <lights_fragment_maps>
	#include <lights_fragment_end>
	#include <aomap_fragment>
	vec3 outgoingLight = reflectedLight.directDiffuse + reflectedLight.indirectDiffuse + reflectedLight.directSpecular + reflectedLight.indirectSpecular + totalEmissiveRadiance;
	#include <envmap_fragment>
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,meshphysical_vert:`#define STANDARD
varying vec3 vViewPosition;
#ifdef USE_TRANSMISSION
	varying vec3 vWorldPosition;
#endif
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <shadowmap_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	vViewPosition = - mvPosition.xyz;
	#include <worldpos_vertex>
	#include <shadowmap_vertex>
	#include <fog_vertex>
#ifdef USE_TRANSMISSION
	vWorldPosition = worldPosition.xyz;
#endif
}`,meshphysical_frag:`#define STANDARD
#ifdef PHYSICAL
	#define IOR
	#define USE_SPECULAR
#endif
uniform vec3 diffuse;
uniform vec3 emissive;
uniform float roughness;
uniform float metalness;
uniform float opacity;
#ifdef IOR
	uniform float ior;
#endif
#ifdef USE_SPECULAR
	uniform float specularIntensity;
	uniform vec3 specularColor;
	#ifdef USE_SPECULAR_COLORMAP
		uniform sampler2D specularColorMap;
	#endif
	#ifdef USE_SPECULAR_INTENSITYMAP
		uniform sampler2D specularIntensityMap;
	#endif
#endif
#ifdef USE_CLEARCOAT
	uniform float clearcoat;
	uniform float clearcoatRoughness;
#endif
#ifdef USE_DISPERSION
	uniform float dispersion;
#endif
#ifdef USE_IRIDESCENCE
	uniform float iridescence;
	uniform float iridescenceIOR;
	uniform float iridescenceThicknessMinimum;
	uniform float iridescenceThicknessMaximum;
#endif
#ifdef USE_SHEEN
	uniform vec3 sheenColor;
	uniform float sheenRoughness;
	#ifdef USE_SHEEN_COLORMAP
		uniform sampler2D sheenColorMap;
	#endif
	#ifdef USE_SHEEN_ROUGHNESSMAP
		uniform sampler2D sheenRoughnessMap;
	#endif
#endif
#ifdef USE_ANISOTROPY
	uniform vec2 anisotropyVector;
	#ifdef USE_ANISOTROPYMAP
		uniform sampler2D anisotropyMap;
	#endif
#endif
varying vec3 vViewPosition;
#include <common>
#include <packing>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <aomap_pars_fragment>
#include <lightmap_pars_fragment>
#include <emissivemap_pars_fragment>
#include <iridescence_fragment>
#include <cube_uv_reflection_fragment>
#include <envmap_common_pars_fragment>
#include <envmap_physical_pars_fragment>
#include <fog_pars_fragment>
#include <lights_pars_begin>
#include <normal_pars_fragment>
#include <lights_physical_pars_fragment>
#include <transmission_pars_fragment>
#include <shadowmap_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <clearcoat_pars_fragment>
#include <iridescence_pars_fragment>
#include <roughnessmap_pars_fragment>
#include <metalnessmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	ReflectedLight reflectedLight = ReflectedLight( vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ) );
	vec3 totalEmissiveRadiance = emissive;
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <roughnessmap_fragment>
	#include <metalnessmap_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	#include <clearcoat_normal_fragment_begin>
	#include <clearcoat_normal_fragment_maps>
	#include <emissivemap_fragment>
	#include <lights_physical_fragment>
	#include <lights_fragment_begin>
	#include <lights_fragment_maps>
	#include <lights_fragment_end>
	#include <aomap_fragment>
	vec3 totalDiffuse = reflectedLight.directDiffuse + reflectedLight.indirectDiffuse;
	vec3 totalSpecular = reflectedLight.directSpecular + reflectedLight.indirectSpecular;
	#include <transmission_fragment>
	vec3 outgoingLight = totalDiffuse + totalSpecular + totalEmissiveRadiance;
	#ifdef USE_SHEEN
		float sheenEnergyComp = 1.0 - 0.157 * max3( material.sheenColor );
		outgoingLight = outgoingLight * sheenEnergyComp + sheenSpecularDirect + sheenSpecularIndirect;
	#endif
	#ifdef USE_CLEARCOAT
		float dotNVcc = saturate( dot( geometryClearcoatNormal, geometryViewDir ) );
		vec3 Fcc = F_Schlick( material.clearcoatF0, material.clearcoatF90, dotNVcc );
		outgoingLight = outgoingLight * ( 1.0 - material.clearcoat * Fcc ) + ( clearcoatSpecularDirect + clearcoatSpecularIndirect ) * material.clearcoat;
	#endif
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,meshtoon_vert:`#define TOON
varying vec3 vViewPosition;
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <shadowmap_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	vViewPosition = - mvPosition.xyz;
	#include <worldpos_vertex>
	#include <shadowmap_vertex>
	#include <fog_vertex>
}`,meshtoon_frag:`#define TOON
uniform vec3 diffuse;
uniform vec3 emissive;
uniform float opacity;
#include <common>
#include <packing>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <aomap_pars_fragment>
#include <lightmap_pars_fragment>
#include <emissivemap_pars_fragment>
#include <gradientmap_pars_fragment>
#include <fog_pars_fragment>
#include <bsdfs>
#include <lights_pars_begin>
#include <normal_pars_fragment>
#include <lights_toon_pars_fragment>
#include <shadowmap_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	ReflectedLight reflectedLight = ReflectedLight( vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ) );
	vec3 totalEmissiveRadiance = emissive;
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	#include <emissivemap_fragment>
	#include <lights_toon_fragment>
	#include <lights_fragment_begin>
	#include <lights_fragment_maps>
	#include <lights_fragment_end>
	#include <aomap_fragment>
	vec3 outgoingLight = reflectedLight.directDiffuse + reflectedLight.indirectDiffuse + totalEmissiveRadiance;
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,points_vert:`uniform float size;
uniform float scale;
#include <common>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <morphtarget_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
#ifdef USE_POINTS_UV
	varying vec2 vUv;
	uniform mat3 uvTransform;
#endif
void main() {
	#ifdef USE_POINTS_UV
		vUv = ( uvTransform * vec3( uv, 1 ) ).xy;
	#endif
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <project_vertex>
	gl_PointSize = size;
	#ifdef USE_SIZEATTENUATION
		bool isPerspective = isPerspectiveMatrix( projectionMatrix );
		if ( isPerspective ) gl_PointSize *= ( scale / - mvPosition.z );
	#endif
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	#include <worldpos_vertex>
	#include <fog_vertex>
}`,points_frag:`uniform vec3 diffuse;
uniform float opacity;
#include <common>
#include <color_pars_fragment>
#include <map_particle_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <fog_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	vec3 outgoingLight = vec3( 0.0 );
	#include <logdepthbuf_fragment>
	#include <map_particle_fragment>
	#include <color_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	outgoingLight = diffuseColor.rgb;
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
}`,shadow_vert:`#include <common>
#include <batching_pars_vertex>
#include <fog_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <shadowmap_pars_vertex>
void main() {
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphinstance_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <worldpos_vertex>
	#include <shadowmap_vertex>
	#include <fog_vertex>
}`,shadow_frag:`uniform vec3 color;
uniform float opacity;
#include <common>
#include <packing>
#include <fog_pars_fragment>
#include <bsdfs>
#include <lights_pars_begin>
#include <logdepthbuf_pars_fragment>
#include <shadowmap_pars_fragment>
#include <shadowmask_pars_fragment>
void main() {
	#include <logdepthbuf_fragment>
	gl_FragColor = vec4( color, opacity * ( 1.0 - getShadowMask() ) );
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
}`,sprite_vert:`uniform float rotation;
uniform vec2 center;
#include <common>
#include <uv_pars_vertex>
#include <fog_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	vec4 mvPosition = modelViewMatrix[ 3 ];
	vec2 scale = vec2( length( modelMatrix[ 0 ].xyz ), length( modelMatrix[ 1 ].xyz ) );
	#ifndef USE_SIZEATTENUATION
		bool isPerspective = isPerspectiveMatrix( projectionMatrix );
		if ( isPerspective ) scale *= - mvPosition.z;
	#endif
	vec2 alignedPosition = ( position.xy - ( center - vec2( 0.5 ) ) ) * scale;
	vec2 rotatedPosition;
	rotatedPosition.x = cos( rotation ) * alignedPosition.x - sin( rotation ) * alignedPosition.y;
	rotatedPosition.y = sin( rotation ) * alignedPosition.x + cos( rotation ) * alignedPosition.y;
	mvPosition.xy += rotatedPosition;
	gl_Position = projectionMatrix * mvPosition;
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	#include <fog_vertex>
}`,sprite_frag:`uniform vec3 diffuse;
uniform float opacity;
#include <common>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <fog_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	vec3 outgoingLight = vec3( 0.0 );
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	outgoingLight = diffuseColor.rgb;
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
}`},ke={common:{diffuse:{value:new ue(16777215)},opacity:{value:1},map:{value:null},mapTransform:{value:new it},alphaMap:{value:null},alphaMapTransform:{value:new it},alphaTest:{value:0}},specularmap:{specularMap:{value:null},specularMapTransform:{value:new it}},envmap:{envMap:{value:null},envMapRotation:{value:new it},flipEnvMap:{value:-1},reflectivity:{value:1},ior:{value:1.5},refractionRatio:{value:.98}},aomap:{aoMap:{value:null},aoMapIntensity:{value:1},aoMapTransform:{value:new it}},lightmap:{lightMap:{value:null},lightMapIntensity:{value:1},lightMapTransform:{value:new it}},bumpmap:{bumpMap:{value:null},bumpMapTransform:{value:new it},bumpScale:{value:1}},normalmap:{normalMap:{value:null},normalMapTransform:{value:new it},normalScale:{value:new fe(1,1)}},displacementmap:{displacementMap:{value:null},displacementMapTransform:{value:new it},displacementScale:{value:1},displacementBias:{value:0}},emissivemap:{emissiveMap:{value:null},emissiveMapTransform:{value:new it}},metalnessmap:{metalnessMap:{value:null},metalnessMapTransform:{value:new it}},roughnessmap:{roughnessMap:{value:null},roughnessMapTransform:{value:new it}},gradientmap:{gradientMap:{value:null}},fog:{fogDensity:{value:25e-5},fogNear:{value:1},fogFar:{value:2e3},fogColor:{value:new ue(16777215)}},lights:{ambientLightColor:{value:[]},lightProbe:{value:[]},directionalLights:{value:[],properties:{direction:{},color:{}}},directionalLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{}}},directionalShadowMap:{value:[]},directionalShadowMatrix:{value:[]},spotLights:{value:[],properties:{color:{},position:{},direction:{},distance:{},coneCos:{},penumbraCos:{},decay:{}}},spotLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{}}},spotLightMap:{value:[]},spotShadowMap:{value:[]},spotLightMatrix:{value:[]},pointLights:{value:[],properties:{color:{},position:{},decay:{},distance:{}}},pointLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{},shadowCameraNear:{},shadowCameraFar:{}}},pointShadowMap:{value:[]},pointShadowMatrix:{value:[]},hemisphereLights:{value:[],properties:{direction:{},skyColor:{},groundColor:{}}},rectAreaLights:{value:[],properties:{color:{},position:{},width:{},height:{}}},ltc_1:{value:null},ltc_2:{value:null}},points:{diffuse:{value:new ue(16777215)},opacity:{value:1},size:{value:1},scale:{value:1},map:{value:null},alphaMap:{value:null},alphaMapTransform:{value:new it},alphaTest:{value:0},uvTransform:{value:new it}},sprite:{diffuse:{value:new ue(16777215)},opacity:{value:1},center:{value:new fe(.5,.5)},rotation:{value:0},map:{value:null},mapTransform:{value:new it},alphaMap:{value:null},alphaMapTransform:{value:new it},alphaTest:{value:0}}},nn={basic:{uniforms:mi([ke.common,ke.specularmap,ke.envmap,ke.aomap,ke.lightmap,ke.fog]),vertexShader:Qe.meshbasic_vert,fragmentShader:Qe.meshbasic_frag},lambert:{uniforms:mi([ke.common,ke.specularmap,ke.envmap,ke.aomap,ke.lightmap,ke.emissivemap,ke.bumpmap,ke.normalmap,ke.displacementmap,ke.fog,ke.lights,{emissive:{value:new ue(0)}}]),vertexShader:Qe.meshlambert_vert,fragmentShader:Qe.meshlambert_frag},phong:{uniforms:mi([ke.common,ke.specularmap,ke.envmap,ke.aomap,ke.lightmap,ke.emissivemap,ke.bumpmap,ke.normalmap,ke.displacementmap,ke.fog,ke.lights,{emissive:{value:new ue(0)},specular:{value:new ue(1118481)},shininess:{value:30}}]),vertexShader:Qe.meshphong_vert,fragmentShader:Qe.meshphong_frag},standard:{uniforms:mi([ke.common,ke.envmap,ke.aomap,ke.lightmap,ke.emissivemap,ke.bumpmap,ke.normalmap,ke.displacementmap,ke.roughnessmap,ke.metalnessmap,ke.fog,ke.lights,{emissive:{value:new ue(0)},roughness:{value:1},metalness:{value:0},envMapIntensity:{value:1}}]),vertexShader:Qe.meshphysical_vert,fragmentShader:Qe.meshphysical_frag},toon:{uniforms:mi([ke.common,ke.aomap,ke.lightmap,ke.emissivemap,ke.bumpmap,ke.normalmap,ke.displacementmap,ke.gradientmap,ke.fog,ke.lights,{emissive:{value:new ue(0)}}]),vertexShader:Qe.meshtoon_vert,fragmentShader:Qe.meshtoon_frag},matcap:{uniforms:mi([ke.common,ke.bumpmap,ke.normalmap,ke.displacementmap,ke.fog,{matcap:{value:null}}]),vertexShader:Qe.meshmatcap_vert,fragmentShader:Qe.meshmatcap_frag},points:{uniforms:mi([ke.points,ke.fog]),vertexShader:Qe.points_vert,fragmentShader:Qe.points_frag},dashed:{uniforms:mi([ke.common,ke.fog,{scale:{value:1},dashSize:{value:1},totalSize:{value:2}}]),vertexShader:Qe.linedashed_vert,fragmentShader:Qe.linedashed_frag},depth:{uniforms:mi([ke.common,ke.displacementmap]),vertexShader:Qe.depth_vert,fragmentShader:Qe.depth_frag},normal:{uniforms:mi([ke.common,ke.bumpmap,ke.normalmap,ke.displacementmap,{opacity:{value:1}}]),vertexShader:Qe.meshnormal_vert,fragmentShader:Qe.meshnormal_frag},sprite:{uniforms:mi([ke.sprite,ke.fog]),vertexShader:Qe.sprite_vert,fragmentShader:Qe.sprite_frag},background:{uniforms:{uvTransform:{value:new it},t2D:{value:null},backgroundIntensity:{value:1}},vertexShader:Qe.background_vert,fragmentShader:Qe.background_frag},backgroundCube:{uniforms:{envMap:{value:null},flipEnvMap:{value:-1},backgroundBlurriness:{value:0},backgroundIntensity:{value:1},backgroundRotation:{value:new it}},vertexShader:Qe.backgroundCube_vert,fragmentShader:Qe.backgroundCube_frag},cube:{uniforms:{tCube:{value:null},tFlip:{value:-1},opacity:{value:1}},vertexShader:Qe.cube_vert,fragmentShader:Qe.cube_frag},equirect:{uniforms:{tEquirect:{value:null}},vertexShader:Qe.equirect_vert,fragmentShader:Qe.equirect_frag},distanceRGBA:{uniforms:mi([ke.common,ke.displacementmap,{referencePosition:{value:new R},nearDistance:{value:1},farDistance:{value:1e3}}]),vertexShader:Qe.distanceRGBA_vert,fragmentShader:Qe.distanceRGBA_frag},shadow:{uniforms:mi([ke.lights,ke.fog,{color:{value:new ue(0)},opacity:{value:1}}]),vertexShader:Qe.shadow_vert,fragmentShader:Qe.shadow_frag}};nn.physical={uniforms:mi([nn.standard.uniforms,{clearcoat:{value:0},clearcoatMap:{value:null},clearcoatMapTransform:{value:new it},clearcoatNormalMap:{value:null},clearcoatNormalMapTransform:{value:new it},clearcoatNormalScale:{value:new fe(1,1)},clearcoatRoughness:{value:0},clearcoatRoughnessMap:{value:null},clearcoatRoughnessMapTransform:{value:new it},dispersion:{value:0},iridescence:{value:0},iridescenceMap:{value:null},iridescenceMapTransform:{value:new it},iridescenceIOR:{value:1.3},iridescenceThicknessMinimum:{value:100},iridescenceThicknessMaximum:{value:400},iridescenceThicknessMap:{value:null},iridescenceThicknessMapTransform:{value:new it},sheen:{value:0},sheenColor:{value:new ue(0)},sheenColorMap:{value:null},sheenColorMapTransform:{value:new it},sheenRoughness:{value:1},sheenRoughnessMap:{value:null},sheenRoughnessMapTransform:{value:new it},transmission:{value:0},transmissionMap:{value:null},transmissionMapTransform:{value:new it},transmissionSamplerSize:{value:new fe},transmissionSamplerMap:{value:null},thickness:{value:0},thicknessMap:{value:null},thicknessMapTransform:{value:new it},attenuationDistance:{value:0},attenuationColor:{value:new ue(0)},specularColor:{value:new ue(1,1,1)},specularColorMap:{value:null},specularColorMapTransform:{value:new it},specularIntensity:{value:1},specularIntensityMap:{value:null},specularIntensityMapTransform:{value:new it},anisotropyVector:{value:new fe},anisotropyMap:{value:null},anisotropyMapTransform:{value:new it}}]),vertexShader:Qe.meshphysical_vert,fragmentShader:Qe.meshphysical_frag};var Zs={r:0,b:0,g:0},sa=new ki,Qf=new et;function em(a,e,t,i,n,r,s){let o=new ue(0),l,c,h=r===!0?0:1,u=null,d=0,p=null;function m(f){let v=f.isScene===!0?f.background:null;return v&&v.isTexture&&(v=(f.backgroundBlurriness>0?t:e).get(v)),v}function x(f,v){f.getRGB(Zs,Xd(a)),i.buffers.color.setClear(Zs.r,Zs.g,Zs.b,v,s)}return{getClearColor:function(){return o},setClearColor:function(f,v=1){o.set(f),h=v,x(o,h)},getClearAlpha:function(){return h},setClearAlpha:function(f){h=f,x(o,h)},render:function(f){let v=!1,g=m(f);g===null?x(o,h):g&&g.isColor&&(x(g,1),v=!0);let b=a.xr.getEnvironmentBlendMode();b==="additive"?i.buffers.color.setClear(0,0,0,1,s):b==="alpha-blend"&&i.buffers.color.setClear(0,0,0,0,s),(a.autoClear||v)&&(i.buffers.depth.setTest(!0),i.buffers.depth.setMask(!0),i.buffers.color.setMask(!0),a.clear(a.autoClearColor,a.autoClearDepth,a.autoClearStencil))},addToRenderList:function(f,v){let g=m(v);g&&(g.isCubeTexture||g.mapping===$o)?(c===void 0&&(c=new ze(new ut(1,1,1),new Zt({name:"BackgroundCubeMaterial",uniforms:cr(nn.backgroundCube.uniforms),vertexShader:nn.backgroundCube.vertexShader,fragmentShader:nn.backgroundCube.fragmentShader,side:1,depthTest:!1,depthWrite:!1,fog:!1})),c.geometry.deleteAttribute("normal"),c.geometry.deleteAttribute("uv"),c.onBeforeRender=function(b,y,E){this.matrixWorld.copyPosition(E.matrixWorld)},Object.defineProperty(c.material,"envMap",{get:function(){return this.uniforms.envMap.value}}),n.update(c)),sa.copy(v.backgroundRotation),sa.x*=-1,sa.y*=-1,sa.z*=-1,g.isCubeTexture&&g.isRenderTargetTexture===!1&&(sa.y*=-1,sa.z*=-1),c.material.uniforms.envMap.value=g,c.material.uniforms.flipEnvMap.value=g.isCubeTexture&&g.isRenderTargetTexture===!1?-1:1,c.material.uniforms.backgroundBlurriness.value=v.backgroundBlurriness,c.material.uniforms.backgroundIntensity.value=v.backgroundIntensity,c.material.uniforms.backgroundRotation.value.setFromMatrix4(Qf.makeRotationFromEuler(sa)),c.material.toneMapped=vt.getTransfer(g.colorSpace)!==Tt,u===g&&d===g.version&&p===a.toneMapping||(c.material.needsUpdate=!0,u=g,d=g.version,p=a.toneMapping),c.layers.enableAll(),f.unshift(c,c.geometry,c.material,0,0,null)):g&&g.isTexture&&(l===void 0&&(l=new ze(new Mt(2,2),new Zt({name:"BackgroundMaterial",uniforms:cr(nn.background.uniforms),vertexShader:nn.background.vertexShader,fragmentShader:nn.background.fragmentShader,side:0,depthTest:!1,depthWrite:!1,fog:!1})),l.geometry.deleteAttribute("normal"),Object.defineProperty(l.material,"map",{get:function(){return this.uniforms.t2D.value}}),n.update(l)),l.material.uniforms.t2D.value=g,l.material.uniforms.backgroundIntensity.value=v.backgroundIntensity,l.material.toneMapped=vt.getTransfer(g.colorSpace)!==Tt,g.matrixAutoUpdate===!0&&g.updateMatrix(),l.material.uniforms.uvTransform.value.copy(g.matrix),u===g&&d===g.version&&p===a.toneMapping||(l.material.needsUpdate=!0,u=g,d=g.version,p=a.toneMapping),l.layers.enableAll(),f.unshift(l,l.geometry,l.material,0,0,null))}}}function tm(a,e){let t=a.getParameter(a.MAX_VERTEX_ATTRIBS),i={},n=c(null),r=n,s=!1;function o(v){return a.bindVertexArray(v)}function l(v){return a.deleteVertexArray(v)}function c(v){let g=[],b=[],y=[];for(let E=0;E<t;E++)g[E]=0,b[E]=0,y[E]=0;return{geometry:null,program:null,wireframe:!1,newAttributes:g,enabledAttributes:b,attributeDivisors:y,object:v,attributes:{},index:null}}function h(){let v=r.newAttributes;for(let g=0,b=v.length;g<b;g++)v[g]=0}function u(v){d(v,0)}function d(v,g){let b=r.newAttributes,y=r.enabledAttributes,E=r.attributeDivisors;b[v]=1,y[v]===0&&(a.enableVertexAttribArray(v),y[v]=1),E[v]!==g&&(a.vertexAttribDivisor(v,g),E[v]=g)}function p(){let v=r.newAttributes,g=r.enabledAttributes;for(let b=0,y=g.length;b<y;b++)g[b]!==v[b]&&(a.disableVertexAttribArray(b),g[b]=0)}function m(v,g,b,y,E,_,k){k===!0?a.vertexAttribIPointer(v,g,b,E,_):a.vertexAttribPointer(v,g,b,y,E,_)}function x(){f(),s=!0,r!==n&&(r=n,o(r.object))}function f(){n.geometry=null,n.program=null,n.wireframe=!1}return{setup:function(v,g,b,y,E){let _=!1,k=(function(D,z,O){let B=O.wireframe===!0,G=i[D.id];G===void 0&&(G={},i[D.id]=G);let $=G[z.id];$===void 0&&($={},G[z.id]=$);let H=$[B];return H===void 0&&(H=c(a.createVertexArray()),$[B]=H),H})(y,b,g);r!==k&&(r=k,o(r.object)),_=(function(D,z,O,B){let G=r.attributes,$=z.attributes,H=0,W=O.getAttributes();for(let j in W)if(W[j].location>=0){let re=G[j],ne=$[j];if(ne===void 0&&(j==="instanceMatrix"&&D.instanceMatrix&&(ne=D.instanceMatrix),j==="instanceColor"&&D.instanceColor&&(ne=D.instanceColor)),re===void 0||re.attribute!==ne||ne&&re.data!==ne.data)return!0;H++}return r.attributesNum!==H||r.index!==B})(v,y,b,E),_&&(function(D,z,O,B){let G={},$=z.attributes,H=0,W=O.getAttributes();for(let j in W)if(W[j].location>=0){let re=$[j];re===void 0&&(j==="instanceMatrix"&&D.instanceMatrix&&(re=D.instanceMatrix),j==="instanceColor"&&D.instanceColor&&(re=D.instanceColor));let ne={};ne.attribute=re,re&&re.data&&(ne.data=re.data),G[j]=ne,H++}r.attributes=G,r.attributesNum=H,r.index=B})(v,y,b,E),E!==null&&e.update(E,a.ELEMENT_ARRAY_BUFFER),(_||s)&&(s=!1,(function(D,z,O,B){h();let G=B.attributes,$=O.getAttributes(),H=z.defaultAttributeValues;for(let W in $){let j=$[W];if(j.location>=0){let re=G[W];if(re===void 0&&(W==="instanceMatrix"&&D.instanceMatrix&&(re=D.instanceMatrix),W==="instanceColor"&&D.instanceColor&&(re=D.instanceColor)),re!==void 0){let ne=re.normalized,ge=re.itemSize,Ae=e.get(re);if(Ae===void 0)continue;let ae=Ae.buffer,X=Ae.type,xe=Ae.bytesPerElement,ie=X===a.INT||X===a.UNSIGNED_INT||re.gpuType===Ph;if(re.isInterleavedBufferAttribute){let de=re.data,A=de.stride,T=re.offset;if(de.isInstancedInterleavedBuffer){for(let N=0;N<j.locationSize;N++)d(j.location+N,de.meshPerAttribute);D.isInstancedMesh!==!0&&B._maxInstanceCount===void 0&&(B._maxInstanceCount=de.meshPerAttribute*de.count)}else for(let N=0;N<j.locationSize;N++)u(j.location+N);a.bindBuffer(a.ARRAY_BUFFER,ae);for(let N=0;N<j.locationSize;N++)m(j.location+N,ge/j.locationSize,X,ne,A*xe,(T+ge/j.locationSize*N)*xe,ie)}else{if(re.isInstancedBufferAttribute){for(let de=0;de<j.locationSize;de++)d(j.location+de,re.meshPerAttribute);D.isInstancedMesh!==!0&&B._maxInstanceCount===void 0&&(B._maxInstanceCount=re.meshPerAttribute*re.count)}else for(let de=0;de<j.locationSize;de++)u(j.location+de);a.bindBuffer(a.ARRAY_BUFFER,ae);for(let de=0;de<j.locationSize;de++)m(j.location+de,ge/j.locationSize,X,ne,ge*xe,ge/j.locationSize*de*xe,ie)}}else if(H!==void 0){let ne=H[W];if(ne!==void 0)switch(ne.length){case 2:a.vertexAttrib2fv(j.location,ne);break;case 3:a.vertexAttrib3fv(j.location,ne);break;case 4:a.vertexAttrib4fv(j.location,ne);break;default:a.vertexAttrib1fv(j.location,ne)}}}}p()})(v,g,b,y),E!==null&&a.bindBuffer(a.ELEMENT_ARRAY_BUFFER,e.get(E).buffer))},reset:x,resetDefaultState:f,dispose:function(){x();for(let v in i){let g=i[v];for(let b in g){let y=g[b];for(let E in y)l(y[E].object),delete y[E];delete g[b]}delete i[v]}},releaseStatesOfGeometry:function(v){if(i[v.id]===void 0)return;let g=i[v.id];for(let b in g){let y=g[b];for(let E in y)l(y[E].object),delete y[E];delete g[b]}delete i[v.id]},releaseStatesOfProgram:function(v){for(let g in i){let b=i[g];if(b[v.id]===void 0)continue;let y=b[v.id];for(let E in y)l(y[E].object),delete y[E];delete b[v.id]}},initAttributes:h,enableAttribute:u,disableUnusedAttributes:p}}function im(a,e,t){let i;function n(r,s,o){o!==0&&(a.drawArraysInstanced(i,r,s,o),t.update(s,i,o))}this.setMode=function(r){i=r},this.render=function(r,s){a.drawArrays(i,r,s),t.update(s,i,1)},this.renderInstances=n,this.renderMultiDraw=function(r,s,o){if(o===0)return;e.get("WEBGL_multi_draw").multiDrawArraysWEBGL(i,r,0,s,0,o);let l=0;for(let c=0;c<o;c++)l+=s[c];t.update(l,i,1)},this.renderMultiDrawInstances=function(r,s,o,l){if(o===0)return;let c=e.get("WEBGL_multi_draw");if(c===null)for(let h=0;h<r.length;h++)n(r[h],s[h],l[h]);else{c.multiDrawArraysInstancedWEBGL(i,r,0,s,0,l,0,o);let h=0;for(let u=0;u<o;u++)h+=s[u]*l[u];t.update(h,i,1)}}}function nm(a,e,t,i){let n;function r(d){if(d==="highp"){if(a.getShaderPrecisionFormat(a.VERTEX_SHADER,a.HIGH_FLOAT).precision>0&&a.getShaderPrecisionFormat(a.FRAGMENT_SHADER,a.HIGH_FLOAT).precision>0)return"highp";d="mediump"}return d==="mediump"&&a.getShaderPrecisionFormat(a.VERTEX_SHADER,a.MEDIUM_FLOAT).precision>0&&a.getShaderPrecisionFormat(a.FRAGMENT_SHADER,a.MEDIUM_FLOAT).precision>0?"mediump":"lowp"}let s=t.precision!==void 0?t.precision:"highp",o=r(s);o!==s&&(console.warn("THREE.WebGLRenderer:",s,"not supported, using",o,"instead."),s=o);let l=t.logarithmicDepthBuffer===!0,c=t.reverseDepthBuffer===!0&&e.has("EXT_clip_control"),h=a.getParameter(a.MAX_TEXTURE_IMAGE_UNITS),u=a.getParameter(a.MAX_VERTEX_TEXTURE_IMAGE_UNITS);return{isWebGL2:!0,getMaxAnisotropy:function(){if(n!==void 0)return n;if(e.has("EXT_texture_filter_anisotropic")===!0){let d=e.get("EXT_texture_filter_anisotropic");n=a.getParameter(d.MAX_TEXTURE_MAX_ANISOTROPY_EXT)}else n=0;return n},getMaxPrecision:r,textureFormatReadable:function(d){return d===rn||i.convert(d)===a.getParameter(a.IMPLEMENTATION_COLOR_READ_FORMAT)},textureTypeReadable:function(d){let p=d===Sa&&(e.has("EXT_color_buffer_half_float")||e.has("EXT_color_buffer_float"));return!(d!==qn&&i.convert(d)!==a.getParameter(a.IMPLEMENTATION_COLOR_READ_TYPE)&&d!==an&&!p)},precision:s,logarithmicDepthBuffer:l,reverseDepthBuffer:c,maxTextures:h,maxVertexTextures:u,maxTextureSize:a.getParameter(a.MAX_TEXTURE_SIZE),maxCubemapSize:a.getParameter(a.MAX_CUBE_MAP_TEXTURE_SIZE),maxAttributes:a.getParameter(a.MAX_VERTEX_ATTRIBS),maxVertexUniforms:a.getParameter(a.MAX_VERTEX_UNIFORM_VECTORS),maxVaryings:a.getParameter(a.MAX_VARYING_VECTORS),maxFragmentUniforms:a.getParameter(a.MAX_FRAGMENT_UNIFORM_VECTORS),vertexTextures:u>0,maxSamples:a.getParameter(a.MAX_SAMPLES)}}function am(a){let e=this,t=null,i=0,n=!1,r=!1,s=new Mn,o=new it,l={value:null,needsUpdate:!1};function c(h,u,d,p){let m=h!==null?h.length:0,x=null;if(m!==0){if(x=l.value,p!==!0||x===null){let f=d+4*m,v=u.matrixWorldInverse;o.getNormalMatrix(v),(x===null||x.length<f)&&(x=new Float32Array(f));for(let g=0,b=d;g!==m;++g,b+=4)s.copy(h[g]).applyMatrix4(v,o),s.normal.toArray(x,b),x[b+3]=s.constant}l.value=x,l.needsUpdate=!0}return e.numPlanes=m,e.numIntersection=0,x}this.uniform=l,this.numPlanes=0,this.numIntersection=0,this.init=function(h,u){let d=h.length!==0||u||i!==0||n;return n=u,i=h.length,d},this.beginShadows=function(){r=!0,c(null)},this.endShadows=function(){r=!1},this.setGlobalState=function(h,u){t=c(h,u,0)},this.setState=function(h,u,d){let p=h.clippingPlanes,m=h.clipIntersection,x=h.clipShadows,f=a.get(h);if(!n||p===null||p.length===0||r&&!x)r?c(null):(function(){l.value!==t&&(l.value=t,l.needsUpdate=i>0),e.numPlanes=i,e.numIntersection=0})();else{let v=r?0:i,g=4*v,b=f.clippingState||null;l.value=b,b=c(p,u,g,d);for(let y=0;y!==g;++y)b[y]=t[y];f.clippingState=b,this.numIntersection=m?this.numPlanes:0,this.numPlanes+=v}}}function rm(a){let e=new WeakMap;function t(n,r){return r===cc?n.mapping=ir:r===hc&&(n.mapping=nr),n}function i(n){let r=n.target;r.removeEventListener("dispose",i);let s=e.get(r);s!==void 0&&(e.delete(r),s.dispose())}return{get:function(n){if(n&&n.isTexture){let r=n.mapping;if(r===cc||r===hc){if(e.has(n))return t(e.get(n).texture,n.mapping);{let s=n.image;if(s&&s.height>0){let o=new Wc(s.height);return o.fromEquirectangularTexture(a,n),e.set(n,o),n.addEventListener("dispose",i),t(o.texture,n.mapping)}return null}}}return n},dispose:function(){e=new WeakMap}}}var ur=class extends as{constructor(e=-1,t=1,i=1,n=-1,r=.1,s=2e3){super(),this.isOrthographicCamera=!0,this.type="OrthographicCamera",this.zoom=1,this.view=null,this.left=e,this.right=t,this.top=i,this.bottom=n,this.near=r,this.far=s,this.updateProjectionMatrix()}copy(e,t){return super.copy(e,t),this.left=e.left,this.right=e.right,this.top=e.top,this.bottom=e.bottom,this.near=e.near,this.far=e.far,this.zoom=e.zoom,this.view=e.view===null?null:Object.assign({},e.view),this}setViewOffset(e,t,i,n,r,s){this.view===null&&(this.view={enabled:!0,fullWidth:1,fullHeight:1,offsetX:0,offsetY:0,width:1,height:1}),this.view.enabled=!0,this.view.fullWidth=e,this.view.fullHeight=t,this.view.offsetX=i,this.view.offsetY=n,this.view.width=r,this.view.height=s,this.updateProjectionMatrix()}clearViewOffset(){this.view!==null&&(this.view.enabled=!1),this.updateProjectionMatrix()}updateProjectionMatrix(){let e=(this.right-this.left)/(2*this.zoom),t=(this.top-this.bottom)/(2*this.zoom),i=(this.right+this.left)/2,n=(this.top+this.bottom)/2,r=i-e,s=i+e,o=n+t,l=n-t;if(this.view!==null&&this.view.enabled){let c=(this.right-this.left)/this.view.fullWidth/this.zoom,h=(this.top-this.bottom)/this.view.fullHeight/this.zoom;r+=c*this.view.offsetX,s=r+c*this.view.width,o-=h*this.view.offsetY,l=o-h*this.view.height}this.projectionMatrix.makeOrthographic(r,s,o,l,this.near,this.far,this.coordinateSystem),this.projectionMatrixInverse.copy(this.projectionMatrix).invert()}toJSON(e){let t=super.toJSON(e);return t.object.zoom=this.zoom,t.object.left=this.left,t.object.right=this.right,t.object.top=this.top,t.object.bottom=this.bottom,t.object.near=this.near,t.object.far=this.far,this.view!==null&&(t.object.view=Object.assign({},this.view)),t}},Vu=[.125,.215,.35,.446,.526,.582],Br=20,jl=new ur,qu=new ue,Xl=null,Yl=0,Kl=0,$l=!1,la=(1+Math.sqrt(5))/2,Ha=1/la,Hu=[new R(-la,Ha,0),new R(la,Ha,0),new R(-Ha,0,la),new R(Ha,0,la),new R(0,la,-Ha),new R(0,la,Ha),new R(-1,1,-1),new R(1,1,-1),new R(-1,1,1),new R(1,1,1)],Wn=class{constructor(e){this._renderer=e,this._pingPongRenderTarget=null,this._lodMax=0,this._cubeSize=0,this._lodPlanes=[],this._sizeLods=[],this._sigmas=[],this._blurMaterial=null,this._cubemapMaterial=null,this._equirectMaterial=null,this._compileMaterial(this._blurMaterial)}fromScene(e,t=0,i=.1,n=100){Xl=this._renderer.getRenderTarget(),Yl=this._renderer.getActiveCubeFace(),Kl=this._renderer.getActiveMipmapLevel(),$l=this._renderer.xr.enabled,this._renderer.xr.enabled=!1,this._setSize(256);let r=this._allocateTargets();return r.depthBuffer=!0,this._sceneToCubeUV(e,i,n,r),t>0&&this._blur(r,0,0,t),this._applyPMREM(r),this._cleanup(r),r}fromEquirectangular(e,t=null){return this._fromTexture(e,t)}fromCubemap(e,t=null){return this._fromTexture(e,t)}compileCubemapShader(){this._cubemapMaterial===null&&(this._cubemapMaterial=Xu(),this._compileMaterial(this._cubemapMaterial))}compileEquirectangularShader(){this._equirectMaterial===null&&(this._equirectMaterial=ju(),this._compileMaterial(this._equirectMaterial))}dispose(){this._dispose(),this._cubemapMaterial!==null&&this._cubemapMaterial.dispose(),this._equirectMaterial!==null&&this._equirectMaterial.dispose()}_setSize(e){this._lodMax=Math.floor(Math.log2(e)),this._cubeSize=Math.pow(2,this._lodMax)}_dispose(){this._blurMaterial!==null&&this._blurMaterial.dispose(),this._pingPongRenderTarget!==null&&this._pingPongRenderTarget.dispose();for(let e=0;e<this._lodPlanes.length;e++)this._lodPlanes[e].dispose()}_cleanup(e){this._renderer.setRenderTarget(Xl,Yl,Kl),this._renderer.xr.enabled=$l,e.scissorTest=!1,Qs(e,0,0,e.width,e.height)}_fromTexture(e,t){e.mapping===ir||e.mapping===nr?this._setSize(e.image.length===0?16:e.image[0].width||e.image[0].image.width):this._setSize(e.image.width/4),Xl=this._renderer.getRenderTarget(),Yl=this._renderer.getActiveCubeFace(),Kl=this._renderer.getActiveMipmapLevel(),$l=this._renderer.xr.enabled,this._renderer.xr.enabled=!1;let i=t||this._allocateTargets();return this._textureToCubeUV(e,i),this._applyPMREM(i),this._cleanup(i),i}_allocateTargets(){let e=3*Math.max(this._cubeSize,112),t=4*this._cubeSize,i={magFilter:Wi,minFilter:Wi,generateMipmaps:!1,type:Sa,format:rn,colorSpace:yr,depthBuffer:!1},n=Wu(e,t,i);if(this._pingPongRenderTarget===null||this._pingPongRenderTarget.width!==e||this._pingPongRenderTarget.height!==t){this._pingPongRenderTarget!==null&&this._dispose(),this._pingPongRenderTarget=Wu(e,t,i);let{_lodMax:r}=this;({sizeLods:this._sizeLods,lodPlanes:this._lodPlanes,sigmas:this._sigmas}=(function(s){let o=[],l=[],c=[],h=s,u=s-4+1+Vu.length;for(let d=0;d<u;d++){let p=Math.pow(2,h);l.push(p);let m=1/p;d>s-4?m=Vu[d-s+4-1]:d===0&&(m=0),c.push(m);let x=1/(p-2),f=-x,v=1+x,g=[f,f,v,f,v,v,f,f,v,v,f,v],b=6,y=6,E=3,_=2,k=1,D=new Float32Array(E*y*b),z=new Float32Array(_*y*b),O=new Float32Array(k*y*b);for(let G=0;G<b;G++){let $=G%3*2/3-1,H=G>2?0:-1,W=[$,H,0,$+2/3,H,0,$+2/3,H+1,0,$,H,0,$+2/3,H+1,0,$,H+1,0];D.set(W,E*y*G),z.set(g,_*y*G);let j=[G,G,G,G,G,G];O.set(j,k*y*G)}let B=new rt;B.setAttribute("position",new Et(D,E)),B.setAttribute("uv",new Et(z,_)),B.setAttribute("faceIndex",new Et(O,k)),o.push(B),h>4&&h--}return{lodPlanes:o,sizeLods:l,sigmas:c}})(r)),this._blurMaterial=(function(s,o,l){let c=new Float32Array(Br),h=new R(0,1,0);return new Zt({name:"SphericalGaussianBlur",defines:{n:Br,CUBEUV_TEXEL_WIDTH:1/o,CUBEUV_TEXEL_HEIGHT:1/l,CUBEUV_MAX_MIP:`${s}.0`},uniforms:{envMap:{value:null},samples:{value:1},weights:{value:c},latitudinal:{value:!1},dTheta:{value:0},mipInt:{value:0},poleAxis:{value:h}},vertexShader:Fh(),fragmentShader:`

			precision mediump float;
			precision mediump int;

			varying vec3 vOutputDirection;

			uniform sampler2D envMap;
			uniform int samples;
			uniform float weights[ n ];
			uniform bool latitudinal;
			uniform float dTheta;
			uniform float mipInt;
			uniform vec3 poleAxis;

			#define ENVMAP_TYPE_CUBE_UV
			#include <cube_uv_reflection_fragment>

			vec3 getSample( float theta, vec3 axis ) {

				float cosTheta = cos( theta );
				// Rodrigues' axis-angle rotation
				vec3 sampleDirection = vOutputDirection * cosTheta
					+ cross( axis, vOutputDirection ) * sin( theta )
					+ axis * dot( axis, vOutputDirection ) * ( 1.0 - cosTheta );

				return bilinearCubeUV( envMap, sampleDirection, mipInt );

			}

			void main() {

				vec3 axis = latitudinal ? poleAxis : cross( poleAxis, vOutputDirection );

				if ( all( equal( axis, vec3( 0.0 ) ) ) ) {

					axis = vec3( vOutputDirection.z, 0.0, - vOutputDirection.x );

				}

				axis = normalize( axis );

				gl_FragColor = vec4( 0.0, 0.0, 0.0, 1.0 );
				gl_FragColor.rgb += weights[ 0 ] * getSample( 0.0, axis );

				for ( int i = 1; i < n; i++ ) {

					if ( i >= samples ) {

						break;

					}

					float theta = dTheta * float( i );
					gl_FragColor.rgb += weights[ i ] * getSample( -1.0 * theta, axis );
					gl_FragColor.rgb += weights[ i ] * getSample( theta, axis );

				}

			}
		`,blending:0,depthTest:!1,depthWrite:!1})})(r,e,t)}return n}_compileMaterial(e){let t=new ze(this._lodPlanes[0],e);this._renderer.compile(t,jl)}_sceneToCubeUV(e,t,i,n){let r=new si(90,1,t,i),s=[1,-1,1,1,1,1],o=[1,1,1,-1,-1,-1],l=this._renderer,c=l.autoClear,h=l.toneMapping;l.getClearColor(qu),l.toneMapping=0,l.autoClear=!1;let u=new gt({name:"PMREM.Background",side:1,depthWrite:!1,depthTest:!1}),d=new ze(new ut,u),p=!1,m=e.background;m?m.isColor&&(u.color.copy(m),e.background=null,p=!0):(u.color.copy(qu),p=!0);for(let x=0;x<6;x++){let f=x%3;f===0?(r.up.set(0,s[x],0),r.lookAt(o[x],0,0)):f===1?(r.up.set(0,0,s[x]),r.lookAt(0,o[x],0)):(r.up.set(0,s[x],0),r.lookAt(0,0,o[x]));let v=this._cubeSize;Qs(n,f*v,x>2?v:0,v,v),l.setRenderTarget(n),p&&l.render(d,r),l.render(e,r)}d.geometry.dispose(),d.material.dispose(),l.toneMapping=h,l.autoClear=c,e.background=m}_textureToCubeUV(e,t){let i=this._renderer,n=e.mapping===ir||e.mapping===nr;n?(this._cubemapMaterial===null&&(this._cubemapMaterial=Xu()),this._cubemapMaterial.uniforms.flipEnvMap.value=e.isRenderTargetTexture===!1?-1:1):this._equirectMaterial===null&&(this._equirectMaterial=ju());let r=n?this._cubemapMaterial:this._equirectMaterial,s=new ze(this._lodPlanes[0],r);r.uniforms.envMap.value=e;let o=this._cubeSize;Qs(t,0,0,3*o,2*o),i.setRenderTarget(t),i.render(s,jl)}_applyPMREM(e){let t=this._renderer,i=t.autoClear;t.autoClear=!1;let n=this._lodPlanes.length;for(let r=1;r<n;r++){let s=Math.sqrt(this._sigmas[r]*this._sigmas[r]-this._sigmas[r-1]*this._sigmas[r-1]),o=Hu[(n-r-1)%Hu.length];this._blur(e,r-1,r,s,o)}t.autoClear=i}_blur(e,t,i,n,r){let s=this._pingPongRenderTarget;this._halfBlur(e,s,t,i,n,"latitudinal",r),this._halfBlur(s,e,i,i,n,"longitudinal",r)}_halfBlur(e,t,i,n,r,s,o){let l=this._renderer,c=this._blurMaterial;s!=="latitudinal"&&s!=="longitudinal"&&console.error("blur direction must be either latitudinal or longitudinal!");let h=new ze(this._lodPlanes[n],c),u=c.uniforms,d=this._sizeLods[i]-1,p=isFinite(r)?Math.PI/(2*d):2*Math.PI/39,m=r/p,x=isFinite(r)?1+Math.floor(3*m):Br;x>Br&&console.warn(`sigmaRadians, ${r}, is too large and will clip, as it requested ${x} samples when the maximum is set to 20`);let f=[],v=0;for(let y=0;y<Br;++y){let E=y/m,_=Math.exp(-E*E/2);f.push(_),y===0?v+=_:y<x&&(v+=2*_)}for(let y=0;y<f.length;y++)f[y]=f[y]/v;u.envMap.value=e.texture,u.samples.value=x,u.weights.value=f,u.latitudinal.value=s==="latitudinal",o&&(u.poleAxis.value=o);let{_lodMax:g}=this;u.dTheta.value=p,u.mipInt.value=g-i;let b=this._sizeLods[n];Qs(t,3*b*(n>g-4?n-g+4:0),4*(this._cubeSize-b),3*b,2*b),l.setRenderTarget(t),l.render(h,jl)}};function Wu(a,e,t){let i=new Yi(a,e,t);return i.texture.mapping=$o,i.texture.name="PMREM.cubeUv",i.scissorTest=!0,i}function Qs(a,e,t,i,n){a.viewport.set(e,t,i,n),a.scissor.set(e,t,i,n)}function ju(){return new Zt({name:"EquirectangularToCubeUV",uniforms:{envMap:{value:null}},vertexShader:Fh(),fragmentShader:`

			precision mediump float;
			precision mediump int;

			varying vec3 vOutputDirection;

			uniform sampler2D envMap;

			#include <common>

			void main() {

				vec3 outputDirection = normalize( vOutputDirection );
				vec2 uv = equirectUv( outputDirection );

				gl_FragColor = vec4( texture2D ( envMap, uv ).rgb, 1.0 );

			}
		`,blending:0,depthTest:!1,depthWrite:!1})}function Xu(){return new Zt({name:"CubemapToCubeUV",uniforms:{envMap:{value:null},flipEnvMap:{value:-1}},vertexShader:Fh(),fragmentShader:`

			precision mediump float;
			precision mediump int;

			uniform float flipEnvMap;

			varying vec3 vOutputDirection;

			uniform samplerCube envMap;

			void main() {

				gl_FragColor = textureCube( envMap, vec3( flipEnvMap * vOutputDirection.x, vOutputDirection.yz ) );

			}
		`,blending:0,depthTest:!1,depthWrite:!1})}function Fh(){return`

		precision mediump float;
		precision mediump int;

		attribute float faceIndex;

		varying vec3 vOutputDirection;

		// RH coordinate system; PMREM face-indexing convention
		vec3 getDirection( vec2 uv, float face ) {

			uv = 2.0 * uv - 1.0;

			vec3 direction = vec3( uv, 1.0 );

			if ( face == 0.0 ) {

				direction = direction.zyx; // ( 1, v, u ) pos x

			} else if ( face == 1.0 ) {

				direction = direction.xzy;
				direction.xz *= -1.0; // ( -u, 1, -v ) pos y

			} else if ( face == 2.0 ) {

				direction.x *= -1.0; // ( -u, v, 1 ) pos z

			} else if ( face == 3.0 ) {

				direction = direction.zyx;
				direction.xz *= -1.0; // ( -1, v, -u ) neg x

			} else if ( face == 4.0 ) {

				direction = direction.xzy;
				direction.xy *= -1.0; // ( -u, -1, v ) neg y

			} else if ( face == 5.0 ) {

				direction.z *= -1.0; // ( u, v, -1 ) neg z

			}

			return direction;

		}

		void main() {

			vOutputDirection = getDirection( uv, faceIndex );
			gl_Position = vec4( position, 1.0 );

		}
	`}function sm(a){let e=new WeakMap,t=null;function i(n){let r=n.target;r.removeEventListener("dispose",i);let s=e.get(r);s!==void 0&&(e.delete(r),s.dispose())}return{get:function(n){if(n&&n.isTexture){let r=n.mapping,s=r===cc||r===hc,o=r===ir||r===nr;if(s||o){let l=e.get(n),c=l!==void 0?l.texture.pmremVersion:0;if(n.isRenderTargetTexture&&n.pmremVersion!==c)return t===null&&(t=new Wn(a)),l=s?t.fromEquirectangular(n,l):t.fromCubemap(n,l),l.texture.pmremVersion=n.pmremVersion,e.set(n,l),l.texture;if(l!==void 0)return l.texture;{let h=n.image;return s&&h&&h.height>0||o&&h&&(function(u){let d=0,p=6;for(let m=0;m<p;m++)u[m]!==void 0&&d++;return d===p})(h)?(t===null&&(t=new Wn(a)),l=s?t.fromEquirectangular(n):t.fromCubemap(n),l.texture.pmremVersion=n.pmremVersion,e.set(n,l),n.addEventListener("dispose",i),l.texture):null}}}return n},dispose:function(){e=new WeakMap,t!==null&&(t.dispose(),t=null)}}}function om(a){let e={};function t(i){if(e[i]!==void 0)return e[i];let n;switch(i){case"WEBGL_depth_texture":n=a.getExtension("WEBGL_depth_texture")||a.getExtension("MOZ_WEBGL_depth_texture")||a.getExtension("WEBKIT_WEBGL_depth_texture");break;case"EXT_texture_filter_anisotropic":n=a.getExtension("EXT_texture_filter_anisotropic")||a.getExtension("MOZ_EXT_texture_filter_anisotropic")||a.getExtension("WEBKIT_EXT_texture_filter_anisotropic");break;case"WEBGL_compressed_texture_s3tc":n=a.getExtension("WEBGL_compressed_texture_s3tc")||a.getExtension("MOZ_WEBGL_compressed_texture_s3tc")||a.getExtension("WEBKIT_WEBGL_compressed_texture_s3tc");break;case"WEBGL_compressed_texture_pvrtc":n=a.getExtension("WEBGL_compressed_texture_pvrtc")||a.getExtension("WEBKIT_WEBGL_compressed_texture_pvrtc");break;default:n=a.getExtension(i)}return e[i]=n,n}return{has:function(i){return t(i)!==null},init:function(){t("EXT_color_buffer_float"),t("WEBGL_clip_cull_distance"),t("OES_texture_float_linear"),t("EXT_color_buffer_half_float"),t("WEBGL_multisampled_render_to_texture"),t("WEBGL_render_shared_exponent")},get:function(i){let n=t(i);return n===null&&Kr("THREE.WebGLRenderer: "+i+" extension not supported."),n}}}function lm(a,e,t,i){let n={},r=new WeakMap;function s(l){let c=l.target;c.index!==null&&e.remove(c.index);for(let u in c.attributes)e.remove(c.attributes[u]);for(let u in c.morphAttributes){let d=c.morphAttributes[u];for(let p=0,m=d.length;p<m;p++)e.remove(d[p])}c.removeEventListener("dispose",s),delete n[c.id];let h=r.get(c);h&&(e.remove(h),r.delete(c)),i.releaseStatesOfGeometry(c),c.isInstancedBufferGeometry===!0&&delete c._maxInstanceCount,t.memory.geometries--}function o(l){let c=[],h=l.index,u=l.attributes.position,d=0;if(h!==null){let x=h.array;d=h.version;for(let f=0,v=x.length;f<v;f+=3){let g=x[f+0],b=x[f+1],y=x[f+2];c.push(g,b,b,y,y,g)}}else{if(u===void 0)return;{let x=u.array;d=u.version;for(let f=0,v=x.length/3-1;f<v;f+=3){let g=f+0,b=f+1,y=f+2;c.push(g,b,b,y,y,g)}}}let p=new(Wd(c)?Ro:Ao)(c,1);p.version=d;let m=r.get(l);m&&e.remove(m),r.set(l,p)}return{get:function(l,c){return n[c.id]===!0||(c.addEventListener("dispose",s),n[c.id]=!0,t.memory.geometries++),c},update:function(l){let c=l.attributes;for(let u in c)e.update(c[u],a.ARRAY_BUFFER);let h=l.morphAttributes;for(let u in h){let d=h[u];for(let p=0,m=d.length;p<m;p++)e.update(d[p],a.ARRAY_BUFFER)}},getWireframeAttribute:function(l){let c=r.get(l);if(c){let h=l.index;h!==null&&c.version<h.version&&o(l)}else o(l);return r.get(l)}}}function cm(a,e,t){let i,n,r;function s(o,l,c){c!==0&&(a.drawElementsInstanced(i,l,n,o*r,c),t.update(l,i,c))}this.setMode=function(o){i=o},this.setIndex=function(o){n=o.type,r=o.bytesPerElement},this.render=function(o,l){a.drawElements(i,l,n,o*r),t.update(l,i,1)},this.renderInstances=s,this.renderMultiDraw=function(o,l,c){if(c===0)return;e.get("WEBGL_multi_draw").multiDrawElementsWEBGL(i,l,0,n,o,0,c);let h=0;for(let u=0;u<c;u++)h+=l[u];t.update(h,i,1)},this.renderMultiDrawInstances=function(o,l,c,h){if(c===0)return;let u=e.get("WEBGL_multi_draw");if(u===null)for(let d=0;d<o.length;d++)s(o[d]/r,l[d],h[d]);else{u.multiDrawElementsInstancedWEBGL(i,l,0,n,o,0,h,0,c);let d=0;for(let p=0;p<c;p++)d+=l[p]*h[p];t.update(d,i,1)}}}function hm(a){let e={frame:0,calls:0,triangles:0,points:0,lines:0};return{memory:{geometries:0,textures:0},render:e,programs:null,autoReset:!0,reset:function(){e.calls=0,e.triangles=0,e.points=0,e.lines=0},update:function(t,i,n){switch(e.calls++,i){case a.TRIANGLES:e.triangles+=n*(t/3);break;case a.LINES:e.lines+=n*(t/2);break;case a.LINE_STRIP:e.lines+=n*(t-1);break;case a.LINE_LOOP:e.lines+=n*t;break;case a.POINTS:e.points+=n*t;break;default:console.error("THREE.WebGLInfo: Unknown draw mode:",i)}}}}function um(a,e,t){let i=new WeakMap,n=new yt;return{update:function(r,s,o){let l=r.morphTargetInfluences,c=s.morphAttributes.position||s.morphAttributes.normal||s.morphAttributes.color,h=c!==void 0?c.length:0,u=i.get(s);if(u===void 0||u.count!==h){let D=function(){_.dispose(),i.delete(s),s.removeEventListener("dispose",D)};u!==void 0&&u.texture.dispose();let d=s.morphAttributes.position!==void 0,p=s.morphAttributes.normal!==void 0,m=s.morphAttributes.color!==void 0,x=s.morphAttributes.position||[],f=s.morphAttributes.normal||[],v=s.morphAttributes.color||[],g=0;d===!0&&(g=1),p===!0&&(g=2),m===!0&&(g=3);let b=s.attributes.position.count*g,y=1;b>e.maxTextureSize&&(y=Math.ceil(b/e.maxTextureSize),b=e.maxTextureSize);let E=new Float32Array(b*y*4*h),_=new wo(E,b,y,h);_.type=an,_.needsUpdate=!0;let k=4*g;for(let z=0;z<h;z++){let O=x[z],B=f[z],G=v[z],$=b*y*4*z;for(let H=0;H<O.count;H++){let W=H*k;d===!0&&(n.fromBufferAttribute(O,H),E[$+W+0]=n.x,E[$+W+1]=n.y,E[$+W+2]=n.z,E[$+W+3]=0),p===!0&&(n.fromBufferAttribute(B,H),E[$+W+4]=n.x,E[$+W+5]=n.y,E[$+W+6]=n.z,E[$+W+7]=0),m===!0&&(n.fromBufferAttribute(G,H),E[$+W+8]=n.x,E[$+W+9]=n.y,E[$+W+10]=n.z,E[$+W+11]=G.itemSize===4?n.w:1)}}u={count:h,texture:_,size:new fe(b,y)},i.set(s,u),s.addEventListener("dispose",D)}if(r.isInstancedMesh===!0&&r.morphTexture!==null)o.getUniforms().setValue(a,"morphTexture",r.morphTexture,t);else{let d=0;for(let m=0;m<l.length;m++)d+=l[m];let p=s.morphTargetsRelative?1:1-d;o.getUniforms().setValue(a,"morphTargetBaseInfluence",p),o.getUniforms().setValue(a,"morphTargetInfluences",l)}o.getUniforms().setValue(a,"morphTargetsTexture",u.texture,t),o.getUniforms().setValue(a,"morphTargetsTextureSize",u.size)}}}function dm(a,e,t,i){let n=new WeakMap;function r(s){let o=s.target;o.removeEventListener("dispose",r),t.remove(o.instanceMatrix),o.instanceColor!==null&&t.remove(o.instanceColor)}return{update:function(s){let o=i.render.frame,l=s.geometry,c=e.get(s,l);if(n.get(c)!==o&&(e.update(c),n.set(c,o)),s.isInstancedMesh&&(s.hasEventListener("dispose",r)===!1&&s.addEventListener("dispose",r),n.get(s)!==o&&(t.update(s.instanceMatrix,a.ARRAY_BUFFER),s.instanceColor!==null&&t.update(s.instanceColor,a.ARRAY_BUFFER),n.set(s,o))),s.isSkinnedMesh){let h=s.skeleton;n.get(h)!==o&&(h.update(),n.set(h,o))}return c},dispose:function(){n=new WeakMap}}}var ko=class extends gi{constructor(e,t,i,n,r,s,o,l,c,h=1026){if(h!==is&&h!==rr)throw new Error("DepthTexture format must be either THREE.DepthFormat or THREE.DepthStencilFormat");i===void 0&&h===is&&(i=ua),i===void 0&&h===rr&&(i=ar),super(null,n,r,s,o,l,h,i,c),this.isDepthTexture=!0,this.image={width:e,height:t},this.magFilter=o!==void 0?o:ji,this.minFilter=l!==void 0?l:ji,this.flipY=!1,this.generateMipmaps=!1,this.compareFunction=null}copy(e){return super.copy(e),this.compareFunction=e.compareFunction,this}toJSON(e){let t=super.toJSON(e);return this.compareFunction!==null&&(t.compareFunction=this.compareFunction),t}},Kd=new gi,Yu=new ko(1,1),$d=new wo,Jd=new qc,Zd=new Co,Ku=[],$u=[],Ju=new Float32Array(16),Zu=new Float32Array(9),Qu=new Float32Array(4);function _r(a,e,t){let i=a[0];if(i<=0||i>0)return a;let n=e*t,r=Ku[n];if(r===void 0&&(r=new Float32Array(n),Ku[n]=r),e!==0){i.toArray(r,0);for(let s=1,o=0;s!==e;++s)o+=t,a[s].toArray(r,o)}return r}function Qt(a,e){if(a.length!==e.length)return!1;for(let t=0,i=a.length;t<i;t++)if(a[t]!==e[t])return!1;return!0}function ei(a,e){for(let t=0,i=e.length;t<i;t++)a[t]=e[t]}function Qo(a,e){let t=$u[e];t===void 0&&(t=new Int32Array(e),$u[e]=t);for(let i=0;i!==e;++i)t[i]=a.allocateTextureUnit();return t}function pm(a,e){let t=this.cache;t[0]!==e&&(a.uniform1f(this.addr,e),t[0]=e)}function fm(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y||(a.uniform2f(this.addr,e.x,e.y),t[0]=e.x,t[1]=e.y);else{if(Qt(t,e))return;a.uniform2fv(this.addr,e),ei(t,e)}}function mm(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z||(a.uniform3f(this.addr,e.x,e.y,e.z),t[0]=e.x,t[1]=e.y,t[2]=e.z);else if(e.r!==void 0)t[0]===e.r&&t[1]===e.g&&t[2]===e.b||(a.uniform3f(this.addr,e.r,e.g,e.b),t[0]=e.r,t[1]=e.g,t[2]=e.b);else{if(Qt(t,e))return;a.uniform3fv(this.addr,e),ei(t,e)}}function gm(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z&&t[3]===e.w||(a.uniform4f(this.addr,e.x,e.y,e.z,e.w),t[0]=e.x,t[1]=e.y,t[2]=e.z,t[3]=e.w);else{if(Qt(t,e))return;a.uniform4fv(this.addr,e),ei(t,e)}}function vm(a,e){let t=this.cache,i=e.elements;if(i===void 0){if(Qt(t,e))return;a.uniformMatrix2fv(this.addr,!1,e),ei(t,e)}else{if(Qt(t,i))return;Qu.set(i),a.uniformMatrix2fv(this.addr,!1,Qu),ei(t,i)}}function bm(a,e){let t=this.cache,i=e.elements;if(i===void 0){if(Qt(t,e))return;a.uniformMatrix3fv(this.addr,!1,e),ei(t,e)}else{if(Qt(t,i))return;Zu.set(i),a.uniformMatrix3fv(this.addr,!1,Zu),ei(t,i)}}function xm(a,e){let t=this.cache,i=e.elements;if(i===void 0){if(Qt(t,e))return;a.uniformMatrix4fv(this.addr,!1,e),ei(t,e)}else{if(Qt(t,i))return;Ju.set(i),a.uniformMatrix4fv(this.addr,!1,Ju),ei(t,i)}}function ym(a,e){let t=this.cache;t[0]!==e&&(a.uniform1i(this.addr,e),t[0]=e)}function _m(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y||(a.uniform2i(this.addr,e.x,e.y),t[0]=e.x,t[1]=e.y);else{if(Qt(t,e))return;a.uniform2iv(this.addr,e),ei(t,e)}}function Mm(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z||(a.uniform3i(this.addr,e.x,e.y,e.z),t[0]=e.x,t[1]=e.y,t[2]=e.z);else{if(Qt(t,e))return;a.uniform3iv(this.addr,e),ei(t,e)}}function Sm(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z&&t[3]===e.w||(a.uniform4i(this.addr,e.x,e.y,e.z,e.w),t[0]=e.x,t[1]=e.y,t[2]=e.z,t[3]=e.w);else{if(Qt(t,e))return;a.uniform4iv(this.addr,e),ei(t,e)}}function Tm(a,e){let t=this.cache;t[0]!==e&&(a.uniform1ui(this.addr,e),t[0]=e)}function wm(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y||(a.uniform2ui(this.addr,e.x,e.y),t[0]=e.x,t[1]=e.y);else{if(Qt(t,e))return;a.uniform2uiv(this.addr,e),ei(t,e)}}function Em(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z||(a.uniform3ui(this.addr,e.x,e.y,e.z),t[0]=e.x,t[1]=e.y,t[2]=e.z);else{if(Qt(t,e))return;a.uniform3uiv(this.addr,e),ei(t,e)}}function Am(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z&&t[3]===e.w||(a.uniform4ui(this.addr,e.x,e.y,e.z,e.w),t[0]=e.x,t[1]=e.y,t[2]=e.z,t[3]=e.w);else{if(Qt(t,e))return;a.uniform4uiv(this.addr,e),ei(t,e)}}function Rm(a,e,t){let i=this.cache,n=t.allocateTextureUnit(),r;i[0]!==n&&(a.uniform1i(this.addr,n),i[0]=n),this.type===a.SAMPLER_2D_SHADOW?(Yu.compareFunction=515,r=Yu):r=Kd,t.setTexture2D(e||r,n)}function Cm(a,e,t){let i=this.cache,n=t.allocateTextureUnit();i[0]!==n&&(a.uniform1i(this.addr,n),i[0]=n),t.setTexture3D(e||Jd,n)}function km(a,e,t){let i=this.cache,n=t.allocateTextureUnit();i[0]!==n&&(a.uniform1i(this.addr,n),i[0]=n),t.setTextureCube(e||Zd,n)}function Pm(a,e,t){let i=this.cache,n=t.allocateTextureUnit();i[0]!==n&&(a.uniform1i(this.addr,n),i[0]=n),t.setTexture2DArray(e||$d,n)}function Lm(a,e){a.uniform1fv(this.addr,e)}function Im(a,e){let t=_r(e,this.size,2);a.uniform2fv(this.addr,t)}function Dm(a,e){let t=_r(e,this.size,3);a.uniform3fv(this.addr,t)}function Um(a,e){let t=_r(e,this.size,4);a.uniform4fv(this.addr,t)}function zm(a,e){let t=_r(e,this.size,4);a.uniformMatrix2fv(this.addr,!1,t)}function Nm(a,e){let t=_r(e,this.size,9);a.uniformMatrix3fv(this.addr,!1,t)}function Fm(a,e){let t=_r(e,this.size,16);a.uniformMatrix4fv(this.addr,!1,t)}function Om(a,e){a.uniform1iv(this.addr,e)}function Bm(a,e){a.uniform2iv(this.addr,e)}function Gm(a,e){a.uniform3iv(this.addr,e)}function Vm(a,e){a.uniform4iv(this.addr,e)}function qm(a,e){a.uniform1uiv(this.addr,e)}function Hm(a,e){a.uniform2uiv(this.addr,e)}function Wm(a,e){a.uniform3uiv(this.addr,e)}function jm(a,e){a.uniform4uiv(this.addr,e)}function Xm(a,e,t){let i=this.cache,n=e.length,r=Qo(t,n);Qt(i,r)||(a.uniform1iv(this.addr,r),ei(i,r));for(let s=0;s!==n;++s)t.setTexture2D(e[s]||Kd,r[s])}function Ym(a,e,t){let i=this.cache,n=e.length,r=Qo(t,n);Qt(i,r)||(a.uniform1iv(this.addr,r),ei(i,r));for(let s=0;s!==n;++s)t.setTexture3D(e[s]||Jd,r[s])}function Km(a,e,t){let i=this.cache,n=e.length,r=Qo(t,n);Qt(i,r)||(a.uniform1iv(this.addr,r),ei(i,r));for(let s=0;s!==n;++s)t.setTextureCube(e[s]||Zd,r[s])}function $m(a,e,t){let i=this.cache,n=e.length,r=Qo(t,n);Qt(i,r)||(a.uniform1iv(this.addr,r),ei(i,r));for(let s=0;s!==n;++s)t.setTexture2DArray(e[s]||$d,r[s])}var jc=class{constructor(e,t,i){this.id=e,this.addr=i,this.cache=[],this.type=t.type,this.setValue=(function(n){switch(n){case 5126:return pm;case 35664:return fm;case 35665:return mm;case 35666:return gm;case 35674:return vm;case 35675:return bm;case 35676:return xm;case 5124:case 35670:return ym;case 35667:case 35671:return _m;case 35668:case 35672:return Mm;case 35669:case 35673:return Sm;case 5125:return Tm;case 36294:return wm;case 36295:return Em;case 36296:return Am;case 35678:case 36198:case 36298:case 36306:case 35682:return Rm;case 35679:case 36299:case 36307:return Cm;case 35680:case 36300:case 36308:case 36293:return km;case 36289:case 36303:case 36311:case 36292:return Pm}})(t.type)}},Xc=class{constructor(e,t,i){this.id=e,this.addr=i,this.cache=[],this.type=t.type,this.size=t.size,this.setValue=(function(n){switch(n){case 5126:return Lm;case 35664:return Im;case 35665:return Dm;case 35666:return Um;case 35674:return zm;case 35675:return Nm;case 35676:return Fm;case 5124:case 35670:return Om;case 35667:case 35671:return Bm;case 35668:case 35672:return Gm;case 35669:case 35673:return Vm;case 5125:return qm;case 36294:return Hm;case 36295:return Wm;case 36296:return jm;case 35678:case 36198:case 36298:case 36306:case 35682:return Xm;case 35679:case 36299:case 36307:return Ym;case 35680:case 36300:case 36308:case 36293:return Km;case 36289:case 36303:case 36311:case 36292:return $m}})(t.type)}},Yc=class{constructor(e){this.id=e,this.seq=[],this.map={}}setValue(e,t,i){let n=this.seq;for(let r=0,s=n.length;r!==s;++r){let o=n[r];o.setValue(e,t[o.id],i)}}},Jl=/(\w+)(\])?(\[|\.)?/g;function ed(a,e){a.seq.push(e),a.map[e.id]=e}function Jm(a,e,t){let i=a.name,n=i.length;for(Jl.lastIndex=0;;){let r=Jl.exec(i),s=Jl.lastIndex,o=r[1],l=r[2]==="]",c=r[3];if(l&&(o|=0),c===void 0||c==="["&&s+2===n){ed(t,c===void 0?new jc(o,a,e):new Xc(o,a,e));break}{let h=t.map[o];h===void 0&&(h=new Yc(o),ed(t,h)),t=h}}}var tr=class{constructor(e,t){this.seq=[],this.map={};let i=e.getProgramParameter(t,e.ACTIVE_UNIFORMS);for(let n=0;n<i;++n){let r=e.getActiveUniform(t,n);Jm(r,e.getUniformLocation(t,r.name),this)}}setValue(e,t,i,n){let r=this.map[t];r!==void 0&&r.setValue(e,i,n)}setOptional(e,t,i){let n=t[i];n!==void 0&&this.setValue(e,i,n)}static upload(e,t,i,n){for(let r=0,s=t.length;r!==s;++r){let o=t[r],l=i[o.id];l.needsUpdate!==!1&&o.setValue(e,l.value,n)}}static seqWithValue(e,t){let i=[];for(let n=0,r=e.length;n!==r;++n){let s=e[n];s.id in t&&i.push(s)}return i}};function td(a,e,t){let i=a.createShader(e);return a.shaderSource(i,t),a.compileShader(i),i}var Zm=0,id=new it;function nd(a,e,t){let i=a.getShaderParameter(e,a.COMPILE_STATUS),n=a.getShaderInfoLog(e).trim();if(i&&n==="")return"";let r=/ERROR: 0:(\d+)/.exec(n);if(r){let s=parseInt(r[1]);return t.toUpperCase()+`

`+n+`

`+(function(o,l){let c=o.split(`
`),h=[],u=Math.max(l-6,0),d=Math.min(l+6,c.length);for(let p=u;p<d;p++){let m=p+1;h.push(`${m===l?">":" "} ${m}: ${c[p]}`)}return h.join(`
`)})(a.getShaderSource(e),s)}return n}function Qm(a,e){let t=(function(i){vt._getMatrix(id,vt.workingColorSpace,i);let n=`mat3( ${id.elements.map((r=>r.toFixed(4)))} )`;switch(vt.getTransfer(i)){case Zo:return[n,"LinearTransferOETF"];case Tt:return[n,"sRGBTransferOETF"];default:return console.warn("THREE.WebGLProgram: Unsupported color space: ",i),[n,"LinearTransferOETF"]}})(e);return[`vec4 ${a}( vec4 value ) {`,`	return ${t[1]}( vec4( value.rgb * ${t[0]}, value.a ) );`,"}"].join(`
`)}function eg(a,e){let t;switch(e){case 1:t="Linear";break;case 2:t="Reinhard";break;case 3:t="Cineon";break;case 4:t="ACESFilmic";break;case 6:t="AgX";break;case 7:t="Neutral";break;case 5:t="Custom";break;default:console.warn("THREE.WebGLProgram: Unsupported toneMapping:",e),t="Linear"}return"vec3 "+a+"( vec3 color ) { return "+t+"ToneMapping( color ); }"}var eo=new R;function tg(){return vt.getLuminanceCoefficients(eo),["float luminance( const in vec3 rgb ) {",`	const vec3 weights = vec3( ${eo.x.toFixed(4)}, ${eo.y.toFixed(4)}, ${eo.z.toFixed(4)} );`,"	return dot( weights, rgb );","}"].join(`
`)}function Gr(a){return a!==""}function ad(a,e){let t=e.numSpotLightShadows+e.numSpotLightMaps-e.numSpotLightShadowsWithMaps;return a.replace(/NUM_DIR_LIGHTS/g,e.numDirLights).replace(/NUM_SPOT_LIGHTS/g,e.numSpotLights).replace(/NUM_SPOT_LIGHT_MAPS/g,e.numSpotLightMaps).replace(/NUM_SPOT_LIGHT_COORDS/g,t).replace(/NUM_RECT_AREA_LIGHTS/g,e.numRectAreaLights).replace(/NUM_POINT_LIGHTS/g,e.numPointLights).replace(/NUM_HEMI_LIGHTS/g,e.numHemiLights).replace(/NUM_DIR_LIGHT_SHADOWS/g,e.numDirLightShadows).replace(/NUM_SPOT_LIGHT_SHADOWS_WITH_MAPS/g,e.numSpotLightShadowsWithMaps).replace(/NUM_SPOT_LIGHT_SHADOWS/g,e.numSpotLightShadows).replace(/NUM_POINT_LIGHT_SHADOWS/g,e.numPointLightShadows)}function rd(a,e){return a.replace(/NUM_CLIPPING_PLANES/g,e.numClippingPlanes).replace(/UNION_CLIPPING_PLANES/g,e.numClippingPlanes-e.numClipIntersection)}var ig=/^[ \t]*#include +<([\w\d./]+)>/gm;function Kc(a){return a.replace(ig,ag)}var ng=new Map;function ag(a,e){let t=Qe[e];if(t===void 0){let i=ng.get(e);if(i===void 0)throw new Error("Can not resolve #include <"+e+">");t=Qe[i],console.warn('THREE.WebGLRenderer: Shader chunk "%s" has been deprecated. Use "%s" instead.',e,i)}return Kc(t)}var rg=/#pragma unroll_loop_start\s+for\s*\(\s*int\s+i\s*=\s*(\d+)\s*;\s*i\s*<\s*(\d+)\s*;\s*i\s*\+\+\s*\)\s*{([\s\S]+?)}\s+#pragma unroll_loop_end/g;function sd(a){return a.replace(rg,sg)}function sg(a,e,t,i){let n="";for(let r=parseInt(e);r<parseInt(t);r++)n+=i.replace(/\[\s*i\s*\]/g,"[ "+r+" ]").replace(/UNROLLED_LOOP_INDEX/g,r);return n}function od(a){let e=`precision ${a.precision} float;
	precision ${a.precision} int;
	precision ${a.precision} sampler2D;
	precision ${a.precision} samplerCube;
	precision ${a.precision} sampler3D;
	precision ${a.precision} sampler2DArray;
	precision ${a.precision} sampler2DShadow;
	precision ${a.precision} samplerCubeShadow;
	precision ${a.precision} sampler2DArrayShadow;
	precision ${a.precision} isampler2D;
	precision ${a.precision} isampler3D;
	precision ${a.precision} isamplerCube;
	precision ${a.precision} isampler2DArray;
	precision ${a.precision} usampler2D;
	precision ${a.precision} usampler3D;
	precision ${a.precision} usamplerCube;
	precision ${a.precision} usampler2DArray;
	`;return a.precision==="highp"?e+=`
#define HIGH_PRECISION`:a.precision==="mediump"?e+=`
#define MEDIUM_PRECISION`:a.precision==="lowp"&&(e+=`
#define LOW_PRECISION`),e}function og(a,e,t,i){let n=a.getContext(),r=t.defines,s=t.vertexShader,o=t.fragmentShader,l=(function(B){let G="SHADOWMAP_TYPE_BASIC";return B.shadowMapType===1?G="SHADOWMAP_TYPE_PCF":B.shadowMapType===2?G="SHADOWMAP_TYPE_PCF_SOFT":B.shadowMapType===3&&(G="SHADOWMAP_TYPE_VSM"),G})(t),c=(function(B){let G="ENVMAP_TYPE_CUBE";if(B.envMap)switch(B.envMapMode){case ir:case nr:G="ENVMAP_TYPE_CUBE";break;case $o:G="ENVMAP_TYPE_CUBE_UV"}return G})(t),h=(function(B){let G="ENVMAP_MODE_REFLECTION";return B.envMap&&B.envMapMode===nr&&(G="ENVMAP_MODE_REFRACTION"),G})(t),u=(function(B){let G="ENVMAP_BLENDING_NONE";if(B.envMap)switch(B.combine){case 0:G="ENVMAP_BLENDING_MULTIPLY";break;case 1:G="ENVMAP_BLENDING_MIX";break;case 2:G="ENVMAP_BLENDING_ADD"}return G})(t),d=(function(B){let G=B.envMapCubeUVHeight;if(G===null)return null;let $=Math.log2(G)-2,H=1/G;return{texelWidth:1/(3*Math.max(Math.pow(2,$),112)),texelHeight:H,maxMip:$}})(t),p=(function(B){return[B.extensionClipCullDistance?"#extension GL_ANGLE_clip_cull_distance : require":"",B.extensionMultiDraw?"#extension GL_ANGLE_multi_draw : require":""].filter(Gr).join(`
`)})(t),m=(function(B){let G=[];for(let $ in B){let H=B[$];H!==!1&&G.push("#define "+$+" "+H)}return G.join(`
`)})(r),x=n.createProgram(),f,v,g=t.glslVersion?"#version "+t.glslVersion+`
`:"";t.isRawShaderMaterial?(f=["#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,m].filter(Gr).join(`
`),f.length>0&&(f+=`
`),v=["#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,m].filter(Gr).join(`
`),v.length>0&&(v+=`
`)):(f=[od(t),"#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,m,t.extensionClipCullDistance?"#define USE_CLIP_DISTANCE":"",t.batching?"#define USE_BATCHING":"",t.batchingColor?"#define USE_BATCHING_COLOR":"",t.instancing?"#define USE_INSTANCING":"",t.instancingColor?"#define USE_INSTANCING_COLOR":"",t.instancingMorph?"#define USE_INSTANCING_MORPH":"",t.useFog&&t.fog?"#define USE_FOG":"",t.useFog&&t.fogExp2?"#define FOG_EXP2":"",t.map?"#define USE_MAP":"",t.envMap?"#define USE_ENVMAP":"",t.envMap?"#define "+h:"",t.lightMap?"#define USE_LIGHTMAP":"",t.aoMap?"#define USE_AOMAP":"",t.bumpMap?"#define USE_BUMPMAP":"",t.normalMap?"#define USE_NORMALMAP":"",t.normalMapObjectSpace?"#define USE_NORMALMAP_OBJECTSPACE":"",t.normalMapTangentSpace?"#define USE_NORMALMAP_TANGENTSPACE":"",t.displacementMap?"#define USE_DISPLACEMENTMAP":"",t.emissiveMap?"#define USE_EMISSIVEMAP":"",t.anisotropy?"#define USE_ANISOTROPY":"",t.anisotropyMap?"#define USE_ANISOTROPYMAP":"",t.clearcoatMap?"#define USE_CLEARCOATMAP":"",t.clearcoatRoughnessMap?"#define USE_CLEARCOAT_ROUGHNESSMAP":"",t.clearcoatNormalMap?"#define USE_CLEARCOAT_NORMALMAP":"",t.iridescenceMap?"#define USE_IRIDESCENCEMAP":"",t.iridescenceThicknessMap?"#define USE_IRIDESCENCE_THICKNESSMAP":"",t.specularMap?"#define USE_SPECULARMAP":"",t.specularColorMap?"#define USE_SPECULAR_COLORMAP":"",t.specularIntensityMap?"#define USE_SPECULAR_INTENSITYMAP":"",t.roughnessMap?"#define USE_ROUGHNESSMAP":"",t.metalnessMap?"#define USE_METALNESSMAP":"",t.alphaMap?"#define USE_ALPHAMAP":"",t.alphaHash?"#define USE_ALPHAHASH":"",t.transmission?"#define USE_TRANSMISSION":"",t.transmissionMap?"#define USE_TRANSMISSIONMAP":"",t.thicknessMap?"#define USE_THICKNESSMAP":"",t.sheenColorMap?"#define USE_SHEEN_COLORMAP":"",t.sheenRoughnessMap?"#define USE_SHEEN_ROUGHNESSMAP":"",t.mapUv?"#define MAP_UV "+t.mapUv:"",t.alphaMapUv?"#define ALPHAMAP_UV "+t.alphaMapUv:"",t.lightMapUv?"#define LIGHTMAP_UV "+t.lightMapUv:"",t.aoMapUv?"#define AOMAP_UV "+t.aoMapUv:"",t.emissiveMapUv?"#define EMISSIVEMAP_UV "+t.emissiveMapUv:"",t.bumpMapUv?"#define BUMPMAP_UV "+t.bumpMapUv:"",t.normalMapUv?"#define NORMALMAP_UV "+t.normalMapUv:"",t.displacementMapUv?"#define DISPLACEMENTMAP_UV "+t.displacementMapUv:"",t.metalnessMapUv?"#define METALNESSMAP_UV "+t.metalnessMapUv:"",t.roughnessMapUv?"#define ROUGHNESSMAP_UV "+t.roughnessMapUv:"",t.anisotropyMapUv?"#define ANISOTROPYMAP_UV "+t.anisotropyMapUv:"",t.clearcoatMapUv?"#define CLEARCOATMAP_UV "+t.clearcoatMapUv:"",t.clearcoatNormalMapUv?"#define CLEARCOAT_NORMALMAP_UV "+t.clearcoatNormalMapUv:"",t.clearcoatRoughnessMapUv?"#define CLEARCOAT_ROUGHNESSMAP_UV "+t.clearcoatRoughnessMapUv:"",t.iridescenceMapUv?"#define IRIDESCENCEMAP_UV "+t.iridescenceMapUv:"",t.iridescenceThicknessMapUv?"#define IRIDESCENCE_THICKNESSMAP_UV "+t.iridescenceThicknessMapUv:"",t.sheenColorMapUv?"#define SHEEN_COLORMAP_UV "+t.sheenColorMapUv:"",t.sheenRoughnessMapUv?"#define SHEEN_ROUGHNESSMAP_UV "+t.sheenRoughnessMapUv:"",t.specularMapUv?"#define SPECULARMAP_UV "+t.specularMapUv:"",t.specularColorMapUv?"#define SPECULAR_COLORMAP_UV "+t.specularColorMapUv:"",t.specularIntensityMapUv?"#define SPECULAR_INTENSITYMAP_UV "+t.specularIntensityMapUv:"",t.transmissionMapUv?"#define TRANSMISSIONMAP_UV "+t.transmissionMapUv:"",t.thicknessMapUv?"#define THICKNESSMAP_UV "+t.thicknessMapUv:"",t.vertexTangents&&t.flatShading===!1?"#define USE_TANGENT":"",t.vertexColors?"#define USE_COLOR":"",t.vertexAlphas?"#define USE_COLOR_ALPHA":"",t.vertexUv1s?"#define USE_UV1":"",t.vertexUv2s?"#define USE_UV2":"",t.vertexUv3s?"#define USE_UV3":"",t.pointsUvs?"#define USE_POINTS_UV":"",t.flatShading?"#define FLAT_SHADED":"",t.skinning?"#define USE_SKINNING":"",t.morphTargets?"#define USE_MORPHTARGETS":"",t.morphNormals&&t.flatShading===!1?"#define USE_MORPHNORMALS":"",t.morphColors?"#define USE_MORPHCOLORS":"",t.morphTargetsCount>0?"#define MORPHTARGETS_TEXTURE_STRIDE "+t.morphTextureStride:"",t.morphTargetsCount>0?"#define MORPHTARGETS_COUNT "+t.morphTargetsCount:"",t.doubleSided?"#define DOUBLE_SIDED":"",t.flipSided?"#define FLIP_SIDED":"",t.shadowMapEnabled?"#define USE_SHADOWMAP":"",t.shadowMapEnabled?"#define "+l:"",t.sizeAttenuation?"#define USE_SIZEATTENUATION":"",t.numLightProbes>0?"#define USE_LIGHT_PROBES":"",t.logarithmicDepthBuffer?"#define USE_LOGDEPTHBUF":"",t.reverseDepthBuffer?"#define USE_REVERSEDEPTHBUF":"","uniform mat4 modelMatrix;","uniform mat4 modelViewMatrix;","uniform mat4 projectionMatrix;","uniform mat4 viewMatrix;","uniform mat3 normalMatrix;","uniform vec3 cameraPosition;","uniform bool isOrthographic;","#ifdef USE_INSTANCING","	attribute mat4 instanceMatrix;","#endif","#ifdef USE_INSTANCING_COLOR","	attribute vec3 instanceColor;","#endif","#ifdef USE_INSTANCING_MORPH","	uniform sampler2D morphTexture;","#endif","attribute vec3 position;","attribute vec3 normal;","attribute vec2 uv;","#ifdef USE_UV1","	attribute vec2 uv1;","#endif","#ifdef USE_UV2","	attribute vec2 uv2;","#endif","#ifdef USE_UV3","	attribute vec2 uv3;","#endif","#ifdef USE_TANGENT","	attribute vec4 tangent;","#endif","#if defined( USE_COLOR_ALPHA )","	attribute vec4 color;","#elif defined( USE_COLOR )","	attribute vec3 color;","#endif","#ifdef USE_SKINNING","	attribute vec4 skinIndex;","	attribute vec4 skinWeight;","#endif",`
`].filter(Gr).join(`
`),v=[od(t),"#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,m,t.useFog&&t.fog?"#define USE_FOG":"",t.useFog&&t.fogExp2?"#define FOG_EXP2":"",t.alphaToCoverage?"#define ALPHA_TO_COVERAGE":"",t.map?"#define USE_MAP":"",t.matcap?"#define USE_MATCAP":"",t.envMap?"#define USE_ENVMAP":"",t.envMap?"#define "+c:"",t.envMap?"#define "+h:"",t.envMap?"#define "+u:"",d?"#define CUBEUV_TEXEL_WIDTH "+d.texelWidth:"",d?"#define CUBEUV_TEXEL_HEIGHT "+d.texelHeight:"",d?"#define CUBEUV_MAX_MIP "+d.maxMip+".0":"",t.lightMap?"#define USE_LIGHTMAP":"",t.aoMap?"#define USE_AOMAP":"",t.bumpMap?"#define USE_BUMPMAP":"",t.normalMap?"#define USE_NORMALMAP":"",t.normalMapObjectSpace?"#define USE_NORMALMAP_OBJECTSPACE":"",t.normalMapTangentSpace?"#define USE_NORMALMAP_TANGENTSPACE":"",t.emissiveMap?"#define USE_EMISSIVEMAP":"",t.anisotropy?"#define USE_ANISOTROPY":"",t.anisotropyMap?"#define USE_ANISOTROPYMAP":"",t.clearcoat?"#define USE_CLEARCOAT":"",t.clearcoatMap?"#define USE_CLEARCOATMAP":"",t.clearcoatRoughnessMap?"#define USE_CLEARCOAT_ROUGHNESSMAP":"",t.clearcoatNormalMap?"#define USE_CLEARCOAT_NORMALMAP":"",t.dispersion?"#define USE_DISPERSION":"",t.iridescence?"#define USE_IRIDESCENCE":"",t.iridescenceMap?"#define USE_IRIDESCENCEMAP":"",t.iridescenceThicknessMap?"#define USE_IRIDESCENCE_THICKNESSMAP":"",t.specularMap?"#define USE_SPECULARMAP":"",t.specularColorMap?"#define USE_SPECULAR_COLORMAP":"",t.specularIntensityMap?"#define USE_SPECULAR_INTENSITYMAP":"",t.roughnessMap?"#define USE_ROUGHNESSMAP":"",t.metalnessMap?"#define USE_METALNESSMAP":"",t.alphaMap?"#define USE_ALPHAMAP":"",t.alphaTest?"#define USE_ALPHATEST":"",t.alphaHash?"#define USE_ALPHAHASH":"",t.sheen?"#define USE_SHEEN":"",t.sheenColorMap?"#define USE_SHEEN_COLORMAP":"",t.sheenRoughnessMap?"#define USE_SHEEN_ROUGHNESSMAP":"",t.transmission?"#define USE_TRANSMISSION":"",t.transmissionMap?"#define USE_TRANSMISSIONMAP":"",t.thicknessMap?"#define USE_THICKNESSMAP":"",t.vertexTangents&&t.flatShading===!1?"#define USE_TANGENT":"",t.vertexColors||t.instancingColor||t.batchingColor?"#define USE_COLOR":"",t.vertexAlphas?"#define USE_COLOR_ALPHA":"",t.vertexUv1s?"#define USE_UV1":"",t.vertexUv2s?"#define USE_UV2":"",t.vertexUv3s?"#define USE_UV3":"",t.pointsUvs?"#define USE_POINTS_UV":"",t.gradientMap?"#define USE_GRADIENTMAP":"",t.flatShading?"#define FLAT_SHADED":"",t.doubleSided?"#define DOUBLE_SIDED":"",t.flipSided?"#define FLIP_SIDED":"",t.shadowMapEnabled?"#define USE_SHADOWMAP":"",t.shadowMapEnabled?"#define "+l:"",t.premultipliedAlpha?"#define PREMULTIPLIED_ALPHA":"",t.numLightProbes>0?"#define USE_LIGHT_PROBES":"",t.decodeVideoTexture?"#define DECODE_VIDEO_TEXTURE":"",t.decodeVideoTextureEmissive?"#define DECODE_VIDEO_TEXTURE_EMISSIVE":"",t.logarithmicDepthBuffer?"#define USE_LOGDEPTHBUF":"",t.reverseDepthBuffer?"#define USE_REVERSEDEPTHBUF":"","uniform mat4 viewMatrix;","uniform vec3 cameraPosition;","uniform bool isOrthographic;",t.toneMapping!==0?"#define TONE_MAPPING":"",t.toneMapping!==0?Qe.tonemapping_pars_fragment:"",t.toneMapping!==0?eg("toneMapping",t.toneMapping):"",t.dithering?"#define DITHERING":"",t.opaque?"#define OPAQUE":"",Qe.colorspace_pars_fragment,Qm("linearToOutputTexel",t.outputColorSpace),tg(),t.useDepthPacking?"#define DEPTH_PACKING "+t.depthPacking:"",`
`].filter(Gr).join(`
`)),s=Kc(s),s=ad(s,t),s=rd(s,t),o=Kc(o),o=ad(o,t),o=rd(o,t),s=sd(s),o=sd(o),t.isRawShaderMaterial!==!0&&(g=`#version 300 es
`,f=[p,"#define attribute in","#define varying out","#define texture2D texture"].join(`
`)+`
`+f,v=["#define varying in",t.glslVersion===yu?"":"layout(location = 0) out highp vec4 pc_fragColor;",t.glslVersion===yu?"":"#define gl_FragColor pc_fragColor","#define gl_FragDepthEXT gl_FragDepth","#define texture2D texture","#define textureCube texture","#define texture2DProj textureProj","#define texture2DLodEXT textureLod","#define texture2DProjLodEXT textureProjLod","#define textureCubeLodEXT textureLod","#define texture2DGradEXT textureGrad","#define texture2DProjGradEXT textureProjGrad","#define textureCubeGradEXT textureGrad"].join(`
`)+`
`+v);let b=g+f+s,y=g+v+o,E=td(n,n.VERTEX_SHADER,b),_=td(n,n.FRAGMENT_SHADER,y);function k(B){if(a.debug.checkShaderErrors){let G=n.getProgramInfoLog(x).trim(),$=n.getShaderInfoLog(E).trim(),H=n.getShaderInfoLog(_).trim(),W=!0,j=!0;if(n.getProgramParameter(x,n.LINK_STATUS)===!1)if(W=!1,typeof a.debug.onShaderError=="function")a.debug.onShaderError(n,x,E,_);else{let re=nd(n,E,"vertex"),ne=nd(n,_,"fragment");console.error("THREE.WebGLProgram: Shader Error "+n.getError()+" - VALIDATE_STATUS "+n.getProgramParameter(x,n.VALIDATE_STATUS)+`

Material Name: `+B.name+`
Material Type: `+B.type+`

Program Info Log: `+G+`
`+re+`
`+ne)}else G!==""?console.warn("THREE.WebGLProgram: Program Info Log:",G):$!==""&&H!==""||(j=!1);j&&(B.diagnostics={runnable:W,programLog:G,vertexShader:{log:$,prefix:f},fragmentShader:{log:H,prefix:v}})}n.deleteShader(E),n.deleteShader(_),D=new tr(n,x),z=(function(G,$){let H={},W=G.getProgramParameter($,G.ACTIVE_ATTRIBUTES);for(let j=0;j<W;j++){let re=G.getActiveAttrib($,j),ne=re.name,ge=1;re.type===G.FLOAT_MAT2&&(ge=2),re.type===G.FLOAT_MAT3&&(ge=3),re.type===G.FLOAT_MAT4&&(ge=4),H[ne]={type:re.type,location:G.getAttribLocation($,ne),locationSize:ge}}return H})(n,x)}let D,z;n.attachShader(x,E),n.attachShader(x,_),t.index0AttributeName!==void 0?n.bindAttribLocation(x,0,t.index0AttributeName):t.morphTargets===!0&&n.bindAttribLocation(x,0,"position"),n.linkProgram(x),this.getUniforms=function(){return D===void 0&&k(this),D},this.getAttributes=function(){return z===void 0&&k(this),z};let O=t.rendererExtensionParallelShaderCompile===!1;return this.isReady=function(){return O===!1&&(O=n.getProgramParameter(x,37297)),O},this.destroy=function(){i.releaseStatesOfProgram(this),n.deleteProgram(x),this.program=void 0},this.type=t.shaderType,this.name=t.shaderName,this.id=Zm++,this.cacheKey=e,this.usedTimes=1,this.program=x,this.vertexShader=E,this.fragmentShader=_,this}var lg=0,$c=class{constructor(){this.shaderCache=new Map,this.materialCache=new Map}update(e){let t=e.vertexShader,i=e.fragmentShader,n=this._getShaderStage(t),r=this._getShaderStage(i),s=this._getShaderCacheForMaterial(e);return s.has(n)===!1&&(s.add(n),n.usedTimes++),s.has(r)===!1&&(s.add(r),r.usedTimes++),this}remove(e){let t=this.materialCache.get(e);for(let i of t)i.usedTimes--,i.usedTimes===0&&this.shaderCache.delete(i.code);return this.materialCache.delete(e),this}getVertexShaderID(e){return this._getShaderStage(e.vertexShader).id}getFragmentShaderID(e){return this._getShaderStage(e.fragmentShader).id}dispose(){this.shaderCache.clear(),this.materialCache.clear()}_getShaderCacheForMaterial(e){let t=this.materialCache,i=t.get(e);return i===void 0&&(i=new Set,t.set(e,i)),i}_getShaderStage(e){let t=this.shaderCache,i=t.get(e);return i===void 0&&(i=new Jc(e),t.set(e,i)),i}},Jc=class{constructor(e){this.id=lg++,this.code=e,this.usedTimes=0}};function cg(a,e,t,i,n,r,s){let o=new Eo,l=new $c,c=new Set,h=[],u=n.logarithmicDepthBuffer,d=n.vertexTextures,p=n.precision,m={MeshDepthMaterial:"depth",MeshDistanceMaterial:"distanceRGBA",MeshNormalMaterial:"normal",MeshBasicMaterial:"basic",MeshLambertMaterial:"lambert",MeshPhongMaterial:"phong",MeshToonMaterial:"toon",MeshStandardMaterial:"physical",MeshPhysicalMaterial:"physical",MeshMatcapMaterial:"matcap",LineBasicMaterial:"basic",LineDashedMaterial:"dashed",PointsMaterial:"points",ShadowMaterial:"shadow",SpriteMaterial:"sprite"};function x(f){return c.add(f),f===0?"uv":`uv${f}`}return{getParameters:function(f,v,g,b,y){let E=b.fog,_=y.geometry,k=f.isMeshStandardMaterial?b.environment:null,D=(f.isMeshStandardMaterial?t:e).get(f.envMap||k),z=D&&D.mapping===$o?D.image.height:null,O=m[f.type];f.precision!==null&&(p=n.getMaxPrecision(f.precision),p!==f.precision&&console.warn("THREE.WebGLProgram.getParameters:",f.precision,"not supported, using",p,"instead."));let B=_.morphAttributes.position||_.morphAttributes.normal||_.morphAttributes.color,G=B!==void 0?B.length:0,$,H,W,j,re=0;if(_.morphAttributes.position!==void 0&&(re=1),_.morphAttributes.normal!==void 0&&(re=2),_.morphAttributes.color!==void 0&&(re=3),O){let Fe=nn[O];$=Fe.vertexShader,H=Fe.fragmentShader}else $=f.vertexShader,H=f.fragmentShader,l.update(f),W=l.getVertexShaderID(f),j=l.getFragmentShaderID(f);let ne=a.getRenderTarget(),ge=a.state.buffers.depth.getReversed(),Ae=y.isInstancedMesh===!0,ae=y.isBatchedMesh===!0,X=!!f.map,xe=!!f.matcap,ie=!!D,de=!!f.aoMap,A=!!f.lightMap,T=!!f.bumpMap,N=!!f.normalMap,U=!!f.displacementMap,S=!!f.emissiveMap,w=!!f.metalnessMap,M=!!f.roughnessMap,L=f.anisotropy>0,C=f.clearcoat>0,Y=f.dispersion>0,I=f.iridescence>0,Q=f.sheen>0,Z=f.transmission>0,ce=L&&!!f.anisotropyMap,_e=C&&!!f.clearcoatMap,ve=C&&!!f.clearcoatNormalMap,Pe=C&&!!f.clearcoatRoughnessMap,Oe=I&&!!f.iridescenceMap,He=I&&!!f.iridescenceThicknessMap,je=Q&&!!f.sheenColorMap,De=Q&&!!f.sheenRoughnessMap,Ke=!!f.specularMap,J=!!f.specularColorMap,he=!!f.specularIntensityMap,le=Z&&!!f.transmissionMap,Te=Z&&!!f.thicknessMap,ee=!!f.gradientMap,be=!!f.alphaMap,ye=f.alphaTest>0,q=!!f.alphaHash,me=!!f.extensions,Ee=0;f.toneMapped&&(ne!==null&&ne.isXRRenderTarget!==!0||(Ee=a.toneMapping));let F={shaderID:O,shaderType:f.type,shaderName:f.name,vertexShader:$,fragmentShader:H,defines:f.defines,customVertexShaderID:W,customFragmentShaderID:j,isRawShaderMaterial:f.isRawShaderMaterial===!0,glslVersion:f.glslVersion,precision:p,batching:ae,batchingColor:ae&&y._colorsTexture!==null,instancing:Ae,instancingColor:Ae&&y.instanceColor!==null,instancingMorph:Ae&&y.morphTexture!==null,supportsVertexTextures:d,outputColorSpace:ne===null?a.outputColorSpace:ne.isXRRenderTarget===!0?ne.texture.colorSpace:yr,alphaToCoverage:!!f.alphaToCoverage,map:X,matcap:xe,envMap:ie,envMapMode:ie&&D.mapping,envMapCubeUVHeight:z,aoMap:de,lightMap:A,bumpMap:T,normalMap:N,displacementMap:d&&U,emissiveMap:S,normalMapObjectSpace:N&&f.normalMapType===1,normalMapTangentSpace:N&&f.normalMapType===0,metalnessMap:w,roughnessMap:M,anisotropy:L,anisotropyMap:ce,clearcoat:C,clearcoatMap:_e,clearcoatNormalMap:ve,clearcoatRoughnessMap:Pe,dispersion:Y,iridescence:I,iridescenceMap:Oe,iridescenceThicknessMap:He,sheen:Q,sheenColorMap:je,sheenRoughnessMap:De,specularMap:Ke,specularColorMap:J,specularIntensityMap:he,transmission:Z,transmissionMap:le,thicknessMap:Te,gradientMap:ee,opaque:f.transparent===!1&&f.blending===1&&f.alphaToCoverage===!1,alphaMap:be,alphaTest:ye,alphaHash:q,combine:f.combine,mapUv:X&&x(f.map.channel),aoMapUv:de&&x(f.aoMap.channel),lightMapUv:A&&x(f.lightMap.channel),bumpMapUv:T&&x(f.bumpMap.channel),normalMapUv:N&&x(f.normalMap.channel),displacementMapUv:U&&x(f.displacementMap.channel),emissiveMapUv:S&&x(f.emissiveMap.channel),metalnessMapUv:w&&x(f.metalnessMap.channel),roughnessMapUv:M&&x(f.roughnessMap.channel),anisotropyMapUv:ce&&x(f.anisotropyMap.channel),clearcoatMapUv:_e&&x(f.clearcoatMap.channel),clearcoatNormalMapUv:ve&&x(f.clearcoatNormalMap.channel),clearcoatRoughnessMapUv:Pe&&x(f.clearcoatRoughnessMap.channel),iridescenceMapUv:Oe&&x(f.iridescenceMap.channel),iridescenceThicknessMapUv:He&&x(f.iridescenceThicknessMap.channel),sheenColorMapUv:je&&x(f.sheenColorMap.channel),sheenRoughnessMapUv:De&&x(f.sheenRoughnessMap.channel),specularMapUv:Ke&&x(f.specularMap.channel),specularColorMapUv:J&&x(f.specularColorMap.channel),specularIntensityMapUv:he&&x(f.specularIntensityMap.channel),transmissionMapUv:le&&x(f.transmissionMap.channel),thicknessMapUv:Te&&x(f.thicknessMap.channel),alphaMapUv:be&&x(f.alphaMap.channel),vertexTangents:!!_.attributes.tangent&&(N||L),vertexColors:f.vertexColors,vertexAlphas:f.vertexColors===!0&&!!_.attributes.color&&_.attributes.color.itemSize===4,pointsUvs:y.isPoints===!0&&!!_.attributes.uv&&(X||be),fog:!!E,useFog:f.fog===!0,fogExp2:!!E&&E.isFogExp2,flatShading:f.flatShading===!0,sizeAttenuation:f.sizeAttenuation===!0,logarithmicDepthBuffer:u,reverseDepthBuffer:ge,skinning:y.isSkinnedMesh===!0,morphTargets:_.morphAttributes.position!==void 0,morphNormals:_.morphAttributes.normal!==void 0,morphColors:_.morphAttributes.color!==void 0,morphTargetsCount:G,morphTextureStride:re,numDirLights:v.directional.length,numPointLights:v.point.length,numSpotLights:v.spot.length,numSpotLightMaps:v.spotLightMap.length,numRectAreaLights:v.rectArea.length,numHemiLights:v.hemi.length,numDirLightShadows:v.directionalShadowMap.length,numPointLightShadows:v.pointShadowMap.length,numSpotLightShadows:v.spotShadowMap.length,numSpotLightShadowsWithMaps:v.numSpotLightShadowsWithMaps,numLightProbes:v.numLightProbes,numClippingPlanes:s.numPlanes,numClipIntersection:s.numIntersection,dithering:f.dithering,shadowMapEnabled:a.shadowMap.enabled&&g.length>0,shadowMapType:a.shadowMap.type,toneMapping:Ee,decodeVideoTexture:X&&f.map.isVideoTexture===!0&&vt.getTransfer(f.map.colorSpace)===Tt,decodeVideoTextureEmissive:S&&f.emissiveMap.isVideoTexture===!0&&vt.getTransfer(f.emissiveMap.colorSpace)===Tt,premultipliedAlpha:f.premultipliedAlpha,doubleSided:f.side===2,flipSided:f.side===1,useDepthPacking:f.depthPacking>=0,depthPacking:f.depthPacking||0,index0AttributeName:f.index0AttributeName,extensionClipCullDistance:me&&f.extensions.clipCullDistance===!0&&i.has("WEBGL_clip_cull_distance"),extensionMultiDraw:(me&&f.extensions.multiDraw===!0||ae)&&i.has("WEBGL_multi_draw"),rendererExtensionParallelShaderCompile:i.has("KHR_parallel_shader_compile"),customProgramCacheKey:f.customProgramCacheKey()};return F.vertexUv1s=c.has(1),F.vertexUv2s=c.has(2),F.vertexUv3s=c.has(3),c.clear(),F},getProgramCacheKey:function(f){let v=[];if(f.shaderID?v.push(f.shaderID):(v.push(f.customVertexShaderID),v.push(f.customFragmentShaderID)),f.defines!==void 0)for(let g in f.defines)v.push(g),v.push(f.defines[g]);return f.isRawShaderMaterial===!1&&((function(g,b){g.push(b.precision),g.push(b.outputColorSpace),g.push(b.envMapMode),g.push(b.envMapCubeUVHeight),g.push(b.mapUv),g.push(b.alphaMapUv),g.push(b.lightMapUv),g.push(b.aoMapUv),g.push(b.bumpMapUv),g.push(b.normalMapUv),g.push(b.displacementMapUv),g.push(b.emissiveMapUv),g.push(b.metalnessMapUv),g.push(b.roughnessMapUv),g.push(b.anisotropyMapUv),g.push(b.clearcoatMapUv),g.push(b.clearcoatNormalMapUv),g.push(b.clearcoatRoughnessMapUv),g.push(b.iridescenceMapUv),g.push(b.iridescenceThicknessMapUv),g.push(b.sheenColorMapUv),g.push(b.sheenRoughnessMapUv),g.push(b.specularMapUv),g.push(b.specularColorMapUv),g.push(b.specularIntensityMapUv),g.push(b.transmissionMapUv),g.push(b.thicknessMapUv),g.push(b.combine),g.push(b.fogExp2),g.push(b.sizeAttenuation),g.push(b.morphTargetsCount),g.push(b.morphAttributeCount),g.push(b.numDirLights),g.push(b.numPointLights),g.push(b.numSpotLights),g.push(b.numSpotLightMaps),g.push(b.numHemiLights),g.push(b.numRectAreaLights),g.push(b.numDirLightShadows),g.push(b.numPointLightShadows),g.push(b.numSpotLightShadows),g.push(b.numSpotLightShadowsWithMaps),g.push(b.numLightProbes),g.push(b.shadowMapType),g.push(b.toneMapping),g.push(b.numClippingPlanes),g.push(b.numClipIntersection),g.push(b.depthPacking)})(v,f),(function(g,b){o.disableAll(),b.supportsVertexTextures&&o.enable(0),b.instancing&&o.enable(1),b.instancingColor&&o.enable(2),b.instancingMorph&&o.enable(3),b.matcap&&o.enable(4),b.envMap&&o.enable(5),b.normalMapObjectSpace&&o.enable(6),b.normalMapTangentSpace&&o.enable(7),b.clearcoat&&o.enable(8),b.iridescence&&o.enable(9),b.alphaTest&&o.enable(10),b.vertexColors&&o.enable(11),b.vertexAlphas&&o.enable(12),b.vertexUv1s&&o.enable(13),b.vertexUv2s&&o.enable(14),b.vertexUv3s&&o.enable(15),b.vertexTangents&&o.enable(16),b.anisotropy&&o.enable(17),b.alphaHash&&o.enable(18),b.batching&&o.enable(19),b.dispersion&&o.enable(20),b.batchingColor&&o.enable(21),g.push(o.mask),o.disableAll(),b.fog&&o.enable(0),b.useFog&&o.enable(1),b.flatShading&&o.enable(2),b.logarithmicDepthBuffer&&o.enable(3),b.reverseDepthBuffer&&o.enable(4),b.skinning&&o.enable(5),b.morphTargets&&o.enable(6),b.morphNormals&&o.enable(7),b.morphColors&&o.enable(8),b.premultipliedAlpha&&o.enable(9),b.shadowMapEnabled&&o.enable(10),b.doubleSided&&o.enable(11),b.flipSided&&o.enable(12),b.useDepthPacking&&o.enable(13),b.dithering&&o.enable(14),b.transmission&&o.enable(15),b.sheen&&o.enable(16),b.opaque&&o.enable(17),b.pointsUvs&&o.enable(18),b.decodeVideoTexture&&o.enable(19),b.decodeVideoTextureEmissive&&o.enable(20),b.alphaToCoverage&&o.enable(21),g.push(o.mask)})(v,f),v.push(a.outputColorSpace)),v.push(f.customProgramCacheKey),v.join()},getUniforms:function(f){let v=m[f.type],g;if(v){let b=nn[v];g=Kf.clone(b.uniforms)}else g=f.uniforms;return g},acquireProgram:function(f,v){let g;for(let b=0,y=h.length;b<y;b++){let E=h[b];if(E.cacheKey===v){g=E,++g.usedTimes;break}}return g===void 0&&(g=new og(a,v,f,r),h.push(g)),g},releaseProgram:function(f){if(--f.usedTimes==0){let v=h.indexOf(f);h[v]=h[h.length-1],h.pop(),f.destroy()}},releaseShaderCache:function(f){l.remove(f)},programs:h,dispose:function(){l.dispose()}}}function hg(){let a=new WeakMap;return{has:function(e){return a.has(e)},get:function(e){let t=a.get(e);return t===void 0&&(t={},a.set(e,t)),t},remove:function(e){a.delete(e)},update:function(e,t,i){a.get(e)[t]=i},dispose:function(){a=new WeakMap}}}function ug(a,e){return a.groupOrder!==e.groupOrder?a.groupOrder-e.groupOrder:a.renderOrder!==e.renderOrder?a.renderOrder-e.renderOrder:a.material.id!==e.material.id?a.material.id-e.material.id:a.z!==e.z?a.z-e.z:a.id-e.id}function ld(a,e){return a.groupOrder!==e.groupOrder?a.groupOrder-e.groupOrder:a.renderOrder!==e.renderOrder?a.renderOrder-e.renderOrder:a.z!==e.z?e.z-a.z:a.id-e.id}function cd(){let a=[],e=0,t=[],i=[],n=[];function r(s,o,l,c,h,u){let d=a[e];return d===void 0?(d={id:s.id,object:s,geometry:o,material:l,groupOrder:c,renderOrder:s.renderOrder,z:h,group:u},a[e]=d):(d.id=s.id,d.object=s,d.geometry=o,d.material=l,d.groupOrder=c,d.renderOrder=s.renderOrder,d.z=h,d.group=u),e++,d}return{opaque:t,transmissive:i,transparent:n,init:function(){e=0,t.length=0,i.length=0,n.length=0},push:function(s,o,l,c,h,u){let d=r(s,o,l,c,h,u);l.transmission>0?i.push(d):l.transparent===!0?n.push(d):t.push(d)},unshift:function(s,o,l,c,h,u){let d=r(s,o,l,c,h,u);l.transmission>0?i.unshift(d):l.transparent===!0?n.unshift(d):t.unshift(d)},finish:function(){for(let s=e,o=a.length;s<o;s++){let l=a[s];if(l.id===null)break;l.id=null,l.object=null,l.geometry=null,l.material=null,l.group=null}},sort:function(s,o){t.length>1&&t.sort(s||ug),i.length>1&&i.sort(o||ld),n.length>1&&n.sort(o||ld)}}}function dg(){let a=new WeakMap;return{get:function(e,t){let i=a.get(e),n;return i===void 0?(n=new cd,a.set(e,[n])):t>=i.length?(n=new cd,i.push(n)):n=i[t],n},dispose:function(){a=new WeakMap}}}function pg(){let a={};return{get:function(e){if(a[e.id]!==void 0)return a[e.id];let t;switch(e.type){case"DirectionalLight":t={direction:new R,color:new ue};break;case"SpotLight":t={position:new R,direction:new R,color:new ue,distance:0,coneCos:0,penumbraCos:0,decay:0};break;case"PointLight":t={position:new R,color:new ue,distance:0,decay:0};break;case"HemisphereLight":t={direction:new R,skyColor:new ue,groundColor:new ue};break;case"RectAreaLight":t={color:new ue,position:new R,halfWidth:new R,halfHeight:new R}}return a[e.id]=t,t}}}var fg=0;function mg(a,e){return(e.castShadow?2:0)-(a.castShadow?2:0)+(e.map?1:0)-(a.map?1:0)}function gg(a){let e=new pg,t=(function(){let o={};return{get:function(l){if(o[l.id]!==void 0)return o[l.id];let c;switch(l.type){case"DirectionalLight":case"SpotLight":c={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new fe};break;case"PointLight":c={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new fe,shadowCameraNear:1,shadowCameraFar:1e3}}return o[l.id]=c,c}}})(),i={version:0,hash:{directionalLength:-1,pointLength:-1,spotLength:-1,rectAreaLength:-1,hemiLength:-1,numDirectionalShadows:-1,numPointShadows:-1,numSpotShadows:-1,numSpotMaps:-1,numLightProbes:-1},ambient:[0,0,0],probe:[],directional:[],directionalShadow:[],directionalShadowMap:[],directionalShadowMatrix:[],spot:[],spotLightMap:[],spotShadow:[],spotShadowMap:[],spotLightMatrix:[],rectArea:[],rectAreaLTC1:null,rectAreaLTC2:null,point:[],pointShadow:[],pointShadowMap:[],pointShadowMatrix:[],hemi:[],numSpotLightShadowsWithMaps:0,numLightProbes:0};for(let o=0;o<9;o++)i.probe.push(new R);let n=new R,r=new et,s=new et;return{setup:function(o){let l=0,c=0,h=0;for(let k=0;k<9;k++)i.probe[k].set(0,0,0);let u=0,d=0,p=0,m=0,x=0,f=0,v=0,g=0,b=0,y=0,E=0;o.sort(mg);for(let k=0,D=o.length;k<D;k++){let z=o[k],O=z.color,B=z.intensity,G=z.distance,$=z.shadow&&z.shadow.map?z.shadow.map.texture:null;if(z.isAmbientLight)l+=O.r*B,c+=O.g*B,h+=O.b*B;else if(z.isLightProbe){for(let H=0;H<9;H++)i.probe[H].addScaledVector(z.sh.coefficients[H],B);E++}else if(z.isDirectionalLight){let H=e.get(z);if(H.color.copy(z.color).multiplyScalar(z.intensity),z.castShadow){let W=z.shadow,j=t.get(z);j.shadowIntensity=W.intensity,j.shadowBias=W.bias,j.shadowNormalBias=W.normalBias,j.shadowRadius=W.radius,j.shadowMapSize=W.mapSize,i.directionalShadow[u]=j,i.directionalShadowMap[u]=$,i.directionalShadowMatrix[u]=z.shadow.matrix,f++}i.directional[u]=H,u++}else if(z.isSpotLight){let H=e.get(z);H.position.setFromMatrixPosition(z.matrixWorld),H.color.copy(O).multiplyScalar(B),H.distance=G,H.coneCos=Math.cos(z.angle),H.penumbraCos=Math.cos(z.angle*(1-z.penumbra)),H.decay=z.decay,i.spot[p]=H;let W=z.shadow;if(z.map&&(i.spotLightMap[b]=z.map,b++,W.updateMatrices(z),z.castShadow&&y++),i.spotLightMatrix[p]=W.matrix,z.castShadow){let j=t.get(z);j.shadowIntensity=W.intensity,j.shadowBias=W.bias,j.shadowNormalBias=W.normalBias,j.shadowRadius=W.radius,j.shadowMapSize=W.mapSize,i.spotShadow[p]=j,i.spotShadowMap[p]=$,g++}p++}else if(z.isRectAreaLight){let H=e.get(z);H.color.copy(O).multiplyScalar(B),H.halfWidth.set(.5*z.width,0,0),H.halfHeight.set(0,.5*z.height,0),i.rectArea[m]=H,m++}else if(z.isPointLight){let H=e.get(z);if(H.color.copy(z.color).multiplyScalar(z.intensity),H.distance=z.distance,H.decay=z.decay,z.castShadow){let W=z.shadow,j=t.get(z);j.shadowIntensity=W.intensity,j.shadowBias=W.bias,j.shadowNormalBias=W.normalBias,j.shadowRadius=W.radius,j.shadowMapSize=W.mapSize,j.shadowCameraNear=W.camera.near,j.shadowCameraFar=W.camera.far,i.pointShadow[d]=j,i.pointShadowMap[d]=$,i.pointShadowMatrix[d]=z.shadow.matrix,v++}i.point[d]=H,d++}else if(z.isHemisphereLight){let H=e.get(z);H.skyColor.copy(z.color).multiplyScalar(B),H.groundColor.copy(z.groundColor).multiplyScalar(B),i.hemi[x]=H,x++}}m>0&&(a.has("OES_texture_float_linear")===!0?(i.rectAreaLTC1=ke.LTC_FLOAT_1,i.rectAreaLTC2=ke.LTC_FLOAT_2):(i.rectAreaLTC1=ke.LTC_HALF_1,i.rectAreaLTC2=ke.LTC_HALF_2)),i.ambient[0]=l,i.ambient[1]=c,i.ambient[2]=h;let _=i.hash;_.directionalLength===u&&_.pointLength===d&&_.spotLength===p&&_.rectAreaLength===m&&_.hemiLength===x&&_.numDirectionalShadows===f&&_.numPointShadows===v&&_.numSpotShadows===g&&_.numSpotMaps===b&&_.numLightProbes===E||(i.directional.length=u,i.spot.length=p,i.rectArea.length=m,i.point.length=d,i.hemi.length=x,i.directionalShadow.length=f,i.directionalShadowMap.length=f,i.pointShadow.length=v,i.pointShadowMap.length=v,i.spotShadow.length=g,i.spotShadowMap.length=g,i.directionalShadowMatrix.length=f,i.pointShadowMatrix.length=v,i.spotLightMatrix.length=g+b-y,i.spotLightMap.length=b,i.numSpotLightShadowsWithMaps=y,i.numLightProbes=E,_.directionalLength=u,_.pointLength=d,_.spotLength=p,_.rectAreaLength=m,_.hemiLength=x,_.numDirectionalShadows=f,_.numPointShadows=v,_.numSpotShadows=g,_.numSpotMaps=b,_.numLightProbes=E,i.version=fg++)},setupView:function(o,l){let c=0,h=0,u=0,d=0,p=0,m=l.matrixWorldInverse;for(let x=0,f=o.length;x<f;x++){let v=o[x];if(v.isDirectionalLight){let g=i.directional[c];g.direction.setFromMatrixPosition(v.matrixWorld),n.setFromMatrixPosition(v.target.matrixWorld),g.direction.sub(n),g.direction.transformDirection(m),c++}else if(v.isSpotLight){let g=i.spot[u];g.position.setFromMatrixPosition(v.matrixWorld),g.position.applyMatrix4(m),g.direction.setFromMatrixPosition(v.matrixWorld),n.setFromMatrixPosition(v.target.matrixWorld),g.direction.sub(n),g.direction.transformDirection(m),u++}else if(v.isRectAreaLight){let g=i.rectArea[d];g.position.setFromMatrixPosition(v.matrixWorld),g.position.applyMatrix4(m),s.identity(),r.copy(v.matrixWorld),r.premultiply(m),s.extractRotation(r),g.halfWidth.set(.5*v.width,0,0),g.halfHeight.set(0,.5*v.height,0),g.halfWidth.applyMatrix4(s),g.halfHeight.applyMatrix4(s),d++}else if(v.isPointLight){let g=i.point[h];g.position.setFromMatrixPosition(v.matrixWorld),g.position.applyMatrix4(m),h++}else if(v.isHemisphereLight){let g=i.hemi[p];g.direction.setFromMatrixPosition(v.matrixWorld),g.direction.transformDirection(m),p++}}},state:i}}function hd(a){let e=new gg(a),t=[],i=[],n={lightsArray:t,shadowsArray:i,camera:null,lights:e,transmissionRenderTarget:{}};return{init:function(r){n.camera=r,t.length=0,i.length=0},state:n,setupLights:function(){e.setup(t)},setupLightsView:function(r){e.setupView(t,r)},pushLight:function(r){t.push(r)},pushShadow:function(r){i.push(r)}}}function vg(a){let e=new WeakMap;return{get:function(t,i=0){let n=e.get(t),r;return n===void 0?(r=new hd(a),e.set(t,[r])):i>=n.length?(r=new hd(a),n.push(r)):r=n[i],r},dispose:function(){e=new WeakMap}}}var rs=class extends $i{static get type(){return"MeshDepthMaterial"}constructor(e){super(),this.isMeshDepthMaterial=!0,this.depthPacking=3200,this.map=null,this.alphaMap=null,this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.wireframe=!1,this.wireframeLinewidth=1,this.setValues(e)}copy(e){return super.copy(e),this.depthPacking=e.depthPacking,this.map=e.map,this.alphaMap=e.alphaMap,this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this}},Zc=class extends $i{static get type(){return"MeshDistanceMaterial"}constructor(e){super(),this.isMeshDistanceMaterial=!0,this.map=null,this.alphaMap=null,this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.setValues(e)}copy(e){return super.copy(e),this.map=e.map,this.alphaMap=e.alphaMap,this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this}};function bg(a,e,t){let i=new hr,n=new fe,r=new fe,s=new yt,o=new rs({depthPacking:3201}),l=new Zc,c={},h=t.maxTextureSize,u={[af]:1,[br]:0,[wt]:2},d=new Zt({defines:{VSM_SAMPLES:8},uniforms:{shadow_pass:{value:null},resolution:{value:new fe},radius:{value:4}},vertexShader:`void main() {
	gl_Position = vec4( position, 1.0 );
}`,fragmentShader:`uniform sampler2D shadow_pass;
uniform vec2 resolution;
uniform float radius;
#include <packing>
void main() {
	const float samples = float( VSM_SAMPLES );
	float mean = 0.0;
	float squared_mean = 0.0;
	float uvStride = samples <= 1.0 ? 0.0 : 2.0 / ( samples - 1.0 );
	float uvStart = samples <= 1.0 ? 0.0 : - 1.0;
	for ( float i = 0.0; i < samples; i ++ ) {
		float uvOffset = uvStart + i * uvStride;
		#ifdef HORIZONTAL_PASS
			vec2 distribution = unpackRGBATo2Half( texture2D( shadow_pass, ( gl_FragCoord.xy + vec2( uvOffset, 0.0 ) * radius ) / resolution ) );
			mean += distribution.x;
			squared_mean += distribution.y * distribution.y + distribution.x * distribution.x;
		#else
			float depth = unpackRGBAToDepth( texture2D( shadow_pass, ( gl_FragCoord.xy + vec2( 0.0, uvOffset ) * radius ) / resolution ) );
			mean += depth;
			squared_mean += depth * depth;
		#endif
	}
	mean = mean / samples;
	squared_mean = squared_mean / samples;
	float std_dev = sqrt( squared_mean - mean * mean );
	gl_FragColor = pack2HalfToRGBA( vec2( mean, std_dev ) );
}`}),p=d.clone();p.defines.HORIZONTAL_PASS=1;let m=new rt;m.setAttribute("position",new Et(new Float32Array([-1,-1,.5,3,-1,.5,-1,3,.5]),3));let x=new ze(m,d),f=this;this.enabled=!1,this.autoUpdate=!0,this.needsUpdate=!1,this.type=1;let v=this.type;function g(_,k){let D=e.update(x);d.defines.VSM_SAMPLES!==_.blurSamples&&(d.defines.VSM_SAMPLES=_.blurSamples,p.defines.VSM_SAMPLES=_.blurSamples,d.needsUpdate=!0,p.needsUpdate=!0),_.mapPass===null&&(_.mapPass=new Yi(n.x,n.y)),d.uniforms.shadow_pass.value=_.map.texture,d.uniforms.resolution.value=_.mapSize,d.uniforms.radius.value=_.radius,a.setRenderTarget(_.mapPass),a.clear(),a.renderBufferDirect(k,null,D,d,x,null),p.uniforms.shadow_pass.value=_.mapPass.texture,p.uniforms.resolution.value=_.mapSize,p.uniforms.radius.value=_.radius,a.setRenderTarget(_.map),a.clear(),a.renderBufferDirect(k,null,D,p,x,null)}function b(_,k,D,z){let O=null,B=D.isPointLight===!0?_.customDistanceMaterial:_.customDepthMaterial;if(B!==void 0)O=B;else if(O=D.isPointLight===!0?l:o,a.localClippingEnabled&&k.clipShadows===!0&&Array.isArray(k.clippingPlanes)&&k.clippingPlanes.length!==0||k.displacementMap&&k.displacementScale!==0||k.alphaMap&&k.alphaTest>0||k.map&&k.alphaTest>0){let G=O.uuid,$=k.uuid,H=c[G];H===void 0&&(H={},c[G]=H);let W=H[$];W===void 0&&(W=O.clone(),H[$]=W,k.addEventListener("dispose",E)),O=W}return O.visible=k.visible,O.wireframe=k.wireframe,O.side=z===3?k.shadowSide!==null?k.shadowSide:k.side:k.shadowSide!==null?k.shadowSide:u[k.side],O.alphaMap=k.alphaMap,O.alphaTest=k.alphaTest,O.map=k.map,O.clipShadows=k.clipShadows,O.clippingPlanes=k.clippingPlanes,O.clipIntersection=k.clipIntersection,O.displacementMap=k.displacementMap,O.displacementScale=k.displacementScale,O.displacementBias=k.displacementBias,O.wireframeLinewidth=k.wireframeLinewidth,O.linewidth=k.linewidth,D.isPointLight===!0&&O.isMeshDistanceMaterial===!0&&(a.properties.get(O).light=D),O}function y(_,k,D,z,O){if(_.visible===!1)return;if(_.layers.test(k.layers)&&(_.isMesh||_.isLine||_.isPoints)&&(_.castShadow||_.receiveShadow&&O===3)&&(!_.frustumCulled||i.intersectsObject(_))){_.modelViewMatrix.multiplyMatrices(D.matrixWorldInverse,_.matrixWorld);let G=e.update(_),$=_.material;if(Array.isArray($)){let H=G.groups;for(let W=0,j=H.length;W<j;W++){let re=H[W],ne=$[re.materialIndex];if(ne&&ne.visible){let ge=b(_,ne,z,O);_.onBeforeShadow(a,_,k,D,G,ge,re),a.renderBufferDirect(D,null,G,ge,_,re),_.onAfterShadow(a,_,k,D,G,ge,re)}}}else if($.visible){let H=b(_,$,z,O);_.onBeforeShadow(a,_,k,D,G,H,null),a.renderBufferDirect(D,null,G,H,_,null),_.onAfterShadow(a,_,k,D,G,H,null)}}let B=_.children;for(let G=0,$=B.length;G<$;G++)y(B[G],k,D,z,O)}function E(_){_.target.removeEventListener("dispose",E);for(let k in c){let D=c[k],z=_.target.uuid;z in D&&(D[z].dispose(),delete D[z])}}this.render=function(_,k,D){if(f.enabled===!1||f.autoUpdate===!1&&f.needsUpdate===!1||_.length===0)return;let z=a.getRenderTarget(),O=a.getActiveCubeFace(),B=a.getActiveMipmapLevel(),G=a.state;G.setBlending(0),G.buffers.color.setClear(1,1,1,1),G.buffers.depth.setTest(!0),G.setScissorTest(!1);let $=v!==3&&this.type===3,H=v===3&&this.type!==3;for(let W=0,j=_.length;W<j;W++){let re=_[W],ne=re.shadow;if(ne===void 0){console.warn("THREE.WebGLShadowMap:",re,"has no shadow.");continue}if(ne.autoUpdate===!1&&ne.needsUpdate===!1)continue;n.copy(ne.mapSize);let ge=ne.getFrameExtents();if(n.multiply(ge),r.copy(ne.mapSize),(n.x>h||n.y>h)&&(n.x>h&&(r.x=Math.floor(h/ge.x),n.x=r.x*ge.x,ne.mapSize.x=r.x),n.y>h&&(r.y=Math.floor(h/ge.y),n.y=r.y*ge.y,ne.mapSize.y=r.y)),ne.map===null||$===!0||H===!0){let ae=this.type!==3?{minFilter:ji,magFilter:ji}:{};ne.map!==null&&ne.map.dispose(),ne.map=new Yi(n.x,n.y,ae),ne.map.texture.name=re.name+".shadowMap",ne.camera.updateProjectionMatrix()}a.setRenderTarget(ne.map),a.clear();let Ae=ne.getViewportCount();for(let ae=0;ae<Ae;ae++){let X=ne.getViewport(ae);s.set(r.x*X.x,r.y*X.y,r.x*X.z,r.y*X.w),G.viewport(s),ne.updateMatrices(re,ae),i=ne.getFrustum(),y(k,D,ne.camera,re,this.type)}ne.isPointLightShadow!==!0&&this.type===3&&g(ne,D),ne.needsUpdate=!1}v=this.type,f.needsUpdate=!1,a.setRenderTarget(z,O,B)}}var xg={[xf]:1,[_f]:6,[Sf]:7,[Mf]:5,[yf]:0,[wf]:2,[Ef]:4,[Tf]:3};function yg(a,e){let t=new function(){let M=!1,L=new yt,C=null,Y=new yt(0,0,0,0);return{setMask:function(I){C===I||M||(a.colorMask(I,I,I,I),C=I)},setLocked:function(I){M=I},setClear:function(I,Q,Z,ce,_e){_e===!0&&(I*=ce,Q*=ce,Z*=ce),L.set(I,Q,Z,ce),Y.equals(L)===!1&&(a.clearColor(I,Q,Z,ce),Y.copy(L))},reset:function(){M=!1,C=null,Y.set(-1,0,0,0)}}},i=new function(){let M=!1,L=!1,C=null,Y=null,I=null;return{setReversed:function(Q){if(L!==Q){let Z=e.get("EXT_clip_control");L?Z.clipControlEXT(Z.LOWER_LEFT_EXT,Z.ZERO_TO_ONE_EXT):Z.clipControlEXT(Z.LOWER_LEFT_EXT,Z.NEGATIVE_ONE_TO_ONE_EXT);let ce=I;I=null,this.setClear(ce)}L=Q},getReversed:function(){return L},setTest:function(Q){Q?ie(a.DEPTH_TEST):de(a.DEPTH_TEST)},setMask:function(Q){C===Q||M||(a.depthMask(Q),C=Q)},setFunc:function(Q){if(L&&(Q=xg[Q]),Y!==Q){switch(Q){case 0:a.depthFunc(a.NEVER);break;case 1:a.depthFunc(a.ALWAYS);break;case 2:a.depthFunc(a.LESS);break;case 3:default:a.depthFunc(a.LEQUAL);break;case 4:a.depthFunc(a.EQUAL);break;case 5:a.depthFunc(a.GEQUAL);break;case 6:a.depthFunc(a.GREATER);break;case 7:a.depthFunc(a.NOTEQUAL)}Y=Q}},setLocked:function(Q){M=Q},setClear:function(Q){I!==Q&&(L&&(Q=1-Q),a.clearDepth(Q),I=Q)},reset:function(){M=!1,C=null,Y=null,I=null,L=!1}}},n=new function(){let M=!1,L=null,C=null,Y=null,I=null,Q=null,Z=null,ce=null,_e=null;return{setTest:function(ve){M||(ve?ie(a.STENCIL_TEST):de(a.STENCIL_TEST))},setMask:function(ve){L===ve||M||(a.stencilMask(ve),L=ve)},setFunc:function(ve,Pe,Oe){C===ve&&Y===Pe&&I===Oe||(a.stencilFunc(ve,Pe,Oe),C=ve,Y=Pe,I=Oe)},setOp:function(ve,Pe,Oe){Q===ve&&Z===Pe&&ce===Oe||(a.stencilOp(ve,Pe,Oe),Q=ve,Z=Pe,ce=Oe)},setLocked:function(ve){M=ve},setClear:function(ve){_e!==ve&&(a.clearStencil(ve),_e=ve)},reset:function(){M=!1,L=null,C=null,Y=null,I=null,Q=null,Z=null,ce=null,_e=null}}},r=new WeakMap,s=new WeakMap,o={},l={},c=new WeakMap,h=[],u=null,d=!1,p=null,m=null,x=null,f=null,v=null,g=null,b=null,y=new ue(0,0,0),E=0,_=!1,k=null,D=null,z=null,O=null,B=null,G=a.getParameter(a.MAX_COMBINED_TEXTURE_IMAGE_UNITS),$=!1,H=0,W=a.getParameter(a.VERSION);W.indexOf("WebGL")!==-1?(H=parseFloat(/^WebGL (\d)/.exec(W)[1]),$=H>=1):W.indexOf("OpenGL ES")!==-1&&(H=parseFloat(/^OpenGL ES (\d)/.exec(W)[1]),$=H>=2);let j=null,re={},ne=a.getParameter(a.SCISSOR_BOX),ge=a.getParameter(a.VIEWPORT),Ae=new yt().fromArray(ne),ae=new yt().fromArray(ge);function X(M,L,C,Y){let I=new Uint8Array(4),Q=a.createTexture();a.bindTexture(M,Q),a.texParameteri(M,a.TEXTURE_MIN_FILTER,a.NEAREST),a.texParameteri(M,a.TEXTURE_MAG_FILTER,a.NEAREST);for(let Z=0;Z<C;Z++)M===a.TEXTURE_3D||M===a.TEXTURE_2D_ARRAY?a.texImage3D(L,0,a.RGBA,1,1,Y,0,a.RGBA,a.UNSIGNED_BYTE,I):a.texImage2D(L+Z,0,a.RGBA,1,1,0,a.RGBA,a.UNSIGNED_BYTE,I);return Q}let xe={};function ie(M){o[M]!==!0&&(a.enable(M),o[M]=!0)}function de(M){o[M]!==!1&&(a.disable(M),o[M]=!1)}xe[a.TEXTURE_2D]=X(a.TEXTURE_2D,a.TEXTURE_2D,1),xe[a.TEXTURE_CUBE_MAP]=X(a.TEXTURE_CUBE_MAP,a.TEXTURE_CUBE_MAP_POSITIVE_X,6),xe[a.TEXTURE_2D_ARRAY]=X(a.TEXTURE_2D_ARRAY,a.TEXTURE_2D_ARRAY,1,1),xe[a.TEXTURE_3D]=X(a.TEXTURE_3D,a.TEXTURE_3D,1,1),t.setClear(0,0,0,1),i.setClear(1),n.setClear(0),ie(a.DEPTH_TEST),i.setFunc(3),U(!1),S(1),ie(a.CULL_FACE),N(0);let A={[Sn]:a.FUNC_ADD,[rf]:a.FUNC_SUBTRACT,[sf]:a.FUNC_REVERSE_SUBTRACT};A[103]=a.MIN,A[104]=a.MAX;let T={[of]:a.ZERO,[Ko]:a.ONE,[lf]:a.SRC_COLOR,[oc]:a.SRC_ALPHA,[ff]:a.SRC_ALPHA_SATURATE,[df]:a.DST_COLOR,[hf]:a.DST_ALPHA,[cf]:a.ONE_MINUS_SRC_COLOR,[lc]:a.ONE_MINUS_SRC_ALPHA,[pf]:a.ONE_MINUS_DST_COLOR,[uf]:a.ONE_MINUS_DST_ALPHA,[mf]:a.CONSTANT_COLOR,[gf]:a.ONE_MINUS_CONSTANT_COLOR,[vf]:a.CONSTANT_ALPHA,[bf]:a.ONE_MINUS_CONSTANT_ALPHA};function N(M,L,C,Y,I,Q,Z,ce,_e,ve){if(M!==0){if(d===!1&&(ie(a.BLEND),d=!0),M===5)I=I||L,Q=Q||C,Z=Z||Y,L===m&&I===v||(a.blendEquationSeparate(A[L],A[I]),m=L,v=I),C===x&&Y===f&&Q===g&&Z===b||(a.blendFuncSeparate(T[C],T[Y],T[Q],T[Z]),x=C,f=Y,g=Q,b=Z),ce.equals(y)!==!1&&_e===E||(a.blendColor(ce.r,ce.g,ce.b,_e),y.copy(ce),E=_e),p=M,_=!1;else if(M!==p||ve!==_){if(m===Sn&&v===Sn||(a.blendEquation(a.FUNC_ADD),m=Sn,v=Sn),ve)switch(M){case 1:a.blendFuncSeparate(a.ONE,a.ONE_MINUS_SRC_ALPHA,a.ONE,a.ONE_MINUS_SRC_ALPHA);break;case 2:a.blendFunc(a.ONE,a.ONE);break;case 3:a.blendFuncSeparate(a.ZERO,a.ONE_MINUS_SRC_COLOR,a.ZERO,a.ONE);break;case 4:a.blendFuncSeparate(a.ZERO,a.SRC_COLOR,a.ZERO,a.SRC_ALPHA);break;default:console.error("THREE.WebGLState: Invalid blending: ",M)}else switch(M){case 1:a.blendFuncSeparate(a.SRC_ALPHA,a.ONE_MINUS_SRC_ALPHA,a.ONE,a.ONE_MINUS_SRC_ALPHA);break;case 2:a.blendFunc(a.SRC_ALPHA,a.ONE);break;case 3:a.blendFuncSeparate(a.ZERO,a.ONE_MINUS_SRC_COLOR,a.ZERO,a.ONE);break;case 4:a.blendFunc(a.ZERO,a.SRC_COLOR);break;default:console.error("THREE.WebGLState: Invalid blending: ",M)}x=null,f=null,g=null,b=null,y.set(0,0,0),E=0,p=M,_=ve}}else d===!0&&(de(a.BLEND),d=!1)}function U(M){k!==M&&(M?a.frontFace(a.CW):a.frontFace(a.CCW),k=M)}function S(M){M!==0?(ie(a.CULL_FACE),M!==D&&(M===1?a.cullFace(a.BACK):M===2?a.cullFace(a.FRONT):a.cullFace(a.FRONT_AND_BACK))):de(a.CULL_FACE),D=M}function w(M,L,C){M?(ie(a.POLYGON_OFFSET_FILL),O===L&&B===C||(a.polygonOffset(L,C),O=L,B=C)):de(a.POLYGON_OFFSET_FILL)}return{buffers:{color:t,depth:i,stencil:n},enable:ie,disable:de,bindFramebuffer:function(M,L){return l[M]!==L&&(a.bindFramebuffer(M,L),l[M]=L,M===a.DRAW_FRAMEBUFFER&&(l[a.FRAMEBUFFER]=L),M===a.FRAMEBUFFER&&(l[a.DRAW_FRAMEBUFFER]=L),!0)},drawBuffers:function(M,L){let C=h,Y=!1;if(M){C=c.get(L),C===void 0&&(C=[],c.set(L,C));let I=M.textures;if(C.length!==I.length||C[0]!==a.COLOR_ATTACHMENT0){for(let Q=0,Z=I.length;Q<Z;Q++)C[Q]=a.COLOR_ATTACHMENT0+Q;C.length=I.length,Y=!0}}else C[0]!==a.BACK&&(C[0]=a.BACK,Y=!0);Y&&a.drawBuffers(C)},useProgram:function(M){return u!==M&&(a.useProgram(M),u=M,!0)},setBlending:N,setMaterial:function(M,L){M.side===2?de(a.CULL_FACE):ie(a.CULL_FACE);let C=M.side===1;L&&(C=!C),U(C),M.blending===1&&M.transparent===!1?N(0):N(M.blending,M.blendEquation,M.blendSrc,M.blendDst,M.blendEquationAlpha,M.blendSrcAlpha,M.blendDstAlpha,M.blendColor,M.blendAlpha,M.premultipliedAlpha),i.setFunc(M.depthFunc),i.setTest(M.depthTest),i.setMask(M.depthWrite),t.setMask(M.colorWrite);let Y=M.stencilWrite;n.setTest(Y),Y&&(n.setMask(M.stencilWriteMask),n.setFunc(M.stencilFunc,M.stencilRef,M.stencilFuncMask),n.setOp(M.stencilFail,M.stencilZFail,M.stencilZPass)),w(M.polygonOffset,M.polygonOffsetFactor,M.polygonOffsetUnits),M.alphaToCoverage===!0?ie(a.SAMPLE_ALPHA_TO_COVERAGE):de(a.SAMPLE_ALPHA_TO_COVERAGE)},setFlipSided:U,setCullFace:S,setLineWidth:function(M){M!==z&&($&&a.lineWidth(M),z=M)},setPolygonOffset:w,setScissorTest:function(M){M?ie(a.SCISSOR_TEST):de(a.SCISSOR_TEST)},activeTexture:function(M){M===void 0&&(M=a.TEXTURE0+G-1),j!==M&&(a.activeTexture(M),j=M)},bindTexture:function(M,L,C){C===void 0&&(C=j===null?a.TEXTURE0+G-1:j);let Y=re[C];Y===void 0&&(Y={type:void 0,texture:void 0},re[C]=Y),Y.type===M&&Y.texture===L||(j!==C&&(a.activeTexture(C),j=C),a.bindTexture(M,L||xe[M]),Y.type=M,Y.texture=L)},unbindTexture:function(){let M=re[j];M!==void 0&&M.type!==void 0&&(a.bindTexture(M.type,null),M.type=void 0,M.texture=void 0)},compressedTexImage2D:function(){try{a.compressedTexImage2D.apply(a,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},compressedTexImage3D:function(){try{a.compressedTexImage3D.apply(a,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},texImage2D:function(){try{a.texImage2D.apply(a,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},texImage3D:function(){try{a.texImage3D.apply(a,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},updateUBOMapping:function(M,L){let C=s.get(L);C===void 0&&(C=new WeakMap,s.set(L,C));let Y=C.get(M);Y===void 0&&(Y=a.getUniformBlockIndex(L,M.name),C.set(M,Y))},uniformBlockBinding:function(M,L){let C=s.get(L).get(M);r.get(L)!==C&&(a.uniformBlockBinding(L,C,M.__bindingPointIndex),r.set(L,C))},texStorage2D:function(){try{a.texStorage2D.apply(a,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},texStorage3D:function(){try{a.texStorage3D.apply(a,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},texSubImage2D:function(){try{a.texSubImage2D.apply(a,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},texSubImage3D:function(){try{a.texSubImage3D.apply(a,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},compressedTexSubImage2D:function(){try{a.compressedTexSubImage2D.apply(a,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},compressedTexSubImage3D:function(){try{a.compressedTexSubImage3D.apply(a,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},scissor:function(M){Ae.equals(M)===!1&&(a.scissor(M.x,M.y,M.z,M.w),Ae.copy(M))},viewport:function(M){ae.equals(M)===!1&&(a.viewport(M.x,M.y,M.z,M.w),ae.copy(M))},reset:function(){a.disable(a.BLEND),a.disable(a.CULL_FACE),a.disable(a.DEPTH_TEST),a.disable(a.POLYGON_OFFSET_FILL),a.disable(a.SCISSOR_TEST),a.disable(a.STENCIL_TEST),a.disable(a.SAMPLE_ALPHA_TO_COVERAGE),a.blendEquation(a.FUNC_ADD),a.blendFunc(a.ONE,a.ZERO),a.blendFuncSeparate(a.ONE,a.ZERO,a.ONE,a.ZERO),a.blendColor(0,0,0,0),a.colorMask(!0,!0,!0,!0),a.clearColor(0,0,0,0),a.depthMask(!0),a.depthFunc(a.LESS),i.setReversed(!1),a.clearDepth(1),a.stencilMask(4294967295),a.stencilFunc(a.ALWAYS,0,4294967295),a.stencilOp(a.KEEP,a.KEEP,a.KEEP),a.clearStencil(0),a.cullFace(a.BACK),a.frontFace(a.CCW),a.polygonOffset(0,0),a.activeTexture(a.TEXTURE0),a.bindFramebuffer(a.FRAMEBUFFER,null),a.bindFramebuffer(a.DRAW_FRAMEBUFFER,null),a.bindFramebuffer(a.READ_FRAMEBUFFER,null),a.useProgram(null),a.lineWidth(1),a.scissor(0,0,a.canvas.width,a.canvas.height),a.viewport(0,0,a.canvas.width,a.canvas.height),o={},j=null,re={},l={},c=new WeakMap,h=[],u=null,d=!1,p=null,m=null,x=null,f=null,v=null,g=null,b=null,y=new ue(0,0,0),E=0,_=!1,k=null,D=null,z=null,O=null,B=null,Ae.set(0,0,a.canvas.width,a.canvas.height),ae.set(0,0,a.canvas.width,a.canvas.height),t.reset(),i.reset(),n.reset()}}}function ud(a,e,t,i){let n=(function(r){switch(r){case qn:case zd:return{byteLength:1,components:1};case ts:case Nd:case Sa:return{byteLength:2,components:1};case Lh:case Ih:return{byteLength:2,components:4};case ua:case Ph:case an:return{byteLength:4,components:1};case Fd:return{byteLength:4,components:3}}throw new Error(`Unknown texture type ${r}.`)})(i);switch(t){case Od:case Bd:return a*e;case Gd:return a*e*2;case Dh:case Uh:return a*e/n.components*n.byteLength;case Vd:case zh:return a*e*2/n.components*n.byteLength;case Jo:return a*e*3/n.components*n.byteLength;case rn:case Nh:return a*e*4/n.components*n.byteLength;case vo:case bo:return Math.floor((a+3)/4)*Math.floor((e+3)/4)*8;case xo:case yo:return Math.floor((a+3)/4)*Math.floor((e+3)/4)*16;case pc:case mc:return Math.max(a,16)*Math.max(e,8)/4;case dc:case fc:return Math.max(a,8)*Math.max(e,8)/2;case gc:case vc:return Math.floor((a+3)/4)*Math.floor((e+3)/4)*8;case bc:case xc:return Math.floor((a+3)/4)*Math.floor((e+3)/4)*16;case yc:return Math.floor((a+4)/5)*Math.floor((e+3)/4)*16;case _c:return Math.floor((a+4)/5)*Math.floor((e+4)/5)*16;case Mc:return Math.floor((a+5)/6)*Math.floor((e+4)/5)*16;case Sc:return Math.floor((a+5)/6)*Math.floor((e+5)/6)*16;case Tc:return Math.floor((a+7)/8)*Math.floor((e+4)/5)*16;case wc:return Math.floor((a+7)/8)*Math.floor((e+5)/6)*16;case Ec:return Math.floor((a+7)/8)*Math.floor((e+7)/8)*16;case Ac:return Math.floor((a+9)/10)*Math.floor((e+4)/5)*16;case Rc:return Math.floor((a+9)/10)*Math.floor((e+5)/6)*16;case Cc:return Math.floor((a+9)/10)*Math.floor((e+7)/8)*16;case kc:return Math.floor((a+9)/10)*Math.floor((e+9)/10)*16;case Pc:return Math.floor((a+11)/12)*Math.floor((e+9)/10)*16;case Lc:return Math.floor((a+11)/12)*Math.floor((e+11)/12)*16;case _o:case Ic:case Dc:return Math.ceil(a/4)*Math.ceil(e/4)*16;case qd:case Uc:return Math.ceil(a/4)*Math.ceil(e/4)*8;case zc:case Nc:return Math.ceil(a/4)*Math.ceil(e/4)*16}throw new Error(`Unable to determine texture byte length for ${t} format.`)}function _g(a,e,t,i,n,r,s){let o=e.has("WEBGL_multisampled_render_to_texture")?e.get("WEBGL_multisampled_render_to_texture"):null,l=typeof navigator<"u"&&/OculusBrowser/g.test(navigator.userAgent),c=new fe,h=new WeakMap,u,d=new WeakMap,p=!1;try{p=typeof OffscreenCanvas<"u"&&new OffscreenCanvas(1,1).getContext("2d")!==null}catch{}function m(A,T){return p?new OffscreenCanvas(A,T):ns("canvas")}function x(A,T,N){let U=1,S=de(A);if((S.width>N||S.height>N)&&(U=N/Math.max(S.width,S.height)),U<1){if(typeof HTMLImageElement<"u"&&A instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&A instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&A instanceof ImageBitmap||typeof VideoFrame<"u"&&A instanceof VideoFrame){let w=Math.floor(U*S.width),M=Math.floor(U*S.height);u===void 0&&(u=m(w,M));let L=T?m(w,M):u;return L.width=w,L.height=M,L.getContext("2d").drawImage(A,0,0,w,M),console.warn("THREE.WebGLRenderer: Texture has been resized from ("+S.width+"x"+S.height+") to ("+w+"x"+M+")."),L}return"data"in A&&console.warn("THREE.WebGLRenderer: Image in DataTexture is too big ("+S.width+"x"+S.height+")."),A}return A}function f(A){return A.generateMipmaps}function v(A){a.generateMipmap(A)}function g(A){return A.isWebGLCubeRenderTarget?a.TEXTURE_CUBE_MAP:A.isWebGL3DRenderTarget?a.TEXTURE_3D:A.isWebGLArrayRenderTarget||A.isCompressedArrayTexture?a.TEXTURE_2D_ARRAY:a.TEXTURE_2D}function b(A,T,N,U,S=!1){if(A!==null){if(a[A]!==void 0)return a[A];console.warn("THREE.WebGLRenderer: Attempt to use non-existing WebGL internal format '"+A+"'")}let w=T;if(T===a.RED&&(N===a.FLOAT&&(w=a.R32F),N===a.HALF_FLOAT&&(w=a.R16F),N===a.UNSIGNED_BYTE&&(w=a.R8)),T===a.RED_INTEGER&&(N===a.UNSIGNED_BYTE&&(w=a.R8UI),N===a.UNSIGNED_SHORT&&(w=a.R16UI),N===a.UNSIGNED_INT&&(w=a.R32UI),N===a.BYTE&&(w=a.R8I),N===a.SHORT&&(w=a.R16I),N===a.INT&&(w=a.R32I)),T===a.RG&&(N===a.FLOAT&&(w=a.RG32F),N===a.HALF_FLOAT&&(w=a.RG16F),N===a.UNSIGNED_BYTE&&(w=a.RG8)),T===a.RG_INTEGER&&(N===a.UNSIGNED_BYTE&&(w=a.RG8UI),N===a.UNSIGNED_SHORT&&(w=a.RG16UI),N===a.UNSIGNED_INT&&(w=a.RG32UI),N===a.BYTE&&(w=a.RG8I),N===a.SHORT&&(w=a.RG16I),N===a.INT&&(w=a.RG32I)),T===a.RGB_INTEGER&&(N===a.UNSIGNED_BYTE&&(w=a.RGB8UI),N===a.UNSIGNED_SHORT&&(w=a.RGB16UI),N===a.UNSIGNED_INT&&(w=a.RGB32UI),N===a.BYTE&&(w=a.RGB8I),N===a.SHORT&&(w=a.RGB16I),N===a.INT&&(w=a.RGB32I)),T===a.RGBA_INTEGER&&(N===a.UNSIGNED_BYTE&&(w=a.RGBA8UI),N===a.UNSIGNED_SHORT&&(w=a.RGBA16UI),N===a.UNSIGNED_INT&&(w=a.RGBA32UI),N===a.BYTE&&(w=a.RGBA8I),N===a.SHORT&&(w=a.RGBA16I),N===a.INT&&(w=a.RGBA32I)),T===a.RGB&&N===a.UNSIGNED_INT_5_9_9_9_REV&&(w=a.RGB9_E5),T===a.RGBA){let M=S?Zo:vt.getTransfer(U);N===a.FLOAT&&(w=a.RGBA32F),N===a.HALF_FLOAT&&(w=a.RGBA16F),N===a.UNSIGNED_BYTE&&(w=M===Tt?a.SRGB8_ALPHA8:a.RGBA8),N===a.UNSIGNED_SHORT_4_4_4_4&&(w=a.RGBA4),N===a.UNSIGNED_SHORT_5_5_5_1&&(w=a.RGB5_A1)}return w!==a.R16F&&w!==a.R32F&&w!==a.RG16F&&w!==a.RG32F&&w!==a.RGBA16F&&w!==a.RGBA32F||e.get("EXT_color_buffer_float"),w}function y(A,T){let N;return A?T===null||T===ua||T===ar?N=a.DEPTH24_STENCIL8:T===an?N=a.DEPTH32F_STENCIL8:T===ts&&(N=a.DEPTH24_STENCIL8,console.warn("DepthTexture: 16 bit depth attachment is not supported with stencil. Using 24-bit attachment.")):T===null||T===ua||T===ar?N=a.DEPTH_COMPONENT24:T===an?N=a.DEPTH_COMPONENT32F:T===ts&&(N=a.DEPTH_COMPONENT16),N}function E(A,T){return f(A)===!0||A.isFramebufferTexture&&A.minFilter!==ji&&A.minFilter!==Wi?Math.log2(Math.max(T.width,T.height))+1:A.mipmaps!==void 0&&A.mipmaps.length>0?A.mipmaps.length:A.isCompressedTexture&&Array.isArray(A.image)?T.mipmaps.length:1}function _(A){let T=A.target;T.removeEventListener("dispose",_),(function(N){let U=i.get(N);if(U.__webglInit===void 0)return;let S=N.source,w=d.get(S);if(w){let M=w[U.__cacheKey];M.usedTimes--,M.usedTimes===0&&D(N),Object.keys(w).length===0&&d.delete(S)}i.remove(N)})(T),T.isVideoTexture&&h.delete(T)}function k(A){let T=A.target;T.removeEventListener("dispose",k),(function(N){let U=i.get(N);if(N.depthTexture&&(N.depthTexture.dispose(),i.remove(N.depthTexture)),N.isWebGLCubeRenderTarget)for(let w=0;w<6;w++){if(Array.isArray(U.__webglFramebuffer[w]))for(let M=0;M<U.__webglFramebuffer[w].length;M++)a.deleteFramebuffer(U.__webglFramebuffer[w][M]);else a.deleteFramebuffer(U.__webglFramebuffer[w]);U.__webglDepthbuffer&&a.deleteRenderbuffer(U.__webglDepthbuffer[w])}else{if(Array.isArray(U.__webglFramebuffer))for(let w=0;w<U.__webglFramebuffer.length;w++)a.deleteFramebuffer(U.__webglFramebuffer[w]);else a.deleteFramebuffer(U.__webglFramebuffer);if(U.__webglDepthbuffer&&a.deleteRenderbuffer(U.__webglDepthbuffer),U.__webglMultisampledFramebuffer&&a.deleteFramebuffer(U.__webglMultisampledFramebuffer),U.__webglColorRenderbuffer)for(let w=0;w<U.__webglColorRenderbuffer.length;w++)U.__webglColorRenderbuffer[w]&&a.deleteRenderbuffer(U.__webglColorRenderbuffer[w]);U.__webglDepthRenderbuffer&&a.deleteRenderbuffer(U.__webglDepthRenderbuffer)}let S=N.textures;for(let w=0,M=S.length;w<M;w++){let L=i.get(S[w]);L.__webglTexture&&(a.deleteTexture(L.__webglTexture),s.memory.textures--),i.remove(S[w])}i.remove(N)})(T)}function D(A){let T=i.get(A);a.deleteTexture(T.__webglTexture);let N=A.source;delete d.get(N)[T.__cacheKey],s.memory.textures--}let z=0;function O(A,T){let N=i.get(A);if(A.isVideoTexture&&(function(U){let S=s.render.frame;h.get(U)!==S&&(h.set(U,S),U.update())})(A),A.isRenderTargetTexture===!1&&A.version>0&&N.__version!==A.version){let U=A.image;if(U===null)console.warn("THREE.WebGLRenderer: Texture marked for update but no image data found.");else{if(U.complete!==!1)return void j(N,A,T);console.warn("THREE.WebGLRenderer: Texture marked for update but image is incomplete")}}t.bindTexture(a.TEXTURE_2D,N.__webglTexture,a.TEXTURE0+T)}let B={[En]:a.REPEAT,[es]:a.CLAMP_TO_EDGE,[uc]:a.MIRRORED_REPEAT},G={[ji]:a.NEAREST,[Af]:a.NEAREST_MIPMAP_NEAREST,[Ds]:a.NEAREST_MIPMAP_LINEAR,[Wi]:a.LINEAR,[Tl]:a.LINEAR_MIPMAP_NEAREST,[Ja]:a.LINEAR_MIPMAP_LINEAR},$={[Rf]:a.NEVER,[Uf]:a.ALWAYS,[Cf]:a.LESS,[Pf]:a.LEQUAL,[kf]:a.EQUAL,[Df]:a.GEQUAL,[Lf]:a.GREATER,[If]:a.NOTEQUAL};function H(A,T){if(T.type!==an||e.has("OES_texture_float_linear")!==!1||T.magFilter!==Wi&&T.magFilter!==Tl&&T.magFilter!==Ds&&T.magFilter!==Ja&&T.minFilter!==Wi&&T.minFilter!==Tl&&T.minFilter!==Ds&&T.minFilter!==Ja||console.warn("THREE.WebGLRenderer: Unable to use linear filtering with floating point textures. OES_texture_float_linear not supported on this device."),a.texParameteri(A,a.TEXTURE_WRAP_S,B[T.wrapS]),a.texParameteri(A,a.TEXTURE_WRAP_T,B[T.wrapT]),A!==a.TEXTURE_3D&&A!==a.TEXTURE_2D_ARRAY||a.texParameteri(A,a.TEXTURE_WRAP_R,B[T.wrapR]),a.texParameteri(A,a.TEXTURE_MAG_FILTER,G[T.magFilter]),a.texParameteri(A,a.TEXTURE_MIN_FILTER,G[T.minFilter]),T.compareFunction&&(a.texParameteri(A,a.TEXTURE_COMPARE_MODE,a.COMPARE_REF_TO_TEXTURE),a.texParameteri(A,a.TEXTURE_COMPARE_FUNC,$[T.compareFunction])),e.has("EXT_texture_filter_anisotropic")===!0){if(T.magFilter===ji||T.minFilter!==Ds&&T.minFilter!==Ja||T.type===an&&e.has("OES_texture_float_linear")===!1)return;if(T.anisotropy>1||i.get(T).__currentAnisotropy){let N=e.get("EXT_texture_filter_anisotropic");a.texParameterf(A,N.TEXTURE_MAX_ANISOTROPY_EXT,Math.min(T.anisotropy,n.getMaxAnisotropy())),i.get(T).__currentAnisotropy=T.anisotropy}}}function W(A,T){let N=!1;A.__webglInit===void 0&&(A.__webglInit=!0,T.addEventListener("dispose",_));let U=T.source,S=d.get(U);S===void 0&&(S={},d.set(U,S));let w=(function(M){let L=[];return L.push(M.wrapS),L.push(M.wrapT),L.push(M.wrapR||0),L.push(M.magFilter),L.push(M.minFilter),L.push(M.anisotropy),L.push(M.internalFormat),L.push(M.format),L.push(M.type),L.push(M.generateMipmaps),L.push(M.premultiplyAlpha),L.push(M.flipY),L.push(M.unpackAlignment),L.push(M.colorSpace),L.join()})(T);if(w!==A.__cacheKey){S[w]===void 0&&(S[w]={texture:a.createTexture(),usedTimes:0},s.memory.textures++,N=!0),S[w].usedTimes++;let M=S[A.__cacheKey];M!==void 0&&(S[A.__cacheKey].usedTimes--,M.usedTimes===0&&D(T)),A.__cacheKey=w,A.__webglTexture=S[w].texture}return N}function j(A,T,N){let U=a.TEXTURE_2D;(T.isDataArrayTexture||T.isCompressedArrayTexture)&&(U=a.TEXTURE_2D_ARRAY),T.isData3DTexture&&(U=a.TEXTURE_3D);let S=W(A,T),w=T.source;t.bindTexture(U,A.__webglTexture,a.TEXTURE0+N);let M=i.get(w);if(w.version!==M.__version||S===!0){t.activeTexture(a.TEXTURE0+N);let L=vt.getPrimaries(vt.workingColorSpace),C=T.colorSpace===$a?null:vt.getPrimaries(T.colorSpace),Y=T.colorSpace===$a||L===C?a.NONE:a.BROWSER_DEFAULT_WEBGL;a.pixelStorei(a.UNPACK_FLIP_Y_WEBGL,T.flipY),a.pixelStorei(a.UNPACK_PREMULTIPLY_ALPHA_WEBGL,T.premultiplyAlpha),a.pixelStorei(a.UNPACK_ALIGNMENT,T.unpackAlignment),a.pixelStorei(a.UNPACK_COLORSPACE_CONVERSION_WEBGL,Y);let I=x(T.image,!1,n.maxTextureSize);I=ie(T,I);let Q=r.convert(T.format,T.colorSpace),Z=r.convert(T.type),ce,_e=b(T.internalFormat,Q,Z,T.colorSpace,T.isVideoTexture);H(U,T);let ve=T.mipmaps,Pe=T.isVideoTexture!==!0,Oe=M.__version===void 0||S===!0,He=w.dataReady,je=E(T,I);if(T.isDepthTexture)_e=y(T.format===rr,T.type),Oe&&(Pe?t.texStorage2D(a.TEXTURE_2D,1,_e,I.width,I.height):t.texImage2D(a.TEXTURE_2D,0,_e,I.width,I.height,0,Q,Z,null));else if(T.isDataTexture)if(ve.length>0){Pe&&Oe&&t.texStorage2D(a.TEXTURE_2D,je,_e,ve[0].width,ve[0].height);for(let De=0,Ke=ve.length;De<Ke;De++)ce=ve[De],Pe?He&&t.texSubImage2D(a.TEXTURE_2D,De,0,0,ce.width,ce.height,Q,Z,ce.data):t.texImage2D(a.TEXTURE_2D,De,_e,ce.width,ce.height,0,Q,Z,ce.data);T.generateMipmaps=!1}else Pe?(Oe&&t.texStorage2D(a.TEXTURE_2D,je,_e,I.width,I.height),He&&t.texSubImage2D(a.TEXTURE_2D,0,0,0,I.width,I.height,Q,Z,I.data)):t.texImage2D(a.TEXTURE_2D,0,_e,I.width,I.height,0,Q,Z,I.data);else if(T.isCompressedTexture)if(T.isCompressedArrayTexture){Pe&&Oe&&t.texStorage3D(a.TEXTURE_2D_ARRAY,je,_e,ve[0].width,ve[0].height,I.depth);for(let De=0,Ke=ve.length;De<Ke;De++)if(ce=ve[De],T.format!==rn)if(Q!==null)if(Pe){if(He)if(T.layerUpdates.size>0){let J=ud(ce.width,ce.height,T.format,T.type);for(let he of T.layerUpdates){let le=ce.data.subarray(he*J/ce.data.BYTES_PER_ELEMENT,(he+1)*J/ce.data.BYTES_PER_ELEMENT);t.compressedTexSubImage3D(a.TEXTURE_2D_ARRAY,De,0,0,he,ce.width,ce.height,1,Q,le)}T.clearLayerUpdates()}else t.compressedTexSubImage3D(a.TEXTURE_2D_ARRAY,De,0,0,0,ce.width,ce.height,I.depth,Q,ce.data)}else t.compressedTexImage3D(a.TEXTURE_2D_ARRAY,De,_e,ce.width,ce.height,I.depth,0,ce.data,0,0);else console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .uploadTexture()");else Pe?He&&t.texSubImage3D(a.TEXTURE_2D_ARRAY,De,0,0,0,ce.width,ce.height,I.depth,Q,Z,ce.data):t.texImage3D(a.TEXTURE_2D_ARRAY,De,_e,ce.width,ce.height,I.depth,0,Q,Z,ce.data)}else{Pe&&Oe&&t.texStorage2D(a.TEXTURE_2D,je,_e,ve[0].width,ve[0].height);for(let De=0,Ke=ve.length;De<Ke;De++)ce=ve[De],T.format!==rn?Q!==null?Pe?He&&t.compressedTexSubImage2D(a.TEXTURE_2D,De,0,0,ce.width,ce.height,Q,ce.data):t.compressedTexImage2D(a.TEXTURE_2D,De,_e,ce.width,ce.height,0,ce.data):console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .uploadTexture()"):Pe?He&&t.texSubImage2D(a.TEXTURE_2D,De,0,0,ce.width,ce.height,Q,Z,ce.data):t.texImage2D(a.TEXTURE_2D,De,_e,ce.width,ce.height,0,Q,Z,ce.data)}else if(T.isDataArrayTexture)if(Pe){if(Oe&&t.texStorage3D(a.TEXTURE_2D_ARRAY,je,_e,I.width,I.height,I.depth),He)if(T.layerUpdates.size>0){let De=ud(I.width,I.height,T.format,T.type);for(let Ke of T.layerUpdates){let J=I.data.subarray(Ke*De/I.data.BYTES_PER_ELEMENT,(Ke+1)*De/I.data.BYTES_PER_ELEMENT);t.texSubImage3D(a.TEXTURE_2D_ARRAY,0,0,0,Ke,I.width,I.height,1,Q,Z,J)}T.clearLayerUpdates()}else t.texSubImage3D(a.TEXTURE_2D_ARRAY,0,0,0,0,I.width,I.height,I.depth,Q,Z,I.data)}else t.texImage3D(a.TEXTURE_2D_ARRAY,0,_e,I.width,I.height,I.depth,0,Q,Z,I.data);else if(T.isData3DTexture)Pe?(Oe&&t.texStorage3D(a.TEXTURE_3D,je,_e,I.width,I.height,I.depth),He&&t.texSubImage3D(a.TEXTURE_3D,0,0,0,0,I.width,I.height,I.depth,Q,Z,I.data)):t.texImage3D(a.TEXTURE_3D,0,_e,I.width,I.height,I.depth,0,Q,Z,I.data);else if(T.isFramebufferTexture){if(Oe)if(Pe)t.texStorage2D(a.TEXTURE_2D,je,_e,I.width,I.height);else{let De=I.width,Ke=I.height;for(let J=0;J<je;J++)t.texImage2D(a.TEXTURE_2D,J,_e,De,Ke,0,Q,Z,null),De>>=1,Ke>>=1}}else if(ve.length>0){if(Pe&&Oe){let De=de(ve[0]);t.texStorage2D(a.TEXTURE_2D,je,_e,De.width,De.height)}for(let De=0,Ke=ve.length;De<Ke;De++)ce=ve[De],Pe?He&&t.texSubImage2D(a.TEXTURE_2D,De,0,0,Q,Z,ce):t.texImage2D(a.TEXTURE_2D,De,_e,Q,Z,ce);T.generateMipmaps=!1}else if(Pe){if(Oe){let De=de(I);t.texStorage2D(a.TEXTURE_2D,je,_e,De.width,De.height)}He&&t.texSubImage2D(a.TEXTURE_2D,0,0,0,Q,Z,I)}else t.texImage2D(a.TEXTURE_2D,0,_e,Q,Z,I);f(T)&&v(U),M.__version=w.version,T.onUpdate&&T.onUpdate(T)}A.__version=T.version}function re(A,T,N,U,S,w){let M=r.convert(N.format,N.colorSpace),L=r.convert(N.type),C=b(N.internalFormat,M,L,N.colorSpace),Y=i.get(T),I=i.get(N);if(I.__renderTarget=T,!Y.__hasExternalTextures){let Q=Math.max(1,T.width>>w),Z=Math.max(1,T.height>>w);S===a.TEXTURE_3D||S===a.TEXTURE_2D_ARRAY?t.texImage3D(S,w,C,Q,Z,T.depth,0,M,L,null):t.texImage2D(S,w,C,Q,Z,0,M,L,null)}t.bindFramebuffer(a.FRAMEBUFFER,A),xe(T)?o.framebufferTexture2DMultisampleEXT(a.FRAMEBUFFER,U,S,I.__webglTexture,0,X(T)):(S===a.TEXTURE_2D||S>=a.TEXTURE_CUBE_MAP_POSITIVE_X&&S<=a.TEXTURE_CUBE_MAP_NEGATIVE_Z)&&a.framebufferTexture2D(a.FRAMEBUFFER,U,S,I.__webglTexture,w),t.bindFramebuffer(a.FRAMEBUFFER,null)}function ne(A,T,N){if(a.bindRenderbuffer(a.RENDERBUFFER,A),T.depthBuffer){let U=T.depthTexture,S=U&&U.isDepthTexture?U.type:null,w=y(T.stencilBuffer,S),M=T.stencilBuffer?a.DEPTH_STENCIL_ATTACHMENT:a.DEPTH_ATTACHMENT,L=X(T);xe(T)?o.renderbufferStorageMultisampleEXT(a.RENDERBUFFER,L,w,T.width,T.height):N?a.renderbufferStorageMultisample(a.RENDERBUFFER,L,w,T.width,T.height):a.renderbufferStorage(a.RENDERBUFFER,w,T.width,T.height),a.framebufferRenderbuffer(a.FRAMEBUFFER,M,a.RENDERBUFFER,A)}else{let U=T.textures;for(let S=0;S<U.length;S++){let w=U[S],M=r.convert(w.format,w.colorSpace),L=r.convert(w.type),C=b(w.internalFormat,M,L,w.colorSpace),Y=X(T);N&&xe(T)===!1?a.renderbufferStorageMultisample(a.RENDERBUFFER,Y,C,T.width,T.height):xe(T)?o.renderbufferStorageMultisampleEXT(a.RENDERBUFFER,Y,C,T.width,T.height):a.renderbufferStorage(a.RENDERBUFFER,C,T.width,T.height)}}a.bindRenderbuffer(a.RENDERBUFFER,null)}function ge(A){let T=i.get(A),N=A.isWebGLCubeRenderTarget===!0;if(T.__boundDepthTexture!==A.depthTexture){let U=A.depthTexture;if(T.__depthDisposeCallback&&T.__depthDisposeCallback(),U){let S=()=>{delete T.__boundDepthTexture,delete T.__depthDisposeCallback,U.removeEventListener("dispose",S)};U.addEventListener("dispose",S),T.__depthDisposeCallback=S}T.__boundDepthTexture=U}if(A.depthTexture&&!T.__autoAllocateDepthBuffer){if(N)throw new Error("target.depthTexture not supported in Cube render targets");(function(U,S){if(S&&S.isWebGLCubeRenderTarget)throw new Error("Depth Texture with cube render targets is not supported");if(t.bindFramebuffer(a.FRAMEBUFFER,U),!S.depthTexture||!S.depthTexture.isDepthTexture)throw new Error("renderTarget.depthTexture must be an instance of THREE.DepthTexture");let w=i.get(S.depthTexture);w.__renderTarget=S,w.__webglTexture&&S.depthTexture.image.width===S.width&&S.depthTexture.image.height===S.height||(S.depthTexture.image.width=S.width,S.depthTexture.image.height=S.height,S.depthTexture.needsUpdate=!0),O(S.depthTexture,0);let M=w.__webglTexture,L=X(S);if(S.depthTexture.format===is)xe(S)?o.framebufferTexture2DMultisampleEXT(a.FRAMEBUFFER,a.DEPTH_ATTACHMENT,a.TEXTURE_2D,M,0,L):a.framebufferTexture2D(a.FRAMEBUFFER,a.DEPTH_ATTACHMENT,a.TEXTURE_2D,M,0);else{if(S.depthTexture.format!==rr)throw new Error("Unknown depthTexture format");xe(S)?o.framebufferTexture2DMultisampleEXT(a.FRAMEBUFFER,a.DEPTH_STENCIL_ATTACHMENT,a.TEXTURE_2D,M,0,L):a.framebufferTexture2D(a.FRAMEBUFFER,a.DEPTH_STENCIL_ATTACHMENT,a.TEXTURE_2D,M,0)}})(T.__webglFramebuffer,A)}else if(N){T.__webglDepthbuffer=[];for(let U=0;U<6;U++)if(t.bindFramebuffer(a.FRAMEBUFFER,T.__webglFramebuffer[U]),T.__webglDepthbuffer[U]===void 0)T.__webglDepthbuffer[U]=a.createRenderbuffer(),ne(T.__webglDepthbuffer[U],A,!1);else{let S=A.stencilBuffer?a.DEPTH_STENCIL_ATTACHMENT:a.DEPTH_ATTACHMENT,w=T.__webglDepthbuffer[U];a.bindRenderbuffer(a.RENDERBUFFER,w),a.framebufferRenderbuffer(a.FRAMEBUFFER,S,a.RENDERBUFFER,w)}}else if(t.bindFramebuffer(a.FRAMEBUFFER,T.__webglFramebuffer),T.__webglDepthbuffer===void 0)T.__webglDepthbuffer=a.createRenderbuffer(),ne(T.__webglDepthbuffer,A,!1);else{let U=A.stencilBuffer?a.DEPTH_STENCIL_ATTACHMENT:a.DEPTH_ATTACHMENT,S=T.__webglDepthbuffer;a.bindRenderbuffer(a.RENDERBUFFER,S),a.framebufferRenderbuffer(a.FRAMEBUFFER,U,a.RENDERBUFFER,S)}t.bindFramebuffer(a.FRAMEBUFFER,null)}let Ae=[],ae=[];function X(A){return Math.min(n.maxSamples,A.samples)}function xe(A){let T=i.get(A);return A.samples>0&&e.has("WEBGL_multisampled_render_to_texture")===!0&&T.__useRenderToTexture!==!1}function ie(A,T){let N=A.colorSpace,U=A.format,S=A.type;return A.isCompressedTexture===!0||A.isVideoTexture===!0||N!==yr&&N!==$a&&(vt.getTransfer(N)===Tt?U===rn&&S===qn||console.warn("THREE.WebGLTextures: sRGB encoded textures have to use RGBAFormat and UnsignedByteType."):console.error("THREE.WebGLTextures: Unsupported texture color space:",N)),T}function de(A){return typeof HTMLImageElement<"u"&&A instanceof HTMLImageElement?(c.width=A.naturalWidth||A.width,c.height=A.naturalHeight||A.height):typeof VideoFrame<"u"&&A instanceof VideoFrame?(c.width=A.displayWidth,c.height=A.displayHeight):(c.width=A.width,c.height=A.height),c}this.allocateTextureUnit=function(){let A=z;return A>=n.maxTextures&&console.warn("THREE.WebGLTextures: Trying to use "+A+" texture units while this GPU supports only "+n.maxTextures),z+=1,A},this.resetTextureUnits=function(){z=0},this.setTexture2D=O,this.setTexture2DArray=function(A,T){let N=i.get(A);A.version>0&&N.__version!==A.version?j(N,A,T):t.bindTexture(a.TEXTURE_2D_ARRAY,N.__webglTexture,a.TEXTURE0+T)},this.setTexture3D=function(A,T){let N=i.get(A);A.version>0&&N.__version!==A.version?j(N,A,T):t.bindTexture(a.TEXTURE_3D,N.__webglTexture,a.TEXTURE0+T)},this.setTextureCube=function(A,T){let N=i.get(A);A.version>0&&N.__version!==A.version?(function(U,S,w){if(S.image.length!==6)return;let M=W(U,S),L=S.source;t.bindTexture(a.TEXTURE_CUBE_MAP,U.__webglTexture,a.TEXTURE0+w);let C=i.get(L);if(L.version!==C.__version||M===!0){t.activeTexture(a.TEXTURE0+w);let Y=vt.getPrimaries(vt.workingColorSpace),I=S.colorSpace===$a?null:vt.getPrimaries(S.colorSpace),Q=S.colorSpace===$a||Y===I?a.NONE:a.BROWSER_DEFAULT_WEBGL;a.pixelStorei(a.UNPACK_FLIP_Y_WEBGL,S.flipY),a.pixelStorei(a.UNPACK_PREMULTIPLY_ALPHA_WEBGL,S.premultiplyAlpha),a.pixelStorei(a.UNPACK_ALIGNMENT,S.unpackAlignment),a.pixelStorei(a.UNPACK_COLORSPACE_CONVERSION_WEBGL,Q);let Z=S.isCompressedTexture||S.image[0].isCompressedTexture,ce=S.image[0]&&S.image[0].isDataTexture,_e=[];for(let le=0;le<6;le++)_e[le]=Z||ce?ce?S.image[le].image:S.image[le]:x(S.image[le],!0,n.maxCubemapSize),_e[le]=ie(S,_e[le]);let ve=_e[0],Pe=r.convert(S.format,S.colorSpace),Oe=r.convert(S.type),He=b(S.internalFormat,Pe,Oe,S.colorSpace),je=S.isVideoTexture!==!0,De=C.__version===void 0||M===!0,Ke=L.dataReady,J,he=E(S,ve);if(H(a.TEXTURE_CUBE_MAP,S),Z){je&&De&&t.texStorage2D(a.TEXTURE_CUBE_MAP,he,He,ve.width,ve.height);for(let le=0;le<6;le++){J=_e[le].mipmaps;for(let Te=0;Te<J.length;Te++){let ee=J[Te];S.format!==rn?Pe!==null?je?Ke&&t.compressedTexSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+le,Te,0,0,ee.width,ee.height,Pe,ee.data):t.compressedTexImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+le,Te,He,ee.width,ee.height,0,ee.data):console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .setTextureCube()"):je?Ke&&t.texSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+le,Te,0,0,ee.width,ee.height,Pe,Oe,ee.data):t.texImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+le,Te,He,ee.width,ee.height,0,Pe,Oe,ee.data)}}}else{if(J=S.mipmaps,je&&De){J.length>0&&he++;let le=de(_e[0]);t.texStorage2D(a.TEXTURE_CUBE_MAP,he,He,le.width,le.height)}for(let le=0;le<6;le++)if(ce){je?Ke&&t.texSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+le,0,0,0,_e[le].width,_e[le].height,Pe,Oe,_e[le].data):t.texImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+le,0,He,_e[le].width,_e[le].height,0,Pe,Oe,_e[le].data);for(let Te=0;Te<J.length;Te++){let ee=J[Te].image[le].image;je?Ke&&t.texSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+le,Te+1,0,0,ee.width,ee.height,Pe,Oe,ee.data):t.texImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+le,Te+1,He,ee.width,ee.height,0,Pe,Oe,ee.data)}}else{je?Ke&&t.texSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+le,0,0,0,Pe,Oe,_e[le]):t.texImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+le,0,He,Pe,Oe,_e[le]);for(let Te=0;Te<J.length;Te++){let ee=J[Te];je?Ke&&t.texSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+le,Te+1,0,0,Pe,Oe,ee.image[le]):t.texImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+le,Te+1,He,Pe,Oe,ee.image[le])}}}f(S)&&v(a.TEXTURE_CUBE_MAP),C.__version=L.version,S.onUpdate&&S.onUpdate(S)}U.__version=S.version})(N,A,T):t.bindTexture(a.TEXTURE_CUBE_MAP,N.__webglTexture,a.TEXTURE0+T)},this.rebindTextures=function(A,T,N){let U=i.get(A);T!==void 0&&re(U.__webglFramebuffer,A,A.texture,a.COLOR_ATTACHMENT0,a.TEXTURE_2D,0),N!==void 0&&ge(A)},this.setupRenderTarget=function(A){let T=A.texture,N=i.get(A),U=i.get(T);A.addEventListener("dispose",k);let S=A.textures,w=A.isWebGLCubeRenderTarget===!0,M=S.length>1;if(M||(U.__webglTexture===void 0&&(U.__webglTexture=a.createTexture()),U.__version=T.version,s.memory.textures++),w){N.__webglFramebuffer=[];for(let L=0;L<6;L++)if(T.mipmaps&&T.mipmaps.length>0){N.__webglFramebuffer[L]=[];for(let C=0;C<T.mipmaps.length;C++)N.__webglFramebuffer[L][C]=a.createFramebuffer()}else N.__webglFramebuffer[L]=a.createFramebuffer()}else{if(T.mipmaps&&T.mipmaps.length>0){N.__webglFramebuffer=[];for(let L=0;L<T.mipmaps.length;L++)N.__webglFramebuffer[L]=a.createFramebuffer()}else N.__webglFramebuffer=a.createFramebuffer();if(M)for(let L=0,C=S.length;L<C;L++){let Y=i.get(S[L]);Y.__webglTexture===void 0&&(Y.__webglTexture=a.createTexture(),s.memory.textures++)}if(A.samples>0&&xe(A)===!1){N.__webglMultisampledFramebuffer=a.createFramebuffer(),N.__webglColorRenderbuffer=[],t.bindFramebuffer(a.FRAMEBUFFER,N.__webglMultisampledFramebuffer);for(let L=0;L<S.length;L++){let C=S[L];N.__webglColorRenderbuffer[L]=a.createRenderbuffer(),a.bindRenderbuffer(a.RENDERBUFFER,N.__webglColorRenderbuffer[L]);let Y=r.convert(C.format,C.colorSpace),I=r.convert(C.type),Q=b(C.internalFormat,Y,I,C.colorSpace,A.isXRRenderTarget===!0),Z=X(A);a.renderbufferStorageMultisample(a.RENDERBUFFER,Z,Q,A.width,A.height),a.framebufferRenderbuffer(a.FRAMEBUFFER,a.COLOR_ATTACHMENT0+L,a.RENDERBUFFER,N.__webglColorRenderbuffer[L])}a.bindRenderbuffer(a.RENDERBUFFER,null),A.depthBuffer&&(N.__webglDepthRenderbuffer=a.createRenderbuffer(),ne(N.__webglDepthRenderbuffer,A,!0)),t.bindFramebuffer(a.FRAMEBUFFER,null)}}if(w){t.bindTexture(a.TEXTURE_CUBE_MAP,U.__webglTexture),H(a.TEXTURE_CUBE_MAP,T);for(let L=0;L<6;L++)if(T.mipmaps&&T.mipmaps.length>0)for(let C=0;C<T.mipmaps.length;C++)re(N.__webglFramebuffer[L][C],A,T,a.COLOR_ATTACHMENT0,a.TEXTURE_CUBE_MAP_POSITIVE_X+L,C);else re(N.__webglFramebuffer[L],A,T,a.COLOR_ATTACHMENT0,a.TEXTURE_CUBE_MAP_POSITIVE_X+L,0);f(T)&&v(a.TEXTURE_CUBE_MAP),t.unbindTexture()}else if(M){for(let L=0,C=S.length;L<C;L++){let Y=S[L],I=i.get(Y);t.bindTexture(a.TEXTURE_2D,I.__webglTexture),H(a.TEXTURE_2D,Y),re(N.__webglFramebuffer,A,Y,a.COLOR_ATTACHMENT0+L,a.TEXTURE_2D,0),f(Y)&&v(a.TEXTURE_2D)}t.unbindTexture()}else{let L=a.TEXTURE_2D;if((A.isWebGL3DRenderTarget||A.isWebGLArrayRenderTarget)&&(L=A.isWebGL3DRenderTarget?a.TEXTURE_3D:a.TEXTURE_2D_ARRAY),t.bindTexture(L,U.__webglTexture),H(L,T),T.mipmaps&&T.mipmaps.length>0)for(let C=0;C<T.mipmaps.length;C++)re(N.__webglFramebuffer[C],A,T,a.COLOR_ATTACHMENT0,L,C);else re(N.__webglFramebuffer,A,T,a.COLOR_ATTACHMENT0,L,0);f(T)&&v(L),t.unbindTexture()}A.depthBuffer&&ge(A)},this.updateRenderTargetMipmap=function(A){let T=A.textures;for(let N=0,U=T.length;N<U;N++){let S=T[N];if(f(S)){let w=g(A),M=i.get(S).__webglTexture;t.bindTexture(w,M),v(w),t.unbindTexture()}}},this.updateMultisampleRenderTarget=function(A){if(A.samples>0){if(xe(A)===!1){let T=A.textures,N=A.width,U=A.height,S=a.COLOR_BUFFER_BIT,w=A.stencilBuffer?a.DEPTH_STENCIL_ATTACHMENT:a.DEPTH_ATTACHMENT,M=i.get(A),L=T.length>1;if(L)for(let C=0;C<T.length;C++)t.bindFramebuffer(a.FRAMEBUFFER,M.__webglMultisampledFramebuffer),a.framebufferRenderbuffer(a.FRAMEBUFFER,a.COLOR_ATTACHMENT0+C,a.RENDERBUFFER,null),t.bindFramebuffer(a.FRAMEBUFFER,M.__webglFramebuffer),a.framebufferTexture2D(a.DRAW_FRAMEBUFFER,a.COLOR_ATTACHMENT0+C,a.TEXTURE_2D,null,0);t.bindFramebuffer(a.READ_FRAMEBUFFER,M.__webglMultisampledFramebuffer),t.bindFramebuffer(a.DRAW_FRAMEBUFFER,M.__webglFramebuffer);for(let C=0;C<T.length;C++){if(A.resolveDepthBuffer&&(A.depthBuffer&&(S|=a.DEPTH_BUFFER_BIT),A.stencilBuffer&&A.resolveStencilBuffer&&(S|=a.STENCIL_BUFFER_BIT)),L){a.framebufferRenderbuffer(a.READ_FRAMEBUFFER,a.COLOR_ATTACHMENT0,a.RENDERBUFFER,M.__webglColorRenderbuffer[C]);let Y=i.get(T[C]).__webglTexture;a.framebufferTexture2D(a.DRAW_FRAMEBUFFER,a.COLOR_ATTACHMENT0,a.TEXTURE_2D,Y,0)}a.blitFramebuffer(0,0,N,U,0,0,N,U,S,a.NEAREST),l===!0&&(Ae.length=0,ae.length=0,Ae.push(a.COLOR_ATTACHMENT0+C),A.depthBuffer&&A.resolveDepthBuffer===!1&&(Ae.push(w),ae.push(w),a.invalidateFramebuffer(a.DRAW_FRAMEBUFFER,ae)),a.invalidateFramebuffer(a.READ_FRAMEBUFFER,Ae))}if(t.bindFramebuffer(a.READ_FRAMEBUFFER,null),t.bindFramebuffer(a.DRAW_FRAMEBUFFER,null),L)for(let C=0;C<T.length;C++){t.bindFramebuffer(a.FRAMEBUFFER,M.__webglMultisampledFramebuffer),a.framebufferRenderbuffer(a.FRAMEBUFFER,a.COLOR_ATTACHMENT0+C,a.RENDERBUFFER,M.__webglColorRenderbuffer[C]);let Y=i.get(T[C]).__webglTexture;t.bindFramebuffer(a.FRAMEBUFFER,M.__webglFramebuffer),a.framebufferTexture2D(a.DRAW_FRAMEBUFFER,a.COLOR_ATTACHMENT0+C,a.TEXTURE_2D,Y,0)}t.bindFramebuffer(a.DRAW_FRAMEBUFFER,M.__webglMultisampledFramebuffer)}else if(A.depthBuffer&&A.resolveDepthBuffer===!1&&l){let T=A.stencilBuffer?a.DEPTH_STENCIL_ATTACHMENT:a.DEPTH_ATTACHMENT;a.invalidateFramebuffer(a.DRAW_FRAMEBUFFER,[T])}}},this.setupDepthRenderbuffer=ge,this.setupFrameBufferTexture=re,this.useMultisampledRTT=xe}function Mg(a,e){return{convert:function(t,i=""){let n,r=vt.getTransfer(i);if(t===qn)return a.UNSIGNED_BYTE;if(t===Lh)return a.UNSIGNED_SHORT_4_4_4_4;if(t===Ih)return a.UNSIGNED_SHORT_5_5_5_1;if(t===Fd)return a.UNSIGNED_INT_5_9_9_9_REV;if(t===zd)return a.BYTE;if(t===Nd)return a.SHORT;if(t===ts)return a.UNSIGNED_SHORT;if(t===Ph)return a.INT;if(t===ua)return a.UNSIGNED_INT;if(t===an)return a.FLOAT;if(t===Sa)return a.HALF_FLOAT;if(t===Od)return a.ALPHA;if(t===Jo)return a.RGB;if(t===rn)return a.RGBA;if(t===Bd)return a.LUMINANCE;if(t===Gd)return a.LUMINANCE_ALPHA;if(t===is)return a.DEPTH_COMPONENT;if(t===rr)return a.DEPTH_STENCIL;if(t===Dh)return a.RED;if(t===Uh)return a.RED_INTEGER;if(t===Vd)return a.RG;if(t===zh)return a.RG_INTEGER;if(t===Nh)return a.RGBA_INTEGER;if(t===vo||t===bo||t===xo||t===yo)if(r===Tt){if(n=e.get("WEBGL_compressed_texture_s3tc_srgb"),n===null)return null;if(t===vo)return n.COMPRESSED_SRGB_S3TC_DXT1_EXT;if(t===bo)return n.COMPRESSED_SRGB_ALPHA_S3TC_DXT1_EXT;if(t===xo)return n.COMPRESSED_SRGB_ALPHA_S3TC_DXT3_EXT;if(t===yo)return n.COMPRESSED_SRGB_ALPHA_S3TC_DXT5_EXT}else{if(n=e.get("WEBGL_compressed_texture_s3tc"),n===null)return null;if(t===vo)return n.COMPRESSED_RGB_S3TC_DXT1_EXT;if(t===bo)return n.COMPRESSED_RGBA_S3TC_DXT1_EXT;if(t===xo)return n.COMPRESSED_RGBA_S3TC_DXT3_EXT;if(t===yo)return n.COMPRESSED_RGBA_S3TC_DXT5_EXT}if(t===dc||t===pc||t===fc||t===mc){if(n=e.get("WEBGL_compressed_texture_pvrtc"),n===null)return null;if(t===dc)return n.COMPRESSED_RGB_PVRTC_4BPPV1_IMG;if(t===pc)return n.COMPRESSED_RGB_PVRTC_2BPPV1_IMG;if(t===fc)return n.COMPRESSED_RGBA_PVRTC_4BPPV1_IMG;if(t===mc)return n.COMPRESSED_RGBA_PVRTC_2BPPV1_IMG}if(t===gc||t===vc||t===bc){if(n=e.get("WEBGL_compressed_texture_etc"),n===null)return null;if(t===gc||t===vc)return r===Tt?n.COMPRESSED_SRGB8_ETC2:n.COMPRESSED_RGB8_ETC2;if(t===bc)return r===Tt?n.COMPRESSED_SRGB8_ALPHA8_ETC2_EAC:n.COMPRESSED_RGBA8_ETC2_EAC}if(t===xc||t===yc||t===_c||t===Mc||t===Sc||t===Tc||t===wc||t===Ec||t===Ac||t===Rc||t===Cc||t===kc||t===Pc||t===Lc){if(n=e.get("WEBGL_compressed_texture_astc"),n===null)return null;if(t===xc)return r===Tt?n.COMPRESSED_SRGB8_ALPHA8_ASTC_4x4_KHR:n.COMPRESSED_RGBA_ASTC_4x4_KHR;if(t===yc)return r===Tt?n.COMPRESSED_SRGB8_ALPHA8_ASTC_5x4_KHR:n.COMPRESSED_RGBA_ASTC_5x4_KHR;if(t===_c)return r===Tt?n.COMPRESSED_SRGB8_ALPHA8_ASTC_5x5_KHR:n.COMPRESSED_RGBA_ASTC_5x5_KHR;if(t===Mc)return r===Tt?n.COMPRESSED_SRGB8_ALPHA8_ASTC_6x5_KHR:n.COMPRESSED_RGBA_ASTC_6x5_KHR;if(t===Sc)return r===Tt?n.COMPRESSED_SRGB8_ALPHA8_ASTC_6x6_KHR:n.COMPRESSED_RGBA_ASTC_6x6_KHR;if(t===Tc)return r===Tt?n.COMPRESSED_SRGB8_ALPHA8_ASTC_8x5_KHR:n.COMPRESSED_RGBA_ASTC_8x5_KHR;if(t===wc)return r===Tt?n.COMPRESSED_SRGB8_ALPHA8_ASTC_8x6_KHR:n.COMPRESSED_RGBA_ASTC_8x6_KHR;if(t===Ec)return r===Tt?n.COMPRESSED_SRGB8_ALPHA8_ASTC_8x8_KHR:n.COMPRESSED_RGBA_ASTC_8x8_KHR;if(t===Ac)return r===Tt?n.COMPRESSED_SRGB8_ALPHA8_ASTC_10x5_KHR:n.COMPRESSED_RGBA_ASTC_10x5_KHR;if(t===Rc)return r===Tt?n.COMPRESSED_SRGB8_ALPHA8_ASTC_10x6_KHR:n.COMPRESSED_RGBA_ASTC_10x6_KHR;if(t===Cc)return r===Tt?n.COMPRESSED_SRGB8_ALPHA8_ASTC_10x8_KHR:n.COMPRESSED_RGBA_ASTC_10x8_KHR;if(t===kc)return r===Tt?n.COMPRESSED_SRGB8_ALPHA8_ASTC_10x10_KHR:n.COMPRESSED_RGBA_ASTC_10x10_KHR;if(t===Pc)return r===Tt?n.COMPRESSED_SRGB8_ALPHA8_ASTC_12x10_KHR:n.COMPRESSED_RGBA_ASTC_12x10_KHR;if(t===Lc)return r===Tt?n.COMPRESSED_SRGB8_ALPHA8_ASTC_12x12_KHR:n.COMPRESSED_RGBA_ASTC_12x12_KHR}if(t===_o||t===Ic||t===Dc){if(n=e.get("EXT_texture_compression_bptc"),n===null)return null;if(t===_o)return r===Tt?n.COMPRESSED_SRGB_ALPHA_BPTC_UNORM_EXT:n.COMPRESSED_RGBA_BPTC_UNORM_EXT;if(t===Ic)return n.COMPRESSED_RGB_BPTC_SIGNED_FLOAT_EXT;if(t===Dc)return n.COMPRESSED_RGB_BPTC_UNSIGNED_FLOAT_EXT}if(t===qd||t===Uc||t===zc||t===Nc){if(n=e.get("EXT_texture_compression_rgtc"),n===null)return null;if(t===_o)return n.COMPRESSED_RED_RGTC1_EXT;if(t===Uc)return n.COMPRESSED_SIGNED_RED_RGTC1_EXT;if(t===zc)return n.COMPRESSED_RED_GREEN_RGTC2_EXT;if(t===Nc)return n.COMPRESSED_SIGNED_RED_GREEN_RGTC2_EXT}return t===ar?a.UNSIGNED_INT_24_8:a[t]!==void 0?a[t]:null}}}var Qc=class extends si{constructor(e=[]){super(),this.isArrayCamera=!0,this.cameras=e}},xt=class extends Xt{constructor(){super(),this.isGroup=!0,this.type="Group"}},Sg={type:"move"},Jr=class{constructor(){this._targetRay=null,this._grip=null,this._hand=null}getHandSpace(){return this._hand===null&&(this._hand=new xt,this._hand.matrixAutoUpdate=!1,this._hand.visible=!1,this._hand.joints={},this._hand.inputState={pinching:!1}),this._hand}getTargetRaySpace(){return this._targetRay===null&&(this._targetRay=new xt,this._targetRay.matrixAutoUpdate=!1,this._targetRay.visible=!1,this._targetRay.hasLinearVelocity=!1,this._targetRay.linearVelocity=new R,this._targetRay.hasAngularVelocity=!1,this._targetRay.angularVelocity=new R),this._targetRay}getGripSpace(){return this._grip===null&&(this._grip=new xt,this._grip.matrixAutoUpdate=!1,this._grip.visible=!1,this._grip.hasLinearVelocity=!1,this._grip.linearVelocity=new R,this._grip.hasAngularVelocity=!1,this._grip.angularVelocity=new R),this._grip}dispatchEvent(e){return this._targetRay!==null&&this._targetRay.dispatchEvent(e),this._grip!==null&&this._grip.dispatchEvent(e),this._hand!==null&&this._hand.dispatchEvent(e),this}connect(e){if(e&&e.hand){let t=this._hand;if(t)for(let i of e.hand.values())this._getHandJoint(t,i)}return this.dispatchEvent({type:"connected",data:e}),this}disconnect(e){return this.dispatchEvent({type:"disconnected",data:e}),this._targetRay!==null&&(this._targetRay.visible=!1),this._grip!==null&&(this._grip.visible=!1),this._hand!==null&&(this._hand.visible=!1),this}update(e,t,i){let n=null,r=null,s=null,o=this._targetRay,l=this._grip,c=this._hand;if(e&&t.session.visibilityState!=="visible-blurred"){if(c&&e.hand){s=!0;for(let x of e.hand.values()){let f=t.getJointPose(x,i),v=this._getHandJoint(c,x);f!==null&&(v.matrix.fromArray(f.transform.matrix),v.matrix.decompose(v.position,v.rotation,v.scale),v.matrixWorldNeedsUpdate=!0,v.jointRadius=f.radius),v.visible=f!==null}let h=c.joints["index-finger-tip"],u=c.joints["thumb-tip"],d=h.position.distanceTo(u.position),p=.02,m=.005;c.inputState.pinching&&d>p+m?(c.inputState.pinching=!1,this.dispatchEvent({type:"pinchend",handedness:e.handedness,target:this})):!c.inputState.pinching&&d<=p-m&&(c.inputState.pinching=!0,this.dispatchEvent({type:"pinchstart",handedness:e.handedness,target:this}))}else l!==null&&e.gripSpace&&(r=t.getPose(e.gripSpace,i),r!==null&&(l.matrix.fromArray(r.transform.matrix),l.matrix.decompose(l.position,l.rotation,l.scale),l.matrixWorldNeedsUpdate=!0,r.linearVelocity?(l.hasLinearVelocity=!0,l.linearVelocity.copy(r.linearVelocity)):l.hasLinearVelocity=!1,r.angularVelocity?(l.hasAngularVelocity=!0,l.angularVelocity.copy(r.angularVelocity)):l.hasAngularVelocity=!1));o!==null&&(n=t.getPose(e.targetRaySpace,i),n===null&&r!==null&&(n=r),n!==null&&(o.matrix.fromArray(n.transform.matrix),o.matrix.decompose(o.position,o.rotation,o.scale),o.matrixWorldNeedsUpdate=!0,n.linearVelocity?(o.hasLinearVelocity=!0,o.linearVelocity.copy(n.linearVelocity)):o.hasLinearVelocity=!1,n.angularVelocity?(o.hasAngularVelocity=!0,o.angularVelocity.copy(n.angularVelocity)):o.hasAngularVelocity=!1,this.dispatchEvent(Sg)))}return o!==null&&(o.visible=n!==null),l!==null&&(l.visible=r!==null),c!==null&&(c.visible=s!==null),this}_getHandJoint(e,t){if(e.joints[t.jointName]===void 0){let i=new xt;i.matrixAutoUpdate=!1,i.visible=!1,e.joints[t.jointName]=i,e.add(i)}return e.joints[t.jointName]}},eh=class{constructor(){this.texture=null,this.mesh=null,this.depthNear=0,this.depthFar=0}init(e,t,i){if(this.texture===null){let n=new gi;e.properties.get(n).__webglTexture=t.texture,t.depthNear==i.depthNear&&t.depthFar==i.depthFar||(this.depthNear=t.depthNear,this.depthFar=t.depthFar),this.texture=n}}getMesh(e){if(this.texture!==null&&this.mesh===null){let t=e.cameras[0].viewport,i=new Zt({vertexShader:`
void main() {

	gl_Position = vec4( position, 1.0 );

}`,fragmentShader:`
uniform sampler2DArray depthColor;
uniform float depthWidth;
uniform float depthHeight;

void main() {

	vec2 coord = vec2( gl_FragCoord.x / depthWidth, gl_FragCoord.y / depthHeight );

	if ( coord.x >= 1.0 ) {

		gl_FragDepth = texture( depthColor, vec3( coord.x - 1.0, coord.y, 1 ) ).r;

	} else {

		gl_FragDepth = texture( depthColor, vec3( coord.x, coord.y, 0 ) ).r;

	}

}`,uniforms:{depthColor:{value:this.texture},depthWidth:{value:t.z},depthHeight:{value:t.w}}});this.mesh=new ze(new Mt(20,20),i)}return this.mesh}reset(){this.texture=null,this.mesh=null}getDepthTexture(){return this.texture}},th=class extends Hn{constructor(e,t){super();let i=this,n=null,r=1,s=null,o="local-floor",l=1,c=null,h=null,u=null,d=null,p=null,m=null,x=new eh,f=t.getContextAttributes(),v=null,g=null,b=[],y=[],E=new fe,_=null,k=new si;k.viewport=new yt;let D=new si;D.viewport=new yt;let z=[k,D],O=new Qc,B=null,G=null;function $(ae){let X=y.indexOf(ae.inputSource);if(X===-1)return;let xe=b[X];xe!==void 0&&(xe.update(ae.inputSource,ae.frame,c||s),xe.dispatchEvent({type:ae.type,data:ae.inputSource}))}function H(){n.removeEventListener("select",$),n.removeEventListener("selectstart",$),n.removeEventListener("selectend",$),n.removeEventListener("squeeze",$),n.removeEventListener("squeezestart",$),n.removeEventListener("squeezeend",$),n.removeEventListener("end",H),n.removeEventListener("inputsourceschange",W);for(let ae=0;ae<b.length;ae++){let X=y[ae];X!==null&&(y[ae]=null,b[ae].disconnect(X))}B=null,G=null,x.reset(),e.setRenderTarget(v),p=null,d=null,u=null,n=null,g=null,Ae.stop(),i.isPresenting=!1,e.setPixelRatio(_),e.setSize(E.width,E.height,!1),i.dispatchEvent({type:"sessionend"})}function W(ae){for(let X=0;X<ae.removed.length;X++){let xe=ae.removed[X],ie=y.indexOf(xe);ie>=0&&(y[ie]=null,b[ie].disconnect(xe))}for(let X=0;X<ae.added.length;X++){let xe=ae.added[X],ie=y.indexOf(xe);if(ie===-1){for(let A=0;A<b.length;A++){if(A>=y.length){y.push(xe),ie=A;break}if(y[A]===null){y[A]=xe,ie=A;break}}if(ie===-1)break}let de=b[ie];de&&de.connect(xe)}}this.cameraAutoUpdate=!0,this.enabled=!1,this.isPresenting=!1,this.getController=function(ae){let X=b[ae];return X===void 0&&(X=new Jr,b[ae]=X),X.getTargetRaySpace()},this.getControllerGrip=function(ae){let X=b[ae];return X===void 0&&(X=new Jr,b[ae]=X),X.getGripSpace()},this.getHand=function(ae){let X=b[ae];return X===void 0&&(X=new Jr,b[ae]=X),X.getHandSpace()},this.setFramebufferScaleFactor=function(ae){r=ae,i.isPresenting===!0&&console.warn("THREE.WebXRManager: Cannot change framebuffer scale while presenting.")},this.setReferenceSpaceType=function(ae){o=ae,i.isPresenting===!0&&console.warn("THREE.WebXRManager: Cannot change reference space type while presenting.")},this.getReferenceSpace=function(){return c||s},this.setReferenceSpace=function(ae){c=ae},this.getBaseLayer=function(){return d!==null?d:p},this.getBinding=function(){return u},this.getFrame=function(){return m},this.getSession=function(){return n},this.setSession=async function(ae){if(n=ae,n!==null){if(v=e.getRenderTarget(),n.addEventListener("select",$),n.addEventListener("selectstart",$),n.addEventListener("selectend",$),n.addEventListener("squeeze",$),n.addEventListener("squeezestart",$),n.addEventListener("squeezeend",$),n.addEventListener("end",H),n.addEventListener("inputsourceschange",W),f.xrCompatible!==!0&&await t.makeXRCompatible(),_=e.getPixelRatio(),e.getSize(E),n.renderState.layers===void 0){let X={antialias:f.antialias,alpha:!0,depth:f.depth,stencil:f.stencil,framebufferScaleFactor:r};p=new XRWebGLLayer(n,t,X),n.updateRenderState({baseLayer:p}),e.setPixelRatio(1),e.setSize(p.framebufferWidth,p.framebufferHeight,!1),g=new Yi(p.framebufferWidth,p.framebufferHeight,{format:rn,type:qn,colorSpace:e.outputColorSpace,stencilBuffer:f.stencil})}else{let X=null,xe=null,ie=null;f.depth&&(ie=f.stencil?t.DEPTH24_STENCIL8:t.DEPTH_COMPONENT24,X=f.stencil?rr:is,xe=f.stencil?ar:ua);let de={colorFormat:t.RGBA8,depthFormat:ie,scaleFactor:r};u=new XRWebGLBinding(n,t),d=u.createProjectionLayer(de),n.updateRenderState({layers:[d]}),e.setPixelRatio(1),e.setSize(d.textureWidth,d.textureHeight,!1),g=new Yi(d.textureWidth,d.textureHeight,{format:rn,type:qn,depthTexture:new ko(d.textureWidth,d.textureHeight,xe,void 0,void 0,void 0,void 0,void 0,void 0,X),stencilBuffer:f.stencil,colorSpace:e.outputColorSpace,samples:f.antialias?4:0,resolveDepthBuffer:d.ignoreDepthValues===!1})}g.isXRRenderTarget=!0,this.setFoveation(l),c=null,s=await n.requestReferenceSpace(o),Ae.setContext(n),Ae.start(),i.isPresenting=!0,i.dispatchEvent({type:"sessionstart"})}},this.getEnvironmentBlendMode=function(){if(n!==null)return n.environmentBlendMode},this.getDepthTexture=function(){return x.getDepthTexture()};let j=new R,re=new R;function ne(ae,X){X===null?ae.matrixWorld.copy(ae.matrix):ae.matrixWorld.multiplyMatrices(X.matrixWorld,ae.matrix),ae.matrixWorldInverse.copy(ae.matrixWorld).invert()}this.updateCamera=function(ae){if(n===null)return;let X=ae.near,xe=ae.far;x.texture!==null&&(x.depthNear>0&&(X=x.depthNear),x.depthFar>0&&(xe=x.depthFar)),O.near=D.near=k.near=X,O.far=D.far=k.far=xe,B===O.near&&G===O.far||(n.updateRenderState({depthNear:O.near,depthFar:O.far}),B=O.near,G=O.far),k.layers.mask=2|ae.layers.mask,D.layers.mask=4|ae.layers.mask,O.layers.mask=k.layers.mask|D.layers.mask;let ie=ae.parent,de=O.cameras;ne(O,ie);for(let A=0;A<de.length;A++)ne(de[A],ie);de.length===2?(function(A,T,N){j.setFromMatrixPosition(T.matrixWorld),re.setFromMatrixPosition(N.matrixWorld);let U=j.distanceTo(re),S=T.projectionMatrix.elements,w=N.projectionMatrix.elements,M=S[14]/(S[10]-1),L=S[14]/(S[10]+1),C=(S[9]+1)/S[5],Y=(S[9]-1)/S[5],I=(S[8]-1)/S[0],Q=(w[8]+1)/w[0],Z=M*I,ce=M*Q,_e=U/(-I+Q),ve=_e*-I;if(T.matrixWorld.decompose(A.position,A.quaternion,A.scale),A.translateX(ve),A.translateZ(_e),A.matrixWorld.compose(A.position,A.quaternion,A.scale),A.matrixWorldInverse.copy(A.matrixWorld).invert(),S[10]===-1)A.projectionMatrix.copy(T.projectionMatrix),A.projectionMatrixInverse.copy(T.projectionMatrixInverse);else{let Pe=M+_e,Oe=L+_e,He=Z-ve,je=ce+(U-ve),De=C*L/Oe*Pe,Ke=Y*L/Oe*Pe;A.projectionMatrix.makePerspective(He,je,De,Ke,Pe,Oe),A.projectionMatrixInverse.copy(A.projectionMatrix).invert()}})(O,k,D):O.projectionMatrix.copy(k.projectionMatrix),(function(A,T,N){N===null?A.matrix.copy(T.matrixWorld):(A.matrix.copy(N.matrixWorld),A.matrix.invert(),A.matrix.multiply(T.matrixWorld)),A.matrix.decompose(A.position,A.quaternion,A.scale),A.updateMatrixWorld(!0),A.projectionMatrix.copy(T.projectionMatrix),A.projectionMatrixInverse.copy(T.projectionMatrixInverse),A.isPerspectiveCamera&&(A.fov=2*or*Math.atan(1/A.projectionMatrix.elements[5]),A.zoom=1)})(ae,O,ie)},this.getCamera=function(){return O},this.getFoveation=function(){if(d!==null||p!==null)return l},this.setFoveation=function(ae){l=ae,d!==null&&(d.fixedFoveation=ae),p!==null&&p.fixedFoveation!==void 0&&(p.fixedFoveation=ae)},this.hasDepthSensing=function(){return x.texture!==null},this.getDepthSensingMesh=function(){return x.getMesh(O)};let ge=null,Ae=new Yd;Ae.setAnimationLoop((function(ae,X){if(h=X.getViewerPose(c||s),m=X,h!==null){let xe=h.views;p!==null&&(e.setRenderTargetFramebuffer(g,p.framebuffer),e.setRenderTarget(g));let ie=!1;xe.length!==O.cameras.length&&(O.cameras.length=0,ie=!0);for(let A=0;A<xe.length;A++){let T=xe[A],N=null;if(p!==null)N=p.getViewport(T);else{let S=u.getViewSubImage(d,T);N=S.viewport,A===0&&(e.setRenderTargetTextures(g,S.colorTexture,d.ignoreDepthValues?void 0:S.depthStencilTexture),e.setRenderTarget(g))}let U=z[A];U===void 0&&(U=new si,U.layers.enable(A),U.viewport=new yt,z[A]=U),U.matrix.fromArray(T.transform.matrix),U.matrix.decompose(U.position,U.quaternion,U.scale),U.projectionMatrix.fromArray(T.projectionMatrix),U.projectionMatrixInverse.copy(U.projectionMatrix).invert(),U.viewport.set(N.x,N.y,N.width,N.height),A===0&&(O.matrix.copy(U.matrix),O.matrix.decompose(O.position,O.quaternion,O.scale)),ie===!0&&O.cameras.push(U)}let de=n.enabledFeatures;if(de&&de.includes("depth-sensing")){let A=u.getDepthInformation(xe[0]);A&&A.isValid&&A.texture&&x.init(e,A,n.renderState)}}for(let xe=0;xe<b.length;xe++){let ie=y[xe],de=b[xe];ie!==null&&de!==void 0&&de.update(ie,X,c||s)}ge&&ge(ae,X),X.detectedPlanes&&i.dispatchEvent({type:"planesdetected",data:X}),m=null})),this.setAnimationLoop=function(ae){ge=ae},this.dispose=function(){}}},oa=new ki,Tg=new et;function wg(a,e){function t(n,r){n.matrixAutoUpdate===!0&&n.updateMatrix(),r.value.copy(n.matrix)}function i(n,r){n.opacity.value=r.opacity,r.color&&n.diffuse.value.copy(r.color),r.emissive&&n.emissive.value.copy(r.emissive).multiplyScalar(r.emissiveIntensity),r.map&&(n.map.value=r.map,t(r.map,n.mapTransform)),r.alphaMap&&(n.alphaMap.value=r.alphaMap,t(r.alphaMap,n.alphaMapTransform)),r.bumpMap&&(n.bumpMap.value=r.bumpMap,t(r.bumpMap,n.bumpMapTransform),n.bumpScale.value=r.bumpScale,r.side===1&&(n.bumpScale.value*=-1)),r.normalMap&&(n.normalMap.value=r.normalMap,t(r.normalMap,n.normalMapTransform),n.normalScale.value.copy(r.normalScale),r.side===1&&n.normalScale.value.negate()),r.displacementMap&&(n.displacementMap.value=r.displacementMap,t(r.displacementMap,n.displacementMapTransform),n.displacementScale.value=r.displacementScale,n.displacementBias.value=r.displacementBias),r.emissiveMap&&(n.emissiveMap.value=r.emissiveMap,t(r.emissiveMap,n.emissiveMapTransform)),r.specularMap&&(n.specularMap.value=r.specularMap,t(r.specularMap,n.specularMapTransform)),r.alphaTest>0&&(n.alphaTest.value=r.alphaTest);let s=e.get(r),o=s.envMap,l=s.envMapRotation;o&&(n.envMap.value=o,oa.copy(l),oa.x*=-1,oa.y*=-1,oa.z*=-1,o.isCubeTexture&&o.isRenderTargetTexture===!1&&(oa.y*=-1,oa.z*=-1),n.envMapRotation.value.setFromMatrix4(Tg.makeRotationFromEuler(oa)),n.flipEnvMap.value=o.isCubeTexture&&o.isRenderTargetTexture===!1?-1:1,n.reflectivity.value=r.reflectivity,n.ior.value=r.ior,n.refractionRatio.value=r.refractionRatio),r.lightMap&&(n.lightMap.value=r.lightMap,n.lightMapIntensity.value=r.lightMapIntensity,t(r.lightMap,n.lightMapTransform)),r.aoMap&&(n.aoMap.value=r.aoMap,n.aoMapIntensity.value=r.aoMapIntensity,t(r.aoMap,n.aoMapTransform))}return{refreshFogUniforms:function(n,r){r.color.getRGB(n.fogColor.value,Xd(a)),r.isFog?(n.fogNear.value=r.near,n.fogFar.value=r.far):r.isFogExp2&&(n.fogDensity.value=r.density)},refreshMaterialUniforms:function(n,r,s,o,l){r.isMeshBasicMaterial||r.isMeshLambertMaterial?i(n,r):r.isMeshToonMaterial?(i(n,r),(function(c,h){h.gradientMap&&(c.gradientMap.value=h.gradientMap)})(n,r)):r.isMeshPhongMaterial?(i(n,r),(function(c,h){c.specular.value.copy(h.specular),c.shininess.value=Math.max(h.shininess,1e-4)})(n,r)):r.isMeshStandardMaterial?(i(n,r),(function(c,h){c.metalness.value=h.metalness,h.metalnessMap&&(c.metalnessMap.value=h.metalnessMap,t(h.metalnessMap,c.metalnessMapTransform)),c.roughness.value=h.roughness,h.roughnessMap&&(c.roughnessMap.value=h.roughnessMap,t(h.roughnessMap,c.roughnessMapTransform)),h.envMap&&(c.envMapIntensity.value=h.envMapIntensity)})(n,r),r.isMeshPhysicalMaterial&&(function(c,h,u){c.ior.value=h.ior,h.sheen>0&&(c.sheenColor.value.copy(h.sheenColor).multiplyScalar(h.sheen),c.sheenRoughness.value=h.sheenRoughness,h.sheenColorMap&&(c.sheenColorMap.value=h.sheenColorMap,t(h.sheenColorMap,c.sheenColorMapTransform)),h.sheenRoughnessMap&&(c.sheenRoughnessMap.value=h.sheenRoughnessMap,t(h.sheenRoughnessMap,c.sheenRoughnessMapTransform))),h.clearcoat>0&&(c.clearcoat.value=h.clearcoat,c.clearcoatRoughness.value=h.clearcoatRoughness,h.clearcoatMap&&(c.clearcoatMap.value=h.clearcoatMap,t(h.clearcoatMap,c.clearcoatMapTransform)),h.clearcoatRoughnessMap&&(c.clearcoatRoughnessMap.value=h.clearcoatRoughnessMap,t(h.clearcoatRoughnessMap,c.clearcoatRoughnessMapTransform)),h.clearcoatNormalMap&&(c.clearcoatNormalMap.value=h.clearcoatNormalMap,t(h.clearcoatNormalMap,c.clearcoatNormalMapTransform),c.clearcoatNormalScale.value.copy(h.clearcoatNormalScale),h.side===1&&c.clearcoatNormalScale.value.negate())),h.dispersion>0&&(c.dispersion.value=h.dispersion),h.iridescence>0&&(c.iridescence.value=h.iridescence,c.iridescenceIOR.value=h.iridescenceIOR,c.iridescenceThicknessMinimum.value=h.iridescenceThicknessRange[0],c.iridescenceThicknessMaximum.value=h.iridescenceThicknessRange[1],h.iridescenceMap&&(c.iridescenceMap.value=h.iridescenceMap,t(h.iridescenceMap,c.iridescenceMapTransform)),h.iridescenceThicknessMap&&(c.iridescenceThicknessMap.value=h.iridescenceThicknessMap,t(h.iridescenceThicknessMap,c.iridescenceThicknessMapTransform))),h.transmission>0&&(c.transmission.value=h.transmission,c.transmissionSamplerMap.value=u.texture,c.transmissionSamplerSize.value.set(u.width,u.height),h.transmissionMap&&(c.transmissionMap.value=h.transmissionMap,t(h.transmissionMap,c.transmissionMapTransform)),c.thickness.value=h.thickness,h.thicknessMap&&(c.thicknessMap.value=h.thicknessMap,t(h.thicknessMap,c.thicknessMapTransform)),c.attenuationDistance.value=h.attenuationDistance,c.attenuationColor.value.copy(h.attenuationColor)),h.anisotropy>0&&(c.anisotropyVector.value.set(h.anisotropy*Math.cos(h.anisotropyRotation),h.anisotropy*Math.sin(h.anisotropyRotation)),h.anisotropyMap&&(c.anisotropyMap.value=h.anisotropyMap,t(h.anisotropyMap,c.anisotropyMapTransform))),c.specularIntensity.value=h.specularIntensity,c.specularColor.value.copy(h.specularColor),h.specularColorMap&&(c.specularColorMap.value=h.specularColorMap,t(h.specularColorMap,c.specularColorMapTransform)),h.specularIntensityMap&&(c.specularIntensityMap.value=h.specularIntensityMap,t(h.specularIntensityMap,c.specularIntensityMapTransform))})(n,r,l)):r.isMeshMatcapMaterial?(i(n,r),(function(c,h){h.matcap&&(c.matcap.value=h.matcap)})(n,r)):r.isMeshDepthMaterial?i(n,r):r.isMeshDistanceMaterial?(i(n,r),(function(c,h){let u=e.get(h).light;c.referencePosition.value.setFromMatrixPosition(u.matrixWorld),c.nearDistance.value=u.shadow.camera.near,c.farDistance.value=u.shadow.camera.far})(n,r)):r.isMeshNormalMaterial?i(n,r):r.isLineBasicMaterial?((function(c,h){c.diffuse.value.copy(h.color),c.opacity.value=h.opacity,h.map&&(c.map.value=h.map,t(h.map,c.mapTransform))})(n,r),r.isLineDashedMaterial&&(function(c,h){c.dashSize.value=h.dashSize,c.totalSize.value=h.dashSize+h.gapSize,c.scale.value=h.scale})(n,r)):r.isPointsMaterial?(function(c,h,u,d){c.diffuse.value.copy(h.color),c.opacity.value=h.opacity,c.size.value=h.size*u,c.scale.value=.5*d,h.map&&(c.map.value=h.map,t(h.map,c.uvTransform)),h.alphaMap&&(c.alphaMap.value=h.alphaMap,t(h.alphaMap,c.alphaMapTransform)),h.alphaTest>0&&(c.alphaTest.value=h.alphaTest)})(n,r,s,o):r.isSpriteMaterial?(function(c,h){c.diffuse.value.copy(h.color),c.opacity.value=h.opacity,c.rotation.value=h.rotation,h.map&&(c.map.value=h.map,t(h.map,c.mapTransform)),h.alphaMap&&(c.alphaMap.value=h.alphaMap,t(h.alphaMap,c.alphaMapTransform)),h.alphaTest>0&&(c.alphaTest.value=h.alphaTest)})(n,r):r.isShadowMaterial?(n.color.value.copy(r.color),n.opacity.value=r.opacity):r.isShaderMaterial&&(r.uniformsNeedUpdate=!1)}}}function Eg(a,e,t,i){let n={},r={},s=[],o=a.getParameter(a.MAX_UNIFORM_BUFFER_BINDINGS);function l(u,d,p,m){let x=u.value,f=d+"_"+p;if(m[f]===void 0)return m[f]=typeof x=="number"||typeof x=="boolean"?x:x.clone(),!0;{let v=m[f];if(typeof x=="number"||typeof x=="boolean"){if(v!==x)return m[f]=x,!0}else if(v.equals(x)===!1)return v.copy(x),!0}return!1}function c(u){let d={boundary:0,storage:0};return typeof u=="number"||typeof u=="boolean"?(d.boundary=4,d.storage=4):u.isVector2?(d.boundary=8,d.storage=8):u.isVector3||u.isColor?(d.boundary=16,d.storage=12):u.isVector4?(d.boundary=16,d.storage=16):u.isMatrix3?(d.boundary=48,d.storage=48):u.isMatrix4?(d.boundary=64,d.storage=64):u.isTexture?console.warn("THREE.WebGLRenderer: Texture samplers can not be part of an uniforms group."):console.warn("THREE.WebGLRenderer: Unsupported uniform value type.",u),d}function h(u){let d=u.target;d.removeEventListener("dispose",h);let p=s.indexOf(d.__bindingPointIndex);s.splice(p,1),a.deleteBuffer(n[d.id]),delete n[d.id],delete r[d.id]}return{bind:function(u,d){let p=d.program;i.uniformBlockBinding(u,p)},update:function(u,d){let p=n[u.id];p===void 0&&((function(f){let v=f.uniforms,g=0,b=16;for(let E=0,_=v.length;E<_;E++){let k=Array.isArray(v[E])?v[E]:[v[E]];for(let D=0,z=k.length;D<z;D++){let O=k[D],B=Array.isArray(O.value)?O.value:[O.value];for(let G=0,$=B.length;G<$;G++){let H=c(B[G]),W=g%b,j=W%H.boundary,re=W+j;g+=j,re!==0&&b-re<H.storage&&(g+=b-re),O.__data=new Float32Array(H.storage/Float32Array.BYTES_PER_ELEMENT),O.__offset=g,g+=H.storage}}}let y=g%b;y>0&&(g+=b-y),f.__size=g,f.__cache={}})(u),p=(function(f){let v=(function(){for(let E=0;E<o;E++)if(s.indexOf(E)===-1)return s.push(E),E;return console.error("THREE.WebGLRenderer: Maximum number of simultaneously usable uniforms groups reached."),0})();f.__bindingPointIndex=v;let g=a.createBuffer(),b=f.__size,y=f.usage;return a.bindBuffer(a.UNIFORM_BUFFER,g),a.bufferData(a.UNIFORM_BUFFER,b,y),a.bindBuffer(a.UNIFORM_BUFFER,null),a.bindBufferBase(a.UNIFORM_BUFFER,v,g),g})(u),n[u.id]=p,u.addEventListener("dispose",h));let m=d.program;i.updateUBOMapping(u,m);let x=e.render.frame;r[u.id]!==x&&((function(f){let v=n[f.id],g=f.uniforms,b=f.__cache;a.bindBuffer(a.UNIFORM_BUFFER,v);for(let y=0,E=g.length;y<E;y++){let _=Array.isArray(g[y])?g[y]:[g[y]];for(let k=0,D=_.length;k<D;k++){let z=_[k];if(l(z,y,k,b)===!0){let O=z.__offset,B=Array.isArray(z.value)?z.value:[z.value],G=0;for(let $=0;$<B.length;$++){let H=B[$],W=c(H);typeof H=="number"||typeof H=="boolean"?(z.__data[0]=H,a.bufferSubData(a.UNIFORM_BUFFER,O+G,z.__data)):H.isMatrix3?(z.__data[0]=H.elements[0],z.__data[1]=H.elements[1],z.__data[2]=H.elements[2],z.__data[3]=0,z.__data[4]=H.elements[3],z.__data[5]=H.elements[4],z.__data[6]=H.elements[5],z.__data[7]=0,z.__data[8]=H.elements[6],z.__data[9]=H.elements[7],z.__data[10]=H.elements[8],z.__data[11]=0):(H.toArray(z.__data,G),G+=W.storage/Float32Array.BYTES_PER_ELEMENT)}a.bufferSubData(a.UNIFORM_BUFFER,O,z.__data)}}}a.bindBuffer(a.UNIFORM_BUFFER,null)})(u),r[u.id]=x)},dispose:function(){for(let u in n)a.deleteBuffer(n[u]);s=[],n={},r={}}}}var Po=class{constructor(e={}){let{canvas:t=zf(),context:i=null,depth:n=!0,stencil:r=!1,alpha:s=!1,antialias:o=!1,premultipliedAlpha:l=!0,preserveDrawingBuffer:c=!1,powerPreference:h="default",failIfMajorPerformanceCaveat:u=!1,reverseDepthBuffer:d=!1}=e,p;if(this.isWebGLRenderer=!0,i!==null){if(typeof WebGLRenderingContext<"u"&&i instanceof WebGLRenderingContext)throw new Error("THREE.WebGLRenderer: WebGL 1 is not supported since r163.");p=i.getContextAttributes().alpha}else p=s;let m=new Uint32Array(4),x=new Int32Array(4),f=null,v=null,g=[],b=[];this.domElement=t,this.debug={checkShaderErrors:!0,onShaderError:null},this.autoClear=!0,this.autoClearColor=!0,this.autoClearDepth=!0,this.autoClearStencil=!0,this.sortObjects=!0,this.clippingPlanes=[],this.localClippingEnabled=!1,this._outputColorSpace=Bt,this.toneMapping=0,this.toneMappingExposure=1;let y=this,E=!1,_=0,k=0,D=null,z=-1,O=null,B=new yt,G=new yt,$=null,H=new ue(0),W=0,j=t.width,re=t.height,ne=1,ge=null,Ae=null,ae=new yt(0,0,j,re),X=new yt(0,0,j,re),xe=!1,ie=new hr,de=!1,A=!1,T=new et,N=new et,U=new R,S=new yt,w={background:null,fog:null,environment:null,overrideMaterial:null,isScene:!0},M=!1;function L(){return D===null?ne:1}let C,Y,I,Q,Z,ce,_e,ve,Pe,Oe,He,je,De,Ke,J,he,le,Te,ee,be,ye,q,me,Ee,F=i;function Fe(P,K){return t.getContext(P,K)}try{let P={alpha:!0,depth:n,stencil:r,antialias:o,premultipliedAlpha:l,preserveDrawingBuffer:c,powerPreference:h,failIfMajorPerformanceCaveat:u};if("setAttribute"in t&&t.setAttribute("data-engine","three.js r170"),t.addEventListener("webglcontextlost",Be,!1),t.addEventListener("webglcontextrestored",Ue,!1),t.addEventListener("webglcontextcreationerror",st,!1),F===null){let K="webgl2";if(F=Fe(K,P),F===null)throw Fe(K)?new Error("Error creating WebGL context with your selected attributes."):new Error("Error creating WebGL context.")}}catch(P){throw console.error("THREE.WebGLRenderer: "+P.message),P}function we(){C=new om(F),C.init(),q=new Mg(F,C),Y=new nm(F,C,e,q),I=new yg(F,C),Y.reverseDepthBuffer&&d&&I.buffers.depth.setReversed(!0),Q=new hm(F),Z=new hg,ce=new _g(F,C,I,Z,Y,q,Q),_e=new rm(y),ve=new sm(y),Pe=new Zf(F),me=new tm(F,Pe),Oe=new lm(F,Pe,Q,me),He=new dm(F,Oe,Pe,Q),ee=new um(F,Y,ce),he=new am(Z),je=new cg(y,_e,ve,C,Y,me,he),De=new wg(y,Z),Ke=new dg,J=new vg(C),Te=new em(y,_e,ve,I,He,p,l),le=new bg(y,He,Y),Ee=new Eg(F,Q,Y,I),be=new im(F,C,Q),ye=new cm(F,C,Q),Q.programs=je.programs,y.capabilities=Y,y.extensions=C,y.properties=Z,y.renderLists=Ke,y.shadowMap=le,y.state=I,y.info=Q}we();let Ce=new th(y,F);function Be(P){P.preventDefault(),console.log("THREE.WebGLRenderer: Context Lost."),E=!0}function Ue(){console.log("THREE.WebGLRenderer: Context Restored."),E=!1;let P=Q.autoReset,K=le.enabled,oe=le.autoUpdate,pe=le.needsUpdate,te=le.type;we(),Q.autoReset=P,le.enabled=K,le.autoUpdate=oe,le.needsUpdate=pe,le.type=te}function st(P){console.error("THREE.WebGLRenderer: A WebGL context could not be created. Reason: ",P.statusMessage)}function Lt(P){let K=P.target;K.removeEventListener("dispose",Lt),(function(oe){(function(pe){let te=Z.get(pe).programs;te!==void 0&&(te.forEach((function(Me){je.releaseProgram(Me)})),pe.isShaderMaterial&&je.releaseShaderCache(pe))})(oe),Z.remove(oe)})(K)}function ii(P,K,oe){P.transparent===!0&&P.side===2&&P.forceSinglePass===!1?(P.side=1,P.needsUpdate=!0,mn(P,K,oe),P.side=0,P.needsUpdate=!0,mn(P,K,oe),P.side=2):mn(P,K,oe)}this.xr=Ce,this.getContext=function(){return F},this.getContextAttributes=function(){return F.getContextAttributes()},this.forceContextLoss=function(){let P=C.get("WEBGL_lose_context");P&&P.loseContext()},this.forceContextRestore=function(){let P=C.get("WEBGL_lose_context");P&&P.restoreContext()},this.getPixelRatio=function(){return ne},this.setPixelRatio=function(P){P!==void 0&&(ne=P,this.setSize(j,re,!1))},this.getSize=function(P){return P.set(j,re)},this.setSize=function(P,K,oe=!0){Ce.isPresenting?console.warn("THREE.WebGLRenderer: Can't change size while VR device is presenting."):(j=P,re=K,t.width=Math.floor(P*ne),t.height=Math.floor(K*ne),oe===!0&&(t.style.width=P+"px",t.style.height=K+"px"),this.setViewport(0,0,P,K))},this.getDrawingBufferSize=function(P){return P.set(j*ne,re*ne).floor()},this.setDrawingBufferSize=function(P,K,oe){j=P,re=K,ne=oe,t.width=Math.floor(P*oe),t.height=Math.floor(K*oe),this.setViewport(0,0,P,K)},this.getCurrentViewport=function(P){return P.copy(B)},this.getViewport=function(P){return P.copy(ae)},this.setViewport=function(P,K,oe,pe){P.isVector4?ae.set(P.x,P.y,P.z,P.w):ae.set(P,K,oe,pe),I.viewport(B.copy(ae).multiplyScalar(ne).round())},this.getScissor=function(P){return P.copy(X)},this.setScissor=function(P,K,oe,pe){P.isVector4?X.set(P.x,P.y,P.z,P.w):X.set(P,K,oe,pe),I.scissor(G.copy(X).multiplyScalar(ne).round())},this.getScissorTest=function(){return xe},this.setScissorTest=function(P){I.setScissorTest(xe=P)},this.setOpaqueSort=function(P){ge=P},this.setTransparentSort=function(P){Ae=P},this.getClearColor=function(P){return P.copy(Te.getClearColor())},this.setClearColor=function(){Te.setClearColor.apply(Te,arguments)},this.getClearAlpha=function(){return Te.getClearAlpha()},this.setClearAlpha=function(){Te.setClearAlpha.apply(Te,arguments)},this.clear=function(P=!0,K=!0,oe=!0){let pe=0;if(P){let te=!1;if(D!==null){let Me=D.texture.format;te=Me===Nh||Me===zh||Me===Uh}if(te){let Me=D.texture.type,Ne=Me===qn||Me===ua||Me===ts||Me===ar||Me===Lh||Me===Ih,Ge=Te.getClearColor(),We=Te.getClearAlpha(),tt=Ge.r,at=Ge.g,Xe=Ge.b;Ne?(m[0]=tt,m[1]=at,m[2]=Xe,m[3]=We,F.clearBufferuiv(F.COLOR,0,m)):(x[0]=tt,x[1]=at,x[2]=Xe,x[3]=We,F.clearBufferiv(F.COLOR,0,x))}else pe|=F.COLOR_BUFFER_BIT}K&&(pe|=F.DEPTH_BUFFER_BIT),oe&&(pe|=F.STENCIL_BUFFER_BIT,this.state.buffers.stencil.setMask(4294967295)),F.clear(pe)},this.clearColor=function(){this.clear(!0,!1,!1)},this.clearDepth=function(){this.clear(!1,!0,!1)},this.clearStencil=function(){this.clear(!1,!1,!0)},this.dispose=function(){t.removeEventListener("webglcontextlost",Be,!1),t.removeEventListener("webglcontextrestored",Ue,!1),t.removeEventListener("webglcontextcreationerror",st,!1),Ke.dispose(),J.dispose(),Z.dispose(),_e.dispose(),ve.dispose(),He.dispose(),me.dispose(),Ee.dispose(),je.dispose(),Ce.dispose(),Ce.removeEventListener("sessionstart",ct),Ce.removeEventListener("sessionend",yi),di.stop()},this.renderBufferDirect=function(P,K,oe,pe,te,Me){K===null&&(K=w);let Ne=te.isMesh&&te.matrixWorld.determinant()<0,Ge=(function(ft,pi,ri,ot,Ze){pi.isScene!==!0&&(pi=w),ce.resetTextureUnits();let Fi=pi.fog,bl=ot.isMeshStandardMaterial?pi.environment:null,Dr=D===null?y.outputColorSpace:D.isXRRenderTarget===!0?D.texture.colorSpace:yr,Pa=(ot.isMeshStandardMaterial?ve:_e).get(ot.envMap||bl),xl=ot.vertexColors===!0&&!!ri.attributes.color&&ri.attributes.color.itemSize===4,yl=!!ri.attributes.tangent&&(!!ot.normalMap||ot.anisotropy>0),_l=!!ri.morphAttributes.position,Dn=!!ri.morphAttributes.normal,Zp=!!ri.morphAttributes.color,pu=0;ot.toneMapped&&(D!==null&&D.isXRRenderTarget!==!0||(pu=y.toneMapping));let fu=ri.morphAttributes.position||ri.morphAttributes.normal||ri.morphAttributes.color,Qp=fu!==void 0?fu.length:0,pt=Z.get(ot),ef=v.state.lights;if(de===!0&&(A===!0||ft!==O)){let Li=ft===O&&ot.id===z;he.setState(ot,ft,Li)}let Oi=!1;ot.version===pt.__version?pt.needsLights&&pt.lightsStateVersion!==ef.state.version||pt.outputColorSpace!==Dr||Ze.isBatchedMesh&&pt.batching===!1?Oi=!0:Ze.isBatchedMesh||pt.batching!==!0?Ze.isBatchedMesh&&pt.batchingColor===!0&&Ze.colorTexture===null||Ze.isBatchedMesh&&pt.batchingColor===!1&&Ze.colorTexture!==null||Ze.isInstancedMesh&&pt.instancing===!1?Oi=!0:Ze.isInstancedMesh||pt.instancing!==!0?Ze.isSkinnedMesh&&pt.skinning===!1?Oi=!0:Ze.isSkinnedMesh||pt.skinning!==!0?Ze.isInstancedMesh&&pt.instancingColor===!0&&Ze.instanceColor===null||Ze.isInstancedMesh&&pt.instancingColor===!1&&Ze.instanceColor!==null||Ze.isInstancedMesh&&pt.instancingMorph===!0&&Ze.morphTexture===null||Ze.isInstancedMesh&&pt.instancingMorph===!1&&Ze.morphTexture!==null||pt.envMap!==Pa||ot.fog===!0&&pt.fog!==Fi?Oi=!0:pt.numClippingPlanes===void 0||pt.numClippingPlanes===he.numPlanes&&pt.numIntersection===he.numIntersection?(pt.vertexAlphas!==xl||pt.vertexTangents!==yl||pt.morphTargets!==_l||pt.morphNormals!==Dn||pt.morphColors!==Zp||pt.toneMapping!==pu||pt.morphTargetsCount!==Qp)&&(Oi=!0):Oi=!0:Oi=!0:Oi=!0:Oi=!0:(Oi=!0,pt.__version=ot.version);let ea=pt.currentProgram;Oi===!0&&(ea=mn(ot,pi,Ze));let mu=!1,Ur=!1,Ml=!1,Ht=ea.getUniforms(),Un=pt.uniforms;if(I.useProgram(ea.program)&&(mu=!0,Ur=!0,Ml=!0),ot.id!==z&&(z=ot.id,Ur=!0),mu||O!==ft){I.buffers.depth.getReversed()?(T.copy(ft.projectionMatrix),(function(ta){let Dt=ta.elements;Dt[2]=.5*Dt[2]+.5*Dt[3],Dt[6]=.5*Dt[6]+.5*Dt[7],Dt[10]=.5*Dt[10]+.5*Dt[11],Dt[14]=.5*Dt[14]+.5*Dt[15]})(T),(function(ta){let Dt=ta.elements;Dt[11]===-1?(Dt[10]=-Dt[10]-1,Dt[14]=-Dt[14]):(Dt[10]=-Dt[10],Dt[14]=1-Dt[14])})(T),Ht.setValue(F,"projectionMatrix",T)):Ht.setValue(F,"projectionMatrix",ft.projectionMatrix),Ht.setValue(F,"viewMatrix",ft.matrixWorldInverse);let Li=Ht.map.cameraPosition;Li!==void 0&&Li.setValue(F,U.setFromMatrixPosition(ft.matrixWorld)),Y.logarithmicDepthBuffer&&Ht.setValue(F,"logDepthBufFC",2/(Math.log(ft.far+1)/Math.LN2)),(ot.isMeshPhongMaterial||ot.isMeshToonMaterial||ot.isMeshLambertMaterial||ot.isMeshBasicMaterial||ot.isMeshStandardMaterial||ot.isShaderMaterial)&&Ht.setValue(F,"isOrthographic",ft.isOrthographicCamera===!0),O!==ft&&(O=ft,Ur=!0,Ml=!0)}if(Ze.isSkinnedMesh){Ht.setOptional(F,Ze,"bindMatrix"),Ht.setOptional(F,Ze,"bindMatrixInverse");let Li=Ze.skeleton;Li&&(Li.boneTexture===null&&Li.computeBoneTexture(),Ht.setValue(F,"boneTexture",Li.boneTexture,ce))}Ze.isBatchedMesh&&(Ht.setOptional(F,Ze,"batchingTexture"),Ht.setValue(F,"batchingTexture",Ze._matricesTexture,ce),Ht.setOptional(F,Ze,"batchingIdTexture"),Ht.setValue(F,"batchingIdTexture",Ze._indirectTexture,ce),Ht.setOptional(F,Ze,"batchingColorTexture"),Ze._colorsTexture!==null&&Ht.setValue(F,"batchingColorTexture",Ze._colorsTexture,ce));let Sl=ri.morphAttributes;Sl.position===void 0&&Sl.normal===void 0&&Sl.color===void 0||ee.update(Ze,ri,ea),(Ur||pt.receiveShadow!==Ze.receiveShadow)&&(pt.receiveShadow=Ze.receiveShadow,Ht.setValue(F,"receiveShadow",Ze.receiveShadow)),ot.isMeshGouraudMaterial&&ot.envMap!==null&&(Un.envMap.value=Pa,Un.flipEnvMap.value=Pa.isCubeTexture&&Pa.isRenderTargetTexture===!1?-1:1),ot.isMeshStandardMaterial&&ot.envMap===null&&pi.environment!==null&&(Un.envMapIntensity.value=pi.environmentIntensity),Ur&&(Ht.setValue(F,"toneMappingExposure",y.toneMappingExposure),pt.needsLights&&(Bi=Ml,(tn=Un).ambientLightColor.needsUpdate=Bi,tn.lightProbe.needsUpdate=Bi,tn.directionalLights.needsUpdate=Bi,tn.directionalLightShadows.needsUpdate=Bi,tn.pointLights.needsUpdate=Bi,tn.pointLightShadows.needsUpdate=Bi,tn.spotLights.needsUpdate=Bi,tn.spotLightShadows.needsUpdate=Bi,tn.rectAreaLights.needsUpdate=Bi,tn.hemisphereLights.needsUpdate=Bi),Fi&&ot.fog===!0&&De.refreshFogUniforms(Un,Fi),De.refreshMaterialUniforms(Un,ot,ne,re,v.state.transmissionRenderTarget[ft.id]),tr.upload(F,gn(pt),Un,ce));var tn,Bi;if(ot.isShaderMaterial&&ot.uniformsNeedUpdate===!0&&(tr.upload(F,gn(pt),Un,ce),ot.uniformsNeedUpdate=!1),ot.isSpriteMaterial&&Ht.setValue(F,"center",Ze.center),Ht.setValue(F,"modelViewMatrix",Ze.modelViewMatrix),Ht.setValue(F,"normalMatrix",Ze.normalMatrix),Ht.setValue(F,"modelMatrix",Ze.matrixWorld),ot.isShaderMaterial||ot.isRawShaderMaterial){let Li=ot.uniformsGroups;for(let ta=0,Dt=Li.length;ta<Dt;ta++){let gu=Li[ta];Ee.update(gu,ea),Ee.bind(gu,ea)}}return ea})(P,K,oe,pe,te);I.setMaterial(pe,Ne);let We=oe.index,tt=1;if(pe.wireframe===!0){if(We=Oe.getWireframeAttribute(oe),We===void 0)return;tt=2}let at=oe.drawRange,Xe=oe.attributes.position,ht=at.start*tt,qt=(at.start+at.count)*tt;Me!==null&&(ht=Math.max(ht,Me.start*tt),qt=Math.min(qt,(Me.start+Me.count)*tt)),We!==null?(ht=Math.max(ht,0),qt=Math.min(qt,We.count)):Xe!=null&&(ht=Math.max(ht,0),qt=Math.min(qt,Xe.count));let Ct=qt-ht;if(Ct<0||Ct===1/0)return;let $t;me.setup(te,pe,Ge,oe,We);let Pt=be;if(We!==null&&($t=Pe.get(We),Pt=ye,Pt.setIndex($t)),te.isMesh)pe.wireframe===!0?(I.setLineWidth(pe.wireframeLinewidth*L()),Pt.setMode(F.LINES)):Pt.setMode(F.TRIANGLES);else if(te.isLine){let ft=pe.linewidth;ft===void 0&&(ft=1),I.setLineWidth(ft*L()),te.isLineSegments?Pt.setMode(F.LINES):te.isLineLoop?Pt.setMode(F.LINE_LOOP):Pt.setMode(F.LINE_STRIP)}else te.isPoints?Pt.setMode(F.POINTS):te.isSprite&&Pt.setMode(F.TRIANGLES);if(te.isBatchedMesh)if(te._multiDrawInstances!==null)Pt.renderMultiDrawInstances(te._multiDrawStarts,te._multiDrawCounts,te._multiDrawCount,te._multiDrawInstances);else if(C.get("WEBGL_multi_draw"))Pt.renderMultiDraw(te._multiDrawStarts,te._multiDrawCounts,te._multiDrawCount);else{let ft=te._multiDrawStarts,pi=te._multiDrawCounts,ri=te._multiDrawCount,ot=We?Pe.get(We).bytesPerElement:1,Ze=Z.get(pe).currentProgram.getUniforms();for(let Fi=0;Fi<ri;Fi++)Ze.setValue(F,"_gl_DrawID",Fi),Pt.render(ft[Fi]/ot,pi[Fi])}else if(te.isInstancedMesh)Pt.renderInstances(ht,Ct,te.count);else if(oe.isInstancedBufferGeometry){let ft=oe._maxInstanceCount!==void 0?oe._maxInstanceCount:1/0,pi=Math.min(oe.instanceCount,ft);Pt.renderInstances(ht,Ct,pi)}else Pt.render(ht,Ct)},this.compile=function(P,K,oe=null){oe===null&&(oe=P),v=J.get(oe),v.init(K),b.push(v),oe.traverseVisible((function(te){te.isLight&&te.layers.test(K.layers)&&(v.pushLight(te),te.castShadow&&v.pushShadow(te))})),P!==oe&&P.traverseVisible((function(te){te.isLight&&te.layers.test(K.layers)&&(v.pushLight(te),te.castShadow&&v.pushShadow(te))})),v.setupLights();let pe=new Set;return P.traverse((function(te){if(!(te.isMesh||te.isPoints||te.isLine||te.isSprite))return;let Me=te.material;if(Me)if(Array.isArray(Me))for(let Ne=0;Ne<Me.length;Ne++){let Ge=Me[Ne];ii(Ge,oe,te),pe.add(Ge)}else ii(Me,oe,te),pe.add(Me)})),b.pop(),v=null,pe},this.compileAsync=function(P,K,oe=null){let pe=this.compile(P,K,oe);return new Promise((te=>{function Me(){pe.forEach((function(Ne){Z.get(Ne).currentProgram.isReady()&&pe.delete(Ne)})),pe.size!==0?setTimeout(Me,10):te(P)}C.get("KHR_parallel_shader_compile")!==null?Me():setTimeout(Me,10)}))};let kt=null;function ct(){di.stop()}function yi(){di.start()}let di=new Yd;function Je(P,K,oe,pe){if(P.visible===!1)return;if(P.layers.test(K.layers)){if(P.isGroup)oe=P.renderOrder;else if(P.isLOD)P.autoUpdate===!0&&P.update(K);else if(P.isLight)v.pushLight(P),P.castShadow&&v.pushShadow(P);else if(P.isSprite){if(!P.frustumCulled||ie.intersectsSprite(P)){pe&&S.setFromMatrixPosition(P.matrixWorld).applyMatrix4(N);let Me=He.update(P),Ne=P.material;Ne.visible&&f.push(P,Me,Ne,oe,S.z,null)}}else if((P.isMesh||P.isLine||P.isPoints)&&(!P.frustumCulled||ie.intersectsObject(P))){let Me=He.update(P),Ne=P.material;if(pe&&(P.boundingSphere!==void 0?(P.boundingSphere===null&&P.computeBoundingSphere(),S.copy(P.boundingSphere.center)):(Me.boundingSphere===null&&Me.computeBoundingSphere(),S.copy(Me.boundingSphere.center)),S.applyMatrix4(P.matrixWorld).applyMatrix4(N)),Array.isArray(Ne)){let Ge=Me.groups;for(let We=0,tt=Ge.length;We<tt;We++){let at=Ge[We],Xe=Ne[at.materialIndex];Xe&&Xe.visible&&f.push(P,Me,Xe,oe,S.z,at)}}else Ne.visible&&f.push(P,Me,Ne,oe,S.z,null)}}let te=P.children;for(let Me=0,Ne=te.length;Me<Ne;Me++)Je(te[Me],K,oe,pe)}function It(P,K,oe,pe){let te=P.opaque,Me=P.transmissive,Ne=P.transparent;v.setupLightsView(oe),de===!0&&he.setGlobalState(y.clippingPlanes,oe),pe&&I.viewport(B.copy(pe)),te.length>0&&Wt(te,K,oe),Me.length>0&&Wt(Me,K,oe),Ne.length>0&&Wt(Ne,K,oe),I.buffers.depth.setTest(!0),I.buffers.depth.setMask(!0),I.buffers.color.setMask(!0),I.setPolygonOffset(!1)}function ai(P,K,oe,pe){if((oe.isScene===!0?oe.overrideMaterial:null)!==null)return;v.state.transmissionRenderTarget[pe.id]===void 0&&(v.state.transmissionRenderTarget[pe.id]=new Yi(1,1,{generateMipmaps:!0,type:C.has("EXT_color_buffer_half_float")||C.has("EXT_color_buffer_float")?Sa:qn,minFilter:Ja,samples:4,stencilBuffer:r,resolveDepthBuffer:!1,resolveStencilBuffer:!1,colorSpace:vt.workingColorSpace}));let te=v.state.transmissionRenderTarget[pe.id],Me=pe.viewport||B;te.setSize(Me.z,Me.w);let Ne=y.getRenderTarget();y.setRenderTarget(te),y.getClearColor(H),W=y.getClearAlpha(),W<1&&y.setClearColor(16777215,.5),y.clear(),M&&Te.render(oe);let Ge=y.toneMapping;y.toneMapping=0;let We=pe.viewport;if(pe.viewport!==void 0&&(pe.viewport=void 0),v.setupLightsView(pe),de===!0&&he.setGlobalState(y.clippingPlanes,pe),Wt(P,oe,pe),ce.updateMultisampleRenderTarget(te),ce.updateRenderTargetMipmap(te),C.has("WEBGL_multisampled_render_to_texture")===!1){let tt=!1;for(let at=0,Xe=K.length;at<Xe;at++){let ht=K[at],qt=ht.object,Ct=ht.geometry,$t=ht.material,Pt=ht.group;if($t.side===2&&qt.layers.test(pe.layers)){let ft=$t.side;$t.side=1,$t.needsUpdate=!0,Ni(qt,oe,pe,Ct,$t,Pt),$t.side=ft,$t.needsUpdate=!0,tt=!0}}tt===!0&&(ce.updateMultisampleRenderTarget(te),ce.updateRenderTargetMipmap(te))}y.setRenderTarget(Ne),y.setClearColor(H,W),We!==void 0&&(pe.viewport=We),y.toneMapping=Ge}function Wt(P,K,oe){let pe=K.isScene===!0?K.overrideMaterial:null;for(let te=0,Me=P.length;te<Me;te++){let Ne=P[te],Ge=Ne.object,We=Ne.geometry,tt=pe===null?Ne.material:pe,at=Ne.group;Ge.layers.test(oe.layers)&&Ni(Ge,K,oe,We,tt,at)}}function Ni(P,K,oe,pe,te,Me){P.onBeforeRender(y,K,oe,pe,te,Me),P.modelViewMatrix.multiplyMatrices(oe.matrixWorldInverse,P.matrixWorld),P.normalMatrix.getNormalMatrix(P.modelViewMatrix),te.onBeforeRender(y,K,oe,pe,P,Me),te.transparent===!0&&te.side===2&&te.forceSinglePass===!1?(te.side=1,te.needsUpdate=!0,y.renderBufferDirect(oe,K,pe,te,P,Me),te.side=0,te.needsUpdate=!0,y.renderBufferDirect(oe,K,pe,te,P,Me),te.side=2):y.renderBufferDirect(oe,K,pe,te,P,Me),P.onAfterRender(y,K,oe,pe,te,Me)}function mn(P,K,oe){K.isScene!==!0&&(K=w);let pe=Z.get(P),te=v.state.lights,Me=v.state.shadowsArray,Ne=te.state.version,Ge=je.getParameters(P,te.state,Me,K,oe),We=je.getProgramCacheKey(Ge),tt=pe.programs;pe.environment=P.isMeshStandardMaterial?K.environment:null,pe.fog=K.fog,pe.envMap=(P.isMeshStandardMaterial?ve:_e).get(P.envMap||pe.environment),pe.envMapRotation=pe.environment!==null&&P.envMap===null?K.environmentRotation:P.envMapRotation,tt===void 0&&(P.addEventListener("dispose",Lt),tt=new Map,pe.programs=tt);let at=tt.get(We);if(at!==void 0){if(pe.currentProgram===at&&pe.lightsStateVersion===Ne)return In(P,Ge),at}else Ge.uniforms=je.getUniforms(P),P.onBeforeCompile(Ge,y),at=je.acquireProgram(Ge,We),tt.set(We,at),pe.uniforms=Ge.uniforms;let Xe=pe.uniforms;return(P.isShaderMaterial||P.isRawShaderMaterial)&&P.clipping!==!0||(Xe.clippingPlanes=he.uniform),In(P,Ge),pe.needsLights=(function(ht){return ht.isMeshLambertMaterial||ht.isMeshToonMaterial||ht.isMeshPhongMaterial||ht.isMeshStandardMaterial||ht.isShadowMaterial||ht.isShaderMaterial&&ht.lights===!0})(P),pe.lightsStateVersion=Ne,pe.needsLights&&(Xe.ambientLightColor.value=te.state.ambient,Xe.lightProbe.value=te.state.probe,Xe.directionalLights.value=te.state.directional,Xe.directionalLightShadows.value=te.state.directionalShadow,Xe.spotLights.value=te.state.spot,Xe.spotLightShadows.value=te.state.spotShadow,Xe.rectAreaLights.value=te.state.rectArea,Xe.ltc_1.value=te.state.rectAreaLTC1,Xe.ltc_2.value=te.state.rectAreaLTC2,Xe.pointLights.value=te.state.point,Xe.pointLightShadows.value=te.state.pointShadow,Xe.hemisphereLights.value=te.state.hemi,Xe.directionalShadowMap.value=te.state.directionalShadowMap,Xe.directionalShadowMatrix.value=te.state.directionalShadowMatrix,Xe.spotShadowMap.value=te.state.spotShadowMap,Xe.spotLightMatrix.value=te.state.spotLightMatrix,Xe.spotLightMap.value=te.state.spotLightMap,Xe.pointShadowMap.value=te.state.pointShadowMap,Xe.pointShadowMatrix.value=te.state.pointShadowMatrix),pe.currentProgram=at,pe.uniformsList=null,at}function gn(P){if(P.uniformsList===null){let K=P.currentProgram.getUniforms();P.uniformsList=tr.seqWithValue(K.seq,P.uniforms)}return P.uniformsList}function In(P,K){let oe=Z.get(P);oe.outputColorSpace=K.outputColorSpace,oe.batching=K.batching,oe.batchingColor=K.batchingColor,oe.instancing=K.instancing,oe.instancingColor=K.instancingColor,oe.instancingMorph=K.instancingMorph,oe.skinning=K.skinning,oe.morphTargets=K.morphTargets,oe.morphNormals=K.morphNormals,oe.morphColors=K.morphColors,oe.morphTargetsCount=K.morphTargetsCount,oe.numClippingPlanes=K.numClippingPlanes,oe.numIntersection=K.numClipIntersection,oe.vertexAlphas=K.vertexAlphas,oe.vertexTangents=K.vertexTangents,oe.toneMapping=K.toneMapping}di.setAnimationLoop((function(P){kt&&kt(P)})),typeof self<"u"&&di.setContext(self),this.setAnimationLoop=function(P){kt=P,Ce.setAnimationLoop(P),P===null?di.stop():di.start()},Ce.addEventListener("sessionstart",ct),Ce.addEventListener("sessionend",yi),this.render=function(P,K){if(K!==void 0&&K.isCamera!==!0)return void console.error("THREE.WebGLRenderer.render: camera is not an instance of THREE.Camera.");if(E===!0)return;if(P.matrixWorldAutoUpdate===!0&&P.updateMatrixWorld(),K.parent===null&&K.matrixWorldAutoUpdate===!0&&K.updateMatrixWorld(),Ce.enabled===!0&&Ce.isPresenting===!0&&(Ce.cameraAutoUpdate===!0&&Ce.updateCamera(K),K=Ce.getCamera()),P.isScene===!0&&P.onBeforeRender(y,P,K,D),v=J.get(P,b.length),v.init(K),b.push(v),N.multiplyMatrices(K.projectionMatrix,K.matrixWorldInverse),ie.setFromProjectionMatrix(N),A=this.localClippingEnabled,de=he.init(this.clippingPlanes,A),f=Ke.get(P,g.length),f.init(),g.push(f),Ce.enabled===!0&&Ce.isPresenting===!0){let Me=y.xr.getDepthSensingMesh();Me!==null&&Je(Me,K,-1/0,y.sortObjects)}Je(P,K,0,y.sortObjects),f.finish(),y.sortObjects===!0&&f.sort(ge,Ae),M=Ce.enabled===!1||Ce.isPresenting===!1||Ce.hasDepthSensing()===!1,M&&Te.addToRenderList(f,P),this.info.render.frame++,de===!0&&he.beginShadows();let oe=v.state.shadowsArray;le.render(oe,P,K),de===!0&&he.endShadows(),this.info.autoReset===!0&&this.info.reset();let pe=f.opaque,te=f.transmissive;if(v.setupLights(),K.isArrayCamera){let Me=K.cameras;if(te.length>0)for(let Ne=0,Ge=Me.length;Ne<Ge;Ne++)ai(pe,te,P,Me[Ne]);M&&Te.render(P);for(let Ne=0,Ge=Me.length;Ne<Ge;Ne++){let We=Me[Ne];It(f,P,We,We.viewport)}}else te.length>0&&ai(pe,te,P,K),M&&Te.render(P),It(f,P,K);D!==null&&(ce.updateMultisampleRenderTarget(D),ce.updateRenderTargetMipmap(D)),P.isScene===!0&&P.onAfterRender(y,P,K),me.resetDefaultState(),z=-1,O=null,b.pop(),b.length>0?(v=b[b.length-1],de===!0&&he.setGlobalState(y.clippingPlanes,v.state.camera)):v=null,g.pop(),f=g.length>0?g[g.length-1]:null},this.getActiveCubeFace=function(){return _},this.getActiveMipmapLevel=function(){return k},this.getRenderTarget=function(){return D},this.setRenderTargetTextures=function(P,K,oe){Z.get(P.texture).__webglTexture=K,Z.get(P.depthTexture).__webglTexture=oe;let pe=Z.get(P);pe.__hasExternalTextures=!0,pe.__autoAllocateDepthBuffer=oe===void 0,pe.__autoAllocateDepthBuffer||C.has("WEBGL_multisampled_render_to_texture")===!0&&(console.warn("THREE.WebGLRenderer: Render-to-texture extension was disabled because an external texture was provided"),pe.__useRenderToTexture=!1)},this.setRenderTargetFramebuffer=function(P,K){let oe=Z.get(P);oe.__webglFramebuffer=K,oe.__useDefaultFramebuffer=K===void 0},this.setRenderTarget=function(P,K=0,oe=0){D=P,_=K,k=oe;let pe=!0,te=null,Me=!1,Ne=!1;if(P){let Ge=Z.get(P);if(Ge.__useDefaultFramebuffer!==void 0)I.bindFramebuffer(F.FRAMEBUFFER,null),pe=!1;else if(Ge.__webglFramebuffer===void 0)ce.setupRenderTarget(P);else if(Ge.__hasExternalTextures)ce.rebindTextures(P,Z.get(P.texture).__webglTexture,Z.get(P.depthTexture).__webglTexture);else if(P.depthBuffer){let at=P.depthTexture;if(Ge.__boundDepthTexture!==at){if(at!==null&&Z.has(at)&&(P.width!==at.image.width||P.height!==at.image.height))throw new Error("WebGLRenderTarget: Attached DepthTexture is initialized to the incorrect size.");ce.setupDepthRenderbuffer(P)}}let We=P.texture;(We.isData3DTexture||We.isDataArrayTexture||We.isCompressedArrayTexture)&&(Ne=!0);let tt=Z.get(P).__webglFramebuffer;P.isWebGLCubeRenderTarget?(te=Array.isArray(tt[K])?tt[K][oe]:tt[K],Me=!0):te=P.samples>0&&ce.useMultisampledRTT(P)===!1?Z.get(P).__webglMultisampledFramebuffer:Array.isArray(tt)?tt[oe]:tt,B.copy(P.viewport),G.copy(P.scissor),$=P.scissorTest}else B.copy(ae).multiplyScalar(ne).floor(),G.copy(X).multiplyScalar(ne).floor(),$=xe;if(I.bindFramebuffer(F.FRAMEBUFFER,te)&&pe&&I.drawBuffers(P,te),I.viewport(B),I.scissor(G),I.setScissorTest($),Me){let Ge=Z.get(P.texture);F.framebufferTexture2D(F.FRAMEBUFFER,F.COLOR_ATTACHMENT0,F.TEXTURE_CUBE_MAP_POSITIVE_X+K,Ge.__webglTexture,oe)}else if(Ne){let Ge=Z.get(P.texture),We=K||0;F.framebufferTextureLayer(F.FRAMEBUFFER,F.COLOR_ATTACHMENT0,Ge.__webglTexture,oe||0,We)}z=-1},this.readRenderTargetPixels=function(P,K,oe,pe,te,Me,Ne){if(!P||!P.isWebGLRenderTarget)return void console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not THREE.WebGLRenderTarget.");let Ge=Z.get(P).__webglFramebuffer;if(P.isWebGLCubeRenderTarget&&Ne!==void 0&&(Ge=Ge[Ne]),Ge){I.bindFramebuffer(F.FRAMEBUFFER,Ge);try{let We=P.texture,tt=We.format,at=We.type;if(!Y.textureFormatReadable(tt))return void console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not in RGBA or implementation defined format.");if(!Y.textureTypeReadable(at))return void console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not in UnsignedByteType or implementation defined type.");K>=0&&K<=P.width-pe&&oe>=0&&oe<=P.height-te&&F.readPixels(K,oe,pe,te,q.convert(tt),q.convert(at),Me)}finally{let We=D!==null?Z.get(D).__webglFramebuffer:null;I.bindFramebuffer(F.FRAMEBUFFER,We)}}},this.readRenderTargetPixelsAsync=async function(P,K,oe,pe,te,Me,Ne){if(!P||!P.isWebGLRenderTarget)throw new Error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not THREE.WebGLRenderTarget.");let Ge=Z.get(P).__webglFramebuffer;if(P.isWebGLCubeRenderTarget&&Ne!==void 0&&(Ge=Ge[Ne]),Ge){let We=P.texture,tt=We.format,at=We.type;if(!Y.textureFormatReadable(tt))throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: renderTarget is not in RGBA or implementation defined format.");if(!Y.textureTypeReadable(at))throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: renderTarget is not in UnsignedByteType or implementation defined type.");if(K>=0&&K<=P.width-pe&&oe>=0&&oe<=P.height-te){I.bindFramebuffer(F.FRAMEBUFFER,Ge);let Xe=F.createBuffer();F.bindBuffer(F.PIXEL_PACK_BUFFER,Xe),F.bufferData(F.PIXEL_PACK_BUFFER,Me.byteLength,F.STREAM_READ),F.readPixels(K,oe,pe,te,q.convert(tt),q.convert(at),0);let ht=D!==null?Z.get(D).__webglFramebuffer:null;I.bindFramebuffer(F.FRAMEBUFFER,ht);let qt=F.fenceSync(F.SYNC_GPU_COMMANDS_COMPLETE,0);return F.flush(),await(function(Ct,$t,Pt){return new Promise((function(ft,pi){setTimeout((function ri(){switch(Ct.clientWaitSync($t,Ct.SYNC_FLUSH_COMMANDS_BIT,0)){case Ct.WAIT_FAILED:pi();break;case Ct.TIMEOUT_EXPIRED:setTimeout(ri,Pt);break;default:ft()}}),Pt)}))})(F,qt,4),F.bindBuffer(F.PIXEL_PACK_BUFFER,Xe),F.getBufferSubData(F.PIXEL_PACK_BUFFER,0,Me),F.deleteBuffer(Xe),F.deleteSync(qt),Me}throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: requested read bounds are out of range.")}},this.copyFramebufferToTexture=function(P,K=null,oe=0){P.isTexture!==!0&&(Kr("WebGLRenderer: copyFramebufferToTexture function signature has changed."),K=arguments[0]||null,P=arguments[1]);let pe=Math.pow(2,-oe),te=Math.floor(P.image.width*pe),Me=Math.floor(P.image.height*pe),Ne=K!==null?K.x:0,Ge=K!==null?K.y:0;ce.setTexture2D(P,0),F.copyTexSubImage2D(F.TEXTURE_2D,oe,0,0,Ne,Ge,te,Me),I.unbindTexture()},this.copyTextureToTexture=function(P,K,oe=null,pe=null,te=0){let Me,Ne,Ge,We,tt,at,Xe,ht,qt;P.isTexture!==!0&&(Kr("WebGLRenderer: copyTextureToTexture function signature has changed."),pe=arguments[0]||null,P=arguments[1],K=arguments[2],te=arguments[3]||0,oe=null);let Ct=P.isCompressedTexture?P.mipmaps[te]:P.image;oe!==null?(Me=oe.max.x-oe.min.x,Ne=oe.max.y-oe.min.y,Ge=oe.isBox3?oe.max.z-oe.min.z:1,We=oe.min.x,tt=oe.min.y,at=oe.isBox3?oe.min.z:0):(Me=Ct.width,Ne=Ct.height,Ge=Ct.depth||1,We=0,tt=0,at=0),pe!==null?(Xe=pe.x,ht=pe.y,qt=pe.z):(Xe=0,ht=0,qt=0);let $t=q.convert(K.format),Pt=q.convert(K.type),ft;K.isData3DTexture?(ce.setTexture3D(K,0),ft=F.TEXTURE_3D):K.isDataArrayTexture||K.isCompressedArrayTexture?(ce.setTexture2DArray(K,0),ft=F.TEXTURE_2D_ARRAY):(ce.setTexture2D(K,0),ft=F.TEXTURE_2D),F.pixelStorei(F.UNPACK_FLIP_Y_WEBGL,K.flipY),F.pixelStorei(F.UNPACK_PREMULTIPLY_ALPHA_WEBGL,K.premultiplyAlpha),F.pixelStorei(F.UNPACK_ALIGNMENT,K.unpackAlignment);let pi=F.getParameter(F.UNPACK_ROW_LENGTH),ri=F.getParameter(F.UNPACK_IMAGE_HEIGHT),ot=F.getParameter(F.UNPACK_SKIP_PIXELS),Ze=F.getParameter(F.UNPACK_SKIP_ROWS),Fi=F.getParameter(F.UNPACK_SKIP_IMAGES);F.pixelStorei(F.UNPACK_ROW_LENGTH,Ct.width),F.pixelStorei(F.UNPACK_IMAGE_HEIGHT,Ct.height),F.pixelStorei(F.UNPACK_SKIP_PIXELS,We),F.pixelStorei(F.UNPACK_SKIP_ROWS,tt),F.pixelStorei(F.UNPACK_SKIP_IMAGES,at);let bl=P.isDataArrayTexture||P.isData3DTexture,Dr=K.isDataArrayTexture||K.isData3DTexture;if(P.isRenderTargetTexture||P.isDepthTexture){let Pa=Z.get(P),xl=Z.get(K),yl=Z.get(Pa.__renderTarget),_l=Z.get(xl.__renderTarget);I.bindFramebuffer(F.READ_FRAMEBUFFER,yl.__webglFramebuffer),I.bindFramebuffer(F.DRAW_FRAMEBUFFER,_l.__webglFramebuffer);for(let Dn=0;Dn<Ge;Dn++)bl&&F.framebufferTextureLayer(F.READ_FRAMEBUFFER,F.COLOR_ATTACHMENT0,Z.get(P).__webglTexture,te,at+Dn),P.isDepthTexture?(Dr&&F.framebufferTextureLayer(F.DRAW_FRAMEBUFFER,F.COLOR_ATTACHMENT0,Z.get(K).__webglTexture,te,qt+Dn),F.blitFramebuffer(We,tt,Me,Ne,Xe,ht,Me,Ne,F.DEPTH_BUFFER_BIT,F.NEAREST)):Dr?F.copyTexSubImage3D(ft,te,Xe,ht,qt+Dn,We,tt,Me,Ne):F.copyTexSubImage2D(ft,te,Xe,ht,qt+Dn,We,tt,Me,Ne);I.bindFramebuffer(F.READ_FRAMEBUFFER,null),I.bindFramebuffer(F.DRAW_FRAMEBUFFER,null)}else Dr?P.isDataTexture||P.isData3DTexture?F.texSubImage3D(ft,te,Xe,ht,qt,Me,Ne,Ge,$t,Pt,Ct.data):K.isCompressedArrayTexture?F.compressedTexSubImage3D(ft,te,Xe,ht,qt,Me,Ne,Ge,$t,Ct.data):F.texSubImage3D(ft,te,Xe,ht,qt,Me,Ne,Ge,$t,Pt,Ct):P.isDataTexture?F.texSubImage2D(F.TEXTURE_2D,te,Xe,ht,Me,Ne,$t,Pt,Ct.data):P.isCompressedTexture?F.compressedTexSubImage2D(F.TEXTURE_2D,te,Xe,ht,Ct.width,Ct.height,$t,Ct.data):F.texSubImage2D(F.TEXTURE_2D,te,Xe,ht,Me,Ne,$t,Pt,Ct);F.pixelStorei(F.UNPACK_ROW_LENGTH,pi),F.pixelStorei(F.UNPACK_IMAGE_HEIGHT,ri),F.pixelStorei(F.UNPACK_SKIP_PIXELS,ot),F.pixelStorei(F.UNPACK_SKIP_ROWS,Ze),F.pixelStorei(F.UNPACK_SKIP_IMAGES,Fi),te===0&&K.generateMipmaps&&F.generateMipmap(ft),I.unbindTexture()},this.copyTextureToTexture3D=function(P,K,oe=null,pe=null,te=0){return P.isTexture!==!0&&(Kr("WebGLRenderer: copyTextureToTexture3D function signature has changed."),oe=arguments[0]||null,pe=arguments[1]||null,P=arguments[2],K=arguments[3],te=arguments[4]||0),Kr('WebGLRenderer: copyTextureToTexture3D function has been deprecated. Use "copyTextureToTexture" instead.'),this.copyTextureToTexture(P,K,oe,pe,te)},this.initRenderTarget=function(P){Z.get(P).__webglFramebuffer===void 0&&ce.setupRenderTarget(P)},this.initTexture=function(P){P.isCubeTexture?ce.setTextureCube(P,0):P.isData3DTexture?ce.setTexture3D(P,0):P.isDataArrayTexture||P.isCompressedArrayTexture?ce.setTexture2DArray(P,0):ce.setTexture2D(P,0),I.unbindTexture()},this.resetState=function(){_=0,k=0,D=null,I.reset(),me.reset()},typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("observe",{detail:this}))}get coordinateSystem(){return sr}get outputColorSpace(){return this._outputColorSpace}set outputColorSpace(e){this._outputColorSpace=e;let t=this.getContext();t.drawingBufferColorspace=vt._getDrawingBufferColorSpace(e),t.unpackColorSpace=vt._getUnpackColorSpace()}},Lo=class a{constructor(e,t=25e-5){this.isFogExp2=!0,this.name="",this.color=new ue(e),this.density=t}clone(){return new a(this.color,this.density)}toJSON(){return{type:"FogExp2",name:this.name,color:this.color.getHex(),density:this.density}}},Io=class a{constructor(e,t=1,i=1e3){this.isFog=!0,this.name="",this.color=new ue(e),this.near=t,this.far=i}clone(){return new a(this.color,this.near,this.far)}toJSON(){return{type:"Fog",name:this.name,color:this.color.getHex(),near:this.near,far:this.far}}},An=class extends Xt{constructor(){super(),this.isScene=!0,this.type="Scene",this.background=null,this.environment=null,this.fog=null,this.backgroundBlurriness=0,this.backgroundIntensity=1,this.backgroundRotation=new ki,this.environmentIntensity=1,this.environmentRotation=new ki,this.overrideMaterial=null,typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("observe",{detail:this}))}copy(e,t){return super.copy(e,t),e.background!==null&&(this.background=e.background.clone()),e.environment!==null&&(this.environment=e.environment.clone()),e.fog!==null&&(this.fog=e.fog.clone()),this.backgroundBlurriness=e.backgroundBlurriness,this.backgroundIntensity=e.backgroundIntensity,this.backgroundRotation.copy(e.backgroundRotation),this.environmentIntensity=e.environmentIntensity,this.environmentRotation.copy(e.environmentRotation),e.overrideMaterial!==null&&(this.overrideMaterial=e.overrideMaterial.clone()),this.matrixAutoUpdate=e.matrixAutoUpdate,this}toJSON(e){let t=super.toJSON(e);return this.fog!==null&&(t.object.fog=this.fog.toJSON()),this.backgroundBlurriness>0&&(t.object.backgroundBlurriness=this.backgroundBlurriness),this.backgroundIntensity!==1&&(t.object.backgroundIntensity=this.backgroundIntensity),t.object.backgroundRotation=this.backgroundRotation.toArray(),this.environmentIntensity!==1&&(t.object.environmentIntensity=this.environmentIntensity),t.object.environmentRotation=this.environmentRotation.toArray(),t}},dr=class{constructor(e,t){this.isInterleavedBuffer=!0,this.array=e,this.stride=t,this.count=e!==void 0?e.length/t:0,this.usage=Oc,this.updateRanges=[],this.version=0,this.uuid=sn()}onUploadCallback(){}set needsUpdate(e){e===!0&&this.version++}setUsage(e){return this.usage=e,this}addUpdateRange(e,t){this.updateRanges.push({start:e,count:t})}clearUpdateRanges(){this.updateRanges.length=0}copy(e){return this.array=new e.array.constructor(e.array),this.count=e.count,this.stride=e.stride,this.usage=e.usage,this}copyAt(e,t,i){e*=this.stride,i*=t.stride;for(let n=0,r=this.stride;n<r;n++)this.array[e+n]=t.array[i+n];return this}set(e,t=0){return this.array.set(e,t),this}clone(e){e.arrayBuffers===void 0&&(e.arrayBuffers={}),this.array.buffer._uuid===void 0&&(this.array.buffer._uuid=sn()),e.arrayBuffers[this.array.buffer._uuid]===void 0&&(e.arrayBuffers[this.array.buffer._uuid]=this.array.slice(0).buffer);let t=new this.array.constructor(e.arrayBuffers[this.array.buffer._uuid]),i=new this.constructor(t,this.stride);return i.setUsage(this.usage),i}onUpload(e){return this.onUploadCallback=e,this}toJSON(e){return e.arrayBuffers===void 0&&(e.arrayBuffers={}),this.array.buffer._uuid===void 0&&(this.array.buffer._uuid=sn()),e.arrayBuffers[this.array.buffer._uuid]===void 0&&(e.arrayBuffers[this.array.buffer._uuid]=Array.from(new Uint32Array(this.array.buffer))),{uuid:this.uuid,buffer:this.array.buffer._uuid,type:this.array.constructor.name,stride:this.stride}}},fi=new R,da=class a{constructor(e,t,i,n=!1){this.isInterleavedBufferAttribute=!0,this.name="",this.data=e,this.itemSize=t,this.offset=i,this.normalized=n}get count(){return this.data.count}get array(){return this.data.array}set needsUpdate(e){this.data.needsUpdate=e}applyMatrix4(e){for(let t=0,i=this.data.count;t<i;t++)fi.fromBufferAttribute(this,t),fi.applyMatrix4(e),this.setXYZ(t,fi.x,fi.y,fi.z);return this}applyNormalMatrix(e){for(let t=0,i=this.count;t<i;t++)fi.fromBufferAttribute(this,t),fi.applyNormalMatrix(e),this.setXYZ(t,fi.x,fi.y,fi.z);return this}transformDirection(e){for(let t=0,i=this.count;t<i;t++)fi.fromBufferAttribute(this,t),fi.transformDirection(e),this.setXYZ(t,fi.x,fi.y,fi.z);return this}getComponent(e,t){let i=this.array[e*this.data.stride+this.offset+t];return this.normalized&&(i=Hi(i,this.array)),i}setComponent(e,t,i){return this.normalized&&(i=_t(i,this.array)),this.data.array[e*this.data.stride+this.offset+t]=i,this}setX(e,t){return this.normalized&&(t=_t(t,this.array)),this.data.array[e*this.data.stride+this.offset]=t,this}setY(e,t){return this.normalized&&(t=_t(t,this.array)),this.data.array[e*this.data.stride+this.offset+1]=t,this}setZ(e,t){return this.normalized&&(t=_t(t,this.array)),this.data.array[e*this.data.stride+this.offset+2]=t,this}setW(e,t){return this.normalized&&(t=_t(t,this.array)),this.data.array[e*this.data.stride+this.offset+3]=t,this}getX(e){let t=this.data.array[e*this.data.stride+this.offset];return this.normalized&&(t=Hi(t,this.array)),t}getY(e){let t=this.data.array[e*this.data.stride+this.offset+1];return this.normalized&&(t=Hi(t,this.array)),t}getZ(e){let t=this.data.array[e*this.data.stride+this.offset+2];return this.normalized&&(t=Hi(t,this.array)),t}getW(e){let t=this.data.array[e*this.data.stride+this.offset+3];return this.normalized&&(t=Hi(t,this.array)),t}setXY(e,t,i){return e=e*this.data.stride+this.offset,this.normalized&&(t=_t(t,this.array),i=_t(i,this.array)),this.data.array[e+0]=t,this.data.array[e+1]=i,this}setXYZ(e,t,i,n){return e=e*this.data.stride+this.offset,this.normalized&&(t=_t(t,this.array),i=_t(i,this.array),n=_t(n,this.array)),this.data.array[e+0]=t,this.data.array[e+1]=i,this.data.array[e+2]=n,this}setXYZW(e,t,i,n,r){return e=e*this.data.stride+this.offset,this.normalized&&(t=_t(t,this.array),i=_t(i,this.array),n=_t(n,this.array),r=_t(r,this.array)),this.data.array[e+0]=t,this.data.array[e+1]=i,this.data.array[e+2]=n,this.data.array[e+3]=r,this}clone(e){if(e===void 0){console.log("THREE.InterleavedBufferAttribute.clone(): Cloning an interleaved buffer attribute will de-interleave buffer data.");let t=[];for(let i=0;i<this.count;i++){let n=i*this.data.stride+this.offset;for(let r=0;r<this.itemSize;r++)t.push(this.data.array[n+r])}return new Et(new this.array.constructor(t),this.itemSize,this.normalized)}return e.interleavedBuffers===void 0&&(e.interleavedBuffers={}),e.interleavedBuffers[this.data.uuid]===void 0&&(e.interleavedBuffers[this.data.uuid]=this.data.clone(e)),new a(e.interleavedBuffers[this.data.uuid],this.itemSize,this.offset,this.normalized)}toJSON(e){if(e===void 0){console.log("THREE.InterleavedBufferAttribute.toJSON(): Serializing an interleaved buffer attribute will de-interleave buffer data.");let t=[];for(let i=0;i<this.count;i++){let n=i*this.data.stride+this.offset;for(let r=0;r<this.itemSize;r++)t.push(this.data.array[n+r])}return{itemSize:this.itemSize,type:this.array.constructor.name,array:t,normalized:this.normalized}}return e.interleavedBuffers===void 0&&(e.interleavedBuffers={}),e.interleavedBuffers[this.data.uuid]===void 0&&(e.interleavedBuffers[this.data.uuid]=this.data.toJSON(e)),{isInterleavedBufferAttribute:!0,itemSize:this.itemSize,data:this.data.uuid,offset:this.offset,normalized:this.normalized}}},ss=class extends $i{static get type(){return"SpriteMaterial"}constructor(e){super(),this.isSpriteMaterial=!0,this.color=new ue(16777215),this.map=null,this.alphaMap=null,this.rotation=0,this.sizeAttenuation=!0,this.transparent=!0,this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.alphaMap=e.alphaMap,this.rotation=e.rotation,this.sizeAttenuation=e.sizeAttenuation,this.fog=e.fog,this}},Wa,Vr=new R,ja=new R,Xa=new R,Ya=new fe,qr=new fe,Qd=new et,to=new R,Hr=new R,io=new R,dd=new fe,Zl=new fe,pd=new fe,Do=class extends Xt{constructor(e=new ss){if(super(),this.isSprite=!0,this.type="Sprite",Wa===void 0){Wa=new rt;let t=new Float32Array([-.5,-.5,0,0,0,.5,-.5,0,1,0,.5,.5,0,1,1,-.5,.5,0,0,1]),i=new dr(t,5);Wa.setIndex([0,1,2,0,2,3]),Wa.setAttribute("position",new da(i,3,0,!1)),Wa.setAttribute("uv",new da(i,2,3,!1))}this.geometry=Wa,this.material=e,this.center=new fe(.5,.5)}raycast(e,t){e.camera===null&&console.error('THREE.Sprite: "Raycaster.camera" needs to be set in order to raycast against sprites.'),ja.setFromMatrixScale(this.matrixWorld),Qd.copy(e.camera.matrixWorld),this.modelViewMatrix.multiplyMatrices(e.camera.matrixWorldInverse,this.matrixWorld),Xa.setFromMatrixPosition(this.modelViewMatrix),e.camera.isPerspectiveCamera&&this.material.sizeAttenuation===!1&&ja.multiplyScalar(-Xa.z);let i=this.material.rotation,n,r;i!==0&&(r=Math.cos(i),n=Math.sin(i));let s=this.center;no(to.set(-.5,-.5,0),Xa,s,ja,n,r),no(Hr.set(.5,-.5,0),Xa,s,ja,n,r),no(io.set(.5,.5,0),Xa,s,ja,n,r),dd.set(0,0),Zl.set(1,0),pd.set(1,1);let o=e.ray.intersectTriangle(to,Hr,io,!1,Vr);if(o===null&&(no(Hr.set(-.5,.5,0),Xa,s,ja,n,r),Zl.set(0,1),o=e.ray.intersectTriangle(to,io,Hr,!1,Vr),o===null))return;let l=e.ray.origin.distanceTo(Vr);l<e.near||l>e.far||t.push({distance:l,point:Vr.clone(),uv:Tn.getInterpolation(Vr,to,Hr,io,dd,Zl,pd,new fe),face:null,object:this})}copy(e,t){return super.copy(e,t),e.center!==void 0&&this.center.copy(e.center),this.material=e.material,this}};function no(a,e,t,i,n,r){Ya.subVectors(a,t).addScalar(.5).multiply(i),n!==void 0?(qr.x=r*Ya.x-n*Ya.y,qr.y=n*Ya.x+r*Ya.y):qr.copy(Ya),a.copy(e),a.x+=qr.x,a.y+=qr.y,a.applyMatrix4(Qd)}var I0=new R,D0=new R;var U0=new R,z0=new yt,N0=new yt,F0=new R,O0=new et,B0=new R,G0=new Ci,V0=new et,q0=new lr;var ih=class extends gi{constructor(e=null,t=1,i=1,n,r,s,o,l,c=1003,h=1003,u,d){super(null,s,o,l,c,h,n,r,u,d),this.isDataTexture=!0,this.image={data:e,width:t,height:i},this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1}},H0=new et,W0=new et;var pa=class extends Et{constructor(e,t,i,n=1){super(e,t,i),this.isInstancedBufferAttribute=!0,this.meshPerAttribute=n}copy(e){return super.copy(e),this.meshPerAttribute=e.meshPerAttribute,this}toJSON(){let e=super.toJSON();return e.meshPerAttribute=this.meshPerAttribute,e.isInstancedBufferAttribute=!0,e}},Ka=new et,fd=new et,ao=[],md=new Ki,Ag=new et,Wr=new ze,jr=new Ci,os=class extends ze{constructor(e,t,i){super(e,t),this.isInstancedMesh=!0,this.instanceMatrix=new pa(new Float32Array(16*i),16),this.instanceColor=null,this.morphTexture=null,this.count=i,this.boundingBox=null,this.boundingSphere=null;for(let n=0;n<i;n++)this.setMatrixAt(n,Ag)}computeBoundingBox(){let e=this.geometry,t=this.count;this.boundingBox===null&&(this.boundingBox=new Ki),e.boundingBox===null&&e.computeBoundingBox(),this.boundingBox.makeEmpty();for(let i=0;i<t;i++)this.getMatrixAt(i,Ka),md.copy(e.boundingBox).applyMatrix4(Ka),this.boundingBox.union(md)}computeBoundingSphere(){let e=this.geometry,t=this.count;this.boundingSphere===null&&(this.boundingSphere=new Ci),e.boundingSphere===null&&e.computeBoundingSphere(),this.boundingSphere.makeEmpty();for(let i=0;i<t;i++)this.getMatrixAt(i,Ka),jr.copy(e.boundingSphere).applyMatrix4(Ka),this.boundingSphere.union(jr)}copy(e,t){return super.copy(e,t),this.instanceMatrix.copy(e.instanceMatrix),e.morphTexture!==null&&(this.morphTexture=e.morphTexture.clone()),e.instanceColor!==null&&(this.instanceColor=e.instanceColor.clone()),this.count=e.count,e.boundingBox!==null&&(this.boundingBox=e.boundingBox.clone()),e.boundingSphere!==null&&(this.boundingSphere=e.boundingSphere.clone()),this}getColorAt(e,t){t.fromArray(this.instanceColor.array,3*e)}getMatrixAt(e,t){t.fromArray(this.instanceMatrix.array,16*e)}getMorphAt(e,t){let i=t.morphTargetInfluences,n=this.morphTexture.source.data.data,r=e*(i.length+1)+1;for(let s=0;s<i.length;s++)i[s]=n[r+s]}raycast(e,t){let i=this.matrixWorld,n=this.count;if(Wr.geometry=this.geometry,Wr.material=this.material,Wr.material!==void 0&&(this.boundingSphere===null&&this.computeBoundingSphere(),jr.copy(this.boundingSphere),jr.applyMatrix4(i),e.ray.intersectsSphere(jr)!==!1))for(let r=0;r<n;r++){this.getMatrixAt(r,Ka),fd.multiplyMatrices(i,Ka),Wr.matrixWorld=fd,Wr.raycast(e,ao);for(let s=0,o=ao.length;s<o;s++){let l=ao[s];l.instanceId=r,l.object=this,t.push(l)}ao.length=0}}setColorAt(e,t){this.instanceColor===null&&(this.instanceColor=new pa(new Float32Array(3*this.instanceMatrix.count).fill(1),3)),t.toArray(this.instanceColor.array,3*e)}setMatrixAt(e,t){t.toArray(this.instanceMatrix.array,16*e)}setMorphAt(e,t){let i=t.morphTargetInfluences,n=i.length+1;this.morphTexture===null&&(this.morphTexture=new ih(new Float32Array(n*this.count),n,this.count,Dh,an));let r=this.morphTexture.source.data.data,s=0;for(let c=0;c<i.length;c++)s+=i[c];let o=this.geometry.morphTargetsRelative?1:1-s,l=n*e;r[l]=o,r.set(i,l+1)}updateMorphTargets(){}dispose(){return this.dispatchEvent({type:"dispose"}),this.morphTexture!==null&&(this.morphTexture.dispose(),this.morphTexture=null),this}};var nh=class{constructor(){this.index=0,this.pool=[],this.list=[]}push(e,t,i,n){let r=this.pool,s=this.list;this.index>=r.length&&r.push({start:-1,count:-1,z:-1,index:-1});let o=r[this.index];s.push(o),this.index++,o.start=e,o.count=t,o.z=i,o.index=n}reset(){this.list.length=0,this.index=0}},j0=new et,X0=new ue(1,1,1),Y0=new hr,K0=new Ki,$0=new Ci,J0=new R,Z0=new R,Q0=new R,e1=new nh,t1=new ze;var Uo=class extends $i{static get type(){return"LineBasicMaterial"}constructor(e){super(),this.isLineBasicMaterial=!0,this.color=new ue(16777215),this.map=null,this.linewidth=1,this.linecap="round",this.linejoin="round",this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.linewidth=e.linewidth,this.linecap=e.linecap,this.linejoin=e.linejoin,this.fog=e.fog,this}},zo=new R,No=new R,gd=new et,Xr=new lr,ro=new Ci,Ql=new R,vd=new R,ls=class extends Xt{constructor(e=new rt,t=new Uo){super(),this.isLine=!0,this.type="Line",this.geometry=e,this.material=t,this.updateMorphTargets()}copy(e,t){return super.copy(e,t),this.material=Array.isArray(e.material)?e.material.slice():e.material,this.geometry=e.geometry,this}computeLineDistances(){let e=this.geometry;if(e.index===null){let t=e.attributes.position,i=[0];for(let n=1,r=t.count;n<r;n++)zo.fromBufferAttribute(t,n-1),No.fromBufferAttribute(t,n),i[n]=i[n-1],i[n]+=zo.distanceTo(No);e.setAttribute("lineDistance",new Le(i,1))}else console.warn("THREE.Line.computeLineDistances(): Computation only possible with non-indexed BufferGeometry.");return this}raycast(e,t){let i=this.geometry,n=this.matrixWorld,r=e.params.Line.threshold,s=i.drawRange;if(i.boundingSphere===null&&i.computeBoundingSphere(),ro.copy(i.boundingSphere),ro.applyMatrix4(n),ro.radius+=r,e.ray.intersectsSphere(ro)===!1)return;gd.copy(n).invert(),Xr.copy(e.ray).applyMatrix4(gd);let o=r/((this.scale.x+this.scale.y+this.scale.z)/3),l=o*o,c=this.isLineSegments?2:1,h=i.index,u=i.attributes.position;if(h!==null){let d=Math.max(0,s.start),p=Math.min(h.count,s.start+s.count);for(let m=d,x=p-1;m<x;m+=c){let f=h.getX(m),v=h.getX(m+1),g=so(this,e,Xr,l,f,v);g&&t.push(g)}if(this.isLineLoop){let m=h.getX(p-1),x=h.getX(d),f=so(this,e,Xr,l,m,x);f&&t.push(f)}}else{let d=Math.max(0,s.start),p=Math.min(u.count,s.start+s.count);for(let m=d,x=p-1;m<x;m+=c){let f=so(this,e,Xr,l,m,m+1);f&&t.push(f)}if(this.isLineLoop){let m=so(this,e,Xr,l,p-1,d);m&&t.push(m)}}}updateMorphTargets(){let e=this.geometry.morphAttributes,t=Object.keys(e);if(t.length>0){let i=e[t[0]];if(i!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let n=0,r=i.length;n<r;n++){let s=i[n].name||String(n);this.morphTargetInfluences.push(0),this.morphTargetDictionary[s]=n}}}}};function so(a,e,t,i,n,r){let s=a.geometry.attributes.position;if(zo.fromBufferAttribute(s,n),No.fromBufferAttribute(s,r),t.distanceSqToSegment(zo,No,Ql,vd)>i)return;Ql.applyMatrix4(a.matrixWorld);let o=e.ray.origin.distanceTo(Ql);return o<e.near||o>e.far?void 0:{distance:o,point:vd.clone().applyMatrix4(a.matrixWorld),index:n,face:null,faceIndex:null,barycoord:null,object:a}}var bd=new R,xd=new R,Fo=class extends ls{constructor(e,t){super(e,t),this.isLineSegments=!0,this.type="LineSegments"}computeLineDistances(){let e=this.geometry;if(e.index===null){let t=e.attributes.position,i=[];for(let n=0,r=t.count;n<r;n+=2)bd.fromBufferAttribute(t,n),xd.fromBufferAttribute(t,n+1),i[n]=n===0?0:i[n-1],i[n+1]=i[n]+bd.distanceTo(xd);e.setAttribute("lineDistance",new Le(i,1))}else console.warn("THREE.LineSegments.computeLineDistances(): Computation only possible with non-indexed BufferGeometry.");return this}};var cs=class extends $i{static get type(){return"PointsMaterial"}constructor(e){super(),this.isPointsMaterial=!0,this.color=new ue(16777215),this.map=null,this.alphaMap=null,this.size=1,this.sizeAttenuation=!0,this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.alphaMap=e.alphaMap,this.size=e.size,this.sizeAttenuation=e.sizeAttenuation,this.fog=e.fog,this}},yd=new et,ah=new lr,oo=new Ci,lo=new R,pr=class extends Xt{constructor(e=new rt,t=new cs){super(),this.isPoints=!0,this.type="Points",this.geometry=e,this.material=t,this.updateMorphTargets()}copy(e,t){return super.copy(e,t),this.material=Array.isArray(e.material)?e.material.slice():e.material,this.geometry=e.geometry,this}raycast(e,t){let i=this.geometry,n=this.matrixWorld,r=e.params.Points.threshold,s=i.drawRange;if(i.boundingSphere===null&&i.computeBoundingSphere(),oo.copy(i.boundingSphere),oo.applyMatrix4(n),oo.radius+=r,e.ray.intersectsSphere(oo)===!1)return;yd.copy(n).invert(),ah.copy(e.ray).applyMatrix4(yd);let o=r/((this.scale.x+this.scale.y+this.scale.z)/3),l=o*o,c=i.index,h=i.attributes.position;if(c!==null)for(let u=Math.max(0,s.start),d=Math.min(c.count,s.start+s.count);u<d;u++){let p=c.getX(u);lo.fromBufferAttribute(h,p),_d(lo,p,l,n,e,t,this)}else for(let u=Math.max(0,s.start),d=Math.min(h.count,s.start+s.count);u<d;u++)lo.fromBufferAttribute(h,u),_d(lo,u,l,n,e,t,this)}updateMorphTargets(){let e=this.geometry.morphAttributes,t=Object.keys(e);if(t.length>0){let i=e[t[0]];if(i!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let n=0,r=i.length;n<r;n++){let s=i[n].name||String(n);this.morphTargetInfluences.push(0),this.morphTargetDictionary[s]=n}}}}};function _d(a,e,t,i,n,r,s){let o=ah.distanceSqToPoint(a);if(o<t){let l=new R;ah.closestPointToPoint(a,l),l.applyMatrix4(i);let c=n.ray.origin.distanceTo(l);if(c<n.near||c>n.far)return;r.push({distance:c,distanceToRay:Math.sqrt(o),point:l,index:e,face:null,faceIndex:null,barycoord:null,object:s})}}var _i=class extends gi{constructor(e,t,i,n,r,s,o,l,c){super(e,t,i,n,r,s,o,l,c),this.isCanvasTexture=!0,this.needsUpdate=!0}},Di=class{constructor(){this.type="Curve",this.arcLengthDivisions=200}getPoint(){return console.warn("THREE.Curve: .getPoint() not implemented."),null}getPointAt(e,t){let i=this.getUtoTmapping(e);return this.getPoint(i,t)}getPoints(e=5){let t=[];for(let i=0;i<=e;i++)t.push(this.getPoint(i/e));return t}getSpacedPoints(e=5){let t=[];for(let i=0;i<=e;i++)t.push(this.getPointAt(i/e));return t}getLength(){let e=this.getLengths();return e[e.length-1]}getLengths(e=this.arcLengthDivisions){if(this.cacheArcLengths&&this.cacheArcLengths.length===e+1&&!this.needsUpdate)return this.cacheArcLengths;this.needsUpdate=!1;let t=[],i,n=this.getPoint(0),r=0;t.push(0);for(let s=1;s<=e;s++)i=this.getPoint(s/e),r+=i.distanceTo(n),t.push(r),n=i;return this.cacheArcLengths=t,t}updateArcLengths(){this.needsUpdate=!0,this.getLengths()}getUtoTmapping(e,t){let i=this.getLengths(),n=0,r=i.length,s;s=t||e*i[r-1];let o,l=0,c=r-1;for(;l<=c;)if(n=Math.floor(l+(c-l)/2),o=i[n]-s,o<0)l=n+1;else{if(!(o>0)){c=n;break}c=n-1}if(n=c,i[n]===s)return n/(r-1);let h=i[n];return(n+(s-h)/(i[n+1]-h))/(r-1)}getTangent(e,t){let n=e-1e-4,r=e+1e-4;n<0&&(n=0),r>1&&(r=1);let s=this.getPoint(n),o=this.getPoint(r),l=t||(s.isVector2?new fe:new R);return l.copy(o).sub(s).normalize(),l}getTangentAt(e,t){let i=this.getUtoTmapping(e);return this.getTangent(i,t)}computeFrenetFrames(e,t){let i=new R,n=[],r=[],s=[],o=new R,l=new et;for(let p=0;p<=e;p++){let m=p/e;n[p]=this.getTangentAt(m,new R)}r[0]=new R,s[0]=new R;let c=Number.MAX_VALUE,h=Math.abs(n[0].x),u=Math.abs(n[0].y),d=Math.abs(n[0].z);h<=c&&(c=h,i.set(1,0,0)),u<=c&&(c=u,i.set(0,1,0)),d<=c&&i.set(0,0,1),o.crossVectors(n[0],i).normalize(),r[0].crossVectors(n[0],o),s[0].crossVectors(n[0],r[0]);for(let p=1;p<=e;p++){if(r[p]=r[p-1].clone(),s[p]=s[p-1].clone(),o.crossVectors(n[p-1],n[p]),o.length()>Number.EPSILON){o.normalize();let m=Math.acos(Jt(n[p-1].dot(n[p]),-1,1));r[p].applyMatrix4(l.makeRotationAxis(o,m))}s[p].crossVectors(n[p],r[p])}if(t===!0){let p=Math.acos(Jt(r[0].dot(r[e]),-1,1));p/=e,n[0].dot(o.crossVectors(r[0],r[e]))>0&&(p=-p);for(let m=1;m<=e;m++)r[m].applyMatrix4(l.makeRotationAxis(n[m],p*m)),s[m].crossVectors(n[m],r[m])}return{tangents:n,normals:r,binormals:s}}clone(){return new this.constructor().copy(this)}copy(e){return this.arcLengthDivisions=e.arcLengthDivisions,this}toJSON(){let e={metadata:{version:4.6,type:"Curve",generator:"Curve.toJSON"}};return e.arcLengthDivisions=this.arcLengthDivisions,e.type=this.type,e}fromJSON(e){return this.arcLengthDivisions=e.arcLengthDivisions,this}},hs=class extends Di{constructor(e=0,t=0,i=1,n=1,r=0,s=2*Math.PI,o=!1,l=0){super(),this.isEllipseCurve=!0,this.type="EllipseCurve",this.aX=e,this.aY=t,this.xRadius=i,this.yRadius=n,this.aStartAngle=r,this.aEndAngle=s,this.aClockwise=o,this.aRotation=l}getPoint(e,t=new fe){let i=t,n=2*Math.PI,r=this.aEndAngle-this.aStartAngle,s=Math.abs(r)<Number.EPSILON;for(;r<0;)r+=n;for(;r>n;)r-=n;r<Number.EPSILON&&(r=s?0:n),this.aClockwise!==!0||s||(r===n?r=-n:r-=n);let o=this.aStartAngle+e*r,l=this.aX+this.xRadius*Math.cos(o),c=this.aY+this.yRadius*Math.sin(o);if(this.aRotation!==0){let h=Math.cos(this.aRotation),u=Math.sin(this.aRotation),d=l-this.aX,p=c-this.aY;l=d*h-p*u+this.aX,c=d*u+p*h+this.aY}return i.set(l,c)}copy(e){return super.copy(e),this.aX=e.aX,this.aY=e.aY,this.xRadius=e.xRadius,this.yRadius=e.yRadius,this.aStartAngle=e.aStartAngle,this.aEndAngle=e.aEndAngle,this.aClockwise=e.aClockwise,this.aRotation=e.aRotation,this}toJSON(){let e=super.toJSON();return e.aX=this.aX,e.aY=this.aY,e.xRadius=this.xRadius,e.yRadius=this.yRadius,e.aStartAngle=this.aStartAngle,e.aEndAngle=this.aEndAngle,e.aClockwise=this.aClockwise,e.aRotation=this.aRotation,e}fromJSON(e){return super.fromJSON(e),this.aX=e.aX,this.aY=e.aY,this.xRadius=e.xRadius,this.yRadius=e.yRadius,this.aStartAngle=e.aStartAngle,this.aEndAngle=e.aEndAngle,this.aClockwise=e.aClockwise,this.aRotation=e.aRotation,this}},rh=class extends hs{constructor(e,t,i,n,r,s){super(e,t,i,i,n,r,s),this.isArcCurve=!0,this.type="ArcCurve"}};function Oh(){let a=0,e=0,t=0,i=0;function n(r,s,o,l){a=r,e=o,t=-3*r+3*s-2*o-l,i=2*r-2*s+o+l}return{initCatmullRom:function(r,s,o,l,c){n(s,o,c*(o-r),c*(l-s))},initNonuniformCatmullRom:function(r,s,o,l,c,h,u){let d=(s-r)/c-(o-r)/(c+h)+(o-s)/h,p=(o-s)/h-(l-s)/(h+u)+(l-o)/u;d*=h,p*=h,n(s,o,d,p)},calc:function(r){let s=r*r;return a+e*r+t*s+i*(s*r)}}}var co=new R,ec=new Oh,tc=new Oh,ic=new Oh,fa=class extends Di{constructor(e=[],t=!1,i="centripetal",n=.5){super(),this.isCatmullRomCurve3=!0,this.type="CatmullRomCurve3",this.points=e,this.closed=t,this.curveType=i,this.tension=n}getPoint(e,t=new R){let i=t,n=this.points,r=n.length,s=(r-(this.closed?0:1))*e,o,l,c=Math.floor(s),h=s-c;this.closed?c+=c>0?0:(Math.floor(Math.abs(c)/r)+1)*r:h===0&&c===r-1&&(c=r-2,h=1),this.closed||c>0?o=n[(c-1)%r]:(co.subVectors(n[0],n[1]).add(n[0]),o=co);let u=n[c%r],d=n[(c+1)%r];if(this.closed||c+2<r?l=n[(c+2)%r]:(co.subVectors(n[r-1],n[r-2]).add(n[r-1]),l=co),this.curveType==="centripetal"||this.curveType==="chordal"){let p=this.curveType==="chordal"?.5:.25,m=Math.pow(o.distanceToSquared(u),p),x=Math.pow(u.distanceToSquared(d),p),f=Math.pow(d.distanceToSquared(l),p);x<1e-4&&(x=1),m<1e-4&&(m=x),f<1e-4&&(f=x),ec.initNonuniformCatmullRom(o.x,u.x,d.x,l.x,m,x,f),tc.initNonuniformCatmullRom(o.y,u.y,d.y,l.y,m,x,f),ic.initNonuniformCatmullRom(o.z,u.z,d.z,l.z,m,x,f)}else this.curveType==="catmullrom"&&(ec.initCatmullRom(o.x,u.x,d.x,l.x,this.tension),tc.initCatmullRom(o.y,u.y,d.y,l.y,this.tension),ic.initCatmullRom(o.z,u.z,d.z,l.z,this.tension));return i.set(ec.calc(h),tc.calc(h),ic.calc(h)),i}copy(e){super.copy(e),this.points=[];for(let t=0,i=e.points.length;t<i;t++){let n=e.points[t];this.points.push(n.clone())}return this.closed=e.closed,this.curveType=e.curveType,this.tension=e.tension,this}toJSON(){let e=super.toJSON();e.points=[];for(let t=0,i=this.points.length;t<i;t++){let n=this.points[t];e.points.push(n.toArray())}return e.closed=this.closed,e.curveType=this.curveType,e.tension=this.tension,e}fromJSON(e){super.fromJSON(e),this.points=[];for(let t=0,i=e.points.length;t<i;t++){let n=e.points[t];this.points.push(new R().fromArray(n))}return this.closed=e.closed,this.curveType=e.curveType,this.tension=e.tension,this}};function Md(a,e,t,i,n){let r=.5*(i-e),s=.5*(n-t),o=a*a;return(2*t-2*i+r+s)*(a*o)+(-3*t+3*i-2*r-s)*o+r*a+t}function Zr(a,e,t,i){return(function(n,r){let s=1-n;return s*s*r})(a,e)+(function(n,r){return 2*(1-n)*n*r})(a,t)+(function(n,r){return n*n*r})(a,i)}function Qr(a,e,t,i,n){return(function(r,s){let o=1-r;return o*o*o*s})(a,e)+(function(r,s){let o=1-r;return 3*o*o*r*s})(a,t)+(function(r,s){return 3*(1-r)*r*r*s})(a,i)+(function(r,s){return r*r*r*s})(a,n)}var Oo=class extends Di{constructor(e=new fe,t=new fe,i=new fe,n=new fe){super(),this.isCubicBezierCurve=!0,this.type="CubicBezierCurve",this.v0=e,this.v1=t,this.v2=i,this.v3=n}getPoint(e,t=new fe){let i=t,n=this.v0,r=this.v1,s=this.v2,o=this.v3;return i.set(Qr(e,n.x,r.x,s.x,o.x),Qr(e,n.y,r.y,s.y,o.y)),i}copy(e){return super.copy(e),this.v0.copy(e.v0),this.v1.copy(e.v1),this.v2.copy(e.v2),this.v3.copy(e.v3),this}toJSON(){let e=super.toJSON();return e.v0=this.v0.toArray(),e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e.v3=this.v3.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v0.fromArray(e.v0),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this.v3.fromArray(e.v3),this}},sh=class extends Di{constructor(e=new R,t=new R,i=new R,n=new R){super(),this.isCubicBezierCurve3=!0,this.type="CubicBezierCurve3",this.v0=e,this.v1=t,this.v2=i,this.v3=n}getPoint(e,t=new R){let i=t,n=this.v0,r=this.v1,s=this.v2,o=this.v3;return i.set(Qr(e,n.x,r.x,s.x,o.x),Qr(e,n.y,r.y,s.y,o.y),Qr(e,n.z,r.z,s.z,o.z)),i}copy(e){return super.copy(e),this.v0.copy(e.v0),this.v1.copy(e.v1),this.v2.copy(e.v2),this.v3.copy(e.v3),this}toJSON(){let e=super.toJSON();return e.v0=this.v0.toArray(),e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e.v3=this.v3.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v0.fromArray(e.v0),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this.v3.fromArray(e.v3),this}},Bo=class extends Di{constructor(e=new fe,t=new fe){super(),this.isLineCurve=!0,this.type="LineCurve",this.v1=e,this.v2=t}getPoint(e,t=new fe){let i=t;return e===1?i.copy(this.v2):(i.copy(this.v2).sub(this.v1),i.multiplyScalar(e).add(this.v1)),i}getPointAt(e,t){return this.getPoint(e,t)}getTangent(e,t=new fe){return t.subVectors(this.v2,this.v1).normalize()}getTangentAt(e,t){return this.getTangent(e,t)}copy(e){return super.copy(e),this.v1.copy(e.v1),this.v2.copy(e.v2),this}toJSON(){let e=super.toJSON();return e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this}},oh=class extends Di{constructor(e=new R,t=new R){super(),this.isLineCurve3=!0,this.type="LineCurve3",this.v1=e,this.v2=t}getPoint(e,t=new R){let i=t;return e===1?i.copy(this.v2):(i.copy(this.v2).sub(this.v1),i.multiplyScalar(e).add(this.v1)),i}getPointAt(e,t){return this.getPoint(e,t)}getTangent(e,t=new R){return t.subVectors(this.v2,this.v1).normalize()}getTangentAt(e,t){return this.getTangent(e,t)}copy(e){return super.copy(e),this.v1.copy(e.v1),this.v2.copy(e.v2),this}toJSON(){let e=super.toJSON();return e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this}},Go=class extends Di{constructor(e=new fe,t=new fe,i=new fe){super(),this.isQuadraticBezierCurve=!0,this.type="QuadraticBezierCurve",this.v0=e,this.v1=t,this.v2=i}getPoint(e,t=new fe){let i=t,n=this.v0,r=this.v1,s=this.v2;return i.set(Zr(e,n.x,r.x,s.x),Zr(e,n.y,r.y,s.y)),i}copy(e){return super.copy(e),this.v0.copy(e.v0),this.v1.copy(e.v1),this.v2.copy(e.v2),this}toJSON(){let e=super.toJSON();return e.v0=this.v0.toArray(),e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v0.fromArray(e.v0),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this}},Vo=class extends Di{constructor(e=new R,t=new R,i=new R){super(),this.isQuadraticBezierCurve3=!0,this.type="QuadraticBezierCurve3",this.v0=e,this.v1=t,this.v2=i}getPoint(e,t=new R){let i=t,n=this.v0,r=this.v1,s=this.v2;return i.set(Zr(e,n.x,r.x,s.x),Zr(e,n.y,r.y,s.y),Zr(e,n.z,r.z,s.z)),i}copy(e){return super.copy(e),this.v0.copy(e.v0),this.v1.copy(e.v1),this.v2.copy(e.v2),this}toJSON(){let e=super.toJSON();return e.v0=this.v0.toArray(),e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v0.fromArray(e.v0),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this}},ma=class extends Di{constructor(e=[]){super(),this.isSplineCurve=!0,this.type="SplineCurve",this.points=e}getPoint(e,t=new fe){let i=t,n=this.points,r=(n.length-1)*e,s=Math.floor(r),o=r-s,l=n[s===0?s:s-1],c=n[s],h=n[s>n.length-2?n.length-1:s+1],u=n[s>n.length-3?n.length-1:s+2];return i.set(Md(o,l.x,c.x,h.x,u.x),Md(o,l.y,c.y,h.y,u.y)),i}copy(e){super.copy(e),this.points=[];for(let t=0,i=e.points.length;t<i;t++){let n=e.points[t];this.points.push(n.clone())}return this}toJSON(){let e=super.toJSON();e.points=[];for(let t=0,i=this.points.length;t<i;t++){let n=this.points[t];e.points.push(n.toArray())}return e}fromJSON(e){super.fromJSON(e),this.points=[];for(let t=0,i=e.points.length;t<i;t++){let n=e.points[t];this.points.push(new fe().fromArray(n))}return this}},qo=Object.freeze({__proto__:null,ArcCurve:rh,CatmullRomCurve3:fa,CubicBezierCurve:Oo,CubicBezierCurve3:sh,EllipseCurve:hs,LineCurve:Bo,LineCurve3:oh,QuadraticBezierCurve:Go,QuadraticBezierCurve3:Vo,SplineCurve:ma}),lh=class extends Di{constructor(){super(),this.type="CurvePath",this.curves=[],this.autoClose=!1}add(e){this.curves.push(e)}closePath(){let e=this.curves[0].getPoint(0),t=this.curves[this.curves.length-1].getPoint(1);if(!e.equals(t)){let i=e.isVector2===!0?"LineCurve":"LineCurve3";this.curves.push(new qo[i](t,e))}return this}getPoint(e,t){let i=e*this.getLength(),n=this.getCurveLengths(),r=0;for(;r<n.length;){if(n[r]>=i){let s=n[r]-i,o=this.curves[r],l=o.getLength(),c=l===0?0:1-s/l;return o.getPointAt(c,t)}r++}return null}getLength(){let e=this.getCurveLengths();return e[e.length-1]}updateArcLengths(){this.needsUpdate=!0,this.cacheLengths=null,this.getCurveLengths()}getCurveLengths(){if(this.cacheLengths&&this.cacheLengths.length===this.curves.length)return this.cacheLengths;let e=[],t=0;for(let i=0,n=this.curves.length;i<n;i++)t+=this.curves[i].getLength(),e.push(t);return this.cacheLengths=e,e}getSpacedPoints(e=40){let t=[];for(let i=0;i<=e;i++)t.push(this.getPoint(i/e));return this.autoClose&&t.push(t[0]),t}getPoints(e=12){let t=[],i;for(let n=0,r=this.curves;n<r.length;n++){let s=r[n],o=s.isEllipseCurve?2*e:s.isLineCurve||s.isLineCurve3?1:s.isSplineCurve?e*s.points.length:e,l=s.getPoints(o);for(let c=0;c<l.length;c++){let h=l[c];i&&i.equals(h)||(t.push(h),i=h)}}return this.autoClose&&t.length>1&&!t[t.length-1].equals(t[0])&&t.push(t[0]),t}copy(e){super.copy(e),this.curves=[];for(let t=0,i=e.curves.length;t<i;t++){let n=e.curves[t];this.curves.push(n.clone())}return this.autoClose=e.autoClose,this}toJSON(){let e=super.toJSON();e.autoClose=this.autoClose,e.curves=[];for(let t=0,i=this.curves.length;t<i;t++){let n=this.curves[t];e.curves.push(n.toJSON())}return e}fromJSON(e){super.fromJSON(e),this.autoClose=e.autoClose,this.curves=[];for(let t=0,i=e.curves.length;t<i;t++){let n=e.curves[t];this.curves.push(new qo[n.type]().fromJSON(n))}return this}},ga=class extends lh{constructor(e){super(),this.type="Path",this.currentPoint=new fe,e&&this.setFromPoints(e)}setFromPoints(e){this.moveTo(e[0].x,e[0].y);for(let t=1,i=e.length;t<i;t++)this.lineTo(e[t].x,e[t].y);return this}moveTo(e,t){return this.currentPoint.set(e,t),this}lineTo(e,t){let i=new Bo(this.currentPoint.clone(),new fe(e,t));return this.curves.push(i),this.currentPoint.set(e,t),this}quadraticCurveTo(e,t,i,n){let r=new Go(this.currentPoint.clone(),new fe(e,t),new fe(i,n));return this.curves.push(r),this.currentPoint.set(i,n),this}bezierCurveTo(e,t,i,n,r,s){let o=new Oo(this.currentPoint.clone(),new fe(e,t),new fe(i,n),new fe(r,s));return this.curves.push(o),this.currentPoint.set(r,s),this}splineThru(e){let t=[this.currentPoint.clone()].concat(e),i=new ma(t);return this.curves.push(i),this.currentPoint.copy(e[e.length-1]),this}arc(e,t,i,n,r,s){let o=this.currentPoint.x,l=this.currentPoint.y;return this.absarc(e+o,t+l,i,n,r,s),this}absarc(e,t,i,n,r,s){return this.absellipse(e,t,i,i,n,r,s),this}ellipse(e,t,i,n,r,s,o,l){let c=this.currentPoint.x,h=this.currentPoint.y;return this.absellipse(e+c,t+h,i,n,r,s,o,l),this}absellipse(e,t,i,n,r,s,o,l){let c=new hs(e,t,i,n,r,s,o,l);if(this.curves.length>0){let u=c.getPoint(0);u.equals(this.currentPoint)||this.lineTo(u.x,u.y)}this.curves.push(c);let h=c.getPoint(1);return this.currentPoint.copy(h),this}copy(e){return super.copy(e),this.currentPoint.copy(e.currentPoint),this}toJSON(){let e=super.toJSON();return e.currentPoint=this.currentPoint.toArray(),e}fromJSON(e){return super.fromJSON(e),this.currentPoint.fromArray(e.currentPoint),this}},va=class a extends rt{constructor(e=[new fe(0,-.5),new fe(.5,0),new fe(0,.5)],t=12,i=0,n=2*Math.PI){super(),this.type="LatheGeometry",this.parameters={points:e,segments:t,phiStart:i,phiLength:n},t=Math.floor(t),n=Jt(n,0,2*Math.PI);let r=[],s=[],o=[],l=[],c=[],h=1/t,u=new R,d=new fe,p=new R,m=new R,x=new R,f=0,v=0;for(let g=0;g<=e.length-1;g++)switch(g){case 0:f=e[g+1].x-e[g].x,v=e[g+1].y-e[g].y,p.x=1*v,p.y=-f,p.z=0*v,x.copy(p),p.normalize(),l.push(p.x,p.y,p.z);break;case e.length-1:l.push(x.x,x.y,x.z);break;default:f=e[g+1].x-e[g].x,v=e[g+1].y-e[g].y,p.x=1*v,p.y=-f,p.z=0*v,m.copy(p),p.x+=x.x,p.y+=x.y,p.z+=x.z,p.normalize(),l.push(p.x,p.y,p.z),x.copy(m)}for(let g=0;g<=t;g++){let b=i+g*h*n,y=Math.sin(b),E=Math.cos(b);for(let _=0;_<=e.length-1;_++){u.x=e[_].x*y,u.y=e[_].y,u.z=e[_].x*E,s.push(u.x,u.y,u.z),d.x=g/t,d.y=_/(e.length-1),o.push(d.x,d.y);let k=l[3*_+0]*y,D=l[3*_+1],z=l[3*_+0]*E;c.push(k,D,z)}}for(let g=0;g<t;g++)for(let b=0;b<e.length-1;b++){let y=b+g*e.length,E=y,_=y+e.length,k=y+e.length+1,D=y+1;r.push(E,_,D),r.push(k,D,_)}this.setIndex(r),this.setAttribute("position",new Le(s,3)),this.setAttribute("uv",new Le(o,2)),this.setAttribute("normal",new Le(c,3))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.points,e.segments,e.phiStart,e.phiLength)}},ch=class a extends va{constructor(e=1,t=1,i=4,n=8){let r=new ga;r.absarc(0,-t/2,e,1.5*Math.PI,0),r.absarc(0,t/2,e,0,.5*Math.PI),super(r.getPoints(i),n),this.type="CapsuleGeometry",this.parameters={radius:e,length:t,capSegments:i,radialSegments:n}}static fromJSON(e){return new a(e.radius,e.length,e.capSegments,e.radialSegments)}},on=class a extends rt{constructor(e=1,t=32,i=0,n=2*Math.PI){super(),this.type="CircleGeometry",this.parameters={radius:e,segments:t,thetaStart:i,thetaLength:n},t=Math.max(3,t);let r=[],s=[],o=[],l=[],c=new R,h=new fe;s.push(0,0,0),o.push(0,0,1),l.push(.5,.5);for(let u=0,d=3;u<=t;u++,d+=3){let p=i+u/t*n;c.x=e*Math.cos(p),c.y=e*Math.sin(p),s.push(c.x,c.y,c.z),o.push(0,0,1),h.x=(s[d]/e+1)/2,h.y=(s[d+1]/e+1)/2,l.push(h.x,h.y)}for(let u=1;u<=t;u++)r.push(u,u+1,0);this.setIndex(r),this.setAttribute("position",new Le(s,3)),this.setAttribute("normal",new Le(o,3)),this.setAttribute("uv",new Le(l,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.radius,e.segments,e.thetaStart,e.thetaLength)}},zt=class a extends rt{constructor(e=1,t=1,i=1,n=32,r=1,s=!1,o=0,l=2*Math.PI){super(),this.type="CylinderGeometry",this.parameters={radiusTop:e,radiusBottom:t,height:i,radialSegments:n,heightSegments:r,openEnded:s,thetaStart:o,thetaLength:l};let c=this;n=Math.floor(n),r=Math.floor(r);let h=[],u=[],d=[],p=[],m=0,x=[],f=i/2,v=0;function g(b){let y=m,E=new fe,_=new R,k=0,D=b===!0?e:t,z=b===!0?1:-1;for(let B=1;B<=n;B++)u.push(0,f*z,0),d.push(0,z,0),p.push(.5,.5),m++;let O=m;for(let B=0;B<=n;B++){let G=B/n*l+o,$=Math.cos(G),H=Math.sin(G);_.x=D*H,_.y=f*z,_.z=D*$,u.push(_.x,_.y,_.z),d.push(0,z,0),E.x=.5*$+.5,E.y=.5*H*z+.5,p.push(E.x,E.y),m++}for(let B=0;B<n;B++){let G=y+B,$=O+B;b===!0?h.push($,$+1,G):h.push($+1,$,G),k+=3}c.addGroup(v,k,b===!0?1:2),v+=k}(function(){let b=new R,y=new R,E=0,_=(t-e)/i;for(let k=0;k<=r;k++){let D=[],z=k/r,O=z*(t-e)+e;for(let B=0;B<=n;B++){let G=B/n,$=G*l+o,H=Math.sin($),W=Math.cos($);y.x=O*H,y.y=-z*i+f,y.z=O*W,u.push(y.x,y.y,y.z),b.set(H,_,W).normalize(),d.push(b.x,b.y,b.z),p.push(G,1-z),D.push(m++)}x.push(D)}for(let k=0;k<n;k++)for(let D=0;D<r;D++){let z=x[D][k],O=x[D+1][k],B=x[D+1][k+1],G=x[D][k+1];(e>0||D!==0)&&(h.push(z,O,G),E+=3),(t>0||D!==r-1)&&(h.push(O,B,G),E+=3)}c.addGroup(v,E,0),v+=E})(),s===!1&&(e>0&&g(!0),t>0&&g(!1)),this.setIndex(h),this.setAttribute("position",new Le(u,3)),this.setAttribute("normal",new Le(d,3)),this.setAttribute("uv",new Le(p,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.radiusTop,e.radiusBottom,e.height,e.radialSegments,e.heightSegments,e.openEnded,e.thetaStart,e.thetaLength)}},ba=class a extends zt{constructor(e=1,t=1,i=32,n=1,r=!1,s=0,o=2*Math.PI){super(0,e,t,i,n,r,s,o),this.type="ConeGeometry",this.parameters={radius:e,height:t,radialSegments:i,heightSegments:n,openEnded:r,thetaStart:s,thetaLength:o}}static fromJSON(e){return new a(e.radius,e.height,e.radialSegments,e.heightSegments,e.openEnded,e.thetaStart,e.thetaLength)}},xa=class a extends rt{constructor(e=[],t=[],i=1,n=0){super(),this.type="PolyhedronGeometry",this.parameters={vertices:e,indices:t,radius:i,detail:n};let r=[],s=[];function o(d,p,m,x){let f=x+1,v=[];for(let g=0;g<=f;g++){v[g]=[];let b=d.clone().lerp(m,g/f),y=p.clone().lerp(m,g/f),E=f-g;for(let _=0;_<=E;_++)v[g][_]=_===0&&g===f?b:b.clone().lerp(y,_/E)}for(let g=0;g<f;g++)for(let b=0;b<2*(f-g)-1;b++){let y=Math.floor(b/2);b%2==0?(l(v[g][y+1]),l(v[g+1][y]),l(v[g][y])):(l(v[g][y+1]),l(v[g+1][y+1]),l(v[g+1][y]))}}function l(d){r.push(d.x,d.y,d.z)}function c(d,p){let m=3*d;p.x=e[m+0],p.y=e[m+1],p.z=e[m+2]}function h(d,p,m,x){x<0&&d.x===1&&(s[p]=d.x-1),m.x===0&&m.z===0&&(s[p]=x/2/Math.PI+.5)}function u(d){return Math.atan2(d.z,-d.x)}(function(d){let p=new R,m=new R,x=new R;for(let f=0;f<t.length;f+=3)c(t[f+0],p),c(t[f+1],m),c(t[f+2],x),o(p,m,x,d)})(n),(function(d){let p=new R;for(let m=0;m<r.length;m+=3)p.x=r[m+0],p.y=r[m+1],p.z=r[m+2],p.normalize().multiplyScalar(d),r[m+0]=p.x,r[m+1]=p.y,r[m+2]=p.z})(i),(function(){let d=new R;for(let m=0;m<r.length;m+=3){d.x=r[m+0],d.y=r[m+1],d.z=r[m+2];let x=u(d)/2/Math.PI+.5,f=(p=d,Math.atan2(-p.y,Math.sqrt(p.x*p.x+p.z*p.z))/Math.PI+.5);s.push(x,1-f)}var p;(function(){let m=new R,x=new R,f=new R,v=new R,g=new fe,b=new fe,y=new fe;for(let E=0,_=0;E<r.length;E+=9,_+=6){m.set(r[E+0],r[E+1],r[E+2]),x.set(r[E+3],r[E+4],r[E+5]),f.set(r[E+6],r[E+7],r[E+8]),g.set(s[_+0],s[_+1]),b.set(s[_+2],s[_+3]),y.set(s[_+4],s[_+5]),v.copy(m).add(x).add(f).divideScalar(3);let k=u(v);h(g,_+0,m,k),h(b,_+2,x,k),h(y,_+4,f,k)}})(),(function(){for(let m=0;m<s.length;m+=6){let x=s[m+0],f=s[m+2],v=s[m+4],g=Math.max(x,f,v),b=Math.min(x,f,v);g>.9&&b<.1&&(x<.2&&(s[m+0]+=1),f<.2&&(s[m+2]+=1),v<.2&&(s[m+4]+=1))}})()})(),this.setAttribute("position",new Le(r,3)),this.setAttribute("normal",new Le(r.slice(),3)),this.setAttribute("uv",new Le(s,2)),n===0?this.computeVertexNormals():this.normalizeNormals()}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.vertices,e.indices,e.radius,e.details)}},hh=class a extends xa{constructor(e=1,t=0){let i=(1+Math.sqrt(5))/2,n=1/i;super([-1,-1,-1,-1,-1,1,-1,1,-1,-1,1,1,1,-1,-1,1,-1,1,1,1,-1,1,1,1,0,-n,-i,0,-n,i,0,n,-i,0,n,i,-n,-i,0,-n,i,0,n,-i,0,n,i,0,-i,0,-n,i,0,-n,-i,0,n,i,0,n],[3,11,7,3,7,15,3,15,13,7,19,17,7,17,6,7,6,15,17,4,8,17,8,10,17,10,6,8,0,16,8,16,2,8,2,10,0,12,1,0,1,18,0,18,16,6,10,2,6,2,13,6,13,15,2,16,18,2,18,3,2,3,13,18,1,9,18,9,11,18,11,3,4,14,12,4,12,0,4,0,8,11,9,5,11,5,19,11,19,7,19,5,14,19,14,4,19,4,17,1,12,14,1,14,5,1,5,9],e,t),this.type="DodecahedronGeometry",this.parameters={radius:e,detail:t}}static fromJSON(e){return new a(e.radius,e.detail)}},ho=new R,uo=new R,nc=new R,po=new Tn,uh=class extends rt{constructor(e=null,t=1){if(super(),this.type="EdgesGeometry",this.parameters={geometry:e,thresholdAngle:t},e!==null){let n=Math.pow(10,4),r=Math.cos(Qa*t),s=e.getIndex(),o=e.getAttribute("position"),l=s?s.count:o.count,c=[0,0,0],h=["a","b","c"],u=new Array(3),d={},p=[];for(let m=0;m<l;m+=3){s?(c[0]=s.getX(m),c[1]=s.getX(m+1),c[2]=s.getX(m+2)):(c[0]=m,c[1]=m+1,c[2]=m+2);let{a:x,b:f,c:v}=po;if(x.fromBufferAttribute(o,c[0]),f.fromBufferAttribute(o,c[1]),v.fromBufferAttribute(o,c[2]),po.getNormal(nc),u[0]=`${Math.round(x.x*n)},${Math.round(x.y*n)},${Math.round(x.z*n)}`,u[1]=`${Math.round(f.x*n)},${Math.round(f.y*n)},${Math.round(f.z*n)}`,u[2]=`${Math.round(v.x*n)},${Math.round(v.y*n)},${Math.round(v.z*n)}`,u[0]!==u[1]&&u[1]!==u[2]&&u[2]!==u[0])for(let g=0;g<3;g++){let b=(g+1)%3,y=u[g],E=u[b],_=po[h[g]],k=po[h[b]],D=`${y}_${E}`,z=`${E}_${y}`;z in d&&d[z]?(nc.dot(d[z].normal)<=r&&(p.push(_.x,_.y,_.z),p.push(k.x,k.y,k.z)),d[z]=null):D in d||(d[D]={index0:c[g],index1:c[b],normal:nc.clone()})}}for(let m in d)if(d[m]){let{index0:x,index1:f}=d[m];ho.fromBufferAttribute(o,x),uo.fromBufferAttribute(o,f),p.push(ho.x,ho.y,ho.z),p.push(uo.x,uo.y,uo.z)}this.setAttribute("position",new Le(p,3))}}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}},Rn=class extends ga{constructor(e){super(e),this.uuid=sn(),this.type="Shape",this.holes=[]}getPointsHoles(e){let t=[];for(let i=0,n=this.holes.length;i<n;i++)t[i]=this.holes[i].getPoints(e);return t}extractPoints(e){return{shape:this.getPoints(e),holes:this.getPointsHoles(e)}}copy(e){super.copy(e),this.holes=[];for(let t=0,i=e.holes.length;t<i;t++){let n=e.holes[t];this.holes.push(n.clone())}return this}toJSON(){let e=super.toJSON();e.uuid=this.uuid,e.holes=[];for(let t=0,i=this.holes.length;t<i;t++){let n=this.holes[t];e.holes.push(n.toJSON())}return e}fromJSON(e){super.fromJSON(e),this.uuid=e.uuid,this.holes=[];for(let t=0,i=e.holes.length;t<i;t++){let n=e.holes[t];this.holes.push(new ga().fromJSON(n))}return this}},Rg=function(a,e,t=2){let i=e&&e.length,n=i?e[0]*t:a.length,r=Sd(a,0,n,t,!0),s=[];if(!r||r.next===r.prev)return s;let o,l,c,h,u,d,p;if(i&&(r=(function(m,x,f,v){let g=[],b,y,E,_,k;for(b=0,y=x.length;b<y;b++)E=x[b]*v,_=b<y-1?x[b+1]*v:m.length,k=Sd(m,E,_,v,!1),k===k.next&&(k.steiner=!0),g.push(zg(k));for(g.sort(Ig),b=0;b<g.length;b++)f=Dg(g[b],f);return f})(a,e,r,t)),a.length>80*t){o=c=a[0],l=h=a[1];for(let m=t;m<n;m+=t)u=a[m],d=a[m+1],u<o&&(o=u),d<l&&(l=d),u>c&&(c=u),d>h&&(h=d);p=Math.max(c-o,h-l),p=p!==0?32767/p:0}return us(r,s,t,o,l,p,0),s};function Sd(a,e,t,i,n){let r,s;if(n===(function(o,l,c,h){let u=0;for(let d=l,p=c-h;d<c;d+=h)u+=(o[p]-o[d])*(o[d+1]+o[p+1]),p=d;return u})(a,e,t,i)>0)for(r=e;r<t;r+=i)s=Td(r,a[r],a[r+1],s);else for(r=t-i;r>=e;r-=i)s=Td(r,a[r],a[r+1],s);return s&&el(s,s.next)&&(ps(s),s=s.next),s}function ya(a,e){if(!a)return a;e||(e=a);let t,i=a;do if(t=!1,i.steiner||!el(i,i.next)&&Gt(i.prev,i,i.next)!==0)i=i.next;else{if(ps(i),i=e=i.prev,i===i.next)break;t=!0}while(t||i!==e);return e}function us(a,e,t,i,n,r,s){if(!a)return;!s&&r&&(function(h,u,d,p){let m=h;do m.z===0&&(m.z=dh(m.x,m.y,u,d,p)),m.prevZ=m.prev,m.nextZ=m.next,m=m.next;while(m!==h);m.prevZ.nextZ=null,m.prevZ=null,(function(x){let f,v,g,b,y,E,_,k,D=1;do{for(v=x,x=null,y=null,E=0;v;){for(E++,g=v,_=0,f=0;f<D&&(_++,g=g.nextZ,g);f++);for(k=D;_>0||k>0&&g;)_!==0&&(k===0||!g||v.z<=g.z)?(b=v,v=v.nextZ,_--):(b=g,g=g.nextZ,k--),y?y.nextZ=b:x=b,b.prevZ=y,y=b;v=g}y.nextZ=null,D*=2}while(E>1)})(m)})(a,i,n,r);let o,l,c=a;for(;a.prev!==a.next;)if(o=a.prev,l=a.next,r?kg(a,i,n,r):Cg(a))e.push(o.i/t|0),e.push(a.i/t|0),e.push(l.i/t|0),ps(a),a=l.next,c=l.next;else if((a=l)===c){s?s===1?us(a=Pg(ya(a),e,t),e,t,i,n,r,2):s===2&&Lg(a,e,t,i,n,r):us(ya(a),e,t,i,n,r,1);break}}function Cg(a){let e=a.prev,t=a,i=a.next;if(Gt(e,t,i)>=0)return!1;let n=e.x,r=t.x,s=i.x,o=e.y,l=t.y,c=i.y,h=n<r?n<s?n:s:r<s?r:s,u=o<l?o<c?o:c:l<c?l:c,d=n>r?n>s?n:s:r>s?r:s,p=o>l?o>c?o:c:l>c?l:c,m=i.next;for(;m!==e;){if(m.x>=h&&m.x<=d&&m.y>=u&&m.y<=p&&Za(n,o,r,l,s,c,m.x,m.y)&&Gt(m.prev,m,m.next)>=0)return!1;m=m.next}return!0}function kg(a,e,t,i){let n=a.prev,r=a,s=a.next;if(Gt(n,r,s)>=0)return!1;let o=n.x,l=r.x,c=s.x,h=n.y,u=r.y,d=s.y,p=o<l?o<c?o:c:l<c?l:c,m=h<u?h<d?h:d:u<d?u:d,x=o>l?o>c?o:c:l>c?l:c,f=h>u?h>d?h:d:u>d?u:d,v=dh(p,m,e,t,i),g=dh(x,f,e,t,i),b=a.prevZ,y=a.nextZ;for(;b&&b.z>=v&&y&&y.z<=g;){if(b.x>=p&&b.x<=x&&b.y>=m&&b.y<=f&&b!==n&&b!==s&&Za(o,h,l,u,c,d,b.x,b.y)&&Gt(b.prev,b,b.next)>=0||(b=b.prevZ,y.x>=p&&y.x<=x&&y.y>=m&&y.y<=f&&y!==n&&y!==s&&Za(o,h,l,u,c,d,y.x,y.y)&&Gt(y.prev,y,y.next)>=0))return!1;y=y.nextZ}for(;b&&b.z>=v;){if(b.x>=p&&b.x<=x&&b.y>=m&&b.y<=f&&b!==n&&b!==s&&Za(o,h,l,u,c,d,b.x,b.y)&&Gt(b.prev,b,b.next)>=0)return!1;b=b.prevZ}for(;y&&y.z<=g;){if(y.x>=p&&y.x<=x&&y.y>=m&&y.y<=f&&y!==n&&y!==s&&Za(o,h,l,u,c,d,y.x,y.y)&&Gt(y.prev,y,y.next)>=0)return!1;y=y.nextZ}return!0}function Pg(a,e,t){let i=a;do{let n=i.prev,r=i.next.next;!el(n,r)&&ep(n,i,i.next,r)&&ds(n,r)&&ds(r,n)&&(e.push(n.i/t|0),e.push(i.i/t|0),e.push(r.i/t|0),ps(i),ps(i.next),i=a=r),i=i.next}while(i!==a);return ya(i)}function Lg(a,e,t,i,n,r){let s=a;do{let o=s.next.next;for(;o!==s.prev;){if(s.i!==o.i&&Ng(s,o)){let l=tp(s,o);return s=ya(s,s.next),l=ya(l,l.next),us(s,e,t,i,n,r,0),void us(l,e,t,i,n,r,0)}o=o.next}s=s.next}while(s!==a)}function Ig(a,e){return a.x-e.x}function Dg(a,e){let t=(function(n,r){let s,o=r,l=-1/0,c=n.x,h=n.y;do{if(h<=o.y&&h>=o.next.y&&o.next.y!==o.y){let f=o.x+(h-o.y)*(o.next.x-o.x)/(o.next.y-o.y);if(f<=c&&f>l&&(l=f,s=o.x<o.next.x?o:o.next,f===c))return s}o=o.next}while(o!==r);if(!s)return null;let u=s,d=s.x,p=s.y,m,x=1/0;o=s;do c>=o.x&&o.x>=d&&c!==o.x&&Za(h<p?c:l,h,d,p,h<p?l:c,h,o.x,o.y)&&(m=Math.abs(h-o.y)/(c-o.x),ds(o,n)&&(m<x||m===x&&(o.x>s.x||o.x===s.x&&Ug(s,o)))&&(s=o,x=m)),o=o.next;while(o!==u);return s})(a,e);if(!t)return e;let i=tp(t,a);return ya(i,i.next),ya(t,t.next)}function Ug(a,e){return Gt(a.prev,a,e.prev)<0&&Gt(e.next,a,a.next)<0}function dh(a,e,t,i,n){return(a=1431655765&((a=858993459&((a=252645135&((a=16711935&((a=(a-t)*n|0)|a<<8))|a<<4))|a<<2))|a<<1))|(e=1431655765&((e=858993459&((e=252645135&((e=16711935&((e=(e-i)*n|0)|e<<8))|e<<4))|e<<2))|e<<1))<<1}function zg(a){let e=a,t=a;do(e.x<t.x||e.x===t.x&&e.y<t.y)&&(t=e),e=e.next;while(e!==a);return t}function Za(a,e,t,i,n,r,s,o){return(n-s)*(e-o)>=(a-s)*(r-o)&&(a-s)*(i-o)>=(t-s)*(e-o)&&(t-s)*(r-o)>=(n-s)*(i-o)}function Ng(a,e){return a.next.i!==e.i&&a.prev.i!==e.i&&!(function(t,i){let n=t;do{if(n.i!==t.i&&n.next.i!==t.i&&n.i!==i.i&&n.next.i!==i.i&&ep(n,n.next,t,i))return!0;n=n.next}while(n!==t);return!1})(a,e)&&(ds(a,e)&&ds(e,a)&&(function(t,i){let n=t,r=!1,s=(t.x+i.x)/2,o=(t.y+i.y)/2;do n.y>o!=n.next.y>o&&n.next.y!==n.y&&s<(n.next.x-n.x)*(o-n.y)/(n.next.y-n.y)+n.x&&(r=!r),n=n.next;while(n!==t);return r})(a,e)&&(Gt(a.prev,a,e.prev)||Gt(a,e.prev,e))||el(a,e)&&Gt(a.prev,a,a.next)>0&&Gt(e.prev,e,e.next)>0)}function Gt(a,e,t){return(e.y-a.y)*(t.x-e.x)-(e.x-a.x)*(t.y-e.y)}function el(a,e){return a.x===e.x&&a.y===e.y}function ep(a,e,t,i){let n=mo(Gt(a,e,t)),r=mo(Gt(a,e,i)),s=mo(Gt(t,i,a)),o=mo(Gt(t,i,e));return n!==r&&s!==o||!(n!==0||!fo(a,t,e))||!(r!==0||!fo(a,i,e))||!(s!==0||!fo(t,a,i))||!(o!==0||!fo(t,e,i))}function fo(a,e,t){return e.x<=Math.max(a.x,t.x)&&e.x>=Math.min(a.x,t.x)&&e.y<=Math.max(a.y,t.y)&&e.y>=Math.min(a.y,t.y)}function mo(a){return a>0?1:a<0?-1:0}function ds(a,e){return Gt(a.prev,a,a.next)<0?Gt(a,e,a.next)>=0&&Gt(a,a.prev,e)>=0:Gt(a,e,a.prev)<0||Gt(a,a.next,e)<0}function tp(a,e){let t=new ph(a.i,a.x,a.y),i=new ph(e.i,e.x,e.y),n=a.next,r=e.prev;return a.next=e,e.prev=a,t.next=n,n.prev=t,i.next=t,t.prev=i,r.next=i,i.prev=r,i}function Td(a,e,t,i){let n=new ph(a,e,t);return i?(n.next=i.next,n.prev=i,i.next.prev=n,i.next=n):(n.prev=n,n.next=n),n}function ps(a){a.next.prev=a.prev,a.prev.next=a.next,a.prevZ&&(a.prevZ.nextZ=a.nextZ),a.nextZ&&(a.nextZ.prevZ=a.prevZ)}function ph(a,e,t){this.i=a,this.x=e,this.y=t,this.prev=null,this.next=null,this.z=0,this.prevZ=null,this.nextZ=null,this.steiner=!1}var Vn=class a{static area(e){let t=e.length,i=0;for(let n=t-1,r=0;r<t;n=r++)i+=e[n].x*e[r].y-e[r].x*e[n].y;return .5*i}static isClockWise(e){return a.area(e)<0}static triangulateShape(e,t){let i=[],n=[],r=[];wd(e),Ed(i,e);let s=e.length;t.forEach(wd);for(let l=0;l<t.length;l++)n.push(s),s+=t[l].length,Ed(i,t[l]);let o=Rg(i,n);for(let l=0;l<o.length;l+=3)r.push(o.slice(l,l+3));return r}};function wd(a){let e=a.length;e>2&&a[e-1].equals(a[0])&&a.pop()}function Ed(a,e){for(let t=0;t<e.length;t++)a.push(e[t].x),a.push(e[t].y)}var jn=class a extends rt{constructor(e=new Rn([new fe(.5,.5),new fe(-.5,.5),new fe(-.5,-.5),new fe(.5,-.5)]),t={}){super(),this.type="ExtrudeGeometry",this.parameters={shapes:e,options:t},e=Array.isArray(e)?e:[e];let i=this,n=[],r=[];for(let o=0,l=e.length;o<l;o++)s(e[o]);function s(o){let l=[],c=t.curveSegments!==void 0?t.curveSegments:12,h=t.steps!==void 0?t.steps:1,u=t.depth!==void 0?t.depth:1,d=t.bevelEnabled===void 0||t.bevelEnabled,p=t.bevelThickness!==void 0?t.bevelThickness:.2,m=t.bevelSize!==void 0?t.bevelSize:p-.1,x=t.bevelOffset!==void 0?t.bevelOffset:0,f=t.bevelSegments!==void 0?t.bevelSegments:3,v=t.extrudePath,g=t.UVGenerator!==void 0?t.UVGenerator:Fg,b,y,E,_,k,D=!1;v&&(b=v.getSpacedPoints(h),D=!0,d=!1,y=v.computeFrenetFrames(h,!1),E=new R,_=new R,k=new R),d||(f=0,p=0,m=0,x=0);let z=o.extractPoints(c),O=z.shape,B=z.holes;if(!Vn.isClockWise(O)){O=O.reverse();for(let U=0,S=B.length;U<S;U++){let w=B[U];Vn.isClockWise(w)&&(B[U]=w.reverse())}}let G=Vn.triangulateShape(O,B),$=O;for(let U=0,S=B.length;U<S;U++){let w=B[U];O=O.concat(w)}function H(U,S,w){return S||console.error("THREE.ExtrudeGeometry: vec does not exist"),U.clone().addScaledVector(S,w)}let W=O.length,j=G.length;function re(U,S,w){let M,L,C,Y=U.x-S.x,I=U.y-S.y,Q=w.x-U.x,Z=w.y-U.y,ce=Y*Y+I*I,_e=Y*Z-I*Q;if(Math.abs(_e)>Number.EPSILON){let ve=Math.sqrt(ce),Pe=Math.sqrt(Q*Q+Z*Z),Oe=S.x-I/ve,He=S.y+Y/ve,je=((w.x-Z/Pe-Oe)*Z-(w.y+Q/Pe-He)*Q)/(Y*Z-I*Q);M=Oe+Y*je-U.x,L=He+I*je-U.y;let De=M*M+L*L;if(De<=2)return new fe(M,L);C=Math.sqrt(De/2)}else{let ve=!1;Y>Number.EPSILON?Q>Number.EPSILON&&(ve=!0):Y<-Number.EPSILON?Q<-Number.EPSILON&&(ve=!0):Math.sign(I)===Math.sign(Z)&&(ve=!0),ve?(M=-I,L=Y,C=Math.sqrt(ce)):(M=Y,L=I,C=Math.sqrt(ce/2))}return new fe(M/C,L/C)}let ne=[];for(let U=0,S=$.length,w=S-1,M=U+1;U<S;U++,w++,M++)w===S&&(w=0),M===S&&(M=0),ne[U]=re($[U],$[w],$[M]);let ge=[],Ae,ae=ne.concat();for(let U=0,S=B.length;U<S;U++){let w=B[U];Ae=[];for(let M=0,L=w.length,C=L-1,Y=M+1;M<L;M++,C++,Y++)C===L&&(C=0),Y===L&&(Y=0),Ae[M]=re(w[M],w[C],w[Y]);ge.push(Ae),ae=ae.concat(Ae)}for(let U=0;U<f;U++){let S=U/f,w=p*Math.cos(S*Math.PI/2),M=m*Math.sin(S*Math.PI/2)+x;for(let L=0,C=$.length;L<C;L++){let Y=H($[L],ne[L],M);ie(Y.x,Y.y,-w)}for(let L=0,C=B.length;L<C;L++){let Y=B[L];Ae=ge[L];for(let I=0,Q=Y.length;I<Q;I++){let Z=H(Y[I],Ae[I],M);ie(Z.x,Z.y,-w)}}}let X=m+x;for(let U=0;U<W;U++){let S=d?H(O[U],ae[U],X):O[U];D?(_.copy(y.normals[0]).multiplyScalar(S.x),E.copy(y.binormals[0]).multiplyScalar(S.y),k.copy(b[0]).add(_).add(E),ie(k.x,k.y,k.z)):ie(S.x,S.y,0)}for(let U=1;U<=h;U++)for(let S=0;S<W;S++){let w=d?H(O[S],ae[S],X):O[S];D?(_.copy(y.normals[U]).multiplyScalar(w.x),E.copy(y.binormals[U]).multiplyScalar(w.y),k.copy(b[U]).add(_).add(E),ie(k.x,k.y,k.z)):ie(w.x,w.y,u/h*U)}for(let U=f-1;U>=0;U--){let S=U/f,w=p*Math.cos(S*Math.PI/2),M=m*Math.sin(S*Math.PI/2)+x;for(let L=0,C=$.length;L<C;L++){let Y=H($[L],ne[L],M);ie(Y.x,Y.y,u+w)}for(let L=0,C=B.length;L<C;L++){let Y=B[L];Ae=ge[L];for(let I=0,Q=Y.length;I<Q;I++){let Z=H(Y[I],Ae[I],M);D?ie(Z.x,Z.y+b[h-1].y,b[h-1].x+w):ie(Z.x,Z.y,u+w)}}}function xe(U,S){let w=U.length;for(;--w>=0;){let M=w,L=w-1;L<0&&(L=U.length-1);for(let C=0,Y=h+2*f;C<Y;C++){let I=W*C,Q=W*(C+1);A(S+M+I,S+L+I,S+L+Q,S+M+Q)}}}function ie(U,S,w){l.push(U),l.push(S),l.push(w)}function de(U,S,w){T(U),T(S),T(w);let M=n.length/3,L=g.generateTopUV(i,n,M-3,M-2,M-1);N(L[0]),N(L[1]),N(L[2])}function A(U,S,w,M){T(U),T(S),T(M),T(S),T(w),T(M);let L=n.length/3,C=g.generateSideWallUV(i,n,L-6,L-3,L-2,L-1);N(C[0]),N(C[1]),N(C[3]),N(C[1]),N(C[2]),N(C[3])}function T(U){n.push(l[3*U+0]),n.push(l[3*U+1]),n.push(l[3*U+2])}function N(U){r.push(U.x),r.push(U.y)}(function(){let U=n.length/3;if(d){let S=0,w=W*S;for(let M=0;M<j;M++){let L=G[M];de(L[2]+w,L[1]+w,L[0]+w)}S=h+2*f,w=W*S;for(let M=0;M<j;M++){let L=G[M];de(L[0]+w,L[1]+w,L[2]+w)}}else{for(let S=0;S<j;S++){let w=G[S];de(w[2],w[1],w[0])}for(let S=0;S<j;S++){let w=G[S];de(w[0]+W*h,w[1]+W*h,w[2]+W*h)}}i.addGroup(U,n.length/3-U,0)})(),(function(){let U=n.length/3,S=0;xe($,S),S+=$.length;for(let w=0,M=B.length;w<M;w++){let L=B[w];xe(L,S),S+=L.length}i.addGroup(U,n.length/3-U,1)})()}this.setAttribute("position",new Le(n,3)),this.setAttribute("uv",new Le(r,2)),this.computeVertexNormals()}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}toJSON(){let e=super.toJSON();return(function(t,i,n){if(n.shapes=[],Array.isArray(t))for(let r=0,s=t.length;r<s;r++){let o=t[r];n.shapes.push(o.uuid)}else n.shapes.push(t.uuid);return n.options=Object.assign({},i),i.extrudePath!==void 0&&(n.options.extrudePath=i.extrudePath.toJSON()),n})(this.parameters.shapes,this.parameters.options,e)}static fromJSON(e,t){let i=[];for(let r=0,s=e.shapes.length;r<s;r++){let o=t[e.shapes[r]];i.push(o)}let n=e.options.extrudePath;return n!==void 0&&(e.options.extrudePath=new qo[n.type]().fromJSON(n)),new a(i,e.options)}},Fg={generateTopUV:function(a,e,t,i,n){let r=e[3*t],s=e[3*t+1],o=e[3*i],l=e[3*i+1],c=e[3*n],h=e[3*n+1];return[new fe(r,s),new fe(o,l),new fe(c,h)]},generateSideWallUV:function(a,e,t,i,n,r){let s=e[3*t],o=e[3*t+1],l=e[3*t+2],c=e[3*i],h=e[3*i+1],u=e[3*i+2],d=e[3*n],p=e[3*n+1],m=e[3*n+2],x=e[3*r],f=e[3*r+1],v=e[3*r+2];return Math.abs(o-h)<Math.abs(s-c)?[new fe(s,1-l),new fe(c,1-u),new fe(d,1-m),new fe(x,1-v)]:[new fe(o,1-l),new fe(h,1-u),new fe(p,1-m),new fe(f,1-v)]}},fs=class a extends xa{constructor(e=1,t=0){let i=(1+Math.sqrt(5))/2;super([-1,i,0,1,i,0,-1,-i,0,1,-i,0,0,-1,i,0,1,i,0,-1,-i,0,1,-i,i,0,-1,i,0,1,-i,0,-1,-i,0,1],[0,11,5,0,5,1,0,1,7,0,7,10,0,10,11,1,5,9,5,11,4,11,10,2,10,7,6,7,1,8,3,9,4,3,4,2,3,2,6,3,6,8,3,8,9,4,9,5,2,4,11,6,2,10,8,6,7,9,8,1],e,t),this.type="IcosahedronGeometry",this.parameters={radius:e,detail:t}}static fromJSON(e){return new a(e.radius,e.detail)}},fh=class a extends xa{constructor(e=1,t=0){super([1,0,0,-1,0,0,0,1,0,0,-1,0,0,0,1,0,0,-1],[0,2,4,0,4,3,0,3,5,0,5,2,1,2,5,1,5,3,1,3,4,1,4,2],e,t),this.type="OctahedronGeometry",this.parameters={radius:e,detail:t}}static fromJSON(e){return new a(e.radius,e.detail)}},_a=class a extends rt{constructor(e=.5,t=1,i=32,n=1,r=0,s=2*Math.PI){super(),this.type="RingGeometry",this.parameters={innerRadius:e,outerRadius:t,thetaSegments:i,phiSegments:n,thetaStart:r,thetaLength:s},i=Math.max(3,i);let o=[],l=[],c=[],h=[],u=e,d=(t-e)/(n=Math.max(1,n)),p=new R,m=new fe;for(let x=0;x<=n;x++){for(let f=0;f<=i;f++){let v=r+f/i*s;p.x=u*Math.cos(v),p.y=u*Math.sin(v),l.push(p.x,p.y,p.z),c.push(0,0,1),m.x=(p.x/t+1)/2,m.y=(p.y/t+1)/2,h.push(m.x,m.y)}u+=d}for(let x=0;x<n;x++){let f=x*(i+1);for(let v=0;v<i;v++){let g=v+f,b=g,y=g+i+1,E=g+i+2,_=g+1;o.push(b,y,_),o.push(y,E,_)}}this.setIndex(o),this.setAttribute("position",new Le(l,3)),this.setAttribute("normal",new Le(c,3)),this.setAttribute("uv",new Le(h,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.innerRadius,e.outerRadius,e.thetaSegments,e.phiSegments,e.thetaStart,e.thetaLength)}},mh=class a extends rt{constructor(e=new Rn([new fe(0,.5),new fe(-.5,-.5),new fe(.5,-.5)]),t=12){super(),this.type="ShapeGeometry",this.parameters={shapes:e,curveSegments:t};let i=[],n=[],r=[],s=[],o=0,l=0;if(Array.isArray(e)===!1)c(e);else for(let h=0;h<e.length;h++)c(e[h]),this.addGroup(o,l,h),o+=l,l=0;function c(h){let u=n.length/3,d=h.extractPoints(t),p=d.shape,m=d.holes;Vn.isClockWise(p)===!1&&(p=p.reverse());for(let f=0,v=m.length;f<v;f++){let g=m[f];Vn.isClockWise(g)===!0&&(m[f]=g.reverse())}let x=Vn.triangulateShape(p,m);for(let f=0,v=m.length;f<v;f++){let g=m[f];p=p.concat(g)}for(let f=0,v=p.length;f<v;f++){let g=p[f];n.push(g.x,g.y,0),r.push(0,0,1),s.push(g.x,g.y)}for(let f=0,v=x.length;f<v;f++){let g=x[f],b=g[0]+u,y=g[1]+u,E=g[2]+u;i.push(b,y,E),l+=3}}this.setIndex(i),this.setAttribute("position",new Le(n,3)),this.setAttribute("normal",new Le(r,3)),this.setAttribute("uv",new Le(s,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}toJSON(){let e=super.toJSON();return(function(t,i){if(i.shapes=[],Array.isArray(t))for(let n=0,r=t.length;n<r;n++){let s=t[n];i.shapes.push(s.uuid)}else i.shapes.push(t.uuid);return i})(this.parameters.shapes,e)}static fromJSON(e,t){let i=[];for(let n=0,r=e.shapes.length;n<r;n++){let s=t[e.shapes[n]];i.push(s)}return new a(i,e.curveSegments)}},Pi=class a extends rt{constructor(e=1,t=32,i=16,n=0,r=2*Math.PI,s=0,o=Math.PI){super(),this.type="SphereGeometry",this.parameters={radius:e,widthSegments:t,heightSegments:i,phiStart:n,phiLength:r,thetaStart:s,thetaLength:o},t=Math.max(3,Math.floor(t)),i=Math.max(2,Math.floor(i));let l=Math.min(s+o,Math.PI),c=0,h=[],u=new R,d=new R,p=[],m=[],x=[],f=[];for(let v=0;v<=i;v++){let g=[],b=v/i,y=0;v===0&&s===0?y=.5/t:v===i&&l===Math.PI&&(y=-.5/t);for(let E=0;E<=t;E++){let _=E/t;u.x=-e*Math.cos(n+_*r)*Math.sin(s+b*o),u.y=e*Math.cos(s+b*o),u.z=e*Math.sin(n+_*r)*Math.sin(s+b*o),m.push(u.x,u.y,u.z),d.copy(u).normalize(),x.push(d.x,d.y,d.z),f.push(_+y,1-b),g.push(c++)}h.push(g)}for(let v=0;v<i;v++)for(let g=0;g<t;g++){let b=h[v][g+1],y=h[v][g],E=h[v+1][g],_=h[v+1][g+1];(v!==0||s>0)&&p.push(b,y,_),(v!==i-1||l<Math.PI)&&p.push(y,E,_)}this.setIndex(p),this.setAttribute("position",new Le(m,3)),this.setAttribute("normal",new Le(x,3)),this.setAttribute("uv",new Le(f,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.radius,e.widthSegments,e.heightSegments,e.phiStart,e.phiLength,e.thetaStart,e.thetaLength)}},gh=class a extends xa{constructor(e=1,t=0){super([1,1,1,-1,-1,1,-1,1,-1,1,-1,-1],[2,1,0,0,3,2,1,3,0,2,3,1],e,t),this.type="TetrahedronGeometry",this.parameters={radius:e,detail:t}}static fromJSON(e){return new a(e.radius,e.detail)}},Ma=class a extends rt{constructor(e=1,t=.4,i=12,n=48,r=2*Math.PI){super(),this.type="TorusGeometry",this.parameters={radius:e,tube:t,radialSegments:i,tubularSegments:n,arc:r},i=Math.floor(i),n=Math.floor(n);let s=[],o=[],l=[],c=[],h=new R,u=new R,d=new R;for(let p=0;p<=i;p++)for(let m=0;m<=n;m++){let x=m/n*r,f=p/i*Math.PI*2;u.x=(e+t*Math.cos(f))*Math.cos(x),u.y=(e+t*Math.cos(f))*Math.sin(x),u.z=t*Math.sin(f),o.push(u.x,u.y,u.z),h.x=e*Math.cos(x),h.y=e*Math.sin(x),d.subVectors(u,h).normalize(),l.push(d.x,d.y,d.z),c.push(m/n),c.push(p/i)}for(let p=1;p<=i;p++)for(let m=1;m<=n;m++){let x=(n+1)*p+m-1,f=(n+1)*(p-1)+m-1,v=(n+1)*(p-1)+m,g=(n+1)*p+m;s.push(x,f,g),s.push(f,v,g)}this.setIndex(s),this.setAttribute("position",new Le(o,3)),this.setAttribute("normal",new Le(l,3)),this.setAttribute("uv",new Le(c,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.radius,e.tube,e.radialSegments,e.tubularSegments,e.arc)}},vh=class a extends rt{constructor(e=1,t=.4,i=64,n=8,r=2,s=3){super(),this.type="TorusKnotGeometry",this.parameters={radius:e,tube:t,tubularSegments:i,radialSegments:n,p:r,q:s},i=Math.floor(i),n=Math.floor(n);let o=[],l=[],c=[],h=[],u=new R,d=new R,p=new R,m=new R,x=new R,f=new R,v=new R;for(let b=0;b<=i;++b){let y=b/i*r*Math.PI*2;g(y,r,s,e,p),g(y+.01,r,s,e,m),f.subVectors(m,p),v.addVectors(m,p),x.crossVectors(f,v),v.crossVectors(x,f),x.normalize(),v.normalize();for(let E=0;E<=n;++E){let _=E/n*Math.PI*2,k=-t*Math.cos(_),D=t*Math.sin(_);u.x=p.x+(k*v.x+D*x.x),u.y=p.y+(k*v.y+D*x.y),u.z=p.z+(k*v.z+D*x.z),l.push(u.x,u.y,u.z),d.subVectors(u,p).normalize(),c.push(d.x,d.y,d.z),h.push(b/i),h.push(E/n)}}for(let b=1;b<=i;b++)for(let y=1;y<=n;y++){let E=(n+1)*(b-1)+(y-1),_=(n+1)*b+(y-1),k=(n+1)*b+y,D=(n+1)*(b-1)+y;o.push(E,_,D),o.push(_,k,D)}function g(b,y,E,_,k){let D=Math.cos(b),z=Math.sin(b),O=E/y*b,B=Math.cos(O);k.x=_*(2+B)*.5*D,k.y=_*(2+B)*z*.5,k.z=_*Math.sin(O)*.5}this.setIndex(o),this.setAttribute("position",new Le(l,3)),this.setAttribute("normal",new Le(c,3)),this.setAttribute("uv",new Le(h,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.radius,e.tube,e.tubularSegments,e.radialSegments,e.p,e.q)}},ms=class a extends rt{constructor(e=new Vo(new R(-1,-1,0),new R(-1,1,0),new R(1,1,0)),t=64,i=1,n=8,r=!1){super(),this.type="TubeGeometry",this.parameters={path:e,tubularSegments:t,radius:i,radialSegments:n,closed:r};let s=e.computeFrenetFrames(t,r);this.tangents=s.tangents,this.normals=s.normals,this.binormals=s.binormals;let o=new R,l=new R,c=new fe,h=new R,u=[],d=[],p=[],m=[];function x(f){h=e.getPointAt(f/t,h);let v=s.normals[f],g=s.binormals[f];for(let b=0;b<=n;b++){let y=b/n*Math.PI*2,E=Math.sin(y),_=-Math.cos(y);l.x=_*v.x+E*g.x,l.y=_*v.y+E*g.y,l.z=_*v.z+E*g.z,l.normalize(),d.push(l.x,l.y,l.z),o.x=h.x+i*l.x,o.y=h.y+i*l.y,o.z=h.z+i*l.z,u.push(o.x,o.y,o.z)}}(function(){for(let f=0;f<t;f++)x(f);x(r===!1?t:0),(function(){for(let f=0;f<=t;f++)for(let v=0;v<=n;v++)c.x=f/t,c.y=v/n,p.push(c.x,c.y)})(),(function(){for(let f=1;f<=t;f++)for(let v=1;v<=n;v++){let g=(n+1)*(f-1)+(v-1),b=(n+1)*f+(v-1),y=(n+1)*f+v,E=(n+1)*(f-1)+v;m.push(g,b,E),m.push(b,y,E)}})()})(),this.setIndex(m),this.setAttribute("position",new Le(u,3)),this.setAttribute("normal",new Le(d,3)),this.setAttribute("uv",new Le(p,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}toJSON(){let e=super.toJSON();return e.path=this.parameters.path.toJSON(),e}static fromJSON(e){return new a(new qo[e.path.type]().fromJSON(e.path),e.tubularSegments,e.radius,e.radialSegments,e.closed)}},bh=class extends rt{constructor(e=null){if(super(),this.type="WireframeGeometry",this.parameters={geometry:e},e!==null){let t=[],i=new Set,n=new R,r=new R;if(e.index!==null){let s=e.attributes.position,o=e.index,l=e.groups;l.length===0&&(l=[{start:0,count:o.count,materialIndex:0}]);for(let c=0,h=l.length;c<h;++c){let u=l[c],d=u.start;for(let p=d,m=d+u.count;p<m;p+=3)for(let x=0;x<3;x++){let f=o.getX(p+x),v=o.getX(p+(x+1)%3);n.fromBufferAttribute(s,f),r.fromBufferAttribute(s,v),Ad(n,r,i)===!0&&(t.push(n.x,n.y,n.z),t.push(r.x,r.y,r.z))}}}else{let s=e.attributes.position;for(let o=0,l=s.count/3;o<l;o++)for(let c=0;c<3;c++){let h=3*o+c,u=3*o+(c+1)%3;n.fromBufferAttribute(s,h),r.fromBufferAttribute(s,u),Ad(n,r,i)===!0&&(t.push(n.x,n.y,n.z),t.push(r.x,r.y,r.z))}}this.setAttribute("position",new Le(t,3))}}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}};function Ad(a,e,t){let i=`${a.x},${a.y},${a.z}-${e.x},${e.y},${e.z}`,n=`${e.x},${e.y},${e.z}-${a.x},${a.y},${a.z}`;return t.has(i)!==!0&&t.has(n)!==!0&&(t.add(i),t.add(n),!0)}var i1=Object.freeze({__proto__:null,BoxGeometry:ut,CapsuleGeometry:ch,CircleGeometry:on,ConeGeometry:ba,CylinderGeometry:zt,DodecahedronGeometry:hh,EdgesGeometry:uh,ExtrudeGeometry:jn,IcosahedronGeometry:fs,LatheGeometry:va,OctahedronGeometry:fh,PlaneGeometry:Mt,PolyhedronGeometry:xa,RingGeometry:_a,ShapeGeometry:mh,SphereGeometry:Pi,TetrahedronGeometry:gh,TorusGeometry:Ma,TorusKnotGeometry:vh,TubeGeometry:ms,WireframeGeometry:bh});var qe=class extends $i{static get type(){return"MeshStandardMaterial"}constructor(e){super(),this.isMeshStandardMaterial=!0,this.defines={STANDARD:""},this.color=new ue(16777215),this.roughness=1,this.metalness=0,this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.emissive=new ue(0),this.emissiveIntensity=1,this.emissiveMap=null,this.bumpMap=null,this.bumpScale=1,this.normalMap=null,this.normalMapType=0,this.normalScale=new fe(1,1),this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.roughnessMap=null,this.metalnessMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new ki,this.envMapIntensity=1,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.flatShading=!1,this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.defines={STANDARD:""},this.color.copy(e.color),this.roughness=e.roughness,this.metalness=e.metalness,this.map=e.map,this.lightMap=e.lightMap,this.lightMapIntensity=e.lightMapIntensity,this.aoMap=e.aoMap,this.aoMapIntensity=e.aoMapIntensity,this.emissive.copy(e.emissive),this.emissiveMap=e.emissiveMap,this.emissiveIntensity=e.emissiveIntensity,this.bumpMap=e.bumpMap,this.bumpScale=e.bumpScale,this.normalMap=e.normalMap,this.normalMapType=e.normalMapType,this.normalScale.copy(e.normalScale),this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this.roughnessMap=e.roughnessMap,this.metalnessMap=e.metalnessMap,this.alphaMap=e.alphaMap,this.envMap=e.envMap,this.envMapRotation.copy(e.envMapRotation),this.envMapIntensity=e.envMapIntensity,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.wireframeLinecap=e.wireframeLinecap,this.wireframeLinejoin=e.wireframeLinejoin,this.flatShading=e.flatShading,this.fog=e.fog,this}},fr=class extends qe{static get type(){return"MeshPhysicalMaterial"}constructor(e){super(),this.isMeshPhysicalMaterial=!0,this.defines={STANDARD:"",PHYSICAL:""},this.anisotropyRotation=0,this.anisotropyMap=null,this.clearcoatMap=null,this.clearcoatRoughness=0,this.clearcoatRoughnessMap=null,this.clearcoatNormalScale=new fe(1,1),this.clearcoatNormalMap=null,this.ior=1.5,Object.defineProperty(this,"reflectivity",{get:function(){return Jt(2.5*(this.ior-1)/(this.ior+1),0,1)},set:function(t){this.ior=(1+.4*t)/(1-.4*t)}}),this.iridescenceMap=null,this.iridescenceIOR=1.3,this.iridescenceThicknessRange=[100,400],this.iridescenceThicknessMap=null,this.sheenColor=new ue(0),this.sheenColorMap=null,this.sheenRoughness=1,this.sheenRoughnessMap=null,this.transmissionMap=null,this.thickness=0,this.thicknessMap=null,this.attenuationDistance=1/0,this.attenuationColor=new ue(1,1,1),this.specularIntensity=1,this.specularIntensityMap=null,this.specularColor=new ue(1,1,1),this.specularColorMap=null,this._anisotropy=0,this._clearcoat=0,this._dispersion=0,this._iridescence=0,this._sheen=0,this._transmission=0,this.setValues(e)}get anisotropy(){return this._anisotropy}set anisotropy(e){this._anisotropy>0!=e>0&&this.version++,this._anisotropy=e}get clearcoat(){return this._clearcoat}set clearcoat(e){this._clearcoat>0!=e>0&&this.version++,this._clearcoat=e}get iridescence(){return this._iridescence}set iridescence(e){this._iridescence>0!=e>0&&this.version++,this._iridescence=e}get dispersion(){return this._dispersion}set dispersion(e){this._dispersion>0!=e>0&&this.version++,this._dispersion=e}get sheen(){return this._sheen}set sheen(e){this._sheen>0!=e>0&&this.version++,this._sheen=e}get transmission(){return this._transmission}set transmission(e){this._transmission>0!=e>0&&this.version++,this._transmission=e}copy(e){return super.copy(e),this.defines={STANDARD:"",PHYSICAL:""},this.anisotropy=e.anisotropy,this.anisotropyRotation=e.anisotropyRotation,this.anisotropyMap=e.anisotropyMap,this.clearcoat=e.clearcoat,this.clearcoatMap=e.clearcoatMap,this.clearcoatRoughness=e.clearcoatRoughness,this.clearcoatRoughnessMap=e.clearcoatRoughnessMap,this.clearcoatNormalMap=e.clearcoatNormalMap,this.clearcoatNormalScale.copy(e.clearcoatNormalScale),this.dispersion=e.dispersion,this.ior=e.ior,this.iridescence=e.iridescence,this.iridescenceMap=e.iridescenceMap,this.iridescenceIOR=e.iridescenceIOR,this.iridescenceThicknessRange=[...e.iridescenceThicknessRange],this.iridescenceThicknessMap=e.iridescenceThicknessMap,this.sheen=e.sheen,this.sheenColor.copy(e.sheenColor),this.sheenColorMap=e.sheenColorMap,this.sheenRoughness=e.sheenRoughness,this.sheenRoughnessMap=e.sheenRoughnessMap,this.transmission=e.transmission,this.transmissionMap=e.transmissionMap,this.thickness=e.thickness,this.thicknessMap=e.thicknessMap,this.attenuationDistance=e.attenuationDistance,this.attenuationColor.copy(e.attenuationColor),this.specularIntensity=e.specularIntensity,this.specularIntensityMap=e.specularIntensityMap,this.specularColor.copy(e.specularColor),this.specularColorMap=e.specularColorMap,this}};var gs=class extends $i{static get type(){return"MeshLambertMaterial"}constructor(e){super(),this.isMeshLambertMaterial=!0,this.color=new ue(16777215),this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.emissive=new ue(0),this.emissiveIntensity=1,this.emissiveMap=null,this.bumpMap=null,this.bumpScale=1,this.normalMap=null,this.normalMapType=0,this.normalScale=new fe(1,1),this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.specularMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new ki,this.combine=0,this.reflectivity=1,this.refractionRatio=.98,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.flatShading=!1,this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.lightMap=e.lightMap,this.lightMapIntensity=e.lightMapIntensity,this.aoMap=e.aoMap,this.aoMapIntensity=e.aoMapIntensity,this.emissive.copy(e.emissive),this.emissiveMap=e.emissiveMap,this.emissiveIntensity=e.emissiveIntensity,this.bumpMap=e.bumpMap,this.bumpScale=e.bumpScale,this.normalMap=e.normalMap,this.normalMapType=e.normalMapType,this.normalScale.copy(e.normalScale),this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this.specularMap=e.specularMap,this.alphaMap=e.alphaMap,this.envMap=e.envMap,this.envMapRotation.copy(e.envMapRotation),this.combine=e.combine,this.reflectivity=e.reflectivity,this.refractionRatio=e.refractionRatio,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.wireframeLinecap=e.wireframeLinecap,this.wireframeLinejoin=e.wireframeLinejoin,this.flatShading=e.flatShading,this.fog=e.fog,this}};var Ho=class extends Uo{static get type(){return"LineDashedMaterial"}constructor(e){super(),this.isLineDashedMaterial=!0,this.scale=1,this.dashSize=3,this.gapSize=1,this.setValues(e)}copy(e){return super.copy(e),this.scale=e.scale,this.dashSize=e.dashSize,this.gapSize=e.gapSize,this}};function go(a,e,t){return!a||!t&&a.constructor===e?a:typeof e.BYTES_PER_ELEMENT=="number"?new e(a):Array.prototype.slice.call(a)}function Og(a){return ArrayBuffer.isView(a)&&!(a instanceof DataView)}var mr=class{constructor(e,t,i,n){this.parameterPositions=e,this._cachedIndex=0,this.resultBuffer=n!==void 0?n:new t.constructor(i),this.sampleValues=t,this.valueSize=i,this.settings=null,this.DefaultSettings_={}}evaluate(e){let t=this.parameterPositions,i=this._cachedIndex,n=t[i],r=t[i-1];t:{e:{let s;i:{n:if(!(e<n)){for(let o=i+2;;){if(n===void 0){if(e<r)break n;return i=t.length,this._cachedIndex=i,this.copySampleValue_(i-1)}if(i===o)break;if(r=n,n=t[++i],e<n)break e}s=t.length;break i}if(e>=r)break t;{let o=t[1];e<o&&(i=2,r=o);for(let l=i-2;;){if(r===void 0)return this._cachedIndex=0,this.copySampleValue_(0);if(i===l)break;if(n=r,r=t[--i-1],e>=r)break e}s=i,i=0}}for(;i<s;){let o=i+s>>>1;e<t[o]?s=o:i=o+1}if(n=t[i],r=t[i-1],r===void 0)return this._cachedIndex=0,this.copySampleValue_(0);if(n===void 0)return i=t.length,this._cachedIndex=i,this.copySampleValue_(i-1)}this._cachedIndex=i,this.intervalChanged_(i,r,n)}return this.interpolate_(i,r,e,n)}getSettings_(){return this.settings||this.DefaultSettings_}copySampleValue_(e){let t=this.resultBuffer,i=this.sampleValues,n=this.valueSize,r=e*n;for(let s=0;s!==n;++s)t[s]=i[r+s];return t}interpolate_(){throw new Error("call to abstract method")}intervalChanged_(){}},xh=class extends mr{constructor(e,t,i,n){super(e,t,i,n),this._weightPrev=-0,this._offsetPrev=-0,this._weightNext=-0,this._offsetNext=-0,this.DefaultSettings_={endingStart:vu,endingEnd:vu}}intervalChanged_(e,t,i){let n=this.parameterPositions,r=e-2,s=e+1,o=n[r],l=n[s];if(o===void 0)switch(this.getSettings_().endingStart){case bu:r=e,o=2*t-i;break;case xu:r=n.length-2,o=t+n[r]-n[r+1];break;default:r=e,o=i}if(l===void 0)switch(this.getSettings_().endingEnd){case bu:s=e,l=2*i-t;break;case xu:s=1,l=i+n[1]-n[0];break;default:s=e-1,l=t}let c=.5*(i-t),h=this.valueSize;this._weightPrev=c/(t-o),this._weightNext=c/(l-i),this._offsetPrev=r*h,this._offsetNext=s*h}interpolate_(e,t,i,n){let r=this.resultBuffer,s=this.sampleValues,o=this.valueSize,l=e*o,c=l-o,h=this._offsetPrev,u=this._offsetNext,d=this._weightPrev,p=this._weightNext,m=(i-t)/(n-t),x=m*m,f=x*m,v=-d*f+2*d*x-d*m,g=(1+d)*f+(-1.5-2*d)*x+(-.5+d)*m+1,b=(-1-p)*f+(1.5+p)*x+.5*m,y=p*f-p*x;for(let E=0;E!==o;++E)r[E]=v*s[h+E]+g*s[c+E]+b*s[l+E]+y*s[u+E];return r}},yh=class extends mr{constructor(e,t,i,n){super(e,t,i,n)}interpolate_(e,t,i,n){let r=this.resultBuffer,s=this.sampleValues,o=this.valueSize,l=e*o,c=l-o,h=(i-t)/(n-t),u=1-h;for(let d=0;d!==o;++d)r[d]=s[c+d]*u+s[l+d]*h;return r}},_h=class extends mr{constructor(e,t,i,n){super(e,t,i,n)}interpolate_(e){return this.copySampleValue_(e-1)}},Xi=class{constructor(e,t,i,n){if(e===void 0)throw new Error("THREE.KeyframeTrack: track name is undefined");if(t===void 0||t.length===0)throw new Error("THREE.KeyframeTrack: no keyframes in track named "+e);this.name=e,this.times=go(t,this.TimeBufferType),this.values=go(i,this.ValueBufferType),this.setInterpolation(n||this.DefaultInterpolation)}static toJSON(e){let t=e.constructor,i;if(t.toJSON!==this.toJSON)i=t.toJSON(e);else{i={name:e.name,times:go(e.times,Array),values:go(e.values,Array)};let n=e.getInterpolation();n!==e.DefaultInterpolation&&(i.interpolation=n)}return i.type=e.ValueTypeName,i}InterpolantFactoryMethodDiscrete(e){return new _h(this.times,this.values,this.getValueSize(),e)}InterpolantFactoryMethodLinear(e){return new yh(this.times,this.values,this.getValueSize(),e)}InterpolantFactoryMethodSmooth(e){return new xh(this.times,this.values,this.getValueSize(),e)}setInterpolation(e){let t;switch(e){case Mo:t=this.InterpolantFactoryMethodDiscrete;break;case Fc:t=this.InterpolantFactoryMethodLinear;break;case wl:t=this.InterpolantFactoryMethodSmooth}if(t===void 0){let i="unsupported interpolation for "+this.ValueTypeName+" keyframe track named "+this.name;if(this.createInterpolant===void 0){if(e===this.DefaultInterpolation)throw new Error(i);this.setInterpolation(this.DefaultInterpolation)}return console.warn("THREE.KeyframeTrack:",i),this}return this.createInterpolant=t,this}getInterpolation(){switch(this.createInterpolant){case this.InterpolantFactoryMethodDiscrete:return Mo;case this.InterpolantFactoryMethodLinear:return Fc;case this.InterpolantFactoryMethodSmooth:return wl}}getValueSize(){return this.values.length/this.times.length}shift(e){if(e!==0){let t=this.times;for(let i=0,n=t.length;i!==n;++i)t[i]+=e}return this}scale(e){if(e!==1){let t=this.times;for(let i=0,n=t.length;i!==n;++i)t[i]*=e}return this}trim(e,t){let i=this.times,n=i.length,r=0,s=n-1;for(;r!==n&&i[r]<e;)++r;for(;s!==-1&&i[s]>t;)--s;if(++s,r!==0||s!==n){r>=s&&(s=Math.max(s,1),r=s-1);let o=this.getValueSize();this.times=i.slice(r,s),this.values=this.values.slice(r*o,s*o)}return this}validate(){let e=!0,t=this.getValueSize();t-Math.floor(t)!=0&&(console.error("THREE.KeyframeTrack: Invalid value size in track.",this),e=!1);let i=this.times,n=this.values,r=i.length;r===0&&(console.error("THREE.KeyframeTrack: Track is empty.",this),e=!1);let s=null;for(let o=0;o!==r;o++){let l=i[o];if(typeof l=="number"&&isNaN(l)){console.error("THREE.KeyframeTrack: Time is not a valid number.",this,o,l),e=!1;break}if(s!==null&&s>l){console.error("THREE.KeyframeTrack: Out of order keys.",this,o,l,s),e=!1;break}s=l}if(n!==void 0&&Og(n))for(let o=0,l=n.length;o!==l;++o){let c=n[o];if(isNaN(c)){console.error("THREE.KeyframeTrack: Value is not a valid number.",this,o,c),e=!1;break}}return e}optimize(){let e=this.times.slice(),t=this.values.slice(),i=this.getValueSize(),n=this.getInterpolation()===wl,r=e.length-1,s=1;for(let o=1;o<r;++o){let l=!1,c=e[o];if(c!==e[o+1]&&(o!==1||c!==e[0]))if(n)l=!0;else{let h=o*i,u=h-i,d=h+i;for(let p=0;p!==i;++p){let m=t[h+p];if(m!==t[u+p]||m!==t[d+p]){l=!0;break}}}if(l){if(o!==s){e[s]=e[o];let h=o*i,u=s*i;for(let d=0;d!==i;++d)t[u+d]=t[h+d]}++s}}if(r>0){e[s]=e[r];for(let o=r*i,l=s*i,c=0;c!==i;++c)t[l+c]=t[o+c];++s}return s!==e.length?(this.times=e.slice(0,s),this.values=t.slice(0,s*i)):(this.times=e,this.values=t),this}clone(){let e=this.times.slice(),t=this.values.slice(),i=new this.constructor(this.name,e,t);return i.createInterpolant=this.createInterpolant,i}};Xi.prototype.TimeBufferType=Float32Array,Xi.prototype.ValueBufferType=Float32Array,Xi.prototype.DefaultInterpolation=Fc;var ca=class extends Xi{constructor(e,t,i){super(e,t,i)}};ca.prototype.ValueTypeName="bool",ca.prototype.ValueBufferType=Array,ca.prototype.DefaultInterpolation=Mo,ca.prototype.InterpolantFactoryMethodLinear=void 0,ca.prototype.InterpolantFactoryMethodSmooth=void 0;var Mh=class extends Xi{};Mh.prototype.ValueTypeName="color";var Sh=class extends Xi{};Sh.prototype.ValueTypeName="number";var Th=class extends mr{constructor(e,t,i,n){super(e,t,i,n)}interpolate_(e,t,i,n){let r=this.resultBuffer,s=this.sampleValues,o=this.valueSize,l=(i-t)/(n-t),c=e*o;for(let h=c+o;c!==h;c+=4)Ri.slerpFlat(r,0,s,c-o,s,c,l);return r}},Wo=class extends Xi{InterpolantFactoryMethodLinear(e){return new Th(this.times,this.values,this.getValueSize(),e)}};Wo.prototype.ValueTypeName="quaternion",Wo.prototype.InterpolantFactoryMethodSmooth=void 0;var ha=class extends Xi{constructor(e,t,i){super(e,t,i)}};ha.prototype.ValueTypeName="string",ha.prototype.ValueBufferType=Array,ha.prototype.DefaultInterpolation=Mo,ha.prototype.InterpolantFactoryMethodLinear=void 0,ha.prototype.InterpolantFactoryMethodSmooth=void 0;var wh=class extends Xi{};wh.prototype.ValueTypeName="vector";var Rd={enabled:!1,files:{},add:function(a,e){this.enabled!==!1&&(this.files[a]=e)},get:function(a){if(this.enabled!==!1)return this.files[a]},remove:function(a){delete this.files[a]},clear:function(){this.files={}}},Eh=class{constructor(e,t,i){let n=this,r,s=!1,o=0,l=0,c=[];this.onStart=void 0,this.onLoad=e,this.onProgress=t,this.onError=i,this.itemStart=function(h){l++,s===!1&&n.onStart!==void 0&&n.onStart(h,o,l),s=!0},this.itemEnd=function(h){o++,n.onProgress!==void 0&&n.onProgress(h,o,l),o===l&&(s=!1,n.onLoad!==void 0&&n.onLoad())},this.itemError=function(h){n.onError!==void 0&&n.onError(h)},this.resolveURL=function(h){return r?r(h):h},this.setURLModifier=function(h){return r=h,this},this.addHandler=function(h,u){return c.push(h,u),this},this.removeHandler=function(h){let u=c.indexOf(h);return u!==-1&&c.splice(u,2),this},this.getHandler=function(h){for(let u=0,d=c.length;u<d;u+=2){let p=c[u],m=c[u+1];if(p.global&&(p.lastIndex=0),p.test(h))return m}return null}}},Bg=new Eh,vs=class{constructor(e){this.manager=e!==void 0?e:Bg,this.crossOrigin="anonymous",this.withCredentials=!1,this.path="",this.resourcePath="",this.requestHeader={}}load(){}loadAsync(e,t){let i=this;return new Promise((function(n,r){i.load(e,n,t,r)}))}parse(){}setCrossOrigin(e){return this.crossOrigin=e,this}setWithCredentials(e){return this.withCredentials=e,this}setPath(e){return this.path=e,this}setResourcePath(e){return this.resourcePath=e,this}setRequestHeader(e){return this.requestHeader=e,this}};vs.DEFAULT_MATERIAL_NAME="__DEFAULT";var Ah=class extends vs{constructor(e){super(e)}load(e,t,i,n){this.path!==void 0&&(e=this.path+e),e=this.manager.resolveURL(e);let r=this,s=Rd.get(e);if(s!==void 0)return r.manager.itemStart(e),setTimeout((function(){t&&t(s),r.manager.itemEnd(e)}),0),s;let o=ns("img");function l(){h(),Rd.add(e,this),t&&t(this),r.manager.itemEnd(e)}function c(u){h(),n&&n(u),r.manager.itemError(e),r.manager.itemEnd(e)}function h(){o.removeEventListener("load",l,!1),o.removeEventListener("error",c,!1)}return o.addEventListener("load",l,!1),o.addEventListener("error",c,!1),e.slice(0,5)!=="data:"&&this.crossOrigin!==void 0&&(o.crossOrigin=this.crossOrigin),r.manager.itemStart(e),o.src=e,o}};var jo=class extends vs{constructor(e){super(e)}load(e,t,i,n){let r=new gi,s=new Ah(this.manager);return s.setCrossOrigin(this.crossOrigin),s.setPath(this.path),s.load(e,(function(o){r.image=o,r.needsUpdate=!0,t!==void 0&&t(r)}),i,n),r}},gr=class extends Xt{constructor(e,t=1){super(),this.isLight=!0,this.type="Light",this.color=new ue(e),this.intensity=t}dispose(){}copy(e,t){return super.copy(e,t),this.color.copy(e.color),this.intensity=e.intensity,this}toJSON(e){let t=super.toJSON(e);return t.object.color=this.color.getHex(),t.object.intensity=this.intensity,this.groundColor!==void 0&&(t.object.groundColor=this.groundColor.getHex()),this.distance!==void 0&&(t.object.distance=this.distance),this.angle!==void 0&&(t.object.angle=this.angle),this.decay!==void 0&&(t.object.decay=this.decay),this.penumbra!==void 0&&(t.object.penumbra=this.penumbra),this.shadow!==void 0&&(t.object.shadow=this.shadow.toJSON()),this.target!==void 0&&(t.object.target=this.target.uuid),t}},Xo=class extends gr{constructor(e,t,i){super(e,i),this.isHemisphereLight=!0,this.type="HemisphereLight",this.position.copy(Xt.DEFAULT_UP),this.updateMatrix(),this.groundColor=new ue(t)}copy(e,t){return super.copy(e,t),this.groundColor.copy(e.groundColor),this}},ac=new et,Cd=new R,kd=new R,bs=class{constructor(e){this.camera=e,this.intensity=1,this.bias=0,this.normalBias=0,this.radius=1,this.blurSamples=8,this.mapSize=new fe(512,512),this.map=null,this.mapPass=null,this.matrix=new et,this.autoUpdate=!0,this.needsUpdate=!1,this._frustum=new hr,this._frameExtents=new fe(1,1),this._viewportCount=1,this._viewports=[new yt(0,0,1,1)]}getViewportCount(){return this._viewportCount}getFrustum(){return this._frustum}updateMatrices(e){let t=this.camera,i=this.matrix;Cd.setFromMatrixPosition(e.matrixWorld),t.position.copy(Cd),kd.setFromMatrixPosition(e.target.matrixWorld),t.lookAt(kd),t.updateMatrixWorld(),ac.multiplyMatrices(t.projectionMatrix,t.matrixWorldInverse),this._frustum.setFromProjectionMatrix(ac),i.set(.5,0,0,.5,0,.5,0,.5,0,0,.5,.5,0,0,0,1),i.multiply(ac)}getViewport(e){return this._viewports[e]}getFrameExtents(){return this._frameExtents}dispose(){this.map&&this.map.dispose(),this.mapPass&&this.mapPass.dispose()}copy(e){return this.camera=e.camera.clone(),this.intensity=e.intensity,this.bias=e.bias,this.radius=e.radius,this.mapSize.copy(e.mapSize),this}clone(){return new this.constructor().copy(this)}toJSON(){let e={};return this.intensity!==1&&(e.intensity=this.intensity),this.bias!==0&&(e.bias=this.bias),this.normalBias!==0&&(e.normalBias=this.normalBias),this.radius!==1&&(e.radius=this.radius),this.mapSize.x===512&&this.mapSize.y===512||(e.mapSize=this.mapSize.toArray()),e.camera=this.camera.toJSON(!1).object,delete e.camera.matrix,e}},Rh=class extends bs{constructor(){super(new si(50,1,.5,500)),this.isSpotLightShadow=!0,this.focus=1}updateMatrices(e){let t=this.camera,i=2*or*e.angle*this.focus,n=this.mapSize.width/this.mapSize.height,r=e.distance||t.far;i===t.fov&&n===t.aspect&&r===t.far||(t.fov=i,t.aspect=n,t.far=r,t.updateProjectionMatrix()),super.updateMatrices(e)}copy(e){return super.copy(e),this.focus=e.focus,this}},xs=class extends gr{constructor(e,t,i=0,n=Math.PI/3,r=0,s=2){super(e,t),this.isSpotLight=!0,this.type="SpotLight",this.position.copy(Xt.DEFAULT_UP),this.updateMatrix(),this.target=new Xt,this.distance=i,this.angle=n,this.penumbra=r,this.decay=s,this.map=null,this.shadow=new Rh}get power(){return this.intensity*Math.PI}set power(e){this.intensity=e/Math.PI}dispose(){this.shadow.dispose()}copy(e,t){return super.copy(e,t),this.distance=e.distance,this.angle=e.angle,this.penumbra=e.penumbra,this.decay=e.decay,this.target=e.target.clone(),this.shadow=e.shadow.clone(),this}},Pd=new et,Yr=new R,rc=new R,Ch=class extends bs{constructor(){super(new si(90,1,.5,500)),this.isPointLightShadow=!0,this._frameExtents=new fe(4,2),this._viewportCount=6,this._viewports=[new yt(2,1,1,1),new yt(0,1,1,1),new yt(3,1,1,1),new yt(1,1,1,1),new yt(3,0,1,1),new yt(1,0,1,1)],this._cubeDirections=[new R(1,0,0),new R(-1,0,0),new R(0,0,1),new R(0,0,-1),new R(0,1,0),new R(0,-1,0)],this._cubeUps=[new R(0,1,0),new R(0,1,0),new R(0,1,0),new R(0,1,0),new R(0,0,1),new R(0,0,-1)]}updateMatrices(e,t=0){let i=this.camera,n=this.matrix,r=e.distance||i.far;r!==i.far&&(i.far=r,i.updateProjectionMatrix()),Yr.setFromMatrixPosition(e.matrixWorld),i.position.copy(Yr),rc.copy(i.position),rc.add(this._cubeDirections[t]),i.up.copy(this._cubeUps[t]),i.lookAt(rc),i.updateMatrixWorld(),n.makeTranslation(-Yr.x,-Yr.y,-Yr.z),Pd.multiplyMatrices(i.projectionMatrix,i.matrixWorldInverse),this._frustum.setFromProjectionMatrix(Pd)}},Yo=class extends gr{constructor(e,t,i=0,n=2){super(e,t),this.isPointLight=!0,this.type="PointLight",this.distance=i,this.decay=n,this.shadow=new Ch}get power(){return 4*this.intensity*Math.PI}set power(e){this.intensity=e/(4*Math.PI)}dispose(){this.shadow.dispose()}copy(e,t){return super.copy(e,t),this.distance=e.distance,this.decay=e.decay,this.shadow=e.shadow.clone(),this}},kh=class extends bs{constructor(){super(new ur(-5,5,5,-5,.5,500)),this.isDirectionalLightShadow=!0}},vr=class extends gr{constructor(e,t){super(e,t),this.isDirectionalLight=!0,this.type="DirectionalLight",this.position.copy(Xt.DEFAULT_UP),this.updateMatrix(),this.target=new Xt,this.shadow=new kh}dispose(){this.shadow.dispose()}copy(e){return super.copy(e),this.target=e.target.clone(),this.shadow=e.shadow.clone(),this}};var n1=new et,a1=new et,r1=new et;var s1=new R,o1=new Ri,l1=new R,c1=new R;var h1=new R,u1=new Ri,d1=new R,p1=new R;var Bh="\\[\\]\\.:\\/",Gg=new RegExp("["+Bh+"]","g"),sc="[^"+Bh+"]",Vg="[^"+Bh.replace("\\.","")+"]",qg=new RegExp("^"+/((?:WC+[\/:])*)/.source.replace("WC",sc)+/(WCOD+)?/.source.replace("WCOD",Vg)+/(?:\.(WC+)(?:\[(.+)\])?)?/.source.replace("WC",sc)+/\.(WC+)(?:\[(.+)\])?/.source.replace("WC",sc)+"$"),Hg=["material","materials","bones","map"],Ut=class a{constructor(e,t,i){this.path=t,this.parsedPath=i||a.parseTrackName(t),this.node=a.findNode(e,this.parsedPath.nodeName),this.rootNode=e,this.getValue=this._getValue_unbound,this.setValue=this._setValue_unbound}static create(e,t,i){return e&&e.isAnimationObjectGroup?new a.Composite(e,t,i):new a(e,t,i)}static sanitizeNodeName(e){return e.replace(/\s/g,"_").replace(Gg,"")}static parseTrackName(e){let t=qg.exec(e);if(t===null)throw new Error("PropertyBinding: Cannot parse trackName: "+e);let i={nodeName:t[2],objectName:t[3],objectIndex:t[4],propertyName:t[5],propertyIndex:t[6]},n=i.nodeName&&i.nodeName.lastIndexOf(".");if(n!==void 0&&n!==-1){let r=i.nodeName.substring(n+1);Hg.indexOf(r)!==-1&&(i.nodeName=i.nodeName.substring(0,n),i.objectName=r)}if(i.propertyName===null||i.propertyName.length===0)throw new Error("PropertyBinding: can not parse propertyName from trackName: "+e);return i}static findNode(e,t){if(t===void 0||t===""||t==="."||t===-1||t===e.name||t===e.uuid)return e;if(e.skeleton){let i=e.skeleton.getBoneByName(t);if(i!==void 0)return i}if(e.children){let i=function(r){for(let s=0;s<r.length;s++){let o=r[s];if(o.name===t||o.uuid===t)return o;let l=i(o.children);if(l)return l}return null},n=i(e.children);if(n)return n}return null}_getValue_unavailable(){}_setValue_unavailable(){}_getValue_direct(e,t){e[t]=this.targetObject[this.propertyName]}_getValue_array(e,t){let i=this.resolvedProperty;for(let n=0,r=i.length;n!==r;++n)e[t++]=i[n]}_getValue_arrayElement(e,t){e[t]=this.resolvedProperty[this.propertyIndex]}_getValue_toArray(e,t){this.resolvedProperty.toArray(e,t)}_setValue_direct(e,t){this.targetObject[this.propertyName]=e[t]}_setValue_direct_setNeedsUpdate(e,t){this.targetObject[this.propertyName]=e[t],this.targetObject.needsUpdate=!0}_setValue_direct_setMatrixWorldNeedsUpdate(e,t){this.targetObject[this.propertyName]=e[t],this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_array(e,t){let i=this.resolvedProperty;for(let n=0,r=i.length;n!==r;++n)i[n]=e[t++]}_setValue_array_setNeedsUpdate(e,t){let i=this.resolvedProperty;for(let n=0,r=i.length;n!==r;++n)i[n]=e[t++];this.targetObject.needsUpdate=!0}_setValue_array_setMatrixWorldNeedsUpdate(e,t){let i=this.resolvedProperty;for(let n=0,r=i.length;n!==r;++n)i[n]=e[t++];this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_arrayElement(e,t){this.resolvedProperty[this.propertyIndex]=e[t]}_setValue_arrayElement_setNeedsUpdate(e,t){this.resolvedProperty[this.propertyIndex]=e[t],this.targetObject.needsUpdate=!0}_setValue_arrayElement_setMatrixWorldNeedsUpdate(e,t){this.resolvedProperty[this.propertyIndex]=e[t],this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_fromArray(e,t){this.resolvedProperty.fromArray(e,t)}_setValue_fromArray_setNeedsUpdate(e,t){this.resolvedProperty.fromArray(e,t),this.targetObject.needsUpdate=!0}_setValue_fromArray_setMatrixWorldNeedsUpdate(e,t){this.resolvedProperty.fromArray(e,t),this.targetObject.matrixWorldNeedsUpdate=!0}_getValue_unbound(e,t){this.bind(),this.getValue(e,t)}_setValue_unbound(e,t){this.bind(),this.setValue(e,t)}bind(){let e=this.node,t=this.parsedPath,i=t.objectName,n=t.propertyName,r=t.propertyIndex;if(e||(e=a.findNode(this.rootNode,t.nodeName),this.node=e),this.getValue=this._getValue_unavailable,this.setValue=this._setValue_unavailable,!e)return void console.warn("THREE.PropertyBinding: No target node found for track: "+this.path+".");if(i){let c=t.objectIndex;switch(i){case"materials":if(!e.material)return void console.error("THREE.PropertyBinding: Can not bind to material as node does not have a material.",this);if(!e.material.materials)return void console.error("THREE.PropertyBinding: Can not bind to material.materials as node.material does not have a materials array.",this);e=e.material.materials;break;case"bones":if(!e.skeleton)return void console.error("THREE.PropertyBinding: Can not bind to bones as node does not have a skeleton.",this);e=e.skeleton.bones;for(let h=0;h<e.length;h++)if(e[h].name===c){c=h;break}break;case"map":if("map"in e){e=e.map;break}if(!e.material)return void console.error("THREE.PropertyBinding: Can not bind to material as node does not have a material.",this);if(!e.material.map)return void console.error("THREE.PropertyBinding: Can not bind to material.map as node.material does not have a map.",this);e=e.material.map;break;default:if(e[i]===void 0)return void console.error("THREE.PropertyBinding: Can not bind to objectName of node undefined.",this);e=e[i]}if(c!==void 0){if(e[c]===void 0)return void console.error("THREE.PropertyBinding: Trying to bind to objectIndex of objectName, but is undefined.",this,e);e=e[c]}}let s=e[n];if(s===void 0){let c=t.nodeName;return void console.error("THREE.PropertyBinding: Trying to update property for track: "+c+"."+n+" but it wasn't found.",e)}let o=this.Versioning.None;this.targetObject=e,e.needsUpdate!==void 0?o=this.Versioning.NeedsUpdate:e.matrixWorldNeedsUpdate!==void 0&&(o=this.Versioning.MatrixWorldNeedsUpdate);let l=this.BindingType.Direct;if(r!==void 0){if(n==="morphTargetInfluences"){if(!e.geometry)return void console.error("THREE.PropertyBinding: Can not bind to morphTargetInfluences because node does not have a geometry.",this);if(!e.geometry.morphAttributes)return void console.error("THREE.PropertyBinding: Can not bind to morphTargetInfluences because node does not have a geometry.morphAttributes.",this);e.morphTargetDictionary[r]!==void 0&&(r=e.morphTargetDictionary[r])}l=this.BindingType.ArrayElement,this.resolvedProperty=s,this.propertyIndex=r}else s.fromArray!==void 0&&s.toArray!==void 0?(l=this.BindingType.HasFromToArray,this.resolvedProperty=s):Array.isArray(s)?(l=this.BindingType.EntireArray,this.resolvedProperty=s):this.propertyName=n;this.getValue=this.GetterByBindingType[l],this.setValue=this.SetterByBindingTypeAndVersioning[l][o]}unbind(){this.node=null,this.getValue=this._getValue_unbound,this.setValue=this._setValue_unbound}};Ut.Composite=class{constructor(a,e,t){let i=t||Ut.parseTrackName(e);this._targetGroup=a,this._bindings=a.subscribe_(e,i)}getValue(a,e){this.bind();let t=this._targetGroup.nCachedObjects_,i=this._bindings[t];i!==void 0&&i.getValue(a,e)}setValue(a,e){let t=this._bindings;for(let i=this._targetGroup.nCachedObjects_,n=t.length;i!==n;++i)t[i].setValue(a,e)}bind(){let a=this._bindings;for(let e=this._targetGroup.nCachedObjects_,t=a.length;e!==t;++e)a[e].bind()}unbind(){let a=this._bindings;for(let e=this._targetGroup.nCachedObjects_,t=a.length;e!==t;++e)a[e].unbind()}},Ut.prototype.BindingType={Direct:0,EntireArray:1,ArrayElement:2,HasFromToArray:3},Ut.prototype.Versioning={None:0,NeedsUpdate:1,MatrixWorldNeedsUpdate:2},Ut.prototype.GetterByBindingType=[Ut.prototype._getValue_direct,Ut.prototype._getValue_array,Ut.prototype._getValue_arrayElement,Ut.prototype._getValue_toArray],Ut.prototype.SetterByBindingTypeAndVersioning=[[Ut.prototype._setValue_direct,Ut.prototype._setValue_direct_setNeedsUpdate,Ut.prototype._setValue_direct_setMatrixWorldNeedsUpdate],[Ut.prototype._setValue_array,Ut.prototype._setValue_array_setNeedsUpdate,Ut.prototype._setValue_array_setMatrixWorldNeedsUpdate],[Ut.prototype._setValue_arrayElement,Ut.prototype._setValue_arrayElement_setNeedsUpdate,Ut.prototype._setValue_arrayElement_setMatrixWorldNeedsUpdate],[Ut.prototype._setValue_fromArray,Ut.prototype._setValue_fromArray_setNeedsUpdate,Ut.prototype._setValue_fromArray_setMatrixWorldNeedsUpdate]];var f1=new Float32Array(1);var m1=new et;var g1=new fe;var v1=new R,b1=new R;var x1=new R;var y1=new R,_1=new et,M1=new et;var S1=new R,T1=new ue,w1=new ue;var E1=new R,A1=new R,R1=new R;var C1=new R,k1=new as;var P1=new Ki;var L1=new R;typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("register",{detail:{revision:"170"}})),typeof window<"u"&&(window.__THREE__?console.warn("WARNING: Multiple instances of Three.js being imported."):window.__THREE__="170");var Wg="varying vec2 u;void main(){u=uv;gl_Position=vec4(position.xy,0.,1.);}",jg=`uniform sampler2D a;uniform float esik;uniform vec2 p;varying vec2 u;
void main(){vec3 c=(texture2D(a,u+p*vec2(-1.,-1.)).rgb+texture2D(a,u+p*vec2(1.,-1.)).rgb+texture2D(a,u+p*vec2(-1.,1.)).rgb+texture2D(a,u+p*vec2(1.,1.)).rgb)*.25;
c=min(c,vec3(24.));float l=dot(c,vec3(.299,.587,.114));gl_FragColor=vec4(c*smoothstep(esik,esik+.12,l),1.);}`,Xg=`uniform sampler2D a;uniform vec2 p;varying vec2 u;
void main(){vec3 c=texture2D(a,u).rgb*4.;c+=texture2D(a,u+p*vec2(-1.,-1.)).rgb+texture2D(a,u+p*vec2(1.,-1.)).rgb+texture2D(a,u+p*vec2(-1.,1.)).rgb+texture2D(a,u+p).rgb;gl_FragColor=vec4(c/8.,1.);}`,Yg=`uniform sampler2D a;uniform vec2 p;varying vec2 u;
void main(){vec3 c=(texture2D(a,u+p*vec2(-2.,0.)).rgb+texture2D(a,u+p*vec2(2.,0.)).rgb+texture2D(a,u+p*vec2(0.,2.)).rgb+texture2D(a,u+p*vec2(0.,-2.)).rgb+(texture2D(a,u+p*vec2(-1.,1.)).rgb+texture2D(a,u+p*vec2(1.,1.)).rgb+texture2D(a,u+p*vec2(1.,-1.)).rgb+texture2D(a,u+p*vec2(-1.,-1.)).rgb)*2.)/12.;gl_FragColor=vec4(c,1.);}`,Kg=`uniform sampler2D a,b;uniform float hiz,poz,t,guc;varying vec2 u;
vec3 rrt(vec3 v){vec3 a=v*(v+.0245786)-.000090537,b=v*(.983729*v+.4329510)+.238081;return a/b;}
vec3 aces(vec3 c){c=mat3(.59719,.07600,.02840,.35458,.90834,.13383,.04823,.01566,.83777)*c;c=rrt(c);return clamp(mat3(1.60475,-.10208,-.00327,-.53108,1.10813,-.07276,-.07367,-.00605,1.07602)*c,0.,1.);}
void main(){vec2 d=u-vec2(.5,.52);float r=smoothstep(.16,.85,length(d*vec2(1.,.8)))*hiz;vec3 c=texture2D(a,u).rgb;
if(r>.004){float j=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584))));for(int i=1;i<6;i++)c+=texture2D(a,u-d*r*.09*(float(i)+j-.5)/5.).rgb;c/=6.;}
#ifdef PAR
c+=texture2D(b,u).rgb*guc;
#endif
c=aces(c*poz);float l=dot(c,vec3(.2126,.7152,.0722));c=mix(vec3(l),c,1.10);c=mix(c,c*c*(3.-2.*c),.16);c*=1.-.30*smoothstep(.45,1.05,length(d)*1.25);
c=mix(c*12.92,1.055*pow(max(c,vec3(.0031308)),vec3(1./2.4))-.055,step(.0031308,c));c+=(fract(sin(dot(gl_FragCoord.xy+t,vec2(12.9898,78.233)))*43758.5453)-.5)*.014;gl_FragColor=vec4(c,1.);}`,tl=class{constructor(e,t,i,n){this.ren=e;let r=e.getContext();this.hafif=!!r.getExtension("EXT_color_buffer_float"),this.kam=new ur(-1,1,1,-1,0,1),this.kare=new ze(new Mt(2,2)),this.kare.frustumCulled=!1,this.sah=new An,this.sah.add(this.kare);let s=(l,c,h={})=>new Zt({vertexShader:Wg,fragmentShader:l,uniforms:c,depthTest:!1,depthWrite:!1,...h}),o=()=>({value:new fe});this.sec=s(jg,{a:{value:null},esik:{value:1},p:o()}),this.in=s(Xg,{a:{value:null},p:o()}),this.cik=s(Yg,{a:{value:null},p:o()},{blending:Id,blendEquation:Sn,blendSrc:Ko,blendDst:Ko}),this.uniforms={a:{value:null},b:{value:null},hiz:{value:0},poz:{value:1},t:{value:0},guc:{value:0}},this.son=s(Kg,this.uniforms),this.par=[],this.ana=this.hedef(t*n,i*n,{samples:n>1.4?2:4,depthBuffer:!0}),this.guc=0,this.esik=1,this.boy(t,i,n)}hedef(e,t,i){let n=new Yi(Math.max(2,e|0),Math.max(2,t|0),{type:Sa,depthBuffer:!1,...i});return this.hafif&&(n.texture.format=Jo,n.texture.internalFormat="R11F_G11F_B10F"),n}boy(e,t,i){this.ana.setSize(e*i|0,t*i|0),this.par.forEach(s=>s.dispose()),this.par=[];let n=e*i/4,r=t*i/4;for(let s=0;s<4&&r>6;s++,n/=2,r/=2)this.par.push(this.hedef(n,r))}gec(e,t,i,n,r){let s=e.uniforms;i&&(s.a.value=i.texture),s.p&&s.p.value.set(n,r),this.kare.material=e,this.ren.setRenderTarget(t),this.ren.render(this.sah,this.kam)}ciz(e,t){var o;let i=this.ren,n=this.par,r=i.autoClear;i.setRenderTarget(this.ana),i.render(e,t),i.autoClear=!1;let s=this.guc>0&&n.length>2;if(s){this.sec.uniforms.esik.value=this.esik,this.gec(this.sec,n[0],this.ana,1/this.ana.width,1/this.ana.height);for(let l=1;l<n.length;l++)this.gec(this.in,n[l],n[l-1],1/n[l-1].width,1/n[l-1].height);for(let l=n.length-1;l>0;l--)this.gec(this.cik,n[l-1],n[l],.5/n[l].width,.5/n[l].height);this.uniforms.b.value=n[0].texture,this.uniforms.guc.value=this.guc}!!((o=this.son.defines)!=null&&o.PAR)!==s&&(this.son.defines=s?{PAR:1}:{},this.son.needsUpdate=!0),this.uniforms.a.value=this.ana.texture,this.gec(this.son,null),i.autoClear=r}birak(){this.ana.dispose(),this.par.forEach(e=>e.dispose()),[this.sec,this.in,this.cik,this.son].forEach(e=>e.dispose()),this.kare.geometry.dispose()}};var ys=(function(){var a="b9H79Tebbbe8Fv9Gbb9Gvuuuuueu9Giuuub9Geueu9Giuuueuixkbeeeddddillviebeoweuecj:Gdkr;Neqo9TW9T9VV95dbH9F9F939H79T9F9J9H229F9Jt9VV7bb8A9TW79O9V9Wt9F9KW9J9V9KW9wWVtW949c919M9MWVbeY9TW79O9V9Wt9F9KW9J9V9KW69U9KW949c919M9MWVbdE9TW79O9V9Wt9F9KW9J9V9KW69U9KW949tWG91W9U9JWbiL9TW79O9V9Wt9F9KW9J9V9KWS9P2tWV9p9JtblK9TW79O9V9Wt9F9KW9J9V9KWS9P2tWV9r919HtbvL9TW79O9V9Wt9F9KW9J9V9KWS9P2tWVT949WboY9TW79O9V9Wt9F9KW9J9V9KWS9P2tWVJ9V29VVbrl79IV9Rbwq;X8:kdbk:kYi5ud9:du8Jjjjjbcjq9Rgv8Kjjjjbc9:hodnalTmbcuhoaiRbbgrc;WeGc:Ge9hmbarcsGgwce0mbc9:hoalcufadcd4cbawEgDadfgrcKcaawEgqaraq0Egk6mbaicefhxcj;abad9Uc;WFbGcjdadca0EhmaialfgPar9Rgoadfhsavaoadz:jjjjbgzceVhHcbhOdndninaeaO9nmeaPax9RaD6mdamaeaO9RaOamfgoae6EgAcsfglc9WGhCaAcethXaxaDfhiaOaeaoaeao6E9RhQalcl4cifcd4hLazcjdfaAfhKcbhYabaOad2fg8AhEaHh3incbh5dnawTmbaxaYcd4fRbbh5kcbh8Eazcjdfhqinaih8Fdndndndna5a8Ecet4ciGgoc9:fPdebdkaPa8F9RaA6mrazcjdfa8EaA2fa8FaAz:jjjjb8Aa8FaAfhixdkazcjdfa8EaA2fcbaAz:kjjjb8Aa8FhixekaPa8F9RaL6mva8FaLfhidnaCTmbaPai9RcK6mbaocdtc:q:G:cjbfcj:G:cjbawEhaczhrcbhlinargoc9Wfghaqfhrdndndndndndnaaa8Fahco4fRbbalcoG4ciGcdtfydbPDbedvivvvlvkar9cb83bwar9cb83bbxlkarcbaiRbdai8Xbb9c:c:qj:bw9:9c:q;c1:I1e:d9c:b:c:e1z9:gg9cjjjjjz:dg8J9qE86bbaqaofgrcGfcbaicdfa8J9c8N1:NfghRbbag9cjjjjjw:dg8J9qE86bbarcVfcbaha8J9c8M1:NfghRbbag9cjjjjjl:dg8J9qE86bbarc7fcbaha8J9c8L1:NfghRbbag9cjjjjjd:dg8J9qE86bbarctfcbaha8J9c8K1:NfghRbbag9cjjjjje:dg8J9qE86bbarc91fcbaha8J9c8J1:NfghRbbag9cjjjj;ab:dg8J9qE86bbarc4fcbaha8J9cg1:NfghRbbag9cjjjja:dg8J9qE86bbarc93fcbaha8J9ch1:NfghRbbag9cjjjjz:dgg9qE86bbarc94fcbahag9ca1:NfghRbbai8Xbe9c:c:qj:bw9:9c:q;c1:I1e:d9c:b:c:e1z9:gg9cjjjjjz:dg8J9qE86bbarc95fcbaha8J9c8N1:NfgiRbbag9cjjjjjw:dg8J9qE86bbarc96fcbaia8J9c8M1:NfgiRbbag9cjjjjjl:dg8J9qE86bbarc97fcbaia8J9c8L1:NfgiRbbag9cjjjjjd:dg8J9qE86bbarc98fcbaia8J9c8K1:NfgiRbbag9cjjjjje:dg8J9qE86bbarc99fcbaia8J9c8J1:NfgiRbbag9cjjjj;ab:dg8J9qE86bbarc9:fcbaia8J9cg1:NfgiRbbag9cjjjja:dg8J9qE86bbarcufcbaia8J9ch1:NfgiRbbag9cjjjjz:dgg9qE86bbaiag9ca1:NfhixikaraiRblaiRbbghco4g8Ka8KciSg8KE86bbaqaofgrcGfaiclfa8Kfg8KRbbahcl4ciGg8La8LciSg8LE86bbarcVfa8Ka8Lfg8KRbbahcd4ciGg8La8LciSg8LE86bbarc7fa8Ka8Lfg8KRbbahciGghahciSghE86bbarctfa8Kahfg8KRbbaiRbeghco4g8La8LciSg8LE86bbarc91fa8Ka8Lfg8KRbbahcl4ciGg8La8LciSg8LE86bbarc4fa8Ka8Lfg8KRbbahcd4ciGg8La8LciSg8LE86bbarc93fa8Ka8Lfg8KRbbahciGghahciSghE86bbarc94fa8Kahfg8KRbbaiRbdghco4g8La8LciSg8LE86bbarc95fa8Ka8Lfg8KRbbahcl4ciGg8La8LciSg8LE86bbarc96fa8Ka8Lfg8KRbbahcd4ciGg8La8LciSg8LE86bbarc97fa8Ka8Lfg8KRbbahciGghahciSghE86bbarc98fa8KahfghRbbaiRbigico4g8Ka8KciSg8KE86bbarc99faha8KfghRbbaicl4ciGg8Ka8KciSg8KE86bbarc9:faha8KfghRbbaicd4ciGg8Ka8KciSg8KE86bbarcufaha8KfgrRbbaiciGgiaiciSgiE86bbaraifhixdkaraiRbwaiRbbghcl4g8Ka8KcsSg8KE86bbaqaofgrcGfaicwfa8Kfg8KRbbahcsGghahcsSghE86bbarcVfa8KahfghRbbaiRbeg8Kcl4g8La8LcsSg8LE86bbarc7faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarctfaha8KfghRbbaiRbdg8Kcl4g8La8LcsSg8LE86bbarc91faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc4faha8KfghRbbaiRbig8Kcl4g8La8LcsSg8LE86bbarc93faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc94faha8KfghRbbaiRblg8Kcl4g8La8LcsSg8LE86bbarc95faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc96faha8KfghRbbaiRbvg8Kcl4g8La8LcsSg8LE86bbarc97faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc98faha8KfghRbbaiRbog8Kcl4g8La8LcsSg8LE86bbarc99faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc9:faha8KfghRbbaiRbrgicl4g8Ka8KcsSg8KE86bbarcufaha8KfgrRbbaicsGgiaicsSgiE86bbaraifhixekarai8Pbw83bwarai8Pbb83bbaiczfhikdnaoaC9pmbalcdfhlaoczfhraPai9RcL0mekkaoaC6moaimexokaCmva8FTmvkaqaAfhqa8Ecefg8Ecl9hmbkdndndndnawTmbasaYcd4fRbbgociGPlbedrbkaATmdazaYfh8Fazcjdfhhcbh8EaEhaina8FRbbhraahocbhlinaoahalfRbbgqce4cbaqceG9R7arfgr86bbaoadfhoaAalcefgl9hmbkaacefhaa8Fcefh8FahaAfhha8Ecefg8Ecl9hmbxikkaATmeazaYfhaazcjdfhhcbhoceh8EaKh8FinaEaofhlaa8Vbbhrcbhoinala8FaofRbbcwtahaofRbbgqVc;:FiGce4cbaqceG9R7arfgr87bbaladfhlaQaocefgofmbka8FaXfh8FcdhoaacdfhaahaXfhha8EceGhlcbh8EalmbxdkkaATmbaocl4h8EazaYfRbbhqcwhoa3hlinalRbbaotaqVhqalcefhlaocwfgoca9hmbkcbhhaEh8FaKhainazcjdfahfRbbhrcwhoaahlinalRbbaotarVhralaAfhlaocwfgoca9hmbkara8E94aq7hqcbhoa8Fhlinalaqao486bbalcefhlaocwfgoca9hmbka8Fadfh8FaacefhaahcefghaA9hmbkkaEclfhEa3clfh3aYclfgYad6mbkaza8AaAcufad2fadz:jjjjb8AaAaOfhOaihxaimbkc9:hoxdkcbc99aPax9RakSEhoxekc9:hokavcjqf8Kjjjjbaok:bsesu8Jjjjjbc;ae9Rgv8Kjjjjbc9:hodnalaeci9UgrcHf6mbcuhoaiRbbgwc;WeGc;Ge9hmbawcsGgwce0mbavc;abfcFecjez:kjjjb8Aav9cu83iUav9cu83i8Wav9cu83iyav9cu83iaav9cu83iKav9cu83izav9cu83iwav9cu83ibaialfc9WfhDaicefgiarfhqdndnaeci9pmbaqhexekcmcsawceSEhkcbhxcbhmaqhecbhlcbhoindndnaiRbbgrc;Ve0mbavc;abfaoarcu7gPcl4fcsGcitfgwydlhsawydbhzdndnarcsGgwak9pmbavalaPfcsGcdtfydbaxawEhraxawTgHfhxxekdnaeaD9nmbc9:hoxokdndnawcsSmbcehHamawcetfcWfhrxekaecefhrae8SbbgwcFeGhPdndnawcu9mmbarhexekaecvfheaPcFbGhPcrhwdninar8SbbgHcFbGawtaPVhPaHcu9kmearcefhrawcrfgwc8J9hmbxdkkarcefhekcehHaPce4cbaPceG9R7amfhrkarhmkavc;abfaocitfgwarBdbawasBdlavalcdtfarBdbavc;abfaocefcsGcitfgwazBdbawarBdlaocdfhoaHalfhldnadcd9hmbabar87elabas87edabaz87ebabcofhbxdkabarBdwabasBdlabazBdbabcxfhbxekdnarcpe0mbavalaDarcsGfRbbgwcl4gP9RcsGcdtfydbaxcefgsaPEhravalaw9RcsGcdtfydbasaPTgzfgsawcsGgPEhwaPThPdndnadcd9hmbabaw87elabar87edabax87ebcohHxekabawBdwabarBdlabaxBdbcxhHkavalcdtfaxBdbavc;abfaocitfgOarBdbaOaxBdlavalcefglcsGcdtfarBdbavc;abfaocefcsGcitfgOawBdbaOarBdlavalazfglcsGcdtfawBdbavc;abfaocdfcsGcitfgraxBdbarawBdlaocifhoabaHfhbalaPfhlasaPfhxxekdnaeaD9nmbc9:hoxlkaxcbaeRbbgwEgHarc;:eSgrfhsawcsGhOdndnawcl4gAmbascefhzxekashzavalaA9RcsGcdtfydbhskdndnaOmbazcefhxxekazhxavalaw9RcsGcdtfydbhzkdndnarTmbaecefhrxekaecdfhrae8SbegPcFeGhwdnaPcu9kmbaecofhHawcFbGhwcrhedninar8SbbgPcFbGaetawVhwaPcu9kmearcefhraecrfgec8J9hmbkaHhrxekarcefhrkawce4cbawceG9R7amfgmhHkdndnaAcsSmbarhwxekarcefhwar8SbbgecFeGhPdnaecu9kmbarcvfhsaPcFbGhPcrhedninaw8SbbgrcFbGaetaPVhParcu9kmeawcefhwaecrfgec8J9hmbkashwxekawcefhwkaPce4cbaPceG9R7amfgmhskdndnaOcsSmbawhexekawcefheaw8SbbgrcFeGhPdnarcu9kmbawcvfhzaPcFbGhPcrhrdninae8SbbgwcFbGartaPVhPawcu9kmeaecefhearcrfgrc8J9hmbkazhexekaecefhekaPce4cbaPceG9R7amfgmhzkdndnadcd9hmbabaz87elabas87edabaH87ebcohrxekabazBdwabasBdlabaHBdbcxhrkavc;abfaocitfgwasBdbawaHBdlavalcdtfaHBdbavc;abfaocefcsGcitfgwazBdbawasBdlavalcefglcsGcdtfasBdbavc;abfaocdfcsGcitfgwaHBdbawazBdlavalaATaAcsSVfglcsGcdtfazBdbalaOTaOcsSVfhlaocifhoabarfhbkaocsGhoalcsGhlaicefgiaq6mbkkcbc99aeaDSEhokavc;aef8Kjjjjbaok:clevu8Jjjjjbcz9Rhvdnalaecvf9pmbc9:skdnaiRbbc;:eGc;qeSmbcuskav9cb83iwaicefhoaialfc98fhrdnaeTmbdnadcdSmbcbhwindnaoar6mbc9:skaocefhlao8SbbgicFeGhddndnaicu9mmbalhoxekaocvfhoadcFbGhdcrhidninal8SbbgDcFbGaitadVhdaDcu9kmealcefhlaicrfgic8J9hmbxdkkalcefhokabawcdtfadc8Etc8F91adcd47avcwfadceGcdtVglydbfgiBdbalaiBdbawcefgwae9hmbxdkkcbhwindnaoar6mbc9:skaocefhlao8SbbgicFeGhddndnaicu9mmbalhoxekaocvfhoadcFbGhdcrhidninal8SbbgDcFbGaitadVhdaDcu9kmealcefhlaicrfgic8J9hmbxdkkalcefhokabawcetfadc8Etc8F91adcd47avcwfadceGcdtVglydbfgi87ebalaiBdbawcefgwae9hmbkkcbc99aoarSEk:Lvoeue99dud99eud99dndnadcl9hmbaeTmeindndnabcdfgd8Sbb:Yab8Sbbgi:Ygl:l:tabcefgv8Sbbgo:Ygr:l:tgwJbb;:9cawawNJbbbbawawJbbbb9GgDEgq:mgkaqaicb9iEalMgwawNakaqaocb9iEarMgqaqNMM:r:vglNJbbbZJbbb:;aDEMgr:lJbbb9p9DTmbar:Ohixekcjjjj94hikadai86bbdndnaqalNJbbbZJbbb:;aqJbbbb9GEMgq:lJbbb9p9DTmbaq:Ohdxekcjjjj94hdkavad86bbdndnawalNJbbbZJbbb:;awJbbbb9GEMgw:lJbbb9p9DTmbaw:Ohdxekcjjjj94hdkabad86bbabclfhbaecufgembxdkkaeTmbindndnabclfgd8Ueb:Yab8Uebgi:Ygl:l:tabcdfgv8Uebgo:Ygr:l:tgwJb;:FSawawNJbbbbawawJbbbb9GgDEgq:mgkaqaicb9iEalMgwawNakaqaocb9iEarMgqaqNMM:r:vglNJbbbZJbbb:;aDEMgr:lJbbb9p9DTmbar:Ohixekcjjjj94hikadai87ebdndnaqalNJbbbZJbbb:;aqJbbbb9GEMgq:lJbbb9p9DTmbaq:Ohdxekcjjjj94hdkavad87ebdndnawalNJbbbZJbbb:;awJbbbb9GEMgw:lJbbb9p9DTmbaw:Ohdxekcjjjj94hdkabad87ebabcwfhbaecufgembkkk:4ioiue99dud99dud99dnaeTmbcbhiabhlindndnal8Uebgv:YgoJ:ji:1Salcof8UebgrciVgw:Y:vgDNJbbbZJbbb:;avcu9kEMgq:lJbbb9p9DTmbaq:Ohkxekcjjjj94hkkalclf8Uebhvalcdf8UebhxalarcefciGcetfak87ebdndnax:YgqaDNJbbbZJbbb:;axcu9kEMgm:lJbbb9p9DTmbam:Ohxxekcjjjj94hxkabaiarciGgkfcd7cetfax87ebdndnav:YgmaDNJbbbZJbbb:;avcu9kEMgP:lJbbb9p9DTmbaP:Ohvxekcjjjj94hvkalarcufciGcetfav87ebdndnawaw2:ZgPaPMaoaoN:taqaqN:tamamN:tgoJbbbbaoJbbbb9GE:raDNJbbbZMgD:lJbbb9p9DTmbaD:Ohrxekcjjjj94hrkalakcetfar87ebalcwfhlaiclfhiaecufgembkkk9mbdnadcd4ae2gdTmbinababydbgecwtcw91:Yaece91cjjj98Gcjjj;8if::NUdbabclfhbadcufgdmbkkk:Tvirud99eudndnadcl9hmbaeTmeindndnabRbbgiabcefgl8Sbbgvabcdfgo8Sbbgrf9R:YJbbuJabcifgwRbbgdce4adVgDcd4aDVgDcl4aDVgD:Z:vgqNJbbbZMgk:lJbbb9p9DTmbak:Ohxxekcjjjj94hxkaoax86bbdndnaraif:YaqNJbbbZMgk:lJbbb9p9DTmbak:Ohoxekcjjjj94hokalao86bbdndnavaifar9R:YaqNJbbbZMgk:lJbbb9p9DTmbak:Ohixekcjjjj94hikabai86bbdndnaDadcetGadceGV:ZaqNJbbbZMgq:lJbbb9p9DTmbaq:Ohdxekcjjjj94hdkawad86bbabclfhbaecufgembxdkkaeTmbindndnab8Vebgiabcdfgl8Uebgvabclfgo8Uebgrf9R:YJbFu9habcofgw8Vebgdce4adVgDcd4aDVgDcl4aDVgDcw4aDVgD:Z:vgqNJbbbZMgk:lJbbb9p9DTmbak:Ohxxekcjjjj94hxkaoax87ebdndnaraif:YaqNJbbbZMgk:lJbbb9p9DTmbak:Ohoxekcjjjj94hokalao87ebdndnavaifar9R:YaqNJbbbZMgk:lJbbb9p9DTmbak:Ohixekcjjjj94hikabai87ebdndnaDadcetGadceGV:ZaqNJbbbZMgq:lJbbb9p9DTmbaq:Ohdxekcjjjj94hdkawad87ebabcwfhbaecufgembkkk9teiucbcbyd:K:G:cjbgeabcifc98GfgbBd:K:G:cjbdndnabZbcztgd9nmbcuhiabad9RcFFifcz4nbcuSmekaehikaik;LeeeudndnaeabVciGTmbabhixekdndnadcz9pmbabhixekabhiinaiaeydbBdbaiclfaeclfydbBdbaicwfaecwfydbBdbaicxfaecxfydbBdbaeczfheaiczfhiadc9Wfgdcs0mbkkadcl6mbinaiaeydbBdbaeclfheaiclfhiadc98fgdci0mbkkdnadTmbinaiaeRbb86bbaicefhiaecefheadcufgdmbkkabk;aeedudndnabciGTmbabhixekaecFeGc:b:c:ew2hldndnadcz9pmbabhixekabhiinaialBdbaicxfalBdbaicwfalBdbaiclfalBdbaiczfhiadc9Wfgdcs0mbkkadcl6mbinaialBdbaiclfhiadc98fgdci0mbkkdnadTmbinaiae86bbaicefhiadcufgdmbkkabkk83dbcj:Gdk8Kbbbbdbbblbbbwbbbbbbbebbbdbbblbbbwbbbbc:K:Gdkl8W:qbb",e="b9H79TebbbeKl9Gbb9Gvuuuuueu9Giuuub9Geueuixkbbebeeddddilve9Weeeviebeoweuecj:Gdkr;Neqo9TW9T9VV95dbH9F9F939H79T9F9J9H229F9Jt9VV7bb8A9TW79O9V9Wt9F9KW9J9V9KW9wWVtW949c919M9MWVbdY9TW79O9V9Wt9F9KW9J9V9KW69U9KW949c919M9MWVblE9TW79O9V9Wt9F9KW9J9V9KW69U9KW949tWG91W9U9JWbvL9TW79O9V9Wt9F9KW9J9V9KWS9P2tWV9p9JtboK9TW79O9V9Wt9F9KW9J9V9KWS9P2tWV9r919HtbrL9TW79O9V9Wt9F9KW9J9V9KWS9P2tWVT949WbwY9TW79O9V9Wt9F9KW9J9V9KWS9P2tWVJ9V29VVbDl79IV9Rbqq:I9Dklbzik94evu8Jjjjjbcz9Rhbcbheincbhdcbhiinabcwfadfaicjuaead4ceGglE86bbaialfhiadcefgdcw9hmbkaeai86b:q:W:cjbaecitab8Piw83i:q:G:cjbaecefgecjd9hmbkk:SBlEud97dur978Jjjjjbcj;kb9Rgv8Kjjjjbc9:hodnalTmbcuhoaiRbbgrc;WeGc:Ge9hmbarcsGgwce0mbc9:hoalcufadcd4cbawEgDadfgrcKcaawEgqaraq0Egk6mbaialfgxar9RhodnadTgmmbavaoad;8qbbkaicefhPcj;abad9Uc;WFbGcjdadca0EhsdndndnadTmbaoadfhzcbhHinaeaH9nmdaxaP9RaD6miabaHad2fgOavcjdfasaeaH9RaHasfae6EgAaAcsfgoc9WGgCSEhXaPaDfhQaocl4cifcd4hLavcj;cbfaCcetfhKavcj;cbfaCci2fhYavcj;cbfaCfh8AcbhEaoc;ab6h3incbh5dnawTmbaPaEcd4fRbbh5kcbh8Eavcj;cbfh8Findndndndna5a8Ecet4ciGgoc9:fPdebdkaxaQ9RaC6mwdnaCTmbavcj;cbfa8EaC2faQaC;8qbbkaQaAfhQxdkaCTmeavcj;cbfa8EaC2fcbaC;8kbxekaxaQ9RaL6moaoclVcbawEhraQaLfhocbhidna3mbaxao9Rc;Gb6mbcbhlina8FalfhidndndndndndnaQalco4fRbbgqciGarfPDbedibledibkaipxbbbbbbbbbbbbbbbbpklbxlkaiaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaoclffa8JRb:q:W:cjbfhoxikaiaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaocwffa8JRb:q:W:cjbfhoxdkaiaopbbbpklbaoczfhoxekaiaopbbdaoRbbggcitpbi:q:G:cjbagRb:q:W:cjbggpsaoRbeg8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpklbagaocdffa8JRb:q:W:cjbfhokdndndndndndnaqcd4ciGarfPDbedibledibkaiczfpxbbbbbbbbbbbbbbbbpklbxlkaiczfaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaoclffa8JRb:q:W:cjbfhoxikaiczfaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaocwffa8JRb:q:W:cjbfhoxdkaiczfaopbbbpklbaoczfhoxekaiczfaopbbdaoRbbggcitpbi:q:G:cjbagRb:q:W:cjbggpsaoRbeg8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpklbagaocdffa8JRb:q:W:cjbfhokdndndndndndnaqcl4ciGarfPDbedibledibkaicafpxbbbbbbbbbbbbbbbbpklbxlkaicafaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaoclffa8JRb:q:W:cjbfhoxikaicafaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaocwffa8JRb:q:W:cjbfhoxdkaicafaopbbbpklbaoczfhoxekaicafaopbbdaoRbbggcitpbi:q:G:cjbagRb:q:W:cjbggpsaoRbeg8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpklbagaocdffa8JRb:q:W:cjbfhokdndndndndndnaqco4arfPDbedibledibkaic8Wfpxbbbbbbbbbbbbbbbbpklbxlkaic8Wfaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Ngicitpbi:q:G:cjbaiRb:q:W:cjbgipsaap5e9cjF;8;4;W;G;ab9:9cU1:Ngqcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbaiaoclffaqRb:q:W:cjbfhoxikaic8Wfaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Ngicitpbi:q:G:cjbaiRb:q:W:cjbgipsaap5e9cjF;8;4;W;G;ab9:9cU1:Ngqcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbaiaocwffaqRb:q:W:cjbfhoxdkaic8Wfaopbbbpklbaoczfhoxekaic8WfaopbbdaoRbbgicitpbi:q:G:cjbaiRb:q:W:cjbgipsaoRbegqcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpklbaiaocdffaqRb:q:W:cjbfhokalc;abfhialcjefaC0meaihlaxao9Rc;Fb0mbkkdnaiaC9pmbaici4hlinaxao9RcK6mwa8FaifhqdndndndndndnaQaico4fRbbalcoG4ciGarfPDbedibledibkaqpxbbbbbbbbbbbbbbbbpkbbxlkaqaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spkbbagaoclffa8JRb:q:W:cjbfhoxikaqaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spkbbagaocwffa8JRb:q:W:cjbfhoxdkaqaopbbbpkbbaoczfhoxekaqaopbbdaoRbbggcitpbi:q:G:cjbagRb:q:W:cjbggpsaoRbeg8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpkbbagaocdffa8JRb:q:W:cjbfhokalcdfhlaiczfgiaC6mbkkaohQaoTmoka8FaCfh8Fa8Ecefg8Ecl9hmbkdndndndnawTmbazaEcd4fRbbglciGPlbedwbkaCTmdaXaEfhlavaEfpbdbh8Kcbhoinalavcj;cbfaofpblbg8La8Aaofpblbg8MpmbzeHdOiAlCvXoQrLg8NaKaofpblbgyaYaofpblbg8PpmbzeHdOiAlCvXoQrLgIpmbezHdiOAlvCXorQLgacep9Taapxeeeeeeeeeeeeeeeeghp9op9Hp9rgaa8Kp9Ug8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp9Ug8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp9Ug8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp9Ug8Kp9Abbbaladfgla8Ka8NaIpmwDKYqk8AExm35Ps8E8Fgacep9Taaahp9op9Hp9rgap9Ug8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp9Ug8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp9Ug8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp9Ug8Kp9Abbbaladfgla8Ka8La8MpmwKDYq8AkEx3m5P8Es8Fg8Laya8PpmwKDYq8AkEx3m5P8Es8Fg8MpmbezHdiOAlvCXorQLgacep9Taaahp9op9Hp9rgap9Ug8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp9Ug8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp9Ug8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp9Ug8Kp9Abbbaladfgla8Ka8La8MpmwDKYqk8AExm35Ps8E8Fgacep9Taaahp9op9Hp9rgap9Ughp9Abbbaladfglahaaaapmlvorlvorlvorlvorp9Ughp9AbbbaladfglahaaaapmwDqkwDqkwDqkwDqkp9Ughp9AbbbaladfglahaaaapmxmPsxmPsxmPsxmPsp9Ug8Kp9AbbbaladfhlaoczfgoaC6mbxikkaCTmeaXaEfhlavaEfpbdbh8Kcbhoinalavcj;cbfaofpblbg8La8Aaofpblbg8MpmbzeHdOiAlCvXoQrLg8NaKaofpblbgyaYaofpblbg8PpmbzeHdOiAlCvXoQrLgIpmbezHdiOAlvCXorQLgacep:neaapxebebebebebebebebghp9op:bep9rgaa8Kp:oeg8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp:oeg8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp:oeg8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp:oeg8Kp9Abbbaladfgla8Ka8NaIpmwDKYqk8AExm35Ps8E8Fgacep:neaaahp9op:bep9rgap:oeg8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp:oeg8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp:oeg8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp:oeg8Kp9Abbbaladfgla8Ka8La8MpmwKDYq8AkEx3m5P8Es8Fg8Laya8PpmwKDYq8AkEx3m5P8Es8Fg8MpmbezHdiOAlvCXorQLgacep:neaaahp9op:bep9rgap:oeg8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp:oeg8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp:oeg8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp:oeg8Kp9Abbbaladfgla8Ka8La8MpmwDKYqk8AExm35Ps8E8Fgacep:neaaahp9op:bep9rgap:oeghp9Abbbaladfglahaaaapmlvorlvorlvorlvorp:oeghp9AbbbaladfglahaaaapmwDqkwDqkwDqkwDqkp:oeghp9AbbbaladfglahaaaapmxmPsxmPsxmPsxmPsp:oeg8Kp9AbbbaladfhlaoczfgoaC6mbxdkkaCTmbaXaEfhrcbhocbalcl4gl9Rc8FGhiavaEfpbdbhhinaravcj;cbfaofpblbg8Ka8Aaofpblbg8LpmbzeHdOiAlCvXoQrLg8MaKaofpblbg8NaYaofpblbgypmbzeHdOiAlCvXoQrLg8PpmbezHdiOAlvCXorQLgaaip:Reaaalp:Tep9qgaahp9rghp9Abbbaradfgrahaaaapmlvorlvorlvorlvorp9rghp9AbbbaradfgrahaaaapmwDqkwDqkwDqkwDqkp9rghp9AbbbaradfgrahaaaapmxmPsxmPsxmPsxmPsp9rghp9Abbbaradfgraha8Ma8PpmwDKYqk8AExm35Ps8E8Fgaaip:Reaaalp:Tep9qgap9rghp9Abbbaradfgrahaaaapmlvorlvorlvorlvorp9rghp9AbbbaradfgrahaaaapmwDqkwDqkwDqkwDqkp9rghp9AbbbaradfgrahaaaapmxmPsxmPsxmPsxmPsp9rghp9Abbbaradfgraha8Ka8LpmwKDYq8AkEx3m5P8Es8Fg8Ka8NaypmwKDYq8AkEx3m5P8Es8Fg8LpmbezHdiOAlvCXorQLgaaip:Reaaalp:Tep9qgap9rghp9Abbbaradfgrahaaaapmlvorlvorlvorlvorp9rghp9AbbbaradfgrahaaaapmwDqkwDqkwDqkwDqkp9rghp9AbbbaradfgrahaaaapmxmPsxmPsxmPsxmPsp9rghp9Abbbaradfgraha8Ka8LpmwDKYqk8AExm35Ps8E8Fgaaip:Reaaalp:Tep9qgap9rghp9Abbbaradfgrahaaaapmlvorlvorlvorlvorp9rghp9AbbbaradfgrahaaaapmwDqkwDqkwDqkwDqkp9rghp9AbbbaradfgrahaaaapmxmPsxmPsxmPsxmPsp9rghp9AbbbaradfhraoczfgoaC6mbkkaEclfgEad6mbkdnaXavcjdf9hmbaAad2goTmbaOavcjdfao;8qbbkdnammbavaXaAcufad2fad;8qbbkaAaHfhHc9:hoaQhPaQmbxlkkaeTmbaDalfhrcbhocuhlinaralaD9RglfaD6mdasaeao9Raoasfae6Eaofgoae6mbkaial9RhPkcbc99axaP9RakSEhoxekc9:hokavcj;kbf8Kjjjjbaokwbz:bjjjbkpPesu8Jjjjjbc;ae9Rgv8Kjjjjbc9:hodnalaeci9UgrcHf6mbcuhoaiRbbgwc;WeGc;Ge9hmbawcsGgwce0mbavc;abfcFecje;8kbav9cu83iUav9cu83i8Wav9cu83iyav9cu83iaav9cu83iKav9cu83izav9cu83iwav9cu83ibaialfc9WfhDaicefgiarfhqdndnaeci9pmbaqhexekcmcsawceSEhkcbhxcbhmaqhecbhlcbhoindndnaiRbbgrc;Ve0mbavc;abfaoarcu7gPcl4fcsGcitfgwydlhsawydbhzdndnarcsGgwak9pmbavalaPfcsGcdtfydbaxawEhraxawTgHfhxxekdnaeaD9nmbc9:hoxokdndnawcsSmbcehHamawcetfcWfhrxekaecefhrae8SbbgwcFeGhPdndnawcu9mmbarhexekaecvfheaPcFbGhPcrhwdninar8SbbgHcFbGawtaPVhPaHcu9kmearcefhrawcrfgwc8J9hmbxdkkarcefhekcehHaPce4cbaPceG9R7amfhrkarhmkavc;abfaocitfgwarBdbawasBdlavalcdtfarBdbavc;abfaocefcsGcitfgwazBdbawarBdlaocdfhoaHalfhldnadcd9hmbabar87elabas87edabaz87ebabcofhbxdkabarBdwabasBdlabazBdbabcxfhbxekdnarcpe0mbavalaDarcsGfRbbgwcl4gP9RcsGcdtfydbaxcefgsaPEhravalaw9RcsGcdtfydbasaPTgzfgsawcsGgPEhwaPThPdndnadcd9hmbabaw87elabar87edabax87ebcohHxekabawBdwabarBdlabaxBdbcxhHkavalcdtfaxBdbavc;abfaocitfgOarBdbaOaxBdlavalcefglcsGcdtfarBdbavc;abfaocefcsGcitfgOawBdbaOarBdlavalazfglcsGcdtfawBdbavc;abfaocdfcsGcitfgraxBdbarawBdlaocifhoabaHfhbalaPfhlasaPfhxxekdnaeaD9nmbc9:hoxlkaxcbaeRbbgwEgHarc;:eSgrfhsawcsGhOdndnawcl4gAmbascefhzxekashzavalaA9RcsGcdtfydbhskdndnaOmbazcefhxxekazhxavalaw9RcsGcdtfydbhzkdndnarTmbaecefhrxekaecdfhrae8SbegPcFeGhwdnaPcu9kmbaecofhHawcFbGhwcrhedninar8SbbgPcFbGaetawVhwaPcu9kmearcefhraecrfgec8J9hmbkaHhrxekarcefhrkawce4cbawceG9R7amfgmhHkdndnaAcsSmbarhwxekarcefhwar8SbbgecFeGhPdnaecu9kmbarcvfhsaPcFbGhPcrhedninaw8SbbgrcFbGaetaPVhParcu9kmeawcefhwaecrfgec8J9hmbkashwxekawcefhwkaPce4cbaPceG9R7amfgmhskdndnaOcsSmbawhexekawcefheaw8SbbgrcFeGhPdnarcu9kmbawcvfhzaPcFbGhPcrhrdninae8SbbgwcFbGartaPVhPawcu9kmeaecefhearcrfgrc8J9hmbkazhexekaecefhekaPce4cbaPceG9R7amfgmhzkdndnadcd9hmbabaz87elabas87edabaH87ebcohrxekabazBdwabasBdlabaHBdbcxhrkavc;abfaocitfgwasBdbawaHBdlavalcdtfaHBdbavc;abfaocefcsGcitfgwazBdbawasBdlavalcefglcsGcdtfasBdbavc;abfaocdfcsGcitfgwaHBdbawazBdlavalaATaAcsSVfglcsGcdtfazBdbalaOTaOcsSVfhlaocifhoabarfhbkaocsGhoalcsGhlaicefgiaq6mbkkcbc99aeaDSEhokavc;aef8Kjjjjbaok:clevu8Jjjjjbcz9Rhvdnalaecvf9pmbc9:skdnaiRbbc;:eGc;qeSmbcuskav9cb83iwaicefhoaialfc98fhrdnaeTmbdnadcdSmbcbhwindnaoar6mbc9:skaocefhlao8SbbgicFeGhddndnaicu9mmbalhoxekaocvfhoadcFbGhdcrhidninal8SbbgDcFbGaitadVhdaDcu9kmealcefhlaicrfgic8J9hmbxdkkalcefhokabawcdtfadc8Etc8F91adcd47avcwfadceGcdtVglydbfgiBdbalaiBdbawcefgwae9hmbxdkkcbhwindnaoar6mbc9:skaocefhlao8SbbgicFeGhddndnaicu9mmbalhoxekaocvfhoadcFbGhdcrhidninal8SbbgDcFbGaitadVhdaDcu9kmealcefhlaicrfgic8J9hmbxdkkalcefhokabawcetfadc8Etc8F91adcd47avcwfadceGcdtVglydbfgi87ebalaiBdbawcefgwae9hmbkkcbc99aoarSEk;Toio97eue97aec98Ghedndnadcl9hmbaeTmecbhdinababpbbbgicKp:RecKp:Sep;6eglaicwp:RecKp:Sep;6ealp;Geaiczp:RecKp:Sep;6egvp;Gep;Kep;Legopxbbbbbbbbbbbbbbbbp:2egralpxbbbjbbbjbbbjbbbjgwp9op9rp;Keglpxbb;:9cbb;:9cbb;:9cbb;:9calalp;Meaoaop;Meavaravawp9op9rp;Keglalp;Mep;Kep;Kep;Jep;Negvp;Mepxbbn0bbn0bbn0bbn0grp;KepxFbbbFbbbFbbbFbbbp9oaipxbbbFbbbFbbbFbbbFp9op9qalavp;Mearp;Kecwp:RepxbFbbbFbbbFbbbFbbp9op9qaoavp;Mearp;Keczp:RepxbbFbbbFbbbFbbbFbp9op9qpkbbabczfhbadclfgdae6mbxdkkaeTmbcbhdinabczfgDaDpbbbgipxbbbbbbFFbbbbbbFFgwp9oabpbbbgoaipmbediwDqkzHOAKY8AEgvczp:Reczp:Sep;6eglaoaipmlvorxmPsCXQL358E8FpxFubbFubbFubbFubbp9op;6eavczp:Sep;6egvp;Gealp;Gep;Kep;Legipxbbbbbbbbbbbbbbbbp:2egralpxbbbjbbbjbbbjbbbjgqp9op9rp;Keglpxb;:FSb;:FSb;:FSb;:FSalalp;Meaiaip;Meavaravaqp9op9rp;Keglalp;Mep;Kep;Kep;Jep;Negvp;Mepxbbn0bbn0bbn0bbn0grp;KepxFFbbFFbbFFbbFFbbp9oaiavp;Mearp;Keczp:Rep9qgialavp;Mearp;KepxFFbbFFbbFFbbFFbbp9oglpmwDKYqk8AExm35Ps8E8Fp9qpkbbabaoawp9oaialpmbezHdiOAlvCXorQLp9qpkbbabcafhbadclfgdae6mbkkk;2ileue97euo97dnaec98GgiTmbcbheinabcKfpx:ji:1S:ji:1S:ji:1S:ji:1SabpbbbglabczfgvpbbbgopmlvorxmPsCXQL358E8Fgrczp:Segwpxibbbibbbibbbibbbp9qp;6egDp;NegqaDaDp;MegDaDp;KealaopmbediwDqkzHOAKY8AEgDczp:Reczp:Sep;6eglalp;MeaDczp:Sep;6egoaop;Mearczp:Reczp:Sep;6egrarp;Mep;Kep;Kep;Lepxbbbbbbbbbbbbbbbbp:4ep;Jep;Mepxbbn0bbn0bbn0bbn0gDp;KepxFFbbFFbbFFbbFFbbgkp9oaqaop;MeaDp;Keczp:Rep9qgoaqalp;MeaDp;Keakp9oaqarp;MeaDp;Keczp:Rep9qgDpmwDKYqk8AExm35Ps8E8Fglp5eawclp:RegqpEi:T:j83ibavalp5baqpEd:T:j83ibabcwfaoaDpmbezHdiOAlvCXorQLgDp5eaqpEe:T:j83ibabaDp5baqpEb:T:j83ibabcafhbaeclfgeai6mbkkkuee97dnadcd4ae2c98GgeTmbcbhdinababpbbbgicwp:Recwp:Sep;6eaicep:SepxbbjFbbjFbbjFbbjFp9opxbbjZbbjZbbjZbbjZp:Uep;Mepkbbabczfhbadclfgdae6mbkkk:Sodw97euaec98Ghedndnadcl9hmbaeTmecbhdinabpxbbuJbbuJbbuJbbuJabpbbbgicKp:TeglaicYp:Tep9qgvcdp:Teavp9qgvclp:Teavp9qgop;6ep;Negvaicwp:RecKp:SegraipxFbbbFbbbFbbbFbbbgwp9ogDp:Uep;6ep;Mepxbbn0bbn0bbn0bbn0gqp;Kecwp:RepxbFbbbFbbbFbbbFbbp9oavaDarp:Xeaiczp:RecKp:Segip:Uep;6ep;Meaqp;Keawp9op9qavaDaraip:Uep:Xep;6ep;Meaqp;Keczp:RepxbbFbbbFbbbFbbbFbp9op9qavaoalcep:Rep9oalpxebbbebbbebbbebbbp9op9qp;6ep;Meaqp;KecKp:Rep9qpkbbabczfhbadclfgdae6mbxdkkaeTmbcbhdinabczfgkpxbFu9hbFu9hbFu9hbFu9habpbbbglakpbbbgrpmlvorxmPsCXQL358E8Fgvczp:TegqavcHp:Tep9qgicdp:Teaip9qgiclp:Teaip9qgicwp:Teaip9qgop;6ep;NegialarpmbediwDqkzHOAKY8AEgDpxFFbbFFbbFFbbFFbbglp9ograDczp:Segwp:Ueavczp:Reczp:SegDp:Xep;6ep;Mepxbbn0bbn0bbn0bbn0gvp;Kealp9oaiarawaDp:Uep:Xep;6ep;Meavp;Keczp:Rep9qgwaiaoaqcep:Rep9oaqpxebbbebbbebbbebbbp9op9qp;6ep;Meavp;Keczp:ReaiaDarp:Uep;6ep;Meavp;Kealp9op9qgipmwDKYqk8AExm35Ps8E8FpkbbabawaipmbezHdiOAlvCXorQLpkbbabcafhbadclfgdae6mbkkk9teiucbcbydj:G:cjbgeabcifc98GfgbBdj:G:cjbdndnabZbcztgd9nmbcuhiabad9RcFFifcz4nbcuSmekaehikaikkxebcj:Gdklz:zbb",t=new Uint8Array([0,97,115,109,1,0,0,0,1,4,1,96,0,0,3,3,2,0,0,5,3,1,0,1,12,1,0,10,22,2,12,0,65,0,65,0,65,0,252,10,0,0,11,7,0,65,0,253,15,26,11]),i=new Uint8Array([32,0,65,2,1,106,34,33,3,128,11,4,13,64,6,253,10,7,15,116,127,5,8,12,40,16,19,54,20,9,27,255,113,17,42,67,24,23,146,148,18,14,22,45,70,69,56,114,101,21,25,63,75,136,108,28,118,29,73,115]);if(typeof WebAssembly!="object")return{supported:!1};var n=WebAssembly.validate(t)?o(e):o(a),r,s=WebAssembly.instantiate(n,{}).then(function(v){r=v.instance,r.exports.__wasm_call_ctors()});function o(v){for(var g=new Uint8Array(v.length),b=0;b<v.length;++b){var y=v.charCodeAt(b);g[b]=y>96?y-97:y>64?y-39:y+4}for(var E=0,b=0;b<v.length;++b)g[E++]=g[b]<60?i[g[b]]:(g[b]-60)*64+g[++b];return g.buffer.slice(0,E)}function l(v,g,b,y,E,_,k){var D=v.exports.sbrk,z=y+3&-4,O=D(z*E),B=D(_.length),G=new Uint8Array(v.exports.memory.buffer);G.set(_,B);var $=g(O,y,E,B,_.length);if($==0&&k&&k(O,z,E),b.set(G.subarray(O,O+y*E)),D(O-D(0)),$!=0)throw new Error("Malformed buffer data: "+$)}var c={NONE:"",OCTAHEDRAL:"meshopt_decodeFilterOct",QUATERNION:"meshopt_decodeFilterQuat",EXPONENTIAL:"meshopt_decodeFilterExp",COLOR:"meshopt_decodeFilterColor"},h={ATTRIBUTES:"meshopt_decodeVertexBuffer",TRIANGLES:"meshopt_decodeIndexBuffer",INDICES:"meshopt_decodeIndexSequence"},u=[],d=0;function p(v){var g={object:new Worker(v),pending:0,requests:{}};return g.object.onmessage=function(b){var y=b.data;g.pending-=y.count,g.requests[y.id][y.action](y.value),delete g.requests[y.id]},g}function m(v){for(var g="self.ready = WebAssembly.instantiate(new Uint8Array(["+new Uint8Array(n)+"]), {}).then(function(result) { result.instance.exports.__wasm_call_ctors(); return result.instance; });self.onmessage = "+f.name+";"+l.toString()+f.toString(),b=new Blob([g],{type:"text/javascript"}),y=URL.createObjectURL(b),E=u.length;E<v;++E)u[E]=p(y);for(var E=v;E<u.length;++E)u[E].object.postMessage({});u.length=v,URL.revokeObjectURL(y)}function x(v,g,b,y,E){for(var _=u[0],k=1;k<u.length;++k)u[k].pending<_.pending&&(_=u[k]);return new Promise(function(D,z){var O=new Uint8Array(b),B=++d;_.pending+=v,_.requests[B]={resolve:D,reject:z},_.object.postMessage({id:B,count:v,size:g,source:O,mode:y,filter:E},[O.buffer])})}function f(v){var g=v.data;self.ready.then(function(b){if(!g.id)return self.close();try{var y=new Uint8Array(g.count*g.size);l(b,b.exports[g.mode],y,g.count,g.size,g.source,b.exports[g.filter]),self.postMessage({id:g.id,count:g.count,action:"resolve",value:y},[y.buffer])}catch(E){self.postMessage({id:g.id,count:g.count,action:"reject",value:E})}})}return{ready:s,supported:!0,useWorkers:function(v){m(v)},decodeVertexBuffer:function(v,g,b,y,E){l(r,r.exports.meshopt_decodeVertexBuffer,v,g,b,y,r.exports[c[E]])},decodeIndexBuffer:function(v,g,b,y){l(r,r.exports.meshopt_decodeIndexBuffer,v,g,b,y)},decodeIndexSequence:function(v,g,b,y){l(r,r.exports.meshopt_decodeIndexSequence,v,g,b,y)},decodeGltfBuffer:function(v,g,b,y,E,_){l(r,r.exports[h[E]],v,g,b,y,r.exports[c[_]])},decodeGltfBufferAsync:function(v,g,b,y,E){return u.length>0?x(v,g,b,h[y],c[E]):s.then(function(){var _=new Uint8Array(v*g);return l(r,r.exports[h[y]],_,v,g,b,r.exports[c[E]]),_})}}})();var np=.32,ap=[1.38,-1.32],rp=.79,Ta=null,ip=null;function Hh(a){return ip||=(async()=>{let e;for(let o=0;!e;o++)try{let l=await fetch(a+"araba.bin");if(!l.ok)throw 0;e=await l.arrayBuffer()}catch{if(o>3)throw ip=null,new Error("Araba açılamadı");await new Promise(c=>setTimeout(c,250))}await ys.ready;let t=new DataView(e).getUint32(0,!0),i=JSON.parse(new TextDecoder().decode(new Uint8Array(e,4,t))),n=4+t,r=[{},{},{}],s=([o,l])=>new Uint8Array(e,n+o,l);for(let o of i.parca){let l=new Uint8Array(o.n*8),c=new Uint8Array(o.n*8),h=new Uint8Array(o.i*o.b);ys.decodeVertexBuffer(l,o.n,8,s(o.v)),ys.decodeVertexBuffer(c,o.n,8,s(o.nn)),ys.decodeIndexBuffer(h,o.i,o.b,s(o.ix));let u=new Int16Array(l.buffer),d=new Float32Array(o.n*3),p=o.g[1]==="_",m=new rt;for(let x=0;x<o.n;x++)d[x*3]=u[x*4]/32767*2.6-(p?rp:0),d[x*3+1]=u[x*4+1]/32767*2.6-(p?np:0),d[x*3+2]=u[x*4+2]/32767*2.6-(p?ap[0]:0);m.setAttribute("position",new Et(d,3)),m.setAttribute("normal",new da(new dr(new Int16Array(c.buffer),4),3,0,!0)),m.setIndex(new Et(o.b===2?new Uint16Array(h.buffer):new Uint32Array(h.buffer),1)),m.computeBoundingSphere(),r[o.L][o.g]=m}Ta=r})()}var Wh=()=>Ta==null?void 0:Ta[2].kabin,sp="34 YLD 210",Gh=null,Vh={};function jh(a){a&&(sp=a)}var qh=(a,e)=>{let t=document.createElement("canvas");return t.width=a,t.height=e,t.getContext("2d")};function $g(a){if(Vh[a])return Vh[a];let e=qh(512,112);e.fillStyle="#f4f6f8",e.beginPath(),e.roundRect(0,0,512,112,12),e.fill(),e.strokeStyle="#11151a",e.lineWidth=5,e.beginPath(),e.roundRect(3,3,506,106,10),e.stroke(),e.fillStyle="#1746b8",e.fillRect(6,6,46,100),e.fillStyle="#fff",e.font="700 26px Arial",e.textAlign="center",e.fillText("TR",29,96),e.fillStyle="#11151a",e.textBaseline="middle";let t=88;do e.font=`700 ${t}px Arial`;while(e.measureText(a).width>430&&t-- >30);e.fillText(a,282,60);let i=new _i(e.canvas);return i.colorSpace=Bt,i.anisotropy=8,Vh[a]=i}function Jg(){if(Gh)return Gh;let a=(d,p,m,x)=>new qe({color:d,metalness:p,roughness:m,...x}),e=qh(128,256),t=e.createRadialGradient(64,64,4,64,64,62);t.addColorStop(0,"rgba(0,0,0,.92)"),t.addColorStop(.6,"rgba(0,0,0,.72)"),t.addColorStop(1,"rgba(0,0,0,0)"),e.scale(1,2),e.fillStyle=t,e.fillRect(0,0,128,128);let i=qh(64,64),n=i.createRadialGradient(32,32,0,32,32,32);n.addColorStop(0,"rgba(255,255,255,1)"),n.addColorStop(.12,"rgba(236,243,255,.62)"),n.addColorStop(.4,"rgba(190,212,255,.16)"),n.addColorStop(1,"rgba(160,190,255,0)"),i.fillStyle=n,i.fillRect(0,0,64,64);let r=new rt,s=(Ta[0].mercek||Ta[0].far).attributes.position,o=[0,0,0],l=0;for(let d=0;d<s.count;d++)s.getX(d)>0&&s.getY(d)>.5&&(l++,o[0]+=s.getX(d),o[1]+=s.getY(d),o[2]+=s.getZ(d));let[c,h,u]=o.map(d=>d/(l||1));return r.setAttribute("position",new Le([c,h,u+.1,-c,h,u+.1],3)),Gh={hn:r,hale:new cs({map:new _i(i.canvas),size:1.5,transparent:!0,opacity:.75,depthWrite:!1,blending:xr}),krom:a(13225683,.95,.16,{envMapIntensity:1.2}),siyah:a(723982,.1,.42),izgara:a(3949129,.55,.36),piyano:a(395017,.25,.1,{envMapIntensity:1.3,side:wt}),mercek:a(1317668,.55,.04,{envMapIntensity:2}),farcam:new fr({color:9413557,roughness:.24,transparent:!0,opacity:.13,envMapIntensity:2.4,clearcoat:1,clearcoatRoughness:.2,depthWrite:!1}),gumus:a(13949148,.92,.2,{envMapIntensity:1.35}),ic:a(1513499,0,.9),ayna:a(10465472,1,.04),stopic:a(9046542,.2,.25),sinyal:a(13129996,.1,.4),t_jant:a(12172996,.85,.26,{envMapIntensity:1.35}),t_lastik:a(1250326,0,.84),t_disk:a(7238262,.8,.42),golge:new gt({map:new _i(e.canvas),transparent:!0,depthWrite:!1,opacity:.8}),gg:new Mt(2.55,5.7).rotateX(-Math.PI/2),pg:new Mt(.52,.114),pk:new ut(.55,.14,.02),ka:a(789775,0,.6)}}function Cn(a,e={}){let t=Jg(),i=e.sade?1:0,n=Ta[i],r=new xt,s=new xt,o=e.lamp??1,l=new ue(a),c=l.getHSL({}).l>.7,h=new fr({color:a,metalness:c?.05:.45,roughness:c?.32:.36,clearcoat:1,clearcoatRoughness:.03,envMapIntensity:1.12,side:wt}),u=new fr({color:329481,metalness:0,roughness:.03,transparent:!0,opacity:e.sade?.93:.74,envMapIntensity:1.7,clearcoat:1,clearcoatRoughness:.02,side:wt,depthWrite:!1}),d=new qe({color:10226192,metalness:0,roughness:.1,transparent:!0,opacity:.88,emissive:16717074,side:wt}),p=new qe({color:15134197,metalness:.6,roughness:.12,emissive:14674687,emissiveIntensity:.8+o*4.2}),m=new qe({color:16054527,roughness:.3,emissive:15134975,emissiveIntensity:.7+o*1.1}),x={...t,boya:h,cam:u,stop:d,far:p,drl:m},f=[];for(let _ in n)if(_[1]!=="_"&&x[_]){let k=new ze(n[_],x[_]);k.castShadow=_==="boya"||_==="cam",(_==="cam"||_==="farcam")&&(k.renderOrder=3),(_==="cam"||_==="ic")&&f.push(k),s.add(k)}let v=new qe({map:$g(e.ben?sp:"34 TR 2210"),roughness:.5,metalness:0});for(let[_,k,D,z]of[[.425,2.318,0,-.05],[.8,-2.262,Math.PI,.13]]){let O=new xt,B=new ze(t.pg,v),G=new ze(t.pk,t.ka);B.position.z=.0115,O.add(B,G),O.position.set(0,_,k),O.rotation.order="YXZ",O.rotation.y=D,O.rotation.x=z,s.add(O)}if(o>.9){let _=new pr(t.hn,t.hale);_.renderOrder=4,f.push(_),s.add(_)}r.add(s);let g=[];for(let _ of ap)for(let k of[1,-1]){let D=new xt,z=new xt,O=new xt;for(let B of["t_lastik","t_jant","t_disk"])n[B]&&O.add(new ze(n[B],t[B]));k<0&&(O.rotation.y=Math.PI),z.add(O),D.add(z),D.position.set(rp*k,np,_),r.add(D),g.push({w:D,s:z,f:_>0})}let b=new ze(t.gg,t.golge);b.position.y=.014,b.renderOrder=2,r.add(b);let y=0,E=.25+o*.9;return d.emissiveIntensity=E,r.userData={mat:h,dis:f,tilt:s,wheels:g,far:{taban:p.emissiveIntensity,m:p},u:{brake:{get value(){return y},set value(_){_!==y&&(y=_,d.emissiveIntensity=_?5.5:E)}}}},r}var _s=new R;function Ui(a,e,t,i,n,r){let s=2*Math.PI*n/4,o=Math.max(r-2*n,0),l=Math.PI/4;_s.copy(e),_s[i]=0,_s.normalize();let c=.5*s/(s+o),h=1-_s.angleTo(a)/l;return Math.sign(_s[t])===1?h*c:o/(s+o)+c+c*(1-h)}var ln=class extends ut{constructor(e=1,t=1,i=1,n=2,r=.1){if(n=n*2+1,r=Math.min(e/2,t/2,i/2,r),super(1,1,1,n,n,n),n===1)return;let s=this.toNonIndexed();this.index=null,this.attributes.position=s.attributes.position,this.attributes.normal=s.attributes.normal,this.attributes.uv=s.attributes.uv;let o=new R,l=new R,c=new R(e,t,i).divideScalar(2).subScalar(r),h=this.attributes.position.array,u=this.attributes.normal.array,d=this.attributes.uv.array,p=h.length/6,m=new R,x=.5/n;for(let f=0,v=0;f<h.length;f+=3,v+=2)switch(o.fromArray(h,f),l.copy(o),l.x-=Math.sign(l.x)*x,l.y-=Math.sign(l.y)*x,l.z-=Math.sign(l.z)*x,l.normalize(),h[f+0]=c.x*Math.sign(o.x)+l.x*r,h[f+1]=c.y*Math.sign(o.y)+l.y*r,h[f+2]=c.z*Math.sign(o.z)+l.z*r,u[f+0]=l.x,u[f+1]=l.y,u[f+2]=l.z,Math.floor(f/p)){case 0:m.set(1,0,0),d[v+0]=Ui(m,l,"z","y",r,i),d[v+1]=1-Ui(m,l,"y","z",r,t);break;case 1:m.set(-1,0,0),d[v+0]=1-Ui(m,l,"z","y",r,i),d[v+1]=1-Ui(m,l,"y","z",r,t);break;case 2:m.set(0,1,0),d[v+0]=1-Ui(m,l,"x","z",r,e),d[v+1]=Ui(m,l,"z","x",r,i);break;case 3:m.set(0,-1,0),d[v+0]=1-Ui(m,l,"x","z",r,e),d[v+1]=1-Ui(m,l,"z","x",r,i);break;case 4:m.set(0,0,1),d[v+0]=1-Ui(m,l,"x","y",r,e),d[v+1]=1-Ui(m,l,"y","x",r,t);break;case 5:m.set(0,0,-1),d[v+0]=Ui(m,l,"x","y",r,e),d[v+1]=1-Ui(m,l,"y","x",r,t);break}}};var Sr=[.365,1.185,-.12],Ms=(a,e)=>{let t=document.createElement("canvas");return t.width=a,t.height=e,t.getContext("2d")},cn=(a,e)=>`${a} ${e}px Roboto,"Segoe UI",sans-serif`;function Zg(){let e=Ms(128,128),t=e.createImageData(128,128),i=new Float32Array(16384),n=o=>{let l=Math.sin(o*127.1+3.7)*43758.5453;return l-Math.floor(l)},r=[];for(let o=0;o<420;o++)r.push([n(o)*128,n(o+999)*128]);for(let o=0;o<128;o++)for(let l=0;l<128;l++){let c=99,h=99;for(let u of r){let d=Math.abs(u[0]-l),p=Math.abs(u[1]-o);d=Math.min(d,128-d),p=Math.min(p,128-p);let m=Math.hypot(d,p);m<c?(h=c,c=m):m<h&&(h=m)}i[o*128+l]=Math.min(1,(h-c)*.55)}for(let o=0;o<128;o++)for(let l=0;l<128;l++){let c=(m,x)=>i[(x+128)%128*128+(m+128)%128],h=(c(l-1,o)-c(l+1,o))*.5,u=(c(l,o-1)-c(l,o+1))*.5,d=Math.hypot(h,u,1),p=(o*128+l)*4;t.data[p]=127+h/d*127,t.data[p+1]=127+u/d*127,t.data[p+2]=127+127/d,t.data[p+3]=255}e.putImageData(t,0,0);let s=new _i(e.canvas);return s.wrapS=s.wrapT=En,s.anisotropy=4,s}function il(a,e,t,i=.05,n=28,r=1){let s=[],o=[],l=[],c=a.length,h=0,u=a.map((p,m)=>m?h+=Math.hypot(p[0]-a[m-1][0],p[1]-a[m-1][1]):0);for(let p=0;p<=n;p++){let m=e+(t-e)*p/n,x=i*(m*m)/.55;a.forEach(([f,v],g)=>{s.push(m,v,f-x),o.push(m*9,u[g]*9)})}for(let p=0;p<n;p++)for(let m=0;m<c-1;m++){let x=p*c+m,f=x+c;l.push(x,x+1,f,f,x+1,f+1)}let d=new rt;return d.setAttribute("position",new Le(s,3)),d.setAttribute("uv",new Le(o,2)),d.setIndex(l),r?(d.computeVertexNormals(),d):d.toNonIndexed()}var Xh=(a,e=.02)=>{let t=[];return a.forEach((i,n)=>{if(!n||n===a.length-1){t.push(i);return}let r=a[n-1],s=a[n+1],o=Math.hypot(r[0]-i[0],r[1]-i[1]),l=Math.hypot(s[0]-i[0],s[1]-i[1]),c=Math.min(e,o/2.05,l/2.05),h=[i[0]+(r[0]-i[0])*c/o,i[1]+(r[1]-i[1])*c/o],u=[i[0]+(s[0]-i[0])*c/l,i[1]+(s[1]-i[1])*c/l];for(let d=0;d<=4;d++){let p=d/4;t.push([0,1].map(m=>h[m]*(1-p)*(1-p)+2*i[m]*p*(1-p)+u[m]*p*p))}}),t};function op(a,e,t,i=""){let n=new xt,r=Zg(),s=(S,w,M,L)=>new qe({color:S,metalness:w,roughness:M,side:wt,...L}),o=e?.8:.62,l={ped:s(1645085,0,.82,{normalMap:r,normalScale:new fe(.55,.55),envMapIntensity:o}),alt:s(2303016,0,.78,{normalMap:r,normalScale:new fe(.5,.5),envMapIntensity:o}),piyano:s(329223,.1,.09,{envMapIntensity:.9}),krom:s(11844288,.95,.3,{envMapIntensity:.9}),koyu:s(723981,0,.7,{envMapIntensity:o}),deri:s(1250327,0,.56,{normalMap:r,normalScale:new fe(.5,.5),envMapIntensity:.8})},c=(S,w,M=0,L=0,C=0,Y=n)=>{let I=new ze(S,w);return I.position.set(M,L,C),Y.add(I),I},h=a.clone(),u=h.attributes.position,d=new Float32Array(u.count*3);for(let S=0;S<u.count;S++){let w=u.getY(S),M=u.getZ(S),L=M>-.55||w>1.3?Mi.smoothstep(w,.985,1.03):0,C=[.018,.019,.021],Y=[.4,.39,.37];for(let I=0;I<3;I++)d[S*3+I]=C[I]+(Y[I]-C[I])*L}h.setAttribute("color",new Et(d,3));let p=new qe({vertexColors:!0,roughness:.92,envMapIntensity:o*.5,side:wt}),m={value:t.clone().lerp(new ue(1,1,1),.35).multiplyScalar(e?.17:.3)};p.onBeforeCompile=S=>{S.uniforms.isik=m,S.fragmentShader=S.fragmentShader.replace("uniform vec3 diffuse;","uniform vec3 diffuse,isik;").replace("#include <emissivemap_fragment>",`#include <emissivemap_fragment>
totalEmissiveRadiance+=vColor.rgb*isik;`)},c(h,p),c(il(Xh([[1.34,.972],[1.2,.974],[.98,.972],[.76,.962],[.7,.945],[.695,.925],[.735,.915]],.03),-.76,.76),l.ped),c(il(Xh([[.735,.916],[.728,.898],[.724,.872],[.73,.866]],.006),-.76,.76),l.piyano),c(il([[.7245,.8745],[.7195,.8715],[.7235,.8685]],-.76,.76),l.krom),c(il(Xh([[.735,.867],[.675,.855],[.655,.82],[.67,.74],[.74,.62],[.86,.52]],.035),-.76,.76),l.alt);let x=new Ho({color:9146520,dashSize:.007,gapSize:.004});{let S=[];for(let M=0;M<=60;M++){let L=-.75+1.5*M/60;S.push(new R(L,.9495,.6985-.05*L*L/.55))}let w=new ls(new rt().setFromPoints(S),x);w.computeLineDistances(),n.add(w)}for(let S of[.66,-.66]){let w=new xt;w.position.set(S,.885,.668),w.rotation.y=S>0?.1:-.1,n.add(w),c(new ln(.105,.078,.05,3,.016),l.krom,0,0,.004,w),c(new ln(.094,.067,.05,3,.012),l.koyu,0,0,-.001,w);for(let M=-2;M<3;M++)c(new ut(.086,.0035,.02),l.piyano,0,M*.0125,-.024,w).rotation.x=.35}for(let S of[.055,-.115]){c(new ln(.142,.034,.03,3,.01),l.krom,S,.846,.668),c(new ln(.134,.027,.03,3,.008),l.koyu,S,.846,.665);for(let w=-1;w<2;w++)c(new ut(.126,.0025,.01),l.piyano,S,.846+w*.008,.652)}c(new ln(.33,.062,.03,3,.012),l.piyano,-.03,.778,.65).rotation.x=.12;let f=Ms(512,96);f.fillStyle="#050607",f.fillRect(0,0,512,96),f.fillStyle="#cfe6ff",f.textAlign="center",f.textBaseline="middle",f.font=cn(600,44),f.fillText("21,5°",112,50),f.fillText("21,5°",410,50),f.font=cn(500,26),f.fillText("AUTO",256,32);for(let S=0;S<7;S++)f.globalAlpha=S<3?1:.3,f.fillRect(196+S*18,58,12,12);let v=new _i(f.canvas);v.colorSpace=Bt,c(new Mt(.3,.052),new gt({map:v,color:new ue().setScalar(e?.9:.8)}),-.03,.779,.6335).rotation.set(-.12,Math.PI,0,"YXZ");for(let S of[.122,-.182]){let w=c(new zt(.0165,.0175,.02,24),l.krom,S,.742,.64);w.rotation.x=Math.PI/2-.1,c(new zt(.0135,.0135,.022,24),l.koyu,S,.742,.639).rotation.x=Math.PI/2-.1}let b=new xt;b.position.set(.365,.934,.7),n.add(b);{let S=new Rn,w=.185,M=.062;S.moveTo(-w,-.06),S.bezierCurveTo(-w,M*.9,-w*.72,M,-w*.4,M),S.lineTo(w*.4,M),S.bezierCurveTo(w*.72,M,w,M*.9,w,-.06),S.lineTo(-w,-.06);let L=new ga,C=w-.014,Y=M-.012;L.moveTo(-C,-.054),L.bezierCurveTo(-C,Y*.9,-C*.72,Y,-C*.4,Y),L.lineTo(C*.4,Y),L.bezierCurveTo(C*.72,Y,C,Y*.9,C,-.054),L.lineTo(-C,-.054),S.holes.push(L);let I=new jn(S,{depth:.18,bevelEnabled:!0,bevelSize:.004,bevelThickness:.006,bevelSegments:3,curveSegments:20});c(I,l.ped,0,0,-.096,b)}let y=Ms(768,256),E=new _i(y.canvas);E.colorSpace=Bt,E.anisotropy=4,c(new Mt(.342,.114),new gt({map:E,color:new ue().setScalar(e?1:1.25)}),0,-.004,-.047,b).rotation.set(-.16,Math.PI,0,"YXZ");let k=new xt;k.position.set(-.02,.948,.628),k.rotation.set(-.14,0,0),n.add(k),c(new ln(.262,.158,.022,4,.01),l.piyano,0,0,.012,k),c(new ln(.2,.1,.06,2,.01),l.koyu,0,-.02,.04,k);let D=Ms(640,368),z=new _i(D.canvas);z.colorSpace=Bt,z.anisotropy=4;let O=c(new Mt(.238,.137),new gt({map:z,color:new ue().setScalar(e?.9:1.15)}),0,.002,-5e-4,k);O.rotation.y=Math.PI;let B=Ms(256,96),G=new _i(B.canvas),$="#"+t.getHexString();G.colorSpace=Bt;let H=new gt({map:G,color:new ue().setScalar(e?.5:.62),side:wt}),W=S=>{let w=B,M=w.createLinearGradient(0,0,0,52);M.addColorStop(0,e?"#0a0f18":"#7f9bb8"),M.addColorStop(1,$),w.fillStyle=M,w.fillRect(0,0,256,52),w.fillStyle=e?"#0c1014":"#5a5d4c",w.fillRect(0,48,256,48),w.fillStyle=e?"#15171b":"#3c3e43",w.beginPath(),w.moveTo(118,48),w.lineTo(138,48),w.lineTo(250,96),w.lineTo(6,96),w.fill(),w.fillStyle="#d9dde0";for(let L=0;L<7;L++){let C=((L+1-S)/7)**2.2,Y=(L+.55-S)/7;if(Y<=0)continue;let I=48+48*Y**2.2,Q=48+48*Math.min(1,C),Z=.5+5*Y**2.2,ce=.5+5*C;w.beginPath(),w.moveTo(128-Z,I),w.lineTo(128+Z,I),w.lineTo(128+ce,Q),w.lineTo(128-ce,Q),w.fill()}G.needsUpdate=!0};W(0),c(new Mt(.205,.046),H,0,1.252,.4245).rotation.set(.1,Math.PI+.28,0,"YXZ");for(let S of[1,-1]){let w=c(new on(1,40),H,S*.932,.999,.618);w.scale.set(.092,.056,1),w.rotation.set(.04,Math.PI+S*.12,0,"YXZ")}let re=new xt,ne=new xt;re.position.set(.365,.895,.425),re.rotation.x=.47,re.add(ne),n.add(re);{let w=new Ma(.183,.0165,18,72);c(w,l.deri,0,0,0,ne);for(let I of[.08,Math.PI-.78]){let Q=new Ma(.183,.0182,18,20,.7);c(Q,l.deri,0,0,0,ne).rotation.z=I}let M=new Pi(1,36,18);c(M,l.alt,0,-.006,.012,ne).scale.set(.083,.066,.034);let C=(I,Q,Z,ce=.012)=>{let _e=new Rn(I.map(ve=>new fe(...ve)));return c(new jn(_e,{depth:ce,bevelEnabled:!0,bevelSize:.005,bevelThickness:.005,bevelSegments:3}),Q,0,0,Z,ne)};for(let I of[1,-1]){C([[I*.06,.026],[I*.12,.022],[I*.176,.03],[I*.177,-.006],[I*.13,-.02],[I*.062,-.034]],l.koyu,.006),C([[I*.078,.014],[I*.15,.014],[I*.153,0],[I*.128,-.01],[I*.08,-.016]],l.piyano,-.003,.008),C([[I*.06,-.036],[I*.128,-.022],[I*.152,-.008],[I*.155,-.014],[I*.13,-.03],[I*.064,-.046]],l.krom,0,.006);for(let[Q,Z]of[[.098,.002],[.118,.004],[.138,.006]]){let ce=c(new zt(.0052,.0052,.004,14),l.krom,I*Q,Z,-.009,ne);ce.rotation.x=Math.PI/2}}C([[-.03,-.05],[.03,-.05],[.024,-.176],[-.024,-.176]],l.koyu,.01),C([[-.017,-.075],[.017,-.075],[.013,-.168],[-.013,-.168]],l.krom,.003,.008);let Y=(I,Q,Z,ce=0,_e=0)=>{c(new Ma(1,Z,10,40),l.krom,ce,_e-.004,-.0235,ne).scale.set(I,Q,.02)};Y(.024,.0162,.09),Y(.0085,.0148,.2),Y(.0165,.0068,.16,0,.0088)}let ge=[0,.978,1.135],Ae=[0,.4636,-.886],ae=[[.5,.6,1.72],[-.1,.46,1.6]],X=ae.map(([S,w])=>{let M=new xt,L=new xt,C=new R(...Ae),Y=new R(-1,0,0);return M.matrixAutoUpdate=!1,M.matrix.makeBasis(Y,C,Y.clone().cross(C)).setPosition(S,ge[1],ge[2]),n.add(M),M.add(L),c(new ut(w*.56,.011,.008),l.koyu,w*.28,0,.004,L),c(new ut(w*.84,.006,.013),l.koyu,w*.58,0,-.004,L),c(new zt(.014,.017,.02,14).rotateX(Math.PI/2),l.koyu,0,0,0,L),L}),xe={yagmur:[1.3,1.3],kar:[1.5,3.4]}[i],ie={value:0};if(xe){let w=[],M=[],L=[],C=_e=>.72-.19*_e/.82;for(let _e=0;_e<=4;_e++)for(let ve=0;ve<=14;ve++){let Pe=.84*_e/4,Oe=(ve/14*2-1)*C(Pe);if(w.push(Oe,ge[1]+Ae[1]*Pe,ge[2]+Ae[2]*Pe),M.push(Oe,Pe),ve<14&&_e<4){let He=_e*15+ve;L.push(He,He+1,He+14+1,He+1,He+14+2,He+14+1)}}let Y=new rt;Y.setAttribute("position",new Le(w,3)),Y.setAttribute("uv",new Le(M,2)),Y.setIndex(L);let I=i==="kar",Q=t.clone().lerp(new ue(1,1,1),I?.7:.28),Z=t.clone().multiplyScalar(I?.75:.16),ce=c(Y,new Zt({transparent:!0,depthWrite:!1,side:wt,uniforms:{t:ie,gk:{value:e?Q.multiplyScalar(.3).add(new ue(.012,.013,.016)):Q},yr:{value:Z}},vertexShader:"varying vec2 p;void main(){p=uv;gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);}",fragmentShader:`uniform float t;uniform vec3 gk,yr;varying vec2 p;
float yas(vec2 c,float L,float A){vec2 q=p-c;float r=length(q),f=atan(q.y,-q.x);if(r>L||r<L*.15||f<0.||f>A)return 99.;float u=${xe[0].toFixed(2)}/6.2831853*acos(clamp(1.-2.*f/A,-1.,1.));return min(mod(t-u,${xe[1].toFixed(2)}),mod(t-${xe[0].toFixed(2)}+u,${xe[1].toFixed(2)}));}
vec3 h(vec2 v){return fract(sin(vec3(dot(v,vec2(127.1,311.7)),dot(v,vec2(269.5,183.3)),dot(v,vec2(419.2,371.9))))*43758.5453);}
void main(){float y=min(yas(vec2(${ae[0][0].toFixed(3)},0.),${ae[0][1].toFixed(3)},${ae[0][2]}),yas(vec2(${ae[1][0].toFixed(3)},0.),${ae[1][1].toFixed(3)},${ae[1][2].toFixed(2)}));vec4 o=vec4(gk,.05*smoothstep(.0,3.,y)+.07*smoothstep(.22,.0,y));
for(int i=0;i<2;i++){float s=i==0?.036:.019;vec2 v=p/s+float(i)*7.3,k=floor(v);vec3 n=h(k);float yy=y>90.?mod(t*.35+n.x*9.,9.)+.3:y,b=smoothstep(0.,.22,yy-n.z*${I?"2.4":"1.5"});if(b<=0.||n.y<(i==0?.62:.48))continue;
float r=(.13+.17*n.x)*b;vec2 d=(fract(v)-.5-(n.yz-.5)*(1.-2.*r)*.9)/r;d.y*=.86;float l=length(d);if(l>1.)continue;vec3 c=mix(yr,gk,smoothstep(.35,-.7,d.y));c*=1.-.45*smoothstep(.62,1.,l);c+=gk*.9*smoothstep(.34,.0,length(d-vec2(-.32,.42)));o=mix(o,vec4(c,1.),${I?".72":".66"}*smoothstep(1.,.78,l));}
gl_FragColor=o;
#include <colorspace_fragment>
}`}));ce.renderOrder=8}let de=S=>{ie.value=S;let w=xe?S%xe[1]:0,M=w&&w<xe[0]?.5-.5*Math.cos(w/xe[0]*Math.PI*2):0;X.forEach((L,C)=>L.rotation.z=M*ae[C][2])};de(0);let A="",T="",N=0;return{g:n,don:ne,yaz:S=>{var L;S.hiz>0&&(N=(N+S.hiz*.0022)%1,W(1-N));let w=[S.hiz,S.limit,Math.round(S.guc*24),S.km,S.gece].join();if(w!==A){A=w;let C=y,Y=768,I=256;C.fillStyle="#04060a",C.fillRect(0,0,Y,I);let Q=C.createLinearGradient(0,0,0,I);Q.addColorStop(0,"#0b1622"),Q.addColorStop(1,"#04060a"),C.fillStyle=Q,C.fillRect(0,0,Y,I),C.textAlign="center",C.textBaseline="alphabetic",C.fillStyle="#fff",C.font=cn(700,138),C.fillText(S.hiz,Y/2,158),C.font=cn(500,30),C.fillStyle="#9db4c9",C.fillText("km/s",Y/2,204),C.lineWidth=15,C.lineCap="round";let Z=128,ce=138,_e=Math.PI*.78,ve=Math.PI*2.22;C.strokeStyle="#1d2c3b",C.beginPath(),C.arc(Z,ce,82,_e,ve),C.stroke();let Pe=_e+(ve-_e)*.25,Oe=Pe+(ve-_e)*.75*Math.max(-.333,S.guc);C.strokeStyle=S.guc<0?"#4ade80":"#6bb8ff",Math.abs(S.guc)>.02&&(C.beginPath(),C.arc(Z,ce,82,Math.min(Pe,Oe),Math.max(Pe,Oe)),C.stroke()),C.fillStyle="#fff",C.font=cn(700,36),C.fillText(S.guc<-.04?"ŞARJ":S.guc<.45?"EKO":"GÜÇ",Z,ce+12),S.limit&&(C.fillStyle="#fff",C.beginPath(),C.arc(640,104,56,0,7),C.fill(),C.strokeStyle="#d6232b",C.lineWidth=13,C.beginPath(),C.arc(640,104,50,0,7),C.stroke(),C.fillStyle="#101418",C.font=cn(800,52),C.fillText(S.limit,640,122)),C.fillStyle="#9db4c9",C.font=cn(500,28),C.fillText(S.km+" km",640,208),E.needsUpdate=!0}let M=[(L=S.yol)==null?void 0:L.length,Math.round(S.nok[0]),Math.round(S.nok[1]),S.yer,S.saat].join();if(M!==T){T=M;let C=D,Y=640,I=368;C.fillStyle="#0d1722",C.fillRect(0,0,Y,I),C.fillStyle="#13212f";for(let Z=0;Z<14;Z++)C.fillRect(Z*131%600,Z*89%330,60+Z*7%50,34+Z*11%40);C.save(),C.translate(250,20),C.scale(3.3,3.3);let Q=new Path2D(S.yol);C.lineJoin="round",C.strokeStyle="#33485c",C.lineWidth=7,C.stroke(Q),C.strokeStyle="#6bb8ff",C.lineWidth=3.6,C.stroke(Q),C.fillStyle="#fff",C.beginPath(),C.arc(S.nok[0],S.nok[1],5,0,7),C.fill(),C.fillStyle="#2f86ea",C.beginPath(),C.arc(S.nok[0],S.nok[1],3.4,0,7),C.fill(),C.restore(),C.textAlign="left",C.fillStyle="#fff",C.font=cn(700,50),C.fillText(S.saat,30,66),C.font=cn(700,34),C.fillText(S.yer,30,300),C.font=cn(400,26),C.fillStyle="#9db4c9",C.fillText(S.hava,30,336),z.needsUpdate=!0}},sil:de}}function hn(a,e=!1){let t=a[0].index!==null,i=new Set(Object.keys(a[0].attributes)),n=new Set(Object.keys(a[0].morphAttributes)),r={},s={},o=a[0].morphTargetsRelative,l=new rt,c=0;for(let h=0;h<a.length;++h){let u=a[h],d=0;if(t!==(u.index!==null))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". All geometries must have compatible attributes; make sure index attribute exists among all geometries, or in none of them."),null;for(let p in u.attributes){if(!i.has(p))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+'. All geometries must have compatible attributes; make sure "'+p+'" attribute exists among all geometries, or in none of them.'),null;r[p]===void 0&&(r[p]=[]),r[p].push(u.attributes[p]),d++}if(d!==i.size)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". Make sure all geometries have the same number of attributes."),null;if(o!==u.morphTargetsRelative)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". .morphTargetsRelative must be consistent throughout all geometries."),null;for(let p in u.morphAttributes){if(!n.has(p))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+".  .morphAttributes must be consistent throughout all geometries."),null;s[p]===void 0&&(s[p]=[]),s[p].push(u.morphAttributes[p])}if(e){let p;if(t)p=u.index.count;else if(u.attributes.position!==void 0)p=u.attributes.position.count;else return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". The geometry must have either an index or a position attribute"),null;l.addGroup(c,p,h),c+=p}}if(t){let h=0,u=[];for(let d=0;d<a.length;++d){let p=a[d].index;for(let m=0;m<p.count;++m)u.push(p.getX(m)+h);h+=a[d].attributes.position.count}l.setIndex(u)}for(let h in r){let u=lp(r[h]);if(!u)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed while trying to merge the "+h+" attribute."),null;l.setAttribute(h,u)}for(let h in s){let u=s[h][0].length;if(u===0)break;l.morphAttributes=l.morphAttributes||{},l.morphAttributes[h]=[];for(let d=0;d<u;++d){let p=[];for(let x=0;x<s[h].length;++x)p.push(s[h][x][d]);let m=lp(p);if(!m)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed while trying to merge the "+h+" morphAttribute."),null;l.morphAttributes[h].push(m)}}return l}function lp(a){let e,t,i,n=-1,r=0;for(let c=0;c<a.length;++c){let h=a[c];if(e===void 0&&(e=h.array.constructor),e!==h.array.constructor)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.array must be of consistent array types across matching attributes."),null;if(t===void 0&&(t=h.itemSize),t!==h.itemSize)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.itemSize must be consistent across matching attributes."),null;if(i===void 0&&(i=h.normalized),i!==h.normalized)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.normalized must be consistent across matching attributes."),null;if(n===-1&&(n=h.gpuType),n!==h.gpuType)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.gpuType must be consistent across matching attributes."),null;r+=h.count*t}let s=new e(r),o=new Et(s,t,i),l=0;for(let c=0;c<a.length;++c){let h=a[c];if(h.isInterleavedBufferAttribute){let u=l/t;for(let d=0,p=h.count;d<p;d++)for(let m=0;m<t;m++){let x=h.getComponent(d,m);o.setComponent(d+u,m,x)}}else s.set(h.array,l);l+=h.count*t}return n!==void 0&&(o.gpuType=n),o}var Nt=(a,e,t,i=0,n=0,r=0)=>new ut(a,e,t).translate(i,n,r),un=(a,e)=>{let t=a.attributes.position.count,i=new Float32Array(t*3),n=new ue(e);for(let r=0;r<t;r++)n.toArray(i,r*3);return a.setAttribute("color",new Et(i,3)),a},hi=a=>hn(a.map(e=>{let t=e.index?e.toNonIndexed():e;return t.deleteAttribute("uv"),t})),Yh=(a,e,t,i=0)=>{let n=a/2,r=t/2,s=[-n,i,r,n,i,r,n,i+e,0,-n,i,r,n,i+e,0,-n,i+e,0,n,i,-r,-n,i,-r,-n,i+e,0,n,i,-r,-n,i+e,0,n,i+e,0,-n,i,-r,-n,i,r,-n,i+e,0,n,i,r,n,i,-r,n,i+e,0],o=new rt;return o.setAttribute("position",new Le(s,3)),o.computeVertexNormals(),o.setAttribute("uv",new Le(new Float32Array(36),2)),o};function cp(a){let{g:e,Y:t,H:i,inst:n,ray:r,out:s,rr:o,rnd:l,nt:c,saat:h,hor:u,up:d,cv:p,tx:m,fbm:x}=a,f=new R,v=i.w/2,g=p(768,512),b=p(768,512);b.fillStyle="#000",b.fillRect(0,0,768,512);for(let J=0;J<3;J++){let he=J*256;g.fillStyle="#fff",g.fillRect(he,0,256,512);let le=[4,3,5][J],Te=[5,4,3][J],ee=256/le,be=512/Te;if(J===2){g.strokeStyle="rgba(0,0,0,.10)";for(let ye=0;ye<512;ye+=9)g.beginPath(),g.moveTo(he,ye),g.lineTo(he+256,ye),g.stroke()}for(let ye=0;ye<Te;ye++){g.fillStyle="rgba(0,0,0,.13)",g.fillRect(he,ye*be+be-7,256,7);for(let q=0;q<le;q++){let me=he+q*ee+ee*.24,Ee=ye*be+be*.2,F=ee*.52,Fe=be*.54;g.fillStyle="#f7f5ef",g.fillRect(me-5,Ee-5,F+10,Fe+10);let we=g.createLinearGradient(0,Ee,0,Ee+Fe);if(we.addColorStop(0,"#7f97a8"),we.addColorStop(1,"#25303a"),g.fillStyle=we,g.fillRect(me,Ee,F,Fe),g.fillStyle="#f7f5ef",g.fillRect(me+F/2-2,Ee,4,Fe),g.fillRect(me,Ee+Fe*.35,F,4),J<2&&q%2===0){g.fillStyle="rgba(40,44,50,.75)",g.fillRect(me-12,Ee+Fe-16,F+24,3);for(let Ce=0;Ce<9;Ce++)g.fillRect(me-12+Ce*(F+24)/8,Ee+Fe-16,2,22)}l()<.5&&(b.fillStyle=`hsl(${o(32,46)},${o(60,90)}%,${o(48,72)}%)`,b.fillRect(me,Ee,F,Fe),b.fillStyle="rgba(0,0,0,.55)",b.fillRect(me+F/2-2,Ee,4,Fe))}}}let y=m(g),E=m(b,1),_=new qe({map:y,roughness:.85,emissive:16777215,emissiveMap:E,emissiveIntensity:c?1.1:h==="aksam"?.22:0});_.onBeforeCompile=J=>{J.vertexShader=J.vertexShader.replace("#include <uv_vertex>",`#include <uv_vertex>
float sd=floor(fract(sin(dot(instanceMatrix[3].xz,vec2(12.9,78.2)))*43758.5)*3.);vec2 bu=abs(normal.y)>.5?vec2(.003,.999):vec2((uv.x*.98+.01+sd)/3.,uv.y);vMapUv=bu;vEmissiveMapUv=bu;`)};let k=[15787730,15258544,14267535,16052198,13621462,15123112,13209460,15721144].map(J=>new ue(J)),D=[11028782,10175017,12081720].map(J=>new ue(J)),z=[],O=[],B=(J,he,le,Te,ee,be,ye)=>{let q=[J,ye+ee/2,he,le,Te,ee,be],me=[J,ye+ee,he,le,Te*1.07,Math.min(2.6,be*.22),be*1.07];q.c=k[Math.floor(l()*8)],me.c=D[Math.floor(l()*3)],z.push(q),O.push(me)};for(let J=0;J<t.L;J+=9.5)for(let he=0;he<7;he++){if(l()<.16+he*.05)continue;t.at(J+o(-2,2),0,f);let le=1-(v+15+he*17+o(0,6))/Math.hypot(f.x,f.z),Te=f.x*le,ee=f.z*le;if(t.near(Te,ee)[0]<v+12||s(Te,ee,t.near(Te,ee)[1]))continue;let ye=o(8,12),q=o(8,11),me=o(7,14+Math.min(he,3)*2);B(Te,ee,Math.atan2(Te,ee)+Math.round(l())*Math.PI+o(-.12,.12),ye,me+4,q,r(Te,ee)-4)}let G=1010,$=[],H=[],W=[],j=260,re=new ue(c?725528:h==="aksam"?5067318:5005878).lerp(u,.32),ne=J=>46+92*x(Math.cos(J)*5+20,Math.sin(J)*5+20);for(let J=0;J<=j;J++){let he=J/j*Math.PI*2,le=ne(he);if([[0,-12],[16,2],[130,le*.62],[270,le],[470,le*.5]].forEach(([Te,ee])=>{$.push(Math.cos(he)*(G+Te),ee,Math.sin(he)*(G+Te));let be=.82+.36*x(J*.7,Te*.05);H.push(re.r*be,re.g*be,re.b*be)}),J<j)for(let Te=0;Te<4;Te++){let ee=J*5+Te;W.push(ee,ee+1,ee+5,ee+1,ee+6,ee+5)}}let ge=new rt;ge.setAttribute("position",new Le($,3)),ge.setAttribute("color",new Le(H,3)),ge.setIndex(W),ge.computeVertexNormals(),e.add(new ze(ge,new qe({vertexColors:!0,roughness:1,side:wt})));for(let J=0;J<620;J++){let he=o(0,6.283),le=14+Math.pow(l(),1.4)*235,Te=ne(he),ee=le<16?0:le<130?2+(Te*.62-2)*(le-16)/114:Te*.62+Te*.38*(le-130)/140,be=o(12,24),ye=o(9,24);B(Math.cos(he)*(G+le),Math.sin(he)*(G+le),Math.PI/2-he,be,ye+6,o(11,17),ee-6)}n(new ut(1,1,1),_,z),n(Yh(1,1,1),new qe({color:16777215,roughness:.85,side:wt}),O,0);let Ae=(J,he,le,Te)=>new Pi(J,20,10,0,6.2832,0,Math.PI/2).translate(he,le,Te),ae=[],X=[];ae.push(Nt(30,13,30,0,6.5,0),Nt(22,6,22,0,16,0),new zt(10.6,10.6,5,24).translate(0,20,0),Nt(30,8,20,0,4,26)),X.push(Ae(10.8,0,22,0));for(let[J,he]of[[1,1],[1,-1],[-1,1],[-1,-1]]){X.push(Ae(4.4,J*10.5,13,he*10.5),new ba(1.55,9,12).translate(J*17.5,49,he*17.5)),ae.push(new zt(1.15,1.45,45,12).translate(J*17.5,22,he*17.5));for(let le of[27,36])ae.push(new zt(2.1,1.5,1.4,12).translate(J*17.5,le,he*17.5))}for(let[J,he]of[[1,0],[-1,0],[0,1],[0,-1]])X.push(Ae(7.6,J*8,15,he*8));let xe=[hi(ae),hi(X)],ie=[new qe({color:14275268,roughness:.85,emissive:c?16757854:0,emissiveIntensity:.5}),new qe({color:7767439,roughness:.5,metalness:.45,emissive:c?5930400:0,emissiveIntensity:.25})],de=[];for(let J of[.09,.37,.63,.86]){t.at(t.L*J,0,f);let he=1-78/Math.hypot(f.x,f.z),le=f.x*he,Te=f.z*he;t.near(le,Te)[0]>45&&de.push([le,r(le,Te)-1,Te,Math.atan2(le,Te),1])}for(let J of[.6,1.9,3.3,4.9])de.push([Math.cos(J)*(G+175),ne(J)*.74-4,Math.sin(J)*(G+175),Math.PI/2-J,1.55]);xe.forEach((J,he)=>n(J,ie[he],de));let A=new xt,T=new qe({color:11121080,metalness:.35,roughness:.5,emissive:c?9380928:0,emissiveIntensity:.16}),N=t.L*.22;t.at(N,0,f);let U=Math.hypot(f.x,f.z),S=Math.atan2(f.z,f.x),w=58,M=U+34,L=G-8,C=[];C.push(Nt(G+150-U+190,3,26,(G+150+U-190)/2,w,0));for(let J of[M,L])for(let he of[13.5,-13.5])C.push(Nt(6.5,132,5,J,54,he));for(let J of[M,L])for(let he of[w-6,88,116])C.push(Nt(5,5,24,J,he,0));for(let J=U-180;J<U-24;J+=44)for(let he of[9,-9])C.push(Nt(4,w+30,4,J,w/2-15,he));let Y=J=>{let he=(J-M)/(L-M);return w+5+(119-w-5)*(2*he-1)**2};for(let J of[13.5,-13.5]){let he=[new R(M-150,w,J)];for(let le=0;le<=40;le++){let Te=M+(L-M)*le/40;he.push(new R(Te,Y(Te),J))}he.push(new R(L+140,w,J)),C.push(new ms(new fa(he,!1,"catmullrom",.1),90,.75,5))}for(let J=1;J<48;J++){let he=M+(L-M)*J/48,le=Y(he);for(let Te of[13.5,-13.5])C.push(Nt(.35,le-w,.35,he,(le+w)/2,Te))}let I=new ze(hi(C),T);if(I.castShadow=!0,A.add(I),c){let J=[];for(let he=0;he<=90;he++){let le=M+(L-M)*he/90;for(let Te of[13.6,-13.6])J.push(Nt(1.1,1.1,1.1,le,Y(le)+.8,Te),Nt(1.3,.7,.5,le,w+1.6,Te))}A.add(new ze(hi(J),new gt({color:new ue(3.2,.5,.9)})))}A.rotation.y=-S,e.add(A),t.at(t.L*.52,0,f);{let J=1+95/Math.hypot(f.x,f.z),he=new xt,le=new qe({color:15722456,roughness:.85,emissive:c?16758888:0,emissiveIntensity:.55});he.add(new ze(new zt(17,20,5,28),new qe({color:9275e3,roughness:1})),new ze(hi([Nt(17,7,11,-3,5.5,0),Nt(8,19,8,6,11,0),new zt(3.4,3.6,5,16).translate(6,23,0)]),le),new ze(hi([Yh(17.8,3,11.8,9).translate(-3,0,0),new ba(4.3,4,16).translate(6,27.4,0),new zt(.15,.15,7,6).translate(6,32,0)]),new qe({color:6122098,metalness:.3,roughness:.5,side:wt}))),he.position.set(f.x*J,-9,f.z*J),he.rotation.y=-Math.atan2(f.z,f.x),e.add(he)}let Q=un(hi([(()=>{let J=new Rn;return J.moveTo(-26,-4.6),J.lineTo(20,-4.6),J.quadraticCurveTo(27,-3,31,0),J.quadraticCurveTo(27,3,20,4.6),J.lineTo(-26,4.6),J.quadraticCurveTo(-30,0,-26,-4.6),new jn(J,{depth:3.4,bevelEnabled:!1}).rotateX(-Math.PI/2)})()]),2304045),Z=un(hi([Nt(47,3,8.6,-2,4.9,0),Nt(38,2.7,7.8,-3,7.8,0),Nt(7,2.6,6,13,10.4,0)]),15987178),ce=un(hi([Nt(45,1.1,8.75,-2,5.2,0),Nt(36,1,7.95,-3,8,0)]),c?16766346:3490381),_e=un(new zt(1.5,1.7,6,14).translate(-4,12,0).toNonIndexed(),15251758),ve=un(new zt(1.6,1.6,1.3,14).translate(-4,15.2,0).toNonIndexed(),1382427);[_e,ve].forEach(J=>J.deleteAttribute("uv"));let Pe=hn([Q,Z,_e,ve]),Oe=new qe({vertexColors:!0,roughness:.6}),He=new gt({vertexColors:!0,color:c?new ue(1.8,1.8,1.8):16777215}),je=(()=>{let J=p(256,64),he=J.createLinearGradient(0,0,256,0);return he.addColorStop(0,"rgba(255,255,255,0)"),he.addColorStop(1,"rgba(255,255,255,.75)"),J.fillStyle=he,J.beginPath(),J.moveTo(256,24),J.lineTo(0,4),J.lineTo(0,60),J.lineTo(256,40),J.fill(),new gt({map:m(J),transparent:!0,depthWrite:!1,opacity:c?.25:.7})})(),De=[];for(let J=0;J<7;J++){let he=new xt;he.add(new ze(Pe,Oe),new ze(ce,He));let le=new ze(new Mt(90,18).rotateX(-Math.PI/2),je);le.position.set(-68,1.5,0),he.add(le),e.add(he),De.push([he,760+J%3*80,J*.9,(J%2?1:-1)*o(5,8)])}d.push(J=>{for(let[he,le,Te,ee]of De){let be=Te+ee*J/le;he.position.set(Math.cos(be)*le,-10.6+Math.sin(J*.7+Te)*.25,Math.sin(be)*le),he.rotation.y=-be-Math.PI/2*Math.sign(ee)}});let Ke=[];for(let J=0;J<t.L;J+=34){t.at(J,0,f);let he=Math.hypot(f.x,f.z),le=1;t.at(J,v+1.5,f),Math.hypot(f.x,f.z)<he&&(le=-1,t.at(J,-v-1.5,f)),Ke.push([f.x,f.y-.3,f.z,t.yaw+(le>0?Math.PI:0),1])}if(n(hi([new zt(.06,.11,6.4,8).translate(0,3.2,0),Nt(1.7,.07,.09,-.8,6.35,0)]),new qe({color:2896440,metalness:.6,roughness:.45}),Ke),n(Nt(.6,.1,.24,-1.5,6.29,0),new gt({color:c?new ue(4,3.3,2.3):13159632}),Ke,0),c){let J=p(128,128),he=J.createRadialGradient(64,64,0,64,64,64);he.addColorStop(0,"rgba(255,220,165,.5)"),he.addColorStop(1,"rgba(255,190,120,0)"),J.fillStyle=he,J.fillRect(0,0,128,128),n(new Mt(1,1).rotateX(-Math.PI/2),new gt({map:m(J),transparent:!0,blending:xr,depthWrite:!1,opacity:.55}),Ke.map(le=>[le[0]-Math.cos(le[3])*2.4,le[1]+.36,le[2]+Math.sin(le[3])*2.4,0,17,1,17]),0).renderOrder=3}}function hp(a){let{g:e,Y:t,H:i,inst:n,ray:r,rr:s,rnd:o,nt:l,saat:c,up:h,noise:u,fbm:d,DK:p,scene:m}=a,x=new R,f=i.w/2,v=[[[1,0],[.86,.12],[.66,.34],[.5,.56],[.38,.72],[.31,.79]],[[1,0],[.8,.16],[.63,.42],[.46,.68],[.27,.88],[.05,1]],[[1,0],[.9,.1],[.78,.3],[.66,.5],[.52,.66],[.42,.76]]],g=[[.3,.77],[.56,.8],[.53,.86],[.3,.94],[.02,1]],b=new qe({map:p.kaya,vertexColors:!0,roughness:1}),y=v.map((W,j)=>{let re=[[W,0]];return j!==1&&re.push([g,1]),hn(re.map(([ne,ge])=>{let Ae=new va(new ma(ne.map(ie=>new fe(ie[0],ie[1]))).getPoints(ge?9:16),18),ae=Ae.attributes.position,X=[],xe=Ae.attributes.uv;for(let ie=0;ie<ae.count;ie++){let de=ae.getX(ie),A=ae.getY(ie),T=ae.getZ(ie),N=Math.atan2(T,de),U=1+(u(Math.cos(N)*2.2+j*9+9,Math.sin(N)*2.2+A*4+9)-.5)*(ge?.28:.42)+(ge?0:.06*Math.sin(N*7+j));ae.setXYZ(ie,de*U,A,T*U);let S=.9+.16*Math.sin(A*34+j)+.14*(u(N*3+9,A*9)-.5),w=ge?[.62,.47,.38]:[2.5-A*.25,2.05-A*.2,1.62-A*.1];X.push(w[0]*S,w[1]*S,w[2]*S),xe.setXY(ie,xe.getX(ie)*3,A*2.2)}return Ae.setAttribute("color",new Le(X,3)),Ae.computeVertexNormals(),Ae}))}),E=[[],[],[]],_=[],k=(W,j,re)=>{let ne=t.near(W,j)[0],ge=re*s(.24,.36);if(ne<f+5+ge)return;let Ae=Math.floor(o()*3),ae=r(W,j)-1.2;if(E[Ae].push([W,ae,j,s(0,6.28),ge,re,ge]),re>9&&ne<90){for(let X=0;X<3;X++)if(o()<.6){let xe=s(0,6.28),ie=s(.18,.5),de=ge*(.92-ie*.85);_.push([W+Math.cos(xe)*de,ae+re*ie,j+Math.sin(xe)*de,-xe,.8,s(1,1.7),s(.7,1.2)])}}};for(let W=0;W<t.L;W+=24){if(o()<.3)continue;let j=o()<.5?1:-1,re=f+10+Math.pow(o(),1.6)*70;for(let ne=0,ge=2+o()*6;ne<ge;ne++)t.at(W+s(-14,14),j*(re+s(-8,14)),x),k(x.x,x.z,s(5,13+re*.16))}for(let W=0;W<520;W++){let j=s(-820,820),re=s(-860,860);d(j*.008+3,re*.008)>.47&&k(j,re,s(9,34))}E.forEach((W,j)=>n(y[j],b,W)),n(new ut(1,1,1),new qe({color:1511693,roughness:1}),_,0);{let W=y[0].clone(),j=new ze(W,b);j.scale.set(92,118,78),j.position.set(0,r(0,0)-14,0),e.add(j);let re=[];for(let ne=0;ne<90;ne++){let ge=s(0,6.28),Ae=s(.12,.6),ae=1-Ae*.82;re.push([Math.cos(ge)*ae*92,r(0,0)-14+118*Ae,Math.sin(ge)*ae*78,-ge,5,s(2.4,4.4),s(2,3.4)])}n(new ut(1,1,1),new gt({color:l?new ue(1.5,.95,.45):2759957}),re,0)}let D=[[.02,-1],[.17,-.98],[.3,-.86],[.62,-.45],[.9,-.02],[1,.34],[.93,.66],[.7,.9],[.36,1.03],[.02,1.06]],z=[[14169131,16171829],[2060228,16052710],[15234090,8007567],[3120471,16176476],[13055338,16248802],[2374543,15764526]],O=new qe({vertexColors:!0,roughness:.7,side:wt,emissive:l?16756832:c==="aksam"?4202506:0,emissiveIntensity:l?1.5:.5}),B=new qe({color:7030054,roughness:1}),G=hi([Nt(.17,.13,.17,0,-1.33,0),...[[1,1],[1,-1],[-1,1],[-1,-1]].map(([W,j])=>Nt(.007,.3,.007,W*.08,-1.13,j*.08))]),$=[];l&&(O.onBeforeCompile=W=>{W.fragmentShader=W.fragmentShader.replace("#include <emissivemap_fragment>","totalEmissiveRadiance*=vColor.rgb;")});let H=z.map(([W,j],re)=>{let ne=new va(new ma(D.map(xe=>new fe(...xe))).getPoints(24),24).toNonIndexed(),ge=ne.attributes.position,Ae=new Float32Array(ge.count*3),ae=new ue(W),X=new ue(j);for(let xe=0;xe<ge.count;xe+=3){let ie=(ge.getX(xe)+ge.getX(xe+1)+ge.getX(xe+2))/3,de=(ge.getY(xe)+ge.getY(xe+1)+ge.getY(xe+2))/3,A=(ge.getZ(xe)+ge.getZ(xe+1)+ge.getZ(xe+2))/3,T=Math.floor((Math.atan2(A,ie)/6.2832+.5)*24),N=re%3===1?(T+Math.floor((de+1)*5))%2:re%3===2?de>.1&&de<.55||T%4===0?1:0:(T>>1)%2;for(let U=0;U<3;U++)(N?X:ae).toArray(Ae,(xe+U)*3)}return ne.setAttribute("color",new Et(Ae,3)),ne.computeVertexNormals(),ne});for(let W=0;W<26;W++){let j=new xt,re=s(8.5,11.5),ne=s(0,6.28),ge=W<14?0:s(500,1100);if(j.add(new ze(H[W%6],O),new ze(G,B)),l||c==="aksam"){let Ae=new ze(new ba(.05,.22,8).translate(0,-.98,0),new gt({color:new ue(4,2,.5)}));j.add(Ae)}j.scale.setScalar(re),ge?j.position.set(Math.cos(ne)*ge,s(90,260),Math.sin(ne)*ge):(t.at(t.L*W/14+s(-40,40),(o()<.5?1:-1)*s(38,120),x),j.position.set(x.x,r(x.x,x.z)+s(34,105),x.z)),j.rotation.y=s(0,6),e.add(j),$.push([j,j.position.clone(),s(0,6)])}h.push(W=>{for(let[j,re,ne]of $)j.position.set(re.x+Math.sin(W*.03+ne)*14,re.y+Math.sin(W*.11+ne)*5,re.z+Math.cos(W*.026+ne)*14)})}function up(a){var xe;let{g:e,Y:t,H:i,inst:n,ray:r,rr:s,rnd:o,nt:l,saat:c,hor:h,hava:u,cv:d,tx:p,fbm:m,DK:x}=a,f=new R,v=i.w/2,g=d(512,256),b=d(512,256);b.fillStyle="#000",b.fillRect(0,0,512,256);for(let ie=0;ie<256;ie+=16)g.fillStyle=`hsl(${s(22,30)},${s(30,42)}%,${s(26,38)}%)`,g.fillRect(0,ie,512,16),g.fillStyle="rgba(0,0,0,.4)",g.fillRect(0,ie+14,512,2);(xe=x.kaya)!=null&&xe.image&&g.drawImage(x.kaya.image,0,0,512,160,0,190,512,66);for(let ie of[60,190,330,440])g.fillStyle="#efe9da",g.fillRect(ie-5,65,58,74),g.fillStyle="#20282c",g.fillRect(ie,70,48,64),g.fillStyle="#efe9da",g.fillRect(ie+22,70,4,64),g.fillRect(ie,98,48,4),o()<.8&&(b.fillStyle="#ffc266",b.fillRect(ie,70,48,64));let y=new qe({map:p(g),roughness:.95,emissive:16777215,emissiveMap:p(b),emissiveIntensity:l?1.4:u==="sis"?.5:c==="aksam"?.3:0}),E=[],_=[],k=[],D=[8210995,6185318,9067068,5200478].map(ie=>new ue(ie)),z=(ie,de,A)=>{let T=s(8,12),N=s(6.5,8.5),U=s(4.6,6.2),S=r(ie,de)-1.1;E.push([ie,S+U/2,de,A,T,U,N]);let w=[ie,S+U-.05,de,A,T*1.16,s(2.4,3.2),N*1.22];w.c=D[Math.floor(o()*4)],_.push(w),k.push([ie+Math.cos(A)*T*.28,S+U+2.1,de-Math.sin(A)*T*.28,A,.8,2.6,.8])};for(let ie=30;ie<t.L;ie+=s(46,120)){let de=o()<.5?1:-1,A=1+o()*4;for(let T=0;T<A;T++)t.at(ie+T*17+s(-3,3),de*(v+s(15,30)+T%2*14),f),t.near(f.x,f.z)[0]>v+11&&z(f.x,f.z,t.yaw+Math.PI/2+s(-.35,.35))}for(let ie=0;ie<110;ie++){let de=s(-620,620),A=s(-660,660);t.near(de,A)[0]>40&&m(de*.01,A*.01)>.5&&z(de,A,s(0,6))}n(new ut(1,1,1),y,E),n(Yh(1,1,1),new qe({color:16777215,roughness:.7,metalness:.25,side:wt}),_),n(new ut(1,1,1),new qe({color:9209468,roughness:1}),k);let O=(ie,de,A,T,N,U,S)=>new Pi(ie,9,7).scale(N,U,S).translate(de,A,T),B=(ie,de,A,T)=>Nt(T,A,T,ie,A/2,de),G=ie=>hn([un(hi([O(1,0,1.12,0,.38,.42,.92),O(1,0,1.38,.98,.2,.24,.34),Nt(.24,.4,.4,0,1.3,.8)]),ie[0]),un(hi([O(1,.12,1.22,.1,.3,.33,.36),O(1,-.1,1.16,-.45,.32,.35,.28),O(1,0,1.32,1.22,.14,.14,.13)]),ie[1]),un(hi([B(.24,.55,.85,.13),B(-.24,.55,.85,.13),B(.24,-.6,.85,.13),B(-.24,-.6,.85,.13),Nt(.44,.06,.06,0,1.6,.92)]),ie[2])]),$=hn([un(hi([O(1,0,.62,0,.33,.31,.5)]),15327954),un(hi([O(1,0,.78,.55,.13,.16,.2),B(.14,.28,.42,.08),B(-.14,.28,.42,.08),B(.14,-.28,.42,.08),B(-.14,-.28,.42,.08)]),2893603)]),H=new qe({vertexColors:!0,roughness:.95}),W=[[],[],[]];for(let ie=10;ie<t.L;ie+=s(26,80)){let de=o()<.5?1:-1,A=Math.floor(o()*3),T=A===2?5+o()*7:1+o()*4,N=v+s(8,34);for(let U=0;U<T;U++)t.at(ie+s(-9,9),de*(N+s(-3,9)),f),t.near(f.x,f.z)[0]>v+5&&W[A].push([f.x,r(f.x,f.z)-.03,f.z,s(0,6.28),s(.92,1.12)])}n(G([15789026,2038810,2762018]),H,W[0]),n(G([9064232,7618591,3810325]),H,W[1]),n($,H,W[2]);let j=[],re=[],ne=!1,ge=0;for(let ie of[1,-1])for(let de=0;de<t.L;de+=2.6){if(--ge<0&&(ne=!ne,ge=Math.floor(ne?s(18,50):s(12,46))),!ne||Math.abs(t.K[Math.floor(de/t.d)%t.N])>.003)continue;t.at(de,ie*(v+3.7),f);let A=Math.max(r(f.x,f.z),f.y-.75),T=t.yaw;j.push([f.x,A+.45,f.z,T,.13,1.35,.13]);for(let N of[.45,.85])re.push([f.x+Math.sin(T)*1.3,A+N,f.z+Math.cos(T)*1.3,T,.06,.11,2.75])}let Ae=new qe({color:8085832,roughness:1});n(new ut(1,1,1),Ae,j),n(new ut(1,1,1),Ae,re);let ae=d(256,128);for(let ie=0;ie<26;ie++){let de=s(50,206),A=s(48,84),T=s(18,46),N=ae.createRadialGradient(de,A,0,de,A,T);N.addColorStop(0,"rgba(255,255,255,.22)"),N.addColorStop(1,"rgba(255,255,255,0)"),ae.fillStyle=N,ae.fillRect(0,0,256,128)}let X=new ss({map:p(ae),color:h.clone().lerp(new ue(1,1,1),l?.02:.35),transparent:!0,depthWrite:!1,opacity:l?.4:.8,fog:!1});for(let ie=0;ie<44;ie++){let de=s(0,6.28),A=ie<16?s(120,330):s(640,1150),T=new Do(X),N=s(140,330);T.scale.set(N,N*.32,1),T.position.set(Math.cos(de)*A,s(26,95),Math.sin(de)*A),T.renderOrder=4,e.add(T)}}var dp="if(projectionMatrix[2][3]<-.5){float kb=projectionMatrix[3][0],kc=projectionMatrix[3][1],kz=clamp(KZ-4.,0.,150.);gl_Position.x+=projectionMatrix[0][0]*kz*kz*(kb+kc*kz)-kb;gl_Position.y-=kc;}";Qe.project_vertex+=`
`+dp.replace("KZ","-mvPosition.z");var al=7,At=()=>(al=al*16807%2147483647,al/2147483647),Ie=(a,e)=>a+(e-a)*At(),Ji=(a,e)=>{let t=document.createElement("canvas");return t.width=a,t.height=e,t.getContext("2d")},dn=(a,e=1,t=0)=>{let i=new _i(a.canvas);return i.anisotropy=8,e&&(i.colorSpace=Bt),t&&(i.wrapS=i.wrapT=En),i},nl=(a,e)=>{let t=Math.sin(a*127.1+e*311.7)*43758.5453;return t-Math.floor(t)},wr=(a,e)=>{let t=Math.floor(a),i=Math.floor(e),n=a-t,r=e-i,s=n*n*(3-2*n),o=r*r*(3-2*r);return(nl(t,i)*(1-s)+nl(t+1,i)*s)*(1-o)+(nl(t,i+1)*(1-s)+nl(t+1,i+1)*s)*o},Xn=(a,e)=>wr(a,e)*.5+wr(a*2.1,e*2.1)*.27+wr(a*4.3,e*4.3)*.14+wr(a*9,e*9)*.09,Ss=Mi.smoothstep,Si={};async function pp(a,e,t,i){let n=e.ad==="Tokyo",r=!!e.den,s=e.tip==="kapa",o=e.ad==="Kar geçidi"||t==="kar"&&!n&&!r&&!s,l=["asfn",o?"karz":"asf"];i!=="gece"&&l.push(t!=="acik"?"g_bulut":i==="aksam"?"g_aksam2":"g_gunduz"),n||l.push(...o?["fidk","kaya"]:r||s?["kuru","yes","kaya","ada","fidan","otk"]:["orm","yes","kaya","camb","fidan","jak",i==="aksam"&&!e.tip?"otk":"ot"]);let c=new jo;await Promise.all(l.filter(h=>!Si[h]).map(async h=>{let u;for(let d=0;!u;d++)try{u=await c.loadAsync(a+h+".webp")}catch{if(d>3)throw new Error("Görsel açılamadı: "+h);await new Promise(m=>setTimeout(m,200*(d+1)))}u.anisotropy=8,(!/n$/.test(h)||h==="fidan")&&(u.colorSpace=Bt),h[1]==="_"?(u.generateMipmaps=!1,u.minFilter=Wi,u.wrapS=En):u.wrapS=u.wrapT=En,Si[h]=u}))}function Qg(a){let e=Ji(64,1),t=a.image;e.drawImage(t,0,t.height*.915,t.width,t.height*.03,0,0,64,1);let i=e.getImageData(0,0,64,1).data,n=0,r=0,s=0;for(let o=0;o<256;o+=4)n+=i[o],r+=i[o+1],s+=i[o+2];return new ue().setRGB(n/16320,r/16320,s/16320,Bt)}var ti={tokyo:{ad:"Tokyo",alt:"Neon sokaklar",w:14,lanes:4,seed:11,R:430,hill:0,saat:"gece",hava:"yagmur"},orman:{ad:"Orman yolu",alt:"Çamların arasında",w:9,lanes:2,seed:23,R:470,hill:16,saat:"aksam",hava:"acik"},sahil:{ad:"Ege sahili",alt:"Deniz kenarı",w:9.5,lanes:2,seed:37,R:520,hill:6,saat:"gunduz",hava:"acik",den:1},kar:{ad:"Kar geçidi",alt:"Dağ yolu",w:9,lanes:2,seed:51,R:450,hill:20,saat:"gunduz",hava:"kar"},bogaz:{ad:"İstanbul Boğazı",alt:"Köprü ve vapurlar",w:10,lanes:2,seed:61,R:500,hill:4,saat:"aksam",hava:"acik",den:1,tip:"bogaz"},kapadokya:{ad:"Kapadokya",alt:"Peri bacaları, balonlar",w:9,lanes:2,seed:73,R:480,hill:10,saat:"gunduz",hava:"acik",tip:"kapa"},yayla:{ad:"Karadeniz yaylası",alt:"Yeşil yamaçlar",w:8.6,lanes:2,seed:87,R:460,hill:24,saat:"gunduz",hava:"bulut",tip:"yayla"}},Ts={gunduz:"Gündüz",aksam:"Gün batımı",gece:"Gece"};function e0(a){al=a.seed*7919;let e=13,t=[];for(let v=0;v<e;v++){let g=v/e*Math.PI*2,b=a.R*Ie(.72,1.28);t.push(new R(Math.cos(g)*b,0,Math.sin(g)*b*1.12))}let i=new fa(t,!0,"catmullrom",.5);i.arcLengthDivisions=1200;let n=i.getLength(),r=Math.round(n/2.5),s=[],o=[],l=[];for(let v=0;v<r;v++){let g=v/r,b=i.getPointAt(g),y=g*Math.PI*2;b.y=a.hill*(.5*Math.sin(y*2+1)+.3*Math.sin(y*5)+.2*Math.sin(y*3+2)),s.push(b),o.push(i.getTangentAt(g))}for(let v=0;v<r;v++){let g=o[v],b=o[(v+1)%r];l.push(Math.asin(Mi.clamp(g.z*b.x-g.x*b.z,-1,1))/(n/r))}let c=l.map((v,g)=>{let b=0;for(let y=-4;y<=4;y++)b+=l[(g+y+r)%r];return b/9}),h={L:n,N:r,P:s,Tn:o,K:c,W:a.w,d:n/r,yaw:0,k:0,pitch:0};h.at=(v,g=0,b=new R)=>{v=(v%n+n)%n;let y=v/h.d,E=Math.floor(y)%r,_=(E+1)%r,k=y-Math.floor(y),D=s[E],z=s[_],O=o[E],B=o[_],G=O.x+(B.x-O.x)*k,$=O.z+(B.z-O.z)*k;return b.set(D.x+(z.x-D.x)*k-$*g,D.y+(z.y-D.y)*k,D.z+(z.z-D.z)*k+G*g),h.yaw=Math.atan2(G,$),h.k=c[E],h.pitch=Math.atan2(z.y-D.y,h.d),b};let u=420,d=6.2,p=u*d/2,m=new Int32Array(u*u).fill(-1),x=new Float32Array(u*u).fill(1e12),f=(v,g,b,y)=>{if(y<0)return;let E=(g+.5)*d-p,_=(b+.5)*d-p,k=(s[y].x-E)**2+(s[y].z-_)**2;k<x[v]&&(x[v]=k,m[v]=y)};s.forEach((v,g)=>{let b=Math.floor((v.x+p)/d),y=Math.floor((v.z+p)/d);for(let E=-1;E<2;E++)for(let _=-1;_<2;_++)f((y+_)*u+b+E,b+E,y+_,g)});for(let v=0;v<2;v++){for(let g=0;g<u;g++)for(let b=0;b<u;b++){let y=g*u+b;b&&f(y,b,g,m[y-1]),g&&(f(y,b,g,m[y-u]),b&&f(y,b,g,m[y-u-1]),b<u-1&&f(y,b,g,m[y-u+1]))}for(let g=u-1;g>=0;g--)for(let b=u-1;b>=0;b--){let y=g*u+b;b<u-1&&f(y,b,g,m[y+1]),g<u-1&&(f(y,b,g,m[y+u]),b&&f(y,b,g,m[y+u-1]),b<u-1&&f(y,b,g,m[y+u+1]))}}return h.near=(v,g)=>{let b=Math.max(0,Math.min(u-1,Math.floor((v+p)/d))),y=Math.max(0,Math.min(u-1,Math.floor((g+p)/d))),E=m[y*u+b],_=1e12,k=0;for(let D=-4;D<=4;D++){let z=(E+D+r)%r,O=(s[z].x-v)**2+(s[z].z-g)**2;O<_&&(_=O,k=z)}return[Math.sqrt(_),k]},h}function Tr(a,e,t,i,n,r=i){let s=[],o=[],l=[],c=new R;for(let u=0;u<=a.N;u++){let d=u*a.d;if(a.at(d,e,c),s.push(c.x,c.y+i,c.z),a.at(d,t,c),s.push(c.x,c.y+r,c.z),o.push(0,d/n,1,d/n),u<a.N){let p=u*2;l.push(p,p+1,p+2,p+1,p+3,p+2)}}let h=new rt;return h.setAttribute("position",new Le(s,3)),h.setAttribute("uv",new Le(o,2)),h.setIndex(l),h.computeVertexNormals(),h}function t0(a,e){var l;let n=Ji(1024,1024),r=Ji(1024,1024),s=c=>c/a.w*1024;n.fillStyle=e?"#8f979f":"#2b2d31",n.fillRect(0,0,1024,1024),r.fillStyle="#fff",r.fillRect(0,0,1024,1024);let o=(l=Si[e?"karz":"asf"])==null?void 0:l.image;if(o){for(let c=0;c<3;c++)for(let h=0;h<3;h++)n.drawImage(o,c*1024/3,h*1024/3,1024/3+1,1024/3+1);n.fillStyle=e?"rgba(226,232,240,.62)":"rgba(58,59,62,.38)",n.fillRect(0,0,1024,1024)}for(let c=0;c<26;c++){let h=At()*1024,u=At()*1024,d=Ie(60,220),p=n.createRadialGradient(h,u,0,h,u,d),m=e?90:At()<.5?20:120;p.addColorStop(0,`rgba(${m},${m},${m+3},.10)`),p.addColorStop(1,`rgba(${m},${m},${m+3},0)`),n.fillStyle=p,n.fillRect(0,0,1024,1024)}for(let c=0;c<a.lanes;c++)for(let h of[-.78,.78]){let u=(c+.5)/a.lanes*1024+s(h),d=n.createLinearGradient(u-34,0,u+34,0),p=e?"60,66,74":"12,13,15";d.addColorStop(0,`rgba(${p},0)`),d.addColorStop(.5,`rgba(${p},${e?.72:.26})`),d.addColorStop(1,`rgba(${p},0)`),n.fillStyle=d,n.fillRect(u-34,0,68,1024)}if(n.fillStyle=e?"rgba(255,255,255,.35)":"#dfe3e6",n.fillRect(s(.45),0,s(.14),1024),n.fillRect(1024-s(.59),0,s(.14),1024),a.lanes===2&&a.tek)n.fillStyle="#e2e6e8",e&&(n.globalAlpha=.4),n.fillRect(1024/2-s(.07),0,s(.14),1024*.42),n.globalAlpha=1;else if(a.lanes===2)n.fillStyle="#e2e6e8",e&&(n.globalAlpha=.4),n.fillRect(1024/2-s(.2),0,s(.12),1024),n.fillRect(1024/2+s(.08),0,s(.12),1024),n.globalAlpha=1;else for(let c=1;c<a.lanes;c++){let h=c/a.lanes*1024;n.fillStyle="#e8eaec",c===a.lanes/2?(n.fillRect(h-s(.17),0,s(.1),1024),n.fillRect(h+s(.07),0,s(.1),1024)):n.fillRect(h-s(.07),0,s(.14),1024*.42)}if(!e)for(let c=0;c<9e3;c++){let h=Ie(40,90);n.fillStyle=`rgba(${h},${h},${h},.5)`,n.fillRect(At()*1024,At()*1024,Ie(1,3),Ie(1,3))}for(let c=0;c<46;c++){let h=At()*1024,u=At()*1024,d=Ie(40,190),p=r.createRadialGradient(0,0,0,0,0,d);p.addColorStop(0,"rgba(30,30,30,.9)"),p.addColorStop(1,"rgba(30,30,30,0)"),r.save(),r.translate(h,u),r.scale(.5,1.6),r.fillStyle=p,r.fillRect(-d,-d,2*d,2*d),r.restore()}return[dn(n,1,1),dn(r,0,1)]}var Kh='"Yu Gothic","Noto Sans CJK JP",sans-serif';function fp(a,e,t,i,n){let r=e0(e),s=new xt,o=[];a.add(s);let l=e.ad==="Tokyo",c=!!e.den,h=e.tip==="bogaz",u=e.tip==="kapa",d=e.tip==="yayla",p=e.ad==="Kar geçidi",m=t==="yagmur",x=p||t==="kar"&&!l&&!c&&!u,f=i==="gece",v={gunduz:{t:3110088,h:12573938,s:16774111,i:3.1,a:1,e:46,z:215},aksam:{t:3496092,h:16758903,s:16756838,i:5.2,a:1.15,e:17,z:232},gece:{t:330004,h:l?3810384:1385276,s:10336511,i:l?.25:.55,a:l?.42:.34,e:42,z:200}}[i],g={acik:0,bulut:.45,yagmur:.62,sis:.75,kar:.6}[t],b=new ue(f?l?1841200:1120806:i==="aksam"?12032658:11187904),y=new ue(v.t).lerp(b,g),E=new ue(v.h).lerp(b,g),_=new R().setFromSphericalCoords(1,Mi.degToRad(90-v.e),Mi.degToRad(v.z)),k=Si[f?"":t!=="acik"?"g_bulut":i==="aksam"?"g_aksam2":"g_gunduz"],D=f?1:t==="sis"?.95:t!=="acik"?i==="aksam"?.55:.8:i==="aksam"?.62:1;if(k){let T=Qg(k);t!=="acik"&&T.lerp(b,.5),E.copy(T).multiplyScalar(D),i==="aksam"&&E.multiply(new ue(1.22,.82,.6))}let z=t==="acik"&&i==="aksam"?new R().setFromSphericalCoords(1,Mi.degToRad(85),Mi.degToRad(v.z)):_,O=k?new ze(new Pi(2600,48,24),new Zt({side:br,depthWrite:!1,fog:!1,uniforms:{m:{value:k},b:{value:E},s:{value:z},sc:{value:new ue(v.s)},q:{value:new R(Math.atan2(_.z,_.x),t!=="acik"?.467:i==="aksam"?.612:.595,D)},wr:{value:i==="aksam"?new R(1.22,.8,.56):new R(1,1,1)},g:{value:1-g},y:{value:t==="sis"?.5:t==="kar"?.22:.035}},vertexShader:"varying vec3 d;void main(){d=position;gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);}",fragmentShader:`varying vec3 d;uniform sampler2D m;uniform vec3 b,s,sc,q,wr;uniform float g,y;
void main(){vec3 v=normalize(d);float e=asin(clamp(v.y,-1.,1.))*57.29578;vec2 u=vec2((atan(v.z,v.x)-q.x)/6.2831853+q.y,1.-(90.-max(e,-2.))/93.6);
vec3 c=texture2D(m,u).rgb;c=mix(vec3(dot(c,vec3(.3,.6,.1))),c,.88);c=c*(.85+.9*c*c)*q.z;float k=max(dot(v,s),0.);
c*=mix(vec3(1.),wr,smoothstep(.75,.0,v.y));c+=sc*(pow(k,1800.)*26.+pow(k,220.)*1.6+pow(k,18.)*.16)*g;c=mix(b,c,smoothstep(-.012,y,v.y));gl_FragColor=vec4(c,1.);
#include <tonemapping_fragment>
#include <colorspace_fragment>
}`})):new ze(new Pi(2600,48,24),new Zt({side:br,depthWrite:!1,fog:!1,uniforms:{a:{value:y},b:{value:E},s:{value:_},sc:{value:new ue(v.s)},n:{value:f?1:0},c:{value:t==="acik"?.45:t==="bulut"?1:.9},g:{value:1-g}},vertexShader:"varying vec3 d;void main(){d=position;gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);}",fragmentShader:`varying vec3 d;uniform vec3 a,b,s,sc;uniform float n,c,g;
float h(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}
float N(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(h(i),h(i+vec2(1,0)),f.x),mix(h(i+vec2(0,1)),h(i+vec2(1,1)),f.x),f.y);}
float F(vec2 p){float v=0.,k=.5;for(int i=0;i<5;i++){v+=k*N(p);p=p*2.03+7.;k*=.5;}return v;}
void main(){vec3 v=normalize(d);float y=max(v.y,0.);vec3 k=mix(b,a,pow(clamp(y*1.6,0.,1.),.62));float m=max(dot(v,s),0.);
k+=sc*(pow(m,900.)*9.+pow(m,40.)*.35+pow(m,6.)*.16)*g*(n>.5?.35:1.);
if(v.y>.015){vec2 q=v.xz/(v.y+.09)*1.35;float f=F(q),w=smoothstep(.62-.28*c,.95-.2*c,f)*smoothstep(.015,.16,v.y);
vec3 cl=mix(mix(b,sc,.45)*1.05,b*.55,smoothstep(.45,.95,f));k=mix(k,n>.5?b*.7:cl,w*(n>.5?.5:.85)*c);
if(n>.5&&c<.6)k+=step(.9975,h(floor(v.xz/(v.y+.3)*260.)))*.8*(1.-w);}
gl_FragColor=vec4(k,1.);
#include <tonemapping_fragment>
#include <colorspace_fragment>
}`}));a.add(O),o.push((T,N)=>O.position.set(N.x,0,N.z)),a.fog=new Lo(E.clone().multiplyScalar(f?.75:.96),{acik:l?.0011:85e-5,bulut:.0012,yagmur:.0021,sis:.0085,kar:.0042}[t]),a.add(new Xo(E.clone().lerp(new ue(16777215),.35),new ue(l?2760752:x?12109008:4868660),v.a*(k?.55:1.25)));let B=new vr(v.s,v.i*(1-g*.82)),G=B.shadow.camera;B.castShadow=!0,B.shadow.mapSize.set(2048,2048),G.left=-62,G.right=62,G.top=62,G.bottom=-62,G.far=420,B.shadow.bias=-4e-4,B.shadow.normalBias=.05,a.add(B,B.target),o.push((T,N,U)=>{B.target.position.copy(U),B.position.copy(U).addScaledVector(_,190)});{let T=new An,N=new ze(new on(2500,24),new gt({color:l?657936:x?12963542:f?329482:3620908}));if(T.add(new ze(O.geometry,O.material)),N.rotation.x=-Math.PI/2,N.position.y=-3,T.add(N),l)for(let w=0;w<70;w++){let M=Ie(0,6.28),L=new ze(new ut(Ie(3,10),Ie(2,22),Ie(3,10)),new gt({color:new ue().setHSL([.92,.55,.08,.62,.75][w%5],.9,.55).multiplyScalar(Ie(1.5,5)*(f?1:.15))}));L.position.set(Math.cos(M)*60,Ie(3,34),Math.sin(M)*60),T.add(L)}let U=new Wn(n),S=U.fromScene(T,.02,.1,3e3);U.dispose(),T.traverse(w=>{var M,L;(M=w.geometry)==null||M.dispose(),(L=w.material)==null||L.dispose()}),a.environment=S.texture,a.userData.ort=S,a.environmentIntensity=f?l?.75:.5:i==="aksam"?1.05:.95}let $=(T,N,U)=>{let S=Si[T].clone();return S.repeat.set(N,U),S.needsUpdate=!0,S},[H,W]=t0(e,x),j=new ze(Tr(r,-e.w/2,e.w/2,0,e.w),new qe({map:H,roughnessMap:m?W:null,normalMap:Si.asfn?$("asfn",3,3):null,normalScale:new fe(m?.25:.8,m?.25:.8),roughness:m?.42:.88,metalness:m?.12:0,color:m?9409434:x?16777215:new ue(1.12,1.12,1.14),envMapIntensity:m?1.5:.8,transparent:m&&l,opacity:m&&l?.8:1}));j.receiveShadow=!0,j.renderOrder=1,s.add(j);let re=new et,ne=new Ri,ge=new R,Ae=new R,ae=new ki,X=new R,xe=(T,N)=>{let U=new Map;for(let S of T){let w=Math.floor(S[0]/N),M=Math.floor(S[2]/N),L=w+","+M;U.has(L)||U.set(L,[[],(w+.5)*N,(M+.5)*N]),U.get(L)[0].push(S)}return U.values()},ie=(T,N,U,S=1)=>{let w=new os(T,N,U.length);return U.forEach((M,L)=>{re.compose(Ae.set(M[0],M[1],M[2]),ne.setFromEuler(ae.set(0,M[3]||0,0)),ge.set(M[4]??1,M[5]??M[4]??1,M[6]??M[4]??1)),w.setMatrixAt(L,re),M.c&&w.setColorAt(L,M.c)}),w.castShadow=w.receiveShadow=!!S,w.frustumCulled=!1,s.add(w),w};l?de():A();function de(){let T=new xt;T.scale.y=-1,m&&s.add(T);let N=ee=>{if(m){let be=ee.clone();be.castShadow=be.receiveShadow=!1,T.add(be)}return ee},U=new ze(new on(1500,40),new qe({color:789521,roughness:.7}));U.rotation.x=-Math.PI/2,U.position.y=m?-200:-.12,s.add(U);let S=Ji(128,128);S.fillStyle="#45474e",S.fillRect(0,0,128,128),S.strokeStyle="#30323a",S.lineWidth=3,S.strokeRect(0,0,64,64),S.strokeRect(64,64,64,64);let w=dn(S,1,1);w.repeat.set(3,1);for(let ee of[1,-1]){let be=e.w/2*ee,ye=(e.w/2+6)*ee,q=new ze(Tr(r,Math.min(be,ye),Math.max(be,ye),.16,3),new qe({map:w,roughness:m?.32:.8}));q.receiveShadow=!0,s.add(q),s.add(new ze(Tr(r,be,be+.001,0,3,.16),new qe({color:9277591,side:wt})));for(let me of[.55,.9])s.add(new ze(Tr(r,ee*(e.w/2+.45),ee*(e.w/2+.45)+.001,me,4,me+.07),new qe({color:13225684,metalness:.6,roughness:.35,side:wt})))}let M=[0,1,2].map(ee=>{let be=Ji(512,512),ye=[10,8,14][ee],q=[16,12,18][ee];be.fillStyle="#000",be.fillRect(0,0,512,512);for(let me=0;me<ye;me++)for(let Ee=0;Ee<q;Ee++){if(At()<(ee===2?.42:.55))continue;let F=512/ye,Fe=512/q,we=At()<.7?Ie(32,48):At()<.6?Ie(195,215):Ie(300,335),Ce=me*F+F*.14,Be=Ee*Fe+Fe*.2,Ue=F*(ee===1?.8:.72),st=Fe*.55,Lt=Ie(.22,.95),ii=Ie(35,80),kt=Ie(50,74),ct=be.createLinearGradient(0,Be,0,Be+st);ct.addColorStop(0,`hsla(${we},${ii}%,${kt+12}%,${Lt})`),ct.addColorStop(1,`hsla(${we},${ii}%,${kt-26}%,${Lt*.8})`),be.fillStyle=ct,be.fillRect(Ce,Be,Ue,st),be.fillStyle="rgba(0,0,0,.5)",At()<.5&&be.fillRect(Ce,Be,Ue*Ie(.15,.4),st),At()<.35&&be.fillRect(Ce,Be,Ue,st*Ie(.2,.5)),be.fillStyle="#000",be.fillRect(Ce+Ue*.48,Be,2,st),be.fillRect(Ce,Be+st*.7,Ue,1.5)}return dn(be,1,1)}),L=[[],[],[]],C=[],Y=(ee,be,ye)=>r.near(ee,be)[0]>e.w/2+5+ye;for(let ee=0;ee<r.L;){let be=Ie(11,22);for(let ye of[1,-1])for(let q=0;q<3;q++){let me=Ie(12,20),Ee=e.w/2+6.4+me/2+q*24;r.at(ee+q*6,ye*Ee,X);let F=r.yaw;if(!Y(X.x,X.z,me*.45))continue;let Fe=q===0?Ie(11,34):q===1?Ie(26,70):Ie(48,130);L[Math.floor(At()*3)].push([X.x,Fe/2,X.z,F,me,Fe,be*.94]),q===0&&C.push([ee,ye,Fe,be])}ee+=be}L.forEach((ee,be)=>{let ye=new qe({color:[1776935,2302251,1448482][be],roughness:.55,metalness:.25,emissive:16777215,emissiveMap:M[be],emissiveIntensity:f?1.15:.05});f||ye.color.multiplyScalar(6),ye.onBeforeCompile=q=>{q.vertexShader=q.vertexShader.replace("#include <uv_vertex>",`#include <uv_vertex>
vec3 sc=vec3(length(instanceMatrix[0].xyz),length(instanceMatrix[1].xyz),length(instanceMatrix[2].xyz));vec2 bu=abs(normal.x)>.5?vec2(position.z*sc.z,position.y*sc.y):vec2(position.x*sc.x,position.y*sc.y);
float sd=fract(sin(dot(instanceMatrix[3].xz,vec2(12.9,78.2)))*43758.5);vEmissiveMapUv=abs(normal.y)>.5?vec2(0.):(bu/vec2(21.,37.)+floor(sd*vec2(9.,7.))/vec2(10.,16.));`)},N(ie(new ut(1,1,1),ye,ee))});let I=Ji(2048,1024);for(let ee=0;ee<8;ee++){let be=[350,24,200,42,205,0,300,160][ee],ye=ee%2*1024,q=(ee>>1)*256,me=[1,0,1,0,1,0,1,0][ee],Ee=I.createLinearGradient(0,q+70,0,q+256);I.save(),I.beginPath(),I.rect(ye,q,1024,256),I.clip(),Ee.addColorStop(0,me?"#cfe0ea":"#e8b878"),Ee.addColorStop(.55,me?"#8fa3b0":"#a8713a"),Ee.addColorStop(1,"#2a1c14"),I.fillStyle=Ee,I.fillRect(ye,q+60,1024,196);for(let we=0;we<3;we++){let Ce=q+118+we*34;I.fillStyle="rgba(30,20,14,.55)",I.fillRect(ye,Ce+22,1024,4);for(let Be=ye+6;Be<ye+1020;){let Ue=Ie(7,20),st=Ie(10,21);I.fillStyle=`hsla(${Ie(0,360)},${Ie(25,70)}%,${Ie(28,62)}%,.8)`,I.fillRect(Be,Ce+22-st,Ue,st),Be+=Ue+Ie(1,5)}}for(let we=0;we<7;we++){let Ce=ye+Ie(20,1e3),Be=Ie(.85,1.1);I.fillStyle=`rgba(12,9,12,${Ie(.7,.95)})`,I.beginPath(),I.ellipse(Ce,q+142,8*Be,10*Be,0,0,7),I.fill(),I.beginPath(),I.roundRect(Ce-16*Be,q+153,32*Be,110,11),I.fill()}for(let we=0;we<5;we++)I.fillStyle="rgba(255,250,235,.9)",I.fillRect(ye+90+we*205,q+72,70,5);I.fillStyle="#0c0d11";for(let we=0;we<=6;we++)I.fillRect(ye+we*170-4,q+60,8,196);I.fillRect(ye,q+238,1024,18),I.fillStyle="rgba(255,255,255,.05)";for(let we=0;we<6;we++)I.beginPath(),I.moveTo(ye+we*170+40,q+60),I.lineTo(ye+we*170+90,q+60),I.lineTo(ye+we*170+40,q+256),I.lineTo(ye+we*170-10,q+256),I.fill();let F=I.createLinearGradient(0,q,0,q+62);F.addColorStop(0,`hsl(${be},80%,44%)`),F.addColorStop(1,`hsl(${be},85%,30%)`),I.fillStyle=F,I.fillRect(ye,q,1024,62),I.fillStyle=`hsl(${be},90%,72%)`,I.fillRect(ye,q+58,1024,4),I.fillStyle="#fff",I.font="800 46px "+Kh,I.textAlign="center",I.textBaseline="middle";let Fe=["ラーメン","居酒屋","コンビニ","喫茶店","薬局","焼肉","カラオケ","本屋"][ee];I.fillText(Fe,ye+300,q+32),I.font="700 26px Arial",I.fillText(["RAMEN 24H","IZAKAYA","MART 24","COFFEE","DRUG STORE","YAKINIKU","KARAOKE","BOOKS"][ee],ye+740,q+33),I.restore()}let Q=ee=>r.yaw+(ee>0?Math.PI/2:-Math.PI/2),Z=e.w/2+6.4,ce=new gt({map:dn(I),color:f?16777215:10068136});ce.onBeforeCompile=ee=>{ee.vertexShader=ee.vertexShader.replace("#include <uv_vertex>",`#include <uv_vertex>
float sd=floor(fract(sin(dot(instanceMatrix[3].xz,vec2(12.9,78.2)))*43758.5)*8.);vMapUv=vec2((uv.x+mod(sd,2.))/2.,1.-(1.-uv.y+floor(sd/2.))/4.);`)},N(ie(new Mt(1,1),ce,C.map(ee=>(r.at(ee[0],ee[1]*(Z-.06),X),[X.x,2.16,X.z,Q(ee[1]),ee[3]*.92,4,1])),0));let _e=["東京","ラーメン","カラオケ","ホテル","寿司","居酒屋","薬","ゲーム","銀座","焼肉","渋谷","喫茶"],ve=Ji(1536,512);_e.forEach((ee,be)=>{let ye=[345,190,48,320,12,210,130,280,50,0,175,30][be],q=be*128,me=be%3===0,Ee=ee.length,F=Math.min(100,470/Ee);ve.fillStyle="#0a0a12",ve.fillRect(q,0,128,512),ve.fillStyle=me?`hsl(${ye},90%,46%)`:"#0d0d16",ve.fillRect(q+6,6,116,500),ve.strokeStyle=`hsl(${ye},100%,65%)`,ve.lineWidth=7,ve.strokeRect(q+9,9,110,494),ve.fillStyle=me?"#fff":`hsl(${ye},100%,70%)`,ve.font=`800 ${F}px ${Kh}`,ve.textAlign="center",ve.textBaseline="middle",[...ee].forEach((Fe,we)=>ve.fillText(Fe,q+64,256+(we-(Ee-1)/2)*F*1.02))});let Pe=new gt({map:dn(ve),side:wt,color:new ue(1,1,1).multiplyScalar(f?1.5:.9)});Pe.onBeforeCompile=ee=>{ee.vertexShader=ee.vertexShader.replace("#include <uv_vertex>",`#include <uv_vertex>
float sd=floor(fract(sin(dot(instanceMatrix[3].xz,vec2(39.3,11.1)))*43758.5)*12.);vMapUv=vec2((uv.x+sd)/12.,uv.y);`)};let Oe=[];for(let ee of C)for(let be=0;be<(At()<.75?1:2);be++){let ye=Ie(5,Math.min(13,ee[2]*.55));r.at(ee[0]+Ie(-.35,.35)*ee[3],ee[1]*(Z-ye*.125-.1),X),Oe.push([X.x,Ie(4.6,5.6)+ye/2+be*ye,X.z,r.yaw+Math.PI,ye*.25,ye,1])}N(ie(new Mt(1,1),Pe,Oe,0));let He=hn([new zt(.07,.11,7.4,8).translate(0,3.7,0),new ut(2.4,.08,.12).translate(-1.15,7.4,0)]),je=[];for(let ee=0;ee<r.L;ee+=27)for(let be of[1,-1])r.at(ee+(be>0?0:13),be*(e.w/2+.9),X),je.push([X.x,0,X.z,r.yaw+(be>0?Math.PI:0),1]);if(N(ie(He,new qe({color:3816773,metalness:.6,roughness:.4}),je,0)),N(ie(new ut(.75,.08,.26).translate(-2.1,7.34,0),new gt({color:f?new ue(4,3.5,2.8):8947848}),je,0)),f){let ee=Ji(128,128),be=ee.createRadialGradient(64,64,0,64,64,64);be.addColorStop(0,"rgba(255,226,180,.55)"),be.addColorStop(1,"rgba(255,200,140,0)"),ee.fillStyle=be,ee.fillRect(0,0,128,128),ie(new Mt(1,1).rotateX(-Math.PI/2),new gt({map:dn(ee),transparent:!0,blending:xr,depthWrite:!1,opacity:.5}),je.map(ye=>[ye[0]-Math.cos(ye[3])*2.6,.03,ye[2]+Math.sin(ye[3])*2.6,0,15]),0).renderOrder=3}[["渋谷","Shibuya"],["銀座","Ginza"],["新宿","Shinjuku"],["上野","Ueno"],["東京","Tokyo"]].forEach((ee,be)=>{let ye=Ji(1024,320);ye.fillStyle="#0d6b47",ye.fillRect(0,0,1024,320),ye.strokeStyle="#fff",ye.lineWidth=8,ye.strokeRect(12,12,1e3,296),ye.fillStyle="#fff",ye.textAlign="center",ye.font="800 104px "+Kh,ye.fillText(ee[0],340,150),ye.font="600 62px Arial",ye.fillText(ee[1],340,250),ye.font="800 150px Arial",ye.fillText("↑",800,210);let q=e.w+3,me=new xt,Ee=new qe({color:7041144,metalness:.6,roughness:.4}),F=dn(ye);for(let Ce of[1,-1]){let Be=new ze(new zt(.16,.2,7.6,10),Ee);Be.position.set(Ce*q/2,3.8,0),me.add(Be)}let Fe=new ze(new ut(q,.3,.3),Ee);Fe.position.y=7.5,me.add(Fe);let we=new ze(new Mt(6.6,2.1),new qe({map:F,emissive:16777215,emissiveMap:F,emissiveIntensity:f?.75:.1}));we.position.set(-q/4+.6,6.5,-.2),we.rotation.y=Math.PI,me.add(we),r.at(140+be*r.L/5,0,X),me.position.copy(X),me.rotation.y=r.yaw,s.add(me),m&&T.add(me.clone())});let De=(ee,be,ye)=>{let q=be.clone().sub(ee),me=q.length(),Ee=new ut(ye,me,ye);return Ee.applyQuaternion(new Ri().setFromUnitVectors(new R(0,1,0),q.normalize())),Ee.translate((ee.x+be.x)/2,(ee.y+be.y)/2,(ee.z+be.z)/2)},Ke=[],J=ee=>58*Math.pow(1-ee/333,2.1)+2.2*(1-ee/333)+.8,he=[0,22,42,60,77,92,106,119,131,142,152,162,172,182,192,202,212,222,232,242,252,262,272],le=(ee,be)=>{let ye=J(be),q=ee*Math.PI/2+Math.PI/4;return new R(Math.cos(q)*ye,be,Math.sin(q)*ye)};for(let ee=0;ee<he.length-1;ee++)for(let be=0;be<4;be++)Ke.push(De(le(be,he[ee]),le(be,he[ee+1]),1.5),De(le(be,he[ee+1]),le(be+1,he[ee+1]),.8)),ee&&Ke.push(De(le(be,he[ee]),le(be+1,he[ee+1]),.7),De(le(be+1,he[ee]),le(be,he[ee+1]),.7));Ke.push(new zt(.5,1.1,60,6).translate(0,302,0));let Te=new xt;Te.add(new ze(hn(Ke),new gt({color:f?new ue(2.1,.62,.16):14174506})),new ze(hn([new ut(27,11,27).translate(0,148,0),new zt(6.5,6.5,9,12).translate(0,246,0)]),new gt({color:f?new ue(1.7,1.5,1.25):15263976}))),s.add(Te),m&&T.add(Te.clone())}function A(){let U=new Mt(2500,2500,190,190).rotateX(-Math.PI/2),S=U.attributes.position,w=[],M=new ue,L=(q,me,Ee)=>Math.hypot(q,me/1.12)>Math.hypot(r.P[Ee].x,r.P[Ee].z/1.12),C=(q,me)=>{let[Ee,F]=r.near(q,me),Fe=r.P[F].y,we=(Xn(q*.0045+9,me*.0045+3)-.42)*(x?150:h?120:c?70:u?74:d?190:88)+(Xn(q*.02,me*.02)-.5)*7,Ce=c&&L(q,me,F)?Ss(Ee,e.w/2+3,e.w/2+46):Ss(Ee,e.w/2+12,e.w/2+(c?60:72));return c&&(we=L(q,me,F)?-36:Math.abs(we)*1.1+6),(Fe-.3)*(1-Ce)+(we+(c&&we<0?0:Fe*.6+6))*Ce},Y=(x?[14674160,12175316,8226705]:c?[9144910,10852962,12035722]:i==="aksam"?[6056492,4149798,7035962]:[5204780,3559722,7168836]).map(q=>new ue(q));for(let q=0;q<S.count;q++){let me=S.getX(q),Ee=S.getZ(q);S.setY(q,C(me,Ee)),M.copy(Y[0]).lerp(Y[1],Mi.clamp(Xn(me*.03,Ee*.03)*1.7-.35,0,1)),w.push(M.r,M.g,M.b)}U.computeVertexNormals();let I=U.attributes.normal;for(let q=0;q<S.count;q++){let me=Ss(1-I.getY(q),.1,.3);w[q*3]+=(Y[2].r-w[q*3])*me,w[q*3+1]+=(Y[2].g-w[q*3+1])*me,w[q*3+2]+=(Y[2].b-w[q*3+2])*me}U.setAttribute("color",new Le(w,3));let Q=[];for(let q=0;q<S.count;q++){let me=S.getX(q),Ee=S.getZ(q),F=r.near(me,Ee)[0];Q.push(Mi.clamp(Xn(me*.03,Ee*.03)*2.4-.75+(F<16?.5:0),0,1),Ss(1-I.getY(q),c?.06:.12,c?.2:.32),.78+.44*Xn(me*.011+4,Ee*.011))}U.setAttribute("mk",new Le(Q,3)),U.deleteAttribute("color");let Z=(q,me,Ee,F,Fe)=>{let we=new qe({map:Si[q],roughness:1,envMapIntensity:.7,...F});return we.onBeforeCompile=Ce=>{Object.assign(Ce.uniforms,{t2:{value:Si[me]},t3:{value:Si[Ee]}}),Ce.vertexShader=Ce.vertexShader.replace("#include <common>",`#include <common>
varying vec3 wP,vK;${Fe?"attribute vec3 mk;":""}`).replace("#include <begin_vertex>",`#include <begin_vertex>
wP=(modelMatrix*vec4(position,1.)).xyz;vK=${Fe?"mk":"vec3(uv.x,0.,1.)"};`),Ce.fragmentShader=Ce.fragmentShader.replace("#include <common>",`#include <common>
varying vec3 wP,vK;uniform sampler2D t2,t3;
vec3 iki(sampler2D t,vec2 p){return mix(texture2D(t,p).rgb,texture2D(t,p.yx*.27+.37).rgb,.45);}`).replace("#include <map_fragment>",`vec3 A=iki(map,wP.xz*.30),B=iki(t2,wP.xz*.24),K=iki(t3,vec2(wP.x+wP.z,wP.y*1.3)*.09);
float w=vK.x;${Fe?"":`w=smoothstep(.25,.8,${Fe===0?"vK.x":"1.-vK.x"}+(A.g-.25)*.9);`}vec3 G=mix(A,B,smoothstep(.35,.65,w+(A.g-B.g)*.5));G=mix(G,K,vK.y);diffuseColor.rgb*=G*vK.z;`)},we.customProgramCacheKey=()=>"zemin"+Fe,we},ce=x?["karz","karz","kaya",{color:16054527}]:u?["kuru","kuru","kaya",{color:new ue(1.75,1.42,1.05)}]:d?["yes","orm","kaya",{color:new ue(.78,1.12,.5)}]:c?["kuru","yes","kaya",{color:new ue(1.15,1.1,1)}]:["orm","yes","kaya",{color:i==="aksam"?new ue(.85,.78,.55):new ue(.72,.85,.55)}],_e=new ze(U,Z(...ce,1));_e.receiveShadow=!0,s.add(_e);let ve=(q,me)=>{let Ee=13.157894736842104,F=(q+2500/2)/Ee,Fe=(me+2500/2)/Ee,we=Math.floor(F),Ce=Math.floor(Fe);if(we<0||Ce<0||we>=190||Ce>=190)return 0;let Be=F-we,Ue=Fe-Ce,st=(ct,yi)=>S.getY(yi*191+ct),Lt=st(we,Ce+1),ii=st(we+1,Ce);if(Be+Ue<1){let ct=st(we,Ce);return ct+(ii-ct)*Be+(Lt-ct)*Ue}let kt=st(we+1,Ce+1);return kt+(Lt-kt)*(1-Be)+(ii-kt)*(1-Ue)};for(let q of[1,-1]){let me=e.w/2*q,Ee=(e.w/2+3.4)*q,F=new ze(q>0?Tr(r,me,Ee,-.01,3,-.6):Tr(r,Ee,me,-.6,3,-.01),Z(x?"karz":c||u?"kuru":"orm",x?"karz":u?"kuru":"yes","kaya",{color:x?16054527:u?new ue(1.7,1.4,1.05):c?new ue(1.35,1.25,1.1):new ue(.85,.82,.66)},q>0?0:null));F.receiveShadow=!0,s.add(F)}let Pe={camb:[6.3,14.2,.24],fidan:[5.5,8.91,.2],fidk:[5.5,8.91,.2],ada:[4.64,3.44,.12],jak:[25.68,19.66,.3]},Oe={},He=(q,me,Ee)=>{let[F,Fe]=r.near(q,me);if(F<e.w/2+(Ee?6:4.2))return;let we=ve(q,me)-.12;if(c&&(we<-4||L(q,me,Fe)&&F>14))return;let Ce=At(),Be,Ue;if(h&&!Ee&&F<24&&Ce>.3||d&&(Xn(q*.011+5,me*.011)<(F<60?.6:.53)||F<20&&Ce>.35))return;x?(Be="fidk",Ue=Ie(.8,1.9)):u?(Be="ada",Ue=Ie(.4,1.05)):c?(Be=Ce<.84?"ada":"fidan",Ue=Be==="ada"?Ie(.8,1.7):Ie(.7,1.3)):(Be=Ce<.4?"camb":Ce<.93||F<20?"fidan":"jak",Ue=Be==="camb"?Ie(.85,1.45):Be==="fidan"?Ie(.55,1.55):Ie(.5,.8));let st=Ie(.8,1.12)*(1-.3*Ss(F,12,40)),Lt=new ue(st,st,st*Ie(.92,1.04));i==="aksam"&&Be==="jak"&&Lt.multiply(new ue(1.9,1,.35)),Be==="ada"&&Lt.multiply(new ue(1.05,1,.95)),(Oe[Be]||=[]).push([q,we,me,Ue,Ue*Ie(.92,1.1),At()*8,Lt])};for(let q=0;q<r.L;q+=2.1)for(let me of[1,-1])for(let Ee=0;Ee<5;Ee++)At()>(u?.07:h?.14:c?Ee?.2:.3:1)||(r.at(q+Ie(-2,2),me*(e.w/2+4.4+Math.pow(At(),1.5)*(12+Ee*18)),X),He(X.x,X.z));for(let q=0;q<(u?1100:h?1500:c?1600:7e3);q++)He(Ie(-900,900),Ie(-950,950),1);let je=`attribute vec4 ek;uniform vec3 olc,gun;varying vec4 vC;varying vec2 vQ;varying float vG;
vec3 levha(vec3 bak,out vec3 nn){vec3 o=vec3(instanceMatrix[3].x,0.,instanceMatrix[3].z);vec3 d=normalize(vec3(bak.x,0.,bak.z)-o);vec3 sag=vec3(d.z,0.,-d.x);
float a=mod(atan(d.x,d.z)/6.2831853*8.+ek.x,8.),i=floor(a),f=a-i;vec2 k0=vec2(mod(i,4.),floor(i/4.)),k1;float j=mod(i+1.,8.);k1=vec2(mod(j,4.),floor(j/4.));
vec2 q=vec2(.5+position.x*.992,1.-position.y);vC=vec4((k0+q)*vec2(.25,.5),(k1+q)*vec2(.25,.5));vC.yw=1.-vC.yw;vG=smoothstep(.44,.56,f);vQ=position.xy;
nn=normalize(sag*position.x*1.5+d*.75+vec3(0.,.25+position.y*.6,0.));return sag*position.x*olc.x+vec3(0.,position.y*olc.y,0.);}`,De="varying vec4 vC;varying vec2 vQ;varying float vG;",Ke=`vec4 k1=texture2D(map,vC.xy),k2=texture2D(map,vC.zw),kt=vG>fract(52.9829189*fract(dot(gl_FragCoord.xy,vec2(.06711056,.00583715))))?k2:k1;
{vec2 dx=dFdx(vC.xy)*vec2(1280.),dy=dFdy(vC.xy)*vec2(1280.);float mp=max(0.,.5*log2(max(dot(dx,dx),dot(dy,dy))));kt.a*=1.+mp*.35;}`;for(let q in Oe){let me=Oe[q],[Ee,F]=Pe[q],Fe=new Mt(1,1).translate(0,.5,0),we={olc:{value:new R(Ee,F,0)},gun:{value:_},gk:{value:E.clone().lerp(new ue(v.s),i==="aksam"&&t==="acik"?.55:.1).multiplyScalar(f?.35:i==="aksam"?.95:.5)}},Ce=new gs({map:Si[q],alphaTest:.42,side:wt});Ce.alphaToCoverage=!0,Ce.onBeforeCompile=Ue=>{Object.assign(Ue.uniforms,we),Ue.vertexShader=Ue.vertexShader.replace("#include <common>",`#include <common>
`+je).replace("#include <beginnormal_vertex>","vec3 nn;vec3 lp=levha(cameraPosition,nn);vec3 objectNormal=nn;").replace("#include <begin_vertex>","vec3 transformed=lp;"),Ue.fragmentShader=Ue.fragmentShader.replace("#include <common>",`#include <common>
`+De).replace("#include <map_fragment>",Ke+`diffuseColor*=vec4(kt.rgb*${x?"1.7":"1.75"},kt.a);`).replace("#include <normal_fragment_begin>","vec3 normal=normalize(vNormal);vec3 nonPerturbedNormal=normal;").replace("#include <lights_fragment_end>",`#include <lights_fragment_end>
reflectedLight.indirectDiffuse+=diffuseColor.rgb*gk;reflectedLight.directDiffuse*=.8;`).replace("uniform vec3 diffuse;","uniform vec3 diffuse,gk;")};let Be=new rs({depthPacking:Hd,map:Si[q],alphaTest:.4,side:wt});Be.onBeforeCompile=Ue=>{Object.assign(Ue.uniforms,we),Ue.vertexShader=Ue.vertexShader.replace("#include <common>",`#include <common>
`+je).replace("#include <begin_vertex>","vec3 nn;vec3 transformed=levha(instanceMatrix[3].xyz+gun*100.,nn);"),Ue.fragmentShader=Ue.fragmentShader.replace("#include <common>",`#include <common>
`+De).replace("#include <map_fragment>",Ke+"diffuseColor.a*=kt.a;")};for(let[Ue,st,Lt]of xe(me,260)){let ii=Fe.clone(),kt=new Float32Array(Ue.length*4),ct=new os(ii,Ce,Ue.length);ct.customDepthMaterial=Be,ct.castShadow=!0;let yi=1e9,di=-1e9;Ue.forEach((Je,It)=>{re.makeScale(Je[3],Je[4],Je[3]),re.setPosition(Je[0],Je[1],Je[2]),ct.setMatrixAt(It,re),ct.setColorAt(It,Je[6]),kt[It*4]=Je[5],yi=Math.min(yi,Je[1]),di=Math.max(di,Je[1]+F*Je[4])}),ct.boundingSphere=new Ci(new R(st,(yi+di)/2,Lt),Math.hypot(185+Ee,(di-yi)/2)),ii.setAttribute("ek",new pa(kt,4)),s.add(ct)}}if(!x){let q=c||u||i==="aksam"&&!d,me=new Mt(2.5,.94).translate(0,.4,0),Ee=[];for(let we=0;we<r.L;we+=.5)for(let Ce of[1,-1])for(let Be=0;Be<3;Be++){if(u&&At()<.72)continue;r.at(we,Ce*(e.w/2+1.7+Math.pow(At(),1.5)*11),X);let[Ue,st]=r.near(X.x,X.z);if(Ue<e.w/2+1.5)continue;let Lt=Ue<e.w/2+3.4?Math.max(r.P[st].y-.03-(Ue-e.w/2)*.175,ve(X.x,X.z)):ve(X.x,X.z);if(Lt<-7)continue;let ii=Ie(.35,1)*(Ue<e.w/2+3?.62:1),kt=Ie(.75,1.2),ct=[X.x,Lt-.03,X.z,0,ii*1.1*(At()<.5?-1:1),ii,1];ct.c=new ue(kt*2.2,kt*2.2,kt*2),Ee.push(ct)}let F=new gs({map:Si[q?"otk":"ot"],alphaTest:.4,side:wt});F.alphaToCoverage=!0;let Fe={value:E.clone().lerp(new ue(v.s),.3).multiplyScalar(f?.3:.75)};F.onBeforeCompile=we=>{we.uniforms.gk=Fe,we.fragmentShader=we.fragmentShader.replace("uniform vec3 diffuse;","uniform vec3 diffuse,gk;").replace("#include <lights_fragment_end>",`#include <lights_fragment_end>
reflectedLight.indirectDiffuse+=diffuseColor.rgb*gk;`),we.vertexShader=we.vertexShader.replace("#include <beginnormal_vertex>","vec3 objectNormal=vec3(0.,1.,0.);").replace("#include <begin_vertex>","vec3 oo=instanceMatrix[3].xyz,dd=normalize(vec3(cameraPosition.x-oo.x,0.,cameraPosition.z-oo.z));vec3 transformed=vec3(position.x*dd.z,position.y+sin(oo.x*3.+oo.z)*.02,-position.x*dd.x*instanceMatrix[0].x);"),we.fragmentShader=we.fragmentShader.replace("#include <map_fragment>",`#include <map_fragment>
diffuseColor.rgb*=mix(1.9,1.,smoothstep(0.,.45,vMapUv.y));diffuseColor.a*=smoothstep(.0,.16,vMapUv.y+diffuseColor.g*.5-.05);`).replace("#include <normal_fragment_begin>","vec3 normal=normalize(vNormal);vec3 nonPerturbedNormal=normal;")};for(let[we,Ce,Be]of xe(Ee,60)){let Ue=ie(me.clone(),F,we,0);Ue.receiveShadow=!0,Ue.frustumCulled=!0,Ue.computeBoundingSphere(),(a.userData.yakin||=[]).push([Ue,Ce,Be,215])}}let J=new fs(1,1),he=J.attributes.position,le=[];for(let q=0;q<he.count;q++){let me=.75+.5*wr(he.getX(q)*3+5,he.getZ(q)*3+he.getY(q)*2);he.setXYZ(q,he.getX(q)*me,he.getY(q)*me*.7,he.getZ(q)*me)}J.computeVertexNormals();for(let q=0;q<520;q++)r.at(Ie(0,r.L),(At()<.5?1:-1)*(e.w/2+Ie(4,24)),X),!(r.near(X.x,X.z)[0]<e.w/2+3.4)&&le.push([X.x,Math.max(ve(X.x,X.z),-9)+.05,X.z,Ie(0,6),Ie(.25,1.4)]);ie(J,new qe({map:Si.kaya,color:x?14279918:new ue(1.2,1.15,1.05),roughness:1}),le);let Te=[],ee=new qe({color:12173510,metalness:.7,roughness:.38,side:wt});for(let q of[1,-1]){let me=[],Ee=[],F=!1,Fe=0;for(let Be=0;Be<=r.N;Be++){let Ue=Be*r.d,st=q*(e.w/2+.75);r.at(Ue,st,X);let Lt=r.K[Be%r.N];if(!(c?L(X.x,X.z,Be%r.N):Math.abs(Lt)>.0032)){F=!1;continue}[.42,.52,.58,.68,.78].forEach((ct,yi)=>{r.at(Ue,st+(yi%2?-.05:.02)*q,X),me.push(X.x,X.y+ct,X.z)});let kt=me.length/3-5;if(F)for(let ct=0;ct<4;ct++)Ee.push(Fe+ct,Fe+ct+1,kt+ct,Fe+ct+1,kt+ct+1,kt+ct);Fe=kt,F=!0,Be%2===0&&(r.at(Ue,st+.1*q,X),Te.push([X.x,X.y+.25,X.z,r.yaw,1]))}if(!Ee.length)continue;let we=new rt;we.setAttribute("position",new Le(me,3)),we.setIndex(Ee),we.computeVertexNormals();let Ce=new ze(we,ee);Ce.castShadow=!0,s.add(Ce)}Te.length&&ie(new ut(.1,1.05,.12),new qe({color:9080982,metalness:.5,roughness:.5}),Te);let be=[];for(let q=0;q<r.L;q+=25)for(let me of[1,-1])r.at(q,me*(e.w/2+.95),X),be.push([X.x,X.y+.38,X.z,r.yaw,1]);ie(new ut(.11,1.05,.05),new qe({color:15856629,roughness:.6}),be),ie(new ut(.12,.13,.055),new gt({color:f?new ue(2.4,.5,.2):12728866}),be.map(q=>[q[0],q[1]+.32,q[2],q[3],1]),0);for(let q=0;q<2;q++){let Ee=[],F=[],Fe=1500+q*520,we=new ue(x?14674162:u?12164222:d?4880974:c?8360870:4151894).lerp(E,q?.72:.5);for(let Ue=0;Ue<=220;Ue++){let st=Ue/220*Math.PI*2,Lt=(x?420:c?170:250)*(.35+Xn(Math.cos(st)*3.2+q*9+20,Math.sin(st)*3.2+20)*1.15)*(1+q*.45);Ee.push(Math.cos(st)*Fe,-60,Math.sin(st)*Fe,Math.cos(st)*(Fe+260),Lt,Math.sin(st)*(Fe+260)),Ue<220&&F.push(Ue*2,Ue*2+1,Ue*2+2,Ue*2+1,Ue*2+3,Ue*2+2)}let Ce=new rt;Ce.setAttribute("position",new Le(Ee,3)),Ce.setIndex(F);let Be=new ze(Ce,new gt({color:f?we.multiplyScalar(.35):we,fog:!1,side:wt,transparent:!0,depthWrite:!1,opacity:t==="sis"?0:t==="acik"?1:.22}));Be.renderOrder=-2-q,s.add(Be)}if(c){let q=Ji(512,512),me=q.createImageData(512,512),Ee=[];for(let Je=0;Je<34;Je++){let It=2+Math.floor(Math.pow(At(),1.6)*30),ai=Ie(-1.1,1.1)+(At()<.3?2:0),Wt=Math.round(Math.cos(ai)*It),Ni=Math.round(Math.sin(ai)*It);(Wt||Ni)&&Ee.push([Wt,Ni,Ie(0,6.28),1/Math.pow(Math.hypot(Wt,Ni),.95)])}let F=new Float32Array(512*512);for(let Je=0;Je<512;Je++)for(let It=0;It<512;It++){let ai=0;for(let[Wt,Ni,mn,gn]of Ee){let In=Math.sin((Wt*It+Ni*Je)/512*6.2831853+mn)*.5+.5;ai+=(1-Math.pow(1-In,1.6))*gn}F[Je*512+It]=ai}let Fe=1e9,we=-1e9;for(let Je of F)Fe=Math.min(Fe,Je),we=Math.max(we,Je);for(let Je=0;Je<512;Je++)for(let It=0;It<512;It++){let ai=F[Je*512+It],Wt=(Je*512+It)*4;me.data[Wt]=128+(F[Je*512+(It+1)%512]-ai)*900,me.data[Wt+1]=128+(F[(Je+1)%512*512+It]-ai)*900,me.data[Wt+2]=Math.max(0,Math.min(255,(ai-Fe)/(we-Fe)*255)),me.data[Wt+3]=255}q.putImageData(me,0,0);let Ce=dn(q,0,1),Be=new Mt(2500,2500,190,190).rotateX(-Math.PI/2),Ue=Be.attributes.position,st=new Float32Array(Ue.count);for(let Je=0;Je<Ue.count;Je++)st[Je]=-10-S.getY(Je);Be.setAttribute("dp",new Et(st,1));let Lt={n:{value:Ce},t:{value:0},m:{value:k||null},q:{value:new R(Math.atan2(_.z,_.x),t!=="acik"?.467:i==="aksam"?.612:.595,D)},hz:{value:E},ug:{value:z},sc:{value:new ue(v.s).multiplyScalar((1-g)*(f?.25:1))},dr:{value:new ue(f?133650:i==="aksam"?666693:276830)},sg:{value:new ue(f?401450:i==="aksam"?2785158:3129533)},ay:{value:(f?.12:i==="aksam"?.55:.9)*(1-g*.4)},fd:{value:a.fog.density},ka:{value:k?1:0}},ii=new Zt({uniforms:Lt,vertexShader:"attribute float dp;varying vec3 w;varying float d;void main(){d=dp;w=(modelMatrix*vec4(position,1.)).xyz;gl_Position=projectionMatrix*viewMatrix*vec4(w,1.);"+dp.replace("KZ","-(viewMatrix*vec4(w,1.)).z")+"}",fragmentShader:`uniform sampler2D n,m;uniform float t,ay,fd,ka;uniform vec3 q,hz,ug,sc,dr,sg;varying vec3 w;varying float d;
vec3 gok(vec3 v){v.y=abs(v.y);v=normalize(v);float e=asin(clamp(v.y,0.,1.))*57.29578;vec3 c=hz;if(ka>.5){c=texture2D(m,vec2((atan(v.z,v.x)-q.x)/6.2831853+q.y,1.-(90.-e)/93.6)).rgb;c=c*(.85+.9*c*c)*q.z;}return mix(hz,c,smoothstep(0.,.16,v.y));}
void main(){vec3 V=cameraPosition-w;float D=length(V);V/=D;vec2 p=w.xz;
vec3 a=texture2D(n,p*.012+t*vec2(.006,.003)).xyz,b=texture2D(n,p.yx*.037-t*vec2(.011,.007)).xyz,c=texture2D(n,p*.13+t*vec2(-.02,.028)).xyz,e=texture2D(n,p*.0031+t*vec2(.002,-.0014)).xyz;
vec2 g=((a.xy-.5)*1.0+(b.xy-.5)*.85+(c.xy-.5)*.5*smoothstep(260.,20.,D)+(e.xy-.5)*.7);float k=mix(.62,.10,smoothstep(30.,900.,D));vec3 N=normalize(vec3(-g.x*k,1.,-g.y*k));
float F=.02+.98*pow(1.-max(dot(N,V),0.),5.);F=mix(F,F*.72,smoothstep(80.,700.,D));vec3 R=reflect(-V,N);float sh=exp(-max(d,0.)*.13);float hh=a.z*.45+b.z*.35+e.z*.2;
vec3 su=mix(dr,sg,sh*.92);su*=.62+hh*.95;su+=sg*.22*pow(max(0.,hh-.42),1.2)*max(0.,dot(V,-ug)*.5+.5);su*=ay;
vec3 col=mix(su,gok(R),clamp(F,0.,1.));float s=max(dot(R,normalize(ug)),0.);col+=sc*(pow(s,900.)*24.+pow(s,120.)*1.1)*smoothstep(.0,.35,c.z+b.z*.4);
float kp=texture2D(n,p*.085+t*.012).z*.6+texture2D(n,p*.21-t*.02).z*.55,dl=.5+.5*sin(d*1.5+t*.9+a.z*7.);float fo=smoothstep(3.4,.1,d)*smoothstep(.40,.62,kp+dl*.22)+smoothstep(.9,-.1,d)*.7+smoothstep(.90,1.0,a.z*.55+b.z*.5)*.16*smoothstep(400.,40.,D);
col=mix(col,vec3(ay)*.92,clamp(fo,0.,.9));float f=1.-exp(-fd*fd*D*D);col=mix(col,hz,f);gl_FragColor=vec4(col,1.);
#include <tonemapping_fragment>
#include <colorspace_fragment>
}`}),kt=new ze(Be,ii);kt.position.y=-10,s.add(kt),o.push(Je=>Lt.t.value=Je);let ct=new ze(new _a(1240,2600,64).rotateX(-Math.PI/2),ii);ct.geometry.setAttribute("dp",new Et(new Float32Array(ct.geometry.attributes.position.count).fill(30),1)),ct.position.y=-10.2,s.add(ct);let yi=[],di=[];for(let Je=0;Je<90;Je++){r.at(Ie(0,r.L),0,X);let It=1-Ie(.05,.2),ai=X.x*It,Wt=X.z*It,Ni=r.near(ai,Wt)[0];if(Ni<18||Ni>140)continue;let mn=ve(ai,Wt),gn=Ie(5,9),In=Ie(4,7),P=Ie(0,6),K=Ie(.8,1.3);yi.push([ai,mn+In/2-1,Wt,P,gn,In+2,gn*K]),di.push([ai,mn+In+.1,Wt,P,gn*1.05,.4,gn*K*1.05])}h||ie(new ut(1,1,1),new qe({color:15986662,roughness:.9}),yi),h||ie(new ut(1,1,1),new qe({color:3108784,roughness:.8}),di)}let ye={bogaz:cp,kapa:hp,yayla:up}[e.tip];ye&&ye({g:s,Y:r,H:e,inst:ie,ray:ve,out:L,rr:Ie,rnd:At,nt:f,saat:i,hava:t,hor:E,up:o,scene:a,cv:Ji,tx:dn,fbm:Xn,noise:wr,DK:Si})}if(t==="yagmur"||t==="kar"){let T=t==="kar",N=T?5200:4200,U=[],S=[];for(let C=0;C<N;C++){let Y=Ie(-26,26),I=Ie(0,20),Q=Ie(-26,26),Z=At()*.999;U.push(Y,I,Q),S.push(Z),T||(U.push(Y,I,Q),S.push(Z+2))}let w=new rt;w.setAttribute("position",new Le(U,3)),w.setAttribute("s",new Le(S,1));let M={t:{value:0},c:{value:new R},v:{value:new R},col:{value:new ue(T?f?9412789:16777215:f?10466008:13621472)}},L=new(T?pr:Fo)(w,new Zt({transparent:!0,depthWrite:!1,uniforms:M,vertexShader:`attribute float s;uniform float t;uniform vec3 c,v;varying float a;void main(){float q=fract(s),e=step(1.5,s);vec3 p=position;float f=${T?"2.2+q":"17.+q*5."};p.y-=t*f;
${T?"p.x+=sin(t*.9+q*40.)*1.1;p.z+=cos(t*.7+q*30.)*1.1;":""}p=mod(p-c+vec3(26.,3.,26.),vec3(52.,20.,52.))-vec3(26.,3.,26.)+c;${T?"":"p-=e*(vec3(0.,-f,0.)-v)*.028;"}
vec4 m=viewMatrix*vec4(p,1.);gl_Position=projectionMatrix*m;a=${T?".95":"mix(.42,.05,e)"}*smoothstep(1.5,5.,-m.z)*smoothstep(26.,12.,-m.z);${T?"gl_PointSize=(38.+q*46.)/max(.5,-m.z);":""}}`,fragmentShader:`uniform vec3 col;varying float a;void main(){float k=1.;${T?"k=smoothstep(.5,.12,length(gl_PointCoord-.5));":""}gl_FragColor=vec4(col,a*k);
#include <colorspace_fragment>
}`}));L.frustumCulled=!1,L.renderOrder=9,a.add(L),o.push((C,Y,I,Q)=>{M.t.value=C,M.c.value.copy(Y),Q&&M.v.value.copy(Q)})}return{Y:r,up:o,wet:m,nt:f,snow:x,tk:l,gok:O}}var ui=[["İnci beyazı",15330542],["Gümüş",11450045],["Gece siyahı",1316635],["Gök mavisi",3108788],["Kiraz",9376800],["Yeşil",2575166],["Turkuaz",1409162,5],["Gün batımı",12077084,15],["Mor gece",3482460,35]],i0={acik:1,bulut:1,sis:.97,yagmur:.8,kar:.6},rl={kolay:["Kolay",.84,.72],orta:["Orta",.92,.84],zor:["Zor",1,.95]},sl={tokyo:60,orman:90,sahil:90,kar:70,bogaz:70,kapadokya:80,yayla:60},Yt=Mi.clamp,vi=Mi.lerp,ol=class{constructor(e){this.el=e;let t=this.ren=new Po({antialias:!1,powerPreference:"high-performance",preserveDrawingBuffer:!window.VARLIK}),i=t.getContext(),n=i.getExtension("WEBGL_debug_renderer_info");this.kart=String(i.getParameter(n?n.UNMASKED_RENDERER_WEBGL:i.RENDERER)),this.sade=/swiftshader|software|llvmpipe|basic render/i.test(this.kart)||/[?&]sade=1/.test(location.search),t.setPixelRatio(this.sade?.4:Math.min(2,window.devicePixelRatio||1)),this.duz=this.sade,t.toneMapping=Dd,t.shadowMap.enabled=!this.sade,t.shadowMap.type=Ld,e.append(t.domElement),this.cam=new si(58,1,.3,4200),this.in={steer:0,gas:1,fren:0,guc:0},this.renk=0,this.boy=()=>{var o;let r=e.clientWidth,s=e.clientHeight;t.setSize(r,s),this.cam.aspect=r/s,this.cam.updateProjectionMatrix(),(o=this.comp)==null||o.boy(r,s,t.getPixelRatio())},addEventListener("resize",this.boy)}bosalt(){var i,n,r;let e=this.sc;if(!e)return;let t=s=>{for(let o in s){let l=s[o];l!=null&&l.isTexture&&l.dispose()}for(let o in s.uniforms||{}){let l=s.uniforms[o].value;l!=null&&l.isTexture&&l.dispose()}s.dispose()};e.traverse(s=>{var o,l,c;(o=s.geometry)==null||o.dispose(),s.material&&[].concat(s.material).forEach(t),s.isInstancedMesh&&s.dispose(),(c=(l=s.shadow)==null?void 0:l.map)==null||c.dispose()}),(i=e.userData.ort)==null||i.dispose(),(n=e.background)!=null&&n.isTexture&&e.background.dispose(),(r=this.comp)==null||r.birak(),this.ren.renderLists.dispose(),this.sc=null}sahne(e){this.bosalt(),this.ren.info.reset();let t=this.sc=new An,i=this.el.clientWidth,n=this.el.clientHeight,r=this.ren.getPixelRatio();return this.comp=new tl(this.ren,i,n,r),[this.comp.guc,this.comp.esik]=this.parlama=e,t}async derle(){let e=this.ren,t=this.sc;if(!t)return;let i=this.derleniyor=(this.derleniyor||0)+1;try{e.setRenderTarget(this.duz?null:this.comp.ana);let n=[...e.compile(t,this.cam)];e.setRenderTarget(null);let r=performance.now();for(;this.derleniyor===i&&performance.now()-r<15e3&&n.some(s=>{var o;return((o=e.properties.get(s).currentProgram)==null?void 0:o.isReady())===!1});)await new Promise(s=>setTimeout(s,30))}catch{e.setRenderTarget(null)}this.derleniyor===i&&(this.derleniyor=0)}plakaYaz(e){jh(e)}async yukle(e){let t=this.base||"../varlik/";await Promise.all([Hh(t),pp(t,ti[e.harita],e.hava,e.saat)])}arabaYukle(){return Hh(this.base||"../varlik/")}garaj(e={}){this.mod="garaj";let t=this.sahne([.16,.95]);t.background=new ue(461069),t.fog=new Io(461069,9,24);let i=new An,n=(m,x,f,v,g,b,y=16777215)=>{let E=new ze(new Mt(v,g),new gt({color:new ue(y).multiplyScalar(b),side:wt}));E.position.set(m,x,f),E.lookAt(0,.6,0),i.add(E)};i.background=new ue(724499),n(0,6,0,1.5,9,4.2),n(-1.9,5.6,0,.5,9,3),n(1.9,5.6,0,.5,9,3),n(-6,2.6,2,.5,8,4,12572927),n(6,2.4,-1,.5,8,3.6,12572927),n(0,2.6,-8,9,.4,3),n(0,3.4,9,9,2.6,1.5),n(5.5,1.8,7,1.2,3.6,2.6),n(-6,1.5,7,1.6,3,1.4);let r=new ze(new Pi(20,24,12),new gt({color:2764856,side:br}));i.add(r);let s=new Wn(this.ren),o=s.fromScene(i,.015);s.dispose(),i.traverse(m=>{var x,f;(x=m.geometry)==null||x.dispose(),(f=m.material)==null||f.dispose()}),t.environment=o.texture,t.userData.ort=o;let l=new ze(new on(24,64),new qe({color:1316894,roughness:.28,metalness:.5}));l.rotation.x=-Math.PI/2,t.add(l);let c=new ze(new _a(3.05,3.08,120),new gt({color:new ue(.9,1.3,1.9)}));c.rotation.x=-Math.PI/2,c.position.y=.01,t.add(c);let h=this.me=Cn(ui[this.renk][1],{lamp:.8,ben:1});h.rotation.y=e.yaw??-.62,t.add(h);let u=h.clone();u.scale.y=-1,u.position.y=-.01,t.add(u),l.material.transparent=!0,l.material.opacity=.82,this.ref=u,h.userData.wheels.forEach(m=>{m.f&&(m.w.rotation.y=.32)});let d=new xs(16777215,60,14,.6,.8);d.position.set(2,7,4),d.target=h,t.add(d);let p=new vr(16777215,1.1);p.position.set(-2,4,7),t.add(p),this.cam.fov=e.fov??25,this.cam.position.set(e.x??0,e.y??1.75,e.z??8.6),this.cam.setViewOffset(this.el.clientWidth,this.el.clientHeight,-(e.kay??0)*this.el.clientWidth,0,this.el.clientWidth,this.el.clientHeight),this.cam.lookAt(0,.62,0),this.cam.updateProjectionMatrix()}kaldir(e){let t=this.cam,i=Math.max(0,Math.abs(Math.sin(this.me.rotation.y))-.56)/.44,n=8.674*(1+.2*i*i*(3-2*i)),r=.13+e*(e>0?.42:.14);t.position.set(0,.62+Math.sin(r)*n,Math.cos(r)*n),t.lookAt(0,.62,0)}basla(e){this.o=e,this.mod=e.mod,jh(e.plaka);let t=e.canli?{...ti[e.harita],tek:1}:ti[e.harita],i=this.sahne(e.saat==="gece"?[.5,.82]:[0,1]);this.cam.clearViewOffset();let n=this.w=fp(i,t,e.hava,e.saat,this.ren),r=this.Y=n.Y,s=n.nt||e.hava!=="acik"?1:.25;this.H=t,this.t=0,this.ex=n.nt?1.15:n.snow?1.9:e.saat==="aksam"?1.75:e.hava==="acik"?1.45:1.6;let o=d=>t.lanes===4?[1.75,5.25][d%2]:t.w/4;this.cars=[],this.serit=e.canli&&t.lanes===2?-o(0):o(0),this.sagx=t.lanes===2?o(0):5.25,this.ara=0,this.bekle=0;let l=(d,p)=>{d.rotation.order="YXZ",i.add(d),this.cars.push(Object.assign({c:d,s:0,x:0,v:0,psi:0,st:0,roll:0,spin:0,lap:0},p))},c=e.s??60;this.tut=i0[t.ad==="Kar geçidi"?"kar":e.hava],this.guc=.35,this.gucta=0,this.arka=0,this.puan=0,this.kat=1,this.temiz=0,this.yolu=0,this.sure=0,this.turlar=[],this.turSay=e.tur||2,this.bitis=null,this.carpma=0,this.hal=e.mod==="yaris"&&!e.auto?"geri":"sur",this.geri=3.6,this.limit=sl[e.harita],this.zk=rl[e.zor||"orta"][2];let h=r.L,u=d=>({s:h-14-d*8.5,x:(d%2?1:-1)*t.w*.2,v:0,lap:-1});if(this.hal==="geri"){let d=e.ag!=="konuk",p=e.ag?4:5;l(this.me=Cn(ui[this.renk][1],{lamp:s,ben:1}),{me:1,...u(d?5:4)}),e.ag&&l(Cn(ui[e.renk2??4][1],{lamp:s}),{uzak:1,...u(d?4:5)}),[3,4,1,5,2].slice(0,p).forEach((m,x)=>{let f=u(x);e.ag==="konuk"&&(f.uzak=1),l(Cn(ui[m][1],{lamp:s,sade:1}),{...f,tx:f.x,vt:(34.4+(4-x)*.9)*rl[e.zor||"orta"][1]})})}else if(e.mod==="yaris")l(this.me=Cn(ui[this.renk][1],{lamp:s,ben:1}),{me:1,s:c,x:o(0),v:e.v??0}),[[11,3],[24,4],[38,1],[-26,5],[56,2]].forEach(([d,p],m)=>l(Cn(ui[p][1],{lamp:s,sade:1}),{s:c+d,x:(m%2?1:-1)*t.w*.22,tx:(m%2?1:-1)*t.w*.22,v:e.v??0,vt:41+m*1.3}));else{l(this.me=Cn(ui[this.renk][1],{lamp:s,ben:1}),{me:1,s:c,x:this.serit,v:e.v??0});for(let d=0;d<12;d++){let p=e.canli?0:d%2,m=[1,2,0,4,3][d%5];l(Cn(ui[m][1],{lamp:s,sade:1}),{ters:p,no:d,s:c+48+d*r.L/12*(p?.5:1)+(d===1?20:0),x:(p?-1:1)*o(1+d),tx:(p?-1:1)*o(1+d),v:14,vt:sl[e.harita]/3.6*(.62+d%4*.075)})}}if(n.nt||e.hava==="sis"){let d=this.far=new xs(15988479,n.tk?260:620,95,.46,.75,1.5);i.add(d,d.target);let p=this.stop=new Yo(16720920,1.6,6,1.8);i.add(p)}else this.far=this.stop=null;this.cp=null,this.fov=58,this.kp=null,this.kr=0,this.ya=null,this.gen=!1,this.gecti=0,this.sel=0,this.farG=null,this.kurt=0,this.tikan=0,this.mapFit(),this.kamera(e.cam)}kamera(e){this.o.cam=e,this.cp=null;let t=e==="ic"&&!!Wh(),i=this.me.userData;t&&!this.kp&&(this.kp=op(Wh(),this.w.nt,this.sc.fog.color,this.w.snow&&this.o.hava==="yagmur"?"kar":this.o.hava),i.tilt.add(this.kp.g),this.gt=0),this.kp&&(this.kp.g.visible=t),i.dis.forEach(n=>n.visible=!t),this.ic=t,this.cam.near=t?.12:.3,this.cam.updateProjectionMatrix()}goz(e,t){let i=this.cam,n=e.c.userData,r=R;e.c.updateMatrixWorld(!0);let s=1-Math.exp(-t*5);this.ga=vi(this.ga||0,Yt(e.a||0,-9,6),s),this.gv=vi(this.gv||0,Yt((this.o.canli?this.kr||0:this.Y.k)*24,-.28,.28),1-Math.exp(-t*2.2)),i.position.copy(n.tilt.localToWorld(new r(Sr[0]+e.roll*.25,Sr[1],Sr[2]-this.ga*.003))),i.up.set(0,1,0),i.lookAt(n.tilt.localToWorld(new r(Sr[0]-.62+this.gv*4,Sr[1]-.34-this.ga*.006,5)));let o=i.aspect>1.4?50:62;if(i.fov!==o&&(i.fov=o,i.updateProjectionMatrix()),this.kp.don.rotation.z=vi(this.kp.don.rotation.z,e.st*(this.o.canli?.7:1.2),1-Math.exp(-t*10)),this.kp.sil(this.t),(this.gt-=t)<=0){this.gt=.14;let l=this.kx(e.c.position);this.kp.yaz({hiz:Math.max(0,Math.round(this.gercek??e.v*3.6)),limit:this.mod==="yaris"||this.o.canli?0:this.limit,guc:Yt(e.a/7,-1,1),km:(this.yolu/1e3).toFixed(1).replace(".",","),yol:this.path,nok:l,yer:this.H.ad,hava:this.havaAd||"",saat:new Date().toTimeString().slice(0,5)})}}mapFit(){let e=this.Y.P,t=1e9,i=-1e9,n=1e9,r=-1e9;for(let o of e)t=Math.min(t,o.x),i=Math.max(i,o.x),n=Math.min(n,o.z),r=Math.max(r,o.z);let s=88/Math.max(i-t,r-n);this.kx=o=>[50+(o.x-(t+i)/2)*s,50+(o.z-(n+r)/2)*s],this.path="M"+e.filter((o,l)=>l%6===0).map(o=>this.kx(o).map(l=>l.toFixed(1)).join(" ")).join("L")+"Z"}akis(e){var n,r,s,o,l;let t=this.cars[0],i=this.Y;if(this.hal==="geri"){if(this.bekle)return;this.geri-=e,this.geri<=0&&(this.hal="sur",(n=this.olay)==null||n.call(this,"basla"));return}if(this.hal==="sur"){this.sure+=e,this.yolu+=t.v*e,this.gucta=this.in.guc&&this.guc>.02&&t.v>8?1:0,this.arka=0;for(let c of this.cars)if(!c.me&&!c.ters){let h=(c.s-t.s+i.L*1.5)%i.L-i.L/2;h>5&&h<20&&Math.abs(c.x-t.x)<1.5&&t.v>18&&(this.arka=1)}if(this.mod==="yaris"){if(this.guc=Yt(this.guc+e*(this.gucta?-.34:(this.arka?.13:0)+Math.min(.16,Math.abs(t.kay||0)*.7)+.012),0,1),t.lap>this.turlar.length){let c=this.sure-this.turlar.reduce((h,u)=>h+u,0);this.turlar.push(c),(r=this.olay)==null||r.call(this,"tur",c),t.lap>=this.turSay&&(this.bitis={dizi:this.dizi(),sira:this.sira(),sure:this.sure,tur:Math.min(...this.turlar)},this.hal="bitti",(s=this.olay)==null||s.call(this,"bitti",this.bitis))}}else{(this.o.canli||t.v*3.6<this.limit*1.1)&&!this.carpma&&!t.dis?(this.temiz+=t.v*e,t.v>3&&(this.puan+=t.v*e*.1*this.kat)):this.temiz=Math.max(0,this.temiz-e*260);let h=1+Math.min(4,Math.floor(this.temiz/500));h!==this.kat&&(h>this.kat&&((o=this.olay)==null||o.call(this,"kat",h)),this.kat=h)}if(!this.o.canli){for(let c of this.cars)if(!c.me&&!c.ters){let h=(c.s-t.s+i.L*1.5)%i.L-i.L/2;c.ds>0&&c.ds<30&&h<=0&&h>-30?this.gecti=(this.gecti||0)+1:c.ds<=0&&c.ds>-30&&h>0&&h<30&&(this.gecti=Math.max(0,(this.gecti||0)-1)),c.ds=h}}if(this.o.canli)this.trafik(e);else for(let c of this.cars)if(c.ters){let h=(c.s-t.s+i.L*1.5)%i.L-i.L/2;c.dt0>0&&c.dt0<20&&h<=0&&((l=this.olay)==null||l.call(this,"karsi",c)),c.dt0=h}this.carpma&&(this.carpma=Math.max(0,this.carpma-e))}}yolVer(e){if(this.mod!=="surus"||this.o.canli)return;let t=this.cars[0],i=this.Y.L,n=null,r=e;for(let s of this.cars)if(!s.me&&!s.ters){let o=(s.s-t.s+i*1.5)%i-i/2;o>3&&o<r&&(r=o,n=s)}n&&(n.yv=5)}selektor(){this.sel=.62,this.yolVer(80)}trafik(e){var l;let t=this.cars[0],i=this.Y.L,n=t.v,r=this.serit,s=this.sagx,o=60;this.ara=Math.max(0,(this.ara||0)-e);for(let c of this.cars)c.me||(c.d=(c.s-t.s+i*1.5)%i-i/2,c.kur&&(o=Math.max(o,c.d)));for(let c of this.cars)if(!c.me&&((!c.kur||c.d<-45||c.d>640)&&(o+=26+(c.no*37+(c.sefer=(c.sefer||0)+1)*53)%46,c.kur=1,c.d=o,c.s=(t.s+o)%i,c.sola=(c.no+c.sefer)%2===0,c.x=c.tx=c.sola?r:s,c.psi=0,c.cek=0,c.oran=(c.sola?.66:.6)+(c.no*7+c.sefer*5)%10*.012,c.v=n*c.oran),c.vt=n<.8?0:Math.min(n*c.oran,36),!(c.d<=0)))if(c.sola){if(!c.cek&&c.d<Math.max(34,n*3.6)&&n>2.5&&!this.ara?(c.cek=.75,this.ara=2.2,this.sel=.62,(l=this.olay)==null||l.call(this,"selek")):c.cek>0&&(c.cek-=e)<=0&&(c.cek=-1),c.cek<0){let h=0;for(let u of this.cars)u!==c&&!u.me&&!u.sola&&Math.abs(u.d-c.d)<11&&(h=u.d>c.d?-1:1);h?c.vt=n+2:(c.sola=0,c.tx=s)}c.d<10+n*.55&&(c.vt=Math.max(c.vt,n+1.5))}else c.d<14+n*.4&&Math.abs(c.x-r)<2.1&&(c.vt=Math.max(c.vt,n+1))}kivir(){var n;let e=this.cam.projectionMatrix.elements,t=0,i=0;if((n=this.o)!=null&&n.canli&&this.mod!=="garaj"){let r=this.Y,s=this.cars[0],o=r.at(s.s,s.x,new R),l=r.yaw,c=Math.sin(l),h=Math.cos(l),u=g=>{let b=r.at(s.s+g,s.x,new R).sub(o),y=Math.max(g*.5,b.x*c+b.z*h);return[y,(-.5*(this.kr||0)*y*y-(-b.x*h+b.z*c))/(y*y)]},[d,p]=u(55),[m,x]=u(135);i=(x-p)/Math.max(20,m-d),t=p-i*d;let f=this.w.gok;if(f){if(this.ya!=null){let g=l-this.ya;g=Math.atan2(Math.sin(g),Math.cos(g)),f.rotation.y+=g}f.rotation.y-=(this.kr||0)*s.v*(this.kdt||0),this.ya=l}let v=Math.abs(22500*(t+i*150))>14;v!==this.gen&&(this.gen=v,this.sc.traverse(g=>{g.isMesh&&(g.kes??=g.frustumCulled)&&(g.frustumCulled=!v)}))}e[12]=t,e[13]=i}dizi(){let e=this.Y.L;return this.cars.map((t,i)=>[i,t.s+t.lap*e]).sort((t,i)=>i[1]-t[1]).map(t=>t[0])}sira(){let e=this.cars[0];return 1+this.cars.filter(t=>!t.me&&!t.ters&&t.s+t.lap*this.Y.L>e.s+e.lap*this.Y.L).length}kurtar(){var i;let e=this.cars[0],t=this.kime;e.x=this.mod==="yaris"?Yt(e.x,-this.H.w*.25,this.H.w*.25):this.serit,e.psi=e.kay=e.st=0,e.v=Math.max(e.v,9),e.hay=2.6,this.kurt=this.tikan=this.carpma=0,this.kime=null,t&&!t.uzak&&(t.s=(e.s-16+this.Y.L)%this.Y.L,t.x=t.tx,t.psi=0,t.v=t.vt),this.cp=null,(i=this.olay)==null||i.call(this,"kurtar")}uzakAl(e,t){var n;let i=(n=this.cars)==null?void 0:n[e];i!=null&&i.uzak&&t&&(i.h={m:t[0],x:t[1],v:t[2],psi:t[3],st:t[4],a:t[5],kay:t[6]})}uzakVer(e){let t=this.cars[e];return[t.s+t.lap*this.Y.L,t.x,t.v,t.psi,t.st,t.a||0,t.kay||0].map(i=>+i.toFixed(3))}uzakAdim(e,t){let i=e.h,n=this.Y.L;if(!i)return;i.m+=i.v*t;let r=e.s+e.lap*n,s=i.m-r,o=1-Math.exp(-t*7);r=Math.abs(s)>30?i.m:r+i.v*t+s*o,e.lap=Math.floor(r/n),e.s=r-e.lap*n,e.x=vi(e.x,i.x,o),e.psi=vi(e.psi,i.psi,o),e.st=vi(e.st,i.st,o),e.kay=vi(e.kay||0,i.kay,o),e.v=i.v,e.a=i.a,e.spin+=e.v*t/.325}takili(e){let t=this.cars[0];if(t.hay>0&&(t.hay-=e),!(this.hal!=="sur"||this.o.canli||this.o.auto)){if(this.kurt>0&&(this.kurt-=e)<=0){this.kurtar();return}this.tikan=t.v<2.2&&this.in.gas&&!this.in.fren&&this.sure>3?this.tikan+e:0,this.tikan>1.6&&this.kurtar()}}step(e){var h;this.takili(e),this.t+=e,this.akis(e);let t=this.hal==="geri",i=this.hal==="bitti",n=this.cars[0],r=n.s+n.lap*this.Y.L,s=this.Y,o=this.H,l=this.mod==="yaris",c=this.o.auto;for(let u of this.cars){if(u.uzak){this.uzakAdim(u,e);continue}let d=u.ters?-1:1;s.at(u.s,0,this.tmp||=new R);let p=s.k*d,m,x,f=0;for(let g=0;g<9;g++)f=Math.max(f,Math.abs(s.K[(Math.floor(u.s/s.d)+d*g*4+s.N*9)%s.N]));if(t){u.v=0,u.a=0;continue}if(u.me&&this.o.canli){let g=this.o;g.dn=vi(g.dn||0,g.don||0,1-Math.exp(-e*2.4)),g.don=(g.don||0)*Math.exp(-e*.25),this.kr=vi(this.kr||0,u.v>1.5?Yt(g.dn/Math.max(3,u.v),-.024,.024):0,1-Math.exp(-e*4)),m=p*u.v+(Yt((u.x-(g.tx??u.tx0??(u.tx0=u.x)))*.07,-.1,.1)-u.psi)*4,x=Yt(((g.hiz??0)-u.v)*1.6,-9,7),u.st=vi(u.st,Yt(-this.kr*70,-1.5,1.5),1-Math.exp(-e*8))}else if(u.me&&!c&&!i){u.st=vi(u.st,this.in.steer,1-Math.exp(-e*7));let g=-u.st*Math.min(1.15,13.5/Math.max(6,u.v))*Yt(u.v/5,0,1)+p*u.v*(l?.35:.85)*(1-Math.min(1,Math.abs(u.st)*1.6)),b=10.8*this.tut*(1-this.in.fren*.25)/Math.max(5,u.v),y=Math.abs(g)/b;m=y>1?Math.sign(g)*b*1.04:g,u.kay=vi(u.kay||0,y>1?Math.sign(g)*Math.min(.42,(y-1)*.55+this.in.fren*.12):0,1-Math.exp(-e*(y>1?3.2:4.5))),u.v-=Math.abs(u.kay)*5.5*e,x=this.in.gas*(7.6+this.gucta*5.5)*(1-u.v/(l?45+this.gucta*7+this.arka*2:47))-this.in.fren*12-.25-(this.in.gas||this.in.fren?0:1.1),l||(x=Math.min(x,(this.limit/3.6-u.v)*1.4)),this.o.hiz!=null&&(x=(this.o.hiz-u.v)*1.2)}else{let g=u.me?this.o.vt??40:u.vt;l&&!c&&!u.me&&!i&&(g*=1+Yt((r-(u.s+u.lap*s.L))/900,-.06,.07)),i&&(g=Math.min(g,24)),g=this.o.canli?g:Math.min(g,Math.sqrt(9.5*(this.tut??1)*(l&&!u.me&&!c?this.zk:1)/Math.max(.0012,f)));let b=u.me?this.o.tx??u.tx0??(u.tx0=u.x):u.tx;u.yv>0&&(u.yv-=e,g+=5,b=o.lanes===4?5.25:b+1.05);for(let E of this.cars)if(E!==u&&!E.ters==!u.ters){let _=((E.s-u.s)*d+s.L*1.5)%s.L-s.L/2;_>0&&_<9+u.v*.5&&Math.abs(E.x-u.x)<1.9&&(l?b=E.x>0?E.x-2.6:E.x+2.6:g=Math.min(g,E.v*(_<12?.85:1)))}let y=Yt((u.x-b)*d*.07,-.12,.12);m=p*u.v+(y-u.psi)*3.2,x=Yt((g-u.v)*1.6,-9,6.5),u.st=vi(u.st,Yt(-m*Math.max(6,u.v)/11,-1,1),.2)}u.a=x,u.v=Math.max(0,u.v+x*e),u.psi+=(m-p*u.v)*e,u.me&&!c&&(u.psi*=Math.exp(-e*.9)),u.x-=Math.sin(u.psi)*u.v*e*d,u.s+=Math.cos(u.psi)*u.v*e*d;let v=o.w/2-(this.w.tk?1.05:.4);u.dis=Math.abs(u.x)>v-.05,Math.abs(u.x)>v&&(u.x=Math.sign(u.x)*v,u.psi*=.3,u.me&&!c&&(u.v*=Math.exp(-e*1.4))),u.s>s.L?(u.s-=s.L,u.lap++):u.s<0&&(u.s+=s.L),u.spin+=u.v*e/.325,u.roll=vi(u.roll,Yt(-(u.me&&this.o.canli?this.kr*u.v:m)*u.v*.0052,-.07,.07),1-Math.exp(-e*6))}for(let u=0;u<this.cars.length;u++)for(let d=u+1;d<this.cars.length;d++){let p=this.cars[u],m=this.cars[d],x=(m.s-p.s+s.L*1.5)%s.L-s.L/2,f=m.x-p.x;if(Math.abs(x)<4.6&&Math.abs(f)<1.85){if(p.hay>0||m.hay>0)continue;if(this.o.canli){let v=p.me?m:m.me||x>0?p:m;v.x+=(v===m?1:-1)*(Math.sign(f)||1)*.02;continue}if((p.me||m.me)&&!this.carpma&&Math.abs(p.v-m.v)+(p.ters!==m.ters?9:0)>3&&(this.carpma=1,(h=this.olay)==null||h.call(this,"carp")),4.6-Math.abs(x)<(1.85-Math.abs(f))*2){let v=x>0?p:m,g=v===p?m:p;if(p.ters!==m.ters)p.v*=.5,m.v*=.5,(p.me||m.me)&&!this.kurt&&(this.kurt=.8,this.kime=p.me?m:p);else{let b=v.v;v.v=Math.min(v.v,g.v*.92),g.v=Math.max(g.v,b*.9)}v.s-=(4.6-Math.abs(x))*(v.ters?-1:1)*.5}else{let v=(1.85-Math.abs(f))/2*(Math.sign(f)||1);p.x-=v,m.x+=v}}}}yerlestir(e){this.kdt=e;let t=this.Y,i=new R;for(let x of this.cars){t.at(x.s,x.x,i),x.c.position.copy(i);let f=x.c.userData;x.c.rotation.set(-t.pitch*(x.ters?-1:1),t.yaw+(x.ters?Math.PI:0)+x.psi*1+(x.me?-x.st*.035+(x.kay||0):0),0),f.tilt.rotation.set(Yt(-x.a*.0035,-.03,.03),0,x.roll),f.u.brake.value=x.a<-2.2?1:0;for(let v of f.wheels)v.s.rotation.x=x.spin,v.f&&(v.w.rotation.y=-Yt(x.st,-1,1)*.34)}let n=this.cars[0],r=this.cam,s=n.c.rotation.y-(n.kay||0)*.72,o=this.o.cam||"arka",l=new R(Math.sin(s),0,Math.cos(s)),c=new R(-l.z,0,l.x),h=n.c.position,u={arka:[-6.9,2.15,0,9,.95],alcak:[-5.6,.95,1.9,6,.85],yan:[-4.4,1.25,4.1,3.2,.7],on:[7.2,1.05,2.9,-2,.75],kus:[-15,8.5,0,14,0]}[o==="ic"?"arka":o],d=h.clone().addScaledVector(l,u[0]-n.v*(o==="arka"?.012:0)).addScaledVector(c,u[2]);if(d.y+=u[1],this.hal==="geri"&&o==="arka"){let x=Yt(this.geri/3.6,0,1),f=x*x*2.2;d.sub(h).applyAxisAngle(new R(0,1,0),f).multiplyScalar(1-.2*x).add(h),d.y-=x*.7}let p=h.clone().addScaledVector(l,u[3]);if(p.y+=u[4],o==="arka"&&this.o.canli)p.addScaledVector(c,-(this.kr||0)*60);else if(o==="arka"){let x=new R;t.at(n.s+16+n.v*.35,n.x*.7,x),p.lerp(x.setY(x.y+.9),.55)}if(this.ic)this.goz(n,e);else{if(this.cp?(this.cp.lerp(d,1-Math.exp(-e*11)),this.cl.lerp(p,1-Math.exp(-e*9))):(this.cp=d,this.cl=p),r.position.copy(this.cp),r.up.set(Math.sin(n0(n.st)*.02),1,0),r.lookAt(this.cl),(n.dis||this.gucta||this.carpma)&&n.v>6&&!this.o.canli){let f=n.dis?.05:this.carpma?.09*this.carpma:.015;r.position.x+=(Math.random()-.5)*f,r.position.y+=(Math.random()-.5)*f}let x=52+Yt(n.v,0,55)*.42+(this.fg=vi(this.fg||0,this.gucta*9,1-Math.exp(-e*4)));Math.abs(x-r.fov)>.05&&(r.fov=x,r.updateProjectionMatrix())}if(this.sel>0||this.selS){this.sel-=e;let x=this.sel>0&&this.sel%.31>.13,f=n.c.userData.far;this.selS=this.sel>0,f.m.emissiveIntensity=f.taban*(x?3:1),this.far&&(this.farG??=this.far.intensity,this.far.intensity=this.farG*(x?2.6:1))}this.far&&(this.far.position.copy(h).addScaledVector(l,2.1),this.far.position.y+=.75,this.far.target.position.copy(h).addScaledVector(l,26),this.far.target.position.y+=.1,this.stop.position.copy(h).addScaledVector(l,-3.1),this.stop.position.y+=.7);let m=l.clone().multiplyScalar(n.v);for(let x of this.w.up)x(this.t,r.position,h,m)}ciz(){this.kivir();let e=this.comp.uniforms;for(let t of this.sc.userData.yakin||[])t[0].visible=Math.hypot(t[1]-this.cam.position.x,t[2]-this.cam.position.z)<t[3];e.hiz.value=this.mod==="garaj"||this.ic?0:Yt((this.cars[0].v-12)/40,0,1)+(this.fg||0)*.06,e.poz.value=this.poz??this.ex??1.12,this.duz?this.ren.render(this.sc,this.cam):this.comp.ciz(this.sc,this.cam)}},n0=a=>a;var a0={cevir:'<path fill="currentColor" d="M9.35 16.8q-3.2-.425-5.275-1.75T2 12q0-2.075 2.888-3.537T12 7t7.113 1.463T22 12q0 1.4-1.362 2.538t-3.613 1.787q-.4.125-.712-.112T16 15.574q0-.45.263-.8t.687-.5q1.5-.5 2.275-1.137T20 12q0-.8-2.138-1.9T12 9t-5.863 1.1T4 12q0 .6 1.275 1.438T8.9 14.7l-.6-.6q-.275-.275-.275-.7t.275-.7t.7-.275t.7.275l2.6 2.6q.3.3.3.7t-.3.7l-2.6 2.6q-.275.275-.687.288T8.3 19.3q-.275-.275-.288-.687t.263-.713z"/>',kalem:'<path fill="currentColor" d="M4 21q-.425 0-.712-.288T3 20v-2.425q0-.4.15-.763t.425-.637L16.2 3.575q.3-.275.663-.425t.762-.15t.775.15t.65.45L20.425 5q.3.275.437.65T21 6.4q0 .4-.138.763t-.437.662l-12.6 12.6q-.275.275-.638.425t-.762.15zM17.6 7.8L19 6.4L17.6 5l-1.4 1.4z"/>',ayar:'<path fill="currentColor" d="M10.825 22q-.675 0-1.162-.45t-.588-1.1L8.85 18.8q-.325-.125-.612-.3t-.563-.375l-1.55.65q-.625.275-1.25.05t-.975-.8l-1.175-2.05q-.35-.575-.2-1.225t.675-1.075l1.325-1Q4.5 12.5 4.5 12.337v-.675q0-.162.025-.337l-1.325-1Q2.675 9.9 2.525 9.25t.2-1.225L3.9 5.975q.35-.575.975-.8t1.25.05l1.55.65q.275-.2.575-.375t.6-.3l.225-1.65q.1-.65.588-1.1T10.825 2h2.35q.675 0 1.163.45t.587 1.1l.225 1.65q.325.125.613.3t.562.375l1.55-.65q.625-.275 1.25-.05t.975.8l1.175 2.05q.35.575.2 1.225t-.675 1.075l-1.325 1q.025.175.025.338v.674q0 .163-.05.338l1.325 1q.525.425.675 1.075t-.2 1.225l-1.2 2.05q-.35.575-.975.8t-1.25-.05l-1.5-.65q-.275.2-.575.375t-.6.3l-.225 1.65q-.1.65-.587 1.1t-1.163.45zm1.225-6.5q1.45 0 2.475-1.025T15.55 12t-1.025-2.475T12.05 8.5q-1.475 0-2.488 1.025T8.55 12t1.013 2.475T12.05 15.5"/>',tamam:'<path fill="currentColor" d="m10.6 13.8l-2.15-2.15q-.275-.275-.7-.275t-.7.275t-.275.7t.275.7L9.9 15.9q.3.3.7.3t.7-.3l5.65-5.65q.275-.275.275-.7t-.275-.7t-.7-.275t-.7.275zM12 22q-2.075 0-3.9-.788t-3.175-2.137T2.788 15.9T2 12t.788-3.9t2.137-3.175T8.1 2.788T12 2t3.9.788t3.175 2.137T21.213 8.1T22 12t-.788 3.9t-2.137 3.175t-3.175 2.138T12 22"/>',korna:'<path fill="currentColor" d="M21 13h-2q-.425 0-.712-.288T18 12t.288-.712T19 11h2q.425 0 .713.288T22 12t-.288.713T21 13m-4.4 3.8q.25-.35.65-.4t.75.2l1.6 1.2q.35.25.4.65t-.2.75t-.65.4t-.75-.2l-1.6-1.2q-.35-.25-.4-.65t.2-.75m3-10.6L18 7.4q-.35.25-.75.2t-.65-.4t-.2-.75t.4-.65l1.6-1.2q.35-.25.75-.2t.65.4t.2.75t-.4.65M5 15H4q-.825 0-1.412-.587T2 13v-2q0-.825.588-1.412T4 9h4l3.475-2.1q.5-.3 1.013 0t.512.875v8.45q0 .575-.513.875t-1.012 0L8 15H7v3q0 .425-.288.713T6 19t-.712-.288T5 18zm9 .35v-6.7q.675.6 1.088 1.463T15.5 12t-.413 1.888T14 15.35"/>',ikili:'<path fill="currentColor" d="M1 17.2q0-.85.438-1.562T2.6 14.55q1.55-.775 3.15-1.162T9 13t3.25.388t3.15 1.162q.725.375 1.163 1.088T17 17.2v.8q0 .825-.587 1.413T15 20H3q-.825 0-1.412-.587T1 18zM18.45 20q.275-.45.413-.962T19 18v-1q0-1.1-.612-2.113T16.65 13.15q1.275.15 2.4.513t2.1.887q.9.5 1.375 1.112T23 17v1q0 .825-.587 1.413T21 20zM6.175 10.825Q5 9.65 5 8t1.175-2.825T9 4t2.825 1.175T13 8t-1.175 2.825T9 12t-2.825-1.175m11.65 0Q16.65 12 15 12q-.275 0-.7-.062t-.7-.138q.675-.8 1.038-1.775T15 8t-.362-2.025T13.6 4.2q.35-.125.7-.163T15 4q1.65 0 2.825 1.175T19 8t-1.175 2.825"/>',selek:'<path fill="currentColor" d="M13 4.8c-4 0-4 14.4 0 14.4s9-2.7 9-7.2s-5-7.2-9-7.2m.1 12.4C12.7 16.8 12 15 12 12s.7-4.8 1.1-5.2C16 6.9 20 8.7 20 12s-4 5.1-6.9 5.2M2 5h7.5c-.2.4-.5.8-.6 1.4c-.1.2-.1.4-.2.6H2zm6 6H2V9h6.2c-.1.6-.1 1.3-.2 2m.7 6c.2.8.5 1.4.9 2H2.1v-2zm-.5-2H2v-2h6c.1.7.1 1.4.2 2"/>',bayrak:'<path fill="currentColor" d="M9 6h2V4H9zm4 0V4h2v2zm-4 8v-2h2v2zm8-4V8h2v2zm0 4v-2h2v2zm-4 0v-2h2v2zm4-8V4h2v2zm-6 2V6h2v2zM5.288 19.713Q5 19.425 5 19V5q0-.425.288-.712T6 4t.713.288T7 5v1h2v2H7v2h2v2H7v7q0 .425-.288.713T6 20t-.712-.288M15 12v-2h2v2zm-4 0v-2h2v2zm-2-2V8h2v2zm4 0V8h2v2zm2-2V6h2v2z"/>',yol:'<path fill="currentColor" d="M4.288 19.713Q4 19.425 4 19V5q0-.425.288-.712T5 4t.713.288T6 5v14q0 .425-.288.713T5 20t-.712-.288m7 0Q11 19.426 11 19v-2q0-.425.288-.712T12 16t.713.288T13 17v2q0 .425-.288.713T12 20t-.712-.288m7 0Q18 19.426 18 19V5q0-.425.288-.712T19 4t.713.288T20 5v14q0 .425-.288.713T19 20t-.712-.288m-7-6Q11 13.425 11 13v-2q0-.425.288-.712T12 10t.713.288T13 11v2q0 .425-.288.713T12 14t-.712-.288m0-6Q11 7.426 11 7V5q0-.425.288-.712T12 4t.713.288T13 5v2q0 .425-.288.713T12 8t-.712-.288"/>',araba:'<path fill="currentColor" d="M6 19v.5q0 .625-.437 1.063T4.5 21t-1.062-.437T3 19.5v-7.15q0-.175.025-.35t.075-.325L4.975 6.35q.2-.6.725-.975T6.875 5h10.25q.65 0 1.175.375t.725.975l1.875 5.325q.05.15.075.325t.025.35v7.15q0 .625-.437 1.063T19.5 21t-1.062-.437T18 19.5V19zm-.2-9h12.4l-1.05-3H6.85zm1.7 6q.625 0 1.063-.437T9 14.5t-.437-1.062T7.5 13t-1.062.438T6 14.5t.438 1.063T7.5 16m9 0q.625 0 1.063-.437T18 14.5t-.437-1.062T16.5 13t-1.062.438T15 14.5t.438 1.063T16.5 16"/>',acik:'<path fill="currentColor" d="M11.288 4.713Q11 4.425 11 4V2q0-.425.288-.712T12 1t.713.288T13 2v2q0 .425-.288.713T12 5t-.712-.288M16.95 7.05q-.275-.275-.275-.687t.275-.713l1.4-1.425q.3-.3.712-.3t.713.3q.275.275.275.7t-.275.7L18.35 7.05q-.275.275-.7.275t-.7-.275M20 13q-.425 0-.713-.288T19 12t.288-.712T20 11h2q.425 0 .713.288T23 12t-.288.713T22 13zm-8.712 9.713Q11 22.425 11 22v-2q0-.425.288-.712T12 19t.713.288T13 20v2q0 .425-.288.713T12 23t-.712-.288M5.65 7.05l-1.425-1.4q-.3-.3-.3-.725t.3-.7q.275-.275.7-.275t.7.275L7.05 5.65q.275.275.275.7t-.275.7q-.3.275-.7.275t-.7-.275m12.7 12.725l-1.4-1.425q-.275-.3-.275-.712t.275-.688t.688-.275t.712.275l1.425 1.4q.3.275.288.7t-.288.725q-.3.3-.725.3t-.7-.3M2 13q-.425 0-.712-.288T1 12t.288-.712T2 11h2q.425 0 .713.288T5 12t-.288.713T4 13zm2.225 6.775q-.275-.275-.275-.7t.275-.7L5.65 16.95q.275-.275.687-.275t.713.275q.3.3.3.713t-.3.712l-1.4 1.4q-.3.3-.725.3t-.7-.3M7.75 16.25Q6 14.5 6 12t1.75-4.25T12 6t4.25 1.75T18 12t-1.75 4.25T12 18t-4.25-1.75"/>',bulut:'<path fill="currentColor" d="M6.5 20q-2.275 0-3.887-1.575T1 14.575q0-1.95 1.175-3.475T5.25 9.15q.625-2.3 2.5-3.725T12 4q2.925 0 4.963 2.038T19 11q1.725.2 2.863 1.488T23 15.5q0 1.875-1.312 3.188T18.5 20z"/>',yagmur:'<path fill="currentColor" d="M13.95 21.9q-.375.2-.762.063t-.588-.513l-1.5-3q-.2-.375-.062-.762t.512-.588t.763-.062t.587.512l1.5 3q.2.375.063.763t-.513.587m6 0q-.375.2-.762.063t-.588-.513l-1.5-3q-.2-.375-.062-.762t.512-.588t.763-.062t.587.512l1.5 3q.2.375.063.763t-.513.587m-12 0q-.375.2-.762.063T6.6 21.45l-1.5-3q-.2-.375-.062-.762t.512-.588t.763-.062t.587.512l1.5 3q.2.375.063.763t-.513.587M7.5 16q-2.275 0-3.887-1.612T2 10.5q0-2.075 1.375-3.625t3.4-1.825q.8-1.425 2.188-2.238T12 2q2.25 0 3.913 1.438t2.012 3.587q1.725.15 2.9 1.425T22 11.5q0 1.875-1.312 3.188T17.5 16z"/>',sis:'<path fill="currentColor" d="M18 19q-.425 0-.712-.288T17 18t.288-.712T18 17t.713.288T19 18t-.288.713T18 19M7 22q-.425 0-.712-.288T6 21t.288-.712T7 20t.713.288T8 21t-.288.713T7 22m-1-3q-.425 0-.712-.288T5 18t.288-.712T6 17h9q.425 0 .713.288T16 18t-.288.713T15 19zm4 3q-.425 0-.712-.288T9 21t.288-.712T10 20h7q.425 0 .713.288T18 21t-.288.713T17 22zm-2.5-6q-2.275 0-3.887-1.612T2 10.5q0-2.075 1.375-3.625t3.4-1.825q.8-1.425 2.188-2.238T12 2q2.25 0 3.913 1.438t2.012 3.587q1.725.15 2.9 1.425T22 11.5q0 1.875-1.312 3.188T17.5 16z"/>',kar:'<path fill="currentColor" d="M5.613 18.638q-.363-.363-.363-.888t.363-.888t.887-.362t.888.363t.362.887t-.363.888T6.5 19t-.888-.363m3 3q-.362-.362-.362-.887t.363-.888t.887-.362t.888.363t.362.887t-.363.888T9.5 22t-.888-.363m3-3q-.362-.362-.362-.887t.363-.888t.887-.362t.888.363t.362.887t-.363.888T12.5 19t-.888-.363m6 0q-.362-.362-.362-.887t.363-.888t.887-.362t.888.363t.362.887t-.363.888T18.5 19t-.888-.363m-3 3q-.362-.362-.362-.887t.363-.888t.887-.362t.888.363t.362.887t-.363.888T15.5 22t-.888-.363M7.5 15q-2.275 0-3.887-1.612T2 9.5q0-2.075 1.375-3.625t3.4-1.825q.8-1.425 2.188-2.238T12 1q2.25 0 3.913 1.438t2.012 3.587q1.725.15 2.9 1.425T22 10.5q0 1.875-1.312 3.188T17.5 15z"/>',gece:'<path fill="currentColor" d="M12.1 22q-2.1 0-3.937-.8t-3.2-2.162t-2.163-3.2T2 11.9q0-3.2 1.8-5.8t4.825-3.65q.55-.2 1.025.138t.45.912q-.075 2.125.675 4.05t2.25 3.425t3.425 2.25t4.05.675q.65-.025.963.438t.112 1.037q-1.1 3-3.687 4.813T12.1 22"/>',aksam:'<path fill="currentColor" d="M19.8 7.25q.275.275.275.7t-.275.7l-.725.725q-.3.3-.712.3t-.713-.3t-.287-.712t.312-.713l.725-.725q.3-.275.713-.262t.687.287M3 20q-.425 0-.712-.288T2 19t.288-.712T3 18h18q.425 0 .713.288T22 19t-.288.713T21 20zm9.713-15.712Q13 4.575 13 5v1q0 .425-.288.713T12 7t-.712-.288T11 6V5q0-.425.288-.712T12 4t.713.288M4.25 7.2q.275-.275.7-.275t.7.275l.725.725q.3.3.3.713t-.3.712q-.3.275-.725.275t-.7-.3L4.225 8.6q-.275-.3-.262-.712T4.25 7.2M5 16q0-2.925 2.038-4.962T12 9t4.963 2.038T19 16z"/>',gunduz:'<path fill="currentColor" d="M11.288 4.713Q11 4.425 11 4V2q0-.425.288-.712T12 1t.713.288T13 2v2q0 .425-.288.713T12 5t-.712-.288M16.95 7.05q-.275-.275-.275-.687t.275-.713l1.4-1.425q.3-.3.712-.3t.713.3q.275.275.275.7t-.275.7L18.35 7.05q-.275.275-.7.275t-.7-.275M20 13q-.425 0-.713-.288T19 12t.288-.712T20 11h2q.425 0 .713.288T23 12t-.288.713T22 13zm-8.712 9.713Q11 22.425 11 22v-2q0-.425.288-.712T12 19t.713.288T13 20v2q0 .425-.288.713T12 23t-.712-.288M5.65 7.05l-1.425-1.4q-.3-.3-.3-.725t.3-.7q.275-.275.7-.275t.7.275L7.05 5.65q.275.275.275.7t-.275.7q-.3.275-.7.275t-.7-.275m12.7 12.725l-1.4-1.425q-.275-.3-.275-.712t.275-.688t.688-.275t.712.275l1.425 1.4q.3.275.288.7t-.288.725q-.3.3-.725.3t-.7-.3M2 13q-.425 0-.712-.288T1 12t.288-.712T2 11h2q.425 0 .713.288T5 12t-.288.713T4 13zm2.225 6.775q-.275-.275-.275-.7t.275-.7L5.65 16.95q.275-.275.687-.275t.713.275q.3.3.3.713t-.3.712l-1.4 1.4q-.3.3-.725.3t-.7-.3M7.75 16.25Q6 14.5 6 12t1.75-4.25T12 6t4.25 1.75T18 12t-1.75 4.25T12 18t-4.25-1.75"/>',guc:'<path fill="currentColor" d="M9 15H5.9q-.6 0-.888-.537t.063-1.038l7.475-10.75q.25-.35.65-.487t.825.012t.625.525t.15.8L14 10h3.875q.65 0 .913.575t-.163 1.075L10.4 21.5q-.275.325-.675.425t-.775-.075t-.587-.537t-.163-.788z"/>',kupa:'<path fill="currentColor" d="M7 10.8V7H5v1q0 .95.55 1.713T7 10.8m10 0q.9-.325 1.45-1.088T19 8V7h-2zM11 19v-3.1q-1.225-.275-2.187-1.037T7.4 12.95q-1.875-.225-3.137-1.637T3 8V7q0-.825.588-1.412T5 5h2q0-.825.588-1.412T9 3h6q.825 0 1.413.588T17 5h2q.825 0 1.413.588T21 7v1q0 1.9-1.263 3.313T16.6 12.95q-.45 1.15-1.412 1.913T13 15.9V19h3q.425 0 .713.288T17 20t-.288.713T16 21H8q-.425 0-.712-.288T7 20t.288-.712T8 19z"/>',yine:'<path fill="currentColor" d="M9.825 20.7q-2.575-.725-4.2-2.837T4 13q0-1.425.475-2.713t1.35-2.362q.275-.3.675-.313t.725.313q.275.275.288.675t-.263.75q-.6.775-.925 1.7T6 13q0 2.025 1.188 3.613t3.062 2.162q.325.1.538.375t.212.6q0 .5-.35.788t-.825.162m4.35 0q-.475.125-.825-.175t-.35-.8q0-.3.213-.575t.537-.375q1.875-.6 3.063-2.175T18 13q0-2.5-1.75-4.25T12 7h-.075l.4.4q.275.275.275.7t-.275.7t-.7.275t-.7-.275l-2.1-2.1q-.15-.15-.212-.325T8.55 6t.063-.375t.212-.325l2.1-2.1q.275-.275.7-.275t.7.275t.275.7t-.275.7l-.4.4H12q3.35 0 5.675 2.325T20 13q0 2.725-1.625 4.85t-4.2 2.85"/>',foto:'<path fill="currentColor" d="M12 17.5q1.875 0 3.188-1.312T16.5 13t-1.312-3.187T12 8.5T8.813 9.813T7.5 13t1.313 3.188T12 17.5m0-2q-1.05 0-1.775-.725T9.5 13t.725-1.775T12 10.5t1.775.725T14.5 13t-.725 1.775T12 15.5M4 21q-.825 0-1.412-.587T2 19V7q0-.825.588-1.412T4 5h3.15L8.4 3.65q.275-.3.663-.475T9.875 3h4.25q.425 0 .813.175t.662.475L16.85 5H20q.825 0 1.413.588T22 7v12q0 .825-.587 1.413T20 21z"/>',canli:'<path fill="currentColor" d="M4 12q0 1.4.425 2.638t1.225 2.237q.275.35.275.763t-.3.712t-.725.288t-.7-.363q-1.05-1.3-1.625-2.887T2 12t.575-3.4T4.2 5.725q.275-.35.7-.363t.725.288t.3.712t-.275.763q-.8 1.025-1.225 2.263T4 12m4 0q0 .575.15 1.088t.425.962q.225.35.213.775t-.313.725t-.725.288t-.65-.363q-.525-.725-.812-1.625T6 12q0-.975.288-1.862T7.1 8.525q.25-.35.663-.35t.712.3t.313.713t-.213.762q-.275.45-.425.963T8 12m2.588 1.413Q10 12.825 10 12t.588-1.412T12 10t1.413.588T14 12t-.587 1.413T12 14t-1.412-.587M16 12q0-.575-.15-1.088t-.425-.962q-.225-.35-.2-.775t.325-.725t.7-.287t.65.362q.525.725.813 1.613T18 12q0 .95-.288 1.85t-.812 1.625q-.225.35-.65.35t-.725-.3t-.312-.712t.212-.763q.275-.45.425-.962T16 12m4 0q0-1.4-.425-2.637T18.35 7.125q-.275-.35-.288-.763t.288-.712t.738-.288t.712.363Q20.85 7 21.425 8.6T22 12t-.575 3.388t-1.625 2.887q-.275.35-.7.363t-.725-.288t-.3-.712t.275-.763q.8-1.025 1.225-2.262T20 12"/>',dur:'<path fill="currentColor" d="M16 19q-.825 0-1.412-.587T14 17V7q0-.825.588-1.412T16 5t1.413.588T18 7v10q0 .825-.587 1.413T16 19m-8 0q-.825 0-1.412-.587T6 17V7q0-.825.588-1.412T8 5t1.413.588T10 7v10q0 .825-.587 1.413T8 19"/>',oyna:'<path fill="currentColor" d="M8 17.175V6.825q0-.425.3-.713t.7-.287q.125 0 .263.037t.262.113l8.15 5.175q.225.15.338.375t.112.475t-.112.475t-.338.375l-8.15 5.175q-.125.075-.262.113T9 18.175q-.4 0-.7-.288t-.3-.712"/>',sol:'<path fill="currentColor" d="m10.8 12l3.9 3.9q.275.275.275.7t-.275.7t-.7.275t-.7-.275l-4.6-4.6q-.15-.15-.212-.325T8.425 12t.063-.375t.212-.325l4.6-4.6q.275-.275.7-.275t.7.275t.275.7t-.275.7z"/>',sag:'<path fill="currentColor" d="M12.6 12L8.7 8.1q-.275-.275-.275-.7t.275-.7t.7-.275t.7.275l4.6 4.6q.15.15.213.325t.062.375t-.062.375t-.213.325l-4.6 4.6q-.275.275-.7.275t-.7-.275t-.275-.7t.275-.7z"/>',ayar:'<path fill="currentColor" d="M10.825 22q-.675 0-1.162-.45t-.588-1.1L8.85 18.8q-.325-.125-.612-.3t-.563-.375l-1.55.65q-.625.275-1.25.05t-.975-.8l-1.175-2.05q-.35-.575-.2-1.225t.675-1.075l1.325-1Q4.5 12.5 4.5 12.337v-.675q0-.162.025-.337l-1.325-1Q2.675 9.9 2.525 9.25t.2-1.225L3.9 5.975q.35-.575.975-.8t1.25.05l1.55.65q.275-.2.575-.375t.6-.3l.225-1.65q.1-.65.588-1.1T10.825 2h2.35q.675 0 1.163.45t.587 1.1l.225 1.65q.325.125.613.3t.562.375l1.55-.65q.625-.275 1.25-.05t.975.8l1.175 2.05q.35.575.2 1.225t-.675 1.075l-1.325 1q.025.175.025.338v.674q0 .163-.05.338l1.325 1q.525.425.675 1.075t-.2 1.225l-1.2 2.05q-.35.575-.975.8t-1.25-.05l-1.5-.65q-.275.2-.575.375t-.6.3l-.225 1.65q-.1.65-.587 1.1t-1.163.45zm1.225-6.5q1.45 0 2.475-1.025T15.55 12t-1.025-2.475T12.05 8.5q-1.475 0-2.488 1.025T8.55 12t1.013 2.475T12.05 15.5"/>',yildiz:'<path fill="currentColor" d="m12 17.275l-4.15 2.5q-.275.175-.575.15t-.525-.2t-.35-.437t-.05-.588l1.1-4.725L3.775 10.8q-.25-.225-.312-.513t.037-.562t.3-.45t.55-.225l4.85-.425l1.875-4.45q.125-.3.388-.45t.537-.15t.537.15t.388.45l1.875 4.45l4.85.425q.35.05.55.225t.3.45t.038.563t-.313.512l-3.675 3.175l1.1 4.725q.075.325-.05.588t-.35.437t-.525.2t-.575-.15z"/>',sure:'<path fill="currentColor" d="M10 3q-.425 0-.712-.288T9 2t.288-.712T10 1h4q.425 0 .713.288T15 2t-.288.713T14 3zm2.713 10.713Q13 13.425 13 13V9q0-.425-.288-.712T12 8t-.712.288T11 9v4q0 .425.288.713T12 14t.713-.288m-4.2 7.576q-1.638-.713-2.863-1.938t-1.937-2.863T3 13t.713-3.488T5.65 6.65t2.863-1.937T12 4q1.55 0 2.975.5t2.675 1.45l.7-.7q.275-.275.7-.275t.7.275t.275.7t-.275.7l-.7.7Q20 8.6 20.5 10.025T21 13q0 1.85-.713 3.488T18.35 19.35t-2.863 1.938T12 22t-3.488-.712"/>',temiz:'<path fill="currentColor" d="M11.25 22q-.825 0-1.662-.187t-1.713-.538q.3-3.025 1.75-5.65T13.35 11q-2.75 1.4-4.762 3.7t-2.813 5.25q-.1-.075-.187-.162L5.4 19.6q-1.175-1.175-1.787-2.625T3 13.95q0-1.7.675-3.25T5.55 7.95Q7.3 6.2 9.888 5.5t6.987-.5q.65.025 1.2.288t.975.687t.675.988t.3 1.212q.15 4.5-.525 7.025t-2.4 4.25q-1.225 1.225-2.738 1.888T11.25 22"/>',ses:'<path fill="currentColor" d="M19 11.975q0-2.075-1.1-3.787t-2.95-2.563q-.375-.175-.55-.537t-.05-.738q.15-.4.538-.575t.787 0Q18.1 4.85 19.55 7.063T21 11.974t-1.45 4.913t-3.875 3.287q-.4.175-.788 0t-.537-.575q-.125-.375.05-.737t.55-.538q1.85-.85 2.95-2.562t1.1-3.788M7 15H4q-.425 0-.712-.288T3 14v-4q0-.425.288-.712T4 9h3l3.3-3.3q.475-.475 1.088-.213t.612.938v11.15q0 .675-.612.938T10.3 18.3zm9.5-3q0 1.05-.475 1.988t-1.25 1.537q-.25.15-.513.013T14 15.1V8.85q0-.3.263-.437t.512.012q.775.625 1.25 1.575t.475 2"/>',sessiz:'<path fill="currentColor" d="M16.775 19.575q-.275.175-.55.325t-.575.275q-.375.175-.762 0t-.538-.575q-.15-.375.038-.737t.562-.538q.1-.05.188-.1t.187-.1L12 14.8v2.775q0 .675-.612.938T10.3 18.3L7 15H4q-.425 0-.712-.288T3 14v-4q0-.425.288-.712T4 9h2.2L2.1 4.9q-.275-.275-.275-.7t.275-.7t.7-.275t.7.275l17 17q.275.275.275.7t-.275.7t-.7.275t-.7-.275zm2.225-7.6q0-2.075-1.1-3.787t-2.95-2.563q-.375-.175-.55-.537t-.05-.738q.15-.4.538-.575t.787 0Q18.1 4.85 19.55 7.05T21 11.975q0 .825-.15 1.638t-.425 1.562q-.2.55-.612.688t-.763.012t-.562-.45t-.013-.75q.275-.65.4-1.312T19 11.975m-4.225-3.55Q15.6 8.95 16.05 10t.45 2v.25q0 .125-.025.25q-.05.325-.35.425t-.55-.15L14.3 11.5q-.15-.15-.225-.337T14 10.775V8.85q0-.3.263-.437t.512.012M9.75 6.95Q9.6 6.8 9.6 6.6t.15-.35l.55-.55q.475-.475 1.087-.213t.613.938V8q0 .35-.3.475t-.55-.125z"/>',kapat:'<path fill="currentColor" d="m12 13.4l-4.9 4.9q-.275.275-.7.275t-.7-.275t-.275-.7t.275-.7l4.9-4.9l-4.9-4.9q-.275-.275-.275-.7t.275-.7t.7-.275t.7.275l4.9 4.9l4.9-4.9q.275-.275.7-.275t.7.275t.275.7t-.275.7L13.4 12l4.9 4.9q.275.275.275.7t-.275.7t-.7.275t-.7-.275z"/>',ev:'<path fill="currentColor" d="M4 19v-9q0-.475.213-.9t.587-.7l6-4.5q.525-.4 1.2-.4t1.2.4l6 4.5q.375.275.588.7T20 10v9q0 .825-.588 1.413T18 21h-3q-.425 0-.712-.288T14 20v-5q0-.425-.288-.712T13 14h-2q-.425 0-.712.288T10 15v5q0 .425-.288.713T9 21H6q-.825 0-1.412-.587T4 19"/>',tamam:'<path fill="currentColor" d="m9.55 15.15l8.475-8.475q.3-.3.7-.3t.7.3t.3.713t-.3.712l-9.175 9.2q-.3.3-.7.3t-.7-.3L4.55 13q-.3-.3-.288-.712t.313-.713t.713-.3t.712.3z"/>',ruzgar:'<path fill="currentColor" d="M11.5 20q-.8 0-1.487-.4T8.9 18.5q-.275-.5-.012-1T9.7 17q.325 0 .575.2t.45.45q.125.175.338.263T11.5 18q.425 0 .713-.288T12.5 17t-.288-.712T11.5 16H3q-.425 0-.712-.288T2 15t.288-.712T3 14h8.5q1.25 0 2.125.875T14.5 17t-.875 2.125T11.5 20M3 10q-.425 0-.712-.288T2 9t.288-.712T3 8h12.5q.625 0 1.063-.437T17 6.5t-.437-1.062T15.5 5q-.4 0-.75.188t-.55.537q-.175.3-.425.538t-.6.237q-.5 0-.812-.375t-.163-.8q.35-1.05 1.263-1.687T15.5 3q1.45 0 2.475 1.025T19 6.5t-1.025 2.475T15.5 10zm16.95 7.7q-.5.225-.975-.062T18.5 16.8q0-.35.238-.587t.537-.413q.35-.2.538-.55T20 14.5q0-.625-.437-1.062T18.5 13H3q-.425 0-.712-.288T2 12t.288-.712T3 11h15.5q1.45 0 2.475 1.025T22 14.5q0 1.05-.55 1.913t-1.5 1.287"/>',konum:'<path fill="currentColor" d="M11 21.95v-1q-3.125-.35-5.363-2.587T3.05 13h-1q-.425 0-.712-.288T1.05 12t.288-.712T2.05 11h1q.35-3.125 2.588-5.363T11 3.05v-1q0-.425.288-.712T12 1.05t.713.288t.287.712v1q3.125.35 5.363 2.588T20.95 11h1q.425 0 .713.288t.287.712t-.287.713t-.713.287h-1q-.35 3.125-2.587 5.363T13 20.95v1q0 .425-.288.713T12 22.95t-.712-.287T11 21.95m5.95-5Q19 14.9 19 12t-2.05-4.95T12 5T7.05 7.05T5 12t2.05 4.95T12 19t4.95-2.05m-7.775-2.125Q8 13.65 8 12t1.175-2.825T12 8t2.825 1.175T16 12t-1.175 2.825T12 16t-2.825-1.175"/>'},$e=(a,e="")=>`<svg class="ik ${e}" viewBox="0 0 24 24" aria-hidden="true">${a0[a]||""}</svg>`;var Qh={};nf(Qh,{UZUN:()=>$h,gunAdi:()=>_p,gunSec:()=>Sp,isle:()=>zi,sakla:()=>Er,san:()=>Tp,sayfa:()=>Zh,tazele:()=>As,yildiz:()=>Ar});var mp=(a,e)=>{try{return JSON.parse(localStorage.getItem("yo_"+a))??e}catch{return e}},gp=(a,e)=>{try{localStorage.setItem("yo_"+a,JSON.stringify(e))}catch{}},ll=a=>(a/1e3).toLocaleString("tr",{maximumFractionDigits:a<1e4?1:0}),vp=[{t:"yol",h:1e4,ad:"10 km yol yap"},{t:"temiz",h:3e3,ad:"Çarpmadan 3 km git"},{t:"puan",h:1500,ad:"Tek sürüşte 1.500 puan"},{t:"yol",h:15e3,ad:"15 km yol yap"},{t:"temiz",h:5e3,ad:"Çarpmadan 5 km git"}],bp=[{t:"gecis",h:20,ad:"20 araba geç"},{t:"kazan",h:1,ad:"Bir yarış kazan"},{t:"ilk3",h:2,ad:"İki yarışta ilk üçe gir"},{t:"tur",h:6,ad:"6 tur tamamla"},{t:"gecis",h:35,ad:"35 araba geç"},{t:"kupa",h:1,ad:"Bir kupayı bitir"}],xp=[...Object.entries(ti).map(([a,e])=>({t:"yol",h:4e3,f:{harita:a},ad:e.ad+": 4 km"})),{t:"yol",h:4e3,f:{hava:"yagmur"},ad:"Yağmurda 4 km"},{t:"yol",h:5e3,f:{saat:"gece"},ad:"Gece 5 km"},{t:"yol",h:3e3,f:{hava:"sis"},ad:"Siste 3 km"}],$h=[{t:"yol",ad:"Toplam yol",b:[25e3,1e5,25e4,5e5,1e6,25e5]},{t:"gecis",ad:"Geçilen araba",b:[50,250,1e3,3e3]},{t:"kazan",ad:"Kazanılan yarış",b:[1,5,20,50]}],r0=[[0,"Çaylak"],[5,"Şoför"],[15,"Usta"],[35,"Kaptan"],[70,"Efsane"]],_p=(a=new Date)=>`${a.getFullYear()}-${a.getMonth()+1}-${a.getDate()}`,St=null,wa=null,Es=0,Mp=0;function Sp(a){let e=7;for(let i of a)e=e*31+i.charCodeAt(0)>>>0;let t=i=>(e=e*1103515245+12345>>>0,(e>>>8)%i);return[vp[t(vp.length)],xp[t(xp.length)],bp[t(bp.length)]].map(i=>({...i,p:0}))}function As(){return Es&&Er(),St=Object.assign({yol:0,canli:0,temiz:0,puan:0,gecis:0,yaris:0,kazan:0,kupa:0,yildiz:0,u:{}},mp("ist",{})),wa=mp("gun",null),Jh()}function Jh(){if(!St)return As();let a=_p();return(wa==null?void 0:wa.g)!==a&&(wa={g:a,m:Sp(a)},Es=1),wa.m}function Er(){Es&&(gp("ist",St),gp("gun",wa),Es=0,Mp=performance.now())}function zi(a,e,t={}){let i=[],n=a==="temiz"||a==="puan",r=Jh();if(!(e>0))return i;Es=1,a in St&&(St[a]=n?Math.max(St[a],e):St[a]+e);for(let s of r)s.t!==a||s.p>=s.h||s.f&&Object.keys(s.f).some(o=>s.f[o]!==t[o])||(s.p=Math.min(s.h,n?Math.max(s.p,e):s.p+e),s.p>=s.h&&(St.yildiz++,i.push([s.ad,1])));for(let s of $h)if(s.t===a)for(;(St.u[a]||0)<s.b.length&&St[a]>=s.b[St.u[a]||0];){let o=s.b[St.u[a]||0];St.u[a]=(St.u[a]||0)+1,St.yildiz+=2,i.push([`${s.ad}: ${a==="yol"?ll(o)+" km":o}`,2])}return(i.length||performance.now()-Mp>4e3)&&Er(),i}var Ar=()=>(Jh(),St.yildiz),Tp=(a=Ar())=>r0.filter(e=>e[0]<=a).pop()[1],yp=a=>`<p class="cb"><i style="width:${Math.min(100,a*100).toFixed(1)}%"></i></p>`,ws=(a,e)=>a==="yol"||a==="temiz"?ll(e)+" km":Math.floor(e).toLocaleString("tr");function Zh(a,e,t){let i=As(),n=St.yildiz,r=t.find(s=>s[2]>n);return{ust:`${n} yıldız · ${Tp(n)}`,odul:r?`${r[2]} yıldızda yeni renk: ${r[0]}`:"Bütün renkler açıldı",ic:`
	<div class="cam gk"><h3>Bugün</h3>${i.map(s=>{let o=s.p>=s.h;return`<div class="gs${o?" ok":""}">${a(o?"tamam":"yildiz")}<div><b>${s.ad}</b>${o?"<span>Tamam, 1 yıldız</span>":yp(s.p/s.h)+`<span>${ws(s.t,s.p)} / ${ws(s.t,s.h)}</span>`}</div></div>`}).join("")}</div>
	<div class="cam gk"><h3>Uzun hedefler</h3>${$h.map(s=>{let o=St.u[s.t]||0,l=s.b[o],c=St[s.t];return`<div class="gs${l?"":" ok"}">${a(l?"kupa":"tamam")}<div><b>${s.ad}</b>${l?yp(c/l)+`<span>${ws(s.t,c)} / ${ws(s.t,l)}</span>`:`<span>${ws(s.t,c)}</span>`}</div></div>`}).join("")}</div>
	<div class="cam gk rk"><h3>Rekorlar</h3><dl>${[[e[1]?`En iyi tur <small>${e[1]}</small>`:"En iyi tur",e[0]],["En uzun temiz",St.temiz?ll(St.temiz)+" km":"–"],["En yüksek puan",St.puan?Math.round(St.puan).toLocaleString("tr"):"–"],["Yarış",St.yaris?`${St.kazan} birincilik / ${St.yaris}`:"–"],["Kupa",St.kupa||"–"],["Arabanla birlikte",St.canli?ll(St.canli)+" km":"–"]].map(([s,o])=>`<dt>${s}</dt><dd>${o}</dd>`).join("")}</dl></div>`}}var $n=[950,1600,2500,3500,4700,6200],Ep=a=>{let e=a>>>0;return()=>{e=e+1831565813|0;let t=Math.imul(e^e>>>15,1|e);return t=t+Math.imul(t^t>>>7,61|t)^t,((t^t>>>14)>>>0)/4294967296}};function Yn(a,e,t){let i=2*Math.PI*Math.min(e,14400)/32e3,n=Math.cos(i),r=Math.sin(i)/2/t,s=1+r,o=a===1?[r,0,-r]:a?[(1+n)/2,-1-n,(1+n)/2]:[(1-n)/2,1-n,(1-n)/2];return[o[0]/s,o[1]/s,o[2]/s,-2*n/s,(1-r)/s]}function Kn(a,e,t=new Float32Array(a.length)){let i=0,n=0,r=0,s=0;for(let o=0;o<2;o++)for(let l=0;l<a.length;l++){let c=e[0]*a[l]+e[1]*i+e[2]*n-e[3]*r-e[4]*s;n=i,i=a[l],s=r,r=t[l]=c}return t}function wp(a,e){let t=Ep(a*2+e),i=32e3*120/a,n=Math.max(6,Math.round(1.7*32e3/i)),r=Math.round(i*n),s=new Float32Array(r),o=new Float32Array(r),l=[[0,1,0],[.25,.9,.0011],[.5,1.05,5e-4],[.75,.93,.0016]];for(let b=0;b<n;b++)for(let[y,E,_]of l){let k=(b+y)*r/n+_*32e3+(t()-.5)*i*.0035,D=E*(.93+.14*t())*(e?1:.42),z=i*(e?.02:.028),O=Math.round(z*11);for(let B=0;B<O;B++){let G=B/z,$=D*(G*Math.exp(1-G)-.3*(G/3.2)*Math.exp(1-G/3.2)),H=(Math.round(k)+B+r)%r;s[H]+=$,o[H]+=Math.max(0,$)}}for(let b=0;b<r;b++)s[b]+=o[b]*(t()*2-1)*(e?.34:.14);let c=Math.round(32e3*2*1.55/420),h=Math.round(32e3*2*.62/420),u=new Float32Array(r),d=0,p=0;for(let b=0;b<3;b++)for(let y=0;y<r;y++)d+=(u[(y-c+r)%r]-d)*.42,p+=(u[(y-h+r)%r]-p)*.55,u[y]=s[y]-.5*d-.24*p;let m=Kn(u,Yn(0,(e?1500:800)+a*.16,.72)),x=new Float32Array(r),f=(b,y)=>{for(let E=0;E<r;E++)x[E]+=b[E]*y};f(m,1),f(Kn(u,Yn(1,128,1.6)),.55),f(Kn(u,Yn(1,255,2.2)),.45),f(Kn(u,Yn(1,520,2.6)),e?.42:.16),f(Kn(u,Yn(1,1150,2)),e?.3:.08),f(Kn(u,Yn(1,2500,1.4)),e?.16:.05);let v=Kn(Kn(x,Yn(2,38,.7)),Yn(0,6500,.7)),g=0;for(let b of v)g+=b*b;g=.16/Math.sqrt(g/r);for(let b=0;b<r;b++)v[b]=Math.tanh(v[b]*g*1.5)/1.35;return v}function eu(a,e,t=0){let i=32e3*a,n=Ep(77+t),r=new Float32Array(i),s=0;for(let o=0;o<i;o++){let l=n()*2-1;e==="dam"?r[o]=n()<.0016?l*3:r[o-1]*.55||0:(s=s*.97+l*.1,r[o]=e==="ak"?l*.5:s*1.8)}for(let o=0;o<1600;o++){let l=o/1600;r[o]=r[o]*l+r[i-1600+o]*(1-l)}return r.subarray(0,i-1600)}var s0=null,o0=()=>s0||={m:$n.map(a=>[wp(a,0),wp(a,1)]),pem:eu(3,"pem"),ak:eu(2,"ak",5),dam:eu(3,"dam",9)},l0=[13,21,29,37,45,56],cl=class{constructor(e){let t=this.a=e||new(window.AudioContext||window.webkitAudioContext),i=o0(),n=(u,d)=>{let p=t.createGain();return p.gain.value=u,p.connect(d),p},r=(u,d,p,m)=>{let x=t.createBiquadFilter();return x.type=u,x.frequency.value=d,x.Q.value=p,x.connect(m),x},s=u=>{let d=t.createBuffer(1,u.length,32e3);return d.getChannelData(0).set(u),d},o=(u,d,p=1)=>{let m=t.createBufferSource();return m.buffer=u,m.loop=!0,m.playbackRate.value=p,m.connect(d),m.start(0,Math.random()*u.duration),m},l=t.createDynamicsCompressor();l.threshold.value=-14,l.ratio.value=4,l.connect(t.destination),this.v=n(.8,l),this.pem=s(i.pem),this.ak=s(i.ak),this.kab=r("lowpass",5200,.6,this.v),this.mg=n(0,this.kab),this.k=i.m.map((u,d)=>u.map(p=>{let m=n(0,this.mg);return{g:m,s:o(s(p),m),d:$n[d]}})),this.yol=n(0,this.v),this.yf=r("lowpass",300,.5,this.yol),o(this.pem,this.yf),this.ru=n(0,this.v),this.rf=r("bandpass",900,.5,this.ru),o(this.ak,this.rf,.9),this.ka=n(0,this.v);let c=r("bandpass",1050,7,this.ka),h=r("bandpass",1640,9,this.ka);o(this.ak,c,.8),o(this.ak,h,.7),this.kf=c,this.cam=n(0,this.v),this.cf=r("lowpass",2600,.4,this.cam),o(this.pem,this.cf,1.6),o(s(i.dam),r("bandpass",1500,.7,n(5.5,this.cam))),this.eg=n(0,this.kab),this.e=[1,2.02,6.01].map((u,d)=>{let p=t.createOscillator();return p.type="sine",p.connect(n([.5,.3,.12][d],this.eg)),p.start(),[p,u]}),this.dev=950,this.vit=0,this.gec=0,this.yuk=0,this.sf=0}ayar(e,t){let i=this.a,n=i.currentTime,r=(p,m,x=.05)=>p.setTargetAtTime(m,n,x);if(e.dur){for(let p of[this.mg,this.yol,this.ru,this.ka,this.cam,this.eg])r(p.gain,0,.08);return}let s,o,l;if(this.gec=Math.max(0,this.gec-t),e.yaris){let p=m=>6200*e.v/l0[m];this.gec||(this.vit<5&&p(this.vit)>5950?(this.vit++,this.gec=.22):this.vit&&p(this.vit)<2700&&p(this.vit-1)<5200&&(this.vit--,this.gec=.16)),s=Math.max(1150+e.gaz*(e.v<4?1900:0),p(this.vit)),o=this.gec>.06?.1:e.gaz*(e.fren?0:1),l=1}else{let p=Math.max(0,e.a)*.16;s=1050+e.v*44+Math.min(1,p)*1500,o=Math.min(1,.22+p)*(e.fren||e.a<-.8?0:1),l=Math.min(1,Math.max(0,(e.v-5)/7)+Math.min(.8,p))*(e.v<.5?.25:1)*.72}this.dev+=(s-this.dev)*(1-Math.exp(-t*(this.gec?13:e.yaris?16:4))),this.yuk+=(o-this.yuk)*(1-Math.exp(-t*11));let c=this.dev,h=this.yuk;for(let p=0;p<6;p++){let m=p?$n[p-1]:0,x=p<5?$n[p+1]:1e9,f=c<=$n[p]?p?(c-m)/($n[p]-m):1:p<5?(x-c)/(x-$n[p]):1,v=Math.sin(Math.max(0,f)*Math.PI/2);[1-h,h].forEach((g,b)=>{let y=this.k[p][b];r(y.g.gain,v*Math.sqrt(g),.03),v>0&&r(y.s.playbackRate,c/$n[p],.03)})}r(this.mg.gain,l*(.42+.4*h+c/6200*.22)*(e.ic?.85:1),.06),r(this.kab.frequency,e.ic?1500+h*700:5200,.1);let u=Math.min(1,e.v/42);r(this.yol.gain,u*(e.ic?.62:.42)+(e.dis?.5*Math.min(1,e.v/8):0)),r(this.yf.frequency,e.dis?190:170+e.v*13),r(this.ru.gain,u*u*(e.ic?.16:.26)),r(this.rf.frequency,500+e.v*24);let d=Math.min(1,Math.max(0,(e.kay-.05)*5))*Math.min(1,e.v/9);r(this.ka.gain,d*.9,.04),r(this.kf.frequency,960+d*170+Math.sin(n*23)*26,.02),r(this.cam.gain,e.yagmur?e.ic?.13:.085:0,.3),r(this.eg.gain,e.yaris?0:Math.min(1,e.v/3)*Math.max(0,1-e.v/19)*(.009+.011*Math.min(1,Math.abs(e.a)*.4)),.08);for(let[p,m]of this.e)r(p.frequency,(90+e.v*58)*m,.04);if(e.yagmur&&e.ic){let p=Math.floor(n/.65);p!==this.sf&&(this.sf=p,this.hisir(.055,900,420,.34))}}hisir(e,t,i,n,r=0){let s=this.a,o=s.currentTime,l=s.createBufferSource(),c=s.createBiquadFilter(),h=s.createGain();l.buffer=this.ak,l.loop=!0,c.type="bandpass",c.Q.value=.8,c.frequency.setValueAtTime(t,o),c.frequency.exponentialRampToValueAtTime(i,o+n),h.gain.setValueAtTime(1e-4,o),h.gain.exponentialRampToValueAtTime(e,o+n*.35),h.gain.exponentialRampToValueAtTime(1e-4,o+n);let u=h;r&&s.createStereoPanner&&(u=s.createStereoPanner(),u.pan.value=r,h.connect(u)),l.connect(c).connect(h),u.connect(this.v),l.start(o,Math.random()),l.stop(o+n+.05)}gecis(e,t){this.hisir(Math.min(.5,.12+e*.008),900+e*14,260,.62,t)}carp(e=1){let t=this.a,i=t.currentTime,n=t.createOscillator(),r=t.createGain();n.frequency.setValueAtTime(150,i),n.frequency.exponentialRampToValueAtTime(38,i+.22),r.gain.setValueAtTime(.8*e,i),r.gain.exponentialRampToValueAtTime(.001,i+.3),n.connect(r).connect(this.v),n.start(i),n.stop(i+.32),this.hisir(.5*e,1700,320,.22)}bip(e,t=.16){let i=this.a,n=i.currentTime,r=i.createOscillator(),s=i.createGain();r.frequency.value=e,s.gain.setValueAtTime(.14,n),s.gain.exponentialRampToValueAtTime(.001,n+t),r.connect(s).connect(this.v),r.start(n),r.stop(n+t)}korna(e){let t=this.a,i=t.currentTime;if(!e){this.kv&&(this.kv.q.gain.setTargetAtTime(0,i,.025),this.kv.o.forEach(o=>o.stop(i+.2)),this.kv=null);return}if(this.kv)return;let n=t.createGain(),r=t.createBiquadFilter(),s=t.createBiquadFilter();r.type="lowpass",r.frequency.value=2700,s.type="peaking",s.frequency.value=1250,s.gain.value=9,s.Q.value=1.1,n.gain.value=0,n.gain.setTargetAtTime(.13,i,.01),r.connect(s).connect(n).connect(this.v),this.kv={q:n,o:[[410,"sawtooth"],[507,"sawtooth"],[412.5,"square"]].map(([o,l])=>{let c=t.createOscillator();return c.type=l,c.frequency.value=o,c.connect(r),c.start(),c})}}kapat(){try{this.a.close()}catch{}}};var Ap=[[16,10,1],[28,16,1],[44,26,1],[64,18,2],[86,24,2],[108,16,4]],hl=new Uint8Array(512),tu=new Uint8Array(256);for(let a=0,e=1;a<255;a++)hl[a]=hl[a+255]=e,tu[e]=a,e=e<<1^(e>127?285:0);var Rp=(a,e)=>a&&e?hl[tu[a]+tu[e]]:0;function c0(a,e){let t=[1];for(let n=0;n<e;n++){let r=Array(t.length+1).fill(0);t.forEach((s,o)=>{r[o]^=s,r[o+1]^=Rp(s,hl[n])}),t=r}let i=[...a,...Array(e).fill(0)];for(let n=0;n<a.length;n++){let r=i[n];if(r)for(let s=0;s<t.length;s++)i[n+s]^=Rp(t[s],r)}return i.slice(a.length)}var h0=[(a,e)=>(a+e)%2,a=>a%2,(a,e)=>e%3,(a,e)=>(a+e)%3,(a,e)=>((a>>1)+(e/3|0))%2,(a,e)=>a*e%2+a*e%3,(a,e)=>(a*e%2+a*e%3)%2,(a,e)=>((a+e)%2+a*e%3)%2];function u0(a,e){let t=[...new TextEncoder().encode(a)],i=Ap.findIndex(_=>t.length<=_[0]-2)+1;if(!i)throw new Error("QR için uzun");let[n,r,s]=Ap[i-1],o=17+i*4,l="",c=(_,k)=>l+=_.toString(2).padStart(k,"0");c(4,4),c(t.length,8),t.forEach(_=>c(_,8)),l+="0".repeat(Math.min(4,n*8-l.length)),l+="0".repeat((8-l.length%8)%8);let h=[];for(let _=0;_<l.length;_+=8)h.push(parseInt(l.slice(_,_+8),2));for(let _=0;h.length<n;_++)h.push(_%2?17:236);let u=n/s,d=Array.from({length:s},(_,k)=>h.slice(k*u,k*u+u)),p=d.map(_=>c0(_,r)),m=[];for(let _=0;_<u;_++)d.forEach(k=>m.push(k[_]));for(let _=0;_<r;_++)p.forEach(k=>m.push(k[_]));let x=Array.from({length:o},()=>Array(o).fill(0)),f=Array.from({length:o},()=>Array(o).fill(0)),v=(_,k,D)=>{_>=0&&k>=0&&_<o&&k<o&&(x[_][k]=D?1:0,f[_][k]=1)};for(let[_,k]of[[3,3],[3,o-4],[o-4,3]])for(let D=-4;D<5;D++)for(let z=-4;z<5;z++){let O=Math.max(Math.abs(D),Math.abs(z));v(_+D,k+z,O!==2&&O<4)}if(i>1){let _=10+i*4;for(let k=-2;k<3;k++)for(let D=-2;D<3;D++)v(_+k,_+D,Math.max(Math.abs(k),Math.abs(D))!==1)}for(let _=8;_<o-8;_++)v(6,_,_%2===0),v(_,6,_%2===0);let g=_=>{let k=_<<10;for(let D=4;D>=0;D--)k>>D+10&1&&(k^=1335<<D);k=(_<<10|k)^21522;for(let D=0;D<15;D++){let z=k>>D&1;D<6?v(D,8,z):D<8?v(D+1,8,z):v(o-15+D,8,z),D<8?v(8,o-1-D,z):D<9?v(8,7,z):v(8,14-D,z)}v(o-8,8,1)};g(0);let b=0,y=[];for(let _=o-1,k=-1;_>0;_-=2,k=-k){_===6&&_--;for(let D=0;D<o;D++){let z=k<0?o-1-D:D;for(let O of[_,_-1])f[z][O]||(y.push([z,O,m[b>>3]>>7-(b&7)&1]),b++)}}let E=_=>{g(_);for(let[D,z,O]of y)x[D][z]=(O||0)^(h0[_](D,z)===0?1:0);let k=0;for(let D=0;D<o;D++)for(let z=0,O=0,B=0;z<o;z++)O=z&&x[D][z]===x[D][z-1]?O+1:1,B=z&&x[z][D]===x[z-1][D]?B+1:1,k+=(O===5?3:O>5?1:0)+(B===5?3:B>5?1:0),D&&z&&x[D][z]===x[D-1][z]&&x[D][z]===x[D][z-1]&&x[D][z]===x[D-1][z-1]&&(k+=3);return k};if(e==null){let _=1e9;for(let k=0;k<8;k++){let D=E(k);D<_&&(_=D,e=k)}}return E(e),x}var Cp=a=>{let e=u0(a),t=e.length,i="";return e.forEach((n,r)=>n.forEach((s,o)=>{s&&(i+=`M${o+3} ${r+3}h1v1h-1z`)})),`<svg viewBox="0 0 ${t+6} ${t+6}" shape-rendering="crispEdges"><path d="${i}"/></svg>`};var nt=(a,e=document)=>e.querySelector(a),lt=Object.fromEntries(new URLSearchParams(location.search)),en=(a,e)=>{try{return JSON.parse(localStorage.getItem("yo_"+a))??e}catch{return e}},Aa=(a,e)=>{try{localStorage.setItem("yo_"+a,JSON.stringify(e))}catch{}},Pr=a=>`${Math.floor(a/60)}:${(a%60).toFixed(1).padStart(4,"0")}`.replace(".",","),Lr={acik:"Açık",bulut:"Bulutlu",yagmur:"Yağmur",sis:"Sis",kar:"Kar"},se=Object.assign({renk:0,harita:"sahil",hava:"acik",saat:"aksam",zor:"orta",gaz:1,ses:1,mod:"yaris",plaka:"34 YLD 210",cam:"arka",tur:"5",yol:"uzun",yer:"tel",egim:0},en("sec",{}));for(let a of["harita","hava","saat","zor","mod","plaka","tur","yol"])lt[a]&&(se[a]=lt[a]);lt.renk&&(se.renk=+lt.renk);var Op=()=>{var e,t;let a=(t=(e=window.Yolda)==null?void 0:e.plakaAl)==null?void 0:t.call(e);a&&!lt.plaka&&(se.plaka=a)};Op();var d0={2:"2",5:"5",10:"10",kupa:"Kupa",tkupa:"Türkiye"},p0={uzun:"Uzun yol",tek:"Tek yer"},kr=[["orman","acik","gunduz"],["sahil","acik","aksam"],["yayla","bulut","gunduz"],["kapadokya","acik","gunduz"],["bogaz","acik","aksam"],["tokyo","yagmur","gece"],["kar","kar","gunduz"],["orman","sis","gunduz"],["kapadokya","acik","aksam"],["yayla","sis","gunduz"],["sahil","bulut","gunduz"],["bogaz","acik","gece"],["kar","acik","aksam"],["orman","yagmur","aksam"],["yayla","acik","aksam"],["sahil","acik","gunduz"],["tokyo","acik","gece"],["kapadokya","acik","gece"],["bogaz","yagmur","gunduz"],["orman","acik","gece"]],au=+(lt.etap||8e3),f0=()=>se.mod==="surus"&&se.yol==="uzun",cu=()=>se.mod==="yaris"&&!!Ls[se.tur],Ls={kupa:[["orman","acik","gunduz"],["sahil","acik","aksam"],["kar","kar","gunduz"],["tokyo","yagmur","gece"]],tkupa:[["sahil","acik","gunduz"],["yayla","bulut","gunduz"],["kapadokya","acik","aksam"],["bogaz","acik","gece"]]},m0=[10,7,5,3,2,1],g0=["Sen","Poyraz","Lodos","Karayel","Meltem","Bora"],Vt=null,oi=null,ks=null,pl=["orman","sahil","yayla","bogaz","kapadokya","tokyo"],ru=()=>!!en("gid",0)&&Ft.hiz>=8,Bp=()=>fn==="yolcu"&&se.yer==="arac"&&!ru(),fl=()=>Ls[se.tur]||Ls.kupa,Jn=()=>{var a,e;Aa("sec",se),(e=(a=window.Yolda)==null?void 0:a.plaka)==null||e.call(a,se.plaka)},wi=0,ml=4,Ve=null,Qi=null,xi=()=>fn==="konuk",Gp=()=>{var a;try{return JSON.parse(((a=Se==null?void 0:Se.ag)==null?void 0:a.call(Se,"durum",""))||"{}")}catch{return{}}},Ln=a=>{var t;let e=JSON.stringify(a);xi()?(Qi==null?void 0:Qi.readyState)===1&&Qi.send(e):(t=Se==null?void 0:Se.ag)==null||t.call(Se,"gonder",e)},hu=()=>{Ve&&!xi()&&Ln({t:"dur"}),Ve=null},dt=nt("#ui"),Se=window.Yolda,V,fn=lt.rol||("k"in lt?"konuk":""),Ft={hiz:-1,hava:"acik",saat:"gunduz",dz:0};CanvasRenderingContext2D.prototype.roundRect||=function(a,e,t,i,n){n=Math.min(+((n==null?void 0:n[0])??n)||0,t/2,i/2),this.moveTo(a+n,e),this.arcTo(a+t,e,a+t,e+i,n),this.arcTo(a+t,e+i,a,e+i,n),this.arcTo(a,e+i,a,e,n),this.arcTo(a,e,a+t,e,n),this.closePath()};window.addEventListener("error",a=>{var e;return(e=Se==null?void 0:Se.hata)==null?void 0:e.call(Se,String(a.message).slice(0,200))});window.addEventListener("unhandledrejection",a=>{var e,t;return(t=Se==null?void 0:Se.hata)==null?void 0:t.call(Se,String(((e=a.reason)==null?void 0:e.message)||a.reason).slice(0,200))});var Fp;try{V=new ol(nt("#o"))}catch(a){throw dt.className="yukle",dt.innerHTML='<div class="cam yk"><b>Oyun açılamadı</b><span>Bu ekran üç boyutlu görüntüyü desteklemiyor</span></div>',(Fp=Se==null?void 0:Se.hata)==null||Fp.call(Se,"webgl "+a.message),a}V.base=window.VARLIK||"../varlik/";var Re="",Pn=0,Ot=!1;var Rt=null,Kt=(a,e,t="")=>`<div class="cam ${a}" ${t}>${e}</div>`,Ra=()=>Se?bt("don",$e("kapat")+"Yolda","Uygulamaya dön",'data-a="kapat"'):"",bt=(a,e,t,i="")=>`<button class="cam dg ${a}" aria-label="${t}" ${i}>${e}</button>`;function gl(){var a;if(se.ses&&!Rt&&(window.AudioContext||window.webkitAudioContext))try{Rt=new cl}catch(e){(a=Se==null?void 0:Se.hata)==null||a.call(Se,"ses "+e.message),se.ses=0}}var kp=()=>{Rt==null||Rt.kapat(),Rt=null},vl=(a,e)=>Rt==null?void 0:Rt.bip(a,e),Ps=0;function v0(){Se.ag("ac",""),Se.ag("sahip",""),Re="iki",dt.className="sec iki2";let a=null,e=()=>{if(Re!=="iki"){clearInterval(Ps);return}let t=Gp();if(t.bagli&&!wi){wi=1,Ir(),Ti("İkinci telefon bağlandı","tamam"),clearInterval(Ps);return}t.adres!==a&&(a=t.adres,dt.innerHTML=`<div class="ark" style="background-image:url(${ka(se.harita)})"></div><div class="ust"><div class="ad"><b>İki kişi yarış</b><span>Herkes kendi telefonunda</span></div><div class="bos"></div>${bt("oy","Vazgeç","Vazgeç",'data-a="ikiKapat"')}${Ra()}</div><div class="ikg"><div class="kod">${a?Cp(a):$e("ikili")}</div><div class="cam adm"><ol><li>${a?"İkinci telefon aynı Wi-Fi ağında ya da bu telefonun internet paylaşımında olsun":"Bu telefonun internet paylaşımını (mobil erişim noktası) aç ya da bir Wi-Fi ağına bağlan"}</li><li>${a?"Kamerasıyla bu kodu okutsun. Uygulama kurmasına gerek yok":"Kod burada kendiliğinden çıkar"}</li><li>Bağlanınca haritayı seçip yarışı buradan başlat</li></ol><div class="bk"><i class="nb"></i>${a?"İkinci telefon bekleniyor":"Ağ bekleniyor"}</div></div></div><div id="bil"></div>`)};clearInterval(Ps),Ps=setInterval(e,1e3),e()}function su(){var a;wi=0,hu(),(a=Se==null?void 0:Se.ag)==null||a.call(Se,"kapat",""),clearInterval(Ps),Ir()}function Ca(a){Re="bekle",Ve=null;let e=(Qi==null?void 0:Qi.readyState)===1;dt.className="sec iki2",dt.innerHTML=`<div class="ark" style="background-image:url(${ka(se.harita)})"></div><div class="ust"><div class="ad"><b>${a||(e?"Bağlandın":"Bağlanıyor…")}</b><span>${e?"Yarışı öbür telefon başlatır":"Öbür telefonda oyun açık kalsın"}</span></div><div class="bos"></div>${document.documentElement.requestFullscreen?bt("oy","Tam ekran","Tam ekran",'data-a="tam"'):""}</div><div class="alt">${Kt("renk",ui.slice(0,6).map((t,i)=>`<button aria-label="${t[0]}" data-renk="${i}" class="${i===se.renk?"on":""}" style="--c:#${t[1].toString(16).padStart(6,"0")}"></button>`).join("")+`<span>${ui[se.renk][0]}</span>`)}</div><div id="bil"></div>`}function Vp(){Qi=new WebSocket(location.origin.replace("http","ws")+location.pathname.replace(/[^/]*$/,"")+"ws"),Qi.onopen=()=>{Ln({t:"merhaba",r:se.renk,id:Ve==null?void 0:Ve.id}),Re==="bekle"&&Ca()},Qi.onmessage=a=>window.yolda.agGel(a.data),Qi.onclose=()=>{Re==="bekle"?Ca():Ti("Bağlantı koptu, yeniden deneniyor"),setTimeout(Vp,1200)}}function bi(){var a,e,t,i;if(xi())return Ca();hu(),Re==="canli"&&Object.assign(se,en("sec",{})),Op(),Vt=null,Re="garaj",(e=(a=window.Yolda)==null?void 0:a.plaka)==null||e.call(a,se.plaka),V.renk=se.renk,(t=V.plakaYaz)==null||t.call(V,se.plaka),V.garaj({kay:innerWidth>innerHeight?.15:0,fov:innerWidth>innerHeight?25:50}),V.derle(),dt.className="garaj",As(),((i=ui[se.renk])==null?void 0:i[2])>Ar()&&(se.renk=0),dt.innerHTML=`<div class="ust"><div class="ad"><b>Corolla</b><span>1.8 Hybrid · E210</span></div><div class="bos"></div>${fn==="yolcu"?Kt("sira yer",`<button data-s="yer:tel" class="${se.yer==="arac"?"":"on"}">Telefonda</button><button data-s="yer:arac" class="${se.yer==="arac"?"on":""}">Araç ekranında</button>`):""}${bt("oy",$e("yildiz")+`<b>${Ar()}</b> Görevler`,"Görevler ve rekorlar",'data-a="gorev"')}${bt("yuv",$e("ayar"),"Ayarlar",'data-a="ayar"')}${Ra()}</div>
	<div class="modlar">${[["yaris","bayrak","Yarış","Altı araba, kısa tur ya da kupa"],["surus","yol","Sürüş","Bitmeyen yol, değişen hava"]].map(n=>bt("mod"+(se.mod===n[0]?" on":""),`<i>${$e(n[1])}</i><div><b>${n[2]}</b><span>${n[3]}</span></div>`,n[2],`data-mod="${n[0]}"`)).join("")}</div>
	<div class="alt">${Kt("renk",ui.map((n,r)=>n[2]>Ar()?"":`<button aria-label="${n[0]}" data-renk="${r}" class="${r===se.renk?"on":""}" style="--c:#${n[1].toString(16).padStart(6,"0")}"></button>`).join("")+`<span>${ui[se.renk][0]}</span>`)}
	${bt("plk",`<em></em><b>${se.plaka}</b>${$e("kalem")}`,"Plakayı değiştir",'data-a="plaka"')}<div class="bos"></div>${bt("ana","Harita seç"+$e("sag"),"Harita seç",'data-a="sec"')}</div>${en("cevirdi",0)?"":`<div id="cvr">${$e("cevir")}Parmağınla çevir</div>`}<div id="bil"></div>`}function Ir(){if(xi())return Ca();Re="sec";let a=se.mod==="yaris",e=cu();dt.className="sec"+(e?" kp":"");let t=(i,n,r,s)=>Kt("sira",`<u>${i}</u>`+Object.entries(n).map(([o,l])=>`<button data-s="${r}:${o}" class="${se[r]===o?"on":""}">${s?$e(s[o]||o):""}<span>${Array.isArray(l)?l[0]:l}</span></button>`).join(""));dt.innerHTML=`<div class="ark" style="background-image:url(${ka(se.harita)})"></div><div class="ust"><div class="ad"><b>${a?"Yarış":"Sürüş"}</b><span>${wi&&a?"İki telefonla":"Nerede, nasıl bir günde?"}</span></div><div class="bos"></div>${a&&(Se!=null&&Se.ag)?bt("oy"+(wi?" ac":""),$e("ikili")+(wi?"Bağlı":"İki kişi"),"İki kişi yarış",'data-a="ikiAc"'):""}${bt("yuv",$e("araba"),"Garaj",'data-a="garaj"')}${Ra()}</div>
	<div class="har">${(e?fl().map(i=>[i[0],ti[i[0]]]):Object.entries(ti)).map(([i,n])=>`<button class="kart ${se.harita===i?"on":""}" data-s="harita:${i}" style="background-image:url(${ka(i)})"><div><b>${n.ad}</b><span>${e?fl().findIndex(r=>r[0]===i)+1+". yarış":n.alt}</span></div></button>`).join("")}</div>
	<div class="sec2">${t("Hava",Lr,"hava",{})}${a?t("Rakipler",rl,"zor"):Kt("hap lim",`<b>${sl[se.harita]}</b><span>km/s sınır</span>`)}</div>
	<div class="alt">${t("Zaman",Ts,"saat",{})}${a?t("Tur",d0,"tur"):t("Yol",p0,"yol")}<div class="bos"></div>${bt("ana",$e("oyna")+(Bp()?"Araçta başlat":"Başla"),"Başla",'data-a="basla"')}</div><div id="bil"></div>`}var ka=a=>`${window.VARLIK||"../varlik/"}r_${a}.webp`,b0=()=>{let a=Object.entries(en("rekor",{})).filter(e=>e[1]&&ti[e[0]]).sort((e,t)=>e[1]-t[1])[0];return a?[Pr(a[1]),ti[a[0]].ad]:["–",""]};function x0(){Re="gorev";let a=Zh($e,b0(),ui);dt.className="sec gor",dt.innerHTML=`<div class="ark" style="background-image:url(${ka(se.harita)})"></div><div class="ust"><div class="ad"><b>Görevler</b><span>${a.ust}</span></div><div class="bos"></div>${bt("yuv",$e("araba"),"Garaj",'data-a="garaj"')}${Ra()}</div><div class="gkl">${a.ic}</div><div class="odul">${$e("yildiz")}${a.odul}</div><div id="bil"></div>`}function Pp(){var i;(i=nt("#dr"))==null||i.remove();let a=document.createElement("div"),e=(n,r,s)=>`<div class="ay"><div><b>${n}</b>${r?`<span>${r}</span>`:""}</div><div class="sg">${s.map(([o,l,c])=>`<button data-t="${l}" class="${c?"on":""}">${o}</button>`).join("")}</div></div>`;a.id="dr";let t=!!en("gid",0);a.innerHTML=Kt("sonuc ayr",`<div class="ayu"><h1>Ayarlar</h1>${bt("ana","Tamam","Tamam",'data-a="kapa"')}</div>${fn?e("Araba giderken oyun",t?"Araç ekranı arabayı izler, yolcu kendi telefonunda oynar":"Yolcu telefonuyla araç ekranında oynar",[["Araç ekranında","gid:0",!t],["Yalnız telefonda","gid:1",t]]):""}${e("Ses","",[["Kapalı","ses:0",!se.ses],["Açık","ses:1",se.ses]])}${e("Gaz",se.gaz?"Araba kendi hızlanır, sen fren ve yön verirsin":"Gaza sen basarsın",[["Kendiliğinden","gaz:1",se.gaz],["Pedalla","gaz:0",!se.gaz]])}${fn==="arac"?"":e("Yön",se.egim?"Telefonu direksiyon gibi çevir":"Ekrandaki topu sağa sola çek",[["Dokunarak","egim:0",!se.egim],["Çevirerek","egim:1",se.egim]])}`),dt.append(a)}var Rr="";function y0(){var e;Rr=se.plaka,(e=nt("#dr"))==null||e.remove();let a=document.createElement("div");a.id="dr",a.innerHTML=Kt("sonuc plp",`<div class="ayu">${bt("","Vazgeç","Vazgeç",'data-a="kapa"')}<div class="plg"><em>TR</em><b id="py"></b></div>${bt("ana","Tamam","Tamam",'data-a="plkal"')}</div>${["1234567890","QWERTYUIOP","ASDFGHJKL","ZXCVBNM"].map((t,i)=>`<div class="tr">${[...t].map(n=>`<button data-p="${n}">${n}</button>`).join("")}${i===3?'<button data-p=" " class="bs">Boşluk</button><button data-p="<" class="sl" aria-label="Sil">Sil</button>':""}</div>`).join("")}`),dt.append(a),qp()}var qp=()=>{let a=nt("#py");a&&(a.textContent=Rr||" ")};function uu(a){if(xi()&&!Ve)return Ca();let e=se.mod==="yaris";dt.className="hud "+(a?"canli":e?"y":"s")+(V.ic?" ici":"");let t=Kt("har2",`<svg viewBox="0 0 100 100"><path d="${V.path}"/><g id="nok"></g></svg>`);if(a){dt.innerHTML=`<div class="ust">${Kt("hap cn",'<i class="nb"></i><b>Canlı</b><span id="cy">arabanla birlikte gidiyor</span>')}<div class="bos"></div>${bt("oy",$e("oyna")+"Oyna","Oyna",'data-a="garaj" id="oyna" hidden')}${Kt("hap",$e(se.hava==="acik"?se.saat:se.hava)+`<b>${Lr[se.hava]}</b>`)}${Ra()}</div><div class="alt">${Kt("hizb",'<b id="hz">0</b><span>km/s</span>')}<div class="bos"></div></div>`;return}dt.innerHTML=`<div class="ust">${e?Kt("yer",`<b id="yr">6</b><span>/6</span><div><u>Tur</u><b id="tr">1/${V.turSay}</b></div>${Ve?'<div><u>Öbür oyuncu</u><b id="rk">–</b></div>':'<div><u>Süre</u><b id="sr">0:00,0</b></div>'}`):Kt("yer",'<b id="kt">×1</b><div class="gn"><u>Temiz sürüş</u><p class="cb"><i id="tz"></i></p></div><div><u>Puan</u><b id="pn">0</b></div><div><u>Yol</u><b id="km">0,0 km</b></div>')}<div class="bos"></div>${t}<div class="dik">${bt("yuv",$e("dur"),"Duraklat",'data-a="dur"')}${bt("yuv",$e("foto"),"Kamera",'data-a="cam"')}</div>${Ra()}</div>
	<div id="orta"></div><div id="bil"></div>
	<div class="alt"><div class="cam yonl" id="dir"><i class="l">${$e("sol")}</i><i class="r">${$e("sag")}</i><em id="tpz"></em></div><div class="bos"></div>
	<div class="hizb2"><b id="hz">0</b><span>km/s</span>${e?"":`<u id="lm">${V.limit}</u>`}</div><div class="bos"></div>
	<div class="ped"><div class="kos">${bt("yuv",$e("selek"),"Selektör",'id="sl"')}${bt("yuv",$e("korna"),"Korna",'id="kn"')}</div>${e?`<button class="cam pd gc" id="gc" aria-label="Güç"><svg viewBox="0 0 80 80"><circle cx="40" cy="40" r="36"/><circle id="gh" class="d" cx="40" cy="40" r="36" pathLength="100"/></svg>${$e("guc")}<span>Güç</span></button>`:""}<button class="cam pd fr" id="fr" aria-label="Fren"><b></b><span>Fren</span></button>${se.gaz?"":'<button class="cam pd gz" id="gz" aria-label="Gaz"><b></b><span>Gaz</span></button>'}</div></div>`,_0()}function _0(){let a=nt("#dir"),e=nt("#tpz"),t=null,i=0,n=s=>{let o=a.getBoundingClientRect(),l=Math.max(-1,Math.min(1,(s.clientX-o.left-o.width/2)/(o.width/2-24)));V.in.steer=Math.sign(l)*Math.pow(Math.abs(l),1.35),e.style.transform=`translateX(${l*(o.width/2-30)}px)`};a.onpointerdown=s=>{t=s.pointerId,a.setPointerCapture(t),n(s)},a.onpointermove=s=>{s.pointerId===t&&n(s)},a.onpointerup=a.onpointercancel=()=>{t=null,V.in.steer=0,e.style.transform=""};let r=(s,o)=>{let l=nt(s);l&&(l.onpointerdown=c=>{l.setPointerCapture(c.pointerId),V.in[o]=1,l.classList.add("on")},l.onpointerup=l.onpointercancel=()=>{V.in[o]=0,l.classList.remove("on")})};Wp(dl,Hp),r("#gc","guc"),r("#fr","fren"),r("#gz","gas"),V.in={steer:0,gas:se.gaz?1:0,fren:0,guc:0}}function dl(a){var e;a&&((e=V.yolVer)==null||e.call(V,45),gl()),Rt==null||Rt.korna(a)}var Hp=()=>{Re==="oyun"&&!Ot&&V.selektor()};function Wp(a,e){let t=nt("#kn"),i=nt("#sl");t&&(t.onpointerdown=n=>{var r;t.setPointerCapture(n.pointerId),t.classList.add("on"),(r=navigator.vibrate)==null||r.call(navigator,10),a(1)},t.onpointerup=t.onpointercancel=()=>{t.classList.remove("on"),a(0)},i.onpointerdown=()=>{var n;i.classList.add("on"),setTimeout(()=>i.classList.remove("on"),600),(n=navigator.vibrate)==null||n.call(navigator,10),e()})}var Lp,Ti=(a,e)=>{let t=nt("#bil");t&&(t.innerHTML=Kt("hap",(e?$e(e):"")+`<b>${a}</b>`),t.className="on",clearTimeout(Lp),Lp=setTimeout(()=>t.className="",1700))};fn==="yolcu"&&!en("yerSec",0)&&(se.yer="arac");fn==="arac"&&(se.cam="ic");var jp=a=>a.canli?[pl[a.i%pl.length],Ft.hava,Ft.saat]:kr[a.i];async function M0(){var l;let a=Vt,e=jp(a);if(!e||a.gec)return;a.gec=1;let t=document.createElement("div");t.id="tunel",t.innerHTML=`<div><span>${a.canli?"Sırada":((a.km+V.yolu)/1e3|0)+". kilometre"}</span><b>${ti[e[0]].ad}</b><span>${Lr[e[1]]} · ${Ts[e[2]]}</span></div>`,dt.append(t),requestAnimationFrame(()=>t.classList.add("on")),await new Promise(c=>setTimeout(c,750));let i={puan:V.puan,temiz:V.temiz,kat:V.kat,sure:V.sure},n=V.cars[0].v;a.km+=V.yolu,V.yolu=0,a.bas=0;let r={harita:e[0],hava:e[1],saat:e[2]};try{await V.yukle(r)}catch{a.gec=0,a.bas=0,t.remove();return}if(Vt!==a||Re==="garaj"||(V.basla({...V.o,...r,v:n,s:60}),await V.derle(),Vt!==a||Re==="garaj"))return;Object.assign(V,i),a.i=(a.i+1)%kr.length,!a.canli&&kr[a.i][0]===r.harita&&(a.i=(a.i+1)%kr.length),a.gec=0,a.on=0,a.canli&&(Object.assign(se,r),uu(1),dt.append(t));let s=nt(".har2 path");s&&s.setAttribute("d",V.path);let o=nt("#lm");o&&(o.textContent=V.limit),V.yerlestir(1/60),V.ciz(),Pn=performance.now(),Cr=0,lt.dene&&console.log("etap",a.canli||"",a.km|0,r.harita,r.hava,r.saat,"hiz",Math.round(n*3.6),Math.round(V.cars[0].v*3.6),"geo",V.ren.info.memory.geometries,"doku",V.ren.info.memory.textures,"js",((l=performance.memory)==null?void 0:l.usedJSHeapSize)>>20,"puan",V.puan|0),t.classList.remove("on"),setTimeout(()=>t.remove(),800)}async function Qn(a={}){var t,i;if(xi()&&!Ve)return Ca();if(xi()===!1&&hu(),wi&&Ls[se.tur]&&(se.tur="5"),Bp()&&!a.canli){Se==null||Se.arac("basla",JSON.stringify({...se,iki:wi,r2:ml})),Yp();return}wi&&!xi()&&!a.canli&&se.mod==="yaris"&&(Gp().bagli?(Se.ag("sahip",""),Ve={ev:1,id:Date.now()%1e7,t0:performance.now()},Ln({t:"basla",id:Ve.id,r:se.renk,c:{harita:se.harita,hava:se.hava,saat:se.saat,zor:se.zor,tur:se.tur}})):wi=0),Vt=null,cu()&&!a.canli?((!oi||oi.i>=4)&&(oi={i:0,p:[0,0,0,0,0,0]}),[se.harita,se.hava,se.saat]=fl()[oi.i]):oi=null,f0()&&!a.canli&&(Vt={i:(kr.findIndex(r=>r[0]===se.harita)+1)%kr.length,km:0}),a.canli&&(Vt={canli:1,i:pl.indexOf(se.harita)+1,km:0}),Re="yukle",dt.className="yukle",dt.innerHTML=`<div class="ark" style="background-image:url(${ka(se.harita)})"></div>${Kt("yk",`<b>${ti[se.harita].ad}</b><span>${Lr[se.hava]} · ${Ts[se.saat]}</span><p class="cb"><i></i></p>`)}`,await new Promise(n=>setTimeout(n,60));try{await V.yukle(se)}catch(n){(t=Se==null?void 0:Se.hata)==null||t.call(Se,n.message),bi();return}if(Re!=="yukle")return;a.canli||gl(),kn=null;try{V.renk=se.renk,V.basla({harita:se.harita,hava:se.hava,saat:se.saat,mod:se.mod,zor:se.zor,plaka:se.plaka,cam:se.cam,s:+(lt.s||60),v:0,tur:Ls[se.tur]?4:+se.tur,ag:Ve&&(Ve.ev?"ev":"konuk"),renk2:ml,...a}),Ve&&(V.bekle=Ve.git?0:1,Ve.kur=1),await V.derle(),Ve&&!Ve.ev&&Ln({t:"hazir",id:Ve.id})}catch(n){(i=Se==null?void 0:Se.hata)==null||i.call(Se,"dünya: "+n.message),bi(),Ti("Bu yer açılamadı");return}if(Re!=="yukle")return;V.yerlestir(1/60),V.ciz(),Pn=performance.now(),Cr=0,Ot=!1,Re=a.canli?"canli":"oyun",V.olay=(n,r)=>{var s;if(n==="tur"&&du(zi("tur",1)),n==="basla"&&(vl(990,.5),Ti("Başla!")),n==="tur"&&r){let o=se.harita,l=en("rekor",{});!l[o]||r<l[o]?(l[o]=r,Aa("rekor",l),Ti(`En iyi tur ${Pr(r)}`,"kupa")):Ti(`Tur ${Pr(r)}`,"sure")}n==="kat"&&(Ti(`Temiz sürüş ×${r}`,"temiz"),vl(700)),n==="carp"&&((s=navigator.vibrate)==null||s.call(navigator,40),Rt==null||Rt.carp()),n==="karsi"&&(Rt==null||Rt.gecis(V.cars[0].v+r.v,-.7)),n==="kurtar"&&(Ti("Yola döndün"),dt.classList.remove("kur"),dt.offsetWidth,dt.classList.add("kur")),n==="bitti"&&setTimeout(Xp,1800,r)},V.gercek=a.canli?Ft.hiz:null,V.havaAd=Lr[se.hava],uu(!!a.canli);let e=window.yolda.bek;window.yolda.bek=null,e!=null&&window.yolda.komut("basla",e)}function Xp(a){if(Re!=="oyun")return;Re="bitti",dt.className="bitti",a={...a,ys:a.sira};let e=a.sira<=3?4-a.sira:0,t="",i="Yeniden yarış";if(oi){a.dizi.forEach((s,o)=>oi.p[s]+=m0[o]),oi.i++;let r=oi.p.map((s,o)=>[s,o]).sort((s,o)=>o[0]-s[0]||s[1]-o[1]);t=`<div class="tbl">${r.map(([s,o],l)=>`<div class="${o?"":"ben"}"><u>${l+1}</u><b>${g0[o]}</b><span>${s}</span></div>`).join("")}</div>`,i=oi.i<4?"Sıradaki: "+ti[fl()[oi.i][0]].ad:"Yeni kupa",oi.i>=4&&(a={...a,sira:1+r.findIndex(s=>!s[1]),kupa:1})}du([...zi("yaris",1),...a.sira===1&&!a.kupa?zi("kazan",1):[],...a.ys<=3?zi("ilk3",1):[],...a.kupa?zi("kupa",1):[]]),Er();let n=Ve?`<p class="ob">${a.dizi.indexOf(0)<a.dizi.indexOf(1)?"Öbür oyuncuyu geçtin":"Öbür oyuncu önündeydi"}</p>`:"";window.yolda.sonuc={sira:a.sira,dv:i},dt.innerHTML=Kt("sonuc",`<div class="yl">${[1,2,3].map(r=>`<i class="${r<=e?"on":""}">${$e("yildiz")}</i>`).join("")}</div><h1>${a.sira}. oldun</h1>${n}${t}<div class="uc"><div><u>Toplam</u><b>${Pr(a.sure)}</b></div><div><u>En iyi tur</u><b>${Pr(a.tur)}</b></div><div><u>Harita</u><b>${ti[se.harita].ad}</b></div></div>${xi()?'<p class="ob">Yeni yarışı öbür telefon başlatır</p>':""}<div class="iki"${xi()?" hidden":""}>${bt("",$e("araba")+"Garaj","Garaj",'data-a="garaj"')}${bt("ana",(oi&&oi.i<4?$e("oyna"):$e("yine"))+i,i,'data-a="basla"')}</div>`)}function S0(a){let e=en("sec",{});Object.assign(se,{harita:Ft.hava==="kar"?"kar":(a||pl.includes(e.harita))&&e.harita?e.harita:"orman",hava:Ft.hava,saat:Ft.saat,mod:"surus"}),oi=null,Ot=!1,Qn({canli:1,auto:1,v:Math.max(0,Ft.hiz)/3.6,hiz:Math.max(0,Ft.hiz)/3.6})}var mt={s:0,f:0,g:1,u:0,tut:null,sen:0},iu=0,Ip="";function Yp(){Re="kumanda",ks=null,mt.s=mt.f=mt.u=0,mt.g=se.gaz?1:0;let a=se.mod==="yaris";dt.className="kumanda",dt.innerHTML=`<div class="ark" style="background-image:url(${ka(se.harita)})"></div><div class="ust">${Kt("hap cn",`<i class="nb"></i><b>Araç ekranında</b><span id="kh">${ti[se.harita].ad}</span>`)}<div class="bos"></div>${Kt("hap",'<b id="k1">–</b><span id="k2"></span>')}${bt("oy",$e("oyna")+"Oyna","Oyna",'data-k="basla" id="yz" hidden')}${bt("yuv",$e("dur"),"Duraklat",'data-k="dur" id="kd"')}${bt("yuv",$e("foto"),"Kamera",'data-k="cam"')}${bt("yuv",$e("araba"),"Garaj",'data-k="garaj"')}${Ra()}</div>
	<div class="ort"><div class="dirk" id="dk"><div class="cam jk" id="jk"><i class="l">${$e("sol")}</i><i class="r">${$e("sag")}</i><em id="dg"></em></div><span id="dy">Sola sağa çek, aşağı çekince fren</span></div><div class="bos"></div><div class="kos">${bt("yuv",$e("selek"),"Selektör",'id="sl"')}${bt("yuv",$e("korna"),"Korna",'id="kn"')}</div><div class="pdl"><button class="cam pdk" id="pf" aria-label="Fren"><b></b><span>Fren</span></button>${se.gaz?"":'<button class="cam pdk gz" id="pg" aria-label="Gaz"><b></b><span>Gaz</span></button>'}</div>${a?`<button class="cam gck" id="pu" aria-label="Güç"><svg viewBox="0 0 80 80"><circle cx="40" cy="40" r="36"/><circle id="gh" class="d" cx="40" cy="40" r="36" pathLength="100"/></svg>${$e("guc")}<span>Güç</span></button>`:""}</div><div id="bil"></div>`;let e=(n,r)=>{let s=nt(n);s&&(s.onpointerdown=o=>{var l;s.setPointerCapture(o.pointerId),mt[r]=1,s.classList.add("on"),(l=navigator.vibrate)==null||l.call(navigator,12)},s.onpointerup=s.onpointercancel=()=>{mt[r]=0,s.classList.remove("on")})};e("#pf","f"),e("#pg","g"),e("#pu","u"),Wp(n=>Se==null?void 0:Se.arac("korna",String(n)),()=>Se==null?void 0:Se.arac("selek",""));let t=nt("#jk"),i=n=>{let r=t.getBoundingClientRect(),s=r.width/2-34,o=n.clientX-r.left-r.width/2,l=n.clientY-r.top-r.height/2,c=Math.max(1,Math.hypot(o,l)/s),h=o/c/s;mt.y=l/c/s,mt.s=Math.sign(h)*Math.pow(Math.abs(h),1.3),mt.f=mt.y>.6?1:0};mt.y=0,t.onpointerdown=n=>{var r;t.setPointerCapture(n.pointerId),mt.tut=n.pointerId,(r=navigator.vibrate)==null||r.call(navigator,10),i(n)},t.onpointermove=n=>{n.pointerId===mt.tut&&i(n)},t.onpointerup=t.onpointercancel=()=>{mt.tut=null,mt.y=mt.f=0,mt.sen||(mt.s=0)}}window.addEventListener("devicemotion",a=>{var h;let e=Re==="kumanda",t=Re==="oyun"&&se.egim,i=a.accelerationIncludingGravity;if(!(e||t)||!i||i.x==null)return;let{x:n,y:r}=i;if(Math.hypot(n,r)<3)return;let s=((h=screen.orientation)==null?void 0:h.angle)??window.orientation??90,o=(s===90?Math.atan2(r,n):s===270||s===-90?Math.atan2(-r,-n):Math.atan2(-n,r))*57.3,l=Math.max(0,Math.abs(o)-2)/30,c=Math.sign(o)*Math.min(1,l);if(t){V.in.steer=c;return}if(!mt.sen){mt.sen=1;let u=nt("#dy");u&&(u.textContent="Çek ya da telefonu direksiyon gibi çevir")}mt.tut==null&&(mt.s=mt.s*.6+c*.4)});function Kp(a){let e=nt("#dg");if(e){let i=e.parentNode.clientWidth/2-34;e.style.transform=`translate(${(Math.sign(mt.s)*Math.pow(Math.abs(mt.s),.77)*i).toFixed(1)}px,${((mt.y||0)*i).toFixed(1)}px)`}let t=[mt.s.toFixed(2),mt.f,mt.g,mt.u].join();(t!==Ip&&a-iu>33||a-iu>220)&&(Ip=t,iu=a,Se==null||Se.gir(+mt.s.toFixed(2),mt.f,mt.g,mt.u))}window.yolda={arac(a,e,t){if(Ft.hiz=a,Lr[e]&&(Ft.hava=e),Ts[t]&&(Ft.saat=t),fn==="yolcu"&&Re==="kumanda"&&ru()){Se==null||Se.arac("birak",""),Qn().then(()=>Ti("Araba gidiyor, oyun telefonda"));return}if(fn!=="arac")return;Ft.dz=a<3?Ft.dz+1:0;let i=performance.now();if(i-(this.at||0)>600&&Re!=="yukle"&&(this.tik=(this.tik||0)+1),this.at=i,dt.classList.toggle("kilit",a>=8&&Re!=="canli"),a>=8&&Re&&Re!=="canli"&&Re!=="yukle"&&!((Re==="oyun"||Re==="bitti")&&this.yolcu())){S0();return}if(V.gercek=Re==="canli"?a:null,Re==="canli"){V.o.hiz=Math.max(0,a)/3.6;let n=nt("#oyna");n&&(n.hidden=Ft.dz<4);let r=nt("#cy");r&&(r.textContent=Ft.dz>=4?"araban duruyor":"arabanla birlikte gidiyor")}},hareket(a,e){Re!=="canli"||!V.o||(Ft.hiz=a,V.gercek=a,V.o.hiz=Math.max(0,a)/3.6,V.o.don=-e/57.3)},yolcu(){return!!this.yo&&this.tik<4&&!ru()},gir(a,e,t,i){this.yo=performance.now(),this.tik=0,Re==="oyun"&&(V.in={steer:a,fren:e,gas:t,guc:i},this.son=this.yo,dt.classList.contains("uzak")||dt.classList.add("uzak"))},agGel(a){var e,t,i;if(typeof a=="string")try{a=JSON.parse(a)}catch{return}if(a){if(a.d){if(!(Ve!=null&&Ve.kur)||!V.cars)return;Ve.ev?V.uzakAl(1,a.d[0]):a.d.forEach((n,r)=>V.uzakAl(r+1,n));return}if(a.r!=null&&ui[a.r]&&a.t!=="git"&&(ml=a.r),xi()){a.t==="basla"&&ti[(e=a.c)==null?void 0:e.harita]?(Object.assign(se,a.c,{mod:"yaris"}),Ve={id:a.id},Ot=!1,Qn()):a.t==="git"&&Ve?(Ve.git=1,V.bekle=0):a.t==="dur"&&Ca("Yarış bitti");return}if(a.t==="hazir"&&a.id===(Ve==null?void 0:Ve.id))Ve.hazir=1;else if(a.t==="merhaba"&&Ve&&a.id===Ve.id&&((t=V.cars)!=null&&t[1]))V.cars[1].uzak=1;else if(a.t==="koptu"){let n=(Ve==null?void 0:Ve.kur)&&((i=V.cars)==null?void 0:i[1]);n!=null&&n.uzak&&(n.uzak=0,n.tx=n.x,n.vt=34,Ti("İkinci oyuncu ayrıldı")),Ve&&(Ve.hazir=1),Re==="sec"&&wi&&(wi=0,Ir(),Ti("İkinci telefon ayrıldı"))}}},komut(a,e){if(a==="birak"){this.yo=0;return}if(a==="korna"||a==="selek"){Re==="oyun"&&!Ot?a==="korna"?dl(+e):Hp():dl(0);return}if(this.yo=performance.now(),this.tik=0,Re==="yukle"){a==="basla"&&(this.bek=e);return}if(Re==="canli"&&a!=="basla"){a==="cam"&&ou();return}if(Re==="canli"&&Object.assign(se,en("sec",{}),{cam:se.cam}),a==="basla"){if(e){let t=JSON.parse(e);wi=t.iki?1:0,ml=t.r2??4,delete t.iki,delete t.r2,Object.assign(se,t,{cam:se.cam}),Jn()}Ot&&(Ot=!1),Qn()}else a==="dur"?Ea():a==="cam"?ou():a==="garaj"&&(Ot=!1,bi())},durum(){let a=se.mod==="yaris",e={e:Re,dur:Ot,mod:se.mod,harita:se.harita};return Re==="canli"&&V.cars&&Object.assign(e,{hz:Ft.hiz,a:String(Math.max(0,Ft.hiz)),b:"km/s · arabanın hızı",dz:Ft.dz}),Re==="oyun"&&V.cars&&Object.assign(e,{hz:Math.round(V.cars[0].v*3.6),a:a?String(V.sira()):((((Vt==null?void 0:Vt.km)||0)+V.yolu)/1e3).toFixed(1).replace(".",","),b:a?`/6 · Tur ${Math.max(1,Math.min(V.turSay,V.cars[0].lap+1))}/${V.turSay}`:"km · ×"+V.kat,gu:V.guc,geri:V.hal==="geri"}),Re==="bitti"&&(e.s=this.sonuc),Re==="garaj"&&V.me&&(e.yaw=+V.me.rotation.y.toFixed(3)),JSON.stringify(e)},durumYaz(a){var r,s;if(Re!=="kumanda"||!a)return;typeof a=="string"&&(a=JSON.parse(a));let e=ks==null?void 0:ks.e;ks=a;let t=(o,l)=>{let c=nt(o);c&&c.textContent!==l&&(c.textContent=l)};if(a.e==="yok"){bi(),Ti("Araç ekranındaki oyun kapandı");return}let i=nt("#yz");i&&(i.hidden=a.e!=="canli",nt("#kd").hidden=!i.hidden),t("#k1",a.a||"–"),t("#k2",a.dur?"Durdu":a.b||(a.e==="yukle"?"Yükleniyor":""));let n=nt("#gh");if(n&&(n.style.strokeDashoffset=100-(a.gu||0)*100),a.e==="bitti"&&e!=="bitti"){let o=document.createElement("div");o.id="dr",o.innerHTML=Kt("sonuc",`<h1>${((r=a.s)==null?void 0:r.sira)||""}. oldun</h1><div class="iki">${bt("",$e("araba")+"Harita seç","Harita seç",'data-k="garaj"')}${bt("ana",$e("oyna")+(((s=a.s)==null?void 0:s.dv)||"Yeniden yarış"),"Devam",'data-k="basla"')}</div>`),dt.append(o)}else if(a.e!=="bitti"){let o=nt("#dr");o&&!a.dur&&o.remove()}},gizle(a){a?(Er(),dl(0),Re==="oyun"&&!Ot&&Ea(),Rt==null||Rt.a.suspend(),this.uyku=1):(this.uyku=0,(Re!=="oyun"||!Ot)&&(Rt==null||Rt.a.resume()))},geri(){return Re==="oyun"?(Ot?bi():Ea(),!0):Re==="kumanda"?(Se==null||Se.arac("garaj",""),bi(),!0):nt("#dr")?(nt("#dr").remove(),!0):Re==="iki"?(su(),!0):Re==="sec"||Re==="gorev"||Re==="bitti"?(Ot=!1,bi(),!0):!1}};function Ea(){if(Re!=="oyun")return;Ot=!Ot;let a=nt("#dr");if(!Ot){a==null||a.remove();return}a=document.createElement("div"),a.id="dr",a.innerHTML=Kt("sonuc",`<h1>${Ve?"Yarış sürüyor":"Durdu"}</h1><div class="uc"><button data-t="gaz" class="${se.gaz?"on":""}">Otomatik gaz</button>${fn==="arac"?"":`<button data-t="egim" class="${se.egim?"on":""}">Çevirerek sür</button>`}<button data-t="ses" class="${se.ses?"on":""}">Ses</button></div><div class="iki">${xi()?"":bt("",$e("araba")+"Garaj","Garaj",'data-a="garaj"')}${xi()||Ve?"":bt("",$e("yine")+"Baştan","Baştan",'data-a="basla"')}${bt("ana",$e("oyna")+"Devam","Devam",'data-a="dur"')}</div>`),dt.append(a)}var T0=()=>dt.classList.toggle("ici",V.ic);function ou(){let a=["ic","arka","alcak","kus"];se.cam=a[(a.indexOf(se.cam)+1)%4],V.o&&V.cars&&(V.kamera(se.cam),T0()),Jn()}dt.addEventListener("click",a=>{var i,n,r;let e=a.target.closest("button");if(!e)return;Re!=="kumanda"&&gl();let t=e.dataset;if(t.p){Rr=t.p==="<"?Rr.slice(0,-1):Dp(Rr+t.p),qp();return}if(t.k){Se==null||Se.arac(t.k,""),t.k==="garaj"&&bi();return}if(t.renk)se.renk=+t.renk,Jn(),bi(),Ln({t:"renk",r:se.renk});else if(t.mod)se.mod=t.mod,Jn(),bi();else if(t.s){let[s,o]=t.s.split(":");if(se[s]=o,s==="harita"&&(cu()&&(se.tur="5"),se.hava=ti[o].hava,se.saat=ti[o].saat),Jn(),s==="yer"){Aa("yerSec",1),bi();return}let l=(i=nt(".har"))==null?void 0:i.scrollLeft;Ir(),nt(".har").scrollLeft=l,s==="tur"&&(nt(".har").scrollLeft=0)}else if(t.t&&t.t.includes(":")){let[s,o]=t.t.split(":");s==="gid"?Aa("gid",+o):(se[s]=+o,Jn(),s==="ses"&&!se.ses&&kp()),Pp()}else if(t.t)if(se[t.t]=se[t.t]?0:1,Jn(),e.classList.toggle("on"),t.t==="egim")V.in.steer=0;else if(t.t==="ses")se.ses?gl():kp();else{let s=Ot;uu(),Ot=!1,s&&Ea()}else t.a==="cam"?ou():t.a==="kapat"?(Re==="kumanda"&&(Se==null||Se.arac("kapat","")),Se==null||Se.kapat()):(r=(n={sec:Ir,garaj:bi,gorev:x0,ikiAc:()=>wi?su():v0(),ikiKapat:su,tam:()=>{var s,o;return(o=(s=document.documentElement).requestFullscreen)==null?void 0:o.call(s).then(()=>{var l,c;return(c=(l=screen.orientation)==null?void 0:l.lock)==null?void 0:c.call(l,"landscape")}).catch(()=>0)},ayar:Pp,plaka:y0,plkal:()=>{se.plaka=Dp(Rr).trim()||"34 YLD 210",Jn(),bi()},kapa:()=>{var s;return(s=nt("#dr"))==null?void 0:s.remove()},basla:()=>{oi&&Ot&&(oi=null),Qn()},dur:Ea})[t.a])==null||r.call(n)});var Dp=a=>a.toLocaleUpperCase("tr").replace(/[^0-9A-ZÇĞİÖŞÜ ]/g,"").replace(/ +/g," ").slice(0,11),Zn=(a,e)=>{let t={ArrowLeft:"l",a:"l",ArrowRight:"r",d:"r",ArrowUp:"g",w:"g",ArrowDown:"f",s:"f"," ":"b",Shift:"b"}[a.key];!t||Re!=="oyun"||(a.preventDefault(),Zn[t]=e,V.in.steer=(Zn.r?1:0)-(Zn.l?1:0),V.in.fren=Zn.f?1:0,V.in.guc=Zn.b?1:0,V.in.gas=se.gaz||Zn.g?1:0)};addEventListener("keydown",a=>{a.key==="Escape"?Ea():Zn(a,1)});addEventListener("keyup",a=>Zn(a,0));document.addEventListener("visibilitychange",()=>{document.hidden&&Re==="oyun"&&!Ot&&Ea()});var Up=innerWidth;addEventListener("resize",()=>{Re==="garaj"&&innerWidth!==Up&&!nt("#dr")&&bi(),Up=innerWidth});var Cr=0,Rs=-1;function du(a){a.forEach(([e,t],i)=>setTimeout(()=>{Ti(`${e} · ${t} yıldız`,"yildiz"),vl(880,.3)},400+i*1900))}var kn=null;function w0(){let a=performance.now();if(!kn){kn={t:a,y:V.yolu,g:V.gecti||0};return}if(a-kn.t<500)return;let e=V.yolu-kn.y,t=(V.gecti||0)-kn.g;if(kn={t:a,y:V.yolu,g:Math.max(kn.g,V.gecti||0)},V.gecti===0&&(kn.g=0),Re==="canli"){zi("canli",e);return}let i=V.o;du([...zi("yol",e,i),...zi("gecis",t),...se.mod==="surus"?[...zi("temiz",V.temiz),...zi("puan",Math.floor(V.puan))]:[]])}function lu(){Ot||w0();let a=V.cars[0],e=(n,r)=>{let s=nt(n);s&&s.textContent!==r&&(s.textContent=r)};(Re!=="canli"||Ft.hiz<0)&&e("#hz",String(Math.round(a.v*3.6)));let t=nt("#nok");if(t&&(t.innerHTML=V.cars.filter(n=>!n.ters).map(n=>{let r=V.kx(n.c.position);return`<circle cx="${r[0].toFixed(1)}" cy="${r[1].toFixed(1)}" r="${n.me?5.4:3.4}" class="${n.me?"me":Ve&&n===V.cars[1]?"ra":""}"/>`}).reverse().join("")),Vt&&!Vt.gec){if(V.yolu>au-900&&!Vt.on){Vt.on=1;let n=jp(Vt);V.yukle({harita:n[0],hava:n[1],saat:n[2]}).catch(()=>0)}V.yolu>au&&M0()}if(Re==="canli"){Ft.hiz>=0&&e("#hz",String(Ft.hiz));return}if(se.mod==="yaris")e("#yr",String(V.sira())),e("#tr",`${Math.max(1,Math.min(V.turSay,a.lap+1))}/${V.turSay}`),e("#sr",Pr(V.sure)),Ve&&e("#rk",V.cars[1].uzak?V.dizi().indexOf(1)+1+".":"Ayrıldı"),nt("#gh").style.strokeDashoffset=100-V.guc*100,nt("#gc").classList.toggle("var",V.guc>.25);else{e("#kt","×"+V.kat);let n=(((Vt==null?void 0:Vt.km)||0)+V.yolu)/1e3;e("#km",n.toLocaleString("tr",{minimumFractionDigits:1,maximumFractionDigits:1})+" km"),e("#pn",Math.round(V.puan).toLocaleString("tr")),nt("#tz").style.width=(V.kat>=5?100:V.temiz%500/5)+"%",nt("#lm").classList.toggle("asti",a.v*3.6>V.limit*1.1)}let i=nt("#orta");if(V.hal==="geri"&&V.bekle)Rs!==-2&&(Rs=-2,i.innerHTML=`<div class="cam hap"><b>${xi()?"Öbür oyuncu bekleniyor":"İkinci oyuncu hazırlanıyor"}</b></div>`);else if(V.hal==="geri"){let n=Math.ceil(V.geri-.6);n!==Rs&&(Rs=n,i.innerHTML=n>0?`<b>${n}</b>`:"",n>0&&vl(520))}else i.innerHTML&&(i.innerHTML="",Rs=-1)}var Ye={y:-.62,v:0,u:0,k:1,t:0,bos:9,id:null,bu:0};function E0(a){var t;if(!V.me)return;Ye.id==null?(Ye.bos+=a,Ye.y+=Ye.v*a,Ye.v*=Math.exp(-a*2.6),Math.abs(Ye.v)<.02&&(Ye.v=0),Ye.bos>5&&(Ye.k=Math.min(1,Ye.k+a/3),Ye.t+=a*.22*Ye.k)):Ye.v*=Math.exp(-a*9);let e=Ye.y+Math.sin(Ye.t)*.5;V.me.rotation.y=e,V.ref&&(V.ref.rotation.y=e),(t=V.kaldir)==null||t.call(V,Ye.u)}addEventListener("pointerdown",a=>{var e,t;Re!=="garaj"||Ye.id!=null||nt("#dr")||(t=(e=a.target).closest)!=null&&t.call(e,"button,input,.cam")||(Ye.y+=Math.sin(Ye.t)*.5,Ye.t=Ye.k=Ye.v=Ye.bos=0,Ye.id=a.pointerId,Ye.px=a.clientX,Ye.py=a.clientY,Ye.pt=a.timeStamp)});addEventListener("pointermove",a=>{var i;if(a.pointerId!==Ye.id)return;if(Re!=="garaj"){Ye.id=null;return}let e=(a.clientX-Ye.px)*5.2/Math.max(420,Math.min(innerWidth,900)),t=Math.max(.004,(a.timeStamp-Ye.pt)/1e3);Ye.y+=e,Ye.v=Ye.v*.4+Math.max(-7,Math.min(7,e/t))*.6,Ye.u=Math.max(-.6,Math.min(1,Ye.u+(a.clientY-Ye.py)/innerHeight*1.6)),Ye.px=a.clientX,Ye.py=a.clientY,Ye.pt=a.timeStamp,Ye.bu+=Math.abs(e),Ye.bu>1&&((i=nt("#cvr"))==null||i.classList.add("git"))});for(let a of["pointerup","pointercancel"])addEventListener(a,e=>{e.pointerId===Ye.id&&(Ye.id=null,Ye.bos=0,Ye.bu>1&&Aa("cevirdi",1))});function A0(a){if(!V.derleniyor){if(V.mod==="garaj"){E0(a),V.ciz();return}if(!(!V.cars||Re==="yukle")){if(!Ot||Ve){for(Cr=Math.min(.1,Cr+a);Cr>=1/120;)V.step(1/120),Cr-=1/120;V.yerlestir(a)}if(V.ciz(),Re==="oyun"||Re==="canli"){lu();let e=V.cars[0];Rt==null||Rt.ayar({v:e.v,gaz:V.in.gas&&V.hal==="sur"?1:0,fren:V.in.fren,a:e.a||0,kay:Math.abs(e.kay||0),dis:e.dis,yaris:se.mod==="yaris",ic:V.ic,yagmur:V.o.hava==="yagmur",dur:Ot&&!Ve||Re==="canli"},a)}}}}var Is=[[1,1,1],[.86,1,1],[.72,1,1],[.72,0,1],[.6,0,1],[.6,0,0],[.48,0,0]],Zi=Math.min(Is.length-1,Math.max(0,+(lt.kd??en("kademe",0))||0)),zp=0,R0=Is.map(()=>0),Cs=0,pn=-2,ul=0,Np=0,$p=null,C0=0;function nu(){if($p=V.comp,V.sade)return;let[a,e,t]=Is[Zi],i=+(Math.min(2,devicePixelRatio||1)*(V.mod==="garaj"?Math.max(.8,a):a)).toFixed(2);V.comp.guc=e?V.parlama[0]:0,V.ren.shadowMap.enabled!==!!t&&(V.ren.shadowMap.enabled=!!t,V.sc.traverse(n=>{n.material&&[].concat(n.material).forEach(r=>r.needsUpdate=!0)})),Math.abs(i-V.ren.getPixelRatio())>.02&&(V.ren.setPixelRatio(i),V.boy())}function k0(a){var i;if(!V.comp)return;if($p!==V.comp){nu(),Cs=0,pn=-2;return}if(lt.kd||V.mod==="garaj"||Ot||V.sade||Re==="yukle"){Cs=0,pn=Math.min(0,pn);return}if(a>.25&&++Np<4||(a<=.25&&(Np=0),pn+=a,pn<0)||(Cs++,pn<1.5))return;let e=Cs/pn,t=Re==="canli"?24:42;Cs=pn=0,window.FPS=e,++C0===12&&((i=Se==null?void 0:Se.hata)==null||i.call(Se,`${Math.round(e)} kare/sn, görüntü kademesi ${Zi} · ${V.kart.slice(0,60)}`)),e<t&&Zi<Is.length-1?(++R0[Zi]>1&&(zp=Zi+1),Zi=Math.min(Is.length-1,Zi+(e<t*.6?2:1)),ul=0,Aa("kademe",Zi),nu(),pn=-.7):e>(Re==="canli"?28.5:56)&&Zi>zp?++ul>=6&&(Zi--,ul=0,Aa("kademe",Zi),nu(),pn=-.7):ul=0}function Jp(a){if(requestAnimationFrame(Jp),window.yolda.uyku){Pn=a;return}if(Re==="kumanda"){Pn=a,Kp(a);return}if(a-Pn<(Re==="canli"||Re==="garaj"&&Ye.id==null&&Math.abs(Ye.v)<.1?30:13))return;if(Re==="sec"||Re==="gorev"||Re==="iki"||Re==="bekle"||Re==="bitti"&&!Ve){Pn=a;return}window.yolda.son&&Re==="oyun"&&performance.now()-window.yolda.son>700&&(window.yolda.son=0,V.in={steer:0,fren:0,gas:se.gaz?1:0,guc:0}),Ve!=null&&Ve.kur&&V.cars&&a-(Ve.gt||0)>48&&(Ve.gt=a,Ve.ev?(V.bekle&&(Ve.hazir||a-Ve.t0>45e3)&&(V.bekle=0,Ln({t:"git"})),Ln({d:[0,2,3,4,5].map(i=>V.uzakVer(i))})):Ln({d:[V.uzakVer(0)]}));let e=(a-Pn)/1e3,t=Math.min(.05,e);Pn=a,!lt.elle&&(A0(t),k0(e))}V.boy();lt.kd&&(window.G=V,V.gor=Qh);lt.dene?(se.yol="uzun",se.mod="surus",lt.elle=1,Qn({auto:1,v:24,vt:25}).then(async()=>{for(let a=0;a<400&&((Vt==null?void 0:Vt.km)||0)<au*13;a++){if(!Vt.gec){for(let e=0;e<240;e++)V.step(1/60);V.yerlestir(1/60),V.ciz(),lu()}await new Promise(e=>setTimeout(e,40))}console.log("bitti",Vt.km|0),document.title="ok"})):lt.ekran==="kumanda"?(Yp(),lt.hiz&&(mt.s=-.2,Kp(0),window.yolda.durumYaz({e:"oyun",a:"3",b:"/6 · Tur 2/5",gu:.65})),setTimeout(()=>document.title="ok",900)):lt.ekran==="sec"?(Ir(),setTimeout(()=>document.title="ok",900)):lt.ekran==="bitti"?Qn({auto:1,v:20}).then(()=>{for(let a=0;a<200;a++)V.step(1/60),V.yerlestir(1/60);V.ciz(),Re="oyun",Xp({sira:1,dizi:[0,3,1,5,2,4],sure:168.4,tur:81.7}),setTimeout(()=>document.title="ok",400)}):lt.ekran==="oyun"||lt.ekran==="canli"?Qn({auto:+(lt.auto??1),v:+(lt.v||30),vt:+(lt.vt||38),canli:lt.ekran==="canli"}).then(()=>{lt.ekran==="canli"&&(Ft.hiz=+(lt.v||20)*3.6|0);let a=+(lt.t||4)*60;lt.guc&&(V.guc=+lt.guc);for(let e=0;e<a;e++)V.step(1/60),V.yerlestir(1/60);lt.lap&&V.cars.forEach(e=>e.lap=+lt.lap-1),lt.sure&&(V.sure=+lt.sure),lt.puan&&(V.puan=+lt.puan,V.temiz=1360,V.kat=3),V.yerlestir(1/60),V.ciz(),lu(),lt.bil&&Ti(...lt.bil.split("|")),setTimeout(()=>{V.ciz(),document.title="ok"},500)}):(dt.className="yukle",xi()&&(se.renk=4,se.gaz=1,se.cam="arka",Vp(),setInterval(()=>Ln({t:"p"}),3e3)),V.arabaYukle().then(()=>{Re||bi(),setTimeout(()=>document.title="ok",700)}).catch(a=>{var e;console.log(a.stack),dt.innerHTML='<div class="cam yk"><b>Oyun açılamadı</b></div>',(e=Se==null?void 0:Se.hata)==null||e.call(Se,a.message)}));requestAnimationFrame(a=>{Pn=a,Jp(a)});export{A0 as kare};
