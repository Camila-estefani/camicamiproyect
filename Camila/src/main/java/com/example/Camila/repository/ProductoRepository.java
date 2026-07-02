package com.example.Camila.repository;

import com.example.Camila.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio JPA para Producto.
 */
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    /** Solo los activos */
    List<Producto> findByActivoTrue();

    /** Por código exacto */
    Optional<Producto> findByCodigo(String codigo);

    /** Verifica duplicado de código */
    boolean existsByCodigo(String codigo);

    /**
     * Búsqueda por nombre o código (filtro de la tabla Angular).
     * LOWER para búsqueda insensible a mayúsculas.
     */
    @Query("SELECT p FROM Producto p WHERE p.activo = true AND " +
           "(LOWER(p.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) OR " +
           " LOWER(p.codigo) LIKE LOWER(CONCAT('%', :termino, '%')))")
    List<Producto> buscarPorTermino(String termino);
}
