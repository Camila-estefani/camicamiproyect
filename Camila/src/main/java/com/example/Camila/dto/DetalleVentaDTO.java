package com.example.Camila.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class DetalleVentaDTO {

    private Long idDetalle;

    private Long idVenta;

    @NotNull(message = "El producto es obligatorio")
    private Long idProducto;

    private String nombreProducto;  // display

    @NotNull
    @Min(1)
    private Integer cantidad;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal precioUnitario;

    private BigDecimal descuento;
    private BigDecimal subtotal;

    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private String usuarioCreacion;
    private String usuarioActualizacion;

    // ── Constructors ──────────────────────────────

    public DetalleVentaDTO() {}

    public DetalleVentaDTO(Long idDetalle, Long idVenta, Long idProducto, String nombreProducto,
                           Integer cantidad, BigDecimal precioUnitario, BigDecimal descuento,
                           BigDecimal subtotal, LocalDateTime fechaCreacion,
                           LocalDateTime fechaActualizacion, String usuarioCreacion,
                           String usuarioActualizacion) {
        this.idDetalle = idDetalle;
        this.idVenta = idVenta;
        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.descuento = descuento;
        this.subtotal = subtotal;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.usuarioCreacion = usuarioCreacion;
        this.usuarioActualizacion = usuarioActualizacion;
    }

    // ── Getters & Setters ─────────────────────────

    public Long getIdDetalle() { return idDetalle; }
    public void setIdDetalle(Long idDetalle) { this.idDetalle = idDetalle; }

    public Long getIdVenta() { return idVenta; }
    public void setIdVenta(Long idVenta) { this.idVenta = idVenta; }

    public Long getIdProducto() { return idProducto; }
    public void setIdProducto(Long idProducto) { this.idProducto = idProducto; }

    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }

    public BigDecimal getDescuento() { return descuento; }
    public void setDescuento(BigDecimal descuento) { this.descuento = descuento; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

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
        private Long idDetalle;
        private Long idVenta;
        private Long idProducto;
        private String nombreProducto;
        private Integer cantidad;
        private BigDecimal precioUnitario;
        private BigDecimal descuento;
        private BigDecimal subtotal;
        private LocalDateTime fechaCreacion;
        private LocalDateTime fechaActualizacion;
        private String usuarioCreacion;
        private String usuarioActualizacion;

        public Builder idDetalle(Long idDetalle) { this.idDetalle = idDetalle; return this; }
        public Builder idVenta(Long idVenta) { this.idVenta = idVenta; return this; }
        public Builder idProducto(Long idProducto) { this.idProducto = idProducto; return this; }
        public Builder nombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; return this; }
        public Builder cantidad(Integer cantidad) { this.cantidad = cantidad; return this; }
        public Builder precioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; return this; }
        public Builder descuento(BigDecimal descuento) { this.descuento = descuento; return this; }
        public Builder subtotal(BigDecimal subtotal) { this.subtotal = subtotal; return this; }
        public Builder fechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; return this; }
        public Builder fechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; return this; }
        public Builder usuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; return this; }
        public Builder usuarioActualizacion(String usuarioActualizacion) { this.usuarioActualizacion = usuarioActualizacion; return this; }

        public DetalleVentaDTO build() {
            DetalleVentaDTO o = new DetalleVentaDTO();
            o.idDetalle = this.idDetalle;
            o.idVenta = this.idVenta;
            o.idProducto = this.idProducto;
            o.nombreProducto = this.nombreProducto;
            o.cantidad = this.cantidad;
            o.precioUnitario = this.precioUnitario;
            o.descuento = this.descuento;
            o.subtotal = this.subtotal;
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
        DetalleVentaDTO that = (DetalleVentaDTO) o;
        return Objects.equals(idDetalle, that.idDetalle);
    }

    @Override
    public int hashCode() { return Objects.hash(idDetalle); }

    @Override
    public String toString() {
        return "DetalleVentaDTO{idDetalle=" + idDetalle + ", idProducto=" + idProducto + ", cantidad=" + cantidad + "}";
    }
}
