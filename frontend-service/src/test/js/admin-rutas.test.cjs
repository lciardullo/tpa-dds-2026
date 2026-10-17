const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
const path = require('node:path');
test('cada accion habilita y exige solamente sus propios campos', () => {
  let cambio;
  const accion = { value: '', addEventListener(tipo, fn) { cambio = fn; } };
  function panel(acciones, obligatorio) {
    const campo = { hasAttribute: () => obligatorio };
    return { dataset: { accionCampos: acciones }, campo, querySelectorAll: () => [campo] };
  }
  const motivo = panel('FALLAR NO_RECIBIDA', true), fotos = panel('CONFIRMAR', false), deposito = panel('VOLVER_A_PENDIENTE', true);
  const panels = [motivo, fotos, deposito];
  vm.runInNewContext(fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/admin-rutas.js'), 'utf8'), {
    document: { querySelectorAll: () => [{ querySelector: () => accion, querySelectorAll: () => panels }] }
  });
  assert.ok(panels.every(p => p.hidden && p.campo.disabled));
  accion.value = 'FALLAR'; cambio(); assert.equal(motivo.campo.required, true); assert.equal(fotos.campo.disabled, true);
  accion.value = 'CONFIRMAR'; cambio(); assert.equal(fotos.hidden, false); assert.equal(motivo.campo.required, false);
  accion.value = 'VOLVER_A_PENDIENTE'; cambio(); assert.equal(deposito.campo.required, true); assert.equal(fotos.campo.disabled, true);
});
