package com.example.Camila.repository;

import com.example.Camila.model.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    /** Solo activos (no eliminados lógicamente) */
    @Query("SELECT e FROM Estudiante e WHERE e.deletedAt IS NULL ORDER BY e.nombres ASC")
    List<Estudiante> findAllActivos();

    /** Buscar por DNI (excluye eliminados) */
    @Query("SELECT e FROM Estudiante e WHERE e.dni = :dni AND e.deletedAt IS NULL")
    Optional<Estudiante> findByDni(@Param("dni") String dni);

    /** Buscar por correo (excluye eliminados) */
    @Query("SELECT e FROM Estudiante e WHERE e.correo = :correo AND e.deletedAt IS NULL")
    Optional<Estudiante> findByCorreo(@Param("correo") String correo);

    /** Verificar si existe DNI en otro registro al actualizar */
    @Query("SELECT COUNT(e) > 0 FROM Estudiante e WHERE e.dni = :dni AND e.idEstudiante <> :id AND e.deletedAt IS NULL")
    boolean existsByDniAndIdNot(@Param("dni") String dni, @Param("id") Long id);

    /** Verificar si existe correo en otro registro al actualizar */
    @Query("SELECT COUNT(e) > 0 FROM Estudiante e WHERE e.correo = :correo AND e.idEstudiante <> :id AND e.deletedAt IS NULL")
    boolean existsByCorreoAndIdNot(@Param("correo") String correo, @Param("id") Long id);

    /** Búsqueda por nombre, apellido o DNI (para filtros en el frontend) */
    @Query("SELECT e FROM Estudiante e WHERE e.deletedAt IS NULL AND " +
           "(LOWER(e.nombres) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(e.apellidos) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "e.dni LIKE CONCAT('%', :q, '%')) ORDER BY e.nombres ASC")
    List<Estudiante> buscar(@Param("q") String q);
}
