// HU-20: carga los datos del usuario en el modal Agregar o Editar, con sus roles marcados
document.addEventListener('DOMContentLoaded', function () {
    const modal = document.getElementById('usuarioModal');
    if (!modal) {
        return;
    }
    const form = document.getElementById('usuarioForm');
    const titulo = document.getElementById('usuarioModalTitulo');
    const editar = document.getElementById('usuarioEditar');
    const cedula = document.getElementById('usuarioCedula');
    const contrasena = document.getElementById('usuarioContrasena');
    const ayuda = document.getElementById('usuarioContrasenaAyuda');
    const imagenFile = document.getElementById('usuarioImagenFile');
    const preview = document.getElementById('usuarioPreview');

    // Vista previa de la foto escogida (mostrarImagen está en rutinas.js y revisa el límite de 512 KB)
    imagenFile.addEventListener('change', function () {
        mostrarImagen(this, 'usuarioPreview');
    });

    // Al editar se ve la foto actual (URL de Firebase); si no tiene, no se muestra nada
    function mostrarPreview(ruta) {
        if (ruta) {
            preview.src = ruta;
            preview.classList.remove('d-none');
        } else {
            preview.removeAttribute('src');
            preview.classList.add('d-none');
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
        mostrarPreview(null);
        editar.value = '';
        cedula.readOnly = false;
        contrasena.required = true;
        ayuda.textContent = ayuda.getAttribute('data-nuevo');
        titulo.textContent = button.getAttribute('data-titulo') || '';
        if (modo === 'editar') {
            editar.value = 'true';
            // La cédula es la llave del usuario, no se permite cambiarla
            cedula.value = button.getAttribute('data-cedula') || '';
            cedula.readOnly = true;
            mostrarPreview(button.getAttribute('data-imagen'));
            document.getElementById('usuarioNombre').value = button.getAttribute('data-nombre') || '';
            document.getElementById('usuarioApellido1').value = button.getAttribute('data-apellido1') || '';
            document.getElementById('usuarioApellido2').value = button.getAttribute('data-apellido2') || '';
            document.getElementById('usuarioCorreo').value = button.getAttribute('data-correo') || '';
            document.getElementById('usuarioUsuario').value = button.getAttribute('data-usuario') || '';
            // Al editar la contraseña es opcional: si se deja vacía se conserva la actual
            contrasena.required = false;
            ayuda.textContent = ayuda.getAttribute('data-editar');
            // data-roles trae los ids separados por coma, por ejemplo "1,3"
            const roles = (button.getAttribute('data-roles') || '').split(',');
            document.querySelectorAll('.usuario-rol').forEach(function (check) {
                check.checked = roles.includes(check.value);
            });
        }
    });
});
