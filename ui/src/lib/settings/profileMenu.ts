import { combo } from '$lib/shortcuts';
// The top-bar avatar menu (settings.md "Avatar menu", audit 31): Spotify's text-only list, ≈196px.
// No account is needed for anything: the profile is the local "OpenSpot" one, and YouTube Music
// sign-in is an optional extra at the bottom. Stream p-settings owns the content; TopBar opens it.
import { goto } from '$app/navigation';
import * as api from '$lib/api';
import { auth, startSignIn } from '$lib/player.svelte';
import { lib } from '$lib/library.svelte';
import { openMenu, type MenuEntry, type MenuTarget } from '$lib/kit/menus';
import { goSettings, importFromSpotify, togglePrivateSession } from './actions';
import { isAndroid, linked, openPairing } from '$lib/devices.svelte';
import { W } from '$lib/devices';

export function profileMenuEntries(): MenuEntry[] {
	const account = auth.account;
	const entries: MenuEntry[] = [
		{ type: 'heading', label: account?.signedIn && account.name ? `OpenSpot \u00b7 ${account.name}` : 'OpenSpot \u00b7 Local profile' },
		{ label: 'Listening stats', onSelect: () => goto('/stats') },
		{ label: 'Recently played', onSelect: () => goto('/history') },
		{ label: 'Import from Spotify', onSelect: importFromSpotify }
	];
	// Device sync (iPhone linking) is desktop-only.
	if (!isAndroid) {
		entries.push(
			linked() ? { label: W.menuLinked, onSelect: () => goSettings('devices') } : { label: W.menuLink, onSelect: () => openPairing() }
		);
	}
	entries.push(
		{ label: 'Private session', checked: lib.privateSession.enabled, onSelect: togglePrivateSession },
		{ label: 'Settings', hint: combo('\u2318,'), onSelect: () => goSettings() },
		{ type: 'separator' },
		account?.signedIn
			? { label: 'Sign out of YouTube Music', onSelect: () => api.signOut() }
			: { label: 'Sign in to YouTube Music', onSelect: () => startSignIn() }
	);
	return entries;
}

export function openProfileMenu(target: MenuTarget) {
	openMenu(target, profileMenuEntries(), { width: 240, align: 'end' });
}
