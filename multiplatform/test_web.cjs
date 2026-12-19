const {test}=require("node:test");
const assert=require("node:assert/strict");
const fs=require("node:fs");
const vm=require("node:vm");
const path=require("node:path");
const source=fs.readFileSync(path.join(__dirname,"web","app.js"),"utf8");
async function harness(origin,configured,opts={}) {
 const elements=new Map(), requests=[];
 function elem() {
  return {value:"",checked:false,disabled:false,hidden:false,textContent:"",className:"",children:[],
   handlers:{},addEventListener(n,fn){this.handlers[n]=fn;},append(...c){this.children.push(...c);},
   querySelectorAll(){return [];},focus(){},showModal(){},close(){},remove(){}};
 }
 const get=id=>{if(!elements.has(id))elements.set(id,elem());return elements.get(id);};
 const sandbox={document:{getElementById:get,querySelectorAll:()=>[],createElement:elem},
  location:{origin},window:{addEventListener:()=>{},isSecureContext:false},navigator:{},
  AbortController,AbortSignal,setTimeout,clearTimeout,
  fetch:async(url,opt)=>{requests.push({url,opt});
   if(url==="/api/status"&&opts.waitStatus)await opts.waitStatus;
   return {ok:url==="/api/status"||!opts.failChat,json:async()=>url==="/api/status"?{protocol:"mahoraga-local-v1",configured}:opts.failChat?{error:"Motor indisponível"}:{text:"Resposta de fixture"}};}};
 const context=vm.createContext(sandbox);
 vm.runInContext(source,context);
 await new Promise(resolve=>setImmediate(resolve));
 return {get,requests,submit:()=>get("chatForm").handlers.submit({preventDefault(){}})};
}
test("web público usa regras sem nenhuma chamada API",async()=>{
 const h=await harness("https://example.test",false);
 assert.equal(h.get("engineStatus").textContent,"Offline · regras locais");
 h.get("prompt").value="cena de animação";
 await h.submit();
 assert.equal(h.requests.length,0);
 assert.match(h.get("messages").children[1].children[1].textContent,/Modelo de roteiro local/);
});
test("chat local exige consentimento e não transmite credencial",async()=>{
 const h=await harness("http://127.0.0.1:8765",true);
 h.get("prompt").value="Olá";
 await h.submit();
 assert.equal(h.requests.length,1);
 assert.match(h.get("hint").textContent,/Confirme/);
 h.get("approve").checked=true;
 await h.submit();
 assert.equal(h.requests.length,2);
 const {url,opt}=h.requests[1];
 assert.equal(url,"/api/chat");
 assert.deepEqual(JSON.parse(opt.body),{text:"Olá",context:"",approved:true});
 assert.equal(h.get("messages").children[1].children[1].textContent,"Resposta de fixture");
 assert.equal(h.get("approve").checked,false);
 assert.match(h.get("engineStatus").textContent,/Resposta local recebida/);
});
test("RH bloqueado e edição revoga autorização",async()=>{
 const h=await harness("http://127.0.0.1:8765",true);
 h.get("approve").checked=true;
 h.get("prompt").handlers.input();
 assert.equal(h.get("approve").checked,false);
 h.get("prompt").value="Meu R\u200bH";
 h.get("approve").checked=true;
 await h.submit();
 assert.equal(h.requests.length,1);
 assert.match(h.get("hint").textContent,/proteção RH/);
});

test("verificação em curso não permite enviar antes do modo conhecido",async()=>{
 let release;const waitStatus=new Promise(r=>release=r);
 const h=await harness("http://127.0.0.1:8765",true,{waitStatus});
 h.get("prompt").value="Olá"; await h.submit();
 assert.equal(h.requests.length,1);assert.equal(h.get("send").disabled,true);
 release();await new Promise(r=>setImmediate(r));
 assert.match(h.get("engineStatus").textContent,/Motor configurado/);
});
test("preparar teste exige novo consentimento e limpa contexto",async()=>{
 const h=await harness("http://127.0.0.1:8765",true);
 h.get("context").value="contexto anterior";h.get("approve").checked=true;
 h.get("testEngine").handlers.click();
 assert.equal(h.get("context").value,"");assert.equal(h.get("approve").checked,false);
 await h.submit();assert.equal(h.requests.length,1);
 h.get("approve").checked=true;await h.submit();
 assert.equal(h.requests.length,2);
 assert.match(JSON.parse(h.requests[1].opt.body).text,/conexão local funcionando/);
});
test("erro do motor é indicado sem fallback",async()=>{
 const h=await harness("http://127.0.0.1:8765",true,{failChat:true});
 h.get("prompt").value="Olá";h.get("approve").checked=true;await h.submit();
 assert.match(h.get("engineStatus").textContent,/Falha na última consulta/);
 assert.match(h.get("hint").textContent,/Motor indisponível/);
 assert.equal(h.get("messages").children.length,1);
});
