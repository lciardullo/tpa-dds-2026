package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MisionCatalogoDTO(Long id, String tipo, String nombre, String descripcion, String categoria,
                                int orden, int objetivo, boolean activa, InsigniaDTO insignia) {
    public String imagenUrl() { return insignia == null ? null : insignia.imagenBaseUrl(); }
    public String tipoEtiqueta() {
        try { return AdminMisionForm.Tipo.valueOf(tipo).etiqueta(); }
        catch (IllegalArgumentException | NullPointerException e) { return tipo; }
    }
    public String categoriaEtiqueta() {
        try { return AdminMisionForm.Categoria.valueOf(categoria).etiqueta(); }
        catch (IllegalArgumentException | NullPointerException e) { return categoria; }
    }
    public String objetivoEtiqueta() {
        try { return AdminMisionForm.Tipo.valueOf(tipo).objetivoEtiqueta() + ": " + objetivo; }
        catch (IllegalArgumentException | NullPointerException e) { return "Objetivo: " + objetivo; }
    }
}
