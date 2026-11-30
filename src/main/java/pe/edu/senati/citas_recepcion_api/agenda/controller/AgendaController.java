package pe.edu.senati.citas_recepcion_api.agenda.controller;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.senati.citas_recepcion_api.agenda.dto.CitaAgendaResponse;
import pe.edu.senati.citas_recepcion_api.agenda.service.AgendaService;

@RestController
@RequestMapping("/api/agenda")
public class AgendaController {
    private final AgendaService agendaService;

    public AgendaController(AgendaService agendaService) {
        this.agendaService = agendaService;
    }

    @GetMapping
    public List<CitaAgendaResponse> listar(@RequestParam(required = false) String fecha) {
        return agendaService.listar(fecha);
    }
}
