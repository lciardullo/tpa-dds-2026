(function () {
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

      var deposito = L.marker([-34.5997, -58.4325], { icon: depositoIcon }).addTo(map)
        .bindPopup('<div class="map-popup"><h4>Depósito central</h4><p>Sede Medrano · punto de partida de todas las rutas</p></div>');
      var capaDeposito = L.layerGroup([deposito]).addTo(map);

      var camiones = [
        { pos: [-34.612, -58.398], nombre: 'AB 123 CD', destino: 'Hogar de Niños Esperanza', act: 'hace 3 min' },
        { pos: [-34.650, -58.470], nombre: 'JO 456 UY', destino: 'Merendero San Cayetano', act: 'hace 1 min' }
      ];
      var capaCamiones = L.layerGroup(camiones.map(function (c) {
        return L.marker(c.pos, { icon: camionIcon }).bindPopup(
          '<div class="map-popup"><h4>' + c.nombre + '</h4><p>En tránsito hacia ' + c.destino + '</p><p class="mono text-mist">Última actualización: ' + c.act + '</p><span class="chip chip-cargo">En traslado</span></div>'
        );
      })).addTo(map);

      var entregas = [
        { pos: [-34.678, -58.575], nombre: 'Hospital Gandulfo', detalle: '12 frazadas · 02/08/2026', camion: 'AB 123 CD' },
        { pos: [-34.760, -58.650], nombre: 'Escuela Rural N°10', detalle: '20 sillas · 30/07/2026', camion: 'PA 789 KL' },
        { pos: [-34.520, -58.680], nombre: 'Comedor Escobar Sonrisas', detalle: '100 paquetes de fideos · 28/07/2026', camion: 'ZX 321 QW' },
        { pos: [-34.660, -58.560], nombre: 'Centro Comunitario Los Álamos', detalle: '40 kg de alimentos · 25/07/2026', camion: 'JO 456 UY' }
      ];
      var capaEntregas = L.layerGroup(entregas.map(function (e) {
        var altFoto = 'Foto de la donación entregada a ' + e.nombre + ': ' + e.detalle;
        return L.marker(e.pos, { icon: entregaIcon }).bindPopup(
          '<div class="map-popup"><img class="public-map-photo" src="https://placehold.co/280x200/e1ebfb/1f56c4?text=DonaTrack" alt="' + altFoto + '" loading="lazy"><h4>' + e.nombre + '</h4><p>' + e.detalle + '</p><p class="text-mist">Entregado por ' + e.camion + '</p><span class="chip chip-route">Entregada</span></div>'
        );
      })).addTo(map);

      document.getElementById('layer-camiones').addEventListener('change', function (e) {
        e.target.checked ? map.addLayer(capaCamiones) : map.removeLayer(capaCamiones);
      });
      document.getElementById('layer-entregadas').addEventListener('change', function (e) {
        e.target.checked ? map.addLayer(capaEntregas) : map.removeLayer(capaEntregas);
      });
      document.getElementById('layer-deposito').addEventListener('change', function (e) {
        e.target.checked ? map.addLayer(capaDeposito) : map.removeLayer(capaDeposito);
      });
    })();
