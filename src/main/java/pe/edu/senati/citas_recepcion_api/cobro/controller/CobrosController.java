package pe.edu.senati.citas_recepcion_api.cobro.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.senati.citas_recepcion_api.cobro.dto.CobroPendienteResponse;
import pe.edu.senati.citas_recepcion_api.cobro.service.CobroService;

/** Controlador REST para consultar citas atendidas pendientes de cobro. */
@RestController
@RequestMapping("/api/cobros")
public class CobrosController {

    private final CobroService cobroService;

    public CobrosController(CobroService cobroService) {
        this.cobroService = cobroService;
    }

    @GetMapping("/pendientes")
    public ResponseEntity<List<CobroPendienteResponse>> listarPendientes() {
        return ResponseEntity.ok(cobroService.listarPendientes());
    }
}
