package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "entidad_beneficiaria")
public class EntidadBeneficiaria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String razonSocial;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "direccion_id")
    private Direccion direccion;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "telefono_id")
    private MedioContacto telefono;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "entidad_beneficiaria_id")
    private List<MedioContacto> mails;
    @OneToMany(mappedBy = "entidadBeneficiaria", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<NecesidadRecurrente> necesidadesRecurrentes;
    @OneToMany(mappedBy = "entidadBeneficiaria", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<NecesidadExtraordinaria> necesidadesExtraordinarias;
    @OneToMany(mappedBy = "entidadBeneficiaria", fetch = FetchType.LAZY)
    private List<DonacionSegmentada> donacionesAsignadas;

    protected EntidadBeneficiaria() {
        this.mails = new ArrayList<>();
        this.necesidadesRecurrentes = new ArrayList<>();
        this.necesidadesExtraordinarias = new ArrayList<>();
        this.donacionesAsignadas = new ArrayList<>();
    }

    public EntidadBeneficiaria(String razonSocial, Direccion direccion, MedioContacto telefono) {
        this.razonSocial = razonSocial;
        this.direccion = direccion;
        this.mails = new ArrayList<>();
        this.necesidadesRecurrentes = new ArrayList<>();
        this.necesidadesExtraordinarias = new ArrayList<>();
        this.telefono = telefono;
        donacionesAsignadas = new ArrayList<>();
    }

    public void agregarEmails(MedioContacto... mails) {
        for (MedioContacto mail : mails) {
            validarEmail(mail);
        }
        Collections.addAll(this.mails, mails);
    }


    public void agregarNecesidadesRecurrentes(NecesidadRecurrente ... necesidadesRecurrentes) {
        for (NecesidadRecurrente necesidad : necesidadesRecurrentes) {
            necesidad.asociarAEntidad(this);
            this.necesidadesRecurrentes.add(necesidad);
        }
    }

    public void agregarNecesidadesExtraordinarias(NecesidadExtraordinaria ... necesidadesExtraordinarias) {
        for (NecesidadExtraordinaria necesidad : necesidadesExtraordinarias) {
            necesidad.asociarAEntidad(this);
            this.necesidadesExtraordinarias.add(necesidad);
        }
    }

    public void confirmarRecepcion(BienDonado donacion, List<String> fotos) {
        // TODO
    }

    private void validarEmail(MedioContacto mail) {
        if (mail == null || mail.getTipo() != TipoMedio.EMAIL) {
            throw new IllegalArgumentException("Los mails deben ser medios de contacto EMAIL");
        }
    }

    public void agregarDonacionAsignada(DonacionSegmentada donacion) {
        donacion.asociarAEntidadBeneficiaria(this);
        donacionesAsignadas.add(donacion);
    }



    public long contarDonacionesDelUltimoTrimestre() {
        LocalDate limiteTrimestre = LocalDate.now().minusMonths(3);

        return this.getDonacionesAsignadas().stream()
                .filter(d -> {
            Date dateDeLaDonacion = d.getFechaAsignacion();
            LocalDate fechaAsignadaLocal= dateDeLaDonacion.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            return fechaAsignadaLocal.isAfter(limiteTrimestre);
        }).count();

    }



}
