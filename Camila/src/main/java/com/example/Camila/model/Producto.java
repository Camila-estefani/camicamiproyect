package com.example.Camila.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidad Producto - Tabla TRANSACCIONAL (Maestro CRUD principal).
 * Incluye 4 campos de auditoría fecha/hora según criterio de evaluación.
 */
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Long idProducto;

    @Column(name = "codigo", nullable = false, unique = true, length = 50)
    private String codigo;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "descripcion", length = 500)
    private String descripcion;

    @Column(name = "precio", nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "stock", nullable = false)
    private Integer stock;

    @Column(name = "activo")
    private Boolean activo = true;

    /** Relación N:1 con Categoría */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    /** Relación N:1 con Proveedor */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_proveedor", nullable = false)
    private Proveedor proveedor;

    // ── Auditoría (4 campos fecha/hora requeridos) ─
    /** Fecha y hora de creación (no se modifica) */
    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    /** Fecha y hora de última modificación */
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    /** Usuario que insertó el registro */
    @Column(name = "usuario_creacion", length = 50)
    private String usuarioCreacion;

    /** Usuario que realizó la última modificación */
    @Column(name = "usuario_actualizacion", length = 50)
    private String usuarioActualizacion;
    // ──────────────────────────────────────────────

    // ── Constructors ──────────────────────────────

    public Producto() {}

    public Producto(Long idProducto, String codigo, String nombre, String descripcion,
                    BigDecimal precio, Integer stock, Boolean activo,
                    Categoria categoria, Proveedor proveedor,
                    LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion,
                    String usuarioCreacion, String usuarioActualizacion) {
        this.idProducto = idProducto;
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.activo = activo;
        this.categoria = categoria;
        this.proveedor = proveedor;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.usuarioCreacion = usuarioCreacion;
        this.usuarioActualizacion = usuarioActualizacion;
    }

    // ── Getters & Setters ─────────────────────────

    public Long getIdProducto() { return idProducto; }
    public void setIdProducto(Long idProducto) { this.idProducto = idProducto; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public Proveedor getProveedor() { return proveedor; }
    public void setProveedor(Proveedor proveedor) { this.proveedor = proveedor; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    public String getUsuarioCreacion() { return usuarioCreacion; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }

    public String getUsuarioActualizacion() { return usuarioActualizacion; }
    public void setUsuarioActualizacion(String usuarioActualizacion) { this.usuarioActualizacion = usuarioActualizacion; }

    // ── Builder ───────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long idProducto;
        private String codigo;
        private String nombre;
        private String descripcion;
        private BigDecimal precio;
        private Integer stock;
        private Boolean activo;
        private Categoria categoria;
        private Proveedor proveedor;
        private LocalDateTime fechaCreacion;
        private LocalDateTime fechaActualizacion;
        private String usuarioCreacion;
        private String usuarioActualizacion;

        public Builder idProducto(Long idProducto) { this.idProducto = idProducto; return this; }
        public Builder codigo(String codigo) { this.codigo = codigo; return this; }
        public Builder nombre(String nombre) { this.nombre = nombre; return this; }
        public Builder descripcion(String descripcion) { this.descripcion = descripcion; return this; }
        public Builder precio(BigDecimal precio) { this.precio = precio; return this; }
        public Builder stock(Integer stock) { this.stock = stock; return this; }
        public Builder activo(Boolean activo) { this.activo = activo; return this; }
        public Builder categoria(Categoria categoria) { this.categoria = categoria; return this; }
        public Builder proveedor(Proveedor proveedor) { this.proveedor = proveedor; return this; }
        public Builder fechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; return this; }
        public Builder fechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; return this; }
        public Builder usuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; return this; }
        public Builder usuarioActualizacion(String usuarioActualizacion) { this.usuarioActualizacion = usuarioActualizacion; return this; }

        public Producto build() {
            Producto o = new Producto();
            o.idProducto = this.idProducto;
            o.codigo = this.codigo;
            o.nombre = this.nombre;
            o.descripcion = this.descripcion;
            o.precio = this.precio;
            o.stock = this.stock;
            o.activo = this.activo;
            o.categoria = this.categoria;
            o.proveedor = this.proveedor;
            o.fechaCreacion = this.fechaCreacion;
            o.fechaActualizacion = this.fechaActualizacion;
            o.usuarioCreacion = this.usuarioCreacion;
            o.usuarioActualizacion = this.usuarioActualizacion;
            return o;
        }
    }

    // ── equals / hashCode / toString ─────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Producto that = (Producto) o;
        return Objects.equals(idProducto, that.idProducto);
    }

    @Override
    public int hashCode() { return Objects.hash(idProducto); }

    @Override
    public String toString() {
        return "Producto{idProducto=" + idProducto + ", codigo='" + codigo + "', nombre='" + nombre + "'}";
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
