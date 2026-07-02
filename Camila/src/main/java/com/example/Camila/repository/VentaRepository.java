package com.example.Camila.repository;

import com.example.Camila.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Long> {
    boolean existsByNroComprobante(String nroComprobante);
    List<Venta> findAllByOrderByFechaVentaDesc();
}
