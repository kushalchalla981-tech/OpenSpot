import { check, type Update } from '@tauri-apps/plugin-updater';
import { relaunch } from '@tauri-apps/plugin-process';
import { toast } from './player.svelte';
import { t } from './i18n.svelte';
import { friendlyNetError } from './neterr';
import { canSelfUpdate, getSettings, openExternal } from './api';
import { isNewer, isNewerBuild } from './version';
import revision from '../../../release-revision.txt?raw';
import { getVersion } from '@tauri-apps/api/app';

/** The kill switch (see the header). */
export const UPDATER_ENABLED = true;

const RELEASES_URL = 'https://github.com/kushalchalla981-tech/OpenSpot/releases/latest';
const RELEASES_API = 'https://api.github.com/repos/kushalchalla981-tech/OpenSpot/releases/latest';

/** The updater plugin's error when Latest's latest.json has no entry for this OS/arch. */
const NO_BUILD_FOR_PLATFORM = /fallback platforms|were found in the response `platforms`|platform .* was not found/i;

/** How often the quiet check repeats while the app stays open. */
export const QUIET_INTERVAL_MS = 6 * 60 * 60 * 1000;

export const updateState = $state({
	// Only signed, newer builds can use the installer.
	available: null as { version: string; rollback: boolean } | null,
	canInstall: true, // always resolved before `available` is set
	checking: false, // Settings "Check for updates" is in flight
	installing: false, // downloading/installing the update
	// The last "Check for updates" outcome (Settings ??? About, OpenSpot ??? Check for Updates???),
	// shown inline under the row. `available` puts Install beside it.
	result: null as { message: string; error: boolean; available: boolean } | null
});

// The resolved handle to download; kept out of reactive state (it's not serializable/renderable).
let pending: Update | null = null;

let checkingRelease: Promise<boolean> | undefined;
function look(): Promise<boolean> {
	return checkingRelease ??= resolveRelease().finally(() => { checkingRelease = undefined; });
}

async function resolveRelease(): Promise<boolean> {
	const current = await getVersion();
	const old = pending;
	pending = null;
	updateState.available = null;
	await old?.close().catch(() => {});
	let update: Update | null;
	try {
		// Ask for differing versions so a signed refresh of the same public tag is visible.
		// Reject downgrades and already installed revisions below.
		update = await check({ allowDowngrades: true, timeout: updateState.installing ? 900000 : 30000 });
	} catch {
		return lookGithub(current);
	}
	if (!update) return false;
	if (!isNewerBuild(update.version, current, Number(revision.trim()))) {
		await update.close();
		return false;
	}
	pending = update;
	updateState.canInstall = await canSelfUpdate().catch(() => false);
	updateState.available = { version: update.version, rollback: false };
	return true;
}

async function lookGithub(current: string): Promise<boolean> {
	const res = await fetch(RELEASES_API, {
		headers: { Accept: 'application/vnd.github+json' },
		cache: 'no-store',
		signal: AbortSignal.timeout(15000)
	});
	if (!res.ok) throw new Error(`GitHub HTTP ${res.status}`);
	const data = (await res.json()) as { tag_name?: string; assets?: { name: string }[] };
	const tag = data.tag_name?.trim().replace(/^v/i, '');
	if (!tag || !/^\d+\.\d+\.\d+(-[\w.-]+)?$/.test(tag)) throw new Error('Invalid GitHub release');
	if (!isNewer(tag, current)) return false;
	if (/Windows/.test(navigator.userAgent) && !data.assets?.some(a => /setup\.exe$/i.test(a.name))) return false;
	updateState.canInstall = false;
	updateState.available = { version: tag, rollback: false };
	return true;
}

/** The line announcing an available version. */
export function availableMessage(a: { version: string; rollback: boolean }): string {
	return t(a.rollback ? 'settings.about.rollback_available' : 'settings.about.update_available', {
		version: a.version
	});
}

/** On app open, and every `QUIET_INTERVAL_MS` after: show the update banner if one exists, stay
 *  silent otherwise. With `update_banner` off the check is skipped entirely. */
export async function checkForUpdatesQuiet() {
	if (!UPDATER_ENABLED) return;
	try {
		if (typeof document !== 'undefined' && document.visibilityState === 'hidden') return;
		if (updateState.available || updateState.checking || updateState.installing) return; // one is already on screen; don't re-fetch behind it
		if ((await getSettings()).update_banner === 'false') return;
		await look();
	} catch (e) {
		console.error('update check failed', e); // no endpoint / offline ??" don't nag on launch
	}
}

/** Settings ??? About's "Check for updates" and the app menu's "Check for Updates???": always reports,
 *  into `updateState.result` (and returns it). */
export async function checkForUpdatesInteractive(): Promise<{ message: string; error: boolean; available: boolean }> {
	if (!UPDATER_ENABLED)
		return (updateState.result = { message: 'Automatic updates are not available yet.', error: false, available: false });
	if (updateState.checking || updateState.installing) return updateState.result ?? { message: '', error: false, available: false };
	updateState.checking = true;
	updateState.result = null;
	try {
		if (await look())
			return (updateState.result = { message: availableMessage(updateState.available!), error: false, available: true });
		return (updateState.result = { message: t('settings.about.up_to_date'), error: false, available: false });
	} catch (e) {
		// The release marked Latest carries no build for this platform yet (a Mac-only release
		// while this copy is Windows/Linux): nothing newer to install, so up to date ??" not an error.
		if (NO_BUILD_FOR_PLATFORM.test(String(e)))
			return (updateState.result = { message: t('settings.about.up_to_date'), error: false, available: false });
		console.warn('update check failed', e);
		const detail = friendlyNetError(String(e), t('errors.unreachable'));
		return (updateState.result = { message: t('settings.about.update_check_failed', { error: detail }), error: true, available: false });
	} finally {
		updateState.checking = false;
	}
}

/** Send the user to the releases page when the update can't be installed in place. */
export function openDownloadPage() {
	openExternal(RELEASES_URL).catch((e) => toast.error(t('toasts.browser_failed', { error: String(e) })));
}

/** Download + install the pending update, then relaunch into the new version. */
export async function installUpdate() {
	if (updateState.installing || updateState.checking) return;
	if (!UPDATER_ENABLED || !pending) {
		openDownloadPage();
		return;
	}
	updateState.installing = true;
	try {
		// Re-read the manifest first: an installer replaced since the banner appeared no longer
		// matches the signature it was offered with. `look` swaps `pending` for the current one.
		if (!(await look())) {
			updateState.available = null;
			updateState.installing = false;
			return;
		}
		if (!pending) {
			openDownloadPage();
			updateState.installing = false;
			return;
		}
		await pending.downloadAndInstall();
		await relaunch();
	} catch (e) {
		toast.error(t('toasts.update_failed', { error: String(e) }));
		updateState.installing = false;
	}
}