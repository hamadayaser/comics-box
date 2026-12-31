// طبقة الأصوات: حزم صغيرة sN.js، كل جملة بمدتها ومنحنى فتح البق
const SK_={},SB={},SD={};window.SND=(n,o)=>{for(const k in o){const s=atob(o[k]),u=new Uint8Array(s.length);for(let i=0;i<s.length;i++)u[i]=s.charCodeAt(i);SB[k]=u.buffer}};
const VX=EN?window.VOXE=window.VOXE||{}:window.VOX=window.VOX||{},CH=()=>S&&S.id?S.id.replace(/\D/g,'')||'1':'1',vkey=i=>CH()+'/'+i;
const sPack=n=>SK_[n]||(SK_[n]=new Promise(r=>{const e=document.createElement('script');e.src=`${EN?'e':'s'}${n}.js`;e.async=true;e.onload=()=>{e.remove();r()};e.onerror=()=>{delete SK_[n];e.remove();r()};document.head.append(e)}));
let SPD=1;try{SPD=+localStorage.getItem('spd')||1}catch{}const STR=b=>{if(SPD==1)return b;const sr=b.sampleRate,x=b.getChannelData(0),N=sr*.036|0,H=N>>1,K=sr*.009|0,n=Math.floor((x.length/SPD-N)/H);if(n<4)return b;const o=ac.createBuffer(1,n*H+N,sr),y=o.getChannelData(0);let q=0;for(let i=0;i<n;i++){const c=Math.round(i*H*SPD);let p=c;if(i){let m=-1e9;for(let d=-K;d<=K;d+=2){const s=c+d;if(s<0||s+N>x.length)continue;let v=0,e=1e-6;for(let j=0;j<H;j+=6){v+=x[s+j]*x[q+H+j];e+=x[s+j]*x[s+j]}v/=Math.sqrt(e);if(v>m){m=v;p=s}}}if(p+N>x.length)break;for(let j=0;j<N;j++)y[i*H+j]+=x[p+j]*(.5-.5*Math.cos(2*Math.PI*j/N));q=p;if(q+H+H>x.length)break}return o};
if(![.85,1,1.2].includes(SPD))SPD=1;
async function sGet(k){if(SD[k])return SD[k];const v=VX[k];if(!v)return null;if(!SB[k])await sPack(v[0]);if(!SB[k]||!ac)return null;return SD[k]=ac.decodeAudioData(SB[k].slice(0)).then(STR).catch(()=>null)}
// تحضير أصوات النبضات الجاية وتنضيف القديم
function vAhead(i){for(let j=i;j<Math.min(L.length,i+7);j++){const k=vkey(j);if(VX[k])sGet(k);if(VX[k+'b'])sGet(k+'b')}for(const k in SD){const n=+k.split('/')[1].replace('b','');if(n<i-3||n>i+12)delete SD[k]}}
let VS=[],vb=null;
function vStop(){for(const s of VS)try{s.g.gain.setTargetAtTime(0,ac.currentTime,.02);s.s.stop(ac.currentTime+.08)}catch(e){}VS=[]}
let vOut=null;const vBus=()=>{if(!vOut){const c=ac.createDynamicsCompressor();c.threshold.value=-10;c.ratio.value=4;c.connect(ac.destination);vOut=c}return vOut};
function vPlay(k,g){const v=VX[k];if(!v)return;const r={k,t0:clk,env:v[2]};vb=r;if(!ac||mute)return;sGet(k).then(b=>{if(!b||g!=gen)return;const late=(clk-r.t0)/1000/SPD;if(late>b.duration)return;const s=ac.createBufferSource(),q=ac.createGain();s.buffer=b;q.gain.value=1.15;s.connect(q).connect(vBus());s.start(0,Math.max(0,late));VS.push({s,g:q})})}
const vDur=k=>VX[k]?VX[k][1]*1000:0;
const vOpen=n=>{if(!vb)return null;const i=(n-vb.t0)/50|0;return i>=vb.env.length?0:+vb.env[i]};

// مؤثرات حقيقية (تسجيلات CC0) مكان المؤثرات المولّدة، والمولّدة تفضل احتياطي
const FXI={boom:[0,1.98],glass:[2.1,1.492],punch:[3.712,.646],slam:[4.478,1.3],thud:[5.898,.31],phone:[13.833,2.506],whoosh:[16.946,.516],swoosh:[17.583,1],creak:[21.977,1.415],step:[23.513,.103],step2:[23.736,.11],splash:[29.339,1.6],thunder:[31.059,4],boing:[50.359,.799],rocket:[52.193,3],paper:[55.313,.646],zap:[56.981,2]};
const FXM={blast:[['boom',.85]],glass:[['glass',.6]],slap:[['punch',.7]],thud:[['thud',.8]],whoosh:[['whoosh',.55]],dash:[['swoosh',.55]],creak:[['creak',.5]],crack:[['slam',.55]],zap:[['zap',.3,.9]],boing:[['boing',.6]],splash:[['splash',.8]],page:[['paper',.6]],rocket:[['rocket',.6]],rumble:[['thunder',.5,2.6]],step:[['step',.6],['step2',.6,0,.32],['step',.6,0,.64]],phone:[['phone',.5]],ring2:[['phone',.55]]};
let fxb=null,fxl=0;const fxLoad=()=>{if(fxl||!ac)return;fxl=1;fetch(window.FXU||'../fx.mp3').then(r=>r.ok?r.arrayBuffer():Promise.reject()).then(b=>ac.decodeAudioData(b)).then(b=>fxb=b).catch(()=>{})};
const fxAt=(k,v,d,w)=>{const [o,l]=FXI[k],s=ac.createBufferSource(),g=ac.createGain(),n=ac.currentTime+(w||0),L=Math.min(l,d||l),q=v*(vb&&vOpen(clk)!==null&&clk-vb.t0<vDur(vb.k)?.55:.9);s.buffer=fxb;g.gain.setValueAtTime(q,n);g.gain.setValueAtTime(q,n+L*.7);g.gain.linearRampToValueAtTime(0,n+L);s.connect(g).connect(ac.destination);s.start(n,o,L)};
for(const k in FXM){const f0=FX[k];FX[k]=()=>{if(mute||!ac)return;if(!fxb){fxLoad();return f0&&f0()}for(const [a,v,d,w]of FXM[k])fxAt(a,v,d,w)}}
addEventListener('pointerdown',()=>setTimeout(fxLoad,50));
// جوه علبة الكتاب: الرئيسية والفصل التالي
const EMB=parent!==window,say=m=>{try{parent.postMessage({fk:m,b:bi},'*')}catch(e){}};
