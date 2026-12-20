import assert from 'node:assert/strict';
import { mock } from 'node:test';

// The check runner isolates each file in its own Node process.
Object.defineProperty(globalThis, 'navigator', { value: { userAgent: 'Windows' }, configurable: true });
mock.timers.enable({ apis: ['Date', 'setTimeout'], now: 1000 });
const { putCached, getCached, trimBackgroundPages, cacheMetadata } = await import('./pagecache.ts');

for (let i = 0; i < 32; i++) putCached(String(i), i);
assert.equal(getCached('0'), 0);
putCached('32', 32);
assert.equal(getCached('1'), null);
trimBackgroundPages();
assert.equal(getCached('29'), null);
assert.equal(getCached('0'), 0);
mock.timers.tick(300_000);
assert.equal(getCached('0'), null);
putCached('next', 42);
assert.equal(getCached('next'), 42);
mock.timers.tick(300_000);
assert.equal(getCached('next'), null);

const credits = new Map();
for (let i = 0; i < 1000; i++) cacheMetadata(credits, String(i), i);
assert.equal(credits.size, 16);
assert.equal(credits.get('999'), 999);
assert.equal(credits.has('0'), false);
mock.timers.reset();
