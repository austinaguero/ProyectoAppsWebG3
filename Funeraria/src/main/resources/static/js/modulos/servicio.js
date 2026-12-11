// Carga los datos del servicio en el modal Agregar o Editar
document.addEventListener('DOMContentLoaded', function () {
    const modal = document.getElementById('servicioModal');
    if (!modal) {
        return;
    }
    const form = document.getElementById('servicioForm');
    const titulo = document.getElementById('servicioModalTitulo');
    const id = document.getElementById('servicioId');
    const fallecido = document.getElementById('servicioFallecido');
    const tipo = document.getElementById('servicioTipo');
    const descripcion = document.getElementById('servicioDescripcion');
    const fecha = document.getElementById('servicioFecha');
    // La plantilla ya trae la fecha de hoy en el input; se guarda para volver a ponerla en un servicio nuevo
    const fechaHoy = fecha.value;

    // Agrega al select un fallecido que ya no está activo, para poder editar su servicio
    function asegurarOpcion(select, valor, texto) {
        if (valor && !select.querySelector('option[value="' + valor + '"]')) {
            select.add(new Option(texto, valor));
        }
    }

    modal.addEventListener('show.bs.modal', function (event) {
        const button = event.relatedTarget;
        if (!button) {
            return;
        }
        const modo = button.getAttribute('data-modo');
        // Se limpia cualquier información de una apertura anterior
        form.reset();
        id.value = '';
        fecha.value = fechaHoy;
        titulo.textContent = button.getAttribute('data-titulo') || '';
        if (modo === 'editar') {
            id.value = button.getAttribute('data-id') || '';
            asegurarOpcion(fallecido, button.getAttribute('data-fallecido'), button.getAttribute('data-fallecido-nombre'));
            fallecido.value = button.getAttribute('data-fallecido') || '';
            tipo.value = button.getAttribute('data-tipo') || '';
            descripcion.value = button.getAttribute('data-descripcion') || '';
            fecha.value = button.getAttribute('data-fecha') || '';
        }
    });
});

// HU-15: en la orden de servicio la cantidad no puede superar el stock disponible del producto escogido
document.addEventListener('DOMContentLoaded', function () {
    const producto = document.getElementById('servicioProducto');
    const cantidad = document.getElementById('servicioCantidad');
    if (!producto || !cantidad) {
        return;
    }
    producto.addEventListener('change', function () {
        const opcion = producto.options[producto.selectedIndex];
        const stock = opcion ? opcion.getAttribute('data-stock') : null;
        if (stock) {
            // Mismo truco que en venta.js: el max sale del stock del producto escogido
            cantidad.max = stock;
        } else {
            cantidad.removeAttribute('max');
        }
    });
});
