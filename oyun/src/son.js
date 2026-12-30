import * as T from 'three';

/**
 * Çizilen kareyi ekrana taşıyan son adım: hızda kenar bulanıklığı, parlama, film tonu, köşe karartması.
 * Telefon için: çok örnekli tek hedef bir kez çözülür, parlama dörtte bir çözünürlükte ve yalnız gereken yerde.
 */
const V = 'varying vec2 u;void main(){u=uv;gl_Position=vec4(position.xy,0.,1.);}';
const SEC = `uniform sampler2D a;uniform float esik;uniform vec2 p;varying vec2 u;
void main(){vec3 c=(texture2D(a,u+p*vec2(-1.,-1.)).rgb+texture2D(a,u+p*vec2(1.,-1.)).rgb+texture2D(a,u+p*vec2(-1.,1.)).rgb+texture2D(a,u+p*vec2(1.,1.)).rgb)*.25;
c=min(c,vec3(24.));float l=dot(c,vec3(.299,.587,.114));gl_FragColor=vec4(c*smoothstep(esik,esik+.12,l),1.);}`;
const IN = `uniform sampler2D a;uniform vec2 p;varying vec2 u;
void main(){vec3 c=texture2D(a,u).rgb*4.;c+=texture2D(a,u+p*vec2(-1.,-1.)).rgb+texture2D(a,u+p*vec2(1.,-1.)).rgb+texture2D(a,u+p*vec2(-1.,1.)).rgb+texture2D(a,u+p).rgb;gl_FragColor=vec4(c/8.,1.);}`;
const CIK = `uniform sampler2D a;uniform vec2 p;varying vec2 u;
void main(){vec3 c=(texture2D(a,u+p*vec2(-2.,0.)).rgb+texture2D(a,u+p*vec2(2.,0.)).rgb+texture2D(a,u+p*vec2(0.,2.)).rgb+texture2D(a,u+p*vec2(0.,-2.)).rgb+(texture2D(a,u+p*vec2(-1.,1.)).rgb+texture2D(a,u+p*vec2(1.,1.)).rgb+texture2D(a,u+p*vec2(1.,-1.)).rgb+texture2D(a,u+p*vec2(-1.,-1.)).rgb)*2.)/12.;gl_FragColor=vec4(c,1.);}`;
const SON = `uniform sampler2D a,b;uniform float hiz,poz,t,guc;varying vec2 u;
vec3 rrt(vec3 v){vec3 a=v*(v+.0245786)-.000090537,b=v*(.983729*v+.4329510)+.238081;return a/b;}
vec3 aces(vec3 c){c=mat3(.59719,.07600,.02840,.35458,.90834,.13383,.04823,.01566,.83777)*c;c=rrt(c);return clamp(mat3(1.60475,-.10208,-.00327,-.53108,1.10813,-.07276,-.07367,-.00605,1.07602)*c,0.,1.);}
void main(){vec2 d=u-vec2(.5,.52);float r=smoothstep(.16,.85,length(d*vec2(1.,.8)))*hiz;vec3 c=texture2D(a,u).rgb;
if(r>.004){float j=fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584))));for(int i=1;i<6;i++)c+=texture2D(a,u-d*r*.09*(float(i)+j-.5)/5.).rgb;c/=6.;}
#ifdef PAR
c+=texture2D(b,u).rgb*guc;
#endif
c=aces(c*poz);float l=dot(c,vec3(.2126,.7152,.0722));c=mix(vec3(l),c,1.10);c=mix(c,c*c*(3.-2.*c),.16);c*=1.-.30*smoothstep(.45,1.05,length(d)*1.25);
c=mix(c*12.92,1.055*pow(max(c,vec3(.0031308)),vec3(1./2.4))-.055,step(.0031308,c));c+=(fract(sin(dot(gl_FragCoord.xy+t,vec2(12.9898,78.233)))*43758.5453)-.5)*.014;gl_FragColor=vec4(c,1.);}`;

export class Son {
	constructor(ren, w, h, d) {
		this.ren = ren; const gl = ren.getContext(); this.hafif = !!gl.getExtension('EXT_color_buffer_float'); // 32 bitlik parlak renk: bellek trafiği yarıya iner
		this.kam = new T.OrthographicCamera(-1, 1, 1, -1, 0, 1); this.kare = new T.Mesh(new T.PlaneGeometry(2, 2)); this.kare.frustumCulled = false; this.sah = new T.Scene(); this.sah.add(this.kare);
		const m = (f, un, ek = {}) => new T.ShaderMaterial({vertexShader: V, fragmentShader: f, uniforms: un, depthTest: false, depthWrite: false, ...ek}), p = () => ({value: new T.Vector2()});
		this.sec = m(SEC, {a: {value: null}, esik: {value: 1}, p: p()}); this.in = m(IN, {a: {value: null}, p: p()}); this.cik = m(CIK, {a: {value: null}, p: p()}, {blending: T.CustomBlending, blendEquation: T.AddEquation, blendSrc: T.OneFactor, blendDst: T.OneFactor});
		this.uniforms = {a: {value: null}, b: {value: null}, hiz: {value: 0}, poz: {value: 1}, t: {value: 0}, guc: {value: 0}}; this.son = m(SON, this.uniforms); this.par = [];
		this.ana = this.hedef(w * d, h * d, {samples: d > 1.4 ? 2 : 4, depthBuffer: true}); this.guc = 0; this.esik = 1; this.boy(w, h, d);
	}
	hedef(w, h, o) {
		const r = new T.WebGLRenderTarget(Math.max(2, w | 0), Math.max(2, h | 0), {type: T.HalfFloatType, depthBuffer: false, ...o});
		if (this.hafif) { r.texture.format = T.RGBFormat; r.texture.internalFormat = 'R11F_G11F_B10F'; }
		return r;
	}
	boy(w, h, d) {
		this.ana.setSize(w * d | 0, h * d | 0); this.par.forEach(r => r.dispose()); this.par = [];
		let a = w * d / 4, b = h * d / 4; for (let i = 0; i < 4 && b > 6; i++, a /= 2, b /= 2) this.par.push(this.hedef(a, b));
	}
	gec(mat, to, src, pw, ph) { const u = mat.uniforms; if (src) u.a.value = src.texture; if (u.p) u.p.value.set(pw, ph); this.kare.material = mat; this.ren.setRenderTarget(to); this.ren.render(this.sah, this.kam); }
	ciz(s, c) {
		const r = this.ren, P = this.par, ac = r.autoClear; r.setRenderTarget(this.ana); r.render(s, c); r.autoClear = false; const g = this.guc > 0 && P.length > 2;
		if (g) {
			this.sec.uniforms.esik.value = this.esik; this.gec(this.sec, P[0], this.ana, 1 / this.ana.width, 1 / this.ana.height);
			for (let i = 1; i < P.length; i++) this.gec(this.in, P[i], P[i - 1], 1 / P[i - 1].width, 1 / P[i - 1].height);
			for (let i = P.length - 1; i > 0; i--) this.gec(this.cik, P[i - 1], P[i], .5 / P[i].width, .5 / P[i].height);
			this.uniforms.b.value = P[0].texture; this.uniforms.guc.value = this.guc;
		}
		if (!!this.son.defines?.PAR !== g) { this.son.defines = g ? {PAR: 1} : {}; this.son.needsUpdate = true; }
		this.uniforms.a.value = this.ana.texture; this.gec(this.son, null); r.autoClear = ac;
	}
	birak() { this.ana.dispose(); this.par.forEach(r => r.dispose()); [this.sec, this.in, this.cik, this.son].forEach(m => m.dispose()); this.kare.geometry.dispose(); }
}
