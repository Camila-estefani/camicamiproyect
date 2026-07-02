package com.example.Camila.service;

import com.example.Camila.dto.ClienteDTO;
import com.example.Camila.model.Cliente;
import com.example.Camila.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ClienteService {

    private final ClienteRepository repo;

    public ClienteService(ClienteRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<ClienteDTO> listarActivos() {
        return repo.findByActivoTrue().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ClienteDTO> listarTodos() {
        return repo.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ClienteDTO buscarPorId(Long id) {
        return toDTO(repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado: " + id)));
    }

    public ClienteDTO crear(ClienteDTO dto) {
        if (repo.existsByTipoDocumentoAndNroDocumento(dto.getTipoDocumento(), dto.getNroDocumento()))
            throw new RuntimeException("Ya existe un cliente con ese documento");
        Cliente c = toEntity(dto);
        c.setUsuarioCreacion("admin");
        return toDTO(repo.save(c));
    }

    public ClienteDTO actualizar(Long id, ClienteDTO dto) {
        Cliente c = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado: " + id));
        c.setTipoDocumento(dto.getTipoDocumento());
        c.setNroDocumento(dto.getNroDocumento());
        c.setNombre(dto.getNombre());
        c.setApellido(dto.getApellido());
        c.setTelefono(dto.getTelefono());
        c.setEmail(dto.getEmail());
        c.setDireccion(dto.getDireccion());
        c.setUsuarioActualizacion("admin");
        return toDTO(repo.save(c));
    }

    public void eliminar(Long id) {
        Cliente c = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado: " + id));
        c.setActivo(false);
        c.setUsuarioActualizacion("admin");
        repo.save(c);
    }

    private ClienteDTO toDTO(Cliente c) {
        return ClienteDTO.builder()
                .idCliente(c.getIdCliente())
                .tipoDocumento(c.getTipoDocumento())
                .nroDocumento(c.getNroDocumento())
                .nombre(c.getNombre())
                .apellido(c.getApellido())
                .telefono(c.getTelefono())
                .email(c.getEmail())
                .direccion(c.getDireccion())
                .activo(c.getActivo())
                .fechaCreacion(c.getFechaCreacion())
                .fechaActualizacion(c.getFechaActualizacion())
                .usuarioCreacion(c.getUsuarioCreacion())
                .usuarioActualizacion(c.getUsuarioActualizacion())
                .build();
    }

    private Cliente toEntity(ClienteDTO dto) {
        return Cliente.builder()
                .idCliente(dto.getIdCliente())
                .tipoDocumento(dto.getTipoDocumento())
                .nroDocumento(dto.getNroDocumento())
                .nombre(dto.getNombre())
                .apellido(dto.getApellido())
                .telefono(dto.getTelefono())
                .email(dto.getEmail())
                .direccion(dto.getDireccion())
                .build();
    }
}
