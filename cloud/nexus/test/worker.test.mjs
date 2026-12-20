import {test} from 'node:test';
import assert from 'node:assert/strict';
import {makeWorker} from '../src/worker.mjs';
const OWNER='11111111-1111-4111-8111-111111111111';
const OTHER='22222222-2222-4222-8222-222222222222';
const ID='33333333-3333-4333-8333-333333333333';
const TOKEN='Bearer fake.jwt.for.testing.only';
const payload={text:'Quanto é 2+2?',reviewed_public:true,consent_network:true};
function fixture({owner=OWNER,enabled=true,failAI=false}={}){
 let calls=[],ai=[];
 const env={SUPABASE_URL:'https://example.supabase.co',SUPABASE_PUBLISHABLE_KEY:'fake-publishable',OWNER_USER_ID:OWNER,ENABLE_INFERENCE:String(enabled),AI:{run:async(...a)=>{ai.push(a);if(failAI)throw Error('quota');return {response:'4'};}}};
 const worker=makeWorker(async(url,opts)=>{
  calls.push([url,opts]);
  if(url.endsWith('/auth/v1/user'))return Response.json({id:owner});
  return Response.json([{id:ID,title:'Teste',body:'Texto'}]);
 });
 async function req(path,method='GET',p,auth=true){
  const r=await worker.fetch(new Request('https://worker.example'+path,{method,headers:auth?{Authorization:TOKEN}:{},...(p===undefined?{}:{body:JSON.stringify(p)})}),env);
  return [r.status,await r.json()];
 }
 return {req,calls,ai,env};
}
test('health never claims connection verified',async()=>{let f=fixture();assert.equal((await f.req('/health','GET',undefined,false))[1].connected,false);assert.equal(f.calls.length,0);});
test('missing auth blocked before network',async()=>{let f=fixture();assert.equal((await f.req('/v1/library','GET',undefined,false))[0],401);assert.equal(f.calls.length,0);});
test('missing config fails closed',async()=>{let f=fixture();delete f.env.OWNER_USER_ID;assert.equal((await f.req('/v1/library'))[0],503);assert.equal(f.calls.length,0);});
test('other user denied',async()=>{let f=fixture({owner:OTHER});assert.equal((await f.req('/v1/chat','POST',payload))[0],403);assert.equal(f.ai.length,0);});
test('disabled inference blocks AI',async()=>{let f=fixture({enabled:false});assert.equal((await f.req('/v1/chat','POST',payload))[0],503);assert.equal(f.ai.length,0);});
test('requires review',async()=>{let f=fixture();assert.equal((await f.req('/v1/chat','POST',{text:'Olá'}))[0],400);assert.equal(f.ai.length,0);});
test('RH LOCK denies text and storage',async()=>{let f=fixture();assert.equal((await f.req('/v1/chat','POST',{...payload,text:'Meu RH'}))[0],403);assert.equal((await f.req('/v1/memory','POST',{label:'folha de ponto',body:'teste',consent_store:true}))[0],403);assert.equal(f.ai.length,0);assert.equal(f.calls.length,2);});
test('context requires individual consent',async()=>{let f=fixture();assert.equal((await f.req('/v1/chat','POST',{...payload,context:'Preferência de estudo'}))[0],400);assert.equal(f.ai.length,0);});
test('mock AI responds with explicit provider and no memory write',async()=>{let f=fixture();let [s,b]=await f.req('/v1/chat','POST',payload);assert.equal(s,200);assert.equal(b.response,'4');assert.equal(f.ai.length,1);assert.equal(f.calls.length,1);assert.equal(f.ai[0][1].max_tokens,384);});
test('upstream failure never retries or falls back paid',async()=>{let f=fixture({failAI:true});assert.equal((await f.req('/v1/chat','POST',payload))[0],503);assert.equal(f.ai.length,1);});
test('library list forwards user JWT and restricts owner',async()=>{let f=fixture();assert.equal((await f.req('/v1/library'))[0],200);assert.ok(f.calls[1][0].includes('user_id=eq.'+OWNER));assert.equal(f.calls[1][1].headers.Authorization,TOKEN);});
test('memory save requires consent and ignores supplied user id',async()=>{let f=fixture();assert.equal((await f.req('/v1/memory','POST',{label:'a',body:'b'}))[0],400);assert.equal((await f.req('/v1/memory','POST',{label:'a',body:'b',consent_store:true,user_id:OTHER}))[0],201);assert.deepEqual(JSON.parse(f.calls.at(-1)[1].body),{label:'a',body:'b'});});
test('invalid source and oversized requests fail',async()=>{let f=fixture();assert.equal((await f.req('/v1/library','POST',{title:'a',body:'b',consent_store:true,source_url:'http://example.com'}))[0],400);assert.equal((await f.req('/v1/chat','POST',{...payload,text:'x'.repeat(25000)}))[0],400);});
test('delete targets authenticated owner and record',async()=>{let f=fixture();assert.equal((await f.req('/v1/memory/'+ID,'DELETE'))[0],200);assert.ok(f.calls.at(-1)[0].includes('user_id=eq.'+OWNER+'&id=eq.'+ID));});
