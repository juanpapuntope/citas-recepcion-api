package pe.edu.senati.citas_recepcion_api.comun.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "servicios")
public class Servicio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String titulo;

    @Column(length = 255)
    private String descripcion;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal costo;

    @Column(nullable = false)
    private Integer duracion;

    @Column(length = 255)
    private String foto;

    @Column(nullable = false)
    private Boolean activo;

    protected Servicio() {
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
}
