"use strict";
(() => {
  const KEY="mahoraga.workspace.v1", MAX_CHATS=100, MAX_SAVED_MESSAGES=200;
  const restricted=s=>/\b(totvs|meu[\s_-]*rh|rh[\s_-]*lock|espelho[\s_-]*de[\s_-]*ponto|registro[\s_-]*de[\s_-]*ponto|batida[s]?[\s_-]*de[\s_-]*ponto|folha[\s_-]*de[\s_-]*ponto)\b/u.test(String(s).normalize("NFKD").toLowerCase().replace(/[\p{Mn}\p{Cf}]/gu,""));
  const uid=()=>Date.now().toString(36)+"-"+Math.random().toString(36).slice(2);
  const titleFor=messages=>{const first=messages.find(m=>m.user)?.text.trim().replace(/\s+/g," ");return first?(first.length>54?first.slice(0,51)+"…":first):"Nova conversa"};
  const create=()=>({id:uid(),title:"Nova conversa",manual:false,messages:[],draft:"",context:"",updated:Date.now()});
  function capture(chat,snapshot){
    chat.messages=snapshot.messages.map(m=>({...m}));chat.draft=snapshot.draft;chat.context=snapshot.context;
    if(!chat.manual)chat.title=titleFor(chat.messages);chat.updated=Date.now();return chat;
  }
  function editFrom(chat,index,text){
    if(!Number.isInteger(index)||!chat.messages[index]?.user)throw Error("Mensagem não encontrada.");
    text=String(text).trim();if(!text||text.length>4000||restricted(text))throw Error("Mensagem inválida ou bloqueada pela proteção RH.");
    const revised={...chat,messages:chat.messages.slice(0,index).map(m=>({...m})),draft:text,context:"",updated:Date.now()};
    if(!revised.manual)revised.title=titleFor(revised.messages);
    return revised;
  }
  function removeConversation(list,id){
    const remaining=list.filter(c=>c.id!==id);
    return remaining.length?remaining:[create()];
  }
  function serialize(chats,selected){
    const filtered=chats.map(c=>{
      if(c.messages.length>MAX_SAVED_MESSAGES)throw Error("Uma conversa tem mais de 200 mensagens; não foi salva automaticamente.");
      if(restricted(c.title)||c.messages.some(m=>restricted(m.text)))throw Error("Proteção RH: histórico não salvo.");
      return {id:c.id,title:c.title,manual:c.manual,updated:c.updated,messages:c.messages};
    });
    return JSON.stringify({version:1,selected,chats:filtered});
  }
  function parse(raw){
    let obj;try{obj=JSON.parse(raw)}catch{return null}
    if(obj?.version!==1||!Array.isArray(obj.chats)||obj.chats.length>MAX_CHATS)return null;
    const ids=new Set(), chats=[];
    for(const c of obj.chats){
      if(!c||typeof c.id!=="string"||ids.has(c.id)||typeof c.title!=="string"||c.title.length>100||restricted(c.title)||!Array.isArray(c.messages)||c.messages.length>MAX_SAVED_MESSAGES)continue;
      if(c.messages.some(m=>!m||typeof m.text!=="string"||m.text.length>16000||restricted(m.text)||typeof m.user!=="boolean"||typeof m.source!=="string"||m.source.length>120))continue;
      ids.add(c.id);chats.push({...c,manual:c.manual===true,updated:Number(c.updated)||0,draft:"",context:""});
    }
    return {chats,selected:ids.has(obj.selected)?obj.selected:chats[0]?.id};
  }
  if(typeof module!=="undefined"&&module.exports){module.exports={create,capture,parse,serialize,titleFor,editFrom,removeConversation};return}
  const $=id=>document.getElementById(id), api=window.mahoragaChat;
  const local=location.origin==="http://127.0.0.1:8765";
  let persisted=false, chats=[],selected=null, readFailed=false;
  if(local)try{const raw=localStorage.getItem(KEY);if(raw){const parsed=parse(raw);if(parsed){chats=parsed.chats;selected=parsed.selected;persisted=true}else readFailed=true}}catch{readFailed=true}
  if(!chats.length){const c=create();chats.push(c);selected=c.id}
  const active=()=>chats.find(c=>c.id===selected);
  const privateMode=()=>document.body.classList.contains("private-mode");
  function notice(t){$("chatNotice").textContent=t}
  function persist(){
    if(!persisted)return true;
    try{localStorage.setItem(KEY,serialize(chats,selected));notice("Histórico salvo neste navegador.");return true}
    catch(e){notice("Não foi possível salvar: "+e.message);return false}
  }
  function snapshot(){const c=active();if(c)capture(c,api.snapshot())}
  function render(){
    const q=$("chatSearch").value.trim().toLowerCase(), list=$("chatList");list.replaceChildren();
    const rows=chats.filter(c=>!q||c.title.toLowerCase().includes(q)||c.messages.some(m=>m.text.toLowerCase().includes(q))).sort((a,b)=>b.updated-a.updated);
    for(const c of rows){
      const row=document.createElement("div");row.className="chat-entry"+(c.id===selected?" selected":"");
      const b=document.createElement("button");b.type="button";b.className="chat-row";b.setAttribute("aria-current",c.id===selected?"true":"false");
      const icon=document.createElement("span");icon.textContent="◷";icon.setAttribute("aria-hidden","true");const title=document.createElement("span");title.className="chat-row-text";title.textContent=c.title;b.title=c.title;b.append(icon,title);b.addEventListener("click",()=>switchTo(c.id));
      const rename=document.createElement("button");rename.type="button";rename.className="chat-mini";rename.textContent="✎";rename.title="Renomear "+c.title;rename.setAttribute("aria-label",rename.title);rename.addEventListener("click",()=>renameDialog(c.id));
      const del=document.createElement("button");del.type="button";del.className="chat-mini danger";del.textContent="×";del.title="Excluir "+c.title;del.setAttribute("aria-label",del.title);del.addEventListener("click",()=>deleteDialog(c.id));
      row.append(b,rename,del);list.append(row);
    }
    if(!rows.length){const p=document.createElement("p");p.textContent="Nenhuma conversa encontrada.";list.append(p)}
    $("chatCount").textContent=String(chats.length);$("activeChatTitle").textContent=active()?.title||"Mahoraga";
    $("persistChats").setAttribute("aria-pressed",String(persisted));$("persistChats").textContent=persisted?"Histórico local: ligado":"Salvar histórico neste PC";
  }
  function restore(c){
    window.mahoragaBeta?.stopAudio();api.restore(c.messages,c.draft,c.context);render();
  }
  function switchTo(id){
    if(privateMode()||id===selected||!chats.some(c=>c.id===id))return;
    const interrupted=api.isPending();snapshot();selected=id;restore(active());persist();
    if(interrupted)notice("Consulta anterior interrompida no cliente; o motor pode continuar.");
  }
  function newChat(){
    if(privateMode())return;
    if(chats.length>=MAX_CHATS){notice("Limite de 100 conversas. Exclua uma para criar outra.");return}
    const interrupted=api.isPending();snapshot();const c=create();chats.push(c);selected=c.id;restore(c);persist();if(interrupted)notice("Consulta anterior interrompida no cliente; o motor pode continuar.");
  }
  const actionDialog=$("chatActionDialog"), actionInput=$("chatActionInput");
  let onConfirm=null;
  function action({title,description,label="",value="",confirm="Confirmar",danger=false,max=4000,run}){
    if(privateMode())return;
    $("chatActionTitle").textContent=title;$("chatActionDescription").textContent=description;
    $("chatActionLabel").textContent=label;$("chatActionLabel").hidden=!label;
    actionInput.hidden=!label;actionInput.required=!!label;actionInput.maxLength=max;actionInput.value=value;
    $("chatActionError").hidden=true;$("chatActionConfirm").textContent=confirm;
    $("chatActionConfirm").classList.toggle("danger-confirm",danger);onConfirm=run;
    actionDialog.showModal();if(label)actionInput.focus();else $("chatActionCancel").focus();
  }
  $("chatActionCancel").addEventListener("click",()=>actionDialog.close());
  actionDialog.addEventListener("close",()=>{onConfirm=null;actionInput.value=""});
  $("chatActionForm").addEventListener("submit",e=>{
    e.preventDefault();try{if(onConfirm){onConfirm(actionInput.value);actionDialog.close()}}
    catch(err){$("chatActionError").textContent=err.message;$("chatActionError").hidden=false}
  });
  function renameDialog(id){
    const c=chats.find(x=>x.id===id);if(!c)return;
    action({title:"Renomear conversa",description:"Escolha um nome para encontrar esta conversa mais facilmente.",label:"Nome da conversa",value:c.title,max:100,confirm:"Salvar nome",run(name){
      const text=name.trim();if(!text||text.length>100||restricted(text))throw Error("Nome inválido. Use até 100 caracteres, sem dados RH.");
      c.title=text;c.manual=true;c.updated=Date.now();render();persist();
    }});
  }
  function deleteDialog(id){
    const c=chats.find(x=>x.id===id);if(!c)return;
    action({title:"Excluir conversa?",description:"A conversa “"+c.title+"” será removida da lista e do histórico salvo neste navegador. Cópias arquivadas manualmente são separadas.",confirm:"Excluir conversa",danger:true,run(){
      snapshot();const previous=chats,old=selected;
      chats=removeConversation(chats,id);if(id===selected)selected=[...chats].sort((a,b)=>b.updated-a.updated)[0].id;
      if(!persist()){chats=previous;selected=old;throw Error("Não foi possível atualizar o histórico local. Nada foi excluído.")}
      if(id===old)restore(active());else render();notice("Conversa excluída.");
    }});
  }
  function editMessage(index){
    if(privateMode())return;snapshot();const c=active(),m=c.messages[index];if(!m?.user)return;
    action({title:"Editar mensagem",description:"A versão anterior desta mensagem e as respostas posteriores serão removidas. O texto revisado volta ao campo de mensagem; você poderá revisar e enviar. Isso também substitui o rascunho atual.",label:"Sua mensagem",value:m.text,confirm:"Revisar e continuar",run(text){
      if(selected!==c.id)throw Error("Você mudou de conversa.");
      const revised=editFrom(c,index,text),previous=chats;
      chats=chats.map(x=>x.id===c.id?revised:x);
      if(!persist()){chats=previous;throw Error("Não foi possível gravar a edição. A conversa foi preservada.")}
      restore(revised);notice("Mensagem revisada. Envie quando estiver pronto.");
      setTimeout(()=>$("prompt").focus(),0);
    }});
  }
  window.mahoragaWorkspace={newChat,editMessage,changed:()=>{snapshot();render();persist()}};
  $("chatSearch").addEventListener("input",render);
  $("renameChat").addEventListener("click",()=>renameDialog(selected));
  $("deleteChat").addEventListener("click",()=>deleteDialog(selected));
  $("clearChats").addEventListener("click",()=>{
    action({title:"Limpar todas as conversas?",description:"Remove todos os chats desta sessão, o histórico salvo neste navegador e as cópias arquivadas manualmente. Biblioteca, memória, rotina e demais módulos serão preservados. Feche outras abas do Mahoraga antes de confirmar.",confirm:"Limpar tudo",danger:true,run(){
      if(local){try{localStorage.removeItem(KEY)}catch{throw Error("Não foi possível apagar o histórico salvo. Nenhuma conversa foi removida.")}}
      const blank=create();chats=[blank];selected=blank.id;readFailed=false;
      // Stop pending requests before clearing any archive; an old reply must not enter the new chat.
      restore(blank);
      let archiveError=false;try{window.mahoragaBeta?.clearArchives()}catch{archiveError=true}
      if(persisted){if(!persist()){persisted=false;render()}}
      notice(archiveError?"Chats removidos; falha ao limpar cópias manuais. Exclua-as na central de ferramentas.":"Histórico e cópias de conversas limpos. Biblioteca e memória preservadas.");
    }});
  });
  $("persistChats").addEventListener("click",()=>{
    if(!local||privateMode())return;
    if(persisted){if(!window.confirm("Desativar o histórico local e apagar a cópia salva? As conversas continuam nesta sessão."))return;
      try{localStorage.removeItem(KEY);persisted=false;notice("Histórico local desligado.");render()}catch{notice("Não foi possível apagar a cópia local.")}return}
    if(readFailed){notice("Histórico anterior inválido ou inacessível; não será sobrescrito. Verifique o armazenamento do navegador.");return}
    if(!window.confirm("Salvar as conversas atuais e futuras neste navegador, sem criptografia? Não inclua dados privados, credenciais ou RH."))return;
    snapshot();persisted=true;if(!persist())persisted=false;render();
  });
  if(!local){$("persistChats").disabled=true;notice("Histórico somente nesta sessão.")}
  else if(readFailed)notice("Não foi possível ler o histórico local anterior.");
  else if(persisted)notice("Histórico local carregado neste navegador.");
  const tools=$("toolsDialog");$("toolsOpen").addEventListener("click",()=>{if(!privateMode())tools.showModal()});
  $("closeTools").addEventListener("click",()=>tools.close());
  tools.addEventListener("click",e=>{const b=e.target.closest("button");if(b&&b.id!=="closeTools")tools.close()},true);
  $("discreteShortcut").addEventListener("click",()=>{$("privacyToggle").click();$("discreteShortcut").setAttribute("aria-pressed",String(privateMode()))});
  $("exitPrivacy").addEventListener("click",()=>$("discreteShortcut").click());
  $("privacyToggle").addEventListener("click",()=>$("discreteShortcut").setAttribute("aria-pressed",String(privateMode())));
  restore(active());
})();
