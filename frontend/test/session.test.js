import {test} from 'node:test';
import assert from 'node:assert/strict';
import {readSession,writeSession} from '../src/session.js';

function memoryStorage() {
 const values=new Map();
 return {
  getItem:key=>values.has(key)?values.get(key):null,
  setItem:(key,value)=>values.set(key,value),
  removeItem:key=>values.delete(key),
 };
}

test('session tokens round-trip through storage',()=>{
 const storage=memoryStorage();
 writeSession(storage,'abc123');
 assert.equal(readSession(storage),'abc123');
});

test('writing an empty token clears the session',()=>{
 const storage=memoryStorage();
 writeSession(storage,'abc123');
 writeSession(storage,'');
 assert.equal(readSession(storage),'');
});

test('unavailable storage reads as signed out',()=>{
 assert.equal(readSession(undefined),'');
 assert.doesNotThrow(()=>writeSession(undefined,'token'));
});

test('throwing storage does not break the app',()=>{
 const broken={getItem:()=>{throw new Error('denied')},setItem:()=>{throw new Error('denied')},removeItem:()=>{throw new Error('denied')}};
 assert.equal(readSession(broken),'');
 assert.doesNotThrow(()=>writeSession(broken,'token'));
});
