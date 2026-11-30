package pe.edu.senati.citas_recepcion_api.cobro.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.senati.citas_recepcion_api.cobro.dto.NombresResponse;
import pe.edu.senati.citas_recepcion_api.cobro.service.NombresService;

/** Controlador REST para consultar los nombres legibles de clientes, terapistas y servicios. */
@RestController
@RequestMapping("/api/nombres")
public class NombresController {

    private final NombresService nombresService;

    public NombresController(NombresService nombresService) {
        this.nombresService = nombresService;
    }

    @GetMapping
    public ResponseEntity<NombresResponse> obtenerNombres() {
        return ResponseEntity.ok(nombresService.obtenerNombres());
    }
}
