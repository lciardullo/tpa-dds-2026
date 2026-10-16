(() => {
  'use strict';
  const form = document.querySelector('#asignar-form');
  if (!form) return;
  const status = document.querySelector('#asignar-estado');
  const confirm = document.querySelector('#btn-confirmar-asignacion');
  const retry = document.querySelector('#asignar-reintentar');
  const rankings = document.querySelector('#asignar-rankings');
  const candidates = document.querySelector('#asignar-candidatos');
  const options = document.querySelector('#asignar-opciones');
  let activeId;
  let request;

  function renderRanking(selector, entries, matches) {
    const list = document.querySelector(selector);
    list.replaceChildren();
    for (const candidate of entries || []) {
      const item = document.createElement('li');
      item.textContent = candidate.entidad.razonSocial + ' · Puntaje: ' + candidate.puntuacion
        + (matches.has(candidate.entidad.id) ? ' · Coincide en ambos algoritmos' : '');
      list.append(item);
    }
    if (!list.children.length) {
      const item = document.createElement('li');
      item.textContent = 'Este algoritmo no encontró candidatos.';
      list.append(item);
    }
  }

  async function loadRanking(id) {
    request?.abort();
    const controller = new AbortController();
    request = controller;
    activeId = id;
    confirm.disabled = true;
    retry.hidden = true;
    rankings.hidden = true;
    candidates.hidden = true;
    options.replaceChildren();
    form.action = '/admin/donaciones/segmentadas/' + id + '/asignar';
    status.textContent = 'Consultando los algoritmos de selección…';
    try {
      const csrf = form.querySelector('input[name="_csrf"]');
      if (!csrf) throw new Error('Recargá la página para renovar la sesión.');
      const response = await fetch('/admin/donaciones/segmentadas/' + id + '/ranking', {
        method: 'POST', credentials: 'same-origin', signal: controller.signal,
        headers: { 'X-CSRF-TOKEN': csrf.value, 'Accept': 'application/json' }
      });
      if (response.redirected || response.status === 401 || response.status === 403)
        throw new Error('Tu sesión venció o no permite esta acción. Volvé a iniciar sesión.');
      const result = await response.json();
      if (!response.ok) throw new Error(result.mensaje || 'No se pudo consultar el ranking.');
      if (controller !== request) return;
      const matches = new Set((result.coincidencias || []).map(c => c.entidad.id));
      renderRanking('#ranking-semantica', result.compatibilidadSemantica, matches);
      renderRanking('#ranking-prioridad', result.prioridadSubAtendidos, matches);
      rankings.hidden = false;
      const final = result.candidatosParaSeleccionFinal || [];
      for (const candidate of final) {
        const label = document.createElement('label');
        label.className = 'candidate-row';
        const radio = document.createElement('input');
        radio.type = 'radio';
        radio.name = 'entidadId';
        radio.value = candidate.entidad.id;
        radio.required = true;
        radio.addEventListener('change', () => { confirm.disabled = false; });
        const name = document.createElement('span');
        name.className = 'candidate-name';
        name.textContent = candidate.entidad.razonSocial;
        label.append(radio, name);
        options.append(label);
      }
      candidates.hidden = !final.length;
      status.textContent = final.length ? 'Elegí la entidad beneficiaria para confirmar la asignación.'
        : 'No hay entidades candidatas para esta donación. Revisá las necesidades registradas.';
      retry.hidden = false;
    } catch (error) {
      if (error.name === 'AbortError' || controller !== request) return;
      status.textContent = error.message || 'No se pudo consultar el ranking. Intentá nuevamente.';
      window.showToast(status.textContent, 'error');
      retry.hidden = false;
    }
  }

  document.querySelectorAll('[data-open-modal="modal-asignar"]').forEach(button => {
    button.addEventListener('click', () => {
      document.querySelector('#asignar-contexto').textContent = button.dataset.bien
        + ' · donado por ' + button.dataset.donante;
      const id = button.dataset.segmentadaId;
      if (/^[1-9]\d*$/.test(id)) loadRanking(id);
    });
  });
  retry.addEventListener('click', () => loadRanking(activeId));
  form.addEventListener('submit', () => {
    confirm.disabled = true;
    confirm.textContent = 'Guardando asignación…';
  });
})();
