/* Necesidades (entidad): la frecuencia solo aplica a las necesidades recurrentes. */
(function () {
  var tipo = document.getElementById('nec-tipo');
  var campo = document.getElementById('campo-frecuencia');
  if (!tipo || !campo) return;
  var select = campo.querySelector('select');

  function actualizar() {
    var recurrente = tipo.value === 'recurrente';
    campo.hidden = !recurrente;
    select.disabled = !recurrente;   // un select deshabilitado no se envía
  }

  tipo.addEventListener('change', actualizar);
  actualizar();
})();
