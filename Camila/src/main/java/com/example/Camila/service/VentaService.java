package com.example.Camila.service;

import com.example.Camila.dto.DetalleVentaDTO;
import com.example.Camila.dto.VentaDTO;
import com.example.Camila.model.*;
import com.example.Camila.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class VentaService {

    private final VentaRepository ventaRepo;
    private final DetalleVentaRepository detalleRepo;
    private final ClienteRepository clienteRepo;
    private final ProductoRepository productoRepo;

    public VentaService(VentaRepository ventaRepo, DetalleVentaRepository detalleRepo,
                        ClienteRepository clienteRepo, ProductoRepository productoRepo) {
        this.ventaRepo = ventaRepo;
        this.detalleRepo = detalleRepo;
        this.clienteRepo = clienteRepo;
        this.productoRepo = productoRepo;
    }

    @Transactional(readOnly = true)
    public List<VentaDTO> listar() {
        return ventaRepo.findAllByOrderByFechaVentaDesc()
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public VentaDTO buscarPorId(Long id) {
        Venta v = ventaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada: " + id));
        VentaDTO dto = toDTO(v);
        dto.setDetalles(detalleRepo.findByVentaIdVenta(id)
                .stream().map(this::toDetalleDTO).collect(Collectors.toList()));
        return dto;
    }

    public VentaDTO crear(VentaDTO dto) {
        if (ventaRepo.existsByNroComprobante(dto.getNroComprobante()))
            throw new RuntimeException("Ya existe una venta con el comprobante: " + dto.getNroComprobante());

        Cliente cliente = clienteRepo.findById(dto.getIdCliente())
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado: " + dto.getIdCliente()));

        Venta venta = Venta.builder()
                .nroComprobante(dto.getNroComprobante())
                .tipoComprobante(dto.getTipoComprobante() != null ? dto.getTipoComprobante() : "BOLETA")
                .cliente(cliente)
                .estado(dto.getEstado() != null ? dto.getEstado() : "PENDIENTE")
                .observacion(dto.getObservacion())
                .usuarioCreacion("admin")
                .build();

        // Calcular totales desde los detalles
        BigDecimal subtotal = BigDecimal.ZERO;
        Venta ventaGuardada = ventaRepo.save(venta);

        if (dto.getDetalles() != null) {
            for (DetalleVentaDTO det : dto.getDetalles()) {
                Producto producto = productoRepo.findById(det.getIdProducto())
                        .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + det.getIdProducto()));

                BigDecimal descuento = det.getDescuento() != null ? det.getDescuento() : BigDecimal.ZERO;
                BigDecimal precioUnit = det.getPrecioUnitario();
                BigDecimal sub = precioUnit.multiply(BigDecimal.valueOf(det.getCantidad())).subtract(descuento);

                DetalleVenta detalle = DetalleVenta.builder()
                        .venta(ventaGuardada)
                        .producto(producto)
                        .cantidad(det.getCantidad())
                        .precioUnitario(precioUnit)
                        .descuento(descuento)
                        .subtotal(sub)
                        .usuarioCreacion("admin")
                        .build();
                detalleRepo.save(detalle);
                subtotal = subtotal.add(sub);
            }
        }

        // IGV 18%
        BigDecimal igv = subtotal.multiply(new BigDecimal("0.18")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(igv).setScale(2, RoundingMode.HALF_UP);

        ventaGuardada.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        ventaGuardada.setIgv(igv);
        ventaGuardada.setTotal(total);
        ventaRepo.save(ventaGuardada);

        return buscarPorId(ventaGuardada.getIdVenta());
    }

    public VentaDTO cambiarEstado(Long id, String estado) {
        Venta v = ventaRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada: " + id));
        v.setEstado(estado);
        v.setUsuarioActualizacion("admin");
        ventaRepo.save(v);
        return toDTO(v);
    }

    public void anular(Long id) {
        cambiarEstado(id, "ANULADO");
    }

    private VentaDTO toDTO(Venta v) {
        String nombreCliente = v.getCliente() != null
                ? v.getCliente().getNombre() + (v.getCliente().getApellido() != null ? " " + v.getCliente().getApellido() : "")
                : null;
        return VentaDTO.builder()
                .idVenta(v.getIdVenta())
                .nroComprobante(v.getNroComprobante())
                .tipoComprobante(v.getTipoComprobante())
                .fechaVenta(v.getFechaVenta())
                .idCliente(v.getCliente() != null ? v.getCliente().getIdCliente() : null)
                .nombreCliente(nombreCliente)
                .subtotal(v.getSubtotal())
                .igv(v.getIgv())
                .total(v.getTotal())
                .estado(v.getEstado())
                .observacion(v.getObservacion())
                .fechaCreacion(v.getFechaCreacion())
                .fechaActualizacion(v.getFechaActualizacion())
                .usuarioCreacion(v.getUsuarioCreacion())
                .usuarioActualizacion(v.getUsuarioActualizacion())
                .build();
    }

    private DetalleVentaDTO toDetalleDTO(DetalleVenta d) {
        String nombreProducto = d.getProducto() != null ? d.getProducto().getNombre() : null;
        return DetalleVentaDTO.builder()
                .idDetalle(d.getIdDetalle())
                .idVenta(d.getVenta() != null ? d.getVenta().getIdVenta() : null)
                .idProducto(d.getProducto() != null ? d.getProducto().getIdProducto() : null)
                .nombreProducto(nombreProducto)
                .cantidad(d.getCantidad())
                .precioUnitario(d.getPrecioUnitario())
                .descuento(d.getDescuento())
                .subtotal(d.getSubtotal())
                .fechaCreacion(d.getFechaCreacion())
                .fechaActualizacion(d.getFechaActualizacion())
                .usuarioCreacion(d.getUsuarioCreacion())
                .usuarioActualizacion(d.getUsuarioActualizacion())
                .build();
    }
}
