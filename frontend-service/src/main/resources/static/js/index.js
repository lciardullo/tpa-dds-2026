(function () {
  var map = L.map('map', { scrollWheelZoom: false }).setView([-34.640, -58.520], 11);
  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>', maxZoom: 18
  }).addTo(map);

  function pin(svgPath) {
    return L.divIcon({
      className: '',
      html: '<div class="map-pin map-pin-entregada"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">' + svgPath + '</svg></div>',
      iconSize: [30, 30], iconAnchor: [15, 15], popupAnchor: [0, -14]
    });
  }
  var entregaIcon = pin('<path d="M20 6 9 17l-5-5"/>');

  // Las entregas las arma el HomeController y las embebe como JSON en #entregas-data.
  var entregas = [];
  try {
    entregas = JSON.parse(document.getElementById('entregas-data').textContent);
    if (!Array.isArray(entregas)) entregas = [];
  } catch (e) {
    entregas = [];
  }

  // Todo lo que viene del back se inserta como texto, nunca como HTML.
  function el(tag, className, text) {
    var node = document.createElement(tag);
    if (className) node.className = className;
    if (text !== undefined) node.textContent = text;
    return node;
  }

  function popup(e) {
    var detalle = e.detalle + ' · donada por ' + e.donante;
    var box = el('div', 'map-popup u-min-w-sm');
    var img = el('img', 'public-map-photo');
    if (e.fotoUrl) img.src = e.fotoUrl;
    img.alt = 'Foto de la donación entregada a ' + e.nombre + ': ' + detalle;
    img.loading = 'lazy';
    if (e.fotoUrl) box.appendChild(img);
    box.appendChild(el('h4', null, e.nombre));
    box.appendChild(el('p', null, detalle));
    box.appendChild(el('span', 'chip chip-route', 'Entregada · ' + e.fecha));
    return box;
  }

  function tieneUbicacion(e) {
    return Number.isFinite(e.lat) && Number.isFinite(e.lng)
      && Math.abs(e.lat) <= 90 && Math.abs(e.lng) <= 180;
  }

  var avisoUbicacion = document.getElementById('mapa-sin-ubicacion');
  var marcadores = entregas.filter(tieneUbicacion).map(function (e) {
    var marker = L.marker([e.lat, e.lng], { icon: entregaIcon }).bindPopup(popup(e));
    marker.entrega = e;
    return marker;
  });

  function periodoIncluye(seleccion, periodoEntrega) {
    if (seleccion === 'todo') return true;
    if (seleccion === 'ultimo-mes') return periodoEntrega === 'ultimo-mes';
    if (seleccion === 'tres-meses') return periodoEntrega === 'ultimo-mes' || periodoEntrega === 'tres-meses';
    return true;
  }

  function actualizarMarcadores() {
    var periodoSel = document.querySelector('#filtro-periodo').value;
    var categoriaSel = document.querySelector('#filtro-categoria').value;
    function coincide(e) {
      return (categoriaSel === 'todas' || e.categoria === categoriaSel)
        && periodoIncluye(periodoSel, e.periodo);
    }
    var visibles = [];
    marcadores.forEach(function (marker) {
      if (coincide(marker.entrega)) {
        if (!map.hasLayer(marker)) marker.addTo(map);
        visibles.push(marker);
      } else if (map.hasLayer(marker)) {
        map.removeLayer(marker);
      }
    });
    if (visibles.length) map.fitBounds(L.featureGroup(visibles).getBounds().pad(0.15), { maxZoom: 15 });
    if (avisoUbicacion) avisoUbicacion.hidden = !entregas.some(function (e) {
      return coincide(e) && !tieneUbicacion(e);
    });
  }

  document.querySelector('#filtro-periodo').addEventListener('change', actualizarMarcadores);
  document.querySelector('#filtro-categoria').addEventListener('change', actualizarMarcadores);
  actualizarMarcadores();
})();
