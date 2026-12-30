// kart cizimleri: siyah ve beyaz zeminden saydam gri araba
import {execFileSync} from 'node:child_process';
const [ad,W,H,q]=process.argv.slice(2);
execFileSync('node',['--no-warnings','cek.mjs',W,H,'2',`src/cek.html?garaj=1&zemin=000000&${q}=>kb_${ad}.png`,`src/cek.html?garaj=1&zemin=ffffff&${q}=>kw_${ad}.png`],{stdio:'inherit'});
