
package pe.edu.senati.citas_recepcion_api.comun.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Entidad mapeada a la tabla citas de citas_db. */
@Entity
@Table(name = "citas")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", insertable = false, updatable = false)
    private Cliente cliente;

    @Column(name = "terapista_id", nullable = false)
    private Long terapistaId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "terapista_id", insertable = false, updatable = false)
    private Terapista terapista;

    @Column(name = "servicio_id", nullable = false)
    private Long servicioId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "servicio_id", insertable = false, updatable = false)
    private Servicio servicio;

    @Column(name = "recepcionista_id")
    private Long recepcionistaId;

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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public Long getTerapistaId() {
        return terapistaId;
    }

    public Terapista getTerapista() {
        return terapista;
    }

    public void setTerapistaId(Long terapistaId) {
        this.terapistaId = terapistaId;
    }

    public Long getServicioId() {
        return servicioId;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public void setServicioId(Long servicioId) {
        this.servicioId = servicioId;
    }

    public Long getRecepcionistaId() {
        return recepcionistaId;
    }

    public void setRecepcionistaId(Long recepcionistaId) {
        this.recepcionistaId = recepcionistaId;
    }

    public LocalDateTime getHoraProgramada() {
        return horaProgramada;
    }

    public void setHoraProgramada(LocalDateTime horaProgramada) {
        this.horaProgramada = horaProgramada;
    }

    public LocalDateTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalDateTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public LocalDateTime getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(LocalDateTime horaFin) {
        this.horaFin = horaFin;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Integer getValoracion() {
        return valoracion;
    }

    public void setValoracion(Integer valoracion) {
        this.valoracion = valoracion;
    }
}
