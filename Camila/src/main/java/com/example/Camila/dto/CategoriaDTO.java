package com.example.Camila.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * DTO para Categoria.
 * Tabla maestra del sistema.
 */
public class CategoriaDTO {

    private Long idCategoria;

    @NotBlank(message = "El nombre de la categoría es obligatorio")
    @Size(max = 100, message = "Máximo 100 caracteres")
    private String nombre;

    @Size(max = 255, message = "Máximo 255 caracteres")
    private String descripcion;

    private Boolean activo;

    // ── Auditoría ──────────────────────────────────
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private String usuarioCreacion;
    private String usuarioActualizacion;
    // ───────────────────────────────────────────────

    // ── Constructors ──────────────────────────────

    public CategoriaDTO() {}

    public CategoriaDTO(Long idCategoria, String nombre, String descripcion, Boolean activo,
                        LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion,
                        String usuarioCreacion, String usuarioActualizacion) {
        this.idCategoria = idCategoria;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.activo = activo;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.usuarioCreacion = usuarioCreacion;
        this.usuarioActualizacion = usuarioActualizacion;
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

        public Builder idCategoria(Long idCategoria) { this.idCategoria = idCategoria; return this; }
        public Builder nombre(String nombre) { this.nombre = nombre; return this; }
        public Builder descripcion(String descripcion) { this.descripcion = descripcion; return this; }
        public Builder activo(Boolean activo) { this.activo = activo; return this; }
        public Builder fechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; return this; }
        public Builder fechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; return this; }
        public Builder usuarioCreacion(String usuarioCreacion) { this.usuarioCreacion = usuarioCreacion; return this; }
        public Builder usuarioActualizacion(String usuarioActualizacion) { this.usuarioActualizacion = usuarioActualizacion; return this; }

        public CategoriaDTO build() {
            CategoriaDTO o = new CategoriaDTO();
            o.idCategoria = this.idCategoria;
            o.nombre = this.nombre;
            o.descripcion = this.descripcion;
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
        CategoriaDTO that = (CategoriaDTO) o;
        return Objects.equals(idCategoria, that.idCategoria) && Objects.equals(nombre, that.nombre);
    }

    @Override
    public int hashCode() { return Objects.hash(idCategoria, nombre); }

    @Override
    public String toString() {
        return "CategoriaDTO{idCategoria=" + idCategoria + ", nombre='" + nombre + "'}";
    }
}
