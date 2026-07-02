package com.example.Camila.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class VentaDTO {

    private Long idVenta;

    @NotBlank(message = "El número de comprobante es obligatorio")
    @Size(max = 20)
    private String nroComprobante;

    private String tipoComprobante;

    private LocalDateTime fechaVenta;

    @NotNull(message = "El cliente es obligatorio")
    private Long idCliente;

    private String nombreCliente;   // display

    private BigDecimal subtotal;
    private BigDecimal igv;
    private BigDecimal total;
    private String estado;
    private String observacion;

    private List<DetalleVentaDTO> detalles;

    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private String usuarioCreacion;
    private String usuarioActualizacion;

    // ── Constructors ──────────────────────────────

    public VentaDTO() {}

    public VentaDTO(Long idVenta, String nroComprobante, String tipoComprobante,
                    LocalDateTime fechaVenta, Long idCliente, String nombreCliente,
                    BigDecimal subtotal, BigDecimal igv, BigDecimal total, String estado,
                    String observacion, List<DetalleVentaDTO> detalles,
                    LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion,
                    String usuarioCreacion, String usuarioActualizacion) {
        this.idVenta = idVenta;
        this.nroComprobante = nroComprobante;
        this.tipoComprobante = tipoComprobante;
        this.fechaVenta = fechaVenta;
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.subtotal = subtotal;
        this.igv = igv;
        this.total = total;
        this.estado = estado;
        this.observacion = observacion;
        this.detalles = detalles;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.usuarioCreacion = usuarioCreacion;
        this.usuarioActualizacion = usuarioActualizacion;
    }

    // ── Getters & Setters ─────────────────────────

    public Long getIdVenta() { return idVenta; }
    public void setIdVenta(Long idVenta) { this.idVenta = idVenta; }

    public String getNroComprobante() { return nroComprobante; }
    public void setNroComprobante(String nroComprobante) { this.nroComprobante = nroComprobante; }

    public String getTipoComprobante() { return tipoComprobante; }
    public void setTipoComprobante(String tipoComprobante) { this.tipoComprobante = tipoComprobante; }

    public LocalDateTime getFechaVenta() { return fechaVenta; }
    public void setFechaVenta(LocalDateTime fechaVenta) { this.fechaVenta = fechaVenta; }

    public Long getIdCliente() { return idCliente; }
    public void setIdCliente(Long idCliente) { this.idCliente = idCliente; }

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public BigDecimal getIgv() { return igv; }
    public void setIgv(BigDecimal igv) { this.igv = igv; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public List<DetalleVentaDTO> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleVentaDTO> detalles) { this.detalles = detalles; }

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
        private Long idVenta;
        private String nroComprobante;
        private String tipoComprobante;
        private LocalDateTime fechaVenta;
        private Long idCliente;
        private String nombreCliente;
        private BigDecimal subtotal;
        private BigDecimal igv;
        private BigDecimal total;
        private String estado;
        private String observacion;
        private List<DetalleVentaDTO> detalles;
        private LocalDateTime fechaCreacion;
        private LocalDateTime fechaActualizacion;
        private String usuarioCreacion;
        private String usuarioActualizacion;

        public Builder idVenta(Long idVenta) { this.idVenta = idVenta; return this; }
        public Builder nroComprobante(String nroComprobante) { this.nroComprobante = nroComprobante; return this; }
        public Builder tipoComprobante(String tipoComprobante) { this.tipoComprobante = tipoComprobante; return this; }
        public Builder fechaVenta(LocalDateTime fechaVenta) { this.fechaVenta = fechaVenta; return this; }
        public Builder idCliente(Long idCliente) { this.idCliente = idCliente; return this; }
        public Builder nombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; return this; }
        public Builder subtotal(BigDecimal subtotal) { this.subtotal = subtotal; return this; }
        public Builder igv(BigDecimal igv) { this.igv = igv; return this; }
        public Builder total(BigDecimal total) { this.total = total; return this; }
        public Builder estado(String estado) { this.estado = estado; return this; }
        public Builder observacion(String observacion) { this.observacion = observacion; return this; }
        public Builder detalles(List<DetalleVentaDTO> detalles) { this.detalles = detalles; return this; }
        public Builder fechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; return this; }
        public Builder fechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; return this; }
        public Builder usuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; return this; }
        public Builder usuarioActualizacion(String usuarioActualizacion) { this.usuarioActualizacion = usuarioActualizacion; return this; }

        public VentaDTO build() {
            VentaDTO o = new VentaDTO();
            o.idVenta = this.idVenta;
            o.nroComprobante = this.nroComprobante;
            o.tipoComprobante = this.tipoComprobante;
            o.fechaVenta = this.fechaVenta;
            o.idCliente = this.idCliente;
            o.nombreCliente = this.nombreCliente;
            o.subtotal = this.subtotal;
            o.igv = this.igv;
            o.total = this.total;
            o.estado = this.estado;
            o.observacion = this.observacion;
            o.detalles = this.detalles;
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
        VentaDTO that = (VentaDTO) o;
        return Objects.equals(idVenta, that.idVenta);
    }

    @Override
    public int hashCode() { return Objects.hash(idVenta); }

    @Override
    public String toString() {
        return "VentaDTO{idVenta=" + idVenta + ", nroComprobante='" + nroComprobante + "'}";
    }
}
