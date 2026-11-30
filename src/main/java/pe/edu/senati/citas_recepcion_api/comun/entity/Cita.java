package pe.edu.senati.citas_recepcion_api.comun.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "citas")
public class Cita {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "terapista_id", nullable = false)
    private Terapista terapista;

    @ManyToOne
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;

    @ManyToOne
    @JoinColumn(name = "recepcionista_id")
    private Recepcionista recepcionista;

    @Column(name = "hora_programada", nullable = false)
    private LocalDateTime horaProgramada;

    @Column(name = "hora_inicio")
    private LocalDateTime horaInicio;

    @Column(name = "hora_fin")
    private LocalDateTime horaFin;

    @Column(nullable = false, length = 12)
    private String estado;

    @Column
    private Integer valoracion;

    protected Cita() {
    }

    public Long getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Terapista getTerapista() { return terapista; }
    public Servicio getServicio() { return servicio; }
    public Recepcionista getRecepcionista() { return recepcionista; }
    public LocalDateTime getHoraProgramada() { return horaProgramada; }
    public LocalDateTime getHoraInicio() { return horaInicio; }
    public LocalDateTime getHoraFin() { return horaFin; }
    public String getEstado() { return estado; }
    public void setRecepcionista(Recepcionista recepcionista) { this.recepcionista = recepcionista; }
    public void setHoraInicio(LocalDateTime horaInicio) { this.horaInicio = horaInicio; }
    public void setHoraFin(LocalDateTime horaFin) { this.horaFin = horaFin; }
    public void setEstado(String estado) { this.estado = estado; }
}
