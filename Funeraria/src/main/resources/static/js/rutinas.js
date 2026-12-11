/**
 * Agrega un producto al carrito de la venta sin recargar la página, igual que addCart en Tienda.
 * En Funeraria también se envía la cantidad escogida.
 * @param {HTMLFormElement} formulario - El form con el producto (idProducto) y la cantidad.
 */
function addCart(formulario) {
    // 1. Obtención de datos y ruta
    var idProducto = $(formulario).find('[name="idProducto"]').val();
    var cantidad = $(formulario).find('[name="cantidad"]').val();
    var ruta = $(formulario).attr('action') || '/venta/carrito/agregar'; // Lee la ruta del atributo 'action'

    // 2. Seguridad (CSRF Token), igual que en Tienda: solo se envía si la página lo tiene
    var csrfToken = $("meta[name='_csrf']").attr("content");
    var csrfHeader = $("meta[name='_csrf_header']").attr("content");

    // 3. Petición AJAX
    $.ajax({
        url: ruta,
        type: 'POST',
        data: {
            idProducto: idProducto,
            cantidad: cantidad
        },
        beforeSend: function (xhr) {
            if (csrfHeader && csrfToken) {
                xhr.setRequestHeader(csrfHeader, csrfToken);
            }
        },
        success: function (response) {
            // Actualiza el fragmento HTML del carrito
            $("#resultBlock").html(response);
            // Se limpia el form para agregar la siguiente línea
            formulario.reset();
        },
        error: function (xhr, status, error) {
            // Manejo de errores
            var mensaje = xhr.responseText || 'Error en la conexión.';
            alert("Error al agregar producto: " + mensaje);
        }
    });
}

/**
 * Muestra la imagen escogida antes de subirla (como mostrarImagen en Tienda). Se limita a 512 Kb,
 * igual que en Tienda; el servidor vuelve a validar el tamaño y que sea una imagen.
 * @param {HTMLInputElement} input - El input de tipo file.
 * @param {string} idPreview - El id del <img> donde se muestra.
 */
function mostrarImagen(input, idPreview) {
    const preview = document.getElementById(idPreview);
    if (input.files && input.files[0]) {
        const imagen = input.files[0];
        const maximo = 512 * 1024; //Se limita el tamaño a 512 Kb las imágenes.
        if (imagen.size <= maximo) {
            const lector = new FileReader();
            lector.onload = function (e) {
                preview.src = e.target.result;
                preview.classList.remove('d-none');
            };
            lector.readAsDataURL(imagen);
        } else {
            alert(input.getAttribute('data-maximo'));
            input.value = '';
        }
    }
}

//Para insertar información en el modal de eliminar según el registro...
document.addEventListener('DOMContentLoaded', function () {
    const confirmModal = document.getElementById('confirmModal');
    if (!confirmModal) {
        return;
    }
    confirmModal.addEventListener('show.bs.modal', function (event) {
        // relatedTarget es el botón «Eliminar» que se tocó; trae el id y la descripción en data-bs-*
        const button = event.relatedTarget;
        document.getElementById('modalId').value = button.getAttribute('data-bs-id');
        document.getElementById('modalDescripcion').textContent = button.getAttribute('data-bs-descripcion');
    });
});

//Pide confirmación antes de guardar los cambios de un registro existente.
//El form indica en data-confirmar-edicion el id del campo oculto con la llave:
//si el campo está vacío es un registro nuevo y se guarda sin preguntar.
document.addEventListener('DOMContentLoaded', function () {
    const confirmEdicion = document.getElementById('confirmEdicionModal');
    if (!confirmEdicion) {
        return;
    }
    let formPendiente = null;
    let confirmado = false;

    document.querySelectorAll('form[data-confirmar-edicion]').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            const id = document.getElementById(form.getAttribute('data-confirmar-edicion'));
            if (!id || !id.value) {
                return;
            }
            event.preventDefault();
            formPendiente = form;
            confirmado = false;
            // Se cierra el formulario y, cuando termina de cerrarse, se abre la confirmación
            const modalForm = form.closest('.modal');
            // once: true para que no se acumule un listener nuevo cada vez que se intenta guardar
            modalForm.addEventListener('hidden.bs.modal', function () {
                bootstrap.Modal.getOrCreateInstance(confirmEdicion).show();
            }, {once: true});
            bootstrap.Modal.getOrCreateInstance(modalForm).hide();
        });
    });

    document.getElementById('confirmEdicionBoton').addEventListener('click', function () {
        if (formPendiente) {
            confirmado = true;
            formPendiente.submit();
        }
    });

    // Si no confirma, se vuelve a mostrar el formulario con los datos digitados
    confirmEdicion.addEventListener('hidden.bs.modal', function () {
        if (formPendiente && !confirmado) {
            bootstrap.Modal.getOrCreateInstance(formPendiente.closest('.modal')).show();
            formPendiente = null;
        }
    });
});

//Para quitar toast después de unos segundos
document.addEventListener('DOMContentLoaded', function () {
    setTimeout(() => {
        document.querySelectorAll('.toast').forEach(t => t.classList.remove('show'));
    }, 4000);
});
