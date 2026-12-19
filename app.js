'use strict';
const el=id=>document.getElementById(id);
const prefix='waitless.timer.';
const list=el('timers');
function readTimers() {
  const timers=[];
  for(const key of Object.keys(localStorage).filter(k=>k.startsWith(prefix))) {
    try {
      const row=JSON.parse(localStorage.getItem(key));
      if(Number.isSafeInteger(row.due)) timers.push({...row,key});
    } catch { el('error').textContent='A saved timer could not be read.'; }
  }
  return timers.sort((a,b)=>a.due-b.due);
}
function save(row) {
  try { localStorage.setItem(row.key,JSON.stringify(row)); }
  catch { el('error').textContent='Storage unavailable. Enable site data.'; return false; }
  return true;
}
function add(root,tag,text) {
  const node=document.createElement(tag);
  node.textContent=text;
  root.append(node);
  return node;
}
function render() {
  list.replaceChildren();
  const timers=readTimers();
  if(!timers.length) add(list,'p','No timers yet. Start a wait to see its deadline here.');
  for(const row of timers) {
    const card=add(list,'article','');
    add(card,'h3',row.subject);
    const due=row.due<=Date.now();
    add(card,'strong',due?'Time to act · '+row.next:new Date(row.due).toLocaleString());
    add(card,'br','');
    add(card,'button','Done').onclick=()=>{
      localStorage.removeItem(row.key);
      render();
    };
    add(card,'button','+5 min').onclick=()=>{
      save({...row,due:Math.max(Date.now(),row.due)+300000,alerted:false});
      render();
    };
  }
  document.title=timers.some(t=>t.due<=Date.now())?'Action due · Waitless':'Waitless · Focus timers';
}
function tick() {
  for(const row of readTimers()) {
    if(row.due>Date.now()||row.alerted) continue;
    if(save({...row,alerted:true}) && 'Notification' in window && Notification.permission==='granted') {
      try { new Notification('Waitless · Action due',{body:'Check your fallback plan.',tag:row.key}); }
      catch { el('permission').textContent='Desktop alerts unavailable. Use this tab.'; }
    }
    render();
  }
}
el('timer').onsubmit=e=>{
  e.preventDefault();
  const fields=Object.fromEntries(new FormData(e.target));
  if(save({...fields,key:prefix+crypto.randomUUID(),due:Date.now()+Number(fields.minutes)*60000})) {
    e.target.reset();
    render();
  }
};
el('notify').onclick=async()=>{
  try { el('permission').textContent='Permission: '+await Notification.requestPermission(); }
  catch { el('permission').textContent='Browser alerts unavailable.'; }
};
function preview() {
  el('match').textContent=match(el('rule').value,el('sample').value)?'Possible match · verify manually':'No match';
}
el('rule').oninput=el('sample').oninput=preview;
window.addEventListener('storage',render);
window.addEventListener('focus',tick);
render();
tick();
setInterval(tick,2000);
