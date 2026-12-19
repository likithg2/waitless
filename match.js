'use strict';
function match(rule,body) {
  const text=body.toLowerCase();
  const parts=rule.trim().toLowerCase().split('|').map(x=>x.trim());
  if(!rule.trim()) return /(?:^|\s)https:\/\/meet\.google\.com\/[a-z]{3}-[a-z]{4}-[a-z]{3}(?=$|[\s?.,)])/i.test(body);
  return parts.some(p=>!p.startsWith('!')) && parts.every(p=>
    p.length && p!=='!' && (p.startsWith('!')?!text.includes(p.slice(1).trim()):text.includes(p)));
}
if(typeof module!=='undefined') module.exports=match;
