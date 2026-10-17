const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const script = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/portal-mapa.js'), 'utf8');
const scriptAdmin = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/admin-mapa.js'), 'utf8');

function pantalla(respuestas, admin = false) {
  const markers = [];
  const timers = new Map();
  const eventos = {};
  let timerId = 0;
  function node() {
    return { dataset: {}, children: [], textContent: '', appendChild(c) { this.children.push(c); },
      replaceChildren(...c) { this.children = c; } };
  }
  const elementos = { 'pines-data': { textContent: JSON.stringify([{ lat: -34.6, lng: -58.4, patente: 'ABC123', actualizacion: 'hace 1 min' }]) },
    map: { dataset: { ubicacionesUrl: '/donante/mapa/ubicaciones' } },
    'entregas-activas': Object.assign(node(), { dataset: { portal: 'donante' } }), 'mapa-estado': node() };
  elementos['mapa-data'] = { textContent: JSON.stringify({ camiones: [
    { camionId: 1, patente: 'ABC123', lat: -34.6, lng: -58.4 },
    { camionId: 2, patente: 'ABC123', lat: -34.5, lng: -58.3 }], entregas: [] }) };
  elementos['camiones-en-mapa'] = node();
  elementos['cantidad-camiones'] = node();
  ['layer-camiones', 'layer-entregadas', 'layer-deposito'].forEach(id => {
    elementos[id] = { addEventListener() {} };
  });
  const mapa = { setView() { return this; }, fitBounds() {}, removeLayer(m) { m.removed = true; } };
  const documento = { hidden: false, getElementById: id => elementos[id], createElement: node, createDocumentFragment: node };
  vm.runInNewContext(admin ? scriptAdmin : script, {
    document: documento, window: { addEventListener: (tipo, fn) => { eventos[tipo] = fn; } }, AbortController,
    setTimeout(fn, ms) { const id = ++timerId; timers.set(id, { fn, ms }); return id; }, clearTimeout(id) { timers.delete(id); },
    fetch: async () => {
      const respuesta = respuestas.shift();
      if (respuesta instanceof Error) throw respuesta;
      return { ok: true, status: 200, json: async () => respuesta, ...respuesta };
    },
    L: { map: () => mapa, tileLayer: () => ({ addTo() {} }), divIcon: () => ({}),
      layerGroup: () => ({ addTo() { return this; }, addLayer() {}, removeLayer(m) { m.removed = true; } }),
      featureGroup: () => ({ getBounds: () => ({ pad() {} }) }),
      marker(coords) {
        const m = { coords, removed: false, addTo() { return this; }, bindPopup() { return this; },
          setPopupContent() { return this; }, setLatLng(c) { this.coords = c; return this; }, getLatLng() { return this.coords; } };
        markers.push(m); return m;
      } }
  });
  return { markers, elementos, eventos, timers,
    async siguiente() {
      const entry = [...timers].find(([, t]) => t.ms === 5000);
      assert.ok(entry); timers.delete(entry[0]); await entry[1].fn();
    } };
}

const flush = () => new Promise(resolve => setImmediate(resolve));
const entrega = { patente: 'ABC123', lat: -34.7, lng: -58.5, actualizacion: 'hace 0 min', detalle: '<script>texto</script>', entidad: 'Entidad' };

test('mueve el marcador sin duplicarlo y lo retira al finalizar la entrega', async () => {
  const p = pantalla([[entrega], []]); await flush();
  assert.equal(p.markers.length, 1);
  assert.equal(p.markers[0].coords[0], -34.7);
  await p.siguiente();
  assert.equal(p.markers[0].removed, true);
});

test('si falla la consulta conserva la ultima posicion y avisa que reintenta', async () => {
  const p = pantalla([new Error('sin conexión')]); await flush();
  assert.equal(p.markers[0].removed, false);
  assert.match(p.elementos['mapa-estado'].textContent, /No se pudo actualizar/);
  assert.ok([...p.timers.values()].some(t => t.ms === 5000));
});

test('al vencer la sesion limpia los datos y deja de consultar', async () => {
  const p = pantalla([{ ok: false, status: 401 }]); await flush();
  assert.equal(p.markers[0].removed, true);
  assert.equal(p.elementos['entregas-activas'].children.length, 0);
  assert.equal([...p.timers.values()].filter(t => t.ms === 5000).length, 0);
});

test('admin actualiza camiones distintos aunque tengan la misma patente y retira los que ya no tienen posicion', async () => {
  const p = pantalla([[
    { camionId: 1, patente: 'ABC123', lat: -34.7, lng: -58.5 },
    { camionId: 2, patente: 'ABC123', lat: -34.8, lng: -58.6 }
  ], [{ camionId: 1, patente: 'ABC123', lat: -34.9, lng: -58.7 }]], true);
  await flush();
  assert.equal(p.markers.length, 2);
  assert.equal(p.markers[0].coords[0], -34.7);
  assert.equal(p.markers[1].coords[0], -34.8);
  await p.siguiente();
  assert.equal(p.markers[0].coords[0], -34.9);
  assert.equal(p.markers[1].removed, true);
  assert.equal(p.elementos['cantidad-camiones'].textContent, 1);
});
