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
@Table(name = "pagos")
public class Pago {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "comprobante_id", nullable = false)
    private Long comprobanteId;
    @Column(nullable = false, length = 10)
    private String metodo;
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal monto;
    @Column(nullable = false)
    private LocalDateTime fecha;
    @Column(name = "nro_operacion", length = 30)
    private String nroOperacion;

    protected Pago() {
    }
}
