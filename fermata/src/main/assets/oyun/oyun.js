var Eu=2;var Td=0,ka=1,zt=2;var Au=2;var Ru=5,an=100,Ed=101,Ad=102;var Rd=200,to=201,Cd=202,Pd=203,sl=204,ol=205,Ld=206,Id=207,kd=208,Dd=209,Ud=210,Nd=211,zd=212,Od=213,Fd=214,Bd=0,Gd=1,Vd=2,Hd=3,qd=4,Wd=5,jd=6,Xd=7;var Cu=4;var Pu=300,xa=301,ya=302,ll=303,cl=304,io=306,sn=1e3,lr=1001,hl=1002,Ci=1003,Kd=1004;var Vr=1005;var Ri=1006,wo=1007;var fa=1008;var yn=1009,Lu=1010,Iu=1011,cr=1012,kc=1013,Gn=1014,Fi=1015,Yn=1016,Dc=1017,Uc=1018,_a=1020,ku=35902,Du=1021,no=1022,Bi=1023,Uu=1024,Nu=1025,hr=1026,Ma=1027,Nc=1028,zc=1029,zu=1030,Oc=1031;var Fc=1033,_s=33776,Ms=33777,Ss=33778,ws=33779,ul=35840,dl=35841,pl=35842,fl=35843,ml=36196,gl=37492,vl=37496,bl=37808,xl=37809,yl=37810,_l=37811,Ml=37812,Sl=37813,wl=37814,Tl=37815,El=37816,Al=37817,Rl=37818,Cl=37819,Pl=37820,Ll=37821,Ts=36492,Il=36494,kl=36495,Ou=36283,Dl=36284,Ul=36285,Nl=36286;var Es=2300,zl=2301,To=2302,ph=2400,fh=2401,mh=2402;var Fu=3201;var pa="",At="srgb",Da="srgb-linear",ao="linear",ft="srgb";var Qn=7680;var Yd=512,Jd=513,Zd=514,$d=515,Qd=516,ep=517,tp=518,ip=519,Ol=35044;var gh="300 es",Sa=2e3,As=2001,_n=class{addEventListener(e,t){this._listeners===void 0&&(this._listeners={});let i=this._listeners;i[e]===void 0&&(i[e]=[]),i[e].indexOf(t)===-1&&i[e].push(t)}hasEventListener(e,t){if(this._listeners===void 0)return!1;let i=this._listeners;return i[e]!==void 0&&i[e].indexOf(t)!==-1}removeEventListener(e,t){if(this._listeners===void 0)return;let i=this._listeners[e];if(i!==void 0){let n=i.indexOf(t);n!==-1&&i.splice(n,1)}}dispatchEvent(e){if(this._listeners===void 0)return;let t=this._listeners[e.type];if(t!==void 0){e.target=this;let i=t.slice(0);for(let n=0,r=i.length;n<r;n++)i[n].call(this,e);e.target=null}}},Qt=["00","01","02","03","04","05","06","07","08","09","0a","0b","0c","0d","0e","0f","10","11","12","13","14","15","16","17","18","19","1a","1b","1c","1d","1e","1f","20","21","22","23","24","25","26","27","28","29","2a","2b","2c","2d","2e","2f","30","31","32","33","34","35","36","37","38","39","3a","3b","3c","3d","3e","3f","40","41","42","43","44","45","46","47","48","49","4a","4b","4c","4d","4e","4f","50","51","52","53","54","55","56","57","58","59","5a","5b","5c","5d","5e","5f","60","61","62","63","64","65","66","67","68","69","6a","6b","6c","6d","6e","6f","70","71","72","73","74","75","76","77","78","79","7a","7b","7c","7d","7e","7f","80","81","82","83","84","85","86","87","88","89","8a","8b","8c","8d","8e","8f","90","91","92","93","94","95","96","97","98","99","9a","9b","9c","9d","9e","9f","a0","a1","a2","a3","a4","a5","a6","a7","a8","a9","aa","ab","ac","ad","ae","af","b0","b1","b2","b3","b4","b5","b6","b7","b8","b9","ba","bb","bc","bd","be","bf","c0","c1","c2","c3","c4","c5","c6","c7","c8","c9","ca","cb","cc","cd","ce","cf","d0","d1","d2","d3","d4","d5","d6","d7","d8","d9","da","db","dc","dd","de","df","e0","e1","e2","e3","e4","e5","e6","e7","e8","e9","ea","eb","ec","ed","ee","ef","f0","f1","f2","f3","f4","f5","f6","f7","f8","f9","fa","fb","fc","fd","fe","ff"],vh=1234567,ga=Math.PI/180,wa=180/Math.PI;function Gi(){let a=4294967295*Math.random()|0,e=4294967295*Math.random()|0,t=4294967295*Math.random()|0,i=4294967295*Math.random()|0;return(Qt[255&a]+Qt[a>>8&255]+Qt[a>>16&255]+Qt[a>>24&255]+"-"+Qt[255&e]+Qt[e>>8&255]+"-"+Qt[e>>16&15|64]+Qt[e>>24&255]+"-"+Qt[63&t|128]+Qt[t>>8&255]+"-"+Qt[t>>16&255]+Qt[t>>24&255]+Qt[255&i]+Qt[i>>8&255]+Qt[i>>16&255]+Qt[i>>24&255]).toLowerCase()}function Bt(a,e,t){return Math.max(e,Math.min(t,a))}function Fl(a,e){return(a%e+e)%e}function ar(a,e,t){return(1-t)*a+t*e}function Ai(a,e){switch(e.constructor){case Float32Array:return a;case Uint32Array:return a/4294967295;case Uint16Array:return a/65535;case Uint8Array:return a/255;case Int32Array:return Math.max(a/2147483647,-1);case Int16Array:return Math.max(a/32767,-1);case Int8Array:return Math.max(a/127,-1);default:throw new Error("Invalid component type.")}}function ut(a,e){switch(e.constructor){case Float32Array:return a;case Uint32Array:return Math.round(4294967295*a);case Uint16Array:return Math.round(65535*a);case Uint8Array:return Math.round(255*a);case Int32Array:return Math.round(2147483647*a);case Int16Array:return Math.round(32767*a);case Int8Array:return Math.round(127*a);default:throw new Error("Invalid component type.")}}var si={DEG2RAD:ga,RAD2DEG:wa,generateUUID:Gi,clamp:Bt,euclideanModulo:Fl,mapLinear:function(a,e,t,i,n){return i+(a-e)*(n-i)/(t-e)},inverseLerp:function(a,e,t){return a!==e?(t-a)/(e-a):0},lerp:ar,damp:function(a,e,t,i){return ar(a,e,1-Math.exp(-t*i))},pingpong:function(a,e=1){return e-Math.abs(Fl(a,2*e)-e)},smoothstep:function(a,e,t){return a<=e?0:a>=t?1:(a=(a-e)/(t-e))*a*(3-2*a)},smootherstep:function(a,e,t){return a<=e?0:a>=t?1:(a=(a-e)/(t-e))*a*a*(a*(6*a-15)+10)},randInt:function(a,e){return a+Math.floor(Math.random()*(e-a+1))},randFloat:function(a,e){return a+Math.random()*(e-a)},randFloatSpread:function(a){return a*(.5-Math.random())},seededRandom:function(a){a!==void 0&&(vh=a);let e=vh+=1831565813;return e=Math.imul(e^e>>>15,1|e),e^=e+Math.imul(e^e>>>7,61|e),((e^e>>>14)>>>0)/4294967296},degToRad:function(a){return a*ga},radToDeg:function(a){return a*wa},isPowerOfTwo:function(a){return!(a&a-1)&&a!==0},ceilPowerOfTwo:function(a){return Math.pow(2,Math.ceil(Math.log(a)/Math.LN2))},floorPowerOfTwo:function(a){return Math.pow(2,Math.floor(Math.log(a)/Math.LN2))},setQuaternionFromProperEuler:function(a,e,t,i,n){let r=Math.cos,s=Math.sin,o=r(t/2),l=s(t/2),c=r((e+i)/2),h=s((e+i)/2),u=r((e-i)/2),d=s((e-i)/2),p=r((i-e)/2),f=s((i-e)/2);switch(n){case"XYX":a.set(o*h,l*u,l*d,o*c);break;case"YZY":a.set(l*d,o*h,l*u,o*c);break;case"ZXZ":a.set(l*u,l*d,o*h,o*c);break;case"XZX":a.set(o*h,l*f,l*p,o*c);break;case"YXY":a.set(l*p,o*h,l*f,o*c);break;case"ZYZ":a.set(l*f,l*p,o*h,o*c);break;default:console.warn("THREE.MathUtils: .setQuaternionFromProperEuler() encountered an unknown order: "+n)}},normalize:ut,denormalize:Ai},de=class a{constructor(e=0,t=0){a.prototype.isVector2=!0,this.x=e,this.y=t}get width(){return this.x}set width(e){this.x=e}get height(){return this.y}set height(e){this.y=e}set(e,t){return this.x=e,this.y=t,this}setScalar(e){return this.x=e,this.y=e,this}setX(e){return this.x=e,this}setY(e){return this.y=e,this}setComponent(e,t){switch(e){case 0:this.x=t;break;case 1:this.y=t;break;default:throw new Error("index is out of range: "+e)}return this}getComponent(e){switch(e){case 0:return this.x;case 1:return this.y;default:throw new Error("index is out of range: "+e)}}clone(){return new this.constructor(this.x,this.y)}copy(e){return this.x=e.x,this.y=e.y,this}add(e){return this.x+=e.x,this.y+=e.y,this}addScalar(e){return this.x+=e,this.y+=e,this}addVectors(e,t){return this.x=e.x+t.x,this.y=e.y+t.y,this}addScaledVector(e,t){return this.x+=e.x*t,this.y+=e.y*t,this}sub(e){return this.x-=e.x,this.y-=e.y,this}subScalar(e){return this.x-=e,this.y-=e,this}subVectors(e,t){return this.x=e.x-t.x,this.y=e.y-t.y,this}multiply(e){return this.x*=e.x,this.y*=e.y,this}multiplyScalar(e){return this.x*=e,this.y*=e,this}divide(e){return this.x/=e.x,this.y/=e.y,this}divideScalar(e){return this.multiplyScalar(1/e)}applyMatrix3(e){let t=this.x,i=this.y,n=e.elements;return this.x=n[0]*t+n[3]*i+n[6],this.y=n[1]*t+n[4]*i+n[7],this}min(e){return this.x=Math.min(this.x,e.x),this.y=Math.min(this.y,e.y),this}max(e){return this.x=Math.max(this.x,e.x),this.y=Math.max(this.y,e.y),this}clamp(e,t){return this.x=Math.max(e.x,Math.min(t.x,this.x)),this.y=Math.max(e.y,Math.min(t.y,this.y)),this}clampScalar(e,t){return this.x=Math.max(e,Math.min(t,this.x)),this.y=Math.max(e,Math.min(t,this.y)),this}clampLength(e,t){let i=this.length();return this.divideScalar(i||1).multiplyScalar(Math.max(e,Math.min(t,i)))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this}negate(){return this.x=-this.x,this.y=-this.y,this}dot(e){return this.x*e.x+this.y*e.y}cross(e){return this.x*e.y-this.y*e.x}lengthSq(){return this.x*this.x+this.y*this.y}length(){return Math.sqrt(this.x*this.x+this.y*this.y)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)}normalize(){return this.divideScalar(this.length()||1)}angle(){return Math.atan2(-this.y,-this.x)+Math.PI}angleTo(e){let t=Math.sqrt(this.lengthSq()*e.lengthSq());if(t===0)return Math.PI/2;let i=this.dot(e)/t;return Math.acos(Bt(i,-1,1))}distanceTo(e){return Math.sqrt(this.distanceToSquared(e))}distanceToSquared(e){let t=this.x-e.x,i=this.y-e.y;return t*t+i*i}manhattanDistanceTo(e){return Math.abs(this.x-e.x)+Math.abs(this.y-e.y)}setLength(e){return this.normalize().multiplyScalar(e)}lerp(e,t){return this.x+=(e.x-this.x)*t,this.y+=(e.y-this.y)*t,this}lerpVectors(e,t,i){return this.x=e.x+(t.x-e.x)*i,this.y=e.y+(t.y-e.y)*i,this}equals(e){return e.x===this.x&&e.y===this.y}fromArray(e,t=0){return this.x=e[t],this.y=e[t+1],this}toArray(e=[],t=0){return e[t]=this.x,e[t+1]=this.y,e}fromBufferAttribute(e,t){return this.x=e.getX(t),this.y=e.getY(t),this}rotateAround(e,t){let i=Math.cos(t),n=Math.sin(t),r=this.x-e.x,s=this.y-e.y;return this.x=r*i-s*n+e.x,this.y=r*n+s*i+e.y,this}random(){return this.x=Math.random(),this.y=Math.random(),this}*[Symbol.iterator](){yield this.x,yield this.y}},Ke=class a{constructor(e,t,i,n,r,s,o,l,c){a.prototype.isMatrix3=!0,this.elements=[1,0,0,0,1,0,0,0,1],e!==void 0&&this.set(e,t,i,n,r,s,o,l,c)}set(e,t,i,n,r,s,o,l,c){let h=this.elements;return h[0]=e,h[1]=n,h[2]=o,h[3]=t,h[4]=r,h[5]=l,h[6]=i,h[7]=s,h[8]=c,this}identity(){return this.set(1,0,0,0,1,0,0,0,1),this}copy(e){let t=this.elements,i=e.elements;return t[0]=i[0],t[1]=i[1],t[2]=i[2],t[3]=i[3],t[4]=i[4],t[5]=i[5],t[6]=i[6],t[7]=i[7],t[8]=i[8],this}extractBasis(e,t,i){return e.setFromMatrix3Column(this,0),t.setFromMatrix3Column(this,1),i.setFromMatrix3Column(this,2),this}setFromMatrix4(e){let t=e.elements;return this.set(t[0],t[4],t[8],t[1],t[5],t[9],t[2],t[6],t[10]),this}multiply(e){return this.multiplyMatrices(this,e)}premultiply(e){return this.multiplyMatrices(e,this)}multiplyMatrices(e,t){let i=e.elements,n=t.elements,r=this.elements,s=i[0],o=i[3],l=i[6],c=i[1],h=i[4],u=i[7],d=i[2],p=i[5],f=i[8],x=n[0],m=n[3],v=n[6],g=n[1],b=n[4],y=n[7],w=n[2],T=n[5],I=n[8];return r[0]=s*x+o*g+l*w,r[3]=s*m+o*b+l*T,r[6]=s*v+o*y+l*I,r[1]=c*x+h*g+u*w,r[4]=c*m+h*b+u*T,r[7]=c*v+h*y+u*I,r[2]=d*x+p*g+f*w,r[5]=d*m+p*b+f*T,r[8]=d*v+p*y+f*I,this}multiplyScalar(e){let t=this.elements;return t[0]*=e,t[3]*=e,t[6]*=e,t[1]*=e,t[4]*=e,t[7]*=e,t[2]*=e,t[5]*=e,t[8]*=e,this}determinant(){let e=this.elements,t=e[0],i=e[1],n=e[2],r=e[3],s=e[4],o=e[5],l=e[6],c=e[7],h=e[8];return t*s*h-t*o*c-i*r*h+i*o*l+n*r*c-n*s*l}invert(){let e=this.elements,t=e[0],i=e[1],n=e[2],r=e[3],s=e[4],o=e[5],l=e[6],c=e[7],h=e[8],u=h*s-o*c,d=o*l-h*r,p=c*r-s*l,f=t*u+i*d+n*p;if(f===0)return this.set(0,0,0,0,0,0,0,0,0);let x=1/f;return e[0]=u*x,e[1]=(n*c-h*i)*x,e[2]=(o*i-n*s)*x,e[3]=d*x,e[4]=(h*t-n*l)*x,e[5]=(n*r-o*t)*x,e[6]=p*x,e[7]=(i*l-c*t)*x,e[8]=(s*t-i*r)*x,this}transpose(){let e,t=this.elements;return e=t[1],t[1]=t[3],t[3]=e,e=t[2],t[2]=t[6],t[6]=e,e=t[5],t[5]=t[7],t[7]=e,this}getNormalMatrix(e){return this.setFromMatrix4(e).invert().transpose()}transposeIntoArray(e){let t=this.elements;return e[0]=t[0],e[1]=t[3],e[2]=t[6],e[3]=t[1],e[4]=t[4],e[5]=t[7],e[6]=t[2],e[7]=t[5],e[8]=t[8],this}setUvTransform(e,t,i,n,r,s,o){let l=Math.cos(r),c=Math.sin(r);return this.set(i*l,i*c,-i*(l*s+c*o)+s+e,-n*c,n*l,-n*(-c*s+l*o)+o+t,0,0,1),this}scale(e,t){return this.premultiply(Eo.makeScale(e,t)),this}rotate(e){return this.premultiply(Eo.makeRotation(-e)),this}translate(e,t){return this.premultiply(Eo.makeTranslation(e,t)),this}makeTranslation(e,t){return e.isVector2?this.set(1,0,e.x,0,1,e.y,0,0,1):this.set(1,0,e,0,1,t,0,0,1),this}makeRotation(e){let t=Math.cos(e),i=Math.sin(e);return this.set(t,-i,0,i,t,0,0,0,1),this}makeScale(e,t){return this.set(e,0,0,0,t,0,0,0,1),this}equals(e){let t=this.elements,i=e.elements;for(let n=0;n<9;n++)if(t[n]!==i[n])return!1;return!0}fromArray(e,t=0){for(let i=0;i<9;i++)this.elements[i]=e[i+t];return this}toArray(e=[],t=0){let i=this.elements;return e[t]=i[0],e[t+1]=i[1],e[t+2]=i[2],e[t+3]=i[3],e[t+4]=i[4],e[t+5]=i[5],e[t+6]=i[6],e[t+7]=i[7],e[t+8]=i[8],e}clone(){return new this.constructor().fromArray(this.elements)}},Eo=new Ke;function Bu(a){for(let e=a.length-1;e>=0;--e)if(a[e]>=65535)return!0;return!1}function ur(a){return document.createElementNS("http://www.w3.org/1999/xhtml",a)}function np(){let a=ur("canvas");return a.style.display="block",a}var bh={};function nr(a){a in bh||(bh[a]=!0,console.warn(a))}var rt={enabled:!0,workingColorSpace:Da,spaces:{},convert:function(a,e,t){return this.enabled!==!1&&e!==t&&e&&t&&(this.spaces[e].transfer===ft&&(a.r=rn(a.r),a.g=rn(a.g),a.b=rn(a.b)),this.spaces[e].primaries!==this.spaces[t].primaries&&(a.applyMatrix3(this.spaces[e].toXYZ),a.applyMatrix3(this.spaces[t].fromXYZ)),this.spaces[t].transfer===ft&&(a.r=va(a.r),a.g=va(a.g),a.b=va(a.b))),a},fromWorkingColorSpace:function(a,e){return this.convert(a,this.workingColorSpace,e)},toWorkingColorSpace:function(a,e){return this.convert(a,e,this.workingColorSpace)},getPrimaries:function(a){return this.spaces[a].primaries},getTransfer:function(a){return a===pa?ao:this.spaces[a].transfer},getLuminanceCoefficients:function(a,e=this.workingColorSpace){return a.fromArray(this.spaces[e].luminanceCoefficients)},define:function(a){Object.assign(this.spaces,a)},_getMatrix:function(a,e,t){return a.copy(this.spaces[e].toXYZ).multiply(this.spaces[t].fromXYZ)},_getDrawingBufferColorSpace:function(a){return this.spaces[a].outputColorSpaceConfig.drawingBufferColorSpace},_getUnpackColorSpace:function(a=this.workingColorSpace){return this.spaces[a].workingColorSpaceConfig.unpackColorSpace}};function rn(a){return a<.04045?.0773993808*a:Math.pow(.9478672986*a+.0521327014,2.4)}function va(a){return a<.0031308?12.92*a:1.055*Math.pow(a,.41666)-.055}var xh=[.64,.33,.3,.6,.15,.06],yh=[.2126,.7152,.0722],_h=[.3127,.329],Mh=new Ke().set(.4123908,.3575843,.1804808,.212639,.7151687,.0721923,.0193308,.1191948,.9505322),Sh=new Ke().set(3.2409699,-1.5373832,-.4986108,-.9692436,1.8759675,.0415551,.0556301,-.203977,1.0569715),ea;rt.define({[Da]:{primaries:xh,whitePoint:_h,transfer:ao,toXYZ:Mh,fromXYZ:Sh,luminanceCoefficients:yh,workingColorSpaceConfig:{unpackColorSpace:At},outputColorSpaceConfig:{drawingBufferColorSpace:At}},[At]:{primaries:xh,whitePoint:_h,transfer:ft,toXYZ:Mh,fromXYZ:Sh,luminanceCoefficients:yh,outputColorSpaceConfig:{drawingBufferColorSpace:At}}});var Bl=class{static getDataURL(e){if(/^data:/i.test(e.src)||typeof HTMLCanvasElement>"u")return e.src;let t;if(e instanceof HTMLCanvasElement)t=e;else{ea===void 0&&(ea=ur("canvas")),ea.width=e.width,ea.height=e.height;let i=ea.getContext("2d");e instanceof ImageData?i.putImageData(e,0,0):i.drawImage(e,0,0,e.width,e.height),t=ea}return t.width>2048||t.height>2048?(console.warn("THREE.ImageUtils.getDataURL: Image converted to jpg for performance reasons",e),t.toDataURL("image/jpeg",.6)):t.toDataURL("image/png")}static sRGBToLinear(e){if(typeof HTMLImageElement<"u"&&e instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&e instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&e instanceof ImageBitmap){let t=ur("canvas");t.width=e.width,t.height=e.height;let i=t.getContext("2d");i.drawImage(e,0,0,e.width,e.height);let n=i.getImageData(0,0,e.width,e.height),r=n.data;for(let s=0;s<r.length;s++)r[s]=255*rn(r[s]/255);return i.putImageData(n,0,0),t}if(e.data){let t=e.data.slice(0);for(let i=0;i<t.length;i++)t instanceof Uint8Array||t instanceof Uint8ClampedArray?t[i]=Math.floor(255*rn(t[i]/255)):t[i]=rn(t[i]);return{data:t,width:e.width,height:e.height}}return console.warn("THREE.ImageUtils.sRGBToLinear(): Unsupported image type. No color space conversion applied."),e}},ap=0,Rs=class{constructor(e=null){this.isSource=!0,Object.defineProperty(this,"id",{value:ap++}),this.uuid=Gi(),this.data=e,this.dataReady=!0,this.version=0}set needsUpdate(e){e===!0&&this.version++}toJSON(e){let t=e===void 0||typeof e=="string";if(!t&&e.images[this.uuid]!==void 0)return e.images[this.uuid];let i={uuid:this.uuid,url:""},n=this.data;if(n!==null){let r;if(Array.isArray(n)){r=[];for(let s=0,o=n.length;s<o;s++)n[s].isDataTexture?r.push(Ao(n[s].image)):r.push(Ao(n[s]))}else r=Ao(n);i.url=r}return t||(e.images[this.uuid]=i),i}};function Ao(a){return typeof HTMLImageElement<"u"&&a instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&a instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&a instanceof ImageBitmap?Bl.getDataURL(a):a.data?{data:Array.from(a.data),width:a.width,height:a.height,type:a.data.constructor.name}:(console.warn("THREE.Texture: Unable to serialize Texture."),{})}var rp=0,ri=class a extends _n{constructor(e=a.DEFAULT_IMAGE,t=a.DEFAULT_MAPPING,i=1001,n=1001,r=1006,s=1008,o=1023,l=1009,c=a.DEFAULT_ANISOTROPY,h=""){super(),this.isTexture=!0,Object.defineProperty(this,"id",{value:rp++}),this.uuid=Gi(),this.name="",this.source=new Rs(e),this.mipmaps=[],this.mapping=t,this.channel=0,this.wrapS=i,this.wrapT=n,this.magFilter=r,this.minFilter=s,this.anisotropy=c,this.format=o,this.internalFormat=null,this.type=l,this.offset=new de(0,0),this.repeat=new de(1,1),this.center=new de(0,0),this.rotation=0,this.matrixAutoUpdate=!0,this.matrix=new Ke,this.generateMipmaps=!0,this.premultiplyAlpha=!1,this.flipY=!0,this.unpackAlignment=4,this.colorSpace=h,this.userData={},this.version=0,this.onUpdate=null,this.isRenderTargetTexture=!1,this.pmremVersion=0}get image(){return this.source.data}set image(e=null){this.source.data=e}updateMatrix(){this.matrix.setUvTransform(this.offset.x,this.offset.y,this.repeat.x,this.repeat.y,this.rotation,this.center.x,this.center.y)}clone(){return new this.constructor().copy(this)}copy(e){return this.name=e.name,this.source=e.source,this.mipmaps=e.mipmaps.slice(0),this.mapping=e.mapping,this.channel=e.channel,this.wrapS=e.wrapS,this.wrapT=e.wrapT,this.magFilter=e.magFilter,this.minFilter=e.minFilter,this.anisotropy=e.anisotropy,this.format=e.format,this.internalFormat=e.internalFormat,this.type=e.type,this.offset.copy(e.offset),this.repeat.copy(e.repeat),this.center.copy(e.center),this.rotation=e.rotation,this.matrixAutoUpdate=e.matrixAutoUpdate,this.matrix.copy(e.matrix),this.generateMipmaps=e.generateMipmaps,this.premultiplyAlpha=e.premultiplyAlpha,this.flipY=e.flipY,this.unpackAlignment=e.unpackAlignment,this.colorSpace=e.colorSpace,this.userData=JSON.parse(JSON.stringify(e.userData)),this.needsUpdate=!0,this}toJSON(e){let t=e===void 0||typeof e=="string";if(!t&&e.textures[this.uuid]!==void 0)return e.textures[this.uuid];let i={metadata:{version:4.6,type:"Texture",generator:"Texture.toJSON"},uuid:this.uuid,name:this.name,image:this.source.toJSON(e).uuid,mapping:this.mapping,channel:this.channel,repeat:[this.repeat.x,this.repeat.y],offset:[this.offset.x,this.offset.y],center:[this.center.x,this.center.y],rotation:this.rotation,wrap:[this.wrapS,this.wrapT],format:this.format,internalFormat:this.internalFormat,type:this.type,colorSpace:this.colorSpace,minFilter:this.minFilter,magFilter:this.magFilter,anisotropy:this.anisotropy,flipY:this.flipY,generateMipmaps:this.generateMipmaps,premultiplyAlpha:this.premultiplyAlpha,unpackAlignment:this.unpackAlignment};return Object.keys(this.userData).length>0&&(i.userData=this.userData),t||(e.textures[this.uuid]=i),i}dispose(){this.dispatchEvent({type:"dispose"})}transformUv(e){if(this.mapping!==Pu)return e;if(e.applyMatrix3(this.matrix),e.x<0||e.x>1)switch(this.wrapS){case sn:e.x=e.x-Math.floor(e.x);break;case lr:e.x=e.x<0?0:1;break;case hl:Math.abs(Math.floor(e.x)%2)===1?e.x=Math.ceil(e.x)-e.x:e.x=e.x-Math.floor(e.x)}if(e.y<0||e.y>1)switch(this.wrapT){case sn:e.y=e.y-Math.floor(e.y);break;case lr:e.y=e.y<0?0:1;break;case hl:Math.abs(Math.floor(e.y)%2)===1?e.y=Math.ceil(e.y)-e.y:e.y=e.y-Math.floor(e.y)}return this.flipY&&(e.y=1-e.y),e}set needsUpdate(e){e===!0&&(this.version++,this.source.needsUpdate=!0)}set needsPMREMUpdate(e){e===!0&&this.pmremVersion++}};ri.DEFAULT_IMAGE=null,ri.DEFAULT_MAPPING=Pu,ri.DEFAULT_ANISOTROPY=1;var lt=class a{constructor(e=0,t=0,i=0,n=1){a.prototype.isVector4=!0,this.x=e,this.y=t,this.z=i,this.w=n}get width(){return this.z}set width(e){this.z=e}get height(){return this.w}set height(e){this.w=e}set(e,t,i,n){return this.x=e,this.y=t,this.z=i,this.w=n,this}setScalar(e){return this.x=e,this.y=e,this.z=e,this.w=e,this}setX(e){return this.x=e,this}setY(e){return this.y=e,this}setZ(e){return this.z=e,this}setW(e){return this.w=e,this}setComponent(e,t){switch(e){case 0:this.x=t;break;case 1:this.y=t;break;case 2:this.z=t;break;case 3:this.w=t;break;default:throw new Error("index is out of range: "+e)}return this}getComponent(e){switch(e){case 0:return this.x;case 1:return this.y;case 2:return this.z;case 3:return this.w;default:throw new Error("index is out of range: "+e)}}clone(){return new this.constructor(this.x,this.y,this.z,this.w)}copy(e){return this.x=e.x,this.y=e.y,this.z=e.z,this.w=e.w!==void 0?e.w:1,this}add(e){return this.x+=e.x,this.y+=e.y,this.z+=e.z,this.w+=e.w,this}addScalar(e){return this.x+=e,this.y+=e,this.z+=e,this.w+=e,this}addVectors(e,t){return this.x=e.x+t.x,this.y=e.y+t.y,this.z=e.z+t.z,this.w=e.w+t.w,this}addScaledVector(e,t){return this.x+=e.x*t,this.y+=e.y*t,this.z+=e.z*t,this.w+=e.w*t,this}sub(e){return this.x-=e.x,this.y-=e.y,this.z-=e.z,this.w-=e.w,this}subScalar(e){return this.x-=e,this.y-=e,this.z-=e,this.w-=e,this}subVectors(e,t){return this.x=e.x-t.x,this.y=e.y-t.y,this.z=e.z-t.z,this.w=e.w-t.w,this}multiply(e){return this.x*=e.x,this.y*=e.y,this.z*=e.z,this.w*=e.w,this}multiplyScalar(e){return this.x*=e,this.y*=e,this.z*=e,this.w*=e,this}applyMatrix4(e){let t=this.x,i=this.y,n=this.z,r=this.w,s=e.elements;return this.x=s[0]*t+s[4]*i+s[8]*n+s[12]*r,this.y=s[1]*t+s[5]*i+s[9]*n+s[13]*r,this.z=s[2]*t+s[6]*i+s[10]*n+s[14]*r,this.w=s[3]*t+s[7]*i+s[11]*n+s[15]*r,this}divide(e){return this.x/=e.x,this.y/=e.y,this.z/=e.z,this.w/=e.w,this}divideScalar(e){return this.multiplyScalar(1/e)}setAxisAngleFromQuaternion(e){this.w=2*Math.acos(e.w);let t=Math.sqrt(1-e.w*e.w);return t<1e-4?(this.x=1,this.y=0,this.z=0):(this.x=e.x/t,this.y=e.y/t,this.z=e.z/t),this}setAxisAngleFromRotationMatrix(e){let t,i,n,r,l=e.elements,c=l[0],h=l[4],u=l[8],d=l[1],p=l[5],f=l[9],x=l[2],m=l[6],v=l[10];if(Math.abs(h-d)<.01&&Math.abs(u-x)<.01&&Math.abs(f-m)<.01){if(Math.abs(h+d)<.1&&Math.abs(u+x)<.1&&Math.abs(f+m)<.1&&Math.abs(c+p+v-3)<.1)return this.set(1,0,0,0),this;t=Math.PI;let b=(c+1)/2,y=(p+1)/2,w=(v+1)/2,T=(h+d)/4,I=(u+x)/4,D=(f+m)/4;return b>y&&b>w?b<.01?(i=0,n=.707106781,r=.707106781):(i=Math.sqrt(b),n=T/i,r=I/i):y>w?y<.01?(i=.707106781,n=0,r=.707106781):(n=Math.sqrt(y),i=T/n,r=D/n):w<.01?(i=.707106781,n=.707106781,r=0):(r=Math.sqrt(w),i=I/r,n=D/r),this.set(i,n,r,t),this}let g=Math.sqrt((m-f)*(m-f)+(u-x)*(u-x)+(d-h)*(d-h));return Math.abs(g)<.001&&(g=1),this.x=(m-f)/g,this.y=(u-x)/g,this.z=(d-h)/g,this.w=Math.acos((c+p+v-1)/2),this}setFromMatrixPosition(e){let t=e.elements;return this.x=t[12],this.y=t[13],this.z=t[14],this.w=t[15],this}min(e){return this.x=Math.min(this.x,e.x),this.y=Math.min(this.y,e.y),this.z=Math.min(this.z,e.z),this.w=Math.min(this.w,e.w),this}max(e){return this.x=Math.max(this.x,e.x),this.y=Math.max(this.y,e.y),this.z=Math.max(this.z,e.z),this.w=Math.max(this.w,e.w),this}clamp(e,t){return this.x=Math.max(e.x,Math.min(t.x,this.x)),this.y=Math.max(e.y,Math.min(t.y,this.y)),this.z=Math.max(e.z,Math.min(t.z,this.z)),this.w=Math.max(e.w,Math.min(t.w,this.w)),this}clampScalar(e,t){return this.x=Math.max(e,Math.min(t,this.x)),this.y=Math.max(e,Math.min(t,this.y)),this.z=Math.max(e,Math.min(t,this.z)),this.w=Math.max(e,Math.min(t,this.w)),this}clampLength(e,t){let i=this.length();return this.divideScalar(i||1).multiplyScalar(Math.max(e,Math.min(t,i)))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this.z=Math.floor(this.z),this.w=Math.floor(this.w),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this.z=Math.ceil(this.z),this.w=Math.ceil(this.w),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this.z=Math.round(this.z),this.w=Math.round(this.w),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this.z=Math.trunc(this.z),this.w=Math.trunc(this.w),this}negate(){return this.x=-this.x,this.y=-this.y,this.z=-this.z,this.w=-this.w,this}dot(e){return this.x*e.x+this.y*e.y+this.z*e.z+this.w*e.w}lengthSq(){return this.x*this.x+this.y*this.y+this.z*this.z+this.w*this.w}length(){return Math.sqrt(this.x*this.x+this.y*this.y+this.z*this.z+this.w*this.w)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)+Math.abs(this.z)+Math.abs(this.w)}normalize(){return this.divideScalar(this.length()||1)}setLength(e){return this.normalize().multiplyScalar(e)}lerp(e,t){return this.x+=(e.x-this.x)*t,this.y+=(e.y-this.y)*t,this.z+=(e.z-this.z)*t,this.w+=(e.w-this.w)*t,this}lerpVectors(e,t,i){return this.x=e.x+(t.x-e.x)*i,this.y=e.y+(t.y-e.y)*i,this.z=e.z+(t.z-e.z)*i,this.w=e.w+(t.w-e.w)*i,this}equals(e){return e.x===this.x&&e.y===this.y&&e.z===this.z&&e.w===this.w}fromArray(e,t=0){return this.x=e[t],this.y=e[t+1],this.z=e[t+2],this.w=e[t+3],this}toArray(e=[],t=0){return e[t]=this.x,e[t+1]=this.y,e[t+2]=this.z,e[t+3]=this.w,e}fromBufferAttribute(e,t){return this.x=e.getX(t),this.y=e.getY(t),this.z=e.getZ(t),this.w=e.getW(t),this}random(){return this.x=Math.random(),this.y=Math.random(),this.z=Math.random(),this.w=Math.random(),this}*[Symbol.iterator](){yield this.x,yield this.y,yield this.z,yield this.w}},Gl=class extends _n{constructor(e=1,t=1,i={}){super(),this.isRenderTarget=!0,this.width=e,this.height=t,this.depth=1,this.scissor=new lt(0,0,e,t),this.scissorTest=!1,this.viewport=new lt(0,0,e,t);let n={width:e,height:t,depth:1};i=Object.assign({generateMipmaps:!1,internalFormat:null,minFilter:Ri,depthBuffer:!0,stencilBuffer:!1,resolveDepthBuffer:!0,resolveStencilBuffer:!0,depthTexture:null,samples:0,count:1},i);let r=new ri(n,i.mapping,i.wrapS,i.wrapT,i.magFilter,i.minFilter,i.format,i.type,i.anisotropy,i.colorSpace);r.flipY=!1,r.generateMipmaps=i.generateMipmaps,r.internalFormat=i.internalFormat,this.textures=[];let s=i.count;for(let o=0;o<s;o++)this.textures[o]=r.clone(),this.textures[o].isRenderTargetTexture=!0;this.depthBuffer=i.depthBuffer,this.stencilBuffer=i.stencilBuffer,this.resolveDepthBuffer=i.resolveDepthBuffer,this.resolveStencilBuffer=i.resolveStencilBuffer,this.depthTexture=i.depthTexture,this.samples=i.samples}get texture(){return this.textures[0]}set texture(e){this.textures[0]=e}setSize(e,t,i=1){if(this.width!==e||this.height!==t||this.depth!==i){this.width=e,this.height=t,this.depth=i;for(let n=0,r=this.textures.length;n<r;n++)this.textures[n].image.width=e,this.textures[n].image.height=t,this.textures[n].image.depth=i;this.dispose()}this.viewport.set(0,0,e,t),this.scissor.set(0,0,e,t)}clone(){return new this.constructor().copy(this)}copy(e){this.width=e.width,this.height=e.height,this.depth=e.depth,this.scissor.copy(e.scissor),this.scissorTest=e.scissorTest,this.viewport.copy(e.viewport),this.textures.length=0;for(let i=0,n=e.textures.length;i<n;i++)this.textures[i]=e.textures[i].clone(),this.textures[i].isRenderTargetTexture=!0;let t=Object.assign({},e.texture.image);return this.texture.source=new Rs(t),this.depthBuffer=e.depthBuffer,this.stencilBuffer=e.stencilBuffer,this.resolveDepthBuffer=e.resolveDepthBuffer,this.resolveStencilBuffer=e.resolveStencilBuffer,e.depthTexture!==null&&(this.depthTexture=e.depthTexture.clone()),this.samples=e.samples,this}dispose(){this.dispatchEvent({type:"dispose"})}},Li=class extends Gl{constructor(e=1,t=1,i={}){super(e,t,i),this.isWebGLRenderTarget=!0}},Cs=class extends ri{constructor(e=null,t=1,i=1,n=1){super(null),this.isDataArrayTexture=!0,this.image={data:e,width:t,height:i,depth:n},this.magFilter=Ci,this.minFilter=Ci,this.wrapR=lr,this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1,this.layerUpdates=new Set}addLayerUpdate(e){this.layerUpdates.add(e)}clearLayerUpdates(){this.layerUpdates.clear()}};var Vl=class extends ri{constructor(e=null,t=1,i=1,n=1){super(null),this.isData3DTexture=!0,this.image={data:e,width:t,height:i,depth:n},this.magFilter=Ci,this.minFilter=Ci,this.wrapR=lr,this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1}};var ci=class{constructor(e=0,t=0,i=0,n=1){this.isQuaternion=!0,this._x=e,this._y=t,this._z=i,this._w=n}static slerpFlat(e,t,i,n,r,s,o){let l=i[n+0],c=i[n+1],h=i[n+2],u=i[n+3],d=r[s+0],p=r[s+1],f=r[s+2],x=r[s+3];if(o===0)return e[t+0]=l,e[t+1]=c,e[t+2]=h,void(e[t+3]=u);if(o===1)return e[t+0]=d,e[t+1]=p,e[t+2]=f,void(e[t+3]=x);if(u!==x||l!==d||c!==p||h!==f){let m=1-o,v=l*d+c*p+h*f+u*x,g=v>=0?1:-1,b=1-v*v;if(b>Number.EPSILON){let w=Math.sqrt(b),T=Math.atan2(w,v*g);m=Math.sin(m*T)/w,o=Math.sin(o*T)/w}let y=o*g;if(l=l*m+d*y,c=c*m+p*y,h=h*m+f*y,u=u*m+x*y,m===1-o){let w=1/Math.sqrt(l*l+c*c+h*h+u*u);l*=w,c*=w,h*=w,u*=w}}e[t]=l,e[t+1]=c,e[t+2]=h,e[t+3]=u}static multiplyQuaternionsFlat(e,t,i,n,r,s){let o=i[n],l=i[n+1],c=i[n+2],h=i[n+3],u=r[s],d=r[s+1],p=r[s+2],f=r[s+3];return e[t]=o*f+h*u+l*p-c*d,e[t+1]=l*f+h*d+c*u-o*p,e[t+2]=c*f+h*p+o*d-l*u,e[t+3]=h*f-o*u-l*d-c*p,e}get x(){return this._x}set x(e){this._x=e,this._onChangeCallback()}get y(){return this._y}set y(e){this._y=e,this._onChangeCallback()}get z(){return this._z}set z(e){this._z=e,this._onChangeCallback()}get w(){return this._w}set w(e){this._w=e,this._onChangeCallback()}set(e,t,i,n){return this._x=e,this._y=t,this._z=i,this._w=n,this._onChangeCallback(),this}clone(){return new this.constructor(this._x,this._y,this._z,this._w)}copy(e){return this._x=e.x,this._y=e.y,this._z=e.z,this._w=e.w,this._onChangeCallback(),this}setFromEuler(e,t=!0){let i=e._x,n=e._y,r=e._z,s=e._order,o=Math.cos,l=Math.sin,c=o(i/2),h=o(n/2),u=o(r/2),d=l(i/2),p=l(n/2),f=l(r/2);switch(s){case"XYZ":this._x=d*h*u+c*p*f,this._y=c*p*u-d*h*f,this._z=c*h*f+d*p*u,this._w=c*h*u-d*p*f;break;case"YXZ":this._x=d*h*u+c*p*f,this._y=c*p*u-d*h*f,this._z=c*h*f-d*p*u,this._w=c*h*u+d*p*f;break;case"ZXY":this._x=d*h*u-c*p*f,this._y=c*p*u+d*h*f,this._z=c*h*f+d*p*u,this._w=c*h*u-d*p*f;break;case"ZYX":this._x=d*h*u-c*p*f,this._y=c*p*u+d*h*f,this._z=c*h*f-d*p*u,this._w=c*h*u+d*p*f;break;case"YZX":this._x=d*h*u+c*p*f,this._y=c*p*u+d*h*f,this._z=c*h*f-d*p*u,this._w=c*h*u-d*p*f;break;case"XZY":this._x=d*h*u-c*p*f,this._y=c*p*u-d*h*f,this._z=c*h*f+d*p*u,this._w=c*h*u+d*p*f;break;default:console.warn("THREE.Quaternion: .setFromEuler() encountered an unknown order: "+s)}return t===!0&&this._onChangeCallback(),this}setFromAxisAngle(e,t){let i=t/2,n=Math.sin(i);return this._x=e.x*n,this._y=e.y*n,this._z=e.z*n,this._w=Math.cos(i),this._onChangeCallback(),this}setFromRotationMatrix(e){let t=e.elements,i=t[0],n=t[4],r=t[8],s=t[1],o=t[5],l=t[9],c=t[2],h=t[6],u=t[10],d=i+o+u;if(d>0){let p=.5/Math.sqrt(d+1);this._w=.25/p,this._x=(h-l)*p,this._y=(r-c)*p,this._z=(s-n)*p}else if(i>o&&i>u){let p=2*Math.sqrt(1+i-o-u);this._w=(h-l)/p,this._x=.25*p,this._y=(n+s)/p,this._z=(r+c)/p}else if(o>u){let p=2*Math.sqrt(1+o-i-u);this._w=(r-c)/p,this._x=(n+s)/p,this._y=.25*p,this._z=(l+h)/p}else{let p=2*Math.sqrt(1+u-i-o);this._w=(s-n)/p,this._x=(r+c)/p,this._y=(l+h)/p,this._z=.25*p}return this._onChangeCallback(),this}setFromUnitVectors(e,t){let i=e.dot(t)+1;return i<Number.EPSILON?(i=0,Math.abs(e.x)>Math.abs(e.z)?(this._x=-e.y,this._y=e.x,this._z=0,this._w=i):(this._x=0,this._y=-e.z,this._z=e.y,this._w=i)):(this._x=e.y*t.z-e.z*t.y,this._y=e.z*t.x-e.x*t.z,this._z=e.x*t.y-e.y*t.x,this._w=i),this.normalize()}angleTo(e){return 2*Math.acos(Math.abs(Bt(this.dot(e),-1,1)))}rotateTowards(e,t){let i=this.angleTo(e);if(i===0)return this;let n=Math.min(1,t/i);return this.slerp(e,n),this}identity(){return this.set(0,0,0,1)}invert(){return this.conjugate()}conjugate(){return this._x*=-1,this._y*=-1,this._z*=-1,this._onChangeCallback(),this}dot(e){return this._x*e._x+this._y*e._y+this._z*e._z+this._w*e._w}lengthSq(){return this._x*this._x+this._y*this._y+this._z*this._z+this._w*this._w}length(){return Math.sqrt(this._x*this._x+this._y*this._y+this._z*this._z+this._w*this._w)}normalize(){let e=this.length();return e===0?(this._x=0,this._y=0,this._z=0,this._w=1):(e=1/e,this._x=this._x*e,this._y=this._y*e,this._z=this._z*e,this._w=this._w*e),this._onChangeCallback(),this}multiply(e){return this.multiplyQuaternions(this,e)}premultiply(e){return this.multiplyQuaternions(e,this)}multiplyQuaternions(e,t){let i=e._x,n=e._y,r=e._z,s=e._w,o=t._x,l=t._y,c=t._z,h=t._w;return this._x=i*h+s*o+n*c-r*l,this._y=n*h+s*l+r*o-i*c,this._z=r*h+s*c+i*l-n*o,this._w=s*h-i*o-n*l-r*c,this._onChangeCallback(),this}slerp(e,t){if(t===0)return this;if(t===1)return this.copy(e);let i=this._x,n=this._y,r=this._z,s=this._w,o=s*e._w+i*e._x+n*e._y+r*e._z;if(o<0?(this._w=-e._w,this._x=-e._x,this._y=-e._y,this._z=-e._z,o=-o):this.copy(e),o>=1)return this._w=s,this._x=i,this._y=n,this._z=r,this;let l=1-o*o;if(l<=Number.EPSILON){let p=1-t;return this._w=p*s+t*this._w,this._x=p*i+t*this._x,this._y=p*n+t*this._y,this._z=p*r+t*this._z,this.normalize(),this}let c=Math.sqrt(l),h=Math.atan2(c,o),u=Math.sin((1-t)*h)/c,d=Math.sin(t*h)/c;return this._w=s*u+this._w*d,this._x=i*u+this._x*d,this._y=n*u+this._y*d,this._z=r*u+this._z*d,this._onChangeCallback(),this}slerpQuaternions(e,t,i){return this.copy(e).slerp(t,i)}random(){let e=2*Math.PI*Math.random(),t=2*Math.PI*Math.random(),i=Math.random(),n=Math.sqrt(1-i),r=Math.sqrt(i);return this.set(n*Math.sin(e),n*Math.cos(e),r*Math.sin(t),r*Math.cos(t))}equals(e){return e._x===this._x&&e._y===this._y&&e._z===this._z&&e._w===this._w}fromArray(e,t=0){return this._x=e[t],this._y=e[t+1],this._z=e[t+2],this._w=e[t+3],this._onChangeCallback(),this}toArray(e=[],t=0){return e[t]=this._x,e[t+1]=this._y,e[t+2]=this._z,e[t+3]=this._w,e}fromBufferAttribute(e,t){return this._x=e.getX(t),this._y=e.getY(t),this._z=e.getZ(t),this._w=e.getW(t),this._onChangeCallback(),this}toJSON(){return this.toArray()}_onChange(e){return this._onChangeCallback=e,this}_onChangeCallback(){}*[Symbol.iterator](){yield this._x,yield this._y,yield this._z,yield this._w}},E=class a{constructor(e=0,t=0,i=0){a.prototype.isVector3=!0,this.x=e,this.y=t,this.z=i}set(e,t,i){return i===void 0&&(i=this.z),this.x=e,this.y=t,this.z=i,this}setScalar(e){return this.x=e,this.y=e,this.z=e,this}setX(e){return this.x=e,this}setY(e){return this.y=e,this}setZ(e){return this.z=e,this}setComponent(e,t){switch(e){case 0:this.x=t;break;case 1:this.y=t;break;case 2:this.z=t;break;default:throw new Error("index is out of range: "+e)}return this}getComponent(e){switch(e){case 0:return this.x;case 1:return this.y;case 2:return this.z;default:throw new Error("index is out of range: "+e)}}clone(){return new this.constructor(this.x,this.y,this.z)}copy(e){return this.x=e.x,this.y=e.y,this.z=e.z,this}add(e){return this.x+=e.x,this.y+=e.y,this.z+=e.z,this}addScalar(e){return this.x+=e,this.y+=e,this.z+=e,this}addVectors(e,t){return this.x=e.x+t.x,this.y=e.y+t.y,this.z=e.z+t.z,this}addScaledVector(e,t){return this.x+=e.x*t,this.y+=e.y*t,this.z+=e.z*t,this}sub(e){return this.x-=e.x,this.y-=e.y,this.z-=e.z,this}subScalar(e){return this.x-=e,this.y-=e,this.z-=e,this}subVectors(e,t){return this.x=e.x-t.x,this.y=e.y-t.y,this.z=e.z-t.z,this}multiply(e){return this.x*=e.x,this.y*=e.y,this.z*=e.z,this}multiplyScalar(e){return this.x*=e,this.y*=e,this.z*=e,this}multiplyVectors(e,t){return this.x=e.x*t.x,this.y=e.y*t.y,this.z=e.z*t.z,this}applyEuler(e){return this.applyQuaternion(wh.setFromEuler(e))}applyAxisAngle(e,t){return this.applyQuaternion(wh.setFromAxisAngle(e,t))}applyMatrix3(e){let t=this.x,i=this.y,n=this.z,r=e.elements;return this.x=r[0]*t+r[3]*i+r[6]*n,this.y=r[1]*t+r[4]*i+r[7]*n,this.z=r[2]*t+r[5]*i+r[8]*n,this}applyNormalMatrix(e){return this.applyMatrix3(e).normalize()}applyMatrix4(e){let t=this.x,i=this.y,n=this.z,r=e.elements,s=1/(r[3]*t+r[7]*i+r[11]*n+r[15]);return this.x=(r[0]*t+r[4]*i+r[8]*n+r[12])*s,this.y=(r[1]*t+r[5]*i+r[9]*n+r[13])*s,this.z=(r[2]*t+r[6]*i+r[10]*n+r[14])*s,this}applyQuaternion(e){let t=this.x,i=this.y,n=this.z,r=e.x,s=e.y,o=e.z,l=e.w,c=2*(s*n-o*i),h=2*(o*t-r*n),u=2*(r*i-s*t);return this.x=t+l*c+s*u-o*h,this.y=i+l*h+o*c-r*u,this.z=n+l*u+r*h-s*c,this}project(e){return this.applyMatrix4(e.matrixWorldInverse).applyMatrix4(e.projectionMatrix)}unproject(e){return this.applyMatrix4(e.projectionMatrixInverse).applyMatrix4(e.matrixWorld)}transformDirection(e){let t=this.x,i=this.y,n=this.z,r=e.elements;return this.x=r[0]*t+r[4]*i+r[8]*n,this.y=r[1]*t+r[5]*i+r[9]*n,this.z=r[2]*t+r[6]*i+r[10]*n,this.normalize()}divide(e){return this.x/=e.x,this.y/=e.y,this.z/=e.z,this}divideScalar(e){return this.multiplyScalar(1/e)}min(e){return this.x=Math.min(this.x,e.x),this.y=Math.min(this.y,e.y),this.z=Math.min(this.z,e.z),this}max(e){return this.x=Math.max(this.x,e.x),this.y=Math.max(this.y,e.y),this.z=Math.max(this.z,e.z),this}clamp(e,t){return this.x=Math.max(e.x,Math.min(t.x,this.x)),this.y=Math.max(e.y,Math.min(t.y,this.y)),this.z=Math.max(e.z,Math.min(t.z,this.z)),this}clampScalar(e,t){return this.x=Math.max(e,Math.min(t,this.x)),this.y=Math.max(e,Math.min(t,this.y)),this.z=Math.max(e,Math.min(t,this.z)),this}clampLength(e,t){let i=this.length();return this.divideScalar(i||1).multiplyScalar(Math.max(e,Math.min(t,i)))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this.z=Math.floor(this.z),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this.z=Math.ceil(this.z),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this.z=Math.round(this.z),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this.z=Math.trunc(this.z),this}negate(){return this.x=-this.x,this.y=-this.y,this.z=-this.z,this}dot(e){return this.x*e.x+this.y*e.y+this.z*e.z}lengthSq(){return this.x*this.x+this.y*this.y+this.z*this.z}length(){return Math.sqrt(this.x*this.x+this.y*this.y+this.z*this.z)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)+Math.abs(this.z)}normalize(){return this.divideScalar(this.length()||1)}setLength(e){return this.normalize().multiplyScalar(e)}lerp(e,t){return this.x+=(e.x-this.x)*t,this.y+=(e.y-this.y)*t,this.z+=(e.z-this.z)*t,this}lerpVectors(e,t,i){return this.x=e.x+(t.x-e.x)*i,this.y=e.y+(t.y-e.y)*i,this.z=e.z+(t.z-e.z)*i,this}cross(e){return this.crossVectors(this,e)}crossVectors(e,t){let i=e.x,n=e.y,r=e.z,s=t.x,o=t.y,l=t.z;return this.x=n*l-r*o,this.y=r*s-i*l,this.z=i*o-n*s,this}projectOnVector(e){let t=e.lengthSq();if(t===0)return this.set(0,0,0);let i=e.dot(this)/t;return this.copy(e).multiplyScalar(i)}projectOnPlane(e){return Ro.copy(this).projectOnVector(e),this.sub(Ro)}reflect(e){return this.sub(Ro.copy(e).multiplyScalar(2*this.dot(e)))}angleTo(e){let t=Math.sqrt(this.lengthSq()*e.lengthSq());if(t===0)return Math.PI/2;let i=this.dot(e)/t;return Math.acos(Bt(i,-1,1))}distanceTo(e){return Math.sqrt(this.distanceToSquared(e))}distanceToSquared(e){let t=this.x-e.x,i=this.y-e.y,n=this.z-e.z;return t*t+i*i+n*n}manhattanDistanceTo(e){return Math.abs(this.x-e.x)+Math.abs(this.y-e.y)+Math.abs(this.z-e.z)}setFromSpherical(e){return this.setFromSphericalCoords(e.radius,e.phi,e.theta)}setFromSphericalCoords(e,t,i){let n=Math.sin(t)*e;return this.x=n*Math.sin(i),this.y=Math.cos(t)*e,this.z=n*Math.cos(i),this}setFromCylindrical(e){return this.setFromCylindricalCoords(e.radius,e.theta,e.y)}setFromCylindricalCoords(e,t,i){return this.x=e*Math.sin(t),this.y=i,this.z=e*Math.cos(t),this}setFromMatrixPosition(e){let t=e.elements;return this.x=t[12],this.y=t[13],this.z=t[14],this}setFromMatrixScale(e){let t=this.setFromMatrixColumn(e,0).length(),i=this.setFromMatrixColumn(e,1).length(),n=this.setFromMatrixColumn(e,2).length();return this.x=t,this.y=i,this.z=n,this}setFromMatrixColumn(e,t){return this.fromArray(e.elements,4*t)}setFromMatrix3Column(e,t){return this.fromArray(e.elements,3*t)}setFromEuler(e){return this.x=e._x,this.y=e._y,this.z=e._z,this}setFromColor(e){return this.x=e.r,this.y=e.g,this.z=e.b,this}equals(e){return e.x===this.x&&e.y===this.y&&e.z===this.z}fromArray(e,t=0){return this.x=e[t],this.y=e[t+1],this.z=e[t+2],this}toArray(e=[],t=0){return e[t]=this.x,e[t+1]=this.y,e[t+2]=this.z,e}fromBufferAttribute(e,t){return this.x=e.getX(t),this.y=e.getY(t),this.z=e.getZ(t),this}random(){return this.x=Math.random(),this.y=Math.random(),this.z=Math.random(),this}randomDirection(){let e=Math.random()*Math.PI*2,t=2*Math.random()-1,i=Math.sqrt(1-t*t);return this.x=i*Math.cos(e),this.y=t,this.z=i*Math.sin(e),this}*[Symbol.iterator](){yield this.x,yield this.y,yield this.z}},Ro=new E,wh=new ci,Ii=class{constructor(e=new E(1/0,1/0,1/0),t=new E(-1/0,-1/0,-1/0)){this.isBox3=!0,this.min=e,this.max=t}set(e,t){return this.min.copy(e),this.max.copy(t),this}setFromArray(e){this.makeEmpty();for(let t=0,i=e.length;t<i;t+=3)this.expandByPoint(wi.fromArray(e,t));return this}setFromBufferAttribute(e){this.makeEmpty();for(let t=0,i=e.count;t<i;t++)this.expandByPoint(wi.fromBufferAttribute(e,t));return this}setFromPoints(e){this.makeEmpty();for(let t=0,i=e.length;t<i;t++)this.expandByPoint(e[t]);return this}setFromCenterAndSize(e,t){let i=wi.copy(t).multiplyScalar(.5);return this.min.copy(e).sub(i),this.max.copy(e).add(i),this}setFromObject(e,t=!1){return this.makeEmpty(),this.expandByObject(e,t)}clone(){return new this.constructor().copy(this)}copy(e){return this.min.copy(e.min),this.max.copy(e.max),this}makeEmpty(){return this.min.x=this.min.y=this.min.z=1/0,this.max.x=this.max.y=this.max.z=-1/0,this}isEmpty(){return this.max.x<this.min.x||this.max.y<this.min.y||this.max.z<this.min.z}getCenter(e){return this.isEmpty()?e.set(0,0,0):e.addVectors(this.min,this.max).multiplyScalar(.5)}getSize(e){return this.isEmpty()?e.set(0,0,0):e.subVectors(this.max,this.min)}expandByPoint(e){return this.min.min(e),this.max.max(e),this}expandByVector(e){return this.min.sub(e),this.max.add(e),this}expandByScalar(e){return this.min.addScalar(-e),this.max.addScalar(e),this}expandByObject(e,t=!1){e.updateWorldMatrix(!1,!1);let i=e.geometry;if(i!==void 0){let r=i.getAttribute("position");if(t===!0&&r!==void 0&&e.isInstancedMesh!==!0)for(let s=0,o=r.count;s<o;s++)e.isMesh===!0?e.getVertexPosition(s,wi):wi.fromBufferAttribute(r,s),wi.applyMatrix4(e.matrixWorld),this.expandByPoint(wi);else e.boundingBox!==void 0?(e.boundingBox===null&&e.computeBoundingBox(),Hr.copy(e.boundingBox)):(i.boundingBox===null&&i.computeBoundingBox(),Hr.copy(i.boundingBox)),Hr.applyMatrix4(e.matrixWorld),this.union(Hr)}let n=e.children;for(let r=0,s=n.length;r<s;r++)this.expandByObject(n[r],t);return this}containsPoint(e){return e.x>=this.min.x&&e.x<=this.max.x&&e.y>=this.min.y&&e.y<=this.max.y&&e.z>=this.min.z&&e.z<=this.max.z}containsBox(e){return this.min.x<=e.min.x&&e.max.x<=this.max.x&&this.min.y<=e.min.y&&e.max.y<=this.max.y&&this.min.z<=e.min.z&&e.max.z<=this.max.z}getParameter(e,t){return t.set((e.x-this.min.x)/(this.max.x-this.min.x),(e.y-this.min.y)/(this.max.y-this.min.y),(e.z-this.min.z)/(this.max.z-this.min.z))}intersectsBox(e){return e.max.x>=this.min.x&&e.min.x<=this.max.x&&e.max.y>=this.min.y&&e.min.y<=this.max.y&&e.max.z>=this.min.z&&e.min.z<=this.max.z}intersectsSphere(e){return this.clampPoint(e.center,wi),wi.distanceToSquared(e.center)<=e.radius*e.radius}intersectsPlane(e){let t,i;return e.normal.x>0?(t=e.normal.x*this.min.x,i=e.normal.x*this.max.x):(t=e.normal.x*this.max.x,i=e.normal.x*this.min.x),e.normal.y>0?(t+=e.normal.y*this.min.y,i+=e.normal.y*this.max.y):(t+=e.normal.y*this.max.y,i+=e.normal.y*this.min.y),e.normal.z>0?(t+=e.normal.z*this.min.z,i+=e.normal.z*this.max.z):(t+=e.normal.z*this.max.z,i+=e.normal.z*this.min.z),t<=-e.constant&&i>=-e.constant}intersectsTriangle(e){if(this.isEmpty())return!1;this.getCenter(Xa),qr.subVectors(this.max,Xa),ta.subVectors(e.a,Xa),ia.subVectors(e.b,Xa),na.subVectors(e.c,Xa),dn.subVectors(ia,ta),pn.subVectors(na,ia),In.subVectors(ta,na);let t=[0,-dn.z,dn.y,0,-pn.z,pn.y,0,-In.z,In.y,dn.z,0,-dn.x,pn.z,0,-pn.x,In.z,0,-In.x,-dn.y,dn.x,0,-pn.y,pn.x,0,-In.y,In.x,0];return!!Co(t,ta,ia,na,qr)&&(t=[1,0,0,0,1,0,0,0,1],!!Co(t,ta,ia,na,qr)&&(Wr.crossVectors(dn,pn),t=[Wr.x,Wr.y,Wr.z],Co(t,ta,ia,na,qr)))}clampPoint(e,t){return t.copy(e).clamp(this.min,this.max)}distanceToPoint(e){return this.clampPoint(e,wi).distanceTo(e)}getBoundingSphere(e){return this.isEmpty()?e.makeEmpty():(this.getCenter(e.center),e.radius=.5*this.getSize(wi).length()),e}intersect(e){return this.min.max(e.min),this.max.min(e.max),this.isEmpty()&&this.makeEmpty(),this}union(e){return this.min.min(e.min),this.max.max(e.max),this}applyMatrix4(e){return this.isEmpty()||(Zi[0].set(this.min.x,this.min.y,this.min.z).applyMatrix4(e),Zi[1].set(this.min.x,this.min.y,this.max.z).applyMatrix4(e),Zi[2].set(this.min.x,this.max.y,this.min.z).applyMatrix4(e),Zi[3].set(this.min.x,this.max.y,this.max.z).applyMatrix4(e),Zi[4].set(this.max.x,this.min.y,this.min.z).applyMatrix4(e),Zi[5].set(this.max.x,this.min.y,this.max.z).applyMatrix4(e),Zi[6].set(this.max.x,this.max.y,this.min.z).applyMatrix4(e),Zi[7].set(this.max.x,this.max.y,this.max.z).applyMatrix4(e),this.setFromPoints(Zi)),this}translate(e){return this.min.add(e),this.max.add(e),this}equals(e){return e.min.equals(this.min)&&e.max.equals(this.max)}},Zi=[new E,new E,new E,new E,new E,new E,new E,new E],wi=new E,Hr=new Ii,ta=new E,ia=new E,na=new E,dn=new E,pn=new E,In=new E,Xa=new E,qr=new E,Wr=new E,kn=new E;function Co(a,e,t,i,n){for(let r=0,s=a.length-3;r<=s;r+=3){kn.fromArray(a,r);let o=n.x*Math.abs(kn.x)+n.y*Math.abs(kn.y)+n.z*Math.abs(kn.z),l=e.dot(kn),c=t.dot(kn),h=i.dot(kn);if(Math.max(-Math.max(l,c,h),Math.min(l,c,h))>o)return!1}return!0}var sp=new Ii,Ka=new E,Po=new E,hi=class{constructor(e=new E,t=-1){this.isSphere=!0,this.center=e,this.radius=t}set(e,t){return this.center.copy(e),this.radius=t,this}setFromPoints(e,t){let i=this.center;t!==void 0?i.copy(t):sp.setFromPoints(e).getCenter(i);let n=0;for(let r=0,s=e.length;r<s;r++)n=Math.max(n,i.distanceToSquared(e[r]));return this.radius=Math.sqrt(n),this}copy(e){return this.center.copy(e.center),this.radius=e.radius,this}isEmpty(){return this.radius<0}makeEmpty(){return this.center.set(0,0,0),this.radius=-1,this}containsPoint(e){return e.distanceToSquared(this.center)<=this.radius*this.radius}distanceToPoint(e){return e.distanceTo(this.center)-this.radius}intersectsSphere(e){let t=this.radius+e.radius;return e.center.distanceToSquared(this.center)<=t*t}intersectsBox(e){return e.intersectsSphere(this)}intersectsPlane(e){return Math.abs(e.distanceToPoint(this.center))<=this.radius}clampPoint(e,t){let i=this.center.distanceToSquared(e);return t.copy(e),i>this.radius*this.radius&&(t.sub(this.center).normalize(),t.multiplyScalar(this.radius).add(this.center)),t}getBoundingBox(e){return this.isEmpty()?(e.makeEmpty(),e):(e.set(this.center,this.center),e.expandByScalar(this.radius),e)}applyMatrix4(e){return this.center.applyMatrix4(e),this.radius=this.radius*e.getMaxScaleOnAxis(),this}translate(e){return this.center.add(e),this}expandByPoint(e){if(this.isEmpty())return this.center.copy(e),this.radius=0,this;Ka.subVectors(e,this.center);let t=Ka.lengthSq();if(t>this.radius*this.radius){let i=Math.sqrt(t),n=.5*(i-this.radius);this.center.addScaledVector(Ka,n/i),this.radius+=n}return this}union(e){return e.isEmpty()?this:this.isEmpty()?(this.copy(e),this):(this.center.equals(e.center)===!0?this.radius=Math.max(this.radius,e.radius):(Po.subVectors(e.center,this.center).setLength(e.radius),this.expandByPoint(Ka.copy(e.center).add(Po)),this.expandByPoint(Ka.copy(e.center).sub(Po))),this)}equals(e){return e.center.equals(this.center)&&e.radius===this.radius}clone(){return new this.constructor().copy(this)}},$i=new E,Lo=new E,jr=new E,fn=new E,Io=new E,Xr=new E,ko=new E,Ta=class{constructor(e=new E,t=new E(0,0,-1)){this.origin=e,this.direction=t}set(e,t){return this.origin.copy(e),this.direction.copy(t),this}copy(e){return this.origin.copy(e.origin),this.direction.copy(e.direction),this}at(e,t){return t.copy(this.origin).addScaledVector(this.direction,e)}lookAt(e){return this.direction.copy(e).sub(this.origin).normalize(),this}recast(e){return this.origin.copy(this.at(e,$i)),this}closestPointToPoint(e,t){t.subVectors(e,this.origin);let i=t.dot(this.direction);return i<0?t.copy(this.origin):t.copy(this.origin).addScaledVector(this.direction,i)}distanceToPoint(e){return Math.sqrt(this.distanceSqToPoint(e))}distanceSqToPoint(e){let t=$i.subVectors(e,this.origin).dot(this.direction);return t<0?this.origin.distanceToSquared(e):($i.copy(this.origin).addScaledVector(this.direction,t),$i.distanceToSquared(e))}distanceSqToSegment(e,t,i,n){Lo.copy(e).add(t).multiplyScalar(.5),jr.copy(t).sub(e).normalize(),fn.copy(this.origin).sub(Lo);let r=.5*e.distanceTo(t),s=-this.direction.dot(jr),o=fn.dot(this.direction),l=-fn.dot(jr),c=fn.lengthSq(),h=Math.abs(1-s*s),u,d,p,f;if(h>0)if(u=s*l-o,d=s*o-l,f=r*h,u>=0)if(d>=-f)if(d<=f){let x=1/h;u*=x,d*=x,p=u*(u+s*d+2*o)+d*(s*u+d+2*l)+c}else d=r,u=Math.max(0,-(s*d+o)),p=-u*u+d*(d+2*l)+c;else d=-r,u=Math.max(0,-(s*d+o)),p=-u*u+d*(d+2*l)+c;else d<=-f?(u=Math.max(0,-(-s*r+o)),d=u>0?-r:Math.min(Math.max(-r,-l),r),p=-u*u+d*(d+2*l)+c):d<=f?(u=0,d=Math.min(Math.max(-r,-l),r),p=d*(d+2*l)+c):(u=Math.max(0,-(s*r+o)),d=u>0?r:Math.min(Math.max(-r,-l),r),p=-u*u+d*(d+2*l)+c);else d=s>0?-r:r,u=Math.max(0,-(s*d+o)),p=-u*u+d*(d+2*l)+c;return i&&i.copy(this.origin).addScaledVector(this.direction,u),n&&n.copy(Lo).addScaledVector(jr,d),p}intersectSphere(e,t){$i.subVectors(e.center,this.origin);let i=$i.dot(this.direction),n=$i.dot($i)-i*i,r=e.radius*e.radius;if(n>r)return null;let s=Math.sqrt(r-n),o=i-s,l=i+s;return l<0?null:o<0?this.at(l,t):this.at(o,t)}intersectsSphere(e){return this.distanceSqToPoint(e.center)<=e.radius*e.radius}distanceToPlane(e){let t=e.normal.dot(this.direction);if(t===0)return e.distanceToPoint(this.origin)===0?0:null;let i=-(this.origin.dot(e.normal)+e.constant)/t;return i>=0?i:null}intersectPlane(e,t){let i=this.distanceToPlane(e);return i===null?null:this.at(i,t)}intersectsPlane(e){let t=e.distanceToPoint(this.origin);return t===0?!0:e.normal.dot(this.direction)*t<0}intersectBox(e,t){let i,n,r,s,o,l,c=1/this.direction.x,h=1/this.direction.y,u=1/this.direction.z,d=this.origin;return c>=0?(i=(e.min.x-d.x)*c,n=(e.max.x-d.x)*c):(i=(e.max.x-d.x)*c,n=(e.min.x-d.x)*c),h>=0?(r=(e.min.y-d.y)*h,s=(e.max.y-d.y)*h):(r=(e.max.y-d.y)*h,s=(e.min.y-d.y)*h),i>s||r>n?null:((r>i||isNaN(i))&&(i=r),(s<n||isNaN(n))&&(n=s),u>=0?(o=(e.min.z-d.z)*u,l=(e.max.z-d.z)*u):(o=(e.max.z-d.z)*u,l=(e.min.z-d.z)*u),i>l||o>n?null:((o>i||i!=i)&&(i=o),(l<n||n!=n)&&(n=l),n<0?null:this.at(i>=0?i:n,t)))}intersectsBox(e){return this.intersectBox(e,$i)!==null}intersectTriangle(e,t,i,n,r){Io.subVectors(t,e),Xr.subVectors(i,e),ko.crossVectors(Io,Xr);let s,o=this.direction.dot(ko);if(o>0){if(n)return null;s=1}else{if(!(o<0))return null;s=-1,o=-o}fn.subVectors(this.origin,e);let l=s*this.direction.dot(Xr.crossVectors(fn,Xr));if(l<0)return null;let c=s*this.direction.dot(Io.cross(fn));if(c<0||l+c>o)return null;let h=-s*fn.dot(ko);return h<0?null:this.at(h/o,r)}applyMatrix4(e){return this.origin.applyMatrix4(e),this.direction.transformDirection(e),this}equals(e){return e.origin.equals(this.origin)&&e.direction.equals(this.direction)}clone(){return new this.constructor().copy(this)}},je=class a{constructor(e,t,i,n,r,s,o,l,c,h,u,d,p,f,x,m){a.prototype.isMatrix4=!0,this.elements=[1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1],e!==void 0&&this.set(e,t,i,n,r,s,o,l,c,h,u,d,p,f,x,m)}set(e,t,i,n,r,s,o,l,c,h,u,d,p,f,x,m){let v=this.elements;return v[0]=e,v[4]=t,v[8]=i,v[12]=n,v[1]=r,v[5]=s,v[9]=o,v[13]=l,v[2]=c,v[6]=h,v[10]=u,v[14]=d,v[3]=p,v[7]=f,v[11]=x,v[15]=m,this}identity(){return this.set(1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1),this}clone(){return new a().fromArray(this.elements)}copy(e){let t=this.elements,i=e.elements;return t[0]=i[0],t[1]=i[1],t[2]=i[2],t[3]=i[3],t[4]=i[4],t[5]=i[5],t[6]=i[6],t[7]=i[7],t[8]=i[8],t[9]=i[9],t[10]=i[10],t[11]=i[11],t[12]=i[12],t[13]=i[13],t[14]=i[14],t[15]=i[15],this}copyPosition(e){let t=this.elements,i=e.elements;return t[12]=i[12],t[13]=i[13],t[14]=i[14],this}setFromMatrix3(e){let t=e.elements;return this.set(t[0],t[3],t[6],0,t[1],t[4],t[7],0,t[2],t[5],t[8],0,0,0,0,1),this}extractBasis(e,t,i){return e.setFromMatrixColumn(this,0),t.setFromMatrixColumn(this,1),i.setFromMatrixColumn(this,2),this}makeBasis(e,t,i){return this.set(e.x,t.x,i.x,0,e.y,t.y,i.y,0,e.z,t.z,i.z,0,0,0,0,1),this}extractRotation(e){let t=this.elements,i=e.elements,n=1/aa.setFromMatrixColumn(e,0).length(),r=1/aa.setFromMatrixColumn(e,1).length(),s=1/aa.setFromMatrixColumn(e,2).length();return t[0]=i[0]*n,t[1]=i[1]*n,t[2]=i[2]*n,t[3]=0,t[4]=i[4]*r,t[5]=i[5]*r,t[6]=i[6]*r,t[7]=0,t[8]=i[8]*s,t[9]=i[9]*s,t[10]=i[10]*s,t[11]=0,t[12]=0,t[13]=0,t[14]=0,t[15]=1,this}makeRotationFromEuler(e){let t=this.elements,i=e.x,n=e.y,r=e.z,s=Math.cos(i),o=Math.sin(i),l=Math.cos(n),c=Math.sin(n),h=Math.cos(r),u=Math.sin(r);if(e.order==="XYZ"){let d=s*h,p=s*u,f=o*h,x=o*u;t[0]=l*h,t[4]=-l*u,t[8]=c,t[1]=p+f*c,t[5]=d-x*c,t[9]=-o*l,t[2]=x-d*c,t[6]=f+p*c,t[10]=s*l}else if(e.order==="YXZ"){let d=l*h,p=l*u,f=c*h,x=c*u;t[0]=d+x*o,t[4]=f*o-p,t[8]=s*c,t[1]=s*u,t[5]=s*h,t[9]=-o,t[2]=p*o-f,t[6]=x+d*o,t[10]=s*l}else if(e.order==="ZXY"){let d=l*h,p=l*u,f=c*h,x=c*u;t[0]=d-x*o,t[4]=-s*u,t[8]=f+p*o,t[1]=p+f*o,t[5]=s*h,t[9]=x-d*o,t[2]=-s*c,t[6]=o,t[10]=s*l}else if(e.order==="ZYX"){let d=s*h,p=s*u,f=o*h,x=o*u;t[0]=l*h,t[4]=f*c-p,t[8]=d*c+x,t[1]=l*u,t[5]=x*c+d,t[9]=p*c-f,t[2]=-c,t[6]=o*l,t[10]=s*l}else if(e.order==="YZX"){let d=s*l,p=s*c,f=o*l,x=o*c;t[0]=l*h,t[4]=x-d*u,t[8]=f*u+p,t[1]=u,t[5]=s*h,t[9]=-o*h,t[2]=-c*h,t[6]=p*u+f,t[10]=d-x*u}else if(e.order==="XZY"){let d=s*l,p=s*c,f=o*l,x=o*c;t[0]=l*h,t[4]=-u,t[8]=c*h,t[1]=d*u+x,t[5]=s*h,t[9]=p*u-f,t[2]=f*u-p,t[6]=o*h,t[10]=x*u+d}return t[3]=0,t[7]=0,t[11]=0,t[12]=0,t[13]=0,t[14]=0,t[15]=1,this}makeRotationFromQuaternion(e){return this.compose(op,e,lp)}lookAt(e,t,i){let n=this.elements;return oi.subVectors(e,t),oi.lengthSq()===0&&(oi.z=1),oi.normalize(),mn.crossVectors(i,oi),mn.lengthSq()===0&&(Math.abs(i.z)===1?oi.x+=1e-4:oi.z+=1e-4,oi.normalize(),mn.crossVectors(i,oi)),mn.normalize(),Kr.crossVectors(oi,mn),n[0]=mn.x,n[4]=Kr.x,n[8]=oi.x,n[1]=mn.y,n[5]=Kr.y,n[9]=oi.y,n[2]=mn.z,n[6]=Kr.z,n[10]=oi.z,this}multiply(e){return this.multiplyMatrices(this,e)}premultiply(e){return this.multiplyMatrices(e,this)}multiplyMatrices(e,t){let i=e.elements,n=t.elements,r=this.elements,s=i[0],o=i[4],l=i[8],c=i[12],h=i[1],u=i[5],d=i[9],p=i[13],f=i[2],x=i[6],m=i[10],v=i[14],g=i[3],b=i[7],y=i[11],w=i[15],T=n[0],I=n[4],D=n[8],N=n[12],F=n[1],H=n[5],V=n[9],K=n[13],q=n[2],se=n[6],ne=n[10],ue=n[14],pe=n[3],oe=n[7],Pe=n[11],re=n[15];return r[0]=s*T+o*F+l*q+c*pe,r[4]=s*I+o*H+l*se+c*oe,r[8]=s*D+o*V+l*ne+c*Pe,r[12]=s*N+o*K+l*ue+c*re,r[1]=h*T+u*F+d*q+p*pe,r[5]=h*I+u*H+d*se+p*oe,r[9]=h*D+u*V+d*ne+p*Pe,r[13]=h*N+u*K+d*ue+p*re,r[2]=f*T+x*F+m*q+v*pe,r[6]=f*I+x*H+m*se+v*oe,r[10]=f*D+x*V+m*ne+v*Pe,r[14]=f*N+x*K+m*ue+v*re,r[3]=g*T+b*F+y*q+w*pe,r[7]=g*I+b*H+y*se+w*oe,r[11]=g*D+b*V+y*ne+w*Pe,r[15]=g*N+b*K+y*ue+w*re,this}multiplyScalar(e){let t=this.elements;return t[0]*=e,t[4]*=e,t[8]*=e,t[12]*=e,t[1]*=e,t[5]*=e,t[9]*=e,t[13]*=e,t[2]*=e,t[6]*=e,t[10]*=e,t[14]*=e,t[3]*=e,t[7]*=e,t[11]*=e,t[15]*=e,this}determinant(){let e=this.elements,t=e[0],i=e[4],n=e[8],r=e[12],s=e[1],o=e[5],l=e[9],c=e[13],h=e[2],u=e[6],d=e[10],p=e[14];return e[3]*(+r*l*u-n*c*u-r*o*d+i*c*d+n*o*p-i*l*p)+e[7]*(+t*l*p-t*c*d+r*s*d-n*s*p+n*c*h-r*l*h)+e[11]*(+t*c*u-t*o*p-r*s*u+i*s*p+r*o*h-i*c*h)+e[15]*(-n*o*h-t*l*u+t*o*d+n*s*u-i*s*d+i*l*h)}transpose(){let e=this.elements,t;return t=e[1],e[1]=e[4],e[4]=t,t=e[2],e[2]=e[8],e[8]=t,t=e[6],e[6]=e[9],e[9]=t,t=e[3],e[3]=e[12],e[12]=t,t=e[7],e[7]=e[13],e[13]=t,t=e[11],e[11]=e[14],e[14]=t,this}setPosition(e,t,i){let n=this.elements;return e.isVector3?(n[12]=e.x,n[13]=e.y,n[14]=e.z):(n[12]=e,n[13]=t,n[14]=i),this}invert(){let e=this.elements,t=e[0],i=e[1],n=e[2],r=e[3],s=e[4],o=e[5],l=e[6],c=e[7],h=e[8],u=e[9],d=e[10],p=e[11],f=e[12],x=e[13],m=e[14],v=e[15],g=u*m*c-x*d*c+x*l*p-o*m*p-u*l*v+o*d*v,b=f*d*c-h*m*c-f*l*p+s*m*p+h*l*v-s*d*v,y=h*x*c-f*u*c+f*o*p-s*x*p-h*o*v+s*u*v,w=f*u*l-h*x*l-f*o*d+s*x*d+h*o*m-s*u*m,T=t*g+i*b+n*y+r*w;if(T===0)return this.set(0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0);let I=1/T;return e[0]=g*I,e[1]=(x*d*r-u*m*r-x*n*p+i*m*p+u*n*v-i*d*v)*I,e[2]=(o*m*r-x*l*r+x*n*c-i*m*c-o*n*v+i*l*v)*I,e[3]=(u*l*r-o*d*r-u*n*c+i*d*c+o*n*p-i*l*p)*I,e[4]=b*I,e[5]=(h*m*r-f*d*r+f*n*p-t*m*p-h*n*v+t*d*v)*I,e[6]=(f*l*r-s*m*r-f*n*c+t*m*c+s*n*v-t*l*v)*I,e[7]=(s*d*r-h*l*r+h*n*c-t*d*c-s*n*p+t*l*p)*I,e[8]=y*I,e[9]=(f*u*r-h*x*r-f*i*p+t*x*p+h*i*v-t*u*v)*I,e[10]=(s*x*r-f*o*r+f*i*c-t*x*c-s*i*v+t*o*v)*I,e[11]=(h*o*r-s*u*r-h*i*c+t*u*c+s*i*p-t*o*p)*I,e[12]=w*I,e[13]=(h*x*n-f*u*n+f*i*d-t*x*d-h*i*m+t*u*m)*I,e[14]=(f*o*n-s*x*n-f*i*l+t*x*l+s*i*m-t*o*m)*I,e[15]=(s*u*n-h*o*n+h*i*l-t*u*l-s*i*d+t*o*d)*I,this}scale(e){let t=this.elements,i=e.x,n=e.y,r=e.z;return t[0]*=i,t[4]*=n,t[8]*=r,t[1]*=i,t[5]*=n,t[9]*=r,t[2]*=i,t[6]*=n,t[10]*=r,t[3]*=i,t[7]*=n,t[11]*=r,this}getMaxScaleOnAxis(){let e=this.elements,t=e[0]*e[0]+e[1]*e[1]+e[2]*e[2],i=e[4]*e[4]+e[5]*e[5]+e[6]*e[6],n=e[8]*e[8]+e[9]*e[9]+e[10]*e[10];return Math.sqrt(Math.max(t,i,n))}makeTranslation(e,t,i){return e.isVector3?this.set(1,0,0,e.x,0,1,0,e.y,0,0,1,e.z,0,0,0,1):this.set(1,0,0,e,0,1,0,t,0,0,1,i,0,0,0,1),this}makeRotationX(e){let t=Math.cos(e),i=Math.sin(e);return this.set(1,0,0,0,0,t,-i,0,0,i,t,0,0,0,0,1),this}makeRotationY(e){let t=Math.cos(e),i=Math.sin(e);return this.set(t,0,i,0,0,1,0,0,-i,0,t,0,0,0,0,1),this}makeRotationZ(e){let t=Math.cos(e),i=Math.sin(e);return this.set(t,-i,0,0,i,t,0,0,0,0,1,0,0,0,0,1),this}makeRotationAxis(e,t){let i=Math.cos(t),n=Math.sin(t),r=1-i,s=e.x,o=e.y,l=e.z,c=r*s,h=r*o;return this.set(c*s+i,c*o-n*l,c*l+n*o,0,c*o+n*l,h*o+i,h*l-n*s,0,c*l-n*o,h*l+n*s,r*l*l+i,0,0,0,0,1),this}makeScale(e,t,i){return this.set(e,0,0,0,0,t,0,0,0,0,i,0,0,0,0,1),this}makeShear(e,t,i,n,r,s){return this.set(1,i,r,0,e,1,s,0,t,n,1,0,0,0,0,1),this}compose(e,t,i){let n=this.elements,r=t._x,s=t._y,o=t._z,l=t._w,c=r+r,h=s+s,u=o+o,d=r*c,p=r*h,f=r*u,x=s*h,m=s*u,v=o*u,g=l*c,b=l*h,y=l*u,w=i.x,T=i.y,I=i.z;return n[0]=(1-(x+v))*w,n[1]=(p+y)*w,n[2]=(f-b)*w,n[3]=0,n[4]=(p-y)*T,n[5]=(1-(d+v))*T,n[6]=(m+g)*T,n[7]=0,n[8]=(f+b)*I,n[9]=(m-g)*I,n[10]=(1-(d+x))*I,n[11]=0,n[12]=e.x,n[13]=e.y,n[14]=e.z,n[15]=1,this}decompose(e,t,i){let n=this.elements,r=aa.set(n[0],n[1],n[2]).length(),s=aa.set(n[4],n[5],n[6]).length(),o=aa.set(n[8],n[9],n[10]).length();this.determinant()<0&&(r=-r),e.x=n[12],e.y=n[13],e.z=n[14],Ti.copy(this);let l=1/r,c=1/s,h=1/o;return Ti.elements[0]*=l,Ti.elements[1]*=l,Ti.elements[2]*=l,Ti.elements[4]*=c,Ti.elements[5]*=c,Ti.elements[6]*=c,Ti.elements[8]*=h,Ti.elements[9]*=h,Ti.elements[10]*=h,t.setFromRotationMatrix(Ti),i.x=r,i.y=s,i.z=o,this}makePerspective(e,t,i,n,r,s,o=2e3){let l=this.elements,c=2*r/(t-e),h=2*r/(i-n),u=(t+e)/(t-e),d=(i+n)/(i-n),p,f;if(o===Sa)p=-(s+r)/(s-r),f=-2*s*r/(s-r);else{if(o!==As)throw new Error("THREE.Matrix4.makePerspective(): Invalid coordinate system: "+o);p=-s/(s-r),f=-s*r/(s-r)}return l[0]=c,l[4]=0,l[8]=u,l[12]=0,l[1]=0,l[5]=h,l[9]=d,l[13]=0,l[2]=0,l[6]=0,l[10]=p,l[14]=f,l[3]=0,l[7]=0,l[11]=-1,l[15]=0,this}makeOrthographic(e,t,i,n,r,s,o=2e3){let l=this.elements,c=1/(t-e),h=1/(i-n),u=1/(s-r),d=(t+e)*c,p=(i+n)*h,f,x;if(o===Sa)f=(s+r)*u,x=-2*u;else{if(o!==As)throw new Error("THREE.Matrix4.makeOrthographic(): Invalid coordinate system: "+o);f=r*u,x=-1*u}return l[0]=2*c,l[4]=0,l[8]=0,l[12]=-d,l[1]=0,l[5]=2*h,l[9]=0,l[13]=-p,l[2]=0,l[6]=0,l[10]=x,l[14]=-f,l[3]=0,l[7]=0,l[11]=0,l[15]=1,this}equals(e){let t=this.elements,i=e.elements;for(let n=0;n<16;n++)if(t[n]!==i[n])return!1;return!0}fromArray(e,t=0){for(let i=0;i<16;i++)this.elements[i]=e[i+t];return this}toArray(e=[],t=0){let i=this.elements;return e[t]=i[0],e[t+1]=i[1],e[t+2]=i[2],e[t+3]=i[3],e[t+4]=i[4],e[t+5]=i[5],e[t+6]=i[6],e[t+7]=i[7],e[t+8]=i[8],e[t+9]=i[9],e[t+10]=i[10],e[t+11]=i[11],e[t+12]=i[12],e[t+13]=i[13],e[t+14]=i[14],e[t+15]=i[15],e}},aa=new E,Ti=new je,op=new E(0,0,0),lp=new E(1,1,1),mn=new E,Kr=new E,oi=new E,Th=new je,Eh=new ci,ui=class a{constructor(e=0,t=0,i=0,n=a.DEFAULT_ORDER){this.isEuler=!0,this._x=e,this._y=t,this._z=i,this._order=n}get x(){return this._x}set x(e){this._x=e,this._onChangeCallback()}get y(){return this._y}set y(e){this._y=e,this._onChangeCallback()}get z(){return this._z}set z(e){this._z=e,this._onChangeCallback()}get order(){return this._order}set order(e){this._order=e,this._onChangeCallback()}set(e,t,i,n=this._order){return this._x=e,this._y=t,this._z=i,this._order=n,this._onChangeCallback(),this}clone(){return new this.constructor(this._x,this._y,this._z,this._order)}copy(e){return this._x=e._x,this._y=e._y,this._z=e._z,this._order=e._order,this._onChangeCallback(),this}setFromRotationMatrix(e,t=this._order,i=!0){let n=e.elements,r=n[0],s=n[4],o=n[8],l=n[1],c=n[5],h=n[9],u=n[2],d=n[6],p=n[10];switch(t){case"XYZ":this._y=Math.asin(Bt(o,-1,1)),Math.abs(o)<.9999999?(this._x=Math.atan2(-h,p),this._z=Math.atan2(-s,r)):(this._x=Math.atan2(d,c),this._z=0);break;case"YXZ":this._x=Math.asin(-Bt(h,-1,1)),Math.abs(h)<.9999999?(this._y=Math.atan2(o,p),this._z=Math.atan2(l,c)):(this._y=Math.atan2(-u,r),this._z=0);break;case"ZXY":this._x=Math.asin(Bt(d,-1,1)),Math.abs(d)<.9999999?(this._y=Math.atan2(-u,p),this._z=Math.atan2(-s,c)):(this._y=0,this._z=Math.atan2(l,r));break;case"ZYX":this._y=Math.asin(-Bt(u,-1,1)),Math.abs(u)<.9999999?(this._x=Math.atan2(d,p),this._z=Math.atan2(l,r)):(this._x=0,this._z=Math.atan2(-s,c));break;case"YZX":this._z=Math.asin(Bt(l,-1,1)),Math.abs(l)<.9999999?(this._x=Math.atan2(-h,c),this._y=Math.atan2(-u,r)):(this._x=0,this._y=Math.atan2(o,p));break;case"XZY":this._z=Math.asin(-Bt(s,-1,1)),Math.abs(s)<.9999999?(this._x=Math.atan2(d,c),this._y=Math.atan2(o,r)):(this._x=Math.atan2(-h,p),this._y=0);break;default:console.warn("THREE.Euler: .setFromRotationMatrix() encountered an unknown order: "+t)}return this._order=t,i===!0&&this._onChangeCallback(),this}setFromQuaternion(e,t,i){return Th.makeRotationFromQuaternion(e),this.setFromRotationMatrix(Th,t,i)}setFromVector3(e,t=this._order){return this.set(e.x,e.y,e.z,t)}reorder(e){return Eh.setFromEuler(this),this.setFromQuaternion(Eh,e)}equals(e){return e._x===this._x&&e._y===this._y&&e._z===this._z&&e._order===this._order}fromArray(e){return this._x=e[0],this._y=e[1],this._z=e[2],e[3]!==void 0&&(this._order=e[3]),this._onChangeCallback(),this}toArray(e=[],t=0){return e[t]=this._x,e[t+1]=this._y,e[t+2]=this._z,e[t+3]=this._order,e}_onChange(e){return this._onChangeCallback=e,this}_onChangeCallback(){}*[Symbol.iterator](){yield this._x,yield this._y,yield this._z,yield this._order}};ui.DEFAULT_ORDER="XYZ";var Ps=class{constructor(){this.mask=1}set(e){this.mask=1<<e>>>0}enable(e){this.mask|=1<<e}enableAll(){this.mask=-1}toggle(e){this.mask^=1<<e}disable(e){this.mask&=~(1<<e)}disableAll(){this.mask=0}test(e){return!!(this.mask&e.mask)}isEnabled(e){return!!(this.mask&1<<e)}},cp=0,Ah=new E,ra=new ci,Qi=new je,Yr=new E,Ya=new E,hp=new E,up=new ci,Rh=new E(1,0,0),Ch=new E(0,1,0),Ph=new E(0,0,1),Lh={type:"added"},dp={type:"removed"},sa={type:"childadded",child:null},Do={type:"childremoved",child:null},Gt=class a extends _n{constructor(){super(),this.isObject3D=!0,Object.defineProperty(this,"id",{value:cp++}),this.uuid=Gi(),this.name="",this.type="Object3D",this.parent=null,this.children=[],this.up=a.DEFAULT_UP.clone();let e=new E,t=new ui,i=new ci,n=new E(1,1,1);t._onChange((function(){i.setFromEuler(t,!1)})),i._onChange((function(){t.setFromQuaternion(i,void 0,!1)})),Object.defineProperties(this,{position:{configurable:!0,enumerable:!0,value:e},rotation:{configurable:!0,enumerable:!0,value:t},quaternion:{configurable:!0,enumerable:!0,value:i},scale:{configurable:!0,enumerable:!0,value:n},modelViewMatrix:{value:new je},normalMatrix:{value:new Ke}}),this.matrix=new je,this.matrixWorld=new je,this.matrixAutoUpdate=a.DEFAULT_MATRIX_AUTO_UPDATE,this.matrixWorldAutoUpdate=a.DEFAULT_MATRIX_WORLD_AUTO_UPDATE,this.matrixWorldNeedsUpdate=!1,this.layers=new Ps,this.visible=!0,this.castShadow=!1,this.receiveShadow=!1,this.frustumCulled=!0,this.renderOrder=0,this.animations=[],this.userData={}}onBeforeShadow(){}onAfterShadow(){}onBeforeRender(){}onAfterRender(){}applyMatrix4(e){this.matrixAutoUpdate&&this.updateMatrix(),this.matrix.premultiply(e),this.matrix.decompose(this.position,this.quaternion,this.scale)}applyQuaternion(e){return this.quaternion.premultiply(e),this}setRotationFromAxisAngle(e,t){this.quaternion.setFromAxisAngle(e,t)}setRotationFromEuler(e){this.quaternion.setFromEuler(e,!0)}setRotationFromMatrix(e){this.quaternion.setFromRotationMatrix(e)}setRotationFromQuaternion(e){this.quaternion.copy(e)}rotateOnAxis(e,t){return ra.setFromAxisAngle(e,t),this.quaternion.multiply(ra),this}rotateOnWorldAxis(e,t){return ra.setFromAxisAngle(e,t),this.quaternion.premultiply(ra),this}rotateX(e){return this.rotateOnAxis(Rh,e)}rotateY(e){return this.rotateOnAxis(Ch,e)}rotateZ(e){return this.rotateOnAxis(Ph,e)}translateOnAxis(e,t){return Ah.copy(e).applyQuaternion(this.quaternion),this.position.add(Ah.multiplyScalar(t)),this}translateX(e){return this.translateOnAxis(Rh,e)}translateY(e){return this.translateOnAxis(Ch,e)}translateZ(e){return this.translateOnAxis(Ph,e)}localToWorld(e){return this.updateWorldMatrix(!0,!1),e.applyMatrix4(this.matrixWorld)}worldToLocal(e){return this.updateWorldMatrix(!0,!1),e.applyMatrix4(Qi.copy(this.matrixWorld).invert())}lookAt(e,t,i){e.isVector3?Yr.copy(e):Yr.set(e,t,i);let n=this.parent;this.updateWorldMatrix(!0,!1),Ya.setFromMatrixPosition(this.matrixWorld),this.isCamera||this.isLight?Qi.lookAt(Ya,Yr,this.up):Qi.lookAt(Yr,Ya,this.up),this.quaternion.setFromRotationMatrix(Qi),n&&(Qi.extractRotation(n.matrixWorld),ra.setFromRotationMatrix(Qi),this.quaternion.premultiply(ra.invert()))}add(e){if(arguments.length>1){for(let t=0;t<arguments.length;t++)this.add(arguments[t]);return this}return e===this?(console.error("THREE.Object3D.add: object can't be added as a child of itself.",e),this):(e&&e.isObject3D?(e.removeFromParent(),e.parent=this,this.children.push(e),e.dispatchEvent(Lh),sa.child=e,this.dispatchEvent(sa),sa.child=null):console.error("THREE.Object3D.add: object not an instance of THREE.Object3D.",e),this)}remove(e){if(arguments.length>1){for(let i=0;i<arguments.length;i++)this.remove(arguments[i]);return this}let t=this.children.indexOf(e);return t!==-1&&(e.parent=null,this.children.splice(t,1),e.dispatchEvent(dp),Do.child=e,this.dispatchEvent(Do),Do.child=null),this}removeFromParent(){let e=this.parent;return e!==null&&e.remove(this),this}clear(){return this.remove(...this.children)}attach(e){return this.updateWorldMatrix(!0,!1),Qi.copy(this.matrixWorld).invert(),e.parent!==null&&(e.parent.updateWorldMatrix(!0,!1),Qi.multiply(e.parent.matrixWorld)),e.applyMatrix4(Qi),e.removeFromParent(),e.parent=this,this.children.push(e),e.updateWorldMatrix(!1,!0),e.dispatchEvent(Lh),sa.child=e,this.dispatchEvent(sa),sa.child=null,this}getObjectById(e){return this.getObjectByProperty("id",e)}getObjectByName(e){return this.getObjectByProperty("name",e)}getObjectByProperty(e,t){if(this[e]===t)return this;for(let i=0,n=this.children.length;i<n;i++){let r=this.children[i].getObjectByProperty(e,t);if(r!==void 0)return r}}getObjectsByProperty(e,t,i=[]){this[e]===t&&i.push(this);let n=this.children;for(let r=0,s=n.length;r<s;r++)n[r].getObjectsByProperty(e,t,i);return i}getWorldPosition(e){return this.updateWorldMatrix(!0,!1),e.setFromMatrixPosition(this.matrixWorld)}getWorldQuaternion(e){return this.updateWorldMatrix(!0,!1),this.matrixWorld.decompose(Ya,e,hp),e}getWorldScale(e){return this.updateWorldMatrix(!0,!1),this.matrixWorld.decompose(Ya,up,e),e}getWorldDirection(e){this.updateWorldMatrix(!0,!1);let t=this.matrixWorld.elements;return e.set(t[8],t[9],t[10]).normalize()}raycast(){}traverse(e){e(this);let t=this.children;for(let i=0,n=t.length;i<n;i++)t[i].traverse(e)}traverseVisible(e){if(this.visible===!1)return;e(this);let t=this.children;for(let i=0,n=t.length;i<n;i++)t[i].traverseVisible(e)}traverseAncestors(e){let t=this.parent;t!==null&&(e(t),t.traverseAncestors(e))}updateMatrix(){this.matrix.compose(this.position,this.quaternion,this.scale),this.matrixWorldNeedsUpdate=!0}updateMatrixWorld(e){this.matrixAutoUpdate&&this.updateMatrix(),(this.matrixWorldNeedsUpdate||e)&&(this.matrixWorldAutoUpdate===!0&&(this.parent===null?this.matrixWorld.copy(this.matrix):this.matrixWorld.multiplyMatrices(this.parent.matrixWorld,this.matrix)),this.matrixWorldNeedsUpdate=!1,e=!0);let t=this.children;for(let i=0,n=t.length;i<n;i++)t[i].updateMatrixWorld(e)}updateWorldMatrix(e,t){let i=this.parent;if(e===!0&&i!==null&&i.updateWorldMatrix(!0,!1),this.matrixAutoUpdate&&this.updateMatrix(),this.matrixWorldAutoUpdate===!0&&(this.parent===null?this.matrixWorld.copy(this.matrix):this.matrixWorld.multiplyMatrices(this.parent.matrixWorld,this.matrix)),t===!0){let n=this.children;for(let r=0,s=n.length;r<s;r++)n[r].updateWorldMatrix(!1,!0)}}toJSON(e){let t=e===void 0||typeof e=="string",i={};t&&(e={geometries:{},materials:{},textures:{},images:{},shapes:{},skeletons:{},animations:{},nodes:{}},i.metadata={version:4.6,type:"Object",generator:"Object3D.toJSON"});let n={};function r(o,l){return o[l.uuid]===void 0&&(o[l.uuid]=l.toJSON(e)),l.uuid}if(n.uuid=this.uuid,n.type=this.type,this.name!==""&&(n.name=this.name),this.castShadow===!0&&(n.castShadow=!0),this.receiveShadow===!0&&(n.receiveShadow=!0),this.visible===!1&&(n.visible=!1),this.frustumCulled===!1&&(n.frustumCulled=!1),this.renderOrder!==0&&(n.renderOrder=this.renderOrder),Object.keys(this.userData).length>0&&(n.userData=this.userData),n.layers=this.layers.mask,n.matrix=this.matrix.toArray(),n.up=this.up.toArray(),this.matrixAutoUpdate===!1&&(n.matrixAutoUpdate=!1),this.isInstancedMesh&&(n.type="InstancedMesh",n.count=this.count,n.instanceMatrix=this.instanceMatrix.toJSON(),this.instanceColor!==null&&(n.instanceColor=this.instanceColor.toJSON())),this.isBatchedMesh&&(n.type="BatchedMesh",n.perObjectFrustumCulled=this.perObjectFrustumCulled,n.sortObjects=this.sortObjects,n.drawRanges=this._drawRanges,n.reservedRanges=this._reservedRanges,n.visibility=this._visibility,n.active=this._active,n.bounds=this._bounds.map((o=>({boxInitialized:o.boxInitialized,boxMin:o.box.min.toArray(),boxMax:o.box.max.toArray(),sphereInitialized:o.sphereInitialized,sphereRadius:o.sphere.radius,sphereCenter:o.sphere.center.toArray()}))),n.maxInstanceCount=this._maxInstanceCount,n.maxVertexCount=this._maxVertexCount,n.maxIndexCount=this._maxIndexCount,n.geometryInitialized=this._geometryInitialized,n.geometryCount=this._geometryCount,n.matricesTexture=this._matricesTexture.toJSON(e),this._colorsTexture!==null&&(n.colorsTexture=this._colorsTexture.toJSON(e)),this.boundingSphere!==null&&(n.boundingSphere={center:n.boundingSphere.center.toArray(),radius:n.boundingSphere.radius}),this.boundingBox!==null&&(n.boundingBox={min:n.boundingBox.min.toArray(),max:n.boundingBox.max.toArray()})),this.isScene)this.background&&(this.background.isColor?n.background=this.background.toJSON():this.background.isTexture&&(n.background=this.background.toJSON(e).uuid)),this.environment&&this.environment.isTexture&&this.environment.isRenderTargetTexture!==!0&&(n.environment=this.environment.toJSON(e).uuid);else if(this.isMesh||this.isLine||this.isPoints){n.geometry=r(e.geometries,this.geometry);let o=this.geometry.parameters;if(o!==void 0&&o.shapes!==void 0){let l=o.shapes;if(Array.isArray(l))for(let c=0,h=l.length;c<h;c++){let u=l[c];r(e.shapes,u)}else r(e.shapes,l)}}if(this.isSkinnedMesh&&(n.bindMode=this.bindMode,n.bindMatrix=this.bindMatrix.toArray(),this.skeleton!==void 0&&(r(e.skeletons,this.skeleton),n.skeleton=this.skeleton.uuid)),this.material!==void 0)if(Array.isArray(this.material)){let o=[];for(let l=0,c=this.material.length;l<c;l++)o.push(r(e.materials,this.material[l]));n.material=o}else n.material=r(e.materials,this.material);if(this.children.length>0){n.children=[];for(let o=0;o<this.children.length;o++)n.children.push(this.children[o].toJSON(e).object)}if(this.animations.length>0){n.animations=[];for(let o=0;o<this.animations.length;o++){let l=this.animations[o];n.animations.push(r(e.animations,l))}}if(t){let o=s(e.geometries),l=s(e.materials),c=s(e.textures),h=s(e.images),u=s(e.shapes),d=s(e.skeletons),p=s(e.animations),f=s(e.nodes);o.length>0&&(i.geometries=o),l.length>0&&(i.materials=l),c.length>0&&(i.textures=c),h.length>0&&(i.images=h),u.length>0&&(i.shapes=u),d.length>0&&(i.skeletons=d),p.length>0&&(i.animations=p),f.length>0&&(i.nodes=f)}return i.object=n,i;function s(o){let l=[];for(let c in o){let h=o[c];delete h.metadata,l.push(h)}return l}}clone(e){return new this.constructor().copy(this,e)}copy(e,t=!0){if(this.name=e.name,this.up.copy(e.up),this.position.copy(e.position),this.rotation.order=e.rotation.order,this.quaternion.copy(e.quaternion),this.scale.copy(e.scale),this.matrix.copy(e.matrix),this.matrixWorld.copy(e.matrixWorld),this.matrixAutoUpdate=e.matrixAutoUpdate,this.matrixWorldAutoUpdate=e.matrixWorldAutoUpdate,this.matrixWorldNeedsUpdate=e.matrixWorldNeedsUpdate,this.layers.mask=e.layers.mask,this.visible=e.visible,this.castShadow=e.castShadow,this.receiveShadow=e.receiveShadow,this.frustumCulled=e.frustumCulled,this.renderOrder=e.renderOrder,this.animations=e.animations.slice(),this.userData=JSON.parse(JSON.stringify(e.userData)),t===!0)for(let i=0;i<e.children.length;i++){let n=e.children[i];this.add(n.clone())}return this}};Gt.DEFAULT_UP=new E(0,1,0),Gt.DEFAULT_MATRIX_AUTO_UPDATE=!0,Gt.DEFAULT_MATRIX_WORLD_AUTO_UPDATE=!0;var Ei=new E,en=new E,Uo=new E,tn=new E,oa=new E,la=new E,Ih=new E,No=new E,zo=new E,Oo=new E,Fo=new lt,Bo=new lt,Go=new lt,bn=class a{constructor(e=new E,t=new E,i=new E){this.a=e,this.b=t,this.c=i}static getNormal(e,t,i,n){n.subVectors(i,t),Ei.subVectors(e,t),n.cross(Ei);let r=n.lengthSq();return r>0?n.multiplyScalar(1/Math.sqrt(r)):n.set(0,0,0)}static getBarycoord(e,t,i,n,r){Ei.subVectors(n,t),en.subVectors(i,t),Uo.subVectors(e,t);let s=Ei.dot(Ei),o=Ei.dot(en),l=Ei.dot(Uo),c=en.dot(en),h=en.dot(Uo),u=s*c-o*o;if(u===0)return r.set(0,0,0),null;let d=1/u,p=(c*l-o*h)*d,f=(s*h-o*l)*d;return r.set(1-p-f,f,p)}static containsPoint(e,t,i,n){return this.getBarycoord(e,t,i,n,tn)!==null&&tn.x>=0&&tn.y>=0&&tn.x+tn.y<=1}static getInterpolation(e,t,i,n,r,s,o,l){return this.getBarycoord(e,t,i,n,tn)===null?(l.x=0,l.y=0,"z"in l&&(l.z=0),"w"in l&&(l.w=0),null):(l.setScalar(0),l.addScaledVector(r,tn.x),l.addScaledVector(s,tn.y),l.addScaledVector(o,tn.z),l)}static getInterpolatedAttribute(e,t,i,n,r,s){return Fo.setScalar(0),Bo.setScalar(0),Go.setScalar(0),Fo.fromBufferAttribute(e,t),Bo.fromBufferAttribute(e,i),Go.fromBufferAttribute(e,n),s.setScalar(0),s.addScaledVector(Fo,r.x),s.addScaledVector(Bo,r.y),s.addScaledVector(Go,r.z),s}static isFrontFacing(e,t,i,n){return Ei.subVectors(i,t),en.subVectors(e,t),Ei.cross(en).dot(n)<0}set(e,t,i){return this.a.copy(e),this.b.copy(t),this.c.copy(i),this}setFromPointsAndIndices(e,t,i,n){return this.a.copy(e[t]),this.b.copy(e[i]),this.c.copy(e[n]),this}setFromAttributeAndIndices(e,t,i,n){return this.a.fromBufferAttribute(e,t),this.b.fromBufferAttribute(e,i),this.c.fromBufferAttribute(e,n),this}clone(){return new this.constructor().copy(this)}copy(e){return this.a.copy(e.a),this.b.copy(e.b),this.c.copy(e.c),this}getArea(){return Ei.subVectors(this.c,this.b),en.subVectors(this.a,this.b),.5*Ei.cross(en).length()}getMidpoint(e){return e.addVectors(this.a,this.b).add(this.c).multiplyScalar(1/3)}getNormal(e){return a.getNormal(this.a,this.b,this.c,e)}getPlane(e){return e.setFromCoplanarPoints(this.a,this.b,this.c)}getBarycoord(e,t){return a.getBarycoord(e,this.a,this.b,this.c,t)}getInterpolation(e,t,i,n,r){return a.getInterpolation(e,this.a,this.b,this.c,t,i,n,r)}containsPoint(e){return a.containsPoint(e,this.a,this.b,this.c)}isFrontFacing(e){return a.isFrontFacing(this.a,this.b,this.c,e)}intersectsBox(e){return e.intersectsTriangle(this)}closestPointToPoint(e,t){let i=this.a,n=this.b,r=this.c,s,o;oa.subVectors(n,i),la.subVectors(r,i),No.subVectors(e,i);let l=oa.dot(No),c=la.dot(No);if(l<=0&&c<=0)return t.copy(i);zo.subVectors(e,n);let h=oa.dot(zo),u=la.dot(zo);if(h>=0&&u<=h)return t.copy(n);let d=l*u-h*c;if(d<=0&&l>=0&&h<=0)return s=l/(l-h),t.copy(i).addScaledVector(oa,s);Oo.subVectors(e,r);let p=oa.dot(Oo),f=la.dot(Oo);if(f>=0&&p<=f)return t.copy(r);let x=p*c-l*f;if(x<=0&&c>=0&&f<=0)return o=c/(c-f),t.copy(i).addScaledVector(la,o);let m=h*f-p*u;if(m<=0&&u-h>=0&&p-f>=0)return Ih.subVectors(r,n),o=(u-h)/(u-h+(p-f)),t.copy(n).addScaledVector(Ih,o);let v=1/(m+x+d);return s=x*v,o=d*v,t.copy(i).addScaledVector(oa,s).addScaledVector(la,o)}equals(e){return e.a.equals(this.a)&&e.b.equals(this.b)&&e.c.equals(this.c)}},Gu={aliceblue:15792383,antiquewhite:16444375,aqua:65535,aquamarine:8388564,azure:15794175,beige:16119260,bisque:16770244,black:0,blanchedalmond:16772045,blue:255,blueviolet:9055202,brown:10824234,burlywood:14596231,cadetblue:6266528,chartreuse:8388352,chocolate:13789470,coral:16744272,cornflowerblue:6591981,cornsilk:16775388,crimson:14423100,cyan:65535,darkblue:139,darkcyan:35723,darkgoldenrod:12092939,darkgray:11119017,darkgreen:25600,darkgrey:11119017,darkkhaki:12433259,darkmagenta:9109643,darkolivegreen:5597999,darkorange:16747520,darkorchid:10040012,darkred:9109504,darksalmon:15308410,darkseagreen:9419919,darkslateblue:4734347,darkslategray:3100495,darkslategrey:3100495,darkturquoise:52945,darkviolet:9699539,deeppink:16716947,deepskyblue:49151,dimgray:6908265,dimgrey:6908265,dodgerblue:2003199,firebrick:11674146,floralwhite:16775920,forestgreen:2263842,fuchsia:16711935,gainsboro:14474460,ghostwhite:16316671,gold:16766720,goldenrod:14329120,gray:8421504,green:32768,greenyellow:11403055,grey:8421504,honeydew:15794160,hotpink:16738740,indianred:13458524,indigo:4915330,ivory:16777200,khaki:15787660,lavender:15132410,lavenderblush:16773365,lawngreen:8190976,lemonchiffon:16775885,lightblue:11393254,lightcoral:15761536,lightcyan:14745599,lightgoldenrodyellow:16448210,lightgray:13882323,lightgreen:9498256,lightgrey:13882323,lightpink:16758465,lightsalmon:16752762,lightseagreen:2142890,lightskyblue:8900346,lightslategray:7833753,lightslategrey:7833753,lightsteelblue:11584734,lightyellow:16777184,lime:65280,limegreen:3329330,linen:16445670,magenta:16711935,maroon:8388608,mediumaquamarine:6737322,mediumblue:205,mediumorchid:12211667,mediumpurple:9662683,mediumseagreen:3978097,mediumslateblue:8087790,mediumspringgreen:64154,mediumturquoise:4772300,mediumvioletred:13047173,midnightblue:1644912,mintcream:16121850,mistyrose:16770273,moccasin:16770229,navajowhite:16768685,navy:128,oldlace:16643558,olive:8421376,olivedrab:7048739,orange:16753920,orangered:16729344,orchid:14315734,palegoldenrod:15657130,palegreen:10025880,paleturquoise:11529966,palevioletred:14381203,papayawhip:16773077,peachpuff:16767673,peru:13468991,pink:16761035,plum:14524637,powderblue:11591910,purple:8388736,rebeccapurple:6697881,red:16711680,rosybrown:12357519,royalblue:4286945,saddlebrown:9127187,salmon:16416882,sandybrown:16032864,seagreen:3050327,seashell:16774638,sienna:10506797,silver:12632256,skyblue:8900331,slateblue:6970061,slategray:7372944,slategrey:7372944,snow:16775930,springgreen:65407,steelblue:4620980,tan:13808780,teal:32896,thistle:14204888,tomato:16737095,turquoise:4251856,violet:15631086,wheat:16113331,white:16777215,whitesmoke:16119285,yellow:16776960,yellowgreen:10145074},gn={h:0,s:0,l:0},Jr={h:0,s:0,l:0};function Vo(a,e,t){return t<0&&(t+=1),t>1&&(t-=1),t<1/6?a+6*(e-a)*t:t<.5?e:t<2/3?a+6*(e-a)*(2/3-t):a}var me=class{constructor(e,t,i){return this.isColor=!0,this.r=1,this.g=1,this.b=1,this.set(e,t,i)}set(e,t,i){if(t===void 0&&i===void 0){let n=e;n&&n.isColor?this.copy(n):typeof n=="number"?this.setHex(n):typeof n=="string"&&this.setStyle(n)}else this.setRGB(e,t,i);return this}setScalar(e){return this.r=e,this.g=e,this.b=e,this}setHex(e,t=At){return e=Math.floor(e),this.r=(e>>16&255)/255,this.g=(e>>8&255)/255,this.b=(255&e)/255,rt.toWorkingColorSpace(this,t),this}setRGB(e,t,i,n=rt.workingColorSpace){return this.r=e,this.g=t,this.b=i,rt.toWorkingColorSpace(this,n),this}setHSL(e,t,i,n=rt.workingColorSpace){if(e=Fl(e,1),t=Bt(t,0,1),i=Bt(i,0,1),t===0)this.r=this.g=this.b=i;else{let r=i<=.5?i*(1+t):i+t-i*t,s=2*i-r;this.r=Vo(s,r,e+1/3),this.g=Vo(s,r,e),this.b=Vo(s,r,e-1/3)}return rt.toWorkingColorSpace(this,n),this}setStyle(e,t=At){function i(r){r!==void 0&&parseFloat(r)<1&&console.warn("THREE.Color: Alpha component of "+e+" will be ignored.")}let n;if(n=/^(\w+)\(([^\)]*)\)/.exec(e)){let r,s=n[1],o=n[2];switch(s){case"rgb":case"rgba":if(r=/^\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(o))return i(r[4]),this.setRGB(Math.min(255,parseInt(r[1],10))/255,Math.min(255,parseInt(r[2],10))/255,Math.min(255,parseInt(r[3],10))/255,t);if(r=/^\s*(\d+)\%\s*,\s*(\d+)\%\s*,\s*(\d+)\%\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(o))return i(r[4]),this.setRGB(Math.min(100,parseInt(r[1],10))/100,Math.min(100,parseInt(r[2],10))/100,Math.min(100,parseInt(r[3],10))/100,t);break;case"hsl":case"hsla":if(r=/^\s*(\d*\.?\d+)\s*,\s*(\d*\.?\d+)\%\s*,\s*(\d*\.?\d+)\%\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(o))return i(r[4]),this.setHSL(parseFloat(r[1])/360,parseFloat(r[2])/100,parseFloat(r[3])/100,t);break;default:console.warn("THREE.Color: Unknown color model "+e)}}else if(n=/^\#([A-Fa-f\d]+)$/.exec(e)){let r=n[1],s=r.length;if(s===3)return this.setRGB(parseInt(r.charAt(0),16)/15,parseInt(r.charAt(1),16)/15,parseInt(r.charAt(2),16)/15,t);if(s===6)return this.setHex(parseInt(r,16),t);console.warn("THREE.Color: Invalid hex color "+e)}else if(e&&e.length>0)return this.setColorName(e,t);return this}setColorName(e,t=At){let i=Gu[e.toLowerCase()];return i!==void 0?this.setHex(i,t):console.warn("THREE.Color: Unknown color "+e),this}clone(){return new this.constructor(this.r,this.g,this.b)}copy(e){return this.r=e.r,this.g=e.g,this.b=e.b,this}copySRGBToLinear(e){return this.r=rn(e.r),this.g=rn(e.g),this.b=rn(e.b),this}copyLinearToSRGB(e){return this.r=va(e.r),this.g=va(e.g),this.b=va(e.b),this}convertSRGBToLinear(){return this.copySRGBToLinear(this),this}convertLinearToSRGB(){return this.copyLinearToSRGB(this),this}getHex(e=At){return rt.fromWorkingColorSpace(ei.copy(this),e),65536*Math.round(Bt(255*ei.r,0,255))+256*Math.round(Bt(255*ei.g,0,255))+Math.round(Bt(255*ei.b,0,255))}getHexString(e=At){return("000000"+this.getHex(e).toString(16)).slice(-6)}getHSL(e,t=rt.workingColorSpace){rt.fromWorkingColorSpace(ei.copy(this),t);let i=ei.r,n=ei.g,r=ei.b,s=Math.max(i,n,r),o=Math.min(i,n,r),l,c,h=(o+s)/2;if(o===s)l=0,c=0;else{let u=s-o;switch(c=h<=.5?u/(s+o):u/(2-s-o),s){case i:l=(n-r)/u+(n<r?6:0);break;case n:l=(r-i)/u+2;break;case r:l=(i-n)/u+4}l/=6}return e.h=l,e.s=c,e.l=h,e}getRGB(e,t=rt.workingColorSpace){return rt.fromWorkingColorSpace(ei.copy(this),t),e.r=ei.r,e.g=ei.g,e.b=ei.b,e}getStyle(e=At){rt.fromWorkingColorSpace(ei.copy(this),e);let t=ei.r,i=ei.g,n=ei.b;return e!==At?`color(${e} ${t.toFixed(3)} ${i.toFixed(3)} ${n.toFixed(3)})`:`rgb(${Math.round(255*t)},${Math.round(255*i)},${Math.round(255*n)})`}offsetHSL(e,t,i){return this.getHSL(gn),this.setHSL(gn.h+e,gn.s+t,gn.l+i)}add(e){return this.r+=e.r,this.g+=e.g,this.b+=e.b,this}addColors(e,t){return this.r=e.r+t.r,this.g=e.g+t.g,this.b=e.b+t.b,this}addScalar(e){return this.r+=e,this.g+=e,this.b+=e,this}sub(e){return this.r=Math.max(0,this.r-e.r),this.g=Math.max(0,this.g-e.g),this.b=Math.max(0,this.b-e.b),this}multiply(e){return this.r*=e.r,this.g*=e.g,this.b*=e.b,this}multiplyScalar(e){return this.r*=e,this.g*=e,this.b*=e,this}lerp(e,t){return this.r+=(e.r-this.r)*t,this.g+=(e.g-this.g)*t,this.b+=(e.b-this.b)*t,this}lerpColors(e,t,i){return this.r=e.r+(t.r-e.r)*i,this.g=e.g+(t.g-e.g)*i,this.b=e.b+(t.b-e.b)*i,this}lerpHSL(e,t){this.getHSL(gn),e.getHSL(Jr);let i=ar(gn.h,Jr.h,t),n=ar(gn.s,Jr.s,t),r=ar(gn.l,Jr.l,t);return this.setHSL(i,n,r),this}setFromVector3(e){return this.r=e.x,this.g=e.y,this.b=e.z,this}applyMatrix3(e){let t=this.r,i=this.g,n=this.b,r=e.elements;return this.r=r[0]*t+r[3]*i+r[6]*n,this.g=r[1]*t+r[4]*i+r[7]*n,this.b=r[2]*t+r[5]*i+r[8]*n,this}equals(e){return e.r===this.r&&e.g===this.g&&e.b===this.b}fromArray(e,t=0){return this.r=e[t],this.g=e[t+1],this.b=e[t+2],this}toArray(e=[],t=0){return e[t]=this.r,e[t+1]=this.g,e[t+2]=this.b,e}fromBufferAttribute(e,t){return this.r=e.getX(t),this.g=e.getY(t),this.b=e.getZ(t),this}toJSON(){return this.getHex()}*[Symbol.iterator](){yield this.r,yield this.g,yield this.b}},ei=new me;me.NAMES=Gu;var pp=0,Vi=class extends _n{static get type(){return"Material"}get type(){return this.constructor.type}set type(e){}constructor(){super(),this.isMaterial=!0,Object.defineProperty(this,"id",{value:pp++}),this.uuid=Gi(),this.name="",this.blending=1,this.side=0,this.vertexColors=!1,this.opacity=1,this.transparent=!1,this.alphaHash=!1,this.blendSrc=sl,this.blendDst=ol,this.blendEquation=an,this.blendSrcAlpha=null,this.blendDstAlpha=null,this.blendEquationAlpha=null,this.blendColor=new me(0,0,0),this.blendAlpha=0,this.depthFunc=3,this.depthTest=!0,this.depthWrite=!0,this.stencilWriteMask=255,this.stencilFunc=519,this.stencilRef=0,this.stencilFuncMask=255,this.stencilFail=Qn,this.stencilZFail=Qn,this.stencilZPass=Qn,this.stencilWrite=!1,this.clippingPlanes=null,this.clipIntersection=!1,this.clipShadows=!1,this.shadowSide=null,this.colorWrite=!0,this.precision=null,this.polygonOffset=!1,this.polygonOffsetFactor=0,this.polygonOffsetUnits=0,this.dithering=!1,this.alphaToCoverage=!1,this.premultipliedAlpha=!1,this.forceSinglePass=!1,this.visible=!0,this.toneMapped=!0,this.userData={},this.version=0,this._alphaTest=0}get alphaTest(){return this._alphaTest}set alphaTest(e){this._alphaTest>0!=e>0&&this.version++,this._alphaTest=e}onBeforeRender(){}onBeforeCompile(){}customProgramCacheKey(){return this.onBeforeCompile.toString()}setValues(e){if(e!==void 0)for(let t in e){let i=e[t];if(i===void 0){console.warn(`THREE.Material: parameter '${t}' has value of undefined.`);continue}let n=this[t];n!==void 0?n&&n.isColor?n.set(i):n&&n.isVector3&&i&&i.isVector3?n.copy(i):this[t]=i:console.warn(`THREE.Material: '${t}' is not a property of THREE.${this.type}.`)}}toJSON(e){let t=e===void 0||typeof e=="string";t&&(e={textures:{},images:{}});let i={metadata:{version:4.6,type:"Material",generator:"Material.toJSON"}};function n(r){let s=[];for(let o in r){let l=r[o];delete l.metadata,s.push(l)}return s}if(i.uuid=this.uuid,i.type=this.type,this.name!==""&&(i.name=this.name),this.color&&this.color.isColor&&(i.color=this.color.getHex()),this.roughness!==void 0&&(i.roughness=this.roughness),this.metalness!==void 0&&(i.metalness=this.metalness),this.sheen!==void 0&&(i.sheen=this.sheen),this.sheenColor&&this.sheenColor.isColor&&(i.sheenColor=this.sheenColor.getHex()),this.sheenRoughness!==void 0&&(i.sheenRoughness=this.sheenRoughness),this.emissive&&this.emissive.isColor&&(i.emissive=this.emissive.getHex()),this.emissiveIntensity!==void 0&&this.emissiveIntensity!==1&&(i.emissiveIntensity=this.emissiveIntensity),this.specular&&this.specular.isColor&&(i.specular=this.specular.getHex()),this.specularIntensity!==void 0&&(i.specularIntensity=this.specularIntensity),this.specularColor&&this.specularColor.isColor&&(i.specularColor=this.specularColor.getHex()),this.shininess!==void 0&&(i.shininess=this.shininess),this.clearcoat!==void 0&&(i.clearcoat=this.clearcoat),this.clearcoatRoughness!==void 0&&(i.clearcoatRoughness=this.clearcoatRoughness),this.clearcoatMap&&this.clearcoatMap.isTexture&&(i.clearcoatMap=this.clearcoatMap.toJSON(e).uuid),this.clearcoatRoughnessMap&&this.clearcoatRoughnessMap.isTexture&&(i.clearcoatRoughnessMap=this.clearcoatRoughnessMap.toJSON(e).uuid),this.clearcoatNormalMap&&this.clearcoatNormalMap.isTexture&&(i.clearcoatNormalMap=this.clearcoatNormalMap.toJSON(e).uuid,i.clearcoatNormalScale=this.clearcoatNormalScale.toArray()),this.dispersion!==void 0&&(i.dispersion=this.dispersion),this.iridescence!==void 0&&(i.iridescence=this.iridescence),this.iridescenceIOR!==void 0&&(i.iridescenceIOR=this.iridescenceIOR),this.iridescenceThicknessRange!==void 0&&(i.iridescenceThicknessRange=this.iridescenceThicknessRange),this.iridescenceMap&&this.iridescenceMap.isTexture&&(i.iridescenceMap=this.iridescenceMap.toJSON(e).uuid),this.iridescenceThicknessMap&&this.iridescenceThicknessMap.isTexture&&(i.iridescenceThicknessMap=this.iridescenceThicknessMap.toJSON(e).uuid),this.anisotropy!==void 0&&(i.anisotropy=this.anisotropy),this.anisotropyRotation!==void 0&&(i.anisotropyRotation=this.anisotropyRotation),this.anisotropyMap&&this.anisotropyMap.isTexture&&(i.anisotropyMap=this.anisotropyMap.toJSON(e).uuid),this.map&&this.map.isTexture&&(i.map=this.map.toJSON(e).uuid),this.matcap&&this.matcap.isTexture&&(i.matcap=this.matcap.toJSON(e).uuid),this.alphaMap&&this.alphaMap.isTexture&&(i.alphaMap=this.alphaMap.toJSON(e).uuid),this.lightMap&&this.lightMap.isTexture&&(i.lightMap=this.lightMap.toJSON(e).uuid,i.lightMapIntensity=this.lightMapIntensity),this.aoMap&&this.aoMap.isTexture&&(i.aoMap=this.aoMap.toJSON(e).uuid,i.aoMapIntensity=this.aoMapIntensity),this.bumpMap&&this.bumpMap.isTexture&&(i.bumpMap=this.bumpMap.toJSON(e).uuid,i.bumpScale=this.bumpScale),this.normalMap&&this.normalMap.isTexture&&(i.normalMap=this.normalMap.toJSON(e).uuid,i.normalMapType=this.normalMapType,i.normalScale=this.normalScale.toArray()),this.displacementMap&&this.displacementMap.isTexture&&(i.displacementMap=this.displacementMap.toJSON(e).uuid,i.displacementScale=this.displacementScale,i.displacementBias=this.displacementBias),this.roughnessMap&&this.roughnessMap.isTexture&&(i.roughnessMap=this.roughnessMap.toJSON(e).uuid),this.metalnessMap&&this.metalnessMap.isTexture&&(i.metalnessMap=this.metalnessMap.toJSON(e).uuid),this.emissiveMap&&this.emissiveMap.isTexture&&(i.emissiveMap=this.emissiveMap.toJSON(e).uuid),this.specularMap&&this.specularMap.isTexture&&(i.specularMap=this.specularMap.toJSON(e).uuid),this.specularIntensityMap&&this.specularIntensityMap.isTexture&&(i.specularIntensityMap=this.specularIntensityMap.toJSON(e).uuid),this.specularColorMap&&this.specularColorMap.isTexture&&(i.specularColorMap=this.specularColorMap.toJSON(e).uuid),this.envMap&&this.envMap.isTexture&&(i.envMap=this.envMap.toJSON(e).uuid,this.combine!==void 0&&(i.combine=this.combine)),this.envMapRotation!==void 0&&(i.envMapRotation=this.envMapRotation.toArray()),this.envMapIntensity!==void 0&&(i.envMapIntensity=this.envMapIntensity),this.reflectivity!==void 0&&(i.reflectivity=this.reflectivity),this.refractionRatio!==void 0&&(i.refractionRatio=this.refractionRatio),this.gradientMap&&this.gradientMap.isTexture&&(i.gradientMap=this.gradientMap.toJSON(e).uuid),this.transmission!==void 0&&(i.transmission=this.transmission),this.transmissionMap&&this.transmissionMap.isTexture&&(i.transmissionMap=this.transmissionMap.toJSON(e).uuid),this.thickness!==void 0&&(i.thickness=this.thickness),this.thicknessMap&&this.thicknessMap.isTexture&&(i.thicknessMap=this.thicknessMap.toJSON(e).uuid),this.attenuationDistance!==void 0&&this.attenuationDistance!==1/0&&(i.attenuationDistance=this.attenuationDistance),this.attenuationColor!==void 0&&(i.attenuationColor=this.attenuationColor.getHex()),this.size!==void 0&&(i.size=this.size),this.shadowSide!==null&&(i.shadowSide=this.shadowSide),this.sizeAttenuation!==void 0&&(i.sizeAttenuation=this.sizeAttenuation),this.blending!==1&&(i.blending=this.blending),this.side!==0&&(i.side=this.side),this.vertexColors===!0&&(i.vertexColors=!0),this.opacity<1&&(i.opacity=this.opacity),this.transparent===!0&&(i.transparent=!0),this.blendSrc!==sl&&(i.blendSrc=this.blendSrc),this.blendDst!==ol&&(i.blendDst=this.blendDst),this.blendEquation!==an&&(i.blendEquation=this.blendEquation),this.blendSrcAlpha!==null&&(i.blendSrcAlpha=this.blendSrcAlpha),this.blendDstAlpha!==null&&(i.blendDstAlpha=this.blendDstAlpha),this.blendEquationAlpha!==null&&(i.blendEquationAlpha=this.blendEquationAlpha),this.blendColor&&this.blendColor.isColor&&(i.blendColor=this.blendColor.getHex()),this.blendAlpha!==0&&(i.blendAlpha=this.blendAlpha),this.depthFunc!==3&&(i.depthFunc=this.depthFunc),this.depthTest===!1&&(i.depthTest=this.depthTest),this.depthWrite===!1&&(i.depthWrite=this.depthWrite),this.colorWrite===!1&&(i.colorWrite=this.colorWrite),this.stencilWriteMask!==255&&(i.stencilWriteMask=this.stencilWriteMask),this.stencilFunc!==519&&(i.stencilFunc=this.stencilFunc),this.stencilRef!==0&&(i.stencilRef=this.stencilRef),this.stencilFuncMask!==255&&(i.stencilFuncMask=this.stencilFuncMask),this.stencilFail!==Qn&&(i.stencilFail=this.stencilFail),this.stencilZFail!==Qn&&(i.stencilZFail=this.stencilZFail),this.stencilZPass!==Qn&&(i.stencilZPass=this.stencilZPass),this.stencilWrite===!0&&(i.stencilWrite=this.stencilWrite),this.rotation!==void 0&&this.rotation!==0&&(i.rotation=this.rotation),this.polygonOffset===!0&&(i.polygonOffset=!0),this.polygonOffsetFactor!==0&&(i.polygonOffsetFactor=this.polygonOffsetFactor),this.polygonOffsetUnits!==0&&(i.polygonOffsetUnits=this.polygonOffsetUnits),this.linewidth!==void 0&&this.linewidth!==1&&(i.linewidth=this.linewidth),this.dashSize!==void 0&&(i.dashSize=this.dashSize),this.gapSize!==void 0&&(i.gapSize=this.gapSize),this.scale!==void 0&&(i.scale=this.scale),this.dithering===!0&&(i.dithering=!0),this.alphaTest>0&&(i.alphaTest=this.alphaTest),this.alphaHash===!0&&(i.alphaHash=!0),this.alphaToCoverage===!0&&(i.alphaToCoverage=!0),this.premultipliedAlpha===!0&&(i.premultipliedAlpha=!0),this.forceSinglePass===!0&&(i.forceSinglePass=!0),this.wireframe===!0&&(i.wireframe=!0),this.wireframeLinewidth>1&&(i.wireframeLinewidth=this.wireframeLinewidth),this.wireframeLinecap!=="round"&&(i.wireframeLinecap=this.wireframeLinecap),this.wireframeLinejoin!=="round"&&(i.wireframeLinejoin=this.wireframeLinejoin),this.flatShading===!0&&(i.flatShading=!0),this.visible===!1&&(i.visible=!1),this.toneMapped===!1&&(i.toneMapped=!1),this.fog===!1&&(i.fog=!1),Object.keys(this.userData).length>0&&(i.userData=this.userData),t){let r=n(e.textures),s=n(e.images);r.length>0&&(i.textures=r),s.length>0&&(i.images=s)}return i}clone(){return new this.constructor().copy(this)}copy(e){this.name=e.name,this.blending=e.blending,this.side=e.side,this.vertexColors=e.vertexColors,this.opacity=e.opacity,this.transparent=e.transparent,this.blendSrc=e.blendSrc,this.blendDst=e.blendDst,this.blendEquation=e.blendEquation,this.blendSrcAlpha=e.blendSrcAlpha,this.blendDstAlpha=e.blendDstAlpha,this.blendEquationAlpha=e.blendEquationAlpha,this.blendColor.copy(e.blendColor),this.blendAlpha=e.blendAlpha,this.depthFunc=e.depthFunc,this.depthTest=e.depthTest,this.depthWrite=e.depthWrite,this.stencilWriteMask=e.stencilWriteMask,this.stencilFunc=e.stencilFunc,this.stencilRef=e.stencilRef,this.stencilFuncMask=e.stencilFuncMask,this.stencilFail=e.stencilFail,this.stencilZFail=e.stencilZFail,this.stencilZPass=e.stencilZPass,this.stencilWrite=e.stencilWrite;let t=e.clippingPlanes,i=null;if(t!==null){let n=t.length;i=new Array(n);for(let r=0;r!==n;++r)i[r]=t[r].clone()}return this.clippingPlanes=i,this.clipIntersection=e.clipIntersection,this.clipShadows=e.clipShadows,this.shadowSide=e.shadowSide,this.colorWrite=e.colorWrite,this.precision=e.precision,this.polygonOffset=e.polygonOffset,this.polygonOffsetFactor=e.polygonOffsetFactor,this.polygonOffsetUnits=e.polygonOffsetUnits,this.dithering=e.dithering,this.alphaTest=e.alphaTest,this.alphaHash=e.alphaHash,this.alphaToCoverage=e.alphaToCoverage,this.premultipliedAlpha=e.premultipliedAlpha,this.forceSinglePass=e.forceSinglePass,this.visible=e.visible,this.toneMapped=e.toneMapped,this.userData=JSON.parse(JSON.stringify(e.userData)),this}dispose(){this.dispatchEvent({type:"dispose"})}set needsUpdate(e){e===!0&&this.version++}onBuild(){console.warn("Material: onBuild() has been removed.")}},vt=class extends Vi{static get type(){return"MeshBasicMaterial"}constructor(e){super(),this.isMeshBasicMaterial=!0,this.color=new me(16777215),this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.specularMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new ui,this.combine=0,this.reflectivity=1,this.refractionRatio=.98,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.lightMap=e.lightMap,this.lightMapIntensity=e.lightMapIntensity,this.aoMap=e.aoMap,this.aoMapIntensity=e.aoMapIntensity,this.specularMap=e.specularMap,this.alphaMap=e.alphaMap,this.envMap=e.envMap,this.envMapRotation.copy(e.envMapRotation),this.combine=e.combine,this.reflectivity=e.reflectivity,this.refractionRatio=e.refractionRatio,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.wireframeLinecap=e.wireframeLinecap,this.wireframeLinejoin=e.wireframeLinejoin,this.fog=e.fog,this}},Gm=fp();function fp(){let a=new ArrayBuffer(4),e=new Float32Array(a),t=new Uint32Array(a),i=new Uint32Array(512),n=new Uint32Array(512);for(let l=0;l<256;++l){let c=l-127;c<-27?(i[l]=0,i[256|l]=32768,n[l]=24,n[256|l]=24):c<-14?(i[l]=1024>>-c-14,i[256|l]=1024>>-c-14|32768,n[l]=-c-1,n[256|l]=-c-1):c<=15?(i[l]=c+15<<10,i[256|l]=c+15<<10|32768,n[l]=13,n[256|l]=13):c<128?(i[l]=31744,i[256|l]=64512,n[l]=24,n[256|l]=24):(i[l]=31744,i[256|l]=64512,n[l]=13,n[256|l]=13)}let r=new Uint32Array(2048),s=new Uint32Array(64),o=new Uint32Array(64);for(let l=1;l<1024;++l){let c=l<<13,h=0;for(;!(8388608&c);)c<<=1,h-=8388608;c&=-8388609,h+=947912704,r[l]=c|h}for(let l=1024;l<2048;++l)r[l]=939524096+(l-1024<<13);for(let l=1;l<31;++l)s[l]=l<<23;s[31]=1199570944,s[32]=2147483648;for(let l=33;l<63;++l)s[l]=2147483648+(l-32<<23);s[63]=3347054592;for(let l=1;l<64;++l)l!==32&&(o[l]=1024);return{floatView:e,uint32View:t,baseTable:i,shiftTable:n,mantissaTable:r,exponentTable:s,offsetTable:o}}var Nt=new E,Zr=new de,Tt=class{constructor(e,t,i=!1){if(Array.isArray(e))throw new TypeError("THREE.BufferAttribute: array should be a Typed Array.");this.isBufferAttribute=!0,this.name="",this.array=e,this.itemSize=t,this.count=e!==void 0?e.length/t:0,this.normalized=i,this.usage=Ol,this.updateRanges=[],this.gpuType=Fi,this.version=0}onUploadCallback(){}set needsUpdate(e){e===!0&&this.version++}setUsage(e){return this.usage=e,this}addUpdateRange(e,t){this.updateRanges.push({start:e,count:t})}clearUpdateRanges(){this.updateRanges.length=0}copy(e){return this.name=e.name,this.array=new e.array.constructor(e.array),this.itemSize=e.itemSize,this.count=e.count,this.normalized=e.normalized,this.usage=e.usage,this.gpuType=e.gpuType,this}copyAt(e,t,i){e*=this.itemSize,i*=t.itemSize;for(let n=0,r=this.itemSize;n<r;n++)this.array[e+n]=t.array[i+n];return this}copyArray(e){return this.array.set(e),this}applyMatrix3(e){if(this.itemSize===2)for(let t=0,i=this.count;t<i;t++)Zr.fromBufferAttribute(this,t),Zr.applyMatrix3(e),this.setXY(t,Zr.x,Zr.y);else if(this.itemSize===3)for(let t=0,i=this.count;t<i;t++)Nt.fromBufferAttribute(this,t),Nt.applyMatrix3(e),this.setXYZ(t,Nt.x,Nt.y,Nt.z);return this}applyMatrix4(e){for(let t=0,i=this.count;t<i;t++)Nt.fromBufferAttribute(this,t),Nt.applyMatrix4(e),this.setXYZ(t,Nt.x,Nt.y,Nt.z);return this}applyNormalMatrix(e){for(let t=0,i=this.count;t<i;t++)Nt.fromBufferAttribute(this,t),Nt.applyNormalMatrix(e),this.setXYZ(t,Nt.x,Nt.y,Nt.z);return this}transformDirection(e){for(let t=0,i=this.count;t<i;t++)Nt.fromBufferAttribute(this,t),Nt.transformDirection(e),this.setXYZ(t,Nt.x,Nt.y,Nt.z);return this}set(e,t=0){return this.array.set(e,t),this}getComponent(e,t){let i=this.array[e*this.itemSize+t];return this.normalized&&(i=Ai(i,this.array)),i}setComponent(e,t,i){return this.normalized&&(i=ut(i,this.array)),this.array[e*this.itemSize+t]=i,this}getX(e){let t=this.array[e*this.itemSize];return this.normalized&&(t=Ai(t,this.array)),t}setX(e,t){return this.normalized&&(t=ut(t,this.array)),this.array[e*this.itemSize]=t,this}getY(e){let t=this.array[e*this.itemSize+1];return this.normalized&&(t=Ai(t,this.array)),t}setY(e,t){return this.normalized&&(t=ut(t,this.array)),this.array[e*this.itemSize+1]=t,this}getZ(e){let t=this.array[e*this.itemSize+2];return this.normalized&&(t=Ai(t,this.array)),t}setZ(e,t){return this.normalized&&(t=ut(t,this.array)),this.array[e*this.itemSize+2]=t,this}getW(e){let t=this.array[e*this.itemSize+3];return this.normalized&&(t=Ai(t,this.array)),t}setW(e,t){return this.normalized&&(t=ut(t,this.array)),this.array[e*this.itemSize+3]=t,this}setXY(e,t,i){return e*=this.itemSize,this.normalized&&(t=ut(t,this.array),i=ut(i,this.array)),this.array[e+0]=t,this.array[e+1]=i,this}setXYZ(e,t,i,n){return e*=this.itemSize,this.normalized&&(t=ut(t,this.array),i=ut(i,this.array),n=ut(n,this.array)),this.array[e+0]=t,this.array[e+1]=i,this.array[e+2]=n,this}setXYZW(e,t,i,n,r){return e*=this.itemSize,this.normalized&&(t=ut(t,this.array),i=ut(i,this.array),n=ut(n,this.array),r=ut(r,this.array)),this.array[e+0]=t,this.array[e+1]=i,this.array[e+2]=n,this.array[e+3]=r,this}onUpload(e){return this.onUploadCallback=e,this}clone(){return new this.constructor(this.array,this.itemSize).copy(this)}toJSON(){let e={itemSize:this.itemSize,type:this.array.constructor.name,array:Array.from(this.array),normalized:this.normalized};return this.name!==""&&(e.name=this.name),this.usage!==Ol&&(e.usage=this.usage),e}};var Ls=class extends Tt{constructor(e,t,i){super(new Uint16Array(e),t,i)}};var Is=class extends Tt{constructor(e,t,i){super(new Uint32Array(e),t,i)}};var Ie=class extends Tt{constructor(e,t,i){super(new Float32Array(e),t,i)}},mp=0,bi=new je,Ho=new Gt,ca=new E,li=new Ii,Ja=new Ii,Wt=new E,at=class a extends _n{constructor(){super(),this.isBufferGeometry=!0,Object.defineProperty(this,"id",{value:mp++}),this.uuid=Gi(),this.name="",this.type="BufferGeometry",this.index=null,this.indirect=null,this.attributes={},this.morphAttributes={},this.morphTargetsRelative=!1,this.groups=[],this.boundingBox=null,this.boundingSphere=null,this.drawRange={start:0,count:1/0},this.userData={}}getIndex(){return this.index}setIndex(e){return Array.isArray(e)?this.index=new(Bu(e)?Is:Ls)(e,1):this.index=e,this}setIndirect(e){return this.indirect=e,this}getIndirect(){return this.indirect}getAttribute(e){return this.attributes[e]}setAttribute(e,t){return this.attributes[e]=t,this}deleteAttribute(e){return delete this.attributes[e],this}hasAttribute(e){return this.attributes[e]!==void 0}addGroup(e,t,i=0){this.groups.push({start:e,count:t,materialIndex:i})}clearGroups(){this.groups=[]}setDrawRange(e,t){this.drawRange.start=e,this.drawRange.count=t}applyMatrix4(e){let t=this.attributes.position;t!==void 0&&(t.applyMatrix4(e),t.needsUpdate=!0);let i=this.attributes.normal;if(i!==void 0){let r=new Ke().getNormalMatrix(e);i.applyNormalMatrix(r),i.needsUpdate=!0}let n=this.attributes.tangent;return n!==void 0&&(n.transformDirection(e),n.needsUpdate=!0),this.boundingBox!==null&&this.computeBoundingBox(),this.boundingSphere!==null&&this.computeBoundingSphere(),this}applyQuaternion(e){return bi.makeRotationFromQuaternion(e),this.applyMatrix4(bi),this}rotateX(e){return bi.makeRotationX(e),this.applyMatrix4(bi),this}rotateY(e){return bi.makeRotationY(e),this.applyMatrix4(bi),this}rotateZ(e){return bi.makeRotationZ(e),this.applyMatrix4(bi),this}translate(e,t,i){return bi.makeTranslation(e,t,i),this.applyMatrix4(bi),this}scale(e,t,i){return bi.makeScale(e,t,i),this.applyMatrix4(bi),this}lookAt(e){return Ho.lookAt(e),Ho.updateMatrix(),this.applyMatrix4(Ho.matrix),this}center(){return this.computeBoundingBox(),this.boundingBox.getCenter(ca).negate(),this.translate(ca.x,ca.y,ca.z),this}setFromPoints(e){let t=this.getAttribute("position");if(t===void 0){let i=[];for(let n=0,r=e.length;n<r;n++){let s=e[n];i.push(s.x,s.y,s.z||0)}this.setAttribute("position",new Ie(i,3))}else{for(let i=0,n=t.count;i<n;i++){let r=e[i];t.setXYZ(i,r.x,r.y,r.z||0)}e.length>t.count&&console.warn("THREE.BufferGeometry: Buffer size too small for points data. Use .dispose() and create a new geometry."),t.needsUpdate=!0}return this}computeBoundingBox(){this.boundingBox===null&&(this.boundingBox=new Ii);let e=this.attributes.position,t=this.morphAttributes.position;if(e&&e.isGLBufferAttribute)return console.error("THREE.BufferGeometry.computeBoundingBox(): GLBufferAttribute requires a manual bounding box.",this),void this.boundingBox.set(new E(-1/0,-1/0,-1/0),new E(1/0,1/0,1/0));if(e!==void 0){if(this.boundingBox.setFromBufferAttribute(e),t)for(let i=0,n=t.length;i<n;i++){let r=t[i];li.setFromBufferAttribute(r),this.morphTargetsRelative?(Wt.addVectors(this.boundingBox.min,li.min),this.boundingBox.expandByPoint(Wt),Wt.addVectors(this.boundingBox.max,li.max),this.boundingBox.expandByPoint(Wt)):(this.boundingBox.expandByPoint(li.min),this.boundingBox.expandByPoint(li.max))}}else this.boundingBox.makeEmpty();(isNaN(this.boundingBox.min.x)||isNaN(this.boundingBox.min.y)||isNaN(this.boundingBox.min.z))&&console.error('THREE.BufferGeometry.computeBoundingBox(): Computed min/max have NaN values. The "position" attribute is likely to have NaN values.',this)}computeBoundingSphere(){this.boundingSphere===null&&(this.boundingSphere=new hi);let e=this.attributes.position,t=this.morphAttributes.position;if(e&&e.isGLBufferAttribute)return console.error("THREE.BufferGeometry.computeBoundingSphere(): GLBufferAttribute requires a manual bounding sphere.",this),void this.boundingSphere.set(new E,1/0);if(e){let i=this.boundingSphere.center;if(li.setFromBufferAttribute(e),t)for(let r=0,s=t.length;r<s;r++){let o=t[r];Ja.setFromBufferAttribute(o),this.morphTargetsRelative?(Wt.addVectors(li.min,Ja.min),li.expandByPoint(Wt),Wt.addVectors(li.max,Ja.max),li.expandByPoint(Wt)):(li.expandByPoint(Ja.min),li.expandByPoint(Ja.max))}li.getCenter(i);let n=0;for(let r=0,s=e.count;r<s;r++)Wt.fromBufferAttribute(e,r),n=Math.max(n,i.distanceToSquared(Wt));if(t)for(let r=0,s=t.length;r<s;r++){let o=t[r],l=this.morphTargetsRelative;for(let c=0,h=o.count;c<h;c++)Wt.fromBufferAttribute(o,c),l&&(ca.fromBufferAttribute(e,c),Wt.add(ca)),n=Math.max(n,i.distanceToSquared(Wt))}this.boundingSphere.radius=Math.sqrt(n),isNaN(this.boundingSphere.radius)&&console.error('THREE.BufferGeometry.computeBoundingSphere(): Computed radius is NaN. The "position" attribute is likely to have NaN values.',this)}}computeTangents(){let e=this.index,t=this.attributes;if(e===null||t.position===void 0||t.normal===void 0||t.uv===void 0)return void console.error("THREE.BufferGeometry: .computeTangents() failed. Missing required attributes (index, position, normal or uv)");let i=t.position,n=t.normal,r=t.uv;this.hasAttribute("tangent")===!1&&this.setAttribute("tangent",new Tt(new Float32Array(4*i.count),4));let s=this.getAttribute("tangent"),o=[],l=[];for(let D=0;D<i.count;D++)o[D]=new E,l[D]=new E;let c=new E,h=new E,u=new E,d=new de,p=new de,f=new de,x=new E,m=new E;function v(D,N,F){c.fromBufferAttribute(i,D),h.fromBufferAttribute(i,N),u.fromBufferAttribute(i,F),d.fromBufferAttribute(r,D),p.fromBufferAttribute(r,N),f.fromBufferAttribute(r,F),h.sub(c),u.sub(c),p.sub(d),f.sub(d);let H=1/(p.x*f.y-f.x*p.y);isFinite(H)&&(x.copy(h).multiplyScalar(f.y).addScaledVector(u,-p.y).multiplyScalar(H),m.copy(u).multiplyScalar(p.x).addScaledVector(h,-f.x).multiplyScalar(H),o[D].add(x),o[N].add(x),o[F].add(x),l[D].add(m),l[N].add(m),l[F].add(m))}let g=this.groups;g.length===0&&(g=[{start:0,count:e.count}]);for(let D=0,N=g.length;D<N;++D){let F=g[D],H=F.start;for(let V=H,K=H+F.count;V<K;V+=3)v(e.getX(V+0),e.getX(V+1),e.getX(V+2))}let b=new E,y=new E,w=new E,T=new E;function I(D){w.fromBufferAttribute(n,D),T.copy(w);let N=o[D];b.copy(N),b.sub(w.multiplyScalar(w.dot(N))).normalize(),y.crossVectors(T,N);let F=y.dot(l[D])<0?-1:1;s.setXYZW(D,b.x,b.y,b.z,F)}for(let D=0,N=g.length;D<N;++D){let F=g[D],H=F.start;for(let V=H,K=H+F.count;V<K;V+=3)I(e.getX(V+0)),I(e.getX(V+1)),I(e.getX(V+2))}}computeVertexNormals(){let e=this.index,t=this.getAttribute("position");if(t!==void 0){let i=this.getAttribute("normal");if(i===void 0)i=new Tt(new Float32Array(3*t.count),3),this.setAttribute("normal",i);else for(let d=0,p=i.count;d<p;d++)i.setXYZ(d,0,0,0);let n=new E,r=new E,s=new E,o=new E,l=new E,c=new E,h=new E,u=new E;if(e)for(let d=0,p=e.count;d<p;d+=3){let f=e.getX(d+0),x=e.getX(d+1),m=e.getX(d+2);n.fromBufferAttribute(t,f),r.fromBufferAttribute(t,x),s.fromBufferAttribute(t,m),h.subVectors(s,r),u.subVectors(n,r),h.cross(u),o.fromBufferAttribute(i,f),l.fromBufferAttribute(i,x),c.fromBufferAttribute(i,m),o.add(h),l.add(h),c.add(h),i.setXYZ(f,o.x,o.y,o.z),i.setXYZ(x,l.x,l.y,l.z),i.setXYZ(m,c.x,c.y,c.z)}else for(let d=0,p=t.count;d<p;d+=3)n.fromBufferAttribute(t,d+0),r.fromBufferAttribute(t,d+1),s.fromBufferAttribute(t,d+2),h.subVectors(s,r),u.subVectors(n,r),h.cross(u),i.setXYZ(d+0,h.x,h.y,h.z),i.setXYZ(d+1,h.x,h.y,h.z),i.setXYZ(d+2,h.x,h.y,h.z);this.normalizeNormals(),i.needsUpdate=!0}}normalizeNormals(){let e=this.attributes.normal;for(let t=0,i=e.count;t<i;t++)Wt.fromBufferAttribute(e,t),Wt.normalize(),e.setXYZ(t,Wt.x,Wt.y,Wt.z)}toNonIndexed(){function e(o,l){let c=o.array,h=o.itemSize,u=o.normalized,d=new c.constructor(l.length*h),p=0,f=0;for(let x=0,m=l.length;x<m;x++){p=o.isInterleavedBufferAttribute?l[x]*o.data.stride+o.offset:l[x]*h;for(let v=0;v<h;v++)d[f++]=c[p++]}return new Tt(d,h,u)}if(this.index===null)return console.warn("THREE.BufferGeometry.toNonIndexed(): BufferGeometry is already non-indexed."),this;let t=new a,i=this.index.array,n=this.attributes;for(let o in n){let l=e(n[o],i);t.setAttribute(o,l)}let r=this.morphAttributes;for(let o in r){let l=[],c=r[o];for(let h=0,u=c.length;h<u;h++){let d=e(c[h],i);l.push(d)}t.morphAttributes[o]=l}t.morphTargetsRelative=this.morphTargetsRelative;let s=this.groups;for(let o=0,l=s.length;o<l;o++){let c=s[o];t.addGroup(c.start,c.count,c.materialIndex)}return t}toJSON(){let e={metadata:{version:4.6,type:"BufferGeometry",generator:"BufferGeometry.toJSON"}};if(e.uuid=this.uuid,e.type=this.type,this.name!==""&&(e.name=this.name),Object.keys(this.userData).length>0&&(e.userData=this.userData),this.parameters!==void 0){let l=this.parameters;for(let c in l)l[c]!==void 0&&(e[c]=l[c]);return e}e.data={attributes:{}};let t=this.index;t!==null&&(e.data.index={type:t.array.constructor.name,array:Array.prototype.slice.call(t.array)});let i=this.attributes;for(let l in i){let c=i[l];e.data.attributes[l]=c.toJSON(e.data)}let n={},r=!1;for(let l in this.morphAttributes){let c=this.morphAttributes[l],h=[];for(let u=0,d=c.length;u<d;u++){let p=c[u];h.push(p.toJSON(e.data))}h.length>0&&(n[l]=h,r=!0)}r&&(e.data.morphAttributes=n,e.data.morphTargetsRelative=this.morphTargetsRelative);let s=this.groups;s.length>0&&(e.data.groups=JSON.parse(JSON.stringify(s)));let o=this.boundingSphere;return o!==null&&(e.data.boundingSphere={center:o.center.toArray(),radius:o.radius}),e}clone(){return new this.constructor().copy(this)}copy(e){this.index=null,this.attributes={},this.morphAttributes={},this.groups=[],this.boundingBox=null,this.boundingSphere=null;let t={};this.name=e.name;let i=e.index;i!==null&&this.setIndex(i.clone(t));let n=e.attributes;for(let c in n){let h=n[c];this.setAttribute(c,h.clone(t))}let r=e.morphAttributes;for(let c in r){let h=[],u=r[c];for(let d=0,p=u.length;d<p;d++)h.push(u[d].clone(t));this.morphAttributes[c]=h}this.morphTargetsRelative=e.morphTargetsRelative;let s=e.groups;for(let c=0,h=s.length;c<h;c++){let u=s[c];this.addGroup(u.start,u.count,u.materialIndex)}let o=e.boundingBox;o!==null&&(this.boundingBox=o.clone());let l=e.boundingSphere;return l!==null&&(this.boundingSphere=l.clone()),this.drawRange.start=e.drawRange.start,this.drawRange.count=e.drawRange.count,this.userData=e.userData,this}dispose(){this.dispatchEvent({type:"dispose"})}},kh=new je,Dn=new Ta,$r=new hi,Dh=new E,Qr=new E,es=new E,ts=new E,qo=new E,is=new E,Uh=new E,ns=new E,Ne=class extends Gt{constructor(e=new at,t=new vt){super(),this.isMesh=!0,this.type="Mesh",this.geometry=e,this.material=t,this.updateMorphTargets()}copy(e,t){return super.copy(e,t),e.morphTargetInfluences!==void 0&&(this.morphTargetInfluences=e.morphTargetInfluences.slice()),e.morphTargetDictionary!==void 0&&(this.morphTargetDictionary=Object.assign({},e.morphTargetDictionary)),this.material=Array.isArray(e.material)?e.material.slice():e.material,this.geometry=e.geometry,this}updateMorphTargets(){let e=this.geometry.morphAttributes,t=Object.keys(e);if(t.length>0){let i=e[t[0]];if(i!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let n=0,r=i.length;n<r;n++){let s=i[n].name||String(n);this.morphTargetInfluences.push(0),this.morphTargetDictionary[s]=n}}}}getVertexPosition(e,t){let i=this.geometry,n=i.attributes.position,r=i.morphAttributes.position,s=i.morphTargetsRelative;t.fromBufferAttribute(n,e);let o=this.morphTargetInfluences;if(r&&o){is.set(0,0,0);for(let l=0,c=r.length;l<c;l++){let h=o[l],u=r[l];h!==0&&(qo.fromBufferAttribute(u,e),s?is.addScaledVector(qo,h):is.addScaledVector(qo.sub(t),h))}t.add(is)}return t}raycast(e,t){let i=this.geometry,n=this.material,r=this.matrixWorld;if(n!==void 0){if(i.boundingSphere===null&&i.computeBoundingSphere(),$r.copy(i.boundingSphere),$r.applyMatrix4(r),Dn.copy(e.ray).recast(e.near),$r.containsPoint(Dn.origin)===!1&&(Dn.intersectSphere($r,Dh)===null||Dn.origin.distanceToSquared(Dh)>(e.far-e.near)**2))return;kh.copy(r).invert(),Dn.copy(e.ray).applyMatrix4(kh),i.boundingBox!==null&&Dn.intersectsBox(i.boundingBox)===!1||this._computeIntersections(e,t,Dn)}}_computeIntersections(e,t,i){let n,r=this.geometry,s=this.material,o=r.index,l=r.attributes.position,c=r.attributes.uv,h=r.attributes.uv1,u=r.attributes.normal,d=r.groups,p=r.drawRange;if(o!==null)if(Array.isArray(s))for(let f=0,x=d.length;f<x;f++){let m=d[f],v=s[m.materialIndex];for(let g=Math.max(m.start,p.start),b=Math.min(o.count,Math.min(m.start+m.count,p.start+p.count));g<b;g+=3)n=as(this,v,e,i,c,h,u,o.getX(g),o.getX(g+1),o.getX(g+2)),n&&(n.faceIndex=Math.floor(g/3),n.face.materialIndex=m.materialIndex,t.push(n))}else for(let f=Math.max(0,p.start),x=Math.min(o.count,p.start+p.count);f<x;f+=3)n=as(this,s,e,i,c,h,u,o.getX(f),o.getX(f+1),o.getX(f+2)),n&&(n.faceIndex=Math.floor(f/3),t.push(n));else if(l!==void 0)if(Array.isArray(s))for(let f=0,x=d.length;f<x;f++){let m=d[f],v=s[m.materialIndex];for(let g=Math.max(m.start,p.start),b=Math.min(l.count,Math.min(m.start+m.count,p.start+p.count));g<b;g+=3)n=as(this,v,e,i,c,h,u,g,g+1,g+2),n&&(n.faceIndex=Math.floor(g/3),n.face.materialIndex=m.materialIndex,t.push(n))}else for(let f=Math.max(0,p.start),x=Math.min(l.count,p.start+p.count);f<x;f+=3)n=as(this,s,e,i,c,h,u,f,f+1,f+2),n&&(n.faceIndex=Math.floor(f/3),t.push(n))}};function as(a,e,t,i,n,r,s,o,l,c){a.getVertexPosition(o,Qr),a.getVertexPosition(l,es),a.getVertexPosition(c,ts);let h=(function(u,d,p,f,x,m,v,g){let b;if(b=d.side===1?f.intersectTriangle(v,m,x,!0,g):f.intersectTriangle(x,m,v,d.side===0,g),b===null)return null;ns.copy(g),ns.applyMatrix4(u.matrixWorld);let y=p.ray.origin.distanceTo(ns);return y<p.near||y>p.far?null:{distance:y,point:ns.clone(),object:u}})(a,e,t,i,Qr,es,ts,Uh);if(h){let u=new E;bn.getBarycoord(Uh,Qr,es,ts,u),n&&(h.uv=bn.getInterpolatedAttribute(n,o,l,c,u,new de)),r&&(h.uv1=bn.getInterpolatedAttribute(r,o,l,c,u,new de)),s&&(h.normal=bn.getInterpolatedAttribute(s,o,l,c,u,new E),h.normal.dot(i.direction)>0&&h.normal.multiplyScalar(-1));let d={a:o,b:l,c,normal:new E,materialIndex:0};bn.getNormal(Qr,es,ts,d.normal),h.face=d,h.barycoord=u}return h}var mt=class a extends at{constructor(e=1,t=1,i=1,n=1,r=1,s=1){super(),this.type="BoxGeometry",this.parameters={width:e,height:t,depth:i,widthSegments:n,heightSegments:r,depthSegments:s};let o=this;n=Math.floor(n),r=Math.floor(r),s=Math.floor(s);let l=[],c=[],h=[],u=[],d=0,p=0;function f(x,m,v,g,b,y,w,T,I,D,N){let F=y/I,H=w/D,V=y/2,K=w/2,q=T/2,se=I+1,ne=D+1,ue=0,pe=0,oe=new E;for(let Pe=0;Pe<ne;Pe++){let re=Pe*H-K;for(let G=0;G<se;G++){let Q=G*F-V;oe[x]=Q*g,oe[m]=re*b,oe[v]=q,c.push(oe.x,oe.y,oe.z),oe[x]=0,oe[m]=0,oe[v]=T>0?1:-1,h.push(oe.x,oe.y,oe.z),u.push(G/I),u.push(1-Pe/D),ue+=1}}for(let Pe=0;Pe<D;Pe++)for(let re=0;re<I;re++){let G=d+re+se*Pe,Q=d+re+se*(Pe+1),ee=d+(re+1)+se*(Pe+1),ie=d+(re+1)+se*Pe;l.push(G,Q,ie),l.push(Q,ee,ie),pe+=6}o.addGroup(p,pe,N),p+=pe,d+=ue}f("z","y","x",-1,-1,i,t,e,s,r,0),f("z","y","x",1,-1,i,t,-e,s,r,1),f("x","z","y",1,1,e,i,t,n,s,2),f("x","z","y",1,-1,e,i,-t,n,s,3),f("x","y","z",1,-1,e,t,i,n,r,4),f("x","y","z",-1,-1,e,t,-i,n,r,5),this.setIndex(l),this.setAttribute("position",new Ie(c,3)),this.setAttribute("normal",new Ie(h,3)),this.setAttribute("uv",new Ie(u,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.width,e.height,e.depth,e.widthSegments,e.heightSegments,e.depthSegments)}};function Ea(a){let e={};for(let t in a){e[t]={};for(let i in a[t]){let n=a[t][i];n&&(n.isColor||n.isMatrix3||n.isMatrix4||n.isVector2||n.isVector3||n.isVector4||n.isTexture||n.isQuaternion)?n.isRenderTargetTexture?(console.warn("UniformsUtils: Textures of render targets cannot be cloned via cloneUniforms() or mergeUniforms()."),e[t][i]=null):e[t][i]=n.clone():Array.isArray(n)?e[t][i]=n.slice():e[t][i]=n}}return e}function ai(a){let e={};for(let t=0;t<a.length;t++){let i=Ea(a[t]);for(let n in i)e[n]=i[n]}return e}function Vu(a){let e=a.getRenderTarget();return e===null?a.outputColorSpace:e.isXRRenderTarget===!0?e.texture.colorSpace:rt.workingColorSpace}var gp={clone:Ea,merge:ai},Jt=class extends Vi{static get type(){return"ShaderMaterial"}constructor(e){super(),this.isShaderMaterial=!0,this.defines={},this.uniforms={},this.uniformsGroups=[],this.vertexShader=`void main() {
	gl_Position = projectionMatrix * modelViewMatrix * vec4( position, 1.0 );
}`,this.fragmentShader=`void main() {
	gl_FragColor = vec4( 1.0, 0.0, 0.0, 1.0 );
}`,this.linewidth=1,this.wireframe=!1,this.wireframeLinewidth=1,this.fog=!1,this.lights=!1,this.clipping=!1,this.forceSinglePass=!0,this.extensions={clipCullDistance:!1,multiDraw:!1},this.defaultAttributeValues={color:[1,1,1],uv:[0,0],uv1:[0,0]},this.index0AttributeName=void 0,this.uniformsNeedUpdate=!1,this.glslVersion=null,e!==void 0&&this.setValues(e)}copy(e){return super.copy(e),this.fragmentShader=e.fragmentShader,this.vertexShader=e.vertexShader,this.uniforms=Ea(e.uniforms),this.uniformsGroups=(function(t){let i=[];for(let n=0;n<t.length;n++)i.push(t[n].clone());return i})(e.uniformsGroups),this.defines=Object.assign({},e.defines),this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.fog=e.fog,this.lights=e.lights,this.clipping=e.clipping,this.extensions=Object.assign({},e.extensions),this.glslVersion=e.glslVersion,this}toJSON(e){let t=super.toJSON(e);t.glslVersion=this.glslVersion,t.uniforms={};for(let n in this.uniforms){let r=this.uniforms[n].value;r&&r.isTexture?t.uniforms[n]={type:"t",value:r.toJSON(e).uuid}:r&&r.isColor?t.uniforms[n]={type:"c",value:r.getHex()}:r&&r.isVector2?t.uniforms[n]={type:"v2",value:r.toArray()}:r&&r.isVector3?t.uniforms[n]={type:"v3",value:r.toArray()}:r&&r.isVector4?t.uniforms[n]={type:"v4",value:r.toArray()}:r&&r.isMatrix3?t.uniforms[n]={type:"m3",value:r.toArray()}:r&&r.isMatrix4?t.uniforms[n]={type:"m4",value:r.toArray()}:t.uniforms[n]={value:r}}Object.keys(this.defines).length>0&&(t.defines=this.defines),t.vertexShader=this.vertexShader,t.fragmentShader=this.fragmentShader,t.lights=this.lights,t.clipping=this.clipping;let i={};for(let n in this.extensions)this.extensions[n]===!0&&(i[n]=!0);return Object.keys(i).length>0&&(t.extensions=i),t}},dr=class extends Gt{constructor(){super(),this.isCamera=!0,this.type="Camera",this.matrixWorldInverse=new je,this.projectionMatrix=new je,this.projectionMatrixInverse=new je,this.coordinateSystem=Sa}copy(e,t){return super.copy(e,t),this.matrixWorldInverse.copy(e.matrixWorldInverse),this.projectionMatrix.copy(e.projectionMatrix),this.projectionMatrixInverse.copy(e.projectionMatrixInverse),this.coordinateSystem=e.coordinateSystem,this}getWorldDirection(e){return super.getWorldDirection(e).negate()}updateMatrixWorld(e){super.updateMatrixWorld(e),this.matrixWorldInverse.copy(this.matrixWorld).invert()}updateWorldMatrix(e,t){super.updateWorldMatrix(e,t),this.matrixWorldInverse.copy(this.matrixWorld).invert()}clone(){return new this.constructor().copy(this)}},vn=new E,Nh=new de,zh=new de,Yt=class extends dr{constructor(e=50,t=1,i=.1,n=2e3){super(),this.isPerspectiveCamera=!0,this.type="PerspectiveCamera",this.fov=e,this.zoom=1,this.near=i,this.far=n,this.focus=10,this.aspect=t,this.view=null,this.filmGauge=35,this.filmOffset=0,this.updateProjectionMatrix()}copy(e,t){return super.copy(e,t),this.fov=e.fov,this.zoom=e.zoom,this.near=e.near,this.far=e.far,this.focus=e.focus,this.aspect=e.aspect,this.view=e.view===null?null:Object.assign({},e.view),this.filmGauge=e.filmGauge,this.filmOffset=e.filmOffset,this}setFocalLength(e){let t=.5*this.getFilmHeight()/e;this.fov=2*wa*Math.atan(t),this.updateProjectionMatrix()}getFocalLength(){let e=Math.tan(.5*ga*this.fov);return .5*this.getFilmHeight()/e}getEffectiveFOV(){return 2*wa*Math.atan(Math.tan(.5*ga*this.fov)/this.zoom)}getFilmWidth(){return this.filmGauge*Math.min(this.aspect,1)}getFilmHeight(){return this.filmGauge/Math.max(this.aspect,1)}getViewBounds(e,t,i){vn.set(-1,-1,.5).applyMatrix4(this.projectionMatrixInverse),t.set(vn.x,vn.y).multiplyScalar(-e/vn.z),vn.set(1,1,.5).applyMatrix4(this.projectionMatrixInverse),i.set(vn.x,vn.y).multiplyScalar(-e/vn.z)}getViewSize(e,t){return this.getViewBounds(e,Nh,zh),t.subVectors(zh,Nh)}setViewOffset(e,t,i,n,r,s){this.aspect=e/t,this.view===null&&(this.view={enabled:!0,fullWidth:1,fullHeight:1,offsetX:0,offsetY:0,width:1,height:1}),this.view.enabled=!0,this.view.fullWidth=e,this.view.fullHeight=t,this.view.offsetX=i,this.view.offsetY=n,this.view.width=r,this.view.height=s,this.updateProjectionMatrix()}clearViewOffset(){this.view!==null&&(this.view.enabled=!1),this.updateProjectionMatrix()}updateProjectionMatrix(){let e=this.near,t=e*Math.tan(.5*ga*this.fov)/this.zoom,i=2*t,n=this.aspect*i,r=-.5*n,s=this.view;if(this.view!==null&&this.view.enabled){let l=s.fullWidth,c=s.fullHeight;r+=s.offsetX*n/l,t-=s.offsetY*i/c,n*=s.width/l,i*=s.height/c}let o=this.filmOffset;o!==0&&(r+=e*o/this.getFilmWidth()),this.projectionMatrix.makePerspective(r,r+n,t,t-i,e,this.far,this.coordinateSystem),this.projectionMatrixInverse.copy(this.projectionMatrix).invert()}toJSON(e){let t=super.toJSON(e);return t.object.fov=this.fov,t.object.zoom=this.zoom,t.object.near=this.near,t.object.far=this.far,t.object.focus=this.focus,t.object.aspect=this.aspect,this.view!==null&&(t.object.view=Object.assign({},this.view)),t.object.filmGauge=this.filmGauge,t.object.filmOffset=this.filmOffset,t}},ha=-90,Hl=class extends Gt{constructor(e,t,i){super(),this.type="CubeCamera",this.renderTarget=i,this.coordinateSystem=null,this.activeMipmapLevel=0;let n=new Yt(ha,1,e,t);n.layers=this.layers,this.add(n);let r=new Yt(ha,1,e,t);r.layers=this.layers,this.add(r);let s=new Yt(ha,1,e,t);s.layers=this.layers,this.add(s);let o=new Yt(ha,1,e,t);o.layers=this.layers,this.add(o);let l=new Yt(ha,1,e,t);l.layers=this.layers,this.add(l);let c=new Yt(ha,1,e,t);c.layers=this.layers,this.add(c)}updateCoordinateSystem(){let e=this.coordinateSystem,t=this.children.concat(),[i,n,r,s,o,l]=t;for(let c of t)this.remove(c);if(e===Sa)i.up.set(0,1,0),i.lookAt(1,0,0),n.up.set(0,1,0),n.lookAt(-1,0,0),r.up.set(0,0,-1),r.lookAt(0,1,0),s.up.set(0,0,1),s.lookAt(0,-1,0),o.up.set(0,1,0),o.lookAt(0,0,1),l.up.set(0,1,0),l.lookAt(0,0,-1);else{if(e!==As)throw new Error("THREE.CubeCamera.updateCoordinateSystem(): Invalid coordinate system: "+e);i.up.set(0,-1,0),i.lookAt(-1,0,0),n.up.set(0,-1,0),n.lookAt(1,0,0),r.up.set(0,0,1),r.lookAt(0,1,0),s.up.set(0,0,-1),s.lookAt(0,-1,0),o.up.set(0,-1,0),o.lookAt(0,0,1),l.up.set(0,-1,0),l.lookAt(0,0,-1)}for(let c of t)this.add(c),c.updateMatrixWorld()}update(e,t){this.parent===null&&this.updateMatrixWorld();let{renderTarget:i,activeMipmapLevel:n}=this;this.coordinateSystem!==e.coordinateSystem&&(this.coordinateSystem=e.coordinateSystem,this.updateCoordinateSystem());let[r,s,o,l,c,h]=this.children,u=e.getRenderTarget(),d=e.getActiveCubeFace(),p=e.getActiveMipmapLevel(),f=e.xr.enabled;e.xr.enabled=!1;let x=i.texture.generateMipmaps;i.texture.generateMipmaps=!1,e.setRenderTarget(i,0,n),e.render(t,r),e.setRenderTarget(i,1,n),e.render(t,s),e.setRenderTarget(i,2,n),e.render(t,o),e.setRenderTarget(i,3,n),e.render(t,l),e.setRenderTarget(i,4,n),e.render(t,c),i.texture.generateMipmaps=x,e.setRenderTarget(i,5,n),e.render(t,h),e.setRenderTarget(u,d,p),e.xr.enabled=f,i.texture.needsPMREMUpdate=!0}},ks=class extends ri{constructor(e,t,i,n,r,s,o,l,c,h){super(e=e!==void 0?e:[],t=t!==void 0?t:xa,i,n,r,s,o,l,c,h),this.isCubeTexture=!0,this.flipY=!1}get images(){return this.image}set images(e){this.image=e}},ql=class extends Li{constructor(e=1,t={}){super(e,e,t),this.isWebGLCubeRenderTarget=!0;let i={width:e,height:e,depth:1},n=[i,i,i,i,i,i];this.texture=new ks(n,t.mapping,t.wrapS,t.wrapT,t.magFilter,t.minFilter,t.format,t.type,t.anisotropy,t.colorSpace),this.texture.isRenderTargetTexture=!0,this.texture.generateMipmaps=t.generateMipmaps!==void 0&&t.generateMipmaps,this.texture.minFilter=t.minFilter!==void 0?t.minFilter:Ri}fromEquirectangularTexture(e,t){this.texture.type=t.type,this.texture.colorSpace=t.colorSpace,this.texture.generateMipmaps=t.generateMipmaps,this.texture.minFilter=t.minFilter,this.texture.magFilter=t.magFilter;let i={uniforms:{tEquirect:{value:null}},vertexShader:`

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
			`},n=new mt(5,5,5),r=new Jt({name:"CubemapFromEquirect",uniforms:Ea(i.uniforms),vertexShader:i.vertexShader,fragmentShader:i.fragmentShader,side:1,blending:0});r.uniforms.tEquirect.value=t;let s=new Ne(n,r),o=t.minFilter;return t.minFilter===fa&&(t.minFilter=Ri),new Hl(1,10,this).update(e,s),t.minFilter=o,s.geometry.dispose(),s.material.dispose(),this}clear(e,t,i,n){let r=e.getRenderTarget();for(let s=0;s<6;s++)e.setRenderTarget(this,s),e.clear(t,i,n);e.setRenderTarget(r)}},Wo=new E,vp=new E,bp=new Ke,nn=class{constructor(e=new E(1,0,0),t=0){this.isPlane=!0,this.normal=e,this.constant=t}set(e,t){return this.normal.copy(e),this.constant=t,this}setComponents(e,t,i,n){return this.normal.set(e,t,i),this.constant=n,this}setFromNormalAndCoplanarPoint(e,t){return this.normal.copy(e),this.constant=-t.dot(this.normal),this}setFromCoplanarPoints(e,t,i){let n=Wo.subVectors(i,t).cross(vp.subVectors(e,t)).normalize();return this.setFromNormalAndCoplanarPoint(n,e),this}copy(e){return this.normal.copy(e.normal),this.constant=e.constant,this}normalize(){let e=1/this.normal.length();return this.normal.multiplyScalar(e),this.constant*=e,this}negate(){return this.constant*=-1,this.normal.negate(),this}distanceToPoint(e){return this.normal.dot(e)+this.constant}distanceToSphere(e){return this.distanceToPoint(e.center)-e.radius}projectPoint(e,t){return t.copy(e).addScaledVector(this.normal,-this.distanceToPoint(e))}intersectLine(e,t){let i=e.delta(Wo),n=this.normal.dot(i);if(n===0)return this.distanceToPoint(e.start)===0?t.copy(e.start):null;let r=-(e.start.dot(this.normal)+this.constant)/n;return r<0||r>1?null:t.copy(e.start).addScaledVector(i,r)}intersectsLine(e){let t=this.distanceToPoint(e.start),i=this.distanceToPoint(e.end);return t<0&&i>0||i<0&&t>0}intersectsBox(e){return e.intersectsPlane(this)}intersectsSphere(e){return e.intersectsPlane(this)}coplanarPoint(e){return e.copy(this.normal).multiplyScalar(-this.constant)}applyMatrix4(e,t){let i=t||bp.getNormalMatrix(e),n=this.coplanarPoint(Wo).applyMatrix4(e),r=this.normal.applyMatrix3(i).normalize();return this.constant=-n.dot(r),this}translate(e){return this.constant-=e.dot(this.normal),this}equals(e){return e.normal.equals(this.normal)&&e.constant===this.constant}clone(){return new this.constructor().copy(this)}},Un=new hi,rs=new E,Aa=class{constructor(e=new nn,t=new nn,i=new nn,n=new nn,r=new nn,s=new nn){this.planes=[e,t,i,n,r,s]}set(e,t,i,n,r,s){let o=this.planes;return o[0].copy(e),o[1].copy(t),o[2].copy(i),o[3].copy(n),o[4].copy(r),o[5].copy(s),this}copy(e){let t=this.planes;for(let i=0;i<6;i++)t[i].copy(e.planes[i]);return this}setFromProjectionMatrix(e,t=2e3){let i=this.planes,n=e.elements,r=n[0],s=n[1],o=n[2],l=n[3],c=n[4],h=n[5],u=n[6],d=n[7],p=n[8],f=n[9],x=n[10],m=n[11],v=n[12],g=n[13],b=n[14],y=n[15];if(i[0].setComponents(l-r,d-c,m-p,y-v).normalize(),i[1].setComponents(l+r,d+c,m+p,y+v).normalize(),i[2].setComponents(l+s,d+h,m+f,y+g).normalize(),i[3].setComponents(l-s,d-h,m-f,y-g).normalize(),i[4].setComponents(l-o,d-u,m-x,y-b).normalize(),t===Sa)i[5].setComponents(l+o,d+u,m+x,y+b).normalize();else{if(t!==As)throw new Error("THREE.Frustum.setFromProjectionMatrix(): Invalid coordinate system: "+t);i[5].setComponents(o,u,x,b).normalize()}return this}intersectsObject(e){if(e.boundingSphere!==void 0)e.boundingSphere===null&&e.computeBoundingSphere(),Un.copy(e.boundingSphere).applyMatrix4(e.matrixWorld);else{let t=e.geometry;t.boundingSphere===null&&t.computeBoundingSphere(),Un.copy(t.boundingSphere).applyMatrix4(e.matrixWorld)}return this.intersectsSphere(Un)}intersectsSprite(e){return Un.center.set(0,0,0),Un.radius=.7071067811865476,Un.applyMatrix4(e.matrixWorld),this.intersectsSphere(Un)}intersectsSphere(e){let t=this.planes,i=e.center,n=-e.radius;for(let r=0;r<6;r++)if(t[r].distanceToPoint(i)<n)return!1;return!0}intersectsBox(e){let t=this.planes;for(let i=0;i<6;i++){let n=t[i];if(rs.x=n.normal.x>0?e.max.x:e.min.x,rs.y=n.normal.y>0?e.max.y:e.min.y,rs.z=n.normal.z>0?e.max.z:e.min.z,n.distanceToPoint(rs)<0)return!1}return!0}containsPoint(e){let t=this.planes;for(let i=0;i<6;i++)if(t[i].distanceToPoint(e)<0)return!1;return!0}clone(){return new this.constructor().copy(this)}};function Hu(){let a=null,e=!1,t=null,i=null;function n(r,s){t(r,s),i=a.requestAnimationFrame(n)}return{start:function(){e!==!0&&t!==null&&(i=a.requestAnimationFrame(n),e=!0)},stop:function(){a.cancelAnimationFrame(i),e=!1},setAnimationLoop:function(r){t=r},setContext:function(r){a=r}}}function xp(a){let e=new WeakMap;return{get:function(t){return t.isInterleavedBufferAttribute&&(t=t.data),e.get(t)},remove:function(t){t.isInterleavedBufferAttribute&&(t=t.data);let i=e.get(t);i&&(a.deleteBuffer(i.buffer),e.delete(t))},update:function(t,i){if(t.isInterleavedBufferAttribute&&(t=t.data),t.isGLBufferAttribute){let r=e.get(t);return void((!r||r.version<t.version)&&e.set(t,{buffer:t.buffer,type:t.type,bytesPerElement:t.elementSize,version:t.version}))}let n=e.get(t);if(n===void 0)e.set(t,(function(r,s){let o=r.array,l=r.usage,c=o.byteLength,h=a.createBuffer(),u;if(a.bindBuffer(s,h),a.bufferData(s,o,l),r.onUploadCallback(),o instanceof Float32Array)u=a.FLOAT;else if(o instanceof Uint16Array)u=r.isFloat16BufferAttribute?a.HALF_FLOAT:a.UNSIGNED_SHORT;else if(o instanceof Int16Array)u=a.SHORT;else if(o instanceof Uint32Array)u=a.UNSIGNED_INT;else if(o instanceof Int32Array)u=a.INT;else if(o instanceof Int8Array)u=a.BYTE;else if(o instanceof Uint8Array)u=a.UNSIGNED_BYTE;else{if(!(o instanceof Uint8ClampedArray))throw new Error("THREE.WebGLAttributes: Unsupported buffer data format: "+o);u=a.UNSIGNED_BYTE}return{buffer:h,type:u,bytesPerElement:o.BYTES_PER_ELEMENT,version:r.version,size:c}})(t,i));else if(n.version<t.version){if(n.size!==t.array.byteLength)throw new Error("THREE.WebGLAttributes: The size of the buffer attribute's array buffer does not match the original size. Resizing buffer attributes is not supported.");(function(r,s,o){let l=s.array,c=s.updateRanges;if(a.bindBuffer(o,r),c.length===0)a.bufferSubData(o,0,l);else{c.sort(((u,d)=>u.start-d.start));let h=0;for(let u=1;u<c.length;u++){let d=c[h],p=c[u];p.start<=d.start+d.count+1?d.count=Math.max(d.count,p.start+p.count-d.start):(++h,c[h]=p)}c.length=h+1;for(let u=0,d=c.length;u<d;u++){let p=c[u];a.bufferSubData(o,p.start*l.BYTES_PER_ELEMENT,l,p.start,p.count)}s.clearUpdateRanges()}s.onUploadCallback()})(n.buffer,t,i),n.version=t.version}}}}var bt=class a extends at{constructor(e=1,t=1,i=1,n=1){super(),this.type="PlaneGeometry",this.parameters={width:e,height:t,widthSegments:i,heightSegments:n};let r=e/2,s=t/2,o=Math.floor(i),l=Math.floor(n),c=o+1,h=l+1,u=e/o,d=t/l,p=[],f=[],x=[],m=[];for(let v=0;v<h;v++){let g=v*d-s;for(let b=0;b<c;b++){let y=b*u-r;f.push(y,-g,0),x.push(0,0,1),m.push(b/o),m.push(1-v/l)}}for(let v=0;v<l;v++)for(let g=0;g<o;g++){let b=g+c*v,y=g+c*(v+1),w=g+1+c*(v+1),T=g+1+c*v;p.push(b,y,T),p.push(y,w,T)}this.setIndex(p),this.setAttribute("position",new Ie(f,3)),this.setAttribute("normal",new Ie(x,3)),this.setAttribute("uv",new Ie(m,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.width,e.height,e.widthSegments,e.heightSegments)}},We={alphahash_fragment:`#ifdef USE_ALPHAHASH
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
}`},ye={common:{diffuse:{value:new me(16777215)},opacity:{value:1},map:{value:null},mapTransform:{value:new Ke},alphaMap:{value:null},alphaMapTransform:{value:new Ke},alphaTest:{value:0}},specularmap:{specularMap:{value:null},specularMapTransform:{value:new Ke}},envmap:{envMap:{value:null},envMapRotation:{value:new Ke},flipEnvMap:{value:-1},reflectivity:{value:1},ior:{value:1.5},refractionRatio:{value:.98}},aomap:{aoMap:{value:null},aoMapIntensity:{value:1},aoMapTransform:{value:new Ke}},lightmap:{lightMap:{value:null},lightMapIntensity:{value:1},lightMapTransform:{value:new Ke}},bumpmap:{bumpMap:{value:null},bumpMapTransform:{value:new Ke},bumpScale:{value:1}},normalmap:{normalMap:{value:null},normalMapTransform:{value:new Ke},normalScale:{value:new de(1,1)}},displacementmap:{displacementMap:{value:null},displacementMapTransform:{value:new Ke},displacementScale:{value:1},displacementBias:{value:0}},emissivemap:{emissiveMap:{value:null},emissiveMapTransform:{value:new Ke}},metalnessmap:{metalnessMap:{value:null},metalnessMapTransform:{value:new Ke}},roughnessmap:{roughnessMap:{value:null},roughnessMapTransform:{value:new Ke}},gradientmap:{gradientMap:{value:null}},fog:{fogDensity:{value:25e-5},fogNear:{value:1},fogFar:{value:2e3},fogColor:{value:new me(16777215)}},lights:{ambientLightColor:{value:[]},lightProbe:{value:[]},directionalLights:{value:[],properties:{direction:{},color:{}}},directionalLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{}}},directionalShadowMap:{value:[]},directionalShadowMatrix:{value:[]},spotLights:{value:[],properties:{color:{},position:{},direction:{},distance:{},coneCos:{},penumbraCos:{},decay:{}}},spotLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{}}},spotLightMap:{value:[]},spotShadowMap:{value:[]},spotLightMatrix:{value:[]},pointLights:{value:[],properties:{color:{},position:{},decay:{},distance:{}}},pointLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{},shadowCameraNear:{},shadowCameraFar:{}}},pointShadowMap:{value:[]},pointShadowMatrix:{value:[]},hemisphereLights:{value:[],properties:{direction:{},skyColor:{},groundColor:{}}},rectAreaLights:{value:[],properties:{color:{},position:{},width:{},height:{}}},ltc_1:{value:null},ltc_2:{value:null}},points:{diffuse:{value:new me(16777215)},opacity:{value:1},size:{value:1},scale:{value:1},map:{value:null},alphaMap:{value:null},alphaMapTransform:{value:new Ke},alphaTest:{value:0},uvTransform:{value:new Ke}},sprite:{diffuse:{value:new me(16777215)},opacity:{value:1},center:{value:new de(.5,.5)},rotation:{value:0},map:{value:null},mapTransform:{value:new Ke},alphaMap:{value:null},alphaMapTransform:{value:new Ke},alphaTest:{value:0}}},Oi={basic:{uniforms:ai([ye.common,ye.specularmap,ye.envmap,ye.aomap,ye.lightmap,ye.fog]),vertexShader:We.meshbasic_vert,fragmentShader:We.meshbasic_frag},lambert:{uniforms:ai([ye.common,ye.specularmap,ye.envmap,ye.aomap,ye.lightmap,ye.emissivemap,ye.bumpmap,ye.normalmap,ye.displacementmap,ye.fog,ye.lights,{emissive:{value:new me(0)}}]),vertexShader:We.meshlambert_vert,fragmentShader:We.meshlambert_frag},phong:{uniforms:ai([ye.common,ye.specularmap,ye.envmap,ye.aomap,ye.lightmap,ye.emissivemap,ye.bumpmap,ye.normalmap,ye.displacementmap,ye.fog,ye.lights,{emissive:{value:new me(0)},specular:{value:new me(1118481)},shininess:{value:30}}]),vertexShader:We.meshphong_vert,fragmentShader:We.meshphong_frag},standard:{uniforms:ai([ye.common,ye.envmap,ye.aomap,ye.lightmap,ye.emissivemap,ye.bumpmap,ye.normalmap,ye.displacementmap,ye.roughnessmap,ye.metalnessmap,ye.fog,ye.lights,{emissive:{value:new me(0)},roughness:{value:1},metalness:{value:0},envMapIntensity:{value:1}}]),vertexShader:We.meshphysical_vert,fragmentShader:We.meshphysical_frag},toon:{uniforms:ai([ye.common,ye.aomap,ye.lightmap,ye.emissivemap,ye.bumpmap,ye.normalmap,ye.displacementmap,ye.gradientmap,ye.fog,ye.lights,{emissive:{value:new me(0)}}]),vertexShader:We.meshtoon_vert,fragmentShader:We.meshtoon_frag},matcap:{uniforms:ai([ye.common,ye.bumpmap,ye.normalmap,ye.displacementmap,ye.fog,{matcap:{value:null}}]),vertexShader:We.meshmatcap_vert,fragmentShader:We.meshmatcap_frag},points:{uniforms:ai([ye.points,ye.fog]),vertexShader:We.points_vert,fragmentShader:We.points_frag},dashed:{uniforms:ai([ye.common,ye.fog,{scale:{value:1},dashSize:{value:1},totalSize:{value:2}}]),vertexShader:We.linedashed_vert,fragmentShader:We.linedashed_frag},depth:{uniforms:ai([ye.common,ye.displacementmap]),vertexShader:We.depth_vert,fragmentShader:We.depth_frag},normal:{uniforms:ai([ye.common,ye.bumpmap,ye.normalmap,ye.displacementmap,{opacity:{value:1}}]),vertexShader:We.meshnormal_vert,fragmentShader:We.meshnormal_frag},sprite:{uniforms:ai([ye.sprite,ye.fog]),vertexShader:We.sprite_vert,fragmentShader:We.sprite_frag},background:{uniforms:{uvTransform:{value:new Ke},t2D:{value:null},backgroundIntensity:{value:1}},vertexShader:We.background_vert,fragmentShader:We.background_frag},backgroundCube:{uniforms:{envMap:{value:null},flipEnvMap:{value:-1},backgroundBlurriness:{value:0},backgroundIntensity:{value:1},backgroundRotation:{value:new Ke}},vertexShader:We.backgroundCube_vert,fragmentShader:We.backgroundCube_frag},cube:{uniforms:{tCube:{value:null},tFlip:{value:-1},opacity:{value:1}},vertexShader:We.cube_vert,fragmentShader:We.cube_frag},equirect:{uniforms:{tEquirect:{value:null}},vertexShader:We.equirect_vert,fragmentShader:We.equirect_frag},distanceRGBA:{uniforms:ai([ye.common,ye.displacementmap,{referencePosition:{value:new E},nearDistance:{value:1},farDistance:{value:1e3}}]),vertexShader:We.distanceRGBA_vert,fragmentShader:We.distanceRGBA_frag},shadow:{uniforms:ai([ye.lights,ye.fog,{color:{value:new me(0)},opacity:{value:1}}]),vertexShader:We.shadow_vert,fragmentShader:We.shadow_frag}};Oi.physical={uniforms:ai([Oi.standard.uniforms,{clearcoat:{value:0},clearcoatMap:{value:null},clearcoatMapTransform:{value:new Ke},clearcoatNormalMap:{value:null},clearcoatNormalMapTransform:{value:new Ke},clearcoatNormalScale:{value:new de(1,1)},clearcoatRoughness:{value:0},clearcoatRoughnessMap:{value:null},clearcoatRoughnessMapTransform:{value:new Ke},dispersion:{value:0},iridescence:{value:0},iridescenceMap:{value:null},iridescenceMapTransform:{value:new Ke},iridescenceIOR:{value:1.3},iridescenceThicknessMinimum:{value:100},iridescenceThicknessMaximum:{value:400},iridescenceThicknessMap:{value:null},iridescenceThicknessMapTransform:{value:new Ke},sheen:{value:0},sheenColor:{value:new me(0)},sheenColorMap:{value:null},sheenColorMapTransform:{value:new Ke},sheenRoughness:{value:1},sheenRoughnessMap:{value:null},sheenRoughnessMapTransform:{value:new Ke},transmission:{value:0},transmissionMap:{value:null},transmissionMapTransform:{value:new Ke},transmissionSamplerSize:{value:new de},transmissionSamplerMap:{value:null},thickness:{value:0},thicknessMap:{value:null},thicknessMapTransform:{value:new Ke},attenuationDistance:{value:0},attenuationColor:{value:new me(0)},specularColor:{value:new me(1,1,1)},specularColorMap:{value:null},specularColorMapTransform:{value:new Ke},specularIntensity:{value:1},specularIntensityMap:{value:null},specularIntensityMapTransform:{value:new Ke},anisotropyVector:{value:new de},anisotropyMap:{value:null},anisotropyMapTransform:{value:new Ke}}]),vertexShader:We.meshphysical_vert,fragmentShader:We.meshphysical_frag};var ss={r:0,b:0,g:0},Nn=new ui,yp=new je;function _p(a,e,t,i,n,r,s){let o=new me(0),l,c,h=r===!0?0:1,u=null,d=0,p=null;function f(m){let v=m.isScene===!0?m.background:null;return v&&v.isTexture&&(v=(m.backgroundBlurriness>0?t:e).get(v)),v}function x(m,v){m.getRGB(ss,Vu(a)),i.buffers.color.setClear(ss.r,ss.g,ss.b,v,s)}return{getClearColor:function(){return o},setClearColor:function(m,v=1){o.set(m),h=v,x(o,h)},getClearAlpha:function(){return h},setClearAlpha:function(m){h=m,x(o,h)},render:function(m){let v=!1,g=f(m);g===null?x(o,h):g&&g.isColor&&(x(g,1),v=!0);let b=a.xr.getEnvironmentBlendMode();b==="additive"?i.buffers.color.setClear(0,0,0,1,s):b==="alpha-blend"&&i.buffers.color.setClear(0,0,0,0,s),(a.autoClear||v)&&(i.buffers.depth.setTest(!0),i.buffers.depth.setMask(!0),i.buffers.color.setMask(!0),a.clear(a.autoClearColor,a.autoClearDepth,a.autoClearStencil))},addToRenderList:function(m,v){let g=f(v);g&&(g.isCubeTexture||g.mapping===io)?(c===void 0&&(c=new Ne(new mt(1,1,1),new Jt({name:"BackgroundCubeMaterial",uniforms:Ea(Oi.backgroundCube.uniforms),vertexShader:Oi.backgroundCube.vertexShader,fragmentShader:Oi.backgroundCube.fragmentShader,side:1,depthTest:!1,depthWrite:!1,fog:!1})),c.geometry.deleteAttribute("normal"),c.geometry.deleteAttribute("uv"),c.onBeforeRender=function(b,y,w){this.matrixWorld.copyPosition(w.matrixWorld)},Object.defineProperty(c.material,"envMap",{get:function(){return this.uniforms.envMap.value}}),n.update(c)),Nn.copy(v.backgroundRotation),Nn.x*=-1,Nn.y*=-1,Nn.z*=-1,g.isCubeTexture&&g.isRenderTargetTexture===!1&&(Nn.y*=-1,Nn.z*=-1),c.material.uniforms.envMap.value=g,c.material.uniforms.flipEnvMap.value=g.isCubeTexture&&g.isRenderTargetTexture===!1?-1:1,c.material.uniforms.backgroundBlurriness.value=v.backgroundBlurriness,c.material.uniforms.backgroundIntensity.value=v.backgroundIntensity,c.material.uniforms.backgroundRotation.value.setFromMatrix4(yp.makeRotationFromEuler(Nn)),c.material.toneMapped=rt.getTransfer(g.colorSpace)!==ft,u===g&&d===g.version&&p===a.toneMapping||(c.material.needsUpdate=!0,u=g,d=g.version,p=a.toneMapping),c.layers.enableAll(),m.unshift(c,c.geometry,c.material,0,0,null)):g&&g.isTexture&&(l===void 0&&(l=new Ne(new bt(2,2),new Jt({name:"BackgroundMaterial",uniforms:Ea(Oi.background.uniforms),vertexShader:Oi.background.vertexShader,fragmentShader:Oi.background.fragmentShader,side:0,depthTest:!1,depthWrite:!1,fog:!1})),l.geometry.deleteAttribute("normal"),Object.defineProperty(l.material,"map",{get:function(){return this.uniforms.t2D.value}}),n.update(l)),l.material.uniforms.t2D.value=g,l.material.uniforms.backgroundIntensity.value=v.backgroundIntensity,l.material.toneMapped=rt.getTransfer(g.colorSpace)!==ft,g.matrixAutoUpdate===!0&&g.updateMatrix(),l.material.uniforms.uvTransform.value.copy(g.matrix),u===g&&d===g.version&&p===a.toneMapping||(l.material.needsUpdate=!0,u=g,d=g.version,p=a.toneMapping),l.layers.enableAll(),m.unshift(l,l.geometry,l.material,0,0,null))}}}function Mp(a,e){let t=a.getParameter(a.MAX_VERTEX_ATTRIBS),i={},n=c(null),r=n,s=!1;function o(v){return a.bindVertexArray(v)}function l(v){return a.deleteVertexArray(v)}function c(v){let g=[],b=[],y=[];for(let w=0;w<t;w++)g[w]=0,b[w]=0,y[w]=0;return{geometry:null,program:null,wireframe:!1,newAttributes:g,enabledAttributes:b,attributeDivisors:y,object:v,attributes:{},index:null}}function h(){let v=r.newAttributes;for(let g=0,b=v.length;g<b;g++)v[g]=0}function u(v){d(v,0)}function d(v,g){let b=r.newAttributes,y=r.enabledAttributes,w=r.attributeDivisors;b[v]=1,y[v]===0&&(a.enableVertexAttribArray(v),y[v]=1),w[v]!==g&&(a.vertexAttribDivisor(v,g),w[v]=g)}function p(){let v=r.newAttributes,g=r.enabledAttributes;for(let b=0,y=g.length;b<y;b++)g[b]!==v[b]&&(a.disableVertexAttribArray(b),g[b]=0)}function f(v,g,b,y,w,T,I){I===!0?a.vertexAttribIPointer(v,g,b,w,T):a.vertexAttribPointer(v,g,b,y,w,T)}function x(){m(),s=!0,r!==n&&(r=n,o(r.object))}function m(){n.geometry=null,n.program=null,n.wireframe=!1}return{setup:function(v,g,b,y,w){let T=!1,I=(function(D,N,F){let H=F.wireframe===!0,V=i[D.id];V===void 0&&(V={},i[D.id]=V);let K=V[N.id];K===void 0&&(K={},V[N.id]=K);let q=K[H];return q===void 0&&(q=c(a.createVertexArray()),K[H]=q),q})(y,b,g);r!==I&&(r=I,o(r.object)),T=(function(D,N,F,H){let V=r.attributes,K=N.attributes,q=0,se=F.getAttributes();for(let ne in se)if(se[ne].location>=0){let ue=V[ne],pe=K[ne];if(pe===void 0&&(ne==="instanceMatrix"&&D.instanceMatrix&&(pe=D.instanceMatrix),ne==="instanceColor"&&D.instanceColor&&(pe=D.instanceColor)),ue===void 0||ue.attribute!==pe||pe&&ue.data!==pe.data)return!0;q++}return r.attributesNum!==q||r.index!==H})(v,y,b,w),T&&(function(D,N,F,H){let V={},K=N.attributes,q=0,se=F.getAttributes();for(let ne in se)if(se[ne].location>=0){let ue=K[ne];ue===void 0&&(ne==="instanceMatrix"&&D.instanceMatrix&&(ue=D.instanceMatrix),ne==="instanceColor"&&D.instanceColor&&(ue=D.instanceColor));let pe={};pe.attribute=ue,ue&&ue.data&&(pe.data=ue.data),V[ne]=pe,q++}r.attributes=V,r.attributesNum=q,r.index=H})(v,y,b,w),w!==null&&e.update(w,a.ELEMENT_ARRAY_BUFFER),(T||s)&&(s=!1,(function(D,N,F,H){h();let V=H.attributes,K=F.getAttributes(),q=N.defaultAttributeValues;for(let se in K){let ne=K[se];if(ne.location>=0){let ue=V[se];if(ue===void 0&&(se==="instanceMatrix"&&D.instanceMatrix&&(ue=D.instanceMatrix),se==="instanceColor"&&D.instanceColor&&(ue=D.instanceColor)),ue!==void 0){let pe=ue.normalized,oe=ue.itemSize,Pe=e.get(ue);if(Pe===void 0)continue;let re=Pe.buffer,G=Pe.type,Q=Pe.bytesPerElement,ee=G===a.INT||G===a.UNSIGNED_INT||ue.gpuType===kc;if(ue.isInterleavedBufferAttribute){let ie=ue.data,_=ie.stride,M=ue.offset;if(ie.isInstancedInterleavedBuffer){for(let C=0;C<ne.locationSize;C++)d(ne.location+C,ie.meshPerAttribute);D.isInstancedMesh!==!0&&H._maxInstanceCount===void 0&&(H._maxInstanceCount=ie.meshPerAttribute*ie.count)}else for(let C=0;C<ne.locationSize;C++)u(ne.location+C);a.bindBuffer(a.ARRAY_BUFFER,re);for(let C=0;C<ne.locationSize;C++)f(ne.location+C,oe/ne.locationSize,G,pe,_*Q,(M+oe/ne.locationSize*C)*Q,ee)}else{if(ue.isInstancedBufferAttribute){for(let ie=0;ie<ne.locationSize;ie++)d(ne.location+ie,ue.meshPerAttribute);D.isInstancedMesh!==!0&&H._maxInstanceCount===void 0&&(H._maxInstanceCount=ue.meshPerAttribute*ue.count)}else for(let ie=0;ie<ne.locationSize;ie++)u(ne.location+ie);a.bindBuffer(a.ARRAY_BUFFER,re);for(let ie=0;ie<ne.locationSize;ie++)f(ne.location+ie,oe/ne.locationSize,G,pe,oe*Q,oe/ne.locationSize*ie*Q,ee)}}else if(q!==void 0){let pe=q[se];if(pe!==void 0)switch(pe.length){case 2:a.vertexAttrib2fv(ne.location,pe);break;case 3:a.vertexAttrib3fv(ne.location,pe);break;case 4:a.vertexAttrib4fv(ne.location,pe);break;default:a.vertexAttrib1fv(ne.location,pe)}}}}p()})(v,g,b,y),w!==null&&a.bindBuffer(a.ELEMENT_ARRAY_BUFFER,e.get(w).buffer))},reset:x,resetDefaultState:m,dispose:function(){x();for(let v in i){let g=i[v];for(let b in g){let y=g[b];for(let w in y)l(y[w].object),delete y[w];delete g[b]}delete i[v]}},releaseStatesOfGeometry:function(v){if(i[v.id]===void 0)return;let g=i[v.id];for(let b in g){let y=g[b];for(let w in y)l(y[w].object),delete y[w];delete g[b]}delete i[v.id]},releaseStatesOfProgram:function(v){for(let g in i){let b=i[g];if(b[v.id]===void 0)continue;let y=b[v.id];for(let w in y)l(y[w].object),delete y[w];delete b[v.id]}},initAttributes:h,enableAttribute:u,disableUnusedAttributes:p}}function Sp(a,e,t){let i;function n(r,s,o){o!==0&&(a.drawArraysInstanced(i,r,s,o),t.update(s,i,o))}this.setMode=function(r){i=r},this.render=function(r,s){a.drawArrays(i,r,s),t.update(s,i,1)},this.renderInstances=n,this.renderMultiDraw=function(r,s,o){if(o===0)return;e.get("WEBGL_multi_draw").multiDrawArraysWEBGL(i,r,0,s,0,o);let l=0;for(let c=0;c<o;c++)l+=s[c];t.update(l,i,1)},this.renderMultiDrawInstances=function(r,s,o,l){if(o===0)return;let c=e.get("WEBGL_multi_draw");if(c===null)for(let h=0;h<r.length;h++)n(r[h],s[h],l[h]);else{c.multiDrawArraysInstancedWEBGL(i,r,0,s,0,l,0,o);let h=0;for(let u=0;u<o;u++)h+=s[u]*l[u];t.update(h,i,1)}}}function wp(a,e,t,i){let n;function r(d){if(d==="highp"){if(a.getShaderPrecisionFormat(a.VERTEX_SHADER,a.HIGH_FLOAT).precision>0&&a.getShaderPrecisionFormat(a.FRAGMENT_SHADER,a.HIGH_FLOAT).precision>0)return"highp";d="mediump"}return d==="mediump"&&a.getShaderPrecisionFormat(a.VERTEX_SHADER,a.MEDIUM_FLOAT).precision>0&&a.getShaderPrecisionFormat(a.FRAGMENT_SHADER,a.MEDIUM_FLOAT).precision>0?"mediump":"lowp"}let s=t.precision!==void 0?t.precision:"highp",o=r(s);o!==s&&(console.warn("THREE.WebGLRenderer:",s,"not supported, using",o,"instead."),s=o);let l=t.logarithmicDepthBuffer===!0,c=t.reverseDepthBuffer===!0&&e.has("EXT_clip_control"),h=a.getParameter(a.MAX_TEXTURE_IMAGE_UNITS),u=a.getParameter(a.MAX_VERTEX_TEXTURE_IMAGE_UNITS);return{isWebGL2:!0,getMaxAnisotropy:function(){if(n!==void 0)return n;if(e.has("EXT_texture_filter_anisotropic")===!0){let d=e.get("EXT_texture_filter_anisotropic");n=a.getParameter(d.MAX_TEXTURE_MAX_ANISOTROPY_EXT)}else n=0;return n},getMaxPrecision:r,textureFormatReadable:function(d){return d===Bi||i.convert(d)===a.getParameter(a.IMPLEMENTATION_COLOR_READ_FORMAT)},textureTypeReadable:function(d){let p=d===Yn&&(e.has("EXT_color_buffer_half_float")||e.has("EXT_color_buffer_float"));return!(d!==yn&&i.convert(d)!==a.getParameter(a.IMPLEMENTATION_COLOR_READ_TYPE)&&d!==Fi&&!p)},precision:s,logarithmicDepthBuffer:l,reverseDepthBuffer:c,maxTextures:h,maxVertexTextures:u,maxTextureSize:a.getParameter(a.MAX_TEXTURE_SIZE),maxCubemapSize:a.getParameter(a.MAX_CUBE_MAP_TEXTURE_SIZE),maxAttributes:a.getParameter(a.MAX_VERTEX_ATTRIBS),maxVertexUniforms:a.getParameter(a.MAX_VERTEX_UNIFORM_VECTORS),maxVaryings:a.getParameter(a.MAX_VARYING_VECTORS),maxFragmentUniforms:a.getParameter(a.MAX_FRAGMENT_UNIFORM_VECTORS),vertexTextures:u>0,maxSamples:a.getParameter(a.MAX_SAMPLES)}}function Tp(a){let e=this,t=null,i=0,n=!1,r=!1,s=new nn,o=new Ke,l={value:null,needsUpdate:!1};function c(h,u,d,p){let f=h!==null?h.length:0,x=null;if(f!==0){if(x=l.value,p!==!0||x===null){let m=d+4*f,v=u.matrixWorldInverse;o.getNormalMatrix(v),(x===null||x.length<m)&&(x=new Float32Array(m));for(let g=0,b=d;g!==f;++g,b+=4)s.copy(h[g]).applyMatrix4(v,o),s.normal.toArray(x,b),x[b+3]=s.constant}l.value=x,l.needsUpdate=!0}return e.numPlanes=f,e.numIntersection=0,x}this.uniform=l,this.numPlanes=0,this.numIntersection=0,this.init=function(h,u){let d=h.length!==0||u||i!==0||n;return n=u,i=h.length,d},this.beginShadows=function(){r=!0,c(null)},this.endShadows=function(){r=!1},this.setGlobalState=function(h,u){t=c(h,u,0)},this.setState=function(h,u,d){let p=h.clippingPlanes,f=h.clipIntersection,x=h.clipShadows,m=a.get(h);if(!n||p===null||p.length===0||r&&!x)r?c(null):(function(){l.value!==t&&(l.value=t,l.needsUpdate=i>0),e.numPlanes=i,e.numIntersection=0})();else{let v=r?0:i,g=4*v,b=m.clippingState||null;l.value=b,b=c(p,u,g,d);for(let y=0;y!==g;++y)b[y]=t[y];m.clippingState=b,this.numIntersection=f?this.numPlanes:0,this.numPlanes+=v}}}function Ep(a){let e=new WeakMap;function t(n,r){return r===ll?n.mapping=xa:r===cl&&(n.mapping=ya),n}function i(n){let r=n.target;r.removeEventListener("dispose",i);let s=e.get(r);s!==void 0&&(e.delete(r),s.dispose())}return{get:function(n){if(n&&n.isTexture){let r=n.mapping;if(r===ll||r===cl){if(e.has(n))return t(e.get(n).texture,n.mapping);{let s=n.image;if(s&&s.height>0){let o=new ql(s.height);return o.fromEquirectangularTexture(a,n),e.set(n,o),n.addEventListener("dispose",i),t(o.texture,n.mapping)}return null}}}return n},dispose:function(){e=new WeakMap}}}var Ra=class extends dr{constructor(e=-1,t=1,i=1,n=-1,r=.1,s=2e3){super(),this.isOrthographicCamera=!0,this.type="OrthographicCamera",this.zoom=1,this.view=null,this.left=e,this.right=t,this.top=i,this.bottom=n,this.near=r,this.far=s,this.updateProjectionMatrix()}copy(e,t){return super.copy(e,t),this.left=e.left,this.right=e.right,this.top=e.top,this.bottom=e.bottom,this.near=e.near,this.far=e.far,this.zoom=e.zoom,this.view=e.view===null?null:Object.assign({},e.view),this}setViewOffset(e,t,i,n,r,s){this.view===null&&(this.view={enabled:!0,fullWidth:1,fullHeight:1,offsetX:0,offsetY:0,width:1,height:1}),this.view.enabled=!0,this.view.fullWidth=e,this.view.fullHeight=t,this.view.offsetX=i,this.view.offsetY=n,this.view.width=r,this.view.height=s,this.updateProjectionMatrix()}clearViewOffset(){this.view!==null&&(this.view.enabled=!1),this.updateProjectionMatrix()}updateProjectionMatrix(){let e=(this.right-this.left)/(2*this.zoom),t=(this.top-this.bottom)/(2*this.zoom),i=(this.right+this.left)/2,n=(this.top+this.bottom)/2,r=i-e,s=i+e,o=n+t,l=n-t;if(this.view!==null&&this.view.enabled){let c=(this.right-this.left)/this.view.fullWidth/this.zoom,h=(this.top-this.bottom)/this.view.fullHeight/this.zoom;r+=c*this.view.offsetX,s=r+c*this.view.width,o-=h*this.view.offsetY,l=o-h*this.view.height}this.projectionMatrix.makeOrthographic(r,s,o,l,this.near,this.far,this.coordinateSystem),this.projectionMatrixInverse.copy(this.projectionMatrix).invert()}toJSON(e){let t=super.toJSON(e);return t.object.zoom=this.zoom,t.object.left=this.left,t.object.right=this.right,t.object.top=this.top,t.object.bottom=this.bottom,t.object.near=this.near,t.object.far=this.far,this.view!==null&&(t.object.view=Object.assign({},this.view)),t}},Oh=[.125,.215,.35,.446,.526,.582],Za=20,jo=new Ra,Fh=new me,Xo=null,Ko=0,Yo=0,Jo=!1,On=(1+Math.sqrt(5))/2,ua=1/On,Bh=[new E(-On,ua,0),new E(On,ua,0),new E(-ua,0,On),new E(ua,0,On),new E(0,On,-ua),new E(0,On,ua),new E(-1,1,-1),new E(1,1,-1),new E(-1,1,1),new E(1,1,1)],Mn=class{constructor(e){this._renderer=e,this._pingPongRenderTarget=null,this._lodMax=0,this._cubeSize=0,this._lodPlanes=[],this._sizeLods=[],this._sigmas=[],this._blurMaterial=null,this._cubemapMaterial=null,this._equirectMaterial=null,this._compileMaterial(this._blurMaterial)}fromScene(e,t=0,i=.1,n=100){Xo=this._renderer.getRenderTarget(),Ko=this._renderer.getActiveCubeFace(),Yo=this._renderer.getActiveMipmapLevel(),Jo=this._renderer.xr.enabled,this._renderer.xr.enabled=!1,this._setSize(256);let r=this._allocateTargets();return r.depthBuffer=!0,this._sceneToCubeUV(e,i,n,r),t>0&&this._blur(r,0,0,t),this._applyPMREM(r),this._cleanup(r),r}fromEquirectangular(e,t=null){return this._fromTexture(e,t)}fromCubemap(e,t=null){return this._fromTexture(e,t)}compileCubemapShader(){this._cubemapMaterial===null&&(this._cubemapMaterial=Hh(),this._compileMaterial(this._cubemapMaterial))}compileEquirectangularShader(){this._equirectMaterial===null&&(this._equirectMaterial=Vh(),this._compileMaterial(this._equirectMaterial))}dispose(){this._dispose(),this._cubemapMaterial!==null&&this._cubemapMaterial.dispose(),this._equirectMaterial!==null&&this._equirectMaterial.dispose()}_setSize(e){this._lodMax=Math.floor(Math.log2(e)),this._cubeSize=Math.pow(2,this._lodMax)}_dispose(){this._blurMaterial!==null&&this._blurMaterial.dispose(),this._pingPongRenderTarget!==null&&this._pingPongRenderTarget.dispose();for(let e=0;e<this._lodPlanes.length;e++)this._lodPlanes[e].dispose()}_cleanup(e){this._renderer.setRenderTarget(Xo,Ko,Yo),this._renderer.xr.enabled=Jo,e.scissorTest=!1,os(e,0,0,e.width,e.height)}_fromTexture(e,t){e.mapping===xa||e.mapping===ya?this._setSize(e.image.length===0?16:e.image[0].width||e.image[0].image.width):this._setSize(e.image.width/4),Xo=this._renderer.getRenderTarget(),Ko=this._renderer.getActiveCubeFace(),Yo=this._renderer.getActiveMipmapLevel(),Jo=this._renderer.xr.enabled,this._renderer.xr.enabled=!1;let i=t||this._allocateTargets();return this._textureToCubeUV(e,i),this._applyPMREM(i),this._cleanup(i),i}_allocateTargets(){let e=3*Math.max(this._cubeSize,112),t=4*this._cubeSize,i={magFilter:Ri,minFilter:Ri,generateMipmaps:!1,type:Yn,format:Bi,colorSpace:Da,depthBuffer:!1},n=Gh(e,t,i);if(this._pingPongRenderTarget===null||this._pingPongRenderTarget.width!==e||this._pingPongRenderTarget.height!==t){this._pingPongRenderTarget!==null&&this._dispose(),this._pingPongRenderTarget=Gh(e,t,i);let{_lodMax:r}=this;({sizeLods:this._sizeLods,lodPlanes:this._lodPlanes,sigmas:this._sigmas}=(function(s){let o=[],l=[],c=[],h=s,u=s-4+1+Oh.length;for(let d=0;d<u;d++){let p=Math.pow(2,h);l.push(p);let f=1/p;d>s-4?f=Oh[d-s+4-1]:d===0&&(f=0),c.push(f);let x=1/(p-2),m=-x,v=1+x,g=[m,m,v,m,v,v,m,m,v,v,m,v],b=6,y=6,w=3,T=2,I=1,D=new Float32Array(w*y*b),N=new Float32Array(T*y*b),F=new Float32Array(I*y*b);for(let V=0;V<b;V++){let K=V%3*2/3-1,q=V>2?0:-1,se=[K,q,0,K+2/3,q,0,K+2/3,q+1,0,K,q,0,K+2/3,q+1,0,K,q+1,0];D.set(se,w*y*V),N.set(g,T*y*V);let ne=[V,V,V,V,V,V];F.set(ne,I*y*V)}let H=new at;H.setAttribute("position",new Tt(D,w)),H.setAttribute("uv",new Tt(N,T)),H.setAttribute("faceIndex",new Tt(F,I)),o.push(H),h>4&&h--}return{lodPlanes:o,sizeLods:l,sigmas:c}})(r)),this._blurMaterial=(function(s,o,l){let c=new Float32Array(Za),h=new E(0,1,0);return new Jt({name:"SphericalGaussianBlur",defines:{n:Za,CUBEUV_TEXEL_WIDTH:1/o,CUBEUV_TEXEL_HEIGHT:1/l,CUBEUV_MAX_MIP:`${s}.0`},uniforms:{envMap:{value:null},samples:{value:1},weights:{value:c},latitudinal:{value:!1},dTheta:{value:0},mipInt:{value:0},poleAxis:{value:h}},vertexShader:Bc(),fragmentShader:`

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
		`,blending:0,depthTest:!1,depthWrite:!1})})(r,e,t)}return n}_compileMaterial(e){let t=new Ne(this._lodPlanes[0],e);this._renderer.compile(t,jo)}_sceneToCubeUV(e,t,i,n){let r=new Yt(90,1,t,i),s=[1,-1,1,1,1,1],o=[1,1,1,-1,-1,-1],l=this._renderer,c=l.autoClear,h=l.toneMapping;l.getClearColor(Fh),l.toneMapping=0,l.autoClear=!1;let u=new vt({name:"PMREM.Background",side:1,depthWrite:!1,depthTest:!1}),d=new Ne(new mt,u),p=!1,f=e.background;f?f.isColor&&(u.color.copy(f),e.background=null,p=!0):(u.color.copy(Fh),p=!0);for(let x=0;x<6;x++){let m=x%3;m===0?(r.up.set(0,s[x],0),r.lookAt(o[x],0,0)):m===1?(r.up.set(0,0,s[x]),r.lookAt(0,o[x],0)):(r.up.set(0,s[x],0),r.lookAt(0,0,o[x]));let v=this._cubeSize;os(n,m*v,x>2?v:0,v,v),l.setRenderTarget(n),p&&l.render(d,r),l.render(e,r)}d.geometry.dispose(),d.material.dispose(),l.toneMapping=h,l.autoClear=c,e.background=f}_textureToCubeUV(e,t){let i=this._renderer,n=e.mapping===xa||e.mapping===ya;n?(this._cubemapMaterial===null&&(this._cubemapMaterial=Hh()),this._cubemapMaterial.uniforms.flipEnvMap.value=e.isRenderTargetTexture===!1?-1:1):this._equirectMaterial===null&&(this._equirectMaterial=Vh());let r=n?this._cubemapMaterial:this._equirectMaterial,s=new Ne(this._lodPlanes[0],r);r.uniforms.envMap.value=e;let o=this._cubeSize;os(t,0,0,3*o,2*o),i.setRenderTarget(t),i.render(s,jo)}_applyPMREM(e){let t=this._renderer,i=t.autoClear;t.autoClear=!1;let n=this._lodPlanes.length;for(let r=1;r<n;r++){let s=Math.sqrt(this._sigmas[r]*this._sigmas[r]-this._sigmas[r-1]*this._sigmas[r-1]),o=Bh[(n-r-1)%Bh.length];this._blur(e,r-1,r,s,o)}t.autoClear=i}_blur(e,t,i,n,r){let s=this._pingPongRenderTarget;this._halfBlur(e,s,t,i,n,"latitudinal",r),this._halfBlur(s,e,i,i,n,"longitudinal",r)}_halfBlur(e,t,i,n,r,s,o){let l=this._renderer,c=this._blurMaterial;s!=="latitudinal"&&s!=="longitudinal"&&console.error("blur direction must be either latitudinal or longitudinal!");let h=new Ne(this._lodPlanes[n],c),u=c.uniforms,d=this._sizeLods[i]-1,p=isFinite(r)?Math.PI/(2*d):2*Math.PI/39,f=r/p,x=isFinite(r)?1+Math.floor(3*f):Za;x>Za&&console.warn(`sigmaRadians, ${r}, is too large and will clip, as it requested ${x} samples when the maximum is set to 20`);let m=[],v=0;for(let y=0;y<Za;++y){let w=y/f,T=Math.exp(-w*w/2);m.push(T),y===0?v+=T:y<x&&(v+=2*T)}for(let y=0;y<m.length;y++)m[y]=m[y]/v;u.envMap.value=e.texture,u.samples.value=x,u.weights.value=m,u.latitudinal.value=s==="latitudinal",o&&(u.poleAxis.value=o);let{_lodMax:g}=this;u.dTheta.value=p,u.mipInt.value=g-i;let b=this._sizeLods[n];os(t,3*b*(n>g-4?n-g+4:0),4*(this._cubeSize-b),3*b,2*b),l.setRenderTarget(t),l.render(h,jo)}};function Gh(a,e,t){let i=new Li(a,e,t);return i.texture.mapping=io,i.texture.name="PMREM.cubeUv",i.scissorTest=!0,i}function os(a,e,t,i,n){a.viewport.set(e,t,i,n),a.scissor.set(e,t,i,n)}function Vh(){return new Jt({name:"EquirectangularToCubeUV",uniforms:{envMap:{value:null}},vertexShader:Bc(),fragmentShader:`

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
		`,blending:0,depthTest:!1,depthWrite:!1})}function Hh(){return new Jt({name:"CubemapToCubeUV",uniforms:{envMap:{value:null},flipEnvMap:{value:-1}},vertexShader:Bc(),fragmentShader:`

			precision mediump float;
			precision mediump int;

			uniform float flipEnvMap;

			varying vec3 vOutputDirection;

			uniform samplerCube envMap;

			void main() {

				gl_FragColor = textureCube( envMap, vec3( flipEnvMap * vOutputDirection.x, vOutputDirection.yz ) );

			}
		`,blending:0,depthTest:!1,depthWrite:!1})}function Bc(){return`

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
	`}function Ap(a){let e=new WeakMap,t=null;function i(n){let r=n.target;r.removeEventListener("dispose",i);let s=e.get(r);s!==void 0&&(e.delete(r),s.dispose())}return{get:function(n){if(n&&n.isTexture){let r=n.mapping,s=r===ll||r===cl,o=r===xa||r===ya;if(s||o){let l=e.get(n),c=l!==void 0?l.texture.pmremVersion:0;if(n.isRenderTargetTexture&&n.pmremVersion!==c)return t===null&&(t=new Mn(a)),l=s?t.fromEquirectangular(n,l):t.fromCubemap(n,l),l.texture.pmremVersion=n.pmremVersion,e.set(n,l),l.texture;if(l!==void 0)return l.texture;{let h=n.image;return s&&h&&h.height>0||o&&h&&(function(u){let d=0,p=6;for(let f=0;f<p;f++)u[f]!==void 0&&d++;return d===p})(h)?(t===null&&(t=new Mn(a)),l=s?t.fromEquirectangular(n):t.fromCubemap(n),l.texture.pmremVersion=n.pmremVersion,e.set(n,l),n.addEventListener("dispose",i),l.texture):null}}}return n},dispose:function(){e=new WeakMap,t!==null&&(t.dispose(),t=null)}}}function Rp(a){let e={};function t(i){if(e[i]!==void 0)return e[i];let n;switch(i){case"WEBGL_depth_texture":n=a.getExtension("WEBGL_depth_texture")||a.getExtension("MOZ_WEBGL_depth_texture")||a.getExtension("WEBKIT_WEBGL_depth_texture");break;case"EXT_texture_filter_anisotropic":n=a.getExtension("EXT_texture_filter_anisotropic")||a.getExtension("MOZ_EXT_texture_filter_anisotropic")||a.getExtension("WEBKIT_EXT_texture_filter_anisotropic");break;case"WEBGL_compressed_texture_s3tc":n=a.getExtension("WEBGL_compressed_texture_s3tc")||a.getExtension("MOZ_WEBGL_compressed_texture_s3tc")||a.getExtension("WEBKIT_WEBGL_compressed_texture_s3tc");break;case"WEBGL_compressed_texture_pvrtc":n=a.getExtension("WEBGL_compressed_texture_pvrtc")||a.getExtension("WEBKIT_WEBGL_compressed_texture_pvrtc");break;default:n=a.getExtension(i)}return e[i]=n,n}return{has:function(i){return t(i)!==null},init:function(){t("EXT_color_buffer_float"),t("WEBGL_clip_cull_distance"),t("OES_texture_float_linear"),t("EXT_color_buffer_half_float"),t("WEBGL_multisampled_render_to_texture"),t("WEBGL_render_shared_exponent")},get:function(i){let n=t(i);return n===null&&nr("THREE.WebGLRenderer: "+i+" extension not supported."),n}}}function Cp(a,e,t,i){let n={},r=new WeakMap;function s(l){let c=l.target;c.index!==null&&e.remove(c.index);for(let u in c.attributes)e.remove(c.attributes[u]);for(let u in c.morphAttributes){let d=c.morphAttributes[u];for(let p=0,f=d.length;p<f;p++)e.remove(d[p])}c.removeEventListener("dispose",s),delete n[c.id];let h=r.get(c);h&&(e.remove(h),r.delete(c)),i.releaseStatesOfGeometry(c),c.isInstancedBufferGeometry===!0&&delete c._maxInstanceCount,t.memory.geometries--}function o(l){let c=[],h=l.index,u=l.attributes.position,d=0;if(h!==null){let x=h.array;d=h.version;for(let m=0,v=x.length;m<v;m+=3){let g=x[m+0],b=x[m+1],y=x[m+2];c.push(g,b,b,y,y,g)}}else{if(u===void 0)return;{let x=u.array;d=u.version;for(let m=0,v=x.length/3-1;m<v;m+=3){let g=m+0,b=m+1,y=m+2;c.push(g,b,b,y,y,g)}}}let p=new(Bu(c)?Is:Ls)(c,1);p.version=d;let f=r.get(l);f&&e.remove(f),r.set(l,p)}return{get:function(l,c){return n[c.id]===!0||(c.addEventListener("dispose",s),n[c.id]=!0,t.memory.geometries++),c},update:function(l){let c=l.attributes;for(let u in c)e.update(c[u],a.ARRAY_BUFFER);let h=l.morphAttributes;for(let u in h){let d=h[u];for(let p=0,f=d.length;p<f;p++)e.update(d[p],a.ARRAY_BUFFER)}},getWireframeAttribute:function(l){let c=r.get(l);if(c){let h=l.index;h!==null&&c.version<h.version&&o(l)}else o(l);return r.get(l)}}}function Pp(a,e,t){let i,n,r;function s(o,l,c){c!==0&&(a.drawElementsInstanced(i,l,n,o*r,c),t.update(l,i,c))}this.setMode=function(o){i=o},this.setIndex=function(o){n=o.type,r=o.bytesPerElement},this.render=function(o,l){a.drawElements(i,l,n,o*r),t.update(l,i,1)},this.renderInstances=s,this.renderMultiDraw=function(o,l,c){if(c===0)return;e.get("WEBGL_multi_draw").multiDrawElementsWEBGL(i,l,0,n,o,0,c);let h=0;for(let u=0;u<c;u++)h+=l[u];t.update(h,i,1)},this.renderMultiDrawInstances=function(o,l,c,h){if(c===0)return;let u=e.get("WEBGL_multi_draw");if(u===null)for(let d=0;d<o.length;d++)s(o[d]/r,l[d],h[d]);else{u.multiDrawElementsInstancedWEBGL(i,l,0,n,o,0,h,0,c);let d=0;for(let p=0;p<c;p++)d+=l[p]*h[p];t.update(d,i,1)}}}function Lp(a){let e={frame:0,calls:0,triangles:0,points:0,lines:0};return{memory:{geometries:0,textures:0},render:e,programs:null,autoReset:!0,reset:function(){e.calls=0,e.triangles=0,e.points=0,e.lines=0},update:function(t,i,n){switch(e.calls++,i){case a.TRIANGLES:e.triangles+=n*(t/3);break;case a.LINES:e.lines+=n*(t/2);break;case a.LINE_STRIP:e.lines+=n*(t-1);break;case a.LINE_LOOP:e.lines+=n*t;break;case a.POINTS:e.points+=n*t;break;default:console.error("THREE.WebGLInfo: Unknown draw mode:",i)}}}}function Ip(a,e,t){let i=new WeakMap,n=new lt;return{update:function(r,s,o){let l=r.morphTargetInfluences,c=s.morphAttributes.position||s.morphAttributes.normal||s.morphAttributes.color,h=c!==void 0?c.length:0,u=i.get(s);if(u===void 0||u.count!==h){let D=function(){T.dispose(),i.delete(s),s.removeEventListener("dispose",D)};u!==void 0&&u.texture.dispose();let d=s.morphAttributes.position!==void 0,p=s.morphAttributes.normal!==void 0,f=s.morphAttributes.color!==void 0,x=s.morphAttributes.position||[],m=s.morphAttributes.normal||[],v=s.morphAttributes.color||[],g=0;d===!0&&(g=1),p===!0&&(g=2),f===!0&&(g=3);let b=s.attributes.position.count*g,y=1;b>e.maxTextureSize&&(y=Math.ceil(b/e.maxTextureSize),b=e.maxTextureSize);let w=new Float32Array(b*y*4*h),T=new Cs(w,b,y,h);T.type=Fi,T.needsUpdate=!0;let I=4*g;for(let N=0;N<h;N++){let F=x[N],H=m[N],V=v[N],K=b*y*4*N;for(let q=0;q<F.count;q++){let se=q*I;d===!0&&(n.fromBufferAttribute(F,q),w[K+se+0]=n.x,w[K+se+1]=n.y,w[K+se+2]=n.z,w[K+se+3]=0),p===!0&&(n.fromBufferAttribute(H,q),w[K+se+4]=n.x,w[K+se+5]=n.y,w[K+se+6]=n.z,w[K+se+7]=0),f===!0&&(n.fromBufferAttribute(V,q),w[K+se+8]=n.x,w[K+se+9]=n.y,w[K+se+10]=n.z,w[K+se+11]=V.itemSize===4?n.w:1)}}u={count:h,texture:T,size:new de(b,y)},i.set(s,u),s.addEventListener("dispose",D)}if(r.isInstancedMesh===!0&&r.morphTexture!==null)o.getUniforms().setValue(a,"morphTexture",r.morphTexture,t);else{let d=0;for(let f=0;f<l.length;f++)d+=l[f];let p=s.morphTargetsRelative?1:1-d;o.getUniforms().setValue(a,"morphTargetBaseInfluence",p),o.getUniforms().setValue(a,"morphTargetInfluences",l)}o.getUniforms().setValue(a,"morphTargetsTexture",u.texture,t),o.getUniforms().setValue(a,"morphTargetsTextureSize",u.size)}}}function kp(a,e,t,i){let n=new WeakMap;function r(s){let o=s.target;o.removeEventListener("dispose",r),t.remove(o.instanceMatrix),o.instanceColor!==null&&t.remove(o.instanceColor)}return{update:function(s){let o=i.render.frame,l=s.geometry,c=e.get(s,l);if(n.get(c)!==o&&(e.update(c),n.set(c,o)),s.isInstancedMesh&&(s.hasEventListener("dispose",r)===!1&&s.addEventListener("dispose",r),n.get(s)!==o&&(t.update(s.instanceMatrix,a.ARRAY_BUFFER),s.instanceColor!==null&&t.update(s.instanceColor,a.ARRAY_BUFFER),n.set(s,o))),s.isSkinnedMesh){let h=s.skeleton;n.get(h)!==o&&(h.update(),n.set(h,o))}return c},dispose:function(){n=new WeakMap}}}var Ds=class extends ri{constructor(e,t,i,n,r,s,o,l,c,h=1026){if(h!==hr&&h!==Ma)throw new Error("DepthTexture format must be either THREE.DepthFormat or THREE.DepthStencilFormat");i===void 0&&h===hr&&(i=Gn),i===void 0&&h===Ma&&(i=_a),super(null,n,r,s,o,l,h,i,c),this.isDepthTexture=!0,this.image={width:e,height:t},this.magFilter=o!==void 0?o:Ci,this.minFilter=l!==void 0?l:Ci,this.flipY=!1,this.generateMipmaps=!1,this.compareFunction=null}copy(e){return super.copy(e),this.compareFunction=e.compareFunction,this}toJSON(e){let t=super.toJSON(e);return this.compareFunction!==null&&(t.compareFunction=this.compareFunction),t}},qu=new ri,qh=new Ds(1,1),Wu=new Cs,ju=new Vl,Xu=new ks,Wh=[],jh=[],Xh=new Float32Array(16),Kh=new Float32Array(9),Yh=new Float32Array(4);function Ua(a,e,t){let i=a[0];if(i<=0||i>0)return a;let n=e*t,r=Wh[n];if(r===void 0&&(r=new Float32Array(n),Wh[n]=r),e!==0){i.toArray(r,0);for(let s=1,o=0;s!==e;++s)o+=t,a[s].toArray(r,o)}return r}function Vt(a,e){if(a.length!==e.length)return!1;for(let t=0,i=a.length;t<i;t++)if(a[t]!==e[t])return!1;return!0}function Ht(a,e){for(let t=0,i=e.length;t<i;t++)a[t]=e[t]}function ro(a,e){let t=jh[e];t===void 0&&(t=new Int32Array(e),jh[e]=t);for(let i=0;i!==e;++i)t[i]=a.allocateTextureUnit();return t}function Dp(a,e){let t=this.cache;t[0]!==e&&(a.uniform1f(this.addr,e),t[0]=e)}function Up(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y||(a.uniform2f(this.addr,e.x,e.y),t[0]=e.x,t[1]=e.y);else{if(Vt(t,e))return;a.uniform2fv(this.addr,e),Ht(t,e)}}function Np(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z||(a.uniform3f(this.addr,e.x,e.y,e.z),t[0]=e.x,t[1]=e.y,t[2]=e.z);else if(e.r!==void 0)t[0]===e.r&&t[1]===e.g&&t[2]===e.b||(a.uniform3f(this.addr,e.r,e.g,e.b),t[0]=e.r,t[1]=e.g,t[2]=e.b);else{if(Vt(t,e))return;a.uniform3fv(this.addr,e),Ht(t,e)}}function zp(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z&&t[3]===e.w||(a.uniform4f(this.addr,e.x,e.y,e.z,e.w),t[0]=e.x,t[1]=e.y,t[2]=e.z,t[3]=e.w);else{if(Vt(t,e))return;a.uniform4fv(this.addr,e),Ht(t,e)}}function Op(a,e){let t=this.cache,i=e.elements;if(i===void 0){if(Vt(t,e))return;a.uniformMatrix2fv(this.addr,!1,e),Ht(t,e)}else{if(Vt(t,i))return;Yh.set(i),a.uniformMatrix2fv(this.addr,!1,Yh),Ht(t,i)}}function Fp(a,e){let t=this.cache,i=e.elements;if(i===void 0){if(Vt(t,e))return;a.uniformMatrix3fv(this.addr,!1,e),Ht(t,e)}else{if(Vt(t,i))return;Kh.set(i),a.uniformMatrix3fv(this.addr,!1,Kh),Ht(t,i)}}function Bp(a,e){let t=this.cache,i=e.elements;if(i===void 0){if(Vt(t,e))return;a.uniformMatrix4fv(this.addr,!1,e),Ht(t,e)}else{if(Vt(t,i))return;Xh.set(i),a.uniformMatrix4fv(this.addr,!1,Xh),Ht(t,i)}}function Gp(a,e){let t=this.cache;t[0]!==e&&(a.uniform1i(this.addr,e),t[0]=e)}function Vp(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y||(a.uniform2i(this.addr,e.x,e.y),t[0]=e.x,t[1]=e.y);else{if(Vt(t,e))return;a.uniform2iv(this.addr,e),Ht(t,e)}}function Hp(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z||(a.uniform3i(this.addr,e.x,e.y,e.z),t[0]=e.x,t[1]=e.y,t[2]=e.z);else{if(Vt(t,e))return;a.uniform3iv(this.addr,e),Ht(t,e)}}function qp(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z&&t[3]===e.w||(a.uniform4i(this.addr,e.x,e.y,e.z,e.w),t[0]=e.x,t[1]=e.y,t[2]=e.z,t[3]=e.w);else{if(Vt(t,e))return;a.uniform4iv(this.addr,e),Ht(t,e)}}function Wp(a,e){let t=this.cache;t[0]!==e&&(a.uniform1ui(this.addr,e),t[0]=e)}function jp(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y||(a.uniform2ui(this.addr,e.x,e.y),t[0]=e.x,t[1]=e.y);else{if(Vt(t,e))return;a.uniform2uiv(this.addr,e),Ht(t,e)}}function Xp(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z||(a.uniform3ui(this.addr,e.x,e.y,e.z),t[0]=e.x,t[1]=e.y,t[2]=e.z);else{if(Vt(t,e))return;a.uniform3uiv(this.addr,e),Ht(t,e)}}function Kp(a,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z&&t[3]===e.w||(a.uniform4ui(this.addr,e.x,e.y,e.z,e.w),t[0]=e.x,t[1]=e.y,t[2]=e.z,t[3]=e.w);else{if(Vt(t,e))return;a.uniform4uiv(this.addr,e),Ht(t,e)}}function Yp(a,e,t){let i=this.cache,n=t.allocateTextureUnit(),r;i[0]!==n&&(a.uniform1i(this.addr,n),i[0]=n),this.type===a.SAMPLER_2D_SHADOW?(qh.compareFunction=515,r=qh):r=qu,t.setTexture2D(e||r,n)}function Jp(a,e,t){let i=this.cache,n=t.allocateTextureUnit();i[0]!==n&&(a.uniform1i(this.addr,n),i[0]=n),t.setTexture3D(e||ju,n)}function Zp(a,e,t){let i=this.cache,n=t.allocateTextureUnit();i[0]!==n&&(a.uniform1i(this.addr,n),i[0]=n),t.setTextureCube(e||Xu,n)}function $p(a,e,t){let i=this.cache,n=t.allocateTextureUnit();i[0]!==n&&(a.uniform1i(this.addr,n),i[0]=n),t.setTexture2DArray(e||Wu,n)}function Qp(a,e){a.uniform1fv(this.addr,e)}function ef(a,e){let t=Ua(e,this.size,2);a.uniform2fv(this.addr,t)}function tf(a,e){let t=Ua(e,this.size,3);a.uniform3fv(this.addr,t)}function nf(a,e){let t=Ua(e,this.size,4);a.uniform4fv(this.addr,t)}function af(a,e){let t=Ua(e,this.size,4);a.uniformMatrix2fv(this.addr,!1,t)}function rf(a,e){let t=Ua(e,this.size,9);a.uniformMatrix3fv(this.addr,!1,t)}function sf(a,e){let t=Ua(e,this.size,16);a.uniformMatrix4fv(this.addr,!1,t)}function of(a,e){a.uniform1iv(this.addr,e)}function lf(a,e){a.uniform2iv(this.addr,e)}function cf(a,e){a.uniform3iv(this.addr,e)}function hf(a,e){a.uniform4iv(this.addr,e)}function uf(a,e){a.uniform1uiv(this.addr,e)}function df(a,e){a.uniform2uiv(this.addr,e)}function pf(a,e){a.uniform3uiv(this.addr,e)}function ff(a,e){a.uniform4uiv(this.addr,e)}function mf(a,e,t){let i=this.cache,n=e.length,r=ro(t,n);Vt(i,r)||(a.uniform1iv(this.addr,r),Ht(i,r));for(let s=0;s!==n;++s)t.setTexture2D(e[s]||qu,r[s])}function gf(a,e,t){let i=this.cache,n=e.length,r=ro(t,n);Vt(i,r)||(a.uniform1iv(this.addr,r),Ht(i,r));for(let s=0;s!==n;++s)t.setTexture3D(e[s]||ju,r[s])}function vf(a,e,t){let i=this.cache,n=e.length,r=ro(t,n);Vt(i,r)||(a.uniform1iv(this.addr,r),Ht(i,r));for(let s=0;s!==n;++s)t.setTextureCube(e[s]||Xu,r[s])}function bf(a,e,t){let i=this.cache,n=e.length,r=ro(t,n);Vt(i,r)||(a.uniform1iv(this.addr,r),Ht(i,r));for(let s=0;s!==n;++s)t.setTexture2DArray(e[s]||Wu,r[s])}var Wl=class{constructor(e,t,i){this.id=e,this.addr=i,this.cache=[],this.type=t.type,this.setValue=(function(n){switch(n){case 5126:return Dp;case 35664:return Up;case 35665:return Np;case 35666:return zp;case 35674:return Op;case 35675:return Fp;case 35676:return Bp;case 5124:case 35670:return Gp;case 35667:case 35671:return Vp;case 35668:case 35672:return Hp;case 35669:case 35673:return qp;case 5125:return Wp;case 36294:return jp;case 36295:return Xp;case 36296:return Kp;case 35678:case 36198:case 36298:case 36306:case 35682:return Yp;case 35679:case 36299:case 36307:return Jp;case 35680:case 36300:case 36308:case 36293:return Zp;case 36289:case 36303:case 36311:case 36292:return $p}})(t.type)}},jl=class{constructor(e,t,i){this.id=e,this.addr=i,this.cache=[],this.type=t.type,this.size=t.size,this.setValue=(function(n){switch(n){case 5126:return Qp;case 35664:return ef;case 35665:return tf;case 35666:return nf;case 35674:return af;case 35675:return rf;case 35676:return sf;case 5124:case 35670:return of;case 35667:case 35671:return lf;case 35668:case 35672:return cf;case 35669:case 35673:return hf;case 5125:return uf;case 36294:return df;case 36295:return pf;case 36296:return ff;case 35678:case 36198:case 36298:case 36306:case 35682:return mf;case 35679:case 36299:case 36307:return gf;case 35680:case 36300:case 36308:case 36293:return vf;case 36289:case 36303:case 36311:case 36292:return bf}})(t.type)}},Xl=class{constructor(e){this.id=e,this.seq=[],this.map={}}setValue(e,t,i){let n=this.seq;for(let r=0,s=n.length;r!==s;++r){let o=n[r];o.setValue(e,t[o.id],i)}}},Zo=/(\w+)(\])?(\[|\.)?/g;function Jh(a,e){a.seq.push(e),a.map[e.id]=e}function xf(a,e,t){let i=a.name,n=i.length;for(Zo.lastIndex=0;;){let r=Zo.exec(i),s=Zo.lastIndex,o=r[1],l=r[2]==="]",c=r[3];if(l&&(o|=0),c===void 0||c==="["&&s+2===n){Jh(t,c===void 0?new Wl(o,a,e):new jl(o,a,e));break}{let h=t.map[o];h===void 0&&(h=new Xl(o),Jh(t,h)),t=h}}}var ba=class{constructor(e,t){this.seq=[],this.map={};let i=e.getProgramParameter(t,e.ACTIVE_UNIFORMS);for(let n=0;n<i;++n){let r=e.getActiveUniform(t,n);xf(r,e.getUniformLocation(t,r.name),this)}}setValue(e,t,i,n){let r=this.map[t];r!==void 0&&r.setValue(e,i,n)}setOptional(e,t,i){let n=t[i];n!==void 0&&this.setValue(e,i,n)}static upload(e,t,i,n){for(let r=0,s=t.length;r!==s;++r){let o=t[r],l=i[o.id];l.needsUpdate!==!1&&o.setValue(e,l.value,n)}}static seqWithValue(e,t){let i=[];for(let n=0,r=e.length;n!==r;++n){let s=e[n];s.id in t&&i.push(s)}return i}};function Zh(a,e,t){let i=a.createShader(e);return a.shaderSource(i,t),a.compileShader(i),i}var yf=0,$h=new Ke;function Qh(a,e,t){let i=a.getShaderParameter(e,a.COMPILE_STATUS),n=a.getShaderInfoLog(e).trim();if(i&&n==="")return"";let r=/ERROR: 0:(\d+)/.exec(n);if(r){let s=parseInt(r[1]);return t.toUpperCase()+`

`+n+`

`+(function(o,l){let c=o.split(`
`),h=[],u=Math.max(l-6,0),d=Math.min(l+6,c.length);for(let p=u;p<d;p++){let f=p+1;h.push(`${f===l?">":" "} ${f}: ${c[p]}`)}return h.join(`
`)})(a.getShaderSource(e),s)}return n}function _f(a,e){let t=(function(i){rt._getMatrix($h,rt.workingColorSpace,i);let n=`mat3( ${$h.elements.map((r=>r.toFixed(4)))} )`;switch(rt.getTransfer(i)){case ao:return[n,"LinearTransferOETF"];case ft:return[n,"sRGBTransferOETF"];default:return console.warn("THREE.WebGLProgram: Unsupported color space: ",i),[n,"LinearTransferOETF"]}})(e);return[`vec4 ${a}( vec4 value ) {`,`	return ${t[1]}( vec4( value.rgb * ${t[0]}, value.a ) );`,"}"].join(`
`)}function Mf(a,e){let t;switch(e){case 1:t="Linear";break;case 2:t="Reinhard";break;case 3:t="Cineon";break;case 4:t="ACESFilmic";break;case 6:t="AgX";break;case 7:t="Neutral";break;case 5:t="Custom";break;default:console.warn("THREE.WebGLProgram: Unsupported toneMapping:",e),t="Linear"}return"vec3 "+a+"( vec3 color ) { return "+t+"ToneMapping( color ); }"}var ls=new E;function Sf(){return rt.getLuminanceCoefficients(ls),["float luminance( const in vec3 rgb ) {",`	const vec3 weights = vec3( ${ls.x.toFixed(4)}, ${ls.y.toFixed(4)}, ${ls.z.toFixed(4)} );`,"	return dot( weights, rgb );","}"].join(`
`)}function $a(a){return a!==""}function eu(a,e){let t=e.numSpotLightShadows+e.numSpotLightMaps-e.numSpotLightShadowsWithMaps;return a.replace(/NUM_DIR_LIGHTS/g,e.numDirLights).replace(/NUM_SPOT_LIGHTS/g,e.numSpotLights).replace(/NUM_SPOT_LIGHT_MAPS/g,e.numSpotLightMaps).replace(/NUM_SPOT_LIGHT_COORDS/g,t).replace(/NUM_RECT_AREA_LIGHTS/g,e.numRectAreaLights).replace(/NUM_POINT_LIGHTS/g,e.numPointLights).replace(/NUM_HEMI_LIGHTS/g,e.numHemiLights).replace(/NUM_DIR_LIGHT_SHADOWS/g,e.numDirLightShadows).replace(/NUM_SPOT_LIGHT_SHADOWS_WITH_MAPS/g,e.numSpotLightShadowsWithMaps).replace(/NUM_SPOT_LIGHT_SHADOWS/g,e.numSpotLightShadows).replace(/NUM_POINT_LIGHT_SHADOWS/g,e.numPointLightShadows)}function tu(a,e){return a.replace(/NUM_CLIPPING_PLANES/g,e.numClippingPlanes).replace(/UNION_CLIPPING_PLANES/g,e.numClippingPlanes-e.numClipIntersection)}var wf=/^[ \t]*#include +<([\w\d./]+)>/gm;function Kl(a){return a.replace(wf,Ef)}var Tf=new Map;function Ef(a,e){let t=We[e];if(t===void 0){let i=Tf.get(e);if(i===void 0)throw new Error("Can not resolve #include <"+e+">");t=We[i],console.warn('THREE.WebGLRenderer: Shader chunk "%s" has been deprecated. Use "%s" instead.',e,i)}return Kl(t)}var Af=/#pragma unroll_loop_start\s+for\s*\(\s*int\s+i\s*=\s*(\d+)\s*;\s*i\s*<\s*(\d+)\s*;\s*i\s*\+\+\s*\)\s*{([\s\S]+?)}\s+#pragma unroll_loop_end/g;function iu(a){return a.replace(Af,Rf)}function Rf(a,e,t,i){let n="";for(let r=parseInt(e);r<parseInt(t);r++)n+=i.replace(/\[\s*i\s*\]/g,"[ "+r+" ]").replace(/UNROLLED_LOOP_INDEX/g,r);return n}function nu(a){let e=`precision ${a.precision} float;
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
#define LOW_PRECISION`),e}function Cf(a,e,t,i){let n=a.getContext(),r=t.defines,s=t.vertexShader,o=t.fragmentShader,l=(function(H){let V="SHADOWMAP_TYPE_BASIC";return H.shadowMapType===1?V="SHADOWMAP_TYPE_PCF":H.shadowMapType===2?V="SHADOWMAP_TYPE_PCF_SOFT":H.shadowMapType===3&&(V="SHADOWMAP_TYPE_VSM"),V})(t),c=(function(H){let V="ENVMAP_TYPE_CUBE";if(H.envMap)switch(H.envMapMode){case xa:case ya:V="ENVMAP_TYPE_CUBE";break;case io:V="ENVMAP_TYPE_CUBE_UV"}return V})(t),h=(function(H){let V="ENVMAP_MODE_REFLECTION";return H.envMap&&H.envMapMode===ya&&(V="ENVMAP_MODE_REFRACTION"),V})(t),u=(function(H){let V="ENVMAP_BLENDING_NONE";if(H.envMap)switch(H.combine){case 0:V="ENVMAP_BLENDING_MULTIPLY";break;case 1:V="ENVMAP_BLENDING_MIX";break;case 2:V="ENVMAP_BLENDING_ADD"}return V})(t),d=(function(H){let V=H.envMapCubeUVHeight;if(V===null)return null;let K=Math.log2(V)-2,q=1/V;return{texelWidth:1/(3*Math.max(Math.pow(2,K),112)),texelHeight:q,maxMip:K}})(t),p=(function(H){return[H.extensionClipCullDistance?"#extension GL_ANGLE_clip_cull_distance : require":"",H.extensionMultiDraw?"#extension GL_ANGLE_multi_draw : require":""].filter($a).join(`
`)})(t),f=(function(H){let V=[];for(let K in H){let q=H[K];q!==!1&&V.push("#define "+K+" "+q)}return V.join(`
`)})(r),x=n.createProgram(),m,v,g=t.glslVersion?"#version "+t.glslVersion+`
`:"";t.isRawShaderMaterial?(m=["#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,f].filter($a).join(`
`),m.length>0&&(m+=`
`),v=["#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,f].filter($a).join(`
`),v.length>0&&(v+=`
`)):(m=[nu(t),"#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,f,t.extensionClipCullDistance?"#define USE_CLIP_DISTANCE":"",t.batching?"#define USE_BATCHING":"",t.batchingColor?"#define USE_BATCHING_COLOR":"",t.instancing?"#define USE_INSTANCING":"",t.instancingColor?"#define USE_INSTANCING_COLOR":"",t.instancingMorph?"#define USE_INSTANCING_MORPH":"",t.useFog&&t.fog?"#define USE_FOG":"",t.useFog&&t.fogExp2?"#define FOG_EXP2":"",t.map?"#define USE_MAP":"",t.envMap?"#define USE_ENVMAP":"",t.envMap?"#define "+h:"",t.lightMap?"#define USE_LIGHTMAP":"",t.aoMap?"#define USE_AOMAP":"",t.bumpMap?"#define USE_BUMPMAP":"",t.normalMap?"#define USE_NORMALMAP":"",t.normalMapObjectSpace?"#define USE_NORMALMAP_OBJECTSPACE":"",t.normalMapTangentSpace?"#define USE_NORMALMAP_TANGENTSPACE":"",t.displacementMap?"#define USE_DISPLACEMENTMAP":"",t.emissiveMap?"#define USE_EMISSIVEMAP":"",t.anisotropy?"#define USE_ANISOTROPY":"",t.anisotropyMap?"#define USE_ANISOTROPYMAP":"",t.clearcoatMap?"#define USE_CLEARCOATMAP":"",t.clearcoatRoughnessMap?"#define USE_CLEARCOAT_ROUGHNESSMAP":"",t.clearcoatNormalMap?"#define USE_CLEARCOAT_NORMALMAP":"",t.iridescenceMap?"#define USE_IRIDESCENCEMAP":"",t.iridescenceThicknessMap?"#define USE_IRIDESCENCE_THICKNESSMAP":"",t.specularMap?"#define USE_SPECULARMAP":"",t.specularColorMap?"#define USE_SPECULAR_COLORMAP":"",t.specularIntensityMap?"#define USE_SPECULAR_INTENSITYMAP":"",t.roughnessMap?"#define USE_ROUGHNESSMAP":"",t.metalnessMap?"#define USE_METALNESSMAP":"",t.alphaMap?"#define USE_ALPHAMAP":"",t.alphaHash?"#define USE_ALPHAHASH":"",t.transmission?"#define USE_TRANSMISSION":"",t.transmissionMap?"#define USE_TRANSMISSIONMAP":"",t.thicknessMap?"#define USE_THICKNESSMAP":"",t.sheenColorMap?"#define USE_SHEEN_COLORMAP":"",t.sheenRoughnessMap?"#define USE_SHEEN_ROUGHNESSMAP":"",t.mapUv?"#define MAP_UV "+t.mapUv:"",t.alphaMapUv?"#define ALPHAMAP_UV "+t.alphaMapUv:"",t.lightMapUv?"#define LIGHTMAP_UV "+t.lightMapUv:"",t.aoMapUv?"#define AOMAP_UV "+t.aoMapUv:"",t.emissiveMapUv?"#define EMISSIVEMAP_UV "+t.emissiveMapUv:"",t.bumpMapUv?"#define BUMPMAP_UV "+t.bumpMapUv:"",t.normalMapUv?"#define NORMALMAP_UV "+t.normalMapUv:"",t.displacementMapUv?"#define DISPLACEMENTMAP_UV "+t.displacementMapUv:"",t.metalnessMapUv?"#define METALNESSMAP_UV "+t.metalnessMapUv:"",t.roughnessMapUv?"#define ROUGHNESSMAP_UV "+t.roughnessMapUv:"",t.anisotropyMapUv?"#define ANISOTROPYMAP_UV "+t.anisotropyMapUv:"",t.clearcoatMapUv?"#define CLEARCOATMAP_UV "+t.clearcoatMapUv:"",t.clearcoatNormalMapUv?"#define CLEARCOAT_NORMALMAP_UV "+t.clearcoatNormalMapUv:"",t.clearcoatRoughnessMapUv?"#define CLEARCOAT_ROUGHNESSMAP_UV "+t.clearcoatRoughnessMapUv:"",t.iridescenceMapUv?"#define IRIDESCENCEMAP_UV "+t.iridescenceMapUv:"",t.iridescenceThicknessMapUv?"#define IRIDESCENCE_THICKNESSMAP_UV "+t.iridescenceThicknessMapUv:"",t.sheenColorMapUv?"#define SHEEN_COLORMAP_UV "+t.sheenColorMapUv:"",t.sheenRoughnessMapUv?"#define SHEEN_ROUGHNESSMAP_UV "+t.sheenRoughnessMapUv:"",t.specularMapUv?"#define SPECULARMAP_UV "+t.specularMapUv:"",t.specularColorMapUv?"#define SPECULAR_COLORMAP_UV "+t.specularColorMapUv:"",t.specularIntensityMapUv?"#define SPECULAR_INTENSITYMAP_UV "+t.specularIntensityMapUv:"",t.transmissionMapUv?"#define TRANSMISSIONMAP_UV "+t.transmissionMapUv:"",t.thicknessMapUv?"#define THICKNESSMAP_UV "+t.thicknessMapUv:"",t.vertexTangents&&t.flatShading===!1?"#define USE_TANGENT":"",t.vertexColors?"#define USE_COLOR":"",t.vertexAlphas?"#define USE_COLOR_ALPHA":"",t.vertexUv1s?"#define USE_UV1":"",t.vertexUv2s?"#define USE_UV2":"",t.vertexUv3s?"#define USE_UV3":"",t.pointsUvs?"#define USE_POINTS_UV":"",t.flatShading?"#define FLAT_SHADED":"",t.skinning?"#define USE_SKINNING":"",t.morphTargets?"#define USE_MORPHTARGETS":"",t.morphNormals&&t.flatShading===!1?"#define USE_MORPHNORMALS":"",t.morphColors?"#define USE_MORPHCOLORS":"",t.morphTargetsCount>0?"#define MORPHTARGETS_TEXTURE_STRIDE "+t.morphTextureStride:"",t.morphTargetsCount>0?"#define MORPHTARGETS_COUNT "+t.morphTargetsCount:"",t.doubleSided?"#define DOUBLE_SIDED":"",t.flipSided?"#define FLIP_SIDED":"",t.shadowMapEnabled?"#define USE_SHADOWMAP":"",t.shadowMapEnabled?"#define "+l:"",t.sizeAttenuation?"#define USE_SIZEATTENUATION":"",t.numLightProbes>0?"#define USE_LIGHT_PROBES":"",t.logarithmicDepthBuffer?"#define USE_LOGDEPTHBUF":"",t.reverseDepthBuffer?"#define USE_REVERSEDEPTHBUF":"","uniform mat4 modelMatrix;","uniform mat4 modelViewMatrix;","uniform mat4 projectionMatrix;","uniform mat4 viewMatrix;","uniform mat3 normalMatrix;","uniform vec3 cameraPosition;","uniform bool isOrthographic;","#ifdef USE_INSTANCING","	attribute mat4 instanceMatrix;","#endif","#ifdef USE_INSTANCING_COLOR","	attribute vec3 instanceColor;","#endif","#ifdef USE_INSTANCING_MORPH","	uniform sampler2D morphTexture;","#endif","attribute vec3 position;","attribute vec3 normal;","attribute vec2 uv;","#ifdef USE_UV1","	attribute vec2 uv1;","#endif","#ifdef USE_UV2","	attribute vec2 uv2;","#endif","#ifdef USE_UV3","	attribute vec2 uv3;","#endif","#ifdef USE_TANGENT","	attribute vec4 tangent;","#endif","#if defined( USE_COLOR_ALPHA )","	attribute vec4 color;","#elif defined( USE_COLOR )","	attribute vec3 color;","#endif","#ifdef USE_SKINNING","	attribute vec4 skinIndex;","	attribute vec4 skinWeight;","#endif",`
`].filter($a).join(`
`),v=[nu(t),"#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,f,t.useFog&&t.fog?"#define USE_FOG":"",t.useFog&&t.fogExp2?"#define FOG_EXP2":"",t.alphaToCoverage?"#define ALPHA_TO_COVERAGE":"",t.map?"#define USE_MAP":"",t.matcap?"#define USE_MATCAP":"",t.envMap?"#define USE_ENVMAP":"",t.envMap?"#define "+c:"",t.envMap?"#define "+h:"",t.envMap?"#define "+u:"",d?"#define CUBEUV_TEXEL_WIDTH "+d.texelWidth:"",d?"#define CUBEUV_TEXEL_HEIGHT "+d.texelHeight:"",d?"#define CUBEUV_MAX_MIP "+d.maxMip+".0":"",t.lightMap?"#define USE_LIGHTMAP":"",t.aoMap?"#define USE_AOMAP":"",t.bumpMap?"#define USE_BUMPMAP":"",t.normalMap?"#define USE_NORMALMAP":"",t.normalMapObjectSpace?"#define USE_NORMALMAP_OBJECTSPACE":"",t.normalMapTangentSpace?"#define USE_NORMALMAP_TANGENTSPACE":"",t.emissiveMap?"#define USE_EMISSIVEMAP":"",t.anisotropy?"#define USE_ANISOTROPY":"",t.anisotropyMap?"#define USE_ANISOTROPYMAP":"",t.clearcoat?"#define USE_CLEARCOAT":"",t.clearcoatMap?"#define USE_CLEARCOATMAP":"",t.clearcoatRoughnessMap?"#define USE_CLEARCOAT_ROUGHNESSMAP":"",t.clearcoatNormalMap?"#define USE_CLEARCOAT_NORMALMAP":"",t.dispersion?"#define USE_DISPERSION":"",t.iridescence?"#define USE_IRIDESCENCE":"",t.iridescenceMap?"#define USE_IRIDESCENCEMAP":"",t.iridescenceThicknessMap?"#define USE_IRIDESCENCE_THICKNESSMAP":"",t.specularMap?"#define USE_SPECULARMAP":"",t.specularColorMap?"#define USE_SPECULAR_COLORMAP":"",t.specularIntensityMap?"#define USE_SPECULAR_INTENSITYMAP":"",t.roughnessMap?"#define USE_ROUGHNESSMAP":"",t.metalnessMap?"#define USE_METALNESSMAP":"",t.alphaMap?"#define USE_ALPHAMAP":"",t.alphaTest?"#define USE_ALPHATEST":"",t.alphaHash?"#define USE_ALPHAHASH":"",t.sheen?"#define USE_SHEEN":"",t.sheenColorMap?"#define USE_SHEEN_COLORMAP":"",t.sheenRoughnessMap?"#define USE_SHEEN_ROUGHNESSMAP":"",t.transmission?"#define USE_TRANSMISSION":"",t.transmissionMap?"#define USE_TRANSMISSIONMAP":"",t.thicknessMap?"#define USE_THICKNESSMAP":"",t.vertexTangents&&t.flatShading===!1?"#define USE_TANGENT":"",t.vertexColors||t.instancingColor||t.batchingColor?"#define USE_COLOR":"",t.vertexAlphas?"#define USE_COLOR_ALPHA":"",t.vertexUv1s?"#define USE_UV1":"",t.vertexUv2s?"#define USE_UV2":"",t.vertexUv3s?"#define USE_UV3":"",t.pointsUvs?"#define USE_POINTS_UV":"",t.gradientMap?"#define USE_GRADIENTMAP":"",t.flatShading?"#define FLAT_SHADED":"",t.doubleSided?"#define DOUBLE_SIDED":"",t.flipSided?"#define FLIP_SIDED":"",t.shadowMapEnabled?"#define USE_SHADOWMAP":"",t.shadowMapEnabled?"#define "+l:"",t.premultipliedAlpha?"#define PREMULTIPLIED_ALPHA":"",t.numLightProbes>0?"#define USE_LIGHT_PROBES":"",t.decodeVideoTexture?"#define DECODE_VIDEO_TEXTURE":"",t.decodeVideoTextureEmissive?"#define DECODE_VIDEO_TEXTURE_EMISSIVE":"",t.logarithmicDepthBuffer?"#define USE_LOGDEPTHBUF":"",t.reverseDepthBuffer?"#define USE_REVERSEDEPTHBUF":"","uniform mat4 viewMatrix;","uniform vec3 cameraPosition;","uniform bool isOrthographic;",t.toneMapping!==0?"#define TONE_MAPPING":"",t.toneMapping!==0?We.tonemapping_pars_fragment:"",t.toneMapping!==0?Mf("toneMapping",t.toneMapping):"",t.dithering?"#define DITHERING":"",t.opaque?"#define OPAQUE":"",We.colorspace_pars_fragment,_f("linearToOutputTexel",t.outputColorSpace),Sf(),t.useDepthPacking?"#define DEPTH_PACKING "+t.depthPacking:"",`
`].filter($a).join(`
`)),s=Kl(s),s=eu(s,t),s=tu(s,t),o=Kl(o),o=eu(o,t),o=tu(o,t),s=iu(s),o=iu(o),t.isRawShaderMaterial!==!0&&(g=`#version 300 es
`,m=[p,"#define attribute in","#define varying out","#define texture2D texture"].join(`
`)+`
`+m,v=["#define varying in",t.glslVersion===gh?"":"layout(location = 0) out highp vec4 pc_fragColor;",t.glslVersion===gh?"":"#define gl_FragColor pc_fragColor","#define gl_FragDepthEXT gl_FragDepth","#define texture2D texture","#define textureCube texture","#define texture2DProj textureProj","#define texture2DLodEXT textureLod","#define texture2DProjLodEXT textureProjLod","#define textureCubeLodEXT textureLod","#define texture2DGradEXT textureGrad","#define texture2DProjGradEXT textureProjGrad","#define textureCubeGradEXT textureGrad"].join(`
`)+`
`+v);let b=g+m+s,y=g+v+o,w=Zh(n,n.VERTEX_SHADER,b),T=Zh(n,n.FRAGMENT_SHADER,y);function I(H){if(a.debug.checkShaderErrors){let V=n.getProgramInfoLog(x).trim(),K=n.getShaderInfoLog(w).trim(),q=n.getShaderInfoLog(T).trim(),se=!0,ne=!0;if(n.getProgramParameter(x,n.LINK_STATUS)===!1)if(se=!1,typeof a.debug.onShaderError=="function")a.debug.onShaderError(n,x,w,T);else{let ue=Qh(n,w,"vertex"),pe=Qh(n,T,"fragment");console.error("THREE.WebGLProgram: Shader Error "+n.getError()+" - VALIDATE_STATUS "+n.getProgramParameter(x,n.VALIDATE_STATUS)+`

Material Name: `+H.name+`
Material Type: `+H.type+`

Program Info Log: `+V+`
`+ue+`
`+pe)}else V!==""?console.warn("THREE.WebGLProgram: Program Info Log:",V):K!==""&&q!==""||(ne=!1);ne&&(H.diagnostics={runnable:se,programLog:V,vertexShader:{log:K,prefix:m},fragmentShader:{log:q,prefix:v}})}n.deleteShader(w),n.deleteShader(T),D=new ba(n,x),N=(function(V,K){let q={},se=V.getProgramParameter(K,V.ACTIVE_ATTRIBUTES);for(let ne=0;ne<se;ne++){let ue=V.getActiveAttrib(K,ne),pe=ue.name,oe=1;ue.type===V.FLOAT_MAT2&&(oe=2),ue.type===V.FLOAT_MAT3&&(oe=3),ue.type===V.FLOAT_MAT4&&(oe=4),q[pe]={type:ue.type,location:V.getAttribLocation(K,pe),locationSize:oe}}return q})(n,x)}let D,N;n.attachShader(x,w),n.attachShader(x,T),t.index0AttributeName!==void 0?n.bindAttribLocation(x,0,t.index0AttributeName):t.morphTargets===!0&&n.bindAttribLocation(x,0,"position"),n.linkProgram(x),this.getUniforms=function(){return D===void 0&&I(this),D},this.getAttributes=function(){return N===void 0&&I(this),N};let F=t.rendererExtensionParallelShaderCompile===!1;return this.isReady=function(){return F===!1&&(F=n.getProgramParameter(x,37297)),F},this.destroy=function(){i.releaseStatesOfProgram(this),n.deleteProgram(x),this.program=void 0},this.type=t.shaderType,this.name=t.shaderName,this.id=yf++,this.cacheKey=e,this.usedTimes=1,this.program=x,this.vertexShader=w,this.fragmentShader=T,this}var Pf=0,Yl=class{constructor(){this.shaderCache=new Map,this.materialCache=new Map}update(e){let t=e.vertexShader,i=e.fragmentShader,n=this._getShaderStage(t),r=this._getShaderStage(i),s=this._getShaderCacheForMaterial(e);return s.has(n)===!1&&(s.add(n),n.usedTimes++),s.has(r)===!1&&(s.add(r),r.usedTimes++),this}remove(e){let t=this.materialCache.get(e);for(let i of t)i.usedTimes--,i.usedTimes===0&&this.shaderCache.delete(i.code);return this.materialCache.delete(e),this}getVertexShaderID(e){return this._getShaderStage(e.vertexShader).id}getFragmentShaderID(e){return this._getShaderStage(e.fragmentShader).id}dispose(){this.shaderCache.clear(),this.materialCache.clear()}_getShaderCacheForMaterial(e){let t=this.materialCache,i=t.get(e);return i===void 0&&(i=new Set,t.set(e,i)),i}_getShaderStage(e){let t=this.shaderCache,i=t.get(e);return i===void 0&&(i=new Jl(e),t.set(e,i)),i}},Jl=class{constructor(e){this.id=Pf++,this.code=e,this.usedTimes=0}};function Lf(a,e,t,i,n,r,s){let o=new Ps,l=new Yl,c=new Set,h=[],u=n.logarithmicDepthBuffer,d=n.vertexTextures,p=n.precision,f={MeshDepthMaterial:"depth",MeshDistanceMaterial:"distanceRGBA",MeshNormalMaterial:"normal",MeshBasicMaterial:"basic",MeshLambertMaterial:"lambert",MeshPhongMaterial:"phong",MeshToonMaterial:"toon",MeshStandardMaterial:"physical",MeshPhysicalMaterial:"physical",MeshMatcapMaterial:"matcap",LineBasicMaterial:"basic",LineDashedMaterial:"dashed",PointsMaterial:"points",ShadowMaterial:"shadow",SpriteMaterial:"sprite"};function x(m){return c.add(m),m===0?"uv":`uv${m}`}return{getParameters:function(m,v,g,b,y){let w=b.fog,T=y.geometry,I=m.isMeshStandardMaterial?b.environment:null,D=(m.isMeshStandardMaterial?t:e).get(m.envMap||I),N=D&&D.mapping===io?D.image.height:null,F=f[m.type];m.precision!==null&&(p=n.getMaxPrecision(m.precision),p!==m.precision&&console.warn("THREE.WebGLProgram.getParameters:",m.precision,"not supported, using",p,"instead."));let H=T.morphAttributes.position||T.morphAttributes.normal||T.morphAttributes.color,V=H!==void 0?H.length:0,K,q,se,ne,ue=0;if(T.morphAttributes.position!==void 0&&(ue=1),T.morphAttributes.normal!==void 0&&(ue=2),T.morphAttributes.color!==void 0&&(ue=3),F){let ve=Oi[F];K=ve.vertexShader,q=ve.fragmentShader}else K=m.vertexShader,q=m.fragmentShader,l.update(m),se=l.getVertexShaderID(m),ne=l.getFragmentShaderID(m);let pe=a.getRenderTarget(),oe=a.state.buffers.depth.getReversed(),Pe=y.isInstancedMesh===!0,re=y.isBatchedMesh===!0,G=!!m.map,Q=!!m.matcap,ee=!!D,ie=!!m.aoMap,_=!!m.lightMap,M=!!m.bumpMap,C=!!m.normalMap,L=!!m.displacementMap,R=!!m.emissiveMap,k=!!m.metalnessMap,S=!!m.roughnessMap,P=m.anisotropy>0,O=m.clearcoat>0,te=m.dispersion>0,B=m.iridescence>0,ae=m.sheen>0,Y=m.transmission>0,he=P&&!!m.anisotropyMap,Se=O&&!!m.clearcoatMap,we=O&&!!m.clearcoatNormalMap,Ae=O&&!!m.clearcoatRoughnessMap,Ue=B&&!!m.iridescenceMap,qe=B&&!!m.iridescenceThicknessMap,Be=ae&&!!m.sheenColorMap,_e=ae&&!!m.sheenRoughnessMap,Ge=!!m.specularMap,nt=!!m.specularColorMap,le=!!m.specularIntensityMap,J=Y&&!!m.transmissionMap,z=Y&&!!m.thicknessMap,Z=!!m.gradientMap,be=!!m.alphaMap,Re=m.alphaTest>0,Le=!!m.alphaHash,Me=!!m.extensions,xe=0;m.toneMapped&&(pe!==null&&pe.isXRRenderTarget!==!0||(xe=a.toneMapping));let U={shaderID:F,shaderType:m.type,shaderName:m.name,vertexShader:K,fragmentShader:q,defines:m.defines,customVertexShaderID:se,customFragmentShaderID:ne,isRawShaderMaterial:m.isRawShaderMaterial===!0,glslVersion:m.glslVersion,precision:p,batching:re,batchingColor:re&&y._colorsTexture!==null,instancing:Pe,instancingColor:Pe&&y.instanceColor!==null,instancingMorph:Pe&&y.morphTexture!==null,supportsVertexTextures:d,outputColorSpace:pe===null?a.outputColorSpace:pe.isXRRenderTarget===!0?pe.texture.colorSpace:Da,alphaToCoverage:!!m.alphaToCoverage,map:G,matcap:Q,envMap:ee,envMapMode:ee&&D.mapping,envMapCubeUVHeight:N,aoMap:ie,lightMap:_,bumpMap:M,normalMap:C,displacementMap:d&&L,emissiveMap:R,normalMapObjectSpace:C&&m.normalMapType===1,normalMapTangentSpace:C&&m.normalMapType===0,metalnessMap:k,roughnessMap:S,anisotropy:P,anisotropyMap:he,clearcoat:O,clearcoatMap:Se,clearcoatNormalMap:we,clearcoatRoughnessMap:Ae,dispersion:te,iridescence:B,iridescenceMap:Ue,iridescenceThicknessMap:qe,sheen:ae,sheenColorMap:Be,sheenRoughnessMap:_e,specularMap:Ge,specularColorMap:nt,specularIntensityMap:le,transmission:Y,transmissionMap:J,thicknessMap:z,gradientMap:Z,opaque:m.transparent===!1&&m.blending===1&&m.alphaToCoverage===!1,alphaMap:be,alphaTest:Re,alphaHash:Le,combine:m.combine,mapUv:G&&x(m.map.channel),aoMapUv:ie&&x(m.aoMap.channel),lightMapUv:_&&x(m.lightMap.channel),bumpMapUv:M&&x(m.bumpMap.channel),normalMapUv:C&&x(m.normalMap.channel),displacementMapUv:L&&x(m.displacementMap.channel),emissiveMapUv:R&&x(m.emissiveMap.channel),metalnessMapUv:k&&x(m.metalnessMap.channel),roughnessMapUv:S&&x(m.roughnessMap.channel),anisotropyMapUv:he&&x(m.anisotropyMap.channel),clearcoatMapUv:Se&&x(m.clearcoatMap.channel),clearcoatNormalMapUv:we&&x(m.clearcoatNormalMap.channel),clearcoatRoughnessMapUv:Ae&&x(m.clearcoatRoughnessMap.channel),iridescenceMapUv:Ue&&x(m.iridescenceMap.channel),iridescenceThicknessMapUv:qe&&x(m.iridescenceThicknessMap.channel),sheenColorMapUv:Be&&x(m.sheenColorMap.channel),sheenRoughnessMapUv:_e&&x(m.sheenRoughnessMap.channel),specularMapUv:Ge&&x(m.specularMap.channel),specularColorMapUv:nt&&x(m.specularColorMap.channel),specularIntensityMapUv:le&&x(m.specularIntensityMap.channel),transmissionMapUv:J&&x(m.transmissionMap.channel),thicknessMapUv:z&&x(m.thicknessMap.channel),alphaMapUv:be&&x(m.alphaMap.channel),vertexTangents:!!T.attributes.tangent&&(C||P),vertexColors:m.vertexColors,vertexAlphas:m.vertexColors===!0&&!!T.attributes.color&&T.attributes.color.itemSize===4,pointsUvs:y.isPoints===!0&&!!T.attributes.uv&&(G||be),fog:!!w,useFog:m.fog===!0,fogExp2:!!w&&w.isFogExp2,flatShading:m.flatShading===!0,sizeAttenuation:m.sizeAttenuation===!0,logarithmicDepthBuffer:u,reverseDepthBuffer:oe,skinning:y.isSkinnedMesh===!0,morphTargets:T.morphAttributes.position!==void 0,morphNormals:T.morphAttributes.normal!==void 0,morphColors:T.morphAttributes.color!==void 0,morphTargetsCount:V,morphTextureStride:ue,numDirLights:v.directional.length,numPointLights:v.point.length,numSpotLights:v.spot.length,numSpotLightMaps:v.spotLightMap.length,numRectAreaLights:v.rectArea.length,numHemiLights:v.hemi.length,numDirLightShadows:v.directionalShadowMap.length,numPointLightShadows:v.pointShadowMap.length,numSpotLightShadows:v.spotShadowMap.length,numSpotLightShadowsWithMaps:v.numSpotLightShadowsWithMaps,numLightProbes:v.numLightProbes,numClippingPlanes:s.numPlanes,numClipIntersection:s.numIntersection,dithering:m.dithering,shadowMapEnabled:a.shadowMap.enabled&&g.length>0,shadowMapType:a.shadowMap.type,toneMapping:xe,decodeVideoTexture:G&&m.map.isVideoTexture===!0&&rt.getTransfer(m.map.colorSpace)===ft,decodeVideoTextureEmissive:R&&m.emissiveMap.isVideoTexture===!0&&rt.getTransfer(m.emissiveMap.colorSpace)===ft,premultipliedAlpha:m.premultipliedAlpha,doubleSided:m.side===2,flipSided:m.side===1,useDepthPacking:m.depthPacking>=0,depthPacking:m.depthPacking||0,index0AttributeName:m.index0AttributeName,extensionClipCullDistance:Me&&m.extensions.clipCullDistance===!0&&i.has("WEBGL_clip_cull_distance"),extensionMultiDraw:(Me&&m.extensions.multiDraw===!0||re)&&i.has("WEBGL_multi_draw"),rendererExtensionParallelShaderCompile:i.has("KHR_parallel_shader_compile"),customProgramCacheKey:m.customProgramCacheKey()};return U.vertexUv1s=c.has(1),U.vertexUv2s=c.has(2),U.vertexUv3s=c.has(3),c.clear(),U},getProgramCacheKey:function(m){let v=[];if(m.shaderID?v.push(m.shaderID):(v.push(m.customVertexShaderID),v.push(m.customFragmentShaderID)),m.defines!==void 0)for(let g in m.defines)v.push(g),v.push(m.defines[g]);return m.isRawShaderMaterial===!1&&((function(g,b){g.push(b.precision),g.push(b.outputColorSpace),g.push(b.envMapMode),g.push(b.envMapCubeUVHeight),g.push(b.mapUv),g.push(b.alphaMapUv),g.push(b.lightMapUv),g.push(b.aoMapUv),g.push(b.bumpMapUv),g.push(b.normalMapUv),g.push(b.displacementMapUv),g.push(b.emissiveMapUv),g.push(b.metalnessMapUv),g.push(b.roughnessMapUv),g.push(b.anisotropyMapUv),g.push(b.clearcoatMapUv),g.push(b.clearcoatNormalMapUv),g.push(b.clearcoatRoughnessMapUv),g.push(b.iridescenceMapUv),g.push(b.iridescenceThicknessMapUv),g.push(b.sheenColorMapUv),g.push(b.sheenRoughnessMapUv),g.push(b.specularMapUv),g.push(b.specularColorMapUv),g.push(b.specularIntensityMapUv),g.push(b.transmissionMapUv),g.push(b.thicknessMapUv),g.push(b.combine),g.push(b.fogExp2),g.push(b.sizeAttenuation),g.push(b.morphTargetsCount),g.push(b.morphAttributeCount),g.push(b.numDirLights),g.push(b.numPointLights),g.push(b.numSpotLights),g.push(b.numSpotLightMaps),g.push(b.numHemiLights),g.push(b.numRectAreaLights),g.push(b.numDirLightShadows),g.push(b.numPointLightShadows),g.push(b.numSpotLightShadows),g.push(b.numSpotLightShadowsWithMaps),g.push(b.numLightProbes),g.push(b.shadowMapType),g.push(b.toneMapping),g.push(b.numClippingPlanes),g.push(b.numClipIntersection),g.push(b.depthPacking)})(v,m),(function(g,b){o.disableAll(),b.supportsVertexTextures&&o.enable(0),b.instancing&&o.enable(1),b.instancingColor&&o.enable(2),b.instancingMorph&&o.enable(3),b.matcap&&o.enable(4),b.envMap&&o.enable(5),b.normalMapObjectSpace&&o.enable(6),b.normalMapTangentSpace&&o.enable(7),b.clearcoat&&o.enable(8),b.iridescence&&o.enable(9),b.alphaTest&&o.enable(10),b.vertexColors&&o.enable(11),b.vertexAlphas&&o.enable(12),b.vertexUv1s&&o.enable(13),b.vertexUv2s&&o.enable(14),b.vertexUv3s&&o.enable(15),b.vertexTangents&&o.enable(16),b.anisotropy&&o.enable(17),b.alphaHash&&o.enable(18),b.batching&&o.enable(19),b.dispersion&&o.enable(20),b.batchingColor&&o.enable(21),g.push(o.mask),o.disableAll(),b.fog&&o.enable(0),b.useFog&&o.enable(1),b.flatShading&&o.enable(2),b.logarithmicDepthBuffer&&o.enable(3),b.reverseDepthBuffer&&o.enable(4),b.skinning&&o.enable(5),b.morphTargets&&o.enable(6),b.morphNormals&&o.enable(7),b.morphColors&&o.enable(8),b.premultipliedAlpha&&o.enable(9),b.shadowMapEnabled&&o.enable(10),b.doubleSided&&o.enable(11),b.flipSided&&o.enable(12),b.useDepthPacking&&o.enable(13),b.dithering&&o.enable(14),b.transmission&&o.enable(15),b.sheen&&o.enable(16),b.opaque&&o.enable(17),b.pointsUvs&&o.enable(18),b.decodeVideoTexture&&o.enable(19),b.decodeVideoTextureEmissive&&o.enable(20),b.alphaToCoverage&&o.enable(21),g.push(o.mask)})(v,m),v.push(a.outputColorSpace)),v.push(m.customProgramCacheKey),v.join()},getUniforms:function(m){let v=f[m.type],g;if(v){let b=Oi[v];g=gp.clone(b.uniforms)}else g=m.uniforms;return g},acquireProgram:function(m,v){let g;for(let b=0,y=h.length;b<y;b++){let w=h[b];if(w.cacheKey===v){g=w,++g.usedTimes;break}}return g===void 0&&(g=new Cf(a,v,m,r),h.push(g)),g},releaseProgram:function(m){if(--m.usedTimes==0){let v=h.indexOf(m);h[v]=h[h.length-1],h.pop(),m.destroy()}},releaseShaderCache:function(m){l.remove(m)},programs:h,dispose:function(){l.dispose()}}}function If(){let a=new WeakMap;return{has:function(e){return a.has(e)},get:function(e){let t=a.get(e);return t===void 0&&(t={},a.set(e,t)),t},remove:function(e){a.delete(e)},update:function(e,t,i){a.get(e)[t]=i},dispose:function(){a=new WeakMap}}}function kf(a,e){return a.groupOrder!==e.groupOrder?a.groupOrder-e.groupOrder:a.renderOrder!==e.renderOrder?a.renderOrder-e.renderOrder:a.material.id!==e.material.id?a.material.id-e.material.id:a.z!==e.z?a.z-e.z:a.id-e.id}function au(a,e){return a.groupOrder!==e.groupOrder?a.groupOrder-e.groupOrder:a.renderOrder!==e.renderOrder?a.renderOrder-e.renderOrder:a.z!==e.z?e.z-a.z:a.id-e.id}function ru(){let a=[],e=0,t=[],i=[],n=[];function r(s,o,l,c,h,u){let d=a[e];return d===void 0?(d={id:s.id,object:s,geometry:o,material:l,groupOrder:c,renderOrder:s.renderOrder,z:h,group:u},a[e]=d):(d.id=s.id,d.object=s,d.geometry=o,d.material=l,d.groupOrder=c,d.renderOrder=s.renderOrder,d.z=h,d.group=u),e++,d}return{opaque:t,transmissive:i,transparent:n,init:function(){e=0,t.length=0,i.length=0,n.length=0},push:function(s,o,l,c,h,u){let d=r(s,o,l,c,h,u);l.transmission>0?i.push(d):l.transparent===!0?n.push(d):t.push(d)},unshift:function(s,o,l,c,h,u){let d=r(s,o,l,c,h,u);l.transmission>0?i.unshift(d):l.transparent===!0?n.unshift(d):t.unshift(d)},finish:function(){for(let s=e,o=a.length;s<o;s++){let l=a[s];if(l.id===null)break;l.id=null,l.object=null,l.geometry=null,l.material=null,l.group=null}},sort:function(s,o){t.length>1&&t.sort(s||kf),i.length>1&&i.sort(o||au),n.length>1&&n.sort(o||au)}}}function Df(){let a=new WeakMap;return{get:function(e,t){let i=a.get(e),n;return i===void 0?(n=new ru,a.set(e,[n])):t>=i.length?(n=new ru,i.push(n)):n=i[t],n},dispose:function(){a=new WeakMap}}}function Uf(){let a={};return{get:function(e){if(a[e.id]!==void 0)return a[e.id];let t;switch(e.type){case"DirectionalLight":t={direction:new E,color:new me};break;case"SpotLight":t={position:new E,direction:new E,color:new me,distance:0,coneCos:0,penumbraCos:0,decay:0};break;case"PointLight":t={position:new E,color:new me,distance:0,decay:0};break;case"HemisphereLight":t={direction:new E,skyColor:new me,groundColor:new me};break;case"RectAreaLight":t={color:new me,position:new E,halfWidth:new E,halfHeight:new E}}return a[e.id]=t,t}}}var Nf=0;function zf(a,e){return(e.castShadow?2:0)-(a.castShadow?2:0)+(e.map?1:0)-(a.map?1:0)}function Of(a){let e=new Uf,t=(function(){let o={};return{get:function(l){if(o[l.id]!==void 0)return o[l.id];let c;switch(l.type){case"DirectionalLight":case"SpotLight":c={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new de};break;case"PointLight":c={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new de,shadowCameraNear:1,shadowCameraFar:1e3}}return o[l.id]=c,c}}})(),i={version:0,hash:{directionalLength:-1,pointLength:-1,spotLength:-1,rectAreaLength:-1,hemiLength:-1,numDirectionalShadows:-1,numPointShadows:-1,numSpotShadows:-1,numSpotMaps:-1,numLightProbes:-1},ambient:[0,0,0],probe:[],directional:[],directionalShadow:[],directionalShadowMap:[],directionalShadowMatrix:[],spot:[],spotLightMap:[],spotShadow:[],spotShadowMap:[],spotLightMatrix:[],rectArea:[],rectAreaLTC1:null,rectAreaLTC2:null,point:[],pointShadow:[],pointShadowMap:[],pointShadowMatrix:[],hemi:[],numSpotLightShadowsWithMaps:0,numLightProbes:0};for(let o=0;o<9;o++)i.probe.push(new E);let n=new E,r=new je,s=new je;return{setup:function(o){let l=0,c=0,h=0;for(let I=0;I<9;I++)i.probe[I].set(0,0,0);let u=0,d=0,p=0,f=0,x=0,m=0,v=0,g=0,b=0,y=0,w=0;o.sort(zf);for(let I=0,D=o.length;I<D;I++){let N=o[I],F=N.color,H=N.intensity,V=N.distance,K=N.shadow&&N.shadow.map?N.shadow.map.texture:null;if(N.isAmbientLight)l+=F.r*H,c+=F.g*H,h+=F.b*H;else if(N.isLightProbe){for(let q=0;q<9;q++)i.probe[q].addScaledVector(N.sh.coefficients[q],H);w++}else if(N.isDirectionalLight){let q=e.get(N);if(q.color.copy(N.color).multiplyScalar(N.intensity),N.castShadow){let se=N.shadow,ne=t.get(N);ne.shadowIntensity=se.intensity,ne.shadowBias=se.bias,ne.shadowNormalBias=se.normalBias,ne.shadowRadius=se.radius,ne.shadowMapSize=se.mapSize,i.directionalShadow[u]=ne,i.directionalShadowMap[u]=K,i.directionalShadowMatrix[u]=N.shadow.matrix,m++}i.directional[u]=q,u++}else if(N.isSpotLight){let q=e.get(N);q.position.setFromMatrixPosition(N.matrixWorld),q.color.copy(F).multiplyScalar(H),q.distance=V,q.coneCos=Math.cos(N.angle),q.penumbraCos=Math.cos(N.angle*(1-N.penumbra)),q.decay=N.decay,i.spot[p]=q;let se=N.shadow;if(N.map&&(i.spotLightMap[b]=N.map,b++,se.updateMatrices(N),N.castShadow&&y++),i.spotLightMatrix[p]=se.matrix,N.castShadow){let ne=t.get(N);ne.shadowIntensity=se.intensity,ne.shadowBias=se.bias,ne.shadowNormalBias=se.normalBias,ne.shadowRadius=se.radius,ne.shadowMapSize=se.mapSize,i.spotShadow[p]=ne,i.spotShadowMap[p]=K,g++}p++}else if(N.isRectAreaLight){let q=e.get(N);q.color.copy(F).multiplyScalar(H),q.halfWidth.set(.5*N.width,0,0),q.halfHeight.set(0,.5*N.height,0),i.rectArea[f]=q,f++}else if(N.isPointLight){let q=e.get(N);if(q.color.copy(N.color).multiplyScalar(N.intensity),q.distance=N.distance,q.decay=N.decay,N.castShadow){let se=N.shadow,ne=t.get(N);ne.shadowIntensity=se.intensity,ne.shadowBias=se.bias,ne.shadowNormalBias=se.normalBias,ne.shadowRadius=se.radius,ne.shadowMapSize=se.mapSize,ne.shadowCameraNear=se.camera.near,ne.shadowCameraFar=se.camera.far,i.pointShadow[d]=ne,i.pointShadowMap[d]=K,i.pointShadowMatrix[d]=N.shadow.matrix,v++}i.point[d]=q,d++}else if(N.isHemisphereLight){let q=e.get(N);q.skyColor.copy(N.color).multiplyScalar(H),q.groundColor.copy(N.groundColor).multiplyScalar(H),i.hemi[x]=q,x++}}f>0&&(a.has("OES_texture_float_linear")===!0?(i.rectAreaLTC1=ye.LTC_FLOAT_1,i.rectAreaLTC2=ye.LTC_FLOAT_2):(i.rectAreaLTC1=ye.LTC_HALF_1,i.rectAreaLTC2=ye.LTC_HALF_2)),i.ambient[0]=l,i.ambient[1]=c,i.ambient[2]=h;let T=i.hash;T.directionalLength===u&&T.pointLength===d&&T.spotLength===p&&T.rectAreaLength===f&&T.hemiLength===x&&T.numDirectionalShadows===m&&T.numPointShadows===v&&T.numSpotShadows===g&&T.numSpotMaps===b&&T.numLightProbes===w||(i.directional.length=u,i.spot.length=p,i.rectArea.length=f,i.point.length=d,i.hemi.length=x,i.directionalShadow.length=m,i.directionalShadowMap.length=m,i.pointShadow.length=v,i.pointShadowMap.length=v,i.spotShadow.length=g,i.spotShadowMap.length=g,i.directionalShadowMatrix.length=m,i.pointShadowMatrix.length=v,i.spotLightMatrix.length=g+b-y,i.spotLightMap.length=b,i.numSpotLightShadowsWithMaps=y,i.numLightProbes=w,T.directionalLength=u,T.pointLength=d,T.spotLength=p,T.rectAreaLength=f,T.hemiLength=x,T.numDirectionalShadows=m,T.numPointShadows=v,T.numSpotShadows=g,T.numSpotMaps=b,T.numLightProbes=w,i.version=Nf++)},setupView:function(o,l){let c=0,h=0,u=0,d=0,p=0,f=l.matrixWorldInverse;for(let x=0,m=o.length;x<m;x++){let v=o[x];if(v.isDirectionalLight){let g=i.directional[c];g.direction.setFromMatrixPosition(v.matrixWorld),n.setFromMatrixPosition(v.target.matrixWorld),g.direction.sub(n),g.direction.transformDirection(f),c++}else if(v.isSpotLight){let g=i.spot[u];g.position.setFromMatrixPosition(v.matrixWorld),g.position.applyMatrix4(f),g.direction.setFromMatrixPosition(v.matrixWorld),n.setFromMatrixPosition(v.target.matrixWorld),g.direction.sub(n),g.direction.transformDirection(f),u++}else if(v.isRectAreaLight){let g=i.rectArea[d];g.position.setFromMatrixPosition(v.matrixWorld),g.position.applyMatrix4(f),s.identity(),r.copy(v.matrixWorld),r.premultiply(f),s.extractRotation(r),g.halfWidth.set(.5*v.width,0,0),g.halfHeight.set(0,.5*v.height,0),g.halfWidth.applyMatrix4(s),g.halfHeight.applyMatrix4(s),d++}else if(v.isPointLight){let g=i.point[h];g.position.setFromMatrixPosition(v.matrixWorld),g.position.applyMatrix4(f),h++}else if(v.isHemisphereLight){let g=i.hemi[p];g.direction.setFromMatrixPosition(v.matrixWorld),g.direction.transformDirection(f),p++}}},state:i}}function su(a){let e=new Of(a),t=[],i=[],n={lightsArray:t,shadowsArray:i,camera:null,lights:e,transmissionRenderTarget:{}};return{init:function(r){n.camera=r,t.length=0,i.length=0},state:n,setupLights:function(){e.setup(t)},setupLightsView:function(r){e.setupView(t,r)},pushLight:function(r){t.push(r)},pushShadow:function(r){i.push(r)}}}function Ff(a){let e=new WeakMap;return{get:function(t,i=0){let n=e.get(t),r;return n===void 0?(r=new su(a),e.set(t,[r])):i>=n.length?(r=new su(a),n.push(r)):r=n[i],r},dispose:function(){e=new WeakMap}}}var pr=class extends Vi{static get type(){return"MeshDepthMaterial"}constructor(e){super(),this.isMeshDepthMaterial=!0,this.depthPacking=3200,this.map=null,this.alphaMap=null,this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.wireframe=!1,this.wireframeLinewidth=1,this.setValues(e)}copy(e){return super.copy(e),this.depthPacking=e.depthPacking,this.map=e.map,this.alphaMap=e.alphaMap,this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this}},Zl=class extends Vi{static get type(){return"MeshDistanceMaterial"}constructor(e){super(),this.isMeshDistanceMaterial=!0,this.map=null,this.alphaMap=null,this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.setValues(e)}copy(e){return super.copy(e),this.map=e.map,this.alphaMap=e.alphaMap,this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this}};function Bf(a,e,t){let i=new Aa,n=new de,r=new de,s=new lt,o=new pr({depthPacking:3201}),l=new Zl,c={},h=t.maxTextureSize,u={[Td]:1,[ka]:0,[zt]:2},d=new Jt({defines:{VSM_SAMPLES:8},uniforms:{shadow_pass:{value:null},resolution:{value:new de},radius:{value:4}},vertexShader:`void main() {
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
}`}),p=d.clone();p.defines.HORIZONTAL_PASS=1;let f=new at;f.setAttribute("position",new Tt(new Float32Array([-1,-1,.5,3,-1,.5,-1,3,.5]),3));let x=new Ne(f,d),m=this;this.enabled=!1,this.autoUpdate=!0,this.needsUpdate=!1,this.type=1;let v=this.type;function g(T,I){let D=e.update(x);d.defines.VSM_SAMPLES!==T.blurSamples&&(d.defines.VSM_SAMPLES=T.blurSamples,p.defines.VSM_SAMPLES=T.blurSamples,d.needsUpdate=!0,p.needsUpdate=!0),T.mapPass===null&&(T.mapPass=new Li(n.x,n.y)),d.uniforms.shadow_pass.value=T.map.texture,d.uniforms.resolution.value=T.mapSize,d.uniforms.radius.value=T.radius,a.setRenderTarget(T.mapPass),a.clear(),a.renderBufferDirect(I,null,D,d,x,null),p.uniforms.shadow_pass.value=T.mapPass.texture,p.uniforms.resolution.value=T.mapSize,p.uniforms.radius.value=T.radius,a.setRenderTarget(T.map),a.clear(),a.renderBufferDirect(I,null,D,p,x,null)}function b(T,I,D,N){let F=null,H=D.isPointLight===!0?T.customDistanceMaterial:T.customDepthMaterial;if(H!==void 0)F=H;else if(F=D.isPointLight===!0?l:o,a.localClippingEnabled&&I.clipShadows===!0&&Array.isArray(I.clippingPlanes)&&I.clippingPlanes.length!==0||I.displacementMap&&I.displacementScale!==0||I.alphaMap&&I.alphaTest>0||I.map&&I.alphaTest>0){let V=F.uuid,K=I.uuid,q=c[V];q===void 0&&(q={},c[V]=q);let se=q[K];se===void 0&&(se=F.clone(),q[K]=se,I.addEventListener("dispose",w)),F=se}return F.visible=I.visible,F.wireframe=I.wireframe,F.side=N===3?I.shadowSide!==null?I.shadowSide:I.side:I.shadowSide!==null?I.shadowSide:u[I.side],F.alphaMap=I.alphaMap,F.alphaTest=I.alphaTest,F.map=I.map,F.clipShadows=I.clipShadows,F.clippingPlanes=I.clippingPlanes,F.clipIntersection=I.clipIntersection,F.displacementMap=I.displacementMap,F.displacementScale=I.displacementScale,F.displacementBias=I.displacementBias,F.wireframeLinewidth=I.wireframeLinewidth,F.linewidth=I.linewidth,D.isPointLight===!0&&F.isMeshDistanceMaterial===!0&&(a.properties.get(F).light=D),F}function y(T,I,D,N,F){if(T.visible===!1)return;if(T.layers.test(I.layers)&&(T.isMesh||T.isLine||T.isPoints)&&(T.castShadow||T.receiveShadow&&F===3)&&(!T.frustumCulled||i.intersectsObject(T))){T.modelViewMatrix.multiplyMatrices(D.matrixWorldInverse,T.matrixWorld);let V=e.update(T),K=T.material;if(Array.isArray(K)){let q=V.groups;for(let se=0,ne=q.length;se<ne;se++){let ue=q[se],pe=K[ue.materialIndex];if(pe&&pe.visible){let oe=b(T,pe,N,F);T.onBeforeShadow(a,T,I,D,V,oe,ue),a.renderBufferDirect(D,null,V,oe,T,ue),T.onAfterShadow(a,T,I,D,V,oe,ue)}}}else if(K.visible){let q=b(T,K,N,F);T.onBeforeShadow(a,T,I,D,V,q,null),a.renderBufferDirect(D,null,V,q,T,null),T.onAfterShadow(a,T,I,D,V,q,null)}}let H=T.children;for(let V=0,K=H.length;V<K;V++)y(H[V],I,D,N,F)}function w(T){T.target.removeEventListener("dispose",w);for(let I in c){let D=c[I],N=T.target.uuid;N in D&&(D[N].dispose(),delete D[N])}}this.render=function(T,I,D){if(m.enabled===!1||m.autoUpdate===!1&&m.needsUpdate===!1||T.length===0)return;let N=a.getRenderTarget(),F=a.getActiveCubeFace(),H=a.getActiveMipmapLevel(),V=a.state;V.setBlending(0),V.buffers.color.setClear(1,1,1,1),V.buffers.depth.setTest(!0),V.setScissorTest(!1);let K=v!==3&&this.type===3,q=v===3&&this.type!==3;for(let se=0,ne=T.length;se<ne;se++){let ue=T[se],pe=ue.shadow;if(pe===void 0){console.warn("THREE.WebGLShadowMap:",ue,"has no shadow.");continue}if(pe.autoUpdate===!1&&pe.needsUpdate===!1)continue;n.copy(pe.mapSize);let oe=pe.getFrameExtents();if(n.multiply(oe),r.copy(pe.mapSize),(n.x>h||n.y>h)&&(n.x>h&&(r.x=Math.floor(h/oe.x),n.x=r.x*oe.x,pe.mapSize.x=r.x),n.y>h&&(r.y=Math.floor(h/oe.y),n.y=r.y*oe.y,pe.mapSize.y=r.y)),pe.map===null||K===!0||q===!0){let re=this.type!==3?{minFilter:Ci,magFilter:Ci}:{};pe.map!==null&&pe.map.dispose(),pe.map=new Li(n.x,n.y,re),pe.map.texture.name=ue.name+".shadowMap",pe.camera.updateProjectionMatrix()}a.setRenderTarget(pe.map),a.clear();let Pe=pe.getViewportCount();for(let re=0;re<Pe;re++){let G=pe.getViewport(re);s.set(r.x*G.x,r.y*G.y,r.x*G.z,r.y*G.w),V.viewport(s),pe.updateMatrices(ue,re),i=pe.getFrustum(),y(I,D,pe.camera,ue,this.type)}pe.isPointLightShadow!==!0&&this.type===3&&g(pe,D),pe.needsUpdate=!1}v=this.type,m.needsUpdate=!1,a.setRenderTarget(N,F,H)}}var Gf={[Bd]:1,[Vd]:6,[qd]:7,[Hd]:5,[Gd]:0,[jd]:2,[Xd]:4,[Wd]:3};function Vf(a,e){let t=new function(){let S=!1,P=new lt,O=null,te=new lt(0,0,0,0);return{setMask:function(B){O===B||S||(a.colorMask(B,B,B,B),O=B)},setLocked:function(B){S=B},setClear:function(B,ae,Y,he,Se){Se===!0&&(B*=he,ae*=he,Y*=he),P.set(B,ae,Y,he),te.equals(P)===!1&&(a.clearColor(B,ae,Y,he),te.copy(P))},reset:function(){S=!1,O=null,te.set(-1,0,0,0)}}},i=new function(){let S=!1,P=!1,O=null,te=null,B=null;return{setReversed:function(ae){if(P!==ae){let Y=e.get("EXT_clip_control");P?Y.clipControlEXT(Y.LOWER_LEFT_EXT,Y.ZERO_TO_ONE_EXT):Y.clipControlEXT(Y.LOWER_LEFT_EXT,Y.NEGATIVE_ONE_TO_ONE_EXT);let he=B;B=null,this.setClear(he)}P=ae},getReversed:function(){return P},setTest:function(ae){ae?ee(a.DEPTH_TEST):ie(a.DEPTH_TEST)},setMask:function(ae){O===ae||S||(a.depthMask(ae),O=ae)},setFunc:function(ae){if(P&&(ae=Gf[ae]),te!==ae){switch(ae){case 0:a.depthFunc(a.NEVER);break;case 1:a.depthFunc(a.ALWAYS);break;case 2:a.depthFunc(a.LESS);break;case 3:default:a.depthFunc(a.LEQUAL);break;case 4:a.depthFunc(a.EQUAL);break;case 5:a.depthFunc(a.GEQUAL);break;case 6:a.depthFunc(a.GREATER);break;case 7:a.depthFunc(a.NOTEQUAL)}te=ae}},setLocked:function(ae){S=ae},setClear:function(ae){B!==ae&&(P&&(ae=1-ae),a.clearDepth(ae),B=ae)},reset:function(){S=!1,O=null,te=null,B=null,P=!1}}},n=new function(){let S=!1,P=null,O=null,te=null,B=null,ae=null,Y=null,he=null,Se=null;return{setTest:function(we){S||(we?ee(a.STENCIL_TEST):ie(a.STENCIL_TEST))},setMask:function(we){P===we||S||(a.stencilMask(we),P=we)},setFunc:function(we,Ae,Ue){O===we&&te===Ae&&B===Ue||(a.stencilFunc(we,Ae,Ue),O=we,te=Ae,B=Ue)},setOp:function(we,Ae,Ue){ae===we&&Y===Ae&&he===Ue||(a.stencilOp(we,Ae,Ue),ae=we,Y=Ae,he=Ue)},setLocked:function(we){S=we},setClear:function(we){Se!==we&&(a.clearStencil(we),Se=we)},reset:function(){S=!1,P=null,O=null,te=null,B=null,ae=null,Y=null,he=null,Se=null}}},r=new WeakMap,s=new WeakMap,o={},l={},c=new WeakMap,h=[],u=null,d=!1,p=null,f=null,x=null,m=null,v=null,g=null,b=null,y=new me(0,0,0),w=0,T=!1,I=null,D=null,N=null,F=null,H=null,V=a.getParameter(a.MAX_COMBINED_TEXTURE_IMAGE_UNITS),K=!1,q=0,se=a.getParameter(a.VERSION);se.indexOf("WebGL")!==-1?(q=parseFloat(/^WebGL (\d)/.exec(se)[1]),K=q>=1):se.indexOf("OpenGL ES")!==-1&&(q=parseFloat(/^OpenGL ES (\d)/.exec(se)[1]),K=q>=2);let ne=null,ue={},pe=a.getParameter(a.SCISSOR_BOX),oe=a.getParameter(a.VIEWPORT),Pe=new lt().fromArray(pe),re=new lt().fromArray(oe);function G(S,P,O,te){let B=new Uint8Array(4),ae=a.createTexture();a.bindTexture(S,ae),a.texParameteri(S,a.TEXTURE_MIN_FILTER,a.NEAREST),a.texParameteri(S,a.TEXTURE_MAG_FILTER,a.NEAREST);for(let Y=0;Y<O;Y++)S===a.TEXTURE_3D||S===a.TEXTURE_2D_ARRAY?a.texImage3D(P,0,a.RGBA,1,1,te,0,a.RGBA,a.UNSIGNED_BYTE,B):a.texImage2D(P+Y,0,a.RGBA,1,1,0,a.RGBA,a.UNSIGNED_BYTE,B);return ae}let Q={};function ee(S){o[S]!==!0&&(a.enable(S),o[S]=!0)}function ie(S){o[S]!==!1&&(a.disable(S),o[S]=!1)}Q[a.TEXTURE_2D]=G(a.TEXTURE_2D,a.TEXTURE_2D,1),Q[a.TEXTURE_CUBE_MAP]=G(a.TEXTURE_CUBE_MAP,a.TEXTURE_CUBE_MAP_POSITIVE_X,6),Q[a.TEXTURE_2D_ARRAY]=G(a.TEXTURE_2D_ARRAY,a.TEXTURE_2D_ARRAY,1,1),Q[a.TEXTURE_3D]=G(a.TEXTURE_3D,a.TEXTURE_3D,1,1),t.setClear(0,0,0,1),i.setClear(1),n.setClear(0),ee(a.DEPTH_TEST),i.setFunc(3),L(!1),R(1),ee(a.CULL_FACE),C(0);let _={[an]:a.FUNC_ADD,[Ed]:a.FUNC_SUBTRACT,[Ad]:a.FUNC_REVERSE_SUBTRACT};_[103]=a.MIN,_[104]=a.MAX;let M={[Rd]:a.ZERO,[to]:a.ONE,[Cd]:a.SRC_COLOR,[sl]:a.SRC_ALPHA,[Ud]:a.SRC_ALPHA_SATURATE,[kd]:a.DST_COLOR,[Ld]:a.DST_ALPHA,[Pd]:a.ONE_MINUS_SRC_COLOR,[ol]:a.ONE_MINUS_SRC_ALPHA,[Dd]:a.ONE_MINUS_DST_COLOR,[Id]:a.ONE_MINUS_DST_ALPHA,[Nd]:a.CONSTANT_COLOR,[zd]:a.ONE_MINUS_CONSTANT_COLOR,[Od]:a.CONSTANT_ALPHA,[Fd]:a.ONE_MINUS_CONSTANT_ALPHA};function C(S,P,O,te,B,ae,Y,he,Se,we){if(S!==0){if(d===!1&&(ee(a.BLEND),d=!0),S===5)B=B||P,ae=ae||O,Y=Y||te,P===f&&B===v||(a.blendEquationSeparate(_[P],_[B]),f=P,v=B),O===x&&te===m&&ae===g&&Y===b||(a.blendFuncSeparate(M[O],M[te],M[ae],M[Y]),x=O,m=te,g=ae,b=Y),he.equals(y)!==!1&&Se===w||(a.blendColor(he.r,he.g,he.b,Se),y.copy(he),w=Se),p=S,T=!1;else if(S!==p||we!==T){if(f===an&&v===an||(a.blendEquation(a.FUNC_ADD),f=an,v=an),we)switch(S){case 1:a.blendFuncSeparate(a.ONE,a.ONE_MINUS_SRC_ALPHA,a.ONE,a.ONE_MINUS_SRC_ALPHA);break;case 2:a.blendFunc(a.ONE,a.ONE);break;case 3:a.blendFuncSeparate(a.ZERO,a.ONE_MINUS_SRC_COLOR,a.ZERO,a.ONE);break;case 4:a.blendFuncSeparate(a.ZERO,a.SRC_COLOR,a.ZERO,a.SRC_ALPHA);break;default:console.error("THREE.WebGLState: Invalid blending: ",S)}else switch(S){case 1:a.blendFuncSeparate(a.SRC_ALPHA,a.ONE_MINUS_SRC_ALPHA,a.ONE,a.ONE_MINUS_SRC_ALPHA);break;case 2:a.blendFunc(a.SRC_ALPHA,a.ONE);break;case 3:a.blendFuncSeparate(a.ZERO,a.ONE_MINUS_SRC_COLOR,a.ZERO,a.ONE);break;case 4:a.blendFunc(a.ZERO,a.SRC_COLOR);break;default:console.error("THREE.WebGLState: Invalid blending: ",S)}x=null,m=null,g=null,b=null,y.set(0,0,0),w=0,p=S,T=we}}else d===!0&&(ie(a.BLEND),d=!1)}function L(S){I!==S&&(S?a.frontFace(a.CW):a.frontFace(a.CCW),I=S)}function R(S){S!==0?(ee(a.CULL_FACE),S!==D&&(S===1?a.cullFace(a.BACK):S===2?a.cullFace(a.FRONT):a.cullFace(a.FRONT_AND_BACK))):ie(a.CULL_FACE),D=S}function k(S,P,O){S?(ee(a.POLYGON_OFFSET_FILL),F===P&&H===O||(a.polygonOffset(P,O),F=P,H=O)):ie(a.POLYGON_OFFSET_FILL)}return{buffers:{color:t,depth:i,stencil:n},enable:ee,disable:ie,bindFramebuffer:function(S,P){return l[S]!==P&&(a.bindFramebuffer(S,P),l[S]=P,S===a.DRAW_FRAMEBUFFER&&(l[a.FRAMEBUFFER]=P),S===a.FRAMEBUFFER&&(l[a.DRAW_FRAMEBUFFER]=P),!0)},drawBuffers:function(S,P){let O=h,te=!1;if(S){O=c.get(P),O===void 0&&(O=[],c.set(P,O));let B=S.textures;if(O.length!==B.length||O[0]!==a.COLOR_ATTACHMENT0){for(let ae=0,Y=B.length;ae<Y;ae++)O[ae]=a.COLOR_ATTACHMENT0+ae;O.length=B.length,te=!0}}else O[0]!==a.BACK&&(O[0]=a.BACK,te=!0);te&&a.drawBuffers(O)},useProgram:function(S){return u!==S&&(a.useProgram(S),u=S,!0)},setBlending:C,setMaterial:function(S,P){S.side===2?ie(a.CULL_FACE):ee(a.CULL_FACE);let O=S.side===1;P&&(O=!O),L(O),S.blending===1&&S.transparent===!1?C(0):C(S.blending,S.blendEquation,S.blendSrc,S.blendDst,S.blendEquationAlpha,S.blendSrcAlpha,S.blendDstAlpha,S.blendColor,S.blendAlpha,S.premultipliedAlpha),i.setFunc(S.depthFunc),i.setTest(S.depthTest),i.setMask(S.depthWrite),t.setMask(S.colorWrite);let te=S.stencilWrite;n.setTest(te),te&&(n.setMask(S.stencilWriteMask),n.setFunc(S.stencilFunc,S.stencilRef,S.stencilFuncMask),n.setOp(S.stencilFail,S.stencilZFail,S.stencilZPass)),k(S.polygonOffset,S.polygonOffsetFactor,S.polygonOffsetUnits),S.alphaToCoverage===!0?ee(a.SAMPLE_ALPHA_TO_COVERAGE):ie(a.SAMPLE_ALPHA_TO_COVERAGE)},setFlipSided:L,setCullFace:R,setLineWidth:function(S){S!==N&&(K&&a.lineWidth(S),N=S)},setPolygonOffset:k,setScissorTest:function(S){S?ee(a.SCISSOR_TEST):ie(a.SCISSOR_TEST)},activeTexture:function(S){S===void 0&&(S=a.TEXTURE0+V-1),ne!==S&&(a.activeTexture(S),ne=S)},bindTexture:function(S,P,O){O===void 0&&(O=ne===null?a.TEXTURE0+V-1:ne);let te=ue[O];te===void 0&&(te={type:void 0,texture:void 0},ue[O]=te),te.type===S&&te.texture===P||(ne!==O&&(a.activeTexture(O),ne=O),a.bindTexture(S,P||Q[S]),te.type=S,te.texture=P)},unbindTexture:function(){let S=ue[ne];S!==void 0&&S.type!==void 0&&(a.bindTexture(S.type,null),S.type=void 0,S.texture=void 0)},compressedTexImage2D:function(){try{a.compressedTexImage2D.apply(a,arguments)}catch(S){console.error("THREE.WebGLState:",S)}},compressedTexImage3D:function(){try{a.compressedTexImage3D.apply(a,arguments)}catch(S){console.error("THREE.WebGLState:",S)}},texImage2D:function(){try{a.texImage2D.apply(a,arguments)}catch(S){console.error("THREE.WebGLState:",S)}},texImage3D:function(){try{a.texImage3D.apply(a,arguments)}catch(S){console.error("THREE.WebGLState:",S)}},updateUBOMapping:function(S,P){let O=s.get(P);O===void 0&&(O=new WeakMap,s.set(P,O));let te=O.get(S);te===void 0&&(te=a.getUniformBlockIndex(P,S.name),O.set(S,te))},uniformBlockBinding:function(S,P){let O=s.get(P).get(S);r.get(P)!==O&&(a.uniformBlockBinding(P,O,S.__bindingPointIndex),r.set(P,O))},texStorage2D:function(){try{a.texStorage2D.apply(a,arguments)}catch(S){console.error("THREE.WebGLState:",S)}},texStorage3D:function(){try{a.texStorage3D.apply(a,arguments)}catch(S){console.error("THREE.WebGLState:",S)}},texSubImage2D:function(){try{a.texSubImage2D.apply(a,arguments)}catch(S){console.error("THREE.WebGLState:",S)}},texSubImage3D:function(){try{a.texSubImage3D.apply(a,arguments)}catch(S){console.error("THREE.WebGLState:",S)}},compressedTexSubImage2D:function(){try{a.compressedTexSubImage2D.apply(a,arguments)}catch(S){console.error("THREE.WebGLState:",S)}},compressedTexSubImage3D:function(){try{a.compressedTexSubImage3D.apply(a,arguments)}catch(S){console.error("THREE.WebGLState:",S)}},scissor:function(S){Pe.equals(S)===!1&&(a.scissor(S.x,S.y,S.z,S.w),Pe.copy(S))},viewport:function(S){re.equals(S)===!1&&(a.viewport(S.x,S.y,S.z,S.w),re.copy(S))},reset:function(){a.disable(a.BLEND),a.disable(a.CULL_FACE),a.disable(a.DEPTH_TEST),a.disable(a.POLYGON_OFFSET_FILL),a.disable(a.SCISSOR_TEST),a.disable(a.STENCIL_TEST),a.disable(a.SAMPLE_ALPHA_TO_COVERAGE),a.blendEquation(a.FUNC_ADD),a.blendFunc(a.ONE,a.ZERO),a.blendFuncSeparate(a.ONE,a.ZERO,a.ONE,a.ZERO),a.blendColor(0,0,0,0),a.colorMask(!0,!0,!0,!0),a.clearColor(0,0,0,0),a.depthMask(!0),a.depthFunc(a.LESS),i.setReversed(!1),a.clearDepth(1),a.stencilMask(4294967295),a.stencilFunc(a.ALWAYS,0,4294967295),a.stencilOp(a.KEEP,a.KEEP,a.KEEP),a.clearStencil(0),a.cullFace(a.BACK),a.frontFace(a.CCW),a.polygonOffset(0,0),a.activeTexture(a.TEXTURE0),a.bindFramebuffer(a.FRAMEBUFFER,null),a.bindFramebuffer(a.DRAW_FRAMEBUFFER,null),a.bindFramebuffer(a.READ_FRAMEBUFFER,null),a.useProgram(null),a.lineWidth(1),a.scissor(0,0,a.canvas.width,a.canvas.height),a.viewport(0,0,a.canvas.width,a.canvas.height),o={},ne=null,ue={},l={},c=new WeakMap,h=[],u=null,d=!1,p=null,f=null,x=null,m=null,v=null,g=null,b=null,y=new me(0,0,0),w=0,T=!1,I=null,D=null,N=null,F=null,H=null,Pe.set(0,0,a.canvas.width,a.canvas.height),re.set(0,0,a.canvas.width,a.canvas.height),t.reset(),i.reset(),n.reset()}}}function ou(a,e,t,i){let n=(function(r){switch(r){case yn:case Lu:return{byteLength:1,components:1};case cr:case Iu:case Yn:return{byteLength:2,components:1};case Dc:case Uc:return{byteLength:2,components:4};case Gn:case kc:case Fi:return{byteLength:4,components:1};case ku:return{byteLength:4,components:3}}throw new Error(`Unknown texture type ${r}.`)})(i);switch(t){case Du:case Uu:return a*e;case Nu:return a*e*2;case Nc:case zc:return a*e/n.components*n.byteLength;case zu:case Oc:return a*e*2/n.components*n.byteLength;case no:return a*e*3/n.components*n.byteLength;case Bi:case Fc:return a*e*4/n.components*n.byteLength;case _s:case Ms:return Math.floor((a+3)/4)*Math.floor((e+3)/4)*8;case Ss:case ws:return Math.floor((a+3)/4)*Math.floor((e+3)/4)*16;case dl:case fl:return Math.max(a,16)*Math.max(e,8)/4;case ul:case pl:return Math.max(a,8)*Math.max(e,8)/2;case ml:case gl:return Math.floor((a+3)/4)*Math.floor((e+3)/4)*8;case vl:case bl:return Math.floor((a+3)/4)*Math.floor((e+3)/4)*16;case xl:return Math.floor((a+4)/5)*Math.floor((e+3)/4)*16;case yl:return Math.floor((a+4)/5)*Math.floor((e+4)/5)*16;case _l:return Math.floor((a+5)/6)*Math.floor((e+4)/5)*16;case Ml:return Math.floor((a+5)/6)*Math.floor((e+5)/6)*16;case Sl:return Math.floor((a+7)/8)*Math.floor((e+4)/5)*16;case wl:return Math.floor((a+7)/8)*Math.floor((e+5)/6)*16;case Tl:return Math.floor((a+7)/8)*Math.floor((e+7)/8)*16;case El:return Math.floor((a+9)/10)*Math.floor((e+4)/5)*16;case Al:return Math.floor((a+9)/10)*Math.floor((e+5)/6)*16;case Rl:return Math.floor((a+9)/10)*Math.floor((e+7)/8)*16;case Cl:return Math.floor((a+9)/10)*Math.floor((e+9)/10)*16;case Pl:return Math.floor((a+11)/12)*Math.floor((e+9)/10)*16;case Ll:return Math.floor((a+11)/12)*Math.floor((e+11)/12)*16;case Ts:case Il:case kl:return Math.ceil(a/4)*Math.ceil(e/4)*16;case Ou:case Dl:return Math.ceil(a/4)*Math.ceil(e/4)*8;case Ul:case Nl:return Math.ceil(a/4)*Math.ceil(e/4)*16}throw new Error(`Unable to determine texture byte length for ${t} format.`)}function Hf(a,e,t,i,n,r,s){let o=e.has("WEBGL_multisampled_render_to_texture")?e.get("WEBGL_multisampled_render_to_texture"):null,l=typeof navigator<"u"&&/OculusBrowser/g.test(navigator.userAgent),c=new de,h=new WeakMap,u,d=new WeakMap,p=!1;try{p=typeof OffscreenCanvas<"u"&&new OffscreenCanvas(1,1).getContext("2d")!==null}catch{}function f(_,M){return p?new OffscreenCanvas(_,M):ur("canvas")}function x(_,M,C){let L=1,R=ie(_);if((R.width>C||R.height>C)&&(L=C/Math.max(R.width,R.height)),L<1){if(typeof HTMLImageElement<"u"&&_ instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&_ instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&_ instanceof ImageBitmap||typeof VideoFrame<"u"&&_ instanceof VideoFrame){let k=Math.floor(L*R.width),S=Math.floor(L*R.height);u===void 0&&(u=f(k,S));let P=M?f(k,S):u;return P.width=k,P.height=S,P.getContext("2d").drawImage(_,0,0,k,S),console.warn("THREE.WebGLRenderer: Texture has been resized from ("+R.width+"x"+R.height+") to ("+k+"x"+S+")."),P}return"data"in _&&console.warn("THREE.WebGLRenderer: Image in DataTexture is too big ("+R.width+"x"+R.height+")."),_}return _}function m(_){return _.generateMipmaps}function v(_){a.generateMipmap(_)}function g(_){return _.isWebGLCubeRenderTarget?a.TEXTURE_CUBE_MAP:_.isWebGL3DRenderTarget?a.TEXTURE_3D:_.isWebGLArrayRenderTarget||_.isCompressedArrayTexture?a.TEXTURE_2D_ARRAY:a.TEXTURE_2D}function b(_,M,C,L,R=!1){if(_!==null){if(a[_]!==void 0)return a[_];console.warn("THREE.WebGLRenderer: Attempt to use non-existing WebGL internal format '"+_+"'")}let k=M;if(M===a.RED&&(C===a.FLOAT&&(k=a.R32F),C===a.HALF_FLOAT&&(k=a.R16F),C===a.UNSIGNED_BYTE&&(k=a.R8)),M===a.RED_INTEGER&&(C===a.UNSIGNED_BYTE&&(k=a.R8UI),C===a.UNSIGNED_SHORT&&(k=a.R16UI),C===a.UNSIGNED_INT&&(k=a.R32UI),C===a.BYTE&&(k=a.R8I),C===a.SHORT&&(k=a.R16I),C===a.INT&&(k=a.R32I)),M===a.RG&&(C===a.FLOAT&&(k=a.RG32F),C===a.HALF_FLOAT&&(k=a.RG16F),C===a.UNSIGNED_BYTE&&(k=a.RG8)),M===a.RG_INTEGER&&(C===a.UNSIGNED_BYTE&&(k=a.RG8UI),C===a.UNSIGNED_SHORT&&(k=a.RG16UI),C===a.UNSIGNED_INT&&(k=a.RG32UI),C===a.BYTE&&(k=a.RG8I),C===a.SHORT&&(k=a.RG16I),C===a.INT&&(k=a.RG32I)),M===a.RGB_INTEGER&&(C===a.UNSIGNED_BYTE&&(k=a.RGB8UI),C===a.UNSIGNED_SHORT&&(k=a.RGB16UI),C===a.UNSIGNED_INT&&(k=a.RGB32UI),C===a.BYTE&&(k=a.RGB8I),C===a.SHORT&&(k=a.RGB16I),C===a.INT&&(k=a.RGB32I)),M===a.RGBA_INTEGER&&(C===a.UNSIGNED_BYTE&&(k=a.RGBA8UI),C===a.UNSIGNED_SHORT&&(k=a.RGBA16UI),C===a.UNSIGNED_INT&&(k=a.RGBA32UI),C===a.BYTE&&(k=a.RGBA8I),C===a.SHORT&&(k=a.RGBA16I),C===a.INT&&(k=a.RGBA32I)),M===a.RGB&&C===a.UNSIGNED_INT_5_9_9_9_REV&&(k=a.RGB9_E5),M===a.RGBA){let S=R?ao:rt.getTransfer(L);C===a.FLOAT&&(k=a.RGBA32F),C===a.HALF_FLOAT&&(k=a.RGBA16F),C===a.UNSIGNED_BYTE&&(k=S===ft?a.SRGB8_ALPHA8:a.RGBA8),C===a.UNSIGNED_SHORT_4_4_4_4&&(k=a.RGBA4),C===a.UNSIGNED_SHORT_5_5_5_1&&(k=a.RGB5_A1)}return k!==a.R16F&&k!==a.R32F&&k!==a.RG16F&&k!==a.RG32F&&k!==a.RGBA16F&&k!==a.RGBA32F||e.get("EXT_color_buffer_float"),k}function y(_,M){let C;return _?M===null||M===Gn||M===_a?C=a.DEPTH24_STENCIL8:M===Fi?C=a.DEPTH32F_STENCIL8:M===cr&&(C=a.DEPTH24_STENCIL8,console.warn("DepthTexture: 16 bit depth attachment is not supported with stencil. Using 24-bit attachment.")):M===null||M===Gn||M===_a?C=a.DEPTH_COMPONENT24:M===Fi?C=a.DEPTH_COMPONENT32F:M===cr&&(C=a.DEPTH_COMPONENT16),C}function w(_,M){return m(_)===!0||_.isFramebufferTexture&&_.minFilter!==Ci&&_.minFilter!==Ri?Math.log2(Math.max(M.width,M.height))+1:_.mipmaps!==void 0&&_.mipmaps.length>0?_.mipmaps.length:_.isCompressedTexture&&Array.isArray(_.image)?M.mipmaps.length:1}function T(_){let M=_.target;M.removeEventListener("dispose",T),(function(C){let L=i.get(C);if(L.__webglInit===void 0)return;let R=C.source,k=d.get(R);if(k){let S=k[L.__cacheKey];S.usedTimes--,S.usedTimes===0&&D(C),Object.keys(k).length===0&&d.delete(R)}i.remove(C)})(M),M.isVideoTexture&&h.delete(M)}function I(_){let M=_.target;M.removeEventListener("dispose",I),(function(C){let L=i.get(C);if(C.depthTexture&&(C.depthTexture.dispose(),i.remove(C.depthTexture)),C.isWebGLCubeRenderTarget)for(let k=0;k<6;k++){if(Array.isArray(L.__webglFramebuffer[k]))for(let S=0;S<L.__webglFramebuffer[k].length;S++)a.deleteFramebuffer(L.__webglFramebuffer[k][S]);else a.deleteFramebuffer(L.__webglFramebuffer[k]);L.__webglDepthbuffer&&a.deleteRenderbuffer(L.__webglDepthbuffer[k])}else{if(Array.isArray(L.__webglFramebuffer))for(let k=0;k<L.__webglFramebuffer.length;k++)a.deleteFramebuffer(L.__webglFramebuffer[k]);else a.deleteFramebuffer(L.__webglFramebuffer);if(L.__webglDepthbuffer&&a.deleteRenderbuffer(L.__webglDepthbuffer),L.__webglMultisampledFramebuffer&&a.deleteFramebuffer(L.__webglMultisampledFramebuffer),L.__webglColorRenderbuffer)for(let k=0;k<L.__webglColorRenderbuffer.length;k++)L.__webglColorRenderbuffer[k]&&a.deleteRenderbuffer(L.__webglColorRenderbuffer[k]);L.__webglDepthRenderbuffer&&a.deleteRenderbuffer(L.__webglDepthRenderbuffer)}let R=C.textures;for(let k=0,S=R.length;k<S;k++){let P=i.get(R[k]);P.__webglTexture&&(a.deleteTexture(P.__webglTexture),s.memory.textures--),i.remove(R[k])}i.remove(C)})(M)}function D(_){let M=i.get(_);a.deleteTexture(M.__webglTexture);let C=_.source;delete d.get(C)[M.__cacheKey],s.memory.textures--}let N=0;function F(_,M){let C=i.get(_);if(_.isVideoTexture&&(function(L){let R=s.render.frame;h.get(L)!==R&&(h.set(L,R),L.update())})(_),_.isRenderTargetTexture===!1&&_.version>0&&C.__version!==_.version){let L=_.image;if(L===null)console.warn("THREE.WebGLRenderer: Texture marked for update but no image data found.");else{if(L.complete!==!1)return void ne(C,_,M);console.warn("THREE.WebGLRenderer: Texture marked for update but image is incomplete")}}t.bindTexture(a.TEXTURE_2D,C.__webglTexture,a.TEXTURE0+M)}let H={[sn]:a.REPEAT,[lr]:a.CLAMP_TO_EDGE,[hl]:a.MIRRORED_REPEAT},V={[Ci]:a.NEAREST,[Kd]:a.NEAREST_MIPMAP_NEAREST,[Vr]:a.NEAREST_MIPMAP_LINEAR,[Ri]:a.LINEAR,[wo]:a.LINEAR_MIPMAP_NEAREST,[fa]:a.LINEAR_MIPMAP_LINEAR},K={[Yd]:a.NEVER,[ip]:a.ALWAYS,[Jd]:a.LESS,[$d]:a.LEQUAL,[Zd]:a.EQUAL,[tp]:a.GEQUAL,[Qd]:a.GREATER,[ep]:a.NOTEQUAL};function q(_,M){if(M.type!==Fi||e.has("OES_texture_float_linear")!==!1||M.magFilter!==Ri&&M.magFilter!==wo&&M.magFilter!==Vr&&M.magFilter!==fa&&M.minFilter!==Ri&&M.minFilter!==wo&&M.minFilter!==Vr&&M.minFilter!==fa||console.warn("THREE.WebGLRenderer: Unable to use linear filtering with floating point textures. OES_texture_float_linear not supported on this device."),a.texParameteri(_,a.TEXTURE_WRAP_S,H[M.wrapS]),a.texParameteri(_,a.TEXTURE_WRAP_T,H[M.wrapT]),_!==a.TEXTURE_3D&&_!==a.TEXTURE_2D_ARRAY||a.texParameteri(_,a.TEXTURE_WRAP_R,H[M.wrapR]),a.texParameteri(_,a.TEXTURE_MAG_FILTER,V[M.magFilter]),a.texParameteri(_,a.TEXTURE_MIN_FILTER,V[M.minFilter]),M.compareFunction&&(a.texParameteri(_,a.TEXTURE_COMPARE_MODE,a.COMPARE_REF_TO_TEXTURE),a.texParameteri(_,a.TEXTURE_COMPARE_FUNC,K[M.compareFunction])),e.has("EXT_texture_filter_anisotropic")===!0){if(M.magFilter===Ci||M.minFilter!==Vr&&M.minFilter!==fa||M.type===Fi&&e.has("OES_texture_float_linear")===!1)return;if(M.anisotropy>1||i.get(M).__currentAnisotropy){let C=e.get("EXT_texture_filter_anisotropic");a.texParameterf(_,C.TEXTURE_MAX_ANISOTROPY_EXT,Math.min(M.anisotropy,n.getMaxAnisotropy())),i.get(M).__currentAnisotropy=M.anisotropy}}}function se(_,M){let C=!1;_.__webglInit===void 0&&(_.__webglInit=!0,M.addEventListener("dispose",T));let L=M.source,R=d.get(L);R===void 0&&(R={},d.set(L,R));let k=(function(S){let P=[];return P.push(S.wrapS),P.push(S.wrapT),P.push(S.wrapR||0),P.push(S.magFilter),P.push(S.minFilter),P.push(S.anisotropy),P.push(S.internalFormat),P.push(S.format),P.push(S.type),P.push(S.generateMipmaps),P.push(S.premultiplyAlpha),P.push(S.flipY),P.push(S.unpackAlignment),P.push(S.colorSpace),P.join()})(M);if(k!==_.__cacheKey){R[k]===void 0&&(R[k]={texture:a.createTexture(),usedTimes:0},s.memory.textures++,C=!0),R[k].usedTimes++;let S=R[_.__cacheKey];S!==void 0&&(R[_.__cacheKey].usedTimes--,S.usedTimes===0&&D(M)),_.__cacheKey=k,_.__webglTexture=R[k].texture}return C}function ne(_,M,C){let L=a.TEXTURE_2D;(M.isDataArrayTexture||M.isCompressedArrayTexture)&&(L=a.TEXTURE_2D_ARRAY),M.isData3DTexture&&(L=a.TEXTURE_3D);let R=se(_,M),k=M.source;t.bindTexture(L,_.__webglTexture,a.TEXTURE0+C);let S=i.get(k);if(k.version!==S.__version||R===!0){t.activeTexture(a.TEXTURE0+C);let P=rt.getPrimaries(rt.workingColorSpace),O=M.colorSpace===pa?null:rt.getPrimaries(M.colorSpace),te=M.colorSpace===pa||P===O?a.NONE:a.BROWSER_DEFAULT_WEBGL;a.pixelStorei(a.UNPACK_FLIP_Y_WEBGL,M.flipY),a.pixelStorei(a.UNPACK_PREMULTIPLY_ALPHA_WEBGL,M.premultiplyAlpha),a.pixelStorei(a.UNPACK_ALIGNMENT,M.unpackAlignment),a.pixelStorei(a.UNPACK_COLORSPACE_CONVERSION_WEBGL,te);let B=x(M.image,!1,n.maxTextureSize);B=ee(M,B);let ae=r.convert(M.format,M.colorSpace),Y=r.convert(M.type),he,Se=b(M.internalFormat,ae,Y,M.colorSpace,M.isVideoTexture);q(L,M);let we=M.mipmaps,Ae=M.isVideoTexture!==!0,Ue=S.__version===void 0||R===!0,qe=k.dataReady,Be=w(M,B);if(M.isDepthTexture)Se=y(M.format===Ma,M.type),Ue&&(Ae?t.texStorage2D(a.TEXTURE_2D,1,Se,B.width,B.height):t.texImage2D(a.TEXTURE_2D,0,Se,B.width,B.height,0,ae,Y,null));else if(M.isDataTexture)if(we.length>0){Ae&&Ue&&t.texStorage2D(a.TEXTURE_2D,Be,Se,we[0].width,we[0].height);for(let _e=0,Ge=we.length;_e<Ge;_e++)he=we[_e],Ae?qe&&t.texSubImage2D(a.TEXTURE_2D,_e,0,0,he.width,he.height,ae,Y,he.data):t.texImage2D(a.TEXTURE_2D,_e,Se,he.width,he.height,0,ae,Y,he.data);M.generateMipmaps=!1}else Ae?(Ue&&t.texStorage2D(a.TEXTURE_2D,Be,Se,B.width,B.height),qe&&t.texSubImage2D(a.TEXTURE_2D,0,0,0,B.width,B.height,ae,Y,B.data)):t.texImage2D(a.TEXTURE_2D,0,Se,B.width,B.height,0,ae,Y,B.data);else if(M.isCompressedTexture)if(M.isCompressedArrayTexture){Ae&&Ue&&t.texStorage3D(a.TEXTURE_2D_ARRAY,Be,Se,we[0].width,we[0].height,B.depth);for(let _e=0,Ge=we.length;_e<Ge;_e++)if(he=we[_e],M.format!==Bi)if(ae!==null)if(Ae){if(qe)if(M.layerUpdates.size>0){let nt=ou(he.width,he.height,M.format,M.type);for(let le of M.layerUpdates){let J=he.data.subarray(le*nt/he.data.BYTES_PER_ELEMENT,(le+1)*nt/he.data.BYTES_PER_ELEMENT);t.compressedTexSubImage3D(a.TEXTURE_2D_ARRAY,_e,0,0,le,he.width,he.height,1,ae,J)}M.clearLayerUpdates()}else t.compressedTexSubImage3D(a.TEXTURE_2D_ARRAY,_e,0,0,0,he.width,he.height,B.depth,ae,he.data)}else t.compressedTexImage3D(a.TEXTURE_2D_ARRAY,_e,Se,he.width,he.height,B.depth,0,he.data,0,0);else console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .uploadTexture()");else Ae?qe&&t.texSubImage3D(a.TEXTURE_2D_ARRAY,_e,0,0,0,he.width,he.height,B.depth,ae,Y,he.data):t.texImage3D(a.TEXTURE_2D_ARRAY,_e,Se,he.width,he.height,B.depth,0,ae,Y,he.data)}else{Ae&&Ue&&t.texStorage2D(a.TEXTURE_2D,Be,Se,we[0].width,we[0].height);for(let _e=0,Ge=we.length;_e<Ge;_e++)he=we[_e],M.format!==Bi?ae!==null?Ae?qe&&t.compressedTexSubImage2D(a.TEXTURE_2D,_e,0,0,he.width,he.height,ae,he.data):t.compressedTexImage2D(a.TEXTURE_2D,_e,Se,he.width,he.height,0,he.data):console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .uploadTexture()"):Ae?qe&&t.texSubImage2D(a.TEXTURE_2D,_e,0,0,he.width,he.height,ae,Y,he.data):t.texImage2D(a.TEXTURE_2D,_e,Se,he.width,he.height,0,ae,Y,he.data)}else if(M.isDataArrayTexture)if(Ae){if(Ue&&t.texStorage3D(a.TEXTURE_2D_ARRAY,Be,Se,B.width,B.height,B.depth),qe)if(M.layerUpdates.size>0){let _e=ou(B.width,B.height,M.format,M.type);for(let Ge of M.layerUpdates){let nt=B.data.subarray(Ge*_e/B.data.BYTES_PER_ELEMENT,(Ge+1)*_e/B.data.BYTES_PER_ELEMENT);t.texSubImage3D(a.TEXTURE_2D_ARRAY,0,0,0,Ge,B.width,B.height,1,ae,Y,nt)}M.clearLayerUpdates()}else t.texSubImage3D(a.TEXTURE_2D_ARRAY,0,0,0,0,B.width,B.height,B.depth,ae,Y,B.data)}else t.texImage3D(a.TEXTURE_2D_ARRAY,0,Se,B.width,B.height,B.depth,0,ae,Y,B.data);else if(M.isData3DTexture)Ae?(Ue&&t.texStorage3D(a.TEXTURE_3D,Be,Se,B.width,B.height,B.depth),qe&&t.texSubImage3D(a.TEXTURE_3D,0,0,0,0,B.width,B.height,B.depth,ae,Y,B.data)):t.texImage3D(a.TEXTURE_3D,0,Se,B.width,B.height,B.depth,0,ae,Y,B.data);else if(M.isFramebufferTexture){if(Ue)if(Ae)t.texStorage2D(a.TEXTURE_2D,Be,Se,B.width,B.height);else{let _e=B.width,Ge=B.height;for(let nt=0;nt<Be;nt++)t.texImage2D(a.TEXTURE_2D,nt,Se,_e,Ge,0,ae,Y,null),_e>>=1,Ge>>=1}}else if(we.length>0){if(Ae&&Ue){let _e=ie(we[0]);t.texStorage2D(a.TEXTURE_2D,Be,Se,_e.width,_e.height)}for(let _e=0,Ge=we.length;_e<Ge;_e++)he=we[_e],Ae?qe&&t.texSubImage2D(a.TEXTURE_2D,_e,0,0,ae,Y,he):t.texImage2D(a.TEXTURE_2D,_e,Se,ae,Y,he);M.generateMipmaps=!1}else if(Ae){if(Ue){let _e=ie(B);t.texStorage2D(a.TEXTURE_2D,Be,Se,_e.width,_e.height)}qe&&t.texSubImage2D(a.TEXTURE_2D,0,0,0,ae,Y,B)}else t.texImage2D(a.TEXTURE_2D,0,Se,ae,Y,B);m(M)&&v(L),S.__version=k.version,M.onUpdate&&M.onUpdate(M)}_.__version=M.version}function ue(_,M,C,L,R,k){let S=r.convert(C.format,C.colorSpace),P=r.convert(C.type),O=b(C.internalFormat,S,P,C.colorSpace),te=i.get(M),B=i.get(C);if(B.__renderTarget=M,!te.__hasExternalTextures){let ae=Math.max(1,M.width>>k),Y=Math.max(1,M.height>>k);R===a.TEXTURE_3D||R===a.TEXTURE_2D_ARRAY?t.texImage3D(R,k,O,ae,Y,M.depth,0,S,P,null):t.texImage2D(R,k,O,ae,Y,0,S,P,null)}t.bindFramebuffer(a.FRAMEBUFFER,_),Q(M)?o.framebufferTexture2DMultisampleEXT(a.FRAMEBUFFER,L,R,B.__webglTexture,0,G(M)):(R===a.TEXTURE_2D||R>=a.TEXTURE_CUBE_MAP_POSITIVE_X&&R<=a.TEXTURE_CUBE_MAP_NEGATIVE_Z)&&a.framebufferTexture2D(a.FRAMEBUFFER,L,R,B.__webglTexture,k),t.bindFramebuffer(a.FRAMEBUFFER,null)}function pe(_,M,C){if(a.bindRenderbuffer(a.RENDERBUFFER,_),M.depthBuffer){let L=M.depthTexture,R=L&&L.isDepthTexture?L.type:null,k=y(M.stencilBuffer,R),S=M.stencilBuffer?a.DEPTH_STENCIL_ATTACHMENT:a.DEPTH_ATTACHMENT,P=G(M);Q(M)?o.renderbufferStorageMultisampleEXT(a.RENDERBUFFER,P,k,M.width,M.height):C?a.renderbufferStorageMultisample(a.RENDERBUFFER,P,k,M.width,M.height):a.renderbufferStorage(a.RENDERBUFFER,k,M.width,M.height),a.framebufferRenderbuffer(a.FRAMEBUFFER,S,a.RENDERBUFFER,_)}else{let L=M.textures;for(let R=0;R<L.length;R++){let k=L[R],S=r.convert(k.format,k.colorSpace),P=r.convert(k.type),O=b(k.internalFormat,S,P,k.colorSpace),te=G(M);C&&Q(M)===!1?a.renderbufferStorageMultisample(a.RENDERBUFFER,te,O,M.width,M.height):Q(M)?o.renderbufferStorageMultisampleEXT(a.RENDERBUFFER,te,O,M.width,M.height):a.renderbufferStorage(a.RENDERBUFFER,O,M.width,M.height)}}a.bindRenderbuffer(a.RENDERBUFFER,null)}function oe(_){let M=i.get(_),C=_.isWebGLCubeRenderTarget===!0;if(M.__boundDepthTexture!==_.depthTexture){let L=_.depthTexture;if(M.__depthDisposeCallback&&M.__depthDisposeCallback(),L){let R=()=>{delete M.__boundDepthTexture,delete M.__depthDisposeCallback,L.removeEventListener("dispose",R)};L.addEventListener("dispose",R),M.__depthDisposeCallback=R}M.__boundDepthTexture=L}if(_.depthTexture&&!M.__autoAllocateDepthBuffer){if(C)throw new Error("target.depthTexture not supported in Cube render targets");(function(L,R){if(R&&R.isWebGLCubeRenderTarget)throw new Error("Depth Texture with cube render targets is not supported");if(t.bindFramebuffer(a.FRAMEBUFFER,L),!R.depthTexture||!R.depthTexture.isDepthTexture)throw new Error("renderTarget.depthTexture must be an instance of THREE.DepthTexture");let k=i.get(R.depthTexture);k.__renderTarget=R,k.__webglTexture&&R.depthTexture.image.width===R.width&&R.depthTexture.image.height===R.height||(R.depthTexture.image.width=R.width,R.depthTexture.image.height=R.height,R.depthTexture.needsUpdate=!0),F(R.depthTexture,0);let S=k.__webglTexture,P=G(R);if(R.depthTexture.format===hr)Q(R)?o.framebufferTexture2DMultisampleEXT(a.FRAMEBUFFER,a.DEPTH_ATTACHMENT,a.TEXTURE_2D,S,0,P):a.framebufferTexture2D(a.FRAMEBUFFER,a.DEPTH_ATTACHMENT,a.TEXTURE_2D,S,0);else{if(R.depthTexture.format!==Ma)throw new Error("Unknown depthTexture format");Q(R)?o.framebufferTexture2DMultisampleEXT(a.FRAMEBUFFER,a.DEPTH_STENCIL_ATTACHMENT,a.TEXTURE_2D,S,0,P):a.framebufferTexture2D(a.FRAMEBUFFER,a.DEPTH_STENCIL_ATTACHMENT,a.TEXTURE_2D,S,0)}})(M.__webglFramebuffer,_)}else if(C){M.__webglDepthbuffer=[];for(let L=0;L<6;L++)if(t.bindFramebuffer(a.FRAMEBUFFER,M.__webglFramebuffer[L]),M.__webglDepthbuffer[L]===void 0)M.__webglDepthbuffer[L]=a.createRenderbuffer(),pe(M.__webglDepthbuffer[L],_,!1);else{let R=_.stencilBuffer?a.DEPTH_STENCIL_ATTACHMENT:a.DEPTH_ATTACHMENT,k=M.__webglDepthbuffer[L];a.bindRenderbuffer(a.RENDERBUFFER,k),a.framebufferRenderbuffer(a.FRAMEBUFFER,R,a.RENDERBUFFER,k)}}else if(t.bindFramebuffer(a.FRAMEBUFFER,M.__webglFramebuffer),M.__webglDepthbuffer===void 0)M.__webglDepthbuffer=a.createRenderbuffer(),pe(M.__webglDepthbuffer,_,!1);else{let L=_.stencilBuffer?a.DEPTH_STENCIL_ATTACHMENT:a.DEPTH_ATTACHMENT,R=M.__webglDepthbuffer;a.bindRenderbuffer(a.RENDERBUFFER,R),a.framebufferRenderbuffer(a.FRAMEBUFFER,L,a.RENDERBUFFER,R)}t.bindFramebuffer(a.FRAMEBUFFER,null)}let Pe=[],re=[];function G(_){return Math.min(n.maxSamples,_.samples)}function Q(_){let M=i.get(_);return _.samples>0&&e.has("WEBGL_multisampled_render_to_texture")===!0&&M.__useRenderToTexture!==!1}function ee(_,M){let C=_.colorSpace,L=_.format,R=_.type;return _.isCompressedTexture===!0||_.isVideoTexture===!0||C!==Da&&C!==pa&&(rt.getTransfer(C)===ft?L===Bi&&R===yn||console.warn("THREE.WebGLTextures: sRGB encoded textures have to use RGBAFormat and UnsignedByteType."):console.error("THREE.WebGLTextures: Unsupported texture color space:",C)),M}function ie(_){return typeof HTMLImageElement<"u"&&_ instanceof HTMLImageElement?(c.width=_.naturalWidth||_.width,c.height=_.naturalHeight||_.height):typeof VideoFrame<"u"&&_ instanceof VideoFrame?(c.width=_.displayWidth,c.height=_.displayHeight):(c.width=_.width,c.height=_.height),c}this.allocateTextureUnit=function(){let _=N;return _>=n.maxTextures&&console.warn("THREE.WebGLTextures: Trying to use "+_+" texture units while this GPU supports only "+n.maxTextures),N+=1,_},this.resetTextureUnits=function(){N=0},this.setTexture2D=F,this.setTexture2DArray=function(_,M){let C=i.get(_);_.version>0&&C.__version!==_.version?ne(C,_,M):t.bindTexture(a.TEXTURE_2D_ARRAY,C.__webglTexture,a.TEXTURE0+M)},this.setTexture3D=function(_,M){let C=i.get(_);_.version>0&&C.__version!==_.version?ne(C,_,M):t.bindTexture(a.TEXTURE_3D,C.__webglTexture,a.TEXTURE0+M)},this.setTextureCube=function(_,M){let C=i.get(_);_.version>0&&C.__version!==_.version?(function(L,R,k){if(R.image.length!==6)return;let S=se(L,R),P=R.source;t.bindTexture(a.TEXTURE_CUBE_MAP,L.__webglTexture,a.TEXTURE0+k);let O=i.get(P);if(P.version!==O.__version||S===!0){t.activeTexture(a.TEXTURE0+k);let te=rt.getPrimaries(rt.workingColorSpace),B=R.colorSpace===pa?null:rt.getPrimaries(R.colorSpace),ae=R.colorSpace===pa||te===B?a.NONE:a.BROWSER_DEFAULT_WEBGL;a.pixelStorei(a.UNPACK_FLIP_Y_WEBGL,R.flipY),a.pixelStorei(a.UNPACK_PREMULTIPLY_ALPHA_WEBGL,R.premultiplyAlpha),a.pixelStorei(a.UNPACK_ALIGNMENT,R.unpackAlignment),a.pixelStorei(a.UNPACK_COLORSPACE_CONVERSION_WEBGL,ae);let Y=R.isCompressedTexture||R.image[0].isCompressedTexture,he=R.image[0]&&R.image[0].isDataTexture,Se=[];for(let J=0;J<6;J++)Se[J]=Y||he?he?R.image[J].image:R.image[J]:x(R.image[J],!0,n.maxCubemapSize),Se[J]=ee(R,Se[J]);let we=Se[0],Ae=r.convert(R.format,R.colorSpace),Ue=r.convert(R.type),qe=b(R.internalFormat,Ae,Ue,R.colorSpace),Be=R.isVideoTexture!==!0,_e=O.__version===void 0||S===!0,Ge=P.dataReady,nt,le=w(R,we);if(q(a.TEXTURE_CUBE_MAP,R),Y){Be&&_e&&t.texStorage2D(a.TEXTURE_CUBE_MAP,le,qe,we.width,we.height);for(let J=0;J<6;J++){nt=Se[J].mipmaps;for(let z=0;z<nt.length;z++){let Z=nt[z];R.format!==Bi?Ae!==null?Be?Ge&&t.compressedTexSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+J,z,0,0,Z.width,Z.height,Ae,Z.data):t.compressedTexImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+J,z,qe,Z.width,Z.height,0,Z.data):console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .setTextureCube()"):Be?Ge&&t.texSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+J,z,0,0,Z.width,Z.height,Ae,Ue,Z.data):t.texImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+J,z,qe,Z.width,Z.height,0,Ae,Ue,Z.data)}}}else{if(nt=R.mipmaps,Be&&_e){nt.length>0&&le++;let J=ie(Se[0]);t.texStorage2D(a.TEXTURE_CUBE_MAP,le,qe,J.width,J.height)}for(let J=0;J<6;J++)if(he){Be?Ge&&t.texSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+J,0,0,0,Se[J].width,Se[J].height,Ae,Ue,Se[J].data):t.texImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+J,0,qe,Se[J].width,Se[J].height,0,Ae,Ue,Se[J].data);for(let z=0;z<nt.length;z++){let Z=nt[z].image[J].image;Be?Ge&&t.texSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+J,z+1,0,0,Z.width,Z.height,Ae,Ue,Z.data):t.texImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+J,z+1,qe,Z.width,Z.height,0,Ae,Ue,Z.data)}}else{Be?Ge&&t.texSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+J,0,0,0,Ae,Ue,Se[J]):t.texImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+J,0,qe,Ae,Ue,Se[J]);for(let z=0;z<nt.length;z++){let Z=nt[z];Be?Ge&&t.texSubImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+J,z+1,0,0,Ae,Ue,Z.image[J]):t.texImage2D(a.TEXTURE_CUBE_MAP_POSITIVE_X+J,z+1,qe,Ae,Ue,Z.image[J])}}}m(R)&&v(a.TEXTURE_CUBE_MAP),O.__version=P.version,R.onUpdate&&R.onUpdate(R)}L.__version=R.version})(C,_,M):t.bindTexture(a.TEXTURE_CUBE_MAP,C.__webglTexture,a.TEXTURE0+M)},this.rebindTextures=function(_,M,C){let L=i.get(_);M!==void 0&&ue(L.__webglFramebuffer,_,_.texture,a.COLOR_ATTACHMENT0,a.TEXTURE_2D,0),C!==void 0&&oe(_)},this.setupRenderTarget=function(_){let M=_.texture,C=i.get(_),L=i.get(M);_.addEventListener("dispose",I);let R=_.textures,k=_.isWebGLCubeRenderTarget===!0,S=R.length>1;if(S||(L.__webglTexture===void 0&&(L.__webglTexture=a.createTexture()),L.__version=M.version,s.memory.textures++),k){C.__webglFramebuffer=[];for(let P=0;P<6;P++)if(M.mipmaps&&M.mipmaps.length>0){C.__webglFramebuffer[P]=[];for(let O=0;O<M.mipmaps.length;O++)C.__webglFramebuffer[P][O]=a.createFramebuffer()}else C.__webglFramebuffer[P]=a.createFramebuffer()}else{if(M.mipmaps&&M.mipmaps.length>0){C.__webglFramebuffer=[];for(let P=0;P<M.mipmaps.length;P++)C.__webglFramebuffer[P]=a.createFramebuffer()}else C.__webglFramebuffer=a.createFramebuffer();if(S)for(let P=0,O=R.length;P<O;P++){let te=i.get(R[P]);te.__webglTexture===void 0&&(te.__webglTexture=a.createTexture(),s.memory.textures++)}if(_.samples>0&&Q(_)===!1){C.__webglMultisampledFramebuffer=a.createFramebuffer(),C.__webglColorRenderbuffer=[],t.bindFramebuffer(a.FRAMEBUFFER,C.__webglMultisampledFramebuffer);for(let P=0;P<R.length;P++){let O=R[P];C.__webglColorRenderbuffer[P]=a.createRenderbuffer(),a.bindRenderbuffer(a.RENDERBUFFER,C.__webglColorRenderbuffer[P]);let te=r.convert(O.format,O.colorSpace),B=r.convert(O.type),ae=b(O.internalFormat,te,B,O.colorSpace,_.isXRRenderTarget===!0),Y=G(_);a.renderbufferStorageMultisample(a.RENDERBUFFER,Y,ae,_.width,_.height),a.framebufferRenderbuffer(a.FRAMEBUFFER,a.COLOR_ATTACHMENT0+P,a.RENDERBUFFER,C.__webglColorRenderbuffer[P])}a.bindRenderbuffer(a.RENDERBUFFER,null),_.depthBuffer&&(C.__webglDepthRenderbuffer=a.createRenderbuffer(),pe(C.__webglDepthRenderbuffer,_,!0)),t.bindFramebuffer(a.FRAMEBUFFER,null)}}if(k){t.bindTexture(a.TEXTURE_CUBE_MAP,L.__webglTexture),q(a.TEXTURE_CUBE_MAP,M);for(let P=0;P<6;P++)if(M.mipmaps&&M.mipmaps.length>0)for(let O=0;O<M.mipmaps.length;O++)ue(C.__webglFramebuffer[P][O],_,M,a.COLOR_ATTACHMENT0,a.TEXTURE_CUBE_MAP_POSITIVE_X+P,O);else ue(C.__webglFramebuffer[P],_,M,a.COLOR_ATTACHMENT0,a.TEXTURE_CUBE_MAP_POSITIVE_X+P,0);m(M)&&v(a.TEXTURE_CUBE_MAP),t.unbindTexture()}else if(S){for(let P=0,O=R.length;P<O;P++){let te=R[P],B=i.get(te);t.bindTexture(a.TEXTURE_2D,B.__webglTexture),q(a.TEXTURE_2D,te),ue(C.__webglFramebuffer,_,te,a.COLOR_ATTACHMENT0+P,a.TEXTURE_2D,0),m(te)&&v(a.TEXTURE_2D)}t.unbindTexture()}else{let P=a.TEXTURE_2D;if((_.isWebGL3DRenderTarget||_.isWebGLArrayRenderTarget)&&(P=_.isWebGL3DRenderTarget?a.TEXTURE_3D:a.TEXTURE_2D_ARRAY),t.bindTexture(P,L.__webglTexture),q(P,M),M.mipmaps&&M.mipmaps.length>0)for(let O=0;O<M.mipmaps.length;O++)ue(C.__webglFramebuffer[O],_,M,a.COLOR_ATTACHMENT0,P,O);else ue(C.__webglFramebuffer,_,M,a.COLOR_ATTACHMENT0,P,0);m(M)&&v(P),t.unbindTexture()}_.depthBuffer&&oe(_)},this.updateRenderTargetMipmap=function(_){let M=_.textures;for(let C=0,L=M.length;C<L;C++){let R=M[C];if(m(R)){let k=g(_),S=i.get(R).__webglTexture;t.bindTexture(k,S),v(k),t.unbindTexture()}}},this.updateMultisampleRenderTarget=function(_){if(_.samples>0){if(Q(_)===!1){let M=_.textures,C=_.width,L=_.height,R=a.COLOR_BUFFER_BIT,k=_.stencilBuffer?a.DEPTH_STENCIL_ATTACHMENT:a.DEPTH_ATTACHMENT,S=i.get(_),P=M.length>1;if(P)for(let O=0;O<M.length;O++)t.bindFramebuffer(a.FRAMEBUFFER,S.__webglMultisampledFramebuffer),a.framebufferRenderbuffer(a.FRAMEBUFFER,a.COLOR_ATTACHMENT0+O,a.RENDERBUFFER,null),t.bindFramebuffer(a.FRAMEBUFFER,S.__webglFramebuffer),a.framebufferTexture2D(a.DRAW_FRAMEBUFFER,a.COLOR_ATTACHMENT0+O,a.TEXTURE_2D,null,0);t.bindFramebuffer(a.READ_FRAMEBUFFER,S.__webglMultisampledFramebuffer),t.bindFramebuffer(a.DRAW_FRAMEBUFFER,S.__webglFramebuffer);for(let O=0;O<M.length;O++){if(_.resolveDepthBuffer&&(_.depthBuffer&&(R|=a.DEPTH_BUFFER_BIT),_.stencilBuffer&&_.resolveStencilBuffer&&(R|=a.STENCIL_BUFFER_BIT)),P){a.framebufferRenderbuffer(a.READ_FRAMEBUFFER,a.COLOR_ATTACHMENT0,a.RENDERBUFFER,S.__webglColorRenderbuffer[O]);let te=i.get(M[O]).__webglTexture;a.framebufferTexture2D(a.DRAW_FRAMEBUFFER,a.COLOR_ATTACHMENT0,a.TEXTURE_2D,te,0)}a.blitFramebuffer(0,0,C,L,0,0,C,L,R,a.NEAREST),l===!0&&(Pe.length=0,re.length=0,Pe.push(a.COLOR_ATTACHMENT0+O),_.depthBuffer&&_.resolveDepthBuffer===!1&&(Pe.push(k),re.push(k),a.invalidateFramebuffer(a.DRAW_FRAMEBUFFER,re)),a.invalidateFramebuffer(a.READ_FRAMEBUFFER,Pe))}if(t.bindFramebuffer(a.READ_FRAMEBUFFER,null),t.bindFramebuffer(a.DRAW_FRAMEBUFFER,null),P)for(let O=0;O<M.length;O++){t.bindFramebuffer(a.FRAMEBUFFER,S.__webglMultisampledFramebuffer),a.framebufferRenderbuffer(a.FRAMEBUFFER,a.COLOR_ATTACHMENT0+O,a.RENDERBUFFER,S.__webglColorRenderbuffer[O]);let te=i.get(M[O]).__webglTexture;t.bindFramebuffer(a.FRAMEBUFFER,S.__webglFramebuffer),a.framebufferTexture2D(a.DRAW_FRAMEBUFFER,a.COLOR_ATTACHMENT0+O,a.TEXTURE_2D,te,0)}t.bindFramebuffer(a.DRAW_FRAMEBUFFER,S.__webglMultisampledFramebuffer)}else if(_.depthBuffer&&_.resolveDepthBuffer===!1&&l){let M=_.stencilBuffer?a.DEPTH_STENCIL_ATTACHMENT:a.DEPTH_ATTACHMENT;a.invalidateFramebuffer(a.DRAW_FRAMEBUFFER,[M])}}},this.setupDepthRenderbuffer=oe,this.setupFrameBufferTexture=ue,this.useMultisampledRTT=Q}function qf(a,e){return{convert:function(t,i=""){let n,r=rt.getTransfer(i);if(t===yn)return a.UNSIGNED_BYTE;if(t===Dc)return a.UNSIGNED_SHORT_4_4_4_4;if(t===Uc)return a.UNSIGNED_SHORT_5_5_5_1;if(t===ku)return a.UNSIGNED_INT_5_9_9_9_REV;if(t===Lu)return a.BYTE;if(t===Iu)return a.SHORT;if(t===cr)return a.UNSIGNED_SHORT;if(t===kc)return a.INT;if(t===Gn)return a.UNSIGNED_INT;if(t===Fi)return a.FLOAT;if(t===Yn)return a.HALF_FLOAT;if(t===Du)return a.ALPHA;if(t===no)return a.RGB;if(t===Bi)return a.RGBA;if(t===Uu)return a.LUMINANCE;if(t===Nu)return a.LUMINANCE_ALPHA;if(t===hr)return a.DEPTH_COMPONENT;if(t===Ma)return a.DEPTH_STENCIL;if(t===Nc)return a.RED;if(t===zc)return a.RED_INTEGER;if(t===zu)return a.RG;if(t===Oc)return a.RG_INTEGER;if(t===Fc)return a.RGBA_INTEGER;if(t===_s||t===Ms||t===Ss||t===ws)if(r===ft){if(n=e.get("WEBGL_compressed_texture_s3tc_srgb"),n===null)return null;if(t===_s)return n.COMPRESSED_SRGB_S3TC_DXT1_EXT;if(t===Ms)return n.COMPRESSED_SRGB_ALPHA_S3TC_DXT1_EXT;if(t===Ss)return n.COMPRESSED_SRGB_ALPHA_S3TC_DXT3_EXT;if(t===ws)return n.COMPRESSED_SRGB_ALPHA_S3TC_DXT5_EXT}else{if(n=e.get("WEBGL_compressed_texture_s3tc"),n===null)return null;if(t===_s)return n.COMPRESSED_RGB_S3TC_DXT1_EXT;if(t===Ms)return n.COMPRESSED_RGBA_S3TC_DXT1_EXT;if(t===Ss)return n.COMPRESSED_RGBA_S3TC_DXT3_EXT;if(t===ws)return n.COMPRESSED_RGBA_S3TC_DXT5_EXT}if(t===ul||t===dl||t===pl||t===fl){if(n=e.get("WEBGL_compressed_texture_pvrtc"),n===null)return null;if(t===ul)return n.COMPRESSED_RGB_PVRTC_4BPPV1_IMG;if(t===dl)return n.COMPRESSED_RGB_PVRTC_2BPPV1_IMG;if(t===pl)return n.COMPRESSED_RGBA_PVRTC_4BPPV1_IMG;if(t===fl)return n.COMPRESSED_RGBA_PVRTC_2BPPV1_IMG}if(t===ml||t===gl||t===vl){if(n=e.get("WEBGL_compressed_texture_etc"),n===null)return null;if(t===ml||t===gl)return r===ft?n.COMPRESSED_SRGB8_ETC2:n.COMPRESSED_RGB8_ETC2;if(t===vl)return r===ft?n.COMPRESSED_SRGB8_ALPHA8_ETC2_EAC:n.COMPRESSED_RGBA8_ETC2_EAC}if(t===bl||t===xl||t===yl||t===_l||t===Ml||t===Sl||t===wl||t===Tl||t===El||t===Al||t===Rl||t===Cl||t===Pl||t===Ll){if(n=e.get("WEBGL_compressed_texture_astc"),n===null)return null;if(t===bl)return r===ft?n.COMPRESSED_SRGB8_ALPHA8_ASTC_4x4_KHR:n.COMPRESSED_RGBA_ASTC_4x4_KHR;if(t===xl)return r===ft?n.COMPRESSED_SRGB8_ALPHA8_ASTC_5x4_KHR:n.COMPRESSED_RGBA_ASTC_5x4_KHR;if(t===yl)return r===ft?n.COMPRESSED_SRGB8_ALPHA8_ASTC_5x5_KHR:n.COMPRESSED_RGBA_ASTC_5x5_KHR;if(t===_l)return r===ft?n.COMPRESSED_SRGB8_ALPHA8_ASTC_6x5_KHR:n.COMPRESSED_RGBA_ASTC_6x5_KHR;if(t===Ml)return r===ft?n.COMPRESSED_SRGB8_ALPHA8_ASTC_6x6_KHR:n.COMPRESSED_RGBA_ASTC_6x6_KHR;if(t===Sl)return r===ft?n.COMPRESSED_SRGB8_ALPHA8_ASTC_8x5_KHR:n.COMPRESSED_RGBA_ASTC_8x5_KHR;if(t===wl)return r===ft?n.COMPRESSED_SRGB8_ALPHA8_ASTC_8x6_KHR:n.COMPRESSED_RGBA_ASTC_8x6_KHR;if(t===Tl)return r===ft?n.COMPRESSED_SRGB8_ALPHA8_ASTC_8x8_KHR:n.COMPRESSED_RGBA_ASTC_8x8_KHR;if(t===El)return r===ft?n.COMPRESSED_SRGB8_ALPHA8_ASTC_10x5_KHR:n.COMPRESSED_RGBA_ASTC_10x5_KHR;if(t===Al)return r===ft?n.COMPRESSED_SRGB8_ALPHA8_ASTC_10x6_KHR:n.COMPRESSED_RGBA_ASTC_10x6_KHR;if(t===Rl)return r===ft?n.COMPRESSED_SRGB8_ALPHA8_ASTC_10x8_KHR:n.COMPRESSED_RGBA_ASTC_10x8_KHR;if(t===Cl)return r===ft?n.COMPRESSED_SRGB8_ALPHA8_ASTC_10x10_KHR:n.COMPRESSED_RGBA_ASTC_10x10_KHR;if(t===Pl)return r===ft?n.COMPRESSED_SRGB8_ALPHA8_ASTC_12x10_KHR:n.COMPRESSED_RGBA_ASTC_12x10_KHR;if(t===Ll)return r===ft?n.COMPRESSED_SRGB8_ALPHA8_ASTC_12x12_KHR:n.COMPRESSED_RGBA_ASTC_12x12_KHR}if(t===Ts||t===Il||t===kl){if(n=e.get("EXT_texture_compression_bptc"),n===null)return null;if(t===Ts)return r===ft?n.COMPRESSED_SRGB_ALPHA_BPTC_UNORM_EXT:n.COMPRESSED_RGBA_BPTC_UNORM_EXT;if(t===Il)return n.COMPRESSED_RGB_BPTC_SIGNED_FLOAT_EXT;if(t===kl)return n.COMPRESSED_RGB_BPTC_UNSIGNED_FLOAT_EXT}if(t===Ou||t===Dl||t===Ul||t===Nl){if(n=e.get("EXT_texture_compression_rgtc"),n===null)return null;if(t===Ts)return n.COMPRESSED_RED_RGTC1_EXT;if(t===Dl)return n.COMPRESSED_SIGNED_RED_RGTC1_EXT;if(t===Ul)return n.COMPRESSED_RED_GREEN_RGTC2_EXT;if(t===Nl)return n.COMPRESSED_SIGNED_RED_GREEN_RGTC2_EXT}return t===_a?a.UNSIGNED_INT_24_8:a[t]!==void 0?a[t]:null}}}var $l=class extends Yt{constructor(e=[]){super(),this.isArrayCamera=!0,this.cameras=e}},yt=class extends Gt{constructor(){super(),this.isGroup=!0,this.type="Group"}},Wf={type:"move"},rr=class{constructor(){this._targetRay=null,this._grip=null,this._hand=null}getHandSpace(){return this._hand===null&&(this._hand=new yt,this._hand.matrixAutoUpdate=!1,this._hand.visible=!1,this._hand.joints={},this._hand.inputState={pinching:!1}),this._hand}getTargetRaySpace(){return this._targetRay===null&&(this._targetRay=new yt,this._targetRay.matrixAutoUpdate=!1,this._targetRay.visible=!1,this._targetRay.hasLinearVelocity=!1,this._targetRay.linearVelocity=new E,this._targetRay.hasAngularVelocity=!1,this._targetRay.angularVelocity=new E),this._targetRay}getGripSpace(){return this._grip===null&&(this._grip=new yt,this._grip.matrixAutoUpdate=!1,this._grip.visible=!1,this._grip.hasLinearVelocity=!1,this._grip.linearVelocity=new E,this._grip.hasAngularVelocity=!1,this._grip.angularVelocity=new E),this._grip}dispatchEvent(e){return this._targetRay!==null&&this._targetRay.dispatchEvent(e),this._grip!==null&&this._grip.dispatchEvent(e),this._hand!==null&&this._hand.dispatchEvent(e),this}connect(e){if(e&&e.hand){let t=this._hand;if(t)for(let i of e.hand.values())this._getHandJoint(t,i)}return this.dispatchEvent({type:"connected",data:e}),this}disconnect(e){return this.dispatchEvent({type:"disconnected",data:e}),this._targetRay!==null&&(this._targetRay.visible=!1),this._grip!==null&&(this._grip.visible=!1),this._hand!==null&&(this._hand.visible=!1),this}update(e,t,i){let n=null,r=null,s=null,o=this._targetRay,l=this._grip,c=this._hand;if(e&&t.session.visibilityState!=="visible-blurred"){if(c&&e.hand){s=!0;for(let x of e.hand.values()){let m=t.getJointPose(x,i),v=this._getHandJoint(c,x);m!==null&&(v.matrix.fromArray(m.transform.matrix),v.matrix.decompose(v.position,v.rotation,v.scale),v.matrixWorldNeedsUpdate=!0,v.jointRadius=m.radius),v.visible=m!==null}let h=c.joints["index-finger-tip"],u=c.joints["thumb-tip"],d=h.position.distanceTo(u.position),p=.02,f=.005;c.inputState.pinching&&d>p+f?(c.inputState.pinching=!1,this.dispatchEvent({type:"pinchend",handedness:e.handedness,target:this})):!c.inputState.pinching&&d<=p-f&&(c.inputState.pinching=!0,this.dispatchEvent({type:"pinchstart",handedness:e.handedness,target:this}))}else l!==null&&e.gripSpace&&(r=t.getPose(e.gripSpace,i),r!==null&&(l.matrix.fromArray(r.transform.matrix),l.matrix.decompose(l.position,l.rotation,l.scale),l.matrixWorldNeedsUpdate=!0,r.linearVelocity?(l.hasLinearVelocity=!0,l.linearVelocity.copy(r.linearVelocity)):l.hasLinearVelocity=!1,r.angularVelocity?(l.hasAngularVelocity=!0,l.angularVelocity.copy(r.angularVelocity)):l.hasAngularVelocity=!1));o!==null&&(n=t.getPose(e.targetRaySpace,i),n===null&&r!==null&&(n=r),n!==null&&(o.matrix.fromArray(n.transform.matrix),o.matrix.decompose(o.position,o.rotation,o.scale),o.matrixWorldNeedsUpdate=!0,n.linearVelocity?(o.hasLinearVelocity=!0,o.linearVelocity.copy(n.linearVelocity)):o.hasLinearVelocity=!1,n.angularVelocity?(o.hasAngularVelocity=!0,o.angularVelocity.copy(n.angularVelocity)):o.hasAngularVelocity=!1,this.dispatchEvent(Wf)))}return o!==null&&(o.visible=n!==null),l!==null&&(l.visible=r!==null),c!==null&&(c.visible=s!==null),this}_getHandJoint(e,t){if(e.joints[t.jointName]===void 0){let i=new yt;i.matrixAutoUpdate=!1,i.visible=!1,e.joints[t.jointName]=i,e.add(i)}return e.joints[t.jointName]}},Ql=class{constructor(){this.texture=null,this.mesh=null,this.depthNear=0,this.depthFar=0}init(e,t,i){if(this.texture===null){let n=new ri;e.properties.get(n).__webglTexture=t.texture,t.depthNear==i.depthNear&&t.depthFar==i.depthFar||(this.depthNear=t.depthNear,this.depthFar=t.depthFar),this.texture=n}}getMesh(e){if(this.texture!==null&&this.mesh===null){let t=e.cameras[0].viewport,i=new Jt({vertexShader:`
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

}`,uniforms:{depthColor:{value:this.texture},depthWidth:{value:t.z},depthHeight:{value:t.w}}});this.mesh=new Ne(new bt(20,20),i)}return this.mesh}reset(){this.texture=null,this.mesh=null}getDepthTexture(){return this.texture}},ec=class extends _n{constructor(e,t){super();let i=this,n=null,r=1,s=null,o="local-floor",l=1,c=null,h=null,u=null,d=null,p=null,f=null,x=new Ql,m=t.getContextAttributes(),v=null,g=null,b=[],y=[],w=new de,T=null,I=new Yt;I.viewport=new lt;let D=new Yt;D.viewport=new lt;let N=[I,D],F=new $l,H=null,V=null;function K(re){let G=y.indexOf(re.inputSource);if(G===-1)return;let Q=b[G];Q!==void 0&&(Q.update(re.inputSource,re.frame,c||s),Q.dispatchEvent({type:re.type,data:re.inputSource}))}function q(){n.removeEventListener("select",K),n.removeEventListener("selectstart",K),n.removeEventListener("selectend",K),n.removeEventListener("squeeze",K),n.removeEventListener("squeezestart",K),n.removeEventListener("squeezeend",K),n.removeEventListener("end",q),n.removeEventListener("inputsourceschange",se);for(let re=0;re<b.length;re++){let G=y[re];G!==null&&(y[re]=null,b[re].disconnect(G))}H=null,V=null,x.reset(),e.setRenderTarget(v),p=null,d=null,u=null,n=null,g=null,Pe.stop(),i.isPresenting=!1,e.setPixelRatio(T),e.setSize(w.width,w.height,!1),i.dispatchEvent({type:"sessionend"})}function se(re){for(let G=0;G<re.removed.length;G++){let Q=re.removed[G],ee=y.indexOf(Q);ee>=0&&(y[ee]=null,b[ee].disconnect(Q))}for(let G=0;G<re.added.length;G++){let Q=re.added[G],ee=y.indexOf(Q);if(ee===-1){for(let _=0;_<b.length;_++){if(_>=y.length){y.push(Q),ee=_;break}if(y[_]===null){y[_]=Q,ee=_;break}}if(ee===-1)break}let ie=b[ee];ie&&ie.connect(Q)}}this.cameraAutoUpdate=!0,this.enabled=!1,this.isPresenting=!1,this.getController=function(re){let G=b[re];return G===void 0&&(G=new rr,b[re]=G),G.getTargetRaySpace()},this.getControllerGrip=function(re){let G=b[re];return G===void 0&&(G=new rr,b[re]=G),G.getGripSpace()},this.getHand=function(re){let G=b[re];return G===void 0&&(G=new rr,b[re]=G),G.getHandSpace()},this.setFramebufferScaleFactor=function(re){r=re,i.isPresenting===!0&&console.warn("THREE.WebXRManager: Cannot change framebuffer scale while presenting.")},this.setReferenceSpaceType=function(re){o=re,i.isPresenting===!0&&console.warn("THREE.WebXRManager: Cannot change reference space type while presenting.")},this.getReferenceSpace=function(){return c||s},this.setReferenceSpace=function(re){c=re},this.getBaseLayer=function(){return d!==null?d:p},this.getBinding=function(){return u},this.getFrame=function(){return f},this.getSession=function(){return n},this.setSession=async function(re){if(n=re,n!==null){if(v=e.getRenderTarget(),n.addEventListener("select",K),n.addEventListener("selectstart",K),n.addEventListener("selectend",K),n.addEventListener("squeeze",K),n.addEventListener("squeezestart",K),n.addEventListener("squeezeend",K),n.addEventListener("end",q),n.addEventListener("inputsourceschange",se),m.xrCompatible!==!0&&await t.makeXRCompatible(),T=e.getPixelRatio(),e.getSize(w),n.renderState.layers===void 0){let G={antialias:m.antialias,alpha:!0,depth:m.depth,stencil:m.stencil,framebufferScaleFactor:r};p=new XRWebGLLayer(n,t,G),n.updateRenderState({baseLayer:p}),e.setPixelRatio(1),e.setSize(p.framebufferWidth,p.framebufferHeight,!1),g=new Li(p.framebufferWidth,p.framebufferHeight,{format:Bi,type:yn,colorSpace:e.outputColorSpace,stencilBuffer:m.stencil})}else{let G=null,Q=null,ee=null;m.depth&&(ee=m.stencil?t.DEPTH24_STENCIL8:t.DEPTH_COMPONENT24,G=m.stencil?Ma:hr,Q=m.stencil?_a:Gn);let ie={colorFormat:t.RGBA8,depthFormat:ee,scaleFactor:r};u=new XRWebGLBinding(n,t),d=u.createProjectionLayer(ie),n.updateRenderState({layers:[d]}),e.setPixelRatio(1),e.setSize(d.textureWidth,d.textureHeight,!1),g=new Li(d.textureWidth,d.textureHeight,{format:Bi,type:yn,depthTexture:new Ds(d.textureWidth,d.textureHeight,Q,void 0,void 0,void 0,void 0,void 0,void 0,G),stencilBuffer:m.stencil,colorSpace:e.outputColorSpace,samples:m.antialias?4:0,resolveDepthBuffer:d.ignoreDepthValues===!1})}g.isXRRenderTarget=!0,this.setFoveation(l),c=null,s=await n.requestReferenceSpace(o),Pe.setContext(n),Pe.start(),i.isPresenting=!0,i.dispatchEvent({type:"sessionstart"})}},this.getEnvironmentBlendMode=function(){if(n!==null)return n.environmentBlendMode},this.getDepthTexture=function(){return x.getDepthTexture()};let ne=new E,ue=new E;function pe(re,G){G===null?re.matrixWorld.copy(re.matrix):re.matrixWorld.multiplyMatrices(G.matrixWorld,re.matrix),re.matrixWorldInverse.copy(re.matrixWorld).invert()}this.updateCamera=function(re){if(n===null)return;let G=re.near,Q=re.far;x.texture!==null&&(x.depthNear>0&&(G=x.depthNear),x.depthFar>0&&(Q=x.depthFar)),F.near=D.near=I.near=G,F.far=D.far=I.far=Q,H===F.near&&V===F.far||(n.updateRenderState({depthNear:F.near,depthFar:F.far}),H=F.near,V=F.far),I.layers.mask=2|re.layers.mask,D.layers.mask=4|re.layers.mask,F.layers.mask=I.layers.mask|D.layers.mask;let ee=re.parent,ie=F.cameras;pe(F,ee);for(let _=0;_<ie.length;_++)pe(ie[_],ee);ie.length===2?(function(_,M,C){ne.setFromMatrixPosition(M.matrixWorld),ue.setFromMatrixPosition(C.matrixWorld);let L=ne.distanceTo(ue),R=M.projectionMatrix.elements,k=C.projectionMatrix.elements,S=R[14]/(R[10]-1),P=R[14]/(R[10]+1),O=(R[9]+1)/R[5],te=(R[9]-1)/R[5],B=(R[8]-1)/R[0],ae=(k[8]+1)/k[0],Y=S*B,he=S*ae,Se=L/(-B+ae),we=Se*-B;if(M.matrixWorld.decompose(_.position,_.quaternion,_.scale),_.translateX(we),_.translateZ(Se),_.matrixWorld.compose(_.position,_.quaternion,_.scale),_.matrixWorldInverse.copy(_.matrixWorld).invert(),R[10]===-1)_.projectionMatrix.copy(M.projectionMatrix),_.projectionMatrixInverse.copy(M.projectionMatrixInverse);else{let Ae=S+Se,Ue=P+Se,qe=Y-we,Be=he+(L-we),_e=O*P/Ue*Ae,Ge=te*P/Ue*Ae;_.projectionMatrix.makePerspective(qe,Be,_e,Ge,Ae,Ue),_.projectionMatrixInverse.copy(_.projectionMatrix).invert()}})(F,I,D):F.projectionMatrix.copy(I.projectionMatrix),(function(_,M,C){C===null?_.matrix.copy(M.matrixWorld):(_.matrix.copy(C.matrixWorld),_.matrix.invert(),_.matrix.multiply(M.matrixWorld)),_.matrix.decompose(_.position,_.quaternion,_.scale),_.updateMatrixWorld(!0),_.projectionMatrix.copy(M.projectionMatrix),_.projectionMatrixInverse.copy(M.projectionMatrixInverse),_.isPerspectiveCamera&&(_.fov=2*wa*Math.atan(1/_.projectionMatrix.elements[5]),_.zoom=1)})(re,F,ee)},this.getCamera=function(){return F},this.getFoveation=function(){if(d!==null||p!==null)return l},this.setFoveation=function(re){l=re,d!==null&&(d.fixedFoveation=re),p!==null&&p.fixedFoveation!==void 0&&(p.fixedFoveation=re)},this.hasDepthSensing=function(){return x.texture!==null},this.getDepthSensingMesh=function(){return x.getMesh(F)};let oe=null,Pe=new Hu;Pe.setAnimationLoop((function(re,G){if(h=G.getViewerPose(c||s),f=G,h!==null){let Q=h.views;p!==null&&(e.setRenderTargetFramebuffer(g,p.framebuffer),e.setRenderTarget(g));let ee=!1;Q.length!==F.cameras.length&&(F.cameras.length=0,ee=!0);for(let _=0;_<Q.length;_++){let M=Q[_],C=null;if(p!==null)C=p.getViewport(M);else{let R=u.getViewSubImage(d,M);C=R.viewport,_===0&&(e.setRenderTargetTextures(g,R.colorTexture,d.ignoreDepthValues?void 0:R.depthStencilTexture),e.setRenderTarget(g))}let L=N[_];L===void 0&&(L=new Yt,L.layers.enable(_),L.viewport=new lt,N[_]=L),L.matrix.fromArray(M.transform.matrix),L.matrix.decompose(L.position,L.quaternion,L.scale),L.projectionMatrix.fromArray(M.projectionMatrix),L.projectionMatrixInverse.copy(L.projectionMatrix).invert(),L.viewport.set(C.x,C.y,C.width,C.height),_===0&&(F.matrix.copy(L.matrix),F.matrix.decompose(F.position,F.quaternion,F.scale)),ee===!0&&F.cameras.push(L)}let ie=n.enabledFeatures;if(ie&&ie.includes("depth-sensing")){let _=u.getDepthInformation(Q[0]);_&&_.isValid&&_.texture&&x.init(e,_,n.renderState)}}for(let Q=0;Q<b.length;Q++){let ee=y[Q],ie=b[Q];ee!==null&&ie!==void 0&&ie.update(ee,G,c||s)}oe&&oe(re,G),G.detectedPlanes&&i.dispatchEvent({type:"planesdetected",data:G}),f=null})),this.setAnimationLoop=function(re){oe=re},this.dispose=function(){}}},zn=new ui,jf=new je;function Xf(a,e){function t(n,r){n.matrixAutoUpdate===!0&&n.updateMatrix(),r.value.copy(n.matrix)}function i(n,r){n.opacity.value=r.opacity,r.color&&n.diffuse.value.copy(r.color),r.emissive&&n.emissive.value.copy(r.emissive).multiplyScalar(r.emissiveIntensity),r.map&&(n.map.value=r.map,t(r.map,n.mapTransform)),r.alphaMap&&(n.alphaMap.value=r.alphaMap,t(r.alphaMap,n.alphaMapTransform)),r.bumpMap&&(n.bumpMap.value=r.bumpMap,t(r.bumpMap,n.bumpMapTransform),n.bumpScale.value=r.bumpScale,r.side===1&&(n.bumpScale.value*=-1)),r.normalMap&&(n.normalMap.value=r.normalMap,t(r.normalMap,n.normalMapTransform),n.normalScale.value.copy(r.normalScale),r.side===1&&n.normalScale.value.negate()),r.displacementMap&&(n.displacementMap.value=r.displacementMap,t(r.displacementMap,n.displacementMapTransform),n.displacementScale.value=r.displacementScale,n.displacementBias.value=r.displacementBias),r.emissiveMap&&(n.emissiveMap.value=r.emissiveMap,t(r.emissiveMap,n.emissiveMapTransform)),r.specularMap&&(n.specularMap.value=r.specularMap,t(r.specularMap,n.specularMapTransform)),r.alphaTest>0&&(n.alphaTest.value=r.alphaTest);let s=e.get(r),o=s.envMap,l=s.envMapRotation;o&&(n.envMap.value=o,zn.copy(l),zn.x*=-1,zn.y*=-1,zn.z*=-1,o.isCubeTexture&&o.isRenderTargetTexture===!1&&(zn.y*=-1,zn.z*=-1),n.envMapRotation.value.setFromMatrix4(jf.makeRotationFromEuler(zn)),n.flipEnvMap.value=o.isCubeTexture&&o.isRenderTargetTexture===!1?-1:1,n.reflectivity.value=r.reflectivity,n.ior.value=r.ior,n.refractionRatio.value=r.refractionRatio),r.lightMap&&(n.lightMap.value=r.lightMap,n.lightMapIntensity.value=r.lightMapIntensity,t(r.lightMap,n.lightMapTransform)),r.aoMap&&(n.aoMap.value=r.aoMap,n.aoMapIntensity.value=r.aoMapIntensity,t(r.aoMap,n.aoMapTransform))}return{refreshFogUniforms:function(n,r){r.color.getRGB(n.fogColor.value,Vu(a)),r.isFog?(n.fogNear.value=r.near,n.fogFar.value=r.far):r.isFogExp2&&(n.fogDensity.value=r.density)},refreshMaterialUniforms:function(n,r,s,o,l){r.isMeshBasicMaterial||r.isMeshLambertMaterial?i(n,r):r.isMeshToonMaterial?(i(n,r),(function(c,h){h.gradientMap&&(c.gradientMap.value=h.gradientMap)})(n,r)):r.isMeshPhongMaterial?(i(n,r),(function(c,h){c.specular.value.copy(h.specular),c.shininess.value=Math.max(h.shininess,1e-4)})(n,r)):r.isMeshStandardMaterial?(i(n,r),(function(c,h){c.metalness.value=h.metalness,h.metalnessMap&&(c.metalnessMap.value=h.metalnessMap,t(h.metalnessMap,c.metalnessMapTransform)),c.roughness.value=h.roughness,h.roughnessMap&&(c.roughnessMap.value=h.roughnessMap,t(h.roughnessMap,c.roughnessMapTransform)),h.envMap&&(c.envMapIntensity.value=h.envMapIntensity)})(n,r),r.isMeshPhysicalMaterial&&(function(c,h,u){c.ior.value=h.ior,h.sheen>0&&(c.sheenColor.value.copy(h.sheenColor).multiplyScalar(h.sheen),c.sheenRoughness.value=h.sheenRoughness,h.sheenColorMap&&(c.sheenColorMap.value=h.sheenColorMap,t(h.sheenColorMap,c.sheenColorMapTransform)),h.sheenRoughnessMap&&(c.sheenRoughnessMap.value=h.sheenRoughnessMap,t(h.sheenRoughnessMap,c.sheenRoughnessMapTransform))),h.clearcoat>0&&(c.clearcoat.value=h.clearcoat,c.clearcoatRoughness.value=h.clearcoatRoughness,h.clearcoatMap&&(c.clearcoatMap.value=h.clearcoatMap,t(h.clearcoatMap,c.clearcoatMapTransform)),h.clearcoatRoughnessMap&&(c.clearcoatRoughnessMap.value=h.clearcoatRoughnessMap,t(h.clearcoatRoughnessMap,c.clearcoatRoughnessMapTransform)),h.clearcoatNormalMap&&(c.clearcoatNormalMap.value=h.clearcoatNormalMap,t(h.clearcoatNormalMap,c.clearcoatNormalMapTransform),c.clearcoatNormalScale.value.copy(h.clearcoatNormalScale),h.side===1&&c.clearcoatNormalScale.value.negate())),h.dispersion>0&&(c.dispersion.value=h.dispersion),h.iridescence>0&&(c.iridescence.value=h.iridescence,c.iridescenceIOR.value=h.iridescenceIOR,c.iridescenceThicknessMinimum.value=h.iridescenceThicknessRange[0],c.iridescenceThicknessMaximum.value=h.iridescenceThicknessRange[1],h.iridescenceMap&&(c.iridescenceMap.value=h.iridescenceMap,t(h.iridescenceMap,c.iridescenceMapTransform)),h.iridescenceThicknessMap&&(c.iridescenceThicknessMap.value=h.iridescenceThicknessMap,t(h.iridescenceThicknessMap,c.iridescenceThicknessMapTransform))),h.transmission>0&&(c.transmission.value=h.transmission,c.transmissionSamplerMap.value=u.texture,c.transmissionSamplerSize.value.set(u.width,u.height),h.transmissionMap&&(c.transmissionMap.value=h.transmissionMap,t(h.transmissionMap,c.transmissionMapTransform)),c.thickness.value=h.thickness,h.thicknessMap&&(c.thicknessMap.value=h.thicknessMap,t(h.thicknessMap,c.thicknessMapTransform)),c.attenuationDistance.value=h.attenuationDistance,c.attenuationColor.value.copy(h.attenuationColor)),h.anisotropy>0&&(c.anisotropyVector.value.set(h.anisotropy*Math.cos(h.anisotropyRotation),h.anisotropy*Math.sin(h.anisotropyRotation)),h.anisotropyMap&&(c.anisotropyMap.value=h.anisotropyMap,t(h.anisotropyMap,c.anisotropyMapTransform))),c.specularIntensity.value=h.specularIntensity,c.specularColor.value.copy(h.specularColor),h.specularColorMap&&(c.specularColorMap.value=h.specularColorMap,t(h.specularColorMap,c.specularColorMapTransform)),h.specularIntensityMap&&(c.specularIntensityMap.value=h.specularIntensityMap,t(h.specularIntensityMap,c.specularIntensityMapTransform))})(n,r,l)):r.isMeshMatcapMaterial?(i(n,r),(function(c,h){h.matcap&&(c.matcap.value=h.matcap)})(n,r)):r.isMeshDepthMaterial?i(n,r):r.isMeshDistanceMaterial?(i(n,r),(function(c,h){let u=e.get(h).light;c.referencePosition.value.setFromMatrixPosition(u.matrixWorld),c.nearDistance.value=u.shadow.camera.near,c.farDistance.value=u.shadow.camera.far})(n,r)):r.isMeshNormalMaterial?i(n,r):r.isLineBasicMaterial?((function(c,h){c.diffuse.value.copy(h.color),c.opacity.value=h.opacity,h.map&&(c.map.value=h.map,t(h.map,c.mapTransform))})(n,r),r.isLineDashedMaterial&&(function(c,h){c.dashSize.value=h.dashSize,c.totalSize.value=h.dashSize+h.gapSize,c.scale.value=h.scale})(n,r)):r.isPointsMaterial?(function(c,h,u,d){c.diffuse.value.copy(h.color),c.opacity.value=h.opacity,c.size.value=h.size*u,c.scale.value=.5*d,h.map&&(c.map.value=h.map,t(h.map,c.uvTransform)),h.alphaMap&&(c.alphaMap.value=h.alphaMap,t(h.alphaMap,c.alphaMapTransform)),h.alphaTest>0&&(c.alphaTest.value=h.alphaTest)})(n,r,s,o):r.isSpriteMaterial?(function(c,h){c.diffuse.value.copy(h.color),c.opacity.value=h.opacity,c.rotation.value=h.rotation,h.map&&(c.map.value=h.map,t(h.map,c.mapTransform)),h.alphaMap&&(c.alphaMap.value=h.alphaMap,t(h.alphaMap,c.alphaMapTransform)),h.alphaTest>0&&(c.alphaTest.value=h.alphaTest)})(n,r):r.isShadowMaterial?(n.color.value.copy(r.color),n.opacity.value=r.opacity):r.isShaderMaterial&&(r.uniformsNeedUpdate=!1)}}}function Kf(a,e,t,i){let n={},r={},s=[],o=a.getParameter(a.MAX_UNIFORM_BUFFER_BINDINGS);function l(u,d,p,f){let x=u.value,m=d+"_"+p;if(f[m]===void 0)return f[m]=typeof x=="number"||typeof x=="boolean"?x:x.clone(),!0;{let v=f[m];if(typeof x=="number"||typeof x=="boolean"){if(v!==x)return f[m]=x,!0}else if(v.equals(x)===!1)return v.copy(x),!0}return!1}function c(u){let d={boundary:0,storage:0};return typeof u=="number"||typeof u=="boolean"?(d.boundary=4,d.storage=4):u.isVector2?(d.boundary=8,d.storage=8):u.isVector3||u.isColor?(d.boundary=16,d.storage=12):u.isVector4?(d.boundary=16,d.storage=16):u.isMatrix3?(d.boundary=48,d.storage=48):u.isMatrix4?(d.boundary=64,d.storage=64):u.isTexture?console.warn("THREE.WebGLRenderer: Texture samplers can not be part of an uniforms group."):console.warn("THREE.WebGLRenderer: Unsupported uniform value type.",u),d}function h(u){let d=u.target;d.removeEventListener("dispose",h);let p=s.indexOf(d.__bindingPointIndex);s.splice(p,1),a.deleteBuffer(n[d.id]),delete n[d.id],delete r[d.id]}return{bind:function(u,d){let p=d.program;i.uniformBlockBinding(u,p)},update:function(u,d){let p=n[u.id];p===void 0&&((function(m){let v=m.uniforms,g=0,b=16;for(let w=0,T=v.length;w<T;w++){let I=Array.isArray(v[w])?v[w]:[v[w]];for(let D=0,N=I.length;D<N;D++){let F=I[D],H=Array.isArray(F.value)?F.value:[F.value];for(let V=0,K=H.length;V<K;V++){let q=c(H[V]),se=g%b,ne=se%q.boundary,ue=se+ne;g+=ne,ue!==0&&b-ue<q.storage&&(g+=b-ue),F.__data=new Float32Array(q.storage/Float32Array.BYTES_PER_ELEMENT),F.__offset=g,g+=q.storage}}}let y=g%b;y>0&&(g+=b-y),m.__size=g,m.__cache={}})(u),p=(function(m){let v=(function(){for(let w=0;w<o;w++)if(s.indexOf(w)===-1)return s.push(w),w;return console.error("THREE.WebGLRenderer: Maximum number of simultaneously usable uniforms groups reached."),0})();m.__bindingPointIndex=v;let g=a.createBuffer(),b=m.__size,y=m.usage;return a.bindBuffer(a.UNIFORM_BUFFER,g),a.bufferData(a.UNIFORM_BUFFER,b,y),a.bindBuffer(a.UNIFORM_BUFFER,null),a.bindBufferBase(a.UNIFORM_BUFFER,v,g),g})(u),n[u.id]=p,u.addEventListener("dispose",h));let f=d.program;i.updateUBOMapping(u,f);let x=e.render.frame;r[u.id]!==x&&((function(m){let v=n[m.id],g=m.uniforms,b=m.__cache;a.bindBuffer(a.UNIFORM_BUFFER,v);for(let y=0,w=g.length;y<w;y++){let T=Array.isArray(g[y])?g[y]:[g[y]];for(let I=0,D=T.length;I<D;I++){let N=T[I];if(l(N,y,I,b)===!0){let F=N.__offset,H=Array.isArray(N.value)?N.value:[N.value],V=0;for(let K=0;K<H.length;K++){let q=H[K],se=c(q);typeof q=="number"||typeof q=="boolean"?(N.__data[0]=q,a.bufferSubData(a.UNIFORM_BUFFER,F+V,N.__data)):q.isMatrix3?(N.__data[0]=q.elements[0],N.__data[1]=q.elements[1],N.__data[2]=q.elements[2],N.__data[3]=0,N.__data[4]=q.elements[3],N.__data[5]=q.elements[4],N.__data[6]=q.elements[5],N.__data[7]=0,N.__data[8]=q.elements[6],N.__data[9]=q.elements[7],N.__data[10]=q.elements[8],N.__data[11]=0):(q.toArray(N.__data,V),V+=se.storage/Float32Array.BYTES_PER_ELEMENT)}a.bufferSubData(a.UNIFORM_BUFFER,F,N.__data)}}}a.bindBuffer(a.UNIFORM_BUFFER,null)})(u),r[u.id]=x)},dispose:function(){for(let u in n)a.deleteBuffer(n[u]);s=[],n={},r={}}}}var Us=class{constructor(e={}){let{canvas:t=np(),context:i=null,depth:n=!0,stencil:r=!1,alpha:s=!1,antialias:o=!1,premultipliedAlpha:l=!0,preserveDrawingBuffer:c=!1,powerPreference:h="default",failIfMajorPerformanceCaveat:u=!1,reverseDepthBuffer:d=!1}=e,p;if(this.isWebGLRenderer=!0,i!==null){if(typeof WebGLRenderingContext<"u"&&i instanceof WebGLRenderingContext)throw new Error("THREE.WebGLRenderer: WebGL 1 is not supported since r163.");p=i.getContextAttributes().alpha}else p=s;let f=new Uint32Array(4),x=new Int32Array(4),m=null,v=null,g=[],b=[];this.domElement=t,this.debug={checkShaderErrors:!0,onShaderError:null},this.autoClear=!0,this.autoClearColor=!0,this.autoClearDepth=!0,this.autoClearStencil=!0,this.sortObjects=!0,this.clippingPlanes=[],this.localClippingEnabled=!1,this._outputColorSpace=At,this.toneMapping=0,this.toneMappingExposure=1;let y=this,w=!1,T=0,I=0,D=null,N=-1,F=null,H=new lt,V=new lt,K=null,q=new me(0),se=0,ne=t.width,ue=t.height,pe=1,oe=null,Pe=null,re=new lt(0,0,ne,ue),G=new lt(0,0,ne,ue),Q=!1,ee=new Aa,ie=!1,_=!1,M=new je,C=new je,L=new E,R=new lt,k={background:null,fog:null,environment:null,overrideMaterial:null,isScene:!0},S=!1;function P(){return D===null?pe:1}let O,te,B,ae,Y,he,Se,we,Ae,Ue,qe,Be,_e,Ge,nt,le,J,z,Z,be,Re,Le,Me,xe,U=i;function ve(A,W){return t.getContext(A,W)}try{let A={alpha:!0,depth:n,stencil:r,antialias:o,premultipliedAlpha:l,preserveDrawingBuffer:c,powerPreference:h,failIfMajorPerformanceCaveat:u};if("setAttribute"in t&&t.setAttribute("data-engine","three.js r170"),t.addEventListener("webglcontextlost",jt,!1),t.addEventListener("webglcontextrestored",Ut,!1),t.addEventListener("webglcontextcreationerror",ot,!1),U===null){let W="webgl2";if(U=ve(W,A),U===null)throw ve(W)?new Error("Error creating WebGL context with your selected attributes."):new Error("Error creating WebGL context.")}}catch(A){throw console.error("THREE.WebGLRenderer: "+A.message),A}function Ze(){O=new Rp(U),O.init(),Le=new qf(U,O),te=new wp(U,O,e,Le),B=new Vf(U,O),te.reverseDepthBuffer&&d&&B.buffers.depth.setReversed(!0),ae=new Lp(U),Y=new If,he=new Hf(U,O,B,Y,te,Le,ae),Se=new Ep(y),we=new Ap(y),Ae=new xp(U),Me=new Mp(U,Ae),Ue=new Cp(U,Ae,ae,Me),qe=new kp(U,Ue,Ae,ae),Z=new Ip(U,te,he),le=new Tp(Y),Be=new Lf(y,Se,we,O,te,Me,le),_e=new Xf(y,Y),Ge=new Df,nt=new Ff(O),z=new _p(y,Se,we,B,qe,p,l),J=new Bf(y,qe,te),xe=new Kf(U,ae,te,B),be=new Sp(U,O,ae),Re=new Pp(U,O,ae),ae.programs=Be.programs,y.capabilities=te,y.extensions=O,y.properties=Y,y.renderLists=Ge,y.shadowMap=J,y.state=B,y.info=ae}Ze();let Fe=new ec(y,U);function jt(A){A.preventDefault(),console.log("THREE.WebGLRenderer: Context Lost."),w=!0}function Ut(){console.log("THREE.WebGLRenderer: Context Restored."),w=!1;let A=ae.autoReset,W=J.enabled,$=J.autoUpdate,ce=J.needsUpdate,X=J.type;Ze(),ae.autoReset=A,J.enabled=W,J.autoUpdate=$,J.needsUpdate=ce,J.type=X}function ot(A){console.error("THREE.WebGLRenderer: A WebGL context could not be created. Reason: ",A.statusMessage)}function $t(A){let W=A.target;W.removeEventListener("dispose",$t),(function($){(function(ce){let X=Y.get(ce).programs;X!==void 0&&(X.forEach((function(ge){Be.releaseProgram(ge)})),ce.isShaderMaterial&&Be.releaseShaderCache(ce))})($),Y.remove($)})(W)}function Ui(A,W,$){A.transparent===!0&&A.side===2&&A.forceSinglePass===!1?(A.side=1,A.needsUpdate=!0,Cn(A,W,$),A.side=0,A.needsUpdate=!0,Cn(A,W,$),A.side=2):Cn(A,W,$)}this.xr=Fe,this.getContext=function(){return U},this.getContextAttributes=function(){return U.getContextAttributes()},this.forceContextLoss=function(){let A=O.get("WEBGL_lose_context");A&&A.loseContext()},this.forceContextRestore=function(){let A=O.get("WEBGL_lose_context");A&&A.restoreContext()},this.getPixelRatio=function(){return pe},this.setPixelRatio=function(A){A!==void 0&&(pe=A,this.setSize(ne,ue,!1))},this.getSize=function(A){return A.set(ne,ue)},this.setSize=function(A,W,$=!0){Fe.isPresenting?console.warn("THREE.WebGLRenderer: Can't change size while VR device is presenting."):(ne=A,ue=W,t.width=Math.floor(A*pe),t.height=Math.floor(W*pe),$===!0&&(t.style.width=A+"px",t.style.height=W+"px"),this.setViewport(0,0,A,W))},this.getDrawingBufferSize=function(A){return A.set(ne*pe,ue*pe).floor()},this.setDrawingBufferSize=function(A,W,$){ne=A,ue=W,pe=$,t.width=Math.floor(A*$),t.height=Math.floor(W*$),this.setViewport(0,0,A,W)},this.getCurrentViewport=function(A){return A.copy(H)},this.getViewport=function(A){return A.copy(re)},this.setViewport=function(A,W,$,ce){A.isVector4?re.set(A.x,A.y,A.z,A.w):re.set(A,W,$,ce),B.viewport(H.copy(re).multiplyScalar(pe).round())},this.getScissor=function(A){return A.copy(G)},this.setScissor=function(A,W,$,ce){A.isVector4?G.set(A.x,A.y,A.z,A.w):G.set(A,W,$,ce),B.scissor(V.copy(G).multiplyScalar(pe).round())},this.getScissorTest=function(){return Q},this.setScissorTest=function(A){B.setScissorTest(Q=A)},this.setOpaqueSort=function(A){oe=A},this.setTransparentSort=function(A){Pe=A},this.getClearColor=function(A){return A.copy(z.getClearColor())},this.setClearColor=function(){z.setClearColor.apply(z,arguments)},this.getClearAlpha=function(){return z.getClearAlpha()},this.setClearAlpha=function(){z.setClearAlpha.apply(z,arguments)},this.clear=function(A=!0,W=!0,$=!0){let ce=0;if(A){let X=!1;if(D!==null){let ge=D.texture.format;X=ge===Fc||ge===Oc||ge===zc}if(X){let ge=D.texture.type,Ee=ge===yn||ge===Gn||ge===cr||ge===_a||ge===Dc||ge===Uc,ke=z.getClearColor(),ze=z.getClearAlpha(),Xe=ke.r,Ye=ke.g,Oe=ke.b;Ee?(f[0]=Xe,f[1]=Ye,f[2]=Oe,f[3]=ze,U.clearBufferuiv(U.COLOR,0,f)):(x[0]=Xe,x[1]=Ye,x[2]=Oe,x[3]=ze,U.clearBufferiv(U.COLOR,0,x))}else ce|=U.COLOR_BUFFER_BIT}W&&(ce|=U.DEPTH_BUFFER_BIT),$&&(ce|=U.STENCIL_BUFFER_BIT,this.state.buffers.stencil.setMask(4294967295)),U.clear(ce)},this.clearColor=function(){this.clear(!0,!1,!1)},this.clearDepth=function(){this.clear(!1,!0,!1)},this.clearStencil=function(){this.clear(!1,!1,!0)},this.dispose=function(){t.removeEventListener("webglcontextlost",jt,!1),t.removeEventListener("webglcontextrestored",Ut,!1),t.removeEventListener("webglcontextcreationerror",ot,!1),Ge.dispose(),nt.dispose(),Y.dispose(),Se.dispose(),we.dispose(),qe.dispose(),Me.dispose(),xe.dispose(),Be.dispose(),Fe.dispose(),Fe.removeEventListener("sessionstart",Mt),Fe.removeEventListener("sessionend",Xt),Et.stop()},this.renderBufferDirect=function(A,W,$,ce,X,ge){W===null&&(W=k);let Ee=X.isMesh&&X.matrixWorld.determinant()<0,ke=(function(tt,ii,Kt,Je,He){ii.isScene!==!0&&(ii=k),he.resetTextureUnits();let _i=ii.fog,bo=Je.isMeshStandardMaterial?ii.environment:null,Wa=D===null?y.outputColorSpace:D.isXRRenderTarget===!0?D.texture.colorSpace:Da,$n=(Je.isMeshStandardMaterial?we:Se).get(Je.envMap||bo),xo=Je.vertexColors===!0&&!!Kt.attributes.color&&Kt.attributes.color.itemSize===4,yo=!!Kt.attributes.tangent&&(!!Je.normalMap||Je.anisotropy>0),_o=!!Kt.morphAttributes.position,hn=!!Kt.morphAttributes.normal,Md=!!Kt.morphAttributes.color,ch=0;Je.toneMapped&&(D!==null&&D.isXRRenderTarget!==!0||(ch=y.toneMapping));let hh=Kt.morphAttributes.position||Kt.morphAttributes.normal||Kt.morphAttributes.color,Sd=hh!==void 0?hh.length:0,et=Y.get(Je),wd=v.state.lights;if(ie===!0&&(_===!0||tt!==F)){let vi=tt===F&&Je.id===N;le.setState(Je,tt,vi)}let Mi=!1;Je.version===et.__version?et.needsLights&&et.lightsStateVersion!==wd.state.version||et.outputColorSpace!==Wa||He.isBatchedMesh&&et.batching===!1?Mi=!0:He.isBatchedMesh||et.batching!==!0?He.isBatchedMesh&&et.batchingColor===!0&&He.colorTexture===null||He.isBatchedMesh&&et.batchingColor===!1&&He.colorTexture!==null||He.isInstancedMesh&&et.instancing===!1?Mi=!0:He.isInstancedMesh||et.instancing!==!0?He.isSkinnedMesh&&et.skinning===!1?Mi=!0:He.isSkinnedMesh||et.skinning!==!0?He.isInstancedMesh&&et.instancingColor===!0&&He.instanceColor===null||He.isInstancedMesh&&et.instancingColor===!1&&He.instanceColor!==null||He.isInstancedMesh&&et.instancingMorph===!0&&He.morphTexture===null||He.isInstancedMesh&&et.instancingMorph===!1&&He.morphTexture!==null||et.envMap!==$n||Je.fog===!0&&et.fog!==_i?Mi=!0:et.numClippingPlanes===void 0||et.numClippingPlanes===le.numPlanes&&et.numIntersection===le.numIntersection?(et.vertexAlphas!==xo||et.vertexTangents!==yo||et.morphTargets!==_o||et.morphNormals!==hn||et.morphColors!==Md||et.toneMapping!==ch||et.morphTargetsCount!==Sd)&&(Mi=!0):Mi=!0:Mi=!0:Mi=!0:Mi=!0:(Mi=!0,et.__version=Je.version);let Pn=et.currentProgram;Mi===!0&&(Pn=Cn(Je,ii,He));let uh=!1,ja=!1,Mo=!1,kt=Pn.getUniforms(),un=et.uniforms;if(B.useProgram(Pn.program)&&(uh=!0,ja=!0,Mo=!0),Je.id!==N&&(N=Je.id,ja=!0),uh||F!==tt){B.buffers.depth.getReversed()?(M.copy(tt.projectionMatrix),(function(Ln){let St=Ln.elements;St[2]=.5*St[2]+.5*St[3],St[6]=.5*St[6]+.5*St[7],St[10]=.5*St[10]+.5*St[11],St[14]=.5*St[14]+.5*St[15]})(M),(function(Ln){let St=Ln.elements;St[11]===-1?(St[10]=-St[10]-1,St[14]=-St[14]):(St[10]=-St[10],St[14]=1-St[14])})(M),kt.setValue(U,"projectionMatrix",M)):kt.setValue(U,"projectionMatrix",tt.projectionMatrix),kt.setValue(U,"viewMatrix",tt.matrixWorldInverse);let vi=kt.map.cameraPosition;vi!==void 0&&vi.setValue(U,L.setFromMatrixPosition(tt.matrixWorld)),te.logarithmicDepthBuffer&&kt.setValue(U,"logDepthBufFC",2/(Math.log(tt.far+1)/Math.LN2)),(Je.isMeshPhongMaterial||Je.isMeshToonMaterial||Je.isMeshLambertMaterial||Je.isMeshBasicMaterial||Je.isMeshStandardMaterial||Je.isShaderMaterial)&&kt.setValue(U,"isOrthographic",tt.isOrthographicCamera===!0),F!==tt&&(F=tt,ja=!0,Mo=!0)}if(He.isSkinnedMesh){kt.setOptional(U,He,"bindMatrix"),kt.setOptional(U,He,"bindMatrixInverse");let vi=He.skeleton;vi&&(vi.boneTexture===null&&vi.computeBoneTexture(),kt.setValue(U,"boneTexture",vi.boneTexture,he))}He.isBatchedMesh&&(kt.setOptional(U,He,"batchingTexture"),kt.setValue(U,"batchingTexture",He._matricesTexture,he),kt.setOptional(U,He,"batchingIdTexture"),kt.setValue(U,"batchingIdTexture",He._indirectTexture,he),kt.setOptional(U,He,"batchingColorTexture"),He._colorsTexture!==null&&kt.setValue(U,"batchingColorTexture",He._colorsTexture,he));let So=Kt.morphAttributes;So.position===void 0&&So.normal===void 0&&So.color===void 0||Z.update(He,Kt,Pn),(ja||et.receiveShadow!==He.receiveShadow)&&(et.receiveShadow=He.receiveShadow,kt.setValue(U,"receiveShadow",He.receiveShadow)),Je.isMeshGouraudMaterial&&Je.envMap!==null&&(un.envMap.value=$n,un.flipEnvMap.value=$n.isCubeTexture&&$n.isRenderTargetTexture===!1?-1:1),Je.isMeshStandardMaterial&&Je.envMap===null&&ii.environment!==null&&(un.envMapIntensity.value=ii.environmentIntensity),ja&&(kt.setValue(U,"toneMappingExposure",y.toneMappingExposure),et.needsLights&&(Si=Mo,(zi=un).ambientLightColor.needsUpdate=Si,zi.lightProbe.needsUpdate=Si,zi.directionalLights.needsUpdate=Si,zi.directionalLightShadows.needsUpdate=Si,zi.pointLights.needsUpdate=Si,zi.pointLightShadows.needsUpdate=Si,zi.spotLights.needsUpdate=Si,zi.spotLightShadows.needsUpdate=Si,zi.rectAreaLights.needsUpdate=Si,zi.hemisphereLights.needsUpdate=Si),_i&&Je.fog===!0&&_e.refreshFogUniforms(un,_i),_e.refreshMaterialUniforms(un,Je,pe,ue,v.state.transmissionRenderTarget[tt.id]),ba.upload(U,oh(et),un,he));var zi,Si;if(Je.isShaderMaterial&&Je.uniformsNeedUpdate===!0&&(ba.upload(U,oh(et),un,he),Je.uniformsNeedUpdate=!1),Je.isSpriteMaterial&&kt.setValue(U,"center",He.center),kt.setValue(U,"modelViewMatrix",He.modelViewMatrix),kt.setValue(U,"normalMatrix",He.normalMatrix),kt.setValue(U,"modelMatrix",He.matrixWorld),Je.isShaderMaterial||Je.isRawShaderMaterial){let vi=Je.uniformsGroups;for(let Ln=0,St=vi.length;Ln<St;Ln++){let dh=vi[Ln];xe.update(dh,Pn),xe.bind(dh,Pn)}}return Pn})(A,W,$,ce,X);B.setMaterial(ce,Ee);let ze=$.index,Xe=1;if(ce.wireframe===!0){if(ze=Ue.getWireframeAttribute($),ze===void 0)return;Xe=2}let Ye=$.drawRange,Oe=$.attributes.position,$e=Ye.start*Xe,Lt=(Ye.start+Ye.count)*Xe;ge!==null&&($e=Math.max($e,ge.start*Xe),Lt=Math.min(Lt,(ge.start+ge.count)*Xe)),ze!==null?($e=Math.max($e,0),Lt=Math.min(Lt,ze.count)):Oe!=null&&($e=Math.max($e,0),Lt=Math.min(Lt,Oe.count));let gt=Lt-$e;if(gt<0||gt===1/0)return;let Ft;Me.setup(X,ce,ke,$,ze);let xt=be;if(ze!==null&&(Ft=Ae.get(ze),xt=Re,xt.setIndex(Ft)),X.isMesh)ce.wireframe===!0?(B.setLineWidth(ce.wireframeLinewidth*P()),xt.setMode(U.LINES)):xt.setMode(U.TRIANGLES);else if(X.isLine){let tt=ce.linewidth;tt===void 0&&(tt=1),B.setLineWidth(tt*P()),X.isLineSegments?xt.setMode(U.LINES):X.isLineLoop?xt.setMode(U.LINE_LOOP):xt.setMode(U.LINE_STRIP)}else X.isPoints?xt.setMode(U.POINTS):X.isSprite&&xt.setMode(U.TRIANGLES);if(X.isBatchedMesh)if(X._multiDrawInstances!==null)xt.renderMultiDrawInstances(X._multiDrawStarts,X._multiDrawCounts,X._multiDrawCount,X._multiDrawInstances);else if(O.get("WEBGL_multi_draw"))xt.renderMultiDraw(X._multiDrawStarts,X._multiDrawCounts,X._multiDrawCount);else{let tt=X._multiDrawStarts,ii=X._multiDrawCounts,Kt=X._multiDrawCount,Je=ze?Ae.get(ze).bytesPerElement:1,He=Y.get(ce).currentProgram.getUniforms();for(let _i=0;_i<Kt;_i++)He.setValue(U,"_gl_DrawID",_i),xt.render(tt[_i]/Je,ii[_i])}else if(X.isInstancedMesh)xt.renderInstances($e,gt,X.count);else if($.isInstancedBufferGeometry){let tt=$._maxInstanceCount!==void 0?$._maxInstanceCount:1/0,ii=Math.min($.instanceCount,tt);xt.renderInstances($e,gt,ii)}else xt.render($e,gt)},this.compile=function(A,W,$=null){$===null&&($=A),v=nt.get($),v.init(W),b.push(v),$.traverseVisible((function(X){X.isLight&&X.layers.test(W.layers)&&(v.pushLight(X),X.castShadow&&v.pushShadow(X))})),A!==$&&A.traverseVisible((function(X){X.isLight&&X.layers.test(W.layers)&&(v.pushLight(X),X.castShadow&&v.pushShadow(X))})),v.setupLights();let ce=new Set;return A.traverse((function(X){if(!(X.isMesh||X.isPoints||X.isLine||X.isSprite))return;let ge=X.material;if(ge)if(Array.isArray(ge))for(let Ee=0;Ee<ge.length;Ee++){let ke=ge[Ee];Ui(ke,$,X),ce.add(ke)}else Ui(ge,$,X),ce.add(ge)})),b.pop(),v=null,ce},this.compileAsync=function(A,W,$=null){let ce=this.compile(A,W,$);return new Promise((X=>{function ge(){ce.forEach((function(Ee){Y.get(Ee).currentProgram.isReady()&&ce.delete(Ee)})),ce.size!==0?setTimeout(ge,10):X(A)}O.get("KHR_parallel_shader_compile")!==null?ge():setTimeout(ge,10)}))};let Ve=null;function Mt(){Et.stop()}function Xt(){Et.start()}let Et=new Hu;function gi(A,W,$,ce){if(A.visible===!1)return;if(A.layers.test(W.layers)){if(A.isGroup)$=A.renderOrder;else if(A.isLOD)A.autoUpdate===!0&&A.update(W);else if(A.isLight)v.pushLight(A),A.castShadow&&v.pushShadow(A);else if(A.isSprite){if(!A.frustumCulled||ee.intersectsSprite(A)){ce&&R.setFromMatrixPosition(A.matrixWorld).applyMatrix4(C);let ge=qe.update(A),Ee=A.material;Ee.visible&&m.push(A,ge,Ee,$,R.z,null)}}else if((A.isMesh||A.isLine||A.isPoints)&&(!A.frustumCulled||ee.intersectsObject(A))){let ge=qe.update(A),Ee=A.material;if(ce&&(A.boundingSphere!==void 0?(A.boundingSphere===null&&A.computeBoundingSphere(),R.copy(A.boundingSphere.center)):(ge.boundingSphere===null&&ge.computeBoundingSphere(),R.copy(ge.boundingSphere.center)),R.applyMatrix4(A.matrixWorld).applyMatrix4(C)),Array.isArray(Ee)){let ke=ge.groups;for(let ze=0,Xe=ke.length;ze<Xe;ze++){let Ye=ke[ze],Oe=Ee[Ye.materialIndex];Oe&&Oe.visible&&m.push(A,ge,Oe,$,R.z,Ye)}}else Ee.visible&&m.push(A,ge,Ee,$,R.z,null)}}let X=A.children;for(let ge=0,Ee=X.length;ge<Ee;ge++)gi(X[ge],W,$,ce)}function Rn(A,W,$,ce){let X=A.opaque,ge=A.transmissive,Ee=A.transparent;v.setupLightsView($),ie===!0&&le.setGlobalState(y.clippingPlanes,$),ce&&B.viewport(H.copy(ce)),X.length>0&&Ni(X,W,$),ge.length>0&&Ni(ge,W,$),Ee.length>0&&Ni(Ee,W,$),B.buffers.depth.setTest(!0),B.buffers.depth.setMask(!0),B.buffers.color.setMask(!0),B.setPolygonOffset(!1)}function Ji(A,W,$,ce){if(($.isScene===!0?$.overrideMaterial:null)!==null)return;v.state.transmissionRenderTarget[ce.id]===void 0&&(v.state.transmissionRenderTarget[ce.id]=new Li(1,1,{generateMipmaps:!0,type:O.has("EXT_color_buffer_half_float")||O.has("EXT_color_buffer_float")?Yn:yn,minFilter:fa,samples:4,stencilBuffer:r,resolveDepthBuffer:!1,resolveStencilBuffer:!1,colorSpace:rt.workingColorSpace}));let X=v.state.transmissionRenderTarget[ce.id],ge=ce.viewport||H;X.setSize(ge.z,ge.w);let Ee=y.getRenderTarget();y.setRenderTarget(X),y.getClearColor(q),se=y.getClearAlpha(),se<1&&y.setClearColor(16777215,.5),y.clear(),S&&z.render($);let ke=y.toneMapping;y.toneMapping=0;let ze=ce.viewport;if(ce.viewport!==void 0&&(ce.viewport=void 0),v.setupLightsView(ce),ie===!0&&le.setGlobalState(y.clippingPlanes,ce),Ni(A,$,ce),he.updateMultisampleRenderTarget(X),he.updateRenderTargetMipmap(X),O.has("WEBGL_multisampled_render_to_texture")===!1){let Xe=!1;for(let Ye=0,Oe=W.length;Ye<Oe;Ye++){let $e=W[Ye],Lt=$e.object,gt=$e.geometry,Ft=$e.material,xt=$e.group;if(Ft.side===2&&Lt.layers.test(ce.layers)){let tt=Ft.side;Ft.side=1,Ft.needsUpdate=!0,qa(Lt,$,ce,gt,Ft,xt),Ft.side=tt,Ft.needsUpdate=!0,Xe=!0}}Xe===!0&&(he.updateMultisampleRenderTarget(X),he.updateRenderTargetMipmap(X))}y.setRenderTarget(Ee),y.setClearColor(q,se),ze!==void 0&&(ce.viewport=ze),y.toneMapping=ke}function Ni(A,W,$){let ce=W.isScene===!0?W.overrideMaterial:null;for(let X=0,ge=A.length;X<ge;X++){let Ee=A[X],ke=Ee.object,ze=Ee.geometry,Xe=ce===null?Ee.material:ce,Ye=Ee.group;ke.layers.test($.layers)&&qa(ke,W,$,ze,Xe,Ye)}}function qa(A,W,$,ce,X,ge){A.onBeforeRender(y,W,$,ce,X,ge),A.modelViewMatrix.multiplyMatrices($.matrixWorldInverse,A.matrixWorld),A.normalMatrix.getNormalMatrix(A.modelViewMatrix),X.onBeforeRender(y,W,$,ce,A,ge),X.transparent===!0&&X.side===2&&X.forceSinglePass===!1?(X.side=1,X.needsUpdate=!0,y.renderBufferDirect($,W,ce,X,A,ge),X.side=0,X.needsUpdate=!0,y.renderBufferDirect($,W,ce,X,A,ge),X.side=2):y.renderBufferDirect($,W,ce,X,A,ge),A.onAfterRender(y,W,$,ce,X,ge)}function Cn(A,W,$){W.isScene!==!0&&(W=k);let ce=Y.get(A),X=v.state.lights,ge=v.state.shadowsArray,Ee=X.state.version,ke=Be.getParameters(A,X.state,ge,W,$),ze=Be.getProgramCacheKey(ke),Xe=ce.programs;ce.environment=A.isMeshStandardMaterial?W.environment:null,ce.fog=W.fog,ce.envMap=(A.isMeshStandardMaterial?we:Se).get(A.envMap||ce.environment),ce.envMapRotation=ce.environment!==null&&A.envMap===null?W.environmentRotation:A.envMapRotation,Xe===void 0&&(A.addEventListener("dispose",$t),Xe=new Map,ce.programs=Xe);let Ye=Xe.get(ze);if(Ye!==void 0){if(ce.currentProgram===Ye&&ce.lightsStateVersion===Ee)return lh(A,ke),Ye}else ke.uniforms=Be.getUniforms(A),A.onBeforeCompile(ke,y),Ye=Be.acquireProgram(ke,ze),Xe.set(ze,Ye),ce.uniforms=ke.uniforms;let Oe=ce.uniforms;return(A.isShaderMaterial||A.isRawShaderMaterial)&&A.clipping!==!0||(Oe.clippingPlanes=le.uniform),lh(A,ke),ce.needsLights=(function($e){return $e.isMeshLambertMaterial||$e.isMeshToonMaterial||$e.isMeshPhongMaterial||$e.isMeshStandardMaterial||$e.isShadowMaterial||$e.isShaderMaterial&&$e.lights===!0})(A),ce.lightsStateVersion=Ee,ce.needsLights&&(Oe.ambientLightColor.value=X.state.ambient,Oe.lightProbe.value=X.state.probe,Oe.directionalLights.value=X.state.directional,Oe.directionalLightShadows.value=X.state.directionalShadow,Oe.spotLights.value=X.state.spot,Oe.spotLightShadows.value=X.state.spotShadow,Oe.rectAreaLights.value=X.state.rectArea,Oe.ltc_1.value=X.state.rectAreaLTC1,Oe.ltc_2.value=X.state.rectAreaLTC2,Oe.pointLights.value=X.state.point,Oe.pointLightShadows.value=X.state.pointShadow,Oe.hemisphereLights.value=X.state.hemi,Oe.directionalShadowMap.value=X.state.directionalShadowMap,Oe.directionalShadowMatrix.value=X.state.directionalShadowMatrix,Oe.spotShadowMap.value=X.state.spotShadowMap,Oe.spotLightMatrix.value=X.state.spotLightMatrix,Oe.spotLightMap.value=X.state.spotLightMap,Oe.pointShadowMap.value=X.state.pointShadowMap,Oe.pointShadowMatrix.value=X.state.pointShadowMatrix),ce.currentProgram=Ye,ce.uniformsList=null,Ye}function oh(A){if(A.uniformsList===null){let W=A.currentProgram.getUniforms();A.uniformsList=ba.seqWithValue(W.seq,A.uniforms)}return A.uniformsList}function lh(A,W){let $=Y.get(A);$.outputColorSpace=W.outputColorSpace,$.batching=W.batching,$.batchingColor=W.batchingColor,$.instancing=W.instancing,$.instancingColor=W.instancingColor,$.instancingMorph=W.instancingMorph,$.skinning=W.skinning,$.morphTargets=W.morphTargets,$.morphNormals=W.morphNormals,$.morphColors=W.morphColors,$.morphTargetsCount=W.morphTargetsCount,$.numClippingPlanes=W.numClippingPlanes,$.numIntersection=W.numClipIntersection,$.vertexAlphas=W.vertexAlphas,$.vertexTangents=W.vertexTangents,$.toneMapping=W.toneMapping}Et.setAnimationLoop((function(A){Ve&&Ve(A)})),typeof self<"u"&&Et.setContext(self),this.setAnimationLoop=function(A){Ve=A,Fe.setAnimationLoop(A),A===null?Et.stop():Et.start()},Fe.addEventListener("sessionstart",Mt),Fe.addEventListener("sessionend",Xt),this.render=function(A,W){if(W!==void 0&&W.isCamera!==!0)return void console.error("THREE.WebGLRenderer.render: camera is not an instance of THREE.Camera.");if(w===!0)return;if(A.matrixWorldAutoUpdate===!0&&A.updateMatrixWorld(),W.parent===null&&W.matrixWorldAutoUpdate===!0&&W.updateMatrixWorld(),Fe.enabled===!0&&Fe.isPresenting===!0&&(Fe.cameraAutoUpdate===!0&&Fe.updateCamera(W),W=Fe.getCamera()),A.isScene===!0&&A.onBeforeRender(y,A,W,D),v=nt.get(A,b.length),v.init(W),b.push(v),C.multiplyMatrices(W.projectionMatrix,W.matrixWorldInverse),ee.setFromProjectionMatrix(C),_=this.localClippingEnabled,ie=le.init(this.clippingPlanes,_),m=Ge.get(A,g.length),m.init(),g.push(m),Fe.enabled===!0&&Fe.isPresenting===!0){let ge=y.xr.getDepthSensingMesh();ge!==null&&gi(ge,W,-1/0,y.sortObjects)}gi(A,W,0,y.sortObjects),m.finish(),y.sortObjects===!0&&m.sort(oe,Pe),S=Fe.enabled===!1||Fe.isPresenting===!1||Fe.hasDepthSensing()===!1,S&&z.addToRenderList(m,A),this.info.render.frame++,ie===!0&&le.beginShadows();let $=v.state.shadowsArray;J.render($,A,W),ie===!0&&le.endShadows(),this.info.autoReset===!0&&this.info.reset();let ce=m.opaque,X=m.transmissive;if(v.setupLights(),W.isArrayCamera){let ge=W.cameras;if(X.length>0)for(let Ee=0,ke=ge.length;Ee<ke;Ee++)Ji(ce,X,A,ge[Ee]);S&&z.render(A);for(let Ee=0,ke=ge.length;Ee<ke;Ee++){let ze=ge[Ee];Rn(m,A,ze,ze.viewport)}}else X.length>0&&Ji(ce,X,A,W),S&&z.render(A),Rn(m,A,W);D!==null&&(he.updateMultisampleRenderTarget(D),he.updateRenderTargetMipmap(D)),A.isScene===!0&&A.onAfterRender(y,A,W),Me.resetDefaultState(),N=-1,F=null,b.pop(),b.length>0?(v=b[b.length-1],ie===!0&&le.setGlobalState(y.clippingPlanes,v.state.camera)):v=null,g.pop(),m=g.length>0?g[g.length-1]:null},this.getActiveCubeFace=function(){return T},this.getActiveMipmapLevel=function(){return I},this.getRenderTarget=function(){return D},this.setRenderTargetTextures=function(A,W,$){Y.get(A.texture).__webglTexture=W,Y.get(A.depthTexture).__webglTexture=$;let ce=Y.get(A);ce.__hasExternalTextures=!0,ce.__autoAllocateDepthBuffer=$===void 0,ce.__autoAllocateDepthBuffer||O.has("WEBGL_multisampled_render_to_texture")===!0&&(console.warn("THREE.WebGLRenderer: Render-to-texture extension was disabled because an external texture was provided"),ce.__useRenderToTexture=!1)},this.setRenderTargetFramebuffer=function(A,W){let $=Y.get(A);$.__webglFramebuffer=W,$.__useDefaultFramebuffer=W===void 0},this.setRenderTarget=function(A,W=0,$=0){D=A,T=W,I=$;let ce=!0,X=null,ge=!1,Ee=!1;if(A){let ke=Y.get(A);if(ke.__useDefaultFramebuffer!==void 0)B.bindFramebuffer(U.FRAMEBUFFER,null),ce=!1;else if(ke.__webglFramebuffer===void 0)he.setupRenderTarget(A);else if(ke.__hasExternalTextures)he.rebindTextures(A,Y.get(A.texture).__webglTexture,Y.get(A.depthTexture).__webglTexture);else if(A.depthBuffer){let Ye=A.depthTexture;if(ke.__boundDepthTexture!==Ye){if(Ye!==null&&Y.has(Ye)&&(A.width!==Ye.image.width||A.height!==Ye.image.height))throw new Error("WebGLRenderTarget: Attached DepthTexture is initialized to the incorrect size.");he.setupDepthRenderbuffer(A)}}let ze=A.texture;(ze.isData3DTexture||ze.isDataArrayTexture||ze.isCompressedArrayTexture)&&(Ee=!0);let Xe=Y.get(A).__webglFramebuffer;A.isWebGLCubeRenderTarget?(X=Array.isArray(Xe[W])?Xe[W][$]:Xe[W],ge=!0):X=A.samples>0&&he.useMultisampledRTT(A)===!1?Y.get(A).__webglMultisampledFramebuffer:Array.isArray(Xe)?Xe[$]:Xe,H.copy(A.viewport),V.copy(A.scissor),K=A.scissorTest}else H.copy(re).multiplyScalar(pe).floor(),V.copy(G).multiplyScalar(pe).floor(),K=Q;if(B.bindFramebuffer(U.FRAMEBUFFER,X)&&ce&&B.drawBuffers(A,X),B.viewport(H),B.scissor(V),B.setScissorTest(K),ge){let ke=Y.get(A.texture);U.framebufferTexture2D(U.FRAMEBUFFER,U.COLOR_ATTACHMENT0,U.TEXTURE_CUBE_MAP_POSITIVE_X+W,ke.__webglTexture,$)}else if(Ee){let ke=Y.get(A.texture),ze=W||0;U.framebufferTextureLayer(U.FRAMEBUFFER,U.COLOR_ATTACHMENT0,ke.__webglTexture,$||0,ze)}N=-1},this.readRenderTargetPixels=function(A,W,$,ce,X,ge,Ee){if(!A||!A.isWebGLRenderTarget)return void console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not THREE.WebGLRenderTarget.");let ke=Y.get(A).__webglFramebuffer;if(A.isWebGLCubeRenderTarget&&Ee!==void 0&&(ke=ke[Ee]),ke){B.bindFramebuffer(U.FRAMEBUFFER,ke);try{let ze=A.texture,Xe=ze.format,Ye=ze.type;if(!te.textureFormatReadable(Xe))return void console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not in RGBA or implementation defined format.");if(!te.textureTypeReadable(Ye))return void console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not in UnsignedByteType or implementation defined type.");W>=0&&W<=A.width-ce&&$>=0&&$<=A.height-X&&U.readPixels(W,$,ce,X,Le.convert(Xe),Le.convert(Ye),ge)}finally{let ze=D!==null?Y.get(D).__webglFramebuffer:null;B.bindFramebuffer(U.FRAMEBUFFER,ze)}}},this.readRenderTargetPixelsAsync=async function(A,W,$,ce,X,ge,Ee){if(!A||!A.isWebGLRenderTarget)throw new Error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not THREE.WebGLRenderTarget.");let ke=Y.get(A).__webglFramebuffer;if(A.isWebGLCubeRenderTarget&&Ee!==void 0&&(ke=ke[Ee]),ke){let ze=A.texture,Xe=ze.format,Ye=ze.type;if(!te.textureFormatReadable(Xe))throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: renderTarget is not in RGBA or implementation defined format.");if(!te.textureTypeReadable(Ye))throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: renderTarget is not in UnsignedByteType or implementation defined type.");if(W>=0&&W<=A.width-ce&&$>=0&&$<=A.height-X){B.bindFramebuffer(U.FRAMEBUFFER,ke);let Oe=U.createBuffer();U.bindBuffer(U.PIXEL_PACK_BUFFER,Oe),U.bufferData(U.PIXEL_PACK_BUFFER,ge.byteLength,U.STREAM_READ),U.readPixels(W,$,ce,X,Le.convert(Xe),Le.convert(Ye),0);let $e=D!==null?Y.get(D).__webglFramebuffer:null;B.bindFramebuffer(U.FRAMEBUFFER,$e);let Lt=U.fenceSync(U.SYNC_GPU_COMMANDS_COMPLETE,0);return U.flush(),await(function(gt,Ft,xt){return new Promise((function(tt,ii){setTimeout((function Kt(){switch(gt.clientWaitSync(Ft,gt.SYNC_FLUSH_COMMANDS_BIT,0)){case gt.WAIT_FAILED:ii();break;case gt.TIMEOUT_EXPIRED:setTimeout(Kt,xt);break;default:tt()}}),xt)}))})(U,Lt,4),U.bindBuffer(U.PIXEL_PACK_BUFFER,Oe),U.getBufferSubData(U.PIXEL_PACK_BUFFER,0,ge),U.deleteBuffer(Oe),U.deleteSync(Lt),ge}throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: requested read bounds are out of range.")}},this.copyFramebufferToTexture=function(A,W=null,$=0){A.isTexture!==!0&&(nr("WebGLRenderer: copyFramebufferToTexture function signature has changed."),W=arguments[0]||null,A=arguments[1]);let ce=Math.pow(2,-$),X=Math.floor(A.image.width*ce),ge=Math.floor(A.image.height*ce),Ee=W!==null?W.x:0,ke=W!==null?W.y:0;he.setTexture2D(A,0),U.copyTexSubImage2D(U.TEXTURE_2D,$,0,0,Ee,ke,X,ge),B.unbindTexture()},this.copyTextureToTexture=function(A,W,$=null,ce=null,X=0){let ge,Ee,ke,ze,Xe,Ye,Oe,$e,Lt;A.isTexture!==!0&&(nr("WebGLRenderer: copyTextureToTexture function signature has changed."),ce=arguments[0]||null,A=arguments[1],W=arguments[2],X=arguments[3]||0,$=null);let gt=A.isCompressedTexture?A.mipmaps[X]:A.image;$!==null?(ge=$.max.x-$.min.x,Ee=$.max.y-$.min.y,ke=$.isBox3?$.max.z-$.min.z:1,ze=$.min.x,Xe=$.min.y,Ye=$.isBox3?$.min.z:0):(ge=gt.width,Ee=gt.height,ke=gt.depth||1,ze=0,Xe=0,Ye=0),ce!==null?(Oe=ce.x,$e=ce.y,Lt=ce.z):(Oe=0,$e=0,Lt=0);let Ft=Le.convert(W.format),xt=Le.convert(W.type),tt;W.isData3DTexture?(he.setTexture3D(W,0),tt=U.TEXTURE_3D):W.isDataArrayTexture||W.isCompressedArrayTexture?(he.setTexture2DArray(W,0),tt=U.TEXTURE_2D_ARRAY):(he.setTexture2D(W,0),tt=U.TEXTURE_2D),U.pixelStorei(U.UNPACK_FLIP_Y_WEBGL,W.flipY),U.pixelStorei(U.UNPACK_PREMULTIPLY_ALPHA_WEBGL,W.premultiplyAlpha),U.pixelStorei(U.UNPACK_ALIGNMENT,W.unpackAlignment);let ii=U.getParameter(U.UNPACK_ROW_LENGTH),Kt=U.getParameter(U.UNPACK_IMAGE_HEIGHT),Je=U.getParameter(U.UNPACK_SKIP_PIXELS),He=U.getParameter(U.UNPACK_SKIP_ROWS),_i=U.getParameter(U.UNPACK_SKIP_IMAGES);U.pixelStorei(U.UNPACK_ROW_LENGTH,gt.width),U.pixelStorei(U.UNPACK_IMAGE_HEIGHT,gt.height),U.pixelStorei(U.UNPACK_SKIP_PIXELS,ze),U.pixelStorei(U.UNPACK_SKIP_ROWS,Xe),U.pixelStorei(U.UNPACK_SKIP_IMAGES,Ye);let bo=A.isDataArrayTexture||A.isData3DTexture,Wa=W.isDataArrayTexture||W.isData3DTexture;if(A.isRenderTargetTexture||A.isDepthTexture){let $n=Y.get(A),xo=Y.get(W),yo=Y.get($n.__renderTarget),_o=Y.get(xo.__renderTarget);B.bindFramebuffer(U.READ_FRAMEBUFFER,yo.__webglFramebuffer),B.bindFramebuffer(U.DRAW_FRAMEBUFFER,_o.__webglFramebuffer);for(let hn=0;hn<ke;hn++)bo&&U.framebufferTextureLayer(U.READ_FRAMEBUFFER,U.COLOR_ATTACHMENT0,Y.get(A).__webglTexture,X,Ye+hn),A.isDepthTexture?(Wa&&U.framebufferTextureLayer(U.DRAW_FRAMEBUFFER,U.COLOR_ATTACHMENT0,Y.get(W).__webglTexture,X,Lt+hn),U.blitFramebuffer(ze,Xe,ge,Ee,Oe,$e,ge,Ee,U.DEPTH_BUFFER_BIT,U.NEAREST)):Wa?U.copyTexSubImage3D(tt,X,Oe,$e,Lt+hn,ze,Xe,ge,Ee):U.copyTexSubImage2D(tt,X,Oe,$e,Lt+hn,ze,Xe,ge,Ee);B.bindFramebuffer(U.READ_FRAMEBUFFER,null),B.bindFramebuffer(U.DRAW_FRAMEBUFFER,null)}else Wa?A.isDataTexture||A.isData3DTexture?U.texSubImage3D(tt,X,Oe,$e,Lt,ge,Ee,ke,Ft,xt,gt.data):W.isCompressedArrayTexture?U.compressedTexSubImage3D(tt,X,Oe,$e,Lt,ge,Ee,ke,Ft,gt.data):U.texSubImage3D(tt,X,Oe,$e,Lt,ge,Ee,ke,Ft,xt,gt):A.isDataTexture?U.texSubImage2D(U.TEXTURE_2D,X,Oe,$e,ge,Ee,Ft,xt,gt.data):A.isCompressedTexture?U.compressedTexSubImage2D(U.TEXTURE_2D,X,Oe,$e,gt.width,gt.height,Ft,gt.data):U.texSubImage2D(U.TEXTURE_2D,X,Oe,$e,ge,Ee,Ft,xt,gt);U.pixelStorei(U.UNPACK_ROW_LENGTH,ii),U.pixelStorei(U.UNPACK_IMAGE_HEIGHT,Kt),U.pixelStorei(U.UNPACK_SKIP_PIXELS,Je),U.pixelStorei(U.UNPACK_SKIP_ROWS,He),U.pixelStorei(U.UNPACK_SKIP_IMAGES,_i),X===0&&W.generateMipmaps&&U.generateMipmap(tt),B.unbindTexture()},this.copyTextureToTexture3D=function(A,W,$=null,ce=null,X=0){return A.isTexture!==!0&&(nr("WebGLRenderer: copyTextureToTexture3D function signature has changed."),$=arguments[0]||null,ce=arguments[1]||null,A=arguments[2],W=arguments[3],X=arguments[4]||0),nr('WebGLRenderer: copyTextureToTexture3D function has been deprecated. Use "copyTextureToTexture" instead.'),this.copyTextureToTexture(A,W,$,ce,X)},this.initRenderTarget=function(A){Y.get(A).__webglFramebuffer===void 0&&he.setupRenderTarget(A)},this.initTexture=function(A){A.isCubeTexture?he.setTextureCube(A,0):A.isData3DTexture?he.setTexture3D(A,0):A.isDataArrayTexture||A.isCompressedArrayTexture?he.setTexture2DArray(A,0):he.setTexture2D(A,0),B.unbindTexture()},this.resetState=function(){T=0,I=0,D=null,B.reset(),Me.reset()},typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("observe",{detail:this}))}get coordinateSystem(){return Sa}get outputColorSpace(){return this._outputColorSpace}set outputColorSpace(e){this._outputColorSpace=e;let t=this.getContext();t.drawingBufferColorspace=rt._getDrawingBufferColorSpace(e),t.unpackColorSpace=rt._getUnpackColorSpace()}},Ns=class a{constructor(e,t=25e-5){this.isFogExp2=!0,this.name="",this.color=new me(e),this.density=t}clone(){return new a(this.color,this.density)}toJSON(){return{type:"FogExp2",name:this.name,color:this.color.getHex(),density:this.density}}},zs=class a{constructor(e,t=1,i=1e3){this.isFog=!0,this.name="",this.color=new me(e),this.near=t,this.far=i}clone(){return new a(this.color,this.near,this.far)}toJSON(){return{type:"Fog",name:this.name,color:this.color.getHex(),near:this.near,far:this.far}}},on=class extends Gt{constructor(){super(),this.isScene=!0,this.type="Scene",this.background=null,this.environment=null,this.fog=null,this.backgroundBlurriness=0,this.backgroundIntensity=1,this.backgroundRotation=new ui,this.environmentIntensity=1,this.environmentRotation=new ui,this.overrideMaterial=null,typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("observe",{detail:this}))}copy(e,t){return super.copy(e,t),e.background!==null&&(this.background=e.background.clone()),e.environment!==null&&(this.environment=e.environment.clone()),e.fog!==null&&(this.fog=e.fog.clone()),this.backgroundBlurriness=e.backgroundBlurriness,this.backgroundIntensity=e.backgroundIntensity,this.backgroundRotation.copy(e.backgroundRotation),this.environmentIntensity=e.environmentIntensity,this.environmentRotation.copy(e.environmentRotation),e.overrideMaterial!==null&&(this.overrideMaterial=e.overrideMaterial.clone()),this.matrixAutoUpdate=e.matrixAutoUpdate,this}toJSON(e){let t=super.toJSON(e);return this.fog!==null&&(t.object.fog=this.fog.toJSON()),this.backgroundBlurriness>0&&(t.object.backgroundBlurriness=this.backgroundBlurriness),this.backgroundIntensity!==1&&(t.object.backgroundIntensity=this.backgroundIntensity),t.object.backgroundRotation=this.backgroundRotation.toArray(),this.environmentIntensity!==1&&(t.object.environmentIntensity=this.environmentIntensity),t.object.environmentRotation=this.environmentRotation.toArray(),t}},fr=class{constructor(e,t){this.isInterleavedBuffer=!0,this.array=e,this.stride=t,this.count=e!==void 0?e.length/t:0,this.usage=Ol,this.updateRanges=[],this.version=0,this.uuid=Gi()}onUploadCallback(){}set needsUpdate(e){e===!0&&this.version++}setUsage(e){return this.usage=e,this}addUpdateRange(e,t){this.updateRanges.push({start:e,count:t})}clearUpdateRanges(){this.updateRanges.length=0}copy(e){return this.array=new e.array.constructor(e.array),this.count=e.count,this.stride=e.stride,this.usage=e.usage,this}copyAt(e,t,i){e*=this.stride,i*=t.stride;for(let n=0,r=this.stride;n<r;n++)this.array[e+n]=t.array[i+n];return this}set(e,t=0){return this.array.set(e,t),this}clone(e){e.arrayBuffers===void 0&&(e.arrayBuffers={}),this.array.buffer._uuid===void 0&&(this.array.buffer._uuid=Gi()),e.arrayBuffers[this.array.buffer._uuid]===void 0&&(e.arrayBuffers[this.array.buffer._uuid]=this.array.slice(0).buffer);let t=new this.array.constructor(e.arrayBuffers[this.array.buffer._uuid]),i=new this.constructor(t,this.stride);return i.setUsage(this.usage),i}onUpload(e){return this.onUploadCallback=e,this}toJSON(e){return e.arrayBuffers===void 0&&(e.arrayBuffers={}),this.array.buffer._uuid===void 0&&(this.array.buffer._uuid=Gi()),e.arrayBuffers[this.array.buffer._uuid]===void 0&&(e.arrayBuffers[this.array.buffer._uuid]=Array.from(new Uint32Array(this.array.buffer))),{uuid:this.uuid,buffer:this.array.buffer._uuid,type:this.array.constructor.name,stride:this.stride}}},ni=new E,mr=class a{constructor(e,t,i,n=!1){this.isInterleavedBufferAttribute=!0,this.name="",this.data=e,this.itemSize=t,this.offset=i,this.normalized=n}get count(){return this.data.count}get array(){return this.data.array}set needsUpdate(e){this.data.needsUpdate=e}applyMatrix4(e){for(let t=0,i=this.data.count;t<i;t++)ni.fromBufferAttribute(this,t),ni.applyMatrix4(e),this.setXYZ(t,ni.x,ni.y,ni.z);return this}applyNormalMatrix(e){for(let t=0,i=this.count;t<i;t++)ni.fromBufferAttribute(this,t),ni.applyNormalMatrix(e),this.setXYZ(t,ni.x,ni.y,ni.z);return this}transformDirection(e){for(let t=0,i=this.count;t<i;t++)ni.fromBufferAttribute(this,t),ni.transformDirection(e),this.setXYZ(t,ni.x,ni.y,ni.z);return this}getComponent(e,t){let i=this.array[e*this.data.stride+this.offset+t];return this.normalized&&(i=Ai(i,this.array)),i}setComponent(e,t,i){return this.normalized&&(i=ut(i,this.array)),this.data.array[e*this.data.stride+this.offset+t]=i,this}setX(e,t){return this.normalized&&(t=ut(t,this.array)),this.data.array[e*this.data.stride+this.offset]=t,this}setY(e,t){return this.normalized&&(t=ut(t,this.array)),this.data.array[e*this.data.stride+this.offset+1]=t,this}setZ(e,t){return this.normalized&&(t=ut(t,this.array)),this.data.array[e*this.data.stride+this.offset+2]=t,this}setW(e,t){return this.normalized&&(t=ut(t,this.array)),this.data.array[e*this.data.stride+this.offset+3]=t,this}getX(e){let t=this.data.array[e*this.data.stride+this.offset];return this.normalized&&(t=Ai(t,this.array)),t}getY(e){let t=this.data.array[e*this.data.stride+this.offset+1];return this.normalized&&(t=Ai(t,this.array)),t}getZ(e){let t=this.data.array[e*this.data.stride+this.offset+2];return this.normalized&&(t=Ai(t,this.array)),t}getW(e){let t=this.data.array[e*this.data.stride+this.offset+3];return this.normalized&&(t=Ai(t,this.array)),t}setXY(e,t,i){return e=e*this.data.stride+this.offset,this.normalized&&(t=ut(t,this.array),i=ut(i,this.array)),this.data.array[e+0]=t,this.data.array[e+1]=i,this}setXYZ(e,t,i,n){return e=e*this.data.stride+this.offset,this.normalized&&(t=ut(t,this.array),i=ut(i,this.array),n=ut(n,this.array)),this.data.array[e+0]=t,this.data.array[e+1]=i,this.data.array[e+2]=n,this}setXYZW(e,t,i,n,r){return e=e*this.data.stride+this.offset,this.normalized&&(t=ut(t,this.array),i=ut(i,this.array),n=ut(n,this.array),r=ut(r,this.array)),this.data.array[e+0]=t,this.data.array[e+1]=i,this.data.array[e+2]=n,this.data.array[e+3]=r,this}clone(e){if(e===void 0){console.log("THREE.InterleavedBufferAttribute.clone(): Cloning an interleaved buffer attribute will de-interleave buffer data.");let t=[];for(let i=0;i<this.count;i++){let n=i*this.data.stride+this.offset;for(let r=0;r<this.itemSize;r++)t.push(this.data.array[n+r])}return new Tt(new this.array.constructor(t),this.itemSize,this.normalized)}return e.interleavedBuffers===void 0&&(e.interleavedBuffers={}),e.interleavedBuffers[this.data.uuid]===void 0&&(e.interleavedBuffers[this.data.uuid]=this.data.clone(e)),new a(e.interleavedBuffers[this.data.uuid],this.itemSize,this.offset,this.normalized)}toJSON(e){if(e===void 0){console.log("THREE.InterleavedBufferAttribute.toJSON(): Serializing an interleaved buffer attribute will de-interleave buffer data.");let t=[];for(let i=0;i<this.count;i++){let n=i*this.data.stride+this.offset;for(let r=0;r<this.itemSize;r++)t.push(this.data.array[n+r])}return{itemSize:this.itemSize,type:this.array.constructor.name,array:t,normalized:this.normalized}}return e.interleavedBuffers===void 0&&(e.interleavedBuffers={}),e.interleavedBuffers[this.data.uuid]===void 0&&(e.interleavedBuffers[this.data.uuid]=this.data.toJSON(e)),{isInterleavedBufferAttribute:!0,itemSize:this.itemSize,data:this.data.uuid,offset:this.offset,normalized:this.normalized}}};var Vm=new E,Hm=new E,qm=new E,Wm=new de,jm=new de,Xm=new je,Km=new E,Ym=new E,Jm=new E,Zm=new de,$m=new de,Qm=new de;var eg=new E,tg=new E;var ig=new E,ng=new lt,ag=new lt,rg=new E,sg=new je,og=new E,lg=new hi,cg=new je,hg=new Ta;var tc=class extends ri{constructor(e=null,t=1,i=1,n,r,s,o,l,c=1003,h=1003,u,d){super(null,s,o,l,c,h,n,r,u,d),this.isDataTexture=!0,this.image={data:e,width:t,height:i},this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1}},ug=new je,dg=new je;var Vn=class extends Tt{constructor(e,t,i,n=1){super(e,t,i),this.isInstancedBufferAttribute=!0,this.meshPerAttribute=n}copy(e){return super.copy(e),this.meshPerAttribute=e.meshPerAttribute,this}toJSON(){let e=super.toJSON();return e.meshPerAttribute=this.meshPerAttribute,e.isInstancedBufferAttribute=!0,e}},da=new je,lu=new je,cs=[],cu=new Ii,Yf=new je,Qa=new Ne,er=new hi,gr=class extends Ne{constructor(e,t,i){super(e,t),this.isInstancedMesh=!0,this.instanceMatrix=new Vn(new Float32Array(16*i),16),this.instanceColor=null,this.morphTexture=null,this.count=i,this.boundingBox=null,this.boundingSphere=null;for(let n=0;n<i;n++)this.setMatrixAt(n,Yf)}computeBoundingBox(){let e=this.geometry,t=this.count;this.boundingBox===null&&(this.boundingBox=new Ii),e.boundingBox===null&&e.computeBoundingBox(),this.boundingBox.makeEmpty();for(let i=0;i<t;i++)this.getMatrixAt(i,da),cu.copy(e.boundingBox).applyMatrix4(da),this.boundingBox.union(cu)}computeBoundingSphere(){let e=this.geometry,t=this.count;this.boundingSphere===null&&(this.boundingSphere=new hi),e.boundingSphere===null&&e.computeBoundingSphere(),this.boundingSphere.makeEmpty();for(let i=0;i<t;i++)this.getMatrixAt(i,da),er.copy(e.boundingSphere).applyMatrix4(da),this.boundingSphere.union(er)}copy(e,t){return super.copy(e,t),this.instanceMatrix.copy(e.instanceMatrix),e.morphTexture!==null&&(this.morphTexture=e.morphTexture.clone()),e.instanceColor!==null&&(this.instanceColor=e.instanceColor.clone()),this.count=e.count,e.boundingBox!==null&&(this.boundingBox=e.boundingBox.clone()),e.boundingSphere!==null&&(this.boundingSphere=e.boundingSphere.clone()),this}getColorAt(e,t){t.fromArray(this.instanceColor.array,3*e)}getMatrixAt(e,t){t.fromArray(this.instanceMatrix.array,16*e)}getMorphAt(e,t){let i=t.morphTargetInfluences,n=this.morphTexture.source.data.data,r=e*(i.length+1)+1;for(let s=0;s<i.length;s++)i[s]=n[r+s]}raycast(e,t){let i=this.matrixWorld,n=this.count;if(Qa.geometry=this.geometry,Qa.material=this.material,Qa.material!==void 0&&(this.boundingSphere===null&&this.computeBoundingSphere(),er.copy(this.boundingSphere),er.applyMatrix4(i),e.ray.intersectsSphere(er)!==!1))for(let r=0;r<n;r++){this.getMatrixAt(r,da),lu.multiplyMatrices(i,da),Qa.matrixWorld=lu,Qa.raycast(e,cs);for(let s=0,o=cs.length;s<o;s++){let l=cs[s];l.instanceId=r,l.object=this,t.push(l)}cs.length=0}}setColorAt(e,t){this.instanceColor===null&&(this.instanceColor=new Vn(new Float32Array(3*this.instanceMatrix.count).fill(1),3)),t.toArray(this.instanceColor.array,3*e)}setMatrixAt(e,t){t.toArray(this.instanceMatrix.array,16*e)}setMorphAt(e,t){let i=t.morphTargetInfluences,n=i.length+1;this.morphTexture===null&&(this.morphTexture=new tc(new Float32Array(n*this.count),n,this.count,Nc,Fi));let r=this.morphTexture.source.data.data,s=0;for(let c=0;c<i.length;c++)s+=i[c];let o=this.geometry.morphTargetsRelative?1:1-s,l=n*e;r[l]=o,r.set(i,l+1)}updateMorphTargets(){}dispose(){return this.dispatchEvent({type:"dispose"}),this.morphTexture!==null&&(this.morphTexture.dispose(),this.morphTexture=null),this}};var ic=class{constructor(){this.index=0,this.pool=[],this.list=[]}push(e,t,i,n){let r=this.pool,s=this.list;this.index>=r.length&&r.push({start:-1,count:-1,z:-1,index:-1});let o=r[this.index];s.push(o),this.index++,o.start=e,o.count=t,o.z=i,o.index=n}reset(){this.list.length=0,this.index=0}},pg=new je,fg=new me(1,1,1),mg=new Aa,gg=new Ii,vg=new hi,bg=new E,xg=new E,yg=new E,_g=new ic,Mg=new Ne;var Os=class extends Vi{static get type(){return"LineBasicMaterial"}constructor(e){super(),this.isLineBasicMaterial=!0,this.color=new me(16777215),this.map=null,this.linewidth=1,this.linecap="round",this.linejoin="round",this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.linewidth=e.linewidth,this.linecap=e.linecap,this.linejoin=e.linejoin,this.fog=e.fog,this}},Fs=new E,Bs=new E,hu=new je,tr=new Ta,hs=new hi,$o=new E,uu=new E,vr=class extends Gt{constructor(e=new at,t=new Os){super(),this.isLine=!0,this.type="Line",this.geometry=e,this.material=t,this.updateMorphTargets()}copy(e,t){return super.copy(e,t),this.material=Array.isArray(e.material)?e.material.slice():e.material,this.geometry=e.geometry,this}computeLineDistances(){let e=this.geometry;if(e.index===null){let t=e.attributes.position,i=[0];for(let n=1,r=t.count;n<r;n++)Fs.fromBufferAttribute(t,n-1),Bs.fromBufferAttribute(t,n),i[n]=i[n-1],i[n]+=Fs.distanceTo(Bs);e.setAttribute("lineDistance",new Ie(i,1))}else console.warn("THREE.Line.computeLineDistances(): Computation only possible with non-indexed BufferGeometry.");return this}raycast(e,t){let i=this.geometry,n=this.matrixWorld,r=e.params.Line.threshold,s=i.drawRange;if(i.boundingSphere===null&&i.computeBoundingSphere(),hs.copy(i.boundingSphere),hs.applyMatrix4(n),hs.radius+=r,e.ray.intersectsSphere(hs)===!1)return;hu.copy(n).invert(),tr.copy(e.ray).applyMatrix4(hu);let o=r/((this.scale.x+this.scale.y+this.scale.z)/3),l=o*o,c=this.isLineSegments?2:1,h=i.index,u=i.attributes.position;if(h!==null){let d=Math.max(0,s.start),p=Math.min(h.count,s.start+s.count);for(let f=d,x=p-1;f<x;f+=c){let m=h.getX(f),v=h.getX(f+1),g=us(this,e,tr,l,m,v);g&&t.push(g)}if(this.isLineLoop){let f=h.getX(p-1),x=h.getX(d),m=us(this,e,tr,l,f,x);m&&t.push(m)}}else{let d=Math.max(0,s.start),p=Math.min(u.count,s.start+s.count);for(let f=d,x=p-1;f<x;f+=c){let m=us(this,e,tr,l,f,f+1);m&&t.push(m)}if(this.isLineLoop){let f=us(this,e,tr,l,p-1,d);f&&t.push(f)}}}updateMorphTargets(){let e=this.geometry.morphAttributes,t=Object.keys(e);if(t.length>0){let i=e[t[0]];if(i!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let n=0,r=i.length;n<r;n++){let s=i[n].name||String(n);this.morphTargetInfluences.push(0),this.morphTargetDictionary[s]=n}}}}};function us(a,e,t,i,n,r){let s=a.geometry.attributes.position;if(Fs.fromBufferAttribute(s,n),Bs.fromBufferAttribute(s,r),t.distanceSqToSegment(Fs,Bs,$o,uu)>i)return;$o.applyMatrix4(a.matrixWorld);let o=e.ray.origin.distanceTo($o);return o<e.near||o>e.far?void 0:{distance:o,point:uu.clone().applyMatrix4(a.matrixWorld),index:n,face:null,faceIndex:null,barycoord:null,object:a}}var du=new E,pu=new E,Gs=class extends vr{constructor(e,t){super(e,t),this.isLineSegments=!0,this.type="LineSegments"}computeLineDistances(){let e=this.geometry;if(e.index===null){let t=e.attributes.position,i=[];for(let n=0,r=t.count;n<r;n+=2)du.fromBufferAttribute(t,n),pu.fromBufferAttribute(t,n+1),i[n]=n===0?0:i[n-1],i[n+1]=i[n]+du.distanceTo(pu);e.setAttribute("lineDistance",new Ie(i,1))}else console.warn("THREE.LineSegments.computeLineDistances(): Computation only possible with non-indexed BufferGeometry.");return this}};var nc=class extends Vi{static get type(){return"PointsMaterial"}constructor(e){super(),this.isPointsMaterial=!0,this.color=new me(16777215),this.map=null,this.alphaMap=null,this.size=1,this.sizeAttenuation=!0,this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.alphaMap=e.alphaMap,this.size=e.size,this.sizeAttenuation=e.sizeAttenuation,this.fog=e.fog,this}},fu=new je,ac=new Ta,ds=new hi,ps=new E,Vs=class extends Gt{constructor(e=new at,t=new nc){super(),this.isPoints=!0,this.type="Points",this.geometry=e,this.material=t,this.updateMorphTargets()}copy(e,t){return super.copy(e,t),this.material=Array.isArray(e.material)?e.material.slice():e.material,this.geometry=e.geometry,this}raycast(e,t){let i=this.geometry,n=this.matrixWorld,r=e.params.Points.threshold,s=i.drawRange;if(i.boundingSphere===null&&i.computeBoundingSphere(),ds.copy(i.boundingSphere),ds.applyMatrix4(n),ds.radius+=r,e.ray.intersectsSphere(ds)===!1)return;fu.copy(n).invert(),ac.copy(e.ray).applyMatrix4(fu);let o=r/((this.scale.x+this.scale.y+this.scale.z)/3),l=o*o,c=i.index,h=i.attributes.position;if(c!==null)for(let u=Math.max(0,s.start),d=Math.min(c.count,s.start+s.count);u<d;u++){let p=c.getX(u);ps.fromBufferAttribute(h,p),mu(ps,p,l,n,e,t,this)}else for(let u=Math.max(0,s.start),d=Math.min(h.count,s.start+s.count);u<d;u++)ps.fromBufferAttribute(h,u),mu(ps,u,l,n,e,t,this)}updateMorphTargets(){let e=this.geometry.morphAttributes,t=Object.keys(e);if(t.length>0){let i=e[t[0]];if(i!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let n=0,r=i.length;n<r;n++){let s=i[n].name||String(n);this.morphTargetInfluences.push(0),this.morphTargetDictionary[s]=n}}}}};function mu(a,e,t,i,n,r,s){let o=ac.distanceSqToPoint(a);if(o<t){let l=new E;ac.closestPointToPoint(a,l),l.applyMatrix4(i);let c=n.ray.origin.distanceTo(l);if(c<n.near||c>n.far)return;r.push({distance:c,distanceToRay:Math.sqrt(o),point:l,index:e,face:null,faceIndex:null,barycoord:null,object:s})}}var di=class extends ri{constructor(e,t,i,n,r,s,o,l,c){super(e,t,i,n,r,s,o,l,c),this.isCanvasTexture=!0,this.needsUpdate=!0}},xi=class{constructor(){this.type="Curve",this.arcLengthDivisions=200}getPoint(){return console.warn("THREE.Curve: .getPoint() not implemented."),null}getPointAt(e,t){let i=this.getUtoTmapping(e);return this.getPoint(i,t)}getPoints(e=5){let t=[];for(let i=0;i<=e;i++)t.push(this.getPoint(i/e));return t}getSpacedPoints(e=5){let t=[];for(let i=0;i<=e;i++)t.push(this.getPointAt(i/e));return t}getLength(){let e=this.getLengths();return e[e.length-1]}getLengths(e=this.arcLengthDivisions){if(this.cacheArcLengths&&this.cacheArcLengths.length===e+1&&!this.needsUpdate)return this.cacheArcLengths;this.needsUpdate=!1;let t=[],i,n=this.getPoint(0),r=0;t.push(0);for(let s=1;s<=e;s++)i=this.getPoint(s/e),r+=i.distanceTo(n),t.push(r),n=i;return this.cacheArcLengths=t,t}updateArcLengths(){this.needsUpdate=!0,this.getLengths()}getUtoTmapping(e,t){let i=this.getLengths(),n=0,r=i.length,s;s=t||e*i[r-1];let o,l=0,c=r-1;for(;l<=c;)if(n=Math.floor(l+(c-l)/2),o=i[n]-s,o<0)l=n+1;else{if(!(o>0)){c=n;break}c=n-1}if(n=c,i[n]===s)return n/(r-1);let h=i[n];return(n+(s-h)/(i[n+1]-h))/(r-1)}getTangent(e,t){let n=e-1e-4,r=e+1e-4;n<0&&(n=0),r>1&&(r=1);let s=this.getPoint(n),o=this.getPoint(r),l=t||(s.isVector2?new de:new E);return l.copy(o).sub(s).normalize(),l}getTangentAt(e,t){let i=this.getUtoTmapping(e);return this.getTangent(i,t)}computeFrenetFrames(e,t){let i=new E,n=[],r=[],s=[],o=new E,l=new je;for(let p=0;p<=e;p++){let f=p/e;n[p]=this.getTangentAt(f,new E)}r[0]=new E,s[0]=new E;let c=Number.MAX_VALUE,h=Math.abs(n[0].x),u=Math.abs(n[0].y),d=Math.abs(n[0].z);h<=c&&(c=h,i.set(1,0,0)),u<=c&&(c=u,i.set(0,1,0)),d<=c&&i.set(0,0,1),o.crossVectors(n[0],i).normalize(),r[0].crossVectors(n[0],o),s[0].crossVectors(n[0],r[0]);for(let p=1;p<=e;p++){if(r[p]=r[p-1].clone(),s[p]=s[p-1].clone(),o.crossVectors(n[p-1],n[p]),o.length()>Number.EPSILON){o.normalize();let f=Math.acos(Bt(n[p-1].dot(n[p]),-1,1));r[p].applyMatrix4(l.makeRotationAxis(o,f))}s[p].crossVectors(n[p],r[p])}if(t===!0){let p=Math.acos(Bt(r[0].dot(r[e]),-1,1));p/=e,n[0].dot(o.crossVectors(r[0],r[e]))>0&&(p=-p);for(let f=1;f<=e;f++)r[f].applyMatrix4(l.makeRotationAxis(n[f],p*f)),s[f].crossVectors(n[f],r[f])}return{tangents:n,normals:r,binormals:s}}clone(){return new this.constructor().copy(this)}copy(e){return this.arcLengthDivisions=e.arcLengthDivisions,this}toJSON(){let e={metadata:{version:4.6,type:"Curve",generator:"Curve.toJSON"}};return e.arcLengthDivisions=this.arcLengthDivisions,e.type=this.type,e}fromJSON(e){return this.arcLengthDivisions=e.arcLengthDivisions,this}},br=class extends xi{constructor(e=0,t=0,i=1,n=1,r=0,s=2*Math.PI,o=!1,l=0){super(),this.isEllipseCurve=!0,this.type="EllipseCurve",this.aX=e,this.aY=t,this.xRadius=i,this.yRadius=n,this.aStartAngle=r,this.aEndAngle=s,this.aClockwise=o,this.aRotation=l}getPoint(e,t=new de){let i=t,n=2*Math.PI,r=this.aEndAngle-this.aStartAngle,s=Math.abs(r)<Number.EPSILON;for(;r<0;)r+=n;for(;r>n;)r-=n;r<Number.EPSILON&&(r=s?0:n),this.aClockwise!==!0||s||(r===n?r=-n:r-=n);let o=this.aStartAngle+e*r,l=this.aX+this.xRadius*Math.cos(o),c=this.aY+this.yRadius*Math.sin(o);if(this.aRotation!==0){let h=Math.cos(this.aRotation),u=Math.sin(this.aRotation),d=l-this.aX,p=c-this.aY;l=d*h-p*u+this.aX,c=d*u+p*h+this.aY}return i.set(l,c)}copy(e){return super.copy(e),this.aX=e.aX,this.aY=e.aY,this.xRadius=e.xRadius,this.yRadius=e.yRadius,this.aStartAngle=e.aStartAngle,this.aEndAngle=e.aEndAngle,this.aClockwise=e.aClockwise,this.aRotation=e.aRotation,this}toJSON(){let e=super.toJSON();return e.aX=this.aX,e.aY=this.aY,e.xRadius=this.xRadius,e.yRadius=this.yRadius,e.aStartAngle=this.aStartAngle,e.aEndAngle=this.aEndAngle,e.aClockwise=this.aClockwise,e.aRotation=this.aRotation,e}fromJSON(e){return super.fromJSON(e),this.aX=e.aX,this.aY=e.aY,this.xRadius=e.xRadius,this.yRadius=e.yRadius,this.aStartAngle=e.aStartAngle,this.aEndAngle=e.aEndAngle,this.aClockwise=e.aClockwise,this.aRotation=e.aRotation,this}},rc=class extends br{constructor(e,t,i,n,r,s){super(e,t,i,i,n,r,s),this.isArcCurve=!0,this.type="ArcCurve"}};function Gc(){let a=0,e=0,t=0,i=0;function n(r,s,o,l){a=r,e=o,t=-3*r+3*s-2*o-l,i=2*r-2*s+o+l}return{initCatmullRom:function(r,s,o,l,c){n(s,o,c*(o-r),c*(l-s))},initNonuniformCatmullRom:function(r,s,o,l,c,h,u){let d=(s-r)/c-(o-r)/(c+h)+(o-s)/h,p=(o-s)/h-(l-s)/(h+u)+(l-o)/u;d*=h,p*=h,n(s,o,d,p)},calc:function(r){let s=r*r;return a+e*r+t*s+i*(s*r)}}}var fs=new E,Qo=new Gc,el=new Gc,tl=new Gc,xr=class extends xi{constructor(e=[],t=!1,i="centripetal",n=.5){super(),this.isCatmullRomCurve3=!0,this.type="CatmullRomCurve3",this.points=e,this.closed=t,this.curveType=i,this.tension=n}getPoint(e,t=new E){let i=t,n=this.points,r=n.length,s=(r-(this.closed?0:1))*e,o,l,c=Math.floor(s),h=s-c;this.closed?c+=c>0?0:(Math.floor(Math.abs(c)/r)+1)*r:h===0&&c===r-1&&(c=r-2,h=1),this.closed||c>0?o=n[(c-1)%r]:(fs.subVectors(n[0],n[1]).add(n[0]),o=fs);let u=n[c%r],d=n[(c+1)%r];if(this.closed||c+2<r?l=n[(c+2)%r]:(fs.subVectors(n[r-1],n[r-2]).add(n[r-1]),l=fs),this.curveType==="centripetal"||this.curveType==="chordal"){let p=this.curveType==="chordal"?.5:.25,f=Math.pow(o.distanceToSquared(u),p),x=Math.pow(u.distanceToSquared(d),p),m=Math.pow(d.distanceToSquared(l),p);x<1e-4&&(x=1),f<1e-4&&(f=x),m<1e-4&&(m=x),Qo.initNonuniformCatmullRom(o.x,u.x,d.x,l.x,f,x,m),el.initNonuniformCatmullRom(o.y,u.y,d.y,l.y,f,x,m),tl.initNonuniformCatmullRom(o.z,u.z,d.z,l.z,f,x,m)}else this.curveType==="catmullrom"&&(Qo.initCatmullRom(o.x,u.x,d.x,l.x,this.tension),el.initCatmullRom(o.y,u.y,d.y,l.y,this.tension),tl.initCatmullRom(o.z,u.z,d.z,l.z,this.tension));return i.set(Qo.calc(h),el.calc(h),tl.calc(h)),i}copy(e){super.copy(e),this.points=[];for(let t=0,i=e.points.length;t<i;t++){let n=e.points[t];this.points.push(n.clone())}return this.closed=e.closed,this.curveType=e.curveType,this.tension=e.tension,this}toJSON(){let e=super.toJSON();e.points=[];for(let t=0,i=this.points.length;t<i;t++){let n=this.points[t];e.points.push(n.toArray())}return e.closed=this.closed,e.curveType=this.curveType,e.tension=this.tension,e}fromJSON(e){super.fromJSON(e),this.points=[];for(let t=0,i=e.points.length;t<i;t++){let n=e.points[t];this.points.push(new E().fromArray(n))}return this.closed=e.closed,this.curveType=e.curveType,this.tension=e.tension,this}};function gu(a,e,t,i,n){let r=.5*(i-e),s=.5*(n-t),o=a*a;return(2*t-2*i+r+s)*(a*o)+(-3*t+3*i-2*r-s)*o+r*a+t}function sr(a,e,t,i){return(function(n,r){let s=1-n;return s*s*r})(a,e)+(function(n,r){return 2*(1-n)*n*r})(a,t)+(function(n,r){return n*n*r})(a,i)}function or(a,e,t,i,n){return(function(r,s){let o=1-r;return o*o*o*s})(a,e)+(function(r,s){let o=1-r;return 3*o*o*r*s})(a,t)+(function(r,s){return 3*(1-r)*r*r*s})(a,i)+(function(r,s){return r*r*r*s})(a,n)}var Hs=class extends xi{constructor(e=new de,t=new de,i=new de,n=new de){super(),this.isCubicBezierCurve=!0,this.type="CubicBezierCurve",this.v0=e,this.v1=t,this.v2=i,this.v3=n}getPoint(e,t=new de){let i=t,n=this.v0,r=this.v1,s=this.v2,o=this.v3;return i.set(or(e,n.x,r.x,s.x,o.x),or(e,n.y,r.y,s.y,o.y)),i}copy(e){return super.copy(e),this.v0.copy(e.v0),this.v1.copy(e.v1),this.v2.copy(e.v2),this.v3.copy(e.v3),this}toJSON(){let e=super.toJSON();return e.v0=this.v0.toArray(),e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e.v3=this.v3.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v0.fromArray(e.v0),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this.v3.fromArray(e.v3),this}},sc=class extends xi{constructor(e=new E,t=new E,i=new E,n=new E){super(),this.isCubicBezierCurve3=!0,this.type="CubicBezierCurve3",this.v0=e,this.v1=t,this.v2=i,this.v3=n}getPoint(e,t=new E){let i=t,n=this.v0,r=this.v1,s=this.v2,o=this.v3;return i.set(or(e,n.x,r.x,s.x,o.x),or(e,n.y,r.y,s.y,o.y),or(e,n.z,r.z,s.z,o.z)),i}copy(e){return super.copy(e),this.v0.copy(e.v0),this.v1.copy(e.v1),this.v2.copy(e.v2),this.v3.copy(e.v3),this}toJSON(){let e=super.toJSON();return e.v0=this.v0.toArray(),e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e.v3=this.v3.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v0.fromArray(e.v0),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this.v3.fromArray(e.v3),this}},qs=class extends xi{constructor(e=new de,t=new de){super(),this.isLineCurve=!0,this.type="LineCurve",this.v1=e,this.v2=t}getPoint(e,t=new de){let i=t;return e===1?i.copy(this.v2):(i.copy(this.v2).sub(this.v1),i.multiplyScalar(e).add(this.v1)),i}getPointAt(e,t){return this.getPoint(e,t)}getTangent(e,t=new de){return t.subVectors(this.v2,this.v1).normalize()}getTangentAt(e,t){return this.getTangent(e,t)}copy(e){return super.copy(e),this.v1.copy(e.v1),this.v2.copy(e.v2),this}toJSON(){let e=super.toJSON();return e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this}},oc=class extends xi{constructor(e=new E,t=new E){super(),this.isLineCurve3=!0,this.type="LineCurve3",this.v1=e,this.v2=t}getPoint(e,t=new E){let i=t;return e===1?i.copy(this.v2):(i.copy(this.v2).sub(this.v1),i.multiplyScalar(e).add(this.v1)),i}getPointAt(e,t){return this.getPoint(e,t)}getTangent(e,t=new E){return t.subVectors(this.v2,this.v1).normalize()}getTangentAt(e,t){return this.getTangent(e,t)}copy(e){return super.copy(e),this.v1.copy(e.v1),this.v2.copy(e.v2),this}toJSON(){let e=super.toJSON();return e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this}},Ws=class extends xi{constructor(e=new de,t=new de,i=new de){super(),this.isQuadraticBezierCurve=!0,this.type="QuadraticBezierCurve",this.v0=e,this.v1=t,this.v2=i}getPoint(e,t=new de){let i=t,n=this.v0,r=this.v1,s=this.v2;return i.set(sr(e,n.x,r.x,s.x),sr(e,n.y,r.y,s.y)),i}copy(e){return super.copy(e),this.v0.copy(e.v0),this.v1.copy(e.v1),this.v2.copy(e.v2),this}toJSON(){let e=super.toJSON();return e.v0=this.v0.toArray(),e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v0.fromArray(e.v0),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this}},js=class extends xi{constructor(e=new E,t=new E,i=new E){super(),this.isQuadraticBezierCurve3=!0,this.type="QuadraticBezierCurve3",this.v0=e,this.v1=t,this.v2=i}getPoint(e,t=new E){let i=t,n=this.v0,r=this.v1,s=this.v2;return i.set(sr(e,n.x,r.x,s.x),sr(e,n.y,r.y,s.y),sr(e,n.z,r.z,s.z)),i}copy(e){return super.copy(e),this.v0.copy(e.v0),this.v1.copy(e.v1),this.v2.copy(e.v2),this}toJSON(){let e=super.toJSON();return e.v0=this.v0.toArray(),e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v0.fromArray(e.v0),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this}},Xs=class extends xi{constructor(e=[]){super(),this.isSplineCurve=!0,this.type="SplineCurve",this.points=e}getPoint(e,t=new de){let i=t,n=this.points,r=(n.length-1)*e,s=Math.floor(r),o=r-s,l=n[s===0?s:s-1],c=n[s],h=n[s>n.length-2?n.length-1:s+1],u=n[s>n.length-3?n.length-1:s+2];return i.set(gu(o,l.x,c.x,h.x,u.x),gu(o,l.y,c.y,h.y,u.y)),i}copy(e){super.copy(e),this.points=[];for(let t=0,i=e.points.length;t<i;t++){let n=e.points[t];this.points.push(n.clone())}return this}toJSON(){let e=super.toJSON();e.points=[];for(let t=0,i=this.points.length;t<i;t++){let n=this.points[t];e.points.push(n.toArray())}return e}fromJSON(e){super.fromJSON(e),this.points=[];for(let t=0,i=e.points.length;t<i;t++){let n=e.points[t];this.points.push(new de().fromArray(n))}return this}},Ks=Object.freeze({__proto__:null,ArcCurve:rc,CatmullRomCurve3:xr,CubicBezierCurve:Hs,CubicBezierCurve3:sc,EllipseCurve:br,LineCurve:qs,LineCurve3:oc,QuadraticBezierCurve:Ws,QuadraticBezierCurve3:js,SplineCurve:Xs}),lc=class extends xi{constructor(){super(),this.type="CurvePath",this.curves=[],this.autoClose=!1}add(e){this.curves.push(e)}closePath(){let e=this.curves[0].getPoint(0),t=this.curves[this.curves.length-1].getPoint(1);if(!e.equals(t)){let i=e.isVector2===!0?"LineCurve":"LineCurve3";this.curves.push(new Ks[i](t,e))}return this}getPoint(e,t){let i=e*this.getLength(),n=this.getCurveLengths(),r=0;for(;r<n.length;){if(n[r]>=i){let s=n[r]-i,o=this.curves[r],l=o.getLength(),c=l===0?0:1-s/l;return o.getPointAt(c,t)}r++}return null}getLength(){let e=this.getCurveLengths();return e[e.length-1]}updateArcLengths(){this.needsUpdate=!0,this.cacheLengths=null,this.getCurveLengths()}getCurveLengths(){if(this.cacheLengths&&this.cacheLengths.length===this.curves.length)return this.cacheLengths;let e=[],t=0;for(let i=0,n=this.curves.length;i<n;i++)t+=this.curves[i].getLength(),e.push(t);return this.cacheLengths=e,e}getSpacedPoints(e=40){let t=[];for(let i=0;i<=e;i++)t.push(this.getPoint(i/e));return this.autoClose&&t.push(t[0]),t}getPoints(e=12){let t=[],i;for(let n=0,r=this.curves;n<r.length;n++){let s=r[n],o=s.isEllipseCurve?2*e:s.isLineCurve||s.isLineCurve3?1:s.isSplineCurve?e*s.points.length:e,l=s.getPoints(o);for(let c=0;c<l.length;c++){let h=l[c];i&&i.equals(h)||(t.push(h),i=h)}}return this.autoClose&&t.length>1&&!t[t.length-1].equals(t[0])&&t.push(t[0]),t}copy(e){super.copy(e),this.curves=[];for(let t=0,i=e.curves.length;t<i;t++){let n=e.curves[t];this.curves.push(n.clone())}return this.autoClose=e.autoClose,this}toJSON(){let e=super.toJSON();e.autoClose=this.autoClose,e.curves=[];for(let t=0,i=this.curves.length;t<i;t++){let n=this.curves[t];e.curves.push(n.toJSON())}return e}fromJSON(e){super.fromJSON(e),this.autoClose=e.autoClose,this.curves=[];for(let t=0,i=e.curves.length;t<i;t++){let n=e.curves[t];this.curves.push(new Ks[n.type]().fromJSON(n))}return this}},Hn=class extends lc{constructor(e){super(),this.type="Path",this.currentPoint=new de,e&&this.setFromPoints(e)}setFromPoints(e){this.moveTo(e[0].x,e[0].y);for(let t=1,i=e.length;t<i;t++)this.lineTo(e[t].x,e[t].y);return this}moveTo(e,t){return this.currentPoint.set(e,t),this}lineTo(e,t){let i=new qs(this.currentPoint.clone(),new de(e,t));return this.curves.push(i),this.currentPoint.set(e,t),this}quadraticCurveTo(e,t,i,n){let r=new Ws(this.currentPoint.clone(),new de(e,t),new de(i,n));return this.curves.push(r),this.currentPoint.set(i,n),this}bezierCurveTo(e,t,i,n,r,s){let o=new Hs(this.currentPoint.clone(),new de(e,t),new de(i,n),new de(r,s));return this.curves.push(o),this.currentPoint.set(r,s),this}splineThru(e){let t=[this.currentPoint.clone()].concat(e),i=new Xs(t);return this.curves.push(i),this.currentPoint.copy(e[e.length-1]),this}arc(e,t,i,n,r,s){let o=this.currentPoint.x,l=this.currentPoint.y;return this.absarc(e+o,t+l,i,n,r,s),this}absarc(e,t,i,n,r,s){return this.absellipse(e,t,i,i,n,r,s),this}ellipse(e,t,i,n,r,s,o,l){let c=this.currentPoint.x,h=this.currentPoint.y;return this.absellipse(e+c,t+h,i,n,r,s,o,l),this}absellipse(e,t,i,n,r,s,o,l){let c=new br(e,t,i,n,r,s,o,l);if(this.curves.length>0){let u=c.getPoint(0);u.equals(this.currentPoint)||this.lineTo(u.x,u.y)}this.curves.push(c);let h=c.getPoint(1);return this.currentPoint.copy(h),this}copy(e){return super.copy(e),this.currentPoint.copy(e.currentPoint),this}toJSON(){let e=super.toJSON();return e.currentPoint=this.currentPoint.toArray(),e}fromJSON(e){return super.fromJSON(e),this.currentPoint.fromArray(e.currentPoint),this}},Ys=class a extends at{constructor(e=[new de(0,-.5),new de(.5,0),new de(0,.5)],t=12,i=0,n=2*Math.PI){super(),this.type="LatheGeometry",this.parameters={points:e,segments:t,phiStart:i,phiLength:n},t=Math.floor(t),n=Bt(n,0,2*Math.PI);let r=[],s=[],o=[],l=[],c=[],h=1/t,u=new E,d=new de,p=new E,f=new E,x=new E,m=0,v=0;for(let g=0;g<=e.length-1;g++)switch(g){case 0:m=e[g+1].x-e[g].x,v=e[g+1].y-e[g].y,p.x=1*v,p.y=-m,p.z=0*v,x.copy(p),p.normalize(),l.push(p.x,p.y,p.z);break;case e.length-1:l.push(x.x,x.y,x.z);break;default:m=e[g+1].x-e[g].x,v=e[g+1].y-e[g].y,p.x=1*v,p.y=-m,p.z=0*v,f.copy(p),p.x+=x.x,p.y+=x.y,p.z+=x.z,p.normalize(),l.push(p.x,p.y,p.z),x.copy(f)}for(let g=0;g<=t;g++){let b=i+g*h*n,y=Math.sin(b),w=Math.cos(b);for(let T=0;T<=e.length-1;T++){u.x=e[T].x*y,u.y=e[T].y,u.z=e[T].x*w,s.push(u.x,u.y,u.z),d.x=g/t,d.y=T/(e.length-1),o.push(d.x,d.y);let I=l[3*T+0]*y,D=l[3*T+1],N=l[3*T+0]*w;c.push(I,D,N)}}for(let g=0;g<t;g++)for(let b=0;b<e.length-1;b++){let y=b+g*e.length,w=y,T=y+e.length,I=y+e.length+1,D=y+1;r.push(w,T,D),r.push(I,D,T)}this.setIndex(r),this.setAttribute("position",new Ie(s,3)),this.setAttribute("uv",new Ie(o,2)),this.setAttribute("normal",new Ie(c,3))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.points,e.segments,e.phiStart,e.phiLength)}},cc=class a extends Ys{constructor(e=1,t=1,i=4,n=8){let r=new Hn;r.absarc(0,-t/2,e,1.5*Math.PI,0),r.absarc(0,t/2,e,0,.5*Math.PI),super(r.getPoints(i),n),this.type="CapsuleGeometry",this.parameters={radius:e,length:t,capSegments:i,radialSegments:n}}static fromJSON(e){return new a(e.radius,e.length,e.capSegments,e.radialSegments)}},Hi=class a extends at{constructor(e=1,t=32,i=0,n=2*Math.PI){super(),this.type="CircleGeometry",this.parameters={radius:e,segments:t,thetaStart:i,thetaLength:n},t=Math.max(3,t);let r=[],s=[],o=[],l=[],c=new E,h=new de;s.push(0,0,0),o.push(0,0,1),l.push(.5,.5);for(let u=0,d=3;u<=t;u++,d+=3){let p=i+u/t*n;c.x=e*Math.cos(p),c.y=e*Math.sin(p),s.push(c.x,c.y,c.z),o.push(0,0,1),h.x=(s[d]/e+1)/2,h.y=(s[d+1]/e+1)/2,l.push(h.x,h.y)}for(let u=1;u<=t;u++)r.push(u,u+1,0);this.setIndex(r),this.setAttribute("position",new Ie(s,3)),this.setAttribute("normal",new Ie(o,3)),this.setAttribute("uv",new Ie(l,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.radius,e.segments,e.thetaStart,e.thetaLength)}},pi=class a extends at{constructor(e=1,t=1,i=1,n=32,r=1,s=!1,o=0,l=2*Math.PI){super(),this.type="CylinderGeometry",this.parameters={radiusTop:e,radiusBottom:t,height:i,radialSegments:n,heightSegments:r,openEnded:s,thetaStart:o,thetaLength:l};let c=this;n=Math.floor(n),r=Math.floor(r);let h=[],u=[],d=[],p=[],f=0,x=[],m=i/2,v=0;function g(b){let y=f,w=new de,T=new E,I=0,D=b===!0?e:t,N=b===!0?1:-1;for(let H=1;H<=n;H++)u.push(0,m*N,0),d.push(0,N,0),p.push(.5,.5),f++;let F=f;for(let H=0;H<=n;H++){let V=H/n*l+o,K=Math.cos(V),q=Math.sin(V);T.x=D*q,T.y=m*N,T.z=D*K,u.push(T.x,T.y,T.z),d.push(0,N,0),w.x=.5*K+.5,w.y=.5*q*N+.5,p.push(w.x,w.y),f++}for(let H=0;H<n;H++){let V=y+H,K=F+H;b===!0?h.push(K,K+1,V):h.push(K+1,K,V),I+=3}c.addGroup(v,I,b===!0?1:2),v+=I}(function(){let b=new E,y=new E,w=0,T=(t-e)/i;for(let I=0;I<=r;I++){let D=[],N=I/r,F=N*(t-e)+e;for(let H=0;H<=n;H++){let V=H/n,K=V*l+o,q=Math.sin(K),se=Math.cos(K);y.x=F*q,y.y=-N*i+m,y.z=F*se,u.push(y.x,y.y,y.z),b.set(q,T,se).normalize(),d.push(b.x,b.y,b.z),p.push(V,1-N),D.push(f++)}x.push(D)}for(let I=0;I<n;I++)for(let D=0;D<r;D++){let N=x[D][I],F=x[D+1][I],H=x[D+1][I+1],V=x[D][I+1];(e>0||D!==0)&&(h.push(N,F,V),w+=3),(t>0||D!==r-1)&&(h.push(F,H,V),w+=3)}c.addGroup(v,w,0),v+=w})(),s===!1&&(e>0&&g(!0),t>0&&g(!1)),this.setIndex(h),this.setAttribute("position",new Ie(u,3)),this.setAttribute("normal",new Ie(d,3)),this.setAttribute("uv",new Ie(p,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.radiusTop,e.radiusBottom,e.height,e.radialSegments,e.heightSegments,e.openEnded,e.thetaStart,e.thetaLength)}},hc=class a extends pi{constructor(e=1,t=1,i=32,n=1,r=!1,s=0,o=2*Math.PI){super(0,e,t,i,n,r,s,o),this.type="ConeGeometry",this.parameters={radius:e,height:t,radialSegments:i,heightSegments:n,openEnded:r,thetaStart:s,thetaLength:o}}static fromJSON(e){return new a(e.radius,e.height,e.radialSegments,e.heightSegments,e.openEnded,e.thetaStart,e.thetaLength)}},qn=class a extends at{constructor(e=[],t=[],i=1,n=0){super(),this.type="PolyhedronGeometry",this.parameters={vertices:e,indices:t,radius:i,detail:n};let r=[],s=[];function o(d,p,f,x){let m=x+1,v=[];for(let g=0;g<=m;g++){v[g]=[];let b=d.clone().lerp(f,g/m),y=p.clone().lerp(f,g/m),w=m-g;for(let T=0;T<=w;T++)v[g][T]=T===0&&g===m?b:b.clone().lerp(y,T/w)}for(let g=0;g<m;g++)for(let b=0;b<2*(m-g)-1;b++){let y=Math.floor(b/2);b%2==0?(l(v[g][y+1]),l(v[g+1][y]),l(v[g][y])):(l(v[g][y+1]),l(v[g+1][y+1]),l(v[g+1][y]))}}function l(d){r.push(d.x,d.y,d.z)}function c(d,p){let f=3*d;p.x=e[f+0],p.y=e[f+1],p.z=e[f+2]}function h(d,p,f,x){x<0&&d.x===1&&(s[p]=d.x-1),f.x===0&&f.z===0&&(s[p]=x/2/Math.PI+.5)}function u(d){return Math.atan2(d.z,-d.x)}(function(d){let p=new E,f=new E,x=new E;for(let m=0;m<t.length;m+=3)c(t[m+0],p),c(t[m+1],f),c(t[m+2],x),o(p,f,x,d)})(n),(function(d){let p=new E;for(let f=0;f<r.length;f+=3)p.x=r[f+0],p.y=r[f+1],p.z=r[f+2],p.normalize().multiplyScalar(d),r[f+0]=p.x,r[f+1]=p.y,r[f+2]=p.z})(i),(function(){let d=new E;for(let f=0;f<r.length;f+=3){d.x=r[f+0],d.y=r[f+1],d.z=r[f+2];let x=u(d)/2/Math.PI+.5,m=(p=d,Math.atan2(-p.y,Math.sqrt(p.x*p.x+p.z*p.z))/Math.PI+.5);s.push(x,1-m)}var p;(function(){let f=new E,x=new E,m=new E,v=new E,g=new de,b=new de,y=new de;for(let w=0,T=0;w<r.length;w+=9,T+=6){f.set(r[w+0],r[w+1],r[w+2]),x.set(r[w+3],r[w+4],r[w+5]),m.set(r[w+6],r[w+7],r[w+8]),g.set(s[T+0],s[T+1]),b.set(s[T+2],s[T+3]),y.set(s[T+4],s[T+5]),v.copy(f).add(x).add(m).divideScalar(3);let I=u(v);h(g,T+0,f,I),h(b,T+2,x,I),h(y,T+4,m,I)}})(),(function(){for(let f=0;f<s.length;f+=6){let x=s[f+0],m=s[f+2],v=s[f+4],g=Math.max(x,m,v),b=Math.min(x,m,v);g>.9&&b<.1&&(x<.2&&(s[f+0]+=1),m<.2&&(s[f+2]+=1),v<.2&&(s[f+4]+=1))}})()})(),this.setAttribute("position",new Ie(r,3)),this.setAttribute("normal",new Ie(r.slice(),3)),this.setAttribute("uv",new Ie(s,2)),n===0?this.computeVertexNormals():this.normalizeNormals()}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.vertices,e.indices,e.radius,e.details)}},uc=class a extends qn{constructor(e=1,t=0){let i=(1+Math.sqrt(5))/2,n=1/i;super([-1,-1,-1,-1,-1,1,-1,1,-1,-1,1,1,1,-1,-1,1,-1,1,1,1,-1,1,1,1,0,-n,-i,0,-n,i,0,n,-i,0,n,i,-n,-i,0,-n,i,0,n,-i,0,n,i,0,-i,0,-n,i,0,-n,-i,0,n,i,0,n],[3,11,7,3,7,15,3,15,13,7,19,17,7,17,6,7,6,15,17,4,8,17,8,10,17,10,6,8,0,16,8,16,2,8,2,10,0,12,1,0,1,18,0,18,16,6,10,2,6,2,13,6,13,15,2,16,18,2,18,3,2,3,13,18,1,9,18,9,11,18,11,3,4,14,12,4,12,0,4,0,8,11,9,5,11,5,19,11,19,7,19,5,14,19,14,4,19,4,17,1,12,14,1,14,5,1,5,9],e,t),this.type="DodecahedronGeometry",this.parameters={radius:e,detail:t}}static fromJSON(e){return new a(e.radius,e.detail)}},ms=new E,gs=new E,il=new E,vs=new bn,dc=class extends at{constructor(e=null,t=1){if(super(),this.type="EdgesGeometry",this.parameters={geometry:e,thresholdAngle:t},e!==null){let n=Math.pow(10,4),r=Math.cos(ga*t),s=e.getIndex(),o=e.getAttribute("position"),l=s?s.count:o.count,c=[0,0,0],h=["a","b","c"],u=new Array(3),d={},p=[];for(let f=0;f<l;f+=3){s?(c[0]=s.getX(f),c[1]=s.getX(f+1),c[2]=s.getX(f+2)):(c[0]=f,c[1]=f+1,c[2]=f+2);let{a:x,b:m,c:v}=vs;if(x.fromBufferAttribute(o,c[0]),m.fromBufferAttribute(o,c[1]),v.fromBufferAttribute(o,c[2]),vs.getNormal(il),u[0]=`${Math.round(x.x*n)},${Math.round(x.y*n)},${Math.round(x.z*n)}`,u[1]=`${Math.round(m.x*n)},${Math.round(m.y*n)},${Math.round(m.z*n)}`,u[2]=`${Math.round(v.x*n)},${Math.round(v.y*n)},${Math.round(v.z*n)}`,u[0]!==u[1]&&u[1]!==u[2]&&u[2]!==u[0])for(let g=0;g<3;g++){let b=(g+1)%3,y=u[g],w=u[b],T=vs[h[g]],I=vs[h[b]],D=`${y}_${w}`,N=`${w}_${y}`;N in d&&d[N]?(il.dot(d[N].normal)<=r&&(p.push(T.x,T.y,T.z),p.push(I.x,I.y,I.z)),d[N]=null):D in d||(d[D]={index0:c[g],index1:c[b],normal:il.clone()})}}for(let f in d)if(d[f]){let{index0:x,index1:m}=d[f];ms.fromBufferAttribute(o,x),gs.fromBufferAttribute(o,m),p.push(ms.x,ms.y,ms.z),p.push(gs.x,gs.y,gs.z)}this.setAttribute("position",new Ie(p,3))}}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}},Wn=class extends Hn{constructor(e){super(e),this.uuid=Gi(),this.type="Shape",this.holes=[]}getPointsHoles(e){let t=[];for(let i=0,n=this.holes.length;i<n;i++)t[i]=this.holes[i].getPoints(e);return t}extractPoints(e){return{shape:this.getPoints(e),holes:this.getPointsHoles(e)}}copy(e){super.copy(e),this.holes=[];for(let t=0,i=e.holes.length;t<i;t++){let n=e.holes[t];this.holes.push(n.clone())}return this}toJSON(){let e=super.toJSON();e.uuid=this.uuid,e.holes=[];for(let t=0,i=this.holes.length;t<i;t++){let n=this.holes[t];e.holes.push(n.toJSON())}return e}fromJSON(e){super.fromJSON(e),this.uuid=e.uuid,this.holes=[];for(let t=0,i=e.holes.length;t<i;t++){let n=e.holes[t];this.holes.push(new Hn().fromJSON(n))}return this}},Jf=function(a,e,t=2){let i=e&&e.length,n=i?e[0]*t:a.length,r=vu(a,0,n,t,!0),s=[];if(!r||r.next===r.prev)return s;let o,l,c,h,u,d,p;if(i&&(r=(function(f,x,m,v){let g=[],b,y,w,T,I;for(b=0,y=x.length;b<y;b++)w=x[b]*v,T=b<y-1?x[b+1]*v:f.length,I=vu(f,w,T,v,!1),I===I.next&&(I.steiner=!0),g.push(am(I));for(g.sort(tm),b=0;b<g.length;b++)m=im(g[b],m);return m})(a,e,r,t)),a.length>80*t){o=c=a[0],l=h=a[1];for(let f=t;f<n;f+=t)u=a[f],d=a[f+1],u<o&&(o=u),d<l&&(l=d),u>c&&(c=u),d>h&&(h=d);p=Math.max(c-o,h-l),p=p!==0?32767/p:0}return yr(r,s,t,o,l,p,0),s};function vu(a,e,t,i,n){let r,s;if(n===(function(o,l,c,h){let u=0;for(let d=l,p=c-h;d<c;d+=h)u+=(o[p]-o[d])*(o[d+1]+o[p+1]),p=d;return u})(a,e,t,i)>0)for(r=e;r<t;r+=i)s=bu(r,a[r],a[r+1],s);else for(r=t-i;r>=e;r-=i)s=bu(r,a[r],a[r+1],s);return s&&so(s,s.next)&&(Mr(s),s=s.next),s}function jn(a,e){if(!a)return a;e||(e=a);let t,i=a;do if(t=!1,i.steiner||!so(i,i.next)&&Rt(i.prev,i,i.next)!==0)i=i.next;else{if(Mr(i),i=e=i.prev,i===i.next)break;t=!0}while(t||i!==e);return e}function yr(a,e,t,i,n,r,s){if(!a)return;!s&&r&&(function(h,u,d,p){let f=h;do f.z===0&&(f.z=pc(f.x,f.y,u,d,p)),f.prevZ=f.prev,f.nextZ=f.next,f=f.next;while(f!==h);f.prevZ.nextZ=null,f.prevZ=null,(function(x){let m,v,g,b,y,w,T,I,D=1;do{for(v=x,x=null,y=null,w=0;v;){for(w++,g=v,T=0,m=0;m<D&&(T++,g=g.nextZ,g);m++);for(I=D;T>0||I>0&&g;)T!==0&&(I===0||!g||v.z<=g.z)?(b=v,v=v.nextZ,T--):(b=g,g=g.nextZ,I--),y?y.nextZ=b:x=b,b.prevZ=y,y=b;v=g}y.nextZ=null,D*=2}while(w>1)})(f)})(a,i,n,r);let o,l,c=a;for(;a.prev!==a.next;)if(o=a.prev,l=a.next,r?$f(a,i,n,r):Zf(a))e.push(o.i/t|0),e.push(a.i/t|0),e.push(l.i/t|0),Mr(a),a=l.next,c=l.next;else if((a=l)===c){s?s===1?yr(a=Qf(jn(a),e,t),e,t,i,n,r,2):s===2&&em(a,e,t,i,n,r):yr(jn(a),e,t,i,n,r,1);break}}function Zf(a){let e=a.prev,t=a,i=a.next;if(Rt(e,t,i)>=0)return!1;let n=e.x,r=t.x,s=i.x,o=e.y,l=t.y,c=i.y,h=n<r?n<s?n:s:r<s?r:s,u=o<l?o<c?o:c:l<c?l:c,d=n>r?n>s?n:s:r>s?r:s,p=o>l?o>c?o:c:l>c?l:c,f=i.next;for(;f!==e;){if(f.x>=h&&f.x<=d&&f.y>=u&&f.y<=p&&ma(n,o,r,l,s,c,f.x,f.y)&&Rt(f.prev,f,f.next)>=0)return!1;f=f.next}return!0}function $f(a,e,t,i){let n=a.prev,r=a,s=a.next;if(Rt(n,r,s)>=0)return!1;let o=n.x,l=r.x,c=s.x,h=n.y,u=r.y,d=s.y,p=o<l?o<c?o:c:l<c?l:c,f=h<u?h<d?h:d:u<d?u:d,x=o>l?o>c?o:c:l>c?l:c,m=h>u?h>d?h:d:u>d?u:d,v=pc(p,f,e,t,i),g=pc(x,m,e,t,i),b=a.prevZ,y=a.nextZ;for(;b&&b.z>=v&&y&&y.z<=g;){if(b.x>=p&&b.x<=x&&b.y>=f&&b.y<=m&&b!==n&&b!==s&&ma(o,h,l,u,c,d,b.x,b.y)&&Rt(b.prev,b,b.next)>=0||(b=b.prevZ,y.x>=p&&y.x<=x&&y.y>=f&&y.y<=m&&y!==n&&y!==s&&ma(o,h,l,u,c,d,y.x,y.y)&&Rt(y.prev,y,y.next)>=0))return!1;y=y.nextZ}for(;b&&b.z>=v;){if(b.x>=p&&b.x<=x&&b.y>=f&&b.y<=m&&b!==n&&b!==s&&ma(o,h,l,u,c,d,b.x,b.y)&&Rt(b.prev,b,b.next)>=0)return!1;b=b.prevZ}for(;y&&y.z<=g;){if(y.x>=p&&y.x<=x&&y.y>=f&&y.y<=m&&y!==n&&y!==s&&ma(o,h,l,u,c,d,y.x,y.y)&&Rt(y.prev,y,y.next)>=0)return!1;y=y.nextZ}return!0}function Qf(a,e,t){let i=a;do{let n=i.prev,r=i.next.next;!so(n,r)&&Ku(n,i,i.next,r)&&_r(n,r)&&_r(r,n)&&(e.push(n.i/t|0),e.push(i.i/t|0),e.push(r.i/t|0),Mr(i),Mr(i.next),i=a=r),i=i.next}while(i!==a);return jn(i)}function em(a,e,t,i,n,r){let s=a;do{let o=s.next.next;for(;o!==s.prev;){if(s.i!==o.i&&rm(s,o)){let l=Yu(s,o);return s=jn(s,s.next),l=jn(l,l.next),yr(s,e,t,i,n,r,0),void yr(l,e,t,i,n,r,0)}o=o.next}s=s.next}while(s!==a)}function tm(a,e){return a.x-e.x}function im(a,e){let t=(function(n,r){let s,o=r,l=-1/0,c=n.x,h=n.y;do{if(h<=o.y&&h>=o.next.y&&o.next.y!==o.y){let m=o.x+(h-o.y)*(o.next.x-o.x)/(o.next.y-o.y);if(m<=c&&m>l&&(l=m,s=o.x<o.next.x?o:o.next,m===c))return s}o=o.next}while(o!==r);if(!s)return null;let u=s,d=s.x,p=s.y,f,x=1/0;o=s;do c>=o.x&&o.x>=d&&c!==o.x&&ma(h<p?c:l,h,d,p,h<p?l:c,h,o.x,o.y)&&(f=Math.abs(h-o.y)/(c-o.x),_r(o,n)&&(f<x||f===x&&(o.x>s.x||o.x===s.x&&nm(s,o)))&&(s=o,x=f)),o=o.next;while(o!==u);return s})(a,e);if(!t)return e;let i=Yu(t,a);return jn(i,i.next),jn(t,t.next)}function nm(a,e){return Rt(a.prev,a,e.prev)<0&&Rt(e.next,a,a.next)<0}function pc(a,e,t,i,n){return(a=1431655765&((a=858993459&((a=252645135&((a=16711935&((a=(a-t)*n|0)|a<<8))|a<<4))|a<<2))|a<<1))|(e=1431655765&((e=858993459&((e=252645135&((e=16711935&((e=(e-i)*n|0)|e<<8))|e<<4))|e<<2))|e<<1))<<1}function am(a){let e=a,t=a;do(e.x<t.x||e.x===t.x&&e.y<t.y)&&(t=e),e=e.next;while(e!==a);return t}function ma(a,e,t,i,n,r,s,o){return(n-s)*(e-o)>=(a-s)*(r-o)&&(a-s)*(i-o)>=(t-s)*(e-o)&&(t-s)*(r-o)>=(n-s)*(i-o)}function rm(a,e){return a.next.i!==e.i&&a.prev.i!==e.i&&!(function(t,i){let n=t;do{if(n.i!==t.i&&n.next.i!==t.i&&n.i!==i.i&&n.next.i!==i.i&&Ku(n,n.next,t,i))return!0;n=n.next}while(n!==t);return!1})(a,e)&&(_r(a,e)&&_r(e,a)&&(function(t,i){let n=t,r=!1,s=(t.x+i.x)/2,o=(t.y+i.y)/2;do n.y>o!=n.next.y>o&&n.next.y!==n.y&&s<(n.next.x-n.x)*(o-n.y)/(n.next.y-n.y)+n.x&&(r=!r),n=n.next;while(n!==t);return r})(a,e)&&(Rt(a.prev,a,e.prev)||Rt(a,e.prev,e))||so(a,e)&&Rt(a.prev,a,a.next)>0&&Rt(e.prev,e,e.next)>0)}function Rt(a,e,t){return(e.y-a.y)*(t.x-e.x)-(e.x-a.x)*(t.y-e.y)}function so(a,e){return a.x===e.x&&a.y===e.y}function Ku(a,e,t,i){let n=xs(Rt(a,e,t)),r=xs(Rt(a,e,i)),s=xs(Rt(t,i,a)),o=xs(Rt(t,i,e));return n!==r&&s!==o||!(n!==0||!bs(a,t,e))||!(r!==0||!bs(a,i,e))||!(s!==0||!bs(t,a,i))||!(o!==0||!bs(t,e,i))}function bs(a,e,t){return e.x<=Math.max(a.x,t.x)&&e.x>=Math.min(a.x,t.x)&&e.y<=Math.max(a.y,t.y)&&e.y>=Math.min(a.y,t.y)}function xs(a){return a>0?1:a<0?-1:0}function _r(a,e){return Rt(a.prev,a,a.next)<0?Rt(a,e,a.next)>=0&&Rt(a,a.prev,e)>=0:Rt(a,e,a.prev)<0||Rt(a,a.next,e)<0}function Yu(a,e){let t=new fc(a.i,a.x,a.y),i=new fc(e.i,e.x,e.y),n=a.next,r=e.prev;return a.next=e,e.prev=a,t.next=n,n.prev=t,i.next=t,t.prev=i,r.next=i,i.prev=r,i}function bu(a,e,t,i){let n=new fc(a,e,t);return i?(n.next=i.next,n.prev=i,i.next.prev=n,i.next=n):(n.prev=n,n.next=n),n}function Mr(a){a.next.prev=a.prev,a.prev.next=a.next,a.prevZ&&(a.prevZ.nextZ=a.nextZ),a.nextZ&&(a.nextZ.prevZ=a.prevZ)}function fc(a,e,t){this.i=a,this.x=e,this.y=t,this.prev=null,this.next=null,this.z=0,this.prevZ=null,this.nextZ=null,this.steiner=!1}var xn=class a{static area(e){let t=e.length,i=0;for(let n=t-1,r=0;r<t;n=r++)i+=e[n].x*e[r].y-e[r].x*e[n].y;return .5*i}static isClockWise(e){return a.area(e)<0}static triangulateShape(e,t){let i=[],n=[],r=[];xu(e),yu(i,e);let s=e.length;t.forEach(xu);for(let l=0;l<t.length;l++)n.push(s),s+=t[l].length,yu(i,t[l]);let o=Jf(i,n);for(let l=0;l<o.length;l+=3)r.push(o.slice(l,l+3));return r}};function xu(a){let e=a.length;e>2&&a[e-1].equals(a[0])&&a.pop()}function yu(a,e){for(let t=0;t<e.length;t++)a.push(e[t].x),a.push(e[t].y)}var Ca=class a extends at{constructor(e=new Wn([new de(.5,.5),new de(-.5,.5),new de(-.5,-.5),new de(.5,-.5)]),t={}){super(),this.type="ExtrudeGeometry",this.parameters={shapes:e,options:t},e=Array.isArray(e)?e:[e];let i=this,n=[],r=[];for(let o=0,l=e.length;o<l;o++)s(e[o]);function s(o){let l=[],c=t.curveSegments!==void 0?t.curveSegments:12,h=t.steps!==void 0?t.steps:1,u=t.depth!==void 0?t.depth:1,d=t.bevelEnabled===void 0||t.bevelEnabled,p=t.bevelThickness!==void 0?t.bevelThickness:.2,f=t.bevelSize!==void 0?t.bevelSize:p-.1,x=t.bevelOffset!==void 0?t.bevelOffset:0,m=t.bevelSegments!==void 0?t.bevelSegments:3,v=t.extrudePath,g=t.UVGenerator!==void 0?t.UVGenerator:sm,b,y,w,T,I,D=!1;v&&(b=v.getSpacedPoints(h),D=!0,d=!1,y=v.computeFrenetFrames(h,!1),w=new E,T=new E,I=new E),d||(m=0,p=0,f=0,x=0);let N=o.extractPoints(c),F=N.shape,H=N.holes;if(!xn.isClockWise(F)){F=F.reverse();for(let L=0,R=H.length;L<R;L++){let k=H[L];xn.isClockWise(k)&&(H[L]=k.reverse())}}let V=xn.triangulateShape(F,H),K=F;for(let L=0,R=H.length;L<R;L++){let k=H[L];F=F.concat(k)}function q(L,R,k){return R||console.error("THREE.ExtrudeGeometry: vec does not exist"),L.clone().addScaledVector(R,k)}let se=F.length,ne=V.length;function ue(L,R,k){let S,P,O,te=L.x-R.x,B=L.y-R.y,ae=k.x-L.x,Y=k.y-L.y,he=te*te+B*B,Se=te*Y-B*ae;if(Math.abs(Se)>Number.EPSILON){let we=Math.sqrt(he),Ae=Math.sqrt(ae*ae+Y*Y),Ue=R.x-B/we,qe=R.y+te/we,Be=((k.x-Y/Ae-Ue)*Y-(k.y+ae/Ae-qe)*ae)/(te*Y-B*ae);S=Ue+te*Be-L.x,P=qe+B*Be-L.y;let _e=S*S+P*P;if(_e<=2)return new de(S,P);O=Math.sqrt(_e/2)}else{let we=!1;te>Number.EPSILON?ae>Number.EPSILON&&(we=!0):te<-Number.EPSILON?ae<-Number.EPSILON&&(we=!0):Math.sign(B)===Math.sign(Y)&&(we=!0),we?(S=-B,P=te,O=Math.sqrt(he)):(S=te,P=B,O=Math.sqrt(he/2))}return new de(S/O,P/O)}let pe=[];for(let L=0,R=K.length,k=R-1,S=L+1;L<R;L++,k++,S++)k===R&&(k=0),S===R&&(S=0),pe[L]=ue(K[L],K[k],K[S]);let oe=[],Pe,re=pe.concat();for(let L=0,R=H.length;L<R;L++){let k=H[L];Pe=[];for(let S=0,P=k.length,O=P-1,te=S+1;S<P;S++,O++,te++)O===P&&(O=0),te===P&&(te=0),Pe[S]=ue(k[S],k[O],k[te]);oe.push(Pe),re=re.concat(Pe)}for(let L=0;L<m;L++){let R=L/m,k=p*Math.cos(R*Math.PI/2),S=f*Math.sin(R*Math.PI/2)+x;for(let P=0,O=K.length;P<O;P++){let te=q(K[P],pe[P],S);ee(te.x,te.y,-k)}for(let P=0,O=H.length;P<O;P++){let te=H[P];Pe=oe[P];for(let B=0,ae=te.length;B<ae;B++){let Y=q(te[B],Pe[B],S);ee(Y.x,Y.y,-k)}}}let G=f+x;for(let L=0;L<se;L++){let R=d?q(F[L],re[L],G):F[L];D?(T.copy(y.normals[0]).multiplyScalar(R.x),w.copy(y.binormals[0]).multiplyScalar(R.y),I.copy(b[0]).add(T).add(w),ee(I.x,I.y,I.z)):ee(R.x,R.y,0)}for(let L=1;L<=h;L++)for(let R=0;R<se;R++){let k=d?q(F[R],re[R],G):F[R];D?(T.copy(y.normals[L]).multiplyScalar(k.x),w.copy(y.binormals[L]).multiplyScalar(k.y),I.copy(b[L]).add(T).add(w),ee(I.x,I.y,I.z)):ee(k.x,k.y,u/h*L)}for(let L=m-1;L>=0;L--){let R=L/m,k=p*Math.cos(R*Math.PI/2),S=f*Math.sin(R*Math.PI/2)+x;for(let P=0,O=K.length;P<O;P++){let te=q(K[P],pe[P],S);ee(te.x,te.y,u+k)}for(let P=0,O=H.length;P<O;P++){let te=H[P];Pe=oe[P];for(let B=0,ae=te.length;B<ae;B++){let Y=q(te[B],Pe[B],S);D?ee(Y.x,Y.y+b[h-1].y,b[h-1].x+k):ee(Y.x,Y.y,u+k)}}}function Q(L,R){let k=L.length;for(;--k>=0;){let S=k,P=k-1;P<0&&(P=L.length-1);for(let O=0,te=h+2*m;O<te;O++){let B=se*O,ae=se*(O+1);_(R+S+B,R+P+B,R+P+ae,R+S+ae)}}}function ee(L,R,k){l.push(L),l.push(R),l.push(k)}function ie(L,R,k){M(L),M(R),M(k);let S=n.length/3,P=g.generateTopUV(i,n,S-3,S-2,S-1);C(P[0]),C(P[1]),C(P[2])}function _(L,R,k,S){M(L),M(R),M(S),M(R),M(k),M(S);let P=n.length/3,O=g.generateSideWallUV(i,n,P-6,P-3,P-2,P-1);C(O[0]),C(O[1]),C(O[3]),C(O[1]),C(O[2]),C(O[3])}function M(L){n.push(l[3*L+0]),n.push(l[3*L+1]),n.push(l[3*L+2])}function C(L){r.push(L.x),r.push(L.y)}(function(){let L=n.length/3;if(d){let R=0,k=se*R;for(let S=0;S<ne;S++){let P=V[S];ie(P[2]+k,P[1]+k,P[0]+k)}R=h+2*m,k=se*R;for(let S=0;S<ne;S++){let P=V[S];ie(P[0]+k,P[1]+k,P[2]+k)}}else{for(let R=0;R<ne;R++){let k=V[R];ie(k[2],k[1],k[0])}for(let R=0;R<ne;R++){let k=V[R];ie(k[0]+se*h,k[1]+se*h,k[2]+se*h)}}i.addGroup(L,n.length/3-L,0)})(),(function(){let L=n.length/3,R=0;Q(K,R),R+=K.length;for(let k=0,S=H.length;k<S;k++){let P=H[k];Q(P,R),R+=P.length}i.addGroup(L,n.length/3-L,1)})()}this.setAttribute("position",new Ie(n,3)),this.setAttribute("uv",new Ie(r,2)),this.computeVertexNormals()}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}toJSON(){let e=super.toJSON();return(function(t,i,n){if(n.shapes=[],Array.isArray(t))for(let r=0,s=t.length;r<s;r++){let o=t[r];n.shapes.push(o.uuid)}else n.shapes.push(t.uuid);return n.options=Object.assign({},i),i.extrudePath!==void 0&&(n.options.extrudePath=i.extrudePath.toJSON()),n})(this.parameters.shapes,this.parameters.options,e)}static fromJSON(e,t){let i=[];for(let r=0,s=e.shapes.length;r<s;r++){let o=t[e.shapes[r]];i.push(o)}let n=e.options.extrudePath;return n!==void 0&&(e.options.extrudePath=new Ks[n.type]().fromJSON(n)),new a(i,e.options)}},sm={generateTopUV:function(a,e,t,i,n){let r=e[3*t],s=e[3*t+1],o=e[3*i],l=e[3*i+1],c=e[3*n],h=e[3*n+1];return[new de(r,s),new de(o,l),new de(c,h)]},generateSideWallUV:function(a,e,t,i,n,r){let s=e[3*t],o=e[3*t+1],l=e[3*t+2],c=e[3*i],h=e[3*i+1],u=e[3*i+2],d=e[3*n],p=e[3*n+1],f=e[3*n+2],x=e[3*r],m=e[3*r+1],v=e[3*r+2];return Math.abs(o-h)<Math.abs(s-c)?[new de(s,1-l),new de(c,1-u),new de(d,1-f),new de(x,1-v)]:[new de(o,1-l),new de(h,1-u),new de(p,1-f),new de(m,1-v)]}},Sr=class a extends qn{constructor(e=1,t=0){let i=(1+Math.sqrt(5))/2;super([-1,i,0,1,i,0,-1,-i,0,1,-i,0,0,-1,i,0,1,i,0,-1,-i,0,1,-i,i,0,-1,i,0,1,-i,0,-1,-i,0,1],[0,11,5,0,5,1,0,1,7,0,7,10,0,10,11,1,5,9,5,11,4,11,10,2,10,7,6,7,1,8,3,9,4,3,4,2,3,2,6,3,6,8,3,8,9,4,9,5,2,4,11,6,2,10,8,6,7,9,8,1],e,t),this.type="IcosahedronGeometry",this.parameters={radius:e,detail:t}}static fromJSON(e){return new a(e.radius,e.detail)}},mc=class a extends qn{constructor(e=1,t=0){super([1,0,0,-1,0,0,0,1,0,0,-1,0,0,0,1,0,0,-1],[0,2,4,0,4,3,0,3,5,0,5,2,1,2,5,1,5,3,1,3,4,1,4,2],e,t),this.type="OctahedronGeometry",this.parameters={radius:e,detail:t}}static fromJSON(e){return new a(e.radius,e.detail)}},Xn=class a extends at{constructor(e=.5,t=1,i=32,n=1,r=0,s=2*Math.PI){super(),this.type="RingGeometry",this.parameters={innerRadius:e,outerRadius:t,thetaSegments:i,phiSegments:n,thetaStart:r,thetaLength:s},i=Math.max(3,i);let o=[],l=[],c=[],h=[],u=e,d=(t-e)/(n=Math.max(1,n)),p=new E,f=new de;for(let x=0;x<=n;x++){for(let m=0;m<=i;m++){let v=r+m/i*s;p.x=u*Math.cos(v),p.y=u*Math.sin(v),l.push(p.x,p.y,p.z),c.push(0,0,1),f.x=(p.x/t+1)/2,f.y=(p.y/t+1)/2,h.push(f.x,f.y)}u+=d}for(let x=0;x<n;x++){let m=x*(i+1);for(let v=0;v<i;v++){let g=v+m,b=g,y=g+i+1,w=g+i+2,T=g+1;o.push(b,y,T),o.push(y,w,T)}}this.setIndex(o),this.setAttribute("position",new Ie(l,3)),this.setAttribute("normal",new Ie(c,3)),this.setAttribute("uv",new Ie(h,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.innerRadius,e.outerRadius,e.thetaSegments,e.phiSegments,e.thetaStart,e.thetaLength)}},gc=class a extends at{constructor(e=new Wn([new de(0,.5),new de(-.5,-.5),new de(.5,-.5)]),t=12){super(),this.type="ShapeGeometry",this.parameters={shapes:e,curveSegments:t};let i=[],n=[],r=[],s=[],o=0,l=0;if(Array.isArray(e)===!1)c(e);else for(let h=0;h<e.length;h++)c(e[h]),this.addGroup(o,l,h),o+=l,l=0;function c(h){let u=n.length/3,d=h.extractPoints(t),p=d.shape,f=d.holes;xn.isClockWise(p)===!1&&(p=p.reverse());for(let m=0,v=f.length;m<v;m++){let g=f[m];xn.isClockWise(g)===!0&&(f[m]=g.reverse())}let x=xn.triangulateShape(p,f);for(let m=0,v=f.length;m<v;m++){let g=f[m];p=p.concat(g)}for(let m=0,v=p.length;m<v;m++){let g=p[m];n.push(g.x,g.y,0),r.push(0,0,1),s.push(g.x,g.y)}for(let m=0,v=x.length;m<v;m++){let g=x[m],b=g[0]+u,y=g[1]+u,w=g[2]+u;i.push(b,y,w),l+=3}}this.setIndex(i),this.setAttribute("position",new Ie(n,3)),this.setAttribute("normal",new Ie(r,3)),this.setAttribute("uv",new Ie(s,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}toJSON(){let e=super.toJSON();return(function(t,i){if(i.shapes=[],Array.isArray(t))for(let n=0,r=t.length;n<r;n++){let s=t[n];i.shapes.push(s.uuid)}else i.shapes.push(t.uuid);return i})(this.parameters.shapes,e)}static fromJSON(e,t){let i=[];for(let n=0,r=e.shapes.length;n<r;n++){let s=t[e.shapes[n]];i.push(s)}return new a(i,e.curveSegments)}},qi=class a extends at{constructor(e=1,t=32,i=16,n=0,r=2*Math.PI,s=0,o=Math.PI){super(),this.type="SphereGeometry",this.parameters={radius:e,widthSegments:t,heightSegments:i,phiStart:n,phiLength:r,thetaStart:s,thetaLength:o},t=Math.max(3,Math.floor(t)),i=Math.max(2,Math.floor(i));let l=Math.min(s+o,Math.PI),c=0,h=[],u=new E,d=new E,p=[],f=[],x=[],m=[];for(let v=0;v<=i;v++){let g=[],b=v/i,y=0;v===0&&s===0?y=.5/t:v===i&&l===Math.PI&&(y=-.5/t);for(let w=0;w<=t;w++){let T=w/t;u.x=-e*Math.cos(n+T*r)*Math.sin(s+b*o),u.y=e*Math.cos(s+b*o),u.z=e*Math.sin(n+T*r)*Math.sin(s+b*o),f.push(u.x,u.y,u.z),d.copy(u).normalize(),x.push(d.x,d.y,d.z),m.push(T+y,1-b),g.push(c++)}h.push(g)}for(let v=0;v<i;v++)for(let g=0;g<t;g++){let b=h[v][g+1],y=h[v][g],w=h[v+1][g],T=h[v+1][g+1];(v!==0||s>0)&&p.push(b,y,T),(v!==i-1||l<Math.PI)&&p.push(y,w,T)}this.setIndex(p),this.setAttribute("position",new Ie(f,3)),this.setAttribute("normal",new Ie(x,3)),this.setAttribute("uv",new Ie(m,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.radius,e.widthSegments,e.heightSegments,e.phiStart,e.phiLength,e.thetaStart,e.thetaLength)}},vc=class a extends qn{constructor(e=1,t=0){super([1,1,1,-1,-1,1,-1,1,-1,1,-1,-1],[2,1,0,0,3,2,1,3,0,2,3,1],e,t),this.type="TetrahedronGeometry",this.parameters={radius:e,detail:t}}static fromJSON(e){return new a(e.radius,e.detail)}},Kn=class a extends at{constructor(e=1,t=.4,i=12,n=48,r=2*Math.PI){super(),this.type="TorusGeometry",this.parameters={radius:e,tube:t,radialSegments:i,tubularSegments:n,arc:r},i=Math.floor(i),n=Math.floor(n);let s=[],o=[],l=[],c=[],h=new E,u=new E,d=new E;for(let p=0;p<=i;p++)for(let f=0;f<=n;f++){let x=f/n*r,m=p/i*Math.PI*2;u.x=(e+t*Math.cos(m))*Math.cos(x),u.y=(e+t*Math.cos(m))*Math.sin(x),u.z=t*Math.sin(m),o.push(u.x,u.y,u.z),h.x=e*Math.cos(x),h.y=e*Math.sin(x),d.subVectors(u,h).normalize(),l.push(d.x,d.y,d.z),c.push(f/n),c.push(p/i)}for(let p=1;p<=i;p++)for(let f=1;f<=n;f++){let x=(n+1)*p+f-1,m=(n+1)*(p-1)+f-1,v=(n+1)*(p-1)+f,g=(n+1)*p+f;s.push(x,m,g),s.push(m,v,g)}this.setIndex(s),this.setAttribute("position",new Ie(o,3)),this.setAttribute("normal",new Ie(l,3)),this.setAttribute("uv",new Ie(c,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.radius,e.tube,e.radialSegments,e.tubularSegments,e.arc)}},bc=class a extends at{constructor(e=1,t=.4,i=64,n=8,r=2,s=3){super(),this.type="TorusKnotGeometry",this.parameters={radius:e,tube:t,tubularSegments:i,radialSegments:n,p:r,q:s},i=Math.floor(i),n=Math.floor(n);let o=[],l=[],c=[],h=[],u=new E,d=new E,p=new E,f=new E,x=new E,m=new E,v=new E;for(let b=0;b<=i;++b){let y=b/i*r*Math.PI*2;g(y,r,s,e,p),g(y+.01,r,s,e,f),m.subVectors(f,p),v.addVectors(f,p),x.crossVectors(m,v),v.crossVectors(x,m),x.normalize(),v.normalize();for(let w=0;w<=n;++w){let T=w/n*Math.PI*2,I=-t*Math.cos(T),D=t*Math.sin(T);u.x=p.x+(I*v.x+D*x.x),u.y=p.y+(I*v.y+D*x.y),u.z=p.z+(I*v.z+D*x.z),l.push(u.x,u.y,u.z),d.subVectors(u,p).normalize(),c.push(d.x,d.y,d.z),h.push(b/i),h.push(w/n)}}for(let b=1;b<=i;b++)for(let y=1;y<=n;y++){let w=(n+1)*(b-1)+(y-1),T=(n+1)*b+(y-1),I=(n+1)*b+y,D=(n+1)*(b-1)+y;o.push(w,T,D),o.push(T,I,D)}function g(b,y,w,T,I){let D=Math.cos(b),N=Math.sin(b),F=w/y*b,H=Math.cos(F);I.x=T*(2+H)*.5*D,I.y=T*(2+H)*N*.5,I.z=T*Math.sin(F)*.5}this.setIndex(o),this.setAttribute("position",new Ie(l,3)),this.setAttribute("normal",new Ie(c,3)),this.setAttribute("uv",new Ie(h,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new a(e.radius,e.tube,e.tubularSegments,e.radialSegments,e.p,e.q)}},xc=class a extends at{constructor(e=new js(new E(-1,-1,0),new E(-1,1,0),new E(1,1,0)),t=64,i=1,n=8,r=!1){super(),this.type="TubeGeometry",this.parameters={path:e,tubularSegments:t,radius:i,radialSegments:n,closed:r};let s=e.computeFrenetFrames(t,r);this.tangents=s.tangents,this.normals=s.normals,this.binormals=s.binormals;let o=new E,l=new E,c=new de,h=new E,u=[],d=[],p=[],f=[];function x(m){h=e.getPointAt(m/t,h);let v=s.normals[m],g=s.binormals[m];for(let b=0;b<=n;b++){let y=b/n*Math.PI*2,w=Math.sin(y),T=-Math.cos(y);l.x=T*v.x+w*g.x,l.y=T*v.y+w*g.y,l.z=T*v.z+w*g.z,l.normalize(),d.push(l.x,l.y,l.z),o.x=h.x+i*l.x,o.y=h.y+i*l.y,o.z=h.z+i*l.z,u.push(o.x,o.y,o.z)}}(function(){for(let m=0;m<t;m++)x(m);x(r===!1?t:0),(function(){for(let m=0;m<=t;m++)for(let v=0;v<=n;v++)c.x=m/t,c.y=v/n,p.push(c.x,c.y)})(),(function(){for(let m=1;m<=t;m++)for(let v=1;v<=n;v++){let g=(n+1)*(m-1)+(v-1),b=(n+1)*m+(v-1),y=(n+1)*m+v,w=(n+1)*(m-1)+v;f.push(g,b,w),f.push(b,y,w)}})()})(),this.setIndex(f),this.setAttribute("position",new Ie(u,3)),this.setAttribute("normal",new Ie(d,3)),this.setAttribute("uv",new Ie(p,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}toJSON(){let e=super.toJSON();return e.path=this.parameters.path.toJSON(),e}static fromJSON(e){return new a(new Ks[e.path.type]().fromJSON(e.path),e.tubularSegments,e.radius,e.radialSegments,e.closed)}},yc=class extends at{constructor(e=null){if(super(),this.type="WireframeGeometry",this.parameters={geometry:e},e!==null){let t=[],i=new Set,n=new E,r=new E;if(e.index!==null){let s=e.attributes.position,o=e.index,l=e.groups;l.length===0&&(l=[{start:0,count:o.count,materialIndex:0}]);for(let c=0,h=l.length;c<h;++c){let u=l[c],d=u.start;for(let p=d,f=d+u.count;p<f;p+=3)for(let x=0;x<3;x++){let m=o.getX(p+x),v=o.getX(p+(x+1)%3);n.fromBufferAttribute(s,m),r.fromBufferAttribute(s,v),_u(n,r,i)===!0&&(t.push(n.x,n.y,n.z),t.push(r.x,r.y,r.z))}}}else{let s=e.attributes.position;for(let o=0,l=s.count/3;o<l;o++)for(let c=0;c<3;c++){let h=3*o+c,u=3*o+(c+1)%3;n.fromBufferAttribute(s,h),r.fromBufferAttribute(s,u),_u(n,r,i)===!0&&(t.push(n.x,n.y,n.z),t.push(r.x,r.y,r.z))}}this.setAttribute("position",new Ie(t,3))}}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}};function _u(a,e,t){let i=`${a.x},${a.y},${a.z}-${e.x},${e.y},${e.z}`,n=`${e.x},${e.y},${e.z}-${a.x},${a.y},${a.z}`;return t.has(i)!==!0&&t.has(n)!==!0&&(t.add(i),t.add(n),!0)}var Sg=Object.freeze({__proto__:null,BoxGeometry:mt,CapsuleGeometry:cc,CircleGeometry:Hi,ConeGeometry:hc,CylinderGeometry:pi,DodecahedronGeometry:uc,EdgesGeometry:dc,ExtrudeGeometry:Ca,IcosahedronGeometry:Sr,LatheGeometry:Ys,OctahedronGeometry:mc,PlaneGeometry:bt,PolyhedronGeometry:qn,RingGeometry:Xn,ShapeGeometry:gc,SphereGeometry:qi,TetrahedronGeometry:vc,TorusGeometry:Kn,TorusKnotGeometry:bc,TubeGeometry:xc,WireframeGeometry:yc});var ct=class extends Vi{static get type(){return"MeshStandardMaterial"}constructor(e){super(),this.isMeshStandardMaterial=!0,this.defines={STANDARD:""},this.color=new me(16777215),this.roughness=1,this.metalness=0,this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.emissive=new me(0),this.emissiveIntensity=1,this.emissiveMap=null,this.bumpMap=null,this.bumpScale=1,this.normalMap=null,this.normalMapType=0,this.normalScale=new de(1,1),this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.roughnessMap=null,this.metalnessMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new ui,this.envMapIntensity=1,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.flatShading=!1,this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.defines={STANDARD:""},this.color.copy(e.color),this.roughness=e.roughness,this.metalness=e.metalness,this.map=e.map,this.lightMap=e.lightMap,this.lightMapIntensity=e.lightMapIntensity,this.aoMap=e.aoMap,this.aoMapIntensity=e.aoMapIntensity,this.emissive.copy(e.emissive),this.emissiveMap=e.emissiveMap,this.emissiveIntensity=e.emissiveIntensity,this.bumpMap=e.bumpMap,this.bumpScale=e.bumpScale,this.normalMap=e.normalMap,this.normalMapType=e.normalMapType,this.normalScale.copy(e.normalScale),this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this.roughnessMap=e.roughnessMap,this.metalnessMap=e.metalnessMap,this.alphaMap=e.alphaMap,this.envMap=e.envMap,this.envMapRotation.copy(e.envMapRotation),this.envMapIntensity=e.envMapIntensity,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.wireframeLinecap=e.wireframeLinecap,this.wireframeLinejoin=e.wireframeLinejoin,this.flatShading=e.flatShading,this.fog=e.fog,this}},wr=class extends ct{static get type(){return"MeshPhysicalMaterial"}constructor(e){super(),this.isMeshPhysicalMaterial=!0,this.defines={STANDARD:"",PHYSICAL:""},this.anisotropyRotation=0,this.anisotropyMap=null,this.clearcoatMap=null,this.clearcoatRoughness=0,this.clearcoatRoughnessMap=null,this.clearcoatNormalScale=new de(1,1),this.clearcoatNormalMap=null,this.ior=1.5,Object.defineProperty(this,"reflectivity",{get:function(){return Bt(2.5*(this.ior-1)/(this.ior+1),0,1)},set:function(t){this.ior=(1+.4*t)/(1-.4*t)}}),this.iridescenceMap=null,this.iridescenceIOR=1.3,this.iridescenceThicknessRange=[100,400],this.iridescenceThicknessMap=null,this.sheenColor=new me(0),this.sheenColorMap=null,this.sheenRoughness=1,this.sheenRoughnessMap=null,this.transmissionMap=null,this.thickness=0,this.thicknessMap=null,this.attenuationDistance=1/0,this.attenuationColor=new me(1,1,1),this.specularIntensity=1,this.specularIntensityMap=null,this.specularColor=new me(1,1,1),this.specularColorMap=null,this._anisotropy=0,this._clearcoat=0,this._dispersion=0,this._iridescence=0,this._sheen=0,this._transmission=0,this.setValues(e)}get anisotropy(){return this._anisotropy}set anisotropy(e){this._anisotropy>0!=e>0&&this.version++,this._anisotropy=e}get clearcoat(){return this._clearcoat}set clearcoat(e){this._clearcoat>0!=e>0&&this.version++,this._clearcoat=e}get iridescence(){return this._iridescence}set iridescence(e){this._iridescence>0!=e>0&&this.version++,this._iridescence=e}get dispersion(){return this._dispersion}set dispersion(e){this._dispersion>0!=e>0&&this.version++,this._dispersion=e}get sheen(){return this._sheen}set sheen(e){this._sheen>0!=e>0&&this.version++,this._sheen=e}get transmission(){return this._transmission}set transmission(e){this._transmission>0!=e>0&&this.version++,this._transmission=e}copy(e){return super.copy(e),this.defines={STANDARD:"",PHYSICAL:""},this.anisotropy=e.anisotropy,this.anisotropyRotation=e.anisotropyRotation,this.anisotropyMap=e.anisotropyMap,this.clearcoat=e.clearcoat,this.clearcoatMap=e.clearcoatMap,this.clearcoatRoughness=e.clearcoatRoughness,this.clearcoatRoughnessMap=e.clearcoatRoughnessMap,this.clearcoatNormalMap=e.clearcoatNormalMap,this.clearcoatNormalScale.copy(e.clearcoatNormalScale),this.dispersion=e.dispersion,this.ior=e.ior,this.iridescence=e.iridescence,this.iridescenceMap=e.iridescenceMap,this.iridescenceIOR=e.iridescenceIOR,this.iridescenceThicknessRange=[...e.iridescenceThicknessRange],this.iridescenceThicknessMap=e.iridescenceThicknessMap,this.sheen=e.sheen,this.sheenColor.copy(e.sheenColor),this.sheenColorMap=e.sheenColorMap,this.sheenRoughness=e.sheenRoughness,this.sheenRoughnessMap=e.sheenRoughnessMap,this.transmission=e.transmission,this.transmissionMap=e.transmissionMap,this.thickness=e.thickness,this.thicknessMap=e.thicknessMap,this.attenuationDistance=e.attenuationDistance,this.attenuationColor.copy(e.attenuationColor),this.specularIntensity=e.specularIntensity,this.specularIntensityMap=e.specularIntensityMap,this.specularColor.copy(e.specularColor),this.specularColorMap=e.specularColorMap,this}};var Tr=class extends Vi{static get type(){return"MeshLambertMaterial"}constructor(e){super(),this.isMeshLambertMaterial=!0,this.color=new me(16777215),this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.emissive=new me(0),this.emissiveIntensity=1,this.emissiveMap=null,this.bumpMap=null,this.bumpScale=1,this.normalMap=null,this.normalMapType=0,this.normalScale=new de(1,1),this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.specularMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new ui,this.combine=0,this.reflectivity=1,this.refractionRatio=.98,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.flatShading=!1,this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.lightMap=e.lightMap,this.lightMapIntensity=e.lightMapIntensity,this.aoMap=e.aoMap,this.aoMapIntensity=e.aoMapIntensity,this.emissive.copy(e.emissive),this.emissiveMap=e.emissiveMap,this.emissiveIntensity=e.emissiveIntensity,this.bumpMap=e.bumpMap,this.bumpScale=e.bumpScale,this.normalMap=e.normalMap,this.normalMapType=e.normalMapType,this.normalScale.copy(e.normalScale),this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this.specularMap=e.specularMap,this.alphaMap=e.alphaMap,this.envMap=e.envMap,this.envMapRotation.copy(e.envMapRotation),this.combine=e.combine,this.reflectivity=e.reflectivity,this.refractionRatio=e.refractionRatio,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.wireframeLinecap=e.wireframeLinecap,this.wireframeLinejoin=e.wireframeLinejoin,this.flatShading=e.flatShading,this.fog=e.fog,this}};var Js=class extends Os{static get type(){return"LineDashedMaterial"}constructor(e){super(),this.isLineDashedMaterial=!0,this.scale=1,this.dashSize=3,this.gapSize=1,this.setValues(e)}copy(e){return super.copy(e),this.scale=e.scale,this.dashSize=e.dashSize,this.gapSize=e.gapSize,this}};function ys(a,e,t){return!a||!t&&a.constructor===e?a:typeof e.BYTES_PER_ELEMENT=="number"?new e(a):Array.prototype.slice.call(a)}function om(a){return ArrayBuffer.isView(a)&&!(a instanceof DataView)}var Pa=class{constructor(e,t,i,n){this.parameterPositions=e,this._cachedIndex=0,this.resultBuffer=n!==void 0?n:new t.constructor(i),this.sampleValues=t,this.valueSize=i,this.settings=null,this.DefaultSettings_={}}evaluate(e){let t=this.parameterPositions,i=this._cachedIndex,n=t[i],r=t[i-1];t:{e:{let s;i:{n:if(!(e<n)){for(let o=i+2;;){if(n===void 0){if(e<r)break n;return i=t.length,this._cachedIndex=i,this.copySampleValue_(i-1)}if(i===o)break;if(r=n,n=t[++i],e<n)break e}s=t.length;break i}if(e>=r)break t;{let o=t[1];e<o&&(i=2,r=o);for(let l=i-2;;){if(r===void 0)return this._cachedIndex=0,this.copySampleValue_(0);if(i===l)break;if(n=r,r=t[--i-1],e>=r)break e}s=i,i=0}}for(;i<s;){let o=i+s>>>1;e<t[o]?s=o:i=o+1}if(n=t[i],r=t[i-1],r===void 0)return this._cachedIndex=0,this.copySampleValue_(0);if(n===void 0)return i=t.length,this._cachedIndex=i,this.copySampleValue_(i-1)}this._cachedIndex=i,this.intervalChanged_(i,r,n)}return this.interpolate_(i,r,e,n)}getSettings_(){return this.settings||this.DefaultSettings_}copySampleValue_(e){let t=this.resultBuffer,i=this.sampleValues,n=this.valueSize,r=e*n;for(let s=0;s!==n;++s)t[s]=i[r+s];return t}interpolate_(){throw new Error("call to abstract method")}intervalChanged_(){}},_c=class extends Pa{constructor(e,t,i,n){super(e,t,i,n),this._weightPrev=-0,this._offsetPrev=-0,this._weightNext=-0,this._offsetNext=-0,this.DefaultSettings_={endingStart:ph,endingEnd:ph}}intervalChanged_(e,t,i){let n=this.parameterPositions,r=e-2,s=e+1,o=n[r],l=n[s];if(o===void 0)switch(this.getSettings_().endingStart){case fh:r=e,o=2*t-i;break;case mh:r=n.length-2,o=t+n[r]-n[r+1];break;default:r=e,o=i}if(l===void 0)switch(this.getSettings_().endingEnd){case fh:s=e,l=2*i-t;break;case mh:s=1,l=i+n[1]-n[0];break;default:s=e-1,l=t}let c=.5*(i-t),h=this.valueSize;this._weightPrev=c/(t-o),this._weightNext=c/(l-i),this._offsetPrev=r*h,this._offsetNext=s*h}interpolate_(e,t,i,n){let r=this.resultBuffer,s=this.sampleValues,o=this.valueSize,l=e*o,c=l-o,h=this._offsetPrev,u=this._offsetNext,d=this._weightPrev,p=this._weightNext,f=(i-t)/(n-t),x=f*f,m=x*f,v=-d*m+2*d*x-d*f,g=(1+d)*m+(-1.5-2*d)*x+(-.5+d)*f+1,b=(-1-p)*m+(1.5+p)*x+.5*f,y=p*m-p*x;for(let w=0;w!==o;++w)r[w]=v*s[h+w]+g*s[c+w]+b*s[l+w]+y*s[u+w];return r}},Mc=class extends Pa{constructor(e,t,i,n){super(e,t,i,n)}interpolate_(e,t,i,n){let r=this.resultBuffer,s=this.sampleValues,o=this.valueSize,l=e*o,c=l-o,h=(i-t)/(n-t),u=1-h;for(let d=0;d!==o;++d)r[d]=s[c+d]*u+s[l+d]*h;return r}},Sc=class extends Pa{constructor(e,t,i,n){super(e,t,i,n)}interpolate_(e){return this.copySampleValue_(e-1)}},Pi=class{constructor(e,t,i,n){if(e===void 0)throw new Error("THREE.KeyframeTrack: track name is undefined");if(t===void 0||t.length===0)throw new Error("THREE.KeyframeTrack: no keyframes in track named "+e);this.name=e,this.times=ys(t,this.TimeBufferType),this.values=ys(i,this.ValueBufferType),this.setInterpolation(n||this.DefaultInterpolation)}static toJSON(e){let t=e.constructor,i;if(t.toJSON!==this.toJSON)i=t.toJSON(e);else{i={name:e.name,times:ys(e.times,Array),values:ys(e.values,Array)};let n=e.getInterpolation();n!==e.DefaultInterpolation&&(i.interpolation=n)}return i.type=e.ValueTypeName,i}InterpolantFactoryMethodDiscrete(e){return new Sc(this.times,this.values,this.getValueSize(),e)}InterpolantFactoryMethodLinear(e){return new Mc(this.times,this.values,this.getValueSize(),e)}InterpolantFactoryMethodSmooth(e){return new _c(this.times,this.values,this.getValueSize(),e)}setInterpolation(e){let t;switch(e){case Es:t=this.InterpolantFactoryMethodDiscrete;break;case zl:t=this.InterpolantFactoryMethodLinear;break;case To:t=this.InterpolantFactoryMethodSmooth}if(t===void 0){let i="unsupported interpolation for "+this.ValueTypeName+" keyframe track named "+this.name;if(this.createInterpolant===void 0){if(e===this.DefaultInterpolation)throw new Error(i);this.setInterpolation(this.DefaultInterpolation)}return console.warn("THREE.KeyframeTrack:",i),this}return this.createInterpolant=t,this}getInterpolation(){switch(this.createInterpolant){case this.InterpolantFactoryMethodDiscrete:return Es;case this.InterpolantFactoryMethodLinear:return zl;case this.InterpolantFactoryMethodSmooth:return To}}getValueSize(){return this.values.length/this.times.length}shift(e){if(e!==0){let t=this.times;for(let i=0,n=t.length;i!==n;++i)t[i]+=e}return this}scale(e){if(e!==1){let t=this.times;for(let i=0,n=t.length;i!==n;++i)t[i]*=e}return this}trim(e,t){let i=this.times,n=i.length,r=0,s=n-1;for(;r!==n&&i[r]<e;)++r;for(;s!==-1&&i[s]>t;)--s;if(++s,r!==0||s!==n){r>=s&&(s=Math.max(s,1),r=s-1);let o=this.getValueSize();this.times=i.slice(r,s),this.values=this.values.slice(r*o,s*o)}return this}validate(){let e=!0,t=this.getValueSize();t-Math.floor(t)!=0&&(console.error("THREE.KeyframeTrack: Invalid value size in track.",this),e=!1);let i=this.times,n=this.values,r=i.length;r===0&&(console.error("THREE.KeyframeTrack: Track is empty.",this),e=!1);let s=null;for(let o=0;o!==r;o++){let l=i[o];if(typeof l=="number"&&isNaN(l)){console.error("THREE.KeyframeTrack: Time is not a valid number.",this,o,l),e=!1;break}if(s!==null&&s>l){console.error("THREE.KeyframeTrack: Out of order keys.",this,o,l,s),e=!1;break}s=l}if(n!==void 0&&om(n))for(let o=0,l=n.length;o!==l;++o){let c=n[o];if(isNaN(c)){console.error("THREE.KeyframeTrack: Value is not a valid number.",this,o,c),e=!1;break}}return e}optimize(){let e=this.times.slice(),t=this.values.slice(),i=this.getValueSize(),n=this.getInterpolation()===To,r=e.length-1,s=1;for(let o=1;o<r;++o){let l=!1,c=e[o];if(c!==e[o+1]&&(o!==1||c!==e[0]))if(n)l=!0;else{let h=o*i,u=h-i,d=h+i;for(let p=0;p!==i;++p){let f=t[h+p];if(f!==t[u+p]||f!==t[d+p]){l=!0;break}}}if(l){if(o!==s){e[s]=e[o];let h=o*i,u=s*i;for(let d=0;d!==i;++d)t[u+d]=t[h+d]}++s}}if(r>0){e[s]=e[r];for(let o=r*i,l=s*i,c=0;c!==i;++c)t[l+c]=t[o+c];++s}return s!==e.length?(this.times=e.slice(0,s),this.values=t.slice(0,s*i)):(this.times=e,this.values=t),this}clone(){let e=this.times.slice(),t=this.values.slice(),i=new this.constructor(this.name,e,t);return i.createInterpolant=this.createInterpolant,i}};Pi.prototype.TimeBufferType=Float32Array,Pi.prototype.ValueBufferType=Float32Array,Pi.prototype.DefaultInterpolation=zl;var Fn=class extends Pi{constructor(e,t,i){super(e,t,i)}};Fn.prototype.ValueTypeName="bool",Fn.prototype.ValueBufferType=Array,Fn.prototype.DefaultInterpolation=Es,Fn.prototype.InterpolantFactoryMethodLinear=void 0,Fn.prototype.InterpolantFactoryMethodSmooth=void 0;var wc=class extends Pi{};wc.prototype.ValueTypeName="color";var Tc=class extends Pi{};Tc.prototype.ValueTypeName="number";var Ec=class extends Pa{constructor(e,t,i,n){super(e,t,i,n)}interpolate_(e,t,i,n){let r=this.resultBuffer,s=this.sampleValues,o=this.valueSize,l=(i-t)/(n-t),c=e*o;for(let h=c+o;c!==h;c+=4)ci.slerpFlat(r,0,s,c-o,s,c,l);return r}},Zs=class extends Pi{InterpolantFactoryMethodLinear(e){return new Ec(this.times,this.values,this.getValueSize(),e)}};Zs.prototype.ValueTypeName="quaternion",Zs.prototype.InterpolantFactoryMethodSmooth=void 0;var Bn=class extends Pi{constructor(e,t,i){super(e,t,i)}};Bn.prototype.ValueTypeName="string",Bn.prototype.ValueBufferType=Array,Bn.prototype.DefaultInterpolation=Es,Bn.prototype.InterpolantFactoryMethodLinear=void 0,Bn.prototype.InterpolantFactoryMethodSmooth=void 0;var Ac=class extends Pi{};Ac.prototype.ValueTypeName="vector";var Mu={enabled:!1,files:{},add:function(a,e){this.enabled!==!1&&(this.files[a]=e)},get:function(a){if(this.enabled!==!1)return this.files[a]},remove:function(a){delete this.files[a]},clear:function(){this.files={}}},Rc=class{constructor(e,t,i){let n=this,r,s=!1,o=0,l=0,c=[];this.onStart=void 0,this.onLoad=e,this.onProgress=t,this.onError=i,this.itemStart=function(h){l++,s===!1&&n.onStart!==void 0&&n.onStart(h,o,l),s=!0},this.itemEnd=function(h){o++,n.onProgress!==void 0&&n.onProgress(h,o,l),o===l&&(s=!1,n.onLoad!==void 0&&n.onLoad())},this.itemError=function(h){n.onError!==void 0&&n.onError(h)},this.resolveURL=function(h){return r?r(h):h},this.setURLModifier=function(h){return r=h,this},this.addHandler=function(h,u){return c.push(h,u),this},this.removeHandler=function(h){let u=c.indexOf(h);return u!==-1&&c.splice(u,2),this},this.getHandler=function(h){for(let u=0,d=c.length;u<d;u+=2){let p=c[u],f=c[u+1];if(p.global&&(p.lastIndex=0),p.test(h))return f}return null}}},lm=new Rc,Er=class{constructor(e){this.manager=e!==void 0?e:lm,this.crossOrigin="anonymous",this.withCredentials=!1,this.path="",this.resourcePath="",this.requestHeader={}}load(){}loadAsync(e,t){let i=this;return new Promise((function(n,r){i.load(e,n,t,r)}))}parse(){}setCrossOrigin(e){return this.crossOrigin=e,this}setWithCredentials(e){return this.withCredentials=e,this}setPath(e){return this.path=e,this}setResourcePath(e){return this.resourcePath=e,this}setRequestHeader(e){return this.requestHeader=e,this}};Er.DEFAULT_MATERIAL_NAME="__DEFAULT";var Cc=class extends Er{constructor(e){super(e)}load(e,t,i,n){this.path!==void 0&&(e=this.path+e),e=this.manager.resolveURL(e);let r=this,s=Mu.get(e);if(s!==void 0)return r.manager.itemStart(e),setTimeout((function(){t&&t(s),r.manager.itemEnd(e)}),0),s;let o=ur("img");function l(){h(),Mu.add(e,this),t&&t(this),r.manager.itemEnd(e)}function c(u){h(),n&&n(u),r.manager.itemError(e),r.manager.itemEnd(e)}function h(){o.removeEventListener("load",l,!1),o.removeEventListener("error",c,!1)}return o.addEventListener("load",l,!1),o.addEventListener("error",c,!1),e.slice(0,5)!=="data:"&&this.crossOrigin!==void 0&&(o.crossOrigin=this.crossOrigin),r.manager.itemStart(e),o.src=e,o}};var $s=class extends Er{constructor(e){super(e)}load(e,t,i,n){let r=new ri,s=new Cc(this.manager);return s.setCrossOrigin(this.crossOrigin),s.setPath(this.path),s.load(e,(function(o){r.image=o,r.needsUpdate=!0,t!==void 0&&t(r)}),i,n),r}},La=class extends Gt{constructor(e,t=1){super(),this.isLight=!0,this.type="Light",this.color=new me(e),this.intensity=t}dispose(){}copy(e,t){return super.copy(e,t),this.color.copy(e.color),this.intensity=e.intensity,this}toJSON(e){let t=super.toJSON(e);return t.object.color=this.color.getHex(),t.object.intensity=this.intensity,this.groundColor!==void 0&&(t.object.groundColor=this.groundColor.getHex()),this.distance!==void 0&&(t.object.distance=this.distance),this.angle!==void 0&&(t.object.angle=this.angle),this.decay!==void 0&&(t.object.decay=this.decay),this.penumbra!==void 0&&(t.object.penumbra=this.penumbra),this.shadow!==void 0&&(t.object.shadow=this.shadow.toJSON()),this.target!==void 0&&(t.object.target=this.target.uuid),t}},Qs=class extends La{constructor(e,t,i){super(e,i),this.isHemisphereLight=!0,this.type="HemisphereLight",this.position.copy(Gt.DEFAULT_UP),this.updateMatrix(),this.groundColor=new me(t)}copy(e,t){return super.copy(e,t),this.groundColor.copy(e.groundColor),this}},nl=new je,Su=new E,wu=new E,Ar=class{constructor(e){this.camera=e,this.intensity=1,this.bias=0,this.normalBias=0,this.radius=1,this.blurSamples=8,this.mapSize=new de(512,512),this.map=null,this.mapPass=null,this.matrix=new je,this.autoUpdate=!0,this.needsUpdate=!1,this._frustum=new Aa,this._frameExtents=new de(1,1),this._viewportCount=1,this._viewports=[new lt(0,0,1,1)]}getViewportCount(){return this._viewportCount}getFrustum(){return this._frustum}updateMatrices(e){let t=this.camera,i=this.matrix;Su.setFromMatrixPosition(e.matrixWorld),t.position.copy(Su),wu.setFromMatrixPosition(e.target.matrixWorld),t.lookAt(wu),t.updateMatrixWorld(),nl.multiplyMatrices(t.projectionMatrix,t.matrixWorldInverse),this._frustum.setFromProjectionMatrix(nl),i.set(.5,0,0,.5,0,.5,0,.5,0,0,.5,.5,0,0,0,1),i.multiply(nl)}getViewport(e){return this._viewports[e]}getFrameExtents(){return this._frameExtents}dispose(){this.map&&this.map.dispose(),this.mapPass&&this.mapPass.dispose()}copy(e){return this.camera=e.camera.clone(),this.intensity=e.intensity,this.bias=e.bias,this.radius=e.radius,this.mapSize.copy(e.mapSize),this}clone(){return new this.constructor().copy(this)}toJSON(){let e={};return this.intensity!==1&&(e.intensity=this.intensity),this.bias!==0&&(e.bias=this.bias),this.normalBias!==0&&(e.normalBias=this.normalBias),this.radius!==1&&(e.radius=this.radius),this.mapSize.x===512&&this.mapSize.y===512||(e.mapSize=this.mapSize.toArray()),e.camera=this.camera.toJSON(!1).object,delete e.camera.matrix,e}},Pc=class extends Ar{constructor(){super(new Yt(50,1,.5,500)),this.isSpotLightShadow=!0,this.focus=1}updateMatrices(e){let t=this.camera,i=2*wa*e.angle*this.focus,n=this.mapSize.width/this.mapSize.height,r=e.distance||t.far;i===t.fov&&n===t.aspect&&r===t.far||(t.fov=i,t.aspect=n,t.far=r,t.updateProjectionMatrix()),super.updateMatrices(e)}copy(e){return super.copy(e),this.focus=e.focus,this}},Rr=class extends La{constructor(e,t,i=0,n=Math.PI/3,r=0,s=2){super(e,t),this.isSpotLight=!0,this.type="SpotLight",this.position.copy(Gt.DEFAULT_UP),this.updateMatrix(),this.target=new Gt,this.distance=i,this.angle=n,this.penumbra=r,this.decay=s,this.map=null,this.shadow=new Pc}get power(){return this.intensity*Math.PI}set power(e){this.intensity=e/Math.PI}dispose(){this.shadow.dispose()}copy(e,t){return super.copy(e,t),this.distance=e.distance,this.angle=e.angle,this.penumbra=e.penumbra,this.decay=e.decay,this.target=e.target.clone(),this.shadow=e.shadow.clone(),this}},Tu=new je,ir=new E,al=new E,Lc=class extends Ar{constructor(){super(new Yt(90,1,.5,500)),this.isPointLightShadow=!0,this._frameExtents=new de(4,2),this._viewportCount=6,this._viewports=[new lt(2,1,1,1),new lt(0,1,1,1),new lt(3,1,1,1),new lt(1,1,1,1),new lt(3,0,1,1),new lt(1,0,1,1)],this._cubeDirections=[new E(1,0,0),new E(-1,0,0),new E(0,0,1),new E(0,0,-1),new E(0,1,0),new E(0,-1,0)],this._cubeUps=[new E(0,1,0),new E(0,1,0),new E(0,1,0),new E(0,1,0),new E(0,0,1),new E(0,0,-1)]}updateMatrices(e,t=0){let i=this.camera,n=this.matrix,r=e.distance||i.far;r!==i.far&&(i.far=r,i.updateProjectionMatrix()),ir.setFromMatrixPosition(e.matrixWorld),i.position.copy(ir),al.copy(i.position),al.add(this._cubeDirections[t]),i.up.copy(this._cubeUps[t]),i.lookAt(al),i.updateMatrixWorld(),n.makeTranslation(-ir.x,-ir.y,-ir.z),Tu.multiplyMatrices(i.projectionMatrix,i.matrixWorldInverse),this._frustum.setFromProjectionMatrix(Tu)}},eo=class extends La{constructor(e,t,i=0,n=2){super(e,t),this.isPointLight=!0,this.type="PointLight",this.distance=i,this.decay=n,this.shadow=new Lc}get power(){return 4*this.intensity*Math.PI}set power(e){this.intensity=e/(4*Math.PI)}dispose(){this.shadow.dispose()}copy(e,t){return super.copy(e,t),this.distance=e.distance,this.decay=e.decay,this.shadow=e.shadow.clone(),this}},Ic=class extends Ar{constructor(){super(new Ra(-5,5,5,-5,.5,500)),this.isDirectionalLightShadow=!0}},Ia=class extends La{constructor(e,t){super(e,t),this.isDirectionalLight=!0,this.type="DirectionalLight",this.position.copy(Gt.DEFAULT_UP),this.updateMatrix(),this.target=new Gt,this.shadow=new Ic}dispose(){this.shadow.dispose()}copy(e){return super.copy(e),this.target=e.target.clone(),this.shadow=e.shadow.clone(),this}};var wg=new je,Tg=new je,Eg=new je;var Ag=new E,Rg=new ci,Cg=new E,Pg=new E;var Lg=new E,Ig=new ci,kg=new E,Dg=new E;var Vc="\\[\\]\\.:\\/",cm=new RegExp("["+Vc+"]","g"),rl="[^"+Vc+"]",hm="[^"+Vc.replace("\\.","")+"]",um=new RegExp("^"+/((?:WC+[\/:])*)/.source.replace("WC",rl)+/(WCOD+)?/.source.replace("WCOD",hm)+/(?:\.(WC+)(?:\[(.+)\])?)?/.source.replace("WC",rl)+/\.(WC+)(?:\[(.+)\])?/.source.replace("WC",rl)+"$"),dm=["material","materials","bones","map"],wt=class a{constructor(e,t,i){this.path=t,this.parsedPath=i||a.parseTrackName(t),this.node=a.findNode(e,this.parsedPath.nodeName),this.rootNode=e,this.getValue=this._getValue_unbound,this.setValue=this._setValue_unbound}static create(e,t,i){return e&&e.isAnimationObjectGroup?new a.Composite(e,t,i):new a(e,t,i)}static sanitizeNodeName(e){return e.replace(/\s/g,"_").replace(cm,"")}static parseTrackName(e){let t=um.exec(e);if(t===null)throw new Error("PropertyBinding: Cannot parse trackName: "+e);let i={nodeName:t[2],objectName:t[3],objectIndex:t[4],propertyName:t[5],propertyIndex:t[6]},n=i.nodeName&&i.nodeName.lastIndexOf(".");if(n!==void 0&&n!==-1){let r=i.nodeName.substring(n+1);dm.indexOf(r)!==-1&&(i.nodeName=i.nodeName.substring(0,n),i.objectName=r)}if(i.propertyName===null||i.propertyName.length===0)throw new Error("PropertyBinding: can not parse propertyName from trackName: "+e);return i}static findNode(e,t){if(t===void 0||t===""||t==="."||t===-1||t===e.name||t===e.uuid)return e;if(e.skeleton){let i=e.skeleton.getBoneByName(t);if(i!==void 0)return i}if(e.children){let i=function(r){for(let s=0;s<r.length;s++){let o=r[s];if(o.name===t||o.uuid===t)return o;let l=i(o.children);if(l)return l}return null},n=i(e.children);if(n)return n}return null}_getValue_unavailable(){}_setValue_unavailable(){}_getValue_direct(e,t){e[t]=this.targetObject[this.propertyName]}_getValue_array(e,t){let i=this.resolvedProperty;for(let n=0,r=i.length;n!==r;++n)e[t++]=i[n]}_getValue_arrayElement(e,t){e[t]=this.resolvedProperty[this.propertyIndex]}_getValue_toArray(e,t){this.resolvedProperty.toArray(e,t)}_setValue_direct(e,t){this.targetObject[this.propertyName]=e[t]}_setValue_direct_setNeedsUpdate(e,t){this.targetObject[this.propertyName]=e[t],this.targetObject.needsUpdate=!0}_setValue_direct_setMatrixWorldNeedsUpdate(e,t){this.targetObject[this.propertyName]=e[t],this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_array(e,t){let i=this.resolvedProperty;for(let n=0,r=i.length;n!==r;++n)i[n]=e[t++]}_setValue_array_setNeedsUpdate(e,t){let i=this.resolvedProperty;for(let n=0,r=i.length;n!==r;++n)i[n]=e[t++];this.targetObject.needsUpdate=!0}_setValue_array_setMatrixWorldNeedsUpdate(e,t){let i=this.resolvedProperty;for(let n=0,r=i.length;n!==r;++n)i[n]=e[t++];this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_arrayElement(e,t){this.resolvedProperty[this.propertyIndex]=e[t]}_setValue_arrayElement_setNeedsUpdate(e,t){this.resolvedProperty[this.propertyIndex]=e[t],this.targetObject.needsUpdate=!0}_setValue_arrayElement_setMatrixWorldNeedsUpdate(e,t){this.resolvedProperty[this.propertyIndex]=e[t],this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_fromArray(e,t){this.resolvedProperty.fromArray(e,t)}_setValue_fromArray_setNeedsUpdate(e,t){this.resolvedProperty.fromArray(e,t),this.targetObject.needsUpdate=!0}_setValue_fromArray_setMatrixWorldNeedsUpdate(e,t){this.resolvedProperty.fromArray(e,t),this.targetObject.matrixWorldNeedsUpdate=!0}_getValue_unbound(e,t){this.bind(),this.getValue(e,t)}_setValue_unbound(e,t){this.bind(),this.setValue(e,t)}bind(){let e=this.node,t=this.parsedPath,i=t.objectName,n=t.propertyName,r=t.propertyIndex;if(e||(e=a.findNode(this.rootNode,t.nodeName),this.node=e),this.getValue=this._getValue_unavailable,this.setValue=this._setValue_unavailable,!e)return void console.warn("THREE.PropertyBinding: No target node found for track: "+this.path+".");if(i){let c=t.objectIndex;switch(i){case"materials":if(!e.material)return void console.error("THREE.PropertyBinding: Can not bind to material as node does not have a material.",this);if(!e.material.materials)return void console.error("THREE.PropertyBinding: Can not bind to material.materials as node.material does not have a materials array.",this);e=e.material.materials;break;case"bones":if(!e.skeleton)return void console.error("THREE.PropertyBinding: Can not bind to bones as node does not have a skeleton.",this);e=e.skeleton.bones;for(let h=0;h<e.length;h++)if(e[h].name===c){c=h;break}break;case"map":if("map"in e){e=e.map;break}if(!e.material)return void console.error("THREE.PropertyBinding: Can not bind to material as node does not have a material.",this);if(!e.material.map)return void console.error("THREE.PropertyBinding: Can not bind to material.map as node.material does not have a map.",this);e=e.material.map;break;default:if(e[i]===void 0)return void console.error("THREE.PropertyBinding: Can not bind to objectName of node undefined.",this);e=e[i]}if(c!==void 0){if(e[c]===void 0)return void console.error("THREE.PropertyBinding: Trying to bind to objectIndex of objectName, but is undefined.",this,e);e=e[c]}}let s=e[n];if(s===void 0){let c=t.nodeName;return void console.error("THREE.PropertyBinding: Trying to update property for track: "+c+"."+n+" but it wasn't found.",e)}let o=this.Versioning.None;this.targetObject=e,e.needsUpdate!==void 0?o=this.Versioning.NeedsUpdate:e.matrixWorldNeedsUpdate!==void 0&&(o=this.Versioning.MatrixWorldNeedsUpdate);let l=this.BindingType.Direct;if(r!==void 0){if(n==="morphTargetInfluences"){if(!e.geometry)return void console.error("THREE.PropertyBinding: Can not bind to morphTargetInfluences because node does not have a geometry.",this);if(!e.geometry.morphAttributes)return void console.error("THREE.PropertyBinding: Can not bind to morphTargetInfluences because node does not have a geometry.morphAttributes.",this);e.morphTargetDictionary[r]!==void 0&&(r=e.morphTargetDictionary[r])}l=this.BindingType.ArrayElement,this.resolvedProperty=s,this.propertyIndex=r}else s.fromArray!==void 0&&s.toArray!==void 0?(l=this.BindingType.HasFromToArray,this.resolvedProperty=s):Array.isArray(s)?(l=this.BindingType.EntireArray,this.resolvedProperty=s):this.propertyName=n;this.getValue=this.GetterByBindingType[l],this.setValue=this.SetterByBindingTypeAndVersioning[l][o]}unbind(){this.node=null,this.getValue=this._getValue_unbound,this.setValue=this._setValue_unbound}};wt.Composite=class{constructor(a,e,t){let i=t||wt.parseTrackName(e);this._targetGroup=a,this._bindings=a.subscribe_(e,i)}getValue(a,e){this.bind();let t=this._targetGroup.nCachedObjects_,i=this._bindings[t];i!==void 0&&i.getValue(a,e)}setValue(a,e){let t=this._bindings;for(let i=this._targetGroup.nCachedObjects_,n=t.length;i!==n;++i)t[i].setValue(a,e)}bind(){let a=this._bindings;for(let e=this._targetGroup.nCachedObjects_,t=a.length;e!==t;++e)a[e].bind()}unbind(){let a=this._bindings;for(let e=this._targetGroup.nCachedObjects_,t=a.length;e!==t;++e)a[e].unbind()}},wt.prototype.BindingType={Direct:0,EntireArray:1,ArrayElement:2,HasFromToArray:3},wt.prototype.Versioning={None:0,NeedsUpdate:1,MatrixWorldNeedsUpdate:2},wt.prototype.GetterByBindingType=[wt.prototype._getValue_direct,wt.prototype._getValue_array,wt.prototype._getValue_arrayElement,wt.prototype._getValue_toArray],wt.prototype.SetterByBindingTypeAndVersioning=[[wt.prototype._setValue_direct,wt.prototype._setValue_direct_setNeedsUpdate,wt.prototype._setValue_direct_setMatrixWorldNeedsUpdate],[wt.prototype._setValue_array,wt.prototype._setValue_array_setNeedsUpdate,wt.prototype._setValue_array_setMatrixWorldNeedsUpdate],[wt.prototype._setValue_arrayElement,wt.prototype._setValue_arrayElement_setNeedsUpdate,wt.prototype._setValue_arrayElement_setMatrixWorldNeedsUpdate],[wt.prototype._setValue_fromArray,wt.prototype._setValue_fromArray_setNeedsUpdate,wt.prototype._setValue_fromArray_setMatrixWorldNeedsUpdate]];var Ug=new Float32Array(1);var Ng=new je;var zg=new de;var Og=new E,Fg=new E;var Bg=new E;var Gg=new E,Vg=new je,Hg=new je;var qg=new E,Wg=new me,jg=new me;var Xg=new E,Kg=new E,Yg=new E;var Jg=new E,Zg=new dr;var $g=new Ii;var Qg=new E;typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("register",{detail:{revision:"170"}})),typeof window<"u"&&(window.__THREE__?console.warn("WARNING: Multiple instances of Three.js being imported."):window.__THREE__="170");var pm="varying vec2 u;void main(){u=uv;gl_Position=vec4(position.xy,0.,1.);}",fm=`uniform sampler2D a;uniform float esik;uniform vec2 p;varying vec2 u;
void main(){vec3 c=(texture2D(a,u+p*vec2(-1.,-1.)).rgb+texture2D(a,u+p*vec2(1.,-1.)).rgb+texture2D(a,u+p*vec2(-1.,1.)).rgb+texture2D(a,u+p*vec2(1.,1.)).rgb)*.25;
c=min(c,vec3(24.));float l=dot(c,vec3(.299,.587,.114));gl_FragColor=vec4(c*smoothstep(esik,esik+.12,l),1.);}`,mm=`uniform sampler2D a;uniform vec2 p;varying vec2 u;
void main(){vec3 c=texture2D(a,u).rgb*4.;c+=texture2D(a,u+p*vec2(-1.,-1.)).rgb+texture2D(a,u+p*vec2(1.,-1.)).rgb+texture2D(a,u+p*vec2(-1.,1.)).rgb+texture2D(a,u+p).rgb;gl_FragColor=vec4(c/8.,1.);}`,gm=`uniform sampler2D a;uniform vec2 p;varying vec2 u;
void main(){vec3 c=(texture2D(a,u+p*vec2(-2.,0.)).rgb+texture2D(a,u+p*vec2(2.,0.)).rgb+texture2D(a,u+p*vec2(0.,2.)).rgb+texture2D(a,u+p*vec2(0.,-2.)).rgb+(texture2D(a,u+p*vec2(-1.,1.)).rgb+texture2D(a,u+p*vec2(1.,1.)).rgb+texture2D(a,u+p*vec2(1.,-1.)).rgb+texture2D(a,u+p*vec2(-1.,-1.)).rgb)*2.)/12.;gl_FragColor=vec4(c,1.);}`,vm=`uniform sampler2D a,b;uniform float hiz,poz,t,guc;varying vec2 u;
vec3 rrt(vec3 v){vec3 a=v*(v+.0245786)-.000090537,b=v*(.983729*v+.4329510)+.238081;return a/b;}
vec3 aces(vec3 c){c=mat3(.59719,.07600,.02840,.35458,.90834,.13383,.04823,.01566,.83777)*c;c=rrt(c);return clamp(mat3(1.60475,-.10208,-.00327,-.53108,1.10813,-.07276,-.07367,-.00605,1.07602)*c,0.,1.);}
void main(){vec2 d=u-vec2(.5,.52);float r=smoothstep(.16,.85,length(d*vec2(1.,.8)))*hiz;vec3 c=texture2D(a,u).rgb;
if(r>.004){float j=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584))));for(int i=1;i<6;i++)c+=texture2D(a,u-d*r*.09*(float(i)+j-.5)/5.).rgb;c/=6.;}
#ifdef PAR
c+=texture2D(b,u).rgb*guc;
#endif
c=aces(c*poz);float l=dot(c,vec3(.2126,.7152,.0722));c=mix(vec3(l),c,1.10);c=mix(c,c*c*(3.-2.*c),.16);c*=1.-.30*smoothstep(.45,1.05,length(d)*1.25);
c=mix(c*12.92,1.055*pow(max(c,vec3(.0031308)),vec3(1./2.4))-.055,step(.0031308,c));c+=(fract(sin(dot(gl_FragCoord.xy+t,vec2(12.9898,78.233)))*43758.5453)-.5)*.014;gl_FragColor=vec4(c,1.);}`,oo=class{constructor(e,t,i,n){this.ren=e;let r=e.getContext();this.hafif=!!r.getExtension("EXT_color_buffer_float"),this.kam=new Ra(-1,1,1,-1,0,1),this.kare=new Ne(new bt(2,2)),this.kare.frustumCulled=!1,this.sah=new on,this.sah.add(this.kare);let s=(l,c,h={})=>new Jt({vertexShader:pm,fragmentShader:l,uniforms:c,depthTest:!1,depthWrite:!1,...h}),o=()=>({value:new de});this.sec=s(fm,{a:{value:null},esik:{value:1},p:o()}),this.in=s(mm,{a:{value:null},p:o()}),this.cik=s(gm,{a:{value:null},p:o()},{blending:Ru,blendEquation:an,blendSrc:to,blendDst:to}),this.uniforms={a:{value:null},b:{value:null},hiz:{value:0},poz:{value:1},t:{value:0},guc:{value:0}},this.son=s(vm,this.uniforms),this.par=[],this.ana=this.hedef(t*n,i*n,{samples:n>1.4?2:4,depthBuffer:!0}),this.guc=0,this.esik=1,this.boy(t,i,n)}hedef(e,t,i){let n=new Li(Math.max(2,e|0),Math.max(2,t|0),{type:Yn,depthBuffer:!1,...i});return this.hafif&&(n.texture.format=no,n.texture.internalFormat="R11F_G11F_B10F"),n}boy(e,t,i){this.ana.setSize(e*i|0,t*i|0),this.par.forEach(s=>s.dispose()),this.par=[];let n=e*i/4,r=t*i/4;for(let s=0;s<4&&r>6;s++,n/=2,r/=2)this.par.push(this.hedef(n,r))}gec(e,t,i,n,r){let s=e.uniforms;i&&(s.a.value=i.texture),s.p&&s.p.value.set(n,r),this.kare.material=e,this.ren.setRenderTarget(t),this.ren.render(this.sah,this.kam)}ciz(e,t){var o;let i=this.ren,n=this.par,r=i.autoClear;i.setRenderTarget(this.ana),i.render(e,t),i.autoClear=!1;let s=this.guc>0&&n.length>2;if(s){this.sec.uniforms.esik.value=this.esik,this.gec(this.sec,n[0],this.ana,1/this.ana.width,1/this.ana.height);for(let l=1;l<n.length;l++)this.gec(this.in,n[l],n[l-1],1/n[l-1].width,1/n[l-1].height);for(let l=n.length-1;l>0;l--)this.gec(this.cik,n[l-1],n[l],.5/n[l].width,.5/n[l].height);this.uniforms.b.value=n[0].texture,this.uniforms.guc.value=this.guc}!!((o=this.son.defines)!=null&&o.PAR)!==s&&(this.son.defines=s?{PAR:1}:{},this.son.needsUpdate=!0),this.uniforms.a.value=this.ana.texture,this.gec(this.son,null),i.autoClear=r}birak(){this.ana.dispose(),this.par.forEach(e=>e.dispose()),[this.sec,this.in,this.cik,this.son].forEach(e=>e.dispose()),this.kare.geometry.dispose()}};var Pr=(function(){var a="b9H79Tebbbe8Fv9Gbb9Gvuuuuueu9Giuuub9Geueu9Giuuueuixkbeeeddddillviebeoweuecj:Gdkr;Neqo9TW9T9VV95dbH9F9F939H79T9F9J9H229F9Jt9VV7bb8A9TW79O9V9Wt9F9KW9J9V9KW9wWVtW949c919M9MWVbeY9TW79O9V9Wt9F9KW9J9V9KW69U9KW949c919M9MWVbdE9TW79O9V9Wt9F9KW9J9V9KW69U9KW949tWG91W9U9JWbiL9TW79O9V9Wt9F9KW9J9V9KWS9P2tWV9p9JtblK9TW79O9V9Wt9F9KW9J9V9KWS9P2tWV9r919HtbvL9TW79O9V9Wt9F9KW9J9V9KWS9P2tWVT949WboY9TW79O9V9Wt9F9KW9J9V9KWS9P2tWVJ9V29VVbrl79IV9Rbwq;X8:kdbk:kYi5ud9:du8Jjjjjbcjq9Rgv8Kjjjjbc9:hodnalTmbcuhoaiRbbgrc;WeGc:Ge9hmbarcsGgwce0mbc9:hoalcufadcd4cbawEgDadfgrcKcaawEgqaraq0Egk6mbaicefhxcj;abad9Uc;WFbGcjdadca0EhmaialfgPar9Rgoadfhsavaoadz:jjjjbgzceVhHcbhOdndninaeaO9nmeaPax9RaD6mdamaeaO9RaOamfgoae6EgAcsfglc9WGhCaAcethXaxaDfhiaOaeaoaeao6E9RhQalcl4cifcd4hLazcjdfaAfhKcbhYabaOad2fg8AhEaHh3incbh5dnawTmbaxaYcd4fRbbh5kcbh8Eazcjdfhqinaih8Fdndndndna5a8Ecet4ciGgoc9:fPdebdkaPa8F9RaA6mrazcjdfa8EaA2fa8FaAz:jjjjb8Aa8FaAfhixdkazcjdfa8EaA2fcbaAz:kjjjb8Aa8FhixekaPa8F9RaL6mva8FaLfhidnaCTmbaPai9RcK6mbaocdtc:q:G:cjbfcj:G:cjbawEhaczhrcbhlinargoc9Wfghaqfhrdndndndndndnaaa8Fahco4fRbbalcoG4ciGcdtfydbPDbedvivvvlvkar9cb83bwar9cb83bbxlkarcbaiRbdai8Xbb9c:c:qj:bw9:9c:q;c1:I1e:d9c:b:c:e1z9:gg9cjjjjjz:dg8J9qE86bbaqaofgrcGfcbaicdfa8J9c8N1:NfghRbbag9cjjjjjw:dg8J9qE86bbarcVfcbaha8J9c8M1:NfghRbbag9cjjjjjl:dg8J9qE86bbarc7fcbaha8J9c8L1:NfghRbbag9cjjjjjd:dg8J9qE86bbarctfcbaha8J9c8K1:NfghRbbag9cjjjjje:dg8J9qE86bbarc91fcbaha8J9c8J1:NfghRbbag9cjjjj;ab:dg8J9qE86bbarc4fcbaha8J9cg1:NfghRbbag9cjjjja:dg8J9qE86bbarc93fcbaha8J9ch1:NfghRbbag9cjjjjz:dgg9qE86bbarc94fcbahag9ca1:NfghRbbai8Xbe9c:c:qj:bw9:9c:q;c1:I1e:d9c:b:c:e1z9:gg9cjjjjjz:dg8J9qE86bbarc95fcbaha8J9c8N1:NfgiRbbag9cjjjjjw:dg8J9qE86bbarc96fcbaia8J9c8M1:NfgiRbbag9cjjjjjl:dg8J9qE86bbarc97fcbaia8J9c8L1:NfgiRbbag9cjjjjjd:dg8J9qE86bbarc98fcbaia8J9c8K1:NfgiRbbag9cjjjjje:dg8J9qE86bbarc99fcbaia8J9c8J1:NfgiRbbag9cjjjj;ab:dg8J9qE86bbarc9:fcbaia8J9cg1:NfgiRbbag9cjjjja:dg8J9qE86bbarcufcbaia8J9ch1:NfgiRbbag9cjjjjz:dgg9qE86bbaiag9ca1:NfhixikaraiRblaiRbbghco4g8Ka8KciSg8KE86bbaqaofgrcGfaiclfa8Kfg8KRbbahcl4ciGg8La8LciSg8LE86bbarcVfa8Ka8Lfg8KRbbahcd4ciGg8La8LciSg8LE86bbarc7fa8Ka8Lfg8KRbbahciGghahciSghE86bbarctfa8Kahfg8KRbbaiRbeghco4g8La8LciSg8LE86bbarc91fa8Ka8Lfg8KRbbahcl4ciGg8La8LciSg8LE86bbarc4fa8Ka8Lfg8KRbbahcd4ciGg8La8LciSg8LE86bbarc93fa8Ka8Lfg8KRbbahciGghahciSghE86bbarc94fa8Kahfg8KRbbaiRbdghco4g8La8LciSg8LE86bbarc95fa8Ka8Lfg8KRbbahcl4ciGg8La8LciSg8LE86bbarc96fa8Ka8Lfg8KRbbahcd4ciGg8La8LciSg8LE86bbarc97fa8Ka8Lfg8KRbbahciGghahciSghE86bbarc98fa8KahfghRbbaiRbigico4g8Ka8KciSg8KE86bbarc99faha8KfghRbbaicl4ciGg8Ka8KciSg8KE86bbarc9:faha8KfghRbbaicd4ciGg8Ka8KciSg8KE86bbarcufaha8KfgrRbbaiciGgiaiciSgiE86bbaraifhixdkaraiRbwaiRbbghcl4g8Ka8KcsSg8KE86bbaqaofgrcGfaicwfa8Kfg8KRbbahcsGghahcsSghE86bbarcVfa8KahfghRbbaiRbeg8Kcl4g8La8LcsSg8LE86bbarc7faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarctfaha8KfghRbbaiRbdg8Kcl4g8La8LcsSg8LE86bbarc91faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc4faha8KfghRbbaiRbig8Kcl4g8La8LcsSg8LE86bbarc93faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc94faha8KfghRbbaiRblg8Kcl4g8La8LcsSg8LE86bbarc95faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc96faha8KfghRbbaiRbvg8Kcl4g8La8LcsSg8LE86bbarc97faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc98faha8KfghRbbaiRbog8Kcl4g8La8LcsSg8LE86bbarc99faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc9:faha8KfghRbbaiRbrgicl4g8Ka8KcsSg8KE86bbarcufaha8KfgrRbbaicsGgiaicsSgiE86bbaraifhixekarai8Pbw83bwarai8Pbb83bbaiczfhikdnaoaC9pmbalcdfhlaoczfhraPai9RcL0mekkaoaC6moaimexokaCmva8FTmvkaqaAfhqa8Ecefg8Ecl9hmbkdndndndnawTmbasaYcd4fRbbgociGPlbedrbkaATmdazaYfh8Fazcjdfhhcbh8EaEhaina8FRbbhraahocbhlinaoahalfRbbgqce4cbaqceG9R7arfgr86bbaoadfhoaAalcefgl9hmbkaacefhaa8Fcefh8FahaAfhha8Ecefg8Ecl9hmbxikkaATmeazaYfhaazcjdfhhcbhoceh8EaKh8FinaEaofhlaa8Vbbhrcbhoinala8FaofRbbcwtahaofRbbgqVc;:FiGce4cbaqceG9R7arfgr87bbaladfhlaQaocefgofmbka8FaXfh8FcdhoaacdfhaahaXfhha8EceGhlcbh8EalmbxdkkaATmbaocl4h8EazaYfRbbhqcwhoa3hlinalRbbaotaqVhqalcefhlaocwfgoca9hmbkcbhhaEh8FaKhainazcjdfahfRbbhrcwhoaahlinalRbbaotarVhralaAfhlaocwfgoca9hmbkara8E94aq7hqcbhoa8Fhlinalaqao486bbalcefhlaocwfgoca9hmbka8Fadfh8FaacefhaahcefghaA9hmbkkaEclfhEa3clfh3aYclfgYad6mbkaza8AaAcufad2fadz:jjjjb8AaAaOfhOaihxaimbkc9:hoxdkcbc99aPax9RakSEhoxekc9:hokavcjqf8Kjjjjbaok:bsesu8Jjjjjbc;ae9Rgv8Kjjjjbc9:hodnalaeci9UgrcHf6mbcuhoaiRbbgwc;WeGc;Ge9hmbawcsGgwce0mbavc;abfcFecjez:kjjjb8Aav9cu83iUav9cu83i8Wav9cu83iyav9cu83iaav9cu83iKav9cu83izav9cu83iwav9cu83ibaialfc9WfhDaicefgiarfhqdndnaeci9pmbaqhexekcmcsawceSEhkcbhxcbhmaqhecbhlcbhoindndnaiRbbgrc;Ve0mbavc;abfaoarcu7gPcl4fcsGcitfgwydlhsawydbhzdndnarcsGgwak9pmbavalaPfcsGcdtfydbaxawEhraxawTgHfhxxekdnaeaD9nmbc9:hoxokdndnawcsSmbcehHamawcetfcWfhrxekaecefhrae8SbbgwcFeGhPdndnawcu9mmbarhexekaecvfheaPcFbGhPcrhwdninar8SbbgHcFbGawtaPVhPaHcu9kmearcefhrawcrfgwc8J9hmbxdkkarcefhekcehHaPce4cbaPceG9R7amfhrkarhmkavc;abfaocitfgwarBdbawasBdlavalcdtfarBdbavc;abfaocefcsGcitfgwazBdbawarBdlaocdfhoaHalfhldnadcd9hmbabar87elabas87edabaz87ebabcofhbxdkabarBdwabasBdlabazBdbabcxfhbxekdnarcpe0mbavalaDarcsGfRbbgwcl4gP9RcsGcdtfydbaxcefgsaPEhravalaw9RcsGcdtfydbasaPTgzfgsawcsGgPEhwaPThPdndnadcd9hmbabaw87elabar87edabax87ebcohHxekabawBdwabarBdlabaxBdbcxhHkavalcdtfaxBdbavc;abfaocitfgOarBdbaOaxBdlavalcefglcsGcdtfarBdbavc;abfaocefcsGcitfgOawBdbaOarBdlavalazfglcsGcdtfawBdbavc;abfaocdfcsGcitfgraxBdbarawBdlaocifhoabaHfhbalaPfhlasaPfhxxekdnaeaD9nmbc9:hoxlkaxcbaeRbbgwEgHarc;:eSgrfhsawcsGhOdndnawcl4gAmbascefhzxekashzavalaA9RcsGcdtfydbhskdndnaOmbazcefhxxekazhxavalaw9RcsGcdtfydbhzkdndnarTmbaecefhrxekaecdfhrae8SbegPcFeGhwdnaPcu9kmbaecofhHawcFbGhwcrhedninar8SbbgPcFbGaetawVhwaPcu9kmearcefhraecrfgec8J9hmbkaHhrxekarcefhrkawce4cbawceG9R7amfgmhHkdndnaAcsSmbarhwxekarcefhwar8SbbgecFeGhPdnaecu9kmbarcvfhsaPcFbGhPcrhedninaw8SbbgrcFbGaetaPVhParcu9kmeawcefhwaecrfgec8J9hmbkashwxekawcefhwkaPce4cbaPceG9R7amfgmhskdndnaOcsSmbawhexekawcefheaw8SbbgrcFeGhPdnarcu9kmbawcvfhzaPcFbGhPcrhrdninae8SbbgwcFbGartaPVhPawcu9kmeaecefhearcrfgrc8J9hmbkazhexekaecefhekaPce4cbaPceG9R7amfgmhzkdndnadcd9hmbabaz87elabas87edabaH87ebcohrxekabazBdwabasBdlabaHBdbcxhrkavc;abfaocitfgwasBdbawaHBdlavalcdtfaHBdbavc;abfaocefcsGcitfgwazBdbawasBdlavalcefglcsGcdtfasBdbavc;abfaocdfcsGcitfgwaHBdbawazBdlavalaATaAcsSVfglcsGcdtfazBdbalaOTaOcsSVfhlaocifhoabarfhbkaocsGhoalcsGhlaicefgiaq6mbkkcbc99aeaDSEhokavc;aef8Kjjjjbaok:clevu8Jjjjjbcz9Rhvdnalaecvf9pmbc9:skdnaiRbbc;:eGc;qeSmbcuskav9cb83iwaicefhoaialfc98fhrdnaeTmbdnadcdSmbcbhwindnaoar6mbc9:skaocefhlao8SbbgicFeGhddndnaicu9mmbalhoxekaocvfhoadcFbGhdcrhidninal8SbbgDcFbGaitadVhdaDcu9kmealcefhlaicrfgic8J9hmbxdkkalcefhokabawcdtfadc8Etc8F91adcd47avcwfadceGcdtVglydbfgiBdbalaiBdbawcefgwae9hmbxdkkcbhwindnaoar6mbc9:skaocefhlao8SbbgicFeGhddndnaicu9mmbalhoxekaocvfhoadcFbGhdcrhidninal8SbbgDcFbGaitadVhdaDcu9kmealcefhlaicrfgic8J9hmbxdkkalcefhokabawcetfadc8Etc8F91adcd47avcwfadceGcdtVglydbfgi87ebalaiBdbawcefgwae9hmbkkcbc99aoarSEk:Lvoeue99dud99eud99dndnadcl9hmbaeTmeindndnabcdfgd8Sbb:Yab8Sbbgi:Ygl:l:tabcefgv8Sbbgo:Ygr:l:tgwJbb;:9cawawNJbbbbawawJbbbb9GgDEgq:mgkaqaicb9iEalMgwawNakaqaocb9iEarMgqaqNMM:r:vglNJbbbZJbbb:;aDEMgr:lJbbb9p9DTmbar:Ohixekcjjjj94hikadai86bbdndnaqalNJbbbZJbbb:;aqJbbbb9GEMgq:lJbbb9p9DTmbaq:Ohdxekcjjjj94hdkavad86bbdndnawalNJbbbZJbbb:;awJbbbb9GEMgw:lJbbb9p9DTmbaw:Ohdxekcjjjj94hdkabad86bbabclfhbaecufgembxdkkaeTmbindndnabclfgd8Ueb:Yab8Uebgi:Ygl:l:tabcdfgv8Uebgo:Ygr:l:tgwJb;:FSawawNJbbbbawawJbbbb9GgDEgq:mgkaqaicb9iEalMgwawNakaqaocb9iEarMgqaqNMM:r:vglNJbbbZJbbb:;aDEMgr:lJbbb9p9DTmbar:Ohixekcjjjj94hikadai87ebdndnaqalNJbbbZJbbb:;aqJbbbb9GEMgq:lJbbb9p9DTmbaq:Ohdxekcjjjj94hdkavad87ebdndnawalNJbbbZJbbb:;awJbbbb9GEMgw:lJbbb9p9DTmbaw:Ohdxekcjjjj94hdkabad87ebabcwfhbaecufgembkkk:4ioiue99dud99dud99dnaeTmbcbhiabhlindndnal8Uebgv:YgoJ:ji:1Salcof8UebgrciVgw:Y:vgDNJbbbZJbbb:;avcu9kEMgq:lJbbb9p9DTmbaq:Ohkxekcjjjj94hkkalclf8Uebhvalcdf8UebhxalarcefciGcetfak87ebdndnax:YgqaDNJbbbZJbbb:;axcu9kEMgm:lJbbb9p9DTmbam:Ohxxekcjjjj94hxkabaiarciGgkfcd7cetfax87ebdndnav:YgmaDNJbbbZJbbb:;avcu9kEMgP:lJbbb9p9DTmbaP:Ohvxekcjjjj94hvkalarcufciGcetfav87ebdndnawaw2:ZgPaPMaoaoN:taqaqN:tamamN:tgoJbbbbaoJbbbb9GE:raDNJbbbZMgD:lJbbb9p9DTmbaD:Ohrxekcjjjj94hrkalakcetfar87ebalcwfhlaiclfhiaecufgembkkk9mbdnadcd4ae2gdTmbinababydbgecwtcw91:Yaece91cjjj98Gcjjj;8if::NUdbabclfhbadcufgdmbkkk:Tvirud99eudndnadcl9hmbaeTmeindndnabRbbgiabcefgl8Sbbgvabcdfgo8Sbbgrf9R:YJbbuJabcifgwRbbgdce4adVgDcd4aDVgDcl4aDVgD:Z:vgqNJbbbZMgk:lJbbb9p9DTmbak:Ohxxekcjjjj94hxkaoax86bbdndnaraif:YaqNJbbbZMgk:lJbbb9p9DTmbak:Ohoxekcjjjj94hokalao86bbdndnavaifar9R:YaqNJbbbZMgk:lJbbb9p9DTmbak:Ohixekcjjjj94hikabai86bbdndnaDadcetGadceGV:ZaqNJbbbZMgq:lJbbb9p9DTmbaq:Ohdxekcjjjj94hdkawad86bbabclfhbaecufgembxdkkaeTmbindndnab8Vebgiabcdfgl8Uebgvabclfgo8Uebgrf9R:YJbFu9habcofgw8Vebgdce4adVgDcd4aDVgDcl4aDVgDcw4aDVgD:Z:vgqNJbbbZMgk:lJbbb9p9DTmbak:Ohxxekcjjjj94hxkaoax87ebdndnaraif:YaqNJbbbZMgk:lJbbb9p9DTmbak:Ohoxekcjjjj94hokalao87ebdndnavaifar9R:YaqNJbbbZMgk:lJbbb9p9DTmbak:Ohixekcjjjj94hikabai87ebdndnaDadcetGadceGV:ZaqNJbbbZMgq:lJbbb9p9DTmbaq:Ohdxekcjjjj94hdkawad87ebabcwfhbaecufgembkkk9teiucbcbyd:K:G:cjbgeabcifc98GfgbBd:K:G:cjbdndnabZbcztgd9nmbcuhiabad9RcFFifcz4nbcuSmekaehikaik;LeeeudndnaeabVciGTmbabhixekdndnadcz9pmbabhixekabhiinaiaeydbBdbaiclfaeclfydbBdbaicwfaecwfydbBdbaicxfaecxfydbBdbaeczfheaiczfhiadc9Wfgdcs0mbkkadcl6mbinaiaeydbBdbaeclfheaiclfhiadc98fgdci0mbkkdnadTmbinaiaeRbb86bbaicefhiaecefheadcufgdmbkkabk;aeedudndnabciGTmbabhixekaecFeGc:b:c:ew2hldndnadcz9pmbabhixekabhiinaialBdbaicxfalBdbaicwfalBdbaiclfalBdbaiczfhiadc9Wfgdcs0mbkkadcl6mbinaialBdbaiclfhiadc98fgdci0mbkkdnadTmbinaiae86bbaicefhiadcufgdmbkkabkk83dbcj:Gdk8Kbbbbdbbblbbbwbbbbbbbebbbdbbblbbbwbbbbc:K:Gdkl8W:qbb",e="b9H79TebbbeKl9Gbb9Gvuuuuueu9Giuuub9Geueuixkbbebeeddddilve9Weeeviebeoweuecj:Gdkr;Neqo9TW9T9VV95dbH9F9F939H79T9F9J9H229F9Jt9VV7bb8A9TW79O9V9Wt9F9KW9J9V9KW9wWVtW949c919M9MWVbdY9TW79O9V9Wt9F9KW9J9V9KW69U9KW949c919M9MWVblE9TW79O9V9Wt9F9KW9J9V9KW69U9KW949tWG91W9U9JWbvL9TW79O9V9Wt9F9KW9J9V9KWS9P2tWV9p9JtboK9TW79O9V9Wt9F9KW9J9V9KWS9P2tWV9r919HtbrL9TW79O9V9Wt9F9KW9J9V9KWS9P2tWVT949WbwY9TW79O9V9Wt9F9KW9J9V9KWS9P2tWVJ9V29VVbDl79IV9Rbqq:I9Dklbzik94evu8Jjjjjbcz9Rhbcbheincbhdcbhiinabcwfadfaicjuaead4ceGglE86bbaialfhiadcefgdcw9hmbkaeai86b:q:W:cjbaecitab8Piw83i:q:G:cjbaecefgecjd9hmbkk:SBlEud97dur978Jjjjjbcj;kb9Rgv8Kjjjjbc9:hodnalTmbcuhoaiRbbgrc;WeGc:Ge9hmbarcsGgwce0mbc9:hoalcufadcd4cbawEgDadfgrcKcaawEgqaraq0Egk6mbaialfgxar9RhodnadTgmmbavaoad;8qbbkaicefhPcj;abad9Uc;WFbGcjdadca0EhsdndndnadTmbaoadfhzcbhHinaeaH9nmdaxaP9RaD6miabaHad2fgOavcjdfasaeaH9RaHasfae6EgAaAcsfgoc9WGgCSEhXaPaDfhQaocl4cifcd4hLavcj;cbfaCcetfhKavcj;cbfaCci2fhYavcj;cbfaCfh8AcbhEaoc;ab6h3incbh5dnawTmbaPaEcd4fRbbh5kcbh8Eavcj;cbfh8Findndndndna5a8Ecet4ciGgoc9:fPdebdkaxaQ9RaC6mwdnaCTmbavcj;cbfa8EaC2faQaC;8qbbkaQaAfhQxdkaCTmeavcj;cbfa8EaC2fcbaC;8kbxekaxaQ9RaL6moaoclVcbawEhraQaLfhocbhidna3mbaxao9Rc;Gb6mbcbhlina8FalfhidndndndndndnaQalco4fRbbgqciGarfPDbedibledibkaipxbbbbbbbbbbbbbbbbpklbxlkaiaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaoclffa8JRb:q:W:cjbfhoxikaiaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaocwffa8JRb:q:W:cjbfhoxdkaiaopbbbpklbaoczfhoxekaiaopbbdaoRbbggcitpbi:q:G:cjbagRb:q:W:cjbggpsaoRbeg8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpklbagaocdffa8JRb:q:W:cjbfhokdndndndndndnaqcd4ciGarfPDbedibledibkaiczfpxbbbbbbbbbbbbbbbbpklbxlkaiczfaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaoclffa8JRb:q:W:cjbfhoxikaiczfaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaocwffa8JRb:q:W:cjbfhoxdkaiczfaopbbbpklbaoczfhoxekaiczfaopbbdaoRbbggcitpbi:q:G:cjbagRb:q:W:cjbggpsaoRbeg8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpklbagaocdffa8JRb:q:W:cjbfhokdndndndndndnaqcl4ciGarfPDbedibledibkaicafpxbbbbbbbbbbbbbbbbpklbxlkaicafaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaoclffa8JRb:q:W:cjbfhoxikaicafaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaocwffa8JRb:q:W:cjbfhoxdkaicafaopbbbpklbaoczfhoxekaicafaopbbdaoRbbggcitpbi:q:G:cjbagRb:q:W:cjbggpsaoRbeg8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpklbagaocdffa8JRb:q:W:cjbfhokdndndndndndnaqco4arfPDbedibledibkaic8Wfpxbbbbbbbbbbbbbbbbpklbxlkaic8Wfaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Ngicitpbi:q:G:cjbaiRb:q:W:cjbgipsaap5e9cjF;8;4;W;G;ab9:9cU1:Ngqcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbaiaoclffaqRb:q:W:cjbfhoxikaic8Wfaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Ngicitpbi:q:G:cjbaiRb:q:W:cjbgipsaap5e9cjF;8;4;W;G;ab9:9cU1:Ngqcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbaiaocwffaqRb:q:W:cjbfhoxdkaic8Wfaopbbbpklbaoczfhoxekaic8WfaopbbdaoRbbgicitpbi:q:G:cjbaiRb:q:W:cjbgipsaoRbegqcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpklbaiaocdffaqRb:q:W:cjbfhokalc;abfhialcjefaC0meaihlaxao9Rc;Fb0mbkkdnaiaC9pmbaici4hlinaxao9RcK6mwa8FaifhqdndndndndndnaQaico4fRbbalcoG4ciGarfPDbedibledibkaqpxbbbbbbbbbbbbbbbbpkbbxlkaqaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spkbbagaoclffa8JRb:q:W:cjbfhoxikaqaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spkbbagaocwffa8JRb:q:W:cjbfhoxdkaqaopbbbpkbbaoczfhoxekaqaopbbdaoRbbggcitpbi:q:G:cjbagRb:q:W:cjbggpsaoRbeg8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpkbbagaocdffa8JRb:q:W:cjbfhokalcdfhlaiczfgiaC6mbkkaohQaoTmoka8FaCfh8Fa8Ecefg8Ecl9hmbkdndndndnawTmbazaEcd4fRbbglciGPlbedwbkaCTmdaXaEfhlavaEfpbdbh8Kcbhoinalavcj;cbfaofpblbg8La8Aaofpblbg8MpmbzeHdOiAlCvXoQrLg8NaKaofpblbgyaYaofpblbg8PpmbzeHdOiAlCvXoQrLgIpmbezHdiOAlvCXorQLgacep9Taapxeeeeeeeeeeeeeeeeghp9op9Hp9rgaa8Kp9Ug8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp9Ug8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp9Ug8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp9Ug8Kp9Abbbaladfgla8Ka8NaIpmwDKYqk8AExm35Ps8E8Fgacep9Taaahp9op9Hp9rgap9Ug8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp9Ug8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp9Ug8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp9Ug8Kp9Abbbaladfgla8Ka8La8MpmwKDYq8AkEx3m5P8Es8Fg8Laya8PpmwKDYq8AkEx3m5P8Es8Fg8MpmbezHdiOAlvCXorQLgacep9Taaahp9op9Hp9rgap9Ug8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp9Ug8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp9Ug8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp9Ug8Kp9Abbbaladfgla8Ka8La8MpmwDKYqk8AExm35Ps8E8Fgacep9Taaahp9op9Hp9rgap9Ughp9Abbbaladfglahaaaapmlvorlvorlvorlvorp9Ughp9AbbbaladfglahaaaapmwDqkwDqkwDqkwDqkp9Ughp9AbbbaladfglahaaaapmxmPsxmPsxmPsxmPsp9Ug8Kp9AbbbaladfhlaoczfgoaC6mbxikkaCTmeaXaEfhlavaEfpbdbh8Kcbhoinalavcj;cbfaofpblbg8La8Aaofpblbg8MpmbzeHdOiAlCvXoQrLg8NaKaofpblbgyaYaofpblbg8PpmbzeHdOiAlCvXoQrLgIpmbezHdiOAlvCXorQLgacep:neaapxebebebebebebebebghp9op:bep9rgaa8Kp:oeg8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp:oeg8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp:oeg8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp:oeg8Kp9Abbbaladfgla8Ka8NaIpmwDKYqk8AExm35Ps8E8Fgacep:neaaahp9op:bep9rgap:oeg8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp:oeg8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp:oeg8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp:oeg8Kp9Abbbaladfgla8Ka8La8MpmwKDYq8AkEx3m5P8Es8Fg8Laya8PpmwKDYq8AkEx3m5P8Es8Fg8MpmbezHdiOAlvCXorQLgacep:neaaahp9op:bep9rgap:oeg8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp:oeg8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp:oeg8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp:oeg8Kp9Abbbaladfgla8Ka8La8MpmwDKYqk8AExm35Ps8E8Fgacep:neaaahp9op:bep9rgap:oeghp9Abbbaladfglahaaaapmlvorlvorlvorlvorp:oeghp9AbbbaladfglahaaaapmwDqkwDqkwDqkwDqkp:oeghp9AbbbaladfglahaaaapmxmPsxmPsxmPsxmPsp:oeg8Kp9AbbbaladfhlaoczfgoaC6mbxdkkaCTmbaXaEfhrcbhocbalcl4gl9Rc8FGhiavaEfpbdbhhinaravcj;cbfaofpblbg8Ka8Aaofpblbg8LpmbzeHdOiAlCvXoQrLg8MaKaofpblbg8NaYaofpblbgypmbzeHdOiAlCvXoQrLg8PpmbezHdiOAlvCXorQLgaaip:Reaaalp:Tep9qgaahp9rghp9Abbbaradfgrahaaaapmlvorlvorlvorlvorp9rghp9AbbbaradfgrahaaaapmwDqkwDqkwDqkwDqkp9rghp9AbbbaradfgrahaaaapmxmPsxmPsxmPsxmPsp9rghp9Abbbaradfgraha8Ma8PpmwDKYqk8AExm35Ps8E8Fgaaip:Reaaalp:Tep9qgap9rghp9Abbbaradfgrahaaaapmlvorlvorlvorlvorp9rghp9AbbbaradfgrahaaaapmwDqkwDqkwDqkwDqkp9rghp9AbbbaradfgrahaaaapmxmPsxmPsxmPsxmPsp9rghp9Abbbaradfgraha8Ka8LpmwKDYq8AkEx3m5P8Es8Fg8Ka8NaypmwKDYq8AkEx3m5P8Es8Fg8LpmbezHdiOAlvCXorQLgaaip:Reaaalp:Tep9qgap9rghp9Abbbaradfgrahaaaapmlvorlvorlvorlvorp9rghp9AbbbaradfgrahaaaapmwDqkwDqkwDqkwDqkp9rghp9AbbbaradfgrahaaaapmxmPsxmPsxmPsxmPsp9rghp9Abbbaradfgraha8Ka8LpmwDKYqk8AExm35Ps8E8Fgaaip:Reaaalp:Tep9qgap9rghp9Abbbaradfgrahaaaapmlvorlvorlvorlvorp9rghp9AbbbaradfgrahaaaapmwDqkwDqkwDqkwDqkp9rghp9AbbbaradfgrahaaaapmxmPsxmPsxmPsxmPsp9rghp9AbbbaradfhraoczfgoaC6mbkkaEclfgEad6mbkdnaXavcjdf9hmbaAad2goTmbaOavcjdfao;8qbbkdnammbavaXaAcufad2fad;8qbbkaAaHfhHc9:hoaQhPaQmbxlkkaeTmbaDalfhrcbhocuhlinaralaD9RglfaD6mdasaeao9Raoasfae6Eaofgoae6mbkaial9RhPkcbc99axaP9RakSEhoxekc9:hokavcj;kbf8Kjjjjbaokwbz:bjjjbkpPesu8Jjjjjbc;ae9Rgv8Kjjjjbc9:hodnalaeci9UgrcHf6mbcuhoaiRbbgwc;WeGc;Ge9hmbawcsGgwce0mbavc;abfcFecje;8kbav9cu83iUav9cu83i8Wav9cu83iyav9cu83iaav9cu83iKav9cu83izav9cu83iwav9cu83ibaialfc9WfhDaicefgiarfhqdndnaeci9pmbaqhexekcmcsawceSEhkcbhxcbhmaqhecbhlcbhoindndnaiRbbgrc;Ve0mbavc;abfaoarcu7gPcl4fcsGcitfgwydlhsawydbhzdndnarcsGgwak9pmbavalaPfcsGcdtfydbaxawEhraxawTgHfhxxekdnaeaD9nmbc9:hoxokdndnawcsSmbcehHamawcetfcWfhrxekaecefhrae8SbbgwcFeGhPdndnawcu9mmbarhexekaecvfheaPcFbGhPcrhwdninar8SbbgHcFbGawtaPVhPaHcu9kmearcefhrawcrfgwc8J9hmbxdkkarcefhekcehHaPce4cbaPceG9R7amfhrkarhmkavc;abfaocitfgwarBdbawasBdlavalcdtfarBdbavc;abfaocefcsGcitfgwazBdbawarBdlaocdfhoaHalfhldnadcd9hmbabar87elabas87edabaz87ebabcofhbxdkabarBdwabasBdlabazBdbabcxfhbxekdnarcpe0mbavalaDarcsGfRbbgwcl4gP9RcsGcdtfydbaxcefgsaPEhravalaw9RcsGcdtfydbasaPTgzfgsawcsGgPEhwaPThPdndnadcd9hmbabaw87elabar87edabax87ebcohHxekabawBdwabarBdlabaxBdbcxhHkavalcdtfaxBdbavc;abfaocitfgOarBdbaOaxBdlavalcefglcsGcdtfarBdbavc;abfaocefcsGcitfgOawBdbaOarBdlavalazfglcsGcdtfawBdbavc;abfaocdfcsGcitfgraxBdbarawBdlaocifhoabaHfhbalaPfhlasaPfhxxekdnaeaD9nmbc9:hoxlkaxcbaeRbbgwEgHarc;:eSgrfhsawcsGhOdndnawcl4gAmbascefhzxekashzavalaA9RcsGcdtfydbhskdndnaOmbazcefhxxekazhxavalaw9RcsGcdtfydbhzkdndnarTmbaecefhrxekaecdfhrae8SbegPcFeGhwdnaPcu9kmbaecofhHawcFbGhwcrhedninar8SbbgPcFbGaetawVhwaPcu9kmearcefhraecrfgec8J9hmbkaHhrxekarcefhrkawce4cbawceG9R7amfgmhHkdndnaAcsSmbarhwxekarcefhwar8SbbgecFeGhPdnaecu9kmbarcvfhsaPcFbGhPcrhedninaw8SbbgrcFbGaetaPVhParcu9kmeawcefhwaecrfgec8J9hmbkashwxekawcefhwkaPce4cbaPceG9R7amfgmhskdndnaOcsSmbawhexekawcefheaw8SbbgrcFeGhPdnarcu9kmbawcvfhzaPcFbGhPcrhrdninae8SbbgwcFbGartaPVhPawcu9kmeaecefhearcrfgrc8J9hmbkazhexekaecefhekaPce4cbaPceG9R7amfgmhzkdndnadcd9hmbabaz87elabas87edabaH87ebcohrxekabazBdwabasBdlabaHBdbcxhrkavc;abfaocitfgwasBdbawaHBdlavalcdtfaHBdbavc;abfaocefcsGcitfgwazBdbawasBdlavalcefglcsGcdtfasBdbavc;abfaocdfcsGcitfgwaHBdbawazBdlavalaATaAcsSVfglcsGcdtfazBdbalaOTaOcsSVfhlaocifhoabarfhbkaocsGhoalcsGhlaicefgiaq6mbkkcbc99aeaDSEhokavc;aef8Kjjjjbaok:clevu8Jjjjjbcz9Rhvdnalaecvf9pmbc9:skdnaiRbbc;:eGc;qeSmbcuskav9cb83iwaicefhoaialfc98fhrdnaeTmbdnadcdSmbcbhwindnaoar6mbc9:skaocefhlao8SbbgicFeGhddndnaicu9mmbalhoxekaocvfhoadcFbGhdcrhidninal8SbbgDcFbGaitadVhdaDcu9kmealcefhlaicrfgic8J9hmbxdkkalcefhokabawcdtfadc8Etc8F91adcd47avcwfadceGcdtVglydbfgiBdbalaiBdbawcefgwae9hmbxdkkcbhwindnaoar6mbc9:skaocefhlao8SbbgicFeGhddndnaicu9mmbalhoxekaocvfhoadcFbGhdcrhidninal8SbbgDcFbGaitadVhdaDcu9kmealcefhlaicrfgic8J9hmbxdkkalcefhokabawcetfadc8Etc8F91adcd47avcwfadceGcdtVglydbfgi87ebalaiBdbawcefgwae9hmbkkcbc99aoarSEk;Toio97eue97aec98Ghedndnadcl9hmbaeTmecbhdinababpbbbgicKp:RecKp:Sep;6eglaicwp:RecKp:Sep;6ealp;Geaiczp:RecKp:Sep;6egvp;Gep;Kep;Legopxbbbbbbbbbbbbbbbbp:2egralpxbbbjbbbjbbbjbbbjgwp9op9rp;Keglpxbb;:9cbb;:9cbb;:9cbb;:9calalp;Meaoaop;Meavaravawp9op9rp;Keglalp;Mep;Kep;Kep;Jep;Negvp;Mepxbbn0bbn0bbn0bbn0grp;KepxFbbbFbbbFbbbFbbbp9oaipxbbbFbbbFbbbFbbbFp9op9qalavp;Mearp;Kecwp:RepxbFbbbFbbbFbbbFbbp9op9qaoavp;Mearp;Keczp:RepxbbFbbbFbbbFbbbFbp9op9qpkbbabczfhbadclfgdae6mbxdkkaeTmbcbhdinabczfgDaDpbbbgipxbbbbbbFFbbbbbbFFgwp9oabpbbbgoaipmbediwDqkzHOAKY8AEgvczp:Reczp:Sep;6eglaoaipmlvorxmPsCXQL358E8FpxFubbFubbFubbFubbp9op;6eavczp:Sep;6egvp;Gealp;Gep;Kep;Legipxbbbbbbbbbbbbbbbbp:2egralpxbbbjbbbjbbbjbbbjgqp9op9rp;Keglpxb;:FSb;:FSb;:FSb;:FSalalp;Meaiaip;Meavaravaqp9op9rp;Keglalp;Mep;Kep;Kep;Jep;Negvp;Mepxbbn0bbn0bbn0bbn0grp;KepxFFbbFFbbFFbbFFbbp9oaiavp;Mearp;Keczp:Rep9qgialavp;Mearp;KepxFFbbFFbbFFbbFFbbp9oglpmwDKYqk8AExm35Ps8E8Fp9qpkbbabaoawp9oaialpmbezHdiOAlvCXorQLp9qpkbbabcafhbadclfgdae6mbkkk;2ileue97euo97dnaec98GgiTmbcbheinabcKfpx:ji:1S:ji:1S:ji:1S:ji:1SabpbbbglabczfgvpbbbgopmlvorxmPsCXQL358E8Fgrczp:Segwpxibbbibbbibbbibbbp9qp;6egDp;NegqaDaDp;MegDaDp;KealaopmbediwDqkzHOAKY8AEgDczp:Reczp:Sep;6eglalp;MeaDczp:Sep;6egoaop;Mearczp:Reczp:Sep;6egrarp;Mep;Kep;Kep;Lepxbbbbbbbbbbbbbbbbp:4ep;Jep;Mepxbbn0bbn0bbn0bbn0gDp;KepxFFbbFFbbFFbbFFbbgkp9oaqaop;MeaDp;Keczp:Rep9qgoaqalp;MeaDp;Keakp9oaqarp;MeaDp;Keczp:Rep9qgDpmwDKYqk8AExm35Ps8E8Fglp5eawclp:RegqpEi:T:j83ibavalp5baqpEd:T:j83ibabcwfaoaDpmbezHdiOAlvCXorQLgDp5eaqpEe:T:j83ibabaDp5baqpEb:T:j83ibabcafhbaeclfgeai6mbkkkuee97dnadcd4ae2c98GgeTmbcbhdinababpbbbgicwp:Recwp:Sep;6eaicep:SepxbbjFbbjFbbjFbbjFp9opxbbjZbbjZbbjZbbjZp:Uep;Mepkbbabczfhbadclfgdae6mbkkk:Sodw97euaec98Ghedndnadcl9hmbaeTmecbhdinabpxbbuJbbuJbbuJbbuJabpbbbgicKp:TeglaicYp:Tep9qgvcdp:Teavp9qgvclp:Teavp9qgop;6ep;Negvaicwp:RecKp:SegraipxFbbbFbbbFbbbFbbbgwp9ogDp:Uep;6ep;Mepxbbn0bbn0bbn0bbn0gqp;Kecwp:RepxbFbbbFbbbFbbbFbbp9oavaDarp:Xeaiczp:RecKp:Segip:Uep;6ep;Meaqp;Keawp9op9qavaDaraip:Uep:Xep;6ep;Meaqp;Keczp:RepxbbFbbbFbbbFbbbFbp9op9qavaoalcep:Rep9oalpxebbbebbbebbbebbbp9op9qp;6ep;Meaqp;KecKp:Rep9qpkbbabczfhbadclfgdae6mbxdkkaeTmbcbhdinabczfgkpxbFu9hbFu9hbFu9hbFu9habpbbbglakpbbbgrpmlvorxmPsCXQL358E8Fgvczp:TegqavcHp:Tep9qgicdp:Teaip9qgiclp:Teaip9qgicwp:Teaip9qgop;6ep;NegialarpmbediwDqkzHOAKY8AEgDpxFFbbFFbbFFbbFFbbglp9ograDczp:Segwp:Ueavczp:Reczp:SegDp:Xep;6ep;Mepxbbn0bbn0bbn0bbn0gvp;Kealp9oaiarawaDp:Uep:Xep;6ep;Meavp;Keczp:Rep9qgwaiaoaqcep:Rep9oaqpxebbbebbbebbbebbbp9op9qp;6ep;Meavp;Keczp:ReaiaDarp:Uep;6ep;Meavp;Kealp9op9qgipmwDKYqk8AExm35Ps8E8FpkbbabawaipmbezHdiOAlvCXorQLpkbbabcafhbadclfgdae6mbkkk9teiucbcbydj:G:cjbgeabcifc98GfgbBdj:G:cjbdndnabZbcztgd9nmbcuhiabad9RcFFifcz4nbcuSmekaehikaikkxebcj:Gdklz:zbb",t=new Uint8Array([0,97,115,109,1,0,0,0,1,4,1,96,0,0,3,3,2,0,0,5,3,1,0,1,12,1,0,10,22,2,12,0,65,0,65,0,65,0,252,10,0,0,11,7,0,65,0,253,15,26,11]),i=new Uint8Array([32,0,65,2,1,106,34,33,3,128,11,4,13,64,6,253,10,7,15,116,127,5,8,12,40,16,19,54,20,9,27,255,113,17,42,67,24,23,146,148,18,14,22,45,70,69,56,114,101,21,25,63,75,136,108,28,118,29,73,115]);if(typeof WebAssembly!="object")return{supported:!1};var n=WebAssembly.validate(t)?o(e):o(a),r,s=WebAssembly.instantiate(n,{}).then(function(v){r=v.instance,r.exports.__wasm_call_ctors()});function o(v){for(var g=new Uint8Array(v.length),b=0;b<v.length;++b){var y=v.charCodeAt(b);g[b]=y>96?y-97:y>64?y-39:y+4}for(var w=0,b=0;b<v.length;++b)g[w++]=g[b]<60?i[g[b]]:(g[b]-60)*64+g[++b];return g.buffer.slice(0,w)}function l(v,g,b,y,w,T,I){var D=v.exports.sbrk,N=y+3&-4,F=D(N*w),H=D(T.length),V=new Uint8Array(v.exports.memory.buffer);V.set(T,H);var K=g(F,y,w,H,T.length);if(K==0&&I&&I(F,N,w),b.set(V.subarray(F,F+y*w)),D(F-D(0)),K!=0)throw new Error("Malformed buffer data: "+K)}var c={NONE:"",OCTAHEDRAL:"meshopt_decodeFilterOct",QUATERNION:"meshopt_decodeFilterQuat",EXPONENTIAL:"meshopt_decodeFilterExp",COLOR:"meshopt_decodeFilterColor"},h={ATTRIBUTES:"meshopt_decodeVertexBuffer",TRIANGLES:"meshopt_decodeIndexBuffer",INDICES:"meshopt_decodeIndexSequence"},u=[],d=0;function p(v){var g={object:new Worker(v),pending:0,requests:{}};return g.object.onmessage=function(b){var y=b.data;g.pending-=y.count,g.requests[y.id][y.action](y.value),delete g.requests[y.id]},g}function f(v){for(var g="self.ready = WebAssembly.instantiate(new Uint8Array(["+new Uint8Array(n)+"]), {}).then(function(result) { result.instance.exports.__wasm_call_ctors(); return result.instance; });self.onmessage = "+m.name+";"+l.toString()+m.toString(),b=new Blob([g],{type:"text/javascript"}),y=URL.createObjectURL(b),w=u.length;w<v;++w)u[w]=p(y);for(var w=v;w<u.length;++w)u[w].object.postMessage({});u.length=v,URL.revokeObjectURL(y)}function x(v,g,b,y,w){for(var T=u[0],I=1;I<u.length;++I)u[I].pending<T.pending&&(T=u[I]);return new Promise(function(D,N){var F=new Uint8Array(b),H=++d;T.pending+=v,T.requests[H]={resolve:D,reject:N},T.object.postMessage({id:H,count:v,size:g,source:F,mode:y,filter:w},[F.buffer])})}function m(v){var g=v.data;self.ready.then(function(b){if(!g.id)return self.close();try{var y=new Uint8Array(g.count*g.size);l(b,b.exports[g.mode],y,g.count,g.size,g.source,b.exports[g.filter]),self.postMessage({id:g.id,count:g.count,action:"resolve",value:y},[y.buffer])}catch(w){self.postMessage({id:g.id,count:g.count,action:"reject",value:w})}})}return{ready:s,supported:!0,useWorkers:function(v){f(v)},decodeVertexBuffer:function(v,g,b,y,w){l(r,r.exports.meshopt_decodeVertexBuffer,v,g,b,y,r.exports[c[w]])},decodeIndexBuffer:function(v,g,b,y){l(r,r.exports.meshopt_decodeIndexBuffer,v,g,b,y)},decodeIndexSequence:function(v,g,b,y){l(r,r.exports.meshopt_decodeIndexSequence,v,g,b,y)},decodeGltfBuffer:function(v,g,b,y,w,T){l(r,r.exports[h[w]],v,g,b,y,r.exports[c[T]])},decodeGltfBufferAsync:function(v,g,b,y,w){return u.length>0?x(v,g,b,h[y],c[w]):s.then(function(){var T=new Uint8Array(v*g);return l(r,r.exports[h[y]],T,v,g,b,r.exports[c[w]]),T})}}})();var Zu=.32,$u=[1.38,-1.32],Qu=.79,Lr=null,Ju=null;function Wc(a){return Ju||=(async()=>{let e;for(let o=0;!e;o++)try{let l=await fetch(a+"araba.bin");if(!l.ok)throw 0;e=await l.arrayBuffer()}catch{if(o>3)throw Ju=null,new Error("Araba açılamadı");await new Promise(c=>setTimeout(c,250))}await Pr.ready;let t=new DataView(e).getUint32(0,!0),i=JSON.parse(new TextDecoder().decode(new Uint8Array(e,4,t))),n=4+t,r=[{},{},{}],s=([o,l])=>new Uint8Array(e,n+o,l);for(let o of i.parca){let l=new Uint8Array(o.n*8),c=new Uint8Array(o.n*4),h=new Uint8Array(o.i*o.b);Pr.decodeVertexBuffer(l,o.n,8,s(o.v)),Pr.decodeVertexBuffer(c,o.n,4,s(o.nn)),Pr.decodeIndexBuffer(h,o.i,o.b,s(o.ix));let u=new Int16Array(l.buffer),d=new Float32Array(o.n*3),p=o.g[1]==="_",f=new at;for(let x=0;x<o.n;x++)d[x*3]=u[x*4]/32767*2.6-(p?Qu:0),d[x*3+1]=u[x*4+1]/32767*2.6-(p?Zu:0),d[x*3+2]=u[x*4+2]/32767*2.6-(p?$u[0]:0);f.setAttribute("position",new Tt(d,3)),f.setAttribute("normal",new mr(new fr(new Int8Array(c.buffer),4),3,0,!0)),f.setIndex(new Tt(o.b===2?new Uint16Array(h.buffer):new Uint32Array(h.buffer),1)),f.computeBoundingSphere(),r[o.L][o.g]=f}Lr=r})()}var jc=()=>Lr==null?void 0:Lr[2].kabin,ed="34 YLD 210",Hc=null,qc={};function Xc(a){a&&(ed=a)}var td=(a,e)=>{let t=document.createElement("canvas");return t.width=a,t.height=e,t.getContext("2d")};function bm(a){if(qc[a])return qc[a];let e=td(512,112);e.fillStyle="#f4f6f8",e.beginPath(),e.roundRect(0,0,512,112,12),e.fill(),e.strokeStyle="#11151a",e.lineWidth=5,e.beginPath(),e.roundRect(3,3,506,106,10),e.stroke(),e.fillStyle="#1746b8",e.fillRect(6,6,46,100),e.fillStyle="#fff",e.font="700 26px Arial",e.textAlign="center",e.fillText("TR",29,96),e.fillStyle="#11151a",e.textBaseline="middle";let t=88;do e.font=`700 ${t}px Arial`;while(e.measureText(a).width>430&&t-- >30);e.fillText(a,282,60);let i=new di(e.canvas);return i.colorSpace=At,i.anisotropy=8,qc[a]=i}function xm(){if(Hc)return Hc;let a=(i,n,r,s)=>new ct({color:i,metalness:n,roughness:r,...s}),e=td(128,256),t=e.createRadialGradient(64,64,4,64,64,62);return t.addColorStop(0,"rgba(0,0,0,.92)"),t.addColorStop(.6,"rgba(0,0,0,.72)"),t.addColorStop(1,"rgba(0,0,0,0)"),e.scale(1,2),e.fillStyle=t,e.fillRect(0,0,128,128),Hc={krom:a(13225683,.95,.16,{envMapIntensity:1.2}),siyah:a(723982,.1,.42),izgara:a(2237995,.7,.34),ic:a(1513499,0,.9),ayna:a(10465472,1,.04),stopic:a(9046542,.2,.25),sinyal:a(13129996,.1,.4),t_jant:a(12172996,.85,.26,{envMapIntensity:1.35}),t_lastik:a(1250326,0,.84),t_disk:a(7238262,.8,.42),golge:new vt({map:new di(e.canvas),transparent:!0,depthWrite:!1,opacity:.8}),gg:new bt(2.55,5.7).rotateX(-Math.PI/2),pg:new bt(.52,.114),pk:new mt(.55,.14,.02),ka:a(789775,0,.6)}}function Sn(a,e={}){let t=xm(),i=e.sade?1:0,n=Lr[i],r=new yt,s=new yt,o=e.lamp??1,l=new me(a),c=l.getHSL({}).l>.7,h=new wr({color:a,metalness:c?.05:.45,roughness:c?.32:.36,clearcoat:1,clearcoatRoughness:.03,envMapIntensity:1.12,side:zt}),u=new wr({color:329481,metalness:0,roughness:.03,transparent:!0,opacity:e.sade?.93:.74,envMapIntensity:1.7,clearcoat:1,clearcoatRoughness:.02,side:zt,depthWrite:!1}),d=new ct({color:10226192,metalness:0,roughness:.1,transparent:!0,opacity:.88,emissive:16717074,side:zt}),p=new ct({color:15134197,metalness:.6,roughness:.12,emissive:14674687,emissiveIntensity:.6+o*2.6}),f={...t,boya:h,cam:u,stop:d,far:p},x=[];for(let w in n)if(w[1]!=="_"){let T=new Ne(n[w],f[w]);T.castShadow=w==="boya"||w==="cam",w==="cam"&&(T.renderOrder=3),(w==="cam"||w==="ic")&&x.push(T),s.add(T)}let m=new ct({map:bm(e.ben?ed:"34 TR 2210"),roughness:.5,metalness:0});for(let[w,T,I,D]of[[.385,2.335,0,-.03],[.8,-2.262,Math.PI,.13]]){let N=new yt,F=new Ne(t.pg,m),H=new Ne(t.pk,t.ka);F.position.z=.0115,N.add(F,H),N.position.set(0,w,T),N.rotation.order="YXZ",N.rotation.y=I,N.rotation.x=D,s.add(N)}r.add(s);let v=[];for(let w of $u)for(let T of[1,-1]){let I=new yt,D=new yt,N=new yt;for(let F of["t_lastik","t_jant","t_disk"])n[F]&&N.add(new Ne(n[F],t[F]));T<0&&(N.rotation.y=Math.PI),D.add(N),I.add(D),I.position.set(Qu*T,Zu,w),r.add(I),v.push({w:I,s:D,f:w>0})}let g=new Ne(t.gg,t.golge);g.position.y=.014,g.renderOrder=2,r.add(g);let b=0,y=.25+o*.9;return d.emissiveIntensity=y,r.userData={mat:h,dis:x,tilt:s,wheels:v,u:{brake:{get value(){return b},set value(w){w!==b&&(b=w,d.emissiveIntensity=w?5.5:y)}}}},r}var Ir=new E;function yi(a,e,t,i,n,r){let s=2*Math.PI*n/4,o=Math.max(r-2*n,0),l=Math.PI/4;Ir.copy(e),Ir[i]=0,Ir.normalize();let c=.5*s/(s+o),h=1-Ir.angleTo(a)/l;return Math.sign(Ir[t])===1?h*c:o/(s+o)+c+c*(1-h)}var Wi=class extends mt{constructor(e=1,t=1,i=1,n=2,r=.1){if(n=n*2+1,r=Math.min(e/2,t/2,i/2,r),super(1,1,1,n,n,n),n===1)return;let s=this.toNonIndexed();this.index=null,this.attributes.position=s.attributes.position,this.attributes.normal=s.attributes.normal,this.attributes.uv=s.attributes.uv;let o=new E,l=new E,c=new E(e,t,i).divideScalar(2).subScalar(r),h=this.attributes.position.array,u=this.attributes.normal.array,d=this.attributes.uv.array,p=h.length/6,f=new E,x=.5/n;for(let m=0,v=0;m<h.length;m+=3,v+=2)switch(o.fromArray(h,m),l.copy(o),l.x-=Math.sign(l.x)*x,l.y-=Math.sign(l.y)*x,l.z-=Math.sign(l.z)*x,l.normalize(),h[m+0]=c.x*Math.sign(o.x)+l.x*r,h[m+1]=c.y*Math.sign(o.y)+l.y*r,h[m+2]=c.z*Math.sign(o.z)+l.z*r,u[m+0]=l.x,u[m+1]=l.y,u[m+2]=l.z,Math.floor(m/p)){case 0:f.set(1,0,0),d[v+0]=yi(f,l,"z","y",r,i),d[v+1]=1-yi(f,l,"y","z",r,t);break;case 1:f.set(-1,0,0),d[v+0]=1-yi(f,l,"z","y",r,i),d[v+1]=1-yi(f,l,"y","z",r,t);break;case 2:f.set(0,1,0),d[v+0]=1-yi(f,l,"x","z",r,e),d[v+1]=yi(f,l,"z","x",r,i);break;case 3:f.set(0,-1,0),d[v+0]=1-yi(f,l,"x","z",r,e),d[v+1]=1-yi(f,l,"z","x",r,i);break;case 4:f.set(0,0,1),d[v+0]=1-yi(f,l,"x","y",r,e),d[v+1]=1-yi(f,l,"y","x",r,t);break;case 5:f.set(0,0,-1),d[v+0]=yi(f,l,"x","y",r,e),d[v+1]=1-yi(f,l,"y","x",r,t);break}}};var Na=[.365,1.185,-.12],kr=(a,e)=>{let t=document.createElement("canvas");return t.width=a,t.height=e,t.getContext("2d")},ji=(a,e)=>`${a} ${e}px Roboto,"Segoe UI",sans-serif`;function ym(){let e=kr(128,128),t=e.createImageData(128,128),i=new Float32Array(16384),n=o=>{let l=Math.sin(o*127.1+3.7)*43758.5453;return l-Math.floor(l)},r=[];for(let o=0;o<420;o++)r.push([n(o)*128,n(o+999)*128]);for(let o=0;o<128;o++)for(let l=0;l<128;l++){let c=99,h=99;for(let u of r){let d=Math.abs(u[0]-l),p=Math.abs(u[1]-o);d=Math.min(d,128-d),p=Math.min(p,128-p);let f=Math.hypot(d,p);f<c?(h=c,c=f):f<h&&(h=f)}i[o*128+l]=Math.min(1,(h-c)*.55)}for(let o=0;o<128;o++)for(let l=0;l<128;l++){let c=(f,x)=>i[(x+128)%128*128+(f+128)%128],h=(c(l-1,o)-c(l+1,o))*.5,u=(c(l,o-1)-c(l,o+1))*.5,d=Math.hypot(h,u,1),p=(o*128+l)*4;t.data[p]=127+h/d*127,t.data[p+1]=127+u/d*127,t.data[p+2]=127+127/d,t.data[p+3]=255}e.putImageData(t,0,0);let s=new di(e.canvas);return s.wrapS=s.wrapT=sn,s.anisotropy=4,s}function lo(a,e,t,i=.05,n=28,r=1){let s=[],o=[],l=[],c=a.length,h=0,u=a.map((p,f)=>f?h+=Math.hypot(p[0]-a[f-1][0],p[1]-a[f-1][1]):0);for(let p=0;p<=n;p++){let f=e+(t-e)*p/n,x=i*(f*f)/.55;a.forEach(([m,v],g)=>{s.push(f,v,m-x),o.push(f*9,u[g]*9)})}for(let p=0;p<n;p++)for(let f=0;f<c-1;f++){let x=p*c+f,m=x+c;l.push(x,x+1,m,m,x+1,m+1)}let d=new at;return d.setAttribute("position",new Ie(s,3)),d.setAttribute("uv",new Ie(o,2)),d.setIndex(l),r?(d.computeVertexNormals(),d):d.toNonIndexed()}var Kc=(a,e=.02)=>{let t=[];return a.forEach((i,n)=>{if(!n||n===a.length-1){t.push(i);return}let r=a[n-1],s=a[n+1],o=Math.hypot(r[0]-i[0],r[1]-i[1]),l=Math.hypot(s[0]-i[0],s[1]-i[1]),c=Math.min(e,o/2.05,l/2.05),h=[i[0]+(r[0]-i[0])*c/o,i[1]+(r[1]-i[1])*c/o],u=[i[0]+(s[0]-i[0])*c/l,i[1]+(s[1]-i[1])*c/l];for(let d=0;d<=4;d++){let p=d/4;t.push([0,1].map(f=>h[f]*(1-p)*(1-p)+2*i[f]*p*(1-p)+u[f]*p*p))}}),t};function id(a,e,t){let i=new yt,n=ym(),r=(G,Q,ee,ie)=>new ct({color:G,metalness:Q,roughness:ee,side:zt,...ie}),s=e?.8:.62,o={ped:r(1645085,0,.82,{normalMap:n,normalScale:new de(.55,.55),envMapIntensity:s}),alt:r(2303016,0,.78,{normalMap:n,normalScale:new de(.5,.5),envMapIntensity:s}),piyano:r(329223,.1,.09,{envMapIntensity:.9}),krom:r(11844288,.95,.3,{envMapIntensity:.9}),koyu:r(723981,0,.7,{envMapIntensity:s}),deri:r(1250327,0,.56,{normalMap:n,normalScale:new de(.5,.5),envMapIntensity:.8})},l=(G,Q,ee=0,ie=0,_=0,M=i)=>{let C=new Ne(G,Q);return C.position.set(ee,ie,_),M.add(C),C},c=a.clone(),h=c.attributes.position,u=new Float32Array(h.count*3);for(let G=0;G<h.count;G++){let Q=h.getY(G),ee=h.getZ(G),ie=ee>-.55||Q>1.3?si.smoothstep(Q,.985,1.03):0,_=[.018,.019,.021],M=[.4,.39,.37];for(let C=0;C<3;C++)u[G*3+C]=_[C]+(M[C]-_[C])*ie}c.setAttribute("color",new Tt(u,3));let d=new ct({vertexColors:!0,roughness:.92,envMapIntensity:s*.5,side:zt}),p={value:t.clone().lerp(new me(1,1,1),.35).multiplyScalar(e?.17:.3)};d.onBeforeCompile=G=>{G.uniforms.isik=p,G.fragmentShader=G.fragmentShader.replace("uniform vec3 diffuse;","uniform vec3 diffuse,isik;").replace("#include <emissivemap_fragment>",`#include <emissivemap_fragment>
totalEmissiveRadiance+=vColor.rgb*isik;`)},l(c,d),l(lo(Kc([[1.34,.972],[1.2,.974],[.98,.972],[.76,.962],[.7,.945],[.695,.925],[.735,.915]],.03),-.76,.76),o.ped),l(lo(Kc([[.735,.916],[.728,.898],[.724,.872],[.73,.866]],.006),-.76,.76),o.piyano),l(lo([[.7245,.8745],[.7195,.8715],[.7235,.8685]],-.76,.76),o.krom),l(lo(Kc([[.735,.867],[.675,.855],[.655,.82],[.67,.74],[.74,.62],[.86,.52]],.035),-.76,.76),o.alt);let f=new Js({color:9146520,dashSize:.007,gapSize:.004});{let G=[];for(let ee=0;ee<=60;ee++){let ie=-.75+1.5*ee/60;G.push(new E(ie,.9495,.6985-.05*ie*ie/.55))}let Q=new vr(new at().setFromPoints(G),f);Q.computeLineDistances(),i.add(Q)}for(let G of[.66,-.66]){let Q=new yt;Q.position.set(G,.885,.668),Q.rotation.y=G>0?.1:-.1,i.add(Q),l(new Wi(.105,.078,.05,3,.016),o.krom,0,0,.004,Q),l(new Wi(.094,.067,.05,3,.012),o.koyu,0,0,-.001,Q);for(let ee=-2;ee<3;ee++)l(new mt(.086,.0035,.02),o.piyano,0,ee*.0125,-.024,Q).rotation.x=.35}for(let G of[.055,-.115]){l(new Wi(.142,.034,.03,3,.01),o.krom,G,.846,.668),l(new Wi(.134,.027,.03,3,.008),o.koyu,G,.846,.665);for(let Q=-1;Q<2;Q++)l(new mt(.126,.0025,.01),o.piyano,G,.846+Q*.008,.652)}l(new Wi(.33,.062,.03,3,.012),o.piyano,-.03,.778,.65).rotation.x=.12;let x=kr(512,96);x.fillStyle="#050607",x.fillRect(0,0,512,96),x.fillStyle="#cfe6ff",x.textAlign="center",x.textBaseline="middle",x.font=ji(600,44),x.fillText("21,5°",78,50),x.fillText("21,5°",434,50),x.font=ji(500,26),x.fillText("AUTO",256,32);for(let G=0;G<7;G++)x.globalAlpha=G<3?1:.3,x.fillRect(196+G*18,58,12,12);let m=new di(x.canvas);m.colorSpace=At,l(new bt(.3,.052),new vt({map:m,color:new me().setScalar(e?.9:.8)}),-.03,.779,.6335).rotation.set(-.12,Math.PI,0,"YXZ");for(let G of[.122,-.182]){let Q=l(new pi(.0165,.0175,.02,24),o.krom,G,.742,.64);Q.rotation.x=Math.PI/2-.1,l(new pi(.0135,.0135,.022,24),o.koyu,G,.742,.639).rotation.x=Math.PI/2-.1}let g=new yt;g.position.set(.365,.934,.7),i.add(g);{let G=new Wn,Q=.185,ee=.062;G.moveTo(-Q,-.06),G.bezierCurveTo(-Q,ee*.9,-Q*.72,ee,-Q*.4,ee),G.lineTo(Q*.4,ee),G.bezierCurveTo(Q*.72,ee,Q,ee*.9,Q,-.06),G.lineTo(-Q,-.06);let ie=new Hn,_=Q-.014,M=ee-.012;ie.moveTo(-_,-.054),ie.bezierCurveTo(-_,M*.9,-_*.72,M,-_*.4,M),ie.lineTo(_*.4,M),ie.bezierCurveTo(_*.72,M,_,M*.9,_,-.054),ie.lineTo(-_,-.054),G.holes.push(ie);let C=new Ca(G,{depth:.18,bevelEnabled:!0,bevelSize:.004,bevelThickness:.006,bevelSegments:3,curveSegments:20});l(C,o.ped,0,0,-.096,g)}let b=kr(768,256),y=new di(b.canvas);y.colorSpace=At,y.anisotropy=4,l(new bt(.342,.114),new vt({map:y,color:new me().setScalar(e?1:1.25)}),0,-.004,-.047,g).rotation.set(-.16,Math.PI,0,"YXZ");let T=new yt;T.position.set(-.02,.948,.628),T.rotation.set(-.14,0,0),i.add(T),l(new Wi(.262,.158,.022,4,.01),o.piyano,0,0,.012,T),l(new Wi(.2,.1,.06,2,.01),o.koyu,0,-.02,.04,T);let I=kr(640,368),D=new di(I.canvas);D.colorSpace=At,D.anisotropy=4;let N=l(new bt(.238,.137),new vt({map:D,color:new me().setScalar(e?.9:1.15)}),0,.002,-5e-4,T);N.rotation.y=Math.PI;let F=kr(256,96),H=new di(F.canvas),V="#"+t.getHexString();H.colorSpace=At;let K=new vt({map:H,color:new me().setScalar(e?.5:.62),side:zt}),q=G=>{let Q=F,ee=Q.createLinearGradient(0,0,0,52);ee.addColorStop(0,e?"#0a0f18":"#7f9bb8"),ee.addColorStop(1,V),Q.fillStyle=ee,Q.fillRect(0,0,256,52),Q.fillStyle=e?"#0c1014":"#5a5d4c",Q.fillRect(0,48,256,48),Q.fillStyle=e?"#15171b":"#3c3e43",Q.beginPath(),Q.moveTo(118,48),Q.lineTo(138,48),Q.lineTo(250,96),Q.lineTo(6,96),Q.fill(),Q.fillStyle="#d9dde0";for(let ie=0;ie<7;ie++){let _=((ie+1-G)/7)**2.2,M=(ie+.55-G)/7;if(M<=0)continue;let C=48+48*M**2.2,L=48+48*Math.min(1,_),R=.5+5*M**2.2,k=.5+5*_;Q.beginPath(),Q.moveTo(128-R,C),Q.lineTo(128+R,C),Q.lineTo(128+k,L),Q.lineTo(128-k,L),Q.fill()}H.needsUpdate=!0};q(0),l(new bt(.205,.046),K,0,1.252,.4245).rotation.set(.1,Math.PI+.28,0,"YXZ");for(let G of[1,-1]){let Q=l(new Hi(1,40),K,G*.932,.999,.618);Q.scale.set(.092,.056,1),Q.rotation.set(.04,Math.PI+G*.12,0,"YXZ")}let ne=new yt,ue=new yt;ne.position.set(.365,.895,.425),ne.rotation.x=.47,ne.add(ue),i.add(ne);{let Q=new Kn(.183,.0165,18,72);l(Q,o.deri,0,0,0,ue);for(let C of[.08,Math.PI-.78]){let L=new Kn(.183,.0182,18,20,.7);l(L,o.deri,0,0,0,ue).rotation.z=C}let ee=new qi(1,36,18);l(ee,o.alt,0,-.006,.012,ue).scale.set(.083,.066,.034);let _=(C,L,R,k=.012)=>{let S=new Wn(C.map(P=>new de(...P)));return l(new Ca(S,{depth:k,bevelEnabled:!0,bevelSize:.005,bevelThickness:.005,bevelSegments:3}),L,0,0,R,ue)};for(let C of[1,-1]){_([[C*.06,.026],[C*.12,.022],[C*.176,.03],[C*.177,-.006],[C*.13,-.02],[C*.062,-.034]],o.koyu,.006),_([[C*.078,.014],[C*.15,.014],[C*.153,0],[C*.128,-.01],[C*.08,-.016]],o.piyano,-.003,.008),_([[C*.06,-.036],[C*.128,-.022],[C*.152,-.008],[C*.155,-.014],[C*.13,-.03],[C*.064,-.046]],o.krom,0,.006);for(let[L,R]of[[.098,.002],[.118,.004],[.138,.006]]){let k=l(new pi(.0052,.0052,.004,14),o.krom,C*L,R,-.009,ue);k.rotation.x=Math.PI/2}}_([[-.03,-.05],[.03,-.05],[.024,-.176],[-.024,-.176]],o.koyu,.01),_([[-.017,-.075],[.017,-.075],[.013,-.168],[-.013,-.168]],o.krom,.003,.008);let M=(C,L,R,k=0,S=0)=>{l(new Kn(1,R,10,40),o.krom,k,S-.004,-.0235,ue).scale.set(C,L,.02)};M(.024,.0162,.09),M(.0085,.0148,.2),M(.0165,.0068,.16,0,.0088)}for(let[G,Q]of[[.42,.62],[-.2,.44]]){let ee=l(new mt(Q,.008,.012),o.koyu,G-Q/2+.06,.972,1.245);ee.rotation.z=-.012}let pe="",oe="",Pe=0;return{g:i,don:ue,yaz:G=>{var ie;G.hiz>0&&(Pe=(Pe+G.hiz*.0022)%1,q(1-Pe));let Q=[G.hiz,G.limit,Math.round(G.guc*24),G.km,G.gece].join();if(Q!==pe){pe=Q;let _=b,M=768,C=256;_.fillStyle="#04060a",_.fillRect(0,0,M,C);let L=_.createLinearGradient(0,0,0,C);L.addColorStop(0,"#0b1622"),L.addColorStop(1,"#04060a"),_.fillStyle=L,_.fillRect(0,0,M,C),_.textAlign="center",_.textBaseline="alphabetic",_.fillStyle="#fff",_.font=ji(700,138),_.fillText(G.hiz,M/2,158),_.font=ji(500,30),_.fillStyle="#9db4c9",_.fillText("km/s",M/2,204),_.lineWidth=15,_.lineCap="round";let R=128,k=138,S=Math.PI*.78,P=Math.PI*2.22;_.strokeStyle="#1d2c3b",_.beginPath(),_.arc(R,k,82,S,P),_.stroke();let O=S+(P-S)*.25,te=O+(P-S)*.75*Math.max(-.333,G.guc);_.strokeStyle=G.guc<0?"#4ade80":"#6bb8ff",Math.abs(G.guc)>.02&&(_.beginPath(),_.arc(R,k,82,Math.min(O,te),Math.max(O,te)),_.stroke()),_.fillStyle="#fff",_.font=ji(700,36),_.fillText(G.guc<-.04?"ŞARJ":G.guc<.45?"EKO":"GÜÇ",R,k+12),G.limit&&(_.fillStyle="#fff",_.beginPath(),_.arc(640,104,56,0,7),_.fill(),_.strokeStyle="#d6232b",_.lineWidth=13,_.beginPath(),_.arc(640,104,50,0,7),_.stroke(),_.fillStyle="#101418",_.font=ji(800,52),_.fillText(G.limit,640,122)),_.fillStyle="#9db4c9",_.font=ji(500,28),_.fillText(G.km+" km",640,208),y.needsUpdate=!0}let ee=[(ie=G.yol)==null?void 0:ie.length,Math.round(G.nok[0]),Math.round(G.nok[1]),G.yer,G.saat].join();if(ee!==oe){oe=ee;let _=I,M=640,C=368;_.fillStyle="#0d1722",_.fillRect(0,0,M,C),_.fillStyle="#13212f";for(let R=0;R<14;R++)_.fillRect(R*131%600,R*89%330,60+R*7%50,34+R*11%40);_.save(),_.translate(250,20),_.scale(3.3,3.3);let L=new Path2D(G.yol);_.lineJoin="round",_.strokeStyle="#33485c",_.lineWidth=7,_.stroke(L),_.strokeStyle="#6bb8ff",_.lineWidth=3.6,_.stroke(L),_.fillStyle="#fff",_.beginPath(),_.arc(G.nok[0],G.nok[1],5,0,7),_.fill(),_.fillStyle="#2f86ea",_.beginPath(),_.arc(G.nok[0],G.nok[1],3.4,0,7),_.fill(),_.restore(),_.textAlign="left",_.fillStyle="#fff",_.font=ji(700,50),_.fillText(G.saat,30,66),_.font=ji(700,34),_.fillText(G.yer,30,300),_.font=ji(400,26),_.fillStyle="#9db4c9",_.fillText(G.hava,30,336),D.needsUpdate=!0}}}}function co(a,e=!1){let t=a[0].index!==null,i=new Set(Object.keys(a[0].attributes)),n=new Set(Object.keys(a[0].morphAttributes)),r={},s={},o=a[0].morphTargetsRelative,l=new at,c=0;for(let h=0;h<a.length;++h){let u=a[h],d=0;if(t!==(u.index!==null))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". All geometries must have compatible attributes; make sure index attribute exists among all geometries, or in none of them."),null;for(let p in u.attributes){if(!i.has(p))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+'. All geometries must have compatible attributes; make sure "'+p+'" attribute exists among all geometries, or in none of them.'),null;r[p]===void 0&&(r[p]=[]),r[p].push(u.attributes[p]),d++}if(d!==i.size)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". Make sure all geometries have the same number of attributes."),null;if(o!==u.morphTargetsRelative)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". .morphTargetsRelative must be consistent throughout all geometries."),null;for(let p in u.morphAttributes){if(!n.has(p))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+".  .morphAttributes must be consistent throughout all geometries."),null;s[p]===void 0&&(s[p]=[]),s[p].push(u.morphAttributes[p])}if(e){let p;if(t)p=u.index.count;else if(u.attributes.position!==void 0)p=u.attributes.position.count;else return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". The geometry must have either an index or a position attribute"),null;l.addGroup(c,p,h),c+=p}}if(t){let h=0,u=[];for(let d=0;d<a.length;++d){let p=a[d].index;for(let f=0;f<p.count;++f)u.push(p.getX(f)+h);h+=a[d].attributes.position.count}l.setIndex(u)}for(let h in r){let u=nd(r[h]);if(!u)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed while trying to merge the "+h+" attribute."),null;l.setAttribute(h,u)}for(let h in s){let u=s[h][0].length;if(u===0)break;l.morphAttributes=l.morphAttributes||{},l.morphAttributes[h]=[];for(let d=0;d<u;++d){let p=[];for(let x=0;x<s[h].length;++x)p.push(s[h][x][d]);let f=nd(p);if(!f)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed while trying to merge the "+h+" morphAttribute."),null;l.morphAttributes[h].push(f)}}return l}function nd(a){let e,t,i,n=-1,r=0;for(let c=0;c<a.length;++c){let h=a[c];if(e===void 0&&(e=h.array.constructor),e!==h.array.constructor)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.array must be of consistent array types across matching attributes."),null;if(t===void 0&&(t=h.itemSize),t!==h.itemSize)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.itemSize must be consistent across matching attributes."),null;if(i===void 0&&(i=h.normalized),i!==h.normalized)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.normalized must be consistent across matching attributes."),null;if(n===-1&&(n=h.gpuType),n!==h.gpuType)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.gpuType must be consistent across matching attributes."),null;r+=h.count*t}let s=new e(r),o=new Tt(s,t,i),l=0;for(let c=0;c<a.length;++c){let h=a[c];if(h.isInterleavedBufferAttribute){let u=l/t;for(let d=0,p=h.count;d<p;d++)for(let f=0;f<t;f++){let x=h.getComponent(d,f);o.setComponent(d+u,f,x)}}else s.set(h.array,l);l+=h.count*t}return n!==void 0&&(o.gpuType=n),o}var ad="if(projectionMatrix[2][3]<-.5){float kb=projectionMatrix[3][0],kc=projectionMatrix[3][1],kz=clamp(KZ-4.,0.,150.);gl_Position.x+=projectionMatrix[0][0]*kz*kz*(kb+kc*kz)-kb;gl_Position.y-=kc;}";We.project_vertex+=`
`+ad.replace("KZ","-mvPosition.z");var uo=7,_t=()=>(uo=uo*16807%2147483647,uo/2147483647),Te=(a,e)=>a+(e-a)*_t(),Xi=(a,e)=>{let t=document.createElement("canvas");return t.width=a,t.height=e,t.getContext("2d")},ln=(a,e=1,t=0)=>{let i=new di(a.canvas);return i.anisotropy=8,e&&(i.colorSpace=At),t&&(i.wrapS=i.wrapT=sn),i},ho=(a,e)=>{let t=Math.sin(a*127.1+e*311.7)*43758.5453;return t-Math.floor(t)},Ur=(a,e)=>{let t=Math.floor(a),i=Math.floor(e),n=a-t,r=e-i,s=n*n*(3-2*n),o=r*r*(3-2*r);return(ho(t,i)*(1-s)+ho(t+1,i)*s)*(1-o)+(ho(t,i+1)*(1-s)+ho(t+1,i+1)*s)*o},za=(a,e)=>Ur(a,e)*.5+Ur(a*2.1,e*2.1)*.27+Ur(a*4.3,e*4.3)*.14+Ur(a*9,e*9)*.09,Dr=si.smoothstep,fi={};async function rd(a,e,t,i){let n=e.ad==="Tokyo",r=e.ad==="Ege sahili",s=e.ad==="Kar geçidi"||t==="kar"&&!n&&!r,o=["asfn",s?"karz":"asf"];i!=="gece"&&o.push(t!=="acik"?"g_bulut":i==="aksam"?"g_aksam2":"g_gunduz"),n||o.push(...s?["fidk","kaya"]:r?["kuru","yes","kaya","ada","fidan","otk"]:["orm","yes","kaya","camb","fidan","jak",i==="aksam"?"otk":"ot"]);let l=new $s;await Promise.all(o.filter(c=>!fi[c]).map(async c=>{let h;for(let u=0;!h;u++)try{h=await l.loadAsync(a+c+".webp")}catch{if(u>3)throw new Error("Görsel açılamadı: "+c);await new Promise(p=>setTimeout(p,200*(u+1)))}h.anisotropy=8,(!/n$/.test(c)||c==="fidan")&&(h.colorSpace=At),c[1]==="_"?(h.generateMipmaps=!1,h.minFilter=Ri,h.wrapS=sn):h.wrapS=h.wrapT=sn,fi[c]=h}))}function _m(a){let e=Xi(64,1),t=a.image;e.drawImage(t,0,t.height*.915,t.width,t.height*.03,0,0,64,1);let i=e.getImageData(0,0,64,1).data,n=0,r=0,s=0;for(let o=0;o<256;o+=4)n+=i[o],r+=i[o+1],s+=i[o+2];return new me().setRGB(n/16320,r/16320,s/16320,At)}var mi={tokyo:{ad:"Tokyo",alt:"Neon sokaklar",w:14,lanes:4,seed:11,R:430,hill:0,saat:"gece",hava:"yagmur"},orman:{ad:"Orman yolu",alt:"Çamların arasında",w:9,lanes:2,seed:23,R:470,hill:16,saat:"aksam",hava:"acik"},sahil:{ad:"Ege sahili",alt:"Deniz kenarı",w:9.5,lanes:2,seed:37,R:520,hill:6,saat:"gunduz",hava:"acik"},kar:{ad:"Kar geçidi",alt:"Dağ yolu",w:9,lanes:2,seed:51,R:450,hill:20,saat:"gunduz",hava:"kar"}},Nr={gunduz:"Gündüz",aksam:"Gün batımı",gece:"Gece"};function Mm(a){uo=a.seed*7919;let e=13,t=[];for(let v=0;v<e;v++){let g=v/e*Math.PI*2,b=a.R*Te(.72,1.28);t.push(new E(Math.cos(g)*b,0,Math.sin(g)*b*1.12))}let i=new xr(t,!0,"catmullrom",.5);i.arcLengthDivisions=1200;let n=i.getLength(),r=Math.round(n/2.5),s=[],o=[],l=[];for(let v=0;v<r;v++){let g=v/r,b=i.getPointAt(g),y=g*Math.PI*2;b.y=a.hill*(.5*Math.sin(y*2+1)+.3*Math.sin(y*5)+.2*Math.sin(y*3+2)),s.push(b),o.push(i.getTangentAt(g))}for(let v=0;v<r;v++){let g=o[v],b=o[(v+1)%r];l.push(Math.asin(si.clamp(g.z*b.x-g.x*b.z,-1,1))/(n/r))}let c=l.map((v,g)=>{let b=0;for(let y=-4;y<=4;y++)b+=l[(g+y+r)%r];return b/9}),h={L:n,N:r,P:s,Tn:o,K:c,W:a.w,d:n/r,yaw:0,k:0,pitch:0};h.at=(v,g=0,b=new E)=>{v=(v%n+n)%n;let y=v/h.d,w=Math.floor(y)%r,T=(w+1)%r,I=y-Math.floor(y),D=s[w],N=s[T],F=o[w],H=o[T],V=F.x+(H.x-F.x)*I,K=F.z+(H.z-F.z)*I;return b.set(D.x+(N.x-D.x)*I-K*g,D.y+(N.y-D.y)*I,D.z+(N.z-D.z)*I+V*g),h.yaw=Math.atan2(V,K),h.k=c[w],h.pitch=Math.atan2(N.y-D.y,h.d),b};let u=420,d=6.2,p=u*d/2,f=new Int32Array(u*u).fill(-1),x=new Float32Array(u*u).fill(1e12),m=(v,g,b,y)=>{if(y<0)return;let w=(g+.5)*d-p,T=(b+.5)*d-p,I=(s[y].x-w)**2+(s[y].z-T)**2;I<x[v]&&(x[v]=I,f[v]=y)};s.forEach((v,g)=>{let b=Math.floor((v.x+p)/d),y=Math.floor((v.z+p)/d);for(let w=-1;w<2;w++)for(let T=-1;T<2;T++)m((y+T)*u+b+w,b+w,y+T,g)});for(let v=0;v<2;v++){for(let g=0;g<u;g++)for(let b=0;b<u;b++){let y=g*u+b;b&&m(y,b,g,f[y-1]),g&&(m(y,b,g,f[y-u]),b&&m(y,b,g,f[y-u-1]),b<u-1&&m(y,b,g,f[y-u+1]))}for(let g=u-1;g>=0;g--)for(let b=u-1;b>=0;b--){let y=g*u+b;b<u-1&&m(y,b,g,f[y+1]),g<u-1&&(m(y,b,g,f[y+u]),b&&m(y,b,g,f[y+u-1]),b<u-1&&m(y,b,g,f[y+u+1]))}}return h.near=(v,g)=>{let b=Math.max(0,Math.min(u-1,Math.floor((v+p)/d))),y=Math.max(0,Math.min(u-1,Math.floor((g+p)/d))),w=f[y*u+b],T=1e12,I=0;for(let D=-4;D<=4;D++){let N=(w+D+r)%r,F=(s[N].x-v)**2+(s[N].z-g)**2;F<T&&(T=F,I=N)}return[Math.sqrt(T),I]},h}function Oa(a,e,t,i,n,r=i){let s=[],o=[],l=[],c=new E;for(let u=0;u<=a.N;u++){let d=u*a.d;if(a.at(d,e,c),s.push(c.x,c.y+i,c.z),a.at(d,t,c),s.push(c.x,c.y+r,c.z),o.push(0,d/n,1,d/n),u<a.N){let p=u*2;l.push(p,p+1,p+2,p+1,p+3,p+2)}}let h=new at;return h.setAttribute("position",new Ie(s,3)),h.setAttribute("uv",new Ie(o,2)),h.setIndex(l),h.computeVertexNormals(),h}function Sm(a,e){var l;let n=Xi(1024,1024),r=Xi(1024,1024),s=c=>c/a.w*1024;n.fillStyle=e?"#8f979f":"#2b2d31",n.fillRect(0,0,1024,1024),r.fillStyle="#fff",r.fillRect(0,0,1024,1024);let o=(l=fi[e?"karz":"asf"])==null?void 0:l.image;if(o){for(let c=0;c<3;c++)for(let h=0;h<3;h++)n.drawImage(o,c*1024/3,h*1024/3,1024/3+1,1024/3+1);n.fillStyle=e?"rgba(226,232,240,.62)":"rgba(58,59,62,.38)",n.fillRect(0,0,1024,1024)}for(let c=0;c<26;c++){let h=_t()*1024,u=_t()*1024,d=Te(60,220),p=n.createRadialGradient(h,u,0,h,u,d),f=e?90:_t()<.5?20:120;p.addColorStop(0,`rgba(${f},${f},${f+3},.10)`),p.addColorStop(1,`rgba(${f},${f},${f+3},0)`),n.fillStyle=p,n.fillRect(0,0,1024,1024)}for(let c=0;c<a.lanes;c++)for(let h of[-.78,.78]){let u=(c+.5)/a.lanes*1024+s(h),d=n.createLinearGradient(u-34,0,u+34,0),p=e?"60,66,74":"12,13,15";d.addColorStop(0,`rgba(${p},0)`),d.addColorStop(.5,`rgba(${p},${e?.72:.26})`),d.addColorStop(1,`rgba(${p},0)`),n.fillStyle=d,n.fillRect(u-34,0,68,1024)}if(n.fillStyle=e?"rgba(255,255,255,.35)":"#dfe3e6",n.fillRect(s(.45),0,s(.14),1024),n.fillRect(1024-s(.59),0,s(.14),1024),a.lanes===2)n.fillStyle="#e2e6e8",e&&(n.globalAlpha=.4),n.fillRect(1024/2-s(.2),0,s(.12),1024),n.fillRect(1024/2+s(.08),0,s(.12),1024),n.globalAlpha=1;else for(let c=1;c<a.lanes;c++){let h=c/a.lanes*1024;n.fillStyle="#e8eaec",c===a.lanes/2?(n.fillRect(h-s(.17),0,s(.1),1024),n.fillRect(h+s(.07),0,s(.1),1024)):n.fillRect(h-s(.07),0,s(.14),1024*.42)}if(!e)for(let c=0;c<9e3;c++){let h=Te(40,90);n.fillStyle=`rgba(${h},${h},${h},.5)`,n.fillRect(_t()*1024,_t()*1024,Te(1,3),Te(1,3))}for(let c=0;c<46;c++){let h=_t()*1024,u=_t()*1024,d=Te(40,190),p=r.createRadialGradient(0,0,0,0,0,d);p.addColorStop(0,"rgba(30,30,30,.9)"),p.addColorStop(1,"rgba(30,30,30,0)"),r.save(),r.translate(h,u),r.scale(.5,1.6),r.fillStyle=p,r.fillRect(-d,-d,2*d,2*d),r.restore()}return[ln(n,1,1),ln(r,0,1)]}var Yc='"Yu Gothic","Noto Sans CJK JP",sans-serif';function sd(a,e,t,i,n){let r=Mm(e),s=new yt,o=[];a.add(s);let l=e.ad==="Tokyo",c=e.ad==="Ege sahili",h=e.ad==="Kar geçidi",u=t==="yagmur",d=h||t==="kar"&&!l&&!c,p=i==="gece",f={gunduz:{t:3110088,h:12573938,s:16774111,i:3.1,a:1,e:46,z:215},aksam:{t:3496092,h:16758903,s:16756838,i:5.2,a:1.15,e:17,z:232},gece:{t:330004,h:l?3810384:1385276,s:10336511,i:l?.25:.55,a:l?.42:.34,e:42,z:200}}[i],x={acik:0,bulut:.45,yagmur:.62,sis:.75,kar:.6}[t],m=new me(p?l?1841200:1120806:i==="aksam"?12032658:11187904),v=new me(f.t).lerp(m,x),g=new me(f.h).lerp(m,x),b=new E().setFromSphericalCoords(1,si.degToRad(90-f.e),si.degToRad(f.z)),y=fi[p?"":t!=="acik"?"g_bulut":i==="aksam"?"g_aksam2":"g_gunduz"],w=p?1:t==="sis"?.95:t!=="acik"?i==="aksam"?.55:.8:i==="aksam"?.62:1;if(y){let ee=_m(y);t!=="acik"&&ee.lerp(m,.5),g.copy(ee).multiplyScalar(w),i==="aksam"&&g.multiply(new me(1.22,.82,.6))}let T=t==="acik"&&i==="aksam"?new E().setFromSphericalCoords(1,si.degToRad(85),si.degToRad(f.z)):b,I=y?new Ne(new qi(2600,48,24),new Jt({side:ka,depthWrite:!1,fog:!1,uniforms:{m:{value:y},b:{value:g},s:{value:T},sc:{value:new me(f.s)},q:{value:new E(Math.atan2(b.z,b.x),t!=="acik"?.467:i==="aksam"?.612:.595,w)},wr:{value:i==="aksam"?new E(1.22,.8,.56):new E(1,1,1)},g:{value:1-x},y:{value:t==="sis"?.5:t==="kar"?.22:.035}},vertexShader:"varying vec3 d;void main(){d=position;gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);}",fragmentShader:`varying vec3 d;uniform sampler2D m;uniform vec3 b,s,sc,q,wr;uniform float g,y;
void main(){vec3 v=normalize(d);float e=asin(clamp(v.y,-1.,1.))*57.29578;vec2 u=vec2((atan(v.z,v.x)-q.x)/6.2831853+q.y,1.-(90.-max(e,-2.))/93.6);
vec3 c=texture2D(m,u).rgb;c=mix(vec3(dot(c,vec3(.3,.6,.1))),c,.88);c=c*(.85+.9*c*c)*q.z;float k=max(dot(v,s),0.);
c*=mix(vec3(1.),wr,smoothstep(.75,.0,v.y));c+=sc*(pow(k,1800.)*26.+pow(k,220.)*1.6+pow(k,18.)*.16)*g;c=mix(b,c,smoothstep(-.012,y,v.y));gl_FragColor=vec4(c,1.);
#include <tonemapping_fragment>
#include <colorspace_fragment>
}`})):new Ne(new qi(2600,48,24),new Jt({side:ka,depthWrite:!1,fog:!1,uniforms:{a:{value:v},b:{value:g},s:{value:b},sc:{value:new me(f.s)},n:{value:p?1:0},c:{value:t==="acik"?.45:t==="bulut"?1:.9},g:{value:1-x}},vertexShader:"varying vec3 d;void main(){d=position;gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);}",fragmentShader:`varying vec3 d;uniform vec3 a,b,s,sc;uniform float n,c,g;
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
}`}));a.add(I),o.push((ee,ie)=>I.position.set(ie.x,0,ie.z)),a.fog=new Ns(g.clone().multiplyScalar(p?.75:.96),{acik:l?.0011:85e-5,bulut:.0012,yagmur:.0021,sis:.0085,kar:.0042}[t]),a.add(new Qs(g.clone().lerp(new me(16777215),.35),new me(l?2760752:d?12109008:4868660),f.a*(y?.55:1.25)));let D=new Ia(f.s,f.i*(1-x*.82)),N=D.shadow.camera;D.castShadow=!0,D.shadow.mapSize.set(2048,2048),N.left=-62,N.right=62,N.top=62,N.bottom=-62,N.far=420,D.shadow.bias=-4e-4,D.shadow.normalBias=.05,a.add(D,D.target),o.push((ee,ie,_)=>{D.target.position.copy(_),D.position.copy(_).addScaledVector(b,190)});{let ee=new on,ie=new Ne(new Hi(2500,24),new vt({color:l?657936:d?12963542:p?329482:3620908}));if(ee.add(new Ne(I.geometry,I.material)),ie.rotation.x=-Math.PI/2,ie.position.y=-3,ee.add(ie),l)for(let C=0;C<70;C++){let L=Te(0,6.28),R=new Ne(new mt(Te(3,10),Te(2,22),Te(3,10)),new vt({color:new me().setHSL([.92,.55,.08,.62,.75][C%5],.9,.55).multiplyScalar(Te(1.5,5)*(p?1:.15))}));R.position.set(Math.cos(L)*60,Te(3,34),Math.sin(L)*60),ee.add(R)}let _=new Mn(n),M=_.fromScene(ee,.02,.1,3e3);_.dispose(),ee.traverse(C=>{var L,R;(L=C.geometry)==null||L.dispose(),(R=C.material)==null||R.dispose()}),a.environment=M.texture,a.userData.ort=M,a.environmentIntensity=p?l?.75:.5:i==="aksam"?1.05:.95}let F=(ee,ie,_)=>{let M=fi[ee].clone();return M.repeat.set(ie,_),M.needsUpdate=!0,M},[H,V]=Sm(e,d),K=new Ne(Oa(r,-e.w/2,e.w/2,0,e.w),new ct({map:H,roughnessMap:u?V:null,normalMap:fi.asfn?F("asfn",3,3):null,normalScale:new de(u?.25:.8,u?.25:.8),roughness:u?.42:.88,metalness:u?.12:0,color:u?9409434:d?16777215:new me(1.12,1.12,1.14),envMapIntensity:u?1.5:.8,transparent:u&&l,opacity:u&&l?.8:1}));K.receiveShadow=!0,K.renderOrder=1,s.add(K);let q=new je,se=new ci,ne=new E,ue=new E,pe=new ui,oe=new E,Pe=(ee,ie)=>{let _=new Map;for(let M of ee){let C=Math.floor(M[0]/ie),L=Math.floor(M[2]/ie),R=C+","+L;_.has(R)||_.set(R,[[],(C+.5)*ie,(L+.5)*ie]),_.get(R)[0].push(M)}return _.values()},re=(ee,ie,_,M=1)=>{let C=new gr(ee,ie,_.length);return _.forEach((L,R)=>{q.compose(ue.set(L[0],L[1],L[2]),se.setFromEuler(pe.set(0,L[3]||0,0)),ne.set(L[4]??1,L[5]??L[4]??1,L[6]??L[4]??1)),C.setMatrixAt(R,q),L.c&&C.setColorAt(R,L.c)}),C.castShadow=C.receiveShadow=!!M,C.frustumCulled=!1,s.add(C),C};l?G():Q();function G(){let ee=new yt;ee.scale.y=-1,u&&s.add(ee);let ie=le=>{if(u){let J=le.clone();J.castShadow=J.receiveShadow=!1,ee.add(J)}return le},_=new Ne(new Hi(1500,40),new ct({color:789521,roughness:.7}));_.rotation.x=-Math.PI/2,_.position.y=u?-200:-.12,s.add(_);let M=Xi(128,128);M.fillStyle="#45474e",M.fillRect(0,0,128,128),M.strokeStyle="#30323a",M.lineWidth=3,M.strokeRect(0,0,64,64),M.strokeRect(64,64,64,64);let C=ln(M,1,1);C.repeat.set(3,1);for(let le of[1,-1]){let J=e.w/2*le,z=(e.w/2+6)*le,Z=new Ne(Oa(r,Math.min(J,z),Math.max(J,z),.16,3),new ct({map:C,roughness:u?.32:.8}));Z.receiveShadow=!0,s.add(Z),s.add(new Ne(Oa(r,J,J+.001,0,3,.16),new ct({color:9277591,side:zt})));for(let be of[.55,.9])s.add(new Ne(Oa(r,le*(e.w/2+.45),le*(e.w/2+.45)+.001,be,4,be+.07),new ct({color:13225684,metalness:.6,roughness:.35,side:zt})))}let L=[0,1,2].map(le=>{let J=Xi(512,512),z=[10,8,14][le],Z=[16,12,18][le];J.fillStyle="#000",J.fillRect(0,0,512,512);for(let be=0;be<z;be++)for(let Re=0;Re<Z;Re++){if(_t()<(le===2?.42:.55))continue;let Le=512/z,Me=512/Z,xe=_t()<.7?Te(32,48):_t()<.6?Te(195,215):Te(300,335),U=be*Le+Le*.14,ve=Re*Me+Me*.2,Ze=Le*(le===1?.8:.72),Fe=Me*.55,jt=Te(.22,.95),Ut=Te(35,80),ot=Te(50,74),$t=J.createLinearGradient(0,ve,0,ve+Fe);$t.addColorStop(0,`hsla(${xe},${Ut}%,${ot+12}%,${jt})`),$t.addColorStop(1,`hsla(${xe},${Ut}%,${ot-26}%,${jt*.8})`),J.fillStyle=$t,J.fillRect(U,ve,Ze,Fe),J.fillStyle="rgba(0,0,0,.5)",_t()<.5&&J.fillRect(U,ve,Ze*Te(.15,.4),Fe),_t()<.35&&J.fillRect(U,ve,Ze,Fe*Te(.2,.5)),J.fillStyle="#000",J.fillRect(U+Ze*.48,ve,2,Fe),J.fillRect(U,ve+Fe*.7,Ze,1.5)}return ln(J,1,1)}),R=[[],[],[]],k=[],S=(le,J,z)=>r.near(le,J)[0]>e.w/2+5+z;for(let le=0;le<r.L;){let J=Te(11,22);for(let z of[1,-1])for(let Z=0;Z<3;Z++){let be=Te(12,20),Re=e.w/2+6.4+be/2+Z*24;r.at(le+Z*6,z*Re,oe);let Le=r.yaw;if(!S(oe.x,oe.z,be*.45))continue;let Me=Z===0?Te(11,34):Z===1?Te(26,70):Te(48,130);R[Math.floor(_t()*3)].push([oe.x,Me/2,oe.z,Le,be,Me,J*.94]),Z===0&&k.push([le,z,Me,J])}le+=J}R.forEach((le,J)=>{let z=new ct({color:[1776935,2302251,1448482][J],roughness:.55,metalness:.25,emissive:16777215,emissiveMap:L[J],emissiveIntensity:p?1.15:.05});p||z.color.multiplyScalar(6),z.onBeforeCompile=Z=>{Z.vertexShader=Z.vertexShader.replace("#include <uv_vertex>",`#include <uv_vertex>
vec3 sc=vec3(length(instanceMatrix[0].xyz),length(instanceMatrix[1].xyz),length(instanceMatrix[2].xyz));vec2 bu=abs(normal.x)>.5?vec2(position.z*sc.z,position.y*sc.y):vec2(position.x*sc.x,position.y*sc.y);
float sd=fract(sin(dot(instanceMatrix[3].xz,vec2(12.9,78.2)))*43758.5);vEmissiveMapUv=abs(normal.y)>.5?vec2(0.):(bu/vec2(21.,37.)+floor(sd*vec2(9.,7.))/vec2(10.,16.));`)},ie(re(new mt(1,1,1),z,le))});let P=Xi(2048,1024);for(let le=0;le<8;le++){let J=[350,24,200,42,205,0,300,160][le],z=le%2*1024,Z=(le>>1)*256,be=[1,0,1,0,1,0,1,0][le],Re=P.createLinearGradient(0,Z+70,0,Z+256);P.save(),P.beginPath(),P.rect(z,Z,1024,256),P.clip(),Re.addColorStop(0,be?"#cfe0ea":"#e8b878"),Re.addColorStop(.55,be?"#8fa3b0":"#a8713a"),Re.addColorStop(1,"#2a1c14"),P.fillStyle=Re,P.fillRect(z,Z+60,1024,196);for(let xe=0;xe<3;xe++){let U=Z+118+xe*34;P.fillStyle="rgba(30,20,14,.55)",P.fillRect(z,U+22,1024,4);for(let ve=z+6;ve<z+1020;){let Ze=Te(7,20),Fe=Te(10,21);P.fillStyle=`hsla(${Te(0,360)},${Te(25,70)}%,${Te(28,62)}%,.8)`,P.fillRect(ve,U+22-Fe,Ze,Fe),ve+=Ze+Te(1,5)}}for(let xe=0;xe<7;xe++){let U=z+Te(20,1e3),ve=Te(.85,1.1);P.fillStyle=`rgba(12,9,12,${Te(.7,.95)})`,P.beginPath(),P.ellipse(U,Z+142,8*ve,10*ve,0,0,7),P.fill(),P.beginPath(),P.roundRect(U-16*ve,Z+153,32*ve,110,11),P.fill()}for(let xe=0;xe<5;xe++)P.fillStyle="rgba(255,250,235,.9)",P.fillRect(z+90+xe*205,Z+72,70,5);P.fillStyle="#0c0d11";for(let xe=0;xe<=6;xe++)P.fillRect(z+xe*170-4,Z+60,8,196);P.fillRect(z,Z+238,1024,18),P.fillStyle="rgba(255,255,255,.05)";for(let xe=0;xe<6;xe++)P.beginPath(),P.moveTo(z+xe*170+40,Z+60),P.lineTo(z+xe*170+90,Z+60),P.lineTo(z+xe*170+40,Z+256),P.lineTo(z+xe*170-10,Z+256),P.fill();let Le=P.createLinearGradient(0,Z,0,Z+62);Le.addColorStop(0,`hsl(${J},80%,44%)`),Le.addColorStop(1,`hsl(${J},85%,30%)`),P.fillStyle=Le,P.fillRect(z,Z,1024,62),P.fillStyle=`hsl(${J},90%,72%)`,P.fillRect(z,Z+58,1024,4),P.fillStyle="#fff",P.font="800 46px "+Yc,P.textAlign="center",P.textBaseline="middle";let Me=["ラーメン","居酒屋","コンビニ","喫茶店","薬局","焼肉","カラオケ","本屋"][le];P.fillText(Me,z+300,Z+32),P.font="700 26px Arial",P.fillText(["RAMEN 24H","IZAKAYA","MART 24","COFFEE","DRUG STORE","YAKINIKU","KARAOKE","BOOKS"][le],z+740,Z+33),P.restore()}let O=le=>r.yaw+(le>0?Math.PI/2:-Math.PI/2),te=e.w/2+6.4,B=new vt({map:ln(P),color:p?16777215:10068136});B.onBeforeCompile=le=>{le.vertexShader=le.vertexShader.replace("#include <uv_vertex>",`#include <uv_vertex>
float sd=floor(fract(sin(dot(instanceMatrix[3].xz,vec2(12.9,78.2)))*43758.5)*8.);vMapUv=vec2((uv.x+mod(sd,2.))/2.,1.-(1.-uv.y+floor(sd/2.))/4.);`)},ie(re(new bt(1,1),B,k.map(le=>(r.at(le[0],le[1]*(te-.06),oe),[oe.x,2.16,oe.z,O(le[1]),le[3]*.92,4,1])),0));let ae=["東京","ラーメン","カラオケ","ホテル","寿司","居酒屋","薬","ゲーム","銀座","焼肉","渋谷","喫茶"],Y=Xi(1536,512);ae.forEach((le,J)=>{let z=[345,190,48,320,12,210,130,280,50,0,175,30][J],Z=J*128,be=J%3===0,Re=le.length,Le=Math.min(100,470/Re);Y.fillStyle="#0a0a12",Y.fillRect(Z,0,128,512),Y.fillStyle=be?`hsl(${z},90%,46%)`:"#0d0d16",Y.fillRect(Z+6,6,116,500),Y.strokeStyle=`hsl(${z},100%,65%)`,Y.lineWidth=7,Y.strokeRect(Z+9,9,110,494),Y.fillStyle=be?"#fff":`hsl(${z},100%,70%)`,Y.font=`800 ${Le}px ${Yc}`,Y.textAlign="center",Y.textBaseline="middle",[...le].forEach((Me,xe)=>Y.fillText(Me,Z+64,256+(xe-(Re-1)/2)*Le*1.02))});let he=new vt({map:ln(Y),side:zt,color:new me(1,1,1).multiplyScalar(p?1.5:.9)});he.onBeforeCompile=le=>{le.vertexShader=le.vertexShader.replace("#include <uv_vertex>",`#include <uv_vertex>
float sd=floor(fract(sin(dot(instanceMatrix[3].xz,vec2(39.3,11.1)))*43758.5)*12.);vMapUv=vec2((uv.x+sd)/12.,uv.y);`)};let Se=[];for(let le of k)for(let J=0;J<(_t()<.75?1:2);J++){let z=Te(5,Math.min(13,le[2]*.55));r.at(le[0]+Te(-.35,.35)*le[3],le[1]*(te-z*.125-.1),oe),Se.push([oe.x,Te(4.6,5.6)+z/2+J*z,oe.z,r.yaw+Math.PI,z*.25,z,1])}ie(re(new bt(1,1),he,Se,0));let we=co([new pi(.07,.11,7.4,8).translate(0,3.7,0),new mt(2.4,.08,.12).translate(-1.15,7.4,0)]),Ae=[];for(let le=0;le<r.L;le+=27)for(let J of[1,-1])r.at(le+(J>0?0:13),J*(e.w/2+.9),oe),Ae.push([oe.x,0,oe.z,r.yaw+(J>0?Math.PI:0),1]);if(ie(re(we,new ct({color:3816773,metalness:.6,roughness:.4}),Ae,0)),ie(re(new mt(.75,.08,.26).translate(-2.1,7.34,0),new vt({color:p?new me(4,3.5,2.8):8947848}),Ae,0)),p){let le=Xi(128,128),J=le.createRadialGradient(64,64,0,64,64,64);J.addColorStop(0,"rgba(255,226,180,.55)"),J.addColorStop(1,"rgba(255,200,140,0)"),le.fillStyle=J,le.fillRect(0,0,128,128),re(new bt(1,1).rotateX(-Math.PI/2),new vt({map:ln(le),transparent:!0,blending:Au,depthWrite:!1,opacity:.5}),Ae.map(z=>[z[0]-Math.cos(z[3])*2.6,.03,z[2]+Math.sin(z[3])*2.6,0,15]),0).renderOrder=3}[["渋谷","Shibuya"],["銀座","Ginza"],["新宿","Shinjuku"],["上野","Ueno"],["東京","Tokyo"]].forEach((le,J)=>{let z=Xi(1024,320);z.fillStyle="#0d6b47",z.fillRect(0,0,1024,320),z.strokeStyle="#fff",z.lineWidth=8,z.strokeRect(12,12,1e3,296),z.fillStyle="#fff",z.textAlign="center",z.font="800 104px "+Yc,z.fillText(le[0],340,150),z.font="600 62px Arial",z.fillText(le[1],340,250),z.font="800 150px Arial",z.fillText("↑",800,210);let Z=e.w+3,be=new yt,Re=new ct({color:7041144,metalness:.6,roughness:.4}),Le=ln(z);for(let U of[1,-1]){let ve=new Ne(new pi(.16,.2,7.6,10),Re);ve.position.set(U*Z/2,3.8,0),be.add(ve)}let Me=new Ne(new mt(Z,.3,.3),Re);Me.position.y=7.5,be.add(Me);let xe=new Ne(new bt(6.6,2.1),new ct({map:Le,emissive:16777215,emissiveMap:Le,emissiveIntensity:p?.75:.1}));xe.position.set(-Z/4+.6,6.5,-.2),xe.rotation.y=Math.PI,be.add(xe),r.at(140+J*r.L/5,0,oe),be.position.copy(oe),be.rotation.y=r.yaw,s.add(be),u&&ee.add(be.clone())});let Ue=(le,J,z)=>{let Z=J.clone().sub(le),be=Z.length(),Re=new mt(z,be,z);return Re.applyQuaternion(new ci().setFromUnitVectors(new E(0,1,0),Z.normalize())),Re.translate((le.x+J.x)/2,(le.y+J.y)/2,(le.z+J.z)/2)},qe=[],Be=le=>58*Math.pow(1-le/333,2.1)+2.2*(1-le/333)+.8,_e=[0,22,42,60,77,92,106,119,131,142,152,162,172,182,192,202,212,222,232,242,252,262,272],Ge=(le,J)=>{let z=Be(J),Z=le*Math.PI/2+Math.PI/4;return new E(Math.cos(Z)*z,J,Math.sin(Z)*z)};for(let le=0;le<_e.length-1;le++)for(let J=0;J<4;J++)qe.push(Ue(Ge(J,_e[le]),Ge(J,_e[le+1]),1.5),Ue(Ge(J,_e[le+1]),Ge(J+1,_e[le+1]),.8)),le&&qe.push(Ue(Ge(J,_e[le]),Ge(J+1,_e[le+1]),.7),Ue(Ge(J+1,_e[le]),Ge(J,_e[le+1]),.7));qe.push(new pi(.5,1.1,60,6).translate(0,302,0));let nt=new yt;nt.add(new Ne(co(qe),new vt({color:p?new me(2.1,.62,.16):14174506})),new Ne(co([new mt(27,11,27).translate(0,148,0),new pi(6.5,6.5,9,12).translate(0,246,0)]),new vt({color:p?new me(1.7,1.5,1.25):15263976}))),s.add(nt),u&&ee.add(nt.clone())}function Q(){let _=new bt(2500,2500,190,190).rotateX(-Math.PI/2),M=_.attributes.position,C=[],L=new me,R=(z,Z,be)=>Math.hypot(z,Z/1.12)>Math.hypot(r.P[be].x,r.P[be].z/1.12),k=(z,Z)=>{let[be,Re]=r.near(z,Z),Le=r.P[Re].y,Me=(za(z*.0045+9,Z*.0045+3)-.42)*(d?150:c?70:88)+(za(z*.02,Z*.02)-.5)*7,xe=c&&R(z,Z,Re)?Dr(be,e.w/2+3,e.w/2+46):Dr(be,e.w/2+12,e.w/2+(c?60:72));return c&&(Me=R(z,Z,Re)?-36:Math.abs(Me)*1.1+6),(Le-.3)*(1-xe)+(Me+(c&&Me<0?0:Le*.6+6))*xe},S=(d?[14674160,12175316,8226705]:c?[9144910,10852962,12035722]:i==="aksam"?[6056492,4149798,7035962]:[5204780,3559722,7168836]).map(z=>new me(z));for(let z=0;z<M.count;z++){let Z=M.getX(z),be=M.getZ(z);M.setY(z,k(Z,be)),L.copy(S[0]).lerp(S[1],si.clamp(za(Z*.03,be*.03)*1.7-.35,0,1)),C.push(L.r,L.g,L.b)}_.computeVertexNormals();let P=_.attributes.normal;for(let z=0;z<M.count;z++){let Z=Dr(1-P.getY(z),.1,.3);C[z*3]+=(S[2].r-C[z*3])*Z,C[z*3+1]+=(S[2].g-C[z*3+1])*Z,C[z*3+2]+=(S[2].b-C[z*3+2])*Z}_.setAttribute("color",new Ie(C,3));let O=[];for(let z=0;z<M.count;z++){let Z=M.getX(z),be=M.getZ(z),Re=r.near(Z,be)[0];O.push(si.clamp(za(Z*.03,be*.03)*2.4-.75+(Re<16?.5:0),0,1),Dr(1-P.getY(z),c?.06:.12,c?.2:.32),.78+.44*za(Z*.011+4,be*.011))}_.setAttribute("mk",new Ie(O,3)),_.deleteAttribute("color");let te=(z,Z,be,Re,Le)=>{let Me=new ct({map:fi[z],roughness:1,envMapIntensity:.7,...Re});return Me.onBeforeCompile=xe=>{Object.assign(xe.uniforms,{t2:{value:fi[Z]},t3:{value:fi[be]}}),xe.vertexShader=xe.vertexShader.replace("#include <common>",`#include <common>
varying vec3 wP,vK;${Le?"attribute vec3 mk;":""}`).replace("#include <begin_vertex>",`#include <begin_vertex>
wP=(modelMatrix*vec4(position,1.)).xyz;vK=${Le?"mk":"vec3(uv.x,0.,1.)"};`),xe.fragmentShader=xe.fragmentShader.replace("#include <common>",`#include <common>
varying vec3 wP,vK;uniform sampler2D t2,t3;
vec3 iki(sampler2D t,vec2 p){return mix(texture2D(t,p).rgb,texture2D(t,p.yx*.27+.37).rgb,.45);}`).replace("#include <map_fragment>",`vec3 A=iki(map,wP.xz*.30),B=iki(t2,wP.xz*.24),K=iki(t3,vec2(wP.x+wP.z,wP.y*1.3)*.09);
float w=vK.x;${Le?"":`w=smoothstep(.25,.8,${Le===0?"vK.x":"1.-vK.x"}+(A.g-.25)*.9);`}vec3 G=mix(A,B,smoothstep(.35,.65,w+(A.g-B.g)*.5));G=mix(G,K,vK.y);diffuseColor.rgb*=G*vK.z;`)},Me.customProgramCacheKey=()=>"zemin"+Le,Me},B=d?["karz","karz","kaya",{color:16054527}]:c?["kuru","yes","kaya",{color:new me(1.15,1.1,1)}]:["orm","yes","kaya",{color:i==="aksam"?new me(.85,.78,.55):new me(.72,.85,.55)}],ae=new Ne(_,te(...B,1));ae.receiveShadow=!0,s.add(ae);let Y=(z,Z)=>{let be=13.157894736842104,Re=(z+2500/2)/be,Le=(Z+2500/2)/be,Me=Math.floor(Re),xe=Math.floor(Le);if(Me<0||xe<0||Me>=190||xe>=190)return 0;let U=Re-Me,ve=Le-xe,Ze=(Fe,jt)=>M.getY(jt*191+Fe);return(Ze(Me,xe)*(1-U)+Ze(Me+1,xe)*U)*(1-ve)+(Ze(Me,xe+1)*(1-U)+Ze(Me+1,xe+1)*U)*ve};for(let z of[1,-1]){let Z=e.w/2*z,be=(e.w/2+3.4)*z,Re=new Ne(z>0?Oa(r,Z,be,-.01,3,-.6):Oa(r,be,Z,-.6,3,-.01),te(d?"karz":c?"kuru":"orm",d?"karz":"yes","kaya",{color:d?16054527:c?new me(1.35,1.25,1.1):new me(.85,.82,.66)},z>0?0:null));Re.receiveShadow=!0,s.add(Re)}let he={camb:[6.3,14.2,.24],fidan:[5.5,8.91,.2],fidk:[5.5,8.91,.2],ada:[4.64,3.44,.12],jak:[25.68,19.66,.3]},Se={},we=(z,Z,be)=>{let[Re,Le]=r.near(z,Z);if(Re<e.w/2+(be?6:4.2))return;let Me=Y(z,Z)-.12;if(c&&(Me<-4||R(z,Z,Le)&&Re>14))return;let xe=_t(),U,ve;d?(U="fidk",ve=Te(.8,1.9)):c?(U=xe<.84?"ada":"fidan",ve=U==="ada"?Te(.8,1.7):Te(.7,1.3)):(U=xe<.4?"camb":xe<.93||Re<20?"fidan":"jak",ve=U==="camb"?Te(.85,1.45):U==="fidan"?Te(.55,1.55):Te(.5,.8));let Ze=Te(.8,1.12)*(1-.3*Dr(Re,12,40)),Fe=new me(Ze,Ze,Ze*Te(.92,1.04));i==="aksam"&&U==="jak"&&Fe.multiply(new me(1.9,1,.35)),U==="ada"&&Fe.multiply(new me(1.05,1,.95)),(Se[U]||=[]).push([z,Me,Z,ve,ve*Te(.92,1.1),_t()*8,Fe])};for(let z=0;z<r.L;z+=2.1)for(let Z of[1,-1])for(let be=0;be<5;be++)_t()>(c?be?.2:.3:1)||(r.at(z+Te(-2,2),Z*(e.w/2+4.4+Math.pow(_t(),1.5)*(12+be*18)),oe),we(oe.x,oe.z));for(let z=0;z<(c?1600:7e3);z++)we(Te(-900,900),Te(-950,950),1);let Ae=`attribute vec4 ek;uniform vec3 olc,gun;varying vec4 vC;varying vec2 vQ;varying float vG;
vec3 levha(vec3 bak,out vec3 nn){vec3 o=vec3(instanceMatrix[3].x,0.,instanceMatrix[3].z);vec3 d=normalize(vec3(bak.x,0.,bak.z)-o);vec3 sag=vec3(d.z,0.,-d.x);
float a=mod(atan(d.x,d.z)/6.2831853*8.+ek.x,8.),i=floor(a),f=a-i;vec2 k0=vec2(mod(i,4.),floor(i/4.)),k1;float j=mod(i+1.,8.);k1=vec2(mod(j,4.),floor(j/4.));
vec2 q=vec2(.5+position.x*.992,1.-position.y);vC=vec4((k0+q)*vec2(.25,.5),(k1+q)*vec2(.25,.5));vC.yw=1.-vC.yw;vG=smoothstep(.44,.56,f);vQ=position.xy;
nn=normalize(sag*position.x*1.5+d*.75+vec3(0.,.25+position.y*.6,0.));return sag*position.x*olc.x+vec3(0.,position.y*olc.y,0.);}`,Ue="varying vec4 vC;varying vec2 vQ;varying float vG;",qe=`vec4 k1=texture2D(map,vC.xy),k2=texture2D(map,vC.zw),kt=vG>fract(52.9829189*fract(dot(gl_FragCoord.xy,vec2(.06711056,.00583715))))?k2:k1;
{vec2 dx=dFdx(vC.xy)*vec2(1280.),dy=dFdy(vC.xy)*vec2(1280.);float mp=max(0.,.5*log2(max(dot(dx,dx),dot(dy,dy))));kt.a*=1.+mp*.35;}`;for(let z in Se){let Z=Se[z],[be,Re]=he[z],Le=new bt(1,1).translate(0,.5,0),Me={olc:{value:new E(be,Re,0)},gun:{value:b},gk:{value:g.clone().lerp(new me(f.s),i==="aksam"&&t==="acik"?.55:.1).multiplyScalar(p?.35:i==="aksam"?.95:.5)}},xe=new Tr({map:fi[z],alphaTest:.42,side:zt});xe.alphaToCoverage=!0,xe.onBeforeCompile=ve=>{Object.assign(ve.uniforms,Me),ve.vertexShader=ve.vertexShader.replace("#include <common>",`#include <common>
`+Ae).replace("#include <beginnormal_vertex>","vec3 nn;vec3 lp=levha(cameraPosition,nn);vec3 objectNormal=nn;").replace("#include <begin_vertex>","vec3 transformed=lp;"),ve.fragmentShader=ve.fragmentShader.replace("#include <common>",`#include <common>
`+Ue).replace("#include <map_fragment>",qe+`diffuseColor*=vec4(kt.rgb*${d?"1.7":"1.75"},kt.a);`).replace("#include <normal_fragment_begin>","vec3 normal=normalize(vNormal);vec3 nonPerturbedNormal=normal;").replace("#include <lights_fragment_end>",`#include <lights_fragment_end>
reflectedLight.indirectDiffuse+=diffuseColor.rgb*gk;reflectedLight.directDiffuse*=.8;`).replace("uniform vec3 diffuse;","uniform vec3 diffuse,gk;")};let U=new pr({depthPacking:Fu,map:fi[z],alphaTest:.4,side:zt});U.onBeforeCompile=ve=>{Object.assign(ve.uniforms,Me),ve.vertexShader=ve.vertexShader.replace("#include <common>",`#include <common>
`+Ae).replace("#include <begin_vertex>","vec3 nn;vec3 transformed=levha(instanceMatrix[3].xyz+gun*100.,nn);"),ve.fragmentShader=ve.fragmentShader.replace("#include <common>",`#include <common>
`+Ue).replace("#include <map_fragment>",qe+"diffuseColor.a*=kt.a;")};for(let[ve,Ze,Fe]of Pe(Z,260)){let jt=Le.clone(),Ut=new Float32Array(ve.length*4),ot=new gr(jt,xe,ve.length);ot.customDepthMaterial=U,ot.castShadow=!0;let $t=1e9,Ui=-1e9;ve.forEach((Ve,Mt)=>{q.makeScale(Ve[3],Ve[4],Ve[3]),q.setPosition(Ve[0],Ve[1],Ve[2]),ot.setMatrixAt(Mt,q),ot.setColorAt(Mt,Ve[6]),Ut[Mt*4]=Ve[5],$t=Math.min($t,Ve[1]),Ui=Math.max(Ui,Ve[1]+Re*Ve[4])}),ot.boundingSphere=new hi(new E(Ze,($t+Ui)/2,Fe),Math.hypot(185+be,(Ui-$t)/2)),jt.setAttribute("ek",new Vn(Ut,4)),s.add(ot)}}if(!d){let z=c||i==="aksam",Z=new bt(2.5,.94).translate(0,.4,0),be=[];for(let Me=0;Me<r.L;Me+=.5)for(let xe of[1,-1])for(let U=0;U<3;U++){r.at(Me,xe*(e.w/2+1.7+Math.pow(_t(),1.5)*11),oe);let[ve,Ze]=r.near(oe.x,oe.z);if(ve<e.w/2+1.5)continue;let Fe=ve<e.w/2+3.4?Math.max(r.P[Ze].y-.03-(ve-e.w/2)*.175,Y(oe.x,oe.z)):Y(oe.x,oe.z);if(Fe<-7)continue;let jt=Te(.35,1)*(ve<e.w/2+3?.62:1),Ut=Te(.75,1.2),ot=[oe.x,Fe-.03,oe.z,0,jt*1.1*(_t()<.5?-1:1),jt,1];ot.c=new me(Ut*2.2,Ut*2.2,Ut*2),be.push(ot)}let Re=new Tr({map:fi[z?"otk":"ot"],alphaTest:.4,side:zt});Re.alphaToCoverage=!0;let Le={value:g.clone().lerp(new me(f.s),.3).multiplyScalar(p?.3:.75)};Re.onBeforeCompile=Me=>{Me.uniforms.gk=Le,Me.fragmentShader=Me.fragmentShader.replace("uniform vec3 diffuse;","uniform vec3 diffuse,gk;").replace("#include <lights_fragment_end>",`#include <lights_fragment_end>
reflectedLight.indirectDiffuse+=diffuseColor.rgb*gk;`),Me.vertexShader=Me.vertexShader.replace("#include <beginnormal_vertex>","vec3 objectNormal=vec3(0.,1.,0.);").replace("#include <begin_vertex>","vec3 oo=instanceMatrix[3].xyz,dd=normalize(vec3(cameraPosition.x-oo.x,0.,cameraPosition.z-oo.z));vec3 transformed=vec3(position.x*dd.z,position.y+sin(oo.x*3.+oo.z)*.02,-position.x*dd.x*instanceMatrix[0].x);"),Me.fragmentShader=Me.fragmentShader.replace("#include <map_fragment>",`#include <map_fragment>
diffuseColor.rgb*=mix(1.9,1.,smoothstep(0.,.45,vMapUv.y));diffuseColor.a*=smoothstep(.0,.16,vMapUv.y+diffuseColor.g*.5-.05);`).replace("#include <normal_fragment_begin>","vec3 normal=normalize(vNormal);vec3 nonPerturbedNormal=normal;")};for(let[Me,xe,U]of Pe(be,60)){let ve=re(Z.clone(),Re,Me,0);ve.receiveShadow=!0,ve.frustumCulled=!0,ve.computeBoundingSphere(),(a.userData.yakin||=[]).push([ve,xe,U,215])}}let Be=new Sr(1,1),_e=Be.attributes.position,Ge=[];for(let z=0;z<_e.count;z++){let Z=.75+.5*Ur(_e.getX(z)*3+5,_e.getZ(z)*3+_e.getY(z)*2);_e.setXYZ(z,_e.getX(z)*Z,_e.getY(z)*Z*.7,_e.getZ(z)*Z)}Be.computeVertexNormals();for(let z=0;z<520;z++)r.at(Te(0,r.L),(_t()<.5?1:-1)*(e.w/2+Te(4,24)),oe),!(r.near(oe.x,oe.z)[0]<e.w/2+3.4)&&Ge.push([oe.x,Math.max(Y(oe.x,oe.z),-9)+.05,oe.z,Te(0,6),Te(.25,1.4)]);re(Be,new ct({map:fi.kaya,color:d?14279918:new me(1.2,1.15,1.05),roughness:1}),Ge);let nt=[],le=new ct({color:12173510,metalness:.7,roughness:.38,side:zt});for(let z of[1,-1]){let Z=[],be=[],Re=!1,Le=0;for(let U=0;U<=r.N;U++){let ve=U*r.d,Ze=z*(e.w/2+.75);r.at(ve,Ze,oe);let Fe=r.K[U%r.N];if(!(c?R(oe.x,oe.z,U%r.N):Math.abs(Fe)>.0032)){Re=!1;continue}[.42,.52,.58,.68,.78].forEach((ot,$t)=>{r.at(ve,Ze+($t%2?-.05:.02)*z,oe),Z.push(oe.x,oe.y+ot,oe.z)});let Ut=Z.length/3-5;if(Re)for(let ot=0;ot<4;ot++)be.push(Le+ot,Le+ot+1,Ut+ot,Le+ot+1,Ut+ot+1,Ut+ot);Le=Ut,Re=!0,U%2===0&&(r.at(ve,Ze+.1*z,oe),nt.push([oe.x,oe.y+.25,oe.z,r.yaw,1]))}if(!be.length)continue;let Me=new at;Me.setAttribute("position",new Ie(Z,3)),Me.setIndex(be),Me.computeVertexNormals();let xe=new Ne(Me,le);xe.castShadow=!0,s.add(xe)}nt.length&&re(new mt(.1,1.05,.12),new ct({color:9080982,metalness:.5,roughness:.5}),nt);let J=[];for(let z=0;z<r.L;z+=25)for(let Z of[1,-1])r.at(z,Z*(e.w/2+.95),oe),J.push([oe.x,oe.y+.38,oe.z,r.yaw,1]);re(new mt(.11,1.05,.05),new ct({color:15856629,roughness:.6}),J),re(new mt(.12,.13,.055),new vt({color:p?new me(2.4,.5,.2):12728866}),J.map(z=>[z[0],z[1]+.32,z[2],z[3],1]),0);for(let z=0;z<2;z++){let be=[],Re=[],Le=1500+z*520,Me=new me(d?14674162:c?8360870:4151894).lerp(g,z?.72:.5);for(let ve=0;ve<=220;ve++){let Ze=ve/220*Math.PI*2,Fe=(d?420:c?170:250)*(.35+za(Math.cos(Ze)*3.2+z*9+20,Math.sin(Ze)*3.2+20)*1.15)*(1+z*.45);be.push(Math.cos(Ze)*Le,-60,Math.sin(Ze)*Le,Math.cos(Ze)*(Le+260),Fe,Math.sin(Ze)*(Le+260)),ve<220&&Re.push(ve*2,ve*2+1,ve*2+2,ve*2+1,ve*2+3,ve*2+2)}let xe=new at;xe.setAttribute("position",new Ie(be,3)),xe.setIndex(Re);let U=new Ne(xe,new vt({color:p?Me.multiplyScalar(.35):Me,fog:!1,side:zt,transparent:!0,depthWrite:!1,opacity:t==="sis"?0:t==="acik"?1:.22}));U.renderOrder=-2-z,s.add(U)}if(c){let z=Xi(512,512),Z=z.createImageData(512,512),be=[];for(let Ve=0;Ve<34;Ve++){let Mt=2+Math.floor(Math.pow(_t(),1.6)*30),Xt=Te(-1.1,1.1)+(_t()<.3?2:0),Et=Math.round(Math.cos(Xt)*Mt),gi=Math.round(Math.sin(Xt)*Mt);(Et||gi)&&be.push([Et,gi,Te(0,6.28),1/Math.pow(Math.hypot(Et,gi),.95)])}let Re=new Float32Array(512*512);for(let Ve=0;Ve<512;Ve++)for(let Mt=0;Mt<512;Mt++){let Xt=0;for(let[Et,gi,Rn,Ji]of be){let Ni=Math.sin((Et*Mt+gi*Ve)/512*6.2831853+Rn)*.5+.5;Xt+=(1-Math.pow(1-Ni,1.6))*Ji}Re[Ve*512+Mt]=Xt}let Le=1e9,Me=-1e9;for(let Ve of Re)Le=Math.min(Le,Ve),Me=Math.max(Me,Ve);for(let Ve=0;Ve<512;Ve++)for(let Mt=0;Mt<512;Mt++){let Xt=Re[Ve*512+Mt],Et=(Ve*512+Mt)*4;Z.data[Et]=128+(Re[Ve*512+(Mt+1)%512]-Xt)*900,Z.data[Et+1]=128+(Re[(Ve+1)%512*512+Mt]-Xt)*900,Z.data[Et+2]=Math.max(0,Math.min(255,(Xt-Le)/(Me-Le)*255)),Z.data[Et+3]=255}z.putImageData(Z,0,0);let xe=ln(z,0,1),U=new bt(2500,2500,190,190).rotateX(-Math.PI/2),ve=U.attributes.position,Ze=new Float32Array(ve.count);for(let Ve=0;Ve<ve.count;Ve++)Ze[Ve]=-10-M.getY(Ve);U.setAttribute("dp",new Tt(Ze,1));let Fe={n:{value:xe},t:{value:0},m:{value:y||null},q:{value:new E(Math.atan2(b.z,b.x),t!=="acik"?.467:i==="aksam"?.612:.595,w)},hz:{value:g},ug:{value:T},sc:{value:new me(f.s).multiplyScalar((1-x)*(p?.25:1))},dr:{value:new me(p?133650:i==="aksam"?666693:276830)},sg:{value:new me(p?401450:i==="aksam"?2785158:3129533)},ay:{value:(p?.12:i==="aksam"?.55:.9)*(1-x*.4)},fd:{value:a.fog.density},ka:{value:y?1:0}},jt=new Jt({uniforms:Fe,vertexShader:"attribute float dp;varying vec3 w;varying float d;void main(){d=dp;w=(modelMatrix*vec4(position,1.)).xyz;gl_Position=projectionMatrix*viewMatrix*vec4(w,1.);"+ad.replace("KZ","-(viewMatrix*vec4(w,1.)).z")+"}",fragmentShader:`uniform sampler2D n,m;uniform float t,ay,fd,ka;uniform vec3 q,hz,ug,sc,dr,sg;varying vec3 w;varying float d;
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
}`}),Ut=new Ne(U,jt);Ut.position.y=-10,s.add(Ut),o.push(Ve=>Fe.t.value=Ve);let ot=new Ne(new Xn(1240,2600,64).rotateX(-Math.PI/2),jt);ot.geometry.setAttribute("dp",new Tt(new Float32Array(ot.geometry.attributes.position.count).fill(30),1)),ot.position.y=-10.2,s.add(ot);let $t=[],Ui=[];for(let Ve=0;Ve<90;Ve++){r.at(Te(0,r.L),0,oe);let Mt=1-Te(.05,.2),Xt=oe.x*Mt,Et=oe.z*Mt,gi=r.near(Xt,Et)[0];if(gi<18||gi>140)continue;let Rn=Y(Xt,Et),Ji=Te(5,9),Ni=Te(4,7),qa=Te(0,6),Cn=Te(.8,1.3);$t.push([Xt,Rn+Ni/2-1,Et,qa,Ji,Ni+2,Ji*Cn]),Ui.push([Xt,Rn+Ni+.1,Et,qa,Ji*1.05,.4,Ji*Cn*1.05])}re(new mt(1,1,1),new ct({color:15986662,roughness:.9}),$t),re(new mt(1,1,1),new ct({color:3108784,roughness:.8}),Ui)}}if(t==="yagmur"||t==="kar"){let ee=t==="kar",ie=ee?5200:4200,_=[],M=[];for(let k=0;k<ie;k++){let S=Te(-26,26),P=Te(0,20),O=Te(-26,26),te=_t()*.999;_.push(S,P,O),M.push(te),ee||(_.push(S,P,O),M.push(te+2))}let C=new at;C.setAttribute("position",new Ie(_,3)),C.setAttribute("s",new Ie(M,1));let L={t:{value:0},c:{value:new E},v:{value:new E},col:{value:new me(ee?p?9412789:16777215:p?10466008:13621472)}},R=new(ee?Vs:Gs)(C,new Jt({transparent:!0,depthWrite:!1,uniforms:L,vertexShader:`attribute float s;uniform float t;uniform vec3 c,v;varying float a;void main(){float q=fract(s),e=step(1.5,s);vec3 p=position;float f=${ee?"2.2+q":"17.+q*5."};p.y-=t*f;
${ee?"p.x+=sin(t*.9+q*40.)*1.1;p.z+=cos(t*.7+q*30.)*1.1;":""}p=mod(p-c+vec3(26.,3.,26.),vec3(52.,20.,52.))-vec3(26.,3.,26.)+c;${ee?"":"p-=e*(vec3(0.,-f,0.)-v)*.028;"}
vec4 m=viewMatrix*vec4(p,1.);gl_Position=projectionMatrix*m;a=${ee?".95":"mix(.42,.05,e)"}*smoothstep(1.5,5.,-m.z)*smoothstep(26.,12.,-m.z);${ee?"gl_PointSize=(38.+q*46.)/max(.5,-m.z);":""}}`,fragmentShader:`uniform vec3 col;varying float a;void main(){float k=1.;${ee?"k=smoothstep(.5,.12,length(gl_PointCoord-.5));":""}gl_FragColor=vec4(col,a*k);
#include <colorspace_fragment>
}`}));R.frustumCulled=!1,R.renderOrder=9,a.add(R),o.push((k,S,P,O)=>{L.t.value=k,L.c.value.copy(S),O&&L.v.value.copy(O)})}return{Y:r,up:o,wet:u,nt:p,snow:d,tk:l,gok:I}}var Ki=[["İnci beyazı",15330542],["Gümüş",11450045],["Gece siyahı",1316635],["Gök mavisi",3108788],["Kiraz",9376800],["Yeşil",2575166]],wm={acik:1,bulut:1,sis:.97,yagmur:.8,kar:.6},po={kolay:["Kolay",.84,.72],orta:["Orta",.92,.84],zor:["Zor",1,.95]},Jc={tokyo:60,orman:90,sahil:90,kar:70},It=si.clamp,ki=si.lerp,fo=class{constructor(e){this.el=e;let t=this.ren=new Us({antialias:!1,powerPreference:"high-performance",preserveDrawingBuffer:!window.VARLIK}),i=t.getContext(),n=i.getExtension("WEBGL_debug_renderer_info");this.kart=String(i.getParameter(n?n.UNMASKED_RENDERER_WEBGL:i.RENDERER)),this.sade=/swiftshader|software|llvmpipe|basic render/i.test(this.kart)||/[?&]sade=1/.test(location.search),t.setPixelRatio(this.sade?.4:Math.min(2,window.devicePixelRatio||1)),this.duz=this.sade,t.toneMapping=Cu,t.shadowMap.enabled=!this.sade,t.shadowMap.type=Eu,e.append(t.domElement),this.cam=new Yt(58,1,.3,4200),this.in={steer:0,gas:1,fren:0,guc:0},this.renk=0,this.boy=()=>{var o;let r=e.clientWidth,s=e.clientHeight;t.setSize(r,s),this.cam.aspect=r/s,this.cam.updateProjectionMatrix(),(o=this.comp)==null||o.boy(r,s,t.getPixelRatio())},addEventListener("resize",this.boy)}bosalt(){var i,n,r;let e=this.sc;if(!e)return;let t=s=>{for(let o in s){let l=s[o];l!=null&&l.isTexture&&l.dispose()}for(let o in s.uniforms||{}){let l=s.uniforms[o].value;l!=null&&l.isTexture&&l.dispose()}s.dispose()};e.traverse(s=>{var o,l,c;(o=s.geometry)==null||o.dispose(),s.material&&[].concat(s.material).forEach(t),s.isInstancedMesh&&s.dispose(),(c=(l=s.shadow)==null?void 0:l.map)==null||c.dispose()}),(i=e.userData.ort)==null||i.dispose(),(n=e.background)!=null&&n.isTexture&&e.background.dispose(),(r=this.comp)==null||r.birak(),this.ren.renderLists.dispose(),this.sc=null}sahne(e){this.bosalt(),this.ren.info.reset();let t=this.sc=new on,i=this.el.clientWidth,n=this.el.clientHeight,r=this.ren.getPixelRatio();return this.comp=new oo(this.ren,i,n,r),[this.comp.guc,this.comp.esik]=this.parlama=e,t}async derle(){let e=this.ren,t=this.sc;if(!e.compileAsync||!t)return;let i=this.derleniyor=(this.derleniyor||0)+1;try{e.setRenderTarget(this.duz?null:this.comp.ana);let n=e.compileAsync(t,this.cam);e.setRenderTarget(null),await Promise.race([n,new Promise(r=>setTimeout(r,15e3))])}catch{e.setRenderTarget(null)}this.derleniyor===i&&(this.derleniyor=0)}plakaYaz(e){Xc(e)}async yukle(e){let t=this.base||"../varlik/";await Promise.all([Wc(t),rd(t,mi[e.harita],e.hava,e.saat)])}arabaYukle(){return Wc(this.base||"../varlik/")}garaj(e={}){this.mod="garaj";let t=this.sahne([.16,.95]);t.background=new me(461069),t.fog=new zs(461069,9,24);let i=new on,n=(f,x,m,v,g,b,y=16777215)=>{let w=new Ne(new bt(v,g),new vt({color:new me(y).multiplyScalar(b),side:zt}));w.position.set(f,x,m),w.lookAt(0,.6,0),i.add(w)};i.background=new me(724499),n(0,6,0,1.5,9,4.2),n(-1.9,5.6,0,.5,9,3),n(1.9,5.6,0,.5,9,3),n(-6,2.6,2,.5,8,4,12572927),n(6,2.4,-1,.5,8,3.6,12572927),n(0,2.6,-8,9,.4,3),n(0,3.4,9,9,2.6,1.5),n(5.5,1.8,7,1.2,3.6,2.6),n(-6,1.5,7,1.6,3,1.4);let r=new Ne(new qi(20,24,12),new vt({color:2764856,side:ka}));i.add(r);let s=new Mn(this.ren),o=s.fromScene(i,.015);s.dispose(),i.traverse(f=>{var x,m;(x=f.geometry)==null||x.dispose(),(m=f.material)==null||m.dispose()}),t.environment=o.texture,t.userData.ort=o;let l=new Ne(new Hi(24,64),new ct({color:1316894,roughness:.28,metalness:.5}));l.rotation.x=-Math.PI/2,t.add(l);let c=new Ne(new Xn(3.05,3.08,120),new vt({color:new me(.9,1.3,1.9)}));c.rotation.x=-Math.PI/2,c.position.y=.01,t.add(c);let h=this.me=Sn(Ki[this.renk][1],{lamp:.8,ben:1});h.rotation.y=e.yaw??-.62,t.add(h);let u=h.clone();u.scale.y=-1,u.position.y=-.01,t.add(u),l.material.transparent=!0,l.material.opacity=.82,this.ref=u,h.userData.wheels.forEach(f=>{f.f&&(f.w.rotation.y=.32)});let d=new Rr(16777215,60,14,.6,.8);d.position.set(2,7,4),d.target=h,t.add(d);let p=new Ia(16777215,1.1);p.position.set(-2,4,7),t.add(p),this.cam.fov=e.fov??25,this.cam.position.set(e.x??0,e.y??1.75,e.z??8.6),this.cam.setViewOffset(this.el.clientWidth,this.el.clientHeight,-(e.kay??0)*this.el.clientWidth,0,this.el.clientWidth,this.el.clientHeight),this.cam.lookAt(0,.62,0),this.cam.updateProjectionMatrix()}basla(e){this.o=e,this.mod=e.mod,Xc(e.plaka);let t=mi[e.harita],i=this.sahne(e.saat==="gece"?[.5,.82]:[0,1]);this.cam.clearViewOffset();let n=this.w=sd(i,t,e.hava,e.saat,this.ren),r=this.Y=n.Y,s=n.nt||e.hava!=="acik"?1:.25;this.H=t,this.t=0,this.ex=n.nt?1.15:n.snow?1.9:e.saat==="aksam"?1.75:e.hava==="acik"?1.45:1.6;let o=d=>t.lanes===4?[1.75,5.25][d%2]:t.w/4;this.cars=[],this.serit=o(0);let l=(d,p)=>{d.rotation.order="YXZ",i.add(d),this.cars.push(Object.assign({c:d,s:0,x:0,v:0,psi:0,st:0,roll:0,spin:0,lap:0},p))},c=e.s??60;this.tut=wm[t.ad==="Kar geçidi"?"kar":e.hava],this.guc=.35,this.gucta=0,this.arka=0,this.puan=0,this.kat=1,this.temiz=0,this.yolu=0,this.sure=0,this.turlar=[],this.turSay=e.tur||2,this.bitis=null,this.carpma=0,this.hal=e.mod==="yaris"&&!e.auto?"geri":"sur",this.geri=3.6,this.limit=Jc[e.harita],this.zk=po[e.zor||"orta"][2];let h=r.L,u=d=>({s:h-14-d*8.5,x:(d%2?1:-1)*t.w*.2,v:0,lap:-1});if(this.hal==="geri")l(this.me=Sn(Ki[this.renk][1],{lamp:s,ben:1}),{me:1,...u(5)}),[3,4,1,5,2].forEach((d,p)=>{let f=u(p);l(Sn(Ki[d][1],{lamp:s,sade:1}),{...f,tx:f.x,vt:(34.4+(4-p)*.9)*po[e.zor||"orta"][1]})});else if(e.mod==="yaris")l(this.me=Sn(Ki[this.renk][1],{lamp:s,ben:1}),{me:1,s:c,x:o(0),v:e.v??0}),[[11,3],[24,4],[38,1],[-26,5],[56,2]].forEach(([d,p],f)=>l(Sn(Ki[p][1],{lamp:s,sade:1}),{s:c+d,x:(f%2?1:-1)*t.w*.22,tx:(f%2?1:-1)*t.w*.22,v:e.v??0,vt:41+f*1.3}));else{l(this.me=Sn(Ki[this.renk][1],{lamp:s,ben:1}),{me:1,s:c,x:o(0),v:e.v??0});for(let d=0;d<12;d++){let p=e.canli?d%3===2:d%2,f=[1,2,0,4,3][d%5];l(Sn(Ki[f][1],{lamp:s,sade:1}),{ters:p,s:c+48+d*r.L/12*(p?.5:1)+(d===1?20:0),x:(p?-1:1)*o(1+d),tx:(p?-1:1)*o(1+d),v:17,vt:15+d%4*1.5})}}if(n.nt||e.hava==="sis"){let d=this.far=new Rr(15988479,n.tk?260:620,95,.46,.75,1.5);i.add(d,d.target);let p=this.stop=new eo(16720920,1.6,6,1.8);i.add(p)}else this.far=this.stop=null;this.cp=null,this.fov=58,this.kp=null,this.kr=0,this.ya=null,this.gen=!1,this.kurt=0,this.tikan=0,this.mapFit(),this.kamera(e.cam)}kamera(e){this.o.cam=e,this.cp=null;let t=e==="ic"&&!!jc(),i=this.me.userData;t&&!this.kp&&(this.kp=id(jc(),this.w.nt,this.sc.fog.color),i.tilt.add(this.kp.g),this.gt=0),this.kp&&(this.kp.g.visible=t),i.dis.forEach(n=>n.visible=!t),this.ic=t,this.cam.near=t?.12:.3,this.cam.updateProjectionMatrix()}goz(e,t){let i=this.cam,n=e.c.userData,r=E;e.c.updateMatrixWorld(!0);let s=1-Math.exp(-t*5);this.ga=ki(this.ga||0,It(e.a||0,-9,6),s),this.gv=ki(this.gv||0,It((this.o.canli?this.kr||0:this.Y.k)*24,-.28,.28),1-Math.exp(-t*2.2)),i.position.copy(n.tilt.localToWorld(new r(Na[0]+e.roll*.25,Na[1],Na[2]-this.ga*.003))),i.up.set(0,1,0),i.lookAt(n.tilt.localToWorld(new r(Na[0]-.62+this.gv*4,Na[1]-.34-this.ga*.006,5)));let o=i.aspect>1.4?50:62;if(i.fov!==o&&(i.fov=o,i.updateProjectionMatrix()),this.kp.don.rotation.z=ki(this.kp.don.rotation.z,e.st*(this.o.canli?.7:1.2),1-Math.exp(-t*10)),(this.gt-=t)<=0){this.gt=.14;let l=this.kx(e.c.position);this.kp.yaz({hiz:Math.max(0,Math.round(this.gercek??e.v*3.6)),limit:this.mod==="yaris"||this.o.canli?0:this.limit,guc:It(e.a/7,-1,1),km:(this.yolu/1e3).toFixed(1).replace(".",","),yol:this.path,nok:l,yer:this.H.ad,hava:this.havaAd||"",saat:new Date().toTimeString().slice(0,5)})}}mapFit(){let e=this.Y.P,t=1e9,i=-1e9,n=1e9,r=-1e9;for(let o of e)t=Math.min(t,o.x),i=Math.max(i,o.x),n=Math.min(n,o.z),r=Math.max(r,o.z);let s=88/Math.max(i-t,r-n);this.kx=o=>[50+(o.x-(t+i)/2)*s,50+(o.z-(n+r)/2)*s],this.path="M"+e.filter((o,l)=>l%6===0).map(o=>this.kx(o).map(l=>l.toFixed(1)).join(" ")).join("L")+"Z"}akis(e){var n,r,s,o;let t=this.cars[0],i=this.Y;if(this.hal==="geri"){this.geri-=e,this.geri<=0&&(this.hal="sur",(n=this.olay)==null||n.call(this,"basla"));return}if(this.hal==="sur"){this.sure+=e,this.yolu+=t.v*e,this.gucta=this.in.guc&&this.guc>.02&&t.v>8?1:0,this.arka=0;for(let l of this.cars)if(!l.me&&!l.ters){let c=(l.s-t.s+i.L*1.5)%i.L-i.L/2;c>5&&c<20&&Math.abs(l.x-t.x)<1.5&&t.v>18&&(this.arka=1)}if(this.mod==="yaris"){if(this.guc=It(this.guc+e*(this.gucta?-.34:(this.arka?.13:0)+Math.min(.16,Math.abs(t.kay||0)*.7)+.012),0,1),t.lap>this.turlar.length){let l=this.sure-this.turlar.reduce((c,h)=>c+h,0);this.turlar.push(l),(r=this.olay)==null||r.call(this,"tur",l),t.lap>=this.turSay&&(this.bitis={dizi:this.dizi(),sira:this.sira(),sure:this.sure,tur:Math.min(...this.turlar)},this.hal="bitti",(s=this.olay)==null||s.call(this,"bitti",this.bitis))}}else{(this.o.canli||t.v*3.6<this.limit*1.1)&&!this.carpma&&!t.dis?(this.temiz+=t.v*e,t.v>3&&(this.puan+=t.v*e*.1*this.kat)):this.temiz=Math.max(0,this.temiz-e*260);let c=1+Math.min(4,Math.floor(this.temiz/500));c!==this.kat&&(c>this.kat&&((o=this.olay)==null||o.call(this,"kat",c)),this.kat=c)}this.o.canli&&this.trafik(e),this.carpma&&(this.carpma=Math.max(0,this.carpma-e))}}trafik(){let e=this.cars[0],t=this.Y.L,i=9+e.v*1.5,n=[],r=0;for(let s of this.cars){if(s.me)continue;let o=s.d=(s.s-e.s+t*1.5)%t-t/2;if(r++,s.ters){s.vt=It(e.v*.85,7,28),o<-70&&(s.s=(e.s+380+r*80)%t,s.v=s.vt);continue}(o<-45||o>700)&&(s.s=(e.s+200+r*28)%t,s.v=e.v,s.d=200+r*28,s.x=s.tx),s.d>0?n.push(s):s.vt=Math.max(0,e.v-1)}n.sort((s,o)=>s.d-o.d).forEach((s,o)=>{let l=i*(1+o*1.25);s.vt=e.v<.8&&s.d<l+14?0:Math.max(0,e.v+It((l-s.d)*.16,-3.5,4))})}kivir(){var n;let e=this.cam.projectionMatrix.elements,t=0,i=0;if((n=this.o)!=null&&n.canli&&this.mod!=="garaj"){let r=this.Y,s=this.cars[0],o=r.at(s.s,s.x,new E),l=r.yaw,c=Math.sin(l),h=Math.cos(l),u=g=>{let b=r.at(s.s+g,s.x,new E).sub(o),y=Math.max(g*.5,b.x*c+b.z*h);return[y,(-.5*(this.kr||0)*y*y-(-b.x*h+b.z*c))/(y*y)]},[d,p]=u(55),[f,x]=u(135);i=(x-p)/Math.max(20,f-d),t=p-i*d;let m=this.w.gok;if(m){if(this.ya!=null){let g=l-this.ya;g=Math.atan2(Math.sin(g),Math.cos(g)),m.rotation.y+=g}m.rotation.y-=(this.kr||0)*s.v*(this.kdt||0),this.ya=l}let v=Math.abs(22500*(t+i*150))>14;v!==this.gen&&(this.gen=v,this.sc.traverse(g=>{g.isMesh&&(g.kes??=g.frustumCulled)&&(g.frustumCulled=!v)}))}e[12]=t,e[13]=i}dizi(){let e=this.Y.L;return this.cars.map((t,i)=>[i,t.s+t.lap*e]).sort((t,i)=>i[1]-t[1]).map(t=>t[0])}sira(){let e=this.cars[0];return 1+this.cars.filter(t=>!t.me&&!t.ters&&t.s+t.lap*this.Y.L>e.s+e.lap*this.Y.L).length}kurtar(){var i;let e=this.cars[0],t=this.kime;e.x=this.mod==="yaris"?It(e.x,-this.H.w*.25,this.H.w*.25):this.serit,e.psi=e.kay=e.st=0,e.v=Math.max(e.v,9),e.hay=2.6,this.kurt=this.tikan=this.carpma=0,this.kime=null,t&&(t.s=(e.s-16+this.Y.L)%this.Y.L,t.x=t.tx,t.psi=0,t.v=t.vt),this.cp=null,(i=this.olay)==null||i.call(this,"kurtar")}takili(e){let t=this.cars[0];if(t.hay>0&&(t.hay-=e),!(this.hal!=="sur"||this.o.canli||this.o.auto)){if(this.kurt>0&&(this.kurt-=e)<=0){this.kurtar();return}this.tikan=t.v<2.2&&this.in.gas&&!this.in.fren&&this.sure>3?this.tikan+e:0,this.tikan>1.6&&this.kurtar()}}step(e){var h;this.takili(e),this.t+=e,this.akis(e);let t=this.hal==="geri",i=this.hal==="bitti",n=this.cars[0],r=n.s+n.lap*this.Y.L,s=this.Y,o=this.H,l=this.mod==="yaris",c=this.o.auto;for(let u of this.cars){let d=u.ters?-1:1;s.at(u.s,0,this.tmp||=new E);let p=s.k*d,f,x,m=0;for(let g=0;g<9;g++)m=Math.max(m,Math.abs(s.K[(Math.floor(u.s/s.d)+d*g*4+s.N*9)%s.N]));if(t){u.v=0,u.a=0;continue}if(u.me&&this.o.canli){let g=this.o;g.dn=ki(g.dn||0,g.don||0,1-Math.exp(-e*2.4)),g.don=(g.don||0)*Math.exp(-e*.25),this.kr=ki(this.kr||0,u.v>1.5?It(g.dn/Math.max(3,u.v),-.024,.024):0,1-Math.exp(-e*4)),f=p*u.v+(It((u.x-(g.tx??u.tx0??(u.tx0=u.x)))*.07,-.1,.1)-u.psi)*4,x=It(((g.hiz??0)-u.v)*1.6,-9,7),u.st=ki(u.st,It(-this.kr*70,-1.5,1.5),1-Math.exp(-e*8))}else if(u.me&&!c&&!i){u.st=ki(u.st,this.in.steer,1-Math.exp(-e*7));let g=-u.st*Math.min(1.15,13.5/Math.max(6,u.v))*It(u.v/5,0,1)+p*u.v*(l?.35:.85)*(1-Math.min(1,Math.abs(u.st)*1.6)),b=10.8*this.tut*(1-this.in.fren*.25)/Math.max(5,u.v),y=Math.abs(g)/b;f=y>1?Math.sign(g)*b*1.04:g,u.kay=ki(u.kay||0,y>1?Math.sign(g)*Math.min(.42,(y-1)*.55+this.in.fren*.12):0,1-Math.exp(-e*(y>1?3.2:4.5))),u.v-=Math.abs(u.kay)*5.5*e,x=this.in.gas*(7.6+this.gucta*5.5)*(1-u.v/(l?45+this.gucta*7+this.arka*2:47))-this.in.fren*12-.25-(this.in.gas||this.in.fren?0:1.1),l||(x=Math.min(x,(this.limit/3.6-u.v)*1.4)),this.o.hiz!=null&&(x=(this.o.hiz-u.v)*1.2)}else{let g=u.me?this.o.vt??40:u.vt;l&&!c&&!u.me&&!i&&(g*=1+It((r-(u.s+u.lap*s.L))/900,-.06,.07)),i&&(g=Math.min(g,24)),g=this.o.canli?g:Math.min(g,Math.sqrt(9.5*(this.tut??1)*(l&&!u.me&&!c?this.zk:1)/Math.max(.0012,m)));let b=u.me?this.o.tx??u.tx0??(u.tx0=u.x):u.tx;for(let w of this.cars)if(w!==u&&!w.ters==!u.ters){let T=((w.s-u.s)*d+s.L*1.5)%s.L-s.L/2;T>0&&T<9+u.v*.5&&Math.abs(w.x-u.x)<1.9&&(l?b=w.x>0?w.x-2.6:w.x+2.6:g=Math.min(g,w.v*(T<12?.85:1)))}let y=It((u.x-b)*d*.07,-.12,.12);f=p*u.v+(y-u.psi)*3.2,x=It((g-u.v)*1.6,-9,6.5),u.st=ki(u.st,It(-f*Math.max(6,u.v)/11,-1,1),.2)}u.a=x,u.v=Math.max(0,u.v+x*e),u.psi+=(f-p*u.v)*e,u.me&&!c&&(u.psi*=Math.exp(-e*.9)),u.x-=Math.sin(u.psi)*u.v*e*d,u.s+=Math.cos(u.psi)*u.v*e*d;let v=o.w/2-(this.w.tk?1.05:.4);u.dis=Math.abs(u.x)>v-.05,Math.abs(u.x)>v&&(u.x=Math.sign(u.x)*v,u.psi*=.3,u.me&&!c&&(u.v*=Math.exp(-e*1.4))),u.s>s.L?(u.s-=s.L,u.lap++):u.s<0&&(u.s+=s.L),u.spin+=u.v*e/.325,u.roll=ki(u.roll,It(-(u.me&&this.o.canli?this.kr*u.v:f)*u.v*.0052,-.07,.07),1-Math.exp(-e*6))}for(let u=0;u<this.cars.length;u++)for(let d=u+1;d<this.cars.length;d++){let p=this.cars[u],f=this.cars[d],x=(f.s-p.s+s.L*1.5)%s.L-s.L/2,m=f.x-p.x;if(Math.abs(x)<4.6&&Math.abs(m)<1.85){if(p.hay>0||f.hay>0)continue;if(this.o.canli){let v=p.me?f:f.me||x>0?p:f;v.x+=(v===f?1:-1)*(Math.sign(m)||1)*.02;continue}if((p.me||f.me)&&!this.carpma&&Math.abs(p.v-f.v)+(p.ters!==f.ters?9:0)>3&&(this.carpma=1,(h=this.olay)==null||h.call(this,"carp")),4.6-Math.abs(x)<(1.85-Math.abs(m))*2){let v=x>0?p:f,g=v===p?f:p;if(p.ters!==f.ters)p.v*=.5,f.v*=.5,(p.me||f.me)&&!this.kurt&&(this.kurt=.8,this.kime=p.me?f:p);else{let b=v.v;v.v=Math.min(v.v,g.v*.92),g.v=Math.max(g.v,b*.9)}v.s-=(4.6-Math.abs(x))*(v.ters?-1:1)*.5}else{let v=(1.85-Math.abs(m))/2*(Math.sign(m)||1);p.x-=v,f.x+=v}}}}yerlestir(e){this.kdt=e;let t=this.Y,i=new E;for(let x of this.cars){t.at(x.s,x.x,i),x.c.position.copy(i);let m=x.c.userData;x.c.rotation.set(-t.pitch*(x.ters?-1:1),t.yaw+(x.ters?Math.PI:0)+x.psi*1+(x.me?-x.st*.035+(x.kay||0):0),0),m.tilt.rotation.set(It(-x.a*.0035,-.03,.03),0,x.roll),m.u.brake.value=x.a<-2.2?1:0;for(let v of m.wheels)v.s.rotation.x=x.spin,v.f&&(v.w.rotation.y=-It(x.st,-1,1)*.34)}let n=this.cars[0],r=this.cam,s=n.c.rotation.y-(n.kay||0)*.72,o=this.o.cam||"arka",l=new E(Math.sin(s),0,Math.cos(s)),c=new E(-l.z,0,l.x),h=n.c.position,u={arka:[-6.9,2.15,0,9,.95],alcak:[-5.6,.95,1.9,6,.85],yan:[-4.4,1.25,4.1,3.2,.7],on:[7.2,1.05,2.9,-2,.75],kus:[-15,8.5,0,14,0]}[o==="ic"?"arka":o],d=h.clone().addScaledVector(l,u[0]-n.v*(o==="arka"?.012:0)).addScaledVector(c,u[2]);if(d.y+=u[1],this.hal==="geri"&&o==="arka"){let x=It(this.geri/3.6,0,1),m=x*x*2.2;d.sub(h).applyAxisAngle(new E(0,1,0),m).multiplyScalar(1-.2*x).add(h),d.y-=x*.7}let p=h.clone().addScaledVector(l,u[3]);if(p.y+=u[4],o==="arka"&&this.o.canli)p.addScaledVector(c,-(this.kr||0)*60);else if(o==="arka"){let x=new E;t.at(n.s+16+n.v*.35,n.x*.7,x),p.lerp(x.setY(x.y+.9),.55)}if(this.ic)this.goz(n,e);else{if(this.cp?(this.cp.lerp(d,1-Math.exp(-e*11)),this.cl.lerp(p,1-Math.exp(-e*9))):(this.cp=d,this.cl=p),r.position.copy(this.cp),r.up.set(Math.sin(Tm(n.st)*.02),1,0),r.lookAt(this.cl),(n.dis||this.gucta||this.carpma)&&n.v>6&&!this.o.canli){let m=n.dis?.05:this.carpma?.09*this.carpma:.015;r.position.x+=(Math.random()-.5)*m,r.position.y+=(Math.random()-.5)*m}let x=52+It(n.v,0,55)*.42+(this.fg=ki(this.fg||0,this.gucta*9,1-Math.exp(-e*4)));Math.abs(x-r.fov)>.05&&(r.fov=x,r.updateProjectionMatrix())}this.far&&(this.far.position.copy(h).addScaledVector(l,2.1),this.far.position.y+=.75,this.far.target.position.copy(h).addScaledVector(l,26),this.far.target.position.y+=.1,this.stop.position.copy(h).addScaledVector(l,-3.1),this.stop.position.y+=.7);let f=l.clone().multiplyScalar(n.v);for(let x of this.w.up)x(this.t,r.position,h,f)}ciz(){this.kivir();let e=this.comp.uniforms;for(let t of this.sc.userData.yakin||[])t[0].visible=Math.hypot(t[1]-this.cam.position.x,t[2]-this.cam.position.z)<t[3];e.hiz.value=this.mod==="garaj"||this.ic?0:It((this.cars[0].v-12)/40,0,1)+(this.fg||0)*.06,e.poz.value=this.poz??this.ex??1.12,this.duz?this.ren.render(this.sc,this.cam):this.comp.ciz(this.sc,this.cam)}},Tm=a=>a;var Em={bayrak:'<path fill="currentColor" d="M9 6h2V4H9zm4 0V4h2v2zm-4 8v-2h2v2zm8-4V8h2v2zm0 4v-2h2v2zm-4 0v-2h2v2zm4-8V4h2v2zm-6 2V6h2v2zM5.288 19.713Q5 19.425 5 19V5q0-.425.288-.712T6 4t.713.288T7 5v1h2v2H7v2h2v2H7v7q0 .425-.288.713T6 20t-.712-.288M15 12v-2h2v2zm-4 0v-2h2v2zm-2-2V8h2v2zm4 0V8h2v2zm2-2V6h2v2z"/>',yol:'<path fill="currentColor" d="M4.288 19.713Q4 19.425 4 19V5q0-.425.288-.712T5 4t.713.288T6 5v14q0 .425-.288.713T5 20t-.712-.288m7 0Q11 19.426 11 19v-2q0-.425.288-.712T12 16t.713.288T13 17v2q0 .425-.288.713T12 20t-.712-.288m7 0Q18 19.426 18 19V5q0-.425.288-.712T19 4t.713.288T20 5v14q0 .425-.288.713T19 20t-.712-.288m-7-6Q11 13.425 11 13v-2q0-.425.288-.712T12 10t.713.288T13 11v2q0 .425-.288.713T12 14t-.712-.288m0-6Q11 7.426 11 7V5q0-.425.288-.712T12 4t.713.288T13 5v2q0 .425-.288.713T12 8t-.712-.288"/>',araba:'<path fill="currentColor" d="M6 19v.5q0 .625-.437 1.063T4.5 21t-1.062-.437T3 19.5v-7.15q0-.175.025-.35t.075-.325L4.975 6.35q.2-.6.725-.975T6.875 5h10.25q.65 0 1.175.375t.725.975l1.875 5.325q.05.15.075.325t.025.35v7.15q0 .625-.437 1.063T19.5 21t-1.062-.437T18 19.5V19zm-.2-9h12.4l-1.05-3H6.85zm1.7 6q.625 0 1.063-.437T9 14.5t-.437-1.062T7.5 13t-1.062.438T6 14.5t.438 1.063T7.5 16m9 0q.625 0 1.063-.437T18 14.5t-.437-1.062T16.5 13t-1.062.438T15 14.5t.438 1.063T16.5 16"/>',acik:'<path fill="currentColor" d="M11.288 4.713Q11 4.425 11 4V2q0-.425.288-.712T12 1t.713.288T13 2v2q0 .425-.288.713T12 5t-.712-.288M16.95 7.05q-.275-.275-.275-.687t.275-.713l1.4-1.425q.3-.3.712-.3t.713.3q.275.275.275.7t-.275.7L18.35 7.05q-.275.275-.7.275t-.7-.275M20 13q-.425 0-.713-.288T19 12t.288-.712T20 11h2q.425 0 .713.288T23 12t-.288.713T22 13zm-8.712 9.713Q11 22.425 11 22v-2q0-.425.288-.712T12 19t.713.288T13 20v2q0 .425-.288.713T12 23t-.712-.288M5.65 7.05l-1.425-1.4q-.3-.3-.3-.725t.3-.7q.275-.275.7-.275t.7.275L7.05 5.65q.275.275.275.7t-.275.7q-.3.275-.7.275t-.7-.275m12.7 12.725l-1.4-1.425q-.275-.3-.275-.712t.275-.688t.688-.275t.712.275l1.425 1.4q.3.275.288.7t-.288.725q-.3.3-.725.3t-.7-.3M2 13q-.425 0-.712-.288T1 12t.288-.712T2 11h2q.425 0 .713.288T5 12t-.288.713T4 13zm2.225 6.775q-.275-.275-.275-.7t.275-.7L5.65 16.95q.275-.275.687-.275t.713.275q.3.3.3.713t-.3.712l-1.4 1.4q-.3.3-.725.3t-.7-.3M7.75 16.25Q6 14.5 6 12t1.75-4.25T12 6t4.25 1.75T18 12t-1.75 4.25T12 18t-4.25-1.75"/>',bulut:'<path fill="currentColor" d="M6.5 20q-2.275 0-3.887-1.575T1 14.575q0-1.95 1.175-3.475T5.25 9.15q.625-2.3 2.5-3.725T12 4q2.925 0 4.963 2.038T19 11q1.725.2 2.863 1.488T23 15.5q0 1.875-1.312 3.188T18.5 20z"/>',yagmur:'<path fill="currentColor" d="M13.95 21.9q-.375.2-.762.063t-.588-.513l-1.5-3q-.2-.375-.062-.762t.512-.588t.763-.062t.587.512l1.5 3q.2.375.063.763t-.513.587m6 0q-.375.2-.762.063t-.588-.513l-1.5-3q-.2-.375-.062-.762t.512-.588t.763-.062t.587.512l1.5 3q.2.375.063.763t-.513.587m-12 0q-.375.2-.762.063T6.6 21.45l-1.5-3q-.2-.375-.062-.762t.512-.588t.763-.062t.587.512l1.5 3q.2.375.063.763t-.513.587M7.5 16q-2.275 0-3.887-1.612T2 10.5q0-2.075 1.375-3.625t3.4-1.825q.8-1.425 2.188-2.238T12 2q2.25 0 3.913 1.438t2.012 3.587q1.725.15 2.9 1.425T22 11.5q0 1.875-1.312 3.188T17.5 16z"/>',sis:'<path fill="currentColor" d="M18 19q-.425 0-.712-.288T17 18t.288-.712T18 17t.713.288T19 18t-.288.713T18 19M7 22q-.425 0-.712-.288T6 21t.288-.712T7 20t.713.288T8 21t-.288.713T7 22m-1-3q-.425 0-.712-.288T5 18t.288-.712T6 17h9q.425 0 .713.288T16 18t-.288.713T15 19zm4 3q-.425 0-.712-.288T9 21t.288-.712T10 20h7q.425 0 .713.288T18 21t-.288.713T17 22zm-2.5-6q-2.275 0-3.887-1.612T2 10.5q0-2.075 1.375-3.625t3.4-1.825q.8-1.425 2.188-2.238T12 2q2.25 0 3.913 1.438t2.012 3.587q1.725.15 2.9 1.425T22 11.5q0 1.875-1.312 3.188T17.5 16z"/>',kar:'<path fill="currentColor" d="M5.613 18.638q-.363-.363-.363-.888t.363-.888t.887-.362t.888.363t.362.887t-.363.888T6.5 19t-.888-.363m3 3q-.362-.362-.362-.887t.363-.888t.887-.362t.888.363t.362.887t-.363.888T9.5 22t-.888-.363m3-3q-.362-.362-.362-.887t.363-.888t.887-.362t.888.363t.362.887t-.363.888T12.5 19t-.888-.363m6 0q-.362-.362-.362-.887t.363-.888t.887-.362t.888.363t.362.887t-.363.888T18.5 19t-.888-.363m-3 3q-.362-.362-.362-.887t.363-.888t.887-.362t.888.363t.362.887t-.363.888T15.5 22t-.888-.363M7.5 15q-2.275 0-3.887-1.612T2 9.5q0-2.075 1.375-3.625t3.4-1.825q.8-1.425 2.188-2.238T12 1q2.25 0 3.913 1.438t2.012 3.587q1.725.15 2.9 1.425T22 10.5q0 1.875-1.312 3.188T17.5 15z"/>',gece:'<path fill="currentColor" d="M12.1 22q-2.1 0-3.937-.8t-3.2-2.162t-2.163-3.2T2 11.9q0-3.2 1.8-5.8t4.825-3.65q.55-.2 1.025.138t.45.912q-.075 2.125.675 4.05t2.25 3.425t3.425 2.25t4.05.675q.65-.025.963.438t.112 1.037q-1.1 3-3.687 4.813T12.1 22"/>',aksam:'<path fill="currentColor" d="M19.8 7.25q.275.275.275.7t-.275.7l-.725.725q-.3.3-.712.3t-.713-.3t-.287-.712t.312-.713l.725-.725q.3-.275.713-.262t.687.287M3 20q-.425 0-.712-.288T2 19t.288-.712T3 18h18q.425 0 .713.288T22 19t-.288.713T21 20zm9.713-15.712Q13 4.575 13 5v1q0 .425-.288.713T12 7t-.712-.288T11 6V5q0-.425.288-.712T12 4t.713.288M4.25 7.2q.275-.275.7-.275t.7.275l.725.725q.3.3.3.713t-.3.712q-.3.275-.725.275t-.7-.3L4.225 8.6q-.275-.3-.262-.712T4.25 7.2M5 16q0-2.925 2.038-4.962T12 9t4.963 2.038T19 16z"/>',gunduz:'<path fill="currentColor" d="M11.288 4.713Q11 4.425 11 4V2q0-.425.288-.712T12 1t.713.288T13 2v2q0 .425-.288.713T12 5t-.712-.288M16.95 7.05q-.275-.275-.275-.687t.275-.713l1.4-1.425q.3-.3.712-.3t.713.3q.275.275.275.7t-.275.7L18.35 7.05q-.275.275-.7.275t-.7-.275M20 13q-.425 0-.713-.288T19 12t.288-.712T20 11h2q.425 0 .713.288T23 12t-.288.713T22 13zm-8.712 9.713Q11 22.425 11 22v-2q0-.425.288-.712T12 19t.713.288T13 20v2q0 .425-.288.713T12 23t-.712-.288M5.65 7.05l-1.425-1.4q-.3-.3-.3-.725t.3-.7q.275-.275.7-.275t.7.275L7.05 5.65q.275.275.275.7t-.275.7q-.3.275-.7.275t-.7-.275m12.7 12.725l-1.4-1.425q-.275-.3-.275-.712t.275-.688t.688-.275t.712.275l1.425 1.4q.3.275.288.7t-.288.725q-.3.3-.725.3t-.7-.3M2 13q-.425 0-.712-.288T1 12t.288-.712T2 11h2q.425 0 .713.288T5 12t-.288.713T4 13zm2.225 6.775q-.275-.275-.275-.7t.275-.7L5.65 16.95q.275-.275.687-.275t.713.275q.3.3.3.713t-.3.712l-1.4 1.4q-.3.3-.725.3t-.7-.3M7.75 16.25Q6 14.5 6 12t1.75-4.25T12 6t4.25 1.75T18 12t-1.75 4.25T12 18t-4.25-1.75"/>',guc:'<path fill="currentColor" d="M9 15H5.9q-.6 0-.888-.537t.063-1.038l7.475-10.75q.25-.35.65-.487t.825.012t.625.525t.15.8L14 10h3.875q.65 0 .913.575t-.163 1.075L10.4 21.5q-.275.325-.675.425t-.775-.075t-.587-.537t-.163-.788z"/>',kupa:'<path fill="currentColor" d="M7 10.8V7H5v1q0 .95.55 1.713T7 10.8m10 0q.9-.325 1.45-1.088T19 8V7h-2zM11 19v-3.1q-1.225-.275-2.187-1.037T7.4 12.95q-1.875-.225-3.137-1.637T3 8V7q0-.825.588-1.412T5 5h2q0-.825.588-1.412T9 3h6q.825 0 1.413.588T17 5h2q.825 0 1.413.588T21 7v1q0 1.9-1.263 3.313T16.6 12.95q-.45 1.15-1.412 1.913T13 15.9V19h3q.425 0 .713.288T17 20t-.288.713T16 21H8q-.425 0-.712-.288T7 20t.288-.712T8 19z"/>',yine:'<path fill="currentColor" d="M9.825 20.7q-2.575-.725-4.2-2.837T4 13q0-1.425.475-2.713t1.35-2.362q.275-.3.675-.313t.725.313q.275.275.288.675t-.263.75q-.6.775-.925 1.7T6 13q0 2.025 1.188 3.613t3.062 2.162q.325.1.538.375t.212.6q0 .5-.35.788t-.825.162m4.35 0q-.475.125-.825-.175t-.35-.8q0-.3.213-.575t.537-.375q1.875-.6 3.063-2.175T18 13q0-2.5-1.75-4.25T12 7h-.075l.4.4q.275.275.275.7t-.275.7t-.7.275t-.7-.275l-2.1-2.1q-.15-.15-.212-.325T8.55 6t.063-.375t.212-.325l2.1-2.1q.275-.275.7-.275t.7.275t.275.7t-.275.7l-.4.4H12q3.35 0 5.675 2.325T20 13q0 2.725-1.625 4.85t-4.2 2.85"/>',foto:'<path fill="currentColor" d="M12 17.5q1.875 0 3.188-1.312T16.5 13t-1.312-3.187T12 8.5T8.813 9.813T7.5 13t1.313 3.188T12 17.5m0-2q-1.05 0-1.775-.725T9.5 13t.725-1.775T12 10.5t1.775.725T14.5 13t-.725 1.775T12 15.5M4 21q-.825 0-1.412-.587T2 19V7q0-.825.588-1.412T4 5h3.15L8.4 3.65q.275-.3.663-.475T9.875 3h4.25q.425 0 .813.175t.662.475L16.85 5H20q.825 0 1.413.588T22 7v12q0 .825-.587 1.413T20 21z"/>',canli:'<path fill="currentColor" d="M4 12q0 1.4.425 2.638t1.225 2.237q.275.35.275.763t-.3.712t-.725.288t-.7-.363q-1.05-1.3-1.625-2.887T2 12t.575-3.4T4.2 5.725q.275-.35.7-.363t.725.288t.3.712t-.275.763q-.8 1.025-1.225 2.263T4 12m4 0q0 .575.15 1.088t.425.962q.225.35.213.775t-.313.725t-.725.288t-.65-.363q-.525-.725-.812-1.625T6 12q0-.975.288-1.862T7.1 8.525q.25-.35.663-.35t.712.3t.313.713t-.213.762q-.275.45-.425.963T8 12m2.588 1.413Q10 12.825 10 12t.588-1.412T12 10t1.413.588T14 12t-.587 1.413T12 14t-1.412-.587M16 12q0-.575-.15-1.088t-.425-.962q-.225-.35-.2-.775t.325-.725t.7-.287t.65.362q.525.725.813 1.613T18 12q0 .95-.288 1.85t-.812 1.625q-.225.35-.65.35t-.725-.3t-.312-.712t.212-.763q.275-.45.425-.962T16 12m4 0q0-1.4-.425-2.637T18.35 7.125q-.275-.35-.288-.763t.288-.712t.738-.288t.712.363Q20.85 7 21.425 8.6T22 12t-.575 3.388t-1.625 2.887q-.275.35-.7.363t-.725-.288t-.3-.712t.275-.763q.8-1.025 1.225-2.262T20 12"/>',dur:'<path fill="currentColor" d="M16 19q-.825 0-1.412-.587T14 17V7q0-.825.588-1.412T16 5t1.413.588T18 7v10q0 .825-.587 1.413T16 19m-8 0q-.825 0-1.412-.587T6 17V7q0-.825.588-1.412T8 5t1.413.588T10 7v10q0 .825-.587 1.413T8 19"/>',oyna:'<path fill="currentColor" d="M8 17.175V6.825q0-.425.3-.713t.7-.287q.125 0 .263.037t.262.113l8.15 5.175q.225.15.338.375t.112.475t-.112.475t-.338.375l-8.15 5.175q-.125.075-.262.113T9 18.175q-.4 0-.7-.288t-.3-.712"/>',sol:'<path fill="currentColor" d="m10.8 12l3.9 3.9q.275.275.275.7t-.275.7t-.7.275t-.7-.275l-4.6-4.6q-.15-.15-.212-.325T8.425 12t.063-.375t.212-.325l4.6-4.6q.275-.275.7-.275t.7.275t.275.7t-.275.7z"/>',sag:'<path fill="currentColor" d="M12.6 12L8.7 8.1q-.275-.275-.275-.7t.275-.7t.7-.275t.7.275l4.6 4.6q.15.15.213.325t.062.375t-.062.375t-.213.325l-4.6 4.6q-.275.275-.7.275t-.7-.275t-.275-.7t.275-.7z"/>',ayar:'<path fill="currentColor" d="M10.825 22q-.675 0-1.162-.45t-.588-1.1L8.85 18.8q-.325-.125-.612-.3t-.563-.375l-1.55.65q-.625.275-1.25.05t-.975-.8l-1.175-2.05q-.35-.575-.2-1.225t.675-1.075l1.325-1Q4.5 12.5 4.5 12.337v-.675q0-.162.025-.337l-1.325-1Q2.675 9.9 2.525 9.25t.2-1.225L3.9 5.975q.35-.575.975-.8t1.25.05l1.55.65q.275-.2.575-.375t.6-.3l.225-1.65q.1-.65.588-1.1T10.825 2h2.35q.675 0 1.163.45t.587 1.1l.225 1.65q.325.125.613.3t.562.375l1.55-.65q.625-.275 1.25-.05t.975.8l1.175 2.05q.35.575.2 1.225t-.675 1.075l-1.325 1q.025.175.025.338v.674q0 .163-.05.338l1.325 1q.525.425.675 1.075t-.2 1.225l-1.2 2.05q-.35.575-.975.8t-1.25-.05l-1.5-.65q-.275.2-.575.375t-.6.3l-.225 1.65q-.1.65-.587 1.1t-1.163.45zm1.225-6.5q1.45 0 2.475-1.025T15.55 12t-1.025-2.475T12.05 8.5q-1.475 0-2.488 1.025T8.55 12t1.013 2.475T12.05 15.5"/>',yildiz:'<path fill="currentColor" d="m12 17.275l-4.15 2.5q-.275.175-.575.15t-.525-.2t-.35-.437t-.05-.588l1.1-4.725L3.775 10.8q-.25-.225-.312-.513t.037-.562t.3-.45t.55-.225l4.85-.425l1.875-4.45q.125-.3.388-.45t.537-.15t.537.15t.388.45l1.875 4.45l4.85.425q.35.05.55.225t.3.45t.038.563t-.313.512l-3.675 3.175l1.1 4.725q.075.325-.05.588t-.35.437t-.525.2t-.575-.15z"/>',sure:'<path fill="currentColor" d="M10 3q-.425 0-.712-.288T9 2t.288-.712T10 1h4q.425 0 .713.288T15 2t-.288.713T14 3zm2.713 10.713Q13 13.425 13 13V9q0-.425-.288-.712T12 8t-.712.288T11 9v4q0 .425.288.713T12 14t.713-.288m-4.2 7.576q-1.638-.713-2.863-1.938t-1.937-2.863T3 13t.713-3.488T5.65 6.65t2.863-1.937T12 4q1.55 0 2.975.5t2.675 1.45l.7-.7q.275-.275.7-.275t.7.275t.275.7t-.275.7l-.7.7Q20 8.6 20.5 10.025T21 13q0 1.85-.713 3.488T18.35 19.35t-2.863 1.938T12 22t-3.488-.712"/>',temiz:'<path fill="currentColor" d="M11.25 22q-.825 0-1.662-.187t-1.713-.538q.3-3.025 1.75-5.65T13.35 11q-2.75 1.4-4.762 3.7t-2.813 5.25q-.1-.075-.187-.162L5.4 19.6q-1.175-1.175-1.787-2.625T3 13.95q0-1.7.675-3.25T5.55 7.95Q7.3 6.2 9.888 5.5t6.987-.5q.65.025 1.2.288t.975.687t.675.988t.3 1.212q.15 4.5-.525 7.025t-2.4 4.25q-1.225 1.225-2.738 1.888T11.25 22"/>',ses:'<path fill="currentColor" d="M19 11.975q0-2.075-1.1-3.787t-2.95-2.563q-.375-.175-.55-.537t-.05-.738q.15-.4.538-.575t.787 0Q18.1 4.85 19.55 7.063T21 11.974t-1.45 4.913t-3.875 3.287q-.4.175-.788 0t-.537-.575q-.125-.375.05-.737t.55-.538q1.85-.85 2.95-2.562t1.1-3.788M7 15H4q-.425 0-.712-.288T3 14v-4q0-.425.288-.712T4 9h3l3.3-3.3q.475-.475 1.088-.213t.612.938v11.15q0 .675-.612.938T10.3 18.3zm9.5-3q0 1.05-.475 1.988t-1.25 1.537q-.25.15-.513.013T14 15.1V8.85q0-.3.263-.437t.512.012q.775.625 1.25 1.575t.475 2"/>',sessiz:'<path fill="currentColor" d="M16.775 19.575q-.275.175-.55.325t-.575.275q-.375.175-.762 0t-.538-.575q-.15-.375.038-.737t.562-.538q.1-.05.188-.1t.187-.1L12 14.8v2.775q0 .675-.612.938T10.3 18.3L7 15H4q-.425 0-.712-.288T3 14v-4q0-.425.288-.712T4 9h2.2L2.1 4.9q-.275-.275-.275-.7t.275-.7t.7-.275t.7.275l17 17q.275.275.275.7t-.275.7t-.7.275t-.7-.275zm2.225-7.6q0-2.075-1.1-3.787t-2.95-2.563q-.375-.175-.55-.537t-.05-.738q.15-.4.538-.575t.787 0Q18.1 4.85 19.55 7.05T21 11.975q0 .825-.15 1.638t-.425 1.562q-.2.55-.612.688t-.763.012t-.562-.45t-.013-.75q.275-.65.4-1.312T19 11.975m-4.225-3.55Q15.6 8.95 16.05 10t.45 2v.25q0 .125-.025.25q-.05.325-.35.425t-.55-.15L14.3 11.5q-.15-.15-.225-.337T14 10.775V8.85q0-.3.263-.437t.512.012M9.75 6.95Q9.6 6.8 9.6 6.6t.15-.35l.55-.55q.475-.475 1.087-.213t.613.938V8q0 .35-.3.475t-.55-.125z"/>',kapat:'<path fill="currentColor" d="m12 13.4l-4.9 4.9q-.275.275-.7.275t-.7-.275t-.275-.7t.275-.7l4.9-4.9l-4.9-4.9q-.275-.275-.275-.7t.275-.7t.7-.275t.7.275l4.9 4.9l4.9-4.9q.275-.275.7-.275t.7.275t.275.7t-.275.7L13.4 12l4.9 4.9q.275.275.275.7t-.275.7t-.7.275t-.7-.275z"/>',ev:'<path fill="currentColor" d="M4 19v-9q0-.475.213-.9t.587-.7l6-4.5q.525-.4 1.2-.4t1.2.4l6 4.5q.375.275.588.7T20 10v9q0 .825-.588 1.413T18 21h-3q-.425 0-.712-.288T14 20v-5q0-.425-.288-.712T13 14h-2q-.425 0-.712.288T10 15v5q0 .425-.288.713T9 21H6q-.825 0-1.412-.587T4 19"/>',tamam:'<path fill="currentColor" d="m9.55 15.15l8.475-8.475q.3-.3.7-.3t.7.3t.3.713t-.3.712l-9.175 9.2q-.3.3-.7.3t-.7-.3L4.55 13q-.3-.3-.288-.712t.313-.713t.713-.3t.712.3z"/>',ruzgar:'<path fill="currentColor" d="M11.5 20q-.8 0-1.487-.4T8.9 18.5q-.275-.5-.012-1T9.7 17q.325 0 .575.2t.45.45q.125.175.338.263T11.5 18q.425 0 .713-.288T12.5 17t-.288-.712T11.5 16H3q-.425 0-.712-.288T2 15t.288-.712T3 14h8.5q1.25 0 2.125.875T14.5 17t-.875 2.125T11.5 20M3 10q-.425 0-.712-.288T2 9t.288-.712T3 8h12.5q.625 0 1.063-.437T17 6.5t-.437-1.062T15.5 5q-.4 0-.75.188t-.55.537q-.175.3-.425.538t-.6.237q-.5 0-.812-.375t-.163-.8q.35-1.05 1.263-1.687T15.5 3q1.45 0 2.475 1.025T19 6.5t-1.025 2.475T15.5 10zm16.95 7.7q-.5.225-.975-.062T18.5 16.8q0-.35.238-.587t.537-.413q.35-.2.538-.55T20 14.5q0-.625-.437-1.062T18.5 13H3q-.425 0-.712-.288T2 12t.288-.712T3 11h15.5q1.45 0 2.475 1.025T22 14.5q0 1.05-.55 1.913t-1.5 1.287"/>',konum:'<path fill="currentColor" d="M11 21.95v-1q-3.125-.35-5.363-2.587T3.05 13h-1q-.425 0-.712-.288T1.05 12t.288-.712T2.05 11h1q.35-3.125 2.588-5.363T11 3.05v-1q0-.425.288-.712T12 1.05t.713.288t.287.712v1q3.125.35 5.363 2.588T20.95 11h1q.425 0 .713.288t.287.712t-.287.713t-.713.287h-1q-.35 3.125-2.587 5.363T13 20.95v1q0 .425-.288.713T12 22.95t-.712-.287T11 21.95m5.95-5Q19 14.9 19 12t-2.05-4.95T12 5T7.05 7.05T5 12t2.05 4.95T12 19t4.95-2.05m-7.775-2.125Q8 13.65 8 12t1.175-2.825T12 8t2.825 1.175T16 12t-1.175 2.825T12 16t-2.825-1.175"/>'},st=(a,e="")=>`<svg class="ik ${e}" viewBox="0 0 24 24" aria-hidden="true">${Em[a]||""}</svg>`;var pt=(a,e=document)=>e.querySelector(a),Qe=Object.fromEntries(new URLSearchParams(location.search)),An=(a,e)=>{try{return JSON.parse(localStorage.getItem("yo_"+a))??e}catch{return e}},Fr=(a,e)=>{try{localStorage.setItem("yo_"+a,JSON.stringify(e))}catch{}},Va=a=>`${Math.floor(a/60)}:${(a%60).toFixed(1).padStart(4,"0")}`.replace(".",","),Ha={acik:"Açık",bulut:"Bulutlu",yagmur:"Yağmur",sis:"Sis",kar:"Kar"},fe=Object.assign({renk:0,harita:"sahil",hava:"acik",saat:"aksam",zor:"orta",gaz:1,ses:1,mod:"yaris",plaka:"34 YLD 210",cam:"arka",tur:"5",yol:"uzun",yer:"tel",egim:0},An("sec",{}));for(let a of["harita","hava","saat","zor","mod","plaka","tur","yol"])Qe[a]&&(fe[a]=Qe[a]);Qe.renk&&(fe.renk=+Qe.renk);var Am={2:"2",5:"5",10:"10",kupa:"Kupa"},Rm={uzun:"Uzun yol",tek:"Tek yer"},Ba=[["orman","acik","gunduz"],["sahil","acik","aksam"],["tokyo","yagmur","gece"],["kar","kar","gunduz"],["orman","sis","gunduz"],["sahil","bulut","gunduz"],["tokyo","acik","aksam"],["kar","acik","aksam"],["orman","yagmur","aksam"],["sahil","acik","gunduz"],["tokyo","acik","gece"],["orman","acik","gece"]],eh=+(Qe.etap||8e3),Cm=()=>fe.mod==="surus"&&fe.yol==="uzun",fd=()=>fe.mod==="yaris"&&fe.tur==="kupa",go=[["orman","acik","gunduz"],["sahil","acik","aksam"],["kar","kar","gunduz"],["tokyo","yagmur","gece"]],Pm=[10,7,5,3,2,1],Lm=["Sen","Poyraz","Lodos","Karayel","Meltem","Bora"],Pt=null,Zt=null,Or=null,rh=["orman","sahil","tokyo"],md=()=>Zn==="yolcu"&&fe.yer==="arac",En=()=>Fr("sec",fe),ht=pt("#ui"),De=window.Yolda,j,Zn=Qe.rol||"",Ct={hiz:-1,hava:"acik",saat:"gunduz",dz:0};CanvasRenderingContext2D.prototype.roundRect||=function(a,e,t,i,n){n=Math.min(+((n==null?void 0:n[0])??n)||0,t/2,i/2),this.moveTo(a+n,e),this.arcTo(a+t,e,a+t,e+i,n),this.arcTo(a+t,e+i,a,e+i,n),this.arcTo(a,e+i,a,e,n),this.arcTo(a,e,a+t,e,n),this.closePath()};window.addEventListener("error",a=>{var e;return(e=De==null?void 0:De.hata)==null?void 0:e.call(De,String(a.message).slice(0,200))});window.addEventListener("unhandledrejection",a=>{var e,t;return(t=De==null?void 0:De.hata)==null?void 0:t.call(De,String(((e=a.reason)==null?void 0:e.message)||a.reason).slice(0,200))});var pd;try{j=new fo(pt("#o"))}catch(a){throw ht.className="yukle",ht.innerHTML='<div class="cam yk"><b>Oyun açılamadı</b><span>Bu ekran üç boyutlu görüntüyü desteklemiyor</span></div>',(pd=De==null?void 0:De.hata)==null||pd.call(De,"webgl "+a.message),a}j.base=window.VARLIK||"../varlik/";var Ce="",cn=0,Dt=!1,od=0,dt=null,qt=(a,e,t="")=>`<div class="cam ${a}" ${t}>${e}</div>`,Br=()=>De?Ot("don",st("kapat")+"Yolda","Uygulamaya dön",'data-a="kapat"'):"",Ot=(a,e,t,i="")=>`<button class="cam dg ${a}" aria-label="${t}" ${i}>${e}</button>`;function ld(){if(!fe.ses||dt)return;let a=window.AudioContext||window.webkitAudioContext;if(!a)return;let e=new a,t=e.createGain(),i=e.createOscillator(),n=e.createOscillator(),r=e.createBiquadFilter(),s=e.createGain(),o=e.createBuffer(1,e.sampleRate*2,e.sampleRate),l=o.getChannelData(0),c=e.createBufferSource(),h=e.createBiquadFilter(),u=e.createGain(),d=0;for(let p=0;p<l.length;p++)d=d*.97+(Math.random()*2-1)*.1,l[p]=d*2;i.type="sawtooth",n.type="triangle",r.type="lowpass",r.frequency.value=420,s.gain.value=0,u.gain.value=0,c.buffer=o,c.loop=!0,h.type="bandpass",h.frequency.value=500,h.Q.value=.4,i.connect(r),n.connect(r),r.connect(s).connect(t),c.connect(h).connect(u).connect(t),t.gain.value=.5,t.connect(e.destination),i.start(),n.start(),c.start(),dt={a:e,v:t,m1:i,m2:n,lp:r,mg:s,nf:h,ng:u}}function Im(a,e,t,i){if(!dt)return;let n=dt.a.currentTime,r=Math.min(1,a%14/14),s=46+a*.9+r*34+e*8;dt.m1.frequency.setTargetAtTime(s,n,.08),dt.m2.frequency.setTargetAtTime(s*2.01,n,.08),dt.lp.frequency.setTargetAtTime(260+a*11+e*240,n,.1),dt.mg.gain.setTargetAtTime(Dt?0:.05+e*.05,n,.1),dt.ng.gain.setTargetAtTime(Dt?0:Math.min(.5,a*.006+t*.9+(i?.25:0)),n,.08),dt.nf.frequency.setTargetAtTime(t>.06?1300:i?240:420+a*9,n,.1)}var th=(a,e=.16)=>{if(!dt)return;let t=dt.a.createOscillator(),i=dt.a.createGain(),n=dt.a.currentTime;t.frequency.value=a,i.gain.setValueAtTime(.16,n),i.gain.exponentialRampToValueAtTime(.001,n+e),t.connect(i).connect(dt.v),t.start(),t.stop(n+e)};function ti(){var t;Ce==="canli"&&Object.assign(fe,An("sec",{})),Pt=null,Ce="garaj",j.renk=fe.renk,(t=j.plakaYaz)==null||t.call(j,fe.plaka),j.garaj({kay:innerWidth>innerHeight?.15:0,fov:innerWidth>innerHeight?25:42}),j.derle(),ht.className="garaj";let a=An("rekor",{}),e=Object.values(a).filter(Boolean).sort((i,n)=>i-n)[0];ht.innerHTML=`<div class="ust"><div class="ad"><b>Corolla</b><span>1.8 Hybrid · E210</span></div><div class="bos"></div>${Zn==="yolcu"?qt("sira yer",`<button data-s="yer:tel" class="${fe.yer==="arac"?"":"on"}">Telefonda</button><button data-s="yer:arac" class="${fe.yer==="arac"?"on":""}">Araç ekranında</button>`):""}${qt("hap",st("kupa")+`<b>${e?Va(e):"–"}</b><span>en iyi tur</span>`)}${Ot("yuv",st(fe.ses?"ses":"sessiz"),"Ses",'data-a="ses"')}${Br()}</div>
	<div class="modlar">${[["yaris","bayrak","Yarış","Altı araba. İki turdan dört yarışlık kupaya."],["surus","yol","Sürüş","Yarış yok. Bitmeyen yol, değişen hava ve gün."]].map(i=>Ot("mod"+(fe.mod===i[0]?" on":""),`<i>${st(i[1])}</i><div><b>${i[2]}</b><span>${i[3]}</span></div>`,i[2],`data-mod="${i[0]}"`)).join("")}</div>
	<div class="alt">${qt("renk",Ki.map((i,n)=>`<button aria-label="${i[0]}" data-renk="${n}" class="${n===fe.renk?"on":""}" style="--c:#${i[1].toString(16).padStart(6,"0")}"></button>`).join("")+`<span>${Ki[fe.renk][0]}</span>`)}
	${qt("plk",`<em></em><input aria-label="Plaka" ${Zn==="arac"?"readonly":""} maxlength="11" value="${fe.plaka.replace(/[^0-9A-ZÇĞİÖŞÜ ]/g,"")}">`)}<div class="bos"></div>${Ot("ana","Harita seç"+st("sag"),"Harita seç",'data-a="sec"')}</div><div id="bil"></div>`}function ih(){Ce="sec";let a=fe.mod==="yaris",e=fd();ht.className="sec"+(e?" kp":"");let t=(i,n,r,s)=>qt("sira",`<u>${i}</u>`+Object.entries(n).map(([o,l])=>`<button data-s="${r}:${o}" class="${fe[r]===o?"on":""}">${s?st(s[o]||o):""}<span>${Array.isArray(l)?l[0]:l}</span></button>`).join(""));ht.innerHTML=`<div class="ark" style="background-image:url(${vo(fe.harita)})"></div><div class="ust"><div class="ad"><b>${a?"Yarış":"Sürüş"}</b><span>Nerede, nasıl bir günde?</span></div><div class="bos"></div>${Ot("yuv",st("araba"),"Garaj",'data-a="garaj"')}${Br()}</div>
	<div class="har">${(e?go.map(i=>[i[0],mi[i[0]]]):Object.entries(mi)).map(([i,n])=>`<button class="kart ${fe.harita===i?"on":""}" data-s="harita:${i}" style="background-image:url(${vo(i)})"><div><b>${n.ad}</b><span>${e?go.findIndex(r=>r[0]===i)+1+". yarış":n.alt}</span></div></button>`).join("")}</div>
	<div class="sec2">${t("Hava",Ha,"hava",{})}${a?t("Rakipler",po,"zor"):qt("hap lim",`<b>${Jc[fe.harita]}</b><span>km/s sınır</span>`)}</div>
	<div class="alt">${t("Zaman",Nr,"saat",{})}${a?t("Tur",Am,"tur"):t("Yol",Rm,"yol")}<div class="bos"></div>${Ot("ana",st("oyna")+(md()?"Araçta başlat":"Başla"),"Başla",'data-a="basla"')}</div><div id="bil"></div>`}var vo=a=>`${window.VARLIK||"../varlik/"}r_${a}.webp`;function sh(a){let e=fe.mod==="yaris";ht.className="hud "+(a?"canli":e?"y":"s")+(j.ic?" ici":"");let t=qt("har2",`<svg viewBox="0 0 100 100"><path d="${j.path}"/><g id="nok"></g></svg>`);if(a){ht.innerHTML=`<div class="ust">${qt("hap cn",'<i class="nb"></i><b>Canlı</b><span id="cy">arabanla birlikte gidiyor</span>')}<div class="bos"></div>${Ot("oy",st("oyna")+"Oyna","Oyna",'data-a="garaj" id="oyna" hidden')}${qt("hap",st(fe.hava==="acik"?fe.saat:fe.hava)+`<b>${Ha[fe.hava]}</b>`)}${Br()}</div><div class="alt">${qt("hizb",'<b id="hz">0</b><span>km/s</span>')}<div class="bos"></div></div>`;return}ht.innerHTML=`<div class="ust">${e?qt("yer",`<b id="yr">6</b><span>/6</span><div><u>Tur</u><b id="tr">1/${j.turSay}</b></div><div><u>Süre</u><b id="sr">0:00,0</b></div>`):qt("yer",'<b id="kt">×1</b><div class="gn"><u>Temiz sürüş</u><p class="cb"><i id="tz"></i></p></div><div><u>Puan</u><b id="pn">0</b></div><div><u>Yol</u><b id="km">0,0 km</b></div>')}<div class="bos"></div>${t}<div class="dik">${Ot("yuv",st("dur"),"Duraklat",'data-a="dur"')}${Ot("yuv",st("foto"),"Kamera",'data-a="cam"')}</div>${Br()}</div>
	<div id="orta"></div><div id="bil"></div>
	<div class="alt"><div class="cam yonl" id="dir"><i class="l">${st("sol")}</i><i class="r">${st("sag")}</i><em id="tpz"></em></div><div class="bos"></div>
	<div class="hizb2"><b id="hz">0</b><span>km/s</span>${e?"":`<u id="lm">${j.limit}</u>`}</div><div class="bos"></div>
	<div class="ped">${e?`<button class="cam pd gc" id="gc" aria-label="Güç"><svg viewBox="0 0 80 80"><circle cx="40" cy="40" r="36"/><circle id="gh" class="d" cx="40" cy="40" r="36" pathLength="100"/></svg>${st("guc")}<span>Güç</span></button>`:""}<button class="cam pd fr" id="fr" aria-label="Fren"><b></b><span>Fren</span></button>${fe.gaz?"":'<button class="cam pd gz" id="gz" aria-label="Gaz"><b></b><span>Gaz</span></button>'}</div></div>`,km()}function km(){let a=pt("#dir"),e=pt("#tpz"),t=null,i=0,n=s=>{let o=a.getBoundingClientRect(),l=Math.max(-1,Math.min(1,(s.clientX-o.left-o.width/2)/(o.width/2-24)));j.in.steer=Math.sign(l)*Math.pow(Math.abs(l),1.35),e.style.transform=`translateX(${l*(o.width/2-30)}px)`};a.onpointerdown=s=>{t=s.pointerId,a.setPointerCapture(t),n(s)},a.onpointermove=s=>{s.pointerId===t&&n(s)},a.onpointerup=a.onpointercancel=()=>{t=null,j.in.steer=0,e.style.transform=""};let r=(s,o)=>{let l=pt(s);l&&(l.onpointerdown=c=>{l.setPointerCapture(c.pointerId),j.in[o]=1,l.classList.add("on")},l.onpointerup=l.onpointercancel=()=>{j.in[o]=0,l.classList.remove("on")})};r("#gc","guc"),r("#fr","fren"),r("#gz","gas"),j.in={steer:0,gas:fe.gaz?1:0,fren:0,guc:0}}var cd,wn=(a,e)=>{let t=pt("#bil");t&&(t.innerHTML=qt("hap",(e?st(e):"")+`<b>${a}</b>`),t.className="on",clearTimeout(cd),cd=setTimeout(()=>t.className="",1700))};Zn==="yolcu"&&!An("yerSec",0)&&(fe.yer="arac");Zn==="arac"&&(fe.cam="ic");var gd=a=>a.canli?[rh[a.i%3],Ct.hava,Ct.saat]:Ba[a.i];async function Dm(){var l;let a=Pt,e=gd(a);if(!e||a.gec)return;a.gec=1;let t=document.createElement("div");t.id="tunel",t.innerHTML=`<div><span>${a.canli?"Sırada":((a.km+j.yolu)/1e3|0)+". kilometre"}</span><b>${mi[e[0]].ad}</b><span>${Ha[e[1]]} · ${Nr[e[2]]}</span></div>`,ht.append(t),requestAnimationFrame(()=>t.classList.add("on")),await new Promise(c=>setTimeout(c,750));let i={puan:j.puan,temiz:j.temiz,kat:j.kat,sure:j.sure},n=j.cars[0].v;a.km+=j.yolu,j.yolu=0,a.bas=0;let r={harita:e[0],hava:e[1],saat:e[2]};try{await j.yukle(r)}catch{a.gec=0,a.bas=0,t.remove();return}if(Pt!==a||Ce==="garaj"||(j.basla({...j.o,...r,v:n,s:60}),await j.derle(),Pt!==a||Ce==="garaj"))return;Object.assign(j,i),a.i=(a.i+1)%Ba.length,!a.canli&&Ba[a.i][0]===r.harita&&(a.i=(a.i+1)%Ba.length),a.gec=0,a.on=0,a.canli&&(Object.assign(fe,r),sh(1),ht.append(t));let s=pt(".har2 path");s&&s.setAttribute("d",j.path);let o=pt("#lm");o&&(o.textContent=j.limit),j.yerlestir(1/60),j.ciz(),cn=performance.now(),Fa=0,Qe.dene&&console.log("etap",a.canli||"",a.km|0,r.harita,r.hava,r.saat,"hiz",Math.round(n*3.6),Math.round(j.cars[0].v*3.6),"geo",j.ren.info.memory.geometries,"doku",j.ren.info.memory.textures,"js",((l=performance.memory)==null?void 0:l.usedJSHeapSize)>>20,"puan",j.puan|0),t.classList.remove("on"),setTimeout(()=>t.remove(),800)}async function Ga(a={}){var t,i;if(md()&&!a.canli){De==null||De.arac("basla",JSON.stringify(fe)),bd();return}Pt=null,fd()&&!a.canli?((!Zt||Zt.i>=4)&&(Zt={i:0,p:[0,0,0,0,0,0]}),[fe.harita,fe.hava,fe.saat]=go[Zt.i]):Zt=null,Cm()&&!a.canli&&(Pt={i:(Ba.findIndex(r=>r[0]===fe.harita)+1)%Ba.length,km:0}),a.canli&&(Pt={canli:1,i:rh.indexOf(fe.harita)+1,km:0}),Ce="yukle",ht.className="yukle",ht.innerHTML=`<div class="ark" style="background-image:url(${vo(fe.harita)})"></div>${qt("yk",`<b>${mi[fe.harita].ad}</b><span>${Ha[fe.hava]} · ${Nr[fe.saat]}</span><p class="cb"><i></i></p>`)}`,await new Promise(n=>setTimeout(n,60));try{await j.yukle(fe)}catch(n){(t=De==null?void 0:De.hata)==null||t.call(De,n.message),ti();return}if(Ce!=="yukle")return;try{j.renk=fe.renk,j.basla({harita:fe.harita,hava:fe.hava,saat:fe.saat,mod:fe.mod,zor:fe.zor,plaka:fe.plaka,cam:fe.cam,s:+(Qe.s||60),v:0,tur:fe.tur==="kupa"?4:+fe.tur,...a}),await j.derle()}catch(n){(i=De==null?void 0:De.hata)==null||i.call(De,"dünya: "+n.message),ti(),wn("Bu yer açılamadı");return}if(Ce!=="yukle")return;j.yerlestir(1/60),j.ciz(),cn=performance.now(),Fa=0,Dt=!1,Ce=a.canli?"canli":"oyun",j.olay=(n,r)=>{var s;if(n==="basla"&&(th(990,.5),wn("Başla!")),n==="tur"&&r){let o=fe.harita,l=An("rekor",{});!l[o]||r<l[o]?(l[o]=r,Fr("rekor",l),wn(`En iyi tur ${Va(r)}`,"kupa")):wn(`Tur ${Va(r)}`,"sure")}n==="kat"&&(wn(`Temiz sürüş ×${r}`,"temiz"),th(700)),n==="carp"&&((s=navigator.vibrate)==null||s.call(navigator,40)),n==="kurtar"&&(wn("Yola döndün"),ht.classList.remove("kur"),ht.offsetWidth,ht.classList.add("kur")),n==="bitti"&&setTimeout(vd,1800,r)},j.gercek=a.canli?Ct.hiz:null,j.havaAd=Ha[fe.hava],sh(!!a.canli);let e=window.yolda.bek;window.yolda.bek=null,e!=null&&window.yolda.komut("basla",e)}function vd(a){if(Ce!=="oyun")return;Ce="bitti",ht.className="bitti";let e=a.sira<=3?4-a.sira:0,t="",i="Yeniden yarış";if(Zt){a.dizi.forEach((r,s)=>Zt.p[r]+=Pm[s]),Zt.i++;let n=Zt.p.map((r,s)=>[r,s]).sort((r,s)=>s[0]-r[0]||r[1]-s[1]);t=`<div class="tbl">${n.map(([r,s],o)=>`<div class="${s?"":"ben"}"><u>${o+1}</u><b>${Lm[s]}</b><span>${r}</span></div>`).join("")}</div>`,i=Zt.i<4?"Sıradaki: "+mi[go[Zt.i][0]].ad:"Yeni kupa",Zt.i>=4&&(a={...a,sira:1+n.findIndex(r=>!r[1]),kupa:1})}window.yolda.sonuc={sira:a.sira,dv:i},ht.innerHTML=qt("sonuc",`<div class="yl">${[1,2,3].map(n=>`<i class="${n<=e?"on":""}">${st("yildiz")}</i>`).join("")}</div><h1>${a.sira}. oldun</h1>${t}<div class="uc"><div><u>Toplam</u><b>${Va(a.sure)}</b></div><div><u>En iyi tur</u><b>${Va(a.tur)}</b></div><div><u>Harita</u><b>${mi[fe.harita].ad}</b></div></div><div class="iki">${Ot("",st("araba")+"Garaj","Garaj",'data-a="garaj"')}${Ot("ana",(Zt&&Zt.i<4?st("oyna"):st("yine"))+i,i,'data-a="basla"')}</div>`)}function Um(a){let e=An("sec",{});Object.assign(fe,{harita:Ct.hava==="kar"?"kar":(a||rh.includes(e.harita))&&e.harita?e.harita:"orman",hava:Ct.hava,saat:Ct.saat,mod:"surus"}),Zt=null,Dt=!1,Ga({canli:1,auto:1,v:Math.max(0,Ct.hiz)/3.6,hiz:Math.max(0,Ct.hiz)/3.6})}var it={s:0,f:0,g:1,u:0,tut:null,sen:0},Zc=0,hd="";function bd(){Ce="kumanda",Or=null,it.s=it.f=it.u=0,it.g=fe.gaz?1:0;let a=fe.mod==="yaris";ht.className="kumanda",ht.innerHTML=`<div class="ark" style="background-image:url(${vo(fe.harita)})"></div><div class="ust">${qt("hap cn",`<i class="nb"></i><b>Araç ekranında</b><span id="kh">${mi[fe.harita].ad}</span>`)}<div class="bos"></div>${qt("hap",'<b id="k1">–</b><span id="k2"></span>')}${Ot("oy",st("oyna")+"Oyna","Oyna",'data-k="basla" id="yz" hidden')}${Ot("yuv",st("dur"),"Duraklat",'data-k="dur" id="kd"')}${Ot("yuv",st("foto"),"Kamera",'data-k="cam"')}${Ot("yuv",st("araba"),"Garaj",'data-k="garaj"')}${Br()}</div>
	<div class="ort"><div class="dirk" id="dk"><div class="cam jk" id="jk"><i class="l">${st("sol")}</i><i class="r">${st("sag")}</i><em id="dg"></em></div><span id="dy">Sola sağa çek, aşağı çekince fren</span></div><div class="bos"></div><div class="pdl"><button class="cam pdk" id="pf" aria-label="Fren"><b></b><span>Fren</span></button>${fe.gaz?"":'<button class="cam pdk gz" id="pg" aria-label="Gaz"><b></b><span>Gaz</span></button>'}</div>${a?`<button class="cam gck" id="pu" aria-label="Güç"><svg viewBox="0 0 80 80"><circle cx="40" cy="40" r="36"/><circle id="gh" class="d" cx="40" cy="40" r="36" pathLength="100"/></svg>${st("guc")}<span>Güç</span></button>`:""}</div><div id="bil"></div>`;let e=(n,r)=>{let s=pt(n);s&&(s.onpointerdown=o=>{var l;s.setPointerCapture(o.pointerId),it[r]=1,s.classList.add("on"),(l=navigator.vibrate)==null||l.call(navigator,12)},s.onpointerup=s.onpointercancel=()=>{it[r]=0,s.classList.remove("on")})};e("#pf","f"),e("#pg","g"),e("#pu","u");let t=pt("#jk"),i=n=>{let r=t.getBoundingClientRect(),s=r.width/2-34,o=n.clientX-r.left-r.width/2,l=n.clientY-r.top-r.height/2,c=Math.max(1,Math.hypot(o,l)/s),h=o/c/s;it.y=l/c/s,it.s=Math.sign(h)*Math.pow(Math.abs(h),1.3),it.f=it.y>.6?1:0};it.y=0,t.onpointerdown=n=>{var r;t.setPointerCapture(n.pointerId),it.tut=n.pointerId,(r=navigator.vibrate)==null||r.call(navigator,10),i(n)},t.onpointermove=n=>{n.pointerId===it.tut&&i(n)},t.onpointerup=t.onpointercancel=()=>{it.tut=null,it.y=it.f=0,it.sen||(it.s=0)}}window.addEventListener("devicemotion",a=>{var h;let e=Ce==="kumanda",t=Ce==="oyun"&&fe.egim,i=a.accelerationIncludingGravity;if(!(e||t)||!i||i.x==null)return;let{x:n,y:r}=i;if(Math.hypot(n,r)<3)return;let s=((h=screen.orientation)==null?void 0:h.angle)??window.orientation??90,o=(s===90?Math.atan2(r,n):s===270||s===-90?Math.atan2(-r,-n):Math.atan2(-n,r))*57.3,l=Math.max(0,Math.abs(o)-2)/30,c=Math.sign(o)*Math.min(1,l);if(t){j.in.steer=c;return}if(!it.sen){it.sen=1;let u=pt("#dy");u&&(u.textContent="Çek ya da telefonu direksiyon gibi çevir")}it.tut==null&&(it.s=it.s*.6+c*.4)});function xd(a){let e=pt("#dg");if(e){let i=e.parentNode.clientWidth/2-34;e.style.transform=`translate(${(Math.sign(it.s)*Math.pow(Math.abs(it.s),.77)*i).toFixed(1)}px,${((it.y||0)*i).toFixed(1)}px)`}let t=[it.s.toFixed(2),it.f,it.g,it.u].join();(t!==hd&&a-Zc>33||a-Zc>220)&&(hd=t,Zc=a,De==null||De.gir(+it.s.toFixed(2),it.f,it.g,it.u))}window.yolda={arac(a,e,t){if(Ct.hiz=a,Ha[e]&&(Ct.hava=e),Nr[t]&&(Ct.saat=t),Zn!=="arac")return;Ct.dz=a<3?Ct.dz+1:0;let i=performance.now();if(i-(this.at||0)>600&&Ce!=="yukle"&&(this.tik=(this.tik||0)+1),this.at=i,ht.classList.toggle("kilit",a>=8&&Ce!=="canli"),a>=8&&Ce&&Ce!=="canli"&&Ce!=="yukle"&&!((Ce==="oyun"||Ce==="bitti")&&this.yolcu())){Um();return}if(j.gercek=Ce==="canli"?a:null,Ce==="canli"){j.o.hiz=Math.max(0,a)/3.6;let n=pt("#oyna");n&&(n.hidden=Ct.dz<4);let r=pt("#cy");r&&(r.textContent=Ct.dz>=4?"araban duruyor":"arabanla birlikte gidiyor")}},hareket(a,e){Ce!=="canli"||!j.o||(Ct.hiz=a,j.gercek=a,j.o.hiz=Math.max(0,a)/3.6,j.o.don=-e/57.3)},yolcu(){return!!this.yo&&this.tik<4},gir(a,e,t,i){this.yo=performance.now(),this.tik=0,Ce==="oyun"&&(j.in={steer:a,fren:e,gas:t,guc:i},this.son=this.yo,ht.classList.contains("uzak")||ht.classList.add("uzak"))},komut(a,e){if(this.yo=performance.now(),this.tik=0,Ce==="yukle"){a==="basla"&&(this.bek=e);return}if(Ce==="canli"&&a!=="basla"){a==="cam"&&nh();return}Ce==="canli"&&Object.assign(fe,An("sec",{}),{cam:fe.cam}),a==="basla"?(e&&(Object.assign(fe,JSON.parse(e),{cam:fe.cam}),En()),Dt&&(Dt=!1),Ga()):a==="dur"?Jn():a==="cam"?nh():a==="garaj"&&(Dt=!1,ti())},durum(){let a=fe.mod==="yaris",e={e:Ce,dur:Dt,mod:fe.mod,harita:fe.harita};return Ce==="canli"&&j.cars&&Object.assign(e,{hz:Ct.hiz,a:String(Math.max(0,Ct.hiz)),b:"km/s · arabanın hızı",dz:Ct.dz}),Ce==="oyun"&&j.cars&&Object.assign(e,{hz:Math.round(j.cars[0].v*3.6),a:a?String(j.sira()):((((Pt==null?void 0:Pt.km)||0)+j.yolu)/1e3).toFixed(1).replace(".",","),b:a?`/6 · Tur ${Math.max(1,Math.min(j.turSay,j.cars[0].lap+1))}/${j.turSay}`:"km · ×"+j.kat,gu:j.guc,geri:j.hal==="geri"}),Ce==="bitti"&&(e.s=this.sonuc),JSON.stringify(e)},durumYaz(a){var r,s;if(Ce!=="kumanda"||!a)return;typeof a=="string"&&(a=JSON.parse(a));let e=Or==null?void 0:Or.e;Or=a;let t=(o,l)=>{let c=pt(o);c&&c.textContent!==l&&(c.textContent=l)};if(a.e==="yok"){ti(),wn("Araç ekranındaki oyun kapandı");return}let i=pt("#yz");i&&(i.hidden=a.e!=="canli",pt("#kd").hidden=!i.hidden),t("#k1",a.a||"–"),t("#k2",a.dur?"Durdu":a.b||(a.e==="yukle"?"Yükleniyor":""));let n=pt("#gh");if(n&&(n.style.strokeDashoffset=100-(a.gu||0)*100),a.e==="bitti"&&e!=="bitti"){let o=document.createElement("div");o.id="dr",o.innerHTML=qt("sonuc",`<h1>${((r=a.s)==null?void 0:r.sira)||""}. oldun</h1><div class="iki">${Ot("",st("araba")+"Harita seç","Harita seç",'data-k="garaj"')}${Ot("ana",st("oyna")+(((s=a.s)==null?void 0:s.dv)||"Yeniden yarış"),"Devam",'data-k="basla"')}</div>`),ht.append(o)}else if(a.e!=="bitti"){let o=pt("#dr");o&&!a.dur&&o.remove()}},gizle(a){a?(Ce==="oyun"&&!Dt&&Jn(),dt==null||dt.a.suspend(),this.uyku=1):(this.uyku=0,(Ce!=="oyun"||!Dt)&&(dt==null||dt.a.resume()))},geri(){return Ce==="oyun"?(Dt?ti():Jn(),!0):Ce==="kumanda"?(De==null||De.arac("garaj",""),ti(),!0):Ce==="sec"||Ce==="bitti"?(Dt=!1,ti(),!0):!1}};function Jn(){if(Ce!=="oyun")return;Dt=!Dt;let a=pt("#dr");if(!Dt){a==null||a.remove();return}a=document.createElement("div"),a.id="dr",a.innerHTML=qt("sonuc",`<h1>Durdu</h1><div class="uc"><button data-t="gaz" class="${fe.gaz?"on":""}">Otomatik gaz</button>${Zn==="arac"?"":`<button data-t="egim" class="${fe.egim?"on":""}">Çevirerek sür</button>`}<button data-t="ses" class="${fe.ses?"on":""}">Ses</button></div><div class="iki">${Ot("",st("araba")+"Garaj","Garaj",'data-a="garaj"')}${Ot("",st("yine")+"Baştan","Baştan",'data-a="basla"')}${Ot("ana",st("oyna")+"Devam","Devam",'data-a="dur"')}</div>`),ht.append(a)}var Nm=()=>ht.classList.toggle("ici",j.ic);function nh(){let a=["ic","arka","alcak","kus"];fe.cam=a[(a.indexOf(fe.cam)+1)%4],j.o&&j.cars&&(j.kamera(fe.cam),Nm()),En()}ht.addEventListener("click",a=>{var i,n,r;let e=a.target.closest("button");if(!e)return;Ce!=="kumanda"&&ld();let t=e.dataset;if(t.k){De==null||De.arac(t.k,""),t.k==="garaj"&&ti();return}if(t.renk)fe.renk=+t.renk,En(),ti();else if(t.mod)fe.mod=t.mod,En(),ti();else if(t.s){let[s,o]=t.s.split(":");if(fe[s]=o,s==="harita"&&(fe.tur==="kupa"&&fe.mod==="yaris"&&(fe.tur="5"),fe.hava=mi[o].hava,fe.saat=mi[o].saat),En(),s==="yer"){Fr("yerSec",1),ti();return}let l=(i=pt(".har"))==null?void 0:i.scrollLeft;ih(),pt(".har").scrollLeft=l}else if(t.t)if(fe[t.t]=fe[t.t]?0:1,En(),e.classList.toggle("on"),t.t==="egim")j.in.steer=0;else if(t.t==="ses")fe.ses?ld():(dt==null||dt.a.close(),dt=null);else{let s=Dt;sh(),Dt=!1,s&&Jn()}else t.a==="ses"?(fe.ses=fe.ses?0:1,En(),fe.ses||(dt==null||dt.a.close(),dt=null),ti()):t.a==="cam"?nh():t.a==="kapat"?(Ce==="kumanda"&&(De==null||De.arac("kapat","")),De==null||De.kapat()):(r=(n={sec:ih,garaj:ti,basla:()=>{Zt&&Dt&&(Zt=null),Ga()},dur:Jn})[t.a])==null||r.call(n)});ht.addEventListener("change",a=>{a.target.matches(".plk input")&&(fe.plaka=a.target.value.toLocaleUpperCase("tr").replace(/[^0-9A-ZÇĞİÖŞÜ ]/g,"").trim()||"34 YLD 210",En(),ti())});var Tn=(a,e)=>{let t={ArrowLeft:"l",a:"l",ArrowRight:"r",d:"r",ArrowUp:"g",w:"g",ArrowDown:"f",s:"f"," ":"b",Shift:"b"}[a.key];!t||Ce!=="oyun"||(a.preventDefault(),Tn[t]=e,j.in.steer=(Tn.r?1:0)-(Tn.l?1:0),j.in.fren=Tn.f?1:0,j.in.guc=Tn.b?1:0,j.in.gas=fe.gaz||Tn.g?1:0)};addEventListener("keydown",a=>{a.key==="Escape"?Jn():Tn(a,1)});addEventListener("keyup",a=>Tn(a,0));document.addEventListener("visibilitychange",()=>{document.hidden&&Ce==="oyun"&&!Dt&&Jn()});addEventListener("resize",()=>{Ce==="garaj"&&ti()});var Fa=0,$c=-1;function ah(){let a=j.cars[0],e=(n,r)=>{let s=pt(n);s&&s.textContent!==r&&(s.textContent=r)};(Ce!=="canli"||Ct.hiz<0)&&e("#hz",String(Math.round(a.v*3.6)));let t=pt("#nok");if(t&&(t.innerHTML=j.cars.filter(n=>!n.ters).map(n=>{let r=j.kx(n.c.position);return`<circle cx="${r[0].toFixed(1)}" cy="${r[1].toFixed(1)}" r="${n.me?5.4:3.4}" class="${n.me?"me":""}"/>`}).reverse().join("")),Pt&&!Pt.gec){if(j.yolu>eh-900&&!Pt.on){Pt.on=1;let n=gd(Pt);j.yukle({harita:n[0],hava:n[1],saat:n[2]}).catch(()=>0)}j.yolu>eh&&Dm()}if(Ce==="canli"){Ct.hiz>=0&&e("#hz",String(Ct.hiz));return}if(fe.mod==="yaris")e("#yr",String(j.sira())),e("#tr",`${Math.max(1,Math.min(j.turSay,a.lap+1))}/${j.turSay}`),e("#sr",Va(j.sure)),pt("#gh").style.strokeDashoffset=100-j.guc*100,pt("#gc").classList.toggle("var",j.guc>.25);else{e("#kt","×"+j.kat);let n=(((Pt==null?void 0:Pt.km)||0)+j.yolu)/1e3;e("#km",n.toLocaleString("tr",{minimumFractionDigits:1,maximumFractionDigits:1})+" km"),e("#pn",Math.round(j.puan).toLocaleString("tr")),pt("#tz").style.width=(j.kat>=5?100:j.temiz%500/5)+"%",pt("#lm").classList.toggle("asti",a.v*3.6>j.limit*1.1)}let i=pt("#orta");if(j.hal==="geri"){let n=Math.ceil(j.geri-.6);n!==$c&&($c=n,i.innerHTML=n>0?`<b>${n}</b>`:"",n>0&&th(520))}else i.innerHTML&&(i.innerHTML="",$c=-1)}function zm(a){if(!j.derleniyor){if(j.mod==="garaj"){j.me&&(od+=a*.22,j.me.rotation.y=-.62+Math.sin(od)*.5,j.ref&&(j.ref.rotation.y=j.me.rotation.y)),j.ciz();return}if(!(!j.cars||Ce==="yukle")){if(!Dt){for(Fa=Math.min(.1,Fa+a);Fa>=1/120;)j.step(1/120),Fa-=1/120;j.yerlestir(a)}if(j.ciz(),Ce==="oyun"||Ce==="canli"){ah();let e=j.cars[0];Im(e.v,j.in.gas&&j.hal==="sur"?1:0,Math.abs(e.kay||0),e.dis)}}}}var Gr=[[1,1,1],[.86,1,1],[.72,1,1],[.72,0,1],[.6,0,1],[.6,0,0],[.48,0,0]],Di=Math.min(Gr.length-1,Math.max(0,+(Qe.kd??An("kademe",0))||0)),ud=0,Om=Gr.map(()=>0),zr=0,Yi=-2,mo=0,dd=0,yd=null,Fm=0;function Qc(){if(yd=j.comp,j.sade)return;let[a,e,t]=Gr[Di],i=+(Math.min(2,devicePixelRatio||1)*(j.mod==="garaj"?Math.max(.8,a):a)).toFixed(2);j.comp.guc=e?j.parlama[0]:0,j.ren.shadowMap.enabled!==!!t&&(j.ren.shadowMap.enabled=!!t,j.sc.traverse(n=>{n.material&&[].concat(n.material).forEach(r=>r.needsUpdate=!0)})),Math.abs(i-j.ren.getPixelRatio())>.02&&(j.ren.setPixelRatio(i),j.boy())}function Bm(a){var i;if(!j.comp)return;if(yd!==j.comp){Qc(),zr=0,Yi=-2;return}if(Qe.kd||j.mod==="garaj"||Dt||j.sade||Ce==="yukle"){zr=0,Yi=Math.min(0,Yi);return}if(a>.25&&++dd<4||(a<=.25&&(dd=0),Yi+=a,Yi<0)||(zr++,Yi<1.5))return;let e=zr/Yi,t=Ce==="canli"?24:42;zr=Yi=0,window.FPS=e,++Fm===12&&((i=De==null?void 0:De.hata)==null||i.call(De,`${Math.round(e)} kare/sn, görüntü kademesi ${Di} · ${j.kart.slice(0,60)}`)),e<t&&Di<Gr.length-1?(++Om[Di]>1&&(ud=Di+1),Di=Math.min(Gr.length-1,Di+(e<t*.6?2:1)),mo=0,Fr("kademe",Di),Qc(),Yi=-.7):e>(Ce==="canli"?28.5:56)&&Di>ud?++mo>=6&&(Di--,mo=0,Fr("kademe",Di),Qc(),Yi=-.7):mo=0}function _d(a){if(requestAnimationFrame(_d),window.yolda.uyku){cn=a;return}if(Ce==="kumanda"){cn=a,xd(a);return}if(a-cn<(Ce==="canli"||Ce==="garaj"?30:13))return;if(Ce==="sec"||Ce==="bitti"){cn=a;return}window.yolda.son&&Ce==="oyun"&&performance.now()-window.yolda.son>700&&(window.yolda.son=0,j.in={steer:0,fren:0,gas:fe.gaz?1:0,guc:0});let e=(a-cn)/1e3,t=Math.min(.05,e);cn=a,!Qe.elle&&(zm(t),Bm(e))}j.boy();Qe.kd&&(window.G=j);Qe.dene?(fe.yol="uzun",fe.mod="surus",Qe.elle=1,Ga({auto:1,v:24,vt:25}).then(async()=>{for(let a=0;a<400&&((Pt==null?void 0:Pt.km)||0)<eh*13;a++){if(!Pt.gec){for(let e=0;e<240;e++)j.step(1/60);j.yerlestir(1/60),j.ciz(),ah()}await new Promise(e=>setTimeout(e,40))}console.log("bitti",Pt.km|0),document.title="ok"})):Qe.ekran==="kumanda"?(bd(),Qe.hiz&&(it.s=-.2,xd(0),window.yolda.durumYaz({e:"oyun",a:"3",b:"/6 · Tur 2/5",gu:.65})),setTimeout(()=>document.title="ok",900)):Qe.ekran==="sec"?(ih(),setTimeout(()=>document.title="ok",900)):Qe.ekran==="bitti"?Ga({auto:1,v:20}).then(()=>{for(let a=0;a<200;a++)j.step(1/60),j.yerlestir(1/60);j.ciz(),Ce="oyun",vd({sira:1,dizi:[0,3,1,5,2,4],sure:168.4,tur:81.7}),setTimeout(()=>document.title="ok",400)}):Qe.ekran==="oyun"||Qe.ekran==="canli"?Ga({auto:+(Qe.auto??1),v:+(Qe.v||30),vt:+(Qe.vt||38),canli:Qe.ekran==="canli"}).then(()=>{Qe.ekran==="canli"&&(Ct.hiz=+(Qe.v||20)*3.6|0);let a=+(Qe.t||4)*60;Qe.guc&&(j.guc=+Qe.guc);for(let e=0;e<a;e++)j.step(1/60),j.yerlestir(1/60);Qe.lap&&j.cars.forEach(e=>e.lap=+Qe.lap-1),Qe.sure&&(j.sure=+Qe.sure),Qe.puan&&(j.puan=+Qe.puan,j.temiz=1360,j.kat=3),j.yerlestir(1/60),j.ciz(),ah(),Qe.bil&&wn(...Qe.bil.split("|")),setTimeout(()=>{j.ciz(),document.title="ok"},500)}):(ht.className="yukle",j.arabaYukle().then(()=>{Ce||ti(),setTimeout(()=>document.title="ok",700)}).catch(a=>{var e;console.log(a.stack),ht.innerHTML='<div class="cam yk"><b>Oyun açılamadı</b></div>',(e=De==null?void 0:De.hata)==null||e.call(De,a.message)}));requestAnimationFrame(a=>{cn=a,_d(a)});export{zm as kare};
