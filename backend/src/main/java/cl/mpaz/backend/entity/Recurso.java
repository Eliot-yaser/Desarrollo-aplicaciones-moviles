package cl.mpaz.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "recursos")
public class Recurso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(nullable = false)
    private Integer asignaturaId;

    @Column(length = 100)
    private String unidad;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "autor_id", nullable = false)
    private Usuario autor;

    @Column(nullable = false, length = 20)
    private String estado = "PENDIENTE";

    @Column(columnDefinition = "TEXT")
    private String observacionUtp = "";

    @Column(nullable = false)
    private Long fechaCreacion;

    @Column(nullable = false, length = 255)
    private String nombreArchivo;

    @Column(nullable = false, length = 100)
    private String tipoArchivo;

    @Lob
    @Column(nullable = false, columnDefinition = "LONGBLOB")
    private byte[] archivo;

    public Recurso() {
    }

    // Constructor compatible con registros anteriores.
    public Recurso(
            String titulo,
            String descripcion,
            Integer asignaturaId,
            Usuario autor,
            String estado,
            String nombreArchivo,
            String tipoArchivo,
            byte[] archivo) {

        this(
                titulo,
                descripcion,
                asignaturaId,
                null,
                autor,
                estado,
                nombreArchivo,
                tipoArchivo,
                archivo
        );
    }

    // Constructor con unidad de aprendizaje.
    public Recurso(
            String titulo,
            String descripcion,
            Integer asignaturaId,
            String unidad,
            Usuario autor,
            String estado,
            String nombreArchivo,
            String tipoArchivo,
            byte[] archivo) {

        this.titulo = titulo;
        this.descripcion = descripcion;
        this.asignaturaId = asignaturaId;
        this.unidad = unidad;
        this.autor = autor;
        this.estado = estado;
        this.nombreArchivo = nombreArchivo;
        this.tipoArchivo = tipoArchivo;
        this.archivo = archivo;
    }

    @PrePersist
    protected void antesDeGuardar() {
        if (fechaCreacion == null) {
            fechaCreacion = System.currentTimeMillis();
        }
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Integer getAsignaturaId() {
        return asignaturaId;
    }

    public String getUnidad() {
        return unidad;
    }

    public Usuario getAutor() {
        return autor;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservacionUtp() {
        return observacionUtp;
    }

    public void setObservacionUtp(String observacionUtp) {
        this.observacionUtp = observacionUtp;
    }

    public Long getFechaCreacion() {
        return fechaCreacion;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public String getTipoArchivo() {
        return tipoArchivo;
    }

    public byte[] getArchivo() {
        return archivo;
    }
}