'use strict';
const NOTES=[{name:'50 €',cents:5000,file:'50.png'},{name:'20 €',cents:2000,file:'20.png'},{name:'10 €',cents:1000,file:'10.png'},{name:'5 €',cents:500,file:'5.png'}];
const COINS=[{name:'2 €',cents:200,file:'2.png'},{name:'1 €',cents:100,file:'1.png'},{name:'0,50 €',cents:50,file:'0.50.png'},{name:'0,20 €',cents:20,file:'0.20.png'},{name:'0,10 €',cents:10,file:'0.10.png'},{name:'0,05 €',cents:5,file:'0.05.png'},{name:'0,02 €',cents:2,file:'0.02.png'},{name:'0,01 €',cents:1,file:'0.01.png'}];
const KEY='comptage-caisse-web-v1';
let state={notes:Array(4).fill(0),coins:Array(8).fill(0),tab:0,selected:0,input:''};
const $=id=>document.getElementById(id);
const activeItems=()=>state.tab===0?NOTES:COINS;
const activeCounts=()=>state.tab===0?state.notes:state.coins;
const euro=cents=>(cents/100).toLocaleString('fr-FR',{minimumFractionDigits:2,maximumFractionDigits:2})+' €';
function load(){try{const saved=JSON.parse(localStorage.getItem(KEY)||'null');if(saved){state.notes=Array.isArray(saved.notes)&&saved.notes.length===4?saved.notes.map(validCount):state.notes;state.coins=Array.isArray(saved.coins)&&saved.coins.length===8?saved.coins.map(validCount):state.coins;state.tab=saved.tab===1?1:0;state.selected=Math.max(0,Math.min(Number(saved.selected)||0,(state.tab===0?3:7)));state.input=String(saved.input||'').replace(/\D/g,'').slice(0,7);}}catch(e){}}
function validCount(v){const n=Number(v);return Number.isSafeInteger(n)&&n>=0?n:0}
function save(){try{localStorage.setItem(KEY,JSON.stringify(state));$('saveState').textContent='Sauvegardé';}catch(e){$('saveState').textContent='Sauvegarde indisponible';}}
function currentTotal(){let sum=0;NOTES.forEach((x,i)=>sum+=state.notes[i]*x.cents);COINS.forEach((x,i)=>sum+=state.coins[i]*x.cents);if(state.input){const items=activeItems(),counts=activeCounts(),i=state.selected;sum+=(Number(state.input)-(counts[i]||0))*items[i].cents;}return Math.max(0,sum);}
function setTab(tab){commit();state.tab=tab;state.selected=0;state.input='';render();}
function rowHTML(item,count,kind,index,selected){const src='assets/recap/'+item.file;return '<button class="denom-row'+(selected?' selected':'')+'" type="button" data-kind="'+kind+'" data-index="'+index+'"><img src="'+src+'" alt="" onerror="this.hidden=true"><span class="fallback" hidden>'+item.name+'</span><span class="multiply">×</span><span class="quantity">'+count+'</span><span class="amount">'+euro(count*item.cents)+'</span></button>';}
function renderList(kind){const items=kind==='notes'?NOTES:COINS,counts=kind==='notes'?state.notes:state.coins;return items.map((item,i)=>{const selected=(state.tab===(kind==='notes'?0:1)&&state.selected===i);let count=counts[i];if(selected&&state.input)count=Number(state.input);return rowHTML(item,count,kind,i,selected);}).join('');}
function render(){const landscape=window.matchMedia('(orientation: landscape) and (min-width: 560px)').matches;$('notesList').innerHTML=renderList('notes');$('coinsList').innerHTML=renderList('coins');$('notesPanel').classList.toggle('active',landscape||state.tab===0);$('coinsPanel').classList.toggle('active',landscape||state.tab===1);$('tabNotes').classList.toggle('active',state.tab===0);$('tabCoins').classList.toggle('active',state.tab===1);$('entry').textContent='SAISIE : '+(state.input||'0')+'     '+activeItems()[state.selected].name;$('total').textContent=euro(currentTotal());save();}
function commit(){if(state.input){activeCounts()[state.selected]=validCount(state.input);state.input='';}}
function key(k){if(k==='✓'){commit();if(state.selected<activeItems().length-1)state.selected++;}else if(k==='⌫'){state.input=state.input.slice(0,-1);}else if(state.input.length<7){state.input=(state.input==='0'?'':state.input)+k;}render();}
function fillRecap(kind){const items=kind==='notes'?NOTES:COINS,counts=kind==='notes'?state.notes:state.coins;return items.map((x,i)=>'<div class="recap-row"><img src="assets/recap/'+x.file+'" alt="" onerror="this.hidden=true"><span class="name">'+x.name+'</span><span class="qty">× '+counts[i]+'</span><span class="sum">'+euro(counts[i]*x.cents)+'</span></div>').join('');}
function showRecap(){commit();render();$('recapNotes').innerHTML=fillRecap('notes');$('recapCoins').innerHTML=fillRecap('coins');$('recapTotal').textContent=euro(currentTotal());$('recapDialog').showModal();}
function clearAll(){state.notes=Array(4).fill(0);state.coins=Array(8).fill(0);state.selected=0;state.input='';render();$('clearDialog').close();}
$('tabNotes').addEventListener('click',()=>setTab(0));$('tabCoins').addEventListener('click',()=>setTab(1));
document.querySelector('.keypad').addEventListener('click',e=>{const b=e.target.closest('button[data-key]');if(b)key(b.dataset.key);});
document.querySelector('.lists').addEventListener('click',e=>{const b=e.target.closest('button[data-kind]');if(!b)return;commit();state.tab=b.dataset.kind==='notes'?0:1;state.selected=Number(b.dataset.index);state.input='';render();});
$('recapBtn').addEventListener('click',showRecap);$('closeRecap').addEventListener('click',()=>$('recapDialog').close());$('clearBtn').addEventListener('click',()=>$('clearDialog').showModal());$('cancelClear').addEventListener('click',()=>$('clearDialog').close());$('confirmClear').addEventListener('click',clearAll);
window.addEventListener('orientationchange',render);window.addEventListener('resize',render);
window.addEventListener('keydown',e=>{if($('recapDialog').open||$('clearDialog').open)return;if(/^[0-9]$/.test(e.key)){key(e.key);e.preventDefault();}else if(e.key==='Backspace'){key('⌫');e.preventDefault();}else if(e.key==='Enter'){key('✓');e.preventDefault();}});
load();render();
if('serviceWorker' in navigator){window.addEventListener('load',()=>navigator.serviceWorker.register('./sw.js').catch(()=>{}));}
