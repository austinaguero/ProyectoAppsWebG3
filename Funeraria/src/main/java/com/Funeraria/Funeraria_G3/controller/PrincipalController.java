package com.Funeraria.Funeraria_G3.controller;

import com.Funeraria.Funeraria_G3.service.PagoService;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// Página principal después del ingreso (temporal mientras se trabaja el dashboard)
@Controller
@RequiredArgsConstructor
public class PrincipalController {

    private final PagoService pagoService;

    // HU-13 criterio 1: al acceder al sistema se muestra la alerta de los contratos
    // con cuotas en mora mayor a los días configurados
    @GetMapping("/principal")
    public String principal(Model model) {
        model.addAttribute("morosos", pagoService.getMorosos(pagoService.getDiasAlerta()));
        model.addAttribute("diasAlerta", pagoService.getDiasAlerta());
        model.addAttribute("hoy", LocalDate.now());
        model.addAttribute("tasaRecargo", pagoService.getTasaRecargo());
        return "inicio/principal";
    }
}
