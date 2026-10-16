package ar.edu.utn.frba.frontend.services.geo;

import ar.edu.utn.frba.frontend.dto.DireccionDTO;
import java.util.Optional;

public interface GeocodificadorDireccion {
    Optional<Coordenadas> ubicar(DireccionDTO direccion);

    record Coordenadas(double latitud, double longitud) {
        public Coordenadas {
            if (!Double.isFinite(latitud) || !Double.isFinite(longitud)
                    || Math.abs(latitud) > 90 || Math.abs(longitud) > 180) {
                throw new IllegalArgumentException("Coordenadas inválidas");
            }
        }
    }
}
