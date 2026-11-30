package pe.edu.senati.citas_recepcion_api.comprobante.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.senati.citas_recepcion_api.comprobante.dto.ComprobanteRequest;
import pe.edu.senati.citas_recepcion_api.comprobante.dto.ComprobanteResponse;
import pe.edu.senati.citas_recepcion_api.comprobante.service.ComprobanteService;

import java.util.List;

@RestController
@RequestMapping("/api/comprobantes")
public class ComprobanteController {

    private final ComprobanteService service;

    public ComprobanteController(ComprobanteService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ComprobanteResponse> emitir(@Valid @RequestBody ComprobanteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.emitir(request));
    }

    @GetMapping
    public List<ComprobanteResponse> listar(@RequestParam(required = false) String estado) {
        return service.listar(estado);
    }

    @GetMapping("/{id}")
    public ComprobanteResponse obtener(@PathVariable Integer id) {
        return service.obtener(id);
    }

    @PatchMapping("/{id}/anular")
    public ComprobanteResponse anular(@PathVariable Integer id) {
        return service.anular(id);
    }
}