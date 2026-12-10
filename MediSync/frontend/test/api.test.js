import {test} from 'node:test';
import assert from 'node:assert/strict';
import {filterRows} from '../src/api.js';
test('search is case insensitive',()=>assert.equal(filterRows([{name:'Demo'}],'demo').length,1));
test('search handles null values',()=>assert.deepEqual(filterRows([{name:null}],'x'),[]));
test('empty query returns all rows',()=>assert.equal(filterRows([{id:1},{id:2}],'').length,2));
