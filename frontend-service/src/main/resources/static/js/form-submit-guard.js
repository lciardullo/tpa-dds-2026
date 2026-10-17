/* Bloqueo de envíos nativos mientras el navegador espera la respuesta del servidor.
   Los formularios con fetch cancelan submit y administran su propio ciclo de espera. */
(function () {
  'use strict';
  const pending = new Map();

  function isWrite(form, submitter) {
    return (submitter?.getAttribute('formmethod') || form.method).toLowerCase() === 'post';
  }

  // Un segundo submit se cancela antes de que otros handlers puedan actuar.
  document.addEventListener('submit', function (event) {
    if (!pending.has(event.target)) return;
    event.preventDefault();
    event.stopImmediatePropagation();
  }, true);

  // Los validadores del formulario ya tuvieron oportunidad de cancelar el envío.
  document.addEventListener('submit', function (event) {
    const form = event.target;
    if (event.defaultPrevented || !isWrite(form, event.submitter)) return;
    if (pending.has(form)) { event.preventDefault(); return; }

    const buttons = Array.from(form.elements)
      .filter(control => (control.type === 'submit' || control.type === 'image') && !control.disabled)
      .map(control => ({ control, html: control.innerHTML, value: control.value }));
    const state = { buttons, busy: form.getAttribute('aria-busy'), submitterValue: null };
    pending.set(form, state);

    // Un botón disabled deja de formar parte de los datos del formulario.
    // Se conserva su nombre y valor antes de deshabilitarlo (p. ej. name="rol").
    if (event.submitter?.name && !event.submitter.disabled) {
      const value = document.createElement('input');
      value.type = 'hidden';
      value.name = event.submitter.name;
      value.value = event.submitter.value;
      form.appendChild(value);
      state.submitterValue = value;
    }
    form.setAttribute('aria-busy', 'true');
    buttons.forEach(({ control }) => {
      control.disabled = true;
      const label = control.dataset.busyLabel || 'Procesando…';
      if (control.tagName === 'BUTTON') control.textContent = label;
      else if (control.type === 'submit') control.value = label;
    });
  });

  // Volver con Atrás/Adelante puede recuperar el DOM desde la caché del navegador.
  window.addEventListener('pageshow', function () {
    pending.forEach((state, form) => {
      state.buttons.forEach(({ control, html, value }) => {
        control.disabled = false;
        if (control.tagName === 'BUTTON') control.innerHTML = html;
        else control.value = value;
      });
      if (state.busy === null) form.removeAttribute('aria-busy');
      else form.setAttribute('aria-busy', state.busy);
      state.submitterValue?.remove();
    });
    pending.clear();
  });
})();
