// Prepara el modal para registrar una entrada de productos al inventario (HU-14).
// Se abre con el botón «Entrada» de la fila de un producto, que ya trae cuál es el producto.
document.addEventListener('DOMContentLoaded', function () {
    const modal = document.getElementById('inventarioModal');
    if (!modal) {
        return;
    }
    const form = document.getElementById('inventarioForm');
    const titulo = document.getElementById('inventarioModalTitulo');
    const productoNombre = document.getElementById('inventarioProductoNombre');
    const productoId = document.getElementById('inventarioProductoId');

    modal.addEventListener('show.bs.modal', function (event) {
        const button = event.relatedTarget;
        if (!button) {
            return;
        }
        // Se limpia cualquier información de una apertura anterior
        form.reset();
        titulo.textContent = button.getAttribute('data-titulo') || '';
        productoId.value = button.getAttribute('data-producto') || '';
        productoNombre.value = button.getAttribute('data-producto-nombre') || '';
    });
});
