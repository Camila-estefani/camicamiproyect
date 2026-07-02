package com.example.Camila.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "proveedores")
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_proveedor")
    private Long idProveedor;

    @Column(name = "ruc", nullable = false, unique = true, length = 20)
    private String ruc;

    @Column(name = "razon_social", nullable = false, length = 150)
    private String razonSocial;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "email", length = 100)
    private String email;

    @Column(name = "direccion", length = 200)
    private String direccion;

    @Column(name = "activo")
    private Boolean activo = true;

    @Column(name = "fecha_creacion", updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @Column(name = "usuario_creacion", length = 50)
    private String usuarioCreacion;

    @Column(name = "usuario_actualizacion", length = 50)
    private String usuarioActualizacion;

    @OneToMany(mappedBy = "proveedor", fetch = FetchType.LAZY)
    private List<Producto> productos;

    // ── Constructors ──────────────────────────────

    public Proveedor() {}

    public Proveedor(Long idProveedor, String ruc, String razonSocial, String telefono,
                     String email, String direccion, Boolean activo,
                     LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion,
                     String usuarioCreacion, String usuarioActualizacion, List<Producto> productos) {
        this.idProveedor = idProveedor;
        this.ruc = ruc;
        this.razonSocial = razonSocial;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
        this.activo = activo;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.usuarioCreacion = usuarioCreacion;
        this.usuarioActualizacion = usuarioActualizacion;
        this.productos = productos;
    }

    // ── Getters & Setters ─────────────────────────

    public Long getIdProveedor() { return idProveedor; }
    public void setIdProveedor(Long idProveedor) { this.idProveedor = idProveedor; }

    public String getRuc() { return ruc; }
    public void setRuc(String ruc) { this.ruc = ruc; }

    public String getRazonSocial() { return razonSocial; }
    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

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
        private Long idProveedor;
        private String ruc;
        private String razonSocial;
        private String telefono;
        private String email;
        private String direccion;
        private Boolean activo;
        private LocalDateTime fechaCreacion;
        private LocalDateTime fechaActualizacion;
        private String usuarioCreacion;
        private String usuarioActualizacion;
        private List<Producto> productos;

        public Builder idProveedor(Long idProveedor) { this.idProveedor = idProveedor; return this; }
        public Builder ruc(String ruc) { this.ruc = ruc; return this; }
        public Builder razonSocial(String razonSocial) { this.razonSocial = razonSocial; return this; }
        public Builder telefono(String telefono) { this.telefono = telefono; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder direccion(String direccion) { this.direccion = direccion; return this; }
        public Builder activo(Boolean activo) { this.activo = activo; return this; }
        public Builder fechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; return this; }
        public Builder fechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; return this; }
        public Builder usuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; return this; }
        public Builder usuarioActualizacion(String usuarioActualizacion) { this.usuarioActualizacion = usuarioActualizacion; return this; }
        public Builder productos(List<Producto> productos) { this.productos = productos; return this; }

        public Proveedor build() {
            Proveedor o = new Proveedor();
            o.idProveedor = this.idProveedor;
            o.ruc = this.ruc;
            o.razonSocial = this.razonSocial;
            o.telefono = this.telefono;
            o.email = this.email;
            o.direccion = this.direccion;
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
        Proveedor that = (Proveedor) o;
        return Objects.equals(idProveedor, that.idProveedor);
    }

    @Override
    public int hashCode() { return Objects.hash(idProveedor); }

    @Override
    public String toString() {
        return "Proveedor{idProveedor=" + idProveedor + ", ruc='" + ruc + "', razonSocial='" + razonSocial + "'}";
    }

    // ── JPA Lifecycle ─────────────────────────────

    @PrePersist
    public void prePersist() { this.fechaCreacion = LocalDateTime.now(); this.activo = true; }

    @PreUpdate
    public void preUpdate() { this.fechaActualizacion = LocalDateTime.now(); }
}
