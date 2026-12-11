package com.Funeraria.Funeraria_G3.service;

import com.Funeraria.Funeraria_G3.domain.Cementerio;
import com.Funeraria.Funeraria_G3.domain.Cuota;
import com.Funeraria.Funeraria_G3.domain.Factura;
import com.Funeraria.Funeraria_G3.domain.Financiamiento;
import com.Funeraria.Funeraria_G3.domain.Pago;
import com.Funeraria.Funeraria_G3.domain.PlanPrevision;
import com.Funeraria.Funeraria_G3.domain.Sepelio;
import com.Funeraria.Funeraria_G3.domain.UnidadSepultura;
import com.Funeraria.Funeraria_G3.repository.CementerioRepository;
import com.Funeraria.Funeraria_G3.repository.FacturaRepository;
import com.Funeraria.Funeraria_G3.repository.FinanciamientoRepository;
import com.Funeraria.Funeraria_G3.repository.PagoRepository;
import com.Funeraria.Funeraria_G3.repository.PlanPrevisionRepository;
import com.Funeraria.Funeraria_G3.repository.SepelioRepository;
import com.Funeraria.Funeraria_G3.repository.UnidadSepulturaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// HU-19: datos de los reportes gerenciales; cada reporte se filtra por un rango de fechas con su consulta SQL
@Service
@RequiredArgsConstructor
public class ReporteService {

    // Tipos de reporte gerencial
    public static final List<String> TIPOS = List.of("ingresos", "mora", "ocupacion", "planes");

    // Los repositorios son final para asegurar la inmutabilidad
    private final FacturaRepository facturaRepository;
    private final PagoRepository pagoRepository;
    private final FinanciamientoRepository financiamientoRepository;
    private final SepelioRepository sepelioRepository;
    private final UnidadSepulturaRepository unidadSepulturaRepository;
    private final CementerioRepository cementerioRepository;
    private final PlanPrevisionRepository planPrevisionRepository;

    // --- Ingresos: ventas facturadas (no anuladas) y cuotas cobradas en el período ---
    @Transactional(readOnly = true)
    public List<Factura> getFacturas(LocalDate desde, LocalDate hasta) {
        return facturaRepository.consultaSQLIngresos(desde, hasta);
    }

    // Pagos recibidos entre las dos fechas (reporte de ingresos)
    @Transactional(readOnly = true)
    public List<Pago> getPagos(LocalDate desde, LocalDate hasta) {
        return pagoRepository.consultaSQLIngresos(desde, hasta);
    }

    // Total de la columna de facturas que se muestra al pie del reporte
    public BigDecimal getTotalFacturas(List<Factura> facturas) {
        BigDecimal total = BigDecimal.ZERO;
        for (Factura f : facturas) {
            total = total.add(f.getMontoTotal());
        }
        return total;
    }

    // Total cobrado en el período
    public BigDecimal getTotalPagos(List<Pago> pagos) {
        BigDecimal total = BigDecimal.ZERO;
        for (Pago p : pagos) {
            total = total.add(p.getMontoPagado());
        }
        return total;
    }

    // --- Financiamientos en mora: contratos con cuotas sin pagar que vencieron en el período ---
    @Transactional(readOnly = true)
    public List<Financiamiento> getContratosEnMora(LocalDate desde, LocalDate hasta) {
        return financiamientoRepository.consultaSQLMoraPeriodo(desde, hasta, LocalDate.now());
    }

    // Monto de las cuotas sin pagar que vencieron en el período (antes de hoy) de los contratos
    @Transactional(readOnly = true)
    public BigDecimal getMontoVencido(List<Financiamiento> contratos, LocalDate desde, LocalDate hasta) {
        LocalDate hoy = LocalDate.now();
        BigDecimal total = BigDecimal.ZERO;
        for (Financiamiento f : contratos) {
            for (Cuota q : f.getCuotas()) {
                boolean vencida = !"Pagada".equals(q.getEstado().getNombreEstado()) && q.getFechaVencimiento().isBefore(hoy)
                        && !q.getFechaVencimiento().isBefore(desde) && !q.getFechaVencimiento().isAfter(hasta);
                if (vencida) {
                    total = total.add(q.getMonto());
                }
            }
        }
        return total;
    }

    // --- Ocupación de cementerios: unidades ocupadas o reservadas y sepelios del período ---
    @Transactional(readOnly = true)
    public List<Sepelio> getSepelios(LocalDate desde, LocalDate hasta) {
        return sepelioRepository.consultaSQLPeriodo(desde, hasta);
    }

    // Todas las unidades, ordenadas por cementerio, sector, bloque y número
    @Transactional(readOnly = true)
    public List<UnidadSepultura> getUnidades() {
        return unidadSepulturaRepository.findAllByOrderByCementerioNombreCementerioAscSectorAscBloqueAscNumeroAsc();
    }

    // Cementerios activos para el filtro del reporte de ocupación
    @Transactional(readOnly = true)
    public List<Cementerio> getCementerios() {
        return cementerioRepository.findByEstadoNombreEstadoOrderByNombreCementerioAsc("Activo");
    }

    // --- Planes activos: contratos activos que iniciaron en el período ---
    @Transactional(readOnly = true)
    public List<Financiamiento> getPlanesActivos(LocalDate desde, LocalDate hasta) {
        return financiamientoRepository.consultaSQLPlanesActivos(desde, hasta);
    }

    // Todos los planes (también los vencidos) para el filtro del reporte
    @Transactional(readOnly = true)
    public List<PlanPrevision> getPlanes() {
        return planPrevisionRepository.findAll();
    }

    // Monto total de los contratos del reporte
    public BigDecimal getTotalContratado(List<Financiamiento> contratos) {
        BigDecimal total = BigDecimal.ZERO;
        for (Financiamiento f : contratos) {
            total = total.add(f.getMontoTotal());
        }
        return total;
    }

    // Lo que falta por cobrar de esos contratos
    public BigDecimal getTotalSaldo(List<Financiamiento> contratos) {
        BigDecimal total = BigDecimal.ZERO;
        for (Financiamiento f : contratos) {
            total = total.add(f.getSaldoPendiente());
        }
        return total;
    }
}
