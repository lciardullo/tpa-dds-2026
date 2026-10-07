/* Camiones (admin): el mismo modal sirve para crear y para editar. */
(function () {
  const form = document.getElementById('form-camion');
  if (!form) return;
  const titulo = document.getElementById('modal-camion-title');
  const campos = {
    patente: form.querySelector('#patente'),
    volumen: form.querySelector('#volumen'),
    altura: form.querySelector('#altura'),
    carga: form.querySelector('#carga')
  };

  document.querySelectorAll('[data-open-modal="modal-camion"]').forEach((boton) => {
    boton.addEventListener('click', () => {
      const id = boton.dataset.camionId;
      if (id) {
        titulo.textContent = 'Editar camión';
        form.action = form.dataset.actualizarBase + '/' + encodeURIComponent(id);
        campos.patente.value = boton.dataset.camionPatente || '';
        campos.volumen.value = boton.dataset.camionVolumen || '';
        campos.altura.value = boton.dataset.camionAltura || '';
        campos.carga.value = boton.dataset.camionCarga || '';
      } else {
        titulo.textContent = 'Nuevo camión';
        form.action = form.dataset.crearUrl;
        form.reset();
      }
    });
  });
})();
