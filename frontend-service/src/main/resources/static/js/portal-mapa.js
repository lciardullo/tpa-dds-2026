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

  var marcadores = pines.map(function (p) {
    var box = el('div', 'map-popup');
    box.appendChild(el('h4', null, p.patente));
    box.appendChild(el('p', null, 'En camino'));
    box.appendChild(el('p', 'mono text-mist', 'Actualizado ' + p.actualizacion));
    return L.marker([p.lat, p.lng], { icon: camionIcon }).addTo(map).bindPopup(box);
  });

  if (marcadores.length === 1) {
    map.setView(marcadores[0].getLatLng(), 14);
    marcadores[0].openPopup();
  } else if (marcadores.length > 1) {
    map.fitBounds(L.featureGroup(marcadores).getBounds().pad(0.3));
  }
})();
