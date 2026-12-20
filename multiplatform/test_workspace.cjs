const {test}=require("node:test");
const assert=require("node:assert/strict");
const {create,capture,parse,serialize,titleFor}=require("./web/workspace.js");
const msg=(text,user=true)=>({text,user,source:user?"Você":"Regras locais"});
test("conversas independentes preservam mensagens e rascunhos temporários",()=>{
 const a=create(),b=create();
 capture(a,{messages:[msg("Projeto anime"),msg("Resposta A",false)],draft:"rascunho A",context:"contexto A"});
 capture(b,{messages:[msg("Rotina"),msg("Resposta B",false)],draft:"rascunho B",context:""});
 assert.notEqual(a.id,b.id);assert.equal(a.title,"Projeto anime");assert.equal(b.title,"Rotina");
 assert.equal(a.messages[1].text,"Resposta A");assert.equal(b.messages[1].text,"Resposta B");
 assert.equal(a.draft,"rascunho A");assert.equal(b.draft,"rascunho B");
});
test("histórico persistido restaura seleção e mensagens, não rascunho nem contexto",()=>{
 const a=create(),b=create();capture(a,{messages:[msg("Primeiro")],draft:"privado",context:"outro"});capture(b,{messages:[msg("Segundo")],draft:"",context:""});
 const raw=serialize([a,b],b.id);assert.ok(!raw.includes("privado"));assert.ok(!raw.includes("outro"));
 const recovered=parse(raw);assert.equal(recovered.selected,b.id);assert.equal(recovered.chats[0].messages[0].text,"Primeiro");assert.equal(recovered.chats[0].draft,"");
});
test("título manual permanece e títulos longos são abreviados",()=>{
 const c=create();c.title="Meu projeto";c.manual=true;capture(c,{messages:[msg("Outro tema")],draft:"",context:""});assert.equal(c.title,"Meu projeto");assert.ok(titleFor([msg("a".repeat(80))]).length<55);
});
test("armazenamento não aceita dados RH nem excesso de mensagens",()=>{
 const c=create();c.messages=[msg("Meu RH")];assert.throws(()=>serialize([c],c.id),/RH/);
 c.messages=Array(201).fill(msg("teste"));assert.throws(()=>serialize([c],c.id),/200/);
 assert.equal(parse("inválido"),null);
});
test("parse descarta conversa inválida e elimina ID duplicado",()=>{
 const c=create();c.messages=[msg("teste")];const bad={...c,id:"bad",messages:[msg("TOTVS")]};const p=parse(JSON.stringify({version:1,selected:"bad",chats:[c,c,bad]}));assert.equal(p.chats.length,1);assert.equal(p.selected,c.id);
});
