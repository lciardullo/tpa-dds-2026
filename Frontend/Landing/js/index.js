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

  var entregas = [
    { pos: [-34.678, -58.575], nombre: 'Hospital Gandulfo', detalle: '12 frazadas · donadas por Arcos Plateados S.A.', fecha: '02/08/2026', categoria: 'Mobiliario', periodo: 'ultimo-mes' },
    { pos: [-34.760, -58.650], nombre: 'Escuela Rural N°10', detalle: '20 sillas · donadas por Joaquín Vargas', fecha: '30/07/2026', categoria: 'Mobiliario', periodo: 'tres-meses' },
    { pos: [-34.520, -58.680], nombre: 'Comedor Escobar Sonrisas', detalle: '100 paquetes de fideos · donados por Ana Pérez', fecha: '28/07/2026', categoria: 'Alimentos', periodo: 'tres-meses' },
    { pos: [-34.660, -58.560], nombre: 'Centro Comunitario Los Álamos', detalle: '40 kg de alimentos · donados por Molinos del Sur', fecha: '25/07/2026', categoria: 'Alimentos', periodo: 'tres-meses' },
    { pos: [-34.618, -58.404], nombre: 'Hogar de Niños Esperanza', detalle: '30 prendas de abrigo · donadas por Ana Pérez', fecha: '20/07/2026', categoria: 'Vestimenta', periodo: 'tres-meses' },
    { pos: [-34.590, -58.450], nombre: 'Merendero San Cayetano', detalle: '20 litros de aceite vegetal · donados por Sebastián Medina', fecha: '15/07/2026', categoria: 'Alimentos', periodo: 'tres-meses' }
  ];

  var marcadores = entregas.map(function (e) {
    var altFoto = 'Foto de la donación entregada a ' + e.nombre + ': ' + e.detalle;
    var marker = L.marker(e.pos, { icon: entregaIcon }).bindPopup(
      '<div class="map-popup u-min-w-sm"><img class="public-map-photo" src="https://placehold.co/300x225/e1ebfb/1f56c4?text=DonaTrack" alt="' + altFoto + '" loading="lazy"><h4>' + e.nombre + '</h4><p>' + e.detalle + '</p><span class="chip chip-route">Entregada · ' + e.fecha + '</span></div>'
    );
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
