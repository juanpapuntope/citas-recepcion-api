package pe.edu.senati.citas_recepcion_api.pagos.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.senati.citas_recepcion_api.pagos.dto.PagoRequest;
import pe.edu.senati.citas_recepcion_api.pagos.dto.PagoResponse;
import pe.edu.senati.citas_recepcion_api.pagos.service.PagoService;

@RestController
@RequestMapping("/api/pagos")
public class PagoController {
    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @GetMapping
    public List<PagoResponse> listar() { return pagoService.listar(); }

    @GetMapping("/{id}")
    public PagoResponse buscar(@PathVariable Long id) { return pagoService.buscar(id); }

    @GetMapping("/comprobante/{comprobanteId}")
    public List<PagoResponse> listarPorComprobante(@PathVariable Long comprobanteId) {
        return pagoService.listarPorComprobante(comprobanteId);
    }

    @PostMapping
    public ResponseEntity<PagoResponse> crear(@Valid @RequestBody PagoRequest request) {
        PagoResponse creado = pagoService.crear(request);
        return ResponseEntity.created(URI.create("/api/pagos/" + creado.id())).body(creado);
    }

    @PutMapping("/{id}")
    public PagoResponse actualizar(@PathVariable Long id, @Valid @RequestBody PagoRequest request) {
        return pagoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        pagoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
