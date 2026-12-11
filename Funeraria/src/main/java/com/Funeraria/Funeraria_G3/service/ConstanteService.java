package com.Funeraria.Funeraria_G3.service;

import com.Funeraria.Funeraria_G3.domain.Constante;
import com.Funeraria.Funeraria_G3.repository.ConstanteRepository;
import com.Funeraria.Funeraria_G3.repository.EstadoRepository;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// HU-20: constantes del sistema (igual que ConstanteService en Tienda)
@Service
@RequiredArgsConstructor
public class ConstanteService {

    // Los repositorios son final para asegurar la inmutabilidad
    private final ConstanteRepository constanteRepository;
    private final EstadoRepository estadoRepository;

    // Listado para el mantenimiento de constantes
    @Transactional(readOnly = true)
    public List<Constante> getConstantes() {
        return constanteRepository.findAllByOrderByAtributoAsc();
    }

    // Se usa para avisar si el atributo ya existe antes de guardar uno nuevo
    @Transactional(readOnly = true)
    public Optional<Constante> findByAtributo(String atributo) {
        return constanteRepository.findByAtributo(atributo);
    }

    // Valor de una constante; si no existe se usa el valor por defecto (el sistema sigue funcionando)
    @Transactional(readOnly = true)
    public String getValor(String atributo, String defecto) {
        return findByAtributo(atributo).map(Constante::getValor).orElse(defecto);
    }

    // Constante numérica entera (días, horas, cuotas); si no existe o no es un número se usa el valor por defecto
    public int getEntero(String atributo, int defecto) {
        try {
            return Integer.parseInt(getValor(atributo, String.valueOf(defecto)).trim());
        } catch (NumberFormatException e) {
            return defecto;
        }
    }

    // Constante numérica con decimales (porcentajes); si no existe o no es un número se usa el valor por defecto
    public BigDecimal getDecimal(String atributo, BigDecimal defecto) {
        try {
            return new BigDecimal(getValor(atributo, defecto.toPlainString()).trim());
        } catch (NumberFormatException e) {
            return defecto;
        }
    }

    // HU-17/HU-18: datos de la funeraria que se imprimen en la factura (constantes empresa.*)
    @Transactional(readOnly = true)
    public Map<String, String> getEmpresa() {
        Map<String, String> empresa = new LinkedHashMap<>();
        empresa.put("nombre", getValor("empresa.nombre", ""));
        empresa.put("cedula", getValor("empresa.cedula.juridica", ""));
        empresa.put("telefono", getValor("empresa.telefono", ""));
        empresa.put("correo", getValor("empresa.correo", ""));
        empresa.put("direccion", getValor("empresa.direccion", ""));
        return empresa;
    }

    // Las constantes que usan las reglas del negocio deben traer un número válido: el recargo puede ser 0,
    // los días de alerta, las horas del sepelio y la cantidad máxima de cuotas deben ser al menos 1
    public boolean isValorValido(Constante constante) {
        String atributo = constante.getAtributo() == null ? "" : constante.getAtributo().trim();
        String valor = constante.getValor() == null ? "" : constante.getValor().trim();
        try {
            switch (atributo) {
                case "pago.recargo.porcentaje":
                    return new BigDecimal(valor).signum() >= 0;
                case "pago.mora.alerta.dias", "sepelio.duracion.horas", "financiamiento.cuotas.max":
                    return Integer.parseInt(valor) >= 1;
                default:
                    return true;
            }
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Agrega o modifica según venga o no el idConstante; un atributo repetido lo rechaza la base (UNIQUE)
    @Transactional
    public void save(Constante constante) {
        if (constante.getIdConstante() != null && !constanteRepository.existsById(constante.getIdConstante())) {
            throw new IllegalArgumentException("La constante con ID " + constante.getIdConstante() + " no existe.");
        }
        constante.setAtributo(constante.getAtributo().trim());
        constante.setValor(constante.getValor().trim());
        constante.setEstado(estadoRepository.findByNombreEstado("Activo")
                .orElseThrow(() -> new IllegalStateException("No existe el estado Activo.")));
        constanteRepository.saveAndFlush(constante);
    }

    // Si se borra una constante que usa el sistema no pasa nada grave: getValor devuelve el valor por defecto
    @Transactional
    public void delete(Integer idConstante) {
        // Verifica si la constante existe antes de intentar eliminarla
        if (!constanteRepository.existsById(idConstante)) {
            throw new IllegalArgumentException("La constante con ID " + idConstante + " no existe.");
        }
        try {
            constanteRepository.deleteById(idConstante);
            constanteRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar la constante. Tiene datos asociados.", e);
        }
    }
}
