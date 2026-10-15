package ar.edu.utn.frba.frontend.services.admin;

import ar.edu.utn.frba.frontend.dto.RankingDTO;
import ar.edu.utn.frba.frontend.dto.RankingDTO.PosicionRankingDTO;
import ar.edu.utn.frba.frontend.services.IncentivosApiService;
import ar.edu.utn.frba.frontend.services.internal.Intento;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class AdminRankingService {

    private static final Locale ES_AR = Locale.forLanguageTag("es-AR");
    private static final int MESES_A_MOSTRAR = 6;

    private final IncentivosApiService incentivos;

    public AdminRankingService(IncentivosApiService incentivos) {
        this.incentivos = incentivos;
    }

    public record MesOpcion(String valor, String etiqueta) {
    }

    public record HistorialFila(String mes, String primero, String segundo, String tercero) {
    }

    // Último mes primero. El valor es "yyyy-MM", que es lo que viaja en el parámetro ?mes=.
    public List<MesOpcion> meses() {
        List<MesOpcion> meses = new ArrayList<>();
        YearMonth actual = YearMonth.now();
        for (int i = 0; i < MESES_A_MOSTRAR; i++) {
            YearMonth ym = actual.minusMonths(i);
            meses.add(new MesOpcion(ym.toString(), etiqueta(ym)));
        }
        return meses;
    }

    public String etiqueta(YearMonth ym) {
        String mes = ym.getMonth().getDisplayName(TextStyle.FULL, ES_AR);
        return Character.toUpperCase(mes.charAt(0)) + mes.substring(1) + " " + ym.getYear();
    }

    // null si el ranking de ese mes todavía no se generó (o el servicio no responde).
    public List<PosicionRankingDTO> posiciones(YearMonth ym) {
        RankingDTO ranking = Intento.de("ranking " + ym,
                () -> incentivos.obtenerRankingMensual(ym.getYear(), ym.getMonthValue()), null);
        if (ranking == null || ranking.posiciones() == null) {
            return null;
        }
        return ranking.posiciones().stream().sorted(Comparator.comparingInt(PosicionRankingDTO::posicion)).toList();
    }

    // Top 3 de cada mes anterior (sin contar el actual).
    public List<HistorialFila> historial() {
        List<HistorialFila> filas = new ArrayList<>();
        YearMonth actual = YearMonth.now();
        for (int i = 1; i <= MESES_A_MOSTRAR; i++) {
            YearMonth ym = actual.minusMonths(i);
            List<PosicionRankingDTO> top = Intento.de("top 3 " + ym,
                    () -> incentivos.obtenerTopTresMensual(ym.getYear(), ym.getMonthValue()),
                    List.<PosicionRankingDTO>of());
            filas.add(new HistorialFila(etiqueta(ym), nombre(top, 0), nombre(top, 1), nombre(top, 2)));
        }
        return filas;
    }

    // Primer puesto del mes en curso, o null si todavía no hay ranking generado.
    public PosicionRankingDTO donanteDelMes() {
        YearMonth ym = YearMonth.now();
        List<PosicionRankingDTO> top = Intento.de("top 3 " + ym,
                () -> incentivos.obtenerTopTresMensual(ym.getYear(), ym.getMonthValue()),
                List.<PosicionRankingDTO>of());
        return top.isEmpty() ? null : top.get(0);
    }

    public void generar(YearMonth ym) {
        incentivos.generarRankingMensual(ym.getYear(), ym.getMonthValue());
    }

    public List<PosicionRankingDTO> posicionesHistoricas() {
        RankingDTO ranking = Intento.de("ranking histórico", incentivos::obtenerRankingHistorico, null);
        if (ranking == null || ranking.posiciones() == null) return null;
        return ranking.posiciones().stream().sorted(Comparator.comparingInt(PosicionRankingDTO::posicion)).toList();
    }

    public void generarHistorico() {
        incentivos.generarRankingHistorico();
    }

    private String nombre(List<PosicionRankingDTO> top, int indice) {
        return top.size() > indice ? top.get(indice).nombre() : "—";
    }
}
