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
    btn.addEventListener('click', () => {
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
  const genBtn = document.querySelector('#btn-generar-rutas');
  if (genBtn) {
    genBtn.addEventListener('click', () => {
      const originalHtml = genBtn.innerHTML;
      genBtn.disabled = true;
      genBtn.innerHTML = '<span class="spinner" aria-hidden="true"></span> Enviando donaciones al planificador…';
      const pending = document.querySelector('#rutas-pendientes');
      const generated = document.querySelector('#rutas-generadas');
      setTimeout(() => {
        genBtn.innerHTML = originalHtml;
        genBtn.disabled = false;
        if (pending) pending.hidden = true;
        if (generated) generated.hidden = false;
        window.showToast('4 rutas generadas para mañana. 2 donaciones quedaron sin asignar.', 'caution');
      }, 1600);
    });
  }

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
  const camionForm = document.querySelector('#form-camion');
  if (camionForm) {
    camionForm.addEventListener('submit', (e) => {
      e.preventDefault();
      const modal = document.getElementById('modal-camion');
      if (modal) modal.classList.remove('is-open');
      window.showToast('Camión guardado correctamente.');
      camionForm.reset();
    });
  }

  /* ---------- Login demo ---------- */
  const loginForm = document.querySelector('#form-login');
  if (loginForm) {
    loginForm.addEventListener('submit', (e) => {
      e.preventDefault();
      const btn = loginForm.querySelector('button[type="submit"]');
      const original = btn.innerHTML;
      btn.disabled = true;
      btn.innerHTML = '<span class="spinner" aria-hidden="true"></span> Verificando credenciales…';
      setTimeout(() => {
        // Nota: en un sistema real, el rol (donante vs. entidad beneficiaria) lo
        // determina la cuenta autenticada en el backend, no una elección en la UI.
        // Este maquetado no tiene backend, así que redirige a un panel por defecto.
        window.location.href = 'donante-dashboard.html';
      }, 900);
    });
  }

  /* ---------- Registro: mostrar sección según rol y, si es donante, según tipo de persona ---------- */
  const regRolDonante = document.querySelector('#reg-rol-donante');
  const regRolBeneficiaria = document.querySelector('#reg-rol-beneficiaria');
  const seccionDonante = document.querySelector('#seccion-donante');
  const seccionBeneficiaria = document.querySelector('#seccion-beneficiaria');
  function actualizarRolRegistro() {
    if (!regRolDonante || !seccionDonante || !seccionBeneficiaria) return;
    const esDonante = regRolDonante.checked;
    seccionDonante.hidden = !esDonante;
    seccionBeneficiaria.hidden = esDonante;
  }
  if (regRolDonante && regRolBeneficiaria) {
    regRolDonante.addEventListener('change', actualizarRolRegistro);
    regRolBeneficiaria.addEventListener('change', actualizarRolRegistro);
    actualizarRolRegistro();
  }
  const regTipoFisica = document.querySelector('#reg-tipo-fisica');
  const regTipoJuridica = document.querySelector('#reg-tipo-juridica');
  const camposFisica = document.querySelector('#campos-fisica');
  const camposJuridica = document.querySelector('#campos-juridica');
  function actualizarTipoPersona() {
    if (!regTipoFisica || !camposFisica || !camposJuridica) return;
    const esFisica = regTipoFisica.checked;
    camposFisica.hidden = !esFisica;
    camposJuridica.hidden = esFisica;
  }
  if (regTipoFisica && regTipoJuridica) {
    regTipoFisica.addEventListener('change', actualizarTipoPersona);
    regTipoJuridica.addEventListener('change', actualizarTipoPersona);
    actualizarTipoPersona();
  }
  const registroForm = document.querySelector('#form-registro');
  if (registroForm) {
    registroForm.addEventListener('submit', (e) => {
      e.preventDefault();
      const btn = registroForm.querySelector('button[type="submit"]');
      const original = btn.innerHTML;
      btn.disabled = true;
      btn.innerHTML = '<span class="spinner" aria-hidden="true"></span> Creando tu cuenta…';
      setTimeout(() => {
        window.location.href = 'index.html';
      }, 1000);
    });
  }

  /* ---------- Confirmación de recepción: alternar entre "sí" y "no" la recibí ---------- */
  document.querySelectorAll('[data-recepcion-si]').forEach((btn) => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.recepcion-panel').forEach((p) => p.hidden = true);
      const panel = document.querySelector('#form-confirmacion');
      if (panel) panel.hidden = false;
    });
  });
  document.querySelectorAll('[data-recepcion-no]').forEach((btn) => {
    btn.addEventListener('click', () => {
      document.querySelectorAll('.recepcion-panel').forEach((p) => p.hidden = true);
      const panel = document.querySelector('#form-no-recibida');
      if (panel) panel.hidden = false;
    });
  });
  const noRecibidaForm = document.querySelector('#form-no-recibida');
  if (noRecibidaForm) {
    noRecibidaForm.addEventListener('submit', (e) => {
      e.preventDefault();
      window.showToast('Reportaste que no recibiste la donación. El caso quedó en revisión por administración.', 'alert');
      noRecibidaForm.reset();
    });
  }

  /* ---------- Registrar necesidad material ---------- */
  const necesidadForm = document.querySelector('#form-necesidad');
  if (necesidadForm) {
    necesidadForm.addEventListener('submit', (e) => {
      e.preventDefault();
      const modal = document.getElementById('modal-necesidad');
      if (modal) modal.classList.remove('is-open');
      window.showToast('Necesidad registrada correctamente.');
      necesidadForm.reset();
    });
  }

  /* ---------- Marcar notificaciones como leídas ---------- */
  document.querySelectorAll('.notif-item.is-unread').forEach((item) => {
    item.addEventListener('click', () => item.classList.remove('is-unread'), { once: true });
  });
  const marcarTodasBtn = document.querySelector('#btn-marcar-leidas');
  if (marcarTodasBtn) {
    marcarTodasBtn.addEventListener('click', () => {
      document.querySelectorAll('.notif-item.is-unread').forEach((i) => i.classList.remove('is-unread'));
      window.showToast('Todas las notificaciones se marcaron como leídas.');
    });
  }

  /* ---------- Confirmar recepción ---------- */
  const confirmForm = document.querySelector('#form-confirmacion');
  if (confirmForm) {
    confirmForm.addEventListener('submit', (e) => {
      e.preventDefault();
      window.showToast('Recepción confirmada. Gracias por registrar la entrega.');
    });
  }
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

  /* Cerrar sesión */
  const logoutBtn = document.querySelector('#user-menu-logout');
  if (logoutBtn) {
    logoutBtn.addEventListener('click', () => {
      window.location.href = logoutBtn.dataset.href || '../Landing/index.html';
    });
  }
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
