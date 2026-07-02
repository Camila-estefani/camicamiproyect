package com.example.Camila.rest;

import com.example.Camila.dto.EstudianteDTO;
import com.example.Camila.service.EstudianteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller - Estudiantes
 * Base URL: /api/estudiantes
 *
 * GET    /api/estudiantes           → listar todos (activos)
 * GET    /api/estudiantes/{id}      → buscar por ID
 * GET    /api/estudiantes/buscar?q= → búsqueda libre (nombre/apellido/DNI)
 * POST   /api/estudiantes           → crear nuevo estudiante
 * PUT    /api/estudiantes/{id}      → actualizar estudiante
 * DELETE /api/estudiantes/{id}      → borrado lógico
 */
@RestController
@RequestMapping("/api/estudiantes")
public class EstudianteController {

    private final EstudianteService service;

    public EstudianteController(EstudianteService service) {
        this.service = service;
    }

    // ── GET /api/estudiantes ───────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<EstudianteDTO>> listarTodos() {
        return ResponseEntity.ok(service.listarTodos());
    }

    // ── GET /api/estudiantes/{id} ──────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<EstudianteDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    // ── GET /api/estudiantes/buscar?q=texto ───────────────────────────────
    @GetMapping("/buscar")
    public ResponseEntity<List<EstudianteDTO>> buscar(@RequestParam String q) {
        return ResponseEntity.ok(service.buscar(q));
    }

    // ── POST /api/estudiantes ─────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<EstudianteDTO> crear(@Valid @RequestBody EstudianteDTO dto) {
        EstudianteDTO creado = service.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // ── PUT /api/estudiantes/{id} ─────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<EstudianteDTO> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody EstudianteDTO dto) {
        return ResponseEntity.ok(service.actualizar(id, dto));
    }

    // ── DELETE /api/estudiantes/{id} (borrado lógico) ─────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
