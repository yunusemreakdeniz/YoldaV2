var Pp=Object.defineProperty;var kp=(a,e)=>{for(var t in e)Pp(a,t,{get:e[t],enumerable:!0})};var fd=2;var Lp=0,nr=1,wt=2;var Do=2;var md=5,vn=100,Ip=101,Dp=102;var Up=200,Uo=201,Np=202,zp=203,Wl=204,jl=205,Fp=206,Op=207,Bp=208,Gp=209,Vp=210,Hp=211,qp=212,Wp=213,jp=214,Xp=0,Yp=1,Kp=2,Jp=3,$p=4,Zp=5,Qp=6,ef=7;var gd=4;var vd=300,Ha=301,qa=302,Xl=303,Yl=304,No=306,yn=1e3,Or=1001,Kl=1002,Bi=1003,tf=1004;var bs=1005;var Oi=1006,ll=1007;var Fa=1008;var Nn=1009,bd=1010,xd=1011,Br=1012,gh=1013,ta=1014,Ji=1015,pa=1016,vh=1017,bh=1018,Wa=1020,yd=35902,_d=1021,zo=1022,$i=1023,Md=1024,Sd=1025,Gr=1026,ja=1027,xh=1028,yh=1029,Td=1030,_h=1031;var Mh=1033,eo=33776,to=33777,io=33778,no=33779,Jl=35840,$l=35841,Zl=35842,Ql=35843,ec=36196,tc=37492,ic=37496,nc=37808,ac=37809,rc=37810,sc=37811,oc=37812,lc=37813,cc=37814,hc=37815,uc=37816,dc=37817,pc=37818,fc=37819,mc=37820,gc=37821,ao=36492,vc=36494,bc=36495,wd=36283,xc=36284,yc=36285,_c=36286;var ro=2300,Mc=2301,cl=2302,Qh=2400,eu=2401,tu=2402;var Ed=3201;var za="",Ft="srgb",ar="srgb-linear",Fo="linear",St="srgb";var xa=7680;var nf=512,af=513,rf=514,sf=515,of=516,lf=517,cf=518,hf=519,Sc=35044;var iu="300 es",Xa=2e3,so=2001,zn=class{addEventListener(e,t){this._listeners===void 0&&(this._listeners={});let i=this._listeners;i[e]===void 0&&(i[e]=[]),i[e].indexOf(t)===-1&&i[e].push(t)}hasEventListener(e,t){if(this._listeners===void 0)return!1;let i=this._listeners;return i[e]!==void 0&&i[e].indexOf(t)!==-1}removeEventListener(e,t){if(this._listeners===void 0)return;let i=this._listeners[e];if(i!==void 0){let n=i.indexOf(t);n!==-1&&i.splice(n,1)}}dispatchEvent(e){if(this._listeners===void 0)return;let t=this._listeners[e.type];if(t!==void 0){e.target=this;let i=t.slice(0);for(let n=0,r=i.length;n<r;n++)i[n].call(this,e);e.target=null}}},si=["00","01","02","03","04","05","06","07","08","09","0a","0b","0c","0d","0e","0f","10","11","12","13","14","15","16","17","18","19","1a","1b","1c","1d","1e","1f","20","21","22","23","24","25","26","27","28","29","2a","2b","2c","2d","2e","2f","30","31","32","33","34","35","36","37","38","39","3a","3b","3c","3d","3e","3f","40","41","42","43","44","45","46","47","48","49","4a","4b","4c","4d","4e","4f","50","51","52","53","54","55","56","57","58","59","5a","5b","5c","5d","5e","5f","60","61","62","63","64","65","66","67","68","69","6a","6b","6c","6d","6e","6f","70","71","72","73","74","75","76","77","78","79","7a","7b","7c","7d","7e","7f","80","81","82","83","84","85","86","87","88","89","8a","8b","8c","8d","8e","8f","90","91","92","93","94","95","96","97","98","99","9a","9b","9c","9d","9e","9f","a0","a1","a2","a3","a4","a5","a6","a7","a8","a9","aa","ab","ac","ad","ae","af","b0","b1","b2","b3","b4","b5","b6","b7","b8","b9","ba","bb","bc","bd","be","bf","c0","c1","c2","c3","c4","c5","c6","c7","c8","c9","ca","cb","cc","cd","ce","cf","d0","d1","d2","d3","d4","d5","d6","d7","d8","d9","da","db","dc","dd","de","df","e0","e1","e2","e3","e4","e5","e6","e7","e8","e9","ea","eb","ec","ed","ee","ef","f0","f1","f2","f3","f4","f5","f6","f7","f8","f9","fa","fb","fc","fd","fe","ff"],nu=1234567,Ba=Math.PI/180,Ya=180/Math.PI;function Zi(){let a=4294967295*Math.random()|0,e=4294967295*Math.random()|0,t=4294967295*Math.random()|0,i=4294967295*Math.random()|0;return(si[255&a]+si[a>>8&255]+si[a>>16&255]+si[a>>24&255]+"-"+si[255&e]+si[e>>8&255]+"-"+si[e>>16&15|64]+si[e>>24&255]+"-"+si[63&t|128]+si[t>>8&255]+"-"+si[t>>16&255]+si[t>>24&255]+si[255&i]+si[i>>8&255]+si[i>>16&255]+si[i>>24&255]).toLowerCase()}function Yt(a,e,t){return Math.max(e,Math.min(t,a))}function Tc(a,e){return(a%e+e)%e}function Ur(a,e,t){return(1-t)*a+t*e}function Fi(a,e){switch(e.constructor){case Float32Array:return a;case Uint32Array:return a/4294967295;case Uint16Array:return a/65535;case Uint8Array:return a/255;case Int32Array:return Math.max(a/2147483647,-1);case Int16Array:return Math.max(a/32767,-1);case Int8Array:return Math.max(a/127,-1);default:throw new Error("Invalid component type.")}}function yt(a,e){switch(e.constructor){case Float32Array:return a;case Uint32Array:return Math.round(4294967295*a);case Uint16Array:return Math.round(65535*a);case Uint8Array:return Math.round(255*a);case Int32Array:return Math.round(2147483647*a);case Int16Array:return Math.round(32767*a);case Int8Array:return Math.round(127*a);default:throw new Error("Invalid component type.")}}var gi={DEG2RAD:Ba,RAD2DEG:Ya,generateUUID:Zi,clamp:Yt,euclideanModulo:Tc,mapLinear:function(a,e,t,i,n){return i+(a-e)*(n-i)/(t-e)},inverseLerp:function(a,e,t){return a!==e?(t-a)/(e-a):0},lerp:Ur,damp:function(a,e,t,i){return Ur(a,e,1-Math.exp(-t*i))},pingpong:function(a,e=1){return e-Math.abs(Tc(a,2*e)-e)},smoothstep:function(a,e,t){return a<=e?0:a>=t?1:(a=(a-e)/(t-e))*a*(3-2*a)},smootherstep:function(a,e,t){return a<=e?0:a>=t?1:(a=(a-e)/(t-e))*a*a*(a*(6*a-15)+10)},randInt:function(a,e){return a+Math.floor(Math.random()*(e-a+1))},randFloat:function(a,e){return a+Math.random()*(e-a)},randFloatSpread:function(a){return a*(.5-Math.random())},seededRandom:function(a){a!==void 0&&(nu=a);let e=nu+=1831565813;return e=Math.imul(e^e>>>15,1|e),e^=e+Math.imul(e^e>>>7,61|e),((e^e>>>14)>>>0)/4294967296},degToRad:function(a){return a*Ba},radToDeg:function(a){return a*Ya},isPowerOfTwo:function(a){return!(a&a-1)&&a!==0},ceilPowerOfTwo:function(a){return Math.pow(2,Math.ceil(Math.log(a)/Math.LN2))},floorPowerOfTwo:function(a){return Math.pow(2,Math.floor(Math.log(a)/Math.LN2))},setQuaternionFromProperEuler:function(a,e,t,i,n){let r=Math.cos,s=Math.sin,o=r(t/2),l=s(t/2),c=r((e+i)/2),h=s((e+i)/2),u=r((e-i)/2),d=s((e-i)/2),p=r((i-e)/2),m=s((i-e)/2);switch(n){case"XYX":a.set(o*h,l*u,l*d,o*c);break;case"YZY":a.set(l*d,o*h,l*u,o*c);break;case"ZXZ":a.set(l*u,l*d,o*h,o*c);break;case"XZX":a.set(o*h,l*m,l*p,o*c);break;case"YXY":a.set(l*p,o*h,l*m,o*c);break;case"ZYZ":a.set(l*m,l*p,o*h,o*c);break;default:console.warn("THREE.MathUtils: .setQuaternionFromProperEuler() encountered an unknown order: "+n)}},normalize:yt,denormalize:Fi},fe=class a{constructor(e=0,t=0){a.prototype.isVector2=!0,this.x=e,this.y=t}get width(){return this.x}set width(e){this.x=e}get height(){return this.y}set height(e){this.y=e}set(e,t){return this.x=e,this.y=t,this}setScalar(e){return this.x=e,this.y=e,this}setX(e){return this.x=e,this}setY(e){return this.y=e,this}setComponent(e,t){switch(e){case 0:this.x=t;break;case 1:this.y=t;break;default:throw new Error("index is out of range: "+e)}return this}getComponent(e){switch(e){case 0:return this.x;case 1:return this.y;default:throw new Error("index is out of range: "+e)}}clone(){return new this.constructor(this.x,this.y)}copy(e){return this.x=e.x,this.y=e.y,this}add(e){return this.x+=e.x,this.y+=e.y,this}addScalar(e){return this.x+=e,this.y+=e,this}addVectors(e,t){return this.x=e.x+t.x,this.y=e.y+t.y,this}addScaledVector(e,t){return this.x+=e.x*t,this.y+=e.y*t,this}sub(e){return this.x-=e.x,this.y-=e.y,this}subScalar(e){return this.x-=e,this.y-=e,this}subVectors(e,t){return this.x=e.x-t.x,this.y=e.y-t.y,this}multiply(e){return this.x*=e.x,this.y*=e.y,this}multiplyScalar(e){return this.x*=e,this.y*=e,this}divide(e){return this.x/=e.x,this.y/=e.y,this}divideScalar(e){return this.multiplyScalar(1/e)}applyMatrix3(e){let t=this.x,i=this.y,n=e.elements;return this.x=n[0]*t+n[3]*i+n[6],this.y=n[1]*t+n[4]*i+n[7],this}min(e){return this.x=Math.min(this.x,e.x),this.y=Math.min(this.y,e.y),this}max(e){return this.x=Math.max(this.x,e.x),this.y=Math.max(this.y,e.y),this}clamp(e,t){return this.x=Math.max(e.x,Math.min(t.x,this.x)),this.y=Math.max(e.y,Math.min(t.y,this.y)),this}clampScalar(e,t){return this.x=Math.max(e,Math.min(t,this.x)),this.y=Math.max(e,Math.min(t,this.y)),this}clampLength(e,t){let i=this.length();return this.divideScalar(i||1).multiplyScalar(Math.max(e,Math.min(t,i)))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this}negate(){return this.x=-this.x,this.y=-this.y,this}dot(e){return this.x*e.x+this.y*e.y}cross(e){return this.x*e.y-this.y*e.x}lengthSq(){return this.x*this.x+this.y*this.y}length(){return Math.sqrt(this.x*this.x+this.y*this.y)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)}normalize(){return this.divideScalar(this.length()||1)}angle(){return Math.atan2(-this.y,-this.x)+Math.PI}angleTo(e){let t=Math.sqrt(this.lengthSq()*e.lengthSq());if(t===0)return Math.PI/2;let i=this.dot(e)/t;return Math.acos(Yt(i,-1,1))}distanceTo(e){return Math.sqrt(this.distanceToSquared(e))}distanceToSquared(e){let t=this.x-e.x,i=this.y-e.y;return t*t+i*i}manhattanDistanceTo(e){return Math.abs(this.x-e.x)+Math.abs(this.y-e.y)}setLength(e){return this.normalize().multiplyScalar(e)}lerp(e,t){return this.x+=(e.x-this.x)*t,this.y+=(e.y-this.y)*t,this}lerpVectors(e,t,i){return this.x=e.x+(t.x-e.x)*i,this.y=e.y+(t.y-e.y)*i,this}equals(e){return e.x===this.x&&e.y===this.y}fromArray(e,t=0){return this.x=e[t],this.y=e[t+1],this}toArray(e=[],t=0){return e[t]=this.x,e[t+1]=this.y,e}fromBufferAttribute(e,t){return this.x=e.getX(t),this.y=e.getY(t),this}rotateAround(e,t){let i=Math.cos(t),n=Math.sin(t),r=this.x-e.x,s=this.y-e.y;return this.x=r*i-s*n+e.x,this.y=r*n+s*i+e.y,this}random(){return this.x=Math.random(),this.y=Math.random(),this}*[Symbol.iterator](){yield this.x,yield this.y}},Qe=class a{constructor(e,t,i,n,r,s,o,l,c){a.prototype.isMatrix3=!0,this.elements=[1,0,0,0,1,0,0,0,1],e!==void 0&&this.set(e,t,i,n,r,s,o,l,c)}set(e,t,i,n,r,s,o,l,c){let h=this.elements;return h[0]=e,h[1]=n,h[2]=o,h[3]=t,h[4]=r,h[5]=l,h[6]=i,h[7]=s,h[8]=c,this}identity(){return this.set(1,0,0,0,1,0,0,0,1),this}copy(e){let t=this.elements,i=e.elements;return t[0]=i[0],t[1]=i[1],t[2]=i[2],t[3]=i[3],t[4]=i[4],t[5]=i[5],t[6]=i[6],t[7]=i[7],t[8]=i[8],this}extractBasis(e,t,i){return e.setFromMatrix3Column(this,0),t.setFromMatrix3Column(this,1),i.setFromMatrix3Column(this,2),this}setFromMatrix4(e){let t=e.elements;return this.set(t[0],t[4],t[8],t[1],t[5],t[9],t[2],t[6],t[10]),this}multiply(e){return this.multiplyMatrices(this,e)}premultiply(e){return this.multiplyMatrices(e,this)}multiplyMatrices(e,t){let i=e.elements,n=t.elements,r=this.elements,s=i[0],o=i[3],l=i[6],c=i[1],h=i[4],u=i[7],d=i[2],p=i[5],m=i[8],x=n[0],f=n[3],v=n[6],g=n[1],b=n[4],y=n[7],w=n[2],A=n[5],D=n[8];return r[0]=s*x+o*g+l*w,r[3]=s*f+o*b+l*A,r[6]=s*v+o*y+l*D,r[1]=c*x+h*g+u*w,r[4]=c*f+h*b+u*A,r[7]=c*v+h*y+u*D,r[2]=d*x+p*g+m*w,r[5]=d*f+p*b+m*A,r[8]=d*v+p*y+m*D,this}multiplyScalar(e){let t=this.elements;return t[0]*=e,t[3]*=e,t[6]*=e,t[1]*=e,t[4]*=e,t[7]*=e,t[2]*=e,t[5]*=e,t[8]*=e,this}determinant(){let e=this.elements,t=e[0],i=e[1],n=e[2],r=e[3],s=e[4],o=e[5],l=e[6],c=e[7],h=e[8];return t*s*h-t*o*c-i*r*h+i*o*l+n*r*c-n*s*l}invert(){let e=this.elements,t=e[0],i=e[1],n=e[2],r=e[3],s=e[4],o=e[5],l=e[6],c=e[7],h=e[8],u=h*s-o*c,d=o*l-h*r,p=c*r-s*l,m=t*u+i*d+n*p;if(m===0)return this.set(0,0,0,0,0,0,0,0,0);let x=1/m;return e[0]=u*x,e[1]=(n*c-h*i)*x,e[2]=(o*i-n*s)*x,e[3]=d*x,e[4]=(h*t-n*l)*x,e[5]=(n*r-o*t)*x,e[6]=p*x,e[7]=(i*l-c*t)*x,e[8]=(s*t-i*r)*x,this}transpose(){let e,t=this.elements;return e=t[1],t[1]=t[3],t[3]=e,e=t[2],t[2]=t[6],t[6]=e,e=t[5],t[5]=t[7],t[7]=e,this}getNormalMatrix(e){return this.setFromMatrix4(e).invert().transpose()}transposeIntoArray(e){let t=this.elements;return e[0]=t[0],e[1]=t[3],e[2]=t[6],e[3]=t[1],e[4]=t[4],e[5]=t[7],e[6]=t[2],e[7]=t[5],e[8]=t[8],this}setUvTransform(e,t,i,n,r,s,o){let l=Math.cos(r),c=Math.sin(r);return this.set(i*l,i*c,-i*(l*s+c*o)+s+e,-n*c,n*l,-n*(-c*s+l*o)+o+t,0,0,1),this}scale(e,t){return this.premultiply(hl.makeScale(e,t)),this}rotate(e){return this.premultiply(hl.makeRotation(-e)),this}translate(e,t){return this.premultiply(hl.makeTranslation(e,t)),this}makeTranslation(e,t){return e.isVector2?this.set(1,0,e.x,0,1,e.y,0,0,1):this.set(1,0,e,0,1,t,0,0,1),this}makeRotation(e){let t=Math.cos(e),i=Math.sin(e);return this.set(t,-i,0,i,t,0,0,0,1),this}makeScale(e,t){return this.set(e,0,0,0,t,0,0,0,1),this}equals(e){let t=this.elements,i=e.elements;for(let n=0;n<9;n++)if(t[n]!==i[n])return!1;return!0}fromArray(e,t=0){for(let i=0;i<9;i++)this.elements[i]=e[i+t];return this}toArray(e=[],t=0){let i=this.elements;return e[t]=i[0],e[t+1]=i[1],e[t+2]=i[2],e[t+3]=i[3],e[t+4]=i[4],e[t+5]=i[5],e[t+6]=i[6],e[t+7]=i[7],e[t+8]=i[8],e}clone(){return new this.constructor().fromArray(this.elements)}},hl=new Qe;function Ad(a){for(let e=a.length-1;e>=0;--e)if(a[e]>=65535)return!0;return!1}function Vr(a){return document.createElementNS("http://www.w3.org/1999/xhtml",a)}function uf(){let a=Vr("canvas");return a.style.display="block",a}var au={};function Dr(a){a in au||(au[a]=!0,console.warn(a))}var mt={enabled:!0,workingColorSpace:ar,spaces:{},convert:function(a,e,t){return this.enabled!==!1&&e!==t&&e&&t&&(this.spaces[e].transfer===St&&(a.r=xn(a.r),a.g=xn(a.g),a.b=xn(a.b)),this.spaces[e].primaries!==this.spaces[t].primaries&&(a.applyMatrix3(this.spaces[e].toXYZ),a.applyMatrix3(this.spaces[t].fromXYZ)),this.spaces[t].transfer===St&&(a.r=Ga(a.r),a.g=Ga(a.g),a.b=Ga(a.b))),a},fromWorkingColorSpace:function(a,e){return this.convert(a,this.workingColorSpace,e)},toWorkingColorSpace:function(a,e){return this.convert(a,e,this.workingColorSpace)},getPrimaries:function(a){return this.spaces[a].primaries},getTransfer:function(a){return a===za?Fo:this.spaces[a].transfer},getLuminanceCoefficients:function(a,e=this.workingColorSpace){return a.fromArray(this.spaces[e].luminanceCoefficients)},define:function(a){Object.assign(this.spaces,a)},_getMatrix:function(a,e,t){return a.copy(this.spaces[e].toXYZ).multiply(this.spaces[t].fromXYZ)},_getDrawingBufferColorSpace:function(a){return this.spaces[a].outputColorSpaceConfig.drawingBufferColorSpace},_getUnpackColorSpace:function(a=this.workingColorSpace){return this.spaces[a].workingColorSpaceConfig.unpackColorSpace}};function xn(a){return a<.04045?.0773993808*a:Math.pow(.9478672986*a+.0521327014,2.4)}function Ga(a){return a<.0031308?12.92*a:1.055*Math.pow(a,.41666)-.055}var ru=[.64,.33,.3,.6,.15,.06],su=[.2126,.7152,.0722],ou=[.3127,.329],lu=new Qe().set(.4123908,.3575843,.1804808,.212639,.7151687,.0721923,.0193308,.1191948,.9505322),cu=new Qe().set(3.2409699,-1.5373832,-.4986108,-.9692436,1.8759675,.0415551,.0556301,-.203977,1.0569715),ya;mt.define({[ar]:{primaries:ru,whitePoint:ou,transfer:Fo,toXYZ:lu,fromXYZ:cu,luminanceCoefficients:su,workingColorSpaceConfig:{unpackColorSpace:Ft},outputColorSpaceConfig:{drawingBufferColorSpace:Ft}},[Ft]:{primaries:ru,whitePoint:ou,transfer:St,toXYZ:lu,fromXYZ:cu,luminanceCoefficients:su,outputColorSpaceConfig:{drawingBufferColorSpace:Ft}}});var wc=class{static getDataURL(e){if(/^data:/i.test(e.src)||typeof HTMLCanvasElement>"u")return e.src;let t;if(e instanceof HTMLCanvasElement)t=e;else{ya===void 0&&(ya=Vr("canvas")),ya.width=e.width,ya.height=e.height;let i=ya.getContext("2d");e instanceof ImageData?i.putImageData(e,0,0):i.drawImage(e,0,0,e.width,e.height),t=ya}return t.width>2048||t.height>2048?(console.warn("THREE.ImageUtils.getDataURL: Image converted to jpg for performance reasons",e),t.toDataURL("image/jpeg",.6)):t.toDataURL("image/png")}static sRGBToLinear(e){if(typeof HTMLImageElement<"u"&&e instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&e instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&e instanceof ImageBitmap){let t=Vr("canvas");t.width=e.width,t.height=e.height;let i=t.getContext("2d");i.drawImage(e,0,0,e.width,e.height);let n=i.getImageData(0,0,e.width,e.height),r=n.data;for(let s=0;s<r.length;s++)r[s]=255*xn(r[s]/255);return i.putImageData(n,0,0),t}if(e.data){let t=e.data.slice(0);for(let i=0;i<t.length;i++)t instanceof Uint8Array||t instanceof Uint8ClampedArray?t[i]=Math.floor(255*xn(t[i]/255)):t[i]=xn(t[i]);return{data:t,width:e.width,height:e.height}}return console.warn("THREE.ImageUtils.sRGBToLinear(): Unsupported image type. No color space conversion applied."),e}},df=0,oo=class{constructor(e=null){this.isSource=!0,Object.defineProperty(this,"id",{value:df++}),this.uuid=Zi(),this.data=e,this.dataReady=!0,this.version=0}set needsUpdate(e){e===!0&&this.version++}toJSON(e){let t=e===void 0||typeof e=="string";if(!t&&e.images[this.uuid]!==void 0)return e.images[this.uuid];let i={uuid:this.uuid,url:""},n=this.data;if(n!==null){let r;if(Array.isArray(n)){r=[];for(let s=0,o=n.length;s<o;s++)n[s].isDataTexture?r.push(ul(n[s].image)):r.push(ul(n[s]))}else r=ul(n);i.url=r}return t||(e.images[this.uuid]=i),i}};function ul(a){return typeof HTMLImageElement<"u"&&a instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&a instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&a instanceof ImageBitmap?wc.getDataURL(a):a.data?{data:Array.from(a.data),width:a.width,height:a.height,type:a.data.constructor.name}:(console.warn("THREE.Texture: Unable to serialize Texture."),{})}var pf=0,pi=class a extends zn{constructor(e=a.DEFAULT_IMAGE,t=a.DEFAULT_MAPPING,i=1001,n=1001,r=1006,s=1008,o=1023,l=1009,c=a.DEFAULT_ANISOTROPY,h=""){super(),this.isTexture=!0,Object.defineProperty(this,"id",{value:pf++}),this.uuid=Zi(),this.name="",this.source=new oo(e),this.mipmaps=[],this.mapping=t,this.channel=0,this.wrapS=i,this.wrapT=n,this.magFilter=r,this.minFilter=s,this.anisotropy=c,this.format=o,this.internalFormat=null,this.type=l,this.offset=new fe(0,0),this.repeat=new fe(1,1),this.center=new fe(0,0),this.rotation=0,this.matrixAutoUpdate=!0,this.matrix=new Qe,this.generateMipmaps=!0,this.premultiplyAlpha=!1,this.flipY=!0,this.unpackAlignment=4,this.colorSpace=h,this.userData={},this.version=0,this.onUpdate=null,this.isRenderTargetTexture=!1,this.pmremVersion=0}get image(){return this.source.data}set image(e=null){this.source.data=e}updateMatrix(){this.matrix.setUvTransform(this.offset.x,this.offset.y,this.repeat.x,this.repeat.y,this.rotation,this.center.x,this.center.y)}clone(){return new this.constructor().copy(this)}copy(e){return this.name=e.name,this.source=e.source,this.mipmaps=e.mipmaps.slice(0),this.mapping=e.mapping,this.channel=e.channel,this.wrapS=e.wrapS,this.wrapT=e.wrapT,this.magFilter=e.magFilter,this.minFilter=e.minFilter,this.anisotropy=e.anisotropy,this.format=e.format,this.internalFormat=e.internalFormat,this.type=e.type,this.offset.copy(e.offset),this.repeat.copy(e.repeat),this.center.copy(e.center),this.rotation=e.rotation,this.matrixAutoUpdate=e.matrixAutoUpdate,this.matrix.copy(e.matrix),this.generateMipmaps=e.generateMipmaps,this.premultiplyAlpha=e.premultiplyAlpha,this.flipY=e.flipY,this.unpackAlignment=e.unpackAlignment,this.colorSpace=e.colorSpace,this.userData=JSON.parse(JSON.stringify(e.userData)),this.needsUpdate=!0,this}toJSON(e){let t=e===void 0||typeof e=="string";if(!t&&e.textures[this.uuid]!==void 0)return e.textures[this.uuid];let i={metadata:{version:4.6,type:"Texture",generator:"Texture.toJSON"},uuid:this.uuid,name:this.name,image:this.source.toJSON(e).uuid,mapping:this.mapping,channel:this.channel,repeat:[this.repeat.x,this.repeat.y],offset:[this.offset.x,this.offset.y],center:[this.center.x,this.center.y],rotation:this.rotation,wrap:[this.wrapS,this.wrapT],format:this.format,internalFormat:this.internalFormat,type:this.type,colorSpace:this.colorSpace,minFilter:this.minFilter,magFilter:this.magFilter,anisotropy:this.anisotropy,flipY:this.flipY,generateMipmaps:this.generateMipmaps,premultiplyAlpha:this.premultiplyAlpha,unpackAlignment:this.unpackAlignment};return Object.keys(this.userData).length>0&&(i.userData=this.userData),t||(e.textures[this.uuid]=i),i}dispose(){this.dispatchEvent({type:"dispose"})}transformUv(e){if(this.mapping!==vd)return e;if(e.applyMatrix3(this.matrix),e.x<0||e.x>1)switch(this.wrapS){case yn:e.x=e.x-Math.floor(e.x);break;case Or:e.x=e.x<0?0:1;break;case Kl:Math.abs(Math.floor(e.x)%2)===1?e.x=Math.ceil(e.x)-e.x:e.x=e.x-Math.floor(e.x)}if(e.y<0||e.y>1)switch(this.wrapT){case yn:e.y=e.y-Math.floor(e.y);break;case Or:e.y=e.y<0?0:1;break;case Kl:Math.abs(Math.floor(e.y)%2)===1?e.y=Math.ceil(e.y)-e.y:e.y=e.y-Math.floor(e.y)}return this.flipY&&(e.y=1-e.y),e}set needsUpdate(e){e===!0&&(this.version++,this.source.needsUpdate=!0)}set needsPMREMUpdate(e){e===!0&&this.pmremVersion++}};pi.DEFAULT_IMAGE=null,pi.DEFAULT_MAPPING=vd,pi.DEFAULT_ANISOTROPY=1;var bt=class a{constructor(e=0,t=0,i=0,n=1){a.prototype.isVector4=!0,this.x=e,this.y=t,this.z=i,this.w=n}get width(){return this.z}set width(e){this.z=e}get height(){return this.w}set height(e){this.w=e}set(e,t,i,n){return this.x=e,this.y=t,this.z=i,this.w=n,this}setScalar(e){return this.x=e,this.y=e,this.z=e,this.w=e,this}setX(e){return this.x=e,this}setY(e){return this.y=e,this}setZ(e){return this.z=e,this}setW(e){return this.w=e,this}setComponent(e,t){switch(e){case 0:this.x=t;break;case 1:this.y=t;break;case 2:this.z=t;break;case 3:this.w=t;break;default:throw new Error("index is out of range: "+e)}return this}getComponent(e){switch(e){case 0:return this.x;case 1:return this.y;case 2:return this.z;case 3:return this.w;default:throw new Error("index is out of range: "+e)}}clone(){return new this.constructor(this.x,this.y,this.z,this.w)}copy(e){return this.x=e.x,this.y=e.y,this.z=e.z,this.w=e.w!==void 0?e.w:1,this}add(e){return this.x+=e.x,this.y+=e.y,this.z+=e.z,this.w+=e.w,this}addScalar(e){return this.x+=e,this.y+=e,this.z+=e,this.w+=e,this}addVectors(e,t){return this.x=e.x+t.x,this.y=e.y+t.y,this.z=e.z+t.z,this.w=e.w+t.w,this}addScaledVector(e,t){return this.x+=e.x*t,this.y+=e.y*t,this.z+=e.z*t,this.w+=e.w*t,this}sub(e){return this.x-=e.x,this.y-=e.y,this.z-=e.z,this.w-=e.w,this}subScalar(e){return this.x-=e,this.y-=e,this.z-=e,this.w-=e,this}subVectors(e,t){return this.x=e.x-t.x,this.y=e.y-t.y,this.z=e.z-t.z,this.w=e.w-t.w,this}multiply(e){return this.x*=e.x,this.y*=e.y,this.z*=e.z,this.w*=e.w,this}multiplyScalar(e){return this.x*=e,this.y*=e,this.z*=e,this.w*=e,this}applyMatrix4(e){let t=this.x,i=this.y,n=this.z,r=this.w,s=e.elements;return this.x=s[0]*t+s[4]*i+s[8]*n+s[12]*r,this.y=s[1]*t+s[5]*i+s[9]*n+s[13]*r,this.z=s[2]*t+s[6]*i+s[10]*n+s[14]*r,this.w=s[3]*t+s[7]*i+s[11]*n+s[15]*r,this}divide(e){return this.x/=e.x,this.y/=e.y,this.z/=e.z,this.w/=e.w,this}divideScalar(e){return this.multiplyScalar(1/e)}setAxisAngleFromQuaternion(e){this.w=2*Math.acos(e.w);let t=Math.sqrt(1-e.w*e.w);return t<1e-4?(this.x=1,this.y=0,this.z=0):(this.x=e.x/t,this.y=e.y/t,this.z=e.z/t),this}setAxisAngleFromRotationMatrix(e){let t,i,n,r,l=e.elements,c=l[0],h=l[4],u=l[8],d=l[1],p=l[5],m=l[9],x=l[2],f=l[6],v=l[10];if(Math.abs(h-d)<.01&&Math.abs(u-x)<.01&&Math.abs(m-f)<.01){if(Math.abs(h+d)<.1&&Math.abs(u+x)<.1&&Math.abs(m+f)<.1&&Math.abs(c+p+v-3)<.1)return this.set(1,0,0,0),this;t=Math.PI;let b=(c+1)/2,y=(p+1)/2,w=(v+1)/2,A=(h+d)/4,D=(u+x)/4,z=(m+f)/4;return b>y&&b>w?b<.01?(i=0,n=.707106781,r=.707106781):(i=Math.sqrt(b),n=A/i,r=D/i):y>w?y<.01?(i=.707106781,n=0,r=.707106781):(n=Math.sqrt(y),i=A/n,r=z/n):w<.01?(i=.707106781,n=.707106781,r=0):(r=Math.sqrt(w),i=D/r,n=z/r),this.set(i,n,r,t),this}let g=Math.sqrt((f-m)*(f-m)+(u-x)*(u-x)+(d-h)*(d-h));return Math.abs(g)<.001&&(g=1),this.x=(f-m)/g,this.y=(u-x)/g,this.z=(d-h)/g,this.w=Math.acos((c+p+v-1)/2),this}setFromMatrixPosition(e){let t=e.elements;return this.x=t[12],this.y=t[13],this.z=t[14],this.w=t[15],this}min(e){return this.x=Math.min(this.x,e.x),this.y=Math.min(this.y,e.y),this.z=Math.min(this.z,e.z),this.w=Math.min(this.w,e.w),this}max(e){return this.x=Math.max(this.x,e.x),this.y=Math.max(this.y,e.y),this.z=Math.max(this.z,e.z),this.w=Math.max(this.w,e.w),this}clamp(e,t){return this.x=Math.max(e.x,Math.min(t.x,this.x)),this.y=Math.max(e.y,Math.min(t.y,this.y)),this.z=Math.max(e.z,Math.min(t.z,this.z)),this.w=Math.max(e.w,Math.min(t.w,this.w)),this}clampScalar(e,t){return this.x=Math.max(e,Math.min(t,this.x)),this.y=Math.max(e,Math.min(t,this.y)),this.z=Math.max(e,Math.min(t,this.z)),this.w=Math.max(e,Math.min(t,this.w)),this}clampLength(e,t){let i=this.length();return this.divideScalar(i||1).multiplyScalar(Math.max(e,Math.min(t,i)))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this.z=Math.floor(this.z),this.w=Math.floor(this.w),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this.z=Math.ceil(this.z),this.w=Math.ceil(this.w),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this.z=Math.round(this.z),this.w=Math.round(this.w),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this.z=Math.trunc(this.z),this.w=Math.trunc(this.w),this}negate(){return this.x=-this.x,this.y=-this.y,this.z=-this.z,this.w=-this.w,this}dot(e){return this.x*e.x+this.y*e.y+this.z*e.z+this.w*e.w}lengthSq(){return this.x*this.x+this.y*this.y+this.z*this.z+this.w*this.w}length(){return Math.sqrt(this.x*this.x+this.y*this.y+this.z*this.z+this.w*this.w)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)+Math.abs(this.z)+Math.abs(this.w)}normalize(){return this.divideScalar(this.length()||1)}setLength(e){return this.normalize().multiplyScalar(e)}lerp(e,t){return this.x+=(e.x-this.x)*t,this.y+=(e.y-this.y)*t,this.z+=(e.z-this.z)*t,this.w+=(e.w-this.w)*t,this}lerpVectors(e,t,i){return this.x=e.x+(t.x-e.x)*i,this.y=e.y+(t.y-e.y)*i,this.z=e.z+(t.z-e.z)*i,this.w=e.w+(t.w-e.w)*i,this}equals(e){return e.x===this.x&&e.y===this.y&&e.z===this.z&&e.w===this.w}fromArray(e,t=0){return this.x=e[t],this.y=e[t+1],this.z=e[t+2],this.w=e[t+3],this}toArray(e=[],t=0){return e[t]=this.x,e[t+1]=this.y,e[t+2]=this.z,e[t+3]=this.w,e}fromBufferAttribute(e,t){return this.x=e.getX(t),this.y=e.getY(t),this.z=e.getZ(t),this.w=e.getW(t),this}random(){return this.x=Math.random(),this.y=Math.random(),this.z=Math.random(),this.w=Math.random(),this}*[Symbol.iterator](){yield this.x,yield this.y,yield this.z,yield this.w}},Ec=class extends zn{constructor(e=1,t=1,i={}){super(),this.isRenderTarget=!0,this.width=e,this.height=t,this.depth=1,this.scissor=new bt(0,0,e,t),this.scissorTest=!1,this.viewport=new bt(0,0,e,t);let n={width:e,height:t,depth:1};i=Object.assign({generateMipmaps:!1,internalFormat:null,minFilter:Oi,depthBuffer:!0,stencilBuffer:!1,resolveDepthBuffer:!0,resolveStencilBuffer:!0,depthTexture:null,samples:0,count:1},i);let r=new pi(n,i.mapping,i.wrapS,i.wrapT,i.magFilter,i.minFilter,i.format,i.type,i.anisotropy,i.colorSpace);r.flipY=!1,r.generateMipmaps=i.generateMipmaps,r.internalFormat=i.internalFormat,this.textures=[];let s=i.count;for(let o=0;o<s;o++)this.textures[o]=r.clone(),this.textures[o].isRenderTargetTexture=!0;this.depthBuffer=i.depthBuffer,this.stencilBuffer=i.stencilBuffer,this.resolveDepthBuffer=i.resolveDepthBuffer,this.resolveStencilBuffer=i.resolveStencilBuffer,this.depthTexture=i.depthTexture,this.samples=i.samples}get texture(){return this.textures[0]}set texture(e){this.textures[0]=e}setSize(e,t,i=1){if(this.width!==e||this.height!==t||this.depth!==i){this.width=e,this.height=t,this.depth=i;for(let n=0,r=this.textures.length;n<r;n++)this.textures[n].image.width=e,this.textures[n].image.height=t,this.textures[n].image.depth=i;this.dispose()}this.viewport.set(0,0,e,t),this.scissor.set(0,0,e,t)}clone(){return new this.constructor().copy(this)}copy(e){this.width=e.width,this.height=e.height,this.depth=e.depth,this.scissor.copy(e.scissor),this.scissorTest=e.scissorTest,this.viewport.copy(e.viewport),this.textures.length=0;for(let i=0,n=e.textures.length;i<n;i++)this.textures[i]=e.textures[i].clone(),this.textures[i].isRenderTargetTexture=!0;let t=Object.assign({},e.texture.image);return this.texture.source=new oo(t),this.depthBuffer=e.depthBuffer,this.stencilBuffer=e.stencilBuffer,this.resolveDepthBuffer=e.resolveDepthBuffer,this.resolveStencilBuffer=e.resolveStencilBuffer,e.depthTexture!==null&&(this.depthTexture=e.depthTexture.clone()),this.samples=e.samples,this}dispose(){this.dispatchEvent({type:"dispose"})}},Vi=class extends Ec{constructor(e=1,t=1,i={}){super(e,t,i),this.isWebGLRenderTarget=!0}},lo=class extends pi{constructor(e=null,t=1,i=1,n=1){super(null),this.isDataArrayTexture=!0,this.image={data:e,width:t,height:i,depth:n},this.magFilter=Bi,this.minFilter=Bi,this.wrapR=Or,this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1,this.layerUpdates=new Set}addLayerUpdate(e){this.layerUpdates.add(e)}clearLayerUpdates(){this.layerUpdates.clear()}};var Ac=class extends pi{constructor(e=null,t=1,i=1,n=1){super(null),this.isData3DTexture=!0,this.image={data:e,width:t,height:i,depth:n},this.magFilter=Bi,this.minFilter=Bi,this.wrapR=Or,this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1}};var yi=class{constructor(e=0,t=0,i=0,n=1){this.isQuaternion=!0,this._x=e,this._y=t,this._z=i,this._w=n}static slerpFlat(e,t,i,n,r,s,o){let l=i[n+0],c=i[n+1],h=i[n+2],u=i[n+3],d=r[s+0],p=r[s+1],m=r[s+2],x=r[s+3];if(o===0)return e[t+0]=l,e[t+1]=c,e[t+2]=h,void(e[t+3]=u);if(o===1)return e[t+0]=d,e[t+1]=p,e[t+2]=m,void(e[t+3]=x);if(u!==x||l!==d||c!==p||h!==m){let f=1-o,v=l*d+c*p+h*m+u*x,g=v>=0?1:-1,b=1-v*v;if(b>Number.EPSILON){let w=Math.sqrt(b),A=Math.atan2(w,v*g);f=Math.sin(f*A)/w,o=Math.sin(o*A)/w}let y=o*g;if(l=l*f+d*y,c=c*f+p*y,h=h*f+m*y,u=u*f+x*y,f===1-o){let w=1/Math.sqrt(l*l+c*c+h*h+u*u);l*=w,c*=w,h*=w,u*=w}}e[t]=l,e[t+1]=c,e[t+2]=h,e[t+3]=u}static multiplyQuaternionsFlat(e,t,i,n,r,s){let o=i[n],l=i[n+1],c=i[n+2],h=i[n+3],u=r[s],d=r[s+1],p=r[s+2],m=r[s+3];return e[t]=o*m+h*u+l*p-c*d,e[t+1]=l*m+h*d+c*u-o*p,e[t+2]=c*m+h*p+o*d-l*u,e[t+3]=h*m-o*u-l*d-c*p,e}get x(){return this._x}set x(e){this._x=e,this._onChangeCallback()}get y(){return this._y}set y(e){this._y=e,this._onChangeCallback()}get z(){return this._z}set z(e){this._z=e,this._onChangeCallback()}get w(){return this._w}set w(e){this._w=e,this._onChangeCallback()}set(e,t,i,n){return this._x=e,this._y=t,this._z=i,this._w=n,this._onChangeCallback(),this}clone(){return new this.constructor(this._x,this._y,this._z,this._w)}copy(e){return this._x=e.x,this._y=e.y,this._z=e.z,this._w=e.w,this._onChangeCallback(),this}setFromEuler(e,t=!0){let i=e._x,n=e._y,r=e._z,s=e._order,o=Math.cos,l=Math.sin,c=o(i/2),h=o(n/2),u=o(r/2),d=l(i/2),p=l(n/2),m=l(r/2);switch(s){case"XYZ":this._x=d*h*u+c*p*m,this._y=c*p*u-d*h*m,this._z=c*h*m+d*p*u,this._w=c*h*u-d*p*m;break;case"YXZ":this._x=d*h*u+c*p*m,this._y=c*p*u-d*h*m,this._z=c*h*m-d*p*u,this._w=c*h*u+d*p*m;break;case"ZXY":this._x=d*h*u-c*p*m,this._y=c*p*u+d*h*m,this._z=c*h*m+d*p*u,this._w=c*h*u-d*p*m;break;case"ZYX":this._x=d*h*u-c*p*m,this._y=c*p*u+d*h*m,this._z=c*h*m-d*p*u,this._w=c*h*u+d*p*m;break;case"YZX":this._x=d*h*u+c*p*m,this._y=c*p*u+d*h*m,this._z=c*h*m-d*p*u,this._w=c*h*u-d*p*m;break;case"XZY":this._x=d*h*u-c*p*m,this._y=c*p*u-d*h*m,this._z=c*h*m+d*p*u,this._w=c*h*u+d*p*m;break;default:console.warn("THREE.Quaternion: .setFromEuler() encountered an unknown order: "+s)}return t===!0&&this._onChangeCallback(),this}setFromAxisAngle(e,t){let i=t/2,n=Math.sin(i);return this._x=e.x*n,this._y=e.y*n,this._z=e.z*n,this._w=Math.cos(i),this._onChangeCallback(),this}setFromRotationMatrix(e){let t=e.elements,i=t[0],n=t[4],r=t[8],s=t[1],o=t[5],l=t[9],c=t[2],h=t[6],u=t[10],d=i+o+u;if(d>0){let p=.5/Math.sqrt(d+1);this._w=.25/p,this._x=(h-l)*p,this._y=(r-c)*p,this._z=(s-n)*p}else if(i>o&&i>u){let p=2*Math.sqrt(1+i-o-u);this._w=(h-l)/p,this._x=.25*p,this._y=(n+s)/p,this._z=(r+c)/p}else if(o>u){let p=2*Math.sqrt(1+o-i-u);this._w=(r-c)/p,this._x=(n+s)/p,this._y=.25*p,this._z=(l+h)/p}else{let p=2*Math.sqrt(1+u-i-o);this._w=(s-n)/p,this._x=(r+c)/p,this._y=(l+h)/p,this._z=.25*p}return this._onChangeCallback(),this}setFromUnitVectors(e,t){let i=e.dot(t)+1;return i<Number.EPSILON?(i=0,Math.abs(e.x)>Math.abs(e.z)?(this._x=-e.y,this._y=e.x,this._z=0,this._w=i):(this._x=0,this._y=-e.z,this._z=e.y,this._w=i)):(this._x=e.y*t.z-e.z*t.y,this._y=e.z*t.x-e.x*t.z,this._z=e.x*t.y-e.y*t.x,this._w=i),this.normalize()}angleTo(e){return 2*Math.acos(Math.abs(Yt(this.dot(e),-1,1)))}rotateTowards(e,t){let i=this.angleTo(e);if(i===0)return this;let n=Math.min(1,t/i);return this.slerp(e,n),this}identity(){return this.set(0,0,0,1)}invert(){return this.conjugate()}conjugate(){return this._x*=-1,this._y*=-1,this._z*=-1,this._onChangeCallback(),this}dot(e){return this._x*e._x+this._y*e._y+this._z*e._z+this._w*e._w}lengthSq(){return this._x*this._x+this._y*this._y+this._z*this._z+this._w*this._w}length(){return Math.sqrt(this._x*this._x+this._y*this._y+this._z*this._z+this._w*this._w)}normalize(){let e=this.length();return e===0?(this._x=0,this._y=0,this._z=0,this._w=1):(e=1/e,this._x=this._x*e,this._y=this._y*e,this._z=this._z*e,this._w=this._w*e),this._onChangeCallback(),this}multiply(e){return this.multiplyQuaternions(this,e)}premultiply(e){return this.multiplyQuaternions(e,this)}multiplyQuaternions(e,t){let i=e._x,n=e._y,r=e._z,s=e._w,o=t._x,l=t._y,c=t._z,h=t._w;return this._x=i*h+s*o+n*c-r*l,this._y=n*h+s*l+r*o-i*c,this._z=r*h+s*c+i*l-n*o,this._w=s*h-i*o-n*l-r*c,this._onChangeCallback(),this}slerp(e,t){if(t===0)return this;if(t===1)return this.copy(e);let i=this._x,n=this._y,r=this._z,s=this._w,o=s*e._w+i*e._x+n*e._y+r*e._z;if(o<0?(this._w=-e._w,this._x=-e._x,this._y=-e._y,this._z=-e._z,o=-o):this.copy(e),o>=1)return this._w=s,this._x=i,this._y=n,this._z=r,this;let l=1-o*o;if(l<=Number.EPSILON){let p=1-t;return this._w=p*s+t*this._w,this._x=p*i+t*this._x,this._y=p*n+t*this._y,this._z=p*r+t*this._z,this.normalize(),this}let c=Math.sqrt(l),h=Math.atan2(c,o),u=Math.sin((1-t)*h)/c,d=Math.sin(t*h)/c;return this._w=s*u+this._w*d,this._x=i*u+this._x*d,this._y=n*u+this._y*d,this._z=r*u+this._z*d,this._onChangeCallback(),this}slerpQuaternions(e,t,i){return this.copy(e).slerp(t,i)}random(){let e=2*Math.PI*Math.random(),t=2*Math.PI*Math.random(),i=Math.random(),n=Math.sqrt(1-i),r=Math.sqrt(i);return this.set(n*Math.sin(e),n*Math.cos(e),r*Math.sin(t),r*Math.cos(t))}equals(e){return e._x===this._x&&e._y===this._y&&e._z===this._z&&e._w===this._w}fromArray(e,t=0){return this._x=e[t],this._y=e[t+1],this._z=e[t+2],this._w=e[t+3],this._onChangeCallback(),this}toArray(e=[],t=0){return e[t]=this._x,e[t+1]=this._y,e[t+2]=this._z,e[t+3]=this._w,e}fromBufferAttribute(e,t){return this._x=e.getX(t),this._y=e.getY(t),this._z=e.getZ(t),this._w=e.getW(t),this._onChangeCallback(),this}toJSON(){return this.toArray()}_onChange(e){return this._onChangeCallback=e,this}_onChangeCallback(){}*[Symbol.iterator](){yield this._x,yield this._y,yield this._z,yield this._w}},R=class a{constructor(e=0,t=0,i=0){a.prototype.isVector3=!0,this.x=e,this.y=t,this.z=i}set(e,t,i){return i===void 0&&(i=this.z),this.x=e,this.y=t,this.z=i,this}setScalar(e){return this.x=e,this.y=e,this.z=e,this}setX(e){return this.x=e,this}setY(e){return this.y=e,this}setZ(e){return this.z=e,this}setComponent(e,t){switch(e){case 0:this.x=t;break;case 1:this.y=t;break;case 2:this.z=t;break;default:throw new Error("index is out of range: "+e)}return this}getComponent(e){switch(e){case 0:return this.x;case 1:return this.y;case 2:return this.z;default:throw new Error("index is out of range: "+e)}}clone(){return new this.constructor(this.x,this.y,this.z)}copy(e){return this.x=e.x,this.y=e.y,this.z=e.z,this}add(e){return this.x+=e.x,this.y+=e.y,this.z+=e.z,this}addScalar(e){return this.x+=e,this.y+=e,this.z+=e,this}addVectors(e,t){return this.x=e.x+t.x,this.y=e.y+t.y,this.z=e.z+t.z,this}addScaledVector(e,t){return this.x+=e.x*t,this.y+=e.y*t,this.z+=e.z*t,this}sub(e){return this.x-=e.x,this.y-=e.y,this.z-=e.z,this}subScalar(e){return this.x-=e,this.y-=e,this.z-=e,this}subVectors(e,t){return this.x=e.x-t.x,this.y=e.y-t.y,this.z=e.z-t.z,this}multiply(e){return this.x*=e.x,this.y*=e.y,this.z*=e.z,this}multiplyScalar(e){return this.x*=e,this.y*=e,this.z*=e,this}multiplyVectors(e,t){return this.x=e.x*t.x,this.y=e.y*t.y,this.z=e.z*t.z,this}applyEuler(e){return this.applyQuaternion(hu.setFromEuler(e))}applyAxisAngle(e,t){return this.applyQuaternion(hu.setFromAxisAngle(e,t))}applyMatrix3(e){let t=this.x,i=this.y,n=this.z,r=e.elements;return this.x=r[0]*t+r[3]*i+r[6]*n,this.y=r[1]*t+r[4]*i+r[7]*n,this.z=r[2]*t+r[5]*i+r[8]*n,this}applyNormalMatrix(e){return this.applyMatrix3(e).normalize()}applyMatrix4(e){let t=this.x,i=this.y,n=this.z,r=e.elements,s=1/(r[3]*t+r[7]*i+r[11]*n+r[15]);return this.x=(r[0]*t+r[4]*i+r[8]*n+r[12])*s,this.y=(r[1]*t+r[5]*i+r[9]*n+r[13])*s,this.z=(r[2]*t+r[6]*i+r[10]*n+r[14])*s,this}applyQuaternion(e){let t=this.x,i=this.y,n=this.z,r=e.x,s=e.y,o=e.z,l=e.w,c=2*(s*n-o*i),h=2*(o*t-r*n),u=2*(r*i-s*t);return this.x=t+l*c+s*u-o*h,this.y=i+l*h+o*c-r*u,this.z=n+l*u+r*h-s*c,this}project(e){return this.applyMatrix4(e.matrixWorldInverse).applyMatrix4(e.projectionMatrix)}unproject(e){return this.applyMatrix4(e.projectionMatrixInverse).applyMatrix4(e.matrixWorld)}transformDirection(e){let t=this.x,i=this.y,n=this.z,r=e.elements;return this.x=r[0]*t+r[4]*i+r[8]*n,this.y=r[1]*t+r[5]*i+r[9]*n,this.z=r[2]*t+r[6]*i+r[10]*n,this.normalize()}divide(e){return this.x/=e.x,this.y/=e.y,this.z/=e.z,this}divideScalar(e){return this.multiplyScalar(1/e)}min(e){return this.x=Math.min(this.x,e.x),this.y=Math.min(this.y,e.y),this.z=Math.min(this.z,e.z),this}max(e){return this.x=Math.max(this.x,e.x),this.y=Math.max(this.y,e.y),this.z=Math.max(this.z,e.z),this}clamp(e,t){return this.x=Math.max(e.x,Math.min(t.x,this.x)),this.y=Math.max(e.y,Math.min(t.y,this.y)),this.z=Math.max(e.z,Math.min(t.z,this.z)),this}clampScalar(e,t){return this.x=Math.max(e,Math.min(t,this.x)),this.y=Math.max(e,Math.min(t,this.y)),this.z=Math.max(e,Math.min(t,this.z)),this}clampLength(e,t){let i=this.length();return this.divideScalar(i||1).multiplyScalar(Math.max(e,Math.min(t,i)))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this.z=Math.floor(this.z),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this.z=Math.ceil(this.z),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this.z=Math.round(this.z),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this.z=Math.trunc(this.z),this}negate(){return this.x=-this.x,this.y=-this.y,this.z=-this.z,this}dot(e){return this.x*e.x+this.y*e.y+this.z*e.z}lengthSq(){return this.x*this.x+this.y*this.y+this.z*this.z}length(){return Math.sqrt(this.x*this.x+this.y*this.y+this.z*this.z)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)+Math.abs(this.z)}normalize(){return this.divideScalar(this.length()||1)}setLength(e){return this.normalize().multiplyScalar(e)}lerp(e,t){return this.x+=(e.x-this.x)*t,this.y+=(e.y-this.y)*t,this.z+=(e.z-this.z)*t,this}lerpVectors(e,t,i){return this.x=e.x+(t.x-e.x)*i,this.y=e.y+(t.y-e.y)*i,this.z=e.z+(t.z-e.z)*i,this}cross(e){return this.crossVectors(this,e)}crossVectors(e,t){let i=e.x,n=e.y,r=e.z,s=t.x,o=t.y,l=t.z;return this.x=n*l-r*o,this.y=r*s-i*l,this.z=i*o-n*s,this}projectOnVector(e){let t=e.lengthSq();if(t===0)return this.set(0,0,0);let i=e.dot(this)/t;return this.copy(e).multiplyScalar(i)}projectOnPlane(e){return dl.copy(this).projectOnVector(e),this.sub(dl)}reflect(e){return this.sub(dl.copy(e).multiplyScalar(2*this.dot(e)))}angleTo(e){let t=Math.sqrt(this.lengthSq()*e.lengthSq());if(t===0)return Math.PI/2;let i=this.dot(e)/t;return Math.acos(Yt(i,-1,1))}distanceTo(e){return Math.sqrt(this.distanceToSquared(e))}distanceToSquared(e){let t=this.x-e.x,i=this.y-e.y,n=this.z-e.z;return t*t+i*i+n*n}manhattanDistanceTo(e){return Math.abs(this.x-e.x)+Math.abs(this.y-e.y)+Math.abs(this.z-e.z)}setFromSpherical(e){return this.setFromSphericalCoords(e.radius,e.phi,e.theta)}setFromSphericalCoords(e,t,i){let n=Math.sin(t)*e;return this.x=n*Math.sin(i),this.y=Math.cos(t)*e,this.z=n*Math.cos(i),this}setFromCylindrical(e){return this.setFromCylindricalCoords(e.radius,e.theta,e.y)}setFromCylindricalCoords(e,t,i){return this.x=e*Math.sin(t),this.y=i,this.z=e*Math.cos(t),this}setFromMatrixPosition(e){let t=e.elements;return this.x=t[12],this.y=t[13],this.z=t[14],this}setFromMatrixScale(e){let t=this.setFromMatrixColumn(e,0).length(),i=this.setFromMatrixColumn(e,1).length(),n=this.setFromMatrixColumn(e,2).length();return this.x=t,this.y=i,this.z=n,this}setFromMatrixColumn(e,t){return this.fromArray(e.elements,4*t)}setFromMatrix3Column(e,t){return this.fromArray(e.elements,3*t)}setFromEuler(e){return this.x=e._x,this.y=e._y,this.z=e._z,this}setFromColor(e){return this.x=e.r,this.y=e.g,this.z=e.b,this}equals(e){return e.x===this.x&&e.y===this.y&&e.z===this.z}fromArray(e,t=0){return this.x=e[t],this.y=e[t+1],this.z=e[t+2],this}toArray(e=[],t=0){return e[t]=this.x,e[t+1]=this.y,e[t+2]=this.z,e}fromBufferAttribute(e,t){return this.x=e.getX(t),this.y=e.getY(t),this.z=e.getZ(t),this}random(){return this.x=Math.random(),this.y=Math.random(),this.z=Math.random(),this}randomDirection(){let e=Math.random()*Math.PI*2,t=2*Math.random()-1,i=Math.sqrt(1-t*t);return this.x=i*Math.cos(e),this.y=t,this.z=i*Math.sin(e),this}*[Symbol.iterator](){yield this.x,yield this.y,yield this.z}},dl=new R,hu=new yi,Hi=class{constructor(e=new R(1/0,1/0,1/0),t=new R(-1/0,-1/0,-1/0)){this.isBox3=!0,this.min=e,this.max=t}set(e,t){return this.min.copy(e),this.max.copy(t),this}setFromArray(e){this.makeEmpty();for(let t=0,i=e.length;t<i;t+=3)this.expandByPoint(Ui.fromArray(e,t));return this}setFromBufferAttribute(e){this.makeEmpty();for(let t=0,i=e.count;t<i;t++)this.expandByPoint(Ui.fromBufferAttribute(e,t));return this}setFromPoints(e){this.makeEmpty();for(let t=0,i=e.length;t<i;t++)this.expandByPoint(e[t]);return this}setFromCenterAndSize(e,t){let i=Ui.copy(t).multiplyScalar(.5);return this.min.copy(e).sub(i),this.max.copy(e).add(i),this}setFromObject(e,t=!1){return this.makeEmpty(),this.expandByObject(e,t)}clone(){return new this.constructor().copy(this)}copy(e){return this.min.copy(e.min),this.max.copy(e.max),this}makeEmpty(){return this.min.x=this.min.y=this.min.z=1/0,this.max.x=this.max.y=this.max.z=-1/0,this}isEmpty(){return this.max.x<this.min.x||this.max.y<this.min.y||this.max.z<this.min.z}getCenter(e){return this.isEmpty()?e.set(0,0,0):e.addVectors(this.min,this.max).multiplyScalar(.5)}getSize(e){return this.isEmpty()?e.set(0,0,0):e.subVectors(this.max,this.min)}expandByPoint(e){return this.min.min(e),this.max.max(e),this}expandByVector(e){return this.min.sub(e),this.max.add(e),this}expandByScalar(e){return this.min.addScalar(-e),this.max.addScalar(e),this}expandByObject(e,t=!1){e.updateWorldMatrix(!1,!1);let i=e.geometry;if(i!==void 0){let r=i.getAttribute("position");if(t===!0&&r!==void 0&&e.isInstancedMesh!==!0)for(let s=0,o=r.count;s<o;s++)e.isMesh===!0?e.getVertexPosition(s,Ui):Ui.fromBufferAttribute(r,s),Ui.applyMatrix4(e.matrixWorld),this.expandByPoint(Ui);else e.boundingBox!==void 0?(e.boundingBox===null&&e.computeBoundingBox(),xs.copy(e.boundingBox)):(i.boundingBox===null&&i.computeBoundingBox(),xs.copy(i.boundingBox)),xs.applyMatrix4(e.matrixWorld),this.union(xs)}let n=e.children;for(let r=0,s=n.length;r<s;r++)this.expandByObject(n[r],t);return this}containsPoint(e){return e.x>=this.min.x&&e.x<=this.max.x&&e.y>=this.min.y&&e.y<=this.max.y&&e.z>=this.min.z&&e.z<=this.max.z}containsBox(e){return this.min.x<=e.min.x&&e.max.x<=this.max.x&&this.min.y<=e.min.y&&e.max.y<=this.max.y&&this.min.z<=e.min.z&&e.max.z<=this.max.z}getParameter(e,t){return t.set((e.x-this.min.x)/(this.max.x-this.min.x),(e.y-this.min.y)/(this.max.y-this.min.y),(e.z-this.min.z)/(this.max.z-this.min.z))}intersectsBox(e){return e.max.x>=this.min.x&&e.min.x<=this.max.x&&e.max.y>=this.min.y&&e.min.y<=this.max.y&&e.max.z>=this.min.z&&e.min.z<=this.max.z}intersectsSphere(e){return this.clampPoint(e.center,Ui),Ui.distanceToSquared(e.center)<=e.radius*e.radius}intersectsPlane(e){let t,i;return e.normal.x>0?(t=e.normal.x*this.min.x,i=e.normal.x*this.max.x):(t=e.normal.x*this.max.x,i=e.normal.x*this.min.x),e.normal.y>0?(t+=e.normal.y*this.min.y,i+=e.normal.y*this.max.y):(t+=e.normal.y*this.max.y,i+=e.normal.y*this.min.y),e.normal.z>0?(t+=e.normal.z*this.min.z,i+=e.normal.z*this.max.z):(t+=e.normal.z*this.max.z,i+=e.normal.z*this.min.z),t<=-e.constant&&i>=-e.constant}intersectsTriangle(e){if(this.isEmpty())return!1;this.getCenter(_r),ys.subVectors(this.max,_r),_a.subVectors(e.a,_r),Ma.subVectors(e.b,_r),Sa.subVectors(e.c,_r),Cn.subVectors(Ma,_a),Pn.subVectors(Sa,Ma),jn.subVectors(_a,Sa);let t=[0,-Cn.z,Cn.y,0,-Pn.z,Pn.y,0,-jn.z,jn.y,Cn.z,0,-Cn.x,Pn.z,0,-Pn.x,jn.z,0,-jn.x,-Cn.y,Cn.x,0,-Pn.y,Pn.x,0,-jn.y,jn.x,0];return!!pl(t,_a,Ma,Sa,ys)&&(t=[1,0,0,0,1,0,0,0,1],!!pl(t,_a,Ma,Sa,ys)&&(_s.crossVectors(Cn,Pn),t=[_s.x,_s.y,_s.z],pl(t,_a,Ma,Sa,ys)))}clampPoint(e,t){return t.copy(e).clamp(this.min,this.max)}distanceToPoint(e){return this.clampPoint(e,Ui).distanceTo(e)}getBoundingSphere(e){return this.isEmpty()?e.makeEmpty():(this.getCenter(e.center),e.radius=.5*this.getSize(Ui).length()),e}intersect(e){return this.min.max(e.min),this.max.min(e.max),this.isEmpty()&&this.makeEmpty(),this}union(e){return this.min.min(e.min),this.max.max(e.max),this}applyMatrix4(e){return this.isEmpty()||(un[0].set(this.min.x,this.min.y,this.min.z).applyMatrix4(e),un[1].set(this.min.x,this.min.y,this.max.z).applyMatrix4(e),un[2].set(this.min.x,this.max.y,this.min.z).applyMatrix4(e),un[3].set(this.min.x,this.max.y,this.max.z).applyMatrix4(e),un[4].set(this.max.x,this.min.y,this.min.z).applyMatrix4(e),un[5].set(this.max.x,this.min.y,this.max.z).applyMatrix4(e),un[6].set(this.max.x,this.max.y,this.min.z).applyMatrix4(e),un[7].set(this.max.x,this.max.y,this.max.z).applyMatrix4(e),this.setFromPoints(un)),this}translate(e){return this.min.add(e),this.max.add(e),this}equals(e){return e.min.equals(this.min)&&e.max.equals(this.max)}},un=[new R,new R,new R,new R,new R,new R,new R,new R],Ui=new R,xs=new Hi,_a=new R,Ma=new R,Sa=new R,Cn=new R,Pn=new R,jn=new R,_r=new R,ys=new R,_s=new R,Xn=new R;function pl(a,e,t,i,n){for(let r=0,s=a.length-3;r<=s;r+=3){Xn.fromArray(a,r);let o=n.x*Math.abs(Xn.x)+n.y*Math.abs(Xn.y)+n.z*Math.abs(Xn.z),l=e.dot(Xn),c=t.dot(Xn),h=i.dot(Xn);if(Math.max(-Math.max(l,c,h),Math.min(l,c,h))>o)return!1}return!0}var ff=new Hi,Mr=new R,fl=new R,_i=class{constructor(e=new R,t=-1){this.isSphere=!0,this.center=e,this.radius=t}set(e,t){return this.center.copy(e),this.radius=t,this}setFromPoints(e,t){let i=this.center;t!==void 0?i.copy(t):ff.setFromPoints(e).getCenter(i);let n=0;for(let r=0,s=e.length;r<s;r++)n=Math.max(n,i.distanceToSquared(e[r]));return this.radius=Math.sqrt(n),this}copy(e){return this.center.copy(e.center),this.radius=e.radius,this}isEmpty(){return this.radius<0}makeEmpty(){return this.center.set(0,0,0),this.radius=-1,this}containsPoint(e){return e.distanceToSquared(this.center)<=this.radius*this.radius}distanceToPoint(e){return e.distanceTo(this.center)-this.radius}intersectsSphere(e){let t=this.radius+e.radius;return e.center.distanceToSquared(this.center)<=t*t}intersectsBox(e){return e.intersectsSphere(this)}intersectsPlane(e){return Math.abs(e.distanceToPoint(this.center))<=this.radius}clampPoint(e,t){let i=this.center.distanceToSquared(e);return t.copy(e),i>this.radius*this.radius&&(t.sub(this.center).normalize(),t.multiplyScalar(this.radius).add(this.center)),t}getBoundingBox(e){return this.isEmpty()?(e.makeEmpty(),e):(e.set(this.center,this.center),e.expandByScalar(this.radius),e)}applyMatrix4(e){return this.center.applyMatrix4(e),this.radius=this.radius*e.getMaxScaleOnAxis(),this}translate(e){return this.center.add(e),this}expandByPoint(e){if(this.isEmpty())return this.center.copy(e),this.radius=0,this;Mr.subVectors(e,this.center);let t=Mr.lengthSq();if(t>this.radius*this.radius){let i=Math.sqrt(t),n=.5*(i-this.radius);this.center.addScaledVector(Mr,n/i),this.radius+=n}return this}union(e){return e.isEmpty()?this:this.isEmpty()?(this.copy(e),this):(this.center.equals(e.center)===!0?this.radius=Math.max(this.radius,e.radius):(fl.subVectors(e.center,this.center).setLength(e.radius),this.expandByPoint(Mr.copy(e.center).add(fl)),this.expandByPoint(Mr.copy(e.center).sub(fl))),this)}equals(e){return e.center.equals(this.center)&&e.radius===this.radius}clone(){return new this.constructor().copy(this)}},dn=new R,ml=new R,Ms=new R,kn=new R,gl=new R,Ss=new R,vl=new R,Ka=class{constructor(e=new R,t=new R(0,0,-1)){this.origin=e,this.direction=t}set(e,t){return this.origin.copy(e),this.direction.copy(t),this}copy(e){return this.origin.copy(e.origin),this.direction.copy(e.direction),this}at(e,t){return t.copy(this.origin).addScaledVector(this.direction,e)}lookAt(e){return this.direction.copy(e).sub(this.origin).normalize(),this}recast(e){return this.origin.copy(this.at(e,dn)),this}closestPointToPoint(e,t){t.subVectors(e,this.origin);let i=t.dot(this.direction);return i<0?t.copy(this.origin):t.copy(this.origin).addScaledVector(this.direction,i)}distanceToPoint(e){return Math.sqrt(this.distanceSqToPoint(e))}distanceSqToPoint(e){let t=dn.subVectors(e,this.origin).dot(this.direction);return t<0?this.origin.distanceToSquared(e):(dn.copy(this.origin).addScaledVector(this.direction,t),dn.distanceToSquared(e))}distanceSqToSegment(e,t,i,n){ml.copy(e).add(t).multiplyScalar(.5),Ms.copy(t).sub(e).normalize(),kn.copy(this.origin).sub(ml);let r=.5*e.distanceTo(t),s=-this.direction.dot(Ms),o=kn.dot(this.direction),l=-kn.dot(Ms),c=kn.lengthSq(),h=Math.abs(1-s*s),u,d,p,m;if(h>0)if(u=s*l-o,d=s*o-l,m=r*h,u>=0)if(d>=-m)if(d<=m){let x=1/h;u*=x,d*=x,p=u*(u+s*d+2*o)+d*(s*u+d+2*l)+c}else d=r,u=Math.max(0,-(s*d+o)),p=-u*u+d*(d+2*l)+c;else d=-r,u=Math.max(0,-(s*d+o)),p=-u*u+d*(d+2*l)+c;else d<=-m?(u=Math.max(0,-(-s*r+o)),d=u>0?-r:Math.min(Math.max(-r,-l),r),p=-u*u+d*(d+2*l)+c):d<=m?(u=0,d=Math.min(Math.max(-r,-l),r),p=d*(d+2*l)+c):(u=Math.max(0,-(s*r+o)),d=u>0?r:Math.min(Math.max(-r,-l),r),p=-u*u+d*(d+2*l)+c);else d=s>0?-r:r,u=Math.max(0,-(s*d+o)),p=-u*u+d*(d+2*l)+c;return i&&i.copy(this.origin).addScaledVector(this.direction,u),n&&n.copy(ml).addScaledVector(Ms,d),p}intersectSphere(e,t){dn.subVectors(e.center,this.origin);let i=dn.dot(this.direction),n=dn.dot(dn)-i*i,r=e.radius*e.radius;if(n>r)return null;let s=Math.sqrt(r-n),o=i-s,l=i+s;return l<0?null:o<0?this.at(l,t):this.at(o,t)}intersectsSphere(e){return this.distanceSqToPoint(e.center)<=e.radius*e.radius}distanceToPlane(e){let t=e.normal.dot(this.direction);if(t===0)return e.distanceToPoint(this.origin)===0?0:null;let i=-(this.origin.dot(e.normal)+e.constant)/t;return i>=0?i:null}intersectPlane(e,t){let i=this.distanceToPlane(e);return i===null?null:this.at(i,t)}intersectsPlane(e){let t=e.distanceToPoint(this.origin);return t===0?!0:e.normal.dot(this.direction)*t<0}intersectBox(e,t){let i,n,r,s,o,l,c=1/this.direction.x,h=1/this.direction.y,u=1/this.direction.z,d=this.origin;return c>=0?(i=(e.min.x-d.x)*c,n=(e.max.x-d.x)*c):(i=(e.max.x-d.x)*c,n=(e.min.x-d.x)*c),h>=0?(r=(e.min.y-d.y)*h,s=(e.max.y-d.y)*h):(r=(e.max.y-d.y)*h,s=(e.min.y-d.y)*h),i>s||r>n?null:((r>i||isNaN(i))&&(i=r),(s<n||isNaN(n))&&(n=s),u>=0?(o=(e.min.z-d.z)*u,l=(e.max.z-d.z)*u):(o=(e.max.z-d.z)*u,l=(e.min.z-d.z)*u),i>l||o>n?null:((o>i||i!=i)&&(i=o),(l<n||n!=n)&&(n=l),n<0?null:this.at(i>=0?i:n,t)))}intersectsBox(e){return this.intersectBox(e,dn)!==null}intersectTriangle(e,t,i,n,r){gl.subVectors(t,e),Ss.subVectors(i,e),vl.crossVectors(gl,Ss);let s,o=this.direction.dot(vl);if(o>0){if(n)return null;s=1}else{if(!(o<0))return null;s=-1,o=-o}kn.subVectors(this.origin,e);let l=s*this.direction.dot(Ss.crossVectors(kn,Ss));if(l<0)return null;let c=s*this.direction.dot(gl.cross(kn));if(c<0||l+c>o)return null;let h=-s*kn.dot(vl);return h<0?null:this.at(h/o,r)}applyMatrix4(e){return this.origin.applyMatrix4(e),this.direction.transformDirection(e),this}equals(e){return e.origin.equals(this.origin)&&e.direction.equals(this.direction)}clone(){return new this.constructor().copy(this)}},$e=class a{constructor(e,t,i,n,r,s,o,l,c,h,u,d,p,m,x,f){a.prototype.isMatrix4=!0,this.elements=[1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1],e!==void 0&&this.set(e,t,i,n,r,s,o,l,c,h,u,d,p,m,x,f)}set(e,t,i,n,r,s,o,l,c,h,u,d,p,m,x,f){let v=this.elements;return v[0]=e,v[4]=t,v[8]=i,v[12]=n,v[1]=r,v[5]=s,v[9]=o,v[13]=l,v[2]=c,v[6]=h,v[10]=u,v[14]=d,v[3]=p,v[7]=m,v[11]=x,v[15]=f,this}identity(){return this.set(1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1),this}clone(){return new a().fromArray(this.elements)}copy(e){let t=this.elements,i=e.elements;return t[0]=i[0],t[1]=i[1],t[2]=i[2],t[3]=i[3],t[4]=i[4],t[5]=i[5],t[6]=i[6],t[7]=i[7],t[8]=i[8],t[9]=i[9],t[10]=i[10],t[11]=i[11],t[12]=i[12],t[13]=i[13],t[14]=i[14],t[15]=i[15],this}copyPosition(e){let t=this.elements,i=e.elements;return t[12]=i[12],t[13]=i[13],t[14]=i[14],this}setFromMatrix3(e){let t=e.elements;return this.set(t[0],t[3],t[6],0,t[1],t[4],t[7],0,t[2],t[5],t[8],0,0,0,0,1),this}extractBasis(e,t,i){return e.setFromMatrixColumn(this,0),t.setFromMatrixColumn(this,1),i.setFromMatrixColumn(this,2),this}makeBasis(e,t,i){return this.set(e.x,t.x,i.x,0,e.y,t.y,i.y,0,e.z,t.z,i.z,0,0,0,0,1),this}extractRotation(e){let t=this.elements,i=e.elements,n=1/Ta.setFromMatrixColumn(e,0).length(),r=1/Ta.setFromMatrixColumn(e,1).length(),s=1/Ta.setFromMatrixColumn(e,2).length();return t[0]=i[0]*n,t[1]=i[1]*n,t[2]=i[2]*n,t[3]=0,t[4]=i[4]*r,t[5]=i[5]*r,t[6]=i[6]*r,t[7]=0,t[8]=i[8]*s,t[9]=i[9]*s,t[10]=i[10]*s,t[11]=0,t[12]=0,t[13]=0,t[14]=0,t[15]=1,this}makeRotationFromEuler(e){let t=this.elements,i=e.x,n=e.y,r=e.z,s=Math.cos(i),o=Math.sin(i),l=Math.cos(n),c=Math.sin(n),h=Math.cos(r),u=Math.sin(r);if(e.order==="XYZ"){let d=s*h,p=s*u,m=o*h,x=o*u;t[0]=l*h,t[4]=-l*u,t[8]=c,t[1]=p+m*c,t[5]=d-x*c,t[9]=-o*l,t[2]=x-d*c,t[6]=m+p*c,t[10]=s*l}else if(e.order==="YXZ"){let d=l*h,p=l*u,m=c*h,x=c*u;t[0]=d+x*o,t[4]=m*o-p,t[8]=s*c,t[1]=s*u,t[5]=s*h,t[9]=-o,t[2]=p*o-m,t[6]=x+d*o,t[10]=s*l}else if(e.order==="ZXY"){let d=l*h,p=l*u,m=c*h,x=c*u;t[0]=d-x*o,t[4]=-s*u,t[8]=m+p*o,t[1]=p+m*o,t[5]=s*h,t[9]=x-d*o,t[2]=-s*c,t[6]=o,t[10]=s*l}else if(e.order==="ZYX"){let d=s*h,p=s*u,m=o*h,x=o*u;t[0]=l*h,t[4]=m*c-p,t[8]=d*c+x,t[1]=l*u,t[5]=x*c+d,t[9]=p*c-m,t[2]=-c,t[6]=o*l,t[10]=s*l}else if(e.order==="YZX"){let d=s*l,p=s*c,m=o*l,x=o*c;t[0]=l*h,t[4]=x-d*u,t[8]=m*u+p,t[1]=u,t[5]=s*h,t[9]=-o*h,t[2]=-c*h,t[6]=p*u+m,t[10]=d-x*u}else if(e.order==="XZY"){let d=s*l,p=s*c,m=o*l,x=o*c;t[0]=l*h,t[4]=-u,t[8]=c*h,t[1]=d*u+x,t[5]=s*h,t[9]=p*u-m,t[2]=m*u-p,t[6]=o*h,t[10]=x*u+d}return t[3]=0,t[7]=0,t[11]=0,t[12]=0,t[13]=0,t[14]=0,t[15]=1,this}makeRotationFromQuaternion(e){return this.compose(mf,e,gf)}lookAt(e,t,i){let n=this.elements;return bi.subVectors(e,t),bi.lengthSq()===0&&(bi.z=1),bi.normalize(),Ln.crossVectors(i,bi),Ln.lengthSq()===0&&(Math.abs(i.z)===1?bi.x+=1e-4:bi.z+=1e-4,bi.normalize(),Ln.crossVectors(i,bi)),Ln.normalize(),Ts.crossVectors(bi,Ln),n[0]=Ln.x,n[4]=Ts.x,n[8]=bi.x,n[1]=Ln.y,n[5]=Ts.y,n[9]=bi.y,n[2]=Ln.z,n[6]=Ts.z,n[10]=bi.z,this}multiply(e){return this.multiplyMatrices(this,e)}premultiply(e){return this.multiplyMatrices(e,this)}multiplyMatrices(e,t){let i=e.elements,n=t.elements,r=this.elements,s=i[0],o=i[4],l=i[8],c=i[12],h=i[1],u=i[5],d=i[9],p=i[13],m=i[2],x=i[6],f=i[10],v=i[14],g=i[3],b=i[7],y=i[11],w=i[15],A=n[0],D=n[4],z=n[8],F=n[12],O=n[1],G=n[5],B=n[9],Z=n[13],j=n[2],q=n[6],W=n[10],re=n[14],ne=n[3],ge=n[7],Ee=n[11],ae=n[15];return r[0]=s*A+o*O+l*j+c*ne,r[4]=s*D+o*G+l*q+c*ge,r[8]=s*z+o*B+l*W+c*Ee,r[12]=s*F+o*Z+l*re+c*ae,r[1]=h*A+u*O+d*j+p*ne,r[5]=h*D+u*G+d*q+p*ge,r[9]=h*z+u*B+d*W+p*Ee,r[13]=h*F+u*Z+d*re+p*ae,r[2]=m*A+x*O+f*j+v*ne,r[6]=m*D+x*G+f*q+v*ge,r[10]=m*z+x*B+f*W+v*Ee,r[14]=m*F+x*Z+f*re+v*ae,r[3]=g*A+b*O+y*j+w*ne,r[7]=g*D+b*G+y*q+w*ge,r[11]=g*z+b*B+y*W+w*Ee,r[15]=g*F+b*Z+y*re+w*ae,this}multiplyScalar(e){let t=this.elements;return t[0]*=e,t[4]*=e,t[8]*=e,t[12]*=e,t[1]*=e,t[5]*=e,t[9]*=e,t[13]*=e,t[2]*=e,t[6]*=e,t[10]*=e,t[14]*=e,t[3]*=e,t[7]*=e,t[11]*=e,t[15]*=e,this}determinant(){let e=this.elements,t=e[0],i=e[4],n=e[8],r=e[12],s=e[1],o=e[5],l=e[9],c=e[13],h=e[2],u=e[6],d=e[10],p=e[14];return e[3]*(+r*l*u-n*c*u-r*o*d+i*c*d+n*o*p-i*l*p)+e[7]*(+t*l*p-t*c*d+r*s*d-n*s*p+n*c*h-r*l*h)+e[11]*(+t*c*u-t*o*p-r*s*u+i*s*p+r*o*h-i*c*h)+e[15]*(-n*o*h-t*l*u+t*o*d+n*s*u-i*s*d+i*l*h)}transpose(){let e=this.elements,t;return t=e[1],e[1]=e[4],e[4]=t,t=e[2],e[2]=e[8],e[8]=t,t=e[6],e[6]=e[9],e[9]=t,t=e[3],e[3]=e[12],e[12]=t,t=e[7],e[7]=e[13],e[13]=t,t=e[11],e[11]=e[14],e[14]=t,this}setPosition(e,t,i){let n=this.elements;return e.isVector3?(n[12]=e.x,n[13]=e.y,n[14]=e.z):(n[12]=e,n[13]=t,n[14]=i),this}invert(){let e=this.elements,t=e[0],i=e[1],n=e[2],r=e[3],s=e[4],o=e[5],l=e[6],c=e[7],h=e[8],u=e[9],d=e[10],p=e[11],m=e[12],x=e[13],f=e[14],v=e[15],g=u*f*c-x*d*c+x*l*p-o*f*p-u*l*v+o*d*v,b=m*d*c-h*f*c-m*l*p+s*f*p+h*l*v-s*d*v,y=h*x*c-m*u*c+m*o*p-s*x*p-h*o*v+s*u*v,w=m*u*l-h*x*l-m*o*d+s*x*d+h*o*f-s*u*f,A=t*g+i*b+n*y+r*w;if(A===0)return this.set(0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0);let D=1/A;return e[0]=g*D,e[1]=(x*d*r-u*f*r-x*n*p+i*f*p+u*n*v-i*d*v)*D,e[2]=(o*f*r-x*l*r+x*n*c-i*f*c-o*n*v+i*l*v)*D,e[3]=(u*l*r-o*d*r-u*n*c+i*d*c+o*n*p-i*l*p)*D,e[4]=b*D,e[5]=(h*f*r-m*d*r+m*n*p-t*f*p-h*n*v+t*d*v)*D,e[6]=(m*l*r-s*f*r-m*n*c+t*f*c+s*n*v-t*l*v)*D,e[7]=(s*d*r-h*l*r+h*n*c-t*d*c-s*n*p+t*l*p)*D,e[8]=y*D,e[9]=(m*u*r-h*x*r-m*i*p+t*x*p+h*i*v-t*u*v)*D,e[10]=(s*x*r-m*o*r+m*i*c-t*x*c-s*i*v+t*o*v)*D,e[11]=(h*o*r-s*u*r-h*i*c+t*u*c+s*i*p-t*o*p)*D,e[12]=w*D,e[13]=(h*x*n-m*u*n+m*i*d-t*x*d-h*i*f+t*u*f)*D,e[14]=(m*o*n-s*x*n-m*i*l+t*x*l+s*i*f-t*o*f)*D,e[15]=(s*u*n-h*o*n+h*i*l-t*u*l-s*i*d+t*o*d)*D,this}scale(e){let t=this.elements,i=e.x,n=e.y,r=e.z;return t[0]*=i,t[4]*=n,t[8]*=r,t[1]*=i,t[5]*=n,t[9]*=r,t[2]*=i,t[6]*=n,t[10]*=r,t[3]*=i,t[7]*=n,t[11]*=r,this}getMaxScaleOnAxis(){let e=this.elements,t=e[0]*e[0]+e[1]*e[1]+e[2]*e[2],i=e[4]*e[4]+e[5]*e[5]+e[6]*e[6],n=e[8]*e[8]+e[9]*e[9]+e[10]*e[10];return Math.sqrt(Math.max(t,i,n))}makeTranslation(e,t,i){return e.isVector3?this.set(1,0,0,e.x,0,1,0,e.y,0,0,1,e.z,0,0,0,1):this.set(1,0,0,e,0,1,0,t,0,0,1,i,0,0,0,1),this}makeRotationX(e){let t=Math.cos(e),i=Math.sin(e);return this.set(1,0,0,0,0,t,-i,0,0,i,t,0,0,0,0,1),this}makeRotationY(e){let t=Math.cos(e),i=Math.sin(e);return this.set(t,0,i,0,0,1,0,0,-i,0,t,0,0,0,0,1),this}makeRotationZ(e){let t=Math.cos(e),i=Math.sin(e);return this.set(t,-i,0,0,i,t,0,0,0,0,1,0,0,0,0,1),this}makeRotationAxis(e,t){let i=Math.cos(t),n=Math.sin(t),r=1-i,s=e.x,o=e.y,l=e.z,c=r*s,h=r*o;return this.set(c*s+i,c*o-n*l,c*l+n*o,0,c*o+n*l,h*o+i,h*l-n*s,0,c*l-n*o,h*l+n*s,r*l*l+i,0,0,0,0,1),this}makeScale(e,t,i){return this.set(e,0,0,0,0,t,0,0,0,0,i,0,0,0,0,1),this}makeShear(e,t,i,n,r,s){return this.set(1,i,r,0,e,1,s,0,t,n,1,0,0,0,0,1),this}compose(e,t,i){let n=this.elements,r=t._x,s=t._y,o=t._z,l=t._w,c=r+r,h=s+s,u=o+o,d=r*c,p=r*h,m=r*u,x=s*h,f=s*u,v=o*u,g=l*c,b=l*h,y=l*u,w=i.x,A=i.y,D=i.z;return n[0]=(1-(x+v))*w,n[1]=(p+y)*w,n[2]=(m-b)*w,n[3]=0,n[4]=(p-y)*A,n[5]=(1-(d+v))*A,n[6]=(f+g)*A,n[7]=0,n[8]=(m+b)*D,n[9]=(f-g)*D,n[10]=(1-(d+x))*D,n[11]=0,n[12]=e.x,n[13]=e.y,n[14]=e.z,n[15]=1,this}decompose(e,t,i){let n=this.elements,r=Ta.set(n[0],n[1],n[2]).length(),s=Ta.set(n[4],n[5],n[6]).length(),o=Ta.set(n[8],n[9],n[10]).length();this.determinant()<0&&(r=-r),e.x=n[12],e.y=n[13],e.z=n[14],Ni.copy(this);let l=1/r,c=1/s,h=1/o;return Ni.elements[0]*=l,Ni.elements[1]*=l,Ni.elements[2]*=l,Ni.elements[4]*=c,Ni.elements[5]*=c,Ni.elements[6]*=c,Ni.elements[8]*=h,Ni.elements[9]*=h,Ni.elements[10]*=h,t.setFromRotationMatrix(Ni),i.x=r,i.y=s,i.z=o,this}makePerspective(e,t,i,n,r,s,o=2e3){let l=this.elements,c=2*r/(t-e),h=2*r/(i-n),u=(t+e)/(t-e),d=(i+n)/(i-n),p,m;if(o===Xa)p=-(s+r)/(s-r),m=-2*s*r/(s-r);else{if(o!==so)throw new Error("THREE.Matrix4.makePerspective(): Invalid coordinate system: "+o);p=-s/(s-r),m=-s*r/(s-r)}return l[0]=c,l[4]=0,l[8]=u,l[12]=0,l[1]=0,l[5]=h,l[9]=d,l[13]=0,l[2]=0,l[6]=0,l[10]=p,l[14]=m,l[3]=0,l[7]=0,l[11]=-1,l[15]=0,this}makeOrthographic(e,t,i,n,r,s,o=2e3){let l=this.elements,c=1/(t-e),h=1/(i-n),u=1/(s-r),d=(t+e)*c,p=(i+n)*h,m,x;if(o===Xa)m=(s+r)*u,x=-2*u;else{if(o!==so)throw new Error("THREE.Matrix4.makeOrthographic(): Invalid coordinate system: "+o);m=r*u,x=-1*u}return l[0]=2*c,l[4]=0,l[8]=0,l[12]=-d,l[1]=0,l[5]=2*h,l[9]=0,l[13]=-p,l[2]=0,l[6]=0,l[10]=x,l[14]=-m,l[3]=0,l[7]=0,l[11]=0,l[15]=1,this}equals(e){let t=this.elements,i=e.elements;for(let n=0;n<16;n++)if(t[n]!==i[n])return!1;return!0}fromArray(e,t=0){for(let i=0;i<16;i++)this.elements[i]=e[i+t];return this}toArray(e=[],t=0){let i=this.elements;return e[t]=i[0],e[t+1]=i[1],e[t+2]=i[2],e[t+3]=i[3],e[t+4]=i[4],e[t+5]=i[5],e[t+6]=i[6],e[t+7]=i[7],e[t+8]=i[8],e[t+9]=i[9],e[t+10]=i[10],e[t+11]=i[11],e[t+12]=i[12],e[t+13]=i[13],e[t+14]=i[14],e[t+15]=i[15],e}},Ta=new R,Ni=new $e,mf=new R(0,0,0),gf=new R(1,1,1),Ln=new R,Ts=new R,bi=new R,uu=new $e,du=new yi,Mi=class a{constructor(e=0,t=0,i=0,n=a.DEFAULT_ORDER){this.isEuler=!0,this._x=e,this._y=t,this._z=i,this._order=n}get x(){return this._x}set x(e){this._x=e,this._onChangeCallback()}get y(){return this._y}set y(e){this._y=e,this._onChangeCallback()}get z(){return this._z}set z(e){this._z=e,this._onChangeCallback()}get order(){return this._order}set order(e){this._order=e,this._onChangeCallback()}set(e,t,i,n=this._order){return this._x=e,this._y=t,this._z=i,this._order=n,this._onChangeCallback(),this}clone(){return new this.constructor(this._x,this._y,this._z,this._order)}copy(e){return this._x=e._x,this._y=e._y,this._z=e._z,this._order=e._order,this._onChangeCallback(),this}setFromRotationMatrix(e,t=this._order,i=!0){let n=e.elements,r=n[0],s=n[4],o=n[8],l=n[1],c=n[5],h=n[9],u=n[2],d=n[6],p=n[10];switch(t){case"XYZ":this._y=Math.asin(Yt(o,-1,1)),Math.abs(o)<.9999999?(this._x=Math.atan2(-h,p),this._z=Math.atan2(-s,r)):(this._x=Math.atan2(d,c),this._z=0);break;case"YXZ":this._x=Math.asin(-Yt(h,-1,1)),Math.abs(h)<.9999999?(this._y=Math.atan2(o,p),this._z=Math.atan2(l,c)):(this._y=Math.atan2(-u,r),this._z=0);break;case"ZXY":this._x=Math.asin(Yt(d,-1,1)),Math.abs(d)<.9999999?(this._y=Math.atan2(-u,p),this._z=Math.atan2(-s,c)):(this._y=0,this._z=Math.atan2(l,r));break;case"ZYX":this._y=Math.asin(-Yt(u,-1,1)),Math.abs(u)<.9999999?(this._x=Math.atan2(d,p),this._z=Math.atan2(l,r)):(this._x=0,this._z=Math.atan2(-s,c));break;case"YZX":this._z=Math.asin(Yt(l,-1,1)),Math.abs(l)<.9999999?(this._x=Math.atan2(-h,c),this._y=Math.atan2(-u,r)):(this._x=0,this._y=Math.atan2(o,p));break;case"XZY":this._z=Math.asin(-Yt(s,-1,1)),Math.abs(s)<.9999999?(this._x=Math.atan2(d,c),this._y=Math.atan2(o,r)):(this._x=Math.atan2(-h,p),this._y=0);break;default:console.warn("THREE.Euler: .setFromRotationMatrix() encountered an unknown order: "+t)}return this._order=t,i===!0&&this._onChangeCallback(),this}setFromQuaternion(e,t,i){return uu.makeRotationFromQuaternion(e),this.setFromRotationMatrix(uu,t,i)}setFromVector3(e,t=this._order){return this.set(e.x,e.y,e.z,t)}reorder(e){return du.setFromEuler(this),this.setFromQuaternion(du,e)}equals(e){return e._x===this._x&&e._y===this._y&&e._z===this._z&&e._order===this._order}fromArray(e){return this._x=e[0],this._y=e[1],this._z=e[2],e[3]!==void 0&&(this._order=e[3]),this._onChangeCallback(),this}toArray(e=[],t=0){return e[t]=this._x,e[t+1]=this._y,e[t+2]=this._z,e[t+3]=this._order,e}_onChange(e){return this._onChangeCallback=e,this}_onChangeCallback(){}*[Symbol.iterator](){yield this._x,yield this._y,yield this._z,yield this._order}};Mi.DEFAULT_ORDER="XYZ";var co=class{constructor(){this.mask=1}set(e){this.mask=1<<e>>>0}enable(e){this.mask|=1<<e}enableAll(){this.mask=-1}toggle(e){this.mask^=1<<e}disable(e){this.mask&=~(1<<e)}disableAll(){this.mask=0}test(e){return!!(this.mask&e.mask)}isEnabled(e){return!!(this.mask&1<<e)}},vf=0,pu=new R,wa=new yi,pn=new $e,ws=new R,Sr=new R,bf=new R,xf=new yi,fu=new R(1,0,0),mu=new R(0,1,0),gu=new R(0,0,1),vu={type:"added"},yf={type:"removed"},Ea={type:"childadded",child:null},bl={type:"childremoved",child:null},jt=class a extends zn{constructor(){super(),this.isObject3D=!0,Object.defineProperty(this,"id",{value:vf++}),this.uuid=Zi(),this.name="",this.type="Object3D",this.parent=null,this.children=[],this.up=a.DEFAULT_UP.clone();let e=new R,t=new Mi,i=new yi,n=new R(1,1,1);t._onChange((function(){i.setFromEuler(t,!1)})),i._onChange((function(){t.setFromQuaternion(i,void 0,!1)})),Object.defineProperties(this,{position:{configurable:!0,enumerable:!0,value:e},rotation:{configurable:!0,enumerable:!0,value:t},quaternion:{configurable:!0,enumerable:!0,value:i},scale:{configurable:!0,enumerable:!0,value:n},modelViewMatrix:{value:new $e},normalMatrix:{value:new Qe}}),this.matrix=new $e,this.matrixWorld=new $e,this.matrixAutoUpdate=a.DEFAULT_MATRIX_AUTO_UPDATE,this.matrixWorldAutoUpdate=a.DEFAULT_MATRIX_WORLD_AUTO_UPDATE,this.matrixWorldNeedsUpdate=!1,this.layers=new co,this.visible=!0,this.castShadow=!1,this.receiveShadow=!1,this.frustumCulled=!0,this.renderOrder=0,this.animations=[],this.userData={}}onBeforeShadow(){}onAfterShadow(){}onBeforeRender(){}onAfterRender(){}applyMatrix4(e){this.matrixAutoUpdate&&this.updateMatrix(),this.matrix.premultiply(e),this.matrix.decompose(this.position,this.quaternion,this.scale)}applyQuaternion(e){return this.quaternion.premultiply(e),this}setRotationFromAxisAngle(e,t){this.quaternion.setFromAxisAngle(e,t)}setRotationFromEuler(e){this.quaternion.setFromEuler(e,!0)}setRotationFromMatrix(e){this.quaternion.setFromRotationMatrix(e)}setRotationFromQuaternion(e){this.quaternion.copy(e)}rotateOnAxis(e,t){return wa.setFromAxisAngle(e,t),this.quaternion.multiply(wa),this}rotateOnWorldAxis(e,t){return wa.setFromAxisAngle(e,t),this.quaternion.premultiply(wa),this}rotateX(e){return this.rotateOnAxis(fu,e)}rotateY(e){return this.rotateOnAxis(mu,e)}rotateZ(e){return this.rotateOnAxis(gu,e)}translateOnAxis(e,t){return pu.copy(e).applyQuaternion(this.quaternion),this.position.add(pu.multiplyScalar(t)),this}translateX(e){return this.translateOnAxis(fu,e)}translateY(e){return this.translateOnAxis(mu,e)}translateZ(e){return this.translateOnAxis(gu,e)}localToWorld(e){return this.updateWorldMatrix(!0,!1),e.applyMatrix4(this.matrixWorld)}worldToLocal(e){return this.updateWorldMatrix(!0,!1),e.applyMatrix4(pn.copy(this.matrixWorld).invert())}lookAt(e,t,i){e.isVector3?ws.copy(e):ws.set(e,t,i);let n=this.parent;this.updateWorldMatrix(!0,!1),Sr.setFromMatrixPosition(this.matrixWorld),this.isCamera||this.isLight?pn.lookAt(Sr,ws,this.up):pn.lookAt(ws,Sr,this.up),this.quaternion.setFromRotationMatrix(pn),n&&(pn.extractRotation(n.matrixWorld),wa.setFromRotationMatrix(pn),this.quaternion.premultiply(wa.invert()))}add(e){if(arguments.length>1){for(let t=0;t<arguments.length;t++)this.add(arguments[t]);return this}return e===this?(console.error("THREE.Object3D.add: object can't be added as a child of itself.",e),this):(e&&e.isObject3D?(e.removeFromParent(),e.parent=this,this.children.push(e),e.dispatchEvent(vu),Ea.child=e,this.dispatchEvent(Ea),Ea.child=null):console.error("THREE.Object3D.add: object not an instance of THREE.Object3D.",e),this)}remove(e){if(arguments.length>1){for(let i=0;i<arguments.length;i++)this.remove(arguments[i]);return this}let t=this.children.indexOf(e);return t!==-1&&(e.parent=null,this.children.splice(t,1),e.dispatchEvent(yf),bl.child=e,this.dispatchEvent(bl),bl.child=null),this}removeFromParent(){let e=this.parent;return e!==null&&e.remove(this),this}clear(){return this.remove(...this.children)}attach(e){return this.updateWorldMatrix(!0,!1),pn.copy(this.matrixWorld).invert(),e.parent!==null&&(e.parent.updateWorldMatrix(!0,!1),pn.multiply(e.parent.matrixWorld)),e.applyMatrix4(pn),e.removeFromParent(),e.parent=this,this.children.push(e),e.updateWorldMatrix(!1,!0),e.dispatchEvent(vu),Ea.child=e,this.dispatchEvent(Ea),Ea.child=null,this}getObjectById(e){return this.getObjectByProperty("id",e)}getObjectByName(e){return this.getObjectByProperty("name",e)}getObjectByProperty(e,t){if(this[e]===t)return this;for(let i=0,n=this.children.length;i<n;i++){let r=this.children[i].getObjectByProperty(e,t);if(r!==void 0)return r}}getObjectsByProperty(e,t,i=[]){this[e]===t&&i.push(this);let n=this.children;for(let r=0,s=n.length;r<s;r++)n[r].getObjectsByProperty(e,t,i);return i}getWorldPosition(e){return this.updateWorldMatrix(!0,!1),e.setFromMatrixPosition(this.matrixWorld)}getWorldQuaternion(e){return this.updateWorldMatrix(!0,!1),this.matrixWorld.decompose(Sr,e,bf),e}getWorldScale(e){return this.updateWorldMatrix(!0,!1),this.matrixWorld.decompose(Sr,xf,e),e}getWorldDirection(e){this.updateWorldMatrix(!0,!1);let t=this.matrixWorld.elements;return e.set(t[8],t[9],t[10]).normalize()}raycast(){}traverse(e){e(this);let t=this.children;for(let i=0,n=t.length;i<n;i++)t[i].traverse(e)}traverseVisible(e){if(this.visible===!1)return;e(this);let t=this.children;for(let i=0,n=t.length;i<n;i++)t[i].traverseVisible(e)}traverseAncestors(e){let t=this.parent;t!==null&&(e(t),t.traverseAncestors(e))}updateMatrix(){this.matrix.compose(this.position,this.quaternion,this.scale),this.matrixWorldNeedsUpdate=!0}updateMatrixWorld(e){this.matrixAutoUpdate&&this.updateMatrix(),(this.matrixWorldNeedsUpdate||e)&&(this.matrixWorldAutoUpdate===!0&&(this.parent===null?this.matrixWorld.copy(this.matrix):this.matrixWorld.multiplyMatrices(this.parent.matrixWorld,this.matrix)),this.matrixWorldNeedsUpdate=!1,e=!0);let t=this.children;for(let i=0,n=t.length;i<n;i++)t[i].updateMatrixWorld(e)}updateWorldMatrix(e,t){let i=this.parent;if(e===!0&&i!==null&&i.updateWorldMatrix(!0,!1),this.matrixAutoUpdate&&this.updateMatrix(),this.matrixWorldAutoUpdate===!0&&(this.parent===null?this.matrixWorld.copy(this.matrix):this.matrixWorld.multiplyMatrices(this.parent.matrixWorld,this.matrix)),t===!0){let n=this.children;for(let r=0,s=n.length;r<s;r++)n[r].updateWorldMatrix(!1,!0)}}toJSON(e){let t=e===void 0||typeof e=="string",i={};t&&(e={geometries:{},materials:{},textures:{},images:{},shapes:{},skeletons:{},animations:{},nodes:{}},i.metadata={version:4.6,type:"Object",generator:"Object3D.toJSON"});let n={};function r(o,l){return o[l.uuid]===void 0&&(o[l.uuid]=l.toJSON(e)),l.uuid}if(n.uuid=this.uuid,n.type=this.type,this.name!==""&&(n.name=this.name),this.castShadow===!0&&(n.castShadow=!0),this.receiveShadow===!0&&(n.receiveShadow=!0),this.visible===!1&&(n.visible=!1),this.frustumCulled===!1&&(n.frustumCulled=!1),this.renderOrder!==0&&(n.renderOrder=this.renderOrder),Object.keys(this.userData).length>0&&(n.userData=this.userData),n.layers=this.layers.mask,n.matrix=this.matrix.toArray(),n.up=this.up.toArray(),this.matrixAutoUpdate===!1&&(n.matrixAutoUpdate=!1),this.isInstancedMesh&&(n.type="InstancedMesh",n.count=this.count,n.instanceMatrix=this.instanceMatrix.toJSON(),this.instanceColor!==null&&(n.instanceColor=this.instanceColor.toJSON())),this.isBatchedMesh&&(n.type="BatchedMesh",n.perObjectFrustumCulled=this.perObjectFrustumCulled,n.sortObjects=this.sortObjects,n.drawRanges=this._drawRanges,n.reservedRanges=this._reservedRanges,n.visibility=this._visibility,n.active=this._active,n.bounds=this._bounds.map((o=>({boxInitialized:o.boxInitialized,boxMin:o.box.min.toArray(),boxMax:o.box.max.toArray(),sphereInitialized:o.sphereInitialized,sphereRadius:o.sphere.radius,sphereCenter:o.sphere.center.toArray()}))),n.maxInstanceCount=this._maxInstanceCount,n.maxVertexCount=this._maxVertexCount,n.maxIndexCount=this._maxIndexCount,n.geometryInitialized=this._geometryInitialized,n.geometryCount=this._geometryCount,n.matricesTexture=this._matricesTexture.toJSON(e),this._colorsTexture!==null&&(n.colorsTexture=this._colorsTexture.toJSON(e)),this.boundingSphere!==null&&(n.boundingSphere={center:n.boundingSphere.center.toArray(),radius:n.boundingSphere.radius}),this.boundingBox!==null&&(n.boundingBox={min:n.boundingBox.min.toArray(),max:n.boundingBox.max.toArray()})),this.isScene)this.background&&(this.background.isColor?n.background=this.background.toJSON():this.background.isTexture&&(n.background=this.background.toJSON(e).uuid)),this.environment&&this.environment.isTexture&&this.environment.isRenderTargetTexture!==!0&&(n.environment=this.environment.toJSON(e).uuid);else if(this.isMesh||this.isLine||this.isPoints){n.geometry=r(e.geometries,this.geometry);let o=this.geometry.parameters;if(o!==void 0&&o.shapes!==void 0){let l=o.shapes;if(Array.isArray(l))for(let c=0,h=l.length;c<h;c++){let u=l[c];r(e.shapes,u)}else r(e.shapes,l)}}if(this.isSkinnedMesh&&(n.bindMode=this.bindMode,n.bindMatrix=this.bindMatrix.toArray(),this.skeleton!==void 0&&(r(e.skeletons,this.skeleton),n.skeleton=this.skeleton.uuid)),this.material!==void 0)if(Array.isArray(this.material)){let o=[];for(let l=0,c=this.material.length;l<c;l++)o.push(r(e.materials,this.material[l]));n.material=o}else n.material=r(e.materials,this.material);if(this.children.length>0){n.children=[];for(let o=0;o<this.children.length;o++)n.children.push(this.children[o].toJSON(e).object)}if(this.animations.length>0){n.animations=[];for(let o=0;o<this.animations.length;o++){let l=this.animations[o];n.animations.push(r(e.animations,l))}}if(t){let o=s(e.geometries),l=s(e.materials),c=s(e.textures),h=s(e.images),u=s(e.shapes),d=s(e.skeletons),p=s(e.animations),m=s(e.nodes);o.length>0&&(i.geometries=o),l.length>0&&(i.materials=l),c.length>0&&(i.textures=c),h.length>0&&(i.images=h),u.length>0&&(i.shapes=u),d.length>0&&(i.skeletons=d),p.length>0&&(i.animations=p),m.length>0&&(i.nodes=m)}return i.object=n,i;function s(o){let l=[];for(let c in o){let h=o[c];delete h.metadata,l.push(h)}return l}}clone(e){return new this.constructor().copy(this,e)}copy(e,t=!0){if(this.name=e.name,this.up.copy(e.up),this.position.copy(e.position),this.rotation.order=e.rotation.order,this.quaternion.copy(e.quaternion),this.scale.copy(e.scale),this.matrix.copy(e.matrix),this.matrixWorld.copy(e.matrixWorld),this.matrixAutoUpdate=e.matrixAutoUpdate,this.matrixWorldAutoUpdate=e.matrixWorldAutoUpdate,this.matrixWorldNeedsUpdate=e.matrixWorldNeedsUpdate,this.layers.mask=e.layers.mask,this.visible=e.visible,this.castShadow=e.castShadow,this.receiveShadow=e.receiveShadow,this.frustumCulled=e.frustumCulled,this.renderOrder=e.renderOrder,this.animations=e.animations.slice(),this.userData=JSON.parse(JSON.stringify(e.userData)),t===!0)for(let i=0;i<e.children.length;i++){let n=e.children[i];this.add(n.clone())}return this}};jt.DEFAULT_UP=new R(0,1,0),jt.DEFAULT_MATRIX_AUTO_UPDATE=!0,jt.DEFAULT_MATRIX_WORLD_AUTO_UPDATE=!0;var zi=new R,fn=new R,xl=new R,mn=new R,Aa=new R,Ra=new R,bu=new R,yl=new R,_l=new R,Ml=new R,Sl=new bt,Tl=new bt,wl=new bt,bn=class a{constructor(e=new R,t=new R,i=new R){this.a=e,this.b=t,this.c=i}static getNormal(e,t,i,n){n.subVectors(i,t),zi.subVectors(e,t),n.cross(zi);let r=n.lengthSq();return r>0?n.multiplyScalar(1/Math.sqrt(r)):n.set(0,0,0)}static getBarycoord(e,t,i,n,r){zi.subVectors(n,t),fn.subVectors(i,t),xl.subVectors(e,t);let s=zi.dot(zi),o=zi.dot(fn),l=zi.dot(xl),c=fn.dot(fn),h=fn.dot(xl),u=s*c-o*o;if(u===0)return r.set(0,0,0),null;let d=1/u,p=(c*l-o*h)*d,m=(s*h-o*l)*d;return r.set(1-p-m,m,p)}static containsPoint(e,t,i,n){return this.getBarycoord(e,t,i,n,mn)!==null&&mn.x>=0&&mn.y>=0&&mn.x+mn.y<=1}static getInterpolation(e,t,i,n,r,s,o,l){return this.getBarycoord(e,t,i,n,mn)===null?(l.x=0,l.y=0,"z"in l&&(l.z=0),"w"in l&&(l.w=0),null):(l.setScalar(0),l.addScaledVector(r,mn.x),l.addScaledVector(s,mn.y),l.addScaledVector(o,mn.z),l)}static getInterpolatedAttribute(e,t,i,n,r,s){return Sl.setScalar(0),Tl.setScalar(0),wl.setScalar(0),Sl.fromBufferAttribute(e,t),Tl.fromBufferAttribute(e,i),wl.fromBufferAttribute(e,n),s.setScalar(0),s.addScaledVector(Sl,r.x),s.addScaledVector(Tl,r.y),s.addScaledVector(wl,r.z),s}static isFrontFacing(e,t,i,n){return zi.subVectors(i,t),fn.subVectors(e,t),zi.cross(fn).dot(n)<0}set(e,t,i){return this.a.copy(e),this.b.copy(t),this.c.copy(i),this}setFromPointsAndIndices(e,t,i,n){return this.a.copy(e[t]),this.b.copy(e[i]),this.c.copy(e[n]),this}setFromAttributeAndIndices(e,t,i,n){return this.a.fromBufferAttribute(e,t),this.b.fromBufferAttribute(e,i),this.c.fromBufferAttribute(e,n),this}clone(){return new this.constructor().copy(this)}copy(e){return this.a.copy(e.a),this.b.copy(e.b),this.c.copy(e.c),this}getArea(){return zi.subVectors(this.c,this.b),fn.subVectors(this.a,this.b),.5*zi.cross(fn).length()}getMidpoint(e){return e.addVectors(this.a,this.b).add(this.c).multiplyScalar(1/3)}getNormal(e){return a.getNormal(this.a,this.b,this.c,e)}getPlane(e){return e.setFromCoplanarPoints(this.a,this.b,this.c)}getBarycoord(e,t){return a.getBarycoord(e,this.a,this.b,this.c,t)}getInterpolation(e,t,i,n,r){return a.getInterpolation(e,this.a,this.b,this.c,t,i,n,r)}containsPoint(e){return a.containsPoint(e,this.a,this.b,this.c)}isFrontFacing(e){return a.isFrontFacing(this.a,this.b,this.c,e)}intersectsBox(e){return e.intersectsTriangle(this)}closestPointToPoint(e,t){let i=this.a,n=this.b,r=this.c,s,o;Aa.subVectors(n,i),Ra.subVectors(r,i),yl.subVectors(e,i);let l=Aa.dot(yl),c=Ra.dot(yl);if(l<=0&&c<=0)return t.copy(i);_l.subVectors(e,n);let h=Aa.dot(_l),u=Ra.dot(_l);if(h>=0&&u<=h)return t.copy(n);let d=l*u-h*c;if(d<=0&&l>=0&&h<=0)return s=l/(l-h),t.copy(i).addScaledVector(Aa,s);Ml.subVectors(e,r);let p=Aa.dot(Ml),m=Ra.dot(Ml);if(m>=0&&p<=m)return t.copy(r);let x=p*c-l*m;if(x<=0&&c>=0&&m<=0)return o=c/(c-m),t.copy(i).addScaledVector(Ra,o);let f=h*m-p*u;if(f<=0&&u-h>=0&&p-m>=0)return bu.subVectors(r,n),o=(u-h)/(u-h+(p-m)),t.copy(n).addScaledVector(bu,o);let v=1/(f+x+d);return s=x*v,o=d*v,t.copy(i).addScaledVector(Aa,s).addScaledVector(Ra,o)}equals(e){return e.a.equals(this.a)&&e.b.equals(this.b)&&e.c.equals(this.c)}},Rd={aliceblue:15792383,antiquewhite:16444375,aqua:65535,aquamarine:8388564,azure:15794175,beige:16119260,bisque:16770244,black:0,blanchedalmond:16772045,blue:255,blueviolet:9055202,brown:10824234,burlywood:14596231,cadetblue:6266528,chartreuse:8388352,chocolate:13789470,coral:16744272,cornflowerblue:6591981,cornsilk:16775388,crimson:14423100,cyan:65535,darkblue:139,darkcyan:35723,darkgoldenrod:12092939,darkgray:11119017,darkgreen:25600,darkgrey:11119017,darkkhaki:12433259,darkmagenta:9109643,darkolivegreen:5597999,darkorange:16747520,darkorchid:10040012,darkred:9109504,darksalmon:15308410,darkseagreen:9419919,darkslateblue:4734347,darkslategray:3100495,darkslategrey:3100495,darkturquoise:52945,darkviolet:9699539,deeppink:16716947,deepskyblue:49151,dimgray:6908265,dimgrey:6908265,dodgerblue:2003199,firebrick:11674146,floralwhite:16775920,forestgreen:2263842,fuchsia:16711935,gainsboro:14474460,ghostwhite:16316671,gold:16766720,goldenrod:14329120,gray:8421504,green:32768,greenyellow:11403055,grey:8421504,honeydew:15794160,hotpink:16738740,indianred:13458524,indigo:4915330,ivory:16777200,khaki:15787660,lavender:15132410,lavenderblush:16773365,lawngreen:8190976,lemonchiffon:16775885,lightblue:11393254,lightcoral:15761536,lightcyan:14745599,lightgoldenrodyellow:16448210,lightgray:13882323,lightgreen:9498256,lightgrey:13882323,lightpink:16758465,lightsalmon:16752762,lightseagreen:2142890,lightskyblue:8900346,lightslategray:7833753,lightslategrey:7833753,lightsteelblue:11584734,lightyellow:16777184,lime:65280,limegreen:3329330,linen:16445670,magenta:16711935,maroon:8388608,mediumaquamarine:6737322,mediumblue:205,mediumorchid:12211667,mediumpurple:9662683,mediumseagreen:3978097,mediumslateblue:8087790,mediumspringgreen:64154,mediumturquoise:4772300,mediumvioletred:13047173,midnightblue:1644912,mintcream:16121850,mistyrose:16770273,moccasin:16770229,navajowhite:16768685,navy:128,oldlace:16643558,olive:8421376,olivedrab:7048739,orange:16753920,orangered:16729344,orchid:14315734,palegoldenrod:15657130,palegreen:10025880,paleturquoise:11529966,palevioletred:14381203,papayawhip:16773077,peachpuff:16767673,peru:13468991,pink:16761035,plum:14524637,powderblue:11591910,purple:8388736,rebeccapurple:6697881,red:16711680,rosybrown:12357519,royalblue:4286945,saddlebrown:9127187,salmon:16416882,sandybrown:16032864,seagreen:3050327,seashell:16774638,sienna:10506797,silver:12632256,skyblue:8900331,slateblue:6970061,slategray:7372944,slategrey:7372944,snow:16775930,springgreen:65407,steelblue:4620980,tan:13808780,teal:32896,thistle:14204888,tomato:16737095,turquoise:4251856,violet:15631086,wheat:16113331,white:16777215,whitesmoke:16119285,yellow:16776960,yellowgreen:10145074},In={h:0,s:0,l:0},Es={h:0,s:0,l:0};function El(a,e,t){return t<0&&(t+=1),t>1&&(t-=1),t<1/6?a+6*(e-a)*t:t<.5?e:t<2/3?a+6*(e-a)*(2/3-t):a}var he=class{constructor(e,t,i){return this.isColor=!0,this.r=1,this.g=1,this.b=1,this.set(e,t,i)}set(e,t,i){if(t===void 0&&i===void 0){let n=e;n&&n.isColor?this.copy(n):typeof n=="number"?this.setHex(n):typeof n=="string"&&this.setStyle(n)}else this.setRGB(e,t,i);return this}setScalar(e){return this.r=e,this.g=e,this.b=e,this}setHex(e,t=Ft){return e=Math.floor(e),this.r=(e>>16&255)/255,this.g=(e>>8&255)/255,this.b=(255&e)/255,mt.toWorkingColorSpace(this,t),this}setRGB(e,t,i,n=mt.workingColorSpace){return this.r=e,this.g=t,this.b=i,mt.toWorkingColorSpace(this,n),this}setHSL(e,t,i,n=mt.workingColorSpace){if(e=Tc(e,1),t=Yt(t,0,1),i=Yt(i,0,1),t===0)this.r=this.g=this.b=i;else{let r=i<=.5?i*(1+t):i+t-i*t,s=2*i-r;this.r=El(s,r,e+1/3),this.g=El(s,r,e),this.b=El(s,r,e-1/3)}return mt.toWorkingColorSpace(this,n),this}setStyle(e,t=Ft){function i(r){r!==void 0&&parseFloat(r)<1&&console.warn("THREE.Color: Alpha component of "+e+" will be ignored.")}let n;if(n=/^(\w+)\(([^\)]*)\)/.exec(e)){let r,s=n[1],o=n[2];switch(s){case"rgb":case"rgba":if(r=/^\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(o))return i(r[4]),this.setRGB(Math.min(255,parseInt(r[1],10))/255,Math.min(255,parseInt(r[2],10))/255,Math.min(255,parseInt(r[3],10))/255,t);if(r=/^\s*(\d+)\%\s*,\s*(\d+)\%\s*,\s*(\d+)\%\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(o))return i(r[4]),this.setRGB(Math.min(100,parseInt(r[1],10))/100,Math.min(100,parseInt(r[2],10))/100,Math.min(100,parseInt(r[3],10))/100,t);break;case"hsl":case"hsla":if(r=/^\s*(\d*\.?\d+)\s*,\s*(\d*\.?\d+)\%\s*,\s*(\d*\.?\d+)\%\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(o))return i(r[4]),this.setHSL(parseFloat(r[1])/360,parseFloat(r[2])/100,parseFloat(r[3])/100,t);break;default:console.warn("THREE.Color: Unknown color model "+e)}}else if(n=/^\#([A-Fa-f\d]+)$/.exec(e)){let r=n[1],s=r.length;if(s===3)return this.setRGB(parseInt(r.charAt(0),16)/15,parseInt(r.charAt(1),16)/15,parseInt(r.charAt(2),16)/15,t);if(s===6)return this.setHex(parseInt(r,16),t);console.warn("THREE.Color: Invalid hex color "+e)}else if(e&&e.length>0)return this.setColorName(e,t);return this}setColorName(e,t=Ft){let i=Rd[e.toLowerCase()];return i!==void 0?this.setHex(i,t):console.warn("THREE.Color: Unknown color "+e),this}clone(){return new this.constructor(this.r,this.g,this.b)}copy(e){return this.r=e.r,this.g=e.g,this.b=e.b,this}copySRGBToLinear(e){return this.r=xn(e.r),this.g=xn(e.g),this.b=xn(e.b),this}copyLinearToSRGB(e){return this.r=Ga(e.r),this.g=Ga(e.g),this.b=Ga(e.b),this}convertSRGBToLinear(){return this.copySRGBToLinear(this),this}convertLinearToSRGB(){return this.copyLinearToSRGB(this),this}getHex(e=Ft){return mt.fromWorkingColorSpace(oi.copy(this),e),65536*Math.round(Yt(255*oi.r,0,255))+256*Math.round(Yt(255*oi.g,0,255))+Math.round(Yt(255*oi.b,0,255))}getHexString(e=Ft){return("000000"+this.getHex(e).toString(16)).slice(-6)}getHSL(e,t=mt.workingColorSpace){mt.fromWorkingColorSpace(oi.copy(this),t);let i=oi.r,n=oi.g,r=oi.b,s=Math.max(i,n,r),o=Math.min(i,n,r),l,c,h=(o+s)/2;if(o===s)l=0,c=0;else{let u=s-o;switch(c=h<=.5?u/(s+o):u/(2-s-o),s){case i:l=(n-r)/u+(n<r?6:0);break;case n:l=(r-i)/u+2;break;case r:l=(i-n)/u+4}l/=6}return e.h=l,e.s=c,e.l=h,e}getRGB(e,t=mt.workingColorSpace){return mt.fromWorkingColorSpace(oi.copy(this),t),e.r=oi.r,e.g=oi.g,e.b=oi.b,e}getStyle(e=Ft){mt.fromWorkingColorSpace(oi.copy(this),e);let t=oi.r,i=oi.g,n=oi.b;return e!==Ft?`color(${e} ${t.toFixed(3)} ${i.toFixed(3)} ${n.toFixed(3)})`:`rgb(${Math.round(255*t)},${Math.round(255*i)},${Math.round(255*n)})`}offsetHSL(e,t,i){return this.getHSL(In),this.setHSL(In.h+e,In.s+t,In.l+i)}add(e){return this.r+=e.r,this.g+=e.g,this.b+=e.b,this}addColors(e,t){return this.r=e.r+t.r,this.g=e.g+t.g,this.b=e.b+t.b,this}addScalar(e){return this.r+=e,this.g+=e,this.b+=e,this}sub(e){return this.r=Math.max(0,this.r-e.r),this.g=Math.max(0,this.g-e.g),this.b=Math.max(0,this.b-e.b),this}multiply(e){return this.r*=e.r,this.g*=e.g,this.b*=e.b,this}multiplyScalar(e){return this.r*=e,this.g*=e,this.b*=e,this}lerp(e,t){return this.r+=(e.r-this.r)*t,this.g+=(e.g-this.g)*t,this.b+=(e.b-this.b)*t,this}lerpColors(e,t,i){return this.r=e.r+(t.r-e.r)*i,this.g=e.g+(t.g-e.g)*i,this.b=e.b+(t.b-e.b)*i,this}lerpHSL(e,t){this.getHSL(In),e.getHSL(Es);let i=Ur(In.h,Es.h,t),n=Ur(In.s,Es.s,t),r=Ur(In.l,Es.l,t);return this.setHSL(i,n,r),this}setFromVector3(e){return this.r=e.x,this.g=e.y,this.b=e.z,this}applyMatrix3(e){let t=this.r,i=this.g,n=this.b,r=e.elements;return this.r=r[0]*t+r[3]*i+r[6]*n,this.g=r[1]*t+r[4]*i+r[7]*n,this.b=r[2]*t+r[5]*i+r[8]*n,this}equals(e){return e.r===this.r&&e.g===this.g&&e.b===this.b}fromArray(e,t=0){return this.r=e[t],this.g=e[t+1],this.b=e[t+2],this}toArray(e=[],t=0){return e[t]=this.r,e[t+1]=this.g,e[t+2]=this.b,e}fromBufferAttribute(e,t){return this.r=e.getX(t),this.g=e.getY(t),this.b=e.getZ(t),this}toJSON(){return this.getHex()}*[Symbol.iterator](){yield this.r,yield this.g,yield this.b}},oi=new he;he.NAMES=Rd;var _f=0,qi=class extends zn{static get type(){return"Material"}get type(){return this.constructor.type}set type(e){}constructor(){super(),this.isMaterial=!0,Object.defineProperty(this,"id",{value:_f++}),this.uuid=Zi(),this.name="",this.blending=1,this.side=0,this.vertexColors=!1,this.opacity=1,this.transparent=!1,this.alphaHash=!1,this.blendSrc=Wl,this.blendDst=jl,this.blendEquation=vn,this.blendSrcAlpha=null,this.blendDstAlpha=null,this.blendEquationAlpha=null,this.blendColor=new he(0,0,0),this.blendAlpha=0,this.depthFunc=3,this.depthTest=!0,this.depthWrite=!0,this.stencilWriteMask=255,this.stencilFunc=519,this.stencilRef=0,this.stencilFuncMask=255,this.stencilFail=xa,this.stencilZFail=xa,this.stencilZPass=xa,this.stencilWrite=!1,this.clippingPlanes=null,this.clipIntersection=!1,this.clipShadows=!1,this.shadowSide=null,this.colorWrite=!0,this.precision=null,this.polygonOffset=!1,this.polygonOffsetFactor=0,this.polygonOffsetUnits=0,this.dithering=!1,this.alphaToCoverage=!1,this.premultipliedAlpha=!1,this.forceSinglePass=!1,this.visible=!0,this.toneMapped=!0,this.userData={},this.version=0,this._alphaTest=0}get alphaTest(){return this._alphaTest}set alphaTest(e){this._alphaTest>0!=e>0&&this.version++,this._alphaTest=e}onBeforeRender(){}onBeforeCompile(){}customProgramCacheKey(){return this.onBeforeCompile.toString()}setValues(e){if(e!==void 0)for(let t in e){let i=e[t];if(i===void 0){console.warn(`THREE.Material: parameter '${t}' has value of undefined.`);continue}let n=this[t];n!==void 0?n&&n.isColor?n.set(i):n&&n.isVector3&&i&&i.isVector3?n.copy(i):this[t]=i:console.warn(`THREE.Material: '${t}' is not a property of THREE.${this.type}.`)}}toJSON(e){let t=e===void 0||typeof e=="string";t&&(e={textures:{},images:{}});let i={metadata:{version:4.6,type:"Material",generator:"Material.toJSON"}};function n(r){let s=[];for(let o in r){let l=r[o];delete l.metadata,s.push(l)}return s}if(i.uuid=this.uuid,i.type=this.type,this.name!==""&&(i.name=this.name),this.color&&this.color.isColor&&(i.color=this.color.getHex()),this.roughness!==void 0&&(i.roughness=this.roughness),this.metalness!==void 0&&(i.metalness=this.metalness),this.sheen!==void 0&&(i.sheen=this.sheen),this.sheenColor&&this.sheenColor.isColor&&(i.sheenColor=this.sheenColor.getHex()),this.sheenRoughness!==void 0&&(i.sheenRoughness=this.sheenRoughness),this.emissive&&this.emissive.isColor&&(i.emissive=this.emissive.getHex()),this.emissiveIntensity!==void 0&&this.emissiveIntensity!==1&&(i.emissiveIntensity=this.emissiveIntensity),this.specular&&this.specular.isColor&&(i.specular=this.specular.getHex()),this.specularIntensity!==void 0&&(i.specularIntensity=this.specularIntensity),this.specularColor&&this.specularColor.isColor&&(i.specularColor=this.specularColor.getHex()),this.shininess!==void 0&&(i.shininess=this.shininess),this.clearcoat!==void 0&&(i.clearcoat=this.clearcoat),this.clearcoatRoughness!==void 0&&(i.clearcoatRoughness=this.clearcoatRoughness),this.clearcoatMap&&this.clearcoatMap.isTexture&&(i.clearcoatMap=this.clearcoatMap.toJSON(e).uuid),this.clearcoatRoughnessMap&&this.clearcoatRoughnessMap.isTexture&&(i.clearcoatRoughnessMap=this.clearcoatRoughnessMap.toJSON(e).uuid),this.clearcoatNormalMap&&this.clearcoatNormalMap.isTexture&&(i.clearcoatNormalMap=this.clearcoatNormalMap.toJSON(e).uuid,i.clearcoatNormalScale=this.clearcoatNormalScale.toArray()),this.dispersion!==void 0&&(i.dispersion=this.dispersion),this.iridescence!==void 0&&(i.iridescence=this.iridescence),this.iridescenceIOR!==void 0&&(i.iridescenceIOR=this.iridescenceIOR),this.iridescenceThicknessRange!==void 0&&(i.iridescenceThicknessRange=this.iridescenceThicknessRange),this.iridescenceMap&&this.iridescenceMap.isTexture&&(i.iridescenceMap=this.iridescenceMap.toJSON(e).uuid),this.iridescenceThicknessMap&&this.iridescenceThicknessMap.isTexture&&(i.iridescenceThicknessMap=this.iridescenceThicknessMap.toJSON(e).uuid),this.anisotropy!==void 0&&(i.anisotropy=this.anisotropy),this.anisotropyRotation!==void 0&&(i.anisotropyRotation=this.anisotropyRotation),this.anisotropyMap&&this.anisotropyMap.isTexture&&(i.anisotropyMap=this.anisotropyMap.toJSON(e).uuid),this.map&&this.map.isTexture&&(i.map=this.map.toJSON(e).uuid),this.matcap&&this.matcap.isTexture&&(i.matcap=this.matcap.toJSON(e).uuid),this.alphaMap&&this.alphaMap.isTexture&&(i.alphaMap=this.alphaMap.toJSON(e).uuid),this.lightMap&&this.lightMap.isTexture&&(i.lightMap=this.lightMap.toJSON(e).uuid,i.lightMapIntensity=this.lightMapIntensity),this.aoMap&&this.aoMap.isTexture&&(i.aoMap=this.aoMap.toJSON(e).uuid,i.aoMapIntensity=this.aoMapIntensity),this.bumpMap&&this.bumpMap.isTexture&&(i.bumpMap=this.bumpMap.toJSON(e).uuid,i.bumpScale=this.bumpScale),this.normalMap&&this.normalMap.isTexture&&(i.normalMap=this.normalMap.toJSON(e).uuid,i.normalMapType=this.normalMapType,i.normalScale=this.normalScale.toArray()),this.displacementMap&&this.displacementMap.isTexture&&(i.displacementMap=this.displacementMap.toJSON(e).uuid,i.displacementScale=this.displacementScale,i.displacementBias=this.displacementBias),this.roughnessMap&&this.roughnessMap.isTexture&&(i.roughnessMap=this.roughnessMap.toJSON(e).uuid),this.metalnessMap&&this.metalnessMap.isTexture&&(i.metalnessMap=this.metalnessMap.toJSON(e).uuid),this.emissiveMap&&this.emissiveMap.isTexture&&(i.emissiveMap=this.emissiveMap.toJSON(e).uuid),this.specularMap&&this.specularMap.isTexture&&(i.specularMap=this.specularMap.toJSON(e).uuid),this.specularIntensityMap&&this.specularIntensityMap.isTexture&&(i.specularIntensityMap=this.specularIntensityMap.toJSON(e).uuid),this.specularColorMap&&this.specularColorMap.isTexture&&(i.specularColorMap=this.specularColorMap.toJSON(e).uuid),this.envMap&&this.envMap.isTexture&&(i.envMap=this.envMap.toJSON(e).uuid,this.combine!==void 0&&(i.combine=this.combine)),this.envMapRotation!==void 0&&(i.envMapRotation=this.envMapRotation.toArray()),this.envMapIntensity!==void 0&&(i.envMapIntensity=this.envMapIntensity),this.reflectivity!==void 0&&(i.reflectivity=this.reflectivity),this.refractionRatio!==void 0&&(i.refractionRatio=this.refractionRatio),this.gradientMap&&this.gradientMap.isTexture&&(i.gradientMap=this.gradientMap.toJSON(e).uuid),this.transmission!==void 0&&(i.transmission=this.transmission),this.transmissionMap&&this.transmissionMap.isTexture&&(i.transmissionMap=this.transmissionMap.toJSON(e).uuid),this.thickness!==void 0&&(i.thickness=this.thickness),this.thicknessMap&&this.thicknessMap.isTexture&&(i.thicknessMap=this.thicknessMap.toJSON(e).uuid),this.attenuationDistance!==void 0&&this.attenuationDistance!==1/0&&(i.attenuationDistance=this.attenuationDistance),this.attenuationColor!==void 0&&(i.attenuationColor=this.attenuationColor.getHex()),this.size!==void 0&&(i.size=this.size),this.shadowSide!==null&&(i.shadowSide=this.shadowSide),this.sizeAttenuation!==void 0&&(i.sizeAttenuation=this.sizeAttenuation),this.blending!==1&&(i.blending=this.blending),this.side!==0&&(i.side=this.side),this.vertexColors===!0&&(i.vertexColors=!0),this.opacity<1&&(i.opacity=this.opacity),this.transparent===!0&&(i.transparent=!0),this.blendSrc!==Wl&&(i.blendSrc=this.blendSrc),this.blendDst!==jl&&(i.blendDst=this.blendDst),this.blendEquation!==vn&&(i.blendEquation=this.blendEquation),this.blendSrcAlpha!==null&&(i.blendSrcAlpha=this.blendSrcAlpha),this.blendDstAlpha!==null&&(i.blendDstAlpha=this.blendDstAlpha),this.blendEquationAlpha!==null&&(i.blendEquationAlpha=this.blendEquationAlpha),this.blendColor&&this.blendColor.isColor&&(i.blendColor=this.blendColor.getHex()),this.blendAlpha!==0&&(i.blendAlpha=this.blendAlpha),this.depthFunc!==3&&(i.depthFunc=this.depthFunc),this.depthTest===!1&&(i.depthTest=this.depthTest),this.depthWrite===!1&&(i.depthWrite=this.depthWrite),this.colorWrite===!1&&(i.colorWrite=this.colorWrite),this.stencilWriteMask!==255&&(i.stencilWriteMask=this.stencilWriteMask),this.stencilFunc!==519&&(i.stencilFunc=this.stencilFunc),this.stencilRef!==0&&(i.stencilRef=this.stencilRef),this.stencilFuncMask!==255&&(i.stencilFuncMask=this.stencilFuncMask),this.stencilFail!==xa&&(i.stencilFail=this.stencilFail),this.stencilZFail!==xa&&(i.stencilZFail=this.stencilZFail),this.stencilZPass!==xa&&(i.stencilZPass=this.stencilZPass),this.stencilWrite===!0&&(i.stencilWrite=this.stencilWrite),this.rotation!==void 0&&this.rotation!==0&&(i.rotation=this.rotation),this.polygonOffset===!0&&(i.polygonOffset=!0),this.polygonOffsetFactor!==0&&(i.polygonOffsetFactor=this.polygonOffsetFactor),this.polygonOffsetUnits!==0&&(i.polygonOffsetUnits=this.polygonOffsetUnits),this.linewidth!==void 0&&this.linewidth!==1&&(i.linewidth=this.linewidth),this.dashSize!==void 0&&(i.dashSize=this.dashSize),this.gapSize!==void 0&&(i.gapSize=this.gapSize),this.scale!==void 0&&(i.scale=this.scale),this.dithering===!0&&(i.dithering=!0),this.alphaTest>0&&(i.alphaTest=this.alphaTest),this.alphaHash===!0&&(i.alphaHash=!0),this.alphaToCoverage===!0&&(i.alphaToCoverage=!0),this.premultipliedAlpha===!0&&(i.premultipliedAlpha=!0),this.forceSinglePass===!0&&(i.forceSinglePass=!0),this.wireframe===!0&&(i.wireframe=!0),this.wireframeLinewidth>1&&(i.wireframeLinewidth=this.wireframeLinewidth),this.wireframeLinecap!=="round"&&(i.wireframeLinecap=this.wireframeLinecap),this.wireframeLinejoin!=="round"&&(i.wireframeLinejoin=this.wireframeLinejoin),this.flatShading===!0&&(i.flatShading=!0),this.visible===!1&&(i.visible=!1),this.toneMapped===!1&&(i.toneMapped=!1),this.fog===!1&&(i.fog=!1),Object.keys(this.userData).length>0&&(i.userData=this.userData),t){let r=n(e.textures),s=n(e.images);r.length>0&&(i.textures=r),s.length>0&&(i.images=s)}return i}clone(){return new this.constructor().copy(this)}copy(e){this.name=e.name,this.blending=e.blending,this.side=e.side,this.vertexColors=e.vertexColors,this.opacity=e.opacity,this.transparent=e.transparent,this.blendSrc=e.blendSrc,this.blendDst=e.blendDst,this.blendEquation=e.blendEquation,this.blendSrcAlpha=e.blendSrcAlpha,this.blendDstAlpha=e.blendDstAlpha,this.blendEquationAlpha=e.blendEquationAlpha,this.blendColor.copy(e.blendColor),this.blendAlpha=e.blendAlpha,this.depthFunc=e.depthFunc,this.depthTest=e.depthTest,this.depthWrite=e.depthWrite,this.stencilWriteMask=e.stencilWriteMask,this.stencilFunc=e.stencilFunc,this.stencilRef=e.stencilRef,this.stencilFuncMask=e.stencilFuncMask,this.stencilFail=e.stencilFail,this.stencilZFail=e.stencilZFail,this.stencilZPass=e.stencilZPass,this.stencilWrite=e.stencilWrite;let t=e.clippingPlanes,i=null;if(t!==null){let n=t.length;i=new Array(n);for(let r=0;r!==n;++r)i[r]=t[r].clone()}return this.clippingPlanes=i,this.clipIntersection=e.clipIntersection,this.clipShadows=e.clipShadows,this.shadowSide=e.shadowSide,this.colorWrite=e.colorWrite,this.precision=e.precision,this.polygonOffset=e.polygonOffset,this.polygonOffsetFactor=e.polygonOffsetFactor,this.polygonOffsetUnits=e.polygonOffsetUnits,this.dithering=e.dithering,this.alphaTest=e.alphaTest,this.alphaHash=e.alphaHash,this.alphaToCoverage=e.alphaToCoverage,this.premultipliedAlpha=e.premultipliedAlpha,this.forceSinglePass=e.forceSinglePass,this.visible=e.visible,this.toneMapped=e.toneMapped,this.userData=JSON.parse(JSON.stringify(e.userData)),this}dispose(){this.dispatchEvent({type:"dispose"})}set needsUpdate(e){e===!0&&this.version++}onBuild(){console.warn("Material: onBuild() has been removed.")}},ft=class extends qi{static get type(){return"MeshBasicMaterial"}constructor(e){super(),this.isMeshBasicMaterial=!0,this.color=new he(16777215),this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.specularMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new Mi,this.combine=0,this.reflectivity=1,this.refractionRatio=.98,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.lightMap=e.lightMap,this.lightMapIntensity=e.lightMapIntensity,this.aoMap=e.aoMap,this.aoMapIntensity=e.aoMapIntensity,this.specularMap=e.specularMap,this.alphaMap=e.alphaMap,this.envMap=e.envMap,this.envMapRotation.copy(e.envMapRotation),this.combine=e.combine,this.reflectivity=e.reflectivity,this.refractionRatio=e.refractionRatio,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.wireframeLinecap=e.wireframeLinecap,this.wireframeLinejoin=e.wireframeLinejoin,this.fog=e.fog,this}},e0=Mf();function Mf(){let a=new ArrayBuffer(4),e=new Float32Array(a),t=new Uint32Array(a),i=new Uint32Array(512),n=new Uint32Array(512);for(let l=0;l<256;++l){let c=l-127;c<-27?(i[l]=0,i[256|l]=32768,n[l]=24,n[256|l]=24):c<-14?(i[l]=1024>>-c-14,i[256|l]=1024>>-c-14|32768,n[l]=-c-1,n[256|l]=-c-1):c<=15?(i[l]=c+15<<10,i[256|l]=c+15<<10|32768,n[l]=13,n[256|l]=13):c<128?(i[l]=31744,i[256|l]=64512,n[l]=24,n[256|l]=24):(i[l]=31744,i[256|l]=64512,n[l]=13,n[256|l]=13)}let r=new Uint32Array(2048),s=new Uint32Array(64),o=new Uint32Array(64);for(let l=1;l<1024;++l){let c=l<<13,h=0;for(;!(8388608&c);)c<<=1,h-=8388608;c&=-8388609,h+=947912704,r[l]=c|h}for(let l=1024;l<2048;++l)r[l]=939524096+(l-1024<<13);for(let l=1;l<31;++l)s[l]=l<<23;s[31]=1199570944,s[32]=2147483648;for(let l=33;l<63;++l)s[l]=2147483648+(l-32<<23);s[63]=3347054592;for(let l=1;l<64;++l)l!==32&&(o[l]=1024);return{floatView:e,uint32View:t,baseTable:i,shiftTable:n,mantissaTable:r,exponentTable:s,offsetTable:o}}var Wt=new R,As=new fe,Tt=class{constructor(e,t,i=!1){if(Array.isArray(e))throw new TypeError("THREE.BufferAttribute: array should be a Typed Array.");this.isBufferAttribute=!0,this.name="",this.array=e,this.itemSize=t,this.count=e!==void 0?e.length/t:0,this.normalized=i,this.usage=Sc,this.updateRanges=[],this.gpuType=Ji,this.version=0}onUploadCallback(){}set needsUpdate(e){e===!0&&this.version++}setUsage(e){return this.usage=e,this}addUpdateRange(e,t){this.updateRanges.push({start:e,count:t})}clearUpdateRanges(){this.updateRanges.length=0}copy(e){return this.name=e.name,this.array=new e.array.constructor(e.array),this.itemSize=e.itemSize,this.count=e.count,this.normalized=e.normalized,this.usage=e.usage,this.gpuType=e.gpuType,this}copyAt(e,t,i){e*=this.itemSize,i*=t.itemSize;for(let n=0,r=this.itemSize;n<r;n++)this.array[e+n]=t.array[i+n];return this}copyArray(e){return this.array.set(e),this}applyMatrix3(e){if(this.itemSize===2)for(let t=0,i=this.count;t<i;t++)As.fromBufferAttribute(this,t),As.applyMatrix3(e),this.setXY(t,As.x,As.y);else if(this.itemSize===3)for(let t=0,i=this.count;t<i;t++)Wt.fromBufferAttribute(this,t),Wt.applyMatrix3(e),this.setXYZ(t,Wt.x,Wt.y,Wt.z);return this}applyMatrix4(e){for(let t=0,i=this.count;t<i;t++)Wt.fromBufferAttribute(this,t),Wt.applyMatrix4(e),this.setXYZ(t,Wt.x,Wt.y,Wt.z);return this}applyNormalMatrix(e){for(let t=0,i=this.count;t<i;t++)Wt.fromBufferAttribute(this,t),Wt.applyNormalMatrix(e),this.setXYZ(t,Wt.x,Wt.y,Wt.z);return this}transformDirection(e){for(let t=0,i=this.count;t<i;t++)Wt.fromBufferAttribute(this,t),Wt.transformDirection(e),this.setXYZ(t,Wt.x,Wt.y,Wt.z);return this}set(e,t=0){return this.array.set(e,t),this}getComponent(e,t){let i=this.array[e*this.itemSize+t];return this.normalized&&(i=Fi(i,this.array)),i}setComponent(e,t,i){return this.normalized&&(i=yt(i,this.array)),this.array[e*this.itemSize+t]=i,this}getX(e){let t=this.array[e*this.itemSize];return this.normalized&&(t=Fi(t,this.array)),t}setX(e,t){return this.normalized&&(t=yt(t,this.array)),this.array[e*this.itemSize]=t,this}getY(e){let t=this.array[e*this.itemSize+1];return this.normalized&&(t=Fi(t,this.array)),t}setY(e,t){return this.normalized&&(t=yt(t,this.array)),this.array[e*this.itemSize+1]=t,this}getZ(e){let t=this.array[e*this.itemSize+2];return this.normalized&&(t=Fi(t,this.array)),t}setZ(e,t){return this.normalized&&(t=yt(t,this.array)),this.array[e*this.itemSize+2]=t,this}getW(e){let t=this.array[e*this.itemSize+3];return this.normalized&&(t=Fi(t,this.array)),t}setW(e,t){return this.normalized&&(t=yt(t,this.array)),this.array[e*this.itemSize+3]=t,this}setXY(e,t,i){return e*=this.itemSize,this.normalized&&(t=yt(t,this.array),i=yt(i,this.array)),this.array[e+0]=t,this.array[e+1]=i,this}setXYZ(e,t,i,n){return e*=this.itemSize,this.normalized&&(t=yt(t,this.array),i=yt(i,this.array),n=yt(n,this.array)),this.array[e+0]=t,this.array[e+1]=i,this.array[e+2]=n,this}setXYZW(e,t,i,n,r){return e*=this.itemSize,this.normalized&&(t=yt(t,this.array),i=yt(i,this.array),n=yt(n,this.array),r=yt(r,this.array)),this.array[e+0]=t,this.array[e+1]=i,this.array[e+2]=n,this.array[e+3]=r,this}onUpload(e){return this.onUploadCallback=e,this}clone(){return new this.constructor(this.array,this.itemSize).copy(this)}toJSON(){let e={itemSize:this.itemSize,type:this.array.constructor.name,array:Array.from(this.array),normalized:this.normalized};return this.name!==""&&(e.name=this.name),this.usage!==Sc&&(e.usage=this.usage),e}};var ho=class extends Tt{constructor(e,t,i){super(new Uint16Array(e),t,i)}};var uo=class extends Tt{constructor(e,t,i){super(new Uint32Array(e),t,i)}};var De=class extends Tt{constructor(e,t,i){super(new Float32Array(e),t,i)}},Sf=0,Ei=new $e,Al=new jt,Ca=new R,xi=new Hi,Tr=new Hi,ei=new R,at=class a extends zn{constructor(){super(),this.isBufferGeometry=!0,Object.defineProperty(this,"id",{value:Sf++}),this.uuid=Zi(),this.name="",this.type="BufferGeometry",this.index=null,this.indirect=null,this.attributes={},this.morphAttributes={},this.morphTargetsRelative=!1,this.groups=[],this.boundingBox=null,this.boundingSphere=null,this.drawRange={start:0,count:1/0},this.userData={}}getIndex(){return this.index}setIndex(e){return Array.isArray(e)?this.index=new(Ad(e)?uo:ho)(e,1):this.index=e,this}setIndirect(e){return this.indirect=e,this}getIndirect(){return this.indirect}getAttribute(e){return this.attributes[e]}setAttribute(e,t){return this.attributes[e]=t,this}deleteAttribute(e){return delete this.attributes[e],this}hasAttribute(e){return this.attributes[e]!==void 0}addGroup(e,t,i=0){this.groups.push({start:e,count:t,materialIndex:i})}clearGroups(){this.groups=[]}setDrawRange(e,t){this.drawRange.start=e,this.drawRange.count=t}applyMatrix4(e){let t=this.attributes.position;t!==void 0&&(t.applyMatrix4(e),t.needsUpdate=!0);let i=this.attributes.normal;if(i!==void 0){let r=new Qe().getNormalMatrix(e);i.applyNormalMatrix(r),i.needsUpdate=!0}let n=this.attributes.tangent;return n!==void 0&&(n.transformDirection(e),n.needsUpdate=!0),this.boundingBox!==null&&this.computeBoundingBox(),this.boundingSphere!==null&&this.computeBoundingSphere(),this}applyQuaternion(e){return Ei.makeRotationFromQuaternion(e),this.applyMatrix4(Ei),this}rotateX(e){return Ei.makeRotationX(e),this.applyMatrix4(Ei),this}rotateY(e){return Ei.makeRotationY(e),this.applyMatrix4(Ei),this}rotateZ(e){return Ei.makeRotationZ(e),this.applyMatrix4(Ei),this}translate(e,t,i){return Ei.makeTranslation(e,t,i),this.applyMatrix4(Ei),this}scale(e,t,i){return Ei.makeScale(e,t,i),this.applyMatrix4(Ei),this}lookAt(e){return Al.lookAt(e),Al.updateMatrix(),this.applyMatrix4(Al.matrix),this}center(){return this.computeBoundingBox(),this.boundingBox.getCenter(Ca).negate(),this.translate(Ca.x,Ca.y,Ca.z),this}setFromPoints(e){let t=this.getAttribute("position");if(t===void 0){let i=[];for(let n=0,r=e.length;n<r;n++){let s=e[n];i.push(s.x,s.y,s.z||0)}this.setAttribute("position",new De(i,3))}else{for(let i=0,n=t.count;i<n;i++){let r=e[i];t.setXYZ(i,r.x,r.y,r.z||0)}e.length>t.count&&console.warn("THREE.BufferGeometry: Buffer size too small for points data. Use .dispose() and create a new geometry."),t.needsUpdate=!0}return this}computeBoundingBox(){this.boundingBox===null&&(this.boundingBox=new Hi);let e=this.attributes.position,t=this.morphAttributes.position;if(e&&e.isGLBufferAttribute)return console.error("THREE.BufferGeometry.computeBoundingBox(): GLBufferAttribute requires a manual bounding box.",this),void this.boundingBox.set(new R(-1/0,-1/0,-1/0),new R(1/0,1/0,1/0));if(e!==void 0){if(this.boundingBox.setFromBufferAttribute(e),t)for(let i=0,n=t.length;i<n;i++){let r=t[i];xi.setFromBufferAttribute(r),this.morphTargetsRelative?(ei.addVectors(this.boundingBox.min,xi.min),this.boundingBox.expandByPoint(ei),ei.addVectors(this.boundingBox.max,xi.max),this.boundingBox.expandByPoint(ei)):(this.boundingBox.expandByPoint(xi.min),this.boundingBox.expandByPoint(xi.max))}}else this.boundingBox.makeEmpty();(isNaN(this.boundingBox.min.x)||isNaN(this.boundingBox.min.y)||isNaN(this.boundingBox.min.z))&&console.error('THREE.BufferGeometry.computeBoundingBox(): Computed min/max have NaN values. The "position" attribute is likely to have NaN values.',this)}computeBoundingSphere(){this.boundingSphere===null&&(this.boundingSphere=new _i);let e=this.attributes.position,t=this.morphAttributes.position;if(e&&e.isGLBufferAttribute)return console.error("THREE.BufferGeometry.computeBoundingSphere(): GLBufferAttribute requires a manual bounding sphere.",this),void this.boundingSphere.set(new R,1/0);if(e){let i=this.boundingSphere.center;if(xi.setFromBufferAttribute(e),t)for(let r=0,s=t.length;r<s;r++){let o=t[r];Tr.setFromBufferAttribute(o),this.morphTargetsRelative?(ei.addVectors(xi.min,Tr.min),xi.expandByPoint(ei),ei.addVectors(xi.max,Tr.max),xi.expandByPoint(ei)):(xi.expandByPoint(Tr.min),xi.expandByPoint(Tr.max))}xi.getCenter(i);let n=0;for(let r=0,s=e.count;r<s;r++)ei.fromBufferAttribute(e,r),n=Math.max(n,i.distanceToSquared(ei));if(t)for(let r=0,s=t.length;r<s;r++){let o=t[r],l=this.morphTargetsRelative;for(let c=0,h=o.count;c<h;c++)ei.fromBufferAttribute(o,c),l&&(Ca.fromBufferAttribute(e,c),ei.add(Ca)),n=Math.max(n,i.distanceToSquared(ei))}this.boundingSphere.radius=Math.sqrt(n),isNaN(this.boundingSphere.radius)&&console.error('THREE.BufferGeometry.computeBoundingSphere(): Computed radius is NaN. The "position" attribute is likely to have NaN values.',this)}}computeTangents(){let e=this.index,t=this.attributes;if(e===null||t.position===void 0||t.normal===void 0||t.uv===void 0)return void console.error("THREE.BufferGeometry: .computeTangents() failed. Missing required attributes (index, position, normal or uv)");let i=t.position,n=t.normal,r=t.uv;this.hasAttribute("tangent")===!1&&this.setAttribute("tangent",new Tt(new Float32Array(4*i.count),4));let s=this.getAttribute("tangent"),o=[],l=[];for(let z=0;z<i.count;z++)o[z]=new R,l[z]=new R;let c=new R,h=new R,u=new R,d=new fe,p=new fe,m=new fe,x=new R,f=new R;function v(z,F,O){c.fromBufferAttribute(i,z),h.fromBufferAttribute(i,F),u.fromBufferAttribute(i,O),d.fromBufferAttribute(r,z),p.fromBufferAttribute(r,F),m.fromBufferAttribute(r,O),h.sub(c),u.sub(c),p.sub(d),m.sub(d);let G=1/(p.x*m.y-m.x*p.y);isFinite(G)&&(x.copy(h).multiplyScalar(m.y).addScaledVector(u,-p.y).multiplyScalar(G),f.copy(u).multiplyScalar(p.x).addScaledVector(h,-m.x).multiplyScalar(G),o[z].add(x),o[F].add(x),o[O].add(x),l[z].add(f),l[F].add(f),l[O].add(f))}let g=this.groups;g.length===0&&(g=[{start:0,count:e.count}]);for(let z=0,F=g.length;z<F;++z){let O=g[z],G=O.start;for(let B=G,Z=G+O.count;B<Z;B+=3)v(e.getX(B+0),e.getX(B+1),e.getX(B+2))}let b=new R,y=new R,w=new R,A=new R;function D(z){w.fromBufferAttribute(n,z),A.copy(w);let F=o[z];b.copy(F),b.sub(w.multiplyScalar(w.dot(F))).normalize(),y.crossVectors(A,F);let O=y.dot(l[z])<0?-1:1;s.setXYZW(z,b.x,b.y,b.z,O)}for(let z=0,F=g.length;z<F;++z){let O=g[z],G=O.start;for(let B=G,Z=G+O.count;B<Z;B+=3)D(e.getX(B+0)),D(e.getX(B+1)),D(e.getX(B+2))}}computeVertexNormals(){let e=this.index,t=this.getAttribute("position");if(t!==void 0){let i=this.getAttribute("normal");if(i===void 0)i=new Tt(new Float32Array(3*t.count),3),this.setAttribute("normal",i);else for(let d=0,p=i.count;d<p;d++)i.setXYZ(d,0,0,0);let n=new R,r=new R,s=new R,o=new R,l=new R,c=new R,h=new R,u=new R;if(e)for(let d=0,p=e.count;d<p;d+=3){let m=e.getX(d+0),x=e.getX(d+1),f=e.getX(d+2);n.fromBufferAttribute(t,m),r.fromBufferAttribute(t,x),s.fromBufferAttribute(t,f),h.subVectors(s,r),u.subVectors(n,r),h.cross(u),o.fromBufferAttribute(i,m),l.fromBufferAttribute(i,x),c.fromBufferAttribute(i,f),o.add(h),l.add(h),c.add(h),i.setXYZ(m,o.x,o.y,o.z),i.setXYZ(x,l.x,l.y,l.z),i.setXYZ(f,c.x,c.y,c.z)}else for(let d=0,p=t.count;d<p;d+=3)n.fromBufferAttribute(t,d+0),r.fromBufferAttribute(t,d+1),s.fromBufferAttribute(t,d+2),h.subVectors(s,r),u.subVectors(n,r),h.cross(u),i.setXYZ(d+0,h.x,h.y,h.z),i.setXYZ(d+1,h.x,h.y,h.z),i.setXYZ(d+2,h.x,h.y,h.z);this.normalizeNormals(),i.needsUpdate=!0}}normalizeNormals(){let e=this.attributes.normal;for(let t=0,i=e.count;t<i;t++)ei.fromBufferAttribute(e,t),ei.normalize(),e.setXYZ(t,ei.x,ei.y,ei.z)}toNonIndexed(){function e(o,l){let c=o.array,h=o.itemSize,u=o.normalized,d=new c.constructor(l.length*h),p=0,m=0;for(let x=0,f=l.length;x<f;x++){p=o.isInterleavedBufferAttribute?l[x]*o.data.stride+o.offset:l[x]*h;for(let v=0;v<h;v++)d[m++]=c[p++]}return new Tt(d,h,u)}if(this.index===null)return console.warn("THREE.BufferGeometry.toNonIndexed(): BufferGeometry is already non-indexed."),this;let t=new a,i=this.index.array,n=this.attributes;for(let o in n){let l=e(n[o],i);t.setAttribute(o,l)}let r=this.morphAttributes;for(let o in r){let l=[],c=r[o];for(let h=0,u=c.length;h<u;h++){let d=e(c[h],i);l.push(d)}t.morphAttributes[o]=l}t.morphTargetsRelative=this.morphTargetsRelative;let s=this.groups;for(let o=0,l=s.length;o<l;o++){let c=s[o];t.addGroup(c.start,c.count,c.materialIndex)}return t}toJSON(){let e={metadata:{version:4.6,type:"BufferGeometry",generator:"BufferGeometry.toJSON"}};if(e.uuid=this.uuid,e.type=this.type,this.name!==""&&(e.name=this.name),Object.keys(this.userData).length>0&&(e.userData=this.userData),this.parameters!==void 0){let l=this.parameters;for(let c in l)l[c]!==void 0&&(e[c]=l[c]);return e}e.data={attributes:{}};let t=this.index;t!==null&&(e.data.index={type:t.array.constructor.name,array:Array.prototype.slice.call(t.array)});let i=this.attributes;for(let l in i){let c=i[l];e.data.attributes[l]=c.toJSON(e.data)}let n={},r=!1;for(let l in this.morphAttributes){let c=this.morphAttributes[l],h=[];for(let u=0,d=c.length;u<d;u++){let p=c[u];h.push(p.toJSON(e.data))}h.length>0&&(n[l]=h,r=!0)}r&&(e.data.morphAttributes=n,e.data.morphTargetsRelative=this.morphTargetsRelative);let s=this.groups;s.length>0&&(e.data.groups=JSON.parse(JSON.stringify(s)));let o=this.boundingSphere;return o!==null&&(e.data.boundingSphere={center:o.center.toArray(),radius:o.radius}),e}clone(){return new this.constructor().copy(this)}copy(e){this.index=null,this.attributes={},this.morphAttributes={},this.groups=[],this.boundingBox=null,this.boundingSphere=null;let t={};this.name=e.name;let i=e.index;i!==null&&this.setIndex(i.clone(t));let n=e.attributes;for(let c in n){let h=n[c];this.setAttribute(c,h.clone(t))}let r=e.morphAttributes;for(let c in r){let h=[],u=r[c];for(let d=0,p=u.length;d<p;d++)h.push(u[d].clone(t));this.morphAttributes[c]=h}this.morphTargetsRelative=e.morphTargetsRelative;let s=e.groups;for(let c=0,h=s.length;c<h;c++){let u=s[c];this.addGroup(u.start,u.count,u.materialIndex)}let o=e.boundingBox;o!==null&&(this.boundingBox=o.clone());let l=e.boundingSphere;return l!==null&&(this.boundingSphere=l.clone()),this.drawRange.start=e.drawRange.start,this.drawRange.count=e.drawRange.count,this.userData=e.userData,this}dispose(){this.dispatchEvent({type:"dispose"})}},xu=new $e,Yn=new Ka,Rs=new _i,yu=new R,Cs=new R,Ps=new R,ks=new R,Rl=new R,Ls=new R,_u=new R,Is=new R,Ue=class extends jt{constructor(e=new at,t=new ft){super(),this.isMesh=!0,this.type="Mesh",this.geometry=e,this.material=t,this.updateMorphTargets()}copy(e,t){return super.copy(e,t),e.morphTargetInfluences!==void 0&&(this.morphTargetInfluences=e.morphTargetInfluences.slice()),e.morphTargetDictionary!==void 0&&(this.morphTargetDictionary=Object.assign({},e.morphTargetDictionary)),this.material=Array.isArray(e.material)?e.material.slice():e.material,this.geometry=e.geometry,this}updateMorphTargets(){let e=this.geometry.morphAttributes,t=Object.keys(e);if(t.length>0){let i=e[t[0]];if(i!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let n=0,r=i.length;n<r;n++){let s=i[n].name||String(n);this.morphTargetInfluences.push(0),this.morphTargetDictionary[s]=n}}}}getVertexPosition(e,t){let i=this.geometry,n=i.attributes.position,r=i.morphAttributes.position,s=i.morphTargetsRelative;t.fromBufferAttribute(n,e);let o=this.morphTargetInfluences;if(r&&o){Ls.set(0,0,0);for(let l=0,c=r.length;l<c;l++){let h=o[l],u=r[l];h!==0&&(Rl.fromBufferAttribute(u,e),s?Ls.addScaledVector(Rl,h):Ls.addScaledVector(Rl.sub(t),h))}t.add(Ls)}return t}raycast(e,t){let i=this.geometry,n=this.material,r=this.matrixWorld;if(n!==void 0){if(i.boundingSphere===null&&i.computeBoundingSphere(),Rs.copy(i.boundingSphere),Rs.applyMatrix4(r),Yn.copy(e.ray).recast(e.near),Rs.containsPoint(Yn.origin)===!1&&(Yn.intersectSphere(Rs,yu)===null||Yn.origin.distanceToSquared(yu)>(e.far-e.near)**2))return;xu.copy(r).invert(),Yn.copy(e.ray).applyMatrix4(xu),i.boundingBox!==null&&Yn.intersectsBox(i.boundingBox)===!1||this._computeIntersections(e,t,Yn)}}_computeIntersections(e,t,i){let n,r=this.geometry,s=this.material,o=r.index,l=r.attributes.position,c=r.attributes.uv,h=r.attributes.uv1,u=r.attributes.normal,d=r.groups,p=r.drawRange;if(o!==null)if(Array.isArray(s))for(let m=0,x=d.length;m<x;m++){let f=d[m],v=s[f.materialIndex];for(let g=Math.max(f.start,p.start),b=Math.min(o.count,Math.min(f.start+f.count,p.start+p.count));g<b;g+=3)n=Ds(this,v,e,i,c,h,u,o.getX(g),o.getX(g+1),o.getX(g+2)),n&&(n.faceIndex=Math.floor(g/3),n.face.materialIndex=f.materialIndex,t.push(n))}else for(let m=Math.max(0,p.start),x=Math.min(o.count,p.start+p.count);m<x;m+=3)n=Ds(this,s,e,i,c,h,u,o.getX(m),o.getX(m+1),o.getX(m+2)),n&&(n.faceIndex=Math.floor(m/3),t.push(n));else if(l!==void 0)if(Array.isArray(s))for(let m=0,x=d.length;m<x;m++){let f=d[m],v=s[f.materialIndex];for(let g=Math.max(f.start,p.start),b=Math.min(l.count,Math.min(f.start+f.count,p.start+p.count));g<b;g+=3)n=Ds(this,v,e,i,c,h,u,g,g+1,g+2),n&&(n.faceIndex=Math.floor(g/3),n.face.materialIndex=f.materialIndex,t.push(n))}else for(let m=Math.max(0,p.start),x=Math.min(l.count,p.start+p.count);m<x;m+=3)n=Ds(this,s,e,i,c,h,u,m,m+1,m+2),n&&(n.faceIndex=Math.floor(m/3),t.push(n))}};function Ds(a,e,t,i,n,r,s,o,l,c){a.getVertexPosition(o,Cs),a.getVertexPosition(l,Ps),a.getVertexPosition(c,ks);let h=(function(u,d,p,m,x,f,v,g){let b;if(b=d.side===1?m.intersectTriangle(v,f,x,!0,g):m.intersectTriangle(x,f,v,d.side===0,g),b===null)return null;Is.copy(g),Is.applyMatrix4(u.matrixWorld);let y=p.ray.origin.distanceTo(Is);return y<p.near||y>p.far?null:{distance:y,point:Is.clone(),object:u}})(a,e,t,i,Cs,Ps,ks,_u);if(h){let u=new R;bn.getBarycoord(_u,Cs,Ps,ks,u),n&&(h.uv=bn.getInterpolatedAttribute(n,o,l,c,u,new fe)),r&&(h.uv1=bn.getInterpolatedAttribute(r,o,l,c,u,new fe)),s&&(h.normal=bn.getInterpolatedAttribute(s,o,l,c,u,new R),h.normal.dot(i.direction)>0&&h.normal.multiplyScalar(-1));let d={a:o,b:l,c,normal:new R,materialIndex:0};bn.getNormal(Cs,Ps,ks,d.normal),h.face=d,h.barycoord=u}return h}var lt=class a extends at{constructor(e=1,t=1,i=1,n=1,r=1,s=1){super(),this.type="BoxGeometry",this.parameters={width:e,height:t,depth:i,widthSegments:n,heightSegments:r,depthSegments:s};let o=this;n=Math.floor(n),r=Math.floor(r),s=Math.floor(s);let l=[],c=[],h=[],u=[],d=0,p=0;function m(x,f,v,g,b,y,w,A,D,z,F){let O=y/D,G=w/z,B=y/2,Z=w/2,j=A/2,q=D+1,W=z+1,re=0,ne=0,ge=new R;for(let Ee=0;Ee<W;Ee++){let ae=Ee*G-Z;for(let X=0;X<q;X++){let xe=X*O-B;ge[x]=xe*g,ge[f]=ae*b,ge[v]=j,c.push(ge.x,ge.y,ge.z),ge[x]=0,ge[f]=0,ge[v]=A>0?1:-1,h.push(ge.x,ge.y,ge.z),u.push(X/D),u.push(1-Ee/z),re+=1}}for(let Ee=0;Ee<z;Ee++)for(let ae=0;ae<D;ae++){let X=d+ae+q*Ee,xe=d+ae+q*(Ee+1),ie=d+(ae+1)+q*(Ee+1),ue=d+(ae+1)+q*Ee;l.push(X,xe,ue),l.push(xe,ie,ue),ne+=6}o.addGroup(p,ne,F),p+=ne,d+=re}m("z","y","x",-1,-1,i,t,e,s,r,0),m("z","y","x",1,-1,i,t,-e,s,r,1),m("x","z","y",1,1,e,i,t,n,s,2),m("x","z","y",1,-1,e,i,-t,n,s,3),m("x","y","z",1,-1,e,t,i,n,r,4),m("x","y","z",-1,-1,e,t,-i,n,r,5),this.setIndex(l),this.setAttribute("position",new De(c,3)),this.setAttribute("normal",new De(h,3)),this.setAttribute("uv",new De(u,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.width,e.height,e.depth,e.widthSegments,e.heightSegments,e.depthSegments)}};function Ja(a){let e={};for(let t in a){e[t]={};for(let i in a[t]){let n=a[t][i];n&&(n.isColor||n.isMatrix3||n.isMatrix4||n.isVector2||n.isVector3||n.isVector4||n.isTexture||n.isQuaternion)?n.isRenderTargetTexture?(console.warn("UniformsUtils: Textures of render targets cannot be cloned via cloneUniforms() or mergeUniforms()."),e[t][i]=null):e[t][i]=n.clone():Array.isArray(n)?e[t][i]=n.slice():e[t][i]=n}}return e}function di(a){let e={};for(let t=0;t<a.length;t++){let i=Ja(a[t]);for(let n in i)e[n]=i[n]}return e}function Cd(a){let e=a.getRenderTarget();return e===null?a.outputColorSpace:e.isXRRenderTarget===!0?e.texture.colorSpace:mt.workingColorSpace}var Tf={clone:Ja,merge:di},Kt=class extends qi{static get type(){return"ShaderMaterial"}constructor(e){super(),this.isShaderMaterial=!0,this.defines={},this.uniforms={},this.uniformsGroups=[],this.vertexShader=`void main() {
	gl_Position = projectionMatrix * modelViewMatrix * vec4( position, 1.0 );
}`,this.fragmentShader=`void main() {
	gl_FragColor = vec4( 1.0, 0.0, 0.0, 1.0 );
}`,this.linewidth=1,this.wireframe=!1,this.wireframeLinewidth=1,this.fog=!1,this.lights=!1,this.clipping=!1,this.forceSinglePass=!0,this.extensions={clipCullDistance:!1,multiDraw:!1},this.defaultAttributeValues={color:[1,1,1],uv:[0,0],uv1:[0,0]},this.index0AttributeName=void 0,this.uniformsNeedUpdate=!1,this.glslVersion=null,e!==void 0&&this.setValues(e)}copy(e){return super.copy(e),this.fragmentShader=e.fragmentShader,this.vertexShader=e.vertexShader,this.uniforms=Ja(e.uniforms),this.uniformsGroups=(function(t){let i=[];for(let n=0;n<t.length;n++)i.push(t[n].clone());return i})(e.uniformsGroups),this.defines=Object.assign({},e.defines),this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.fog=e.fog,this.lights=e.lights,this.clipping=e.clipping,this.extensions=Object.assign({},e.extensions),this.glslVersion=e.glslVersion,this}toJSON(e){let t=super.toJSON(e);t.glslVersion=this.glslVersion,t.uniforms={};for(let n in this.uniforms){let r=this.uniforms[n].value;r&&r.isTexture?t.uniforms[n]={type:"t",value:r.toJSON(e).uuid}:r&&r.isColor?t.uniforms[n]={type:"c",value:r.getHex()}:r&&r.isVector2?t.uniforms[n]={type:"v2",value:r.toArray()}:r&&r.isVector3?t.uniforms[n]={type:"v3",value:r.toArray()}:r&&r.isVector4?t.uniforms[n]={type:"v4",value:r.toArray()}:r&&r.isMatrix3?t.uniforms[n]={type:"m3",value:r.toArray()}:r&&r.isMatrix4?t.uniforms[n]={type:"m4",value:r.toArray()}:t.uniforms[n]={value:r}}Object.keys(this.defines).length>0&&(t.defines=this.defines),t.vertexShader=this.vertexShader,t.fragmentShader=this.fragmentShader,t.lights=this.lights,t.clipping=this.clipping;let i={};for(let n in this.extensions)this.extensions[n]===!0&&(i[n]=!0);return Object.keys(i).length>0&&(t.extensions=i),t}},Hr=class extends jt{constructor(){super(),this.isCamera=!0,this.type="Camera",this.matrixWorldInverse=new $e,this.projectionMatrix=new $e,this.projectionMatrixInverse=new $e,this.coordinateSystem=Xa}copy(e,t){return super.copy(e,t),this.matrixWorldInverse.copy(e.matrixWorldInverse),this.projectionMatrix.copy(e.projectionMatrix),this.projectionMatrixInverse.copy(e.projectionMatrixInverse),this.coordinateSystem=e.coordinateSystem,this}getWorldDirection(e){return super.getWorldDirection(e).negate()}updateMatrixWorld(e){super.updateMatrixWorld(e),this.matrixWorldInverse.copy(this.matrixWorld).invert()}updateWorldMatrix(e,t){super.updateWorldMatrix(e,t),this.matrixWorldInverse.copy(this.matrixWorld).invert()}clone(){return new this.constructor().copy(this)}},Dn=new R,Mu=new fe,Su=new fe,ni=class extends Hr{constructor(e=50,t=1,i=.1,n=2e3){super(),this.isPerspectiveCamera=!0,this.type="PerspectiveCamera",this.fov=e,this.zoom=1,this.near=i,this.far=n,this.focus=10,this.aspect=t,this.view=null,this.filmGauge=35,this.filmOffset=0,this.updateProjectionMatrix()}copy(e,t){return super.copy(e,t),this.fov=e.fov,this.zoom=e.zoom,this.near=e.near,this.far=e.far,this.focus=e.focus,this.aspect=e.aspect,this.view=e.view===null?null:Object.assign({},e.view),this.filmGauge=e.filmGauge,this.filmOffset=e.filmOffset,this}setFocalLength(e){let t=.5*this.getFilmHeight()/e;this.fov=2*Ya*Math.atan(t),this.updateProjectionMatrix()}getFocalLength(){let e=Math.tan(.5*Ba*this.fov);return .5*this.getFilmHeight()/e}getEffectiveFOV(){return 2*Ya*Math.atan(Math.tan(.5*Ba*this.fov)/this.zoom)}getFilmWidth(){return this.filmGauge*Math.min(this.aspect,1)}getFilmHeight(){return this.filmGauge/Math.max(this.aspect,1)}getViewBounds(e,t,i){Dn.set(-1,-1,.5).applyMatrix4(this.projectionMatrixInverse),t.set(Dn.x,Dn.y).multiplyScalar(-e/Dn.z),Dn.set(1,1,.5).applyMatrix4(this.projectionMatrixInverse),i.set(Dn.x,Dn.y).multiplyScalar(-e/Dn.z)}getViewSize(e,t){return this.getViewBounds(e,Mu,Su),t.subVectors(Su,Mu)}setViewOffset(e,t,i,n,r,s){this.aspect=e/t,this.view===null&&(this.view={enabled:!0,fullWidth:1,fullHeight:1,offsetX:0,offsetY:0,width:1,height:1}),this.view.enabled=!0,this.view.fullWidth=e,this.view.fullHeight=t,this.view.offsetX=i,this.view.offsetY=n,this.view.width=r,this.view.height=s,this.updateProjectionMatrix()}clearViewOffset(){this.view!==null&&(this.view.enabled=!1),this.updateProjectionMatrix()}updateProjectionMatrix(){let e=this.near,t=e*Math.tan(.5*Ba*this.fov)/this.zoom,i=2*t,n=this.aspect*i,r=-.5*n,s=this.view;if(this.view!==null&&this.view.enabled){let l=s.fullWidth,c=s.fullHeight;r+=s.offsetX*n/l,t-=s.offsetY*i/c,n*=s.width/l,i*=s.height/c}let o=this.filmOffset;o!==0&&(r+=e*o/this.getFilmWidth()),this.projectionMatrix.makePerspective(r,r+n,t,t-i,e,this.far,this.coordinateSystem),this.projectionMatrixInverse.copy(this.projectionMatrix).invert()}toJSON(e){let t=super.toJSON(e);return t.object.fov=this.fov,t.object.zoom=this.zoom,t.object.near=this.near,t.object.far=this.far,t.object.focus=this.focus,t.object.aspect=this.aspect,this.view!==null&&(t.object.view=Object.assign({},this.view)),t.object.filmGauge=this.filmGauge,t.object.filmOffset=this.filmOffset,t}},Pa=-90,Rc=class extends jt{constructor(e,t,i){super(),this.type="CubeCamera",this.renderTarget=i,this.coordinateSystem=null,this.activeMipmapLevel=0;let n=new ni(Pa,1,e,t);n.layers=this.layers,this.add(n);let r=new ni(Pa,1,e,t);r.layers=this.layers,this.add(r);let s=new ni(Pa,1,e,t);s.layers=this.layers,this.add(s);let o=new ni(Pa,1,e,t);o.layers=this.layers,this.add(o);let l=new ni(Pa,1,e,t);l.layers=this.layers,this.add(l);let c=new ni(Pa,1,e,t);c.layers=this.layers,this.add(c)}updateCoordinateSystem(){let e=this.coordinateSystem,t=this.children.concat(),[i,n,r,s,o,l]=t;for(let c of t)this.remove(c);if(e===Xa)i.up.set(0,1,0),i.lookAt(1,0,0),n.up.set(0,1,0),n.lookAt(-1,0,0),r.up.set(0,0,-1),r.lookAt(0,1,0),s.up.set(0,0,1),s.lookAt(0,-1,0),o.up.set(0,1,0),o.lookAt(0,0,1),l.up.set(0,1,0),l.lookAt(0,0,-1);else{if(e!==so)throw new Error("THREE.CubeCamera.updateCoordinateSystem(): Invalid coordinate system: "+e);i.up.set(0,-1,0),i.lookAt(-1,0,0),n.up.set(0,-1,0),n.lookAt(1,0,0),r.up.set(0,0,1),r.lookAt(0,1,0),s.up.set(0,0,-1),s.lookAt(0,-1,0),o.up.set(0,-1,0),o.lookAt(0,0,1),l.up.set(0,-1,0),l.lookAt(0,0,-1)}for(let c of t)this.add(c),c.updateMatrixWorld()}update(e,t){this.parent===null&&this.updateMatrixWorld();let{renderTarget:i,activeMipmapLevel:n}=this;this.coordinateSystem!==e.coordinateSystem&&(this.coordinateSystem=e.coordinateSystem,this.updateCoordinateSystem());let[r,s,o,l,c,h]=this.children,u=e.getRenderTarget(),d=e.getActiveCubeFace(),p=e.getActiveMipmapLevel(),m=e.xr.enabled;e.xr.enabled=!1;let x=i.texture.generateMipmaps;i.texture.generateMipmaps=!1,e.setRenderTarget(i,0,n),e.render(t,r),e.setRenderTarget(i,1,n),e.render(t,s),e.setRenderTarget(i,2,n),e.render(t,o),e.setRenderTarget(i,3,n),e.render(t,l),e.setRenderTarget(i,4,n),e.render(t,c),i.texture.generateMipmaps=x,e.setRenderTarget(i,5,n),e.render(t,h),e.setRenderTarget(u,d,p),e.xr.enabled=m,i.texture.needsPMREMUpdate=!0}},po=class extends pi{constructor(e,t,i,n,r,s,o,l,c,h){super(e=e!==void 0?e:[],t=t!==void 0?t:Ha,i,n,r,s,o,l,c,h),this.isCubeTexture=!0,this.flipY=!1}get images(){return this.image}set images(e){this.image=e}},Cc=class extends Vi{constructor(e=1,t={}){super(e,e,t),this.isWebGLCubeRenderTarget=!0;let i={width:e,height:e,depth:1},n=[i,i,i,i,i,i];this.texture=new po(n,t.mapping,t.wrapS,t.wrapT,t.magFilter,t.minFilter,t.format,t.type,t.anisotropy,t.colorSpace),this.texture.isRenderTargetTexture=!0,this.texture.generateMipmaps=t.generateMipmaps!==void 0&&t.generateMipmaps,this.texture.minFilter=t.minFilter!==void 0?t.minFilter:Oi}fromEquirectangularTexture(e,t){this.texture.type=t.type,this.texture.colorSpace=t.colorSpace,this.texture.generateMipmaps=t.generateMipmaps,this.texture.minFilter=t.minFilter,this.texture.magFilter=t.magFilter;let i={uniforms:{tEquirect:{value:null}},vertexShader:`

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
			`},n=new lt(5,5,5),r=new Kt({name:"CubemapFromEquirect",uniforms:Ja(i.uniforms),vertexShader:i.vertexShader,fragmentShader:i.fragmentShader,side:1,blending:0});r.uniforms.tEquirect.value=t;let s=new Ue(n,r),o=t.minFilter;return t.minFilter===Fa&&(t.minFilter=Oi),new Rc(1,10,this).update(e,s),t.minFilter=o,s.geometry.dispose(),s.material.dispose(),this}clear(e,t,i,n){let r=e.getRenderTarget();for(let s=0;s<6;s++)e.setRenderTarget(this,s),e.clear(t,i,n);e.setRenderTarget(r)}},Cl=new R,wf=new R,Ef=new Qe,gn=class{constructor(e=new R(1,0,0),t=0){this.isPlane=!0,this.normal=e,this.constant=t}set(e,t){return this.normal.copy(e),this.constant=t,this}setComponents(e,t,i,n){return this.normal.set(e,t,i),this.constant=n,this}setFromNormalAndCoplanarPoint(e,t){return this.normal.copy(e),this.constant=-t.dot(this.normal),this}setFromCoplanarPoints(e,t,i){let n=Cl.subVectors(i,t).cross(wf.subVectors(e,t)).normalize();return this.setFromNormalAndCoplanarPoint(n,e),this}copy(e){return this.normal.copy(e.normal),this.constant=e.constant,this}normalize(){let e=1/this.normal.length();return this.normal.multiplyScalar(e),this.constant*=e,this}negate(){return this.constant*=-1,this.normal.negate(),this}distanceToPoint(e){return this.normal.dot(e)+this.constant}distanceToSphere(e){return this.distanceToPoint(e.center)-e.radius}projectPoint(e,t){return t.copy(e).addScaledVector(this.normal,-this.distanceToPoint(e))}intersectLine(e,t){let i=e.delta(Cl),n=this.normal.dot(i);if(n===0)return this.distanceToPoint(e.start)===0?t.copy(e.start):null;let r=-(e.start.dot(this.normal)+this.constant)/n;return r<0||r>1?null:t.copy(e.start).addScaledVector(i,r)}intersectsLine(e){let t=this.distanceToPoint(e.start),i=this.distanceToPoint(e.end);return t<0&&i>0||i<0&&t>0}intersectsBox(e){return e.intersectsPlane(this)}intersectsSphere(e){return e.intersectsPlane(this)}coplanarPoint(e){return e.copy(this.normal).multiplyScalar(-this.constant)}applyMatrix4(e,t){let i=t||Ef.getNormalMatrix(e),n=this.coplanarPoint(Cl).applyMatrix4(e),r=this.normal.applyMatrix3(i).normalize();return this.constant=-n.dot(r),this}translate(e){return this.constant-=e.dot(this.normal),this}equals(e){return e.normal.equals(this.normal)&&e.constant===this.constant}clone(){return new this.constructor().copy(this)}},Kn=new _i,Us=new R,$a=class{constructor(e=new gn,t=new gn,i=new gn,n=new gn,r=new gn,s=new gn){this.planes=[e,t,i,n,r,s]}set(e,t,i,n,r,s){let o=this.planes;return o[0].copy(e),o[1].copy(t),o[2].copy(i),o[3].copy(n),o[4].copy(r),o[5].copy(s),this}copy(e){let t=this.planes;for(let i=0;i<6;i++)t[i].copy(e.planes[i]);return this}setFromProjectionMatrix(e,t=2e3){let i=this.planes,n=e.elements,r=n[0],s=n[1],o=n[2],l=n[3],c=n[4],h=n[5],u=n[6],d=n[7],p=n[8],m=n[9],x=n[10],f=n[11],v=n[12],g=n[13],b=n[14],y=n[15];if(i[0].setComponents(l-r,d-c,f-p,y-v).normalize(),i[1].setComponents(l+r,d+c,f+p,y+v).normalize(),i[2].setComponents(l+s,d+h,f+m,y+g).normalize(),i[3].setComponents(l-s,d-h,f-m,y-g).normalize(),i[4].setComponents(l-o,d-u,f-x,y-b).normalize(),t===Xa)i[5].setComponents(l+o,d+u,f+x,y+b).normalize();else{if(t!==so)throw new Error("THREE.Frustum.setFromProjectionMatrix(): Invalid coordinate system: "+t);i[5].setComponents(o,u,x,b).normalize()}return this}intersectsObject(e){if(e.boundingSphere!==void 0)e.boundingSphere===null&&e.computeBoundingSphere(),Kn.copy(e.boundingSphere).applyMatrix4(e.matrixWorld);else{let t=e.geometry;t.boundingSphere===null&&t.computeBoundingSphere(),Kn.copy(t.boundingSphere).applyMatrix4(e.matrixWorld)}return this.intersectsSphere(Kn)}intersectsSprite(e){return Kn.center.set(0,0,0),Kn.radius=.7071067811865476,Kn.applyMatrix4(e.matrixWorld),this.intersectsSphere(Kn)}intersectsSphere(e){let t=this.planes,i=e.center,n=-e.radius;for(let r=0;r<6;r++)if(t[r].distanceToPoint(i)<n)return!1;return!0}intersectsBox(e){let t=this.planes;for(let i=0;i<6;i++){let n=t[i];if(Us.x=n.normal.x>0?e.max.x:e.min.x,Us.y=n.normal.y>0?e.max.y:e.min.y,Us.z=n.normal.z>0?e.max.z:e.min.z,n.distanceToPoint(Us)<0)return!1}return!0}containsPoint(e){let t=this.planes;for(let i=0;i<6;i++)if(t[i].distanceToPoint(e)<0)return!1;return!0}clone(){return new this.constructor().copy(this)}};function Pd(){let a=null,e=!1,t=null,i=null;function n(r,s){t(r,s),i=a.requestAnimationFrame(n)}return{start:function(){e!==!0&&t!==null&&(i=a.requestAnimationFrame(n),e=!0)},stop:function(){a.cancelAnimationFrame(i),e=!1},setAnimationLoop:function(r){t=r},setContext:function(r){a=r}}}function Af(a){let e=new WeakMap;return{get:function(t){return t.isInterleavedBufferAttribute&&(t=t.data),e.get(t)},remove:function(t){t.isInterleavedBufferAttribute&&(t=t.data);let i=e.get(t);i&&(a.deleteBuffer(i.buffer),e.delete(t))},update:function(t,i){if(t.isInterleavedBufferAttribute&&(t=t.data),t.isGLBufferAttribute){let r=e.get(t);return void((!r||r.version<t.version)&&e.set(t,{buffer:t.buffer,type:t.type,bytesPerElement:t.elementSize,version:t.version}))}let n=e.get(t);if(n===void 0)e.set(t,(function(r,s){let o=r.array,l=r.usage,c=o.byteLength,h=a.createBuffer(),u;if(a.bindBuffer(s,h),a.bufferData(s,o,l),r.onUploadCallback(),o instanceof Float32Array)u=a.FLOAT;else if(o instanceof Uint16Array)u=r.isFloat16BufferAttribute?a.HALF_FLOAT:a.UNSIGNED_SHORT;else if(o instanceof Int16Array)u=a.SHORT;else if(o instanceof Uint32Array)u=a.UNSIGNED_INT;else if(o instanceof Int32Array)u=a.INT;else if(o instanceof Int8Array)u=a.BYTE;else if(o instanceof Uint8Array)u=a.UNSIGNED_BYTE;else{if(!(o instanceof Uint8ClampedArray))throw new Error("THREE.WebGLAttributes: Unsupported buffer data format: "+o);u=a.UNSIGNED_BYTE}return{buffer:h,type:u,bytesPerElement:o.BYTES_PER_ELEMENT,version:r.version,size:c}})(t,i));else if(n.version<t.version){if(n.size!==t.array.byteLength)throw new Error("THREE.WebGLAttributes: The size of the buffer attribute's array buffer does not match the original size. Resizing buffer attributes is not supported.");(function(r,s,o){let l=s.array,c=s.updateRanges;if(a.bindBuffer(o,r),c.length===0)a.bufferSubData(o,0,l);else{c.sort(((u,d)=>u.start-d.start));let h=0;for(let u=1;u<c.length;u++){let d=c[h],p=c[u];p.start<=d.start+d.count+1?d.count=Math.max(d.count,p.start+p.count-d.start):(++h,c[h]=p)}c.length=h+1;for(let u=0,d=c.length;u<d;u++){let p=c[u];a.bufferSubData(o,p.start*l.BYTES_PER_ELEMENT,l,p.start,p.count)}s.clearUpdateRanges()}s.onUploadCallback()})(n.buffer,t,i),n.version=t.version}}}}var _t=class a extends at{constructor(e=1,t=1,i=1,n=1){super(),this.type="PlaneGeometry",this.parameters={width:e,height:t,widthSegments:i,heightSegments:n};let r=e/2,s=t/2,o=Math.floor(i),l=Math.floor(n),c=o+1,h=l+1,u=e/o,d=t/l,p=[],m=[],x=[],f=[];for(let v=0;v<h;v++){let g=v*d-s;for(let b=0;b<c;b++){let y=b*u-r;m.push(y,-g,0),x.push(0,0,1),f.push(b/o),f.push(1-v/l)}}for(let v=0;v<l;v++)for(let g=0;g<o;g++){let b=g+c*v,y=g+c*(v+1),w=g+1+c*(v+1),A=g+1+c*v;p.push(b,y,A),p.push(y,w,A)}this.setIndex(p),this.setAttribute("position",new De(m,3)),this.setAttribute("normal",new De(x,3)),this.setAttribute("uv",new De(f,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.width,e.height,e.widthSegments,e.heightSegments)}},Je={alphahash_fragment:`#ifdef USE_ALPHAHASH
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
}`},Re={common:{diffuse:{value:new he(16777215)},opacity:{value:1},map:{value:null},mapTransform:{value:new Qe},alphaMap:{value:null},alphaMapTransform:{value:new Qe},alphaTest:{value:0}},specularmap:{specularMap:{value:null},specularMapTransform:{value:new Qe}},envmap:{envMap:{value:null},envMapRotation:{value:new Qe},flipEnvMap:{value:-1},reflectivity:{value:1},ior:{value:1.5},refractionRatio:{value:.98}},aomap:{aoMap:{value:null},aoMapIntensity:{value:1},aoMapTransform:{value:new Qe}},lightmap:{lightMap:{value:null},lightMapIntensity:{value:1},lightMapTransform:{value:new Qe}},bumpmap:{bumpMap:{value:null},bumpMapTransform:{value:new Qe},bumpScale:{value:1}},normalmap:{normalMap:{value:null},normalMapTransform:{value:new Qe},normalScale:{value:new fe(1,1)}},displacementmap:{displacementMap:{value:null},displacementMapTransform:{value:new Qe},displacementScale:{value:1},displacementBias:{value:0}},emissivemap:{emissiveMap:{value:null},emissiveMapTransform:{value:new Qe}},metalnessmap:{metalnessMap:{value:null},metalnessMapTransform:{value:new Qe}},roughnessmap:{roughnessMap:{value:null},roughnessMapTransform:{value:new Qe}},gradientmap:{gradientMap:{value:null}},fog:{fogDensity:{value:25e-5},fogNear:{value:1},fogFar:{value:2e3},fogColor:{value:new he(16777215)}},lights:{ambientLightColor:{value:[]},lightProbe:{value:[]},directionalLights:{value:[],properties:{direction:{},color:{}}},directionalLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{}}},directionalShadowMap:{value:[]},directionalShadowMatrix:{value:[]},spotLights:{value:[],properties:{color:{},position:{},direction:{},distance:{},coneCos:{},penumbraCos:{},decay:{}}},spotLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{}}},spotLightMap:{value:[]},spotShadowMap:{value:[]},spotLightMatrix:{value:[]},pointLights:{value:[],properties:{color:{},position:{},decay:{},distance:{}}},pointLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{},shadowCameraNear:{},shadowCameraFar:{}}},pointShadowMap:{value:[]},pointShadowMatrix:{value:[]},hemisphereLights:{value:[],properties:{direction:{},skyColor:{},groundColor:{}}},rectAreaLights:{value:[],properties:{color:{},position:{},width:{},height:{}}},ltc_1:{value:null},ltc_2:{value:null}},points:{diffuse:{value:new he(16777215)},opacity:{value:1},size:{value:1},scale:{value:1},map:{value:null},alphaMap:{value:null},alphaMapTransform:{value:new Qe},alphaTest:{value:0},uvTransform:{value:new Qe}},sprite:{diffuse:{value:new he(16777215)},opacity:{value:1},center:{value:new fe(.5,.5)},rotation:{value:0},map:{value:null},mapTransform:{value:new Qe},alphaMap:{value:null},alphaMapTransform:{value:new Qe},alphaTest:{value:0}}},Ki={basic:{uniforms:di([Re.common,Re.specularmap,Re.envmap,Re.aomap,Re.lightmap,Re.fog]),vertexShader:Je.meshbasic_vert,fragmentShader:Je.meshbasic_frag},lambert:{uniforms:di([Re.common,Re.specularmap,Re.envmap,Re.aomap,Re.lightmap,Re.emissivemap,Re.bumpmap,Re.normalmap,Re.displacementmap,Re.fog,Re.lights,{emissive:{value:new he(0)}}]),vertexShader:Je.meshlambert_vert,fragmentShader:Je.meshlambert_frag},phong:{uniforms:di([Re.common,Re.specularmap,Re.envmap,Re.aomap,Re.lightmap,Re.emissivemap,Re.bumpmap,Re.normalmap,Re.displacementmap,Re.fog,Re.lights,{emissive:{value:new he(0)},specular:{value:new he(1118481)},shininess:{value:30}}]),vertexShader:Je.meshphong_vert,fragmentShader:Je.meshphong_frag},standard:{uniforms:di([Re.common,Re.envmap,Re.aomap,Re.lightmap,Re.emissivemap,Re.bumpmap,Re.normalmap,Re.displacementmap,Re.roughnessmap,Re.metalnessmap,Re.fog,Re.lights,{emissive:{value:new he(0)},roughness:{value:1},metalness:{value:0},envMapIntensity:{value:1}}]),vertexShader:Je.meshphysical_vert,fragmentShader:Je.meshphysical_frag},toon:{uniforms:di([Re.common,Re.aomap,Re.lightmap,Re.emissivemap,Re.bumpmap,Re.normalmap,Re.displacementmap,Re.gradientmap,Re.fog,Re.lights,{emissive:{value:new he(0)}}]),vertexShader:Je.meshtoon_vert,fragmentShader:Je.meshtoon_frag},matcap:{uniforms:di([Re.common,Re.bumpmap,Re.normalmap,Re.displacementmap,Re.fog,{matcap:{value:null}}]),vertexShader:Je.meshmatcap_vert,fragmentShader:Je.meshmatcap_frag},points:{uniforms:di([Re.points,Re.fog]),vertexShader:Je.points_vert,fragmentShader:Je.points_frag},dashed:{uniforms:di([Re.common,Re.fog,{scale:{value:1},dashSize:{value:1},totalSize:{value:2}}]),vertexShader:Je.linedashed_vert,fragmentShader:Je.linedashed_frag},depth:{uniforms:di([Re.common,Re.displacementmap]),vertexShader:Je.depth_vert,fragmentShader:Je.depth_frag},normal:{uniforms:di([Re.common,Re.bumpmap,Re.normalmap,Re.displacementmap,{opacity:{value:1}}]),vertexShader:Je.meshnormal_vert,fragmentShader:Je.meshnormal_frag},sprite:{uniforms:di([Re.sprite,Re.fog]),vertexShader:Je.sprite_vert,fragmentShader:Je.sprite_frag},background:{uniforms:{uvTransform:{value:new Qe},t2D:{value:null},backgroundIntensity:{value:1}},vertexShader:Je.background_vert,fragmentShader:Je.background_frag},backgroundCube:{uniforms:{envMap:{value:null},flipEnvMap:{value:-1},backgroundBlurriness:{value:0},backgroundIntensity:{value:1},backgroundRotation:{value:new Qe}},vertexShader:Je.backgroundCube_vert,fragmentShader:Je.backgroundCube_frag},cube:{uniforms:{tCube:{value:null},tFlip:{value:-1},opacity:{value:1}},vertexShader:Je.cube_vert,fragmentShader:Je.cube_frag},equirect:{uniforms:{tEquirect:{value:null}},vertexShader:Je.equirect_vert,fragmentShader:Je.equirect_frag},distanceRGBA:{uniforms:di([Re.common,Re.displacementmap,{referencePosition:{value:new R},nearDistance:{value:1},farDistance:{value:1e3}}]),vertexShader:Je.distanceRGBA_vert,fragmentShader:Je.distanceRGBA_frag},shadow:{uniforms:di([Re.lights,Re.fog,{color:{value:new he(0)},opacity:{value:1}}]),vertexShader:Je.shadow_vert,fragmentShader:Je.shadow_frag}};Ki.physical={uniforms:di([Ki.standard.uniforms,{clearcoat:{value:0},clearcoatMap:{value:null},clearcoatMapTransform:{value:new Qe},clearcoatNormalMap:{value:null},clearcoatNormalMapTransform:{value:new Qe},clearcoatNormalScale:{value:new fe(1,1)},clearcoatRoughness:{value:0},clearcoatRoughnessMap:{value:null},clearcoatRoughnessMapTransform:{value:new Qe},dispersion:{value:0},iridescence:{value:0},iridescenceMap:{value:null},iridescenceMapTransform:{value:new Qe},iridescenceIOR:{value:1.3},iridescenceThicknessMinimum:{value:100},iridescenceThicknessMaximum:{value:400},iridescenceThicknessMap:{value:null},iridescenceThicknessMapTransform:{value:new Qe},sheen:{value:0},sheenColor:{value:new he(0)},sheenColorMap:{value:null},sheenColorMapTransform:{value:new Qe},sheenRoughness:{value:1},sheenRoughnessMap:{value:null},sheenRoughnessMapTransform:{value:new Qe},transmission:{value:0},transmissionMap:{value:null},transmissionMapTransform:{value:new Qe},transmissionSamplerSize:{value:new fe},transmissionSamplerMap:{value:null},thickness:{value:0},thicknessMap:{value:null},thicknessMapTransform:{value:new Qe},attenuationDistance:{value:0},attenuationColor:{value:new he(0)},specularColor:{value:new he(1,1,1)},specularColorMap:{value:null},specularColorMapTransform:{value:new Qe},specularIntensity:{value:1},specularIntensityMap:{value:null},specularIntensityMapTransform:{value:new Qe},anisotropyVector:{value:new fe},anisotropyMap:{value:null},anisotropyMapTransform:{value:new Qe}}]),vertexShader:Je.meshphysical_vert,fragmentShader:Je.meshphysical_frag};var Ns={r:0,b:0,g:0},Jn=new Mi,Rf=new $e;function Cf(a,e,t,i,n,r,s){let o=new he(0),l,c,h=r===!0?0:1,u=null,d=0,p=null;function m(f){let v=f.isScene===!0?f.background:null;return v&&v.isTexture&&(v=(f.backgroundBlurriness>0?t:e).get(v)),v}function x(f,v){f.getRGB(Ns,Cd(a)),i.buffers.color.setClear(Ns.r,Ns.g,Ns.b,v,s)}return{getClearColor:function(){return o},setClearColor:function(f,v=1){o.set(f),h=v,x(o,h)},getClearAlpha:function(){return h},setClearAlpha:function(f){h=f,x(o,h)},render:function(f){let v=!1,g=m(f);g===null?x(o,h):g&&g.isColor&&(x(g,1),v=!0);let b=a.xr.getEnvironmentBlendMode();b==="additive"?i.buffers.color.setClear(0,0,0,1,s):b==="alpha-blend"&&i.buffers.color.setClear(0,0,0,0,s),(a.autoClear||v)&&(i.buffers.depth.setTest(!0),i.buffers.depth.setMask(!0),i.buffers.color.setMask(!0),a.clear(a.autoClearColor,a.autoClearDepth,a.autoClearStencil))},addToRenderList:function(f,v){let g=m(v);g&&(g.isCubeTexture||g.mapping===No)?(c===void 0&&(c=new Ue(new lt(1,1,1),new Kt({name:"BackgroundCubeMaterial",uniforms:Ja(Ki.backgroundCube.uniforms),vertexShader:Ki.backgroundCube.vertexShader,fragmentShader:Ki.backgroundCube.fragmentShader,side:1,depthTest:!1,depthWrite:!1,fog:!1})),c.geometry.deleteAttribute("normal"),c.geometry.deleteAttribute("uv"),c.onBeforeRender=function(b,y,w){this.matrixWorld.copyPosition(w.matrixWorld)},Object.defineProperty(c.material,"envMap",{get:function(){return this.uniforms.envMap.value}}),n.update(c)),Jn.copy(v.backgroundRotation),Jn.x*=-1,Jn.y*=-1,Jn.z*=-1,g.isCubeTexture&&g.isRenderTargetTexture===!1&&(Jn.y*=-1,Jn.z*=-1),c.material.uniforms.envMap.value=g,c.material.uniforms.flipEnvMap.value=g.isCubeTexture&&g.isRenderTargetTexture===!1?-1:1,c.material.uniforms.backgroundBlurriness.value=v.backgroundBlurriness,c.material.uniforms.backgroundIntensity.value=v.backgroundIntensity,c.material.uniforms.backgroundRotation.value.setFromMatrix4(Rf.makeRotationFromEuler(Jn)),c.material.toneMapped=mt.getTransfer(g.colorSpace)!==St,u===g&&d===g.version&&p===a.toneMapping||(c.material.needsUpdate=!0,u=g,d=g.version,p=a.toneMapping),c.layers.enableAll(),f.unshift(c,c.geometry,c.material,0,0,null)):g&&g.isTexture&&(l===void 0&&(l=new Ue(new _t(2,2),new Kt({name:"BackgroundMaterial",uniforms:Ja(Ki.background.uniforms),vertexShader:Ki.background.vertexShader,fragmentShader:Ki.background.fragmentShader,side:0,depthTest:!1,depthWrite:!1,fog:!1})),l.geometry.deleteAttribute("normal"),Object.defineProperty(l.material,"map",{get:function(){return this.uniforms.t2D.value}}),n.update(l)),l.material.uniforms.t2D.value=g,l.material.uniforms.backgroundIntensity.value=v.backgroundIntensity,l.material.toneMapped=mt.getTransfer(g.colorSpace)!==St,g.matrixAutoUpdate===!0&&g.updateMatrix(),l.material.uniforms.uvTransform.value.copy(g.matrix),u===g&&d===g.version&&p===a.toneMapping||(l.material.needsUpdate=!0,u=g,d=g.version,p=a.toneMapping),l.layers.enableAll(),f.unshift(l,l.geometry,l.material,0,0,null))}}}function Pf(a,e){let t=a.getParameter(a.MAX_VERTEX_ATTRIBS),i={},n=c(null),r=n,s=!1;function o(v){return a.bindVertexArray(v)}function l(v){return a.deleteVertexArray(v)}function c(v){let g=[],b=[],y=[];for(let w=0;w<t;w++)g[w]=0,b[w]=0,y[w]=0;return{geometry:null,program:null,wireframe:!1,newAttributes:g,enabledAttributes:b,attributeDivisors:y,object:v,attributes:{},index:null}}function h(){let v=r.newAttributes;for(let g=0,b=v.length;g<b;g++)v[g]=0}function u(v){d(v,0)}function d(v,g){let b=r.newAttributes,y=r.enabledAttributes,w=r.attributeDivisors;b[v]=1,y[v]===0&&(a.enableVertexAttribArray(v),y[v]=1),w[v]!==g&&(a.vertexAttribDivisor(v,g),w[v]=g)}function p(){let v=r.newAttributes,g=r.enabledAttributes;for(let b=0,y=g.length;b<y;b++)g[b]!==v[b]&&(a.disableVertexAttribArray(b),g[b]=0)}function m(v,g,b,y,w,A,D){D===!0?a.vertexAttribIPointer(v,g,b,w,A):a.vertexAttribPointer(v,g,b,y,w,A)}function x(){f(),s=!0,r!==n&&(r=n,o(r.object))}function f(){n.geometry=null,n.program=null,n.wireframe=!1}return{setup:function(v,g,b,y,w){let A=!1,D=(function(z,F,O){let G=O.wireframe===!0,B=i[z.id];B===void 0&&(B={},i[z.id]=B);let Z=B[F.id];Z===void 0&&(Z={},B[F.id]=Z);let j=Z[G];return j===void 0&&(j=c(a.createVertexArray()),Z[G]=j),j})(y,b,g);r!==D&&(r=D,o(r.object)),A=(function(z,F,O,G){let B=r.attributes,Z=F.attributes,j=0,q=O.getAttributes();for(let W in q)if(q[W].location>=0){let re=B[W],ne=Z[W];if(ne===void 0&&(W==="instanceMatrix"&&z.instanceMatrix&&(ne=z.instanceMatrix),W==="instanceColor"&&z.instanceColor&&(ne=z.instanceColor)),re===void 0||re.attribute!==ne||ne&&re.data!==ne.data)return!0;j++}return r.attributesNum!==j||r.index!==G})(v,y,b,w),A&&(function(z,F,O,G){let B={},Z=F.attributes,j=0,q=O.getAttributes();for(let W in q)if(q[W].location>=0){let re=Z[W];re===void 0&&(W==="instanceMatrix"&&z.instanceMatrix&&(re=z.instanceMatrix),W==="instanceColor"&&z.instanceColor&&(re=z.instanceColor));let ne={};ne.attribute=re,re&&re.data&&(ne.data=re.data),B[W]=ne,j++}r.attributes=B,r.attributesNum=j,r.index=G})(v,y,b,w),w!==null&&e.update(w,a.ELEMENT_ARRAY_BUFFER),(A||s)&&(s=!1,(function(z,F,O,G){h();let B=G.attributes,Z=O.getAttributes(),j=F.defaultAttributeValues;for(let q in Z){let W=Z[q];if(W.location>=0){let re=B[q];if(re===void 0&&(q==="instanceMatrix"&&z.instanceMatrix&&(re=z.instanceMatrix),q==="instanceColor"&&z.instanceColor&&(re=z.instanceColor)),re!==void 0){let ne=re.normalized,ge=re.itemSize,Ee=e.get(re);if(Ee===void 0)continue;let ae=Ee.buffer,X=Ee.type,xe=Ee.bytesPerElement,ie=X===a.INT||X===a.UNSIGNED_INT||re.gpuType===gh;if(re.isInterleavedBufferAttribute){let ue=re.data,E=ue.stride,S=re.offset;if(ue.isInstancedInterleavedBuffer){for(let U=0;U<W.locationSize;U++)d(W.location+U,ue.meshPerAttribute);z.isInstancedMesh!==!0&&G._maxInstanceCount===void 0&&(G._maxInstanceCount=ue.meshPerAttribute*ue.count)}else for(let U=0;U<W.locationSize;U++)u(W.location+U);a.bindBuffer(a.ARRAY_BUFFER,ae);for(let U=0;U<W.locationSize;U++)m(W.location+U,ge/W.locationSize,X,ne,E*xe,(S+ge/W.locationSize*U)*xe,ie)}else{if(re.isInstancedBufferAttribute){for(let ue=0;ue<W.locationSize;ue++)d(W.location+ue,re.meshPerAttribute);z.isInstancedMesh!==!0&&G._maxInstanceCount===void 0&&(G._maxInstanceCount=re.meshPerAttribute*re.count)}else for(let ue=0;ue<W.locationSize;ue++)u(W.location+ue);a.bindBuffer(a.ARRAY_BUFFER,ae);for(let ue=0;ue<W.locationSize;ue++)m(W.location+ue,ge/W.locationSize,X,ne,ge*xe,ge/W.locationSize*ue*xe,ie)}}else if(j!==void 0){let ne=j[q];if(ne!==void 0)switch(ne.length){case 2:a.vertexAttrib2fv(W.location,ne);break;case 3:a.vertexAttrib3fv(W.location,ne);break;case 4:a.vertexAttrib4fv(W.location,ne);break;default:a.vertexAttrib1fv(W.location,ne)}}}}p()})(v,g,b,y),w!==null&&a.bindBuffer(a.ELEMENT_ARRAY_BUFFER,e.get(w).buffer))},reset:x,resetDefaultState:f,dispose:function(){x();for(let v in i){let g=i[v];for(let b in g){let y=g[b];for(let w in y)l(y[w].object),delete y[w];delete g[b]}delete i[v]}},releaseStatesOfGeometry:function(v){if(i[v.id]===void 0)return;let g=i[v.id];for(let b in g){let y=g[b];for(let w in y)l(y[w].object),delete y[w];delete g[b]}delete i[v.id]},releaseStatesOfProgram:function(v){for(let g in i){let b=i[g];if(b[v.id]===void 0)continue;let y=b[v.id];for(let w in y)l(y[w].object),delete y[w];delete b[v.id]}},initAttributes:h,enableAttribute:u,disableUnusedAttributes:p}}function kf(a,e,t){let i;function n(r,s,o){o!==0&&(a.drawArraysInstanced(i,r,s,o),t.update(s,i,o))}this.setMode=function(r){i=r},this.render=function(r,s){a.drawArrays(i,r,s),t.update(s,i,1)},this.renderInstances=n,this.renderMultiDraw=function(r,s,o){if(o===0)return;e.get("WEBGL_multi_draw").multiDrawArraysWEBGL(i,r,0,s,0,o);let l=0;for(let c=0;c<o;c++)l+=s[c];t.update(l,i,1)},this.renderMultiDrawInstances=function(r,s,o,l){if(o===0)return;let c=e.get("WEBGL_multi_draw");if(c===null)for(let h=0;h<r.length;h++)n(r[h],s[h],l[h]);else{c.multiDrawArraysInstancedWEBGL(i,r,0,s,0,l,0,o);let h=0;for(let u=0;u<o;u++)h+=s[u]*l[u];t.update(h,i,1)}}}function Lf(a,e,t,i){let n;function r(d){if(d==="highp"){if(a.getShaderPrecisionFormat(a.VERTEX_SHADER,a.HIGH_FLOAT).precision>0&&a.getShaderPrecisionFormat(a.FRAGMENT_SHADER,a.HIGH_FLOAT).precision>0)return"highp";d="mediump"}return d==="mediump"&&a.getShaderPrecisionFormat(a.VERTEX_SHADER,a.MEDIUM_FLOAT).precision>0&&a.getShaderPrecisionFormat(a.FRAGMENT_SHADER,a.MEDIUM_FLOAT).precision>0?"mediump":"lowp"}let s=t.precision!==void 0?t.precision:"highp",o=r(s);o!==s&&(console.warn("THREE.WebGLRenderer:",s,"not supported, using",o,"instead."),s=o);let l=t.logarithmicDepthBuffer===!0,c=t.reverseDepthBuffer===!0&&e.has("EXT_clip_control"),h=a.getParameter(a.MAX_TEXTURE_IMAGE_UNITS),u=a.getParameter(a.MAX_VERTEX_TEXTURE_IMAGE_UNITS);return{isWebGL2:!0,getMaxAnisotropy:function(){if(n!==void 0)return n;if(e.has("EXT_texture_filter_anisotropic")===!0){let d=e.get("EXT_texture_filter_anisotropic");n=a.getParameter(d.MAX_TEXTURE_MAX_ANISOTROPY_EXT)}else n=0;return n},getMaxPrecision:r,textureFormatReadable:function(d){return d===$i||i.convert(d)===a.getParameter(a.IMPLEMENTATION_COLOR_READ_FORMAT)},textureTypeReadable:function(d){let p=d===pa&&(e.has("EXT_color_buffer_half_float")||e.has("EXT_color_buffer_float"));return!(d!==Nn&&i.convert(d)!==a.getParameter(a.IMPLEMENTATION_COLOR_READ_TYPE)&&d!==Ji&&!p)},precision:s,logarithmicDepthBuffer:l,reverseDepthBuffer:c,maxTextures:h,maxVertexTextures:u,maxTextureSize:a.getParameter(a.MAX_TEXTURE_SIZE),maxCubemapSize:a.getParameter(a.MAX_CUBE_MAP_TEXTURE_SIZE),maxAttributes:a.getParameter(a.MAX_VERTEX_ATTRIBS),maxVertexUniforms:a.getParameter(a.MAX_VERTEX_UNIFORM_VECTORS),maxVaryings:a.getParameter(a.MAX_VARYING_VECTORS),maxFragmentUniforms:a.getParameter(a.MAX_FRAGMENT_UNIFORM_VECTORS),vertexTextures:u>0,maxSamples:a.getParameter(a.MAX_SAMPLES)}}function If(a){let e=this,t=null,i=0,n=!1,r=!1,s=new gn,o=new Qe,l={value:null,needsUpdate:!1};function c(h,u,d,p){let m=h!==null?h.length:0,x=null;if(m!==0){if(x=l.value,p!==!0||x===null){let f=d+4*m,v=u.matrixWorldInverse;o.getNormalMatrix(v),(x===null||x.length<f)&&(x=new Float32Array(f));for(let g=0,b=d;g!==m;++g,b+=4)s.copy(h[g]).applyMatrix4(v,o),s.normal.toArray(x,b),x[b+3]=s.constant}l.value=x,l.needsUpdate=!0}return e.numPlanes=m,e.numIntersection=0,x}this.uniform=l,this.numPlanes=0,this.numIntersection=0,this.init=function(h,u){let d=h.length!==0||u||i!==0||n;return n=u,i=h.length,d},this.beginShadows=function(){r=!0,c(null)},this.endShadows=function(){r=!1},this.setGlobalState=function(h,u){t=c(h,u,0)},this.setState=function(h,u,d){let p=h.clippingPlanes,m=h.clipIntersection,x=h.clipShadows,f=a.get(h);if(!n||p===null||p.length===0||r&&!x)r?c(null):(function(){l.value!==t&&(l.value=t,l.needsUpdate=i>0),e.numPlanes=i,e.numIntersection=0})();else{let v=r?0:i,g=4*v,b=f.clippingState||null;l.value=b,b=c(p,u,g,d);for(let y=0;y!==g;++y)b[y]=t[y];f.clippingState=b,this.numIntersection=m?this.numPlanes:0,this.numPlanes+=v}}}function Df(a){let e=new WeakMap;function t(n,r){return r===Xl?n.mapping=Ha:r===Yl&&(n.mapping=qa),n}function i(n){let r=n.target;r.removeEventListener("dispose",i);let s=e.get(r);s!==void 0&&(e.delete(r),s.dispose())}return{get:function(n){if(n&&n.isTexture){let r=n.mapping;if(r===Xl||r===Yl){if(e.has(n))return t(e.get(n).texture,n.mapping);{let s=n.image;if(s&&s.height>0){let o=new Cc(s.height);return o.fromEquirectangularTexture(a,n),e.set(n,o),n.addEventListener("dispose",i),t(o.texture,n.mapping)}return null}}}return n},dispose:function(){e=new WeakMap}}}var Za=class extends Hr{constructor(e=-1,t=1,i=1,n=-1,r=.1,s=2e3){super(),this.isOrthographicCamera=!0,this.type="OrthographicCamera",this.zoom=1,this.view=null,this.left=e,this.right=t,this.top=i,this.bottom=n,this.near=r,this.far=s,this.updateProjectionMatrix()}copy(e,t){return super.copy(e,t),this.left=e.left,this.right=e.right,this.top=e.top,this.bottom=e.bottom,this.near=e.near,this.far=e.far,this.zoom=e.zoom,this.view=e.view===null?null:Object.assign({},e.view),this}setViewOffset(e,t,i,n,r,s){this.view===null&&(this.view={enabled:!0,fullWidth:1,fullHeight:1,offsetX:0,offsetY:0,width:1,height:1}),this.view.enabled=!0,this.view.fullWidth=e,this.view.fullHeight=t,this.view.offsetX=i,this.view.offsetY=n,this.view.width=r,this.view.height=s,this.updateProjectionMatrix()}clearViewOffset(){this.view!==null&&(this.view.enabled=!1),this.updateProjectionMatrix()}updateProjectionMatrix(){let e=(this.right-this.left)/(2*this.zoom),t=(this.top-this.bottom)/(2*this.zoom),i=(this.right+this.left)/2,n=(this.top+this.bottom)/2,r=i-e,s=i+e,o=n+t,l=n-t;if(this.view!==null&&this.view.enabled){let c=(this.right-this.left)/this.view.fullWidth/this.zoom,h=(this.top-this.bottom)/this.view.fullHeight/this.zoom;r+=c*this.view.offsetX,s=r+c*this.view.width,o-=h*this.view.offsetY,l=o-h*this.view.height}this.projectionMatrix.makeOrthographic(r,s,o,l,this.near,this.far,this.coordinateSystem),this.projectionMatrixInverse.copy(this.projectionMatrix).invert()}toJSON(e){let t=super.toJSON(e);return t.object.zoom=this.zoom,t.object.left=this.left,t.object.right=this.right,t.object.top=this.top,t.object.bottom=this.bottom,t.object.near=this.near,t.object.far=this.far,this.view!==null&&(t.object.view=Object.assign({},this.view)),t}},Tu=[.125,.215,.35,.446,.526,.582],wr=20,Pl=new Za,wu=new he,kl=null,Ll=0,Il=0,Dl=!1,Zn=(1+Math.sqrt(5))/2,ka=1/Zn,Eu=[new R(-Zn,ka,0),new R(Zn,ka,0),new R(-ka,0,Zn),new R(ka,0,Zn),new R(0,Zn,-ka),new R(0,Zn,ka),new R(-1,1,-1),new R(1,1,-1),new R(-1,1,1),new R(1,1,1)],Fn=class{constructor(e){this._renderer=e,this._pingPongRenderTarget=null,this._lodMax=0,this._cubeSize=0,this._lodPlanes=[],this._sizeLods=[],this._sigmas=[],this._blurMaterial=null,this._cubemapMaterial=null,this._equirectMaterial=null,this._compileMaterial(this._blurMaterial)}fromScene(e,t=0,i=.1,n=100){kl=this._renderer.getRenderTarget(),Ll=this._renderer.getActiveCubeFace(),Il=this._renderer.getActiveMipmapLevel(),Dl=this._renderer.xr.enabled,this._renderer.xr.enabled=!1,this._setSize(256);let r=this._allocateTargets();return r.depthBuffer=!0,this._sceneToCubeUV(e,i,n,r),t>0&&this._blur(r,0,0,t),this._applyPMREM(r),this._cleanup(r),r}fromEquirectangular(e,t=null){return this._fromTexture(e,t)}fromCubemap(e,t=null){return this._fromTexture(e,t)}compileCubemapShader(){this._cubemapMaterial===null&&(this._cubemapMaterial=Cu(),this._compileMaterial(this._cubemapMaterial))}compileEquirectangularShader(){this._equirectMaterial===null&&(this._equirectMaterial=Ru(),this._compileMaterial(this._equirectMaterial))}dispose(){this._dispose(),this._cubemapMaterial!==null&&this._cubemapMaterial.dispose(),this._equirectMaterial!==null&&this._equirectMaterial.dispose()}_setSize(e){this._lodMax=Math.floor(Math.log2(e)),this._cubeSize=Math.pow(2,this._lodMax)}_dispose(){this._blurMaterial!==null&&this._blurMaterial.dispose(),this._pingPongRenderTarget!==null&&this._pingPongRenderTarget.dispose();for(let e=0;e<this._lodPlanes.length;e++)this._lodPlanes[e].dispose()}_cleanup(e){this._renderer.setRenderTarget(kl,Ll,Il),this._renderer.xr.enabled=Dl,e.scissorTest=!1,zs(e,0,0,e.width,e.height)}_fromTexture(e,t){e.mapping===Ha||e.mapping===qa?this._setSize(e.image.length===0?16:e.image[0].width||e.image[0].image.width):this._setSize(e.image.width/4),kl=this._renderer.getRenderTarget(),Ll=this._renderer.getActiveCubeFace(),Il=this._renderer.getActiveMipmapLevel(),Dl=this._renderer.xr.enabled,this._renderer.xr.enabled=!1;let i=t||this._allocateTargets();return this._textureToCubeUV(e,i),this._applyPMREM(i),this._cleanup(i),i}_allocateTargets(){let e=3*Math.max(this._cubeSize,112),t=4*this._cubeSize,i={magFilter:Oi,minFilter:Oi,generateMipmaps:!1,type:pa,format:$i,colorSpace:ar,depthBuffer:!1},n=Au(e,t,i);if(this._pingPongRenderTarget===null||this._pingPongRenderTarget.width!==e||this._pingPongRenderTarget.height!==t){this._pingPongRenderTarget!==null&&this._dispose(),this._pingPongRenderTarget=Au(e,t,i);let{_lodMax:r}=this;({sizeLods:this._sizeLods,lodPlanes:this._lodPlanes,sigmas:this._sigmas}=(function(s){let o=[],l=[],c=[],h=s,u=s-4+1+Tu.length;for(let d=0;d<u;d++){let p=Math.pow(2,h);l.push(p);let m=1/p;d>s-4?m=Tu[d-s+4-1]:d===0&&(m=0),c.push(m);let x=1/(p-2),f=-x,v=1+x,g=[f,f,v,f,v,v,f,f,v,v,f,v],b=6,y=6,w=3,A=2,D=1,z=new Float32Array(w*y*b),F=new Float32Array(A*y*b),O=new Float32Array(D*y*b);for(let B=0;B<b;B++){let Z=B%3*2/3-1,j=B>2?0:-1,q=[Z,j,0,Z+2/3,j,0,Z+2/3,j+1,0,Z,j,0,Z+2/3,j+1,0,Z,j+1,0];z.set(q,w*y*B),F.set(g,A*y*B);let W=[B,B,B,B,B,B];O.set(W,D*y*B)}let G=new at;G.setAttribute("position",new Tt(z,w)),G.setAttribute("uv",new Tt(F,A)),G.setAttribute("faceIndex",new Tt(O,D)),o.push(G),h>4&&h--}return{lodPlanes:o,sizeLods:l,sigmas:c}})(r)),this._blurMaterial=(function(s,o,l){let c=new Float32Array(wr),h=new R(0,1,0);return new Kt({name:"SphericalGaussianBlur",defines:{n:wr,CUBEUV_TEXEL_WIDTH:1/o,CUBEUV_TEXEL_HEIGHT:1/l,CUBEUV_MAX_MIP:`${s}.0`},uniforms:{envMap:{value:null},samples:{value:1},weights:{value:c},latitudinal:{value:!1},dTheta:{value:0},mipInt:{value:0},poleAxis:{value:h}},vertexShader:Sh(),fragmentShader:`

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
		`,blending:0,depthTest:!1,depthWrite:!1})})(r,e,t)}return n}_compileMaterial(e){let t=new Ue(this._lodPlanes[0],e);this._renderer.compile(t,Pl)}_sceneToCubeUV(e,t,i,n){let r=new ni(90,1,t,i),s=[1,-1,1,1,1,1],o=[1,1,1,-1,-1,-1],l=this._renderer,c=l.autoClear,h=l.toneMapping;l.getClearColor(wu),l.toneMapping=0,l.autoClear=!1;let u=new ft({name:"PMREM.Background",side:1,depthWrite:!1,depthTest:!1}),d=new Ue(new lt,u),p=!1,m=e.background;m?m.isColor&&(u.color.copy(m),e.background=null,p=!0):(u.color.copy(wu),p=!0);for(let x=0;x<6;x++){let f=x%3;f===0?(r.up.set(0,s[x],0),r.lookAt(o[x],0,0)):f===1?(r.up.set(0,0,s[x]),r.lookAt(0,o[x],0)):(r.up.set(0,s[x],0),r.lookAt(0,0,o[x]));let v=this._cubeSize;zs(n,f*v,x>2?v:0,v,v),l.setRenderTarget(n),p&&l.render(d,r),l.render(e,r)}d.geometry.dispose(),d.material.dispose(),l.toneMapping=h,l.autoClear=c,e.background=m}_textureToCubeUV(e,t){let i=this._renderer,n=e.mapping===Ha||e.mapping===qa;n?(this._cubemapMaterial===null&&(this._cubemapMaterial=Cu()),this._cubemapMaterial.uniforms.flipEnvMap.value=e.isRenderTargetTexture===!1?-1:1):this._equirectMaterial===null&&(this._equirectMaterial=Ru());let r=n?this._cubemapMaterial:this._equirectMaterial,s=new Ue(this._lodPlanes[0],r);r.uniforms.envMap.value=e;let o=this._cubeSize;zs(t,0,0,3*o,2*o),i.setRenderTarget(t),i.render(s,Pl)}_applyPMREM(e){let t=this._renderer,i=t.autoClear;t.autoClear=!1;let n=this._lodPlanes.length;for(let r=1;r<n;r++){let s=Math.sqrt(this._sigmas[r]*this._sigmas[r]-this._sigmas[r-1]*this._sigmas[r-1]),o=Eu[(n-r-1)%Eu.length];this._blur(e,r-1,r,s,o)}t.autoClear=i}_blur(e,t,i,n,r){let s=this._pingPongRenderTarget;this._halfBlur(e,s,t,i,n,"latitudinal",r),this._halfBlur(s,e,i,i,n,"longitudinal",r)}_halfBlur(e,t,i,n,r,s,o){let l=this._renderer,c=this._blurMaterial;s!=="latitudinal"&&s!=="longitudinal"&&console.error("blur direction must be either latitudinal or longitudinal!");let h=new Ue(this._lodPlanes[n],c),u=c.uniforms,d=this._sizeLods[i]-1,p=isFinite(r)?Math.PI/(2*d):2*Math.PI/39,m=r/p,x=isFinite(r)?1+Math.floor(3*m):wr;x>wr&&console.warn(`sigmaRadians, ${r}, is too large and will clip, as it requested ${x} samples when the maximum is set to 20`);let f=[],v=0;for(let y=0;y<wr;++y){let w=y/m,A=Math.exp(-w*w/2);f.push(A),y===0?v+=A:y<x&&(v+=2*A)}for(let y=0;y<f.length;y++)f[y]=f[y]/v;u.envMap.value=e.texture,u.samples.value=x,u.weights.value=f,u.latitudinal.value=s==="latitudinal",o&&(u.poleAxis.value=o);let{_lodMax:g}=this;u.dTheta.value=p,u.mipInt.value=g-i;let b=this._sizeLods[n];zs(t,3*b*(n>g-4?n-g+4:0),4*(this._cubeSize-b),3*b,2*b),l.setRenderTarget(t),l.render(h,Pl)}};function Au(a,e,t){let i=new Vi(a,e,t);return i.texture.mapping=No,i.texture.name="PMREM.cubeUv",i.scissorTest=!0,i}function zs(a,e,t,i,n){a.viewport.set(e,t,i,n),a.scissor.set(e,t,i,n)}function Ru(){return new Kt({name:"EquirectangularToCubeUV",uniforms:{envMap:{value:null}},vertexShader:Sh(),fragmentShader:`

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
		`,blending:0,depthTest:!1,depthWrite:!1})}function Cu(){return new Kt({name:"CubemapToCubeUV",uniforms:{envMap:{value:null},flipEnvMap:{value:-1}},vertexShader:Sh(),fragmentShader:`

			precision mediump float;
			precision mediump int;

			uniform float flipEnvMap;

			varying vec3 vOutputDirection;

			uniform samplerCube envMap;

			void main() {

				gl_FragColor = textureCube( envMap, vec3( flipEnvMap * vOutputDirection.x, vOutputDirection.yz ) );

			}
		`,blending:0,depthTest:!1,depthWrite:!1})}function Sh(){return`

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
	`}function Uf(a){let e=new WeakMap,t=null;function i(n){let r=n.target;r.removeEventListener("dispose",i);let s=e.get(r);s!==void 0&&(e.delete(r),s.dispose())}return{get:function(n){if(n&&n.isTexture){let r=n.mapping,s=r===Xl||r===Yl,o=r===Ha||r===qa;if(s||o){let l=e.get(n),c=l!==void 0?l.texture.pmremVersion:0;if(n.isRenderTargetTexture&&n.pmremVersion!==c)return t===null&&(t=new Fn(a)),l=s?t.fromEquirectangular(n,l):t.fromCubemap(n,l),l.texture.pmremVersion=n.pmremVersion,e.set(n,l),l.texture;if(l!==void 0)return l.texture;{let h=n.image;return s&&h&&h.height>0||o&&h&&(function(u){let d=0,p=6;for(let m=0;m<p;m++)u[m]!==void 0&&d++;return d===p})(h)?(t===null&&(t=new Fn(a)),l=s?t.fromEquirectangular(n):t.fromCubemap(n),l.texture.pmremVersion=n.pmremVersion,e.set(n,l),n.addEventListener("dispose",i),l.texture):null}}}return n},dispose:function(){e=new WeakMap,t!==null&&(t.dispose(),t=null)}}}function Nf(a){let e={};function t(i){if(e[i]!==void 0)return e[i];let n;switch(i){case"WEBGL_depth_texture":n=a.getExtension("WEBGL_depth_texture")||a.getExtension("MOZ_WEBGL_depth_texture")||a.getExtension("WEBKIT_WEBGL_depth_texture");break;case"EXT_texture_filter_anisotropic":n=a.getExtension("EXT_texture_filter_anisotropic")||a.getExtension("MOZ_EXT_texture_filter_anisotropic")||a.getExtension("WEBKIT_EXT_texture_filter_anisotropic");break;case"WEBGL_compressed_texture_s3tc":n=a.getExtension("WEBGL_compressed_texture_s3tc")||a.getExtension("MOZ_WEBGL_compressed_texture_s3tc")||a.getExtension("WEBKIT_WEBGL_compressed_texture_s3tc");break;case"WEBGL_compressed_texture_pvrtc":n=a.getExtension("WEBGL_compressed_texture_pvrtc")||a.getExtension("WEBKIT_WEBGL_compressed_texture_pvrtc");break;default:n=a.getExtension(i)}return e[i]=n,n}return{has:function(i){return t(i)!==null},init:function(){t("EXT_color_buffer_float"),t("WEBGL_clip_cull_distance"),t("OES_texture_float_linear"),t("EXT_color_buffer_half_float"),t("WEBGL_multisampled_render_to_texture"),t("WEBGL_render_shared_exponent")},get:function(i){let n=t(i);return n===null&&Dr("THREE.WebGLRenderer: "+i+" extension not supported."),n}}}function zf(a,e,t,i){let n={},r=new WeakMap;function s(l){let c=l.target;c.index!==null&&e.remove(c.index);for(let u in c.attributes)e.remove(c.attributes[u]);for(let u in c.morphAttributes){let d=c.morphAttributes[u];for(let p=0,m=d.length;p<m;p++)e.remove(d[p])}c.removeEventListener("dispose",s),delete n[c.id];let h=r.get(c);h&&(e.remove(h),r.delete(c)),i.releaseStatesOfGeometry(c),c.isInstancedBufferGeometry===!0&&delete c._maxInstanceCount,t.memory.geometries--}function o(l){let c=[],h=l.index,u=l.attributes.position,d=0;if(h!==null){let x=h.array;d=h.version;for(let f=0,v=x.length;f<v;f+=3){let g=x[f+0],b=x[f+1],y=x[f+2];c.push(g,b,b,y,y,g)}}else{if(u===void 0)return;{let x=u.array;d=u.version;for(let f=0,v=x.length/3-1;f<v;f+=3){let g=f+0,b=f+1,y=f+2;c.push(g,b,b,y,y,g)}}}let p=new(Ad(c)?uo:ho)(c,1);p.version=d;let m=r.get(l);m&&e.remove(m),r.set(l,p)}return{get:function(l,c){return n[c.id]===!0||(c.addEventListener("dispose",s),n[c.id]=!0,t.memory.geometries++),c},update:function(l){let c=l.attributes;for(let u in c)e.update(c[u],a.ARRAY_BUFFER);let h=l.morphAttributes;for(let u in h){let d=h[u];for(let p=0,m=d.length;p<m;p++)e.update(d[p],a.ARRAY_BUFFER)}},getWireframeAttribute:function(l){let c=r.get(l);if(c){let h=l.index;h!==null&&c.version<h.version&&o(l)}else o(l);return r.get(l)}}}function Ff(a,e,t){let i,n,r;function s(o,l,c){c!==0&&(a.drawElementsInstanced(i,l,n,o*r,c),t.update(l,i,c))}this.setMode=function(o){i=o},this.setIndex=function(o){n=o.type,r=o.bytesPerElement},this.render=function(o,l){a.drawElements(i,l,n,o*r),t.update(l,i,1)},this.renderInstances=s,this.renderMultiDraw=function(o,l,c){if(c===0)return;e.get("WEBGL_multi_draw").multiDrawElementsWEBGL(i,l,0,n,o,0,c);let h=0;for(let u=0;u<c;u++)h+=l[u];t.update(h,i,1)},this.renderMultiDrawInstances=function(o,l,c,h){if(c===0)return;let u=e.get("WEBGL_multi_draw");if(u===null)for(let d=0;d<o.length;d++)s(o[d]/r,l[d],h[d]);else{u.multiDrawElementsInstancedWEBGL(i,l,0,n,o,0,h,0,c);let d=0;for(let p=0;p<c;p++)d+=l[p]*h[p];t.update(d,i,1)}}}function Of(a){let e={frame:0,calls:0,triangles:0,points:0,lines:0};return{memory:{geometries:0,textures:0},render:e,programs:null,autoReset:!0,reset:function(){e.calls=0,e.triangles=0,e.points=0,e.lines=0},update:function(t,i,n){switch(e.calls++,i){case a.TRIANGLES:e.triangles+=n*(t/3);break;case a.LINES:e.lines+=n*(t/2);break;case a.LINE_STRIP:e.lines+=n*(t-1);break;case a.LINE_LOOP:e.lines+=n*t;break;case a.POINTS:e.points+=n*t;break;default:console.error("THREE.WebGLInfo: Unknown draw mode:",i)}}}}function Bf(a,e,t){let i=new WeakMap,n=new bt;return{update:function(r,s,o){let l=r.morphTargetInfluences,c=s.morphAttributes.position||s.morphAttributes.normal||s.morphAttributes.color,h=c!==void 0?c.length:0,u=i.get(s);if(u===void 0||u.count!==h){let z=function(){A.dispose(),i.delete(s),s.removeEventListener("dispose",z)};u!==void 0&&u.texture.dispose();let d=s.morphAttributes.position!==void 0,p=s.morphAttributes.normal!==void 0,m=s.morphAttributes.color!==void 0,x=s.morphAttributes.position||[],f=s.morphAttributes.normal||[],v=s.morphAttributes.color||[],g=0;d===!0&&(g=1),p===!0&&(g=2),m===!0&&(g=3);let b=s.attributes.position.count*g,y=1;b>e.maxTextureSize&&(y=Math.ceil(b/e.maxTextureSize),b=e.maxTextureSize);let w=new Float32Array(b*y*4*h),A=new lo(w,b,y,h);A.type=Ji,A.needsUpdate=!0;let D=4*g;for(let F=0;F<h;F++){let O=x[F],G=f[F],B=v[F],Z=b*y*4*F;for(let j=0;j<O.count;j++){let q=j*D;d===!0&&(n.fromBufferAttribute(O,j),w[Z+q+0]=n.x,w[Z+q+1]=n.y,w[Z+q+2]=n.z,w[Z+q+3]=0),p===!0&&(n.fromBufferAttribute(G,j),w[Z+q+4]=n.x,w[Z+q+5]=n.y,w[Z+q+6]=n.z,w[Z+q+7]=0),m===!0&&(n.fromBufferAttribute(B,j),w[Z+q+8]=n.x,w[Z+q+9]=n.y,w[Z+q+10]=n.z,w[Z+q+11]=B.itemSize===4?n.w:1)}}u={count:h,texture:A,size:new fe(b,y)},i.set(s,u),s.addEventListener("dispose",z)}if(r.isInstancedMesh===!0&&r.morphTexture!==null)o.getUniforms().setValue(a,"morphTexture",r.morphTexture,t);else{let d=0;for(let m=0;m<l.length;m++)d+=l[m];let p=s.morphTargetsRelative?1:1-d;o.getUniforms().setValue(a,"morphTargetBaseInfluence",p),o.getUniforms().setValue(a,"morphTargetInfluences",l)}o.getUniforms().setValue(a,"morphTargetsTexture",u.texture,t),o.getUniforms().setValue(a,"morphTargetsTextureSize",u.size)}}}function Gf(a,e,t,i){let n=new WeakMap;function r(s){let o=s.target;o.removeEventListener("dispose",r),t.remove(o.instanceMatrix),o.instanceColor!==null&&t.remove(o.instanceColor)}return{update:function(s){let o=i.render.frame,l=s.geometry,c=e.get(s,l);if(n.get(c)!==o&&(e.update(c),n.set(c,o)),s.isInstancedMesh&&(s.hasEventListener("dispose",r)===!1&&s.addEventListener("dispose",r),n.get(s)!==o&&(t.update(s.instanceMatrix,a.ARRAY_BUFFER),s.instanceColor!==null&&t.update(s.instanceColor,a.ARRAY_BUFFER),n.set(s,o))),s.isSkinnedMesh){let h=s.skeleton;n.get(h)!==o&&(h.update(),n.set(h,o))}return c},dispose:function(){n=new WeakMap}}}var fo=class extends pi{constructor(e,t,i,n,r,s,o,l,c,h=1026){if(h!==Gr&&h!==ja)throw new Error("DepthTexture format must be either THREE.DepthFormat or THREE.DepthStencilFormat");i===void 0&&h===Gr&&(i=ta),i===void 0&&h===ja&&(i=Wa),super(null,n,r,s,o,l,h,i,c),this.isDepthTexture=!0,this.image={width:e,height:t},this.magFilter=o!==void 0?o:Bi,this.minFilter=l!==void 0?l:Bi,this.flipY=!1,this.generateMipmaps=!1,this.compareFunction=null}copy(e){return super.copy(e),this.compareFunction=e.compareFunction,this}toJSON(e){let t=super.toJSON(e);return this.compareFunction!==null&&(t.compareFunction=this.compareFunction),t}},kd=new pi,Pu=new fo(1,1),Ld=new lo,Id=new Ac,Dd=new po,ku=[],Lu=[],Iu=new Float32Array(16),Du=new Float32Array(9),Uu=new Float32Array(4);function rr(a,e,t){let i=a[0];if(i<=0||i>0)return a;let n=e*t,r=ku[n];if(r===void 0&&(r=new Float32Array(n),ku[n]=r),e!==0){i.toArray(r,0);for(let s=1,o=0;s!==e;++s)o+=t,a[s].toArray(r,o)}return r}function Jt(a,e){if(a.length!==e.length)return!1;for(let t=0,i=a.length;t<i;t++)if(a[t]!==e[t])return!1;return!0}function $t(a,e){for(let t=0,i=e.length;t<i;t++)a[t]=e[t]}function Oo(a,e){let t=Lu[e];t===void 0&&(t=new Int32Array(e),Lu[e]=t);for(let i=0;i!==e;++i)t[i]=a.allocateTextureUnit();return t}function Vf(a,e){let t=this.cache;t[0]!==e&&(a.uniform1f(this.addr,e),t[0]=e)}function Hf(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y||(a.uniform2f(this.addr,e.x,e.y),t[0]=e.x,t[1]=e.y);else{if(Jt(t,e))return;a.uniform2fv(this.addr,e),$t(t,e)}}function qf(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z||(a.uniform3f(this.addr,e.x,e.y,e.z),t[0]=e.x,t[1]=e.y,t[2]=e.z);else if(e.r!==void 0)t[0]===e.r&&t[1]===e.g&&t[2]===e.b||(a.uniform3f(this.addr,e.r,e.g,e.b),t[0]=e.r,t[1]=e.g,t[2]=e.b);else{if(Jt(t,e))return;a.uniform3fv(this.addr,e),$t(t,e)}}function Wf(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z&&t[3]===e.w||(a.uniform4f(this.addr,e.x,e.y,e.z,e.w),t[0]=e.x,t[1]=e.y,t[2]=e.z,t[3]=e.w);else{if(Jt(t,e))return;a.uniform4fv(this.addr,e),$t(t,e)}}function jf(a,e){let t=this.cache,i=e.elements;if(i===void 0){if(Jt(t,e))return;a.uniformMatrix2fv(this.addr,!1,e),$t(t,e)}else{if(Jt(t,i))return;Uu.set(i),a.uniformMatrix2fv(this.addr,!1,Uu),$t(t,i)}}function Xf(a,e){let t=this.cache,i=e.elements;if(i===void 0){if(Jt(t,e))return;a.uniformMatrix3fv(this.addr,!1,e),$t(t,e)}else{if(Jt(t,i))return;Du.set(i),a.uniformMatrix3fv(this.addr,!1,Du),$t(t,i)}}function Yf(a,e){let t=this.cache,i=e.elements;if(i===void 0){if(Jt(t,e))return;a.uniformMatrix4fv(this.addr,!1,e),$t(t,e)}else{if(Jt(t,i))return;Iu.set(i),a.uniformMatrix4fv(this.addr,!1,Iu),$t(t,i)}}function Kf(a,e){let t=this.cache;t[0]!==e&&(a.uniform1i(this.addr,e),t[0]=e)}function Jf(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y||(a.uniform2i(this.addr,e.x,e.y),t[0]=e.x,t[1]=e.y);else{if(Jt(t,e))return;a.uniform2iv(this.addr,e),$t(t,e)}}function $f(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z||(a.uniform3i(this.addr,e.x,e.y,e.z),t[0]=e.x,t[1]=e.y,t[2]=e.z);else{if(Jt(t,e))return;a.uniform3iv(this.addr,e),$t(t,e)}}function Zf(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z&&t[3]===e.w||(a.uniform4i(this.addr,e.x,e.y,e.z,e.w),t[0]=e.x,t[1]=e.y,t[2]=e.z,t[3]=e.w);else{if(Jt(t,e))return;a.uniform4iv(this.addr,e),$t(t,e)}}function Qf(a,e){let t=this.cache;t[0]!==e&&(a.uniform1ui(this.addr,e),t[0]=e)}function em(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y||(a.uniform2ui(this.addr,e.x,e.y),t[0]=e.x,t[1]=e.y);else{if(Jt(t,e))return;a.uniform2uiv(this.addr,e),$t(t,e)}}function tm(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z||(a.uniform3ui(this.addr,e.x,e.y,e.z),t[0]=e.x,t[1]=e.y,t[2]=e.z);else{if(Jt(t,e))return;a.uniform3uiv(this.addr,e),$t(t,e)}}function im(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z&&t[3]===e.w||(a.uniform4ui(this.addr,e.x,e.y,e.z,e.w),t[0]=e.x,t[1]=e.y,t[2]=e.z,t[3]=e.w);else{if(Jt(t,e))return;a.uniform4uiv(this.addr,e),$t(t,e)}}function nm(a,e,t){let i=this.cache,n=t.allocateTextureUnit(),r;i[0]!==n&&(a.uniform1i(this.addr,n),i[0]=n),this.type===a.SAMPLER_2D_SHADOW?(Pu.compareFunction=515,r=Pu):r=kd,t.setTexture2D(e||r,n)}function am(a,e,t){let i=this.cache,n=t.allocateTextureUnit();i[0]!==n&&(a.uniform1i(this.addr,n),i[0]=n),t.setTexture3D(e||Id,n)}function rm(a,e,t){let i=this.cache,n=t.allocateTextureUnit();i[0]!==n&&(a.uniform1i(this.addr,n),i[0]=n),t.setTextureCube(e||Dd,n)}function sm(a,e,t){let i=this.cache,n=t.allocateTextureUnit();i[0]!==n&&(a.uniform1i(this.addr,n),i[0]=n),t.setTexture2DArray(e||Ld,n)}function om(a,e){a.uniform1fv(this.addr,e)}function lm(a,e){let t=rr(e,this.size,2);a.uniform2fv(this.addr,t)}function cm(a,e){let t=rr(e,this.size,3);a.uniform3fv(this.addr,t)}function hm(a,e){let t=rr(e,this.size,4);a.uniform4fv(this.addr,t)}function um(a,e){let t=rr(e,this.size,4);a.uniformMatrix2fv(this.addr,!1,t)}function dm(a,e){let t=rr(e,this.size,9);a.uniformMatrix3fv(this.addr,!1,t)}function pm(a,e){let t=rr(e,this.size,16);a.uniformMatrix4fv(this.addr,!1,t)}function fm(a,e){a.uniform1iv(this.addr,e)}function mm(a,e){a.uniform2iv(this.addr,e)}function gm(a,e){a.uniform3iv(this.addr,e)}function vm(a,e){a.uniform4iv(this.addr,e)}function bm(a,e){a.uniform1uiv(this.addr,e)}function xm(a,e){a.uniform2uiv(this.addr,e)}function ym(a,e){a.uniform3uiv(this.addr,e)}function _m(a,e){a.uniform4uiv(this.addr,e)}function Mm(a,e,t){let i=this.cache,n=e.length,r=Oo(t,n);Jt(i,r)||(a.uniform1iv(this.addr,r),$t(i,r));for(let s=0;s!==n;++s)t.setTexture2D(e[s]||kd,r[s])}function Sm(a,e,t){let i=this.cache,n=e.length,r=Oo(t,n);Jt(i,r)||(a.uniform1iv(this.addr,r),$t(i,r));for(let s=0;s!==n;++s)t.setTexture3D(e[s]||Id,r[s])}function Tm(a,e,t){let i=this.cache,n=e.length,r=Oo(t,n);Jt(i,r)||(a.uniform1iv(this.addr,r),$t(i,r));for(let s=0;s!==n;++s)t.setTextureCube(e[s]||Dd,r[s])}function wm(a,e,t){let i=this.cache,n=e.length,r=Oo(t,n);Jt(i,r)||(a.uniform1iv(this.addr,r),$t(i,r));for(let s=0;s!==n;++s)t.setTexture2DArray(e[s]||Ld,r[s])}var Pc=class{constructor(e,t,i){this.id=e,this.addr=i,this.cache=[],this.type=t.type,this.setValue=(function(n){switch(n){case 5126:return Vf;case 35664:return Hf;case 35665:return qf;case 35666:return Wf;case 35674:return jf;case 35675:return Xf;case 35676:return Yf;case 5124:case 35670:return Kf;case 35667:case 35671:return Jf;case 35668:case 35672:return $f;case 35669:case 35673:return Zf;case 5125:return Qf;case 36294:return em;case 36295:return tm;case 36296:return im;case 35678:case 36198:case 36298:case 36306:case 35682:return nm;case 35679:case 36299:case 36307:return am;case 35680:case 36300:case 36308:case 36293:return rm;case 36289:case 36303:case 36311:case 36292:return sm}})(t.type)}},kc=class{constructor(e,t,i){this.id=e,this.addr=i,this.cache=[],this.type=t.type,this.size=t.size,this.setValue=(function(n){switch(n){case 5126:return om;case 35664:return lm;case 35665:return cm;case 35666:return hm;case 35674:return um;case 35675:return dm;case 35676:return pm;case 5124:case 35670:return fm;case 35667:case 35671:return mm;case 35668:case 35672:return gm;case 35669:case 35673:return vm;case 5125:return bm;case 36294:return xm;case 36295:return ym;case 36296:return _m;case 35678:case 36198:case 36298:case 36306:case 35682:return Mm;case 35679:case 36299:case 36307:return Sm;case 35680:case 36300:case 36308:case 36293:return Tm;case 36289:case 36303:case 36311:case 36292:return wm}})(t.type)}},Lc=class{constructor(e){this.id=e,this.seq=[],this.map={}}setValue(e,t,i){let n=this.seq;for(let r=0,s=n.length;r!==s;++r){let o=n[r];o.setValue(e,t[o.id],i)}}},Ul=/(\w+)(\])?(\[|\.)?/g;function Nu(a,e){a.seq.push(e),a.map[e.id]=e}function Em(a,e,t){let i=a.name,n=i.length;for(Ul.lastIndex=0;;){let r=Ul.exec(i),s=Ul.lastIndex,o=r[1],l=r[2]==="]",c=r[3];if(l&&(o|=0),c===void 0||c==="["&&s+2===n){Nu(t,c===void 0?new Pc(o,a,e):new kc(o,a,e));break}{let h=t.map[o];h===void 0&&(h=new Lc(o),Nu(t,h)),t=h}}}var Va=class{constructor(e,t){this.seq=[],this.map={};let i=e.getProgramParameter(t,e.ACTIVE_UNIFORMS);for(let n=0;n<i;++n){let r=e.getActiveUniform(t,n);Em(r,e.getUniformLocation(t,r.name),this)}}setValue(e,t,i,n){let r=this.map[t];r!==void 0&&r.setValue(e,i,n)}setOptional(e,t,i){let n=t[i];n!==void 0&&this.setValue(e,i,n)}static upload(e,t,i,n){for(let r=0,s=t.length;r!==s;++r){let o=t[r],l=i[o.id];l.needsUpdate!==!1&&o.setValue(e,l.value,n)}}static seqWithValue(e,t){let i=[];for(let n=0,r=e.length;n!==r;++n){let s=e[n];s.id in t&&i.push(s)}return i}};function zu(a,e,t){let i=a.createShader(e);return a.shaderSource(i,t),a.compileShader(i),i}var Am=0,Fu=new Qe;function Ou(a,e,t){let i=a.getShaderParameter(e,a.COMPILE_STATUS),n=a.getShaderInfoLog(e).trim();if(i&&n==="")return"";let r=/ERROR: 0:(\d+)/.exec(n);if(r){let s=parseInt(r[1]);return t.toUpperCase()+`

`+n+`

`+(function(o,l){let c=o.split(`
`),h=[],u=Math.max(l-6,0),d=Math.min(l+6,c.length);for(let p=u;p<d;p++){let m=p+1;h.push(`${m===l?">":" "} ${m}: ${c[p]}`)}return h.join(`
`)})(a.getShaderSource(e),s)}return n}function Rm(a,e){let t=(function(i){mt._getMatrix(Fu,mt.workingColorSpace,i);let n=`mat3( ${Fu.elements.map((r=>r.toFixed(4)))} )`;switch(mt.getTransfer(i)){case Fo:return[n,"LinearTransferOETF"];case St:return[n,"sRGBTransferOETF"];default:return console.warn("THREE.WebGLProgram: Unsupported color space: ",i),[n,"LinearTransferOETF"]}})(e);return[`vec4 ${a}( vec4 value ) {`,`	return ${t[1]}( vec4( value.rgb * ${t[0]}, value.a ) );`,"}"].join(`
`)}function Cm(a,e){let t;switch(e){case 1:t="Linear";break;case 2:t="Reinhard";break;case 3:t="Cineon";break;case 4:t="ACESFilmic";break;case 6:t="AgX";break;case 7:t="Neutral";break;case 5:t="Custom";break;default:console.warn("THREE.WebGLProgram: Unsupported toneMapping:",e),t="Linear"}return"vec3 "+a+"( vec3 color ) { return "+t+"ToneMapping( color ); }"}var Fs=new R;function Pm(){return mt.getLuminanceCoefficients(Fs),["float luminance( const in vec3 rgb ) {",`	const vec3 weights = vec3( ${Fs.x.toFixed(4)}, ${Fs.y.toFixed(4)}, ${Fs.z.toFixed(4)} );`,"	return dot( weights, rgb );","}"].join(`
`)}function Er(a){return a!==""}function Bu(a,e){let t=e.numSpotLightShadows+e.numSpotLightMaps-e.numSpotLightShadowsWithMaps;return a.replace(/NUM_DIR_LIGHTS/g,e.numDirLights).replace(/NUM_SPOT_LIGHTS/g,e.numSpotLights).replace(/NUM_SPOT_LIGHT_MAPS/g,e.numSpotLightMaps).replace(/NUM_SPOT_LIGHT_COORDS/g,t).replace(/NUM_RECT_AREA_LIGHTS/g,e.numRectAreaLights).replace(/NUM_POINT_LIGHTS/g,e.numPointLights).replace(/NUM_HEMI_LIGHTS/g,e.numHemiLights).replace(/NUM_DIR_LIGHT_SHADOWS/g,e.numDirLightShadows).replace(/NUM_SPOT_LIGHT_SHADOWS_WITH_MAPS/g,e.numSpotLightShadowsWithMaps).replace(/NUM_SPOT_LIGHT_SHADOWS/g,e.numSpotLightShadows).replace(/NUM_POINT_LIGHT_SHADOWS/g,e.numPointLightShadows)}function Gu(a,e){return a.replace(/NUM_CLIPPING_PLANES/g,e.numClippingPlanes).replace(/UNION_CLIPPING_PLANES/g,e.numClippingPlanes-e.numClipIntersection)}var km=/^[ \t]*#include +<([\w\d./]+)>/gm;function Ic(a){return a.replace(km,Im)}var Lm=new Map;function Im(a,e){let t=Je[e];if(t===void 0){let i=Lm.get(e);if(i===void 0)throw new Error("Can not resolve #include <"+e+">");t=Je[i],console.warn('THREE.WebGLRenderer: Shader chunk "%s" has been deprecated. Use "%s" instead.',e,i)}return Ic(t)}var Dm=/#pragma unroll_loop_start\s+for\s*\(\s*int\s+i\s*=\s*(\d+)\s*;\s*i\s*<\s*(\d+)\s*;\s*i\s*\+\+\s*\)\s*{([\s\S]+?)}\s+#pragma unroll_loop_end/g;function Vu(a){return a.replace(Dm,Um)}function Um(a,e,t,i){let n="";for(let r=parseInt(e);r<parseInt(t);r++)n+=i.replace(/\[\s*i\s*\]/g,"[ "+r+" ]").replace(/UNROLLED_LOOP_INDEX/g,r);return n}function Hu(a){let e=`precision ${a.precision} float;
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
#define LOW_PRECISION`),e}function Nm(a,e,t,i){let n=a.getContext(),r=t.defines,s=t.vertexShader,o=t.fragmentShader,l=(function(G){let B="SHADOWMAP_TYPE_BASIC";return G.shadowMapType===1?B="SHADOWMAP_TYPE_PCF":G.shadowMapType===2?B="SHADOWMAP_TYPE_PCF_SOFT":G.shadowMapType===3&&(B="SHADOWMAP_TYPE_VSM"),B})(t),c=(function(G){let B="ENVMAP_TYPE_CUBE";if(G.envMap)switch(G.envMapMode){case Ha:case qa:B="ENVMAP_TYPE_CUBE";break;case No:B="ENVMAP_TYPE_CUBE_UV"}return B})(t),h=(function(G){let B="ENVMAP_MODE_REFLECTION";return G.envMap&&G.envMapMode===qa&&(B="ENVMAP_MODE_REFRACTION"),B})(t),u=(function(G){let B="ENVMAP_BLENDING_NONE";if(G.envMap)switch(G.combine){case 0:B="ENVMAP_BLENDING_MULTIPLY";break;case 1:B="ENVMAP_BLENDING_MIX";break;case 2:B="ENVMAP_BLENDING_ADD"}return B})(t),d=(function(G){let B=G.envMapCubeUVHeight;if(B===null)return null;let Z=Math.log2(B)-2,j=1/B;return{texelWidth:1/(3*Math.max(Math.pow(2,Z),112)),texelHeight:j,maxMip:Z}})(t),p=(function(G){return[G.extensionClipCullDistance?"#extension GL_ANGLE_clip_cull_distance : require":"",G.extensionMultiDraw?"#extension GL_ANGLE_multi_draw : require":""].filter(Er).join(`
`)})(t),m=(function(G){let B=[];for(let Z in G){let j=G[Z];j!==!1&&B.push("#define "+Z+" "+j)}return B.join(`
`)})(r),x=n.createProgram(),f,v,g=t.glslVersion?"#version "+t.glslVersion+`
`:"";t.isRawShaderMaterial?(f=["#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,m].filter(Er).join(`
`),f.length>0&&(f+=`
`),v=["#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,m].filter(Er).join(`
`),v.length>0&&(v+=`
`)):(f=[Hu(t),"#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,m,t.extensionClipCullDistance?"#define USE_CLIP_DISTANCE":"",t.batching?"#define USE_BATCHING":"",t.batchingColor?"#define USE_BATCHING_COLOR":"",t.instancing?"#define USE_INSTANCING":"",t.instancingColor?"#define USE_INSTANCING_COLOR":"",t.instancingMorph?"#define USE_INSTANCING_MORPH":"",t.useFog&&t.fog?"#define USE_FOG":"",t.useFog&&t.fogExp2?"#define FOG_EXP2":"",t.map?"#define USE_MAP":"",t.envMap?"#define USE_ENVMAP":"",t.envMap?"#define "+h:"",t.lightMap?"#define USE_LIGHTMAP":"",t.aoMap?"#define USE_AOMAP":"",t.bumpMap?"#define USE_BUMPMAP":"",t.normalMap?"#define USE_NORMALMAP":"",t.normalMapObjectSpace?"#define USE_NORMALMAP_OBJECTSPACE":"",t.normalMapTangentSpace?"#define USE_NORMALMAP_TANGENTSPACE":"",t.displacementMap?"#define USE_DISPLACEMENTMAP":"",t.emissiveMap?"#define USE_EMISSIVEMAP":"",t.anisotropy?"#define USE_ANISOTROPY":"",t.anisotropyMap?"#define USE_ANISOTROPYMAP":"",t.clearcoatMap?"#define USE_CLEARCOATMAP":"",t.clearcoatRoughnessMap?"#define USE_CLEARCOAT_ROUGHNESSMAP":"",t.clearcoatNormalMap?"#define USE_CLEARCOAT_NORMALMAP":"",t.iridescenceMap?"#define USE_IRIDESCENCEMAP":"",t.iridescenceThicknessMap?"#define USE_IRIDESCENCE_THICKNESSMAP":"",t.specularMap?"#define USE_SPECULARMAP":"",t.specularColorMap?"#define USE_SPECULAR_COLORMAP":"",t.specularIntensityMap?"#define USE_SPECULAR_INTENSITYMAP":"",t.roughnessMap?"#define USE_ROUGHNESSMAP":"",t.metalnessMap?"#define USE_METALNESSMAP":"",t.alphaMap?"#define USE_ALPHAMAP":"",t.alphaHash?"#define USE_ALPHAHASH":"",t.transmission?"#define USE_TRANSMISSION":"",t.transmissionMap?"#define USE_TRANSMISSIONMAP":"",t.thicknessMap?"#define USE_THICKNESSMAP":"",t.sheenColorMap?"#define USE_SHEEN_COLORMAP":"",t.sheenRoughnessMap?"#define USE_SHEEN_ROUGHNESSMAP":"",t.mapUv?"#define MAP_UV "+t.mapUv:"",t.alphaMapUv?"#define ALPHAMAP_UV "+t.alphaMapUv:"",t.lightMapUv?"#define LIGHTMAP_UV "+t.lightMapUv:"",t.aoMapUv?"#define AOMAP_UV "+t.aoMapUv:"",t.emissiveMapUv?"#define EMISSIVEMAP_UV "+t.emissiveMapUv:"",t.bumpMapUv?"#define BUMPMAP_UV "+t.bumpMapUv:"",t.normalMapUv?"#define NORMALMAP_UV "+t.normalMapUv:"",t.displacementMapUv?"#define DISPLACEMENTMAP_UV "+t.displacementMapUv:"",t.metalnessMapUv?"#define METALNESSMAP_UV "+t.metalnessMapUv:"",t.roughnessMapUv?"#define ROUGHNESSMAP_UV "+t.roughnessMapUv:"",t.anisotropyMapUv?"#define ANISOTROPYMAP_UV "+t.anisotropyMapUv:"",t.clearcoatMapUv?"#define CLEARCOATMAP_UV "+t.clearcoatMapUv:"",t.clearcoatNormalMapUv?"#define CLEARCOAT_NORMALMAP_UV "+t.clearcoatNormalMapUv:"",t.clearcoatRoughnessMapUv?"#define CLEARCOAT_ROUGHNESSMAP_UV "+t.clearcoatRoughnessMapUv:"",t.iridescenceMapUv?"#define IRIDESCENCEMAP_UV "+t.iridescenceMapUv:"",t.iridescenceThicknessMapUv?"#define IRIDESCENCE_THICKNESSMAP_UV "+t.iridescenceThicknessMapUv:"",t.sheenColorMapUv?"#define SHEEN_COLORMAP_UV "+t.sheenColorMapUv:"",t.sheenRoughnessMapUv?"#define SHEEN_ROUGHNESSMAP_UV "+t.sheenRoughnessMapUv:"",t.specularMapUv?"#define SPECULARMAP_UV "+t.specularMapUv:"",t.specularColorMapUv?"#define SPECULAR_COLORMAP_UV "+t.specularColorMapUv:"",t.specularIntensityMapUv?"#define SPECULAR_INTENSITYMAP_UV "+t.specularIntensityMapUv:"",t.transmissionMapUv?"#define TRANSMISSIONMAP_UV "+t.transmissionMapUv:"",t.thicknessMapUv?"#define THICKNESSMAP_UV "+t.thicknessMapUv:"",t.vertexTangents&&t.flatShading===!1?"#define USE_TANGENT":"",t.vertexColors?"#define USE_COLOR":"",t.vertexAlphas?"#define USE_COLOR_ALPHA":"",t.vertexUv1s?"#define USE_UV1":"",t.vertexUv2s?"#define USE_UV2":"",t.vertexUv3s?"#define USE_UV3":"",t.pointsUvs?"#define USE_POINTS_UV":"",t.flatShading?"#define FLAT_SHADED":"",t.skinning?"#define USE_SKINNING":"",t.morphTargets?"#define USE_MORPHTARGETS":"",t.morphNormals&&t.flatShading===!1?"#define USE_MORPHNORMALS":"",t.morphColors?"#define USE_MORPHCOLORS":"",t.morphTargetsCount>0?"#define MORPHTARGETS_TEXTURE_STRIDE "+t.morphTextureStride:"",t.morphTargetsCount>0?"#define MORPHTARGETS_COUNT "+t.morphTargetsCount:"",t.doubleSided?"#define DOUBLE_SIDED":"",t.flipSided?"#define FLIP_SIDED":"",t.shadowMapEnabled?"#define USE_SHADOWMAP":"",t.shadowMapEnabled?"#define "+l:"",t.sizeAttenuation?"#define USE_SIZEATTENUATION":"",t.numLightProbes>0?"#define USE_LIGHT_PROBES":"",t.logarithmicDepthBuffer?"#define USE_LOGDEPTHBUF":"",t.reverseDepthBuffer?"#define USE_REVERSEDEPTHBUF":"","uniform mat4 modelMatrix;","uniform mat4 modelViewMatrix;","uniform mat4 projectionMatrix;","uniform mat4 viewMatrix;","uniform mat3 normalMatrix;","uniform vec3 cameraPosition;","uniform bool isOrthographic;","#ifdef USE_INSTANCING","	attribute mat4 instanceMatrix;","#endif","#ifdef USE_INSTANCING_COLOR","	attribute vec3 instanceColor;","#endif","#ifdef USE_INSTANCING_MORPH","	uniform sampler2D morphTexture;","#endif","attribute vec3 position;","attribute vec3 normal;","attribute vec2 uv;","#ifdef USE_UV1","	attribute vec2 uv1;","#endif","#ifdef USE_UV2","	attribute vec2 uv2;","#endif","#ifdef USE_UV3","	attribute vec2 uv3;","#endif","#ifdef USE_TANGENT","	attribute vec4 tangent;","#endif","#if defined( USE_COLOR_ALPHA )","	attribute vec4 color;","#elif defined( USE_COLOR )","	attribute vec3 color;","#endif","#ifdef USE_SKINNING","	attribute vec4 skinIndex;","	attribute vec4 skinWeight;","#endif",`
`].filter(Er).join(`
`),v=[Hu(t),"#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,m,t.useFog&&t.fog?"#define USE_FOG":"",t.useFog&&t.fogExp2?"#define FOG_EXP2":"",t.alphaToCoverage?"#define ALPHA_TO_COVERAGE":"",t.map?"#define USE_MAP":"",t.matcap?"#define USE_MATCAP":"",t.envMap?"#define USE_ENVMAP":"",t.envMap?"#define "+c:"",t.envMap?"#define "+h:"",t.envMap?"#define "+u:"",d?"#define CUBEUV_TEXEL_WIDTH "+d.texelWidth:"",d?"#define CUBEUV_TEXEL_HEIGHT "+d.texelHeight:"",d?"#define CUBEUV_MAX_MIP "+d.maxMip+".0":"",t.lightMap?"#define USE_LIGHTMAP":"",t.aoMap?"#define USE_AOMAP":"",t.bumpMap?"#define USE_BUMPMAP":"",t.normalMap?"#define USE_NORMALMAP":"",t.normalMapObjectSpace?"#define USE_NORMALMAP_OBJECTSPACE":"",t.normalMapTangentSpace?"#define USE_NORMALMAP_TANGENTSPACE":"",t.emissiveMap?"#define USE_EMISSIVEMAP":"",t.anisotropy?"#define USE_ANISOTROPY":"",t.anisotropyMap?"#define USE_ANISOTROPYMAP":"",t.clearcoat?"#define USE_CLEARCOAT":"",t.clearcoatMap?"#define USE_CLEARCOATMAP":"",t.clearcoatRoughnessMap?"#define USE_CLEARCOAT_ROUGHNESSMAP":"",t.clearcoatNormalMap?"#define USE_CLEARCOAT_NORMALMAP":"",t.dispersion?"#define USE_DISPERSION":"",t.iridescence?"#define USE_IRIDESCENCE":"",t.iridescenceMap?"#define USE_IRIDESCENCEMAP":"",t.iridescenceThicknessMap?"#define USE_IRIDESCENCE_THICKNESSMAP":"",t.specularMap?"#define USE_SPECULARMAP":"",t.specularColorMap?"#define USE_SPECULAR_COLORMAP":"",t.specularIntensityMap?"#define USE_SPECULAR_INTENSITYMAP":"",t.roughnessMap?"#define USE_ROUGHNESSMAP":"",t.metalnessMap?"#define USE_METALNESSMAP":"",t.alphaMap?"#define USE_ALPHAMAP":"",t.alphaTest?"#define USE_ALPHATEST":"",t.alphaHash?"#define USE_ALPHAHASH":"",t.sheen?"#define USE_SHEEN":"",t.sheenColorMap?"#define USE_SHEEN_COLORMAP":"",t.sheenRoughnessMap?"#define USE_SHEEN_ROUGHNESSMAP":"",t.transmission?"#define USE_TRANSMISSION":"",t.transmissionMap?"#define USE_TRANSMISSIONMAP":"",t.thicknessMap?"#define USE_THICKNESSMAP":"",t.vertexTangents&&t.flatShading===!1?"#define USE_TANGENT":"",t.vertexColors||t.instancingColor||t.batchingColor?"#define USE_COLOR":"",t.vertexAlphas?"#define USE_COLOR_ALPHA":"",t.vertexUv1s?"#define USE_UV1":"",t.vertexUv2s?"#define USE_UV2":"",t.vertexUv3s?"#define USE_UV3":"",t.pointsUvs?"#define USE_POINTS_UV":"",t.gradientMap?"#define USE_GRADIENTMAP":"",t.flatShading?"#define FLAT_SHADED":"",t.doubleSided?"#define DOUBLE_SIDED":"",t.flipSided?"#define FLIP_SIDED":"",t.shadowMapEnabled?"#define USE_SHADOWMAP":"",t.shadowMapEnabled?"#define "+l:"",t.premultipliedAlpha?"#define PREMULTIPLIED_ALPHA":"",t.numLightProbes>0?"#define USE_LIGHT_PROBES":"",t.decodeVideoTexture?"#define DECODE_VIDEO_TEXTURE":"",t.decodeVideoTextureEmissive?"#define DECODE_VIDEO_TEXTURE_EMISSIVE":"",t.logarithmicDepthBuffer?"#define USE_LOGDEPTHBUF":"",t.reverseDepthBuffer?"#define USE_REVERSEDEPTHBUF":"","uniform mat4 viewMatrix;","uniform vec3 cameraPosition;","uniform bool isOrthographic;",t.toneMapping!==0?"#define TONE_MAPPING":"",t.toneMapping!==0?Je.tonemapping_pars_fragment:"",t.toneMapping!==0?Cm("toneMapping",t.toneMapping):"",t.dithering?"#define DITHERING":"",t.opaque?"#define OPAQUE":"",Je.colorspace_pars_fragment,Rm("linearToOutputTexel",t.outputColorSpace),Pm(),t.useDepthPacking?"#define DEPTH_PACKING "+t.depthPacking:"",`
`].filter(Er).join(`
`)),s=Ic(s),s=Bu(s,t),s=Gu(s,t),o=Ic(o),o=Bu(o,t),o=Gu(o,t),s=Vu(s),o=Vu(o),t.isRawShaderMaterial!==!0&&(g=`#version 300 es
`,f=[p,"#define attribute in","#define varying out","#define texture2D texture"].join(`
`)+`
`+f,v=["#define varying in",t.glslVersion===iu?"":"layout(location = 0) out highp vec4 pc_fragColor;",t.glslVersion===iu?"":"#define gl_FragColor pc_fragColor","#define gl_FragDepthEXT gl_FragDepth","#define texture2D texture","#define textureCube texture","#define texture2DProj textureProj","#define texture2DLodEXT textureLod","#define texture2DProjLodEXT textureProjLod","#define textureCubeLodEXT textureLod","#define texture2DGradEXT textureGrad","#define texture2DProjGradEXT textureProjGrad","#define textureCubeGradEXT textureGrad"].join(`
`)+`
`+v);let b=g+f+s,y=g+v+o,w=zu(n,n.VERTEX_SHADER,b),A=zu(n,n.FRAGMENT_SHADER,y);function D(G){if(a.debug.checkShaderErrors){let B=n.getProgramInfoLog(x).trim(),Z=n.getShaderInfoLog(w).trim(),j=n.getShaderInfoLog(A).trim(),q=!0,W=!0;if(n.getProgramParameter(x,n.LINK_STATUS)===!1)if(q=!1,typeof a.debug.onShaderError=="function")a.debug.onShaderError(n,x,w,A);else{let re=Ou(n,w,"vertex"),ne=Ou(n,A,"fragment");console.error("THREE.WebGLProgram: Shader Error "+n.getError()+" - VALIDATE_STATUS "+n.getProgramParameter(x,n.VALIDATE_STATUS)+`

Material Name: `+G.name+`
Material Type: `+G.type+`

Program Info Log: `+B+`
`+re+`
`+ne)}else B!==""?console.warn("THREE.WebGLProgram: Program Info Log:",B):Z!==""&&j!==""||(W=!1);W&&(G.diagnostics={runnable:q,programLog:B,vertexShader:{log:Z,prefix:f},fragmentShader:{log:j,prefix:v}})}n.deleteShader(w),n.deleteShader(A),z=new Va(n,x),F=(function(B,Z){let j={},q=B.getProgramParameter(Z,B.ACTIVE_ATTRIBUTES);for(let W=0;W<q;W++){let re=B.getActiveAttrib(Z,W),ne=re.name,ge=1;re.type===B.FLOAT_MAT2&&(ge=2),re.type===B.FLOAT_MAT3&&(ge=3),re.type===B.FLOAT_MAT4&&(ge=4),j[ne]={type:re.type,location:B.getAttribLocation(Z,ne),locationSize:ge}}return j})(n,x)}let z,F;n.attachShader(x,w),n.attachShader(x,A),t.index0AttributeName!==void 0?n.bindAttribLocation(x,0,t.index0AttributeName):t.morphTargets===!0&&n.bindAttribLocation(x,0,"position"),n.linkProgram(x),this.getUniforms=function(){return z===void 0&&D(this),z},this.getAttributes=function(){return F===void 0&&D(this),F};let O=t.rendererExtensionParallelShaderCompile===!1;return this.isReady=function(){return O===!1&&(O=n.getProgramParameter(x,37297)),O},this.destroy=function(){i.releaseStatesOfProgram(this),n.deleteProgram(x),this.program=void 0},this.type=t.shaderType,this.name=t.shaderName,this.id=Am++,this.cacheKey=e,this.usedTimes=1,this.program=x,this.vertexShader=w,this.fragmentShader=A,this}var zm=0,Dc=class{constructor(){this.shaderCache=new Map,this.materialCache=new Map}update(e){let t=e.vertexShader,i=e.fragmentShader,n=this._getShaderStage(t),r=this._getShaderStage(i),s=this._getShaderCacheForMaterial(e);return s.has(n)===!1&&(s.add(n),n.usedTimes++),s.has(r)===!1&&(s.add(r),r.usedTimes++),this}remove(e){let t=this.materialCache.get(e);for(let i of t)i.usedTimes--,i.usedTimes===0&&this.shaderCache.delete(i.code);return this.materialCache.delete(e),this}getVertexShaderID(e){return this._getShaderStage(e.vertexShader).id}getFragmentShaderID(e){return this._getShaderStage(e.fragmentShader).id}dispose(){this.shaderCache.clear(),this.materialCache.clear()}_getShaderCacheForMaterial(e){let t=this.materialCache,i=t.get(e);return i===void 0&&(i=new Set,t.set(e,i)),i}_getShaderStage(e){let t=this.shaderCache,i=t.get(e);return i===void 0&&(i=new Uc(e),t.set(e,i)),i}},Uc=class{constructor(e){this.id=zm++,this.code=e,this.usedTimes=0}};function Fm(a,e,t,i,n,r,s){let o=new co,l=new Dc,c=new Set,h=[],u=n.logarithmicDepthBuffer,d=n.vertexTextures,p=n.precision,m={MeshDepthMaterial:"depth",MeshDistanceMaterial:"distanceRGBA",MeshNormalMaterial:"normal",MeshBasicMaterial:"basic",MeshLambertMaterial:"lambert",MeshPhongMaterial:"phong",MeshToonMaterial:"toon",MeshStandardMaterial:"physical",MeshPhysicalMaterial:"physical",MeshMatcapMaterial:"matcap",LineBasicMaterial:"basic",LineDashedMaterial:"dashed",PointsMaterial:"points",ShadowMaterial:"shadow",SpriteMaterial:"sprite"};function x(f){return c.add(f),f===0?"uv":`uv${f}`}return{getParameters:function(f,v,g,b,y){let w=b.fog,A=y.geometry,D=f.isMeshStandardMaterial?b.environment:null,z=(f.isMeshStandardMaterial?t:e).get(f.envMap||D),F=z&&z.mapping===No?z.image.height:null,O=m[f.type];f.precision!==null&&(p=n.getMaxPrecision(f.precision),p!==f.precision&&console.warn("THREE.WebGLProgram.getParameters:",f.precision,"not supported, using",p,"instead."));let G=A.morphAttributes.position||A.morphAttributes.normal||A.morphAttributes.color,B=G!==void 0?G.length:0,Z,j,q,W,re=0;if(A.morphAttributes.position!==void 0&&(re=1),A.morphAttributes.normal!==void 0&&(re=2),A.morphAttributes.color!==void 0&&(re=3),O){let ze=Ki[O];Z=ze.vertexShader,j=ze.fragmentShader}else Z=f.vertexShader,j=f.fragmentShader,l.update(f),q=l.getVertexShaderID(f),W=l.getFragmentShaderID(f);let ne=a.getRenderTarget(),ge=a.state.buffers.depth.getReversed(),Ee=y.isInstancedMesh===!0,ae=y.isBatchedMesh===!0,X=!!f.map,xe=!!f.matcap,ie=!!z,ue=!!f.aoMap,E=!!f.lightMap,S=!!f.bumpMap,U=!!f.normalMap,I=!!f.displacementMap,M=!!f.emissiveMap,T=!!f.metalnessMap,_=!!f.roughnessMap,k=f.anisotropy>0,C=f.clearcoat>0,Y=f.dispersion>0,L=f.iridescence>0,Q=f.sheen>0,$=f.transmission>0,le=k&&!!f.anisotropyMap,_e=C&&!!f.clearcoatMap,ve=C&&!!f.clearcoatNormalMap,Ce=C&&!!f.clearcoatRoughnessMap,Oe=L&&!!f.iridescenceMap,He=L&&!!f.iridescenceThicknessMap,We=Q&&!!f.sheenColorMap,Le=Q&&!!f.sheenRoughnessMap,Xe=!!f.specularMap,J=!!f.specularColorMap,ce=!!f.specularIntensityMap,oe=$&&!!f.transmissionMap,Se=$&&!!f.thicknessMap,ee=!!f.gradientMap,be=!!f.alphaMap,ye=f.alphaTest>0,V=!!f.alphaHash,me=!!f.extensions,we=0;f.toneMapped&&(ne!==null&&ne.isXRRenderTarget!==!0||(we=a.toneMapping));let N={shaderID:O,shaderType:f.type,shaderName:f.name,vertexShader:Z,fragmentShader:j,defines:f.defines,customVertexShaderID:q,customFragmentShaderID:W,isRawShaderMaterial:f.isRawShaderMaterial===!0,glslVersion:f.glslVersion,precision:p,batching:ae,batchingColor:ae&&y._colorsTexture!==null,instancing:Ee,instancingColor:Ee&&y.instanceColor!==null,instancingMorph:Ee&&y.morphTexture!==null,supportsVertexTextures:d,outputColorSpace:ne===null?a.outputColorSpace:ne.isXRRenderTarget===!0?ne.texture.colorSpace:ar,alphaToCoverage:!!f.alphaToCoverage,map:X,matcap:xe,envMap:ie,envMapMode:ie&&z.mapping,envMapCubeUVHeight:F,aoMap:ue,lightMap:E,bumpMap:S,normalMap:U,displacementMap:d&&I,emissiveMap:M,normalMapObjectSpace:U&&f.normalMapType===1,normalMapTangentSpace:U&&f.normalMapType===0,metalnessMap:T,roughnessMap:_,anisotropy:k,anisotropyMap:le,clearcoat:C,clearcoatMap:_e,clearcoatNormalMap:ve,clearcoatRoughnessMap:Ce,dispersion:Y,iridescence:L,iridescenceMap:Oe,iridescenceThicknessMap:He,sheen:Q,sheenColorMap:We,sheenRoughnessMap:Le,specularMap:Xe,specularColorMap:J,specularIntensityMap:ce,transmission:$,transmissionMap:oe,thicknessMap:Se,gradientMap:ee,opaque:f.transparent===!1&&f.blending===1&&f.alphaToCoverage===!1,alphaMap:be,alphaTest:ye,alphaHash:V,combine:f.combine,mapUv:X&&x(f.map.channel),aoMapUv:ue&&x(f.aoMap.channel),lightMapUv:E&&x(f.lightMap.channel),bumpMapUv:S&&x(f.bumpMap.channel),normalMapUv:U&&x(f.normalMap.channel),displacementMapUv:I&&x(f.displacementMap.channel),emissiveMapUv:M&&x(f.emissiveMap.channel),metalnessMapUv:T&&x(f.metalnessMap.channel),roughnessMapUv:_&&x(f.roughnessMap.channel),anisotropyMapUv:le&&x(f.anisotropyMap.channel),clearcoatMapUv:_e&&x(f.clearcoatMap.channel),clearcoatNormalMapUv:ve&&x(f.clearcoatNormalMap.channel),clearcoatRoughnessMapUv:Ce&&x(f.clearcoatRoughnessMap.channel),iridescenceMapUv:Oe&&x(f.iridescenceMap.channel),iridescenceThicknessMapUv:He&&x(f.iridescenceThicknessMap.channel),sheenColorMapUv:We&&x(f.sheenColorMap.channel),sheenRoughnessMapUv:Le&&x(f.sheenRoughnessMap.channel),specularMapUv:Xe&&x(f.specularMap.channel),specularColorMapUv:J&&x(f.specularColorMap.channel),specularIntensityMapUv:ce&&x(f.specularIntensityMap.channel),transmissionMapUv:oe&&x(f.transmissionMap.channel),thicknessMapUv:Se&&x(f.thicknessMap.channel),alphaMapUv:be&&x(f.alphaMap.channel),vertexTangents:!!A.attributes.tangent&&(U||k),vertexColors:f.vertexColors,vertexAlphas:f.vertexColors===!0&&!!A.attributes.color&&A.attributes.color.itemSize===4,pointsUvs:y.isPoints===!0&&!!A.attributes.uv&&(X||be),fog:!!w,useFog:f.fog===!0,fogExp2:!!w&&w.isFogExp2,flatShading:f.flatShading===!0,sizeAttenuation:f.sizeAttenuation===!0,logarithmicDepthBuffer:u,reverseDepthBuffer:ge,skinning:y.isSkinnedMesh===!0,morphTargets:A.morphAttributes.position!==void 0,morphNormals:A.morphAttributes.normal!==void 0,morphColors:A.morphAttributes.color!==void 0,morphTargetsCount:B,morphTextureStride:re,numDirLights:v.directional.length,numPointLights:v.point.length,numSpotLights:v.spot.length,numSpotLightMaps:v.spotLightMap.length,numRectAreaLights:v.rectArea.length,numHemiLights:v.hemi.length,numDirLightShadows:v.directionalShadowMap.length,numPointLightShadows:v.pointShadowMap.length,numSpotLightShadows:v.spotShadowMap.length,numSpotLightShadowsWithMaps:v.numSpotLightShadowsWithMaps,numLightProbes:v.numLightProbes,numClippingPlanes:s.numPlanes,numClipIntersection:s.numIntersection,dithering:f.dithering,shadowMapEnabled:a.shadowMap.enabled&&g.length>0,shadowMapType:a.shadowMap.type,toneMapping:we,decodeVideoTexture:X&&f.map.isVideoTexture===!0&&mt.getTransfer(f.map.colorSpace)===St,decodeVideoTextureEmissive:M&&f.emissiveMap.isVideoTexture===!0&&mt.getTransfer(f.emissiveMap.colorSpace)===St,premultipliedAlpha:f.premultipliedAlpha,doubleSided:f.side===2,flipSided:f.side===1,useDepthPacking:f.depthPacking>=0,depthPacking:f.depthPacking||0,index0AttributeName:f.index0AttributeName,extensionClipCullDistance:me&&f.extensions.clipCullDistance===!0&&i.has("WEBGL_clip_cull_distance"),extensionMultiDraw:(me&&f.extensions.multiDraw===!0||ae)&&i.has("WEBGL_multi_draw"),rendererExtensionParallelShaderCompile:i.has("KHR_parallel_shader_compile"),customProgramCacheKey:f.customProgramCacheKey()};return N.vertexUv1s=c.has(1),N.vertexUv2s=c.has(2),N.vertexUv3s=c.has(3),c.clear(),N},getProgramCacheKey:function(f){let v=[];if(f.shaderID?v.push(f.shaderID):(v.push(f.customVertexShaderID),v.push(f.customFragmentShaderID)),f.defines!==void 0)for(let g in f.defines)v.push(g),v.push(f.defines[g]);return f.isRawShaderMaterial===!1&&((function(g,b){g.push(b.precision),g.push(b.outputColorSpace),g.push(b.envMapMode),g.push(b.envMapCubeUVHeight),g.push(b.mapUv),g.push(b.alphaMapUv),g.push(b.lightMapUv),g.push(b.aoMapUv),g.push(b.bumpMapUv),g.push(b.normalMapUv),g.push(b.displacementMapUv),g.push(b.emissiveMapUv),g.push(b.metalnessMapUv),g.push(b.roughnessMapUv),g.push(b.anisotropyMapUv),g.push(b.clearcoatMapUv),g.push(b.clearcoatNormalMapUv),g.push(b.clearcoatRoughnessMapUv),g.push(b.iridescenceMapUv),g.push(b.iridescenceThicknessMapUv),g.push(b.sheenColorMapUv),g.push(b.sheenRoughnessMapUv),g.push(b.specularMapUv),g.push(b.specularColorMapUv),g.push(b.specularIntensityMapUv),g.push(b.transmissionMapUv),g.push(b.thicknessMapUv),g.push(b.combine),g.push(b.fogExp2),g.push(b.sizeAttenuation),g.push(b.morphTargetsCount),g.push(b.morphAttributeCount),g.push(b.numDirLights),g.push(b.numPointLights),g.push(b.numSpotLights),g.push(b.numSpotLightMaps),g.push(b.numHemiLights),g.push(b.numRectAreaLights),g.push(b.numDirLightShadows),g.push(b.numPointLightShadows),g.push(b.numSpotLightShadows),g.push(b.numSpotLightShadowsWithMaps),g.push(b.numLightProbes),g.push(b.shadowMapType),g.push(b.toneMapping),g.push(b.numClippingPlanes),g.push(b.numClipIntersection),g.push(b.depthPacking)})(v,f),(function(g,b){o.disableAll(),b.supportsVertexTextures&&o.enable(0),b.instancing&&o.enable(1),b.instancingColor&&o.enable(2),b.instancingMorph&&o.enable(3),b.matcap&&o.enable(4),b.envMap&&o.enable(5),b.normalMapObjectSpace&&o.enable(6),b.normalMapTangentSpace&&o.enable(7),b.clearcoat&&o.enable(8),b.iridescence&&o.enable(9),b.alphaTest&&o.enable(10),b.vertexColors&&o.enable(11),b.vertexAlphas&&o.enable(12),b.vertexUv1s&&o.enable(13),b.vertexUv2s&&o.enable(14),b.vertexUv3s&&o.enable(15),b.vertexTangents&&o.enable(16),b.anisotropy&&o.enable(17),b.alphaHash&&o.enable(18),b.batching&&o.enable(19),b.dispersion&&o.enable(20),b.batchingColor&&o.enable(21),g.push(o.mask),o.disableAll(),b.fog&&o.enable(0),b.useFog&&o.enable(1),b.flatShading&&o.enable(2),b.logarithmicDepthBuffer&&o.enable(3),b.reverseDepthBuffer&&o.enable(4),b.skinning&&o.enable(5),b.morphTargets&&o.enable(6),b.morphNormals&&o.enable(7),b.morphColors&&o.enable(8),b.premultipliedAlpha&&o.enable(9),b.shadowMapEnabled&&o.enable(10),b.doubleSided&&o.enable(11),b.flipSided&&o.enable(12),b.useDepthPacking&&o.enable(13),b.dithering&&o.enable(14),b.transmission&&o.enable(15),b.sheen&&o.enable(16),b.opaque&&o.enable(17),b.pointsUvs&&o.enable(18),b.decodeVideoTexture&&o.enable(19),b.decodeVideoTextureEmissive&&o.enable(20),b.alphaToCoverage&&o.enable(21),g.push(o.mask)})(v,f),v.push(a.outputColorSpace)),v.push(f.customProgramCacheKey),v.join()},getUniforms:function(f){let v=m[f.type],g;if(v){let b=Ki[v];g=Tf.clone(b.uniforms)}else g=f.uniforms;return g},acquireProgram:function(f,v){let g;for(let b=0,y=h.length;b<y;b++){let w=h[b];if(w.cacheKey===v){g=w,++g.usedTimes;break}}return g===void 0&&(g=new Nm(a,v,f,r),h.push(g)),g},releaseProgram:function(f){if(--f.usedTimes==0){let v=h.indexOf(f);h[v]=h[h.length-1],h.pop(),f.destroy()}},releaseShaderCache:function(f){l.remove(f)},programs:h,dispose:function(){l.dispose()}}}function Om(){let a=new WeakMap;return{has:function(e){return a.has(e)},get:function(e){let t=a.get(e);return t===void 0&&(t={},a.set(e,t)),t},remove:function(e){a.delete(e)},update:function(e,t,i){a.get(e)[t]=i},dispose:function(){a=new WeakMap}}}function Bm(a,e){return a.groupOrder!==e.groupOrder?a.groupOrder-e.groupOrder:a.renderOrder!==e.renderOrder?a.renderOrder-e.renderOrder:a.material.id!==e.material.id?a.material.id-e.material.id:a.z!==e.z?a.z-e.z:a.id-e.id}function qu(a,e){return a.groupOrder!==e.groupOrder?a.groupOrder-e.groupOrder:a.renderOrder!==e.renderOrder?a.renderOrder-e.renderOrder:a.z!==e.z?e.z-a.z:a.id-e.id}function Wu(){let a=[],e=0,t=[],i=[],n=[];function r(s,o,l,c,h,u){let d=a[e];return d===void 0?(d={id:s.id,object:s,geometry:o,material:l,groupOrder:c,renderOrder:s.renderOrder,z:h,group:u},a[e]=d):(d.id=s.id,d.object=s,d.geometry=o,d.material=l,d.groupOrder=c,d.renderOrder=s.renderOrder,d.z=h,d.group=u),e++,d}return{opaque:t,transmissive:i,transparent:n,init:function(){e=0,t.length=0,i.length=0,n.length=0},push:function(s,o,l,c,h,u){let d=r(s,o,l,c,h,u);l.transmission>0?i.push(d):l.transparent===!0?n.push(d):t.push(d)},unshift:function(s,o,l,c,h,u){let d=r(s,o,l,c,h,u);l.transmission>0?i.unshift(d):l.transparent===!0?n.unshift(d):t.unshift(d)},finish:function(){for(let s=e,o=a.length;s<o;s++){let l=a[s];if(l.id===null)break;l.id=null,l.object=null,l.geometry=null,l.material=null,l.group=null}},sort:function(s,o){t.length>1&&t.sort(s||Bm),i.length>1&&i.sort(o||qu),n.length>1&&n.sort(o||qu)}}}function Gm(){let a=new WeakMap;return{get:function(e,t){let i=a.get(e),n;return i===void 0?(n=new Wu,a.set(e,[n])):t>=i.length?(n=new Wu,i.push(n)):n=i[t],n},dispose:function(){a=new WeakMap}}}function Vm(){let a={};return{get:function(e){if(a[e.id]!==void 0)return a[e.id];let t;switch(e.type){case"DirectionalLight":t={direction:new R,color:new he};break;case"SpotLight":t={position:new R,direction:new R,color:new he,distance:0,coneCos:0,penumbraCos:0,decay:0};break;case"PointLight":t={position:new R,color:new he,distance:0,decay:0};break;case"HemisphereLight":t={direction:new R,skyColor:new he,groundColor:new he};break;case"RectAreaLight":t={color:new he,position:new R,halfWidth:new R,halfHeight:new R}}return a[e.id]=t,t}}}var Hm=0;function qm(a,e){return(e.castShadow?2:0)-(a.castShadow?2:0)+(e.map?1:0)-(a.map?1:0)}function Wm(a){let e=new Vm,t=(function(){let o={};return{get:function(l){if(o[l.id]!==void 0)return o[l.id];let c;switch(l.type){case"DirectionalLight":case"SpotLight":c={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new fe};break;case"PointLight":c={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new fe,shadowCameraNear:1,shadowCameraFar:1e3}}return o[l.id]=c,c}}})(),i={version:0,hash:{directionalLength:-1,pointLength:-1,spotLength:-1,rectAreaLength:-1,hemiLength:-1,numDirectionalShadows:-1,numPointShadows:-1,numSpotShadows:-1,numSpotMaps:-1,numLightProbes:-1},ambient:[0,0,0],probe:[],directional:[],directionalShadow:[],directionalShadowMap:[],directionalShadowMatrix:[],spot:[],spotLightMap:[],spotShadow:[],spotShadowMap:[],spotLightMatrix:[],rectArea:[],rectAreaLTC1:null,rectAreaLTC2:null,point:[],pointShadow:[],pointShadowMap:[],pointShadowMatrix:[],hemi:[],numSpotLightShadowsWithMaps:0,numLightProbes:0};for(let o=0;o<9;o++)i.probe.push(new R);let n=new R,r=new $e,s=new $e;return{setup:function(o){let l=0,c=0,h=0;for(let D=0;D<9;D++)i.probe[D].set(0,0,0);let u=0,d=0,p=0,m=0,x=0,f=0,v=0,g=0,b=0,y=0,w=0;o.sort(qm);for(let D=0,z=o.length;D<z;D++){let F=o[D],O=F.color,G=F.intensity,B=F.distance,Z=F.shadow&&F.shadow.map?F.shadow.map.texture:null;if(F.isAmbientLight)l+=O.r*G,c+=O.g*G,h+=O.b*G;else if(F.isLightProbe){for(let j=0;j<9;j++)i.probe[j].addScaledVector(F.sh.coefficients[j],G);w++}else if(F.isDirectionalLight){let j=e.get(F);if(j.color.copy(F.color).multiplyScalar(F.intensity),F.castShadow){let q=F.shadow,W=t.get(F);W.shadowIntensity=q.intensity,W.shadowBias=q.bias,W.shadowNormalBias=q.normalBias,W.shadowRadius=q.radius,W.shadowMapSize=q.mapSize,i.directionalShadow[u]=W,i.directionalShadowMap[u]=Z,i.directionalShadowMatrix[u]=F.shadow.matrix,f++}i.directional[u]=j,u++}else if(F.isSpotLight){let j=e.get(F);j.position.setFromMatrixPosition(F.matrixWorld),j.color.copy(O).multiplyScalar(G),j.distance=B,j.coneCos=Math.cos(F.angle),j.penumbraCos=Math.cos(F.angle*(1-F.penumbra)),j.decay=F.decay,i.spot[p]=j;let q=F.shadow;if(F.map&&(i.spotLightMap[b]=F.map,b++,q.updateMatrices(F),F.castShadow&&y++),i.spotLightMatrix[p]=q.matrix,F.castShadow){let W=t.get(F);W.shadowIntensity=q.intensity,W.shadowBias=q.bias,W.shadowNormalBias=q.normalBias,W.shadowRadius=q.radius,W.shadowMapSize=q.mapSize,i.spotShadow[p]=W,i.spotShadowMap[p]=Z,g++}p++}else if(F.isRectAreaLight){let j=e.get(F);j.color.copy(O).multiplyScalar(G),j.halfWidth.set(.5*F.width,0,0),j.halfHeight.set(0,.5*F.height,0),i.rectArea[m]=j,m++}else if(F.isPointLight){let j=e.get(F);if(j.color.copy(F.color).multiplyScalar(F.intensity),j.distance=F.distance,j.decay=F.decay,F.castShadow){let q=F.shadow,W=t.get(F);W.shadowIntensity=q.intensity,W.shadowBias=q.bias,W.shadowNormalBias=q.normalBias,W.shadowRadius=q.radius,W.shadowMapSize=q.mapSize,W.shadowCameraNear=q.camera.near,W.shadowCameraFar=q.camera.far,i.pointShadow[d]=W,i.pointShadowMap[d]=Z,i.pointShadowMatrix[d]=F.shadow.matrix,v++}i.point[d]=j,d++}else if(F.isHemisphereLight){let j=e.get(F);j.skyColor.copy(F.color).multiplyScalar(G),j.groundColor.copy(F.groundColor).multiplyScalar(G),i.hemi[x]=j,x++}}m>0&&(a.has("OES_texture_float_linear")===!0?(i.rectAreaLTC1=Re.LTC_FLOAT_1,i.rectAreaLTC2=Re.LTC_FLOAT_2):(i.rectAreaLTC1=Re.LTC_HALF_1,i.rectAreaLTC2=Re.LTC_HALF_2)),i.ambient[0]=l,i.ambient[1]=c,i.ambient[2]=h;let A=i.hash;A.directionalLength===u&&A.pointLength===d&&A.spotLength===p&&A.rectAreaLength===m&&A.hemiLength===x&&A.numDirectionalShadows===f&&A.numPointShadows===v&&A.numSpotShadows===g&&A.numSpotMaps===b&&A.numLightProbes===w||(i.directional.length=u,i.spot.length=p,i.rectArea.length=m,i.point.length=d,i.hemi.length=x,i.directionalShadow.length=f,i.directionalShadowMap.length=f,i.pointShadow.length=v,i.pointShadowMap.length=v,i.spotShadow.length=g,i.spotShadowMap.length=g,i.directionalShadowMatrix.length=f,i.pointShadowMatrix.length=v,i.spotLightMatrix.length=g+b-y,i.spotLightMap.length=b,i.numSpotLightShadowsWithMaps=y,i.numLightProbes=w,A.directionalLength=u,A.pointLength=d,A.spotLength=p,A.rectAreaLength=m,A.hemiLength=x,A.numDirectionalShadows=f,A.numPointShadows=v,A.numSpotShadows=g,A.numSpotMaps=b,A.numLightProbes=w,i.version=Hm++)},setupView:function(o,l){let c=0,h=0,u=0,d=0,p=0,m=l.matrixWorldInverse;for(let x=0,f=o.length;x<f;x++){let v=o[x];if(v.isDirectionalLight){let g=i.directional[c];g.direction.setFromMatrixPosition(v.matrixWorld),n.setFromMatrixPosition(v.target.matrixWorld),g.direction.sub(n),g.direction.transformDirection(m),c++}else if(v.isSpotLight){let g=i.spot[u];g.position.setFromMatrixPosition(v.matrixWorld),g.position.applyMatrix4(m),g.direction.setFromMatrixPosition(v.matrixWorld),n.setFromMatrixPosition(v.target.matrixWorld),g.direction.sub(n),g.direction.transformDirection(m),u++}else if(v.isRectAreaLight){let g=i.rectArea[d];g.position.setFromMatrixPosition(v.matrixWorld),g.position.applyMatrix4(m),s.identity(),r.copy(v.matrixWorld),r.premultiply(m),s.extractRotation(r),g.halfWidth.set(.5*v.width,0,0),g.halfHeight.set(0,.5*v.height,0),g.halfWidth.applyMatrix4(s),g.halfHeight.applyMatrix4(s),d++}else if(v.isPointLight){let g=i.point[h];g.position.setFromMatrixPosition(v.matrixWorld),g.position.applyMatrix4(m),h++}else if(v.isHemisphereLight){let g=i.hemi[p];g.direction.setFromMatrixPosition(v.matrixWorld),g.direction.transformDirection(m),p++}}},state:i}}function ju(a){let e=new Wm(a),t=[],i=[],n={lightsArray:t,shadowsArray:i,camera:null,lights:e,transmissionRenderTarget:{}};return{init:function(r){n.camera=r,t.length=0,i.length=0},state:n,setupLights:function(){e.setup(t)},setupLightsView:function(r){e.setupView(t,r)},pushLight:function(r){t.push(r)},pushShadow:function(r){i.push(r)}}}function jm(a){let e=new WeakMap;return{get:function(t,i=0){let n=e.get(t),r;return n===void 0?(r=new ju(a),e.set(t,[r])):i>=n.length?(r=new ju(a),n.push(r)):r=n[i],r},dispose:function(){e=new WeakMap}}}var qr=class extends qi{static get type(){return"MeshDepthMaterial"}constructor(e){super(),this.isMeshDepthMaterial=!0,this.depthPacking=3200,this.map=null,this.alphaMap=null,this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.wireframe=!1,this.wireframeLinewidth=1,this.setValues(e)}copy(e){return super.copy(e),this.depthPacking=e.depthPacking,this.map=e.map,this.alphaMap=e.alphaMap,this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this}},Nc=class extends qi{static get type(){return"MeshDistanceMaterial"}constructor(e){super(),this.isMeshDistanceMaterial=!0,this.map=null,this.alphaMap=null,this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.setValues(e)}copy(e){return super.copy(e),this.map=e.map,this.alphaMap=e.alphaMap,this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this}};function Xm(a,e,t){let i=new $a,n=new fe,r=new fe,s=new bt,o=new qr({depthPacking:3201}),l=new Nc,c={},h=t.maxTextureSize,u={[Lp]:1,[nr]:0,[wt]:2},d=new Kt({defines:{VSM_SAMPLES:8},uniforms:{shadow_pass:{value:null},resolution:{value:new fe},radius:{value:4}},vertexShader:`void main() {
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
}`}),p=d.clone();p.defines.HORIZONTAL_PASS=1;let m=new at;m.setAttribute("position",new Tt(new Float32Array([-1,-1,.5,3,-1,.5,-1,3,.5]),3));let x=new Ue(m,d),f=this;this.enabled=!1,this.autoUpdate=!0,this.needsUpdate=!1,this.type=1;let v=this.type;function g(A,D){let z=e.update(x);d.defines.VSM_SAMPLES!==A.blurSamples&&(d.defines.VSM_SAMPLES=A.blurSamples,p.defines.VSM_SAMPLES=A.blurSamples,d.needsUpdate=!0,p.needsUpdate=!0),A.mapPass===null&&(A.mapPass=new Vi(n.x,n.y)),d.uniforms.shadow_pass.value=A.map.texture,d.uniforms.resolution.value=A.mapSize,d.uniforms.radius.value=A.radius,a.setRenderTarget(A.mapPass),a.clear(),a.renderBufferDirect(D,null,z,d,x,null),p.uniforms.shadow_pass.value=A.mapPass.texture,p.uniforms.resolution.value=A.mapSize,p.uniforms.radius.value=A.radius,a.setRenderTarget(A.map),a.clear(),a.renderBufferDirect(D,null,z,p,x,null)}function b(A,D,z,F){let O=null,G=z.isPointLight===!0?A.customDistanceMaterial:A.customDepthMaterial;if(G!==void 0)O=G;else if(O=z.isPointLight===!0?l:o,a.localClippingEnabled&&D.clipShadows===!0&&Array.isArray(D.clippingPlanes)&&D.clippingPlanes.length!==0||D.displacementMap&&D.displacementScale!==0||D.alphaMap&&D.alphaTest>0||D.map&&D.alphaTest>0){let B=O.uuid,Z=D.uuid,j=c[B];j===void 0&&(j={},c[B]=j);let q=j[Z];q===void 0&&(q=O.clone(),j[Z]=q,D.addEventListener("dispose",w)),O=q}return O.visible=D.visible,O.wireframe=D.wireframe,O.side=F===3?D.shadowSide!==null?D.shadowSide:D.side:D.shadowSide!==null?D.shadowSide:u[D.side],O.alphaMap=D.alphaMap,O.alphaTest=D.alphaTest,O.map=D.map,O.clipShadows=D.clipShadows,O.clippingPlanes=D.clippingPlanes,O.clipIntersection=D.clipIntersection,O.displacementMap=D.displacementMap,O.displacementScale=D.displacementScale,O.displacementBias=D.displacementBias,O.wireframeLinewidth=D.wireframeLinewidth,O.linewidth=D.linewidth,z.isPointLight===!0&&O.isMeshDistanceMaterial===!0&&(a.properties.get(O).light=z),O}function y(A,D,z,F,O){if(A.visible===!1)return;if(A.layers.test(D.layers)&&(A.isMesh||A.isLine||A.isPoints)&&(A.castShadow||A.receiveShadow&&O===3)&&(!A.frustumCulled||i.intersectsObject(A))){A.modelViewMatrix.multiplyMatrices(z.matrixWorldInverse,A.matrixWorld);let B=e.update(A),Z=A.material;if(Array.isArray(Z)){let j=B.groups;for(let q=0,W=j.length;q<W;q++){let re=j[q],ne=Z[re.materialIndex];if(ne&&ne.visible){let ge=b(A,ne,F,O);A.onBeforeShadow(a,A,D,z,B,ge,re),a.renderBufferDirect(z,null,B,ge,A,re),A.onAfterShadow(a,A,D,z,B,ge,re)}}}else if(Z.visible){let j=b(A,Z,F,O);A.onBeforeShadow(a,A,D,z,B,j,null),a.renderBufferDirect(z,null,B,j,A,null),A.onAfterShadow(a,A,D,z,B,j,null)}}let G=A.children;for(let B=0,Z=G.length;B<Z;B++)y(G[B],D,z,F,O)}function w(A){A.target.removeEventListener("dispose",w);for(let D in c){let z=c[D],F=A.target.uuid;F in z&&(z[F].dispose(),delete z[F])}}this.render=function(A,D,z){if(f.enabled===!1||f.autoUpdate===!1&&f.needsUpdate===!1||A.length===0)return;let F=a.getRenderTarget(),O=a.getActiveCubeFace(),G=a.getActiveMipmapLevel(),B=a.state;B.setBlending(0),B.buffers.color.setClear(1,1,1,1),B.buffers.depth.setTest(!0),B.setScissorTest(!1);let Z=v!==3&&this.type===3,j=v===3&&this.type!==3;for(let q=0,W=A.length;q<W;q++){let re=A[q],ne=re.shadow;if(ne===void 0){console.warn("THREE.WebGLShadowMap:",re,"has no shadow.");continue}if(ne.autoUpdate===!1&&ne.needsUpdate===!1)continue;n.copy(ne.mapSize);let ge=ne.getFrameExtents();if(n.multiply(ge),r.copy(ne.mapSize),(n.x>h||n.y>h)&&(n.x>h&&(r.x=Math.floor(h/ge.x),n.x=r.x*ge.x,ne.mapSize.x=r.x),n.y>h&&(r.y=Math.floor(h/ge.y),n.y=r.y*ge.y,ne.mapSize.y=r.y)),ne.map===null||Z===!0||j===!0){let ae=this.type!==3?{minFilter:Bi,magFilter:Bi}:{};ne.map!==null&&ne.map.dispose(),ne.map=new Vi(n.x,n.y,ae),ne.map.texture.name=re.name+".shadowMap",ne.camera.updateProjectionMatrix()}a.setRenderTarget(ne.map),a.clear();let Ee=ne.getViewportCount();for(let ae=0;ae<Ee;ae++){let X=ne.getViewport(ae);s.set(r.x*X.x,r.y*X.y,r.x*X.z,r.y*X.w),B.viewport(s),ne.updateMatrices(re,ae),i=ne.getFrustum(),y(D,z,ne.camera,re,this.type)}ne.isPointLightShadow!==!0&&this.type===3&&g(ne,z),ne.needsUpdate=!1}v=this.type,f.needsUpdate=!1,a.setRenderTarget(F,O,G)}}var Ym={[Xp]:1,[Kp]:6,[$p]:7,[Jp]:5,[Yp]:0,[Qp]:2,[ef]:4,[Zp]:3};function Km(a,e){let t=new function(){let _=!1,k=new bt,C=null,Y=new bt(0,0,0,0);return{setMask:function(L){C===L||_||(a.colorMask(L,L,L,L),C=L)},setLocked:function(L){_=L},setClear:function(L,Q,$,le,_e){_e===!0&&(L*=le,Q*=le,$*=le),k.set(L,Q,$,le),Y.equals(k)===!1&&(a.clearColor(L,Q,$,le),Y.copy(k))},reset:function(){_=!1,C=null,Y.set(-1,0,0,0)}}},i=new function(){let _=!1,k=!1,C=null,Y=null,L=null;return{setReversed:function(Q){if(k!==Q){let $=e.get("EXT_clip_control");k?$.clipControlEXT($.LOWER_LEFT_EXT,$.ZERO_TO_ONE_EXT):$.clipControlEXT($.LOWER_LEFT_EXT,$.NEGATIVE_ONE_TO_ONE_EXT);let le=L;L=null,this.setClear(le)}k=Q},getReversed:function(){return k},setTest:function(Q){Q?ie(a.DEPTH_TEST):ue(a.DEPTH_TEST)},setMask:function(Q){C===Q||_||(a.depthMask(Q),C=Q)},setFunc:function(Q){if(k&&(Q=Ym[Q]),Y!==Q){switch(Q){case 0:a.depthFunc(a.NEVER);break;case 1:a.depthFunc(a.ALWAYS);break;case 2:a.depthFunc(a.LESS);break;case 3:default:a.depthFunc(a.LEQUAL);break;case 4:a.depthFunc(a.EQUAL);break;case 5:a.depthFunc(a.GEQUAL);break;case 6:a.depthFunc(a.GREATER);break;case 7:a.depthFunc(a.NOTEQUAL)}Y=Q}},setLocked:function(Q){_=Q},setClear:function(Q){L!==Q&&(k&&(Q=1-Q),a.clearDepth(Q),L=Q)},reset:function(){_=!1,C=null,Y=null,L=null,k=!1}}},n=new function(){let _=!1,k=null,C=null,Y=null,L=null,Q=null,$=null,le=null,_e=null;return{setTest:function(ve){_||(ve?ie(a.STENCIL_TEST):ue(a.STENCIL_TEST))},setMask:function(ve){k===ve||_||(a.stencilMask(ve),k=ve)},setFunc:function(ve,Ce,Oe){C===ve&&Y===Ce&&L===Oe||(a.stencilFunc(ve,Ce,Oe),C=ve,Y=Ce,L=Oe)},setOp:function(ve,Ce,Oe){Q===ve&&$===Ce&&le===Oe||(a.stencilOp(ve,Ce,Oe),Q=ve,$=Ce,le=Oe)},setLocked:function(ve){_=ve},setClear:function(ve){_e!==ve&&(a.clearStencil(ve),_e=ve)},reset:function(){_=!1,k=null,C=null,Y=null,L=null,Q=null,$=null,le=null,_e=null}}},r=new WeakMap,s=new WeakMap,o={},l={},c=new WeakMap,h=[],u=null,d=!1,p=null,m=null,x=null,f=null,v=null,g=null,b=null,y=new he(0,0,0),w=0,A=!1,D=null,z=null,F=null,O=null,G=null,B=a.getParameter(a.MAX_COMBINED_TEXTURE_IMAGE_UNITS),Z=!1,j=0,q=a.getParameter(a.VERSION);q.indexOf("WebGL")!==-1?(j=parseFloat(/^WebGL (\d)/.exec(q)[1]),Z=j>=1):q.indexOf("OpenGL ES")!==-1&&(j=parseFloat(/^OpenGL ES (\d)/.exec(q)[1]),Z=j>=2);let W=null,re={},ne=a.getParameter(a.SCISSOR_BOX),ge=a.getParameter(a.VIEWPORT),Ee=new bt().fromArray(ne),ae=new bt().fromArray(ge);function X(_,k,C,Y){let L=new Uint8Array(4),Q=a.createTexture();a.bindTexture(_,Q),a.texParameteri(_,a.TEXTURE_MIN_FILTER,a.NEAREST),a.texParameteri(_,a.TEXTURE_MAG_FILTER,a.NEAREST);for(let $=0;$<C;$++)_===a.TEXTURE_3D||_===a.TEXTURE_2D_ARRAY?a.texImage3D(k,0,a.RGBA,1,1,Y,0,a.RGBA,a.UNSIGNED_BYTE,L):a.texImage2D(k+$,0,a.RGBA,1,1,0,a.RGBA,a.UNSIGNED_BYTE,L);return Q}let xe={};function ie(_){o[_]!==!0&&(a.enable(_),o[_]=!0)}function ue(_){o[_]!==!1&&(a.disable(_),o[_]=!1)}xe[a.TEXTURE_2D]=X(a.TEXTURE_2D,a.TEXTURE_2D,1),xe[a.TEXTURE_CUBE_MAP]=X(a.TEXTURE_CUBE_MAP,a.TEXTURE_CUBE_MAP_POSITIVE_X,6),xe[a.TEXTURE_2D_ARRAY]=X(a.TEXTURE_2D_ARRAY,a.TEXTURE_2D_ARRAY,1,1),xe[a.TEXTURE_3D]=X(a.TEXTURE_3D,a.TEXTURE_3D,1,1),t.setClear(0,0,0,1),i.setClear(1),n.setClear(0),ie(a.DEPTH_TEST),i.setFunc(3),I(!1),M(1),ie(a.CULL_FACE),U(0);let E={[vn]:a.FUNC_ADD,[Ip]:a.FUNC_SUBTRACT,[Dp]:a.FUNC_REVERSE_SUBTRACT};E[103]=a.MIN,E[104]=a.MAX;let S={[Up]:a.ZERO,[Uo]:a.ONE,[Np]:a.SRC_COLOR,[Wl]:a.SRC_ALPHA,[Vp]:a.SRC_ALPHA_SATURATE,[Bp]:a.DST_COLOR,[Fp]:a.DST_ALPHA,[zp]:a.ONE_MINUS_SRC_COLOR,[jl]:a.ONE_MINUS_SRC_ALPHA,[Gp]:a.ONE_MINUS_DST_COLOR,[Op]:a.ONE_MINUS_DST_ALPHA,[Hp]:a.CONSTANT_COLOR,[qp]:a.ONE_MINUS_CONSTANT_COLOR,[Wp]:a.CONSTANT_ALPHA,[jp]:a.ONE_MINUS_CONSTANT_ALPHA};function U(_,k,C,Y,L,Q,$,le,_e,ve){if(_!==0){if(d===!1&&(ie(a.BLEND),d=!0),_===5)L=L||k,Q=Q||C,$=$||Y,k===m&&L===v||(a.blendEquationSeparate(E[k],E[L]),m=k,v=L),C===x&&Y===f&&Q===g&&$===b||(a.blendFuncSeparate(S[C],S[Y],S[Q],S[$]),x=C,f=Y,g=Q,b=$),le.equals(y)!==!1&&_e===w||(a.blendColor(le.r,le.g,le.b,_e),y.copy(le),w=_e),p=_,A=!1;else if(_!==p||ve!==A){if(m===vn&&v===vn||(a.blendEquation(a.FUNC_ADD),m=vn,v=vn),ve)switch(_){case 1:a.blendFuncSeparate(a.ONE,a.ONE_MINUS_SRC_ALPHA,a.ONE,a.ONE_MINUS_SRC_ALPHA);break;case 2:a.blendFunc(a.ONE,a.ONE);break;case 3:a.blendFuncSeparate(a.ZERO,a.ONE_MINUS_SRC_COLOR,a.ZERO,a.ONE);break;case 4:a.blendFuncSeparate(a.ZERO,a.SRC_COLOR,a.ZERO,a.SRC_ALPHA);break;default:console.error("THREE.WebGLState: Invalid blending: ",_)}else switch(_){case 1:a.blendFuncSeparate(a.SRC_ALPHA,a.ONE_MINUS_SRC_ALPHA,a.ONE,a.ONE_MINUS_SRC_ALPHA);break;case 2:a.blendFunc(a.SRC_ALPHA,a.ONE);break;case 3:a.blendFuncSeparate(a.ZERO,a.ONE_MINUS_SRC_COLOR,a.ZERO,a.ONE);break;case 4:a.blendFunc(a.ZERO,a.SRC_COLOR);break;default:console.error("THREE.WebGLState: Invalid blending: ",_)}x=null,f=null,g=null,b=null,y.set(0,0,0),w=0,p=_,A=ve}}else d===!0&&(ue(a.BLEND),d=!1)}function I(_){D!==_&&(_?a.frontFace(a.CW):a.frontFace(a.CCW),D=_)}function M(_){_!==0?(ie(a.CULL_FACE),_!==z&&(_===1?a.cullFace(a.BACK):_===2?a.cullFace(a.FRONT):a.cullFace(a.FRONT_AND_BACK))):ue(a.CULL_FACE),z=_}function T(_,k,C){_?(ie(a.POLYGON_OFFSET_FILL),O===k&&G===C||(a.polygonOffset(k,C),O=k,G=C)):ue(a.POLYGON_OFFSET_FILL)}return{buffers:{color:t,depth:i,stencil:n},enable:ie,disable:ue,bindFramebuffer:function(_,k){return l[_]!==k&&(a.bindFramebuffer(_,k),l[_]=k,_===a.DRAW_FRAMEBUFFER&&(l[a.FRAMEBUFFER]=k),_===a.FRAMEBUFFER&&(l[a.DRAW_FRAMEBUFFER]=k),!0)},drawBuffers:function(_,k){let C=h,Y=!1;if(_){C=c.get(k),C===void 0&&(C=[],c.set(k,C));let L=_.textures;if(C.length!==L.length||C[0]!==a.COLOR_ATTACHMENT0){for(let Q=0,$=L.length;Q<$;Q++)C[Q]=a.COLOR_ATTACHMENT0+Q;C.length=L.length,Y=!0}}else C[0]!==a.BACK&&(C[0]=a.BACK,Y=!0);Y&&a.drawBuffers(C)},useProgram:function(_){return u!==_&&(a.useProgram(_),u=_,!0)},setBlending:U,setMaterial:function(_,k){_.side===2?ue(a.CULL_FACE):ie(a.CULL_FACE);let C=_.side===1;k&&(C=!C),I(C),_.blending===1&&_.transparent===!1?U(0):U(_.blending,_.blendEquation,_.blendSrc,_.blendDst,_.blendEquationAlpha,_.blendSrcAlpha,_.blendDstAlpha,_.blendColor,_.blendAlpha,_.premultipliedAlpha),i.setFunc(_.depthFunc),i.setTest(_.depthTest),i.setMask(_.depthWrite),t.setMask(_.colorWrite);let Y=_.stencilWrite;n.setTest(Y),Y&&(n.setMask(_.stencilWriteMask),n.setFunc(_.stencilFunc,_.stencilRef,_.stencilFuncMask),n.setOp(_.stencilFail,_.stencilZFail,_.stencilZPass)),T(_.polygonOffset,_.polygonOffsetFactor,_.polygonOffsetUnits),_.alphaToCoverage===!0?ie(a.SAMPLE_ALPHA_TO_COVERAGE):ue(a.SAMPLE_ALPHA_TO_COVERAGE)},setFlipSided:I,setCullFace:M,setLineWidth:function(_){_!==F&&(Z&&a.lineWidth(_),F=_)},setPolygonOffset:T,setScissorTest:function(_){_?ie(a.SCISSOR_TEST):ue(a.SCISSOR_TEST)},activeTexture:function(_){_===void 0&&(_=a.TEXTURE0+B-1),W!==_&&(a.activeTexture(_),W=_)},bindTexture:function(_,k,C){C===void 0&&(C=W===null?a.TEXTURE0+B-1:W);let Y=re[C];Y===void 0&&(Y={type:void 0,texture:void 0},re[C]=Y),Y.type===_&&Y.texture===k||(W!==C&&(a.activeTexture(C),W=C),a.bindTexture(_,k||xe[_]),Y.type=_,Y.texture=k)},unbindTexture:function(){let _=re[W];_!==void 0&&_.type!==void 0&&(a.bindTexture(_.type,null),_.type=void 0,_.texture=void 0)},compressedTexImage2D:function(){try{a.compressedTexImage2D.apply(a,arguments)}catch(_){console.error("THREE.WebGLState:",_)}},compressedTexImage3D:function(){try{a.compressedTexImage3D.apply(a,arguments)}catch(_){console.error("THREE.WebGLState:",_)}},texImage2D:function(){try{a.texImage2D.apply(a,arguments)}catch(_){console.error("THREE.WebGLState:",_)}},texImage3D:function(){try{a.texImage3D.apply(a,arguments)}catch(_){console.error("THREE.WebGLState:",_)}},updateUBOMapping:function(_,k){let C=s.get(k);C===void 0&&(C=new WeakMap,s.set(k,C));let Y=C.get(_);Y===void 0&&(Y=a.getUniformBlockIndex(k,_.name),C.set(_,Y))},uniformBlockBinding:function(_,k){let C=s.get(k).get(_);r.get(k)!==C&&(a.uniformBlockBinding(k,C,_.__bindingPointIndex),r.set(k,C))},texStorage2D:function(){try{a.texStorage2D.apply(a,arguments)}catch(_){console.error("THREE.WebGLState:",_)}},texStorage3D:function(){try{a.texStorage3D.apply(a,arguments)}catch(_){console.error("THREE.WebGLState:",_)}},texSubImage2D:function(){try{a.texSubImage2D.apply(a,arguments)}catch(_){console.error("THREE.WebGLState:",_)}},texSubImage3D:function(){try{a.texSubImage3D.apply(a,arguments)}catch(_){console.error("THREE.WebGLState:",_)}},compressedTexSubImage2D:function(){try{a.compressedTexSubImage2D.apply(a,arguments)}catch(_){console.error("THREE.WebGLState:",_)}},compressedTexSubImage3D:function(){try{a.compressedTexSubImage3D.apply(a,arguments)}catch(_){console.error("THREE.WebGLState:",_)}},scissor:function(_){Ee.equals(_)===!1&&(a.scissor(_.x,_.y,_.z,_.w),Ee.copy(_))},viewport:function(_){ae.equals(_)===!1&&(a.viewport(_.x,_.y,_.z,_.w),ae.copy(_))},reset:function(){a.disable(a.BLEND),a.disable(a.CULL_FACE),a.disable(a.DEPTH_TEST),a.disable(a.POLYGON_OFFSET_FILL),a.disable(a.SCISSOR_TEST),a.disable(a.STENCIL_TEST),a.disable(a.SAMPLE_ALPHA_TO_COVERAGE),a.blendEquation(a.FUNC_ADD),a.blendFunc(a.ONE,a.ZERO),a.blendFuncSeparate(a.ONE,a.ZERO,a.ONE,a.ZERO),a.blendColor(0,0,0,0),a.colorMask(!0,!0,!0,!0),a.clearColor(0,0,0,0),a.depthMask(!0),a.depthFunc(a.LESS),i.setReversed(!1),a.clearDepth(1),a.stencilMask(4294967295),a.stencilFunc(a.ALWAYS,0,4294967295),a.stencilOp(a.KEEP,a.KEEP,a.KEEP),a.clearStencil(0),a.cullFace(a.BACK),a.frontFace(a.CCW),a.polygonOffset(0,0),a.activeTexture(a.TEXTURE0),a.bindFramebuffer(a.FRAMEBUFFER,null),a.bindFramebuffer(a.DRAW_FRAMEBUFFER,null),a.bindFramebuffer(a.READ_FRAMEBUFFER,null),a.useProgram(null),a.lineWidth(1),a.scissor(0,0,a.canvas.width,a.canvas.height),a.viewport(0,0,a.canvas.width,a.canvas.height),o={},W=null,re={},l={},c=new WeakMap,h=[],u=null,d=!1,p=null,m=null,x=null,f=null,v=null,g=null,b=null,y=new he(0,0,0),w=0,A=!1,D=null,z=null,F=null,O=null,G=null,Ee.set(0,0,a.canvas.width,a.canvas.height),ae.set(0,0,a.canvas.width,a.canvas.height),t.reset(),i.reset(),n.reset()}}}function Xu(a,e,t,i){let n=(function(r){switch(r){case Nn:case bd:return{byteLength:1,components:1};case Br:case xd:case pa:return{byteLength:2,components:1};case vh:case bh:return{byteLength:2,components:4};case ta:case gh:case Ji:return{byteLength:4,components:1};case yd:return{byteLength:4,components:3}}throw new Error(`Unknown texture type ${r}.`)})(i);switch(t){case _d:case Md:return a*e;case Sd:return a*e*2;case xh:case yh:return a*e/n.components*n.byteLength;case Td:case _h:return a*e*2/n.components*n.byteLength;case zo:return a*e*3/n.components*n.byteLength;case $i:case Mh:return a*e*4/n.components*n.byteLength;case eo:case to:return Math.floor((a+3)/4)*Math.floor((e+3)/4)*8;case io:case no:return Math.floor((a+3)/4)*Math.floor((e+3)/4)*16;case $l:case Ql:return Math.max(a,16)*Math.max(e,8)/4;case Jl:case Zl:return Math.max(a,8)*Math.max(e,8)/2;case ec:case tc:return Math.floor((a+3)/4)*Math.floor((e+3)/4)*8;case ic:case nc:return Math.floor((a+3)/4)*Math.floor((e+3)/4)*16;case ac:return Math.floor((a+4)/5)*Math.floor((e+3)/4)*16;case rc:return Math.floor((a+4)/5)*Math.floor((e+4)/5)*16;case sc:return Math.floor((a+5)/6)*Math.floor((e+4)/5)*16;case oc:return Math.floor((a+5)/6)*Math.floor((e+5)/6)*16;case lc:return Math.floor((a+7)/8)*Math.floor((e+4)/5)*16;case cc:return Math.floor((a+7)/8)*Math.floor((e+5)/6)*16;case hc:return Math.floor((a+7)/8)*Math.floor((e+7)/8)*16;case uc:return Math.floor((a+9)/10)*Math.floor((e+4)/5)*16;case dc:return Math.floor((a+9)/10)*Math.floor((e+5)/6)*16;case pc:return Math.floor((a+9)/10)*Math.floor((e+7)/8)*16;case fc:return Math.floor((a+9)/10)*Math.floor((e+9)/10)*16;case mc:return Math.floor((a+11)/12)*Math.floor((e+9)/10)*16;case gc:return Math.floor((a+11)/12)*Math.floor((e+11)/12)*16;case ao:case vc:case bc:return Math.ceil(a/4)*Math.ceil(e/4)*16;case wd:case xc:return Math.ceil(a/4)*Math.ceil(e/4)*8;case yc:case _c:return Math.ceil(a/4)*Math.ceil(e/4)*16}throw new Error(`Unable to determine texture byte length for ${t} format.`)}function Jm(a,e,t,i,n,r,s){let o=e.has("WEBGL_multisampled_render_to_texture")?e.get("WEBGL_multisampled_render_to_texture"):null,l=typeof navigator<"u"&&/OculusBrowser/g.test(navigator.userAgent),c=new fe,h=new WeakMap,u,d=new WeakMap,p=!1;try{p=typeof OffscreenCanvas<"u"&&new OffscreenCanvas(1,1).getContext("2d")!==null}catch{}function m(E,S){return p?new OffscreenCanvas(E,S):Vr("canvas")}function x(E,S,U){let I=1,M=ue(E);if((M.width>U||M.height>U)&&(I=U/Math.max(M.width,M.height)),I<1){if(typeof HTMLImageElement<"u"&&E instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&E instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&E instanceof ImageBitmap||typeof VideoFrame<"u"&&E instanceof VideoFrame){let T=Math.floor(I*M.width),_=Math.floor(I*M.height);u===void 0&&(u=m(T,_));let k=S?m(T,_):u;return k.width=T,k.height=_,k.getContext("2d").drawImage(E,0,0,T,_),console.warn("THREE.WebGLRenderer: Texture has been resized from ("+M.width+"x"+M.height+") to ("+T+"x"+_+")."),k}return"data"in E&&console.warn("THREE.WebGLRenderer: Image in DataTexture is too big ("+M.width+"x"+M.height+")."),E}return E}function f(E){return E.generateMipmaps}function v(E){a.generateMipmap(E)}function g(E){return E.isWebGLCubeRenderTarget?a.TEXTURE_CUBE_MAP:E.isWebGL3DRenderTarget?a.TEXTURE_3D:E.isWebGLArrayRenderTarget||E.isCompressedArrayTexture?a.TEXTURE_2D_ARRAY:a.TEXTURE_2D}function b(E,S,U,I,M=!1){if(E!==null){if(a[E]!==void 0)return a[E];console.warn("THREE.WebGLRenderer: Attempt to use non-existing WebGL internal format '"+E+"'")}let T=S;if(S===a.RED&&(U===a.FLOAT&&(T=a.R32F),U===a.HALF_FLOAT&&(T=a.R16F),U===a.UNSIGNED_BYTE&&(T=a.R8)),S===a.RED_INTEGER&&(U===a.UNSIGNED_BYTE&&(T=a.R8UI),U===a.UNSIGNED_SHORT&&(T=a.R16UI),U===a.UNSIGNED_INT&&(T=a.R32UI),U===a.BYTE&&(T=a.R8I),U===a.SHORT&&(T=a.R16I),U===a.INT&&(T=a.R32I)),S===a.RG&&(U===a.FLOAT&&(T=a.RG32F),U===a.HALF_FLOAT&&(T=a.RG16F),U===a.UNSIGNED_BYTE&&(T=a.RG8)),S===a.RG_INTEGER&&(U===a.UNSIGNED_BYTE&&(T=a.RG8UI),U===a.UNSIGNED_SHORT&&(T=a.RG16UI),U===a.UNSIGNED_INT&&(T=a.RG32UI),U===a.BYTE&&(T=a.RG8I),U===a.SHORT&&(T=a.RG16I),U===a.INT&&(T=a.RG32I)),S===a.RGB_INTEGER&&(U===a.UNSIGNED_BYTE&&(T=a.RGB8UI),U===a.UNSIGNED_SHORT&&(T=a.RGB16UI),U===a.UNSIGNED_INT&&(T=a.RGB32UI),U===a.BYTE&&(T=a.RGB8I),U===a.SHORT&&(T=a.RGB16I),U===a.INT&&(T=a.RGB32I)),S===a.RGBA_INTEGER&&(U===a.UNSIGNED_BYTE&&(T=a.RGBA8UI),U===a.UNSIGNED_SHORT&&(T=a.RGBA16UI),U===a.UNSIGNED_INT&&(T=a.RGBA32UI),U===a.BYTE&&(T=a.RGBA8I),U===a.SHORT&&(T=a.RGBA16I),U===a.INT&&(T=a.RGBA32I)),S===a.RGB&&U===a.UNSIGNED_INT_5_9_9_9_REV&&(T=a.RGB9_E5),S===a.RGBA){let _=M?Fo:mt.getTransfer(I);U===a.FLOAT&&(T=a.RGBA32F),U===a.HALF_FLOAT&&(T=a.RGBA16F),U===a.UNSIGNED_BYTE&&(T=_===St?a.SRGB8_ALPHA8:a.RGBA8),U===a.UNSIGNED_SHORT_4_4_4_4&&(T=a.RGBA4),U===a.UNSIGNED_SHORT_5_5_5_1&&(T=a.RGB5_A1)}return T!==a.R16F&&T!==a.R32F&&T!==a.RG16F&&T!==a.RG32F&&T!==a.RGBA16F&&T!==a.RGBA32F||e.get("EXT_color_buffer_float"),T}function y(E,S){let U;return E?S===null||S===ta||S===Wa?U=a.DEPTH24_STENCIL8:S===Ji?U=a.DEPTH32F_STENCIL8:S===Br&&(U=a.DEPTH24_STENCIL8,console.warn("DepthTexture: 16 bit depth attachment is not supported with stencil. Using 24-bit attachment.")):S===null||S===ta||S===Wa?U=a.DEPTH_COMPONENT24:S===Ji?U=a.DEPTH_COMPONENT32F:S===Br&&(U=a.DEPTH_COMPONENT16),U}function w(E,S){return f(E)===!0||E.isFramebufferTexture&&E.minFilter!==Bi&&E.minFilter!==Oi?Math.log2(Math.max(S.width,S.height))+1:E.mipmaps!==void 0&&E.mipmaps.length>0?E.mipmaps.length:E.isCompressedTexture&&Array.isArray(E.image)?S.mipmaps.length:1}function A(E){let S=E.target;S.removeEventListener("dispose",A),(function(U){let I=i.get(U);if(I.__webglInit===void 0)return;let M=U.source,T=d.get(M);if(T){let _=T[I.__cacheKey];_.usedTimes--,_.usedTimes===0&&z(U),Object.keys(T).length===0&&d.delete(M)}i.remove(U)})(S),S.isVideoTexture&&h.delete(S)}function D(E){let S=E.target;S.removeEventListener("dispose",D),(function(U){let I=i.get(U);if(U.depthTexture&&(U.depthTexture.dispose(),i.remove(U.depthTexture)),U.isWebGLCubeRenderTarget)for(let T=0;T<6;T++){if(Array.isArray(I.__webglFramebuffer[T]))for(let _=0;_<I.__webglFramebuffer[T].length;_++)a.deleteFramebuffer(I.__webglFramebuffer[T][_]);else a.deleteFramebuffer(I.__webglFramebuffer[T]);I.__webglDepthbuffer&&a.deleteRenderbuffer(I.__webglDepthbuffer[T])}else{if(Array.isArray(I.__webglFramebuffer))for(let T=0;T<I.__webglFramebuffer.length;T++)a.deleteFramebuffer(I.__webglFramebuffer[T]);else a.deleteFramebuffer(I.__webglFramebuffer);if(I.__webglDepthbuffer&&a.deleteRenderbuffer(I.__webglDepthbuffer),I.__webglMultisampledFramebuffer&&a.deleteFramebuffer(I.__webglMultisampledFramebuffer),I.__webglColorRenderbuffer)for(let T=0;T<I.__webglColorRenderbuffer.length;T++)I.__webglColorRenderbuffer[T]&&a.deleteRenderbuffer(I.__webglColorRenderbuffer[T]);I.__webglDepthRenderbuffer&&a.deleteRenderbuffer(I.__webglDepthRenderbuffer)}let M=U.textures;for(let T=0,_=M.length;T<_;T++){let k=i.get(M[T]);k.__webglTexture&&(a.deleteTexture(k.__webglTexture),s.memory.textures--),i.remove(M[T])}i.remove(U)})(S)}function z(E){let S=i.get(E);a.deleteTexture(S.__webglTexture);let U=E.source;delete d.get(U)[S.__cacheKey],s.memory.textures--}let F=0;function O(E,S){let U=i.get(E);if(E.isVideoTexture&&(function(I){let M=s.render.frame;h.get(I)!==M&&(h.set(I,M),I.update())})(E),E.isRenderTargetTexture===!1&&E.version>0&&U.__version!==E.version){let I=E.image;if(I===null)console.warn("THREE.WebGLRenderer: Texture marked for update but no image data found.");else{if(I.complete!==!1)return void W(U,E,S);console.warn("THREE.WebGLRenderer: Texture marked for update but image is incomplete")}}t.bindTexture(a.TEXTURE_2D,U.__webglTexture,a.TEXTURE0+S)}let G={[yn]:a.REPEAT,[Or]:a.CLAMP_TO_EDGE,[Kl]:a.MIRRORED_REPEAT},B={[Bi]:a.NEAREST,[tf]:a.NEAREST_MIPMAP_NEAREST,[bs]:a.NEAREST_MIPMAP_LINEAR,[Oi]:a.LINEAR,[ll]:a.LINEAR_MIPMAP_NEAREST,[Fa]:a.LINEAR_MIPMAP_LINEAR},Z={[nf]:a.NEVER,[hf]:a.ALWAYS,[af]:a.LESS,[sf]:a.LEQUAL,[rf]:a.EQUAL,[cf]:a.GEQUAL,[of]:a.GREATER,[lf]:a.NOTEQUAL};function j(E,S){if(S.type!==Ji||e.has("OES_texture_float_linear")!==!1||S.magFilter!==Oi&&S.magFilter!==ll&&S.magFilter!==bs&&S.magFilter!==Fa&&S.minFilter!==Oi&&S.minFilter!==ll&&S.minFilter!==bs&&S.minFilter!==Fa||console.warn("THREE.WebGLRenderer: Unable to use linear filtering with floating point textures. OES_texture_float_linear not supported on this device."),a.texParameteri(E,a.TEXTURE_WRAP_S,G[S.wrapS]),a.texParameteri(E,a.TEXTURE_WRAP_T,G[S.wrapT]),E!==a.TEXTURE_3D&&E!==a.TEXTURE_2D_ARRAY||a.texParameteri(E,a.TEXTURE_WRAP_R,G[S.wrapR]),a.texParameteri(E,a.TEXTURE_MAG_FILTER,B[S.magFilter]),a.texParameteri(E,a.TEXTURE_MIN_FILTER,B[S.minFilter]),S.compareFunction&&(a.texParameteri(E,a.TEXTURE_COMPARE_MODE,a.COMPARE_REF_TO_TEXTURE),a.texParameteri(E,a.TEXTURE_COMPARE_FUNC,Z[S.compareFunction])),e.has("EXT_texture_filter_anisotropic")===!0){if(S.magFilter===Bi||S.minFilter!==bs&&S.minFilter!==Fa||S.type===Ji&&e.has("OES_texture_float_linear")===!1)return;if(S.anisotropy>1||i.get(S).__currentAnisotropy){let U=e.get("EXT_texture_filter_anisotropic");a.texParameterf(E,U.TEXTURE_MAX_ANISOTROPY_EXT,Math.min(S.anisotropy,n.getMaxAnisotropy())),i.get(S).__currentAnisotropy=S.anisotropy}}}function q(E,S){let U=!1;E.__webglInit===void 0&&(E.__webglInit=!0,S.addEventListener("dispose",A));let I=S.source,M=d.get(I);M===void 0&&(M={},d.set(I,M));let T=(function(_){let k=[];return k.push(_.wrapS),k.push(_.wrapT),k.push(_.wrapR||0),k.push(_.magFilter),k.push(_.minFilter),k.push(_.anisotropy),k.push(_.internalFormat),k.push(_.format),k.push(_.type),k.push(_.generateMipmaps),k.push(_.premultiplyAlpha),k.push(_.flipY),k.push(_.unpackAlignment),k.push(_.colorSpace),k.join()})(S);if(T!==E.__cacheKey){M[T]===void 0&&(M[T]={texture:a.createTexture(),usedTimes:0},s.memory.textures++,U=!0),M[T].usedTimes++;let _=M[E.__cacheKey];_!==void 0&&(M[E.__cacheKey].usedTimes--,_.usedTimes===0&&z(S)),E.__cacheKey=T,E.__webglTexture=M[T].texture}return U}function W(E,S,U){let I=a.TEXTURE_2D;(S.isDataArrayTexture||S.isCompressedArrayTexture)&&(I=a.TEXTURE_2D_ARRAY),S.isData3DTexture&&(I=a.TEXTURE_3D);let M=q(E,S),T=S.source;t.bindTexture(I,E.__webglTexture,a.TEXTURE0+U);let _=i.get(T);if(T.version!==_.__version||M===!0){t.activeTexture(a.TEXTURE0+U);let k=mt.getPrimaries(mt.workingColorSpace),C=S.colorSpace===za?null:mt.getPrimaries(S.colorSpace),Y=S.colorSpace===za||k===C?a.NONE:a.BROWSER_DEFAULT_WEBGL;a.pixelStorei(a.UNPACK_FLIP_Y_WEBGL,S.flipY),a.pixelStorei(a.UNPACK_PREMULTIPLY_ALPHA_WEBGL,S.premultiplyAlpha),a.pixelStorei(a.UNPACK_ALIGNMENT,S.unpackAlignment),a.pixelStorei(a.UNPACK_COLORSPACE_CONVERSION_WEBGL,Y);let L=x(S.image,!1,n.maxTextureSize);L=ie(S,L);let Q=r.convert(S.format,S.colorSpace),$=r.convert(S.type),le,_e=b(S.internalFormat,Q,$,S.colorSpace,S.isVideoTexture);j(I,S);let ve=S.mipmaps,Ce=S.isVideoTexture!==!0,Oe=_.__version===void 0||M===!0,He=T.dataReady,We=w(S,L);if(S.isDepthTexture)_e=y(S.format===ja,S.type),Oe&&(Ce?t.texStorage2D(a.TEXTURE_2D,1,_e,L.width,L.height):t.texImage2D(a.TEXTURE_2D,0,_e,L.width,L.height,0,Q,$,null));else if(S.isDataTexture)if(ve.length>0){Ce&&Oe&&t.texStorage2D(a.TEXTURE_2D,We,_e,ve[0].width,ve[0].height);for(let Le=0,Xe=ve.length;Le<Xe;Le++)le=ve[Le],Ce?He&&t.texSubImage2D(a.TEXTURE_2D,Le,0,0,le.width,le.height,Q,$,le.data):t.texImage2D(a.TEXTURE_2D,Le,_e,le.width,le.height,0,Q,$,le.data);S.generateMipmaps=!1}else Ce?(Oe&&t.texStorage2D(a.TEXTURE_2D,We,_e,L.width,L.height),He&&t.texSubImage2D(a.TEXTURE_2D,0,0,0,L.width,L.height,Q,$,L.data)):t.texImage2D(a.TEXTURE_2D,0,_e,L.width,L.height,0,Q,$,L.data);else if(S.isCompressedTexture)if(S.isCompressedArrayTexture){Ce&&Oe&&t.texStorage3D(a.TEXTURE_2D_ARRAY,We,_e,ve[0].width,ve[0].height,L.depth);for(let Le=0,Xe=ve.length;Le<Xe;Le++)if(le=ve[Le],S.format!==$i)if(Q!==null)if(Ce){if(He)if(S.layerUpdates.size>0){let J=Xu(le.width,le.height,S.format,S.type);for(let ce of S.layerUpdates){let oe=le.data.subarray(ce*J/le.data.BYTES_PER_ELEMENT,(ce+1)*J/le.data.BYTES_PER_ELEMENT);t.compressedTexSubImage3D(a.TEXTURE_2D_ARRAY,Le,0,0,ce,le.width,le.height,1,Q,oe)}S.clearLayerUpdates()}else t.compressedTexSubImage3D(a.TEXTURE_2D_ARRAY,Le,0,0,0,le.width,le.height,L.depth,Q,le.data)}else t.compressedTexImage3D(a.TEXTURE_2D_ARRAY,Le,_e,le.width,le.height,L.depth,0,le.data,0,0);else console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .uploadTexture()");else Ce?He&&t.texSubImage3D(a.TEXTURE_2D_ARRAY,Le,0,0,0,le.width,le.height,L.depth,Q,$,le.data):t.texImage3D(a.TEXTURE_2D_ARRAY,Le,_e,le.width,le.height,L.depth,0,Q,$,le.data)}else{Ce&&Oe&&t.texStorage2D(a.TEXTURE_2D,We,_e,ve[0].width,ve[0].height);for(let Le=0,Xe=ve.length;Le<Xe;Le++)le=ve[Le],S.format!==$i?Q!==null?Ce?He&&t.compressedTexSubImage2D(a.TEXTURE_2D,Le,0,0,le.width,le.height,Q,le.data):t.compressedTexImage2D(a.TEXTURE_2D,Le,_e,le.width,le.height,0,le.data):console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .uploadTexture()"):Ce?He&&t.texSubImage2D(a.TEXTURE_2D,Le,0,0,le.width,le.height,Q,$,le.data):t.texImage2D(a.TEXTURE_2D,Le,_e,le.width,le.height,0,Q,$,le.data)}else if(S.isDataArrayTexture)if(Ce){if(Oe&&t.texStorage3D(a.TEXTURE_2D_ARRAY,We,_e,L.width,L.height,L.depth),He)if(S.layerUpdates.size>0){let Le=Xu(L.width,L.height,S.format,S.type);for(let Xe of S.layerUpdates){let J=L.data.subarray(Xe*Le/L.data.BYTES_PER_ELEMENT,(Xe+1)*Le/L.data.BYTES_PER_ELEMENT);t.texSubImage3D(a.TEXTURE_2D_ARRAY,0,0,0,Xe,L.width,L.height,1,Q,$,J)}S.clearLayerUpdates()}else t.texSubImage3D(a.TEXTURE_2D_ARRAY,0,0,0,0,L.width,L.height,L.depth,Q,$,L.data)}else t.texImage3D(a.TEXTURE_2D_ARRAY,0,_e,L.width,L.height,L.depth,0,Q,$,L.data);else if(S.isData3DTexture)Ce?(Oe&&t.texStorage3D(a.TEXTURE_3D,We,_e,L.width,L.height,L.depth),He&&t.texSubImage3D(a.TEXTURE_3D,0,0,0,0,L.width,L.height,L.depth,Q,$,L.data)):t.texImage3D(a.TEXTURE_3D,0,_e,L.width,L.height,L.depth,0,Q,$,L.data);else if(S.isFramebufferTexture){if(Oe)if(Ce)t.texStorage2D(a.TEXTURE_2D,We,_e,L.width,L.height);else{let Le=L.width,Xe=L.height;for(let J=0;J<We;J++)t.texImage2D(a.TEXTURE_2D,J,_e,Le,Xe,0,Q,$,null),Le>>=1,Xe>>=1}}else if(ve.length>0){if(Ce&&Oe){let Le=ue(ve[0]);t.texStorage2D(a.TEXTURE_2D,We,_e,Le.width,Le.height)}for(let Le=0,Xe=ve.length;Le<Xe;Le++)le=ve[Le],Ce?He&&t.texSubImage2D(a.TEXTURE_2D,Le,0,0,Q,$,le):t.texImage2D(a.TEXTURE_2D,Le,_e,Q,$,le);S.generateMipmaps=!1}else if(Ce){if(Oe){let Le=ue(L);t.texStorage2D(a.TEXTURE_2D,We,_e,Le.width,Le.height)}He&&t.texSubImage2D(a.TEXTURE_2D,0,0,0,Q,$,L)}else t.texImage2D(a.TEXTURE_2D,0,_e,Q,$,L);f(S)&&v(I),_.__version=T.version,S.onUpdate&&S.onUpdate(S)}E.__version=S.version}function re(E,S,U,I,M,T){let _=r.convert(U.format,U.colorSpace),k=r.convert(U.type),C=b(U.internalFormat,_,k,U.colorSpace),Y=i.get(S),L=i.get(U);if(L.__renderTarget=S,!Y.__hasExternalTextures){let Q=Math.max(1,S.width>>T),$=Math.max(1,S.height>>T);M===a.TEXTURE_3D||M===a.TEXTURE_2D_ARRAY?t.texImage3D(M,T,C,Q,$,S.depth,0,_,k,null):t.texImage2D(M,T,C,Q,$,0,_,k,null)}t.bindFramebuffer(a.FRAMEBUFFER,E),xe(S)?o.framebufferTexture2DMultisampleEXT(a.FRAMEBUFFER,I,M,L.__webglTexture,0,X(S)):(M===a.TEXTURE_2D||M>=a.TEXTURE_CUBE_MAP_POSITIVE_X&&M<=a.TEXTURE_CUBE_MAP_NEGATIVE_Z)&&a.framebufferTexture2D(a.FRAMEBUFFER,I,M,L.__webglTexture,T),t.bindFramebuffer(a.FRAMEBUFFER,null)}function ne(E,S,U){if(a.bindRenderbuffer(a.RENDERBUFFER,E),S.depthBuffer){let I=S.depthTexture,M=I&&I.isDepthTexture?I.type:null,T=y(S.stencilBuffer,M),_=S.stencilBuffer?a.DEPTH_STENCIL_ATTACHMENT:a.DEPTH_ATTACHMENT,k=X(S);xe(S)?o.renderbufferStorageMultisampleEXT(a.RENDERBUFFER,k,T,S.width,S.height):U?a.renderbufferStorageMultisample(a.RENDERBUFFER,k,T,S.width,S.height):a.renderbufferStorage(a.RENDERBUFFER,T,S.width,S.height),a.framebufferRenderbuffer(a.FRAMEBUFFER,_,a.RENDERBUFFER,E)}else{let I=S.textures;for(let M=0;M<I.length;M++){let T=I[M],_=r.convert(T.format,T.colorSpace),k=r.convert(T.type),C=b(T.internalFormat,_,k,T.colorSpace),Y=X(S);U&&xe(S)===!1?a.renderbufferStorageMultisample(a.RENDERBUFFER,Y,C,S.width,S.height):xe(S)?o.renderbufferStorageMultisampleEXT(a.RENDERBUFFER,Y,C,S.width,S.height):a.renderbufferStorage(a.RENDERBUFFER,C,S.width,S.height)}}a.bindRenderbuffer(a.RENDERBUFFER,null)}function ge(E){let S=i.get(E),U=E.isWebGLCubeRenderTarget===!0;if(S.__boundDepthTexture!==E.depthTexture){let I=E.depthTexture;if(S.__depthDisposeCallback&&S.__depthDisposeCallback(),I){let M=()=>{delete S.__boundDepthTexture,delete S.__depthDisposeCallback,I.removeEventListener("dispose",M)};I.addEventListener("dispose",M),S.__depthDisposeCallback=M}S.__boundDepthTexture=I}if(E.depthTexture&&!S.__autoAllocateDepthBuffer){if(U)throw new Error("target.depthTexture not supported in Cube render targets");(function(I,M){if(M&&M.isWebGLCubeRenderTarget)throw new Error("Depth Texture with cube render targets is not supported");if(t.bindFramebuffer(a.FRAMEBUFFER,I),!M.depthTexture||!M.depthTexture.isDepthTexture)throw new Error("renderTarget.depthTexture must be an instance of THREE.DepthTexture");let T=i.get(M.depthTexture);T.__renderTarget=M,T.__webglTexture&&M.depthTexture.image.width===M.width&&M.depthTexture.image.height===M.height||(M.depthTexture.image.width=M.width,M.depthTexture.image.height=M.height,M.depthTexture.needsUpdate=!0),O(M.depthTexture,0);let _=T.__webglTexture,k=X(M);if(M.depthTexture.format===Gr)xe(M)?o.framebufferTexture2DMultisampleEXT(a.FRAMEBUFFER,a.DEPTH_ATTACHMENT,a.TEXTURE_2D,_,0,k):a.framebufferTexture2D(a.FRAMEBUFFER,a.DEPTH_ATTACHMENT,a.TEXTURE_2D,_,0);else{if(M.depthTexture.format!==ja)throw new Error("Unknown depthTexture format");xe(M)?o.framebufferTexture2DMultisampleEXT(a.FRAMEBUFFER,a.DEPTH_STENCIL_ATTACHMENT,a.TEXTURE_2D,_,0,k):a.framebufferTexture2D(a.FRAMEBUFFER,a.DEPTH_STENCIL_ATTACHMENT,a.TEXTURE_2D,_,0)}})(S.__webglFramebuffer,E)}else if(U){S.__webglDepthbuffer=[];for(let I=0;I<6;I++)if(t.bindFramebuffer(a.FRAMEBUFFER,S.__webglFramebuffer[I]),S.__webglDepthbuffer[I]===void 0)S.__webglDepthbuffer[I]=a.createRenderbuffer(),ne(S.__webglDepthbuffer[I],E,!1);else{let M=E.stencilBuffer?a.DEPTH_STENCIL_ATTACHMENT:a.DEPTH_ATTACHMENT,T=S.__webglDepthbuffer[I];a.bindRenderbuffer(a.RENDERBUFFER,T),a.framebufferRenderbuffer(a.FRAMEBUFFER,M,a.RENDERBUFFER,T)}}else if(t.bindFramebuffer(a.FRAMEBUFFER,S.__webglFramebuffer),S.__webglDepthbuffer===void 0)S.__webglDepthbuffer=a.createRenderbuffer(),ne(S.__webglDepthbuffer,E,!1);else{let I=E.stencilBuffer?a.DEPTH_STENCIL_ATTACHMENT:a.DEPTH_ATTACHMENT,M=S.__webglDepthbuffer;a.bindRenderbuffer(a.RENDERBUFFER,M),a.framebufferRenderbuffer(a.FRAMEBUFFER,I,a.RENDERBUFFER,M)}t.bindFramebuffer(a.FRAMEBUFFER,null)}let Ee=[],ae=[];function X(E){return Math.min(n.maxSamples,E.samples)}function xe(E){let S=i.get(E);return E.samples>0&&e.has("WEBGL_multisampled_render_to_texture")===!0&&S.__useRenderToTexture!==!1}function ie(E,S){let U=E.colorSpace,I=E.format,M=E.type;return E.isCompressedTexture===!0||E.isVideoTexture===!0||U!==ar&&U!==za&&(mt.getTransfer(U)===St?I===$i&&M===Nn||console.warn("THREE.WebGLTextures: sRGB encoded textures have to use RGBAFormat and UnsignedByteType."):console.error("THREE.WebGLTextures: Unsupported texture color space:",U)),S}function ue(E){return typeof HTMLImageElement<"u"&&E instanceof HTMLImageElement?(c.width=E.naturalWidth||E.width,c.height=E.naturalHeight||E.height):typeof VideoFrame<"u"&&E instanceof VideoFrame?(c.width=E.displayWidth,c.height=E.displayHeight):(c.width=E.width,c.height=E.height),c}this.allocateTextureUnit=function(){let E=F;return E>=n.maxTextures&&console.warn("THREE.WebGLTextures: Trying to use "+E+" texture units while this GPU supports only "+n.maxTextures),F+=1,E},this.resetTextureUnits=function(){F=0},this.setTexture2D=O,this.setTexture2DArray=function(E,S){let U=i.get(E);E.version>0&&U.__version!==E.version?W(U,E,S):t.bindTexture(a.TEXTURE_2D_ARRAY,U.__webglTexture,a.TEXTURE0+S)},this.setTexture3D=function(E,S){let U=i.get(E);E.version>0&&U.__version!==E.version?W(U,E,S):t.bindTexture(a.TEXTURE_3D,U.__webglTexture,a.TEXTURE0+S)},this.setTextureCube=function(E,S){let U=i.get(E);E.version>0&&U.__version!==E.version?(function(I,M,T){if(M.image.length!==6)return;let _=q(I,M),k=M.source;t.bindTexture(a.TEXTURE_CUBE_MAP,I.__webglTexture,a.TEXTURE0+T);let C=i.get(k);if(k.version!==C.__version||_===!0){t.activeTexture(a.TEXTURE0+T);let Y=mt.getPrimaries(mt.workingColorSpace),L=M.colorSpace===za?null:mt.getPrimaries(M.colorSpace),Q=M.colorSpace===za||Y===L?a.NONE:a.BROWSER_DEFAULT_WEBGL;a.pixelStorei(a.UNPACK_FLIP_Y_WEBGL,M.flipY),a.pixelStorei(a.UNPACK_PREMULTIPLY_ALPHA_WEBGL,M.premultiplyAlpha),a.pixelStorei(a.UNPACK_ALIGNMENT,M.unpackAlignment),a.pixelStorei(a.UNPACK_COLORSPACE_CONVERSION_WEBGL,Q);let $=M.isCompressedTexture||M.image[0].isCompressedTexture,le=M.image[0]&&M.image[0].isDataTexture,_e=[];for(let oe=0;oe<6;oe++)_e[oe]=$||le?le?M.image[oe].image:M.image[oe]:x(M.image[oe],!0,n.maxCubemapSize),_e[oe]=ie(M,_e[oe]);let ve=_e[0],Ce=r.convert(M.format,M.colorSpace),Oe=r.convert(M.type),He=b(M.internalFormat,Ce,Oe,M.colorSpace),We=M.isVideoTexture!==!0,Le=C.__version===void 0||_===!0,Xe=k.dataReady,J,ce=w(M,ve);if(j(a.TEXTURE_CUBE_MAP,M),$){We&&Le&&t.texStorage2D(a.TEXTURE_CUBE_MAP,ce,He,ve.width,ve.height);for(let oe=0;oe<6;oe++){J=_e[oe].mipmaps;for(let Se=0;Se<J.length;Se++){let ee=J[Se];M.format!==$i?Ce!==null?We?Xe&&t.compressedTexSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+oe,Se,0,0,ee.width,ee.height,Ce,ee.data):t.compressedTexImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+oe,Se,He,ee.width,ee.height,0,ee.data):console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .setTextureCube()"):We?Xe&&t.texSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+oe,Se,0,0,ee.width,ee.height,Ce,Oe,ee.data):t.texImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+oe,Se,He,ee.width,ee.height,0,Ce,Oe,ee.data)}}}else{if(J=M.mipmaps,We&&Le){J.length>0&&ce++;let oe=ue(_e[0]);t.texStorage2D(a.TEXTURE_CUBE_MAP,ce,He,oe.width,oe.height)}for(let oe=0;oe<6;oe++)if(le){We?Xe&&t.texSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+oe,0,0,0,_e[oe].width,_e[oe].height,Ce,Oe,_e[oe].data):t.texImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+oe,0,He,_e[oe].width,_e[oe].height,0,Ce,Oe,_e[oe].data);for(let Se=0;Se<J.length;Se++){let ee=J[Se].image[oe].image;We?Xe&&t.texSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+oe,Se+1,0,0,ee.width,ee.height,Ce,Oe,ee.data):t.texImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+oe,Se+1,He,ee.width,ee.height,0,Ce,Oe,ee.data)}}else{We?Xe&&t.texSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+oe,0,0,0,Ce,Oe,_e[oe]):t.texImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+oe,0,He,Ce,Oe,_e[oe]);for(let Se=0;Se<J.length;Se++){let ee=J[Se];We?Xe&&t.texSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+oe,Se+1,0,0,Ce,Oe,ee.image[oe]):t.texImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+oe,Se+1,He,Ce,Oe,ee.image[oe])}}}f(M)&&v(a.TEXTURE_CUBE_MAP),C.__version=k.version,M.onUpdate&&M.onUpdate(M)}I.__version=M.version})(U,E,S):t.bindTexture(a.TEXTURE_CUBE_MAP,U.__webglTexture,a.TEXTURE0+S)},this.rebindTextures=function(E,S,U){let I=i.get(E);S!==void 0&&re(I.__webglFramebuffer,E,E.texture,a.COLOR_ATTACHMENT0,a.TEXTURE_2D,0),U!==void 0&&ge(E)},this.setupRenderTarget=function(E){let S=E.texture,U=i.get(E),I=i.get(S);E.addEventListener("dispose",D);let M=E.textures,T=E.isWebGLCubeRenderTarget===!0,_=M.length>1;if(_||(I.__webglTexture===void 0&&(I.__webglTexture=a.createTexture()),I.__version=S.version,s.memory.textures++),T){U.__webglFramebuffer=[];for(let k=0;k<6;k++)if(S.mipmaps&&S.mipmaps.length>0){U.__webglFramebuffer[k]=[];for(let C=0;C<S.mipmaps.length;C++)U.__webglFramebuffer[k][C]=a.createFramebuffer()}else U.__webglFramebuffer[k]=a.createFramebuffer()}else{if(S.mipmaps&&S.mipmaps.length>0){U.__webglFramebuffer=[];for(let k=0;k<S.mipmaps.length;k++)U.__webglFramebuffer[k]=a.createFramebuffer()}else U.__webglFramebuffer=a.createFramebuffer();if(_)for(let k=0,C=M.length;k<C;k++){let Y=i.get(M[k]);Y.__webglTexture===void 0&&(Y.__webglTexture=a.createTexture(),s.memory.textures++)}if(E.samples>0&&xe(E)===!1){U.__webglMultisampledFramebuffer=a.createFramebuffer(),U.__webglColorRenderbuffer=[],t.bindFramebuffer(a.FRAMEBUFFER,U.__webglMultisampledFramebuffer);for(let k=0;k<M.length;k++){let C=M[k];U.__webglColorRenderbuffer[k]=a.createRenderbuffer(),a.bindRenderbuffer(a.RENDERBUFFER,U.__webglColorRenderbuffer[k]);let Y=r.convert(C.format,C.colorSpace),L=r.convert(C.type),Q=b(C.internalFormat,Y,L,C.colorSpace,E.isXRRenderTarget===!0),$=X(E);a.renderbufferStorageMultisample(a.RENDERBUFFER,$,Q,E.width,E.height),a.framebufferRenderbuffer(a.FRAMEBUFFER,a.COLOR_ATTACHMENT0+k,a.RENDERBUFFER,U.__webglColorRenderbuffer[k])}a.bindRenderbuffer(a.RENDERBUFFER,null),E.depthBuffer&&(U.__webglDepthRenderbuffer=a.createRenderbuffer(),ne(U.__webglDepthRenderbuffer,E,!0)),t.bindFramebuffer(a.FRAMEBUFFER,null)}}if(T){t.bindTexture(a.TEXTURE_CUBE_MAP,I.__webglTexture),j(a.TEXTURE_CUBE_MAP,S);for(let k=0;k<6;k++)if(S.mipmaps&&S.mipmaps.length>0)for(let C=0;C<S.mipmaps.length;C++)re(U.__webglFramebuffer[k][C],E,S,a.COLOR_ATTACHMENT0,a.TEXTURE_CUBE_MAP_POSITIVE_X+k,C);else re(U.__webglFramebuffer[k],E,S,a.COLOR_ATTACHMENT0,a.TEXTURE_CUBE_MAP_POSITIVE_X+k,0);f(S)&&v(a.TEXTURE_CUBE_MAP),t.unbindTexture()}else if(_){for(let k=0,C=M.length;k<C;k++){let Y=M[k],L=i.get(Y);t.bindTexture(a.TEXTURE_2D,L.__webglTexture),j(a.TEXTURE_2D,Y),re(U.__webglFramebuffer,E,Y,a.COLOR_ATTACHMENT0+k,a.TEXTURE_2D,0),f(Y)&&v(a.TEXTURE_2D)}t.unbindTexture()}else{let k=a.TEXTURE_2D;if((E.isWebGL3DRenderTarget||E.isWebGLArrayRenderTarget)&&(k=E.isWebGL3DRenderTarget?a.TEXTURE_3D:a.TEXTURE_2D_ARRAY),t.bindTexture(k,I.__webglTexture),j(k,S),S.mipmaps&&S.mipmaps.length>0)for(let C=0;C<S.mipmaps.length;C++)re(U.__webglFramebuffer[C],E,S,a.COLOR_ATTACHMENT0,k,C);else re(U.__webglFramebuffer,E,S,a.COLOR_ATTACHMENT0,k,0);f(S)&&v(k),t.unbindTexture()}E.depthBuffer&&ge(E)},this.updateRenderTargetMipmap=function(E){let S=E.textures;for(let U=0,I=S.length;U<I;U++){let M=S[U];if(f(M)){let T=g(E),_=i.get(M).__webglTexture;t.bindTexture(T,_),v(T),t.unbindTexture()}}},this.updateMultisampleRenderTarget=function(E){if(E.samples>0){if(xe(E)===!1){let S=E.textures,U=E.width,I=E.height,M=a.COLOR_BUFFER_BIT,T=E.stencilBuffer?a.DEPTH_STENCIL_ATTACHMENT:a.DEPTH_ATTACHMENT,_=i.get(E),k=S.length>1;if(k)for(let C=0;C<S.length;C++)t.bindFramebuffer(a.FRAMEBUFFER,_.__webglMultisampledFramebuffer),a.framebufferRenderbuffer(a.FRAMEBUFFER,a.COLOR_ATTACHMENT0+C,a.RENDERBUFFER,null),t.bindFramebuffer(a.FRAMEBUFFER,_.__webglFramebuffer),a.framebufferTexture2D(a.DRAW_FRAMEBUFFER,a.COLOR_ATTACHMENT0+C,a.TEXTURE_2D,null,0);t.bindFramebuffer(a.READ_FRAMEBUFFER,_.__webglMultisampledFramebuffer),t.bindFramebuffer(a.DRAW_FRAMEBUFFER,_.__webglFramebuffer);for(let C=0;C<S.length;C++){if(E.resolveDepthBuffer&&(E.depthBuffer&&(M|=a.DEPTH_BUFFER_BIT),E.stencilBuffer&&E.resolveStencilBuffer&&(M|=a.STENCIL_BUFFER_BIT)),k){a.framebufferRenderbuffer(a.READ_FRAMEBUFFER,a.COLOR_ATTACHMENT0,a.RENDERBUFFER,_.__webglColorRenderbuffer[C]);let Y=i.get(S[C]).__webglTexture;a.framebufferTexture2D(a.DRAW_FRAMEBUFFER,a.COLOR_ATTACHMENT0,a.TEXTURE_2D,Y,0)}a.blitFramebuffer(0,0,U,I,0,0,U,I,M,a.NEAREST),l===!0&&(Ee.length=0,ae.length=0,Ee.push(a.COLOR_ATTACHMENT0+C),E.depthBuffer&&E.resolveDepthBuffer===!1&&(Ee.push(T),ae.push(T),a.invalidateFramebuffer(a.DRAW_FRAMEBUFFER,ae)),a.invalidateFramebuffer(a.READ_FRAMEBUFFER,Ee))}if(t.bindFramebuffer(a.READ_FRAMEBUFFER,null),t.bindFramebuffer(a.DRAW_FRAMEBUFFER,null),k)for(let C=0;C<S.length;C++){t.bindFramebuffer(a.FRAMEBUFFER,_.__webglMultisampledFramebuffer),a.framebufferRenderbuffer(a.FRAMEBUFFER,a.COLOR_ATTACHMENT0+C,a.RENDERBUFFER,_.__webglColorRenderbuffer[C]);let Y=i.get(S[C]).__webglTexture;t.bindFramebuffer(a.FRAMEBUFFER,_.__webglFramebuffer),a.framebufferTexture2D(a.DRAW_FRAMEBUFFER,a.COLOR_ATTACHMENT0+C,a.TEXTURE_2D,Y,0)}t.bindFramebuffer(a.DRAW_FRAMEBUFFER,_.__webglMultisampledFramebuffer)}else if(E.depthBuffer&&E.resolveDepthBuffer===!1&&l){let S=E.stencilBuffer?a.DEPTH_STENCIL_ATTACHMENT:a.DEPTH_ATTACHMENT;a.invalidateFramebuffer(a.DRAW_FRAMEBUFFER,[S])}}},this.setupDepthRenderbuffer=ge,this.setupFrameBufferTexture=re,this.useMultisampledRTT=xe}function $m(a,e){return{convert:function(t,i=""){let n,r=mt.getTransfer(i);if(t===Nn)return a.UNSIGNED_BYTE;if(t===vh)return a.UNSIGNED_SHORT_4_4_4_4;if(t===bh)return a.UNSIGNED_SHORT_5_5_5_1;if(t===yd)return a.UNSIGNED_INT_5_9_9_9_REV;if(t===bd)return a.BYTE;if(t===xd)return a.SHORT;if(t===Br)return a.UNSIGNED_SHORT;if(t===gh)return a.INT;if(t===ta)return a.UNSIGNED_INT;if(t===Ji)return a.FLOAT;if(t===pa)return a.HALF_FLOAT;if(t===_d)return a.ALPHA;if(t===zo)return a.RGB;if(t===$i)return a.RGBA;if(t===Md)return a.LUMINANCE;if(t===Sd)return a.LUMINANCE_ALPHA;if(t===Gr)return a.DEPTH_COMPONENT;if(t===ja)return a.DEPTH_STENCIL;if(t===xh)return a.RED;if(t===yh)return a.RED_INTEGER;if(t===Td)return a.RG;if(t===_h)return a.RG_INTEGER;if(t===Mh)return a.RGBA_INTEGER;if(t===eo||t===to||t===io||t===no)if(r===St){if(n=e.get("WEBGL_compressed_texture_s3tc_srgb"),n===null)return null;if(t===eo)return n.COMPRESSED_SRGB_S3TC_DXT1_EXT;if(t===to)return n.COMPRESSED_SRGB_ALPHA_S3TC_DXT1_EXT;if(t===io)return n.COMPRESSED_SRGB_ALPHA_S3TC_DXT3_EXT;if(t===no)return n.COMPRESSED_SRGB_ALPHA_S3TC_DXT5_EXT}else{if(n=e.get("WEBGL_compressed_texture_s3tc"),n===null)return null;if(t===eo)return n.COMPRESSED_RGB_S3TC_DXT1_EXT;if(t===to)return n.COMPRESSED_RGBA_S3TC_DXT1_EXT;if(t===io)return n.COMPRESSED_RGBA_S3TC_DXT3_EXT;if(t===no)return n.COMPRESSED_RGBA_S3TC_DXT5_EXT}if(t===Jl||t===$l||t===Zl||t===Ql){if(n=e.get("WEBGL_compressed_texture_pvrtc"),n===null)return null;if(t===Jl)return n.COMPRESSED_RGB_PVRTC_4BPPV1_IMG;if(t===$l)return n.COMPRESSED_RGB_PVRTC_2BPPV1_IMG;if(t===Zl)return n.COMPRESSED_RGBA_PVRTC_4BPPV1_IMG;if(t===Ql)return n.COMPRESSED_RGBA_PVRTC_2BPPV1_IMG}if(t===ec||t===tc||t===ic){if(n=e.get("WEBGL_compressed_texture_etc"),n===null)return null;if(t===ec||t===tc)return r===St?n.COMPRESSED_SRGB8_ETC2:n.COMPRESSED_RGB8_ETC2;if(t===ic)return r===St?n.COMPRESSED_SRGB8_ALPHA8_ETC2_EAC:n.COMPRESSED_RGBA8_ETC2_EAC}if(t===nc||t===ac||t===rc||t===sc||t===oc||t===lc||t===cc||t===hc||t===uc||t===dc||t===pc||t===fc||t===mc||t===gc){if(n=e.get("WEBGL_compressed_texture_astc"),n===null)return null;if(t===nc)return r===St?n.COMPRESSED_SRGB8_ALPHA8_ASTC_4x4_KHR:n.COMPRESSED_RGBA_ASTC_4x4_KHR;if(t===ac)return r===St?n.COMPRESSED_SRGB8_ALPHA8_ASTC_5x4_KHR:n.COMPRESSED_RGBA_ASTC_5x4_KHR;if(t===rc)return r===St?n.COMPRESSED_SRGB8_ALPHA8_ASTC_5x5_KHR:n.COMPRESSED_RGBA_ASTC_5x5_KHR;if(t===sc)return r===St?n.COMPRESSED_SRGB8_ALPHA8_ASTC_6x5_KHR:n.COMPRESSED_RGBA_ASTC_6x5_KHR;if(t===oc)return r===St?n.COMPRESSED_SRGB8_ALPHA8_ASTC_6x6_KHR:n.COMPRESSED_RGBA_ASTC_6x6_KHR;if(t===lc)return r===St?n.COMPRESSED_SRGB8_ALPHA8_ASTC_8x5_KHR:n.COMPRESSED_RGBA_ASTC_8x5_KHR;if(t===cc)return r===St?n.COMPRESSED_SRGB8_ALPHA8_ASTC_8x6_KHR:n.COMPRESSED_RGBA_ASTC_8x6_KHR;if(t===hc)return r===St?n.COMPRESSED_SRGB8_ALPHA8_ASTC_8x8_KHR:n.COMPRESSED_RGBA_ASTC_8x8_KHR;if(t===uc)return r===St?n.COMPRESSED_SRGB8_ALPHA8_ASTC_10x5_KHR:n.COMPRESSED_RGBA_ASTC_10x5_KHR;if(t===dc)return r===St?n.COMPRESSED_SRGB8_ALPHA8_ASTC_10x6_KHR:n.COMPRESSED_RGBA_ASTC_10x6_KHR;if(t===pc)return r===St?n.COMPRESSED_SRGB8_ALPHA8_ASTC_10x8_KHR:n.COMPRESSED_RGBA_ASTC_10x8_KHR;if(t===fc)return r===St?n.COMPRESSED_SRGB8_ALPHA8_ASTC_10x10_KHR:n.COMPRESSED_RGBA_ASTC_10x10_KHR;if(t===mc)return r===St?n.COMPRESSED_SRGB8_ALPHA8_ASTC_12x10_KHR:n.COMPRESSED_RGBA_ASTC_12x10_KHR;if(t===gc)return r===St?n.COMPRESSED_SRGB8_ALPHA8_ASTC_12x12_KHR:n.COMPRESSED_RGBA_ASTC_12x12_KHR}if(t===ao||t===vc||t===bc){if(n=e.get("EXT_texture_compression_bptc"),n===null)return null;if(t===ao)return r===St?n.COMPRESSED_SRGB_ALPHA_BPTC_UNORM_EXT:n.COMPRESSED_RGBA_BPTC_UNORM_EXT;if(t===vc)return n.COMPRESSED_RGB_BPTC_SIGNED_FLOAT_EXT;if(t===bc)return n.COMPRESSED_RGB_BPTC_UNSIGNED_FLOAT_EXT}if(t===wd||t===xc||t===yc||t===_c){if(n=e.get("EXT_texture_compression_rgtc"),n===null)return null;if(t===ao)return n.COMPRESSED_RED_RGTC1_EXT;if(t===xc)return n.COMPRESSED_SIGNED_RED_RGTC1_EXT;if(t===yc)return n.COMPRESSED_RED_GREEN_RGTC2_EXT;if(t===_c)return n.COMPRESSED_SIGNED_RED_GREEN_RGTC2_EXT}return t===Wa?a.UNSIGNED_INT_24_8:a[t]!==void 0?a[t]:null}}}var zc=class extends ni{constructor(e=[]){super(),this.isArrayCamera=!0,this.cameras=e}},vt=class extends jt{constructor(){super(),this.isGroup=!0,this.type="Group"}},Zm={type:"move"},Nr=class{constructor(){this._targetRay=null,this._grip=null,this._hand=null}getHandSpace(){return this._hand===null&&(this._hand=new vt,this._hand.matrixAutoUpdate=!1,this._hand.visible=!1,this._hand.joints={},this._hand.inputState={pinching:!1}),this._hand}getTargetRaySpace(){return this._targetRay===null&&(this._targetRay=new vt,this._targetRay.matrixAutoUpdate=!1,this._targetRay.visible=!1,this._targetRay.hasLinearVelocity=!1,this._targetRay.linearVelocity=new R,this._targetRay.hasAngularVelocity=!1,this._targetRay.angularVelocity=new R),this._targetRay}getGripSpace(){return this._grip===null&&(this._grip=new vt,this._grip.matrixAutoUpdate=!1,this._grip.visible=!1,this._grip.hasLinearVelocity=!1,this._grip.linearVelocity=new R,this._grip.hasAngularVelocity=!1,this._grip.angularVelocity=new R),this._grip}dispatchEvent(e){return this._targetRay!==null&&this._targetRay.dispatchEvent(e),this._grip!==null&&this._grip.dispatchEvent(e),this._hand!==null&&this._hand.dispatchEvent(e),this}connect(e){if(e&&e.hand){let t=this._hand;if(t)for(let i of e.hand.values())this._getHandJoint(t,i)}return this.dispatchEvent({type:"connected",data:e}),this}disconnect(e){return this.dispatchEvent({type:"disconnected",data:e}),this._targetRay!==null&&(this._targetRay.visible=!1),this._grip!==null&&(this._grip.visible=!1),this._hand!==null&&(this._hand.visible=!1),this}update(e,t,i){let n=null,r=null,s=null,o=this._targetRay,l=this._grip,c=this._hand;if(e&&t.session.visibilityState!=="visible-blurred"){if(c&&e.hand){s=!0;for(let x of e.hand.values()){let f=t.getJointPose(x,i),v=this._getHandJoint(c,x);f!==null&&(v.matrix.fromArray(f.transform.matrix),v.matrix.decompose(v.position,v.rotation,v.scale),v.matrixWorldNeedsUpdate=!0,v.jointRadius=f.radius),v.visible=f!==null}let h=c.joints["index-finger-tip"],u=c.joints["thumb-tip"],d=h.position.distanceTo(u.position),p=.02,m=.005;c.inputState.pinching&&d>p+m?(c.inputState.pinching=!1,this.dispatchEvent({type:"pinchend",handedness:e.handedness,target:this})):!c.inputState.pinching&&d<=p-m&&(c.inputState.pinching=!0,this.dispatchEvent({type:"pinchstart",handedness:e.handedness,target:this}))}else l!==null&&e.gripSpace&&(r=t.getPose(e.gripSpace,i),r!==null&&(l.matrix.fromArray(r.transform.matrix),l.matrix.decompose(l.position,l.rotation,l.scale),l.matrixWorldNeedsUpdate=!0,r.linearVelocity?(l.hasLinearVelocity=!0,l.linearVelocity.copy(r.linearVelocity)):l.hasLinearVelocity=!1,r.angularVelocity?(l.hasAngularVelocity=!0,l.angularVelocity.copy(r.angularVelocity)):l.hasAngularVelocity=!1));o!==null&&(n=t.getPose(e.targetRaySpace,i),n===null&&r!==null&&(n=r),n!==null&&(o.matrix.fromArray(n.transform.matrix),o.matrix.decompose(o.position,o.rotation,o.scale),o.matrixWorldNeedsUpdate=!0,n.linearVelocity?(o.hasLinearVelocity=!0,o.linearVelocity.copy(n.linearVelocity)):o.hasLinearVelocity=!1,n.angularVelocity?(o.hasAngularVelocity=!0,o.angularVelocity.copy(n.angularVelocity)):o.hasAngularVelocity=!1,this.dispatchEvent(Zm)))}return o!==null&&(o.visible=n!==null),l!==null&&(l.visible=r!==null),c!==null&&(c.visible=s!==null),this}_getHandJoint(e,t){if(e.joints[t.jointName]===void 0){let i=new vt;i.matrixAutoUpdate=!1,i.visible=!1,e.joints[t.jointName]=i,e.add(i)}return e.joints[t.jointName]}},Fc=class{constructor(){this.texture=null,this.mesh=null,this.depthNear=0,this.depthFar=0}init(e,t,i){if(this.texture===null){let n=new pi;e.properties.get(n).__webglTexture=t.texture,t.depthNear==i.depthNear&&t.depthFar==i.depthFar||(this.depthNear=t.depthNear,this.depthFar=t.depthFar),this.texture=n}}getMesh(e){if(this.texture!==null&&this.mesh===null){let t=e.cameras[0].viewport,i=new Kt({vertexShader:`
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

}`,uniforms:{depthColor:{value:this.texture},depthWidth:{value:t.z},depthHeight:{value:t.w}}});this.mesh=new Ue(new _t(20,20),i)}return this.mesh}reset(){this.texture=null,this.mesh=null}getDepthTexture(){return this.texture}},Oc=class extends zn{constructor(e,t){super();let i=this,n=null,r=1,s=null,o="local-floor",l=1,c=null,h=null,u=null,d=null,p=null,m=null,x=new Fc,f=t.getContextAttributes(),v=null,g=null,b=[],y=[],w=new fe,A=null,D=new ni;D.viewport=new bt;let z=new ni;z.viewport=new bt;let F=[D,z],O=new zc,G=null,B=null;function Z(ae){let X=y.indexOf(ae.inputSource);if(X===-1)return;let xe=b[X];xe!==void 0&&(xe.update(ae.inputSource,ae.frame,c||s),xe.dispatchEvent({type:ae.type,data:ae.inputSource}))}function j(){n.removeEventListener("select",Z),n.removeEventListener("selectstart",Z),n.removeEventListener("selectend",Z),n.removeEventListener("squeeze",Z),n.removeEventListener("squeezestart",Z),n.removeEventListener("squeezeend",Z),n.removeEventListener("end",j),n.removeEventListener("inputsourceschange",q);for(let ae=0;ae<b.length;ae++){let X=y[ae];X!==null&&(y[ae]=null,b[ae].disconnect(X))}G=null,B=null,x.reset(),e.setRenderTarget(v),p=null,d=null,u=null,n=null,g=null,Ee.stop(),i.isPresenting=!1,e.setPixelRatio(A),e.setSize(w.width,w.height,!1),i.dispatchEvent({type:"sessionend"})}function q(ae){for(let X=0;X<ae.removed.length;X++){let xe=ae.removed[X],ie=y.indexOf(xe);ie>=0&&(y[ie]=null,b[ie].disconnect(xe))}for(let X=0;X<ae.added.length;X++){let xe=ae.added[X],ie=y.indexOf(xe);if(ie===-1){for(let E=0;E<b.length;E++){if(E>=y.length){y.push(xe),ie=E;break}if(y[E]===null){y[E]=xe,ie=E;break}}if(ie===-1)break}let ue=b[ie];ue&&ue.connect(xe)}}this.cameraAutoUpdate=!0,this.enabled=!1,this.isPresenting=!1,this.getController=function(ae){let X=b[ae];return X===void 0&&(X=new Nr,b[ae]=X),X.getTargetRaySpace()},this.getControllerGrip=function(ae){let X=b[ae];return X===void 0&&(X=new Nr,b[ae]=X),X.getGripSpace()},this.getHand=function(ae){let X=b[ae];return X===void 0&&(X=new Nr,b[ae]=X),X.getHandSpace()},this.setFramebufferScaleFactor=function(ae){r=ae,i.isPresenting===!0&&console.warn("THREE.WebXRManager: Cannot change framebuffer scale while presenting.")},this.setReferenceSpaceType=function(ae){o=ae,i.isPresenting===!0&&console.warn("THREE.WebXRManager: Cannot change reference space type while presenting.")},this.getReferenceSpace=function(){return c||s},this.setReferenceSpace=function(ae){c=ae},this.getBaseLayer=function(){return d!==null?d:p},this.getBinding=function(){return u},this.getFrame=function(){return m},this.getSession=function(){return n},this.setSession=async function(ae){if(n=ae,n!==null){if(v=e.getRenderTarget(),n.addEventListener("select",Z),n.addEventListener("selectstart",Z),n.addEventListener("selectend",Z),n.addEventListener("squeeze",Z),n.addEventListener("squeezestart",Z),n.addEventListener("squeezeend",Z),n.addEventListener("end",j),n.addEventListener("inputsourceschange",q),f.xrCompatible!==!0&&await t.makeXRCompatible(),A=e.getPixelRatio(),e.getSize(w),n.renderState.layers===void 0){let X={antialias:f.antialias,alpha:!0,depth:f.depth,stencil:f.stencil,framebufferScaleFactor:r};p=new XRWebGLLayer(n,t,X),n.updateRenderState({baseLayer:p}),e.setPixelRatio(1),e.setSize(p.framebufferWidth,p.framebufferHeight,!1),g=new Vi(p.framebufferWidth,p.framebufferHeight,{format:$i,type:Nn,colorSpace:e.outputColorSpace,stencilBuffer:f.stencil})}else{let X=null,xe=null,ie=null;f.depth&&(ie=f.stencil?t.DEPTH24_STENCIL8:t.DEPTH_COMPONENT24,X=f.stencil?ja:Gr,xe=f.stencil?Wa:ta);let ue={colorFormat:t.RGBA8,depthFormat:ie,scaleFactor:r};u=new XRWebGLBinding(n,t),d=u.createProjectionLayer(ue),n.updateRenderState({layers:[d]}),e.setPixelRatio(1),e.setSize(d.textureWidth,d.textureHeight,!1),g=new Vi(d.textureWidth,d.textureHeight,{format:$i,type:Nn,depthTexture:new fo(d.textureWidth,d.textureHeight,xe,void 0,void 0,void 0,void 0,void 0,void 0,X),stencilBuffer:f.stencil,colorSpace:e.outputColorSpace,samples:f.antialias?4:0,resolveDepthBuffer:d.ignoreDepthValues===!1})}g.isXRRenderTarget=!0,this.setFoveation(l),c=null,s=await n.requestReferenceSpace(o),Ee.setContext(n),Ee.start(),i.isPresenting=!0,i.dispatchEvent({type:"sessionstart"})}},this.getEnvironmentBlendMode=function(){if(n!==null)return n.environmentBlendMode},this.getDepthTexture=function(){return x.getDepthTexture()};let W=new R,re=new R;function ne(ae,X){X===null?ae.matrixWorld.copy(ae.matrix):ae.matrixWorld.multiplyMatrices(X.matrixWorld,ae.matrix),ae.matrixWorldInverse.copy(ae.matrixWorld).invert()}this.updateCamera=function(ae){if(n===null)return;let X=ae.near,xe=ae.far;x.texture!==null&&(x.depthNear>0&&(X=x.depthNear),x.depthFar>0&&(xe=x.depthFar)),O.near=z.near=D.near=X,O.far=z.far=D.far=xe,G===O.near&&B===O.far||(n.updateRenderState({depthNear:O.near,depthFar:O.far}),G=O.near,B=O.far),D.layers.mask=2|ae.layers.mask,z.layers.mask=4|ae.layers.mask,O.layers.mask=D.layers.mask|z.layers.mask;let ie=ae.parent,ue=O.cameras;ne(O,ie);for(let E=0;E<ue.length;E++)ne(ue[E],ie);ue.length===2?(function(E,S,U){W.setFromMatrixPosition(S.matrixWorld),re.setFromMatrixPosition(U.matrixWorld);let I=W.distanceTo(re),M=S.projectionMatrix.elements,T=U.projectionMatrix.elements,_=M[14]/(M[10]-1),k=M[14]/(M[10]+1),C=(M[9]+1)/M[5],Y=(M[9]-1)/M[5],L=(M[8]-1)/M[0],Q=(T[8]+1)/T[0],$=_*L,le=_*Q,_e=I/(-L+Q),ve=_e*-L;if(S.matrixWorld.decompose(E.position,E.quaternion,E.scale),E.translateX(ve),E.translateZ(_e),E.matrixWorld.compose(E.position,E.quaternion,E.scale),E.matrixWorldInverse.copy(E.matrixWorld).invert(),M[10]===-1)E.projectionMatrix.copy(S.projectionMatrix),E.projectionMatrixInverse.copy(S.projectionMatrixInverse);else{let Ce=_+_e,Oe=k+_e,He=$-ve,We=le+(I-ve),Le=C*k/Oe*Ce,Xe=Y*k/Oe*Ce;E.projectionMatrix.makePerspective(He,We,Le,Xe,Ce,Oe),E.projectionMatrixInverse.copy(E.projectionMatrix).invert()}})(O,D,z):O.projectionMatrix.copy(D.projectionMatrix),(function(E,S,U){U===null?E.matrix.copy(S.matrixWorld):(E.matrix.copy(U.matrixWorld),E.matrix.invert(),E.matrix.multiply(S.matrixWorld)),E.matrix.decompose(E.position,E.quaternion,E.scale),E.updateMatrixWorld(!0),E.projectionMatrix.copy(S.projectionMatrix),E.projectionMatrixInverse.copy(S.projectionMatrixInverse),E.isPerspectiveCamera&&(E.fov=2*Ya*Math.atan(1/E.projectionMatrix.elements[5]),E.zoom=1)})(ae,O,ie)},this.getCamera=function(){return O},this.getFoveation=function(){if(d!==null||p!==null)return l},this.setFoveation=function(ae){l=ae,d!==null&&(d.fixedFoveation=ae),p!==null&&p.fixedFoveation!==void 0&&(p.fixedFoveation=ae)},this.hasDepthSensing=function(){return x.texture!==null},this.getDepthSensingMesh=function(){return x.getMesh(O)};let ge=null,Ee=new Pd;Ee.setAnimationLoop((function(ae,X){if(h=X.getViewerPose(c||s),m=X,h!==null){let xe=h.views;p!==null&&(e.setRenderTargetFramebuffer(g,p.framebuffer),e.setRenderTarget(g));let ie=!1;xe.length!==O.cameras.length&&(O.cameras.length=0,ie=!0);for(let E=0;E<xe.length;E++){let S=xe[E],U=null;if(p!==null)U=p.getViewport(S);else{let M=u.getViewSubImage(d,S);U=M.viewport,E===0&&(e.setRenderTargetTextures(g,M.colorTexture,d.ignoreDepthValues?void 0:M.depthStencilTexture),e.setRenderTarget(g))}let I=F[E];I===void 0&&(I=new ni,I.layers.enable(E),I.viewport=new bt,F[E]=I),I.matrix.fromArray(S.transform.matrix),I.matrix.decompose(I.position,I.quaternion,I.scale),I.projectionMatrix.fromArray(S.projectionMatrix),I.projectionMatrixInverse.copy(I.projectionMatrix).invert(),I.viewport.set(U.x,U.y,U.width,U.height),E===0&&(O.matrix.copy(I.matrix),O.matrix.decompose(O.position,O.quaternion,O.scale)),ie===!0&&O.cameras.push(I)}let ue=n.enabledFeatures;if(ue&&ue.includes("depth-sensing")){let E=u.getDepthInformation(xe[0]);E&&E.isValid&&E.texture&&x.init(e,E,n.renderState)}}for(let xe=0;xe<b.length;xe++){let ie=y[xe],ue=b[xe];ie!==null&&ue!==void 0&&ue.update(ie,X,c||s)}ge&&ge(ae,X),X.detectedPlanes&&i.dispatchEvent({type:"planesdetected",data:X}),m=null})),this.setAnimationLoop=function(ae){ge=ae},this.dispose=function(){}}},$n=new Mi,Qm=new $e;function eg(a,e){function t(n,r){n.matrixAutoUpdate===!0&&n.updateMatrix(),r.value.copy(n.matrix)}function i(n,r){n.opacity.value=r.opacity,r.color&&n.diffuse.value.copy(r.color),r.emissive&&n.emissive.value.copy(r.emissive).multiplyScalar(r.emissiveIntensity),r.map&&(n.map.value=r.map,t(r.map,n.mapTransform)),r.alphaMap&&(n.alphaMap.value=r.alphaMap,t(r.alphaMap,n.alphaMapTransform)),r.bumpMap&&(n.bumpMap.value=r.bumpMap,t(r.bumpMap,n.bumpMapTransform),n.bumpScale.value=r.bumpScale,r.side===1&&(n.bumpScale.value*=-1)),r.normalMap&&(n.normalMap.value=r.normalMap,t(r.normalMap,n.normalMapTransform),n.normalScale.value.copy(r.normalScale),r.side===1&&n.normalScale.value.negate()),r.displacementMap&&(n.displacementMap.value=r.displacementMap,t(r.displacementMap,n.displacementMapTransform),n.displacementScale.value=r.displacementScale,n.displacementBias.value=r.displacementBias),r.emissiveMap&&(n.emissiveMap.value=r.emissiveMap,t(r.emissiveMap,n.emissiveMapTransform)),r.specularMap&&(n.specularMap.value=r.specularMap,t(r.specularMap,n.specularMapTransform)),r.alphaTest>0&&(n.alphaTest.value=r.alphaTest);let s=e.get(r),o=s.envMap,l=s.envMapRotation;o&&(n.envMap.value=o,$n.copy(l),$n.x*=-1,$n.y*=-1,$n.z*=-1,o.isCubeTexture&&o.isRenderTargetTexture===!1&&($n.y*=-1,$n.z*=-1),n.envMapRotation.value.setFromMatrix4(Qm.makeRotationFromEuler($n)),n.flipEnvMap.value=o.isCubeTexture&&o.isRenderTargetTexture===!1?-1:1,n.reflectivity.value=r.reflectivity,n.ior.value=r.ior,n.refractionRatio.value=r.refractionRatio),r.lightMap&&(n.lightMap.value=r.lightMap,n.lightMapIntensity.value=r.lightMapIntensity,t(r.lightMap,n.lightMapTransform)),r.aoMap&&(n.aoMap.value=r.aoMap,n.aoMapIntensity.value=r.aoMapIntensity,t(r.aoMap,n.aoMapTransform))}return{refreshFogUniforms:function(n,r){r.color.getRGB(n.fogColor.value,Cd(a)),r.isFog?(n.fogNear.value=r.near,n.fogFar.value=r.far):r.isFogExp2&&(n.fogDensity.value=r.density)},refreshMaterialUniforms:function(n,r,s,o,l){r.isMeshBasicMaterial||r.isMeshLambertMaterial?i(n,r):r.isMeshToonMaterial?(i(n,r),(function(c,h){h.gradientMap&&(c.gradientMap.value=h.gradientMap)})(n,r)):r.isMeshPhongMaterial?(i(n,r),(function(c,h){c.specular.value.copy(h.specular),c.shininess.value=Math.max(h.shininess,1e-4)})(n,r)):r.isMeshStandardMaterial?(i(n,r),(function(c,h){c.metalness.value=h.metalness,h.metalnessMap&&(c.metalnessMap.value=h.metalnessMap,t(h.metalnessMap,c.metalnessMapTransform)),c.roughness.value=h.roughness,h.roughnessMap&&(c.roughnessMap.value=h.roughnessMap,t(h.roughnessMap,c.roughnessMapTransform)),h.envMap&&(c.envMapIntensity.value=h.envMapIntensity)})(n,r),r.isMeshPhysicalMaterial&&(function(c,h,u){c.ior.value=h.ior,h.sheen>0&&(c.sheenColor.value.copy(h.sheenColor).multiplyScalar(h.sheen),c.sheenRoughness.value=h.sheenRoughness,h.sheenColorMap&&(c.sheenColorMap.value=h.sheenColorMap,t(h.sheenColorMap,c.sheenColorMapTransform)),h.sheenRoughnessMap&&(c.sheenRoughnessMap.value=h.sheenRoughnessMap,t(h.sheenRoughnessMap,c.sheenRoughnessMapTransform))),h.clearcoat>0&&(c.clearcoat.value=h.clearcoat,c.clearcoatRoughness.value=h.clearcoatRoughness,h.clearcoatMap&&(c.clearcoatMap.value=h.clearcoatMap,t(h.clearcoatMap,c.clearcoatMapTransform)),h.clearcoatRoughnessMap&&(c.clearcoatRoughnessMap.value=h.clearcoatRoughnessMap,t(h.clearcoatRoughnessMap,c.clearcoatRoughnessMapTransform)),h.clearcoatNormalMap&&(c.clearcoatNormalMap.value=h.clearcoatNormalMap,t(h.clearcoatNormalMap,c.clearcoatNormalMapTransform),c.clearcoatNormalScale.value.copy(h.clearcoatNormalScale),h.side===1&&c.clearcoatNormalScale.value.negate())),h.dispersion>0&&(c.dispersion.value=h.dispersion),h.iridescence>0&&(c.iridescence.value=h.iridescence,c.iridescenceIOR.value=h.iridescenceIOR,c.iridescenceThicknessMinimum.value=h.iridescenceThicknessRange[0],c.iridescenceThicknessMaximum.value=h.iridescenceThicknessRange[1],h.iridescenceMap&&(c.iridescenceMap.value=h.iridescenceMap,t(h.iridescenceMap,c.iridescenceMapTransform)),h.iridescenceThicknessMap&&(c.iridescenceThicknessMap.value=h.iridescenceThicknessMap,t(h.iridescenceThicknessMap,c.iridescenceThicknessMapTransform))),h.transmission>0&&(c.transmission.value=h.transmission,c.transmissionSamplerMap.value=u.texture,c.transmissionSamplerSize.value.set(u.width,u.height),h.transmissionMap&&(c.transmissionMap.value=h.transmissionMap,t(h.transmissionMap,c.transmissionMapTransform)),c.thickness.value=h.thickness,h.thicknessMap&&(c.thicknessMap.value=h.thicknessMap,t(h.thicknessMap,c.thicknessMapTransform)),c.attenuationDistance.value=h.attenuationDistance,c.attenuationColor.value.copy(h.attenuationColor)),h.anisotropy>0&&(c.anisotropyVector.value.set(h.anisotropy*Math.cos(h.anisotropyRotation),h.anisotropy*Math.sin(h.anisotropyRotation)),h.anisotropyMap&&(c.anisotropyMap.value=h.anisotropyMap,t(h.anisotropyMap,c.anisotropyMapTransform))),c.specularIntensity.value=h.specularIntensity,c.specularColor.value.copy(h.specularColor),h.specularColorMap&&(c.specularColorMap.value=h.specularColorMap,t(h.specularColorMap,c.specularColorMapTransform)),h.specularIntensityMap&&(c.specularIntensityMap.value=h.specularIntensityMap,t(h.specularIntensityMap,c.specularIntensityMapTransform))})(n,r,l)):r.isMeshMatcapMaterial?(i(n,r),(function(c,h){h.matcap&&(c.matcap.value=h.matcap)})(n,r)):r.isMeshDepthMaterial?i(n,r):r.isMeshDistanceMaterial?(i(n,r),(function(c,h){let u=e.get(h).light;c.referencePosition.value.setFromMatrixPosition(u.matrixWorld),c.nearDistance.value=u.shadow.camera.near,c.farDistance.value=u.shadow.camera.far})(n,r)):r.isMeshNormalMaterial?i(n,r):r.isLineBasicMaterial?((function(c,h){c.diffuse.value.copy(h.color),c.opacity.value=h.opacity,h.map&&(c.map.value=h.map,t(h.map,c.mapTransform))})(n,r),r.isLineDashedMaterial&&(function(c,h){c.dashSize.value=h.dashSize,c.totalSize.value=h.dashSize+h.gapSize,c.scale.value=h.scale})(n,r)):r.isPointsMaterial?(function(c,h,u,d){c.diffuse.value.copy(h.color),c.opacity.value=h.opacity,c.size.value=h.size*u,c.scale.value=.5*d,h.map&&(c.map.value=h.map,t(h.map,c.uvTransform)),h.alphaMap&&(c.alphaMap.value=h.alphaMap,t(h.alphaMap,c.alphaMapTransform)),h.alphaTest>0&&(c.alphaTest.value=h.alphaTest)})(n,r,s,o):r.isSpriteMaterial?(function(c,h){c.diffuse.value.copy(h.color),c.opacity.value=h.opacity,c.rotation.value=h.rotation,h.map&&(c.map.value=h.map,t(h.map,c.mapTransform)),h.alphaMap&&(c.alphaMap.value=h.alphaMap,t(h.alphaMap,c.alphaMapTransform)),h.alphaTest>0&&(c.alphaTest.value=h.alphaTest)})(n,r):r.isShadowMaterial?(n.color.value.copy(r.color),n.opacity.value=r.opacity):r.isShaderMaterial&&(r.uniformsNeedUpdate=!1)}}}function tg(a,e,t,i){let n={},r={},s=[],o=a.getParameter(a.MAX_UNIFORM_BUFFER_BINDINGS);function l(u,d,p,m){let x=u.value,f=d+"_"+p;if(m[f]===void 0)return m[f]=typeof x=="number"||typeof x=="boolean"?x:x.clone(),!0;{let v=m[f];if(typeof x=="number"||typeof x=="boolean"){if(v!==x)return m[f]=x,!0}else if(v.equals(x)===!1)return v.copy(x),!0}return!1}function c(u){let d={boundary:0,storage:0};return typeof u=="number"||typeof u=="boolean"?(d.boundary=4,d.storage=4):u.isVector2?(d.boundary=8,d.storage=8):u.isVector3||u.isColor?(d.boundary=16,d.storage=12):u.isVector4?(d.boundary=16,d.storage=16):u.isMatrix3?(d.boundary=48,d.storage=48):u.isMatrix4?(d.boundary=64,d.storage=64):u.isTexture?console.warn("THREE.WebGLRenderer: Texture samplers can not be part of an uniforms group."):console.warn("THREE.WebGLRenderer: Unsupported uniform value type.",u),d}function h(u){let d=u.target;d.removeEventListener("dispose",h);let p=s.indexOf(d.__bindingPointIndex);s.splice(p,1),a.deleteBuffer(n[d.id]),delete n[d.id],delete r[d.id]}return{bind:function(u,d){let p=d.program;i.uniformBlockBinding(u,p)},update:function(u,d){let p=n[u.id];p===void 0&&((function(f){let v=f.uniforms,g=0,b=16;for(let w=0,A=v.length;w<A;w++){let D=Array.isArray(v[w])?v[w]:[v[w]];for(let z=0,F=D.length;z<F;z++){let O=D[z],G=Array.isArray(O.value)?O.value:[O.value];for(let B=0,Z=G.length;B<Z;B++){let j=c(G[B]),q=g%b,W=q%j.boundary,re=q+W;g+=W,re!==0&&b-re<j.storage&&(g+=b-re),O.__data=new Float32Array(j.storage/Float32Array.BYTES_PER_ELEMENT),O.__offset=g,g+=j.storage}}}let y=g%b;y>0&&(g+=b-y),f.__size=g,f.__cache={}})(u),p=(function(f){let v=(function(){for(let w=0;w<o;w++)if(s.indexOf(w)===-1)return s.push(w),w;return console.error("THREE.WebGLRenderer: Maximum number of simultaneously usable uniforms groups reached."),0})();f.__bindingPointIndex=v;let g=a.createBuffer(),b=f.__size,y=f.usage;return a.bindBuffer(a.UNIFORM_BUFFER,g),a.bufferData(a.UNIFORM_BUFFER,b,y),a.bindBuffer(a.UNIFORM_BUFFER,null),a.bindBufferBase(a.UNIFORM_BUFFER,v,g),g})(u),n[u.id]=p,u.addEventListener("dispose",h));let m=d.program;i.updateUBOMapping(u,m);let x=e.render.frame;r[u.id]!==x&&((function(f){let v=n[f.id],g=f.uniforms,b=f.__cache;a.bindBuffer(a.UNIFORM_BUFFER,v);for(let y=0,w=g.length;y<w;y++){let A=Array.isArray(g[y])?g[y]:[g[y]];for(let D=0,z=A.length;D<z;D++){let F=A[D];if(l(F,y,D,b)===!0){let O=F.__offset,G=Array.isArray(F.value)?F.value:[F.value],B=0;for(let Z=0;Z<G.length;Z++){let j=G[Z],q=c(j);typeof j=="number"||typeof j=="boolean"?(F.__data[0]=j,a.bufferSubData(a.UNIFORM_BUFFER,O+B,F.__data)):j.isMatrix3?(F.__data[0]=j.elements[0],F.__data[1]=j.elements[1],F.__data[2]=j.elements[2],F.__data[3]=0,F.__data[4]=j.elements[3],F.__data[5]=j.elements[4],F.__data[6]=j.elements[5],F.__data[7]=0,F.__data[8]=j.elements[6],F.__data[9]=j.elements[7],F.__data[10]=j.elements[8],F.__data[11]=0):(j.toArray(F.__data,B),B+=q.storage/Float32Array.BYTES_PER_ELEMENT)}a.bufferSubData(a.UNIFORM_BUFFER,O,F.__data)}}}a.bindBuffer(a.UNIFORM_BUFFER,null)})(u),r[u.id]=x)},dispose:function(){for(let u in n)a.deleteBuffer(n[u]);s=[],n={},r={}}}}var mo=class{constructor(e={}){let{canvas:t=uf(),context:i=null,depth:n=!0,stencil:r=!1,alpha:s=!1,antialias:o=!1,premultipliedAlpha:l=!0,preserveDrawingBuffer:c=!1,powerPreference:h="default",failIfMajorPerformanceCaveat:u=!1,reverseDepthBuffer:d=!1}=e,p;if(this.isWebGLRenderer=!0,i!==null){if(typeof WebGLRenderingContext<"u"&&i instanceof WebGLRenderingContext)throw new Error("THREE.WebGLRenderer: WebGL 1 is not supported since r163.");p=i.getContextAttributes().alpha}else p=s;let m=new Uint32Array(4),x=new Int32Array(4),f=null,v=null,g=[],b=[];this.domElement=t,this.debug={checkShaderErrors:!0,onShaderError:null},this.autoClear=!0,this.autoClearColor=!0,this.autoClearDepth=!0,this.autoClearStencil=!0,this.sortObjects=!0,this.clippingPlanes=[],this.localClippingEnabled=!1,this._outputColorSpace=Ft,this.toneMapping=0,this.toneMappingExposure=1;let y=this,w=!1,A=0,D=0,z=null,F=-1,O=null,G=new bt,B=new bt,Z=null,j=new he(0),q=0,W=t.width,re=t.height,ne=1,ge=null,Ee=null,ae=new bt(0,0,W,re),X=new bt(0,0,W,re),xe=!1,ie=new $a,ue=!1,E=!1,S=new $e,U=new $e,I=new R,M=new bt,T={background:null,fog:null,environment:null,overrideMaterial:null,isScene:!0},_=!1;function k(){return z===null?ne:1}let C,Y,L,Q,$,le,_e,ve,Ce,Oe,He,We,Le,Xe,J,ce,oe,Se,ee,be,ye,V,me,we,N=i;function ze(P,K){return t.getContext(P,K)}try{let P={alpha:!0,depth:n,stencil:r,antialias:o,premultipliedAlpha:l,preserveDrawingBuffer:c,powerPreference:h,failIfMajorPerformanceCaveat:u};if("setAttribute"in t&&t.setAttribute("data-engine","three.js r170"),t.addEventListener("webglcontextlost",Be,!1),t.addEventListener("webglcontextrestored",Ie,!1),t.addEventListener("webglcontextcreationerror",it,!1),N===null){let K="webgl2";if(N=ze(K,P),N===null)throw ze(K)?new Error("Error creating WebGL context with your selected attributes."):new Error("Error creating WebGL context.")}}catch(P){throw console.error("THREE.WebGLRenderer: "+P.message),P}function Te(){C=new Nf(N),C.init(),V=new $m(N,C),Y=new Lf(N,C,e,V),L=new Km(N,C),Y.reverseDepthBuffer&&d&&L.buffers.depth.setReversed(!0),Q=new Of(N),$=new Om,le=new Jm(N,C,L,$,Y,V,Q),_e=new Df(y),ve=new Uf(y),Ce=new Af(N),me=new Pf(N,Ce),Oe=new zf(N,Ce,Q,me),He=new Gf(N,Oe,Ce,Q),ee=new Bf(N,Y,le),ce=new If($),We=new Fm(y,_e,ve,C,Y,me,ce),Le=new eg(y,$),Xe=new Gm,J=new jm(C),Se=new Cf(y,_e,ve,L,He,p,l),oe=new Xm(y,He,Y),we=new tg(N,Q,Y,L),be=new kf(N,C,Q),ye=new Ff(N,C,Q),Q.programs=We.programs,y.capabilities=Y,y.extensions=C,y.properties=$,y.renderLists=Xe,y.shadowMap=oe,y.state=L,y.info=Q}Te();let Ae=new Oc(y,N);function Be(P){P.preventDefault(),console.log("THREE.WebGLRenderer: Context Lost."),w=!0}function Ie(){console.log("THREE.WebGLRenderer: Context Restored."),w=!1;let P=Q.autoReset,K=oe.enabled,se=oe.autoUpdate,de=oe.needsUpdate,te=oe.type;Te(),Q.autoReset=P,oe.enabled=K,oe.autoUpdate=se,oe.needsUpdate=de,oe.type=te}function it(P){console.error("THREE.WebGLRenderer: A WebGL context could not be created. Reason: ",P.statusMessage)}function Pt(P){let K=P.target;K.removeEventListener("dispose",Pt),(function(se){(function(de){let te=$.get(de).programs;te!==void 0&&(te.forEach((function(Me){We.releaseProgram(Me)})),de.isShaderMaterial&&We.releaseShaderCache(de))})(se),$.remove(se)})(K)}function Qt(P,K,se){P.transparent===!0&&P.side===2&&P.forceSinglePass===!1?(P.side=1,P.needsUpdate=!0,cn(P,K,se),P.side=0,P.needsUpdate=!0,cn(P,K,se),P.side=2):cn(P,K,se)}this.xr=Ae,this.getContext=function(){return N},this.getContextAttributes=function(){return N.getContextAttributes()},this.forceContextLoss=function(){let P=C.get("WEBGL_lose_context");P&&P.loseContext()},this.forceContextRestore=function(){let P=C.get("WEBGL_lose_context");P&&P.restoreContext()},this.getPixelRatio=function(){return ne},this.setPixelRatio=function(P){P!==void 0&&(ne=P,this.setSize(W,re,!1))},this.getSize=function(P){return P.set(W,re)},this.setSize=function(P,K,se=!0){Ae.isPresenting?console.warn("THREE.WebGLRenderer: Can't change size while VR device is presenting."):(W=P,re=K,t.width=Math.floor(P*ne),t.height=Math.floor(K*ne),se===!0&&(t.style.width=P+"px",t.style.height=K+"px"),this.setViewport(0,0,P,K))},this.getDrawingBufferSize=function(P){return P.set(W*ne,re*ne).floor()},this.setDrawingBufferSize=function(P,K,se){W=P,re=K,ne=se,t.width=Math.floor(P*se),t.height=Math.floor(K*se),this.setViewport(0,0,P,K)},this.getCurrentViewport=function(P){return P.copy(G)},this.getViewport=function(P){return P.copy(ae)},this.setViewport=function(P,K,se,de){P.isVector4?ae.set(P.x,P.y,P.z,P.w):ae.set(P,K,se,de),L.viewport(G.copy(ae).multiplyScalar(ne).round())},this.getScissor=function(P){return P.copy(X)},this.setScissor=function(P,K,se,de){P.isVector4?X.set(P.x,P.y,P.z,P.w):X.set(P,K,se,de),L.scissor(B.copy(X).multiplyScalar(ne).round())},this.getScissorTest=function(){return xe},this.setScissorTest=function(P){L.setScissorTest(xe=P)},this.setOpaqueSort=function(P){ge=P},this.setTransparentSort=function(P){Ee=P},this.getClearColor=function(P){return P.copy(Se.getClearColor())},this.setClearColor=function(){Se.setClearColor.apply(Se,arguments)},this.getClearAlpha=function(){return Se.getClearAlpha()},this.setClearAlpha=function(){Se.setClearAlpha.apply(Se,arguments)},this.clear=function(P=!0,K=!0,se=!0){let de=0;if(P){let te=!1;if(z!==null){let Me=z.texture.format;te=Me===Mh||Me===_h||Me===yh}if(te){let Me=z.texture.type,Ne=Me===Nn||Me===ta||Me===Br||Me===Wa||Me===vh||Me===bh,Ge=Se.getClearColor(),qe=Se.getClearAlpha(),Ze=Ge.r,tt=Ge.g,je=Ge.b;Ne?(m[0]=Ze,m[1]=tt,m[2]=je,m[3]=qe,N.clearBufferuiv(N.COLOR,0,m)):(x[0]=Ze,x[1]=tt,x[2]=je,x[3]=qe,N.clearBufferiv(N.COLOR,0,x))}else de|=N.COLOR_BUFFER_BIT}K&&(de|=N.DEPTH_BUFFER_BIT),se&&(de|=N.STENCIL_BUFFER_BIT,this.state.buffers.stencil.setMask(4294967295)),N.clear(de)},this.clearColor=function(){this.clear(!0,!1,!1)},this.clearDepth=function(){this.clear(!1,!0,!1)},this.clearStencil=function(){this.clear(!1,!1,!0)},this.dispose=function(){t.removeEventListener("webglcontextlost",Be,!1),t.removeEventListener("webglcontextrestored",Ie,!1),t.removeEventListener("webglcontextcreationerror",it,!1),Xe.dispose(),J.dispose(),$.dispose(),_e.dispose(),ve.dispose(),He.dispose(),me.dispose(),we.dispose(),We.dispose(),Ae.dispose(),Ae.removeEventListener("sessionstart",st),Ae.removeEventListener("sessionend",mi),ci.stop()},this.renderBufferDirect=function(P,K,se,de,te,Me){K===null&&(K=T);let Ne=te.isMesh&&te.matrixWorld.determinant()<0,Ge=(function(ut,hi,ii,nt,Ke){hi.isScene!==!0&&(hi=T),le.resetTextureUnits();let Li=hi.fog,il=nt.isMeshStandardMaterial?hi.environment:null,xr=z===null?y.outputColorSpace:z.isXRRenderTarget===!0?z.texture.colorSpace:ar,ba=(nt.isMeshStandardMaterial?ve:_e).get(nt.envMap||il),nl=nt.vertexColors===!0&&!!ii.attributes.color&&ii.attributes.color.itemSize===4,al=!!ii.attributes.tangent&&(!!nt.normalMap||nt.anisotropy>0),rl=!!ii.morphAttributes.position,An=!!ii.morphAttributes.normal,Ap=!!ii.morphAttributes.color,Kh=0;nt.toneMapped&&(z!==null&&z.isXRRenderTarget!==!0||(Kh=y.toneMapping));let Jh=ii.morphAttributes.position||ii.morphAttributes.normal||ii.morphAttributes.color,Rp=Jh!==void 0?Jh.length:0,ht=$.get(nt),Cp=v.state.lights;if(ue===!0&&(E===!0||ut!==O)){let wi=ut===O&&nt.id===F;ce.setState(nt,ut,wi)}let Ii=!1;nt.version===ht.__version?ht.needsLights&&ht.lightsStateVersion!==Cp.state.version||ht.outputColorSpace!==xr||Ke.isBatchedMesh&&ht.batching===!1?Ii=!0:Ke.isBatchedMesh||ht.batching!==!0?Ke.isBatchedMesh&&ht.batchingColor===!0&&Ke.colorTexture===null||Ke.isBatchedMesh&&ht.batchingColor===!1&&Ke.colorTexture!==null||Ke.isInstancedMesh&&ht.instancing===!1?Ii=!0:Ke.isInstancedMesh||ht.instancing!==!0?Ke.isSkinnedMesh&&ht.skinning===!1?Ii=!0:Ke.isSkinnedMesh||ht.skinning!==!0?Ke.isInstancedMesh&&ht.instancingColor===!0&&Ke.instanceColor===null||Ke.isInstancedMesh&&ht.instancingColor===!1&&Ke.instanceColor!==null||Ke.isInstancedMesh&&ht.instancingMorph===!0&&Ke.morphTexture===null||Ke.isInstancedMesh&&ht.instancingMorph===!1&&Ke.morphTexture!==null||ht.envMap!==ba||nt.fog===!0&&ht.fog!==Li?Ii=!0:ht.numClippingPlanes===void 0||ht.numClippingPlanes===ce.numPlanes&&ht.numIntersection===ce.numIntersection?(ht.vertexAlphas!==nl||ht.vertexTangents!==al||ht.morphTargets!==rl||ht.morphNormals!==An||ht.morphColors!==Ap||ht.toneMapping!==Kh||ht.morphTargetsCount!==Rp)&&(Ii=!0):Ii=!0:Ii=!0:Ii=!0:Ii=!0:(Ii=!0,ht.__version=nt.version);let qn=ht.currentProgram;Ii===!0&&(qn=cn(nt,hi,Ke));let $h=!1,yr=!1,sl=!1,Ht=qn.getUniforms(),Rn=ht.uniforms;if(L.useProgram(qn.program)&&($h=!0,yr=!0,sl=!0),nt.id!==F&&(F=nt.id,yr=!0),$h||O!==ut){L.buffers.depth.getReversed()?(S.copy(ut.projectionMatrix),(function(Wn){let Lt=Wn.elements;Lt[2]=.5*Lt[2]+.5*Lt[3],Lt[6]=.5*Lt[6]+.5*Lt[7],Lt[10]=.5*Lt[10]+.5*Lt[11],Lt[14]=.5*Lt[14]+.5*Lt[15]})(S),(function(Wn){let Lt=Wn.elements;Lt[11]===-1?(Lt[10]=-Lt[10]-1,Lt[14]=-Lt[14]):(Lt[10]=-Lt[10],Lt[14]=1-Lt[14])})(S),Ht.setValue(N,"projectionMatrix",S)):Ht.setValue(N,"projectionMatrix",ut.projectionMatrix),Ht.setValue(N,"viewMatrix",ut.matrixWorldInverse);let wi=Ht.map.cameraPosition;wi!==void 0&&wi.setValue(N,I.setFromMatrixPosition(ut.matrixWorld)),Y.logarithmicDepthBuffer&&Ht.setValue(N,"logDepthBufFC",2/(Math.log(ut.far+1)/Math.LN2)),(nt.isMeshPhongMaterial||nt.isMeshToonMaterial||nt.isMeshLambertMaterial||nt.isMeshBasicMaterial||nt.isMeshStandardMaterial||nt.isShaderMaterial)&&Ht.setValue(N,"isOrthographic",ut.isOrthographicCamera===!0),O!==ut&&(O=ut,yr=!0,sl=!0)}if(Ke.isSkinnedMesh){Ht.setOptional(N,Ke,"bindMatrix"),Ht.setOptional(N,Ke,"bindMatrixInverse");let wi=Ke.skeleton;wi&&(wi.boneTexture===null&&wi.computeBoneTexture(),Ht.setValue(N,"boneTexture",wi.boneTexture,le))}Ke.isBatchedMesh&&(Ht.setOptional(N,Ke,"batchingTexture"),Ht.setValue(N,"batchingTexture",Ke._matricesTexture,le),Ht.setOptional(N,Ke,"batchingIdTexture"),Ht.setValue(N,"batchingIdTexture",Ke._indirectTexture,le),Ht.setOptional(N,Ke,"batchingColorTexture"),Ke._colorsTexture!==null&&Ht.setValue(N,"batchingColorTexture",Ke._colorsTexture,le));let ol=ii.morphAttributes;ol.position===void 0&&ol.normal===void 0&&ol.color===void 0||ee.update(Ke,ii,qn),(yr||ht.receiveShadow!==Ke.receiveShadow)&&(ht.receiveShadow=Ke.receiveShadow,Ht.setValue(N,"receiveShadow",Ke.receiveShadow)),nt.isMeshGouraudMaterial&&nt.envMap!==null&&(Rn.envMap.value=ba,Rn.flipEnvMap.value=ba.isCubeTexture&&ba.isRenderTargetTexture===!1?-1:1),nt.isMeshStandardMaterial&&nt.envMap===null&&hi.environment!==null&&(Rn.envMapIntensity.value=hi.environmentIntensity),yr&&(Ht.setValue(N,"toneMappingExposure",y.toneMappingExposure),ht.needsLights&&(Di=sl,(Yi=Rn).ambientLightColor.needsUpdate=Di,Yi.lightProbe.needsUpdate=Di,Yi.directionalLights.needsUpdate=Di,Yi.directionalLightShadows.needsUpdate=Di,Yi.pointLights.needsUpdate=Di,Yi.pointLightShadows.needsUpdate=Di,Yi.spotLights.needsUpdate=Di,Yi.spotLightShadows.needsUpdate=Di,Yi.rectAreaLights.needsUpdate=Di,Yi.hemisphereLights.needsUpdate=Di),Li&&nt.fog===!0&&Le.refreshFogUniforms(Rn,Li),Le.refreshMaterialUniforms(Rn,nt,ne,re,v.state.transmissionRenderTarget[ut.id]),Va.upload(N,hn(ht),Rn,le));var Yi,Di;if(nt.isShaderMaterial&&nt.uniformsNeedUpdate===!0&&(Va.upload(N,hn(ht),Rn,le),nt.uniformsNeedUpdate=!1),nt.isSpriteMaterial&&Ht.setValue(N,"center",Ke.center),Ht.setValue(N,"modelViewMatrix",Ke.modelViewMatrix),Ht.setValue(N,"normalMatrix",Ke.normalMatrix),Ht.setValue(N,"modelMatrix",Ke.matrixWorld),nt.isShaderMaterial||nt.isRawShaderMaterial){let wi=nt.uniformsGroups;for(let Wn=0,Lt=wi.length;Wn<Lt;Wn++){let Zh=wi[Wn];we.update(Zh,qn),we.bind(Zh,qn)}}return qn})(P,K,se,de,te);L.setMaterial(de,Ne);let qe=se.index,Ze=1;if(de.wireframe===!0){if(qe=Oe.getWireframeAttribute(se),qe===void 0)return;Ze=2}let tt=se.drawRange,je=se.attributes.position,ot=tt.start*Ze,Gt=(tt.start+tt.count)*Ze;Me!==null&&(ot=Math.max(ot,Me.start*Ze),Gt=Math.min(Gt,(Me.start+Me.count)*Ze)),qe!==null?(ot=Math.max(ot,0),Gt=Math.min(Gt,qe.count)):je!=null&&(ot=Math.max(ot,0),Gt=Math.min(Gt,je.count));let At=Gt-ot;if(At<0||At===1/0)return;let Xt;me.setup(te,de,Ge,se,qe);let Ct=be;if(qe!==null&&(Xt=Ce.get(qe),Ct=ye,Ct.setIndex(Xt)),te.isMesh)de.wireframe===!0?(L.setLineWidth(de.wireframeLinewidth*k()),Ct.setMode(N.LINES)):Ct.setMode(N.TRIANGLES);else if(te.isLine){let ut=de.linewidth;ut===void 0&&(ut=1),L.setLineWidth(ut*k()),te.isLineSegments?Ct.setMode(N.LINES):te.isLineLoop?Ct.setMode(N.LINE_LOOP):Ct.setMode(N.LINE_STRIP)}else te.isPoints?Ct.setMode(N.POINTS):te.isSprite&&Ct.setMode(N.TRIANGLES);if(te.isBatchedMesh)if(te._multiDrawInstances!==null)Ct.renderMultiDrawInstances(te._multiDrawStarts,te._multiDrawCounts,te._multiDrawCount,te._multiDrawInstances);else if(C.get("WEBGL_multi_draw"))Ct.renderMultiDraw(te._multiDrawStarts,te._multiDrawCounts,te._multiDrawCount);else{let ut=te._multiDrawStarts,hi=te._multiDrawCounts,ii=te._multiDrawCount,nt=qe?Ce.get(qe).bytesPerElement:1,Ke=$.get(de).currentProgram.getUniforms();for(let Li=0;Li<ii;Li++)Ke.setValue(N,"_gl_DrawID",Li),Ct.render(ut[Li]/nt,hi[Li])}else if(te.isInstancedMesh)Ct.renderInstances(ot,At,te.count);else if(se.isInstancedBufferGeometry){let ut=se._maxInstanceCount!==void 0?se._maxInstanceCount:1/0,hi=Math.min(se.instanceCount,ut);Ct.renderInstances(ot,At,hi)}else Ct.render(ot,At)},this.compile=function(P,K,se=null){se===null&&(se=P),v=J.get(se),v.init(K),b.push(v),se.traverseVisible((function(te){te.isLight&&te.layers.test(K.layers)&&(v.pushLight(te),te.castShadow&&v.pushShadow(te))})),P!==se&&P.traverseVisible((function(te){te.isLight&&te.layers.test(K.layers)&&(v.pushLight(te),te.castShadow&&v.pushShadow(te))})),v.setupLights();let de=new Set;return P.traverse((function(te){if(!(te.isMesh||te.isPoints||te.isLine||te.isSprite))return;let Me=te.material;if(Me)if(Array.isArray(Me))for(let Ne=0;Ne<Me.length;Ne++){let Ge=Me[Ne];Qt(Ge,se,te),de.add(Ge)}else Qt(Me,se,te),de.add(Me)})),b.pop(),v=null,de},this.compileAsync=function(P,K,se=null){let de=this.compile(P,K,se);return new Promise((te=>{function Me(){de.forEach((function(Ne){$.get(Ne).currentProgram.isReady()&&de.delete(Ne)})),de.size!==0?setTimeout(Me,10):te(P)}C.get("KHR_parallel_shader_compile")!==null?Me():setTimeout(Me,10)}))};let Rt=null;function st(){ci.stop()}function mi(){ci.start()}let ci=new Pd;function Ye(P,K,se,de){if(P.visible===!1)return;if(P.layers.test(K.layers)){if(P.isGroup)se=P.renderOrder;else if(P.isLOD)P.autoUpdate===!0&&P.update(K);else if(P.isLight)v.pushLight(P),P.castShadow&&v.pushShadow(P);else if(P.isSprite){if(!P.frustumCulled||ie.intersectsSprite(P)){de&&M.setFromMatrixPosition(P.matrixWorld).applyMatrix4(U);let Me=He.update(P),Ne=P.material;Ne.visible&&f.push(P,Me,Ne,se,M.z,null)}}else if((P.isMesh||P.isLine||P.isPoints)&&(!P.frustumCulled||ie.intersectsObject(P))){let Me=He.update(P),Ne=P.material;if(de&&(P.boundingSphere!==void 0?(P.boundingSphere===null&&P.computeBoundingSphere(),M.copy(P.boundingSphere.center)):(Me.boundingSphere===null&&Me.computeBoundingSphere(),M.copy(Me.boundingSphere.center)),M.applyMatrix4(P.matrixWorld).applyMatrix4(U)),Array.isArray(Ne)){let Ge=Me.groups;for(let qe=0,Ze=Ge.length;qe<Ze;qe++){let tt=Ge[qe],je=Ne[tt.materialIndex];je&&je.visible&&f.push(P,Me,je,se,M.z,tt)}}else Ne.visible&&f.push(P,Me,Ne,se,M.z,null)}}let te=P.children;for(let Me=0,Ne=te.length;Me<Ne;Me++)Ye(te[Me],K,se,de)}function kt(P,K,se,de){let te=P.opaque,Me=P.transmissive,Ne=P.transparent;v.setupLightsView(se),ue===!0&&ce.setGlobalState(y.clippingPlanes,se),de&&L.viewport(G.copy(de)),te.length>0&&qt(te,K,se),Me.length>0&&qt(Me,K,se),Ne.length>0&&qt(Ne,K,se),L.buffers.depth.setTest(!0),L.buffers.depth.setMask(!0),L.buffers.color.setMask(!0),L.setPolygonOffset(!1)}function ti(P,K,se,de){if((se.isScene===!0?se.overrideMaterial:null)!==null)return;v.state.transmissionRenderTarget[de.id]===void 0&&(v.state.transmissionRenderTarget[de.id]=new Vi(1,1,{generateMipmaps:!0,type:C.has("EXT_color_buffer_half_float")||C.has("EXT_color_buffer_float")?pa:Nn,minFilter:Fa,samples:4,stencilBuffer:r,resolveDepthBuffer:!1,resolveStencilBuffer:!1,colorSpace:mt.workingColorSpace}));let te=v.state.transmissionRenderTarget[de.id],Me=de.viewport||G;te.setSize(Me.z,Me.w);let Ne=y.getRenderTarget();y.setRenderTarget(te),y.getClearColor(j),q=y.getClearAlpha(),q<1&&y.setClearColor(16777215,.5),y.clear(),_&&Se.render(se);let Ge=y.toneMapping;y.toneMapping=0;let qe=de.viewport;if(de.viewport!==void 0&&(de.viewport=void 0),v.setupLightsView(de),ue===!0&&ce.setGlobalState(y.clippingPlanes,de),qt(P,se,de),le.updateMultisampleRenderTarget(te),le.updateRenderTargetMipmap(te),C.has("WEBGL_multisampled_render_to_texture")===!1){let Ze=!1;for(let tt=0,je=K.length;tt<je;tt++){let ot=K[tt],Gt=ot.object,At=ot.geometry,Xt=ot.material,Ct=ot.group;if(Xt.side===2&&Gt.layers.test(de.layers)){let ut=Xt.side;Xt.side=1,Xt.needsUpdate=!0,ki(Gt,se,de,At,Xt,Ct),Xt.side=ut,Xt.needsUpdate=!0,Ze=!0}}Ze===!0&&(le.updateMultisampleRenderTarget(te),le.updateRenderTargetMipmap(te))}y.setRenderTarget(Ne),y.setClearColor(j,q),qe!==void 0&&(de.viewport=qe),y.toneMapping=Ge}function qt(P,K,se){let de=K.isScene===!0?K.overrideMaterial:null;for(let te=0,Me=P.length;te<Me;te++){let Ne=P[te],Ge=Ne.object,qe=Ne.geometry,Ze=de===null?Ne.material:de,tt=Ne.group;Ge.layers.test(se.layers)&&ki(Ge,K,se,qe,Ze,tt)}}function ki(P,K,se,de,te,Me){P.onBeforeRender(y,K,se,de,te,Me),P.modelViewMatrix.multiplyMatrices(se.matrixWorldInverse,P.matrixWorld),P.normalMatrix.getNormalMatrix(P.modelViewMatrix),te.onBeforeRender(y,K,se,de,P,Me),te.transparent===!0&&te.side===2&&te.forceSinglePass===!1?(te.side=1,te.needsUpdate=!0,y.renderBufferDirect(se,K,de,te,P,Me),te.side=0,te.needsUpdate=!0,y.renderBufferDirect(se,K,de,te,P,Me),te.side=2):y.renderBufferDirect(se,K,de,te,P,Me),P.onAfterRender(y,K,se,de,te,Me)}function cn(P,K,se){K.isScene!==!0&&(K=T);let de=$.get(P),te=v.state.lights,Me=v.state.shadowsArray,Ne=te.state.version,Ge=We.getParameters(P,te.state,Me,K,se),qe=We.getProgramCacheKey(Ge),Ze=de.programs;de.environment=P.isMeshStandardMaterial?K.environment:null,de.fog=K.fog,de.envMap=(P.isMeshStandardMaterial?ve:_e).get(P.envMap||de.environment),de.envMapRotation=de.environment!==null&&P.envMap===null?K.environmentRotation:P.envMapRotation,Ze===void 0&&(P.addEventListener("dispose",Pt),Ze=new Map,de.programs=Ze);let tt=Ze.get(qe);if(tt!==void 0){if(de.currentProgram===tt&&de.lightsStateVersion===Ne)return En(P,Ge),tt}else Ge.uniforms=We.getUniforms(P),P.onBeforeCompile(Ge,y),tt=We.acquireProgram(Ge,qe),Ze.set(qe,tt),de.uniforms=Ge.uniforms;let je=de.uniforms;return(P.isShaderMaterial||P.isRawShaderMaterial)&&P.clipping!==!0||(je.clippingPlanes=ce.uniform),En(P,Ge),de.needsLights=(function(ot){return ot.isMeshLambertMaterial||ot.isMeshToonMaterial||ot.isMeshPhongMaterial||ot.isMeshStandardMaterial||ot.isShadowMaterial||ot.isShaderMaterial&&ot.lights===!0})(P),de.lightsStateVersion=Ne,de.needsLights&&(je.ambientLightColor.value=te.state.ambient,je.lightProbe.value=te.state.probe,je.directionalLights.value=te.state.directional,je.directionalLightShadows.value=te.state.directionalShadow,je.spotLights.value=te.state.spot,je.spotLightShadows.value=te.state.spotShadow,je.rectAreaLights.value=te.state.rectArea,je.ltc_1.value=te.state.rectAreaLTC1,je.ltc_2.value=te.state.rectAreaLTC2,je.pointLights.value=te.state.point,je.pointLightShadows.value=te.state.pointShadow,je.hemisphereLights.value=te.state.hemi,je.directionalShadowMap.value=te.state.directionalShadowMap,je.directionalShadowMatrix.value=te.state.directionalShadowMatrix,je.spotShadowMap.value=te.state.spotShadowMap,je.spotLightMatrix.value=te.state.spotLightMatrix,je.spotLightMap.value=te.state.spotLightMap,je.pointShadowMap.value=te.state.pointShadowMap,je.pointShadowMatrix.value=te.state.pointShadowMatrix),de.currentProgram=tt,de.uniformsList=null,tt}function hn(P){if(P.uniformsList===null){let K=P.currentProgram.getUniforms();P.uniformsList=Va.seqWithValue(K.seq,P.uniforms)}return P.uniformsList}function En(P,K){let se=$.get(P);se.outputColorSpace=K.outputColorSpace,se.batching=K.batching,se.batchingColor=K.batchingColor,se.instancing=K.instancing,se.instancingColor=K.instancingColor,se.instancingMorph=K.instancingMorph,se.skinning=K.skinning,se.morphTargets=K.morphTargets,se.morphNormals=K.morphNormals,se.morphColors=K.morphColors,se.morphTargetsCount=K.morphTargetsCount,se.numClippingPlanes=K.numClippingPlanes,se.numIntersection=K.numClipIntersection,se.vertexAlphas=K.vertexAlphas,se.vertexTangents=K.vertexTangents,se.toneMapping=K.toneMapping}ci.setAnimationLoop((function(P){Rt&&Rt(P)})),typeof self<"u"&&ci.setContext(self),this.setAnimationLoop=function(P){Rt=P,Ae.setAnimationLoop(P),P===null?ci.stop():ci.start()},Ae.addEventListener("sessionstart",st),Ae.addEventListener("sessionend",mi),this.render=function(P,K){if(K!==void 0&&K.isCamera!==!0)return void console.error("THREE.WebGLRenderer.render: camera is not an instance of THREE.Camera.");if(w===!0)return;if(P.matrixWorldAutoUpdate===!0&&P.updateMatrixWorld(),K.parent===null&&K.matrixWorldAutoUpdate===!0&&K.updateMatrixWorld(),Ae.enabled===!0&&Ae.isPresenting===!0&&(Ae.cameraAutoUpdate===!0&&Ae.updateCamera(K),K=Ae.getCamera()),P.isScene===!0&&P.onBeforeRender(y,P,K,z),v=J.get(P,b.length),v.init(K),b.push(v),U.multiplyMatrices(K.projectionMatrix,K.matrixWorldInverse),ie.setFromProjectionMatrix(U),E=this.localClippingEnabled,ue=ce.init(this.clippingPlanes,E),f=Xe.get(P,g.length),f.init(),g.push(f),Ae.enabled===!0&&Ae.isPresenting===!0){let Me=y.xr.getDepthSensingMesh();Me!==null&&Ye(Me,K,-1/0,y.sortObjects)}Ye(P,K,0,y.sortObjects),f.finish(),y.sortObjects===!0&&f.sort(ge,Ee),_=Ae.enabled===!1||Ae.isPresenting===!1||Ae.hasDepthSensing()===!1,_&&Se.addToRenderList(f,P),this.info.render.frame++,ue===!0&&ce.beginShadows();let se=v.state.shadowsArray;oe.render(se,P,K),ue===!0&&ce.endShadows(),this.info.autoReset===!0&&this.info.reset();let de=f.opaque,te=f.transmissive;if(v.setupLights(),K.isArrayCamera){let Me=K.cameras;if(te.length>0)for(let Ne=0,Ge=Me.length;Ne<Ge;Ne++)ti(de,te,P,Me[Ne]);_&&Se.render(P);for(let Ne=0,Ge=Me.length;Ne<Ge;Ne++){let qe=Me[Ne];kt(f,P,qe,qe.viewport)}}else te.length>0&&ti(de,te,P,K),_&&Se.render(P),kt(f,P,K);z!==null&&(le.updateMultisampleRenderTarget(z),le.updateRenderTargetMipmap(z)),P.isScene===!0&&P.onAfterRender(y,P,K),me.resetDefaultState(),F=-1,O=null,b.pop(),b.length>0?(v=b[b.length-1],ue===!0&&ce.setGlobalState(y.clippingPlanes,v.state.camera)):v=null,g.pop(),f=g.length>0?g[g.length-1]:null},this.getActiveCubeFace=function(){return A},this.getActiveMipmapLevel=function(){return D},this.getRenderTarget=function(){return z},this.setRenderTargetTextures=function(P,K,se){$.get(P.texture).__webglTexture=K,$.get(P.depthTexture).__webglTexture=se;let de=$.get(P);de.__hasExternalTextures=!0,de.__autoAllocateDepthBuffer=se===void 0,de.__autoAllocateDepthBuffer||C.has("WEBGL_multisampled_render_to_texture")===!0&&(console.warn("THREE.WebGLRenderer: Render-to-texture extension was disabled because an external texture was provided"),de.__useRenderToTexture=!1)},this.setRenderTargetFramebuffer=function(P,K){let se=$.get(P);se.__webglFramebuffer=K,se.__useDefaultFramebuffer=K===void 0},this.setRenderTarget=function(P,K=0,se=0){z=P,A=K,D=se;let de=!0,te=null,Me=!1,Ne=!1;if(P){let Ge=$.get(P);if(Ge.__useDefaultFramebuffer!==void 0)L.bindFramebuffer(N.FRAMEBUFFER,null),de=!1;else if(Ge.__webglFramebuffer===void 0)le.setupRenderTarget(P);else if(Ge.__hasExternalTextures)le.rebindTextures(P,$.get(P.texture).__webglTexture,$.get(P.depthTexture).__webglTexture);else if(P.depthBuffer){let tt=P.depthTexture;if(Ge.__boundDepthTexture!==tt){if(tt!==null&&$.has(tt)&&(P.width!==tt.image.width||P.height!==tt.image.height))throw new Error("WebGLRenderTarget: Attached DepthTexture is initialized to the incorrect size.");le.setupDepthRenderbuffer(P)}}let qe=P.texture;(qe.isData3DTexture||qe.isDataArrayTexture||qe.isCompressedArrayTexture)&&(Ne=!0);let Ze=$.get(P).__webglFramebuffer;P.isWebGLCubeRenderTarget?(te=Array.isArray(Ze[K])?Ze[K][se]:Ze[K],Me=!0):te=P.samples>0&&le.useMultisampledRTT(P)===!1?$.get(P).__webglMultisampledFramebuffer:Array.isArray(Ze)?Ze[se]:Ze,G.copy(P.viewport),B.copy(P.scissor),Z=P.scissorTest}else G.copy(ae).multiplyScalar(ne).floor(),B.copy(X).multiplyScalar(ne).floor(),Z=xe;if(L.bindFramebuffer(N.FRAMEBUFFER,te)&&de&&L.drawBuffers(P,te),L.viewport(G),L.scissor(B),L.setScissorTest(Z),Me){let Ge=$.get(P.texture);N.framebufferTexture2D(N.FRAMEBUFFER,N.COLOR_ATTACHMENT0,N.TEXTURE_CUBE_MAP_POSITIVE_X+K,Ge.__webglTexture,se)}else if(Ne){let Ge=$.get(P.texture),qe=K||0;N.framebufferTextureLayer(N.FRAMEBUFFER,N.COLOR_ATTACHMENT0,Ge.__webglTexture,se||0,qe)}F=-1},this.readRenderTargetPixels=function(P,K,se,de,te,Me,Ne){if(!P||!P.isWebGLRenderTarget)return void console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not THREE.WebGLRenderTarget.");let Ge=$.get(P).__webglFramebuffer;if(P.isWebGLCubeRenderTarget&&Ne!==void 0&&(Ge=Ge[Ne]),Ge){L.bindFramebuffer(N.FRAMEBUFFER,Ge);try{let qe=P.texture,Ze=qe.format,tt=qe.type;if(!Y.textureFormatReadable(Ze))return void console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not in RGBA or implementation defined format.");if(!Y.textureTypeReadable(tt))return void console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not in UnsignedByteType or implementation defined type.");K>=0&&K<=P.width-de&&se>=0&&se<=P.height-te&&N.readPixels(K,se,de,te,V.convert(Ze),V.convert(tt),Me)}finally{let qe=z!==null?$.get(z).__webglFramebuffer:null;L.bindFramebuffer(N.FRAMEBUFFER,qe)}}},this.readRenderTargetPixelsAsync=async function(P,K,se,de,te,Me,Ne){if(!P||!P.isWebGLRenderTarget)throw new Error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not THREE.WebGLRenderTarget.");let Ge=$.get(P).__webglFramebuffer;if(P.isWebGLCubeRenderTarget&&Ne!==void 0&&(Ge=Ge[Ne]),Ge){let qe=P.texture,Ze=qe.format,tt=qe.type;if(!Y.textureFormatReadable(Ze))throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: renderTarget is not in RGBA or implementation defined format.");if(!Y.textureTypeReadable(tt))throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: renderTarget is not in UnsignedByteType or implementation defined type.");if(K>=0&&K<=P.width-de&&se>=0&&se<=P.height-te){L.bindFramebuffer(N.FRAMEBUFFER,Ge);let je=N.createBuffer();N.bindBuffer(N.PIXEL_PACK_BUFFER,je),N.bufferData(N.PIXEL_PACK_BUFFER,Me.byteLength,N.STREAM_READ),N.readPixels(K,se,de,te,V.convert(Ze),V.convert(tt),0);let ot=z!==null?$.get(z).__webglFramebuffer:null;L.bindFramebuffer(N.FRAMEBUFFER,ot);let Gt=N.fenceSync(N.SYNC_GPU_COMMANDS_COMPLETE,0);return N.flush(),await(function(At,Xt,Ct){return new Promise((function(ut,hi){setTimeout((function ii(){switch(At.clientWaitSync(Xt,At.SYNC_FLUSH_COMMANDS_BIT,0)){case At.WAIT_FAILED:hi();break;case At.TIMEOUT_EXPIRED:setTimeout(ii,Ct);break;default:ut()}}),Ct)}))})(N,Gt,4),N.bindBuffer(N.PIXEL_PACK_BUFFER,je),N.getBufferSubData(N.PIXEL_PACK_BUFFER,0,Me),N.deleteBuffer(je),N.deleteSync(Gt),Me}throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: requested read bounds are out of range.")}},this.copyFramebufferToTexture=function(P,K=null,se=0){P.isTexture!==!0&&(Dr("WebGLRenderer: copyFramebufferToTexture function signature has changed."),K=arguments[0]||null,P=arguments[1]);let de=Math.pow(2,-se),te=Math.floor(P.image.width*de),Me=Math.floor(P.image.height*de),Ne=K!==null?K.x:0,Ge=K!==null?K.y:0;le.setTexture2D(P,0),N.copyTexSubImage2D(N.TEXTURE_2D,se,0,0,Ne,Ge,te,Me),L.unbindTexture()},this.copyTextureToTexture=function(P,K,se=null,de=null,te=0){let Me,Ne,Ge,qe,Ze,tt,je,ot,Gt;P.isTexture!==!0&&(Dr("WebGLRenderer: copyTextureToTexture function signature has changed."),de=arguments[0]||null,P=arguments[1],K=arguments[2],te=arguments[3]||0,se=null);let At=P.isCompressedTexture?P.mipmaps[te]:P.image;se!==null?(Me=se.max.x-se.min.x,Ne=se.max.y-se.min.y,Ge=se.isBox3?se.max.z-se.min.z:1,qe=se.min.x,Ze=se.min.y,tt=se.isBox3?se.min.z:0):(Me=At.width,Ne=At.height,Ge=At.depth||1,qe=0,Ze=0,tt=0),de!==null?(je=de.x,ot=de.y,Gt=de.z):(je=0,ot=0,Gt=0);let Xt=V.convert(K.format),Ct=V.convert(K.type),ut;K.isData3DTexture?(le.setTexture3D(K,0),ut=N.TEXTURE_3D):K.isDataArrayTexture||K.isCompressedArrayTexture?(le.setTexture2DArray(K,0),ut=N.TEXTURE_2D_ARRAY):(le.setTexture2D(K,0),ut=N.TEXTURE_2D),N.pixelStorei(N.UNPACK_FLIP_Y_WEBGL,K.flipY),N.pixelStorei(N.UNPACK_PREMULTIPLY_ALPHA_WEBGL,K.premultiplyAlpha),N.pixelStorei(N.UNPACK_ALIGNMENT,K.unpackAlignment);let hi=N.getParameter(N.UNPACK_ROW_LENGTH),ii=N.getParameter(N.UNPACK_IMAGE_HEIGHT),nt=N.getParameter(N.UNPACK_SKIP_PIXELS),Ke=N.getParameter(N.UNPACK_SKIP_ROWS),Li=N.getParameter(N.UNPACK_SKIP_IMAGES);N.pixelStorei(N.UNPACK_ROW_LENGTH,At.width),N.pixelStorei(N.UNPACK_IMAGE_HEIGHT,At.height),N.pixelStorei(N.UNPACK_SKIP_PIXELS,qe),N.pixelStorei(N.UNPACK_SKIP_ROWS,Ze),N.pixelStorei(N.UNPACK_SKIP_IMAGES,tt);let il=P.isDataArrayTexture||P.isData3DTexture,xr=K.isDataArrayTexture||K.isData3DTexture;if(P.isRenderTargetTexture||P.isDepthTexture){let ba=$.get(P),nl=$.get(K),al=$.get(ba.__renderTarget),rl=$.get(nl.__renderTarget);L.bindFramebuffer(N.READ_FRAMEBUFFER,al.__webglFramebuffer),L.bindFramebuffer(N.DRAW_FRAMEBUFFER,rl.__webglFramebuffer);for(let An=0;An<Ge;An++)il&&N.framebufferTextureLayer(N.READ_FRAMEBUFFER,N.COLOR_ATTACHMENT0,$.get(P).__webglTexture,te,tt+An),P.isDepthTexture?(xr&&N.framebufferTextureLayer(N.DRAW_FRAMEBUFFER,N.COLOR_ATTACHMENT0,$.get(K).__webglTexture,te,Gt+An),N.blitFramebuffer(qe,Ze,Me,Ne,je,ot,Me,Ne,N.DEPTH_BUFFER_BIT,N.NEAREST)):xr?N.copyTexSubImage3D(ut,te,je,ot,Gt+An,qe,Ze,Me,Ne):N.copyTexSubImage2D(ut,te,je,ot,Gt+An,qe,Ze,Me,Ne);L.bindFramebuffer(N.READ_FRAMEBUFFER,null),L.bindFramebuffer(N.DRAW_FRAMEBUFFER,null)}else xr?P.isDataTexture||P.isData3DTexture?N.texSubImage3D(ut,te,je,ot,Gt,Me,Ne,Ge,Xt,Ct,At.data):K.isCompressedArrayTexture?N.compressedTexSubImage3D(ut,te,je,ot,Gt,Me,Ne,Ge,Xt,At.data):N.texSubImage3D(ut,te,je,ot,Gt,Me,Ne,Ge,Xt,Ct,At):P.isDataTexture?N.texSubImage2D(N.TEXTURE_2D,te,je,ot,Me,Ne,Xt,Ct,At.data):P.isCompressedTexture?N.compressedTexSubImage2D(N.TEXTURE_2D,te,je,ot,At.width,At.height,Xt,At.data):N.texSubImage2D(N.TEXTURE_2D,te,je,ot,Me,Ne,Xt,Ct,At);N.pixelStorei(N.UNPACK_ROW_LENGTH,hi),N.pixelStorei(N.UNPACK_IMAGE_HEIGHT,ii),N.pixelStorei(N.UNPACK_SKIP_PIXELS,nt),N.pixelStorei(N.UNPACK_SKIP_ROWS,Ke),N.pixelStorei(N.UNPACK_SKIP_IMAGES,Li),te===0&&K.generateMipmaps&&N.generateMipmap(ut),L.unbindTexture()},this.copyTextureToTexture3D=function(P,K,se=null,de=null,te=0){return P.isTexture!==!0&&(Dr("WebGLRenderer: copyTextureToTexture3D function signature has changed."),se=arguments[0]||null,de=arguments[1]||null,P=arguments[2],K=arguments[3],te=arguments[4]||0),Dr('WebGLRenderer: copyTextureToTexture3D function has been deprecated. Use "copyTextureToTexture" instead.'),this.copyTextureToTexture(P,K,se,de,te)},this.initRenderTarget=function(P){$.get(P).__webglFramebuffer===void 0&&le.setupRenderTarget(P)},this.initTexture=function(P){P.isCubeTexture?le.setTextureCube(P,0):P.isData3DTexture?le.setTexture3D(P,0):P.isDataArrayTexture||P.isCompressedArrayTexture?le.setTexture2DArray(P,0):le.setTexture2D(P,0),L.unbindTexture()},this.resetState=function(){A=0,D=0,z=null,L.reset(),me.reset()},typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("observe",{detail:this}))}get coordinateSystem(){return Xa}get outputColorSpace(){return this._outputColorSpace}set outputColorSpace(e){this._outputColorSpace=e;let t=this.getContext();t.drawingBufferColorspace=mt._getDrawingBufferColorSpace(e),t.unpackColorSpace=mt._getUnpackColorSpace()}},go=class a{constructor(e,t=25e-5){this.isFogExp2=!0,this.name="",this.color=new he(e),this.density=t}clone(){return new a(this.color,this.density)}toJSON(){return{type:"FogExp2",name:this.name,color:this.color.getHex(),density:this.density}}},vo=class a{constructor(e,t=1,i=1e3){this.isFog=!0,this.name="",this.color=new he(e),this.near=t,this.far=i}clone(){return new a(this.color,this.near,this.far)}toJSON(){return{type:"Fog",name:this.name,color:this.color.getHex(),near:this.near,far:this.far}}},_n=class extends jt{constructor(){super(),this.isScene=!0,this.type="Scene",this.background=null,this.environment=null,this.fog=null,this.backgroundBlurriness=0,this.backgroundIntensity=1,this.backgroundRotation=new Mi,this.environmentIntensity=1,this.environmentRotation=new Mi,this.overrideMaterial=null,typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("observe",{detail:this}))}copy(e,t){return super.copy(e,t),e.background!==null&&(this.background=e.background.clone()),e.environment!==null&&(this.environment=e.environment.clone()),e.fog!==null&&(this.fog=e.fog.clone()),this.backgroundBlurriness=e.backgroundBlurriness,this.backgroundIntensity=e.backgroundIntensity,this.backgroundRotation.copy(e.backgroundRotation),this.environmentIntensity=e.environmentIntensity,this.environmentRotation.copy(e.environmentRotation),e.overrideMaterial!==null&&(this.overrideMaterial=e.overrideMaterial.clone()),this.matrixAutoUpdate=e.matrixAutoUpdate,this}toJSON(e){let t=super.toJSON(e);return this.fog!==null&&(t.object.fog=this.fog.toJSON()),this.backgroundBlurriness>0&&(t.object.backgroundBlurriness=this.backgroundBlurriness),this.backgroundIntensity!==1&&(t.object.backgroundIntensity=this.backgroundIntensity),t.object.backgroundRotation=this.backgroundRotation.toArray(),this.environmentIntensity!==1&&(t.object.environmentIntensity=this.environmentIntensity),t.object.environmentRotation=this.environmentRotation.toArray(),t}},Qa=class{constructor(e,t){this.isInterleavedBuffer=!0,this.array=e,this.stride=t,this.count=e!==void 0?e.length/t:0,this.usage=Sc,this.updateRanges=[],this.version=0,this.uuid=Zi()}onUploadCallback(){}set needsUpdate(e){e===!0&&this.version++}setUsage(e){return this.usage=e,this}addUpdateRange(e,t){this.updateRanges.push({start:e,count:t})}clearUpdateRanges(){this.updateRanges.length=0}copy(e){return this.array=new e.array.constructor(e.array),this.count=e.count,this.stride=e.stride,this.usage=e.usage,this}copyAt(e,t,i){e*=this.stride,i*=t.stride;for(let n=0,r=this.stride;n<r;n++)this.array[e+n]=t.array[i+n];return this}set(e,t=0){return this.array.set(e,t),this}clone(e){e.arrayBuffers===void 0&&(e.arrayBuffers={}),this.array.buffer._uuid===void 0&&(this.array.buffer._uuid=Zi()),e.arrayBuffers[this.array.buffer._uuid]===void 0&&(e.arrayBuffers[this.array.buffer._uuid]=this.array.slice(0).buffer);let t=new this.array.constructor(e.arrayBuffers[this.array.buffer._uuid]),i=new this.constructor(t,this.stride);return i.setUsage(this.usage),i}onUpload(e){return this.onUploadCallback=e,this}toJSON(e){return e.arrayBuffers===void 0&&(e.arrayBuffers={}),this.array.buffer._uuid===void 0&&(this.array.buffer._uuid=Zi()),e.arrayBuffers[this.array.buffer._uuid]===void 0&&(e.arrayBuffers[this.array.buffer._uuid]=Array.from(new Uint32Array(this.array.buffer))),{uuid:this.uuid,buffer:this.array.buffer._uuid,type:this.array.constructor.name,stride:this.stride}}},ui=new R,ia=class a{constructor(e,t,i,n=!1){this.isInterleavedBufferAttribute=!0,this.name="",this.data=e,this.itemSize=t,this.offset=i,this.normalized=n}get count(){return this.data.count}get array(){return this.data.array}set needsUpdate(e){this.data.needsUpdate=e}applyMatrix4(e){for(let t=0,i=this.data.count;t<i;t++)ui.fromBufferAttribute(this,t),ui.applyMatrix4(e),this.setXYZ(t,ui.x,ui.y,ui.z);return this}applyNormalMatrix(e){for(let t=0,i=this.count;t<i;t++)ui.fromBufferAttribute(this,t),ui.applyNormalMatrix(e),this.setXYZ(t,ui.x,ui.y,ui.z);return this}transformDirection(e){for(let t=0,i=this.count;t<i;t++)ui.fromBufferAttribute(this,t),ui.transformDirection(e),this.setXYZ(t,ui.x,ui.y,ui.z);return this}getComponent(e,t){let i=this.array[e*this.data.stride+this.offset+t];return this.normalized&&(i=Fi(i,this.array)),i}setComponent(e,t,i){return this.normalized&&(i=yt(i,this.array)),this.data.array[e*this.data.stride+this.offset+t]=i,this}setX(e,t){return this.normalized&&(t=yt(t,this.array)),this.data.array[e*this.data.stride+this.offset]=t,this}setY(e,t){return this.normalized&&(t=yt(t,this.array)),this.data.array[e*this.data.stride+this.offset+1]=t,this}setZ(e,t){return this.normalized&&(t=yt(t,this.array)),this.data.array[e*this.data.stride+this.offset+2]=t,this}setW(e,t){return this.normalized&&(t=yt(t,this.array)),this.data.array[e*this.data.stride+this.offset+3]=t,this}getX(e){let t=this.data.array[e*this.data.stride+this.offset];return this.normalized&&(t=Fi(t,this.array)),t}getY(e){let t=this.data.array[e*this.data.stride+this.offset+1];return this.normalized&&(t=Fi(t,this.array)),t}getZ(e){let t=this.data.array[e*this.data.stride+this.offset+2];return this.normalized&&(t=Fi(t,this.array)),t}getW(e){let t=this.data.array[e*this.data.stride+this.offset+3];return this.normalized&&(t=Fi(t,this.array)),t}setXY(e,t,i){return e=e*this.data.stride+this.offset,this.normalized&&(t=yt(t,this.array),i=yt(i,this.array)),this.data.array[e+0]=t,this.data.array[e+1]=i,this}setXYZ(e,t,i,n){return e=e*this.data.stride+this.offset,this.normalized&&(t=yt(t,this.array),i=yt(i,this.array),n=yt(n,this.array)),this.data.array[e+0]=t,this.data.array[e+1]=i,this.data.array[e+2]=n,this}setXYZW(e,t,i,n,r){return e=e*this.data.stride+this.offset,this.normalized&&(t=yt(t,this.array),i=yt(i,this.array),n=yt(n,this.array),r=yt(r,this.array)),this.data.array[e+0]=t,this.data.array[e+1]=i,this.data.array[e+2]=n,this.data.array[e+3]=r,this}clone(e){if(e===void 0){console.log("THREE.InterleavedBufferAttribute.clone(): Cloning an interleaved buffer attribute will de-interleave buffer data.");let t=[];for(let i=0;i<this.count;i++){let n=i*this.data.stride+this.offset;for(let r=0;r<this.itemSize;r++)t.push(this.data.array[n+r])}return new Tt(new this.array.constructor(t),this.itemSize,this.normalized)}return e.interleavedBuffers===void 0&&(e.interleavedBuffers={}),e.interleavedBuffers[this.data.uuid]===void 0&&(e.interleavedBuffers[this.data.uuid]=this.data.clone(e)),new a(e.interleavedBuffers[this.data.uuid],this.itemSize,this.offset,this.normalized)}toJSON(e){if(e===void 0){console.log("THREE.InterleavedBufferAttribute.toJSON(): Serializing an interleaved buffer attribute will de-interleave buffer data.");let t=[];for(let i=0;i<this.count;i++){let n=i*this.data.stride+this.offset;for(let r=0;r<this.itemSize;r++)t.push(this.data.array[n+r])}return{itemSize:this.itemSize,type:this.array.constructor.name,array:t,normalized:this.normalized}}return e.interleavedBuffers===void 0&&(e.interleavedBuffers={}),e.interleavedBuffers[this.data.uuid]===void 0&&(e.interleavedBuffers[this.data.uuid]=this.data.toJSON(e)),{isInterleavedBufferAttribute:!0,itemSize:this.itemSize,data:this.data.uuid,offset:this.offset,normalized:this.normalized}}},Wr=class extends qi{static get type(){return"SpriteMaterial"}constructor(e){super(),this.isSpriteMaterial=!0,this.color=new he(16777215),this.map=null,this.alphaMap=null,this.rotation=0,this.sizeAttenuation=!0,this.transparent=!0,this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.alphaMap=e.alphaMap,this.rotation=e.rotation,this.sizeAttenuation=e.sizeAttenuation,this.fog=e.fog,this}},La,Ar=new R,Ia=new R,Da=new R,Ua=new fe,Rr=new fe,Ud=new $e,Os=new R,Cr=new R,Bs=new R,Yu=new fe,Nl=new fe,Ku=new fe,bo=class extends jt{constructor(e=new Wr){if(super(),this.isSprite=!0,this.type="Sprite",La===void 0){La=new at;let t=new Float32Array([-.5,-.5,0,0,0,.5,-.5,0,1,0,.5,.5,0,1,1,-.5,.5,0,0,1]),i=new Qa(t,5);La.setIndex([0,1,2,0,2,3]),La.setAttribute("position",new ia(i,3,0,!1)),La.setAttribute("uv",new ia(i,2,3,!1))}this.geometry=La,this.material=e,this.center=new fe(.5,.5)}raycast(e,t){e.camera===null&&console.error('THREE.Sprite: "Raycaster.camera" needs to be set in order to raycast against sprites.'),Ia.setFromMatrixScale(this.matrixWorld),Ud.copy(e.camera.matrixWorld),this.modelViewMatrix.multiplyMatrices(e.camera.matrixWorldInverse,this.matrixWorld),Da.setFromMatrixPosition(this.modelViewMatrix),e.camera.isPerspectiveCamera&&this.material.sizeAttenuation===!1&&Ia.multiplyScalar(-Da.z);let i=this.material.rotation,n,r;i!==0&&(r=Math.cos(i),n=Math.sin(i));let s=this.center;Gs(Os.set(-.5,-.5,0),Da,s,Ia,n,r),Gs(Cr.set(.5,-.5,0),Da,s,Ia,n,r),Gs(Bs.set(.5,.5,0),Da,s,Ia,n,r),Yu.set(0,0),Nl.set(1,0),Ku.set(1,1);let o=e.ray.intersectTriangle(Os,Cr,Bs,!1,Ar);if(o===null&&(Gs(Cr.set(-.5,.5,0),Da,s,Ia,n,r),Nl.set(0,1),o=e.ray.intersectTriangle(Os,Bs,Cr,!1,Ar),o===null))return;let l=e.ray.origin.distanceTo(Ar);l<e.near||l>e.far||t.push({distance:l,point:Ar.clone(),uv:bn.getInterpolation(Ar,Os,Cr,Bs,Yu,Nl,Ku,new fe),face:null,object:this})}copy(e,t){return super.copy(e,t),e.center!==void 0&&this.center.copy(e.center),this.material=e.material,this}};function Gs(a,e,t,i,n,r){Ua.subVectors(a,t).addScalar(.5).multiply(i),n!==void 0?(Rr.x=r*Ua.x-n*Ua.y,Rr.y=n*Ua.x+r*Ua.y):Rr.copy(Ua),a.copy(e),a.x+=Rr.x,a.y+=Rr.y,a.applyMatrix4(Ud)}var t0=new R,i0=new R;var n0=new R,a0=new bt,r0=new bt,s0=new R,o0=new $e,l0=new R,c0=new _i,h0=new $e,u0=new Ka;var Bc=class extends pi{constructor(e=null,t=1,i=1,n,r,s,o,l,c=1003,h=1003,u,d){super(null,s,o,l,c,h,n,r,u,d),this.isDataTexture=!0,this.image={data:e,width:t,height:i},this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1}},d0=new $e,p0=new $e;var na=class extends Tt{constructor(e,t,i,n=1){super(e,t,i),this.isInstancedBufferAttribute=!0,this.meshPerAttribute=n}copy(e){return super.copy(e),this.meshPerAttribute=e.meshPerAttribute,this}toJSON(){let e=super.toJSON();return e.meshPerAttribute=this.meshPerAttribute,e.isInstancedBufferAttribute=!0,e}},Na=new $e,Ju=new $e,Vs=[],$u=new Hi,ig=new $e,Pr=new Ue,kr=new _i,jr=class extends Ue{constructor(e,t,i){super(e,t),this.isInstancedMesh=!0,this.instanceMatrix=new na(new Float32Array(16*i),16),this.instanceColor=null,this.morphTexture=null,this.count=i,this.boundingBox=null,this.boundingSphere=null;for(let n=0;n<i;n++)this.setMatrixAt(n,ig)}computeBoundingBox(){let e=this.geometry,t=this.count;this.boundingBox===null&&(this.boundingBox=new Hi),e.boundingBox===null&&e.computeBoundingBox(),this.boundingBox.makeEmpty();for(let i=0;i<t;i++)this.getMatrixAt(i,Na),$u.copy(e.boundingBox).applyMatrix4(Na),this.boundingBox.union($u)}computeBoundingSphere(){let e=this.geometry,t=this.count;this.boundingSphere===null&&(this.boundingSphere=new _i),e.boundingSphere===null&&e.computeBoundingSphere(),this.boundingSphere.makeEmpty();for(let i=0;i<t;i++)this.getMatrixAt(i,Na),kr.copy(e.boundingSphere).applyMatrix4(Na),this.boundingSphere.union(kr)}copy(e,t){return super.copy(e,t),this.instanceMatrix.copy(e.instanceMatrix),e.morphTexture!==null&&(this.morphTexture=e.morphTexture.clone()),e.instanceColor!==null&&(this.instanceColor=e.instanceColor.clone()),this.count=e.count,e.boundingBox!==null&&(this.boundingBox=e.boundingBox.clone()),e.boundingSphere!==null&&(this.boundingSphere=e.boundingSphere.clone()),this}getColorAt(e,t){t.fromArray(this.instanceColor.array,3*e)}getMatrixAt(e,t){t.fromArray(this.instanceMatrix.array,16*e)}getMorphAt(e,t){let i=t.morphTargetInfluences,n=this.morphTexture.source.data.data,r=e*(i.length+1)+1;for(let s=0;s<i.length;s++)i[s]=n[r+s]}raycast(e,t){let i=this.matrixWorld,n=this.count;if(Pr.geometry=this.geometry,Pr.material=this.material,Pr.material!==void 0&&(this.boundingSphere===null&&this.computeBoundingSphere(),kr.copy(this.boundingSphere),kr.applyMatrix4(i),e.ray.intersectsSphere(kr)!==!1))for(let r=0;r<n;r++){this.getMatrixAt(r,Na),Ju.multiplyMatrices(i,Na),Pr.matrixWorld=Ju,Pr.raycast(e,Vs);for(let s=0,o=Vs.length;s<o;s++){let l=Vs[s];l.instanceId=r,l.object=this,t.push(l)}Vs.length=0}}setColorAt(e,t){this.instanceColor===null&&(this.instanceColor=new na(new Float32Array(3*this.instanceMatrix.count).fill(1),3)),t.toArray(this.instanceColor.array,3*e)}setMatrixAt(e,t){t.toArray(this.instanceMatrix.array,16*e)}setMorphAt(e,t){let i=t.morphTargetInfluences,n=i.length+1;this.morphTexture===null&&(this.morphTexture=new Bc(new Float32Array(n*this.count),n,this.count,xh,Ji));let r=this.morphTexture.source.data.data,s=0;for(let c=0;c<i.length;c++)s+=i[c];let o=this.geometry.morphTargetsRelative?1:1-s,l=n*e;r[l]=o,r.set(i,l+1)}updateMorphTargets(){}dispose(){return this.dispatchEvent({type:"dispose"}),this.morphTexture!==null&&(this.morphTexture.dispose(),this.morphTexture=null),this}};var Gc=class{constructor(){this.index=0,this.pool=[],this.list=[]}push(e,t,i,n){let r=this.pool,s=this.list;this.index>=r.length&&r.push({start:-1,count:-1,z:-1,index:-1});let o=r[this.index];s.push(o),this.index++,o.start=e,o.count=t,o.z=i,o.index=n}reset(){this.list.length=0,this.index=0}},f0=new $e,m0=new he(1,1,1),g0=new $a,v0=new Hi,b0=new _i,x0=new R,y0=new R,_0=new R,M0=new Gc,S0=new Ue;var xo=class extends qi{static get type(){return"LineBasicMaterial"}constructor(e){super(),this.isLineBasicMaterial=!0,this.color=new he(16777215),this.map=null,this.linewidth=1,this.linecap="round",this.linejoin="round",this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.linewidth=e.linewidth,this.linecap=e.linecap,this.linejoin=e.linejoin,this.fog=e.fog,this}},yo=new R,_o=new R,Zu=new $e,Lr=new Ka,Hs=new _i,zl=new R,Qu=new R,Xr=class extends jt{constructor(e=new at,t=new xo){super(),this.isLine=!0,this.type="Line",this.geometry=e,this.material=t,this.updateMorphTargets()}copy(e,t){return super.copy(e,t),this.material=Array.isArray(e.material)?e.material.slice():e.material,this.geometry=e.geometry,this}computeLineDistances(){let e=this.geometry;if(e.index===null){let t=e.attributes.position,i=[0];for(let n=1,r=t.count;n<r;n++)yo.fromBufferAttribute(t,n-1),_o.fromBufferAttribute(t,n),i[n]=i[n-1],i[n]+=yo.distanceTo(_o);e.setAttribute("lineDistance",new De(i,1))}else console.warn("THREE.Line.computeLineDistances(): Computation only possible with non-indexed BufferGeometry.");return this}raycast(e,t){let i=this.geometry,n=this.matrixWorld,r=e.params.Line.threshold,s=i.drawRange;if(i.boundingSphere===null&&i.computeBoundingSphere(),Hs.copy(i.boundingSphere),Hs.applyMatrix4(n),Hs.radius+=r,e.ray.intersectsSphere(Hs)===!1)return;Zu.copy(n).invert(),Lr.copy(e.ray).applyMatrix4(Zu);let o=r/((this.scale.x+this.scale.y+this.scale.z)/3),l=o*o,c=this.isLineSegments?2:1,h=i.index,u=i.attributes.position;if(h!==null){let d=Math.max(0,s.start),p=Math.min(h.count,s.start+s.count);for(let m=d,x=p-1;m<x;m+=c){let f=h.getX(m),v=h.getX(m+1),g=qs(this,e,Lr,l,f,v);g&&t.push(g)}if(this.isLineLoop){let m=h.getX(p-1),x=h.getX(d),f=qs(this,e,Lr,l,m,x);f&&t.push(f)}}else{let d=Math.max(0,s.start),p=Math.min(u.count,s.start+s.count);for(let m=d,x=p-1;m<x;m+=c){let f=qs(this,e,Lr,l,m,m+1);f&&t.push(f)}if(this.isLineLoop){let m=qs(this,e,Lr,l,p-1,d);m&&t.push(m)}}}updateMorphTargets(){let e=this.geometry.morphAttributes,t=Object.keys(e);if(t.length>0){let i=e[t[0]];if(i!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let n=0,r=i.length;n<r;n++){let s=i[n].name||String(n);this.morphTargetInfluences.push(0),this.morphTargetDictionary[s]=n}}}}};function qs(a,e,t,i,n,r){let s=a.geometry.attributes.position;if(yo.fromBufferAttribute(s,n),_o.fromBufferAttribute(s,r),t.distanceSqToSegment(yo,_o,zl,Qu)>i)return;zl.applyMatrix4(a.matrixWorld);let o=e.ray.origin.distanceTo(zl);return o<e.near||o>e.far?void 0:{distance:o,point:Qu.clone().applyMatrix4(a.matrixWorld),index:n,face:null,faceIndex:null,barycoord:null,object:a}}var ed=new R,td=new R,Mo=class extends Xr{constructor(e,t){super(e,t),this.isLineSegments=!0,this.type="LineSegments"}computeLineDistances(){let e=this.geometry;if(e.index===null){let t=e.attributes.position,i=[];for(let n=0,r=t.count;n<r;n+=2)ed.fromBufferAttribute(t,n),td.fromBufferAttribute(t,n+1),i[n]=n===0?0:i[n-1],i[n+1]=i[n]+ed.distanceTo(td);e.setAttribute("lineDistance",new De(i,1))}else console.warn("THREE.LineSegments.computeLineDistances(): Computation only possible with non-indexed BufferGeometry.");return this}};var Vc=class extends qi{static get type(){return"PointsMaterial"}constructor(e){super(),this.isPointsMaterial=!0,this.color=new he(16777215),this.map=null,this.alphaMap=null,this.size=1,this.sizeAttenuation=!0,this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.alphaMap=e.alphaMap,this.size=e.size,this.sizeAttenuation=e.sizeAttenuation,this.fog=e.fog,this}},id=new $e,Hc=new Ka,Ws=new _i,js=new R,So=class extends jt{constructor(e=new at,t=new Vc){super(),this.isPoints=!0,this.type="Points",this.geometry=e,this.material=t,this.updateMorphTargets()}copy(e,t){return super.copy(e,t),this.material=Array.isArray(e.material)?e.material.slice():e.material,this.geometry=e.geometry,this}raycast(e,t){let i=this.geometry,n=this.matrixWorld,r=e.params.Points.threshold,s=i.drawRange;if(i.boundingSphere===null&&i.computeBoundingSphere(),Ws.copy(i.boundingSphere),Ws.applyMatrix4(n),Ws.radius+=r,e.ray.intersectsSphere(Ws)===!1)return;id.copy(n).invert(),Hc.copy(e.ray).applyMatrix4(id);let o=r/((this.scale.x+this.scale.y+this.scale.z)/3),l=o*o,c=i.index,h=i.attributes.position;if(c!==null)for(let u=Math.max(0,s.start),d=Math.min(c.count,s.start+s.count);u<d;u++){let p=c.getX(u);js.fromBufferAttribute(h,p),nd(js,p,l,n,e,t,this)}else for(let u=Math.max(0,s.start),d=Math.min(h.count,s.start+s.count);u<d;u++)js.fromBufferAttribute(h,u),nd(js,u,l,n,e,t,this)}updateMorphTargets(){let e=this.geometry.morphAttributes,t=Object.keys(e);if(t.length>0){let i=e[t[0]];if(i!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let n=0,r=i.length;n<r;n++){let s=i[n].name||String(n);this.morphTargetInfluences.push(0),this.morphTargetDictionary[s]=n}}}}};function nd(a,e,t,i,n,r,s){let o=Hc.distanceSqToPoint(a);if(o<t){let l=new R;Hc.closestPointToPoint(a,l),l.applyMatrix4(i);let c=n.ray.origin.distanceTo(l);if(c<n.near||c>n.far)return;r.push({distance:c,distanceToRay:Math.sqrt(o),point:l,index:e,face:null,faceIndex:null,barycoord:null,object:s})}}var Si=class extends pi{constructor(e,t,i,n,r,s,o,l,c){super(e,t,i,n,r,s,o,l,c),this.isCanvasTexture=!0,this.needsUpdate=!0}},Ai=class{constructor(){this.type="Curve",this.arcLengthDivisions=200}getPoint(){return console.warn("THREE.Curve: .getPoint() not implemented."),null}getPointAt(e,t){let i=this.getUtoTmapping(e);return this.getPoint(i,t)}getPoints(e=5){let t=[];for(let i=0;i<=e;i++)t.push(this.getPoint(i/e));return t}getSpacedPoints(e=5){let t=[];for(let i=0;i<=e;i++)t.push(this.getPointAt(i/e));return t}getLength(){let e=this.getLengths();return e[e.length-1]}getLengths(e=this.arcLengthDivisions){if(this.cacheArcLengths&&this.cacheArcLengths.length===e+1&&!this.needsUpdate)return this.cacheArcLengths;this.needsUpdate=!1;let t=[],i,n=this.getPoint(0),r=0;t.push(0);for(let s=1;s<=e;s++)i=this.getPoint(s/e),r+=i.distanceTo(n),t.push(r),n=i;return this.cacheArcLengths=t,t}updateArcLengths(){this.needsUpdate=!0,this.getLengths()}getUtoTmapping(e,t){let i=this.getLengths(),n=0,r=i.length,s;s=t||e*i[r-1];let o,l=0,c=r-1;for(;l<=c;)if(n=Math.floor(l+(c-l)/2),o=i[n]-s,o<0)l=n+1;else{if(!(o>0)){c=n;break}c=n-1}if(n=c,i[n]===s)return n/(r-1);let h=i[n];return(n+(s-h)/(i[n+1]-h))/(r-1)}getTangent(e,t){let n=e-1e-4,r=e+1e-4;n<0&&(n=0),r>1&&(r=1);let s=this.getPoint(n),o=this.getPoint(r),l=t||(s.isVector2?new fe:new R);return l.copy(o).sub(s).normalize(),l}getTangentAt(e,t){let i=this.getUtoTmapping(e);return this.getTangent(i,t)}computeFrenetFrames(e,t){let i=new R,n=[],r=[],s=[],o=new R,l=new $e;for(let p=0;p<=e;p++){let m=p/e;n[p]=this.getTangentAt(m,new R)}r[0]=new R,s[0]=new R;let c=Number.MAX_VALUE,h=Math.abs(n[0].x),u=Math.abs(n[0].y),d=Math.abs(n[0].z);h<=c&&(c=h,i.set(1,0,0)),u<=c&&(c=u,i.set(0,1,0)),d<=c&&i.set(0,0,1),o.crossVectors(n[0],i).normalize(),r[0].crossVectors(n[0],o),s[0].crossVectors(n[0],r[0]);for(let p=1;p<=e;p++){if(r[p]=r[p-1].clone(),s[p]=s[p-1].clone(),o.crossVectors(n[p-1],n[p]),o.length()>Number.EPSILON){o.normalize();let m=Math.acos(Yt(n[p-1].dot(n[p]),-1,1));r[p].applyMatrix4(l.makeRotationAxis(o,m))}s[p].crossVectors(n[p],r[p])}if(t===!0){let p=Math.acos(Yt(r[0].dot(r[e]),-1,1));p/=e,n[0].dot(o.crossVectors(r[0],r[e]))>0&&(p=-p);for(let m=1;m<=e;m++)r[m].applyMatrix4(l.makeRotationAxis(n[m],p*m)),s[m].crossVectors(n[m],r[m])}return{tangents:n,normals:r,binormals:s}}clone(){return new this.constructor().copy(this)}copy(e){return this.arcLengthDivisions=e.arcLengthDivisions,this}toJSON(){let e={metadata:{version:4.6,type:"Curve",generator:"Curve.toJSON"}};return e.arcLengthDivisions=this.arcLengthDivisions,e.type=this.type,e}fromJSON(e){return this.arcLengthDivisions=e.arcLengthDivisions,this}},Yr=class extends Ai{constructor(e=0,t=0,i=1,n=1,r=0,s=2*Math.PI,o=!1,l=0){super(),this.isEllipseCurve=!0,this.type="EllipseCurve",this.aX=e,this.aY=t,this.xRadius=i,this.yRadius=n,this.aStartAngle=r,this.aEndAngle=s,this.aClockwise=o,this.aRotation=l}getPoint(e,t=new fe){let i=t,n=2*Math.PI,r=this.aEndAngle-this.aStartAngle,s=Math.abs(r)<Number.EPSILON;for(;r<0;)r+=n;for(;r>n;)r-=n;r<Number.EPSILON&&(r=s?0:n),this.aClockwise!==!0||s||(r===n?r=-n:r-=n);let o=this.aStartAngle+e*r,l=this.aX+this.xRadius*Math.cos(o),c=this.aY+this.yRadius*Math.sin(o);if(this.aRotation!==0){let h=Math.cos(this.aRotation),u=Math.sin(this.aRotation),d=l-this.aX,p=c-this.aY;l=d*h-p*u+this.aX,c=d*u+p*h+this.aY}return i.set(l,c)}copy(e){return super.copy(e),this.aX=e.aX,this.aY=e.aY,this.xRadius=e.xRadius,this.yRadius=e.yRadius,this.aStartAngle=e.aStartAngle,this.aEndAngle=e.aEndAngle,this.aClockwise=e.aClockwise,this.aRotation=e.aRotation,this}toJSON(){let e=super.toJSON();return e.aX=this.aX,e.aY=this.aY,e.xRadius=this.xRadius,e.yRadius=this.yRadius,e.aStartAngle=this.aStartAngle,e.aEndAngle=this.aEndAngle,e.aClockwise=this.aClockwise,e.aRotation=this.aRotation,e}fromJSON(e){return super.fromJSON(e),this.aX=e.aX,this.aY=e.aY,this.xRadius=e.xRadius,this.yRadius=e.yRadius,this.aStartAngle=e.aStartAngle,this.aEndAngle=e.aEndAngle,this.aClockwise=e.aClockwise,this.aRotation=e.aRotation,this}},qc=class extends Yr{constructor(e,t,i,n,r,s){super(e,t,i,i,n,r,s),this.isArcCurve=!0,this.type="ArcCurve"}};function Th(){let a=0,e=0,t=0,i=0;function n(r,s,o,l){a=r,e=o,t=-3*r+3*s-2*o-l,i=2*r-2*s+o+l}return{initCatmullRom:function(r,s,o,l,c){n(s,o,c*(o-r),c*(l-s))},initNonuniformCatmullRom:function(r,s,o,l,c,h,u){let d=(s-r)/c-(o-r)/(c+h)+(o-s)/h,p=(o-s)/h-(l-s)/(h+u)+(l-o)/u;d*=h,p*=h,n(s,o,d,p)},calc:function(r){let s=r*r;return a+e*r+t*s+i*(s*r)}}}var Xs=new R,Fl=new Th,Ol=new Th,Bl=new Th,aa=class extends Ai{constructor(e=[],t=!1,i="centripetal",n=.5){super(),this.isCatmullRomCurve3=!0,this.type="CatmullRomCurve3",this.points=e,this.closed=t,this.curveType=i,this.tension=n}getPoint(e,t=new R){let i=t,n=this.points,r=n.length,s=(r-(this.closed?0:1))*e,o,l,c=Math.floor(s),h=s-c;this.closed?c+=c>0?0:(Math.floor(Math.abs(c)/r)+1)*r:h===0&&c===r-1&&(c=r-2,h=1),this.closed||c>0?o=n[(c-1)%r]:(Xs.subVectors(n[0],n[1]).add(n[0]),o=Xs);let u=n[c%r],d=n[(c+1)%r];if(this.closed||c+2<r?l=n[(c+2)%r]:(Xs.subVectors(n[r-1],n[r-2]).add(n[r-1]),l=Xs),this.curveType==="centripetal"||this.curveType==="chordal"){let p=this.curveType==="chordal"?.5:.25,m=Math.pow(o.distanceToSquared(u),p),x=Math.pow(u.distanceToSquared(d),p),f=Math.pow(d.distanceToSquared(l),p);x<1e-4&&(x=1),m<1e-4&&(m=x),f<1e-4&&(f=x),Fl.initNonuniformCatmullRom(o.x,u.x,d.x,l.x,m,x,f),Ol.initNonuniformCatmullRom(o.y,u.y,d.y,l.y,m,x,f),Bl.initNonuniformCatmullRom(o.z,u.z,d.z,l.z,m,x,f)}else this.curveType==="catmullrom"&&(Fl.initCatmullRom(o.x,u.x,d.x,l.x,this.tension),Ol.initCatmullRom(o.y,u.y,d.y,l.y,this.tension),Bl.initCatmullRom(o.z,u.z,d.z,l.z,this.tension));return i.set(Fl.calc(h),Ol.calc(h),Bl.calc(h)),i}copy(e){super.copy(e),this.points=[];for(let t=0,i=e.points.length;t<i;t++){let n=e.points[t];this.points.push(n.clone())}return this.closed=e.closed,this.curveType=e.curveType,this.tension=e.tension,this}toJSON(){let e=super.toJSON();e.points=[];for(let t=0,i=this.points.length;t<i;t++){let n=this.points[t];e.points.push(n.toArray())}return e.closed=this.closed,e.curveType=this.curveType,e.tension=this.tension,e}fromJSON(e){super.fromJSON(e),this.points=[];for(let t=0,i=e.points.length;t<i;t++){let n=e.points[t];this.points.push(new R().fromArray(n))}return this.closed=e.closed,this.curveType=e.curveType,this.tension=e.tension,this}};function ad(a,e,t,i,n){let r=.5*(i-e),s=.5*(n-t),o=a*a;return(2*t-2*i+r+s)*(a*o)+(-3*t+3*i-2*r-s)*o+r*a+t}function zr(a,e,t,i){return(function(n,r){let s=1-n;return s*s*r})(a,e)+(function(n,r){return 2*(1-n)*n*r})(a,t)+(function(n,r){return n*n*r})(a,i)}function Fr(a,e,t,i,n){return(function(r,s){let o=1-r;return o*o*o*s})(a,e)+(function(r,s){let o=1-r;return 3*o*o*r*s})(a,t)+(function(r,s){return 3*(1-r)*r*r*s})(a,i)+(function(r,s){return r*r*r*s})(a,n)}var To=class extends Ai{constructor(e=new fe,t=new fe,i=new fe,n=new fe){super(),this.isCubicBezierCurve=!0,this.type="CubicBezierCurve",this.v0=e,this.v1=t,this.v2=i,this.v3=n}getPoint(e,t=new fe){let i=t,n=this.v0,r=this.v1,s=this.v2,o=this.v3;return i.set(Fr(e,n.x,r.x,s.x,o.x),Fr(e,n.y,r.y,s.y,o.y)),i}copy(e){return super.copy(e),this.v0.copy(e.v0),this.v1.copy(e.v1),this.v2.copy(e.v2),this.v3.copy(e.v3),this}toJSON(){let e=super.toJSON();return e.v0=this.v0.toArray(),e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e.v3=this.v3.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v0.fromArray(e.v0),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this.v3.fromArray(e.v3),this}},Wc=class extends Ai{constructor(e=new R,t=new R,i=new R,n=new R){super(),this.isCubicBezierCurve3=!0,this.type="CubicBezierCurve3",this.v0=e,this.v1=t,this.v2=i,this.v3=n}getPoint(e,t=new R){let i=t,n=this.v0,r=this.v1,s=this.v2,o=this.v3;return i.set(Fr(e,n.x,r.x,s.x,o.x),Fr(e,n.y,r.y,s.y,o.y),Fr(e,n.z,r.z,s.z,o.z)),i}copy(e){return super.copy(e),this.v0.copy(e.v0),this.v1.copy(e.v1),this.v2.copy(e.v2),this.v3.copy(e.v3),this}toJSON(){let e=super.toJSON();return e.v0=this.v0.toArray(),e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e.v3=this.v3.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v0.fromArray(e.v0),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this.v3.fromArray(e.v3),this}},wo=class extends Ai{constructor(e=new fe,t=new fe){super(),this.isLineCurve=!0,this.type="LineCurve",this.v1=e,this.v2=t}getPoint(e,t=new fe){let i=t;return e===1?i.copy(this.v2):(i.copy(this.v2).sub(this.v1),i.multiplyScalar(e).add(this.v1)),i}getPointAt(e,t){return this.getPoint(e,t)}getTangent(e,t=new fe){return t.subVectors(this.v2,this.v1).normalize()}getTangentAt(e,t){return this.getTangent(e,t)}copy(e){return super.copy(e),this.v1.copy(e.v1),this.v2.copy(e.v2),this}toJSON(){let e=super.toJSON();return e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this}},jc=class extends Ai{constructor(e=new R,t=new R){super(),this.isLineCurve3=!0,this.type="LineCurve3",this.v1=e,this.v2=t}getPoint(e,t=new R){let i=t;return e===1?i.copy(this.v2):(i.copy(this.v2).sub(this.v1),i.multiplyScalar(e).add(this.v1)),i}getPointAt(e,t){return this.getPoint(e,t)}getTangent(e,t=new R){return t.subVectors(this.v2,this.v1).normalize()}getTangentAt(e,t){return this.getTangent(e,t)}copy(e){return super.copy(e),this.v1.copy(e.v1),this.v2.copy(e.v2),this}toJSON(){let e=super.toJSON();return e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this}},Eo=class extends Ai{constructor(e=new fe,t=new fe,i=new fe){super(),this.isQuadraticBezierCurve=!0,this.type="QuadraticBezierCurve",this.v0=e,this.v1=t,this.v2=i}getPoint(e,t=new fe){let i=t,n=this.v0,r=this.v1,s=this.v2;return i.set(zr(e,n.x,r.x,s.x),zr(e,n.y,r.y,s.y)),i}copy(e){return super.copy(e),this.v0.copy(e.v0),this.v1.copy(e.v1),this.v2.copy(e.v2),this}toJSON(){let e=super.toJSON();return e.v0=this.v0.toArray(),e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v0.fromArray(e.v0),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this}},Ao=class extends Ai{constructor(e=new R,t=new R,i=new R){super(),this.isQuadraticBezierCurve3=!0,this.type="QuadraticBezierCurve3",this.v0=e,this.v1=t,this.v2=i}getPoint(e,t=new R){let i=t,n=this.v0,r=this.v1,s=this.v2;return i.set(zr(e,n.x,r.x,s.x),zr(e,n.y,r.y,s.y),zr(e,n.z,r.z,s.z)),i}copy(e){return super.copy(e),this.v0.copy(e.v0),this.v1.copy(e.v1),this.v2.copy(e.v2),this}toJSON(){let e=super.toJSON();return e.v0=this.v0.toArray(),e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v0.fromArray(e.v0),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this}},ra=class extends Ai{constructor(e=[]){super(),this.isSplineCurve=!0,this.type="SplineCurve",this.points=e}getPoint(e,t=new fe){let i=t,n=this.points,r=(n.length-1)*e,s=Math.floor(r),o=r-s,l=n[s===0?s:s-1],c=n[s],h=n[s>n.length-2?n.length-1:s+1],u=n[s>n.length-3?n.length-1:s+2];return i.set(ad(o,l.x,c.x,h.x,u.x),ad(o,l.y,c.y,h.y,u.y)),i}copy(e){super.copy(e),this.points=[];for(let t=0,i=e.points.length;t<i;t++){let n=e.points[t];this.points.push(n.clone())}return this}toJSON(){let e=super.toJSON();e.points=[];for(let t=0,i=this.points.length;t<i;t++){let n=this.points[t];e.points.push(n.toArray())}return e}fromJSON(e){super.fromJSON(e),this.points=[];for(let t=0,i=e.points.length;t<i;t++){let n=e.points[t];this.points.push(new fe().fromArray(n))}return this}},Ro=Object.freeze({__proto__:null,ArcCurve:qc,CatmullRomCurve3:aa,CubicBezierCurve:To,CubicBezierCurve3:Wc,EllipseCurve:Yr,LineCurve:wo,LineCurve3:jc,QuadraticBezierCurve:Eo,QuadraticBezierCurve3:Ao,SplineCurve:ra}),Xc=class extends Ai{constructor(){super(),this.type="CurvePath",this.curves=[],this.autoClose=!1}add(e){this.curves.push(e)}closePath(){let e=this.curves[0].getPoint(0),t=this.curves[this.curves.length-1].getPoint(1);if(!e.equals(t)){let i=e.isVector2===!0?"LineCurve":"LineCurve3";this.curves.push(new Ro[i](t,e))}return this}getPoint(e,t){let i=e*this.getLength(),n=this.getCurveLengths(),r=0;for(;r<n.length;){if(n[r]>=i){let s=n[r]-i,o=this.curves[r],l=o.getLength(),c=l===0?0:1-s/l;return o.getPointAt(c,t)}r++}return null}getLength(){let e=this.getCurveLengths();return e[e.length-1]}updateArcLengths(){this.needsUpdate=!0,this.cacheLengths=null,this.getCurveLengths()}getCurveLengths(){if(this.cacheLengths&&this.cacheLengths.length===this.curves.length)return this.cacheLengths;let e=[],t=0;for(let i=0,n=this.curves.length;i<n;i++)t+=this.curves[i].getLength(),e.push(t);return this.cacheLengths=e,e}getSpacedPoints(e=40){let t=[];for(let i=0;i<=e;i++)t.push(this.getPoint(i/e));return this.autoClose&&t.push(t[0]),t}getPoints(e=12){let t=[],i;for(let n=0,r=this.curves;n<r.length;n++){let s=r[n],o=s.isEllipseCurve?2*e:s.isLineCurve||s.isLineCurve3?1:s.isSplineCurve?e*s.points.length:e,l=s.getPoints(o);for(let c=0;c<l.length;c++){let h=l[c];i&&i.equals(h)||(t.push(h),i=h)}}return this.autoClose&&t.length>1&&!t[t.length-1].equals(t[0])&&t.push(t[0]),t}copy(e){super.copy(e),this.curves=[];for(let t=0,i=e.curves.length;t<i;t++){let n=e.curves[t];this.curves.push(n.clone())}return this.autoClose=e.autoClose,this}toJSON(){let e=super.toJSON();e.autoClose=this.autoClose,e.curves=[];for(let t=0,i=this.curves.length;t<i;t++){let n=this.curves[t];e.curves.push(n.toJSON())}return e}fromJSON(e){super.fromJSON(e),this.autoClose=e.autoClose,this.curves=[];for(let t=0,i=e.curves.length;t<i;t++){let n=e.curves[t];this.curves.push(new Ro[n.type]().fromJSON(n))}return this}},sa=class extends Xc{constructor(e){super(),this.type="Path",this.currentPoint=new fe,e&&this.setFromPoints(e)}setFromPoints(e){this.moveTo(e[0].x,e[0].y);for(let t=1,i=e.length;t<i;t++)this.lineTo(e[t].x,e[t].y);return this}moveTo(e,t){return this.currentPoint.set(e,t),this}lineTo(e,t){let i=new wo(this.currentPoint.clone(),new fe(e,t));return this.curves.push(i),this.currentPoint.set(e,t),this}quadraticCurveTo(e,t,i,n){let r=new Eo(this.currentPoint.clone(),new fe(e,t),new fe(i,n));return this.curves.push(r),this.currentPoint.set(i,n),this}bezierCurveTo(e,t,i,n,r,s){let o=new To(this.currentPoint.clone(),new fe(e,t),new fe(i,n),new fe(r,s));return this.curves.push(o),this.currentPoint.set(r,s),this}splineThru(e){let t=[this.currentPoint.clone()].concat(e),i=new ra(t);return this.curves.push(i),this.currentPoint.copy(e[e.length-1]),this}arc(e,t,i,n,r,s){let o=this.currentPoint.x,l=this.currentPoint.y;return this.absarc(e+o,t+l,i,n,r,s),this}absarc(e,t,i,n,r,s){return this.absellipse(e,t,i,i,n,r,s),this}ellipse(e,t,i,n,r,s,o,l){let c=this.currentPoint.x,h=this.currentPoint.y;return this.absellipse(e+c,t+h,i,n,r,s,o,l),this}absellipse(e,t,i,n,r,s,o,l){let c=new Yr(e,t,i,n,r,s,o,l);if(this.curves.length>0){let u=c.getPoint(0);u.equals(this.currentPoint)||this.lineTo(u.x,u.y)}this.curves.push(c);let h=c.getPoint(1);return this.currentPoint.copy(h),this}copy(e){return super.copy(e),this.currentPoint.copy(e.currentPoint),this}toJSON(){let e=super.toJSON();return e.currentPoint=this.currentPoint.toArray(),e}fromJSON(e){return super.fromJSON(e),this.currentPoint.fromArray(e.currentPoint),this}},oa=class a extends at{constructor(e=[new fe(0,-.5),new fe(.5,0),new fe(0,.5)],t=12,i=0,n=2*Math.PI){super(),this.type="LatheGeometry",this.parameters={points:e,segments:t,phiStart:i,phiLength:n},t=Math.floor(t),n=Yt(n,0,2*Math.PI);let r=[],s=[],o=[],l=[],c=[],h=1/t,u=new R,d=new fe,p=new R,m=new R,x=new R,f=0,v=0;for(let g=0;g<=e.length-1;g++)switch(g){case 0:f=e[g+1].x-e[g].x,v=e[g+1].y-e[g].y,p.x=1*v,p.y=-f,p.z=0*v,x.copy(p),p.normalize(),l.push(p.x,p.y,p.z);break;case e.length-1:l.push(x.x,x.y,x.z);break;default:f=e[g+1].x-e[g].x,v=e[g+1].y-e[g].y,p.x=1*v,p.y=-f,p.z=0*v,m.copy(p),p.x+=x.x,p.y+=x.y,p.z+=x.z,p.normalize(),l.push(p.x,p.y,p.z),x.copy(m)}for(let g=0;g<=t;g++){let b=i+g*h*n,y=Math.sin(b),w=Math.cos(b);for(let A=0;A<=e.length-1;A++){u.x=e[A].x*y,u.y=e[A].y,u.z=e[A].x*w,s.push(u.x,u.y,u.z),d.x=g/t,d.y=A/(e.length-1),o.push(d.x,d.y);let D=l[3*A+0]*y,z=l[3*A+1],F=l[3*A+0]*w;c.push(D,z,F)}}for(let g=0;g<t;g++)for(let b=0;b<e.length-1;b++){let y=b+g*e.length,w=y,A=y+e.length,D=y+e.length+1,z=y+1;r.push(w,A,z),r.push(D,z,A)}this.setIndex(r),this.setAttribute("position",new De(s,3)),this.setAttribute("uv",new De(o,2)),this.setAttribute("normal",new De(c,3))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.points,e.segments,e.phiStart,e.phiLength)}},Yc=class a extends oa{constructor(e=1,t=1,i=4,n=8){let r=new sa;r.absarc(0,-t/2,e,1.5*Math.PI,0),r.absarc(0,t/2,e,0,.5*Math.PI),super(r.getPoints(i),n),this.type="CapsuleGeometry",this.parameters={radius:e,length:t,capSegments:i,radialSegments:n}}static fromJSON(e){return new a(e.radius,e.length,e.capSegments,e.radialSegments)}},Qi=class a extends at{constructor(e=1,t=32,i=0,n=2*Math.PI){super(),this.type="CircleGeometry",this.parameters={radius:e,segments:t,thetaStart:i,thetaLength:n},t=Math.max(3,t);let r=[],s=[],o=[],l=[],c=new R,h=new fe;s.push(0,0,0),o.push(0,0,1),l.push(.5,.5);for(let u=0,d=3;u<=t;u++,d+=3){let p=i+u/t*n;c.x=e*Math.cos(p),c.y=e*Math.sin(p),s.push(c.x,c.y,c.z),o.push(0,0,1),h.x=(s[d]/e+1)/2,h.y=(s[d+1]/e+1)/2,l.push(h.x,h.y)}for(let u=1;u<=t;u++)r.push(u,u+1,0);this.setIndex(r),this.setAttribute("position",new De(s,3)),this.setAttribute("normal",new De(o,3)),this.setAttribute("uv",new De(l,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.radius,e.segments,e.thetaStart,e.thetaLength)}},Dt=class a extends at{constructor(e=1,t=1,i=1,n=32,r=1,s=!1,o=0,l=2*Math.PI){super(),this.type="CylinderGeometry",this.parameters={radiusTop:e,radiusBottom:t,height:i,radialSegments:n,heightSegments:r,openEnded:s,thetaStart:o,thetaLength:l};let c=this;n=Math.floor(n),r=Math.floor(r);let h=[],u=[],d=[],p=[],m=0,x=[],f=i/2,v=0;function g(b){let y=m,w=new fe,A=new R,D=0,z=b===!0?e:t,F=b===!0?1:-1;for(let G=1;G<=n;G++)u.push(0,f*F,0),d.push(0,F,0),p.push(.5,.5),m++;let O=m;for(let G=0;G<=n;G++){let B=G/n*l+o,Z=Math.cos(B),j=Math.sin(B);A.x=z*j,A.y=f*F,A.z=z*Z,u.push(A.x,A.y,A.z),d.push(0,F,0),w.x=.5*Z+.5,w.y=.5*j*F+.5,p.push(w.x,w.y),m++}for(let G=0;G<n;G++){let B=y+G,Z=O+G;b===!0?h.push(Z,Z+1,B):h.push(Z+1,Z,B),D+=3}c.addGroup(v,D,b===!0?1:2),v+=D}(function(){let b=new R,y=new R,w=0,A=(t-e)/i;for(let D=0;D<=r;D++){let z=[],F=D/r,O=F*(t-e)+e;for(let G=0;G<=n;G++){let B=G/n,Z=B*l+o,j=Math.sin(Z),q=Math.cos(Z);y.x=O*j,y.y=-F*i+f,y.z=O*q,u.push(y.x,y.y,y.z),b.set(j,A,q).normalize(),d.push(b.x,b.y,b.z),p.push(B,1-F),z.push(m++)}x.push(z)}for(let D=0;D<n;D++)for(let z=0;z<r;z++){let F=x[z][D],O=x[z+1][D],G=x[z+1][D+1],B=x[z][D+1];(e>0||z!==0)&&(h.push(F,O,B),w+=3),(t>0||z!==r-1)&&(h.push(O,G,B),w+=3)}c.addGroup(v,w,0),v+=w})(),s===!1&&(e>0&&g(!0),t>0&&g(!1)),this.setIndex(h),this.setAttribute("position",new De(u,3)),this.setAttribute("normal",new De(d,3)),this.setAttribute("uv",new De(p,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.radiusTop,e.radiusBottom,e.height,e.radialSegments,e.heightSegments,e.openEnded,e.thetaStart,e.thetaLength)}},la=class a extends Dt{constructor(e=1,t=1,i=32,n=1,r=!1,s=0,o=2*Math.PI){super(0,e,t,i,n,r,s,o),this.type="ConeGeometry",this.parameters={radius:e,height:t,radialSegments:i,heightSegments:n,openEnded:r,thetaStart:s,thetaLength:o}}static fromJSON(e){return new a(e.radius,e.height,e.radialSegments,e.heightSegments,e.openEnded,e.thetaStart,e.thetaLength)}},ca=class a extends at{constructor(e=[],t=[],i=1,n=0){super(),this.type="PolyhedronGeometry",this.parameters={vertices:e,indices:t,radius:i,detail:n};let r=[],s=[];function o(d,p,m,x){let f=x+1,v=[];for(let g=0;g<=f;g++){v[g]=[];let b=d.clone().lerp(m,g/f),y=p.clone().lerp(m,g/f),w=f-g;for(let A=0;A<=w;A++)v[g][A]=A===0&&g===f?b:b.clone().lerp(y,A/w)}for(let g=0;g<f;g++)for(let b=0;b<2*(f-g)-1;b++){let y=Math.floor(b/2);b%2==0?(l(v[g][y+1]),l(v[g+1][y]),l(v[g][y])):(l(v[g][y+1]),l(v[g+1][y+1]),l(v[g+1][y]))}}function l(d){r.push(d.x,d.y,d.z)}function c(d,p){let m=3*d;p.x=e[m+0],p.y=e[m+1],p.z=e[m+2]}function h(d,p,m,x){x<0&&d.x===1&&(s[p]=d.x-1),m.x===0&&m.z===0&&(s[p]=x/2/Math.PI+.5)}function u(d){return Math.atan2(d.z,-d.x)}(function(d){let p=new R,m=new R,x=new R;for(let f=0;f<t.length;f+=3)c(t[f+0],p),c(t[f+1],m),c(t[f+2],x),o(p,m,x,d)})(n),(function(d){let p=new R;for(let m=0;m<r.length;m+=3)p.x=r[m+0],p.y=r[m+1],p.z=r[m+2],p.normalize().multiplyScalar(d),r[m+0]=p.x,r[m+1]=p.y,r[m+2]=p.z})(i),(function(){let d=new R;for(let m=0;m<r.length;m+=3){d.x=r[m+0],d.y=r[m+1],d.z=r[m+2];let x=u(d)/2/Math.PI+.5,f=(p=d,Math.atan2(-p.y,Math.sqrt(p.x*p.x+p.z*p.z))/Math.PI+.5);s.push(x,1-f)}var p;(function(){let m=new R,x=new R,f=new R,v=new R,g=new fe,b=new fe,y=new fe;for(let w=0,A=0;w<r.length;w+=9,A+=6){m.set(r[w+0],r[w+1],r[w+2]),x.set(r[w+3],r[w+4],r[w+5]),f.set(r[w+6],r[w+7],r[w+8]),g.set(s[A+0],s[A+1]),b.set(s[A+2],s[A+3]),y.set(s[A+4],s[A+5]),v.copy(m).add(x).add(f).divideScalar(3);let D=u(v);h(g,A+0,m,D),h(b,A+2,x,D),h(y,A+4,f,D)}})(),(function(){for(let m=0;m<s.length;m+=6){let x=s[m+0],f=s[m+2],v=s[m+4],g=Math.max(x,f,v),b=Math.min(x,f,v);g>.9&&b<.1&&(x<.2&&(s[m+0]+=1),f<.2&&(s[m+2]+=1),v<.2&&(s[m+4]+=1))}})()})(),this.setAttribute("position",new De(r,3)),this.setAttribute("normal",new De(r.slice(),3)),this.setAttribute("uv",new De(s,2)),n===0?this.computeVertexNormals():this.normalizeNormals()}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.vertices,e.indices,e.radius,e.details)}},Kc=class a extends ca{constructor(e=1,t=0){let i=(1+Math.sqrt(5))/2,n=1/i;super([-1,-1,-1,-1,-1,1,-1,1,-1,-1,1,1,1,-1,-1,1,-1,1,1,1,-1,1,1,1,0,-n,-i,0,-n,i,0,n,-i,0,n,i,-n,-i,0,-n,i,0,n,-i,0,n,i,0,-i,0,-n,i,0,-n,-i,0,n,i,0,n],[3,11,7,3,7,15,3,15,13,7,19,17,7,17,6,7,6,15,17,4,8,17,8,10,17,10,6,8,0,16,8,16,2,8,2,10,0,12,1,0,1,18,0,18,16,6,10,2,6,2,13,6,13,15,2,16,18,2,18,3,2,3,13,18,1,9,18,9,11,18,11,3,4,14,12,4,12,0,4,0,8,11,9,5,11,5,19,11,19,7,19,5,14,19,14,4,19,4,17,1,12,14,1,14,5,1,5,9],e,t),this.type="DodecahedronGeometry",this.parameters={radius:e,detail:t}}static fromJSON(e){return new a(e.radius,e.detail)}},Ys=new R,Ks=new R,Gl=new R,Js=new bn,Jc=class extends at{constructor(e=null,t=1){if(super(),this.type="EdgesGeometry",this.parameters={geometry:e,thresholdAngle:t},e!==null){let n=Math.pow(10,4),r=Math.cos(Ba*t),s=e.getIndex(),o=e.getAttribute("position"),l=s?s.count:o.count,c=[0,0,0],h=["a","b","c"],u=new Array(3),d={},p=[];for(let m=0;m<l;m+=3){s?(c[0]=s.getX(m),c[1]=s.getX(m+1),c[2]=s.getX(m+2)):(c[0]=m,c[1]=m+1,c[2]=m+2);let{a:x,b:f,c:v}=Js;if(x.fromBufferAttribute(o,c[0]),f.fromBufferAttribute(o,c[1]),v.fromBufferAttribute(o,c[2]),Js.getNormal(Gl),u[0]=`${Math.round(x.x*n)},${Math.round(x.y*n)},${Math.round(x.z*n)}`,u[1]=`${Math.round(f.x*n)},${Math.round(f.y*n)},${Math.round(f.z*n)}`,u[2]=`${Math.round(v.x*n)},${Math.round(v.y*n)},${Math.round(v.z*n)}`,u[0]!==u[1]&&u[1]!==u[2]&&u[2]!==u[0])for(let g=0;g<3;g++){let b=(g+1)%3,y=u[g],w=u[b],A=Js[h[g]],D=Js[h[b]],z=`${y}_${w}`,F=`${w}_${y}`;F in d&&d[F]?(Gl.dot(d[F].normal)<=r&&(p.push(A.x,A.y,A.z),p.push(D.x,D.y,D.z)),d[F]=null):z in d||(d[z]={index0:c[g],index1:c[b],normal:Gl.clone()})}}for(let m in d)if(d[m]){let{index0:x,index1:f}=d[m];Ys.fromBufferAttribute(o,x),Ks.fromBufferAttribute(o,f),p.push(Ys.x,Ys.y,Ys.z),p.push(Ks.x,Ks.y,Ks.z)}this.setAttribute("position",new De(p,3))}}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}},Mn=class extends sa{constructor(e){super(e),this.uuid=Zi(),this.type="Shape",this.holes=[]}getPointsHoles(e){let t=[];for(let i=0,n=this.holes.length;i<n;i++)t[i]=this.holes[i].getPoints(e);return t}extractPoints(e){return{shape:this.getPoints(e),holes:this.getPointsHoles(e)}}copy(e){super.copy(e),this.holes=[];for(let t=0,i=e.holes.length;t<i;t++){let n=e.holes[t];this.holes.push(n.clone())}return this}toJSON(){let e=super.toJSON();e.uuid=this.uuid,e.holes=[];for(let t=0,i=this.holes.length;t<i;t++){let n=this.holes[t];e.holes.push(n.toJSON())}return e}fromJSON(e){super.fromJSON(e),this.uuid=e.uuid,this.holes=[];for(let t=0,i=e.holes.length;t<i;t++){let n=e.holes[t];this.holes.push(new sa().fromJSON(n))}return this}},ng=function(a,e,t=2){let i=e&&e.length,n=i?e[0]*t:a.length,r=rd(a,0,n,t,!0),s=[];if(!r||r.next===r.prev)return s;let o,l,c,h,u,d,p;if(i&&(r=(function(m,x,f,v){let g=[],b,y,w,A,D;for(b=0,y=x.length;b<y;b++)w=x[b]*v,A=b<y-1?x[b+1]*v:m.length,D=rd(m,w,A,v,!1),D===D.next&&(D.steiner=!0),g.push(ug(D));for(g.sort(lg),b=0;b<g.length;b++)f=cg(g[b],f);return f})(a,e,r,t)),a.length>80*t){o=c=a[0],l=h=a[1];for(let m=t;m<n;m+=t)u=a[m],d=a[m+1],u<o&&(o=u),d<l&&(l=d),u>c&&(c=u),d>h&&(h=d);p=Math.max(c-o,h-l),p=p!==0?32767/p:0}return Kr(r,s,t,o,l,p,0),s};function rd(a,e,t,i,n){let r,s;if(n===(function(o,l,c,h){let u=0;for(let d=l,p=c-h;d<c;d+=h)u+=(o[p]-o[d])*(o[d+1]+o[p+1]),p=d;return u})(a,e,t,i)>0)for(r=e;r<t;r+=i)s=sd(r,a[r],a[r+1],s);else for(r=t-i;r>=e;r-=i)s=sd(r,a[r],a[r+1],s);return s&&Bo(s,s.next)&&($r(s),s=s.next),s}function ha(a,e){if(!a)return a;e||(e=a);let t,i=a;do if(t=!1,i.steiner||!Bo(i,i.next)&&Ot(i.prev,i,i.next)!==0)i=i.next;else{if($r(i),i=e=i.prev,i===i.next)break;t=!0}while(t||i!==e);return e}function Kr(a,e,t,i,n,r,s){if(!a)return;!s&&r&&(function(h,u,d,p){let m=h;do m.z===0&&(m.z=$c(m.x,m.y,u,d,p)),m.prevZ=m.prev,m.nextZ=m.next,m=m.next;while(m!==h);m.prevZ.nextZ=null,m.prevZ=null,(function(x){let f,v,g,b,y,w,A,D,z=1;do{for(v=x,x=null,y=null,w=0;v;){for(w++,g=v,A=0,f=0;f<z&&(A++,g=g.nextZ,g);f++);for(D=z;A>0||D>0&&g;)A!==0&&(D===0||!g||v.z<=g.z)?(b=v,v=v.nextZ,A--):(b=g,g=g.nextZ,D--),y?y.nextZ=b:x=b,b.prevZ=y,y=b;v=g}y.nextZ=null,z*=2}while(w>1)})(m)})(a,i,n,r);let o,l,c=a;for(;a.prev!==a.next;)if(o=a.prev,l=a.next,r?rg(a,i,n,r):ag(a))e.push(o.i/t|0),e.push(a.i/t|0),e.push(l.i/t|0),$r(a),a=l.next,c=l.next;else if((a=l)===c){s?s===1?Kr(a=sg(ha(a),e,t),e,t,i,n,r,2):s===2&&og(a,e,t,i,n,r):Kr(ha(a),e,t,i,n,r,1);break}}function ag(a){let e=a.prev,t=a,i=a.next;if(Ot(e,t,i)>=0)return!1;let n=e.x,r=t.x,s=i.x,o=e.y,l=t.y,c=i.y,h=n<r?n<s?n:s:r<s?r:s,u=o<l?o<c?o:c:l<c?l:c,d=n>r?n>s?n:s:r>s?r:s,p=o>l?o>c?o:c:l>c?l:c,m=i.next;for(;m!==e;){if(m.x>=h&&m.x<=d&&m.y>=u&&m.y<=p&&Oa(n,o,r,l,s,c,m.x,m.y)&&Ot(m.prev,m,m.next)>=0)return!1;m=m.next}return!0}function rg(a,e,t,i){let n=a.prev,r=a,s=a.next;if(Ot(n,r,s)>=0)return!1;let o=n.x,l=r.x,c=s.x,h=n.y,u=r.y,d=s.y,p=o<l?o<c?o:c:l<c?l:c,m=h<u?h<d?h:d:u<d?u:d,x=o>l?o>c?o:c:l>c?l:c,f=h>u?h>d?h:d:u>d?u:d,v=$c(p,m,e,t,i),g=$c(x,f,e,t,i),b=a.prevZ,y=a.nextZ;for(;b&&b.z>=v&&y&&y.z<=g;){if(b.x>=p&&b.x<=x&&b.y>=m&&b.y<=f&&b!==n&&b!==s&&Oa(o,h,l,u,c,d,b.x,b.y)&&Ot(b.prev,b,b.next)>=0||(b=b.prevZ,y.x>=p&&y.x<=x&&y.y>=m&&y.y<=f&&y!==n&&y!==s&&Oa(o,h,l,u,c,d,y.x,y.y)&&Ot(y.prev,y,y.next)>=0))return!1;y=y.nextZ}for(;b&&b.z>=v;){if(b.x>=p&&b.x<=x&&b.y>=m&&b.y<=f&&b!==n&&b!==s&&Oa(o,h,l,u,c,d,b.x,b.y)&&Ot(b.prev,b,b.next)>=0)return!1;b=b.prevZ}for(;y&&y.z<=g;){if(y.x>=p&&y.x<=x&&y.y>=m&&y.y<=f&&y!==n&&y!==s&&Oa(o,h,l,u,c,d,y.x,y.y)&&Ot(y.prev,y,y.next)>=0)return!1;y=y.nextZ}return!0}function sg(a,e,t){let i=a;do{let n=i.prev,r=i.next.next;!Bo(n,r)&&Nd(n,i,i.next,r)&&Jr(n,r)&&Jr(r,n)&&(e.push(n.i/t|0),e.push(i.i/t|0),e.push(r.i/t|0),$r(i),$r(i.next),i=a=r),i=i.next}while(i!==a);return ha(i)}function og(a,e,t,i,n,r){let s=a;do{let o=s.next.next;for(;o!==s.prev;){if(s.i!==o.i&&dg(s,o)){let l=zd(s,o);return s=ha(s,s.next),l=ha(l,l.next),Kr(s,e,t,i,n,r,0),void Kr(l,e,t,i,n,r,0)}o=o.next}s=s.next}while(s!==a)}function lg(a,e){return a.x-e.x}function cg(a,e){let t=(function(n,r){let s,o=r,l=-1/0,c=n.x,h=n.y;do{if(h<=o.y&&h>=o.next.y&&o.next.y!==o.y){let f=o.x+(h-o.y)*(o.next.x-o.x)/(o.next.y-o.y);if(f<=c&&f>l&&(l=f,s=o.x<o.next.x?o:o.next,f===c))return s}o=o.next}while(o!==r);if(!s)return null;let u=s,d=s.x,p=s.y,m,x=1/0;o=s;do c>=o.x&&o.x>=d&&c!==o.x&&Oa(h<p?c:l,h,d,p,h<p?l:c,h,o.x,o.y)&&(m=Math.abs(h-o.y)/(c-o.x),Jr(o,n)&&(m<x||m===x&&(o.x>s.x||o.x===s.x&&hg(s,o)))&&(s=o,x=m)),o=o.next;while(o!==u);return s})(a,e);if(!t)return e;let i=zd(t,a);return ha(i,i.next),ha(t,t.next)}function hg(a,e){return Ot(a.prev,a,e.prev)<0&&Ot(e.next,a,a.next)<0}function $c(a,e,t,i,n){return(a=1431655765&((a=858993459&((a=252645135&((a=16711935&((a=(a-t)*n|0)|a<<8))|a<<4))|a<<2))|a<<1))|(e=1431655765&((e=858993459&((e=252645135&((e=16711935&((e=(e-i)*n|0)|e<<8))|e<<4))|e<<2))|e<<1))<<1}function ug(a){let e=a,t=a;do(e.x<t.x||e.x===t.x&&e.y<t.y)&&(t=e),e=e.next;while(e!==a);return t}function Oa(a,e,t,i,n,r,s,o){return(n-s)*(e-o)>=(a-s)*(r-o)&&(a-s)*(i-o)>=(t-s)*(e-o)&&(t-s)*(r-o)>=(n-s)*(i-o)}function dg(a,e){return a.next.i!==e.i&&a.prev.i!==e.i&&!(function(t,i){let n=t;do{if(n.i!==t.i&&n.next.i!==t.i&&n.i!==i.i&&n.next.i!==i.i&&Nd(n,n.next,t,i))return!0;n=n.next}while(n!==t);return!1})(a,e)&&(Jr(a,e)&&Jr(e,a)&&(function(t,i){let n=t,r=!1,s=(t.x+i.x)/2,o=(t.y+i.y)/2;do n.y>o!=n.next.y>o&&n.next.y!==n.y&&s<(n.next.x-n.x)*(o-n.y)/(n.next.y-n.y)+n.x&&(r=!r),n=n.next;while(n!==t);return r})(a,e)&&(Ot(a.prev,a,e.prev)||Ot(a,e.prev,e))||Bo(a,e)&&Ot(a.prev,a,a.next)>0&&Ot(e.prev,e,e.next)>0)}function Ot(a,e,t){return(e.y-a.y)*(t.x-e.x)-(e.x-a.x)*(t.y-e.y)}function Bo(a,e){return a.x===e.x&&a.y===e.y}function Nd(a,e,t,i){let n=Zs(Ot(a,e,t)),r=Zs(Ot(a,e,i)),s=Zs(Ot(t,i,a)),o=Zs(Ot(t,i,e));return n!==r&&s!==o||!(n!==0||!$s(a,t,e))||!(r!==0||!$s(a,i,e))||!(s!==0||!$s(t,a,i))||!(o!==0||!$s(t,e,i))}function $s(a,e,t){return e.x<=Math.max(a.x,t.x)&&e.x>=Math.min(a.x,t.x)&&e.y<=Math.max(a.y,t.y)&&e.y>=Math.min(a.y,t.y)}function Zs(a){return a>0?1:a<0?-1:0}function Jr(a,e){return Ot(a.prev,a,a.next)<0?Ot(a,e,a.next)>=0&&Ot(a,a.prev,e)>=0:Ot(a,e,a.prev)<0||Ot(a,a.next,e)<0}function zd(a,e){let t=new Zc(a.i,a.x,a.y),i=new Zc(e.i,e.x,e.y),n=a.next,r=e.prev;return a.next=e,e.prev=a,t.next=n,n.prev=t,i.next=t,t.prev=i,r.next=i,i.prev=r,i}function sd(a,e,t,i){let n=new Zc(a,e,t);return i?(n.next=i.next,n.prev=i,i.next.prev=n,i.next=n):(n.prev=n,n.next=n),n}function $r(a){a.next.prev=a.prev,a.prev.next=a.next,a.prevZ&&(a.prevZ.nextZ=a.nextZ),a.nextZ&&(a.nextZ.prevZ=a.prevZ)}function Zc(a,e,t){this.i=a,this.x=e,this.y=t,this.prev=null,this.next=null,this.z=0,this.prevZ=null,this.nextZ=null,this.steiner=!1}var Un=class a{static area(e){let t=e.length,i=0;for(let n=t-1,r=0;r<t;n=r++)i+=e[n].x*e[r].y-e[r].x*e[n].y;return .5*i}static isClockWise(e){return a.area(e)<0}static triangulateShape(e,t){let i=[],n=[],r=[];od(e),ld(i,e);let s=e.length;t.forEach(od);for(let l=0;l<t.length;l++)n.push(s),s+=t[l].length,ld(i,t[l]);let o=ng(i,n);for(let l=0;l<o.length;l+=3)r.push(o.slice(l,l+3));return r}};function od(a){let e=a.length;e>2&&a[e-1].equals(a[0])&&a.pop()}function ld(a,e){for(let t=0;t<e.length;t++)a.push(e[t].x),a.push(e[t].y)}var On=class a extends at{constructor(e=new Mn([new fe(.5,.5),new fe(-.5,.5),new fe(-.5,-.5),new fe(.5,-.5)]),t={}){super(),this.type="ExtrudeGeometry",this.parameters={shapes:e,options:t},e=Array.isArray(e)?e:[e];let i=this,n=[],r=[];for(let o=0,l=e.length;o<l;o++)s(e[o]);function s(o){let l=[],c=t.curveSegments!==void 0?t.curveSegments:12,h=t.steps!==void 0?t.steps:1,u=t.depth!==void 0?t.depth:1,d=t.bevelEnabled===void 0||t.bevelEnabled,p=t.bevelThickness!==void 0?t.bevelThickness:.2,m=t.bevelSize!==void 0?t.bevelSize:p-.1,x=t.bevelOffset!==void 0?t.bevelOffset:0,f=t.bevelSegments!==void 0?t.bevelSegments:3,v=t.extrudePath,g=t.UVGenerator!==void 0?t.UVGenerator:pg,b,y,w,A,D,z=!1;v&&(b=v.getSpacedPoints(h),z=!0,d=!1,y=v.computeFrenetFrames(h,!1),w=new R,A=new R,D=new R),d||(f=0,p=0,m=0,x=0);let F=o.extractPoints(c),O=F.shape,G=F.holes;if(!Un.isClockWise(O)){O=O.reverse();for(let I=0,M=G.length;I<M;I++){let T=G[I];Un.isClockWise(T)&&(G[I]=T.reverse())}}let B=Un.triangulateShape(O,G),Z=O;for(let I=0,M=G.length;I<M;I++){let T=G[I];O=O.concat(T)}function j(I,M,T){return M||console.error("THREE.ExtrudeGeometry: vec does not exist"),I.clone().addScaledVector(M,T)}let q=O.length,W=B.length;function re(I,M,T){let _,k,C,Y=I.x-M.x,L=I.y-M.y,Q=T.x-I.x,$=T.y-I.y,le=Y*Y+L*L,_e=Y*$-L*Q;if(Math.abs(_e)>Number.EPSILON){let ve=Math.sqrt(le),Ce=Math.sqrt(Q*Q+$*$),Oe=M.x-L/ve,He=M.y+Y/ve,We=((T.x-$/Ce-Oe)*$-(T.y+Q/Ce-He)*Q)/(Y*$-L*Q);_=Oe+Y*We-I.x,k=He+L*We-I.y;let Le=_*_+k*k;if(Le<=2)return new fe(_,k);C=Math.sqrt(Le/2)}else{let ve=!1;Y>Number.EPSILON?Q>Number.EPSILON&&(ve=!0):Y<-Number.EPSILON?Q<-Number.EPSILON&&(ve=!0):Math.sign(L)===Math.sign($)&&(ve=!0),ve?(_=-L,k=Y,C=Math.sqrt(le)):(_=Y,k=L,C=Math.sqrt(le/2))}return new fe(_/C,k/C)}let ne=[];for(let I=0,M=Z.length,T=M-1,_=I+1;I<M;I++,T++,_++)T===M&&(T=0),_===M&&(_=0),ne[I]=re(Z[I],Z[T],Z[_]);let ge=[],Ee,ae=ne.concat();for(let I=0,M=G.length;I<M;I++){let T=G[I];Ee=[];for(let _=0,k=T.length,C=k-1,Y=_+1;_<k;_++,C++,Y++)C===k&&(C=0),Y===k&&(Y=0),Ee[_]=re(T[_],T[C],T[Y]);ge.push(Ee),ae=ae.concat(Ee)}for(let I=0;I<f;I++){let M=I/f,T=p*Math.cos(M*Math.PI/2),_=m*Math.sin(M*Math.PI/2)+x;for(let k=0,C=Z.length;k<C;k++){let Y=j(Z[k],ne[k],_);ie(Y.x,Y.y,-T)}for(let k=0,C=G.length;k<C;k++){let Y=G[k];Ee=ge[k];for(let L=0,Q=Y.length;L<Q;L++){let $=j(Y[L],Ee[L],_);ie($.x,$.y,-T)}}}let X=m+x;for(let I=0;I<q;I++){let M=d?j(O[I],ae[I],X):O[I];z?(A.copy(y.normals[0]).multiplyScalar(M.x),w.copy(y.binormals[0]).multiplyScalar(M.y),D.copy(b[0]).add(A).add(w),ie(D.x,D.y,D.z)):ie(M.x,M.y,0)}for(let I=1;I<=h;I++)for(let M=0;M<q;M++){let T=d?j(O[M],ae[M],X):O[M];z?(A.copy(y.normals[I]).multiplyScalar(T.x),w.copy(y.binormals[I]).multiplyScalar(T.y),D.copy(b[I]).add(A).add(w),ie(D.x,D.y,D.z)):ie(T.x,T.y,u/h*I)}for(let I=f-1;I>=0;I--){let M=I/f,T=p*Math.cos(M*Math.PI/2),_=m*Math.sin(M*Math.PI/2)+x;for(let k=0,C=Z.length;k<C;k++){let Y=j(Z[k],ne[k],_);ie(Y.x,Y.y,u+T)}for(let k=0,C=G.length;k<C;k++){let Y=G[k];Ee=ge[k];for(let L=0,Q=Y.length;L<Q;L++){let $=j(Y[L],Ee[L],_);z?ie($.x,$.y+b[h-1].y,b[h-1].x+T):ie($.x,$.y,u+T)}}}function xe(I,M){let T=I.length;for(;--T>=0;){let _=T,k=T-1;k<0&&(k=I.length-1);for(let C=0,Y=h+2*f;C<Y;C++){let L=q*C,Q=q*(C+1);E(M+_+L,M+k+L,M+k+Q,M+_+Q)}}}function ie(I,M,T){l.push(I),l.push(M),l.push(T)}function ue(I,M,T){S(I),S(M),S(T);let _=n.length/3,k=g.generateTopUV(i,n,_-3,_-2,_-1);U(k[0]),U(k[1]),U(k[2])}function E(I,M,T,_){S(I),S(M),S(_),S(M),S(T),S(_);let k=n.length/3,C=g.generateSideWallUV(i,n,k-6,k-3,k-2,k-1);U(C[0]),U(C[1]),U(C[3]),U(C[1]),U(C[2]),U(C[3])}function S(I){n.push(l[3*I+0]),n.push(l[3*I+1]),n.push(l[3*I+2])}function U(I){r.push(I.x),r.push(I.y)}(function(){let I=n.length/3;if(d){let M=0,T=q*M;for(let _=0;_<W;_++){let k=B[_];ue(k[2]+T,k[1]+T,k[0]+T)}M=h+2*f,T=q*M;for(let _=0;_<W;_++){let k=B[_];ue(k[0]+T,k[1]+T,k[2]+T)}}else{for(let M=0;M<W;M++){let T=B[M];ue(T[2],T[1],T[0])}for(let M=0;M<W;M++){let T=B[M];ue(T[0]+q*h,T[1]+q*h,T[2]+q*h)}}i.addGroup(I,n.length/3-I,0)})(),(function(){let I=n.length/3,M=0;xe(Z,M),M+=Z.length;for(let T=0,_=G.length;T<_;T++){let k=G[T];xe(k,M),M+=k.length}i.addGroup(I,n.length/3-I,1)})()}this.setAttribute("position",new De(n,3)),this.setAttribute("uv",new De(r,2)),this.computeVertexNormals()}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}toJSON(){let e=super.toJSON();return(function(t,i,n){if(n.shapes=[],Array.isArray(t))for(let r=0,s=t.length;r<s;r++){let o=t[r];n.shapes.push(o.uuid)}else n.shapes.push(t.uuid);return n.options=Object.assign({},i),i.extrudePath!==void 0&&(n.options.extrudePath=i.extrudePath.toJSON()),n})(this.parameters.shapes,this.parameters.options,e)}static fromJSON(e,t){let i=[];for(let r=0,s=e.shapes.length;r<s;r++){let o=t[e.shapes[r]];i.push(o)}let n=e.options.extrudePath;return n!==void 0&&(e.options.extrudePath=new Ro[n.type]().fromJSON(n)),new a(i,e.options)}},pg={generateTopUV:function(a,e,t,i,n){let r=e[3*t],s=e[3*t+1],o=e[3*i],l=e[3*i+1],c=e[3*n],h=e[3*n+1];return[new fe(r,s),new fe(o,l),new fe(c,h)]},generateSideWallUV:function(a,e,t,i,n,r){let s=e[3*t],o=e[3*t+1],l=e[3*t+2],c=e[3*i],h=e[3*i+1],u=e[3*i+2],d=e[3*n],p=e[3*n+1],m=e[3*n+2],x=e[3*r],f=e[3*r+1],v=e[3*r+2];return Math.abs(o-h)<Math.abs(s-c)?[new fe(s,1-l),new fe(c,1-u),new fe(d,1-m),new fe(x,1-v)]:[new fe(o,1-l),new fe(h,1-u),new fe(p,1-m),new fe(f,1-v)]}},Zr=class a extends ca{constructor(e=1,t=0){let i=(1+Math.sqrt(5))/2;super([-1,i,0,1,i,0,-1,-i,0,1,-i,0,0,-1,i,0,1,i,0,-1,-i,0,1,-i,i,0,-1,i,0,1,-i,0,-1,-i,0,1],[0,11,5,0,5,1,0,1,7,0,7,10,0,10,11,1,5,9,5,11,4,11,10,2,10,7,6,7,1,8,3,9,4,3,4,2,3,2,6,3,6,8,3,8,9,4,9,5,2,4,11,6,2,10,8,6,7,9,8,1],e,t),this.type="IcosahedronGeometry",this.parameters={radius:e,detail:t}}static fromJSON(e){return new a(e.radius,e.detail)}},Qc=class a extends ca{constructor(e=1,t=0){super([1,0,0,-1,0,0,0,1,0,0,-1,0,0,0,1,0,0,-1],[0,2,4,0,4,3,0,3,5,0,5,2,1,2,5,1,5,3,1,3,4,1,4,2],e,t),this.type="OctahedronGeometry",this.parameters={radius:e,detail:t}}static fromJSON(e){return new a(e.radius,e.detail)}},ua=class a extends at{constructor(e=.5,t=1,i=32,n=1,r=0,s=2*Math.PI){super(),this.type="RingGeometry",this.parameters={innerRadius:e,outerRadius:t,thetaSegments:i,phiSegments:n,thetaStart:r,thetaLength:s},i=Math.max(3,i);let o=[],l=[],c=[],h=[],u=e,d=(t-e)/(n=Math.max(1,n)),p=new R,m=new fe;for(let x=0;x<=n;x++){for(let f=0;f<=i;f++){let v=r+f/i*s;p.x=u*Math.cos(v),p.y=u*Math.sin(v),l.push(p.x,p.y,p.z),c.push(0,0,1),m.x=(p.x/t+1)/2,m.y=(p.y/t+1)/2,h.push(m.x,m.y)}u+=d}for(let x=0;x<n;x++){let f=x*(i+1);for(let v=0;v<i;v++){let g=v+f,b=g,y=g+i+1,w=g+i+2,A=g+1;o.push(b,y,A),o.push(y,w,A)}}this.setIndex(o),this.setAttribute("position",new De(l,3)),this.setAttribute("normal",new De(c,3)),this.setAttribute("uv",new De(h,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.innerRadius,e.outerRadius,e.thetaSegments,e.phiSegments,e.thetaStart,e.thetaLength)}},eh=class a extends at{constructor(e=new Mn([new fe(0,.5),new fe(-.5,-.5),new fe(.5,-.5)]),t=12){super(),this.type="ShapeGeometry",this.parameters={shapes:e,curveSegments:t};let i=[],n=[],r=[],s=[],o=0,l=0;if(Array.isArray(e)===!1)c(e);else for(let h=0;h<e.length;h++)c(e[h]),this.addGroup(o,l,h),o+=l,l=0;function c(h){let u=n.length/3,d=h.extractPoints(t),p=d.shape,m=d.holes;Un.isClockWise(p)===!1&&(p=p.reverse());for(let f=0,v=m.length;f<v;f++){let g=m[f];Un.isClockWise(g)===!0&&(m[f]=g.reverse())}let x=Un.triangulateShape(p,m);for(let f=0,v=m.length;f<v;f++){let g=m[f];p=p.concat(g)}for(let f=0,v=p.length;f<v;f++){let g=p[f];n.push(g.x,g.y,0),r.push(0,0,1),s.push(g.x,g.y)}for(let f=0,v=x.length;f<v;f++){let g=x[f],b=g[0]+u,y=g[1]+u,w=g[2]+u;i.push(b,y,w),l+=3}}this.setIndex(i),this.setAttribute("position",new De(n,3)),this.setAttribute("normal",new De(r,3)),this.setAttribute("uv",new De(s,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}toJSON(){let e=super.toJSON();return(function(t,i){if(i.shapes=[],Array.isArray(t))for(let n=0,r=t.length;n<r;n++){let s=t[n];i.shapes.push(s.uuid)}else i.shapes.push(t.uuid);return i})(this.parameters.shapes,e)}static fromJSON(e,t){let i=[];for(let n=0,r=e.shapes.length;n<r;n++){let s=t[e.shapes[n]];i.push(s)}return new a(i,e.curveSegments)}},Ti=class a extends at{constructor(e=1,t=32,i=16,n=0,r=2*Math.PI,s=0,o=Math.PI){super(),this.type="SphereGeometry",this.parameters={radius:e,widthSegments:t,heightSegments:i,phiStart:n,phiLength:r,thetaStart:s,thetaLength:o},t=Math.max(3,Math.floor(t)),i=Math.max(2,Math.floor(i));let l=Math.min(s+o,Math.PI),c=0,h=[],u=new R,d=new R,p=[],m=[],x=[],f=[];for(let v=0;v<=i;v++){let g=[],b=v/i,y=0;v===0&&s===0?y=.5/t:v===i&&l===Math.PI&&(y=-.5/t);for(let w=0;w<=t;w++){let A=w/t;u.x=-e*Math.cos(n+A*r)*Math.sin(s+b*o),u.y=e*Math.cos(s+b*o),u.z=e*Math.sin(n+A*r)*Math.sin(s+b*o),m.push(u.x,u.y,u.z),d.copy(u).normalize(),x.push(d.x,d.y,d.z),f.push(A+y,1-b),g.push(c++)}h.push(g)}for(let v=0;v<i;v++)for(let g=0;g<t;g++){let b=h[v][g+1],y=h[v][g],w=h[v+1][g],A=h[v+1][g+1];(v!==0||s>0)&&p.push(b,y,A),(v!==i-1||l<Math.PI)&&p.push(y,w,A)}this.setIndex(p),this.setAttribute("position",new De(m,3)),this.setAttribute("normal",new De(x,3)),this.setAttribute("uv",new De(f,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.radius,e.widthSegments,e.heightSegments,e.phiStart,e.phiLength,e.thetaStart,e.thetaLength)}},th=class a extends ca{constructor(e=1,t=0){super([1,1,1,-1,-1,1,-1,1,-1,1,-1,-1],[2,1,0,0,3,2,1,3,0,2,3,1],e,t),this.type="TetrahedronGeometry",this.parameters={radius:e,detail:t}}static fromJSON(e){return new a(e.radius,e.detail)}},da=class a extends at{constructor(e=1,t=.4,i=12,n=48,r=2*Math.PI){super(),this.type="TorusGeometry",this.parameters={radius:e,tube:t,radialSegments:i,tubularSegments:n,arc:r},i=Math.floor(i),n=Math.floor(n);let s=[],o=[],l=[],c=[],h=new R,u=new R,d=new R;for(let p=0;p<=i;p++)for(let m=0;m<=n;m++){let x=m/n*r,f=p/i*Math.PI*2;u.x=(e+t*Math.cos(f))*Math.cos(x),u.y=(e+t*Math.cos(f))*Math.sin(x),u.z=t*Math.sin(f),o.push(u.x,u.y,u.z),h.x=e*Math.cos(x),h.y=e*Math.sin(x),d.subVectors(u,h).normalize(),l.push(d.x,d.y,d.z),c.push(m/n),c.push(p/i)}for(let p=1;p<=i;p++)for(let m=1;m<=n;m++){let x=(n+1)*p+m-1,f=(n+1)*(p-1)+m-1,v=(n+1)*(p-1)+m,g=(n+1)*p+m;s.push(x,f,g),s.push(f,v,g)}this.setIndex(s),this.setAttribute("position",new De(o,3)),this.setAttribute("normal",new De(l,3)),this.setAttribute("uv",new De(c,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.radius,e.tube,e.radialSegments,e.tubularSegments,e.arc)}},ih=class a extends at{constructor(e=1,t=.4,i=64,n=8,r=2,s=3){super(),this.type="TorusKnotGeometry",this.parameters={radius:e,tube:t,tubularSegments:i,radialSegments:n,p:r,q:s},i=Math.floor(i),n=Math.floor(n);let o=[],l=[],c=[],h=[],u=new R,d=new R,p=new R,m=new R,x=new R,f=new R,v=new R;for(let b=0;b<=i;++b){let y=b/i*r*Math.PI*2;g(y,r,s,e,p),g(y+.01,r,s,e,m),f.subVectors(m,p),v.addVectors(m,p),x.crossVectors(f,v),v.crossVectors(x,f),x.normalize(),v.normalize();for(let w=0;w<=n;++w){let A=w/n*Math.PI*2,D=-t*Math.cos(A),z=t*Math.sin(A);u.x=p.x+(D*v.x+z*x.x),u.y=p.y+(D*v.y+z*x.y),u.z=p.z+(D*v.z+z*x.z),l.push(u.x,u.y,u.z),d.subVectors(u,p).normalize(),c.push(d.x,d.y,d.z),h.push(b/i),h.push(w/n)}}for(let b=1;b<=i;b++)for(let y=1;y<=n;y++){let w=(n+1)*(b-1)+(y-1),A=(n+1)*b+(y-1),D=(n+1)*b+y,z=(n+1)*(b-1)+y;o.push(w,A,z),o.push(A,D,z)}function g(b,y,w,A,D){let z=Math.cos(b),F=Math.sin(b),O=w/y*b,G=Math.cos(O);D.x=A*(2+G)*.5*z,D.y=A*(2+G)*F*.5,D.z=A*Math.sin(O)*.5}this.setIndex(o),this.setAttribute("position",new De(l,3)),this.setAttribute("normal",new De(c,3)),this.setAttribute("uv",new De(h,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.radius,e.tube,e.tubularSegments,e.radialSegments,e.p,e.q)}},Qr=class a extends at{constructor(e=new Ao(new R(-1,-1,0),new R(-1,1,0),new R(1,1,0)),t=64,i=1,n=8,r=!1){super(),this.type="TubeGeometry",this.parameters={path:e,tubularSegments:t,radius:i,radialSegments:n,closed:r};let s=e.computeFrenetFrames(t,r);this.tangents=s.tangents,this.normals=s.normals,this.binormals=s.binormals;let o=new R,l=new R,c=new fe,h=new R,u=[],d=[],p=[],m=[];function x(f){h=e.getPointAt(f/t,h);let v=s.normals[f],g=s.binormals[f];for(let b=0;b<=n;b++){let y=b/n*Math.PI*2,w=Math.sin(y),A=-Math.cos(y);l.x=A*v.x+w*g.x,l.y=A*v.y+w*g.y,l.z=A*v.z+w*g.z,l.normalize(),d.push(l.x,l.y,l.z),o.x=h.x+i*l.x,o.y=h.y+i*l.y,o.z=h.z+i*l.z,u.push(o.x,o.y,o.z)}}(function(){for(let f=0;f<t;f++)x(f);x(r===!1?t:0),(function(){for(let f=0;f<=t;f++)for(let v=0;v<=n;v++)c.x=f/t,c.y=v/n,p.push(c.x,c.y)})(),(function(){for(let f=1;f<=t;f++)for(let v=1;v<=n;v++){let g=(n+1)*(f-1)+(v-1),b=(n+1)*f+(v-1),y=(n+1)*f+v,w=(n+1)*(f-1)+v;m.push(g,b,w),m.push(b,y,w)}})()})(),this.setIndex(m),this.setAttribute("position",new De(u,3)),this.setAttribute("normal",new De(d,3)),this.setAttribute("uv",new De(p,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}toJSON(){let e=super.toJSON();return e.path=this.parameters.path.toJSON(),e}static fromJSON(e){return new a(new Ro[e.path.type]().fromJSON(e.path),e.tubularSegments,e.radius,e.radialSegments,e.closed)}},nh=class extends at{constructor(e=null){if(super(),this.type="WireframeGeometry",this.parameters={geometry:e},e!==null){let t=[],i=new Set,n=new R,r=new R;if(e.index!==null){let s=e.attributes.position,o=e.index,l=e.groups;l.length===0&&(l=[{start:0,count:o.count,materialIndex:0}]);for(let c=0,h=l.length;c<h;++c){let u=l[c],d=u.start;for(let p=d,m=d+u.count;p<m;p+=3)for(let x=0;x<3;x++){let f=o.getX(p+x),v=o.getX(p+(x+1)%3);n.fromBufferAttribute(s,f),r.fromBufferAttribute(s,v),cd(n,r,i)===!0&&(t.push(n.x,n.y,n.z),t.push(r.x,r.y,r.z))}}}else{let s=e.attributes.position;for(let o=0,l=s.count/3;o<l;o++)for(let c=0;c<3;c++){let h=3*o+c,u=3*o+(c+1)%3;n.fromBufferAttribute(s,h),r.fromBufferAttribute(s,u),cd(n,r,i)===!0&&(t.push(n.x,n.y,n.z),t.push(r.x,r.y,r.z))}}this.setAttribute("position",new De(t,3))}}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}};function cd(a,e,t){let i=`${a.x},${a.y},${a.z}-${e.x},${e.y},${e.z}`,n=`${e.x},${e.y},${e.z}-${a.x},${a.y},${a.z}`;return t.has(i)!==!0&&t.has(n)!==!0&&(t.add(i),t.add(n),!0)}var T0=Object.freeze({__proto__:null,BoxGeometry:lt,CapsuleGeometry:Yc,CircleGeometry:Qi,ConeGeometry:la,CylinderGeometry:Dt,DodecahedronGeometry:Kc,EdgesGeometry:Jc,ExtrudeGeometry:On,IcosahedronGeometry:Zr,LatheGeometry:oa,OctahedronGeometry:Qc,PlaneGeometry:_t,PolyhedronGeometry:ca,RingGeometry:ua,ShapeGeometry:eh,SphereGeometry:Ti,TetrahedronGeometry:th,TorusGeometry:da,TorusKnotGeometry:ih,TubeGeometry:Qr,WireframeGeometry:nh});var Ve=class extends qi{static get type(){return"MeshStandardMaterial"}constructor(e){super(),this.isMeshStandardMaterial=!0,this.defines={STANDARD:""},this.color=new he(16777215),this.roughness=1,this.metalness=0,this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.emissive=new he(0),this.emissiveIntensity=1,this.emissiveMap=null,this.bumpMap=null,this.bumpScale=1,this.normalMap=null,this.normalMapType=0,this.normalScale=new fe(1,1),this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.roughnessMap=null,this.metalnessMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new Mi,this.envMapIntensity=1,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.flatShading=!1,this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.defines={STANDARD:""},this.color.copy(e.color),this.roughness=e.roughness,this.metalness=e.metalness,this.map=e.map,this.lightMap=e.lightMap,this.lightMapIntensity=e.lightMapIntensity,this.aoMap=e.aoMap,this.aoMapIntensity=e.aoMapIntensity,this.emissive.copy(e.emissive),this.emissiveMap=e.emissiveMap,this.emissiveIntensity=e.emissiveIntensity,this.bumpMap=e.bumpMap,this.bumpScale=e.bumpScale,this.normalMap=e.normalMap,this.normalMapType=e.normalMapType,this.normalScale.copy(e.normalScale),this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this.roughnessMap=e.roughnessMap,this.metalnessMap=e.metalnessMap,this.alphaMap=e.alphaMap,this.envMap=e.envMap,this.envMapRotation.copy(e.envMapRotation),this.envMapIntensity=e.envMapIntensity,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.wireframeLinecap=e.wireframeLinecap,this.wireframeLinejoin=e.wireframeLinejoin,this.flatShading=e.flatShading,this.fog=e.fog,this}},es=class extends Ve{static get type(){return"MeshPhysicalMaterial"}constructor(e){super(),this.isMeshPhysicalMaterial=!0,this.defines={STANDARD:"",PHYSICAL:""},this.anisotropyRotation=0,this.anisotropyMap=null,this.clearcoatMap=null,this.clearcoatRoughness=0,this.clearcoatRoughnessMap=null,this.clearcoatNormalScale=new fe(1,1),this.clearcoatNormalMap=null,this.ior=1.5,Object.defineProperty(this,"reflectivity",{get:function(){return Yt(2.5*(this.ior-1)/(this.ior+1),0,1)},set:function(t){this.ior=(1+.4*t)/(1-.4*t)}}),this.iridescenceMap=null,this.iridescenceIOR=1.3,this.iridescenceThicknessRange=[100,400],this.iridescenceThicknessMap=null,this.sheenColor=new he(0),this.sheenColorMap=null,this.sheenRoughness=1,this.sheenRoughnessMap=null,this.transmissionMap=null,this.thickness=0,this.thicknessMap=null,this.attenuationDistance=1/0,this.attenuationColor=new he(1,1,1),this.specularIntensity=1,this.specularIntensityMap=null,this.specularColor=new he(1,1,1),this.specularColorMap=null,this._anisotropy=0,this._clearcoat=0,this._dispersion=0,this._iridescence=0,this._sheen=0,this._transmission=0,this.setValues(e)}get anisotropy(){return this._anisotropy}set anisotropy(e){this._anisotropy>0!=e>0&&this.version++,this._anisotropy=e}get clearcoat(){return this._clearcoat}set clearcoat(e){this._clearcoat>0!=e>0&&this.version++,this._clearcoat=e}get iridescence(){return this._iridescence}set iridescence(e){this._iridescence>0!=e>0&&this.version++,this._iridescence=e}get dispersion(){return this._dispersion}set dispersion(e){this._dispersion>0!=e>0&&this.version++,this._dispersion=e}get sheen(){return this._sheen}set sheen(e){this._sheen>0!=e>0&&this.version++,this._sheen=e}get transmission(){return this._transmission}set transmission(e){this._transmission>0!=e>0&&this.version++,this._transmission=e}copy(e){return super.copy(e),this.defines={STANDARD:"",PHYSICAL:""},this.anisotropy=e.anisotropy,this.anisotropyRotation=e.anisotropyRotation,this.anisotropyMap=e.anisotropyMap,this.clearcoat=e.clearcoat,this.clearcoatMap=e.clearcoatMap,this.clearcoatRoughness=e.clearcoatRoughness,this.clearcoatRoughnessMap=e.clearcoatRoughnessMap,this.clearcoatNormalMap=e.clearcoatNormalMap,this.clearcoatNormalScale.copy(e.clearcoatNormalScale),this.dispersion=e.dispersion,this.ior=e.ior,this.iridescence=e.iridescence,this.iridescenceMap=e.iridescenceMap,this.iridescenceIOR=e.iridescenceIOR,this.iridescenceThicknessRange=[...e.iridescenceThicknessRange],this.iridescenceThicknessMap=e.iridescenceThicknessMap,this.sheen=e.sheen,this.sheenColor.copy(e.sheenColor),this.sheenColorMap=e.sheenColorMap,this.sheenRoughness=e.sheenRoughness,this.sheenRoughnessMap=e.sheenRoughnessMap,this.transmission=e.transmission,this.transmissionMap=e.transmissionMap,this.thickness=e.thickness,this.thicknessMap=e.thicknessMap,this.attenuationDistance=e.attenuationDistance,this.attenuationColor.copy(e.attenuationColor),this.specularIntensity=e.specularIntensity,this.specularIntensityMap=e.specularIntensityMap,this.specularColor.copy(e.specularColor),this.specularColorMap=e.specularColorMap,this}};var ts=class extends qi{static get type(){return"MeshLambertMaterial"}constructor(e){super(),this.isMeshLambertMaterial=!0,this.color=new he(16777215),this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.emissive=new he(0),this.emissiveIntensity=1,this.emissiveMap=null,this.bumpMap=null,this.bumpScale=1,this.normalMap=null,this.normalMapType=0,this.normalScale=new fe(1,1),this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.specularMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new Mi,this.combine=0,this.reflectivity=1,this.refractionRatio=.98,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.flatShading=!1,this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.lightMap=e.lightMap,this.lightMapIntensity=e.lightMapIntensity,this.aoMap=e.aoMap,this.aoMapIntensity=e.aoMapIntensity,this.emissive.copy(e.emissive),this.emissiveMap=e.emissiveMap,this.emissiveIntensity=e.emissiveIntensity,this.bumpMap=e.bumpMap,this.bumpScale=e.bumpScale,this.normalMap=e.normalMap,this.normalMapType=e.normalMapType,this.normalScale.copy(e.normalScale),this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this.specularMap=e.specularMap,this.alphaMap=e.alphaMap,this.envMap=e.envMap,this.envMapRotation.copy(e.envMapRotation),this.combine=e.combine,this.reflectivity=e.reflectivity,this.refractionRatio=e.refractionRatio,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.wireframeLinecap=e.wireframeLinecap,this.wireframeLinejoin=e.wireframeLinejoin,this.flatShading=e.flatShading,this.fog=e.fog,this}};var Co=class extends xo{static get type(){return"LineDashedMaterial"}constructor(e){super(),this.isLineDashedMaterial=!0,this.scale=1,this.dashSize=3,this.gapSize=1,this.setValues(e)}copy(e){return super.copy(e),this.scale=e.scale,this.dashSize=e.dashSize,this.gapSize=e.gapSize,this}};function Qs(a,e,t){return!a||!t&&a.constructor===e?a:typeof e.BYTES_PER_ELEMENT=="number"?new e(a):Array.prototype.slice.call(a)}function fg(a){return ArrayBuffer.isView(a)&&!(a instanceof DataView)}var er=class{constructor(e,t,i,n){this.parameterPositions=e,this._cachedIndex=0,this.resultBuffer=n!==void 0?n:new t.constructor(i),this.sampleValues=t,this.valueSize=i,this.settings=null,this.DefaultSettings_={}}evaluate(e){let t=this.parameterPositions,i=this._cachedIndex,n=t[i],r=t[i-1];t:{e:{let s;i:{n:if(!(e<n)){for(let o=i+2;;){if(n===void 0){if(e<r)break n;return i=t.length,this._cachedIndex=i,this.copySampleValue_(i-1)}if(i===o)break;if(r=n,n=t[++i],e<n)break e}s=t.length;break i}if(e>=r)break t;{let o=t[1];e<o&&(i=2,r=o);for(let l=i-2;;){if(r===void 0)return this._cachedIndex=0,this.copySampleValue_(0);if(i===l)break;if(n=r,r=t[--i-1],e>=r)break e}s=i,i=0}}for(;i<s;){let o=i+s>>>1;e<t[o]?s=o:i=o+1}if(n=t[i],r=t[i-1],r===void 0)return this._cachedIndex=0,this.copySampleValue_(0);if(n===void 0)return i=t.length,this._cachedIndex=i,this.copySampleValue_(i-1)}this._cachedIndex=i,this.intervalChanged_(i,r,n)}return this.interpolate_(i,r,e,n)}getSettings_(){return this.settings||this.DefaultSettings_}copySampleValue_(e){let t=this.resultBuffer,i=this.sampleValues,n=this.valueSize,r=e*n;for(let s=0;s!==n;++s)t[s]=i[r+s];return t}interpolate_(){throw new Error("call to abstract method")}intervalChanged_(){}},ah=class extends er{constructor(e,t,i,n){super(e,t,i,n),this._weightPrev=-0,this._offsetPrev=-0,this._weightNext=-0,this._offsetNext=-0,this.DefaultSettings_={endingStart:Qh,endingEnd:Qh}}intervalChanged_(e,t,i){let n=this.parameterPositions,r=e-2,s=e+1,o=n[r],l=n[s];if(o===void 0)switch(this.getSettings_().endingStart){case eu:r=e,o=2*t-i;break;case tu:r=n.length-2,o=t+n[r]-n[r+1];break;default:r=e,o=i}if(l===void 0)switch(this.getSettings_().endingEnd){case eu:s=e,l=2*i-t;break;case tu:s=1,l=i+n[1]-n[0];break;default:s=e-1,l=t}let c=.5*(i-t),h=this.valueSize;this._weightPrev=c/(t-o),this._weightNext=c/(l-i),this._offsetPrev=r*h,this._offsetNext=s*h}interpolate_(e,t,i,n){let r=this.resultBuffer,s=this.sampleValues,o=this.valueSize,l=e*o,c=l-o,h=this._offsetPrev,u=this._offsetNext,d=this._weightPrev,p=this._weightNext,m=(i-t)/(n-t),x=m*m,f=x*m,v=-d*f+2*d*x-d*m,g=(1+d)*f+(-1.5-2*d)*x+(-.5+d)*m+1,b=(-1-p)*f+(1.5+p)*x+.5*m,y=p*f-p*x;for(let w=0;w!==o;++w)r[w]=v*s[h+w]+g*s[c+w]+b*s[l+w]+y*s[u+w];return r}},rh=class extends er{constructor(e,t,i,n){super(e,t,i,n)}interpolate_(e,t,i,n){let r=this.resultBuffer,s=this.sampleValues,o=this.valueSize,l=e*o,c=l-o,h=(i-t)/(n-t),u=1-h;for(let d=0;d!==o;++d)r[d]=s[c+d]*u+s[l+d]*h;return r}},sh=class extends er{constructor(e,t,i,n){super(e,t,i,n)}interpolate_(e){return this.copySampleValue_(e-1)}},Gi=class{constructor(e,t,i,n){if(e===void 0)throw new Error("THREE.KeyframeTrack: track name is undefined");if(t===void 0||t.length===0)throw new Error("THREE.KeyframeTrack: no keyframes in track named "+e);this.name=e,this.times=Qs(t,this.TimeBufferType),this.values=Qs(i,this.ValueBufferType),this.setInterpolation(n||this.DefaultInterpolation)}static toJSON(e){let t=e.constructor,i;if(t.toJSON!==this.toJSON)i=t.toJSON(e);else{i={name:e.name,times:Qs(e.times,Array),values:Qs(e.values,Array)};let n=e.getInterpolation();n!==e.DefaultInterpolation&&(i.interpolation=n)}return i.type=e.ValueTypeName,i}InterpolantFactoryMethodDiscrete(e){return new sh(this.times,this.values,this.getValueSize(),e)}InterpolantFactoryMethodLinear(e){return new rh(this.times,this.values,this.getValueSize(),e)}InterpolantFactoryMethodSmooth(e){return new ah(this.times,this.values,this.getValueSize(),e)}setInterpolation(e){let t;switch(e){case ro:t=this.InterpolantFactoryMethodDiscrete;break;case Mc:t=this.InterpolantFactoryMethodLinear;break;case cl:t=this.InterpolantFactoryMethodSmooth}if(t===void 0){let i="unsupported interpolation for "+this.ValueTypeName+" keyframe track named "+this.name;if(this.createInterpolant===void 0){if(e===this.DefaultInterpolation)throw new Error(i);this.setInterpolation(this.DefaultInterpolation)}return console.warn("THREE.KeyframeTrack:",i),this}return this.createInterpolant=t,this}getInterpolation(){switch(this.createInterpolant){case this.InterpolantFactoryMethodDiscrete:return ro;case this.InterpolantFactoryMethodLinear:return Mc;case this.InterpolantFactoryMethodSmooth:return cl}}getValueSize(){return this.values.length/this.times.length}shift(e){if(e!==0){let t=this.times;for(let i=0,n=t.length;i!==n;++i)t[i]+=e}return this}scale(e){if(e!==1){let t=this.times;for(let i=0,n=t.length;i!==n;++i)t[i]*=e}return this}trim(e,t){let i=this.times,n=i.length,r=0,s=n-1;for(;r!==n&&i[r]<e;)++r;for(;s!==-1&&i[s]>t;)--s;if(++s,r!==0||s!==n){r>=s&&(s=Math.max(s,1),r=s-1);let o=this.getValueSize();this.times=i.slice(r,s),this.values=this.values.slice(r*o,s*o)}return this}validate(){let e=!0,t=this.getValueSize();t-Math.floor(t)!=0&&(console.error("THREE.KeyframeTrack: Invalid value size in track.",this),e=!1);let i=this.times,n=this.values,r=i.length;r===0&&(console.error("THREE.KeyframeTrack: Track is empty.",this),e=!1);let s=null;for(let o=0;o!==r;o++){let l=i[o];if(typeof l=="number"&&isNaN(l)){console.error("THREE.KeyframeTrack: Time is not a valid number.",this,o,l),e=!1;break}if(s!==null&&s>l){console.error("THREE.KeyframeTrack: Out of order keys.",this,o,l,s),e=!1;break}s=l}if(n!==void 0&&fg(n))for(let o=0,l=n.length;o!==l;++o){let c=n[o];if(isNaN(c)){console.error("THREE.KeyframeTrack: Value is not a valid number.",this,o,c),e=!1;break}}return e}optimize(){let e=this.times.slice(),t=this.values.slice(),i=this.getValueSize(),n=this.getInterpolation()===cl,r=e.length-1,s=1;for(let o=1;o<r;++o){let l=!1,c=e[o];if(c!==e[o+1]&&(o!==1||c!==e[0]))if(n)l=!0;else{let h=o*i,u=h-i,d=h+i;for(let p=0;p!==i;++p){let m=t[h+p];if(m!==t[u+p]||m!==t[d+p]){l=!0;break}}}if(l){if(o!==s){e[s]=e[o];let h=o*i,u=s*i;for(let d=0;d!==i;++d)t[u+d]=t[h+d]}++s}}if(r>0){e[s]=e[r];for(let o=r*i,l=s*i,c=0;c!==i;++c)t[l+c]=t[o+c];++s}return s!==e.length?(this.times=e.slice(0,s),this.values=t.slice(0,s*i)):(this.times=e,this.values=t),this}clone(){let e=this.times.slice(),t=this.values.slice(),i=new this.constructor(this.name,e,t);return i.createInterpolant=this.createInterpolant,i}};Gi.prototype.TimeBufferType=Float32Array,Gi.prototype.ValueBufferType=Float32Array,Gi.prototype.DefaultInterpolation=Mc;var Qn=class extends Gi{constructor(e,t,i){super(e,t,i)}};Qn.prototype.ValueTypeName="bool",Qn.prototype.ValueBufferType=Array,Qn.prototype.DefaultInterpolation=ro,Qn.prototype.InterpolantFactoryMethodLinear=void 0,Qn.prototype.InterpolantFactoryMethodSmooth=void 0;var oh=class extends Gi{};oh.prototype.ValueTypeName="color";var lh=class extends Gi{};lh.prototype.ValueTypeName="number";var ch=class extends er{constructor(e,t,i,n){super(e,t,i,n)}interpolate_(e,t,i,n){let r=this.resultBuffer,s=this.sampleValues,o=this.valueSize,l=(i-t)/(n-t),c=e*o;for(let h=c+o;c!==h;c+=4)yi.slerpFlat(r,0,s,c-o,s,c,l);return r}},Po=class extends Gi{InterpolantFactoryMethodLinear(e){return new ch(this.times,this.values,this.getValueSize(),e)}};Po.prototype.ValueTypeName="quaternion",Po.prototype.InterpolantFactoryMethodSmooth=void 0;var ea=class extends Gi{constructor(e,t,i){super(e,t,i)}};ea.prototype.ValueTypeName="string",ea.prototype.ValueBufferType=Array,ea.prototype.DefaultInterpolation=ro,ea.prototype.InterpolantFactoryMethodLinear=void 0,ea.prototype.InterpolantFactoryMethodSmooth=void 0;var hh=class extends Gi{};hh.prototype.ValueTypeName="vector";var hd={enabled:!1,files:{},add:function(a,e){this.enabled!==!1&&(this.files[a]=e)},get:function(a){if(this.enabled!==!1)return this.files[a]},remove:function(a){delete this.files[a]},clear:function(){this.files={}}},uh=class{constructor(e,t,i){let n=this,r,s=!1,o=0,l=0,c=[];this.onStart=void 0,this.onLoad=e,this.onProgress=t,this.onError=i,this.itemStart=function(h){l++,s===!1&&n.onStart!==void 0&&n.onStart(h,o,l),s=!0},this.itemEnd=function(h){o++,n.onProgress!==void 0&&n.onProgress(h,o,l),o===l&&(s=!1,n.onLoad!==void 0&&n.onLoad())},this.itemError=function(h){n.onError!==void 0&&n.onError(h)},this.resolveURL=function(h){return r?r(h):h},this.setURLModifier=function(h){return r=h,this},this.addHandler=function(h,u){return c.push(h,u),this},this.removeHandler=function(h){let u=c.indexOf(h);return u!==-1&&c.splice(u,2),this},this.getHandler=function(h){for(let u=0,d=c.length;u<d;u+=2){let p=c[u],m=c[u+1];if(p.global&&(p.lastIndex=0),p.test(h))return m}return null}}},mg=new uh,is=class{constructor(e){this.manager=e!==void 0?e:mg,this.crossOrigin="anonymous",this.withCredentials=!1,this.path="",this.resourcePath="",this.requestHeader={}}load(){}loadAsync(e,t){let i=this;return new Promise((function(n,r){i.load(e,n,t,r)}))}parse(){}setCrossOrigin(e){return this.crossOrigin=e,this}setWithCredentials(e){return this.withCredentials=e,this}setPath(e){return this.path=e,this}setResourcePath(e){return this.resourcePath=e,this}setRequestHeader(e){return this.requestHeader=e,this}};is.DEFAULT_MATERIAL_NAME="__DEFAULT";var dh=class extends is{constructor(e){super(e)}load(e,t,i,n){this.path!==void 0&&(e=this.path+e),e=this.manager.resolveURL(e);let r=this,s=hd.get(e);if(s!==void 0)return r.manager.itemStart(e),setTimeout((function(){t&&t(s),r.manager.itemEnd(e)}),0),s;let o=Vr("img");function l(){h(),hd.add(e,this),t&&t(this),r.manager.itemEnd(e)}function c(u){h(),n&&n(u),r.manager.itemError(e),r.manager.itemEnd(e)}function h(){o.removeEventListener("load",l,!1),o.removeEventListener("error",c,!1)}return o.addEventListener("load",l,!1),o.addEventListener("error",c,!1),e.slice(0,5)!=="data:"&&this.crossOrigin!==void 0&&(o.crossOrigin=this.crossOrigin),r.manager.itemStart(e),o.src=e,o}};var ko=class extends is{constructor(e){super(e)}load(e,t,i,n){let r=new pi,s=new dh(this.manager);return s.setCrossOrigin(this.crossOrigin),s.setPath(this.path),s.load(e,(function(o){r.image=o,r.needsUpdate=!0,t!==void 0&&t(r)}),i,n),r}},tr=class extends jt{constructor(e,t=1){super(),this.isLight=!0,this.type="Light",this.color=new he(e),this.intensity=t}dispose(){}copy(e,t){return super.copy(e,t),this.color.copy(e.color),this.intensity=e.intensity,this}toJSON(e){let t=super.toJSON(e);return t.object.color=this.color.getHex(),t.object.intensity=this.intensity,this.groundColor!==void 0&&(t.object.groundColor=this.groundColor.getHex()),this.distance!==void 0&&(t.object.distance=this.distance),this.angle!==void 0&&(t.object.angle=this.angle),this.decay!==void 0&&(t.object.decay=this.decay),this.penumbra!==void 0&&(t.object.penumbra=this.penumbra),this.shadow!==void 0&&(t.object.shadow=this.shadow.toJSON()),this.target!==void 0&&(t.object.target=this.target.uuid),t}},Lo=class extends tr{constructor(e,t,i){super(e,i),this.isHemisphereLight=!0,this.type="HemisphereLight",this.position.copy(jt.DEFAULT_UP),this.updateMatrix(),this.groundColor=new he(t)}copy(e,t){return super.copy(e,t),this.groundColor.copy(e.groundColor),this}},Vl=new $e,ud=new R,dd=new R,ns=class{constructor(e){this.camera=e,this.intensity=1,this.bias=0,this.normalBias=0,this.radius=1,this.blurSamples=8,this.mapSize=new fe(512,512),this.map=null,this.mapPass=null,this.matrix=new $e,this.autoUpdate=!0,this.needsUpdate=!1,this._frustum=new $a,this._frameExtents=new fe(1,1),this._viewportCount=1,this._viewports=[new bt(0,0,1,1)]}getViewportCount(){return this._viewportCount}getFrustum(){return this._frustum}updateMatrices(e){let t=this.camera,i=this.matrix;ud.setFromMatrixPosition(e.matrixWorld),t.position.copy(ud),dd.setFromMatrixPosition(e.target.matrixWorld),t.lookAt(dd),t.updateMatrixWorld(),Vl.multiplyMatrices(t.projectionMatrix,t.matrixWorldInverse),this._frustum.setFromProjectionMatrix(Vl),i.set(.5,0,0,.5,0,.5,0,.5,0,0,.5,.5,0,0,0,1),i.multiply(Vl)}getViewport(e){return this._viewports[e]}getFrameExtents(){return this._frameExtents}dispose(){this.map&&this.map.dispose(),this.mapPass&&this.mapPass.dispose()}copy(e){return this.camera=e.camera.clone(),this.intensity=e.intensity,this.bias=e.bias,this.radius=e.radius,this.mapSize.copy(e.mapSize),this}clone(){return new this.constructor().copy(this)}toJSON(){let e={};return this.intensity!==1&&(e.intensity=this.intensity),this.bias!==0&&(e.bias=this.bias),this.normalBias!==0&&(e.normalBias=this.normalBias),this.radius!==1&&(e.radius=this.radius),this.mapSize.x===512&&this.mapSize.y===512||(e.mapSize=this.mapSize.toArray()),e.camera=this.camera.toJSON(!1).object,delete e.camera.matrix,e}},ph=class extends ns{constructor(){super(new ni(50,1,.5,500)),this.isSpotLightShadow=!0,this.focus=1}updateMatrices(e){let t=this.camera,i=2*Ya*e.angle*this.focus,n=this.mapSize.width/this.mapSize.height,r=e.distance||t.far;i===t.fov&&n===t.aspect&&r===t.far||(t.fov=i,t.aspect=n,t.far=r,t.updateProjectionMatrix()),super.updateMatrices(e)}copy(e){return super.copy(e),this.focus=e.focus,this}},as=class extends tr{constructor(e,t,i=0,n=Math.PI/3,r=0,s=2){super(e,t),this.isSpotLight=!0,this.type="SpotLight",this.position.copy(jt.DEFAULT_UP),this.updateMatrix(),this.target=new jt,this.distance=i,this.angle=n,this.penumbra=r,this.decay=s,this.map=null,this.shadow=new ph}get power(){return this.intensity*Math.PI}set power(e){this.intensity=e/Math.PI}dispose(){this.shadow.dispose()}copy(e,t){return super.copy(e,t),this.distance=e.distance,this.angle=e.angle,this.penumbra=e.penumbra,this.decay=e.decay,this.target=e.target.clone(),this.shadow=e.shadow.clone(),this}},pd=new $e,Ir=new R,Hl=new R,fh=class extends ns{constructor(){super(new ni(90,1,.5,500)),this.isPointLightShadow=!0,this._frameExtents=new fe(4,2),this._viewportCount=6,this._viewports=[new bt(2,1,1,1),new bt(0,1,1,1),new bt(3,1,1,1),new bt(1,1,1,1),new bt(3,0,1,1),new bt(1,0,1,1)],this._cubeDirections=[new R(1,0,0),new R(-1,0,0),new R(0,0,1),new R(0,0,-1),new R(0,1,0),new R(0,-1,0)],this._cubeUps=[new R(0,1,0),new R(0,1,0),new R(0,1,0),new R(0,1,0),new R(0,0,1),new R(0,0,-1)]}updateMatrices(e,t=0){let i=this.camera,n=this.matrix,r=e.distance||i.far;r!==i.far&&(i.far=r,i.updateProjectionMatrix()),Ir.setFromMatrixPosition(e.matrixWorld),i.position.copy(Ir),Hl.copy(i.position),Hl.add(this._cubeDirections[t]),i.up.copy(this._cubeUps[t]),i.lookAt(Hl),i.updateMatrixWorld(),n.makeTranslation(-Ir.x,-Ir.y,-Ir.z),pd.multiplyMatrices(i.projectionMatrix,i.matrixWorldInverse),this._frustum.setFromProjectionMatrix(pd)}},Io=class extends tr{constructor(e,t,i=0,n=2){super(e,t),this.isPointLight=!0,this.type="PointLight",this.distance=i,this.decay=n,this.shadow=new fh}get power(){return 4*this.intensity*Math.PI}set power(e){this.intensity=e/(4*Math.PI)}dispose(){this.shadow.dispose()}copy(e,t){return super.copy(e,t),this.distance=e.distance,this.decay=e.decay,this.shadow=e.shadow.clone(),this}},mh=class extends ns{constructor(){super(new Za(-5,5,5,-5,.5,500)),this.isDirectionalLightShadow=!0}},ir=class extends tr{constructor(e,t){super(e,t),this.isDirectionalLight=!0,this.type="DirectionalLight",this.position.copy(jt.DEFAULT_UP),this.updateMatrix(),this.target=new jt,this.shadow=new mh}dispose(){this.shadow.dispose()}copy(e){return super.copy(e),this.target=e.target.clone(),this.shadow=e.shadow.clone(),this}};var w0=new $e,E0=new $e,A0=new $e;var R0=new R,C0=new yi,P0=new R,k0=new R;var L0=new R,I0=new yi,D0=new R,U0=new R;var wh="\\[\\]\\.:\\/",gg=new RegExp("["+wh+"]","g"),ql="[^"+wh+"]",vg="[^"+wh.replace("\\.","")+"]",bg=new RegExp("^"+/((?:WC+[\/:])*)/.source.replace("WC",ql)+/(WCOD+)?/.source.replace("WCOD",vg)+/(?:\.(WC+)(?:\[(.+)\])?)?/.source.replace("WC",ql)+/\.(WC+)(?:\[(.+)\])?/.source.replace("WC",ql)+"$"),xg=["material","materials","bones","map"],It=class a{constructor(e,t,i){this.path=t,this.parsedPath=i||a.parseTrackName(t),this.node=a.findNode(e,this.parsedPath.nodeName),this.rootNode=e,this.getValue=this._getValue_unbound,this.setValue=this._setValue_unbound}static create(e,t,i){return e&&e.isAnimationObjectGroup?new a.Composite(e,t,i):new a(e,t,i)}static sanitizeNodeName(e){return e.replace(/\s/g,"_").replace(gg,"")}static parseTrackName(e){let t=bg.exec(e);if(t===null)throw new Error("PropertyBinding: Cannot parse trackName: "+e);let i={nodeName:t[2],objectName:t[3],objectIndex:t[4],propertyName:t[5],propertyIndex:t[6]},n=i.nodeName&&i.nodeName.lastIndexOf(".");if(n!==void 0&&n!==-1){let r=i.nodeName.substring(n+1);xg.indexOf(r)!==-1&&(i.nodeName=i.nodeName.substring(0,n),i.objectName=r)}if(i.propertyName===null||i.propertyName.length===0)throw new Error("PropertyBinding: can not parse propertyName from trackName: "+e);return i}static findNode(e,t){if(t===void 0||t===""||t==="."||t===-1||t===e.name||t===e.uuid)return e;if(e.skeleton){let i=e.skeleton.getBoneByName(t);if(i!==void 0)return i}if(e.children){let i=function(r){for(let s=0;s<r.length;s++){let o=r[s];if(o.name===t||o.uuid===t)return o;let l=i(o.children);if(l)return l}return null},n=i(e.children);if(n)return n}return null}_getValue_unavailable(){}_setValue_unavailable(){}_getValue_direct(e,t){e[t]=this.targetObject[this.propertyName]}_getValue_array(e,t){let i=this.resolvedProperty;for(let n=0,r=i.length;n!==r;++n)e[t++]=i[n]}_getValue_arrayElement(e,t){e[t]=this.resolvedProperty[this.propertyIndex]}_getValue_toArray(e,t){this.resolvedProperty.toArray(e,t)}_setValue_direct(e,t){this.targetObject[this.propertyName]=e[t]}_setValue_direct_setNeedsUpdate(e,t){this.targetObject[this.propertyName]=e[t],this.targetObject.needsUpdate=!0}_setValue_direct_setMatrixWorldNeedsUpdate(e,t){this.targetObject[this.propertyName]=e[t],this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_array(e,t){let i=this.resolvedProperty;for(let n=0,r=i.length;n!==r;++n)i[n]=e[t++]}_setValue_array_setNeedsUpdate(e,t){let i=this.resolvedProperty;for(let n=0,r=i.length;n!==r;++n)i[n]=e[t++];this.targetObject.needsUpdate=!0}_setValue_array_setMatrixWorldNeedsUpdate(e,t){let i=this.resolvedProperty;for(let n=0,r=i.length;n!==r;++n)i[n]=e[t++];this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_arrayElement(e,t){this.resolvedProperty[this.propertyIndex]=e[t]}_setValue_arrayElement_setNeedsUpdate(e,t){this.resolvedProperty[this.propertyIndex]=e[t],this.targetObject.needsUpdate=!0}_setValue_arrayElement_setMatrixWorldNeedsUpdate(e,t){this.resolvedProperty[this.propertyIndex]=e[t],this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_fromArray(e,t){this.resolvedProperty.fromArray(e,t)}_setValue_fromArray_setNeedsUpdate(e,t){this.resolvedProperty.fromArray(e,t),this.targetObject.needsUpdate=!0}_setValue_fromArray_setMatrixWorldNeedsUpdate(e,t){this.resolvedProperty.fromArray(e,t),this.targetObject.matrixWorldNeedsUpdate=!0}_getValue_unbound(e,t){this.bind(),this.getValue(e,t)}_setValue_unbound(e,t){this.bind(),this.setValue(e,t)}bind(){let e=this.node,t=this.parsedPath,i=t.objectName,n=t.propertyName,r=t.propertyIndex;if(e||(e=a.findNode(this.rootNode,t.nodeName),this.node=e),this.getValue=this._getValue_unavailable,this.setValue=this._setValue_unavailable,!e)return void console.warn("THREE.PropertyBinding: No target node found for track: "+this.path+".");if(i){let c=t.objectIndex;switch(i){case"materials":if(!e.material)return void console.error("THREE.PropertyBinding: Can not bind to material as node does not have a material.",this);if(!e.material.materials)return void console.error("THREE.PropertyBinding: Can not bind to material.materials as node.material does not have a materials array.",this);e=e.material.materials;break;case"bones":if(!e.skeleton)return void console.error("THREE.PropertyBinding: Can not bind to bones as node does not have a skeleton.",this);e=e.skeleton.bones;for(let h=0;h<e.length;h++)if(e[h].name===c){c=h;break}break;case"map":if("map"in e){e=e.map;break}if(!e.material)return void console.error("THREE.PropertyBinding: Can not bind to material as node does not have a material.",this);if(!e.material.map)return void console.error("THREE.PropertyBinding: Can not bind to material.map as node.material does not have a map.",this);e=e.material.map;break;default:if(e[i]===void 0)return void console.error("THREE.PropertyBinding: Can not bind to objectName of node undefined.",this);e=e[i]}if(c!==void 0){if(e[c]===void 0)return void console.error("THREE.PropertyBinding: Trying to bind to objectIndex of objectName, but is undefined.",this,e);e=e[c]}}let s=e[n];if(s===void 0){let c=t.nodeName;return void console.error("THREE.PropertyBinding: Trying to update property for track: "+c+"."+n+" but it wasn't found.",e)}let o=this.Versioning.None;this.targetObject=e,e.needsUpdate!==void 0?o=this.Versioning.NeedsUpdate:e.matrixWorldNeedsUpdate!==void 0&&(o=this.Versioning.MatrixWorldNeedsUpdate);let l=this.BindingType.Direct;if(r!==void 0){if(n==="morphTargetInfluences"){if(!e.geometry)return void console.error("THREE.PropertyBinding: Can not bind to morphTargetInfluences because node does not have a geometry.",this);if(!e.geometry.morphAttributes)return void console.error("THREE.PropertyBinding: Can not bind to morphTargetInfluences because node does not have a geometry.morphAttributes.",this);e.morphTargetDictionary[r]!==void 0&&(r=e.morphTargetDictionary[r])}l=this.BindingType.ArrayElement,this.resolvedProperty=s,this.propertyIndex=r}else s.fromArray!==void 0&&s.toArray!==void 0?(l=this.BindingType.HasFromToArray,this.resolvedProperty=s):Array.isArray(s)?(l=this.BindingType.EntireArray,this.resolvedProperty=s):this.propertyName=n;this.getValue=this.GetterByBindingType[l],this.setValue=this.SetterByBindingTypeAndVersioning[l][o]}unbind(){this.node=null,this.getValue=this._getValue_unbound,this.setValue=this._setValue_unbound}};It.Composite=class{constructor(a,e,t){let i=t||It.parseTrackName(e);this._targetGroup=a,this._bindings=a.subscribe_(e,i)}getValue(a,e){this.bind();let t=this._targetGroup.nCachedObjects_,i=this._bindings[t];i!==void 0&&i.getValue(a,e)}setValue(a,e){let t=this._bindings;for(let i=this._targetGroup.nCachedObjects_,n=t.length;i!==n;++i)t[i].setValue(a,e)}bind(){let a=this._bindings;for(let e=this._targetGroup.nCachedObjects_,t=a.length;e!==t;++e)a[e].bind()}unbind(){let a=this._bindings;for(let e=this._targetGroup.nCachedObjects_,t=a.length;e!==t;++e)a[e].unbind()}},It.prototype.BindingType={Direct:0,EntireArray:1,ArrayElement:2,HasFromToArray:3},It.prototype.Versioning={None:0,NeedsUpdate:1,MatrixWorldNeedsUpdate:2},It.prototype.GetterByBindingType=[It.prototype._getValue_direct,It.prototype._getValue_array,It.prototype._getValue_arrayElement,It.prototype._getValue_toArray],It.prototype.SetterByBindingTypeAndVersioning=[[It.prototype._setValue_direct,It.prototype._setValue_direct_setNeedsUpdate,It.prototype._setValue_direct_setMatrixWorldNeedsUpdate],[It.prototype._setValue_array,It.prototype._setValue_array_setNeedsUpdate,It.prototype._setValue_array_setMatrixWorldNeedsUpdate],[It.prototype._setValue_arrayElement,It.prototype._setValue_arrayElement_setNeedsUpdate,It.prototype._setValue_arrayElement_setMatrixWorldNeedsUpdate],[It.prototype._setValue_fromArray,It.prototype._setValue_fromArray_setNeedsUpdate,It.prototype._setValue_fromArray_setMatrixWorldNeedsUpdate]];var N0=new Float32Array(1);var z0=new $e;var F0=new fe;var O0=new R,B0=new R;var G0=new R;var V0=new R,H0=new $e,q0=new $e;var W0=new R,j0=new he,X0=new he;var Y0=new R,K0=new R,J0=new R;var $0=new R,Z0=new Hr;var Q0=new Hi;var e1=new R;typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("register",{detail:{revision:"170"}})),typeof window<"u"&&(window.__THREE__?console.warn("WARNING: Multiple instances of Three.js being imported."):window.__THREE__="170");var yg="varying vec2 u;void main(){u=uv;gl_Position=vec4(position.xy,0.,1.);}",_g=`uniform sampler2D a;uniform float esik;uniform vec2 p;varying vec2 u;
void main(){vec3 c=(texture2D(a,u+p*vec2(-1.,-1.)).rgb+texture2D(a,u+p*vec2(1.,-1.)).rgb+texture2D(a,u+p*vec2(-1.,1.)).rgb+texture2D(a,u+p*vec2(1.,1.)).rgb)*.25;
c=min(c,vec3(24.));float l=dot(c,vec3(.299,.587,.114));gl_FragColor=vec4(c*smoothstep(esik,esik+.12,l),1.);}`,Mg=`uniform sampler2D a;uniform vec2 p;varying vec2 u;
void main(){vec3 c=texture2D(a,u).rgb*4.;c+=texture2D(a,u+p*vec2(-1.,-1.)).rgb+texture2D(a,u+p*vec2(1.,-1.)).rgb+texture2D(a,u+p*vec2(-1.,1.)).rgb+texture2D(a,u+p).rgb;gl_FragColor=vec4(c/8.,1.);}`,Sg=`uniform sampler2D a;uniform vec2 p;varying vec2 u;
void main(){vec3 c=(texture2D(a,u+p*vec2(-2.,0.)).rgb+texture2D(a,u+p*vec2(2.,0.)).rgb+texture2D(a,u+p*vec2(0.,2.)).rgb+texture2D(a,u+p*vec2(0.,-2.)).rgb+(texture2D(a,u+p*vec2(-1.,1.)).rgb+texture2D(a,u+p*vec2(1.,1.)).rgb+texture2D(a,u+p*vec2(1.,-1.)).rgb+texture2D(a,u+p*vec2(-1.,-1.)).rgb)*2.)/12.;gl_FragColor=vec4(c,1.);}`,Tg=`uniform sampler2D a,b;uniform float hiz,poz,t,guc;varying vec2 u;
vec3 rrt(vec3 v){vec3 a=v*(v+.0245786)-.000090537,b=v*(.983729*v+.4329510)+.238081;return a/b;}
vec3 aces(vec3 c){c=mat3(.59719,.07600,.02840,.35458,.90834,.13383,.04823,.01566,.83777)*c;c=rrt(c);return clamp(mat3(1.60475,-.10208,-.00327,-.53108,1.10813,-.07276,-.07367,-.00605,1.07602)*c,0.,1.);}
void main(){vec2 d=u-vec2(.5,.52);float r=smoothstep(.16,.85,length(d*vec2(1.,.8)))*hiz;vec3 c=texture2D(a,u).rgb;
if(r>.004){float j=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584))));for(int i=1;i<6;i++)c+=texture2D(a,u-d*r*.09*(float(i)+j-.5)/5.).rgb;c/=6.;}
#ifdef PAR
c+=texture2D(b,u).rgb*guc;
#endif
c=aces(c*poz);float l=dot(c,vec3(.2126,.7152,.0722));c=mix(vec3(l),c,1.10);c=mix(c,c*c*(3.-2.*c),.16);c*=1.-.30*smoothstep(.45,1.05,length(d)*1.25);
c=mix(c*12.92,1.055*pow(max(c,vec3(.0031308)),vec3(1./2.4))-.055,step(.0031308,c));c+=(fract(sin(dot(gl_FragCoord.xy+t,vec2(12.9898,78.233)))*43758.5453)-.5)*.014;gl_FragColor=vec4(c,1.);}`,Go=class{constructor(e,t,i,n){this.ren=e;let r=e.getContext();this.hafif=!!r.getExtension("EXT_color_buffer_float"),this.kam=new Za(-1,1,1,-1,0,1),this.kare=new Ue(new _t(2,2)),this.kare.frustumCulled=!1,this.sah=new _n,this.sah.add(this.kare);let s=(l,c,h={})=>new Kt({vertexShader:yg,fragmentShader:l,uniforms:c,depthTest:!1,depthWrite:!1,...h}),o=()=>({value:new fe});this.sec=s(_g,{a:{value:null},esik:{value:1},p:o()}),this.in=s(Mg,{a:{value:null},p:o()}),this.cik=s(Sg,{a:{value:null},p:o()},{blending:md,blendEquation:vn,blendSrc:Uo,blendDst:Uo}),this.uniforms={a:{value:null},b:{value:null},hiz:{value:0},poz:{value:1},t:{value:0},guc:{value:0}},this.son=s(Tg,this.uniforms),this.par=[],this.ana=this.hedef(t*n,i*n,{samples:n>1.4?2:4,depthBuffer:!0}),this.guc=0,this.esik=1,this.boy(t,i,n)}hedef(e,t,i){let n=new Vi(Math.max(2,e|0),Math.max(2,t|0),{type:pa,depthBuffer:!1,...i});return this.hafif&&(n.texture.format=zo,n.texture.internalFormat="R11F_G11F_B10F"),n}boy(e,t,i){this.ana.setSize(e*i|0,t*i|0),this.par.forEach(s=>s.dispose()),this.par=[];let n=e*i/4,r=t*i/4;for(let s=0;s<4&&r>6;s++,n/=2,r/=2)this.par.push(this.hedef(n,r))}gec(e,t,i,n,r){let s=e.uniforms;i&&(s.a.value=i.texture),s.p&&s.p.value.set(n,r),this.kare.material=e,this.ren.setRenderTarget(t),this.ren.render(this.sah,this.kam)}ciz(e,t){var o;let i=this.ren,n=this.par,r=i.autoClear;i.setRenderTarget(this.ana),i.render(e,t),i.autoClear=!1;let s=this.guc>0&&n.length>2;if(s){this.sec.uniforms.esik.value=this.esik,this.gec(this.sec,n[0],this.ana,1/this.ana.width,1/this.ana.height);for(let l=1;l<n.length;l++)this.gec(this.in,n[l],n[l-1],1/n[l-1].width,1/n[l-1].height);for(let l=n.length-1;l>0;l--)this.gec(this.cik,n[l-1],n[l],.5/n[l].width,.5/n[l].height);this.uniforms.b.value=n[0].texture,this.uniforms.guc.value=this.guc}!!((o=this.son.defines)!=null&&o.PAR)!==s&&(this.son.defines=s?{PAR:1}:{},this.son.needsUpdate=!0),this.uniforms.a.value=this.ana.texture,this.gec(this.son,null),i.autoClear=r}birak(){this.ana.dispose(),this.par.forEach(e=>e.dispose()),[this.sec,this.in,this.cik,this.son].forEach(e=>e.dispose()),this.kare.geometry.dispose()}};var rs=(function(){var a="b9H79Tebbbe8Fv9Gbb9Gvuuuuueu9Giuuub9Geueu9Giuuueuixkbeeeddddillviebeoweuecj:Gdkr;Neqo9TW9T9VV95dbH9F9F939H79T9F9J9H229F9Jt9VV7bb8A9TW79O9V9Wt9F9KW9J9V9KW9wWVtW949c919M9MWVbeY9TW79O9V9Wt9F9KW9J9V9KW69U9KW949c919M9MWVbdE9TW79O9V9Wt9F9KW9J9V9KW69U9KW949tWG91W9U9JWbiL9TW79O9V9Wt9F9KW9J9V9KWS9P2tWV9p9JtblK9TW79O9V9Wt9F9KW9J9V9KWS9P2tWV9r919HtbvL9TW79O9V9Wt9F9KW9J9V9KWS9P2tWVT949WboY9TW79O9V9Wt9F9KW9J9V9KWS9P2tWVJ9V29VVbrl79IV9Rbwq;X8:kdbk:kYi5ud9:du8Jjjjjbcjq9Rgv8Kjjjjbc9:hodnalTmbcuhoaiRbbgrc;WeGc:Ge9hmbarcsGgwce0mbc9:hoalcufadcd4cbawEgDadfgrcKcaawEgqaraq0Egk6mbaicefhxcj;abad9Uc;WFbGcjdadca0EhmaialfgPar9Rgoadfhsavaoadz:jjjjbgzceVhHcbhOdndninaeaO9nmeaPax9RaD6mdamaeaO9RaOamfgoae6EgAcsfglc9WGhCaAcethXaxaDfhiaOaeaoaeao6E9RhQalcl4cifcd4hLazcjdfaAfhKcbhYabaOad2fg8AhEaHh3incbh5dnawTmbaxaYcd4fRbbh5kcbh8Eazcjdfhqinaih8Fdndndndna5a8Ecet4ciGgoc9:fPdebdkaPa8F9RaA6mrazcjdfa8EaA2fa8FaAz:jjjjb8Aa8FaAfhixdkazcjdfa8EaA2fcbaAz:kjjjb8Aa8FhixekaPa8F9RaL6mva8FaLfhidnaCTmbaPai9RcK6mbaocdtc:q:G:cjbfcj:G:cjbawEhaczhrcbhlinargoc9Wfghaqfhrdndndndndndnaaa8Fahco4fRbbalcoG4ciGcdtfydbPDbedvivvvlvkar9cb83bwar9cb83bbxlkarcbaiRbdai8Xbb9c:c:qj:bw9:9c:q;c1:I1e:d9c:b:c:e1z9:gg9cjjjjjz:dg8J9qE86bbaqaofgrcGfcbaicdfa8J9c8N1:NfghRbbag9cjjjjjw:dg8J9qE86bbarcVfcbaha8J9c8M1:NfghRbbag9cjjjjjl:dg8J9qE86bbarc7fcbaha8J9c8L1:NfghRbbag9cjjjjjd:dg8J9qE86bbarctfcbaha8J9c8K1:NfghRbbag9cjjjjje:dg8J9qE86bbarc91fcbaha8J9c8J1:NfghRbbag9cjjjj;ab:dg8J9qE86bbarc4fcbaha8J9cg1:NfghRbbag9cjjjja:dg8J9qE86bbarc93fcbaha8J9ch1:NfghRbbag9cjjjjz:dgg9qE86bbarc94fcbahag9ca1:NfghRbbai8Xbe9c:c:qj:bw9:9c:q;c1:I1e:d9c:b:c:e1z9:gg9cjjjjjz:dg8J9qE86bbarc95fcbaha8J9c8N1:NfgiRbbag9cjjjjjw:dg8J9qE86bbarc96fcbaia8J9c8M1:NfgiRbbag9cjjjjjl:dg8J9qE86bbarc97fcbaia8J9c8L1:NfgiRbbag9cjjjjjd:dg8J9qE86bbarc98fcbaia8J9c8K1:NfgiRbbag9cjjjjje:dg8J9qE86bbarc99fcbaia8J9c8J1:NfgiRbbag9cjjjj;ab:dg8J9qE86bbarc9:fcbaia8J9cg1:NfgiRbbag9cjjjja:dg8J9qE86bbarcufcbaia8J9ch1:NfgiRbbag9cjjjjz:dgg9qE86bbaiag9ca1:NfhixikaraiRblaiRbbghco4g8Ka8KciSg8KE86bbaqaofgrcGfaiclfa8Kfg8KRbbahcl4ciGg8La8LciSg8LE86bbarcVfa8Ka8Lfg8KRbbahcd4ciGg8La8LciSg8LE86bbarc7fa8Ka8Lfg8KRbbahciGghahciSghE86bbarctfa8Kahfg8KRbbaiRbeghco4g8La8LciSg8LE86bbarc91fa8Ka8Lfg8KRbbahcl4ciGg8La8LciSg8LE86bbarc4fa8Ka8Lfg8KRbbahcd4ciGg8La8LciSg8LE86bbarc93fa8Ka8Lfg8KRbbahciGghahciSghE86bbarc94fa8Kahfg8KRbbaiRbdghco4g8La8LciSg8LE86bbarc95fa8Ka8Lfg8KRbbahcl4ciGg8La8LciSg8LE86bbarc96fa8Ka8Lfg8KRbbahcd4ciGg8La8LciSg8LE86bbarc97fa8Ka8Lfg8KRbbahciGghahciSghE86bbarc98fa8KahfghRbbaiRbigico4g8Ka8KciSg8KE86bbarc99faha8KfghRbbaicl4ciGg8Ka8KciSg8KE86bbarc9:faha8KfghRbbaicd4ciGg8Ka8KciSg8KE86bbarcufaha8KfgrRbbaiciGgiaiciSgiE86bbaraifhixdkaraiRbwaiRbbghcl4g8Ka8KcsSg8KE86bbaqaofgrcGfaicwfa8Kfg8KRbbahcsGghahcsSghE86bbarcVfa8KahfghRbbaiRbeg8Kcl4g8La8LcsSg8LE86bbarc7faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarctfaha8KfghRbbaiRbdg8Kcl4g8La8LcsSg8LE86bbarc91faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc4faha8KfghRbbaiRbig8Kcl4g8La8LcsSg8LE86bbarc93faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc94faha8KfghRbbaiRblg8Kcl4g8La8LcsSg8LE86bbarc95faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc96faha8KfghRbbaiRbvg8Kcl4g8La8LcsSg8LE86bbarc97faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc98faha8KfghRbbaiRbog8Kcl4g8La8LcsSg8LE86bbarc99faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc9:faha8KfghRbbaiRbrgicl4g8Ka8KcsSg8KE86bbarcufaha8KfgrRbbaicsGgiaicsSgiE86bbaraifhixekarai8Pbw83bwarai8Pbb83bbaiczfhikdnaoaC9pmbalcdfhlaoczfhraPai9RcL0mekkaoaC6moaimexokaCmva8FTmvkaqaAfhqa8Ecefg8Ecl9hmbkdndndndnawTmbasaYcd4fRbbgociGPlbedrbkaATmdazaYfh8Fazcjdfhhcbh8EaEhaina8FRbbhraahocbhlinaoahalfRbbgqce4cbaqceG9R7arfgr86bbaoadfhoaAalcefgl9hmbkaacefhaa8Fcefh8FahaAfhha8Ecefg8Ecl9hmbxikkaATmeazaYfhaazcjdfhhcbhoceh8EaKh8FinaEaofhlaa8Vbbhrcbhoinala8FaofRbbcwtahaofRbbgqVc;:FiGce4cbaqceG9R7arfgr87bbaladfhlaQaocefgofmbka8FaXfh8FcdhoaacdfhaahaXfhha8EceGhlcbh8EalmbxdkkaATmbaocl4h8EazaYfRbbhqcwhoa3hlinalRbbaotaqVhqalcefhlaocwfgoca9hmbkcbhhaEh8FaKhainazcjdfahfRbbhrcwhoaahlinalRbbaotarVhralaAfhlaocwfgoca9hmbkara8E94aq7hqcbhoa8Fhlinalaqao486bbalcefhlaocwfgoca9hmbka8Fadfh8FaacefhaahcefghaA9hmbkkaEclfhEa3clfh3aYclfgYad6mbkaza8AaAcufad2fadz:jjjjb8AaAaOfhOaihxaimbkc9:hoxdkcbc99aPax9RakSEhoxekc9:hokavcjqf8Kjjjjbaok:bsesu8Jjjjjbc;ae9Rgv8Kjjjjbc9:hodnalaeci9UgrcHf6mbcuhoaiRbbgwc;WeGc;Ge9hmbawcsGgwce0mbavc;abfcFecjez:kjjjb8Aav9cu83iUav9cu83i8Wav9cu83iyav9cu83iaav9cu83iKav9cu83izav9cu83iwav9cu83ibaialfc9WfhDaicefgiarfhqdndnaeci9pmbaqhexekcmcsawceSEhkcbhxcbhmaqhecbhlcbhoindndnaiRbbgrc;Ve0mbavc;abfaoarcu7gPcl4fcsGcitfgwydlhsawydbhzdndnarcsGgwak9pmbavalaPfcsGcdtfydbaxawEhraxawTgHfhxxekdnaeaD9nmbc9:hoxokdndnawcsSmbcehHamawcetfcWfhrxekaecefhrae8SbbgwcFeGhPdndnawcu9mmbarhexekaecvfheaPcFbGhPcrhwdninar8SbbgHcFbGawtaPVhPaHcu9kmearcefhrawcrfgwc8J9hmbxdkkarcefhekcehHaPce4cbaPceG9R7amfhrkarhmkavc;abfaocitfgwarBdbawasBdlavalcdtfarBdbavc;abfaocefcsGcitfgwazBdbawarBdlaocdfhoaHalfhldnadcd9hmbabar87elabas87edabaz87ebabcofhbxdkabarBdwabasBdlabazBdbabcxfhbxekdnarcpe0mbavalaDarcsGfRbbgwcl4gP9RcsGcdtfydbaxcefgsaPEhravalaw9RcsGcdtfydbasaPTgzfgsawcsGgPEhwaPThPdndnadcd9hmbabaw87elabar87edabax87ebcohHxekabawBdwabarBdlabaxBdbcxhHkavalcdtfaxBdbavc;abfaocitfgOarBdbaOaxBdlavalcefglcsGcdtfarBdbavc;abfaocefcsGcitfgOawBdbaOarBdlavalazfglcsGcdtfawBdbavc;abfaocdfcsGcitfgraxBdbarawBdlaocifhoabaHfhbalaPfhlasaPfhxxekdnaeaD9nmbc9:hoxlkaxcbaeRbbgwEgHarc;:eSgrfhsawcsGhOdndnawcl4gAmbascefhzxekashzavalaA9RcsGcdtfydbhskdndnaOmbazcefhxxekazhxavalaw9RcsGcdtfydbhzkdndnarTmbaecefhrxekaecdfhrae8SbegPcFeGhwdnaPcu9kmbaecofhHawcFbGhwcrhedninar8SbbgPcFbGaetawVhwaPcu9kmearcefhraecrfgec8J9hmbkaHhrxekarcefhrkawce4cbawceG9R7amfgmhHkdndnaAcsSmbarhwxekarcefhwar8SbbgecFeGhPdnaecu9kmbarcvfhsaPcFbGhPcrhedninaw8SbbgrcFbGaetaPVhParcu9kmeawcefhwaecrfgec8J9hmbkashwxekawcefhwkaPce4cbaPceG9R7amfgmhskdndnaOcsSmbawhexekawcefheaw8SbbgrcFeGhPdnarcu9kmbawcvfhzaPcFbGhPcrhrdninae8SbbgwcFbGartaPVhPawcu9kmeaecefhearcrfgrc8J9hmbkazhexekaecefhekaPce4cbaPceG9R7amfgmhzkdndnadcd9hmbabaz87elabas87edabaH87ebcohrxekabazBdwabasBdlabaHBdbcxhrkavc;abfaocitfgwasBdbawaHBdlavalcdtfaHBdbavc;abfaocefcsGcitfgwazBdbawasBdlavalcefglcsGcdtfasBdbavc;abfaocdfcsGcitfgwaHBdbawazBdlavalaATaAcsSVfglcsGcdtfazBdbalaOTaOcsSVfhlaocifhoabarfhbkaocsGhoalcsGhlaicefgiaq6mbkkcbc99aeaDSEhokavc;aef8Kjjjjbaok:clevu8Jjjjjbcz9Rhvdnalaecvf9pmbc9:skdnaiRbbc;:eGc;qeSmbcuskav9cb83iwaicefhoaialfc98fhrdnaeTmbdnadcdSmbcbhwindnaoar6mbc9:skaocefhlao8SbbgicFeGhddndnaicu9mmbalhoxekaocvfhoadcFbGhdcrhidninal8SbbgDcFbGaitadVhdaDcu9kmealcefhlaicrfgic8J9hmbxdkkalcefhokabawcdtfadc8Etc8F91adcd47avcwfadceGcdtVglydbfgiBdbalaiBdbawcefgwae9hmbxdkkcbhwindnaoar6mbc9:skaocefhlao8SbbgicFeGhddndnaicu9mmbalhoxekaocvfhoadcFbGhdcrhidninal8SbbgDcFbGaitadVhdaDcu9kmealcefhlaicrfgic8J9hmbxdkkalcefhokabawcetfadc8Etc8F91adcd47avcwfadceGcdtVglydbfgi87ebalaiBdbawcefgwae9hmbkkcbc99aoarSEk:Lvoeue99dud99eud99dndnadcl9hmbaeTmeindndnabcdfgd8Sbb:Yab8Sbbgi:Ygl:l:tabcefgv8Sbbgo:Ygr:l:tgwJbb;:9cawawNJbbbbawawJbbbb9GgDEgq:mgkaqaicb9iEalMgwawNakaqaocb9iEarMgqaqNMM:r:vglNJbbbZJbbb:;aDEMgr:lJbbb9p9DTmbar:Ohixekcjjjj94hikadai86bbdndnaqalNJbbbZJbbb:;aqJbbbb9GEMgq:lJbbb9p9DTmbaq:Ohdxekcjjjj94hdkavad86bbdndnawalNJbbbZJbbb:;awJbbbb9GEMgw:lJbbb9p9DTmbaw:Ohdxekcjjjj94hdkabad86bbabclfhbaecufgembxdkkaeTmbindndnabclfgd8Ueb:Yab8Uebgi:Ygl:l:tabcdfgv8Uebgo:Ygr:l:tgwJb;:FSawawNJbbbbawawJbbbb9GgDEgq:mgkaqaicb9iEalMgwawNakaqaocb9iEarMgqaqNMM:r:vglNJbbbZJbbb:;aDEMgr:lJbbb9p9DTmbar:Ohixekcjjjj94hikadai87ebdndnaqalNJbbbZJbbb:;aqJbbbb9GEMgq:lJbbb9p9DTmbaq:Ohdxekcjjjj94hdkavad87ebdndnawalNJbbbZJbbb:;awJbbbb9GEMgw:lJbbb9p9DTmbaw:Ohdxekcjjjj94hdkabad87ebabcwfhbaecufgembkkk:4ioiue99dud99dud99dnaeTmbcbhiabhlindndnal8Uebgv:YgoJ:ji:1Salcof8UebgrciVgw:Y:vgDNJbbbZJbbb:;avcu9kEMgq:lJbbb9p9DTmbaq:Ohkxekcjjjj94hkkalclf8Uebhvalcdf8UebhxalarcefciGcetfak87ebdndnax:YgqaDNJbbbZJbbb:;axcu9kEMgm:lJbbb9p9DTmbam:Ohxxekcjjjj94hxkabaiarciGgkfcd7cetfax87ebdndnav:YgmaDNJbbbZJbbb:;avcu9kEMgP:lJbbb9p9DTmbaP:Ohvxekcjjjj94hvkalarcufciGcetfav87ebdndnawaw2:ZgPaPMaoaoN:taqaqN:tamamN:tgoJbbbbaoJbbbb9GE:raDNJbbbZMgD:lJbbb9p9DTmbaD:Ohrxekcjjjj94hrkalakcetfar87ebalcwfhlaiclfhiaecufgembkkk9mbdnadcd4ae2gdTmbinababydbgecwtcw91:Yaece91cjjj98Gcjjj;8if::NUdbabclfhbadcufgdmbkkk:Tvirud99eudndnadcl9hmbaeTmeindndnabRbbgiabcefgl8Sbbgvabcdfgo8Sbbgrf9R:YJbbuJabcifgwRbbgdce4adVgDcd4aDVgDcl4aDVgD:Z:vgqNJbbbZMgk:lJbbb9p9DTmbak:Ohxxekcjjjj94hxkaoax86bbdndnaraif:YaqNJbbbZMgk:lJbbb9p9DTmbak:Ohoxekcjjjj94hokalao86bbdndnavaifar9R:YaqNJbbbZMgk:lJbbb9p9DTmbak:Ohixekcjjjj94hikabai86bbdndnaDadcetGadceGV:ZaqNJbbbZMgq:lJbbb9p9DTmbaq:Ohdxekcjjjj94hdkawad86bbabclfhbaecufgembxdkkaeTmbindndnab8Vebgiabcdfgl8Uebgvabclfgo8Uebgrf9R:YJbFu9habcofgw8Vebgdce4adVgDcd4aDVgDcl4aDVgDcw4aDVgD:Z:vgqNJbbbZMgk:lJbbb9p9DTmbak:Ohxxekcjjjj94hxkaoax87ebdndnaraif:YaqNJbbbZMgk:lJbbb9p9DTmbak:Ohoxekcjjjj94hokalao87ebdndnavaifar9R:YaqNJbbbZMgk:lJbbb9p9DTmbak:Ohixekcjjjj94hikabai87ebdndnaDadcetGadceGV:ZaqNJbbbZMgq:lJbbb9p9DTmbaq:Ohdxekcjjjj94hdkawad87ebabcwfhbaecufgembkkk9teiucbcbyd:K:G:cjbgeabcifc98GfgbBd:K:G:cjbdndnabZbcztgd9nmbcuhiabad9RcFFifcz4nbcuSmekaehikaik;LeeeudndnaeabVciGTmbabhixekdndnadcz9pmbabhixekabhiinaiaeydbBdbaiclfaeclfydbBdbaicwfaecwfydbBdbaicxfaecxfydbBdbaeczfheaiczfhiadc9Wfgdcs0mbkkadcl6mbinaiaeydbBdbaeclfheaiclfhiadc98fgdci0mbkkdnadTmbinaiaeRbb86bbaicefhiaecefheadcufgdmbkkabk;aeedudndnabciGTmbabhixekaecFeGc:b:c:ew2hldndnadcz9pmbabhixekabhiinaialBdbaicxfalBdbaicwfalBdbaiclfalBdbaiczfhiadc9Wfgdcs0mbkkadcl6mbinaialBdbaiclfhiadc98fgdci0mbkkdnadTmbinaiae86bbaicefhiadcufgdmbkkabkk83dbcj:Gdk8Kbbbbdbbblbbbwbbbbbbbebbbdbbblbbbwbbbbc:K:Gdkl8W:qbb",e="b9H79TebbbeKl9Gbb9Gvuuuuueu9Giuuub9Geueuixkbbebeeddddilve9Weeeviebeoweuecj:Gdkr;Neqo9TW9T9VV95dbH9F9F939H79T9F9J9H229F9Jt9VV7bb8A9TW79O9V9Wt9F9KW9J9V9KW9wWVtW949c919M9MWVbdY9TW79O9V9Wt9F9KW9J9V9KW69U9KW949c919M9MWVblE9TW79O9V9Wt9F9KW9J9V9KW69U9KW949tWG91W9U9JWbvL9TW79O9V9Wt9F9KW9J9V9KWS9P2tWV9p9JtboK9TW79O9V9Wt9F9KW9J9V9KWS9P2tWV9r919HtbrL9TW79O9V9Wt9F9KW9J9V9KWS9P2tWVT949WbwY9TW79O9V9Wt9F9KW9J9V9KWS9P2tWVJ9V29VVbDl79IV9Rbqq:I9Dklbzik94evu8Jjjjjbcz9Rhbcbheincbhdcbhiinabcwfadfaicjuaead4ceGglE86bbaialfhiadcefgdcw9hmbkaeai86b:q:W:cjbaecitab8Piw83i:q:G:cjbaecefgecjd9hmbkk:SBlEud97dur978Jjjjjbcj;kb9Rgv8Kjjjjbc9:hodnalTmbcuhoaiRbbgrc;WeGc:Ge9hmbarcsGgwce0mbc9:hoalcufadcd4cbawEgDadfgrcKcaawEgqaraq0Egk6mbaialfgxar9RhodnadTgmmbavaoad;8qbbkaicefhPcj;abad9Uc;WFbGcjdadca0EhsdndndnadTmbaoadfhzcbhHinaeaH9nmdaxaP9RaD6miabaHad2fgOavcjdfasaeaH9RaHasfae6EgAaAcsfgoc9WGgCSEhXaPaDfhQaocl4cifcd4hLavcj;cbfaCcetfhKavcj;cbfaCci2fhYavcj;cbfaCfh8AcbhEaoc;ab6h3incbh5dnawTmbaPaEcd4fRbbh5kcbh8Eavcj;cbfh8Findndndndna5a8Ecet4ciGgoc9:fPdebdkaxaQ9RaC6mwdnaCTmbavcj;cbfa8EaC2faQaC;8qbbkaQaAfhQxdkaCTmeavcj;cbfa8EaC2fcbaC;8kbxekaxaQ9RaL6moaoclVcbawEhraQaLfhocbhidna3mbaxao9Rc;Gb6mbcbhlina8FalfhidndndndndndnaQalco4fRbbgqciGarfPDbedibledibkaipxbbbbbbbbbbbbbbbbpklbxlkaiaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaoclffa8JRb:q:W:cjbfhoxikaiaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaocwffa8JRb:q:W:cjbfhoxdkaiaopbbbpklbaoczfhoxekaiaopbbdaoRbbggcitpbi:q:G:cjbagRb:q:W:cjbggpsaoRbeg8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpklbagaocdffa8JRb:q:W:cjbfhokdndndndndndnaqcd4ciGarfPDbedibledibkaiczfpxbbbbbbbbbbbbbbbbpklbxlkaiczfaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaoclffa8JRb:q:W:cjbfhoxikaiczfaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaocwffa8JRb:q:W:cjbfhoxdkaiczfaopbbbpklbaoczfhoxekaiczfaopbbdaoRbbggcitpbi:q:G:cjbagRb:q:W:cjbggpsaoRbeg8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpklbagaocdffa8JRb:q:W:cjbfhokdndndndndndnaqcl4ciGarfPDbedibledibkaicafpxbbbbbbbbbbbbbbbbpklbxlkaicafaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaoclffa8JRb:q:W:cjbfhoxikaicafaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaocwffa8JRb:q:W:cjbfhoxdkaicafaopbbbpklbaoczfhoxekaicafaopbbdaoRbbggcitpbi:q:G:cjbagRb:q:W:cjbggpsaoRbeg8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpklbagaocdffa8JRb:q:W:cjbfhokdndndndndndnaqco4arfPDbedibledibkaic8Wfpxbbbbbbbbbbbbbbbbpklbxlkaic8Wfaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Ngicitpbi:q:G:cjbaiRb:q:W:cjbgipsaap5e9cjF;8;4;W;G;ab9:9cU1:Ngqcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbaiaoclffaqRb:q:W:cjbfhoxikaic8Wfaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Ngicitpbi:q:G:cjbaiRb:q:W:cjbgipsaap5e9cjF;8;4;W;G;ab9:9cU1:Ngqcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbaiaocwffaqRb:q:W:cjbfhoxdkaic8Wfaopbbbpklbaoczfhoxekaic8WfaopbbdaoRbbgicitpbi:q:G:cjbaiRb:q:W:cjbgipsaoRbegqcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpklbaiaocdffaqRb:q:W:cjbfhokalc;abfhialcjefaC0meaihlaxao9Rc;Fb0mbkkdnaiaC9pmbaici4hlinaxao9RcK6mwa8FaifhqdndndndndndnaQaico4fRbbalcoG4ciGarfPDbedibledibkaqpxbbbbbbbbbbbbbbbbpkbbxlkaqaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spkbbagaoclffa8JRb:q:W:cjbfhoxikaqaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spkbbagaocwffa8JRb:q:W:cjbfhoxdkaqaopbbbpkbbaoczfhoxekaqaopbbdaoRbbggcitpbi:q:G:cjbagRb:q:W:cjbggpsaoRbeg8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpkbbagaocdffa8JRb:q:W:cjbfhokalcdfhlaiczfgiaC6mbkkaohQaoTmoka8FaCfh8Fa8Ecefg8Ecl9hmbkdndndndnawTmbazaEcd4fRbbglciGPlbedwbkaCTmdaXaEfhlavaEfpbdbh8Kcbhoinalavcj;cbfaofpblbg8La8Aaofpblbg8MpmbzeHdOiAlCvXoQrLg8NaKaofpblbgyaYaofpblbg8PpmbzeHdOiAlCvXoQrLgIpmbezHdiOAlvCXorQLgacep9Taapxeeeeeeeeeeeeeeeeghp9op9Hp9rgaa8Kp9Ug8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp9Ug8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp9Ug8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp9Ug8Kp9Abbbaladfgla8Ka8NaIpmwDKYqk8AExm35Ps8E8Fgacep9Taaahp9op9Hp9rgap9Ug8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp9Ug8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp9Ug8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp9Ug8Kp9Abbbaladfgla8Ka8La8MpmwKDYq8AkEx3m5P8Es8Fg8Laya8PpmwKDYq8AkEx3m5P8Es8Fg8MpmbezHdiOAlvCXorQLgacep9Taaahp9op9Hp9rgap9Ug8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp9Ug8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp9Ug8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp9Ug8Kp9Abbbaladfgla8Ka8La8MpmwDKYqk8AExm35Ps8E8Fgacep9Taaahp9op9Hp9rgap9Ughp9Abbbaladfglahaaaapmlvorlvorlvorlvorp9Ughp9AbbbaladfglahaaaapmwDqkwDqkwDqkwDqkp9Ughp9AbbbaladfglahaaaapmxmPsxmPsxmPsxmPsp9Ug8Kp9AbbbaladfhlaoczfgoaC6mbxikkaCTmeaXaEfhlavaEfpbdbh8Kcbhoinalavcj;cbfaofpblbg8La8Aaofpblbg8MpmbzeHdOiAlCvXoQrLg8NaKaofpblbgyaYaofpblbg8PpmbzeHdOiAlCvXoQrLgIpmbezHdiOAlvCXorQLgacep:neaapxebebebebebebebebghp9op:bep9rgaa8Kp:oeg8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp:oeg8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp:oeg8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp:oeg8Kp9Abbbaladfgla8Ka8NaIpmwDKYqk8AExm35Ps8E8Fgacep:neaaahp9op:bep9rgap:oeg8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp:oeg8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp:oeg8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp:oeg8Kp9Abbbaladfgla8Ka8La8MpmwKDYq8AkEx3m5P8Es8Fg8Laya8PpmwKDYq8AkEx3m5P8Es8Fg8MpmbezHdiOAlvCXorQLgacep:neaaahp9op:bep9rgap:oeg8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp:oeg8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp:oeg8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp:oeg8Kp9Abbbaladfgla8Ka8La8MpmwDKYqk8AExm35Ps8E8Fgacep:neaaahp9op:bep9rgap:oeghp9Abbbaladfglahaaaapmlvorlvorlvorlvorp:oeghp9AbbbaladfglahaaaapmwDqkwDqkwDqkwDqkp:oeghp9AbbbaladfglahaaaapmxmPsxmPsxmPsxmPsp:oeg8Kp9AbbbaladfhlaoczfgoaC6mbxdkkaCTmbaXaEfhrcbhocbalcl4gl9Rc8FGhiavaEfpbdbhhinaravcj;cbfaofpblbg8Ka8Aaofpblbg8LpmbzeHdOiAlCvXoQrLg8MaKaofpblbg8NaYaofpblbgypmbzeHdOiAlCvXoQrLg8PpmbezHdiOAlvCXorQLgaaip:Reaaalp:Tep9qgaahp9rghp9Abbbaradfgrahaaaapmlvorlvorlvorlvorp9rghp9AbbbaradfgrahaaaapmwDqkwDqkwDqkwDqkp9rghp9AbbbaradfgrahaaaapmxmPsxmPsxmPsxmPsp9rghp9Abbbaradfgraha8Ma8PpmwDKYqk8AExm35Ps8E8Fgaaip:Reaaalp:Tep9qgap9rghp9Abbbaradfgrahaaaapmlvorlvorlvorlvorp9rghp9AbbbaradfgrahaaaapmwDqkwDqkwDqkwDqkp9rghp9AbbbaradfgrahaaaapmxmPsxmPsxmPsxmPsp9rghp9Abbbaradfgraha8Ka8LpmwKDYq8AkEx3m5P8Es8Fg8Ka8NaypmwKDYq8AkEx3m5P8Es8Fg8LpmbezHdiOAlvCXorQLgaaip:Reaaalp:Tep9qgap9rghp9Abbbaradfgrahaaaapmlvorlvorlvorlvorp9rghp9AbbbaradfgrahaaaapmwDqkwDqkwDqkwDqkp9rghp9AbbbaradfgrahaaaapmxmPsxmPsxmPsxmPsp9rghp9Abbbaradfgraha8Ka8LpmwDKYqk8AExm35Ps8E8Fgaaip:Reaaalp:Tep9qgap9rghp9Abbbaradfgrahaaaapmlvorlvorlvorlvorp9rghp9AbbbaradfgrahaaaapmwDqkwDqkwDqkwDqkp9rghp9AbbbaradfgrahaaaapmxmPsxmPsxmPsxmPsp9rghp9AbbbaradfhraoczfgoaC6mbkkaEclfgEad6mbkdnaXavcjdf9hmbaAad2goTmbaOavcjdfao;8qbbkdnammbavaXaAcufad2fad;8qbbkaAaHfhHc9:hoaQhPaQmbxlkkaeTmbaDalfhrcbhocuhlinaralaD9RglfaD6mdasaeao9Raoasfae6Eaofgoae6mbkaial9RhPkcbc99axaP9RakSEhoxekc9:hokavcj;kbf8Kjjjjbaokwbz:bjjjbkpPesu8Jjjjjbc;ae9Rgv8Kjjjjbc9:hodnalaeci9UgrcHf6mbcuhoaiRbbgwc;WeGc;Ge9hmbawcsGgwce0mbavc;abfcFecje;8kbav9cu83iUav9cu83i8Wav9cu83iyav9cu83iaav9cu83iKav9cu83izav9cu83iwav9cu83ibaialfc9WfhDaicefgiarfhqdndnaeci9pmbaqhexekcmcsawceSEhkcbhxcbhmaqhecbhlcbhoindndnaiRbbgrc;Ve0mbavc;abfaoarcu7gPcl4fcsGcitfgwydlhsawydbhzdndnarcsGgwak9pmbavalaPfcsGcdtfydbaxawEhraxawTgHfhxxekdnaeaD9nmbc9:hoxokdndnawcsSmbcehHamawcetfcWfhrxekaecefhrae8SbbgwcFeGhPdndnawcu9mmbarhexekaecvfheaPcFbGhPcrhwdninar8SbbgHcFbGawtaPVhPaHcu9kmearcefhrawcrfgwc8J9hmbxdkkarcefhekcehHaPce4cbaPceG9R7amfhrkarhmkavc;abfaocitfgwarBdbawasBdlavalcdtfarBdbavc;abfaocefcsGcitfgwazBdbawarBdlaocdfhoaHalfhldnadcd9hmbabar87elabas87edabaz87ebabcofhbxdkabarBdwabasBdlabazBdbabcxfhbxekdnarcpe0mbavalaDarcsGfRbbgwcl4gP9RcsGcdtfydbaxcefgsaPEhravalaw9RcsGcdtfydbasaPTgzfgsawcsGgPEhwaPThPdndnadcd9hmbabaw87elabar87edabax87ebcohHxekabawBdwabarBdlabaxBdbcxhHkavalcdtfaxBdbavc;abfaocitfgOarBdbaOaxBdlavalcefglcsGcdtfarBdbavc;abfaocefcsGcitfgOawBdbaOarBdlavalazfglcsGcdtfawBdbavc;abfaocdfcsGcitfgraxBdbarawBdlaocifhoabaHfhbalaPfhlasaPfhxxekdnaeaD9nmbc9:hoxlkaxcbaeRbbgwEgHarc;:eSgrfhsawcsGhOdndnawcl4gAmbascefhzxekashzavalaA9RcsGcdtfydbhskdndnaOmbazcefhxxekazhxavalaw9RcsGcdtfydbhzkdndnarTmbaecefhrxekaecdfhrae8SbegPcFeGhwdnaPcu9kmbaecofhHawcFbGhwcrhedninar8SbbgPcFbGaetawVhwaPcu9kmearcefhraecrfgec8J9hmbkaHhrxekarcefhrkawce4cbawceG9R7amfgmhHkdndnaAcsSmbarhwxekarcefhwar8SbbgecFeGhPdnaecu9kmbarcvfhsaPcFbGhPcrhedninaw8SbbgrcFbGaetaPVhParcu9kmeawcefhwaecrfgec8J9hmbkashwxekawcefhwkaPce4cbaPceG9R7amfgmhskdndnaOcsSmbawhexekawcefheaw8SbbgrcFeGhPdnarcu9kmbawcvfhzaPcFbGhPcrhrdninae8SbbgwcFbGartaPVhPawcu9kmeaecefhearcrfgrc8J9hmbkazhexekaecefhekaPce4cbaPceG9R7amfgmhzkdndnadcd9hmbabaz87elabas87edabaH87ebcohrxekabazBdwabasBdlabaHBdbcxhrkavc;abfaocitfgwasBdbawaHBdlavalcdtfaHBdbavc;abfaocefcsGcitfgwazBdbawasBdlavalcefglcsGcdtfasBdbavc;abfaocdfcsGcitfgwaHBdbawazBdlavalaATaAcsSVfglcsGcdtfazBdbalaOTaOcsSVfhlaocifhoabarfhbkaocsGhoalcsGhlaicefgiaq6mbkkcbc99aeaDSEhokavc;aef8Kjjjjbaok:clevu8Jjjjjbcz9Rhvdnalaecvf9pmbc9:skdnaiRbbc;:eGc;qeSmbcuskav9cb83iwaicefhoaialfc98fhrdnaeTmbdnadcdSmbcbhwindnaoar6mbc9:skaocefhlao8SbbgicFeGhddndnaicu9mmbalhoxekaocvfhoadcFbGhdcrhidninal8SbbgDcFbGaitadVhdaDcu9kmealcefhlaicrfgic8J9hmbxdkkalcefhokabawcdtfadc8Etc8F91adcd47avcwfadceGcdtVglydbfgiBdbalaiBdbawcefgwae9hmbxdkkcbhwindnaoar6mbc9:skaocefhlao8SbbgicFeGhddndnaicu9mmbalhoxekaocvfhoadcFbGhdcrhidninal8SbbgDcFbGaitadVhdaDcu9kmealcefhlaicrfgic8J9hmbxdkkalcefhokabawcetfadc8Etc8F91adcd47avcwfadceGcdtVglydbfgi87ebalaiBdbawcefgwae9hmbkkcbc99aoarSEk;Toio97eue97aec98Ghedndnadcl9hmbaeTmecbhdinababpbbbgicKp:RecKp:Sep;6eglaicwp:RecKp:Sep;6ealp;Geaiczp:RecKp:Sep;6egvp;Gep;Kep;Legopxbbbbbbbbbbbbbbbbp:2egralpxbbbjbbbjbbbjbbbjgwp9op9rp;Keglpxbb;:9cbb;:9cbb;:9cbb;:9calalp;Meaoaop;Meavaravawp9op9rp;Keglalp;Mep;Kep;Kep;Jep;Negvp;Mepxbbn0bbn0bbn0bbn0grp;KepxFbbbFbbbFbbbFbbbp9oaipxbbbFbbbFbbbFbbbFp9op9qalavp;Mearp;Kecwp:RepxbFbbbFbbbFbbbFbbp9op9qaoavp;Mearp;Keczp:RepxbbFbbbFbbbFbbbFbp9op9qpkbbabczfhbadclfgdae6mbxdkkaeTmbcbhdinabczfgDaDpbbbgipxbbbbbbFFbbbbbbFFgwp9oabpbbbgoaipmbediwDqkzHOAKY8AEgvczp:Reczp:Sep;6eglaoaipmlvorxmPsCXQL358E8FpxFubbFubbFubbFubbp9op;6eavczp:Sep;6egvp;Gealp;Gep;Kep;Legipxbbbbbbbbbbbbbbbbp:2egralpxbbbjbbbjbbbjbbbjgqp9op9rp;Keglpxb;:FSb;:FSb;:FSb;:FSalalp;Meaiaip;Meavaravaqp9op9rp;Keglalp;Mep;Kep;Kep;Jep;Negvp;Mepxbbn0bbn0bbn0bbn0grp;KepxFFbbFFbbFFbbFFbbp9oaiavp;Mearp;Keczp:Rep9qgialavp;Mearp;KepxFFbbFFbbFFbbFFbbp9oglpmwDKYqk8AExm35Ps8E8Fp9qpkbbabaoawp9oaialpmbezHdiOAlvCXorQLp9qpkbbabcafhbadclfgdae6mbkkk;2ileue97euo97dnaec98GgiTmbcbheinabcKfpx:ji:1S:ji:1S:ji:1S:ji:1SabpbbbglabczfgvpbbbgopmlvorxmPsCXQL358E8Fgrczp:Segwpxibbbibbbibbbibbbp9qp;6egDp;NegqaDaDp;MegDaDp;KealaopmbediwDqkzHOAKY8AEgDczp:Reczp:Sep;6eglalp;MeaDczp:Sep;6egoaop;Mearczp:Reczp:Sep;6egrarp;Mep;Kep;Kep;Lepxbbbbbbbbbbbbbbbbp:4ep;Jep;Mepxbbn0bbn0bbn0bbn0gDp;KepxFFbbFFbbFFbbFFbbgkp9oaqaop;MeaDp;Keczp:Rep9qgoaqalp;MeaDp;Keakp9oaqarp;MeaDp;Keczp:Rep9qgDpmwDKYqk8AExm35Ps8E8Fglp5eawclp:RegqpEi:T:j83ibavalp5baqpEd:T:j83ibabcwfaoaDpmbezHdiOAlvCXorQLgDp5eaqpEe:T:j83ibabaDp5baqpEb:T:j83ibabcafhbaeclfgeai6mbkkkuee97dnadcd4ae2c98GgeTmbcbhdinababpbbbgicwp:Recwp:Sep;6eaicep:SepxbbjFbbjFbbjFbbjFp9opxbbjZbbjZbbjZbbjZp:Uep;Mepkbbabczfhbadclfgdae6mbkkk:Sodw97euaec98Ghedndnadcl9hmbaeTmecbhdinabpxbbuJbbuJbbuJbbuJabpbbbgicKp:TeglaicYp:Tep9qgvcdp:Teavp9qgvclp:Teavp9qgop;6ep;Negvaicwp:RecKp:SegraipxFbbbFbbbFbbbFbbbgwp9ogDp:Uep;6ep;Mepxbbn0bbn0bbn0bbn0gqp;Kecwp:RepxbFbbbFbbbFbbbFbbp9oavaDarp:Xeaiczp:RecKp:Segip:Uep;6ep;Meaqp;Keawp9op9qavaDaraip:Uep:Xep;6ep;Meaqp;Keczp:RepxbbFbbbFbbbFbbbFbp9op9qavaoalcep:Rep9oalpxebbbebbbebbbebbbp9op9qp;6ep;Meaqp;KecKp:Rep9qpkbbabczfhbadclfgdae6mbxdkkaeTmbcbhdinabczfgkpxbFu9hbFu9hbFu9hbFu9habpbbbglakpbbbgrpmlvorxmPsCXQL358E8Fgvczp:TegqavcHp:Tep9qgicdp:Teaip9qgiclp:Teaip9qgicwp:Teaip9qgop;6ep;NegialarpmbediwDqkzHOAKY8AEgDpxFFbbFFbbFFbbFFbbglp9ograDczp:Segwp:Ueavczp:Reczp:SegDp:Xep;6ep;Mepxbbn0bbn0bbn0bbn0gvp;Kealp9oaiarawaDp:Uep:Xep;6ep;Meavp;Keczp:Rep9qgwaiaoaqcep:Rep9oaqpxebbbebbbebbbebbbp9op9qp;6ep;Meavp;Keczp:ReaiaDarp:Uep;6ep;Meavp;Kealp9op9qgipmwDKYqk8AExm35Ps8E8FpkbbabawaipmbezHdiOAlvCXorQLpkbbabcafhbadclfgdae6mbkkk9teiucbcbydj:G:cjbgeabcifc98GfgbBdj:G:cjbdndnabZbcztgd9nmbcuhiabad9RcFFifcz4nbcuSmekaehikaikkxebcj:Gdklz:zbb",t=new Uint8Array([0,97,115,109,1,0,0,0,1,4,1,96,0,0,3,3,2,0,0,5,3,1,0,1,12,1,0,10,22,2,12,0,65,0,65,0,65,0,252,10,0,0,11,7,0,65,0,253,15,26,11]),i=new Uint8Array([32,0,65,2,1,106,34,33,3,128,11,4,13,64,6,253,10,7,15,116,127,5,8,12,40,16,19,54,20,9,27,255,113,17,42,67,24,23,146,148,18,14,22,45,70,69,56,114,101,21,25,63,75,136,108,28,118,29,73,115]);if(typeof WebAssembly!="object")return{supported:!1};var n=WebAssembly.validate(t)?o(e):o(a),r,s=WebAssembly.instantiate(n,{}).then(function(v){r=v.instance,r.exports.__wasm_call_ctors()});function o(v){for(var g=new Uint8Array(v.length),b=0;b<v.length;++b){var y=v.charCodeAt(b);g[b]=y>96?y-97:y>64?y-39:y+4}for(var w=0,b=0;b<v.length;++b)g[w++]=g[b]<60?i[g[b]]:(g[b]-60)*64+g[++b];return g.buffer.slice(0,w)}function l(v,g,b,y,w,A,D){var z=v.exports.sbrk,F=y+3&-4,O=z(F*w),G=z(A.length),B=new Uint8Array(v.exports.memory.buffer);B.set(A,G);var Z=g(O,y,w,G,A.length);if(Z==0&&D&&D(O,F,w),b.set(B.subarray(O,O+y*w)),z(O-z(0)),Z!=0)throw new Error("Malformed buffer data: "+Z)}var c={NONE:"",OCTAHEDRAL:"meshopt_decodeFilterOct",QUATERNION:"meshopt_decodeFilterQuat",EXPONENTIAL:"meshopt_decodeFilterExp",COLOR:"meshopt_decodeFilterColor"},h={ATTRIBUTES:"meshopt_decodeVertexBuffer",TRIANGLES:"meshopt_decodeIndexBuffer",INDICES:"meshopt_decodeIndexSequence"},u=[],d=0;function p(v){var g={object:new Worker(v),pending:0,requests:{}};return g.object.onmessage=function(b){var y=b.data;g.pending-=y.count,g.requests[y.id][y.action](y.value),delete g.requests[y.id]},g}function m(v){for(var g="self.ready = WebAssembly.instantiate(new Uint8Array(["+new Uint8Array(n)+"]), {}).then(function(result) { result.instance.exports.__wasm_call_ctors(); return result.instance; });self.onmessage = "+f.name+";"+l.toString()+f.toString(),b=new Blob([g],{type:"text/javascript"}),y=URL.createObjectURL(b),w=u.length;w<v;++w)u[w]=p(y);for(var w=v;w<u.length;++w)u[w].object.postMessage({});u.length=v,URL.revokeObjectURL(y)}function x(v,g,b,y,w){for(var A=u[0],D=1;D<u.length;++D)u[D].pending<A.pending&&(A=u[D]);return new Promise(function(z,F){var O=new Uint8Array(b),G=++d;A.pending+=v,A.requests[G]={resolve:z,reject:F},A.object.postMessage({id:G,count:v,size:g,source:O,mode:y,filter:w},[O.buffer])})}function f(v){var g=v.data;self.ready.then(function(b){if(!g.id)return self.close();try{var y=new Uint8Array(g.count*g.size);l(b,b.exports[g.mode],y,g.count,g.size,g.source,b.exports[g.filter]),self.postMessage({id:g.id,count:g.count,action:"resolve",value:y},[y.buffer])}catch(w){self.postMessage({id:g.id,count:g.count,action:"reject",value:w})}})}return{ready:s,supported:!0,useWorkers:function(v){m(v)},decodeVertexBuffer:function(v,g,b,y,w){l(r,r.exports.meshopt_decodeVertexBuffer,v,g,b,y,r.exports[c[w]])},decodeIndexBuffer:function(v,g,b,y){l(r,r.exports.meshopt_decodeIndexBuffer,v,g,b,y)},decodeIndexSequence:function(v,g,b,y){l(r,r.exports.meshopt_decodeIndexSequence,v,g,b,y)},decodeGltfBuffer:function(v,g,b,y,w,A){l(r,r.exports[h[w]],v,g,b,y,r.exports[c[A]])},decodeGltfBufferAsync:function(v,g,b,y,w){return u.length>0?x(v,g,b,h[y],c[w]):s.then(function(){var A=new Uint8Array(v*g);return l(r,r.exports[h[y]],A,v,g,b,r.exports[c[w]]),A})}}})();var Od=.32,Bd=[1.38,-1.32],Gd=.79,ss=null,Fd=null;function Rh(a){return Fd||=(async()=>{let e;for(let o=0;!e;o++)try{let l=await fetch(a+"araba.bin");if(!l.ok)throw 0;e=await l.arrayBuffer()}catch{if(o>3)throw Fd=null,new Error("Araba açılamadı");await new Promise(c=>setTimeout(c,250))}await rs.ready;let t=new DataView(e).getUint32(0,!0),i=JSON.parse(new TextDecoder().decode(new Uint8Array(e,4,t))),n=4+t,r=[{},{},{}],s=([o,l])=>new Uint8Array(e,n+o,l);for(let o of i.parca){let l=new Uint8Array(o.n*8),c=new Uint8Array(o.n*4),h=new Uint8Array(o.i*o.b);rs.decodeVertexBuffer(l,o.n,8,s(o.v)),rs.decodeVertexBuffer(c,o.n,4,s(o.nn)),rs.decodeIndexBuffer(h,o.i,o.b,s(o.ix));let u=new Int16Array(l.buffer),d=new Float32Array(o.n*3),p=o.g[1]==="_",m=new at;for(let x=0;x<o.n;x++)d[x*3]=u[x*4]/32767*2.6-(p?Gd:0),d[x*3+1]=u[x*4+1]/32767*2.6-(p?Od:0),d[x*3+2]=u[x*4+2]/32767*2.6-(p?Bd[0]:0);m.setAttribute("position",new Tt(d,3)),m.setAttribute("normal",new ia(new Qa(new Int8Array(c.buffer),4),3,0,!0)),m.setIndex(new Tt(o.b===2?new Uint16Array(h.buffer):new Uint32Array(h.buffer),1)),m.computeBoundingSphere(),r[o.L][o.g]=m}ss=r})()}var Ch=()=>ss==null?void 0:ss[2].kabin,Vd="34 YLD 210",Eh=null,Ah={};function Ph(a){a&&(Vd=a)}var Hd=(a,e)=>{let t=document.createElement("canvas");return t.width=a,t.height=e,t.getContext("2d")};function wg(a){if(Ah[a])return Ah[a];let e=Hd(512,112);e.fillStyle="#f4f6f8",e.beginPath(),e.roundRect(0,0,512,112,12),e.fill(),e.strokeStyle="#11151a",e.lineWidth=5,e.beginPath(),e.roundRect(3,3,506,106,10),e.stroke(),e.fillStyle="#1746b8",e.fillRect(6,6,46,100),e.fillStyle="#fff",e.font="700 26px Arial",e.textAlign="center",e.fillText("TR",29,96),e.fillStyle="#11151a",e.textBaseline="middle";let t=88;do e.font=`700 ${t}px Arial`;while(e.measureText(a).width>430&&t-- >30);e.fillText(a,282,60);let i=new Si(e.canvas);return i.colorSpace=Ft,i.anisotropy=8,Ah[a]=i}function Eg(){if(Eh)return Eh;let a=(i,n,r,s)=>new Ve({color:i,metalness:n,roughness:r,...s}),e=Hd(128,256),t=e.createRadialGradient(64,64,4,64,64,62);return t.addColorStop(0,"rgba(0,0,0,.92)"),t.addColorStop(.6,"rgba(0,0,0,.72)"),t.addColorStop(1,"rgba(0,0,0,0)"),e.scale(1,2),e.fillStyle=t,e.fillRect(0,0,128,128),Eh={krom:a(13225683,.95,.16,{envMapIntensity:1.2}),siyah:a(723982,.1,.42),izgara:a(2237995,.7,.34),ic:a(1513499,0,.9),ayna:a(10465472,1,.04),stopic:a(9046542,.2,.25),sinyal:a(13129996,.1,.4),t_jant:a(12172996,.85,.26,{envMapIntensity:1.35}),t_lastik:a(1250326,0,.84),t_disk:a(7238262,.8,.42),golge:new ft({map:new Si(e.canvas),transparent:!0,depthWrite:!1,opacity:.8}),gg:new _t(2.55,5.7).rotateX(-Math.PI/2),pg:new _t(.52,.114),pk:new lt(.55,.14,.02),ka:a(789775,0,.6)}}function Bn(a,e={}){let t=Eg(),i=e.sade?1:0,n=ss[i],r=new vt,s=new vt,o=e.lamp??1,l=new he(a),c=l.getHSL({}).l>.7,h=new es({color:a,metalness:c?.05:.45,roughness:c?.32:.36,clearcoat:1,clearcoatRoughness:.03,envMapIntensity:1.12,side:wt}),u=new es({color:329481,metalness:0,roughness:.03,transparent:!0,opacity:e.sade?.93:.74,envMapIntensity:1.7,clearcoat:1,clearcoatRoughness:.02,side:wt,depthWrite:!1}),d=new Ve({color:10226192,metalness:0,roughness:.1,transparent:!0,opacity:.88,emissive:16717074,side:wt}),p=new Ve({color:15134197,metalness:.6,roughness:.12,emissive:14674687,emissiveIntensity:.6+o*2.6}),m={...t,boya:h,cam:u,stop:d,far:p},x=[];for(let w in n)if(w[1]!=="_"){let A=new Ue(n[w],m[w]);A.castShadow=w==="boya"||w==="cam",w==="cam"&&(A.renderOrder=3),(w==="cam"||w==="ic")&&x.push(A),s.add(A)}let f=new Ve({map:wg(e.ben?Vd:"34 TR 2210"),roughness:.5,metalness:0});for(let[w,A,D,z]of[[.385,2.335,0,-.03],[.8,-2.262,Math.PI,.13]]){let F=new vt,O=new Ue(t.pg,f),G=new Ue(t.pk,t.ka);O.position.z=.0115,F.add(O,G),F.position.set(0,w,A),F.rotation.order="YXZ",F.rotation.y=D,F.rotation.x=z,s.add(F)}r.add(s);let v=[];for(let w of Bd)for(let A of[1,-1]){let D=new vt,z=new vt,F=new vt;for(let O of["t_lastik","t_jant","t_disk"])n[O]&&F.add(new Ue(n[O],t[O]));A<0&&(F.rotation.y=Math.PI),z.add(F),D.add(z),D.position.set(Gd*A,Od,w),r.add(D),v.push({w:D,s:z,f:w>0})}let g=new Ue(t.gg,t.golge);g.position.y=.014,g.renderOrder=2,r.add(g);let b=0,y=.25+o*.9;return d.emissiveIntensity=y,r.userData={mat:h,dis:x,tilt:s,wheels:v,far:{taban:p.emissiveIntensity,m:p},u:{brake:{get value(){return b},set value(w){w!==b&&(b=w,d.emissiveIntensity=w?5.5:y)}}}},r}var os=new R;function Ri(a,e,t,i,n,r){let s=2*Math.PI*n/4,o=Math.max(r-2*n,0),l=Math.PI/4;os.copy(e),os[i]=0,os.normalize();let c=.5*s/(s+o),h=1-os.angleTo(a)/l;return Math.sign(os[t])===1?h*c:o/(s+o)+c+c*(1-h)}var en=class extends lt{constructor(e=1,t=1,i=1,n=2,r=.1){if(n=n*2+1,r=Math.min(e/2,t/2,i/2,r),super(1,1,1,n,n,n),n===1)return;let s=this.toNonIndexed();this.index=null,this.attributes.position=s.attributes.position,this.attributes.normal=s.attributes.normal,this.attributes.uv=s.attributes.uv;let o=new R,l=new R,c=new R(e,t,i).divideScalar(2).subScalar(r),h=this.attributes.position.array,u=this.attributes.normal.array,d=this.attributes.uv.array,p=h.length/6,m=new R,x=.5/n;for(let f=0,v=0;f<h.length;f+=3,v+=2)switch(o.fromArray(h,f),l.copy(o),l.x-=Math.sign(l.x)*x,l.y-=Math.sign(l.y)*x,l.z-=Math.sign(l.z)*x,l.normalize(),h[f+0]=c.x*Math.sign(o.x)+l.x*r,h[f+1]=c.y*Math.sign(o.y)+l.y*r,h[f+2]=c.z*Math.sign(o.z)+l.z*r,u[f+0]=l.x,u[f+1]=l.y,u[f+2]=l.z,Math.floor(f/p)){case 0:m.set(1,0,0),d[v+0]=Ri(m,l,"z","y",r,i),d[v+1]=1-Ri(m,l,"y","z",r,t);break;case 1:m.set(-1,0,0),d[v+0]=1-Ri(m,l,"z","y",r,i),d[v+1]=1-Ri(m,l,"y","z",r,t);break;case 2:m.set(0,1,0),d[v+0]=1-Ri(m,l,"x","z",r,e),d[v+1]=Ri(m,l,"z","x",r,i);break;case 3:m.set(0,-1,0),d[v+0]=1-Ri(m,l,"x","z",r,e),d[v+1]=1-Ri(m,l,"z","x",r,i);break;case 4:m.set(0,0,1),d[v+0]=1-Ri(m,l,"x","y",r,e),d[v+1]=1-Ri(m,l,"y","x",r,t);break;case 5:m.set(0,0,-1),d[v+0]=Ri(m,l,"x","y",r,e),d[v+1]=1-Ri(m,l,"y","x",r,t);break}}};var or=[.365,1.185,-.12],ls=(a,e)=>{let t=document.createElement("canvas");return t.width=a,t.height=e,t.getContext("2d")},tn=(a,e)=>`${a} ${e}px Roboto,"Segoe UI",sans-serif`;function Ag(){let e=ls(128,128),t=e.createImageData(128,128),i=new Float32Array(16384),n=o=>{let l=Math.sin(o*127.1+3.7)*43758.5453;return l-Math.floor(l)},r=[];for(let o=0;o<420;o++)r.push([n(o)*128,n(o+999)*128]);for(let o=0;o<128;o++)for(let l=0;l<128;l++){let c=99,h=99;for(let u of r){let d=Math.abs(u[0]-l),p=Math.abs(u[1]-o);d=Math.min(d,128-d),p=Math.min(p,128-p);let m=Math.hypot(d,p);m<c?(h=c,c=m):m<h&&(h=m)}i[o*128+l]=Math.min(1,(h-c)*.55)}for(let o=0;o<128;o++)for(let l=0;l<128;l++){let c=(m,x)=>i[(x+128)%128*128+(m+128)%128],h=(c(l-1,o)-c(l+1,o))*.5,u=(c(l,o-1)-c(l,o+1))*.5,d=Math.hypot(h,u,1),p=(o*128+l)*4;t.data[p]=127+h/d*127,t.data[p+1]=127+u/d*127,t.data[p+2]=127+127/d,t.data[p+3]=255}e.putImageData(t,0,0);let s=new Si(e.canvas);return s.wrapS=s.wrapT=yn,s.anisotropy=4,s}function Vo(a,e,t,i=.05,n=28,r=1){let s=[],o=[],l=[],c=a.length,h=0,u=a.map((p,m)=>m?h+=Math.hypot(p[0]-a[m-1][0],p[1]-a[m-1][1]):0);for(let p=0;p<=n;p++){let m=e+(t-e)*p/n,x=i*(m*m)/.55;a.forEach(([f,v],g)=>{s.push(m,v,f-x),o.push(m*9,u[g]*9)})}for(let p=0;p<n;p++)for(let m=0;m<c-1;m++){let x=p*c+m,f=x+c;l.push(x,x+1,f,f,x+1,f+1)}let d=new at;return d.setAttribute("position",new De(s,3)),d.setAttribute("uv",new De(o,2)),d.setIndex(l),r?(d.computeVertexNormals(),d):d.toNonIndexed()}var kh=(a,e=.02)=>{let t=[];return a.forEach((i,n)=>{if(!n||n===a.length-1){t.push(i);return}let r=a[n-1],s=a[n+1],o=Math.hypot(r[0]-i[0],r[1]-i[1]),l=Math.hypot(s[0]-i[0],s[1]-i[1]),c=Math.min(e,o/2.05,l/2.05),h=[i[0]+(r[0]-i[0])*c/o,i[1]+(r[1]-i[1])*c/o],u=[i[0]+(s[0]-i[0])*c/l,i[1]+(s[1]-i[1])*c/l];for(let d=0;d<=4;d++){let p=d/4;t.push([0,1].map(m=>h[m]*(1-p)*(1-p)+2*i[m]*p*(1-p)+u[m]*p*p))}}),t};function qd(a,e,t,i=""){let n=new vt,r=Ag(),s=(M,T,_,k)=>new Ve({color:M,metalness:T,roughness:_,side:wt,...k}),o=e?.8:.62,l={ped:s(1645085,0,.82,{normalMap:r,normalScale:new fe(.55,.55),envMapIntensity:o}),alt:s(2303016,0,.78,{normalMap:r,normalScale:new fe(.5,.5),envMapIntensity:o}),piyano:s(329223,.1,.09,{envMapIntensity:.9}),krom:s(11844288,.95,.3,{envMapIntensity:.9}),koyu:s(723981,0,.7,{envMapIntensity:o}),deri:s(1250327,0,.56,{normalMap:r,normalScale:new fe(.5,.5),envMapIntensity:.8})},c=(M,T,_=0,k=0,C=0,Y=n)=>{let L=new Ue(M,T);return L.position.set(_,k,C),Y.add(L),L},h=a.clone(),u=h.attributes.position,d=new Float32Array(u.count*3);for(let M=0;M<u.count;M++){let T=u.getY(M),_=u.getZ(M),k=_>-.55||T>1.3?gi.smoothstep(T,.985,1.03):0,C=[.018,.019,.021],Y=[.4,.39,.37];for(let L=0;L<3;L++)d[M*3+L]=C[L]+(Y[L]-C[L])*k}h.setAttribute("color",new Tt(d,3));let p=new Ve({vertexColors:!0,roughness:.92,envMapIntensity:o*.5,side:wt}),m={value:t.clone().lerp(new he(1,1,1),.35).multiplyScalar(e?.17:.3)};p.onBeforeCompile=M=>{M.uniforms.isik=m,M.fragmentShader=M.fragmentShader.replace("uniform vec3 diffuse;","uniform vec3 diffuse,isik;").replace("#include <emissivemap_fragment>",`#include <emissivemap_fragment>
totalEmissiveRadiance+=vColor.rgb*isik;`)},c(h,p),c(Vo(kh([[1.34,.972],[1.2,.974],[.98,.972],[.76,.962],[.7,.945],[.695,.925],[.735,.915]],.03),-.76,.76),l.ped),c(Vo(kh([[.735,.916],[.728,.898],[.724,.872],[.73,.866]],.006),-.76,.76),l.piyano),c(Vo([[.7245,.8745],[.7195,.8715],[.7235,.8685]],-.76,.76),l.krom),c(Vo(kh([[.735,.867],[.675,.855],[.655,.82],[.67,.74],[.74,.62],[.86,.52]],.035),-.76,.76),l.alt);let x=new Co({color:9146520,dashSize:.007,gapSize:.004});{let M=[];for(let _=0;_<=60;_++){let k=-.75+1.5*_/60;M.push(new R(k,.9495,.6985-.05*k*k/.55))}let T=new Xr(new at().setFromPoints(M),x);T.computeLineDistances(),n.add(T)}for(let M of[.66,-.66]){let T=new vt;T.position.set(M,.885,.668),T.rotation.y=M>0?.1:-.1,n.add(T),c(new en(.105,.078,.05,3,.016),l.krom,0,0,.004,T),c(new en(.094,.067,.05,3,.012),l.koyu,0,0,-.001,T);for(let _=-2;_<3;_++)c(new lt(.086,.0035,.02),l.piyano,0,_*.0125,-.024,T).rotation.x=.35}for(let M of[.055,-.115]){c(new en(.142,.034,.03,3,.01),l.krom,M,.846,.668),c(new en(.134,.027,.03,3,.008),l.koyu,M,.846,.665);for(let T=-1;T<2;T++)c(new lt(.126,.0025,.01),l.piyano,M,.846+T*.008,.652)}c(new en(.33,.062,.03,3,.012),l.piyano,-.03,.778,.65).rotation.x=.12;let f=ls(512,96);f.fillStyle="#050607",f.fillRect(0,0,512,96),f.fillStyle="#cfe6ff",f.textAlign="center",f.textBaseline="middle",f.font=tn(600,44),f.fillText("21,5°",112,50),f.fillText("21,5°",410,50),f.font=tn(500,26),f.fillText("AUTO",256,32);for(let M=0;M<7;M++)f.globalAlpha=M<3?1:.3,f.fillRect(196+M*18,58,12,12);let v=new Si(f.canvas);v.colorSpace=Ft,c(new _t(.3,.052),new ft({map:v,color:new he().setScalar(e?.9:.8)}),-.03,.779,.6335).rotation.set(-.12,Math.PI,0,"YXZ");for(let M of[.122,-.182]){let T=c(new Dt(.0165,.0175,.02,24),l.krom,M,.742,.64);T.rotation.x=Math.PI/2-.1,c(new Dt(.0135,.0135,.022,24),l.koyu,M,.742,.639).rotation.x=Math.PI/2-.1}let b=new vt;b.position.set(.365,.934,.7),n.add(b);{let M=new Mn,T=.185,_=.062;M.moveTo(-T,-.06),M.bezierCurveTo(-T,_*.9,-T*.72,_,-T*.4,_),M.lineTo(T*.4,_),M.bezierCurveTo(T*.72,_,T,_*.9,T,-.06),M.lineTo(-T,-.06);let k=new sa,C=T-.014,Y=_-.012;k.moveTo(-C,-.054),k.bezierCurveTo(-C,Y*.9,-C*.72,Y,-C*.4,Y),k.lineTo(C*.4,Y),k.bezierCurveTo(C*.72,Y,C,Y*.9,C,-.054),k.lineTo(-C,-.054),M.holes.push(k);let L=new On(M,{depth:.18,bevelEnabled:!0,bevelSize:.004,bevelThickness:.006,bevelSegments:3,curveSegments:20});c(L,l.ped,0,0,-.096,b)}let y=ls(768,256),w=new Si(y.canvas);w.colorSpace=Ft,w.anisotropy=4,c(new _t(.342,.114),new ft({map:w,color:new he().setScalar(e?1:1.25)}),0,-.004,-.047,b).rotation.set(-.16,Math.PI,0,"YXZ");let D=new vt;D.position.set(-.02,.948,.628),D.rotation.set(-.14,0,0),n.add(D),c(new en(.262,.158,.022,4,.01),l.piyano,0,0,.012,D),c(new en(.2,.1,.06,2,.01),l.koyu,0,-.02,.04,D);let z=ls(640,368),F=new Si(z.canvas);F.colorSpace=Ft,F.anisotropy=4;let O=c(new _t(.238,.137),new ft({map:F,color:new he().setScalar(e?.9:1.15)}),0,.002,-5e-4,D);O.rotation.y=Math.PI;let G=ls(256,96),B=new Si(G.canvas),Z="#"+t.getHexString();B.colorSpace=Ft;let j=new ft({map:B,color:new he().setScalar(e?.5:.62),side:wt}),q=M=>{let T=G,_=T.createLinearGradient(0,0,0,52);_.addColorStop(0,e?"#0a0f18":"#7f9bb8"),_.addColorStop(1,Z),T.fillStyle=_,T.fillRect(0,0,256,52),T.fillStyle=e?"#0c1014":"#5a5d4c",T.fillRect(0,48,256,48),T.fillStyle=e?"#15171b":"#3c3e43",T.beginPath(),T.moveTo(118,48),T.lineTo(138,48),T.lineTo(250,96),T.lineTo(6,96),T.fill(),T.fillStyle="#d9dde0";for(let k=0;k<7;k++){let C=((k+1-M)/7)**2.2,Y=(k+.55-M)/7;if(Y<=0)continue;let L=48+48*Y**2.2,Q=48+48*Math.min(1,C),$=.5+5*Y**2.2,le=.5+5*C;T.beginPath(),T.moveTo(128-$,L),T.lineTo(128+$,L),T.lineTo(128+le,Q),T.lineTo(128-le,Q),T.fill()}B.needsUpdate=!0};q(0),c(new _t(.205,.046),j,0,1.252,.4245).rotation.set(.1,Math.PI+.28,0,"YXZ");for(let M of[1,-1]){let T=c(new Qi(1,40),j,M*.932,.999,.618);T.scale.set(.092,.056,1),T.rotation.set(.04,Math.PI+M*.12,0,"YXZ")}let re=new vt,ne=new vt;re.position.set(.365,.895,.425),re.rotation.x=.47,re.add(ne),n.add(re);{let T=new da(.183,.0165,18,72);c(T,l.deri,0,0,0,ne);for(let L of[.08,Math.PI-.78]){let Q=new da(.183,.0182,18,20,.7);c(Q,l.deri,0,0,0,ne).rotation.z=L}let _=new Ti(1,36,18);c(_,l.alt,0,-.006,.012,ne).scale.set(.083,.066,.034);let C=(L,Q,$,le=.012)=>{let _e=new Mn(L.map(ve=>new fe(...ve)));return c(new On(_e,{depth:le,bevelEnabled:!0,bevelSize:.005,bevelThickness:.005,bevelSegments:3}),Q,0,0,$,ne)};for(let L of[1,-1]){C([[L*.06,.026],[L*.12,.022],[L*.176,.03],[L*.177,-.006],[L*.13,-.02],[L*.062,-.034]],l.koyu,.006),C([[L*.078,.014],[L*.15,.014],[L*.153,0],[L*.128,-.01],[L*.08,-.016]],l.piyano,-.003,.008),C([[L*.06,-.036],[L*.128,-.022],[L*.152,-.008],[L*.155,-.014],[L*.13,-.03],[L*.064,-.046]],l.krom,0,.006);for(let[Q,$]of[[.098,.002],[.118,.004],[.138,.006]]){let le=c(new Dt(.0052,.0052,.004,14),l.krom,L*Q,$,-.009,ne);le.rotation.x=Math.PI/2}}C([[-.03,-.05],[.03,-.05],[.024,-.176],[-.024,-.176]],l.koyu,.01),C([[-.017,-.075],[.017,-.075],[.013,-.168],[-.013,-.168]],l.krom,.003,.008);let Y=(L,Q,$,le=0,_e=0)=>{c(new da(1,$,10,40),l.krom,le,_e-.004,-.0235,ne).scale.set(L,Q,.02)};Y(.024,.0162,.09),Y(.0085,.0148,.2),Y(.0165,.0068,.16,0,.0088)}let ge=[0,.978,1.135],Ee=[0,.4636,-.886],ae=[[.5,.6,1.72],[-.1,.46,1.6]],X=ae.map(([M,T])=>{let _=new vt,k=new vt,C=new R(...Ee),Y=new R(-1,0,0);return _.matrixAutoUpdate=!1,_.matrix.makeBasis(Y,C,Y.clone().cross(C)).setPosition(M,ge[1],ge[2]),n.add(_),_.add(k),c(new lt(T*.56,.011,.008),l.koyu,T*.28,0,.004,k),c(new lt(T*.84,.006,.013),l.koyu,T*.58,0,-.004,k),c(new Dt(.014,.017,.02,14).rotateX(Math.PI/2),l.koyu,0,0,0,k),k}),xe={yagmur:[1.3,1.3],kar:[1.5,3.4]}[i],ie={value:0};if(xe){let T=[],_=[],k=[],C=_e=>.72-.19*_e/.82;for(let _e=0;_e<=4;_e++)for(let ve=0;ve<=14;ve++){let Ce=.84*_e/4,Oe=(ve/14*2-1)*C(Ce);if(T.push(Oe,ge[1]+Ee[1]*Ce,ge[2]+Ee[2]*Ce),_.push(Oe,Ce),ve<14&&_e<4){let He=_e*15+ve;k.push(He,He+1,He+14+1,He+1,He+14+2,He+14+1)}}let Y=new at;Y.setAttribute("position",new De(T,3)),Y.setAttribute("uv",new De(_,2)),Y.setIndex(k);let L=i==="kar",Q=t.clone().lerp(new he(1,1,1),L?.7:.28),$=t.clone().multiplyScalar(L?.75:.16),le=c(Y,new Kt({transparent:!0,depthWrite:!1,side:wt,uniforms:{t:ie,gk:{value:e?Q.multiplyScalar(.3).add(new he(.012,.013,.016)):Q},yr:{value:$}},vertexShader:"varying vec2 p;void main(){p=uv;gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);}",fragmentShader:`uniform float t;uniform vec3 gk,yr;varying vec2 p;
float yas(vec2 c,float L,float A){vec2 q=p-c;float r=length(q),f=atan(q.y,-q.x);if(r>L||r<L*.15||f<0.||f>A)return 99.;float u=${xe[0].toFixed(2)}/6.2831853*acos(clamp(1.-2.*f/A,-1.,1.));return min(mod(t-u,${xe[1].toFixed(2)}),mod(t-${xe[0].toFixed(2)}+u,${xe[1].toFixed(2)}));}
vec3 h(vec2 v){return fract(sin(vec3(dot(v,vec2(127.1,311.7)),dot(v,vec2(269.5,183.3)),dot(v,vec2(419.2,371.9))))*43758.5453);}
void main(){float y=min(yas(vec2(${ae[0][0].toFixed(3)},0.),${ae[0][1].toFixed(3)},${ae[0][2]}),yas(vec2(${ae[1][0].toFixed(3)},0.),${ae[1][1].toFixed(3)},${ae[1][2].toFixed(2)}));vec4 o=vec4(gk,.05*smoothstep(.0,3.,y)+.07*smoothstep(.22,.0,y));
for(int i=0;i<2;i++){float s=i==0?.036:.019;vec2 v=p/s+float(i)*7.3,k=floor(v);vec3 n=h(k);float yy=y>90.?mod(t*.35+n.x*9.,9.)+.3:y,b=smoothstep(0.,.22,yy-n.z*${L?"2.4":"1.5"});if(b<=0.||n.y<(i==0?.62:.48))continue;
float r=(.13+.17*n.x)*b;vec2 d=(fract(v)-.5-(n.yz-.5)*(1.-2.*r)*.9)/r;d.y*=.86;float l=length(d);if(l>1.)continue;vec3 c=mix(yr,gk,smoothstep(.35,-.7,d.y));c*=1.-.45*smoothstep(.62,1.,l);c+=gk*.9*smoothstep(.34,.0,length(d-vec2(-.32,.42)));o=mix(o,vec4(c,1.),${L?".72":".66"}*smoothstep(1.,.78,l));}
gl_FragColor=o;
#include <colorspace_fragment>
}`}));le.renderOrder=8}let ue=M=>{ie.value=M;let T=xe?M%xe[1]:0,_=T&&T<xe[0]?.5-.5*Math.cos(T/xe[0]*Math.PI*2):0;X.forEach((k,C)=>k.rotation.z=_*ae[C][2])};ue(0);let E="",S="",U=0;return{g:n,don:ne,yaz:M=>{var k;M.hiz>0&&(U=(U+M.hiz*.0022)%1,q(1-U));let T=[M.hiz,M.limit,Math.round(M.guc*24),M.km,M.gece].join();if(T!==E){E=T;let C=y,Y=768,L=256;C.fillStyle="#04060a",C.fillRect(0,0,Y,L);let Q=C.createLinearGradient(0,0,0,L);Q.addColorStop(0,"#0b1622"),Q.addColorStop(1,"#04060a"),C.fillStyle=Q,C.fillRect(0,0,Y,L),C.textAlign="center",C.textBaseline="alphabetic",C.fillStyle="#fff",C.font=tn(700,138),C.fillText(M.hiz,Y/2,158),C.font=tn(500,30),C.fillStyle="#9db4c9",C.fillText("km/s",Y/2,204),C.lineWidth=15,C.lineCap="round";let $=128,le=138,_e=Math.PI*.78,ve=Math.PI*2.22;C.strokeStyle="#1d2c3b",C.beginPath(),C.arc($,le,82,_e,ve),C.stroke();let Ce=_e+(ve-_e)*.25,Oe=Ce+(ve-_e)*.75*Math.max(-.333,M.guc);C.strokeStyle=M.guc<0?"#4ade80":"#6bb8ff",Math.abs(M.guc)>.02&&(C.beginPath(),C.arc($,le,82,Math.min(Ce,Oe),Math.max(Ce,Oe)),C.stroke()),C.fillStyle="#fff",C.font=tn(700,36),C.fillText(M.guc<-.04?"ŞARJ":M.guc<.45?"EKO":"GÜÇ",$,le+12),M.limit&&(C.fillStyle="#fff",C.beginPath(),C.arc(640,104,56,0,7),C.fill(),C.strokeStyle="#d6232b",C.lineWidth=13,C.beginPath(),C.arc(640,104,50,0,7),C.stroke(),C.fillStyle="#101418",C.font=tn(800,52),C.fillText(M.limit,640,122)),C.fillStyle="#9db4c9",C.font=tn(500,28),C.fillText(M.km+" km",640,208),w.needsUpdate=!0}let _=[(k=M.yol)==null?void 0:k.length,Math.round(M.nok[0]),Math.round(M.nok[1]),M.yer,M.saat].join();if(_!==S){S=_;let C=z,Y=640,L=368;C.fillStyle="#0d1722",C.fillRect(0,0,Y,L),C.fillStyle="#13212f";for(let $=0;$<14;$++)C.fillRect($*131%600,$*89%330,60+$*7%50,34+$*11%40);C.save(),C.translate(250,20),C.scale(3.3,3.3);let Q=new Path2D(M.yol);C.lineJoin="round",C.strokeStyle="#33485c",C.lineWidth=7,C.stroke(Q),C.strokeStyle="#6bb8ff",C.lineWidth=3.6,C.stroke(Q),C.fillStyle="#fff",C.beginPath(),C.arc(M.nok[0],M.nok[1],5,0,7),C.fill(),C.fillStyle="#2f86ea",C.beginPath(),C.arc(M.nok[0],M.nok[1],3.4,0,7),C.fill(),C.restore(),C.textAlign="left",C.fillStyle="#fff",C.font=tn(700,50),C.fillText(M.saat,30,66),C.font=tn(700,34),C.fillText(M.yer,30,300),C.font=tn(400,26),C.fillStyle="#9db4c9",C.fillText(M.hava,30,336),F.needsUpdate=!0}},sil:ue}}function nn(a,e=!1){let t=a[0].index!==null,i=new Set(Object.keys(a[0].attributes)),n=new Set(Object.keys(a[0].morphAttributes)),r={},s={},o=a[0].morphTargetsRelative,l=new at,c=0;for(let h=0;h<a.length;++h){let u=a[h],d=0;if(t!==(u.index!==null))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". All geometries must have compatible attributes; make sure index attribute exists among all geometries, or in none of them."),null;for(let p in u.attributes){if(!i.has(p))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+'. All geometries must have compatible attributes; make sure "'+p+'" attribute exists among all geometries, or in none of them.'),null;r[p]===void 0&&(r[p]=[]),r[p].push(u.attributes[p]),d++}if(d!==i.size)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". Make sure all geometries have the same number of attributes."),null;if(o!==u.morphTargetsRelative)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". .morphTargetsRelative must be consistent throughout all geometries."),null;for(let p in u.morphAttributes){if(!n.has(p))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+".  .morphAttributes must be consistent throughout all geometries."),null;s[p]===void 0&&(s[p]=[]),s[p].push(u.morphAttributes[p])}if(e){let p;if(t)p=u.index.count;else if(u.attributes.position!==void 0)p=u.attributes.position.count;else return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". The geometry must have either an index or a position attribute"),null;l.addGroup(c,p,h),c+=p}}if(t){let h=0,u=[];for(let d=0;d<a.length;++d){let p=a[d].index;for(let m=0;m<p.count;++m)u.push(p.getX(m)+h);h+=a[d].attributes.position.count}l.setIndex(u)}for(let h in r){let u=Wd(r[h]);if(!u)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed while trying to merge the "+h+" attribute."),null;l.setAttribute(h,u)}for(let h in s){let u=s[h][0].length;if(u===0)break;l.morphAttributes=l.morphAttributes||{},l.morphAttributes[h]=[];for(let d=0;d<u;++d){let p=[];for(let x=0;x<s[h].length;++x)p.push(s[h][x][d]);let m=Wd(p);if(!m)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed while trying to merge the "+h+" morphAttribute."),null;l.morphAttributes[h].push(m)}}return l}function Wd(a){let e,t,i,n=-1,r=0;for(let c=0;c<a.length;++c){let h=a[c];if(e===void 0&&(e=h.array.constructor),e!==h.array.constructor)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.array must be of consistent array types across matching attributes."),null;if(t===void 0&&(t=h.itemSize),t!==h.itemSize)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.itemSize must be consistent across matching attributes."),null;if(i===void 0&&(i=h.normalized),i!==h.normalized)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.normalized must be consistent across matching attributes."),null;if(n===-1&&(n=h.gpuType),n!==h.gpuType)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.gpuType must be consistent across matching attributes."),null;r+=h.count*t}let s=new e(r),o=new Tt(s,t,i),l=0;for(let c=0;c<a.length;++c){let h=a[c];if(h.isInterleavedBufferAttribute){let u=l/t;for(let d=0,p=h.count;d<p;d++)for(let m=0;m<t;m++){let x=h.getComponent(d,m);o.setComponent(d+u,m,x)}}else s.set(h.array,l);l+=h.count*t}return n!==void 0&&(o.gpuType=n),o}var Ut=(a,e,t,i=0,n=0,r=0)=>new lt(a,e,t).translate(i,n,r),an=(a,e)=>{let t=a.attributes.position.count,i=new Float32Array(t*3),n=new he(e);for(let r=0;r<t;r++)n.toArray(i,r*3);return a.setAttribute("color",new Tt(i,3)),a},li=a=>nn(a.map(e=>{let t=e.index?e.toNonIndexed():e;return t.deleteAttribute("uv"),t})),Lh=(a,e,t,i=0)=>{let n=a/2,r=t/2,s=[-n,i,r,n,i,r,n,i+e,0,-n,i,r,n,i+e,0,-n,i+e,0,n,i,-r,-n,i,-r,-n,i+e,0,n,i,-r,-n,i+e,0,n,i+e,0,-n,i,-r,-n,i,r,-n,i+e,0,n,i,r,n,i,-r,n,i+e,0],o=new at;return o.setAttribute("position",new De(s,3)),o.computeVertexNormals(),o.setAttribute("uv",new De(new Float32Array(36),2)),o};function jd(a){let{g:e,Y:t,H:i,inst:n,ray:r,out:s,rr:o,rnd:l,nt:c,saat:h,hor:u,up:d,cv:p,tx:m,fbm:x}=a,f=new R,v=i.w/2,g=p(768,512),b=p(768,512);b.fillStyle="#000",b.fillRect(0,0,768,512);for(let J=0;J<3;J++){let ce=J*256;g.fillStyle="#fff",g.fillRect(ce,0,256,512);let oe=[4,3,5][J],Se=[5,4,3][J],ee=256/oe,be=512/Se;if(J===2){g.strokeStyle="rgba(0,0,0,.10)";for(let ye=0;ye<512;ye+=9)g.beginPath(),g.moveTo(ce,ye),g.lineTo(ce+256,ye),g.stroke()}for(let ye=0;ye<Se;ye++){g.fillStyle="rgba(0,0,0,.13)",g.fillRect(ce,ye*be+be-7,256,7);for(let V=0;V<oe;V++){let me=ce+V*ee+ee*.24,we=ye*be+be*.2,N=ee*.52,ze=be*.54;g.fillStyle="#f7f5ef",g.fillRect(me-5,we-5,N+10,ze+10);let Te=g.createLinearGradient(0,we,0,we+ze);if(Te.addColorStop(0,"#7f97a8"),Te.addColorStop(1,"#25303a"),g.fillStyle=Te,g.fillRect(me,we,N,ze),g.fillStyle="#f7f5ef",g.fillRect(me+N/2-2,we,4,ze),g.fillRect(me,we+ze*.35,N,4),J<2&&V%2===0){g.fillStyle="rgba(40,44,50,.75)",g.fillRect(me-12,we+ze-16,N+24,3);for(let Ae=0;Ae<9;Ae++)g.fillRect(me-12+Ae*(N+24)/8,we+ze-16,2,22)}l()<.5&&(b.fillStyle=`hsl(${o(32,46)},${o(60,90)}%,${o(48,72)}%)`,b.fillRect(me,we,N,ze),b.fillStyle="rgba(0,0,0,.55)",b.fillRect(me+N/2-2,we,4,ze))}}}let y=m(g),w=m(b,1),A=new Ve({map:y,roughness:.85,emissive:16777215,emissiveMap:w,emissiveIntensity:c?1.1:h==="aksam"?.22:0});A.onBeforeCompile=J=>{J.vertexShader=J.vertexShader.replace("#include <uv_vertex>",`#include <uv_vertex>
float sd=floor(fract(sin(dot(instanceMatrix[3].xz,vec2(12.9,78.2)))*43758.5)*3.);vec2 bu=abs(normal.y)>.5?vec2(.003,.999):vec2((uv.x*.98+.01+sd)/3.,uv.y);vMapUv=bu;vEmissiveMapUv=bu;`)};let D=[15787730,15258544,14267535,16052198,13621462,15123112,13209460,15721144].map(J=>new he(J)),z=[11028782,10175017,12081720].map(J=>new he(J)),F=[],O=[],G=(J,ce,oe,Se,ee,be,ye)=>{let V=[J,ye+ee/2,ce,oe,Se,ee,be],me=[J,ye+ee,ce,oe,Se*1.07,Math.min(2.6,be*.22),be*1.07];V.c=D[Math.floor(l()*8)],me.c=z[Math.floor(l()*3)],F.push(V),O.push(me)};for(let J=0;J<t.L;J+=9.5)for(let ce=0;ce<7;ce++){if(l()<.16+ce*.05)continue;t.at(J+o(-2,2),0,f);let oe=1-(v+15+ce*17+o(0,6))/Math.hypot(f.x,f.z),Se=f.x*oe,ee=f.z*oe;if(t.near(Se,ee)[0]<v+12||s(Se,ee,t.near(Se,ee)[1]))continue;let ye=o(8,12),V=o(8,11),me=o(7,14+Math.min(ce,3)*2);G(Se,ee,Math.atan2(Se,ee)+Math.round(l())*Math.PI+o(-.12,.12),ye,me+4,V,r(Se,ee)-4)}let B=1010,Z=[],j=[],q=[],W=260,re=new he(c?725528:h==="aksam"?5067318:5005878).lerp(u,.32),ne=J=>46+92*x(Math.cos(J)*5+20,Math.sin(J)*5+20);for(let J=0;J<=W;J++){let ce=J/W*Math.PI*2,oe=ne(ce);if([[0,-12],[16,2],[130,oe*.62],[270,oe],[470,oe*.5]].forEach(([Se,ee])=>{Z.push(Math.cos(ce)*(B+Se),ee,Math.sin(ce)*(B+Se));let be=.82+.36*x(J*.7,Se*.05);j.push(re.r*be,re.g*be,re.b*be)}),J<W)for(let Se=0;Se<4;Se++){let ee=J*5+Se;q.push(ee,ee+1,ee+5,ee+1,ee+6,ee+5)}}let ge=new at;ge.setAttribute("position",new De(Z,3)),ge.setAttribute("color",new De(j,3)),ge.setIndex(q),ge.computeVertexNormals(),e.add(new Ue(ge,new Ve({vertexColors:!0,roughness:1,side:wt})));for(let J=0;J<620;J++){let ce=o(0,6.283),oe=14+Math.pow(l(),1.4)*235,Se=ne(ce),ee=oe<16?0:oe<130?2+(Se*.62-2)*(oe-16)/114:Se*.62+Se*.38*(oe-130)/140,be=o(12,24),ye=o(9,24);G(Math.cos(ce)*(B+oe),Math.sin(ce)*(B+oe),Math.PI/2-ce,be,ye+6,o(11,17),ee-6)}n(new lt(1,1,1),A,F),n(Lh(1,1,1),new Ve({color:16777215,roughness:.85,side:wt}),O,0);let Ee=(J,ce,oe,Se)=>new Ti(J,20,10,0,6.2832,0,Math.PI/2).translate(ce,oe,Se),ae=[],X=[];ae.push(Ut(30,13,30,0,6.5,0),Ut(22,6,22,0,16,0),new Dt(10.6,10.6,5,24).translate(0,20,0),Ut(30,8,20,0,4,26)),X.push(Ee(10.8,0,22,0));for(let[J,ce]of[[1,1],[1,-1],[-1,1],[-1,-1]]){X.push(Ee(4.4,J*10.5,13,ce*10.5),new la(1.55,9,12).translate(J*17.5,49,ce*17.5)),ae.push(new Dt(1.15,1.45,45,12).translate(J*17.5,22,ce*17.5));for(let oe of[27,36])ae.push(new Dt(2.1,1.5,1.4,12).translate(J*17.5,oe,ce*17.5))}for(let[J,ce]of[[1,0],[-1,0],[0,1],[0,-1]])X.push(Ee(7.6,J*8,15,ce*8));let xe=[li(ae),li(X)],ie=[new Ve({color:14275268,roughness:.85,emissive:c?16757854:0,emissiveIntensity:.5}),new Ve({color:7767439,roughness:.5,metalness:.45,emissive:c?5930400:0,emissiveIntensity:.25})],ue=[];for(let J of[.09,.37,.63,.86]){t.at(t.L*J,0,f);let ce=1-78/Math.hypot(f.x,f.z),oe=f.x*ce,Se=f.z*ce;t.near(oe,Se)[0]>45&&ue.push([oe,r(oe,Se)-1,Se,Math.atan2(oe,Se),1])}for(let J of[.6,1.9,3.3,4.9])ue.push([Math.cos(J)*(B+175),ne(J)*.74-4,Math.sin(J)*(B+175),Math.PI/2-J,1.55]);xe.forEach((J,ce)=>n(J,ie[ce],ue));let E=new vt,S=new Ve({color:11121080,metalness:.35,roughness:.5,emissive:c?9380928:0,emissiveIntensity:.16}),U=t.L*.22;t.at(U,0,f);let I=Math.hypot(f.x,f.z),M=Math.atan2(f.z,f.x),T=58,_=I+34,k=B-8,C=[];C.push(Ut(B+150-I+190,3,26,(B+150+I-190)/2,T,0));for(let J of[_,k])for(let ce of[13.5,-13.5])C.push(Ut(6.5,132,5,J,54,ce));for(let J of[_,k])for(let ce of[T-6,88,116])C.push(Ut(5,5,24,J,ce,0));for(let J=I-180;J<I-24;J+=44)for(let ce of[9,-9])C.push(Ut(4,T+30,4,J,T/2-15,ce));let Y=J=>{let ce=(J-_)/(k-_);return T+5+(119-T-5)*(2*ce-1)**2};for(let J of[13.5,-13.5]){let ce=[new R(_-150,T,J)];for(let oe=0;oe<=40;oe++){let Se=_+(k-_)*oe/40;ce.push(new R(Se,Y(Se),J))}ce.push(new R(k+140,T,J)),C.push(new Qr(new aa(ce,!1,"catmullrom",.1),90,.75,5))}for(let J=1;J<48;J++){let ce=_+(k-_)*J/48,oe=Y(ce);for(let Se of[13.5,-13.5])C.push(Ut(.35,oe-T,.35,ce,(oe+T)/2,Se))}let L=new Ue(li(C),S);if(L.castShadow=!0,E.add(L),c){let J=[];for(let ce=0;ce<=90;ce++){let oe=_+(k-_)*ce/90;for(let Se of[13.6,-13.6])J.push(Ut(1.1,1.1,1.1,oe,Y(oe)+.8,Se),Ut(1.3,.7,.5,oe,T+1.6,Se))}E.add(new Ue(li(J),new ft({color:new he(3.2,.5,.9)})))}E.rotation.y=-M,e.add(E),t.at(t.L*.52,0,f);{let J=1+95/Math.hypot(f.x,f.z),ce=new vt,oe=new Ve({color:15722456,roughness:.85,emissive:c?16758888:0,emissiveIntensity:.55});ce.add(new Ue(new Dt(17,20,5,28),new Ve({color:9275e3,roughness:1})),new Ue(li([Ut(17,7,11,-3,5.5,0),Ut(8,19,8,6,11,0),new Dt(3.4,3.6,5,16).translate(6,23,0)]),oe),new Ue(li([Lh(17.8,3,11.8,9).translate(-3,0,0),new la(4.3,4,16).translate(6,27.4,0),new Dt(.15,.15,7,6).translate(6,32,0)]),new Ve({color:6122098,metalness:.3,roughness:.5,side:wt}))),ce.position.set(f.x*J,-9,f.z*J),ce.rotation.y=-Math.atan2(f.z,f.x),e.add(ce)}let Q=an(li([(()=>{let J=new Mn;return J.moveTo(-26,-4.6),J.lineTo(20,-4.6),J.quadraticCurveTo(27,-3,31,0),J.quadraticCurveTo(27,3,20,4.6),J.lineTo(-26,4.6),J.quadraticCurveTo(-30,0,-26,-4.6),new On(J,{depth:3.4,bevelEnabled:!1}).rotateX(-Math.PI/2)})()]),2304045),$=an(li([Ut(47,3,8.6,-2,4.9,0),Ut(38,2.7,7.8,-3,7.8,0),Ut(7,2.6,6,13,10.4,0)]),15987178),le=an(li([Ut(45,1.1,8.75,-2,5.2,0),Ut(36,1,7.95,-3,8,0)]),c?16766346:3490381),_e=an(new Dt(1.5,1.7,6,14).translate(-4,12,0).toNonIndexed(),15251758),ve=an(new Dt(1.6,1.6,1.3,14).translate(-4,15.2,0).toNonIndexed(),1382427);[_e,ve].forEach(J=>J.deleteAttribute("uv"));let Ce=nn([Q,$,_e,ve]),Oe=new Ve({vertexColors:!0,roughness:.6}),He=new ft({vertexColors:!0,color:c?new he(1.8,1.8,1.8):16777215}),We=(()=>{let J=p(256,64),ce=J.createLinearGradient(0,0,256,0);return ce.addColorStop(0,"rgba(255,255,255,0)"),ce.addColorStop(1,"rgba(255,255,255,.75)"),J.fillStyle=ce,J.beginPath(),J.moveTo(256,24),J.lineTo(0,4),J.lineTo(0,60),J.lineTo(256,40),J.fill(),new ft({map:m(J),transparent:!0,depthWrite:!1,opacity:c?.25:.7})})(),Le=[];for(let J=0;J<7;J++){let ce=new vt;ce.add(new Ue(Ce,Oe),new Ue(le,He));let oe=new Ue(new _t(90,18).rotateX(-Math.PI/2),We);oe.position.set(-68,1.5,0),ce.add(oe),e.add(ce),Le.push([ce,760+J%3*80,J*.9,(J%2?1:-1)*o(5,8)])}d.push(J=>{for(let[ce,oe,Se,ee]of Le){let be=Se+ee*J/oe;ce.position.set(Math.cos(be)*oe,-10.6+Math.sin(J*.7+Se)*.25,Math.sin(be)*oe),ce.rotation.y=-be-Math.PI/2*Math.sign(ee)}});let Xe=[];for(let J=0;J<t.L;J+=34){t.at(J,0,f);let ce=Math.hypot(f.x,f.z),oe=1;t.at(J,v+1.5,f),Math.hypot(f.x,f.z)<ce&&(oe=-1,t.at(J,-v-1.5,f)),Xe.push([f.x,f.y-.3,f.z,t.yaw+(oe>0?Math.PI:0),1])}if(n(li([new Dt(.06,.11,6.4,8).translate(0,3.2,0),Ut(1.7,.07,.09,-.8,6.35,0)]),new Ve({color:2896440,metalness:.6,roughness:.45}),Xe),n(Ut(.6,.1,.24,-1.5,6.29,0),new ft({color:c?new he(4,3.3,2.3):13159632}),Xe,0),c){let J=p(128,128),ce=J.createRadialGradient(64,64,0,64,64,64);ce.addColorStop(0,"rgba(255,220,165,.5)"),ce.addColorStop(1,"rgba(255,190,120,0)"),J.fillStyle=ce,J.fillRect(0,0,128,128),n(new _t(1,1).rotateX(-Math.PI/2),new ft({map:m(J),transparent:!0,blending:Do,depthWrite:!1,opacity:.55}),Xe.map(oe=>[oe[0]-Math.cos(oe[3])*2.4,oe[1]+.36,oe[2]+Math.sin(oe[3])*2.4,0,17,1,17]),0).renderOrder=3}}function Xd(a){let{g:e,Y:t,H:i,inst:n,ray:r,rr:s,rnd:o,nt:l,saat:c,up:h,noise:u,fbm:d,DK:p,scene:m}=a,x=new R,f=i.w/2,v=[[[1,0],[.86,.12],[.66,.34],[.5,.56],[.38,.72],[.31,.79]],[[1,0],[.8,.16],[.63,.42],[.46,.68],[.27,.88],[.05,1]],[[1,0],[.9,.1],[.78,.3],[.66,.5],[.52,.66],[.42,.76]]],g=[[.3,.77],[.56,.8],[.53,.86],[.3,.94],[.02,1]],b=new Ve({map:p.kaya,vertexColors:!0,roughness:1}),y=v.map((q,W)=>{let re=[[q,0]];return W!==1&&re.push([g,1]),nn(re.map(([ne,ge])=>{let Ee=new oa(new ra(ne.map(ie=>new fe(ie[0],ie[1]))).getPoints(ge?9:16),18),ae=Ee.attributes.position,X=[],xe=Ee.attributes.uv;for(let ie=0;ie<ae.count;ie++){let ue=ae.getX(ie),E=ae.getY(ie),S=ae.getZ(ie),U=Math.atan2(S,ue),I=1+(u(Math.cos(U)*2.2+W*9+9,Math.sin(U)*2.2+E*4+9)-.5)*(ge?.28:.42)+(ge?0:.06*Math.sin(U*7+W));ae.setXYZ(ie,ue*I,E,S*I);let M=.9+.16*Math.sin(E*34+W)+.14*(u(U*3+9,E*9)-.5),T=ge?[.62,.47,.38]:[2.5-E*.25,2.05-E*.2,1.62-E*.1];X.push(T[0]*M,T[1]*M,T[2]*M),xe.setXY(ie,xe.getX(ie)*3,E*2.2)}return Ee.setAttribute("color",new De(X,3)),Ee.computeVertexNormals(),Ee}))}),w=[[],[],[]],A=[],D=(q,W,re)=>{let ne=t.near(q,W)[0],ge=re*s(.24,.36);if(ne<f+5+ge)return;let Ee=Math.floor(o()*3),ae=r(q,W)-1.2;if(w[Ee].push([q,ae,W,s(0,6.28),ge,re,ge]),re>9&&ne<90){for(let X=0;X<3;X++)if(o()<.6){let xe=s(0,6.28),ie=s(.18,.5),ue=ge*(.92-ie*.85);A.push([q+Math.cos(xe)*ue,ae+re*ie,W+Math.sin(xe)*ue,-xe,.8,s(1,1.7),s(.7,1.2)])}}};for(let q=0;q<t.L;q+=24){if(o()<.3)continue;let W=o()<.5?1:-1,re=f+10+Math.pow(o(),1.6)*70;for(let ne=0,ge=2+o()*6;ne<ge;ne++)t.at(q+s(-14,14),W*(re+s(-8,14)),x),D(x.x,x.z,s(5,13+re*.16))}for(let q=0;q<520;q++){let W=s(-820,820),re=s(-860,860);d(W*.008+3,re*.008)>.47&&D(W,re,s(9,34))}w.forEach((q,W)=>n(y[W],b,q)),n(new lt(1,1,1),new Ve({color:1511693,roughness:1}),A,0);{let q=y[0].clone(),W=new Ue(q,b);W.scale.set(92,118,78),W.position.set(0,r(0,0)-14,0),e.add(W);let re=[];for(let ne=0;ne<90;ne++){let ge=s(0,6.28),Ee=s(.12,.6),ae=1-Ee*.82;re.push([Math.cos(ge)*ae*92,r(0,0)-14+118*Ee,Math.sin(ge)*ae*78,-ge,5,s(2.4,4.4),s(2,3.4)])}n(new lt(1,1,1),new ft({color:l?new he(1.5,.95,.45):2759957}),re,0)}let z=[[.02,-1],[.17,-.98],[.3,-.86],[.62,-.45],[.9,-.02],[1,.34],[.93,.66],[.7,.9],[.36,1.03],[.02,1.06]],F=[[14169131,16171829],[2060228,16052710],[15234090,8007567],[3120471,16176476],[13055338,16248802],[2374543,15764526]],O=new Ve({vertexColors:!0,roughness:.7,side:wt,emissive:l?16756832:c==="aksam"?4202506:0,emissiveIntensity:l?1.5:.5}),G=new Ve({color:7030054,roughness:1}),B=li([Ut(.17,.13,.17,0,-1.33,0),...[[1,1],[1,-1],[-1,1],[-1,-1]].map(([q,W])=>Ut(.007,.3,.007,q*.08,-1.13,W*.08))]),Z=[];l&&(O.onBeforeCompile=q=>{q.fragmentShader=q.fragmentShader.replace("#include <emissivemap_fragment>","totalEmissiveRadiance*=vColor.rgb;")});let j=F.map(([q,W],re)=>{let ne=new oa(new ra(z.map(xe=>new fe(...xe))).getPoints(24),24).toNonIndexed(),ge=ne.attributes.position,Ee=new Float32Array(ge.count*3),ae=new he(q),X=new he(W);for(let xe=0;xe<ge.count;xe+=3){let ie=(ge.getX(xe)+ge.getX(xe+1)+ge.getX(xe+2))/3,ue=(ge.getY(xe)+ge.getY(xe+1)+ge.getY(xe+2))/3,E=(ge.getZ(xe)+ge.getZ(xe+1)+ge.getZ(xe+2))/3,S=Math.floor((Math.atan2(E,ie)/6.2832+.5)*24),U=re%3===1?(S+Math.floor((ue+1)*5))%2:re%3===2?ue>.1&&ue<.55||S%4===0?1:0:(S>>1)%2;for(let I=0;I<3;I++)(U?X:ae).toArray(Ee,(xe+I)*3)}return ne.setAttribute("color",new Tt(Ee,3)),ne.computeVertexNormals(),ne});for(let q=0;q<26;q++){let W=new vt,re=s(8.5,11.5),ne=s(0,6.28),ge=q<14?0:s(500,1100);if(W.add(new Ue(j[q%6],O),new Ue(B,G)),l||c==="aksam"){let Ee=new Ue(new la(.05,.22,8).translate(0,-.98,0),new ft({color:new he(4,2,.5)}));W.add(Ee)}W.scale.setScalar(re),ge?W.position.set(Math.cos(ne)*ge,s(90,260),Math.sin(ne)*ge):(t.at(t.L*q/14+s(-40,40),(o()<.5?1:-1)*s(38,120),x),W.position.set(x.x,r(x.x,x.z)+s(34,105),x.z)),W.rotation.y=s(0,6),e.add(W),Z.push([W,W.position.clone(),s(0,6)])}h.push(q=>{for(let[W,re,ne]of Z)W.position.set(re.x+Math.sin(q*.03+ne)*14,re.y+Math.sin(q*.11+ne)*5,re.z+Math.cos(q*.026+ne)*14)})}function Yd(a){var xe;let{g:e,Y:t,H:i,inst:n,ray:r,rr:s,rnd:o,nt:l,saat:c,hor:h,hava:u,cv:d,tx:p,fbm:m,DK:x}=a,f=new R,v=i.w/2,g=d(512,256),b=d(512,256);b.fillStyle="#000",b.fillRect(0,0,512,256);for(let ie=0;ie<256;ie+=16)g.fillStyle=`hsl(${s(22,30)},${s(30,42)}%,${s(26,38)}%)`,g.fillRect(0,ie,512,16),g.fillStyle="rgba(0,0,0,.4)",g.fillRect(0,ie+14,512,2);(xe=x.kaya)!=null&&xe.image&&g.drawImage(x.kaya.image,0,0,512,160,0,190,512,66);for(let ie of[60,190,330,440])g.fillStyle="#efe9da",g.fillRect(ie-5,65,58,74),g.fillStyle="#20282c",g.fillRect(ie,70,48,64),g.fillStyle="#efe9da",g.fillRect(ie+22,70,4,64),g.fillRect(ie,98,48,4),o()<.8&&(b.fillStyle="#ffc266",b.fillRect(ie,70,48,64));let y=new Ve({map:p(g),roughness:.95,emissive:16777215,emissiveMap:p(b),emissiveIntensity:l?1.4:u==="sis"?.5:c==="aksam"?.3:0}),w=[],A=[],D=[],z=[8210995,6185318,9067068,5200478].map(ie=>new he(ie)),F=(ie,ue,E)=>{let S=s(8,12),U=s(6.5,8.5),I=s(4.6,6.2),M=r(ie,ue)-1.1;w.push([ie,M+I/2,ue,E,S,I,U]);let T=[ie,M+I-.05,ue,E,S*1.16,s(2.4,3.2),U*1.22];T.c=z[Math.floor(o()*4)],A.push(T),D.push([ie+Math.cos(E)*S*.28,M+I+2.1,ue-Math.sin(E)*S*.28,E,.8,2.6,.8])};for(let ie=30;ie<t.L;ie+=s(46,120)){let ue=o()<.5?1:-1,E=1+o()*4;for(let S=0;S<E;S++)t.at(ie+S*17+s(-3,3),ue*(v+s(15,30)+S%2*14),f),t.near(f.x,f.z)[0]>v+11&&F(f.x,f.z,t.yaw+Math.PI/2+s(-.35,.35))}for(let ie=0;ie<110;ie++){let ue=s(-620,620),E=s(-660,660);t.near(ue,E)[0]>40&&m(ue*.01,E*.01)>.5&&F(ue,E,s(0,6))}n(new lt(1,1,1),y,w),n(Lh(1,1,1),new Ve({color:16777215,roughness:.7,metalness:.25,side:wt}),A),n(new lt(1,1,1),new Ve({color:9209468,roughness:1}),D);let O=(ie,ue,E,S,U,I,M)=>new Ti(ie,9,7).scale(U,I,M).translate(ue,E,S),G=(ie,ue,E,S)=>Ut(S,E,S,ie,E/2,ue),B=ie=>nn([an(li([O(1,0,1.12,0,.38,.42,.92),O(1,0,1.38,.98,.2,.24,.34),Ut(.24,.4,.4,0,1.3,.8)]),ie[0]),an(li([O(1,.12,1.22,.1,.3,.33,.36),O(1,-.1,1.16,-.45,.32,.35,.28),O(1,0,1.32,1.22,.14,.14,.13)]),ie[1]),an(li([G(.24,.55,.85,.13),G(-.24,.55,.85,.13),G(.24,-.6,.85,.13),G(-.24,-.6,.85,.13),Ut(.44,.06,.06,0,1.6,.92)]),ie[2])]),Z=nn([an(li([O(1,0,.62,0,.33,.31,.5)]),15327954),an(li([O(1,0,.78,.55,.13,.16,.2),G(.14,.28,.42,.08),G(-.14,.28,.42,.08),G(.14,-.28,.42,.08),G(-.14,-.28,.42,.08)]),2893603)]),j=new Ve({vertexColors:!0,roughness:.95}),q=[[],[],[]];for(let ie=10;ie<t.L;ie+=s(26,80)){let ue=o()<.5?1:-1,E=Math.floor(o()*3),S=E===2?5+o()*7:1+o()*4,U=v+s(8,34);for(let I=0;I<S;I++)t.at(ie+s(-9,9),ue*(U+s(-3,9)),f),t.near(f.x,f.z)[0]>v+5&&q[E].push([f.x,r(f.x,f.z)-.03,f.z,s(0,6.28),s(.92,1.12)])}n(B([15789026,2038810,2762018]),j,q[0]),n(B([9064232,7618591,3810325]),j,q[1]),n(Z,j,q[2]);let W=[],re=[],ne=!1,ge=0;for(let ie of[1,-1])for(let ue=0;ue<t.L;ue+=2.6){if(--ge<0&&(ne=!ne,ge=Math.floor(ne?s(18,50):s(12,46))),!ne||Math.abs(t.K[Math.floor(ue/t.d)%t.N])>.003)continue;t.at(ue,ie*(v+3.7),f);let E=Math.max(r(f.x,f.z),f.y-.75),S=t.yaw;W.push([f.x,E+.45,f.z,S,.13,1.35,.13]);for(let U of[.45,.85])re.push([f.x+Math.sin(S)*1.3,E+U,f.z+Math.cos(S)*1.3,S,.06,.11,2.75])}let Ee=new Ve({color:8085832,roughness:1});n(new lt(1,1,1),Ee,W),n(new lt(1,1,1),Ee,re);let ae=d(256,128);for(let ie=0;ie<26;ie++){let ue=s(50,206),E=s(48,84),S=s(18,46),U=ae.createRadialGradient(ue,E,0,ue,E,S);U.addColorStop(0,"rgba(255,255,255,.22)"),U.addColorStop(1,"rgba(255,255,255,0)"),ae.fillStyle=U,ae.fillRect(0,0,256,128)}let X=new Wr({map:p(ae),color:h.clone().lerp(new he(1,1,1),l?.02:.35),transparent:!0,depthWrite:!1,opacity:l?.4:.8,fog:!1});for(let ie=0;ie<44;ie++){let ue=s(0,6.28),E=ie<16?s(120,330):s(640,1150),S=new bo(X),U=s(140,330);S.scale.set(U,U*.32,1),S.position.set(Math.cos(ue)*E,s(26,95),Math.sin(ue)*E),S.renderOrder=4,e.add(S)}}var Kd="if(projectionMatrix[2][3]<-.5){float kb=projectionMatrix[3][0],kc=projectionMatrix[3][1],kz=clamp(KZ-4.,0.,150.);gl_Position.x+=projectionMatrix[0][0]*kz*kz*(kb+kc*kz)-kb;gl_Position.y-=kc;}";Je.project_vertex+=`
`+Kd.replace("KZ","-mvPosition.z");var qo=7,Et=()=>(qo=qo*16807%2147483647,qo/2147483647),Pe=(a,e)=>a+(e-a)*Et(),Wi=(a,e)=>{let t=document.createElement("canvas");return t.width=a,t.height=e,t.getContext("2d")},rn=(a,e=1,t=0)=>{let i=new Si(a.canvas);return i.anisotropy=8,e&&(i.colorSpace=Ft),t&&(i.wrapS=i.wrapT=yn),i},Ho=(a,e)=>{let t=Math.sin(a*127.1+e*311.7)*43758.5453;return t-Math.floor(t)},cr=(a,e)=>{let t=Math.floor(a),i=Math.floor(e),n=a-t,r=e-i,s=n*n*(3-2*n),o=r*r*(3-2*r);return(Ho(t,i)*(1-s)+Ho(t+1,i)*s)*(1-o)+(Ho(t,i+1)*(1-s)+Ho(t+1,i+1)*s)*o},Gn=(a,e)=>cr(a,e)*.5+cr(a*2.1,e*2.1)*.27+cr(a*4.3,e*4.3)*.14+cr(a*9,e*9)*.09,cs=gi.smoothstep,vi={};async function Jd(a,e,t,i){let n=e.ad==="Tokyo",r=!!e.den,s=e.tip==="kapa",o=e.ad==="Kar geçidi"||t==="kar"&&!n&&!r&&!s,l=["asfn",o?"karz":"asf"];i!=="gece"&&l.push(t!=="acik"?"g_bulut":i==="aksam"?"g_aksam2":"g_gunduz"),n||l.push(...o?["fidk","kaya"]:r||s?["kuru","yes","kaya","ada","fidan","otk"]:["orm","yes","kaya","camb","fidan","jak",i==="aksam"&&!e.tip?"otk":"ot"]);let c=new ko;await Promise.all(l.filter(h=>!vi[h]).map(async h=>{let u;for(let d=0;!u;d++)try{u=await c.loadAsync(a+h+".webp")}catch{if(d>3)throw new Error("Görsel açılamadı: "+h);await new Promise(m=>setTimeout(m,200*(d+1)))}u.anisotropy=8,(!/n$/.test(h)||h==="fidan")&&(u.colorSpace=Ft),h[1]==="_"?(u.generateMipmaps=!1,u.minFilter=Oi,u.wrapS=yn):u.wrapS=u.wrapT=yn,vi[h]=u}))}function Rg(a){let e=Wi(64,1),t=a.image;e.drawImage(t,0,t.height*.915,t.width,t.height*.03,0,0,64,1);let i=e.getImageData(0,0,64,1).data,n=0,r=0,s=0;for(let o=0;o<256;o+=4)n+=i[o],r+=i[o+1],s+=i[o+2];return new he().setRGB(n/16320,r/16320,s/16320,Ft)}var ai={tokyo:{ad:"Tokyo",alt:"Neon sokaklar",w:14,lanes:4,seed:11,R:430,hill:0,saat:"gece",hava:"yagmur"},orman:{ad:"Orman yolu",alt:"Çamların arasında",w:9,lanes:2,seed:23,R:470,hill:16,saat:"aksam",hava:"acik"},sahil:{ad:"Ege sahili",alt:"Deniz kenarı",w:9.5,lanes:2,seed:37,R:520,hill:6,saat:"gunduz",hava:"acik",den:1},kar:{ad:"Kar geçidi",alt:"Dağ yolu",w:9,lanes:2,seed:51,R:450,hill:20,saat:"gunduz",hava:"kar"},bogaz:{ad:"İstanbul Boğazı",alt:"Köprü ve vapurlar",w:10,lanes:2,seed:61,R:500,hill:4,saat:"aksam",hava:"acik",den:1,tip:"bogaz"},kapadokya:{ad:"Kapadokya",alt:"Peri bacaları, balonlar",w:9,lanes:2,seed:73,R:480,hill:10,saat:"gunduz",hava:"acik",tip:"kapa"},yayla:{ad:"Karadeniz yaylası",alt:"Yeşil yamaçlar",w:8.6,lanes:2,seed:87,R:460,hill:24,saat:"gunduz",hava:"bulut",tip:"yayla"}},hs={gunduz:"Gündüz",aksam:"Gün batımı",gece:"Gece"};function Cg(a){qo=a.seed*7919;let e=13,t=[];for(let v=0;v<e;v++){let g=v/e*Math.PI*2,b=a.R*Pe(.72,1.28);t.push(new R(Math.cos(g)*b,0,Math.sin(g)*b*1.12))}let i=new aa(t,!0,"catmullrom",.5);i.arcLengthDivisions=1200;let n=i.getLength(),r=Math.round(n/2.5),s=[],o=[],l=[];for(let v=0;v<r;v++){let g=v/r,b=i.getPointAt(g),y=g*Math.PI*2;b.y=a.hill*(.5*Math.sin(y*2+1)+.3*Math.sin(y*5)+.2*Math.sin(y*3+2)),s.push(b),o.push(i.getTangentAt(g))}for(let v=0;v<r;v++){let g=o[v],b=o[(v+1)%r];l.push(Math.asin(gi.clamp(g.z*b.x-g.x*b.z,-1,1))/(n/r))}let c=l.map((v,g)=>{let b=0;for(let y=-4;y<=4;y++)b+=l[(g+y+r)%r];return b/9}),h={L:n,N:r,P:s,Tn:o,K:c,W:a.w,d:n/r,yaw:0,k:0,pitch:0};h.at=(v,g=0,b=new R)=>{v=(v%n+n)%n;let y=v/h.d,w=Math.floor(y)%r,A=(w+1)%r,D=y-Math.floor(y),z=s[w],F=s[A],O=o[w],G=o[A],B=O.x+(G.x-O.x)*D,Z=O.z+(G.z-O.z)*D;return b.set(z.x+(F.x-z.x)*D-Z*g,z.y+(F.y-z.y)*D,z.z+(F.z-z.z)*D+B*g),h.yaw=Math.atan2(B,Z),h.k=c[w],h.pitch=Math.atan2(F.y-z.y,h.d),b};let u=420,d=6.2,p=u*d/2,m=new Int32Array(u*u).fill(-1),x=new Float32Array(u*u).fill(1e12),f=(v,g,b,y)=>{if(y<0)return;let w=(g+.5)*d-p,A=(b+.5)*d-p,D=(s[y].x-w)**2+(s[y].z-A)**2;D<x[v]&&(x[v]=D,m[v]=y)};s.forEach((v,g)=>{let b=Math.floor((v.x+p)/d),y=Math.floor((v.z+p)/d);for(let w=-1;w<2;w++)for(let A=-1;A<2;A++)f((y+A)*u+b+w,b+w,y+A,g)});for(let v=0;v<2;v++){for(let g=0;g<u;g++)for(let b=0;b<u;b++){let y=g*u+b;b&&f(y,b,g,m[y-1]),g&&(f(y,b,g,m[y-u]),b&&f(y,b,g,m[y-u-1]),b<u-1&&f(y,b,g,m[y-u+1]))}for(let g=u-1;g>=0;g--)for(let b=u-1;b>=0;b--){let y=g*u+b;b<u-1&&f(y,b,g,m[y+1]),g<u-1&&(f(y,b,g,m[y+u]),b&&f(y,b,g,m[y+u-1]),b<u-1&&f(y,b,g,m[y+u+1]))}}return h.near=(v,g)=>{let b=Math.max(0,Math.min(u-1,Math.floor((v+p)/d))),y=Math.max(0,Math.min(u-1,Math.floor((g+p)/d))),w=m[y*u+b],A=1e12,D=0;for(let z=-4;z<=4;z++){let F=(w+z+r)%r,O=(s[F].x-v)**2+(s[F].z-g)**2;O<A&&(A=O,D=F)}return[Math.sqrt(A),D]},h}function lr(a,e,t,i,n,r=i){let s=[],o=[],l=[],c=new R;for(let u=0;u<=a.N;u++){let d=u*a.d;if(a.at(d,e,c),s.push(c.x,c.y+i,c.z),a.at(d,t,c),s.push(c.x,c.y+r,c.z),o.push(0,d/n,1,d/n),u<a.N){let p=u*2;l.push(p,p+1,p+2,p+1,p+3,p+2)}}let h=new at;return h.setAttribute("position",new De(s,3)),h.setAttribute("uv",new De(o,2)),h.setIndex(l),h.computeVertexNormals(),h}function Pg(a,e){var l;let n=Wi(1024,1024),r=Wi(1024,1024),s=c=>c/a.w*1024;n.fillStyle=e?"#8f979f":"#2b2d31",n.fillRect(0,0,1024,1024),r.fillStyle="#fff",r.fillRect(0,0,1024,1024);let o=(l=vi[e?"karz":"asf"])==null?void 0:l.image;if(o){for(let c=0;c<3;c++)for(let h=0;h<3;h++)n.drawImage(o,c*1024/3,h*1024/3,1024/3+1,1024/3+1);n.fillStyle=e?"rgba(226,232,240,.62)":"rgba(58,59,62,.38)",n.fillRect(0,0,1024,1024)}for(let c=0;c<26;c++){let h=Et()*1024,u=Et()*1024,d=Pe(60,220),p=n.createRadialGradient(h,u,0,h,u,d),m=e?90:Et()<.5?20:120;p.addColorStop(0,`rgba(${m},${m},${m+3},.10)`),p.addColorStop(1,`rgba(${m},${m},${m+3},0)`),n.fillStyle=p,n.fillRect(0,0,1024,1024)}for(let c=0;c<a.lanes;c++)for(let h of[-.78,.78]){let u=(c+.5)/a.lanes*1024+s(h),d=n.createLinearGradient(u-34,0,u+34,0),p=e?"60,66,74":"12,13,15";d.addColorStop(0,`rgba(${p},0)`),d.addColorStop(.5,`rgba(${p},${e?.72:.26})`),d.addColorStop(1,`rgba(${p},0)`),n.fillStyle=d,n.fillRect(u-34,0,68,1024)}if(n.fillStyle=e?"rgba(255,255,255,.35)":"#dfe3e6",n.fillRect(s(.45),0,s(.14),1024),n.fillRect(1024-s(.59),0,s(.14),1024),a.lanes===2)n.fillStyle="#e2e6e8",e&&(n.globalAlpha=.4),n.fillRect(1024/2-s(.2),0,s(.12),1024),n.fillRect(1024/2+s(.08),0,s(.12),1024),n.globalAlpha=1;else for(let c=1;c<a.lanes;c++){let h=c/a.lanes*1024;n.fillStyle="#e8eaec",c===a.lanes/2?(n.fillRect(h-s(.17),0,s(.1),1024),n.fillRect(h+s(.07),0,s(.1),1024)):n.fillRect(h-s(.07),0,s(.14),1024*.42)}if(!e)for(let c=0;c<9e3;c++){let h=Pe(40,90);n.fillStyle=`rgba(${h},${h},${h},.5)`,n.fillRect(Et()*1024,Et()*1024,Pe(1,3),Pe(1,3))}for(let c=0;c<46;c++){let h=Et()*1024,u=Et()*1024,d=Pe(40,190),p=r.createRadialGradient(0,0,0,0,0,d);p.addColorStop(0,"rgba(30,30,30,.9)"),p.addColorStop(1,"rgba(30,30,30,0)"),r.save(),r.translate(h,u),r.scale(.5,1.6),r.fillStyle=p,r.fillRect(-d,-d,2*d,2*d),r.restore()}return[rn(n,1,1),rn(r,0,1)]}var Ih='"Yu Gothic","Noto Sans CJK JP",sans-serif';function $d(a,e,t,i,n){let r=Cg(e),s=new vt,o=[];a.add(s);let l=e.ad==="Tokyo",c=!!e.den,h=e.tip==="bogaz",u=e.tip==="kapa",d=e.tip==="yayla",p=e.ad==="Kar geçidi",m=t==="yagmur",x=p||t==="kar"&&!l&&!c&&!u,f=i==="gece",v={gunduz:{t:3110088,h:12573938,s:16774111,i:3.1,a:1,e:46,z:215},aksam:{t:3496092,h:16758903,s:16756838,i:5.2,a:1.15,e:17,z:232},gece:{t:330004,h:l?3810384:1385276,s:10336511,i:l?.25:.55,a:l?.42:.34,e:42,z:200}}[i],g={acik:0,bulut:.45,yagmur:.62,sis:.75,kar:.6}[t],b=new he(f?l?1841200:1120806:i==="aksam"?12032658:11187904),y=new he(v.t).lerp(b,g),w=new he(v.h).lerp(b,g),A=new R().setFromSphericalCoords(1,gi.degToRad(90-v.e),gi.degToRad(v.z)),D=vi[f?"":t!=="acik"?"g_bulut":i==="aksam"?"g_aksam2":"g_gunduz"],z=f?1:t==="sis"?.95:t!=="acik"?i==="aksam"?.55:.8:i==="aksam"?.62:1;if(D){let S=Rg(D);t!=="acik"&&S.lerp(b,.5),w.copy(S).multiplyScalar(z),i==="aksam"&&w.multiply(new he(1.22,.82,.6))}let F=t==="acik"&&i==="aksam"?new R().setFromSphericalCoords(1,gi.degToRad(85),gi.degToRad(v.z)):A,O=D?new Ue(new Ti(2600,48,24),new Kt({side:nr,depthWrite:!1,fog:!1,uniforms:{m:{value:D},b:{value:w},s:{value:F},sc:{value:new he(v.s)},q:{value:new R(Math.atan2(A.z,A.x),t!=="acik"?.467:i==="aksam"?.612:.595,z)},wr:{value:i==="aksam"?new R(1.22,.8,.56):new R(1,1,1)},g:{value:1-g},y:{value:t==="sis"?.5:t==="kar"?.22:.035}},vertexShader:"varying vec3 d;void main(){d=position;gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);}",fragmentShader:`varying vec3 d;uniform sampler2D m;uniform vec3 b,s,sc,q,wr;uniform float g,y;
void main(){vec3 v=normalize(d);float e=asin(clamp(v.y,-1.,1.))*57.29578;vec2 u=vec2((atan(v.z,v.x)-q.x)/6.2831853+q.y,1.-(90.-max(e,-2.))/93.6);
vec3 c=texture2D(m,u).rgb;c=mix(vec3(dot(c,vec3(.3,.6,.1))),c,.88);c=c*(.85+.9*c*c)*q.z;float k=max(dot(v,s),0.);
c*=mix(vec3(1.),wr,smoothstep(.75,.0,v.y));c+=sc*(pow(k,1800.)*26.+pow(k,220.)*1.6+pow(k,18.)*.16)*g;c=mix(b,c,smoothstep(-.012,y,v.y));gl_FragColor=vec4(c,1.);
#include <tonemapping_fragment>
#include <colorspace_fragment>
}`})):new Ue(new Ti(2600,48,24),new Kt({side:nr,depthWrite:!1,fog:!1,uniforms:{a:{value:y},b:{value:w},s:{value:A},sc:{value:new he(v.s)},n:{value:f?1:0},c:{value:t==="acik"?.45:t==="bulut"?1:.9},g:{value:1-g}},vertexShader:"varying vec3 d;void main(){d=position;gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);}",fragmentShader:`varying vec3 d;uniform vec3 a,b,s,sc;uniform float n,c,g;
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
}`}));a.add(O),o.push((S,U)=>O.position.set(U.x,0,U.z)),a.fog=new go(w.clone().multiplyScalar(f?.75:.96),{acik:l?.0011:85e-5,bulut:.0012,yagmur:.0021,sis:.0085,kar:.0042}[t]),a.add(new Lo(w.clone().lerp(new he(16777215),.35),new he(l?2760752:x?12109008:4868660),v.a*(D?.55:1.25)));let G=new ir(v.s,v.i*(1-g*.82)),B=G.shadow.camera;G.castShadow=!0,G.shadow.mapSize.set(2048,2048),B.left=-62,B.right=62,B.top=62,B.bottom=-62,B.far=420,G.shadow.bias=-4e-4,G.shadow.normalBias=.05,a.add(G,G.target),o.push((S,U,I)=>{G.target.position.copy(I),G.position.copy(I).addScaledVector(A,190)});{let S=new _n,U=new Ue(new Qi(2500,24),new ft({color:l?657936:x?12963542:f?329482:3620908}));if(S.add(new Ue(O.geometry,O.material)),U.rotation.x=-Math.PI/2,U.position.y=-3,S.add(U),l)for(let T=0;T<70;T++){let _=Pe(0,6.28),k=new Ue(new lt(Pe(3,10),Pe(2,22),Pe(3,10)),new ft({color:new he().setHSL([.92,.55,.08,.62,.75][T%5],.9,.55).multiplyScalar(Pe(1.5,5)*(f?1:.15))}));k.position.set(Math.cos(_)*60,Pe(3,34),Math.sin(_)*60),S.add(k)}let I=new Fn(n),M=I.fromScene(S,.02,.1,3e3);I.dispose(),S.traverse(T=>{var _,k;(_=T.geometry)==null||_.dispose(),(k=T.material)==null||k.dispose()}),a.environment=M.texture,a.userData.ort=M,a.environmentIntensity=f?l?.75:.5:i==="aksam"?1.05:.95}let Z=(S,U,I)=>{let M=vi[S].clone();return M.repeat.set(U,I),M.needsUpdate=!0,M},[j,q]=Pg(e,x),W=new Ue(lr(r,-e.w/2,e.w/2,0,e.w),new Ve({map:j,roughnessMap:m?q:null,normalMap:vi.asfn?Z("asfn",3,3):null,normalScale:new fe(m?.25:.8,m?.25:.8),roughness:m?.42:.88,metalness:m?.12:0,color:m?9409434:x?16777215:new he(1.12,1.12,1.14),envMapIntensity:m?1.5:.8,transparent:m&&l,opacity:m&&l?.8:1}));W.receiveShadow=!0,W.renderOrder=1,s.add(W);let re=new $e,ne=new yi,ge=new R,Ee=new R,ae=new Mi,X=new R,xe=(S,U)=>{let I=new Map;for(let M of S){let T=Math.floor(M[0]/U),_=Math.floor(M[2]/U),k=T+","+_;I.has(k)||I.set(k,[[],(T+.5)*U,(_+.5)*U]),I.get(k)[0].push(M)}return I.values()},ie=(S,U,I,M=1)=>{let T=new jr(S,U,I.length);return I.forEach((_,k)=>{re.compose(Ee.set(_[0],_[1],_[2]),ne.setFromEuler(ae.set(0,_[3]||0,0)),ge.set(_[4]??1,_[5]??_[4]??1,_[6]??_[4]??1)),T.setMatrixAt(k,re),_.c&&T.setColorAt(k,_.c)}),T.castShadow=T.receiveShadow=!!M,T.frustumCulled=!1,s.add(T),T};l?ue():E();function ue(){let S=new vt;S.scale.y=-1,m&&s.add(S);let U=ee=>{if(m){let be=ee.clone();be.castShadow=be.receiveShadow=!1,S.add(be)}return ee},I=new Ue(new Qi(1500,40),new Ve({color:789521,roughness:.7}));I.rotation.x=-Math.PI/2,I.position.y=m?-200:-.12,s.add(I);let M=Wi(128,128);M.fillStyle="#45474e",M.fillRect(0,0,128,128),M.strokeStyle="#30323a",M.lineWidth=3,M.strokeRect(0,0,64,64),M.strokeRect(64,64,64,64);let T=rn(M,1,1);T.repeat.set(3,1);for(let ee of[1,-1]){let be=e.w/2*ee,ye=(e.w/2+6)*ee,V=new Ue(lr(r,Math.min(be,ye),Math.max(be,ye),.16,3),new Ve({map:T,roughness:m?.32:.8}));V.receiveShadow=!0,s.add(V),s.add(new Ue(lr(r,be,be+.001,0,3,.16),new Ve({color:9277591,side:wt})));for(let me of[.55,.9])s.add(new Ue(lr(r,ee*(e.w/2+.45),ee*(e.w/2+.45)+.001,me,4,me+.07),new Ve({color:13225684,metalness:.6,roughness:.35,side:wt})))}let _=[0,1,2].map(ee=>{let be=Wi(512,512),ye=[10,8,14][ee],V=[16,12,18][ee];be.fillStyle="#000",be.fillRect(0,0,512,512);for(let me=0;me<ye;me++)for(let we=0;we<V;we++){if(Et()<(ee===2?.42:.55))continue;let N=512/ye,ze=512/V,Te=Et()<.7?Pe(32,48):Et()<.6?Pe(195,215):Pe(300,335),Ae=me*N+N*.14,Be=we*ze+ze*.2,Ie=N*(ee===1?.8:.72),it=ze*.55,Pt=Pe(.22,.95),Qt=Pe(35,80),Rt=Pe(50,74),st=be.createLinearGradient(0,Be,0,Be+it);st.addColorStop(0,`hsla(${Te},${Qt}%,${Rt+12}%,${Pt})`),st.addColorStop(1,`hsla(${Te},${Qt}%,${Rt-26}%,${Pt*.8})`),be.fillStyle=st,be.fillRect(Ae,Be,Ie,it),be.fillStyle="rgba(0,0,0,.5)",Et()<.5&&be.fillRect(Ae,Be,Ie*Pe(.15,.4),it),Et()<.35&&be.fillRect(Ae,Be,Ie,it*Pe(.2,.5)),be.fillStyle="#000",be.fillRect(Ae+Ie*.48,Be,2,it),be.fillRect(Ae,Be+it*.7,Ie,1.5)}return rn(be,1,1)}),k=[[],[],[]],C=[],Y=(ee,be,ye)=>r.near(ee,be)[0]>e.w/2+5+ye;for(let ee=0;ee<r.L;){let be=Pe(11,22);for(let ye of[1,-1])for(let V=0;V<3;V++){let me=Pe(12,20),we=e.w/2+6.4+me/2+V*24;r.at(ee+V*6,ye*we,X);let N=r.yaw;if(!Y(X.x,X.z,me*.45))continue;let ze=V===0?Pe(11,34):V===1?Pe(26,70):Pe(48,130);k[Math.floor(Et()*3)].push([X.x,ze/2,X.z,N,me,ze,be*.94]),V===0&&C.push([ee,ye,ze,be])}ee+=be}k.forEach((ee,be)=>{let ye=new Ve({color:[1776935,2302251,1448482][be],roughness:.55,metalness:.25,emissive:16777215,emissiveMap:_[be],emissiveIntensity:f?1.15:.05});f||ye.color.multiplyScalar(6),ye.onBeforeCompile=V=>{V.vertexShader=V.vertexShader.replace("#include <uv_vertex>",`#include <uv_vertex>
vec3 sc=vec3(length(instanceMatrix[0].xyz),length(instanceMatrix[1].xyz),length(instanceMatrix[2].xyz));vec2 bu=abs(normal.x)>.5?vec2(position.z*sc.z,position.y*sc.y):vec2(position.x*sc.x,position.y*sc.y);
float sd=fract(sin(dot(instanceMatrix[3].xz,vec2(12.9,78.2)))*43758.5);vEmissiveMapUv=abs(normal.y)>.5?vec2(0.):(bu/vec2(21.,37.)+floor(sd*vec2(9.,7.))/vec2(10.,16.));`)},U(ie(new lt(1,1,1),ye,ee))});let L=Wi(2048,1024);for(let ee=0;ee<8;ee++){let be=[350,24,200,42,205,0,300,160][ee],ye=ee%2*1024,V=(ee>>1)*256,me=[1,0,1,0,1,0,1,0][ee],we=L.createLinearGradient(0,V+70,0,V+256);L.save(),L.beginPath(),L.rect(ye,V,1024,256),L.clip(),we.addColorStop(0,me?"#cfe0ea":"#e8b878"),we.addColorStop(.55,me?"#8fa3b0":"#a8713a"),we.addColorStop(1,"#2a1c14"),L.fillStyle=we,L.fillRect(ye,V+60,1024,196);for(let Te=0;Te<3;Te++){let Ae=V+118+Te*34;L.fillStyle="rgba(30,20,14,.55)",L.fillRect(ye,Ae+22,1024,4);for(let Be=ye+6;Be<ye+1020;){let Ie=Pe(7,20),it=Pe(10,21);L.fillStyle=`hsla(${Pe(0,360)},${Pe(25,70)}%,${Pe(28,62)}%,.8)`,L.fillRect(Be,Ae+22-it,Ie,it),Be+=Ie+Pe(1,5)}}for(let Te=0;Te<7;Te++){let Ae=ye+Pe(20,1e3),Be=Pe(.85,1.1);L.fillStyle=`rgba(12,9,12,${Pe(.7,.95)})`,L.beginPath(),L.ellipse(Ae,V+142,8*Be,10*Be,0,0,7),L.fill(),L.beginPath(),L.roundRect(Ae-16*Be,V+153,32*Be,110,11),L.fill()}for(let Te=0;Te<5;Te++)L.fillStyle="rgba(255,250,235,.9)",L.fillRect(ye+90+Te*205,V+72,70,5);L.fillStyle="#0c0d11";for(let Te=0;Te<=6;Te++)L.fillRect(ye+Te*170-4,V+60,8,196);L.fillRect(ye,V+238,1024,18),L.fillStyle="rgba(255,255,255,.05)";for(let Te=0;Te<6;Te++)L.beginPath(),L.moveTo(ye+Te*170+40,V+60),L.lineTo(ye+Te*170+90,V+60),L.lineTo(ye+Te*170+40,V+256),L.lineTo(ye+Te*170-10,V+256),L.fill();let N=L.createLinearGradient(0,V,0,V+62);N.addColorStop(0,`hsl(${be},80%,44%)`),N.addColorStop(1,`hsl(${be},85%,30%)`),L.fillStyle=N,L.fillRect(ye,V,1024,62),L.fillStyle=`hsl(${be},90%,72%)`,L.fillRect(ye,V+58,1024,4),L.fillStyle="#fff",L.font="800 46px "+Ih,L.textAlign="center",L.textBaseline="middle";let ze=["ラーメン","居酒屋","コンビニ","喫茶店","薬局","焼肉","カラオケ","本屋"][ee];L.fillText(ze,ye+300,V+32),L.font="700 26px Arial",L.fillText(["RAMEN 24H","IZAKAYA","MART 24","COFFEE","DRUG STORE","YAKINIKU","KARAOKE","BOOKS"][ee],ye+740,V+33),L.restore()}let Q=ee=>r.yaw+(ee>0?Math.PI/2:-Math.PI/2),$=e.w/2+6.4,le=new ft({map:rn(L),color:f?16777215:10068136});le.onBeforeCompile=ee=>{ee.vertexShader=ee.vertexShader.replace("#include <uv_vertex>",`#include <uv_vertex>
float sd=floor(fract(sin(dot(instanceMatrix[3].xz,vec2(12.9,78.2)))*43758.5)*8.);vMapUv=vec2((uv.x+mod(sd,2.))/2.,1.-(1.-uv.y+floor(sd/2.))/4.);`)},U(ie(new _t(1,1),le,C.map(ee=>(r.at(ee[0],ee[1]*($-.06),X),[X.x,2.16,X.z,Q(ee[1]),ee[3]*.92,4,1])),0));let _e=["東京","ラーメン","カラオケ","ホテル","寿司","居酒屋","薬","ゲーム","銀座","焼肉","渋谷","喫茶"],ve=Wi(1536,512);_e.forEach((ee,be)=>{let ye=[345,190,48,320,12,210,130,280,50,0,175,30][be],V=be*128,me=be%3===0,we=ee.length,N=Math.min(100,470/we);ve.fillStyle="#0a0a12",ve.fillRect(V,0,128,512),ve.fillStyle=me?`hsl(${ye},90%,46%)`:"#0d0d16",ve.fillRect(V+6,6,116,500),ve.strokeStyle=`hsl(${ye},100%,65%)`,ve.lineWidth=7,ve.strokeRect(V+9,9,110,494),ve.fillStyle=me?"#fff":`hsl(${ye},100%,70%)`,ve.font=`800 ${N}px ${Ih}`,ve.textAlign="center",ve.textBaseline="middle",[...ee].forEach((ze,Te)=>ve.fillText(ze,V+64,256+(Te-(we-1)/2)*N*1.02))});let Ce=new ft({map:rn(ve),side:wt,color:new he(1,1,1).multiplyScalar(f?1.5:.9)});Ce.onBeforeCompile=ee=>{ee.vertexShader=ee.vertexShader.replace("#include <uv_vertex>",`#include <uv_vertex>
float sd=floor(fract(sin(dot(instanceMatrix[3].xz,vec2(39.3,11.1)))*43758.5)*12.);vMapUv=vec2((uv.x+sd)/12.,uv.y);`)};let Oe=[];for(let ee of C)for(let be=0;be<(Et()<.75?1:2);be++){let ye=Pe(5,Math.min(13,ee[2]*.55));r.at(ee[0]+Pe(-.35,.35)*ee[3],ee[1]*($-ye*.125-.1),X),Oe.push([X.x,Pe(4.6,5.6)+ye/2+be*ye,X.z,r.yaw+Math.PI,ye*.25,ye,1])}U(ie(new _t(1,1),Ce,Oe,0));let He=nn([new Dt(.07,.11,7.4,8).translate(0,3.7,0),new lt(2.4,.08,.12).translate(-1.15,7.4,0)]),We=[];for(let ee=0;ee<r.L;ee+=27)for(let be of[1,-1])r.at(ee+(be>0?0:13),be*(e.w/2+.9),X),We.push([X.x,0,X.z,r.yaw+(be>0?Math.PI:0),1]);if(U(ie(He,new Ve({color:3816773,metalness:.6,roughness:.4}),We,0)),U(ie(new lt(.75,.08,.26).translate(-2.1,7.34,0),new ft({color:f?new he(4,3.5,2.8):8947848}),We,0)),f){let ee=Wi(128,128),be=ee.createRadialGradient(64,64,0,64,64,64);be.addColorStop(0,"rgba(255,226,180,.55)"),be.addColorStop(1,"rgba(255,200,140,0)"),ee.fillStyle=be,ee.fillRect(0,0,128,128),ie(new _t(1,1).rotateX(-Math.PI/2),new ft({map:rn(ee),transparent:!0,blending:Do,depthWrite:!1,opacity:.5}),We.map(ye=>[ye[0]-Math.cos(ye[3])*2.6,.03,ye[2]+Math.sin(ye[3])*2.6,0,15]),0).renderOrder=3}[["渋谷","Shibuya"],["銀座","Ginza"],["新宿","Shinjuku"],["上野","Ueno"],["東京","Tokyo"]].forEach((ee,be)=>{let ye=Wi(1024,320);ye.fillStyle="#0d6b47",ye.fillRect(0,0,1024,320),ye.strokeStyle="#fff",ye.lineWidth=8,ye.strokeRect(12,12,1e3,296),ye.fillStyle="#fff",ye.textAlign="center",ye.font="800 104px "+Ih,ye.fillText(ee[0],340,150),ye.font="600 62px Arial",ye.fillText(ee[1],340,250),ye.font="800 150px Arial",ye.fillText("↑",800,210);let V=e.w+3,me=new vt,we=new Ve({color:7041144,metalness:.6,roughness:.4}),N=rn(ye);for(let Ae of[1,-1]){let Be=new Ue(new Dt(.16,.2,7.6,10),we);Be.position.set(Ae*V/2,3.8,0),me.add(Be)}let ze=new Ue(new lt(V,.3,.3),we);ze.position.y=7.5,me.add(ze);let Te=new Ue(new _t(6.6,2.1),new Ve({map:N,emissive:16777215,emissiveMap:N,emissiveIntensity:f?.75:.1}));Te.position.set(-V/4+.6,6.5,-.2),Te.rotation.y=Math.PI,me.add(Te),r.at(140+be*r.L/5,0,X),me.position.copy(X),me.rotation.y=r.yaw,s.add(me),m&&S.add(me.clone())});let Le=(ee,be,ye)=>{let V=be.clone().sub(ee),me=V.length(),we=new lt(ye,me,ye);return we.applyQuaternion(new yi().setFromUnitVectors(new R(0,1,0),V.normalize())),we.translate((ee.x+be.x)/2,(ee.y+be.y)/2,(ee.z+be.z)/2)},Xe=[],J=ee=>58*Math.pow(1-ee/333,2.1)+2.2*(1-ee/333)+.8,ce=[0,22,42,60,77,92,106,119,131,142,152,162,172,182,192,202,212,222,232,242,252,262,272],oe=(ee,be)=>{let ye=J(be),V=ee*Math.PI/2+Math.PI/4;return new R(Math.cos(V)*ye,be,Math.sin(V)*ye)};for(let ee=0;ee<ce.length-1;ee++)for(let be=0;be<4;be++)Xe.push(Le(oe(be,ce[ee]),oe(be,ce[ee+1]),1.5),Le(oe(be,ce[ee+1]),oe(be+1,ce[ee+1]),.8)),ee&&Xe.push(Le(oe(be,ce[ee]),oe(be+1,ce[ee+1]),.7),Le(oe(be+1,ce[ee]),oe(be,ce[ee+1]),.7));Xe.push(new Dt(.5,1.1,60,6).translate(0,302,0));let Se=new vt;Se.add(new Ue(nn(Xe),new ft({color:f?new he(2.1,.62,.16):14174506})),new Ue(nn([new lt(27,11,27).translate(0,148,0),new Dt(6.5,6.5,9,12).translate(0,246,0)]),new ft({color:f?new he(1.7,1.5,1.25):15263976}))),s.add(Se),m&&S.add(Se.clone())}function E(){let I=new _t(2500,2500,190,190).rotateX(-Math.PI/2),M=I.attributes.position,T=[],_=new he,k=(V,me,we)=>Math.hypot(V,me/1.12)>Math.hypot(r.P[we].x,r.P[we].z/1.12),C=(V,me)=>{let[we,N]=r.near(V,me),ze=r.P[N].y,Te=(Gn(V*.0045+9,me*.0045+3)-.42)*(x?150:h?120:c?70:u?74:d?190:88)+(Gn(V*.02,me*.02)-.5)*7,Ae=c&&k(V,me,N)?cs(we,e.w/2+3,e.w/2+46):cs(we,e.w/2+12,e.w/2+(c?60:72));return c&&(Te=k(V,me,N)?-36:Math.abs(Te)*1.1+6),(ze-.3)*(1-Ae)+(Te+(c&&Te<0?0:ze*.6+6))*Ae},Y=(x?[14674160,12175316,8226705]:c?[9144910,10852962,12035722]:i==="aksam"?[6056492,4149798,7035962]:[5204780,3559722,7168836]).map(V=>new he(V));for(let V=0;V<M.count;V++){let me=M.getX(V),we=M.getZ(V);M.setY(V,C(me,we)),_.copy(Y[0]).lerp(Y[1],gi.clamp(Gn(me*.03,we*.03)*1.7-.35,0,1)),T.push(_.r,_.g,_.b)}I.computeVertexNormals();let L=I.attributes.normal;for(let V=0;V<M.count;V++){let me=cs(1-L.getY(V),.1,.3);T[V*3]+=(Y[2].r-T[V*3])*me,T[V*3+1]+=(Y[2].g-T[V*3+1])*me,T[V*3+2]+=(Y[2].b-T[V*3+2])*me}I.setAttribute("color",new De(T,3));let Q=[];for(let V=0;V<M.count;V++){let me=M.getX(V),we=M.getZ(V),N=r.near(me,we)[0];Q.push(gi.clamp(Gn(me*.03,we*.03)*2.4-.75+(N<16?.5:0),0,1),cs(1-L.getY(V),c?.06:.12,c?.2:.32),.78+.44*Gn(me*.011+4,we*.011))}I.setAttribute("mk",new De(Q,3)),I.deleteAttribute("color");let $=(V,me,we,N,ze)=>{let Te=new Ve({map:vi[V],roughness:1,envMapIntensity:.7,...N});return Te.onBeforeCompile=Ae=>{Object.assign(Ae.uniforms,{t2:{value:vi[me]},t3:{value:vi[we]}}),Ae.vertexShader=Ae.vertexShader.replace("#include <common>",`#include <common>
varying vec3 wP,vK;${ze?"attribute vec3 mk;":""}`).replace("#include <begin_vertex>",`#include <begin_vertex>
wP=(modelMatrix*vec4(position,1.)).xyz;vK=${ze?"mk":"vec3(uv.x,0.,1.)"};`),Ae.fragmentShader=Ae.fragmentShader.replace("#include <common>",`#include <common>
varying vec3 wP,vK;uniform sampler2D t2,t3;
vec3 iki(sampler2D t,vec2 p){return mix(texture2D(t,p).rgb,texture2D(t,p.yx*.27+.37).rgb,.45);}`).replace("#include <map_fragment>",`vec3 A=iki(map,wP.xz*.30),B=iki(t2,wP.xz*.24),K=iki(t3,vec2(wP.x+wP.z,wP.y*1.3)*.09);
float w=vK.x;${ze?"":`w=smoothstep(.25,.8,${ze===0?"vK.x":"1.-vK.x"}+(A.g-.25)*.9);`}vec3 G=mix(A,B,smoothstep(.35,.65,w+(A.g-B.g)*.5));G=mix(G,K,vK.y);diffuseColor.rgb*=G*vK.z;`)},Te.customProgramCacheKey=()=>"zemin"+ze,Te},le=x?["karz","karz","kaya",{color:16054527}]:u?["kuru","kuru","kaya",{color:new he(1.75,1.42,1.05)}]:d?["yes","orm","kaya",{color:new he(.78,1.12,.5)}]:c?["kuru","yes","kaya",{color:new he(1.15,1.1,1)}]:["orm","yes","kaya",{color:i==="aksam"?new he(.85,.78,.55):new he(.72,.85,.55)}],_e=new Ue(I,$(...le,1));_e.receiveShadow=!0,s.add(_e);let ve=(V,me)=>{let we=13.157894736842104,N=(V+2500/2)/we,ze=(me+2500/2)/we,Te=Math.floor(N),Ae=Math.floor(ze);if(Te<0||Ae<0||Te>=190||Ae>=190)return 0;let Be=N-Te,Ie=ze-Ae,it=(st,mi)=>M.getY(mi*191+st),Pt=it(Te,Ae+1),Qt=it(Te+1,Ae);if(Be+Ie<1){let st=it(Te,Ae);return st+(Qt-st)*Be+(Pt-st)*Ie}let Rt=it(Te+1,Ae+1);return Rt+(Pt-Rt)*(1-Be)+(Qt-Rt)*(1-Ie)};for(let V of[1,-1]){let me=e.w/2*V,we=(e.w/2+3.4)*V,N=new Ue(V>0?lr(r,me,we,-.01,3,-.6):lr(r,we,me,-.6,3,-.01),$(x?"karz":c||u?"kuru":"orm",x?"karz":u?"kuru":"yes","kaya",{color:x?16054527:u?new he(1.7,1.4,1.05):c?new he(1.35,1.25,1.1):new he(.85,.82,.66)},V>0?0:null));N.receiveShadow=!0,s.add(N)}let Ce={camb:[6.3,14.2,.24],fidan:[5.5,8.91,.2],fidk:[5.5,8.91,.2],ada:[4.64,3.44,.12],jak:[25.68,19.66,.3]},Oe={},He=(V,me,we)=>{let[N,ze]=r.near(V,me);if(N<e.w/2+(we?6:4.2))return;let Te=ve(V,me)-.12;if(c&&(Te<-4||k(V,me,ze)&&N>14))return;let Ae=Et(),Be,Ie;if(h&&!we&&N<24&&Ae>.3||d&&(Gn(V*.011+5,me*.011)<(N<60?.6:.53)||N<20&&Ae>.35))return;x?(Be="fidk",Ie=Pe(.8,1.9)):u?(Be="ada",Ie=Pe(.4,1.05)):c?(Be=Ae<.84?"ada":"fidan",Ie=Be==="ada"?Pe(.8,1.7):Pe(.7,1.3)):(Be=Ae<.4?"camb":Ae<.93||N<20?"fidan":"jak",Ie=Be==="camb"?Pe(.85,1.45):Be==="fidan"?Pe(.55,1.55):Pe(.5,.8));let it=Pe(.8,1.12)*(1-.3*cs(N,12,40)),Pt=new he(it,it,it*Pe(.92,1.04));i==="aksam"&&Be==="jak"&&Pt.multiply(new he(1.9,1,.35)),Be==="ada"&&Pt.multiply(new he(1.05,1,.95)),(Oe[Be]||=[]).push([V,Te,me,Ie,Ie*Pe(.92,1.1),Et()*8,Pt])};for(let V=0;V<r.L;V+=2.1)for(let me of[1,-1])for(let we=0;we<5;we++)Et()>(u?.07:h?.14:c?we?.2:.3:1)||(r.at(V+Pe(-2,2),me*(e.w/2+4.4+Math.pow(Et(),1.5)*(12+we*18)),X),He(X.x,X.z));for(let V=0;V<(u?1100:h?1500:c?1600:7e3);V++)He(Pe(-900,900),Pe(-950,950),1);let We=`attribute vec4 ek;uniform vec3 olc,gun;varying vec4 vC;varying vec2 vQ;varying float vG;
vec3 levha(vec3 bak,out vec3 nn){vec3 o=vec3(instanceMatrix[3].x,0.,instanceMatrix[3].z);vec3 d=normalize(vec3(bak.x,0.,bak.z)-o);vec3 sag=vec3(d.z,0.,-d.x);
float a=mod(atan(d.x,d.z)/6.2831853*8.+ek.x,8.),i=floor(a),f=a-i;vec2 k0=vec2(mod(i,4.),floor(i/4.)),k1;float j=mod(i+1.,8.);k1=vec2(mod(j,4.),floor(j/4.));
vec2 q=vec2(.5+position.x*.992,1.-position.y);vC=vec4((k0+q)*vec2(.25,.5),(k1+q)*vec2(.25,.5));vC.yw=1.-vC.yw;vG=smoothstep(.44,.56,f);vQ=position.xy;
nn=normalize(sag*position.x*1.5+d*.75+vec3(0.,.25+position.y*.6,0.));return sag*position.x*olc.x+vec3(0.,position.y*olc.y,0.);}`,Le="varying vec4 vC;varying vec2 vQ;varying float vG;",Xe=`vec4 k1=texture2D(map,vC.xy),k2=texture2D(map,vC.zw),kt=vG>fract(52.9829189*fract(dot(gl_FragCoord.xy,vec2(.06711056,.00583715))))?k2:k1;
{vec2 dx=dFdx(vC.xy)*vec2(1280.),dy=dFdy(vC.xy)*vec2(1280.);float mp=max(0.,.5*log2(max(dot(dx,dx),dot(dy,dy))));kt.a*=1.+mp*.35;}`;for(let V in Oe){let me=Oe[V],[we,N]=Ce[V],ze=new _t(1,1).translate(0,.5,0),Te={olc:{value:new R(we,N,0)},gun:{value:A},gk:{value:w.clone().lerp(new he(v.s),i==="aksam"&&t==="acik"?.55:.1).multiplyScalar(f?.35:i==="aksam"?.95:.5)}},Ae=new ts({map:vi[V],alphaTest:.42,side:wt});Ae.alphaToCoverage=!0,Ae.onBeforeCompile=Ie=>{Object.assign(Ie.uniforms,Te),Ie.vertexShader=Ie.vertexShader.replace("#include <common>",`#include <common>
`+We).replace("#include <beginnormal_vertex>","vec3 nn;vec3 lp=levha(cameraPosition,nn);vec3 objectNormal=nn;").replace("#include <begin_vertex>","vec3 transformed=lp;"),Ie.fragmentShader=Ie.fragmentShader.replace("#include <common>",`#include <common>
`+Le).replace("#include <map_fragment>",Xe+`diffuseColor*=vec4(kt.rgb*${x?"1.7":"1.75"},kt.a);`).replace("#include <normal_fragment_begin>","vec3 normal=normalize(vNormal);vec3 nonPerturbedNormal=normal;").replace("#include <lights_fragment_end>",`#include <lights_fragment_end>
reflectedLight.indirectDiffuse+=diffuseColor.rgb*gk;reflectedLight.directDiffuse*=.8;`).replace("uniform vec3 diffuse;","uniform vec3 diffuse,gk;")};let Be=new qr({depthPacking:Ed,map:vi[V],alphaTest:.4,side:wt});Be.onBeforeCompile=Ie=>{Object.assign(Ie.uniforms,Te),Ie.vertexShader=Ie.vertexShader.replace("#include <common>",`#include <common>
`+We).replace("#include <begin_vertex>","vec3 nn;vec3 transformed=levha(instanceMatrix[3].xyz+gun*100.,nn);"),Ie.fragmentShader=Ie.fragmentShader.replace("#include <common>",`#include <common>
`+Le).replace("#include <map_fragment>",Xe+"diffuseColor.a*=kt.a;")};for(let[Ie,it,Pt]of xe(me,260)){let Qt=ze.clone(),Rt=new Float32Array(Ie.length*4),st=new jr(Qt,Ae,Ie.length);st.customDepthMaterial=Be,st.castShadow=!0;let mi=1e9,ci=-1e9;Ie.forEach((Ye,kt)=>{re.makeScale(Ye[3],Ye[4],Ye[3]),re.setPosition(Ye[0],Ye[1],Ye[2]),st.setMatrixAt(kt,re),st.setColorAt(kt,Ye[6]),Rt[kt*4]=Ye[5],mi=Math.min(mi,Ye[1]),ci=Math.max(ci,Ye[1]+N*Ye[4])}),st.boundingSphere=new _i(new R(it,(mi+ci)/2,Pt),Math.hypot(185+we,(ci-mi)/2)),Qt.setAttribute("ek",new na(Rt,4)),s.add(st)}}if(!x){let V=c||u||i==="aksam"&&!d,me=new _t(2.5,.94).translate(0,.4,0),we=[];for(let Te=0;Te<r.L;Te+=.5)for(let Ae of[1,-1])for(let Be=0;Be<3;Be++){if(u&&Et()<.72)continue;r.at(Te,Ae*(e.w/2+1.7+Math.pow(Et(),1.5)*11),X);let[Ie,it]=r.near(X.x,X.z);if(Ie<e.w/2+1.5)continue;let Pt=Ie<e.w/2+3.4?Math.max(r.P[it].y-.03-(Ie-e.w/2)*.175,ve(X.x,X.z)):ve(X.x,X.z);if(Pt<-7)continue;let Qt=Pe(.35,1)*(Ie<e.w/2+3?.62:1),Rt=Pe(.75,1.2),st=[X.x,Pt-.03,X.z,0,Qt*1.1*(Et()<.5?-1:1),Qt,1];st.c=new he(Rt*2.2,Rt*2.2,Rt*2),we.push(st)}let N=new ts({map:vi[V?"otk":"ot"],alphaTest:.4,side:wt});N.alphaToCoverage=!0;let ze={value:w.clone().lerp(new he(v.s),.3).multiplyScalar(f?.3:.75)};N.onBeforeCompile=Te=>{Te.uniforms.gk=ze,Te.fragmentShader=Te.fragmentShader.replace("uniform vec3 diffuse;","uniform vec3 diffuse,gk;").replace("#include <lights_fragment_end>",`#include <lights_fragment_end>
reflectedLight.indirectDiffuse+=diffuseColor.rgb*gk;`),Te.vertexShader=Te.vertexShader.replace("#include <beginnormal_vertex>","vec3 objectNormal=vec3(0.,1.,0.);").replace("#include <begin_vertex>","vec3 oo=instanceMatrix[3].xyz,dd=normalize(vec3(cameraPosition.x-oo.x,0.,cameraPosition.z-oo.z));vec3 transformed=vec3(position.x*dd.z,position.y+sin(oo.x*3.+oo.z)*.02,-position.x*dd.x*instanceMatrix[0].x);"),Te.fragmentShader=Te.fragmentShader.replace("#include <map_fragment>",`#include <map_fragment>
diffuseColor.rgb*=mix(1.9,1.,smoothstep(0.,.45,vMapUv.y));diffuseColor.a*=smoothstep(.0,.16,vMapUv.y+diffuseColor.g*.5-.05);`).replace("#include <normal_fragment_begin>","vec3 normal=normalize(vNormal);vec3 nonPerturbedNormal=normal;")};for(let[Te,Ae,Be]of xe(we,60)){let Ie=ie(me.clone(),N,Te,0);Ie.receiveShadow=!0,Ie.frustumCulled=!0,Ie.computeBoundingSphere(),(a.userData.yakin||=[]).push([Ie,Ae,Be,215])}}let J=new Zr(1,1),ce=J.attributes.position,oe=[];for(let V=0;V<ce.count;V++){let me=.75+.5*cr(ce.getX(V)*3+5,ce.getZ(V)*3+ce.getY(V)*2);ce.setXYZ(V,ce.getX(V)*me,ce.getY(V)*me*.7,ce.getZ(V)*me)}J.computeVertexNormals();for(let V=0;V<520;V++)r.at(Pe(0,r.L),(Et()<.5?1:-1)*(e.w/2+Pe(4,24)),X),!(r.near(X.x,X.z)[0]<e.w/2+3.4)&&oe.push([X.x,Math.max(ve(X.x,X.z),-9)+.05,X.z,Pe(0,6),Pe(.25,1.4)]);ie(J,new Ve({map:vi.kaya,color:x?14279918:new he(1.2,1.15,1.05),roughness:1}),oe);let Se=[],ee=new Ve({color:12173510,metalness:.7,roughness:.38,side:wt});for(let V of[1,-1]){let me=[],we=[],N=!1,ze=0;for(let Be=0;Be<=r.N;Be++){let Ie=Be*r.d,it=V*(e.w/2+.75);r.at(Ie,it,X);let Pt=r.K[Be%r.N];if(!(c?k(X.x,X.z,Be%r.N):Math.abs(Pt)>.0032)){N=!1;continue}[.42,.52,.58,.68,.78].forEach((st,mi)=>{r.at(Ie,it+(mi%2?-.05:.02)*V,X),me.push(X.x,X.y+st,X.z)});let Rt=me.length/3-5;if(N)for(let st=0;st<4;st++)we.push(ze+st,ze+st+1,Rt+st,ze+st+1,Rt+st+1,Rt+st);ze=Rt,N=!0,Be%2===0&&(r.at(Ie,it+.1*V,X),Se.push([X.x,X.y+.25,X.z,r.yaw,1]))}if(!we.length)continue;let Te=new at;Te.setAttribute("position",new De(me,3)),Te.setIndex(we),Te.computeVertexNormals();let Ae=new Ue(Te,ee);Ae.castShadow=!0,s.add(Ae)}Se.length&&ie(new lt(.1,1.05,.12),new Ve({color:9080982,metalness:.5,roughness:.5}),Se);let be=[];for(let V=0;V<r.L;V+=25)for(let me of[1,-1])r.at(V,me*(e.w/2+.95),X),be.push([X.x,X.y+.38,X.z,r.yaw,1]);ie(new lt(.11,1.05,.05),new Ve({color:15856629,roughness:.6}),be),ie(new lt(.12,.13,.055),new ft({color:f?new he(2.4,.5,.2):12728866}),be.map(V=>[V[0],V[1]+.32,V[2],V[3],1]),0);for(let V=0;V<2;V++){let we=[],N=[],ze=1500+V*520,Te=new he(x?14674162:u?12164222:d?4880974:c?8360870:4151894).lerp(w,V?.72:.5);for(let Ie=0;Ie<=220;Ie++){let it=Ie/220*Math.PI*2,Pt=(x?420:c?170:250)*(.35+Gn(Math.cos(it)*3.2+V*9+20,Math.sin(it)*3.2+20)*1.15)*(1+V*.45);we.push(Math.cos(it)*ze,-60,Math.sin(it)*ze,Math.cos(it)*(ze+260),Pt,Math.sin(it)*(ze+260)),Ie<220&&N.push(Ie*2,Ie*2+1,Ie*2+2,Ie*2+1,Ie*2+3,Ie*2+2)}let Ae=new at;Ae.setAttribute("position",new De(we,3)),Ae.setIndex(N);let Be=new Ue(Ae,new ft({color:f?Te.multiplyScalar(.35):Te,fog:!1,side:wt,transparent:!0,depthWrite:!1,opacity:t==="sis"?0:t==="acik"?1:.22}));Be.renderOrder=-2-V,s.add(Be)}if(c){let V=Wi(512,512),me=V.createImageData(512,512),we=[];for(let Ye=0;Ye<34;Ye++){let kt=2+Math.floor(Math.pow(Et(),1.6)*30),ti=Pe(-1.1,1.1)+(Et()<.3?2:0),qt=Math.round(Math.cos(ti)*kt),ki=Math.round(Math.sin(ti)*kt);(qt||ki)&&we.push([qt,ki,Pe(0,6.28),1/Math.pow(Math.hypot(qt,ki),.95)])}let N=new Float32Array(512*512);for(let Ye=0;Ye<512;Ye++)for(let kt=0;kt<512;kt++){let ti=0;for(let[qt,ki,cn,hn]of we){let En=Math.sin((qt*kt+ki*Ye)/512*6.2831853+cn)*.5+.5;ti+=(1-Math.pow(1-En,1.6))*hn}N[Ye*512+kt]=ti}let ze=1e9,Te=-1e9;for(let Ye of N)ze=Math.min(ze,Ye),Te=Math.max(Te,Ye);for(let Ye=0;Ye<512;Ye++)for(let kt=0;kt<512;kt++){let ti=N[Ye*512+kt],qt=(Ye*512+kt)*4;me.data[qt]=128+(N[Ye*512+(kt+1)%512]-ti)*900,me.data[qt+1]=128+(N[(Ye+1)%512*512+kt]-ti)*900,me.data[qt+2]=Math.max(0,Math.min(255,(ti-ze)/(Te-ze)*255)),me.data[qt+3]=255}V.putImageData(me,0,0);let Ae=rn(V,0,1),Be=new _t(2500,2500,190,190).rotateX(-Math.PI/2),Ie=Be.attributes.position,it=new Float32Array(Ie.count);for(let Ye=0;Ye<Ie.count;Ye++)it[Ye]=-10-M.getY(Ye);Be.setAttribute("dp",new Tt(it,1));let Pt={n:{value:Ae},t:{value:0},m:{value:D||null},q:{value:new R(Math.atan2(A.z,A.x),t!=="acik"?.467:i==="aksam"?.612:.595,z)},hz:{value:w},ug:{value:F},sc:{value:new he(v.s).multiplyScalar((1-g)*(f?.25:1))},dr:{value:new he(f?133650:i==="aksam"?666693:276830)},sg:{value:new he(f?401450:i==="aksam"?2785158:3129533)},ay:{value:(f?.12:i==="aksam"?.55:.9)*(1-g*.4)},fd:{value:a.fog.density},ka:{value:D?1:0}},Qt=new Kt({uniforms:Pt,vertexShader:"attribute float dp;varying vec3 w;varying float d;void main(){d=dp;w=(modelMatrix*vec4(position,1.)).xyz;gl_Position=projectionMatrix*viewMatrix*vec4(w,1.);"+Kd.replace("KZ","-(viewMatrix*vec4(w,1.)).z")+"}",fragmentShader:`uniform sampler2D n,m;uniform float t,ay,fd,ka;uniform vec3 q,hz,ug,sc,dr,sg;varying vec3 w;varying float d;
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
}`}),Rt=new Ue(Be,Qt);Rt.position.y=-10,s.add(Rt),o.push(Ye=>Pt.t.value=Ye);let st=new Ue(new ua(1240,2600,64).rotateX(-Math.PI/2),Qt);st.geometry.setAttribute("dp",new Tt(new Float32Array(st.geometry.attributes.position.count).fill(30),1)),st.position.y=-10.2,s.add(st);let mi=[],ci=[];for(let Ye=0;Ye<90;Ye++){r.at(Pe(0,r.L),0,X);let kt=1-Pe(.05,.2),ti=X.x*kt,qt=X.z*kt,ki=r.near(ti,qt)[0];if(ki<18||ki>140)continue;let cn=ve(ti,qt),hn=Pe(5,9),En=Pe(4,7),P=Pe(0,6),K=Pe(.8,1.3);mi.push([ti,cn+En/2-1,qt,P,hn,En+2,hn*K]),ci.push([ti,cn+En+.1,qt,P,hn*1.05,.4,hn*K*1.05])}h||ie(new lt(1,1,1),new Ve({color:15986662,roughness:.9}),mi),h||ie(new lt(1,1,1),new Ve({color:3108784,roughness:.8}),ci)}let ye={bogaz:jd,kapa:Xd,yayla:Yd}[e.tip];ye&&ye({g:s,Y:r,H:e,inst:ie,ray:ve,out:k,rr:Pe,rnd:Et,nt:f,saat:i,hava:t,hor:w,up:o,scene:a,cv:Wi,tx:rn,fbm:Gn,noise:cr,DK:vi})}if(t==="yagmur"||t==="kar"){let S=t==="kar",U=S?5200:4200,I=[],M=[];for(let C=0;C<U;C++){let Y=Pe(-26,26),L=Pe(0,20),Q=Pe(-26,26),$=Et()*.999;I.push(Y,L,Q),M.push($),S||(I.push(Y,L,Q),M.push($+2))}let T=new at;T.setAttribute("position",new De(I,3)),T.setAttribute("s",new De(M,1));let _={t:{value:0},c:{value:new R},v:{value:new R},col:{value:new he(S?f?9412789:16777215:f?10466008:13621472)}},k=new(S?So:Mo)(T,new Kt({transparent:!0,depthWrite:!1,uniforms:_,vertexShader:`attribute float s;uniform float t;uniform vec3 c,v;varying float a;void main(){float q=fract(s),e=step(1.5,s);vec3 p=position;float f=${S?"2.2+q":"17.+q*5."};p.y-=t*f;
${S?"p.x+=sin(t*.9+q*40.)*1.1;p.z+=cos(t*.7+q*30.)*1.1;":""}p=mod(p-c+vec3(26.,3.,26.),vec3(52.,20.,52.))-vec3(26.,3.,26.)+c;${S?"":"p-=e*(vec3(0.,-f,0.)-v)*.028;"}
vec4 m=viewMatrix*vec4(p,1.);gl_Position=projectionMatrix*m;a=${S?".95":"mix(.42,.05,e)"}*smoothstep(1.5,5.,-m.z)*smoothstep(26.,12.,-m.z);${S?"gl_PointSize=(38.+q*46.)/max(.5,-m.z);":""}}`,fragmentShader:`uniform vec3 col;varying float a;void main(){float k=1.;${S?"k=smoothstep(.5,.12,length(gl_PointCoord-.5));":""}gl_FragColor=vec4(col,a*k);
#include <colorspace_fragment>
}`}));k.frustumCulled=!1,k.renderOrder=9,a.add(k),o.push((C,Y,L,Q)=>{_.t.value=C,_.c.value.copy(Y),Q&&_.v.value.copy(Q)})}return{Y:r,up:o,wet:m,nt:f,snow:x,tk:l,gok:O}}var Ci=[["İnci beyazı",15330542],["Gümüş",11450045],["Gece siyahı",1316635],["Gök mavisi",3108788],["Kiraz",9376800],["Yeşil",2575166],["Turkuaz",1409162,5],["Gün batımı",12077084,15],["Mor gece",3482460,35]],kg={acik:1,bulut:1,sis:.97,yagmur:.8,kar:.6},Wo={kolay:["Kolay",.84,.72],orta:["Orta",.92,.84],zor:["Zor",1,.95]},jo={tokyo:60,orman:90,sahil:90,kar:70,bogaz:70,kapadokya:80,yayla:60},Vt=gi.clamp,ji=gi.lerp,Xo=class{constructor(e){this.el=e;let t=this.ren=new mo({antialias:!1,powerPreference:"high-performance",preserveDrawingBuffer:!window.VARLIK}),i=t.getContext(),n=i.getExtension("WEBGL_debug_renderer_info");this.kart=String(i.getParameter(n?n.UNMASKED_RENDERER_WEBGL:i.RENDERER)),this.sade=/swiftshader|software|llvmpipe|basic render/i.test(this.kart)||/[?&]sade=1/.test(location.search),t.setPixelRatio(this.sade?.4:Math.min(2,window.devicePixelRatio||1)),this.duz=this.sade,t.toneMapping=gd,t.shadowMap.enabled=!this.sade,t.shadowMap.type=fd,e.append(t.domElement),this.cam=new ni(58,1,.3,4200),this.in={steer:0,gas:1,fren:0,guc:0},this.renk=0,this.boy=()=>{var o;let r=e.clientWidth,s=e.clientHeight;t.setSize(r,s),this.cam.aspect=r/s,this.cam.updateProjectionMatrix(),(o=this.comp)==null||o.boy(r,s,t.getPixelRatio())},addEventListener("resize",this.boy)}bosalt(){var i,n,r;let e=this.sc;if(!e)return;let t=s=>{for(let o in s){let l=s[o];l!=null&&l.isTexture&&l.dispose()}for(let o in s.uniforms||{}){let l=s.uniforms[o].value;l!=null&&l.isTexture&&l.dispose()}s.dispose()};e.traverse(s=>{var o,l,c;(o=s.geometry)==null||o.dispose(),s.material&&[].concat(s.material).forEach(t),s.isInstancedMesh&&s.dispose(),(c=(l=s.shadow)==null?void 0:l.map)==null||c.dispose()}),(i=e.userData.ort)==null||i.dispose(),(n=e.background)!=null&&n.isTexture&&e.background.dispose(),(r=this.comp)==null||r.birak(),this.ren.renderLists.dispose(),this.sc=null}sahne(e){this.bosalt(),this.ren.info.reset();let t=this.sc=new _n,i=this.el.clientWidth,n=this.el.clientHeight,r=this.ren.getPixelRatio();return this.comp=new Go(this.ren,i,n,r),[this.comp.guc,this.comp.esik]=this.parlama=e,t}async derle(){let e=this.ren,t=this.sc;if(!e.compileAsync||!t)return;let i=this.derleniyor=(this.derleniyor||0)+1;try{e.setRenderTarget(this.duz?null:this.comp.ana);let n=e.compileAsync(t,this.cam);e.setRenderTarget(null),await Promise.race([n,new Promise(r=>setTimeout(r,15e3))])}catch{e.setRenderTarget(null)}this.derleniyor===i&&(this.derleniyor=0)}plakaYaz(e){Ph(e)}async yukle(e){let t=this.base||"../varlik/";await Promise.all([Rh(t),Jd(t,ai[e.harita],e.hava,e.saat)])}arabaYukle(){return Rh(this.base||"../varlik/")}garaj(e={}){this.mod="garaj";let t=this.sahne([.16,.95]);t.background=new he(461069),t.fog=new vo(461069,9,24);let i=new _n,n=(m,x,f,v,g,b,y=16777215)=>{let w=new Ue(new _t(v,g),new ft({color:new he(y).multiplyScalar(b),side:wt}));w.position.set(m,x,f),w.lookAt(0,.6,0),i.add(w)};i.background=new he(724499),n(0,6,0,1.5,9,4.2),n(-1.9,5.6,0,.5,9,3),n(1.9,5.6,0,.5,9,3),n(-6,2.6,2,.5,8,4,12572927),n(6,2.4,-1,.5,8,3.6,12572927),n(0,2.6,-8,9,.4,3),n(0,3.4,9,9,2.6,1.5),n(5.5,1.8,7,1.2,3.6,2.6),n(-6,1.5,7,1.6,3,1.4);let r=new Ue(new Ti(20,24,12),new ft({color:2764856,side:nr}));i.add(r);let s=new Fn(this.ren),o=s.fromScene(i,.015);s.dispose(),i.traverse(m=>{var x,f;(x=m.geometry)==null||x.dispose(),(f=m.material)==null||f.dispose()}),t.environment=o.texture,t.userData.ort=o;let l=new Ue(new Qi(24,64),new Ve({color:1316894,roughness:.28,metalness:.5}));l.rotation.x=-Math.PI/2,t.add(l);let c=new Ue(new ua(3.05,3.08,120),new ft({color:new he(.9,1.3,1.9)}));c.rotation.x=-Math.PI/2,c.position.y=.01,t.add(c);let h=this.me=Bn(Ci[this.renk][1],{lamp:.8,ben:1});h.rotation.y=e.yaw??-.62,t.add(h);let u=h.clone();u.scale.y=-1,u.position.y=-.01,t.add(u),l.material.transparent=!0,l.material.opacity=.82,this.ref=u,h.userData.wheels.forEach(m=>{m.f&&(m.w.rotation.y=.32)});let d=new as(16777215,60,14,.6,.8);d.position.set(2,7,4),d.target=h,t.add(d);let p=new ir(16777215,1.1);p.position.set(-2,4,7),t.add(p),this.cam.fov=e.fov??25,this.cam.position.set(e.x??0,e.y??1.75,e.z??8.6),this.cam.setViewOffset(this.el.clientWidth,this.el.clientHeight,-(e.kay??0)*this.el.clientWidth,0,this.el.clientWidth,this.el.clientHeight),this.cam.lookAt(0,.62,0),this.cam.updateProjectionMatrix()}basla(e){this.o=e,this.mod=e.mod,Ph(e.plaka);let t=ai[e.harita],i=this.sahne(e.saat==="gece"?[.5,.82]:[0,1]);this.cam.clearViewOffset();let n=this.w=$d(i,t,e.hava,e.saat,this.ren),r=this.Y=n.Y,s=n.nt||e.hava!=="acik"?1:.25;this.H=t,this.t=0,this.ex=n.nt?1.15:n.snow?1.9:e.saat==="aksam"?1.75:e.hava==="acik"?1.45:1.6;let o=d=>t.lanes===4?[1.75,5.25][d%2]:t.w/4;this.cars=[],this.serit=o(0);let l=(d,p)=>{d.rotation.order="YXZ",i.add(d),this.cars.push(Object.assign({c:d,s:0,x:0,v:0,psi:0,st:0,roll:0,spin:0,lap:0},p))},c=e.s??60;this.tut=kg[t.ad==="Kar geçidi"?"kar":e.hava],this.guc=.35,this.gucta=0,this.arka=0,this.puan=0,this.kat=1,this.temiz=0,this.yolu=0,this.sure=0,this.turlar=[],this.turSay=e.tur||2,this.bitis=null,this.carpma=0,this.hal=e.mod==="yaris"&&!e.auto?"geri":"sur",this.geri=3.6,this.limit=jo[e.harita],this.zk=Wo[e.zor||"orta"][2];let h=r.L,u=d=>({s:h-14-d*8.5,x:(d%2?1:-1)*t.w*.2,v:0,lap:-1});if(this.hal==="geri")l(this.me=Bn(Ci[this.renk][1],{lamp:s,ben:1}),{me:1,...u(5)}),[3,4,1,5,2].forEach((d,p)=>{let m=u(p);l(Bn(Ci[d][1],{lamp:s,sade:1}),{...m,tx:m.x,vt:(34.4+(4-p)*.9)*Wo[e.zor||"orta"][1]})});else if(e.mod==="yaris")l(this.me=Bn(Ci[this.renk][1],{lamp:s,ben:1}),{me:1,s:c,x:o(0),v:e.v??0}),[[11,3],[24,4],[38,1],[-26,5],[56,2]].forEach(([d,p],m)=>l(Bn(Ci[p][1],{lamp:s,sade:1}),{s:c+d,x:(m%2?1:-1)*t.w*.22,tx:(m%2?1:-1)*t.w*.22,v:e.v??0,vt:41+m*1.3}));else{l(this.me=Bn(Ci[this.renk][1],{lamp:s,ben:1}),{me:1,s:c,x:o(0),v:e.v??0});for(let d=0;d<12;d++){let p=e.canli?d%3===2:d%2,m=[1,2,0,4,3][d%5];l(Bn(Ci[m][1],{lamp:s,sade:1}),{ters:p,s:c+48+d*r.L/12*(p?.5:1)+(d===1?20:0),x:(p?-1:1)*o(1+d),tx:(p?-1:1)*o(1+d),v:14,vt:jo[e.harita]/3.6*(.62+d%4*.075)})}}if(n.nt||e.hava==="sis"){let d=this.far=new as(15988479,n.tk?260:620,95,.46,.75,1.5);i.add(d,d.target);let p=this.stop=new Io(16720920,1.6,6,1.8);i.add(p)}else this.far=this.stop=null;this.cp=null,this.fov=58,this.kp=null,this.kr=0,this.ya=null,this.gen=!1,this.gecti=0,this.sel=0,this.farG=null,this.kurt=0,this.tikan=0,this.mapFit(),this.kamera(e.cam)}kamera(e){this.o.cam=e,this.cp=null;let t=e==="ic"&&!!Ch(),i=this.me.userData;t&&!this.kp&&(this.kp=qd(Ch(),this.w.nt,this.sc.fog.color,this.w.snow&&this.o.hava==="yagmur"?"kar":this.o.hava),i.tilt.add(this.kp.g),this.gt=0),this.kp&&(this.kp.g.visible=t),i.dis.forEach(n=>n.visible=!t),this.ic=t,this.cam.near=t?.12:.3,this.cam.updateProjectionMatrix()}goz(e,t){let i=this.cam,n=e.c.userData,r=R;e.c.updateMatrixWorld(!0);let s=1-Math.exp(-t*5);this.ga=ji(this.ga||0,Vt(e.a||0,-9,6),s),this.gv=ji(this.gv||0,Vt((this.o.canli?this.kr||0:this.Y.k)*24,-.28,.28),1-Math.exp(-t*2.2)),i.position.copy(n.tilt.localToWorld(new r(or[0]+e.roll*.25,or[1],or[2]-this.ga*.003))),i.up.set(0,1,0),i.lookAt(n.tilt.localToWorld(new r(or[0]-.62+this.gv*4,or[1]-.34-this.ga*.006,5)));let o=i.aspect>1.4?50:62;if(i.fov!==o&&(i.fov=o,i.updateProjectionMatrix()),this.kp.don.rotation.z=ji(this.kp.don.rotation.z,e.st*(this.o.canli?.7:1.2),1-Math.exp(-t*10)),this.kp.sil(this.t),(this.gt-=t)<=0){this.gt=.14;let l=this.kx(e.c.position);this.kp.yaz({hiz:Math.max(0,Math.round(this.gercek??e.v*3.6)),limit:this.mod==="yaris"||this.o.canli?0:this.limit,guc:Vt(e.a/7,-1,1),km:(this.yolu/1e3).toFixed(1).replace(".",","),yol:this.path,nok:l,yer:this.H.ad,hava:this.havaAd||"",saat:new Date().toTimeString().slice(0,5)})}}mapFit(){let e=this.Y.P,t=1e9,i=-1e9,n=1e9,r=-1e9;for(let o of e)t=Math.min(t,o.x),i=Math.max(i,o.x),n=Math.min(n,o.z),r=Math.max(r,o.z);let s=88/Math.max(i-t,r-n);this.kx=o=>[50+(o.x-(t+i)/2)*s,50+(o.z-(n+r)/2)*s],this.path="M"+e.filter((o,l)=>l%6===0).map(o=>this.kx(o).map(l=>l.toFixed(1)).join(" ")).join("L")+"Z"}akis(e){var n,r,s,o;let t=this.cars[0],i=this.Y;if(this.hal==="geri"){this.geri-=e,this.geri<=0&&(this.hal="sur",(n=this.olay)==null||n.call(this,"basla"));return}if(this.hal==="sur"){this.sure+=e,this.yolu+=t.v*e,this.gucta=this.in.guc&&this.guc>.02&&t.v>8?1:0,this.arka=0;for(let l of this.cars)if(!l.me&&!l.ters){let c=(l.s-t.s+i.L*1.5)%i.L-i.L/2;c>5&&c<20&&Math.abs(l.x-t.x)<1.5&&t.v>18&&(this.arka=1)}if(this.mod==="yaris"){if(this.guc=Vt(this.guc+e*(this.gucta?-.34:(this.arka?.13:0)+Math.min(.16,Math.abs(t.kay||0)*.7)+.012),0,1),t.lap>this.turlar.length){let l=this.sure-this.turlar.reduce((c,h)=>c+h,0);this.turlar.push(l),(r=this.olay)==null||r.call(this,"tur",l),t.lap>=this.turSay&&(this.bitis={dizi:this.dizi(),sira:this.sira(),sure:this.sure,tur:Math.min(...this.turlar)},this.hal="bitti",(s=this.olay)==null||s.call(this,"bitti",this.bitis))}}else{(this.o.canli||t.v*3.6<this.limit*1.1)&&!this.carpma&&!t.dis?(this.temiz+=t.v*e,t.v>3&&(this.puan+=t.v*e*.1*this.kat)):this.temiz=Math.max(0,this.temiz-e*260);let c=1+Math.min(4,Math.floor(this.temiz/500));c!==this.kat&&(c>this.kat&&((o=this.olay)==null||o.call(this,"kat",c)),this.kat=c)}if(!this.o.canli){for(let l of this.cars)if(!l.me&&!l.ters){let c=(l.s-t.s+i.L*1.5)%i.L-i.L/2;l.ds>0&&l.ds<30&&c<=0&&c>-30?this.gecti=(this.gecti||0)+1:l.ds<=0&&l.ds>-30&&c>0&&c<30&&(this.gecti=Math.max(0,(this.gecti||0)-1)),l.ds=c}}this.o.canli&&this.trafik(e),this.carpma&&(this.carpma=Math.max(0,this.carpma-e))}}yolVer(e){if(this.mod!=="surus"||this.o.canli)return;let t=this.cars[0],i=this.Y.L,n=null,r=e;for(let s of this.cars)if(!s.me&&!s.ters){let o=(s.s-t.s+i*1.5)%i-i/2;o>3&&o<r&&(r=o,n=s)}n&&(n.yv=5)}selektor(){this.sel=.62,this.yolVer(80)}trafik(){let e=this.cars[0],t=this.Y.L,i=9+e.v*1.5,n=[],r=0;for(let s of this.cars){if(s.me)continue;let o=s.d=(s.s-e.s+t*1.5)%t-t/2;if(r++,s.ters){s.vt=Vt(e.v*.85,7,28),o<-70&&(s.s=(e.s+380+r*80)%t,s.v=s.vt);continue}(o<-45||o>700)&&(s.s=(e.s+200+r*28)%t,s.v=e.v,s.d=200+r*28,s.x=s.tx),s.d>0?n.push(s):s.vt=Math.max(0,e.v-1)}n.sort((s,o)=>s.d-o.d).forEach((s,o)=>{let l=i*(1+o*1.25);s.vt=e.v<.8&&s.d<l+14?0:Math.max(0,e.v+Vt((l-s.d)*.16,-3.5,4))})}kivir(){var n;let e=this.cam.projectionMatrix.elements,t=0,i=0;if((n=this.o)!=null&&n.canli&&this.mod!=="garaj"){let r=this.Y,s=this.cars[0],o=r.at(s.s,s.x,new R),l=r.yaw,c=Math.sin(l),h=Math.cos(l),u=g=>{let b=r.at(s.s+g,s.x,new R).sub(o),y=Math.max(g*.5,b.x*c+b.z*h);return[y,(-.5*(this.kr||0)*y*y-(-b.x*h+b.z*c))/(y*y)]},[d,p]=u(55),[m,x]=u(135);i=(x-p)/Math.max(20,m-d),t=p-i*d;let f=this.w.gok;if(f){if(this.ya!=null){let g=l-this.ya;g=Math.atan2(Math.sin(g),Math.cos(g)),f.rotation.y+=g}f.rotation.y-=(this.kr||0)*s.v*(this.kdt||0),this.ya=l}let v=Math.abs(22500*(t+i*150))>14;v!==this.gen&&(this.gen=v,this.sc.traverse(g=>{g.isMesh&&(g.kes??=g.frustumCulled)&&(g.frustumCulled=!v)}))}e[12]=t,e[13]=i}dizi(){let e=this.Y.L;return this.cars.map((t,i)=>[i,t.s+t.lap*e]).sort((t,i)=>i[1]-t[1]).map(t=>t[0])}sira(){let e=this.cars[0];return 1+this.cars.filter(t=>!t.me&&!t.ters&&t.s+t.lap*this.Y.L>e.s+e.lap*this.Y.L).length}kurtar(){var i;let e=this.cars[0],t=this.kime;e.x=this.mod==="yaris"?Vt(e.x,-this.H.w*.25,this.H.w*.25):this.serit,e.psi=e.kay=e.st=0,e.v=Math.max(e.v,9),e.hay=2.6,this.kurt=this.tikan=this.carpma=0,this.kime=null,t&&(t.s=(e.s-16+this.Y.L)%this.Y.L,t.x=t.tx,t.psi=0,t.v=t.vt),this.cp=null,(i=this.olay)==null||i.call(this,"kurtar")}takili(e){let t=this.cars[0];if(t.hay>0&&(t.hay-=e),!(this.hal!=="sur"||this.o.canli||this.o.auto)){if(this.kurt>0&&(this.kurt-=e)<=0){this.kurtar();return}this.tikan=t.v<2.2&&this.in.gas&&!this.in.fren&&this.sure>3?this.tikan+e:0,this.tikan>1.6&&this.kurtar()}}step(e){var h;this.takili(e),this.t+=e,this.akis(e);let t=this.hal==="geri",i=this.hal==="bitti",n=this.cars[0],r=n.s+n.lap*this.Y.L,s=this.Y,o=this.H,l=this.mod==="yaris",c=this.o.auto;for(let u of this.cars){let d=u.ters?-1:1;s.at(u.s,0,this.tmp||=new R);let p=s.k*d,m,x,f=0;for(let g=0;g<9;g++)f=Math.max(f,Math.abs(s.K[(Math.floor(u.s/s.d)+d*g*4+s.N*9)%s.N]));if(t){u.v=0,u.a=0;continue}if(u.me&&this.o.canli){let g=this.o;g.dn=ji(g.dn||0,g.don||0,1-Math.exp(-e*2.4)),g.don=(g.don||0)*Math.exp(-e*.25),this.kr=ji(this.kr||0,u.v>1.5?Vt(g.dn/Math.max(3,u.v),-.024,.024):0,1-Math.exp(-e*4)),m=p*u.v+(Vt((u.x-(g.tx??u.tx0??(u.tx0=u.x)))*.07,-.1,.1)-u.psi)*4,x=Vt(((g.hiz??0)-u.v)*1.6,-9,7),u.st=ji(u.st,Vt(-this.kr*70,-1.5,1.5),1-Math.exp(-e*8))}else if(u.me&&!c&&!i){u.st=ji(u.st,this.in.steer,1-Math.exp(-e*7));let g=-u.st*Math.min(1.15,13.5/Math.max(6,u.v))*Vt(u.v/5,0,1)+p*u.v*(l?.35:.85)*(1-Math.min(1,Math.abs(u.st)*1.6)),b=10.8*this.tut*(1-this.in.fren*.25)/Math.max(5,u.v),y=Math.abs(g)/b;m=y>1?Math.sign(g)*b*1.04:g,u.kay=ji(u.kay||0,y>1?Math.sign(g)*Math.min(.42,(y-1)*.55+this.in.fren*.12):0,1-Math.exp(-e*(y>1?3.2:4.5))),u.v-=Math.abs(u.kay)*5.5*e,x=this.in.gas*(7.6+this.gucta*5.5)*(1-u.v/(l?45+this.gucta*7+this.arka*2:47))-this.in.fren*12-.25-(this.in.gas||this.in.fren?0:1.1),l||(x=Math.min(x,(this.limit/3.6-u.v)*1.4)),this.o.hiz!=null&&(x=(this.o.hiz-u.v)*1.2)}else{let g=u.me?this.o.vt??40:u.vt;l&&!c&&!u.me&&!i&&(g*=1+Vt((r-(u.s+u.lap*s.L))/900,-.06,.07)),i&&(g=Math.min(g,24)),g=this.o.canli?g:Math.min(g,Math.sqrt(9.5*(this.tut??1)*(l&&!u.me&&!c?this.zk:1)/Math.max(.0012,f)));let b=u.me?this.o.tx??u.tx0??(u.tx0=u.x):u.tx;u.yv>0&&(u.yv-=e,g+=5,b=o.lanes===4?5.25:b+1.05);for(let w of this.cars)if(w!==u&&!w.ters==!u.ters){let A=((w.s-u.s)*d+s.L*1.5)%s.L-s.L/2;A>0&&A<9+u.v*.5&&Math.abs(w.x-u.x)<1.9&&(l?b=w.x>0?w.x-2.6:w.x+2.6:g=Math.min(g,w.v*(A<12?.85:1)))}let y=Vt((u.x-b)*d*.07,-.12,.12);m=p*u.v+(y-u.psi)*3.2,x=Vt((g-u.v)*1.6,-9,6.5),u.st=ji(u.st,Vt(-m*Math.max(6,u.v)/11,-1,1),.2)}u.a=x,u.v=Math.max(0,u.v+x*e),u.psi+=(m-p*u.v)*e,u.me&&!c&&(u.psi*=Math.exp(-e*.9)),u.x-=Math.sin(u.psi)*u.v*e*d,u.s+=Math.cos(u.psi)*u.v*e*d;let v=o.w/2-(this.w.tk?1.05:.4);u.dis=Math.abs(u.x)>v-.05,Math.abs(u.x)>v&&(u.x=Math.sign(u.x)*v,u.psi*=.3,u.me&&!c&&(u.v*=Math.exp(-e*1.4))),u.s>s.L?(u.s-=s.L,u.lap++):u.s<0&&(u.s+=s.L),u.spin+=u.v*e/.325,u.roll=ji(u.roll,Vt(-(u.me&&this.o.canli?this.kr*u.v:m)*u.v*.0052,-.07,.07),1-Math.exp(-e*6))}for(let u=0;u<this.cars.length;u++)for(let d=u+1;d<this.cars.length;d++){let p=this.cars[u],m=this.cars[d],x=(m.s-p.s+s.L*1.5)%s.L-s.L/2,f=m.x-p.x;if(Math.abs(x)<4.6&&Math.abs(f)<1.85){if(p.hay>0||m.hay>0)continue;if(this.o.canli){let v=p.me?m:m.me||x>0?p:m;v.x+=(v===m?1:-1)*(Math.sign(f)||1)*.02;continue}if((p.me||m.me)&&!this.carpma&&Math.abs(p.v-m.v)+(p.ters!==m.ters?9:0)>3&&(this.carpma=1,(h=this.olay)==null||h.call(this,"carp")),4.6-Math.abs(x)<(1.85-Math.abs(f))*2){let v=x>0?p:m,g=v===p?m:p;if(p.ters!==m.ters)p.v*=.5,m.v*=.5,(p.me||m.me)&&!this.kurt&&(this.kurt=.8,this.kime=p.me?m:p);else{let b=v.v;v.v=Math.min(v.v,g.v*.92),g.v=Math.max(g.v,b*.9)}v.s-=(4.6-Math.abs(x))*(v.ters?-1:1)*.5}else{let v=(1.85-Math.abs(f))/2*(Math.sign(f)||1);p.x-=v,m.x+=v}}}}yerlestir(e){this.kdt=e;let t=this.Y,i=new R;for(let x of this.cars){t.at(x.s,x.x,i),x.c.position.copy(i);let f=x.c.userData;x.c.rotation.set(-t.pitch*(x.ters?-1:1),t.yaw+(x.ters?Math.PI:0)+x.psi*1+(x.me?-x.st*.035+(x.kay||0):0),0),f.tilt.rotation.set(Vt(-x.a*.0035,-.03,.03),0,x.roll),f.u.brake.value=x.a<-2.2?1:0;for(let v of f.wheels)v.s.rotation.x=x.spin,v.f&&(v.w.rotation.y=-Vt(x.st,-1,1)*.34)}let n=this.cars[0],r=this.cam,s=n.c.rotation.y-(n.kay||0)*.72,o=this.o.cam||"arka",l=new R(Math.sin(s),0,Math.cos(s)),c=new R(-l.z,0,l.x),h=n.c.position,u={arka:[-6.9,2.15,0,9,.95],alcak:[-5.6,.95,1.9,6,.85],yan:[-4.4,1.25,4.1,3.2,.7],on:[7.2,1.05,2.9,-2,.75],kus:[-15,8.5,0,14,0]}[o==="ic"?"arka":o],d=h.clone().addScaledVector(l,u[0]-n.v*(o==="arka"?.012:0)).addScaledVector(c,u[2]);if(d.y+=u[1],this.hal==="geri"&&o==="arka"){let x=Vt(this.geri/3.6,0,1),f=x*x*2.2;d.sub(h).applyAxisAngle(new R(0,1,0),f).multiplyScalar(1-.2*x).add(h),d.y-=x*.7}let p=h.clone().addScaledVector(l,u[3]);if(p.y+=u[4],o==="arka"&&this.o.canli)p.addScaledVector(c,-(this.kr||0)*60);else if(o==="arka"){let x=new R;t.at(n.s+16+n.v*.35,n.x*.7,x),p.lerp(x.setY(x.y+.9),.55)}if(this.ic)this.goz(n,e);else{if(this.cp?(this.cp.lerp(d,1-Math.exp(-e*11)),this.cl.lerp(p,1-Math.exp(-e*9))):(this.cp=d,this.cl=p),r.position.copy(this.cp),r.up.set(Math.sin(Lg(n.st)*.02),1,0),r.lookAt(this.cl),(n.dis||this.gucta||this.carpma)&&n.v>6&&!this.o.canli){let f=n.dis?.05:this.carpma?.09*this.carpma:.015;r.position.x+=(Math.random()-.5)*f,r.position.y+=(Math.random()-.5)*f}let x=52+Vt(n.v,0,55)*.42+(this.fg=ji(this.fg||0,this.gucta*9,1-Math.exp(-e*4)));Math.abs(x-r.fov)>.05&&(r.fov=x,r.updateProjectionMatrix())}if(this.sel>0||this.selS){this.sel-=e;let x=this.sel>0&&this.sel%.31>.13,f=n.c.userData.far;this.selS=this.sel>0,f.m.emissiveIntensity=f.taban*(x?3:1),this.far&&(this.farG??=this.far.intensity,this.far.intensity=this.farG*(x?2.6:1))}this.far&&(this.far.position.copy(h).addScaledVector(l,2.1),this.far.position.y+=.75,this.far.target.position.copy(h).addScaledVector(l,26),this.far.target.position.y+=.1,this.stop.position.copy(h).addScaledVector(l,-3.1),this.stop.position.y+=.7);let m=l.clone().multiplyScalar(n.v);for(let x of this.w.up)x(this.t,r.position,h,m)}ciz(){this.kivir();let e=this.comp.uniforms;for(let t of this.sc.userData.yakin||[])t[0].visible=Math.hypot(t[1]-this.cam.position.x,t[2]-this.cam.position.z)<t[3];e.hiz.value=this.mod==="garaj"||this.ic?0:Vt((this.cars[0].v-12)/40,0,1)+(this.fg||0)*.06,e.poz.value=this.poz??this.ex??1.12,this.duz?this.ren.render(this.sc,this.cam):this.comp.ciz(this.sc,this.cam)}},Lg=a=>a;var Ig={kalem:'<path fill="currentColor" d="M4 21q-.425 0-.712-.288T3 20v-2.425q0-.4.15-.763t.425-.637L16.2 3.575q.3-.275.663-.425t.762-.15t.775.15t.65.45L20.425 5q.3.275.437.65T21 6.4q0 .4-.138.763t-.437.662l-12.6 12.6q-.275.275-.638.425t-.762.15zM17.6 7.8L19 6.4L17.6 5l-1.4 1.4z"/>',ayar:'<path fill="currentColor" d="M10.825 22q-.675 0-1.162-.45t-.588-1.1L8.85 18.8q-.325-.125-.612-.3t-.563-.375l-1.55.65q-.625.275-1.25.05t-.975-.8l-1.175-2.05q-.35-.575-.2-1.225t.675-1.075l1.325-1Q4.5 12.5 4.5 12.337v-.675q0-.162.025-.337l-1.325-1Q2.675 9.9 2.525 9.25t.2-1.225L3.9 5.975q.35-.575.975-.8t1.25.05l1.55.65q.275-.2.575-.375t.6-.3l.225-1.65q.1-.65.588-1.1T10.825 2h2.35q.675 0 1.163.45t.587 1.1l.225 1.65q.325.125.613.3t.562.375l1.55-.65q.625-.275 1.25-.05t.975.8l1.175 2.05q.35.575.2 1.225t-.675 1.075l-1.325 1q.025.175.025.338v.674q0 .163-.05.338l1.325 1q.525.425.675 1.075t-.2 1.225l-1.2 2.05q-.35.575-.975.8t-1.25-.05l-1.5-.65q-.275.2-.575.375t-.6.3l-.225 1.65q-.1.65-.587 1.1t-1.163.45zm1.225-6.5q1.45 0 2.475-1.025T15.55 12t-1.025-2.475T12.05 8.5q-1.475 0-2.488 1.025T8.55 12t1.013 2.475T12.05 15.5"/>',tamam:'<path fill="currentColor" d="m10.6 13.8l-2.15-2.15q-.275-.275-.7-.275t-.7.275t-.275.7t.275.7L9.9 15.9q.3.3.7.3t.7-.3l5.65-5.65q.275-.275.275-.7t-.275-.7t-.7-.275t-.7.275zM12 22q-2.075 0-3.9-.788t-3.175-2.137T2.788 15.9T2 12t.788-3.9t2.137-3.175T8.1 2.788T12 2t3.9.788t3.175 2.137T21.213 8.1T22 12t-.788 3.9t-2.137 3.175t-3.175 2.138T12 22"/>',korna:'<path fill="currentColor" d="M21 13h-2q-.425 0-.712-.288T18 12t.288-.712T19 11h2q.425 0 .713.288T22 12t-.288.713T21 13m-4.4 3.8q.25-.35.65-.4t.75.2l1.6 1.2q.35.25.4.65t-.2.75t-.65.4t-.75-.2l-1.6-1.2q-.35-.25-.4-.65t.2-.75m3-10.6L18 7.4q-.35.25-.75.2t-.65-.4t-.2-.75t.4-.65l1.6-1.2q.35-.25.75-.2t.65.4t.2.75t-.4.65M5 15H4q-.825 0-1.412-.587T2 13v-2q0-.825.588-1.412T4 9h4l3.475-2.1q.5-.3 1.013 0t.512.875v8.45q0 .575-.513.875t-1.012 0L8 15H7v3q0 .425-.288.713T6 19t-.712-.288T5 18zm9 .35v-6.7q.675.6 1.088 1.463T15.5 12t-.413 1.888T14 15.35"/>',ikili:'<path fill="currentColor" d="M1 17.2q0-.85.438-1.562T2.6 14.55q1.55-.775 3.15-1.162T9 13t3.25.388t3.15 1.162q.725.375 1.163 1.088T17 17.2v.8q0 .825-.587 1.413T15 20H3q-.825 0-1.412-.587T1 18zM18.45 20q.275-.45.413-.962T19 18v-1q0-1.1-.612-2.113T16.65 13.15q1.275.15 2.4.513t2.1.887q.9.5 1.375 1.112T23 17v1q0 .825-.587 1.413T21 20zM6.175 10.825Q5 9.65 5 8t1.175-2.825T9 4t2.825 1.175T13 8t-1.175 2.825T9 12t-2.825-1.175m11.65 0Q16.65 12 15 12q-.275 0-.7-.062t-.7-.138q.675-.8 1.038-1.775T15 8t-.362-2.025T13.6 4.2q.35-.125.7-.163T15 4q1.65 0 2.825 1.175T19 8t-1.175 2.825"/>',selek:'<path fill="currentColor" d="M13 4.8c-4 0-4 14.4 0 14.4s9-2.7 9-7.2s-5-7.2-9-7.2m.1 12.4C12.7 16.8 12 15 12 12s.7-4.8 1.1-5.2C16 6.9 20 8.7 20 12s-4 5.1-6.9 5.2M2 5h7.5c-.2.4-.5.8-.6 1.4c-.1.2-.1.4-.2.6H2zm6 6H2V9h6.2c-.1.6-.1 1.3-.2 2m.7 6c.2.8.5 1.4.9 2H2.1v-2zm-.5-2H2v-2h6c.1.7.1 1.4.2 2"/>',bayrak:'<path fill="currentColor" d="M9 6h2V4H9zm4 0V4h2v2zm-4 8v-2h2v2zm8-4V8h2v2zm0 4v-2h2v2zm-4 0v-2h2v2zm4-8V4h2v2zm-6 2V6h2v2zM5.288 19.713Q5 19.425 5 19V5q0-.425.288-.712T6 4t.713.288T7 5v1h2v2H7v2h2v2H7v7q0 .425-.288.713T6 20t-.712-.288M15 12v-2h2v2zm-4 0v-2h2v2zm-2-2V8h2v2zm4 0V8h2v2zm2-2V6h2v2z"/>',yol:'<path fill="currentColor" d="M4.288 19.713Q4 19.425 4 19V5q0-.425.288-.712T5 4t.713.288T6 5v14q0 .425-.288.713T5 20t-.712-.288m7 0Q11 19.426 11 19v-2q0-.425.288-.712T12 16t.713.288T13 17v2q0 .425-.288.713T12 20t-.712-.288m7 0Q18 19.426 18 19V5q0-.425.288-.712T19 4t.713.288T20 5v14q0 .425-.288.713T19 20t-.712-.288m-7-6Q11 13.425 11 13v-2q0-.425.288-.712T12 10t.713.288T13 11v2q0 .425-.288.713T12 14t-.712-.288m0-6Q11 7.426 11 7V5q0-.425.288-.712T12 4t.713.288T13 5v2q0 .425-.288.713T12 8t-.712-.288"/>',araba:'<path fill="currentColor" d="M6 19v.5q0 .625-.437 1.063T4.5 21t-1.062-.437T3 19.5v-7.15q0-.175.025-.35t.075-.325L4.975 6.35q.2-.6.725-.975T6.875 5h10.25q.65 0 1.175.375t.725.975l1.875 5.325q.05.15.075.325t.025.35v7.15q0 .625-.437 1.063T19.5 21t-1.062-.437T18 19.5V19zm-.2-9h12.4l-1.05-3H6.85zm1.7 6q.625 0 1.063-.437T9 14.5t-.437-1.062T7.5 13t-1.062.438T6 14.5t.438 1.063T7.5 16m9 0q.625 0 1.063-.437T18 14.5t-.437-1.062T16.5 13t-1.062.438T15 14.5t.438 1.063T16.5 16"/>',acik:'<path fill="currentColor" d="M11.288 4.713Q11 4.425 11 4V2q0-.425.288-.712T12 1t.713.288T13 2v2q0 .425-.288.713T12 5t-.712-.288M16.95 7.05q-.275-.275-.275-.687t.275-.713l1.4-1.425q.3-.3.712-.3t.713.3q.275.275.275.7t-.275.7L18.35 7.05q-.275.275-.7.275t-.7-.275M20 13q-.425 0-.713-.288T19 12t.288-.712T20 11h2q.425 0 .713.288T23 12t-.288.713T22 13zm-8.712 9.713Q11 22.425 11 22v-2q0-.425.288-.712T12 19t.713.288T13 20v2q0 .425-.288.713T12 23t-.712-.288M5.65 7.05l-1.425-1.4q-.3-.3-.3-.725t.3-.7q.275-.275.7-.275t.7.275L7.05 5.65q.275.275.275.7t-.275.7q-.3.275-.7.275t-.7-.275m12.7 12.725l-1.4-1.425q-.275-.3-.275-.712t.275-.688t.688-.275t.712.275l1.425 1.4q.3.275.288.7t-.288.725q-.3.3-.725.3t-.7-.3M2 13q-.425 0-.712-.288T1 12t.288-.712T2 11h2q.425 0 .713.288T5 12t-.288.713T4 13zm2.225 6.775q-.275-.275-.275-.7t.275-.7L5.65 16.95q.275-.275.687-.275t.713.275q.3.3.3.713t-.3.712l-1.4 1.4q-.3.3-.725.3t-.7-.3M7.75 16.25Q6 14.5 6 12t1.75-4.25T12 6t4.25 1.75T18 12t-1.75 4.25T12 18t-4.25-1.75"/>',bulut:'<path fill="currentColor" d="M6.5 20q-2.275 0-3.887-1.575T1 14.575q0-1.95 1.175-3.475T5.25 9.15q.625-2.3 2.5-3.725T12 4q2.925 0 4.963 2.038T19 11q1.725.2 2.863 1.488T23 15.5q0 1.875-1.312 3.188T18.5 20z"/>',yagmur:'<path fill="currentColor" d="M13.95 21.9q-.375.2-.762.063t-.588-.513l-1.5-3q-.2-.375-.062-.762t.512-.588t.763-.062t.587.512l1.5 3q.2.375.063.763t-.513.587m6 0q-.375.2-.762.063t-.588-.513l-1.5-3q-.2-.375-.062-.762t.512-.588t.763-.062t.587.512l1.5 3q.2.375.063.763t-.513.587m-12 0q-.375.2-.762.063T6.6 21.45l-1.5-3q-.2-.375-.062-.762t.512-.588t.763-.062t.587.512l1.5 3q.2.375.063.763t-.513.587M7.5 16q-2.275 0-3.887-1.612T2 10.5q0-2.075 1.375-3.625t3.4-1.825q.8-1.425 2.188-2.238T12 2q2.25 0 3.913 1.438t2.012 3.587q1.725.15 2.9 1.425T22 11.5q0 1.875-1.312 3.188T17.5 16z"/>',sis:'<path fill="currentColor" d="M18 19q-.425 0-.712-.288T17 18t.288-.712T18 17t.713.288T19 18t-.288.713T18 19M7 22q-.425 0-.712-.288T6 21t.288-.712T7 20t.713.288T8 21t-.288.713T7 22m-1-3q-.425 0-.712-.288T5 18t.288-.712T6 17h9q.425 0 .713.288T16 18t-.288.713T15 19zm4 3q-.425 0-.712-.288T9 21t.288-.712T10 20h7q.425 0 .713.288T18 21t-.288.713T17 22zm-2.5-6q-2.275 0-3.887-1.612T2 10.5q0-2.075 1.375-3.625t3.4-1.825q.8-1.425 2.188-2.238T12 2q2.25 0 3.913 1.438t2.012 3.587q1.725.15 2.9 1.425T22 11.5q0 1.875-1.312 3.188T17.5 16z"/>',kar:'<path fill="currentColor" d="M5.613 18.638q-.363-.363-.363-.888t.363-.888t.887-.362t.888.363t.362.887t-.363.888T6.5 19t-.888-.363m3 3q-.362-.362-.362-.887t.363-.888t.887-.362t.888.363t.362.887t-.363.888T9.5 22t-.888-.363m3-3q-.362-.362-.362-.887t.363-.888t.887-.362t.888.363t.362.887t-.363.888T12.5 19t-.888-.363m6 0q-.362-.362-.362-.887t.363-.888t.887-.362t.888.363t.362.887t-.363.888T18.5 19t-.888-.363m-3 3q-.362-.362-.362-.887t.363-.888t.887-.362t.888.363t.362.887t-.363.888T15.5 22t-.888-.363M7.5 15q-2.275 0-3.887-1.612T2 9.5q0-2.075 1.375-3.625t3.4-1.825q.8-1.425 2.188-2.238T12 1q2.25 0 3.913 1.438t2.012 3.587q1.725.15 2.9 1.425T22 10.5q0 1.875-1.312 3.188T17.5 15z"/>',gece:'<path fill="currentColor" d="M12.1 22q-2.1 0-3.937-.8t-3.2-2.162t-2.163-3.2T2 11.9q0-3.2 1.8-5.8t4.825-3.65q.55-.2 1.025.138t.45.912q-.075 2.125.675 4.05t2.25 3.425t3.425 2.25t4.05.675q.65-.025.963.438t.112 1.037q-1.1 3-3.687 4.813T12.1 22"/>',aksam:'<path fill="currentColor" d="M19.8 7.25q.275.275.275.7t-.275.7l-.725.725q-.3.3-.712.3t-.713-.3t-.287-.712t.312-.713l.725-.725q.3-.275.713-.262t.687.287M3 20q-.425 0-.712-.288T2 19t.288-.712T3 18h18q.425 0 .713.288T22 19t-.288.713T21 20zm9.713-15.712Q13 4.575 13 5v1q0 .425-.288.713T12 7t-.712-.288T11 6V5q0-.425.288-.712T12 4t.713.288M4.25 7.2q.275-.275.7-.275t.7.275l.725.725q.3.3.3.713t-.3.712q-.3.275-.725.275t-.7-.3L4.225 8.6q-.275-.3-.262-.712T4.25 7.2M5 16q0-2.925 2.038-4.962T12 9t4.963 2.038T19 16z"/>',gunduz:'<path fill="currentColor" d="M11.288 4.713Q11 4.425 11 4V2q0-.425.288-.712T12 1t.713.288T13 2v2q0 .425-.288.713T12 5t-.712-.288M16.95 7.05q-.275-.275-.275-.687t.275-.713l1.4-1.425q.3-.3.712-.3t.713.3q.275.275.275.7t-.275.7L18.35 7.05q-.275.275-.7.275t-.7-.275M20 13q-.425 0-.713-.288T19 12t.288-.712T20 11h2q.425 0 .713.288T23 12t-.288.713T22 13zm-8.712 9.713Q11 22.425 11 22v-2q0-.425.288-.712T12 19t.713.288T13 20v2q0 .425-.288.713T12 23t-.712-.288M5.65 7.05l-1.425-1.4q-.3-.3-.3-.725t.3-.7q.275-.275.7-.275t.7.275L7.05 5.65q.275.275.275.7t-.275.7q-.3.275-.7.275t-.7-.275m12.7 12.725l-1.4-1.425q-.275-.3-.275-.712t.275-.688t.688-.275t.712.275l1.425 1.4q.3.275.288.7t-.288.725q-.3.3-.725.3t-.7-.3M2 13q-.425 0-.712-.288T1 12t.288-.712T2 11h2q.425 0 .713.288T5 12t-.288.713T4 13zm2.225 6.775q-.275-.275-.275-.7t.275-.7L5.65 16.95q.275-.275.687-.275t.713.275q.3.3.3.713t-.3.712l-1.4 1.4q-.3.3-.725.3t-.7-.3M7.75 16.25Q6 14.5 6 12t1.75-4.25T12 6t4.25 1.75T18 12t-1.75 4.25T12 18t-4.25-1.75"/>',guc:'<path fill="currentColor" d="M9 15H5.9q-.6 0-.888-.537t.063-1.038l7.475-10.75q.25-.35.65-.487t.825.012t.625.525t.15.8L14 10h3.875q.65 0 .913.575t-.163 1.075L10.4 21.5q-.275.325-.675.425t-.775-.075t-.587-.537t-.163-.788z"/>',kupa:'<path fill="currentColor" d="M7 10.8V7H5v1q0 .95.55 1.713T7 10.8m10 0q.9-.325 1.45-1.088T19 8V7h-2zM11 19v-3.1q-1.225-.275-2.187-1.037T7.4 12.95q-1.875-.225-3.137-1.637T3 8V7q0-.825.588-1.412T5 5h2q0-.825.588-1.412T9 3h6q.825 0 1.413.588T17 5h2q.825 0 1.413.588T21 7v1q0 1.9-1.263 3.313T16.6 12.95q-.45 1.15-1.412 1.913T13 15.9V19h3q.425 0 .713.288T17 20t-.288.713T16 21H8q-.425 0-.712-.288T7 20t.288-.712T8 19z"/>',yine:'<path fill="currentColor" d="M9.825 20.7q-2.575-.725-4.2-2.837T4 13q0-1.425.475-2.713t1.35-2.362q.275-.3.675-.313t.725.313q.275.275.288.675t-.263.75q-.6.775-.925 1.7T6 13q0 2.025 1.188 3.613t3.062 2.162q.325.1.538.375t.212.6q0 .5-.35.788t-.825.162m4.35 0q-.475.125-.825-.175t-.35-.8q0-.3.213-.575t.537-.375q1.875-.6 3.063-2.175T18 13q0-2.5-1.75-4.25T12 7h-.075l.4.4q.275.275.275.7t-.275.7t-.7.275t-.7-.275l-2.1-2.1q-.15-.15-.212-.325T8.55 6t.063-.375t.212-.325l2.1-2.1q.275-.275.7-.275t.7.275t.275.7t-.275.7l-.4.4H12q3.35 0 5.675 2.325T20 13q0 2.725-1.625 4.85t-4.2 2.85"/>',foto:'<path fill="currentColor" d="M12 17.5q1.875 0 3.188-1.312T16.5 13t-1.312-3.187T12 8.5T8.813 9.813T7.5 13t1.313 3.188T12 17.5m0-2q-1.05 0-1.775-.725T9.5 13t.725-1.775T12 10.5t1.775.725T14.5 13t-.725 1.775T12 15.5M4 21q-.825 0-1.412-.587T2 19V7q0-.825.588-1.412T4 5h3.15L8.4 3.65q.275-.3.663-.475T9.875 3h4.25q.425 0 .813.175t.662.475L16.85 5H20q.825 0 1.413.588T22 7v12q0 .825-.587 1.413T20 21z"/>',canli:'<path fill="currentColor" d="M4 12q0 1.4.425 2.638t1.225 2.237q.275.35.275.763t-.3.712t-.725.288t-.7-.363q-1.05-1.3-1.625-2.887T2 12t.575-3.4T4.2 5.725q.275-.35.7-.363t.725.288t.3.712t-.275.763q-.8 1.025-1.225 2.263T4 12m4 0q0 .575.15 1.088t.425.962q.225.35.213.775t-.313.725t-.725.288t-.65-.363q-.525-.725-.812-1.625T6 12q0-.975.288-1.862T7.1 8.525q.25-.35.663-.35t.712.3t.313.713t-.213.762q-.275.45-.425.963T8 12m2.588 1.413Q10 12.825 10 12t.588-1.412T12 10t1.413.588T14 12t-.587 1.413T12 14t-1.412-.587M16 12q0-.575-.15-1.088t-.425-.962q-.225-.35-.2-.775t.325-.725t.7-.287t.65.362q.525.725.813 1.613T18 12q0 .95-.288 1.85t-.812 1.625q-.225.35-.65.35t-.725-.3t-.312-.712t.212-.763q.275-.45.425-.962T16 12m4 0q0-1.4-.425-2.637T18.35 7.125q-.275-.35-.288-.763t.288-.712t.738-.288t.712.363Q20.85 7 21.425 8.6T22 12t-.575 3.388t-1.625 2.887q-.275.35-.7.363t-.725-.288t-.3-.712t.275-.763q.8-1.025 1.225-2.262T20 12"/>',dur:'<path fill="currentColor" d="M16 19q-.825 0-1.412-.587T14 17V7q0-.825.588-1.412T16 5t1.413.588T18 7v10q0 .825-.587 1.413T16 19m-8 0q-.825 0-1.412-.587T6 17V7q0-.825.588-1.412T8 5t1.413.588T10 7v10q0 .825-.587 1.413T8 19"/>',oyna:'<path fill="currentColor" d="M8 17.175V6.825q0-.425.3-.713t.7-.287q.125 0 .263.037t.262.113l8.15 5.175q.225.15.338.375t.112.475t-.112.475t-.338.375l-8.15 5.175q-.125.075-.262.113T9 18.175q-.4 0-.7-.288t-.3-.712"/>',sol:'<path fill="currentColor" d="m10.8 12l3.9 3.9q.275.275.275.7t-.275.7t-.7.275t-.7-.275l-4.6-4.6q-.15-.15-.212-.325T8.425 12t.063-.375t.212-.325l4.6-4.6q.275-.275.7-.275t.7.275t.275.7t-.275.7z"/>',sag:'<path fill="currentColor" d="M12.6 12L8.7 8.1q-.275-.275-.275-.7t.275-.7t.7-.275t.7.275l4.6 4.6q.15.15.213.325t.062.375t-.062.375t-.213.325l-4.6 4.6q-.275.275-.7.275t-.7-.275t-.275-.7t.275-.7z"/>',ayar:'<path fill="currentColor" d="M10.825 22q-.675 0-1.162-.45t-.588-1.1L8.85 18.8q-.325-.125-.612-.3t-.563-.375l-1.55.65q-.625.275-1.25.05t-.975-.8l-1.175-2.05q-.35-.575-.2-1.225t.675-1.075l1.325-1Q4.5 12.5 4.5 12.337v-.675q0-.162.025-.337l-1.325-1Q2.675 9.9 2.525 9.25t.2-1.225L3.9 5.975q.35-.575.975-.8t1.25.05l1.55.65q.275-.2.575-.375t.6-.3l.225-1.65q.1-.65.588-1.1T10.825 2h2.35q.675 0 1.163.45t.587 1.1l.225 1.65q.325.125.613.3t.562.375l1.55-.65q.625-.275 1.25-.05t.975.8l1.175 2.05q.35.575.2 1.225t-.675 1.075l-1.325 1q.025.175.025.338v.674q0 .163-.05.338l1.325 1q.525.425.675 1.075t-.2 1.225l-1.2 2.05q-.35.575-.975.8t-1.25-.05l-1.5-.65q-.275.2-.575.375t-.6.3l-.225 1.65q-.1.65-.587 1.1t-1.163.45zm1.225-6.5q1.45 0 2.475-1.025T15.55 12t-1.025-2.475T12.05 8.5q-1.475 0-2.488 1.025T8.55 12t1.013 2.475T12.05 15.5"/>',yildiz:'<path fill="currentColor" d="m12 17.275l-4.15 2.5q-.275.175-.575.15t-.525-.2t-.35-.437t-.05-.588l1.1-4.725L3.775 10.8q-.25-.225-.312-.513t.037-.562t.3-.45t.55-.225l4.85-.425l1.875-4.45q.125-.3.388-.45t.537-.15t.537.15t.388.45l1.875 4.45l4.85.425q.35.05.55.225t.3.45t.038.563t-.313.512l-3.675 3.175l1.1 4.725q.075.325-.05.588t-.35.437t-.525.2t-.575-.15z"/>',sure:'<path fill="currentColor" d="M10 3q-.425 0-.712-.288T9 2t.288-.712T10 1h4q.425 0 .713.288T15 2t-.288.713T14 3zm2.713 10.713Q13 13.425 13 13V9q0-.425-.288-.712T12 8t-.712.288T11 9v4q0 .425.288.713T12 14t.713-.288m-4.2 7.576q-1.638-.713-2.863-1.938t-1.937-2.863T3 13t.713-3.488T5.65 6.65t2.863-1.937T12 4q1.55 0 2.975.5t2.675 1.45l.7-.7q.275-.275.7-.275t.7.275t.275.7t-.275.7l-.7.7Q20 8.6 20.5 10.025T21 13q0 1.85-.713 3.488T18.35 19.35t-2.863 1.938T12 22t-3.488-.712"/>',temiz:'<path fill="currentColor" d="M11.25 22q-.825 0-1.662-.187t-1.713-.538q.3-3.025 1.75-5.65T13.35 11q-2.75 1.4-4.762 3.7t-2.813 5.25q-.1-.075-.187-.162L5.4 19.6q-1.175-1.175-1.787-2.625T3 13.95q0-1.7.675-3.25T5.55 7.95Q7.3 6.2 9.888 5.5t6.987-.5q.65.025 1.2.288t.975.687t.675.988t.3 1.212q.15 4.5-.525 7.025t-2.4 4.25q-1.225 1.225-2.738 1.888T11.25 22"/>',ses:'<path fill="currentColor" d="M19 11.975q0-2.075-1.1-3.787t-2.95-2.563q-.375-.175-.55-.537t-.05-.738q.15-.4.538-.575t.787 0Q18.1 4.85 19.55 7.063T21 11.974t-1.45 4.913t-3.875 3.287q-.4.175-.788 0t-.537-.575q-.125-.375.05-.737t.55-.538q1.85-.85 2.95-2.562t1.1-3.788M7 15H4q-.425 0-.712-.288T3 14v-4q0-.425.288-.712T4 9h3l3.3-3.3q.475-.475 1.088-.213t.612.938v11.15q0 .675-.612.938T10.3 18.3zm9.5-3q0 1.05-.475 1.988t-1.25 1.537q-.25.15-.513.013T14 15.1V8.85q0-.3.263-.437t.512.012q.775.625 1.25 1.575t.475 2"/>',sessiz:'<path fill="currentColor" d="M16.775 19.575q-.275.175-.55.325t-.575.275q-.375.175-.762 0t-.538-.575q-.15-.375.038-.737t.562-.538q.1-.05.188-.1t.187-.1L12 14.8v2.775q0 .675-.612.938T10.3 18.3L7 15H4q-.425 0-.712-.288T3 14v-4q0-.425.288-.712T4 9h2.2L2.1 4.9q-.275-.275-.275-.7t.275-.7t.7-.275t.7.275l17 17q.275.275.275.7t-.275.7t-.7.275t-.7-.275zm2.225-7.6q0-2.075-1.1-3.787t-2.95-2.563q-.375-.175-.55-.537t-.05-.738q.15-.4.538-.575t.787 0Q18.1 4.85 19.55 7.05T21 11.975q0 .825-.15 1.638t-.425 1.562q-.2.55-.612.688t-.763.012t-.562-.45t-.013-.75q.275-.65.4-1.312T19 11.975m-4.225-3.55Q15.6 8.95 16.05 10t.45 2v.25q0 .125-.025.25q-.05.325-.35.425t-.55-.15L14.3 11.5q-.15-.15-.225-.337T14 10.775V8.85q0-.3.263-.437t.512.012M9.75 6.95Q9.6 6.8 9.6 6.6t.15-.35l.55-.55q.475-.475 1.087-.213t.613.938V8q0 .35-.3.475t-.55-.125z"/>',kapat:'<path fill="currentColor" d="m12 13.4l-4.9 4.9q-.275.275-.7.275t-.7-.275t-.275-.7t.275-.7l4.9-4.9l-4.9-4.9q-.275-.275-.275-.7t.275-.7t.7-.275t.7.275l4.9 4.9l4.9-4.9q.275-.275.7-.275t.7.275t.275.7t-.275.7L13.4 12l4.9 4.9q.275.275.275.7t-.275.7t-.7.275t-.7-.275z"/>',ev:'<path fill="currentColor" d="M4 19v-9q0-.475.213-.9t.587-.7l6-4.5q.525-.4 1.2-.4t1.2.4l6 4.5q.375.275.588.7T20 10v9q0 .825-.588 1.413T18 21h-3q-.425 0-.712-.288T14 20v-5q0-.425-.288-.712T13 14h-2q-.425 0-.712.288T10 15v5q0 .425-.288.713T9 21H6q-.825 0-1.412-.587T4 19"/>',tamam:'<path fill="currentColor" d="m9.55 15.15l8.475-8.475q.3-.3.7-.3t.7.3t.3.713t-.3.712l-9.175 9.2q-.3.3-.7.3t-.7-.3L4.55 13q-.3-.3-.288-.712t.313-.713t.713-.3t.712.3z"/>',ruzgar:'<path fill="currentColor" d="M11.5 20q-.8 0-1.487-.4T8.9 18.5q-.275-.5-.012-1T9.7 17q.325 0 .575.2t.45.45q.125.175.338.263T11.5 18q.425 0 .713-.288T12.5 17t-.288-.712T11.5 16H3q-.425 0-.712-.288T2 15t.288-.712T3 14h8.5q1.25 0 2.125.875T14.5 17t-.875 2.125T11.5 20M3 10q-.425 0-.712-.288T2 9t.288-.712T3 8h12.5q.625 0 1.063-.437T17 6.5t-.437-1.062T15.5 5q-.4 0-.75.188t-.55.537q-.175.3-.425.538t-.6.237q-.5 0-.812-.375t-.163-.8q.35-1.05 1.263-1.687T15.5 3q1.45 0 2.475 1.025T19 6.5t-1.025 2.475T15.5 10zm16.95 7.7q-.5.225-.975-.062T18.5 16.8q0-.35.238-.587t.537-.413q.35-.2.538-.55T20 14.5q0-.625-.437-1.062T18.5 13H3q-.425 0-.712-.288T2 12t.288-.712T3 11h15.5q1.45 0 2.475 1.025T22 14.5q0 1.05-.55 1.913t-1.5 1.287"/>',konum:'<path fill="currentColor" d="M11 21.95v-1q-3.125-.35-5.363-2.587T3.05 13h-1q-.425 0-.712-.288T1.05 12t.288-.712T2.05 11h1q.35-3.125 2.588-5.363T11 3.05v-1q0-.425.288-.712T12 1.05t.713.288t.287.712v1q3.125.35 5.363 2.588T20.95 11h1q.425 0 .713.288t.287.712t-.287.713t-.713.287h-1q-.35 3.125-2.587 5.363T13 20.95v1q0 .425-.288.713T12 22.95t-.712-.287T11 21.95m5.95-5Q19 14.9 19 12t-2.05-4.95T12 5T7.05 7.05T5 12t2.05 4.95T12 19t4.95-2.05m-7.775-2.125Q8 13.65 8 12t1.175-2.825T12 8t2.825 1.175T16 12t-1.175 2.825T12 16t-2.825-1.175"/>'},et=(a,e="")=>`<svg class="ik ${e}" viewBox="0 0 24 24" aria-hidden="true">${Ig[a]||""}</svg>`;var zh={};kp(zh,{UZUN:()=>Dh,gunAdi:()=>ap,gunSec:()=>sp,isle:()=>Pi,sakla:()=>hr,san:()=>op,sayfa:()=>Nh,tazele:()=>ps,yildiz:()=>ur});var Zd=(a,e)=>{try{return JSON.parse(localStorage.getItem("yo_"+a))??e}catch{return e}},Qd=(a,e)=>{try{localStorage.setItem("yo_"+a,JSON.stringify(e))}catch{}},Yo=a=>(a/1e3).toLocaleString("tr",{maximumFractionDigits:a<1e4?1:0}),ep=[{t:"yol",h:1e4,ad:"10 km yol yap"},{t:"temiz",h:3e3,ad:"Çarpmadan 3 km git"},{t:"puan",h:1500,ad:"Tek sürüşte 1.500 puan"},{t:"yol",h:15e3,ad:"15 km yol yap"},{t:"temiz",h:5e3,ad:"Çarpmadan 5 km git"}],tp=[{t:"gecis",h:20,ad:"20 araba geç"},{t:"kazan",h:1,ad:"Bir yarış kazan"},{t:"ilk3",h:2,ad:"İki yarışta ilk üçe gir"},{t:"tur",h:6,ad:"6 tur tamamla"},{t:"gecis",h:35,ad:"35 araba geç"},{t:"kupa",h:1,ad:"Bir kupayı bitir"}],ip=[...Object.entries(ai).map(([a,e])=>({t:"yol",h:4e3,f:{harita:a},ad:e.ad+": 4 km"})),{t:"yol",h:4e3,f:{hava:"yagmur"},ad:"Yağmurda 4 km"},{t:"yol",h:5e3,f:{saat:"gece"},ad:"Gece 5 km"},{t:"yol",h:3e3,f:{hava:"sis"},ad:"Siste 3 km"}],Dh=[{t:"yol",ad:"Toplam yol",b:[25e3,1e5,25e4,5e5,1e6,25e5]},{t:"gecis",ad:"Geçilen araba",b:[50,250,1e3,3e3]},{t:"kazan",ad:"Kazanılan yarış",b:[1,5,20,50]}],Dg=[[0,"Çaylak"],[5,"Şoför"],[15,"Usta"],[35,"Kaptan"],[70,"Efsane"]],ap=(a=new Date)=>`${a.getFullYear()}-${a.getMonth()+1}-${a.getDate()}`,Mt=null,fa=null,ds=0,rp=0;function sp(a){let e=7;for(let i of a)e=e*31+i.charCodeAt(0)>>>0;let t=i=>(e=e*1103515245+12345>>>0,(e>>>8)%i);return[ep[t(ep.length)],ip[t(ip.length)],tp[t(tp.length)]].map(i=>({...i,p:0}))}function ps(){return ds&&hr(),Mt=Object.assign({yol:0,canli:0,temiz:0,puan:0,gecis:0,yaris:0,kazan:0,kupa:0,yildiz:0,u:{}},Zd("ist",{})),fa=Zd("gun",null),Uh()}function Uh(){if(!Mt)return ps();let a=ap();return(fa==null?void 0:fa.g)!==a&&(fa={g:a,m:sp(a)},ds=1),fa.m}function hr(){ds&&(Qd("ist",Mt),Qd("gun",fa),ds=0,rp=performance.now())}function Pi(a,e,t={}){let i=[],n=a==="temiz"||a==="puan",r=Uh();if(!(e>0))return i;ds=1,a in Mt&&(Mt[a]=n?Math.max(Mt[a],e):Mt[a]+e);for(let s of r)s.t!==a||s.p>=s.h||s.f&&Object.keys(s.f).some(o=>s.f[o]!==t[o])||(s.p=Math.min(s.h,n?Math.max(s.p,e):s.p+e),s.p>=s.h&&(Mt.yildiz++,i.push([s.ad,1])));for(let s of Dh)if(s.t===a)for(;(Mt.u[a]||0)<s.b.length&&Mt[a]>=s.b[Mt.u[a]||0];){let o=s.b[Mt.u[a]||0];Mt.u[a]=(Mt.u[a]||0)+1,Mt.yildiz+=2,i.push([`${s.ad}: ${a==="yol"?Yo(o)+" km":o}`,2])}return(i.length||performance.now()-rp>4e3)&&hr(),i}var ur=()=>(Uh(),Mt.yildiz),op=(a=ur())=>Dg.filter(e=>e[0]<=a).pop()[1],np=a=>`<p class="cb"><i style="width:${Math.min(100,a*100).toFixed(1)}%"></i></p>`,us=(a,e)=>a==="yol"||a==="temiz"?Yo(e)+" km":Math.floor(e).toLocaleString("tr");function Nh(a,e,t){let i=ps(),n=Mt.yildiz,r=t.find(s=>s[2]>n);return{ust:`${n} yıldız · ${op(n)}`,odul:r?`${r[2]} yıldızda yeni renk: ${r[0]}`:"Bütün renkler açıldı",ic:`
	<div class="cam gk"><h3>Bugün</h3>${i.map(s=>{let o=s.p>=s.h;return`<div class="gs${o?" ok":""}">${a(o?"tamam":"yildiz")}<div><b>${s.ad}</b>${o?"<span>Tamam, 1 yıldız</span>":np(s.p/s.h)+`<span>${us(s.t,s.p)} / ${us(s.t,s.h)}</span>`}</div></div>`}).join("")}</div>
	<div class="cam gk"><h3>Uzun hedefler</h3>${Dh.map(s=>{let o=Mt.u[s.t]||0,l=s.b[o],c=Mt[s.t];return`<div class="gs${l?"":" ok"}">${a(l?"kupa":"tamam")}<div><b>${s.ad}</b>${l?np(c/l)+`<span>${us(s.t,c)} / ${us(s.t,l)}</span>`:`<span>${us(s.t,c)}</span>`}</div></div>`}).join("")}</div>
	<div class="cam gk rk"><h3>Rekorlar</h3><dl>${[[e[1]?`En iyi tur <small>${e[1]}</small>`:"En iyi tur",e[0]],["En uzun temiz",Mt.temiz?Yo(Mt.temiz)+" km":"–"],["En yüksek puan",Mt.puan?Math.round(Mt.puan).toLocaleString("tr"):"–"],["Yarış",Mt.yaris?`${Mt.kazan} birincilik / ${Mt.yaris}`:"–"],["Kupa",Mt.kupa||"–"],["Arabanla birlikte",Mt.canli?Yo(Mt.canli)+" km":"–"]].map(([s,o])=>`<dt>${s}</dt><dd>${o}</dd>`).join("")}</dl></div>`}}var rt=(a,e=document)=>e.querySelector(a),ct=Object.fromEntries(new URLSearchParams(location.search)),ln=(a,e)=>{try{return JSON.parse(localStorage.getItem("yo_"+a))??e}catch{return e}},mr=(a,e)=>{try{localStorage.setItem("yo_"+a,JSON.stringify(e))}catch{}},gr=a=>`${Math.floor(a/60)}:${(a%60).toFixed(1).padStart(4,"0")}`.replace(".",","),vr={acik:"Açık",bulut:"Bulutlu",yagmur:"Yağmur",sis:"Sis",kar:"Kar"},pe=Object.assign({renk:0,harita:"sahil",hava:"acik",saat:"aksam",zor:"orta",gaz:1,ses:1,mod:"yaris",plaka:"34 YLD 210",cam:"arka",tur:"5",yol:"uzun",yer:"tel",egim:0},ln("sec",{}));for(let a of["harita","hava","saat","zor","mod","plaka","tur","yol"])ct[a]&&(pe[a]=ct[a]);ct.renk&&(pe.renk=+ct.renk);var Ug={2:"2",5:"5",10:"10",kupa:"Kupa",tkupa:"Türkiye"},Ng={uzun:"Uzun yol",tek:"Tek yer"},fr=[["orman","acik","gunduz"],["sahil","acik","aksam"],["yayla","bulut","gunduz"],["kapadokya","acik","gunduz"],["bogaz","acik","aksam"],["tokyo","yagmur","gece"],["kar","kar","gunduz"],["orman","sis","gunduz"],["kapadokya","acik","aksam"],["yayla","sis","gunduz"],["sahil","bulut","gunduz"],["bogaz","acik","gece"],["kar","acik","aksam"],["orman","yagmur","aksam"],["yayla","acik","aksam"],["sahil","acik","gunduz"],["tokyo","acik","gece"],["kapadokya","acik","gece"],["bogaz","yagmur","gunduz"],["orman","acik","gece"]],Gh=+(ct.etap||8e3),zg=()=>pe.mod==="surus"&&pe.yol==="uzun",jh=()=>pe.mod==="yaris"&&!!$o[pe.tur],$o={kupa:[["orman","acik","gunduz"],["sahil","acik","aksam"],["kar","kar","gunduz"],["tokyo","yagmur","gece"]],tkupa:[["sahil","acik","gunduz"],["yayla","bulut","gunduz"],["kapadokya","acik","aksam"],["bogaz","acik","gece"]]},Fg=[10,7,5,3,2,1],Og=["Sen","Poyraz","Lodos","Karayel","Meltem","Bora"],Bt=null,ri=null,ms=null,Zo=["orman","sahil","yayla","bogaz","kapadokya","tokyo"],Vh=()=>!!ln("gid",0)&&Nt.hiz>=8,vp=()=>wn==="yolcu"&&pe.yer==="arac"&&!Vh(),Qo=()=>$o[pe.tur]||$o.kupa,Vn=()=>mr("sec",pe),gt=rt("#ui"),Fe=window.Yolda,H,wn=ct.rol||"",Nt={hiz:-1,hava:"acik",saat:"gunduz",dz:0};CanvasRenderingContext2D.prototype.roundRect||=function(a,e,t,i,n){n=Math.min(+((n==null?void 0:n[0])??n)||0,t/2,i/2),this.moveTo(a+n,e),this.arcTo(a+t,e,a+t,e+i,n),this.arcTo(a+t,e+i,a,e+i,n),this.arcTo(a,e+i,a,e,n),this.arcTo(a,e,a+t,e,n),this.closePath()};window.addEventListener("error",a=>{var e;return(e=Fe==null?void 0:Fe.hata)==null?void 0:e.call(Fe,String(a.message).slice(0,200))});window.addEventListener("unhandledrejection",a=>{var e,t;return(t=Fe==null?void 0:Fe.hata)==null?void 0:t.call(Fe,String(((e=a.reason)==null?void 0:e.message)||a.reason).slice(0,200))});var gp;try{H=new Xo(rt("#o"))}catch(a){throw gt.className="yukle",gt.innerHTML='<div class="cam yk"><b>Oyun açılamadı</b><span>Bu ekran üç boyutlu görüntüyü desteklemiyor</span></div>',(gp=Fe==null?void 0:Fe.hata)==null||gp.call(Fe,"webgl "+a.message),a}H.base=window.VARLIK||"../varlik/";var ke="",Tn=0,zt=!1,lp=0,pt=null,Zt=(a,e,t="")=>`<div class="cam ${a}" ${t}>${e}</div>`,br=()=>Fe?xt("don",et("kapat")+"Yolda","Uygulamaya dön",'data-a="kapat"'):"",xt=(a,e,t,i="")=>`<button class="cam dg ${a}" aria-label="${t}" ${i}>${e}</button>`;function el(){if(!pe.ses||pt)return;let a=window.AudioContext||window.webkitAudioContext;if(!a)return;let e=new a,t=e.createGain(),i=e.createOscillator(),n=e.createOscillator(),r=e.createBiquadFilter(),s=e.createGain(),o=e.createBuffer(1,e.sampleRate*2,e.sampleRate),l=o.getChannelData(0),c=e.createBufferSource(),h=e.createBiquadFilter(),u=e.createGain(),d=0;for(let p=0;p<l.length;p++)d=d*.97+(Math.random()*2-1)*.1,l[p]=d*2;i.type="sawtooth",n.type="triangle",r.type="lowpass",r.frequency.value=420,s.gain.value=0,u.gain.value=0,c.buffer=o,c.loop=!0,h.type="bandpass",h.frequency.value=500,h.Q.value=.4,i.connect(r),n.connect(r),r.connect(s).connect(t),c.connect(h).connect(u).connect(t),t.gain.value=.5,t.connect(e.destination),i.start(),n.start(),c.start(),pt={a:e,v:t,m1:i,m2:n,lp:r,mg:s,nf:h,ng:u}}function Bg(a,e,t,i){if(!pt)return;let n=pt.a.currentTime,r=Math.min(1,a%14/14),s=46+a*.9+r*34+e*8;pt.m1.frequency.setTargetAtTime(s,n,.08),pt.m2.frequency.setTargetAtTime(s*2.01,n,.08),pt.lp.frequency.setTargetAtTime(260+a*11+e*240,n,.1),pt.mg.gain.setTargetAtTime(zt?0:.05+e*.05,n,.1),pt.ng.gain.setTargetAtTime(zt?0:Math.min(.5,a*.006+t*.9+(i?.25:0)),n,.08),pt.nf.frequency.setTargetAtTime(t>.06?1300:i?240:420+a*9,n,.1)}var tl=(a,e=.16)=>{if(!pt)return;let t=pt.a.createOscillator(),i=pt.a.createGain(),n=pt.a.currentTime;t.frequency.value=a,i.gain.setValueAtTime(.16,n),i.gain.exponentialRampToValueAtTime(.001,n+e),t.connect(i).connect(pt.v),t.start(),t.stop(n+e)};function fi(){var a,e;ke==="canli"&&Object.assign(pe,ln("sec",{})),Bt=null,ke="garaj",H.renk=pe.renk,(a=H.plakaYaz)==null||a.call(H,pe.plaka),H.garaj({kay:innerWidth>innerHeight?.15:0,fov:innerWidth>innerHeight?25:42}),H.derle(),gt.className="garaj",ps(),((e=Ci[pe.renk])==null?void 0:e[2])>ur()&&(pe.renk=0),gt.innerHTML=`<div class="ust"><div class="ad"><b>Corolla</b><span>1.8 Hybrid · E210</span></div><div class="bos"></div>${wn==="yolcu"?Zt("sira yer",`<button data-s="yer:tel" class="${pe.yer==="arac"?"":"on"}">Telefonda</button><button data-s="yer:arac" class="${pe.yer==="arac"?"on":""}">Araç ekranında</button>`):""}${xt("oy",et("yildiz")+`<b>${ur()}</b> Görevler`,"Görevler ve rekorlar",'data-a="gorev"')}${xt("yuv",et("ayar"),"Ayarlar",'data-a="ayar"')}${br()}</div>
	<div class="modlar">${[["yaris","bayrak","Yarış","Altı araba. İki turdan dört yarışlık kupaya."],["surus","yol","Sürüş","Yarış yok. Bitmeyen yol, değişen hava ve gün."]].map(t=>xt("mod"+(pe.mod===t[0]?" on":""),`<i>${et(t[1])}</i><div><b>${t[2]}</b><span>${t[3]}</span></div>`,t[2],`data-mod="${t[0]}"`)).join("")}</div>
	<div class="alt">${Zt("renk",Ci.map((t,i)=>t[2]>ur()?"":`<button aria-label="${t[0]}" data-renk="${i}" class="${i===pe.renk?"on":""}" style="--c:#${t[1].toString(16).padStart(6,"0")}"></button>`).join("")+`<span>${Ci[pe.renk][0]}</span>`)}
	${xt("plk",`<em></em><b>${pe.plaka}</b>${et("kalem")}`,"Plakayı değiştir",'data-a="plaka"')}<div class="bos"></div>${xt("ana","Harita seç"+et("sag"),"Harita seç",'data-a="sec"')}</div><div id="bil"></div>`}function Hh(){ke="sec";let a=pe.mod==="yaris",e=jh();gt.className="sec"+(e?" kp":"");let t=(i,n,r,s)=>Zt("sira",`<u>${i}</u>`+Object.entries(n).map(([o,l])=>`<button data-s="${r}:${o}" class="${pe[r]===o?"on":""}">${s?et(s[o]||o):""}<span>${Array.isArray(l)?l[0]:l}</span></button>`).join(""));gt.innerHTML=`<div class="ark" style="background-image:url(${gs(pe.harita)})"></div><div class="ust"><div class="ad"><b>${a?"Yarış":"Sürüş"}</b><span>Nerede, nasıl bir günde?</span></div><div class="bos"></div>${xt("yuv",et("araba"),"Garaj",'data-a="garaj"')}${br()}</div>
	<div class="har">${(e?Qo().map(i=>[i[0],ai[i[0]]]):Object.entries(ai)).map(([i,n])=>`<button class="kart ${pe.harita===i?"on":""}" data-s="harita:${i}" style="background-image:url(${gs(i)})"><div><b>${n.ad}</b><span>${e?Qo().findIndex(r=>r[0]===i)+1+". yarış":n.alt}</span></div></button>`).join("")}</div>
	<div class="sec2">${t("Hava",vr,"hava",{})}${a?t("Rakipler",Wo,"zor"):Zt("hap lim",`<b>${jo[pe.harita]}</b><span>km/s sınır</span>`)}</div>
	<div class="alt">${t("Zaman",hs,"saat",{})}${a?t("Tur",Ug,"tur"):t("Yol",Ng,"yol")}<div class="bos"></div>${xt("ana",et("oyna")+(vp()?"Araçta başlat":"Başla"),"Başla",'data-a="basla"')}</div><div id="bil"></div>`}var gs=a=>`${window.VARLIK||"../varlik/"}r_${a}.webp`,Gg=()=>{let a=Object.entries(ln("rekor",{})).filter(e=>e[1]&&ai[e[0]]).sort((e,t)=>e[1]-t[1])[0];return a?[gr(a[1]),ai[a[0]].ad]:["–",""]};function Vg(){ke="gorev";let a=Nh(et,Gg(),Ci);gt.className="sec gor",gt.innerHTML=`<div class="ark" style="background-image:url(${gs(pe.harita)})"></div><div class="ust"><div class="ad"><b>Görevler</b><span>${a.ust}</span></div><div class="bos"></div>${xt("yuv",et("araba"),"Garaj",'data-a="garaj"')}${br()}</div><div class="gkl">${a.ic}</div><div class="odul">${et("yildiz")}${a.odul}</div><div id="bil"></div>`}function cp(){var i;(i=rt("#dr"))==null||i.remove();let a=document.createElement("div"),e=(n,r,s)=>`<div class="ay"><div><b>${n}</b>${r?`<span>${r}</span>`:""}</div><div class="sg">${s.map(([o,l,c])=>`<button data-t="${l}" class="${c?"on":""}">${o}</button>`).join("")}</div></div>`;a.id="dr";let t=!!ln("gid",0);a.innerHTML=Zt("sonuc ayr",`<div class="ayu"><h1>Ayarlar</h1>${xt("ana","Tamam","Tamam",'data-a="kapa"')}</div>${wn?e("Araba giderken oyun",t?"Araç ekranı arabayı izler, yolcu kendi telefonunda oynar":"Yolcu telefonuyla araç ekranında oynar",[["Araç ekranında","gid:0",!t],["Yalnız telefonda","gid:1",t]]):""}${e("Ses","",[["Kapalı","ses:0",!pe.ses],["Açık","ses:1",pe.ses]])}${e("Gaz",pe.gaz?"Araba kendi hızlanır, sen fren ve yön verirsin":"Gaza sen basarsın",[["Kendiliğinden","gaz:1",pe.gaz],["Pedalla","gaz:0",!pe.gaz]])}${wn==="arac"?"":e("Yön",pe.egim?"Telefonu direksiyon gibi çevir":"Ekrandaki topu sağa sola çek",[["Dokunarak","egim:0",!pe.egim],["Çevirerek","egim:1",pe.egim]])}`),gt.append(a)}var dr="";function Hg(){var e;dr=pe.plaka,(e=rt("#dr"))==null||e.remove();let a=document.createElement("div");a.id="dr",a.innerHTML=Zt("sonuc plp",`<div class="ayu">${xt("","Vazgeç","Vazgeç",'data-a="kapa"')}<div class="plg"><em>TR</em><b id="py"></b></div>${xt("ana","Tamam","Tamam",'data-a="plkal"')}</div>${["1234567890","QWERTYUIOP","ASDFGHJKL","ZXCVBNM"].map((t,i)=>`<div class="tr">${[...t].map(n=>`<button data-p="${n}">${n}</button>`).join("")}${i===3?'<button data-p=" " class="bs">Boşluk</button><button data-p="<" class="sl" aria-label="Sil">Sil</button>':""}</div>`).join("")}`),gt.append(a),bp()}var bp=()=>{let a=rt("#py");a&&(a.textContent=dr||" ")};function Xh(a){let e=pe.mod==="yaris";gt.className="hud "+(a?"canli":e?"y":"s")+(H.ic?" ici":"");let t=Zt("har2",`<svg viewBox="0 0 100 100"><path d="${H.path}"/><g id="nok"></g></svg>`);if(a){gt.innerHTML=`<div class="ust">${Zt("hap cn",'<i class="nb"></i><b>Canlı</b><span id="cy">arabanla birlikte gidiyor</span>')}<div class="bos"></div>${xt("oy",et("oyna")+"Oyna","Oyna",'data-a="garaj" id="oyna" hidden')}${Zt("hap",et(pe.hava==="acik"?pe.saat:pe.hava)+`<b>${vr[pe.hava]}</b>`)}${br()}</div><div class="alt">${Zt("hizb",'<b id="hz">0</b><span>km/s</span>')}<div class="bos"></div></div>`;return}gt.innerHTML=`<div class="ust">${e?Zt("yer",`<b id="yr">6</b><span>/6</span><div><u>Tur</u><b id="tr">1/${H.turSay}</b></div><div><u>Süre</u><b id="sr">0:00,0</b></div>`):Zt("yer",'<b id="kt">×1</b><div class="gn"><u>Temiz sürüş</u><p class="cb"><i id="tz"></i></p></div><div><u>Puan</u><b id="pn">0</b></div><div><u>Yol</u><b id="km">0,0 km</b></div>')}<div class="bos"></div>${t}<div class="dik">${xt("yuv",et("dur"),"Duraklat",'data-a="dur"')}${xt("yuv",et("foto"),"Kamera",'data-a="cam"')}</div>${br()}</div>
	<div id="orta"></div><div id="bil"></div>
	<div class="alt"><div class="cam yonl" id="dir"><i class="l">${et("sol")}</i><i class="r">${et("sag")}</i><em id="tpz"></em></div><div class="bos"></div>
	<div class="hizb2"><b id="hz">0</b><span>km/s</span>${e?"":`<u id="lm">${H.limit}</u>`}</div><div class="bos"></div>
	<div class="ped"><div class="kos">${xt("yuv",et("selek"),"Selektör",'id="sl"')}${xt("yuv",et("korna"),"Korna",'id="kn"')}</div>${e?`<button class="cam pd gc" id="gc" aria-label="Güç"><svg viewBox="0 0 80 80"><circle cx="40" cy="40" r="36"/><circle id="gh" class="d" cx="40" cy="40" r="36" pathLength="100"/></svg>${et("guc")}<span>Güç</span></button>`:""}<button class="cam pd fr" id="fr" aria-label="Fren"><b></b><span>Fren</span></button>${pe.gaz?"":'<button class="cam pd gz" id="gz" aria-label="Gaz"><b></b><span>Gaz</span></button>'}</div></div>`,qg()}function qg(){let a=rt("#dir"),e=rt("#tpz"),t=null,i=0,n=s=>{let o=a.getBoundingClientRect(),l=Math.max(-1,Math.min(1,(s.clientX-o.left-o.width/2)/(o.width/2-24)));H.in.steer=Math.sign(l)*Math.pow(Math.abs(l),1.35),e.style.transform=`translateX(${l*(o.width/2-30)}px)`};a.onpointerdown=s=>{t=s.pointerId,a.setPointerCapture(t),n(s)},a.onpointermove=s=>{s.pointerId===t&&n(s)},a.onpointerup=a.onpointercancel=()=>{t=null,H.in.steer=0,e.style.transform=""};let r=(s,o)=>{let l=rt(s);l&&(l.onpointerdown=c=>{l.setPointerCapture(c.pointerId),H.in[o]=1,l.classList.add("on")},l.onpointerup=l.onpointercancel=()=>{H.in[o]=0,l.classList.remove("on")})};yp(Jo,xp),r("#gc","guc"),r("#fr","fren"),r("#gz","gas"),H.in={steer:0,gas:pe.gaz?1:0,fren:0,guc:0}}var ma=null;function Jo(a){var n;if(a&&((n=H.yolVer)==null||n.call(H,45)),!a||!pe.ses){if(ma){let r=(pt==null?void 0:pt.a.currentTime)||0;ma.q.gain.setTargetAtTime(0,r,.025),ma.o.forEach(s=>s.stop(r+.2)),ma=null}return}if(el(),!pt||ma)return;let e=pt.a,t=e.createGain(),i=e.createBiquadFilter();i.type="lowpass",i.frequency.value=2400,t.gain.value=0,t.gain.setTargetAtTime(.17,e.currentTime,.012),i.connect(t).connect(pt.v),ma={q:t,o:[415,520].map(r=>{let s=e.createOscillator();return s.type="sawtooth",s.frequency.value=r,s.connect(i),s.start(),s})}}var xp=()=>{ke==="oyun"&&!zt&&H.selektor()};function yp(a,e){let t=rt("#kn"),i=rt("#sl");t&&(t.onpointerdown=n=>{var r;t.setPointerCapture(n.pointerId),t.classList.add("on"),(r=navigator.vibrate)==null||r.call(navigator,10),a(1)},t.onpointerup=t.onpointercancel=()=>{t.classList.remove("on"),a(0)},i.onpointerdown=()=>{var n;i.classList.add("on"),setTimeout(()=>i.classList.remove("on"),600),(n=navigator.vibrate)==null||n.call(navigator,10),e()})}var hp,on=(a,e)=>{let t=rt("#bil");t&&(t.innerHTML=Zt("hap",(e?et(e):"")+`<b>${a}</b>`),t.className="on",clearTimeout(hp),hp=setTimeout(()=>t.className="",1700))};wn==="yolcu"&&!ln("yerSec",0)&&(pe.yer="arac");wn==="arac"&&(pe.cam="ic");var _p=a=>a.canli?[Zo[a.i%Zo.length],Nt.hava,Nt.saat]:fr[a.i];async function Wg(){var l;let a=Bt,e=_p(a);if(!e||a.gec)return;a.gec=1;let t=document.createElement("div");t.id="tunel",t.innerHTML=`<div><span>${a.canli?"Sırada":((a.km+H.yolu)/1e3|0)+". kilometre"}</span><b>${ai[e[0]].ad}</b><span>${vr[e[1]]} · ${hs[e[2]]}</span></div>`,gt.append(t),requestAnimationFrame(()=>t.classList.add("on")),await new Promise(c=>setTimeout(c,750));let i={puan:H.puan,temiz:H.temiz,kat:H.kat,sure:H.sure},n=H.cars[0].v;a.km+=H.yolu,H.yolu=0,a.bas=0;let r={harita:e[0],hava:e[1],saat:e[2]};try{await H.yukle(r)}catch{a.gec=0,a.bas=0,t.remove();return}if(Bt!==a||ke==="garaj"||(H.basla({...H.o,...r,v:n,s:60}),await H.derle(),Bt!==a||ke==="garaj"))return;Object.assign(H,i),a.i=(a.i+1)%fr.length,!a.canli&&fr[a.i][0]===r.harita&&(a.i=(a.i+1)%fr.length),a.gec=0,a.on=0,a.canli&&(Object.assign(pe,r),Xh(1),gt.append(t));let s=rt(".har2 path");s&&s.setAttribute("d",H.path);let o=rt("#lm");o&&(o.textContent=H.limit),H.yerlestir(1/60),H.ciz(),Tn=performance.now(),pr=0,ct.dene&&console.log("etap",a.canli||"",a.km|0,r.harita,r.hava,r.saat,"hiz",Math.round(n*3.6),Math.round(H.cars[0].v*3.6),"geo",H.ren.info.memory.geometries,"doku",H.ren.info.memory.textures,"js",((l=performance.memory)==null?void 0:l.usedJSHeapSize)>>20,"puan",H.puan|0),t.classList.remove("on"),setTimeout(()=>t.remove(),800)}async function ga(a={}){var t,i;if(vp()&&!a.canli){Fe==null||Fe.arac("basla",JSON.stringify(pe)),Sp();return}Bt=null,jh()&&!a.canli?((!ri||ri.i>=4)&&(ri={i:0,p:[0,0,0,0,0,0]}),[pe.harita,pe.hava,pe.saat]=Qo()[ri.i]):ri=null,zg()&&!a.canli&&(Bt={i:(fr.findIndex(r=>r[0]===pe.harita)+1)%fr.length,km:0}),a.canli&&(Bt={canli:1,i:Zo.indexOf(pe.harita)+1,km:0}),ke="yukle",gt.className="yukle",gt.innerHTML=`<div class="ark" style="background-image:url(${gs(pe.harita)})"></div>${Zt("yk",`<b>${ai[pe.harita].ad}</b><span>${vr[pe.hava]} · ${hs[pe.saat]}</span><p class="cb"><i></i></p>`)}`,await new Promise(n=>setTimeout(n,60));try{await H.yukle(pe)}catch(n){(t=Fe==null?void 0:Fe.hata)==null||t.call(Fe,n.message),fi();return}if(ke!=="yukle")return;a.canli||el(),Sn=null;try{H.renk=pe.renk,H.basla({harita:pe.harita,hava:pe.hava,saat:pe.saat,mod:pe.mod,zor:pe.zor,plaka:pe.plaka,cam:pe.cam,s:+(ct.s||60),v:0,tur:$o[pe.tur]?4:+pe.tur,...a}),await H.derle()}catch(n){(i=Fe==null?void 0:Fe.hata)==null||i.call(Fe,"dünya: "+n.message),fi(),on("Bu yer açılamadı");return}if(ke!=="yukle")return;H.yerlestir(1/60),H.ciz(),Tn=performance.now(),pr=0,zt=!1,ke=a.canli?"canli":"oyun",H.olay=(n,r)=>{var s;if(n==="tur"&&Yh(Pi("tur",1)),n==="basla"&&(tl(990,.5),on("Başla!")),n==="tur"&&r){let o=pe.harita,l=ln("rekor",{});!l[o]||r<l[o]?(l[o]=r,mr("rekor",l),on(`En iyi tur ${gr(r)}`,"kupa")):on(`Tur ${gr(r)}`,"sure")}n==="kat"&&(on(`Temiz sürüş ×${r}`,"temiz"),tl(700)),n==="carp"&&((s=navigator.vibrate)==null||s.call(navigator,40)),n==="kurtar"&&(on("Yola döndün"),gt.classList.remove("kur"),gt.offsetWidth,gt.classList.add("kur")),n==="bitti"&&setTimeout(Mp,1800,r)},H.gercek=a.canli?Nt.hiz:null,H.havaAd=vr[pe.hava],Xh(!!a.canli);let e=window.yolda.bek;window.yolda.bek=null,e!=null&&window.yolda.komut("basla",e)}function Mp(a){if(ke!=="oyun")return;ke="bitti",gt.className="bitti",a={...a,ys:a.sira};let e=a.sira<=3?4-a.sira:0,t="",i="Yeniden yarış";if(ri){a.dizi.forEach((r,s)=>ri.p[r]+=Fg[s]),ri.i++;let n=ri.p.map((r,s)=>[r,s]).sort((r,s)=>s[0]-r[0]||r[1]-s[1]);t=`<div class="tbl">${n.map(([r,s],o)=>`<div class="${s?"":"ben"}"><u>${o+1}</u><b>${Og[s]}</b><span>${r}</span></div>`).join("")}</div>`,i=ri.i<4?"Sıradaki: "+ai[Qo()[ri.i][0]].ad:"Yeni kupa",ri.i>=4&&(a={...a,sira:1+n.findIndex(r=>!r[1]),kupa:1})}Yh([...Pi("yaris",1),...a.sira===1&&!a.kupa?Pi("kazan",1):[],...a.ys<=3?Pi("ilk3",1):[],...a.kupa?Pi("kupa",1):[]]),hr(),window.yolda.sonuc={sira:a.sira,dv:i},gt.innerHTML=Zt("sonuc",`<div class="yl">${[1,2,3].map(n=>`<i class="${n<=e?"on":""}">${et("yildiz")}</i>`).join("")}</div><h1>${a.sira}. oldun</h1>${t}<div class="uc"><div><u>Toplam</u><b>${gr(a.sure)}</b></div><div><u>En iyi tur</u><b>${gr(a.tur)}</b></div><div><u>Harita</u><b>${ai[pe.harita].ad}</b></div></div><div class="iki">${xt("",et("araba")+"Garaj","Garaj",'data-a="garaj"')}${xt("ana",(ri&&ri.i<4?et("oyna"):et("yine"))+i,i,'data-a="basla"')}</div>`)}function jg(a){let e=ln("sec",{});Object.assign(pe,{harita:Nt.hava==="kar"?"kar":(a||Zo.includes(e.harita))&&e.harita?e.harita:"orman",hava:Nt.hava,saat:Nt.saat,mod:"surus"}),ri=null,zt=!1,ga({canli:1,auto:1,v:Math.max(0,Nt.hiz)/3.6,hiz:Math.max(0,Nt.hiz)/3.6})}var dt={s:0,f:0,g:1,u:0,tut:null,sen:0},Fh=0,up="";function Sp(){ke="kumanda",ms=null,dt.s=dt.f=dt.u=0,dt.g=pe.gaz?1:0;let a=pe.mod==="yaris";gt.className="kumanda",gt.innerHTML=`<div class="ark" style="background-image:url(${gs(pe.harita)})"></div><div class="ust">${Zt("hap cn",`<i class="nb"></i><b>Araç ekranında</b><span id="kh">${ai[pe.harita].ad}</span>`)}<div class="bos"></div>${Zt("hap",'<b id="k1">–</b><span id="k2"></span>')}${xt("oy",et("oyna")+"Oyna","Oyna",'data-k="basla" id="yz" hidden')}${xt("yuv",et("dur"),"Duraklat",'data-k="dur" id="kd"')}${xt("yuv",et("foto"),"Kamera",'data-k="cam"')}${xt("yuv",et("araba"),"Garaj",'data-k="garaj"')}${br()}</div>
	<div class="ort"><div class="dirk" id="dk"><div class="cam jk" id="jk"><i class="l">${et("sol")}</i><i class="r">${et("sag")}</i><em id="dg"></em></div><span id="dy">Sola sağa çek, aşağı çekince fren</span></div><div class="bos"></div><div class="kos">${xt("yuv",et("selek"),"Selektör",'id="sl"')}${xt("yuv",et("korna"),"Korna",'id="kn"')}</div><div class="pdl"><button class="cam pdk" id="pf" aria-label="Fren"><b></b><span>Fren</span></button>${pe.gaz?"":'<button class="cam pdk gz" id="pg" aria-label="Gaz"><b></b><span>Gaz</span></button>'}</div>${a?`<button class="cam gck" id="pu" aria-label="Güç"><svg viewBox="0 0 80 80"><circle cx="40" cy="40" r="36"/><circle id="gh" class="d" cx="40" cy="40" r="36" pathLength="100"/></svg>${et("guc")}<span>Güç</span></button>`:""}</div><div id="bil"></div>`;let e=(n,r)=>{let s=rt(n);s&&(s.onpointerdown=o=>{var l;s.setPointerCapture(o.pointerId),dt[r]=1,s.classList.add("on"),(l=navigator.vibrate)==null||l.call(navigator,12)},s.onpointerup=s.onpointercancel=()=>{dt[r]=0,s.classList.remove("on")})};e("#pf","f"),e("#pg","g"),e("#pu","u"),yp(n=>Fe==null?void 0:Fe.arac("korna",String(n)),()=>Fe==null?void 0:Fe.arac("selek",""));let t=rt("#jk"),i=n=>{let r=t.getBoundingClientRect(),s=r.width/2-34,o=n.clientX-r.left-r.width/2,l=n.clientY-r.top-r.height/2,c=Math.max(1,Math.hypot(o,l)/s),h=o/c/s;dt.y=l/c/s,dt.s=Math.sign(h)*Math.pow(Math.abs(h),1.3),dt.f=dt.y>.6?1:0};dt.y=0,t.onpointerdown=n=>{var r;t.setPointerCapture(n.pointerId),dt.tut=n.pointerId,(r=navigator.vibrate)==null||r.call(navigator,10),i(n)},t.onpointermove=n=>{n.pointerId===dt.tut&&i(n)},t.onpointerup=t.onpointercancel=()=>{dt.tut=null,dt.y=dt.f=0,dt.sen||(dt.s=0)}}window.addEventListener("devicemotion",a=>{var h;let e=ke==="kumanda",t=ke==="oyun"&&pe.egim,i=a.accelerationIncludingGravity;if(!(e||t)||!i||i.x==null)return;let{x:n,y:r}=i;if(Math.hypot(n,r)<3)return;let s=((h=screen.orientation)==null?void 0:h.angle)??window.orientation??90,o=(s===90?Math.atan2(r,n):s===270||s===-90?Math.atan2(-r,-n):Math.atan2(-n,r))*57.3,l=Math.max(0,Math.abs(o)-2)/30,c=Math.sign(o)*Math.min(1,l);if(t){H.in.steer=c;return}if(!dt.sen){dt.sen=1;let u=rt("#dy");u&&(u.textContent="Çek ya da telefonu direksiyon gibi çevir")}dt.tut==null&&(dt.s=dt.s*.6+c*.4)});function Tp(a){let e=rt("#dg");if(e){let i=e.parentNode.clientWidth/2-34;e.style.transform=`translate(${(Math.sign(dt.s)*Math.pow(Math.abs(dt.s),.77)*i).toFixed(1)}px,${((dt.y||0)*i).toFixed(1)}px)`}let t=[dt.s.toFixed(2),dt.f,dt.g,dt.u].join();(t!==up&&a-Fh>33||a-Fh>220)&&(up=t,Fh=a,Fe==null||Fe.gir(+dt.s.toFixed(2),dt.f,dt.g,dt.u))}window.yolda={arac(a,e,t){if(Nt.hiz=a,vr[e]&&(Nt.hava=e),hs[t]&&(Nt.saat=t),wn==="yolcu"&&ke==="kumanda"&&Vh()){Fe==null||Fe.arac("birak",""),ga().then(()=>on("Araba gidiyor, oyun telefonda"));return}if(wn!=="arac")return;Nt.dz=a<3?Nt.dz+1:0;let i=performance.now();if(i-(this.at||0)>600&&ke!=="yukle"&&(this.tik=(this.tik||0)+1),this.at=i,gt.classList.toggle("kilit",a>=8&&ke!=="canli"),a>=8&&ke&&ke!=="canli"&&ke!=="yukle"&&!((ke==="oyun"||ke==="bitti")&&this.yolcu())){jg();return}if(H.gercek=ke==="canli"?a:null,ke==="canli"){H.o.hiz=Math.max(0,a)/3.6;let n=rt("#oyna");n&&(n.hidden=Nt.dz<4);let r=rt("#cy");r&&(r.textContent=Nt.dz>=4?"araban duruyor":"arabanla birlikte gidiyor")}},hareket(a,e){ke!=="canli"||!H.o||(Nt.hiz=a,H.gercek=a,H.o.hiz=Math.max(0,a)/3.6,H.o.don=-e/57.3)},yolcu(){return!!this.yo&&this.tik<4&&!Vh()},gir(a,e,t,i){this.yo=performance.now(),this.tik=0,ke==="oyun"&&(H.in={steer:a,fren:e,gas:t,guc:i},this.son=this.yo,gt.classList.contains("uzak")||gt.classList.add("uzak"))},komut(a,e){if(a==="birak"){this.yo=0;return}if(a==="korna"||a==="selek"){ke==="oyun"&&!zt?a==="korna"?Jo(+e):xp():Jo(0);return}if(this.yo=performance.now(),this.tik=0,ke==="yukle"){a==="basla"&&(this.bek=e);return}if(ke==="canli"&&a!=="basla"){a==="cam"&&qh();return}ke==="canli"&&Object.assign(pe,ln("sec",{}),{cam:pe.cam}),a==="basla"?(e&&(Object.assign(pe,JSON.parse(e),{cam:pe.cam}),Vn()),zt&&(zt=!1),ga()):a==="dur"?va():a==="cam"?qh():a==="garaj"&&(zt=!1,fi())},durum(){let a=pe.mod==="yaris",e={e:ke,dur:zt,mod:pe.mod,harita:pe.harita};return ke==="canli"&&H.cars&&Object.assign(e,{hz:Nt.hiz,a:String(Math.max(0,Nt.hiz)),b:"km/s · arabanın hızı",dz:Nt.dz}),ke==="oyun"&&H.cars&&Object.assign(e,{hz:Math.round(H.cars[0].v*3.6),a:a?String(H.sira()):((((Bt==null?void 0:Bt.km)||0)+H.yolu)/1e3).toFixed(1).replace(".",","),b:a?`/6 · Tur ${Math.max(1,Math.min(H.turSay,H.cars[0].lap+1))}/${H.turSay}`:"km · ×"+H.kat,gu:H.guc,geri:H.hal==="geri"}),ke==="bitti"&&(e.s=this.sonuc),JSON.stringify(e)},durumYaz(a){var r,s;if(ke!=="kumanda"||!a)return;typeof a=="string"&&(a=JSON.parse(a));let e=ms==null?void 0:ms.e;ms=a;let t=(o,l)=>{let c=rt(o);c&&c.textContent!==l&&(c.textContent=l)};if(a.e==="yok"){fi(),on("Araç ekranındaki oyun kapandı");return}let i=rt("#yz");i&&(i.hidden=a.e!=="canli",rt("#kd").hidden=!i.hidden),t("#k1",a.a||"–"),t("#k2",a.dur?"Durdu":a.b||(a.e==="yukle"?"Yükleniyor":""));let n=rt("#gh");if(n&&(n.style.strokeDashoffset=100-(a.gu||0)*100),a.e==="bitti"&&e!=="bitti"){let o=document.createElement("div");o.id="dr",o.innerHTML=Zt("sonuc",`<h1>${((r=a.s)==null?void 0:r.sira)||""}. oldun</h1><div class="iki">${xt("",et("araba")+"Harita seç","Harita seç",'data-k="garaj"')}${xt("ana",et("oyna")+(((s=a.s)==null?void 0:s.dv)||"Yeniden yarış"),"Devam",'data-k="basla"')}</div>`),gt.append(o)}else if(a.e!=="bitti"){let o=rt("#dr");o&&!a.dur&&o.remove()}},gizle(a){a?(hr(),Jo(0),ke==="oyun"&&!zt&&va(),pt==null||pt.a.suspend(),this.uyku=1):(this.uyku=0,(ke!=="oyun"||!zt)&&(pt==null||pt.a.resume()))},geri(){return ke==="oyun"?(zt?fi():va(),!0):ke==="kumanda"?(Fe==null||Fe.arac("garaj",""),fi(),!0):rt("#dr")?(rt("#dr").remove(),!0):ke==="sec"||ke==="gorev"||ke==="bitti"?(zt=!1,fi(),!0):!1}};function va(){if(ke!=="oyun")return;zt=!zt;let a=rt("#dr");if(!zt){a==null||a.remove();return}a=document.createElement("div"),a.id="dr",a.innerHTML=Zt("sonuc",`<h1>Durdu</h1><div class="uc"><button data-t="gaz" class="${pe.gaz?"on":""}">Otomatik gaz</button>${wn==="arac"?"":`<button data-t="egim" class="${pe.egim?"on":""}">Çevirerek sür</button>`}<button data-t="ses" class="${pe.ses?"on":""}">Ses</button></div><div class="iki">${xt("",et("araba")+"Garaj","Garaj",'data-a="garaj"')}${xt("",et("yine")+"Baştan","Baştan",'data-a="basla"')}${xt("ana",et("oyna")+"Devam","Devam",'data-a="dur"')}</div>`),gt.append(a)}var Xg=()=>gt.classList.toggle("ici",H.ic);function qh(){let a=["ic","arka","alcak","kus"];pe.cam=a[(a.indexOf(pe.cam)+1)%4],H.o&&H.cars&&(H.kamera(pe.cam),Xg()),Vn()}gt.addEventListener("click",a=>{var i,n,r;let e=a.target.closest("button");if(!e)return;ke!=="kumanda"&&el();let t=e.dataset;if(t.p){dr=t.p==="<"?dr.slice(0,-1):dp(dr+t.p),bp();return}if(t.k){Fe==null||Fe.arac(t.k,""),t.k==="garaj"&&fi();return}if(t.renk)pe.renk=+t.renk,Vn(),fi();else if(t.mod)pe.mod=t.mod,Vn(),fi();else if(t.s){let[s,o]=t.s.split(":");if(pe[s]=o,s==="harita"&&(jh()&&(pe.tur="5"),pe.hava=ai[o].hava,pe.saat=ai[o].saat),Vn(),s==="yer"){mr("yerSec",1),fi();return}let l=(i=rt(".har"))==null?void 0:i.scrollLeft;Hh(),rt(".har").scrollLeft=l,s==="tur"&&(rt(".har").scrollLeft=0)}else if(t.t&&t.t.includes(":")){let[s,o]=t.t.split(":");s==="gid"?mr("gid",+o):(pe[s]=+o,Vn(),s==="ses"&&!pe.ses&&(pt==null||pt.a.close(),pt=ma=null)),cp()}else if(t.t)if(pe[t.t]=pe[t.t]?0:1,Vn(),e.classList.toggle("on"),t.t==="egim")H.in.steer=0;else if(t.t==="ses")pe.ses?el():(pt==null||pt.a.close(),pt=null);else{let s=zt;Xh(),zt=!1,s&&va()}else t.a==="cam"?qh():t.a==="kapat"?(ke==="kumanda"&&(Fe==null||Fe.arac("kapat","")),Fe==null||Fe.kapat()):(r=(n={sec:Hh,garaj:fi,gorev:Vg,ayar:cp,plaka:Hg,plkal:()=>{pe.plaka=dp(dr).trim()||"34 YLD 210",Vn(),fi()},kapa:()=>{var s;return(s=rt("#dr"))==null?void 0:s.remove()},basla:()=>{ri&&zt&&(ri=null),ga()},dur:va})[t.a])==null||r.call(n)});var dp=a=>a.toLocaleUpperCase("tr").replace(/[^0-9A-ZÇĞİÖŞÜ ]/g,"").replace(/ +/g," ").slice(0,11),Hn=(a,e)=>{let t={ArrowLeft:"l",a:"l",ArrowRight:"r",d:"r",ArrowUp:"g",w:"g",ArrowDown:"f",s:"f"," ":"b",Shift:"b"}[a.key];!t||ke!=="oyun"||(a.preventDefault(),Hn[t]=e,H.in.steer=(Hn.r?1:0)-(Hn.l?1:0),H.in.fren=Hn.f?1:0,H.in.guc=Hn.b?1:0,H.in.gas=pe.gaz||Hn.g?1:0)};addEventListener("keydown",a=>{a.key==="Escape"?va():Hn(a,1)});addEventListener("keyup",a=>Hn(a,0));document.addEventListener("visibilitychange",()=>{document.hidden&&ke==="oyun"&&!zt&&va()});var pp=innerWidth;addEventListener("resize",()=>{ke==="garaj"&&innerWidth!==pp&&!rt("#dr")&&fi(),pp=innerWidth});var pr=0,Oh=-1;function Yh(a){a.forEach(([e,t],i)=>setTimeout(()=>{on(`${e} · ${t} yıldız`,"yildiz"),tl(880,.3)},400+i*1900))}var Sn=null;function Yg(){let a=performance.now();if(!Sn){Sn={t:a,y:H.yolu,g:H.gecti||0};return}if(a-Sn.t<500)return;let e=H.yolu-Sn.y,t=(H.gecti||0)-Sn.g;if(Sn={t:a,y:H.yolu,g:Math.max(Sn.g,H.gecti||0)},H.gecti===0&&(Sn.g=0),ke==="canli"){Pi("canli",e);return}let i=H.o;Yh([...Pi("yol",e,i),...Pi("gecis",t),...pe.mod==="surus"?[...Pi("temiz",H.temiz),...Pi("puan",Math.floor(H.puan))]:[]])}function Wh(){zt||Yg();let a=H.cars[0],e=(n,r)=>{let s=rt(n);s&&s.textContent!==r&&(s.textContent=r)};(ke!=="canli"||Nt.hiz<0)&&e("#hz",String(Math.round(a.v*3.6)));let t=rt("#nok");if(t&&(t.innerHTML=H.cars.filter(n=>!n.ters).map(n=>{let r=H.kx(n.c.position);return`<circle cx="${r[0].toFixed(1)}" cy="${r[1].toFixed(1)}" r="${n.me?5.4:3.4}" class="${n.me?"me":""}"/>`}).reverse().join("")),Bt&&!Bt.gec){if(H.yolu>Gh-900&&!Bt.on){Bt.on=1;let n=_p(Bt);H.yukle({harita:n[0],hava:n[1],saat:n[2]}).catch(()=>0)}H.yolu>Gh&&Wg()}if(ke==="canli"){Nt.hiz>=0&&e("#hz",String(Nt.hiz));return}if(pe.mod==="yaris")e("#yr",String(H.sira())),e("#tr",`${Math.max(1,Math.min(H.turSay,a.lap+1))}/${H.turSay}`),e("#sr",gr(H.sure)),rt("#gh").style.strokeDashoffset=100-H.guc*100,rt("#gc").classList.toggle("var",H.guc>.25);else{e("#kt","×"+H.kat);let n=(((Bt==null?void 0:Bt.km)||0)+H.yolu)/1e3;e("#km",n.toLocaleString("tr",{minimumFractionDigits:1,maximumFractionDigits:1})+" km"),e("#pn",Math.round(H.puan).toLocaleString("tr")),rt("#tz").style.width=(H.kat>=5?100:H.temiz%500/5)+"%",rt("#lm").classList.toggle("asti",a.v*3.6>H.limit*1.1)}let i=rt("#orta");if(H.hal==="geri"){let n=Math.ceil(H.geri-.6);n!==Oh&&(Oh=n,i.innerHTML=n>0?`<b>${n}</b>`:"",n>0&&tl(520))}else i.innerHTML&&(i.innerHTML="",Oh=-1)}function Kg(a){if(!H.derleniyor){if(H.mod==="garaj"){H.me&&(lp+=a*.22,H.me.rotation.y=-.62+Math.sin(lp)*.5,H.ref&&(H.ref.rotation.y=H.me.rotation.y)),H.ciz();return}if(!(!H.cars||ke==="yukle")){if(!zt){for(pr=Math.min(.1,pr+a);pr>=1/120;)H.step(1/120),pr-=1/120;H.yerlestir(a)}if(H.ciz(),ke==="oyun"||ke==="canli"){Wh();let e=H.cars[0];Bg(e.v,H.in.gas&&H.hal==="sur"?1:0,Math.abs(e.kay||0),e.dis)}}}}var vs=[[1,1,1],[.86,1,1],[.72,1,1],[.72,0,1],[.6,0,1],[.6,0,0],[.48,0,0]],Xi=Math.min(vs.length-1,Math.max(0,+(ct.kd??ln("kademe",0))||0)),fp=0,Jg=vs.map(()=>0),fs=0,sn=-2,Ko=0,mp=0,wp=null,$g=0;function Bh(){if(wp=H.comp,H.sade)return;let[a,e,t]=vs[Xi],i=+(Math.min(2,devicePixelRatio||1)*(H.mod==="garaj"?Math.max(.8,a):a)).toFixed(2);H.comp.guc=e?H.parlama[0]:0,H.ren.shadowMap.enabled!==!!t&&(H.ren.shadowMap.enabled=!!t,H.sc.traverse(n=>{n.material&&[].concat(n.material).forEach(r=>r.needsUpdate=!0)})),Math.abs(i-H.ren.getPixelRatio())>.02&&(H.ren.setPixelRatio(i),H.boy())}function Zg(a){var i;if(!H.comp)return;if(wp!==H.comp){Bh(),fs=0,sn=-2;return}if(ct.kd||H.mod==="garaj"||zt||H.sade||ke==="yukle"){fs=0,sn=Math.min(0,sn);return}if(a>.25&&++mp<4||(a<=.25&&(mp=0),sn+=a,sn<0)||(fs++,sn<1.5))return;let e=fs/sn,t=ke==="canli"?24:42;fs=sn=0,window.FPS=e,++$g===12&&((i=Fe==null?void 0:Fe.hata)==null||i.call(Fe,`${Math.round(e)} kare/sn, görüntü kademesi ${Xi} · ${H.kart.slice(0,60)}`)),e<t&&Xi<vs.length-1?(++Jg[Xi]>1&&(fp=Xi+1),Xi=Math.min(vs.length-1,Xi+(e<t*.6?2:1)),Ko=0,mr("kademe",Xi),Bh(),sn=-.7):e>(ke==="canli"?28.5:56)&&Xi>fp?++Ko>=6&&(Xi--,Ko=0,mr("kademe",Xi),Bh(),sn=-.7):Ko=0}function Ep(a){if(requestAnimationFrame(Ep),window.yolda.uyku){Tn=a;return}if(ke==="kumanda"){Tn=a,Tp(a);return}if(a-Tn<(ke==="canli"||ke==="garaj"?30:13))return;if(ke==="sec"||ke==="gorev"||ke==="bitti"){Tn=a;return}window.yolda.son&&ke==="oyun"&&performance.now()-window.yolda.son>700&&(window.yolda.son=0,H.in={steer:0,fren:0,gas:pe.gaz?1:0,guc:0});let e=(a-Tn)/1e3,t=Math.min(.05,e);Tn=a,!ct.elle&&(Kg(t),Zg(e))}H.boy();ct.kd&&(window.G=H,H.gor=zh);ct.dene?(pe.yol="uzun",pe.mod="surus",ct.elle=1,ga({auto:1,v:24,vt:25}).then(async()=>{for(let a=0;a<400&&((Bt==null?void 0:Bt.km)||0)<Gh*13;a++){if(!Bt.gec){for(let e=0;e<240;e++)H.step(1/60);H.yerlestir(1/60),H.ciz(),Wh()}await new Promise(e=>setTimeout(e,40))}console.log("bitti",Bt.km|0),document.title="ok"})):ct.ekran==="kumanda"?(Sp(),ct.hiz&&(dt.s=-.2,Tp(0),window.yolda.durumYaz({e:"oyun",a:"3",b:"/6 · Tur 2/5",gu:.65})),setTimeout(()=>document.title="ok",900)):ct.ekran==="sec"?(Hh(),setTimeout(()=>document.title="ok",900)):ct.ekran==="bitti"?ga({auto:1,v:20}).then(()=>{for(let a=0;a<200;a++)H.step(1/60),H.yerlestir(1/60);H.ciz(),ke="oyun",Mp({sira:1,dizi:[0,3,1,5,2,4],sure:168.4,tur:81.7}),setTimeout(()=>document.title="ok",400)}):ct.ekran==="oyun"||ct.ekran==="canli"?ga({auto:+(ct.auto??1),v:+(ct.v||30),vt:+(ct.vt||38),canli:ct.ekran==="canli"}).then(()=>{ct.ekran==="canli"&&(Nt.hiz=+(ct.v||20)*3.6|0);let a=+(ct.t||4)*60;ct.guc&&(H.guc=+ct.guc);for(let e=0;e<a;e++)H.step(1/60),H.yerlestir(1/60);ct.lap&&H.cars.forEach(e=>e.lap=+ct.lap-1),ct.sure&&(H.sure=+ct.sure),ct.puan&&(H.puan=+ct.puan,H.temiz=1360,H.kat=3),H.yerlestir(1/60),H.ciz(),Wh(),ct.bil&&on(...ct.bil.split("|")),setTimeout(()=>{H.ciz(),document.title="ok"},500)}):(gt.className="yukle",H.arabaYukle().then(()=>{ke||fi(),setTimeout(()=>document.title="ok",700)}).catch(a=>{var e;console.log(a.stack),gt.innerHTML='<div class="cam yk"><b>Oyun açılamadı</b></div>',(e=Fe==null?void 0:Fe.hata)==null||e.call(Fe,a.message)}));requestAnimationFrame(a=>{Tn=a,Ep(a)});export{Kg as kare};
