"use strict";
const CACHE="mahoraga-core052-chat-controls-5";
const files=["./","index.html","app.js","beta.js","workspace.js","style.css","manifest.webmanifest","icon-192.png","icon-512.png"];
self.addEventListener("install",event=>event.waitUntil(caches.open(CACHE).then(cache=>cache.addAll(files)).then(()=>self.skipWaiting())));
self.addEventListener("activate",event=>event.waitUntil(caches.keys().then(keys=>Promise.all(keys.filter(key=>key.startsWith("mahoraga-core")&&key!==CACHE).map(key=>caches.delete(key)))).then(()=>self.clients.claim())));
self.addEventListener("fetch",event=>{
 const req=event.request,url=new URL(req.url);
 if(req.method!=="GET"||url.origin!==location.origin||url.pathname.includes("/api/"))return;
 const allowed=files.map(file=>new URL(file,self.registration.scope).href);
 if(!allowed.includes(url.href))return;
 event.respondWith(fetch(req).catch(()=>caches.match(req)));
});

