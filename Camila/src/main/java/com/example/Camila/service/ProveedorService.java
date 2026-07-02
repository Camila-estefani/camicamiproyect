package com.example.Camila.service;

import com.example.Camila.dto.ProveedorDTO;
import com.example.Camila.model.Proveedor;
import com.example.Camila.repository.ProveedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProveedorService {

    private final ProveedorRepository repo;

    public ProveedorService(ProveedorRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<ProveedorDTO> listarActivos() {
        return repo.findByActivoTrue().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProveedorDTO> listarTodos() {
        return repo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProveedorDTO buscarPorId(Long id) {
        return toDTO(repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado: " + id)));
    }

    public ProveedorDTO crear(ProveedorDTO dto) {
        if (repo.existsByRuc(dto.getRuc()))
            throw new RuntimeException("Ya existe un proveedor con el RUC: " + dto.getRuc());
        Proveedor p = toEntity(dto);
        p.setUsuarioCreacion("admin");
        return toDTO(repo.save(p));
    }

    public ProveedorDTO actualizar(Long id, ProveedorDTO dto) {
        Proveedor p = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado: " + id));
        p.setRuc(dto.getRuc());
        p.setRazonSocial(dto.getRazonSocial());
        p.setTelefono(dto.getTelefono());
        p.setEmail(dto.getEmail());
        p.setDireccion(dto.getDireccion());
        p.setUsuarioActualizacion("admin");
        return toDTO(repo.save(p));
    }

    public void eliminar(Long id) {
        Proveedor p = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado: " + id));
        p.setActivo(false);
        p.setUsuarioActualizacion("admin");
        repo.save(p);
    }

    private ProveedorDTO toDTO(Proveedor p) {
        return ProveedorDTO.builder()
                .idProveedor(p.getIdProveedor())
                .ruc(p.getRuc())
                .razonSocial(p.getRazonSocial())
                .telefono(p.getTelefono())
                .email(p.getEmail())
                .direccion(p.getDireccion())
                .activo(p.getActivo())
                .fechaCreacion(p.getFechaCreacion())
                .fechaActualizacion(p.getFechaActualizacion())
                .usuarioCreacion(p.getUsuarioCreacion())
                .usuarioActualizacion(p.getUsuarioActualizacion())
                .build();
    }

    private Proveedor toEntity(ProveedorDTO dto) {
        return Proveedor.builder()
                .idProveedor(dto.getIdProveedor())
                .ruc(dto.getRuc())
                .razonSocial(dto.getRazonSocial())
                .telefono(dto.getTelefono())
                .email(dto.getEmail())
                .direccion(dto.getDireccion())
                .build();
    }
}
