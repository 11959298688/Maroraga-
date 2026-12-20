const {test}=require("node:test");
const assert=require("node:assert/strict");
const fs=require("node:fs");
const path=require("node:path");
const {parse,makeEntry,restricted,clearArchiveData}=require("./web/beta.js");
test("registros locais são separados por módulo",()=>{
 const record=makeEntry("Rotina","08:30 estudar");
 const result=parse(JSON.stringify({routine:[record]}));
 assert.equal(result.routine[0].body,"08:30 estudar");
 assert.equal(result.memory.length,0);
 assert.equal(result.library.length,0);
});
test("registros inválidos e RH são rejeitados",()=>{
 assert.throws(()=>makeEntry("Meu RH","teste"));
 assert.throws(()=>makeEntry("","texto"));
 assert.throws(()=>makeEntry("teste","x".repeat(12001)));
 assert.equal(restricted("Meu R\u200bH"),true);
 assert.deepEqual(parse("{malformed").library,[]);
 const safe=makeEntry("Teste","texto");
 assert.equal(parse(JSON.stringify({library:[safe,{...safe,title:"TOTVS"}]})).library.length,1);
});
test("estado persistente é limitado e dados desconhecidos descartados",()=>{
 const r=makeEntry("Teste","dados");
 const parsed=parse(JSON.stringify({history:Array(101).fill(r),apiKey:"segredo"}));
 assert.equal(parsed.history.length,100);
 assert.equal(Object.hasOwn(parsed,"apiKey"),false);
});
test("elementos de voz, módulos e privacidade estão presentes",()=>{
 const html=fs.readFileSync(path.join(__dirname,"web","index.html"),"utf8");
 for(const id of ["moduleDialog","micButton","readButton","saveChat","privacyToggle","voiceStatus"]) assert.match(html,new RegExp('id="'+id+'"'));
 assert.match(html,/<script src="beta.js" defer>/);
});

test("limpeza de cópias arquivadas preserva os demais módulos",()=>{
 const old={history:[makeEntry("Conversa","Teste")],memory:[makeEntry("Preferência","Calmo")],library:[makeEntry("Fonte","Livro")],routine:[makeEntry("Atividade","08:30")]};
 const result=JSON.parse(clearArchiveData(JSON.stringify(old)));
 assert.deepEqual(result.history,[]);assert.deepEqual(result.memory,old.memory);assert.deepEqual(result.library,old.library);assert.deepEqual(result.routine,old.routine);assert.throws(()=>clearArchiveData("malformado"));
});
