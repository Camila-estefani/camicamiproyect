package com.example.Camila.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

public class ClienteDTO {

    private Long idCliente;

    @NotBlank(message = "El tipo de documento es obligatorio")
    @Size(max = 10)
    private String tipoDocumento;

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(max = 20)
    private String nroDocumento;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100)
    private String nombre;

    @Size(max = 100)
    private String apellido;

    @Size(max = 20)
    private String telefono;

    @Size(max = 100)
    private String email;

    @Size(max = 200)
    private String direccion;

    private Boolean activo;

    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private String usuarioCreacion;
    private String usuarioActualizacion;

    // ── Constructors ──────────────────────────────

    public ClienteDTO() {}

    public ClienteDTO(Long idCliente, String tipoDocumento, String nroDocumento, String nombre,
                      String apellido, String telefono, String email, String direccion,
                      Boolean activo, LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion,
                      String usuarioCreacion, String usuarioActualizacion) {
        this.idCliente = idCliente;
        this.tipoDocumento = tipoDocumento;
        this.nroDocumento = nroDocumento;
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.email = email;
        this.direccion = direccion;
        this.activo = activo;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.usuarioCreacion = usuarioCreacion;
        this.usuarioActualizacion = usuarioActualizacion;
    }

    // ── Getters & Setters ─────────────────────────

    public Long getIdCliente() { return idCliente; }
    public void setIdCliente(Long idCliente) { this.idCliente = idCliente; }

    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }

    public String getNroDocumento() { return nroDocumento; }
    public void setNroDocumento(String nroDocumento) { this.nroDocumento = nroDocumento; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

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

    // ── Builder ───────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long idCliente;
        private String tipoDocumento;
        private String nroDocumento;
        private String nombre;
        private String apellido;
        private String telefono;
        private String email;
        private String direccion;
        private Boolean activo;
        private LocalDateTime fechaCreacion;
        private LocalDateTime fechaActualizacion;
        private String usuarioCreacion;
        private String usuarioActualizacion;

        public Builder idCliente(Long idCliente) { this.idCliente = idCliente; return this; }
        public Builder tipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; return this; }
        public Builder nroDocumento(String nroDocumento) { this.nroDocumento = nroDocumento; return this; }
        public Builder nombre(String nombre) { this.nombre = nombre; return this; }
        public Builder apellido(String apellido) { this.apellido = apellido; return this; }
        public Builder telefono(String telefono) { this.telefono = telefono; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder direccion(String direccion) { this.direccion = direccion; return this; }
        public Builder activo(Boolean activo) { this.activo = activo; return this; }
        public Builder fechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; return this; }
        public Builder fechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; return this; }
        public Builder usuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; return this; }
        public Builder usuarioActualizacion(String usuarioActualizacion) { this.usuarioActualizacion = usuarioActualizacion; return this; }

        public ClienteDTO build() {
            ClienteDTO o = new ClienteDTO();
            o.idCliente = this.idCliente;
            o.tipoDocumento = this.tipoDocumento;
            o.nroDocumento = this.nroDocumento;
            o.nombre = this.nombre;
            o.apellido = this.apellido;
            o.telefono = this.telefono;
            o.email = this.email;
            o.direccion = this.direccion;
            o.activo = this.activo;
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
        ClienteDTO that = (ClienteDTO) o;
        return Objects.equals(idCliente, that.idCliente);
    }

    @Override
    public int hashCode() { return Objects.hash(idCliente); }

    @Override
    public String toString() {
        return "ClienteDTO{idCliente=" + idCliente + ", nombre='" + nombre + "'}";
    }
}
