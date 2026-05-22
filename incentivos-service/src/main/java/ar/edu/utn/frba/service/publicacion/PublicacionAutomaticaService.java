package ar.edu.utn.frba.service.publicacion;

import org.springframework.stereotype.Service;

@Service
public class PublicacionAutomaticaService {

    public void publicarInsignia(
            String usuario,
            String insignia
    ) {

        System.out.println(
                "Publicando insignia de "
                        + usuario
                        + ": "
                        + insignia
        );
    }
}