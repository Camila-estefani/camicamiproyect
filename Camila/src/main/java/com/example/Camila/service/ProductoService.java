package com.example.Camila.service;

import com.opencsv.CSVReader;
import com.example.Camila.dto.ProductoDTO;
import com.example.Camila.model.Categoria;
import com.example.Camila.model.Producto;
import com.example.Camila.repository.CategoriaRepository;
import com.example.Camila.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Lógica de negocio para Productos.
 * CRUD + importación CSV.
 */
@Service
@Transactional
public class ProductoService {

    private final ProductoRepository productoRepo;
    private final CategoriaRepository categoriaRepo;

    public ProductoService(ProductoRepository productoRepo, CategoriaRepository categoriaRepo) {
        this.productoRepo = productoRepo;
        this.categoriaRepo = categoriaRepo;
    }

    // ── CRUD ───────────────────────────────────────

    @Transactional(readOnly = true)
    public List<ProductoDTO> listar() {
        return productoRepo.findByActivoTrue().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProductoDTO buscarPorId(Long id) {
        return toDTO(productoRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + id)));
    }

    @Transactional(readOnly = true)
    public List<ProductoDTO> buscar(String termino) {
        return productoRepo.buscarPorTermino(termino).stream().map(this::toDTO).collect(Collectors.toList());
    }

    public ProductoDTO crear(ProductoDTO dto) {
        if (productoRepo.existsByCodigo(dto.getCodigo()))
            throw new RuntimeException("Ya existe un producto con el código: " + dto.getCodigo());
        Categoria cat = getCat(dto.getIdCategoria());
        Producto p = toEntity(dto, cat);
        p.setUsuarioCreacion("admin");
        return toDTO(productoRepo.save(p));
    }

    public ProductoDTO actualizar(Long id, ProductoDTO dto) {
        Producto p = productoRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + id));
        p.setNombre(dto.getNombre());
        p.setDescripcion(dto.getDescripcion());
        p.setPrecio(dto.getPrecio());
        p.setStock(dto.getStock());
        p.setCategoria(getCat(dto.getIdCategoria()));
        p.setUsuarioActualizacion("admin");
        return toDTO(productoRepo.save(p));
    }

    public void eliminar(Long id) {
        Producto p = productoRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + id));
        p.setActivo(false);
        p.setUsuarioActualizacion("admin");
        productoRepo.save(p);
    }

    // ── Importación CSV ────────────────────────────

    /**
     * Importa productos desde CSV.
     * Formato: codigo,nombre,descripcion,precio,stock,idCategoria
     * Si el código ya existe → actualiza. Si no → crea.
     */
    public List<String> importarDesdeCSV(MultipartFile archivo) throws Exception {
        List<String> errores = new ArrayList<>();

        try (CSVReader reader = new CSVReader(
                new InputStreamReader(archivo.getInputStream(), StandardCharsets.UTF_8))) {
            String[] fila;
            int linea = 0;
            while ((fila = reader.readNext()) != null) {
                linea++;
                if (linea == 1) continue; // Saltar encabezado
                try {
                    String codigo      = fila[0].trim();
                    String nombre      = fila[1].trim();
                    String descripcion = fila[2].trim();
                    BigDecimal precio  = new BigDecimal(fila[3].trim());
                    int stock          = Integer.parseInt(fila[4].trim());
                    Long idCat         = Long.parseLong(fila[5].trim());

                    if (productoRepo.existsByCodigo(codigo)) {
                        Producto p = productoRepo.findByCodigo(codigo).get();
                        p.setNombre(nombre); p.setDescripcion(descripcion);
                        p.setPrecio(precio); p.setStock(stock);
                        p.setUsuarioActualizacion("import-csv");
                        productoRepo.save(p);
                    } else {
                        Producto p = Producto.builder()
                                .codigo(codigo).nombre(nombre).descripcion(descripcion)
                                .precio(precio).stock(stock).categoria(getCat(idCat))
                                .usuarioCreacion("import-csv").build();
                        productoRepo.save(p);
                    }
                } catch (Exception e) {
                    errores.add("Línea " + linea + ": " + e.getMessage());
                }
            }
        }
        return errores;
    }

    // ── Helpers ────────────────────────────────────

    private Categoria getCat(Long id) {
        return categoriaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada: " + id));
    }

    public ProductoDTO toDTO(Producto p) {
        return ProductoDTO.builder()
                .idProducto(p.getIdProducto())
                .codigo(p.getCodigo())
                .nombre(p.getNombre())
                .descripcion(p.getDescripcion())
                .precio(p.getPrecio())
                .stock(p.getStock())
                .activo(p.getActivo())
                .idCategoria(p.getCategoria() != null ? p.getCategoria().getIdCategoria() : null)
                .nombreCategoria(p.getCategoria() != null ? p.getCategoria().getNombre() : null)
                .fechaCreacion(p.getFechaCreacion())
                .fechaActualizacion(p.getFechaActualizacion())
                .usuarioCreacion(p.getUsuarioCreacion())
                .usuarioActualizacion(p.getUsuarioActualizacion())
                .build();
    }

    private Producto toEntity(ProductoDTO dto, Categoria cat) {
        return Producto.builder()
                .codigo(dto.getCodigo()).nombre(dto.getNombre())
                .descripcion(dto.getDescripcion()).precio(dto.getPrecio())
                .stock(dto.getStock()).categoria(cat).build();
    }
}
