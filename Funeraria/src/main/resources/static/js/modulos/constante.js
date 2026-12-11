// HU-20: carga los datos de la constante en el modal Agregar o Editar
document.addEventListener('DOMContentLoaded', function () {
    const modal = document.getElementById('constanteModal');
    if (!modal) {
        return;
    }
    const form = document.getElementById('constanteForm');
    const titulo = document.getElementById('constanteModalTitulo');
    const id = document.getElementById('constanteId');

    modal.addEventListener('show.bs.modal', function (event) {
        const button = event.relatedTarget;
        if (!button) {
            return;
        }
        // Se limpia cualquier información de una apertura anterior
        form.reset();
        id.value = '';
        titulo.textContent = button.getAttribute('data-titulo') || '';
        if (button.getAttribute('data-modo') === 'editar') {
            id.value = button.getAttribute('data-id') || '';
            document.getElementById('constanteAtributo').value = button.getAttribute('data-atributo') || '';
            document.getElementById('constanteValor').value = button.getAttribute('data-valor') || '';
        }
    });
});
