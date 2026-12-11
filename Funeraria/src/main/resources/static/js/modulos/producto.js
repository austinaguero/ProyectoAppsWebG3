// Carga los datos del producto en el modal Agregar o Editar (mantenimiento de productos)
document.addEventListener('DOMContentLoaded', function () {
    const modal = document.getElementById('productoModal');
    if (!modal) {
        return;
    }
    const form = document.getElementById('productoForm');
    const titulo = document.getElementById('productoModalTitulo');
    const id = document.getElementById('productoId');
    const nombre = document.getElementById('productoNombre');
    const descripcion = document.getElementById('productoDescripcion');
    const precio = document.getElementById('productoPrecio');
    const stockMinimo = document.getElementById('productoStockMinimo');
    const estado = document.getElementById('productoEstado');
    const imagenFile = document.getElementById('productoImagenFile');
    const preview = document.getElementById('productoPreview');

    function limpiarPreview() {
        preview.removeAttribute('src');
        preview.classList.add('d-none');
    }

    // Al editar se muestra la imagen que ya tiene el producto (URL de Firebase)
    function mostrarPreviewActual(ruta) {
        if (ruta) {
            preview.src = ruta;
            preview.classList.remove('d-none');
        } else {
            limpiarPreview();
        }
    }

    // mostrarImagen está en rutinas.js; además de la vista previa revisa que no pase de 512 KB
    imagenFile.addEventListener('change', function () {
        mostrarImagen(this, 'productoPreview');
    });

    modal.addEventListener('show.bs.modal', function (event) {
        const button = event.relatedTarget;
        if (!button) {
            return;
        }
        const modo = button.getAttribute('data-modo');
        // Se limpia cualquier información de una apertura anterior
        form.reset();
        id.value = '';
        limpiarPreview();
        titulo.textContent = button.getAttribute('data-titulo') || '';
        if (modo === 'editar') {
            id.value = button.getAttribute('data-id') || '';
            nombre.value = button.getAttribute('data-nombre') || '';
            descripcion.value = button.getAttribute('data-descripcion') || '';
            precio.value = button.getAttribute('data-precio') || '';
            stockMinimo.value = button.getAttribute('data-stock-minimo') || '';
            estado.value = button.getAttribute('data-estado') || '';
            mostrarPreviewActual(button.getAttribute('data-imagen'));
        } else {
            // Un producto nuevo inicia activo (primera opción del select)
            estado.selectedIndex = 0;
        }
    });
});
