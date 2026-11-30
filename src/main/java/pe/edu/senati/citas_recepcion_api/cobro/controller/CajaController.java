package pe.edu.senati.citas_recepcion_api.cobro.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.senati.citas_recepcion_api.cobro.dto.CajaResponse;
import pe.edu.senati.citas_recepcion_api.cobro.service.CajaService;

/** Controlador REST para consultar el cierre de caja diario. */
@RestController
@RequestMapping("/api/caja")
public class CajaController {

    private final CajaService cajaService;

    public CajaController(CajaService cajaService) {
        this.cajaService = cajaService;
    }

    @GetMapping
    public ResponseEntity<CajaResponse> obtenerCaja(
            @RequestParam(required = false) String fecha) {
        return ResponseEntity.ok(cajaService.obtenerCaja(fecha));
    }
}
