import {test} from 'node:test';
import assert from 'node:assert/strict';
import {formatCell,formatCurrency,formatDateTime} from '../src/format.js';

test('currency values are formatted as US dollars',()=>{
 assert.equal(formatCurrency(42.5),'$42.50');
 assert.equal(formatCurrency('10'),'$10.00');
});

test('invalid currency values render as empty',()=>{
 assert.equal(formatCurrency(undefined),'');
 assert.equal(formatCurrency('not-a-number'),'');
});

test('timestamps are rendered in a readable form',()=>{
 const formatted=formatDateTime('2026-12-11T09:30:00');
 assert.notEqual(formatted,'2026-12-11T09:30:00');
 assert.match(formatted,/2026/);
});

test('missing or invalid timestamps fall back safely',()=>{
 assert.equal(formatDateTime(null),'');
 assert.equal(formatDateTime('whenever'),'whenever');
});

test('table cells pick a format based on field metadata',()=>{
 assert.equal(formatCell({name:'amount'},12.5),'$12.50');
 assert.equal(formatCell({name:'unitPrice'},'3'),'$3.00');
 assert.equal(formatCell({name:'createdAt',type:'text'},'2026-12-11T09:30:00').includes('2026'),true);
 assert.equal(formatCell({name:'scheduledAt',type:'datetime-local'},null),'');
 assert.equal(formatCell({name:'name'},null),'');
 assert.equal(formatCell({name:'name'},'Ada'),'Ada');
});
