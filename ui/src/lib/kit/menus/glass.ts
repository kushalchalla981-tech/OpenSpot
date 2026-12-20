const frame = () => new Promise<void>((resolve) => requestAnimationFrame(() => resolve()));
let queue = Promise.resolve();

// Capture one frame per opening. The renderer requires direct children, while Bits UI
// owns the portal, focus, scroll container and placement of the actual menu.
async function capture(menu: HTMLElement, signal: AbortSignal) {
	const root = document.querySelector<HTMLElement>('[data-app-shell]');
	if (!root || signal.aborted) return;
	const { LiquidGlass } = await import('@ybouane/liquidglass');
	await frame();
	if (document.hidden || signal.aborted) return;
	const rect = menu.getBoundingClientRect();
	if (signal.aborted || !rect.width || !rect.height) return;

	const panel = document.createElement('div');
	panel.setAttribute('aria-hidden', 'true');
	panel.style.cssText = `position:fixed;pointer-events:none;opacity:0;z-index:9999;
		left:${rect.left}px;top:${rect.top}px;width:${rect.width}px;height:${rect.height}px`;
	root.append(panel);
	const selection = root.style.userSelect;
	let glass: InstanceType<typeof LiquidGlass> | undefined;
	try {
		glass = await LiquidGlass.init({
			root, glassElements: [panel],
			defaults: {
				cornerRadius: 16, zRadius: 14, refraction: 0.68, blurAmount: 0.22,
				specular: 0.18, edgeHighlight: 0.16, shadowOpacity: 0
			}
		});
		await frame();
		const canvas = panel.querySelector('canvas');
		if (signal.aborted || !canvas?.width) return;
		// The library includes transparent shadow padding around the panel.
		// Avoid retaining a base64 copy of the pixels in inline CSS.
		const blob = await new Promise<Blob | null>((resolve) => canvas.toBlob(resolve));
		if (!blob || signal.aborted) return;
		const url = URL.createObjectURL(blob);
		signal.addEventListener('abort', () => URL.revokeObjectURL(url), { once: true });
		menu.style.setProperty('--glass-image', `url("${url}")`);
		menu.style.setProperty('--glass-size', `${canvas.style.width} ${canvas.style.height}`);
	} finally {
		glass?.destroy();
		panel.remove();
		root.style.userSelect = selection;
	}
}

export function menuGlass(menu: HTMLElement) {
	if (!/Windows/.test(navigator.userAgent) ||
		matchMedia('(forced-colors: active), (prefers-reduced-transparency: reduce)').matches) return;
	const controller = new AbortController();
	// Serialize captures because the renderer temporarily modifies the shared root.
	queue = queue.then(() => capture(menu, controller.signal)).catch(() => {
		// Keep the CSS backdrop when WebGL or image capture is unavailable.
	});
	return () => {
		controller.abort();
		menu.style.removeProperty('--glass-image');
		menu.style.removeProperty('--glass-size');
	};
}
