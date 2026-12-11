// HU-17: en el carrito la cantidad no puede superar el stock disponible del producto escogido
document.addEventListener('DOMContentLoaded', function () {
    const producto = document.getElementById('ventaProducto');
    const cantidad = document.getElementById('ventaCantidad');
    if (!producto || !cantidad) {
        return;
    }
    producto.addEventListener('change', function () {
        const opcion = producto.options[producto.selectedIndex];
        const stock = opcion ? opcion.getAttribute('data-stock') : null;
        if (stock) {
            // Con max el navegador no deja enviar más de lo que hay; igual el controlador lo vuelve a revisar
            cantidad.max = stock;
        } else {
            cantidad.removeAttribute('max');
        }
    });
});

// Pantalla para cambiar la cantidad de un producto del carrito (como el stepper de modifica.html en Tienda):
// los botones - y + suben o bajan la cantidad sin pasarse del mínimo ni de las existencias,
// y el subtotal se recalcula con el precio que viene en data-precio.
document.addEventListener('DOMContentLoaded', function () {
    const cantidad = document.getElementById('modificaCantidad');
    if (!cantidad) {
        return;
    }
    const precio = parseFloat(document.getElementById('modificaPrecio').getAttribute('data-precio') || '0');
    const subtotal = document.getElementById('modificaSubtotal');

    function recalcular() {
        const n = parseInt(cantidad.value || '0', 10);
        const total = isNaN(n) ? 0 : n * precio;
        subtotal.textContent = '₡' + total.toLocaleString('en-US', {minimumFractionDigits: 2, maximumFractionDigits: 2});
    }

    document.querySelectorAll('[data-paso]').forEach(function (boton) {
        boton.addEventListener('click', function () {
            const minimo = parseInt(cantidad.min || '1', 10);
            const maximo = parseInt(cantidad.max || '0', 10);
            let nuevo = parseInt(cantidad.value || '0', 10) + parseInt(boton.getAttribute('data-paso'), 10);
            if (nuevo < minimo) {
                nuevo = minimo;
            }
            if (maximo > 0 && nuevo > maximo) {
                nuevo = maximo;
            }
            cantidad.value = nuevo;
            recalcular();
        });
    });
    cantidad.addEventListener('input', recalcular);
});
