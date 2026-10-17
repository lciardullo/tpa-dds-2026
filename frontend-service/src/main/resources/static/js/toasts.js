/* Avisos compartidos: mensajes del servidor y operaciones iniciadas desde JavaScript. */
(function () {
  'use strict';

  const tipos = {
    success: { title: 'Operación realizada correctamente', icon: '✓' },
    error: { title: 'No se pudo completar la operación', icon: '!' },
    warning: { title: 'Atención', icon: '!' },
    info: { title: 'Información', icon: 'i' }
  };
  let contenedor;

  function region() {
    if (!contenedor) {
      contenedor = document.createElement('div');
      contenedor.className = 'toast-region';
      contenedor.setAttribute('aria-label', 'Avisos de la plataforma');
      document.body.append(contenedor);
    }
    return contenedor;
  }

  window.showToast = function (message, type = 'success', options = {}) {
    if (!message || !String(message).trim()) return;
    const tipo = ({ caution: 'warning', alert: 'error' })[type] || type;
    const config = tipos[tipo] || tipos.info;
    const aviso = document.createElement('div');
    aviso.className = 'toast toast-' + (tipos[tipo] ? tipo : 'info');
    aviso.setAttribute('role', tipo === 'error' ? 'alert' : 'status');
    aviso.setAttribute('aria-atomic', 'true');

    const icono = document.createElement('span');
    icono.className = 'toast-icon';
    icono.setAttribute('aria-hidden', 'true');
    icono.textContent = config.icon;
    const cuerpo = document.createElement('div');
    cuerpo.className = 'toast-content';
    const titulo = document.createElement('p');
    titulo.className = 'toast-title';
    titulo.textContent = options.title || config.title;
    const detalle = document.createElement('p');
    detalle.className = 'toast-message';
    detalle.textContent = String(message).trim();
    cuerpo.append(titulo, detalle);
    const cerrar = document.createElement('button');
    cerrar.className = 'toast-close';
    cerrar.type = 'button';
    cerrar.setAttribute('aria-label', 'Cerrar aviso');
    cerrar.textContent = '×';
    aviso.append(icono, cuerpo, cerrar);
    region().append(aviso);

    let timer;
    const quitar = () => { window.clearTimeout(timer); aviso.remove(); };
    cerrar.addEventListener('click', quitar);
    // Los errores permanecen visibles hasta cerrarlos; los demás avisos duran 8 segundos.
    const duration = options.duration ?? (tipo === 'error' ? 0 : 8000);
    const pausar = () => window.clearTimeout(timer);
    const continuar = () => { pausar(); if (duration > 0) timer = window.setTimeout(quitar, duration); };
    aviso.addEventListener('mouseenter', pausar);
    aviso.addEventListener('mouseleave', continuar);
    aviso.addEventListener('focusin', pausar);
    aviso.addEventListener('focusout', continuar);
    continuar();
    return aviso;
  };

  function mostrarMensajes() {
    document.querySelectorAll('[data-toast]').forEach(origen => {
      if (origen.dataset.toastShown) return;
      const titulo = origen.querySelector('.aviso-titulo');
      const detalle = origen.querySelector('.aviso-detalle');
      const ayuda = origen.querySelector('.aviso-ayuda');
      const mensaje = [detalle ? detalle.textContent : origen.textContent, ayuda?.textContent]
        .filter(Boolean).map(texto => texto.trim()).join(' ');
      const aviso = window.showToast(mensaje, origen.dataset.toast, { title: titulo?.textContent.trim() });
      if (aviso) {
        origen.dataset.toastShown = 'true';
        origen.hidden = true;
        origen.classList.add('toast-source');
      }
    });
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', mostrarMensajes);
  else mostrarMensajes();
})();
