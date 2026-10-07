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
    img.src = 'https://placehold.co/300x225/e1ebfb/1f56c4?text=DonaTrack';
    img.alt = 'Foto de la donación entregada a ' + e.nombre + ': ' + detalle;
    img.loading = 'lazy';
    box.appendChild(img);
    box.appendChild(el('h4', null, e.nombre));
    box.appendChild(el('p', null, detalle));
    box.appendChild(el('span', 'chip chip-route', 'Entregada · ' + e.fecha));
    return box;
  }

  var marcadores = entregas.map(function (e) {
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
    marcadores.forEach(function (marker) {
      // TODO: la entrega del back no trae categoría; mientras tanto el filtro de categoría no aplica.
      var coincideCategoria = categoriaSel === 'todas' || marker.entrega.categoria === categoriaSel;
      var coincidePeriodo = periodoIncluye(periodoSel, marker.entrega.periodo);
      if (coincideCategoria && coincidePeriodo) {
        if (!map.hasLayer(marker)) marker.addTo(map);
      } else if (map.hasLayer(marker)) {
        map.removeLayer(marker);
      }
    });
  }

  document.querySelector('#filtro-periodo').addEventListener('change', actualizarMarcadores);
  document.querySelector('#filtro-categoria').addEventListener('change', actualizarMarcadores);
  actualizarMarcadores();
})();