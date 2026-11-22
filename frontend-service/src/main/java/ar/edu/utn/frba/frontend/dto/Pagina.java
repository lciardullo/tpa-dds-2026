package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.ui.Model;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Pagina<T>(List<T> content, int number, boolean last) {
    public static final int TAMANIO = 20;

    public static <T> Pagina<T> vacia(int numero) {
        return new Pagina<>(List.of(), Math.max(0, numero), true);
    }

    public static <T> Pagina<T> deLista(List<T> elementos, int numero) {
        int pagina = Math.max(0, numero);
        int inicio = (int) Math.min((long) pagina * TAMANIO, elementos.size());
        int fin = (int) Math.min((long) inicio + TAMANIO, elementos.size());
        return new Pagina<>(elementos.subList(inicio, fin), pagina, fin == elementos.size());
    }

    public <R> Pagina<R> map(Function<T, R> convertir) {
        return new Pagina<>(content.stream().map(convertir).toList(), number, last);
    }

    public void mostrar(Model model, String atributo) {
        mostrar(model, atributo, "pagina");
    }

    public void mostrar(Model model, String atributo, String atributoPagina) {
        model.addAttribute(atributo, content);
        model.addAttribute(atributoPagina, this);
    }

    public String enlace(String ruta, String parametro, long destino, Map<String, String[]> consulta) {
        var url = UriComponentsBuilder.fromUriString(ruta).queryParam(parametro, destino);
        var valores = new LinkedHashMap<String, String>();
        consulta.forEach((nombre, elementos) -> {
            if (nombre.equals(parametro) || !nombre.matches("[a-zA-Z][a-zA-Z0-9_-]{0,50}")) return;
            for (String elemento : elementos) {
                String variable = "filtro" + valores.size();
                url.queryParam(nombre, "{" + variable + "}");
                valores.put(variable, elemento);
            }
        });
        return url.encode().buildAndExpand(valores).toUriString();
    }
}
