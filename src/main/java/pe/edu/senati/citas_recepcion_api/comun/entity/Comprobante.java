package pe.edu.senati.citas_recepcion_api.comun.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "comprobantes")
public class Comprobante {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "cita_id", nullable = false)
    private Long citaId;
    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;
    @Column(nullable = false, length = 7)
    private String tipo;
    @Column(nullable = false, length = 4)
    private String serie;
    @Column(nullable = false)
    private Integer numero;
    @Column(nullable = false)
    private LocalDateTime fecha;
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal subtotal;
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal igv;
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal total;
    @Column(nullable = false, length = 10)
    private String estado;

    protected Comprobante() {
    }

    public Long getId() { return id; }
    public BigDecimal getTotal() { return total; }
    public String getEstado() { return estado; }
}
