/* DonaTrack — comportamientos compartidos del maquetado */
(function () {
  'use strict';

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

  /* ---------- Uploader de fotos (confirmación de recepción) ---------- */
  const uploader = document.querySelector('.uploader');
  const fileInput = document.querySelector('#foto-input');
  const uploadGrid = document.querySelector('.upload-grid');
  function addThumb(src) {
    if (!uploadGrid) return;
    const div = document.createElement('div');
    div.className = 'upload-thumb';
    div.innerHTML = '<img src="' + src + '" alt="Foto de la donación recibida"><button type="button" aria-label="Quitar foto"><svg class="icon u-icon-sm" viewBox="0 0 24 24"><path d="M18 6 6 18M6 6l12 12"/></svg></button>';
    div.querySelector('button').addEventListener('click', () => div.remove());
    uploadGrid.appendChild(div);
  }
  if (uploader && fileInput) {
    uploader.addEventListener('click', () => fileInput.click());
    uploader.addEventListener('keydown', (e) => { if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); fileInput.click(); } });
    ['dragenter', 'dragover'].forEach((evt) => uploader.addEventListener(evt, (e) => { e.preventDefault(); uploader.classList.add('is-drag'); }));
    ['dragleave', 'drop'].forEach((evt) => uploader.addEventListener(evt, (e) => { e.preventDefault(); uploader.classList.remove('is-drag'); }));
    uploader.addEventListener('drop', (e) => {
      const files = Array.from(e.dataTransfer.files || []);
      files.forEach((f) => { if (f.type.startsWith('image/')) addThumb(URL.createObjectURL(f)); });
    });
    fileInput.addEventListener('change', () => {
      Array.from(fileInput.files || []).forEach((f) => addThumb(URL.createObjectURL(f)));
    });
  }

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

  /* ---------- Importar CSV de donantes ---------- */
  const csvInput = document.querySelector('#csv-input');
  const csvUploader = document.querySelector('#csv-uploader');
  const csvFileChip = document.querySelector('#csv-file-chip');
  const btnProcesarCsv = document.querySelector('#btn-procesar-csv');
  if (csvUploader && csvInput) {
    csvUploader.addEventListener('click', () => csvInput.click());
    csvInput.addEventListener('change', () => {
      const file = csvInput.files && csvInput.files[0];
      if (file && csvFileChip) {
        csvFileChip.hidden = false;
        csvFileChip.querySelector('.file-name').textContent = file.name;
        if (btnProcesarCsv) btnProcesarCsv.disabled = false;
      }
    });
  }
  if (btnProcesarCsv) {
    btnProcesarCsv.addEventListener('click', () => {
      btnProcesarCsv.disabled = true;
      btnProcesarCsv.innerHTML = '<span class="spinner" aria-hidden="true"></span> Procesando 20.412 filas en lotes…';
      const skeleton = document.querySelector('#csv-resultado-skeleton');
      const resultado = document.querySelector('#csv-resultado');
      if (skeleton) skeleton.hidden = false;
      setTimeout(() => {
        if (skeleton) skeleton.hidden = true;
        if (resultado) resultado.hidden = false;
        window.showToast('Importación completa: 18.940 creados, 1.402 actualizados, 70 con errores.');
      }, 2200);
    });
  }

  /* ---------- Asignar entidad beneficiaria final (algoritmos de selección) ---------- */
  let filaAAsignar = null;
  document.querySelectorAll('[data-open-modal="modal-asignar"]').forEach((btn) => {
    btn.addEventListener('click', () => {
      filaAAsignar = btn.closest('[data-filter-item]');
      const contexto = document.querySelector('#asignar-contexto');
      if (contexto && btn.dataset.bien) {
        contexto.textContent = btn.dataset.bien + ' · donado por ' + btn.dataset.donante;
      }
      const confirmBtn = document.querySelector('#btn-confirmar-asignacion');
      if (confirmBtn) { confirmBtn.disabled = true; delete confirmBtn.dataset.entidad; }
      document.querySelectorAll('.candidate-row').forEach((r) => { r.style.outline = 'none'; });
    });
  });
  document.querySelectorAll('.candidate-row').forEach((row) => {
    row.addEventListener('click', () => {
      document.querySelectorAll('.candidate-row').forEach((r) => r.classList.remove('is-selected'));
      row.style.outline = '2.5px solid var(--cargo)';
      document.querySelectorAll('.candidate-row').forEach((r) => { if (r !== row) r.style.outline = 'none'; });
      const confirmBtn = document.querySelector('#btn-confirmar-asignacion');
      if (confirmBtn) {
        confirmBtn.disabled = false;
        confirmBtn.dataset.entidad = row.querySelector('.candidate-name').textContent;
      }
    });
  });
  const confirmAsignacionBtn = document.querySelector('#btn-confirmar-asignacion');
  if (confirmAsignacionBtn) {
    confirmAsignacionBtn.addEventListener('click', () => {
      const modal = document.querySelector('#modal-asignar');
      if (modal) modal.classList.remove('is-open');
      const entidad = confirmAsignacionBtn.dataset.entidad || 'la entidad seleccionada';
      if (filaAAsignar) {
        const cells = filaAAsignar.querySelectorAll('td');
        if (cells[5]) cells[5].textContent = entidad;
        const chip = filaAAsignar.querySelector('.chip');
        if (chip) { chip.textContent = 'Asignación realizada'; chip.className = 'chip chip-route'; }
        filaAAsignar.dataset.estado = 'Asignación realizada';
        const asignarBtn = filaAAsignar.querySelector('[data-open-modal="modal-asignar"]');
        if (asignarBtn) {
          asignarBtn.outerHTML = '<button class="btn btn-secondary btn-sm">Ver</button>';
        }
      }
      window.showToast('Donación asignada a ' + entidad + '.');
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

  /* ---------- Marcar donación como vencida ---------- */
  document.querySelectorAll('[data-marcar-vencida]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const row = btn.closest('tr');
      const chip = row.querySelector('.chip');
      if (chip) { chip.textContent = 'Vencida'; chip.className = 'chip chip-alert'; }
      if (row.dataset.estado !== undefined) row.dataset.estado = 'Vencida';
      window.showToast('La donación se marcó como vencida.', 'caution');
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

  /* ---------- Confirmación de contraseña en registro ---------- */
  const registroForm = document.querySelector('#form-registro');
  if (registroForm) {
    const rolDonante = document.querySelector('#reg-rol-donante');
    const rolBeneficiaria = document.querySelector('#reg-rol-beneficiaria');
    const opcionJuridica = registroForm.querySelector('label[for="reg-tipo-juridica"]');
    const selectorTipoPersona = registroForm.querySelector('#selector-tipo-persona');
    const tituloDatosRegistro = registroForm.querySelector('#titulo-datos-registro');
    const seccionDonante = registroForm.querySelector('#seccion-donante');
    const seccionBeneficiaria = registroForm.querySelector('#seccion-beneficiaria');

    function actualizarRegistro() {
      const esBeneficiaria = rolBeneficiaria.checked;
      seccionDonante.hidden = esBeneficiaria;
      seccionBeneficiaria.hidden = !esBeneficiaria;
      selectorTipoPersona.hidden = esBeneficiaria;
      tituloDatosRegistro.textContent = esBeneficiaria
        ? 'Registrar representante'
        : 'Datos de la persona donante';
      regTipoJuridica.hidden = esBeneficiaria;
      regTipoJuridica.disabled = esBeneficiaria;
      opcionJuridica.hidden = esBeneficiaria;
      if (esBeneficiaria) regTipoFisica.checked = true;
      actualizarTipoPersona();
      sincronizarCamposOcultos(seccionDonante, seccionBeneficiaria);
    }

    [rolDonante, rolBeneficiaria, regTipoFisica, regTipoJuridica].forEach((opcion) => {
      opcion.addEventListener('change', actualizarRegistro);
    });
    actualizarRegistro();

    const password = registroForm.querySelector('#password-registro');
    const confirmacion = registroForm.querySelector('#password-confirmacion');
    const error = registroForm.querySelector('#password-confirmacion-error');

    function validarConfirmacion() {
      const mensaje = confirmacion.value && password.value !== confirmacion.value
        ? 'Las contraseñas no coinciden.'
        : '';
      confirmacion.setCustomValidity(mensaje);
      confirmacion.setAttribute('aria-invalid', mensaje ? 'true' : 'false');
      error.textContent = mensaje;
    }

    [password, confirmacion].forEach((campo) => {
      campo.addEventListener('input', validarConfirmacion);
      campo.addEventListener('change', validarConfirmacion);
    });
    registroForm.addEventListener('submit', (e) => {
      validarConfirmacion();
      if (!registroForm.reportValidity()) e.preventDefault();
    });
    registroForm.addEventListener('reset', () => {
      confirmacion.setCustomValidity('');
      confirmacion.removeAttribute('aria-invalid');
      error.textContent = '';
    });
    validarConfirmacion();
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
    const firstItem = panel.querySelector('.user-menu-item, a');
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
      const url = URL.createObjectURL(file);
      document.querySelectorAll('.user-menu-photo, .avatar-trigger').forEach((el) => {
        el.innerHTML = '';
        const img = document.createElement('img');
        img.src = url;
        img.alt = el.classList.contains('avatar-trigger')
          ? 'Foto de perfil'
          : 'Foto de perfil ampliada';
        el.appendChild(img);
      });
      window.showToast('Foto de perfil actualizada.');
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
    const active = ctrls.map((c) => ({
      key: c.dataset.filter,
      value: c.value.trim().toLowerCase(),
      isSearch: c.dataset.filter === 'search',
      isAll: c.tagName === 'SELECT' && /^todo/i.test(c.options[c.selectedIndex].text)
    }));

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
      const evt = ctrl.tagName === 'SELECT' ? 'change' : 'input';
      ctrl.addEventListener(evt, () => applyFilters(container, ctrls));
    });
    applyFilters(container, ctrls);
  });
})();
