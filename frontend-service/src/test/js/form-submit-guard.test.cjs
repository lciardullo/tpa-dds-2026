const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const script = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/form-submit-guard.js'), 'utf8');

function page() {
  const submitHandlers = [];
  const windowHandlers = {};
  vm.runInNewContext(script, {
    document: {
      addEventListener(name, callback, capture) { submitHandlers.push({ callback, capture: !!capture }); },
      createElement() { return { remove() { this.removed = true; } }; }
    },
    window: { addEventListener(name, callback) { windowHandlers[name] = callback; } }
  });
  return {
    show() { windowHandlers.pageshow(); },
    submit(form, submitter, formHandler = () => {}) {
      const event = { target: form, submitter, defaultPrevented: false,
        preventDefault() { this.defaultPrevented = true; },
        stopImmediatePropagation() { this.stopped = true; } };
      for (const h of submitHandlers.filter(h => h.capture)) h.callback(event);
      if (!event.stopped) {
        formHandler(event);
        for (const h of submitHandlers.filter(h => !h.capture)) h.callback(event);
      }
      return event;
    }
  };
}

function button(disabled = false, name = '') {
  return { tagName: 'BUTTON', type: 'submit', name, value: 'ENTIDAD', disabled,
    dataset: {}, innerHTML: '<span>Guardar</span>', textContent: 'Guardar', getAttribute() { return null; } };
}
function form(method = 'post', buttons = [button()]) {
  const attributes = {};
  return { method, elements: [...buttons, { type: 'text', value: 'dato', disabled: false }], hidden: [],
    getAttribute(name) { return attributes[name] ?? null; },
    setAttribute(name, value) { attributes[name] = value; },
    removeAttribute(name) { delete attributes[name]; },
    appendChild(value) { this.hidden.push(value); } };
}

test('bloquea doble clic y Enter antes de ejecutar nuevamente los handlers del formulario', () => {
  const p = page(); const f = form(); const b = f.elements[0]; let calls = 0;
  assert.equal(p.submit(f, b, () => calls++).defaultPrevented, false);
  assert.equal(b.disabled, true);
  assert.equal(b.textContent, 'Procesando…');
  assert.equal(f.elements[1].disabled, false);
  assert.equal(f.getAttribute('aria-busy'), 'true');
  assert.equal(p.submit(f, b, () => calls++).defaultPrevented, true);
  assert.equal(p.submit(f, null, () => calls++).defaultPrevented, true);
  assert.equal(calls, 1);
});

test('un formulario cancelado por validación se puede corregir y enviar', () => {
  const p = page(); const f = form(); const b = f.elements[0];
  p.submit(f, b, e => e.preventDefault());
  assert.equal(b.disabled, false);
  assert.equal(f.getAttribute('aria-busy'), null);
  assert.equal(p.submit(f, b).defaultPrevented, false);
  assert.equal(b.disabled, true);
});

test('los formularios GET y los envíos fetch conservan su propio comportamiento', () => {
  const p = page(); const get = form('get'); const async = form();
  p.submit(get, get.elements[0]);
  p.submit(async, async.elements[0], e => e.preventDefault());
  assert.equal(get.elements[0].disabled, false);
  assert.equal(async.elements[0].disabled, false);
});

test('conserva nombre y valor del botón, los campos y los otros botones originalmente deshabilitados', () => {
  const p = page(); const b = button(false, 'rol'); const unavailable = button(true); const f = form('post', [b, unavailable]);
  p.submit(f, b);
  assert.equal(f.hidden.length, 1);
  assert.equal(f.hidden[0].name, 'rol');
  assert.equal(f.hidden[0].value, 'ENTIDAD');
  p.show();
  assert.equal(b.disabled, false);
  assert.equal(unavailable.disabled, true);
  assert.equal(f.hidden[0].removed, true);
  assert.equal(b.innerHTML, '<span>Guardar</span>');
  assert.equal(f.getAttribute('aria-busy'), null);
  assert.equal(p.submit(f, b).defaultPrevented, false);
});

test('el bloqueo es por formulario y restaura el texto de inputs submit al volver del historial', () => {
  const p = page(); const f = form(); const other = form();
  const input = { ...button(), tagName: 'INPUT', value: 'Crear', dataset: { busyLabel: 'Guardando…' } };
  other.elements = [input];
  p.submit(f, f.elements[0]);
  assert.equal(p.submit(other, input).defaultPrevented, false);
  assert.equal(input.value, 'Guardando…');
  p.show();
  assert.equal(input.value, 'Crear');
  assert.equal(input.disabled, false);
});
