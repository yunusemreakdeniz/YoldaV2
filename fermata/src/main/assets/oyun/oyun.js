var pu=2;var pd=0,Sr=1,ei=2;var fu=2;var mu=5,Ji=100,fd=101,md=102;var gd=200,Bs=201,vd=202,bd=203,jo=204,Xo=205,xd=206,_d=207,yd=208,Md=209,Sd=210,wd=211,Td=212,Ed=213,Ad=214,Rd=0,Cd=1,Pd=2,Ld=3,Id=4,Dd=5,kd=6,Ud=7;var gu=4;var vu=300,hr=301,ur=302,Ko=303,Yo=304,Gs=306,kn=1e3,Zr=1001,Jo=1002,Ti=1003,Nd=1004;var Ra=1005;var wi=1006,co=1007;var ar=1008;var fn=1009,bu=1010,xu=1011,$r=1012,Sc=1013,Un=1014,Ui=1015,Gn=1016,wc=1017,Tc=1018,dr=1020,_u=35902,yu=1021,Vs=1022,Ni=1023,Mu=1024,Su=1025,Qr=1026,pr=1027,Ec=1028,Ac=1029,wu=1030,Rc=1031;var Cc=1033,os=33776,ls=33777,cs=33778,hs=33779,Zo=35840,$o=35841,Qo=35842,el=35843,tl=36196,il=37492,nl=37496,rl=37808,al=37809,sl=37810,ol=37811,ll=37812,cl=37813,hl=37814,ul=37815,dl=37816,pl=37817,fl=37818,ml=37819,gl=37820,vl=37821,us=36492,bl=36494,xl=36495,Tu=36283,_l=36284,yl=36285,Ml=36286;var ds=2300,Sl=2301,ho=2302,eh=2400,th=2401,ih=2402;var Eu=3201;var rr="",Vt="srgb",wr="srgb-linear",Hs="linear",ht="srgb";var qn=7680;var Od=512,zd=513,Fd=514,Bd=515,Gd=516,Vd=517,Hd=518,qd=519,wl=35044;var nh="300 es",fr=2e3,ps=2001,mn=class{addEventListener(e,t){this._listeners===void 0&&(this._listeners={});let i=this._listeners;i[e]===void 0&&(i[e]=[]),i[e].indexOf(t)===-1&&i[e].push(t)}hasEventListener(e,t){if(this._listeners===void 0)return!1;let i=this._listeners;return i[e]!==void 0&&i[e].indexOf(t)!==-1}removeEventListener(e,t){if(this._listeners===void 0)return;let i=this._listeners[e];if(i!==void 0){let n=i.indexOf(t);n!==-1&&i.splice(n,1)}}dispatchEvent(e){if(this._listeners===void 0)return;let t=this._listeners[e.type];if(t!==void 0){e.target=this;let i=t.slice(0);for(let n=0,a=i.length;n<a;n++)i[n].call(this,e);e.target=null}}},$t=["00","01","02","03","04","05","06","07","08","09","0a","0b","0c","0d","0e","0f","10","11","12","13","14","15","16","17","18","19","1a","1b","1c","1d","1e","1f","20","21","22","23","24","25","26","27","28","29","2a","2b","2c","2d","2e","2f","30","31","32","33","34","35","36","37","38","39","3a","3b","3c","3d","3e","3f","40","41","42","43","44","45","46","47","48","49","4a","4b","4c","4d","4e","4f","50","51","52","53","54","55","56","57","58","59","5a","5b","5c","5d","5e","5f","60","61","62","63","64","65","66","67","68","69","6a","6b","6c","6d","6e","6f","70","71","72","73","74","75","76","77","78","79","7a","7b","7c","7d","7e","7f","80","81","82","83","84","85","86","87","88","89","8a","8b","8c","8d","8e","8f","90","91","92","93","94","95","96","97","98","99","9a","9b","9c","9d","9e","9f","a0","a1","a2","a3","a4","a5","a6","a7","a8","a9","aa","ab","ac","ad","ae","af","b0","b1","b2","b3","b4","b5","b6","b7","b8","b9","ba","bb","bc","bd","be","bf","c0","c1","c2","c3","c4","c5","c6","c7","c8","c9","ca","cb","cc","cd","ce","cf","d0","d1","d2","d3","d4","d5","d6","d7","d8","d9","da","db","dc","dd","de","df","e0","e1","e2","e3","e4","e5","e6","e7","e8","e9","ea","eb","ec","ed","ee","ef","f0","f1","f2","f3","f4","f5","f6","f7","f8","f9","fa","fb","fc","fd","fe","ff"],rh=1234567,or=Math.PI/180,mr=180/Math.PI;function Oi(){let r=4294967295*Math.random()|0,e=4294967295*Math.random()|0,t=4294967295*Math.random()|0,i=4294967295*Math.random()|0;return($t[255&r]+$t[r>>8&255]+$t[r>>16&255]+$t[r>>24&255]+"-"+$t[255&e]+$t[e>>8&255]+"-"+$t[e>>16&15|64]+$t[e>>24&255]+"-"+$t[63&t|128]+$t[t>>8&255]+"-"+$t[t>>16&255]+$t[t>>24&255]+$t[255&i]+$t[i>>8&255]+$t[i>>16&255]+$t[i>>24&255]).toLowerCase()}function Ut(r,e,t){return Math.max(e,Math.min(t,r))}function Tl(r,e){return(r%e+e)%e}function Xr(r,e,t){return(1-t)*r+t*e}function Si(r,e){switch(e.constructor){case Float32Array:return r;case Uint32Array:return r/4294967295;case Uint16Array:return r/65535;case Uint8Array:return r/255;case Int32Array:return Math.max(r/2147483647,-1);case Int16Array:return Math.max(r/32767,-1);case Int8Array:return Math.max(r/127,-1);default:throw new Error("Invalid component type.")}}function lt(r,e){switch(e.constructor){case Float32Array:return r;case Uint32Array:return Math.round(4294967295*r);case Uint16Array:return Math.round(65535*r);case Uint8Array:return Math.round(255*r);case Int32Array:return Math.round(2147483647*r);case Int16Array:return Math.round(32767*r);case Int8Array:return Math.round(127*r);default:throw new Error("Invalid component type.")}}var gi={DEG2RAD:or,RAD2DEG:mr,generateUUID:Oi,clamp:Ut,euclideanModulo:Tl,mapLinear:function(r,e,t,i,n){return i+(r-e)*(n-i)/(t-e)},inverseLerp:function(r,e,t){return r!==e?(t-r)/(e-r):0},lerp:Xr,damp:function(r,e,t,i){return Xr(r,e,1-Math.exp(-t*i))},pingpong:function(r,e=1){return e-Math.abs(Tl(r,2*e)-e)},smoothstep:function(r,e,t){return r<=e?0:r>=t?1:(r=(r-e)/(t-e))*r*(3-2*r)},smootherstep:function(r,e,t){return r<=e?0:r>=t?1:(r=(r-e)/(t-e))*r*r*(r*(6*r-15)+10)},randInt:function(r,e){return r+Math.floor(Math.random()*(e-r+1))},randFloat:function(r,e){return r+Math.random()*(e-r)},randFloatSpread:function(r){return r*(.5-Math.random())},seededRandom:function(r){r!==void 0&&(rh=r);let e=rh+=1831565813;return e=Math.imul(e^e>>>15,1|e),e^=e+Math.imul(e^e>>>7,61|e),((e^e>>>14)>>>0)/4294967296},degToRad:function(r){return r*or},radToDeg:function(r){return r*mr},isPowerOfTwo:function(r){return!(r&r-1)&&r!==0},ceilPowerOfTwo:function(r){return Math.pow(2,Math.ceil(Math.log(r)/Math.LN2))},floorPowerOfTwo:function(r){return Math.pow(2,Math.floor(Math.log(r)/Math.LN2))},setQuaternionFromProperEuler:function(r,e,t,i,n){let a=Math.cos,s=Math.sin,o=a(t/2),l=s(t/2),c=a((e+i)/2),h=s((e+i)/2),u=a((e-i)/2),d=s((e-i)/2),p=a((i-e)/2),f=s((i-e)/2);switch(n){case"XYX":r.set(o*h,l*u,l*d,o*c);break;case"YZY":r.set(l*d,o*h,l*u,o*c);break;case"ZXZ":r.set(l*u,l*d,o*h,o*c);break;case"XZX":r.set(o*h,l*f,l*p,o*c);break;case"YXY":r.set(l*p,o*h,l*f,o*c);break;case"ZYZ":r.set(l*f,l*p,o*h,o*c);break;default:console.warn("THREE.MathUtils: .setQuaternionFromProperEuler() encountered an unknown order: "+n)}},normalize:lt,denormalize:Si},le=class r{constructor(e=0,t=0){r.prototype.isVector2=!0,this.x=e,this.y=t}get width(){return this.x}set width(e){this.x=e}get height(){return this.y}set height(e){this.y=e}set(e,t){return this.x=e,this.y=t,this}setScalar(e){return this.x=e,this.y=e,this}setX(e){return this.x=e,this}setY(e){return this.y=e,this}setComponent(e,t){switch(e){case 0:this.x=t;break;case 1:this.y=t;break;default:throw new Error("index is out of range: "+e)}return this}getComponent(e){switch(e){case 0:return this.x;case 1:return this.y;default:throw new Error("index is out of range: "+e)}}clone(){return new this.constructor(this.x,this.y)}copy(e){return this.x=e.x,this.y=e.y,this}add(e){return this.x+=e.x,this.y+=e.y,this}addScalar(e){return this.x+=e,this.y+=e,this}addVectors(e,t){return this.x=e.x+t.x,this.y=e.y+t.y,this}addScaledVector(e,t){return this.x+=e.x*t,this.y+=e.y*t,this}sub(e){return this.x-=e.x,this.y-=e.y,this}subScalar(e){return this.x-=e,this.y-=e,this}subVectors(e,t){return this.x=e.x-t.x,this.y=e.y-t.y,this}multiply(e){return this.x*=e.x,this.y*=e.y,this}multiplyScalar(e){return this.x*=e,this.y*=e,this}divide(e){return this.x/=e.x,this.y/=e.y,this}divideScalar(e){return this.multiplyScalar(1/e)}applyMatrix3(e){let t=this.x,i=this.y,n=e.elements;return this.x=n[0]*t+n[3]*i+n[6],this.y=n[1]*t+n[4]*i+n[7],this}min(e){return this.x=Math.min(this.x,e.x),this.y=Math.min(this.y,e.y),this}max(e){return this.x=Math.max(this.x,e.x),this.y=Math.max(this.y,e.y),this}clamp(e,t){return this.x=Math.max(e.x,Math.min(t.x,this.x)),this.y=Math.max(e.y,Math.min(t.y,this.y)),this}clampScalar(e,t){return this.x=Math.max(e,Math.min(t,this.x)),this.y=Math.max(e,Math.min(t,this.y)),this}clampLength(e,t){let i=this.length();return this.divideScalar(i||1).multiplyScalar(Math.max(e,Math.min(t,i)))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this}negate(){return this.x=-this.x,this.y=-this.y,this}dot(e){return this.x*e.x+this.y*e.y}cross(e){return this.x*e.y-this.y*e.x}lengthSq(){return this.x*this.x+this.y*this.y}length(){return Math.sqrt(this.x*this.x+this.y*this.y)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)}normalize(){return this.divideScalar(this.length()||1)}angle(){return Math.atan2(-this.y,-this.x)+Math.PI}angleTo(e){let t=Math.sqrt(this.lengthSq()*e.lengthSq());if(t===0)return Math.PI/2;let i=this.dot(e)/t;return Math.acos(Ut(i,-1,1))}distanceTo(e){return Math.sqrt(this.distanceToSquared(e))}distanceToSquared(e){let t=this.x-e.x,i=this.y-e.y;return t*t+i*i}manhattanDistanceTo(e){return Math.abs(this.x-e.x)+Math.abs(this.y-e.y)}setLength(e){return this.normalize().multiplyScalar(e)}lerp(e,t){return this.x+=(e.x-this.x)*t,this.y+=(e.y-this.y)*t,this}lerpVectors(e,t,i){return this.x=e.x+(t.x-e.x)*i,this.y=e.y+(t.y-e.y)*i,this}equals(e){return e.x===this.x&&e.y===this.y}fromArray(e,t=0){return this.x=e[t],this.y=e[t+1],this}toArray(e=[],t=0){return e[t]=this.x,e[t+1]=this.y,e}fromBufferAttribute(e,t){return this.x=e.getX(t),this.y=e.getY(t),this}rotateAround(e,t){let i=Math.cos(t),n=Math.sin(t),a=this.x-e.x,s=this.y-e.y;return this.x=a*i-s*n+e.x,this.y=a*n+s*i+e.y,this}random(){return this.x=Math.random(),this.y=Math.random(),this}*[Symbol.iterator](){yield this.x,yield this.y}},Xe=class r{constructor(e,t,i,n,a,s,o,l,c){r.prototype.isMatrix3=!0,this.elements=[1,0,0,0,1,0,0,0,1],e!==void 0&&this.set(e,t,i,n,a,s,o,l,c)}set(e,t,i,n,a,s,o,l,c){let h=this.elements;return h[0]=e,h[1]=n,h[2]=o,h[3]=t,h[4]=a,h[5]=l,h[6]=i,h[7]=s,h[8]=c,this}identity(){return this.set(1,0,0,0,1,0,0,0,1),this}copy(e){let t=this.elements,i=e.elements;return t[0]=i[0],t[1]=i[1],t[2]=i[2],t[3]=i[3],t[4]=i[4],t[5]=i[5],t[6]=i[6],t[7]=i[7],t[8]=i[8],this}extractBasis(e,t,i){return e.setFromMatrix3Column(this,0),t.setFromMatrix3Column(this,1),i.setFromMatrix3Column(this,2),this}setFromMatrix4(e){let t=e.elements;return this.set(t[0],t[4],t[8],t[1],t[5],t[9],t[2],t[6],t[10]),this}multiply(e){return this.multiplyMatrices(this,e)}premultiply(e){return this.multiplyMatrices(e,this)}multiplyMatrices(e,t){let i=e.elements,n=t.elements,a=this.elements,s=i[0],o=i[3],l=i[6],c=i[1],h=i[4],u=i[7],d=i[2],p=i[5],f=i[8],x=n[0],m=n[3],v=n[6],g=n[1],b=n[4],_=n[7],w=n[2],T=n[5],P=n[8];return a[0]=s*x+o*g+l*w,a[3]=s*m+o*b+l*T,a[6]=s*v+o*_+l*P,a[1]=c*x+h*g+u*w,a[4]=c*m+h*b+u*T,a[7]=c*v+h*_+u*P,a[2]=d*x+p*g+f*w,a[5]=d*m+p*b+f*T,a[8]=d*v+p*_+f*P,this}multiplyScalar(e){let t=this.elements;return t[0]*=e,t[3]*=e,t[6]*=e,t[1]*=e,t[4]*=e,t[7]*=e,t[2]*=e,t[5]*=e,t[8]*=e,this}determinant(){let e=this.elements,t=e[0],i=e[1],n=e[2],a=e[3],s=e[4],o=e[5],l=e[6],c=e[7],h=e[8];return t*s*h-t*o*c-i*a*h+i*o*l+n*a*c-n*s*l}invert(){let e=this.elements,t=e[0],i=e[1],n=e[2],a=e[3],s=e[4],o=e[5],l=e[6],c=e[7],h=e[8],u=h*s-o*c,d=o*l-h*a,p=c*a-s*l,f=t*u+i*d+n*p;if(f===0)return this.set(0,0,0,0,0,0,0,0,0);let x=1/f;return e[0]=u*x,e[1]=(n*c-h*i)*x,e[2]=(o*i-n*s)*x,e[3]=d*x,e[4]=(h*t-n*l)*x,e[5]=(n*a-o*t)*x,e[6]=p*x,e[7]=(i*l-c*t)*x,e[8]=(s*t-i*a)*x,this}transpose(){let e,t=this.elements;return e=t[1],t[1]=t[3],t[3]=e,e=t[2],t[2]=t[6],t[6]=e,e=t[5],t[5]=t[7],t[7]=e,this}getNormalMatrix(e){return this.setFromMatrix4(e).invert().transpose()}transposeIntoArray(e){let t=this.elements;return e[0]=t[0],e[1]=t[3],e[2]=t[6],e[3]=t[1],e[4]=t[4],e[5]=t[7],e[6]=t[2],e[7]=t[5],e[8]=t[8],this}setUvTransform(e,t,i,n,a,s,o){let l=Math.cos(a),c=Math.sin(a);return this.set(i*l,i*c,-i*(l*s+c*o)+s+e,-n*c,n*l,-n*(-c*s+l*o)+o+t,0,0,1),this}scale(e,t){return this.premultiply(uo.makeScale(e,t)),this}rotate(e){return this.premultiply(uo.makeRotation(-e)),this}translate(e,t){return this.premultiply(uo.makeTranslation(e,t)),this}makeTranslation(e,t){return e.isVector2?this.set(1,0,e.x,0,1,e.y,0,0,1):this.set(1,0,e,0,1,t,0,0,1),this}makeRotation(e){let t=Math.cos(e),i=Math.sin(e);return this.set(t,-i,0,i,t,0,0,0,1),this}makeScale(e,t){return this.set(e,0,0,0,t,0,0,0,1),this}equals(e){let t=this.elements,i=e.elements;for(let n=0;n<9;n++)if(t[n]!==i[n])return!1;return!0}fromArray(e,t=0){for(let i=0;i<9;i++)this.elements[i]=e[i+t];return this}toArray(e=[],t=0){let i=this.elements;return e[t]=i[0],e[t+1]=i[1],e[t+2]=i[2],e[t+3]=i[3],e[t+4]=i[4],e[t+5]=i[5],e[t+6]=i[6],e[t+7]=i[7],e[t+8]=i[8],e}clone(){return new this.constructor().fromArray(this.elements)}},uo=new Xe;function Au(r){for(let e=r.length-1;e>=0;--e)if(r[e]>=65535)return!0;return!1}function ea(r){return document.createElementNS("http://www.w3.org/1999/xhtml",r)}function Wd(){let r=ea("canvas");return r.style.display="block",r}var ah={};function jr(r){r in ah||(ah[r]=!0,console.warn(r))}var nt={enabled:!0,workingColorSpace:wr,spaces:{},convert:function(r,e,t){return this.enabled!==!1&&e!==t&&e&&t&&(this.spaces[e].transfer===ht&&(r.r=Zi(r.r),r.g=Zi(r.g),r.b=Zi(r.b)),this.spaces[e].primaries!==this.spaces[t].primaries&&(r.applyMatrix3(this.spaces[e].toXYZ),r.applyMatrix3(this.spaces[t].fromXYZ)),this.spaces[t].transfer===ht&&(r.r=lr(r.r),r.g=lr(r.g),r.b=lr(r.b))),r},fromWorkingColorSpace:function(r,e){return this.convert(r,this.workingColorSpace,e)},toWorkingColorSpace:function(r,e){return this.convert(r,e,this.workingColorSpace)},getPrimaries:function(r){return this.spaces[r].primaries},getTransfer:function(r){return r===rr?Hs:this.spaces[r].transfer},getLuminanceCoefficients:function(r,e=this.workingColorSpace){return r.fromArray(this.spaces[e].luminanceCoefficients)},define:function(r){Object.assign(this.spaces,r)},_getMatrix:function(r,e,t){return r.copy(this.spaces[e].toXYZ).multiply(this.spaces[t].fromXYZ)},_getDrawingBufferColorSpace:function(r){return this.spaces[r].outputColorSpaceConfig.drawingBufferColorSpace},_getUnpackColorSpace:function(r=this.workingColorSpace){return this.spaces[r].workingColorSpaceConfig.unpackColorSpace}};function Zi(r){return r<.04045?.0773993808*r:Math.pow(.9478672986*r+.0521327014,2.4)}function lr(r){return r<.0031308?12.92*r:1.055*Math.pow(r,.41666)-.055}var sh=[.64,.33,.3,.6,.15,.06],oh=[.2126,.7152,.0722],lh=[.3127,.329],ch=new Xe().set(.4123908,.3575843,.1804808,.212639,.7151687,.0721923,.0193308,.1191948,.9505322),hh=new Xe().set(3.2409699,-1.5373832,-.4986108,-.9692436,1.8759675,.0415551,.0556301,-.203977,1.0569715),Wn;nt.define({[wr]:{primaries:sh,whitePoint:lh,transfer:Hs,toXYZ:ch,fromXYZ:hh,luminanceCoefficients:oh,workingColorSpaceConfig:{unpackColorSpace:Vt},outputColorSpaceConfig:{drawingBufferColorSpace:Vt}},[Vt]:{primaries:sh,whitePoint:lh,transfer:ht,toXYZ:ch,fromXYZ:hh,luminanceCoefficients:oh,outputColorSpaceConfig:{drawingBufferColorSpace:Vt}}});var El=class{static getDataURL(e){if(/^data:/i.test(e.src)||typeof HTMLCanvasElement>"u")return e.src;let t;if(e instanceof HTMLCanvasElement)t=e;else{Wn===void 0&&(Wn=ea("canvas")),Wn.width=e.width,Wn.height=e.height;let i=Wn.getContext("2d");e instanceof ImageData?i.putImageData(e,0,0):i.drawImage(e,0,0,e.width,e.height),t=Wn}return t.width>2048||t.height>2048?(console.warn("THREE.ImageUtils.getDataURL: Image converted to jpg for performance reasons",e),t.toDataURL("image/jpeg",.6)):t.toDataURL("image/png")}static sRGBToLinear(e){if(typeof HTMLImageElement<"u"&&e instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&e instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&e instanceof ImageBitmap){let t=ea("canvas");t.width=e.width,t.height=e.height;let i=t.getContext("2d");i.drawImage(e,0,0,e.width,e.height);let n=i.getImageData(0,0,e.width,e.height),a=n.data;for(let s=0;s<a.length;s++)a[s]=255*Zi(a[s]/255);return i.putImageData(n,0,0),t}if(e.data){let t=e.data.slice(0);for(let i=0;i<t.length;i++)t instanceof Uint8Array||t instanceof Uint8ClampedArray?t[i]=Math.floor(255*Zi(t[i]/255)):t[i]=Zi(t[i]);return{data:t,width:e.width,height:e.height}}return console.warn("THREE.ImageUtils.sRGBToLinear(): Unsupported image type. No color space conversion applied."),e}},jd=0,fs=class{constructor(e=null){this.isSource=!0,Object.defineProperty(this,"id",{value:jd++}),this.uuid=Oi(),this.data=e,this.dataReady=!0,this.version=0}set needsUpdate(e){e===!0&&this.version++}toJSON(e){let t=e===void 0||typeof e=="string";if(!t&&e.images[this.uuid]!==void 0)return e.images[this.uuid];let i={uuid:this.uuid,url:""},n=this.data;if(n!==null){let a;if(Array.isArray(n)){a=[];for(let s=0,o=n.length;s<o;s++)n[s].isDataTexture?a.push(po(n[s].image)):a.push(po(n[s]))}else a=po(n);i.url=a}return t||(e.images[this.uuid]=i),i}};function po(r){return typeof HTMLImageElement<"u"&&r instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&r instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&r instanceof ImageBitmap?El.getDataURL(r):r.data?{data:Array.from(r.data),width:r.width,height:r.height,type:r.data.constructor.name}:(console.warn("THREE.Texture: Unable to serialize Texture."),{})}var Xd=0,ri=class r extends mn{constructor(e=r.DEFAULT_IMAGE,t=r.DEFAULT_MAPPING,i=1001,n=1001,a=1006,s=1008,o=1023,l=1009,c=r.DEFAULT_ANISOTROPY,h=""){super(),this.isTexture=!0,Object.defineProperty(this,"id",{value:Xd++}),this.uuid=Oi(),this.name="",this.source=new fs(e),this.mipmaps=[],this.mapping=t,this.channel=0,this.wrapS=i,this.wrapT=n,this.magFilter=a,this.minFilter=s,this.anisotropy=c,this.format=o,this.internalFormat=null,this.type=l,this.offset=new le(0,0),this.repeat=new le(1,1),this.center=new le(0,0),this.rotation=0,this.matrixAutoUpdate=!0,this.matrix=new Xe,this.generateMipmaps=!0,this.premultiplyAlpha=!1,this.flipY=!0,this.unpackAlignment=4,this.colorSpace=h,this.userData={},this.version=0,this.onUpdate=null,this.isRenderTargetTexture=!1,this.pmremVersion=0}get image(){return this.source.data}set image(e=null){this.source.data=e}updateMatrix(){this.matrix.setUvTransform(this.offset.x,this.offset.y,this.repeat.x,this.repeat.y,this.rotation,this.center.x,this.center.y)}clone(){return new this.constructor().copy(this)}copy(e){return this.name=e.name,this.source=e.source,this.mipmaps=e.mipmaps.slice(0),this.mapping=e.mapping,this.channel=e.channel,this.wrapS=e.wrapS,this.wrapT=e.wrapT,this.magFilter=e.magFilter,this.minFilter=e.minFilter,this.anisotropy=e.anisotropy,this.format=e.format,this.internalFormat=e.internalFormat,this.type=e.type,this.offset.copy(e.offset),this.repeat.copy(e.repeat),this.center.copy(e.center),this.rotation=e.rotation,this.matrixAutoUpdate=e.matrixAutoUpdate,this.matrix.copy(e.matrix),this.generateMipmaps=e.generateMipmaps,this.premultiplyAlpha=e.premultiplyAlpha,this.flipY=e.flipY,this.unpackAlignment=e.unpackAlignment,this.colorSpace=e.colorSpace,this.userData=JSON.parse(JSON.stringify(e.userData)),this.needsUpdate=!0,this}toJSON(e){let t=e===void 0||typeof e=="string";if(!t&&e.textures[this.uuid]!==void 0)return e.textures[this.uuid];let i={metadata:{version:4.6,type:"Texture",generator:"Texture.toJSON"},uuid:this.uuid,name:this.name,image:this.source.toJSON(e).uuid,mapping:this.mapping,channel:this.channel,repeat:[this.repeat.x,this.repeat.y],offset:[this.offset.x,this.offset.y],center:[this.center.x,this.center.y],rotation:this.rotation,wrap:[this.wrapS,this.wrapT],format:this.format,internalFormat:this.internalFormat,type:this.type,colorSpace:this.colorSpace,minFilter:this.minFilter,magFilter:this.magFilter,anisotropy:this.anisotropy,flipY:this.flipY,generateMipmaps:this.generateMipmaps,premultiplyAlpha:this.premultiplyAlpha,unpackAlignment:this.unpackAlignment};return Object.keys(this.userData).length>0&&(i.userData=this.userData),t||(e.textures[this.uuid]=i),i}dispose(){this.dispatchEvent({type:"dispose"})}transformUv(e){if(this.mapping!==vu)return e;if(e.applyMatrix3(this.matrix),e.x<0||e.x>1)switch(this.wrapS){case kn:e.x=e.x-Math.floor(e.x);break;case Zr:e.x=e.x<0?0:1;break;case Jo:Math.abs(Math.floor(e.x)%2)===1?e.x=Math.ceil(e.x)-e.x:e.x=e.x-Math.floor(e.x)}if(e.y<0||e.y>1)switch(this.wrapT){case kn:e.y=e.y-Math.floor(e.y);break;case Zr:e.y=e.y<0?0:1;break;case Jo:Math.abs(Math.floor(e.y)%2)===1?e.y=Math.ceil(e.y)-e.y:e.y=e.y-Math.floor(e.y)}return this.flipY&&(e.y=1-e.y),e}set needsUpdate(e){e===!0&&(this.version++,this.source.needsUpdate=!0)}set needsPMREMUpdate(e){e===!0&&this.pmremVersion++}};ri.DEFAULT_IMAGE=null,ri.DEFAULT_MAPPING=vu,ri.DEFAULT_ANISOTROPY=1;var st=class r{constructor(e=0,t=0,i=0,n=1){r.prototype.isVector4=!0,this.x=e,this.y=t,this.z=i,this.w=n}get width(){return this.z}set width(e){this.z=e}get height(){return this.w}set height(e){this.w=e}set(e,t,i,n){return this.x=e,this.y=t,this.z=i,this.w=n,this}setScalar(e){return this.x=e,this.y=e,this.z=e,this.w=e,this}setX(e){return this.x=e,this}setY(e){return this.y=e,this}setZ(e){return this.z=e,this}setW(e){return this.w=e,this}setComponent(e,t){switch(e){case 0:this.x=t;break;case 1:this.y=t;break;case 2:this.z=t;break;case 3:this.w=t;break;default:throw new Error("index is out of range: "+e)}return this}getComponent(e){switch(e){case 0:return this.x;case 1:return this.y;case 2:return this.z;case 3:return this.w;default:throw new Error("index is out of range: "+e)}}clone(){return new this.constructor(this.x,this.y,this.z,this.w)}copy(e){return this.x=e.x,this.y=e.y,this.z=e.z,this.w=e.w!==void 0?e.w:1,this}add(e){return this.x+=e.x,this.y+=e.y,this.z+=e.z,this.w+=e.w,this}addScalar(e){return this.x+=e,this.y+=e,this.z+=e,this.w+=e,this}addVectors(e,t){return this.x=e.x+t.x,this.y=e.y+t.y,this.z=e.z+t.z,this.w=e.w+t.w,this}addScaledVector(e,t){return this.x+=e.x*t,this.y+=e.y*t,this.z+=e.z*t,this.w+=e.w*t,this}sub(e){return this.x-=e.x,this.y-=e.y,this.z-=e.z,this.w-=e.w,this}subScalar(e){return this.x-=e,this.y-=e,this.z-=e,this.w-=e,this}subVectors(e,t){return this.x=e.x-t.x,this.y=e.y-t.y,this.z=e.z-t.z,this.w=e.w-t.w,this}multiply(e){return this.x*=e.x,this.y*=e.y,this.z*=e.z,this.w*=e.w,this}multiplyScalar(e){return this.x*=e,this.y*=e,this.z*=e,this.w*=e,this}applyMatrix4(e){let t=this.x,i=this.y,n=this.z,a=this.w,s=e.elements;return this.x=s[0]*t+s[4]*i+s[8]*n+s[12]*a,this.y=s[1]*t+s[5]*i+s[9]*n+s[13]*a,this.z=s[2]*t+s[6]*i+s[10]*n+s[14]*a,this.w=s[3]*t+s[7]*i+s[11]*n+s[15]*a,this}divide(e){return this.x/=e.x,this.y/=e.y,this.z/=e.z,this.w/=e.w,this}divideScalar(e){return this.multiplyScalar(1/e)}setAxisAngleFromQuaternion(e){this.w=2*Math.acos(e.w);let t=Math.sqrt(1-e.w*e.w);return t<1e-4?(this.x=1,this.y=0,this.z=0):(this.x=e.x/t,this.y=e.y/t,this.z=e.z/t),this}setAxisAngleFromRotationMatrix(e){let t,i,n,a,l=e.elements,c=l[0],h=l[4],u=l[8],d=l[1],p=l[5],f=l[9],x=l[2],m=l[6],v=l[10];if(Math.abs(h-d)<.01&&Math.abs(u-x)<.01&&Math.abs(f-m)<.01){if(Math.abs(h+d)<.1&&Math.abs(u+x)<.1&&Math.abs(f+m)<.1&&Math.abs(c+p+v-3)<.1)return this.set(1,0,0,0),this;t=Math.PI;let b=(c+1)/2,_=(p+1)/2,w=(v+1)/2,T=(h+d)/4,P=(u+x)/4,D=(f+m)/4;return b>_&&b>w?b<.01?(i=0,n=.707106781,a=.707106781):(i=Math.sqrt(b),n=T/i,a=P/i):_>w?_<.01?(i=.707106781,n=0,a=.707106781):(n=Math.sqrt(_),i=T/n,a=D/n):w<.01?(i=.707106781,n=.707106781,a=0):(a=Math.sqrt(w),i=P/a,n=D/a),this.set(i,n,a,t),this}let g=Math.sqrt((m-f)*(m-f)+(u-x)*(u-x)+(d-h)*(d-h));return Math.abs(g)<.001&&(g=1),this.x=(m-f)/g,this.y=(u-x)/g,this.z=(d-h)/g,this.w=Math.acos((c+p+v-1)/2),this}setFromMatrixPosition(e){let t=e.elements;return this.x=t[12],this.y=t[13],this.z=t[14],this.w=t[15],this}min(e){return this.x=Math.min(this.x,e.x),this.y=Math.min(this.y,e.y),this.z=Math.min(this.z,e.z),this.w=Math.min(this.w,e.w),this}max(e){return this.x=Math.max(this.x,e.x),this.y=Math.max(this.y,e.y),this.z=Math.max(this.z,e.z),this.w=Math.max(this.w,e.w),this}clamp(e,t){return this.x=Math.max(e.x,Math.min(t.x,this.x)),this.y=Math.max(e.y,Math.min(t.y,this.y)),this.z=Math.max(e.z,Math.min(t.z,this.z)),this.w=Math.max(e.w,Math.min(t.w,this.w)),this}clampScalar(e,t){return this.x=Math.max(e,Math.min(t,this.x)),this.y=Math.max(e,Math.min(t,this.y)),this.z=Math.max(e,Math.min(t,this.z)),this.w=Math.max(e,Math.min(t,this.w)),this}clampLength(e,t){let i=this.length();return this.divideScalar(i||1).multiplyScalar(Math.max(e,Math.min(t,i)))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this.z=Math.floor(this.z),this.w=Math.floor(this.w),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this.z=Math.ceil(this.z),this.w=Math.ceil(this.w),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this.z=Math.round(this.z),this.w=Math.round(this.w),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this.z=Math.trunc(this.z),this.w=Math.trunc(this.w),this}negate(){return this.x=-this.x,this.y=-this.y,this.z=-this.z,this.w=-this.w,this}dot(e){return this.x*e.x+this.y*e.y+this.z*e.z+this.w*e.w}lengthSq(){return this.x*this.x+this.y*this.y+this.z*this.z+this.w*this.w}length(){return Math.sqrt(this.x*this.x+this.y*this.y+this.z*this.z+this.w*this.w)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)+Math.abs(this.z)+Math.abs(this.w)}normalize(){return this.divideScalar(this.length()||1)}setLength(e){return this.normalize().multiplyScalar(e)}lerp(e,t){return this.x+=(e.x-this.x)*t,this.y+=(e.y-this.y)*t,this.z+=(e.z-this.z)*t,this.w+=(e.w-this.w)*t,this}lerpVectors(e,t,i){return this.x=e.x+(t.x-e.x)*i,this.y=e.y+(t.y-e.y)*i,this.z=e.z+(t.z-e.z)*i,this.w=e.w+(t.w-e.w)*i,this}equals(e){return e.x===this.x&&e.y===this.y&&e.z===this.z&&e.w===this.w}fromArray(e,t=0){return this.x=e[t],this.y=e[t+1],this.z=e[t+2],this.w=e[t+3],this}toArray(e=[],t=0){return e[t]=this.x,e[t+1]=this.y,e[t+2]=this.z,e[t+3]=this.w,e}fromBufferAttribute(e,t){return this.x=e.getX(t),this.y=e.getY(t),this.z=e.getZ(t),this.w=e.getW(t),this}random(){return this.x=Math.random(),this.y=Math.random(),this.z=Math.random(),this.w=Math.random(),this}*[Symbol.iterator](){yield this.x,yield this.y,yield this.z,yield this.w}},Al=class extends mn{constructor(e=1,t=1,i={}){super(),this.isRenderTarget=!0,this.width=e,this.height=t,this.depth=1,this.scissor=new st(0,0,e,t),this.scissorTest=!1,this.viewport=new st(0,0,e,t);let n={width:e,height:t,depth:1};i=Object.assign({generateMipmaps:!1,internalFormat:null,minFilter:wi,depthBuffer:!0,stencilBuffer:!1,resolveDepthBuffer:!0,resolveStencilBuffer:!0,depthTexture:null,samples:0,count:1},i);let a=new ri(n,i.mapping,i.wrapS,i.wrapT,i.magFilter,i.minFilter,i.format,i.type,i.anisotropy,i.colorSpace);a.flipY=!1,a.generateMipmaps=i.generateMipmaps,a.internalFormat=i.internalFormat,this.textures=[];let s=i.count;for(let o=0;o<s;o++)this.textures[o]=a.clone(),this.textures[o].isRenderTargetTexture=!0;this.depthBuffer=i.depthBuffer,this.stencilBuffer=i.stencilBuffer,this.resolveDepthBuffer=i.resolveDepthBuffer,this.resolveStencilBuffer=i.resolveStencilBuffer,this.depthTexture=i.depthTexture,this.samples=i.samples}get texture(){return this.textures[0]}set texture(e){this.textures[0]=e}setSize(e,t,i=1){if(this.width!==e||this.height!==t||this.depth!==i){this.width=e,this.height=t,this.depth=i;for(let n=0,a=this.textures.length;n<a;n++)this.textures[n].image.width=e,this.textures[n].image.height=t,this.textures[n].image.depth=i;this.dispose()}this.viewport.set(0,0,e,t),this.scissor.set(0,0,e,t)}clone(){return new this.constructor().copy(this)}copy(e){this.width=e.width,this.height=e.height,this.depth=e.depth,this.scissor.copy(e.scissor),this.scissorTest=e.scissorTest,this.viewport.copy(e.viewport),this.textures.length=0;for(let i=0,n=e.textures.length;i<n;i++)this.textures[i]=e.textures[i].clone(),this.textures[i].isRenderTargetTexture=!0;let t=Object.assign({},e.texture.image);return this.texture.source=new fs(t),this.depthBuffer=e.depthBuffer,this.stencilBuffer=e.stencilBuffer,this.resolveDepthBuffer=e.resolveDepthBuffer,this.resolveStencilBuffer=e.resolveStencilBuffer,e.depthTexture!==null&&(this.depthTexture=e.depthTexture.clone()),this.samples=e.samples,this}dispose(){this.dispatchEvent({type:"dispose"})}},Ai=class extends Al{constructor(e=1,t=1,i={}){super(e,t,i),this.isWebGLRenderTarget=!0}},ms=class extends ri{constructor(e=null,t=1,i=1,n=1){super(null),this.isDataArrayTexture=!0,this.image={data:e,width:t,height:i,depth:n},this.magFilter=Ti,this.minFilter=Ti,this.wrapR=Zr,this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1,this.layerUpdates=new Set}addLayerUpdate(e){this.layerUpdates.add(e)}clearLayerUpdates(){this.layerUpdates.clear()}};var Rl=class extends ri{constructor(e=null,t=1,i=1,n=1){super(null),this.isData3DTexture=!0,this.image={data:e,width:t,height:i,depth:n},this.magFilter=Ti,this.minFilter=Ti,this.wrapR=Zr,this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1}};var oi=class{constructor(e=0,t=0,i=0,n=1){this.isQuaternion=!0,this._x=e,this._y=t,this._z=i,this._w=n}static slerpFlat(e,t,i,n,a,s,o){let l=i[n+0],c=i[n+1],h=i[n+2],u=i[n+3],d=a[s+0],p=a[s+1],f=a[s+2],x=a[s+3];if(o===0)return e[t+0]=l,e[t+1]=c,e[t+2]=h,void(e[t+3]=u);if(o===1)return e[t+0]=d,e[t+1]=p,e[t+2]=f,void(e[t+3]=x);if(u!==x||l!==d||c!==p||h!==f){let m=1-o,v=l*d+c*p+h*f+u*x,g=v>=0?1:-1,b=1-v*v;if(b>Number.EPSILON){let w=Math.sqrt(b),T=Math.atan2(w,v*g);m=Math.sin(m*T)/w,o=Math.sin(o*T)/w}let _=o*g;if(l=l*m+d*_,c=c*m+p*_,h=h*m+f*_,u=u*m+x*_,m===1-o){let w=1/Math.sqrt(l*l+c*c+h*h+u*u);l*=w,c*=w,h*=w,u*=w}}e[t]=l,e[t+1]=c,e[t+2]=h,e[t+3]=u}static multiplyQuaternionsFlat(e,t,i,n,a,s){let o=i[n],l=i[n+1],c=i[n+2],h=i[n+3],u=a[s],d=a[s+1],p=a[s+2],f=a[s+3];return e[t]=o*f+h*u+l*p-c*d,e[t+1]=l*f+h*d+c*u-o*p,e[t+2]=c*f+h*p+o*d-l*u,e[t+3]=h*f-o*u-l*d-c*p,e}get x(){return this._x}set x(e){this._x=e,this._onChangeCallback()}get y(){return this._y}set y(e){this._y=e,this._onChangeCallback()}get z(){return this._z}set z(e){this._z=e,this._onChangeCallback()}get w(){return this._w}set w(e){this._w=e,this._onChangeCallback()}set(e,t,i,n){return this._x=e,this._y=t,this._z=i,this._w=n,this._onChangeCallback(),this}clone(){return new this.constructor(this._x,this._y,this._z,this._w)}copy(e){return this._x=e.x,this._y=e.y,this._z=e.z,this._w=e.w,this._onChangeCallback(),this}setFromEuler(e,t=!0){let i=e._x,n=e._y,a=e._z,s=e._order,o=Math.cos,l=Math.sin,c=o(i/2),h=o(n/2),u=o(a/2),d=l(i/2),p=l(n/2),f=l(a/2);switch(s){case"XYZ":this._x=d*h*u+c*p*f,this._y=c*p*u-d*h*f,this._z=c*h*f+d*p*u,this._w=c*h*u-d*p*f;break;case"YXZ":this._x=d*h*u+c*p*f,this._y=c*p*u-d*h*f,this._z=c*h*f-d*p*u,this._w=c*h*u+d*p*f;break;case"ZXY":this._x=d*h*u-c*p*f,this._y=c*p*u+d*h*f,this._z=c*h*f+d*p*u,this._w=c*h*u-d*p*f;break;case"ZYX":this._x=d*h*u-c*p*f,this._y=c*p*u+d*h*f,this._z=c*h*f-d*p*u,this._w=c*h*u+d*p*f;break;case"YZX":this._x=d*h*u+c*p*f,this._y=c*p*u+d*h*f,this._z=c*h*f-d*p*u,this._w=c*h*u-d*p*f;break;case"XZY":this._x=d*h*u-c*p*f,this._y=c*p*u-d*h*f,this._z=c*h*f+d*p*u,this._w=c*h*u+d*p*f;break;default:console.warn("THREE.Quaternion: .setFromEuler() encountered an unknown order: "+s)}return t===!0&&this._onChangeCallback(),this}setFromAxisAngle(e,t){let i=t/2,n=Math.sin(i);return this._x=e.x*n,this._y=e.y*n,this._z=e.z*n,this._w=Math.cos(i),this._onChangeCallback(),this}setFromRotationMatrix(e){let t=e.elements,i=t[0],n=t[4],a=t[8],s=t[1],o=t[5],l=t[9],c=t[2],h=t[6],u=t[10],d=i+o+u;if(d>0){let p=.5/Math.sqrt(d+1);this._w=.25/p,this._x=(h-l)*p,this._y=(a-c)*p,this._z=(s-n)*p}else if(i>o&&i>u){let p=2*Math.sqrt(1+i-o-u);this._w=(h-l)/p,this._x=.25*p,this._y=(n+s)/p,this._z=(a+c)/p}else if(o>u){let p=2*Math.sqrt(1+o-i-u);this._w=(a-c)/p,this._x=(n+s)/p,this._y=.25*p,this._z=(l+h)/p}else{let p=2*Math.sqrt(1+u-i-o);this._w=(s-n)/p,this._x=(a+c)/p,this._y=(l+h)/p,this._z=.25*p}return this._onChangeCallback(),this}setFromUnitVectors(e,t){let i=e.dot(t)+1;return i<Number.EPSILON?(i=0,Math.abs(e.x)>Math.abs(e.z)?(this._x=-e.y,this._y=e.x,this._z=0,this._w=i):(this._x=0,this._y=-e.z,this._z=e.y,this._w=i)):(this._x=e.y*t.z-e.z*t.y,this._y=e.z*t.x-e.x*t.z,this._z=e.x*t.y-e.y*t.x,this._w=i),this.normalize()}angleTo(e){return 2*Math.acos(Math.abs(Ut(this.dot(e),-1,1)))}rotateTowards(e,t){let i=this.angleTo(e);if(i===0)return this;let n=Math.min(1,t/i);return this.slerp(e,n),this}identity(){return this.set(0,0,0,1)}invert(){return this.conjugate()}conjugate(){return this._x*=-1,this._y*=-1,this._z*=-1,this._onChangeCallback(),this}dot(e){return this._x*e._x+this._y*e._y+this._z*e._z+this._w*e._w}lengthSq(){return this._x*this._x+this._y*this._y+this._z*this._z+this._w*this._w}length(){return Math.sqrt(this._x*this._x+this._y*this._y+this._z*this._z+this._w*this._w)}normalize(){let e=this.length();return e===0?(this._x=0,this._y=0,this._z=0,this._w=1):(e=1/e,this._x=this._x*e,this._y=this._y*e,this._z=this._z*e,this._w=this._w*e),this._onChangeCallback(),this}multiply(e){return this.multiplyQuaternions(this,e)}premultiply(e){return this.multiplyQuaternions(e,this)}multiplyQuaternions(e,t){let i=e._x,n=e._y,a=e._z,s=e._w,o=t._x,l=t._y,c=t._z,h=t._w;return this._x=i*h+s*o+n*c-a*l,this._y=n*h+s*l+a*o-i*c,this._z=a*h+s*c+i*l-n*o,this._w=s*h-i*o-n*l-a*c,this._onChangeCallback(),this}slerp(e,t){if(t===0)return this;if(t===1)return this.copy(e);let i=this._x,n=this._y,a=this._z,s=this._w,o=s*e._w+i*e._x+n*e._y+a*e._z;if(o<0?(this._w=-e._w,this._x=-e._x,this._y=-e._y,this._z=-e._z,o=-o):this.copy(e),o>=1)return this._w=s,this._x=i,this._y=n,this._z=a,this;let l=1-o*o;if(l<=Number.EPSILON){let p=1-t;return this._w=p*s+t*this._w,this._x=p*i+t*this._x,this._y=p*n+t*this._y,this._z=p*a+t*this._z,this.normalize(),this}let c=Math.sqrt(l),h=Math.atan2(c,o),u=Math.sin((1-t)*h)/c,d=Math.sin(t*h)/c;return this._w=s*u+this._w*d,this._x=i*u+this._x*d,this._y=n*u+this._y*d,this._z=a*u+this._z*d,this._onChangeCallback(),this}slerpQuaternions(e,t,i){return this.copy(e).slerp(t,i)}random(){let e=2*Math.PI*Math.random(),t=2*Math.PI*Math.random(),i=Math.random(),n=Math.sqrt(1-i),a=Math.sqrt(i);return this.set(n*Math.sin(e),n*Math.cos(e),a*Math.sin(t),a*Math.cos(t))}equals(e){return e._x===this._x&&e._y===this._y&&e._z===this._z&&e._w===this._w}fromArray(e,t=0){return this._x=e[t],this._y=e[t+1],this._z=e[t+2],this._w=e[t+3],this._onChangeCallback(),this}toArray(e=[],t=0){return e[t]=this._x,e[t+1]=this._y,e[t+2]=this._z,e[t+3]=this._w,e}fromBufferAttribute(e,t){return this._x=e.getX(t),this._y=e.getY(t),this._z=e.getZ(t),this._w=e.getW(t),this._onChangeCallback(),this}toJSON(){return this.toArray()}_onChange(e){return this._onChangeCallback=e,this}_onChangeCallback(){}*[Symbol.iterator](){yield this._x,yield this._y,yield this._z,yield this._w}},E=class r{constructor(e=0,t=0,i=0){r.prototype.isVector3=!0,this.x=e,this.y=t,this.z=i}set(e,t,i){return i===void 0&&(i=this.z),this.x=e,this.y=t,this.z=i,this}setScalar(e){return this.x=e,this.y=e,this.z=e,this}setX(e){return this.x=e,this}setY(e){return this.y=e,this}setZ(e){return this.z=e,this}setComponent(e,t){switch(e){case 0:this.x=t;break;case 1:this.y=t;break;case 2:this.z=t;break;default:throw new Error("index is out of range: "+e)}return this}getComponent(e){switch(e){case 0:return this.x;case 1:return this.y;case 2:return this.z;default:throw new Error("index is out of range: "+e)}}clone(){return new this.constructor(this.x,this.y,this.z)}copy(e){return this.x=e.x,this.y=e.y,this.z=e.z,this}add(e){return this.x+=e.x,this.y+=e.y,this.z+=e.z,this}addScalar(e){return this.x+=e,this.y+=e,this.z+=e,this}addVectors(e,t){return this.x=e.x+t.x,this.y=e.y+t.y,this.z=e.z+t.z,this}addScaledVector(e,t){return this.x+=e.x*t,this.y+=e.y*t,this.z+=e.z*t,this}sub(e){return this.x-=e.x,this.y-=e.y,this.z-=e.z,this}subScalar(e){return this.x-=e,this.y-=e,this.z-=e,this}subVectors(e,t){return this.x=e.x-t.x,this.y=e.y-t.y,this.z=e.z-t.z,this}multiply(e){return this.x*=e.x,this.y*=e.y,this.z*=e.z,this}multiplyScalar(e){return this.x*=e,this.y*=e,this.z*=e,this}multiplyVectors(e,t){return this.x=e.x*t.x,this.y=e.y*t.y,this.z=e.z*t.z,this}applyEuler(e){return this.applyQuaternion(uh.setFromEuler(e))}applyAxisAngle(e,t){return this.applyQuaternion(uh.setFromAxisAngle(e,t))}applyMatrix3(e){let t=this.x,i=this.y,n=this.z,a=e.elements;return this.x=a[0]*t+a[3]*i+a[6]*n,this.y=a[1]*t+a[4]*i+a[7]*n,this.z=a[2]*t+a[5]*i+a[8]*n,this}applyNormalMatrix(e){return this.applyMatrix3(e).normalize()}applyMatrix4(e){let t=this.x,i=this.y,n=this.z,a=e.elements,s=1/(a[3]*t+a[7]*i+a[11]*n+a[15]);return this.x=(a[0]*t+a[4]*i+a[8]*n+a[12])*s,this.y=(a[1]*t+a[5]*i+a[9]*n+a[13])*s,this.z=(a[2]*t+a[6]*i+a[10]*n+a[14])*s,this}applyQuaternion(e){let t=this.x,i=this.y,n=this.z,a=e.x,s=e.y,o=e.z,l=e.w,c=2*(s*n-o*i),h=2*(o*t-a*n),u=2*(a*i-s*t);return this.x=t+l*c+s*u-o*h,this.y=i+l*h+o*c-a*u,this.z=n+l*u+a*h-s*c,this}project(e){return this.applyMatrix4(e.matrixWorldInverse).applyMatrix4(e.projectionMatrix)}unproject(e){return this.applyMatrix4(e.projectionMatrixInverse).applyMatrix4(e.matrixWorld)}transformDirection(e){let t=this.x,i=this.y,n=this.z,a=e.elements;return this.x=a[0]*t+a[4]*i+a[8]*n,this.y=a[1]*t+a[5]*i+a[9]*n,this.z=a[2]*t+a[6]*i+a[10]*n,this.normalize()}divide(e){return this.x/=e.x,this.y/=e.y,this.z/=e.z,this}divideScalar(e){return this.multiplyScalar(1/e)}min(e){return this.x=Math.min(this.x,e.x),this.y=Math.min(this.y,e.y),this.z=Math.min(this.z,e.z),this}max(e){return this.x=Math.max(this.x,e.x),this.y=Math.max(this.y,e.y),this.z=Math.max(this.z,e.z),this}clamp(e,t){return this.x=Math.max(e.x,Math.min(t.x,this.x)),this.y=Math.max(e.y,Math.min(t.y,this.y)),this.z=Math.max(e.z,Math.min(t.z,this.z)),this}clampScalar(e,t){return this.x=Math.max(e,Math.min(t,this.x)),this.y=Math.max(e,Math.min(t,this.y)),this.z=Math.max(e,Math.min(t,this.z)),this}clampLength(e,t){let i=this.length();return this.divideScalar(i||1).multiplyScalar(Math.max(e,Math.min(t,i)))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this.z=Math.floor(this.z),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this.z=Math.ceil(this.z),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this.z=Math.round(this.z),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this.z=Math.trunc(this.z),this}negate(){return this.x=-this.x,this.y=-this.y,this.z=-this.z,this}dot(e){return this.x*e.x+this.y*e.y+this.z*e.z}lengthSq(){return this.x*this.x+this.y*this.y+this.z*this.z}length(){return Math.sqrt(this.x*this.x+this.y*this.y+this.z*this.z)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)+Math.abs(this.z)}normalize(){return this.divideScalar(this.length()||1)}setLength(e){return this.normalize().multiplyScalar(e)}lerp(e,t){return this.x+=(e.x-this.x)*t,this.y+=(e.y-this.y)*t,this.z+=(e.z-this.z)*t,this}lerpVectors(e,t,i){return this.x=e.x+(t.x-e.x)*i,this.y=e.y+(t.y-e.y)*i,this.z=e.z+(t.z-e.z)*i,this}cross(e){return this.crossVectors(this,e)}crossVectors(e,t){let i=e.x,n=e.y,a=e.z,s=t.x,o=t.y,l=t.z;return this.x=n*l-a*o,this.y=a*s-i*l,this.z=i*o-n*s,this}projectOnVector(e){let t=e.lengthSq();if(t===0)return this.set(0,0,0);let i=e.dot(this)/t;return this.copy(e).multiplyScalar(i)}projectOnPlane(e){return fo.copy(this).projectOnVector(e),this.sub(fo)}reflect(e){return this.sub(fo.copy(e).multiplyScalar(2*this.dot(e)))}angleTo(e){let t=Math.sqrt(this.lengthSq()*e.lengthSq());if(t===0)return Math.PI/2;let i=this.dot(e)/t;return Math.acos(Ut(i,-1,1))}distanceTo(e){return Math.sqrt(this.distanceToSquared(e))}distanceToSquared(e){let t=this.x-e.x,i=this.y-e.y,n=this.z-e.z;return t*t+i*i+n*n}manhattanDistanceTo(e){return Math.abs(this.x-e.x)+Math.abs(this.y-e.y)+Math.abs(this.z-e.z)}setFromSpherical(e){return this.setFromSphericalCoords(e.radius,e.phi,e.theta)}setFromSphericalCoords(e,t,i){let n=Math.sin(t)*e;return this.x=n*Math.sin(i),this.y=Math.cos(t)*e,this.z=n*Math.cos(i),this}setFromCylindrical(e){return this.setFromCylindricalCoords(e.radius,e.theta,e.y)}setFromCylindricalCoords(e,t,i){return this.x=e*Math.sin(t),this.y=i,this.z=e*Math.cos(t),this}setFromMatrixPosition(e){let t=e.elements;return this.x=t[12],this.y=t[13],this.z=t[14],this}setFromMatrixScale(e){let t=this.setFromMatrixColumn(e,0).length(),i=this.setFromMatrixColumn(e,1).length(),n=this.setFromMatrixColumn(e,2).length();return this.x=t,this.y=i,this.z=n,this}setFromMatrixColumn(e,t){return this.fromArray(e.elements,4*t)}setFromMatrix3Column(e,t){return this.fromArray(e.elements,3*t)}setFromEuler(e){return this.x=e._x,this.y=e._y,this.z=e._z,this}setFromColor(e){return this.x=e.r,this.y=e.g,this.z=e.b,this}equals(e){return e.x===this.x&&e.y===this.y&&e.z===this.z}fromArray(e,t=0){return this.x=e[t],this.y=e[t+1],this.z=e[t+2],this}toArray(e=[],t=0){return e[t]=this.x,e[t+1]=this.y,e[t+2]=this.z,e}fromBufferAttribute(e,t){return this.x=e.getX(t),this.y=e.getY(t),this.z=e.getZ(t),this}random(){return this.x=Math.random(),this.y=Math.random(),this.z=Math.random(),this}randomDirection(){let e=Math.random()*Math.PI*2,t=2*Math.random()-1,i=Math.sqrt(1-t*t);return this.x=i*Math.cos(e),this.y=t,this.z=i*Math.sin(e),this}*[Symbol.iterator](){yield this.x,yield this.y,yield this.z}},fo=new E,uh=new oi,Ri=class{constructor(e=new E(1/0,1/0,1/0),t=new E(-1/0,-1/0,-1/0)){this.isBox3=!0,this.min=e,this.max=t}set(e,t){return this.min.copy(e),this.max.copy(t),this}setFromArray(e){this.makeEmpty();for(let t=0,i=e.length;t<i;t+=3)this.expandByPoint(_i.fromArray(e,t));return this}setFromBufferAttribute(e){this.makeEmpty();for(let t=0,i=e.count;t<i;t++)this.expandByPoint(_i.fromBufferAttribute(e,t));return this}setFromPoints(e){this.makeEmpty();for(let t=0,i=e.length;t<i;t++)this.expandByPoint(e[t]);return this}setFromCenterAndSize(e,t){let i=_i.copy(t).multiplyScalar(.5);return this.min.copy(e).sub(i),this.max.copy(e).add(i),this}setFromObject(e,t=!1){return this.makeEmpty(),this.expandByObject(e,t)}clone(){return new this.constructor().copy(this)}copy(e){return this.min.copy(e.min),this.max.copy(e.max),this}makeEmpty(){return this.min.x=this.min.y=this.min.z=1/0,this.max.x=this.max.y=this.max.z=-1/0,this}isEmpty(){return this.max.x<this.min.x||this.max.y<this.min.y||this.max.z<this.min.z}getCenter(e){return this.isEmpty()?e.set(0,0,0):e.addVectors(this.min,this.max).multiplyScalar(.5)}getSize(e){return this.isEmpty()?e.set(0,0,0):e.subVectors(this.max,this.min)}expandByPoint(e){return this.min.min(e),this.max.max(e),this}expandByVector(e){return this.min.sub(e),this.max.add(e),this}expandByScalar(e){return this.min.addScalar(-e),this.max.addScalar(e),this}expandByObject(e,t=!1){e.updateWorldMatrix(!1,!1);let i=e.geometry;if(i!==void 0){let a=i.getAttribute("position");if(t===!0&&a!==void 0&&e.isInstancedMesh!==!0)for(let s=0,o=a.count;s<o;s++)e.isMesh===!0?e.getVertexPosition(s,_i):_i.fromBufferAttribute(a,s),_i.applyMatrix4(e.matrixWorld),this.expandByPoint(_i);else e.boundingBox!==void 0?(e.boundingBox===null&&e.computeBoundingBox(),Ca.copy(e.boundingBox)):(i.boundingBox===null&&i.computeBoundingBox(),Ca.copy(i.boundingBox)),Ca.applyMatrix4(e.matrixWorld),this.union(Ca)}let n=e.children;for(let a=0,s=n.length;a<s;a++)this.expandByObject(n[a],t);return this}containsPoint(e){return e.x>=this.min.x&&e.x<=this.max.x&&e.y>=this.min.y&&e.y<=this.max.y&&e.z>=this.min.z&&e.z<=this.max.z}containsBox(e){return this.min.x<=e.min.x&&e.max.x<=this.max.x&&this.min.y<=e.min.y&&e.max.y<=this.max.y&&this.min.z<=e.min.z&&e.max.z<=this.max.z}getParameter(e,t){return t.set((e.x-this.min.x)/(this.max.x-this.min.x),(e.y-this.min.y)/(this.max.y-this.min.y),(e.z-this.min.z)/(this.max.z-this.min.z))}intersectsBox(e){return e.max.x>=this.min.x&&e.min.x<=this.max.x&&e.max.y>=this.min.y&&e.min.y<=this.max.y&&e.max.z>=this.min.z&&e.min.z<=this.max.z}intersectsSphere(e){return this.clampPoint(e.center,_i),_i.distanceToSquared(e.center)<=e.radius*e.radius}intersectsPlane(e){let t,i;return e.normal.x>0?(t=e.normal.x*this.min.x,i=e.normal.x*this.max.x):(t=e.normal.x*this.max.x,i=e.normal.x*this.min.x),e.normal.y>0?(t+=e.normal.y*this.min.y,i+=e.normal.y*this.max.y):(t+=e.normal.y*this.max.y,i+=e.normal.y*this.min.y),e.normal.z>0?(t+=e.normal.z*this.min.z,i+=e.normal.z*this.max.z):(t+=e.normal.z*this.max.z,i+=e.normal.z*this.min.z),t<=-e.constant&&i>=-e.constant}intersectsTriangle(e){if(this.isEmpty())return!1;this.getCenter(Nr),Pa.subVectors(this.max,Nr),jn.subVectors(e.a,Nr),Xn.subVectors(e.b,Nr),Kn.subVectors(e.c,Nr),sn.subVectors(Xn,jn),on.subVectors(Kn,Xn),Tn.subVectors(jn,Kn);let t=[0,-sn.z,sn.y,0,-on.z,on.y,0,-Tn.z,Tn.y,sn.z,0,-sn.x,on.z,0,-on.x,Tn.z,0,-Tn.x,-sn.y,sn.x,0,-on.y,on.x,0,-Tn.y,Tn.x,0];return!!mo(t,jn,Xn,Kn,Pa)&&(t=[1,0,0,0,1,0,0,0,1],!!mo(t,jn,Xn,Kn,Pa)&&(La.crossVectors(sn,on),t=[La.x,La.y,La.z],mo(t,jn,Xn,Kn,Pa)))}clampPoint(e,t){return t.copy(e).clamp(this.min,this.max)}distanceToPoint(e){return this.clampPoint(e,_i).distanceTo(e)}getBoundingSphere(e){return this.isEmpty()?e.makeEmpty():(this.getCenter(e.center),e.radius=.5*this.getSize(_i).length()),e}intersect(e){return this.min.max(e.min),this.max.min(e.max),this.isEmpty()&&this.makeEmpty(),this}union(e){return this.min.min(e.min),this.max.max(e.max),this}applyMatrix4(e){return this.isEmpty()||(qi[0].set(this.min.x,this.min.y,this.min.z).applyMatrix4(e),qi[1].set(this.min.x,this.min.y,this.max.z).applyMatrix4(e),qi[2].set(this.min.x,this.max.y,this.min.z).applyMatrix4(e),qi[3].set(this.min.x,this.max.y,this.max.z).applyMatrix4(e),qi[4].set(this.max.x,this.min.y,this.min.z).applyMatrix4(e),qi[5].set(this.max.x,this.min.y,this.max.z).applyMatrix4(e),qi[6].set(this.max.x,this.max.y,this.min.z).applyMatrix4(e),qi[7].set(this.max.x,this.max.y,this.max.z).applyMatrix4(e),this.setFromPoints(qi)),this}translate(e){return this.min.add(e),this.max.add(e),this}equals(e){return e.min.equals(this.min)&&e.max.equals(this.max)}},qi=[new E,new E,new E,new E,new E,new E,new E,new E],_i=new E,Ca=new Ri,jn=new E,Xn=new E,Kn=new E,sn=new E,on=new E,Tn=new E,Nr=new E,Pa=new E,La=new E,En=new E;function mo(r,e,t,i,n){for(let a=0,s=r.length-3;a<=s;a+=3){En.fromArray(r,a);let o=n.x*Math.abs(En.x)+n.y*Math.abs(En.y)+n.z*Math.abs(En.z),l=e.dot(En),c=t.dot(En),h=i.dot(En);if(Math.max(-Math.max(l,c,h),Math.min(l,c,h))>o)return!1}return!0}var Kd=new Ri,Or=new E,go=new E,li=class{constructor(e=new E,t=-1){this.isSphere=!0,this.center=e,this.radius=t}set(e,t){return this.center.copy(e),this.radius=t,this}setFromPoints(e,t){let i=this.center;t!==void 0?i.copy(t):Kd.setFromPoints(e).getCenter(i);let n=0;for(let a=0,s=e.length;a<s;a++)n=Math.max(n,i.distanceToSquared(e[a]));return this.radius=Math.sqrt(n),this}copy(e){return this.center.copy(e.center),this.radius=e.radius,this}isEmpty(){return this.radius<0}makeEmpty(){return this.center.set(0,0,0),this.radius=-1,this}containsPoint(e){return e.distanceToSquared(this.center)<=this.radius*this.radius}distanceToPoint(e){return e.distanceTo(this.center)-this.radius}intersectsSphere(e){let t=this.radius+e.radius;return e.center.distanceToSquared(this.center)<=t*t}intersectsBox(e){return e.intersectsSphere(this)}intersectsPlane(e){return Math.abs(e.distanceToPoint(this.center))<=this.radius}clampPoint(e,t){let i=this.center.distanceToSquared(e);return t.copy(e),i>this.radius*this.radius&&(t.sub(this.center).normalize(),t.multiplyScalar(this.radius).add(this.center)),t}getBoundingBox(e){return this.isEmpty()?(e.makeEmpty(),e):(e.set(this.center,this.center),e.expandByScalar(this.radius),e)}applyMatrix4(e){return this.center.applyMatrix4(e),this.radius=this.radius*e.getMaxScaleOnAxis(),this}translate(e){return this.center.add(e),this}expandByPoint(e){if(this.isEmpty())return this.center.copy(e),this.radius=0,this;Or.subVectors(e,this.center);let t=Or.lengthSq();if(t>this.radius*this.radius){let i=Math.sqrt(t),n=.5*(i-this.radius);this.center.addScaledVector(Or,n/i),this.radius+=n}return this}union(e){return e.isEmpty()?this:this.isEmpty()?(this.copy(e),this):(this.center.equals(e.center)===!0?this.radius=Math.max(this.radius,e.radius):(go.subVectors(e.center,this.center).setLength(e.radius),this.expandByPoint(Or.copy(e.center).add(go)),this.expandByPoint(Or.copy(e.center).sub(go))),this)}equals(e){return e.center.equals(this.center)&&e.radius===this.radius}clone(){return new this.constructor().copy(this)}},Wi=new E,vo=new E,Ia=new E,ln=new E,bo=new E,Da=new E,xo=new E,gr=class{constructor(e=new E,t=new E(0,0,-1)){this.origin=e,this.direction=t}set(e,t){return this.origin.copy(e),this.direction.copy(t),this}copy(e){return this.origin.copy(e.origin),this.direction.copy(e.direction),this}at(e,t){return t.copy(this.origin).addScaledVector(this.direction,e)}lookAt(e){return this.direction.copy(e).sub(this.origin).normalize(),this}recast(e){return this.origin.copy(this.at(e,Wi)),this}closestPointToPoint(e,t){t.subVectors(e,this.origin);let i=t.dot(this.direction);return i<0?t.copy(this.origin):t.copy(this.origin).addScaledVector(this.direction,i)}distanceToPoint(e){return Math.sqrt(this.distanceSqToPoint(e))}distanceSqToPoint(e){let t=Wi.subVectors(e,this.origin).dot(this.direction);return t<0?this.origin.distanceToSquared(e):(Wi.copy(this.origin).addScaledVector(this.direction,t),Wi.distanceToSquared(e))}distanceSqToSegment(e,t,i,n){vo.copy(e).add(t).multiplyScalar(.5),Ia.copy(t).sub(e).normalize(),ln.copy(this.origin).sub(vo);let a=.5*e.distanceTo(t),s=-this.direction.dot(Ia),o=ln.dot(this.direction),l=-ln.dot(Ia),c=ln.lengthSq(),h=Math.abs(1-s*s),u,d,p,f;if(h>0)if(u=s*l-o,d=s*o-l,f=a*h,u>=0)if(d>=-f)if(d<=f){let x=1/h;u*=x,d*=x,p=u*(u+s*d+2*o)+d*(s*u+d+2*l)+c}else d=a,u=Math.max(0,-(s*d+o)),p=-u*u+d*(d+2*l)+c;else d=-a,u=Math.max(0,-(s*d+o)),p=-u*u+d*(d+2*l)+c;else d<=-f?(u=Math.max(0,-(-s*a+o)),d=u>0?-a:Math.min(Math.max(-a,-l),a),p=-u*u+d*(d+2*l)+c):d<=f?(u=0,d=Math.min(Math.max(-a,-l),a),p=d*(d+2*l)+c):(u=Math.max(0,-(s*a+o)),d=u>0?a:Math.min(Math.max(-a,-l),a),p=-u*u+d*(d+2*l)+c);else d=s>0?-a:a,u=Math.max(0,-(s*d+o)),p=-u*u+d*(d+2*l)+c;return i&&i.copy(this.origin).addScaledVector(this.direction,u),n&&n.copy(vo).addScaledVector(Ia,d),p}intersectSphere(e,t){Wi.subVectors(e.center,this.origin);let i=Wi.dot(this.direction),n=Wi.dot(Wi)-i*i,a=e.radius*e.radius;if(n>a)return null;let s=Math.sqrt(a-n),o=i-s,l=i+s;return l<0?null:o<0?this.at(l,t):this.at(o,t)}intersectsSphere(e){return this.distanceSqToPoint(e.center)<=e.radius*e.radius}distanceToPlane(e){let t=e.normal.dot(this.direction);if(t===0)return e.distanceToPoint(this.origin)===0?0:null;let i=-(this.origin.dot(e.normal)+e.constant)/t;return i>=0?i:null}intersectPlane(e,t){let i=this.distanceToPlane(e);return i===null?null:this.at(i,t)}intersectsPlane(e){let t=e.distanceToPoint(this.origin);return t===0?!0:e.normal.dot(this.direction)*t<0}intersectBox(e,t){let i,n,a,s,o,l,c=1/this.direction.x,h=1/this.direction.y,u=1/this.direction.z,d=this.origin;return c>=0?(i=(e.min.x-d.x)*c,n=(e.max.x-d.x)*c):(i=(e.max.x-d.x)*c,n=(e.min.x-d.x)*c),h>=0?(a=(e.min.y-d.y)*h,s=(e.max.y-d.y)*h):(a=(e.max.y-d.y)*h,s=(e.min.y-d.y)*h),i>s||a>n?null:((a>i||isNaN(i))&&(i=a),(s<n||isNaN(n))&&(n=s),u>=0?(o=(e.min.z-d.z)*u,l=(e.max.z-d.z)*u):(o=(e.max.z-d.z)*u,l=(e.min.z-d.z)*u),i>l||o>n?null:((o>i||i!=i)&&(i=o),(l<n||n!=n)&&(n=l),n<0?null:this.at(i>=0?i:n,t)))}intersectsBox(e){return this.intersectBox(e,Wi)!==null}intersectTriangle(e,t,i,n,a){bo.subVectors(t,e),Da.subVectors(i,e),xo.crossVectors(bo,Da);let s,o=this.direction.dot(xo);if(o>0){if(n)return null;s=1}else{if(!(o<0))return null;s=-1,o=-o}ln.subVectors(this.origin,e);let l=s*this.direction.dot(Da.crossVectors(ln,Da));if(l<0)return null;let c=s*this.direction.dot(bo.cross(ln));if(c<0||l+c>o)return null;let h=-s*ln.dot(xo);return h<0?null:this.at(h/o,a)}applyMatrix4(e){return this.origin.applyMatrix4(e),this.direction.transformDirection(e),this}equals(e){return e.origin.equals(this.origin)&&e.direction.equals(this.direction)}clone(){return new this.constructor().copy(this)}},We=class r{constructor(e,t,i,n,a,s,o,l,c,h,u,d,p,f,x,m){r.prototype.isMatrix4=!0,this.elements=[1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1],e!==void 0&&this.set(e,t,i,n,a,s,o,l,c,h,u,d,p,f,x,m)}set(e,t,i,n,a,s,o,l,c,h,u,d,p,f,x,m){let v=this.elements;return v[0]=e,v[4]=t,v[8]=i,v[12]=n,v[1]=a,v[5]=s,v[9]=o,v[13]=l,v[2]=c,v[6]=h,v[10]=u,v[14]=d,v[3]=p,v[7]=f,v[11]=x,v[15]=m,this}identity(){return this.set(1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1),this}clone(){return new r().fromArray(this.elements)}copy(e){let t=this.elements,i=e.elements;return t[0]=i[0],t[1]=i[1],t[2]=i[2],t[3]=i[3],t[4]=i[4],t[5]=i[5],t[6]=i[6],t[7]=i[7],t[8]=i[8],t[9]=i[9],t[10]=i[10],t[11]=i[11],t[12]=i[12],t[13]=i[13],t[14]=i[14],t[15]=i[15],this}copyPosition(e){let t=this.elements,i=e.elements;return t[12]=i[12],t[13]=i[13],t[14]=i[14],this}setFromMatrix3(e){let t=e.elements;return this.set(t[0],t[3],t[6],0,t[1],t[4],t[7],0,t[2],t[5],t[8],0,0,0,0,1),this}extractBasis(e,t,i){return e.setFromMatrixColumn(this,0),t.setFromMatrixColumn(this,1),i.setFromMatrixColumn(this,2),this}makeBasis(e,t,i){return this.set(e.x,t.x,i.x,0,e.y,t.y,i.y,0,e.z,t.z,i.z,0,0,0,0,1),this}extractRotation(e){let t=this.elements,i=e.elements,n=1/Yn.setFromMatrixColumn(e,0).length(),a=1/Yn.setFromMatrixColumn(e,1).length(),s=1/Yn.setFromMatrixColumn(e,2).length();return t[0]=i[0]*n,t[1]=i[1]*n,t[2]=i[2]*n,t[3]=0,t[4]=i[4]*a,t[5]=i[5]*a,t[6]=i[6]*a,t[7]=0,t[8]=i[8]*s,t[9]=i[9]*s,t[10]=i[10]*s,t[11]=0,t[12]=0,t[13]=0,t[14]=0,t[15]=1,this}makeRotationFromEuler(e){let t=this.elements,i=e.x,n=e.y,a=e.z,s=Math.cos(i),o=Math.sin(i),l=Math.cos(n),c=Math.sin(n),h=Math.cos(a),u=Math.sin(a);if(e.order==="XYZ"){let d=s*h,p=s*u,f=o*h,x=o*u;t[0]=l*h,t[4]=-l*u,t[8]=c,t[1]=p+f*c,t[5]=d-x*c,t[9]=-o*l,t[2]=x-d*c,t[6]=f+p*c,t[10]=s*l}else if(e.order==="YXZ"){let d=l*h,p=l*u,f=c*h,x=c*u;t[0]=d+x*o,t[4]=f*o-p,t[8]=s*c,t[1]=s*u,t[5]=s*h,t[9]=-o,t[2]=p*o-f,t[6]=x+d*o,t[10]=s*l}else if(e.order==="ZXY"){let d=l*h,p=l*u,f=c*h,x=c*u;t[0]=d-x*o,t[4]=-s*u,t[8]=f+p*o,t[1]=p+f*o,t[5]=s*h,t[9]=x-d*o,t[2]=-s*c,t[6]=o,t[10]=s*l}else if(e.order==="ZYX"){let d=s*h,p=s*u,f=o*h,x=o*u;t[0]=l*h,t[4]=f*c-p,t[8]=d*c+x,t[1]=l*u,t[5]=x*c+d,t[9]=p*c-f,t[2]=-c,t[6]=o*l,t[10]=s*l}else if(e.order==="YZX"){let d=s*l,p=s*c,f=o*l,x=o*c;t[0]=l*h,t[4]=x-d*u,t[8]=f*u+p,t[1]=u,t[5]=s*h,t[9]=-o*h,t[2]=-c*h,t[6]=p*u+f,t[10]=d-x*u}else if(e.order==="XZY"){let d=s*l,p=s*c,f=o*l,x=o*c;t[0]=l*h,t[4]=-u,t[8]=c*h,t[1]=d*u+x,t[5]=s*h,t[9]=p*u-f,t[2]=f*u-p,t[6]=o*h,t[10]=x*u+d}return t[3]=0,t[7]=0,t[11]=0,t[12]=0,t[13]=0,t[14]=0,t[15]=1,this}makeRotationFromQuaternion(e){return this.compose(Yd,e,Jd)}lookAt(e,t,i){let n=this.elements;return ai.subVectors(e,t),ai.lengthSq()===0&&(ai.z=1),ai.normalize(),cn.crossVectors(i,ai),cn.lengthSq()===0&&(Math.abs(i.z)===1?ai.x+=1e-4:ai.z+=1e-4,ai.normalize(),cn.crossVectors(i,ai)),cn.normalize(),ka.crossVectors(ai,cn),n[0]=cn.x,n[4]=ka.x,n[8]=ai.x,n[1]=cn.y,n[5]=ka.y,n[9]=ai.y,n[2]=cn.z,n[6]=ka.z,n[10]=ai.z,this}multiply(e){return this.multiplyMatrices(this,e)}premultiply(e){return this.multiplyMatrices(e,this)}multiplyMatrices(e,t){let i=e.elements,n=t.elements,a=this.elements,s=i[0],o=i[4],l=i[8],c=i[12],h=i[1],u=i[5],d=i[9],p=i[13],f=i[2],x=i[6],m=i[10],v=i[14],g=i[3],b=i[7],_=i[11],w=i[15],T=n[0],P=n[4],D=n[8],O=n[12],B=n[1],V=n[5],G=n[9],j=n[13],q=n[2],te=n[6],ie=n[10],ue=n[14],oe=n[3],ne=n[7],Pe=n[11],ee=n[15];return a[0]=s*T+o*B+l*q+c*oe,a[4]=s*P+o*V+l*te+c*ne,a[8]=s*D+o*G+l*ie+c*Pe,a[12]=s*O+o*j+l*ue+c*ee,a[1]=h*T+u*B+d*q+p*oe,a[5]=h*P+u*V+d*te+p*ne,a[9]=h*D+u*G+d*ie+p*Pe,a[13]=h*O+u*j+d*ue+p*ee,a[2]=f*T+x*B+m*q+v*oe,a[6]=f*P+x*V+m*te+v*ne,a[10]=f*D+x*G+m*ie+v*Pe,a[14]=f*O+x*j+m*ue+v*ee,a[3]=g*T+b*B+_*q+w*oe,a[7]=g*P+b*V+_*te+w*ne,a[11]=g*D+b*G+_*ie+w*Pe,a[15]=g*O+b*j+_*ue+w*ee,this}multiplyScalar(e){let t=this.elements;return t[0]*=e,t[4]*=e,t[8]*=e,t[12]*=e,t[1]*=e,t[5]*=e,t[9]*=e,t[13]*=e,t[2]*=e,t[6]*=e,t[10]*=e,t[14]*=e,t[3]*=e,t[7]*=e,t[11]*=e,t[15]*=e,this}determinant(){let e=this.elements,t=e[0],i=e[4],n=e[8],a=e[12],s=e[1],o=e[5],l=e[9],c=e[13],h=e[2],u=e[6],d=e[10],p=e[14];return e[3]*(+a*l*u-n*c*u-a*o*d+i*c*d+n*o*p-i*l*p)+e[7]*(+t*l*p-t*c*d+a*s*d-n*s*p+n*c*h-a*l*h)+e[11]*(+t*c*u-t*o*p-a*s*u+i*s*p+a*o*h-i*c*h)+e[15]*(-n*o*h-t*l*u+t*o*d+n*s*u-i*s*d+i*l*h)}transpose(){let e=this.elements,t;return t=e[1],e[1]=e[4],e[4]=t,t=e[2],e[2]=e[8],e[8]=t,t=e[6],e[6]=e[9],e[9]=t,t=e[3],e[3]=e[12],e[12]=t,t=e[7],e[7]=e[13],e[13]=t,t=e[11],e[11]=e[14],e[14]=t,this}setPosition(e,t,i){let n=this.elements;return e.isVector3?(n[12]=e.x,n[13]=e.y,n[14]=e.z):(n[12]=e,n[13]=t,n[14]=i),this}invert(){let e=this.elements,t=e[0],i=e[1],n=e[2],a=e[3],s=e[4],o=e[5],l=e[6],c=e[7],h=e[8],u=e[9],d=e[10],p=e[11],f=e[12],x=e[13],m=e[14],v=e[15],g=u*m*c-x*d*c+x*l*p-o*m*p-u*l*v+o*d*v,b=f*d*c-h*m*c-f*l*p+s*m*p+h*l*v-s*d*v,_=h*x*c-f*u*c+f*o*p-s*x*p-h*o*v+s*u*v,w=f*u*l-h*x*l-f*o*d+s*x*d+h*o*m-s*u*m,T=t*g+i*b+n*_+a*w;if(T===0)return this.set(0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0);let P=1/T;return e[0]=g*P,e[1]=(x*d*a-u*m*a-x*n*p+i*m*p+u*n*v-i*d*v)*P,e[2]=(o*m*a-x*l*a+x*n*c-i*m*c-o*n*v+i*l*v)*P,e[3]=(u*l*a-o*d*a-u*n*c+i*d*c+o*n*p-i*l*p)*P,e[4]=b*P,e[5]=(h*m*a-f*d*a+f*n*p-t*m*p-h*n*v+t*d*v)*P,e[6]=(f*l*a-s*m*a-f*n*c+t*m*c+s*n*v-t*l*v)*P,e[7]=(s*d*a-h*l*a+h*n*c-t*d*c-s*n*p+t*l*p)*P,e[8]=_*P,e[9]=(f*u*a-h*x*a-f*i*p+t*x*p+h*i*v-t*u*v)*P,e[10]=(s*x*a-f*o*a+f*i*c-t*x*c-s*i*v+t*o*v)*P,e[11]=(h*o*a-s*u*a-h*i*c+t*u*c+s*i*p-t*o*p)*P,e[12]=w*P,e[13]=(h*x*n-f*u*n+f*i*d-t*x*d-h*i*m+t*u*m)*P,e[14]=(f*o*n-s*x*n-f*i*l+t*x*l+s*i*m-t*o*m)*P,e[15]=(s*u*n-h*o*n+h*i*l-t*u*l-s*i*d+t*o*d)*P,this}scale(e){let t=this.elements,i=e.x,n=e.y,a=e.z;return t[0]*=i,t[4]*=n,t[8]*=a,t[1]*=i,t[5]*=n,t[9]*=a,t[2]*=i,t[6]*=n,t[10]*=a,t[3]*=i,t[7]*=n,t[11]*=a,this}getMaxScaleOnAxis(){let e=this.elements,t=e[0]*e[0]+e[1]*e[1]+e[2]*e[2],i=e[4]*e[4]+e[5]*e[5]+e[6]*e[6],n=e[8]*e[8]+e[9]*e[9]+e[10]*e[10];return Math.sqrt(Math.max(t,i,n))}makeTranslation(e,t,i){return e.isVector3?this.set(1,0,0,e.x,0,1,0,e.y,0,0,1,e.z,0,0,0,1):this.set(1,0,0,e,0,1,0,t,0,0,1,i,0,0,0,1),this}makeRotationX(e){let t=Math.cos(e),i=Math.sin(e);return this.set(1,0,0,0,0,t,-i,0,0,i,t,0,0,0,0,1),this}makeRotationY(e){let t=Math.cos(e),i=Math.sin(e);return this.set(t,0,i,0,0,1,0,0,-i,0,t,0,0,0,0,1),this}makeRotationZ(e){let t=Math.cos(e),i=Math.sin(e);return this.set(t,-i,0,0,i,t,0,0,0,0,1,0,0,0,0,1),this}makeRotationAxis(e,t){let i=Math.cos(t),n=Math.sin(t),a=1-i,s=e.x,o=e.y,l=e.z,c=a*s,h=a*o;return this.set(c*s+i,c*o-n*l,c*l+n*o,0,c*o+n*l,h*o+i,h*l-n*s,0,c*l-n*o,h*l+n*s,a*l*l+i,0,0,0,0,1),this}makeScale(e,t,i){return this.set(e,0,0,0,0,t,0,0,0,0,i,0,0,0,0,1),this}makeShear(e,t,i,n,a,s){return this.set(1,i,a,0,e,1,s,0,t,n,1,0,0,0,0,1),this}compose(e,t,i){let n=this.elements,a=t._x,s=t._y,o=t._z,l=t._w,c=a+a,h=s+s,u=o+o,d=a*c,p=a*h,f=a*u,x=s*h,m=s*u,v=o*u,g=l*c,b=l*h,_=l*u,w=i.x,T=i.y,P=i.z;return n[0]=(1-(x+v))*w,n[1]=(p+_)*w,n[2]=(f-b)*w,n[3]=0,n[4]=(p-_)*T,n[5]=(1-(d+v))*T,n[6]=(m+g)*T,n[7]=0,n[8]=(f+b)*P,n[9]=(m-g)*P,n[10]=(1-(d+x))*P,n[11]=0,n[12]=e.x,n[13]=e.y,n[14]=e.z,n[15]=1,this}decompose(e,t,i){let n=this.elements,a=Yn.set(n[0],n[1],n[2]).length(),s=Yn.set(n[4],n[5],n[6]).length(),o=Yn.set(n[8],n[9],n[10]).length();this.determinant()<0&&(a=-a),e.x=n[12],e.y=n[13],e.z=n[14],yi.copy(this);let l=1/a,c=1/s,h=1/o;return yi.elements[0]*=l,yi.elements[1]*=l,yi.elements[2]*=l,yi.elements[4]*=c,yi.elements[5]*=c,yi.elements[6]*=c,yi.elements[8]*=h,yi.elements[9]*=h,yi.elements[10]*=h,t.setFromRotationMatrix(yi),i.x=a,i.y=s,i.z=o,this}makePerspective(e,t,i,n,a,s,o=2e3){let l=this.elements,c=2*a/(t-e),h=2*a/(i-n),u=(t+e)/(t-e),d=(i+n)/(i-n),p,f;if(o===fr)p=-(s+a)/(s-a),f=-2*s*a/(s-a);else{if(o!==ps)throw new Error("THREE.Matrix4.makePerspective(): Invalid coordinate system: "+o);p=-s/(s-a),f=-s*a/(s-a)}return l[0]=c,l[4]=0,l[8]=u,l[12]=0,l[1]=0,l[5]=h,l[9]=d,l[13]=0,l[2]=0,l[6]=0,l[10]=p,l[14]=f,l[3]=0,l[7]=0,l[11]=-1,l[15]=0,this}makeOrthographic(e,t,i,n,a,s,o=2e3){let l=this.elements,c=1/(t-e),h=1/(i-n),u=1/(s-a),d=(t+e)*c,p=(i+n)*h,f,x;if(o===fr)f=(s+a)*u,x=-2*u;else{if(o!==ps)throw new Error("THREE.Matrix4.makeOrthographic(): Invalid coordinate system: "+o);f=a*u,x=-1*u}return l[0]=2*c,l[4]=0,l[8]=0,l[12]=-d,l[1]=0,l[5]=2*h,l[9]=0,l[13]=-p,l[2]=0,l[6]=0,l[10]=x,l[14]=-f,l[3]=0,l[7]=0,l[11]=0,l[15]=1,this}equals(e){let t=this.elements,i=e.elements;for(let n=0;n<16;n++)if(t[n]!==i[n])return!1;return!0}fromArray(e,t=0){for(let i=0;i<16;i++)this.elements[i]=e[i+t];return this}toArray(e=[],t=0){let i=this.elements;return e[t]=i[0],e[t+1]=i[1],e[t+2]=i[2],e[t+3]=i[3],e[t+4]=i[4],e[t+5]=i[5],e[t+6]=i[6],e[t+7]=i[7],e[t+8]=i[8],e[t+9]=i[9],e[t+10]=i[10],e[t+11]=i[11],e[t+12]=i[12],e[t+13]=i[13],e[t+14]=i[14],e[t+15]=i[15],e}},Yn=new E,yi=new We,Yd=new E(0,0,0),Jd=new E(1,1,1),cn=new E,ka=new E,ai=new E,dh=new We,ph=new oi,ci=class r{constructor(e=0,t=0,i=0,n=r.DEFAULT_ORDER){this.isEuler=!0,this._x=e,this._y=t,this._z=i,this._order=n}get x(){return this._x}set x(e){this._x=e,this._onChangeCallback()}get y(){return this._y}set y(e){this._y=e,this._onChangeCallback()}get z(){return this._z}set z(e){this._z=e,this._onChangeCallback()}get order(){return this._order}set order(e){this._order=e,this._onChangeCallback()}set(e,t,i,n=this._order){return this._x=e,this._y=t,this._z=i,this._order=n,this._onChangeCallback(),this}clone(){return new this.constructor(this._x,this._y,this._z,this._order)}copy(e){return this._x=e._x,this._y=e._y,this._z=e._z,this._order=e._order,this._onChangeCallback(),this}setFromRotationMatrix(e,t=this._order,i=!0){let n=e.elements,a=n[0],s=n[4],o=n[8],l=n[1],c=n[5],h=n[9],u=n[2],d=n[6],p=n[10];switch(t){case"XYZ":this._y=Math.asin(Ut(o,-1,1)),Math.abs(o)<.9999999?(this._x=Math.atan2(-h,p),this._z=Math.atan2(-s,a)):(this._x=Math.atan2(d,c),this._z=0);break;case"YXZ":this._x=Math.asin(-Ut(h,-1,1)),Math.abs(h)<.9999999?(this._y=Math.atan2(o,p),this._z=Math.atan2(l,c)):(this._y=Math.atan2(-u,a),this._z=0);break;case"ZXY":this._x=Math.asin(Ut(d,-1,1)),Math.abs(d)<.9999999?(this._y=Math.atan2(-u,p),this._z=Math.atan2(-s,c)):(this._y=0,this._z=Math.atan2(l,a));break;case"ZYX":this._y=Math.asin(-Ut(u,-1,1)),Math.abs(u)<.9999999?(this._x=Math.atan2(d,p),this._z=Math.atan2(l,a)):(this._x=0,this._z=Math.atan2(-s,c));break;case"YZX":this._z=Math.asin(Ut(l,-1,1)),Math.abs(l)<.9999999?(this._x=Math.atan2(-h,c),this._y=Math.atan2(-u,a)):(this._x=0,this._y=Math.atan2(o,p));break;case"XZY":this._z=Math.asin(-Ut(s,-1,1)),Math.abs(s)<.9999999?(this._x=Math.atan2(d,c),this._y=Math.atan2(o,a)):(this._x=Math.atan2(-h,p),this._y=0);break;default:console.warn("THREE.Euler: .setFromRotationMatrix() encountered an unknown order: "+t)}return this._order=t,i===!0&&this._onChangeCallback(),this}setFromQuaternion(e,t,i){return dh.makeRotationFromQuaternion(e),this.setFromRotationMatrix(dh,t,i)}setFromVector3(e,t=this._order){return this.set(e.x,e.y,e.z,t)}reorder(e){return ph.setFromEuler(this),this.setFromQuaternion(ph,e)}equals(e){return e._x===this._x&&e._y===this._y&&e._z===this._z&&e._order===this._order}fromArray(e){return this._x=e[0],this._y=e[1],this._z=e[2],e[3]!==void 0&&(this._order=e[3]),this._onChangeCallback(),this}toArray(e=[],t=0){return e[t]=this._x,e[t+1]=this._y,e[t+2]=this._z,e[t+3]=this._order,e}_onChange(e){return this._onChangeCallback=e,this}_onChangeCallback(){}*[Symbol.iterator](){yield this._x,yield this._y,yield this._z,yield this._order}};ci.DEFAULT_ORDER="XYZ";var gs=class{constructor(){this.mask=1}set(e){this.mask=1<<e>>>0}enable(e){this.mask|=1<<e}enableAll(){this.mask=-1}toggle(e){this.mask^=1<<e}disable(e){this.mask&=~(1<<e)}disableAll(){this.mask=0}test(e){return!!(this.mask&e.mask)}isEnabled(e){return!!(this.mask&1<<e)}},Zd=0,fh=new E,Jn=new oi,ji=new We,Ua=new E,zr=new E,$d=new E,Qd=new oi,mh=new E(1,0,0),gh=new E(0,1,0),vh=new E(0,0,1),bh={type:"added"},ep={type:"removed"},Zn={type:"childadded",child:null},_o={type:"childremoved",child:null},Nt=class r extends mn{constructor(){super(),this.isObject3D=!0,Object.defineProperty(this,"id",{value:Zd++}),this.uuid=Oi(),this.name="",this.type="Object3D",this.parent=null,this.children=[],this.up=r.DEFAULT_UP.clone();let e=new E,t=new ci,i=new oi,n=new E(1,1,1);t._onChange((function(){i.setFromEuler(t,!1)})),i._onChange((function(){t.setFromQuaternion(i,void 0,!1)})),Object.defineProperties(this,{position:{configurable:!0,enumerable:!0,value:e},rotation:{configurable:!0,enumerable:!0,value:t},quaternion:{configurable:!0,enumerable:!0,value:i},scale:{configurable:!0,enumerable:!0,value:n},modelViewMatrix:{value:new We},normalMatrix:{value:new Xe}}),this.matrix=new We,this.matrixWorld=new We,this.matrixAutoUpdate=r.DEFAULT_MATRIX_AUTO_UPDATE,this.matrixWorldAutoUpdate=r.DEFAULT_MATRIX_WORLD_AUTO_UPDATE,this.matrixWorldNeedsUpdate=!1,this.layers=new gs,this.visible=!0,this.castShadow=!1,this.receiveShadow=!1,this.frustumCulled=!0,this.renderOrder=0,this.animations=[],this.userData={}}onBeforeShadow(){}onAfterShadow(){}onBeforeRender(){}onAfterRender(){}applyMatrix4(e){this.matrixAutoUpdate&&this.updateMatrix(),this.matrix.premultiply(e),this.matrix.decompose(this.position,this.quaternion,this.scale)}applyQuaternion(e){return this.quaternion.premultiply(e),this}setRotationFromAxisAngle(e,t){this.quaternion.setFromAxisAngle(e,t)}setRotationFromEuler(e){this.quaternion.setFromEuler(e,!0)}setRotationFromMatrix(e){this.quaternion.setFromRotationMatrix(e)}setRotationFromQuaternion(e){this.quaternion.copy(e)}rotateOnAxis(e,t){return Jn.setFromAxisAngle(e,t),this.quaternion.multiply(Jn),this}rotateOnWorldAxis(e,t){return Jn.setFromAxisAngle(e,t),this.quaternion.premultiply(Jn),this}rotateX(e){return this.rotateOnAxis(mh,e)}rotateY(e){return this.rotateOnAxis(gh,e)}rotateZ(e){return this.rotateOnAxis(vh,e)}translateOnAxis(e,t){return fh.copy(e).applyQuaternion(this.quaternion),this.position.add(fh.multiplyScalar(t)),this}translateX(e){return this.translateOnAxis(mh,e)}translateY(e){return this.translateOnAxis(gh,e)}translateZ(e){return this.translateOnAxis(vh,e)}localToWorld(e){return this.updateWorldMatrix(!0,!1),e.applyMatrix4(this.matrixWorld)}worldToLocal(e){return this.updateWorldMatrix(!0,!1),e.applyMatrix4(ji.copy(this.matrixWorld).invert())}lookAt(e,t,i){e.isVector3?Ua.copy(e):Ua.set(e,t,i);let n=this.parent;this.updateWorldMatrix(!0,!1),zr.setFromMatrixPosition(this.matrixWorld),this.isCamera||this.isLight?ji.lookAt(zr,Ua,this.up):ji.lookAt(Ua,zr,this.up),this.quaternion.setFromRotationMatrix(ji),n&&(ji.extractRotation(n.matrixWorld),Jn.setFromRotationMatrix(ji),this.quaternion.premultiply(Jn.invert()))}add(e){if(arguments.length>1){for(let t=0;t<arguments.length;t++)this.add(arguments[t]);return this}return e===this?(console.error("THREE.Object3D.add: object can't be added as a child of itself.",e),this):(e&&e.isObject3D?(e.removeFromParent(),e.parent=this,this.children.push(e),e.dispatchEvent(bh),Zn.child=e,this.dispatchEvent(Zn),Zn.child=null):console.error("THREE.Object3D.add: object not an instance of THREE.Object3D.",e),this)}remove(e){if(arguments.length>1){for(let i=0;i<arguments.length;i++)this.remove(arguments[i]);return this}let t=this.children.indexOf(e);return t!==-1&&(e.parent=null,this.children.splice(t,1),e.dispatchEvent(ep),_o.child=e,this.dispatchEvent(_o),_o.child=null),this}removeFromParent(){let e=this.parent;return e!==null&&e.remove(this),this}clear(){return this.remove(...this.children)}attach(e){return this.updateWorldMatrix(!0,!1),ji.copy(this.matrixWorld).invert(),e.parent!==null&&(e.parent.updateWorldMatrix(!0,!1),ji.multiply(e.parent.matrixWorld)),e.applyMatrix4(ji),e.removeFromParent(),e.parent=this,this.children.push(e),e.updateWorldMatrix(!1,!0),e.dispatchEvent(bh),Zn.child=e,this.dispatchEvent(Zn),Zn.child=null,this}getObjectById(e){return this.getObjectByProperty("id",e)}getObjectByName(e){return this.getObjectByProperty("name",e)}getObjectByProperty(e,t){if(this[e]===t)return this;for(let i=0,n=this.children.length;i<n;i++){let a=this.children[i].getObjectByProperty(e,t);if(a!==void 0)return a}}getObjectsByProperty(e,t,i=[]){this[e]===t&&i.push(this);let n=this.children;for(let a=0,s=n.length;a<s;a++)n[a].getObjectsByProperty(e,t,i);return i}getWorldPosition(e){return this.updateWorldMatrix(!0,!1),e.setFromMatrixPosition(this.matrixWorld)}getWorldQuaternion(e){return this.updateWorldMatrix(!0,!1),this.matrixWorld.decompose(zr,e,$d),e}getWorldScale(e){return this.updateWorldMatrix(!0,!1),this.matrixWorld.decompose(zr,Qd,e),e}getWorldDirection(e){this.updateWorldMatrix(!0,!1);let t=this.matrixWorld.elements;return e.set(t[8],t[9],t[10]).normalize()}raycast(){}traverse(e){e(this);let t=this.children;for(let i=0,n=t.length;i<n;i++)t[i].traverse(e)}traverseVisible(e){if(this.visible===!1)return;e(this);let t=this.children;for(let i=0,n=t.length;i<n;i++)t[i].traverseVisible(e)}traverseAncestors(e){let t=this.parent;t!==null&&(e(t),t.traverseAncestors(e))}updateMatrix(){this.matrix.compose(this.position,this.quaternion,this.scale),this.matrixWorldNeedsUpdate=!0}updateMatrixWorld(e){this.matrixAutoUpdate&&this.updateMatrix(),(this.matrixWorldNeedsUpdate||e)&&(this.matrixWorldAutoUpdate===!0&&(this.parent===null?this.matrixWorld.copy(this.matrix):this.matrixWorld.multiplyMatrices(this.parent.matrixWorld,this.matrix)),this.matrixWorldNeedsUpdate=!1,e=!0);let t=this.children;for(let i=0,n=t.length;i<n;i++)t[i].updateMatrixWorld(e)}updateWorldMatrix(e,t){let i=this.parent;if(e===!0&&i!==null&&i.updateWorldMatrix(!0,!1),this.matrixAutoUpdate&&this.updateMatrix(),this.matrixWorldAutoUpdate===!0&&(this.parent===null?this.matrixWorld.copy(this.matrix):this.matrixWorld.multiplyMatrices(this.parent.matrixWorld,this.matrix)),t===!0){let n=this.children;for(let a=0,s=n.length;a<s;a++)n[a].updateWorldMatrix(!1,!0)}}toJSON(e){let t=e===void 0||typeof e=="string",i={};t&&(e={geometries:{},materials:{},textures:{},images:{},shapes:{},skeletons:{},animations:{},nodes:{}},i.metadata={version:4.6,type:"Object",generator:"Object3D.toJSON"});let n={};function a(o,l){return o[l.uuid]===void 0&&(o[l.uuid]=l.toJSON(e)),l.uuid}if(n.uuid=this.uuid,n.type=this.type,this.name!==""&&(n.name=this.name),this.castShadow===!0&&(n.castShadow=!0),this.receiveShadow===!0&&(n.receiveShadow=!0),this.visible===!1&&(n.visible=!1),this.frustumCulled===!1&&(n.frustumCulled=!1),this.renderOrder!==0&&(n.renderOrder=this.renderOrder),Object.keys(this.userData).length>0&&(n.userData=this.userData),n.layers=this.layers.mask,n.matrix=this.matrix.toArray(),n.up=this.up.toArray(),this.matrixAutoUpdate===!1&&(n.matrixAutoUpdate=!1),this.isInstancedMesh&&(n.type="InstancedMesh",n.count=this.count,n.instanceMatrix=this.instanceMatrix.toJSON(),this.instanceColor!==null&&(n.instanceColor=this.instanceColor.toJSON())),this.isBatchedMesh&&(n.type="BatchedMesh",n.perObjectFrustumCulled=this.perObjectFrustumCulled,n.sortObjects=this.sortObjects,n.drawRanges=this._drawRanges,n.reservedRanges=this._reservedRanges,n.visibility=this._visibility,n.active=this._active,n.bounds=this._bounds.map((o=>({boxInitialized:o.boxInitialized,boxMin:o.box.min.toArray(),boxMax:o.box.max.toArray(),sphereInitialized:o.sphereInitialized,sphereRadius:o.sphere.radius,sphereCenter:o.sphere.center.toArray()}))),n.maxInstanceCount=this._maxInstanceCount,n.maxVertexCount=this._maxVertexCount,n.maxIndexCount=this._maxIndexCount,n.geometryInitialized=this._geometryInitialized,n.geometryCount=this._geometryCount,n.matricesTexture=this._matricesTexture.toJSON(e),this._colorsTexture!==null&&(n.colorsTexture=this._colorsTexture.toJSON(e)),this.boundingSphere!==null&&(n.boundingSphere={center:n.boundingSphere.center.toArray(),radius:n.boundingSphere.radius}),this.boundingBox!==null&&(n.boundingBox={min:n.boundingBox.min.toArray(),max:n.boundingBox.max.toArray()})),this.isScene)this.background&&(this.background.isColor?n.background=this.background.toJSON():this.background.isTexture&&(n.background=this.background.toJSON(e).uuid)),this.environment&&this.environment.isTexture&&this.environment.isRenderTargetTexture!==!0&&(n.environment=this.environment.toJSON(e).uuid);else if(this.isMesh||this.isLine||this.isPoints){n.geometry=a(e.geometries,this.geometry);let o=this.geometry.parameters;if(o!==void 0&&o.shapes!==void 0){let l=o.shapes;if(Array.isArray(l))for(let c=0,h=l.length;c<h;c++){let u=l[c];a(e.shapes,u)}else a(e.shapes,l)}}if(this.isSkinnedMesh&&(n.bindMode=this.bindMode,n.bindMatrix=this.bindMatrix.toArray(),this.skeleton!==void 0&&(a(e.skeletons,this.skeleton),n.skeleton=this.skeleton.uuid)),this.material!==void 0)if(Array.isArray(this.material)){let o=[];for(let l=0,c=this.material.length;l<c;l++)o.push(a(e.materials,this.material[l]));n.material=o}else n.material=a(e.materials,this.material);if(this.children.length>0){n.children=[];for(let o=0;o<this.children.length;o++)n.children.push(this.children[o].toJSON(e).object)}if(this.animations.length>0){n.animations=[];for(let o=0;o<this.animations.length;o++){let l=this.animations[o];n.animations.push(a(e.animations,l))}}if(t){let o=s(e.geometries),l=s(e.materials),c=s(e.textures),h=s(e.images),u=s(e.shapes),d=s(e.skeletons),p=s(e.animations),f=s(e.nodes);o.length>0&&(i.geometries=o),l.length>0&&(i.materials=l),c.length>0&&(i.textures=c),h.length>0&&(i.images=h),u.length>0&&(i.shapes=u),d.length>0&&(i.skeletons=d),p.length>0&&(i.animations=p),f.length>0&&(i.nodes=f)}return i.object=n,i;function s(o){let l=[];for(let c in o){let h=o[c];delete h.metadata,l.push(h)}return l}}clone(e){return new this.constructor().copy(this,e)}copy(e,t=!0){if(this.name=e.name,this.up.copy(e.up),this.position.copy(e.position),this.rotation.order=e.rotation.order,this.quaternion.copy(e.quaternion),this.scale.copy(e.scale),this.matrix.copy(e.matrix),this.matrixWorld.copy(e.matrixWorld),this.matrixAutoUpdate=e.matrixAutoUpdate,this.matrixWorldAutoUpdate=e.matrixWorldAutoUpdate,this.matrixWorldNeedsUpdate=e.matrixWorldNeedsUpdate,this.layers.mask=e.layers.mask,this.visible=e.visible,this.castShadow=e.castShadow,this.receiveShadow=e.receiveShadow,this.frustumCulled=e.frustumCulled,this.renderOrder=e.renderOrder,this.animations=e.animations.slice(),this.userData=JSON.parse(JSON.stringify(e.userData)),t===!0)for(let i=0;i<e.children.length;i++){let n=e.children[i];this.add(n.clone())}return this}};Nt.DEFAULT_UP=new E(0,1,0),Nt.DEFAULT_MATRIX_AUTO_UPDATE=!0,Nt.DEFAULT_MATRIX_WORLD_AUTO_UPDATE=!0;var Mi=new E,Xi=new E,yo=new E,Ki=new E,$n=new E,Qn=new E,xh=new E,Mo=new E,So=new E,wo=new E,To=new st,Eo=new st,Ao=new st,dn=class r{constructor(e=new E,t=new E,i=new E){this.a=e,this.b=t,this.c=i}static getNormal(e,t,i,n){n.subVectors(i,t),Mi.subVectors(e,t),n.cross(Mi);let a=n.lengthSq();return a>0?n.multiplyScalar(1/Math.sqrt(a)):n.set(0,0,0)}static getBarycoord(e,t,i,n,a){Mi.subVectors(n,t),Xi.subVectors(i,t),yo.subVectors(e,t);let s=Mi.dot(Mi),o=Mi.dot(Xi),l=Mi.dot(yo),c=Xi.dot(Xi),h=Xi.dot(yo),u=s*c-o*o;if(u===0)return a.set(0,0,0),null;let d=1/u,p=(c*l-o*h)*d,f=(s*h-o*l)*d;return a.set(1-p-f,f,p)}static containsPoint(e,t,i,n){return this.getBarycoord(e,t,i,n,Ki)!==null&&Ki.x>=0&&Ki.y>=0&&Ki.x+Ki.y<=1}static getInterpolation(e,t,i,n,a,s,o,l){return this.getBarycoord(e,t,i,n,Ki)===null?(l.x=0,l.y=0,"z"in l&&(l.z=0),"w"in l&&(l.w=0),null):(l.setScalar(0),l.addScaledVector(a,Ki.x),l.addScaledVector(s,Ki.y),l.addScaledVector(o,Ki.z),l)}static getInterpolatedAttribute(e,t,i,n,a,s){return To.setScalar(0),Eo.setScalar(0),Ao.setScalar(0),To.fromBufferAttribute(e,t),Eo.fromBufferAttribute(e,i),Ao.fromBufferAttribute(e,n),s.setScalar(0),s.addScaledVector(To,a.x),s.addScaledVector(Eo,a.y),s.addScaledVector(Ao,a.z),s}static isFrontFacing(e,t,i,n){return Mi.subVectors(i,t),Xi.subVectors(e,t),Mi.cross(Xi).dot(n)<0}set(e,t,i){return this.a.copy(e),this.b.copy(t),this.c.copy(i),this}setFromPointsAndIndices(e,t,i,n){return this.a.copy(e[t]),this.b.copy(e[i]),this.c.copy(e[n]),this}setFromAttributeAndIndices(e,t,i,n){return this.a.fromBufferAttribute(e,t),this.b.fromBufferAttribute(e,i),this.c.fromBufferAttribute(e,n),this}clone(){return new this.constructor().copy(this)}copy(e){return this.a.copy(e.a),this.b.copy(e.b),this.c.copy(e.c),this}getArea(){return Mi.subVectors(this.c,this.b),Xi.subVectors(this.a,this.b),.5*Mi.cross(Xi).length()}getMidpoint(e){return e.addVectors(this.a,this.b).add(this.c).multiplyScalar(1/3)}getNormal(e){return r.getNormal(this.a,this.b,this.c,e)}getPlane(e){return e.setFromCoplanarPoints(this.a,this.b,this.c)}getBarycoord(e,t){return r.getBarycoord(e,this.a,this.b,this.c,t)}getInterpolation(e,t,i,n,a){return r.getInterpolation(e,this.a,this.b,this.c,t,i,n,a)}containsPoint(e){return r.containsPoint(e,this.a,this.b,this.c)}isFrontFacing(e){return r.isFrontFacing(this.a,this.b,this.c,e)}intersectsBox(e){return e.intersectsTriangle(this)}closestPointToPoint(e,t){let i=this.a,n=this.b,a=this.c,s,o;$n.subVectors(n,i),Qn.subVectors(a,i),Mo.subVectors(e,i);let l=$n.dot(Mo),c=Qn.dot(Mo);if(l<=0&&c<=0)return t.copy(i);So.subVectors(e,n);let h=$n.dot(So),u=Qn.dot(So);if(h>=0&&u<=h)return t.copy(n);let d=l*u-h*c;if(d<=0&&l>=0&&h<=0)return s=l/(l-h),t.copy(i).addScaledVector($n,s);wo.subVectors(e,a);let p=$n.dot(wo),f=Qn.dot(wo);if(f>=0&&p<=f)return t.copy(a);let x=p*c-l*f;if(x<=0&&c>=0&&f<=0)return o=c/(c-f),t.copy(i).addScaledVector(Qn,o);let m=h*f-p*u;if(m<=0&&u-h>=0&&p-f>=0)return xh.subVectors(a,n),o=(u-h)/(u-h+(p-f)),t.copy(n).addScaledVector(xh,o);let v=1/(m+x+d);return s=x*v,o=d*v,t.copy(i).addScaledVector($n,s).addScaledVector(Qn,o)}equals(e){return e.a.equals(this.a)&&e.b.equals(this.b)&&e.c.equals(this.c)}},Ru={aliceblue:15792383,antiquewhite:16444375,aqua:65535,aquamarine:8388564,azure:15794175,beige:16119260,bisque:16770244,black:0,blanchedalmond:16772045,blue:255,blueviolet:9055202,brown:10824234,burlywood:14596231,cadetblue:6266528,chartreuse:8388352,chocolate:13789470,coral:16744272,cornflowerblue:6591981,cornsilk:16775388,crimson:14423100,cyan:65535,darkblue:139,darkcyan:35723,darkgoldenrod:12092939,darkgray:11119017,darkgreen:25600,darkgrey:11119017,darkkhaki:12433259,darkmagenta:9109643,darkolivegreen:5597999,darkorange:16747520,darkorchid:10040012,darkred:9109504,darksalmon:15308410,darkseagreen:9419919,darkslateblue:4734347,darkslategray:3100495,darkslategrey:3100495,darkturquoise:52945,darkviolet:9699539,deeppink:16716947,deepskyblue:49151,dimgray:6908265,dimgrey:6908265,dodgerblue:2003199,firebrick:11674146,floralwhite:16775920,forestgreen:2263842,fuchsia:16711935,gainsboro:14474460,ghostwhite:16316671,gold:16766720,goldenrod:14329120,gray:8421504,green:32768,greenyellow:11403055,grey:8421504,honeydew:15794160,hotpink:16738740,indianred:13458524,indigo:4915330,ivory:16777200,khaki:15787660,lavender:15132410,lavenderblush:16773365,lawngreen:8190976,lemonchiffon:16775885,lightblue:11393254,lightcoral:15761536,lightcyan:14745599,lightgoldenrodyellow:16448210,lightgray:13882323,lightgreen:9498256,lightgrey:13882323,lightpink:16758465,lightsalmon:16752762,lightseagreen:2142890,lightskyblue:8900346,lightslategray:7833753,lightslategrey:7833753,lightsteelblue:11584734,lightyellow:16777184,lime:65280,limegreen:3329330,linen:16445670,magenta:16711935,maroon:8388608,mediumaquamarine:6737322,mediumblue:205,mediumorchid:12211667,mediumpurple:9662683,mediumseagreen:3978097,mediumslateblue:8087790,mediumspringgreen:64154,mediumturquoise:4772300,mediumvioletred:13047173,midnightblue:1644912,mintcream:16121850,mistyrose:16770273,moccasin:16770229,navajowhite:16768685,navy:128,oldlace:16643558,olive:8421376,olivedrab:7048739,orange:16753920,orangered:16729344,orchid:14315734,palegoldenrod:15657130,palegreen:10025880,paleturquoise:11529966,palevioletred:14381203,papayawhip:16773077,peachpuff:16767673,peru:13468991,pink:16761035,plum:14524637,powderblue:11591910,purple:8388736,rebeccapurple:6697881,red:16711680,rosybrown:12357519,royalblue:4286945,saddlebrown:9127187,salmon:16416882,sandybrown:16032864,seagreen:3050327,seashell:16774638,sienna:10506797,silver:12632256,skyblue:8900331,slateblue:6970061,slategray:7372944,slategrey:7372944,snow:16775930,springgreen:65407,steelblue:4620980,tan:13808780,teal:32896,thistle:14204888,tomato:16737095,turquoise:4251856,violet:15631086,wheat:16113331,white:16777215,whitesmoke:16119285,yellow:16776960,yellowgreen:10145074},hn={h:0,s:0,l:0},Na={h:0,s:0,l:0};function Ro(r,e,t){return t<0&&(t+=1),t>1&&(t-=1),t<1/6?r+6*(e-r)*t:t<.5?e:t<2/3?r+6*(e-r)*(2/3-t):r}var me=class{constructor(e,t,i){return this.isColor=!0,this.r=1,this.g=1,this.b=1,this.set(e,t,i)}set(e,t,i){if(t===void 0&&i===void 0){let n=e;n&&n.isColor?this.copy(n):typeof n=="number"?this.setHex(n):typeof n=="string"&&this.setStyle(n)}else this.setRGB(e,t,i);return this}setScalar(e){return this.r=e,this.g=e,this.b=e,this}setHex(e,t=Vt){return e=Math.floor(e),this.r=(e>>16&255)/255,this.g=(e>>8&255)/255,this.b=(255&e)/255,nt.toWorkingColorSpace(this,t),this}setRGB(e,t,i,n=nt.workingColorSpace){return this.r=e,this.g=t,this.b=i,nt.toWorkingColorSpace(this,n),this}setHSL(e,t,i,n=nt.workingColorSpace){if(e=Tl(e,1),t=Ut(t,0,1),i=Ut(i,0,1),t===0)this.r=this.g=this.b=i;else{let a=i<=.5?i*(1+t):i+t-i*t,s=2*i-a;this.r=Ro(s,a,e+1/3),this.g=Ro(s,a,e),this.b=Ro(s,a,e-1/3)}return nt.toWorkingColorSpace(this,n),this}setStyle(e,t=Vt){function i(a){a!==void 0&&parseFloat(a)<1&&console.warn("THREE.Color: Alpha component of "+e+" will be ignored.")}let n;if(n=/^(\w+)\(([^\)]*)\)/.exec(e)){let a,s=n[1],o=n[2];switch(s){case"rgb":case"rgba":if(a=/^\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(o))return i(a[4]),this.setRGB(Math.min(255,parseInt(a[1],10))/255,Math.min(255,parseInt(a[2],10))/255,Math.min(255,parseInt(a[3],10))/255,t);if(a=/^\s*(\d+)\%\s*,\s*(\d+)\%\s*,\s*(\d+)\%\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(o))return i(a[4]),this.setRGB(Math.min(100,parseInt(a[1],10))/100,Math.min(100,parseInt(a[2],10))/100,Math.min(100,parseInt(a[3],10))/100,t);break;case"hsl":case"hsla":if(a=/^\s*(\d*\.?\d+)\s*,\s*(\d*\.?\d+)\%\s*,\s*(\d*\.?\d+)\%\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(o))return i(a[4]),this.setHSL(parseFloat(a[1])/360,parseFloat(a[2])/100,parseFloat(a[3])/100,t);break;default:console.warn("THREE.Color: Unknown color model "+e)}}else if(n=/^\#([A-Fa-f\d]+)$/.exec(e)){let a=n[1],s=a.length;if(s===3)return this.setRGB(parseInt(a.charAt(0),16)/15,parseInt(a.charAt(1),16)/15,parseInt(a.charAt(2),16)/15,t);if(s===6)return this.setHex(parseInt(a,16),t);console.warn("THREE.Color: Invalid hex color "+e)}else if(e&&e.length>0)return this.setColorName(e,t);return this}setColorName(e,t=Vt){let i=Ru[e.toLowerCase()];return i!==void 0?this.setHex(i,t):console.warn("THREE.Color: Unknown color "+e),this}clone(){return new this.constructor(this.r,this.g,this.b)}copy(e){return this.r=e.r,this.g=e.g,this.b=e.b,this}copySRGBToLinear(e){return this.r=Zi(e.r),this.g=Zi(e.g),this.b=Zi(e.b),this}copyLinearToSRGB(e){return this.r=lr(e.r),this.g=lr(e.g),this.b=lr(e.b),this}convertSRGBToLinear(){return this.copySRGBToLinear(this),this}convertLinearToSRGB(){return this.copyLinearToSRGB(this),this}getHex(e=Vt){return nt.fromWorkingColorSpace(Qt.copy(this),e),65536*Math.round(Ut(255*Qt.r,0,255))+256*Math.round(Ut(255*Qt.g,0,255))+Math.round(Ut(255*Qt.b,0,255))}getHexString(e=Vt){return("000000"+this.getHex(e).toString(16)).slice(-6)}getHSL(e,t=nt.workingColorSpace){nt.fromWorkingColorSpace(Qt.copy(this),t);let i=Qt.r,n=Qt.g,a=Qt.b,s=Math.max(i,n,a),o=Math.min(i,n,a),l,c,h=(o+s)/2;if(o===s)l=0,c=0;else{let u=s-o;switch(c=h<=.5?u/(s+o):u/(2-s-o),s){case i:l=(n-a)/u+(n<a?6:0);break;case n:l=(a-i)/u+2;break;case a:l=(i-n)/u+4}l/=6}return e.h=l,e.s=c,e.l=h,e}getRGB(e,t=nt.workingColorSpace){return nt.fromWorkingColorSpace(Qt.copy(this),t),e.r=Qt.r,e.g=Qt.g,e.b=Qt.b,e}getStyle(e=Vt){nt.fromWorkingColorSpace(Qt.copy(this),e);let t=Qt.r,i=Qt.g,n=Qt.b;return e!==Vt?`color(${e} ${t.toFixed(3)} ${i.toFixed(3)} ${n.toFixed(3)})`:`rgb(${Math.round(255*t)},${Math.round(255*i)},${Math.round(255*n)})`}offsetHSL(e,t,i){return this.getHSL(hn),this.setHSL(hn.h+e,hn.s+t,hn.l+i)}add(e){return this.r+=e.r,this.g+=e.g,this.b+=e.b,this}addColors(e,t){return this.r=e.r+t.r,this.g=e.g+t.g,this.b=e.b+t.b,this}addScalar(e){return this.r+=e,this.g+=e,this.b+=e,this}sub(e){return this.r=Math.max(0,this.r-e.r),this.g=Math.max(0,this.g-e.g),this.b=Math.max(0,this.b-e.b),this}multiply(e){return this.r*=e.r,this.g*=e.g,this.b*=e.b,this}multiplyScalar(e){return this.r*=e,this.g*=e,this.b*=e,this}lerp(e,t){return this.r+=(e.r-this.r)*t,this.g+=(e.g-this.g)*t,this.b+=(e.b-this.b)*t,this}lerpColors(e,t,i){return this.r=e.r+(t.r-e.r)*i,this.g=e.g+(t.g-e.g)*i,this.b=e.b+(t.b-e.b)*i,this}lerpHSL(e,t){this.getHSL(hn),e.getHSL(Na);let i=Xr(hn.h,Na.h,t),n=Xr(hn.s,Na.s,t),a=Xr(hn.l,Na.l,t);return this.setHSL(i,n,a),this}setFromVector3(e){return this.r=e.x,this.g=e.y,this.b=e.z,this}applyMatrix3(e){let t=this.r,i=this.g,n=this.b,a=e.elements;return this.r=a[0]*t+a[3]*i+a[6]*n,this.g=a[1]*t+a[4]*i+a[7]*n,this.b=a[2]*t+a[5]*i+a[8]*n,this}equals(e){return e.r===this.r&&e.g===this.g&&e.b===this.b}fromArray(e,t=0){return this.r=e[t],this.g=e[t+1],this.b=e[t+2],this}toArray(e=[],t=0){return e[t]=this.r,e[t+1]=this.g,e[t+2]=this.b,e}fromBufferAttribute(e,t){return this.r=e.getX(t),this.g=e.getY(t),this.b=e.getZ(t),this}toJSON(){return this.getHex()}*[Symbol.iterator](){yield this.r,yield this.g,yield this.b}},Qt=new me;me.NAMES=Ru;var tp=0,zi=class extends mn{static get type(){return"Material"}get type(){return this.constructor.type}set type(e){}constructor(){super(),this.isMaterial=!0,Object.defineProperty(this,"id",{value:tp++}),this.uuid=Oi(),this.name="",this.blending=1,this.side=0,this.vertexColors=!1,this.opacity=1,this.transparent=!1,this.alphaHash=!1,this.blendSrc=jo,this.blendDst=Xo,this.blendEquation=Ji,this.blendSrcAlpha=null,this.blendDstAlpha=null,this.blendEquationAlpha=null,this.blendColor=new me(0,0,0),this.blendAlpha=0,this.depthFunc=3,this.depthTest=!0,this.depthWrite=!0,this.stencilWriteMask=255,this.stencilFunc=519,this.stencilRef=0,this.stencilFuncMask=255,this.stencilFail=qn,this.stencilZFail=qn,this.stencilZPass=qn,this.stencilWrite=!1,this.clippingPlanes=null,this.clipIntersection=!1,this.clipShadows=!1,this.shadowSide=null,this.colorWrite=!0,this.precision=null,this.polygonOffset=!1,this.polygonOffsetFactor=0,this.polygonOffsetUnits=0,this.dithering=!1,this.alphaToCoverage=!1,this.premultipliedAlpha=!1,this.forceSinglePass=!1,this.visible=!0,this.toneMapped=!0,this.userData={},this.version=0,this._alphaTest=0}get alphaTest(){return this._alphaTest}set alphaTest(e){this._alphaTest>0!=e>0&&this.version++,this._alphaTest=e}onBeforeRender(){}onBeforeCompile(){}customProgramCacheKey(){return this.onBeforeCompile.toString()}setValues(e){if(e!==void 0)for(let t in e){let i=e[t];if(i===void 0){console.warn(`THREE.Material: parameter '${t}' has value of undefined.`);continue}let n=this[t];n!==void 0?n&&n.isColor?n.set(i):n&&n.isVector3&&i&&i.isVector3?n.copy(i):this[t]=i:console.warn(`THREE.Material: '${t}' is not a property of THREE.${this.type}.`)}}toJSON(e){let t=e===void 0||typeof e=="string";t&&(e={textures:{},images:{}});let i={metadata:{version:4.6,type:"Material",generator:"Material.toJSON"}};function n(a){let s=[];for(let o in a){let l=a[o];delete l.metadata,s.push(l)}return s}if(i.uuid=this.uuid,i.type=this.type,this.name!==""&&(i.name=this.name),this.color&&this.color.isColor&&(i.color=this.color.getHex()),this.roughness!==void 0&&(i.roughness=this.roughness),this.metalness!==void 0&&(i.metalness=this.metalness),this.sheen!==void 0&&(i.sheen=this.sheen),this.sheenColor&&this.sheenColor.isColor&&(i.sheenColor=this.sheenColor.getHex()),this.sheenRoughness!==void 0&&(i.sheenRoughness=this.sheenRoughness),this.emissive&&this.emissive.isColor&&(i.emissive=this.emissive.getHex()),this.emissiveIntensity!==void 0&&this.emissiveIntensity!==1&&(i.emissiveIntensity=this.emissiveIntensity),this.specular&&this.specular.isColor&&(i.specular=this.specular.getHex()),this.specularIntensity!==void 0&&(i.specularIntensity=this.specularIntensity),this.specularColor&&this.specularColor.isColor&&(i.specularColor=this.specularColor.getHex()),this.shininess!==void 0&&(i.shininess=this.shininess),this.clearcoat!==void 0&&(i.clearcoat=this.clearcoat),this.clearcoatRoughness!==void 0&&(i.clearcoatRoughness=this.clearcoatRoughness),this.clearcoatMap&&this.clearcoatMap.isTexture&&(i.clearcoatMap=this.clearcoatMap.toJSON(e).uuid),this.clearcoatRoughnessMap&&this.clearcoatRoughnessMap.isTexture&&(i.clearcoatRoughnessMap=this.clearcoatRoughnessMap.toJSON(e).uuid),this.clearcoatNormalMap&&this.clearcoatNormalMap.isTexture&&(i.clearcoatNormalMap=this.clearcoatNormalMap.toJSON(e).uuid,i.clearcoatNormalScale=this.clearcoatNormalScale.toArray()),this.dispersion!==void 0&&(i.dispersion=this.dispersion),this.iridescence!==void 0&&(i.iridescence=this.iridescence),this.iridescenceIOR!==void 0&&(i.iridescenceIOR=this.iridescenceIOR),this.iridescenceThicknessRange!==void 0&&(i.iridescenceThicknessRange=this.iridescenceThicknessRange),this.iridescenceMap&&this.iridescenceMap.isTexture&&(i.iridescenceMap=this.iridescenceMap.toJSON(e).uuid),this.iridescenceThicknessMap&&this.iridescenceThicknessMap.isTexture&&(i.iridescenceThicknessMap=this.iridescenceThicknessMap.toJSON(e).uuid),this.anisotropy!==void 0&&(i.anisotropy=this.anisotropy),this.anisotropyRotation!==void 0&&(i.anisotropyRotation=this.anisotropyRotation),this.anisotropyMap&&this.anisotropyMap.isTexture&&(i.anisotropyMap=this.anisotropyMap.toJSON(e).uuid),this.map&&this.map.isTexture&&(i.map=this.map.toJSON(e).uuid),this.matcap&&this.matcap.isTexture&&(i.matcap=this.matcap.toJSON(e).uuid),this.alphaMap&&this.alphaMap.isTexture&&(i.alphaMap=this.alphaMap.toJSON(e).uuid),this.lightMap&&this.lightMap.isTexture&&(i.lightMap=this.lightMap.toJSON(e).uuid,i.lightMapIntensity=this.lightMapIntensity),this.aoMap&&this.aoMap.isTexture&&(i.aoMap=this.aoMap.toJSON(e).uuid,i.aoMapIntensity=this.aoMapIntensity),this.bumpMap&&this.bumpMap.isTexture&&(i.bumpMap=this.bumpMap.toJSON(e).uuid,i.bumpScale=this.bumpScale),this.normalMap&&this.normalMap.isTexture&&(i.normalMap=this.normalMap.toJSON(e).uuid,i.normalMapType=this.normalMapType,i.normalScale=this.normalScale.toArray()),this.displacementMap&&this.displacementMap.isTexture&&(i.displacementMap=this.displacementMap.toJSON(e).uuid,i.displacementScale=this.displacementScale,i.displacementBias=this.displacementBias),this.roughnessMap&&this.roughnessMap.isTexture&&(i.roughnessMap=this.roughnessMap.toJSON(e).uuid),this.metalnessMap&&this.metalnessMap.isTexture&&(i.metalnessMap=this.metalnessMap.toJSON(e).uuid),this.emissiveMap&&this.emissiveMap.isTexture&&(i.emissiveMap=this.emissiveMap.toJSON(e).uuid),this.specularMap&&this.specularMap.isTexture&&(i.specularMap=this.specularMap.toJSON(e).uuid),this.specularIntensityMap&&this.specularIntensityMap.isTexture&&(i.specularIntensityMap=this.specularIntensityMap.toJSON(e).uuid),this.specularColorMap&&this.specularColorMap.isTexture&&(i.specularColorMap=this.specularColorMap.toJSON(e).uuid),this.envMap&&this.envMap.isTexture&&(i.envMap=this.envMap.toJSON(e).uuid,this.combine!==void 0&&(i.combine=this.combine)),this.envMapRotation!==void 0&&(i.envMapRotation=this.envMapRotation.toArray()),this.envMapIntensity!==void 0&&(i.envMapIntensity=this.envMapIntensity),this.reflectivity!==void 0&&(i.reflectivity=this.reflectivity),this.refractionRatio!==void 0&&(i.refractionRatio=this.refractionRatio),this.gradientMap&&this.gradientMap.isTexture&&(i.gradientMap=this.gradientMap.toJSON(e).uuid),this.transmission!==void 0&&(i.transmission=this.transmission),this.transmissionMap&&this.transmissionMap.isTexture&&(i.transmissionMap=this.transmissionMap.toJSON(e).uuid),this.thickness!==void 0&&(i.thickness=this.thickness),this.thicknessMap&&this.thicknessMap.isTexture&&(i.thicknessMap=this.thicknessMap.toJSON(e).uuid),this.attenuationDistance!==void 0&&this.attenuationDistance!==1/0&&(i.attenuationDistance=this.attenuationDistance),this.attenuationColor!==void 0&&(i.attenuationColor=this.attenuationColor.getHex()),this.size!==void 0&&(i.size=this.size),this.shadowSide!==null&&(i.shadowSide=this.shadowSide),this.sizeAttenuation!==void 0&&(i.sizeAttenuation=this.sizeAttenuation),this.blending!==1&&(i.blending=this.blending),this.side!==0&&(i.side=this.side),this.vertexColors===!0&&(i.vertexColors=!0),this.opacity<1&&(i.opacity=this.opacity),this.transparent===!0&&(i.transparent=!0),this.blendSrc!==jo&&(i.blendSrc=this.blendSrc),this.blendDst!==Xo&&(i.blendDst=this.blendDst),this.blendEquation!==Ji&&(i.blendEquation=this.blendEquation),this.blendSrcAlpha!==null&&(i.blendSrcAlpha=this.blendSrcAlpha),this.blendDstAlpha!==null&&(i.blendDstAlpha=this.blendDstAlpha),this.blendEquationAlpha!==null&&(i.blendEquationAlpha=this.blendEquationAlpha),this.blendColor&&this.blendColor.isColor&&(i.blendColor=this.blendColor.getHex()),this.blendAlpha!==0&&(i.blendAlpha=this.blendAlpha),this.depthFunc!==3&&(i.depthFunc=this.depthFunc),this.depthTest===!1&&(i.depthTest=this.depthTest),this.depthWrite===!1&&(i.depthWrite=this.depthWrite),this.colorWrite===!1&&(i.colorWrite=this.colorWrite),this.stencilWriteMask!==255&&(i.stencilWriteMask=this.stencilWriteMask),this.stencilFunc!==519&&(i.stencilFunc=this.stencilFunc),this.stencilRef!==0&&(i.stencilRef=this.stencilRef),this.stencilFuncMask!==255&&(i.stencilFuncMask=this.stencilFuncMask),this.stencilFail!==qn&&(i.stencilFail=this.stencilFail),this.stencilZFail!==qn&&(i.stencilZFail=this.stencilZFail),this.stencilZPass!==qn&&(i.stencilZPass=this.stencilZPass),this.stencilWrite===!0&&(i.stencilWrite=this.stencilWrite),this.rotation!==void 0&&this.rotation!==0&&(i.rotation=this.rotation),this.polygonOffset===!0&&(i.polygonOffset=!0),this.polygonOffsetFactor!==0&&(i.polygonOffsetFactor=this.polygonOffsetFactor),this.polygonOffsetUnits!==0&&(i.polygonOffsetUnits=this.polygonOffsetUnits),this.linewidth!==void 0&&this.linewidth!==1&&(i.linewidth=this.linewidth),this.dashSize!==void 0&&(i.dashSize=this.dashSize),this.gapSize!==void 0&&(i.gapSize=this.gapSize),this.scale!==void 0&&(i.scale=this.scale),this.dithering===!0&&(i.dithering=!0),this.alphaTest>0&&(i.alphaTest=this.alphaTest),this.alphaHash===!0&&(i.alphaHash=!0),this.alphaToCoverage===!0&&(i.alphaToCoverage=!0),this.premultipliedAlpha===!0&&(i.premultipliedAlpha=!0),this.forceSinglePass===!0&&(i.forceSinglePass=!0),this.wireframe===!0&&(i.wireframe=!0),this.wireframeLinewidth>1&&(i.wireframeLinewidth=this.wireframeLinewidth),this.wireframeLinecap!=="round"&&(i.wireframeLinecap=this.wireframeLinecap),this.wireframeLinejoin!=="round"&&(i.wireframeLinejoin=this.wireframeLinejoin),this.flatShading===!0&&(i.flatShading=!0),this.visible===!1&&(i.visible=!1),this.toneMapped===!1&&(i.toneMapped=!1),this.fog===!1&&(i.fog=!1),Object.keys(this.userData).length>0&&(i.userData=this.userData),t){let a=n(e.textures),s=n(e.images);a.length>0&&(i.textures=a),s.length>0&&(i.images=s)}return i}clone(){return new this.constructor().copy(this)}copy(e){this.name=e.name,this.blending=e.blending,this.side=e.side,this.vertexColors=e.vertexColors,this.opacity=e.opacity,this.transparent=e.transparent,this.blendSrc=e.blendSrc,this.blendDst=e.blendDst,this.blendEquation=e.blendEquation,this.blendSrcAlpha=e.blendSrcAlpha,this.blendDstAlpha=e.blendDstAlpha,this.blendEquationAlpha=e.blendEquationAlpha,this.blendColor.copy(e.blendColor),this.blendAlpha=e.blendAlpha,this.depthFunc=e.depthFunc,this.depthTest=e.depthTest,this.depthWrite=e.depthWrite,this.stencilWriteMask=e.stencilWriteMask,this.stencilFunc=e.stencilFunc,this.stencilRef=e.stencilRef,this.stencilFuncMask=e.stencilFuncMask,this.stencilFail=e.stencilFail,this.stencilZFail=e.stencilZFail,this.stencilZPass=e.stencilZPass,this.stencilWrite=e.stencilWrite;let t=e.clippingPlanes,i=null;if(t!==null){let n=t.length;i=new Array(n);for(let a=0;a!==n;++a)i[a]=t[a].clone()}return this.clippingPlanes=i,this.clipIntersection=e.clipIntersection,this.clipShadows=e.clipShadows,this.shadowSide=e.shadowSide,this.colorWrite=e.colorWrite,this.precision=e.precision,this.polygonOffset=e.polygonOffset,this.polygonOffsetFactor=e.polygonOffsetFactor,this.polygonOffsetUnits=e.polygonOffsetUnits,this.dithering=e.dithering,this.alphaTest=e.alphaTest,this.alphaHash=e.alphaHash,this.alphaToCoverage=e.alphaToCoverage,this.premultipliedAlpha=e.premultipliedAlpha,this.forceSinglePass=e.forceSinglePass,this.visible=e.visible,this.toneMapped=e.toneMapped,this.userData=JSON.parse(JSON.stringify(e.userData)),this}dispose(){this.dispatchEvent({type:"dispose"})}set needsUpdate(e){e===!0&&this.version++}onBuild(){console.warn("Material: onBuild() has been removed.")}},At=class extends zi{static get type(){return"MeshBasicMaterial"}constructor(e){super(),this.isMeshBasicMaterial=!0,this.color=new me(16777215),this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.specularMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new ci,this.combine=0,this.reflectivity=1,this.refractionRatio=.98,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.lightMap=e.lightMap,this.lightMapIntensity=e.lightMapIntensity,this.aoMap=e.aoMap,this.aoMapIntensity=e.aoMapIntensity,this.specularMap=e.specularMap,this.alphaMap=e.alphaMap,this.envMap=e.envMap,this.envMapRotation.copy(e.envMapRotation),this.combine=e.combine,this.reflectivity=e.reflectivity,this.refractionRatio=e.refractionRatio,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.wireframeLinecap=e.wireframeLinecap,this.wireframeLinejoin=e.wireframeLinejoin,this.fog=e.fog,this}},Am=ip();function ip(){let r=new ArrayBuffer(4),e=new Float32Array(r),t=new Uint32Array(r),i=new Uint32Array(512),n=new Uint32Array(512);for(let l=0;l<256;++l){let c=l-127;c<-27?(i[l]=0,i[256|l]=32768,n[l]=24,n[256|l]=24):c<-14?(i[l]=1024>>-c-14,i[256|l]=1024>>-c-14|32768,n[l]=-c-1,n[256|l]=-c-1):c<=15?(i[l]=c+15<<10,i[256|l]=c+15<<10|32768,n[l]=13,n[256|l]=13):c<128?(i[l]=31744,i[256|l]=64512,n[l]=24,n[256|l]=24):(i[l]=31744,i[256|l]=64512,n[l]=13,n[256|l]=13)}let a=new Uint32Array(2048),s=new Uint32Array(64),o=new Uint32Array(64);for(let l=1;l<1024;++l){let c=l<<13,h=0;for(;!(8388608&c);)c<<=1,h-=8388608;c&=-8388609,h+=947912704,a[l]=c|h}for(let l=1024;l<2048;++l)a[l]=939524096+(l-1024<<13);for(let l=1;l<31;++l)s[l]=l<<23;s[31]=1199570944,s[32]=2147483648;for(let l=33;l<63;++l)s[l]=2147483648+(l-32<<23);s[63]=3347054592;for(let l=1;l<64;++l)l!==32&&(o[l]=1024);return{floatView:e,uint32View:t,baseTable:i,shiftTable:n,mantissaTable:a,exponentTable:s,offsetTable:o}}var It=new E,Oa=new le,Tt=class{constructor(e,t,i=!1){if(Array.isArray(e))throw new TypeError("THREE.BufferAttribute: array should be a Typed Array.");this.isBufferAttribute=!0,this.name="",this.array=e,this.itemSize=t,this.count=e!==void 0?e.length/t:0,this.normalized=i,this.usage=wl,this.updateRanges=[],this.gpuType=Ui,this.version=0}onUploadCallback(){}set needsUpdate(e){e===!0&&this.version++}setUsage(e){return this.usage=e,this}addUpdateRange(e,t){this.updateRanges.push({start:e,count:t})}clearUpdateRanges(){this.updateRanges.length=0}copy(e){return this.name=e.name,this.array=new e.array.constructor(e.array),this.itemSize=e.itemSize,this.count=e.count,this.normalized=e.normalized,this.usage=e.usage,this.gpuType=e.gpuType,this}copyAt(e,t,i){e*=this.itemSize,i*=t.itemSize;for(let n=0,a=this.itemSize;n<a;n++)this.array[e+n]=t.array[i+n];return this}copyArray(e){return this.array.set(e),this}applyMatrix3(e){if(this.itemSize===2)for(let t=0,i=this.count;t<i;t++)Oa.fromBufferAttribute(this,t),Oa.applyMatrix3(e),this.setXY(t,Oa.x,Oa.y);else if(this.itemSize===3)for(let t=0,i=this.count;t<i;t++)It.fromBufferAttribute(this,t),It.applyMatrix3(e),this.setXYZ(t,It.x,It.y,It.z);return this}applyMatrix4(e){for(let t=0,i=this.count;t<i;t++)It.fromBufferAttribute(this,t),It.applyMatrix4(e),this.setXYZ(t,It.x,It.y,It.z);return this}applyNormalMatrix(e){for(let t=0,i=this.count;t<i;t++)It.fromBufferAttribute(this,t),It.applyNormalMatrix(e),this.setXYZ(t,It.x,It.y,It.z);return this}transformDirection(e){for(let t=0,i=this.count;t<i;t++)It.fromBufferAttribute(this,t),It.transformDirection(e),this.setXYZ(t,It.x,It.y,It.z);return this}set(e,t=0){return this.array.set(e,t),this}getComponent(e,t){let i=this.array[e*this.itemSize+t];return this.normalized&&(i=Si(i,this.array)),i}setComponent(e,t,i){return this.normalized&&(i=lt(i,this.array)),this.array[e*this.itemSize+t]=i,this}getX(e){let t=this.array[e*this.itemSize];return this.normalized&&(t=Si(t,this.array)),t}setX(e,t){return this.normalized&&(t=lt(t,this.array)),this.array[e*this.itemSize]=t,this}getY(e){let t=this.array[e*this.itemSize+1];return this.normalized&&(t=Si(t,this.array)),t}setY(e,t){return this.normalized&&(t=lt(t,this.array)),this.array[e*this.itemSize+1]=t,this}getZ(e){let t=this.array[e*this.itemSize+2];return this.normalized&&(t=Si(t,this.array)),t}setZ(e,t){return this.normalized&&(t=lt(t,this.array)),this.array[e*this.itemSize+2]=t,this}getW(e){let t=this.array[e*this.itemSize+3];return this.normalized&&(t=Si(t,this.array)),t}setW(e,t){return this.normalized&&(t=lt(t,this.array)),this.array[e*this.itemSize+3]=t,this}setXY(e,t,i){return e*=this.itemSize,this.normalized&&(t=lt(t,this.array),i=lt(i,this.array)),this.array[e+0]=t,this.array[e+1]=i,this}setXYZ(e,t,i,n){return e*=this.itemSize,this.normalized&&(t=lt(t,this.array),i=lt(i,this.array),n=lt(n,this.array)),this.array[e+0]=t,this.array[e+1]=i,this.array[e+2]=n,this}setXYZW(e,t,i,n,a){return e*=this.itemSize,this.normalized&&(t=lt(t,this.array),i=lt(i,this.array),n=lt(n,this.array),a=lt(a,this.array)),this.array[e+0]=t,this.array[e+1]=i,this.array[e+2]=n,this.array[e+3]=a,this}onUpload(e){return this.onUploadCallback=e,this}clone(){return new this.constructor(this.array,this.itemSize).copy(this)}toJSON(){let e={itemSize:this.itemSize,type:this.array.constructor.name,array:Array.from(this.array),normalized:this.normalized};return this.name!==""&&(e.name=this.name),this.usage!==wl&&(e.usage=this.usage),e}};var vs=class extends Tt{constructor(e,t,i){super(new Uint16Array(e),t,i)}};var bs=class extends Tt{constructor(e,t,i){super(new Uint32Array(e),t,i)}};var Ie=class extends Tt{constructor(e,t,i){super(new Float32Array(e),t,i)}},np=0,fi=new We,Co=new Nt,er=new E,si=new Ri,Fr=new Ri,Gt=new E,at=class r extends mn{constructor(){super(),this.isBufferGeometry=!0,Object.defineProperty(this,"id",{value:np++}),this.uuid=Oi(),this.name="",this.type="BufferGeometry",this.index=null,this.indirect=null,this.attributes={},this.morphAttributes={},this.morphTargetsRelative=!1,this.groups=[],this.boundingBox=null,this.boundingSphere=null,this.drawRange={start:0,count:1/0},this.userData={}}getIndex(){return this.index}setIndex(e){return Array.isArray(e)?this.index=new(Au(e)?bs:vs)(e,1):this.index=e,this}setIndirect(e){return this.indirect=e,this}getIndirect(){return this.indirect}getAttribute(e){return this.attributes[e]}setAttribute(e,t){return this.attributes[e]=t,this}deleteAttribute(e){return delete this.attributes[e],this}hasAttribute(e){return this.attributes[e]!==void 0}addGroup(e,t,i=0){this.groups.push({start:e,count:t,materialIndex:i})}clearGroups(){this.groups=[]}setDrawRange(e,t){this.drawRange.start=e,this.drawRange.count=t}applyMatrix4(e){let t=this.attributes.position;t!==void 0&&(t.applyMatrix4(e),t.needsUpdate=!0);let i=this.attributes.normal;if(i!==void 0){let a=new Xe().getNormalMatrix(e);i.applyNormalMatrix(a),i.needsUpdate=!0}let n=this.attributes.tangent;return n!==void 0&&(n.transformDirection(e),n.needsUpdate=!0),this.boundingBox!==null&&this.computeBoundingBox(),this.boundingSphere!==null&&this.computeBoundingSphere(),this}applyQuaternion(e){return fi.makeRotationFromQuaternion(e),this.applyMatrix4(fi),this}rotateX(e){return fi.makeRotationX(e),this.applyMatrix4(fi),this}rotateY(e){return fi.makeRotationY(e),this.applyMatrix4(fi),this}rotateZ(e){return fi.makeRotationZ(e),this.applyMatrix4(fi),this}translate(e,t,i){return fi.makeTranslation(e,t,i),this.applyMatrix4(fi),this}scale(e,t,i){return fi.makeScale(e,t,i),this.applyMatrix4(fi),this}lookAt(e){return Co.lookAt(e),Co.updateMatrix(),this.applyMatrix4(Co.matrix),this}center(){return this.computeBoundingBox(),this.boundingBox.getCenter(er).negate(),this.translate(er.x,er.y,er.z),this}setFromPoints(e){let t=this.getAttribute("position");if(t===void 0){let i=[];for(let n=0,a=e.length;n<a;n++){let s=e[n];i.push(s.x,s.y,s.z||0)}this.setAttribute("position",new Ie(i,3))}else{for(let i=0,n=t.count;i<n;i++){let a=e[i];t.setXYZ(i,a.x,a.y,a.z||0)}e.length>t.count&&console.warn("THREE.BufferGeometry: Buffer size too small for points data. Use .dispose() and create a new geometry."),t.needsUpdate=!0}return this}computeBoundingBox(){this.boundingBox===null&&(this.boundingBox=new Ri);let e=this.attributes.position,t=this.morphAttributes.position;if(e&&e.isGLBufferAttribute)return console.error("THREE.BufferGeometry.computeBoundingBox(): GLBufferAttribute requires a manual bounding box.",this),void this.boundingBox.set(new E(-1/0,-1/0,-1/0),new E(1/0,1/0,1/0));if(e!==void 0){if(this.boundingBox.setFromBufferAttribute(e),t)for(let i=0,n=t.length;i<n;i++){let a=t[i];si.setFromBufferAttribute(a),this.morphTargetsRelative?(Gt.addVectors(this.boundingBox.min,si.min),this.boundingBox.expandByPoint(Gt),Gt.addVectors(this.boundingBox.max,si.max),this.boundingBox.expandByPoint(Gt)):(this.boundingBox.expandByPoint(si.min),this.boundingBox.expandByPoint(si.max))}}else this.boundingBox.makeEmpty();(isNaN(this.boundingBox.min.x)||isNaN(this.boundingBox.min.y)||isNaN(this.boundingBox.min.z))&&console.error('THREE.BufferGeometry.computeBoundingBox(): Computed min/max have NaN values. The "position" attribute is likely to have NaN values.',this)}computeBoundingSphere(){this.boundingSphere===null&&(this.boundingSphere=new li);let e=this.attributes.position,t=this.morphAttributes.position;if(e&&e.isGLBufferAttribute)return console.error("THREE.BufferGeometry.computeBoundingSphere(): GLBufferAttribute requires a manual bounding sphere.",this),void this.boundingSphere.set(new E,1/0);if(e){let i=this.boundingSphere.center;if(si.setFromBufferAttribute(e),t)for(let a=0,s=t.length;a<s;a++){let o=t[a];Fr.setFromBufferAttribute(o),this.morphTargetsRelative?(Gt.addVectors(si.min,Fr.min),si.expandByPoint(Gt),Gt.addVectors(si.max,Fr.max),si.expandByPoint(Gt)):(si.expandByPoint(Fr.min),si.expandByPoint(Fr.max))}si.getCenter(i);let n=0;for(let a=0,s=e.count;a<s;a++)Gt.fromBufferAttribute(e,a),n=Math.max(n,i.distanceToSquared(Gt));if(t)for(let a=0,s=t.length;a<s;a++){let o=t[a],l=this.morphTargetsRelative;for(let c=0,h=o.count;c<h;c++)Gt.fromBufferAttribute(o,c),l&&(er.fromBufferAttribute(e,c),Gt.add(er)),n=Math.max(n,i.distanceToSquared(Gt))}this.boundingSphere.radius=Math.sqrt(n),isNaN(this.boundingSphere.radius)&&console.error('THREE.BufferGeometry.computeBoundingSphere(): Computed radius is NaN. The "position" attribute is likely to have NaN values.',this)}}computeTangents(){let e=this.index,t=this.attributes;if(e===null||t.position===void 0||t.normal===void 0||t.uv===void 0)return void console.error("THREE.BufferGeometry: .computeTangents() failed. Missing required attributes (index, position, normal or uv)");let i=t.position,n=t.normal,a=t.uv;this.hasAttribute("tangent")===!1&&this.setAttribute("tangent",new Tt(new Float32Array(4*i.count),4));let s=this.getAttribute("tangent"),o=[],l=[];for(let D=0;D<i.count;D++)o[D]=new E,l[D]=new E;let c=new E,h=new E,u=new E,d=new le,p=new le,f=new le,x=new E,m=new E;function v(D,O,B){c.fromBufferAttribute(i,D),h.fromBufferAttribute(i,O),u.fromBufferAttribute(i,B),d.fromBufferAttribute(a,D),p.fromBufferAttribute(a,O),f.fromBufferAttribute(a,B),h.sub(c),u.sub(c),p.sub(d),f.sub(d);let V=1/(p.x*f.y-f.x*p.y);isFinite(V)&&(x.copy(h).multiplyScalar(f.y).addScaledVector(u,-p.y).multiplyScalar(V),m.copy(u).multiplyScalar(p.x).addScaledVector(h,-f.x).multiplyScalar(V),o[D].add(x),o[O].add(x),o[B].add(x),l[D].add(m),l[O].add(m),l[B].add(m))}let g=this.groups;g.length===0&&(g=[{start:0,count:e.count}]);for(let D=0,O=g.length;D<O;++D){let B=g[D],V=B.start;for(let G=V,j=V+B.count;G<j;G+=3)v(e.getX(G+0),e.getX(G+1),e.getX(G+2))}let b=new E,_=new E,w=new E,T=new E;function P(D){w.fromBufferAttribute(n,D),T.copy(w);let O=o[D];b.copy(O),b.sub(w.multiplyScalar(w.dot(O))).normalize(),_.crossVectors(T,O);let B=_.dot(l[D])<0?-1:1;s.setXYZW(D,b.x,b.y,b.z,B)}for(let D=0,O=g.length;D<O;++D){let B=g[D],V=B.start;for(let G=V,j=V+B.count;G<j;G+=3)P(e.getX(G+0)),P(e.getX(G+1)),P(e.getX(G+2))}}computeVertexNormals(){let e=this.index,t=this.getAttribute("position");if(t!==void 0){let i=this.getAttribute("normal");if(i===void 0)i=new Tt(new Float32Array(3*t.count),3),this.setAttribute("normal",i);else for(let d=0,p=i.count;d<p;d++)i.setXYZ(d,0,0,0);let n=new E,a=new E,s=new E,o=new E,l=new E,c=new E,h=new E,u=new E;if(e)for(let d=0,p=e.count;d<p;d+=3){let f=e.getX(d+0),x=e.getX(d+1),m=e.getX(d+2);n.fromBufferAttribute(t,f),a.fromBufferAttribute(t,x),s.fromBufferAttribute(t,m),h.subVectors(s,a),u.subVectors(n,a),h.cross(u),o.fromBufferAttribute(i,f),l.fromBufferAttribute(i,x),c.fromBufferAttribute(i,m),o.add(h),l.add(h),c.add(h),i.setXYZ(f,o.x,o.y,o.z),i.setXYZ(x,l.x,l.y,l.z),i.setXYZ(m,c.x,c.y,c.z)}else for(let d=0,p=t.count;d<p;d+=3)n.fromBufferAttribute(t,d+0),a.fromBufferAttribute(t,d+1),s.fromBufferAttribute(t,d+2),h.subVectors(s,a),u.subVectors(n,a),h.cross(u),i.setXYZ(d+0,h.x,h.y,h.z),i.setXYZ(d+1,h.x,h.y,h.z),i.setXYZ(d+2,h.x,h.y,h.z);this.normalizeNormals(),i.needsUpdate=!0}}normalizeNormals(){let e=this.attributes.normal;for(let t=0,i=e.count;t<i;t++)Gt.fromBufferAttribute(e,t),Gt.normalize(),e.setXYZ(t,Gt.x,Gt.y,Gt.z)}toNonIndexed(){function e(o,l){let c=o.array,h=o.itemSize,u=o.normalized,d=new c.constructor(l.length*h),p=0,f=0;for(let x=0,m=l.length;x<m;x++){p=o.isInterleavedBufferAttribute?l[x]*o.data.stride+o.offset:l[x]*h;for(let v=0;v<h;v++)d[f++]=c[p++]}return new Tt(d,h,u)}if(this.index===null)return console.warn("THREE.BufferGeometry.toNonIndexed(): BufferGeometry is already non-indexed."),this;let t=new r,i=this.index.array,n=this.attributes;for(let o in n){let l=e(n[o],i);t.setAttribute(o,l)}let a=this.morphAttributes;for(let o in a){let l=[],c=a[o];for(let h=0,u=c.length;h<u;h++){let d=e(c[h],i);l.push(d)}t.morphAttributes[o]=l}t.morphTargetsRelative=this.morphTargetsRelative;let s=this.groups;for(let o=0,l=s.length;o<l;o++){let c=s[o];t.addGroup(c.start,c.count,c.materialIndex)}return t}toJSON(){let e={metadata:{version:4.6,type:"BufferGeometry",generator:"BufferGeometry.toJSON"}};if(e.uuid=this.uuid,e.type=this.type,this.name!==""&&(e.name=this.name),Object.keys(this.userData).length>0&&(e.userData=this.userData),this.parameters!==void 0){let l=this.parameters;for(let c in l)l[c]!==void 0&&(e[c]=l[c]);return e}e.data={attributes:{}};let t=this.index;t!==null&&(e.data.index={type:t.array.constructor.name,array:Array.prototype.slice.call(t.array)});let i=this.attributes;for(let l in i){let c=i[l];e.data.attributes[l]=c.toJSON(e.data)}let n={},a=!1;for(let l in this.morphAttributes){let c=this.morphAttributes[l],h=[];for(let u=0,d=c.length;u<d;u++){let p=c[u];h.push(p.toJSON(e.data))}h.length>0&&(n[l]=h,a=!0)}a&&(e.data.morphAttributes=n,e.data.morphTargetsRelative=this.morphTargetsRelative);let s=this.groups;s.length>0&&(e.data.groups=JSON.parse(JSON.stringify(s)));let o=this.boundingSphere;return o!==null&&(e.data.boundingSphere={center:o.center.toArray(),radius:o.radius}),e}clone(){return new this.constructor().copy(this)}copy(e){this.index=null,this.attributes={},this.morphAttributes={},this.groups=[],this.boundingBox=null,this.boundingSphere=null;let t={};this.name=e.name;let i=e.index;i!==null&&this.setIndex(i.clone(t));let n=e.attributes;for(let c in n){let h=n[c];this.setAttribute(c,h.clone(t))}let a=e.morphAttributes;for(let c in a){let h=[],u=a[c];for(let d=0,p=u.length;d<p;d++)h.push(u[d].clone(t));this.morphAttributes[c]=h}this.morphTargetsRelative=e.morphTargetsRelative;let s=e.groups;for(let c=0,h=s.length;c<h;c++){let u=s[c];this.addGroup(u.start,u.count,u.materialIndex)}let o=e.boundingBox;o!==null&&(this.boundingBox=o.clone());let l=e.boundingSphere;return l!==null&&(this.boundingSphere=l.clone()),this.drawRange.start=e.drawRange.start,this.drawRange.count=e.drawRange.count,this.userData=e.userData,this}dispose(){this.dispatchEvent({type:"dispose"})}},_h=new We,An=new gr,za=new li,yh=new E,Fa=new E,Ba=new E,Ga=new E,Po=new E,Va=new E,Mh=new E,Ha=new E,Oe=class extends Nt{constructor(e=new at,t=new At){super(),this.isMesh=!0,this.type="Mesh",this.geometry=e,this.material=t,this.updateMorphTargets()}copy(e,t){return super.copy(e,t),e.morphTargetInfluences!==void 0&&(this.morphTargetInfluences=e.morphTargetInfluences.slice()),e.morphTargetDictionary!==void 0&&(this.morphTargetDictionary=Object.assign({},e.morphTargetDictionary)),this.material=Array.isArray(e.material)?e.material.slice():e.material,this.geometry=e.geometry,this}updateMorphTargets(){let e=this.geometry.morphAttributes,t=Object.keys(e);if(t.length>0){let i=e[t[0]];if(i!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let n=0,a=i.length;n<a;n++){let s=i[n].name||String(n);this.morphTargetInfluences.push(0),this.morphTargetDictionary[s]=n}}}}getVertexPosition(e,t){let i=this.geometry,n=i.attributes.position,a=i.morphAttributes.position,s=i.morphTargetsRelative;t.fromBufferAttribute(n,e);let o=this.morphTargetInfluences;if(a&&o){Va.set(0,0,0);for(let l=0,c=a.length;l<c;l++){let h=o[l],u=a[l];h!==0&&(Po.fromBufferAttribute(u,e),s?Va.addScaledVector(Po,h):Va.addScaledVector(Po.sub(t),h))}t.add(Va)}return t}raycast(e,t){let i=this.geometry,n=this.material,a=this.matrixWorld;if(n!==void 0){if(i.boundingSphere===null&&i.computeBoundingSphere(),za.copy(i.boundingSphere),za.applyMatrix4(a),An.copy(e.ray).recast(e.near),za.containsPoint(An.origin)===!1&&(An.intersectSphere(za,yh)===null||An.origin.distanceToSquared(yh)>(e.far-e.near)**2))return;_h.copy(a).invert(),An.copy(e.ray).applyMatrix4(_h),i.boundingBox!==null&&An.intersectsBox(i.boundingBox)===!1||this._computeIntersections(e,t,An)}}_computeIntersections(e,t,i){let n,a=this.geometry,s=this.material,o=a.index,l=a.attributes.position,c=a.attributes.uv,h=a.attributes.uv1,u=a.attributes.normal,d=a.groups,p=a.drawRange;if(o!==null)if(Array.isArray(s))for(let f=0,x=d.length;f<x;f++){let m=d[f],v=s[m.materialIndex];for(let g=Math.max(m.start,p.start),b=Math.min(o.count,Math.min(m.start+m.count,p.start+p.count));g<b;g+=3)n=qa(this,v,e,i,c,h,u,o.getX(g),o.getX(g+1),o.getX(g+2)),n&&(n.faceIndex=Math.floor(g/3),n.face.materialIndex=m.materialIndex,t.push(n))}else for(let f=Math.max(0,p.start),x=Math.min(o.count,p.start+p.count);f<x;f+=3)n=qa(this,s,e,i,c,h,u,o.getX(f),o.getX(f+1),o.getX(f+2)),n&&(n.faceIndex=Math.floor(f/3),t.push(n));else if(l!==void 0)if(Array.isArray(s))for(let f=0,x=d.length;f<x;f++){let m=d[f],v=s[m.materialIndex];for(let g=Math.max(m.start,p.start),b=Math.min(l.count,Math.min(m.start+m.count,p.start+p.count));g<b;g+=3)n=qa(this,v,e,i,c,h,u,g,g+1,g+2),n&&(n.faceIndex=Math.floor(g/3),n.face.materialIndex=m.materialIndex,t.push(n))}else for(let f=Math.max(0,p.start),x=Math.min(l.count,p.start+p.count);f<x;f+=3)n=qa(this,s,e,i,c,h,u,f,f+1,f+2),n&&(n.faceIndex=Math.floor(f/3),t.push(n))}};function qa(r,e,t,i,n,a,s,o,l,c){r.getVertexPosition(o,Fa),r.getVertexPosition(l,Ba),r.getVertexPosition(c,Ga);let h=(function(u,d,p,f,x,m,v,g){let b;if(b=d.side===1?f.intersectTriangle(v,m,x,!0,g):f.intersectTriangle(x,m,v,d.side===0,g),b===null)return null;Ha.copy(g),Ha.applyMatrix4(u.matrixWorld);let _=p.ray.origin.distanceTo(Ha);return _<p.near||_>p.far?null:{distance:_,point:Ha.clone(),object:u}})(r,e,t,i,Fa,Ba,Ga,Mh);if(h){let u=new E;dn.getBarycoord(Mh,Fa,Ba,Ga,u),n&&(h.uv=dn.getInterpolatedAttribute(n,o,l,c,u,new le)),a&&(h.uv1=dn.getInterpolatedAttribute(a,o,l,c,u,new le)),s&&(h.normal=dn.getInterpolatedAttribute(s,o,l,c,u,new E),h.normal.dot(i.direction)>0&&h.normal.multiplyScalar(-1));let d={a:o,b:l,c,normal:new E,materialIndex:0};dn.getNormal(Fa,Ba,Ga,d.normal),h.face=d,h.barycoord=u}return h}var Rt=class r extends at{constructor(e=1,t=1,i=1,n=1,a=1,s=1){super(),this.type="BoxGeometry",this.parameters={width:e,height:t,depth:i,widthSegments:n,heightSegments:a,depthSegments:s};let o=this;n=Math.floor(n),a=Math.floor(a),s=Math.floor(s);let l=[],c=[],h=[],u=[],d=0,p=0;function f(x,m,v,g,b,_,w,T,P,D,O){let B=_/P,V=w/D,G=_/2,j=w/2,q=T/2,te=P+1,ie=D+1,ue=0,oe=0,ne=new E;for(let Pe=0;Pe<ie;Pe++){let ee=Pe*V-j;for(let pe=0;pe<te;pe++){let Te=pe*B-G;ne[x]=Te*g,ne[m]=ee*b,ne[v]=q,c.push(ne.x,ne.y,ne.z),ne[x]=0,ne[m]=0,ne[v]=T>0?1:-1,h.push(ne.x,ne.y,ne.z),u.push(pe/P),u.push(1-Pe/D),ue+=1}}for(let Pe=0;Pe<D;Pe++)for(let ee=0;ee<P;ee++){let pe=d+ee+te*Pe,Te=d+ee+te*(Pe+1),ce=d+(ee+1)+te*(Pe+1),de=d+(ee+1)+te*Pe;l.push(pe,Te,de),l.push(Te,ce,de),oe+=6}o.addGroup(p,oe,O),p+=oe,d+=ue}f("z","y","x",-1,-1,i,t,e,s,a,0),f("z","y","x",1,-1,i,t,-e,s,a,1),f("x","z","y",1,1,e,i,t,n,s,2),f("x","z","y",1,-1,e,i,-t,n,s,3),f("x","y","z",1,-1,e,t,i,n,a,4),f("x","y","z",-1,-1,e,t,-i,n,a,5),this.setIndex(l),this.setAttribute("position",new Ie(c,3)),this.setAttribute("normal",new Ie(h,3)),this.setAttribute("uv",new Ie(u,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new r(e.width,e.height,e.depth,e.widthSegments,e.heightSegments,e.depthSegments)}};function vr(r){let e={};for(let t in r){e[t]={};for(let i in r[t]){let n=r[t][i];n&&(n.isColor||n.isMatrix3||n.isMatrix4||n.isVector2||n.isVector3||n.isVector4||n.isTexture||n.isQuaternion)?n.isRenderTargetTexture?(console.warn("UniformsUtils: Textures of render targets cannot be cloned via cloneUniforms() or mergeUniforms()."),e[t][i]=null):e[t][i]=n.clone():Array.isArray(n)?e[t][i]=n.slice():e[t][i]=n}}return e}function ni(r){let e={};for(let t=0;t<r.length;t++){let i=vr(r[t]);for(let n in i)e[n]=i[n]}return e}function Cu(r){let e=r.getRenderTarget();return e===null?r.outputColorSpace:e.isXRRenderTarget===!0?e.texture.colorSpace:nt.workingColorSpace}var rp={clone:vr,merge:ni},Kt=class extends zi{static get type(){return"ShaderMaterial"}constructor(e){super(),this.isShaderMaterial=!0,this.defines={},this.uniforms={},this.uniformsGroups=[],this.vertexShader=`void main() {
	gl_Position = projectionMatrix * modelViewMatrix * vec4( position, 1.0 );
}`,this.fragmentShader=`void main() {
	gl_FragColor = vec4( 1.0, 0.0, 0.0, 1.0 );
}`,this.linewidth=1,this.wireframe=!1,this.wireframeLinewidth=1,this.fog=!1,this.lights=!1,this.clipping=!1,this.forceSinglePass=!0,this.extensions={clipCullDistance:!1,multiDraw:!1},this.defaultAttributeValues={color:[1,1,1],uv:[0,0],uv1:[0,0]},this.index0AttributeName=void 0,this.uniformsNeedUpdate=!1,this.glslVersion=null,e!==void 0&&this.setValues(e)}copy(e){return super.copy(e),this.fragmentShader=e.fragmentShader,this.vertexShader=e.vertexShader,this.uniforms=vr(e.uniforms),this.uniformsGroups=(function(t){let i=[];for(let n=0;n<t.length;n++)i.push(t[n].clone());return i})(e.uniformsGroups),this.defines=Object.assign({},e.defines),this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.fog=e.fog,this.lights=e.lights,this.clipping=e.clipping,this.extensions=Object.assign({},e.extensions),this.glslVersion=e.glslVersion,this}toJSON(e){let t=super.toJSON(e);t.glslVersion=this.glslVersion,t.uniforms={};for(let n in this.uniforms){let a=this.uniforms[n].value;a&&a.isTexture?t.uniforms[n]={type:"t",value:a.toJSON(e).uuid}:a&&a.isColor?t.uniforms[n]={type:"c",value:a.getHex()}:a&&a.isVector2?t.uniforms[n]={type:"v2",value:a.toArray()}:a&&a.isVector3?t.uniforms[n]={type:"v3",value:a.toArray()}:a&&a.isVector4?t.uniforms[n]={type:"v4",value:a.toArray()}:a&&a.isMatrix3?t.uniforms[n]={type:"m3",value:a.toArray()}:a&&a.isMatrix4?t.uniforms[n]={type:"m4",value:a.toArray()}:t.uniforms[n]={value:a}}Object.keys(this.defines).length>0&&(t.defines=this.defines),t.vertexShader=this.vertexShader,t.fragmentShader=this.fragmentShader,t.lights=this.lights,t.clipping=this.clipping;let i={};for(let n in this.extensions)this.extensions[n]===!0&&(i[n]=!0);return Object.keys(i).length>0&&(t.extensions=i),t}},ta=class extends Nt{constructor(){super(),this.isCamera=!0,this.type="Camera",this.matrixWorldInverse=new We,this.projectionMatrix=new We,this.projectionMatrixInverse=new We,this.coordinateSystem=fr}copy(e,t){return super.copy(e,t),this.matrixWorldInverse.copy(e.matrixWorldInverse),this.projectionMatrix.copy(e.projectionMatrix),this.projectionMatrixInverse.copy(e.projectionMatrixInverse),this.coordinateSystem=e.coordinateSystem,this}getWorldDirection(e){return super.getWorldDirection(e).negate()}updateMatrixWorld(e){super.updateMatrixWorld(e),this.matrixWorldInverse.copy(this.matrixWorld).invert()}updateWorldMatrix(e,t){super.updateWorldMatrix(e,t),this.matrixWorldInverse.copy(this.matrixWorld).invert()}clone(){return new this.constructor().copy(this)}},un=new E,Sh=new le,wh=new le,Xt=class extends ta{constructor(e=50,t=1,i=.1,n=2e3){super(),this.isPerspectiveCamera=!0,this.type="PerspectiveCamera",this.fov=e,this.zoom=1,this.near=i,this.far=n,this.focus=10,this.aspect=t,this.view=null,this.filmGauge=35,this.filmOffset=0,this.updateProjectionMatrix()}copy(e,t){return super.copy(e,t),this.fov=e.fov,this.zoom=e.zoom,this.near=e.near,this.far=e.far,this.focus=e.focus,this.aspect=e.aspect,this.view=e.view===null?null:Object.assign({},e.view),this.filmGauge=e.filmGauge,this.filmOffset=e.filmOffset,this}setFocalLength(e){let t=.5*this.getFilmHeight()/e;this.fov=2*mr*Math.atan(t),this.updateProjectionMatrix()}getFocalLength(){let e=Math.tan(.5*or*this.fov);return .5*this.getFilmHeight()/e}getEffectiveFOV(){return 2*mr*Math.atan(Math.tan(.5*or*this.fov)/this.zoom)}getFilmWidth(){return this.filmGauge*Math.min(this.aspect,1)}getFilmHeight(){return this.filmGauge/Math.max(this.aspect,1)}getViewBounds(e,t,i){un.set(-1,-1,.5).applyMatrix4(this.projectionMatrixInverse),t.set(un.x,un.y).multiplyScalar(-e/un.z),un.set(1,1,.5).applyMatrix4(this.projectionMatrixInverse),i.set(un.x,un.y).multiplyScalar(-e/un.z)}getViewSize(e,t){return this.getViewBounds(e,Sh,wh),t.subVectors(wh,Sh)}setViewOffset(e,t,i,n,a,s){this.aspect=e/t,this.view===null&&(this.view={enabled:!0,fullWidth:1,fullHeight:1,offsetX:0,offsetY:0,width:1,height:1}),this.view.enabled=!0,this.view.fullWidth=e,this.view.fullHeight=t,this.view.offsetX=i,this.view.offsetY=n,this.view.width=a,this.view.height=s,this.updateProjectionMatrix()}clearViewOffset(){this.view!==null&&(this.view.enabled=!1),this.updateProjectionMatrix()}updateProjectionMatrix(){let e=this.near,t=e*Math.tan(.5*or*this.fov)/this.zoom,i=2*t,n=this.aspect*i,a=-.5*n,s=this.view;if(this.view!==null&&this.view.enabled){let l=s.fullWidth,c=s.fullHeight;a+=s.offsetX*n/l,t-=s.offsetY*i/c,n*=s.width/l,i*=s.height/c}let o=this.filmOffset;o!==0&&(a+=e*o/this.getFilmWidth()),this.projectionMatrix.makePerspective(a,a+n,t,t-i,e,this.far,this.coordinateSystem),this.projectionMatrixInverse.copy(this.projectionMatrix).invert()}toJSON(e){let t=super.toJSON(e);return t.object.fov=this.fov,t.object.zoom=this.zoom,t.object.near=this.near,t.object.far=this.far,t.object.focus=this.focus,t.object.aspect=this.aspect,this.view!==null&&(t.object.view=Object.assign({},this.view)),t.object.filmGauge=this.filmGauge,t.object.filmOffset=this.filmOffset,t}},tr=-90,Cl=class extends Nt{constructor(e,t,i){super(),this.type="CubeCamera",this.renderTarget=i,this.coordinateSystem=null,this.activeMipmapLevel=0;let n=new Xt(tr,1,e,t);n.layers=this.layers,this.add(n);let a=new Xt(tr,1,e,t);a.layers=this.layers,this.add(a);let s=new Xt(tr,1,e,t);s.layers=this.layers,this.add(s);let o=new Xt(tr,1,e,t);o.layers=this.layers,this.add(o);let l=new Xt(tr,1,e,t);l.layers=this.layers,this.add(l);let c=new Xt(tr,1,e,t);c.layers=this.layers,this.add(c)}updateCoordinateSystem(){let e=this.coordinateSystem,t=this.children.concat(),[i,n,a,s,o,l]=t;for(let c of t)this.remove(c);if(e===fr)i.up.set(0,1,0),i.lookAt(1,0,0),n.up.set(0,1,0),n.lookAt(-1,0,0),a.up.set(0,0,-1),a.lookAt(0,1,0),s.up.set(0,0,1),s.lookAt(0,-1,0),o.up.set(0,1,0),o.lookAt(0,0,1),l.up.set(0,1,0),l.lookAt(0,0,-1);else{if(e!==ps)throw new Error("THREE.CubeCamera.updateCoordinateSystem(): Invalid coordinate system: "+e);i.up.set(0,-1,0),i.lookAt(-1,0,0),n.up.set(0,-1,0),n.lookAt(1,0,0),a.up.set(0,0,1),a.lookAt(0,1,0),s.up.set(0,0,-1),s.lookAt(0,-1,0),o.up.set(0,-1,0),o.lookAt(0,0,1),l.up.set(0,-1,0),l.lookAt(0,0,-1)}for(let c of t)this.add(c),c.updateMatrixWorld()}update(e,t){this.parent===null&&this.updateMatrixWorld();let{renderTarget:i,activeMipmapLevel:n}=this;this.coordinateSystem!==e.coordinateSystem&&(this.coordinateSystem=e.coordinateSystem,this.updateCoordinateSystem());let[a,s,o,l,c,h]=this.children,u=e.getRenderTarget(),d=e.getActiveCubeFace(),p=e.getActiveMipmapLevel(),f=e.xr.enabled;e.xr.enabled=!1;let x=i.texture.generateMipmaps;i.texture.generateMipmaps=!1,e.setRenderTarget(i,0,n),e.render(t,a),e.setRenderTarget(i,1,n),e.render(t,s),e.setRenderTarget(i,2,n),e.render(t,o),e.setRenderTarget(i,3,n),e.render(t,l),e.setRenderTarget(i,4,n),e.render(t,c),i.texture.generateMipmaps=x,e.setRenderTarget(i,5,n),e.render(t,h),e.setRenderTarget(u,d,p),e.xr.enabled=f,i.texture.needsPMREMUpdate=!0}},xs=class extends ri{constructor(e,t,i,n,a,s,o,l,c,h){super(e=e!==void 0?e:[],t=t!==void 0?t:hr,i,n,a,s,o,l,c,h),this.isCubeTexture=!0,this.flipY=!1}get images(){return this.image}set images(e){this.image=e}},Pl=class extends Ai{constructor(e=1,t={}){super(e,e,t),this.isWebGLCubeRenderTarget=!0;let i={width:e,height:e,depth:1},n=[i,i,i,i,i,i];this.texture=new xs(n,t.mapping,t.wrapS,t.wrapT,t.magFilter,t.minFilter,t.format,t.type,t.anisotropy,t.colorSpace),this.texture.isRenderTargetTexture=!0,this.texture.generateMipmaps=t.generateMipmaps!==void 0&&t.generateMipmaps,this.texture.minFilter=t.minFilter!==void 0?t.minFilter:wi}fromEquirectangularTexture(e,t){this.texture.type=t.type,this.texture.colorSpace=t.colorSpace,this.texture.generateMipmaps=t.generateMipmaps,this.texture.minFilter=t.minFilter,this.texture.magFilter=t.magFilter;let i={uniforms:{tEquirect:{value:null}},vertexShader:`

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
			`},n=new Rt(5,5,5),a=new Kt({name:"CubemapFromEquirect",uniforms:vr(i.uniforms),vertexShader:i.vertexShader,fragmentShader:i.fragmentShader,side:1,blending:0});a.uniforms.tEquirect.value=t;let s=new Oe(n,a),o=t.minFilter;return t.minFilter===ar&&(t.minFilter=wi),new Cl(1,10,this).update(e,s),t.minFilter=o,s.geometry.dispose(),s.material.dispose(),this}clear(e,t,i,n){let a=e.getRenderTarget();for(let s=0;s<6;s++)e.setRenderTarget(this,s),e.clear(t,i,n);e.setRenderTarget(a)}},Lo=new E,ap=new E,sp=new Xe,Yi=class{constructor(e=new E(1,0,0),t=0){this.isPlane=!0,this.normal=e,this.constant=t}set(e,t){return this.normal.copy(e),this.constant=t,this}setComponents(e,t,i,n){return this.normal.set(e,t,i),this.constant=n,this}setFromNormalAndCoplanarPoint(e,t){return this.normal.copy(e),this.constant=-t.dot(this.normal),this}setFromCoplanarPoints(e,t,i){let n=Lo.subVectors(i,t).cross(ap.subVectors(e,t)).normalize();return this.setFromNormalAndCoplanarPoint(n,e),this}copy(e){return this.normal.copy(e.normal),this.constant=e.constant,this}normalize(){let e=1/this.normal.length();return this.normal.multiplyScalar(e),this.constant*=e,this}negate(){return this.constant*=-1,this.normal.negate(),this}distanceToPoint(e){return this.normal.dot(e)+this.constant}distanceToSphere(e){return this.distanceToPoint(e.center)-e.radius}projectPoint(e,t){return t.copy(e).addScaledVector(this.normal,-this.distanceToPoint(e))}intersectLine(e,t){let i=e.delta(Lo),n=this.normal.dot(i);if(n===0)return this.distanceToPoint(e.start)===0?t.copy(e.start):null;let a=-(e.start.dot(this.normal)+this.constant)/n;return a<0||a>1?null:t.copy(e.start).addScaledVector(i,a)}intersectsLine(e){let t=this.distanceToPoint(e.start),i=this.distanceToPoint(e.end);return t<0&&i>0||i<0&&t>0}intersectsBox(e){return e.intersectsPlane(this)}intersectsSphere(e){return e.intersectsPlane(this)}coplanarPoint(e){return e.copy(this.normal).multiplyScalar(-this.constant)}applyMatrix4(e,t){let i=t||sp.getNormalMatrix(e),n=this.coplanarPoint(Lo).applyMatrix4(e),a=this.normal.applyMatrix3(i).normalize();return this.constant=-n.dot(a),this}translate(e){return this.constant-=e.dot(this.normal),this}equals(e){return e.normal.equals(this.normal)&&e.constant===this.constant}clone(){return new this.constructor().copy(this)}},Rn=new li,Wa=new E,br=class{constructor(e=new Yi,t=new Yi,i=new Yi,n=new Yi,a=new Yi,s=new Yi){this.planes=[e,t,i,n,a,s]}set(e,t,i,n,a,s){let o=this.planes;return o[0].copy(e),o[1].copy(t),o[2].copy(i),o[3].copy(n),o[4].copy(a),o[5].copy(s),this}copy(e){let t=this.planes;for(let i=0;i<6;i++)t[i].copy(e.planes[i]);return this}setFromProjectionMatrix(e,t=2e3){let i=this.planes,n=e.elements,a=n[0],s=n[1],o=n[2],l=n[3],c=n[4],h=n[5],u=n[6],d=n[7],p=n[8],f=n[9],x=n[10],m=n[11],v=n[12],g=n[13],b=n[14],_=n[15];if(i[0].setComponents(l-a,d-c,m-p,_-v).normalize(),i[1].setComponents(l+a,d+c,m+p,_+v).normalize(),i[2].setComponents(l+s,d+h,m+f,_+g).normalize(),i[3].setComponents(l-s,d-h,m-f,_-g).normalize(),i[4].setComponents(l-o,d-u,m-x,_-b).normalize(),t===fr)i[5].setComponents(l+o,d+u,m+x,_+b).normalize();else{if(t!==ps)throw new Error("THREE.Frustum.setFromProjectionMatrix(): Invalid coordinate system: "+t);i[5].setComponents(o,u,x,b).normalize()}return this}intersectsObject(e){if(e.boundingSphere!==void 0)e.boundingSphere===null&&e.computeBoundingSphere(),Rn.copy(e.boundingSphere).applyMatrix4(e.matrixWorld);else{let t=e.geometry;t.boundingSphere===null&&t.computeBoundingSphere(),Rn.copy(t.boundingSphere).applyMatrix4(e.matrixWorld)}return this.intersectsSphere(Rn)}intersectsSprite(e){return Rn.center.set(0,0,0),Rn.radius=.7071067811865476,Rn.applyMatrix4(e.matrixWorld),this.intersectsSphere(Rn)}intersectsSphere(e){let t=this.planes,i=e.center,n=-e.radius;for(let a=0;a<6;a++)if(t[a].distanceToPoint(i)<n)return!1;return!0}intersectsBox(e){let t=this.planes;for(let i=0;i<6;i++){let n=t[i];if(Wa.x=n.normal.x>0?e.max.x:e.min.x,Wa.y=n.normal.y>0?e.max.y:e.min.y,Wa.z=n.normal.z>0?e.max.z:e.min.z,n.distanceToPoint(Wa)<0)return!1}return!0}containsPoint(e){let t=this.planes;for(let i=0;i<6;i++)if(t[i].distanceToPoint(e)<0)return!1;return!0}clone(){return new this.constructor().copy(this)}};function Pu(){let r=null,e=!1,t=null,i=null;function n(a,s){t(a,s),i=r.requestAnimationFrame(n)}return{start:function(){e!==!0&&t!==null&&(i=r.requestAnimationFrame(n),e=!0)},stop:function(){r.cancelAnimationFrame(i),e=!1},setAnimationLoop:function(a){t=a},setContext:function(a){r=a}}}function op(r){let e=new WeakMap;return{get:function(t){return t.isInterleavedBufferAttribute&&(t=t.data),e.get(t)},remove:function(t){t.isInterleavedBufferAttribute&&(t=t.data);let i=e.get(t);i&&(r.deleteBuffer(i.buffer),e.delete(t))},update:function(t,i){if(t.isInterleavedBufferAttribute&&(t=t.data),t.isGLBufferAttribute){let a=e.get(t);return void((!a||a.version<t.version)&&e.set(t,{buffer:t.buffer,type:t.type,bytesPerElement:t.elementSize,version:t.version}))}let n=e.get(t);if(n===void 0)e.set(t,(function(a,s){let o=a.array,l=a.usage,c=o.byteLength,h=r.createBuffer(),u;if(r.bindBuffer(s,h),r.bufferData(s,o,l),a.onUploadCallback(),o instanceof Float32Array)u=r.FLOAT;else if(o instanceof Uint16Array)u=a.isFloat16BufferAttribute?r.HALF_FLOAT:r.UNSIGNED_SHORT;else if(o instanceof Int16Array)u=r.SHORT;else if(o instanceof Uint32Array)u=r.UNSIGNED_INT;else if(o instanceof Int32Array)u=r.INT;else if(o instanceof Int8Array)u=r.BYTE;else if(o instanceof Uint8Array)u=r.UNSIGNED_BYTE;else{if(!(o instanceof Uint8ClampedArray))throw new Error("THREE.WebGLAttributes: Unsupported buffer data format: "+o);u=r.UNSIGNED_BYTE}return{buffer:h,type:u,bytesPerElement:o.BYTES_PER_ELEMENT,version:a.version,size:c}})(t,i));else if(n.version<t.version){if(n.size!==t.array.byteLength)throw new Error("THREE.WebGLAttributes: The size of the buffer attribute's array buffer does not match the original size. Resizing buffer attributes is not supported.");(function(a,s,o){let l=s.array,c=s.updateRanges;if(r.bindBuffer(o,a),c.length===0)r.bufferSubData(o,0,l);else{c.sort(((u,d)=>u.start-d.start));let h=0;for(let u=1;u<c.length;u++){let d=c[h],p=c[u];p.start<=d.start+d.count+1?d.count=Math.max(d.count,p.start+p.count-d.start):(++h,c[h]=p)}c.length=h+1;for(let u=0,d=c.length;u<d;u++){let p=c[u];r.bufferSubData(o,p.start*l.BYTES_PER_ELEMENT,l,p.start,p.count)}s.clearUpdateRanges()}s.onUploadCallback()})(n.buffer,t,i),n.version=t.version}}}}var Ct=class r extends at{constructor(e=1,t=1,i=1,n=1){super(),this.type="PlaneGeometry",this.parameters={width:e,height:t,widthSegments:i,heightSegments:n};let a=e/2,s=t/2,o=Math.floor(i),l=Math.floor(n),c=o+1,h=l+1,u=e/o,d=t/l,p=[],f=[],x=[],m=[];for(let v=0;v<h;v++){let g=v*d-s;for(let b=0;b<c;b++){let _=b*u-a;f.push(_,-g,0),x.push(0,0,1),m.push(b/o),m.push(1-v/l)}}for(let v=0;v<l;v++)for(let g=0;g<o;g++){let b=g+c*v,_=g+c*(v+1),w=g+1+c*(v+1),T=g+1+c*v;p.push(b,_,T),p.push(_,w,T)}this.setIndex(p),this.setAttribute("position",new Ie(f,3)),this.setAttribute("normal",new Ie(x,3)),this.setAttribute("uv",new Ie(m,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new r(e.width,e.height,e.widthSegments,e.heightSegments)}},Ye={alphahash_fragment:`#ifdef USE_ALPHAHASH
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
}`},xe={common:{diffuse:{value:new me(16777215)},opacity:{value:1},map:{value:null},mapTransform:{value:new Xe},alphaMap:{value:null},alphaMapTransform:{value:new Xe},alphaTest:{value:0}},specularmap:{specularMap:{value:null},specularMapTransform:{value:new Xe}},envmap:{envMap:{value:null},envMapRotation:{value:new Xe},flipEnvMap:{value:-1},reflectivity:{value:1},ior:{value:1.5},refractionRatio:{value:.98}},aomap:{aoMap:{value:null},aoMapIntensity:{value:1},aoMapTransform:{value:new Xe}},lightmap:{lightMap:{value:null},lightMapIntensity:{value:1},lightMapTransform:{value:new Xe}},bumpmap:{bumpMap:{value:null},bumpMapTransform:{value:new Xe},bumpScale:{value:1}},normalmap:{normalMap:{value:null},normalMapTransform:{value:new Xe},normalScale:{value:new le(1,1)}},displacementmap:{displacementMap:{value:null},displacementMapTransform:{value:new Xe},displacementScale:{value:1},displacementBias:{value:0}},emissivemap:{emissiveMap:{value:null},emissiveMapTransform:{value:new Xe}},metalnessmap:{metalnessMap:{value:null},metalnessMapTransform:{value:new Xe}},roughnessmap:{roughnessMap:{value:null},roughnessMapTransform:{value:new Xe}},gradientmap:{gradientMap:{value:null}},fog:{fogDensity:{value:25e-5},fogNear:{value:1},fogFar:{value:2e3},fogColor:{value:new me(16777215)}},lights:{ambientLightColor:{value:[]},lightProbe:{value:[]},directionalLights:{value:[],properties:{direction:{},color:{}}},directionalLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{}}},directionalShadowMap:{value:[]},directionalShadowMatrix:{value:[]},spotLights:{value:[],properties:{color:{},position:{},direction:{},distance:{},coneCos:{},penumbraCos:{},decay:{}}},spotLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{}}},spotLightMap:{value:[]},spotShadowMap:{value:[]},spotLightMatrix:{value:[]},pointLights:{value:[],properties:{color:{},position:{},decay:{},distance:{}}},pointLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{},shadowCameraNear:{},shadowCameraFar:{}}},pointShadowMap:{value:[]},pointShadowMatrix:{value:[]},hemisphereLights:{value:[],properties:{direction:{},skyColor:{},groundColor:{}}},rectAreaLights:{value:[],properties:{color:{},position:{},width:{},height:{}}},ltc_1:{value:null},ltc_2:{value:null}},points:{diffuse:{value:new me(16777215)},opacity:{value:1},size:{value:1},scale:{value:1},map:{value:null},alphaMap:{value:null},alphaMapTransform:{value:new Xe},alphaTest:{value:0},uvTransform:{value:new Xe}},sprite:{diffuse:{value:new me(16777215)},opacity:{value:1},center:{value:new le(.5,.5)},rotation:{value:0},map:{value:null},mapTransform:{value:new Xe},alphaMap:{value:null},alphaMapTransform:{value:new Xe},alphaTest:{value:0}}},ki={basic:{uniforms:ni([xe.common,xe.specularmap,xe.envmap,xe.aomap,xe.lightmap,xe.fog]),vertexShader:Ye.meshbasic_vert,fragmentShader:Ye.meshbasic_frag},lambert:{uniforms:ni([xe.common,xe.specularmap,xe.envmap,xe.aomap,xe.lightmap,xe.emissivemap,xe.bumpmap,xe.normalmap,xe.displacementmap,xe.fog,xe.lights,{emissive:{value:new me(0)}}]),vertexShader:Ye.meshlambert_vert,fragmentShader:Ye.meshlambert_frag},phong:{uniforms:ni([xe.common,xe.specularmap,xe.envmap,xe.aomap,xe.lightmap,xe.emissivemap,xe.bumpmap,xe.normalmap,xe.displacementmap,xe.fog,xe.lights,{emissive:{value:new me(0)},specular:{value:new me(1118481)},shininess:{value:30}}]),vertexShader:Ye.meshphong_vert,fragmentShader:Ye.meshphong_frag},standard:{uniforms:ni([xe.common,xe.envmap,xe.aomap,xe.lightmap,xe.emissivemap,xe.bumpmap,xe.normalmap,xe.displacementmap,xe.roughnessmap,xe.metalnessmap,xe.fog,xe.lights,{emissive:{value:new me(0)},roughness:{value:1},metalness:{value:0},envMapIntensity:{value:1}}]),vertexShader:Ye.meshphysical_vert,fragmentShader:Ye.meshphysical_frag},toon:{uniforms:ni([xe.common,xe.aomap,xe.lightmap,xe.emissivemap,xe.bumpmap,xe.normalmap,xe.displacementmap,xe.gradientmap,xe.fog,xe.lights,{emissive:{value:new me(0)}}]),vertexShader:Ye.meshtoon_vert,fragmentShader:Ye.meshtoon_frag},matcap:{uniforms:ni([xe.common,xe.bumpmap,xe.normalmap,xe.displacementmap,xe.fog,{matcap:{value:null}}]),vertexShader:Ye.meshmatcap_vert,fragmentShader:Ye.meshmatcap_frag},points:{uniforms:ni([xe.points,xe.fog]),vertexShader:Ye.points_vert,fragmentShader:Ye.points_frag},dashed:{uniforms:ni([xe.common,xe.fog,{scale:{value:1},dashSize:{value:1},totalSize:{value:2}}]),vertexShader:Ye.linedashed_vert,fragmentShader:Ye.linedashed_frag},depth:{uniforms:ni([xe.common,xe.displacementmap]),vertexShader:Ye.depth_vert,fragmentShader:Ye.depth_frag},normal:{uniforms:ni([xe.common,xe.bumpmap,xe.normalmap,xe.displacementmap,{opacity:{value:1}}]),vertexShader:Ye.meshnormal_vert,fragmentShader:Ye.meshnormal_frag},sprite:{uniforms:ni([xe.sprite,xe.fog]),vertexShader:Ye.sprite_vert,fragmentShader:Ye.sprite_frag},background:{uniforms:{uvTransform:{value:new Xe},t2D:{value:null},backgroundIntensity:{value:1}},vertexShader:Ye.background_vert,fragmentShader:Ye.background_frag},backgroundCube:{uniforms:{envMap:{value:null},flipEnvMap:{value:-1},backgroundBlurriness:{value:0},backgroundIntensity:{value:1},backgroundRotation:{value:new Xe}},vertexShader:Ye.backgroundCube_vert,fragmentShader:Ye.backgroundCube_frag},cube:{uniforms:{tCube:{value:null},tFlip:{value:-1},opacity:{value:1}},vertexShader:Ye.cube_vert,fragmentShader:Ye.cube_frag},equirect:{uniforms:{tEquirect:{value:null}},vertexShader:Ye.equirect_vert,fragmentShader:Ye.equirect_frag},distanceRGBA:{uniforms:ni([xe.common,xe.displacementmap,{referencePosition:{value:new E},nearDistance:{value:1},farDistance:{value:1e3}}]),vertexShader:Ye.distanceRGBA_vert,fragmentShader:Ye.distanceRGBA_frag},shadow:{uniforms:ni([xe.lights,xe.fog,{color:{value:new me(0)},opacity:{value:1}}]),vertexShader:Ye.shadow_vert,fragmentShader:Ye.shadow_frag}};ki.physical={uniforms:ni([ki.standard.uniforms,{clearcoat:{value:0},clearcoatMap:{value:null},clearcoatMapTransform:{value:new Xe},clearcoatNormalMap:{value:null},clearcoatNormalMapTransform:{value:new Xe},clearcoatNormalScale:{value:new le(1,1)},clearcoatRoughness:{value:0},clearcoatRoughnessMap:{value:null},clearcoatRoughnessMapTransform:{value:new Xe},dispersion:{value:0},iridescence:{value:0},iridescenceMap:{value:null},iridescenceMapTransform:{value:new Xe},iridescenceIOR:{value:1.3},iridescenceThicknessMinimum:{value:100},iridescenceThicknessMaximum:{value:400},iridescenceThicknessMap:{value:null},iridescenceThicknessMapTransform:{value:new Xe},sheen:{value:0},sheenColor:{value:new me(0)},sheenColorMap:{value:null},sheenColorMapTransform:{value:new Xe},sheenRoughness:{value:1},sheenRoughnessMap:{value:null},sheenRoughnessMapTransform:{value:new Xe},transmission:{value:0},transmissionMap:{value:null},transmissionMapTransform:{value:new Xe},transmissionSamplerSize:{value:new le},transmissionSamplerMap:{value:null},thickness:{value:0},thicknessMap:{value:null},thicknessMapTransform:{value:new Xe},attenuationDistance:{value:0},attenuationColor:{value:new me(0)},specularColor:{value:new me(1,1,1)},specularColorMap:{value:null},specularColorMapTransform:{value:new Xe},specularIntensity:{value:1},specularIntensityMap:{value:null},specularIntensityMapTransform:{value:new Xe},anisotropyVector:{value:new le},anisotropyMap:{value:null},anisotropyMapTransform:{value:new Xe}}]),vertexShader:Ye.meshphysical_vert,fragmentShader:Ye.meshphysical_frag};var ja={r:0,b:0,g:0},Cn=new ci,lp=new We;function cp(r,e,t,i,n,a,s){let o=new me(0),l,c,h=a===!0?0:1,u=null,d=0,p=null;function f(m){let v=m.isScene===!0?m.background:null;return v&&v.isTexture&&(v=(m.backgroundBlurriness>0?t:e).get(v)),v}function x(m,v){m.getRGB(ja,Cu(r)),i.buffers.color.setClear(ja.r,ja.g,ja.b,v,s)}return{getClearColor:function(){return o},setClearColor:function(m,v=1){o.set(m),h=v,x(o,h)},getClearAlpha:function(){return h},setClearAlpha:function(m){h=m,x(o,h)},render:function(m){let v=!1,g=f(m);g===null?x(o,h):g&&g.isColor&&(x(g,1),v=!0);let b=r.xr.getEnvironmentBlendMode();b==="additive"?i.buffers.color.setClear(0,0,0,1,s):b==="alpha-blend"&&i.buffers.color.setClear(0,0,0,0,s),(r.autoClear||v)&&(i.buffers.depth.setTest(!0),i.buffers.depth.setMask(!0),i.buffers.color.setMask(!0),r.clear(r.autoClearColor,r.autoClearDepth,r.autoClearStencil))},addToRenderList:function(m,v){let g=f(v);g&&(g.isCubeTexture||g.mapping===Gs)?(c===void 0&&(c=new Oe(new Rt(1,1,1),new Kt({name:"BackgroundCubeMaterial",uniforms:vr(ki.backgroundCube.uniforms),vertexShader:ki.backgroundCube.vertexShader,fragmentShader:ki.backgroundCube.fragmentShader,side:1,depthTest:!1,depthWrite:!1,fog:!1})),c.geometry.deleteAttribute("normal"),c.geometry.deleteAttribute("uv"),c.onBeforeRender=function(b,_,w){this.matrixWorld.copyPosition(w.matrixWorld)},Object.defineProperty(c.material,"envMap",{get:function(){return this.uniforms.envMap.value}}),n.update(c)),Cn.copy(v.backgroundRotation),Cn.x*=-1,Cn.y*=-1,Cn.z*=-1,g.isCubeTexture&&g.isRenderTargetTexture===!1&&(Cn.y*=-1,Cn.z*=-1),c.material.uniforms.envMap.value=g,c.material.uniforms.flipEnvMap.value=g.isCubeTexture&&g.isRenderTargetTexture===!1?-1:1,c.material.uniforms.backgroundBlurriness.value=v.backgroundBlurriness,c.material.uniforms.backgroundIntensity.value=v.backgroundIntensity,c.material.uniforms.backgroundRotation.value.setFromMatrix4(lp.makeRotationFromEuler(Cn)),c.material.toneMapped=nt.getTransfer(g.colorSpace)!==ht,u===g&&d===g.version&&p===r.toneMapping||(c.material.needsUpdate=!0,u=g,d=g.version,p=r.toneMapping),c.layers.enableAll(),m.unshift(c,c.geometry,c.material,0,0,null)):g&&g.isTexture&&(l===void 0&&(l=new Oe(new Ct(2,2),new Kt({name:"BackgroundMaterial",uniforms:vr(ki.background.uniforms),vertexShader:ki.background.vertexShader,fragmentShader:ki.background.fragmentShader,side:0,depthTest:!1,depthWrite:!1,fog:!1})),l.geometry.deleteAttribute("normal"),Object.defineProperty(l.material,"map",{get:function(){return this.uniforms.t2D.value}}),n.update(l)),l.material.uniforms.t2D.value=g,l.material.uniforms.backgroundIntensity.value=v.backgroundIntensity,l.material.toneMapped=nt.getTransfer(g.colorSpace)!==ht,g.matrixAutoUpdate===!0&&g.updateMatrix(),l.material.uniforms.uvTransform.value.copy(g.matrix),u===g&&d===g.version&&p===r.toneMapping||(l.material.needsUpdate=!0,u=g,d=g.version,p=r.toneMapping),l.layers.enableAll(),m.unshift(l,l.geometry,l.material,0,0,null))}}}function hp(r,e){let t=r.getParameter(r.MAX_VERTEX_ATTRIBS),i={},n=c(null),a=n,s=!1;function o(v){return r.bindVertexArray(v)}function l(v){return r.deleteVertexArray(v)}function c(v){let g=[],b=[],_=[];for(let w=0;w<t;w++)g[w]=0,b[w]=0,_[w]=0;return{geometry:null,program:null,wireframe:!1,newAttributes:g,enabledAttributes:b,attributeDivisors:_,object:v,attributes:{},index:null}}function h(){let v=a.newAttributes;for(let g=0,b=v.length;g<b;g++)v[g]=0}function u(v){d(v,0)}function d(v,g){let b=a.newAttributes,_=a.enabledAttributes,w=a.attributeDivisors;b[v]=1,_[v]===0&&(r.enableVertexAttribArray(v),_[v]=1),w[v]!==g&&(r.vertexAttribDivisor(v,g),w[v]=g)}function p(){let v=a.newAttributes,g=a.enabledAttributes;for(let b=0,_=g.length;b<_;b++)g[b]!==v[b]&&(r.disableVertexAttribArray(b),g[b]=0)}function f(v,g,b,_,w,T,P){P===!0?r.vertexAttribIPointer(v,g,b,w,T):r.vertexAttribPointer(v,g,b,_,w,T)}function x(){m(),s=!0,a!==n&&(a=n,o(a.object))}function m(){n.geometry=null,n.program=null,n.wireframe=!1}return{setup:function(v,g,b,_,w){let T=!1,P=(function(D,O,B){let V=B.wireframe===!0,G=i[D.id];G===void 0&&(G={},i[D.id]=G);let j=G[O.id];j===void 0&&(j={},G[O.id]=j);let q=j[V];return q===void 0&&(q=c(r.createVertexArray()),j[V]=q),q})(_,b,g);a!==P&&(a=P,o(a.object)),T=(function(D,O,B,V){let G=a.attributes,j=O.attributes,q=0,te=B.getAttributes();for(let ie in te)if(te[ie].location>=0){let ue=G[ie],oe=j[ie];if(oe===void 0&&(ie==="instanceMatrix"&&D.instanceMatrix&&(oe=D.instanceMatrix),ie==="instanceColor"&&D.instanceColor&&(oe=D.instanceColor)),ue===void 0||ue.attribute!==oe||oe&&ue.data!==oe.data)return!0;q++}return a.attributesNum!==q||a.index!==V})(v,_,b,w),T&&(function(D,O,B,V){let G={},j=O.attributes,q=0,te=B.getAttributes();for(let ie in te)if(te[ie].location>=0){let ue=j[ie];ue===void 0&&(ie==="instanceMatrix"&&D.instanceMatrix&&(ue=D.instanceMatrix),ie==="instanceColor"&&D.instanceColor&&(ue=D.instanceColor));let oe={};oe.attribute=ue,ue&&ue.data&&(oe.data=ue.data),G[ie]=oe,q++}a.attributes=G,a.attributesNum=q,a.index=V})(v,_,b,w),w!==null&&e.update(w,r.ELEMENT_ARRAY_BUFFER),(T||s)&&(s=!1,(function(D,O,B,V){h();let G=V.attributes,j=B.getAttributes(),q=O.defaultAttributeValues;for(let te in j){let ie=j[te];if(ie.location>=0){let ue=G[te];if(ue===void 0&&(te==="instanceMatrix"&&D.instanceMatrix&&(ue=D.instanceMatrix),te==="instanceColor"&&D.instanceColor&&(ue=D.instanceColor)),ue!==void 0){let oe=ue.normalized,ne=ue.itemSize,Pe=e.get(ue);if(Pe===void 0)continue;let ee=Pe.buffer,pe=Pe.type,Te=Pe.bytesPerElement,ce=pe===r.INT||pe===r.UNSIGNED_INT||ue.gpuType===Sc;if(ue.isInterleavedBufferAttribute){let de=ue.data,S=de.stride,y=ue.offset;if(de.isInstancedInterleavedBuffer){for(let I=0;I<ie.locationSize;I++)d(ie.location+I,de.meshPerAttribute);D.isInstancedMesh!==!0&&V._maxInstanceCount===void 0&&(V._maxInstanceCount=de.meshPerAttribute*de.count)}else for(let I=0;I<ie.locationSize;I++)u(ie.location+I);r.bindBuffer(r.ARRAY_BUFFER,ee);for(let I=0;I<ie.locationSize;I++)f(ie.location+I,ne/ie.locationSize,pe,oe,S*Te,(y+ne/ie.locationSize*I)*Te,ce)}else{if(ue.isInstancedBufferAttribute){for(let de=0;de<ie.locationSize;de++)d(ie.location+de,ue.meshPerAttribute);D.isInstancedMesh!==!0&&V._maxInstanceCount===void 0&&(V._maxInstanceCount=ue.meshPerAttribute*ue.count)}else for(let de=0;de<ie.locationSize;de++)u(ie.location+de);r.bindBuffer(r.ARRAY_BUFFER,ee);for(let de=0;de<ie.locationSize;de++)f(ie.location+de,ne/ie.locationSize,pe,oe,ne*Te,ne/ie.locationSize*de*Te,ce)}}else if(q!==void 0){let oe=q[te];if(oe!==void 0)switch(oe.length){case 2:r.vertexAttrib2fv(ie.location,oe);break;case 3:r.vertexAttrib3fv(ie.location,oe);break;case 4:r.vertexAttrib4fv(ie.location,oe);break;default:r.vertexAttrib1fv(ie.location,oe)}}}}p()})(v,g,b,_),w!==null&&r.bindBuffer(r.ELEMENT_ARRAY_BUFFER,e.get(w).buffer))},reset:x,resetDefaultState:m,dispose:function(){x();for(let v in i){let g=i[v];for(let b in g){let _=g[b];for(let w in _)l(_[w].object),delete _[w];delete g[b]}delete i[v]}},releaseStatesOfGeometry:function(v){if(i[v.id]===void 0)return;let g=i[v.id];for(let b in g){let _=g[b];for(let w in _)l(_[w].object),delete _[w];delete g[b]}delete i[v.id]},releaseStatesOfProgram:function(v){for(let g in i){let b=i[g];if(b[v.id]===void 0)continue;let _=b[v.id];for(let w in _)l(_[w].object),delete _[w];delete b[v.id]}},initAttributes:h,enableAttribute:u,disableUnusedAttributes:p}}function up(r,e,t){let i;function n(a,s,o){o!==0&&(r.drawArraysInstanced(i,a,s,o),t.update(s,i,o))}this.setMode=function(a){i=a},this.render=function(a,s){r.drawArrays(i,a,s),t.update(s,i,1)},this.renderInstances=n,this.renderMultiDraw=function(a,s,o){if(o===0)return;e.get("WEBGL_multi_draw").multiDrawArraysWEBGL(i,a,0,s,0,o);let l=0;for(let c=0;c<o;c++)l+=s[c];t.update(l,i,1)},this.renderMultiDrawInstances=function(a,s,o,l){if(o===0)return;let c=e.get("WEBGL_multi_draw");if(c===null)for(let h=0;h<a.length;h++)n(a[h],s[h],l[h]);else{c.multiDrawArraysInstancedWEBGL(i,a,0,s,0,l,0,o);let h=0;for(let u=0;u<o;u++)h+=s[u]*l[u];t.update(h,i,1)}}}function dp(r,e,t,i){let n;function a(d){if(d==="highp"){if(r.getShaderPrecisionFormat(r.VERTEX_SHADER,r.HIGH_FLOAT).precision>0&&r.getShaderPrecisionFormat(r.FRAGMENT_SHADER,r.HIGH_FLOAT).precision>0)return"highp";d="mediump"}return d==="mediump"&&r.getShaderPrecisionFormat(r.VERTEX_SHADER,r.MEDIUM_FLOAT).precision>0&&r.getShaderPrecisionFormat(r.FRAGMENT_SHADER,r.MEDIUM_FLOAT).precision>0?"mediump":"lowp"}let s=t.precision!==void 0?t.precision:"highp",o=a(s);o!==s&&(console.warn("THREE.WebGLRenderer:",s,"not supported, using",o,"instead."),s=o);let l=t.logarithmicDepthBuffer===!0,c=t.reverseDepthBuffer===!0&&e.has("EXT_clip_control"),h=r.getParameter(r.MAX_TEXTURE_IMAGE_UNITS),u=r.getParameter(r.MAX_VERTEX_TEXTURE_IMAGE_UNITS);return{isWebGL2:!0,getMaxAnisotropy:function(){if(n!==void 0)return n;if(e.has("EXT_texture_filter_anisotropic")===!0){let d=e.get("EXT_texture_filter_anisotropic");n=r.getParameter(d.MAX_TEXTURE_MAX_ANISOTROPY_EXT)}else n=0;return n},getMaxPrecision:a,textureFormatReadable:function(d){return d===Ni||i.convert(d)===r.getParameter(r.IMPLEMENTATION_COLOR_READ_FORMAT)},textureTypeReadable:function(d){let p=d===Gn&&(e.has("EXT_color_buffer_half_float")||e.has("EXT_color_buffer_float"));return!(d!==fn&&i.convert(d)!==r.getParameter(r.IMPLEMENTATION_COLOR_READ_TYPE)&&d!==Ui&&!p)},precision:s,logarithmicDepthBuffer:l,reverseDepthBuffer:c,maxTextures:h,maxVertexTextures:u,maxTextureSize:r.getParameter(r.MAX_TEXTURE_SIZE),maxCubemapSize:r.getParameter(r.MAX_CUBE_MAP_TEXTURE_SIZE),maxAttributes:r.getParameter(r.MAX_VERTEX_ATTRIBS),maxVertexUniforms:r.getParameter(r.MAX_VERTEX_UNIFORM_VECTORS),maxVaryings:r.getParameter(r.MAX_VARYING_VECTORS),maxFragmentUniforms:r.getParameter(r.MAX_FRAGMENT_UNIFORM_VECTORS),vertexTextures:u>0,maxSamples:r.getParameter(r.MAX_SAMPLES)}}function pp(r){let e=this,t=null,i=0,n=!1,a=!1,s=new Yi,o=new Xe,l={value:null,needsUpdate:!1};function c(h,u,d,p){let f=h!==null?h.length:0,x=null;if(f!==0){if(x=l.value,p!==!0||x===null){let m=d+4*f,v=u.matrixWorldInverse;o.getNormalMatrix(v),(x===null||x.length<m)&&(x=new Float32Array(m));for(let g=0,b=d;g!==f;++g,b+=4)s.copy(h[g]).applyMatrix4(v,o),s.normal.toArray(x,b),x[b+3]=s.constant}l.value=x,l.needsUpdate=!0}return e.numPlanes=f,e.numIntersection=0,x}this.uniform=l,this.numPlanes=0,this.numIntersection=0,this.init=function(h,u){let d=h.length!==0||u||i!==0||n;return n=u,i=h.length,d},this.beginShadows=function(){a=!0,c(null)},this.endShadows=function(){a=!1},this.setGlobalState=function(h,u){t=c(h,u,0)},this.setState=function(h,u,d){let p=h.clippingPlanes,f=h.clipIntersection,x=h.clipShadows,m=r.get(h);if(!n||p===null||p.length===0||a&&!x)a?c(null):(function(){l.value!==t&&(l.value=t,l.needsUpdate=i>0),e.numPlanes=i,e.numIntersection=0})();else{let v=a?0:i,g=4*v,b=m.clippingState||null;l.value=b,b=c(p,u,g,d);for(let _=0;_!==g;++_)b[_]=t[_];m.clippingState=b,this.numIntersection=f?this.numPlanes:0,this.numPlanes+=v}}}function fp(r){let e=new WeakMap;function t(n,a){return a===Ko?n.mapping=hr:a===Yo&&(n.mapping=ur),n}function i(n){let a=n.target;a.removeEventListener("dispose",i);let s=e.get(a);s!==void 0&&(e.delete(a),s.dispose())}return{get:function(n){if(n&&n.isTexture){let a=n.mapping;if(a===Ko||a===Yo){if(e.has(n))return t(e.get(n).texture,n.mapping);{let s=n.image;if(s&&s.height>0){let o=new Pl(s.height);return o.fromEquirectangularTexture(r,n),e.set(n,o),n.addEventListener("dispose",i),t(o.texture,n.mapping)}return null}}}return n},dispose:function(){e=new WeakMap}}}var xr=class extends ta{constructor(e=-1,t=1,i=1,n=-1,a=.1,s=2e3){super(),this.isOrthographicCamera=!0,this.type="OrthographicCamera",this.zoom=1,this.view=null,this.left=e,this.right=t,this.top=i,this.bottom=n,this.near=a,this.far=s,this.updateProjectionMatrix()}copy(e,t){return super.copy(e,t),this.left=e.left,this.right=e.right,this.top=e.top,this.bottom=e.bottom,this.near=e.near,this.far=e.far,this.zoom=e.zoom,this.view=e.view===null?null:Object.assign({},e.view),this}setViewOffset(e,t,i,n,a,s){this.view===null&&(this.view={enabled:!0,fullWidth:1,fullHeight:1,offsetX:0,offsetY:0,width:1,height:1}),this.view.enabled=!0,this.view.fullWidth=e,this.view.fullHeight=t,this.view.offsetX=i,this.view.offsetY=n,this.view.width=a,this.view.height=s,this.updateProjectionMatrix()}clearViewOffset(){this.view!==null&&(this.view.enabled=!1),this.updateProjectionMatrix()}updateProjectionMatrix(){let e=(this.right-this.left)/(2*this.zoom),t=(this.top-this.bottom)/(2*this.zoom),i=(this.right+this.left)/2,n=(this.top+this.bottom)/2,a=i-e,s=i+e,o=n+t,l=n-t;if(this.view!==null&&this.view.enabled){let c=(this.right-this.left)/this.view.fullWidth/this.zoom,h=(this.top-this.bottom)/this.view.fullHeight/this.zoom;a+=c*this.view.offsetX,s=a+c*this.view.width,o-=h*this.view.offsetY,l=o-h*this.view.height}this.projectionMatrix.makeOrthographic(a,s,o,l,this.near,this.far,this.coordinateSystem),this.projectionMatrixInverse.copy(this.projectionMatrix).invert()}toJSON(e){let t=super.toJSON(e);return t.object.zoom=this.zoom,t.object.left=this.left,t.object.right=this.right,t.object.top=this.top,t.object.bottom=this.bottom,t.object.near=this.near,t.object.far=this.far,this.view!==null&&(t.object.view=Object.assign({},this.view)),t}},Th=[.125,.215,.35,.446,.526,.582],Br=20,Io=new xr,Eh=new me,Do=null,ko=0,Uo=0,No=!1,Ln=(1+Math.sqrt(5))/2,ir=1/Ln,Ah=[new E(-Ln,ir,0),new E(Ln,ir,0),new E(-ir,0,Ln),new E(ir,0,Ln),new E(0,Ln,-ir),new E(0,Ln,ir),new E(-1,1,-1),new E(1,1,-1),new E(-1,1,1),new E(1,1,1)],gn=class{constructor(e){this._renderer=e,this._pingPongRenderTarget=null,this._lodMax=0,this._cubeSize=0,this._lodPlanes=[],this._sizeLods=[],this._sigmas=[],this._blurMaterial=null,this._cubemapMaterial=null,this._equirectMaterial=null,this._compileMaterial(this._blurMaterial)}fromScene(e,t=0,i=.1,n=100){Do=this._renderer.getRenderTarget(),ko=this._renderer.getActiveCubeFace(),Uo=this._renderer.getActiveMipmapLevel(),No=this._renderer.xr.enabled,this._renderer.xr.enabled=!1,this._setSize(256);let a=this._allocateTargets();return a.depthBuffer=!0,this._sceneToCubeUV(e,i,n,a),t>0&&this._blur(a,0,0,t),this._applyPMREM(a),this._cleanup(a),a}fromEquirectangular(e,t=null){return this._fromTexture(e,t)}fromCubemap(e,t=null){return this._fromTexture(e,t)}compileCubemapShader(){this._cubemapMaterial===null&&(this._cubemapMaterial=Ph(),this._compileMaterial(this._cubemapMaterial))}compileEquirectangularShader(){this._equirectMaterial===null&&(this._equirectMaterial=Ch(),this._compileMaterial(this._equirectMaterial))}dispose(){this._dispose(),this._cubemapMaterial!==null&&this._cubemapMaterial.dispose(),this._equirectMaterial!==null&&this._equirectMaterial.dispose()}_setSize(e){this._lodMax=Math.floor(Math.log2(e)),this._cubeSize=Math.pow(2,this._lodMax)}_dispose(){this._blurMaterial!==null&&this._blurMaterial.dispose(),this._pingPongRenderTarget!==null&&this._pingPongRenderTarget.dispose();for(let e=0;e<this._lodPlanes.length;e++)this._lodPlanes[e].dispose()}_cleanup(e){this._renderer.setRenderTarget(Do,ko,Uo),this._renderer.xr.enabled=No,e.scissorTest=!1,Xa(e,0,0,e.width,e.height)}_fromTexture(e,t){e.mapping===hr||e.mapping===ur?this._setSize(e.image.length===0?16:e.image[0].width||e.image[0].image.width):this._setSize(e.image.width/4),Do=this._renderer.getRenderTarget(),ko=this._renderer.getActiveCubeFace(),Uo=this._renderer.getActiveMipmapLevel(),No=this._renderer.xr.enabled,this._renderer.xr.enabled=!1;let i=t||this._allocateTargets();return this._textureToCubeUV(e,i),this._applyPMREM(i),this._cleanup(i),i}_allocateTargets(){let e=3*Math.max(this._cubeSize,112),t=4*this._cubeSize,i={magFilter:wi,minFilter:wi,generateMipmaps:!1,type:Gn,format:Ni,colorSpace:wr,depthBuffer:!1},n=Rh(e,t,i);if(this._pingPongRenderTarget===null||this._pingPongRenderTarget.width!==e||this._pingPongRenderTarget.height!==t){this._pingPongRenderTarget!==null&&this._dispose(),this._pingPongRenderTarget=Rh(e,t,i);let{_lodMax:a}=this;({sizeLods:this._sizeLods,lodPlanes:this._lodPlanes,sigmas:this._sigmas}=(function(s){let o=[],l=[],c=[],h=s,u=s-4+1+Th.length;for(let d=0;d<u;d++){let p=Math.pow(2,h);l.push(p);let f=1/p;d>s-4?f=Th[d-s+4-1]:d===0&&(f=0),c.push(f);let x=1/(p-2),m=-x,v=1+x,g=[m,m,v,m,v,v,m,m,v,v,m,v],b=6,_=6,w=3,T=2,P=1,D=new Float32Array(w*_*b),O=new Float32Array(T*_*b),B=new Float32Array(P*_*b);for(let G=0;G<b;G++){let j=G%3*2/3-1,q=G>2?0:-1,te=[j,q,0,j+2/3,q,0,j+2/3,q+1,0,j,q,0,j+2/3,q+1,0,j,q+1,0];D.set(te,w*_*G),O.set(g,T*_*G);let ie=[G,G,G,G,G,G];B.set(ie,P*_*G)}let V=new at;V.setAttribute("position",new Tt(D,w)),V.setAttribute("uv",new Tt(O,T)),V.setAttribute("faceIndex",new Tt(B,P)),o.push(V),h>4&&h--}return{lodPlanes:o,sizeLods:l,sigmas:c}})(a)),this._blurMaterial=(function(s,o,l){let c=new Float32Array(Br),h=new E(0,1,0);return new Kt({name:"SphericalGaussianBlur",defines:{n:Br,CUBEUV_TEXEL_WIDTH:1/o,CUBEUV_TEXEL_HEIGHT:1/l,CUBEUV_MAX_MIP:`${s}.0`},uniforms:{envMap:{value:null},samples:{value:1},weights:{value:c},latitudinal:{value:!1},dTheta:{value:0},mipInt:{value:0},poleAxis:{value:h}},vertexShader:Pc(),fragmentShader:`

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
		`,blending:0,depthTest:!1,depthWrite:!1})})(a,e,t)}return n}_compileMaterial(e){let t=new Oe(this._lodPlanes[0],e);this._renderer.compile(t,Io)}_sceneToCubeUV(e,t,i,n){let a=new Xt(90,1,t,i),s=[1,-1,1,1,1,1],o=[1,1,1,-1,-1,-1],l=this._renderer,c=l.autoClear,h=l.toneMapping;l.getClearColor(Eh),l.toneMapping=0,l.autoClear=!1;let u=new At({name:"PMREM.Background",side:1,depthWrite:!1,depthTest:!1}),d=new Oe(new Rt,u),p=!1,f=e.background;f?f.isColor&&(u.color.copy(f),e.background=null,p=!0):(u.color.copy(Eh),p=!0);for(let x=0;x<6;x++){let m=x%3;m===0?(a.up.set(0,s[x],0),a.lookAt(o[x],0,0)):m===1?(a.up.set(0,0,s[x]),a.lookAt(0,o[x],0)):(a.up.set(0,s[x],0),a.lookAt(0,0,o[x]));let v=this._cubeSize;Xa(n,m*v,x>2?v:0,v,v),l.setRenderTarget(n),p&&l.render(d,a),l.render(e,a)}d.geometry.dispose(),d.material.dispose(),l.toneMapping=h,l.autoClear=c,e.background=f}_textureToCubeUV(e,t){let i=this._renderer,n=e.mapping===hr||e.mapping===ur;n?(this._cubemapMaterial===null&&(this._cubemapMaterial=Ph()),this._cubemapMaterial.uniforms.flipEnvMap.value=e.isRenderTargetTexture===!1?-1:1):this._equirectMaterial===null&&(this._equirectMaterial=Ch());let a=n?this._cubemapMaterial:this._equirectMaterial,s=new Oe(this._lodPlanes[0],a);a.uniforms.envMap.value=e;let o=this._cubeSize;Xa(t,0,0,3*o,2*o),i.setRenderTarget(t),i.render(s,Io)}_applyPMREM(e){let t=this._renderer,i=t.autoClear;t.autoClear=!1;let n=this._lodPlanes.length;for(let a=1;a<n;a++){let s=Math.sqrt(this._sigmas[a]*this._sigmas[a]-this._sigmas[a-1]*this._sigmas[a-1]),o=Ah[(n-a-1)%Ah.length];this._blur(e,a-1,a,s,o)}t.autoClear=i}_blur(e,t,i,n,a){let s=this._pingPongRenderTarget;this._halfBlur(e,s,t,i,n,"latitudinal",a),this._halfBlur(s,e,i,i,n,"longitudinal",a)}_halfBlur(e,t,i,n,a,s,o){let l=this._renderer,c=this._blurMaterial;s!=="latitudinal"&&s!=="longitudinal"&&console.error("blur direction must be either latitudinal or longitudinal!");let h=new Oe(this._lodPlanes[n],c),u=c.uniforms,d=this._sizeLods[i]-1,p=isFinite(a)?Math.PI/(2*d):2*Math.PI/39,f=a/p,x=isFinite(a)?1+Math.floor(3*f):Br;x>Br&&console.warn(`sigmaRadians, ${a}, is too large and will clip, as it requested ${x} samples when the maximum is set to 20`);let m=[],v=0;for(let _=0;_<Br;++_){let w=_/f,T=Math.exp(-w*w/2);m.push(T),_===0?v+=T:_<x&&(v+=2*T)}for(let _=0;_<m.length;_++)m[_]=m[_]/v;u.envMap.value=e.texture,u.samples.value=x,u.weights.value=m,u.latitudinal.value=s==="latitudinal",o&&(u.poleAxis.value=o);let{_lodMax:g}=this;u.dTheta.value=p,u.mipInt.value=g-i;let b=this._sizeLods[n];Xa(t,3*b*(n>g-4?n-g+4:0),4*(this._cubeSize-b),3*b,2*b),l.setRenderTarget(t),l.render(h,Io)}};function Rh(r,e,t){let i=new Ai(r,e,t);return i.texture.mapping=Gs,i.texture.name="PMREM.cubeUv",i.scissorTest=!0,i}function Xa(r,e,t,i,n){r.viewport.set(e,t,i,n),r.scissor.set(e,t,i,n)}function Ch(){return new Kt({name:"EquirectangularToCubeUV",uniforms:{envMap:{value:null}},vertexShader:Pc(),fragmentShader:`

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
		`,blending:0,depthTest:!1,depthWrite:!1})}function Ph(){return new Kt({name:"CubemapToCubeUV",uniforms:{envMap:{value:null},flipEnvMap:{value:-1}},vertexShader:Pc(),fragmentShader:`

			precision mediump float;
			precision mediump int;

			uniform float flipEnvMap;

			varying vec3 vOutputDirection;

			uniform samplerCube envMap;

			void main() {

				gl_FragColor = textureCube( envMap, vec3( flipEnvMap * vOutputDirection.x, vOutputDirection.yz ) );

			}
		`,blending:0,depthTest:!1,depthWrite:!1})}function Pc(){return`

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
	`}function mp(r){let e=new WeakMap,t=null;function i(n){let a=n.target;a.removeEventListener("dispose",i);let s=e.get(a);s!==void 0&&(e.delete(a),s.dispose())}return{get:function(n){if(n&&n.isTexture){let a=n.mapping,s=a===Ko||a===Yo,o=a===hr||a===ur;if(s||o){let l=e.get(n),c=l!==void 0?l.texture.pmremVersion:0;if(n.isRenderTargetTexture&&n.pmremVersion!==c)return t===null&&(t=new gn(r)),l=s?t.fromEquirectangular(n,l):t.fromCubemap(n,l),l.texture.pmremVersion=n.pmremVersion,e.set(n,l),l.texture;if(l!==void 0)return l.texture;{let h=n.image;return s&&h&&h.height>0||o&&h&&(function(u){let d=0,p=6;for(let f=0;f<p;f++)u[f]!==void 0&&d++;return d===p})(h)?(t===null&&(t=new gn(r)),l=s?t.fromEquirectangular(n):t.fromCubemap(n),l.texture.pmremVersion=n.pmremVersion,e.set(n,l),n.addEventListener("dispose",i),l.texture):null}}}return n},dispose:function(){e=new WeakMap,t!==null&&(t.dispose(),t=null)}}}function gp(r){let e={};function t(i){if(e[i]!==void 0)return e[i];let n;switch(i){case"WEBGL_depth_texture":n=r.getExtension("WEBGL_depth_texture")||r.getExtension("MOZ_WEBGL_depth_texture")||r.getExtension("WEBKIT_WEBGL_depth_texture");break;case"EXT_texture_filter_anisotropic":n=r.getExtension("EXT_texture_filter_anisotropic")||r.getExtension("MOZ_EXT_texture_filter_anisotropic")||r.getExtension("WEBKIT_EXT_texture_filter_anisotropic");break;case"WEBGL_compressed_texture_s3tc":n=r.getExtension("WEBGL_compressed_texture_s3tc")||r.getExtension("MOZ_WEBGL_compressed_texture_s3tc")||r.getExtension("WEBKIT_WEBGL_compressed_texture_s3tc");break;case"WEBGL_compressed_texture_pvrtc":n=r.getExtension("WEBGL_compressed_texture_pvrtc")||r.getExtension("WEBKIT_WEBGL_compressed_texture_pvrtc");break;default:n=r.getExtension(i)}return e[i]=n,n}return{has:function(i){return t(i)!==null},init:function(){t("EXT_color_buffer_float"),t("WEBGL_clip_cull_distance"),t("OES_texture_float_linear"),t("EXT_color_buffer_half_float"),t("WEBGL_multisampled_render_to_texture"),t("WEBGL_render_shared_exponent")},get:function(i){let n=t(i);return n===null&&jr("THREE.WebGLRenderer: "+i+" extension not supported."),n}}}function vp(r,e,t,i){let n={},a=new WeakMap;function s(l){let c=l.target;c.index!==null&&e.remove(c.index);for(let u in c.attributes)e.remove(c.attributes[u]);for(let u in c.morphAttributes){let d=c.morphAttributes[u];for(let p=0,f=d.length;p<f;p++)e.remove(d[p])}c.removeEventListener("dispose",s),delete n[c.id];let h=a.get(c);h&&(e.remove(h),a.delete(c)),i.releaseStatesOfGeometry(c),c.isInstancedBufferGeometry===!0&&delete c._maxInstanceCount,t.memory.geometries--}function o(l){let c=[],h=l.index,u=l.attributes.position,d=0;if(h!==null){let x=h.array;d=h.version;for(let m=0,v=x.length;m<v;m+=3){let g=x[m+0],b=x[m+1],_=x[m+2];c.push(g,b,b,_,_,g)}}else{if(u===void 0)return;{let x=u.array;d=u.version;for(let m=0,v=x.length/3-1;m<v;m+=3){let g=m+0,b=m+1,_=m+2;c.push(g,b,b,_,_,g)}}}let p=new(Au(c)?bs:vs)(c,1);p.version=d;let f=a.get(l);f&&e.remove(f),a.set(l,p)}return{get:function(l,c){return n[c.id]===!0||(c.addEventListener("dispose",s),n[c.id]=!0,t.memory.geometries++),c},update:function(l){let c=l.attributes;for(let u in c)e.update(c[u],r.ARRAY_BUFFER);let h=l.morphAttributes;for(let u in h){let d=h[u];for(let p=0,f=d.length;p<f;p++)e.update(d[p],r.ARRAY_BUFFER)}},getWireframeAttribute:function(l){let c=a.get(l);if(c){let h=l.index;h!==null&&c.version<h.version&&o(l)}else o(l);return a.get(l)}}}function bp(r,e,t){let i,n,a;function s(o,l,c){c!==0&&(r.drawElementsInstanced(i,l,n,o*a,c),t.update(l,i,c))}this.setMode=function(o){i=o},this.setIndex=function(o){n=o.type,a=o.bytesPerElement},this.render=function(o,l){r.drawElements(i,l,n,o*a),t.update(l,i,1)},this.renderInstances=s,this.renderMultiDraw=function(o,l,c){if(c===0)return;e.get("WEBGL_multi_draw").multiDrawElementsWEBGL(i,l,0,n,o,0,c);let h=0;for(let u=0;u<c;u++)h+=l[u];t.update(h,i,1)},this.renderMultiDrawInstances=function(o,l,c,h){if(c===0)return;let u=e.get("WEBGL_multi_draw");if(u===null)for(let d=0;d<o.length;d++)s(o[d]/a,l[d],h[d]);else{u.multiDrawElementsInstancedWEBGL(i,l,0,n,o,0,h,0,c);let d=0;for(let p=0;p<c;p++)d+=l[p]*h[p];t.update(d,i,1)}}}function xp(r){let e={frame:0,calls:0,triangles:0,points:0,lines:0};return{memory:{geometries:0,textures:0},render:e,programs:null,autoReset:!0,reset:function(){e.calls=0,e.triangles=0,e.points=0,e.lines=0},update:function(t,i,n){switch(e.calls++,i){case r.TRIANGLES:e.triangles+=n*(t/3);break;case r.LINES:e.lines+=n*(t/2);break;case r.LINE_STRIP:e.lines+=n*(t-1);break;case r.LINE_LOOP:e.lines+=n*t;break;case r.POINTS:e.points+=n*t;break;default:console.error("THREE.WebGLInfo: Unknown draw mode:",i)}}}}function _p(r,e,t){let i=new WeakMap,n=new st;return{update:function(a,s,o){let l=a.morphTargetInfluences,c=s.morphAttributes.position||s.morphAttributes.normal||s.morphAttributes.color,h=c!==void 0?c.length:0,u=i.get(s);if(u===void 0||u.count!==h){let D=function(){T.dispose(),i.delete(s),s.removeEventListener("dispose",D)};u!==void 0&&u.texture.dispose();let d=s.morphAttributes.position!==void 0,p=s.morphAttributes.normal!==void 0,f=s.morphAttributes.color!==void 0,x=s.morphAttributes.position||[],m=s.morphAttributes.normal||[],v=s.morphAttributes.color||[],g=0;d===!0&&(g=1),p===!0&&(g=2),f===!0&&(g=3);let b=s.attributes.position.count*g,_=1;b>e.maxTextureSize&&(_=Math.ceil(b/e.maxTextureSize),b=e.maxTextureSize);let w=new Float32Array(b*_*4*h),T=new ms(w,b,_,h);T.type=Ui,T.needsUpdate=!0;let P=4*g;for(let O=0;O<h;O++){let B=x[O],V=m[O],G=v[O],j=b*_*4*O;for(let q=0;q<B.count;q++){let te=q*P;d===!0&&(n.fromBufferAttribute(B,q),w[j+te+0]=n.x,w[j+te+1]=n.y,w[j+te+2]=n.z,w[j+te+3]=0),p===!0&&(n.fromBufferAttribute(V,q),w[j+te+4]=n.x,w[j+te+5]=n.y,w[j+te+6]=n.z,w[j+te+7]=0),f===!0&&(n.fromBufferAttribute(G,q),w[j+te+8]=n.x,w[j+te+9]=n.y,w[j+te+10]=n.z,w[j+te+11]=G.itemSize===4?n.w:1)}}u={count:h,texture:T,size:new le(b,_)},i.set(s,u),s.addEventListener("dispose",D)}if(a.isInstancedMesh===!0&&a.morphTexture!==null)o.getUniforms().setValue(r,"morphTexture",a.morphTexture,t);else{let d=0;for(let f=0;f<l.length;f++)d+=l[f];let p=s.morphTargetsRelative?1:1-d;o.getUniforms().setValue(r,"morphTargetBaseInfluence",p),o.getUniforms().setValue(r,"morphTargetInfluences",l)}o.getUniforms().setValue(r,"morphTargetsTexture",u.texture,t),o.getUniforms().setValue(r,"morphTargetsTextureSize",u.size)}}}function yp(r,e,t,i){let n=new WeakMap;function a(s){let o=s.target;o.removeEventListener("dispose",a),t.remove(o.instanceMatrix),o.instanceColor!==null&&t.remove(o.instanceColor)}return{update:function(s){let o=i.render.frame,l=s.geometry,c=e.get(s,l);if(n.get(c)!==o&&(e.update(c),n.set(c,o)),s.isInstancedMesh&&(s.hasEventListener("dispose",a)===!1&&s.addEventListener("dispose",a),n.get(s)!==o&&(t.update(s.instanceMatrix,r.ARRAY_BUFFER),s.instanceColor!==null&&t.update(s.instanceColor,r.ARRAY_BUFFER),n.set(s,o))),s.isSkinnedMesh){let h=s.skeleton;n.get(h)!==o&&(h.update(),n.set(h,o))}return c},dispose:function(){n=new WeakMap}}}var _s=class extends ri{constructor(e,t,i,n,a,s,o,l,c,h=1026){if(h!==Qr&&h!==pr)throw new Error("DepthTexture format must be either THREE.DepthFormat or THREE.DepthStencilFormat");i===void 0&&h===Qr&&(i=Un),i===void 0&&h===pr&&(i=dr),super(null,n,a,s,o,l,h,i,c),this.isDepthTexture=!0,this.image={width:e,height:t},this.magFilter=o!==void 0?o:Ti,this.minFilter=l!==void 0?l:Ti,this.flipY=!1,this.generateMipmaps=!1,this.compareFunction=null}copy(e){return super.copy(e),this.compareFunction=e.compareFunction,this}toJSON(e){let t=super.toJSON(e);return this.compareFunction!==null&&(t.compareFunction=this.compareFunction),t}},Lu=new ri,Lh=new _s(1,1),Iu=new ms,Du=new Rl,ku=new xs,Ih=[],Dh=[],kh=new Float32Array(16),Uh=new Float32Array(9),Nh=new Float32Array(4);function Tr(r,e,t){let i=r[0];if(i<=0||i>0)return r;let n=e*t,a=Ih[n];if(a===void 0&&(a=new Float32Array(n),Ih[n]=a),e!==0){i.toArray(a,0);for(let s=1,o=0;s!==e;++s)o+=t,r[s].toArray(a,o)}return a}function Ot(r,e){if(r.length!==e.length)return!1;for(let t=0,i=r.length;t<i;t++)if(r[t]!==e[t])return!1;return!0}function zt(r,e){for(let t=0,i=e.length;t<i;t++)r[t]=e[t]}function qs(r,e){let t=Dh[e];t===void 0&&(t=new Int32Array(e),Dh[e]=t);for(let i=0;i!==e;++i)t[i]=r.allocateTextureUnit();return t}function Mp(r,e){let t=this.cache;t[0]!==e&&(r.uniform1f(this.addr,e),t[0]=e)}function Sp(r,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y||(r.uniform2f(this.addr,e.x,e.y),t[0]=e.x,t[1]=e.y);else{if(Ot(t,e))return;r.uniform2fv(this.addr,e),zt(t,e)}}function wp(r,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z||(r.uniform3f(this.addr,e.x,e.y,e.z),t[0]=e.x,t[1]=e.y,t[2]=e.z);else if(e.r!==void 0)t[0]===e.r&&t[1]===e.g&&t[2]===e.b||(r.uniform3f(this.addr,e.r,e.g,e.b),t[0]=e.r,t[1]=e.g,t[2]=e.b);else{if(Ot(t,e))return;r.uniform3fv(this.addr,e),zt(t,e)}}function Tp(r,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z&&t[3]===e.w||(r.uniform4f(this.addr,e.x,e.y,e.z,e.w),t[0]=e.x,t[1]=e.y,t[2]=e.z,t[3]=e.w);else{if(Ot(t,e))return;r.uniform4fv(this.addr,e),zt(t,e)}}function Ep(r,e){let t=this.cache,i=e.elements;if(i===void 0){if(Ot(t,e))return;r.uniformMatrix2fv(this.addr,!1,e),zt(t,e)}else{if(Ot(t,i))return;Nh.set(i),r.uniformMatrix2fv(this.addr,!1,Nh),zt(t,i)}}function Ap(r,e){let t=this.cache,i=e.elements;if(i===void 0){if(Ot(t,e))return;r.uniformMatrix3fv(this.addr,!1,e),zt(t,e)}else{if(Ot(t,i))return;Uh.set(i),r.uniformMatrix3fv(this.addr,!1,Uh),zt(t,i)}}function Rp(r,e){let t=this.cache,i=e.elements;if(i===void 0){if(Ot(t,e))return;r.uniformMatrix4fv(this.addr,!1,e),zt(t,e)}else{if(Ot(t,i))return;kh.set(i),r.uniformMatrix4fv(this.addr,!1,kh),zt(t,i)}}function Cp(r,e){let t=this.cache;t[0]!==e&&(r.uniform1i(this.addr,e),t[0]=e)}function Pp(r,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y||(r.uniform2i(this.addr,e.x,e.y),t[0]=e.x,t[1]=e.y);else{if(Ot(t,e))return;r.uniform2iv(this.addr,e),zt(t,e)}}function Lp(r,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z||(r.uniform3i(this.addr,e.x,e.y,e.z),t[0]=e.x,t[1]=e.y,t[2]=e.z);else{if(Ot(t,e))return;r.uniform3iv(this.addr,e),zt(t,e)}}function Ip(r,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z&&t[3]===e.w||(r.uniform4i(this.addr,e.x,e.y,e.z,e.w),t[0]=e.x,t[1]=e.y,t[2]=e.z,t[3]=e.w);else{if(Ot(t,e))return;r.uniform4iv(this.addr,e),zt(t,e)}}function Dp(r,e){let t=this.cache;t[0]!==e&&(r.uniform1ui(this.addr,e),t[0]=e)}function kp(r,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y||(r.uniform2ui(this.addr,e.x,e.y),t[0]=e.x,t[1]=e.y);else{if(Ot(t,e))return;r.uniform2uiv(this.addr,e),zt(t,e)}}function Up(r,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z||(r.uniform3ui(this.addr,e.x,e.y,e.z),t[0]=e.x,t[1]=e.y,t[2]=e.z);else{if(Ot(t,e))return;r.uniform3uiv(this.addr,e),zt(t,e)}}function Np(r,e){let t=this.cache;if(e.x!==void 0)t[0]===e.x&&t[1]===e.y&&t[2]===e.z&&t[3]===e.w||(r.uniform4ui(this.addr,e.x,e.y,e.z,e.w),t[0]=e.x,t[1]=e.y,t[2]=e.z,t[3]=e.w);else{if(Ot(t,e))return;r.uniform4uiv(this.addr,e),zt(t,e)}}function Op(r,e,t){let i=this.cache,n=t.allocateTextureUnit(),a;i[0]!==n&&(r.uniform1i(this.addr,n),i[0]=n),this.type===r.SAMPLER_2D_SHADOW?(Lh.compareFunction=515,a=Lh):a=Lu,t.setTexture2D(e||a,n)}function zp(r,e,t){let i=this.cache,n=t.allocateTextureUnit();i[0]!==n&&(r.uniform1i(this.addr,n),i[0]=n),t.setTexture3D(e||Du,n)}function Fp(r,e,t){let i=this.cache,n=t.allocateTextureUnit();i[0]!==n&&(r.uniform1i(this.addr,n),i[0]=n),t.setTextureCube(e||ku,n)}function Bp(r,e,t){let i=this.cache,n=t.allocateTextureUnit();i[0]!==n&&(r.uniform1i(this.addr,n),i[0]=n),t.setTexture2DArray(e||Iu,n)}function Gp(r,e){r.uniform1fv(this.addr,e)}function Vp(r,e){let t=Tr(e,this.size,2);r.uniform2fv(this.addr,t)}function Hp(r,e){let t=Tr(e,this.size,3);r.uniform3fv(this.addr,t)}function qp(r,e){let t=Tr(e,this.size,4);r.uniform4fv(this.addr,t)}function Wp(r,e){let t=Tr(e,this.size,4);r.uniformMatrix2fv(this.addr,!1,t)}function jp(r,e){let t=Tr(e,this.size,9);r.uniformMatrix3fv(this.addr,!1,t)}function Xp(r,e){let t=Tr(e,this.size,16);r.uniformMatrix4fv(this.addr,!1,t)}function Kp(r,e){r.uniform1iv(this.addr,e)}function Yp(r,e){r.uniform2iv(this.addr,e)}function Jp(r,e){r.uniform3iv(this.addr,e)}function Zp(r,e){r.uniform4iv(this.addr,e)}function $p(r,e){r.uniform1uiv(this.addr,e)}function Qp(r,e){r.uniform2uiv(this.addr,e)}function ef(r,e){r.uniform3uiv(this.addr,e)}function tf(r,e){r.uniform4uiv(this.addr,e)}function nf(r,e,t){let i=this.cache,n=e.length,a=qs(t,n);Ot(i,a)||(r.uniform1iv(this.addr,a),zt(i,a));for(let s=0;s!==n;++s)t.setTexture2D(e[s]||Lu,a[s])}function rf(r,e,t){let i=this.cache,n=e.length,a=qs(t,n);Ot(i,a)||(r.uniform1iv(this.addr,a),zt(i,a));for(let s=0;s!==n;++s)t.setTexture3D(e[s]||Du,a[s])}function af(r,e,t){let i=this.cache,n=e.length,a=qs(t,n);Ot(i,a)||(r.uniform1iv(this.addr,a),zt(i,a));for(let s=0;s!==n;++s)t.setTextureCube(e[s]||ku,a[s])}function sf(r,e,t){let i=this.cache,n=e.length,a=qs(t,n);Ot(i,a)||(r.uniform1iv(this.addr,a),zt(i,a));for(let s=0;s!==n;++s)t.setTexture2DArray(e[s]||Iu,a[s])}var Ll=class{constructor(e,t,i){this.id=e,this.addr=i,this.cache=[],this.type=t.type,this.setValue=(function(n){switch(n){case 5126:return Mp;case 35664:return Sp;case 35665:return wp;case 35666:return Tp;case 35674:return Ep;case 35675:return Ap;case 35676:return Rp;case 5124:case 35670:return Cp;case 35667:case 35671:return Pp;case 35668:case 35672:return Lp;case 35669:case 35673:return Ip;case 5125:return Dp;case 36294:return kp;case 36295:return Up;case 36296:return Np;case 35678:case 36198:case 36298:case 36306:case 35682:return Op;case 35679:case 36299:case 36307:return zp;case 35680:case 36300:case 36308:case 36293:return Fp;case 36289:case 36303:case 36311:case 36292:return Bp}})(t.type)}},Il=class{constructor(e,t,i){this.id=e,this.addr=i,this.cache=[],this.type=t.type,this.size=t.size,this.setValue=(function(n){switch(n){case 5126:return Gp;case 35664:return Vp;case 35665:return Hp;case 35666:return qp;case 35674:return Wp;case 35675:return jp;case 35676:return Xp;case 5124:case 35670:return Kp;case 35667:case 35671:return Yp;case 35668:case 35672:return Jp;case 35669:case 35673:return Zp;case 5125:return $p;case 36294:return Qp;case 36295:return ef;case 36296:return tf;case 35678:case 36198:case 36298:case 36306:case 35682:return nf;case 35679:case 36299:case 36307:return rf;case 35680:case 36300:case 36308:case 36293:return af;case 36289:case 36303:case 36311:case 36292:return sf}})(t.type)}},Dl=class{constructor(e){this.id=e,this.seq=[],this.map={}}setValue(e,t,i){let n=this.seq;for(let a=0,s=n.length;a!==s;++a){let o=n[a];o.setValue(e,t[o.id],i)}}},Oo=/(\w+)(\])?(\[|\.)?/g;function Oh(r,e){r.seq.push(e),r.map[e.id]=e}function of(r,e,t){let i=r.name,n=i.length;for(Oo.lastIndex=0;;){let a=Oo.exec(i),s=Oo.lastIndex,o=a[1],l=a[2]==="]",c=a[3];if(l&&(o|=0),c===void 0||c==="["&&s+2===n){Oh(t,c===void 0?new Ll(o,r,e):new Il(o,r,e));break}{let h=t.map[o];h===void 0&&(h=new Dl(o),Oh(t,h)),t=h}}}var cr=class{constructor(e,t){this.seq=[],this.map={};let i=e.getProgramParameter(t,e.ACTIVE_UNIFORMS);for(let n=0;n<i;++n){let a=e.getActiveUniform(t,n);of(a,e.getUniformLocation(t,a.name),this)}}setValue(e,t,i,n){let a=this.map[t];a!==void 0&&a.setValue(e,i,n)}setOptional(e,t,i){let n=t[i];n!==void 0&&this.setValue(e,i,n)}static upload(e,t,i,n){for(let a=0,s=t.length;a!==s;++a){let o=t[a],l=i[o.id];l.needsUpdate!==!1&&o.setValue(e,l.value,n)}}static seqWithValue(e,t){let i=[];for(let n=0,a=e.length;n!==a;++n){let s=e[n];s.id in t&&i.push(s)}return i}};function zh(r,e,t){let i=r.createShader(e);return r.shaderSource(i,t),r.compileShader(i),i}var lf=0,Fh=new Xe;function Bh(r,e,t){let i=r.getShaderParameter(e,r.COMPILE_STATUS),n=r.getShaderInfoLog(e).trim();if(i&&n==="")return"";let a=/ERROR: 0:(\d+)/.exec(n);if(a){let s=parseInt(a[1]);return t.toUpperCase()+`

`+n+`

`+(function(o,l){let c=o.split(`
`),h=[],u=Math.max(l-6,0),d=Math.min(l+6,c.length);for(let p=u;p<d;p++){let f=p+1;h.push(`${f===l?">":" "} ${f}: ${c[p]}`)}return h.join(`
`)})(r.getShaderSource(e),s)}return n}function cf(r,e){let t=(function(i){nt._getMatrix(Fh,nt.workingColorSpace,i);let n=`mat3( ${Fh.elements.map((a=>a.toFixed(4)))} )`;switch(nt.getTransfer(i)){case Hs:return[n,"LinearTransferOETF"];case ht:return[n,"sRGBTransferOETF"];default:return console.warn("THREE.WebGLProgram: Unsupported color space: ",i),[n,"LinearTransferOETF"]}})(e);return[`vec4 ${r}( vec4 value ) {`,`	return ${t[1]}( vec4( value.rgb * ${t[0]}, value.a ) );`,"}"].join(`
`)}function hf(r,e){let t;switch(e){case 1:t="Linear";break;case 2:t="Reinhard";break;case 3:t="Cineon";break;case 4:t="ACESFilmic";break;case 6:t="AgX";break;case 7:t="Neutral";break;case 5:t="Custom";break;default:console.warn("THREE.WebGLProgram: Unsupported toneMapping:",e),t="Linear"}return"vec3 "+r+"( vec3 color ) { return "+t+"ToneMapping( color ); }"}var Ka=new E;function uf(){return nt.getLuminanceCoefficients(Ka),["float luminance( const in vec3 rgb ) {",`	const vec3 weights = vec3( ${Ka.x.toFixed(4)}, ${Ka.y.toFixed(4)}, ${Ka.z.toFixed(4)} );`,"	return dot( weights, rgb );","}"].join(`
`)}function Gr(r){return r!==""}function Gh(r,e){let t=e.numSpotLightShadows+e.numSpotLightMaps-e.numSpotLightShadowsWithMaps;return r.replace(/NUM_DIR_LIGHTS/g,e.numDirLights).replace(/NUM_SPOT_LIGHTS/g,e.numSpotLights).replace(/NUM_SPOT_LIGHT_MAPS/g,e.numSpotLightMaps).replace(/NUM_SPOT_LIGHT_COORDS/g,t).replace(/NUM_RECT_AREA_LIGHTS/g,e.numRectAreaLights).replace(/NUM_POINT_LIGHTS/g,e.numPointLights).replace(/NUM_HEMI_LIGHTS/g,e.numHemiLights).replace(/NUM_DIR_LIGHT_SHADOWS/g,e.numDirLightShadows).replace(/NUM_SPOT_LIGHT_SHADOWS_WITH_MAPS/g,e.numSpotLightShadowsWithMaps).replace(/NUM_SPOT_LIGHT_SHADOWS/g,e.numSpotLightShadows).replace(/NUM_POINT_LIGHT_SHADOWS/g,e.numPointLightShadows)}function Vh(r,e){return r.replace(/NUM_CLIPPING_PLANES/g,e.numClippingPlanes).replace(/UNION_CLIPPING_PLANES/g,e.numClippingPlanes-e.numClipIntersection)}var df=/^[ \t]*#include +<([\w\d./]+)>/gm;function kl(r){return r.replace(df,ff)}var pf=new Map;function ff(r,e){let t=Ye[e];if(t===void 0){let i=pf.get(e);if(i===void 0)throw new Error("Can not resolve #include <"+e+">");t=Ye[i],console.warn('THREE.WebGLRenderer: Shader chunk "%s" has been deprecated. Use "%s" instead.',e,i)}return kl(t)}var mf=/#pragma unroll_loop_start\s+for\s*\(\s*int\s+i\s*=\s*(\d+)\s*;\s*i\s*<\s*(\d+)\s*;\s*i\s*\+\+\s*\)\s*{([\s\S]+?)}\s+#pragma unroll_loop_end/g;function Hh(r){return r.replace(mf,gf)}function gf(r,e,t,i){let n="";for(let a=parseInt(e);a<parseInt(t);a++)n+=i.replace(/\[\s*i\s*\]/g,"[ "+a+" ]").replace(/UNROLLED_LOOP_INDEX/g,a);return n}function qh(r){let e=`precision ${r.precision} float;
	precision ${r.precision} int;
	precision ${r.precision} sampler2D;
	precision ${r.precision} samplerCube;
	precision ${r.precision} sampler3D;
	precision ${r.precision} sampler2DArray;
	precision ${r.precision} sampler2DShadow;
	precision ${r.precision} samplerCubeShadow;
	precision ${r.precision} sampler2DArrayShadow;
	precision ${r.precision} isampler2D;
	precision ${r.precision} isampler3D;
	precision ${r.precision} isamplerCube;
	precision ${r.precision} isampler2DArray;
	precision ${r.precision} usampler2D;
	precision ${r.precision} usampler3D;
	precision ${r.precision} usamplerCube;
	precision ${r.precision} usampler2DArray;
	`;return r.precision==="highp"?e+=`
#define HIGH_PRECISION`:r.precision==="mediump"?e+=`
#define MEDIUM_PRECISION`:r.precision==="lowp"&&(e+=`
#define LOW_PRECISION`),e}function vf(r,e,t,i){let n=r.getContext(),a=t.defines,s=t.vertexShader,o=t.fragmentShader,l=(function(V){let G="SHADOWMAP_TYPE_BASIC";return V.shadowMapType===1?G="SHADOWMAP_TYPE_PCF":V.shadowMapType===2?G="SHADOWMAP_TYPE_PCF_SOFT":V.shadowMapType===3&&(G="SHADOWMAP_TYPE_VSM"),G})(t),c=(function(V){let G="ENVMAP_TYPE_CUBE";if(V.envMap)switch(V.envMapMode){case hr:case ur:G="ENVMAP_TYPE_CUBE";break;case Gs:G="ENVMAP_TYPE_CUBE_UV"}return G})(t),h=(function(V){let G="ENVMAP_MODE_REFLECTION";return V.envMap&&V.envMapMode===ur&&(G="ENVMAP_MODE_REFRACTION"),G})(t),u=(function(V){let G="ENVMAP_BLENDING_NONE";if(V.envMap)switch(V.combine){case 0:G="ENVMAP_BLENDING_MULTIPLY";break;case 1:G="ENVMAP_BLENDING_MIX";break;case 2:G="ENVMAP_BLENDING_ADD"}return G})(t),d=(function(V){let G=V.envMapCubeUVHeight;if(G===null)return null;let j=Math.log2(G)-2,q=1/G;return{texelWidth:1/(3*Math.max(Math.pow(2,j),112)),texelHeight:q,maxMip:j}})(t),p=(function(V){return[V.extensionClipCullDistance?"#extension GL_ANGLE_clip_cull_distance : require":"",V.extensionMultiDraw?"#extension GL_ANGLE_multi_draw : require":""].filter(Gr).join(`
`)})(t),f=(function(V){let G=[];for(let j in V){let q=V[j];q!==!1&&G.push("#define "+j+" "+q)}return G.join(`
`)})(a),x=n.createProgram(),m,v,g=t.glslVersion?"#version "+t.glslVersion+`
`:"";t.isRawShaderMaterial?(m=["#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,f].filter(Gr).join(`
`),m.length>0&&(m+=`
`),v=["#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,f].filter(Gr).join(`
`),v.length>0&&(v+=`
`)):(m=[qh(t),"#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,f,t.extensionClipCullDistance?"#define USE_CLIP_DISTANCE":"",t.batching?"#define USE_BATCHING":"",t.batchingColor?"#define USE_BATCHING_COLOR":"",t.instancing?"#define USE_INSTANCING":"",t.instancingColor?"#define USE_INSTANCING_COLOR":"",t.instancingMorph?"#define USE_INSTANCING_MORPH":"",t.useFog&&t.fog?"#define USE_FOG":"",t.useFog&&t.fogExp2?"#define FOG_EXP2":"",t.map?"#define USE_MAP":"",t.envMap?"#define USE_ENVMAP":"",t.envMap?"#define "+h:"",t.lightMap?"#define USE_LIGHTMAP":"",t.aoMap?"#define USE_AOMAP":"",t.bumpMap?"#define USE_BUMPMAP":"",t.normalMap?"#define USE_NORMALMAP":"",t.normalMapObjectSpace?"#define USE_NORMALMAP_OBJECTSPACE":"",t.normalMapTangentSpace?"#define USE_NORMALMAP_TANGENTSPACE":"",t.displacementMap?"#define USE_DISPLACEMENTMAP":"",t.emissiveMap?"#define USE_EMISSIVEMAP":"",t.anisotropy?"#define USE_ANISOTROPY":"",t.anisotropyMap?"#define USE_ANISOTROPYMAP":"",t.clearcoatMap?"#define USE_CLEARCOATMAP":"",t.clearcoatRoughnessMap?"#define USE_CLEARCOAT_ROUGHNESSMAP":"",t.clearcoatNormalMap?"#define USE_CLEARCOAT_NORMALMAP":"",t.iridescenceMap?"#define USE_IRIDESCENCEMAP":"",t.iridescenceThicknessMap?"#define USE_IRIDESCENCE_THICKNESSMAP":"",t.specularMap?"#define USE_SPECULARMAP":"",t.specularColorMap?"#define USE_SPECULAR_COLORMAP":"",t.specularIntensityMap?"#define USE_SPECULAR_INTENSITYMAP":"",t.roughnessMap?"#define USE_ROUGHNESSMAP":"",t.metalnessMap?"#define USE_METALNESSMAP":"",t.alphaMap?"#define USE_ALPHAMAP":"",t.alphaHash?"#define USE_ALPHAHASH":"",t.transmission?"#define USE_TRANSMISSION":"",t.transmissionMap?"#define USE_TRANSMISSIONMAP":"",t.thicknessMap?"#define USE_THICKNESSMAP":"",t.sheenColorMap?"#define USE_SHEEN_COLORMAP":"",t.sheenRoughnessMap?"#define USE_SHEEN_ROUGHNESSMAP":"",t.mapUv?"#define MAP_UV "+t.mapUv:"",t.alphaMapUv?"#define ALPHAMAP_UV "+t.alphaMapUv:"",t.lightMapUv?"#define LIGHTMAP_UV "+t.lightMapUv:"",t.aoMapUv?"#define AOMAP_UV "+t.aoMapUv:"",t.emissiveMapUv?"#define EMISSIVEMAP_UV "+t.emissiveMapUv:"",t.bumpMapUv?"#define BUMPMAP_UV "+t.bumpMapUv:"",t.normalMapUv?"#define NORMALMAP_UV "+t.normalMapUv:"",t.displacementMapUv?"#define DISPLACEMENTMAP_UV "+t.displacementMapUv:"",t.metalnessMapUv?"#define METALNESSMAP_UV "+t.metalnessMapUv:"",t.roughnessMapUv?"#define ROUGHNESSMAP_UV "+t.roughnessMapUv:"",t.anisotropyMapUv?"#define ANISOTROPYMAP_UV "+t.anisotropyMapUv:"",t.clearcoatMapUv?"#define CLEARCOATMAP_UV "+t.clearcoatMapUv:"",t.clearcoatNormalMapUv?"#define CLEARCOAT_NORMALMAP_UV "+t.clearcoatNormalMapUv:"",t.clearcoatRoughnessMapUv?"#define CLEARCOAT_ROUGHNESSMAP_UV "+t.clearcoatRoughnessMapUv:"",t.iridescenceMapUv?"#define IRIDESCENCEMAP_UV "+t.iridescenceMapUv:"",t.iridescenceThicknessMapUv?"#define IRIDESCENCE_THICKNESSMAP_UV "+t.iridescenceThicknessMapUv:"",t.sheenColorMapUv?"#define SHEEN_COLORMAP_UV "+t.sheenColorMapUv:"",t.sheenRoughnessMapUv?"#define SHEEN_ROUGHNESSMAP_UV "+t.sheenRoughnessMapUv:"",t.specularMapUv?"#define SPECULARMAP_UV "+t.specularMapUv:"",t.specularColorMapUv?"#define SPECULAR_COLORMAP_UV "+t.specularColorMapUv:"",t.specularIntensityMapUv?"#define SPECULAR_INTENSITYMAP_UV "+t.specularIntensityMapUv:"",t.transmissionMapUv?"#define TRANSMISSIONMAP_UV "+t.transmissionMapUv:"",t.thicknessMapUv?"#define THICKNESSMAP_UV "+t.thicknessMapUv:"",t.vertexTangents&&t.flatShading===!1?"#define USE_TANGENT":"",t.vertexColors?"#define USE_COLOR":"",t.vertexAlphas?"#define USE_COLOR_ALPHA":"",t.vertexUv1s?"#define USE_UV1":"",t.vertexUv2s?"#define USE_UV2":"",t.vertexUv3s?"#define USE_UV3":"",t.pointsUvs?"#define USE_POINTS_UV":"",t.flatShading?"#define FLAT_SHADED":"",t.skinning?"#define USE_SKINNING":"",t.morphTargets?"#define USE_MORPHTARGETS":"",t.morphNormals&&t.flatShading===!1?"#define USE_MORPHNORMALS":"",t.morphColors?"#define USE_MORPHCOLORS":"",t.morphTargetsCount>0?"#define MORPHTARGETS_TEXTURE_STRIDE "+t.morphTextureStride:"",t.morphTargetsCount>0?"#define MORPHTARGETS_COUNT "+t.morphTargetsCount:"",t.doubleSided?"#define DOUBLE_SIDED":"",t.flipSided?"#define FLIP_SIDED":"",t.shadowMapEnabled?"#define USE_SHADOWMAP":"",t.shadowMapEnabled?"#define "+l:"",t.sizeAttenuation?"#define USE_SIZEATTENUATION":"",t.numLightProbes>0?"#define USE_LIGHT_PROBES":"",t.logarithmicDepthBuffer?"#define USE_LOGDEPTHBUF":"",t.reverseDepthBuffer?"#define USE_REVERSEDEPTHBUF":"","uniform mat4 modelMatrix;","uniform mat4 modelViewMatrix;","uniform mat4 projectionMatrix;","uniform mat4 viewMatrix;","uniform mat3 normalMatrix;","uniform vec3 cameraPosition;","uniform bool isOrthographic;","#ifdef USE_INSTANCING","	attribute mat4 instanceMatrix;","#endif","#ifdef USE_INSTANCING_COLOR","	attribute vec3 instanceColor;","#endif","#ifdef USE_INSTANCING_MORPH","	uniform sampler2D morphTexture;","#endif","attribute vec3 position;","attribute vec3 normal;","attribute vec2 uv;","#ifdef USE_UV1","	attribute vec2 uv1;","#endif","#ifdef USE_UV2","	attribute vec2 uv2;","#endif","#ifdef USE_UV3","	attribute vec2 uv3;","#endif","#ifdef USE_TANGENT","	attribute vec4 tangent;","#endif","#if defined( USE_COLOR_ALPHA )","	attribute vec4 color;","#elif defined( USE_COLOR )","	attribute vec3 color;","#endif","#ifdef USE_SKINNING","	attribute vec4 skinIndex;","	attribute vec4 skinWeight;","#endif",`
`].filter(Gr).join(`
`),v=[qh(t),"#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,f,t.useFog&&t.fog?"#define USE_FOG":"",t.useFog&&t.fogExp2?"#define FOG_EXP2":"",t.alphaToCoverage?"#define ALPHA_TO_COVERAGE":"",t.map?"#define USE_MAP":"",t.matcap?"#define USE_MATCAP":"",t.envMap?"#define USE_ENVMAP":"",t.envMap?"#define "+c:"",t.envMap?"#define "+h:"",t.envMap?"#define "+u:"",d?"#define CUBEUV_TEXEL_WIDTH "+d.texelWidth:"",d?"#define CUBEUV_TEXEL_HEIGHT "+d.texelHeight:"",d?"#define CUBEUV_MAX_MIP "+d.maxMip+".0":"",t.lightMap?"#define USE_LIGHTMAP":"",t.aoMap?"#define USE_AOMAP":"",t.bumpMap?"#define USE_BUMPMAP":"",t.normalMap?"#define USE_NORMALMAP":"",t.normalMapObjectSpace?"#define USE_NORMALMAP_OBJECTSPACE":"",t.normalMapTangentSpace?"#define USE_NORMALMAP_TANGENTSPACE":"",t.emissiveMap?"#define USE_EMISSIVEMAP":"",t.anisotropy?"#define USE_ANISOTROPY":"",t.anisotropyMap?"#define USE_ANISOTROPYMAP":"",t.clearcoat?"#define USE_CLEARCOAT":"",t.clearcoatMap?"#define USE_CLEARCOATMAP":"",t.clearcoatRoughnessMap?"#define USE_CLEARCOAT_ROUGHNESSMAP":"",t.clearcoatNormalMap?"#define USE_CLEARCOAT_NORMALMAP":"",t.dispersion?"#define USE_DISPERSION":"",t.iridescence?"#define USE_IRIDESCENCE":"",t.iridescenceMap?"#define USE_IRIDESCENCEMAP":"",t.iridescenceThicknessMap?"#define USE_IRIDESCENCE_THICKNESSMAP":"",t.specularMap?"#define USE_SPECULARMAP":"",t.specularColorMap?"#define USE_SPECULAR_COLORMAP":"",t.specularIntensityMap?"#define USE_SPECULAR_INTENSITYMAP":"",t.roughnessMap?"#define USE_ROUGHNESSMAP":"",t.metalnessMap?"#define USE_METALNESSMAP":"",t.alphaMap?"#define USE_ALPHAMAP":"",t.alphaTest?"#define USE_ALPHATEST":"",t.alphaHash?"#define USE_ALPHAHASH":"",t.sheen?"#define USE_SHEEN":"",t.sheenColorMap?"#define USE_SHEEN_COLORMAP":"",t.sheenRoughnessMap?"#define USE_SHEEN_ROUGHNESSMAP":"",t.transmission?"#define USE_TRANSMISSION":"",t.transmissionMap?"#define USE_TRANSMISSIONMAP":"",t.thicknessMap?"#define USE_THICKNESSMAP":"",t.vertexTangents&&t.flatShading===!1?"#define USE_TANGENT":"",t.vertexColors||t.instancingColor||t.batchingColor?"#define USE_COLOR":"",t.vertexAlphas?"#define USE_COLOR_ALPHA":"",t.vertexUv1s?"#define USE_UV1":"",t.vertexUv2s?"#define USE_UV2":"",t.vertexUv3s?"#define USE_UV3":"",t.pointsUvs?"#define USE_POINTS_UV":"",t.gradientMap?"#define USE_GRADIENTMAP":"",t.flatShading?"#define FLAT_SHADED":"",t.doubleSided?"#define DOUBLE_SIDED":"",t.flipSided?"#define FLIP_SIDED":"",t.shadowMapEnabled?"#define USE_SHADOWMAP":"",t.shadowMapEnabled?"#define "+l:"",t.premultipliedAlpha?"#define PREMULTIPLIED_ALPHA":"",t.numLightProbes>0?"#define USE_LIGHT_PROBES":"",t.decodeVideoTexture?"#define DECODE_VIDEO_TEXTURE":"",t.decodeVideoTextureEmissive?"#define DECODE_VIDEO_TEXTURE_EMISSIVE":"",t.logarithmicDepthBuffer?"#define USE_LOGDEPTHBUF":"",t.reverseDepthBuffer?"#define USE_REVERSEDEPTHBUF":"","uniform mat4 viewMatrix;","uniform vec3 cameraPosition;","uniform bool isOrthographic;",t.toneMapping!==0?"#define TONE_MAPPING":"",t.toneMapping!==0?Ye.tonemapping_pars_fragment:"",t.toneMapping!==0?hf("toneMapping",t.toneMapping):"",t.dithering?"#define DITHERING":"",t.opaque?"#define OPAQUE":"",Ye.colorspace_pars_fragment,cf("linearToOutputTexel",t.outputColorSpace),uf(),t.useDepthPacking?"#define DEPTH_PACKING "+t.depthPacking:"",`
`].filter(Gr).join(`
`)),s=kl(s),s=Gh(s,t),s=Vh(s,t),o=kl(o),o=Gh(o,t),o=Vh(o,t),s=Hh(s),o=Hh(o),t.isRawShaderMaterial!==!0&&(g=`#version 300 es
`,m=[p,"#define attribute in","#define varying out","#define texture2D texture"].join(`
`)+`
`+m,v=["#define varying in",t.glslVersion===nh?"":"layout(location = 0) out highp vec4 pc_fragColor;",t.glslVersion===nh?"":"#define gl_FragColor pc_fragColor","#define gl_FragDepthEXT gl_FragDepth","#define texture2D texture","#define textureCube texture","#define texture2DProj textureProj","#define texture2DLodEXT textureLod","#define texture2DProjLodEXT textureProjLod","#define textureCubeLodEXT textureLod","#define texture2DGradEXT textureGrad","#define texture2DProjGradEXT textureProjGrad","#define textureCubeGradEXT textureGrad"].join(`
`)+`
`+v);let b=g+m+s,_=g+v+o,w=zh(n,n.VERTEX_SHADER,b),T=zh(n,n.FRAGMENT_SHADER,_);function P(V){if(r.debug.checkShaderErrors){let G=n.getProgramInfoLog(x).trim(),j=n.getShaderInfoLog(w).trim(),q=n.getShaderInfoLog(T).trim(),te=!0,ie=!0;if(n.getProgramParameter(x,n.LINK_STATUS)===!1)if(te=!1,typeof r.debug.onShaderError=="function")r.debug.onShaderError(n,x,w,T);else{let ue=Bh(n,w,"vertex"),oe=Bh(n,T,"fragment");console.error("THREE.WebGLProgram: Shader Error "+n.getError()+" - VALIDATE_STATUS "+n.getProgramParameter(x,n.VALIDATE_STATUS)+`

Material Name: `+V.name+`
Material Type: `+V.type+`

Program Info Log: `+G+`
`+ue+`
`+oe)}else G!==""?console.warn("THREE.WebGLProgram: Program Info Log:",G):j!==""&&q!==""||(ie=!1);ie&&(V.diagnostics={runnable:te,programLog:G,vertexShader:{log:j,prefix:m},fragmentShader:{log:q,prefix:v}})}n.deleteShader(w),n.deleteShader(T),D=new cr(n,x),O=(function(G,j){let q={},te=G.getProgramParameter(j,G.ACTIVE_ATTRIBUTES);for(let ie=0;ie<te;ie++){let ue=G.getActiveAttrib(j,ie),oe=ue.name,ne=1;ue.type===G.FLOAT_MAT2&&(ne=2),ue.type===G.FLOAT_MAT3&&(ne=3),ue.type===G.FLOAT_MAT4&&(ne=4),q[oe]={type:ue.type,location:G.getAttribLocation(j,oe),locationSize:ne}}return q})(n,x)}let D,O;n.attachShader(x,w),n.attachShader(x,T),t.index0AttributeName!==void 0?n.bindAttribLocation(x,0,t.index0AttributeName):t.morphTargets===!0&&n.bindAttribLocation(x,0,"position"),n.linkProgram(x),this.getUniforms=function(){return D===void 0&&P(this),D},this.getAttributes=function(){return O===void 0&&P(this),O};let B=t.rendererExtensionParallelShaderCompile===!1;return this.isReady=function(){return B===!1&&(B=n.getProgramParameter(x,37297)),B},this.destroy=function(){i.releaseStatesOfProgram(this),n.deleteProgram(x),this.program=void 0},this.type=t.shaderType,this.name=t.shaderName,this.id=lf++,this.cacheKey=e,this.usedTimes=1,this.program=x,this.vertexShader=w,this.fragmentShader=T,this}var bf=0,Ul=class{constructor(){this.shaderCache=new Map,this.materialCache=new Map}update(e){let t=e.vertexShader,i=e.fragmentShader,n=this._getShaderStage(t),a=this._getShaderStage(i),s=this._getShaderCacheForMaterial(e);return s.has(n)===!1&&(s.add(n),n.usedTimes++),s.has(a)===!1&&(s.add(a),a.usedTimes++),this}remove(e){let t=this.materialCache.get(e);for(let i of t)i.usedTimes--,i.usedTimes===0&&this.shaderCache.delete(i.code);return this.materialCache.delete(e),this}getVertexShaderID(e){return this._getShaderStage(e.vertexShader).id}getFragmentShaderID(e){return this._getShaderStage(e.fragmentShader).id}dispose(){this.shaderCache.clear(),this.materialCache.clear()}_getShaderCacheForMaterial(e){let t=this.materialCache,i=t.get(e);return i===void 0&&(i=new Set,t.set(e,i)),i}_getShaderStage(e){let t=this.shaderCache,i=t.get(e);return i===void 0&&(i=new Nl(e),t.set(e,i)),i}},Nl=class{constructor(e){this.id=bf++,this.code=e,this.usedTimes=0}};function xf(r,e,t,i,n,a,s){let o=new gs,l=new Ul,c=new Set,h=[],u=n.logarithmicDepthBuffer,d=n.vertexTextures,p=n.precision,f={MeshDepthMaterial:"depth",MeshDistanceMaterial:"distanceRGBA",MeshNormalMaterial:"normal",MeshBasicMaterial:"basic",MeshLambertMaterial:"lambert",MeshPhongMaterial:"phong",MeshToonMaterial:"toon",MeshStandardMaterial:"physical",MeshPhysicalMaterial:"physical",MeshMatcapMaterial:"matcap",LineBasicMaterial:"basic",LineDashedMaterial:"dashed",PointsMaterial:"points",ShadowMaterial:"shadow",SpriteMaterial:"sprite"};function x(m){return c.add(m),m===0?"uv":`uv${m}`}return{getParameters:function(m,v,g,b,_){let w=b.fog,T=_.geometry,P=m.isMeshStandardMaterial?b.environment:null,D=(m.isMeshStandardMaterial?t:e).get(m.envMap||P),O=D&&D.mapping===Gs?D.image.height:null,B=f[m.type];m.precision!==null&&(p=n.getMaxPrecision(m.precision),p!==m.precision&&console.warn("THREE.WebGLProgram.getParameters:",m.precision,"not supported, using",p,"instead."));let V=T.morphAttributes.position||T.morphAttributes.normal||T.morphAttributes.color,G=V!==void 0?V.length:0,j,q,te,ie,ue=0;if(T.morphAttributes.position!==void 0&&(ue=1),T.morphAttributes.normal!==void 0&&(ue=2),T.morphAttributes.color!==void 0&&(ue=3),B){let ge=ki[B];j=ge.vertexShader,q=ge.fragmentShader}else j=m.vertexShader,q=m.fragmentShader,l.update(m),te=l.getVertexShaderID(m),ie=l.getFragmentShaderID(m);let oe=r.getRenderTarget(),ne=r.state.buffers.depth.getReversed(),Pe=_.isInstancedMesh===!0,ee=_.isBatchedMesh===!0,pe=!!m.map,Te=!!m.matcap,ce=!!D,de=!!m.aoMap,S=!!m.lightMap,y=!!m.bumpMap,I=!!m.normalMap,L=!!m.displacementMap,C=!!m.emissiveMap,U=!!m.metalnessMap,M=!!m.roughnessMap,R=m.anisotropy>0,z=m.clearcoat>0,$=m.dispersion>0,F=m.iridescence>0,Q=m.sheen>0,K=m.transmission>0,se=R&&!!m.anisotropyMap,Me=z&&!!m.clearcoatMap,Se=z&&!!m.clearcoatNormalMap,Ae=z&&!!m.clearcoatRoughnessMap,De=F&&!!m.iridescenceMap,qe=F&&!!m.iridescenceThicknessMap,Be=Q&&!!m.sheenColorMap,_e=Q&&!!m.sheenRoughnessMap,Ge=!!m.specularMap,it=!!m.specularColorMap,re=!!m.specularIntensityMap,Y=K&&!!m.transmissionMap,N=K&&!!m.thicknessMap,J=!!m.gradientMap,ve=!!m.alphaMap,Re=m.alphaTest>0,Ce=!!m.alphaHash,ye=!!m.extensions,be=0;m.toneMapped&&(oe!==null&&oe.isXRRenderTarget!==!0||(be=r.toneMapping));let k={shaderID:B,shaderType:m.type,shaderName:m.name,vertexShader:j,fragmentShader:q,defines:m.defines,customVertexShaderID:te,customFragmentShaderID:ie,isRawShaderMaterial:m.isRawShaderMaterial===!0,glslVersion:m.glslVersion,precision:p,batching:ee,batchingColor:ee&&_._colorsTexture!==null,instancing:Pe,instancingColor:Pe&&_.instanceColor!==null,instancingMorph:Pe&&_.morphTexture!==null,supportsVertexTextures:d,outputColorSpace:oe===null?r.outputColorSpace:oe.isXRRenderTarget===!0?oe.texture.colorSpace:wr,alphaToCoverage:!!m.alphaToCoverage,map:pe,matcap:Te,envMap:ce,envMapMode:ce&&D.mapping,envMapCubeUVHeight:O,aoMap:de,lightMap:S,bumpMap:y,normalMap:I,displacementMap:d&&L,emissiveMap:C,normalMapObjectSpace:I&&m.normalMapType===1,normalMapTangentSpace:I&&m.normalMapType===0,metalnessMap:U,roughnessMap:M,anisotropy:R,anisotropyMap:se,clearcoat:z,clearcoatMap:Me,clearcoatNormalMap:Se,clearcoatRoughnessMap:Ae,dispersion:$,iridescence:F,iridescenceMap:De,iridescenceThicknessMap:qe,sheen:Q,sheenColorMap:Be,sheenRoughnessMap:_e,specularMap:Ge,specularColorMap:it,specularIntensityMap:re,transmission:K,transmissionMap:Y,thicknessMap:N,gradientMap:J,opaque:m.transparent===!1&&m.blending===1&&m.alphaToCoverage===!1,alphaMap:ve,alphaTest:Re,alphaHash:Ce,combine:m.combine,mapUv:pe&&x(m.map.channel),aoMapUv:de&&x(m.aoMap.channel),lightMapUv:S&&x(m.lightMap.channel),bumpMapUv:y&&x(m.bumpMap.channel),normalMapUv:I&&x(m.normalMap.channel),displacementMapUv:L&&x(m.displacementMap.channel),emissiveMapUv:C&&x(m.emissiveMap.channel),metalnessMapUv:U&&x(m.metalnessMap.channel),roughnessMapUv:M&&x(m.roughnessMap.channel),anisotropyMapUv:se&&x(m.anisotropyMap.channel),clearcoatMapUv:Me&&x(m.clearcoatMap.channel),clearcoatNormalMapUv:Se&&x(m.clearcoatNormalMap.channel),clearcoatRoughnessMapUv:Ae&&x(m.clearcoatRoughnessMap.channel),iridescenceMapUv:De&&x(m.iridescenceMap.channel),iridescenceThicknessMapUv:qe&&x(m.iridescenceThicknessMap.channel),sheenColorMapUv:Be&&x(m.sheenColorMap.channel),sheenRoughnessMapUv:_e&&x(m.sheenRoughnessMap.channel),specularMapUv:Ge&&x(m.specularMap.channel),specularColorMapUv:it&&x(m.specularColorMap.channel),specularIntensityMapUv:re&&x(m.specularIntensityMap.channel),transmissionMapUv:Y&&x(m.transmissionMap.channel),thicknessMapUv:N&&x(m.thicknessMap.channel),alphaMapUv:ve&&x(m.alphaMap.channel),vertexTangents:!!T.attributes.tangent&&(I||R),vertexColors:m.vertexColors,vertexAlphas:m.vertexColors===!0&&!!T.attributes.color&&T.attributes.color.itemSize===4,pointsUvs:_.isPoints===!0&&!!T.attributes.uv&&(pe||ve),fog:!!w,useFog:m.fog===!0,fogExp2:!!w&&w.isFogExp2,flatShading:m.flatShading===!0,sizeAttenuation:m.sizeAttenuation===!0,logarithmicDepthBuffer:u,reverseDepthBuffer:ne,skinning:_.isSkinnedMesh===!0,morphTargets:T.morphAttributes.position!==void 0,morphNormals:T.morphAttributes.normal!==void 0,morphColors:T.morphAttributes.color!==void 0,morphTargetsCount:G,morphTextureStride:ue,numDirLights:v.directional.length,numPointLights:v.point.length,numSpotLights:v.spot.length,numSpotLightMaps:v.spotLightMap.length,numRectAreaLights:v.rectArea.length,numHemiLights:v.hemi.length,numDirLightShadows:v.directionalShadowMap.length,numPointLightShadows:v.pointShadowMap.length,numSpotLightShadows:v.spotShadowMap.length,numSpotLightShadowsWithMaps:v.numSpotLightShadowsWithMaps,numLightProbes:v.numLightProbes,numClippingPlanes:s.numPlanes,numClipIntersection:s.numIntersection,dithering:m.dithering,shadowMapEnabled:r.shadowMap.enabled&&g.length>0,shadowMapType:r.shadowMap.type,toneMapping:be,decodeVideoTexture:pe&&m.map.isVideoTexture===!0&&nt.getTransfer(m.map.colorSpace)===ht,decodeVideoTextureEmissive:C&&m.emissiveMap.isVideoTexture===!0&&nt.getTransfer(m.emissiveMap.colorSpace)===ht,premultipliedAlpha:m.premultipliedAlpha,doubleSided:m.side===2,flipSided:m.side===1,useDepthPacking:m.depthPacking>=0,depthPacking:m.depthPacking||0,index0AttributeName:m.index0AttributeName,extensionClipCullDistance:ye&&m.extensions.clipCullDistance===!0&&i.has("WEBGL_clip_cull_distance"),extensionMultiDraw:(ye&&m.extensions.multiDraw===!0||ee)&&i.has("WEBGL_multi_draw"),rendererExtensionParallelShaderCompile:i.has("KHR_parallel_shader_compile"),customProgramCacheKey:m.customProgramCacheKey()};return k.vertexUv1s=c.has(1),k.vertexUv2s=c.has(2),k.vertexUv3s=c.has(3),c.clear(),k},getProgramCacheKey:function(m){let v=[];if(m.shaderID?v.push(m.shaderID):(v.push(m.customVertexShaderID),v.push(m.customFragmentShaderID)),m.defines!==void 0)for(let g in m.defines)v.push(g),v.push(m.defines[g]);return m.isRawShaderMaterial===!1&&((function(g,b){g.push(b.precision),g.push(b.outputColorSpace),g.push(b.envMapMode),g.push(b.envMapCubeUVHeight),g.push(b.mapUv),g.push(b.alphaMapUv),g.push(b.lightMapUv),g.push(b.aoMapUv),g.push(b.bumpMapUv),g.push(b.normalMapUv),g.push(b.displacementMapUv),g.push(b.emissiveMapUv),g.push(b.metalnessMapUv),g.push(b.roughnessMapUv),g.push(b.anisotropyMapUv),g.push(b.clearcoatMapUv),g.push(b.clearcoatNormalMapUv),g.push(b.clearcoatRoughnessMapUv),g.push(b.iridescenceMapUv),g.push(b.iridescenceThicknessMapUv),g.push(b.sheenColorMapUv),g.push(b.sheenRoughnessMapUv),g.push(b.specularMapUv),g.push(b.specularColorMapUv),g.push(b.specularIntensityMapUv),g.push(b.transmissionMapUv),g.push(b.thicknessMapUv),g.push(b.combine),g.push(b.fogExp2),g.push(b.sizeAttenuation),g.push(b.morphTargetsCount),g.push(b.morphAttributeCount),g.push(b.numDirLights),g.push(b.numPointLights),g.push(b.numSpotLights),g.push(b.numSpotLightMaps),g.push(b.numHemiLights),g.push(b.numRectAreaLights),g.push(b.numDirLightShadows),g.push(b.numPointLightShadows),g.push(b.numSpotLightShadows),g.push(b.numSpotLightShadowsWithMaps),g.push(b.numLightProbes),g.push(b.shadowMapType),g.push(b.toneMapping),g.push(b.numClippingPlanes),g.push(b.numClipIntersection),g.push(b.depthPacking)})(v,m),(function(g,b){o.disableAll(),b.supportsVertexTextures&&o.enable(0),b.instancing&&o.enable(1),b.instancingColor&&o.enable(2),b.instancingMorph&&o.enable(3),b.matcap&&o.enable(4),b.envMap&&o.enable(5),b.normalMapObjectSpace&&o.enable(6),b.normalMapTangentSpace&&o.enable(7),b.clearcoat&&o.enable(8),b.iridescence&&o.enable(9),b.alphaTest&&o.enable(10),b.vertexColors&&o.enable(11),b.vertexAlphas&&o.enable(12),b.vertexUv1s&&o.enable(13),b.vertexUv2s&&o.enable(14),b.vertexUv3s&&o.enable(15),b.vertexTangents&&o.enable(16),b.anisotropy&&o.enable(17),b.alphaHash&&o.enable(18),b.batching&&o.enable(19),b.dispersion&&o.enable(20),b.batchingColor&&o.enable(21),g.push(o.mask),o.disableAll(),b.fog&&o.enable(0),b.useFog&&o.enable(1),b.flatShading&&o.enable(2),b.logarithmicDepthBuffer&&o.enable(3),b.reverseDepthBuffer&&o.enable(4),b.skinning&&o.enable(5),b.morphTargets&&o.enable(6),b.morphNormals&&o.enable(7),b.morphColors&&o.enable(8),b.premultipliedAlpha&&o.enable(9),b.shadowMapEnabled&&o.enable(10),b.doubleSided&&o.enable(11),b.flipSided&&o.enable(12),b.useDepthPacking&&o.enable(13),b.dithering&&o.enable(14),b.transmission&&o.enable(15),b.sheen&&o.enable(16),b.opaque&&o.enable(17),b.pointsUvs&&o.enable(18),b.decodeVideoTexture&&o.enable(19),b.decodeVideoTextureEmissive&&o.enable(20),b.alphaToCoverage&&o.enable(21),g.push(o.mask)})(v,m),v.push(r.outputColorSpace)),v.push(m.customProgramCacheKey),v.join()},getUniforms:function(m){let v=f[m.type],g;if(v){let b=ki[v];g=rp.clone(b.uniforms)}else g=m.uniforms;return g},acquireProgram:function(m,v){let g;for(let b=0,_=h.length;b<_;b++){let w=h[b];if(w.cacheKey===v){g=w,++g.usedTimes;break}}return g===void 0&&(g=new vf(r,v,m,a),h.push(g)),g},releaseProgram:function(m){if(--m.usedTimes==0){let v=h.indexOf(m);h[v]=h[h.length-1],h.pop(),m.destroy()}},releaseShaderCache:function(m){l.remove(m)},programs:h,dispose:function(){l.dispose()}}}function _f(){let r=new WeakMap;return{has:function(e){return r.has(e)},get:function(e){let t=r.get(e);return t===void 0&&(t={},r.set(e,t)),t},remove:function(e){r.delete(e)},update:function(e,t,i){r.get(e)[t]=i},dispose:function(){r=new WeakMap}}}function yf(r,e){return r.groupOrder!==e.groupOrder?r.groupOrder-e.groupOrder:r.renderOrder!==e.renderOrder?r.renderOrder-e.renderOrder:r.material.id!==e.material.id?r.material.id-e.material.id:r.z!==e.z?r.z-e.z:r.id-e.id}function Wh(r,e){return r.groupOrder!==e.groupOrder?r.groupOrder-e.groupOrder:r.renderOrder!==e.renderOrder?r.renderOrder-e.renderOrder:r.z!==e.z?e.z-r.z:r.id-e.id}function jh(){let r=[],e=0,t=[],i=[],n=[];function a(s,o,l,c,h,u){let d=r[e];return d===void 0?(d={id:s.id,object:s,geometry:o,material:l,groupOrder:c,renderOrder:s.renderOrder,z:h,group:u},r[e]=d):(d.id=s.id,d.object=s,d.geometry=o,d.material=l,d.groupOrder=c,d.renderOrder=s.renderOrder,d.z=h,d.group=u),e++,d}return{opaque:t,transmissive:i,transparent:n,init:function(){e=0,t.length=0,i.length=0,n.length=0},push:function(s,o,l,c,h,u){let d=a(s,o,l,c,h,u);l.transmission>0?i.push(d):l.transparent===!0?n.push(d):t.push(d)},unshift:function(s,o,l,c,h,u){let d=a(s,o,l,c,h,u);l.transmission>0?i.unshift(d):l.transparent===!0?n.unshift(d):t.unshift(d)},finish:function(){for(let s=e,o=r.length;s<o;s++){let l=r[s];if(l.id===null)break;l.id=null,l.object=null,l.geometry=null,l.material=null,l.group=null}},sort:function(s,o){t.length>1&&t.sort(s||yf),i.length>1&&i.sort(o||Wh),n.length>1&&n.sort(o||Wh)}}}function Mf(){let r=new WeakMap;return{get:function(e,t){let i=r.get(e),n;return i===void 0?(n=new jh,r.set(e,[n])):t>=i.length?(n=new jh,i.push(n)):n=i[t],n},dispose:function(){r=new WeakMap}}}function Sf(){let r={};return{get:function(e){if(r[e.id]!==void 0)return r[e.id];let t;switch(e.type){case"DirectionalLight":t={direction:new E,color:new me};break;case"SpotLight":t={position:new E,direction:new E,color:new me,distance:0,coneCos:0,penumbraCos:0,decay:0};break;case"PointLight":t={position:new E,color:new me,distance:0,decay:0};break;case"HemisphereLight":t={direction:new E,skyColor:new me,groundColor:new me};break;case"RectAreaLight":t={color:new me,position:new E,halfWidth:new E,halfHeight:new E}}return r[e.id]=t,t}}}var wf=0;function Tf(r,e){return(e.castShadow?2:0)-(r.castShadow?2:0)+(e.map?1:0)-(r.map?1:0)}function Ef(r){let e=new Sf,t=(function(){let o={};return{get:function(l){if(o[l.id]!==void 0)return o[l.id];let c;switch(l.type){case"DirectionalLight":case"SpotLight":c={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new le};break;case"PointLight":c={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new le,shadowCameraNear:1,shadowCameraFar:1e3}}return o[l.id]=c,c}}})(),i={version:0,hash:{directionalLength:-1,pointLength:-1,spotLength:-1,rectAreaLength:-1,hemiLength:-1,numDirectionalShadows:-1,numPointShadows:-1,numSpotShadows:-1,numSpotMaps:-1,numLightProbes:-1},ambient:[0,0,0],probe:[],directional:[],directionalShadow:[],directionalShadowMap:[],directionalShadowMatrix:[],spot:[],spotLightMap:[],spotShadow:[],spotShadowMap:[],spotLightMatrix:[],rectArea:[],rectAreaLTC1:null,rectAreaLTC2:null,point:[],pointShadow:[],pointShadowMap:[],pointShadowMatrix:[],hemi:[],numSpotLightShadowsWithMaps:0,numLightProbes:0};for(let o=0;o<9;o++)i.probe.push(new E);let n=new E,a=new We,s=new We;return{setup:function(o){let l=0,c=0,h=0;for(let P=0;P<9;P++)i.probe[P].set(0,0,0);let u=0,d=0,p=0,f=0,x=0,m=0,v=0,g=0,b=0,_=0,w=0;o.sort(Tf);for(let P=0,D=o.length;P<D;P++){let O=o[P],B=O.color,V=O.intensity,G=O.distance,j=O.shadow&&O.shadow.map?O.shadow.map.texture:null;if(O.isAmbientLight)l+=B.r*V,c+=B.g*V,h+=B.b*V;else if(O.isLightProbe){for(let q=0;q<9;q++)i.probe[q].addScaledVector(O.sh.coefficients[q],V);w++}else if(O.isDirectionalLight){let q=e.get(O);if(q.color.copy(O.color).multiplyScalar(O.intensity),O.castShadow){let te=O.shadow,ie=t.get(O);ie.shadowIntensity=te.intensity,ie.shadowBias=te.bias,ie.shadowNormalBias=te.normalBias,ie.shadowRadius=te.radius,ie.shadowMapSize=te.mapSize,i.directionalShadow[u]=ie,i.directionalShadowMap[u]=j,i.directionalShadowMatrix[u]=O.shadow.matrix,m++}i.directional[u]=q,u++}else if(O.isSpotLight){let q=e.get(O);q.position.setFromMatrixPosition(O.matrixWorld),q.color.copy(B).multiplyScalar(V),q.distance=G,q.coneCos=Math.cos(O.angle),q.penumbraCos=Math.cos(O.angle*(1-O.penumbra)),q.decay=O.decay,i.spot[p]=q;let te=O.shadow;if(O.map&&(i.spotLightMap[b]=O.map,b++,te.updateMatrices(O),O.castShadow&&_++),i.spotLightMatrix[p]=te.matrix,O.castShadow){let ie=t.get(O);ie.shadowIntensity=te.intensity,ie.shadowBias=te.bias,ie.shadowNormalBias=te.normalBias,ie.shadowRadius=te.radius,ie.shadowMapSize=te.mapSize,i.spotShadow[p]=ie,i.spotShadowMap[p]=j,g++}p++}else if(O.isRectAreaLight){let q=e.get(O);q.color.copy(B).multiplyScalar(V),q.halfWidth.set(.5*O.width,0,0),q.halfHeight.set(0,.5*O.height,0),i.rectArea[f]=q,f++}else if(O.isPointLight){let q=e.get(O);if(q.color.copy(O.color).multiplyScalar(O.intensity),q.distance=O.distance,q.decay=O.decay,O.castShadow){let te=O.shadow,ie=t.get(O);ie.shadowIntensity=te.intensity,ie.shadowBias=te.bias,ie.shadowNormalBias=te.normalBias,ie.shadowRadius=te.radius,ie.shadowMapSize=te.mapSize,ie.shadowCameraNear=te.camera.near,ie.shadowCameraFar=te.camera.far,i.pointShadow[d]=ie,i.pointShadowMap[d]=j,i.pointShadowMatrix[d]=O.shadow.matrix,v++}i.point[d]=q,d++}else if(O.isHemisphereLight){let q=e.get(O);q.skyColor.copy(O.color).multiplyScalar(V),q.groundColor.copy(O.groundColor).multiplyScalar(V),i.hemi[x]=q,x++}}f>0&&(r.has("OES_texture_float_linear")===!0?(i.rectAreaLTC1=xe.LTC_FLOAT_1,i.rectAreaLTC2=xe.LTC_FLOAT_2):(i.rectAreaLTC1=xe.LTC_HALF_1,i.rectAreaLTC2=xe.LTC_HALF_2)),i.ambient[0]=l,i.ambient[1]=c,i.ambient[2]=h;let T=i.hash;T.directionalLength===u&&T.pointLength===d&&T.spotLength===p&&T.rectAreaLength===f&&T.hemiLength===x&&T.numDirectionalShadows===m&&T.numPointShadows===v&&T.numSpotShadows===g&&T.numSpotMaps===b&&T.numLightProbes===w||(i.directional.length=u,i.spot.length=p,i.rectArea.length=f,i.point.length=d,i.hemi.length=x,i.directionalShadow.length=m,i.directionalShadowMap.length=m,i.pointShadow.length=v,i.pointShadowMap.length=v,i.spotShadow.length=g,i.spotShadowMap.length=g,i.directionalShadowMatrix.length=m,i.pointShadowMatrix.length=v,i.spotLightMatrix.length=g+b-_,i.spotLightMap.length=b,i.numSpotLightShadowsWithMaps=_,i.numLightProbes=w,T.directionalLength=u,T.pointLength=d,T.spotLength=p,T.rectAreaLength=f,T.hemiLength=x,T.numDirectionalShadows=m,T.numPointShadows=v,T.numSpotShadows=g,T.numSpotMaps=b,T.numLightProbes=w,i.version=wf++)},setupView:function(o,l){let c=0,h=0,u=0,d=0,p=0,f=l.matrixWorldInverse;for(let x=0,m=o.length;x<m;x++){let v=o[x];if(v.isDirectionalLight){let g=i.directional[c];g.direction.setFromMatrixPosition(v.matrixWorld),n.setFromMatrixPosition(v.target.matrixWorld),g.direction.sub(n),g.direction.transformDirection(f),c++}else if(v.isSpotLight){let g=i.spot[u];g.position.setFromMatrixPosition(v.matrixWorld),g.position.applyMatrix4(f),g.direction.setFromMatrixPosition(v.matrixWorld),n.setFromMatrixPosition(v.target.matrixWorld),g.direction.sub(n),g.direction.transformDirection(f),u++}else if(v.isRectAreaLight){let g=i.rectArea[d];g.position.setFromMatrixPosition(v.matrixWorld),g.position.applyMatrix4(f),s.identity(),a.copy(v.matrixWorld),a.premultiply(f),s.extractRotation(a),g.halfWidth.set(.5*v.width,0,0),g.halfHeight.set(0,.5*v.height,0),g.halfWidth.applyMatrix4(s),g.halfHeight.applyMatrix4(s),d++}else if(v.isPointLight){let g=i.point[h];g.position.setFromMatrixPosition(v.matrixWorld),g.position.applyMatrix4(f),h++}else if(v.isHemisphereLight){let g=i.hemi[p];g.direction.setFromMatrixPosition(v.matrixWorld),g.direction.transformDirection(f),p++}}},state:i}}function Xh(r){let e=new Ef(r),t=[],i=[],n={lightsArray:t,shadowsArray:i,camera:null,lights:e,transmissionRenderTarget:{}};return{init:function(a){n.camera=a,t.length=0,i.length=0},state:n,setupLights:function(){e.setup(t)},setupLightsView:function(a){e.setupView(t,a)},pushLight:function(a){t.push(a)},pushShadow:function(a){i.push(a)}}}function Af(r){let e=new WeakMap;return{get:function(t,i=0){let n=e.get(t),a;return n===void 0?(a=new Xh(r),e.set(t,[a])):i>=n.length?(a=new Xh(r),n.push(a)):a=n[i],a},dispose:function(){e=new WeakMap}}}var ia=class extends zi{static get type(){return"MeshDepthMaterial"}constructor(e){super(),this.isMeshDepthMaterial=!0,this.depthPacking=3200,this.map=null,this.alphaMap=null,this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.wireframe=!1,this.wireframeLinewidth=1,this.setValues(e)}copy(e){return super.copy(e),this.depthPacking=e.depthPacking,this.map=e.map,this.alphaMap=e.alphaMap,this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this}},Ol=class extends zi{static get type(){return"MeshDistanceMaterial"}constructor(e){super(),this.isMeshDistanceMaterial=!0,this.map=null,this.alphaMap=null,this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.setValues(e)}copy(e){return super.copy(e),this.map=e.map,this.alphaMap=e.alphaMap,this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this}};function Rf(r,e,t){let i=new br,n=new le,a=new le,s=new st,o=new ia({depthPacking:3201}),l=new Ol,c={},h=t.maxTextureSize,u={[pd]:1,[Sr]:0,[ei]:2},d=new Kt({defines:{VSM_SAMPLES:8},uniforms:{shadow_pass:{value:null},resolution:{value:new le},radius:{value:4}},vertexShader:`void main() {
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
}`}),p=d.clone();p.defines.HORIZONTAL_PASS=1;let f=new at;f.setAttribute("position",new Tt(new Float32Array([-1,-1,.5,3,-1,.5,-1,3,.5]),3));let x=new Oe(f,d),m=this;this.enabled=!1,this.autoUpdate=!0,this.needsUpdate=!1,this.type=1;let v=this.type;function g(T,P){let D=e.update(x);d.defines.VSM_SAMPLES!==T.blurSamples&&(d.defines.VSM_SAMPLES=T.blurSamples,p.defines.VSM_SAMPLES=T.blurSamples,d.needsUpdate=!0,p.needsUpdate=!0),T.mapPass===null&&(T.mapPass=new Ai(n.x,n.y)),d.uniforms.shadow_pass.value=T.map.texture,d.uniforms.resolution.value=T.mapSize,d.uniforms.radius.value=T.radius,r.setRenderTarget(T.mapPass),r.clear(),r.renderBufferDirect(P,null,D,d,x,null),p.uniforms.shadow_pass.value=T.mapPass.texture,p.uniforms.resolution.value=T.mapSize,p.uniforms.radius.value=T.radius,r.setRenderTarget(T.map),r.clear(),r.renderBufferDirect(P,null,D,p,x,null)}function b(T,P,D,O){let B=null,V=D.isPointLight===!0?T.customDistanceMaterial:T.customDepthMaterial;if(V!==void 0)B=V;else if(B=D.isPointLight===!0?l:o,r.localClippingEnabled&&P.clipShadows===!0&&Array.isArray(P.clippingPlanes)&&P.clippingPlanes.length!==0||P.displacementMap&&P.displacementScale!==0||P.alphaMap&&P.alphaTest>0||P.map&&P.alphaTest>0){let G=B.uuid,j=P.uuid,q=c[G];q===void 0&&(q={},c[G]=q);let te=q[j];te===void 0&&(te=B.clone(),q[j]=te,P.addEventListener("dispose",w)),B=te}return B.visible=P.visible,B.wireframe=P.wireframe,B.side=O===3?P.shadowSide!==null?P.shadowSide:P.side:P.shadowSide!==null?P.shadowSide:u[P.side],B.alphaMap=P.alphaMap,B.alphaTest=P.alphaTest,B.map=P.map,B.clipShadows=P.clipShadows,B.clippingPlanes=P.clippingPlanes,B.clipIntersection=P.clipIntersection,B.displacementMap=P.displacementMap,B.displacementScale=P.displacementScale,B.displacementBias=P.displacementBias,B.wireframeLinewidth=P.wireframeLinewidth,B.linewidth=P.linewidth,D.isPointLight===!0&&B.isMeshDistanceMaterial===!0&&(r.properties.get(B).light=D),B}function _(T,P,D,O,B){if(T.visible===!1)return;if(T.layers.test(P.layers)&&(T.isMesh||T.isLine||T.isPoints)&&(T.castShadow||T.receiveShadow&&B===3)&&(!T.frustumCulled||i.intersectsObject(T))){T.modelViewMatrix.multiplyMatrices(D.matrixWorldInverse,T.matrixWorld);let G=e.update(T),j=T.material;if(Array.isArray(j)){let q=G.groups;for(let te=0,ie=q.length;te<ie;te++){let ue=q[te],oe=j[ue.materialIndex];if(oe&&oe.visible){let ne=b(T,oe,O,B);T.onBeforeShadow(r,T,P,D,G,ne,ue),r.renderBufferDirect(D,null,G,ne,T,ue),T.onAfterShadow(r,T,P,D,G,ne,ue)}}}else if(j.visible){let q=b(T,j,O,B);T.onBeforeShadow(r,T,P,D,G,q,null),r.renderBufferDirect(D,null,G,q,T,null),T.onAfterShadow(r,T,P,D,G,q,null)}}let V=T.children;for(let G=0,j=V.length;G<j;G++)_(V[G],P,D,O,B)}function w(T){T.target.removeEventListener("dispose",w);for(let P in c){let D=c[P],O=T.target.uuid;O in D&&(D[O].dispose(),delete D[O])}}this.render=function(T,P,D){if(m.enabled===!1||m.autoUpdate===!1&&m.needsUpdate===!1||T.length===0)return;let O=r.getRenderTarget(),B=r.getActiveCubeFace(),V=r.getActiveMipmapLevel(),G=r.state;G.setBlending(0),G.buffers.color.setClear(1,1,1,1),G.buffers.depth.setTest(!0),G.setScissorTest(!1);let j=v!==3&&this.type===3,q=v===3&&this.type!==3;for(let te=0,ie=T.length;te<ie;te++){let ue=T[te],oe=ue.shadow;if(oe===void 0){console.warn("THREE.WebGLShadowMap:",ue,"has no shadow.");continue}if(oe.autoUpdate===!1&&oe.needsUpdate===!1)continue;n.copy(oe.mapSize);let ne=oe.getFrameExtents();if(n.multiply(ne),a.copy(oe.mapSize),(n.x>h||n.y>h)&&(n.x>h&&(a.x=Math.floor(h/ne.x),n.x=a.x*ne.x,oe.mapSize.x=a.x),n.y>h&&(a.y=Math.floor(h/ne.y),n.y=a.y*ne.y,oe.mapSize.y=a.y)),oe.map===null||j===!0||q===!0){let ee=this.type!==3?{minFilter:Ti,magFilter:Ti}:{};oe.map!==null&&oe.map.dispose(),oe.map=new Ai(n.x,n.y,ee),oe.map.texture.name=ue.name+".shadowMap",oe.camera.updateProjectionMatrix()}r.setRenderTarget(oe.map),r.clear();let Pe=oe.getViewportCount();for(let ee=0;ee<Pe;ee++){let pe=oe.getViewport(ee);s.set(a.x*pe.x,a.y*pe.y,a.x*pe.z,a.y*pe.w),G.viewport(s),oe.updateMatrices(ue,ee),i=oe.getFrustum(),_(P,D,oe.camera,ue,this.type)}oe.isPointLightShadow!==!0&&this.type===3&&g(oe,D),oe.needsUpdate=!1}v=this.type,m.needsUpdate=!1,r.setRenderTarget(O,B,V)}}var Cf={[Rd]:1,[Pd]:6,[Id]:7,[Ld]:5,[Cd]:0,[kd]:2,[Ud]:4,[Dd]:3};function Pf(r,e){let t=new function(){let M=!1,R=new st,z=null,$=new st(0,0,0,0);return{setMask:function(F){z===F||M||(r.colorMask(F,F,F,F),z=F)},setLocked:function(F){M=F},setClear:function(F,Q,K,se,Me){Me===!0&&(F*=se,Q*=se,K*=se),R.set(F,Q,K,se),$.equals(R)===!1&&(r.clearColor(F,Q,K,se),$.copy(R))},reset:function(){M=!1,z=null,$.set(-1,0,0,0)}}},i=new function(){let M=!1,R=!1,z=null,$=null,F=null;return{setReversed:function(Q){if(R!==Q){let K=e.get("EXT_clip_control");R?K.clipControlEXT(K.LOWER_LEFT_EXT,K.ZERO_TO_ONE_EXT):K.clipControlEXT(K.LOWER_LEFT_EXT,K.NEGATIVE_ONE_TO_ONE_EXT);let se=F;F=null,this.setClear(se)}R=Q},getReversed:function(){return R},setTest:function(Q){Q?ce(r.DEPTH_TEST):de(r.DEPTH_TEST)},setMask:function(Q){z===Q||M||(r.depthMask(Q),z=Q)},setFunc:function(Q){if(R&&(Q=Cf[Q]),$!==Q){switch(Q){case 0:r.depthFunc(r.NEVER);break;case 1:r.depthFunc(r.ALWAYS);break;case 2:r.depthFunc(r.LESS);break;case 3:default:r.depthFunc(r.LEQUAL);break;case 4:r.depthFunc(r.EQUAL);break;case 5:r.depthFunc(r.GEQUAL);break;case 6:r.depthFunc(r.GREATER);break;case 7:r.depthFunc(r.NOTEQUAL)}$=Q}},setLocked:function(Q){M=Q},setClear:function(Q){F!==Q&&(R&&(Q=1-Q),r.clearDepth(Q),F=Q)},reset:function(){M=!1,z=null,$=null,F=null,R=!1}}},n=new function(){let M=!1,R=null,z=null,$=null,F=null,Q=null,K=null,se=null,Me=null;return{setTest:function(Se){M||(Se?ce(r.STENCIL_TEST):de(r.STENCIL_TEST))},setMask:function(Se){R===Se||M||(r.stencilMask(Se),R=Se)},setFunc:function(Se,Ae,De){z===Se&&$===Ae&&F===De||(r.stencilFunc(Se,Ae,De),z=Se,$=Ae,F=De)},setOp:function(Se,Ae,De){Q===Se&&K===Ae&&se===De||(r.stencilOp(Se,Ae,De),Q=Se,K=Ae,se=De)},setLocked:function(Se){M=Se},setClear:function(Se){Me!==Se&&(r.clearStencil(Se),Me=Se)},reset:function(){M=!1,R=null,z=null,$=null,F=null,Q=null,K=null,se=null,Me=null}}},a=new WeakMap,s=new WeakMap,o={},l={},c=new WeakMap,h=[],u=null,d=!1,p=null,f=null,x=null,m=null,v=null,g=null,b=null,_=new me(0,0,0),w=0,T=!1,P=null,D=null,O=null,B=null,V=null,G=r.getParameter(r.MAX_COMBINED_TEXTURE_IMAGE_UNITS),j=!1,q=0,te=r.getParameter(r.VERSION);te.indexOf("WebGL")!==-1?(q=parseFloat(/^WebGL (\d)/.exec(te)[1]),j=q>=1):te.indexOf("OpenGL ES")!==-1&&(q=parseFloat(/^OpenGL ES (\d)/.exec(te)[1]),j=q>=2);let ie=null,ue={},oe=r.getParameter(r.SCISSOR_BOX),ne=r.getParameter(r.VIEWPORT),Pe=new st().fromArray(oe),ee=new st().fromArray(ne);function pe(M,R,z,$){let F=new Uint8Array(4),Q=r.createTexture();r.bindTexture(M,Q),r.texParameteri(M,r.TEXTURE_MIN_FILTER,r.NEAREST),r.texParameteri(M,r.TEXTURE_MAG_FILTER,r.NEAREST);for(let K=0;K<z;K++)M===r.TEXTURE_3D||M===r.TEXTURE_2D_ARRAY?r.texImage3D(R,0,r.RGBA,1,1,$,0,r.RGBA,r.UNSIGNED_BYTE,F):r.texImage2D(R+K,0,r.RGBA,1,1,0,r.RGBA,r.UNSIGNED_BYTE,F);return Q}let Te={};function ce(M){o[M]!==!0&&(r.enable(M),o[M]=!0)}function de(M){o[M]!==!1&&(r.disable(M),o[M]=!1)}Te[r.TEXTURE_2D]=pe(r.TEXTURE_2D,r.TEXTURE_2D,1),Te[r.TEXTURE_CUBE_MAP]=pe(r.TEXTURE_CUBE_MAP,r.TEXTURE_CUBE_MAP_POSITIVE_X,6),Te[r.TEXTURE_2D_ARRAY]=pe(r.TEXTURE_2D_ARRAY,r.TEXTURE_2D_ARRAY,1,1),Te[r.TEXTURE_3D]=pe(r.TEXTURE_3D,r.TEXTURE_3D,1,1),t.setClear(0,0,0,1),i.setClear(1),n.setClear(0),ce(r.DEPTH_TEST),i.setFunc(3),L(!1),C(1),ce(r.CULL_FACE),I(0);let S={[Ji]:r.FUNC_ADD,[fd]:r.FUNC_SUBTRACT,[md]:r.FUNC_REVERSE_SUBTRACT};S[103]=r.MIN,S[104]=r.MAX;let y={[gd]:r.ZERO,[Bs]:r.ONE,[vd]:r.SRC_COLOR,[jo]:r.SRC_ALPHA,[Sd]:r.SRC_ALPHA_SATURATE,[yd]:r.DST_COLOR,[xd]:r.DST_ALPHA,[bd]:r.ONE_MINUS_SRC_COLOR,[Xo]:r.ONE_MINUS_SRC_ALPHA,[Md]:r.ONE_MINUS_DST_COLOR,[_d]:r.ONE_MINUS_DST_ALPHA,[wd]:r.CONSTANT_COLOR,[Td]:r.ONE_MINUS_CONSTANT_COLOR,[Ed]:r.CONSTANT_ALPHA,[Ad]:r.ONE_MINUS_CONSTANT_ALPHA};function I(M,R,z,$,F,Q,K,se,Me,Se){if(M!==0){if(d===!1&&(ce(r.BLEND),d=!0),M===5)F=F||R,Q=Q||z,K=K||$,R===f&&F===v||(r.blendEquationSeparate(S[R],S[F]),f=R,v=F),z===x&&$===m&&Q===g&&K===b||(r.blendFuncSeparate(y[z],y[$],y[Q],y[K]),x=z,m=$,g=Q,b=K),se.equals(_)!==!1&&Me===w||(r.blendColor(se.r,se.g,se.b,Me),_.copy(se),w=Me),p=M,T=!1;else if(M!==p||Se!==T){if(f===Ji&&v===Ji||(r.blendEquation(r.FUNC_ADD),f=Ji,v=Ji),Se)switch(M){case 1:r.blendFuncSeparate(r.ONE,r.ONE_MINUS_SRC_ALPHA,r.ONE,r.ONE_MINUS_SRC_ALPHA);break;case 2:r.blendFunc(r.ONE,r.ONE);break;case 3:r.blendFuncSeparate(r.ZERO,r.ONE_MINUS_SRC_COLOR,r.ZERO,r.ONE);break;case 4:r.blendFuncSeparate(r.ZERO,r.SRC_COLOR,r.ZERO,r.SRC_ALPHA);break;default:console.error("THREE.WebGLState: Invalid blending: ",M)}else switch(M){case 1:r.blendFuncSeparate(r.SRC_ALPHA,r.ONE_MINUS_SRC_ALPHA,r.ONE,r.ONE_MINUS_SRC_ALPHA);break;case 2:r.blendFunc(r.SRC_ALPHA,r.ONE);break;case 3:r.blendFuncSeparate(r.ZERO,r.ONE_MINUS_SRC_COLOR,r.ZERO,r.ONE);break;case 4:r.blendFunc(r.ZERO,r.SRC_COLOR);break;default:console.error("THREE.WebGLState: Invalid blending: ",M)}x=null,m=null,g=null,b=null,_.set(0,0,0),w=0,p=M,T=Se}}else d===!0&&(de(r.BLEND),d=!1)}function L(M){P!==M&&(M?r.frontFace(r.CW):r.frontFace(r.CCW),P=M)}function C(M){M!==0?(ce(r.CULL_FACE),M!==D&&(M===1?r.cullFace(r.BACK):M===2?r.cullFace(r.FRONT):r.cullFace(r.FRONT_AND_BACK))):de(r.CULL_FACE),D=M}function U(M,R,z){M?(ce(r.POLYGON_OFFSET_FILL),B===R&&V===z||(r.polygonOffset(R,z),B=R,V=z)):de(r.POLYGON_OFFSET_FILL)}return{buffers:{color:t,depth:i,stencil:n},enable:ce,disable:de,bindFramebuffer:function(M,R){return l[M]!==R&&(r.bindFramebuffer(M,R),l[M]=R,M===r.DRAW_FRAMEBUFFER&&(l[r.FRAMEBUFFER]=R),M===r.FRAMEBUFFER&&(l[r.DRAW_FRAMEBUFFER]=R),!0)},drawBuffers:function(M,R){let z=h,$=!1;if(M){z=c.get(R),z===void 0&&(z=[],c.set(R,z));let F=M.textures;if(z.length!==F.length||z[0]!==r.COLOR_ATTACHMENT0){for(let Q=0,K=F.length;Q<K;Q++)z[Q]=r.COLOR_ATTACHMENT0+Q;z.length=F.length,$=!0}}else z[0]!==r.BACK&&(z[0]=r.BACK,$=!0);$&&r.drawBuffers(z)},useProgram:function(M){return u!==M&&(r.useProgram(M),u=M,!0)},setBlending:I,setMaterial:function(M,R){M.side===2?de(r.CULL_FACE):ce(r.CULL_FACE);let z=M.side===1;R&&(z=!z),L(z),M.blending===1&&M.transparent===!1?I(0):I(M.blending,M.blendEquation,M.blendSrc,M.blendDst,M.blendEquationAlpha,M.blendSrcAlpha,M.blendDstAlpha,M.blendColor,M.blendAlpha,M.premultipliedAlpha),i.setFunc(M.depthFunc),i.setTest(M.depthTest),i.setMask(M.depthWrite),t.setMask(M.colorWrite);let $=M.stencilWrite;n.setTest($),$&&(n.setMask(M.stencilWriteMask),n.setFunc(M.stencilFunc,M.stencilRef,M.stencilFuncMask),n.setOp(M.stencilFail,M.stencilZFail,M.stencilZPass)),U(M.polygonOffset,M.polygonOffsetFactor,M.polygonOffsetUnits),M.alphaToCoverage===!0?ce(r.SAMPLE_ALPHA_TO_COVERAGE):de(r.SAMPLE_ALPHA_TO_COVERAGE)},setFlipSided:L,setCullFace:C,setLineWidth:function(M){M!==O&&(j&&r.lineWidth(M),O=M)},setPolygonOffset:U,setScissorTest:function(M){M?ce(r.SCISSOR_TEST):de(r.SCISSOR_TEST)},activeTexture:function(M){M===void 0&&(M=r.TEXTURE0+G-1),ie!==M&&(r.activeTexture(M),ie=M)},bindTexture:function(M,R,z){z===void 0&&(z=ie===null?r.TEXTURE0+G-1:ie);let $=ue[z];$===void 0&&($={type:void 0,texture:void 0},ue[z]=$),$.type===M&&$.texture===R||(ie!==z&&(r.activeTexture(z),ie=z),r.bindTexture(M,R||Te[M]),$.type=M,$.texture=R)},unbindTexture:function(){let M=ue[ie];M!==void 0&&M.type!==void 0&&(r.bindTexture(M.type,null),M.type=void 0,M.texture=void 0)},compressedTexImage2D:function(){try{r.compressedTexImage2D.apply(r,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},compressedTexImage3D:function(){try{r.compressedTexImage3D.apply(r,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},texImage2D:function(){try{r.texImage2D.apply(r,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},texImage3D:function(){try{r.texImage3D.apply(r,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},updateUBOMapping:function(M,R){let z=s.get(R);z===void 0&&(z=new WeakMap,s.set(R,z));let $=z.get(M);$===void 0&&($=r.getUniformBlockIndex(R,M.name),z.set(M,$))},uniformBlockBinding:function(M,R){let z=s.get(R).get(M);a.get(R)!==z&&(r.uniformBlockBinding(R,z,M.__bindingPointIndex),a.set(R,z))},texStorage2D:function(){try{r.texStorage2D.apply(r,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},texStorage3D:function(){try{r.texStorage3D.apply(r,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},texSubImage2D:function(){try{r.texSubImage2D.apply(r,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},texSubImage3D:function(){try{r.texSubImage3D.apply(r,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},compressedTexSubImage2D:function(){try{r.compressedTexSubImage2D.apply(r,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},compressedTexSubImage3D:function(){try{r.compressedTexSubImage3D.apply(r,arguments)}catch(M){console.error("THREE.WebGLState:",M)}},scissor:function(M){Pe.equals(M)===!1&&(r.scissor(M.x,M.y,M.z,M.w),Pe.copy(M))},viewport:function(M){ee.equals(M)===!1&&(r.viewport(M.x,M.y,M.z,M.w),ee.copy(M))},reset:function(){r.disable(r.BLEND),r.disable(r.CULL_FACE),r.disable(r.DEPTH_TEST),r.disable(r.POLYGON_OFFSET_FILL),r.disable(r.SCISSOR_TEST),r.disable(r.STENCIL_TEST),r.disable(r.SAMPLE_ALPHA_TO_COVERAGE),r.blendEquation(r.FUNC_ADD),r.blendFunc(r.ONE,r.ZERO),r.blendFuncSeparate(r.ONE,r.ZERO,r.ONE,r.ZERO),r.blendColor(0,0,0,0),r.colorMask(!0,!0,!0,!0),r.clearColor(0,0,0,0),r.depthMask(!0),r.depthFunc(r.LESS),i.setReversed(!1),r.clearDepth(1),r.stencilMask(4294967295),r.stencilFunc(r.ALWAYS,0,4294967295),r.stencilOp(r.KEEP,r.KEEP,r.KEEP),r.clearStencil(0),r.cullFace(r.BACK),r.frontFace(r.CCW),r.polygonOffset(0,0),r.activeTexture(r.TEXTURE0),r.bindFramebuffer(r.FRAMEBUFFER,null),r.bindFramebuffer(r.DRAW_FRAMEBUFFER,null),r.bindFramebuffer(r.READ_FRAMEBUFFER,null),r.useProgram(null),r.lineWidth(1),r.scissor(0,0,r.canvas.width,r.canvas.height),r.viewport(0,0,r.canvas.width,r.canvas.height),o={},ie=null,ue={},l={},c=new WeakMap,h=[],u=null,d=!1,p=null,f=null,x=null,m=null,v=null,g=null,b=null,_=new me(0,0,0),w=0,T=!1,P=null,D=null,O=null,B=null,V=null,Pe.set(0,0,r.canvas.width,r.canvas.height),ee.set(0,0,r.canvas.width,r.canvas.height),t.reset(),i.reset(),n.reset()}}}function Kh(r,e,t,i){let n=(function(a){switch(a){case fn:case bu:return{byteLength:1,components:1};case $r:case xu:case Gn:return{byteLength:2,components:1};case wc:case Tc:return{byteLength:2,components:4};case Un:case Sc:case Ui:return{byteLength:4,components:1};case _u:return{byteLength:4,components:3}}throw new Error(`Unknown texture type ${a}.`)})(i);switch(t){case yu:case Mu:return r*e;case Su:return r*e*2;case Ec:case Ac:return r*e/n.components*n.byteLength;case wu:case Rc:return r*e*2/n.components*n.byteLength;case Vs:return r*e*3/n.components*n.byteLength;case Ni:case Cc:return r*e*4/n.components*n.byteLength;case os:case ls:return Math.floor((r+3)/4)*Math.floor((e+3)/4)*8;case cs:case hs:return Math.floor((r+3)/4)*Math.floor((e+3)/4)*16;case $o:case el:return Math.max(r,16)*Math.max(e,8)/4;case Zo:case Qo:return Math.max(r,8)*Math.max(e,8)/2;case tl:case il:return Math.floor((r+3)/4)*Math.floor((e+3)/4)*8;case nl:case rl:return Math.floor((r+3)/4)*Math.floor((e+3)/4)*16;case al:return Math.floor((r+4)/5)*Math.floor((e+3)/4)*16;case sl:return Math.floor((r+4)/5)*Math.floor((e+4)/5)*16;case ol:return Math.floor((r+5)/6)*Math.floor((e+4)/5)*16;case ll:return Math.floor((r+5)/6)*Math.floor((e+5)/6)*16;case cl:return Math.floor((r+7)/8)*Math.floor((e+4)/5)*16;case hl:return Math.floor((r+7)/8)*Math.floor((e+5)/6)*16;case ul:return Math.floor((r+7)/8)*Math.floor((e+7)/8)*16;case dl:return Math.floor((r+9)/10)*Math.floor((e+4)/5)*16;case pl:return Math.floor((r+9)/10)*Math.floor((e+5)/6)*16;case fl:return Math.floor((r+9)/10)*Math.floor((e+7)/8)*16;case ml:return Math.floor((r+9)/10)*Math.floor((e+9)/10)*16;case gl:return Math.floor((r+11)/12)*Math.floor((e+9)/10)*16;case vl:return Math.floor((r+11)/12)*Math.floor((e+11)/12)*16;case us:case bl:case xl:return Math.ceil(r/4)*Math.ceil(e/4)*16;case Tu:case _l:return Math.ceil(r/4)*Math.ceil(e/4)*8;case yl:case Ml:return Math.ceil(r/4)*Math.ceil(e/4)*16}throw new Error(`Unable to determine texture byte length for ${t} format.`)}function Lf(r,e,t,i,n,a,s){let o=e.has("WEBGL_multisampled_render_to_texture")?e.get("WEBGL_multisampled_render_to_texture"):null,l=typeof navigator<"u"&&/OculusBrowser/g.test(navigator.userAgent),c=new le,h=new WeakMap,u,d=new WeakMap,p=!1;try{p=typeof OffscreenCanvas<"u"&&new OffscreenCanvas(1,1).getContext("2d")!==null}catch{}function f(S,y){return p?new OffscreenCanvas(S,y):ea("canvas")}function x(S,y,I){let L=1,C=de(S);if((C.width>I||C.height>I)&&(L=I/Math.max(C.width,C.height)),L<1){if(typeof HTMLImageElement<"u"&&S instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&S instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&S instanceof ImageBitmap||typeof VideoFrame<"u"&&S instanceof VideoFrame){let U=Math.floor(L*C.width),M=Math.floor(L*C.height);u===void 0&&(u=f(U,M));let R=y?f(U,M):u;return R.width=U,R.height=M,R.getContext("2d").drawImage(S,0,0,U,M),console.warn("THREE.WebGLRenderer: Texture has been resized from ("+C.width+"x"+C.height+") to ("+U+"x"+M+")."),R}return"data"in S&&console.warn("THREE.WebGLRenderer: Image in DataTexture is too big ("+C.width+"x"+C.height+")."),S}return S}function m(S){return S.generateMipmaps}function v(S){r.generateMipmap(S)}function g(S){return S.isWebGLCubeRenderTarget?r.TEXTURE_CUBE_MAP:S.isWebGL3DRenderTarget?r.TEXTURE_3D:S.isWebGLArrayRenderTarget||S.isCompressedArrayTexture?r.TEXTURE_2D_ARRAY:r.TEXTURE_2D}function b(S,y,I,L,C=!1){if(S!==null){if(r[S]!==void 0)return r[S];console.warn("THREE.WebGLRenderer: Attempt to use non-existing WebGL internal format '"+S+"'")}let U=y;if(y===r.RED&&(I===r.FLOAT&&(U=r.R32F),I===r.HALF_FLOAT&&(U=r.R16F),I===r.UNSIGNED_BYTE&&(U=r.R8)),y===r.RED_INTEGER&&(I===r.UNSIGNED_BYTE&&(U=r.R8UI),I===r.UNSIGNED_SHORT&&(U=r.R16UI),I===r.UNSIGNED_INT&&(U=r.R32UI),I===r.BYTE&&(U=r.R8I),I===r.SHORT&&(U=r.R16I),I===r.INT&&(U=r.R32I)),y===r.RG&&(I===r.FLOAT&&(U=r.RG32F),I===r.HALF_FLOAT&&(U=r.RG16F),I===r.UNSIGNED_BYTE&&(U=r.RG8)),y===r.RG_INTEGER&&(I===r.UNSIGNED_BYTE&&(U=r.RG8UI),I===r.UNSIGNED_SHORT&&(U=r.RG16UI),I===r.UNSIGNED_INT&&(U=r.RG32UI),I===r.BYTE&&(U=r.RG8I),I===r.SHORT&&(U=r.RG16I),I===r.INT&&(U=r.RG32I)),y===r.RGB_INTEGER&&(I===r.UNSIGNED_BYTE&&(U=r.RGB8UI),I===r.UNSIGNED_SHORT&&(U=r.RGB16UI),I===r.UNSIGNED_INT&&(U=r.RGB32UI),I===r.BYTE&&(U=r.RGB8I),I===r.SHORT&&(U=r.RGB16I),I===r.INT&&(U=r.RGB32I)),y===r.RGBA_INTEGER&&(I===r.UNSIGNED_BYTE&&(U=r.RGBA8UI),I===r.UNSIGNED_SHORT&&(U=r.RGBA16UI),I===r.UNSIGNED_INT&&(U=r.RGBA32UI),I===r.BYTE&&(U=r.RGBA8I),I===r.SHORT&&(U=r.RGBA16I),I===r.INT&&(U=r.RGBA32I)),y===r.RGB&&I===r.UNSIGNED_INT_5_9_9_9_REV&&(U=r.RGB9_E5),y===r.RGBA){let M=C?Hs:nt.getTransfer(L);I===r.FLOAT&&(U=r.RGBA32F),I===r.HALF_FLOAT&&(U=r.RGBA16F),I===r.UNSIGNED_BYTE&&(U=M===ht?r.SRGB8_ALPHA8:r.RGBA8),I===r.UNSIGNED_SHORT_4_4_4_4&&(U=r.RGBA4),I===r.UNSIGNED_SHORT_5_5_5_1&&(U=r.RGB5_A1)}return U!==r.R16F&&U!==r.R32F&&U!==r.RG16F&&U!==r.RG32F&&U!==r.RGBA16F&&U!==r.RGBA32F||e.get("EXT_color_buffer_float"),U}function _(S,y){let I;return S?y===null||y===Un||y===dr?I=r.DEPTH24_STENCIL8:y===Ui?I=r.DEPTH32F_STENCIL8:y===$r&&(I=r.DEPTH24_STENCIL8,console.warn("DepthTexture: 16 bit depth attachment is not supported with stencil. Using 24-bit attachment.")):y===null||y===Un||y===dr?I=r.DEPTH_COMPONENT24:y===Ui?I=r.DEPTH_COMPONENT32F:y===$r&&(I=r.DEPTH_COMPONENT16),I}function w(S,y){return m(S)===!0||S.isFramebufferTexture&&S.minFilter!==Ti&&S.minFilter!==wi?Math.log2(Math.max(y.width,y.height))+1:S.mipmaps!==void 0&&S.mipmaps.length>0?S.mipmaps.length:S.isCompressedTexture&&Array.isArray(S.image)?y.mipmaps.length:1}function T(S){let y=S.target;y.removeEventListener("dispose",T),(function(I){let L=i.get(I);if(L.__webglInit===void 0)return;let C=I.source,U=d.get(C);if(U){let M=U[L.__cacheKey];M.usedTimes--,M.usedTimes===0&&D(I),Object.keys(U).length===0&&d.delete(C)}i.remove(I)})(y),y.isVideoTexture&&h.delete(y)}function P(S){let y=S.target;y.removeEventListener("dispose",P),(function(I){let L=i.get(I);if(I.depthTexture&&(I.depthTexture.dispose(),i.remove(I.depthTexture)),I.isWebGLCubeRenderTarget)for(let U=0;U<6;U++){if(Array.isArray(L.__webglFramebuffer[U]))for(let M=0;M<L.__webglFramebuffer[U].length;M++)r.deleteFramebuffer(L.__webglFramebuffer[U][M]);else r.deleteFramebuffer(L.__webglFramebuffer[U]);L.__webglDepthbuffer&&r.deleteRenderbuffer(L.__webglDepthbuffer[U])}else{if(Array.isArray(L.__webglFramebuffer))for(let U=0;U<L.__webglFramebuffer.length;U++)r.deleteFramebuffer(L.__webglFramebuffer[U]);else r.deleteFramebuffer(L.__webglFramebuffer);if(L.__webglDepthbuffer&&r.deleteRenderbuffer(L.__webglDepthbuffer),L.__webglMultisampledFramebuffer&&r.deleteFramebuffer(L.__webglMultisampledFramebuffer),L.__webglColorRenderbuffer)for(let U=0;U<L.__webglColorRenderbuffer.length;U++)L.__webglColorRenderbuffer[U]&&r.deleteRenderbuffer(L.__webglColorRenderbuffer[U]);L.__webglDepthRenderbuffer&&r.deleteRenderbuffer(L.__webglDepthRenderbuffer)}let C=I.textures;for(let U=0,M=C.length;U<M;U++){let R=i.get(C[U]);R.__webglTexture&&(r.deleteTexture(R.__webglTexture),s.memory.textures--),i.remove(C[U])}i.remove(I)})(y)}function D(S){let y=i.get(S);r.deleteTexture(y.__webglTexture);let I=S.source;delete d.get(I)[y.__cacheKey],s.memory.textures--}let O=0;function B(S,y){let I=i.get(S);if(S.isVideoTexture&&(function(L){let C=s.render.frame;h.get(L)!==C&&(h.set(L,C),L.update())})(S),S.isRenderTargetTexture===!1&&S.version>0&&I.__version!==S.version){let L=S.image;if(L===null)console.warn("THREE.WebGLRenderer: Texture marked for update but no image data found.");else{if(L.complete!==!1)return void ie(I,S,y);console.warn("THREE.WebGLRenderer: Texture marked for update but image is incomplete")}}t.bindTexture(r.TEXTURE_2D,I.__webglTexture,r.TEXTURE0+y)}let V={[kn]:r.REPEAT,[Zr]:r.CLAMP_TO_EDGE,[Jo]:r.MIRRORED_REPEAT},G={[Ti]:r.NEAREST,[Nd]:r.NEAREST_MIPMAP_NEAREST,[Ra]:r.NEAREST_MIPMAP_LINEAR,[wi]:r.LINEAR,[co]:r.LINEAR_MIPMAP_NEAREST,[ar]:r.LINEAR_MIPMAP_LINEAR},j={[Od]:r.NEVER,[qd]:r.ALWAYS,[zd]:r.LESS,[Bd]:r.LEQUAL,[Fd]:r.EQUAL,[Hd]:r.GEQUAL,[Gd]:r.GREATER,[Vd]:r.NOTEQUAL};function q(S,y){if(y.type!==Ui||e.has("OES_texture_float_linear")!==!1||y.magFilter!==wi&&y.magFilter!==co&&y.magFilter!==Ra&&y.magFilter!==ar&&y.minFilter!==wi&&y.minFilter!==co&&y.minFilter!==Ra&&y.minFilter!==ar||console.warn("THREE.WebGLRenderer: Unable to use linear filtering with floating point textures. OES_texture_float_linear not supported on this device."),r.texParameteri(S,r.TEXTURE_WRAP_S,V[y.wrapS]),r.texParameteri(S,r.TEXTURE_WRAP_T,V[y.wrapT]),S!==r.TEXTURE_3D&&S!==r.TEXTURE_2D_ARRAY||r.texParameteri(S,r.TEXTURE_WRAP_R,V[y.wrapR]),r.texParameteri(S,r.TEXTURE_MAG_FILTER,G[y.magFilter]),r.texParameteri(S,r.TEXTURE_MIN_FILTER,G[y.minFilter]),y.compareFunction&&(r.texParameteri(S,r.TEXTURE_COMPARE_MODE,r.COMPARE_REF_TO_TEXTURE),r.texParameteri(S,r.TEXTURE_COMPARE_FUNC,j[y.compareFunction])),e.has("EXT_texture_filter_anisotropic")===!0){if(y.magFilter===Ti||y.minFilter!==Ra&&y.minFilter!==ar||y.type===Ui&&e.has("OES_texture_float_linear")===!1)return;if(y.anisotropy>1||i.get(y).__currentAnisotropy){let I=e.get("EXT_texture_filter_anisotropic");r.texParameterf(S,I.TEXTURE_MAX_ANISOTROPY_EXT,Math.min(y.anisotropy,n.getMaxAnisotropy())),i.get(y).__currentAnisotropy=y.anisotropy}}}function te(S,y){let I=!1;S.__webglInit===void 0&&(S.__webglInit=!0,y.addEventListener("dispose",T));let L=y.source,C=d.get(L);C===void 0&&(C={},d.set(L,C));let U=(function(M){let R=[];return R.push(M.wrapS),R.push(M.wrapT),R.push(M.wrapR||0),R.push(M.magFilter),R.push(M.minFilter),R.push(M.anisotropy),R.push(M.internalFormat),R.push(M.format),R.push(M.type),R.push(M.generateMipmaps),R.push(M.premultiplyAlpha),R.push(M.flipY),R.push(M.unpackAlignment),R.push(M.colorSpace),R.join()})(y);if(U!==S.__cacheKey){C[U]===void 0&&(C[U]={texture:r.createTexture(),usedTimes:0},s.memory.textures++,I=!0),C[U].usedTimes++;let M=C[S.__cacheKey];M!==void 0&&(C[S.__cacheKey].usedTimes--,M.usedTimes===0&&D(y)),S.__cacheKey=U,S.__webglTexture=C[U].texture}return I}function ie(S,y,I){let L=r.TEXTURE_2D;(y.isDataArrayTexture||y.isCompressedArrayTexture)&&(L=r.TEXTURE_2D_ARRAY),y.isData3DTexture&&(L=r.TEXTURE_3D);let C=te(S,y),U=y.source;t.bindTexture(L,S.__webglTexture,r.TEXTURE0+I);let M=i.get(U);if(U.version!==M.__version||C===!0){t.activeTexture(r.TEXTURE0+I);let R=nt.getPrimaries(nt.workingColorSpace),z=y.colorSpace===rr?null:nt.getPrimaries(y.colorSpace),$=y.colorSpace===rr||R===z?r.NONE:r.BROWSER_DEFAULT_WEBGL;r.pixelStorei(r.UNPACK_FLIP_Y_WEBGL,y.flipY),r.pixelStorei(r.UNPACK_PREMULTIPLY_ALPHA_WEBGL,y.premultiplyAlpha),r.pixelStorei(r.UNPACK_ALIGNMENT,y.unpackAlignment),r.pixelStorei(r.UNPACK_COLORSPACE_CONVERSION_WEBGL,$);let F=x(y.image,!1,n.maxTextureSize);F=ce(y,F);let Q=a.convert(y.format,y.colorSpace),K=a.convert(y.type),se,Me=b(y.internalFormat,Q,K,y.colorSpace,y.isVideoTexture);q(L,y);let Se=y.mipmaps,Ae=y.isVideoTexture!==!0,De=M.__version===void 0||C===!0,qe=U.dataReady,Be=w(y,F);if(y.isDepthTexture)Me=_(y.format===pr,y.type),De&&(Ae?t.texStorage2D(r.TEXTURE_2D,1,Me,F.width,F.height):t.texImage2D(r.TEXTURE_2D,0,Me,F.width,F.height,0,Q,K,null));else if(y.isDataTexture)if(Se.length>0){Ae&&De&&t.texStorage2D(r.TEXTURE_2D,Be,Me,Se[0].width,Se[0].height);for(let _e=0,Ge=Se.length;_e<Ge;_e++)se=Se[_e],Ae?qe&&t.texSubImage2D(r.TEXTURE_2D,_e,0,0,se.width,se.height,Q,K,se.data):t.texImage2D(r.TEXTURE_2D,_e,Me,se.width,se.height,0,Q,K,se.data);y.generateMipmaps=!1}else Ae?(De&&t.texStorage2D(r.TEXTURE_2D,Be,Me,F.width,F.height),qe&&t.texSubImage2D(r.TEXTURE_2D,0,0,0,F.width,F.height,Q,K,F.data)):t.texImage2D(r.TEXTURE_2D,0,Me,F.width,F.height,0,Q,K,F.data);else if(y.isCompressedTexture)if(y.isCompressedArrayTexture){Ae&&De&&t.texStorage3D(r.TEXTURE_2D_ARRAY,Be,Me,Se[0].width,Se[0].height,F.depth);for(let _e=0,Ge=Se.length;_e<Ge;_e++)if(se=Se[_e],y.format!==Ni)if(Q!==null)if(Ae){if(qe)if(y.layerUpdates.size>0){let it=Kh(se.width,se.height,y.format,y.type);for(let re of y.layerUpdates){let Y=se.data.subarray(re*it/se.data.BYTES_PER_ELEMENT,(re+1)*it/se.data.BYTES_PER_ELEMENT);t.compressedTexSubImage3D(r.TEXTURE_2D_ARRAY,_e,0,0,re,se.width,se.height,1,Q,Y)}y.clearLayerUpdates()}else t.compressedTexSubImage3D(r.TEXTURE_2D_ARRAY,_e,0,0,0,se.width,se.height,F.depth,Q,se.data)}else t.compressedTexImage3D(r.TEXTURE_2D_ARRAY,_e,Me,se.width,se.height,F.depth,0,se.data,0,0);else console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .uploadTexture()");else Ae?qe&&t.texSubImage3D(r.TEXTURE_2D_ARRAY,_e,0,0,0,se.width,se.height,F.depth,Q,K,se.data):t.texImage3D(r.TEXTURE_2D_ARRAY,_e,Me,se.width,se.height,F.depth,0,Q,K,se.data)}else{Ae&&De&&t.texStorage2D(r.TEXTURE_2D,Be,Me,Se[0].width,Se[0].height);for(let _e=0,Ge=Se.length;_e<Ge;_e++)se=Se[_e],y.format!==Ni?Q!==null?Ae?qe&&t.compressedTexSubImage2D(r.TEXTURE_2D,_e,0,0,se.width,se.height,Q,se.data):t.compressedTexImage2D(r.TEXTURE_2D,_e,Me,se.width,se.height,0,se.data):console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .uploadTexture()"):Ae?qe&&t.texSubImage2D(r.TEXTURE_2D,_e,0,0,se.width,se.height,Q,K,se.data):t.texImage2D(r.TEXTURE_2D,_e,Me,se.width,se.height,0,Q,K,se.data)}else if(y.isDataArrayTexture)if(Ae){if(De&&t.texStorage3D(r.TEXTURE_2D_ARRAY,Be,Me,F.width,F.height,F.depth),qe)if(y.layerUpdates.size>0){let _e=Kh(F.width,F.height,y.format,y.type);for(let Ge of y.layerUpdates){let it=F.data.subarray(Ge*_e/F.data.BYTES_PER_ELEMENT,(Ge+1)*_e/F.data.BYTES_PER_ELEMENT);t.texSubImage3D(r.TEXTURE_2D_ARRAY,0,0,0,Ge,F.width,F.height,1,Q,K,it)}y.clearLayerUpdates()}else t.texSubImage3D(r.TEXTURE_2D_ARRAY,0,0,0,0,F.width,F.height,F.depth,Q,K,F.data)}else t.texImage3D(r.TEXTURE_2D_ARRAY,0,Me,F.width,F.height,F.depth,0,Q,K,F.data);else if(y.isData3DTexture)Ae?(De&&t.texStorage3D(r.TEXTURE_3D,Be,Me,F.width,F.height,F.depth),qe&&t.texSubImage3D(r.TEXTURE_3D,0,0,0,0,F.width,F.height,F.depth,Q,K,F.data)):t.texImage3D(r.TEXTURE_3D,0,Me,F.width,F.height,F.depth,0,Q,K,F.data);else if(y.isFramebufferTexture){if(De)if(Ae)t.texStorage2D(r.TEXTURE_2D,Be,Me,F.width,F.height);else{let _e=F.width,Ge=F.height;for(let it=0;it<Be;it++)t.texImage2D(r.TEXTURE_2D,it,Me,_e,Ge,0,Q,K,null),_e>>=1,Ge>>=1}}else if(Se.length>0){if(Ae&&De){let _e=de(Se[0]);t.texStorage2D(r.TEXTURE_2D,Be,Me,_e.width,_e.height)}for(let _e=0,Ge=Se.length;_e<Ge;_e++)se=Se[_e],Ae?qe&&t.texSubImage2D(r.TEXTURE_2D,_e,0,0,Q,K,se):t.texImage2D(r.TEXTURE_2D,_e,Me,Q,K,se);y.generateMipmaps=!1}else if(Ae){if(De){let _e=de(F);t.texStorage2D(r.TEXTURE_2D,Be,Me,_e.width,_e.height)}qe&&t.texSubImage2D(r.TEXTURE_2D,0,0,0,Q,K,F)}else t.texImage2D(r.TEXTURE_2D,0,Me,Q,K,F);m(y)&&v(L),M.__version=U.version,y.onUpdate&&y.onUpdate(y)}S.__version=y.version}function ue(S,y,I,L,C,U){let M=a.convert(I.format,I.colorSpace),R=a.convert(I.type),z=b(I.internalFormat,M,R,I.colorSpace),$=i.get(y),F=i.get(I);if(F.__renderTarget=y,!$.__hasExternalTextures){let Q=Math.max(1,y.width>>U),K=Math.max(1,y.height>>U);C===r.TEXTURE_3D||C===r.TEXTURE_2D_ARRAY?t.texImage3D(C,U,z,Q,K,y.depth,0,M,R,null):t.texImage2D(C,U,z,Q,K,0,M,R,null)}t.bindFramebuffer(r.FRAMEBUFFER,S),Te(y)?o.framebufferTexture2DMultisampleEXT(r.FRAMEBUFFER,L,C,F.__webglTexture,0,pe(y)):(C===r.TEXTURE_2D||C>=r.TEXTURE_CUBE_MAP_POSITIVE_X&&C<=r.TEXTURE_CUBE_MAP_NEGATIVE_Z)&&r.framebufferTexture2D(r.FRAMEBUFFER,L,C,F.__webglTexture,U),t.bindFramebuffer(r.FRAMEBUFFER,null)}function oe(S,y,I){if(r.bindRenderbuffer(r.RENDERBUFFER,S),y.depthBuffer){let L=y.depthTexture,C=L&&L.isDepthTexture?L.type:null,U=_(y.stencilBuffer,C),M=y.stencilBuffer?r.DEPTH_STENCIL_ATTACHMENT:r.DEPTH_ATTACHMENT,R=pe(y);Te(y)?o.renderbufferStorageMultisampleEXT(r.RENDERBUFFER,R,U,y.width,y.height):I?r.renderbufferStorageMultisample(r.RENDERBUFFER,R,U,y.width,y.height):r.renderbufferStorage(r.RENDERBUFFER,U,y.width,y.height),r.framebufferRenderbuffer(r.FRAMEBUFFER,M,r.RENDERBUFFER,S)}else{let L=y.textures;for(let C=0;C<L.length;C++){let U=L[C],M=a.convert(U.format,U.colorSpace),R=a.convert(U.type),z=b(U.internalFormat,M,R,U.colorSpace),$=pe(y);I&&Te(y)===!1?r.renderbufferStorageMultisample(r.RENDERBUFFER,$,z,y.width,y.height):Te(y)?o.renderbufferStorageMultisampleEXT(r.RENDERBUFFER,$,z,y.width,y.height):r.renderbufferStorage(r.RENDERBUFFER,z,y.width,y.height)}}r.bindRenderbuffer(r.RENDERBUFFER,null)}function ne(S){let y=i.get(S),I=S.isWebGLCubeRenderTarget===!0;if(y.__boundDepthTexture!==S.depthTexture){let L=S.depthTexture;if(y.__depthDisposeCallback&&y.__depthDisposeCallback(),L){let C=()=>{delete y.__boundDepthTexture,delete y.__depthDisposeCallback,L.removeEventListener("dispose",C)};L.addEventListener("dispose",C),y.__depthDisposeCallback=C}y.__boundDepthTexture=L}if(S.depthTexture&&!y.__autoAllocateDepthBuffer){if(I)throw new Error("target.depthTexture not supported in Cube render targets");(function(L,C){if(C&&C.isWebGLCubeRenderTarget)throw new Error("Depth Texture with cube render targets is not supported");if(t.bindFramebuffer(r.FRAMEBUFFER,L),!C.depthTexture||!C.depthTexture.isDepthTexture)throw new Error("renderTarget.depthTexture must be an instance of THREE.DepthTexture");let U=i.get(C.depthTexture);U.__renderTarget=C,U.__webglTexture&&C.depthTexture.image.width===C.width&&C.depthTexture.image.height===C.height||(C.depthTexture.image.width=C.width,C.depthTexture.image.height=C.height,C.depthTexture.needsUpdate=!0),B(C.depthTexture,0);let M=U.__webglTexture,R=pe(C);if(C.depthTexture.format===Qr)Te(C)?o.framebufferTexture2DMultisampleEXT(r.FRAMEBUFFER,r.DEPTH_ATTACHMENT,r.TEXTURE_2D,M,0,R):r.framebufferTexture2D(r.FRAMEBUFFER,r.DEPTH_ATTACHMENT,r.TEXTURE_2D,M,0);else{if(C.depthTexture.format!==pr)throw new Error("Unknown depthTexture format");Te(C)?o.framebufferTexture2DMultisampleEXT(r.FRAMEBUFFER,r.DEPTH_STENCIL_ATTACHMENT,r.TEXTURE_2D,M,0,R):r.framebufferTexture2D(r.FRAMEBUFFER,r.DEPTH_STENCIL_ATTACHMENT,r.TEXTURE_2D,M,0)}})(y.__webglFramebuffer,S)}else if(I){y.__webglDepthbuffer=[];for(let L=0;L<6;L++)if(t.bindFramebuffer(r.FRAMEBUFFER,y.__webglFramebuffer[L]),y.__webglDepthbuffer[L]===void 0)y.__webglDepthbuffer[L]=r.createRenderbuffer(),oe(y.__webglDepthbuffer[L],S,!1);else{let C=S.stencilBuffer?r.DEPTH_STENCIL_ATTACHMENT:r.DEPTH_ATTACHMENT,U=y.__webglDepthbuffer[L];r.bindRenderbuffer(r.RENDERBUFFER,U),r.framebufferRenderbuffer(r.FRAMEBUFFER,C,r.RENDERBUFFER,U)}}else if(t.bindFramebuffer(r.FRAMEBUFFER,y.__webglFramebuffer),y.__webglDepthbuffer===void 0)y.__webglDepthbuffer=r.createRenderbuffer(),oe(y.__webglDepthbuffer,S,!1);else{let L=S.stencilBuffer?r.DEPTH_STENCIL_ATTACHMENT:r.DEPTH_ATTACHMENT,C=y.__webglDepthbuffer;r.bindRenderbuffer(r.RENDERBUFFER,C),r.framebufferRenderbuffer(r.FRAMEBUFFER,L,r.RENDERBUFFER,C)}t.bindFramebuffer(r.FRAMEBUFFER,null)}let Pe=[],ee=[];function pe(S){return Math.min(n.maxSamples,S.samples)}function Te(S){let y=i.get(S);return S.samples>0&&e.has("WEBGL_multisampled_render_to_texture")===!0&&y.__useRenderToTexture!==!1}function ce(S,y){let I=S.colorSpace,L=S.format,C=S.type;return S.isCompressedTexture===!0||S.isVideoTexture===!0||I!==wr&&I!==rr&&(nt.getTransfer(I)===ht?L===Ni&&C===fn||console.warn("THREE.WebGLTextures: sRGB encoded textures have to use RGBAFormat and UnsignedByteType."):console.error("THREE.WebGLTextures: Unsupported texture color space:",I)),y}function de(S){return typeof HTMLImageElement<"u"&&S instanceof HTMLImageElement?(c.width=S.naturalWidth||S.width,c.height=S.naturalHeight||S.height):typeof VideoFrame<"u"&&S instanceof VideoFrame?(c.width=S.displayWidth,c.height=S.displayHeight):(c.width=S.width,c.height=S.height),c}this.allocateTextureUnit=function(){let S=O;return S>=n.maxTextures&&console.warn("THREE.WebGLTextures: Trying to use "+S+" texture units while this GPU supports only "+n.maxTextures),O+=1,S},this.resetTextureUnits=function(){O=0},this.setTexture2D=B,this.setTexture2DArray=function(S,y){let I=i.get(S);S.version>0&&I.__version!==S.version?ie(I,S,y):t.bindTexture(r.TEXTURE_2D_ARRAY,I.__webglTexture,r.TEXTURE0+y)},this.setTexture3D=function(S,y){let I=i.get(S);S.version>0&&I.__version!==S.version?ie(I,S,y):t.bindTexture(r.TEXTURE_3D,I.__webglTexture,r.TEXTURE0+y)},this.setTextureCube=function(S,y){let I=i.get(S);S.version>0&&I.__version!==S.version?(function(L,C,U){if(C.image.length!==6)return;let M=te(L,C),R=C.source;t.bindTexture(r.TEXTURE_CUBE_MAP,L.__webglTexture,r.TEXTURE0+U);let z=i.get(R);if(R.version!==z.__version||M===!0){t.activeTexture(r.TEXTURE0+U);let $=nt.getPrimaries(nt.workingColorSpace),F=C.colorSpace===rr?null:nt.getPrimaries(C.colorSpace),Q=C.colorSpace===rr||$===F?r.NONE:r.BROWSER_DEFAULT_WEBGL;r.pixelStorei(r.UNPACK_FLIP_Y_WEBGL,C.flipY),r.pixelStorei(r.UNPACK_PREMULTIPLY_ALPHA_WEBGL,C.premultiplyAlpha),r.pixelStorei(r.UNPACK_ALIGNMENT,C.unpackAlignment),r.pixelStorei(r.UNPACK_COLORSPACE_CONVERSION_WEBGL,Q);let K=C.isCompressedTexture||C.image[0].isCompressedTexture,se=C.image[0]&&C.image[0].isDataTexture,Me=[];for(let Y=0;Y<6;Y++)Me[Y]=K||se?se?C.image[Y].image:C.image[Y]:x(C.image[Y],!0,n.maxCubemapSize),Me[Y]=ce(C,Me[Y]);let Se=Me[0],Ae=a.convert(C.format,C.colorSpace),De=a.convert(C.type),qe=b(C.internalFormat,Ae,De,C.colorSpace),Be=C.isVideoTexture!==!0,_e=z.__version===void 0||M===!0,Ge=R.dataReady,it,re=w(C,Se);if(q(r.TEXTURE_CUBE_MAP,C),K){Be&&_e&&t.texStorage2D(r.TEXTURE_CUBE_MAP,re,qe,Se.width,Se.height);for(let Y=0;Y<6;Y++){it=Me[Y].mipmaps;for(let N=0;N<it.length;N++){let J=it[N];C.format!==Ni?Ae!==null?Be?Ge&&t.compressedTexSubImage2D(r.TEXTURE_CUBE_MAP_POSITIVE_X+Y,N,0,0,J.width,J.height,Ae,J.data):t.compressedTexImage2D(r.TEXTURE_CUBE_MAP_POSITIVE_X+Y,N,qe,J.width,J.height,0,J.data):console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .setTextureCube()"):Be?Ge&&t.texSubImage2D(r.TEXTURE_CUBE_MAP_POSITIVE_X+Y,N,0,0,J.width,J.height,Ae,De,J.data):t.texImage2D(r.TEXTURE_CUBE_MAP_POSITIVE_X+Y,N,qe,J.width,J.height,0,Ae,De,J.data)}}}else{if(it=C.mipmaps,Be&&_e){it.length>0&&re++;let Y=de(Me[0]);t.texStorage2D(r.TEXTURE_CUBE_MAP,re,qe,Y.width,Y.height)}for(let Y=0;Y<6;Y++)if(se){Be?Ge&&t.texSubImage2D(r.TEXTURE_CUBE_MAP_POSITIVE_X+Y,0,0,0,Me[Y].width,Me[Y].height,Ae,De,Me[Y].data):t.texImage2D(r.TEXTURE_CUBE_MAP_POSITIVE_X+Y,0,qe,Me[Y].width,Me[Y].height,0,Ae,De,Me[Y].data);for(let N=0;N<it.length;N++){let J=it[N].image[Y].image;Be?Ge&&t.texSubImage2D(r.TEXTURE_CUBE_MAP_POSITIVE_X+Y,N+1,0,0,J.width,J.height,Ae,De,J.data):t.texImage2D(r.TEXTURE_CUBE_MAP_POSITIVE_X+Y,N+1,qe,J.width,J.height,0,Ae,De,J.data)}}else{Be?Ge&&t.texSubImage2D(r.TEXTURE_CUBE_MAP_POSITIVE_X+Y,0,0,0,Ae,De,Me[Y]):t.texImage2D(r.TEXTURE_CUBE_MAP_POSITIVE_X+Y,0,qe,Ae,De,Me[Y]);for(let N=0;N<it.length;N++){let J=it[N];Be?Ge&&t.texSubImage2D(r.TEXTURE_CUBE_MAP_POSITIVE_X+Y,N+1,0,0,Ae,De,J.image[Y]):t.texImage2D(r.TEXTURE_CUBE_MAP_POSITIVE_X+Y,N+1,qe,Ae,De,J.image[Y])}}}m(C)&&v(r.TEXTURE_CUBE_MAP),z.__version=R.version,C.onUpdate&&C.onUpdate(C)}L.__version=C.version})(I,S,y):t.bindTexture(r.TEXTURE_CUBE_MAP,I.__webglTexture,r.TEXTURE0+y)},this.rebindTextures=function(S,y,I){let L=i.get(S);y!==void 0&&ue(L.__webglFramebuffer,S,S.texture,r.COLOR_ATTACHMENT0,r.TEXTURE_2D,0),I!==void 0&&ne(S)},this.setupRenderTarget=function(S){let y=S.texture,I=i.get(S),L=i.get(y);S.addEventListener("dispose",P);let C=S.textures,U=S.isWebGLCubeRenderTarget===!0,M=C.length>1;if(M||(L.__webglTexture===void 0&&(L.__webglTexture=r.createTexture()),L.__version=y.version,s.memory.textures++),U){I.__webglFramebuffer=[];for(let R=0;R<6;R++)if(y.mipmaps&&y.mipmaps.length>0){I.__webglFramebuffer[R]=[];for(let z=0;z<y.mipmaps.length;z++)I.__webglFramebuffer[R][z]=r.createFramebuffer()}else I.__webglFramebuffer[R]=r.createFramebuffer()}else{if(y.mipmaps&&y.mipmaps.length>0){I.__webglFramebuffer=[];for(let R=0;R<y.mipmaps.length;R++)I.__webglFramebuffer[R]=r.createFramebuffer()}else I.__webglFramebuffer=r.createFramebuffer();if(M)for(let R=0,z=C.length;R<z;R++){let $=i.get(C[R]);$.__webglTexture===void 0&&($.__webglTexture=r.createTexture(),s.memory.textures++)}if(S.samples>0&&Te(S)===!1){I.__webglMultisampledFramebuffer=r.createFramebuffer(),I.__webglColorRenderbuffer=[],t.bindFramebuffer(r.FRAMEBUFFER,I.__webglMultisampledFramebuffer);for(let R=0;R<C.length;R++){let z=C[R];I.__webglColorRenderbuffer[R]=r.createRenderbuffer(),r.bindRenderbuffer(r.RENDERBUFFER,I.__webglColorRenderbuffer[R]);let $=a.convert(z.format,z.colorSpace),F=a.convert(z.type),Q=b(z.internalFormat,$,F,z.colorSpace,S.isXRRenderTarget===!0),K=pe(S);r.renderbufferStorageMultisample(r.RENDERBUFFER,K,Q,S.width,S.height),r.framebufferRenderbuffer(r.FRAMEBUFFER,r.COLOR_ATTACHMENT0+R,r.RENDERBUFFER,I.__webglColorRenderbuffer[R])}r.bindRenderbuffer(r.RENDERBUFFER,null),S.depthBuffer&&(I.__webglDepthRenderbuffer=r.createRenderbuffer(),oe(I.__webglDepthRenderbuffer,S,!0)),t.bindFramebuffer(r.FRAMEBUFFER,null)}}if(U){t.bindTexture(r.TEXTURE_CUBE_MAP,L.__webglTexture),q(r.TEXTURE_CUBE_MAP,y);for(let R=0;R<6;R++)if(y.mipmaps&&y.mipmaps.length>0)for(let z=0;z<y.mipmaps.length;z++)ue(I.__webglFramebuffer[R][z],S,y,r.COLOR_ATTACHMENT0,r.TEXTURE_CUBE_MAP_POSITIVE_X+R,z);else ue(I.__webglFramebuffer[R],S,y,r.COLOR_ATTACHMENT0,r.TEXTURE_CUBE_MAP_POSITIVE_X+R,0);m(y)&&v(r.TEXTURE_CUBE_MAP),t.unbindTexture()}else if(M){for(let R=0,z=C.length;R<z;R++){let $=C[R],F=i.get($);t.bindTexture(r.TEXTURE_2D,F.__webglTexture),q(r.TEXTURE_2D,$),ue(I.__webglFramebuffer,S,$,r.COLOR_ATTACHMENT0+R,r.TEXTURE_2D,0),m($)&&v(r.TEXTURE_2D)}t.unbindTexture()}else{let R=r.TEXTURE_2D;if((S.isWebGL3DRenderTarget||S.isWebGLArrayRenderTarget)&&(R=S.isWebGL3DRenderTarget?r.TEXTURE_3D:r.TEXTURE_2D_ARRAY),t.bindTexture(R,L.__webglTexture),q(R,y),y.mipmaps&&y.mipmaps.length>0)for(let z=0;z<y.mipmaps.length;z++)ue(I.__webglFramebuffer[z],S,y,r.COLOR_ATTACHMENT0,R,z);else ue(I.__webglFramebuffer,S,y,r.COLOR_ATTACHMENT0,R,0);m(y)&&v(R),t.unbindTexture()}S.depthBuffer&&ne(S)},this.updateRenderTargetMipmap=function(S){let y=S.textures;for(let I=0,L=y.length;I<L;I++){let C=y[I];if(m(C)){let U=g(S),M=i.get(C).__webglTexture;t.bindTexture(U,M),v(U),t.unbindTexture()}}},this.updateMultisampleRenderTarget=function(S){if(S.samples>0){if(Te(S)===!1){let y=S.textures,I=S.width,L=S.height,C=r.COLOR_BUFFER_BIT,U=S.stencilBuffer?r.DEPTH_STENCIL_ATTACHMENT:r.DEPTH_ATTACHMENT,M=i.get(S),R=y.length>1;if(R)for(let z=0;z<y.length;z++)t.bindFramebuffer(r.FRAMEBUFFER,M.__webglMultisampledFramebuffer),r.framebufferRenderbuffer(r.FRAMEBUFFER,r.COLOR_ATTACHMENT0+z,r.RENDERBUFFER,null),t.bindFramebuffer(r.FRAMEBUFFER,M.__webglFramebuffer),r.framebufferTexture2D(r.DRAW_FRAMEBUFFER,r.COLOR_ATTACHMENT0+z,r.TEXTURE_2D,null,0);t.bindFramebuffer(r.READ_FRAMEBUFFER,M.__webglMultisampledFramebuffer),t.bindFramebuffer(r.DRAW_FRAMEBUFFER,M.__webglFramebuffer);for(let z=0;z<y.length;z++){if(S.resolveDepthBuffer&&(S.depthBuffer&&(C|=r.DEPTH_BUFFER_BIT),S.stencilBuffer&&S.resolveStencilBuffer&&(C|=r.STENCIL_BUFFER_BIT)),R){r.framebufferRenderbuffer(r.READ_FRAMEBUFFER,r.COLOR_ATTACHMENT0,r.RENDERBUFFER,M.__webglColorRenderbuffer[z]);let $=i.get(y[z]).__webglTexture;r.framebufferTexture2D(r.DRAW_FRAMEBUFFER,r.COLOR_ATTACHMENT0,r.TEXTURE_2D,$,0)}r.blitFramebuffer(0,0,I,L,0,0,I,L,C,r.NEAREST),l===!0&&(Pe.length=0,ee.length=0,Pe.push(r.COLOR_ATTACHMENT0+z),S.depthBuffer&&S.resolveDepthBuffer===!1&&(Pe.push(U),ee.push(U),r.invalidateFramebuffer(r.DRAW_FRAMEBUFFER,ee)),r.invalidateFramebuffer(r.READ_FRAMEBUFFER,Pe))}if(t.bindFramebuffer(r.READ_FRAMEBUFFER,null),t.bindFramebuffer(r.DRAW_FRAMEBUFFER,null),R)for(let z=0;z<y.length;z++){t.bindFramebuffer(r.FRAMEBUFFER,M.__webglMultisampledFramebuffer),r.framebufferRenderbuffer(r.FRAMEBUFFER,r.COLOR_ATTACHMENT0+z,r.RENDERBUFFER,M.__webglColorRenderbuffer[z]);let $=i.get(y[z]).__webglTexture;t.bindFramebuffer(r.FRAMEBUFFER,M.__webglFramebuffer),r.framebufferTexture2D(r.DRAW_FRAMEBUFFER,r.COLOR_ATTACHMENT0+z,r.TEXTURE_2D,$,0)}t.bindFramebuffer(r.DRAW_FRAMEBUFFER,M.__webglMultisampledFramebuffer)}else if(S.depthBuffer&&S.resolveDepthBuffer===!1&&l){let y=S.stencilBuffer?r.DEPTH_STENCIL_ATTACHMENT:r.DEPTH_ATTACHMENT;r.invalidateFramebuffer(r.DRAW_FRAMEBUFFER,[y])}}},this.setupDepthRenderbuffer=ne,this.setupFrameBufferTexture=ue,this.useMultisampledRTT=Te}function If(r,e){return{convert:function(t,i=""){let n,a=nt.getTransfer(i);if(t===fn)return r.UNSIGNED_BYTE;if(t===wc)return r.UNSIGNED_SHORT_4_4_4_4;if(t===Tc)return r.UNSIGNED_SHORT_5_5_5_1;if(t===_u)return r.UNSIGNED_INT_5_9_9_9_REV;if(t===bu)return r.BYTE;if(t===xu)return r.SHORT;if(t===$r)return r.UNSIGNED_SHORT;if(t===Sc)return r.INT;if(t===Un)return r.UNSIGNED_INT;if(t===Ui)return r.FLOAT;if(t===Gn)return r.HALF_FLOAT;if(t===yu)return r.ALPHA;if(t===Vs)return r.RGB;if(t===Ni)return r.RGBA;if(t===Mu)return r.LUMINANCE;if(t===Su)return r.LUMINANCE_ALPHA;if(t===Qr)return r.DEPTH_COMPONENT;if(t===pr)return r.DEPTH_STENCIL;if(t===Ec)return r.RED;if(t===Ac)return r.RED_INTEGER;if(t===wu)return r.RG;if(t===Rc)return r.RG_INTEGER;if(t===Cc)return r.RGBA_INTEGER;if(t===os||t===ls||t===cs||t===hs)if(a===ht){if(n=e.get("WEBGL_compressed_texture_s3tc_srgb"),n===null)return null;if(t===os)return n.COMPRESSED_SRGB_S3TC_DXT1_EXT;if(t===ls)return n.COMPRESSED_SRGB_ALPHA_S3TC_DXT1_EXT;if(t===cs)return n.COMPRESSED_SRGB_ALPHA_S3TC_DXT3_EXT;if(t===hs)return n.COMPRESSED_SRGB_ALPHA_S3TC_DXT5_EXT}else{if(n=e.get("WEBGL_compressed_texture_s3tc"),n===null)return null;if(t===os)return n.COMPRESSED_RGB_S3TC_DXT1_EXT;if(t===ls)return n.COMPRESSED_RGBA_S3TC_DXT1_EXT;if(t===cs)return n.COMPRESSED_RGBA_S3TC_DXT3_EXT;if(t===hs)return n.COMPRESSED_RGBA_S3TC_DXT5_EXT}if(t===Zo||t===$o||t===Qo||t===el){if(n=e.get("WEBGL_compressed_texture_pvrtc"),n===null)return null;if(t===Zo)return n.COMPRESSED_RGB_PVRTC_4BPPV1_IMG;if(t===$o)return n.COMPRESSED_RGB_PVRTC_2BPPV1_IMG;if(t===Qo)return n.COMPRESSED_RGBA_PVRTC_4BPPV1_IMG;if(t===el)return n.COMPRESSED_RGBA_PVRTC_2BPPV1_IMG}if(t===tl||t===il||t===nl){if(n=e.get("WEBGL_compressed_texture_etc"),n===null)return null;if(t===tl||t===il)return a===ht?n.COMPRESSED_SRGB8_ETC2:n.COMPRESSED_RGB8_ETC2;if(t===nl)return a===ht?n.COMPRESSED_SRGB8_ALPHA8_ETC2_EAC:n.COMPRESSED_RGBA8_ETC2_EAC}if(t===rl||t===al||t===sl||t===ol||t===ll||t===cl||t===hl||t===ul||t===dl||t===pl||t===fl||t===ml||t===gl||t===vl){if(n=e.get("WEBGL_compressed_texture_astc"),n===null)return null;if(t===rl)return a===ht?n.COMPRESSED_SRGB8_ALPHA8_ASTC_4x4_KHR:n.COMPRESSED_RGBA_ASTC_4x4_KHR;if(t===al)return a===ht?n.COMPRESSED_SRGB8_ALPHA8_ASTC_5x4_KHR:n.COMPRESSED_RGBA_ASTC_5x4_KHR;if(t===sl)return a===ht?n.COMPRESSED_SRGB8_ALPHA8_ASTC_5x5_KHR:n.COMPRESSED_RGBA_ASTC_5x5_KHR;if(t===ol)return a===ht?n.COMPRESSED_SRGB8_ALPHA8_ASTC_6x5_KHR:n.COMPRESSED_RGBA_ASTC_6x5_KHR;if(t===ll)return a===ht?n.COMPRESSED_SRGB8_ALPHA8_ASTC_6x6_KHR:n.COMPRESSED_RGBA_ASTC_6x6_KHR;if(t===cl)return a===ht?n.COMPRESSED_SRGB8_ALPHA8_ASTC_8x5_KHR:n.COMPRESSED_RGBA_ASTC_8x5_KHR;if(t===hl)return a===ht?n.COMPRESSED_SRGB8_ALPHA8_ASTC_8x6_KHR:n.COMPRESSED_RGBA_ASTC_8x6_KHR;if(t===ul)return a===ht?n.COMPRESSED_SRGB8_ALPHA8_ASTC_8x8_KHR:n.COMPRESSED_RGBA_ASTC_8x8_KHR;if(t===dl)return a===ht?n.COMPRESSED_SRGB8_ALPHA8_ASTC_10x5_KHR:n.COMPRESSED_RGBA_ASTC_10x5_KHR;if(t===pl)return a===ht?n.COMPRESSED_SRGB8_ALPHA8_ASTC_10x6_KHR:n.COMPRESSED_RGBA_ASTC_10x6_KHR;if(t===fl)return a===ht?n.COMPRESSED_SRGB8_ALPHA8_ASTC_10x8_KHR:n.COMPRESSED_RGBA_ASTC_10x8_KHR;if(t===ml)return a===ht?n.COMPRESSED_SRGB8_ALPHA8_ASTC_10x10_KHR:n.COMPRESSED_RGBA_ASTC_10x10_KHR;if(t===gl)return a===ht?n.COMPRESSED_SRGB8_ALPHA8_ASTC_12x10_KHR:n.COMPRESSED_RGBA_ASTC_12x10_KHR;if(t===vl)return a===ht?n.COMPRESSED_SRGB8_ALPHA8_ASTC_12x12_KHR:n.COMPRESSED_RGBA_ASTC_12x12_KHR}if(t===us||t===bl||t===xl){if(n=e.get("EXT_texture_compression_bptc"),n===null)return null;if(t===us)return a===ht?n.COMPRESSED_SRGB_ALPHA_BPTC_UNORM_EXT:n.COMPRESSED_RGBA_BPTC_UNORM_EXT;if(t===bl)return n.COMPRESSED_RGB_BPTC_SIGNED_FLOAT_EXT;if(t===xl)return n.COMPRESSED_RGB_BPTC_UNSIGNED_FLOAT_EXT}if(t===Tu||t===_l||t===yl||t===Ml){if(n=e.get("EXT_texture_compression_rgtc"),n===null)return null;if(t===us)return n.COMPRESSED_RED_RGTC1_EXT;if(t===_l)return n.COMPRESSED_SIGNED_RED_RGTC1_EXT;if(t===yl)return n.COMPRESSED_RED_GREEN_RGTC2_EXT;if(t===Ml)return n.COMPRESSED_SIGNED_RED_GREEN_RGTC2_EXT}return t===dr?r.UNSIGNED_INT_24_8:r[t]!==void 0?r[t]:null}}}var zl=class extends Xt{constructor(e=[]){super(),this.isArrayCamera=!0,this.cameras=e}},Ht=class extends Nt{constructor(){super(),this.isGroup=!0,this.type="Group"}},Df={type:"move"},Kr=class{constructor(){this._targetRay=null,this._grip=null,this._hand=null}getHandSpace(){return this._hand===null&&(this._hand=new Ht,this._hand.matrixAutoUpdate=!1,this._hand.visible=!1,this._hand.joints={},this._hand.inputState={pinching:!1}),this._hand}getTargetRaySpace(){return this._targetRay===null&&(this._targetRay=new Ht,this._targetRay.matrixAutoUpdate=!1,this._targetRay.visible=!1,this._targetRay.hasLinearVelocity=!1,this._targetRay.linearVelocity=new E,this._targetRay.hasAngularVelocity=!1,this._targetRay.angularVelocity=new E),this._targetRay}getGripSpace(){return this._grip===null&&(this._grip=new Ht,this._grip.matrixAutoUpdate=!1,this._grip.visible=!1,this._grip.hasLinearVelocity=!1,this._grip.linearVelocity=new E,this._grip.hasAngularVelocity=!1,this._grip.angularVelocity=new E),this._grip}dispatchEvent(e){return this._targetRay!==null&&this._targetRay.dispatchEvent(e),this._grip!==null&&this._grip.dispatchEvent(e),this._hand!==null&&this._hand.dispatchEvent(e),this}connect(e){if(e&&e.hand){let t=this._hand;if(t)for(let i of e.hand.values())this._getHandJoint(t,i)}return this.dispatchEvent({type:"connected",data:e}),this}disconnect(e){return this.dispatchEvent({type:"disconnected",data:e}),this._targetRay!==null&&(this._targetRay.visible=!1),this._grip!==null&&(this._grip.visible=!1),this._hand!==null&&(this._hand.visible=!1),this}update(e,t,i){let n=null,a=null,s=null,o=this._targetRay,l=this._grip,c=this._hand;if(e&&t.session.visibilityState!=="visible-blurred"){if(c&&e.hand){s=!0;for(let x of e.hand.values()){let m=t.getJointPose(x,i),v=this._getHandJoint(c,x);m!==null&&(v.matrix.fromArray(m.transform.matrix),v.matrix.decompose(v.position,v.rotation,v.scale),v.matrixWorldNeedsUpdate=!0,v.jointRadius=m.radius),v.visible=m!==null}let h=c.joints["index-finger-tip"],u=c.joints["thumb-tip"],d=h.position.distanceTo(u.position),p=.02,f=.005;c.inputState.pinching&&d>p+f?(c.inputState.pinching=!1,this.dispatchEvent({type:"pinchend",handedness:e.handedness,target:this})):!c.inputState.pinching&&d<=p-f&&(c.inputState.pinching=!0,this.dispatchEvent({type:"pinchstart",handedness:e.handedness,target:this}))}else l!==null&&e.gripSpace&&(a=t.getPose(e.gripSpace,i),a!==null&&(l.matrix.fromArray(a.transform.matrix),l.matrix.decompose(l.position,l.rotation,l.scale),l.matrixWorldNeedsUpdate=!0,a.linearVelocity?(l.hasLinearVelocity=!0,l.linearVelocity.copy(a.linearVelocity)):l.hasLinearVelocity=!1,a.angularVelocity?(l.hasAngularVelocity=!0,l.angularVelocity.copy(a.angularVelocity)):l.hasAngularVelocity=!1));o!==null&&(n=t.getPose(e.targetRaySpace,i),n===null&&a!==null&&(n=a),n!==null&&(o.matrix.fromArray(n.transform.matrix),o.matrix.decompose(o.position,o.rotation,o.scale),o.matrixWorldNeedsUpdate=!0,n.linearVelocity?(o.hasLinearVelocity=!0,o.linearVelocity.copy(n.linearVelocity)):o.hasLinearVelocity=!1,n.angularVelocity?(o.hasAngularVelocity=!0,o.angularVelocity.copy(n.angularVelocity)):o.hasAngularVelocity=!1,this.dispatchEvent(Df)))}return o!==null&&(o.visible=n!==null),l!==null&&(l.visible=a!==null),c!==null&&(c.visible=s!==null),this}_getHandJoint(e,t){if(e.joints[t.jointName]===void 0){let i=new Ht;i.matrixAutoUpdate=!1,i.visible=!1,e.joints[t.jointName]=i,e.add(i)}return e.joints[t.jointName]}},Fl=class{constructor(){this.texture=null,this.mesh=null,this.depthNear=0,this.depthFar=0}init(e,t,i){if(this.texture===null){let n=new ri;e.properties.get(n).__webglTexture=t.texture,t.depthNear==i.depthNear&&t.depthFar==i.depthFar||(this.depthNear=t.depthNear,this.depthFar=t.depthFar),this.texture=n}}getMesh(e){if(this.texture!==null&&this.mesh===null){let t=e.cameras[0].viewport,i=new Kt({vertexShader:`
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

}`,uniforms:{depthColor:{value:this.texture},depthWidth:{value:t.z},depthHeight:{value:t.w}}});this.mesh=new Oe(new Ct(20,20),i)}return this.mesh}reset(){this.texture=null,this.mesh=null}getDepthTexture(){return this.texture}},Bl=class extends mn{constructor(e,t){super();let i=this,n=null,a=1,s=null,o="local-floor",l=1,c=null,h=null,u=null,d=null,p=null,f=null,x=new Fl,m=t.getContextAttributes(),v=null,g=null,b=[],_=[],w=new le,T=null,P=new Xt;P.viewport=new st;let D=new Xt;D.viewport=new st;let O=[P,D],B=new zl,V=null,G=null;function j(ee){let pe=_.indexOf(ee.inputSource);if(pe===-1)return;let Te=b[pe];Te!==void 0&&(Te.update(ee.inputSource,ee.frame,c||s),Te.dispatchEvent({type:ee.type,data:ee.inputSource}))}function q(){n.removeEventListener("select",j),n.removeEventListener("selectstart",j),n.removeEventListener("selectend",j),n.removeEventListener("squeeze",j),n.removeEventListener("squeezestart",j),n.removeEventListener("squeezeend",j),n.removeEventListener("end",q),n.removeEventListener("inputsourceschange",te);for(let ee=0;ee<b.length;ee++){let pe=_[ee];pe!==null&&(_[ee]=null,b[ee].disconnect(pe))}V=null,G=null,x.reset(),e.setRenderTarget(v),p=null,d=null,u=null,n=null,g=null,Pe.stop(),i.isPresenting=!1,e.setPixelRatio(T),e.setSize(w.width,w.height,!1),i.dispatchEvent({type:"sessionend"})}function te(ee){for(let pe=0;pe<ee.removed.length;pe++){let Te=ee.removed[pe],ce=_.indexOf(Te);ce>=0&&(_[ce]=null,b[ce].disconnect(Te))}for(let pe=0;pe<ee.added.length;pe++){let Te=ee.added[pe],ce=_.indexOf(Te);if(ce===-1){for(let S=0;S<b.length;S++){if(S>=_.length){_.push(Te),ce=S;break}if(_[S]===null){_[S]=Te,ce=S;break}}if(ce===-1)break}let de=b[ce];de&&de.connect(Te)}}this.cameraAutoUpdate=!0,this.enabled=!1,this.isPresenting=!1,this.getController=function(ee){let pe=b[ee];return pe===void 0&&(pe=new Kr,b[ee]=pe),pe.getTargetRaySpace()},this.getControllerGrip=function(ee){let pe=b[ee];return pe===void 0&&(pe=new Kr,b[ee]=pe),pe.getGripSpace()},this.getHand=function(ee){let pe=b[ee];return pe===void 0&&(pe=new Kr,b[ee]=pe),pe.getHandSpace()},this.setFramebufferScaleFactor=function(ee){a=ee,i.isPresenting===!0&&console.warn("THREE.WebXRManager: Cannot change framebuffer scale while presenting.")},this.setReferenceSpaceType=function(ee){o=ee,i.isPresenting===!0&&console.warn("THREE.WebXRManager: Cannot change reference space type while presenting.")},this.getReferenceSpace=function(){return c||s},this.setReferenceSpace=function(ee){c=ee},this.getBaseLayer=function(){return d!==null?d:p},this.getBinding=function(){return u},this.getFrame=function(){return f},this.getSession=function(){return n},this.setSession=async function(ee){if(n=ee,n!==null){if(v=e.getRenderTarget(),n.addEventListener("select",j),n.addEventListener("selectstart",j),n.addEventListener("selectend",j),n.addEventListener("squeeze",j),n.addEventListener("squeezestart",j),n.addEventListener("squeezeend",j),n.addEventListener("end",q),n.addEventListener("inputsourceschange",te),m.xrCompatible!==!0&&await t.makeXRCompatible(),T=e.getPixelRatio(),e.getSize(w),n.renderState.layers===void 0){let pe={antialias:m.antialias,alpha:!0,depth:m.depth,stencil:m.stencil,framebufferScaleFactor:a};p=new XRWebGLLayer(n,t,pe),n.updateRenderState({baseLayer:p}),e.setPixelRatio(1),e.setSize(p.framebufferWidth,p.framebufferHeight,!1),g=new Ai(p.framebufferWidth,p.framebufferHeight,{format:Ni,type:fn,colorSpace:e.outputColorSpace,stencilBuffer:m.stencil})}else{let pe=null,Te=null,ce=null;m.depth&&(ce=m.stencil?t.DEPTH24_STENCIL8:t.DEPTH_COMPONENT24,pe=m.stencil?pr:Qr,Te=m.stencil?dr:Un);let de={colorFormat:t.RGBA8,depthFormat:ce,scaleFactor:a};u=new XRWebGLBinding(n,t),d=u.createProjectionLayer(de),n.updateRenderState({layers:[d]}),e.setPixelRatio(1),e.setSize(d.textureWidth,d.textureHeight,!1),g=new Ai(d.textureWidth,d.textureHeight,{format:Ni,type:fn,depthTexture:new _s(d.textureWidth,d.textureHeight,Te,void 0,void 0,void 0,void 0,void 0,void 0,pe),stencilBuffer:m.stencil,colorSpace:e.outputColorSpace,samples:m.antialias?4:0,resolveDepthBuffer:d.ignoreDepthValues===!1})}g.isXRRenderTarget=!0,this.setFoveation(l),c=null,s=await n.requestReferenceSpace(o),Pe.setContext(n),Pe.start(),i.isPresenting=!0,i.dispatchEvent({type:"sessionstart"})}},this.getEnvironmentBlendMode=function(){if(n!==null)return n.environmentBlendMode},this.getDepthTexture=function(){return x.getDepthTexture()};let ie=new E,ue=new E;function oe(ee,pe){pe===null?ee.matrixWorld.copy(ee.matrix):ee.matrixWorld.multiplyMatrices(pe.matrixWorld,ee.matrix),ee.matrixWorldInverse.copy(ee.matrixWorld).invert()}this.updateCamera=function(ee){if(n===null)return;let pe=ee.near,Te=ee.far;x.texture!==null&&(x.depthNear>0&&(pe=x.depthNear),x.depthFar>0&&(Te=x.depthFar)),B.near=D.near=P.near=pe,B.far=D.far=P.far=Te,V===B.near&&G===B.far||(n.updateRenderState({depthNear:B.near,depthFar:B.far}),V=B.near,G=B.far),P.layers.mask=2|ee.layers.mask,D.layers.mask=4|ee.layers.mask,B.layers.mask=P.layers.mask|D.layers.mask;let ce=ee.parent,de=B.cameras;oe(B,ce);for(let S=0;S<de.length;S++)oe(de[S],ce);de.length===2?(function(S,y,I){ie.setFromMatrixPosition(y.matrixWorld),ue.setFromMatrixPosition(I.matrixWorld);let L=ie.distanceTo(ue),C=y.projectionMatrix.elements,U=I.projectionMatrix.elements,M=C[14]/(C[10]-1),R=C[14]/(C[10]+1),z=(C[9]+1)/C[5],$=(C[9]-1)/C[5],F=(C[8]-1)/C[0],Q=(U[8]+1)/U[0],K=M*F,se=M*Q,Me=L/(-F+Q),Se=Me*-F;if(y.matrixWorld.decompose(S.position,S.quaternion,S.scale),S.translateX(Se),S.translateZ(Me),S.matrixWorld.compose(S.position,S.quaternion,S.scale),S.matrixWorldInverse.copy(S.matrixWorld).invert(),C[10]===-1)S.projectionMatrix.copy(y.projectionMatrix),S.projectionMatrixInverse.copy(y.projectionMatrixInverse);else{let Ae=M+Me,De=R+Me,qe=K-Se,Be=se+(L-Se),_e=z*R/De*Ae,Ge=$*R/De*Ae;S.projectionMatrix.makePerspective(qe,Be,_e,Ge,Ae,De),S.projectionMatrixInverse.copy(S.projectionMatrix).invert()}})(B,P,D):B.projectionMatrix.copy(P.projectionMatrix),(function(S,y,I){I===null?S.matrix.copy(y.matrixWorld):(S.matrix.copy(I.matrixWorld),S.matrix.invert(),S.matrix.multiply(y.matrixWorld)),S.matrix.decompose(S.position,S.quaternion,S.scale),S.updateMatrixWorld(!0),S.projectionMatrix.copy(y.projectionMatrix),S.projectionMatrixInverse.copy(y.projectionMatrixInverse),S.isPerspectiveCamera&&(S.fov=2*mr*Math.atan(1/S.projectionMatrix.elements[5]),S.zoom=1)})(ee,B,ce)},this.getCamera=function(){return B},this.getFoveation=function(){if(d!==null||p!==null)return l},this.setFoveation=function(ee){l=ee,d!==null&&(d.fixedFoveation=ee),p!==null&&p.fixedFoveation!==void 0&&(p.fixedFoveation=ee)},this.hasDepthSensing=function(){return x.texture!==null},this.getDepthSensingMesh=function(){return x.getMesh(B)};let ne=null,Pe=new Pu;Pe.setAnimationLoop((function(ee,pe){if(h=pe.getViewerPose(c||s),f=pe,h!==null){let Te=h.views;p!==null&&(e.setRenderTargetFramebuffer(g,p.framebuffer),e.setRenderTarget(g));let ce=!1;Te.length!==B.cameras.length&&(B.cameras.length=0,ce=!0);for(let S=0;S<Te.length;S++){let y=Te[S],I=null;if(p!==null)I=p.getViewport(y);else{let C=u.getViewSubImage(d,y);I=C.viewport,S===0&&(e.setRenderTargetTextures(g,C.colorTexture,d.ignoreDepthValues?void 0:C.depthStencilTexture),e.setRenderTarget(g))}let L=O[S];L===void 0&&(L=new Xt,L.layers.enable(S),L.viewport=new st,O[S]=L),L.matrix.fromArray(y.transform.matrix),L.matrix.decompose(L.position,L.quaternion,L.scale),L.projectionMatrix.fromArray(y.projectionMatrix),L.projectionMatrixInverse.copy(L.projectionMatrix).invert(),L.viewport.set(I.x,I.y,I.width,I.height),S===0&&(B.matrix.copy(L.matrix),B.matrix.decompose(B.position,B.quaternion,B.scale)),ce===!0&&B.cameras.push(L)}let de=n.enabledFeatures;if(de&&de.includes("depth-sensing")){let S=u.getDepthInformation(Te[0]);S&&S.isValid&&S.texture&&x.init(e,S,n.renderState)}}for(let Te=0;Te<b.length;Te++){let ce=_[Te],de=b[Te];ce!==null&&de!==void 0&&de.update(ce,pe,c||s)}ne&&ne(ee,pe),pe.detectedPlanes&&i.dispatchEvent({type:"planesdetected",data:pe}),f=null})),this.setAnimationLoop=function(ee){ne=ee},this.dispose=function(){}}},Pn=new ci,kf=new We;function Uf(r,e){function t(n,a){n.matrixAutoUpdate===!0&&n.updateMatrix(),a.value.copy(n.matrix)}function i(n,a){n.opacity.value=a.opacity,a.color&&n.diffuse.value.copy(a.color),a.emissive&&n.emissive.value.copy(a.emissive).multiplyScalar(a.emissiveIntensity),a.map&&(n.map.value=a.map,t(a.map,n.mapTransform)),a.alphaMap&&(n.alphaMap.value=a.alphaMap,t(a.alphaMap,n.alphaMapTransform)),a.bumpMap&&(n.bumpMap.value=a.bumpMap,t(a.bumpMap,n.bumpMapTransform),n.bumpScale.value=a.bumpScale,a.side===1&&(n.bumpScale.value*=-1)),a.normalMap&&(n.normalMap.value=a.normalMap,t(a.normalMap,n.normalMapTransform),n.normalScale.value.copy(a.normalScale),a.side===1&&n.normalScale.value.negate()),a.displacementMap&&(n.displacementMap.value=a.displacementMap,t(a.displacementMap,n.displacementMapTransform),n.displacementScale.value=a.displacementScale,n.displacementBias.value=a.displacementBias),a.emissiveMap&&(n.emissiveMap.value=a.emissiveMap,t(a.emissiveMap,n.emissiveMapTransform)),a.specularMap&&(n.specularMap.value=a.specularMap,t(a.specularMap,n.specularMapTransform)),a.alphaTest>0&&(n.alphaTest.value=a.alphaTest);let s=e.get(a),o=s.envMap,l=s.envMapRotation;o&&(n.envMap.value=o,Pn.copy(l),Pn.x*=-1,Pn.y*=-1,Pn.z*=-1,o.isCubeTexture&&o.isRenderTargetTexture===!1&&(Pn.y*=-1,Pn.z*=-1),n.envMapRotation.value.setFromMatrix4(kf.makeRotationFromEuler(Pn)),n.flipEnvMap.value=o.isCubeTexture&&o.isRenderTargetTexture===!1?-1:1,n.reflectivity.value=a.reflectivity,n.ior.value=a.ior,n.refractionRatio.value=a.refractionRatio),a.lightMap&&(n.lightMap.value=a.lightMap,n.lightMapIntensity.value=a.lightMapIntensity,t(a.lightMap,n.lightMapTransform)),a.aoMap&&(n.aoMap.value=a.aoMap,n.aoMapIntensity.value=a.aoMapIntensity,t(a.aoMap,n.aoMapTransform))}return{refreshFogUniforms:function(n,a){a.color.getRGB(n.fogColor.value,Cu(r)),a.isFog?(n.fogNear.value=a.near,n.fogFar.value=a.far):a.isFogExp2&&(n.fogDensity.value=a.density)},refreshMaterialUniforms:function(n,a,s,o,l){a.isMeshBasicMaterial||a.isMeshLambertMaterial?i(n,a):a.isMeshToonMaterial?(i(n,a),(function(c,h){h.gradientMap&&(c.gradientMap.value=h.gradientMap)})(n,a)):a.isMeshPhongMaterial?(i(n,a),(function(c,h){c.specular.value.copy(h.specular),c.shininess.value=Math.max(h.shininess,1e-4)})(n,a)):a.isMeshStandardMaterial?(i(n,a),(function(c,h){c.metalness.value=h.metalness,h.metalnessMap&&(c.metalnessMap.value=h.metalnessMap,t(h.metalnessMap,c.metalnessMapTransform)),c.roughness.value=h.roughness,h.roughnessMap&&(c.roughnessMap.value=h.roughnessMap,t(h.roughnessMap,c.roughnessMapTransform)),h.envMap&&(c.envMapIntensity.value=h.envMapIntensity)})(n,a),a.isMeshPhysicalMaterial&&(function(c,h,u){c.ior.value=h.ior,h.sheen>0&&(c.sheenColor.value.copy(h.sheenColor).multiplyScalar(h.sheen),c.sheenRoughness.value=h.sheenRoughness,h.sheenColorMap&&(c.sheenColorMap.value=h.sheenColorMap,t(h.sheenColorMap,c.sheenColorMapTransform)),h.sheenRoughnessMap&&(c.sheenRoughnessMap.value=h.sheenRoughnessMap,t(h.sheenRoughnessMap,c.sheenRoughnessMapTransform))),h.clearcoat>0&&(c.clearcoat.value=h.clearcoat,c.clearcoatRoughness.value=h.clearcoatRoughness,h.clearcoatMap&&(c.clearcoatMap.value=h.clearcoatMap,t(h.clearcoatMap,c.clearcoatMapTransform)),h.clearcoatRoughnessMap&&(c.clearcoatRoughnessMap.value=h.clearcoatRoughnessMap,t(h.clearcoatRoughnessMap,c.clearcoatRoughnessMapTransform)),h.clearcoatNormalMap&&(c.clearcoatNormalMap.value=h.clearcoatNormalMap,t(h.clearcoatNormalMap,c.clearcoatNormalMapTransform),c.clearcoatNormalScale.value.copy(h.clearcoatNormalScale),h.side===1&&c.clearcoatNormalScale.value.negate())),h.dispersion>0&&(c.dispersion.value=h.dispersion),h.iridescence>0&&(c.iridescence.value=h.iridescence,c.iridescenceIOR.value=h.iridescenceIOR,c.iridescenceThicknessMinimum.value=h.iridescenceThicknessRange[0],c.iridescenceThicknessMaximum.value=h.iridescenceThicknessRange[1],h.iridescenceMap&&(c.iridescenceMap.value=h.iridescenceMap,t(h.iridescenceMap,c.iridescenceMapTransform)),h.iridescenceThicknessMap&&(c.iridescenceThicknessMap.value=h.iridescenceThicknessMap,t(h.iridescenceThicknessMap,c.iridescenceThicknessMapTransform))),h.transmission>0&&(c.transmission.value=h.transmission,c.transmissionSamplerMap.value=u.texture,c.transmissionSamplerSize.value.set(u.width,u.height),h.transmissionMap&&(c.transmissionMap.value=h.transmissionMap,t(h.transmissionMap,c.transmissionMapTransform)),c.thickness.value=h.thickness,h.thicknessMap&&(c.thicknessMap.value=h.thicknessMap,t(h.thicknessMap,c.thicknessMapTransform)),c.attenuationDistance.value=h.attenuationDistance,c.attenuationColor.value.copy(h.attenuationColor)),h.anisotropy>0&&(c.anisotropyVector.value.set(h.anisotropy*Math.cos(h.anisotropyRotation),h.anisotropy*Math.sin(h.anisotropyRotation)),h.anisotropyMap&&(c.anisotropyMap.value=h.anisotropyMap,t(h.anisotropyMap,c.anisotropyMapTransform))),c.specularIntensity.value=h.specularIntensity,c.specularColor.value.copy(h.specularColor),h.specularColorMap&&(c.specularColorMap.value=h.specularColorMap,t(h.specularColorMap,c.specularColorMapTransform)),h.specularIntensityMap&&(c.specularIntensityMap.value=h.specularIntensityMap,t(h.specularIntensityMap,c.specularIntensityMapTransform))})(n,a,l)):a.isMeshMatcapMaterial?(i(n,a),(function(c,h){h.matcap&&(c.matcap.value=h.matcap)})(n,a)):a.isMeshDepthMaterial?i(n,a):a.isMeshDistanceMaterial?(i(n,a),(function(c,h){let u=e.get(h).light;c.referencePosition.value.setFromMatrixPosition(u.matrixWorld),c.nearDistance.value=u.shadow.camera.near,c.farDistance.value=u.shadow.camera.far})(n,a)):a.isMeshNormalMaterial?i(n,a):a.isLineBasicMaterial?((function(c,h){c.diffuse.value.copy(h.color),c.opacity.value=h.opacity,h.map&&(c.map.value=h.map,t(h.map,c.mapTransform))})(n,a),a.isLineDashedMaterial&&(function(c,h){c.dashSize.value=h.dashSize,c.totalSize.value=h.dashSize+h.gapSize,c.scale.value=h.scale})(n,a)):a.isPointsMaterial?(function(c,h,u,d){c.diffuse.value.copy(h.color),c.opacity.value=h.opacity,c.size.value=h.size*u,c.scale.value=.5*d,h.map&&(c.map.value=h.map,t(h.map,c.uvTransform)),h.alphaMap&&(c.alphaMap.value=h.alphaMap,t(h.alphaMap,c.alphaMapTransform)),h.alphaTest>0&&(c.alphaTest.value=h.alphaTest)})(n,a,s,o):a.isSpriteMaterial?(function(c,h){c.diffuse.value.copy(h.color),c.opacity.value=h.opacity,c.rotation.value=h.rotation,h.map&&(c.map.value=h.map,t(h.map,c.mapTransform)),h.alphaMap&&(c.alphaMap.value=h.alphaMap,t(h.alphaMap,c.alphaMapTransform)),h.alphaTest>0&&(c.alphaTest.value=h.alphaTest)})(n,a):a.isShadowMaterial?(n.color.value.copy(a.color),n.opacity.value=a.opacity):a.isShaderMaterial&&(a.uniformsNeedUpdate=!1)}}}function Nf(r,e,t,i){let n={},a={},s=[],o=r.getParameter(r.MAX_UNIFORM_BUFFER_BINDINGS);function l(u,d,p,f){let x=u.value,m=d+"_"+p;if(f[m]===void 0)return f[m]=typeof x=="number"||typeof x=="boolean"?x:x.clone(),!0;{let v=f[m];if(typeof x=="number"||typeof x=="boolean"){if(v!==x)return f[m]=x,!0}else if(v.equals(x)===!1)return v.copy(x),!0}return!1}function c(u){let d={boundary:0,storage:0};return typeof u=="number"||typeof u=="boolean"?(d.boundary=4,d.storage=4):u.isVector2?(d.boundary=8,d.storage=8):u.isVector3||u.isColor?(d.boundary=16,d.storage=12):u.isVector4?(d.boundary=16,d.storage=16):u.isMatrix3?(d.boundary=48,d.storage=48):u.isMatrix4?(d.boundary=64,d.storage=64):u.isTexture?console.warn("THREE.WebGLRenderer: Texture samplers can not be part of an uniforms group."):console.warn("THREE.WebGLRenderer: Unsupported uniform value type.",u),d}function h(u){let d=u.target;d.removeEventListener("dispose",h);let p=s.indexOf(d.__bindingPointIndex);s.splice(p,1),r.deleteBuffer(n[d.id]),delete n[d.id],delete a[d.id]}return{bind:function(u,d){let p=d.program;i.uniformBlockBinding(u,p)},update:function(u,d){let p=n[u.id];p===void 0&&((function(m){let v=m.uniforms,g=0,b=16;for(let w=0,T=v.length;w<T;w++){let P=Array.isArray(v[w])?v[w]:[v[w]];for(let D=0,O=P.length;D<O;D++){let B=P[D],V=Array.isArray(B.value)?B.value:[B.value];for(let G=0,j=V.length;G<j;G++){let q=c(V[G]),te=g%b,ie=te%q.boundary,ue=te+ie;g+=ie,ue!==0&&b-ue<q.storage&&(g+=b-ue),B.__data=new Float32Array(q.storage/Float32Array.BYTES_PER_ELEMENT),B.__offset=g,g+=q.storage}}}let _=g%b;_>0&&(g+=b-_),m.__size=g,m.__cache={}})(u),p=(function(m){let v=(function(){for(let w=0;w<o;w++)if(s.indexOf(w)===-1)return s.push(w),w;return console.error("THREE.WebGLRenderer: Maximum number of simultaneously usable uniforms groups reached."),0})();m.__bindingPointIndex=v;let g=r.createBuffer(),b=m.__size,_=m.usage;return r.bindBuffer(r.UNIFORM_BUFFER,g),r.bufferData(r.UNIFORM_BUFFER,b,_),r.bindBuffer(r.UNIFORM_BUFFER,null),r.bindBufferBase(r.UNIFORM_BUFFER,v,g),g})(u),n[u.id]=p,u.addEventListener("dispose",h));let f=d.program;i.updateUBOMapping(u,f);let x=e.render.frame;a[u.id]!==x&&((function(m){let v=n[m.id],g=m.uniforms,b=m.__cache;r.bindBuffer(r.UNIFORM_BUFFER,v);for(let _=0,w=g.length;_<w;_++){let T=Array.isArray(g[_])?g[_]:[g[_]];for(let P=0,D=T.length;P<D;P++){let O=T[P];if(l(O,_,P,b)===!0){let B=O.__offset,V=Array.isArray(O.value)?O.value:[O.value],G=0;for(let j=0;j<V.length;j++){let q=V[j],te=c(q);typeof q=="number"||typeof q=="boolean"?(O.__data[0]=q,r.bufferSubData(r.UNIFORM_BUFFER,B+G,O.__data)):q.isMatrix3?(O.__data[0]=q.elements[0],O.__data[1]=q.elements[1],O.__data[2]=q.elements[2],O.__data[3]=0,O.__data[4]=q.elements[3],O.__data[5]=q.elements[4],O.__data[6]=q.elements[5],O.__data[7]=0,O.__data[8]=q.elements[6],O.__data[9]=q.elements[7],O.__data[10]=q.elements[8],O.__data[11]=0):(q.toArray(O.__data,G),G+=te.storage/Float32Array.BYTES_PER_ELEMENT)}r.bufferSubData(r.UNIFORM_BUFFER,B,O.__data)}}}r.bindBuffer(r.UNIFORM_BUFFER,null)})(u),a[u.id]=x)},dispose:function(){for(let u in n)r.deleteBuffer(n[u]);s=[],n={},a={}}}}var ys=class{constructor(e={}){let{canvas:t=Wd(),context:i=null,depth:n=!0,stencil:a=!1,alpha:s=!1,antialias:o=!1,premultipliedAlpha:l=!0,preserveDrawingBuffer:c=!1,powerPreference:h="default",failIfMajorPerformanceCaveat:u=!1,reverseDepthBuffer:d=!1}=e,p;if(this.isWebGLRenderer=!0,i!==null){if(typeof WebGLRenderingContext<"u"&&i instanceof WebGLRenderingContext)throw new Error("THREE.WebGLRenderer: WebGL 1 is not supported since r163.");p=i.getContextAttributes().alpha}else p=s;let f=new Uint32Array(4),x=new Int32Array(4),m=null,v=null,g=[],b=[];this.domElement=t,this.debug={checkShaderErrors:!0,onShaderError:null},this.autoClear=!0,this.autoClearColor=!0,this.autoClearDepth=!0,this.autoClearStencil=!0,this.sortObjects=!0,this.clippingPlanes=[],this.localClippingEnabled=!1,this._outputColorSpace=Vt,this.toneMapping=0,this.toneMappingExposure=1;let _=this,w=!1,T=0,P=0,D=null,O=-1,B=null,V=new st,G=new st,j=null,q=new me(0),te=0,ie=t.width,ue=t.height,oe=1,ne=null,Pe=null,ee=new st(0,0,ie,ue),pe=new st(0,0,ie,ue),Te=!1,ce=new br,de=!1,S=!1,y=new We,I=new We,L=new E,C=new st,U={background:null,fog:null,environment:null,overrideMaterial:null,isScene:!0},M=!1;function R(){return D===null?oe:1}let z,$,F,Q,K,se,Me,Se,Ae,De,qe,Be,_e,Ge,it,re,Y,N,J,ve,Re,Ce,ye,be,k=i;function ge(A,H){return t.getContext(A,H)}try{let A={alpha:!0,depth:n,stencil:a,antialias:o,premultipliedAlpha:l,preserveDrawingBuffer:c,powerPreference:h,failIfMajorPerformanceCaveat:u};if("setAttribute"in t&&t.setAttribute("data-engine","three.js r170"),t.addEventListener("webglcontextlost",qt,!1),t.addEventListener("webglcontextrestored",Lt,!1),t.addEventListener("webglcontextcreationerror",rt,!1),k===null){let H="webgl2";if(k=ge(H,A),k===null)throw ge(H)?new Error("Error creating WebGL context with your selected attributes."):new Error("Error creating WebGL context.")}}catch(A){throw console.error("THREE.WebGLRenderer: "+A.message),A}function Ze(){z=new gp(k),z.init(),Ce=new If(k,z),$=new dp(k,z,e,Ce),F=new Pf(k,z),$.reverseDepthBuffer&&d&&F.buffers.depth.setReversed(!0),Q=new xp(k),K=new _f,se=new Lf(k,z,F,K,$,Ce,Q),Me=new fp(_),Se=new mp(_),Ae=new op(k),ye=new hp(k,Ae),De=new vp(k,Ae,Q,ye),qe=new yp(k,De,Ae,Q),J=new _p(k,$,se),re=new pp(K),Be=new xf(_,Me,Se,z,$,ye,re),_e=new Uf(_,K),Ge=new Mf,it=new Af(z),N=new cp(_,Me,Se,F,qe,p,l),Y=new Rf(_,qe,$),be=new Nf(k,Q,$,F),ve=new up(k,z,Q),Re=new bp(k,z,Q),Q.programs=Be.programs,_.capabilities=$,_.extensions=z,_.properties=K,_.renderLists=Ge,_.shadowMap=Y,_.state=F,_.info=Q}Ze();let Fe=new Bl(_,k);function qt(A){A.preventDefault(),console.log("THREE.WebGLRenderer: Context Lost."),w=!0}function Lt(){console.log("THREE.WebGLRenderer: Context Restored."),w=!1;let A=Q.autoReset,H=Y.enabled,Z=Y.autoUpdate,ae=Y.needsUpdate,W=Y.type;Ze(),Q.autoReset=A,Y.enabled=H,Y.autoUpdate=Z,Y.needsUpdate=ae,Y.type=W}function rt(A){console.error("THREE.WebGLRenderer: A WebGL context could not be created. Reason: ",A.statusMessage)}function Zt(A){let H=A.target;H.removeEventListener("dispose",Zt),(function(Z){(function(ae){let W=K.get(ae).programs;W!==void 0&&(W.forEach((function(fe){Be.releaseProgram(fe)})),ae.isShaderMaterial&&Be.releaseShaderCache(ae))})(Z),K.remove(Z)})(H)}function Li(A,H,Z){A.transparent===!0&&A.side===2&&A.forceSinglePass===!1?(A.side=1,A.needsUpdate=!0,Mn(A,H,Z),A.side=0,A.needsUpdate=!0,Mn(A,H,Z),A.side=2):Mn(A,H,Z)}this.xr=Fe,this.getContext=function(){return k},this.getContextAttributes=function(){return k.getContextAttributes()},this.forceContextLoss=function(){let A=z.get("WEBGL_lose_context");A&&A.loseContext()},this.forceContextRestore=function(){let A=z.get("WEBGL_lose_context");A&&A.restoreContext()},this.getPixelRatio=function(){return oe},this.setPixelRatio=function(A){A!==void 0&&(oe=A,this.setSize(ie,ue,!1))},this.getSize=function(A){return A.set(ie,ue)},this.setSize=function(A,H,Z=!0){Fe.isPresenting?console.warn("THREE.WebGLRenderer: Can't change size while VR device is presenting."):(ie=A,ue=H,t.width=Math.floor(A*oe),t.height=Math.floor(H*oe),Z===!0&&(t.style.width=A+"px",t.style.height=H+"px"),this.setViewport(0,0,A,H))},this.getDrawingBufferSize=function(A){return A.set(ie*oe,ue*oe).floor()},this.setDrawingBufferSize=function(A,H,Z){ie=A,ue=H,oe=Z,t.width=Math.floor(A*Z),t.height=Math.floor(H*Z),this.setViewport(0,0,A,H)},this.getCurrentViewport=function(A){return A.copy(V)},this.getViewport=function(A){return A.copy(ee)},this.setViewport=function(A,H,Z,ae){A.isVector4?ee.set(A.x,A.y,A.z,A.w):ee.set(A,H,Z,ae),F.viewport(V.copy(ee).multiplyScalar(oe).round())},this.getScissor=function(A){return A.copy(pe)},this.setScissor=function(A,H,Z,ae){A.isVector4?pe.set(A.x,A.y,A.z,A.w):pe.set(A,H,Z,ae),F.scissor(G.copy(pe).multiplyScalar(oe).round())},this.getScissorTest=function(){return Te},this.setScissorTest=function(A){F.setScissorTest(Te=A)},this.setOpaqueSort=function(A){ne=A},this.setTransparentSort=function(A){Pe=A},this.getClearColor=function(A){return A.copy(N.getClearColor())},this.setClearColor=function(){N.setClearColor.apply(N,arguments)},this.getClearAlpha=function(){return N.getClearAlpha()},this.setClearAlpha=function(){N.setClearAlpha.apply(N,arguments)},this.clear=function(A=!0,H=!0,Z=!0){let ae=0;if(A){let W=!1;if(D!==null){let fe=D.texture.format;W=fe===Cc||fe===Rc||fe===Ac}if(W){let fe=D.texture.type,Ee=fe===fn||fe===Un||fe===$r||fe===dr||fe===wc||fe===Tc,Le=N.getClearColor(),Ne=N.getClearAlpha(),je=Le.r,Ke=Le.g,ze=Le.b;Ee?(f[0]=je,f[1]=Ke,f[2]=ze,f[3]=Ne,k.clearBufferuiv(k.COLOR,0,f)):(x[0]=je,x[1]=Ke,x[2]=ze,x[3]=Ne,k.clearBufferiv(k.COLOR,0,x))}else ae|=k.COLOR_BUFFER_BIT}H&&(ae|=k.DEPTH_BUFFER_BIT),Z&&(ae|=k.STENCIL_BUFFER_BIT,this.state.buffers.stencil.setMask(4294967295)),k.clear(ae)},this.clearColor=function(){this.clear(!0,!1,!1)},this.clearDepth=function(){this.clear(!1,!0,!1)},this.clearStencil=function(){this.clear(!1,!1,!0)},this.dispose=function(){t.removeEventListener("webglcontextlost",qt,!1),t.removeEventListener("webglcontextrestored",Lt,!1),t.removeEventListener("webglcontextcreationerror",rt,!1),Ge.dispose(),it.dispose(),K.dispose(),Me.dispose(),Se.dispose(),qe.dispose(),ye.dispose(),be.dispose(),Be.dispose(),Fe.dispose(),Fe.removeEventListener("sessionstart",vt),Fe.removeEventListener("sessionend",Wt),_t.stop()},this.renderBufferDirect=function(A,H,Z,ae,W,fe){H===null&&(H=U);let Ee=W.isMesh&&W.matrixWorld.determinant()<0,Le=(function(tt,ti,jt,Je,He){ti.isScene!==!0&&(ti=U),se.resetTextureUnits();let vi=ti.fog,no=Je.isMeshStandardMaterial?ti.environment:null,kr=D===null?_.outputColorSpace:D.isXRRenderTarget===!0?D.texture.colorSpace:wr,Hn=(Je.isMeshStandardMaterial?Se:Me).get(Je.envMap||no),ro=Je.vertexColors===!0&&!!jt.attributes.color&&jt.attributes.color.itemSize===4,ao=!!jt.attributes.tangent&&(!!Je.normalMap||Je.anisotropy>0),so=!!jt.morphAttributes.position,rn=!!jt.morphAttributes.normal,hd=!!jt.morphAttributes.color,Jc=0;Je.toneMapped&&(D!==null&&D.isXRRenderTarget!==!0||(Jc=_.toneMapping));let Zc=jt.morphAttributes.position||jt.morphAttributes.normal||jt.morphAttributes.color,ud=Zc!==void 0?Zc.length:0,et=K.get(Je),dd=v.state.lights;if(de===!0&&(S===!0||tt!==B)){let pi=tt===B&&Je.id===O;re.setState(Je,tt,pi)}let bi=!1;Je.version===et.__version?et.needsLights&&et.lightsStateVersion!==dd.state.version||et.outputColorSpace!==kr||He.isBatchedMesh&&et.batching===!1?bi=!0:He.isBatchedMesh||et.batching!==!0?He.isBatchedMesh&&et.batchingColor===!0&&He.colorTexture===null||He.isBatchedMesh&&et.batchingColor===!1&&He.colorTexture!==null||He.isInstancedMesh&&et.instancing===!1?bi=!0:He.isInstancedMesh||et.instancing!==!0?He.isSkinnedMesh&&et.skinning===!1?bi=!0:He.isSkinnedMesh||et.skinning!==!0?He.isInstancedMesh&&et.instancingColor===!0&&He.instanceColor===null||He.isInstancedMesh&&et.instancingColor===!1&&He.instanceColor!==null||He.isInstancedMesh&&et.instancingMorph===!0&&He.morphTexture===null||He.isInstancedMesh&&et.instancingMorph===!1&&He.morphTexture!==null||et.envMap!==Hn||Je.fog===!0&&et.fog!==vi?bi=!0:et.numClippingPlanes===void 0||et.numClippingPlanes===re.numPlanes&&et.numIntersection===re.numIntersection?(et.vertexAlphas!==ro||et.vertexTangents!==ao||et.morphTargets!==so||et.morphNormals!==rn||et.morphColors!==hd||et.toneMapping!==Jc||et.morphTargetsCount!==ud)&&(bi=!0):bi=!0:bi=!0:bi=!0:bi=!0:(bi=!0,et.__version=Je.version);let Sn=et.currentProgram;bi===!0&&(Sn=Mn(Je,ti,He));let $c=!1,Ur=!1,oo=!1,Et=Sn.getUniforms(),an=et.uniforms;if(F.useProgram(Sn.program)&&($c=!0,Ur=!0,oo=!0),Je.id!==O&&(O=Je.id,Ur=!0),$c||B!==tt){F.buffers.depth.getReversed()?(y.copy(tt.projectionMatrix),(function(wn){let bt=wn.elements;bt[2]=.5*bt[2]+.5*bt[3],bt[6]=.5*bt[6]+.5*bt[7],bt[10]=.5*bt[10]+.5*bt[11],bt[14]=.5*bt[14]+.5*bt[15]})(y),(function(wn){let bt=wn.elements;bt[11]===-1?(bt[10]=-bt[10]-1,bt[14]=-bt[14]):(bt[10]=-bt[10],bt[14]=1-bt[14])})(y),Et.setValue(k,"projectionMatrix",y)):Et.setValue(k,"projectionMatrix",tt.projectionMatrix),Et.setValue(k,"viewMatrix",tt.matrixWorldInverse);let pi=Et.map.cameraPosition;pi!==void 0&&pi.setValue(k,L.setFromMatrixPosition(tt.matrixWorld)),$.logarithmicDepthBuffer&&Et.setValue(k,"logDepthBufFC",2/(Math.log(tt.far+1)/Math.LN2)),(Je.isMeshPhongMaterial||Je.isMeshToonMaterial||Je.isMeshLambertMaterial||Je.isMeshBasicMaterial||Je.isMeshStandardMaterial||Je.isShaderMaterial)&&Et.setValue(k,"isOrthographic",tt.isOrthographicCamera===!0),B!==tt&&(B=tt,Ur=!0,oo=!0)}if(He.isSkinnedMesh){Et.setOptional(k,He,"bindMatrix"),Et.setOptional(k,He,"bindMatrixInverse");let pi=He.skeleton;pi&&(pi.boneTexture===null&&pi.computeBoneTexture(),Et.setValue(k,"boneTexture",pi.boneTexture,se))}He.isBatchedMesh&&(Et.setOptional(k,He,"batchingTexture"),Et.setValue(k,"batchingTexture",He._matricesTexture,se),Et.setOptional(k,He,"batchingIdTexture"),Et.setValue(k,"batchingIdTexture",He._indirectTexture,se),Et.setOptional(k,He,"batchingColorTexture"),He._colorsTexture!==null&&Et.setValue(k,"batchingColorTexture",He._colorsTexture,se));let lo=jt.morphAttributes;lo.position===void 0&&lo.normal===void 0&&lo.color===void 0||J.update(He,jt,Sn),(Ur||et.receiveShadow!==He.receiveShadow)&&(et.receiveShadow=He.receiveShadow,Et.setValue(k,"receiveShadow",He.receiveShadow)),Je.isMeshGouraudMaterial&&Je.envMap!==null&&(an.envMap.value=Hn,an.flipEnvMap.value=Hn.isCubeTexture&&Hn.isRenderTargetTexture===!1?-1:1),Je.isMeshStandardMaterial&&Je.envMap===null&&ti.environment!==null&&(an.envMapIntensity.value=ti.environmentIntensity),Ur&&(Et.setValue(k,"toneMappingExposure",_.toneMappingExposure),et.needsLights&&(xi=oo,(Di=an).ambientLightColor.needsUpdate=xi,Di.lightProbe.needsUpdate=xi,Di.directionalLights.needsUpdate=xi,Di.directionalLightShadows.needsUpdate=xi,Di.pointLights.needsUpdate=xi,Di.pointLightShadows.needsUpdate=xi,Di.spotLights.needsUpdate=xi,Di.spotLightShadows.needsUpdate=xi,Di.rectAreaLights.needsUpdate=xi,Di.hemisphereLights.needsUpdate=xi),vi&&Je.fog===!0&&_e.refreshFogUniforms(an,vi),_e.refreshMaterialUniforms(an,Je,oe,ue,v.state.transmissionRenderTarget[tt.id]),cr.upload(k,Kc(et),an,se));var Di,xi;if(Je.isShaderMaterial&&Je.uniformsNeedUpdate===!0&&(cr.upload(k,Kc(et),an,se),Je.uniformsNeedUpdate=!1),Je.isSpriteMaterial&&Et.setValue(k,"center",He.center),Et.setValue(k,"modelViewMatrix",He.modelViewMatrix),Et.setValue(k,"normalMatrix",He.normalMatrix),Et.setValue(k,"modelMatrix",He.matrixWorld),Je.isShaderMaterial||Je.isRawShaderMaterial){let pi=Je.uniformsGroups;for(let wn=0,bt=pi.length;wn<bt;wn++){let Qc=pi[wn];be.update(Qc,Sn),be.bind(Qc,Sn)}}return Sn})(A,H,Z,ae,W);F.setMaterial(ae,Ee);let Ne=Z.index,je=1;if(ae.wireframe===!0){if(Ne=De.getWireframeAttribute(Z),Ne===void 0)return;je=2}let Ke=Z.drawRange,ze=Z.attributes.position,$e=Ke.start*je,wt=(Ke.start+Ke.count)*je;fe!==null&&($e=Math.max($e,fe.start*je),wt=Math.min(wt,(fe.start+fe.count)*je)),Ne!==null?($e=Math.max($e,0),wt=Math.min(wt,Ne.count)):ze!=null&&($e=Math.max($e,0),wt=Math.min(wt,ze.count));let ft=wt-$e;if(ft<0||ft===1/0)return;let kt;ye.setup(W,ae,Le,Z,Ne);let mt=ve;if(Ne!==null&&(kt=Ae.get(Ne),mt=Re,mt.setIndex(kt)),W.isMesh)ae.wireframe===!0?(F.setLineWidth(ae.wireframeLinewidth*R()),mt.setMode(k.LINES)):mt.setMode(k.TRIANGLES);else if(W.isLine){let tt=ae.linewidth;tt===void 0&&(tt=1),F.setLineWidth(tt*R()),W.isLineSegments?mt.setMode(k.LINES):W.isLineLoop?mt.setMode(k.LINE_LOOP):mt.setMode(k.LINE_STRIP)}else W.isPoints?mt.setMode(k.POINTS):W.isSprite&&mt.setMode(k.TRIANGLES);if(W.isBatchedMesh)if(W._multiDrawInstances!==null)mt.renderMultiDrawInstances(W._multiDrawStarts,W._multiDrawCounts,W._multiDrawCount,W._multiDrawInstances);else if(z.get("WEBGL_multi_draw"))mt.renderMultiDraw(W._multiDrawStarts,W._multiDrawCounts,W._multiDrawCount);else{let tt=W._multiDrawStarts,ti=W._multiDrawCounts,jt=W._multiDrawCount,Je=Ne?Ae.get(Ne).bytesPerElement:1,He=K.get(ae).currentProgram.getUniforms();for(let vi=0;vi<jt;vi++)He.setValue(k,"_gl_DrawID",vi),mt.render(tt[vi]/Je,ti[vi])}else if(W.isInstancedMesh)mt.renderInstances($e,ft,W.count);else if(Z.isInstancedBufferGeometry){let tt=Z._maxInstanceCount!==void 0?Z._maxInstanceCount:1/0,ti=Math.min(Z.instanceCount,tt);mt.renderInstances($e,ft,ti)}else mt.render($e,ft)},this.compile=function(A,H,Z=null){Z===null&&(Z=A),v=it.get(Z),v.init(H),b.push(v),Z.traverseVisible((function(W){W.isLight&&W.layers.test(H.layers)&&(v.pushLight(W),W.castShadow&&v.pushShadow(W))})),A!==Z&&A.traverseVisible((function(W){W.isLight&&W.layers.test(H.layers)&&(v.pushLight(W),W.castShadow&&v.pushShadow(W))})),v.setupLights();let ae=new Set;return A.traverse((function(W){if(!(W.isMesh||W.isPoints||W.isLine||W.isSprite))return;let fe=W.material;if(fe)if(Array.isArray(fe))for(let Ee=0;Ee<fe.length;Ee++){let Le=fe[Ee];Li(Le,Z,W),ae.add(Le)}else Li(fe,Z,W),ae.add(fe)})),b.pop(),v=null,ae},this.compileAsync=function(A,H,Z=null){let ae=this.compile(A,H,Z);return new Promise((W=>{function fe(){ae.forEach((function(Ee){K.get(Ee).currentProgram.isReady()&&ae.delete(Ee)})),ae.size!==0?setTimeout(fe,10):W(A)}z.get("KHR_parallel_shader_compile")!==null?fe():setTimeout(fe,10)}))};let Ve=null;function vt(){_t.stop()}function Wt(){_t.start()}let _t=new Pu;function di(A,H,Z,ae){if(A.visible===!1)return;if(A.layers.test(H.layers)){if(A.isGroup)Z=A.renderOrder;else if(A.isLOD)A.autoUpdate===!0&&A.update(H);else if(A.isLight)v.pushLight(A),A.castShadow&&v.pushShadow(A);else if(A.isSprite){if(!A.frustumCulled||ce.intersectsSprite(A)){ae&&C.setFromMatrixPosition(A.matrixWorld).applyMatrix4(I);let fe=qe.update(A),Ee=A.material;Ee.visible&&m.push(A,fe,Ee,Z,C.z,null)}}else if((A.isMesh||A.isLine||A.isPoints)&&(!A.frustumCulled||ce.intersectsObject(A))){let fe=qe.update(A),Ee=A.material;if(ae&&(A.boundingSphere!==void 0?(A.boundingSphere===null&&A.computeBoundingSphere(),C.copy(A.boundingSphere.center)):(fe.boundingSphere===null&&fe.computeBoundingSphere(),C.copy(fe.boundingSphere.center)),C.applyMatrix4(A.matrixWorld).applyMatrix4(I)),Array.isArray(Ee)){let Le=fe.groups;for(let Ne=0,je=Le.length;Ne<je;Ne++){let Ke=Le[Ne],ze=Ee[Ke.materialIndex];ze&&ze.visible&&m.push(A,fe,ze,Z,C.z,Ke)}}else Ee.visible&&m.push(A,fe,Ee,Z,C.z,null)}}let W=A.children;for(let fe=0,Ee=W.length;fe<Ee;fe++)di(W[fe],H,Z,ae)}function yn(A,H,Z,ae){let W=A.opaque,fe=A.transmissive,Ee=A.transparent;v.setupLightsView(Z),de===!0&&re.setGlobalState(_.clippingPlanes,Z),ae&&F.viewport(V.copy(ae)),W.length>0&&Ii(W,H,Z),fe.length>0&&Ii(fe,H,Z),Ee.length>0&&Ii(Ee,H,Z),F.buffers.depth.setTest(!0),F.buffers.depth.setMask(!0),F.buffers.color.setMask(!0),F.setPolygonOffset(!1)}function Hi(A,H,Z,ae){if((Z.isScene===!0?Z.overrideMaterial:null)!==null)return;v.state.transmissionRenderTarget[ae.id]===void 0&&(v.state.transmissionRenderTarget[ae.id]=new Ai(1,1,{generateMipmaps:!0,type:z.has("EXT_color_buffer_half_float")||z.has("EXT_color_buffer_float")?Gn:fn,minFilter:ar,samples:4,stencilBuffer:a,resolveDepthBuffer:!1,resolveStencilBuffer:!1,colorSpace:nt.workingColorSpace}));let W=v.state.transmissionRenderTarget[ae.id],fe=ae.viewport||V;W.setSize(fe.z,fe.w);let Ee=_.getRenderTarget();_.setRenderTarget(W),_.getClearColor(q),te=_.getClearAlpha(),te<1&&_.setClearColor(16777215,.5),_.clear(),M&&N.render(Z);let Le=_.toneMapping;_.toneMapping=0;let Ne=ae.viewport;if(ae.viewport!==void 0&&(ae.viewport=void 0),v.setupLightsView(ae),de===!0&&re.setGlobalState(_.clippingPlanes,ae),Ii(A,Z,ae),se.updateMultisampleRenderTarget(W),se.updateRenderTargetMipmap(W),z.has("WEBGL_multisampled_render_to_texture")===!1){let je=!1;for(let Ke=0,ze=H.length;Ke<ze;Ke++){let $e=H[Ke],wt=$e.object,ft=$e.geometry,kt=$e.material,mt=$e.group;if(kt.side===2&&wt.layers.test(ae.layers)){let tt=kt.side;kt.side=1,kt.needsUpdate=!0,Dr(wt,Z,ae,ft,kt,mt),kt.side=tt,kt.needsUpdate=!0,je=!0}}je===!0&&(se.updateMultisampleRenderTarget(W),se.updateRenderTargetMipmap(W))}_.setRenderTarget(Ee),_.setClearColor(q,te),Ne!==void 0&&(ae.viewport=Ne),_.toneMapping=Le}function Ii(A,H,Z){let ae=H.isScene===!0?H.overrideMaterial:null;for(let W=0,fe=A.length;W<fe;W++){let Ee=A[W],Le=Ee.object,Ne=Ee.geometry,je=ae===null?Ee.material:ae,Ke=Ee.group;Le.layers.test(Z.layers)&&Dr(Le,H,Z,Ne,je,Ke)}}function Dr(A,H,Z,ae,W,fe){A.onBeforeRender(_,H,Z,ae,W,fe),A.modelViewMatrix.multiplyMatrices(Z.matrixWorldInverse,A.matrixWorld),A.normalMatrix.getNormalMatrix(A.modelViewMatrix),W.onBeforeRender(_,H,Z,ae,A,fe),W.transparent===!0&&W.side===2&&W.forceSinglePass===!1?(W.side=1,W.needsUpdate=!0,_.renderBufferDirect(Z,H,ae,W,A,fe),W.side=0,W.needsUpdate=!0,_.renderBufferDirect(Z,H,ae,W,A,fe),W.side=2):_.renderBufferDirect(Z,H,ae,W,A,fe),A.onAfterRender(_,H,Z,ae,W,fe)}function Mn(A,H,Z){H.isScene!==!0&&(H=U);let ae=K.get(A),W=v.state.lights,fe=v.state.shadowsArray,Ee=W.state.version,Le=Be.getParameters(A,W.state,fe,H,Z),Ne=Be.getProgramCacheKey(Le),je=ae.programs;ae.environment=A.isMeshStandardMaterial?H.environment:null,ae.fog=H.fog,ae.envMap=(A.isMeshStandardMaterial?Se:Me).get(A.envMap||ae.environment),ae.envMapRotation=ae.environment!==null&&A.envMap===null?H.environmentRotation:A.envMapRotation,je===void 0&&(A.addEventListener("dispose",Zt),je=new Map,ae.programs=je);let Ke=je.get(Ne);if(Ke!==void 0){if(ae.currentProgram===Ke&&ae.lightsStateVersion===Ee)return Yc(A,Le),Ke}else Le.uniforms=Be.getUniforms(A),A.onBeforeCompile(Le,_),Ke=Be.acquireProgram(Le,Ne),je.set(Ne,Ke),ae.uniforms=Le.uniforms;let ze=ae.uniforms;return(A.isShaderMaterial||A.isRawShaderMaterial)&&A.clipping!==!0||(ze.clippingPlanes=re.uniform),Yc(A,Le),ae.needsLights=(function($e){return $e.isMeshLambertMaterial||$e.isMeshToonMaterial||$e.isMeshPhongMaterial||$e.isMeshStandardMaterial||$e.isShadowMaterial||$e.isShaderMaterial&&$e.lights===!0})(A),ae.lightsStateVersion=Ee,ae.needsLights&&(ze.ambientLightColor.value=W.state.ambient,ze.lightProbe.value=W.state.probe,ze.directionalLights.value=W.state.directional,ze.directionalLightShadows.value=W.state.directionalShadow,ze.spotLights.value=W.state.spot,ze.spotLightShadows.value=W.state.spotShadow,ze.rectAreaLights.value=W.state.rectArea,ze.ltc_1.value=W.state.rectAreaLTC1,ze.ltc_2.value=W.state.rectAreaLTC2,ze.pointLights.value=W.state.point,ze.pointLightShadows.value=W.state.pointShadow,ze.hemisphereLights.value=W.state.hemi,ze.directionalShadowMap.value=W.state.directionalShadowMap,ze.directionalShadowMatrix.value=W.state.directionalShadowMatrix,ze.spotShadowMap.value=W.state.spotShadowMap,ze.spotLightMatrix.value=W.state.spotLightMatrix,ze.spotLightMap.value=W.state.spotLightMap,ze.pointShadowMap.value=W.state.pointShadowMap,ze.pointShadowMatrix.value=W.state.pointShadowMatrix),ae.currentProgram=Ke,ae.uniformsList=null,Ke}function Kc(A){if(A.uniformsList===null){let H=A.currentProgram.getUniforms();A.uniformsList=cr.seqWithValue(H.seq,A.uniforms)}return A.uniformsList}function Yc(A,H){let Z=K.get(A);Z.outputColorSpace=H.outputColorSpace,Z.batching=H.batching,Z.batchingColor=H.batchingColor,Z.instancing=H.instancing,Z.instancingColor=H.instancingColor,Z.instancingMorph=H.instancingMorph,Z.skinning=H.skinning,Z.morphTargets=H.morphTargets,Z.morphNormals=H.morphNormals,Z.morphColors=H.morphColors,Z.morphTargetsCount=H.morphTargetsCount,Z.numClippingPlanes=H.numClippingPlanes,Z.numIntersection=H.numClipIntersection,Z.vertexAlphas=H.vertexAlphas,Z.vertexTangents=H.vertexTangents,Z.toneMapping=H.toneMapping}_t.setAnimationLoop((function(A){Ve&&Ve(A)})),typeof self<"u"&&_t.setContext(self),this.setAnimationLoop=function(A){Ve=A,Fe.setAnimationLoop(A),A===null?_t.stop():_t.start()},Fe.addEventListener("sessionstart",vt),Fe.addEventListener("sessionend",Wt),this.render=function(A,H){if(H!==void 0&&H.isCamera!==!0)return void console.error("THREE.WebGLRenderer.render: camera is not an instance of THREE.Camera.");if(w===!0)return;if(A.matrixWorldAutoUpdate===!0&&A.updateMatrixWorld(),H.parent===null&&H.matrixWorldAutoUpdate===!0&&H.updateMatrixWorld(),Fe.enabled===!0&&Fe.isPresenting===!0&&(Fe.cameraAutoUpdate===!0&&Fe.updateCamera(H),H=Fe.getCamera()),A.isScene===!0&&A.onBeforeRender(_,A,H,D),v=it.get(A,b.length),v.init(H),b.push(v),I.multiplyMatrices(H.projectionMatrix,H.matrixWorldInverse),ce.setFromProjectionMatrix(I),S=this.localClippingEnabled,de=re.init(this.clippingPlanes,S),m=Ge.get(A,g.length),m.init(),g.push(m),Fe.enabled===!0&&Fe.isPresenting===!0){let fe=_.xr.getDepthSensingMesh();fe!==null&&di(fe,H,-1/0,_.sortObjects)}di(A,H,0,_.sortObjects),m.finish(),_.sortObjects===!0&&m.sort(ne,Pe),M=Fe.enabled===!1||Fe.isPresenting===!1||Fe.hasDepthSensing()===!1,M&&N.addToRenderList(m,A),this.info.render.frame++,de===!0&&re.beginShadows();let Z=v.state.shadowsArray;Y.render(Z,A,H),de===!0&&re.endShadows(),this.info.autoReset===!0&&this.info.reset();let ae=m.opaque,W=m.transmissive;if(v.setupLights(),H.isArrayCamera){let fe=H.cameras;if(W.length>0)for(let Ee=0,Le=fe.length;Ee<Le;Ee++)Hi(ae,W,A,fe[Ee]);M&&N.render(A);for(let Ee=0,Le=fe.length;Ee<Le;Ee++){let Ne=fe[Ee];yn(m,A,Ne,Ne.viewport)}}else W.length>0&&Hi(ae,W,A,H),M&&N.render(A),yn(m,A,H);D!==null&&(se.updateMultisampleRenderTarget(D),se.updateRenderTargetMipmap(D)),A.isScene===!0&&A.onAfterRender(_,A,H),ye.resetDefaultState(),O=-1,B=null,b.pop(),b.length>0?(v=b[b.length-1],de===!0&&re.setGlobalState(_.clippingPlanes,v.state.camera)):v=null,g.pop(),m=g.length>0?g[g.length-1]:null},this.getActiveCubeFace=function(){return T},this.getActiveMipmapLevel=function(){return P},this.getRenderTarget=function(){return D},this.setRenderTargetTextures=function(A,H,Z){K.get(A.texture).__webglTexture=H,K.get(A.depthTexture).__webglTexture=Z;let ae=K.get(A);ae.__hasExternalTextures=!0,ae.__autoAllocateDepthBuffer=Z===void 0,ae.__autoAllocateDepthBuffer||z.has("WEBGL_multisampled_render_to_texture")===!0&&(console.warn("THREE.WebGLRenderer: Render-to-texture extension was disabled because an external texture was provided"),ae.__useRenderToTexture=!1)},this.setRenderTargetFramebuffer=function(A,H){let Z=K.get(A);Z.__webglFramebuffer=H,Z.__useDefaultFramebuffer=H===void 0},this.setRenderTarget=function(A,H=0,Z=0){D=A,T=H,P=Z;let ae=!0,W=null,fe=!1,Ee=!1;if(A){let Le=K.get(A);if(Le.__useDefaultFramebuffer!==void 0)F.bindFramebuffer(k.FRAMEBUFFER,null),ae=!1;else if(Le.__webglFramebuffer===void 0)se.setupRenderTarget(A);else if(Le.__hasExternalTextures)se.rebindTextures(A,K.get(A.texture).__webglTexture,K.get(A.depthTexture).__webglTexture);else if(A.depthBuffer){let Ke=A.depthTexture;if(Le.__boundDepthTexture!==Ke){if(Ke!==null&&K.has(Ke)&&(A.width!==Ke.image.width||A.height!==Ke.image.height))throw new Error("WebGLRenderTarget: Attached DepthTexture is initialized to the incorrect size.");se.setupDepthRenderbuffer(A)}}let Ne=A.texture;(Ne.isData3DTexture||Ne.isDataArrayTexture||Ne.isCompressedArrayTexture)&&(Ee=!0);let je=K.get(A).__webglFramebuffer;A.isWebGLCubeRenderTarget?(W=Array.isArray(je[H])?je[H][Z]:je[H],fe=!0):W=A.samples>0&&se.useMultisampledRTT(A)===!1?K.get(A).__webglMultisampledFramebuffer:Array.isArray(je)?je[Z]:je,V.copy(A.viewport),G.copy(A.scissor),j=A.scissorTest}else V.copy(ee).multiplyScalar(oe).floor(),G.copy(pe).multiplyScalar(oe).floor(),j=Te;if(F.bindFramebuffer(k.FRAMEBUFFER,W)&&ae&&F.drawBuffers(A,W),F.viewport(V),F.scissor(G),F.setScissorTest(j),fe){let Le=K.get(A.texture);k.framebufferTexture2D(k.FRAMEBUFFER,k.COLOR_ATTACHMENT0,k.TEXTURE_CUBE_MAP_POSITIVE_X+H,Le.__webglTexture,Z)}else if(Ee){let Le=K.get(A.texture),Ne=H||0;k.framebufferTextureLayer(k.FRAMEBUFFER,k.COLOR_ATTACHMENT0,Le.__webglTexture,Z||0,Ne)}O=-1},this.readRenderTargetPixels=function(A,H,Z,ae,W,fe,Ee){if(!A||!A.isWebGLRenderTarget)return void console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not THREE.WebGLRenderTarget.");let Le=K.get(A).__webglFramebuffer;if(A.isWebGLCubeRenderTarget&&Ee!==void 0&&(Le=Le[Ee]),Le){F.bindFramebuffer(k.FRAMEBUFFER,Le);try{let Ne=A.texture,je=Ne.format,Ke=Ne.type;if(!$.textureFormatReadable(je))return void console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not in RGBA or implementation defined format.");if(!$.textureTypeReadable(Ke))return void console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not in UnsignedByteType or implementation defined type.");H>=0&&H<=A.width-ae&&Z>=0&&Z<=A.height-W&&k.readPixels(H,Z,ae,W,Ce.convert(je),Ce.convert(Ke),fe)}finally{let Ne=D!==null?K.get(D).__webglFramebuffer:null;F.bindFramebuffer(k.FRAMEBUFFER,Ne)}}},this.readRenderTargetPixelsAsync=async function(A,H,Z,ae,W,fe,Ee){if(!A||!A.isWebGLRenderTarget)throw new Error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not THREE.WebGLRenderTarget.");let Le=K.get(A).__webglFramebuffer;if(A.isWebGLCubeRenderTarget&&Ee!==void 0&&(Le=Le[Ee]),Le){let Ne=A.texture,je=Ne.format,Ke=Ne.type;if(!$.textureFormatReadable(je))throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: renderTarget is not in RGBA or implementation defined format.");if(!$.textureTypeReadable(Ke))throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: renderTarget is not in UnsignedByteType or implementation defined type.");if(H>=0&&H<=A.width-ae&&Z>=0&&Z<=A.height-W){F.bindFramebuffer(k.FRAMEBUFFER,Le);let ze=k.createBuffer();k.bindBuffer(k.PIXEL_PACK_BUFFER,ze),k.bufferData(k.PIXEL_PACK_BUFFER,fe.byteLength,k.STREAM_READ),k.readPixels(H,Z,ae,W,Ce.convert(je),Ce.convert(Ke),0);let $e=D!==null?K.get(D).__webglFramebuffer:null;F.bindFramebuffer(k.FRAMEBUFFER,$e);let wt=k.fenceSync(k.SYNC_GPU_COMMANDS_COMPLETE,0);return k.flush(),await(function(ft,kt,mt){return new Promise((function(tt,ti){setTimeout((function jt(){switch(ft.clientWaitSync(kt,ft.SYNC_FLUSH_COMMANDS_BIT,0)){case ft.WAIT_FAILED:ti();break;case ft.TIMEOUT_EXPIRED:setTimeout(jt,mt);break;default:tt()}}),mt)}))})(k,wt,4),k.bindBuffer(k.PIXEL_PACK_BUFFER,ze),k.getBufferSubData(k.PIXEL_PACK_BUFFER,0,fe),k.deleteBuffer(ze),k.deleteSync(wt),fe}throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: requested read bounds are out of range.")}},this.copyFramebufferToTexture=function(A,H=null,Z=0){A.isTexture!==!0&&(jr("WebGLRenderer: copyFramebufferToTexture function signature has changed."),H=arguments[0]||null,A=arguments[1]);let ae=Math.pow(2,-Z),W=Math.floor(A.image.width*ae),fe=Math.floor(A.image.height*ae),Ee=H!==null?H.x:0,Le=H!==null?H.y:0;se.setTexture2D(A,0),k.copyTexSubImage2D(k.TEXTURE_2D,Z,0,0,Ee,Le,W,fe),F.unbindTexture()},this.copyTextureToTexture=function(A,H,Z=null,ae=null,W=0){let fe,Ee,Le,Ne,je,Ke,ze,$e,wt;A.isTexture!==!0&&(jr("WebGLRenderer: copyTextureToTexture function signature has changed."),ae=arguments[0]||null,A=arguments[1],H=arguments[2],W=arguments[3]||0,Z=null);let ft=A.isCompressedTexture?A.mipmaps[W]:A.image;Z!==null?(fe=Z.max.x-Z.min.x,Ee=Z.max.y-Z.min.y,Le=Z.isBox3?Z.max.z-Z.min.z:1,Ne=Z.min.x,je=Z.min.y,Ke=Z.isBox3?Z.min.z:0):(fe=ft.width,Ee=ft.height,Le=ft.depth||1,Ne=0,je=0,Ke=0),ae!==null?(ze=ae.x,$e=ae.y,wt=ae.z):(ze=0,$e=0,wt=0);let kt=Ce.convert(H.format),mt=Ce.convert(H.type),tt;H.isData3DTexture?(se.setTexture3D(H,0),tt=k.TEXTURE_3D):H.isDataArrayTexture||H.isCompressedArrayTexture?(se.setTexture2DArray(H,0),tt=k.TEXTURE_2D_ARRAY):(se.setTexture2D(H,0),tt=k.TEXTURE_2D),k.pixelStorei(k.UNPACK_FLIP_Y_WEBGL,H.flipY),k.pixelStorei(k.UNPACK_PREMULTIPLY_ALPHA_WEBGL,H.premultiplyAlpha),k.pixelStorei(k.UNPACK_ALIGNMENT,H.unpackAlignment);let ti=k.getParameter(k.UNPACK_ROW_LENGTH),jt=k.getParameter(k.UNPACK_IMAGE_HEIGHT),Je=k.getParameter(k.UNPACK_SKIP_PIXELS),He=k.getParameter(k.UNPACK_SKIP_ROWS),vi=k.getParameter(k.UNPACK_SKIP_IMAGES);k.pixelStorei(k.UNPACK_ROW_LENGTH,ft.width),k.pixelStorei(k.UNPACK_IMAGE_HEIGHT,ft.height),k.pixelStorei(k.UNPACK_SKIP_PIXELS,Ne),k.pixelStorei(k.UNPACK_SKIP_ROWS,je),k.pixelStorei(k.UNPACK_SKIP_IMAGES,Ke);let no=A.isDataArrayTexture||A.isData3DTexture,kr=H.isDataArrayTexture||H.isData3DTexture;if(A.isRenderTargetTexture||A.isDepthTexture){let Hn=K.get(A),ro=K.get(H),ao=K.get(Hn.__renderTarget),so=K.get(ro.__renderTarget);F.bindFramebuffer(k.READ_FRAMEBUFFER,ao.__webglFramebuffer),F.bindFramebuffer(k.DRAW_FRAMEBUFFER,so.__webglFramebuffer);for(let rn=0;rn<Le;rn++)no&&k.framebufferTextureLayer(k.READ_FRAMEBUFFER,k.COLOR_ATTACHMENT0,K.get(A).__webglTexture,W,Ke+rn),A.isDepthTexture?(kr&&k.framebufferTextureLayer(k.DRAW_FRAMEBUFFER,k.COLOR_ATTACHMENT0,K.get(H).__webglTexture,W,wt+rn),k.blitFramebuffer(Ne,je,fe,Ee,ze,$e,fe,Ee,k.DEPTH_BUFFER_BIT,k.NEAREST)):kr?k.copyTexSubImage3D(tt,W,ze,$e,wt+rn,Ne,je,fe,Ee):k.copyTexSubImage2D(tt,W,ze,$e,wt+rn,Ne,je,fe,Ee);F.bindFramebuffer(k.READ_FRAMEBUFFER,null),F.bindFramebuffer(k.DRAW_FRAMEBUFFER,null)}else kr?A.isDataTexture||A.isData3DTexture?k.texSubImage3D(tt,W,ze,$e,wt,fe,Ee,Le,kt,mt,ft.data):H.isCompressedArrayTexture?k.compressedTexSubImage3D(tt,W,ze,$e,wt,fe,Ee,Le,kt,ft.data):k.texSubImage3D(tt,W,ze,$e,wt,fe,Ee,Le,kt,mt,ft):A.isDataTexture?k.texSubImage2D(k.TEXTURE_2D,W,ze,$e,fe,Ee,kt,mt,ft.data):A.isCompressedTexture?k.compressedTexSubImage2D(k.TEXTURE_2D,W,ze,$e,ft.width,ft.height,kt,ft.data):k.texSubImage2D(k.TEXTURE_2D,W,ze,$e,fe,Ee,kt,mt,ft);k.pixelStorei(k.UNPACK_ROW_LENGTH,ti),k.pixelStorei(k.UNPACK_IMAGE_HEIGHT,jt),k.pixelStorei(k.UNPACK_SKIP_PIXELS,Je),k.pixelStorei(k.UNPACK_SKIP_ROWS,He),k.pixelStorei(k.UNPACK_SKIP_IMAGES,vi),W===0&&H.generateMipmaps&&k.generateMipmap(tt),F.unbindTexture()},this.copyTextureToTexture3D=function(A,H,Z=null,ae=null,W=0){return A.isTexture!==!0&&(jr("WebGLRenderer: copyTextureToTexture3D function signature has changed."),Z=arguments[0]||null,ae=arguments[1]||null,A=arguments[2],H=arguments[3],W=arguments[4]||0),jr('WebGLRenderer: copyTextureToTexture3D function has been deprecated. Use "copyTextureToTexture" instead.'),this.copyTextureToTexture(A,H,Z,ae,W)},this.initRenderTarget=function(A){K.get(A).__webglFramebuffer===void 0&&se.setupRenderTarget(A)},this.initTexture=function(A){A.isCubeTexture?se.setTextureCube(A,0):A.isData3DTexture?se.setTexture3D(A,0):A.isDataArrayTexture||A.isCompressedArrayTexture?se.setTexture2DArray(A,0):se.setTexture2D(A,0),F.unbindTexture()},this.resetState=function(){T=0,P=0,D=null,F.reset(),ye.reset()},typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("observe",{detail:this}))}get coordinateSystem(){return fr}get outputColorSpace(){return this._outputColorSpace}set outputColorSpace(e){this._outputColorSpace=e;let t=this.getContext();t.drawingBufferColorspace=nt._getDrawingBufferColorSpace(e),t.unpackColorSpace=nt._getUnpackColorSpace()}},Ms=class r{constructor(e,t=25e-5){this.isFogExp2=!0,this.name="",this.color=new me(e),this.density=t}clone(){return new r(this.color,this.density)}toJSON(){return{type:"FogExp2",name:this.name,color:this.color.getHex(),density:this.density}}},Ss=class r{constructor(e,t=1,i=1e3){this.isFog=!0,this.name="",this.color=new me(e),this.near=t,this.far=i}clone(){return new r(this.color,this.near,this.far)}toJSON(){return{type:"Fog",name:this.name,color:this.color.getHex(),near:this.near,far:this.far}}},$i=class extends Nt{constructor(){super(),this.isScene=!0,this.type="Scene",this.background=null,this.environment=null,this.fog=null,this.backgroundBlurriness=0,this.backgroundIntensity=1,this.backgroundRotation=new ci,this.environmentIntensity=1,this.environmentRotation=new ci,this.overrideMaterial=null,typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("observe",{detail:this}))}copy(e,t){return super.copy(e,t),e.background!==null&&(this.background=e.background.clone()),e.environment!==null&&(this.environment=e.environment.clone()),e.fog!==null&&(this.fog=e.fog.clone()),this.backgroundBlurriness=e.backgroundBlurriness,this.backgroundIntensity=e.backgroundIntensity,this.backgroundRotation.copy(e.backgroundRotation),this.environmentIntensity=e.environmentIntensity,this.environmentRotation.copy(e.environmentRotation),e.overrideMaterial!==null&&(this.overrideMaterial=e.overrideMaterial.clone()),this.matrixAutoUpdate=e.matrixAutoUpdate,this}toJSON(e){let t=super.toJSON(e);return this.fog!==null&&(t.object.fog=this.fog.toJSON()),this.backgroundBlurriness>0&&(t.object.backgroundBlurriness=this.backgroundBlurriness),this.backgroundIntensity!==1&&(t.object.backgroundIntensity=this.backgroundIntensity),t.object.backgroundRotation=this.backgroundRotation.toArray(),this.environmentIntensity!==1&&(t.object.environmentIntensity=this.environmentIntensity),t.object.environmentRotation=this.environmentRotation.toArray(),t}},na=class{constructor(e,t){this.isInterleavedBuffer=!0,this.array=e,this.stride=t,this.count=e!==void 0?e.length/t:0,this.usage=wl,this.updateRanges=[],this.version=0,this.uuid=Oi()}onUploadCallback(){}set needsUpdate(e){e===!0&&this.version++}setUsage(e){return this.usage=e,this}addUpdateRange(e,t){this.updateRanges.push({start:e,count:t})}clearUpdateRanges(){this.updateRanges.length=0}copy(e){return this.array=new e.array.constructor(e.array),this.count=e.count,this.stride=e.stride,this.usage=e.usage,this}copyAt(e,t,i){e*=this.stride,i*=t.stride;for(let n=0,a=this.stride;n<a;n++)this.array[e+n]=t.array[i+n];return this}set(e,t=0){return this.array.set(e,t),this}clone(e){e.arrayBuffers===void 0&&(e.arrayBuffers={}),this.array.buffer._uuid===void 0&&(this.array.buffer._uuid=Oi()),e.arrayBuffers[this.array.buffer._uuid]===void 0&&(e.arrayBuffers[this.array.buffer._uuid]=this.array.slice(0).buffer);let t=new this.array.constructor(e.arrayBuffers[this.array.buffer._uuid]),i=new this.constructor(t,this.stride);return i.setUsage(this.usage),i}onUpload(e){return this.onUploadCallback=e,this}toJSON(e){return e.arrayBuffers===void 0&&(e.arrayBuffers={}),this.array.buffer._uuid===void 0&&(this.array.buffer._uuid=Oi()),e.arrayBuffers[this.array.buffer._uuid]===void 0&&(e.arrayBuffers[this.array.buffer._uuid]=Array.from(new Uint32Array(this.array.buffer))),{uuid:this.uuid,buffer:this.array.buffer._uuid,type:this.array.constructor.name,stride:this.stride}}},ii=new E,ra=class r{constructor(e,t,i,n=!1){this.isInterleavedBufferAttribute=!0,this.name="",this.data=e,this.itemSize=t,this.offset=i,this.normalized=n}get count(){return this.data.count}get array(){return this.data.array}set needsUpdate(e){this.data.needsUpdate=e}applyMatrix4(e){for(let t=0,i=this.data.count;t<i;t++)ii.fromBufferAttribute(this,t),ii.applyMatrix4(e),this.setXYZ(t,ii.x,ii.y,ii.z);return this}applyNormalMatrix(e){for(let t=0,i=this.count;t<i;t++)ii.fromBufferAttribute(this,t),ii.applyNormalMatrix(e),this.setXYZ(t,ii.x,ii.y,ii.z);return this}transformDirection(e){for(let t=0,i=this.count;t<i;t++)ii.fromBufferAttribute(this,t),ii.transformDirection(e),this.setXYZ(t,ii.x,ii.y,ii.z);return this}getComponent(e,t){let i=this.array[e*this.data.stride+this.offset+t];return this.normalized&&(i=Si(i,this.array)),i}setComponent(e,t,i){return this.normalized&&(i=lt(i,this.array)),this.data.array[e*this.data.stride+this.offset+t]=i,this}setX(e,t){return this.normalized&&(t=lt(t,this.array)),this.data.array[e*this.data.stride+this.offset]=t,this}setY(e,t){return this.normalized&&(t=lt(t,this.array)),this.data.array[e*this.data.stride+this.offset+1]=t,this}setZ(e,t){return this.normalized&&(t=lt(t,this.array)),this.data.array[e*this.data.stride+this.offset+2]=t,this}setW(e,t){return this.normalized&&(t=lt(t,this.array)),this.data.array[e*this.data.stride+this.offset+3]=t,this}getX(e){let t=this.data.array[e*this.data.stride+this.offset];return this.normalized&&(t=Si(t,this.array)),t}getY(e){let t=this.data.array[e*this.data.stride+this.offset+1];return this.normalized&&(t=Si(t,this.array)),t}getZ(e){let t=this.data.array[e*this.data.stride+this.offset+2];return this.normalized&&(t=Si(t,this.array)),t}getW(e){let t=this.data.array[e*this.data.stride+this.offset+3];return this.normalized&&(t=Si(t,this.array)),t}setXY(e,t,i){return e=e*this.data.stride+this.offset,this.normalized&&(t=lt(t,this.array),i=lt(i,this.array)),this.data.array[e+0]=t,this.data.array[e+1]=i,this}setXYZ(e,t,i,n){return e=e*this.data.stride+this.offset,this.normalized&&(t=lt(t,this.array),i=lt(i,this.array),n=lt(n,this.array)),this.data.array[e+0]=t,this.data.array[e+1]=i,this.data.array[e+2]=n,this}setXYZW(e,t,i,n,a){return e=e*this.data.stride+this.offset,this.normalized&&(t=lt(t,this.array),i=lt(i,this.array),n=lt(n,this.array),a=lt(a,this.array)),this.data.array[e+0]=t,this.data.array[e+1]=i,this.data.array[e+2]=n,this.data.array[e+3]=a,this}clone(e){if(e===void 0){console.log("THREE.InterleavedBufferAttribute.clone(): Cloning an interleaved buffer attribute will de-interleave buffer data.");let t=[];for(let i=0;i<this.count;i++){let n=i*this.data.stride+this.offset;for(let a=0;a<this.itemSize;a++)t.push(this.data.array[n+a])}return new Tt(new this.array.constructor(t),this.itemSize,this.normalized)}return e.interleavedBuffers===void 0&&(e.interleavedBuffers={}),e.interleavedBuffers[this.data.uuid]===void 0&&(e.interleavedBuffers[this.data.uuid]=this.data.clone(e)),new r(e.interleavedBuffers[this.data.uuid],this.itemSize,this.offset,this.normalized)}toJSON(e){if(e===void 0){console.log("THREE.InterleavedBufferAttribute.toJSON(): Serializing an interleaved buffer attribute will de-interleave buffer data.");let t=[];for(let i=0;i<this.count;i++){let n=i*this.data.stride+this.offset;for(let a=0;a<this.itemSize;a++)t.push(this.data.array[n+a])}return{itemSize:this.itemSize,type:this.array.constructor.name,array:t,normalized:this.normalized}}return e.interleavedBuffers===void 0&&(e.interleavedBuffers={}),e.interleavedBuffers[this.data.uuid]===void 0&&(e.interleavedBuffers[this.data.uuid]=this.data.toJSON(e)),{isInterleavedBufferAttribute:!0,itemSize:this.itemSize,data:this.data.uuid,offset:this.offset,normalized:this.normalized}}};var Rm=new E,Cm=new E,Pm=new E,Lm=new le,Im=new le,Dm=new We,km=new E,Um=new E,Nm=new E,Om=new le,zm=new le,Fm=new le;var Bm=new E,Gm=new E;var Vm=new E,Hm=new st,qm=new st,Wm=new E,jm=new We,Xm=new E,Km=new li,Ym=new We,Jm=new gr;var Gl=class extends ri{constructor(e=null,t=1,i=1,n,a,s,o,l,c=1003,h=1003,u,d){super(null,s,o,l,c,h,n,a,u,d),this.isDataTexture=!0,this.image={data:e,width:t,height:i},this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1}},Zm=new We,$m=new We;var Nn=class extends Tt{constructor(e,t,i,n=1){super(e,t,i),this.isInstancedBufferAttribute=!0,this.meshPerAttribute=n}copy(e){return super.copy(e),this.meshPerAttribute=e.meshPerAttribute,this}toJSON(){let e=super.toJSON();return e.meshPerAttribute=this.meshPerAttribute,e.isInstancedBufferAttribute=!0,e}},nr=new We,Yh=new We,Ya=[],Jh=new Ri,Of=new We,Vr=new Oe,Hr=new li,aa=class extends Oe{constructor(e,t,i){super(e,t),this.isInstancedMesh=!0,this.instanceMatrix=new Nn(new Float32Array(16*i),16),this.instanceColor=null,this.morphTexture=null,this.count=i,this.boundingBox=null,this.boundingSphere=null;for(let n=0;n<i;n++)this.setMatrixAt(n,Of)}computeBoundingBox(){let e=this.geometry,t=this.count;this.boundingBox===null&&(this.boundingBox=new Ri),e.boundingBox===null&&e.computeBoundingBox(),this.boundingBox.makeEmpty();for(let i=0;i<t;i++)this.getMatrixAt(i,nr),Jh.copy(e.boundingBox).applyMatrix4(nr),this.boundingBox.union(Jh)}computeBoundingSphere(){let e=this.geometry,t=this.count;this.boundingSphere===null&&(this.boundingSphere=new li),e.boundingSphere===null&&e.computeBoundingSphere(),this.boundingSphere.makeEmpty();for(let i=0;i<t;i++)this.getMatrixAt(i,nr),Hr.copy(e.boundingSphere).applyMatrix4(nr),this.boundingSphere.union(Hr)}copy(e,t){return super.copy(e,t),this.instanceMatrix.copy(e.instanceMatrix),e.morphTexture!==null&&(this.morphTexture=e.morphTexture.clone()),e.instanceColor!==null&&(this.instanceColor=e.instanceColor.clone()),this.count=e.count,e.boundingBox!==null&&(this.boundingBox=e.boundingBox.clone()),e.boundingSphere!==null&&(this.boundingSphere=e.boundingSphere.clone()),this}getColorAt(e,t){t.fromArray(this.instanceColor.array,3*e)}getMatrixAt(e,t){t.fromArray(this.instanceMatrix.array,16*e)}getMorphAt(e,t){let i=t.morphTargetInfluences,n=this.morphTexture.source.data.data,a=e*(i.length+1)+1;for(let s=0;s<i.length;s++)i[s]=n[a+s]}raycast(e,t){let i=this.matrixWorld,n=this.count;if(Vr.geometry=this.geometry,Vr.material=this.material,Vr.material!==void 0&&(this.boundingSphere===null&&this.computeBoundingSphere(),Hr.copy(this.boundingSphere),Hr.applyMatrix4(i),e.ray.intersectsSphere(Hr)!==!1))for(let a=0;a<n;a++){this.getMatrixAt(a,nr),Yh.multiplyMatrices(i,nr),Vr.matrixWorld=Yh,Vr.raycast(e,Ya);for(let s=0,o=Ya.length;s<o;s++){let l=Ya[s];l.instanceId=a,l.object=this,t.push(l)}Ya.length=0}}setColorAt(e,t){this.instanceColor===null&&(this.instanceColor=new Nn(new Float32Array(3*this.instanceMatrix.count).fill(1),3)),t.toArray(this.instanceColor.array,3*e)}setMatrixAt(e,t){t.toArray(this.instanceMatrix.array,16*e)}setMorphAt(e,t){let i=t.morphTargetInfluences,n=i.length+1;this.morphTexture===null&&(this.morphTexture=new Gl(new Float32Array(n*this.count),n,this.count,Ec,Ui));let a=this.morphTexture.source.data.data,s=0;for(let c=0;c<i.length;c++)s+=i[c];let o=this.geometry.morphTargetsRelative?1:1-s,l=n*e;a[l]=o,a.set(i,l+1)}updateMorphTargets(){}dispose(){return this.dispatchEvent({type:"dispose"}),this.morphTexture!==null&&(this.morphTexture.dispose(),this.morphTexture=null),this}};var Vl=class{constructor(){this.index=0,this.pool=[],this.list=[]}push(e,t,i,n){let a=this.pool,s=this.list;this.index>=a.length&&a.push({start:-1,count:-1,z:-1,index:-1});let o=a[this.index];s.push(o),this.index++,o.start=e,o.count=t,o.z=i,o.index=n}reset(){this.list.length=0,this.index=0}},Qm=new We,eg=new me(1,1,1),tg=new br,ig=new Ri,ng=new li,rg=new E,ag=new E,sg=new E,og=new Vl,lg=new Oe;var Hl=class extends zi{static get type(){return"LineBasicMaterial"}constructor(e){super(),this.isLineBasicMaterial=!0,this.color=new me(16777215),this.map=null,this.linewidth=1,this.linecap="round",this.linejoin="round",this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.linewidth=e.linewidth,this.linecap=e.linecap,this.linejoin=e.linejoin,this.fog=e.fog,this}},ws=new E,Ts=new E,Zh=new We,qr=new gr,Ja=new li,zo=new E,$h=new E,ql=class extends Nt{constructor(e=new at,t=new Hl){super(),this.isLine=!0,this.type="Line",this.geometry=e,this.material=t,this.updateMorphTargets()}copy(e,t){return super.copy(e,t),this.material=Array.isArray(e.material)?e.material.slice():e.material,this.geometry=e.geometry,this}computeLineDistances(){let e=this.geometry;if(e.index===null){let t=e.attributes.position,i=[0];for(let n=1,a=t.count;n<a;n++)ws.fromBufferAttribute(t,n-1),Ts.fromBufferAttribute(t,n),i[n]=i[n-1],i[n]+=ws.distanceTo(Ts);e.setAttribute("lineDistance",new Ie(i,1))}else console.warn("THREE.Line.computeLineDistances(): Computation only possible with non-indexed BufferGeometry.");return this}raycast(e,t){let i=this.geometry,n=this.matrixWorld,a=e.params.Line.threshold,s=i.drawRange;if(i.boundingSphere===null&&i.computeBoundingSphere(),Ja.copy(i.boundingSphere),Ja.applyMatrix4(n),Ja.radius+=a,e.ray.intersectsSphere(Ja)===!1)return;Zh.copy(n).invert(),qr.copy(e.ray).applyMatrix4(Zh);let o=a/((this.scale.x+this.scale.y+this.scale.z)/3),l=o*o,c=this.isLineSegments?2:1,h=i.index,u=i.attributes.position;if(h!==null){let d=Math.max(0,s.start),p=Math.min(h.count,s.start+s.count);for(let f=d,x=p-1;f<x;f+=c){let m=h.getX(f),v=h.getX(f+1),g=Za(this,e,qr,l,m,v);g&&t.push(g)}if(this.isLineLoop){let f=h.getX(p-1),x=h.getX(d),m=Za(this,e,qr,l,f,x);m&&t.push(m)}}else{let d=Math.max(0,s.start),p=Math.min(u.count,s.start+s.count);for(let f=d,x=p-1;f<x;f+=c){let m=Za(this,e,qr,l,f,f+1);m&&t.push(m)}if(this.isLineLoop){let f=Za(this,e,qr,l,p-1,d);f&&t.push(f)}}}updateMorphTargets(){let e=this.geometry.morphAttributes,t=Object.keys(e);if(t.length>0){let i=e[t[0]];if(i!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let n=0,a=i.length;n<a;n++){let s=i[n].name||String(n);this.morphTargetInfluences.push(0),this.morphTargetDictionary[s]=n}}}}};function Za(r,e,t,i,n,a){let s=r.geometry.attributes.position;if(ws.fromBufferAttribute(s,n),Ts.fromBufferAttribute(s,a),t.distanceSqToSegment(ws,Ts,zo,$h)>i)return;zo.applyMatrix4(r.matrixWorld);let o=e.ray.origin.distanceTo(zo);return o<e.near||o>e.far?void 0:{distance:o,point:$h.clone().applyMatrix4(r.matrixWorld),index:n,face:null,faceIndex:null,barycoord:null,object:r}}var Qh=new E,eu=new E,Es=class extends ql{constructor(e,t){super(e,t),this.isLineSegments=!0,this.type="LineSegments"}computeLineDistances(){let e=this.geometry;if(e.index===null){let t=e.attributes.position,i=[];for(let n=0,a=t.count;n<a;n+=2)Qh.fromBufferAttribute(t,n),eu.fromBufferAttribute(t,n+1),i[n]=n===0?0:i[n-1],i[n+1]=i[n]+Qh.distanceTo(eu);e.setAttribute("lineDistance",new Ie(i,1))}else console.warn("THREE.LineSegments.computeLineDistances(): Computation only possible with non-indexed BufferGeometry.");return this}};var Wl=class extends zi{static get type(){return"PointsMaterial"}constructor(e){super(),this.isPointsMaterial=!0,this.color=new me(16777215),this.map=null,this.alphaMap=null,this.size=1,this.sizeAttenuation=!0,this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.alphaMap=e.alphaMap,this.size=e.size,this.sizeAttenuation=e.sizeAttenuation,this.fog=e.fog,this}},tu=new We,jl=new gr,$a=new li,Qa=new E,As=class extends Nt{constructor(e=new at,t=new Wl){super(),this.isPoints=!0,this.type="Points",this.geometry=e,this.material=t,this.updateMorphTargets()}copy(e,t){return super.copy(e,t),this.material=Array.isArray(e.material)?e.material.slice():e.material,this.geometry=e.geometry,this}raycast(e,t){let i=this.geometry,n=this.matrixWorld,a=e.params.Points.threshold,s=i.drawRange;if(i.boundingSphere===null&&i.computeBoundingSphere(),$a.copy(i.boundingSphere),$a.applyMatrix4(n),$a.radius+=a,e.ray.intersectsSphere($a)===!1)return;tu.copy(n).invert(),jl.copy(e.ray).applyMatrix4(tu);let o=a/((this.scale.x+this.scale.y+this.scale.z)/3),l=o*o,c=i.index,h=i.attributes.position;if(c!==null)for(let u=Math.max(0,s.start),d=Math.min(c.count,s.start+s.count);u<d;u++){let p=c.getX(u);Qa.fromBufferAttribute(h,p),iu(Qa,p,l,n,e,t,this)}else for(let u=Math.max(0,s.start),d=Math.min(h.count,s.start+s.count);u<d;u++)Qa.fromBufferAttribute(h,u),iu(Qa,u,l,n,e,t,this)}updateMorphTargets(){let e=this.geometry.morphAttributes,t=Object.keys(e);if(t.length>0){let i=e[t[0]];if(i!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let n=0,a=i.length;n<a;n++){let s=i[n].name||String(n);this.morphTargetInfluences.push(0),this.morphTargetDictionary[s]=n}}}}};function iu(r,e,t,i,n,a,s){let o=jl.distanceSqToPoint(r);if(o<t){let l=new E;jl.closestPointToPoint(r,l),l.applyMatrix4(i);let c=n.ray.origin.distanceTo(l);if(c<n.near||c>n.far)return;a.push({distance:c,distanceToRay:Math.sqrt(o),point:l,index:e,face:null,faceIndex:null,barycoord:null,object:s})}}var On=class extends ri{constructor(e,t,i,n,a,s,o,l,c){super(e,t,i,n,a,s,o,l,c),this.isCanvasTexture=!0,this.needsUpdate=!0}},mi=class{constructor(){this.type="Curve",this.arcLengthDivisions=200}getPoint(){return console.warn("THREE.Curve: .getPoint() not implemented."),null}getPointAt(e,t){let i=this.getUtoTmapping(e);return this.getPoint(i,t)}getPoints(e=5){let t=[];for(let i=0;i<=e;i++)t.push(this.getPoint(i/e));return t}getSpacedPoints(e=5){let t=[];for(let i=0;i<=e;i++)t.push(this.getPointAt(i/e));return t}getLength(){let e=this.getLengths();return e[e.length-1]}getLengths(e=this.arcLengthDivisions){if(this.cacheArcLengths&&this.cacheArcLengths.length===e+1&&!this.needsUpdate)return this.cacheArcLengths;this.needsUpdate=!1;let t=[],i,n=this.getPoint(0),a=0;t.push(0);for(let s=1;s<=e;s++)i=this.getPoint(s/e),a+=i.distanceTo(n),t.push(a),n=i;return this.cacheArcLengths=t,t}updateArcLengths(){this.needsUpdate=!0,this.getLengths()}getUtoTmapping(e,t){let i=this.getLengths(),n=0,a=i.length,s;s=t||e*i[a-1];let o,l=0,c=a-1;for(;l<=c;)if(n=Math.floor(l+(c-l)/2),o=i[n]-s,o<0)l=n+1;else{if(!(o>0)){c=n;break}c=n-1}if(n=c,i[n]===s)return n/(a-1);let h=i[n];return(n+(s-h)/(i[n+1]-h))/(a-1)}getTangent(e,t){let n=e-1e-4,a=e+1e-4;n<0&&(n=0),a>1&&(a=1);let s=this.getPoint(n),o=this.getPoint(a),l=t||(s.isVector2?new le:new E);return l.copy(o).sub(s).normalize(),l}getTangentAt(e,t){let i=this.getUtoTmapping(e);return this.getTangent(i,t)}computeFrenetFrames(e,t){let i=new E,n=[],a=[],s=[],o=new E,l=new We;for(let p=0;p<=e;p++){let f=p/e;n[p]=this.getTangentAt(f,new E)}a[0]=new E,s[0]=new E;let c=Number.MAX_VALUE,h=Math.abs(n[0].x),u=Math.abs(n[0].y),d=Math.abs(n[0].z);h<=c&&(c=h,i.set(1,0,0)),u<=c&&(c=u,i.set(0,1,0)),d<=c&&i.set(0,0,1),o.crossVectors(n[0],i).normalize(),a[0].crossVectors(n[0],o),s[0].crossVectors(n[0],a[0]);for(let p=1;p<=e;p++){if(a[p]=a[p-1].clone(),s[p]=s[p-1].clone(),o.crossVectors(n[p-1],n[p]),o.length()>Number.EPSILON){o.normalize();let f=Math.acos(Ut(n[p-1].dot(n[p]),-1,1));a[p].applyMatrix4(l.makeRotationAxis(o,f))}s[p].crossVectors(n[p],a[p])}if(t===!0){let p=Math.acos(Ut(a[0].dot(a[e]),-1,1));p/=e,n[0].dot(o.crossVectors(a[0],a[e]))>0&&(p=-p);for(let f=1;f<=e;f++)a[f].applyMatrix4(l.makeRotationAxis(n[f],p*f)),s[f].crossVectors(n[f],a[f])}return{tangents:n,normals:a,binormals:s}}clone(){return new this.constructor().copy(this)}copy(e){return this.arcLengthDivisions=e.arcLengthDivisions,this}toJSON(){let e={metadata:{version:4.6,type:"Curve",generator:"Curve.toJSON"}};return e.arcLengthDivisions=this.arcLengthDivisions,e.type=this.type,e}fromJSON(e){return this.arcLengthDivisions=e.arcLengthDivisions,this}},sa=class extends mi{constructor(e=0,t=0,i=1,n=1,a=0,s=2*Math.PI,o=!1,l=0){super(),this.isEllipseCurve=!0,this.type="EllipseCurve",this.aX=e,this.aY=t,this.xRadius=i,this.yRadius=n,this.aStartAngle=a,this.aEndAngle=s,this.aClockwise=o,this.aRotation=l}getPoint(e,t=new le){let i=t,n=2*Math.PI,a=this.aEndAngle-this.aStartAngle,s=Math.abs(a)<Number.EPSILON;for(;a<0;)a+=n;for(;a>n;)a-=n;a<Number.EPSILON&&(a=s?0:n),this.aClockwise!==!0||s||(a===n?a=-n:a-=n);let o=this.aStartAngle+e*a,l=this.aX+this.xRadius*Math.cos(o),c=this.aY+this.yRadius*Math.sin(o);if(this.aRotation!==0){let h=Math.cos(this.aRotation),u=Math.sin(this.aRotation),d=l-this.aX,p=c-this.aY;l=d*h-p*u+this.aX,c=d*u+p*h+this.aY}return i.set(l,c)}copy(e){return super.copy(e),this.aX=e.aX,this.aY=e.aY,this.xRadius=e.xRadius,this.yRadius=e.yRadius,this.aStartAngle=e.aStartAngle,this.aEndAngle=e.aEndAngle,this.aClockwise=e.aClockwise,this.aRotation=e.aRotation,this}toJSON(){let e=super.toJSON();return e.aX=this.aX,e.aY=this.aY,e.xRadius=this.xRadius,e.yRadius=this.yRadius,e.aStartAngle=this.aStartAngle,e.aEndAngle=this.aEndAngle,e.aClockwise=this.aClockwise,e.aRotation=this.aRotation,e}fromJSON(e){return super.fromJSON(e),this.aX=e.aX,this.aY=e.aY,this.xRadius=e.xRadius,this.yRadius=e.yRadius,this.aStartAngle=e.aStartAngle,this.aEndAngle=e.aEndAngle,this.aClockwise=e.aClockwise,this.aRotation=e.aRotation,this}},Xl=class extends sa{constructor(e,t,i,n,a,s){super(e,t,i,i,n,a,s),this.isArcCurve=!0,this.type="ArcCurve"}};function Lc(){let r=0,e=0,t=0,i=0;function n(a,s,o,l){r=a,e=o,t=-3*a+3*s-2*o-l,i=2*a-2*s+o+l}return{initCatmullRom:function(a,s,o,l,c){n(s,o,c*(o-a),c*(l-s))},initNonuniformCatmullRom:function(a,s,o,l,c,h,u){let d=(s-a)/c-(o-a)/(c+h)+(o-s)/h,p=(o-s)/h-(l-s)/(h+u)+(l-o)/u;d*=h,p*=h,n(s,o,d,p)},calc:function(a){let s=a*a;return r+e*a+t*s+i*(s*a)}}}var es=new E,Fo=new Lc,Bo=new Lc,Go=new Lc,oa=class extends mi{constructor(e=[],t=!1,i="centripetal",n=.5){super(),this.isCatmullRomCurve3=!0,this.type="CatmullRomCurve3",this.points=e,this.closed=t,this.curveType=i,this.tension=n}getPoint(e,t=new E){let i=t,n=this.points,a=n.length,s=(a-(this.closed?0:1))*e,o,l,c=Math.floor(s),h=s-c;this.closed?c+=c>0?0:(Math.floor(Math.abs(c)/a)+1)*a:h===0&&c===a-1&&(c=a-2,h=1),this.closed||c>0?o=n[(c-1)%a]:(es.subVectors(n[0],n[1]).add(n[0]),o=es);let u=n[c%a],d=n[(c+1)%a];if(this.closed||c+2<a?l=n[(c+2)%a]:(es.subVectors(n[a-1],n[a-2]).add(n[a-1]),l=es),this.curveType==="centripetal"||this.curveType==="chordal"){let p=this.curveType==="chordal"?.5:.25,f=Math.pow(o.distanceToSquared(u),p),x=Math.pow(u.distanceToSquared(d),p),m=Math.pow(d.distanceToSquared(l),p);x<1e-4&&(x=1),f<1e-4&&(f=x),m<1e-4&&(m=x),Fo.initNonuniformCatmullRom(o.x,u.x,d.x,l.x,f,x,m),Bo.initNonuniformCatmullRom(o.y,u.y,d.y,l.y,f,x,m),Go.initNonuniformCatmullRom(o.z,u.z,d.z,l.z,f,x,m)}else this.curveType==="catmullrom"&&(Fo.initCatmullRom(o.x,u.x,d.x,l.x,this.tension),Bo.initCatmullRom(o.y,u.y,d.y,l.y,this.tension),Go.initCatmullRom(o.z,u.z,d.z,l.z,this.tension));return i.set(Fo.calc(h),Bo.calc(h),Go.calc(h)),i}copy(e){super.copy(e),this.points=[];for(let t=0,i=e.points.length;t<i;t++){let n=e.points[t];this.points.push(n.clone())}return this.closed=e.closed,this.curveType=e.curveType,this.tension=e.tension,this}toJSON(){let e=super.toJSON();e.points=[];for(let t=0,i=this.points.length;t<i;t++){let n=this.points[t];e.points.push(n.toArray())}return e.closed=this.closed,e.curveType=this.curveType,e.tension=this.tension,e}fromJSON(e){super.fromJSON(e),this.points=[];for(let t=0,i=e.points.length;t<i;t++){let n=e.points[t];this.points.push(new E().fromArray(n))}return this.closed=e.closed,this.curveType=e.curveType,this.tension=e.tension,this}};function nu(r,e,t,i,n){let a=.5*(i-e),s=.5*(n-t),o=r*r;return(2*t-2*i+a+s)*(r*o)+(-3*t+3*i-2*a-s)*o+a*r+t}function Yr(r,e,t,i){return(function(n,a){let s=1-n;return s*s*a})(r,e)+(function(n,a){return 2*(1-n)*n*a})(r,t)+(function(n,a){return n*n*a})(r,i)}function Jr(r,e,t,i,n){return(function(a,s){let o=1-a;return o*o*o*s})(r,e)+(function(a,s){let o=1-a;return 3*o*o*a*s})(r,t)+(function(a,s){return 3*(1-a)*a*a*s})(r,i)+(function(a,s){return a*a*a*s})(r,n)}var Rs=class extends mi{constructor(e=new le,t=new le,i=new le,n=new le){super(),this.isCubicBezierCurve=!0,this.type="CubicBezierCurve",this.v0=e,this.v1=t,this.v2=i,this.v3=n}getPoint(e,t=new le){let i=t,n=this.v0,a=this.v1,s=this.v2,o=this.v3;return i.set(Jr(e,n.x,a.x,s.x,o.x),Jr(e,n.y,a.y,s.y,o.y)),i}copy(e){return super.copy(e),this.v0.copy(e.v0),this.v1.copy(e.v1),this.v2.copy(e.v2),this.v3.copy(e.v3),this}toJSON(){let e=super.toJSON();return e.v0=this.v0.toArray(),e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e.v3=this.v3.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v0.fromArray(e.v0),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this.v3.fromArray(e.v3),this}},Kl=class extends mi{constructor(e=new E,t=new E,i=new E,n=new E){super(),this.isCubicBezierCurve3=!0,this.type="CubicBezierCurve3",this.v0=e,this.v1=t,this.v2=i,this.v3=n}getPoint(e,t=new E){let i=t,n=this.v0,a=this.v1,s=this.v2,o=this.v3;return i.set(Jr(e,n.x,a.x,s.x,o.x),Jr(e,n.y,a.y,s.y,o.y),Jr(e,n.z,a.z,s.z,o.z)),i}copy(e){return super.copy(e),this.v0.copy(e.v0),this.v1.copy(e.v1),this.v2.copy(e.v2),this.v3.copy(e.v3),this}toJSON(){let e=super.toJSON();return e.v0=this.v0.toArray(),e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e.v3=this.v3.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v0.fromArray(e.v0),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this.v3.fromArray(e.v3),this}},Cs=class extends mi{constructor(e=new le,t=new le){super(),this.isLineCurve=!0,this.type="LineCurve",this.v1=e,this.v2=t}getPoint(e,t=new le){let i=t;return e===1?i.copy(this.v2):(i.copy(this.v2).sub(this.v1),i.multiplyScalar(e).add(this.v1)),i}getPointAt(e,t){return this.getPoint(e,t)}getTangent(e,t=new le){return t.subVectors(this.v2,this.v1).normalize()}getTangentAt(e,t){return this.getTangent(e,t)}copy(e){return super.copy(e),this.v1.copy(e.v1),this.v2.copy(e.v2),this}toJSON(){let e=super.toJSON();return e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this}},Yl=class extends mi{constructor(e=new E,t=new E){super(),this.isLineCurve3=!0,this.type="LineCurve3",this.v1=e,this.v2=t}getPoint(e,t=new E){let i=t;return e===1?i.copy(this.v2):(i.copy(this.v2).sub(this.v1),i.multiplyScalar(e).add(this.v1)),i}getPointAt(e,t){return this.getPoint(e,t)}getTangent(e,t=new E){return t.subVectors(this.v2,this.v1).normalize()}getTangentAt(e,t){return this.getTangent(e,t)}copy(e){return super.copy(e),this.v1.copy(e.v1),this.v2.copy(e.v2),this}toJSON(){let e=super.toJSON();return e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this}},Ps=class extends mi{constructor(e=new le,t=new le,i=new le){super(),this.isQuadraticBezierCurve=!0,this.type="QuadraticBezierCurve",this.v0=e,this.v1=t,this.v2=i}getPoint(e,t=new le){let i=t,n=this.v0,a=this.v1,s=this.v2;return i.set(Yr(e,n.x,a.x,s.x),Yr(e,n.y,a.y,s.y)),i}copy(e){return super.copy(e),this.v0.copy(e.v0),this.v1.copy(e.v1),this.v2.copy(e.v2),this}toJSON(){let e=super.toJSON();return e.v0=this.v0.toArray(),e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v0.fromArray(e.v0),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this}},Ls=class extends mi{constructor(e=new E,t=new E,i=new E){super(),this.isQuadraticBezierCurve3=!0,this.type="QuadraticBezierCurve3",this.v0=e,this.v1=t,this.v2=i}getPoint(e,t=new E){let i=t,n=this.v0,a=this.v1,s=this.v2;return i.set(Yr(e,n.x,a.x,s.x),Yr(e,n.y,a.y,s.y),Yr(e,n.z,a.z,s.z)),i}copy(e){return super.copy(e),this.v0.copy(e.v0),this.v1.copy(e.v1),this.v2.copy(e.v2),this}toJSON(){let e=super.toJSON();return e.v0=this.v0.toArray(),e.v1=this.v1.toArray(),e.v2=this.v2.toArray(),e}fromJSON(e){return super.fromJSON(e),this.v0.fromArray(e.v0),this.v1.fromArray(e.v1),this.v2.fromArray(e.v2),this}},Is=class extends mi{constructor(e=[]){super(),this.isSplineCurve=!0,this.type="SplineCurve",this.points=e}getPoint(e,t=new le){let i=t,n=this.points,a=(n.length-1)*e,s=Math.floor(a),o=a-s,l=n[s===0?s:s-1],c=n[s],h=n[s>n.length-2?n.length-1:s+1],u=n[s>n.length-3?n.length-1:s+2];return i.set(nu(o,l.x,c.x,h.x,u.x),nu(o,l.y,c.y,h.y,u.y)),i}copy(e){super.copy(e),this.points=[];for(let t=0,i=e.points.length;t<i;t++){let n=e.points[t];this.points.push(n.clone())}return this}toJSON(){let e=super.toJSON();e.points=[];for(let t=0,i=this.points.length;t<i;t++){let n=this.points[t];e.points.push(n.toArray())}return e}fromJSON(e){super.fromJSON(e),this.points=[];for(let t=0,i=e.points.length;t<i;t++){let n=e.points[t];this.points.push(new le().fromArray(n))}return this}},Ds=Object.freeze({__proto__:null,ArcCurve:Xl,CatmullRomCurve3:oa,CubicBezierCurve:Rs,CubicBezierCurve3:Kl,EllipseCurve:sa,LineCurve:Cs,LineCurve3:Yl,QuadraticBezierCurve:Ps,QuadraticBezierCurve3:Ls,SplineCurve:Is}),Jl=class extends mi{constructor(){super(),this.type="CurvePath",this.curves=[],this.autoClose=!1}add(e){this.curves.push(e)}closePath(){let e=this.curves[0].getPoint(0),t=this.curves[this.curves.length-1].getPoint(1);if(!e.equals(t)){let i=e.isVector2===!0?"LineCurve":"LineCurve3";this.curves.push(new Ds[i](t,e))}return this}getPoint(e,t){let i=e*this.getLength(),n=this.getCurveLengths(),a=0;for(;a<n.length;){if(n[a]>=i){let s=n[a]-i,o=this.curves[a],l=o.getLength(),c=l===0?0:1-s/l;return o.getPointAt(c,t)}a++}return null}getLength(){let e=this.getCurveLengths();return e[e.length-1]}updateArcLengths(){this.needsUpdate=!0,this.cacheLengths=null,this.getCurveLengths()}getCurveLengths(){if(this.cacheLengths&&this.cacheLengths.length===this.curves.length)return this.cacheLengths;let e=[],t=0;for(let i=0,n=this.curves.length;i<n;i++)t+=this.curves[i].getLength(),e.push(t);return this.cacheLengths=e,e}getSpacedPoints(e=40){let t=[];for(let i=0;i<=e;i++)t.push(this.getPoint(i/e));return this.autoClose&&t.push(t[0]),t}getPoints(e=12){let t=[],i;for(let n=0,a=this.curves;n<a.length;n++){let s=a[n],o=s.isEllipseCurve?2*e:s.isLineCurve||s.isLineCurve3?1:s.isSplineCurve?e*s.points.length:e,l=s.getPoints(o);for(let c=0;c<l.length;c++){let h=l[c];i&&i.equals(h)||(t.push(h),i=h)}}return this.autoClose&&t.length>1&&!t[t.length-1].equals(t[0])&&t.push(t[0]),t}copy(e){super.copy(e),this.curves=[];for(let t=0,i=e.curves.length;t<i;t++){let n=e.curves[t];this.curves.push(n.clone())}return this.autoClose=e.autoClose,this}toJSON(){let e=super.toJSON();e.autoClose=this.autoClose,e.curves=[];for(let t=0,i=this.curves.length;t<i;t++){let n=this.curves[t];e.curves.push(n.toJSON())}return e}fromJSON(e){super.fromJSON(e),this.autoClose=e.autoClose,this.curves=[];for(let t=0,i=e.curves.length;t<i;t++){let n=e.curves[t];this.curves.push(new Ds[n.type]().fromJSON(n))}return this}},la=class extends Jl{constructor(e){super(),this.type="Path",this.currentPoint=new le,e&&this.setFromPoints(e)}setFromPoints(e){this.moveTo(e[0].x,e[0].y);for(let t=1,i=e.length;t<i;t++)this.lineTo(e[t].x,e[t].y);return this}moveTo(e,t){return this.currentPoint.set(e,t),this}lineTo(e,t){let i=new Cs(this.currentPoint.clone(),new le(e,t));return this.curves.push(i),this.currentPoint.set(e,t),this}quadraticCurveTo(e,t,i,n){let a=new Ps(this.currentPoint.clone(),new le(e,t),new le(i,n));return this.curves.push(a),this.currentPoint.set(i,n),this}bezierCurveTo(e,t,i,n,a,s){let o=new Rs(this.currentPoint.clone(),new le(e,t),new le(i,n),new le(a,s));return this.curves.push(o),this.currentPoint.set(a,s),this}splineThru(e){let t=[this.currentPoint.clone()].concat(e),i=new Is(t);return this.curves.push(i),this.currentPoint.copy(e[e.length-1]),this}arc(e,t,i,n,a,s){let o=this.currentPoint.x,l=this.currentPoint.y;return this.absarc(e+o,t+l,i,n,a,s),this}absarc(e,t,i,n,a,s){return this.absellipse(e,t,i,i,n,a,s),this}ellipse(e,t,i,n,a,s,o,l){let c=this.currentPoint.x,h=this.currentPoint.y;return this.absellipse(e+c,t+h,i,n,a,s,o,l),this}absellipse(e,t,i,n,a,s,o,l){let c=new sa(e,t,i,n,a,s,o,l);if(this.curves.length>0){let u=c.getPoint(0);u.equals(this.currentPoint)||this.lineTo(u.x,u.y)}this.curves.push(c);let h=c.getPoint(1);return this.currentPoint.copy(h),this}copy(e){return super.copy(e),this.currentPoint.copy(e.currentPoint),this}toJSON(){let e=super.toJSON();return e.currentPoint=this.currentPoint.toArray(),e}fromJSON(e){return super.fromJSON(e),this.currentPoint.fromArray(e.currentPoint),this}},ks=class r extends at{constructor(e=[new le(0,-.5),new le(.5,0),new le(0,.5)],t=12,i=0,n=2*Math.PI){super(),this.type="LatheGeometry",this.parameters={points:e,segments:t,phiStart:i,phiLength:n},t=Math.floor(t),n=Ut(n,0,2*Math.PI);let a=[],s=[],o=[],l=[],c=[],h=1/t,u=new E,d=new le,p=new E,f=new E,x=new E,m=0,v=0;for(let g=0;g<=e.length-1;g++)switch(g){case 0:m=e[g+1].x-e[g].x,v=e[g+1].y-e[g].y,p.x=1*v,p.y=-m,p.z=0*v,x.copy(p),p.normalize(),l.push(p.x,p.y,p.z);break;case e.length-1:l.push(x.x,x.y,x.z);break;default:m=e[g+1].x-e[g].x,v=e[g+1].y-e[g].y,p.x=1*v,p.y=-m,p.z=0*v,f.copy(p),p.x+=x.x,p.y+=x.y,p.z+=x.z,p.normalize(),l.push(p.x,p.y,p.z),x.copy(f)}for(let g=0;g<=t;g++){let b=i+g*h*n,_=Math.sin(b),w=Math.cos(b);for(let T=0;T<=e.length-1;T++){u.x=e[T].x*_,u.y=e[T].y,u.z=e[T].x*w,s.push(u.x,u.y,u.z),d.x=g/t,d.y=T/(e.length-1),o.push(d.x,d.y);let P=l[3*T+0]*_,D=l[3*T+1],O=l[3*T+0]*w;c.push(P,D,O)}}for(let g=0;g<t;g++)for(let b=0;b<e.length-1;b++){let _=b+g*e.length,w=_,T=_+e.length,P=_+e.length+1,D=_+1;a.push(w,T,D),a.push(P,D,T)}this.setIndex(a),this.setAttribute("position",new Ie(s,3)),this.setAttribute("uv",new Ie(o,2)),this.setAttribute("normal",new Ie(c,3))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new r(e.points,e.segments,e.phiStart,e.phiLength)}},Zl=class r extends ks{constructor(e=1,t=1,i=4,n=8){let a=new la;a.absarc(0,-t/2,e,1.5*Math.PI,0),a.absarc(0,t/2,e,0,.5*Math.PI),super(a.getPoints(i),n),this.type="CapsuleGeometry",this.parameters={radius:e,length:t,capSegments:i,radialSegments:n}}static fromJSON(e){return new r(e.radius,e.length,e.capSegments,e.radialSegments)}},vn=class r extends at{constructor(e=1,t=32,i=0,n=2*Math.PI){super(),this.type="CircleGeometry",this.parameters={radius:e,segments:t,thetaStart:i,thetaLength:n},t=Math.max(3,t);let a=[],s=[],o=[],l=[],c=new E,h=new le;s.push(0,0,0),o.push(0,0,1),l.push(.5,.5);for(let u=0,d=3;u<=t;u++,d+=3){let p=i+u/t*n;c.x=e*Math.cos(p),c.y=e*Math.sin(p),s.push(c.x,c.y,c.z),o.push(0,0,1),h.x=(s[d]/e+1)/2,h.y=(s[d+1]/e+1)/2,l.push(h.x,h.y)}for(let u=1;u<=t;u++)a.push(u,u+1,0);this.setIndex(a),this.setAttribute("position",new Ie(s,3)),this.setAttribute("normal",new Ie(o,3)),this.setAttribute("uv",new Ie(l,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new r(e.radius,e.segments,e.thetaStart,e.thetaLength)}},Qi=class r extends at{constructor(e=1,t=1,i=1,n=32,a=1,s=!1,o=0,l=2*Math.PI){super(),this.type="CylinderGeometry",this.parameters={radiusTop:e,radiusBottom:t,height:i,radialSegments:n,heightSegments:a,openEnded:s,thetaStart:o,thetaLength:l};let c=this;n=Math.floor(n),a=Math.floor(a);let h=[],u=[],d=[],p=[],f=0,x=[],m=i/2,v=0;function g(b){let _=f,w=new le,T=new E,P=0,D=b===!0?e:t,O=b===!0?1:-1;for(let V=1;V<=n;V++)u.push(0,m*O,0),d.push(0,O,0),p.push(.5,.5),f++;let B=f;for(let V=0;V<=n;V++){let G=V/n*l+o,j=Math.cos(G),q=Math.sin(G);T.x=D*q,T.y=m*O,T.z=D*j,u.push(T.x,T.y,T.z),d.push(0,O,0),w.x=.5*j+.5,w.y=.5*q*O+.5,p.push(w.x,w.y),f++}for(let V=0;V<n;V++){let G=_+V,j=B+V;b===!0?h.push(j,j+1,G):h.push(j+1,j,G),P+=3}c.addGroup(v,P,b===!0?1:2),v+=P}(function(){let b=new E,_=new E,w=0,T=(t-e)/i;for(let P=0;P<=a;P++){let D=[],O=P/a,B=O*(t-e)+e;for(let V=0;V<=n;V++){let G=V/n,j=G*l+o,q=Math.sin(j),te=Math.cos(j);_.x=B*q,_.y=-O*i+m,_.z=B*te,u.push(_.x,_.y,_.z),b.set(q,T,te).normalize(),d.push(b.x,b.y,b.z),p.push(G,1-O),D.push(f++)}x.push(D)}for(let P=0;P<n;P++)for(let D=0;D<a;D++){let O=x[D][P],B=x[D+1][P],V=x[D+1][P+1],G=x[D][P+1];(e>0||D!==0)&&(h.push(O,B,G),w+=3),(t>0||D!==a-1)&&(h.push(B,V,G),w+=3)}c.addGroup(v,w,0),v+=w})(),s===!1&&(e>0&&g(!0),t>0&&g(!1)),this.setIndex(h),this.setAttribute("position",new Ie(u,3)),this.setAttribute("normal",new Ie(d,3)),this.setAttribute("uv",new Ie(p,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new r(e.radiusTop,e.radiusBottom,e.height,e.radialSegments,e.heightSegments,e.openEnded,e.thetaStart,e.thetaLength)}},$l=class r extends Qi{constructor(e=1,t=1,i=32,n=1,a=!1,s=0,o=2*Math.PI){super(0,e,t,i,n,a,s,o),this.type="ConeGeometry",this.parameters={radius:e,height:t,radialSegments:i,heightSegments:n,openEnded:a,thetaStart:s,thetaLength:o}}static fromJSON(e){return new r(e.radius,e.height,e.radialSegments,e.heightSegments,e.openEnded,e.thetaStart,e.thetaLength)}},zn=class r extends at{constructor(e=[],t=[],i=1,n=0){super(),this.type="PolyhedronGeometry",this.parameters={vertices:e,indices:t,radius:i,detail:n};let a=[],s=[];function o(d,p,f,x){let m=x+1,v=[];for(let g=0;g<=m;g++){v[g]=[];let b=d.clone().lerp(f,g/m),_=p.clone().lerp(f,g/m),w=m-g;for(let T=0;T<=w;T++)v[g][T]=T===0&&g===m?b:b.clone().lerp(_,T/w)}for(let g=0;g<m;g++)for(let b=0;b<2*(m-g)-1;b++){let _=Math.floor(b/2);b%2==0?(l(v[g][_+1]),l(v[g+1][_]),l(v[g][_])):(l(v[g][_+1]),l(v[g+1][_+1]),l(v[g+1][_]))}}function l(d){a.push(d.x,d.y,d.z)}function c(d,p){let f=3*d;p.x=e[f+0],p.y=e[f+1],p.z=e[f+2]}function h(d,p,f,x){x<0&&d.x===1&&(s[p]=d.x-1),f.x===0&&f.z===0&&(s[p]=x/2/Math.PI+.5)}function u(d){return Math.atan2(d.z,-d.x)}(function(d){let p=new E,f=new E,x=new E;for(let m=0;m<t.length;m+=3)c(t[m+0],p),c(t[m+1],f),c(t[m+2],x),o(p,f,x,d)})(n),(function(d){let p=new E;for(let f=0;f<a.length;f+=3)p.x=a[f+0],p.y=a[f+1],p.z=a[f+2],p.normalize().multiplyScalar(d),a[f+0]=p.x,a[f+1]=p.y,a[f+2]=p.z})(i),(function(){let d=new E;for(let f=0;f<a.length;f+=3){d.x=a[f+0],d.y=a[f+1],d.z=a[f+2];let x=u(d)/2/Math.PI+.5,m=(p=d,Math.atan2(-p.y,Math.sqrt(p.x*p.x+p.z*p.z))/Math.PI+.5);s.push(x,1-m)}var p;(function(){let f=new E,x=new E,m=new E,v=new E,g=new le,b=new le,_=new le;for(let w=0,T=0;w<a.length;w+=9,T+=6){f.set(a[w+0],a[w+1],a[w+2]),x.set(a[w+3],a[w+4],a[w+5]),m.set(a[w+6],a[w+7],a[w+8]),g.set(s[T+0],s[T+1]),b.set(s[T+2],s[T+3]),_.set(s[T+4],s[T+5]),v.copy(f).add(x).add(m).divideScalar(3);let P=u(v);h(g,T+0,f,P),h(b,T+2,x,P),h(_,T+4,m,P)}})(),(function(){for(let f=0;f<s.length;f+=6){let x=s[f+0],m=s[f+2],v=s[f+4],g=Math.max(x,m,v),b=Math.min(x,m,v);g>.9&&b<.1&&(x<.2&&(s[f+0]+=1),m<.2&&(s[f+2]+=1),v<.2&&(s[f+4]+=1))}})()})(),this.setAttribute("position",new Ie(a,3)),this.setAttribute("normal",new Ie(a.slice(),3)),this.setAttribute("uv",new Ie(s,2)),n===0?this.computeVertexNormals():this.normalizeNormals()}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new r(e.vertices,e.indices,e.radius,e.details)}},Ql=class r extends zn{constructor(e=1,t=0){let i=(1+Math.sqrt(5))/2,n=1/i;super([-1,-1,-1,-1,-1,1,-1,1,-1,-1,1,1,1,-1,-1,1,-1,1,1,1,-1,1,1,1,0,-n,-i,0,-n,i,0,n,-i,0,n,i,-n,-i,0,-n,i,0,n,-i,0,n,i,0,-i,0,-n,i,0,-n,-i,0,n,i,0,n],[3,11,7,3,7,15,3,15,13,7,19,17,7,17,6,7,6,15,17,4,8,17,8,10,17,10,6,8,0,16,8,16,2,8,2,10,0,12,1,0,1,18,0,18,16,6,10,2,6,2,13,6,13,15,2,16,18,2,18,3,2,3,13,18,1,9,18,9,11,18,11,3,4,14,12,4,12,0,4,0,8,11,9,5,11,5,19,11,19,7,19,5,14,19,14,4,19,4,17,1,12,14,1,14,5,1,5,9],e,t),this.type="DodecahedronGeometry",this.parameters={radius:e,detail:t}}static fromJSON(e){return new r(e.radius,e.detail)}},ts=new E,is=new E,Vo=new E,ns=new dn,ec=class extends at{constructor(e=null,t=1){if(super(),this.type="EdgesGeometry",this.parameters={geometry:e,thresholdAngle:t},e!==null){let n=Math.pow(10,4),a=Math.cos(or*t),s=e.getIndex(),o=e.getAttribute("position"),l=s?s.count:o.count,c=[0,0,0],h=["a","b","c"],u=new Array(3),d={},p=[];for(let f=0;f<l;f+=3){s?(c[0]=s.getX(f),c[1]=s.getX(f+1),c[2]=s.getX(f+2)):(c[0]=f,c[1]=f+1,c[2]=f+2);let{a:x,b:m,c:v}=ns;if(x.fromBufferAttribute(o,c[0]),m.fromBufferAttribute(o,c[1]),v.fromBufferAttribute(o,c[2]),ns.getNormal(Vo),u[0]=`${Math.round(x.x*n)},${Math.round(x.y*n)},${Math.round(x.z*n)}`,u[1]=`${Math.round(m.x*n)},${Math.round(m.y*n)},${Math.round(m.z*n)}`,u[2]=`${Math.round(v.x*n)},${Math.round(v.y*n)},${Math.round(v.z*n)}`,u[0]!==u[1]&&u[1]!==u[2]&&u[2]!==u[0])for(let g=0;g<3;g++){let b=(g+1)%3,_=u[g],w=u[b],T=ns[h[g]],P=ns[h[b]],D=`${_}_${w}`,O=`${w}_${_}`;O in d&&d[O]?(Vo.dot(d[O].normal)<=a&&(p.push(T.x,T.y,T.z),p.push(P.x,P.y,P.z)),d[O]=null):D in d||(d[D]={index0:c[g],index1:c[b],normal:Vo.clone()})}}for(let f in d)if(d[f]){let{index0:x,index1:m}=d[f];ts.fromBufferAttribute(o,x),is.fromBufferAttribute(o,m),p.push(ts.x,ts.y,ts.z),p.push(is.x,is.y,is.z)}this.setAttribute("position",new Ie(p,3))}}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}},Us=class extends la{constructor(e){super(e),this.uuid=Oi(),this.type="Shape",this.holes=[]}getPointsHoles(e){let t=[];for(let i=0,n=this.holes.length;i<n;i++)t[i]=this.holes[i].getPoints(e);return t}extractPoints(e){return{shape:this.getPoints(e),holes:this.getPointsHoles(e)}}copy(e){super.copy(e),this.holes=[];for(let t=0,i=e.holes.length;t<i;t++){let n=e.holes[t];this.holes.push(n.clone())}return this}toJSON(){let e=super.toJSON();e.uuid=this.uuid,e.holes=[];for(let t=0,i=this.holes.length;t<i;t++){let n=this.holes[t];e.holes.push(n.toJSON())}return e}fromJSON(e){super.fromJSON(e),this.uuid=e.uuid,this.holes=[];for(let t=0,i=e.holes.length;t<i;t++){let n=e.holes[t];this.holes.push(new la().fromJSON(n))}return this}},zf=function(r,e,t=2){let i=e&&e.length,n=i?e[0]*t:r.length,a=ru(r,0,n,t,!0),s=[];if(!a||a.next===a.prev)return s;let o,l,c,h,u,d,p;if(i&&(a=(function(f,x,m,v){let g=[],b,_,w,T,P;for(b=0,_=x.length;b<_;b++)w=x[b]*v,T=b<_-1?x[b+1]*v:f.length,P=ru(f,w,T,v,!1),P===P.next&&(P.steiner=!0),g.push(jf(P));for(g.sort(Hf),b=0;b<g.length;b++)m=qf(g[b],m);return m})(r,e,a,t)),r.length>80*t){o=c=r[0],l=h=r[1];for(let f=t;f<n;f+=t)u=r[f],d=r[f+1],u<o&&(o=u),d<l&&(l=d),u>c&&(c=u),d>h&&(h=d);p=Math.max(c-o,h-l),p=p!==0?32767/p:0}return ca(a,s,t,o,l,p,0),s};function ru(r,e,t,i,n){let a,s;if(n===(function(o,l,c,h){let u=0;for(let d=l,p=c-h;d<c;d+=h)u+=(o[p]-o[d])*(o[d+1]+o[p+1]),p=d;return u})(r,e,t,i)>0)for(a=e;a<t;a+=i)s=au(a,r[a],r[a+1],s);else for(a=t-i;a>=e;a-=i)s=au(a,r[a],r[a+1],s);return s&&Ws(s,s.next)&&(ua(s),s=s.next),s}function Fn(r,e){if(!r)return r;e||(e=r);let t,i=r;do if(t=!1,i.steiner||!Ws(i,i.next)&&yt(i.prev,i,i.next)!==0)i=i.next;else{if(ua(i),i=e=i.prev,i===i.next)break;t=!0}while(t||i!==e);return e}function ca(r,e,t,i,n,a,s){if(!r)return;!s&&a&&(function(h,u,d,p){let f=h;do f.z===0&&(f.z=tc(f.x,f.y,u,d,p)),f.prevZ=f.prev,f.nextZ=f.next,f=f.next;while(f!==h);f.prevZ.nextZ=null,f.prevZ=null,(function(x){let m,v,g,b,_,w,T,P,D=1;do{for(v=x,x=null,_=null,w=0;v;){for(w++,g=v,T=0,m=0;m<D&&(T++,g=g.nextZ,g);m++);for(P=D;T>0||P>0&&g;)T!==0&&(P===0||!g||v.z<=g.z)?(b=v,v=v.nextZ,T--):(b=g,g=g.nextZ,P--),_?_.nextZ=b:x=b,b.prevZ=_,_=b;v=g}_.nextZ=null,D*=2}while(w>1)})(f)})(r,i,n,a);let o,l,c=r;for(;r.prev!==r.next;)if(o=r.prev,l=r.next,a?Bf(r,i,n,a):Ff(r))e.push(o.i/t|0),e.push(r.i/t|0),e.push(l.i/t|0),ua(r),r=l.next,c=l.next;else if((r=l)===c){s?s===1?ca(r=Gf(Fn(r),e,t),e,t,i,n,a,2):s===2&&Vf(r,e,t,i,n,a):ca(Fn(r),e,t,i,n,a,1);break}}function Ff(r){let e=r.prev,t=r,i=r.next;if(yt(e,t,i)>=0)return!1;let n=e.x,a=t.x,s=i.x,o=e.y,l=t.y,c=i.y,h=n<a?n<s?n:s:a<s?a:s,u=o<l?o<c?o:c:l<c?l:c,d=n>a?n>s?n:s:a>s?a:s,p=o>l?o>c?o:c:l>c?l:c,f=i.next;for(;f!==e;){if(f.x>=h&&f.x<=d&&f.y>=u&&f.y<=p&&sr(n,o,a,l,s,c,f.x,f.y)&&yt(f.prev,f,f.next)>=0)return!1;f=f.next}return!0}function Bf(r,e,t,i){let n=r.prev,a=r,s=r.next;if(yt(n,a,s)>=0)return!1;let o=n.x,l=a.x,c=s.x,h=n.y,u=a.y,d=s.y,p=o<l?o<c?o:c:l<c?l:c,f=h<u?h<d?h:d:u<d?u:d,x=o>l?o>c?o:c:l>c?l:c,m=h>u?h>d?h:d:u>d?u:d,v=tc(p,f,e,t,i),g=tc(x,m,e,t,i),b=r.prevZ,_=r.nextZ;for(;b&&b.z>=v&&_&&_.z<=g;){if(b.x>=p&&b.x<=x&&b.y>=f&&b.y<=m&&b!==n&&b!==s&&sr(o,h,l,u,c,d,b.x,b.y)&&yt(b.prev,b,b.next)>=0||(b=b.prevZ,_.x>=p&&_.x<=x&&_.y>=f&&_.y<=m&&_!==n&&_!==s&&sr(o,h,l,u,c,d,_.x,_.y)&&yt(_.prev,_,_.next)>=0))return!1;_=_.nextZ}for(;b&&b.z>=v;){if(b.x>=p&&b.x<=x&&b.y>=f&&b.y<=m&&b!==n&&b!==s&&sr(o,h,l,u,c,d,b.x,b.y)&&yt(b.prev,b,b.next)>=0)return!1;b=b.prevZ}for(;_&&_.z<=g;){if(_.x>=p&&_.x<=x&&_.y>=f&&_.y<=m&&_!==n&&_!==s&&sr(o,h,l,u,c,d,_.x,_.y)&&yt(_.prev,_,_.next)>=0)return!1;_=_.nextZ}return!0}function Gf(r,e,t){let i=r;do{let n=i.prev,a=i.next.next;!Ws(n,a)&&Uu(n,i,i.next,a)&&ha(n,a)&&ha(a,n)&&(e.push(n.i/t|0),e.push(i.i/t|0),e.push(a.i/t|0),ua(i),ua(i.next),i=r=a),i=i.next}while(i!==r);return Fn(i)}function Vf(r,e,t,i,n,a){let s=r;do{let o=s.next.next;for(;o!==s.prev;){if(s.i!==o.i&&Xf(s,o)){let l=Nu(s,o);return s=Fn(s,s.next),l=Fn(l,l.next),ca(s,e,t,i,n,a,0),void ca(l,e,t,i,n,a,0)}o=o.next}s=s.next}while(s!==r)}function Hf(r,e){return r.x-e.x}function qf(r,e){let t=(function(n,a){let s,o=a,l=-1/0,c=n.x,h=n.y;do{if(h<=o.y&&h>=o.next.y&&o.next.y!==o.y){let m=o.x+(h-o.y)*(o.next.x-o.x)/(o.next.y-o.y);if(m<=c&&m>l&&(l=m,s=o.x<o.next.x?o:o.next,m===c))return s}o=o.next}while(o!==a);if(!s)return null;let u=s,d=s.x,p=s.y,f,x=1/0;o=s;do c>=o.x&&o.x>=d&&c!==o.x&&sr(h<p?c:l,h,d,p,h<p?l:c,h,o.x,o.y)&&(f=Math.abs(h-o.y)/(c-o.x),ha(o,n)&&(f<x||f===x&&(o.x>s.x||o.x===s.x&&Wf(s,o)))&&(s=o,x=f)),o=o.next;while(o!==u);return s})(r,e);if(!t)return e;let i=Nu(t,r);return Fn(i,i.next),Fn(t,t.next)}function Wf(r,e){return yt(r.prev,r,e.prev)<0&&yt(e.next,r,r.next)<0}function tc(r,e,t,i,n){return(r=1431655765&((r=858993459&((r=252645135&((r=16711935&((r=(r-t)*n|0)|r<<8))|r<<4))|r<<2))|r<<1))|(e=1431655765&((e=858993459&((e=252645135&((e=16711935&((e=(e-i)*n|0)|e<<8))|e<<4))|e<<2))|e<<1))<<1}function jf(r){let e=r,t=r;do(e.x<t.x||e.x===t.x&&e.y<t.y)&&(t=e),e=e.next;while(e!==r);return t}function sr(r,e,t,i,n,a,s,o){return(n-s)*(e-o)>=(r-s)*(a-o)&&(r-s)*(i-o)>=(t-s)*(e-o)&&(t-s)*(a-o)>=(n-s)*(i-o)}function Xf(r,e){return r.next.i!==e.i&&r.prev.i!==e.i&&!(function(t,i){let n=t;do{if(n.i!==t.i&&n.next.i!==t.i&&n.i!==i.i&&n.next.i!==i.i&&Uu(n,n.next,t,i))return!0;n=n.next}while(n!==t);return!1})(r,e)&&(ha(r,e)&&ha(e,r)&&(function(t,i){let n=t,a=!1,s=(t.x+i.x)/2,o=(t.y+i.y)/2;do n.y>o!=n.next.y>o&&n.next.y!==n.y&&s<(n.next.x-n.x)*(o-n.y)/(n.next.y-n.y)+n.x&&(a=!a),n=n.next;while(n!==t);return a})(r,e)&&(yt(r.prev,r,e.prev)||yt(r,e.prev,e))||Ws(r,e)&&yt(r.prev,r,r.next)>0&&yt(e.prev,e,e.next)>0)}function yt(r,e,t){return(e.y-r.y)*(t.x-e.x)-(e.x-r.x)*(t.y-e.y)}function Ws(r,e){return r.x===e.x&&r.y===e.y}function Uu(r,e,t,i){let n=as(yt(r,e,t)),a=as(yt(r,e,i)),s=as(yt(t,i,r)),o=as(yt(t,i,e));return n!==a&&s!==o||!(n!==0||!rs(r,t,e))||!(a!==0||!rs(r,i,e))||!(s!==0||!rs(t,r,i))||!(o!==0||!rs(t,e,i))}function rs(r,e,t){return e.x<=Math.max(r.x,t.x)&&e.x>=Math.min(r.x,t.x)&&e.y<=Math.max(r.y,t.y)&&e.y>=Math.min(r.y,t.y)}function as(r){return r>0?1:r<0?-1:0}function ha(r,e){return yt(r.prev,r,r.next)<0?yt(r,e,r.next)>=0&&yt(r,r.prev,e)>=0:yt(r,e,r.prev)<0||yt(r,r.next,e)<0}function Nu(r,e){let t=new ic(r.i,r.x,r.y),i=new ic(e.i,e.x,e.y),n=r.next,a=e.prev;return r.next=e,e.prev=r,t.next=n,n.prev=t,i.next=t,t.prev=i,a.next=i,i.prev=a,i}function au(r,e,t,i){let n=new ic(r,e,t);return i?(n.next=i.next,n.prev=i,i.next.prev=n,i.next=n):(n.prev=n,n.next=n),n}function ua(r){r.next.prev=r.prev,r.prev.next=r.next,r.prevZ&&(r.prevZ.nextZ=r.nextZ),r.nextZ&&(r.nextZ.prevZ=r.prevZ)}function ic(r,e,t){this.i=r,this.x=e,this.y=t,this.prev=null,this.next=null,this.z=0,this.prevZ=null,this.nextZ=null,this.steiner=!1}var pn=class r{static area(e){let t=e.length,i=0;for(let n=t-1,a=0;a<t;n=a++)i+=e[n].x*e[a].y-e[a].x*e[n].y;return .5*i}static isClockWise(e){return r.area(e)<0}static triangulateShape(e,t){let i=[],n=[],a=[];su(e),ou(i,e);let s=e.length;t.forEach(su);for(let l=0;l<t.length;l++)n.push(s),s+=t[l].length,ou(i,t[l]);let o=zf(i,n);for(let l=0;l<o.length;l+=3)a.push(o.slice(l,l+3));return a}};function su(r){let e=r.length;e>2&&r[e-1].equals(r[0])&&r.pop()}function ou(r,e){for(let t=0;t<e.length;t++)r.push(e[t].x),r.push(e[t].y)}var nc=class r extends at{constructor(e=new Us([new le(.5,.5),new le(-.5,.5),new le(-.5,-.5),new le(.5,-.5)]),t={}){super(),this.type="ExtrudeGeometry",this.parameters={shapes:e,options:t},e=Array.isArray(e)?e:[e];let i=this,n=[],a=[];for(let o=0,l=e.length;o<l;o++)s(e[o]);function s(o){let l=[],c=t.curveSegments!==void 0?t.curveSegments:12,h=t.steps!==void 0?t.steps:1,u=t.depth!==void 0?t.depth:1,d=t.bevelEnabled===void 0||t.bevelEnabled,p=t.bevelThickness!==void 0?t.bevelThickness:.2,f=t.bevelSize!==void 0?t.bevelSize:p-.1,x=t.bevelOffset!==void 0?t.bevelOffset:0,m=t.bevelSegments!==void 0?t.bevelSegments:3,v=t.extrudePath,g=t.UVGenerator!==void 0?t.UVGenerator:Kf,b,_,w,T,P,D=!1;v&&(b=v.getSpacedPoints(h),D=!0,d=!1,_=v.computeFrenetFrames(h,!1),w=new E,T=new E,P=new E),d||(m=0,p=0,f=0,x=0);let O=o.extractPoints(c),B=O.shape,V=O.holes;if(!pn.isClockWise(B)){B=B.reverse();for(let L=0,C=V.length;L<C;L++){let U=V[L];pn.isClockWise(U)&&(V[L]=U.reverse())}}let G=pn.triangulateShape(B,V),j=B;for(let L=0,C=V.length;L<C;L++){let U=V[L];B=B.concat(U)}function q(L,C,U){return C||console.error("THREE.ExtrudeGeometry: vec does not exist"),L.clone().addScaledVector(C,U)}let te=B.length,ie=G.length;function ue(L,C,U){let M,R,z,$=L.x-C.x,F=L.y-C.y,Q=U.x-L.x,K=U.y-L.y,se=$*$+F*F,Me=$*K-F*Q;if(Math.abs(Me)>Number.EPSILON){let Se=Math.sqrt(se),Ae=Math.sqrt(Q*Q+K*K),De=C.x-F/Se,qe=C.y+$/Se,Be=((U.x-K/Ae-De)*K-(U.y+Q/Ae-qe)*Q)/($*K-F*Q);M=De+$*Be-L.x,R=qe+F*Be-L.y;let _e=M*M+R*R;if(_e<=2)return new le(M,R);z=Math.sqrt(_e/2)}else{let Se=!1;$>Number.EPSILON?Q>Number.EPSILON&&(Se=!0):$<-Number.EPSILON?Q<-Number.EPSILON&&(Se=!0):Math.sign(F)===Math.sign(K)&&(Se=!0),Se?(M=-F,R=$,z=Math.sqrt(se)):(M=$,R=F,z=Math.sqrt(se/2))}return new le(M/z,R/z)}let oe=[];for(let L=0,C=j.length,U=C-1,M=L+1;L<C;L++,U++,M++)U===C&&(U=0),M===C&&(M=0),oe[L]=ue(j[L],j[U],j[M]);let ne=[],Pe,ee=oe.concat();for(let L=0,C=V.length;L<C;L++){let U=V[L];Pe=[];for(let M=0,R=U.length,z=R-1,$=M+1;M<R;M++,z++,$++)z===R&&(z=0),$===R&&($=0),Pe[M]=ue(U[M],U[z],U[$]);ne.push(Pe),ee=ee.concat(Pe)}for(let L=0;L<m;L++){let C=L/m,U=p*Math.cos(C*Math.PI/2),M=f*Math.sin(C*Math.PI/2)+x;for(let R=0,z=j.length;R<z;R++){let $=q(j[R],oe[R],M);ce($.x,$.y,-U)}for(let R=0,z=V.length;R<z;R++){let $=V[R];Pe=ne[R];for(let F=0,Q=$.length;F<Q;F++){let K=q($[F],Pe[F],M);ce(K.x,K.y,-U)}}}let pe=f+x;for(let L=0;L<te;L++){let C=d?q(B[L],ee[L],pe):B[L];D?(T.copy(_.normals[0]).multiplyScalar(C.x),w.copy(_.binormals[0]).multiplyScalar(C.y),P.copy(b[0]).add(T).add(w),ce(P.x,P.y,P.z)):ce(C.x,C.y,0)}for(let L=1;L<=h;L++)for(let C=0;C<te;C++){let U=d?q(B[C],ee[C],pe):B[C];D?(T.copy(_.normals[L]).multiplyScalar(U.x),w.copy(_.binormals[L]).multiplyScalar(U.y),P.copy(b[L]).add(T).add(w),ce(P.x,P.y,P.z)):ce(U.x,U.y,u/h*L)}for(let L=m-1;L>=0;L--){let C=L/m,U=p*Math.cos(C*Math.PI/2),M=f*Math.sin(C*Math.PI/2)+x;for(let R=0,z=j.length;R<z;R++){let $=q(j[R],oe[R],M);ce($.x,$.y,u+U)}for(let R=0,z=V.length;R<z;R++){let $=V[R];Pe=ne[R];for(let F=0,Q=$.length;F<Q;F++){let K=q($[F],Pe[F],M);D?ce(K.x,K.y+b[h-1].y,b[h-1].x+U):ce(K.x,K.y,u+U)}}}function Te(L,C){let U=L.length;for(;--U>=0;){let M=U,R=U-1;R<0&&(R=L.length-1);for(let z=0,$=h+2*m;z<$;z++){let F=te*z,Q=te*(z+1);S(C+M+F,C+R+F,C+R+Q,C+M+Q)}}}function ce(L,C,U){l.push(L),l.push(C),l.push(U)}function de(L,C,U){y(L),y(C),y(U);let M=n.length/3,R=g.generateTopUV(i,n,M-3,M-2,M-1);I(R[0]),I(R[1]),I(R[2])}function S(L,C,U,M){y(L),y(C),y(M),y(C),y(U),y(M);let R=n.length/3,z=g.generateSideWallUV(i,n,R-6,R-3,R-2,R-1);I(z[0]),I(z[1]),I(z[3]),I(z[1]),I(z[2]),I(z[3])}function y(L){n.push(l[3*L+0]),n.push(l[3*L+1]),n.push(l[3*L+2])}function I(L){a.push(L.x),a.push(L.y)}(function(){let L=n.length/3;if(d){let C=0,U=te*C;for(let M=0;M<ie;M++){let R=G[M];de(R[2]+U,R[1]+U,R[0]+U)}C=h+2*m,U=te*C;for(let M=0;M<ie;M++){let R=G[M];de(R[0]+U,R[1]+U,R[2]+U)}}else{for(let C=0;C<ie;C++){let U=G[C];de(U[2],U[1],U[0])}for(let C=0;C<ie;C++){let U=G[C];de(U[0]+te*h,U[1]+te*h,U[2]+te*h)}}i.addGroup(L,n.length/3-L,0)})(),(function(){let L=n.length/3,C=0;Te(j,C),C+=j.length;for(let U=0,M=V.length;U<M;U++){let R=V[U];Te(R,C),C+=R.length}i.addGroup(L,n.length/3-L,1)})()}this.setAttribute("position",new Ie(n,3)),this.setAttribute("uv",new Ie(a,2)),this.computeVertexNormals()}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}toJSON(){let e=super.toJSON();return(function(t,i,n){if(n.shapes=[],Array.isArray(t))for(let a=0,s=t.length;a<s;a++){let o=t[a];n.shapes.push(o.uuid)}else n.shapes.push(t.uuid);return n.options=Object.assign({},i),i.extrudePath!==void 0&&(n.options.extrudePath=i.extrudePath.toJSON()),n})(this.parameters.shapes,this.parameters.options,e)}static fromJSON(e,t){let i=[];for(let a=0,s=e.shapes.length;a<s;a++){let o=t[e.shapes[a]];i.push(o)}let n=e.options.extrudePath;return n!==void 0&&(e.options.extrudePath=new Ds[n.type]().fromJSON(n)),new r(i,e.options)}},Kf={generateTopUV:function(r,e,t,i,n){let a=e[3*t],s=e[3*t+1],o=e[3*i],l=e[3*i+1],c=e[3*n],h=e[3*n+1];return[new le(a,s),new le(o,l),new le(c,h)]},generateSideWallUV:function(r,e,t,i,n,a){let s=e[3*t],o=e[3*t+1],l=e[3*t+2],c=e[3*i],h=e[3*i+1],u=e[3*i+2],d=e[3*n],p=e[3*n+1],f=e[3*n+2],x=e[3*a],m=e[3*a+1],v=e[3*a+2];return Math.abs(o-h)<Math.abs(s-c)?[new le(s,1-l),new le(c,1-u),new le(d,1-f),new le(x,1-v)]:[new le(o,1-l),new le(h,1-u),new le(p,1-f),new le(m,1-v)]}},da=class r extends zn{constructor(e=1,t=0){let i=(1+Math.sqrt(5))/2;super([-1,i,0,1,i,0,-1,-i,0,1,-i,0,0,-1,i,0,1,i,0,-1,-i,0,1,-i,i,0,-1,i,0,1,-i,0,-1,-i,0,1],[0,11,5,0,5,1,0,1,7,0,7,10,0,10,11,1,5,9,5,11,4,11,10,2,10,7,6,7,1,8,3,9,4,3,4,2,3,2,6,3,6,8,3,8,9,4,9,5,2,4,11,6,2,10,8,6,7,9,8,1],e,t),this.type="IcosahedronGeometry",this.parameters={radius:e,detail:t}}static fromJSON(e){return new r(e.radius,e.detail)}},rc=class r extends zn{constructor(e=1,t=0){super([1,0,0,-1,0,0,0,1,0,0,-1,0,0,0,1,0,0,-1],[0,2,4,0,4,3,0,3,5,0,5,2,1,2,5,1,5,3,1,3,4,1,4,2],e,t),this.type="OctahedronGeometry",this.parameters={radius:e,detail:t}}static fromJSON(e){return new r(e.radius,e.detail)}},Bn=class r extends at{constructor(e=.5,t=1,i=32,n=1,a=0,s=2*Math.PI){super(),this.type="RingGeometry",this.parameters={innerRadius:e,outerRadius:t,thetaSegments:i,phiSegments:n,thetaStart:a,thetaLength:s},i=Math.max(3,i);let o=[],l=[],c=[],h=[],u=e,d=(t-e)/(n=Math.max(1,n)),p=new E,f=new le;for(let x=0;x<=n;x++){for(let m=0;m<=i;m++){let v=a+m/i*s;p.x=u*Math.cos(v),p.y=u*Math.sin(v),l.push(p.x,p.y,p.z),c.push(0,0,1),f.x=(p.x/t+1)/2,f.y=(p.y/t+1)/2,h.push(f.x,f.y)}u+=d}for(let x=0;x<n;x++){let m=x*(i+1);for(let v=0;v<i;v++){let g=v+m,b=g,_=g+i+1,w=g+i+2,T=g+1;o.push(b,_,T),o.push(_,w,T)}}this.setIndex(o),this.setAttribute("position",new Ie(l,3)),this.setAttribute("normal",new Ie(c,3)),this.setAttribute("uv",new Ie(h,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new r(e.innerRadius,e.outerRadius,e.thetaSegments,e.phiSegments,e.thetaStart,e.thetaLength)}},ac=class r extends at{constructor(e=new Us([new le(0,.5),new le(-.5,-.5),new le(.5,-.5)]),t=12){super(),this.type="ShapeGeometry",this.parameters={shapes:e,curveSegments:t};let i=[],n=[],a=[],s=[],o=0,l=0;if(Array.isArray(e)===!1)c(e);else for(let h=0;h<e.length;h++)c(e[h]),this.addGroup(o,l,h),o+=l,l=0;function c(h){let u=n.length/3,d=h.extractPoints(t),p=d.shape,f=d.holes;pn.isClockWise(p)===!1&&(p=p.reverse());for(let m=0,v=f.length;m<v;m++){let g=f[m];pn.isClockWise(g)===!0&&(f[m]=g.reverse())}let x=pn.triangulateShape(p,f);for(let m=0,v=f.length;m<v;m++){let g=f[m];p=p.concat(g)}for(let m=0,v=p.length;m<v;m++){let g=p[m];n.push(g.x,g.y,0),a.push(0,0,1),s.push(g.x,g.y)}for(let m=0,v=x.length;m<v;m++){let g=x[m],b=g[0]+u,_=g[1]+u,w=g[2]+u;i.push(b,_,w),l+=3}}this.setIndex(i),this.setAttribute("position",new Ie(n,3)),this.setAttribute("normal",new Ie(a,3)),this.setAttribute("uv",new Ie(s,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}toJSON(){let e=super.toJSON();return(function(t,i){if(i.shapes=[],Array.isArray(t))for(let n=0,a=t.length;n<a;n++){let s=t[n];i.shapes.push(s.uuid)}else i.shapes.push(t.uuid);return i})(this.parameters.shapes,e)}static fromJSON(e,t){let i=[];for(let n=0,a=e.shapes.length;n<a;n++){let s=t[e.shapes[n]];i.push(s)}return new r(i,e.curveSegments)}},bn=class r extends at{constructor(e=1,t=32,i=16,n=0,a=2*Math.PI,s=0,o=Math.PI){super(),this.type="SphereGeometry",this.parameters={radius:e,widthSegments:t,heightSegments:i,phiStart:n,phiLength:a,thetaStart:s,thetaLength:o},t=Math.max(3,Math.floor(t)),i=Math.max(2,Math.floor(i));let l=Math.min(s+o,Math.PI),c=0,h=[],u=new E,d=new E,p=[],f=[],x=[],m=[];for(let v=0;v<=i;v++){let g=[],b=v/i,_=0;v===0&&s===0?_=.5/t:v===i&&l===Math.PI&&(_=-.5/t);for(let w=0;w<=t;w++){let T=w/t;u.x=-e*Math.cos(n+T*a)*Math.sin(s+b*o),u.y=e*Math.cos(s+b*o),u.z=e*Math.sin(n+T*a)*Math.sin(s+b*o),f.push(u.x,u.y,u.z),d.copy(u).normalize(),x.push(d.x,d.y,d.z),m.push(T+_,1-b),g.push(c++)}h.push(g)}for(let v=0;v<i;v++)for(let g=0;g<t;g++){let b=h[v][g+1],_=h[v][g],w=h[v+1][g],T=h[v+1][g+1];(v!==0||s>0)&&p.push(b,_,T),(v!==i-1||l<Math.PI)&&p.push(_,w,T)}this.setIndex(p),this.setAttribute("position",new Ie(f,3)),this.setAttribute("normal",new Ie(x,3)),this.setAttribute("uv",new Ie(m,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new r(e.radius,e.widthSegments,e.heightSegments,e.phiStart,e.phiLength,e.thetaStart,e.thetaLength)}},sc=class r extends zn{constructor(e=1,t=0){super([1,1,1,-1,-1,1,-1,1,-1,1,-1,-1],[2,1,0,0,3,2,1,3,0,2,3,1],e,t),this.type="TetrahedronGeometry",this.parameters={radius:e,detail:t}}static fromJSON(e){return new r(e.radius,e.detail)}},oc=class r extends at{constructor(e=1,t=.4,i=12,n=48,a=2*Math.PI){super(),this.type="TorusGeometry",this.parameters={radius:e,tube:t,radialSegments:i,tubularSegments:n,arc:a},i=Math.floor(i),n=Math.floor(n);let s=[],o=[],l=[],c=[],h=new E,u=new E,d=new E;for(let p=0;p<=i;p++)for(let f=0;f<=n;f++){let x=f/n*a,m=p/i*Math.PI*2;u.x=(e+t*Math.cos(m))*Math.cos(x),u.y=(e+t*Math.cos(m))*Math.sin(x),u.z=t*Math.sin(m),o.push(u.x,u.y,u.z),h.x=e*Math.cos(x),h.y=e*Math.sin(x),d.subVectors(u,h).normalize(),l.push(d.x,d.y,d.z),c.push(f/n),c.push(p/i)}for(let p=1;p<=i;p++)for(let f=1;f<=n;f++){let x=(n+1)*p+f-1,m=(n+1)*(p-1)+f-1,v=(n+1)*(p-1)+f,g=(n+1)*p+f;s.push(x,m,g),s.push(m,v,g)}this.setIndex(s),this.setAttribute("position",new Ie(o,3)),this.setAttribute("normal",new Ie(l,3)),this.setAttribute("uv",new Ie(c,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new r(e.radius,e.tube,e.radialSegments,e.tubularSegments,e.arc)}},lc=class r extends at{constructor(e=1,t=.4,i=64,n=8,a=2,s=3){super(),this.type="TorusKnotGeometry",this.parameters={radius:e,tube:t,tubularSegments:i,radialSegments:n,p:a,q:s},i=Math.floor(i),n=Math.floor(n);let o=[],l=[],c=[],h=[],u=new E,d=new E,p=new E,f=new E,x=new E,m=new E,v=new E;for(let b=0;b<=i;++b){let _=b/i*a*Math.PI*2;g(_,a,s,e,p),g(_+.01,a,s,e,f),m.subVectors(f,p),v.addVectors(f,p),x.crossVectors(m,v),v.crossVectors(x,m),x.normalize(),v.normalize();for(let w=0;w<=n;++w){let T=w/n*Math.PI*2,P=-t*Math.cos(T),D=t*Math.sin(T);u.x=p.x+(P*v.x+D*x.x),u.y=p.y+(P*v.y+D*x.y),u.z=p.z+(P*v.z+D*x.z),l.push(u.x,u.y,u.z),d.subVectors(u,p).normalize(),c.push(d.x,d.y,d.z),h.push(b/i),h.push(w/n)}}for(let b=1;b<=i;b++)for(let _=1;_<=n;_++){let w=(n+1)*(b-1)+(_-1),T=(n+1)*b+(_-1),P=(n+1)*b+_,D=(n+1)*(b-1)+_;o.push(w,T,D),o.push(T,P,D)}function g(b,_,w,T,P){let D=Math.cos(b),O=Math.sin(b),B=w/_*b,V=Math.cos(B);P.x=T*(2+V)*.5*D,P.y=T*(2+V)*O*.5,P.z=T*Math.sin(B)*.5}this.setIndex(o),this.setAttribute("position",new Ie(l,3)),this.setAttribute("normal",new Ie(c,3)),this.setAttribute("uv",new Ie(h,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new r(e.radius,e.tube,e.tubularSegments,e.radialSegments,e.p,e.q)}},cc=class r extends at{constructor(e=new Ls(new E(-1,-1,0),new E(-1,1,0),new E(1,1,0)),t=64,i=1,n=8,a=!1){super(),this.type="TubeGeometry",this.parameters={path:e,tubularSegments:t,radius:i,radialSegments:n,closed:a};let s=e.computeFrenetFrames(t,a);this.tangents=s.tangents,this.normals=s.normals,this.binormals=s.binormals;let o=new E,l=new E,c=new le,h=new E,u=[],d=[],p=[],f=[];function x(m){h=e.getPointAt(m/t,h);let v=s.normals[m],g=s.binormals[m];for(let b=0;b<=n;b++){let _=b/n*Math.PI*2,w=Math.sin(_),T=-Math.cos(_);l.x=T*v.x+w*g.x,l.y=T*v.y+w*g.y,l.z=T*v.z+w*g.z,l.normalize(),d.push(l.x,l.y,l.z),o.x=h.x+i*l.x,o.y=h.y+i*l.y,o.z=h.z+i*l.z,u.push(o.x,o.y,o.z)}}(function(){for(let m=0;m<t;m++)x(m);x(a===!1?t:0),(function(){for(let m=0;m<=t;m++)for(let v=0;v<=n;v++)c.x=m/t,c.y=v/n,p.push(c.x,c.y)})(),(function(){for(let m=1;m<=t;m++)for(let v=1;v<=n;v++){let g=(n+1)*(m-1)+(v-1),b=(n+1)*m+(v-1),_=(n+1)*m+v,w=(n+1)*(m-1)+v;f.push(g,b,w),f.push(b,_,w)}})()})(),this.setIndex(f),this.setAttribute("position",new Ie(u,3)),this.setAttribute("normal",new Ie(d,3)),this.setAttribute("uv",new Ie(p,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}toJSON(){let e=super.toJSON();return e.path=this.parameters.path.toJSON(),e}static fromJSON(e){return new r(new Ds[e.path.type]().fromJSON(e.path),e.tubularSegments,e.radius,e.radialSegments,e.closed)}},hc=class extends at{constructor(e=null){if(super(),this.type="WireframeGeometry",this.parameters={geometry:e},e!==null){let t=[],i=new Set,n=new E,a=new E;if(e.index!==null){let s=e.attributes.position,o=e.index,l=e.groups;l.length===0&&(l=[{start:0,count:o.count,materialIndex:0}]);for(let c=0,h=l.length;c<h;++c){let u=l[c],d=u.start;for(let p=d,f=d+u.count;p<f;p+=3)for(let x=0;x<3;x++){let m=o.getX(p+x),v=o.getX(p+(x+1)%3);n.fromBufferAttribute(s,m),a.fromBufferAttribute(s,v),lu(n,a,i)===!0&&(t.push(n.x,n.y,n.z),t.push(a.x,a.y,a.z))}}}else{let s=e.attributes.position;for(let o=0,l=s.count/3;o<l;o++)for(let c=0;c<3;c++){let h=3*o+c,u=3*o+(c+1)%3;n.fromBufferAttribute(s,h),a.fromBufferAttribute(s,u),lu(n,a,i)===!0&&(t.push(n.x,n.y,n.z),t.push(a.x,a.y,a.z))}}this.setAttribute("position",new Ie(t,3))}}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}};function lu(r,e,t){let i=`${r.x},${r.y},${r.z}-${e.x},${e.y},${e.z}`,n=`${e.x},${e.y},${e.z}-${r.x},${r.y},${r.z}`;return t.has(i)!==!0&&t.has(n)!==!0&&(t.add(i),t.add(n),!0)}var cg=Object.freeze({__proto__:null,BoxGeometry:Rt,CapsuleGeometry:Zl,CircleGeometry:vn,ConeGeometry:$l,CylinderGeometry:Qi,DodecahedronGeometry:Ql,EdgesGeometry:ec,ExtrudeGeometry:nc,IcosahedronGeometry:da,LatheGeometry:ks,OctahedronGeometry:rc,PlaneGeometry:Ct,PolyhedronGeometry:zn,RingGeometry:Bn,ShapeGeometry:ac,SphereGeometry:bn,TetrahedronGeometry:sc,TorusGeometry:oc,TorusKnotGeometry:lc,TubeGeometry:cc,WireframeGeometry:hc});var pt=class extends zi{static get type(){return"MeshStandardMaterial"}constructor(e){super(),this.isMeshStandardMaterial=!0,this.defines={STANDARD:""},this.color=new me(16777215),this.roughness=1,this.metalness=0,this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.emissive=new me(0),this.emissiveIntensity=1,this.emissiveMap=null,this.bumpMap=null,this.bumpScale=1,this.normalMap=null,this.normalMapType=0,this.normalScale=new le(1,1),this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.roughnessMap=null,this.metalnessMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new ci,this.envMapIntensity=1,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.flatShading=!1,this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.defines={STANDARD:""},this.color.copy(e.color),this.roughness=e.roughness,this.metalness=e.metalness,this.map=e.map,this.lightMap=e.lightMap,this.lightMapIntensity=e.lightMapIntensity,this.aoMap=e.aoMap,this.aoMapIntensity=e.aoMapIntensity,this.emissive.copy(e.emissive),this.emissiveMap=e.emissiveMap,this.emissiveIntensity=e.emissiveIntensity,this.bumpMap=e.bumpMap,this.bumpScale=e.bumpScale,this.normalMap=e.normalMap,this.normalMapType=e.normalMapType,this.normalScale.copy(e.normalScale),this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this.roughnessMap=e.roughnessMap,this.metalnessMap=e.metalnessMap,this.alphaMap=e.alphaMap,this.envMap=e.envMap,this.envMapRotation.copy(e.envMapRotation),this.envMapIntensity=e.envMapIntensity,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.wireframeLinecap=e.wireframeLinecap,this.wireframeLinejoin=e.wireframeLinejoin,this.flatShading=e.flatShading,this.fog=e.fog,this}},pa=class extends pt{static get type(){return"MeshPhysicalMaterial"}constructor(e){super(),this.isMeshPhysicalMaterial=!0,this.defines={STANDARD:"",PHYSICAL:""},this.anisotropyRotation=0,this.anisotropyMap=null,this.clearcoatMap=null,this.clearcoatRoughness=0,this.clearcoatRoughnessMap=null,this.clearcoatNormalScale=new le(1,1),this.clearcoatNormalMap=null,this.ior=1.5,Object.defineProperty(this,"reflectivity",{get:function(){return Ut(2.5*(this.ior-1)/(this.ior+1),0,1)},set:function(t){this.ior=(1+.4*t)/(1-.4*t)}}),this.iridescenceMap=null,this.iridescenceIOR=1.3,this.iridescenceThicknessRange=[100,400],this.iridescenceThicknessMap=null,this.sheenColor=new me(0),this.sheenColorMap=null,this.sheenRoughness=1,this.sheenRoughnessMap=null,this.transmissionMap=null,this.thickness=0,this.thicknessMap=null,this.attenuationDistance=1/0,this.attenuationColor=new me(1,1,1),this.specularIntensity=1,this.specularIntensityMap=null,this.specularColor=new me(1,1,1),this.specularColorMap=null,this._anisotropy=0,this._clearcoat=0,this._dispersion=0,this._iridescence=0,this._sheen=0,this._transmission=0,this.setValues(e)}get anisotropy(){return this._anisotropy}set anisotropy(e){this._anisotropy>0!=e>0&&this.version++,this._anisotropy=e}get clearcoat(){return this._clearcoat}set clearcoat(e){this._clearcoat>0!=e>0&&this.version++,this._clearcoat=e}get iridescence(){return this._iridescence}set iridescence(e){this._iridescence>0!=e>0&&this.version++,this._iridescence=e}get dispersion(){return this._dispersion}set dispersion(e){this._dispersion>0!=e>0&&this.version++,this._dispersion=e}get sheen(){return this._sheen}set sheen(e){this._sheen>0!=e>0&&this.version++,this._sheen=e}get transmission(){return this._transmission}set transmission(e){this._transmission>0!=e>0&&this.version++,this._transmission=e}copy(e){return super.copy(e),this.defines={STANDARD:"",PHYSICAL:""},this.anisotropy=e.anisotropy,this.anisotropyRotation=e.anisotropyRotation,this.anisotropyMap=e.anisotropyMap,this.clearcoat=e.clearcoat,this.clearcoatMap=e.clearcoatMap,this.clearcoatRoughness=e.clearcoatRoughness,this.clearcoatRoughnessMap=e.clearcoatRoughnessMap,this.clearcoatNormalMap=e.clearcoatNormalMap,this.clearcoatNormalScale.copy(e.clearcoatNormalScale),this.dispersion=e.dispersion,this.ior=e.ior,this.iridescence=e.iridescence,this.iridescenceMap=e.iridescenceMap,this.iridescenceIOR=e.iridescenceIOR,this.iridescenceThicknessRange=[...e.iridescenceThicknessRange],this.iridescenceThicknessMap=e.iridescenceThicknessMap,this.sheen=e.sheen,this.sheenColor.copy(e.sheenColor),this.sheenColorMap=e.sheenColorMap,this.sheenRoughness=e.sheenRoughness,this.sheenRoughnessMap=e.sheenRoughnessMap,this.transmission=e.transmission,this.transmissionMap=e.transmissionMap,this.thickness=e.thickness,this.thicknessMap=e.thicknessMap,this.attenuationDistance=e.attenuationDistance,this.attenuationColor.copy(e.attenuationColor),this.specularIntensity=e.specularIntensity,this.specularIntensityMap=e.specularIntensityMap,this.specularColor.copy(e.specularColor),this.specularColorMap=e.specularColorMap,this}};var fa=class extends zi{static get type(){return"MeshLambertMaterial"}constructor(e){super(),this.isMeshLambertMaterial=!0,this.color=new me(16777215),this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.emissive=new me(0),this.emissiveIntensity=1,this.emissiveMap=null,this.bumpMap=null,this.bumpScale=1,this.normalMap=null,this.normalMapType=0,this.normalScale=new le(1,1),this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.specularMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new ci,this.combine=0,this.reflectivity=1,this.refractionRatio=.98,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.flatShading=!1,this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.lightMap=e.lightMap,this.lightMapIntensity=e.lightMapIntensity,this.aoMap=e.aoMap,this.aoMapIntensity=e.aoMapIntensity,this.emissive.copy(e.emissive),this.emissiveMap=e.emissiveMap,this.emissiveIntensity=e.emissiveIntensity,this.bumpMap=e.bumpMap,this.bumpScale=e.bumpScale,this.normalMap=e.normalMap,this.normalMapType=e.normalMapType,this.normalScale.copy(e.normalScale),this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this.specularMap=e.specularMap,this.alphaMap=e.alphaMap,this.envMap=e.envMap,this.envMapRotation.copy(e.envMapRotation),this.combine=e.combine,this.reflectivity=e.reflectivity,this.refractionRatio=e.refractionRatio,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.wireframeLinecap=e.wireframeLinecap,this.wireframeLinejoin=e.wireframeLinejoin,this.flatShading=e.flatShading,this.fog=e.fog,this}};function ss(r,e,t){return!r||!t&&r.constructor===e?r:typeof e.BYTES_PER_ELEMENT=="number"?new e(r):Array.prototype.slice.call(r)}function Yf(r){return ArrayBuffer.isView(r)&&!(r instanceof DataView)}var _r=class{constructor(e,t,i,n){this.parameterPositions=e,this._cachedIndex=0,this.resultBuffer=n!==void 0?n:new t.constructor(i),this.sampleValues=t,this.valueSize=i,this.settings=null,this.DefaultSettings_={}}evaluate(e){let t=this.parameterPositions,i=this._cachedIndex,n=t[i],a=t[i-1];t:{e:{let s;i:{n:if(!(e<n)){for(let o=i+2;;){if(n===void 0){if(e<a)break n;return i=t.length,this._cachedIndex=i,this.copySampleValue_(i-1)}if(i===o)break;if(a=n,n=t[++i],e<n)break e}s=t.length;break i}if(e>=a)break t;{let o=t[1];e<o&&(i=2,a=o);for(let l=i-2;;){if(a===void 0)return this._cachedIndex=0,this.copySampleValue_(0);if(i===l)break;if(n=a,a=t[--i-1],e>=a)break e}s=i,i=0}}for(;i<s;){let o=i+s>>>1;e<t[o]?s=o:i=o+1}if(n=t[i],a=t[i-1],a===void 0)return this._cachedIndex=0,this.copySampleValue_(0);if(n===void 0)return i=t.length,this._cachedIndex=i,this.copySampleValue_(i-1)}this._cachedIndex=i,this.intervalChanged_(i,a,n)}return this.interpolate_(i,a,e,n)}getSettings_(){return this.settings||this.DefaultSettings_}copySampleValue_(e){let t=this.resultBuffer,i=this.sampleValues,n=this.valueSize,a=e*n;for(let s=0;s!==n;++s)t[s]=i[a+s];return t}interpolate_(){throw new Error("call to abstract method")}intervalChanged_(){}},uc=class extends _r{constructor(e,t,i,n){super(e,t,i,n),this._weightPrev=-0,this._offsetPrev=-0,this._weightNext=-0,this._offsetNext=-0,this.DefaultSettings_={endingStart:eh,endingEnd:eh}}intervalChanged_(e,t,i){let n=this.parameterPositions,a=e-2,s=e+1,o=n[a],l=n[s];if(o===void 0)switch(this.getSettings_().endingStart){case th:a=e,o=2*t-i;break;case ih:a=n.length-2,o=t+n[a]-n[a+1];break;default:a=e,o=i}if(l===void 0)switch(this.getSettings_().endingEnd){case th:s=e,l=2*i-t;break;case ih:s=1,l=i+n[1]-n[0];break;default:s=e-1,l=t}let c=.5*(i-t),h=this.valueSize;this._weightPrev=c/(t-o),this._weightNext=c/(l-i),this._offsetPrev=a*h,this._offsetNext=s*h}interpolate_(e,t,i,n){let a=this.resultBuffer,s=this.sampleValues,o=this.valueSize,l=e*o,c=l-o,h=this._offsetPrev,u=this._offsetNext,d=this._weightPrev,p=this._weightNext,f=(i-t)/(n-t),x=f*f,m=x*f,v=-d*m+2*d*x-d*f,g=(1+d)*m+(-1.5-2*d)*x+(-.5+d)*f+1,b=(-1-p)*m+(1.5+p)*x+.5*f,_=p*m-p*x;for(let w=0;w!==o;++w)a[w]=v*s[h+w]+g*s[c+w]+b*s[l+w]+_*s[u+w];return a}},dc=class extends _r{constructor(e,t,i,n){super(e,t,i,n)}interpolate_(e,t,i,n){let a=this.resultBuffer,s=this.sampleValues,o=this.valueSize,l=e*o,c=l-o,h=(i-t)/(n-t),u=1-h;for(let d=0;d!==o;++d)a[d]=s[c+d]*u+s[l+d]*h;return a}},pc=class extends _r{constructor(e,t,i,n){super(e,t,i,n)}interpolate_(e){return this.copySampleValue_(e-1)}},Ei=class{constructor(e,t,i,n){if(e===void 0)throw new Error("THREE.KeyframeTrack: track name is undefined");if(t===void 0||t.length===0)throw new Error("THREE.KeyframeTrack: no keyframes in track named "+e);this.name=e,this.times=ss(t,this.TimeBufferType),this.values=ss(i,this.ValueBufferType),this.setInterpolation(n||this.DefaultInterpolation)}static toJSON(e){let t=e.constructor,i;if(t.toJSON!==this.toJSON)i=t.toJSON(e);else{i={name:e.name,times:ss(e.times,Array),values:ss(e.values,Array)};let n=e.getInterpolation();n!==e.DefaultInterpolation&&(i.interpolation=n)}return i.type=e.ValueTypeName,i}InterpolantFactoryMethodDiscrete(e){return new pc(this.times,this.values,this.getValueSize(),e)}InterpolantFactoryMethodLinear(e){return new dc(this.times,this.values,this.getValueSize(),e)}InterpolantFactoryMethodSmooth(e){return new uc(this.times,this.values,this.getValueSize(),e)}setInterpolation(e){let t;switch(e){case ds:t=this.InterpolantFactoryMethodDiscrete;break;case Sl:t=this.InterpolantFactoryMethodLinear;break;case ho:t=this.InterpolantFactoryMethodSmooth}if(t===void 0){let i="unsupported interpolation for "+this.ValueTypeName+" keyframe track named "+this.name;if(this.createInterpolant===void 0){if(e===this.DefaultInterpolation)throw new Error(i);this.setInterpolation(this.DefaultInterpolation)}return console.warn("THREE.KeyframeTrack:",i),this}return this.createInterpolant=t,this}getInterpolation(){switch(this.createInterpolant){case this.InterpolantFactoryMethodDiscrete:return ds;case this.InterpolantFactoryMethodLinear:return Sl;case this.InterpolantFactoryMethodSmooth:return ho}}getValueSize(){return this.values.length/this.times.length}shift(e){if(e!==0){let t=this.times;for(let i=0,n=t.length;i!==n;++i)t[i]+=e}return this}scale(e){if(e!==1){let t=this.times;for(let i=0,n=t.length;i!==n;++i)t[i]*=e}return this}trim(e,t){let i=this.times,n=i.length,a=0,s=n-1;for(;a!==n&&i[a]<e;)++a;for(;s!==-1&&i[s]>t;)--s;if(++s,a!==0||s!==n){a>=s&&(s=Math.max(s,1),a=s-1);let o=this.getValueSize();this.times=i.slice(a,s),this.values=this.values.slice(a*o,s*o)}return this}validate(){let e=!0,t=this.getValueSize();t-Math.floor(t)!=0&&(console.error("THREE.KeyframeTrack: Invalid value size in track.",this),e=!1);let i=this.times,n=this.values,a=i.length;a===0&&(console.error("THREE.KeyframeTrack: Track is empty.",this),e=!1);let s=null;for(let o=0;o!==a;o++){let l=i[o];if(typeof l=="number"&&isNaN(l)){console.error("THREE.KeyframeTrack: Time is not a valid number.",this,o,l),e=!1;break}if(s!==null&&s>l){console.error("THREE.KeyframeTrack: Out of order keys.",this,o,l,s),e=!1;break}s=l}if(n!==void 0&&Yf(n))for(let o=0,l=n.length;o!==l;++o){let c=n[o];if(isNaN(c)){console.error("THREE.KeyframeTrack: Value is not a valid number.",this,o,c),e=!1;break}}return e}optimize(){let e=this.times.slice(),t=this.values.slice(),i=this.getValueSize(),n=this.getInterpolation()===ho,a=e.length-1,s=1;for(let o=1;o<a;++o){let l=!1,c=e[o];if(c!==e[o+1]&&(o!==1||c!==e[0]))if(n)l=!0;else{let h=o*i,u=h-i,d=h+i;for(let p=0;p!==i;++p){let f=t[h+p];if(f!==t[u+p]||f!==t[d+p]){l=!0;break}}}if(l){if(o!==s){e[s]=e[o];let h=o*i,u=s*i;for(let d=0;d!==i;++d)t[u+d]=t[h+d]}++s}}if(a>0){e[s]=e[a];for(let o=a*i,l=s*i,c=0;c!==i;++c)t[l+c]=t[o+c];++s}return s!==e.length?(this.times=e.slice(0,s),this.values=t.slice(0,s*i)):(this.times=e,this.values=t),this}clone(){let e=this.times.slice(),t=this.values.slice(),i=new this.constructor(this.name,e,t);return i.createInterpolant=this.createInterpolant,i}};Ei.prototype.TimeBufferType=Float32Array,Ei.prototype.ValueBufferType=Float32Array,Ei.prototype.DefaultInterpolation=Sl;var In=class extends Ei{constructor(e,t,i){super(e,t,i)}};In.prototype.ValueTypeName="bool",In.prototype.ValueBufferType=Array,In.prototype.DefaultInterpolation=ds,In.prototype.InterpolantFactoryMethodLinear=void 0,In.prototype.InterpolantFactoryMethodSmooth=void 0;var fc=class extends Ei{};fc.prototype.ValueTypeName="color";var mc=class extends Ei{};mc.prototype.ValueTypeName="number";var gc=class extends _r{constructor(e,t,i,n){super(e,t,i,n)}interpolate_(e,t,i,n){let a=this.resultBuffer,s=this.sampleValues,o=this.valueSize,l=(i-t)/(n-t),c=e*o;for(let h=c+o;c!==h;c+=4)oi.slerpFlat(a,0,s,c-o,s,c,l);return a}},Ns=class extends Ei{InterpolantFactoryMethodLinear(e){return new gc(this.times,this.values,this.getValueSize(),e)}};Ns.prototype.ValueTypeName="quaternion",Ns.prototype.InterpolantFactoryMethodSmooth=void 0;var Dn=class extends Ei{constructor(e,t,i){super(e,t,i)}};Dn.prototype.ValueTypeName="string",Dn.prototype.ValueBufferType=Array,Dn.prototype.DefaultInterpolation=ds,Dn.prototype.InterpolantFactoryMethodLinear=void 0,Dn.prototype.InterpolantFactoryMethodSmooth=void 0;var vc=class extends Ei{};vc.prototype.ValueTypeName="vector";var cu={enabled:!1,files:{},add:function(r,e){this.enabled!==!1&&(this.files[r]=e)},get:function(r){if(this.enabled!==!1)return this.files[r]},remove:function(r){delete this.files[r]},clear:function(){this.files={}}},bc=class{constructor(e,t,i){let n=this,a,s=!1,o=0,l=0,c=[];this.onStart=void 0,this.onLoad=e,this.onProgress=t,this.onError=i,this.itemStart=function(h){l++,s===!1&&n.onStart!==void 0&&n.onStart(h,o,l),s=!0},this.itemEnd=function(h){o++,n.onProgress!==void 0&&n.onProgress(h,o,l),o===l&&(s=!1,n.onLoad!==void 0&&n.onLoad())},this.itemError=function(h){n.onError!==void 0&&n.onError(h)},this.resolveURL=function(h){return a?a(h):h},this.setURLModifier=function(h){return a=h,this},this.addHandler=function(h,u){return c.push(h,u),this},this.removeHandler=function(h){let u=c.indexOf(h);return u!==-1&&c.splice(u,2),this},this.getHandler=function(h){for(let u=0,d=c.length;u<d;u+=2){let p=c[u],f=c[u+1];if(p.global&&(p.lastIndex=0),p.test(h))return f}return null}}},Jf=new bc,ma=class{constructor(e){this.manager=e!==void 0?e:Jf,this.crossOrigin="anonymous",this.withCredentials=!1,this.path="",this.resourcePath="",this.requestHeader={}}load(){}loadAsync(e,t){let i=this;return new Promise((function(n,a){i.load(e,n,t,a)}))}parse(){}setCrossOrigin(e){return this.crossOrigin=e,this}setWithCredentials(e){return this.withCredentials=e,this}setPath(e){return this.path=e,this}setResourcePath(e){return this.resourcePath=e,this}setRequestHeader(e){return this.requestHeader=e,this}};ma.DEFAULT_MATERIAL_NAME="__DEFAULT";var xc=class extends ma{constructor(e){super(e)}load(e,t,i,n){this.path!==void 0&&(e=this.path+e),e=this.manager.resolveURL(e);let a=this,s=cu.get(e);if(s!==void 0)return a.manager.itemStart(e),setTimeout((function(){t&&t(s),a.manager.itemEnd(e)}),0),s;let o=ea("img");function l(){h(),cu.add(e,this),t&&t(this),a.manager.itemEnd(e)}function c(u){h(),n&&n(u),a.manager.itemError(e),a.manager.itemEnd(e)}function h(){o.removeEventListener("load",l,!1),o.removeEventListener("error",c,!1)}return o.addEventListener("load",l,!1),o.addEventListener("error",c,!1),e.slice(0,5)!=="data:"&&this.crossOrigin!==void 0&&(o.crossOrigin=this.crossOrigin),a.manager.itemStart(e),o.src=e,o}};var Os=class extends ma{constructor(e){super(e)}load(e,t,i,n){let a=new ri,s=new xc(this.manager);return s.setCrossOrigin(this.crossOrigin),s.setPath(this.path),s.load(e,(function(o){a.image=o,a.needsUpdate=!0,t!==void 0&&t(a)}),i,n),a}},yr=class extends Nt{constructor(e,t=1){super(),this.isLight=!0,this.type="Light",this.color=new me(e),this.intensity=t}dispose(){}copy(e,t){return super.copy(e,t),this.color.copy(e.color),this.intensity=e.intensity,this}toJSON(e){let t=super.toJSON(e);return t.object.color=this.color.getHex(),t.object.intensity=this.intensity,this.groundColor!==void 0&&(t.object.groundColor=this.groundColor.getHex()),this.distance!==void 0&&(t.object.distance=this.distance),this.angle!==void 0&&(t.object.angle=this.angle),this.decay!==void 0&&(t.object.decay=this.decay),this.penumbra!==void 0&&(t.object.penumbra=this.penumbra),this.shadow!==void 0&&(t.object.shadow=this.shadow.toJSON()),this.target!==void 0&&(t.object.target=this.target.uuid),t}},zs=class extends yr{constructor(e,t,i){super(e,i),this.isHemisphereLight=!0,this.type="HemisphereLight",this.position.copy(Nt.DEFAULT_UP),this.updateMatrix(),this.groundColor=new me(t)}copy(e,t){return super.copy(e,t),this.groundColor.copy(e.groundColor),this}},Ho=new We,hu=new E,uu=new E,ga=class{constructor(e){this.camera=e,this.intensity=1,this.bias=0,this.normalBias=0,this.radius=1,this.blurSamples=8,this.mapSize=new le(512,512),this.map=null,this.mapPass=null,this.matrix=new We,this.autoUpdate=!0,this.needsUpdate=!1,this._frustum=new br,this._frameExtents=new le(1,1),this._viewportCount=1,this._viewports=[new st(0,0,1,1)]}getViewportCount(){return this._viewportCount}getFrustum(){return this._frustum}updateMatrices(e){let t=this.camera,i=this.matrix;hu.setFromMatrixPosition(e.matrixWorld),t.position.copy(hu),uu.setFromMatrixPosition(e.target.matrixWorld),t.lookAt(uu),t.updateMatrixWorld(),Ho.multiplyMatrices(t.projectionMatrix,t.matrixWorldInverse),this._frustum.setFromProjectionMatrix(Ho),i.set(.5,0,0,.5,0,.5,0,.5,0,0,.5,.5,0,0,0,1),i.multiply(Ho)}getViewport(e){return this._viewports[e]}getFrameExtents(){return this._frameExtents}dispose(){this.map&&this.map.dispose(),this.mapPass&&this.mapPass.dispose()}copy(e){return this.camera=e.camera.clone(),this.intensity=e.intensity,this.bias=e.bias,this.radius=e.radius,this.mapSize.copy(e.mapSize),this}clone(){return new this.constructor().copy(this)}toJSON(){let e={};return this.intensity!==1&&(e.intensity=this.intensity),this.bias!==0&&(e.bias=this.bias),this.normalBias!==0&&(e.normalBias=this.normalBias),this.radius!==1&&(e.radius=this.radius),this.mapSize.x===512&&this.mapSize.y===512||(e.mapSize=this.mapSize.toArray()),e.camera=this.camera.toJSON(!1).object,delete e.camera.matrix,e}},_c=class extends ga{constructor(){super(new Xt(50,1,.5,500)),this.isSpotLightShadow=!0,this.focus=1}updateMatrices(e){let t=this.camera,i=2*mr*e.angle*this.focus,n=this.mapSize.width/this.mapSize.height,a=e.distance||t.far;i===t.fov&&n===t.aspect&&a===t.far||(t.fov=i,t.aspect=n,t.far=a,t.updateProjectionMatrix()),super.updateMatrices(e)}copy(e){return super.copy(e),this.focus=e.focus,this}},va=class extends yr{constructor(e,t,i=0,n=Math.PI/3,a=0,s=2){super(e,t),this.isSpotLight=!0,this.type="SpotLight",this.position.copy(Nt.DEFAULT_UP),this.updateMatrix(),this.target=new Nt,this.distance=i,this.angle=n,this.penumbra=a,this.decay=s,this.map=null,this.shadow=new _c}get power(){return this.intensity*Math.PI}set power(e){this.intensity=e/Math.PI}dispose(){this.shadow.dispose()}copy(e,t){return super.copy(e,t),this.distance=e.distance,this.angle=e.angle,this.penumbra=e.penumbra,this.decay=e.decay,this.target=e.target.clone(),this.shadow=e.shadow.clone(),this}},du=new We,Wr=new E,qo=new E,yc=class extends ga{constructor(){super(new Xt(90,1,.5,500)),this.isPointLightShadow=!0,this._frameExtents=new le(4,2),this._viewportCount=6,this._viewports=[new st(2,1,1,1),new st(0,1,1,1),new st(3,1,1,1),new st(1,1,1,1),new st(3,0,1,1),new st(1,0,1,1)],this._cubeDirections=[new E(1,0,0),new E(-1,0,0),new E(0,0,1),new E(0,0,-1),new E(0,1,0),new E(0,-1,0)],this._cubeUps=[new E(0,1,0),new E(0,1,0),new E(0,1,0),new E(0,1,0),new E(0,0,1),new E(0,0,-1)]}updateMatrices(e,t=0){let i=this.camera,n=this.matrix,a=e.distance||i.far;a!==i.far&&(i.far=a,i.updateProjectionMatrix()),Wr.setFromMatrixPosition(e.matrixWorld),i.position.copy(Wr),qo.copy(i.position),qo.add(this._cubeDirections[t]),i.up.copy(this._cubeUps[t]),i.lookAt(qo),i.updateMatrixWorld(),n.makeTranslation(-Wr.x,-Wr.y,-Wr.z),du.multiplyMatrices(i.projectionMatrix,i.matrixWorldInverse),this._frustum.setFromProjectionMatrix(du)}},Fs=class extends yr{constructor(e,t,i=0,n=2){super(e,t),this.isPointLight=!0,this.type="PointLight",this.distance=i,this.decay=n,this.shadow=new yc}get power(){return 4*this.intensity*Math.PI}set power(e){this.intensity=e/(4*Math.PI)}dispose(){this.shadow.dispose()}copy(e,t){return super.copy(e,t),this.distance=e.distance,this.decay=e.decay,this.shadow=e.shadow.clone(),this}},Mc=class extends ga{constructor(){super(new xr(-5,5,5,-5,.5,500)),this.isDirectionalLightShadow=!0}},Mr=class extends yr{constructor(e,t){super(e,t),this.isDirectionalLight=!0,this.type="DirectionalLight",this.position.copy(Nt.DEFAULT_UP),this.updateMatrix(),this.target=new Nt,this.shadow=new Mc}dispose(){this.shadow.dispose()}copy(e){return super.copy(e),this.target=e.target.clone(),this.shadow=e.shadow.clone(),this}};var hg=new We,ug=new We,dg=new We;var pg=new E,fg=new oi,mg=new E,gg=new E;var vg=new E,bg=new oi,xg=new E,_g=new E;var Ic="\\[\\]\\.:\\/",Zf=new RegExp("["+Ic+"]","g"),Wo="[^"+Ic+"]",$f="[^"+Ic.replace("\\.","")+"]",Qf=new RegExp("^"+/((?:WC+[\/:])*)/.source.replace("WC",Wo)+/(WCOD+)?/.source.replace("WCOD",$f)+/(?:\.(WC+)(?:\[(.+)\])?)?/.source.replace("WC",Wo)+/\.(WC+)(?:\[(.+)\])?/.source.replace("WC",Wo)+"$"),em=["material","materials","bones","map"],xt=class r{constructor(e,t,i){this.path=t,this.parsedPath=i||r.parseTrackName(t),this.node=r.findNode(e,this.parsedPath.nodeName),this.rootNode=e,this.getValue=this._getValue_unbound,this.setValue=this._setValue_unbound}static create(e,t,i){return e&&e.isAnimationObjectGroup?new r.Composite(e,t,i):new r(e,t,i)}static sanitizeNodeName(e){return e.replace(/\s/g,"_").replace(Zf,"")}static parseTrackName(e){let t=Qf.exec(e);if(t===null)throw new Error("PropertyBinding: Cannot parse trackName: "+e);let i={nodeName:t[2],objectName:t[3],objectIndex:t[4],propertyName:t[5],propertyIndex:t[6]},n=i.nodeName&&i.nodeName.lastIndexOf(".");if(n!==void 0&&n!==-1){let a=i.nodeName.substring(n+1);em.indexOf(a)!==-1&&(i.nodeName=i.nodeName.substring(0,n),i.objectName=a)}if(i.propertyName===null||i.propertyName.length===0)throw new Error("PropertyBinding: can not parse propertyName from trackName: "+e);return i}static findNode(e,t){if(t===void 0||t===""||t==="."||t===-1||t===e.name||t===e.uuid)return e;if(e.skeleton){let i=e.skeleton.getBoneByName(t);if(i!==void 0)return i}if(e.children){let i=function(a){for(let s=0;s<a.length;s++){let o=a[s];if(o.name===t||o.uuid===t)return o;let l=i(o.children);if(l)return l}return null},n=i(e.children);if(n)return n}return null}_getValue_unavailable(){}_setValue_unavailable(){}_getValue_direct(e,t){e[t]=this.targetObject[this.propertyName]}_getValue_array(e,t){let i=this.resolvedProperty;for(let n=0,a=i.length;n!==a;++n)e[t++]=i[n]}_getValue_arrayElement(e,t){e[t]=this.resolvedProperty[this.propertyIndex]}_getValue_toArray(e,t){this.resolvedProperty.toArray(e,t)}_setValue_direct(e,t){this.targetObject[this.propertyName]=e[t]}_setValue_direct_setNeedsUpdate(e,t){this.targetObject[this.propertyName]=e[t],this.targetObject.needsUpdate=!0}_setValue_direct_setMatrixWorldNeedsUpdate(e,t){this.targetObject[this.propertyName]=e[t],this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_array(e,t){let i=this.resolvedProperty;for(let n=0,a=i.length;n!==a;++n)i[n]=e[t++]}_setValue_array_setNeedsUpdate(e,t){let i=this.resolvedProperty;for(let n=0,a=i.length;n!==a;++n)i[n]=e[t++];this.targetObject.needsUpdate=!0}_setValue_array_setMatrixWorldNeedsUpdate(e,t){let i=this.resolvedProperty;for(let n=0,a=i.length;n!==a;++n)i[n]=e[t++];this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_arrayElement(e,t){this.resolvedProperty[this.propertyIndex]=e[t]}_setValue_arrayElement_setNeedsUpdate(e,t){this.resolvedProperty[this.propertyIndex]=e[t],this.targetObject.needsUpdate=!0}_setValue_arrayElement_setMatrixWorldNeedsUpdate(e,t){this.resolvedProperty[this.propertyIndex]=e[t],this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_fromArray(e,t){this.resolvedProperty.fromArray(e,t)}_setValue_fromArray_setNeedsUpdate(e,t){this.resolvedProperty.fromArray(e,t),this.targetObject.needsUpdate=!0}_setValue_fromArray_setMatrixWorldNeedsUpdate(e,t){this.resolvedProperty.fromArray(e,t),this.targetObject.matrixWorldNeedsUpdate=!0}_getValue_unbound(e,t){this.bind(),this.getValue(e,t)}_setValue_unbound(e,t){this.bind(),this.setValue(e,t)}bind(){let e=this.node,t=this.parsedPath,i=t.objectName,n=t.propertyName,a=t.propertyIndex;if(e||(e=r.findNode(this.rootNode,t.nodeName),this.node=e),this.getValue=this._getValue_unavailable,this.setValue=this._setValue_unavailable,!e)return void console.warn("THREE.PropertyBinding: No target node found for track: "+this.path+".");if(i){let c=t.objectIndex;switch(i){case"materials":if(!e.material)return void console.error("THREE.PropertyBinding: Can not bind to material as node does not have a material.",this);if(!e.material.materials)return void console.error("THREE.PropertyBinding: Can not bind to material.materials as node.material does not have a materials array.",this);e=e.material.materials;break;case"bones":if(!e.skeleton)return void console.error("THREE.PropertyBinding: Can not bind to bones as node does not have a skeleton.",this);e=e.skeleton.bones;for(let h=0;h<e.length;h++)if(e[h].name===c){c=h;break}break;case"map":if("map"in e){e=e.map;break}if(!e.material)return void console.error("THREE.PropertyBinding: Can not bind to material as node does not have a material.",this);if(!e.material.map)return void console.error("THREE.PropertyBinding: Can not bind to material.map as node.material does not have a map.",this);e=e.material.map;break;default:if(e[i]===void 0)return void console.error("THREE.PropertyBinding: Can not bind to objectName of node undefined.",this);e=e[i]}if(c!==void 0){if(e[c]===void 0)return void console.error("THREE.PropertyBinding: Trying to bind to objectIndex of objectName, but is undefined.",this,e);e=e[c]}}let s=e[n];if(s===void 0){let c=t.nodeName;return void console.error("THREE.PropertyBinding: Trying to update property for track: "+c+"."+n+" but it wasn't found.",e)}let o=this.Versioning.None;this.targetObject=e,e.needsUpdate!==void 0?o=this.Versioning.NeedsUpdate:e.matrixWorldNeedsUpdate!==void 0&&(o=this.Versioning.MatrixWorldNeedsUpdate);let l=this.BindingType.Direct;if(a!==void 0){if(n==="morphTargetInfluences"){if(!e.geometry)return void console.error("THREE.PropertyBinding: Can not bind to morphTargetInfluences because node does not have a geometry.",this);if(!e.geometry.morphAttributes)return void console.error("THREE.PropertyBinding: Can not bind to morphTargetInfluences because node does not have a geometry.morphAttributes.",this);e.morphTargetDictionary[a]!==void 0&&(a=e.morphTargetDictionary[a])}l=this.BindingType.ArrayElement,this.resolvedProperty=s,this.propertyIndex=a}else s.fromArray!==void 0&&s.toArray!==void 0?(l=this.BindingType.HasFromToArray,this.resolvedProperty=s):Array.isArray(s)?(l=this.BindingType.EntireArray,this.resolvedProperty=s):this.propertyName=n;this.getValue=this.GetterByBindingType[l],this.setValue=this.SetterByBindingTypeAndVersioning[l][o]}unbind(){this.node=null,this.getValue=this._getValue_unbound,this.setValue=this._setValue_unbound}};xt.Composite=class{constructor(r,e,t){let i=t||xt.parseTrackName(e);this._targetGroup=r,this._bindings=r.subscribe_(e,i)}getValue(r,e){this.bind();let t=this._targetGroup.nCachedObjects_,i=this._bindings[t];i!==void 0&&i.getValue(r,e)}setValue(r,e){let t=this._bindings;for(let i=this._targetGroup.nCachedObjects_,n=t.length;i!==n;++i)t[i].setValue(r,e)}bind(){let r=this._bindings;for(let e=this._targetGroup.nCachedObjects_,t=r.length;e!==t;++e)r[e].bind()}unbind(){let r=this._bindings;for(let e=this._targetGroup.nCachedObjects_,t=r.length;e!==t;++e)r[e].unbind()}},xt.prototype.BindingType={Direct:0,EntireArray:1,ArrayElement:2,HasFromToArray:3},xt.prototype.Versioning={None:0,NeedsUpdate:1,MatrixWorldNeedsUpdate:2},xt.prototype.GetterByBindingType=[xt.prototype._getValue_direct,xt.prototype._getValue_array,xt.prototype._getValue_arrayElement,xt.prototype._getValue_toArray],xt.prototype.SetterByBindingTypeAndVersioning=[[xt.prototype._setValue_direct,xt.prototype._setValue_direct_setNeedsUpdate,xt.prototype._setValue_direct_setMatrixWorldNeedsUpdate],[xt.prototype._setValue_array,xt.prototype._setValue_array_setNeedsUpdate,xt.prototype._setValue_array_setMatrixWorldNeedsUpdate],[xt.prototype._setValue_arrayElement,xt.prototype._setValue_arrayElement_setNeedsUpdate,xt.prototype._setValue_arrayElement_setMatrixWorldNeedsUpdate],[xt.prototype._setValue_fromArray,xt.prototype._setValue_fromArray_setNeedsUpdate,xt.prototype._setValue_fromArray_setMatrixWorldNeedsUpdate]];var yg=new Float32Array(1);var Mg=new We;var Sg=new le;var wg=new E,Tg=new E;var Eg=new E;var Ag=new E,Rg=new We,Cg=new We;var Pg=new E,Lg=new me,Ig=new me;var Dg=new E,kg=new E,Ug=new E;var Ng=new E,Og=new ta;var zg=new Ri;var Fg=new E;typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("register",{detail:{revision:"170"}})),typeof window<"u"&&(window.__THREE__?console.warn("WARNING: Multiple instances of Three.js being imported."):window.__THREE__="170");var tm="varying vec2 u;void main(){u=uv;gl_Position=vec4(position.xy,0.,1.);}",im=`uniform sampler2D a;uniform float esik;uniform vec2 p;varying vec2 u;
void main(){vec3 c=(texture2D(a,u+p*vec2(-1.,-1.)).rgb+texture2D(a,u+p*vec2(1.,-1.)).rgb+texture2D(a,u+p*vec2(-1.,1.)).rgb+texture2D(a,u+p*vec2(1.,1.)).rgb)*.25;
c=min(c,vec3(24.));float l=dot(c,vec3(.299,.587,.114));gl_FragColor=vec4(c*smoothstep(esik,esik+.12,l),1.);}`,nm=`uniform sampler2D a;uniform vec2 p;varying vec2 u;
void main(){vec3 c=texture2D(a,u).rgb*4.;c+=texture2D(a,u+p*vec2(-1.,-1.)).rgb+texture2D(a,u+p*vec2(1.,-1.)).rgb+texture2D(a,u+p*vec2(-1.,1.)).rgb+texture2D(a,u+p).rgb;gl_FragColor=vec4(c/8.,1.);}`,rm=`uniform sampler2D a;uniform vec2 p;varying vec2 u;
void main(){vec3 c=(texture2D(a,u+p*vec2(-2.,0.)).rgb+texture2D(a,u+p*vec2(2.,0.)).rgb+texture2D(a,u+p*vec2(0.,2.)).rgb+texture2D(a,u+p*vec2(0.,-2.)).rgb+(texture2D(a,u+p*vec2(-1.,1.)).rgb+texture2D(a,u+p*vec2(1.,1.)).rgb+texture2D(a,u+p*vec2(1.,-1.)).rgb+texture2D(a,u+p*vec2(-1.,-1.)).rgb)*2.)/12.;gl_FragColor=vec4(c,1.);}`,am=`uniform sampler2D a,b;uniform float hiz,poz,t,guc;varying vec2 u;
vec3 rrt(vec3 v){vec3 a=v*(v+.0245786)-.000090537,b=v*(.983729*v+.4329510)+.238081;return a/b;}
vec3 aces(vec3 c){c=mat3(.59719,.07600,.02840,.35458,.90834,.13383,.04823,.01566,.83777)*c;c=rrt(c);return clamp(mat3(1.60475,-.10208,-.00327,-.53108,1.10813,-.07276,-.07367,-.00605,1.07602)*c,0.,1.);}
void main(){vec2 d=u-vec2(.5,.52);float r=smoothstep(.16,.85,length(d*vec2(1.,.8)))*hiz;vec3 c=texture2D(a,u).rgb;
if(r>.004){float j=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584))));for(int i=1;i<6;i++)c+=texture2D(a,u-d*r*.09*(float(i)+j-.5)/5.).rgb;c/=6.;}
#ifdef PAR
c+=texture2D(b,u).rgb*guc;
#endif
c=aces(c*poz);float l=dot(c,vec3(.2126,.7152,.0722));c=mix(vec3(l),c,1.10);c=mix(c,c*c*(3.-2.*c),.16);c*=1.-.30*smoothstep(.45,1.05,length(d)*1.25);
c=mix(c*12.92,1.055*pow(max(c,vec3(.0031308)),vec3(1./2.4))-.055,step(.0031308,c));c+=(fract(sin(dot(gl_FragCoord.xy+t,vec2(12.9898,78.233)))*43758.5453)-.5)*.014;gl_FragColor=vec4(c,1.);}`,Xs=class{constructor(e,t,i,n){this.ren=e;let a=e.getContext();this.hafif=!!a.getExtension("EXT_color_buffer_float"),this.kam=new xr(-1,1,1,-1,0,1),this.kare=new Oe(new Ct(2,2)),this.kare.frustumCulled=!1,this.sah=new $i,this.sah.add(this.kare);let s=(l,c,h={})=>new Kt({vertexShader:tm,fragmentShader:l,uniforms:c,depthTest:!1,depthWrite:!1,...h}),o=()=>({value:new le});this.sec=s(im,{a:{value:null},esik:{value:1},p:o()}),this.in=s(nm,{a:{value:null},p:o()}),this.cik=s(rm,{a:{value:null},p:o()},{blending:mu,blendEquation:Ji,blendSrc:Bs,blendDst:Bs}),this.uniforms={a:{value:null},b:{value:null},hiz:{value:0},poz:{value:1},t:{value:0},guc:{value:0}},this.son=s(am,this.uniforms),this.par=[],this.ana=this.hedef(t*n,i*n,{samples:n>1.4?2:4,depthBuffer:!0}),this.guc=0,this.esik=1,this.boy(t,i,n)}hedef(e,t,i){let n=new Ai(Math.max(2,e|0),Math.max(2,t|0),{type:Gn,depthBuffer:!1,...i});return this.hafif&&(n.texture.format=Vs,n.texture.internalFormat="R11F_G11F_B10F"),n}boy(e,t,i){this.ana.setSize(e*i|0,t*i|0),this.par.forEach(s=>s.dispose()),this.par=[];let n=e*i/4,a=t*i/4;for(let s=0;s<4&&a>6;s++,n/=2,a/=2)this.par.push(this.hedef(n,a))}gec(e,t,i,n,a){let s=e.uniforms;i&&(s.a.value=i.texture),s.p&&s.p.value.set(n,a),this.kare.material=e,this.ren.setRenderTarget(t),this.ren.render(this.sah,this.kam)}ciz(e,t){var o;let i=this.ren,n=this.par,a=i.autoClear;i.setRenderTarget(this.ana),i.render(e,t),i.autoClear=!1;let s=this.guc>0&&n.length>2;if(s){this.sec.uniforms.esik.value=this.esik,this.gec(this.sec,n[0],this.ana,1/this.ana.width,1/this.ana.height);for(let l=1;l<n.length;l++)this.gec(this.in,n[l],n[l-1],1/n[l-1].width,1/n[l-1].height);for(let l=n.length-1;l>0;l--)this.gec(this.cik,n[l-1],n[l],.5/n[l].width,.5/n[l].height);this.uniforms.b.value=n[0].texture,this.uniforms.guc.value=this.guc}!!((o=this.son.defines)!=null&&o.PAR)!==s&&(this.son.defines=s?{PAR:1}:{},this.son.needsUpdate=!0),this.uniforms.a.value=this.ana.texture,this.gec(this.son,null),i.autoClear=a}birak(){this.ana.dispose(),this.par.forEach(e=>e.dispose()),[this.sec,this.in,this.cik,this.son].forEach(e=>e.dispose()),this.kare.geometry.dispose()}};var ba=(function(){var r="b9H79Tebbbe8Fv9Gbb9Gvuuuuueu9Giuuub9Geueu9Giuuueuixkbeeeddddillviebeoweuecj:Gdkr;Neqo9TW9T9VV95dbH9F9F939H79T9F9J9H229F9Jt9VV7bb8A9TW79O9V9Wt9F9KW9J9V9KW9wWVtW949c919M9MWVbeY9TW79O9V9Wt9F9KW9J9V9KW69U9KW949c919M9MWVbdE9TW79O9V9Wt9F9KW9J9V9KW69U9KW949tWG91W9U9JWbiL9TW79O9V9Wt9F9KW9J9V9KWS9P2tWV9p9JtblK9TW79O9V9Wt9F9KW9J9V9KWS9P2tWV9r919HtbvL9TW79O9V9Wt9F9KW9J9V9KWS9P2tWVT949WboY9TW79O9V9Wt9F9KW9J9V9KWS9P2tWVJ9V29VVbrl79IV9Rbwq;X8:kdbk:kYi5ud9:du8Jjjjjbcjq9Rgv8Kjjjjbc9:hodnalTmbcuhoaiRbbgrc;WeGc:Ge9hmbarcsGgwce0mbc9:hoalcufadcd4cbawEgDadfgrcKcaawEgqaraq0Egk6mbaicefhxcj;abad9Uc;WFbGcjdadca0EhmaialfgPar9Rgoadfhsavaoadz:jjjjbgzceVhHcbhOdndninaeaO9nmeaPax9RaD6mdamaeaO9RaOamfgoae6EgAcsfglc9WGhCaAcethXaxaDfhiaOaeaoaeao6E9RhQalcl4cifcd4hLazcjdfaAfhKcbhYabaOad2fg8AhEaHh3incbh5dnawTmbaxaYcd4fRbbh5kcbh8Eazcjdfhqinaih8Fdndndndna5a8Ecet4ciGgoc9:fPdebdkaPa8F9RaA6mrazcjdfa8EaA2fa8FaAz:jjjjb8Aa8FaAfhixdkazcjdfa8EaA2fcbaAz:kjjjb8Aa8FhixekaPa8F9RaL6mva8FaLfhidnaCTmbaPai9RcK6mbaocdtc:q:G:cjbfcj:G:cjbawEhaczhrcbhlinargoc9Wfghaqfhrdndndndndndnaaa8Fahco4fRbbalcoG4ciGcdtfydbPDbedvivvvlvkar9cb83bwar9cb83bbxlkarcbaiRbdai8Xbb9c:c:qj:bw9:9c:q;c1:I1e:d9c:b:c:e1z9:gg9cjjjjjz:dg8J9qE86bbaqaofgrcGfcbaicdfa8J9c8N1:NfghRbbag9cjjjjjw:dg8J9qE86bbarcVfcbaha8J9c8M1:NfghRbbag9cjjjjjl:dg8J9qE86bbarc7fcbaha8J9c8L1:NfghRbbag9cjjjjjd:dg8J9qE86bbarctfcbaha8J9c8K1:NfghRbbag9cjjjjje:dg8J9qE86bbarc91fcbaha8J9c8J1:NfghRbbag9cjjjj;ab:dg8J9qE86bbarc4fcbaha8J9cg1:NfghRbbag9cjjjja:dg8J9qE86bbarc93fcbaha8J9ch1:NfghRbbag9cjjjjz:dgg9qE86bbarc94fcbahag9ca1:NfghRbbai8Xbe9c:c:qj:bw9:9c:q;c1:I1e:d9c:b:c:e1z9:gg9cjjjjjz:dg8J9qE86bbarc95fcbaha8J9c8N1:NfgiRbbag9cjjjjjw:dg8J9qE86bbarc96fcbaia8J9c8M1:NfgiRbbag9cjjjjjl:dg8J9qE86bbarc97fcbaia8J9c8L1:NfgiRbbag9cjjjjjd:dg8J9qE86bbarc98fcbaia8J9c8K1:NfgiRbbag9cjjjjje:dg8J9qE86bbarc99fcbaia8J9c8J1:NfgiRbbag9cjjjj;ab:dg8J9qE86bbarc9:fcbaia8J9cg1:NfgiRbbag9cjjjja:dg8J9qE86bbarcufcbaia8J9ch1:NfgiRbbag9cjjjjz:dgg9qE86bbaiag9ca1:NfhixikaraiRblaiRbbghco4g8Ka8KciSg8KE86bbaqaofgrcGfaiclfa8Kfg8KRbbahcl4ciGg8La8LciSg8LE86bbarcVfa8Ka8Lfg8KRbbahcd4ciGg8La8LciSg8LE86bbarc7fa8Ka8Lfg8KRbbahciGghahciSghE86bbarctfa8Kahfg8KRbbaiRbeghco4g8La8LciSg8LE86bbarc91fa8Ka8Lfg8KRbbahcl4ciGg8La8LciSg8LE86bbarc4fa8Ka8Lfg8KRbbahcd4ciGg8La8LciSg8LE86bbarc93fa8Ka8Lfg8KRbbahciGghahciSghE86bbarc94fa8Kahfg8KRbbaiRbdghco4g8La8LciSg8LE86bbarc95fa8Ka8Lfg8KRbbahcl4ciGg8La8LciSg8LE86bbarc96fa8Ka8Lfg8KRbbahcd4ciGg8La8LciSg8LE86bbarc97fa8Ka8Lfg8KRbbahciGghahciSghE86bbarc98fa8KahfghRbbaiRbigico4g8Ka8KciSg8KE86bbarc99faha8KfghRbbaicl4ciGg8Ka8KciSg8KE86bbarc9:faha8KfghRbbaicd4ciGg8Ka8KciSg8KE86bbarcufaha8KfgrRbbaiciGgiaiciSgiE86bbaraifhixdkaraiRbwaiRbbghcl4g8Ka8KcsSg8KE86bbaqaofgrcGfaicwfa8Kfg8KRbbahcsGghahcsSghE86bbarcVfa8KahfghRbbaiRbeg8Kcl4g8La8LcsSg8LE86bbarc7faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarctfaha8KfghRbbaiRbdg8Kcl4g8La8LcsSg8LE86bbarc91faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc4faha8KfghRbbaiRbig8Kcl4g8La8LcsSg8LE86bbarc93faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc94faha8KfghRbbaiRblg8Kcl4g8La8LcsSg8LE86bbarc95faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc96faha8KfghRbbaiRbvg8Kcl4g8La8LcsSg8LE86bbarc97faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc98faha8KfghRbbaiRbog8Kcl4g8La8LcsSg8LE86bbarc99faha8LfghRbba8KcsGg8Ka8KcsSg8KE86bbarc9:faha8KfghRbbaiRbrgicl4g8Ka8KcsSg8KE86bbarcufaha8KfgrRbbaicsGgiaicsSgiE86bbaraifhixekarai8Pbw83bwarai8Pbb83bbaiczfhikdnaoaC9pmbalcdfhlaoczfhraPai9RcL0mekkaoaC6moaimexokaCmva8FTmvkaqaAfhqa8Ecefg8Ecl9hmbkdndndndnawTmbasaYcd4fRbbgociGPlbedrbkaATmdazaYfh8Fazcjdfhhcbh8EaEhaina8FRbbhraahocbhlinaoahalfRbbgqce4cbaqceG9R7arfgr86bbaoadfhoaAalcefgl9hmbkaacefhaa8Fcefh8FahaAfhha8Ecefg8Ecl9hmbxikkaATmeazaYfhaazcjdfhhcbhoceh8EaKh8FinaEaofhlaa8Vbbhrcbhoinala8FaofRbbcwtahaofRbbgqVc;:FiGce4cbaqceG9R7arfgr87bbaladfhlaQaocefgofmbka8FaXfh8FcdhoaacdfhaahaXfhha8EceGhlcbh8EalmbxdkkaATmbaocl4h8EazaYfRbbhqcwhoa3hlinalRbbaotaqVhqalcefhlaocwfgoca9hmbkcbhhaEh8FaKhainazcjdfahfRbbhrcwhoaahlinalRbbaotarVhralaAfhlaocwfgoca9hmbkara8E94aq7hqcbhoa8Fhlinalaqao486bbalcefhlaocwfgoca9hmbka8Fadfh8FaacefhaahcefghaA9hmbkkaEclfhEa3clfh3aYclfgYad6mbkaza8AaAcufad2fadz:jjjjb8AaAaOfhOaihxaimbkc9:hoxdkcbc99aPax9RakSEhoxekc9:hokavcjqf8Kjjjjbaok:bsesu8Jjjjjbc;ae9Rgv8Kjjjjbc9:hodnalaeci9UgrcHf6mbcuhoaiRbbgwc;WeGc;Ge9hmbawcsGgwce0mbavc;abfcFecjez:kjjjb8Aav9cu83iUav9cu83i8Wav9cu83iyav9cu83iaav9cu83iKav9cu83izav9cu83iwav9cu83ibaialfc9WfhDaicefgiarfhqdndnaeci9pmbaqhexekcmcsawceSEhkcbhxcbhmaqhecbhlcbhoindndnaiRbbgrc;Ve0mbavc;abfaoarcu7gPcl4fcsGcitfgwydlhsawydbhzdndnarcsGgwak9pmbavalaPfcsGcdtfydbaxawEhraxawTgHfhxxekdnaeaD9nmbc9:hoxokdndnawcsSmbcehHamawcetfcWfhrxekaecefhrae8SbbgwcFeGhPdndnawcu9mmbarhexekaecvfheaPcFbGhPcrhwdninar8SbbgHcFbGawtaPVhPaHcu9kmearcefhrawcrfgwc8J9hmbxdkkarcefhekcehHaPce4cbaPceG9R7amfhrkarhmkavc;abfaocitfgwarBdbawasBdlavalcdtfarBdbavc;abfaocefcsGcitfgwazBdbawarBdlaocdfhoaHalfhldnadcd9hmbabar87elabas87edabaz87ebabcofhbxdkabarBdwabasBdlabazBdbabcxfhbxekdnarcpe0mbavalaDarcsGfRbbgwcl4gP9RcsGcdtfydbaxcefgsaPEhravalaw9RcsGcdtfydbasaPTgzfgsawcsGgPEhwaPThPdndnadcd9hmbabaw87elabar87edabax87ebcohHxekabawBdwabarBdlabaxBdbcxhHkavalcdtfaxBdbavc;abfaocitfgOarBdbaOaxBdlavalcefglcsGcdtfarBdbavc;abfaocefcsGcitfgOawBdbaOarBdlavalazfglcsGcdtfawBdbavc;abfaocdfcsGcitfgraxBdbarawBdlaocifhoabaHfhbalaPfhlasaPfhxxekdnaeaD9nmbc9:hoxlkaxcbaeRbbgwEgHarc;:eSgrfhsawcsGhOdndnawcl4gAmbascefhzxekashzavalaA9RcsGcdtfydbhskdndnaOmbazcefhxxekazhxavalaw9RcsGcdtfydbhzkdndnarTmbaecefhrxekaecdfhrae8SbegPcFeGhwdnaPcu9kmbaecofhHawcFbGhwcrhedninar8SbbgPcFbGaetawVhwaPcu9kmearcefhraecrfgec8J9hmbkaHhrxekarcefhrkawce4cbawceG9R7amfgmhHkdndnaAcsSmbarhwxekarcefhwar8SbbgecFeGhPdnaecu9kmbarcvfhsaPcFbGhPcrhedninaw8SbbgrcFbGaetaPVhParcu9kmeawcefhwaecrfgec8J9hmbkashwxekawcefhwkaPce4cbaPceG9R7amfgmhskdndnaOcsSmbawhexekawcefheaw8SbbgrcFeGhPdnarcu9kmbawcvfhzaPcFbGhPcrhrdninae8SbbgwcFbGartaPVhPawcu9kmeaecefhearcrfgrc8J9hmbkazhexekaecefhekaPce4cbaPceG9R7amfgmhzkdndnadcd9hmbabaz87elabas87edabaH87ebcohrxekabazBdwabasBdlabaHBdbcxhrkavc;abfaocitfgwasBdbawaHBdlavalcdtfaHBdbavc;abfaocefcsGcitfgwazBdbawasBdlavalcefglcsGcdtfasBdbavc;abfaocdfcsGcitfgwaHBdbawazBdlavalaATaAcsSVfglcsGcdtfazBdbalaOTaOcsSVfhlaocifhoabarfhbkaocsGhoalcsGhlaicefgiaq6mbkkcbc99aeaDSEhokavc;aef8Kjjjjbaok:clevu8Jjjjjbcz9Rhvdnalaecvf9pmbc9:skdnaiRbbc;:eGc;qeSmbcuskav9cb83iwaicefhoaialfc98fhrdnaeTmbdnadcdSmbcbhwindnaoar6mbc9:skaocefhlao8SbbgicFeGhddndnaicu9mmbalhoxekaocvfhoadcFbGhdcrhidninal8SbbgDcFbGaitadVhdaDcu9kmealcefhlaicrfgic8J9hmbxdkkalcefhokabawcdtfadc8Etc8F91adcd47avcwfadceGcdtVglydbfgiBdbalaiBdbawcefgwae9hmbxdkkcbhwindnaoar6mbc9:skaocefhlao8SbbgicFeGhddndnaicu9mmbalhoxekaocvfhoadcFbGhdcrhidninal8SbbgDcFbGaitadVhdaDcu9kmealcefhlaicrfgic8J9hmbxdkkalcefhokabawcetfadc8Etc8F91adcd47avcwfadceGcdtVglydbfgi87ebalaiBdbawcefgwae9hmbkkcbc99aoarSEk:Lvoeue99dud99eud99dndnadcl9hmbaeTmeindndnabcdfgd8Sbb:Yab8Sbbgi:Ygl:l:tabcefgv8Sbbgo:Ygr:l:tgwJbb;:9cawawNJbbbbawawJbbbb9GgDEgq:mgkaqaicb9iEalMgwawNakaqaocb9iEarMgqaqNMM:r:vglNJbbbZJbbb:;aDEMgr:lJbbb9p9DTmbar:Ohixekcjjjj94hikadai86bbdndnaqalNJbbbZJbbb:;aqJbbbb9GEMgq:lJbbb9p9DTmbaq:Ohdxekcjjjj94hdkavad86bbdndnawalNJbbbZJbbb:;awJbbbb9GEMgw:lJbbb9p9DTmbaw:Ohdxekcjjjj94hdkabad86bbabclfhbaecufgembxdkkaeTmbindndnabclfgd8Ueb:Yab8Uebgi:Ygl:l:tabcdfgv8Uebgo:Ygr:l:tgwJb;:FSawawNJbbbbawawJbbbb9GgDEgq:mgkaqaicb9iEalMgwawNakaqaocb9iEarMgqaqNMM:r:vglNJbbbZJbbb:;aDEMgr:lJbbb9p9DTmbar:Ohixekcjjjj94hikadai87ebdndnaqalNJbbbZJbbb:;aqJbbbb9GEMgq:lJbbb9p9DTmbaq:Ohdxekcjjjj94hdkavad87ebdndnawalNJbbbZJbbb:;awJbbbb9GEMgw:lJbbb9p9DTmbaw:Ohdxekcjjjj94hdkabad87ebabcwfhbaecufgembkkk:4ioiue99dud99dud99dnaeTmbcbhiabhlindndnal8Uebgv:YgoJ:ji:1Salcof8UebgrciVgw:Y:vgDNJbbbZJbbb:;avcu9kEMgq:lJbbb9p9DTmbaq:Ohkxekcjjjj94hkkalclf8Uebhvalcdf8UebhxalarcefciGcetfak87ebdndnax:YgqaDNJbbbZJbbb:;axcu9kEMgm:lJbbb9p9DTmbam:Ohxxekcjjjj94hxkabaiarciGgkfcd7cetfax87ebdndnav:YgmaDNJbbbZJbbb:;avcu9kEMgP:lJbbb9p9DTmbaP:Ohvxekcjjjj94hvkalarcufciGcetfav87ebdndnawaw2:ZgPaPMaoaoN:taqaqN:tamamN:tgoJbbbbaoJbbbb9GE:raDNJbbbZMgD:lJbbb9p9DTmbaD:Ohrxekcjjjj94hrkalakcetfar87ebalcwfhlaiclfhiaecufgembkkk9mbdnadcd4ae2gdTmbinababydbgecwtcw91:Yaece91cjjj98Gcjjj;8if::NUdbabclfhbadcufgdmbkkk:Tvirud99eudndnadcl9hmbaeTmeindndnabRbbgiabcefgl8Sbbgvabcdfgo8Sbbgrf9R:YJbbuJabcifgwRbbgdce4adVgDcd4aDVgDcl4aDVgD:Z:vgqNJbbbZMgk:lJbbb9p9DTmbak:Ohxxekcjjjj94hxkaoax86bbdndnaraif:YaqNJbbbZMgk:lJbbb9p9DTmbak:Ohoxekcjjjj94hokalao86bbdndnavaifar9R:YaqNJbbbZMgk:lJbbb9p9DTmbak:Ohixekcjjjj94hikabai86bbdndnaDadcetGadceGV:ZaqNJbbbZMgq:lJbbb9p9DTmbaq:Ohdxekcjjjj94hdkawad86bbabclfhbaecufgembxdkkaeTmbindndnab8Vebgiabcdfgl8Uebgvabclfgo8Uebgrf9R:YJbFu9habcofgw8Vebgdce4adVgDcd4aDVgDcl4aDVgDcw4aDVgD:Z:vgqNJbbbZMgk:lJbbb9p9DTmbak:Ohxxekcjjjj94hxkaoax87ebdndnaraif:YaqNJbbbZMgk:lJbbb9p9DTmbak:Ohoxekcjjjj94hokalao87ebdndnavaifar9R:YaqNJbbbZMgk:lJbbb9p9DTmbak:Ohixekcjjjj94hikabai87ebdndnaDadcetGadceGV:ZaqNJbbbZMgq:lJbbb9p9DTmbaq:Ohdxekcjjjj94hdkawad87ebabcwfhbaecufgembkkk9teiucbcbyd:K:G:cjbgeabcifc98GfgbBd:K:G:cjbdndnabZbcztgd9nmbcuhiabad9RcFFifcz4nbcuSmekaehikaik;LeeeudndnaeabVciGTmbabhixekdndnadcz9pmbabhixekabhiinaiaeydbBdbaiclfaeclfydbBdbaicwfaecwfydbBdbaicxfaecxfydbBdbaeczfheaiczfhiadc9Wfgdcs0mbkkadcl6mbinaiaeydbBdbaeclfheaiclfhiadc98fgdci0mbkkdnadTmbinaiaeRbb86bbaicefhiaecefheadcufgdmbkkabk;aeedudndnabciGTmbabhixekaecFeGc:b:c:ew2hldndnadcz9pmbabhixekabhiinaialBdbaicxfalBdbaicwfalBdbaiclfalBdbaiczfhiadc9Wfgdcs0mbkkadcl6mbinaialBdbaiclfhiadc98fgdci0mbkkdnadTmbinaiae86bbaicefhiadcufgdmbkkabkk83dbcj:Gdk8Kbbbbdbbblbbbwbbbbbbbebbbdbbblbbbwbbbbc:K:Gdkl8W:qbb",e="b9H79TebbbeKl9Gbb9Gvuuuuueu9Giuuub9Geueuixkbbebeeddddilve9Weeeviebeoweuecj:Gdkr;Neqo9TW9T9VV95dbH9F9F939H79T9F9J9H229F9Jt9VV7bb8A9TW79O9V9Wt9F9KW9J9V9KW9wWVtW949c919M9MWVbdY9TW79O9V9Wt9F9KW9J9V9KW69U9KW949c919M9MWVblE9TW79O9V9Wt9F9KW9J9V9KW69U9KW949tWG91W9U9JWbvL9TW79O9V9Wt9F9KW9J9V9KWS9P2tWV9p9JtboK9TW79O9V9Wt9F9KW9J9V9KWS9P2tWV9r919HtbrL9TW79O9V9Wt9F9KW9J9V9KWS9P2tWVT949WbwY9TW79O9V9Wt9F9KW9J9V9KWS9P2tWVJ9V29VVbDl79IV9Rbqq:I9Dklbzik94evu8Jjjjjbcz9Rhbcbheincbhdcbhiinabcwfadfaicjuaead4ceGglE86bbaialfhiadcefgdcw9hmbkaeai86b:q:W:cjbaecitab8Piw83i:q:G:cjbaecefgecjd9hmbkk:SBlEud97dur978Jjjjjbcj;kb9Rgv8Kjjjjbc9:hodnalTmbcuhoaiRbbgrc;WeGc:Ge9hmbarcsGgwce0mbc9:hoalcufadcd4cbawEgDadfgrcKcaawEgqaraq0Egk6mbaialfgxar9RhodnadTgmmbavaoad;8qbbkaicefhPcj;abad9Uc;WFbGcjdadca0EhsdndndnadTmbaoadfhzcbhHinaeaH9nmdaxaP9RaD6miabaHad2fgOavcjdfasaeaH9RaHasfae6EgAaAcsfgoc9WGgCSEhXaPaDfhQaocl4cifcd4hLavcj;cbfaCcetfhKavcj;cbfaCci2fhYavcj;cbfaCfh8AcbhEaoc;ab6h3incbh5dnawTmbaPaEcd4fRbbh5kcbh8Eavcj;cbfh8Findndndndna5a8Ecet4ciGgoc9:fPdebdkaxaQ9RaC6mwdnaCTmbavcj;cbfa8EaC2faQaC;8qbbkaQaAfhQxdkaCTmeavcj;cbfa8EaC2fcbaC;8kbxekaxaQ9RaL6moaoclVcbawEhraQaLfhocbhidna3mbaxao9Rc;Gb6mbcbhlina8FalfhidndndndndndnaQalco4fRbbgqciGarfPDbedibledibkaipxbbbbbbbbbbbbbbbbpklbxlkaiaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaoclffa8JRb:q:W:cjbfhoxikaiaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaocwffa8JRb:q:W:cjbfhoxdkaiaopbbbpklbaoczfhoxekaiaopbbdaoRbbggcitpbi:q:G:cjbagRb:q:W:cjbggpsaoRbeg8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpklbagaocdffa8JRb:q:W:cjbfhokdndndndndndnaqcd4ciGarfPDbedibledibkaiczfpxbbbbbbbbbbbbbbbbpklbxlkaiczfaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaoclffa8JRb:q:W:cjbfhoxikaiczfaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaocwffa8JRb:q:W:cjbfhoxdkaiczfaopbbbpklbaoczfhoxekaiczfaopbbdaoRbbggcitpbi:q:G:cjbagRb:q:W:cjbggpsaoRbeg8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpklbagaocdffa8JRb:q:W:cjbfhokdndndndndndnaqcl4ciGarfPDbedibledibkaicafpxbbbbbbbbbbbbbbbbpklbxlkaicafaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaoclffa8JRb:q:W:cjbfhoxikaicafaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbagaocwffa8JRb:q:W:cjbfhoxdkaicafaopbbbpklbaoczfhoxekaicafaopbbdaoRbbggcitpbi:q:G:cjbagRb:q:W:cjbggpsaoRbeg8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpklbagaocdffa8JRb:q:W:cjbfhokdndndndndndnaqco4arfPDbedibledibkaic8Wfpxbbbbbbbbbbbbbbbbpklbxlkaic8Wfaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Ngicitpbi:q:G:cjbaiRb:q:W:cjbgipsaap5e9cjF;8;4;W;G;ab9:9cU1:Ngqcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbaiaoclffaqRb:q:W:cjbfhoxikaic8Wfaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Ngicitpbi:q:G:cjbaiRb:q:W:cjbgipsaap5e9cjF;8;4;W;G;ab9:9cU1:Ngqcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spklbaiaocwffaqRb:q:W:cjbfhoxdkaic8Wfaopbbbpklbaoczfhoxekaic8WfaopbbdaoRbbgicitpbi:q:G:cjbaiRb:q:W:cjbgipsaoRbegqcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpklbaiaocdffaqRb:q:W:cjbfhokalc;abfhialcjefaC0meaihlaxao9Rc;Fb0mbkkdnaiaC9pmbaici4hlinaxao9RcK6mwa8FaifhqdndndndndndnaQaico4fRbbalcoG4ciGarfPDbedibledibkaqpxbbbbbbbbbbbbbbbbpkbbxlkaqaopbblaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLgacdp:meaapmbzeHdOiAlCvXoQrLpxiiiiiiiiiiiiiiiip9oghpxiiiiiiiiiiiiiiiip8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spkbbagaoclffa8JRb:q:W:cjbfhoxikaqaopbbwaopbbbgaclp:meaapmbzeHdOiAlCvXoQrLpxssssssssssssssssp9oghpxssssssssssssssssp8Jgap5b9cjF;8;4;W;G;ab9:9cU1:Nggcitpbi:q:G:cjbagRb:q:W:cjbggpsaap5e9cjF;8;4;W;G;ab9:9cU1:Ng8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPahaap9spkbbagaocwffa8JRb:q:W:cjbfhoxdkaqaopbbbpkbbaoczfhoxekaqaopbbdaoRbbggcitpbi:q:G:cjbagRb:q:W:cjbggpsaoRbeg8Jcitpbi:q:G:cjbp9UpmbedilvorzHOACXQLpPpkbbagaocdffa8JRb:q:W:cjbfhokalcdfhlaiczfgiaC6mbkkaohQaoTmoka8FaCfh8Fa8Ecefg8Ecl9hmbkdndndndnawTmbazaEcd4fRbbglciGPlbedwbkaCTmdaXaEfhlavaEfpbdbh8Kcbhoinalavcj;cbfaofpblbg8La8Aaofpblbg8MpmbzeHdOiAlCvXoQrLg8NaKaofpblbgyaYaofpblbg8PpmbzeHdOiAlCvXoQrLgIpmbezHdiOAlvCXorQLgacep9Taapxeeeeeeeeeeeeeeeeghp9op9Hp9rgaa8Kp9Ug8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp9Ug8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp9Ug8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp9Ug8Kp9Abbbaladfgla8Ka8NaIpmwDKYqk8AExm35Ps8E8Fgacep9Taaahp9op9Hp9rgap9Ug8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp9Ug8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp9Ug8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp9Ug8Kp9Abbbaladfgla8Ka8La8MpmwKDYq8AkEx3m5P8Es8Fg8Laya8PpmwKDYq8AkEx3m5P8Es8Fg8MpmbezHdiOAlvCXorQLgacep9Taaahp9op9Hp9rgap9Ug8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp9Ug8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp9Ug8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp9Ug8Kp9Abbbaladfgla8Ka8La8MpmwDKYqk8AExm35Ps8E8Fgacep9Taaahp9op9Hp9rgap9Ughp9Abbbaladfglahaaaapmlvorlvorlvorlvorp9Ughp9AbbbaladfglahaaaapmwDqkwDqkwDqkwDqkp9Ughp9AbbbaladfglahaaaapmxmPsxmPsxmPsxmPsp9Ug8Kp9AbbbaladfhlaoczfgoaC6mbxikkaCTmeaXaEfhlavaEfpbdbh8Kcbhoinalavcj;cbfaofpblbg8La8Aaofpblbg8MpmbzeHdOiAlCvXoQrLg8NaKaofpblbgyaYaofpblbg8PpmbzeHdOiAlCvXoQrLgIpmbezHdiOAlvCXorQLgacep:neaapxebebebebebebebebghp9op:bep9rgaa8Kp:oeg8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp:oeg8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp:oeg8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp:oeg8Kp9Abbbaladfgla8Ka8NaIpmwDKYqk8AExm35Ps8E8Fgacep:neaaahp9op:bep9rgap:oeg8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp:oeg8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp:oeg8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp:oeg8Kp9Abbbaladfgla8Ka8La8MpmwKDYq8AkEx3m5P8Es8Fg8Laya8PpmwKDYq8AkEx3m5P8Es8Fg8MpmbezHdiOAlvCXorQLgacep:neaaahp9op:bep9rgap:oeg8Kp9Abbbaladfgla8Kaaaapmlvorlvorlvorlvorp:oeg8Kp9Abbbaladfgla8KaaaapmwDqkwDqkwDqkwDqkp:oeg8Kp9Abbbaladfgla8KaaaapmxmPsxmPsxmPsxmPsp:oeg8Kp9Abbbaladfgla8Ka8La8MpmwDKYqk8AExm35Ps8E8Fgacep:neaaahp9op:bep9rgap:oeghp9Abbbaladfglahaaaapmlvorlvorlvorlvorp:oeghp9AbbbaladfglahaaaapmwDqkwDqkwDqkwDqkp:oeghp9AbbbaladfglahaaaapmxmPsxmPsxmPsxmPsp:oeg8Kp9AbbbaladfhlaoczfgoaC6mbxdkkaCTmbaXaEfhrcbhocbalcl4gl9Rc8FGhiavaEfpbdbhhinaravcj;cbfaofpblbg8Ka8Aaofpblbg8LpmbzeHdOiAlCvXoQrLg8MaKaofpblbg8NaYaofpblbgypmbzeHdOiAlCvXoQrLg8PpmbezHdiOAlvCXorQLgaaip:Reaaalp:Tep9qgaahp9rghp9Abbbaradfgrahaaaapmlvorlvorlvorlvorp9rghp9AbbbaradfgrahaaaapmwDqkwDqkwDqkwDqkp9rghp9AbbbaradfgrahaaaapmxmPsxmPsxmPsxmPsp9rghp9Abbbaradfgraha8Ma8PpmwDKYqk8AExm35Ps8E8Fgaaip:Reaaalp:Tep9qgap9rghp9Abbbaradfgrahaaaapmlvorlvorlvorlvorp9rghp9AbbbaradfgrahaaaapmwDqkwDqkwDqkwDqkp9rghp9AbbbaradfgrahaaaapmxmPsxmPsxmPsxmPsp9rghp9Abbbaradfgraha8Ka8LpmwKDYq8AkEx3m5P8Es8Fg8Ka8NaypmwKDYq8AkEx3m5P8Es8Fg8LpmbezHdiOAlvCXorQLgaaip:Reaaalp:Tep9qgap9rghp9Abbbaradfgrahaaaapmlvorlvorlvorlvorp9rghp9AbbbaradfgrahaaaapmwDqkwDqkwDqkwDqkp9rghp9AbbbaradfgrahaaaapmxmPsxmPsxmPsxmPsp9rghp9Abbbaradfgraha8Ka8LpmwDKYqk8AExm35Ps8E8Fgaaip:Reaaalp:Tep9qgap9rghp9Abbbaradfgrahaaaapmlvorlvorlvorlvorp9rghp9AbbbaradfgrahaaaapmwDqkwDqkwDqkwDqkp9rghp9AbbbaradfgrahaaaapmxmPsxmPsxmPsxmPsp9rghp9AbbbaradfhraoczfgoaC6mbkkaEclfgEad6mbkdnaXavcjdf9hmbaAad2goTmbaOavcjdfao;8qbbkdnammbavaXaAcufad2fad;8qbbkaAaHfhHc9:hoaQhPaQmbxlkkaeTmbaDalfhrcbhocuhlinaralaD9RglfaD6mdasaeao9Raoasfae6Eaofgoae6mbkaial9RhPkcbc99axaP9RakSEhoxekc9:hokavcj;kbf8Kjjjjbaokwbz:bjjjbkpPesu8Jjjjjbc;ae9Rgv8Kjjjjbc9:hodnalaeci9UgrcHf6mbcuhoaiRbbgwc;WeGc;Ge9hmbawcsGgwce0mbavc;abfcFecje;8kbav9cu83iUav9cu83i8Wav9cu83iyav9cu83iaav9cu83iKav9cu83izav9cu83iwav9cu83ibaialfc9WfhDaicefgiarfhqdndnaeci9pmbaqhexekcmcsawceSEhkcbhxcbhmaqhecbhlcbhoindndnaiRbbgrc;Ve0mbavc;abfaoarcu7gPcl4fcsGcitfgwydlhsawydbhzdndnarcsGgwak9pmbavalaPfcsGcdtfydbaxawEhraxawTgHfhxxekdnaeaD9nmbc9:hoxokdndnawcsSmbcehHamawcetfcWfhrxekaecefhrae8SbbgwcFeGhPdndnawcu9mmbarhexekaecvfheaPcFbGhPcrhwdninar8SbbgHcFbGawtaPVhPaHcu9kmearcefhrawcrfgwc8J9hmbxdkkarcefhekcehHaPce4cbaPceG9R7amfhrkarhmkavc;abfaocitfgwarBdbawasBdlavalcdtfarBdbavc;abfaocefcsGcitfgwazBdbawarBdlaocdfhoaHalfhldnadcd9hmbabar87elabas87edabaz87ebabcofhbxdkabarBdwabasBdlabazBdbabcxfhbxekdnarcpe0mbavalaDarcsGfRbbgwcl4gP9RcsGcdtfydbaxcefgsaPEhravalaw9RcsGcdtfydbasaPTgzfgsawcsGgPEhwaPThPdndnadcd9hmbabaw87elabar87edabax87ebcohHxekabawBdwabarBdlabaxBdbcxhHkavalcdtfaxBdbavc;abfaocitfgOarBdbaOaxBdlavalcefglcsGcdtfarBdbavc;abfaocefcsGcitfgOawBdbaOarBdlavalazfglcsGcdtfawBdbavc;abfaocdfcsGcitfgraxBdbarawBdlaocifhoabaHfhbalaPfhlasaPfhxxekdnaeaD9nmbc9:hoxlkaxcbaeRbbgwEgHarc;:eSgrfhsawcsGhOdndnawcl4gAmbascefhzxekashzavalaA9RcsGcdtfydbhskdndnaOmbazcefhxxekazhxavalaw9RcsGcdtfydbhzkdndnarTmbaecefhrxekaecdfhrae8SbegPcFeGhwdnaPcu9kmbaecofhHawcFbGhwcrhedninar8SbbgPcFbGaetawVhwaPcu9kmearcefhraecrfgec8J9hmbkaHhrxekarcefhrkawce4cbawceG9R7amfgmhHkdndnaAcsSmbarhwxekarcefhwar8SbbgecFeGhPdnaecu9kmbarcvfhsaPcFbGhPcrhedninaw8SbbgrcFbGaetaPVhParcu9kmeawcefhwaecrfgec8J9hmbkashwxekawcefhwkaPce4cbaPceG9R7amfgmhskdndnaOcsSmbawhexekawcefheaw8SbbgrcFeGhPdnarcu9kmbawcvfhzaPcFbGhPcrhrdninae8SbbgwcFbGartaPVhPawcu9kmeaecefhearcrfgrc8J9hmbkazhexekaecefhekaPce4cbaPceG9R7amfgmhzkdndnadcd9hmbabaz87elabas87edabaH87ebcohrxekabazBdwabasBdlabaHBdbcxhrkavc;abfaocitfgwasBdbawaHBdlavalcdtfaHBdbavc;abfaocefcsGcitfgwazBdbawasBdlavalcefglcsGcdtfasBdbavc;abfaocdfcsGcitfgwaHBdbawazBdlavalaATaAcsSVfglcsGcdtfazBdbalaOTaOcsSVfhlaocifhoabarfhbkaocsGhoalcsGhlaicefgiaq6mbkkcbc99aeaDSEhokavc;aef8Kjjjjbaok:clevu8Jjjjjbcz9Rhvdnalaecvf9pmbc9:skdnaiRbbc;:eGc;qeSmbcuskav9cb83iwaicefhoaialfc98fhrdnaeTmbdnadcdSmbcbhwindnaoar6mbc9:skaocefhlao8SbbgicFeGhddndnaicu9mmbalhoxekaocvfhoadcFbGhdcrhidninal8SbbgDcFbGaitadVhdaDcu9kmealcefhlaicrfgic8J9hmbxdkkalcefhokabawcdtfadc8Etc8F91adcd47avcwfadceGcdtVglydbfgiBdbalaiBdbawcefgwae9hmbxdkkcbhwindnaoar6mbc9:skaocefhlao8SbbgicFeGhddndnaicu9mmbalhoxekaocvfhoadcFbGhdcrhidninal8SbbgDcFbGaitadVhdaDcu9kmealcefhlaicrfgic8J9hmbxdkkalcefhokabawcetfadc8Etc8F91adcd47avcwfadceGcdtVglydbfgi87ebalaiBdbawcefgwae9hmbkkcbc99aoarSEk;Toio97eue97aec98Ghedndnadcl9hmbaeTmecbhdinababpbbbgicKp:RecKp:Sep;6eglaicwp:RecKp:Sep;6ealp;Geaiczp:RecKp:Sep;6egvp;Gep;Kep;Legopxbbbbbbbbbbbbbbbbp:2egralpxbbbjbbbjbbbjbbbjgwp9op9rp;Keglpxbb;:9cbb;:9cbb;:9cbb;:9calalp;Meaoaop;Meavaravawp9op9rp;Keglalp;Mep;Kep;Kep;Jep;Negvp;Mepxbbn0bbn0bbn0bbn0grp;KepxFbbbFbbbFbbbFbbbp9oaipxbbbFbbbFbbbFbbbFp9op9qalavp;Mearp;Kecwp:RepxbFbbbFbbbFbbbFbbp9op9qaoavp;Mearp;Keczp:RepxbbFbbbFbbbFbbbFbp9op9qpkbbabczfhbadclfgdae6mbxdkkaeTmbcbhdinabczfgDaDpbbbgipxbbbbbbFFbbbbbbFFgwp9oabpbbbgoaipmbediwDqkzHOAKY8AEgvczp:Reczp:Sep;6eglaoaipmlvorxmPsCXQL358E8FpxFubbFubbFubbFubbp9op;6eavczp:Sep;6egvp;Gealp;Gep;Kep;Legipxbbbbbbbbbbbbbbbbp:2egralpxbbbjbbbjbbbjbbbjgqp9op9rp;Keglpxb;:FSb;:FSb;:FSb;:FSalalp;Meaiaip;Meavaravaqp9op9rp;Keglalp;Mep;Kep;Kep;Jep;Negvp;Mepxbbn0bbn0bbn0bbn0grp;KepxFFbbFFbbFFbbFFbbp9oaiavp;Mearp;Keczp:Rep9qgialavp;Mearp;KepxFFbbFFbbFFbbFFbbp9oglpmwDKYqk8AExm35Ps8E8Fp9qpkbbabaoawp9oaialpmbezHdiOAlvCXorQLp9qpkbbabcafhbadclfgdae6mbkkk;2ileue97euo97dnaec98GgiTmbcbheinabcKfpx:ji:1S:ji:1S:ji:1S:ji:1SabpbbbglabczfgvpbbbgopmlvorxmPsCXQL358E8Fgrczp:Segwpxibbbibbbibbbibbbp9qp;6egDp;NegqaDaDp;MegDaDp;KealaopmbediwDqkzHOAKY8AEgDczp:Reczp:Sep;6eglalp;MeaDczp:Sep;6egoaop;Mearczp:Reczp:Sep;6egrarp;Mep;Kep;Kep;Lepxbbbbbbbbbbbbbbbbp:4ep;Jep;Mepxbbn0bbn0bbn0bbn0gDp;KepxFFbbFFbbFFbbFFbbgkp9oaqaop;MeaDp;Keczp:Rep9qgoaqalp;MeaDp;Keakp9oaqarp;MeaDp;Keczp:Rep9qgDpmwDKYqk8AExm35Ps8E8Fglp5eawclp:RegqpEi:T:j83ibavalp5baqpEd:T:j83ibabcwfaoaDpmbezHdiOAlvCXorQLgDp5eaqpEe:T:j83ibabaDp5baqpEb:T:j83ibabcafhbaeclfgeai6mbkkkuee97dnadcd4ae2c98GgeTmbcbhdinababpbbbgicwp:Recwp:Sep;6eaicep:SepxbbjFbbjFbbjFbbjFp9opxbbjZbbjZbbjZbbjZp:Uep;Mepkbbabczfhbadclfgdae6mbkkk:Sodw97euaec98Ghedndnadcl9hmbaeTmecbhdinabpxbbuJbbuJbbuJbbuJabpbbbgicKp:TeglaicYp:Tep9qgvcdp:Teavp9qgvclp:Teavp9qgop;6ep;Negvaicwp:RecKp:SegraipxFbbbFbbbFbbbFbbbgwp9ogDp:Uep;6ep;Mepxbbn0bbn0bbn0bbn0gqp;Kecwp:RepxbFbbbFbbbFbbbFbbp9oavaDarp:Xeaiczp:RecKp:Segip:Uep;6ep;Meaqp;Keawp9op9qavaDaraip:Uep:Xep;6ep;Meaqp;Keczp:RepxbbFbbbFbbbFbbbFbp9op9qavaoalcep:Rep9oalpxebbbebbbebbbebbbp9op9qp;6ep;Meaqp;KecKp:Rep9qpkbbabczfhbadclfgdae6mbxdkkaeTmbcbhdinabczfgkpxbFu9hbFu9hbFu9hbFu9habpbbbglakpbbbgrpmlvorxmPsCXQL358E8Fgvczp:TegqavcHp:Tep9qgicdp:Teaip9qgiclp:Teaip9qgicwp:Teaip9qgop;6ep;NegialarpmbediwDqkzHOAKY8AEgDpxFFbbFFbbFFbbFFbbglp9ograDczp:Segwp:Ueavczp:Reczp:SegDp:Xep;6ep;Mepxbbn0bbn0bbn0bbn0gvp;Kealp9oaiarawaDp:Uep:Xep;6ep;Meavp;Keczp:Rep9qgwaiaoaqcep:Rep9oaqpxebbbebbbebbbebbbp9op9qp;6ep;Meavp;Keczp:ReaiaDarp:Uep;6ep;Meavp;Kealp9op9qgipmwDKYqk8AExm35Ps8E8FpkbbabawaipmbezHdiOAlvCXorQLpkbbabcafhbadclfgdae6mbkkk9teiucbcbydj:G:cjbgeabcifc98GfgbBdj:G:cjbdndnabZbcztgd9nmbcuhiabad9RcFFifcz4nbcuSmekaehikaikkxebcj:Gdklz:zbb",t=new Uint8Array([0,97,115,109,1,0,0,0,1,4,1,96,0,0,3,3,2,0,0,5,3,1,0,1,12,1,0,10,22,2,12,0,65,0,65,0,65,0,252,10,0,0,11,7,0,65,0,253,15,26,11]),i=new Uint8Array([32,0,65,2,1,106,34,33,3,128,11,4,13,64,6,253,10,7,15,116,127,5,8,12,40,16,19,54,20,9,27,255,113,17,42,67,24,23,146,148,18,14,22,45,70,69,56,114,101,21,25,63,75,136,108,28,118,29,73,115]);if(typeof WebAssembly!="object")return{supported:!1};var n=WebAssembly.validate(t)?o(e):o(r),a,s=WebAssembly.instantiate(n,{}).then(function(v){a=v.instance,a.exports.__wasm_call_ctors()});function o(v){for(var g=new Uint8Array(v.length),b=0;b<v.length;++b){var _=v.charCodeAt(b);g[b]=_>96?_-97:_>64?_-39:_+4}for(var w=0,b=0;b<v.length;++b)g[w++]=g[b]<60?i[g[b]]:(g[b]-60)*64+g[++b];return g.buffer.slice(0,w)}function l(v,g,b,_,w,T,P){var D=v.exports.sbrk,O=_+3&-4,B=D(O*w),V=D(T.length),G=new Uint8Array(v.exports.memory.buffer);G.set(T,V);var j=g(B,_,w,V,T.length);if(j==0&&P&&P(B,O,w),b.set(G.subarray(B,B+_*w)),D(B-D(0)),j!=0)throw new Error("Malformed buffer data: "+j)}var c={NONE:"",OCTAHEDRAL:"meshopt_decodeFilterOct",QUATERNION:"meshopt_decodeFilterQuat",EXPONENTIAL:"meshopt_decodeFilterExp",COLOR:"meshopt_decodeFilterColor"},h={ATTRIBUTES:"meshopt_decodeVertexBuffer",TRIANGLES:"meshopt_decodeIndexBuffer",INDICES:"meshopt_decodeIndexSequence"},u=[],d=0;function p(v){var g={object:new Worker(v),pending:0,requests:{}};return g.object.onmessage=function(b){var _=b.data;g.pending-=_.count,g.requests[_.id][_.action](_.value),delete g.requests[_.id]},g}function f(v){for(var g="self.ready = WebAssembly.instantiate(new Uint8Array(["+new Uint8Array(n)+"]), {}).then(function(result) { result.instance.exports.__wasm_call_ctors(); return result.instance; });self.onmessage = "+m.name+";"+l.toString()+m.toString(),b=new Blob([g],{type:"text/javascript"}),_=URL.createObjectURL(b),w=u.length;w<v;++w)u[w]=p(_);for(var w=v;w<u.length;++w)u[w].object.postMessage({});u.length=v,URL.revokeObjectURL(_)}function x(v,g,b,_,w){for(var T=u[0],P=1;P<u.length;++P)u[P].pending<T.pending&&(T=u[P]);return new Promise(function(D,O){var B=new Uint8Array(b),V=++d;T.pending+=v,T.requests[V]={resolve:D,reject:O},T.object.postMessage({id:V,count:v,size:g,source:B,mode:_,filter:w},[B.buffer])})}function m(v){var g=v.data;self.ready.then(function(b){if(!g.id)return self.close();try{var _=new Uint8Array(g.count*g.size);l(b,b.exports[g.mode],_,g.count,g.size,g.source,b.exports[g.filter]),self.postMessage({id:g.id,count:g.count,action:"resolve",value:_},[_.buffer])}catch(w){self.postMessage({id:g.id,count:g.count,action:"reject",value:w})}})}return{ready:s,supported:!0,useWorkers:function(v){f(v)},decodeVertexBuffer:function(v,g,b,_,w){l(a,a.exports.meshopt_decodeVertexBuffer,v,g,b,_,a.exports[c[w]])},decodeIndexBuffer:function(v,g,b,_){l(a,a.exports.meshopt_decodeIndexBuffer,v,g,b,_)},decodeIndexSequence:function(v,g,b,_){l(a,a.exports.meshopt_decodeIndexSequence,v,g,b,_)},decodeGltfBuffer:function(v,g,b,_,w,T){l(a,a.exports[h[w]],v,g,b,_,a.exports[c[T]])},decodeGltfBufferAsync:function(v,g,b,_,w){return u.length>0?x(v,g,b,h[_],c[w]):s.then(function(){var T=new Uint8Array(v*g);return l(a,a.exports[h[_]],T,v,g,b,a.exports[c[w]]),T})}}})();var zu=.32,Fu=[1.38,-1.32],Bu=.79,Gu=null,Ou=null;function Uc(r){return Ou||=(async()=>{let e;for(let o=0;!e;o++)try{let l=await fetch(r+"araba.bin");if(!l.ok)throw 0;e=await l.arrayBuffer()}catch{if(o>3)throw Ou=null,new Error("Araba açılamadı");await new Promise(c=>setTimeout(c,250))}await ba.ready;let t=new DataView(e).getUint32(0,!0),i=JSON.parse(new TextDecoder().decode(new Uint8Array(e,4,t))),n=4+t,a=[{},{}],s=([o,l])=>new Uint8Array(e,n+o,l);for(let o of i.parca){let l=new Uint8Array(o.n*8),c=new Uint8Array(o.n*4),h=new Uint8Array(o.i*o.b);ba.decodeVertexBuffer(l,o.n,8,s(o.v)),ba.decodeVertexBuffer(c,o.n,4,s(o.nn)),ba.decodeIndexBuffer(h,o.i,o.b,s(o.ix));let u=new Int16Array(l.buffer),d=new Float32Array(o.n*3),p=o.g[1]==="_",f=new at;for(let x=0;x<o.n;x++)d[x*3]=u[x*4]/32767*2.6-(p?Bu:0),d[x*3+1]=u[x*4+1]/32767*2.6-(p?zu:0),d[x*3+2]=u[x*4+2]/32767*2.6-(p?Fu[0]:0);f.setAttribute("position",new Tt(d,3)),f.setAttribute("normal",new ra(new na(new Int8Array(c.buffer),4),3,0,!0)),f.setIndex(new Tt(o.b===2?new Uint16Array(h.buffer):new Uint32Array(h.buffer),1)),f.computeBoundingSphere(),a[o.L][o.g]=f}Gu=a})()}var Vu="34 YLD 210",Dc=null,kc={};function Nc(r){r&&(Vu=r)}var Hu=(r,e)=>{let t=document.createElement("canvas");return t.width=r,t.height=e,t.getContext("2d")};function sm(r){if(kc[r])return kc[r];let e=Hu(512,112);e.fillStyle="#f4f6f8",e.beginPath(),e.roundRect(0,0,512,112,12),e.fill(),e.strokeStyle="#11151a",e.lineWidth=5,e.beginPath(),e.roundRect(3,3,506,106,10),e.stroke(),e.fillStyle="#1746b8",e.fillRect(6,6,46,100),e.fillStyle="#fff",e.font="700 26px Arial",e.textAlign="center",e.fillText("TR",29,96),e.fillStyle="#11151a",e.textBaseline="middle";let t=88;do e.font=`700 ${t}px Arial`;while(e.measureText(r).width>430&&t-- >30);e.fillText(r,282,60);let i=new On(e.canvas);return i.colorSpace=Vt,i.anisotropy=8,kc[r]=i}function om(){if(Dc)return Dc;let r=(i,n,a,s)=>new pt({color:i,metalness:n,roughness:a,...s}),e=Hu(128,256),t=e.createRadialGradient(64,64,4,64,64,62);return t.addColorStop(0,"rgba(0,0,0,.92)"),t.addColorStop(.6,"rgba(0,0,0,.72)"),t.addColorStop(1,"rgba(0,0,0,0)"),e.scale(1,2),e.fillStyle=t,e.fillRect(0,0,128,128),Dc={krom:r(13225683,.95,.16,{envMapIntensity:1.2}),siyah:r(723982,.1,.42),izgara:r(2237995,.7,.34),ic:r(1513499,0,.9),ayna:r(10465472,1,.04),stopic:r(9046542,.2,.25),sinyal:r(13129996,.1,.4),t_jant:r(12172996,.85,.26,{envMapIntensity:1.35}),t_lastik:r(1250326,0,.84),t_disk:r(7238262,.8,.42),golge:new At({map:new On(e.canvas),transparent:!0,depthWrite:!1,opacity:.8}),gg:new Ct(2.55,5.7).rotateX(-Math.PI/2),pg:new Ct(.52,.114),pk:new Rt(.55,.14,.02),ka:r(789775,0,.6)}}function xn(r,e={}){let t=om(),i=e.sade?1:0,n=Gu[i],a=new Ht,s=new Ht,o=e.lamp??1,l=new me(r),c=l.getHSL({}).l>.7,h=new pa({color:r,metalness:c?.05:.45,roughness:c?.32:.36,clearcoat:1,clearcoatRoughness:.03,envMapIntensity:1.12,side:ei}),u=new pa({color:329481,metalness:0,roughness:.03,transparent:!0,opacity:e.sade?.93:.74,envMapIntensity:1.7,clearcoat:1,clearcoatRoughness:.02,side:ei,depthWrite:!1}),d=new pt({color:10226192,metalness:0,roughness:.1,transparent:!0,opacity:.88,emissive:16717074,side:ei}),p=new pt({color:15134197,metalness:.6,roughness:.12,emissive:14674687,emissiveIntensity:.6+o*2.6}),f={...t,boya:h,cam:u,stop:d,far:p};for(let _ in n)if(_[1]!=="_"){let w=new Oe(n[_],f[_]);w.castShadow=_==="boya"||_==="cam",_==="cam"&&(w.renderOrder=3),s.add(w)}let x=new pt({map:sm(e.ben?Vu:"34 TR 2210"),roughness:.5,metalness:0});for(let[_,w,T,P]of[[.385,2.335,0,-.03],[.8,-2.262,Math.PI,.13]]){let D=new Ht,O=new Oe(t.pg,x),B=new Oe(t.pk,t.ka);O.position.z=.0115,D.add(O,B),D.position.set(0,_,w),D.rotation.order="YXZ",D.rotation.y=T,D.rotation.x=P,s.add(D)}a.add(s);let m=[];for(let _ of Fu)for(let w of[1,-1]){let T=new Ht,P=new Ht,D=new Ht;for(let O of["t_lastik","t_jant","t_disk"])n[O]&&D.add(new Oe(n[O],t[O]));w<0&&(D.rotation.y=Math.PI),P.add(D),T.add(P),T.position.set(Bu*w,zu,_),a.add(T),m.push({w:T,s:P,f:_>0})}let v=new Oe(t.gg,t.golge);v.position.y=.014,v.renderOrder=2,a.add(v);let g=0,b=.25+o*.9;return d.emissiveIntensity=b,a.userData={mat:h,tilt:s,wheels:m,u:{brake:{get value(){return g},set value(_){_!==g&&(g=_,d.emissiveIntensity=_?5.5:b)}}}},a}function Ks(r,e=!1){let t=r[0].index!==null,i=new Set(Object.keys(r[0].attributes)),n=new Set(Object.keys(r[0].morphAttributes)),a={},s={},o=r[0].morphTargetsRelative,l=new at,c=0;for(let h=0;h<r.length;++h){let u=r[h],d=0;if(t!==(u.index!==null))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". All geometries must have compatible attributes; make sure index attribute exists among all geometries, or in none of them."),null;for(let p in u.attributes){if(!i.has(p))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+'. All geometries must have compatible attributes; make sure "'+p+'" attribute exists among all geometries, or in none of them.'),null;a[p]===void 0&&(a[p]=[]),a[p].push(u.attributes[p]),d++}if(d!==i.size)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". Make sure all geometries have the same number of attributes."),null;if(o!==u.morphTargetsRelative)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". .morphTargetsRelative must be consistent throughout all geometries."),null;for(let p in u.morphAttributes){if(!n.has(p))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+".  .morphAttributes must be consistent throughout all geometries."),null;s[p]===void 0&&(s[p]=[]),s[p].push(u.morphAttributes[p])}if(e){let p;if(t)p=u.index.count;else if(u.attributes.position!==void 0)p=u.attributes.position.count;else return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+h+". The geometry must have either an index or a position attribute"),null;l.addGroup(c,p,h),c+=p}}if(t){let h=0,u=[];for(let d=0;d<r.length;++d){let p=r[d].index;for(let f=0;f<p.count;++f)u.push(p.getX(f)+h);h+=r[d].attributes.position.count}l.setIndex(u)}for(let h in a){let u=qu(a[h]);if(!u)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed while trying to merge the "+h+" attribute."),null;l.setAttribute(h,u)}for(let h in s){let u=s[h][0].length;if(u===0)break;l.morphAttributes=l.morphAttributes||{},l.morphAttributes[h]=[];for(let d=0;d<u;++d){let p=[];for(let x=0;x<s[h].length;++x)p.push(s[h][x][d]);let f=qu(p);if(!f)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed while trying to merge the "+h+" morphAttribute."),null;l.morphAttributes[h].push(f)}}return l}function qu(r){let e,t,i,n=-1,a=0;for(let c=0;c<r.length;++c){let h=r[c];if(e===void 0&&(e=h.array.constructor),e!==h.array.constructor)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.array must be of consistent array types across matching attributes."),null;if(t===void 0&&(t=h.itemSize),t!==h.itemSize)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.itemSize must be consistent across matching attributes."),null;if(i===void 0&&(i=h.normalized),i!==h.normalized)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.normalized must be consistent across matching attributes."),null;if(n===-1&&(n=h.gpuType),n!==h.gpuType)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.gpuType must be consistent across matching attributes."),null;a+=h.count*t}let s=new e(a),o=new Tt(s,t,i),l=0;for(let c=0;c<r.length;++c){let h=r[c];if(h.isInterleavedBufferAttribute){let u=l/t;for(let d=0,p=h.count;d<p;d++)for(let f=0;f<t;f++){let x=h.getComponent(d,f);o.setComponent(d+u,f,x)}}else s.set(h.array,l);l+=h.count*t}return n!==void 0&&(o.gpuType=n),o}var Js=7,gt=()=>(Js=Js*16807%2147483647,Js/2147483647),we=(r,e)=>r+(e-r)*gt(),Fi=(r,e)=>{let t=document.createElement("canvas");return t.width=r,t.height=e,t.getContext("2d")},en=(r,e=1,t=0)=>{let i=new On(r.canvas);return i.anisotropy=8,e&&(i.colorSpace=Vt),t&&(i.wrapS=i.wrapT=kn),i},Ys=(r,e)=>{let t=Math.sin(r*127.1+e*311.7)*43758.5453;return t-Math.floor(t)},_a=(r,e)=>{let t=Math.floor(r),i=Math.floor(e),n=r-t,a=e-i,s=n*n*(3-2*n),o=a*a*(3-2*a);return(Ys(t,i)*(1-s)+Ys(t+1,i)*s)*(1-o)+(Ys(t,i+1)*(1-s)+Ys(t+1,i+1)*s)*o},Er=(r,e)=>_a(r,e)*.5+_a(r*2.1,e*2.1)*.27+_a(r*4.3,e*4.3)*.14+_a(r*9,e*9)*.09,xa=gi.smoothstep,hi={};async function Wu(r,e,t,i){let n=e.ad==="Tokyo",a=e.ad==="Ege sahili",s=e.ad==="Kar geçidi"||t==="kar"&&!n&&!a,o=["asfn",s?"karz":"asf"];i!=="gece"&&o.push(t!=="acik"?"g_bulut":i==="aksam"?"g_aksam2":"g_gunduz"),n||o.push(...s?["fidk","kaya"]:a?["kuru","yes","kaya","ada","fidan","otk"]:["orm","yes","kaya","camb","fidan","jak",i==="aksam"?"otk":"ot"]);let l=new Os;await Promise.all(o.filter(c=>!hi[c]).map(async c=>{let h;for(let u=0;!h;u++)try{h=await l.loadAsync(r+c+".webp")}catch{if(u>3)throw new Error("Görsel açılamadı: "+c);await new Promise(p=>setTimeout(p,200*(u+1)))}h.anisotropy=8,(!/n$/.test(c)||c==="fidan")&&(h.colorSpace=Vt),c[1]==="_"?(h.generateMipmaps=!1,h.minFilter=wi,h.wrapS=kn):h.wrapS=h.wrapT=kn,hi[c]=h}))}function lm(r){let e=Fi(64,1),t=r.image;e.drawImage(t,0,t.height*.915,t.width,t.height*.03,0,0,64,1);let i=e.getImageData(0,0,64,1).data,n=0,a=0,s=0;for(let o=0;o<256;o+=4)n+=i[o],a+=i[o+1],s+=i[o+2];return new me().setRGB(n/16320,a/16320,s/16320,Vt)}var ui={tokyo:{ad:"Tokyo",alt:"Neon sokaklar",w:14,lanes:4,seed:11,R:430,hill:0,saat:"gece",hava:"yagmur"},orman:{ad:"Orman yolu",alt:"Çamların arasında",w:9,lanes:2,seed:23,R:470,hill:16,saat:"aksam",hava:"acik"},sahil:{ad:"Ege sahili",alt:"Deniz kenarı",w:9.5,lanes:2,seed:37,R:520,hill:6,saat:"gunduz",hava:"acik"},kar:{ad:"Kar geçidi",alt:"Dağ yolu",w:9,lanes:2,seed:51,R:450,hill:20,saat:"gunduz",hava:"kar"}},ya={gunduz:"Gündüz",aksam:"Gün batımı",gece:"Gece"};function cm(r){Js=r.seed*7919;let e=13,t=[];for(let v=0;v<e;v++){let g=v/e*Math.PI*2,b=r.R*we(.72,1.28);t.push(new E(Math.cos(g)*b,0,Math.sin(g)*b*1.12))}let i=new oa(t,!0,"catmullrom",.5);i.arcLengthDivisions=1200;let n=i.getLength(),a=Math.round(n/2.5),s=[],o=[],l=[];for(let v=0;v<a;v++){let g=v/a,b=i.getPointAt(g),_=g*Math.PI*2;b.y=r.hill*(.5*Math.sin(_*2+1)+.3*Math.sin(_*5)+.2*Math.sin(_*3+2)),s.push(b),o.push(i.getTangentAt(g))}for(let v=0;v<a;v++){let g=o[v],b=o[(v+1)%a];l.push(Math.asin(gi.clamp(g.z*b.x-g.x*b.z,-1,1))/(n/a))}let c=l.map((v,g)=>{let b=0;for(let _=-4;_<=4;_++)b+=l[(g+_+a)%a];return b/9}),h={L:n,N:a,P:s,Tn:o,K:c,W:r.w,d:n/a,yaw:0,k:0,pitch:0};h.at=(v,g=0,b=new E)=>{v=(v%n+n)%n;let _=v/h.d,w=Math.floor(_)%a,T=(w+1)%a,P=_-Math.floor(_),D=s[w],O=s[T],B=o[w],V=o[T],G=B.x+(V.x-B.x)*P,j=B.z+(V.z-B.z)*P;return b.set(D.x+(O.x-D.x)*P-j*g,D.y+(O.y-D.y)*P,D.z+(O.z-D.z)*P+G*g),h.yaw=Math.atan2(G,j),h.k=c[w],h.pitch=Math.atan2(O.y-D.y,h.d),b};let u=420,d=6.2,p=u*d/2,f=new Int32Array(u*u).fill(-1),x=new Float32Array(u*u).fill(1e12),m=(v,g,b,_)=>{if(_<0)return;let w=(g+.5)*d-p,T=(b+.5)*d-p,P=(s[_].x-w)**2+(s[_].z-T)**2;P<x[v]&&(x[v]=P,f[v]=_)};s.forEach((v,g)=>{let b=Math.floor((v.x+p)/d),_=Math.floor((v.z+p)/d);for(let w=-1;w<2;w++)for(let T=-1;T<2;T++)m((_+T)*u+b+w,b+w,_+T,g)});for(let v=0;v<2;v++){for(let g=0;g<u;g++)for(let b=0;b<u;b++){let _=g*u+b;b&&m(_,b,g,f[_-1]),g&&(m(_,b,g,f[_-u]),b&&m(_,b,g,f[_-u-1]),b<u-1&&m(_,b,g,f[_-u+1]))}for(let g=u-1;g>=0;g--)for(let b=u-1;b>=0;b--){let _=g*u+b;b<u-1&&m(_,b,g,f[_+1]),g<u-1&&(m(_,b,g,f[_+u]),b&&m(_,b,g,f[_+u-1]),b<u-1&&m(_,b,g,f[_+u+1]))}}return h.near=(v,g)=>{let b=Math.max(0,Math.min(u-1,Math.floor((v+p)/d))),_=Math.max(0,Math.min(u-1,Math.floor((g+p)/d))),w=f[_*u+b],T=1e12,P=0;for(let D=-4;D<=4;D++){let O=(w+D+a)%a,B=(s[O].x-v)**2+(s[O].z-g)**2;B<T&&(T=B,P=O)}return[Math.sqrt(T),P]},h}function Ar(r,e,t,i,n,a=i){let s=[],o=[],l=[],c=new E;for(let u=0;u<=r.N;u++){let d=u*r.d;if(r.at(d,e,c),s.push(c.x,c.y+i,c.z),r.at(d,t,c),s.push(c.x,c.y+a,c.z),o.push(0,d/n,1,d/n),u<r.N){let p=u*2;l.push(p,p+1,p+2,p+1,p+3,p+2)}}let h=new at;return h.setAttribute("position",new Ie(s,3)),h.setAttribute("uv",new Ie(o,2)),h.setIndex(l),h.computeVertexNormals(),h}function hm(r,e){var l;let n=Fi(1024,1024),a=Fi(1024,1024),s=c=>c/r.w*1024;n.fillStyle=e?"#8f979f":"#2b2d31",n.fillRect(0,0,1024,1024),a.fillStyle="#fff",a.fillRect(0,0,1024,1024);let o=(l=hi[e?"karz":"asf"])==null?void 0:l.image;if(o){for(let c=0;c<3;c++)for(let h=0;h<3;h++)n.drawImage(o,c*1024/3,h*1024/3,1024/3+1,1024/3+1);n.fillStyle=e?"rgba(226,232,240,.62)":"rgba(58,59,62,.38)",n.fillRect(0,0,1024,1024)}for(let c=0;c<26;c++){let h=gt()*1024,u=gt()*1024,d=we(60,220),p=n.createRadialGradient(h,u,0,h,u,d),f=e?90:gt()<.5?20:120;p.addColorStop(0,`rgba(${f},${f},${f+3},.10)`),p.addColorStop(1,`rgba(${f},${f},${f+3},0)`),n.fillStyle=p,n.fillRect(0,0,1024,1024)}for(let c=0;c<r.lanes;c++)for(let h of[-.78,.78]){let u=(c+.5)/r.lanes*1024+s(h),d=n.createLinearGradient(u-34,0,u+34,0),p=e?"60,66,74":"12,13,15";d.addColorStop(0,`rgba(${p},0)`),d.addColorStop(.5,`rgba(${p},${e?.72:.26})`),d.addColorStop(1,`rgba(${p},0)`),n.fillStyle=d,n.fillRect(u-34,0,68,1024)}if(n.fillStyle=e?"rgba(255,255,255,.35)":"#dfe3e6",n.fillRect(s(.45),0,s(.14),1024),n.fillRect(1024-s(.59),0,s(.14),1024),r.lanes===2)n.fillStyle="#e2e6e8",e&&(n.globalAlpha=.4),n.fillRect(1024/2-s(.2),0,s(.12),1024),n.fillRect(1024/2+s(.08),0,s(.12),1024),n.globalAlpha=1;else for(let c=1;c<r.lanes;c++){let h=c/r.lanes*1024;n.fillStyle="#e8eaec",c===r.lanes/2?(n.fillRect(h-s(.17),0,s(.1),1024),n.fillRect(h+s(.07),0,s(.1),1024)):n.fillRect(h-s(.07),0,s(.14),1024*.42)}if(!e)for(let c=0;c<9e3;c++){let h=we(40,90);n.fillStyle=`rgba(${h},${h},${h},.5)`,n.fillRect(gt()*1024,gt()*1024,we(1,3),we(1,3))}for(let c=0;c<46;c++){let h=gt()*1024,u=gt()*1024,d=we(40,190),p=a.createRadialGradient(0,0,0,0,0,d);p.addColorStop(0,"rgba(30,30,30,.9)"),p.addColorStop(1,"rgba(30,30,30,0)"),a.save(),a.translate(h,u),a.scale(.5,1.6),a.fillStyle=p,a.fillRect(-d,-d,2*d,2*d),a.restore()}return[en(n,1,1),en(a,0,1)]}var Oc='"Yu Gothic","Noto Sans CJK JP",sans-serif';function ju(r,e,t,i,n){let a=cm(e),s=new Ht,o=[];r.add(s);let l=e.ad==="Tokyo",c=e.ad==="Ege sahili",h=e.ad==="Kar geçidi",u=t==="yagmur",d=h||t==="kar"&&!l&&!c,p=i==="gece",f={gunduz:{t:3110088,h:12573938,s:16774111,i:3.1,a:1,e:46,z:215},aksam:{t:3496092,h:16758903,s:16756838,i:5.2,a:1.15,e:17,z:232},gece:{t:330004,h:l?3810384:1385276,s:10336511,i:l?.25:.55,a:l?.42:.34,e:42,z:200}}[i],x={acik:0,bulut:.45,yagmur:.62,sis:.75,kar:.6}[t],m=new me(p?l?1841200:1120806:i==="aksam"?12032658:11187904),v=new me(f.t).lerp(m,x),g=new me(f.h).lerp(m,x),b=new E().setFromSphericalCoords(1,gi.degToRad(90-f.e),gi.degToRad(f.z)),_=hi[p?"":t!=="acik"?"g_bulut":i==="aksam"?"g_aksam2":"g_gunduz"],w=p?1:t==="sis"?.95:t!=="acik"?i==="aksam"?.55:.8:i==="aksam"?.62:1;if(_){let ce=lm(_);t!=="acik"&&ce.lerp(m,.5),g.copy(ce).multiplyScalar(w),i==="aksam"&&g.multiply(new me(1.22,.82,.6))}let T=t==="acik"&&i==="aksam"?new E().setFromSphericalCoords(1,gi.degToRad(85),gi.degToRad(f.z)):b,P=_?new Oe(new bn(2600,48,24),new Kt({side:Sr,depthWrite:!1,fog:!1,uniforms:{m:{value:_},b:{value:g},s:{value:T},sc:{value:new me(f.s)},q:{value:new E(Math.atan2(b.z,b.x),t!=="acik"?.467:i==="aksam"?.612:.595,w)},wr:{value:i==="aksam"?new E(1.22,.8,.56):new E(1,1,1)},g:{value:1-x},y:{value:t==="sis"?.5:t==="kar"?.22:.035}},vertexShader:"varying vec3 d;void main(){d=position;gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);}",fragmentShader:`varying vec3 d;uniform sampler2D m;uniform vec3 b,s,sc,q,wr;uniform float g,y;
void main(){vec3 v=normalize(d);float e=asin(clamp(v.y,-1.,1.))*57.29578;vec2 u=vec2((atan(v.z,v.x)-q.x)/6.2831853+q.y,1.-(90.-max(e,-2.))/93.6);
vec3 c=texture2D(m,u).rgb;c=mix(vec3(dot(c,vec3(.3,.6,.1))),c,.88);c=c*(.85+.9*c*c)*q.z;float k=max(dot(v,s),0.);
c*=mix(vec3(1.),wr,smoothstep(.75,.0,v.y));c+=sc*(pow(k,1800.)*26.+pow(k,220.)*1.6+pow(k,18.)*.16)*g;c=mix(b,c,smoothstep(-.012,y,v.y));gl_FragColor=vec4(c,1.);
#include <tonemapping_fragment>
#include <colorspace_fragment>
}`})):new Oe(new bn(2600,48,24),new Kt({side:Sr,depthWrite:!1,fog:!1,uniforms:{a:{value:v},b:{value:g},s:{value:b},sc:{value:new me(f.s)},n:{value:p?1:0},c:{value:t==="acik"?.45:t==="bulut"?1:.9},g:{value:1-x}},vertexShader:"varying vec3 d;void main(){d=position;gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.);}",fragmentShader:`varying vec3 d;uniform vec3 a,b,s,sc;uniform float n,c,g;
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
}`}));r.add(P),o.push((ce,de)=>P.position.set(de.x,0,de.z)),r.fog=new Ms(g.clone().multiplyScalar(p?.75:.96),{acik:l?.0011:85e-5,bulut:.0012,yagmur:.0021,sis:.0085,kar:.0042}[t]),r.add(new zs(g.clone().lerp(new me(16777215),.35),new me(l?2760752:d?12109008:4868660),f.a*(_?.55:1.25)));let D=new Mr(f.s,f.i*(1-x*.82)),O=D.shadow.camera;D.castShadow=!0,D.shadow.mapSize.set(2048,2048),O.left=-62,O.right=62,O.top=62,O.bottom=-62,O.far=420,D.shadow.bias=-4e-4,D.shadow.normalBias=.05,r.add(D,D.target),o.push((ce,de,S)=>{D.target.position.copy(S),D.position.copy(S).addScaledVector(b,190)});{let ce=new $i,de=new Oe(new vn(2500,24),new At({color:l?657936:d?12963542:p?329482:3620908}));if(ce.add(new Oe(P.geometry,P.material)),de.rotation.x=-Math.PI/2,de.position.y=-3,ce.add(de),l)for(let I=0;I<70;I++){let L=we(0,6.28),C=new Oe(new Rt(we(3,10),we(2,22),we(3,10)),new At({color:new me().setHSL([.92,.55,.08,.62,.75][I%5],.9,.55).multiplyScalar(we(1.5,5)*(p?1:.15))}));C.position.set(Math.cos(L)*60,we(3,34),Math.sin(L)*60),ce.add(C)}let S=new gn(n),y=S.fromScene(ce,.02,.1,3e3);S.dispose(),ce.traverse(I=>{var L,C;(L=I.geometry)==null||L.dispose(),(C=I.material)==null||C.dispose()}),r.environment=y.texture,r.userData.ort=y,r.environmentIntensity=p?l?.75:.5:i==="aksam"?1.05:.95}let B=(ce,de,S)=>{let y=hi[ce].clone();return y.repeat.set(de,S),y.needsUpdate=!0,y},[V,G]=hm(e,d),j=new Oe(Ar(a,-e.w/2,e.w/2,0,e.w),new pt({map:V,roughnessMap:u?G:null,normalMap:hi.asfn?B("asfn",3,3):null,normalScale:new le(u?.25:.8,u?.25:.8),roughness:u?.42:.88,metalness:u?.12:0,color:u?9409434:d?16777215:new me(1.12,1.12,1.14),envMapIntensity:u?1.5:.8,transparent:u&&l,opacity:u&&l?.8:1}));j.receiveShadow=!0,j.renderOrder=1,s.add(j);let q=new We,te=new oi,ie=new E,ue=new E,oe=new ci,ne=new E,Pe=(ce,de)=>{let S=new Map;for(let y of ce){let I=Math.floor(y[0]/de),L=Math.floor(y[2]/de),C=I+","+L;S.has(C)||S.set(C,[[],(I+.5)*de,(L+.5)*de]),S.get(C)[0].push(y)}return S.values()},ee=(ce,de,S,y=1)=>{let I=new aa(ce,de,S.length);return S.forEach((L,C)=>{q.compose(ue.set(L[0],L[1],L[2]),te.setFromEuler(oe.set(0,L[3]||0,0)),ie.set(L[4]??1,L[5]??L[4]??1,L[6]??L[4]??1)),I.setMatrixAt(C,q),L.c&&I.setColorAt(C,L.c)}),I.castShadow=I.receiveShadow=!!y,I.frustumCulled=!1,s.add(I),I};l?pe():Te();function pe(){let ce=new Ht;ce.scale.y=-1,u&&s.add(ce);let de=re=>{if(u){let Y=re.clone();Y.castShadow=Y.receiveShadow=!1,ce.add(Y)}return re},S=new Oe(new vn(1500,40),new pt({color:789521,roughness:.7}));S.rotation.x=-Math.PI/2,S.position.y=u?-200:-.12,s.add(S);let y=Fi(128,128);y.fillStyle="#45474e",y.fillRect(0,0,128,128),y.strokeStyle="#30323a",y.lineWidth=3,y.strokeRect(0,0,64,64),y.strokeRect(64,64,64,64);let I=en(y,1,1);I.repeat.set(3,1);for(let re of[1,-1]){let Y=e.w/2*re,N=(e.w/2+6)*re,J=new Oe(Ar(a,Math.min(Y,N),Math.max(Y,N),.16,3),new pt({map:I,roughness:u?.32:.8}));J.receiveShadow=!0,s.add(J),s.add(new Oe(Ar(a,Y,Y+.001,0,3,.16),new pt({color:9277591,side:ei})));for(let ve of[.55,.9])s.add(new Oe(Ar(a,re*(e.w/2+.45),re*(e.w/2+.45)+.001,ve,4,ve+.07),new pt({color:13225684,metalness:.6,roughness:.35,side:ei})))}let L=[0,1,2].map(re=>{let Y=Fi(512,512),N=[10,8,14][re],J=[16,12,18][re];Y.fillStyle="#000",Y.fillRect(0,0,512,512);for(let ve=0;ve<N;ve++)for(let Re=0;Re<J;Re++){if(gt()<(re===2?.42:.55))continue;let Ce=512/N,ye=512/J,be=gt()<.7?we(32,48):gt()<.6?we(195,215):we(300,335),k=ve*Ce+Ce*.14,ge=Re*ye+ye*.2,Ze=Ce*(re===1?.8:.72),Fe=ye*.55,qt=we(.22,.95),Lt=we(35,80),rt=we(50,74),Zt=Y.createLinearGradient(0,ge,0,ge+Fe);Zt.addColorStop(0,`hsla(${be},${Lt}%,${rt+12}%,${qt})`),Zt.addColorStop(1,`hsla(${be},${Lt}%,${rt-26}%,${qt*.8})`),Y.fillStyle=Zt,Y.fillRect(k,ge,Ze,Fe),Y.fillStyle="rgba(0,0,0,.5)",gt()<.5&&Y.fillRect(k,ge,Ze*we(.15,.4),Fe),gt()<.35&&Y.fillRect(k,ge,Ze,Fe*we(.2,.5)),Y.fillStyle="#000",Y.fillRect(k+Ze*.48,ge,2,Fe),Y.fillRect(k,ge+Fe*.7,Ze,1.5)}return en(Y,1,1)}),C=[[],[],[]],U=[],M=(re,Y,N)=>a.near(re,Y)[0]>e.w/2+5+N;for(let re=0;re<a.L;){let Y=we(11,22);for(let N of[1,-1])for(let J=0;J<3;J++){let ve=we(12,20),Re=e.w/2+6.4+ve/2+J*24;a.at(re+J*6,N*Re,ne);let Ce=a.yaw;if(!M(ne.x,ne.z,ve*.45))continue;let ye=J===0?we(11,34):J===1?we(26,70):we(48,130);C[Math.floor(gt()*3)].push([ne.x,ye/2,ne.z,Ce,ve,ye,Y*.94]),J===0&&U.push([re,N,ye,Y])}re+=Y}C.forEach((re,Y)=>{let N=new pt({color:[1776935,2302251,1448482][Y],roughness:.55,metalness:.25,emissive:16777215,emissiveMap:L[Y],emissiveIntensity:p?1.15:.05});p||N.color.multiplyScalar(6),N.onBeforeCompile=J=>{J.vertexShader=J.vertexShader.replace("#include <uv_vertex>",`#include <uv_vertex>
vec3 sc=vec3(length(instanceMatrix[0].xyz),length(instanceMatrix[1].xyz),length(instanceMatrix[2].xyz));vec2 bu=abs(normal.x)>.5?vec2(position.z*sc.z,position.y*sc.y):vec2(position.x*sc.x,position.y*sc.y);
float sd=fract(sin(dot(instanceMatrix[3].xz,vec2(12.9,78.2)))*43758.5);vEmissiveMapUv=abs(normal.y)>.5?vec2(0.):(bu/vec2(21.,37.)+floor(sd*vec2(9.,7.))/vec2(10.,16.));`)},de(ee(new Rt(1,1,1),N,re))});let R=Fi(2048,1024);for(let re=0;re<8;re++){let Y=[350,24,200,42,205,0,300,160][re],N=re%2*1024,J=(re>>1)*256,ve=[1,0,1,0,1,0,1,0][re],Re=R.createLinearGradient(0,J+70,0,J+256);R.save(),R.beginPath(),R.rect(N,J,1024,256),R.clip(),Re.addColorStop(0,ve?"#cfe0ea":"#e8b878"),Re.addColorStop(.55,ve?"#8fa3b0":"#a8713a"),Re.addColorStop(1,"#2a1c14"),R.fillStyle=Re,R.fillRect(N,J+60,1024,196);for(let be=0;be<3;be++){let k=J+118+be*34;R.fillStyle="rgba(30,20,14,.55)",R.fillRect(N,k+22,1024,4);for(let ge=N+6;ge<N+1020;){let Ze=we(7,20),Fe=we(10,21);R.fillStyle=`hsla(${we(0,360)},${we(25,70)}%,${we(28,62)}%,.8)`,R.fillRect(ge,k+22-Fe,Ze,Fe),ge+=Ze+we(1,5)}}for(let be=0;be<7;be++){let k=N+we(20,1e3),ge=we(.85,1.1);R.fillStyle=`rgba(12,9,12,${we(.7,.95)})`,R.beginPath(),R.ellipse(k,J+142,8*ge,10*ge,0,0,7),R.fill(),R.beginPath(),R.roundRect(k-16*ge,J+153,32*ge,110,11),R.fill()}for(let be=0;be<5;be++)R.fillStyle="rgba(255,250,235,.9)",R.fillRect(N+90+be*205,J+72,70,5);R.fillStyle="#0c0d11";for(let be=0;be<=6;be++)R.fillRect(N+be*170-4,J+60,8,196);R.fillRect(N,J+238,1024,18),R.fillStyle="rgba(255,255,255,.05)";for(let be=0;be<6;be++)R.beginPath(),R.moveTo(N+be*170+40,J+60),R.lineTo(N+be*170+90,J+60),R.lineTo(N+be*170+40,J+256),R.lineTo(N+be*170-10,J+256),R.fill();let Ce=R.createLinearGradient(0,J,0,J+62);Ce.addColorStop(0,`hsl(${Y},80%,44%)`),Ce.addColorStop(1,`hsl(${Y},85%,30%)`),R.fillStyle=Ce,R.fillRect(N,J,1024,62),R.fillStyle=`hsl(${Y},90%,72%)`,R.fillRect(N,J+58,1024,4),R.fillStyle="#fff",R.font="800 46px "+Oc,R.textAlign="center",R.textBaseline="middle";let ye=["ラーメン","居酒屋","コンビニ","喫茶店","薬局","焼肉","カラオケ","本屋"][re];R.fillText(ye,N+300,J+32),R.font="700 26px Arial",R.fillText(["RAMEN 24H","IZAKAYA","MART 24","COFFEE","DRUG STORE","YAKINIKU","KARAOKE","BOOKS"][re],N+740,J+33),R.restore()}let z=re=>a.yaw+(re>0?Math.PI/2:-Math.PI/2),$=e.w/2+6.4,F=new At({map:en(R),color:p?16777215:10068136});F.onBeforeCompile=re=>{re.vertexShader=re.vertexShader.replace("#include <uv_vertex>",`#include <uv_vertex>
float sd=floor(fract(sin(dot(instanceMatrix[3].xz,vec2(12.9,78.2)))*43758.5)*8.);vMapUv=vec2((uv.x+mod(sd,2.))/2.,1.-(1.-uv.y+floor(sd/2.))/4.);`)},de(ee(new Ct(1,1),F,U.map(re=>(a.at(re[0],re[1]*($-.06),ne),[ne.x,2.16,ne.z,z(re[1]),re[3]*.92,4,1])),0));let Q=["東京","ラーメン","カラオケ","ホテル","寿司","居酒屋","薬","ゲーム","銀座","焼肉","渋谷","喫茶"],K=Fi(1536,512);Q.forEach((re,Y)=>{let N=[345,190,48,320,12,210,130,280,50,0,175,30][Y],J=Y*128,ve=Y%3===0,Re=re.length,Ce=Math.min(100,470/Re);K.fillStyle="#0a0a12",K.fillRect(J,0,128,512),K.fillStyle=ve?`hsl(${N},90%,46%)`:"#0d0d16",K.fillRect(J+6,6,116,500),K.strokeStyle=`hsl(${N},100%,65%)`,K.lineWidth=7,K.strokeRect(J+9,9,110,494),K.fillStyle=ve?"#fff":`hsl(${N},100%,70%)`,K.font=`800 ${Ce}px ${Oc}`,K.textAlign="center",K.textBaseline="middle",[...re].forEach((ye,be)=>K.fillText(ye,J+64,256+(be-(Re-1)/2)*Ce*1.02))});let se=new At({map:en(K),side:ei,color:new me(1,1,1).multiplyScalar(p?1.5:.9)});se.onBeforeCompile=re=>{re.vertexShader=re.vertexShader.replace("#include <uv_vertex>",`#include <uv_vertex>
float sd=floor(fract(sin(dot(instanceMatrix[3].xz,vec2(39.3,11.1)))*43758.5)*12.);vMapUv=vec2((uv.x+sd)/12.,uv.y);`)};let Me=[];for(let re of U)for(let Y=0;Y<(gt()<.75?1:2);Y++){let N=we(5,Math.min(13,re[2]*.55));a.at(re[0]+we(-.35,.35)*re[3],re[1]*($-N*.125-.1),ne),Me.push([ne.x,we(4.6,5.6)+N/2+Y*N,ne.z,a.yaw+Math.PI,N*.25,N,1])}de(ee(new Ct(1,1),se,Me,0));let Se=Ks([new Qi(.07,.11,7.4,8).translate(0,3.7,0),new Rt(2.4,.08,.12).translate(-1.15,7.4,0)]),Ae=[];for(let re=0;re<a.L;re+=27)for(let Y of[1,-1])a.at(re+(Y>0?0:13),Y*(e.w/2+.9),ne),Ae.push([ne.x,0,ne.z,a.yaw+(Y>0?Math.PI:0),1]);if(de(ee(Se,new pt({color:3816773,metalness:.6,roughness:.4}),Ae,0)),de(ee(new Rt(.75,.08,.26).translate(-2.1,7.34,0),new At({color:p?new me(4,3.5,2.8):8947848}),Ae,0)),p){let re=Fi(128,128),Y=re.createRadialGradient(64,64,0,64,64,64);Y.addColorStop(0,"rgba(255,226,180,.55)"),Y.addColorStop(1,"rgba(255,200,140,0)"),re.fillStyle=Y,re.fillRect(0,0,128,128),ee(new Ct(1,1).rotateX(-Math.PI/2),new At({map:en(re),transparent:!0,blending:fu,depthWrite:!1,opacity:.5}),Ae.map(N=>[N[0]-Math.cos(N[3])*2.6,.03,N[2]+Math.sin(N[3])*2.6,0,15]),0).renderOrder=3}[["渋谷","Shibuya"],["銀座","Ginza"],["新宿","Shinjuku"],["上野","Ueno"],["東京","Tokyo"]].forEach((re,Y)=>{let N=Fi(1024,320);N.fillStyle="#0d6b47",N.fillRect(0,0,1024,320),N.strokeStyle="#fff",N.lineWidth=8,N.strokeRect(12,12,1e3,296),N.fillStyle="#fff",N.textAlign="center",N.font="800 104px "+Oc,N.fillText(re[0],340,150),N.font="600 62px Arial",N.fillText(re[1],340,250),N.font="800 150px Arial",N.fillText("↑",800,210);let J=e.w+3,ve=new Ht,Re=new pt({color:7041144,metalness:.6,roughness:.4}),Ce=en(N);for(let k of[1,-1]){let ge=new Oe(new Qi(.16,.2,7.6,10),Re);ge.position.set(k*J/2,3.8,0),ve.add(ge)}let ye=new Oe(new Rt(J,.3,.3),Re);ye.position.y=7.5,ve.add(ye);let be=new Oe(new Ct(6.6,2.1),new pt({map:Ce,emissive:16777215,emissiveMap:Ce,emissiveIntensity:p?.75:.1}));be.position.set(-J/4+.6,6.5,-.2),be.rotation.y=Math.PI,ve.add(be),a.at(140+Y*a.L/5,0,ne),ve.position.copy(ne),ve.rotation.y=a.yaw,s.add(ve),u&&ce.add(ve.clone())});let De=(re,Y,N)=>{let J=Y.clone().sub(re),ve=J.length(),Re=new Rt(N,ve,N);return Re.applyQuaternion(new oi().setFromUnitVectors(new E(0,1,0),J.normalize())),Re.translate((re.x+Y.x)/2,(re.y+Y.y)/2,(re.z+Y.z)/2)},qe=[],Be=re=>58*Math.pow(1-re/333,2.1)+2.2*(1-re/333)+.8,_e=[0,22,42,60,77,92,106,119,131,142,152,162,172,182,192,202,212,222,232,242,252,262,272],Ge=(re,Y)=>{let N=Be(Y),J=re*Math.PI/2+Math.PI/4;return new E(Math.cos(J)*N,Y,Math.sin(J)*N)};for(let re=0;re<_e.length-1;re++)for(let Y=0;Y<4;Y++)qe.push(De(Ge(Y,_e[re]),Ge(Y,_e[re+1]),1.5),De(Ge(Y,_e[re+1]),Ge(Y+1,_e[re+1]),.8)),re&&qe.push(De(Ge(Y,_e[re]),Ge(Y+1,_e[re+1]),.7),De(Ge(Y+1,_e[re]),Ge(Y,_e[re+1]),.7));qe.push(new Qi(.5,1.1,60,6).translate(0,302,0));let it=new Ht;it.add(new Oe(Ks(qe),new At({color:p?new me(2.1,.62,.16):14174506})),new Oe(Ks([new Rt(27,11,27).translate(0,148,0),new Qi(6.5,6.5,9,12).translate(0,246,0)]),new At({color:p?new me(1.7,1.5,1.25):15263976}))),s.add(it),u&&ce.add(it.clone())}function Te(){let S=new Ct(2500,2500,190,190).rotateX(-Math.PI/2),y=S.attributes.position,I=[],L=new me,C=(N,J,ve)=>Math.hypot(N,J/1.12)>Math.hypot(a.P[ve].x,a.P[ve].z/1.12),U=(N,J)=>{let[ve,Re]=a.near(N,J),Ce=a.P[Re].y,ye=(Er(N*.0045+9,J*.0045+3)-.42)*(d?150:c?70:88)+(Er(N*.02,J*.02)-.5)*7,be=c&&C(N,J,Re)?xa(ve,e.w/2+3,e.w/2+46):xa(ve,e.w/2+12,e.w/2+(c?60:72));return c&&(ye=C(N,J,Re)?-36:Math.abs(ye)*1.1+6),(Ce-.3)*(1-be)+(ye+(c&&ye<0?0:Ce*.6+6))*be},M=(d?[14674160,12175316,8226705]:c?[9144910,10852962,12035722]:i==="aksam"?[6056492,4149798,7035962]:[5204780,3559722,7168836]).map(N=>new me(N));for(let N=0;N<y.count;N++){let J=y.getX(N),ve=y.getZ(N);y.setY(N,U(J,ve)),L.copy(M[0]).lerp(M[1],gi.clamp(Er(J*.03,ve*.03)*1.7-.35,0,1)),I.push(L.r,L.g,L.b)}S.computeVertexNormals();let R=S.attributes.normal;for(let N=0;N<y.count;N++){let J=xa(1-R.getY(N),.1,.3);I[N*3]+=(M[2].r-I[N*3])*J,I[N*3+1]+=(M[2].g-I[N*3+1])*J,I[N*3+2]+=(M[2].b-I[N*3+2])*J}S.setAttribute("color",new Ie(I,3));let z=[];for(let N=0;N<y.count;N++){let J=y.getX(N),ve=y.getZ(N),Re=a.near(J,ve)[0];z.push(gi.clamp(Er(J*.03,ve*.03)*2.4-.75+(Re<16?.5:0),0,1),xa(1-R.getY(N),c?.06:.12,c?.2:.32),.78+.44*Er(J*.011+4,ve*.011))}S.setAttribute("mk",new Ie(z,3)),S.deleteAttribute("color");let $=(N,J,ve,Re,Ce)=>{let ye=new pt({map:hi[N],roughness:1,envMapIntensity:.7,...Re});return ye.onBeforeCompile=be=>{Object.assign(be.uniforms,{t2:{value:hi[J]},t3:{value:hi[ve]}}),be.vertexShader=be.vertexShader.replace("#include <common>",`#include <common>
varying vec3 wP,vK;${Ce?"attribute vec3 mk;":""}`).replace("#include <begin_vertex>",`#include <begin_vertex>
wP=(modelMatrix*vec4(position,1.)).xyz;vK=${Ce?"mk":"vec3(uv.x,0.,1.)"};`),be.fragmentShader=be.fragmentShader.replace("#include <common>",`#include <common>
varying vec3 wP,vK;uniform sampler2D t2,t3;
vec3 iki(sampler2D t,vec2 p){return mix(texture2D(t,p).rgb,texture2D(t,p.yx*.27+.37).rgb,.45);}`).replace("#include <map_fragment>",`vec3 A=iki(map,wP.xz*.30),B=iki(t2,wP.xz*.24),K=iki(t3,vec2(wP.x+wP.z,wP.y*1.3)*.09);
float w=vK.x;${Ce?"":`w=smoothstep(.25,.8,${Ce===0?"vK.x":"1.-vK.x"}+(A.g-.25)*.9);`}vec3 G=mix(A,B,smoothstep(.35,.65,w+(A.g-B.g)*.5));G=mix(G,K,vK.y);diffuseColor.rgb*=G*vK.z;`)},ye.customProgramCacheKey=()=>"zemin"+Ce,ye},F=d?["karz","karz","kaya",{color:16054527}]:c?["kuru","yes","kaya",{color:new me(1.15,1.1,1)}]:["orm","yes","kaya",{color:i==="aksam"?new me(.85,.78,.55):new me(.72,.85,.55)}],Q=new Oe(S,$(...F,1));Q.receiveShadow=!0,s.add(Q);let K=(N,J)=>{let ve=13.157894736842104,Re=(N+2500/2)/ve,Ce=(J+2500/2)/ve,ye=Math.floor(Re),be=Math.floor(Ce);if(ye<0||be<0||ye>=190||be>=190)return 0;let k=Re-ye,ge=Ce-be,Ze=(Fe,qt)=>y.getY(qt*191+Fe);return(Ze(ye,be)*(1-k)+Ze(ye+1,be)*k)*(1-ge)+(Ze(ye,be+1)*(1-k)+Ze(ye+1,be+1)*k)*ge};for(let N of[1,-1]){let J=e.w/2*N,ve=(e.w/2+3.4)*N,Re=new Oe(N>0?Ar(a,J,ve,-.01,3,-.6):Ar(a,ve,J,-.6,3,-.01),$(d?"karz":c?"kuru":"orm",d?"karz":"yes","kaya",{color:d?16054527:c?new me(1.35,1.25,1.1):new me(.85,.82,.66)},N>0?0:null));Re.receiveShadow=!0,s.add(Re)}let se={camb:[6.3,14.2,.24],fidan:[5.5,8.91,.2],fidk:[5.5,8.91,.2],ada:[4.64,3.44,.12],jak:[25.68,19.66,.3]},Me={},Se=(N,J,ve)=>{let[Re,Ce]=a.near(N,J);if(Re<e.w/2+(ve?6:4.2))return;let ye=K(N,J)-.12;if(c&&(ye<-4||C(N,J,Ce)&&Re>14))return;let be=gt(),k,ge;d?(k="fidk",ge=we(.8,1.9)):c?(k=be<.84?"ada":"fidan",ge=k==="ada"?we(.8,1.7):we(.7,1.3)):(k=be<.4?"camb":be<.93||Re<20?"fidan":"jak",ge=k==="camb"?we(.85,1.45):k==="fidan"?we(.55,1.55):we(.5,.8));let Ze=we(.8,1.12)*(1-.3*xa(Re,12,40)),Fe=new me(Ze,Ze,Ze*we(.92,1.04));i==="aksam"&&k==="jak"&&Fe.multiply(new me(1.9,1,.35)),k==="ada"&&Fe.multiply(new me(1.05,1,.95)),(Me[k]||=[]).push([N,ye,J,ge,ge*we(.92,1.1),gt()*8,Fe])};for(let N=0;N<a.L;N+=2.1)for(let J of[1,-1])for(let ve=0;ve<5;ve++)gt()>(c?ve?.2:.3:1)||(a.at(N+we(-2,2),J*(e.w/2+4.4+Math.pow(gt(),1.5)*(12+ve*18)),ne),Se(ne.x,ne.z));for(let N=0;N<(c?1600:7e3);N++)Se(we(-900,900),we(-950,950),1);let Ae=`attribute vec4 ek;uniform vec3 olc,gun;varying vec4 vC;varying vec2 vQ;varying float vG;
vec3 levha(vec3 bak,out vec3 nn){vec3 o=vec3(instanceMatrix[3].x,0.,instanceMatrix[3].z);vec3 d=normalize(vec3(bak.x,0.,bak.z)-o);vec3 sag=vec3(d.z,0.,-d.x);
float a=mod(atan(d.x,d.z)/6.2831853*8.+ek.x,8.),i=floor(a),f=a-i;vec2 k0=vec2(mod(i,4.),floor(i/4.)),k1;float j=mod(i+1.,8.);k1=vec2(mod(j,4.),floor(j/4.));
vec2 q=vec2(.5+position.x*.992,1.-position.y);vC=vec4((k0+q)*vec2(.25,.5),(k1+q)*vec2(.25,.5));vC.yw=1.-vC.yw;vG=smoothstep(.44,.56,f);vQ=position.xy;
nn=normalize(sag*position.x*1.5+d*.75+vec3(0.,.25+position.y*.6,0.));return sag*position.x*olc.x+vec3(0.,position.y*olc.y,0.);}`,De="varying vec4 vC;varying vec2 vQ;varying float vG;",qe=`vec4 k1=texture2D(map,vC.xy),k2=texture2D(map,vC.zw),kt=vG>fract(52.9829189*fract(dot(gl_FragCoord.xy,vec2(.06711056,.00583715))))?k2:k1;
{vec2 dx=dFdx(vC.xy)*vec2(1280.),dy=dFdy(vC.xy)*vec2(1280.);float mp=max(0.,.5*log2(max(dot(dx,dx),dot(dy,dy))));kt.a*=1.+mp*.35;}`;for(let N in Me){let J=Me[N],[ve,Re]=se[N],Ce=new Ct(1,1).translate(0,.5,0),ye={olc:{value:new E(ve,Re,0)},gun:{value:b},gk:{value:g.clone().lerp(new me(f.s),i==="aksam"&&t==="acik"?.55:.1).multiplyScalar(p?.35:i==="aksam"?.95:.5)}},be=new fa({map:hi[N],alphaTest:.42,side:ei});be.alphaToCoverage=!0,be.onBeforeCompile=ge=>{Object.assign(ge.uniforms,ye),ge.vertexShader=ge.vertexShader.replace("#include <common>",`#include <common>
`+Ae).replace("#include <beginnormal_vertex>","vec3 nn;vec3 lp=levha(cameraPosition,nn);vec3 objectNormal=nn;").replace("#include <begin_vertex>","vec3 transformed=lp;"),ge.fragmentShader=ge.fragmentShader.replace("#include <common>",`#include <common>
`+De).replace("#include <map_fragment>",qe+`diffuseColor*=vec4(kt.rgb*${d?"1.7":"1.75"},kt.a);`).replace("#include <normal_fragment_begin>","vec3 normal=normalize(vNormal);vec3 nonPerturbedNormal=normal;").replace("#include <lights_fragment_end>",`#include <lights_fragment_end>
reflectedLight.indirectDiffuse+=diffuseColor.rgb*gk;reflectedLight.directDiffuse*=.8;`).replace("uniform vec3 diffuse;","uniform vec3 diffuse,gk;")};let k=new ia({depthPacking:Eu,map:hi[N],alphaTest:.4,side:ei});k.onBeforeCompile=ge=>{Object.assign(ge.uniforms,ye),ge.vertexShader=ge.vertexShader.replace("#include <common>",`#include <common>
`+Ae).replace("#include <begin_vertex>","vec3 nn;vec3 transformed=levha(instanceMatrix[3].xyz+gun*100.,nn);"),ge.fragmentShader=ge.fragmentShader.replace("#include <common>",`#include <common>
`+De).replace("#include <map_fragment>",qe+"diffuseColor.a*=kt.a;")};for(let[ge,Ze,Fe]of Pe(J,260)){let qt=Ce.clone(),Lt=new Float32Array(ge.length*4),rt=new aa(qt,be,ge.length);rt.customDepthMaterial=k,rt.castShadow=!0;let Zt=1e9,Li=-1e9;ge.forEach((Ve,vt)=>{q.makeScale(Ve[3],Ve[4],Ve[3]),q.setPosition(Ve[0],Ve[1],Ve[2]),rt.setMatrixAt(vt,q),rt.setColorAt(vt,Ve[6]),Lt[vt*4]=Ve[5],Zt=Math.min(Zt,Ve[1]),Li=Math.max(Li,Ve[1]+Re*Ve[4])}),rt.boundingSphere=new li(new E(Ze,(Zt+Li)/2,Fe),Math.hypot(185+ve,(Li-Zt)/2)),qt.setAttribute("ek",new Nn(Lt,4)),s.add(rt)}}if(!d){let N=c||i==="aksam",J=new Ct(2.5,.94).translate(0,.4,0),ve=[];for(let ye=0;ye<a.L;ye+=.5)for(let be of[1,-1])for(let k=0;k<3;k++){a.at(ye,be*(e.w/2+1.7+Math.pow(gt(),1.5)*11),ne);let[ge,Ze]=a.near(ne.x,ne.z);if(ge<e.w/2+1.5)continue;let Fe=ge<e.w/2+3.4?Math.max(a.P[Ze].y-.03-(ge-e.w/2)*.175,K(ne.x,ne.z)):K(ne.x,ne.z);if(Fe<-7)continue;let qt=we(.35,1)*(ge<e.w/2+3?.62:1),Lt=we(.75,1.2),rt=[ne.x,Fe-.03,ne.z,0,qt*1.1*(gt()<.5?-1:1),qt,1];rt.c=new me(Lt*2.2,Lt*2.2,Lt*2),ve.push(rt)}let Re=new fa({map:hi[N?"otk":"ot"],alphaTest:.4,side:ei});Re.alphaToCoverage=!0;let Ce={value:g.clone().lerp(new me(f.s),.3).multiplyScalar(p?.3:.75)};Re.onBeforeCompile=ye=>{ye.uniforms.gk=Ce,ye.fragmentShader=ye.fragmentShader.replace("uniform vec3 diffuse;","uniform vec3 diffuse,gk;").replace("#include <lights_fragment_end>",`#include <lights_fragment_end>
reflectedLight.indirectDiffuse+=diffuseColor.rgb*gk;`),ye.vertexShader=ye.vertexShader.replace("#include <beginnormal_vertex>","vec3 objectNormal=vec3(0.,1.,0.);").replace("#include <begin_vertex>","vec3 oo=instanceMatrix[3].xyz,dd=normalize(vec3(cameraPosition.x-oo.x,0.,cameraPosition.z-oo.z));vec3 transformed=vec3(position.x*dd.z,position.y+sin(oo.x*3.+oo.z)*.02,-position.x*dd.x*instanceMatrix[0].x);"),ye.fragmentShader=ye.fragmentShader.replace("#include <map_fragment>",`#include <map_fragment>
diffuseColor.rgb*=mix(1.9,1.,smoothstep(0.,.45,vMapUv.y));diffuseColor.a*=smoothstep(.0,.16,vMapUv.y+diffuseColor.g*.5-.05);`).replace("#include <normal_fragment_begin>","vec3 normal=normalize(vNormal);vec3 nonPerturbedNormal=normal;")};for(let[ye,be,k]of Pe(ve,60)){let ge=ee(J.clone(),Re,ye,0);ge.receiveShadow=!0,ge.frustumCulled=!0,ge.computeBoundingSphere(),(r.userData.yakin||=[]).push([ge,be,k,215])}}let Be=new da(1,1),_e=Be.attributes.position,Ge=[];for(let N=0;N<_e.count;N++){let J=.75+.5*_a(_e.getX(N)*3+5,_e.getZ(N)*3+_e.getY(N)*2);_e.setXYZ(N,_e.getX(N)*J,_e.getY(N)*J*.7,_e.getZ(N)*J)}Be.computeVertexNormals();for(let N=0;N<520;N++)a.at(we(0,a.L),(gt()<.5?1:-1)*(e.w/2+we(4,24)),ne),!(a.near(ne.x,ne.z)[0]<e.w/2+3.4)&&Ge.push([ne.x,Math.max(K(ne.x,ne.z),-9)+.05,ne.z,we(0,6),we(.25,1.4)]);ee(Be,new pt({map:hi.kaya,color:d?14279918:new me(1.2,1.15,1.05),roughness:1}),Ge);let it=[],re=new pt({color:12173510,metalness:.7,roughness:.38,side:ei});for(let N of[1,-1]){let J=[],ve=[],Re=!1,Ce=0;for(let k=0;k<=a.N;k++){let ge=k*a.d,Ze=N*(e.w/2+.75);a.at(ge,Ze,ne);let Fe=a.K[k%a.N];if(!(c?C(ne.x,ne.z,k%a.N):Math.abs(Fe)>.0032)){Re=!1;continue}[.42,.52,.58,.68,.78].forEach((rt,Zt)=>{a.at(ge,Ze+(Zt%2?-.05:.02)*N,ne),J.push(ne.x,ne.y+rt,ne.z)});let Lt=J.length/3-5;if(Re)for(let rt=0;rt<4;rt++)ve.push(Ce+rt,Ce+rt+1,Lt+rt,Ce+rt+1,Lt+rt+1,Lt+rt);Ce=Lt,Re=!0,k%2===0&&(a.at(ge,Ze+.1*N,ne),it.push([ne.x,ne.y+.25,ne.z,a.yaw,1]))}if(!ve.length)continue;let ye=new at;ye.setAttribute("position",new Ie(J,3)),ye.setIndex(ve),ye.computeVertexNormals();let be=new Oe(ye,re);be.castShadow=!0,s.add(be)}it.length&&ee(new Rt(.1,1.05,.12),new pt({color:9080982,metalness:.5,roughness:.5}),it);let Y=[];for(let N=0;N<a.L;N+=25)for(let J of[1,-1])a.at(N,J*(e.w/2+.95),ne),Y.push([ne.x,ne.y+.38,ne.z,a.yaw,1]);ee(new Rt(.11,1.05,.05),new pt({color:15856629,roughness:.6}),Y),ee(new Rt(.12,.13,.055),new At({color:p?new me(2.4,.5,.2):12728866}),Y.map(N=>[N[0],N[1]+.32,N[2],N[3],1]),0);for(let N=0;N<2;N++){let ve=[],Re=[],Ce=1500+N*520,ye=new me(d?14674162:c?8360870:4151894).lerp(g,N?.72:.5);for(let ge=0;ge<=220;ge++){let Ze=ge/220*Math.PI*2,Fe=(d?420:c?170:250)*(.35+Er(Math.cos(Ze)*3.2+N*9+20,Math.sin(Ze)*3.2+20)*1.15)*(1+N*.45);ve.push(Math.cos(Ze)*Ce,-60,Math.sin(Ze)*Ce,Math.cos(Ze)*(Ce+260),Fe,Math.sin(Ze)*(Ce+260)),ge<220&&Re.push(ge*2,ge*2+1,ge*2+2,ge*2+1,ge*2+3,ge*2+2)}let be=new at;be.setAttribute("position",new Ie(ve,3)),be.setIndex(Re);let k=new Oe(be,new At({color:p?ye.multiplyScalar(.35):ye,fog:!1,side:ei,transparent:!0,depthWrite:!1,opacity:t==="sis"?0:t==="acik"?1:.22}));k.renderOrder=-2-N,s.add(k)}if(c){let N=Fi(512,512),J=N.createImageData(512,512),ve=[];for(let Ve=0;Ve<34;Ve++){let vt=2+Math.floor(Math.pow(gt(),1.6)*30),Wt=we(-1.1,1.1)+(gt()<.3?2:0),_t=Math.round(Math.cos(Wt)*vt),di=Math.round(Math.sin(Wt)*vt);(_t||di)&&ve.push([_t,di,we(0,6.28),1/Math.pow(Math.hypot(_t,di),.95)])}let Re=new Float32Array(512*512);for(let Ve=0;Ve<512;Ve++)for(let vt=0;vt<512;vt++){let Wt=0;for(let[_t,di,yn,Hi]of ve){let Ii=Math.sin((_t*vt+di*Ve)/512*6.2831853+yn)*.5+.5;Wt+=(1-Math.pow(1-Ii,1.6))*Hi}Re[Ve*512+vt]=Wt}let Ce=1e9,ye=-1e9;for(let Ve of Re)Ce=Math.min(Ce,Ve),ye=Math.max(ye,Ve);for(let Ve=0;Ve<512;Ve++)for(let vt=0;vt<512;vt++){let Wt=Re[Ve*512+vt],_t=(Ve*512+vt)*4;J.data[_t]=128+(Re[Ve*512+(vt+1)%512]-Wt)*900,J.data[_t+1]=128+(Re[(Ve+1)%512*512+vt]-Wt)*900,J.data[_t+2]=Math.max(0,Math.min(255,(Wt-Ce)/(ye-Ce)*255)),J.data[_t+3]=255}N.putImageData(J,0,0);let be=en(N,0,1),k=new Ct(2500,2500,190,190).rotateX(-Math.PI/2),ge=k.attributes.position,Ze=new Float32Array(ge.count);for(let Ve=0;Ve<ge.count;Ve++)Ze[Ve]=-10-y.getY(Ve);k.setAttribute("dp",new Tt(Ze,1));let Fe={n:{value:be},t:{value:0},m:{value:_||null},q:{value:new E(Math.atan2(b.z,b.x),t!=="acik"?.467:i==="aksam"?.612:.595,w)},hz:{value:g},ug:{value:T},sc:{value:new me(f.s).multiplyScalar((1-x)*(p?.25:1))},dr:{value:new me(p?133650:i==="aksam"?666693:276830)},sg:{value:new me(p?401450:i==="aksam"?2785158:3129533)},ay:{value:(p?.12:i==="aksam"?.55:.9)*(1-x*.4)},fd:{value:r.fog.density},ka:{value:_?1:0}},qt=new Kt({uniforms:Fe,vertexShader:"attribute float dp;varying vec3 w;varying float d;void main(){d=dp;w=(modelMatrix*vec4(position,1.)).xyz;gl_Position=projectionMatrix*viewMatrix*vec4(w,1.);}",fragmentShader:`uniform sampler2D n,m;uniform float t,ay,fd,ka;uniform vec3 q,hz,ug,sc,dr,sg;varying vec3 w;varying float d;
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
}`}),Lt=new Oe(k,qt);Lt.position.y=-10,s.add(Lt),o.push(Ve=>Fe.t.value=Ve);let rt=new Oe(new Bn(1240,2600,64).rotateX(-Math.PI/2),qt);rt.geometry.setAttribute("dp",new Tt(new Float32Array(rt.geometry.attributes.position.count).fill(30),1)),rt.position.y=-10.2,s.add(rt);let Zt=[],Li=[];for(let Ve=0;Ve<90;Ve++){a.at(we(0,a.L),0,ne);let vt=1-we(.05,.2),Wt=ne.x*vt,_t=ne.z*vt,di=a.near(Wt,_t)[0];if(di<18||di>140)continue;let yn=K(Wt,_t),Hi=we(5,9),Ii=we(4,7),Dr=we(0,6),Mn=we(.8,1.3);Zt.push([Wt,yn+Ii/2-1,_t,Dr,Hi,Ii+2,Hi*Mn]),Li.push([Wt,yn+Ii+.1,_t,Dr,Hi*1.05,.4,Hi*Mn*1.05])}ee(new Rt(1,1,1),new pt({color:15986662,roughness:.9}),Zt),ee(new Rt(1,1,1),new pt({color:3108784,roughness:.8}),Li)}}if(t==="yagmur"||t==="kar"){let ce=t==="kar",de=ce?5200:4200,S=[],y=[];for(let U=0;U<de;U++){let M=we(-26,26),R=we(0,20),z=we(-26,26),$=gt()*.999;S.push(M,R,z),y.push($),ce||(S.push(M,R,z),y.push($+2))}let I=new at;I.setAttribute("position",new Ie(S,3)),I.setAttribute("s",new Ie(y,1));let L={t:{value:0},c:{value:new E},v:{value:new E},col:{value:new me(ce?p?9412789:16777215:p?10466008:13621472)}},C=new(ce?As:Es)(I,new Kt({transparent:!0,depthWrite:!1,uniforms:L,vertexShader:`attribute float s;uniform float t;uniform vec3 c,v;varying float a;void main(){float q=fract(s),e=step(1.5,s);vec3 p=position;float f=${ce?"2.2+q":"17.+q*5."};p.y-=t*f;
${ce?"p.x+=sin(t*.9+q*40.)*1.1;p.z+=cos(t*.7+q*30.)*1.1;":""}p=mod(p-c+vec3(26.,3.,26.),vec3(52.,20.,52.))-vec3(26.,3.,26.)+c;${ce?"":"p-=e*(vec3(0.,-f,0.)-v)*.028;"}
vec4 m=viewMatrix*vec4(p,1.);gl_Position=projectionMatrix*m;a=${ce?".95":"mix(.42,.05,e)"}*smoothstep(1.,4.,-m.z)*smoothstep(26.,12.,-m.z);${ce?"gl_PointSize=(38.+q*46.)/max(.5,-m.z);":""}}`,fragmentShader:`uniform vec3 col;varying float a;void main(){float k=1.;${ce?"k=smoothstep(.5,.12,length(gl_PointCoord-.5));":""}gl_FragColor=vec4(col,a*k);
#include <colorspace_fragment>
}`}));C.frustumCulled=!1,C.renderOrder=9,r.add(C),o.push((U,M,R,z)=>{L.t.value=U,L.c.value.copy(M),z&&L.v.value.copy(z)})}return{Y:a,up:o,wet:u,nt:p,snow:d,tk:l}}var Bi=[["İnci beyazı",15330542],["Gümüş",11450045],["Gece siyahı",1316635],["Gök mavisi",3108788],["Kiraz",9376800],["Yeşil",2575166]],um={acik:1,bulut:1,sis:.97,yagmur:.8,kar:.6},Zs={kolay:["Kolay",.84,.72],orta:["Orta",.92,.84],zor:["Zor",1,.95]},zc={tokyo:60,orman:90,sahil:90,kar:70},Ci=gi.clamp,Ma=gi.lerp,$s=class{constructor(e){this.el=e;let t=this.ren=new ys({antialias:!1,powerPreference:"high-performance",preserveDrawingBuffer:!window.VARLIK}),i=t.getContext(),n=i.getExtension("WEBGL_debug_renderer_info");this.kart=String(i.getParameter(n?n.UNMASKED_RENDERER_WEBGL:i.RENDERER)),this.sade=/swiftshader|software|llvmpipe|basic render/i.test(this.kart)||/[?&]sade=1/.test(location.search),t.setPixelRatio(this.sade?.4:Math.min(2,window.devicePixelRatio||1)),this.duz=this.sade,t.toneMapping=gu,t.shadowMap.enabled=!this.sade,t.shadowMap.type=pu,e.append(t.domElement),this.cam=new Xt(58,1,.3,4200),this.in={steer:0,gas:1,fren:0,guc:0},this.renk=0,this.boy=()=>{var o;let a=e.clientWidth,s=e.clientHeight;t.setSize(a,s),this.cam.aspect=a/s,this.cam.updateProjectionMatrix(),(o=this.comp)==null||o.boy(a,s,t.getPixelRatio())},addEventListener("resize",this.boy)}bosalt(){var i,n,a;let e=this.sc;if(!e)return;let t=s=>{for(let o in s){let l=s[o];l!=null&&l.isTexture&&l.dispose()}for(let o in s.uniforms||{}){let l=s.uniforms[o].value;l!=null&&l.isTexture&&l.dispose()}s.dispose()};e.traverse(s=>{var o,l,c;(o=s.geometry)==null||o.dispose(),s.material&&[].concat(s.material).forEach(t),s.isInstancedMesh&&s.dispose(),(c=(l=s.shadow)==null?void 0:l.map)==null||c.dispose()}),(i=e.userData.ort)==null||i.dispose(),(n=e.background)!=null&&n.isTexture&&e.background.dispose(),(a=this.comp)==null||a.birak(),this.ren.renderLists.dispose(),this.sc=null}sahne(e){this.bosalt(),this.ren.info.reset();let t=this.sc=new $i,i=this.el.clientWidth,n=this.el.clientHeight,a=this.ren.getPixelRatio();return this.comp=new Xs(this.ren,i,n,a),[this.comp.guc,this.comp.esik]=this.parlama=e,t}async derle(){let e=this.ren,t=this.sc;if(!e.compileAsync||!t)return;let i=this.derleniyor=(this.derleniyor||0)+1;try{e.setRenderTarget(this.duz?null:this.comp.ana);let n=e.compileAsync(t,this.cam);e.setRenderTarget(null),await Promise.race([n,new Promise(a=>setTimeout(a,15e3))])}catch{e.setRenderTarget(null)}this.derleniyor===i&&(this.derleniyor=0)}plakaYaz(e){Nc(e)}async yukle(e){let t=this.base||"../varlik/";await Promise.all([Uc(t),Wu(t,ui[e.harita],e.hava,e.saat)])}arabaYukle(){return Uc(this.base||"../varlik/")}garaj(e={}){this.mod="garaj";let t=this.sahne([.16,.95]);t.background=new me(461069),t.fog=new Ss(461069,9,24);let i=new $i,n=(f,x,m,v,g,b,_=16777215)=>{let w=new Oe(new Ct(v,g),new At({color:new me(_).multiplyScalar(b),side:ei}));w.position.set(f,x,m),w.lookAt(0,.6,0),i.add(w)};i.background=new me(724499),n(0,6,0,1.5,9,4.2),n(-1.9,5.6,0,.5,9,3),n(1.9,5.6,0,.5,9,3),n(-6,2.6,2,.5,8,4,12572927),n(6,2.4,-1,.5,8,3.6,12572927),n(0,2.6,-8,9,.4,3),n(0,3.4,9,9,2.6,1.5),n(5.5,1.8,7,1.2,3.6,2.6),n(-6,1.5,7,1.6,3,1.4);let a=new Oe(new bn(20,24,12),new At({color:2764856,side:Sr}));i.add(a);let s=new gn(this.ren),o=s.fromScene(i,.015);s.dispose(),i.traverse(f=>{var x,m;(x=f.geometry)==null||x.dispose(),(m=f.material)==null||m.dispose()}),t.environment=o.texture,t.userData.ort=o;let l=new Oe(new vn(24,64),new pt({color:1316894,roughness:.28,metalness:.5}));l.rotation.x=-Math.PI/2,t.add(l);let c=new Oe(new Bn(3.05,3.08,120),new At({color:new me(.9,1.3,1.9)}));c.rotation.x=-Math.PI/2,c.position.y=.01,t.add(c);let h=this.me=xn(Bi[this.renk][1],{lamp:.8,ben:1});h.rotation.y=e.yaw??-.62,t.add(h);let u=h.clone();u.scale.y=-1,u.position.y=-.01,t.add(u),l.material.transparent=!0,l.material.opacity=.82,this.ref=u,h.userData.wheels.forEach(f=>{f.f&&(f.w.rotation.y=.32)});let d=new va(16777215,60,14,.6,.8);d.position.set(2,7,4),d.target=h,t.add(d);let p=new Mr(16777215,1.1);p.position.set(-2,4,7),t.add(p),this.cam.fov=e.fov??25,this.cam.position.set(e.x??0,e.y??1.75,e.z??8.6),this.cam.setViewOffset(this.el.clientWidth,this.el.clientHeight,-(e.kay??0)*this.el.clientWidth,0,this.el.clientWidth,this.el.clientHeight),this.cam.lookAt(0,.62,0),this.cam.updateProjectionMatrix()}basla(e){this.o=e,this.mod=e.mod,Nc(e.plaka);let t=ui[e.harita],i=this.sahne(e.saat==="gece"?[.5,.82]:[0,1]);this.cam.clearViewOffset();let n=this.w=ju(i,t,e.hava,e.saat,this.ren),a=this.Y=n.Y,s=n.nt||e.hava!=="acik"?1:.25;this.H=t,this.t=0,this.ex=n.nt?1.15:n.snow?1.9:e.saat==="aksam"?1.75:e.hava==="acik"?1.45:1.6;let o=d=>t.lanes===4?[1.75,5.25][d%2]:t.w/4;this.cars=[];let l=(d,p)=>{d.rotation.order="YXZ",i.add(d),this.cars.push(Object.assign({c:d,s:0,x:0,v:0,psi:0,st:0,roll:0,spin:0,lap:0},p))},c=e.s??60;this.tut=um[t.ad==="Kar geçidi"?"kar":e.hava],this.guc=.35,this.gucta=0,this.arka=0,this.puan=0,this.kat=1,this.temiz=0,this.yolu=0,this.sure=0,this.turlar=[],this.turSay=e.tur||2,this.bitis=null,this.carpma=0,this.hal=e.mod==="yaris"&&!e.auto?"geri":"sur",this.geri=3.6,this.limit=zc[e.harita],this.zk=Zs[e.zor||"orta"][2];let h=a.L,u=d=>({s:h-14-d*8.5,x:(d%2?1:-1)*t.w*.2,v:0,lap:-1});if(this.hal==="geri")l(this.me=xn(Bi[this.renk][1],{lamp:s,ben:1}),{me:1,...u(5)}),[3,4,1,5,2].forEach((d,p)=>{let f=u(p);l(xn(Bi[d][1],{lamp:s,sade:1}),{...f,tx:f.x,vt:(43.5+(4-p)*1.1)*Zs[e.zor||"orta"][1]})});else if(e.mod==="yaris")l(this.me=xn(Bi[this.renk][1],{lamp:s,ben:1}),{me:1,s:c,x:o(0),v:e.v??0}),[[11,3],[24,4],[38,1],[-26,5],[56,2]].forEach(([d,p],f)=>l(xn(Bi[p][1],{lamp:s,sade:1}),{s:c+d,x:(f%2?1:-1)*t.w*.22,tx:(f%2?1:-1)*t.w*.22,v:e.v??0,vt:41+f*1.3}));else{l(this.me=xn(Bi[this.renk][1],{lamp:s,ben:1}),{me:1,s:c,x:o(0),v:e.v??0});for(let d=0;d<12;d++){let p=e.canli?d>1:d%2,f=[1,2,0,4,3][d%5];l(xn(Bi[f][1],{lamp:s,sade:1}),{ters:p,s:c+48+d*a.L/12*(p?.5:1)+(d===1?20:0),x:(p?-1:1)*o(1+d),tx:(p?-1:1)*o(1+d),v:17,vt:15+d%4*1.5})}}if(n.nt||e.hava==="sis"){let d=this.far=new va(15988479,n.tk?260:620,95,.46,.75,1.5);i.add(d,d.target);let p=this.stop=new Fs(16720920,1.6,6,1.8);i.add(p)}else this.far=this.stop=null;this.cp=null,this.fov=58,this.mapFit()}mapFit(){let e=this.Y.P,t=1e9,i=-1e9,n=1e9,a=-1e9;for(let o of e)t=Math.min(t,o.x),i=Math.max(i,o.x),n=Math.min(n,o.z),a=Math.max(a,o.z);let s=88/Math.max(i-t,a-n);this.kx=o=>[50+(o.x-(t+i)/2)*s,50+(o.z-(n+a)/2)*s],this.path="M"+e.filter((o,l)=>l%6===0).map(o=>this.kx(o).map(l=>l.toFixed(1)).join(" ")).join("L")+"Z"}akis(e){var n,a,s,o;let t=this.cars[0],i=this.Y;if(this.hal==="geri"){this.geri-=e,this.geri<=0&&(this.hal="sur",(n=this.olay)==null||n.call(this,"basla"));return}if(this.hal==="sur"){this.sure+=e,this.yolu+=t.v*e,this.gucta=this.in.guc&&this.guc>.02&&t.v>8?1:0,this.arka=0;for(let l of this.cars)if(!l.me&&!l.ters){let c=(l.s-t.s+i.L*1.5)%i.L-i.L/2;c>5&&c<20&&Math.abs(l.x-t.x)<1.5&&t.v>18&&(this.arka=1)}if(this.mod==="yaris"){if(this.guc=Ci(this.guc+e*(this.gucta?-.34:(this.arka?.13:0)+Math.min(.16,Math.abs(t.kay||0)*.7)+.012),0,1),t.lap>this.turlar.length){let l=this.sure-this.turlar.reduce((c,h)=>c+h,0);this.turlar.push(l),(a=this.olay)==null||a.call(this,"tur",l),t.lap>=this.turSay&&(this.bitis={dizi:this.dizi(),sira:this.sira(),sure:this.sure,tur:Math.min(...this.turlar)},this.hal="bitti",(s=this.olay)==null||s.call(this,"bitti",this.bitis))}}else{t.v*3.6<this.limit*1.1&&!this.carpma&&!t.dis?(this.temiz+=t.v*e,t.v>3&&(this.puan+=t.v*e*.1*this.kat)):this.temiz=Math.max(0,this.temiz-e*260);let c=1+Math.min(4,Math.floor(this.temiz/500));c!==this.kat&&(c>this.kat&&((o=this.olay)==null||o.call(this,"kat",c)),this.kat=c)}this.carpma&&(this.carpma=Math.max(0,this.carpma-e))}}dizi(){let e=this.Y.L;return this.cars.map((t,i)=>[i,t.s+t.lap*e]).sort((t,i)=>i[1]-t[1]).map(t=>t[0])}sira(){let e=this.cars[0];return 1+this.cars.filter(t=>!t.me&&!t.ters&&t.s+t.lap*this.Y.L>e.s+e.lap*this.Y.L).length}step(e){var h;this.t+=e,this.akis(e);let t=this.hal==="geri",i=this.hal==="bitti",n=this.cars[0],a=n.s+n.lap*this.Y.L,s=this.Y,o=this.H,l=this.mod==="yaris",c=this.o.auto;for(let u of this.cars){let d=u.ters?-1:1;s.at(u.s,0,this.tmp||=new E);let p=s.k*d,f,x,m=0;for(let g=0;g<9;g++)m=Math.max(m,Math.abs(s.K[(Math.floor(u.s/s.d)+d*g*4+s.N*9)%s.N]));if(t){u.v=0,u.a=0;continue}if(u.me&&!c&&!i){u.st=Ma(u.st,this.in.steer,1-Math.exp(-e*7));let g=-u.st*Math.min(1.15,13.5/Math.max(6,u.v))*Ci(u.v/5,0,1),b=10.8*this.tut*(1-this.in.fren*.25)/Math.max(5,u.v),_=Math.abs(g)/b;f=_>1?Math.sign(g)*b*1.04:g,u.kay=Ma(u.kay||0,_>1?Math.sign(g)*Math.min(.42,(_-1)*.55+this.in.fren*.12):0,1-Math.exp(-e*(_>1?3.2:4.5))),u.v-=Math.abs(u.kay)*5.5*e,x=this.in.gas*(7.6+this.gucta*5.5)*(1-u.v/(l?57+this.gucta*9+this.arka*2.5:47))-this.in.fren*12-.25-(this.in.gas||this.in.fren?0:1.1),this.o.hiz!=null&&(x=(this.o.hiz-u.v)*1.2)}else{let g=u.me?this.o.vt??40:this.o.canli&&!u.ters?n.v+1.2:u.vt;l&&!c&&!u.me&&!i&&(g*=1+Ci((a-(u.s+u.lap*s.L))/900,-.06,.07)),i&&(g=Math.min(g,24)),g=Math.min(g,Math.sqrt(9.5*(this.tut??1)*(l&&!u.me&&!c?this.zk:1)/Math.max(.0012,m)));let b=u.me?this.o.tx??u.tx0??(u.tx0=u.x):u.tx;for(let w of this.cars)if(w!==u&&!w.ters==!u.ters){let T=((w.s-u.s)*d+s.L*1.5)%s.L-s.L/2;T>0&&T<9+u.v*.5&&Math.abs(w.x-u.x)<1.9&&(l?b=w.x>0?w.x-2.6:w.x+2.6:g=Math.min(g,w.v*(T<12?.85:1)))}let _=Ci((u.x-b)*d*.07,-.12,.12);f=p*u.v+(_-u.psi)*3.2,x=Ci((g-u.v)*1.6,-9,6.5),u.st=Ma(u.st,Ci(-f*Math.max(6,u.v)/11,-1,1),.2)}u.a=x,u.v=Math.max(0,u.v+x*e),u.psi+=(f-p*u.v)*e,u.me&&!c&&(u.psi*=Math.exp(-e*.9)),u.x-=Math.sin(u.psi)*u.v*e*d,u.s+=Math.cos(u.psi)*u.v*e*d;let v=o.w/2-(this.w.tk?1.05:.4);u.dis=Math.abs(u.x)>v-.05,Math.abs(u.x)>v&&(u.x=Math.sign(u.x)*v,u.psi*=.3,u.me&&!c&&(u.v*=Math.exp(-e*1.4))),u.s>s.L?(u.s-=s.L,u.lap++):u.s<0&&(u.s+=s.L),u.spin+=u.v*e/.325,u.roll=Ma(u.roll,Ci(-f*u.v*.0052,-.07,.07),1-Math.exp(-e*6))}for(let u=0;u<this.cars.length;u++)for(let d=u+1;d<this.cars.length;d++){let p=this.cars[u],f=this.cars[d],x=(f.s-p.s+s.L*1.5)%s.L-s.L/2,m=f.x-p.x;if(Math.abs(x)<4.6&&Math.abs(m)<1.85)if((p.me||f.me)&&!this.carpma&&Math.abs(p.v-f.v)+(p.ters!==f.ters?9:0)>3&&(this.carpma=1,(h=this.olay)==null||h.call(this,"carp")),4.6-Math.abs(x)<(1.85-Math.abs(m))*2){let v=x>0?p:f,g=v===p?f:p;if(p.ters!==f.ters)p.v*=.5,f.v*=.5;else{let b=v.v;v.v=Math.min(v.v,g.v*.92),g.v=Math.max(g.v,b*.9)}v.s-=(4.6-Math.abs(x))*(v.ters?-1:1)*.5}else{let v=(1.85-Math.abs(m))/2*(Math.sign(m)||1);p.x-=v,f.x+=v}}}yerlestir(e){let t=this.Y,i=new E;for(let m of this.cars){t.at(m.s,m.x,i),m.c.position.copy(i);let v=m.c.userData;m.c.rotation.set(-t.pitch*(m.ters?-1:1),t.yaw+(m.ters?Math.PI:0)+m.psi*1+(m.me?-m.st*.035+(m.kay||0):0),0),v.tilt.rotation.set(Ci(-m.a*.0035,-.03,.03),0,m.roll),v.u.brake.value=m.a<-2.2?1:0;for(let g of v.wheels)g.s.rotation.x=m.spin,g.f&&(g.w.rotation.y=-m.st*.34)}let n=this.cars[0],a=this.cam,s=n.c.rotation.y-(n.kay||0)*.72,o=this.o.cam||"arka",l=new E(Math.sin(s),0,Math.cos(s)),c=new E(-l.z,0,l.x),h=n.c.position,u={arka:[-6.9,2.15,0,9,.95],alcak:[-5.6,.95,1.9,6,.85],yan:[-4.4,1.25,4.1,3.2,.7],on:[7.2,1.05,2.9,-2,.75],kus:[-15,8.5,0,14,0]}[o],d=h.clone().addScaledVector(l,u[0]-n.v*(o==="arka"?.012:0)).addScaledVector(c,u[2]);if(d.y+=u[1],this.hal==="geri"&&o==="arka"){let m=Ci(this.geri/3.6,0,1),v=m*m*2.2;d.sub(h).applyAxisAngle(new E(0,1,0),v).multiplyScalar(1-.2*m).add(h),d.y-=m*.7}let p=h.clone().addScaledVector(l,u[3]);if(p.y+=u[4],o==="arka"){let m=new E;t.at(n.s+16+n.v*.35,n.x*.7,m),p.lerp(m.setY(m.y+.9),.55)}if(this.cp?(this.cp.lerp(d,1-Math.exp(-e*11)),this.cl.lerp(p,1-Math.exp(-e*9))):(this.cp=d,this.cl=p),a.position.copy(this.cp),a.up.set(Math.sin(dm(n.st)*.02),1,0),a.lookAt(this.cl),(n.dis||this.gucta||this.carpma)&&n.v>6){let m=n.dis?.05:this.carpma?.09*this.carpma:.015;a.position.x+=(Math.random()-.5)*m,a.position.y+=(Math.random()-.5)*m}let f=52+Ci(n.v,0,55)*.42+(this.fg=Ma(this.fg||0,this.gucta*9,1-Math.exp(-e*4)));Math.abs(f-a.fov)>.05&&(a.fov=f,a.updateProjectionMatrix()),this.far&&(this.far.position.copy(h).addScaledVector(l,2.1),this.far.position.y+=.75,this.far.target.position.copy(h).addScaledVector(l,26),this.far.target.position.y+=.1,this.stop.position.copy(h).addScaledVector(l,-3.1),this.stop.position.y+=.7);let x=l.clone().multiplyScalar(n.v);for(let m of this.w.up)m(this.t,a.position,h,x)}ciz(){let e=this.comp.uniforms;for(let t of this.sc.userData.yakin||[])t[0].visible=Math.hypot(t[1]-this.cam.position.x,t[2]-this.cam.position.z)<t[3];e.hiz.value=this.mod==="garaj"?0:Ci((this.cars[0].v-12)/40,0,1)+(this.fg||0)*.06,e.poz.value=this.poz??this.ex??1.12,this.duz?this.ren.render(this.sc,this.cam):this.comp.ciz(this.sc,this.cam)}},dm=r=>r;var pm={bayrak:'<path fill="currentColor" d="M9 6h2V4H9zm4 0V4h2v2zm-4 8v-2h2v2zm8-4V8h2v2zm0 4v-2h2v2zm-4 0v-2h2v2zm4-8V4h2v2zm-6 2V6h2v2zM5.288 19.713Q5 19.425 5 19V5q0-.425.288-.712T6 4t.713.288T7 5v1h2v2H7v2h2v2H7v7q0 .425-.288.713T6 20t-.712-.288M15 12v-2h2v2zm-4 0v-2h2v2zm-2-2V8h2v2zm4 0V8h2v2zm2-2V6h2v2z"/>',yol:'<path fill="currentColor" d="M4.288 19.713Q4 19.425 4 19V5q0-.425.288-.712T5 4t.713.288T6 5v14q0 .425-.288.713T5 20t-.712-.288m7 0Q11 19.426 11 19v-2q0-.425.288-.712T12 16t.713.288T13 17v2q0 .425-.288.713T12 20t-.712-.288m7 0Q18 19.426 18 19V5q0-.425.288-.712T19 4t.713.288T20 5v14q0 .425-.288.713T19 20t-.712-.288m-7-6Q11 13.425 11 13v-2q0-.425.288-.712T12 10t.713.288T13 11v2q0 .425-.288.713T12 14t-.712-.288m0-6Q11 7.426 11 7V5q0-.425.288-.712T12 4t.713.288T13 5v2q0 .425-.288.713T12 8t-.712-.288"/>',araba:'<path fill="currentColor" d="M6 19v.5q0 .625-.437 1.063T4.5 21t-1.062-.437T3 19.5v-7.15q0-.175.025-.35t.075-.325L4.975 6.35q.2-.6.725-.975T6.875 5h10.25q.65 0 1.175.375t.725.975l1.875 5.325q.05.15.075.325t.025.35v7.15q0 .625-.437 1.063T19.5 21t-1.062-.437T18 19.5V19zm-.2-9h12.4l-1.05-3H6.85zm1.7 6q.625 0 1.063-.437T9 14.5t-.437-1.062T7.5 13t-1.062.438T6 14.5t.438 1.063T7.5 16m9 0q.625 0 1.063-.437T18 14.5t-.437-1.062T16.5 13t-1.062.438T15 14.5t.438 1.063T16.5 16"/>',acik:'<path fill="currentColor" d="M11.288 4.713Q11 4.425 11 4V2q0-.425.288-.712T12 1t.713.288T13 2v2q0 .425-.288.713T12 5t-.712-.288M16.95 7.05q-.275-.275-.275-.687t.275-.713l1.4-1.425q.3-.3.712-.3t.713.3q.275.275.275.7t-.275.7L18.35 7.05q-.275.275-.7.275t-.7-.275M20 13q-.425 0-.713-.288T19 12t.288-.712T20 11h2q.425 0 .713.288T23 12t-.288.713T22 13zm-8.712 9.713Q11 22.425 11 22v-2q0-.425.288-.712T12 19t.713.288T13 20v2q0 .425-.288.713T12 23t-.712-.288M5.65 7.05l-1.425-1.4q-.3-.3-.3-.725t.3-.7q.275-.275.7-.275t.7.275L7.05 5.65q.275.275.275.7t-.275.7q-.3.275-.7.275t-.7-.275m12.7 12.725l-1.4-1.425q-.275-.3-.275-.712t.275-.688t.688-.275t.712.275l1.425 1.4q.3.275.288.7t-.288.725q-.3.3-.725.3t-.7-.3M2 13q-.425 0-.712-.288T1 12t.288-.712T2 11h2q.425 0 .713.288T5 12t-.288.713T4 13zm2.225 6.775q-.275-.275-.275-.7t.275-.7L5.65 16.95q.275-.275.687-.275t.713.275q.3.3.3.713t-.3.712l-1.4 1.4q-.3.3-.725.3t-.7-.3M7.75 16.25Q6 14.5 6 12t1.75-4.25T12 6t4.25 1.75T18 12t-1.75 4.25T12 18t-4.25-1.75"/>',bulut:'<path fill="currentColor" d="M6.5 20q-2.275 0-3.887-1.575T1 14.575q0-1.95 1.175-3.475T5.25 9.15q.625-2.3 2.5-3.725T12 4q2.925 0 4.963 2.038T19 11q1.725.2 2.863 1.488T23 15.5q0 1.875-1.312 3.188T18.5 20z"/>',yagmur:'<path fill="currentColor" d="M13.95 21.9q-.375.2-.762.063t-.588-.513l-1.5-3q-.2-.375-.062-.762t.512-.588t.763-.062t.587.512l1.5 3q.2.375.063.763t-.513.587m6 0q-.375.2-.762.063t-.588-.513l-1.5-3q-.2-.375-.062-.762t.512-.588t.763-.062t.587.512l1.5 3q.2.375.063.763t-.513.587m-12 0q-.375.2-.762.063T6.6 21.45l-1.5-3q-.2-.375-.062-.762t.512-.588t.763-.062t.587.512l1.5 3q.2.375.063.763t-.513.587M7.5 16q-2.275 0-3.887-1.612T2 10.5q0-2.075 1.375-3.625t3.4-1.825q.8-1.425 2.188-2.238T12 2q2.25 0 3.913 1.438t2.012 3.587q1.725.15 2.9 1.425T22 11.5q0 1.875-1.312 3.188T17.5 16z"/>',sis:'<path fill="currentColor" d="M18 19q-.425 0-.712-.288T17 18t.288-.712T18 17t.713.288T19 18t-.288.713T18 19M7 22q-.425 0-.712-.288T6 21t.288-.712T7 20t.713.288T8 21t-.288.713T7 22m-1-3q-.425 0-.712-.288T5 18t.288-.712T6 17h9q.425 0 .713.288T16 18t-.288.713T15 19zm4 3q-.425 0-.712-.288T9 21t.288-.712T10 20h7q.425 0 .713.288T18 21t-.288.713T17 22zm-2.5-6q-2.275 0-3.887-1.612T2 10.5q0-2.075 1.375-3.625t3.4-1.825q.8-1.425 2.188-2.238T12 2q2.25 0 3.913 1.438t2.012 3.587q1.725.15 2.9 1.425T22 11.5q0 1.875-1.312 3.188T17.5 16z"/>',kar:'<path fill="currentColor" d="M5.613 18.638q-.363-.363-.363-.888t.363-.888t.887-.362t.888.363t.362.887t-.363.888T6.5 19t-.888-.363m3 3q-.362-.362-.362-.887t.363-.888t.887-.362t.888.363t.362.887t-.363.888T9.5 22t-.888-.363m3-3q-.362-.362-.362-.887t.363-.888t.887-.362t.888.363t.362.887t-.363.888T12.5 19t-.888-.363m6 0q-.362-.362-.362-.887t.363-.888t.887-.362t.888.363t.362.887t-.363.888T18.5 19t-.888-.363m-3 3q-.362-.362-.362-.887t.363-.888t.887-.362t.888.363t.362.887t-.363.888T15.5 22t-.888-.363M7.5 15q-2.275 0-3.887-1.612T2 9.5q0-2.075 1.375-3.625t3.4-1.825q.8-1.425 2.188-2.238T12 1q2.25 0 3.913 1.438t2.012 3.587q1.725.15 2.9 1.425T22 10.5q0 1.875-1.312 3.188T17.5 15z"/>',gece:'<path fill="currentColor" d="M12.1 22q-2.1 0-3.937-.8t-3.2-2.162t-2.163-3.2T2 11.9q0-3.2 1.8-5.8t4.825-3.65q.55-.2 1.025.138t.45.912q-.075 2.125.675 4.05t2.25 3.425t3.425 2.25t4.05.675q.65-.025.963.438t.112 1.037q-1.1 3-3.687 4.813T12.1 22"/>',aksam:'<path fill="currentColor" d="M19.8 7.25q.275.275.275.7t-.275.7l-.725.725q-.3.3-.712.3t-.713-.3t-.287-.712t.312-.713l.725-.725q.3-.275.713-.262t.687.287M3 20q-.425 0-.712-.288T2 19t.288-.712T3 18h18q.425 0 .713.288T22 19t-.288.713T21 20zm9.713-15.712Q13 4.575 13 5v1q0 .425-.288.713T12 7t-.712-.288T11 6V5q0-.425.288-.712T12 4t.713.288M4.25 7.2q.275-.275.7-.275t.7.275l.725.725q.3.3.3.713t-.3.712q-.3.275-.725.275t-.7-.3L4.225 8.6q-.275-.3-.262-.712T4.25 7.2M5 16q0-2.925 2.038-4.962T12 9t4.963 2.038T19 16z"/>',gunduz:'<path fill="currentColor" d="M11.288 4.713Q11 4.425 11 4V2q0-.425.288-.712T12 1t.713.288T13 2v2q0 .425-.288.713T12 5t-.712-.288M16.95 7.05q-.275-.275-.275-.687t.275-.713l1.4-1.425q.3-.3.712-.3t.713.3q.275.275.275.7t-.275.7L18.35 7.05q-.275.275-.7.275t-.7-.275M20 13q-.425 0-.713-.288T19 12t.288-.712T20 11h2q.425 0 .713.288T23 12t-.288.713T22 13zm-8.712 9.713Q11 22.425 11 22v-2q0-.425.288-.712T12 19t.713.288T13 20v2q0 .425-.288.713T12 23t-.712-.288M5.65 7.05l-1.425-1.4q-.3-.3-.3-.725t.3-.7q.275-.275.7-.275t.7.275L7.05 5.65q.275.275.275.7t-.275.7q-.3.275-.7.275t-.7-.275m12.7 12.725l-1.4-1.425q-.275-.3-.275-.712t.275-.688t.688-.275t.712.275l1.425 1.4q.3.275.288.7t-.288.725q-.3.3-.725.3t-.7-.3M2 13q-.425 0-.712-.288T1 12t.288-.712T2 11h2q.425 0 .713.288T5 12t-.288.713T4 13zm2.225 6.775q-.275-.275-.275-.7t.275-.7L5.65 16.95q.275-.275.687-.275t.713.275q.3.3.3.713t-.3.712l-1.4 1.4q-.3.3-.725.3t-.7-.3M7.75 16.25Q6 14.5 6 12t1.75-4.25T12 6t4.25 1.75T18 12t-1.75 4.25T12 18t-4.25-1.75"/>',guc:'<path fill="currentColor" d="M9 15H5.9q-.6 0-.888-.537t.063-1.038l7.475-10.75q.25-.35.65-.487t.825.012t.625.525t.15.8L14 10h3.875q.65 0 .913.575t-.163 1.075L10.4 21.5q-.275.325-.675.425t-.775-.075t-.587-.537t-.163-.788z"/>',kupa:'<path fill="currentColor" d="M7 10.8V7H5v1q0 .95.55 1.713T7 10.8m10 0q.9-.325 1.45-1.088T19 8V7h-2zM11 19v-3.1q-1.225-.275-2.187-1.037T7.4 12.95q-1.875-.225-3.137-1.637T3 8V7q0-.825.588-1.412T5 5h2q0-.825.588-1.412T9 3h6q.825 0 1.413.588T17 5h2q.825 0 1.413.588T21 7v1q0 1.9-1.263 3.313T16.6 12.95q-.45 1.15-1.412 1.913T13 15.9V19h3q.425 0 .713.288T17 20t-.288.713T16 21H8q-.425 0-.712-.288T7 20t.288-.712T8 19z"/>',yine:'<path fill="currentColor" d="M9.825 20.7q-2.575-.725-4.2-2.837T4 13q0-1.425.475-2.713t1.35-2.362q.275-.3.675-.313t.725.313q.275.275.288.675t-.263.75q-.6.775-.925 1.7T6 13q0 2.025 1.188 3.613t3.062 2.162q.325.1.538.375t.212.6q0 .5-.35.788t-.825.162m4.35 0q-.475.125-.825-.175t-.35-.8q0-.3.213-.575t.537-.375q1.875-.6 3.063-2.175T18 13q0-2.5-1.75-4.25T12 7h-.075l.4.4q.275.275.275.7t-.275.7t-.7.275t-.7-.275l-2.1-2.1q-.15-.15-.212-.325T8.55 6t.063-.375t.212-.325l2.1-2.1q.275-.275.7-.275t.7.275t.275.7t-.275.7l-.4.4H12q3.35 0 5.675 2.325T20 13q0 2.725-1.625 4.85t-4.2 2.85"/>',foto:'<path fill="currentColor" d="M12 17.5q1.875 0 3.188-1.312T16.5 13t-1.312-3.187T12 8.5T8.813 9.813T7.5 13t1.313 3.188T12 17.5m0-2q-1.05 0-1.775-.725T9.5 13t.725-1.775T12 10.5t1.775.725T14.5 13t-.725 1.775T12 15.5M4 21q-.825 0-1.412-.587T2 19V7q0-.825.588-1.412T4 5h3.15L8.4 3.65q.275-.3.663-.475T9.875 3h4.25q.425 0 .813.175t.662.475L16.85 5H20q.825 0 1.413.588T22 7v12q0 .825-.587 1.413T20 21z"/>',canli:'<path fill="currentColor" d="M4 12q0 1.4.425 2.638t1.225 2.237q.275.35.275.763t-.3.712t-.725.288t-.7-.363q-1.05-1.3-1.625-2.887T2 12t.575-3.4T4.2 5.725q.275-.35.7-.363t.725.288t.3.712t-.275.763q-.8 1.025-1.225 2.263T4 12m4 0q0 .575.15 1.088t.425.962q.225.35.213.775t-.313.725t-.725.288t-.65-.363q-.525-.725-.812-1.625T6 12q0-.975.288-1.862T7.1 8.525q.25-.35.663-.35t.712.3t.313.713t-.213.762q-.275.45-.425.963T8 12m2.588 1.413Q10 12.825 10 12t.588-1.412T12 10t1.413.588T14 12t-.587 1.413T12 14t-1.412-.587M16 12q0-.575-.15-1.088t-.425-.962q-.225-.35-.2-.775t.325-.725t.7-.287t.65.362q.525.725.813 1.613T18 12q0 .95-.288 1.85t-.812 1.625q-.225.35-.65.35t-.725-.3t-.312-.712t.212-.763q.275-.45.425-.962T16 12m4 0q0-1.4-.425-2.637T18.35 7.125q-.275-.35-.288-.763t.288-.712t.738-.288t.712.363Q20.85 7 21.425 8.6T22 12t-.575 3.388t-1.625 2.887q-.275.35-.7.363t-.725-.288t-.3-.712t.275-.763q.8-1.025 1.225-2.262T20 12"/>',dur:'<path fill="currentColor" d="M16 19q-.825 0-1.412-.587T14 17V7q0-.825.588-1.412T16 5t1.413.588T18 7v10q0 .825-.587 1.413T16 19m-8 0q-.825 0-1.412-.587T6 17V7q0-.825.588-1.412T8 5t1.413.588T10 7v10q0 .825-.587 1.413T8 19"/>',oyna:'<path fill="currentColor" d="M8 17.175V6.825q0-.425.3-.713t.7-.287q.125 0 .263.037t.262.113l8.15 5.175q.225.15.338.375t.112.475t-.112.475t-.338.375l-8.15 5.175q-.125.075-.262.113T9 18.175q-.4 0-.7-.288t-.3-.712"/>',sol:'<path fill="currentColor" d="m10.8 12l3.9 3.9q.275.275.275.7t-.275.7t-.7.275t-.7-.275l-4.6-4.6q-.15-.15-.212-.325T8.425 12t.063-.375t.212-.325l4.6-4.6q.275-.275.7-.275t.7.275t.275.7t-.275.7z"/>',sag:'<path fill="currentColor" d="M12.6 12L8.7 8.1q-.275-.275-.275-.7t.275-.7t.7-.275t.7.275l4.6 4.6q.15.15.213.325t.062.375t-.062.375t-.213.325l-4.6 4.6q-.275.275-.7.275t-.7-.275t-.275-.7t.275-.7z"/>',ayar:'<path fill="currentColor" d="M10.825 22q-.675 0-1.162-.45t-.588-1.1L8.85 18.8q-.325-.125-.612-.3t-.563-.375l-1.55.65q-.625.275-1.25.05t-.975-.8l-1.175-2.05q-.35-.575-.2-1.225t.675-1.075l1.325-1Q4.5 12.5 4.5 12.337v-.675q0-.162.025-.337l-1.325-1Q2.675 9.9 2.525 9.25t.2-1.225L3.9 5.975q.35-.575.975-.8t1.25.05l1.55.65q.275-.2.575-.375t.6-.3l.225-1.65q.1-.65.588-1.1T10.825 2h2.35q.675 0 1.163.45t.587 1.1l.225 1.65q.325.125.613.3t.562.375l1.55-.65q.625-.275 1.25-.05t.975.8l1.175 2.05q.35.575.2 1.225t-.675 1.075l-1.325 1q.025.175.025.338v.674q0 .163-.05.338l1.325 1q.525.425.675 1.075t-.2 1.225l-1.2 2.05q-.35.575-.975.8t-1.25-.05l-1.5-.65q-.275.2-.575.375t-.6.3l-.225 1.65q-.1.65-.587 1.1t-1.163.45zm1.225-6.5q1.45 0 2.475-1.025T15.55 12t-1.025-2.475T12.05 8.5q-1.475 0-2.488 1.025T8.55 12t1.013 2.475T12.05 15.5"/>',yildiz:'<path fill="currentColor" d="m12 17.275l-4.15 2.5q-.275.175-.575.15t-.525-.2t-.35-.437t-.05-.588l1.1-4.725L3.775 10.8q-.25-.225-.312-.513t.037-.562t.3-.45t.55-.225l4.85-.425l1.875-4.45q.125-.3.388-.45t.537-.15t.537.15t.388.45l1.875 4.45l4.85.425q.35.05.55.225t.3.45t.038.563t-.313.512l-3.675 3.175l1.1 4.725q.075.325-.05.588t-.35.437t-.525.2t-.575-.15z"/>',sure:'<path fill="currentColor" d="M10 3q-.425 0-.712-.288T9 2t.288-.712T10 1h4q.425 0 .713.288T15 2t-.288.713T14 3zm2.713 10.713Q13 13.425 13 13V9q0-.425-.288-.712T12 8t-.712.288T11 9v4q0 .425.288.713T12 14t.713-.288m-4.2 7.576q-1.638-.713-2.863-1.938t-1.937-2.863T3 13t.713-3.488T5.65 6.65t2.863-1.937T12 4q1.55 0 2.975.5t2.675 1.45l.7-.7q.275-.275.7-.275t.7.275t.275.7t-.275.7l-.7.7Q20 8.6 20.5 10.025T21 13q0 1.85-.713 3.488T18.35 19.35t-2.863 1.938T12 22t-3.488-.712"/>',temiz:'<path fill="currentColor" d="M11.25 22q-.825 0-1.662-.187t-1.713-.538q.3-3.025 1.75-5.65T13.35 11q-2.75 1.4-4.762 3.7t-2.813 5.25q-.1-.075-.187-.162L5.4 19.6q-1.175-1.175-1.787-2.625T3 13.95q0-1.7.675-3.25T5.55 7.95Q7.3 6.2 9.888 5.5t6.987-.5q.65.025 1.2.288t.975.687t.675.988t.3 1.212q.15 4.5-.525 7.025t-2.4 4.25q-1.225 1.225-2.738 1.888T11.25 22"/>',ses:'<path fill="currentColor" d="M19 11.975q0-2.075-1.1-3.787t-2.95-2.563q-.375-.175-.55-.537t-.05-.738q.15-.4.538-.575t.787 0Q18.1 4.85 19.55 7.063T21 11.974t-1.45 4.913t-3.875 3.287q-.4.175-.788 0t-.537-.575q-.125-.375.05-.737t.55-.538q1.85-.85 2.95-2.562t1.1-3.788M7 15H4q-.425 0-.712-.288T3 14v-4q0-.425.288-.712T4 9h3l3.3-3.3q.475-.475 1.088-.213t.612.938v11.15q0 .675-.612.938T10.3 18.3zm9.5-3q0 1.05-.475 1.988t-1.25 1.537q-.25.15-.513.013T14 15.1V8.85q0-.3.263-.437t.512.012q.775.625 1.25 1.575t.475 2"/>',sessiz:'<path fill="currentColor" d="M16.775 19.575q-.275.175-.55.325t-.575.275q-.375.175-.762 0t-.538-.575q-.15-.375.038-.737t.562-.538q.1-.05.188-.1t.187-.1L12 14.8v2.775q0 .675-.612.938T10.3 18.3L7 15H4q-.425 0-.712-.288T3 14v-4q0-.425.288-.712T4 9h2.2L2.1 4.9q-.275-.275-.275-.7t.275-.7t.7-.275t.7.275l17 17q.275.275.275.7t-.275.7t-.7.275t-.7-.275zm2.225-7.6q0-2.075-1.1-3.787t-2.95-2.563q-.375-.175-.55-.537t-.05-.738q.15-.4.538-.575t.787 0Q18.1 4.85 19.55 7.05T21 11.975q0 .825-.15 1.638t-.425 1.562q-.2.55-.612.688t-.763.012t-.562-.45t-.013-.75q.275-.65.4-1.312T19 11.975m-4.225-3.55Q15.6 8.95 16.05 10t.45 2v.25q0 .125-.025.25q-.05.325-.35.425t-.55-.15L14.3 11.5q-.15-.15-.225-.337T14 10.775V8.85q0-.3.263-.437t.512.012M9.75 6.95Q9.6 6.8 9.6 6.6t.15-.35l.55-.55q.475-.475 1.087-.213t.613.938V8q0 .35-.3.475t-.55-.125z"/>',kapat:'<path fill="currentColor" d="m12 13.4l-4.9 4.9q-.275.275-.7.275t-.7-.275t-.275-.7t.275-.7l4.9-4.9l-4.9-4.9q-.275-.275-.275-.7t.275-.7t.7-.275t.7.275l4.9 4.9l4.9-4.9q.275-.275.7-.275t.7.275t.275.7t-.275.7L13.4 12l4.9 4.9q.275.275.275.7t-.275.7t-.7.275t-.7-.275z"/>',ev:'<path fill="currentColor" d="M4 19v-9q0-.475.213-.9t.587-.7l6-4.5q.525-.4 1.2-.4t1.2.4l6 4.5q.375.275.588.7T20 10v9q0 .825-.588 1.413T18 21h-3q-.425 0-.712-.288T14 20v-5q0-.425-.288-.712T13 14h-2q-.425 0-.712.288T10 15v5q0 .425-.288.713T9 21H6q-.825 0-1.412-.587T4 19"/>',tamam:'<path fill="currentColor" d="m9.55 15.15l8.475-8.475q.3-.3.7-.3t.7.3t.3.713t-.3.712l-9.175 9.2q-.3.3-.7.3t-.7-.3L4.55 13q-.3-.3-.288-.712t.313-.713t.713-.3t.712.3z"/>',ruzgar:'<path fill="currentColor" d="M11.5 20q-.8 0-1.487-.4T8.9 18.5q-.275-.5-.012-1T9.7 17q.325 0 .575.2t.45.45q.125.175.338.263T11.5 18q.425 0 .713-.288T12.5 17t-.288-.712T11.5 16H3q-.425 0-.712-.288T2 15t.288-.712T3 14h8.5q1.25 0 2.125.875T14.5 17t-.875 2.125T11.5 20M3 10q-.425 0-.712-.288T2 9t.288-.712T3 8h12.5q.625 0 1.063-.437T17 6.5t-.437-1.062T15.5 5q-.4 0-.75.188t-.55.537q-.175.3-.425.538t-.6.237q-.5 0-.812-.375t-.163-.8q.35-1.05 1.263-1.687T15.5 3q1.45 0 2.475 1.025T19 6.5t-1.025 2.475T15.5 10zm16.95 7.7q-.5.225-.975-.062T18.5 16.8q0-.35.238-.587t.537-.413q.35-.2.538-.55T20 14.5q0-.625-.437-1.062T18.5 13H3q-.425 0-.712-.288T2 12t.288-.712T3 11h15.5q1.45 0 2.475 1.025T22 14.5q0 1.05-.55 1.913t-1.5 1.287"/>',konum:'<path fill="currentColor" d="M11 21.95v-1q-3.125-.35-5.363-2.587T3.05 13h-1q-.425 0-.712-.288T1.05 12t.288-.712T2.05 11h1q.35-3.125 2.588-5.363T11 3.05v-1q0-.425.288-.712T12 1.05t.713.288t.287.712v1q3.125.35 5.363 2.588T20.95 11h1q.425 0 .713.288t.287.712t-.287.713t-.713.287h-1q-.35 3.125-2.587 5.363T13 20.95v1q0 .425-.288.713T12 22.95t-.712-.287T11 21.95m5.95-5Q19 14.9 19 12t-2.05-4.95T12 5T7.05 7.05T5 12t2.05 4.95T12 19t4.95-2.05m-7.775-2.125Q8 13.65 8 12t1.175-2.825T12 8t2.825 1.175T16 12t-1.175 2.825T12 16t-2.825-1.175"/>'},ot=(r,e="")=>`<svg class="ik ${e}" viewBox="0 0 24 24" aria-hidden="true">${pm[r]||""}</svg>`;var dt=(r,e=document)=>e.querySelector(r),Qe=Object.fromEntries(new URLSearchParams(location.search)),Lr=(r,e)=>{try{return JSON.parse(localStorage.getItem("yo_"+r))??e}catch{return e}},eo=(r,e)=>{try{localStorage.setItem("yo_"+r,JSON.stringify(e))}catch{}},Ir=r=>`${Math.floor(r/60)}:${(r%60).toFixed(1).padStart(4,"0")}`.replace(".",","),Aa={acik:"Açık",bulut:"Bulutlu",yagmur:"Yağmur",sis:"Sis",kar:"Kar"},he=Object.assign({renk:0,harita:"sahil",hava:"acik",saat:"aksam",zor:"orta",gaz:1,ses:1,mod:"yaris",plaka:"34 YLD 210",cam:"arka",tur:"5",yol:"uzun",yer:"tel",egim:0},Lr("sec",{}));for(let r of["harita","hava","saat","zor","mod","plaka","tur","yol"])Qe[r]&&(he[r]=Qe[r]);Qe.renk&&(he.renk=+Qe.renk);var fm={2:"2",5:"5",10:"10",kupa:"Kupa"},mm={uzun:"Uzun yol",tek:"Tek yer"},Cr=[["orman","acik","gunduz"],["sahil","acik","aksam"],["tokyo","yagmur","gece"],["kar","kar","gunduz"],["orman","sis","gunduz"],["sahil","bulut","gunduz"],["tokyo","acik","aksam"],["kar","acik","aksam"],["orman","yagmur","aksam"],["sahil","acik","gunduz"],["tokyo","acik","gece"],["orman","acik","gece"]],Vc=+(Qe.etap||8e3),gm=()=>he.mod==="surus"&&he.yol==="uzun",ed=()=>he.mod==="yaris"&&he.tur==="kupa",to=[["orman","acik","gunduz"],["sahil","acik","aksam"],["kar","kar","gunduz"],["tokyo","yagmur","gece"]],vm=[10,7,5,3,2,1],bm=["Sen","Poyraz","Lodos","Karayel","Meltem","Bora"],Mt=null,Yt=null,wa=null,jc=["orman","sahil","tokyo"],td=()=>Ta==="yolcu"&&he.yer==="arac",Vi=()=>eo("sec",he),St=dt("#ui"),Ue=window.Yolda,X,Ta=Qe.rol||"",Dt={hiz:-1,hava:"acik",saat:"gunduz",dz:0};CanvasRenderingContext2D.prototype.roundRect||=function(r,e,t,i,n){n=Math.min(+((n==null?void 0:n[0])??n)||0,t/2,i/2),this.moveTo(r+n,e),this.arcTo(r+t,e,r+t,e+i,n),this.arcTo(r+t,e+i,r,e+i,n),this.arcTo(r,e+i,r,e,n),this.arcTo(r,e,r+t,e,n),this.closePath()};window.addEventListener("error",r=>{var e;return(e=Ue==null?void 0:Ue.hata)==null?void 0:e.call(Ue,String(r.message).slice(0,200))});window.addEventListener("unhandledrejection",r=>{var e,t;return(t=Ue==null?void 0:Ue.hata)==null?void 0:t.call(Ue,String(((e=r.reason)==null?void 0:e.message)||r.reason).slice(0,200))});var Qu;try{X=new $s(dt("#o"))}catch(r){throw St.className="yukle",St.innerHTML='<div class="cam yk"><b>Oyun açılamadı</b><span>Bu ekran üç boyutlu görüntüyü desteklemiyor</span></div>',(Qu=Ue==null?void 0:Ue.hata)==null||Qu.call(Ue,"webgl "+r.message),r}X.base=window.VARLIK||"../varlik/";var ke="",tn=0,Pt=!1,Xu=0,ct=null,Ft=(r,e,t="")=>`<div class="cam ${r}" ${t}>${e}</div>`,id=()=>Ue?Bt("yuv",ot("kapat"),"Oyunu kapat",'data-a="kapat"'):"",Bt=(r,e,t,i="")=>`<button class="cam dg ${r}" aria-label="${t}" ${i}>${e}</button>`;function Ku(){if(!he.ses||ct)return;let r=window.AudioContext||window.webkitAudioContext;if(!r)return;let e=new r,t=e.createGain(),i=e.createOscillator(),n=e.createOscillator(),a=e.createBiquadFilter(),s=e.createGain(),o=e.createBuffer(1,e.sampleRate*2,e.sampleRate),l=o.getChannelData(0),c=e.createBufferSource(),h=e.createBiquadFilter(),u=e.createGain(),d=0;for(let p=0;p<l.length;p++)d=d*.97+(Math.random()*2-1)*.1,l[p]=d*2;i.type="sawtooth",n.type="triangle",a.type="lowpass",a.frequency.value=420,s.gain.value=0,u.gain.value=0,c.buffer=o,c.loop=!0,h.type="bandpass",h.frequency.value=500,h.Q.value=.4,i.connect(a),n.connect(a),a.connect(s).connect(t),c.connect(h).connect(u).connect(t),t.gain.value=.5,t.connect(e.destination),i.start(),n.start(),c.start(),ct={a:e,v:t,m1:i,m2:n,lp:a,mg:s,nf:h,ng:u}}function xm(r,e,t,i){if(!ct)return;let n=ct.a.currentTime,a=Math.min(1,r%14/14),s=46+r*.9+a*34+e*8;ct.m1.frequency.setTargetAtTime(s,n,.08),ct.m2.frequency.setTargetAtTime(s*2.01,n,.08),ct.lp.frequency.setTargetAtTime(260+r*11+e*240,n,.1),ct.mg.gain.setTargetAtTime(Pt?0:.05+e*.05,n,.1),ct.ng.gain.setTargetAtTime(Pt?0:Math.min(.5,r*.006+t*.9+(i?.25:0)),n,.08),ct.nf.frequency.setTargetAtTime(t>.06?1300:i?240:420+r*9,n,.1)}var Hc=(r,e=.16)=>{if(!ct)return;let t=ct.a.createOscillator(),i=ct.a.createGain(),n=ct.a.currentTime;t.frequency.value=r,i.gain.setValueAtTime(.16,n),i.gain.exponentialRampToValueAtTime(.001,n+e),t.connect(i).connect(ct.v),t.start(),t.stop(n+e)};function Jt(){var t;ke==="canli"&&Object.assign(he,Lr("sec",{})),Mt=null,ke="garaj",X.renk=he.renk,(t=X.plakaYaz)==null||t.call(X,he.plaka),X.garaj({kay:innerWidth>innerHeight?.15:0,fov:innerWidth>innerHeight?25:42}),X.derle(),St.className="garaj";let r=Lr("rekor",{}),e=Object.values(r).filter(Boolean).sort((i,n)=>i-n)[0];St.innerHTML=`<div class="ust"><div class="ad"><b>Corolla</b><span>1.8 Hybrid · E210</span></div><div class="bos"></div>${Ta==="yolcu"?Ft("sira yer",`<button data-s="yer:tel" class="${he.yer==="arac"?"":"on"}">Telefonda</button><button data-s="yer:arac" class="${he.yer==="arac"?"on":""}">Araç ekranında</button>`):""}${Ft("hap",ot("kupa")+`<b>${e?Ir(e):"–"}</b><span>en iyi tur</span>`)}${Bt("yuv",ot(he.ses?"ses":"sessiz"),"Ses",'data-a="ses"')}${id()}</div>
	<div class="modlar">${[["yaris","bayrak","Yarış","Altı araba. İki turdan dört yarışlık kupaya."],["surus","yol","Sürüş","Yarış yok. Bitmeyen yol, değişen hava ve gün."]].map(i=>Bt("mod"+(he.mod===i[0]?" on":""),`<i>${ot(i[1])}</i><div><b>${i[2]}</b><span>${i[3]}</span></div>`,i[2],`data-mod="${i[0]}"`)).join("")}</div>
	<div class="alt">${Ft("renk",Bi.map((i,n)=>`<button aria-label="${i[0]}" data-renk="${n}" class="${n===he.renk?"on":""}" style="--c:#${i[1].toString(16).padStart(6,"0")}"></button>`).join("")+`<span>${Bi[he.renk][0]}</span>`)}
	${Ft("plk",`<em></em><input aria-label="Plaka" ${Ta==="arac"?"readonly":""} maxlength="11" value="${he.plaka.replace(/[^0-9A-ZÇĞİÖŞÜ ]/g,"")}">`)}<div class="bos"></div>${Bt("ana","Harita seç"+ot("sag"),"Harita seç",'data-a="sec"')}</div><div id="bil"></div>`}function qc(){ke="sec";let r=he.mod==="yaris",e=ed();St.className="sec"+(e?" kp":"");let t=(i,n,a,s)=>Ft("sira",`<u>${i}</u>`+Object.entries(n).map(([o,l])=>`<button data-s="${a}:${o}" class="${he[a]===o?"on":""}">${s?ot(s[o]||o):""}<span>${Array.isArray(l)?l[0]:l}</span></button>`).join(""));St.innerHTML=`<div class="ark" style="background-image:url(${io(he.harita)})"></div><div class="ust"><div class="ad"><b>${r?"Yarış":"Sürüş"}</b><span>Nerede, nasıl bir günde?</span></div><div class="bos"></div>${Bt("yuv",ot("araba"),"Garaj",'data-a="garaj"')}</div>
	<div class="har">${(e?to.map(i=>[i[0],ui[i[0]]]):Object.entries(ui)).map(([i,n])=>`<button class="kart ${he.harita===i?"on":""}" data-s="harita:${i}" style="background-image:url(${io(i)})"><div><b>${n.ad}</b><span>${e?to.findIndex(a=>a[0]===i)+1+". yarış":n.alt}</span></div></button>`).join("")}</div>
	<div class="sec2">${t("Hava",Aa,"hava",{})}${r?t("Rakipler",Zs,"zor"):Ft("hap lim",`<b>${zc[he.harita]}</b><span>km/s sınır</span>`)}</div>
	<div class="alt">${t("Zaman",ya,"saat",{})}${r?t("Tur",fm,"tur"):t("Yol",mm,"yol")}<div class="bos"></div>${Bt("ana",ot("oyna")+(td()?"Araçta başlat":"Başla"),"Başla",'data-a="basla"')}</div><div id="bil"></div>`}var io=r=>`${window.VARLIK||"../varlik/"}r_${r}.webp`;function Xc(r){let e=he.mod==="yaris";St.className="hud "+(r?"canli":e?"y":"s");let t=Ft("har2",`<svg viewBox="0 0 100 100"><path d="${X.path}"/><g id="nok"></g></svg>`);if(r){St.innerHTML=`<div class="ust">${Ft("hap cn",'<i class="nb"></i><b>Canlı</b><span id="cy">arabanla birlikte gidiyor</span>')}<div class="bos"></div>${Bt("oy",ot("oyna")+"Oyna","Oyna",'data-a="garaj" id="oyna" hidden')}${Ft("hap",ot(he.hava==="acik"?he.saat:he.hava)+`<b>${Aa[he.hava]}</b>`)}${id()}</div><div class="alt">${Ft("hizb",'<b id="hz">0</b><span>km/s</span>')}<div class="bos"></div>${t}</div>`;return}St.innerHTML=`<div class="ust">${e?Ft("yer",`<b id="yr">6</b><span>/6</span><div><u>Tur</u><b id="tr">1/${X.turSay}</b></div><div><u>Süre</u><b id="sr">0:00,0</b></div>`):Ft("yer",'<b id="kt">×1</b><div class="gn"><u>Temiz sürüş</u><p class="cb"><i id="tz"></i></p></div><div><u>Puan</u><b id="pn">0</b></div><div><u>Yol</u><b id="km">0,0 km</b></div>')}<div class="bos"></div>${t}<div class="dik">${Bt("yuv",ot("dur"),"Duraklat",'data-a="dur"')}${Bt("yuv",ot("foto"),"Kamera",'data-a="cam"')}</div></div>
	<div id="orta"></div><div id="bil"></div>
	<div class="alt"><div class="cam yonl" id="dir"><i class="l">${ot("sol")}</i><i class="r">${ot("sag")}</i><em id="tpz"></em></div><div class="bos"></div>
	<div class="hizb2"><b id="hz">0</b><span>km/s</span>${e?"":`<u id="lm">${X.limit}</u>`}</div><div class="bos"></div>
	<div class="ped">${e?`<button class="cam pd gc" id="gc" aria-label="Güç"><svg viewBox="0 0 80 80"><circle cx="40" cy="40" r="36"/><circle id="gh" class="d" cx="40" cy="40" r="36" pathLength="100"/></svg>${ot("guc")}<span>Güç</span></button>`:""}<button class="cam pd fr" id="fr" aria-label="Fren"><b></b><span>Fren</span></button>${he.gaz?"":'<button class="cam pd gz" id="gz" aria-label="Gaz"><b></b><span>Gaz</span></button>'}</div></div>`,_m()}function _m(){let r=dt("#dir"),e=dt("#tpz"),t=null,i=0,n=s=>{let o=r.getBoundingClientRect(),l=Math.max(-1,Math.min(1,(s.clientX-o.left-o.width/2)/(o.width/2-24)));X.in.steer=Math.sign(l)*Math.pow(Math.abs(l),1.35),e.style.transform=`translateX(${l*(o.width/2-30)}px)`};r.onpointerdown=s=>{t=s.pointerId,r.setPointerCapture(t),n(s)},r.onpointermove=s=>{s.pointerId===t&&n(s)},r.onpointerup=r.onpointercancel=()=>{t=null,X.in.steer=0,e.style.transform=""};let a=(s,o)=>{let l=dt(s);l&&(l.onpointerdown=c=>{l.setPointerCapture(c.pointerId),X.in[o]=1,l.classList.add("on")},l.onpointerup=l.onpointercancel=()=>{X.in[o]=0,l.classList.remove("on")})};a("#gc","guc"),a("#fr","fren"),a("#gz","gas"),X.in={steer:0,gas:he.gaz?1:0,fren:0,guc:0}}var Yu,nn=(r,e)=>{let t=dt("#bil");t&&(t.innerHTML=Ft("hap",(e?ot(e):"")+`<b>${r}</b>`),t.className="on",clearTimeout(Yu),Yu=setTimeout(()=>t.className="",1700))},nd=r=>r.canli?[jc[r.i%3],Dt.hava,Dt.saat]:Cr[r.i];async function ym(){var l;let r=Mt,e=nd(r);if(!e||r.gec)return;r.gec=1;let t=document.createElement("div");t.id="tunel",t.innerHTML=`<div><span>${r.canli?"Sırada":((r.km+X.yolu)/1e3|0)+". kilometre"}</span><b>${ui[e[0]].ad}</b><span>${Aa[e[1]]} · ${ya[e[2]]}</span></div>`,St.append(t),requestAnimationFrame(()=>t.classList.add("on")),await new Promise(c=>setTimeout(c,750));let i={puan:X.puan,temiz:X.temiz,kat:X.kat,sure:X.sure},n=X.cars[0].v;r.km+=X.yolu,X.yolu=0,r.bas=0;let a={harita:e[0],hava:e[1],saat:e[2]};try{await X.yukle(a)}catch{r.gec=0,r.bas=0,t.remove();return}if(Mt!==r||ke==="garaj"||(X.basla({...X.o,...a,v:n,s:60}),await X.derle(),Mt!==r||ke==="garaj"))return;Object.assign(X,i),r.i=(r.i+1)%Cr.length,!r.canli&&Cr[r.i][0]===a.harita&&(r.i=(r.i+1)%Cr.length),r.gec=0,r.on=0,r.canli&&(Object.assign(he,a),Xc(1),St.append(t));let s=dt(".har2 path");s&&s.setAttribute("d",X.path);let o=dt("#lm");o&&(o.textContent=X.limit),X.yerlestir(1/60),X.ciz(),tn=performance.now(),Rr=0,Qe.dene&&console.log("etap",r.canli||"",r.km|0,a.harita,a.hava,a.saat,"hiz",Math.round(n*3.6),Math.round(X.cars[0].v*3.6),"geo",X.ren.info.memory.geometries,"doku",X.ren.info.memory.textures,"js",((l=performance.memory)==null?void 0:l.usedJSHeapSize)>>20,"puan",X.puan|0),t.classList.remove("on"),setTimeout(()=>t.remove(),800)}async function Pr(r={}){var e,t;if(td()&&!r.canli){if(Dt.hiz>=8){nn("Araba giderken oyun telefonda kalır");return}Ue==null||Ue.arac("basla",JSON.stringify(he)),ad();return}Mt=null,ed()&&!r.canli?((!Yt||Yt.i>=4)&&(Yt={i:0,p:[0,0,0,0,0,0]}),[he.harita,he.hava,he.saat]=to[Yt.i]):Yt=null,gm()&&!r.canli&&(Mt={i:(Cr.findIndex(n=>n[0]===he.harita)+1)%Cr.length,km:0}),r.canli&&(Mt={canli:1,i:jc.indexOf(he.harita)+1,km:0}),ke="yukle",St.className="yukle",St.innerHTML=`<div class="ark" style="background-image:url(${io(he.harita)})"></div>${Ft("yk",`<b>${ui[he.harita].ad}</b><span>${Aa[he.hava]} · ${ya[he.saat]}</span><p class="cb"><i></i></p>`)}`,await new Promise(i=>setTimeout(i,60));try{await X.yukle(he)}catch(i){(e=Ue==null?void 0:Ue.hata)==null||e.call(Ue,i.message),Jt();return}if(ke==="yukle"){try{X.renk=he.renk,X.basla({harita:he.harita,hava:he.hava,saat:he.saat,mod:he.mod,zor:he.zor,plaka:he.plaka,cam:he.cam,s:+(Qe.s||60),v:0,tur:he.tur==="kupa"?4:+he.tur,...r}),await X.derle()}catch(i){(t=Ue==null?void 0:Ue.hata)==null||t.call(Ue,"dünya: "+i.message),Jt(),nn("Bu yer açılamadı");return}ke==="yukle"&&(X.yerlestir(1/60),X.ciz(),tn=performance.now(),Rr=0,Pt=!1,ke=r.canli?"canli":"oyun",X.olay=(i,n)=>{var a;if(i==="basla"&&(Hc(990,.5),nn("Başla!")),i==="tur"&&n){let s=he.harita,o=Lr("rekor",{});!o[s]||n<o[s]?(o[s]=n,eo("rekor",o),nn(`En iyi tur ${Ir(n)}`,"kupa")):nn(`Tur ${Ir(n)}`,"sure")}i==="kat"&&(nn(`Temiz sürüş ×${n}`,"temiz"),Hc(700)),i==="carp"&&((a=navigator.vibrate)==null||a.call(navigator,40)),i==="bitti"&&setTimeout(rd,1800,n)},Xc(!!r.canli))}}function rd(r){if(ke!=="oyun")return;ke="bitti",St.className="bitti";let e=r.sira<=3?4-r.sira:0,t="",i="Yeniden yarış";if(Yt){r.dizi.forEach((a,s)=>Yt.p[a]+=vm[s]),Yt.i++;let n=Yt.p.map((a,s)=>[a,s]).sort((a,s)=>s[0]-a[0]||a[1]-s[1]);t=`<div class="tbl">${n.map(([a,s],o)=>`<div class="${s?"":"ben"}"><u>${o+1}</u><b>${bm[s]}</b><span>${a}</span></div>`).join("")}</div>`,i=Yt.i<4?"Sıradaki: "+ui[to[Yt.i][0]].ad:"Yeni kupa",Yt.i>=4&&(r={...r,sira:1+n.findIndex(a=>!a[1]),kupa:1})}window.yolda.sonuc={sira:r.sira,dv:i},St.innerHTML=Ft("sonuc",`<div class="yl">${[1,2,3].map(n=>`<i class="${n<=e?"on":""}">${ot("yildiz")}</i>`).join("")}</div><h1>${r.sira}. oldun</h1>${t}<div class="uc"><div><u>Toplam</u><b>${Ir(r.sure)}</b></div><div><u>En iyi tur</u><b>${Ir(r.tur)}</b></div><div><u>Harita</u><b>${ui[he.harita].ad}</b></div></div><div class="iki">${Bt("",ot("araba")+"Garaj","Garaj",'data-a="garaj"')}${Bt("ana",(Yt&&Yt.i<4?ot("oyna"):ot("yine"))+i,i,'data-a="basla"')}</div>`)}function Mm(){let r=Lr("sec",{});Object.assign(he,{harita:Dt.hava==="kar"?"kar":jc.includes(r.harita)?r.harita:"orman",hava:Dt.hava,saat:Dt.saat,mod:"surus"}),Yt=null,Pt=!1,Pr({canli:1,auto:1,v:Math.max(0,Dt.hiz)/3.6,vt:Math.max(0,Dt.hiz)/3.6})}var ut={s:0,f:0,g:1,u:0,tut:null,sen:0},Fc=0,Ju="";function ad(){ke="kumanda",wa=null,ut.s=ut.f=ut.u=0,ut.g=he.gaz?1:0;let r=he.mod==="yaris";St.className="kumanda",St.innerHTML=`<div class="ark" style="background-image:url(${io(he.harita)})"></div><div class="ust">${Ft("hap cn",`<i class="nb"></i><b>Araç ekranında</b><span id="kh">${ui[he.harita].ad}</span>`)}<div class="bos"></div>${Ft("hap",'<b id="k1">–</b><span id="k2"></span>')}${Bt("yuv",ot("dur"),"Duraklat",'data-k="dur"')}${Bt("yuv",ot("foto"),"Kamera",'data-k="cam"')}${Bt("yuv",ot("araba"),"Oyundan çık",'data-k="garaj"')}</div>
	<div class="ort"><div class="dirk" id="dk"><svg viewBox="0 0 200 200"><g id="dg"><circle cx="100" cy="100" r="84" class="a"/><circle cx="100" cy="100" r="84" class="b"/><path d="M24 92h42c8 0 12-4 18-10 9-9 23-9 32 0 6 6 10 10 18 10h42M100 128v52" class="k"/><circle cx="100" cy="100" r="25" class="g"/><path d="M92 16h16" class="u"/></g></svg><span id="dy">Direksiyonu parmağınla çevir</span></div><div class="bos"></div><div class="pdl"><button class="cam pdk" id="pf" aria-label="Fren"><b></b><span>Fren</span></button>${he.gaz?"":'<button class="cam pdk gz" id="pg" aria-label="Gaz"><b></b><span>Gaz</span></button>'}</div>${r?`<button class="cam gck" id="pu" aria-label="Güç"><svg viewBox="0 0 80 80"><circle cx="40" cy="40" r="36"/><circle id="gh" class="d" cx="40" cy="40" r="36" pathLength="100"/></svg>${ot("guc")}<span>Güç</span></button>`:""}</div><div id="bil"></div>`;let e=(s,o)=>{let l=dt(s);l&&(l.onpointerdown=c=>{var h;l.setPointerCapture(c.pointerId),ut[o]=1,l.classList.add("on"),(h=navigator.vibrate)==null||h.call(navigator,12)},l.onpointerup=l.onpointercancel=()=>{ut[o]=0,l.classList.remove("on")})};e("#pf","f"),e("#pg","g"),e("#pu","u");let t=dt("#dk"),i=s=>{let o=dt("#dk svg").getBoundingClientRect();return Math.atan2(s.clientY-o.top-o.height/2,s.clientX-o.left-o.width/2)},n=0,a=0;t.onpointerdown=s=>{t.setPointerCapture(s.pointerId),ut.tut=s.pointerId,n=i(s),a=ut.s},t.onpointermove=s=>{if(s.pointerId!==ut.tut)return;let o=i(s)-n;o=Math.atan2(Math.sin(o),Math.cos(o)),ut.s=Math.max(-1,Math.min(1,a+o/1.15))},t.onpointerup=t.onpointercancel=()=>{ut.tut=null,ut.sen||(ut.s=0)}}window.addEventListener("devicemotion",r=>{var h;let e=ke==="kumanda",t=ke==="oyun"&&he.egim,i=r.accelerationIncludingGravity;if(!(e||t)||!i||i.x==null)return;let{x:n,y:a}=i;if(Math.hypot(n,a)<3)return;let s=((h=screen.orientation)==null?void 0:h.angle)??window.orientation??90,o=(s===90?Math.atan2(a,n):s===270||s===-90?Math.atan2(-a,-n):Math.atan2(-n,a))*57.3,l=Math.max(0,Math.abs(o)-2)/30,c=Math.sign(o)*Math.min(1,l);if(t){X.in.steer=c;return}if(!ut.sen){ut.sen=1;let u=dt("#dy");u&&(u.textContent="Telefonu direksiyon gibi çevir")}ut.tut==null&&(ut.s=ut.s*.6+c*.4)});function sd(r){let e=dt("#dg");e&&(e.style.transform=`rotate(${(ut.s*80).toFixed(1)}deg)`);let t=[ut.s.toFixed(2),ut.f,ut.g,ut.u].join();(t!==Ju&&r-Fc>33||r-Fc>220)&&(Ju=t,Fc=r,Ue==null||Ue.gir(+ut.s.toFixed(2),ut.f,ut.g,ut.u))}window.yolda={arac(r,e,t){if(Dt.hiz=r,Aa[e]&&(Dt.hava=e),ya[t]&&(Dt.saat=t),Ta==="arac"){if(Dt.dz=r<3?Dt.dz+1:0,r>=8&&ke&&ke!=="canli"&&ke!=="yukle"){Mm();return}if(ke==="canli"){X.o.vt=Math.max(0,r)/3.6;let i=dt("#oyna");i&&(i.hidden=Dt.dz<4);let n=dt("#cy");n&&(n.textContent=Dt.dz<4?"arabanla birlikte gidiyor":"araban duruyor")}}},gir(r,e,t,i){ke==="oyun"&&(X.in={steer:r,fren:e,gas:t,guc:i},this.son=performance.now())},komut(r,e){ke==="canli"||ke==="yukle"||(r==="basla"?(e&&(Object.assign(he,JSON.parse(e)),Vi()),Pt&&(Pt=!1),Pr()):r==="dur"?Vn():r==="cam"?od():r==="garaj"&&(Pt=!1,Jt()))},durum(){let r=he.mod==="yaris",e={e:ke,dur:Pt,mod:he.mod,harita:he.harita};return ke==="oyun"&&X.cars&&Object.assign(e,{hz:Math.round(X.cars[0].v*3.6),a:r?String(X.sira()):((((Mt==null?void 0:Mt.km)||0)+X.yolu)/1e3).toFixed(1).replace(".",","),b:r?`/6 · Tur ${Math.max(1,Math.min(X.turSay,X.cars[0].lap+1))}/${X.turSay}`:"km · ×"+X.kat,gu:X.guc,geri:X.hal==="geri"}),ke==="bitti"&&(e.s=this.sonuc),JSON.stringify(e)},durumYaz(r){var n,a;if(ke!=="kumanda"||!r)return;typeof r=="string"&&(r=JSON.parse(r));let e=wa==null?void 0:wa.e;wa=r;let t=(s,o)=>{let l=dt(s);l&&l.textContent!==o&&(l.textContent=o)};if(r.e==="canli"){he.yer="tel",Vi(),Jt(),nn("Araba hareket etti, oyun telefonda sürer");return}t("#k1",r.a||"–"),t("#k2",r.dur?"Durdu":r.b||(r.e==="yukle"?"Yükleniyor":""));let i=dt("#gh");if(i&&(i.style.strokeDashoffset=100-(r.gu||0)*100),r.e==="bitti"&&e!=="bitti"){let s=document.createElement("div");s.id="dr",s.innerHTML=Ft("sonuc",`<h1>${((n=r.s)==null?void 0:n.sira)||""}. oldun</h1><div class="iki">${Bt("",ot("araba")+"Harita seç","Harita seç",'data-k="garaj"')}${Bt("ana",ot("oyna")+(((a=r.s)==null?void 0:a.dv)||"Yeniden yarış"),"Devam",'data-k="basla"')}</div>`),St.append(s)}else if(r.e!=="bitti"){let s=dt("#dr");s&&!r.dur&&s.remove()}},gizle(r){r?(ke==="oyun"&&!Pt&&Vn(),ct==null||ct.a.suspend(),this.uyku=1):(this.uyku=0,(ke!=="oyun"||!Pt)&&(ct==null||ct.a.resume()))},geri(){return ke==="oyun"?(Pt?Jt():Vn(),!0):ke==="kumanda"?(Ue==null||Ue.arac("garaj",""),Jt(),!0):ke==="sec"||ke==="bitti"?(Pt=!1,Jt(),!0):!1}};function Vn(){if(ke!=="oyun")return;Pt=!Pt;let r=dt("#dr");if(!Pt){r==null||r.remove();return}r=document.createElement("div"),r.id="dr",r.innerHTML=Ft("sonuc",`<h1>Durdu</h1><div class="uc"><button data-t="gaz" class="${he.gaz?"on":""}">Otomatik gaz</button>${Ta==="arac"?"":`<button data-t="egim" class="${he.egim?"on":""}">Çevirerek sür</button>`}<button data-t="ses" class="${he.ses?"on":""}">Ses</button></div><div class="iki">${Bt("",ot("araba")+"Garaj","Garaj",'data-a="garaj"')}${Bt("",ot("yine")+"Baştan","Baştan",'data-a="basla"')}${Bt("ana",ot("oyna")+"Devam","Devam",'data-a="dur"')}</div>`),St.append(r)}function od(){let r=["arka","alcak","kus"];he.cam=r[(r.indexOf(he.cam)+1)%3],X.o&&(X.o.cam=he.cam),X.cp=null,Vi()}St.addEventListener("click",r=>{var i,n,a;let e=r.target.closest("button");if(!e)return;ke!=="kumanda"&&Ku();let t=e.dataset;if(t.k){Ue==null||Ue.arac(t.k,""),t.k==="garaj"&&Jt();return}if(t.renk)he.renk=+t.renk,Vi(),Jt();else if(t.mod)he.mod=t.mod,Vi(),Jt();else if(t.s){let[s,o]=t.s.split(":");if(he[s]=o,s==="harita"&&(he.tur==="kupa"&&he.mod==="yaris"&&(he.tur="5"),he.hava=ui[o].hava,he.saat=ui[o].saat),Vi(),s==="yer"){o==="arac"&&Dt.hiz>=8?(he.yer="tel",Vi(),Jt(),nn("Araba giderken oyun telefonda kalır")):Jt();return}let l=(i=dt(".har"))==null?void 0:i.scrollLeft;qc(),dt(".har").scrollLeft=l}else if(t.t)if(he[t.t]=he[t.t]?0:1,Vi(),e.classList.toggle("on"),t.t==="egim")X.in.steer=0;else if(t.t==="ses")he.ses?Ku():(ct==null||ct.a.close(),ct=null);else{let s=Pt;Xc(),Pt=!1,s&&Vn()}else t.a==="ses"?(he.ses=he.ses?0:1,Vi(),he.ses||(ct==null||ct.a.close(),ct=null),Jt()):t.a==="cam"?od():t.a==="kapat"?Ue==null||Ue.kapat():(a=(n={sec:qc,garaj:Jt,basla:()=>{Yt&&Pt&&(Yt=null),Pr()},dur:Vn})[t.a])==null||a.call(n)});St.addEventListener("change",r=>{r.target.matches(".plk input")&&(he.plaka=r.target.value.toLocaleUpperCase("tr").replace(/[^0-9A-ZÇĞİÖŞÜ ]/g,"").trim()||"34 YLD 210",Vi(),Jt())});var _n=(r,e)=>{let t={ArrowLeft:"l",a:"l",ArrowRight:"r",d:"r",ArrowUp:"g",w:"g",ArrowDown:"f",s:"f"," ":"b",Shift:"b"}[r.key];!t||ke!=="oyun"||(r.preventDefault(),_n[t]=e,X.in.steer=(_n.r?1:0)-(_n.l?1:0),X.in.fren=_n.f?1:0,X.in.guc=_n.b?1:0,X.in.gas=he.gaz||_n.g?1:0)};addEventListener("keydown",r=>{r.key==="Escape"?Vn():_n(r,1)});addEventListener("keyup",r=>_n(r,0));document.addEventListener("visibilitychange",()=>{document.hidden&&ke==="oyun"&&!Pt&&Vn()});addEventListener("resize",()=>{ke==="garaj"&&Jt()});var Rr=0,Bc=-1;function Wc(){let r=X.cars[0],e=(i,n)=>{let a=dt(i);a&&a.textContent!==n&&(a.textContent=n)};if((ke!=="canli"||Dt.hiz<0)&&e("#hz",String(Math.round(r.v*3.6))),dt("#nok").innerHTML=X.cars.filter(i=>!i.ters).map(i=>{let n=X.kx(i.c.position);return`<circle cx="${n[0].toFixed(1)}" cy="${n[1].toFixed(1)}" r="${i.me?5.4:3.4}" class="${i.me?"me":""}"/>`}).reverse().join(""),Mt&&!Mt.gec){if(X.yolu>Vc-900&&!Mt.on){Mt.on=1;let i=nd(Mt);X.yukle({harita:i[0],hava:i[1],saat:i[2]}).catch(()=>0)}X.yolu>Vc&&ym()}if(ke==="canli"){Dt.hiz>=0&&e("#hz",String(Dt.hiz));return}if(he.mod==="yaris")e("#yr",String(X.sira())),e("#tr",`${Math.max(1,Math.min(X.turSay,r.lap+1))}/${X.turSay}`),e("#sr",Ir(X.sure)),dt("#gh").style.strokeDashoffset=100-X.guc*100,dt("#gc").classList.toggle("var",X.guc>.25);else{e("#kt","×"+X.kat);let i=(((Mt==null?void 0:Mt.km)||0)+X.yolu)/1e3;e("#km",i.toLocaleString("tr",{minimumFractionDigits:1,maximumFractionDigits:1})+" km"),e("#pn",Math.round(X.puan).toLocaleString("tr")),dt("#tz").style.width=(X.kat>=5?100:X.temiz%500/5)+"%",dt("#lm").classList.toggle("asti",r.v*3.6>X.limit*1.1)}let t=dt("#orta");if(X.hal==="geri"){let i=Math.ceil(X.geri-.6);i!==Bc&&(Bc=i,t.innerHTML=i>0?`<b>${i}</b>`:"",i>0&&Hc(520))}else t.innerHTML&&(t.innerHTML="",Bc=-1)}function Sm(r){if(!X.derleniyor){if(X.mod==="garaj"){X.me&&(Xu+=r*.22,X.me.rotation.y=-.62+Math.sin(Xu)*.5,X.ref&&(X.ref.rotation.y=X.me.rotation.y)),X.ciz();return}if(!(!X.cars||ke==="yukle")){if(!Pt){for(Rr=Math.min(.1,Rr+r);Rr>=1/120;)X.step(1/120),Rr-=1/120;X.yerlestir(r)}if(X.ciz(),ke==="oyun"||ke==="canli"){Wc();let e=X.cars[0];xm(e.v,X.in.gas&&X.hal==="sur"?1:0,Math.abs(e.kay||0),e.dis)}}}}var Ea=[[1,1,1],[.86,1,1],[.72,1,1],[.72,0,1],[.6,0,1],[.6,0,0],[.48,0,0]],Pi=Math.min(Ea.length-1,Math.max(0,+(Qe.kd??Lr("kademe",0))||0)),Zu=0,wm=Ea.map(()=>0),Sa=0,Gi=-2,Qs=0,$u=0,ld=null,Tm=0;function Gc(){if(ld=X.comp,X.sade)return;let[r,e,t]=Ea[Pi],i=+(Math.min(2,devicePixelRatio||1)*(X.mod==="garaj"?Math.max(.8,r):r)).toFixed(2);X.comp.guc=e?X.parlama[0]:0,X.ren.shadowMap.enabled!==!!t&&(X.ren.shadowMap.enabled=!!t,X.sc.traverse(n=>{n.material&&[].concat(n.material).forEach(a=>a.needsUpdate=!0)})),Math.abs(i-X.ren.getPixelRatio())>.02&&(X.ren.setPixelRatio(i),X.boy())}function Em(r){var i;if(!X.comp)return;if(ld!==X.comp){Gc(),Sa=0,Gi=-2;return}if(Qe.kd||X.mod==="garaj"||Pt||X.sade||ke==="yukle"){Sa=0,Gi=Math.min(0,Gi);return}if(r>.25&&++$u<4||(r<=.25&&($u=0),Gi+=r,Gi<0)||(Sa++,Gi<1.5))return;let e=Sa/Gi,t=ke==="canli"?24:42;Sa=Gi=0,window.FPS=e,++Tm===12&&((i=Ue==null?void 0:Ue.hata)==null||i.call(Ue,`${Math.round(e)} kare/sn, görüntü kademesi ${Pi} · ${X.kart.slice(0,60)}`)),e<t&&Pi<Ea.length-1?(++wm[Pi]>1&&(Zu=Pi+1),Pi=Math.min(Ea.length-1,Pi+(e<t*.6?2:1)),Qs=0,eo("kademe",Pi),Gc(),Gi=-.7):e>(ke==="canli"?28.5:56)&&Pi>Zu?++Qs>=6&&(Pi--,Qs=0,eo("kademe",Pi),Gc(),Gi=-.7):Qs=0}function cd(r){if(requestAnimationFrame(cd),window.yolda.uyku){tn=r;return}if(ke==="kumanda"){tn=r,sd(r);return}if(r-tn<(ke==="canli"||ke==="garaj"?30:13))return;if(ke==="sec"||ke==="bitti"){tn=r;return}window.yolda.son&&ke==="oyun"&&performance.now()-window.yolda.son>700&&(window.yolda.son=0,X.in={steer:0,fren:0,gas:he.gaz?1:0,guc:0});let e=(r-tn)/1e3,t=Math.min(.05,e);tn=r,!Qe.elle&&(Sm(t),Em(e))}X.boy();Qe.kd&&(window.G=X);Qe.dene?(he.yol="uzun",he.mod="surus",Qe.elle=1,Pr({auto:1,v:24,vt:25}).then(async()=>{for(let r=0;r<400&&((Mt==null?void 0:Mt.km)||0)<Vc*13;r++){if(!Mt.gec){for(let e=0;e<240;e++)X.step(1/60);X.yerlestir(1/60),X.ciz(),Wc()}await new Promise(e=>setTimeout(e,40))}console.log("bitti",Mt.km|0),document.title="ok"})):Qe.ekran==="kumanda"?(ad(),Qe.hiz&&(ut.s=-.2,sd(0),window.yolda.durumYaz({e:"oyun",a:"3",b:"/6 · Tur 2/5",gu:.65})),setTimeout(()=>document.title="ok",900)):Qe.ekran==="sec"?(qc(),setTimeout(()=>document.title="ok",900)):Qe.ekran==="bitti"?Pr({auto:1,v:20}).then(()=>{for(let r=0;r<200;r++)X.step(1/60),X.yerlestir(1/60);X.ciz(),ke="oyun",rd({sira:1,dizi:[0,3,1,5,2,4],sure:168.4,tur:81.7}),setTimeout(()=>document.title="ok",400)}):Qe.ekran==="oyun"||Qe.ekran==="canli"?Pr({auto:+(Qe.auto??1),v:+(Qe.v||30),vt:+(Qe.vt||38),canli:Qe.ekran==="canli"}).then(()=>{Qe.ekran==="canli"&&(Dt.hiz=+(Qe.v||20)*3.6|0);let r=+(Qe.t||4)*60;Qe.guc&&(X.guc=+Qe.guc);for(let e=0;e<r;e++)X.step(1/60),X.yerlestir(1/60);Qe.lap&&X.cars.forEach(e=>e.lap=+Qe.lap-1),Qe.sure&&(X.sure=+Qe.sure),Qe.puan&&(X.puan=+Qe.puan,X.temiz=1360,X.kat=3),X.yerlestir(1/60),X.ciz(),Wc(),Qe.bil&&nn(...Qe.bil.split("|")),setTimeout(()=>{X.ciz(),document.title="ok"},500)}):(St.className="yukle",X.arabaYukle().then(()=>{ke||Jt(),setTimeout(()=>document.title="ok",700)}).catch(r=>{var e;console.log(r.stack),St.innerHTML='<div class="cam yk"><b>Oyun açılamadı</b></div>',(e=Ue==null?void 0:Ue.hata)==null||e.call(Ue,r.message)}));requestAnimationFrame(r=>{tn=r,cd(r)});export{Sm as kare};
