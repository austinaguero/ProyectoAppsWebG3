package com.Funeraria.Funeraria_G3.service;

import com.Funeraria.Funeraria_G3.domain.Estado;
import com.Funeraria.Funeraria_G3.domain.Servicio;
import com.Funeraria.Funeraria_G3.domain.ServicioProducto;
import com.Funeraria.Funeraria_G3.repository.EstadoRepository;
import com.Funeraria.Funeraria_G3.repository.ProductoRepository;
import com.Funeraria.Funeraria_G3.repository.SepelioRepository;
import com.Funeraria.Funeraria_G3.repository.ServicioProductoRepository;
import com.Funeraria.Funeraria_G3.repository.ServicioRepository;
import com.Funeraria.Funeraria_G3.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Servicios funerarios y su lista de productos (HU-15). Cuando el servicio pasa a
// «En Ejecución» se descuentan esos productos del inventario.
@Service
@RequiredArgsConstructor
public class ServicioService {

    private static final String ACTIVO = "Activo";
    // HU-15: al pasar a cualquiera de estos estados se descuentan los productos del servicio
    private static final String EN_EJECUCION = "En Ejecución";
    private static final String COMPLETADO = "Completado";
    private static final List<String> ESTADOS_EJECUCION = List.of(EN_EJECUCION, COMPLETADO);

    // Los repositorios son final para asegurar la inmutabilidad
    private final ServicioRepository servicioRepository;
    private final SepelioRepository sepelioRepository;
    private final EstadoRepository estadoRepository;
    private final ServicioProductoRepository servicioProductoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final InventarioService inventarioService;

    // Con activo=true son los que todavía se pueden programar para sepelio
    @Transactional(readOnly = true)
    public List<Servicio> getServicios(boolean activo) {
        if (activo) { //Sólo activos...
            return servicioRepository.findByEstadoNombreEstado(ACTIVO);
        }
        return servicioRepository.findAll();
    }

    // Un servicio por su id
    @Transactional(readOnly = true)
    public Optional<Servicio> getServicio(Integer idServicio) {
        return servicioRepository.findById(idServicio);
    }

    // Agrega o modifica el servicio. Si no traen fecha de solicitud se pone la de hoy
    @Transactional
    public void save(Servicio servicio) {
        if (servicio.getFechaSolicitud() == null) {
            servicio.setFechaSolicitud(LocalDate.now());
        }
        if (servicio.getIdServicio() == null) {
            // Un servicio nuevo inicia activo
            servicio.setEstado(estadoRepository.findByNombreEstado(ACTIVO)
                    .orElseThrow(() -> new IllegalStateException("No existe el estado " + ACTIVO + ".")));
            servicioRepository.save(servicio);
            return;
        }
        // Al editar se conserva el estado actual del servicio
        var actual = servicioRepository.findById(servicio.getIdServicio())
                .orElseThrow(() -> new IllegalArgumentException("El servicio con ID " + servicio.getIdServicio() + " no existe."));
        boolean cambiaFallecido = !actual.getFallecido().getCedulaFallecido()
                .equals(servicio.getFallecido().getCedulaFallecido());
        if (cambiaFallecido && sepelioRepository.existsByServicioIdServicio(actual.getIdServicio())) {
            // El sepelio guarda la cédula del fallecido, no se puede cambiar por debajo
            throw new IllegalStateException("El servicio tiene un sepelio programado, no se puede cambiar el fallecido.");
        }
        actual.setFallecido(servicio.getFallecido());
        actual.setTipoServicio(servicio.getTipoServicio());
        actual.setDescripcion(servicio.getDescripcion());
        actual.setFechaSolicitud(servicio.getFechaSolicitud());
        servicioRepository.save(actual);
    }

    // Se intenta borrar; si la base lo rechaza por llaves foráneas se avisa con un mensaje entendible
    @Transactional
    public void delete(Integer idServicio) {
        // Verifica si el servicio existe antes de intentar eliminarlo
        if (!servicioRepository.existsById(idServicio)) {
            throw new IllegalArgumentException("El servicio con ID " + idServicio + " no existe.");
        }
        try {
            servicioRepository.deleteById(idServicio);
            servicioRepository.flush();
        } catch (DataIntegrityViolationException e) {
            // Tiene sepelios, productos u otros registros asociados
            throw new IllegalStateException("No se puede eliminar el servicio. Tiene datos asociados.", e);
        }
    }

    // HU-15: productos e insumos que requiere el servicio (la orden de servicio)
    @Transactional(readOnly = true)
    public List<ServicioProducto> getProductos(Integer idServicio) {
        return servicioProductoRepository.findByServicioIdServicioOrderByProductoNombreProductoAsc(idServicio);
    }

    // Una línea de la lista de productos por su id
    @Transactional(readOnly = true)
    public Optional<ServicioProducto> getServicioProducto(Integer idServicioProducto) {
        return servicioProductoRepository.findById(idServicioProducto);
    }

    // HU-15: estados que descuentan los productos del inventario («En Ejecución» y «Completado»)
    @Transactional(readOnly = true)
    public List<Estado> getEstadosEjecucion() {
        return estadoRepository.findByNombreEstadoInOrderByIdEstado(ESTADOS_EJECUCION);
    }

    // HU-15: los productos ya se descontaron si el servicio está «En Ejecución» o «Completado»
    public boolean isDescontado(Servicio servicio) {
        return servicio.getEstado() != null && ESTADOS_EJECUCION.contains(servicio.getEstado().getNombreEstado());
    }

    // HU-15 criterio 2: productos de la lista que no tienen existencias suficientes en el inventario
    @Transactional(readOnly = true)
    public List<ServicioProducto> getFaltantes(Integer idServicio) {
        List<ServicioProducto> faltantes = new ArrayList<>();
        for (ServicioProducto sp : getProductos(idServicio)) {
            if (sp.getCantidad() > sp.getProducto().getStockActual()) {
                faltantes.add(sp);
            }
        }
        return faltantes;
    }

    // HU-15: un producto ya agregado a la lista del servicio (cada producto va una sola vez)
    @Transactional(readOnly = true)
    public Optional<ServicioProducto> getServicioProducto(Integer idServicio, Integer idProducto) {
        return servicioProductoRepository.findByServicioIdServicioAndProductoIdProducto(idServicio, idProducto);
    }

    // HU-15: agrega un producto a la lista del servicio. El controlador ya validó que no esté repetido y que la
    // cantidad no supere el stock disponible. No se puede cambiar la lista si ya se descontó del inventario.
    @Transactional
    public void agregarProducto(ServicioProducto servicioProducto) {
        var servicio = servicioRepository.findById(servicioProducto.getServicio().getIdServicio())
                .orElseThrow(() -> new IllegalArgumentException("El servicio no existe."));
        if (isDescontado(servicio)) {
            throw new IllegalStateException("Los productos del servicio ya se descontaron del inventario.");
        }
        var producto = productoRepository.findById(servicioProducto.getProducto().getIdProducto())
                .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));
        if (!ACTIVO.equals(producto.getEstado().getNombreEstado())) {
            throw new IllegalArgumentException("El producto no está activo.");
        }
        // Si llegara repetido lo rechaza la base (UNIQUE id_servicio, id_producto)
        servicioProducto.setServicio(servicio);
        servicioProducto.setProducto(producto);
        servicioProducto.setEstado(getEstado(ACTIVO));
        servicioProducto.setSubtotal(producto.getPrecioUnitario().multiply(BigDecimal.valueOf(servicioProducto.getCantidad())));
        servicioProductoRepository.saveAndFlush(servicioProducto);
    }

    // HU-15: quita un producto de la lista del servicio (solo antes de descontarlo del inventario)
    @Transactional
    public void quitarProducto(Integer idServicioProducto) {
        var registro = servicioProductoRepository.findById(idServicioProducto)
                .orElseThrow(() -> new IllegalArgumentException("El producto no está en la lista del servicio."));
        if (isDescontado(registro.getServicio())) {
            throw new IllegalStateException("Los productos del servicio ya se descontaron del inventario.");
        }
        servicioProductoRepository.delete(registro);
    }

    // HU-15 criterio 1: al pasar el servicio a «En Ejecución» o «Completado» se descuentan del inventario las
    // cantidades de su lista de productos y se registra la salida en el historial (una sola vez: si pasa de
    // «En Ejecución» a «Completado» ya no se vuelve a descontar). El controlador ya validó las existencias.
    @Transactional
    public void cambiarEstado(Integer idServicio, Integer idEstado, String cedulaUsuario) {
        var servicio = servicioRepository.findById(idServicio)
                .orElseThrow(() -> new IllegalArgumentException("El servicio no existe."));
        var nuevo = estadoRepository.findById(idEstado).orElse(null);
        if (nuevo == null || !ESTADOS_EJECUCION.contains(nuevo.getNombreEstado())) {
            throw new IllegalArgumentException("El estado no es válido para el servicio.");
        }
        var usuario = usuarioRepository.findById(cedulaUsuario)
                .orElseThrow(() -> new IllegalArgumentException("El usuario responsable no existe."));
        String actual = servicio.getEstado().getNombreEstado();
        if (COMPLETADO.equals(actual) || nuevo.getNombreEstado().equals(actual)) {
            throw new IllegalStateException("El servicio ya está en ese estado o ya fue completado.");
        }
        if (!isDescontado(servicio)) {
            // HU-15 criterio 2: si falta existencia de algún producto no se descuenta nada
            if (!getFaltantes(idServicio).isEmpty()) {
                throw new IllegalStateException("No hay existencias suficientes de los productos del servicio.");
            }
            for (ServicioProducto sp : getProductos(idServicio)) {
                inventarioService.registrarSalida(sp.getProducto(), sp.getCantidad(),
                        "Servicio N.º " + servicio.getIdServicio(), usuario);
            }
        }
        servicio.setEstado(nuevo);
        servicioRepository.save(servicio);
    }

    // Estado del servicio por nombre
    private Estado getEstado(String nombre) {
        return estadoRepository.findByNombreEstado(nombre)
                .orElseThrow(() -> new IllegalStateException("No existe el estado " + nombre + "."));
    }
}
