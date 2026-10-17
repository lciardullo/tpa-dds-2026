/* Mapa del donante y de la entidad: dibuja el camión que lleva su donación. Los pines vienen en #pines-data. */
(function () {
  var pines = [];
  try {
    pines = JSON.parse(document.getElementById('pines-data').textContent);
  } catch (e) { /* sin pines */ }

  var map = L.map('map', { scrollWheelZoom: false }).setView([-34.615, -58.400], 12);
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>', maxZoom: 18
  }).addTo(map);

  var camionIcon = L.divIcon({
    className: '',
    html: '<div class="map-pin map-pin-camion"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M2 8h11v9H2z"/><path d="M13 11h4l4 3v3h-8z"/></svg></div>',
    iconSize: [30, 30], iconAnchor: [15, 15], popupAnchor: [0, -14]
  });

  // Todo lo que viene del back se inserta como texto, nunca como HTML.
  function el(tag, className, text) {
    var node = document.createElement(tag);
    if (className) node.className = className;
    if (text !== undefined) node.textContent = text;
    return node;
  }

  var contenedor = document.getElementById('entregas-activas');
  var estado = document.getElementById('mapa-estado');
  var marcadores = new Map();
  var centrado = false;

  function popup(p) {
    var box = el('div', 'map-popup');
    box.appendChild(el('h4', null, p.patente));
    box.appendChild(el('p', null, 'En camino'));
    box.appendChild(el('p', 'mono text-mist', 'Actualizado ' + p.actualizacion));
    return box;
  }

  function dibujarPines(lista) {
    var visibles = new Set();
    lista.forEach(function (p) {
      if (!Number.isFinite(p.lat) || !Number.isFinite(p.lng)) return;
      var clave = p.patente;
      visibles.add(clave);
      if (marcadores.has(clave)) {
        marcadores.get(clave).setLatLng([p.lat, p.lng]).setPopupContent(popup(p));
      } else {
        marcadores.set(clave, L.marker([p.lat, p.lng], { icon: camionIcon }).addTo(map).bindPopup(popup(p)));
      }
    });
    marcadores.forEach(function (marker, clave) {
      if (!visibles.has(clave)) { map.removeLayer(marker); marcadores.delete(clave); }
    });
    // Respetar el zoom y el desplazamiento del usuario despues del primer encuadre.
    if (!centrado && marcadores.size) {
      var listaMarcadores = Array.from(marcadores.values());
      if (listaMarcadores.length === 1) map.setView(listaMarcadores[0].getLatLng(), 14);
      else map.fitBounds(L.featureGroup(listaMarcadores).getBounds().pad(0.3));
      centrado = true;
    }
  }

  function dibujarEntregas(activas) {
    var fragmento = document.createDocumentFragment();
    activas.forEach(function (a) {
      var card = el('div', 'card');
      card.appendChild(el('h3', null, 'Entrega en camino'));
      card.appendChild(el('p', 'mono', a.patente));
      card.appendChild(el('span', 'chip chip-cargo', 'En traslado'));
      card.appendChild(el('p', 'hint', a.detalle + ' → ' + a.entidad));
      card.appendChild(el('p', 'hint', 'Chofer: ' + a.chofer + ' · Última ubicación: ' + a.actualizacion));
      if (a.lat === null || a.lng === null) card.appendChild(el('p', 'hint', 'Esperando una ubicación GPS.'));
      if (contenedor.dataset.portal === 'beneficiaria') {
        var enlace = el('a', 'btn btn-primary btn-sm', 'Ir a confirmar recepción');
        enlace.href = contenedor.dataset.confirmarUrl;
        card.appendChild(enlace);
      }
      fragmento.appendChild(card);
    });
    if (!activas.length) {
      var vacio = el('div', 'card');
      vacio.appendChild(el('p', 'text-mist', 'No tenés entregas en tránsito en este momento.'));
      fragmento.appendChild(vacio);
    }
    contenedor.replaceChildren(fragmento);
  }

  dibujarPines(pines);
  var detenido = false;
  var temporizador;
  var solicitud;

  var avisoConexion = false;
  async function actualizar() {
    if (detenido) return;
    if (document.hidden) { temporizador = setTimeout(actualizar, 5000); return; }
    solicitud = new AbortController();
    var limite = setTimeout(function () { solicitud.abort(); }, 15000);
    try {
      var respuesta = await fetch(document.getElementById('map').dataset.ubicacionesUrl, {
        credentials: 'same-origin', cache: 'no-store', signal: solicitud.signal,
        headers: { Accept: 'application/json' }
      });
      if (respuesta.redirected || respuesta.status === 401 || respuesta.status === 403) {
        detenido = true;
        dibujarPines([]);
        contenedor.replaceChildren();
        estado.textContent = 'Tu sesión terminó o ya no tenés acceso. Volvé a iniciar sesión.';
        window.showToast?.(estado.textContent, 'error', { title: 'Sesión finalizada' });
        return;
      }
      if (!respuesta.ok) throw new Error('No se pudo consultar la ubicación');
      var activas = await respuesta.json();
      if (!Array.isArray(activas)) throw new Error('Respuesta inesperada');
      dibujarEntregas(activas);
      dibujarPines(activas);
      estado.textContent = 'Consulta actualizada. La hora de cada ubicación indica el último reporte GPS.';
      if (avisoConexion) { window.showToast?.('El seguimiento volvió a actualizarse.', 'success', { title: 'Conexión restablecida' }); avisoConexion = false; }
    } catch (error) {
      if (!detenido) estado.textContent = 'No se pudo actualizar. Se muestra la última información recibida; reintentando…';
      if (!detenido && !avisoConexion) { avisoConexion = true; window.showToast?.(estado.textContent, 'warning', { title: 'Seguimiento sin conexión' }); }
    } finally {
      clearTimeout(limite);
      if (!detenido) temporizador = setTimeout(actualizar, 5000);
    }
  }

  window.addEventListener('pagehide', function () {
    detenido = true;
    clearTimeout(temporizador);
    if (solicitud) solicitud.abort();
  });
  window.addEventListener('pageshow', function (event) {
    if (event.persisted) { detenido = false; actualizar(); }
  });
  actualizar();
})();
