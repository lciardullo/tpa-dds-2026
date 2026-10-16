const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const script = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/index.js'), 'utf8');

function pantalla(entregas) {
  const marcadores = [], capas = new Set(), encuadres = [];
  const aviso = { hidden: true };
  const filtros = Object.fromEntries(['periodo', 'categoria'].map(nombre => [nombre, {
    value: nombre === 'periodo' ? 'todo' : 'todas', addEventListener(tipo, fn) { this.cambiar = fn; }
  }]));
  const mapa = {
    setView() { return this; }, hasLayer(m) { return capas.has(m); },
    removeLayer(m) { capas.delete(m); }, fitBounds(bounds) { encuadres.push(bounds); }
  };
  vm.runInNewContext(script, {
    document: {
      getElementById(id) { return id === 'entregas-data' ? { textContent: JSON.stringify(entregas) } : aviso; },
      querySelector(id) { return filtros[id.replace('#filtro-', '')]; },
      createElement() { return { appendChild() {} }; }
    },
    L: {
      map: () => mapa, tileLayer: () => ({ addTo() {} }), divIcon: () => ({}),
      featureGroup: markers => ({ getBounds: () => ({ pad: () => markers }) }),
      marker(coords) {
        const marker = { coords, bindPopup() { return this; }, addTo() { capas.add(this); return this; } };
        marcadores.push(marker); return marker;
      }
    }
  });
  return { marcadores, capas, encuadres, aviso, filtros };
}

test('omite ubicaciones ausentes y encuadra el domicilio real de la entidad', () => {
  const p = pantalla([
    { lat: -34.598, lng: -58.420, periodo: 'ultimo-mes' },
    { lat: null, lng: null, periodo: 'ultimo-mes' },
    { lat: 100, lng: -58, periodo: 'todo' }
  ]);
  assert.equal(p.marcadores.length, 1);
  assert.equal(p.marcadores[0].coords[0], -34.598);
  assert.equal(p.marcadores[0].coords[1], -58.420);
  assert.equal(p.encuadres[0][0], p.marcadores[0]);
  assert.equal(p.aviso.hidden, false);
});

test('mantiene el filtro de período y actualiza el aviso sin crear puntos ficticios', () => {
  const p = pantalla([
    { lat: -34.598, lng: -58.420, periodo: 'ultimo-mes' },
    { lat: null, lng: null, periodo: 'todo' }
  ]);
  p.filtros.periodo.value = 'ultimo-mes';
  p.filtros.periodo.cambiar();
  assert.equal(p.capas.size, 1);
  assert.equal(p.aviso.hidden, true);
});

test('sin direcciones ubicables la página funciona con el mapa vacío', () => {
  const p = pantalla([{ lat: null, lng: null, periodo: 'ultimo-mes' }]);
  assert.equal(p.marcadores.length, 0);
  assert.equal(p.encuadres.length, 0);
  assert.equal(p.aviso.hidden, false);
});
