(function () {
  var map = L.map('map', { scrollWheelZoom: false }).setView([-34.615, -58.400], 13);
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>', maxZoom: 18
  }).addTo(map);
  function pin(bgClass, svgPath) {
    return L.divIcon({ className: '', html: '<div class="map-pin ' + bgClass + '"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">' + svgPath + '</svg></div>', iconSize: [30, 30], iconAnchor: [15, 15], popupAnchor: [0, -14] });
  }
  var camionIcon = pin('map-pin-camion', '<path d="M2 8h11v9H2z"/><path d="M13 11h4l4 3v3h-8z"/>');
  var destinoIcon = pin('map-pin-deposito', '<path d="M3 21h18M5 21V9l7-5 7 5v12M9 21v-6h6v6"/>');
  L.marker([-34.612, -58.398], { icon: camionIcon }).addTo(map)
    .bindPopup('<div class="map-popup"><h4>AB 123 CD</h4><p>Rubén Ibáñez · en camino</p><p class="mono text-mist">Actualizado hace 3 min</p></div>').openPopup();
  L.marker([-34.618, -58.404], { icon: destinoIcon }).addTo(map)
    .bindPopup('<div class="map-popup"><h4>Hogar de Niños Esperanza</h4><p>Tu sede — destino de la entrega</p></div>');
})();
