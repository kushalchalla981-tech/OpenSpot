import { check, type Update } from '@tauri-apps/plugin-updater';
import { relaunch } from '@tauri-apps/plugin-process';
import { toast } from './player.svelte';
import { t } from './i18n.svelte';
import { friendlyNetError } from './neterr';
import { canSelfUpdate, getSettings, openExternal } from './api';
import { isNewer, isPrerelease } from './version';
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
	// Set when Latest differs from this build. `rollback` is true when Latest is OLDER than this
	// build, which is what a pulled release looks like from the inside.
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

async function look(): Promise<boolean> {
	const current = await getVersion();
	try {
		// `allowDowngrades` is the rollback lever: whatever release is marked Latest is what every
		// client converges on, newer or older. Not on a prerelease build, which stays put until stable
		// passes it.
		const u = await check({ allowDowngrades: !isPrerelease(current) });
		if (u) {
			pending = u;
			// Before `available`, so the banner never renders with the wrong button for a frame.
			updateState.canInstall = await canSelfUpdate().catch(() => false);
			updateState.available = { version: u.version, rollback: isNewer(u.currentVersion, u.version) };
			return true;
		}
		return false;
	} catch (e) {
		// Fallback for forks without a signed Tauri latest.json: check GitHub Releases directly.
		const latest = await lookGithub(current);
		if (latest) return true;
		throw e;
	}
}

async function lookGithub(current: string): Promise<boolean> {
	const res = await fetch(RELEASES_API, {
		headers: { Accept: 'application/vnd.github+json' }
	});
	if (!res.ok) return false;
	const data = (await res.json()) as { tag_name?: string; html_url?: string };
	const tag = (data.tag_name ?? '').replace(/^v/i, '').trim();
	if (!tag) return false;
	if (tag === current || (!isNewer(tag, current) && !isNewer(current, tag))) return false;
	pending = null;
	updateState.canInstall = false;
	updateState.available = { version: tag, rollback: isNewer(current, tag) };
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
		if (updateState.available) return; // one is already on screen; don't re-fetch behind it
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
	if (updateState.checking) return updateState.result ?? { message: '', error: false, available: false };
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