package pe.edu.senati.citas_recepcion_api.comprobante.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

@Entity(name = "ComprobanteCita")
@Immutable
@Table(name = "citas")
public class Cita {

    @Id
    private Integer id;

    @Column(name = "cliente_id")
    private Integer clienteId;

    @Column(name = "servicio_id")
    private Integer servicioId;

    private String estado;

    public Integer getId() { return id; }
    public Integer getClienteId() { return clienteId; }
    public Integer getServicioId() { return servicioId; }
    public String getEstado() { return estado; }
}