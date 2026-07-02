package com.example.Camila.repository;

import com.example.Camila.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Repositorio JPA para Categoria.
 * Spring genera el CRUD automáticamente.
 */
@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    /** Solo las activas (para el combo del formulario de productos) */
    List<Categoria> findByActivoTrue();

    /** Verifica duplicado de nombre */
    boolean existsByNombreIgnoreCase(String nombre);
}
