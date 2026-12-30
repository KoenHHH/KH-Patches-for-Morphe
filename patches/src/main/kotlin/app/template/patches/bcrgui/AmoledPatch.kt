package app.template.patches.bcrgui

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.rawResourcePatch

private val COMPATIBILITY_BCR_GUI = Compatibility(
    name = "BCR-GUI",
    packageName = "com.github.nicorac.bcrgui",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x43A047,
    targets = listOf(AppTarget(version = null), AppTarget(version = "1.16.3"))
)

// Added to the app: applies the saved look and adds a "Theme" section to its settings page.
private val LOOK_JS = """
(function () {
  var root = document.documentElement;
  function load(k, d) { try { var v = localStorage.getItem(k); return v === null ? d : v; } catch (e) { return d; } }
  function save(k, v) { try { localStorage.setItem(k, v); } catch (e) {} }
  var amoled = load('morphe.amoled', '1') === '1';
  var accent = load('morphe.accent', '');

  var css = 'html.morphe-amoled body, html.morphe-amoled body.dark { color-scheme: dark;';
  var vars = { 'background-color': '#000', 'background-color-rgb': '0,0,0', 'text-color': '#dfdfdf',
    'text-color-rgb': '223,223,223', 'toolbar-background': '#000', 'toolbar-color': '#dfdfdf',
    'toolbar-color-rgb': '223,223,223', 'item-background': '#000', 'item-background-selected': '#0d0d0d',
    'card-background': '#000' };
  Object.keys(vars).forEach(function (k) { css += '--ion-' + k + ':' + vars[k] + ' !important;'; });
  for (var i = 1; i < 20; i++) {
    var g = Math.floor(i * 255 / 20);
    css += '--ion-color-step-' + i * 50 + ':rgb(' + g + ',' + g + ',' + g + ') !important;';
  }
  css += '--player-background-color:#000 !important;}' +
    'html.morphe-amoled ion-toolbar { --background: #000 !important; }' +
    'html.morphe-amoled .items .item { border: 1px solid #222; }' +
    'html.morphe-accent body, html.morphe-accent body.dark {' +
    '--ion-color-primary: var(--morphe) !important; --ion-color-primary-rgb: var(--morphe-rgb) !important;' +
    '--ion-color-primary-contrast: var(--morphe-text) !important; --ion-color-primary-contrast-rgb: var(--morphe-text-rgb) !important;' +
    '--ion-color-primary-shade: color-mix(in srgb, var(--morphe), #000 15%) !important;' +
    '--ion-color-primary-tint: color-mix(in srgb, var(--morphe), #fff 15%) !important;' +
    '--ion-color-primary-darker: color-mix(in srgb, var(--morphe), #000 30%) !important; }' +
    'html.morphe-accent:not(.morphe-amoled) body:not(.dark) app-header ion-toolbar { --background: var(--morphe) !important; }' +
    'html.morphe-accent:not(.morphe-amoled) ion-item-divider { --background: color-mix(in srgb, var(--morphe) 15%, transparent) !important; }' +
    '#morphe-look input[type=checkbox] { width: 22px; height: 22px; margin-left: auto; accent-color: var(--ion-color-primary); }' +
    'html.morphe-accent:not(.morphe-amoled) body:not(.dark) app-header ion-toolbar { --color: var(--morphe-text) !important; }' +
    '#morphe-look .pick { padding: 12px 16px 24px; display: flex; flex-direction: column; align-items: center; gap: 14px; }' +
    '#morphe-look .wheel { position: relative; width: 220px; height: 220px; border-radius: 50%; touch-action: none;' +
    'background: radial-gradient(circle closest-side, #fff, rgba(255,255,255,0)), conic-gradient(red, yellow, lime, cyan, blue, magenta, red); }' +
    '#morphe-look .mark { position: absolute; width: 22px; height: 22px; margin: -11px; border-radius: 50%; border: 3px solid #fff; box-shadow: 0 0 0 2px #000; pointer-events: none; }' +
    '#morphe-look input[type=range] { width: 220px; accent-color: var(--ion-color-primary); }' +
    '#morphe-look button { padding: 8px 16px; border-radius: 8px; border: 1px solid #777; background: transparent; color: inherit; }';
  var style = document.createElement('style');
  style.textContent = css;
  document.head.appendChild(style);

  function apply() {
    root.classList.toggle('morphe-amoled', amoled);
    root.classList.toggle('morphe-accent', accent !== '');
    var n = parseInt(accent.slice(1), 16);
    root.style.setProperty('--morphe', accent);
    var r = n >> 16, g = (n >> 8) & 255, b = n & 255;
    var dark = r * 0.299 + g * 0.587 + b * 0.114 > 150;
    root.style.setProperty('--morphe-rgb', [r, g, b].join(','));
    root.style.setProperty('--morphe-text', dark ? '#000' : '#fff');
    root.style.setProperty('--morphe-text-rgb', dark ? '0,0,0' : '255,255,255');
  }

  function toHex(h, s, v) {
    function f(n) {
      var k = (n + h / 60) % 6;
      var c = Math.round(255 * v * (1 - s * Math.max(0, Math.min(k, 4 - k, 1))));
      return (c < 16 ? '0' : '') + c.toString(16);
    }
    return '#' + f(5) + f(3) + f(1);
  }

  function toHsv(hex) {
    var n = parseInt(hex.slice(1), 16), r = (n >> 16) / 255, g = ((n >> 8) & 255) / 255, b = (n & 255) / 255;
    var max = Math.max(r, g, b), d = max - Math.min(r, g, b), h = 0;
    if (d) h = max === r ? (g - b) / d : max === g ? (b - r) / d + 2 : (r - g) / d + 4;
    return [(h * 60 + 360) % 360, max ? d / max : 0, max];
  }

  function build() {
    var list = document.querySelector('app-settings ion-list');
    if (!list || list.querySelector('#morphe-look')) return;
    var box = document.createElement('div');
    box.id = 'morphe-look';
    box.innerHTML = '<ion-item-divider><h4>Theme</h4></ion-item-divider>' +
      '<ion-item><span>AMOLED Black Theme</span><input type="checkbox" aria-label="AMOLED Black Theme"></ion-item>' +
      '<div class="pick"><div>Accent Color</div><div class="wheel"><div class="mark"></div></div>' +
      '<input type="range" min="20" max="100" aria-label="Brightness"><button type="button">Original Color</button></div>';
    var check = box.querySelector('input');
    check.checked = amoled;
    check.onchange = function () { amoled = check.checked; save('morphe.amoled', amoled ? '1' : '0'); apply(); };
    var wheel = box.querySelector('.wheel'), mark = box.querySelector('.mark'), bright = box.querySelector('input[type=range]');
    var hsv = toHsv(accent || '#43a047');
    function place() {
      var a = hsv[0] * Math.PI / 180;
      mark.style.left = 50 + Math.sin(a) * hsv[1] * 50 + '%';
      mark.style.top = 50 - Math.cos(a) * hsv[1] * 50 + '%';
      bright.value = Math.round(hsv[2] * 100);
    }
    function pick() {
      accent = toHex(hsv[0], hsv[1], hsv[2]); save('morphe.accent', accent); apply(); place();
    }
    function drag(e) {
      var r = wheel.getBoundingClientRect(), x = e.clientX - r.left - r.width / 2, y = e.clientY - r.top - r.height / 2;
      hsv[0] = (Math.atan2(x, -y) * 180 / Math.PI + 360) % 360;
      hsv[1] = Math.min(1, Math.sqrt(x * x + y * y) / (r.width / 2));
      pick();
    }
    wheel.onpointerdown = function (e) { wheel.setPointerCapture(e.pointerId); drag(e); };
    wheel.onpointermove = function (e) { if (wheel.hasPointerCapture(e.pointerId)) drag(e); };
    bright.oninput = function () { hsv[2] = bright.value / 100; pick(); };
    box.querySelector('button').onclick = function () {
      accent = ''; save('morphe.accent', ''); apply(); hsv = toHsv('#43a047'); place();
    };
    place();
    list.appendChild(box);
  }

  apply();
  new MutationObserver(build).observe(root, { childList: true, subtree: true });
})();
"""

@Suppress("unused")
val amoledThemePatch = rawResourcePatch(
    name = "AMOLED Black Theme",
    description = "Adds AMOLED black and accent color options to the app's settings.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BCR_GUI)

    execute {
        get("assets/public/morphe-look.js").writeText(LOOK_JS)

        val index = get("assets/public/index.html")
        val html = index.readText()
        check("</head>" in html) { "BCR-GUI index.html has no </head>" }
        index.writeText(html.replaceFirst("</head>", "<script src=\"morphe-look.js\"></script></head>"))
    }
}
