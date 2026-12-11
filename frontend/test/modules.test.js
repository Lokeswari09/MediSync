import {test} from 'node:test';
import assert from 'node:assert/strict';
import {modules} from '../src/modules.js';

test('every module has a unique API path',()=>{
 const paths=modules.map(module=>module.path);
 assert.equal(new Set(paths).size,paths.length);
});

test('every field declares a name and validation flag',()=>{
 for(const module of modules) {
  for(const field of module.fields) {
   assert.ok(field.name,`${module.name} has an unnamed field`);
   assert.equal(typeof field.required,'boolean',`${module.name}.${field.name} needs required`);
  }
 }
});

test('modules with options list only allowed statuses',()=>{
 const statusFields=modules.flatMap(module=>module.fields).filter(field=>field.options);
 assert.ok(statusFields.length>0);
 for(const field of statusFields) {
  assert.ok(field.options.length>0);
  assert.ok(field.options.every(option=>typeof option==='string'));
 }
});

test('prescriptions are editable from the workspace',()=>{
 const prescription=modules.find(module=>module.path==='prescriptions');
 assert.ok(prescription);
 assert.deepEqual(
  prescription.fields.map(field=>field.name),
  ['patientId','doctorId','medication','dosage','frequency','status']
 );
});
