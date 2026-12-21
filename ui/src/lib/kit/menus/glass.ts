const frame = () => new Promise<void>((resolve) => requestAnimationFrame(() => resolve()));
let queue = Promise.resolve();
let nextId = 0;

// Render coordinates instead of copying app content into WebGL. This keeps live artwork,
// text, remote images and scroll positions in the browser's own backdrop compositor.
async function renderLens(width: number, height: number, radius: number, signal: AbortSignal) {
	const { LiquidGlass } = await import('@ybouane/liquidglass');
	if (signal.aborted || document.hidden) return;
	const root = document.createElement('div');
	root.setAttribute('aria-hidden', 'true');
	root.style.cssText = `position:fixed;inset:0 auto auto 0;opacity:0;pointer-events:none;
		width:${width}px;height:${height}px;zoom:${1 / (document.documentElement.getBoundingClientRect().width / document.documentElement.offsetWidth)}`;
	const panel = document.createElement('div');
	panel.style.cssText = 'position:absolute;inset:0';
	const grid = document.createElement('canvas');
	grid.width = width;
	grid.height = height;
	const ctx = grid.getContext('2d', { willReadFrequently: true });
	if (!ctx) return;
	const source = ctx.createImageData(width, height);
	for (let i = 0; i < width * height; i++) {
		source.data[i * 4] = (i % width) * 255 / width;
		source.data[i * 4 + 1] = Math.floor(i / width) * 255 / height;
		// Constant blue measures the shader's depth-dependent brightness.
		source.data[i * 4 + 2] = 128;
		source.data[i * 4 + 3] = 255;
	}
	ctx.putImageData(source, 0, 0);
	root.append(grid, panel);
	document.body.append(root);
	let glass: InstanceType<typeof LiquidGlass> | undefined;
	try {
		// Regular optics, with lighting applied separately to the rim in CSS.
		glass = await LiquidGlass.init({
			root, glassElements: [panel],
			defaults: { cornerRadius: radius, blurAmount: 0, chromAberration: 0,
				edgeHighlight: 0, fresnel: 0, shadowOpacity: 0 }
		});
		await frame();
		const canvas = panel.querySelector('canvas');
		if (signal.aborted || !canvas?.width) return;
		const x = (canvas.offsetWidth - width) / 2;
		const y = (canvas.offsetHeight - height) / 2;
		ctx.drawImage(canvas, -x, -y, canvas.offsetWidth, canvas.offsetHeight);
		const map = ctx.getImageData(0, 0, width, height);
		// feDisplacementMap treats 0.5 as neutral. A scale of 64 allows ±32px of bend.
		for (let i = 0; i < map.data.length; i += 4) {
			const gain = 128 / Math.max(1, map.data[i + 2]);
			map.data[i] = 128 + (map.data[i] * gain - source.data[i]) * width / 64;
			map.data[i + 1] = 128 + (map.data[i + 1] * gain - source.data[i + 1]) * height / 64;
			map.data[i + 2] = 0;
		}
		ctx.putImageData(map, 0, 0);
		// Smooth only the 8-bit displacement field to remove pixel-sized steps.
		// The content itself is never blurred.
		ctx.filter = 'blur(1.5px)';
		ctx.drawImage(grid, 0, 0);
		return grid.toDataURL();
	} finally {
		glass?.destroy();
		root.remove();
	}
}

export function menuGlass(menu: HTMLElement) {
	if (!/Windows/.test(navigator.userAgent) ||
		matchMedia('(forced-colors: active)').matches) return;
	const controller = new AbortController();
	const id = `regular-glass-${++nextId}`;
	const svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
	svg.setAttribute('aria-hidden', 'true');
	svg.style.cssText = 'position:fixed;width:0;height:0;pointer-events:none';
	const { signal } = controller;
	// Serialize initialization so nested menus never allocate concurrent contexts.
	queue = queue.then(async () => {
		if (signal.aborted) return;
		const width = menu.offsetWidth;
		const height = menu.offsetHeight;
		if (!width || !height || width * height > 1_000_000) return;
		const radius = parseFloat(getComputedStyle(menu).borderTopLeftRadius);
		const map = await renderLens(width, height, radius, signal);
		if (!map || signal.aborted) return;
		svg.innerHTML = `<filter id="${id}" x="0" y="0" width="100%" height="100%" color-interpolation-filters="sRGB">
			<feImage href="${map}" preserveAspectRatio="none" x="0" y="0" width="${width}" height="${height}" result="lens"/>
			<feDisplacementMap in="SourceGraphic" in2="lens" scale="64" xChannelSelector="R" yChannelSelector="G"/>
		</filter>`;
		document.body.append(svg);
		menu.style.setProperty('--glass-lens', `url(#${id})`);
	}).catch(() => { /* No WebGL: keep the transparent CSS panel. */ });
	return () => {
		controller.abort();
		svg.remove();
		menu.style.removeProperty('--glass-lens');
	};
}
