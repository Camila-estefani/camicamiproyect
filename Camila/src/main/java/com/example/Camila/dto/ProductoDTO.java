package com.example.Camila.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * DTO para Producto.
 * Evita exponer la entidad JPA directamente al frontend.
 */
public class ProductoDTO {

    private Long idProducto;

    @NotBlank(message = "El código es obligatorio")
    @Size(max = 50, message = "Máximo 50 caracteres")
    private String codigo;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150, message = "Máximo 150 caracteres")
    private String nombre;

    @Size(max = 500, message = "Máximo 500 caracteres")
    private String descripcion;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    private BigDecimal precio;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock;

    private Boolean activo;

    @NotNull(message = "La categoría es obligatoria")
    private Long idCategoria;

    // Solo para mostrar en la tabla (viene del JOIN)
    private String nombreCategoria;

    // ── Auditoría ──────────────────────────────────
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private String usuarioCreacion;
    private String usuarioActualizacion;
    // ───────────────────────────────────────────────

    // ── Constructors ──────────────────────────────

    public ProductoDTO() {}

    public ProductoDTO(Long idProducto, String codigo, String nombre, String descripcion,
                       BigDecimal precio, Integer stock, Boolean activo, Long idCategoria,
                       String nombreCategoria, LocalDateTime fechaCreacion,
                       LocalDateTime fechaActualizacion, String usuarioCreacion,
                       String usuarioActualizacion) {
        this.idProducto = idProducto;
        this.codigo = codigo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.activo = activo;
        this.idCategoria = idCategoria;
        this.nombreCategoria = nombreCategoria;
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

    public Long getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Long idCategoria) { this.idCategoria = idCategoria; }

    public String getNombreCategoria() { return nombreCategoria; }
    public void setNombreCategoria(String nombreCategoria) { this.nombreCategoria = nombreCategoria; }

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
        private Long idCategoria;
        private String nombreCategoria;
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
        public Builder idCategoria(Long idCategoria) { this.idCategoria = idCategoria; return this; }
        public Builder nombreCategoria(String nombreCategoria) { this.nombreCategoria = nombreCategoria; return this; }
        public Builder fechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; return this; }
        public Builder fechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; return this; }
        public Builder usuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; return this; }
        public Builder usuarioActualizacion(String usuarioActualizacion) { this.usuarioActualizacion = usuarioActualizacion; return this; }

        public ProductoDTO build() {
            ProductoDTO o = new ProductoDTO();
            o.idProducto = this.idProducto;
            o.codigo = this.codigo;
            o.nombre = this.nombre;
            o.descripcion = this.descripcion;
            o.precio = this.precio;
            o.stock = this.stock;
            o.activo = this.activo;
            o.idCategoria = this.idCategoria;
            o.nombreCategoria = this.nombreCategoria;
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
        ProductoDTO that = (ProductoDTO) o;
        return Objects.equals(idProducto, that.idProducto);
    }

    @Override
    public int hashCode() { return Objects.hash(idProducto); }

    @Override
    public String toString() {
        return "ProductoDTO{idProducto=" + idProducto + ", codigo='" + codigo + "', nombre='" + nombre + "'}";
    }
}
