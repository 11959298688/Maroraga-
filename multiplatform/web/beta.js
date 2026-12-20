"use strict";
(() => {
  const KEY="mahoraga.desktop.beta.v1";
  const kinds=["history","library","memory","routine","research","creative","work","study","lab"];
  const restricted = s => /\b(totvs|meu[\s_-]*rh|rh[\s_-]*lock|espelho[\s_-]*de[\s_-]*ponto|registro[\s_-]*de[\s_-]*ponto|batida[s]?[\s_-]*de[\s_-]*ponto|folha[\s_-]*de[\s_-]*ponto)\b/u.test(String(s).normalize("NFKD").toLowerCase().replace(/[\p{Mn}\p{Cf}]/gu,""));
  function parse(raw) {
    const result=Object.fromEntries(kinds.map(k=>[k,[]]));
    try {
      const v=JSON.parse(raw);
      for(const k of kinds) if(Array.isArray(v?.[k])) result[k]=v[k].filter(x=>
        x&&typeof x.id==="string"&&typeof x.title==="string"&&typeof x.body==="string"&&
        typeof x.date==="string"&&!restricted(x.title+" "+x.body)&&x.title.length<=120&&x.body.length<=12000
      ).slice(0,100).map(x=>({id:x.id,title:x.title,body:x.body,date:x.date,done:x.done===true}));
    } catch {}
    return result;
  }
  function makeEntry(title,body) {
    title=title.trim();body=body.trim();
    if(!title||title.length>120||body.length>12000||restricted(title+" "+body)) throw Error("Texto inválido, acima do limite ou bloqueado pela proteção RH.");
    return {id:Date.now().toString(36)+"-"+Math.random().toString(36).slice(2,10),title,body,date:new Date().toISOString(),done:false};
  }
  function clearArchiveData(raw){
    const obj=JSON.parse(raw);
    if(!obj||typeof obj!=="object"||Array.isArray(obj))throw Error("Arquivo manual inválido.");
    return JSON.stringify({...obj,history:[]});
  }
  if(typeof module!=="undefined"&&module.exports){module.exports={parse,makeEntry,restricted,clearArchiveData};return;}
  const $=id=>document.getElementById(id);
  const el=(tag,text,cls)=>{const n=document.createElement(tag);if(text!==undefined)n.textContent=text;if(cls)n.className=cls;return n;};
  const local=location.origin==="http://127.0.0.1:8765";
  const dialog=$("moduleDialog"),content=$("moduleContent"),status=$("moduleStatus"),prompt=$("prompt");
  const names={history:"Cópias arquivadas",library:"Biblioteca",memory:"Memória pessoal",routine:"Rotina",research:"Pesquisa",creative:"Estúdio criativo",work:"Trabalho",study:"Estudos",voice:"Voz e áudio",walk:"Modo passeio",guardian:"Guardian",lab:"Evolução e laboratório"};
  const hints={library:"Salve referências e textos de conhecimento; consulte por palavra-chave. Não há indexação por IA neste beta.",memory:"Registre preferências e lembretes manualmente. Ainda não são consultados automaticamente pelo chat.",routine:"Crie atividades, horários e marque tarefas concluídas. Sem notificações automáticas.",research:"Organize perguntas, fontes e anotações. Não realiza busca automática na internet.",creative:"Guarde roteiros, ideias de vídeo, imagem, áudio e projetos. Geração multimídia ainda não conectada.",work:"Organize tarefas de trabalho sem informações pessoais, credenciais ou RH. Integrações externas não estão ativas.",study:"Anote temas, materiais e resumos de estudo.",lab:"Registre testes, erros e melhorias para acompanhar a evolução. Não altera código automaticamente."};
  let storageError=false, state=parse(null);
  if(local)try{state=parse(localStorage.getItem(KEY))}catch{storageError=true}
  const say=t=>{status.textContent=t;};
  function save(next){
    if(!local)throw Error("Armazenamento disponível somente no servidor local.");
    try{localStorage.setItem(KEY,JSON.stringify(next));state=next;storageError=false;}catch{storageError=true;throw Error("Não foi possível salvar no navegador.");}
  }
  function update(k,list){save({...state,[k]:list});}
  function add(k,title,body){
    if(state[k].length>=100)throw Error("Limite de 100 registros. Remova um registro antes.");
    update(k,[makeEntry(title,body),...state[k]]);
  }
  function button(label,fn,cls){const b=el("button",label,cls);b.type="button";b.addEventListener("click",fn);return b;}
  function info(t){content.append(el("div",t,"beta-info"));}
  let current="";
  function open(k){
    if(document.body.classList.contains("private-mode"))return;
    current=k;$("moduleTitle").textContent=names[k];content.replaceChildren();say("");
    if(!dialog.open)dialog.showModal();
    if(k==="voice"){renderVoice();return}
    if(k==="walk"){info("Prévia: localização, sensores, compartilhamento de trajeto e SOS ainda não estão conectados. Nenhuma localização está sendo coletada.");return}
    if(k==="guardian"){
      info("Diagnóstico local do aplicativo, não é antivírus nem monitor de todo o computador.");
      const items=[["Motor",$("engineStatus").textContent],["Armazenamento",local&&!storageError?"Disponível para gravação explícita":"Indisponível"],["Microfone",session?"Sessão de voz iniciada":"Desligado"],["Nuvem","Cloudflare/Supabase não conectados nesta interface"],["Controle do Windows","Não implementado"],["RH LOCK","Filtro textual ativo; módulo RH continua exclusivamente simulado"]];
      const grid=el("div",undefined,"beta-grid");for(const [a,b] of items){const card=el("div",undefined,"beta-entry");card.append(el("h3",a),el("p",b));grid.append(card)}content.append(grid);return;
    }
    if(k==="history"){info("As cópias manuais ficam aqui. Para reabrir, editar ou excluir conversas, use a barra lateral. Cópias são somente leitura.");content.append(list(k));return;}
    info(hints[k]);
    if(k==="lab"){info("NEXUS online, voz contínua, conexão Bluetooth, OCR, automação Windows, ferramentas de criação, sincronização e sensores são módulos planejados. Nenhuma ação automática foi ativada.")}
    if(k==="research"){const q=el("input");q.className="beta-search";q.placeholder="Buscar na biblioteca local";q.setAttribute("aria-label","Buscar na biblioteca local");const results=el("div",undefined,"beta-list");q.addEventListener("input",()=>{results.replaceChildren();const term=q.value.trim().toLowerCase();if(!term)return;const matches=state.library.filter(x=>(x.title+" "+x.body).toLowerCase().includes(term));for(const x of matches)results.append(el("div",x.title+" — "+x.body,"beta-entry"));if(!matches.length)results.append(el("p","Nenhum resultado local."));});content.append(q,results)}
    const form=el("form",undefined,"beta-form"), title=el("input"),body=el("textarea");
    title.placeholder=k==="routine"?"Atividade":"Título";title.required=true;title.maxLength=120;title.setAttribute("aria-label",title.placeholder);
    body.placeholder=k==="routine"?"Horário e detalhes (ex.: 08:30)":"Anotação ou referência";body.maxLength=12000;body.setAttribute("aria-label",body.placeholder);
    const warning=el("label",undefined,"beta-check"),confirm=el("input");confirm.type="checkbox";confirm.required=true;warning.append(confirm,document.createTextNode(" Autorizo salvar neste navegador. Não incluo dados pessoais sensíveis, chaves ou RH. Dados locais não criptografados."));
    const submit=el("button","Salvar localmente","primary");submit.type="submit";submit.disabled=!local;form.append(title,body,warning,submit);
    form.addEventListener("submit",e=>{e.preventDefault();if(!confirm.checked)return;try{add(k,title.value,body.value);open(k);say("Registro salvo neste navegador.")}catch(e){say(e.message)}});
    content.append(form,list(k));
  }
  function list(k){
    const wrapper=el("div",undefined,"beta-list");
    const query=el("input");query.className="beta-search";query.placeholder="Filtrar registros";query.setAttribute("aria-label","Filtrar registros");
    const rows=el("div",undefined,"beta-list");wrapper.append(query,rows);
    const draw=()=>{rows.replaceChildren();const needle=query.value.trim().toLowerCase();const found=state[k].filter(x=>(x.title+" "+x.body).toLowerCase().includes(needle));if(!found.length)rows.append(el("p","Nenhum registro encontrado."));
      for(const x of found){const card=el("article",undefined,"beta-entry"+(x.done?" completed":""));card.append(el("h3",x.title),el("small",new Date(x.date).toLocaleString("pt-BR")),el("p",x.body));const actions=el("div",undefined,"beta-actions");
        if(k==="routine")actions.append(button(x.done?"Reabrir":"Concluir",()=>{try{update(k,state[k].map(y=>y.id===x.id?{...y,done:!y.done}:y));draw()}catch(e){say(e.message)}}));
        actions.append(button("Excluir",()=>{if(!window.confirm("Excluir este registro local?"))return;try{update(k,state[k].filter(y=>y.id!==x.id));draw();say("Registro excluído.")}catch(e){say(e.message)}}));card.append(actions);rows.append(card)}
    };query.addEventListener("input",draw);draw();return wrapper;
  }
  document.querySelectorAll("[data-module]").forEach(b=>b.addEventListener("click",()=>open(b.dataset.module)));
  $("closeModule").addEventListener("click",()=>dialog.close());
  $("saveChat").addEventListener("click",()=>{
    const body=window.mahoragaChat.snapshot().messages.map(m=>m.source+"\n"+m.text).join("\n\n");
    if(!body){$("voiceStatus").textContent="Nenhuma mensagem para salvar.";return}
    if(!window.confirm("Salvar esta conversa neste navegador, sem criptografia? Não salve dados pessoais sensíveis ou RH."))return;
    try{add("history","Conversa de "+new Date().toLocaleString("pt-BR"),body);open("history");say("Conversa salva.")}catch(e){$("voiceStatus").textContent=e.message}
  });
  $("privacyToggle").addEventListener("click",()=>{const v=document.body.classList.toggle("private-mode");$("privacyBanner").hidden=!v;$("privacyToggle").setAttribute("aria-pressed",String(v));if(v){stopVoice(true);stopReading();if(dialog.open)dialog.close();if($("settings").open)$("settings").close()}});
  const Speech=window.SpeechRecognition||window.webkitSpeechRecognition;
  let session=null, reading=false;
  const voiceStatus=t=>{$("voiceStatus").textContent=t;};
  function micState(on){$("micButton").classList.toggle("recording",on);$("micButton").textContent=on?"■ Parar":"◉ Voz";$("voiceWave").hidden=!on;document.querySelector(".hero-orbit")?.classList.toggle("listening",on);}
  function stopVoice(abort=false){if(session){try{abort?session.abort():session.stop()}catch{}if(abort){session=null;micState(false);voiceStatus("Microfone desligado.")}}}
  function startVoice(remote=false){
    if(session){stopVoice();return}
    if(prompt.disabled||document.body.classList.contains("private-mode")){voiceStatus("Aguarde a consulta atual.");return}
    if(!Speech){voiceStatus("Reconhecimento indisponível. No Windows, use Win + H se desejar.");return}
    let rec;try{rec=new Speech()}catch{voiceStatus("Microfone indisponível.");return}
    if(!remote){if(!("processLocally" in rec)){voiceStatus("Reconhecimento local indisponível; abra Voz para alternativas.");return}rec.processLocally=true}
    rec.lang="pt-BR";rec.continuous=false;rec.interimResults=false;let resultReceived=false, failed=false;
    rec.onstart=()=>{if(session!==rec)return;micState(true);voiceStatus(remote?"Ouvindo · serviço do navegador pode usar internet":"Ouvindo em português · processamento local");};
    rec.onresult=e=>{if(session!==rec||prompt.disabled)return;const words=Array.from(e.results).filter(x=>x.isFinal).map(x=>x[0].transcript).join(" ").trim();if(!words)return;resultReceived=true;prompt.value=(prompt.value+" "+words).trim().slice(0,4000);prompt.dispatchEvent(new Event("input"));voiceStatus("Transcrição pronta. Revise antes de enviar.");prompt.focus()};
    rec.onerror=e=>{if(session!==rec)return;failed=true;voiceStatus("Reconhecimento falhou ("+e.error+"). Abra Voz para alternativas.");};
    rec.onend=()=>{if(session!==rec)return;session=null;micState(false);if(!resultReceived&&!failed)voiceStatus("Microfone desligado.")};
    session=rec;try{voiceStatus("Preparando reconhecimento…");rec.start();micState(true)}catch{session=null;micState(false);voiceStatus("Não foi possível iniciar o microfone.")}
  }
  function stopReading(){if(window.speechSynthesis)window.speechSynthesis.cancel();reading=false;$("readButton").textContent="♬ Ouvir"}
  function readLast(){
    if(reading){stopReading();return}
    const nodes=document.querySelectorAll("#messages .bubble:not(.user) > div");
    const text=nodes[nodes.length-1]?.textContent;if(!text){voiceStatus("Nenhuma resposta para ler.");return}
    if(!window.speechSynthesis||!window.SpeechSynthesisUtterance){voiceStatus("Síntese de voz indisponível.");return}
    const voices=window.speechSynthesis.getVoices().filter(v=>v.localService===true&&/^pt([-_]|$)/i.test(v.lang));
    if(!voices.length){voiceStatus("Nenhuma voz portuguesa local disponível no Windows.");return}
    const utterance=new SpeechSynthesisUtterance(text);utterance.voice=voices[0];utterance.lang=voices[0].lang;utterance.rate=.94;utterance.pitch=.88;
    utterance.onend=()=>{reading=false;$("readButton").textContent="♬ Ouvir";voiceStatus("Leitura concluída.")};
    utterance.onerror=()=>{reading=false;$("readButton").textContent="♬ Ouvir";voiceStatus("Falha na síntese local.")};
    reading=true;$("readButton").textContent="■ Parar áudio";window.speechSynthesis.speak(utterance)
  }
  function renderVoice(){
    info("Dite em pt-BR e revise o texto antes de enviar. O modo padrão exige reconhecimento local. Não há escuta contínua nem gravação automática, e o áudio não é enviado ao NEXUS.");
    const actions=el("div",undefined,"beta-actions");
    actions.append(button("Ditar localmente",()=>{dialog.close();startVoice(false)}));
    if(Speech)actions.append(button("Ditar pelo navegador (pode usar internet)",()=>{if(!window.confirm("O navegador pode enviar áudio ao serviço de reconhecimento dele. Não diga dados privados. Autoriza esta sessão?"))return;dialog.close();startVoice(true)}));
    if(Speech&&typeof Speech.install==="function")actions.append(button("Instalar idioma pt-BR local",async()=>{if(!window.confirm("Autoriza baixar o pacote de idioma do navegador?"))return;try{const ok=await Speech.install({langs:["pt-BR"],processLocally:true});say(ok?"Idioma instalado. Tente ditar localmente.":"Idioma não instalado.")}catch{say("O navegador não conseguiu instalar o idioma.")}}));
    actions.append(button("Ouvir última resposta (voz local)",()=>{dialog.close();readLast()}));content.append(actions);
    info("Se o microfone não funcionar, selecione o campo de mensagem e pressione Win + H para usar o ditado do Windows, se desejar. Ele pode depender do serviço online da Microsoft. A voz de leitura depende das vozes locais instaladas. O modo de conversa contínua ainda é uma prévia planejada.");
  }
  $("micButton").addEventListener("click",()=>{if(session){stopVoice();return}open("voice")});
  $("readButton").addEventListener("click",readLast);
  $("newChat").addEventListener("click",()=>{stopVoice(true);stopReading()});
  $("chatForm").addEventListener("submit",()=>stopVoice(true));
  window.mahoragaBeta={stopAudio:()=>{stopVoice(true);stopReading()},clearArchives:()=>{if(local){const raw=localStorage.getItem(KEY);if(raw!==null){const next=clearArchiveData(raw);localStorage.setItem(KEY,next);state=parse(next)}else state={...state,history:[]}}else state={...state,history:[]}}};
  window.addEventListener("pagehide",()=>{stopVoice(true);stopReading()});
})();
