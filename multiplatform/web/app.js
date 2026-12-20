"use strict";
const $ = id => document.getElementById(id);
const prompt = $("prompt"), context = $("context"), approve = $("approve");
const messages = $("messages"), status = $("engineStatus"), hint = $("hint");
const localOrigin = location.origin === "http://127.0.0.1:8765";
let configured = false, pending = null, installEvent = null, generation = 0;
let checking = localOrigin, observed = "unverified";
let transcript = [], restoring = false;
const rh = /\b(totvs|meu[\s_-]*rh|rh[\s_-]*lock|espelho[\s_-]*de[\s_-]*ponto|registro[\s_-]*de[\s_-]*ponto|batida[s]?[\s_-]*de[\s_-]*ponto|folha[\s_-]*de[\s_-]*ponto)\b/u;
const normalized = value => value.normalize("NFKD").toLowerCase().replace(/[\p{Mn}\p{Cf}]/gu,"");
function mode() {
  status.textContent = checking ? "Verificando configuração…" : !configured ? "Offline · regras locais" :
    observed === "responded" ? "Resposta local recebida · modelo não atestado" :
    observed === "failed" ? "Falha na última consulta local" : "Motor configurado · não atestado";
  $("deviceStatus").textContent = configured ? "Ponte local disponível" : "Sem motor generativo";
  $("modeDescription").textContent = configured ? "Consulte seu serviço de inteligência local com autorização por mensagem." :
    "Você está no modo de regras locais, sem um modelo de linguagem conectado.";
  $("approvalRow").hidden = !configured;
  hint.textContent = configured ? "Nenhuma API externa é chamada por este aplicativo." : "Sem inteligência generativa neste modo.";
  $("send").disabled = checking || !!pending || (configured && !approve.checked);
  $("testEngine").disabled = checking || !configured || !!pending;
}
async function checkMode() {
  if (pending) return;
  checking = localOrigin;
  observed = "unverified";
  approve.checked = false;
  mode();
  if (localOrigin) {
    try {
      const response = await fetch("/api/status", {cache:"no-store", signal:AbortSignal.timeout(2500)});
      const data = await response.json();
      configured = response.ok && data.protocol === "mahoraga-local-v1" && data.configured === true;
    } catch { configured = false; }
  }
  checking = false;
  mode();
}
function add(text, user, source, index=transcript.length) {
  $("welcome").hidden = true;
  const div = document.createElement("article");
  div.className = user ? "bubble user" : "bubble";
  const small = document.createElement("small");
  small.textContent = source;
  const body = document.createElement("div");
  body.textContent = text;
  div.append(small,body);
  if(user){
    const action=document.createElement("button");action.type="button";action.className="message-edit";action.textContent="✎ Editar";action.title="Editar esta mensagem";
    action.addEventListener("click",()=>window.mahoragaWorkspace?.editMessage(index));div.append(action);
  }
  messages.append(div);
  messages.scrollTop = messages.scrollHeight;
  if(!restoring){transcript.push({text,user,source});window.mahoragaWorkspace?.changed?.();}
}
function rule(text) {
  const p = normalized(text);
  if (rh.test(p)) return "O módulo RH continua isolado e somente simulado. Não envie dados RH.";
  if (/^(ola|oi|bom dia|boa tarde|boa noite)[!. ]*$/.test(p)) return "Olá, senhor Lucas. Estou no modo de regras locais, sem um modelo de linguagem instalado.";
  if (/rotina|planejar meu dia/.test(p)) return "Checklist de planejamento local: 1. Escolha as tarefas prioritárias. 2. Reserve tempo de descanso. 3. Organize horários. 4. Revise ao fim do dia.";
  if (/animacao|roteiro|cena/.test(p)) return "Modelo de roteiro local: defina personagens e referências, cenário, duração, ações por trecho, movimento de câmera, falas e quadro final. Não consigo gerar vídeo neste modo.";
  if (/mahoraga|configur|modelo|motor/.test(p)) return "Mahoraga usa uma interface comum e um motor opcional de inferência local. Abra Configuração do motor para ver como conectá-lo.";
  return "Ainda não consigo interpretar esta solicitação com inteligência generativa. Configure um modelo local para conversar; nenhuma consulta externa foi feita.";
}
function busy(active) {
  prompt.disabled = context.disabled = approve.disabled = active;
  $("send").disabled = checking || active || (configured && !approve.checked);
  $("testEngine").disabled = checking || active || !configured;
  $("cancel").hidden = !active;
}
prompt.addEventListener("input",()=>{ approve.checked=false; if(!pending)busy(false); });
context.addEventListener("input",()=>{ approve.checked=false; if(!pending)busy(false); });
approve.addEventListener("change",()=>busy(!!pending));
document.querySelectorAll("[data-prompt]").forEach(button=>button.addEventListener("click",()=>{
  if(pending) return; prompt.value=button.dataset.prompt; approve.checked=false; busy(false); prompt.focus();
}));
$("chatForm").addEventListener("submit",async e=>{
  e.preventDefault();
  const text=prompt.value.trim(), prior=context.value.trim();
  if(!text||pending||checking)return;
  if(text.length>4000||prior.length>2000){hint.textContent="Texto ou contexto acima do limite.";return;}
  if(rh.test(normalized(text))||rh.test(normalized(prior))){hint.textContent="Pedido bloqueado: proteção RH.";return;}
  if(configured&&!approve.checked){hint.textContent="Confirme a autorização para esta mensagem.";return;}
  prompt.value=context.value="";approve.checked=false;
  add(text,true,"Você");
  if(!configured){add(rule(text),false,"Regras locais · sem IA generativa");busy(false);return;}
  const id=++generation;
  const controller=new AbortController();
  pending=controller;
  busy(true);hint.textContent="Consultando o serviço local…";
  let timeout=setTimeout(()=>controller.abort(),125000);
  try {
    const res=await fetch("/api/chat",{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify({text,context:prior,approved:true}),signal:controller.signal,cache:"no-store"});
    const data=await res.json();
    if(id!==generation)return;
    if(!res.ok)throw new Error(typeof data.error==="string"?data.error:"Erro local.");
    if(typeof data.text!=="string"||!data.text.trim()||data.text.length>16000||rh.test(normalized(data.text)))throw new Error("Resposta inválida ou bloqueada.");
    observed="responded";mode();add(data.text,false,"Serviço local · modelo não atestado");hint.textContent="Resposta recebida.";
  }catch(error){if(id===generation){if(error.name!=="AbortError"){observed="failed";mode();}hint.textContent=error.name==="AbortError"?"Consulta interrompida no cliente; o motor pode continuar.":(error.message||"Falha local.");}}
  finally{clearTimeout(timeout);if(id===generation){pending=null;busy(false);}}
});
$("cancel").addEventListener("click",()=>{pending?.abort();});
function restoreChat(items=[],draft="",prior=""){
  ++generation;pending?.abort();pending=null;messages.querySelectorAll(".bubble").forEach(node=>node.remove());
  $("welcome").hidden=items.length>0;transcript=items.map(x=>({...x}));restoring=true;
  try{transcript.forEach((x,i)=>add(x.text,x.user,x.source,i))}finally{restoring=false}
  prompt.value=draft;context.value=prior;approve.checked=false;mode();busy(false);
}
window.mahoragaChat={snapshot:()=>({messages:transcript.map(x=>({...x})),draft:prompt.value,context:context.value}),restore:restoreChat,isPending:()=>!!pending};
$("newChat").addEventListener("click",()=>{if(window.mahoragaWorkspace)window.mahoragaWorkspace.newChat();else restoreChat();});
$("refreshEngine").addEventListener("click",()=>{if(!pending&&!checking)checkMode();});
$("testEngine").addEventListener("click",()=>{
  if(!configured||pending||checking)return;
  prompt.value="Responda somente: conexão local funcionando.";
  context.value="";approve.checked=false;
  $("settings").close();busy(false);
  hint.textContent="Revise e autorize a mensagem de teste antes de enviar.";
  prompt.focus();
});
$("setup").addEventListener("click",()=>$("settings").showModal());
$("welcomeSetup").addEventListener("click",()=>$("settings").showModal());
$("closeSettings").addEventListener("click",()=>$("settings").close());
window.addEventListener("beforeinstallprompt",event=>{event.preventDefault();installEvent=event;$("install").hidden=false;});
$("install").addEventListener("click",async()=>{if(!installEvent)return;await installEvent.prompt();installEvent=null;$("install").hidden=true;});
window.addEventListener("appinstalled",()=>{$("install").hidden=true;installEvent=null;});
if("serviceWorker" in navigator&&window.isSecureContext) navigator.serviceWorker.register("sw.js").catch(()=>{});
checkMode();

