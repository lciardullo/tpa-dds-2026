const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const script = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/importar-csv.js'), 'utf8');

test('la importación bloquea durante consulta y escritura, evita duplicados y habilita el reintento tras un error', async () => {
  const requests = [];
  const attributes = {};
  const form = { action: '/admin/importar-csv', handlers: {},
    addEventListener(name, handler) { this.handlers[name] = handler; },
    querySelector() { return { value: 'csrf-prueba' }; },
    setAttribute(name, value) { attributes[name] = value; },
    removeAttribute(name) { delete attributes[name]; } };
  const button = { textContent: 'Procesar CSV', disabled: false };
  const error = { textContent: '', hidden: true };
  const elements = { '#form-importar-csv': form, '#csv-input': {}, '#btn-procesar-csv': button, '#csv-error': error };
  vm.runInNewContext(script, {
    document: { querySelector: selector => elements[selector] },
    window: { showToast() {} },
    FormData: class {},
    fetch(url, options) { return new Promise((resolve, reject) => requests.push({ url, options, resolve, reject })); }
  });
  const submit = () => form.handlers.submit({ preventDefault() {} });
  assert.equal(button.disabled, true);
  await submit();
  assert.equal(requests.length, 1, 'No inicia una importación mientras recupera el estado anterior');
  requests[0].resolve({ status: 204 });
  await new Promise(resolve => setImmediate(resolve));
  assert.equal(button.disabled, false);

  const first = submit();
  await submit();
  assert.equal(requests.length, 2, 'Solo se envía un POST aunque se repita submit');
  assert.equal(requests[1].options.method, 'POST');
  assert.equal(button.disabled, true);
  assert.equal(button.textContent, 'Procesando…');
  assert.equal(attributes['aria-busy'], 'true');
  requests[1].reject(new Error('Conexión interrumpida'));
  await first;
  assert.equal(button.disabled, false);
  assert.equal(button.textContent, 'Procesar CSV');
  assert.equal(error.textContent, 'Conexión interrumpida');
  assert.equal(attributes['aria-busy'], undefined);

  const retry = submit();
  assert.equal(requests.length, 3);
  requests[2].resolve({ status: 204 });
  await retry;
  assert.equal(button.disabled, false);
});
