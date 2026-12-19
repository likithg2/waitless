const match=require('./match');
const test=require('node:test');
const assert=require('node:assert/strict');
test('test messages with combined filters',()=>{
  const rule='order | ready | !not';
  assert.ok(match(rule,'ORDER is READY'));
  assert.ok(!match(rule,'order is not ready'));
  assert.ok(!match('!ready','packed'));
  assert.ok(match('','https://meet.google.com/abc-defg-hij'));
  assert.ok(!match('','https://meet.google.com.example.net/abc-defg-hij'));
});
