/** Géométrie du sapin, calculée une fois. Coordonnées dans le viewBox 0 0 600 800. */

export type Kind = 'boule' | 'paquet' | 'etiquette';
export interface Spot { day: number; x: number; y: number; kind: Kind; color: string; ink: string; ribbon: string; }

interface Tier { ya: number; yb: number; hw: number; }

export const TIERS: Tier[] = [
  { ya: 95, yb: 230, hw: 95 },
  { ya: 160, yb: 340, hw: 150 },
  { ya: 260, yb: 460, hw: 200 },
  { ya: 370, yb: 590, hw: 250 },
  { ya: 490, yb: 700, hw: 285 },
];

const C = { rouge: '#A3242B', or: '#C9A227', creme: '#F4ECD8', encre: '#2A1F17', sapin: '#1F3B2D', nuit: '#2B3F6B' };

/** Les cases ne sont pas dans l'ordre, comme sur un vrai calendrier. La 24 est l'étoile du sommet. */
const RAW: [number, number, number, Kind][] = [
  [7, 255, 200, 'boule'], [19, 342, 212, 'etiquette'],
  [3, 215, 318, 'paquet'], [12, 300, 288, 'boule'], [22, 392, 308, 'boule'],
  [15, 165, 438, 'boule'], [1, 240, 405, 'etiquette'], [9, 318, 440, 'paquet'], [20, 385, 398, 'boule'], [5, 445, 430, 'boule'],
  [11, 120, 565, 'paquet'], [17, 190, 528, 'boule'], [2, 262, 570, 'boule'], [23, 338, 532, 'etiquette'], [8, 410, 568, 'boule'], [13, 480, 540, 'paquet'],
  [4, 85, 675, 'boule'], [21, 155, 640, 'etiquette'], [14, 225, 680, 'boule'], [6, 300, 648, 'paquet'], [18, 372, 684, 'boule'], [10, 442, 645, 'boule'], [16, 515, 676, 'etiquette'],
];

export const SPOTS: Spot[] = RAW.map(([day, x, y, kind], i) => {
  if (kind === 'etiquette') return { day, x, y, kind, color: C.creme, ink: C.encre, ribbon: C.rouge };
  const palette = kind === 'paquet'
    ? [[C.rouge, C.creme, C.or], [C.or, C.encre, C.rouge], [C.creme, C.encre, C.sapin], [C.nuit, C.creme, C.or]]
    : [[C.rouge, C.creme, C.or], [C.or, C.encre, C.or], [C.nuit, C.creme, C.or], [C.creme, C.encre, C.or]];
  const [color, ink, ribbon] = palette[i % palette.length];
  return { day, x, y, kind, color, ink, ribbon };
});

function rng(seed: number) {
  return () => (seed = (seed * 16807) % 2147483647) / 2147483647;
}

/** Un étage : bords en dents de branches, base festonnée qui retombe. */
function tierPath(t: Tier, r: () => number): string {
  const n = 4 + Math.round(t.hw / 70);
  const side = (dir: 1 | -1) => {
    const pts: string[] = [];
    for (let i = 1; i <= n; i++) {
      const f = i / n;
      const y = t.ya + (t.yb - t.ya) * f, x = 300 + dir * t.hw * f;
      pts.push(`${(x + dir * (6 + r() * 10)).toFixed(1)},${(y + 3 + r() * 6).toFixed(1)}`);
      if (i < n) {
        const g = (i + 0.2) / n;
        pts.push(`${(300 + dir * (t.hw * g - 12 - r() * 10)).toFixed(1)},${(t.ya + (t.yb - t.ya) * g).toFixed(1)}`);
      }
    }
    return pts;
  };
  const left = side(-1), right = side(1).reverse();
  const x0 = 300 - t.hw - 10, x1 = 300 + t.hw + 10, k = Math.max(3, Math.round(t.hw / 36));
  let base = '';
  for (let j = 1; j <= k; j++) {
    const xa = x0 + ((x1 - x0) * (j - 0.5)) / k, xb = x0 + ((x1 - x0) * j) / k;
    base += ` Q${xa.toFixed(1)},${(t.yb + 12 + r() * 8).toFixed(1)} ${xb.toFixed(1)},${(t.yb + r() * 4).toFixed(1)}`;
  }
  return `M300,${t.ya} L${left.join(' L')}${base} L${right.join(' L')} Z`;
}

/** Quelques traits d'aiguilles par étage, comme un dessin à la plume. */
function needles(t: Tier, r: () => number): string {
  let d = '';
  for (let i = 0; i < 14; i++) {
    const f = 0.25 + r() * 0.7;
    const y = t.ya + (t.yb - t.ya) * f;
    const dx = (r() * 2 - 1) * t.hw * f * 0.8;
    const x = 300 + dx;
    d += `M${x.toFixed(1)},${y.toFixed(1)} l${(dx * 0.12).toFixed(1)},${(10 + r() * 8).toFixed(1)} `;
  }
  return d;
}

/** Neige posée sur le haut de chaque étage et sur les pointes de la base. */
function snowCap(t: Tier, r: () => number, top: boolean): string {
  const w = 16 + t.hw * 0.08;
  // seul le sommet porte un chapeau : celui des autres étages tomberait au milieu de l'étage du dessus
  let d = !top ? '' : `M${300 - w},${t.ya + w * 1.35} Q${300 - w * 0.4},${t.ya + w * 0.9 + r() * 4} 300,${t.ya + w * 1.15} `
    + `Q${300 + w * 0.5},${t.ya + w * 0.95} ${300 + w},${t.ya + w * 1.4} L300,${t.ya - 1} Z `;
  const k = Math.max(3, Math.round(t.hw / 36));
  const x0 = 300 - t.hw - 10, x1 = 300 + t.hw + 10;
  for (let j = 1; j < k; j++) {
    if (r() < 0.35) continue;
    const xb = x0 + ((x1 - x0) * j) / k, rx = 9 + r() * 9;
    d += `M${(xb - rx).toFixed(1)},${t.yb - 1} q${rx},${-(5 + r() * 4)} ${(rx * 2).toFixed(1)},0 z `;
  }
  return d;
}

const rand = rng(1225);
export const TIER_PATHS = TIERS.map((t, i) => ({ body: tierPath(t, rand), needles: needles(t, rand), snow: snowCap(t, rand, i === 0) }));

/** Quatre guirlandes de 12 ampoules : 48 ampoules, une par étoile, qui s'allument du bas vers le haut. */
const GARLANDS: [number, number, number, number, number, number][] = [
  [70, 582, 300, 650, 530, 578],
  [112, 452, 300, 520, 488, 456],
  [160, 334, 300, 395, 442, 330],
  [214, 224, 300, 270, 388, 228],
];
const BULB_COLORS = ['#E2C76B', '#E0545B', '#F4ECD8', '#F0A04B'];

export const GARLAND_PATHS = GARLANDS.map(([x0, y0, cx, cy, x1, y1]) => `M${x0},${y0} Q${cx},${cy} ${x1},${y1}`);

export const BULBS = GARLANDS.flatMap(([x0, y0, cx, cy, x1, y1], g) =>
  Array.from({ length: 12 }, (_, i) => {
    const t = (i + 0.5) / 12, u = 1 - t;
    return {
      x: u * u * x0 + 2 * u * t * cx + t * t * x1,
      y: u * u * y0 + 2 * u * t * cy + t * t * y1 + 5,
      color: BULB_COLORS[(i + g) % BULB_COLORS.length],
      delay: ((i * 7 + g * 5) % 11) * 0.37,
    };
  }));

/** Étoiles du ciel, discrètes. */
const skyRand = rng(77);
export const SKY = Array.from({ length: 70 }, () => ({
  x: skyRand() * 100, y: skyRand() * 100, r: 0.4 + skyRand() * 1.1, twinkle: skyRand() < 0.25, delay: skyRand() * 6,
}));

export const STAR_PATH = (() => {
  const pts: string[] = [];
  for (let i = 0; i < 10; i++) {
    const a = -Math.PI / 2 + (i * Math.PI) / 5, rad = i % 2 === 0 ? 44 : 19;
    pts.push(`${(300 + Math.cos(a) * rad).toFixed(1)},${(66 + Math.sin(a) * rad).toFixed(1)}`);
  }
  return `M${pts.join(' L')} Z`;
})();
