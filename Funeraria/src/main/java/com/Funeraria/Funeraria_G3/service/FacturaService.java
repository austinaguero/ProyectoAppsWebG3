package com.Funeraria.Funeraria_G3.service;

import com.Funeraria.Funeraria_G3.domain.DetalleVenta;
import com.Funeraria.Funeraria_G3.domain.Estado;
import com.Funeraria.Funeraria_G3.domain.Factura;
import com.Funeraria.Funeraria_G3.repository.EstadoRepository;
import com.Funeraria.Funeraria_G3.repository.FacturaRepository;
import com.Funeraria.Funeraria_G3.repository.VentaRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// HU-18: la factura no se modifica ni se elimina (no hay métodos para eso); solo se anula con un cambio de
// estado y su número consecutivo (AUTO_INCREMENT) no se reutiliza
@Service
@RequiredArgsConstructor
public class FacturaService {

    private static final String ANULADA = "Anulada";

    // Los repositorios son final para asegurar la inmutabilidad
    private final FacturaRepository facturaRepository;
    private final VentaRepository ventaRepository;
    private final EstadoRepository estadoRepository;
    private final InventarioService inventarioService;

    // Factura con su venta, el cliente y el detalle de productos (para el resumen y la impresión)
    @Transactional(readOnly = true)
    public Optional<Factura> getFactura(Integer idFactura) {
        return facturaRepository.findById(idFactura);
    }

    // HU-18 criterio 2: anula la factura (cambio de estado, el registro y su número se conservan). La venta
    // también queda «Anulada» y sus productos vuelven al inventario con una entrada por cada línea.
    @Transactional
    public void anular(Integer idFactura) {
        var factura = facturaRepository.findById(idFactura)
                .orElseThrow(() -> new IllegalArgumentException("La factura no existe."));
        if (ANULADA.equals(factura.getEstado().getNombreEstado())) {
            throw new IllegalStateException("La factura ya está anulada.");
        }
        Estado anulada = estadoRepository.findByNombreEstado(ANULADA)
                .orElseThrow(() -> new IllegalStateException("No existe el estado " + ANULADA + "."));
        var venta = factura.getVenta();
        for (DetalleVenta detalle : venta.getDetalles()) {
            inventarioService.registrarDevolucion(detalle.getProducto(), detalle.getCantidad(),
                    "Anulación de la factura N.º " + factura.getIdFactura(), venta.getUsuario());
        }
        venta.setEstado(anulada);
        ventaRepository.save(venta);
        factura.setEstado(anulada);
        facturaRepository.save(factura);
    }
}
