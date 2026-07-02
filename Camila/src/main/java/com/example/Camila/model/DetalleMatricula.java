package com.example.Camila.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "detalle_matriculas")
public class DetalleMatricula {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle")
    private Long idDetalle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_matricula", nullable = false)
    private Matricula matricula;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_curso", nullable = false)
    private Curso curso;

    @Column(name = "nota_final", precision = 4, scale = 2)
    private BigDecimal notaFinal;

    @Column(name = "estado_curso", length = 20)
    private String estadoCurso;

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @Column(name = "usuario_creacion", length = 50)
    private String usuarioCreacion;

    @Column(name = "usuario_actualizacion", length = 50)
    private String usuarioActualizacion;

    @PrePersist
    public void prePersist() {
        this.fechaCreacion = LocalDateTime.now();
        if (this.estadoCurso == null) this.estadoCurso = "MATRICULADO";
    }

    @PreUpdate public void preUpdate() { this.fechaActualizacion = LocalDateTime.now(); }

    public Long getIdDetalle() { return idDetalle; }
    public void setIdDetalle(Long v) { this.idDetalle = v; }
    public Matricula getMatricula() { return matricula; }
    public void setMatricula(Matricula v) { this.matricula = v; }
    public Curso getCurso() { return curso; }
    public void setCurso(Curso v) { this.curso = v; }
    public BigDecimal getNotaFinal() { return notaFinal; }
    public void setNotaFinal(BigDecimal v) { this.notaFinal = v; }
    public String getEstadoCurso() { return estadoCurso; }
    public void setEstadoCurso(String v) { this.estadoCurso = v; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime v) { this.fechaCreacion = v; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime v) { this.fechaActualizacion = v; }
    public String getUsuarioCreacion() { return usuarioCreacion; }
    public void setUsuarioCreacion(String v) { this.usuarioCreacion = v; }
    public String getUsuarioActualizacion() { return usuarioActualizacion; }
    public void setUsuarioActualizacion(String v) { this.usuarioActualizacion = v; }
}
