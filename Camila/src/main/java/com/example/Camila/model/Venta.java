package com.example.Camila.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "ventas")
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_venta")
    private Long idVenta;

    @Column(name = "nro_comprobante", nullable = false, unique = true, length = 20)
    private String nroComprobante;

    @Column(name = "tipo_comprobante", length = 20)
    private String tipoComprobante;

    @Column(name = "fecha_venta")
    private LocalDateTime fechaVenta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @Column(name = "subtotal", precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "igv", precision = 10, scale = 2)
    private BigDecimal igv;

    @Column(name = "total", precision = 10, scale = 2)
    private BigDecimal total;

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

    @OneToMany(mappedBy = "venta", fetch = FetchType.LAZY)
    private List<DetalleVenta> detalles;

    // ── Constructors ──────────────────────────────

    public Venta() {}

    public Venta(Long idVenta, String nroComprobante, String tipoComprobante,
                 LocalDateTime fechaVenta, Cliente cliente, BigDecimal subtotal,
                 BigDecimal igv, BigDecimal total, String estado, String observacion,
                 LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion,
                 String usuarioCreacion, String usuarioActualizacion, List<DetalleVenta> detalles) {
        this.idVenta = idVenta;
        this.nroComprobante = nroComprobante;
        this.tipoComprobante = tipoComprobante;
        this.fechaVenta = fechaVenta;
        this.cliente = cliente;
        this.subtotal = subtotal;
        this.igv = igv;
        this.total = total;
        this.estado = estado;
        this.observacion = observacion;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.usuarioCreacion = usuarioCreacion;
        this.usuarioActualizacion = usuarioActualizacion;
        this.detalles = detalles;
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

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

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

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    public String getUsuarioCreacion() { return usuarioCreacion; }
    public void setUsuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; }

    public String getUsuarioActualizacion() { return usuarioActualizacion; }
    public void setUsuarioActualizacion(String usuarioActualizacion) { this.usuarioActualizacion = usuarioActualizacion; }

    public List<DetalleVenta> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleVenta> detalles) { this.detalles = detalles; }

    // ── Builder ───────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long idVenta;
        private String nroComprobante;
        private String tipoComprobante;
        private LocalDateTime fechaVenta;
        private Cliente cliente;
        private BigDecimal subtotal;
        private BigDecimal igv;
        private BigDecimal total;
        private String estado;
        private String observacion;
        private LocalDateTime fechaCreacion;
        private LocalDateTime fechaActualizacion;
        private String usuarioCreacion;
        private String usuarioActualizacion;
        private List<DetalleVenta> detalles;

        public Builder idVenta(Long idVenta) { this.idVenta = idVenta; return this; }
        public Builder nroComprobante(String nroComprobante) { this.nroComprobante = nroComprobante; return this; }
        public Builder tipoComprobante(String tipoComprobante) { this.tipoComprobante = tipoComprobante; return this; }
        public Builder fechaVenta(LocalDateTime fechaVenta) { this.fechaVenta = fechaVenta; return this; }
        public Builder cliente(Cliente cliente) { this.cliente = cliente; return this; }
        public Builder subtotal(BigDecimal subtotal) { this.subtotal = subtotal; return this; }
        public Builder igv(BigDecimal igv) { this.igv = igv; return this; }
        public Builder total(BigDecimal total) { this.total = total; return this; }
        public Builder estado(String estado) { this.estado = estado; return this; }
        public Builder observacion(String observacion) { this.observacion = observacion; return this; }
        public Builder fechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; return this; }
        public Builder fechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; return this; }
        public Builder usuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; return this; }
        public Builder usuarioActualizacion(String usuarioActualizacion) { this.usuarioActualizacion = usuarioActualizacion; return this; }
        public Builder detalles(List<DetalleVenta> detalles) { this.detalles = detalles; return this; }

        public Venta build() {
            Venta o = new Venta();
            o.idVenta = this.idVenta;
            o.nroComprobante = this.nroComprobante;
            o.tipoComprobante = this.tipoComprobante;
            o.fechaVenta = this.fechaVenta;
            o.cliente = this.cliente;
            o.subtotal = this.subtotal;
            o.igv = this.igv;
            o.total = this.total;
            o.estado = this.estado;
            o.observacion = this.observacion;
            o.fechaCreacion = this.fechaCreacion;
            o.fechaActualizacion = this.fechaActualizacion;
            o.usuarioCreacion = this.usuarioCreacion;
            o.usuarioActualizacion = this.usuarioActualizacion;
            o.detalles = this.detalles;
            return o;
        }
    }

    // ── equals / hashCode / toString ─────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Venta that = (Venta) o;
        return Objects.equals(idVenta, that.idVenta);
    }

    @Override
    public int hashCode() { return Objects.hash(idVenta); }

    @Override
    public String toString() {
        return "Venta{idVenta=" + idVenta + ", nroComprobante='" + nroComprobante + "', estado='" + estado + "'}";
    }

    // ── JPA Lifecycle ─────────────────────────────

    @PrePersist
    public void prePersist() {
        this.fechaCreacion = LocalDateTime.now();
        if (this.fechaVenta == null) this.fechaVenta = LocalDateTime.now();
        if (this.estado == null) this.estado = "PENDIENTE";
        if (this.tipoComprobante == null) this.tipoComprobante = "BOLETA";
    }

    @PreUpdate
    public void preUpdate() { this.fechaActualizacion = LocalDateTime.now(); }
}
