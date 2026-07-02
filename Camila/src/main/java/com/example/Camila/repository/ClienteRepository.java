package com.example.Camila.repository;

import com.example.Camila.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    List<Cliente> findByActivoTrue();
    boolean existsByTipoDocumentoAndNroDocumento(String tipoDocumento, String nroDocumento);
}
