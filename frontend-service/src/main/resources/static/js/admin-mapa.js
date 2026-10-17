/* Mapa en vivo (admin). Los datos los arma AdminMapaService y se embeben en #mapa-data. */
(function () {
  var datos = { deposito: null, camiones: [], entregas: [] };
  try {
    datos = JSON.parse(document.getElementById('mapa-data').textContent);
  } catch (e) { /* mapa vacío */ }

  var map = L.map('map', { scrollWheelZoom: false }).setView([-34.640, -58.520], 11);
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>',
    maxZoom: 18
  }).addTo(map);

  function pin(bgClass, svgPath) {
    return L.divIcon({
      className: '',
      html: '<div class="map-pin ' + bgClass + '"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">' + svgPath + '</svg></div>',
      iconSize: [30, 30],
      iconAnchor: [15, 15],
      popupAnchor: [0, -14]
    });
  }
  var depositoIcon = pin('map-pin-deposito', '<path d="M3 21h18M5 21V9l7-5 7 5v12M9 21v-6h6v6"/>');
  var camionIcon = pin('map-pin-camion', '<path d="M2 8h11v9H2z"/><path d="M13 11h4l4 3v3h-8z"/>');
  var entregaIcon = pin('map-pin-entregada', '<path d="M20 6 9 17l-5-5"/>');

  // Todo lo que viene del back se inserta como texto, nunca como HTML.
  function el(tag, className, text) {
    var node = document.createElement(tag);
    if (className) node.className = className;
    if (text !== undefined) node.textContent = text;
    return node;
  }

  function popup(titulo, lineas, chip) {
    var box = el('div', 'map-popup');
    box.appendChild(el('h4', null, titulo));
    lineas.forEach(function (linea) { box.appendChild(el('p', null, linea)); });
    if (chip) box.appendChild(el('span', 'chip ' + chip.clase, chip.texto));
    return box;
  }

  var marcadoresDeposito = [];
  if (datos.deposito) {
    marcadoresDeposito.push(L.marker([datos.deposito.lat, datos.deposito.lng], { icon: depositoIcon })
      .bindPopup(popup('Depósito central', ['Sede Medrano · punto de partida de todas las rutas'])));
  }
  var capaDeposito = L.layerGroup(marcadoresDeposito).addTo(map);

  var capaCamiones = L.layerGroup().addTo(map);
  var camiones = new Map();
  var encuadrado = false;
  function actualizarCamiones(lista) {
    var presentes = new Set();
    var detalle = document.createDocumentFragment();
    lista.forEach(function (c) {
      if (!Number.isFinite(c.lat) || !Number.isFinite(c.lng)) return;
      var clave = c.camionId;
      presentes.add(clave);
      var contenido = popup(c.patente, ['Última actualización: ' + c.actualizacion]);
      if (camiones.has(clave)) camiones.get(clave).setLatLng([c.lat, c.lng]).setPopupContent(contenido);
      else {
        var marker = L.marker([c.lat, c.lng], { icon: camionIcon }).bindPopup(contenido);
        capaCamiones.addLayer(marker);
        camiones.set(clave, marker);
      }
      var fila = el('li');
      fila.appendChild(el('span', 'mono u-font-bold', c.patente));
      fila.appendChild(el('p', 'hint', 'Última ubicación: ' + c.actualizacion));
      detalle.appendChild(fila);
    });
    camiones.forEach(function (marker, id) {
      if (!presentes.has(id)) { capaCamiones.removeLayer(marker); camiones.delete(id); }
    });
    if (!camiones.size) detalle.appendChild(el('li', 'text-mist', 'Ningún camión reportó su ubicación todavía.'));
    document.getElementById('camiones-en-mapa').replaceChildren(detalle);
    document.getElementById('cantidad-camiones').textContent = camiones.size;
    if (!encuadrado && camiones.size) {
      var markers = Array.from(camiones.values());
      if (markers.length === 1) map.setView(markers[0].getLatLng(), 14);
      else map.fitBounds(L.featureGroup(markers).getBounds().pad(0.3));
      encuadrado = true;
    }
  }
  actualizarCamiones(datos.camiones || []);

  var capaEntregas = L.layerGroup((datos.entregas || []).map(function (e) {
    return L.marker([e.lat, e.lng], { icon: entregaIcon }).bindPopup(
      popup(e.nombre, [e.detalle + ' · ' + e.fecha, 'Donada por ' + e.donante], { clase: 'chip-route', texto: 'Entregada' })
    );
  })).addTo(map);

  function conectar(id, capa) {
    document.getElementById(id).addEventListener('change', function (e) {
      if (e.target.checked) map.addLayer(capa); else map.removeLayer(capa);
    });
  }
  conectar('layer-camiones', capaCamiones);
  conectar('layer-entregadas', capaEntregas);
  conectar('layer-deposito', capaDeposito);

  var estado = document.getElementById('mapa-estado');
  var detenido = false;
  var timer;
  var solicitud;
  var avisoConexion = false;
  async function consultar() {
    if (detenido) return;
    if (document.hidden) { timer = setTimeout(consultar, 5000); return; }
    var actual = new AbortController();
    solicitud = actual;
    var limite = setTimeout(function () { actual.abort(); }, 15000);
    try {
      var respuesta = await fetch(document.getElementById('map').dataset.ubicacionesUrl, {
        credentials: 'same-origin', cache: 'no-store', signal: actual.signal, headers: { Accept: 'application/json' }
      });
      if (respuesta.redirected || respuesta.status === 401 || respuesta.status === 403) {
        detenido = true; actualizarCamiones([]);
        estado.textContent = 'Tu sesión terminó o ya no tenés acceso. Volvé a iniciar sesión.';
        window.showToast?.(estado.textContent, 'error', { title: 'Sesión finalizada' });
        return;
      }
      if (!respuesta.ok) throw new Error('Error al consultar');
      var lista = await respuesta.json();
      if (!Array.isArray(lista)) throw new Error('Respuesta inesperada');
      if (detenido || solicitud !== actual) return;
      actualizarCamiones(lista);
      estado.textContent = 'Consulta actualizada. Cada camión indica la antigüedad de su último reporte GPS.';
      if (avisoConexion) { window.showToast?.('El seguimiento volvió a actualizarse.', 'success', { title: 'Conexión restablecida' }); avisoConexion = false; }
    } catch (error) {
      if (!detenido && solicitud === actual) estado.textContent = 'No se pudo actualizar. Se conserva la última información; reintentando…';
      if (!detenido && solicitud === actual && !avisoConexion) { avisoConexion = true; window.showToast?.(estado.textContent, 'warning', { title: 'Seguimiento sin conexión' }); }
    } finally {
      clearTimeout(limite);
      if (!detenido && solicitud === actual) timer = setTimeout(consultar, 5000);
    }
  }
  window.addEventListener('pagehide', function () {
    detenido = true; clearTimeout(timer); if (solicitud) solicitud.abort();
  });
  window.addEventListener('pageshow', function (event) {
    if (event.persisted) { detenido = false; consultar(); }
  });
  consultar();
})();
