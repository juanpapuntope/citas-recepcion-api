package pe.edu.senati.citas_recepcion_api.comun.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "recepcionistas")
public class Recepcionista {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false, unique = true)
    private Long usuarioId;

    @Column(nullable = false, length = 60)
    private String nombres;

    @Column(nullable = false, length = 60)
    private String apellidos;

    @Column(nullable = false, length = 8)
    private String dni;

    @Column(length = 15)
    private String telefono;

    @Column(nullable = false, length = 10)
    private String turno;

    protected Recepcionista() {
    }

    public Long getId() { return id; }
    public Long getUsuarioId() { return usuarioId; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public String getTurno() { return turno; }
}
