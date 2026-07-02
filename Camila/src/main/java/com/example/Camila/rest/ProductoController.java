package com.example.Camila.rest;

import com.example.Camila.dto.ProductoDTO;
import com.example.Camila.service.ExportService;
import com.example.Camila.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * REST Controller - Productos
 * Base URL: /api/productos
 * CRUD + importar CSV + exportar PDF/Excel
 */
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService service;
    private final ExportService exportService;

    public ProductoController(ProductoService service, ExportService exportService) {
        this.service = service;
        this.exportService = exportService;
    }

    // ── CRUD ───────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<ProductoDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /** Filtro de búsqueda: GET /api/productos/buscar?termino=samsung */
    @GetMapping("/buscar")
    public ResponseEntity<List<ProductoDTO>> buscar(@RequestParam String termino) {
        return ResponseEntity.ok(service.buscar(termino));
    }

    @PostMapping
    public ResponseEntity<ProductoDTO> crear(@Valid @RequestBody ProductoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductoDTO> actualizar(@PathVariable Long id,
                                                   @Valid @RequestBody ProductoDTO dto) {
        return ResponseEntity.ok(service.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // ── Importar CSV ───────────────────────────────

    /**
     * POST /api/productos/importar-csv
     * Body: form-data, key="archivo", value=archivo.csv
     */
    @PostMapping("/importar-csv")
    public ResponseEntity<Map<String, Object>> importarCSV(@RequestParam("archivo") MultipartFile archivo) {
        try {
            List<String> errores = service.importarDesdeCSV(archivo);
            String msg = errores.isEmpty() ? "Importación exitosa" : "Importación con errores";
            return ResponseEntity.ok(Map.of("mensaje", msg, "errores", errores));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("mensaje", "Error: " + e.getMessage()));
        }
    }

    // ── Exportar ───────────────────────────────────

    /** GET /api/productos/exportar/excel → descarga .xlsx */
    @GetMapping("/exportar/excel")
    public ResponseEntity<byte[]> exportarExcel() throws Exception {
        byte[] data = exportService.exportarExcel();
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        h.setContentDisposition(ContentDisposition.attachment().filename("productos.xlsx").build());
        return ResponseEntity.ok().headers(h).body(data);
    }

    /** GET /api/productos/exportar/pdf → descarga .pdf */
    @GetMapping("/exportar/pdf")
    public ResponseEntity<byte[]> exportarPDF() throws Exception {
        byte[] data = exportService.exportarPDF();
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_PDF);
        h.setContentDisposition(ContentDisposition.attachment().filename("productos.pdf").build());
        return ResponseEntity.ok().headers(h).body(data);
    }
}
