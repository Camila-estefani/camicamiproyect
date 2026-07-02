package com.example.Camila.service;

import com.example.Camila.dto.CategoriaDTO;
import com.example.Camila.model.Categoria;
import com.example.Camila.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Lógica de negocio para Categorías.
 */
@Service
@Transactional
public class CategoriaService {

    private final CategoriaRepository repo;

    public CategoriaService(CategoriaRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<CategoriaDTO> listarActivas() {
        return repo.findByActivoTrue().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CategoriaDTO> listarTodas() {
        return repo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoriaDTO buscarPorId(Long id) {
        return toDTO(repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada: " + id)));
    }

    public CategoriaDTO crear(CategoriaDTO dto) {
        if (repo.existsByNombreIgnoreCase(dto.getNombre()))
            throw new RuntimeException("Ya existe una categoría con ese nombre");
        Categoria c = toEntity(dto);
        c.setUsuarioCreacion("admin"); // En prod vendría del token JWT
        return toDTO(repo.save(c));
    }

    public CategoriaDTO actualizar(Long id, CategoriaDTO dto) {
        Categoria c = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada: " + id));
        c.setNombre(dto.getNombre());
        c.setDescripcion(dto.getDescripcion());
        c.setUsuarioActualizacion("admin");
        return toDTO(repo.save(c));
    }

    /** Eliminación lógica: solo desactiva el registro */
    public void eliminar(Long id) {
        Categoria c = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada: " + id));
        c.setActivo(false);
        c.setUsuarioActualizacion("admin");
        repo.save(c);
    }

    // ── Mapeos ─────────────────────────────────────
    private CategoriaDTO toDTO(Categoria c) {
        return CategoriaDTO.builder()
                .idCategoria(c.getIdCategoria())
                .nombre(c.getNombre())
                .descripcion(c.getDescripcion())
                .activo(c.getActivo())
                .fechaCreacion(c.getFechaCreacion())
                .fechaActualizacion(c.getFechaActualizacion())
                .usuarioCreacion(c.getUsuarioCreacion())
                .usuarioActualizacion(c.getUsuarioActualizacion())
                .build();
    }

    private Categoria toEntity(CategoriaDTO dto) {
        return Categoria.builder()
                .idCategoria(dto.getIdCategoria())
                .nombre(dto.getNombre())
                .descripcion(dto.getDescripcion())
                .build();
    }
}
