package ar.edu.utn.frba.frontend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.ui.Model;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Function;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Pagina<T>(List<T> content, int number, boolean last, Integer totalPages) {
    public static final int TAMANIO = 20;

    public Pagina(List<T> content, int number, boolean last) {
        this(content, number, last, null);
    }

    public static <T> Pagina<T> vacia(int numero) {
        return new Pagina<>(List.of(), Math.max(0, numero), true, 0);
    }

    public static <T> Pagina<T> deLista(List<T> elementos, int numero) {
        int pagina = Math.max(0, numero);
        int inicio = (int) Math.min((long) pagina * TAMANIO, elementos.size());
        int fin = (int) Math.min((long) inicio + TAMANIO, elementos.size());
        return new Pagina<>(elementos.subList(inicio, fin), pagina, fin == elementos.size(),
                Math.ceilDiv(elementos.size(), TAMANIO));
    }

    public <R> Pagina<R> map(Function<T, R> convertir) {
        return new Pagina<>(content.stream().map(convertir).toList(), number, last, totalPages);
    }

    public List<Long> destinosVisibles() {
        if (totalPages != null && totalPages == 0) return List.of();
        long ultima = totalPages == null ? (long) number + (last ? 0 : 1) : totalPages - 1L;
        long actual = Math.min(number, ultima);
        var destinos = new TreeSet<Long>();
        destinos.add(0L);
        destinos.add(Math.min(1L, ultima));
        if (totalPages != null || last) {
            destinos.add(Math.max(0, ultima - 1));
            destinos.add(ultima);
        }
        for (long destino = Math.max(0, actual - 1); destino <= Math.min(ultima, Math.max(2, actual + 1)); destino++) {
            destinos.add(destino);
        }
        var visibles = new ArrayList<Long>();
        long anterior = -1;
        for (long destino : destinos) {
            if (destino - anterior == 2) visibles.add(anterior + 1);
            if (destino - anterior > 2) visibles.add(null);
            visibles.add(destino);
            anterior = destino;
        }
        return visibles;
    }

    public long destinoAnterior() {
        return totalPages != null && totalPages > 0 ? Math.min(number - 1L, totalPages - 1L) : number - 1L;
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
