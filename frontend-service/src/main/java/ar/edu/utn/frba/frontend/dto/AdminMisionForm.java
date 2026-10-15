package ar.edu.utn.frba.frontend.dto;

public record AdminMisionForm(String nombre, String tipo, Integer objetivo, String categoria,
                              Integer orden, String descripcion, String nombreInsignia) {
    public static AdminMisionForm nueva() {
        return new AdminMisionForm("", "DONACIONES_EXITOSAS", 1, "COLABORADOR", null, "", "");
    }

    public enum Tipo {
        RACHA("Racha", "Meses consecutivos", "Donar durante la cantidad indicada de meses consecutivos."),
        COMPLETITUD("Completitud", "Cantidad de categorías distintas", "Donar bienes de distintas categorías."),
        HABIL_DONADOR("Hábil Donador", "Cantidad mínima de bienes", "Una sola donación debe alcanzar esta cantidad de bienes."),
        DONACIONES_EXITOSAS("Donaciones Exitosas", "Cantidad de donaciones entregadas", "Se cuentan las donaciones recibidas exitosamente.");

        private final String etiqueta;
        private final String objetivoEtiqueta;
        private final String ayuda;
        Tipo(String etiqueta, String objetivoEtiqueta, String ayuda) {
            this.etiqueta = etiqueta; this.objetivoEtiqueta = objetivoEtiqueta; this.ayuda = ayuda;
        }
        public String etiqueta() { return etiqueta; }
        public String objetivoEtiqueta() { return objetivoEtiqueta; }
        public String ayuda() { return ayuda; }
    }

    public enum Categoria {
        COLABORADOR("Colaborador"), SOSTENEDOR("Sostenedor"), TRANSFORMADOR("Transformador");
        private final String etiqueta;
        Categoria(String etiqueta) { this.etiqueta = etiqueta; }
        public String etiqueta() { return etiqueta; }
    }
}
