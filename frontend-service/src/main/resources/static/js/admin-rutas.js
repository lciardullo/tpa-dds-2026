/* Habilita solo los datos correspondientes a la accion elegida para cada entrega. */
(function () {
  document.querySelectorAll('[data-entrega-form]').forEach(function (form) {
    var accion = form.querySelector('[name="accion"]');
    function actualizar() {
      form.querySelectorAll('[data-accion-campos]').forEach(function (panel) {
        var visible = panel.dataset.accionCampos.split(' ').includes(accion.value);
        panel.hidden = !visible;
        panel.querySelectorAll('input, textarea, select').forEach(function (campo) {
          campo.disabled = !visible;
          campo.required = visible && campo.hasAttribute('data-required');
        });
      });
    }
    accion.addEventListener('change', actualizar);
    actualizar();
  });
})();
