package ar.edu.utn.frba.repository;

import ar.edu.utn.frba.entities.Rol;
import ar.edu.utn.frba.entities.Usuario;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class UsuariosRepositoryTest {
    @Autowired private UsuariosRepository usuariosRepository;
    @Autowired private RolesRepository rolesRepository;
    @Autowired private EntityManager entityManager;

    @Test void conservaAmbosRolesYSusIntentosDespuesDeRecargarLaCuenta() {
        var altas = new ar.edu.utn.frba.service.AltaDonanteService(usuariosRepository, rolesRepository);
        var primero = new ar.edu.utn.frba.controller.AltaDonanteController.Solicitud(java.util.UUID.randomUUID(), "Donante", "ambos@example.com", "ClavePrueba2026!");
        var segundo = new ar.edu.utn.frba.controller.AltaDonanteController.Solicitud(java.util.UUID.randomUUID(), "Entidad", "AMBOS@example.com", "ClavePrueba2026!");
        Usuario original = altas.crear(primero);
        var id = original.getId(); String hash = original.getContrasenia();
        altas.crearEntidad(segundo);
        entityManager.clear();
        Usuario recargado = usuariosRepository.findById(id).orElseThrow();
        assertThat(recargado.getRoles()).extracting(Rol::getNombre).containsExactlyInAnyOrder("DONANTE", "ENTIDAD");
        assertThat(recargado.getSolicitudesAltaRol()).containsEntry("DONANTE", primero.solicitudId()).containsEntry("ENTIDAD", segundo.solicitudId());
        assertThat(recargado.getContrasenia()).isEqualTo(hash);
        assertThat(altas.crearEntidad(segundo).getId()).isEqualTo(id);
        assertThat(usuariosRepository.count()).isEqualTo(1);
    }

    @Test void guardaFotoSoloEnLaCuentaActualSinCambiarLaContrasenia() {
        Usuario actual = new Usuario(); actual.setNombreDeUsuario("Fotos@example.invalid"); actual.setContrasenia("hash-original");
        Usuario otra = new Usuario(); otra.setNombreDeUsuario("otra@example.invalid"); otra.setContrasenia("otro-hash");
        usuariosRepository.saveAndFlush(actual); usuariosRepository.saveAndFlush(otra);
        String url = "/imagenes/" + java.util.UUID.randomUUID() + ".jpg";
        new ar.edu.utn.frba.service.FotoPerfilService(usuariosRepository).actualizar("fotos@example.invalid", url);
        entityManager.clear();
        assertThat(usuariosRepository.findById(actual.getId()).orElseThrow().getFotoUrl()).isEqualTo(url);
        assertThat(usuariosRepository.findById(actual.getId()).orElseThrow().getContrasenia()).isEqualTo("hash-original");
        assertThat(usuariosRepository.findById(otra.getId()).orElseThrow().getFotoUrl()).isNull();
    }

}
