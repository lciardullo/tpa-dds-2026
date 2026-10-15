const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

const script = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/app.js'), 'utf8');
const filters = script.slice(script.indexOf('(function initListFilters()'));

function pantalla() {
  const filas = [
    { dataset: { categoria: 'Alimentos', subcategoria: 'Leche', estado: 'En traslado' } },
    { dataset: { categoria: 'Alimentos', subcategoria: 'Fideos', estado: 'Entregada' } },
    { dataset: { categoria: 'Vestimenta', subcategoria: 'Abrigos', estado: 'Entregada' } }
  ];
  const empty = {};
  const container = {
    querySelectorAll: () => filas,
    querySelector: () => empty
  };
  function control(key, value, checkbox = false) {
    const listeners = {};
    return {
      dataset: { filter: key }, value,
      type: checkbox ? 'checkbox' : 'select-one', tagName: checkbox ? 'INPUT' : 'SELECT',
      checked: false, selectedIndex: 0, options: [{ text: 'Todos' }, { text: value }],
      closest: () => container,
      addEventListener: (event, callback) => { listeners[event] = callback; },
      cambiar(value) {
        if (checkbox) this.checked = value;
        else { this.value = value; this.selectedIndex = value ? 1 : 0; }
        listeners.change();
      }
    };
  }
  const estado = control('estado', '');
  const categoria = control('categoria', '');
  const leche = control('subcategoria', 'Leche', true);
  const fideos = control('subcategoria', 'Fideos', true);
  const abrigos = control('subcategoria', 'Abrigos', true);
  vm.runInNewContext(filters, { document: { querySelectorAll: () => [estado, categoria, leche, fideos, abrigos] } });
  return { filas, empty, estado, categoria, leche, fideos, abrigos, visibles: () => filas.filter(f => !f.hidden) };
}

test('seleccionar varias subcategorías muestra la unión y desmarcar todas quita ese filtro', () => {
  const p = pantalla();
  assert.equal(p.visibles().length, 3);
  p.leche.cambiar(true);
  assert.deepEqual(p.visibles(), [p.filas[0]]);
  p.fideos.cambiar(true);
  assert.deepEqual(p.visibles(), [p.filas[0], p.filas[1]]);
  p.leche.cambiar(false);
  assert.deepEqual(p.visibles(), [p.filas[1]]);
  p.fideos.cambiar(false);
  assert.equal(p.visibles().length, 3);
});

test('las subcategorías se combinan con categoría y estado y muestran el resultado vacío', () => {
  const p = pantalla();
  p.leche.cambiar(true); p.fideos.cambiar(true); p.abrigos.cambiar(true);
  p.categoria.cambiar('Alimentos');
  p.estado.cambiar('Entregada');
  assert.deepEqual(p.visibles(), [p.filas[1]]);
  p.fideos.cambiar(false);
  assert.equal(p.visibles().length, 0);
  assert.equal(p.empty.hidden, false);
  p.estado.cambiar('');
  assert.deepEqual(p.visibles(), [p.filas[0]]);
  assert.equal(p.empty.hidden, true);
});

test('Todas las categorías también desactiva el filtro de categoría', () => {
  const p = pantalla();
  p.categoria.options[0].text = 'Todas las categorías';
  p.categoria.value = 'Todas las categorías';
  p.leche.cambiar(true);
  assert.deepEqual(p.visibles(), [p.filas[0]]);
  p.leche.cambiar(false);
  assert.equal(p.visibles().length, 3);
});
