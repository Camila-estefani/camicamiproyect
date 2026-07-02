package com.example.Camila.service;

import com.example.Camila.dto.EstudianteDTO;
import com.example.Camila.model.Estudiante;
import com.example.Camila.repository.EstudianteRepository;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvValidationException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class EstudianteService {

    private final EstudianteRepository repo;

    public EstudianteService(EstudianteRepository repo) {
        this.repo = repo;
    }

    // ── Listar todos (activos) ─────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<EstudianteDTO> listarTodos() {
        return repo.findAllActivos().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // ── Buscar por ID ──────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public EstudianteDTO buscarPorId(Long id) {
        Estudiante e = repo.findById(id)
                .filter(est -> est.getDeletedAt() == null)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado con id: " + id));
        return toDTO(e);
    }

    // ── Búsqueda libre (nombre / apellido / DNI) ───────────────────────────

    @Transactional(readOnly = true)
    public List<EstudianteDTO> buscar(String q) {
        return repo.buscar(q).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // ── Crear ──────────────────────────────────────────────────────────────

    public EstudianteDTO crear(EstudianteDTO dto) {
        // Validar DNI único
        if (repo.findByDni(dto.getDni()).isPresent()) {
            throw new RuntimeException("Ya existe un estudiante con el DNI: " + dto.getDni());
        }
        // Validar correo único
        if (repo.findByCorreo(dto.getCorreo()).isPresent()) {
            throw new RuntimeException("Ya existe un estudiante con el correo: " + dto.getCorreo());
        }

        Estudiante e = toEntity(dto);
        e.setUsuarioCreacion(dto.getUsuarioCreacion() != null ? dto.getUsuarioCreacion() : "system");
        return toDTO(repo.save(e));
    }

    // ── Actualizar ─────────────────────────────────────────────────────────

    public EstudianteDTO actualizar(Long id, EstudianteDTO dto) {
        Estudiante e = repo.findById(id)
                .filter(est -> est.getDeletedAt() == null)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado con id: " + id));

        // Verificar unicidad de DNI (ignorando el propio registro)
        if (repo.existsByDniAndIdNot(dto.getDni(), id)) {
            throw new RuntimeException("Ya existe otro estudiante con el DNI: " + dto.getDni());
        }
        // Verificar unicidad de correo
        if (repo.existsByCorreoAndIdNot(dto.getCorreo(), id)) {
            throw new RuntimeException("Ya existe otro estudiante con el correo: " + dto.getCorreo());
        }

        e.setDni(dto.getDni());
        e.setNombres(dto.getNombres());
        e.setApellidos(dto.getApellidos());
        e.setCorreo(dto.getCorreo());
        e.setTelefono(dto.getTelefono());
        if (dto.getActivo() != null) e.setActivo(dto.getActivo());
        e.setUsuarioActualizacion(dto.getUsuarioActualizacion() != null ? dto.getUsuarioActualizacion() : "system");

        return toDTO(repo.save(e));
    }

    // ── Borrado lógico ─────────────────────────────────────────────────────

    public void eliminar(Long id) {
        Estudiante e = repo.findById(id)
                .filter(est -> est.getDeletedAt() == null)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado con id: " + id));

        e.setDeletedAt(LocalDateTime.now());
        e.setActivo(false);
        e.setUsuarioActualizacion("system");
        repo.save(e);
    }

    // ── Mapeo entidad ↔ DTO ────────────────────────────────────────────────

    private EstudianteDTO toDTO(Estudiante e) {
        EstudianteDTO dto = new EstudianteDTO();
        dto.setIdEstudiante(e.getIdEstudiante());
        dto.setDni(e.getDni());
        dto.setNombres(e.getNombres());
        dto.setApellidos(e.getApellidos());
        dto.setCorreo(e.getCorreo());
        dto.setTelefono(e.getTelefono());
        dto.setActivo(e.getActivo());
        dto.setDeletedAt(e.getDeletedAt());
        dto.setFechaCreacion(e.getFechaCreacion());
        dto.setFechaActualizacion(e.getFechaActualizacion());
        dto.setUsuarioCreacion(e.getUsuarioCreacion());
        dto.setUsuarioActualizacion(e.getUsuarioActualizacion());
        return dto;
    }

    private Estudiante toEntity(EstudianteDTO dto) {
        Estudiante e = new Estudiante();
        e.setDni(dto.getDni());
        e.setNombres(dto.getNombres());
        e.setApellidos(dto.getApellidos());
        e.setCorreo(dto.getCorreo());
        e.setTelefono(dto.getTelefono());
        return e;
    }
}
