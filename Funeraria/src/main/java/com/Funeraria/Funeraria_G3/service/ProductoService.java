package com.Funeraria.Funeraria_G3.service;

import com.Funeraria.Funeraria_G3.domain.Estado;
import com.Funeraria.Funeraria_G3.domain.Producto;
import com.Funeraria.Funeraria_G3.repository.EstadoRepository;
import com.Funeraria.Funeraria_G3.repository.ProductoRepository;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

// Catálogo de productos del inventario. Aquí también se sube la imagen del producto a Firebase
// (ver FirebaseStorageService); si Firebase falla el producto igual queda guardado.
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductoService {

    // Estados que puede tener un producto del catálogo
    private static final List<String> ESTADOS_PRODUCTO = List.of("Activo", "Inactivo");

    // Los repositorios son final para asegurar la inmutabilidad
    private final ProductoRepository productoRepository;
    private final EstadoRepository estadoRepository;
    private final InventarioService inventarioService;
    private final FirebaseStorageService firebaseStorageService;

    // Con activo=true son los que se pueden vender o agregar a un servicio
    @Transactional(readOnly = true)
    public List<Producto> getProductos(boolean activo) {
        if (activo) { //Sólo activos...
            return productoRepository.findByEstadoNombreEstadoOrderByNombreProductoAsc("Activo");
        }
        return productoRepository.findAllByOrderByNombreProductoAsc();
    }

    // Un producto por su id
    @Transactional(readOnly = true)
    public Optional<Producto> getProducto(Integer idProducto) {
        return productoRepository.findById(idProducto);
    }

    // Estados que se ofrecen en el select del producto
    @Transactional(readOnly = true)
    public List<Estado> getEstadosProducto() {
        return estadoRepository.findByNombreEstadoInOrderByIdEstado(ESTADOS_PRODUCTO);
    }

    // Agrega o modifica según venga o no el idProducto. Un producto nuevo inicia con stock 0;
    // al modificarlo se conservan sus existencias (solo cambian con los movimientos de inventario).
    // Si se escoge una imagen se sube a Firebase Storage (como en Tienda); devuelve false si no se pudo subir
    // (el producto queda guardado con la imagen que ya tenía)
    @Transactional
    public boolean save(Producto producto, MultipartFile imagenFile) {
        var estado = estadoRepository.findById(producto.getEstado().getIdEstado()).orElse(null);
        if (estado == null || !ESTADOS_PRODUCTO.contains(estado.getNombreEstado())) {
            throw new IllegalArgumentException("El estado del producto no es válido.");
        }
        producto.setNombreProducto(producto.getNombreProducto().trim());
        producto.setDescripcion(producto.getDescripcion().trim());
        producto.setEstado(estado);

        boolean editar = producto.getIdProducto() != null;
        if (!editar) {
            producto.setStockActual(0);
            producto.setRutaImagen(null); // La imagen solo llega como archivo
        } else {
            var actual = productoRepository.findById(producto.getIdProducto())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "El producto con ID " + producto.getIdProducto() + " no existe."));
            producto.setStockActual(actual.getStockActual());
            // La imagen actual se conserva si no se escoge otra
            producto.setRutaImagen(actual.getRutaImagen());
        }
        var guardado = productoRepository.save(producto);
        if (editar) {
            // HU-16: si se cambió el stock mínimo, la alerta se activa o se desactiva según las existencias
            inventarioService.actualizarAlerta(guardado, true);
        }
        boolean imagenOk = true;
        if (imagenFile != null && !imagenFile.isEmpty()) { //Si no está vacío... pasaron una imagen...
            try {
                String rutaImagen = firebaseStorageService.uploadImage(imagenFile, "producto", guardado.getIdProducto());
                guardado.setRutaImagen(rutaImagen);
                productoRepository.save(guardado);
            } catch (IOException e) {
                log.warn("No fue posible almacenar la imagen del producto {}", guardado.getIdProducto(), e);
                imagenOk = false;
            }
        }
        return imagenOk;
    }

    // Un producto con movimientos no se puede borrar (la FK lo impide); en ese caso conviene inactivarlo
    @Transactional
    public void delete(Integer idProducto) {
        // Verifica si el producto existe antes de intentar eliminarlo
        if (!productoRepository.existsById(idProducto)) {
            throw new IllegalArgumentException("El producto con ID " + idProducto + " no existe.");
        }
        try {
            productoRepository.deleteById(idProducto);
            productoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            // Tiene movimientos de inventario u otros datos asociados
            throw new IllegalStateException("No se puede eliminar el producto. Tiene datos asociados.", e);
        }
    }
}
