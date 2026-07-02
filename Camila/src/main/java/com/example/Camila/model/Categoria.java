package com.example.Camila.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Entidad Categoria - Tabla MAESTRA.
 * Cada producto pertenece a una categoría.
 */
@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    private Long idCategoria;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "descripcion", length = 255)
    private String descripcion;

    @Column(name = "activo")
    private Boolean activo = true;

    // ── Auditoría (4 campos fecha/hora) ───────────
    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @Column(name = "usuario_creacion", length = 50)
    private String usuarioCreacion;

    @Column(name = "usuario_actualizacion", length = 50)
    private String usuarioActualizacion;
    // ──────────────────────────────────────────────

    @OneToMany(mappedBy = "categoria", fetch = FetchType.LAZY)
    private List<Producto> productos;

    // ── Constructors ──────────────────────────────

    public Categoria() {}

    public Categoria(Long idCategoria, String nombre, String descripcion, Boolean activo,
                     LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion,
                     String usuarioCreacion, String usuarioActualizacion,
                     List<Producto> productos) {
        this.idCategoria = idCategoria;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.activo = activo;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.usuarioCreacion = usuarioCreacion;
        this.usuarioActualizacion = usuarioActualizacion;
        this.productos = productos;
    }

    // ── Getters & Setters ─────────────────────────

    public Long getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Long idCategoria) { this.idCategoria = idCategoria; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    public String getUsuarioCreacion() { return usuarioCreacion; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }

    public String getUsuarioActualizacion() { return usuarioActualizacion; }
    public void setUsuarioActualizacion(String usuarioActualizacion) { this.usuarioActualizacion = usuarioActualizacion; }

    public List<Producto> getProductos() { return productos; }
    public void setProductos(List<Producto> productos) { this.productos = productos; }

    // ── Builder ───────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long idCategoria;
        private String nombre;
        private String descripcion;
        private Boolean activo;
        private LocalDateTime fechaCreacion;
        private LocalDateTime fechaActualizacion;
        private String usuarioCreacion;
        private String usuarioActualizacion;
        private List<Producto> productos;

        public Builder idCategoria(Long idCategoria) { this.idCategoria = idCategoria; return this; }
        public Builder nombre(String nombre) { this.nombre = nombre; return this; }
        public Builder descripcion(String descripcion) { this.descripcion = descripcion; return this; }
        public Builder activo(Boolean activo) { this.activo = activo; return this; }
        public Builder fechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; return this; }
        public Builder fechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; return this; }
        public Builder usuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; return this; }
        public Builder usuarioActualizacion(String usuarioActualizacion) { this.usuarioActualizacion = usuarioActualizacion; return this; }
        public Builder productos(List<Producto> productos) { this.productos = productos; return this; }

        public Categoria build() {
            Categoria o = new Categoria();
            o.idCategoria = this.idCategoria;
            o.nombre = this.nombre;
            o.descripcion = this.descripcion;
            o.activo = this.activo;
            o.fechaCreacion = this.fechaCreacion;
            o.fechaActualizacion = this.fechaActualizacion;
            o.usuarioCreacion = this.usuarioCreacion;
            o.usuarioActualizacion = this.usuarioActualizacion;
            o.productos = this.productos;
            return o;
        }
    }

    // ── equals / hashCode / toString ─────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Categoria that = (Categoria) o;
        return Objects.equals(idCategoria, that.idCategoria);
    }

    @Override
    public int hashCode() { return Objects.hash(idCategoria); }

    @Override
    public String toString() {
        return "Categoria{idCategoria=" + idCategoria + ", nombre='" + nombre + "', activo=" + activo + "}";
    }

    // ── JPA Lifecycle ─────────────────────────────

    @PrePersist
    public void prePersist() {
        this.fechaCreacion = LocalDateTime.now();
        this.activo = true;
    }

    @PreUpdate
    public void preUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }
}
