import {test} from 'node:test';
import assert from 'node:assert/strict';
import {filterRows,request,basicAuthToken} from '../src/api.js';

test('search is case insensitive',()=>assert.equal(filterRows([{name:'Demo'}],'demo').length,1));
test('search handles null values',()=>assert.deepEqual(filterRows([{name:null}],'x'),[]));
test('empty query returns all rows',()=>assert.equal(filterRows([{id:1},{id:2}],'').length,2));

test('request surfaces the server error message and status',async()=>{
 const originalFetch=globalThis.fetch;
 globalThis.fetch=async()=>({ok:false,status:400,json:async()=>({message:'Validation failed'})});
 try {
  await assert.rejects(
   ()=>request('token','patients','POST',{}),
   error=>error.message==='Validation failed (400)'&&error.status===400
  );
 } finally {
  globalThis.fetch=originalFetch;
 }
});

test('request falls back when the error body is not JSON',async()=>{
 const originalFetch=globalThis.fetch;
 globalThis.fetch=async()=>({ok:false,status:503,json:async()=>{throw new Error('not json')}});
 try {
  await assert.rejects(
   ()=>request('token','patients'),
   error=>error.message==='Request failed (503)'&&error.status===503
  );
 } finally {
  globalThis.fetch=originalFetch;
 }
});

test('request returns the decoded success payload',async()=>{
 const originalFetch=globalThis.fetch;
 globalThis.fetch=async()=>({ok:true,status:200,text:async()=>JSON.stringify([{id:1}])});
 try {
  assert.deepEqual(await request('token','patients'),[{id:1}]);
 } finally {
  globalThis.fetch=originalFetch;
 }
});

test('basic auth token round-trips ASCII credentials',()=>{
 const token=basicAuthToken('admin','secret');
 const decoded=new TextDecoder().decode(Uint8Array.from(atob(token),c=>c.charCodeAt(0)));
 assert.equal(decoded,'admin:secret');
});

test('basic auth token supports non-ASCII passwords',()=>{
 const token=basicAuthToken('admin','pässwörd');
 const decoded=new TextDecoder().decode(Uint8Array.from(atob(token),c=>c.charCodeAt(0)));
 assert.equal(decoded,'admin:pässwörd');
});

test('request handles 204 responses without parsing JSON',async()=>{
 const originalFetch=globalThis.fetch;
 globalThis.fetch=async()=>({ok:true,status:204,text:async()=>''});
 try {
  assert.equal(await request('token','session'),null);
 } finally {
  globalThis.fetch=originalFetch;
 }
});

test('request handles non-JSON success bodies as text',async()=>{
 const originalFetch=globalThis.fetch;
 globalThis.fetch=async()=>({ok:true,status:200,text:async()=>'ok'});
 try {
  assert.equal(await request('token','session'),'ok');
 } finally {
  globalThis.fetch=originalFetch;
 }
});

test('search tolerates a null or undefined query',()=>{
 const rows=[{name:'Ada'},{name:'Grace'}];
 assert.equal(filterRows(rows,null).length,2);
 assert.equal(filterRows(rows,undefined).length,2);
});
