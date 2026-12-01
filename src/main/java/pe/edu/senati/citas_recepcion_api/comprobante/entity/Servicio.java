package pe.edu.senati.citas_recepcion_api.comprobante.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;
import java.math.BigDecimal;

@Entity(name = "ComprobanteServicio")
@Immutable
@Table(name = "servicios")
public class Servicio {

    @Id
    private Integer id;

    private BigDecimal costo;

    public Integer getId() { return id; }
    public BigDecimal getCosto() { return costo; }
}