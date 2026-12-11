import {test} from 'node:test';
import assert from 'node:assert/strict';
import {filterRows,request} from '../src/api.js';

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
 globalThis.fetch=async()=>({ok:true,status:200,json:async()=>[{id:1}]});
 try {
  assert.deepEqual(await request('token','patients'),[{id:1}]);
 } finally {
  globalThis.fetch=originalFetch;
 }
});
