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

  var capaCamiones = L.layerGroup((datos.camiones || []).map(function (c) {
    return L.marker([c.lat, c.lng], { icon: camionIcon }).bindPopup(
      popup(c.patente, ['Última actualización: ' + c.actualizacion], { clase: 'chip-cargo', texto: 'En traslado' })
    );
  })).addTo(map);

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
})();
