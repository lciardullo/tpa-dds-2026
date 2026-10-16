/* DonaTrack — comportamientos compartidos del maquetado */
(function () {
  'use strict';

  const buscadorDonantes = document.querySelector('#buscador-donantes');
  if (buscadorDonantes) {
    const entrada = document.querySelector('#dni-donante');
    const boton = document.querySelector('#btn-buscar-donante');
    const estado = document.querySelector('#resultado-busqueda-donante');
    const resultados = document.querySelector('#coincidencias-donantes');
    const id = document.querySelector('#donante-elegido-id');
    const elegido = document.querySelector('#donante-elegido');
    const nombre = document.querySelector('#donante-elegido-nombre');
    let solicitud;
    let demora;
    const cancelar = () => { clearTimeout(demora); solicitud?.abort(); solicitud = null; boton.disabled = false; resultados.removeAttribute('aria-busy'); };
    const buscar = async () => {
      cancelar();
      resultados.replaceChildren();
      const consulta = entrada.value.trim();
      if (consulta.replace(/[.\s]/g, '').length < 3) {
        estado.textContent = 'Escribí al menos 3 caracteres para buscar.';
        return;
      }
      const control = new AbortController();
      solicitud = control;
      boton.disabled = true;
      resultados.setAttribute('aria-busy', 'true');
      estado.textContent = 'Buscando donantes…';
      try {
        const respuesta = await fetch(`${buscadorDonantes.dataset.url}?consulta=${encodeURIComponent(consulta)}`, {
          signal: control.signal, headers: { Accept: 'application/json' }
        });
        if (!respuesta.ok || !respuesta.headers.get('content-type')?.includes('application/json')) throw new Error('busqueda');
        const opciones = await respuesta.json();
        if (solicitud !== control) return;
        if (!Array.isArray(opciones)) throw new Error('busqueda');
        opciones.slice(0, 10).forEach(opcion => {
          const tarjeta = document.createElement('button');
          tarjeta.type = 'button'; tarjeta.className = 'donante-result';
          const titulo = document.createElement('strong'); titulo.textContent = opcion.etiqueta;
          const accion = document.createElement('span'); accion.textContent = 'Seleccionar →';
          tarjeta.append(titulo, accion);
          tarjeta.addEventListener('click', () => {
            cancelar(); id.value = opcion.id; nombre.textContent = opcion.etiqueta;
            elegido.hidden = false; resultados.replaceChildren();
            estado.textContent = 'Donante seleccionado. Ya podés completar la donación.';
            document.querySelector('#cambiar-donante').focus();
          });
          resultados.append(tarjeta);
        });
        estado.textContent = opciones.length === 0 ? 'No encontramos coincidencias. Revisá el DNI o la razón social.'
          : opciones.length >= 10 ? 'Se muestran hasta 10 coincidencias. Agregá más caracteres para precisar la búsqueda.'
          : `${opciones.length} coincidencia(s). Elegí al donante para continuar.`;
      } catch (error) {
        if (error.name !== 'AbortError' && solicitud === control) estado.textContent = 'No pudimos realizar la búsqueda. Reintentá; si tu sesión venció, volvé a ingresar.';
      } finally {
        if (solicitud === control) { boton.disabled = false; resultados.removeAttribute('aria-busy'); solicitud = null; }
      }
    };
    entrada.addEventListener('input', () => {
      cancelar(); resultados.replaceChildren(); id.value = ''; elegido.hidden = true;
      estado.textContent = 'Escribí al menos 3 caracteres para buscar.';
      if (entrada.value.trim().replace(/[.\s]/g, '').length >= 3) demora = setTimeout(buscar, 350);
    });
    entrada.addEventListener('keydown', event => { if (event.key === 'Enter') { event.preventDefault(); buscar(); } });
    boton.addEventListener('click', buscar);
    document.querySelector('#cambiar-donante').addEventListener('click', () => {
      cancelar(); id.value = ''; elegido.hidden = true; entrada.value = ''; resultados.replaceChildren();
      estado.textContent = 'Escribí al menos 3 caracteres para buscar.'; entrada.focus();
    });
    document.querySelector('#form-registrar-donacion').addEventListener('submit', event => {
      if (!id.value) { event.preventDefault(); estado.textContent = 'Buscá y seleccioná un donante antes de registrar la donación.'; entrada.focus(); }
    });
  }

  const misionTipo = document.querySelector('[data-mision-tipo]');
  if (misionTipo) {
    const actualizarObjetivo = () => {
      const opcion = misionTipo.selectedOptions[0];
      if (!opcion) return;
      document.querySelector('[data-mision-objetivo-label]').textContent = opcion.dataset.objetivoEtiqueta;
      document.querySelector('[data-mision-objetivo-ayuda]').textContent = opcion.dataset.ayuda;
    };
    misionTipo.addEventListener('change', actualizarObjetivo);
    actualizarObjetivo();
  }

  /* ---------- Login: un solo envío y formulario vigente al volver del historial ---------- */
  const loginForm = document.querySelector('#form-login');
  if (loginForm) {
    let enviandoLogin = false;
    loginForm.addEventListener('submit', (event) => {
      if (enviandoLogin) { event.preventDefault(); return; }
      enviandoLogin = true;
      const boton = loginForm.querySelector('button[type="submit"]');
      if (boton) { boton.disabled = true; boton.textContent = 'Ingresando…'; }
    });
    window.addEventListener('pageshow', (event) => {
      if (event.persisted) window.location.reload();
    });
  }

  /* ---------- Navegación lateral (mobile) ---------- */
  const sidebar = document.querySelector('.sidebar');
  const scrim = document.querySelector('.overlay-scrim');
  const menuToggle = document.querySelector('.menu-toggle');

  function openSidebar() {
    if (!sidebar) return;
    sidebar.classList.add('is-open');
    scrim.classList.add('is-visible');
    menuToggle.setAttribute('aria-expanded', 'true');
  }
  function closeSidebar() {
    if (!sidebar) return;
    sidebar.classList.remove('is-open');
    scrim.classList.remove('is-visible');
    menuToggle.setAttribute('aria-expanded', 'false');
  }
  if (menuToggle) {
    menuToggle.addEventListener('click', () => {
      sidebar.classList.contains('is-open') ? closeSidebar() : openSidebar();
    });
  }
  if (scrim) scrim.addEventListener('click', closeSidebar);

  /* El resultado del servidor se anuncia y queda visible hasta navegar. */
  const avisoResultado = document.querySelector('[data-aviso][role="alert"]')
    || document.querySelector('[data-aviso]');
  if (avisoResultado) avisoResultado.focus();

  /* ---------- Toasts ---------- */
  let toastRegion = document.querySelector('.toast-region');
  if (!toastRegion) {
    toastRegion = document.createElement('div');
    toastRegion.className = 'toast-region';
    toastRegion.setAttribute('aria-live', 'polite');
    toastRegion.setAttribute('role', 'status');
    document.body.appendChild(toastRegion);
  }
  const ICONS = {
    success: '<svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M20 6 9 17l-5-5"/></svg>',
    alert: '<svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="M12 8v5M12 16h.01"/></svg>',
    caution: '<svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M10.3 3.9 1.8 18a1.8 1.8 0 0 0 1.5 2.7h17.4a1.8 1.8 0 0 0 1.5-2.7L13.7 3.9a1.8 1.8 0 0 0-3.4 0Z"/><path d="M12 9v4M12 17h.01"/></svg>'
  };
  window.showToast = function (message, type) {
    type = type || 'success';
    const el = document.createElement('div');
    el.className = 'toast' + (type !== 'success' ? ' toast-' + type : '');
    el.innerHTML = (ICONS[type] || ICONS.success) + '<span>' + message + '</span>';
    toastRegion.appendChild(el);
    setTimeout(() => {
      el.style.transition = 'opacity .2s ease';
      el.style.opacity = '0';
      setTimeout(() => el.remove(), 220);
    }, 4200);
  };

  /* ---------- Modales genéricos (data-open-modal / data-close-modal) ---------- */
  document.querySelectorAll('[data-open-modal]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const modal = document.getElementById(btn.getAttribute('data-open-modal'));
      if (modal) {
        modal.classList.add('is-open');
        const focusable = modal.querySelector('input, textarea, select, button');
        if (focusable) focusable.focus();
      }
    });
  });
  document.querySelectorAll('[data-close-modal]').forEach((btn) => {
    btn.addEventListener('click', () => {
      btn.closest('.modal-overlay').classList.remove('is-open');
    });
  });
  document.querySelectorAll('.modal-overlay').forEach((overlay) => {
    overlay.addEventListener('click', (e) => {
      if (e.target === overlay) overlay.classList.remove('is-open');
    });
  });
  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') {
      document.querySelectorAll('.modal-overlay.is-open').forEach((m) => m.classList.remove('is-open'));
      closeSidebar();
    }
  });

  /* ---------- Tabs accesibles ---------- */
  document.querySelectorAll('[role="tablist"]').forEach((tablist) => {
    const tabs = Array.from(tablist.querySelectorAll('[role="tab"]'));
    function activate(tab) {
      tabs.forEach((t) => {
        t.setAttribute('aria-selected', 'false');
        t.tabIndex = -1;
        const panel = document.getElementById(t.getAttribute('aria-controls'));
        if (panel) panel.hidden = true;
      });
      tab.setAttribute('aria-selected', 'true');
      tab.tabIndex = 0;
      tab.focus();
      const activePanel = document.getElementById(tab.getAttribute('aria-controls'));
      if (activePanel) activePanel.hidden = false;
    }
    tabs.forEach((tab, i) => {
      tab.addEventListener('click', () => activate(tab));
      tab.addEventListener('keydown', (e) => {
        if (e.key === 'ArrowRight' || e.key === 'ArrowLeft') {
          e.preventDefault();
          const dir = e.key === 'ArrowRight' ? 1 : -1;
          activate(tabs[(i + dir + tabs.length) % tabs.length]);
        }
      });
    });
  });

  /* ---------- Simulación de carga async (skeleton -> contenido) ---------- */
  window.simulateLoad = function (skeletonSelector, contentSelector, delay) {
    const skel = document.querySelector(skeletonSelector);
    const content = document.querySelector(contentSelector);
    if (!skel || !content) return;
    content.hidden = true;
    setTimeout(() => {
      skel.hidden = true;
      content.hidden = false;
    }, delay || 900);
  };

  /* ---------- Confirmación de eliminación ---------- */
  document.querySelectorAll('[data-confirm-delete]').forEach((btn) => {
    btn.addEventListener('click', (e) => {
      const form = btn.closest('form');
      if (form) {
        if (!confirm('¿Eliminar "' + btn.getAttribute('data-confirm-delete') + '"? Esta acción no se puede deshacer.')) {
          e.preventDefault();
        }
        return;
      }
      const row = btn.closest('tr, .necesidad-card');
      const label = btn.getAttribute('data-confirm-delete');
      if (row && confirm('¿Eliminar "' + label + '"? Esta acción no se puede deshacer.')) {
        row.style.transition = 'opacity .2s ease';
        row.style.opacity = '0';
        setTimeout(() => {
          row.remove();
          window.showToast(row.classList.contains('necesidad-card')
            ? 'Necesidad eliminada correctamente.'
            : label + ' eliminado correctamente.');
        }, 200);
      }
    });
  });

  /* ---------- Vista previa: las fotos siguen siendo archivos del formulario ---------- */
  document.addEventListener('change', (event) => {
    const input = event.target;
    if (!input.matches('input[data-fotos-preview]')) return;
    const grid = input.closest('.field').querySelector('[data-preview-fotos]');
    if (!grid) return;
    grid.querySelectorAll('img').forEach((img) => URL.revokeObjectURL(img.src));
    grid.replaceChildren();
    const files = Array.from(input.files || []);
    if (files.length > (input.multiple ? 4 : 1) || files.some((f) => f.size > 8 * 1024 * 1024 || !['image/jpeg', 'image/png'].includes(f.type))) {
      window.showToast('Usá hasta ' + (input.multiple ? '4 fotos' : '1 foto') + ' JPEG o PNG, de hasta 8 MB cada una.', 'caution');
      input.value = ''; return;
    }
    files.forEach((file, index) => {
      const box = document.createElement('div');
      const img = document.createElement('img'); img.src = URL.createObjectURL(file); img.alt = 'Vista previa de la foto ' + (index + 1);
      const remove = document.createElement('button'); remove.type = 'button'; remove.className = 'btn btn-secondary btn-sm'; remove.textContent = 'Quitar foto';
      remove.addEventListener('click', () => {
        const transfer = new DataTransfer(); files.forEach((f, i) => { if (i !== index) transfer.items.add(f); });
        input.files = transfer.files; input.dispatchEvent(new Event('change', { bubbles: true }));
      });
      box.append(img, remove); grid.appendChild(box);
    });
  });

  /* ---------- Generar rutas del día (simulación de proceso asincrónico) ---------- */


  /* ---------- Iniciar ruta (vista chofer) ---------- */
  const startRouteBtn = document.querySelector('#btn-iniciar-ruta');
  if (startRouteBtn) {
    startRouteBtn.addEventListener('click', () => {
      startRouteBtn.disabled = true;
      startRouteBtn.innerHTML = '<span class="spinner" aria-hidden="true"></span> Iniciando…';
      setTimeout(() => {
        const stops = document.querySelectorAll('#ruta-stops .stop');
        if (stops.length) stops[0].classList.add('is-current');
        // Según el diagrama de estados del TP, al iniciar la ruta TODAS las entregas
        // asignadas pasan a "En traslado" simultáneamente (no una por una).
        stops.forEach((s) => {
          const chip = s.querySelector('.stop-body .chip');
          if (chip) { chip.textContent = 'En traslado'; chip.className = 'chip chip-cargo'; }
        });
        document.querySelectorAll('[data-status-flag]').forEach((el) => { el.textContent = 'En traslado'; });
        const flagHolder = document.querySelector('#ruta-estado-flag') || startRouteBtn.parentNode;
        startRouteBtn.replaceWith(Object.assign(document.createElement('div'), {
          className: 'chip chip-cargo', innerHTML: '<span>Ruta en traslado desde las 09:14</span>'
        }));
        window.showToast('Ruta iniciada. Se notificó a entidades y donantes con el enlace de seguimiento.');
      }, 1100);
    });
  }

  /* ---------- Guiar el flujo del chofer: solo la parada actual tiene acciones habilitadas ---------- */
  const stopsContainer = document.querySelector('#ruta-stops');
  function setStopButtonsEnabled(stop, enabled) {
    if (!stop) return;
    stop.querySelectorAll('[data-mark-delivered], [data-mark-failed]').forEach((b) => { b.disabled = !enabled; });
  }
  function activateNextStop(stop) {
    const next = stop.nextElementSibling;
    if (next && next.classList.contains('stop')) {
      next.classList.add('is-current');
      setStopButtonsEnabled(next, true);
    }
  }
  if (stopsContainer) {
    stopsContainer.querySelectorAll('.stop').forEach((s) => setStopButtonsEnabled(s, false));
  }
  if (startRouteBtn) {
    const firstStop = document.querySelector('#ruta-stops .stop');
    startRouteBtn.addEventListener('click', () => setTimeout(() => setStopButtonsEnabled(firstStop, true), 1100));
  }

  /* ---------- Marcar entrega / entrega fallida (vista chofer) ---------- */
  document.querySelectorAll('[data-mark-delivered]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const stop = btn.closest('.stop');
      stop.classList.remove('is-current');
      stop.classList.add('is-done');
      const chip = stop.querySelector('.stop-body .chip');
      if (chip) { chip.textContent = 'Entregada'; chip.className = 'chip chip-neutral'; }
      setStopButtonsEnabled(stop, false);
      activateNextStop(stop);
      window.showToast('Entrega confirmada. Se notificó a la entidad y a la persona donante.');
    });
  });
  document.querySelectorAll('[data-mark-failed]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const modal = document.getElementById('modal-justificacion');
      if (modal) {
        modal.dataset.targetStop = '';
        const stop = btn.closest('.stop');
        modal.dataset.targetStopId = stop ? stop.getAttribute('data-stop-id') : '';
        modal.classList.add('is-open');
      }
    });
  });
  const justForm = document.querySelector('#form-justificacion');
  if (justForm) {
    justForm.addEventListener('submit', (e) => {
      e.preventDefault();
      const modal = document.getElementById('modal-justificacion');
      const stopId = modal ? modal.dataset.targetStopId : null;
      const stop = stopId ? document.querySelector('[data-stop-id="' + stopId + '"]') : null;
      if (stop) {
        stop.classList.remove('is-current');
        stop.classList.add('is-failed');
        const chip = stop.querySelector('.stop-body .chip');
        if (chip) { chip.textContent = 'Entrega fallida'; chip.className = 'chip chip-alert'; }
        setStopButtonsEnabled(stop, false);
        activateNextStop(stop);
      }
      modal.classList.remove('is-open');
      window.showToast('Entrega marcada como fallida. Vuelve al depósito con la justificación registrada.', 'alert');
      justForm.reset();
    });
  }

  /* ---------- Formulario de camión (alta/edición) ---------- */

  /* ---------- Registrar donante (admin): alternar Persona Física / Jurídica ---------- */
  const regTipoFisica = document.querySelector('#reg-tipo-fisica');
  const regTipoJuridica = document.querySelector('#reg-tipo-juridica');
  const camposFisica = document.querySelector('#campos-fisica');
  const camposJuridica = document.querySelector('#campos-juridica');
  // Los campos de una sección oculta no se validan ni se envían: un "required" oculto bloquea el submit
  // sin avisar, y además llegarían al controller datos de la sección que el usuario no eligió.
  function sincronizarCamposOcultos(...contenedores) {
    contenedores.filter(Boolean).forEach((contenedor) => {
      contenedor.querySelectorAll('input, select, textarea').forEach((campo) => {
        campo.disabled = campo.closest('[hidden]') !== null;
      });
    });
  }
  function actualizarTipoPersona() {
    if (!regTipoFisica || !camposFisica || !camposJuridica) return;
    const esFisica = regTipoFisica.checked;
    camposFisica.hidden = !esFisica;
    camposJuridica.hidden = esFisica;
    sincronizarCamposOcultos(camposFisica, camposJuridica);
  }
  if (regTipoFisica && regTipoJuridica) {
    regTipoFisica.addEventListener('change', actualizarTipoPersona);
    regTipoJuridica.addEventListener('change', actualizarTipoPersona);
    actualizarTipoPersona();
  }

  /* ---------- Registrar donación: agregar/quitar bienes dinámicamente ---------- */
  let bienCounter = 1;
  const bienesContainer = document.querySelector('#bienes-container');
  const btnAgregarBien = document.querySelector('#btn-agregar-bien');
  function actualizarRequisitosBien(linea) {
    const opcion = linea.querySelector('[name="subCategoriaId"]')?.selectedOptions[0];
    for (const [campo, atributo, indicador] of [
      ['vencimiento', 'requiereVencimiento', '[data-requisito-vencimiento]'],
      ['estado', 'requiereEstado', '[data-requisito-estado]']
    ]) {
      const obligatorio = opcion?.dataset[atributo] === 'true';
      const input = linea.querySelector(`[name="${campo}"]`);
      if (input) input.required = obligatorio;
      const etiqueta = linea.querySelector(indicador);
      if (etiqueta) etiqueta.textContent = obligatorio ? '(obligatorio para esta categoría)' : '(opcional para esta categoría)';
    }
  }
  if (bienesContainer) {
    bienesContainer.querySelectorAll('.line-item').forEach(actualizarRequisitosBien);
    bienesContainer.addEventListener('change', (e) => {
      if (e.target.matches('[name="subCategoriaId"]')) actualizarRequisitosBien(e.target.closest('.line-item'));
    });
  }
  if (btnAgregarBien && bienesContainer) {
    btnAgregarBien.addEventListener('click', () => {
      bienCounter += 1;
      const original = bienesContainer.querySelector('.line-item');
      const clone = original.cloneNode(true);
      clone.querySelectorAll('input, select, textarea').forEach((el) => {
        if (el.type === 'checkbox' || el.type === 'radio') { el.checked = false; }
        else if (el.tagName === 'SELECT') { el.selectedIndex = 0; }
        else { el.value = ''; }
        if (el.id) el.id = el.id + '-' + bienCounter;
      });
      clone.querySelectorAll('label[for]').forEach((lab) => {
        lab.setAttribute('for', lab.getAttribute('for') + '-' + bienCounter);
      });
      const heading = clone.querySelector('.line-item-title');
      if (heading) heading.textContent = 'Bien #' + bienCounter;
      clone.querySelectorAll('[data-preview-fotos]').forEach((grid) => grid.replaceChildren());
      bienesContainer.appendChild(clone);
      actualizarRequisitosBien(clone);
    });
    bienesContainer.addEventListener('click', (e) => {
      const btn = e.target.closest('.remove-line');
      if (btn && bienesContainer.querySelectorAll('.line-item').length > 1) {
        btn.closest('.line-item').remove();
      } else if (btn) {
        window.showToast('La donación necesita al menos un bien.', 'caution');
      }
    });
  }

  /* ---------- Cambiar estado de un camión desde la tabla (reemplaza onchange inline) ---------- */
  document.querySelectorAll('[data-truck-status-select]').forEach((select) => {
    select.addEventListener('change', () => {
      const label = select.dataset.truckStatusSelect;
      const row = select.closest('[data-filter-item]');
      if (row) row.dataset.estado = select.value;
      window.showToast('Estado de ' + label + ' actualizado a ' + select.value);
    });
  });

  /* ---------- Reprogramar una entrega fallida (reemplaza onclick inline) ---------- */
  document.querySelectorAll('[data-reprogramar-entrega]').forEach((btn) => {
    btn.addEventListener('click', () => {
      window.showToast('La donación volvió al depósito y quedó disponible para una nueva ruta.', 'caution');
    });
  });

  /* ---------- Ir a una pestaña por id (reemplaza onclick inline) ---------- */
  document.querySelectorAll('[data-goto-tab]').forEach((btn) => {
    btn.addEventListener('click', (e) => {
      const tab = document.getElementById(btn.dataset.gotoTab);
      if (tab) { e.preventDefault(); tab.click(); }
    });
  });

  /* ---------- Selects que recargan la página al cambiar (data-autosubmit en el select, dentro de un form GET) ---------- */
  document.querySelectorAll('select[data-autosubmit]').forEach((select) => {
    select.addEventListener('change', () => {
      if (select.form) select.form.submit();
    });
  });

  /* ---------- Abrir una pestaña según el hash de la URL (ej: /admin/rutas#panel-manana) ---------- */
  if (window.location.hash) {
    const tabDelHash = document.querySelector('[role="tab"][aria-controls="' + CSS.escape(window.location.hash.slice(1)) + '"]');
    if (tabDelHash) tabDelHash.click();
  }

  /* ---------- Confirmación de recepción: alternar entre "sí" y "no" la recibí (por tarjeta de entrega) ---------- */
  function mostrarPanelRecepcion(btn, clase) {
    const tarjeta = btn.closest('[data-recepcion-scope]') || document;
    tarjeta.querySelectorAll('.recepcion-panel').forEach((p) => p.hidden = true);
    const panel = tarjeta.querySelector(clase);
    if (panel) panel.hidden = false;
  }
  document.querySelectorAll('[data-recepcion-si]').forEach((btn) => {
    btn.addEventListener('click', () => mostrarPanelRecepcion(btn, '.recepcion-si'));
  });
  document.querySelectorAll('[data-recepcion-no]').forEach((btn) => {
    btn.addEventListener('click', () => mostrarPanelRecepcion(btn, '.recepcion-no'));
  });


})();

/* ---------- Aplicar valores de datos a barras de progreso y gráficos ----------
   El HTML solo declara el dato (data-progress-value / data-bar-value); el cálculo
   de la representación visual (ancho/alto en %) es comportamiento y vive acá. */
(function applyDataDrivenBars() {
  document.querySelectorAll('[data-progress-value]').forEach((el) => {
    const value = Math.max(0, Math.min(100, Number(el.dataset.progressValue) || 0));
    el.style.width = value + '%';
    el.setAttribute('role', 'progressbar');
    el.setAttribute('aria-valuenow', String(value));
    el.setAttribute('aria-valuemin', '0');
    el.setAttribute('aria-valuemax', '100');
  });
  document.querySelectorAll('[data-bar-value]').forEach((el) => {
    const value = Math.max(0, Math.min(100, Number(el.dataset.barValue) || 0));
    el.style.height = value + '%';
  });
})();

/* ---------- Menú de usuario (desplegable del avatar) ---------- */
(function initUserMenu() {
  const trigger = document.querySelector('#user-menu-trigger');
  const panel = document.querySelector('#user-menu-panel');
  if (!trigger || !panel) return;

  function closePanel() {
    panel.hidden = true;
    trigger.setAttribute('aria-expanded', 'false');
  }
  function openPanel() {
    panel.hidden = false;
    trigger.setAttribute('aria-expanded', 'true');
    const firstItem = panel.querySelector('.user-menu-item:not(:disabled), a');
    if (firstItem) firstItem.focus();
  }

  trigger.addEventListener('click', (e) => {
    e.stopPropagation();
    panel.hidden ? openPanel() : closePanel();
  });
  document.addEventListener('click', (e) => {
    if (!panel.hidden && !panel.contains(e.target) && e.target !== trigger) closePanel();
  });
  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape' && !panel.hidden) { closePanel(); trigger.focus(); }
  });

  /* Editar foto de perfil (mínimo: solo la imagen) */
  const editPhotoBtn = document.querySelector('#user-menu-edit-photo');
  const photoInput = document.querySelector('#user-menu-photo-input');
  if (editPhotoBtn && photoInput) {
    editPhotoBtn.addEventListener('click', () => photoInput.click());
    photoInput.addEventListener('change', () => {
      const file = photoInput.files && photoInput.files[0];
      if (!file) return;
      if (file.size > 8 * 1024 * 1024) { window.showToast('La foto puede ocupar hasta 8 MB.', 'caution'); photoInput.value = ''; return; }
      photoInput.form.requestSubmit();
    });
  }
  /* Cerrar sesión: es un <form method="post" action="/logout">; el submit lo resuelve el navegador. */
})();

/* ---------- Filtros de listas y tablas (genérico, dirigido por atributos data-*) ----------
   Un control de filtro se marca con data-filter="clave". Una fila/tarjeta filtrable se marca
   con data-search-text (para el filtro de texto libre) y/o data-<clave> con el valor exacto
   que debe coincidir con la opción elegida. "Todos/as ..." en un <select> significa "sin filtro". */
(function initListFilters() {
  const controls = document.querySelectorAll('[data-filter]');
  if (!controls.length) return;

  const groups = new Map(); // contenedor -> [controles]
  controls.forEach((ctrl) => {
    const container = ctrl.closest('[data-filter-scope]') || document;
    if (!groups.has(container)) groups.set(container, []);
    groups.get(container).push(ctrl);
  });

  function applyFilters(container, ctrls) {
    const items = container.querySelectorAll('[data-filter-item]');
    const active = ctrls.filter(c => c.type !== 'checkbox').map((c) => ({
      key: c.dataset.filter,
      value: c.value.trim().toLowerCase(),
      isSearch: c.dataset.filter === 'search',
      isAll: c.tagName === 'SELECT' && /^tod[oa]s?\b/i.test(c.options[c.selectedIndex].text)
    }));
    const multiple = new Map();
    ctrls.filter(c => c.type === 'checkbox' && c.checked).forEach(c => {
      const key = c.dataset.filter;
      if (!multiple.has(key)) multiple.set(key, []);
      multiple.get(key).push(c.value.trim().toLowerCase());
    });

    let visibleCount = 0;
    items.forEach((item) => {
      let visible = true;
      active.forEach((f) => {
        if (!visible) return;
        if (f.isSearch) {
          const haystack = (item.dataset.searchText || '').toLowerCase();
          if (f.value && !haystack.includes(f.value)) visible = false;
        } else if (!f.isAll && f.value) {
          const itemValue = (item.dataset[toCamel(f.key)] || '').toLowerCase();
          if (itemValue !== f.value) visible = false;
        }
      });
      multiple.forEach((values, key) => {
        if (!values.includes((item.dataset[toCamel(key)] || '').toLowerCase())) visible = false;
      });
      item.hidden = !visible;
      if (visible) visibleCount += 1;
    });

    const emptyState = container.querySelector('[data-filter-empty]');
    if (emptyState) emptyState.hidden = visibleCount !== 0;
  }

  function toCamel(key) {
    return key.replace(/-([a-z])/g, (_, c) => c.toUpperCase());
  }

  groups.forEach((ctrls, container) => {
    ctrls.forEach((ctrl) => {
      const evt = ctrl.tagName === 'SELECT' || ctrl.type === 'checkbox' ? 'change' : 'input';
      ctrl.addEventListener(evt, () => applyFilters(container, ctrls));
    });
    applyFilters(container, ctrls);
  });
})();
