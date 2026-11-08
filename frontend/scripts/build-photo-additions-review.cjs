// Local-only gallery; does not alter any published asset or database.
const fs=require('fs'),path=require('path'),root=path.resolve(__dirname,'..');
const batch=process.env.PHOTO_REVIEW_BATCH||'2026-11-09-batch-05';
const photos=JSON.parse(fs.readFileSync(path.join(root,'src/data/placeImages.json'),'utf8'))
 .filter(p=>p.reviewBatch===batch||(!p.reviewBatch&&p.verifiedOn===batch)).map(p=>({id:p.identityKey,city:p.region,name:p.placeName,img:p.imageUrl,
 source:p.imageSource,author:p.author,license:p.license,licenseUrl:p.licenseUrl,note:p.verification?.reviewNote||'',imageTitle:p.imageTitle}));
if(!photos.length||new Set(photos.map(p=>p.id)).size!==photos.length)throw Error('No additions, or duplicate identities');
for(const p of photos){
 const commons=(/^https:\/\/upload\.wikimedia\.org\/wikipedia\/commons\/thumb\//.test(p.img)||
   /^https:\/\/commons\.wikimedia\.org\/wiki\/Special:Redirect\/file\/[^/?#]+\?width=(?:640|960)$/.test(p.img))&&
   /^https:\/\/commons\.wikimedia\.org\/wiki\/File:/.test(p.source);
 const seoul=/^https:\/\/mediahub\.seoul\.go\.kr\/uploads\/mediahub\/\d{4}\/\d{2}\/[A-Za-z0-9._-]+\.(?:jpe?g|png|webp)$/i.test(p.img)&&
   /^https:\/\/english\.seoul\.go\.kr\//.test(p.source);
 if(!p.id||!p.name||!p.city||!p.author||(!commons&&!seoul)||!/^https:\/\//.test(p.licenseUrl))
   throw Error('Invalid photo credit: '+p.id);
}
function review(rows,batch){
 const grid=document.getElementById('gallery'),filter=document.getElementById('filter'),
 search=document.getElementById('search'),count=document.getElementById('count');
 const key='nomango-photo-review-'+batch;let saved={};
 try{saved=JSON.parse(localStorage.getItem(key)||'{}')}catch(e){}
 const cards=[];
 function save(){try{localStorage.setItem(key,JSON.stringify(saved))}catch(e){}}
 function update(){const query=search.value.toLowerCase();let shown=0,flagged=0;
   for(const c of cards){const bad=c.choice.value!=='ok';flagged+=Number(bad);
     const visible=(filter.value==='all'||bad)&&(!query||(c.p.name+' '+c.p.city).toLowerCase().includes(query));
     c.card.hidden=!visible;c.card.classList.toggle('flagged',bad);shown+=Number(visible)}
   count.textContent='표시 '+shown+'/'+rows.length+' · 어색함 '+flagged+'개'}
 for(const p of rows){
   const card=document.createElement('article');card.className='card';
   const img=document.createElement('img');img.loading='lazy';img.alt=p.name;img.src=p.img;
   const error=document.createElement('p');error.textContent='사진을 불러오지 못했습니다';error.className='error';error.hidden=true;
   let retried=false;img.onerror=()=>{if(!retried){retried=true;try{
     const u=new URL(p.source),name=decodeURIComponent(u.pathname.slice('/wiki/File:'.length));
     if(u.hostname!=='commons.wikimedia.org'||!name||name.includes('/')||name.length>240)throw Error();
     img.src='https://commons.wikimedia.org/wiki/Special:Redirect/file/'+encodeURIComponent(name)+'?width=640';return
   }catch(e){}}error.hidden=false};
   const body=document.createElement('div');body.className='content';
   const title=document.createElement('strong');title.textContent=p.city+' · '+p.name;
   const detail=document.createElement('p');detail.textContent=p.note||p.imageTitle||'';detail.className='credit';
   const credit=document.createElement('p');credit.className='credit';credit.textContent=p.author+' · '+p.license+' · ';
   const a=document.createElement('a');a.href=p.source;a.rel='noopener noreferrer';a.target='_blank';a.textContent='Commons 원본';
   credit.append(a);
   const choice=document.createElement('select');choice.setAttribute('aria-label',p.name+' 판정');
   for(const [val,label] of [['ok','정상'],['awkward','어색한 사진'],['failed','사진 로딩 실패']]){
     const opt=document.createElement('option');opt.value=val;opt.textContent=label;choice.append(opt)}
   choice.value=saved[p.id]?.status||'ok';
   const note=document.createElement('textarea');note.placeholder='문제 이유 (선택사항)';
   note.setAttribute('aria-label',p.name+' 의견');note.value=saved[p.id]?.note||'';
   const change=()=>{if(choice.value==='ok'&&!note.value.trim())delete saved[p.id];
     else saved[p.id]={status:choice.value,note:note.value.trim()};save();update()};
   choice.onchange=change;note.oninput=change;
   body.append(title,detail,credit,choice,note);card.append(img,error,body);grid.append(card);cards.push({p,card,choice})}
 search.oninput=update;filter.onchange=update;
 document.getElementById('export').onclick=()=>{
   const flagged=rows.flatMap(p=>saved[p.id]?.status&&saved[p.id].status!=='ok'?
     [{identityKey:p.id,name:p.name,city:p.city,status:saved[p.id].status,note:saved[p.id].note||'',source:p.source}]:[]);
   const blob=new Blob([JSON.stringify({batch,total:rows.length,flagged},null,2)],{type:'application/json'});
   const url=URL.createObjectURL(blob),link=document.createElement('a');
   link.href=url;link.download='NomanGo_Photo_Feedback_'+batch+'.json';link.click();
   setTimeout(()=>URL.revokeObjectURL(url),1000)};
 update()}
const css='body{font:15px/1.5 system-ui,sans-serif;margin:0;color:#1f2937;background:#f6f8fa}main{max-width:1200px;margin:auto;padding:24px}h1{font-size:26px}.toolbar{background:white;position:sticky;top:0;padding:12px;display:flex;flex-wrap:wrap;gap:10px;align-items:center;z-index:2;border:1px solid #ddd;border-radius:12px}input,select,textarea,button{font:inherit;padding:8px;border:1px solid #cbd5e1;border-radius:8px}input{flex:1;min-width:160px}button{background:#2763ac;color:white;cursor:pointer}.grid{margin-top:20px;display:grid;gap:16px;grid-template-columns:repeat(auto-fill,minmax(280px,1fr))}.card{background:white;border:1px solid #ddd;border-radius:12px;overflow:hidden}.card.flagged{border:2px solid #c57a2a}.card[hidden]{display:none}.card img{width:100%;aspect-ratio:4/3;object-fit:cover;background:#e2e8f0;display:block}.content{padding:14px}.credit{font-size:12px;color:#64748b}select,textarea{display:block;width:100%;box-sizing:border-box;margin-top:8px}textarea{min-height:65px;resize:vertical}.error{color:#ab3017;padding:8px;margin:0;background:#fff0ed}a{color:#195ba3}';
const html='<!doctype html><html lang="ko"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>NomanGo 신규 사진 검토</title><style>'+css+'</style><main><h1>NomanGo 신규 보완 사진 검토</h1><p>이전에 적용한 사진은 제외했습니다. 어색한 사진만 선택한 뒤 JSON 파일을 저장해 주세요. 검토 내용은 자동으로 전송되지 않습니다.</p><div class="toolbar"><input id="search" type="search" placeholder="도시·장소 검색"><select id="filter"><option value="all">신규 사진 전체</option><option value="bad">어색한 사진만</option></select><span id="count"></span><button id="export" type="button">문제 사진 JSON 저장</button></div><div class="grid" id="gallery"></div></main><script>('+review.toString()+')('+
 JSON.stringify(photos).replace(/</g,'\\u003c')+','+JSON.stringify(batch)+');</script></html>';
const out=path.join(root,'output/photo-additions-review/review.html');
fs.mkdirSync(path.dirname(out),{recursive:true});fs.writeFileSync(out,html,'utf8');
console.log('New photos in review:',photos.length);console.log('Review HTML:',out);
