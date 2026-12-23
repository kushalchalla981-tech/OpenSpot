// Keyed in-memory cache for browse pages: show instantly on revisit, revalidate in background.
// Data is copied into each page's own $state, so no reactivity is needed here.
const TTL_MS = 5 * 60_000; // YouTube browse data is stable on this horizon
// Community cards each cache the playlist they preview, so a scrolled shelf alone can fill 20 slots.
const windows = typeof navigator !== 'undefined' && /Windows/.test(navigator.userAgent);
const MAX_ENTRIES = windows ? 12 : 80;

/** Bound per-track metadata across long listening sessions. */
export function cacheMetadata<T>(cache: Map<string, T>, key: string, value: T) {
	if (windows && cache.size >= 16 && !cache.has(key)) {
		cache.delete(cache.keys().next().value!);
	}
	cache.set(key, value);
}

const store = new Map<string, { data: unknown; at: number }>();

// Don't retain old search and playlist results indefinitely when the user stops browsing.
let expiry: ReturnType<typeof setTimeout> | undefined;
function expirePages() {
	expiry = undefined;
	const now = Date.now();
	let next = Infinity;
	for (const [key, page] of store) {
		const remaining = page.at + TTL_MS - now;
		if (remaining <= 0) store.delete(key);
		else next = Math.min(next, remaining);
	}
	if (next !== Infinity) expiry = setTimeout(expirePages, next);
}

export function trimBackgroundPages() {
	if (!windows) return;
	for (const key of store.keys()) {
		if (store.size <= 4) break;
		store.delete(key);
	}
}

export function getCached<T>(key: string): T | null {
	const e = store.get(key);
	if (!e) return null;
	if (Date.now() - e.at > TTL_MS) {
		store.delete(key);
		return null;
	}
	// Promote hits without extending the freshness deadline.
	store.delete(key);
	store.set(key, e);
	return e.data as T;
}

export function putCached(key: string, data: unknown): void {
	if (store.size >= MAX_ENTRIES && !store.has(key)) {
		// Map iterates in insertion order — evict the oldest entry.
		const oldest = store.keys().next().value;
		if (oldest !== undefined) store.delete(oldest);
	}
	store.delete(key); // re-insert so revalidated entries move to the back
	store.set(key, { data, at: Date.now() });
	if (windows && expiry === undefined) expiry = setTimeout(expirePages, TTL_MS);
}

/** Library ▸ Songs, shared: every write that changes what's in that list has to drop it. */
export const LIBRARY_SONGS_KEY = 'library:songs';

export function invalidateCached(key: string): void {
	store.delete(key);
}

/** Every entry under a key, whatever was appended to it. A playlist is cached once per sort order
 *  (`playlist:<id>`, `playlist:<id>:title:desc`, ...), so dropping the one on screen leaves the
 *  other orders holding rows the user has just removed, and changing the sort brings them back. */
export function invalidateCachedPrefix(prefix: string): void {
	for (const key of [...store.keys()]) {
		if (key === prefix || key.startsWith(`${prefix}:`)) store.delete(key);
	}
}

/** Drop everything — browse data is per-account, so sign-in/out makes all of it stale. */
export function clearCached(): void {
	store.clear();
	try {
		localStorage.removeItem('encore:home:v1'); // discover/data.ts HOME_STORE (stream: perf)
	} catch {
		/* unavailable */
	}
}
