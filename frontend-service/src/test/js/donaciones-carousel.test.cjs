const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

const script = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/donaciones-carousel.js'), 'utf8');

function carousel(count, width = 600, reduced = false) {
  const slides = Array.from({ length: count }, (_, i) => ({ offsetLeft: i * 312, offsetWidth: 288 }));
  function control() { return { listeners: {}, addEventListener(event, action) { this.listeners[event] = action; } }; }
  const previous = control();
  const next = control();
  const controls = { hidden: true };
  const position = { textContent: '' };
  let resize;
  const track = Object.assign(control(), {
    clientWidth: width, scrollWidth: Math.max(0, count * 312 - 24), scrollLeft: 0,
    querySelectorAll: selector => selector === '[data-carousel-slide]' ? slides : [],
    scrollTo({ left, behavior }) {
      this.scrollLeft = Math.max(0, Math.min(left, this.scrollWidth - this.clientWidth));
      this.lastBehavior = behavior;
      this.listeners.scroll();
    }
  });
  const elements = { '[data-carousel-track]': track, '[data-carousel-controls]': controls,
    '[data-carousel-previous]': previous, '[data-carousel-next]': next, '[data-carousel-position]': position };
  vm.runInNewContext(script, {
    document: { querySelectorAll: () => [{ querySelector: selector => elements[selector] }] },
    window: { matchMedia: () => ({ matches: reduced }) },
    ResizeObserver: class { constructor(callback) { resize = callback; } observe() {} }
  });
  return { track, controls, previous, next, position, resize,
    key(key) { let prevented = false; track.listeners.keydown({ key, target: track, preventDefault() { prevented = true; } }); return prevented; } };
}

test('sin donaciones no inicializa controles ni observadores', () => {
  const c = carousel(0);
  assert.equal(c.controls.hidden, true);
  assert.equal(c.resize, undefined);
});

test('una donación se muestra sin controles innecesarios', () => {
  const c = carousel(1);
  assert.equal(c.controls.hidden, true);
  assert.equal(c.previous.disabled, true);
  assert.equal(c.next.disabled, true);
});

test('las flechas recorren donaciones y se deshabilitan al llegar a los extremos', () => {
  const c = carousel(4);
  assert.equal(c.position.textContent, '1–2 de 4 donaciones');
  assert.equal(c.previous.disabled, true);
  c.next.listeners.click();
  assert.equal(c.track.scrollLeft, 312);
  assert.equal(c.position.textContent, '2–3 de 4 donaciones');
  c.next.listeners.click();
  assert.equal(c.position.textContent, '3–4 de 4 donaciones');
  assert.equal(c.next.disabled, true);
  c.previous.listeners.click();
  assert.equal(c.track.scrollLeft, 312);
});

test('el teclado permite recorrer, ir al inicio y al final respetando movimiento reducido', () => {
  const c = carousel(4, 288, true);
  assert.equal(c.key('ArrowRight'), true);
  assert.equal(c.track.scrollLeft, 312);
  assert.equal(c.track.lastBehavior, 'auto');
  c.key('End');
  assert.equal(c.next.disabled, true);
  c.key('Home');
  assert.equal(c.previous.disabled, true);
  assert.equal(c.key('Tab'), false);
});

test('al cambiar el ancho se actualizan controles y rango visible', () => {
  const c = carousel(2);
  assert.equal(c.controls.hidden, true);
  c.track.clientWidth = 288;
  c.resize();
  assert.equal(c.controls.hidden, false);
  assert.equal(c.position.textContent, '1 de 2 donaciones');
  assert.equal(c.next.disabled, false);
});
