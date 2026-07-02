package com.example.Camila.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "matriculas")
public class Matricula {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_matricula")
    private Long idMatricula;

    @Column(name = "nro_matricula", nullable = false, unique = true, length = 20)
    private String nroMatricula;

    @Column(name = "periodo", nullable = false, length = 20)
    private String periodo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_estudiante", nullable = false)
    private Estudiante estudiante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_carrera", nullable = false)
    private Carrera carrera;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_promotor", nullable = false)
    private Promotor promotor;

    @Column(name = "fecha_matricula")
    private LocalDateTime fechaMatricula;

    @Column(name = "estado", length = 20)
    private String estado;

    @Column(name = "observacion", length = 300)
    private String observacion;

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @Column(name = "usuario_creacion", length = 50)
    private String usuarioCreacion;

    @Column(name = "usuario_actualizacion", length = 50)
    private String usuarioActualizacion;

    @OneToMany(mappedBy = "matricula", fetch = FetchType.LAZY)
    private List<DetalleMatricula> detalles;

    @PrePersist
    public void prePersist() {
        this.fechaCreacion = LocalDateTime.now();
        if (this.fechaMatricula == null) this.fechaMatricula = LocalDateTime.now();
        if (this.estado == null) this.estado = "ACTIVA";
    }

    @PreUpdate public void preUpdate() { this.fechaActualizacion = LocalDateTime.now(); }

    public Long getIdMatricula() { return idMatricula; }
    public void setIdMatricula(Long v) { this.idMatricula = v; }
    public String getNroMatricula() { return nroMatricula; }
    public void setNroMatricula(String v) { this.nroMatricula = v; }
    public String getPeriodo() { return periodo; }
    public void setPeriodo(String v) { this.periodo = v; }
    public Estudiante getEstudiante() { return estudiante; }
    public void setEstudiante(Estudiante v) { this.estudiante = v; }
    public Carrera getCarrera() { return carrera; }
    public void setCarrera(Carrera v) { this.carrera = v; }
    public Promotor getPromotor() { return promotor; }
    public void setPromotor(Promotor v) { this.promotor = v; }
    public LocalDateTime getFechaMatricula() { return fechaMatricula; }
    public void setFechaMatricula(LocalDateTime v) { this.fechaMatricula = v; }
    public String getEstado() { return estado; }
    public void setEstado(String v) { this.estado = v; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String v) { this.observacion = v; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime v) { this.fechaCreacion = v; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime v) { this.fechaActualizacion = v; }
    public String getUsuarioCreacion() { return usuarioCreacion; }
    public void setUsuarioCreacion(String v) { this.usuarioCreacion = v; }
    public String getUsuarioActualizacion() { return usuarioActualizacion; }
    public void setUsuarioActualizacion(String v) { this.usuarioActualizacion = v; }
    public List<DetalleMatricula> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleMatricula> v) { this.detalles = v; }
}
