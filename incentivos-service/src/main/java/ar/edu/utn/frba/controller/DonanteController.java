package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.dto.request.DonanteSyncRequest;
import ar.edu.utn.frba.service.Donante.DonanteService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/donantes")
public class DonanteController {

    private final DonanteService donanteService;

    public DonanteController(DonanteService donanteService) {
        this.donanteService = donanteService;
    }

    @PutMapping("/{donanteId}/sincronizacion")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    @FlowLog(event = "incentive.donor.synced", value = "Perfil de donante sincronizado en Incentivos")
    public void sincronizarDonante(@PathVariable UUID donanteId, @RequestBody DonanteSyncRequest request) {
        donanteService.sincronizarPerfil(
                donanteId,
                request.nombre(),
                TipoDonante.valueOf(request.tipoDonante()),
                request.medioPreferido()
        );
    }
}
