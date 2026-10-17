package ar.edu.utn.frba.frontend.services.admin;

import ar.edu.utn.frba.frontend.dto.AdminMisionForm;
import ar.edu.utn.frba.frontend.dto.MisionCreateDTO;
import ar.edu.utn.frba.frontend.dto.MisionCatalogoDTO;
import ar.edu.utn.frba.frontend.services.IncentivosApiService;
import ar.edu.utn.frba.frontend.services.imagenes.ImagenesService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Set;

@Service
public class AdminMisionesService {
    private final IncentivosApiService incentivos;
    private final ImagenesService imagenes;
    public AdminMisionesService(IncentivosApiService incentivos, ImagenesService imagenes) {
        this.incentivos = incentivos; this.imagenes = imagenes;
    }
    public List<MisionCatalogoDTO> listar() { return incentivos.catalogoMisiones(); }

    public void crear(AdminMisionForm form, MultipartFile foto) {
        String nombre = nombreValido(form.nombre(), "El nombre de la misión");
        AdminMisionForm.Tipo tipo;
        AdminMisionForm.Categoria categoria;
        try { tipo = AdminMisionForm.Tipo.valueOf(form.tipo()); categoria = AdminMisionForm.Categoria.valueOf(form.categoria()); }
        catch (IllegalArgumentException | NullPointerException e) { throw new IllegalArgumentException("Elegí un tipo y una categoría válidos."); }
        if (form.objetivo() == null || form.objetivo() < 1) throw new IllegalArgumentException("El objetivo debe ser un número entero mayor que cero.");
        if (form.orden() != null && form.orden() < 1) throw new IllegalArgumentException("El orden debe ser un número entero mayor que cero.");
        int orden = form.orden() == null ? listar().stream().filter(m -> categoria.name().equals(m.categoria()))
                .mapToInt(MisionCatalogoDTO::orden).max().orElse(0) + 1 : form.orden();
        String insignia = form.nombreInsignia() == null || form.nombreInsignia().isBlank() ? nombre : nombreValido(form.nombreInsignia(), "El nombre de la insignia");
        String descripcion = form.descripcion() == null || form.descripcion().isBlank()
                ? tipo.objetivoEtiqueta() + ": " + form.objetivo() + ". " + tipo.ayuda() : form.descripcion().trim();
        String imagen = foto == null || foto.isEmpty() ? null : imagenes.guardar(foto, true, Set.of());
        incentivos.crearMision(new MisionCreateDTO(tipo.name(), nombre, descripcion, categoria.name(), orden,
                form.objetivo(), true, new MisionCreateDTO.Insignia(insignia, descripcion, imagen)));
    }

    public void actualizarImagen(Long id, MultipartFile foto) {
        incentivos.actualizarImagenMision(id, imagenes.guardar(foto, true, Set.of()));
    }

    public void eliminar(Long id) { incentivos.eliminarMision(id); }

    private String nombreValido(String valor, String campo) {
        if (valor == null || valor.isBlank() || valor.trim().length() > 255)
            throw new IllegalArgumentException(campo + " debe tener entre 1 y 255 caracteres.");
        return valor.trim();
    }
}
