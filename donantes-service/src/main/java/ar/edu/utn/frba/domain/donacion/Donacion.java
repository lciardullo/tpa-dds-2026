package ar.edu.utn.frba.domain.donacion;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.donante.Donante;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "donacion")
public class Donacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "donante_id", nullable = false)
    private Donante donante;
    @Column(nullable = false)
    private String descripcion;
    @OneToMany(mappedBy = "donacion", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<BienDonado> bienesDonados;

    protected Donacion() {
        this.bienesDonados = new ArrayList<>();
    }

    public Donacion(Donante donante, String descripcion) {
        this.donante = donante;
        this.descripcion = descripcion;
        this.bienesDonados = new ArrayList<>();
    }

    public Donacion(UUID idDonante, String descripcion) {
        this(Donante.referencia(idDonante), descripcion);
    }

    public UUID getIdDonante() {
        return donante.getId();
    }

    public void agregarBien(BienDonado unBien) {
        unBien.asignarDonacion(this);
        this.bienesDonados.add(unBien);
    }

    public void reemplazarBienes(List<BienDonado> bienesDonados) {
        this.bienesDonados.clear();
        bienesDonados.forEach(this::agregarBien);
    }

//    public List<DonacionSegmentada> segmentarDonaciones() {
//        List<DonacionSegmentada> donacionesFinales = new ArrayList<>();
//
//        for (BienDonado bien : this.bienesDonados) {
//            boolean fueAgrupado = false;
//
//
//            for (DonacionSegmentada donacion : donacionesFinales) {
//                if (donacion.puedeAgruparA(bien)) {
//                    donacion.sumarCantidad(bien.getCantidad());
//                    fueAgrupado = true;
//                    break;
//                }
//            }
//
//            if (!fueAgrupado) {
//                donacionesFinales.add(new DonacionSegmentada(bien));
//            }
//        }
//
//        return donacionesFinales;
//    }
}
