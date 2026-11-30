package pe.edu.senati.citas_recepcion_api.atencion.controller;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.senati.citas_recepcion_api.atencion.dto.AtencionResponse;
import pe.edu.senati.citas_recepcion_api.atencion.dto.InicioAtencionRequest;
import pe.edu.senati.citas_recepcion_api.atencion.service.AtencionService;

@RestController
@RequestMapping("/api/atencion/{citaId}")
public class AtencionController {
    private final AtencionService atencionService;

    public AtencionController(AtencionService atencionService) {
        this.atencionService = atencionService;
    }

    @PatchMapping("/inicio")
    public AtencionResponse iniciar(
            @PathVariable Long citaId,
            @RequestBody(required = false) InicioAtencionRequest request) {
        return atencionService.iniciar(citaId, request);
    }

    @PatchMapping("/fin")
    public AtencionResponse finalizar(@PathVariable Long citaId) {
        return atencionService.finalizar(citaId);
    }
}
